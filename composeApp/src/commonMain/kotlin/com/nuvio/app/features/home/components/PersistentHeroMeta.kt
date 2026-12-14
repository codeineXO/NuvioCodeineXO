package com.nuvio.app.features.home.components

import com.nuvio.app.core.storage.BoundedCacheMap
import com.nuvio.app.features.addons.AddonManifest
import com.nuvio.app.features.addons.AddonRepository
import com.nuvio.app.features.addons.AddonsUiState
import com.nuvio.app.features.addons.buildAddonResourceUrl
import com.nuvio.app.features.addons.enabledAddons
import com.nuvio.app.features.addons.fetchAddonResponseText
import com.nuvio.app.features.addons.supportsResource
import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.details.MetaDetailsParser
import com.nuvio.app.features.details.MetaDetailsRepository
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.fetchHomeHeroDetails
import com.nuvio.app.features.mdblist.MdbListMetadataService
import com.nuvio.app.features.servers.ServerItemRef
import com.nuvio.app.features.tmdb.TmdbMetadataService
import com.nuvio.app.features.tmdb.TmdbService
import com.nuvio.app.features.tmdb.TmdbSettings
import com.nuvio.app.features.tmdb.TmdbSettingsRepository
import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeSource

/**
 * What the persistent hero shows beyond its catalog item, without the details page's full fetch: the
 * addon's meta and one TMDB request run side by side and merge the way details enrichment merges them
 * (TMDB fields the user enabled win over the addon's). A full meta the details page already cached is used
 * as is; server titles use their own details call. Null when nothing could be loaded.
 */
internal suspend fun fetchPersistentHeroMeta(item: MetaPreview): MetaDetails? {
    MetaDetailsRepository.peekFetched(type = item.type, id = item.id)?.let { return it }
    if (ServerItemRef.parse(item.id) != null) return fetchHomeHeroDetails(item)

    TmdbSettingsRepository.ensureLoaded()
    val settings = TmdbSettingsRepository.snapshot()
    val cacheKey = HeroMetaKey(
        type = item.type,
        id = item.id,
        tmdb = settings,
        addons = AddonRepository.uiState.value.addons.enabledAddons().mapNotNull { it.manifest?.transportUrl },
    )
    synchronized(heroMetaCacheLock) {
        heroMetaCache[cacheKey]?.let { entry ->
            if (entry.fresh) return entry.meta
            heroMetaCache.remove(cacheKey)
        }
    }

    // How long the answer may be kept: forever when complete, a while when partial but not failed.
    var keep: Duration? = Duration.INFINITE
    fun keepAtMost(limit: Duration?) {
        keep = if (limit == null || keep == null) null else minOf(keep!!, limit)
    }
    val meta = coroutineScope {
        // Each source has its own limit, so a slow one never costs the other's answer.
        val addon = async { withTimeoutOrNull(HeroSourceTimeoutMs) { fetchHeroAddonMeta(item) } }
        val tmdb = if (settings.enabled) {
            withTimeoutOrNull(HeroSourceTimeoutMs) {
                TmdbMetadataService.fetchHeroMeta(item.type, item.id, item.imdbId, settings)
            }
        } else {
            null
        }
        // TMDB's age rating wins over the addon's, so once TMDB has one the addon only fills gaps and gets a
        // short grace; without one, the addon may carry the badge and is waited for.
        val addonAnswer = if (tmdb?.meta?.ageRating != null) {
            withTimeoutOrNull(HeroAddonGraceMs) { addon.await() }
                .also { if (it == null) keepAtMost(HeroPartialKeep) }
                .also { addon.cancel() }
        } else {
            addon.await().also { if (it == null) keepAtMost(null) }
        }
        if (addonAnswer?.failed == true) keepAtMost(null)
        val base = addonAnswer?.meta
        // A title TMDB can't place from its own ids may still resolve through the addon's IMDb id.
        val retried = base?.imdbId.nonBlank()
            ?.takeIf { settings.enabled && tmdb?.meta == null && item.imdbId.isNullOrBlank() }
            ?.let { imdbId ->
                withTimeoutOrNull(HeroSourceTimeoutMs) {
                    TmdbMetadataService.fetchHeroMeta(item.type, item.id, imdbId, settings)
                }
            }
        val tmdbAnswer = retried ?: tmdb
        if (settings.enabled && tmdbAnswer?.meta == null) {
            // TMDB not knowing the title is an answer, re-asked now and then; a failed request is not kept.
            keepAtMost(if (tmdbAnswer?.unplaceable == true) HeroPartialKeep else null)
        }
        val enrichment = tmdbAnswer?.meta
        when {
            base == null -> enrichment
            enrichment == null -> base
            else -> base.withHeroEnrichment(enrichment)
        }?.slim()
    }
    val keepFor = keep
    if (meta != null && keepFor != null) {
        synchronized(heroMetaCacheLock) { heroMetaCache[cacheKey] = HeroMetaEntry(meta, keepFor) }
    }
    return meta
}

private data class HeroMetaKey(val type: String, val id: String, val tmdb: TmdbSettings, val addons: List<String>)

private class HeroMetaEntry(val meta: MetaDetails, private val keep: Duration) {
    private val storedAt = TimeSource.Monotonic.markNow()
    val fresh: Boolean get() = keep.isInfinite() || storedAt.elapsedNow() < keep
}

private val heroMetaCache = BoundedCacheMap<HeroMetaKey, HeroMetaEntry>(HeroMetaCacheSize)
private val heroMetaCacheLock = SynchronizedObject()

/** How long a partial answer is kept: TMDB not knowing the title, or the addon cut short after TMDB answered. */
private val HeroPartialKeep = 10.minutes

/** Only what the hero reads, so cached entries stay small (no episodes, cast or links). */
private fun MetaDetails.slim(): MetaDetails = MetaDetails(
    id = id,
    type = type,
    name = name,
    imdbId = imdbId,
    poster = poster,
    background = background,
    logo = logo,
    description = description,
    releaseInfo = releaseInfo,
    status = status,
    imdbRating = imdbRating,
    ageRating = ageRating,
    runtime = runtime,
    genres = genres,
    language = language,
    trailers = trailers,
)

private const val HeroSourceTimeoutMs = 4_000L
private const val HeroAddonGraceMs = 300L
private const val HeroMetaCacheSize = 200
private const val HeroAddonManifestTimeoutMs = 3_000L

/** The catalog item wins: fetched metadata only fills what the catalog left empty, so nothing shown swaps. */
internal fun MetaPreview.withPersistentHeroMeta(meta: MetaDetails): MetaPreview = copy(
    banner = banner.nonBlank() ?: meta.background.nonBlank() ?: landscapePoster.nonBlank(),
    poster = poster.nonBlank() ?: meta.poster.nonBlank(),
    logo = logo.nonBlank() ?: meta.logo.nonBlank(),
    description = description.nonBlank() ?: meta.description.nonBlank(),
    releaseInfo = releaseInfo.nonBlank() ?: meta.releaseInfo.nonBlank(),
    genres = genres.filter(String::isNotBlank).ifEmpty { meta.genres.filter(String::isNotBlank) },
    imdbRating = imdbRating.nonBlank() ?: meta.imdbRating.nonBlank(),
    imdbId = imdbId.nonBlank() ?: meta.imdbId.nonBlank() ?: MdbListMetadataService.extractImdbId(meta.id),
    runtime = runtime.nonBlank() ?: meta.runtime.nonBlank(),
    status = status.nonBlank() ?: meta.status.nonBlank(),
    ageRating = ageRating.nonBlank() ?: meta.ageRating.nonBlank(),
    language = language.nonBlank() ?: meta.language.nonBlank(),
)

/** TMDB fields win where present (each is already null when its toggle is off); the addon keeps the rest. */
private fun MetaDetails.withHeroEnrichment(tmdb: MetaDetails): MetaDetails = copy(
    imdbId = imdbId.nonBlank() ?: tmdb.imdbId,
    poster = tmdb.poster ?: poster,
    background = tmdb.background ?: background,
    logo = tmdb.logo ?: logo,
    description = tmdb.description ?: description,
    releaseInfo = releaseInfo.nonBlank() ?: tmdb.releaseInfo,
    imdbRating = imdbRating.nonBlank() ?: tmdb.imdbRating,
    genres = tmdb.genres.ifEmpty { genres },
    status = tmdb.status ?: status,
    ageRating = tmdb.ageRating ?: ageRating,
    runtime = tmdb.runtime ?: runtime,
    language = tmdb.language ?: language,
    trailers = (tmdb.trailers + trailers).distinctBy { it.key },
)

/** An addon lookup's result: [failed] when no addon answered and at least one request errored or timed out. */
private class HeroAddonAnswer(val meta: MetaDetails?, val failed: Boolean)

/** The first enabled meta addon's answer for the title; no TMDB enrichment, episodes or filler data. */
private suspend fun fetchHeroAddonMeta(item: MetaPreview): HeroAddonAnswer {
    val lookupId = heroAddonLookupId(item)
    AddonRepository.initialize()
    // Wait for manifests still loading at startup; the caller's timeout bounds this.
    val state = AddonRepository.uiState.first { state ->
        state.heroMetaManifests(item.type, lookupId).isNotEmpty() ||
            state.addons.enabledAddons().none { it.manifest == null && it.isRefreshing }
    }
    var failed = false
    for (manifest in state.heroMetaManifests(item.type, lookupId)) {
        val url = buildAddonResourceUrl(manifest.transportUrl, resource = "meta", type = item.type, id = lookupId)
        // One unresponsive addon must not hold up the next.
        val meta = try {
            withTimeoutOrNull(HeroAddonManifestTimeoutMs) {
                val payload = fetchAddonResponseText(url)
                withContext(Dispatchers.Default) { MetaDetailsParser.parse(payload) }
            }
        } catch (error: Throwable) {
            if (error is CancellationException) throw error
            null
        }
        if (meta != null) return HeroAddonAnswer(meta, failed = false)
        failed = true
    }
    return HeroAddonAnswer(null, failed)
}

/** Addons know titles by IMDb id: a `tmdb:` id is looked up first, as the details page does. */
private suspend fun heroAddonLookupId(item: MetaPreview): String {
    val tmdbId = item.id.takeIf { it.startsWith("tmdb:", ignoreCase = true) }
        ?.substringAfter(':')?.substringBefore(':')?.toIntOrNull()
        ?: return item.id
    return TmdbService.tmdbToImdb(tmdbId = tmdbId, mediaType = item.type).nonBlank() ?: item.id
}

private fun AddonsUiState.heroMetaManifests(type: String, id: String): List<AddonManifest> =
    addons.enabledAddons()
        .mapNotNull { it.manifest }
        .filter { it.supportsResource("meta", type, id) }
