package com.nuvio.app.features.remote

import com.nuvio.app.features.player.AudioTrack
import com.nuvio.app.features.player.PlayerControlsState
import com.nuvio.app.features.player.desktop.HlsQualityControls
import com.nuvio.app.features.player.desktop.NativePlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The active desktop player as the phone remote sees it: its controls state out, a few control messages in. */
internal object RemotePlayerLink {
    /** The control messages the phone may send, the same ones the player's own on-screen controls send. */
    private val allowed = setOf(
        "back", "toggle", "keyboardSeek10Back", "keyboardSeek10Forward", "volumeChange", "volumeChangeTemporary",
        "scrubFinish", "selectSource", "reloadSources", "playNextEpisode", "skipInterval",
        "selectEpisode", "selectEpisodeStream", "backToEpisodes", "reloadEpisodeStreams",
        "enableP2pForPlayerControls", "cancelP2pForPlayerControls",
        "subtitleSlot", "selectAudioTrack", "setAudioNightMode",
        "setAnimeUpscalerOption", "setAnimeUpscalerMode", "setSvpMode",
        "setPlaybackSpeed", "setEyeFilterEnabled", "setEyeFilterOpacity", "setEyeFilterColor", "setEyeFilterBw", "setGrainFilterEnabled", "selectChapter",
        "subtitleCustomStyleToggle", "selectHlsQuality",
    )

    private val subtitleSlotActions = setOf(
        "selectBuiltInSubtitleTrack", "selectAddonSubtitle",
        "subtitleDelayDelta", "subtitleDelayReset", "subtitleFontSizeDelta", "subtitleBottomOffsetDelta",
        "subtitleFontDelta", "subtitleBoldToggle", "subtitleTextColor",
        "subtitleTextColorRgb", "subtitleTextOpacity", "subtitleOutlineEffectDelta", "subtitleOutlineColor",
        "subtitleOutlineColorRgb", "subtitleOutlineOpacity", "subtitleOutlineThicknessDelta",
        "subtitleAutoSyncReload", "subtitleAutoSyncCapture", "subtitleAutoSyncCue", "subtitleStyleReset",
    )

    /** The on-screen controls the phone may click, by name: the bar's panels and the "More playback controls". */
    private val clickable = mapOf(
        "sources" to "codeineSourcesButton",
        "episodes" to "codeineEpisodesButton",
        "subtitles" to "codeineSubtitlesButton",
        "audio" to "codeineAudioButton",
        "enhance" to "codeineShadersButton",
        "speed" to "codeineSpeedButton",
        "quality" to "codeineQualityButton",
        "eyeFilter" to "codeineEyeFilterButton",
        "chapters" to "codeineChaptersButton",
        "fullscreen" to "codeineFullscreenButton",
        "subtitleTabSubtitles" to "subtitleTabSubtitlesBtn",
        "subtitleTabCustomization" to "subtitleTabCustomizationBtn",
    )

    private val _state = MutableStateFlow<PlayerControlsState?>(null)
    val state: StateFlow<PlayerControlsState?> = _state

    /** The Quality picker, kept apart from [state]: it is not part of the controls state. */
    private val _quality = MutableStateFlow<HlsQualityControls?>(null)
    val quality: StateFlow<HlsQualityControls?> = _quality

    @Volatile
    private var controller: NativePlayerController? = null

    fun publish(from: NativePlayerController, state: PlayerControlsState) {
        controller = from
        _state.value = state
    }

    fun publishQuality(from: NativePlayerController, quality: HlsQualityControls) {
        if (controller !== from) return
        _quality.value = quality
    }

    fun clear(from: NativePlayerController) {
        if (controller !== from) return
        controller = null
        _state.value = null
        _quality.value = null
    }

    /** Audio tracks come from mpv, not the controls state. */
    fun audioTracks(): List<AudioTrack> = runCatching { controller?.getAudioTracks() }.getOrNull().orEmpty()

    /** Position and duration in ms, or null when no player is open. */
    fun progress(): Pair<Long, Long>? = runCatching { controller?.snapshot() }.getOrNull()
        ?.let { it.positionMs to it.durationMs }

    fun send(type: String, value: Double) {
        val activeController = controller ?: return
        if (type in allowed || type in subtitleSlotActions ||
            (type.startsWith("secondary:") && type.removePrefix("secondary:") in subtitleSlotActions &&
                activeController.supportsSecondarySubtitles)
        ) {
            activeController.remoteEvent(type, value)
        }
    }

    fun click(name: String) {
        // The PC's aspect button opens a picker; the phone row keeps cycling like the R key.
        if (name == "aspect") {
            controller?.remoteEvent("resize", 0.0)
            return
        }
        clickable[name]?.let { controller?.remoteClick(it) }
    }

    /** Closes whatever panel is open on the PC, e.g. when the phone's sheet is dismissed. */
    fun closePanels() {
        controller?.closeRemotePanels()
    }
}
