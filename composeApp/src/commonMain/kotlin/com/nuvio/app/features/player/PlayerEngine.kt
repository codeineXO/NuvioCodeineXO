package com.nuvio.app.features.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nuvio.app.features.streams.StreamBadge
import com.nuvio.app.features.streams.StreamSubtitle
import kotlinx.coroutines.flow.StateFlow

interface PlayerEngineController {
    val playbackEngine: AndroidPlaybackEngine? get() = null
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun trySeekTo(positionMs: Long): Boolean {
        seekTo(positionMs)
        return true
    }
    fun seekBy(offsetMs: Long)
    fun retry()
    /** Reloads the current stream with the audio track disabled (e.g. missing ClearKey audio key). */
    fun playWithoutAudio() {}
    fun setPlaybackSpeed(speed: Float)
    fun setMuted(muted: Boolean) {}
    /** Adjusts output volume by [deltaFraction] on a 0..1 scale; true when the platform applied it. */
    fun adjustVolumeBy(deltaFraction: Float): Boolean = false
    fun getAudioTracks(): List<AudioTrack>
    fun getSubtitleTracks(): List<SubtitleTrack>
    fun applyAudioLanguagePreferences(languages: List<String>)
    /** The title's saved audio track name, primed before tracks exist so the engine can open it directly. */
    fun primeStartupAudioName(name: String?) {}
    fun selectAudioTrack(index: Int)
    fun selectSubtitleTrack(index: Int)
    fun setSubtitleUri(url: String)
    /** Subtitles the engine split off the current stream to start it faster; offered like the stream's own. */
    val engineStreamSubtitles: StateFlow<List<StreamSubtitle>>? get() = null
    val supportsSecondarySubtitles: Boolean get() = false
    suspend fun selectSecondarySubtitle(trackId: String?, url: String?): Boolean = false
    fun applySecondarySubtitleStyle(style: SubtitleStyleState, delayMs: Int, useLibass: Boolean) {}
    suspend fun prepareSecondarySubtitleAutoSync(url: String, language: String): SecondarySubtitleSyncResult? = null
    fun loadSecondarySubtitlePreference(key: String): String? = null
    fun saveSecondarySubtitlePreference(key: String, value: String) {}
    fun setAudioUri(url: String) {}
    fun clearExternalSubtitle()
    fun clearExternalSubtitleAndSelect(trackIndex: Int)
    fun applySubtitleStyle(style: SubtitleStyleState, useLibass: Boolean = false) {}
    fun applySubtitlePreferences(
        preferredLanguage: String,
        secondaryPreferredLanguage: String? = null,
        useForcedSubtitles: Boolean,
        autoSelectionApplied: Boolean,
        hasActiveSubtitle: Boolean,
        useCustomSubtitles: Boolean = false,
    ) {}
    fun setSubtitleVisible(visible: Boolean) {}
    fun setSubtitleDelayMs(delayMs: Int) {}
    val supportsAssStyleCustomization: Boolean get() = false
    val rendersAssNatively: Boolean get() = false
    /** Whether [setAudioDelayMs] has an effect; the player hides the audio delay control otherwise. */
    val supportsAudioDelay: Boolean get() = false
    /** Plays the audio [delayMs] later than the video; negative values play it earlier. */
    fun setAudioDelayMs(delayMs: Int) {}
    /** Whether [setAudioAmplificationDb] has an effect; the player hides the amplification control otherwise. */
    val supportsAudioAmplification: Boolean get() = false
    /** Boosts the audio by [db] decibels, from 0 (off) to [AUDIO_AMPLIFICATION_MAX_DB]. */
    fun setAudioAmplificationDb(db: Int) {}
    /** Whether the audio playing now goes through a downmix whose center level [setCenterMixLevelDb] changes. */
    fun isCenterMixActive(): Boolean = false
    /** Center channel level in the downmix, from [CENTER_MIX_LEVEL_MIN_DB] to [CENTER_MIX_LEVEL_MAX_DB]. */
    fun setCenterMixLevelDb(db: Int) {}
    /** Whether [setNightMode] has an effect; the player hides the night mode control otherwise. */
    val supportsNightMode: Boolean get() = false
    /** Lifts dialogue and quiet sounds by the [mode]'s level; [NightMode.OFF] leaves the audio as mixed. */
    fun setNightMode(mode: NightMode) {}
    fun configureIosVideoOutput(settings: PlayerSettingsUiState) {}
    fun updateNowPlayingMetadata(info: PlayerNowPlayingInfo) {}
    fun clearNowPlayingInfo() {}
    fun requestKeyboardFocus() {}

    /** Optional barrier for platforms that must release native resources before their route is removed. */
    fun releaseBeforeNavigation(
        onReleased: () -> Unit,
        onReleaseFailed: (String) -> Unit = {},
    ) {
        onReleased()
    }

    suspend fun getMediaInfo(): PlayerMediaInfo = PlayerMediaInfo()
    /** The loaded file's chapters, unsorted; empty when the engine cannot read them. */
    suspend fun getChapters(): List<PlayerChapter> = emptyList()
}

data class SecondarySubtitleSyncResult(val retimedPath: String?)

enum class PlayerControlsAction {
    ToggleChrome,
    RevealLockedOverlay,
    Back,
    TogglePlayback,
    KeyboardTogglePlayback,
    SeekBack,
    KeyboardSeekBack,
    KeyboardSeek10Back,
    SeekForward,
    KeyboardSeekForward,
    KeyboardSeek10Forward,
    KeyboardFineSeekBack,
    KeyboardFineSeekForward,
    KeyboardVolumeDown,
    KeyboardVolumeUp,
    PictureInPicture,
    ResizeMode,
    Speed,
    Subtitles,
    Audio,
    Sources,
    Episodes,
    OpenExternalPlayer,
    SubmitIntro,
    LockToggle,
    VideoSettings,
    DoubleTapSeekBack,
    DoubleTapSeekForward,
    Minimize,
    Expand,
}

data class PlayerControlSubtitleFonts(
    val label: String = "Font",
    val importLabel: String = "Import font",
    val importHint: String = "",
    val importError: String = "",
    val doneLabel: String = "Done",
    val removeLabel: String = "Remove {name}",
    val importFailed: Boolean = false,
    val items: List<PlayerControlSubtitleFont> = emptyList(),
)

data class PlayerControlSubtitleFont(
    val id: String,
    val label: String,
)

data class PlayerControlResizeModeOption(val value: Int, val label: String)

data class PlayerControlInfoItem(
    val label: String,
    val value: String,
)

data class PlayerControlInfoSection(
    val title: String,
    val logo: String? = null,
    val name: String? = null,
    val subtitle: String? = null,
    val description: String? = null,
    val items: List<PlayerControlInfoItem> = emptyList(),
)

data class PlayerControlChapter(
    val startMs: Long,
    val title: String,
)

@kotlinx.serialization.Serializable
data class PlaybackStatsMetadata(
    val providerLogo: String? = null,
    val streamDescription: String? = null,
    val playbackEngine: String? = null,
    val serverSummary: String? = null,
    val audioLanguage: String? = null,
    val subtitleName: String? = null,
    val subtitleLanguage: String? = null,
    val subtitleSource: String? = null,
    val languageLabel: String = "Language",
    val engineLabel: String = "Player engine",
    val serverLabel: String = "Server",
    val descriptionLabel: String = "Description",
    val subtitleSourceLabel: String = "Source",
)

data class PlayerControlPlaybackState(
    val isPlaying: Boolean = false,
    val isEnded: Boolean = false,
    val isLoading: Boolean = false,
    /** A live stream: no length, only a rewind window behind the live edge. */
    val isLive: Boolean = false,
    val liveLabels: PlayerLiveLabels = PlayerLiveLabels(),
)

/** Localized texts of the live TV controls; grouped to keep PlayerControlsState under the JVM slot limit. */
data class PlayerLiveLabels(
    val live: String = "LIVE",
    val goToLive: String = "Go to live",
    val reconnecting: String = "Reconnecting…",
    val streamLost: String = "The live stream stopped and could not be reconnected.",
)

data class PlayerChapterControls(
    val chapters: List<PlayerControlChapter> = emptyList(),
    val chapterTitleEnabled: Boolean = true,
    val chaptersLabel: String = "Chapters",
    val chaptersPanelTitle: String = "Chapters",
    val chapterRemainingTemplate: String = "{time} left",
)

/**
 * Localized texts for the player's on-screen toast messages. Kept in their own class because PlayerControlsState's
 * constructor is close to the JVM limit of 255 parameter slots.
 */
data class PlayerToastLabels(
    val playing: String = "Playing",
    val paused: String = "Paused",
    val on: String = "On",
    val off: String = "Off",
    val audio: String = "Audio",
    val subtitles: String = "Subtitles",
    val noAudioTracks: String = "No audio tracks available",
    val noSubtitles: String = "No subtitles available",
)

/**
 * Desktop top-left edge button (page back / power) geometry in unzoomed player-page pixels; 0 = unset.
 * Kept outside [PlayerControlsState], whose constructor is already at the JVM parameter limit.
 */
data class PlayerEdgeButtonGeometry(
    val size: Float = 0f,
    val iconSize: Float = 0f,
    val left: Float = 0f,
    val top: Float = 0f,
)

object PlayerEdgeButtonGeometryStore {
    private val state = kotlinx.coroutines.flow.MutableStateFlow(PlayerEdgeButtonGeometry())
    val current: PlayerEdgeButtonGeometry get() = state.value
    fun update(geometry: PlayerEdgeButtonGeometry) {
        state.value = geometry
    }
}

/** Seek preview inputs the player UI needs at runtime. */
data class SeekPreviewRuntimeState(
    val vttUrl: String = "",
    val lookupPending: Boolean = false,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
)

/** Theme colours for the web overlay. Kept apart so PlayerControlsState stays under the JVM 255-slot signature limit. */
data class PlayerControlTheme(
    val themeAccentColor: String = "#2f6fed",
    val themeAccentGradientColors: List<String> = emptyList(),
    val themeAccentStrongColor: String = "#3c7bff",
    val themeOnAccentColor: String = "#ffffff",
    val themeFocusColor: String = "#9ecaff",
    val themeSelectedSurfaceColor: String = "#26384f",
    val themeSelectedSurfaceHoverColor: String = "#2d4565",
    val themeSelectedRingColor: String = "rgba(47, 111, 237, .35)",
    val themeTimelineFillColor: String = "#ffffff",
    val themeTimelineTrackColor: String = "rgba(255, 255, 255, .3)",
    val themeBufferingColor: String = "#ffffff",
    val themeBufferingTrackColor: String = "rgba(255, 255, 255, .35)",
    val themeControlForegroundColor: String = "#ffffff",
    val themeSurfaceElevatedColor: String = "#16171d",
    val themeSurfaceCardColor: String = "rgba(255, 255, 255, .08)",
    val themeSurfacePopoverColor: String = "rgba(255, 255, 255, .08)",
    val themeTextPrimaryColor: String = "#ffffff",
    val themeTextSecondaryColor: String = "rgba(255, 255, 255, .72)",
    val themeTextMutedColor: String = "rgba(255, 255, 255, .60)",
    val themeBorderDefaultColor: String = "rgba(255, 255, 255, .12)",
    val themeDangerColor: String = "#e5484d",
)

data class PlayerControlsState(
    val title: String = "",
    val mediaContentType: MediaContentType = MediaContentType.UNKNOWN,
    val playerUiMode: String = "codeine_xo",
    val seekPreviewEnabled: Boolean = false,
    val seekPreviewWhileDragging: Boolean = true,
    val seekPreviewWhileHovering: Boolean = true,
    val seekPreviewWhileKeyboardSeeking: Boolean = false,
    val seekPreviewThumbnailCount: Int = 5,
    val seekPreviewSizePercent: Int = 100,
    val seekPreviewSource: String = "thumbfast",
    // Grouped: this class is at the JVM 255-slot limit for its default constructor, so new fields go in here.
    val seekPreviewRuntime: SeekPreviewRuntimeState = SeekPreviewRuntimeState(),
    val seekrImdbId: String = "",
    val seekrTmdbId: Int = 0,
    val seekrSeason: Int = 0,
    val seekrEpisode: Int = 0,
    val showSeekbarWhileSeeking: Boolean = true,
    val showRemainingTime: Boolean = false,
    val showPlaybackTimeOverlay: Boolean = false,
    val eyeFilterEnabled: Boolean = false,
    val eyeFilterColor: String = "#000000",
    val eyeFilterOpacity: Float = 0.35f,
    val showTorrentStatsOverlay: Boolean = true,
    val torrentStatsText: String = "",
    val playbackStats: PlayerPlaybackStats? = null,
    val episodeText: String = "",
    val streamTitle: String = "",
    val providerName: String = "",
    val pauseOverlayEnabled: Boolean = true,
    val pauseOverlayWatchingLabel: String = "You're watching",
    val pauseOverlayLogo: String? = null,
    val pauseOverlayEpisodeInfo: String = "",
    val pauseOverlayEpisodeTitle: String = "",
    val pauseOverlayDescription: String = "",
    val resizeModeLabel: String = "Fit",
    /** Picker rows; [PlayerControlResizeModeOption.value] is the [PlayerResizeMode] ordinal. */
    val resizeModeOptions: List<PlayerControlResizeModeOption> = emptyList(),
    val resizeModeValue: Int = 0,
    val resizeModePanelTitle: String = "Aspect ratio",
    val playbackSpeedLabel: String = "1x",
    val holdToSpeedEnabled: Boolean = true,
    val holdToSpeedValue: Float? = 2f,
    val volumeLevel: Float? = null,
    val maxVolumeLevel: Float = 2f,
    val subtitlesLabel: String = "Subs",
    val audioLabel: String = "Audio",
    val sourcesLabel: String = "Sources",
    val episodesLabel: String = "Episodes",
    val externalPlayerLabel: String = "External",
    val playLabel: String = "Play",
    val pauseLabel: String = "Pause",
    val toastLabels: PlayerToastLabels = PlayerToastLabels(),
    val closeLabel: String = "Close player",
    val mutedLabel: String = "",
    val muteLabel: String = "Mute",
    val unmuteLabel: String = "Unmute",
    val showRemainingTimeLabel: String = "Show remaining time",
    val showElapsedTimeLabel: String = "Show elapsed time",
    val volumeLevelLabelFormat: String = "",
    val lockLabel: String = "Lock player controls",
    val unlockLabel: String = "Unlock player controls",
    val submitIntroLabel: String = "Submit Intro",
    val videoSettingsLabel: String = "Video settings",
    val tapToUnlockLabel: String = "Tap to unlock",
    val pipLabel: String = "",
    val pipPlaceholderTitle: String = "",
    val pipRestoreLabel: String = "",
    val pipWindowTitle: String = "",
    val minimizeLabel: String = "Mini player",
    val playbackErrorTitle: String = "Playback error",
    val playbackErrorMessage: String = "",
    val playbackErrorActionLabel: String = "Go back",
    val sourcesPanelTitle: String = "Sources",
    val episodesPanelTitle: String = "Episodes",
    val streamsPanelTitle: String = "Streams",
    val allFilterLabel: String = "All",
    val reloadLabel: String = "Reload",
    val backLabel: String = "Back",
    val panelCloseLabel: String = "Close",
    val cancelLabel: String = "Cancel",
    val playingLabel: String = "Playing",
    val noStreamsLabel: String = "No streams found",
    val noEpisodesLabel: String = "No episodes available",
    val submitIntroPanelTitle: String = "Submit Timestamps",
    val submitIntroSegmentTypeLabel: String = "SEGMENT TYPE",
    val submitIntroSegmentIntroLabel: String = "Intro",
    val submitIntroSegmentRecapLabel: String = "Recap",
    val submitIntroSegmentOutroLabel: String = "Outro",
    val submitIntroStartTimeLabel: String = "START TIME (MM:SS)",
    val submitIntroEndTimeLabel: String = "END TIME (MM:SS)",
    val submitIntroCaptureLabel: String = "Capture",
    val submitIntroSubmitLabel: String = "Submit",
    val p2pConsentTitle: String = "P2P Streaming",
    val p2pConsentBody: String = "",
    val p2pConsentEnableLabel: String = "Enable P2P",
    val p2pConsentCancelLabel: String = "Cancel",
    val speedPanelTitle: String = "Playback Speed",
    val audioTracksPanelTitle: String = "Audio Tracks",
    val noAudioTracksLabel: String = "No audio tracks available",
    val subtitlesPanelTitle: String = "Subtitles",
    val subtitleLanguagesLabel: String = "Languages",
    val subtitleBuiltInTabLabel: String = "Built-in",
    val subtitleAddonsTabLabel: String = "Addons",
    val subtitleStyleTabLabel: String = "Style",
    val forcedLabel: String = "Forced",
    val noneLabel: String = "None",
    val fetchSubtitlesLabel: String = "Tap to fetch subtitles",
    val subtitleDelayLabel: String = "Subtitle Delay",
    val resetLabel: String = "Reset",
    val autoSyncLabel: String = "Auto Sync",
    val reloadSmallLabel: String = "Reload",
    val captureLineLabel: String = "Capture",
    val selectAddonSubtitleFirstLabel: String = "Select an addon subtitle first",
    val loadingSubtitleLinesLabel: String = "Loading subtitle lines...",
    val fontSizeLabel: String = "Font Size",
    val outlineLabel: String = "Outline",
    val boldLabel: String = "Bold",
    val bottomOffsetLabel: String = "Bottom Offset",
    val colorLabel: String = "Color",
    val textOpacityLabel: String = "Text Opacity",
    val outlineColorLabel: String = "Outline Color",
    val fontPicker: PlayerControlSubtitleFonts = PlayerControlSubtitleFonts(),
    val noSubtitleLinesFoundLabel: String = "No subtitle lines found",
    val resetDefaultsLabel: String = "Reset Defaults",
    val onLabel: String = "On",
    val offLabel: String = "Off",
    val theme: PlayerControlTheme = PlayerControlTheme(),
    val playback: PlayerControlPlaybackState = PlayerControlPlaybackState(),
    val isLocked: Boolean = false,
    val lockedOverlayVisible: Boolean = false,
    val controlsVisible: Boolean = true,
    val parentalWarnings: List<ParentalWarning> = emptyList(),
    val showParentalGuide: Boolean = false,
    val showOpeningOverlay: Boolean = false,
    val openingArtwork: String? = null,
    val openingLogo: String? = null,
    val openingTitle: String = "",
    val openingMessage: String? = null,
    val openingProgress: Float? = null,
    val skipPromptVisible: Boolean = false,
    val skipPromptLabel: String = "Skip",
    val skipPromptStartMs: Long = 0L,
    val skipPromptEndMs: Long = 0L,
    val skipPromptDismissed: Boolean = false,
    val nextEpisodeVisible: Boolean = false,
    val nextEpisodeHeaderLabel: String = "Next episode",
    val nextEpisodeTitle: String = "",
    val nextEpisodeThumbnail: String = "",
    val nextEpisodeThumbnailBlurred: Boolean = false,
    val nextEpisodeStatus: String = "",
    val nextEpisodeActionLabel: String = "Play",
    val nextEpisodePlayable: Boolean = false,
    val nextEpisodeIsFiller: Boolean = false,
    val nextEpisodeIsMixed: Boolean = false,
    val nextEpisodeExitLabel: String = "",
    val showSubmitIntro: Boolean = false,
    val showVideoSettings: Boolean = false,
    val showSources: Boolean = false,
    val showEpisodes: Boolean = false,
    val showExternalPlayer: Boolean = false,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val sourceIsLoading: Boolean = false,
    val sourceFilters: List<PlayerControlFilterItem> = emptyList(),
    val sourceItems: List<PlayerControlSourceItem> = emptyList(),
    val sourceReleaseDate: String = "",
    val sourceRating: String = "",
    val sourceIsFiller: Boolean = false,
    val sourceIsMixed: Boolean = false,
    val episodeItems: List<PlayerControlEpisodeItem> = emptyList(),
    val episodeSeasons: List<PlayerControlSeasonItem> = emptyList(),
    val episodeStreamsVisible: Boolean = false,
    val episodeStreamsIsLoading: Boolean = false,
    val selectedEpisodeLabel: String = "",
    val selectedEpisodeReleaseDate: String = "",
    val selectedEpisodeRating: String = "",
    val selectedEpisodeIsFiller: Boolean = false,
    val selectedEpisodeIsMixed: Boolean = false,
    val episodeStreamFilters: List<PlayerControlFilterItem> = emptyList(),
    val episodeStreamItems: List<PlayerControlSourceItem> = emptyList(),
    val blurUnwatchedEpisodes: Boolean = false,
    val unblurEpisodesOnHover: Boolean = false,
    val submitIntroSegmentType: String = "intro",
    val submitIntroStartTime: String = "00:00",
    val submitIntroEndTime: String = "00:00",
    val isSubmitIntroSubmitting: Boolean = false,
    val submitIntroStatusMessage: String = "",
    val showP2pConsent: Boolean = false,
    val subtitleActiveTab: String = "BuiltIn",
    val subtitleLanguageItems: List<PlayerControlSubtitleLanguageItem> = emptyList(),
    val subtitleOptionItems: List<PlayerControlSubtitleOptionItem> = emptyList(),
    val selectedSubtitleLanguageKey: String = "__off__",
    val selectedSubtitleOptionId: String = "",
    val addonSubtitleItems: List<PlayerControlAddonSubtitleItem> = emptyList(),
    val isLoadingAddonSubtitles: Boolean = false,
    val selectedAddonSubtitleId: String = "",
    val useCustomSubtitles: Boolean = false,
    val subtitleAppearance: PlayerControlSubtitleAppearance = PlayerControlSubtitleAppearance(),
    val subtitleDelayMs: Int = 0,
    val hasSelectedAddonSubtitle: Boolean = false,
    val subtitleAutoSyncCapturedPositionMs: Long = -1L,
    val subtitleAutoSyncCues: List<PlayerControlSubtitleCueItem> = emptyList(),
    val subtitleAutoSyncIsLoading: Boolean = false,
    val subtitleAutoSyncErrorMessage: String = "",
    val closeModalsToken: Long = 0L,
    val submitIntroContentKey: String = "",
    val submitIntroSuccessToken: Long = 0L,
    val notificationMessage: String = "",
    val notificationToken: Long = 0L,
    val animeUpscalerEnabled: Boolean = false,
    val animeUpscalerModeIndex: Int = 0,
    val animeUpscalerOption: AnimeUpscalerOption = AnimeUpscalerOption.OFF,
    val svpMotionOption: SvpMotionOption = SvpMotionOption.AUTO,
    val animeUpscalerActive: Boolean = false,
    val isAutoBypassed: Boolean = false,
    val svpMode: String = "auto",
    val svpActive: Boolean = false,
    val svpProfile: String = "",
    val svpAvailable: Boolean = true,
    val audioNightMode: String = NightMode.OFF.settingValue,
    /** Labels for [NightMode.entries], in order. */
    val audioNightModeLabels: List<String> = emptyList(),
    val party: PlayerControlPartyState = PlayerControlPartyState(),
    val badges: List<StreamBadge> = emptyList(),
    val chapterControls: PlayerChapterControls = PlayerChapterControls(),
    val autoSyncedLabel: String = "Auto synced",
    val subtitleSyncState: String = "",
    val subtitleSyncStateLabel: String = "",
    val subtitleSyncStatusTitle: String = "Auto sync status",
    val playbackStatsMetadata: PlaybackStatsMetadata? = null,
) {
    val isPlaying: Boolean get() = playback.isPlaying
    val isEnded: Boolean get() = playback.isEnded
    val isLoading: Boolean get() = playback.isLoading
    val subtitleStyle: SubtitleStyleState get() = subtitleAppearance.style
    val customSubtitleStyleLabel: String get() = subtitleAppearance.customStyleLabel
    val customSubtitleStylingEnabled: Boolean get() = subtitleAppearance.customStylingEnabled
}

data class PlayerControlSubtitleAppearance(
    val style: SubtitleStyleState = SubtitleStyleState.DEFAULT,
    val customStyleLabel: String = "Use custom styling",
    val customStylingEnabled: Boolean = true,
    val slots: PlayerControlSubtitleSlots = PlayerControlSubtitleSlots(),
)

data class PlayerControlSubtitleSlots(
    val supported: Boolean = false,
    val secondarySelected: Boolean = false,
    val secondaryActive: Boolean = false,
    val primaryLabel: String = "",
    val secondaryLabel: String = "",
)

data class PlayerControlFilterItem(
    val id: String = "",
    val label: String = "",
    val isSelected: Boolean = false,
    val isLoading: Boolean = false,
    val hasError: Boolean = false,
)

data class PlayerControlSeasonItem(
    val season: Int = 0,
    val label: String = "",
    val isSelected: Boolean = false,
)

data class PlayerControlSourceBadgeItem(
    val name: String = "",
    val imageURL: String = "",
    val tagColor: String = "",
    val tagStyle: String = "",
    val borderColor: String = "",
)

data class PlayerControlSourceItem(
    val index: Int = 0,
    val filterId: String = "",
    val label: String = "",
    val subtitle: String = "",
    val addonName: String = "",
    val addonLogo: String = "",
    val showAddonLogo: Boolean = false,
    val isCurrent: Boolean = false,
    val isEnabled: Boolean = true,
    val badges: List<PlayerControlSourceBadgeItem> = emptyList(),
    val formattedSize: String = "",
    val badgePlacement: String = "BOTTOM",
)

data class PlayerControlEpisodeItem(
    val index: Int = 0,
    val id: String = "",
    val title: String = "",
    val code: String = "",
    val overview: String = "",
    val thumbnail: String = "",
    val released: String = "",
    val rating: String = "",
    val season: Int = 0,
    val episode: Int = 0,
    val isCurrent: Boolean = false,
    val isWatched: Boolean = false,
    val isFiller: Boolean = false,
    val isMixed: Boolean = false,
)

data class PlayerControlAddonSubtitleItem(
    val index: Int = 0,
    val id: String = "",
    val display: String = "",
    val language: String = "",
    val languageLabel: String = "",
    val addonName: String = "",
    val isSelected: Boolean = false,
)

data class PlayerControlSubtitleLanguageItem(
    val key: String = "",
    val label: String = "",
    val count: Int = 0,
    val isSelected: Boolean = false,
)

data class PlayerControlSubtitleOptionItem(
    val id: String = "",
    val languageKey: String = "",
    val kind: String = "",
    val index: Int = 0,
    val sourceLabel: String = "",
    val title: String = "",
    val metadata: String = "",
    val formatBadge: String = "",
    val isSelected: Boolean = false,
    val isAutoSynced: Boolean = false,
)

data class PlayerControlSubtitleCueItem(
    val index: Int = 0,
    val timeMs: Long = 0L,
    val timeLabel: String = "",
    val text: String = "",
)

internal fun sanitizePlaybackHeaders(headers: Map<String, String>?): Map<String, String> {
    val rawHeaders = headers ?: return emptyMap()
    if (rawHeaders.isEmpty()) return emptyMap()

    val sanitized = LinkedHashMap<String, String>(rawHeaders.size)
    rawHeaders.forEach { (rawKey, rawValue) ->
        val key = rawKey.trim()
        val value = rawValue.trim()
        if (key.isEmpty() || value.isEmpty()) return@forEach
        if (key.equals("Range", ignoreCase = true)) return@forEach
        sanitized[key] = value
    }
    return sanitized
}

internal fun sanitizePlaybackResponseHeaders(headers: Map<String, String>?): Map<String, String> {
    val rawHeaders = headers ?: return emptyMap()
    if (rawHeaders.isEmpty()) return emptyMap()

    val sanitized = LinkedHashMap<String, String>(rawHeaders.size)
    rawHeaders.forEach { (rawKey, rawValue) ->
        val key = rawKey.trim()
        val value = rawValue.trim()
        if (key.isEmpty() || value.isEmpty()) return@forEach
        sanitized[key] = value
    }
    return sanitized
}

@Composable
expect fun PlatformPlayerSurface(
    sourceUrl: String,
    sourceAudioUrl: String? = null,
    sourceHeaders: Map<String, String> = emptyMap(),
    sourceResponseHeaders: Map<String, String> = emptyMap(),
    // ClearKey DRM pairs (`kid:key,kid:key`, hex) of the stream, or null.
    clearKeys: String? = null,
    externalSubtitles: List<com.nuvio.app.features.streams.StreamSubtitle> = emptyList(),
    streamType: String? = null,
    useYoutubeChunkedPlayback: Boolean = false,
    modifier: Modifier = Modifier,
    playWhenReady: Boolean = true,
    initialPositionMs: Long? = null,
    initialPositionRequestKey: String? = null,
    resizeMode: PlayerResizeMode = PlayerResizeMode.Fit,
    playbackEngine: AndroidPlaybackEngine? = null,
    useNativeController: Boolean = false,
    playerControlsState: PlayerControlsState = PlayerControlsState(),
    onPlayerControlsAction: (PlayerControlsAction) -> Boolean = { false },
    onPlayerControlsEvent: (String, Double) -> Boolean = { _, _ -> false },
    onPlayerControlsScrubChange: (Long) -> Boolean = { false },
    onPlayerControlsScrubFinished: (Long) -> Boolean = { false },
    onInitialPositionHandled: (key: String, handled: Boolean) -> Unit = { _, _ -> },
    onControllerReady: (PlayerEngineController) -> Unit,
    onSnapshot: (PlayerPlaybackSnapshot) -> Unit,
    onError: (String?) -> Unit,
    sourceAvailable: Boolean = true,
)
