package com.nuvio.app.features.player

/**
 * Decides whether a playback is live TV. The add-on's type is the first hint; once the engine has
 * opened the source its length settles it: a live stream has none, a recording does.
 */
internal object LivePlaybackDetection {
    private val liveMetaTypes = setOf("channel", "tv")

    /** Add-on types used for live channels. A season or episode number means a show, whatever the type says. */
    fun isLiveContentType(
        parentMetaType: String?,
        contentType: String?,
        seasonNumber: Int?,
        episodeNumber: Int?,
    ): Boolean {
        if (seasonNumber != null || episodeNumber != null) return false
        return listOf(parentMetaType, contentType).any { type -> type?.trim()?.lowercase() in liveMetaTypes }
    }

    /**
     * The engine's answer once the source is open and playing: its own verdict when it has one (the
     * manifest, or a duration that keeps growing), else true for a source without a length. Null while
     * it is still opening or cannot tell yet.
     */
    fun engineVerdict(snapshot: PlayerPlaybackSnapshot): Boolean? {
        val opened = !snapshot.isLoading && !snapshot.isEnded &&
            (snapshot.isPlaying || snapshot.positionMs > 0L)
        if (!opened) return null
        snapshot.isLiveStream?.let { return it }
        // A length is no proof of a recording: mpv grows a live stream's duration as it reads ahead.
        return if (snapshot.durationMs <= 0L) true else null
    }
}
