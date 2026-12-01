package com.nuvio.app.features.streams

import com.nuvio.app.features.details.MetaVideo

/** Previous/next episode targets for the stream page's episode pill; a null side is disabled. */
data class StreamEpisodeStepper(
    val previous: MetaVideo?,
    val next: MetaVideo?,
    /** Every episode for the pill's dropdown, in viewing order with specials last. */
    val episodes: List<MetaVideo>,
    val onSelect: (MetaVideo) -> Unit,
)

internal object StreamEpisodeOrder {
    fun all(videos: List<MetaVideo>, hideFillers: Boolean): List<MetaVideo> = videos
        .filter { it.episode != null && (!hideFillers || !(it.isFiller && !it.isMixed)) }
        .distinctBy { (it.season ?: 1) to it.episode }
        .sortedWith(
            compareBy<MetaVideo> { (it.season ?: 1).let { season -> if (season <= 0) Int.MAX_VALUE else season } }
                .thenBy { it.episode },
        )

    /**
     * The episode before or after [season]/[episode]. Crosses seasons; specials (season 0) are only
     * stepped through while already in them. With [hideFillers], pure filler episodes are skipped.
     */
    fun adjacent(
        videos: List<MetaVideo>,
        season: Int,
        episode: Int,
        forward: Boolean,
        hideFillers: Boolean,
    ): MetaVideo? {
        val inSpecials = season == 0
        val ordered = videos
            .filter { it.episode != null && ((it.season ?: 1) == 0) == inSpecials }
            .distinctBy { (it.season ?: 1) to it.episode }
            .sortedWith(compareBy<MetaVideo> { it.season ?: 1 }.thenBy { it.episode })
        val currentIndex = ordered.indexOfFirst { (it.season ?: 1) == season && it.episode == episode }
        if (currentIndex < 0) return null
        val candidates = if (forward) {
            ordered.subList(currentIndex + 1, ordered.size)
        } else {
            ordered.subList(0, currentIndex).asReversed()
        }
        return candidates.firstOrNull { !hideFillers || !(it.isFiller && !it.isMixed) }
    }
}
