package com.nuvio.app.features.library

import com.nuvio.app.features.details.MetaDetails
import com.nuvio.app.features.watched.WatchedItem
import com.nuvio.app.features.watched.isEpisode
import com.nuvio.app.features.watched.watchedItemKeys
import com.nuvio.app.features.watched.watchedItemTypeAliases
import com.nuvio.app.core.i18n.localizedMediaTypeLabel
import kotlinx.serialization.Serializable

/** Section key prefix for the Library "Watched" view; never collides with saved-list keys. */
internal const val WATCHED_LIBRARY_SECTION_PREFIX = "watched:"

/**
 * Library cards for the Watched view: movies (and other title-level watched items) plus series that are
 * fully watched. Partially watched series stay out. Each title appears once; its "added" time is the
 * latest time it, or one of its episodes, was marked watched.
 *
 * Tracking providers (Trakt, Simkl, MDBList) put the show's name, and sometimes its poster, on episode
 * records ([episodeRecordsCarryShowInfo]); Nuvio's own records carry the episode's title and still instead.
 * A title still without a name is listed in [WatchedLibraryProjection.needsMeta]. With [placeholders] it is
 * listed at its final place with a blank name until [knownMeta] names it, so a name landing never shifts the
 * cards after it; without, or once its lookup is in [failedKeys], it is left out until [knownMeta] names it.
 * A missing poster alone is not looked up: the card shows its placeholder.
 */
internal fun buildWatchedLibraryProjection(
    items: List<WatchedItem>,
    fullyWatchedSeriesKeys: Set<String>,
    episodeRecordsCarryShowInfo: Boolean,
    knownMeta: Map<String, WatchedLibraryMeta> = emptyMap(),
    failedKeys: Set<String> = emptySet(),
    placeholders: Boolean = false,
    sectionTitle: (String) -> String,
): WatchedLibraryProjection {
    val groups = LinkedHashMap<String, WatchedTitleGroup>()
    items.forEach { item ->
        val id = item.id.trim()
        if (id.isBlank()) return@forEach
        val canonicalType = canonicalWatchedType(item.type)
        val key = "$canonicalType:$id"
        val group = groups.getOrPut(key) { WatchedTitleGroup(id = id, type = item.type.trim(), canonicalType = canonicalType) }
        group.latestMarkedAt = maxOf(group.latestMarkedAt, item.markedAtEpochMs)
        if (!item.isEpisode) {
            val current = group.titleItem
            if (current == null || item.markedAtEpochMs > current.markedAtEpochMs) group.titleItem = item
        } else if (episodeRecordsCarryShowInfo) {
            val current = group.episodeItem
            if (current == null || item.markedAtEpochMs > current.markedAtEpochMs) group.episodeItem = item
        }
    }

    val needsMeta = ArrayList<WatchedLibraryMetaRequest>()
    val titleKeys = HashSet<String>()
    val byType = LinkedHashMap<String, MutableList<LibraryItem>>()
    groups.forEach { (key, group) ->
        val titleItem = group.titleItem
        val fullyWatched = group.canonicalType != "movie" &&
            watchedItemKeys(group.type, group.id).any(fullyWatchedSeriesKeys::contains)
        if (titleItem == null && !fullyWatched) return@forEach
        titleKeys += key
        val episodeItem = group.episodeItem
        val recordName = titleItem?.name?.takeIf { it.isNotBlank() } ?: episodeItem?.name?.takeIf { it.isNotBlank() }
        // Independent of [knownMeta], so the request list stays stable while lookups land.
        if (recordName == null) needsMeta += WatchedLibraryMetaRequest(key = key, type = group.type, id = group.id)
        val meta = knownMeta[key]
        val name = recordName ?: meta?.name?.takeIf { it.isNotBlank() }
            ?: WatchedPlaceholderName.takeIf { placeholders && key !in failedKeys }
            ?: return@forEach
        val poster = titleItem?.poster?.takeIf { it.isNotBlank() }
            ?: episodeItem?.poster?.takeIf { it.isNotBlank() }
            ?: meta?.poster
        byType.getOrPut(group.canonicalType) { ArrayList() } += LibraryItem(
            id = group.id,
            type = group.type,
            name = name,
            poster = poster,
            releaseInfo = titleItem?.releaseInfo?.takeIf { it.isNotBlank() }
                ?: episodeItem?.releaseInfo?.takeIf { it.isNotBlank() }
                ?: meta?.releaseInfo,
            genres = meta?.genres.orEmpty(),
            imdbId = group.id.takeIf { it.startsWith("tt") },
            trackingProviderId = titleItem?.trackingProviderId,
            trackingProviderItemId = titleItem?.trackingProviderItemId,
            trackingSourceUrl = titleItem?.trackingSourceUrl,
            savedAtEpochMs = group.latestMarkedAt,
        )
    }

    val sections = byType.entries
        .sortedBy { (type, _) -> WatchedTypeOrder.indexOf(type).takeIf { it >= 0 } ?: WatchedTypeOrder.size }
        .map { (type, sectionItems) ->
            LibrarySection(
                type = WATCHED_LIBRARY_SECTION_PREFIX + type,
                displayTitle = sectionTitle(type),
                items = sectionItems,
            )
        }
    return WatchedLibraryProjection(sections = sections, needsMeta = needsMeta, titleKeys = titleKeys)
}

internal data class WatchedLibraryProjection(
    val sections: List<LibrarySection>,
    val needsMeta: List<WatchedLibraryMetaRequest>,
    /** Keys of every title the history lists, named or not; what [LibraryWatchedMetaCache] keeps on disk. */
    val titleKeys: Set<String> = emptySet(),
)

internal data class WatchedLibraryMetaRequest(
    val key: String,
    val type: String,
    val id: String,
)

@Serializable
internal data class WatchedLibraryMeta(
    val name: String,
    val poster: String?,
    val releaseInfo: String?,
    val genres: List<String>,
    /** When it was looked up; 0 (unknown) counts as due a refresh. */
    val fetchedAtEpochMs: Long = 0L,
)

internal fun MetaDetails.toWatchedLibraryMeta(fetchedAtEpochMs: Long): WatchedLibraryMeta =
    WatchedLibraryMeta(
        name = name,
        poster = poster,
        releaseInfo = releaseInfo,
        genres = genres,
        fetchedAtEpochMs = fetchedAtEpochMs,
    )

private class WatchedTitleGroup(
    val id: String,
    val type: String,
    val canonicalType: String,
) {
    var titleItem: WatchedItem? = null
    /** Latest episode record, kept only when episode records carry the show's name. */
    var episodeItem: WatchedItem? = null
    var latestMarkedAt: Long = Long.MIN_VALUE
}

/** "film" files with "movie", and every series alias (anime included) with "series", as watched keys do. */
private fun canonicalWatchedType(type: String): String = watchedItemTypeAliases(type).first().lowercase()

/** The lookup request for a Watched card's details, keyed as [buildWatchedLibraryProjection] keys titles. */
internal fun LibraryItem.watchedLibraryMetaRequest(): WatchedLibraryMetaRequest =
    WatchedLibraryMetaRequest(key = "${canonicalWatchedType(type)}:${id.trim()}", type = type, id = id)

/** Name of a Watched card whose title is still being looked up; the card shows a skeleton. */
internal const val WatchedPlaceholderName = ""

private val WatchedTypeOrder = listOf("movie", "series")

/** Everything the Watched list is built from; a new value means a rebuild. */
internal data class WatchedLibraryBuildInput(
    val items: List<WatchedItem>,
    val fullyWatchedSeriesKeys: Set<String>,
    val episodeRecordsCarryShowInfo: Boolean,
    val knownMeta: Map<String, WatchedLibraryMeta>,
    val failedKeys: Set<String>,
    val placeholders: Boolean,
    val sortOption: LibrarySortOption,
    /** The watched history has loaded, so its titles are all of them. */
    val historyLoaded: Boolean,
    /** Profile the history belongs to. */
    val profileId: Int,
)

/** A built Watched list: its projection, its sections sorted, and the [input] it was built from. */
internal class WatchedLibraryBuild(
    val input: WatchedLibraryBuildInput,
    val projection: WatchedLibraryProjection,
    val sections: List<LibrarySection>,
)

internal fun buildWatchedLibrary(input: WatchedLibraryBuildInput): WatchedLibraryBuild {
    val projection = buildWatchedLibraryProjection(
        items = input.items,
        fullyWatchedSeriesKeys = input.fullyWatchedSeriesKeys,
        episodeRecordsCarryShowInfo = input.episodeRecordsCarryShowInfo,
        knownMeta = input.knownMeta,
        failedKeys = input.failedKeys,
        placeholders = input.placeholders,
        sectionTitle = ::localizedMediaTypeLabel,
    )
    return WatchedLibraryBuild(
        input = input,
        projection = projection,
        sections = sortLibrarySections(projection.sections, input.sortOption, LibrarySourceMode.LOCAL),
    )
}
