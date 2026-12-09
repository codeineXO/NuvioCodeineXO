package com.nuvio.app.features.player

import com.nuvio.app.isDesktop

/** The add-on says this is a live channel. Desktop only: other platforms keep their own handling. */
internal val PlayerScreenRuntime.liveContentHint: Boolean
    get() = isDesktop && LivePlaybackDetection.isLiveContentType(
        parentMetaType = parentMetaType,
        contentType = contentType,
        seasonNumber = activeSeasonNumber,
        episodeNumber = activeEpisodeNumber,
    )

/**
 * Whether the current playback is live TV: the engine's verdict once the source is open, the
 * add-on's type until then. Live playback keeps no progress, sends no scrobbles and has no resume.
 */
internal val PlayerScreenRuntime.isLivePlayback: Boolean
    get() {
        if (!isDesktop) return false
        val verdict = liveEngineVerdict?.takeIf { (key, _) -> key == activePlaybackKey }?.second
        return verdict ?: liveContentHint
    }

/**
 * Records the engine's verdict once per playback; later snapshots (a reconnect's reload) never flip it.
 * The one exception: a guess from a missing length gives way to the engine's own verdict, since some
 * recordings report no length for a moment after opening.
 */
internal fun PlayerScreenRuntime.recordLiveEngineVerdict(snapshot: PlayerPlaybackSnapshot, playbackKey: PlaybackKey) {
    if (!isDesktop) return
    val recorded = liveEngineVerdict?.first == playbackKey
    if (recorded && (liveEngineVerdictSettled || snapshot.isLiveStream == null)) return
    val verdict = LivePlaybackDetection.engineVerdict(snapshot) ?: return
    liveEngineVerdict = playbackKey to verdict
    liveEngineVerdictSettled = snapshot.isLiveStream != null
}
