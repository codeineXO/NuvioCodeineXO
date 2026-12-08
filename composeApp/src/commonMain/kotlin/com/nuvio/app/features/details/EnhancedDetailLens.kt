package com.nuvio.app.features.details

/**
 * Tabs of the enhanced details page. [Main] is the full hero page (episodes for series, the hero
 * alone for movies); every other lens shows a subset of the configured meta sections.
 */
internal enum class EnhancedDetailLens(val sectionKeys: Set<MetaScreenSectionKey>) {
    Main(emptySet()),
    Details(setOf(MetaScreenSectionKey.DETAILS)),
    Networks(setOf(MetaScreenSectionKey.PRODUCTION)),
    Cast(setOf(MetaScreenSectionKey.CAST)),
    Trailers(setOf(MetaScreenSectionKey.TRAILERS)),
    Related(setOf(MetaScreenSectionKey.MORE_LIKE_THIS, MetaScreenSectionKey.COLLECTION)),
    Comments(setOf(MetaScreenSectionKey.COMMENTS)),

    /** The metadata provenance panel; shown when the meta screen setting enables it. */
    Info(emptySet()),
}

/**
 * [Main] first, then each lens with at least one enabled section that has content, ordered by
 * where its first section sits in the user's meta screen order, then [Info] when [showInfo].
 */
internal fun enhancedDetailLenses(
    items: List<MetaScreenSectionItem>,
    showInfo: Boolean = false,
    hasContent: (MetaScreenSectionKey) -> Boolean,
): List<EnhancedDetailLens> {
    val visibleKeys = items.filter { it.enabled && hasContent(it.key) }.map { it.key }
    val secondary = EnhancedDetailLens.entries
        .filter { it != EnhancedDetailLens.Main && it != EnhancedDetailLens.Info }
        .mapNotNull { lens ->
            visibleKeys.indexOfFirst { it in lens.sectionKeys }.takeIf { it >= 0 }?.let { lens to it }
        }
        .sortedBy { it.second }
        .map { it.first }
    return listOf(EnhancedDetailLens.Main) + secondary + listOfNotNull(EnhancedDetailLens.Info.takeIf { showInfo })
}

/** Where keyboard focus lands after a lens switch. */
internal enum class EnhancedLensFocus { None, Tabs, Primary, Content }
