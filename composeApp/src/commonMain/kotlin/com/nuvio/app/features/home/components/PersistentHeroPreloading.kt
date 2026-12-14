package com.nuvio.app.features.home.components

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.compose.asPainter
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import androidx.compose.ui.graphics.painter.Painter
import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.details.MetaExternalRating
import com.nuvio.app.features.details.MetaTrailer
import com.nuvio.app.features.home.MetaPreview
import com.nuvio.app.features.home.fetchHomeHeroRatings
import com.nuvio.app.features.home.stableKey
import com.nuvio.app.features.mdblist.MdbListSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

internal data class PersistentHeroTarget(
    val item: MetaPreview,
    val row: Any? = null,
    val index: Int? = null,
    /** The poster-navigation page the target was selected on, used to read its shelves' scroll positions. */
    val navigationPage: String? = null,
)

/**
 * Titles worth warming next: the horizontal neighbours in the direction of travel first, then the titles
 * keyboard navigation would land on in the rows above and below. [firstVisibleIndex] reports a shelf's
 * first visible poster, so the vertical guess keeps the same on-screen column.
 */
internal fun persistentHeroNeighbors(
    rows: Map<Any, List<MetaPreview>>,
    current: PersistentHeroTarget,
    previous: PersistentHeroTarget?,
    firstVisibleIndex: (Any) -> Int? = { null },
): List<MetaPreview> {
    val key = current.item.stableKey()
    val rowKey = current.row?.takeIf { it in rows } ?: previous?.row?.takeIf { row ->
        rows[row]?.any { it.stableKey() == key } == true
    } ?: rows.entries.firstOrNull { (_, items) -> items.any { it.stableKey() == key } }?.key
    val row = rows[rowKey] ?: return emptyList()
    val index = current.index?.takeIf { row.getOrNull(it)?.stableKey() == key }
        ?: row.indexOfFirst { it == current.item }.takeIf { it >= 0 }
        ?: row.indexOfFirst { it.stableKey() == key }
    if (index < 0) return emptyList()

    val previousIndex = previous?.takeIf { it.row == null || it.row == rowKey }?.let { target ->
        target.index?.takeIf { row.getOrNull(it)?.stableKey() == target.item.stableKey() }
            ?: row.indexOfFirst { it.stableKey() == target.item.stableKey() }
    }
    val step = if (previousIndex != null && previousIndex > index) -1 else 1
    val keys = rows.keys.toList()
    val rowPosition = keys.indexOf(rowKey)
    val column = (index - (firstVisibleIndex(rowKey!!) ?: 0)).coerceAtLeast(0)
    val vertical = listOfNotNull(keys.getOrNull(rowPosition + 1), keys.getOrNull(rowPosition - 1)).mapNotNull { other ->
        val items = rows[other].orEmpty()
        if (items.isEmpty()) null else items[((firstVisibleIndex(other) ?: 0) + column).coerceIn(0, items.lastIndex)]
    }
    return (listOfNotNull(row.getOrNull(index + step), row.getOrNull(index - step)) + vertical)
        .filter { it.stableKey() != key }
        .distinctBy { it.stableKey() }
}

// Accessed by the pane and its effects on the composition dispatcher.
internal class PersistentHeroRequests<K, V : Any>(private val scope: CoroutineScope) {
    private class Request<V>(val result: Deferred<V?>, val speculative: Boolean)

    private val requests = mutableMapOf<K, Request<V>>()
    /** When each key last failed. Preloads skip a key that failed recently; a selected title always tries. */
    private val failedAt = mutableMapOf<K, TimeSource.Monotonic.ValueTimeMark>()

    suspend fun load(key: K, foreground: Boolean, fetch: suspend () -> V?): V? {
        fun start(): Request<V> {
            return Request(scope.async(start = CoroutineStart.LAZY) { fetch() }, speculative = !foreground)
                .also { requests[key] = it }
        }

        if (!foreground && requests[key] == null && failedRecently(key)) return null
        val request = requests[key] ?: start()
        val result = request.result.await()
        if (result != null) return result.also { failedAt.remove(key) }
        // A failed request isn't reused: the next call starts over.
        fail(key, request)
        if (!foreground || !request.speculative) return null

        // A selected title gets a fresh attempt after an unsuccessful speculative load.
        val retry = requests[key] ?: start()
        val retried = retry.result.await()
        if (retried == null) fail(key, retry) else failedAt.remove(key)
        return retried
    }

    private fun failedRecently(key: K): Boolean =
        failedAt[key]?.let { it.elapsedNow() < SpeculativeFailureHold } == true

    private fun fail(key: K, request: Request<V>) {
        if (requests[key] === request) requests.remove(key)
        failedAt[key] = TimeSource.Monotonic.markNow()
    }

    fun retain(keep: (K) -> Boolean) {
        val iterator = requests.iterator()
        while (iterator.hasNext()) {
            val (key, request) = iterator.next()
            if (!keep(key)) {
                iterator.remove()
                request.result.cancel()
            }
        }
        // Failures are remembered past retention, so a title leaving and rejoining the neighbours isn't re-asked.
        failedAt.entries.removeAll { (_, at) -> at.elapsedNow() >= SpeculativeFailureHold }
    }
}

internal class PersistentHeroLoader(
    private val scope: CoroutineScope,
    private val context: PlatformContext,
    private val imageLoader: ImageLoader,
    width: Int,
    height: Int,
    private val logoHeight: Int,
    private val ratingSettings: MdbListSettings?,
) {
    // Decode sizes are rounded up to fixed steps, so resizing the window keeps the loader and its cache;
    // artwork is keyed by size, so only a step change loads new copies.
    private var width = persistentHeroDecodeStep(width)
    private var height = persistentHeroDecodeStep(height)

    /** Returns true when the decode size moved to a new step. */
    fun resize(width: Int, height: Int): Boolean {
        val w = persistentHeroDecodeStep(width)
        val h = persistentHeroDecodeStep(height)
        if (w == this.width && h == this.height) return false
        this.width = w
        this.height = h
        return true
    }

    private data class ArtworkKey(val title: String, val url: String, val width: Int, val height: Int)
    data class Logo(val url: String, val painter: Painter)

    private val details = PersistentHeroRequests<String, MetaDetails>(scope)
    private val artwork = PersistentHeroRequests<ArtworkKey, Painter>(scope)
    private val ratings = PersistentHeroRequests<String, List<MetaExternalRating>>(scope)

    /**
     * The hero's own light metadata ([fetchPersistentHeroMeta]), shared by every lookup below. A selected
     * title that fails gets one more try after a short pause; a later selection tries again.
     */
    private suspend fun details(item: MetaPreview, foreground: Boolean): MetaDetails? {
        suspend fun attempt() = details.load(item.stableKey(), foreground) {
            withTimeoutOrNull(HeroMetaTimeoutMs) { fetchPersistentHeroMeta(item) }
        }
        return attempt() ?: if (foreground) {
            delay(HeroMetaRetryDelayMs)
            attempt()
        } else {
            null
        }
    }

    /** The hero's fetched metadata for [item]; null when nothing could be loaded. */
    suspend fun meta(item: MetaPreview, foreground: Boolean): MetaDetails? = details(item, foreground)

    /** The title's trailers; null when its metadata couldn't be loaded, so the caller can ask again. */
    /**
     * The title's trailers, for the pill and autoplay alike: one shared lookup per title, which asks again a
     * few times while the metadata keeps failing. Null when it never answered; the next call starts over.
     */
    suspend fun trailers(item: MetaPreview): List<MetaTrailer>? {
        val key = item.stableKey()
        val lookup = trailerLookups.getOrPut(key) {
            scope.async {
                repeat(TrailerLookupRounds) { round ->
                    details(item, foreground = true)?.let { return@async it.trailers }
                    if (round < TrailerLookupRounds - 1) delay(TrailerLookupRetryMs)
                }
                null
            }
        }
        return lookup.await().also { if (it == null && trailerLookups[key] === lookup) trailerLookups.remove(key) }
    }

    private val trailerLookups = mutableMapOf<String, Deferred<List<MetaTrailer>?>>()

    suspend fun backdrop(item: MetaPreview, foreground: Boolean): Painter? = withTimeoutOrNull(2_800) {
        val banner = item.banner.nonBlank() ?: item.landscapePoster.nonBlank()
        val poster = item.poster.nonBlank() ?: item.rawPosterUrl.nonBlank()
        val known = banner ?: poster
        val image = known?.let { artwork(item, it, width, height, foreground) }
        if (image != null && banner != null) return@withTimeoutOrNull image
        if (image != null) {
            // Give a landscape image a short head start before settling on an already decoded poster.
            return@withTimeoutOrNull withTimeoutOrNull(120) {
                details(item, foreground)?.background.nonBlank()?.takeUnless { it == known }
                    ?.let { artwork(item, it, width, height, foreground) }
            } ?: image
        }

        val meta = details(item, foreground)
        listOfNotNull(meta?.background.nonBlank(), poster, meta?.poster.nonBlank(), item.rawPosterUrl.nonBlank())
            .distinct().filterNot { it == known }
            .firstNotNullOfOrNull { artwork(item, it, width, height, foreground) }
    }

    suspend fun logo(item: MetaPreview, foreground: Boolean, currentLogo: Logo? = null): Logo? {
        val catalogLogo = item.logo.nonBlank()
        val logoWidth = (width / 2).coerceAtLeast(1)
        suspend fun loadLogo(url: String): Logo? =
            currentLogo?.takeIf { it.url == url }
                ?: artwork(item, url, logoWidth, logoHeight, foreground)?.let { Logo(url, it) }

        if (catalogLogo != null) {
            loadLogo(catalogLogo)?.let { return it }
        }
        val url = details(item, foreground)?.logo.nonBlank()?.takeUnless { it == catalogLogo } ?: return null
        return loadLogo(url)
    }

    suspend fun ratings(item: MetaPreview, foreground: Boolean): List<MetaExternalRating>? {
        val settings = ratingSettings ?: return null
        suspend fun attempt() = ratings.load(item.stableKey(), foreground) {
            // Titles without an IMDb id wait for the hero metadata to learn it, retry included.
            withTimeoutOrNull(HeroRatingsTimeoutMs) { fetchHomeHeroRatings(item, settings) { details(item, foreground) } }
                ?.takeIf { it.isNotEmpty() }
        }
        // A failed request reads as "no ratings": a selected title tries once more after a short pause. A title
        // that truly has none answers the retry from the MDBList cache, without another request.
        return attempt() ?: if (foreground) {
            delay(HeroMetaRetryDelayMs)
            attempt()
        } else {
            null
        }
    }

    private suspend fun artwork(item: MetaPreview, url: String, width: Int, height: Int, foreground: Boolean): Painter? {
        return artwork.load(ArtworkKey(item.stableKey(), url, width, height), foreground) {
            val request = ImageRequest.Builder(context).data(url).size(width, height).build()
            withTimeoutOrNull(1_750) {
                (imageLoader.execute(request) as? SuccessResult)?.image?.asPainter(context)
            }
        }
    }

    suspend fun preload(item: MetaPreview) = coroutineScope {
        launch { details(item, foreground = false) }
        launch { backdrop(item, foreground = false) }
        launch { logo(item, foreground = false) }
        launch { ratings(item, foreground = false) }
    }

    fun retain(titles: Set<String>) {
        details.retain { it in titles }
        artwork.retain { it.title in titles }
        ratings.retain { it in titles }
        trailerLookups.entries.removeAll { (key, lookup) -> (key !in titles).also { if (it) lookup.cancel() } }
    }
}

internal fun String?.nonBlank(): String? = this?.takeIf { it.isNotBlank() }

private const val PersistentHeroDecodeStepPx = 256
/** A backstop only: each source inside the lookup has its own, shorter limit. */
private const val HeroMetaTimeoutMs = 9_000L
private const val HeroMetaRetryDelayMs = 1_500L
/** How long a failed preload isn't repeated; selecting the title still tries at once. */
private val SpeculativeFailureHold = 30.seconds
private const val HeroRatingsTimeoutMs = 15_000L
private const val TrailerLookupRounds = 3
private const val TrailerLookupRetryMs = 4_000L

internal fun persistentHeroDecodeStep(px: Int): Int =
    ((px.coerceAtLeast(1) + PersistentHeroDecodeStepPx - 1) / PersistentHeroDecodeStepPx) * PersistentHeroDecodeStepPx
