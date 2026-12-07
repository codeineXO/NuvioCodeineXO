package com.nuvio.app.features.library

import com.nuvio.app.features.details.MetaDetailsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Names (and posters) for watched series that Nuvio knows only through episode records, which carry the
 * episode's title. Found entries are kept for the session; failed ones are tried again on the next [load].
 */
internal object LibraryWatchedMetaCache {
    private val _meta = MutableStateFlow<Map<String, WatchedLibraryMeta>>(emptyMap())
    val meta: StateFlow<Map<String, WatchedLibraryMeta>> = _meta.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    /** True while [load] is looking titles up. */
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _failedKeys = MutableStateFlow<Set<String>>(emptySet())
    /** Keys the latest [load] could not look up. */
    val failedKeys: StateFlow<Set<String>> = _failedKeys.asStateFlow()

    /** Looks the requests up, [LookupConcurrency] at a time; runs until done or until the caller's scope is cancelled. */
    suspend fun load(requests: List<WatchedLibraryMetaRequest>) {
        val pending = requests.filterNot { it.key in _meta.value }
        if (pending.isEmpty()) return
        _failedKeys.value = emptySet()
        _isLoading.value = true
        try {
            coroutineScope {
                val permits = Semaphore(LookupConcurrency)
                pending.forEach { request ->
                    launch {
                        permits.withPermit {
                            if (!lookUp(request)) _failedKeys.update { it + request.key }
                        }
                    }
                }
            }
        } finally {
            _isLoading.value = false
        }
    }

    // Posters are looked up only for cards on screen: watched records from Trakt carry none, and a
    // history can hold thousands of titles.
    private val wantedPosters = MutableStateFlow<Map<String, WatchedLibraryMetaRequest>>(emptyMap())

    /** Queues a poster lookup for a card that is on screen; [runPosterLookups] does it. */
    fun requestPoster(request: WatchedLibraryMetaRequest) {
        if (request.key in _meta.value) return
        wantedPosters.update { wanted -> if (request.key in wanted) wanted else wanted + (request.key to request) }
    }

    /**
     * Works through queued poster lookups, [LookupConcurrency] at a time, until the caller's scope is
     * cancelled. One at a time, each full meta fetch made the cards fill in one by one. Each title is tried
     * once per run, so a title that failed is tried again the next time the view opens.
     */
    suspend fun runPosterLookups(): Unit = coroutineScope {
        val attempted = HashSet<String>()
        val permits = Semaphore(LookupConcurrency)
        wantedPosters.collect { wanted ->
            wanted.values
                .filter { request -> request.key !in _meta.value && attempted.add(request.key) }
                .forEach { request ->
                    launch {
                        permits.withPermit {
                            if (lookUp(request)) wantedPosters.update { it - request.key }
                        }
                    }
                }
        }
    }

    private suspend fun lookUp(request: WatchedLibraryMetaRequest): Boolean {
        val details = MetaDetailsRepository.peek(request.type, request.id)
            ?: try {
                MetaDetailsRepository.fetch(request.type, request.id, cacheResult = false)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            }
            ?: return false
        _meta.update { it + (request.key to details.toWatchedLibraryMeta()) }
        return true
    }
}

private const val LookupConcurrency = 8

/** What the Watched view shows when it has no titles ready. */
internal enum class WatchedLibraryEmptyState { LOADING, FAILED, EMPTY }

internal fun watchedLibraryEmptyState(
    needsMeta: List<WatchedLibraryMetaRequest>,
    knownMeta: Map<String, WatchedLibraryMeta>,
    failedKeys: Set<String>,
    isLoading: Boolean,
): WatchedLibraryEmptyState {
    val unresolved = needsMeta.map { it.key }.filterNot(knownMeta::containsKey)
    return when {
        unresolved.isEmpty() -> WatchedLibraryEmptyState.EMPTY
        !isLoading && unresolved.all(failedKeys::contains) -> WatchedLibraryEmptyState.FAILED
        else -> WatchedLibraryEmptyState.LOADING
    }
}
