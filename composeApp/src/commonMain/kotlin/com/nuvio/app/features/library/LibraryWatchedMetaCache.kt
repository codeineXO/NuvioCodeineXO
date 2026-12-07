package com.nuvio.app.features.library

import com.nuvio.app.features.details.MetaDetailsRepository
import com.nuvio.app.features.profiles.ProfileRepository
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.transform
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Names and posters for Watched cards. Watched records carry no posters, and Nuvio's own carry episode titles
 * rather than show names, so each title is looked up once and kept on disk per profile
 * ([LibraryWatchedMetaStorage]); without that, every launch looked every poster up again and the cards filled
 * in late.
 *
 * Stored entries:
 * - are pruned on every save to the titles in the watched history ([updateHistory]), so there is no size cap;
 * - are looked up again in the background once older than [WatchedMetaRefreshAfterMs], when their card shows;
 * - are dropped when the watched source changes ([useSource]), when metadata settings change
 *   ([clearForMetadataChange]), when their profile is deleted ([removeProfile]) and at sign-out (storage wipe).
 *
 * Failed lookups are tried again on the next [load].
 */
internal object LibraryWatchedMetaCache {
    private val _meta = MutableStateFlow<Map<String, WatchedLibraryMeta>>(emptyMap())
    val meta: StateFlow<Map<String, WatchedLibraryMeta>> = _meta.asStateFlow()

    /**
     * [meta], published at most every [MetaPublishIntervalMs] and always ending on the latest value. Lookups land
     * up to [LookupConcurrency] at a time and each one rebuilds the whole Watched list, which with a long history
     * spiked the CPU; batched, the cards also fill in a few at a time instead of one by one.
     */
    val batchedMeta: Flow<Map<String, WatchedLibraryMeta>> = _meta.publishedInBatches()

    private val _isLoading = MutableStateFlow(false)
    /** True while [load] is looking titles up. */
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _failedKeys = MutableStateFlow<Set<String>>(emptySet())
    /** Keys the latest [load] could not look up. */
    val failedKeys: StateFlow<Set<String>> = _failedKeys.asStateFlow()

    /** [failedKeys], batched like [batchedMeta]: failures land as fast as lookups do. */
    val batchedFailedKeys: Flow<Set<String>> = _failedKeys.publishedInBatches()

    // Posters are looked up only for cards on screen: a history can hold thousands of titles.
    private val wantedPosters = MutableStateFlow<Map<String, WatchedLibraryMetaRequest>>(emptyMap())

    private val lock = SynchronizedObject()
    private val persistScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var persistJob: Job? = null
    /** Profile whose entries [meta] holds; null until [ensureLoaded]. */
    private var loadedProfileId: Int? = null
    /** Advances whenever entries are dropped, so lookups started before then don't write back. */
    private var generation = 0
    /** Watched source the entries were looked up for; null until [useSource] or a stored one is read. */
    private var source: String? = null
    /** Keys of every title in the watched history; null until it has loaded, and then nothing is pruned. */
    private var historyKeys: Set<String>? = null

    /** Fills [meta] from disk for the active profile, once per profile. Warmed off the UI thread at app start. */
    fun ensureLoaded() {
        synchronized(lock) { ensureLoadedLocked() }
    }

    /**
     * Records the active watched source. Entries looked up for another source are dropped, in memory and on disk:
     * they describe another history.
     */
    fun useSource(sourceId: String) {
        synchronized(lock) {
            val profileId = ensureLoadedLocked()
            if (source == sourceId) return
            if (source != null) {
                dropEntriesLocked()
                LibraryWatchedMetaStorage.removePayload(profileId)
            }
            source = sourceId
        }
    }

    /**
     * The titles now in the watched history; only their entries are kept. Entries for titles that left it (unmarked)
     * are dropped and the change saved, so pruning doesn't wait for the next lookup. Pass only a fully loaded history.
     */
    fun updateHistory(titleKeys: Set<String>) {
        synchronized(lock) {
            historyKeys = titleKeys
            val profileId = loadedProfileId ?: return
            val kept = pruneWatchedLibraryMeta(_meta.value, titleKeys)
            if (kept.size == _meta.value.size) return
            _meta.value = kept
            schedulePersistLocked(profileId)
        }
    }

    /** Drops the active profile's entries, in memory and on disk: metadata settings decide names and artwork. */
    fun clearForMetadataChange() {
        synchronized(lock) {
            val profileId = loadedProfileId ?: ProfileRepository.activeProfileId
            dropEntriesLocked()
            LibraryWatchedMetaStorage.removePayload(profileId)
        }
    }

    /** Deletes a removed profile's stored entries. */
    fun removeProfile(profileId: Int) {
        synchronized(lock) {
            LibraryWatchedMetaStorage.removePayload(profileId)
            if (loadedProfileId == profileId) {
                dropEntriesLocked()
                loadedProfileId = null
            }
        }
    }

    /** Forgets the in-memory entries; the next call reads the new profile's from disk. */
    fun onProfileChanged() = clearLocalState()

    /** Forgets the in-memory entries (sign-out wipes the stored ones with the rest of the app's storage). */
    fun clearLocalState() {
        synchronized(lock) {
            dropEntriesLocked()
            loadedProfileId = null
        }
    }

    /** Looks the requests up, [LookupConcurrency] at a time; runs until done or until the caller's scope is cancelled. */
    suspend fun load(requests: List<WatchedLibraryMetaRequest>) {
        ensureLoaded()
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

    /**
     * A card came on screen. Queues a lookup for [runPosterLookups] if it has no poster ([needsPoster]) and no
     * entry yet, or if its entry is due a refresh; a refreshed card keeps its current poster until the new one lands.
     */
    fun onCardShown(request: WatchedLibraryMetaRequest, needsPoster: Boolean) {
        if (!needsLookup(request.key, needsPoster)) return
        wantedPosters.update { wanted -> if (request.key in wanted) wanted else wanted + (request.key to request) }
    }

    /**
     * Works through queued lookups, [LookupConcurrency] at a time, until the caller's scope is cancelled. One at
     * a time, each full meta fetch made the cards fill in one by one. Each title is tried once per run, so a
     * title that failed is tried again the next time the view opens.
     */
    suspend fun runPosterLookups(): Unit = coroutineScope {
        ensureLoaded()
        val attempted = HashSet<String>()
        val permits = Semaphore(LookupConcurrency)
        wantedPosters.collect { wanted ->
            wanted.values
                .filter { request -> needsLookup(request.key, needsPoster = true) && attempted.add(request.key) }
                .forEach { request ->
                    launch {
                        permits.withPermit {
                            if (lookUp(request)) wantedPosters.update { it - request.key }
                        }
                    }
                }
        }
    }

    private fun needsLookup(key: String, needsPoster: Boolean): Boolean {
        val entry = _meta.value[key] ?: return needsPoster
        return entry.isDueRefresh(LibraryClock.nowEpochMs())
    }

    private suspend fun lookUp(request: WatchedLibraryMetaRequest): Boolean {
        val startedGeneration = synchronized(lock) {
            ensureLoadedLocked()
            generation
        }
        val details = MetaDetailsRepository.peek(request.type, request.id)
            ?: try {
                MetaDetailsRepository.fetch(request.type, request.id, cacheResult = false)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                null
            }
            ?: return false
        synchronized(lock) {
            // Entries were dropped mid-lookup (profile, source or settings change): the result is out of date.
            if (generation != startedGeneration) return false
            val profileId = loadedProfileId ?: return false
            val entry = details.toWatchedLibraryMeta(fetchedAtEpochMs = LibraryClock.nowEpochMs())
            _meta.update { it + (request.key to entry) }
            schedulePersistLocked(profileId)
        }
        return true
    }

    /** Returns the loaded profile, reading its entries from disk first if needed. Call holding [lock]. */
    private fun ensureLoadedLocked(): Int {
        val profileId = ProfileRepository.activeProfileId
        if (loadedProfileId == profileId) return profileId
        dropEntriesLocked()
        loadedProfileId = profileId
        val stored = LibraryWatchedMetaStorage.loadPayload(profileId)
            ?.let { raw -> runCatching { json.decodeFromString<StoredWatchedLibraryMeta>(raw) }.getOrNull() }
        source = stored?.source
        _meta.value = stored?.entries.orEmpty()
        return profileId
    }

    /**
     * Forgets in-memory entries and cancels pending saves and lookups' write-backs. Keeps [source]: the entries
     * looked up next are still for it. Call holding [lock].
     */
    private fun dropEntriesLocked() {
        persistJob?.cancel()
        persistJob = null
        generation++
        historyKeys = null
        _meta.value = emptyMap()
        _failedKeys.value = emptySet()
        wantedPosters.value = emptyMap()
    }

    /** Saves the entries once lookups pause, pruned to the watched history. Call holding [lock]. */
    private fun schedulePersistLocked(profileId: Int) {
        val savedGeneration = generation
        persistJob?.cancel()
        persistJob = persistScope.launch {
            delay(PersistDelayMs)
            val stored = synchronized(lock) {
                StoredWatchedLibraryMeta(
                    source = source,
                    entries = pruneWatchedLibraryMeta(_meta.value, historyKeys),
                )
            }
            val payload = runCatching { json.encodeToString(stored) }.getOrNull() ?: return@launch
            synchronized(lock) {
                if (generation == savedGeneration && loadedProfileId == profileId) {
                    LibraryWatchedMetaStorage.savePayload(profileId, payload)
                }
            }
        }
    }
}

@Serializable
private data class StoredWatchedLibraryMeta(
    val source: String? = null,
    val entries: Map<String, WatchedLibraryMeta> = emptyMap(),
)

/** How old an entry gets before its card, when shown, looks it up again. */
internal const val WatchedMetaRefreshAfterMs = 30L * 24 * 60 * 60 * 1000

/** True once [WatchedMetaRefreshAfterMs] has passed since the lookup; never for a clock set back. */
internal fun WatchedLibraryMeta.isDueRefresh(nowEpochMs: Long): Boolean =
    nowEpochMs - fetchedAtEpochMs >= WatchedMetaRefreshAfterMs

/** The entries whose titles are in [historyKeys]; all of them while the history is unknown (null). */
internal fun pruneWatchedLibraryMeta(
    entries: Map<String, WatchedLibraryMeta>,
    historyKeys: Set<String>?,
): Map<String, WatchedLibraryMeta> =
    if (historyKeys == null) entries else entries.filterKeys(historyKeys::contains)

private const val LookupConcurrency = 8
private const val MetaPublishIntervalMs = 300L
private const val PersistDelayMs = 2_000L
private val json = Json { ignoreUnknownKeys = true }

/** Emits the first value at once, then the latest at most every [MetaPublishIntervalMs]. */
private fun <T> Flow<T>.publishedInBatches(): Flow<T> =
    conflate().transform { value ->
        emit(value)
        delay(MetaPublishIntervalMs)
    }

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
