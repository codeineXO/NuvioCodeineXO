const root = document.getElementById("playerRoot");
const seek = document.getElementById("seek");
const positionLabel = document.getElementById("position");
const durationLabel = document.getElementById("duration");
const timeLabel = document.getElementById("timeLabel");
const volumeControl = document.getElementById("volumeControl");
const volumeButton = document.getElementById("volumeButton");
const volumeIcon = document.getElementById("volumeIcon");
const volumeSlider = document.getElementById("volumeSlider");
const bufferingStatus = document.getElementById("bufferingStatus");
const playbackError = document.getElementById("playbackError");
const playbackErrorTitle = document.getElementById("playbackErrorTitle");
const playbackErrorMessage = document.getElementById("playbackErrorMessage");
const playbackErrorAction = document.getElementById("playbackErrorAction");
const playbackErrorActionLabel = document.getElementById("playbackErrorActionLabel");
const playbackErrorBackButton = document.getElementById("playbackErrorBackButton");
const pauseMetadataOverlay = document.getElementById("pauseMetadataOverlay");
const pauseClock = document.getElementById("pauseClock");
const pauseWatchingLabel = document.getElementById("pauseWatchingLabel");
const pauseLogo = document.getElementById("pauseLogo");
const pauseTitle = document.getElementById("pauseTitle");
const pauseEpisodeInfo = document.getElementById("pauseEpisodeInfo");
const pauseEpisodeTitle = document.getElementById("pauseEpisodeTitle");
const pauseDescription = document.getElementById("pauseDescription");
const toggle = document.getElementById("toggle");
const toggleIcon = document.getElementById("toggleIcon");
const toggleLabel = document.getElementById("toggleLabel");
const nextEpisodeButton = document.getElementById("nextEpisodeButton");
const nextEpisodeButtonLabel = document.getElementById("nextEpisodeButtonLabel");
const fullscreenButton = document.getElementById("fullscreenButton");
const pipButton = document.getElementById("pipButton");
const miniPlayerButton = document.getElementById("miniPlayerButton");
const fullscreenIcon = document.getElementById("fullscreenIcon");
const title = document.getElementById("title");
const episode = document.getElementById("episode");
const playbackMetadata = document.querySelector(".metadata");
const streamTitle = document.getElementById("streamTitle");
const providerName = document.getElementById("providerName");
const playerBadges = document.getElementById("playerBadges");
const codeinePlayerBadges = document.getElementById("codeinePlayerBadges");
const resizeLabel = document.getElementById("resizeLabel");
const speedLabel = document.getElementById("speedLabel");
const subtitlesLabel = document.getElementById("subtitlesLabel");
const audioLabel = document.getElementById("audioLabel");
const sourcesLabel = document.getElementById("sourcesLabel");
const episodesLabel = document.getElementById("episodesLabel");
const submitIntroButton = document.getElementById("submitIntroButton");
const videoSettingsButton = document.getElementById("videoSettingsButton");
const shadersButton = document.getElementById("shadersButton");
const backButton = document.getElementById("backButton");
const codeineBackButton = document.getElementById("codeineBackButton");
const codeineTitle = document.getElementById("codeineTitle");
const codeineEpisode = document.getElementById("codeineEpisode");
const codeineToggle = document.getElementById("codeineToggle");
const codeineToggleIcon = document.getElementById("codeineToggleIcon");
const codeineVolumeControl = document.getElementById("codeineVolumeControl");
const codeineVolumeButton = document.getElementById("codeineVolumeButton");
const codeineVolumeIcon = document.getElementById("codeineVolumeIcon");
const codeineVolumeSlider = document.getElementById("codeineVolumeSlider");
const codeineTimeLabel = document.getElementById("codeineTimeLabel");
const codeineSeekContainer = document.getElementById("codeineSeekContainer");
const codeinePosition = document.getElementById("codeinePosition");
const codeineDuration = document.getElementById("codeineDuration");
const codeineSeekPreview = document.getElementById("codeineSeekPreview");
const seekFilmstripCarousel = document.getElementById("seekFilmstripCarousel");
const previewTiles = [
  document.getElementById("previewTile0"),
  document.getElementById("previewTile1"),
  document.getElementById("previewTile2"),
  document.getElementById("previewTile3"),
  document.getElementById("previewTile4")
];
const seekPreviewPill = document.getElementById("seekPreviewPill");
const seekChapterLabel = document.getElementById("seekChapterLabel");
const codeineNextEpisodeButton = document.getElementById("codeineNextEpisodeButton");
const codeineQuickDrawer = document.getElementById("codeineQuickDrawer");
const codeineDrawerItems = document.getElementById("codeineDrawerItems");
const codeineDrawerButton = document.getElementById("codeineDrawerButton");
const codeineEpisodesButton = document.getElementById("codeineEpisodesButton");
const codeinePipButton = document.getElementById("codeinePipButton");
const codeineMiniPlayerButton = document.getElementById("codeineMiniPlayerButton");
const codeineSourcesButton = document.getElementById("codeineSourcesButton");
const codeineSubtitlesButton = document.getElementById("codeineSubtitlesButton");
const codeineAudioButton = document.getElementById("codeineAudioButton");
const codeineShadersButton = document.getElementById("codeineShadersButton");
const codeineStatsButton = document.getElementById("codeineStatsButton");
const statsButton = document.getElementById("statsButton");
const playbackStatsOverlay = document.getElementById("playbackStatsOverlay");
const playbackStatsCloseBtn = document.getElementById("playbackStatsCloseBtn");
const playbackStatsContent = document.getElementById("playbackStatsContent");
const codeineSpeedButton = document.getElementById("codeineSpeedButton");
const codeineResizeButton = document.getElementById("codeineResizeButton");
const codeineFullscreenButton = document.getElementById("codeineFullscreenButton");
const codeineFullscreenIcon = document.getElementById("codeineFullscreenIcon");
const eyeFilterButton = document.getElementById("eyeFilterButton");
const codeineEyeFilterButton = document.getElementById("codeineEyeFilterButton");
const eyeFilterOverlay = document.getElementById("eyeFilterOverlay");
const eyeFilterModal = document.getElementById("eyeFilterModal");
const eyeFilterCloseButton = document.getElementById("eyeFilterCloseButton");
const eyeFilterToggleSwitch = document.getElementById("eyeFilterToggleSwitch");
const eyeFilterOpacitySlider = document.getElementById("eyeFilterOpacitySlider");
const eyeFilterOpacityValue = document.getElementById("eyeFilterOpacityValue");
const eyeFilterPresetBlack = document.getElementById("eyeFilterPresetBlack");
const eyeFilterPresetNavy = document.getElementById("eyeFilterPresetNavy");
const eyeFilterPresetBw = document.getElementById("eyeFilterPresetBw");
const eyeFilterPresetGrain = document.getElementById("eyeFilterPresetGrain");
const grainFilterToggleSwitch = document.getElementById("grainFilterToggleSwitch");
const eyeFilterCustomToggle = document.getElementById("eyeFilterCustomToggle");
const eyeFilterCustomPicker = document.getElementById("eyeFilterCustomPicker");
const eyeFilterHueSlider = document.getElementById("eyeFilterHueSlider");
const eyeFilterHueValue = document.getElementById("eyeFilterHueValue");
const eyeFilterSatSlider = document.getElementById("eyeFilterSatSlider");
const eyeFilterSatValue = document.getElementById("eyeFilterSatValue");
const eyeFilterBriSlider = document.getElementById("eyeFilterBriSlider");
const eyeFilterBriValue = document.getElementById("eyeFilterBriValue");
const eyeFilterHexInput = document.getElementById("eyeFilterHexInput");
const openingOverlay = document.getElementById("openingOverlay");
const openingArtwork = document.getElementById("openingArtwork");
const openingBackButton = document.getElementById("openingBackButton");
const openingFullscreenButton = document.getElementById("openingFullscreenButton");
const openingFullscreenIcon = document.getElementById("openingFullscreenIcon");
const openingLogoSlot = document.getElementById("openingLogoSlot");
const openingLogoBase = document.getElementById("openingLogoBase");
const openingLogoFillClip = document.getElementById("openingLogoFillClip");
const openingLogoFill = document.getElementById("openingLogoFill");
const openingTitle = document.getElementById("openingTitle");
const openingSpinner = document.getElementById("openingSpinner");
const openingLoadingIndicator = window.createLoadingIndicator(openingSpinner);
const bufferingLoadingIndicator = window.createLoadingIndicator(bufferingStatus.querySelector("canvas"));
const openingStatus = document.getElementById("openingStatus");
const openingMessage = document.getElementById("openingMessage");
const openingProgressTrack = document.getElementById("openingProgressTrack");
const openingProgressBar = document.getElementById("openingProgressBar");
const parentalGuide = document.getElementById("parentalGuide");
const parentalGuideLine = document.getElementById("parentalGuideLine");
const parentalGuideList = document.getElementById("parentalGuideList");
const skipPrompt = document.getElementById("skipPrompt");
const skipPromptLabel = document.getElementById("skipPromptLabel");
const skipPromptProgress = document.getElementById("skipPromptProgress");
const nextEpisodeCard = document.getElementById("nextEpisodeCard");
const nextEpisodeThumb = document.getElementById("nextEpisodeThumb");
const nextEpisodeHeader = document.getElementById("nextEpisodeHeader");
const nextEpisodeFillerBadge = document.getElementById("nextEpisodeFillerBadge");
const nextEpisodeMixedBadge = document.getElementById("nextEpisodeMixedBadge");
const nextEpisodeTitle = document.getElementById("nextEpisodeTitle");
const nextEpisodeStatus = document.getElementById("nextEpisodeStatus");
const nextEpisodeAction = document.getElementById("nextEpisodeAction");
const nextEpisodeExit = document.getElementById("nextEpisodeExit");
const nextEpisodeExitLabel = document.getElementById("nextEpisodeExitLabel");
const sourcesButton = document.getElementById("sourcesButton");
const episodesButton = document.getElementById("episodesButton");
const chaptersButton = document.getElementById("chaptersButton");
const codeineChaptersButton = document.getElementById("codeineChaptersButton");
const chaptersLabel = document.getElementById("chaptersLabel");
const seekFeedback = document.getElementById("seekFeedback");
const chapterTitle = document.getElementById("chapterTitle");
const codeineChapterTitle = document.getElementById("codeineChapterTitle");
const chapterMarks = document.getElementById("chapterMarks");
const chaptersModal = document.getElementById("chaptersModal");
const chaptersPanelTitle = document.getElementById("chaptersPanelTitle");
const chaptersCloseButton = document.getElementById("chaptersCloseButton");
const chapterList = document.getElementById("chapterList");
const audioModal = document.getElementById("audioModal");
const audioCloseButton = document.getElementById("audioCloseButton");
const subtitleModal = document.getElementById("subtitleModal");
const subtitleCloseButton = document.getElementById("subtitleCloseButton");
const subtitleTabFilter = document.getElementById("subtitleTabFilter");
const subtitleTabSubtitlesBtn = document.getElementById("subtitleTabSubtitlesBtn");
const subtitleTabCustomizationBtn = document.getElementById("subtitleTabCustomizationBtn");
const subtitleImportBtn = document.getElementById("subtitleImportBtn");
const subtitleImportBtnOfficial = document.getElementById("subtitleImportBtnOfficial");
const subtitleDropOverlay = document.getElementById("subtitleDropOverlay");
const speedModal = document.getElementById("speedModal");
const speedCloseButton = document.getElementById("speedCloseButton");
const qualityModal = document.getElementById("qualityModal");
const qualityCloseButton = document.getElementById("qualityCloseButton");
const qualityOptionList = document.getElementById("qualityOptionList");
const qualityPanelTitle = document.getElementById("qualityPanelTitle");
const qualityButton = document.getElementById("qualityButton");
const codeineQualityButton = document.getElementById("codeineQualityButton");
const speedOptionList = document.getElementById("speedOptionList");
const speedPanelTitle = document.getElementById("speedPanelTitle");
const aspectModal = document.getElementById("aspectModal");
const aspectCloseButton = document.getElementById("aspectCloseButton");
const aspectOptionList = document.getElementById("aspectOptionList");
const aspectPanelTitle = document.getElementById("aspectPanelTitle");
const shaderModal = document.getElementById("shaderModal");
const shaderCloseButton = document.getElementById("shaderCloseButton");
const shaderOptionList = document.getElementById("shaderOptionList");
const shaderPanelTitle = document.getElementById("shaderPanelTitle");
const audioPanelTitle = document.getElementById("audioPanelTitle");
const audioTrackList = document.getElementById("audioTrackList");
const audioNightModeToggle = document.getElementById("audioNightModeToggle");
const subtitleTrackList = document.getElementById("subtitleTrackList");
const subtitlePanelTitle = document.getElementById("subtitlePanelTitle");
const subtitleSyncStatus = document.getElementById("subtitleSyncStatus");
const subtitleLanguageRailTitle = document.getElementById("subtitleLanguageRailTitle");
const subtitleOptionsRailTitle = document.getElementById("subtitleOptionsRailTitle");
const subtitleStyleRail = document.getElementById("subtitleStyleRail");
const subtitleStyleRailTitle = document.getElementById("subtitleStyleRailTitle");
const addonSubtitleList = document.getElementById("addonSubtitleList");
const subtitleStylePanel = document.getElementById("subtitleStylePanel");
const customSubtitleStyleLabel = document.getElementById("customSubtitleStyleLabel");
const customSubtitleStyleToggle = document.getElementById("customSubtitleStyleToggle");
const customSubtitleStyleControls = document.getElementById("customSubtitleStyleControls");
let pendingCustomSubtitleStyling = null;
let pendingCustomSubtitleStylingTimer = 0;
const subtitleDelayLabel = document.getElementById("subtitleDelayLabel");
const subtitleDelayMinus = document.getElementById("subtitleDelayMinus");
const subtitleDelayValue = document.getElementById("subtitleDelayValue");
const subtitleDelayPlus = document.getElementById("subtitleDelayPlus");
const subtitleDelayReset = document.getElementById("subtitleDelayReset");
const autoSyncLabel = document.getElementById("autoSyncLabel");
const autoSyncReload = document.getElementById("autoSyncReload");
const autoSyncCapture = document.getElementById("autoSyncCapture");
const autoSyncStatus = document.getElementById("autoSyncStatus");
const autoSyncCueList = document.getElementById("autoSyncCueList");
const fontSizeLabel = document.getElementById("fontSizeLabel");
const fontSizeMinus = document.getElementById("fontSizeMinus");
const fontSizeValue = document.getElementById("fontSizeValue");
const fontSizePlus = document.getElementById("fontSizePlus");
const boldLabel = document.getElementById("boldLabel");
const boldToggle = document.getElementById("boldToggle");
const bottomOffsetLabel = document.getElementById("bottomOffsetLabel");
const bottomOffsetMinus = document.getElementById("bottomOffsetMinus");
const bottomOffsetValue = document.getElementById("bottomOffsetValue");
const bottomOffsetPlus = document.getElementById("bottomOffsetPlus");
const subtitleColorLabel = document.getElementById("subtitleColorLabel");
const subtitleColorCustomToggle = document.getElementById("subtitleColorCustomToggle");
const subtitleColorSwatches = document.getElementById("subtitleColorSwatches");
const subtitleTextColorPicker = document.getElementById("subtitleTextColorPicker");
const subtitleTextHueSlider = document.getElementById("subtitleTextHueSlider");
const subtitleTextHueValue = document.getElementById("subtitleTextHueValue");
const subtitleTextSatSlider = document.getElementById("subtitleTextSatSlider");
const subtitleTextSatValue = document.getElementById("subtitleTextSatValue");
const subtitleTextBriSlider = document.getElementById("subtitleTextBriSlider");
const subtitleTextBriValue = document.getElementById("subtitleTextBriValue");
const subtitleTextHexInput = document.getElementById("subtitleTextHexInput");
const textOpacityLabel = document.getElementById("textOpacityLabel");
const textOpacityMinus = document.getElementById("textOpacityMinus");
const textOpacityValue = document.getElementById("textOpacityValue");
const textOpacityPlus = document.getElementById("textOpacityPlus");
const outlineColorLabel = document.getElementById("outlineColorLabel");
const outlineColorSection = document.getElementById("outlineColorSection");
const outlineOpacitySection = document.getElementById("outlineOpacitySection");
const outlineOpacityLabel = document.getElementById("outlineOpacityLabel");
const outlineOpacityValue = document.getElementById("outlineOpacityValue");
const outlineOpacityMinus = document.getElementById("outlineOpacityMinus");
const outlineOpacityPlus = document.getElementById("outlineOpacityPlus");
const subtitleOutlineCustomToggle = document.getElementById("subtitleOutlineCustomToggle");
const outlineColorSwatches = document.getElementById("outlineColorSwatches");
const subtitleOutlineColorPicker = document.getElementById("subtitleOutlineColorPicker");
const subtitleOutlineHueSlider = document.getElementById("subtitleOutlineHueSlider");
const subtitleOutlineHueValue = document.getElementById("subtitleOutlineHueValue");
const subtitleOutlineSatSlider = document.getElementById("subtitleOutlineSatSlider");
const subtitleOutlineSatValue = document.getElementById("subtitleOutlineSatValue");
const subtitleOutlineBriSlider = document.getElementById("subtitleOutlineBriSlider");
const subtitleOutlineBriValue = document.getElementById("subtitleOutlineBriValue");
const subtitleOutlineHexInput = document.getElementById("subtitleOutlineHexInput");
const fontLabel = document.getElementById("fontLabel");
const subtitleFontModal = document.getElementById("subtitleFontModal");
const subtitleFontModalTitle = document.getElementById("subtitleFontModalTitle");
const subtitleFontList = document.getElementById("subtitleFontList");
const subtitleFontHint = document.getElementById("subtitleFontHint");
const subtitleFontError = document.getElementById("subtitleFontError");
const subtitleFontImport = document.getElementById("subtitleFontImport");
const subtitleFontManager = document.getElementById("subtitleFontManager");
const subtitleFontDone = document.getElementById("subtitleFontDone");

let fontPickerOpen = false;
let fontPickerTrigger = null;
const fontMinus = document.getElementById("fontMinus");
const fontValue = document.getElementById("fontValue");
const fontPlus = document.getElementById("fontPlus");
const outlineEffectLabel = document.getElementById("outlineEffectLabel");
const outlineEffectMinus = document.getElementById("outlineEffectMinus");
const outlineEffectValue = document.getElementById("outlineEffectValue");
const outlineEffectPlus = document.getElementById("outlineEffectPlus");
const outlineThicknessSection = document.getElementById("outlineThicknessSection");
const outlineThicknessLabel = document.getElementById("outlineThicknessLabel");
const outlineThicknessValue = document.getElementById("outlineThicknessValue");
const outlineThicknessMinus = document.getElementById("outlineThicknessMinus");
const outlineThicknessPlus = document.getElementById("outlineThicknessPlus");
const subtitleStyleReset = document.getElementById("subtitleStyleReset");
const sourceModal = document.getElementById("sourceModal");
const sourcePanelTitle = document.getElementById("sourcePanelTitle");
const sourceReloadButton = document.getElementById("sourceReloadButton");
const sourceCloseButton = document.getElementById("sourceCloseButton");
const sourceContextLabel = document.getElementById("sourceContextLabel");
const sourceMetaRow = document.getElementById("sourceMetaRow");
const sourceFilterList = document.getElementById("sourceFilterList");
const sourceList = document.getElementById("sourceList");
const episodesModal = document.getElementById("episodesModal");
const episodeListView = document.getElementById("episodeListView");
const episodeStreamsView = document.getElementById("episodeStreamsView");
const episodesPanelTitle = document.getElementById("episodesPanelTitle");
const episodesCloseButton = document.getElementById("episodesCloseButton");
const seasonFilterList = document.getElementById("seasonFilterList");
const episodeList = document.getElementById("episodeList");
const streamsPanelTitle = document.getElementById("streamsPanelTitle");
const episodeBackButton = document.getElementById("episodeBackButton");
const episodeReloadButton = document.getElementById("episodeReloadButton");
const episodeStreamsCloseButton = document.getElementById("episodeStreamsCloseButton");
const episodeStreamContextLabel = document.getElementById("episodeStreamContextLabel");
const episodeStreamMetaRow = document.getElementById("episodeStreamMetaRow");
const episodeStreamFilterList = document.getElementById("episodeStreamFilterList");
const episodeStreamList = document.getElementById("episodeStreamList");
const submitIntroModal = document.getElementById("submitIntroModal");
const submitIntroPanelTitle = document.getElementById("submitIntroPanelTitle");
const submitIntroCloseButton = document.getElementById("submitIntroCloseButton");
const segmentTypeLabel = document.getElementById("segmentTypeLabel");
const segmentIntroButton = document.getElementById("segmentIntroButton");
const segmentRecapButton = document.getElementById("segmentRecapButton");
const segmentOutroButton = document.getElementById("segmentOutroButton");
const startTimeLabel = document.getElementById("startTimeLabel");
const endTimeLabel = document.getElementById("endTimeLabel");
const submitIntroStartInput = document.getElementById("submitIntroStartInput");
const submitIntroEndInput = document.getElementById("submitIntroEndInput");
const captureStartButton = document.getElementById("captureStartButton");
const captureEndButton = document.getElementById("captureEndButton");
const submitIntroStatus = document.getElementById("submitIntroStatus");
const submitIntroCancelButton = document.getElementById("submitIntroCancelButton");
const submitIntroSubmitButton = document.getElementById("submitIntroSubmitButton");
const p2pConsentModal = document.getElementById("p2pConsentModal");
const p2pConsentTitle = document.getElementById("p2pConsentTitle");
const p2pConsentCloseButton = document.getElementById("p2pConsentCloseButton");
const p2pConsentBody = document.getElementById("p2pConsentBody");
const p2pConsentCancelButton = document.getElementById("p2pConsentCancelButton");
const p2pConsentEnableButton = document.getElementById("p2pConsentEnableButton");
const playerToast = document.getElementById("playerToast");
const playerToastIcon = document.getElementById("playerToastIcon");
const playerToastIconUse = document.getElementById("playerToastIconUse");
const playerToastText = document.getElementById("playerToastText");
const torrentStatsOverlay = document.getElementById("torrentStatsOverlay");
const torrentStatsText = document.getElementById("torrentStatsText");
const torrentStatsClock = document.getElementById("torrentStatsClock");
const torrentStatsTimeRow = document.getElementById("torrentStatsTimeRow");
const torrentStatsEnds = document.getElementById("torrentStatsEnds");

const statVideoFormat = document.getElementById("statVideoFormat");
const statVideoCodec = document.getElementById("statVideoCodec");
const statVideoDecoder = document.getElementById("statVideoDecoder");
const statVideoResolution = document.getElementById("statVideoResolution");
const statVideoFps = document.getElementById("statVideoFps");
const statVideoBitrate = document.getElementById("statVideoBitrate");
const statVideoDropped = document.getElementById("statVideoDropped");
const statVideoColor = document.getElementById("statVideoColor");

const statAudioCodec = document.getElementById("statAudioCodec");
const statAudioChannels = document.getElementById("statAudioChannels");
const statAudioSampleRate = document.getElementById("statAudioSampleRate");
const statAudioBitrate = document.getElementById("statAudioBitrate");
const statAudioTrack = document.getElementById("statAudioTrack");

const statSubtitleTrack = document.getElementById("statSubtitleTrack");
const statSubtitleDelay = document.getElementById("statSubtitleDelay");

const statEnhancementSvp = document.getElementById("statEnhancementSvp");
const statEnhancementUpscaler = document.getElementById("statEnhancementUpscaler");
const statEnhancementNightMode = document.getElementById("statEnhancementNightMode");
const statEnhancementSpeed = document.getElementById("statEnhancementSpeed");
const statEnhancementAspect = document.getElementById("statEnhancementAspect");

const statBufferDuration = document.getElementById("statBufferDuration");
const statBufferSize = document.getElementById("statBufferSize");
const statBufferSpeed = document.getElementById("statBufferSpeed");
const statP2pRow = document.getElementById("statP2pRow");
const statP2pText = document.getElementById("statP2pText");

const statSourceTitle = document.getElementById("statSourceTitle");
const statSourceProvider = document.getElementById("statSourceProvider");
const statSourceStream = document.getElementById("statSourceStream");
const statSourceTime = document.getElementById("statSourceTime");

let isPlaybackStatsVisible = false;

let state = {
  playerUiMode: "codeine_xo",
  eyeFilterEnabled: false,
  eyeFilterColor: "#000000",
  eyeFilterOpacity: 0.35,
  grainFilterEnabled: false,
  playerUiScale: 100,
  chromeAutoHideMs: 2000,
  chromeAutoHideEdgesOnly: false,
  showPlaybackTimeOverlay: false,
  showTorrentStatsOverlay: true,
  torrentStatsText: "",
  bufferedPositionMs: 0,
  title: "",
  episodeText: "",
  streamTitle: "",
  providerName: "",
  pauseOverlayEnabled: true,
  pauseOverlayWatchingLabel: "You're watching",
  pauseOverlayLogo: "",
  pauseOverlayEpisodeInfo: "",
  pauseOverlayEpisodeTitle: "",
  pauseOverlayDescription: "",
  resizeModeLabel: "Fit",
  playbackSpeedLabel: "1x",
  animeUpscalerEnabled: false,
  animeUpscalerModeIndex: 0,
  audioNightMode: "off",
  audioNightModeLabels: [],
  showSeekbarWhileSeeking: true,
  holdToSpeedEnabled: true,
  holdToSpeedValue: 2.0,
  isFullscreen: false,
  volumeLevel: null,
  maxVolumeLevel: 2,
  subtitlesLabel: "Subs",
  audioLabel: "Audio",
  sourcesLabel: "Sources",
  episodesLabel: "Episodes",
  externalPlayerLabel: "External",
  playLabel: "Play",
  pauseLabel: "Pause",
  toastPlayingLabel: "Playing",
  toastPausedLabel: "Paused",
  toastOnLabel: "On",
  toastOffLabel: "Off",
  toastAudioLabel: "Audio",
  toastSubtitlesLabel: "Subtitles",
  toastNoAudioTracksLabel: "No audio tracks available",
  toastNoSubtitlesLabel: "No subtitles available",
  closeLabel: "Close player",
  lockLabel: "Lock player controls",
  muteLabel: "Mute",
  unmuteLabel: "Unmute",
  showRemainingTimeLabel: "Show remaining time",
  showElapsedTimeLabel: "Show elapsed time",
  unlockLabel: "Unlock player controls",
  submitIntroLabel: "Submit Intro",
  videoSettingsLabel: "Video settings",
  playbackErrorTitle: "Playback error",
  playbackErrorMessage: "",
  playbackErrorActionLabel: "Go back",
  sourcesPanelTitle: "Sources",
  episodesPanelTitle: "Episodes",
  streamsPanelTitle: "Streams",
  allFilterLabel: "All",
  reloadLabel: "Reload",
  backLabel: "Back",
  panelCloseLabel: "Close",
  cancelLabel: "Cancel",
  playingLabel: "Playing",
  noStreamsLabel: "No streams found",
  noEpisodesLabel: "No episodes available",
  submitIntroPanelTitle: "Submit Timestamps",
  submitIntroSegmentTypeLabel: "SEGMENT TYPE",
  submitIntroSegmentIntroLabel: "Intro",
  submitIntroSegmentRecapLabel: "Recap",
  submitIntroSegmentOutroLabel: "Outro",
  submitIntroStartTimeLabel: "START TIME (MM:SS)",
  submitIntroEndTimeLabel: "END TIME (MM:SS)",
  submitIntroCaptureLabel: "Capture",
  submitIntroSubmitLabel: "Submit",
  p2pConsentTitle: "P2P Streaming",
  p2pConsentBody: "",
  p2pConsentEnableLabel: "Enable P2P",
  p2pConsentCancelLabel: "Cancel",
  audioTracksPanelTitle: "Audio Tracks",
  noAudioTracksLabel: "No audio tracks available",
  subtitlesPanelTitle: "Subtitles",
  subtitleLanguagesLabel: "Languages",
  subtitleBuiltInTabLabel: "Built-in",
  subtitleAddonsTabLabel: "Addons",
  subtitleStyleTabLabel: "Style",
  customSubtitleStyleLabel: "Use custom styling",
  forcedLabel: "Forced",
  noneLabel: "None",
  fetchSubtitlesLabel: "Tap to fetch subtitles",
  subtitleDelayLabel: "Subtitle Delay",
  resetLabel: "Reset",
  autoSyncLabel: "Auto Sync",
  reloadSmallLabel: "Reload",
  captureLineLabel: "Capture",
  selectAddonSubtitleFirstLabel: "Select an addon subtitle first",
  loadingSubtitleLinesLabel: "Loading subtitle lines...",
  fontSizeLabel: "Font Size",
  fontLabel: "Font",
  outlineEffectLabel: "Outline Style",
  outlineLabel: "Outline",
  outlineThicknessLabel: "Outline Thickness",
  boldLabel: "Bold",
  bottomOffsetLabel: "Bottom Offset",
  colorLabel: "Color",
  textOpacityLabel: "Text Opacity",
  outlineColorLabel: "Outline Color",
  noSubtitleLinesFoundLabel: "No subtitle lines found",
  resetDefaultsLabel: "Reset Defaults",
  onLabel: "On",
  offLabel: "Off",
  themeAccentColor: "#2f6fed",
  themeAccentGradientColors: [],
  themeAccentStrongColor: "#3c7bff",
  themeOnAccentColor: "#fff",
  themeFocusColor: "#9ecaff",
  themeSelectedSurfaceColor: "#26384f",
  themeSelectedSurfaceHoverColor: "#2d4565",
  themeSelectedRingColor: "rgba(47, 111, 237, .35)",
  themeTimelineFillColor: "#fff",
  themeTimelineTrackColor: "rgba(255, 255, 255, .3)",
  themeBufferingColor: "#fff",
  themeBufferingTrackColor: "rgba(255, 255, 255, .35)",
  themeControlForegroundColor: "#fff",
  themeSurfaceElevatedColor: "#16171d",
  themeSurfaceCardColor: "rgba(255, 255, 255, .08)",
  themeSurfacePopoverColor: "rgba(255, 255, 255, .08)",
  themeTextPrimaryColor: "#fff",
  themeTextSecondaryColor: "rgba(255, 255, 255, .72)",
  themeTextMutedColor: "rgba(255, 255, 255, .6)",
  themeBorderDefaultColor: "rgba(255, 255, 255, .12)",
  isPlaying: false,
  isEnded: false,
  isLoading: true,
  controlsVisible: true,
  parentalWarnings: [],
  showParentalGuide: false,
  showOpeningOverlay: false,
  openingArtwork: "",
  openingLogo: "",
  openingTitle: "",
  openingMessage: "",
  openingProgress: null,
  skipPromptVisible: false,
  skipPromptLabel: "Skip",
  skipPromptStartMs: 0,
  skipPromptEndMs: 0,
  skipPromptDismissed: false,
  nextEpisodeVisible: false,
  nextEpisodeHeaderLabel: "Next episode",
  nextEpisodeTitle: "",
  nextEpisodeThumbnail: "",
  nextEpisodeThumbnailBlurred: false,
  nextEpisodeStatus: "",
  nextEpisodeActionLabel: "Play",
  nextEpisodePlayable: false,
  nextEpisodeIsFiller: false,
  nextEpisodeIsMixed: false,
  nextEpisodeExitLabel: "",
  showSubmitIntro: false,
  showVideoSettings: false,
  showSources: false,
  showEpisodes: false,
  showExternalPlayer: false,
  seekPreviewEnabled: false,
  seekPreviewWhileDragging: true,
  seekPreviewWhileHovering: true,
  seekPreviewWhileKeyboardSeeking: false,
  seekPreviewThumbnailCount: 5,
  seekPreviewSizePercent: 100,
  seekPreviewSource: "thumbfast",
  seekPreviewVttUrl: "",
  seekrImdbId: "",
  seekrTmdbId: 0,
  seekrSeason: 0,
  seekrEpisode: 0,
  durationMs: 0,
  positionMs: 0,
  bufferedPositionMs: 0,
  audioTracks: [],
  subtitleTracks: [],
  sourceIsLoading: false,
  sourceFilters: [],
  sourceItems: [],
  sourceReleaseDate: "",
  sourceRating: "",
  sourceIsFiller: false,
  sourceIsMixed: false,
  episodeItems: [],
  episodeSeasons: [],
  episodeStreamsVisible: false,
  episodeStreamsIsLoading: false,
  selectedEpisodeLabel: "",
  selectedEpisodeReleaseDate: "",
  selectedEpisodeRating: "",
  selectedEpisodeIsFiller: false,
  selectedEpisodeIsMixed: false,
  episodeStreamFilters: [],
  episodeStreamItems: [],
  blurUnwatchedEpisodes: false,
  unblurEpisodesOnHover: false,
  submitIntroSegmentType: "intro",
  submitIntroStartTime: "00:00",
  submitIntroEndTime: "00:00",
  isSubmitIntroSubmitting: false,
  submitIntroStatusMessage: "",
  showP2pConsent: false,
  subtitleActiveTab: "BuiltIn",
  subtitleLanguageItems: [],
  subtitleOptionItems: [],
  selectedSubtitleLanguageKey: "__off__",
  selectedSubtitleOptionId: "",
  addonSubtitleItems: [],
  isLoadingAddonSubtitles: false,
  selectedAddonSubtitleId: "",
  useCustomSubtitles: false,
  customSubtitleStylingEnabled: true,
  subtitleDelayMs: 0,
  hasSelectedAddonSubtitle: false,
  subtitleAutoSyncCapturedPositionMs: -1,
  subtitleAutoSyncCues: [],
  subtitleAutoSyncIsLoading: false,
  subtitleAutoSyncErrorMessage: "",
  subtitleStyle: {
    textColor: "#FFFFF3B2",
    outlineColor: "#FF000000",
    outlineEnabled: true,
    bold: false,
    fontSizeSp: 10,
    bottomOffset: 20,
    fontName: "Arial",
    outlineEffect: "outline",
    outlineWidth: 1,
  },
  subtitleColorSwatches: [],
  subtitleOutlineColorSwatches: [],
  closeModalsToken: 0,
  submitIntroContentKey: "",
  notificationMessage: "",
  notificationToken: 0,
  animeUpscalerEnabled: false,
  animeUpscalerModeIndex: 0,
  animeUpscalerOption: "off",
  animeUpscalerActive: false,
  isAutoBypassed: false,
  svpMode: "auto",
  svpActive: false,
  svpProfile: "",
  svpAvailable: true,
  mediaContentType: "unknown",
};
const SubtitleFontOptions = [
  "Trebuchet MS",
  "Segoe UI",
  "Arial",
  "Verdana",
  "Tahoma",
  "Calibri",
  "Georgia",
  "Impact",
  "Comic Sans MS",
  "Consolas"
];
const SubtitleOutlineEffects = [
  { id: "outline", label: "Classic Outline" },
  { id: "soft_glow", label: "Glow" },
  { id: "outline_shadow", label: "Halo" },
  { id: "background_box", label: "Background Box" },
  { id: "none", label: "None" }
];
let isScrubbing = false;
let scrubPositionMs = 0;
let frozenSeekTimePositionMs = null;
let renderedTimePositionMs = 0;
let seekSuppressBufferingUntil = 0;
let seekSeenLoading = false;
let seekBufferingRenderTimer = 0;
let bufferingDebounceTimer = 0;
let isBufferingVisible = false;

let chromeHideIgnoresLoadingUntil = 0;
// The buffering that follows a seek must not cancel and restart the chrome auto-hide timer.
const chromeHideSeesLoading = () => Boolean(state.isLoading && Date.now() >= chromeHideIgnoresLoadingUntil);

const markSeek = targetPosMs => {
  chromeHideIgnoresLoadingUntil = Date.now() + 10000;
  const currentPos = Math.max(0, Number(state.positionMs) || 0);
  const bufferedPos = Math.max(Number(state.bufferedPositionMs) || 0, currentPos);
  const target = typeof targetPosMs === "number" ? targetPosMs : currentPos;
  const isBackward = target <= currentPos + 500;
  const isWithinBuffer = target <= bufferedPos + 1000;
  if (isBackward || isWithinBuffer) {
    seekSuppressBufferingUntil = Date.now() + 800;
    seekSeenLoading = false;
  } else {
    seekSuppressBufferingUntil = 0;
    seekSeenLoading = false;
  }
};
let tapTimer = 0;
let activeModal = "";
let isQuickMenuOpen = false;
let pressedButton = null;
let focusedActionCommand = "";
let sourceFilterId = "";
let sourceScrollToCurrentPending = false;
let sourceFilterScrollPending = false;
let sourceVirtualItems = [];
let sourceVirtualRowKeys = [];
let sourceRenderedRows = new Map();
const sourceRowHeights = new Map();
let sourceVirtualHeights = [];
let sourceVirtualOffsets = [];
let sourceVirtualTotalHeight = 0;
let sourceVirtualSpacer = null;
let sourceVirtualRenderRaf = 0;
let appliedRememberedVolume = false;
let rememberedEpisodeSeason = null;
let currentEpisodeStreamItems = [];
let episodeStreamRows = new Map();
let currentEpisodeItems = [];
let selectedEpisodeSeason = null;
let episodeStreamFilterId = "";
let activeSubtitleLanguageKey = "";
let pendingSubtitleOptionId = "";
let pendingIsPlaying = null;
let pendingPlaybackTimer = 0;
let lastNativeIsPlaying = true;
let suppressNextPointerToggleClick = false;
let pendingSpeedIndex = null;
let pendingSpeedTimer = 0;
let submitIntroDraft = {
  contentKey: "",
  segmentType: "intro",
  startTime: "00:00",
  endTime: "00:00",
  status: "",
};
let hasReceivedPlayerControls = false;
let hasReceivedNativePlaybackUpdate = false;
let parentalGuideRunId = 0;
let parentalGuideStartedKey = "";
let parentalGuideCompletedKey = "";
let skipPromptKey = "";
let skipPromptClickedKey = "";
let skipPromptWasDismissed = false;
let skipPromptAutoHidden = false;
let skipPromptAutoHideTimer = 0;
let skipPromptAutoHideActive = false;
let skipPromptLiftTimer = 0;
let pauseMetadataReady = false;
let pauseMetadataTimer = 0;
let pauseMetadataEligibilityKey = "";
let chromeAutoHideTimer = 0;
let chromeAutoHideKey = "";
let chromeAutoHideActivity = 0;
let chromeAutoHidePinned = false;
let chromeInteractionLastNotedAt = 0;
let isChromePointerInside = false;
let isChromePointerDown = false;
let isChromeFocusInside = false;
let lastPointerClientX = -1;
let lastPointerClientY = -1;

const updatePointerCoordinates = event => {
  if (event && typeof event.clientX === "number") {
    lastPointerClientX = event.clientX;
    lastPointerClientY = event.clientY;
  }
};
let hiddenCursorTimer = 0;
let hiddenCursorTemporarilyVisible = false;
let cursorActivityLastSentAt = 0;
let nativeViewportTimer = 0;
let playerToastTimer = 0;
let playerToastToken = 0;
let pendingSettingToastCommand = "";
let pendingSettingToastToken = 0;
let timeLabelShowRemaining = false;
let codeineShowRemaining = false;
let isPipLocked = false;
const pipLockButton = document.getElementById("pipLockButton");
const pipLockOverlay = document.getElementById("pipLockOverlay");
const pipLockBadge = document.getElementById("pipLockBadge");
const pipLockLabel = () => String(state.lockLabel || "Lock player controls").trim();
const pipUnlockLabel = () => String(state.unlockLabel || "Unlock player controls").trim();
const setTextContent = (element, text) => {
  const value = String(text ?? "");
  const only = element.firstChild;
  if (only && only === element.lastChild && only.nodeType === 3) {
    if (only.data !== value) only.data = value;
  } else if (value || only) {
    element.textContent = value;
  }
};

const setAttr = (element, name, value) => {
  const text = String(value);
  if (element.getAttribute(name) !== text) element.setAttribute(name, text);
};

const syncPipLockLabels = () => {
  const lockLabel = isPipLocked ? pipUnlockLabel() : pipLockLabel();
  if (pipLockButton) {
    setAttr(pipLockButton, "aria-label", lockLabel);
  }
  if (pipLockBadge) {
    const unlockLabel = pipUnlockLabel();
    setAttr(pipLockBadge, "aria-label", unlockLabel);
    setAttr(pipLockBadge, "title", unlockLabel);
  }
};
const setPipLocked = locked => {
  isPipLocked = locked;
  if (locked && document.body.style.cursor && document.body.style.cursor.includes("resize")) {
    document.body.style.cursor = "";
  }
  root.classList.toggle("pip-locked", locked);
  if (pipLockButton) {
    pipLockButton.setAttribute("aria-pressed", String(locked));
    const useEl = pipLockButton.querySelector("use");
    if (useEl) useEl.setAttribute("href", locked ? "#icon-lock-open" : "#icon-lock");
  }
  if (pipLockOverlay) {
    pipLockOverlay.setAttribute("aria-hidden", "true");
  }
  if (pipLockBadge) {
    pipLockBadge.hidden = !locked;
  }
  syncPipLockLabels();
};
const prefersReducedMotion = window.matchMedia &&
  window.matchMedia("(prefers-reduced-motion: reduce)").matches;
const modalTransitionMs = prefersReducedMotion ? 1 : 240;
// PiP and the mini player use a fixed 2s delay (and hide on pointer leave); the user setting covers the full player only.
const chromeAutoHidePipDelayMs = 2000;
const chromeAutoHideDefaultDelayMs = 2000;
const chromeEdgeLeaveGraceMs = 500;
const chromeEdgeFallbackFraction = 0.12;
const chromeAutoHideDelayMs = () => {
  if (state.isInPip) return chromeAutoHidePipDelayMs;
  const delay = Number(state.chromeAutoHideMs);
  return delay >= 500 && delay <= 10000 ? delay : chromeAutoHideDefaultDelayMs;
};
const isEdgeOnlyAutoHide = () => Boolean(state.chromeAutoHideEdgesOnly && !state.isInPip);
let isChromeEdgeHovered = false;
let chromeEdgeLeaveTimer = 0;
const isChromeEdgeHoverActive = () => isChromeEdgeHovered && isEdgeOnlyAutoHide();
const chromeActivityThrottleMs = 300;
const hiddenCursorHideDelayMs = 3000;
const cursorActivityThrottleMs = 100;
const playerToastDurationMs = 1400;
const chromeInteractionSelector = [
  "button",
  "input",
  "textarea",
  "select",
  "[contenteditable='true']",
  ".header-actions",
  ".center-controls",
  ".progress",
  ".track-panel",
  ".party-confirm",
  ".skip-prompt",
  ".next-episode-card",
].join(",");

const toastLabel = (key, fallback) => String(state[key] || "").trim() || fallback;

const NIGHT_MODE_LEVELS = ["off", "light", "medium", "strong"];
const NIGHT_MODE_FALLBACK_LABELS = ["Off", "Light", "Medium", "Strong"];
const nightModeLevelLabel = index =>
  (state.audioNightModeLabels && state.audioNightModeLabels[index]) || NIGHT_MODE_FALLBACK_LABELS[index];

// Live TV. The host marks a live playback (state.isLive) and the rewind window (state.liveRewindMs); native updates
// carry only the absolute position and the buffered edge. The live timeline maps them onto a seekbar that spans the
// rewind window and ends at the live point, so the rest of the controls keep working in its coordinates. send()
// maps seek targets back to absolute time.
const LIVE_EDGE_TOLERANCE_MS = 1500;
// The live point sits this far behind the buffered edge: the largest lead seen while at live over this period.
const LIVE_LEAD_SAMPLE_MS = 15000;
const LIVE_LEAD_JUMP_MS = 4000;
const LIVE_ABSOLUTE_SEEK_COMMANDS = new Set([
  "scrubChange", "scrubFinish", "keyboardFineSeekBack", "keyboardFineSeekForward",
]);
const liveTimeline = {
  token: null,
  minPositionMs: null,
  leadMs: null,
  leadSamples: [],
  startMs: 0,
  liveMs: 0,
  behindMs: 0,
};

const isLiveMode = () => Boolean(state.isLive);
const liveRewindMs = () => Math.max(0, Number(state.liveRewindMs) || 0);

const resetLiveTimeline = () => {
  liveTimeline.minPositionMs = null;
  liveTimeline.leadMs = null;
  liveTimeline.leadSamples = [];
  liveTimeline.startMs = 0;
  liveTimeline.liveMs = 0;
  liveTimeline.behindMs = 0;
};

// Returns the seekbar's view of an absolute native reading: the window's length, and the position and buffered
// point inside it.
const updateLiveTimeline = (positionMs, bufferedMs, isPlaying, isLoading) => {
  const token = String(state.liveSessionToken ?? "");
  if (token !== liveTimeline.token) {
    resetLiveTimeline();
    liveTimeline.token = token;
  }
  // A reload restarts the stream's clock.
  if (liveTimeline.minPositionMs !== null && positionMs + 10000 < liveTimeline.minPositionMs) resetLiveTimeline();
  const edgeMs = Math.max(positionMs, Number(bufferedMs) || 0);
  if (!isLoading) {
    liveTimeline.minPositionMs = liveTimeline.minPositionMs === null
      ? positionMs
      : Math.min(liveTimeline.minPositionMs, positionMs);
  }
  const now = Date.now();
  const leadMs = edgeMs - positionMs;
  // Sample only while at live; a sudden jump is a seek landing, not the stream's own lead.
  if (isPlaying && !isLoading && liveTimeline.behindMs === 0 &&
      (liveTimeline.leadMs === null || leadMs <= liveTimeline.leadMs + LIVE_LEAD_JUMP_MS)) {
    liveTimeline.leadSamples.push({ at: now, leadMs });
  }
  const recent = liveTimeline.leadSamples.filter(sample => now - sample.at <= LIVE_LEAD_SAMPLE_MS);
  if (recent.length) {
    liveTimeline.leadSamples = recent;
    liveTimeline.leadMs = Math.max(...recent.map(sample => sample.leadMs));
  }
  const liveMs = Math.max(positionMs, edgeMs - (liveTimeline.leadMs ?? leadMs));
  const behindMs = liveMs - positionMs;
  liveTimeline.behindMs = behindMs < LIVE_EDGE_TOLERANCE_MS ? 0 : behindMs;
  const floorMs = liveTimeline.minPositionMs ?? positionMs;
  liveTimeline.startMs = Math.min(positionMs, Math.max(floorMs, liveMs - liveRewindMs()));
  liveTimeline.liveMs = liveMs;
  const windowMs = liveMs - liveTimeline.startMs;
  return { durationMs: windowMs, positionMs: positionMs - liveTimeline.startMs, bufferedMs: windowMs };
};

const formatLiveBehind = behindMs => `-${formatTime(behindMs)}`;

// Seekbar times while live read as the distance behind the live point.
const formatSeekTimeLabel = positionMs => isLiveMode()
  ? formatLiveBehind(Math.max(0, (Number(state.durationMs) || 0) - positionMs))
  : formatTime(positionMs);

const goToLive = () => {
  if (!isLiveMode()) return;
  noteChromeActivity(true);
  // Already absolute: goToLive is not one of the mapped seek commands.
  send("goToLive", Math.round(liveTimeline.liveMs));
};

const send = (type, value = 0) => {
  if (isLiveMode() && LIVE_ABSOLUTE_SEEK_COMMANDS.has(type)) {
    value = Math.round(Number(value) + liveTimeline.startMs);
  }
  if (activeModal === "subtitles" && state.secondarySubtitleMenu &&
      (/^subtitle(?:AutoSync|Delay|Font|Outline|Bold|BottomOffset|Text|Background|StyleReset)/.test(type) ||
       ["selectBuiltInSubtitleTrack", "selectAddonSubtitle", "importSubtitle"].includes(type))) {
    type = "secondary:" + type;
  }
  const bridge = window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.player;
  if (bridge) {
    bridge.postMessage({ type, value });
    return;
  }
  const webViewBridge = window.chrome && window.chrome.webview;
  if (webViewBridge) webViewBridge.postMessage({ type, value });
};

const syncFullscreenButtons = () => {
  const isFullscreen = Boolean(state.isFullscreen);
  const icon = isFullscreen ? "#icon-fullscreen-exit" : "#icon-fullscreen";
  const label = isFullscreen ? "Exit fullscreen" : "Enter fullscreen";
  if (fullscreenIcon) setAttr(fullscreenIcon, "href", icon);
  if (openingFullscreenIcon) setAttr(openingFullscreenIcon, "href", icon);
  if (codeineFullscreenIcon) setAttr(codeineFullscreenIcon, "href", icon);
  if (fullscreenButton) setAttr(fullscreenButton, "aria-label", label);
  if (openingFullscreenButton) setAttr(openingFullscreenButton, "aria-label", label);
  if (codeineFullscreenButton) setAttr(codeineFullscreenButton, "aria-label", label);
};

const togglePlayerFullscreen = () => {
  send("toggleFullscreen", 0);
};

const hidePlayerToast = token => {
  if (!playerToast || (token != null && token !== playerToastToken)) return;
  if (isSpeedBoosting) {
    const speedValueFormatted = formatSpeedBoostString(normalizedSpeedBoost());
    showPlayerToast(`${speedValueFormatted}x`, { icon: "icon-speed", persistent: true });
    return;
  }
  playerToast.classList.remove("visible");
  playerToast.setAttribute("aria-hidden", "true");
  hideSeekbarOnly();
};

const showPlayerToast = (message, { durationMs = playerToastDurationMs, icon = null, persistent = false } = {}) => {
  const cleanMessage = String(message || "").trim();
  if (!playerToast || !playerToastText || !cleanMessage) return;
  window.clearTimeout(playerToastTimer);
  playerToastToken += 1;
  const token = playerToastToken;
  playerToastText.textContent = cleanMessage;
  if (playerToastIcon && playerToastIconUse) {
    if (icon) {
      playerToastIconUse.setAttribute("href", icon.startsWith("#") ? icon : `#${icon}`);
      playerToastIcon.removeAttribute("hidden");
    } else {
      playerToastIcon.setAttribute("hidden", "hidden");
    }
  }
  playerToast.setAttribute("aria-hidden", "false");
  playerToast.classList.add("visible");
  if (!persistent && durationMs > 0) {
    playerToastTimer = window.setTimeout(() => hidePlayerToast(token), durationMs);
  }
};

const settingToastLabel = command => {
  if (command === "resize") return state.resizeModeLabel || "Fit";
  if (command === "speed") return state.playbackSpeedLabel || "1x";
  return "";
};

const absoluteMaxVolumeLevel = 2;
// User-configurable ceiling (Settings > Audio > Maximum Volume), sent with the controls state.
const maxVolumeLevel = () => {
  const limit = Number(state.maxVolumeLevel);
  return Number.isFinite(limit) && limit > 0 ? Math.min(absoluteMaxVolumeLevel, limit) : absoluteMaxVolumeLevel;
};
const volumeStepLevel = 0.05;

const clampVolumeLevel = level => Math.max(0, Math.min(maxVolumeLevel(), level));

const volumeToastLabel = (fallbackDelta = 0) => {
  const volumeLevel = state.volumeLevel;
  if (typeof volumeLevel === "number" && Number.isFinite(volumeLevel)) {
    const percent = Math.round(clampVolumeLevel(volumeLevel) * 100);
    const mutedStr = state.mutedLabel || "";
    const volumeFormat = state.volumeLevelLabelFormat || "";
    return percent === 0 ? mutedStr : volumeFormat.replace("%s", `${percent}%`).replace("%1$s", `${percent}%`);
  }
  return "";
};

const syncVolumeControl = () => {
  const volumeLevel = state.volumeLevel;
  const hasLevel = typeof volumeLevel === "number" && Number.isFinite(volumeLevel);
  const clampedLevel = hasLevel ? clampVolumeLevel(volumeLevel) : 1;
  const percent = Math.round(clampedLevel * 100);
  const sliderMax = String(Math.round(maxVolumeLevel() * 100));
  const sliderPosition = Math.round((clampedLevel / maxVolumeLevel()) * 100);
  const mutedStr = state.mutedLabel || "";
  const volumeFormat = state.volumeLevelLabelFormat || "";
  const label = percent === 0 ? mutedStr : volumeFormat.replace("%s", `${percent}%`).replace("%1$s", `${percent}%`);
  const iconHref = percent === 0 ? "#icon-volume-muted" : "#icon-volume";
  const btnLabel = percent === 0 ? (state.unmuteLabel || "Unmute") : (state.muteLabel || "Mute");

  if (volumeControl && volumeSlider && volumeIcon) {
    volumeControl.style.setProperty("--volume-position", `${sliderPosition}%`);
    if (volumeSlider.max !== sliderMax) volumeSlider.max = sliderMax;
    volumeSlider.value = String(percent);
    volumeSlider.setAttribute("aria-label", label);
    volumeSlider.setAttribute("aria-valuetext", percent > 100 ? `${percent}%, boosted` : `${percent}%`);
    volumeIcon.setAttribute("href", iconHref);
    if (volumeButton) {
      volumeButton.setAttribute("aria-label", btnLabel);
    }
  }

  if (codeineVolumeControl && codeineVolumeSlider && codeineVolumeIcon) {
    codeineVolumeControl.style.setProperty("--volume-position", `${sliderPosition}%`);
    if (codeineVolumeSlider.max !== sliderMax) codeineVolumeSlider.max = sliderMax;
    codeineVolumeSlider.value = String(percent);
    codeineVolumeSlider.setAttribute("aria-label", label);
    codeineVolumeSlider.setAttribute("aria-valuetext", percent > 100 ? `${percent}%, boosted` : `${percent}%`);
    codeineVolumeIcon.setAttribute("href", percent === 0 ? "#icon-volume-muted-compact" : "#icon-volume-compact");
    if (codeineVolumeButton) {
      codeineVolumeButton.setAttribute("aria-label", btnLabel);
    }
  }
};

// Keyboard seeks use the step sizes from the Shortcuts settings; the on-screen buttons stay at 3s.
const seekDeltaMsForCommand = command => {
  const shortMs = Number(shortcutSteps.seekShortMs) || 3000;
  const longMs = Number(shortcutSteps.seekLongMs) || 10000;
  if (command === "seekBack") return -3000;
  if (command === "seekForward") return 3000;
  if (command === "keyboardSeekBack") return -shortMs;
  if (command === "keyboardSeekForward") return shortMs;
  if (command === "keyboardSeek10Back") return -longMs;
  if (command === "keyboardSeek10Forward") return longMs;
  return 0;
};

const formatSeekDelta = deltaMs => {
  const seconds = Math.abs(deltaMs) / 1000;
  const text = Number.isInteger(seconds) ? String(seconds) : seconds.toFixed(1);
  return `${deltaMs < 0 ? "-" : "+"}${text}s`;
};

const seekToastLabel = command => {
  const deltaMs = seekDeltaMsForCommand(command);
  if (deltaMs) return formatSeekDelta(deltaMs);
  if (command === "pictureInPicture" || command === "pip") return state.pipLabel || "";
  return "";
};

let seekbarHidingTimer = 0;

const clearSeekbarOnly = () => {
  if (seekbarHidingTimer) {
    window.clearTimeout(seekbarHidingTimer);
    seekbarHidingTimer = 0;
  }
  root.classList.remove("codeine-seeking-seekbar-only", "codeine-seeking-seekbar-hiding");
};

const hideSeekbarOnly = () => {
  if (!root.classList.contains("codeine-seeking-seekbar-only")) return;
  if (isScrubbing) return;
  root.classList.remove("codeine-seeking-seekbar-only");
  root.classList.add("codeine-seeking-seekbar-hiding");
  if (seekbarHidingTimer) {
    window.clearTimeout(seekbarHidingTimer);
  }
  seekbarHidingTimer = window.setTimeout(() => {
    seekbarHidingTimer = 0;
    root.classList.remove("codeine-seeking-seekbar-hiding");
  }, 240);
};

const triggerSeekbarOnlyOnSeek = () => {
  if (state.showSeekbarWhileSeeking === false) return;
  const isHidden = !state.controlsVisible || root.classList.contains("chrome-hidden");
  if (!isHidden) return;

  if (seekbarHidingTimer) {
    window.clearTimeout(seekbarHidingTimer);
    seekbarHidingTimer = 0;
  }
  root.classList.remove("codeine-seeking-seekbar-hiding");
  root.classList.add("codeine-seeking-seekbar-only");
};

window.playerSeekActivity = triggerSeekbarOnlyOnSeek;

const showCommandToast = command => {
  queueSettingToast(command);
  const seekLabel = seekToastLabel(command);
  if (seekLabel) {
    const seekDeltaMs = seekDeltaMsForCommand(command);
    if (seekDeltaMs) markSeek((Number(state.positionMs) || 0) + seekDeltaMs);
    triggerSeekbarOnlyOnSeek();
    showPlayerToast(seekLabel);
  }
};

const queueSettingToast = command => {
  if (command !== "resize" && command !== "speed") return;
  pendingSettingToastCommand = command;
  pendingSettingToastToken += 1;
  const token = pendingSettingToastToken;
  window.setTimeout(() => {
    if (pendingSettingToastCommand !== command || pendingSettingToastToken !== token) return;
    const icon = command === "speed" ? "icon-speed" : command === "resize" ? "icon-aspect" : null;
    showPlayerToast(settingToastLabel(command), { icon });
  }, 900);
  window.setTimeout(() => {
    if (pendingSettingToastCommand !== command || pendingSettingToastToken !== token) return;
    pendingSettingToastCommand = "";
  }, 2500);
};

const animationDelay = ms => new Promise(resolve => {
  window.setTimeout(resolve, prefersReducedMotion ? 1 : ms);
});

const normalizedParentalWarnings = () =>
  Array.isArray(state.parentalWarnings)
    ? state.parentalWarnings
        .map(warning => ({
          label: String(warning && warning.label || "").trim(),
          severity: String(warning && warning.severity || "").trim(),
          level: String(warning && warning.level || "").trim().toLowerCase(),
        }))
        .filter(warning => warning.label || warning.severity)
        .slice(0, 5)
    : [];

const parentalWarningKey = warnings =>
  warnings.map(warning => `${warning.label}\u0000${warning.severity}`).join("\u0001");

const PARENTAL_SEVERITY_COLORS = {
  severe: "#FF6B5E",
  moderate: "#FACC15",
  mild: "#4ADE80",
  unknown: "rgba(255, 255, 255, 0.5)",
};

const hideParentalGuide = () => {
  root.classList.remove("parental-visible", "parental-line-visible");
  parentalGuide.setAttribute("aria-hidden", "true");
  parentalGuideList.querySelectorAll(".parental-guide-row").forEach(row => {
    row.classList.remove("visible");
  });
};

const renderParentalGuideRows = warnings => {
  parentalGuideList.innerHTML = "";
  const rowHeight = 27;
  const rowGap = 3;
  const totalHeight = warnings.length > 0
    ? (rowHeight * warnings.length) + (rowGap * (warnings.length - 1))
    : 0;
  parentalGuideLine.style.height = `${totalHeight}px`;
  parentalGuideLine.innerHTML = "";
  warnings.forEach(warning => {
    const segment = document.createElement("div");
    segment.className = "parental-guide-segment";
    segment.style.background = PARENTAL_SEVERITY_COLORS[warning.level] || PARENTAL_SEVERITY_COLORS.unknown;
    parentalGuideLine.appendChild(segment);
  });

  warnings.forEach(warning => {
    const row = document.createElement("div");
    row.className = "parental-guide-row";

    const label = document.createElement("span");
    label.className = "parental-guide-label";
    label.textContent = warning.label;

    const separator = document.createElement("span");
    separator.className = "parental-guide-separator";
    separator.textContent = " · ";

    const severity = document.createElement("span");
    severity.className = "parental-guide-severity";
    severity.textContent = warning.severity;

    row.appendChild(label);
    row.appendChild(separator);
    row.appendChild(severity);
    parentalGuideList.appendChild(row);
  });
};

const runParentalGuideAnimation = async (warnings, key, runId) => {
  renderParentalGuideRows(warnings);
  parentalGuide.setAttribute("aria-hidden", "false");
  root.classList.add("parental-visible");
  await animationDelay(300);
  if (runId !== parentalGuideRunId) return;

  root.classList.add("parental-line-visible");
  await animationDelay(400);
  if (runId !== parentalGuideRunId) return;

  const rows = Array.from(parentalGuideList.querySelectorAll(".parental-guide-row"));
  for (const row of rows) {
    await animationDelay(80);
    if (runId !== parentalGuideRunId) return;
    row.classList.add("visible");
    await animationDelay(200);
    if (runId !== parentalGuideRunId) return;
  }

  await animationDelay(5000);
  if (runId !== parentalGuideRunId) return;

  for (const row of rows.slice().reverse()) {
    await animationDelay(60);
    if (runId !== parentalGuideRunId) return;
    row.classList.remove("visible");
    await animationDelay(150);
    if (runId !== parentalGuideRunId) return;
  }

  await animationDelay(100);
  if (runId !== parentalGuideRunId) return;
  root.classList.remove("parental-line-visible");

  await animationDelay(300);
  if (runId !== parentalGuideRunId) return;

  await animationDelay(200);
  if (runId !== parentalGuideRunId) return;
  root.classList.remove("parental-visible");
  await animationDelay(300);
  if (runId !== parentalGuideRunId) return;
  parentalGuide.setAttribute("aria-hidden", "true");
  parentalGuideCompletedKey = key;
  send("parentalGuideComplete", 0);
};

const syncParentalGuide = showOpening => {
  const warnings = normalizedParentalWarnings();
  const shouldShow = Boolean(state.showParentalGuide && warnings.length && !showOpening);
  if (!shouldShow) {
    parentalGuideRunId += 1;
    parentalGuideStartedKey = "";
    if (!state.showParentalGuide) {
      parentalGuideCompletedKey = "";
    }
    hideParentalGuide();
    return;
  }

  const key = parentalWarningKey(warnings);
  if (parentalGuideStartedKey === key || parentalGuideCompletedKey === key) return;
  parentalGuideStartedKey = key;
  parentalGuideRunId += 1;
  runParentalGuideAnimation(warnings, key, parentalGuideRunId);
};

// ── Clock & "Ends at" overlay helpers ─────────────────────────────────────
let wallClockFormatter = null;
const formatWallClock = () => {
  try {
    if (!wallClockFormatter) {
      wallClockFormatter = new Intl.DateTimeFormat(undefined, {
        hour: "numeric",
        minute: "2-digit",
      });
    }
    return wallClockFormatter.format(new Date());
  } catch (_) {
    const now = new Date();
    let h = now.getHours();
    const m = String(now.getMinutes()).padStart(2, '0');
    const ampm = h >= 12 ? 'PM' : 'AM';
    h = h % 12 || 12;
    return `${h}:${m} ${ampm}`;
  }
};

const computeEndsAt = () => {
  if (isLiveMode()) return '';
  const durationMs = Math.max(0, Number(state.durationMs) || 0);
  const positionMs = Math.max(0, Number(state.positionMs) || 0);
  if (durationMs <= 0) return '';
  const remainingMs = Math.max(0, durationMs - positionMs);
  // Parse playback speed from label like "1x", "1.5x", "2x"
  const speedStr = String(state.playbackSpeedLabel || '1x').replace(/x$/i, '');
  const speed = Math.max(0.01, parseFloat(speedStr) || 1.0);
  const wallRemainingMs = remainingMs / speed;
  const endsAt = new Date(Date.now() + wallRemainingMs);
  let h = endsAt.getHours();
  const m = String(endsAt.getMinutes()).padStart(2, '0');
  const ampm = h >= 12 ? 'PM' : 'AM';
  h = h % 12 || 12;
  return `Ends at ${h}:${m} ${ampm}`;
};

const updateStatsTimeRow = () => {
  if (!torrentStatsClock || !torrentStatsEnds) return;
  torrentStatsClock.textContent = formatWallClock();
  torrentStatsEnds.textContent = computeEndsAt();
};

// Live-tick the clock every second while the overlay exists
let statsClockIntervalId = null;
const startStatsClockTick = () => {
  if (statsClockIntervalId !== null) return;
  statsClockIntervalId = window.setInterval(() => {
    updateStatsTimeRow();
  }, 1000);
};
const stopStatsClockTick = () => {
  if (statsClockIntervalId === null) return;
  window.clearInterval(statsClockIntervalId);
  statsClockIntervalId = null;
};

let pauseClockIntervalId = null;
const startPauseClockTick = () => {
  if (pauseClockIntervalId !== null) return;
  pauseClockIntervalId = window.setInterval(() => {
    if (pauseClock) {
      pauseClock.textContent = formatWallClock();
    }
  }, 1000);
};
const stopPauseClockTick = () => {
  if (pauseClockIntervalId === null) return;
  window.clearInterval(pauseClockIntervalId);
  pauseClockIntervalId = null;
};
// ──────────────────────────────────────────────────────────────────────────

const syncTorrentStatsOverlay = suppressed => {
  if (!torrentStatsOverlay) return;
  const showClock = Boolean(state.showPlaybackTimeOverlay && !suppressed);
  const showStats = Boolean(state.showTorrentStatsOverlay && String(state.torrentStatsText || "").trim() && !suppressed);
  torrentStatsOverlay.hidden = !showClock && !showStats;
  if (torrentStatsTimeRow) torrentStatsTimeRow.hidden = !showClock;
  if (torrentStatsText) torrentStatsText.hidden = !showStats;
  if (!torrentStatsOverlay.hidden) {
    if (torrentStatsText) torrentStatsText.textContent = String(state.torrentStatsText || "").trim();
    updateStatsTimeRow();
    startStatsClockTick();
  } else {
    stopStatsClockTick();
  }
};

const togglePlaybackStatsOverlay = () => {
  isPlaybackStatsVisible = !isPlaybackStatsVisible;
  if (playbackStatsOverlay) {
    playbackStatsOverlay.hidden = !isPlaybackStatsVisible;
  }
  if (codeineStatsButton) {
    codeineStatsButton.classList.toggle("is-active", isPlaybackStatsVisible);
    codeineStatsButton.setAttribute("aria-pressed", String(isPlaybackStatsVisible));
  }
  if (statsButton) {
    statsButton.classList.toggle("active", isPlaybackStatsVisible);
    statsButton.setAttribute("aria-pressed", String(isPlaybackStatsVisible));
  }
  send("setPlaybackStatsVisible", isPlaybackStatsVisible ? 1 : 0);
  if (isPlaybackStatsVisible) {
    renderPlaybackStats();
  }
};

const renderPlaybackStatsMetadata = () => {
  const metadata = state.playbackStatsMetadata || {};
  const row = (id, label, value) => {
    const element = document.getElementById(id);
    const container = document.getElementById(id + "Row");
    const text = typeof value === "string" ? value.trim() : "";
    container.hidden = !text;
    setText(document.getElementById(id + "Label"), label);
    setText(element, text);
  };
  row("statAudioLanguage", metadata.languageLabel, metadata.audioLanguage);
  row("statSubtitleLanguage", metadata.languageLabel, metadata.subtitleLanguage);
  row("statSubtitleSource", metadata.subtitleSourceLabel, metadata.subtitleSource);
  row("statStreamDescription", metadata.descriptionLabel, metadata.streamDescription);
  row("statPlaybackEngine", metadata.engineLabel, metadata.playbackEngine);
  row("statServerSummary", metadata.serverLabel, metadata.serverSummary);
  if (metadata.subtitleName) setText(statSubtitleTrack, metadata.subtitleName);
  const logo = document.getElementById("statProviderLogo");
  const logoUrl = metadata.providerLogo || "";
  if (logo.dataset.source !== logoUrl) {
    logo.dataset.source = logoUrl;
    logo.hidden = !logoUrl;
    logo.onerror = () => { logo.hidden = true; };
    if (logoUrl) logo.src = logoUrl;
    else logo.removeAttribute("src");
  }
};

// mpv reports demuxer names (e.g. "matroska,webm", "mov,mp4,m4a,3gp,3g2,mj2"); show the familiar label.
const FILE_FORMAT_LABELS = [
  [/^matroska/, "MKV"],
  [/^webm/, "WebM"],
  [/^mov,mp4/, "MP4"],
  [/^(hls|applehttp)/, "HLS"],
  [/^dash/, "DASH"],
  [/^mpegts/, "MPEG-TS"],
  [/^mpeg/, "MPEG-PS"],
  [/^avi/, "AVI"],
  [/^flv/, "FLV"],
  [/^asf/, "WMV"],
  [/^ogg/, "OGG"],
];

const formatFileFormat = (raw) => {
  const value = (raw || "").trim().toLowerCase();
  if (!value) return "-";
  const match = FILE_FORMAT_LABELS.find(([pattern]) => pattern.test(value));
  return match ? match[1] : value.split(",")[0].toUpperCase();
};

const formatHdr = (stats) => {
  const dvProfile = Number(stats.dolbyVisionProfile) || 0;
  const gamma = (stats.videoGamma || "").toLowerCase();
  if (dvProfile > 0) return `Dolby Vision (profile ${dvProfile})`;
  if (gamma === "pq") return "HDR10 (PQ)";
  if (gamma === "hlg") return "HLG";
  if (!gamma) return "-";
  return (stats.videoPrimaries || "").toLowerCase() === "bt.2020" ? "SDR (BT.2020)" : "SDR";
};

const AO_LABELS = { wasapi: "WASAPI", openal: "OpenAL", sdl: "SDL", null: "None" };

// mpv tags bitstream passthrough output as "spdif-<codec>" (e.g. spdif-eac3, spdif-truehd).
const formatAudioOutput = (stats) => {
  const driverRaw = stats.audioOutputDriver || "";
  const driver = AO_LABELS[driverRaw] || driverRaw.toUpperCase();
  const format = (stats.audioOutputFormat || "").toLowerCase();
  if (!driver && !format) return "-";
  let route = "";
  if (format.startsWith("spdif-")) {
    route = `passthrough (${format.slice("spdif-".length).toUpperCase()})`;
  } else if (format) {
    const channels = stats.audioOutputChannels ? ` ${stats.audioOutputChannels}` : "";
    route = `decoded → PCM${channels}`;
  }
  return [driver, route].filter(Boolean).join(" · ");
};

const formatFileSize = (bytes) => {
  const GB = 1024 ** 3;
  const MB = 1024 ** 2;
  if (bytes >= GB) return `${(bytes / GB).toFixed(2)} GB`;
  if (bytes >= MB) return `${(bytes / MB).toFixed(1)} MB`;
  return `${Math.round(bytes / 1024)} KB`;
};

const renderPlaybackStats = () => {
  if (!isPlaybackStatsVisible || !playbackStatsOverlay) return;
  const stats = state.playbackStats || {};
  const mpv = stats.mpv;
  const svpAttached = mpv ? mpv.svp === "attached" : Boolean(state.svpActive);

  // Video
  setText(statVideoFormat, formatFileFormat(stats.fileFormat));
  setText(statVideoCodec, stats.videoCodec ? stats.videoCodec.toUpperCase() : "-");
  setText(statVideoDecoder, stats.videoDecoder ? `${stats.videoDecoder} (Hardware)` : "Software / Auto");
  setText(statVideoResolution, stats.videoResolution || "-");
  const fileSize = Number(stats.fileSizeBytes) || 0;
  document.getElementById("statFileSizeRow").hidden = fileSize <= 0;
  if (fileSize > 0) setText(document.getElementById("statFileSize"), formatFileSize(fileSize));
  setText(document.getElementById("statOutputResolution"), stats.outputResolution || "-");
  setText(document.getElementById("statVideoHdr"), formatHdr(stats));

  const statText = (id, value) => setText(document.getElementById(id), value);
  const frequency = (value, unit) => value > 0 ? `${Number(value).toFixed(2)} ${unit}` : "Unavailable";
  setText(statVideoFps, frequency(stats.containerFps, "fps"));
  statText("statFilteredFps", frequency(stats.outputFps, "fps"));
  document.getElementById("statFilteredFpsSvp").hidden = !svpAttached;
  statText("statDisplayRefresh", frequency(stats.displayFps, "Hz"));

  // Video Bitrate
  const vBitrate = Number(stats.videoBitrateKbps) || 0;
  setText(statVideoBitrate, vBitrate > 0 ? `${vBitrate.toLocaleString()} kbps` : "-");

  // Dropped Frames
  const dropCount = value => Number.isFinite(value) ? value.toLocaleString() : "Unavailable";
  setText(statVideoDropped, dropCount(stats.droppedFrames));
  statText("statRendererDropped", dropCount(stats.voDroppedFrames));

  // Color / Pixel
  setText(statVideoColor, stats.videoColor || "-");

  // Audio
  setText(statAudioCodec, stats.audioCodec ? stats.audioCodec.toUpperCase() : "-");
  setText(statAudioChannels, stats.audioChannels || "-");
  const sampleRate = Number(stats.audioSampleRateHz) || 0;
  setText(statAudioSampleRate, sampleRate > 0 ? `${sampleRate.toLocaleString()} Hz` : "-");
  const aBitrate = Number(stats.audioBitrateKbps) || 0;
  setText(statAudioBitrate, aBitrate > 0 ? `${aBitrate.toLocaleString()} kbps` : "-");
  setText(document.getElementById("statAudioOutput"), formatAudioOutput(stats));
  const selectedAudio = (state.audioTracks || []).find(t => t.selected);
  setText(statAudioTrack, selectedAudio ? (selectedAudio.title || selectedAudio.language || selectedAudio.label || "Track") : "-");

  // Subtitles
  const selectedSub = (state.subtitleTracks || []).find(t => t.selected);
  setText(statSubtitleTrack, selectedSub ? (selectedSub.title || selectedSub.language || selectedSub.label || "Track") : "None");
  const subDelay = Number(state.subtitleDelayMs) || 0;
  setText(statSubtitleDelay, `${subDelay >= 0 ? "+" : ""}${subDelay} ms`);

  // Enhancements
  const readySvp = state.svpMode && state.svpMode !== "off"
    ? (state.svpAvailable === false ? "Unavailable" : `Ready (${state.svpMode})`)
    : "Off";
  const svpProfile = mpv?.svpProfile || state.svpProfile;
  const attachedSvp = svpProfile ? `Attached (${svpProfile})` : "Attached";
  const attachmentLabels = { attached: "Attached", failed: "Failed", unavailable: "Unavailable", off: "Off" };
  const svp = mpv ? ({
    attached: attachedSvp, unavailable: "Unavailable", failed: "Failed", off: readySvp,
  }[mpv.svp] || "Unavailable") : (svpAttached ? attachedSvp : readySvp);
  setText(statEnhancementSvp, svp);
  setText(statEnhancementUpscaler, state.animeUpscalerActive ? "Active" : (state.animeUpscalerOption || "Off"));
  setText(statEnhancementNightMode, mpv && mpv.nightMode !== "attached" ? (attachmentLabels[mpv.nightMode] || "Unavailable") : nightModeLevelLabel(Math.max(0, NIGHT_MODE_LEVELS.indexOf(state.audioNightMode))));
  document.getElementById("statRtxRow").hidden = !mpv;
  statText("statEnhancementRtx", mpv?.rtx === "suspended" ? "Suspended while SVP is attached" : (attachmentLabels[mpv?.rtx] || "Unavailable"));
  const tintColor = state.eyeFilterColor || "#000000";
  const tint = /^(#)?bw$/i.test(tintColor) ? "#000000" : tintColor;
  const tintOpacity = Math.round(Math.max(0.10, Math.min(0.80, state.eyeFilterOpacity ?? 0.35)) * 100);
  statText("statEnhancementTint", state.eyeFilterEnabled ? `${tint} · ${tintOpacity}% opacity` : "Off");
  setText(statEnhancementSpeed, state.playbackSpeedLabel || "1x");
  setText(statEnhancementAspect, state.resizeModeLabel || "Fit");

  document.getElementById("statsSectionMpv").hidden = !mpv;
  syncPlaybackStatsTabs();
  if (mpv) {
    const configStatus = {
      off: "Custom config off",
      empty: "No custom options",
      loaded: "Custom config loaded",
      fallback: "Defaults after config error",
    }[stats.mpvConfigStatus] || "Unavailable";
    statText("statMpvConfig", stats.mpvConfigReopen ? `${configStatus}\nReopen to apply` : configStatus);
    statText("statMpvCustomOptions", mpv.customOptions?.length ? mpv.customOptions.join(", ") : "None");
    const renderer = [mpv.currentVo, mpv.currentGpuContext || mpv["gpu-api"]].filter(Boolean).join(" · ");
    statText("statMpvRenderer", renderer || "Unavailable");
    statText("statMpvScaling", `Luma: ${mpv.scale || "Default"} · Chroma: ${mpv.cscale || "Default"} · Downscale: ${mpv.dscale || "Default"}`);
    const flag = value => value === "yes" ? "on" : value === "no" ? "off" : (value || "?");
    statText("statMpvScalingOptions", `Linear downscaling: ${flag(mpv["linear-downscaling"])} · Correct downscaling: ${flag(mpv["correct-downscaling"])} · Sigmoid: ${flag(mpv["sigmoid-upscaling"])}`);
    const targetPeak = mpv["target-peak"];
    statText("statMpvHdr", `Peak detection: ${flag(mpv["hdr-compute-peak"])} · Gamut: ${mpv["gamut-mapping-mode"] || "Default"} · Target peak: ${targetPeak && targetPeak !== "auto" ? `${targetPeak} nits` : "auto"}`);
    statText("statMpvDeband", mpv.deband || "Unavailable");
    statText("statMpvDither", mpv["dither-depth"] || "Unavailable");
    statText("statMpvToneMap", mpv["tone-mapping"] || "Unavailable");
    const displaySyncStatus = mpv.displaySyncActive === true ? "Active"
      : mpv.displaySyncActive === false ? "Inactive" : "Status unavailable";
    statText("statMpvDisplaySync", mpv.videoSync ? `${mpv.videoSync} · ${displaySyncStatus}` : displaySyncStatus);
    const interpolationStatus = mpv.displaySyncActive === false ? "Enabled · display sync inactive"
      : "Enabled";
    statText("statMpvInterpolation", mpv.interpolation === "yes"
      ? `${interpolationStatus} · ${mpv.tscale || "default"}`
      : mpv.interpolation === "no" ? "Off" : "Unavailable");
    const timingCount = value => Number.isFinite(value) ? value.toLocaleString() : "?";
    const speed = Number(mpv.speedCorrection);
    const speedText = speed > 0 && mpv.displaySyncActive ? ` · Speed: ${speed >= 1 ? "+" : ""}${((speed - 1) * 100).toFixed(3)}%` : "";
    statText("statMpvTiming", `Mistimed: ${timingCount(mpv.mistimedFrames)} · Delayed: ${timingCount(mpv.delayedFrames)}${speedText}`);
    statText("statMpvShaders", mpv.shaders?.length ? mpv.shaders.join("\n") : "None");
    document.getElementById("statMpvShaderErrorRow").hidden = !mpv.shaderError;
    statText("statMpvShaderError", mpv.shaderError || "");
    const filterChain = filters => filters == null ? "Unavailable" : (filters.map(filter =>
      `${filter.label ? `@${filter.label}: ` : ""}${filter.name}${filter.enabled ? "" : " (disabled)"}`
    ).join(" → ") || "None");
    statText("statMpvVf", filterChain(mpv.vf));
    statText("statMpvAf", filterChain(mpv.af));
  }

  // Buffer & Network
  const cacheDur = Number(stats.cacheDurationSec) || 0;
  setText(statBufferDuration, cacheDur > 0 ? `${cacheDur.toFixed(1)} s` : "0.0 s");
  const cacheUsed = Number(stats.cacheUsedBytes) || 0;
  if (cacheUsed >= 1024 * 1024) {
    setText(statBufferSize, `${(cacheUsed / (1024 * 1024)).toFixed(1)} MB`);
  } else if (cacheUsed > 0) {
    setText(statBufferSize, `${(cacheUsed / 1024).toFixed(0)} KB`);
  } else {
    setText(statBufferSize, "0 MB");
  }
  const cacheSpeed = Number(stats.cacheSpeedBytes) || 0;
  if (cacheSpeed >= 1024 * 1024) {
    setText(statBufferSpeed, `${(cacheSpeed / (1024 * 1024)).toFixed(2)} MB/s`);
  } else if (cacheSpeed > 0) {
    setText(statBufferSpeed, `${(cacheSpeed / 1024).toFixed(0)} KB/s`);
  } else {
    setText(statBufferSpeed, "0 MB/s");
  }
  const parallelRow = document.getElementById("statParallelRow");
  if (parallelRow) {
    const limit = Number(stats.parallelConnectionLimit) || 0;
    parallelRow.hidden = limit <= 0;
    if (limit > 0) {
      const active = Number(stats.parallelActiveConnections) || 0;
      const rate = Number(stats.parallelBytesPerSecond) || 0;
      const rateText = rate >= 1024 * 1024 ? `${(rate / (1024 * 1024)).toFixed(2)} MB/s` : `${(rate / 1024).toFixed(0)} KB/s`;
      setText(document.getElementById("statParallelText"),
        `${active} / ${limit} active · ${rateText}${stats.parallelDegraded ? " · limited by host" : ""}`);
    }
  }
  if (statP2pRow && statP2pText) {
    const torrentText = String(state.torrentStatsText || "").trim();
    if (torrentText) {
      statP2pRow.hidden = false;
      setText(statP2pText, torrentText);
    } else {
      statP2pRow.hidden = true;
    }
  }

  // Stream & Source
  setText(statSourceTitle, state.title || "-");
  setText(statSourceProvider, state.providerName || "-");
  setText(statSourceStream, state.streamTitle || "-");
  const pos = formatTime(state.positionMs || 0);
  const dur = formatTime(state.durationMs || 0);
  setText(statSourceTime, `${pos} / ${dur}`);
  renderPlaybackStatsMetadata();
};

const cssColorOrFallback = (value, fallback) => {
  const text = String(value || "").trim();
  return /^(#[0-9a-fA-F]{3,8}|rgba?\([^)]+\))$/.test(text) ? text : fallback;
};

let lastAppliedThemeSignature = "";
const getThemeSignature = () => [
  state.themeAccentColor || "",
  (state.themeAccentGradientColors || []).join(","),
  state.themeAccentStrongColor || "",
  state.themeOnAccentColor || "",
  state.themeFocusColor || "",
  state.themeSelectedSurfaceColor || "",
  state.themeSelectedSurfaceHoverColor || "",
  state.themeSelectedRingColor || "",
  state.themeTimelineFillColor || "",
  state.themeTimelineTrackColor || "",
  state.themeBufferingColor || "",
  state.themeBufferingTrackColor || "",
  state.themeControlForegroundColor || "",
  state.themeSurfaceElevatedColor || "",
  state.themeSurfaceCardColor || "",
  state.themeSurfacePopoverColor || "",
  state.themeTextPrimaryColor || "",
  state.themeTextSecondaryColor || "",
  state.themeTextMutedColor || "",
  state.themeBorderDefaultColor || "",
].join("##");

const applyTheme = () => {
  const sig = getThemeSignature();
  if (sig === lastAppliedThemeSignature) return;
  lastAppliedThemeSignature = sig;
  const style = document.documentElement.style;
  const gradientColors = Array.isArray(state.themeAccentGradientColors)
    ? state.themeAccentGradientColors.map(color => cssColorOrFallback(color, "")).filter(Boolean)
    : [];
  const loadingColors = gradientColors.length > 0
    ? gradientColors
    : [cssColorOrFallback(state.themeAccentColor, "#2f6fed")];
  openingLoadingIndicator.setColors(loadingColors);
  bufferingLoadingIndicator.setColors(loadingColors);
  if (gradientColors.length > 1) {
    style.setProperty("--theme-accent-gradient", `linear-gradient(to right, ${gradientColors.join(", ")})`);
    style.setProperty("--theme-accent-gradient-vertical", `linear-gradient(to bottom, ${gradientColors.join(", ")})`);
  } else {
    style.removeProperty("--theme-accent-gradient");
    style.removeProperty("--theme-accent-gradient-vertical");
  }
  const setColor = (name, value, fallback) => {
    style.setProperty(name, cssColorOrFallback(value, fallback));
  };
  setColor("--theme-accent", state.themeAccentColor, "#2f6fed");
  setColor("--theme-accent-strong", state.themeAccentStrongColor, "#3c7bff");
  setColor("--theme-on-accent", state.themeOnAccentColor, "#fff");
  setColor("--theme-focus", state.themeFocusColor, "#9ecaff");
  setColor("--theme-selected-surface", state.themeSelectedSurfaceColor, "#26384f");
  setColor("--theme-selected-surface-hover", state.themeSelectedSurfaceHoverColor, "#2d4565");
  setColor("--theme-selected-ring", state.themeSelectedRingColor, "rgba(47, 111, 237, .35)");
  setColor("--theme-timeline-fill", state.themeTimelineFillColor, "#fff");
  setColor("--theme-timeline-track", state.themeTimelineTrackColor, "rgba(255, 255, 255, .3)");
  setColor("--theme-buffering", state.themeBufferingColor, "#fff");
  setColor("--theme-buffering-track", state.themeBufferingTrackColor, "rgba(255, 255, 255, .35)");
  setColor("--theme-control-foreground", state.themeControlForegroundColor, "#fff");
  setColor("--theme-surface-elevated", state.themeSurfaceElevatedColor, "#16171d");
  setColor("--theme-surface-card", state.themeSurfaceCardColor, "rgba(255, 255, 255, .08)");
  setColor("--theme-surface-popover", state.themeSurfacePopoverColor, "rgba(255, 255, 255, .08)");
  setColor("--theme-text-primary", state.themeTextPrimaryColor, "#fff");
  setColor("--theme-text-secondary", state.themeTextSecondaryColor, "rgba(255, 255, 255, .72)");
  setColor("--theme-text-muted", state.themeTextMutedColor, "rgba(255, 255, 255, .6)");
  setColor("--theme-border-default", state.themeBorderDefaultColor, "rgba(255, 255, 255, .12)");
  setColor("--theme-danger", state.themeDangerColor, "#e36a8a");
};

const formatTime = milliseconds => {
  if (!Number.isFinite(milliseconds) || milliseconds < 0) milliseconds = 0;
  const total = Math.floor(milliseconds / 1000);
  const h = Math.floor(total / 3600);
  const m = Math.floor((total % 3600) / 60);
  const s = total % 60;
  return h > 0
    ? `${h}:${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`
    : `${String(m).padStart(2, "0")}:${String(s).padStart(2, "0")}`;
};

// The range thumb travels from half its width to width minus half, so a plain percent fill stops short of the
// thumb centre and the hover fill shows through. Map the fill end onto the thumb centre instead.
const CODEINE_SEEK_THUMB_PX = 14;
let codeineSeekTrackWidth = 0;
let codeineLastProgressPercent = 0;
const codeineThumbAlignedPercent = percent => {
  codeineLastProgressPercent = percent;
  const width = codeineSeekTrackWidth;
  if (!(width > CODEINE_SEEK_THUMB_PX)) return percent;
  const half = CODEINE_SEEK_THUMB_PX / 2;
  return ((half + (percent / 100) * (width - CODEINE_SEEK_THUMB_PX)) / width) * 100;
};
// The raw fill shows while the thumb is hidden; the stylesheet swaps in the thumb-aligned one while it is visible.
const applyCodeineSeekProgress = percent => {
  codeineSeekContainer.style.setProperty("--progress-raw", `${percent}%`);
  codeineSeekContainer.style.setProperty("--progress-thumb", `${codeineThumbAlignedPercent(percent)}%`);
};
if (codeineSeekContainer && window.ResizeObserver) {
  new ResizeObserver(() => {
    codeineSeekTrackWidth = codeineSeekContainer.clientWidth;
    applyCodeineSeekProgress(codeineLastProgressPercent);
  }).observe(codeineSeekContainer);
}

const liveChip = document.getElementById("liveChip");
const codeineLiveChip = document.getElementById("codeineLiveChip");

// Live: the LIVE chip (which also jumps back to live) instead of position / length.
// Returns false when not live, leaving the regular labels to setProgress.
const renderLiveTime = (timePositionMs, durationMs) => {
  const live = isLiveMode();
  root.classList.toggle("live-mode", live);
  root.classList.toggle("live-no-rewind", live && liveRewindMs() <= 0);
  for (const chip of [liveChip, codeineLiveChip]) {
    if (!chip) continue;
    if (chip.hidden === live) chip.hidden = !live;
  }
  if (!live) return false;
  const behindMs = isScrubbing || frozenSeekTimePositionMs !== null
    ? Math.max(0, durationMs - timePositionMs)
    : liveTimeline.behindMs;
  const atLive = behindMs < LIVE_EDGE_TOLERANCE_MS;
  const liveLabel = state.liveLabel || "LIVE";
  const goToLiveLabel = state.goToLiveLabel || "Go to live";
  for (const chip of [liveChip, codeineLiveChip]) {
    if (!chip) continue;
    chip.classList.toggle("behind", !atLive);
    setTextContent(chip.querySelector(".live-chip-label"), liveLabel);
    setTextContent(chip.querySelector(".live-chip-behind"), atLive ? "" : formatLiveBehind(behindMs));
    setAttr(chip, "aria-label", atLive ? liveLabel : `${liveLabel} ${formatLiveBehind(behindMs)}. ${goToLiveLabel}`);
    setAttr(chip, "data-tooltip", goToLiveLabel);
  }
  // The bar's time labels are hidden while live; the chip carries the distance behind.
  seek.setAttribute("aria-valuetext", atLive ? liveLabel : formatLiveBehind(behindMs));
  return true;
};

const setProgress = (positionMs, durationMs, bufferedPositionMs = state.bufferedPositionMs) => {
  const timePositionMs = frozenSeekTimePositionMs ?? positionMs;
  renderedTimePositionMs = timePositionMs;
  const percent = durationMs > 0 ? Math.max(0, Math.min(100, positionMs / durationMs * 100)) : 0;
  seek.value = String(percent * 10);
  seek.setAttribute("aria-valuetext", `${formatTime(timePositionMs)} / ${formatTime(durationMs)}`);
  seek.style.setProperty("--progress", `${percent}%`);
  const bufferedMs = Math.max(positionMs, Number(bufferedPositionMs) || 0);
  let bufferedPercent = 0;
  if (durationMs > 0) {
    if (bufferedMs >= durationMs - 2000 || positionMs >= durationMs - 1500 || (bufferedMs / durationMs) >= 0.985) {
      bufferedPercent = 100;
    } else {
      bufferedPercent = Math.max(0, Math.min(100, (bufferedMs / durationMs) * 100));
    }
  }
  seek.style.setProperty("--buffered", `${bufferedPercent}%`);
  if (codeineSeekContainer) {
    applyCodeineSeekProgress(percent);
    codeineSeekContainer.style.setProperty("--buffered", `${bufferedPercent}%`);
  }
  seek.style.setProperty("--bufferProgress", `${bufferedPercent}%`);
  if (renderLiveTime(timePositionMs, durationMs)) {
    syncVolumeControl();
    return;
  }
  setTextContent(positionLabel, formatTime(timePositionMs));
  setTextContent(durationLabel, formatTime(durationMs));
  if (timeLabel) {
    durationMs = durationMs - (durationMs % 1000);
    if (timeLabelShowRemaining) {
      let remainingTimeMs = durationMs - timePositionMs + (timePositionMs % 1000 == 0 ? 0 : 1000);
      setTextContent(timeLabel, `-${formatTime(remainingTimeMs)}`);
    } else {
      setTextContent(timeLabel, `${formatTime(timePositionMs)} / ${formatTime(durationMs)}`);
    }
  }
  if (codeineTimeLabel) {
    setTextContent(codeineTimeLabel, `${formatTime(timePositionMs)} / ${formatTime(durationMs)}`);
  }
  if (codeinePosition) setTextContent(codeinePosition, formatTime(timePositionMs));
  if (codeineDuration) {
    let durText;
    if (codeineShowRemaining && durationMs > 0) {
      const remainingMs = Math.max(0, durationMs - timePositionMs);
      durText = `-${formatTime(remainingMs)}`;
    } else {
      durText = formatTime(durationMs);
    }
    setTextContent(codeineDuration, durText);
  }
  syncVolumeControl();
};

const setText = (element, text) => {
  if (!element) return;
  const clean = text || "";
  setTextContent(element, clean);
  const isHidden = !clean;
  if (element.hidden !== isHidden) element.hidden = isHidden;
};

let playerBadgesSignature = "";

function formatCssColor(colorStr) {
  if (!colorStr) return null;
  let str = String(colorStr).trim();
  if (!str) return null;
  const hex = str.replace(/^#/, "");
  if (/^[0-9a-fA-F]{6}$/.test(hex)) {
    return '#' + hex;
  }
  if (/^[0-9a-fA-F]{8}$/.test(hex)) {
    const a = parseInt(hex.substring(0, 2), 16) / 255;
    const r = parseInt(hex.substring(2, 4), 16);
    const g = parseInt(hex.substring(4, 6), 16);
    const b = parseInt(hex.substring(6, 8), 16);
    if (a <= 0) return null;
    return `rgba(${r}, ${g}, ${b}, ${a.toFixed(3)})`;
  }
  return str.startsWith('#') ? str : '#' + str;
}

const renderPlayerBadges = () => {
  const badges = Array.isArray(state.badges) ? state.badges : [];
  const signature = JSON.stringify(badges);
  if (signature === playerBadgesSignature) return;
  playerBadgesSignature = signature;

  const populate = (container) => {
    if (!container) return;
    container.textContent = "";
    badges.forEach((badge) => {
      const chip = document.createElement("span");
      chip.className = "player-badge";
      if (String(badge.tagStyle || "").toLowerCase() === "filled") {
        const bg = formatCssColor(badge.tagColor);
        if (bg) chip.style.background = bg;
      }
      const borderColor = formatCssColor(badge.borderColor);
      if (borderColor) chip.style.borderColor = borderColor;
      const image = document.createElement("img");
      image.alt = badge.name || "";
      image.draggable = false;
      image.addEventListener("error", () => chip.remove());
      image.addEventListener("load", () => { container.hidden = !container.childElementCount; });
      image.src = badge.imageUrl;
      chip.appendChild(image);
      container.appendChild(chip);
    });
    container.hidden = badges.length === 0;
  };

  populate(playerBadges);
  populate(codeinePlayerBadges);
};

const setVisible = (element, visible) => {
  if (element) element.hidden = !visible;
};

const setActionButtonLabel = (command, label) => {
  const button = document.querySelector(`.action[data-command="${command}"]`);
  if (!button) return;
  const text = String(label || "").trim();
  if (!text) return;
  setAttr(button, "aria-label", text);
};

const setImageVisualState = (element, stateName) => {
  const frame = element.parentElement;
  [element, frame].filter(Boolean).forEach(target => {
    target.classList.remove("image-loading", "image-loaded", "image-error");
    if (stateName) target.classList.add(`image-${stateName}`);
  });
};

const setImageSource = (element, source) => {
  const url = String(source || "").trim();
  if (!url) {
    element.removeAttribute("src");
    element.removeAttribute("data-loaded-src");
    setImageVisualState(element, "");
    return "";
  }
  const currentUrl = element.getAttribute("src") || "";
  const loadedUrl = element.getAttribute("data-loaded-src") || "";
  if (currentUrl !== url) {
    // Loading-screen images opt into sync decoding: an async one may be painted as a blank first frame.
    element.setAttribute("decoding", element.getAttribute("data-decoding") || "async");
    setImageVisualState(element, "loading");
    element.onload = () => {
      if (element.getAttribute("src") !== url) return;
      element.setAttribute("data-loaded-src", url);
      window.requestAnimationFrame(() => setImageVisualState(element, "loaded"));
    };
    element.onerror = () => {
      if (element.getAttribute("src") !== url) return;
      element.removeAttribute("data-loaded-src");
      setImageVisualState(element, "error");
    };
    element.setAttribute("src", url);
    if (element.complete && element.naturalWidth > 0) {
      element.onload();
    }
  } else if (loadedUrl === url) {
    setImageVisualState(element, "loaded");
  }
  return url;
};

const resetPauseMetadataTimer = () => {
  window.clearTimeout(pauseMetadataTimer);
  pauseMetadataTimer = 0;
  pauseMetadataReady = false;
  pauseMetadataEligibilityKey = "";
};

const syncPauseMetadataTimer = showOpening => {
  const durationMs = Math.max(0, Number(state.durationMs) || 0);
  const eligible = Boolean(
    state.pauseOverlayEnabled &&
    !state.isPlaying &&
    !state.isEnded &&
    // A live stream has no length; with rewinding off its window is empty too.
    (durationMs > 0 || isLiveMode()) &&
    !showOpening,
  );
  const key = eligible ? `${state.title || ""}:${state.episodeText || state.pauseOverlayEpisodeInfo || ""}` : "";
  if (!eligible) {
    resetPauseMetadataTimer();
    return;
  }
  if (pauseMetadataEligibilityKey === key) return;
  window.clearTimeout(pauseMetadataTimer);
  pauseMetadataReady = false;
  pauseMetadataEligibilityKey = key;
  pauseMetadataTimer = window.setTimeout(() => {
    pauseMetadataTimer = 0;
    pauseMetadataReady = true;
    renderChrome();
  }, 5000);
};

const renderPauseMetadataOverlay = showOpening => {
  syncPauseMetadataTimer(showOpening);

  const logoUrl = setImageSource(pauseLogo, state.pauseOverlayLogo);
  const titleText = String(state.title || "").trim();
  const episodeInfo = String(state.pauseOverlayEpisodeInfo || "").trim();
  const episodeTitleText = String(state.pauseOverlayEpisodeTitle || "").trim();
  const descriptionText = String(state.pauseOverlayDescription || "").trim();
  const showOverlay = Boolean(
    state.pauseOverlayEnabled &&
    pauseMetadataReady &&
    !state.isPlaying &&
    !state.isEnded &&
    (!state.controlsVisible || (state.isInPip && isPipPointerOutside)) &&
    !hasOpenModal() &&
    !showOpening,
  );

  if (pauseWatchingLabel) {
    pauseWatchingLabel.textContent = state.pauseOverlayWatchingLabel || "";
  }
  pauseLogo.hidden = !logoUrl;
  pauseTitle.textContent = titleText;
  pauseTitle.hidden = Boolean(logoUrl || !titleText);
  pauseEpisodeInfo.textContent = episodeInfo;
  pauseEpisodeInfo.hidden = !episodeInfo;
  pauseEpisodeTitle.textContent = episodeTitleText;
  pauseEpisodeTitle.hidden = !episodeTitleText;
  pauseDescription.textContent = descriptionText;
  pauseDescription.hidden = !descriptionText;
  pauseMetadataOverlay.classList.toggle("visible", showOverlay);
  pauseMetadataOverlay.setAttribute("aria-hidden", showOverlay ? "false" : "true");
  if (pauseClock) {
    if (showOverlay) {
      pauseClock.textContent = formatWallClock();
      startPauseClockTick();
    } else {
      stopPauseClockTick();
    }
  }
};

const normalizedOpeningProgress = () => {
  const progress = Number(state.openingProgress);
  return Number.isFinite(progress) ? Math.max(0, Math.min(1, progress)) : null;
};

const playbackErrorText = () => String(state.playbackErrorMessage || "").trim();

const rangePositionMs = () => {
  const durationMs = Math.max(0, Number(state.durationMs) || 0);
  if (durationMs <= 0) return 0;
  const rawMs = Math.round(durationMs * Number(seek.value) / 1000);
  return durationMs > 2000 ? Math.min(rawMs, durationMs - 1500) : rawMs;
};

const modalByName = {
  audio: audioModal,
  subtitles: subtitleModal,
  speed: speedModal,
  aspect: aspectModal,
  quality: qualityModal,
  shaders: shaderModal,
  eyeFilter: eyeFilterModal,
  sources: sourceModal,
  episodes: episodesModal,
  chapters: chaptersModal,
  submitIntro: submitIntroModal,
  p2pConsent: p2pConsentModal,
  party: partyModal,
};
const modalElements = Object.values(modalByName);
const hasOpenModal = () => Boolean(
  activeModal ||
  modalElements.some(modal => Boolean(modal) && (!modal.hidden || modal.classList.contains("modal-visible") || modal.classList.contains("modal-closing")))
);
const modalCloseTimers = new Map();

const setModalVisibility = (modal, visible, animated = true) => {
  const pendingTimer = modalCloseTimers.get(modal);
  if (pendingTimer) {
    window.clearTimeout(pendingTimer);
    modalCloseTimers.delete(modal);
  }
  if (visible) {
    modal.dataset.modalState = "open";
    modal.hidden = false;
    modal.classList.remove("modal-closing");
    window.requestAnimationFrame(() => {
      if (modal.dataset.modalState === "open") {
        modal.classList.add("modal-visible");
      }
    });
    return;
  }

  modal.dataset.modalState = "closed";
  modal.classList.remove("modal-visible");
  if (!animated || modal.hidden) {
    modal.hidden = true;
    modal.classList.remove("modal-closing");
    return;
  }

  modal.classList.add("modal-closing");
  const timer = window.setTimeout(() => {
    modalCloseTimers.delete(modal);
    if (modal.dataset.modalState === "closed") {
      modal.hidden = true;
      modal.classList.remove("modal-closing");
      renderChrome();
    }
  }, modalTransitionMs);
  modalCloseTimers.set(modal, timer);
};

const closePlayerModal = (notifyDismiss = false, animated = true) => {
  if (fontPickerOpen) setFontPickerOpen(false);
  const closingModal = activeModal;
  activeModal = "";
  lastRenderedModal = "";
  lastRenderedModalSignature = "";
  modalElements.forEach(modal => {
    setModalVisibility(modal, false, animated);
  });
  if (notifyDismiss && closingModal === "p2pConsent") {
    send("cancelP2pForPlayerControls", 0);
  }
  if (closingModal === "subtitles" && state.secondarySubtitleSupported) send("subtitleSlot", 0);
  if (closingModal === "episodes") onEpisodesModalClosed();
  if (closingModal === "party") onPartyModalClosed();
  focusShortcutRoot();
  isChromePointerDown = false;
  isChromeFocusInside = false;
  const targetUnderPointer = (lastPointerClientX >= 0 && lastPointerClientY >= 0)
    ? document.elementFromPoint(lastPointerClientX, lastPointerClientY)
    : null;
  isChromePointerInside = Boolean(targetUnderPointer && isChromeInteractionTarget(targetUnderPointer));
  renderChrome();
  noteChromeActivity(true);
};

const openPlayerModal = modal => {
  closeQuickMenu();
  if (state.isInPip) return;
  const targetModal = modalByName[modal];
  if (!targetModal) {
    closePlayerModal(false);
    return;
  }
  if (activeModal === "subtitles" && modal !== "subtitles" && state.secondarySubtitleSupported) send("subtitleSlot", 0);
  if (activeModal === "party" && modal !== "party") onPartyModalClosed();
  if (modal === "party" && activeModal !== "party") onPartyModalOpened();
  if (modal === "sources" && activeModal !== "sources") {
    sourceScrollToCurrentPending = true;
    sourceFilterScrollPending = true;
  }
  activeModal = modal;
  if (modal === "submitIntro") {
    const contentKey = state.submitIntroContentKey || "";
    if (submitIntroDraft.contentKey !== contentKey) {
      submitIntroDraft = {
        contentKey: contentKey,
        segmentType: state.submitIntroSegmentType || "intro",
        startTime: state.submitIntroStartTime || "00:00",
        endTime: state.submitIntroEndTime || "00:00",
        status: "",
      };
    }
  }
  if (modal === "subtitles") {
    resetSubtitleSelectionState();
    if (state.playerUiMode === "codeine_xo") {
      setSubtitleTab("subtitles");
    }
  }
  try {
    renderActiveModal(true, sourceScrollToCurrentPending && modal === "sources");
  } catch (err) {
    console.error("renderActiveModal error:", err);
  }
  modalElements.forEach(modalElement => {
    setModalVisibility(modalElement, modalElement === targetModal);
  });
  renderChrome();
};

const onEpisodesModalClosed = () => {
  currentEpisodeItems = [];
  currentEpisodeStreamItems = [];
  state.episodeStreamsVisible = false;
  episodeStreamFilterId = "";
  if (episodeListView && episodeStreamsView) {
    episodeListView.hidden = false;
    episodeStreamsView.hidden = true;
  }
  selectedEpisodeSeason = null;
  send("backToEpisodes", 0);
};

const normalizeTracks = tracks =>
  Array.isArray(tracks) ? tracks.filter(track => track && typeof track === "object") : [];

// A trimmed HLS master hands mpv one audio rendition; the app then sends every rendition of
// the group as hlsAudioTracks, which stand in for mpv's list (picking one re-trims the master).
const effectiveAudioTracks = nativeTracks => {
  const hlsAudioTracks = normalizeTracks(state.hlsAudioTracks);
  return hlsAudioTracks.length > 0 ? hlsAudioTracks : normalizeTracks(nativeTracks);
};

const trackIdValue = track => {
  const parsed = Number(track && track.id);
  return Number.isFinite(parsed) ? parsed : -1;
};

const buildCheckIcon = () => {
  const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
  svg.setAttribute("class", "track-check");
  const use = document.createElementNS("http://www.w3.org/2000/svg", "use");
  use.setAttribute("href", "#icon-check");
  svg.appendChild(use);
  return svg;
};

const appendEmptyTrackState = (container, label) => {
  const empty = document.createElement("div");
  empty.className = "track-empty";
  empty.textContent = label;
  container.appendChild(empty);
};

const speedOptions = [
  { value: 0.25, label: "0.25x" },
  { value: 0.5, label: "0.5x" },
  { value: 0.75, label: "0.75x" },
  { value: 1.0, label: "1x" },
  { value: 1.25, label: "1.25x" },
  { value: 1.5, label: "1.5x" },
  { value: 1.75, label: "1.75x" },
  { value: 2.0, label: "2x" },
];

const renderSpeedOptionList = () => {
  if (!speedOptionList) return;
  speedOptionList.textContent = "";
  if (speedPanelTitle) {
    speedPanelTitle.textContent = state.speedPanelTitle || "Playback Speed";
  }

  const currentSpeedStr = String(state.playbackSpeedLabel || "1x");
  const currentSpeedNum = parseFloat(currentSpeedStr.replace("x", "")) || 1.0;

  speedOptions.forEach(opt => {
    const isSelected = Math.abs(currentSpeedNum - opt.value) < 0.05;
    const row = document.createElement("button");
    row.type = "button";
    row.className = `track-row${isSelected ? " selected" : ""}`;
    row.addEventListener("click", event => {
      event.stopPropagation();
      send("setPlaybackSpeed", opt.value);
      window.setTimeout(closePlayerModal, 120);
    });
    const labelElement = document.createElement("span");
    labelElement.className = "track-label";
    labelElement.textContent = opt.label;
    row.appendChild(labelElement);
    row.appendChild(buildCheckIcon());
    speedOptionList.appendChild(row);
  });
  lastRenderedModal = "speed";
  lastRenderedModalSignature = getSpeedModalSignature();
};

const renderAspectOptionList = () => {
  if (!aspectOptionList) return;
  aspectOptionList.textContent = "";
  if (aspectPanelTitle) aspectPanelTitle.textContent = state.resizeModePanelTitle || "Aspect ratio";
  (state.resizeModeOptions || []).forEach(opt => {
    const isSelected = opt.value === state.resizeModeValue;
    const row = document.createElement("button");
    row.type = "button";
    row.className = `track-row${isSelected ? " selected" : ""}`;
    row.addEventListener("click", event => {
      event.stopPropagation();
      // Stays open so modes can be compared; the checkmark follows the new state.
      if (!isSelected) send("setResizeMode", opt.value);
    });
    const labelElement = document.createElement("span");
    labelElement.className = "track-label";
    labelElement.textContent = opt.label;
    row.appendChild(labelElement);
    row.appendChild(buildCheckIcon());
    aspectOptionList.appendChild(row);
  });
  lastRenderedModal = "aspect";
  lastRenderedModalSignature = getAspectModalSignature();
};

const hasHlsQualityOptions = () => Array.isArray(state.hlsQualityOptions) && state.hlsQualityOptions.length > 1;

// Quality cog badge: SD / HD / FHD / 2K / 4K for the playing HLS variant; none when the resolution is unknown.
let qualityBadgeText = null;
const getQualityBadgeText = () => {
  const options = Array.isArray(state.hlsQualityOptions) ? state.hlsQualityOptions : [];
  const selected = options.find(opt => Number(opt.variantIndex) === Number(state.hlsQualitySelectedIndex));
  const match = selected ? /^(\d{3,4})p/.exec(String(selected.label || "")) : null;
  const height = match ? Number(match[1]) : 0;
  if (height >= 2160) return "4K";
  if (height >= 1440) return "2K";
  if (height >= 1080) return "FHD";
  if (height >= 720) return "HD";
  if (height > 0) return "SD";
  return "";
};

const syncQualityTierIcons = () => {
  const text = getQualityBadgeText();
  if (text === qualityBadgeText) return;
  qualityBadgeText = text;
  [qualityButton, codeineQualityButton].forEach(button => {
    const badge = button?.querySelector(".quality-badge");
    if (!badge) return;
    badge.textContent = text;
    badge.hidden = !text;
  });
};

const renderQualityOptionList = () => {
  if (!qualityOptionList) return;
  qualityOptionList.textContent = "";
  if (qualityPanelTitle) {
    qualityPanelTitle.textContent = state.qualityPanelTitle || "Quality";
  }
  const options = Array.isArray(state.hlsQualityOptions) ? state.hlsQualityOptions : [];
  const switching = Boolean(state.hlsQualitySwitching);
  options.forEach(opt => {
    const isSelected = Number(opt.variantIndex) === Number(state.hlsQualitySelectedIndex);
    const row = document.createElement("button");
    row.type = "button";
    row.className = `track-row${isSelected ? " selected" : ""}`;
    if (switching) row.setAttribute("aria-disabled", "true");
    row.addEventListener("click", event => {
      event.stopPropagation();
      if (!isSelected && !state.hlsQualitySwitching) send("selectHlsQuality", Number(opt.variantIndex));
      window.setTimeout(closePlayerModal, 120);
    });
    const labelElement = document.createElement("span");
    labelElement.className = "track-label";
    labelElement.textContent = String(opt.label || "");
    row.appendChild(labelElement);
    row.appendChild(buildCheckIcon());
    qualityOptionList.appendChild(row);
  });
  lastRenderedModal = "quality";
  lastRenderedModalSignature = getQualityModalSignature();
};

const animeUpscalerProfiles = [
  { mode: "fast", modeIndex: 0, label: "Fast", description: "Low-end PCs & laptops" },
  { mode: "soft", modeIndex: 1, label: "Soft & Clear", description: "Smooth lines & balanced detail" },
  { mode: "sharp", modeIndex: 2, label: "Sharp & Detailed", description: "Maximum clarity & fine lines" },
];

const animeUpscalerToggleOptions = [
  { key: "off", label: "Off", value: 0 },
  { key: "auto", label: "Anime Only", value: 1 },
  { key: "always_on", label: "All Media", value: 2 },
];

const svpOptions = [
  { mode: "auto", modeValue: 1, label: "Anime Only", description: "60 FPS for Anime and Cartoons only" },
  { mode: "global", modeValue: 2, label: "All Media", description: "60 FPS for all contents" },
];

let lastEnabledSvpMode = "auto";
let isPipPointerOutside = false;

const getShaderModalSignature = () => [
  state.animeUpscalerOption || "",
  Boolean(state.animeUpscalerActive),
  Boolean(state.isAutoBypassed),
  Number(state.animeUpscalerModeIndex) || 0,
  state.svpMode || "",
  Boolean(state.svpActive),
  state.svpProfile || "",
  Boolean(state.svpAvailable),
  state.mediaContentType || "",
].join("##");

// Rebuilding a list destroys its focused button; refocus the button at the same position
// (or the nearest enabled one) so keyboard/controller navigation keeps its place.
const renderPreservingFocus = (container, render) => {
  const active = document.activeElement;
  const focusIndex = container && active && container.contains(active)
    ? Array.from(container.querySelectorAll("button")).indexOf(active)
    : -1;
  render();
  if (focusIndex < 0 || container.contains(document.activeElement)) return;
  const buttons = Array.from(container.querySelectorAll("button"));
  const usable = button => button && !button.disabled && !button.hidden;
  let target = null;
  for (let offset = 0; offset < buttons.length && !target; offset += 1) {
    if (usable(buttons[focusIndex - offset])) target = buttons[focusIndex - offset];
    else if (usable(buttons[focusIndex + offset])) target = buttons[focusIndex + offset];
  }
  if (target) target.focus({ preventScroll: false });
};

const renderShaderOptionList = () => renderPreservingFocus(shaderOptionList, renderShaderOptionListContent);

const renderShaderOptionListContent = () => {
  if (!shaderOptionList) return;
  shaderOptionList.textContent = "";
  if (shaderPanelTitle) {
    shaderPanelTitle.textContent = "Enhancements";
  }

  // ─── Section 1: Anime Upscaler ───
  const upscalerHeader = document.createElement("div");
  upscalerHeader.className = "enhancement-section-title";
  upscalerHeader.textContent = "Anime Upscaler";
  shaderOptionList.appendChild(upscalerHeader);

  const currentModeIndex = Number(state.animeUpscalerModeIndex) || 0;
  const currentUpscalerOption = (state.animeUpscalerOption || "off").toLowerCase();
  let currentToggleIndex = animeUpscalerToggleOptions.findIndex(opt => opt.key === currentUpscalerOption);
  if (currentToggleIndex < 0) {
    currentToggleIndex = 0;
  }
  const isOff = animeUpscalerToggleOptions[currentToggleIndex].key === "off";

  const applyUpscalerOptionByIndex = index => {
    const nextOption = animeUpscalerToggleOptions[index];
    setLocalState("animeUpscalerOption", nextOption.key);
    if (nextOption.key === "off") {
      setLocalState("animeUpscalerActive", false);
      setLocalState("isAutoBypassed", false);
    } else if (nextOption.key === "always_on") {
      setLocalState("animeUpscalerActive", true);
      setLocalState("isAutoBypassed", false);
    } else if (nextOption.key === "auto") {
      const isAnime = state.mediaContentType === "anime" || state.mediaContentType === "cartoon";
      setLocalState("animeUpscalerActive", isAnime);
      setLocalState("isAutoBypassed", !isAnime);
    }
    send("setAnimeUpscalerOption", nextOption.value);
    renderShaderOptionList();
    renderChrome();
  };

  const stepperCard = document.createElement("div");
  stepperCard.className = "enhancement-stepper-card";

  const stepper = document.createElement("div");
  stepper.className = "stepper";

  const minusBtn = document.createElement("button");
  minusBtn.className = "round-step";
  minusBtn.type = "button";
  minusBtn.textContent = "-";
  minusBtn.setAttribute("aria-label", "Previous mode");
  minusBtn.addEventListener("click", event => {
    event.stopPropagation();
    const nextIndex = (currentToggleIndex - 1 + animeUpscalerToggleOptions.length) % animeUpscalerToggleOptions.length;
    applyUpscalerOptionByIndex(nextIndex);
  });

  const valueSpan = document.createElement("span");
  valueSpan.className = "stepper-value wide";
  valueSpan.textContent = animeUpscalerToggleOptions[currentToggleIndex].label;

  const plusBtn = document.createElement("button");
  plusBtn.className = "round-step";
  plusBtn.type = "button";
  plusBtn.textContent = "+";
  plusBtn.setAttribute("aria-label", "Next mode");
  plusBtn.addEventListener("click", event => {
    event.stopPropagation();
    const nextIndex = (currentToggleIndex + 1) % animeUpscalerToggleOptions.length;
    applyUpscalerOptionByIndex(nextIndex);
  });

  stepper.appendChild(minusBtn);
  stepper.appendChild(valueSpan);
  stepper.appendChild(plusBtn);
  stepperCard.appendChild(stepper);
  shaderOptionList.appendChild(stepperCard);

  animeUpscalerProfiles.forEach(opt => {
    const isSelected = !isOff && currentModeIndex === opt.modeIndex;

    const row = document.createElement("button");
    row.type = "button";
    row.className = `track-row${isSelected ? " selected" : ""}${isOff ? " disabled" : ""}`;
    if (isOff) {
      row.disabled = true;
      row.setAttribute("disabled", "");
      row.setAttribute("aria-disabled", "true");
    } else {
      row.addEventListener("click", event => {
        event.stopPropagation();
        state.animeUpscalerModeIndex = opt.modeIndex;
        send("setAnimeUpscalerMode", opt.modeIndex);
        renderShaderOptionList();
        renderChrome();
      });
    }

    const copy = document.createElement("span");
    copy.className = "audio-track-copy";
    const name = document.createElement("span");
    name.className = "audio-track-name";
    name.textContent = opt.label;
    copy.appendChild(name);

    if (opt.description) {
      const desc = document.createElement("span");
      desc.className = "audio-track-language";
      desc.textContent = opt.description;
      copy.appendChild(desc);
    }

    row.appendChild(copy);
    row.appendChild(buildCheckIcon());
    shaderOptionList.appendChild(row);
  });

  // ─── Section 2: Motion Smoothing (SVP) ───
  const svpHeader = document.createElement("div");
  svpHeader.className = "enhancement-section-title";
  svpHeader.textContent = "Motion Smoothing (SVP)";
  shaderOptionList.appendChild(svpHeader);


  const svpAvailable = state.svpAvailable !== false;
  if (!svpAvailable) {
    const svpWarn = document.createElement("div");
    svpWarn.className = "enhancement-warning-note";
    svpWarn.textContent = state.svpRuntimeBundled
      ? "Motion smoothing runtime is unavailable. Check its status in Settings."
      : "Requires VapourSynth or SVP 4 to be installed.";
    shaderOptionList.appendChild(svpWarn);
  }

  const svpMode = String(state.svpMode || "auto").toLowerCase();
  const svpOff = svpMode === "off" || !svpAvailable;
  if (!svpOff) lastEnabledSvpMode = svpMode === "global" || svpMode === "cinema" ? "global" : "auto";

  const svpStepperCard = document.createElement("div");
  svpStepperCard.className = "enhancement-stepper-card";
  const svpStepper = document.createElement("div");
  svpStepper.className = "stepper";
  const toggleSvp = event => {
    event.stopPropagation();
    if (!svpAvailable) {
      showPlayerToast(state.svpRuntimeBundled
        ? "Motion smoothing is unavailable. Open Settings to retry preparation."
        : "Motion Smoothing requires VapourSynth or SVP 4 installation.");
      return;
    }
    const mode = svpOff ? lastEnabledSvpMode : "off";
    setLocalState("svpMode", mode);
    send("setSvpMode", mode === "off" ? 0 : mode === "global" ? 2 : 1);
    renderShaderOptionList();
    renderChrome();
  };
  const buildSvpStep = text => {
    const button = document.createElement("button");
    button.type = "button";
    button.className = "round-step";
    button.textContent = text;
    button.setAttribute("aria-label", "Toggle motion smoothing");
    button.addEventListener("click", toggleSvp);
    return button;
  };
  const svpValue = document.createElement("span");
  svpValue.className = "stepper-value wide";
  svpValue.textContent = svpOff ? "Off" : "On";
  svpStepper.append(buildSvpStep("-"), svpValue, buildSvpStep("+"));
  svpStepperCard.appendChild(svpStepper);
  shaderOptionList.appendChild(svpStepperCard);

  svpOptions.forEach(opt => {
    const isSelected = !svpOff && opt.mode === lastEnabledSvpMode;
    const row = document.createElement("button");
    row.type = "button";
    row.className = "track-row" + (isSelected ? " selected" : "") + (svpOff ? " disabled" : "");
    row.disabled = svpOff;
    row.setAttribute("aria-disabled", String(svpOff));
    row.addEventListener("click", event => {
      event.stopPropagation();
      if (svpOff) return;
      lastEnabledSvpMode = opt.mode;
      setLocalState("svpMode", opt.mode);
      send("setSvpMode", opt.modeValue);
      renderShaderOptionList();
      renderChrome();
    });

    const copy = document.createElement("span");
    copy.className = "audio-track-copy";
    const name = document.createElement("span");
    name.className = "audio-track-name";
    name.textContent = opt.label;
    copy.appendChild(name);

    if (opt.description) {
      const desc = document.createElement("span");
      desc.className = "audio-track-language";
      desc.textContent = opt.description;
      copy.appendChild(desc);
    }

    row.appendChild(copy);
    row.appendChild(buildCheckIcon());
    shaderOptionList.appendChild(row);
  });

  const detectedCard = document.createElement("div");
  detectedCard.className = "enhancement-detected-card";
  const contentLabels = { anime: "Anime", cartoon: "Cartoon", live_action: "Live Action" };
  const detectedLabel = document.createElement("span");
  detectedLabel.className = "enhancement-detected-label";
  detectedLabel.textContent = "Detected Content:";
  const detectedValue = document.createElement("span");
  detectedValue.className = "enhancement-detected-value";
  detectedValue.textContent = contentLabels[state.mediaContentType] || "Unknown";
  detectedCard.appendChild(detectedLabel);
  detectedCard.appendChild(detectedValue);
  shaderOptionList.appendChild(detectedCard);

  lastRenderedModal = "shaders";
  lastRenderedModalSignature = getShaderModalSignature();
};

let isEyeFilterSliderDragging = false;
let eyeFilterHsv = { hue: 0, saturation: 0, brightness: 0 };
let eyeFilterColorDebounceTimer = null;

// Back buttons share the app's top-left edge button geometry (size, icon, slot). The host sends it in
// unzoomed page pixels; dividing by the UI zoom keeps it identical to the app at any player UI scale.
const applyEdgeButtonGeometry = () => {
  const root = document.documentElement;
  const geometry = state.edgeButtonGeometry;
  const valid = geometry && geometry.size > 0 && geometry.iconSize > 0;
  root.classList.toggle("edge-button-geometry", Boolean(valid));
  if (!valid) return;
  const zoom = (state.playerUiScale || 100) / 100;
  root.style.setProperty("--edge-button-size", `${geometry.size / zoom}px`);
  root.style.setProperty("--edge-button-icon", `${geometry.iconSize / zoom}px`);
  root.style.setProperty("--edge-button-left", `${geometry.left / zoom}px`);
  root.style.setProperty("--edge-button-top", `${geometry.top / zoom}px`);
};

const applyPlayerUiScale = (scale, notifyHost) => {
  const clamped = Math.min(150, Math.max(50, Math.round(Number(scale) || 100)));
  state.playerUiScale = clamped;
  document.documentElement.style.zoom = String(clamped / 100);
  applyEdgeButtonGeometry();
  if (notifyHost) {
    markPendingHostValue("playerUiScale", clamped);
    send("playerUiScale", clamped);
  }
};

const syncEyeFilterOverlay = () => {
  const enabled = Boolean(state.eyeFilterEnabled);
  if (eyeFilterOverlay) {
    const rawColor = state.eyeFilterColor || "#000000";
    const isBw = rawColor === "BW" || rawColor === "#BW";
    const color = isBw ? "#000000" : rawColor;
    const opacity = state.eyeFilterOpacity != null ? Math.max(0.10, Math.min(0.80, Number(state.eyeFilterOpacity))) : 0.35;
    eyeFilterOverlay.classList.toggle("is-active", enabled);
    eyeFilterOverlay.style.backgroundColor = color;
    eyeFilterOverlay.style.opacity = String(opacity);
  }
  if (eyeFilterButton) eyeFilterButton.classList.toggle("active", enabled);
  if (codeineEyeFilterButton) codeineEyeFilterButton.classList.toggle("active", enabled);
};

const applyEyeFilterColor = color => {
  const norm = (color || "#000000").toUpperCase();
  setLocalState("eyeFilterColor", norm);
  if (norm === "BW" || norm === "#BW") {
    eyeFilterHsv = { hue: 0, saturation: 0, brightness: 0 };
    syncEyeFilterOverlay();
    renderEyeFilterModal();
    send("setEyeFilterBw", 1);
    return;
  }
  if (norm === "#000000") {
    eyeFilterHsv = { hue: 0, saturation: 0, brightness: 0 };
  } else if (norm === "#0F172A") {
    eyeFilterHsv = { hue: 222, saturation: 0.64, brightness: 0.16 };
  } else {
    const parsed = parseArgb(norm);
    const hsv = rgbToHsv(parsed.red, parsed.green, parsed.blue);
    eyeFilterHsv = { hue: hsv.hue, saturation: hsv.saturation, brightness: hsv.brightness };
  }
  syncEyeFilterOverlay();
  renderEyeFilterModal();
  const hex = norm.replace("#", "");
  const rgbInt = parseInt(hex, 16);
  if (!Number.isNaN(rgbInt)) {
    send("setEyeFilterColor", rgbInt);
  }
};

const renderEyeFilterModal = () => {
  if (!eyeFilterModal) return;
  const enabled = Boolean(state.eyeFilterEnabled);
  const color = (state.eyeFilterColor || "#000000").toUpperCase();
  const opacity = state.eyeFilterOpacity != null ? Math.max(0.10, Math.min(0.80, Number(state.eyeFilterOpacity))) : 0.35;
  const opacityPercent = Math.round(opacity * 100);

  if (eyeFilterToggleSwitch) {
    eyeFilterToggleSwitch.classList.toggle("is-checked", enabled);
    eyeFilterToggleSwitch.setAttribute("aria-checked", String(enabled));
  }

  if (eyeFilterOpacitySlider) {
    eyeFilterOpacitySlider.value = String(opacityPercent);
  }
  if (eyeFilterOpacityValue) {
    eyeFilterOpacityValue.textContent = `${opacityPercent}%`;
  }

  if (eyeFilterPresetBlack) {
    eyeFilterPresetBlack.classList.toggle("selected", color === "#000000");
  }
  if (eyeFilterPresetNavy) {
    eyeFilterPresetNavy.classList.toggle("selected", color === "#0F172A");
  }
  if (eyeFilterPresetBw) {
    eyeFilterPresetBw.classList.toggle("selected", color === "BW" || color === "#BW");
  }
  const grainActive = Boolean(state.grainFilterEnabled);
  if (eyeFilterPresetGrain) {
    eyeFilterPresetGrain.classList.toggle("selected", grainActive);
  }
  if (grainFilterToggleSwitch) {
    grainFilterToggleSwitch.classList.toggle("is-checked", grainActive);
    grainFilterToggleSwitch.setAttribute("aria-checked", String(grainActive));
  }

  if (eyeFilterHexInput && document.activeElement !== eyeFilterHexInput) {
    eyeFilterHexInput.value = color;
  }
  if (eyeFilterHueSlider && eyeFilterSatSlider && eyeFilterBriSlider) {
    const isFocused = document.activeElement === eyeFilterHueSlider ||
      document.activeElement === eyeFilterSatSlider ||
      document.activeElement === eyeFilterBriSlider;
    if (!isEyeFilterSliderDragging && !isFocused) {
      if (color === "#000000") {
        eyeFilterHsv = { hue: 0, saturation: 0, brightness: 0 };
      } else if (color === "#0F172A") {
        eyeFilterHsv = { hue: 222, saturation: 0.64, brightness: 0.16 };
      } else {
        const parsed = parseArgb(color);
        const hsv = rgbToHsv(parsed.red, parsed.green, parsed.blue);
        if (hsv.brightness > 0.05 && hsv.saturation > 0.05) {
          eyeFilterHsv.hue = hsv.hue;
          eyeFilterHsv.saturation = hsv.saturation;
        }
        eyeFilterHsv.brightness = hsv.brightness;
      }
      eyeFilterHueSlider.value = String(Math.round(eyeFilterHsv.hue));
      eyeFilterSatSlider.value = String(Math.round(eyeFilterHsv.saturation * 100));
      eyeFilterBriSlider.value = String(Math.round(eyeFilterHsv.brightness * 100));
      if (eyeFilterHueValue) eyeFilterHueValue.textContent = `${Math.round(eyeFilterHsv.hue)}°`;
      if (eyeFilterSatValue) eyeFilterSatValue.textContent = `${Math.round(eyeFilterHsv.saturation * 100)}%`;
      if (eyeFilterBriValue) eyeFilterBriValue.textContent = `${Math.round(eyeFilterHsv.brightness * 100)}%`;
      eyeFilterSatSlider.style.background = `linear-gradient(to right, #ffffff, hsl(${eyeFilterHsv.hue}, 100%, 50%))`;
      eyeFilterBriSlider.style.background = `linear-gradient(to right, #000000, hsl(${eyeFilterHsv.hue}, ${Math.round(eyeFilterHsv.saturation * 100)}%, 50%))`;
    }
  }

  lastRenderedModal = "eyeFilter";
  lastRenderedModalSignature = `${enabled}##${color}##${opacity}##${grainActive}`;
};

const updateEyeFilterFromSliders = (channel, commit = false) => {
  if (!eyeFilterHueSlider || !eyeFilterSatSlider || !eyeFilterBriSlider) return;
  if (channel === "hue") {
    eyeFilterHsv.hue = Number(eyeFilterHueSlider.value);
  } else if (channel === "saturation") {
    eyeFilterHsv.saturation = Number(eyeFilterSatSlider.value) / 100;
  } else if (channel === "brightness") {
    eyeFilterHsv.brightness = Number(eyeFilterBriSlider.value) / 100;
  }
  const h = eyeFilterHsv.hue;
  const s = eyeFilterHsv.saturation;
  const v = eyeFilterHsv.brightness;

  if (eyeFilterHueValue) eyeFilterHueValue.textContent = `${Math.round(h)}°`;
  if (eyeFilterSatValue) eyeFilterSatValue.textContent = `${Math.round(s * 100)}%`;
  if (eyeFilterBriValue) eyeFilterBriValue.textContent = `${Math.round(v * 100)}%`;
  eyeFilterSatSlider.style.background = `linear-gradient(to right, #ffffff, hsl(${h}, 100%, 50%))`;
  eyeFilterBriSlider.style.background = `linear-gradient(to right, #000000, hsl(${h}, ${Math.round(s * 100)}%, 50%))`;

  const rgb = hsvToRgb(h, s, v);
  const hex = toHex6(rgb.red, rgb.green, rgb.blue);
  if (eyeFilterHexInput && document.activeElement !== eyeFilterHexInput) {
    eyeFilterHexInput.value = hex;
  }
  setLocalState("eyeFilterColor", hex);
  syncEyeFilterOverlay();

  if (eyeFilterPresetBlack) {
    eyeFilterPresetBlack.classList.toggle("selected", hex === "#000000");
  }
  if (eyeFilterPresetNavy) {
    eyeFilterPresetNavy.classList.toggle("selected", hex === "#0F172A");
  }

  if (commit) {
    if (eyeFilterColorDebounceTimer) clearTimeout(eyeFilterColorDebounceTimer);
    send("setEyeFilterColor", rgb.rgbInt);
  } else {
    if (eyeFilterColorDebounceTimer) clearTimeout(eyeFilterColorDebounceTimer);
    eyeFilterColorDebounceTimer = setTimeout(() => {
      send("setEyeFilterColor", rgb.rgbInt);
    }, 60);
  }
};

const initEyeFilterListeners = () => {
  if (eyeFilterCloseButton) {
    eyeFilterCloseButton.addEventListener("click", event => {
      event.stopPropagation();
      closePlayerModal();
    });
  }
  if (eyeFilterToggleSwitch) {
    eyeFilterToggleSwitch.addEventListener("click", event => {
      event.stopPropagation();
      const next = !state.eyeFilterEnabled;
      setLocalState("eyeFilterEnabled", next);
      syncEyeFilterOverlay();
      renderEyeFilterModal();
      send("setEyeFilterEnabled", next ? 1 : 0);
      showPlayerToast(`Eye filter: ${next ? toastLabel("toastOnLabel", "On") : toastLabel("toastOffLabel", "Off")}`);
    });
  }
  if (eyeFilterOpacitySlider) {
    eyeFilterOpacitySlider.addEventListener("input", () => {
      const val = Math.max(0.10, Math.min(0.80, Number(eyeFilterOpacitySlider.value) / 100));
      setLocalState("eyeFilterOpacity", val);
      if (eyeFilterOpacityValue) eyeFilterOpacityValue.textContent = `${eyeFilterOpacitySlider.value}%`;
      syncEyeFilterOverlay();
      send("setEyeFilterOpacity", val);
    });
  }
  if (eyeFilterPresetBlack) {
    eyeFilterPresetBlack.addEventListener("click", event => {
      event.stopPropagation();
      applyEyeFilterColor("#000000");
    });
  }
  if (eyeFilterPresetNavy) {
    eyeFilterPresetNavy.addEventListener("click", event => {
      event.stopPropagation();
      applyEyeFilterColor("#0F172A");
    });
  }
  if (eyeFilterPresetBw) {
    eyeFilterPresetBw.addEventListener("click", event => {
      event.stopPropagation();
      applyEyeFilterColor("BW");
    });
  }
  const toggleGrainFilter = () => {
    const next = !state.grainFilterEnabled;
    setLocalState("grainFilterEnabled", next);
    renderEyeFilterModal();
    send("setGrainFilterEnabled", next ? 1 : 0);
    showPlayerToast(`Frosted matte filter: ${next ? toastLabel("toastOnLabel", "On") : toastLabel("toastOffLabel", "Off")}`);
  };
  if (eyeFilterPresetGrain) {
    eyeFilterPresetGrain.addEventListener("click", event => {
      event.stopPropagation();
      toggleGrainFilter();
    });
  }
  if (grainFilterToggleSwitch) {
    grainFilterToggleSwitch.addEventListener("click", event => {
      event.stopPropagation();
      toggleGrainFilter();
    });
  }
  if (eyeFilterCustomToggle && eyeFilterCustomPicker) {
    eyeFilterCustomToggle.addEventListener("click", event => {
      event.stopPropagation();
      eyeFilterCustomPicker.hidden = !eyeFilterCustomPicker.hidden;
    });
  }
  const handleDragStart = () => {
    isEyeFilterSliderDragging = true;
  };
  const handleDragEnd = channel => () => {
    isEyeFilterSliderDragging = false;
    updateEyeFilterFromSliders(channel, true);
  };
  [eyeFilterHueSlider, eyeFilterSatSlider, eyeFilterBriSlider].forEach(slider => {
    if (!slider) return;
    slider.addEventListener("pointerdown", handleDragStart);
    slider.addEventListener("touchstart", handleDragStart);
    slider.addEventListener("mousedown", handleDragStart);
  });
  if (eyeFilterHueSlider) {
    eyeFilterHueSlider.addEventListener("input", () => updateEyeFilterFromSliders("hue", false));
    eyeFilterHueSlider.addEventListener("change", handleDragEnd("hue"));
    eyeFilterHueSlider.addEventListener("pointerup", handleDragEnd("hue"));
  }
  if (eyeFilterSatSlider) {
    eyeFilterSatSlider.addEventListener("input", () => updateEyeFilterFromSliders("saturation", false));
    eyeFilterSatSlider.addEventListener("change", handleDragEnd("saturation"));
    eyeFilterSatSlider.addEventListener("pointerup", handleDragEnd("saturation"));
  }
  if (eyeFilterBriSlider) {
    eyeFilterBriSlider.addEventListener("input", () => updateEyeFilterFromSliders("brightness", false));
    eyeFilterBriSlider.addEventListener("change", handleDragEnd("brightness"));
    eyeFilterBriSlider.addEventListener("pointerup", handleDragEnd("brightness"));
  }
  if (eyeFilterHexInput) {
    eyeFilterHexInput.addEventListener("change", () => {
      const hex = eyeFilterHexInput.value.trim().replace("#", "");
      if (/^[0-9a-fA-F]{6}$/.test(hex)) {
        applyEyeFilterColor("#" + hex.toUpperCase());
      }
    });
  }
};

const renderAudioTrackList = () => {
  audioPanelTitle.textContent = state.audioTracksPanelTitle || "Audio Tracks";
  audioTrackList.textContent = "";
  const tracks = normalizeTracks(state.audioTracks);
  if (tracks.length === 0) {
    appendEmptyTrackState(audioTrackList, state.noAudioTracksLabel || "No audio tracks available");
    lastRenderedModal = "audio";
    lastRenderedModalSignature = getAudioModalSignature();
    return;
  }
  tracks.forEach(track => {
    const row = document.createElement("button");
    row.type = "button";
    row.className = `track-row audio-track-row${track.selected ? " selected" : ""}`;
    row.addEventListener("click", event => {
      event.stopPropagation();
      send("selectAudioTrack", trackIdValue(track));
      window.setTimeout(closePlayerModal, 120);
    });
    const copy = document.createElement("span");
    copy.className = "audio-track-copy";
    const name = document.createElement("span");
    name.className = "audio-track-name";
    name.textContent = track.label || displayLanguageName(track.language) || `Track ${Number(track.index || 0) + 1}`;
    copy.appendChild(name);
    const language = normalizedLanguageCode(track.language);
    if (language && language !== "und") {
      const detail = document.createElement("span");
      detail.className = "audio-track-language";
      detail.textContent = displayLanguageName(language);
      copy.appendChild(detail);
    }
    row.appendChild(copy);
    row.appendChild(buildCheckIcon());
    audioTrackList.appendChild(row);
  });

  if (audioNightModeToggle) {
    // Each click steps to the next level: Off, Light, Medium, Strong, then back to Off.
    const levelIndex = Math.max(0, NIGHT_MODE_LEVELS.indexOf(state.audioNightMode));
    const nightModeOn = levelIndex > 0;
    audioNightModeToggle.textContent = nightModeLevelLabel(levelIndex);
    audioNightModeToggle.classList.toggle("primary", nightModeOn);
    audioNightModeToggle.setAttribute("aria-pressed", nightModeOn ? "true" : "false");
    audioNightModeToggle.onclick = event => {
      event.stopPropagation();
      const next = (levelIndex + 1) % NIGHT_MODE_LEVELS.length;
      setLocalState("audioNightMode", NIGHT_MODE_LEVELS[next]);
      send("setAudioNightMode", next);
      renderAudioTrackList();
    };
  }

  lastRenderedModal = "audio";
  lastRenderedModalSignature = getAudioModalSignature();
};

const normalizedLanguageCode = value => String(value || "")
  .trim()
  .toLowerCase()
  .replace(/_/g, "-");

const displayLanguageName = (language, fallback = "") => {
  const normalized = normalizedLanguageCode(language);
  if (!normalized || normalized === "__unknown__" || normalized === "und") return fallback || "Unknown";
  try {
    const locale = document.documentElement.lang || navigator.language || "en";
    const displayNames = new Intl.DisplayNames([locale], { type: "language" });
    return displayNames.of(normalized) || fallback || normalized.toUpperCase();
  } catch (_) {
    return fallback || normalized.toUpperCase();
  }
};

const subtitleSelectionOptions = () => normalizeItems(state.subtitleOptionItems).map(item => ({
  id: String(item.id || ""),
  kind: item.kind === "addon" ? "addon" : "builtIn",
  languageKey: String(item.languageKey || "__unknown__"),
  sourceLabel: String(item.sourceLabel || ""),
  title: String(item.title || ""),
  metadata: String(item.metadata || ""),
  formatBadge: String(item.formatBadge || ""),
  selected: Boolean(item.isSelected),
  autoSynced: Boolean(item.isAutoSynced),
  index: Number(item.index) || 0,
}));

const subtitleLanguages = () => normalizeItems(state.subtitleLanguageItems).map(item => ({
  key: String(item.key || "__unknown__"),
  count: Math.max(0, Number(item.count) || 0),
  label: String(item.label || (item.key === "__imported__" ? (state.importedLabel || "Imported") : "")),
  selected: Boolean(item.isSelected),
}));

const selectedSubtitleOption = options => options.find(option => option.selected) ||
  options.find(option => option.id === String(state.selectedSubtitleOptionId || ""));

const resetSubtitleSelectionState = () => {
  const options = subtitleSelectionOptions();
  const languages = subtitleLanguages();
  const selected = selectedSubtitleOption(options);
  const selectedLanguageKey = String(state.selectedSubtitleLanguageKey || "__off__");
  activeSubtitleLanguageKey = languages.some(item => item.key === selectedLanguageKey)
    ? selectedLanguageKey
    : (selected ? selected.languageKey : "__off__");
  pendingSubtitleOptionId = String(state.selectedSubtitleOptionId || (selected ? selected.id : ""));
};

const appendSubtitleLanguageRow = item => {
  const row = document.createElement("button");
  row.type = "button";
  row.className = "track-row subtitle-language-row";
  row.dataset.subtitleKey = item.key;
  row.addEventListener("click", event => {
    event.stopPropagation();
    activeSubtitleLanguageKey = item.key;
    const options = subtitleSelectionOptions().filter(option => option.languageKey === item.key);
    pendingSubtitleOptionId = options.some(option => option.id === pendingSubtitleOptionId) ? pendingSubtitleOptionId : "";
    showHiddenSubtitles();
    if (item.key === "__off__") send("selectBuiltInSubtitleTrack", -1);
    renderSubtitleModal();
    if (event.detail === 0 && item.key !== "__off__") {
      window.requestAnimationFrame(() => {
        const firstOption = addonSubtitleList.querySelector('.track-row:not([disabled]):not([hidden])');
        if (firstOption) firstOption.focus();
      });
    }
  });
  const label = document.createElement("span");
  label.className = "track-label";
  label.textContent = item.label;
  row.appendChild(label);
  if (item.count > 0) {
    const count = document.createElement("span");
    count.className = "subtitle-count";
    count.textContent = String(item.count);
    row.appendChild(count);
  }
  subtitleTrackList.appendChild(row);
};

const appendSubtitleOptionRow = option => {
  const row = document.createElement("button");
  row.type = "button";
  row.className = "track-row subtitle-option-row";
  row.dataset.subtitleKey = option.id;
  row.addEventListener("click", event => {
    event.stopPropagation();
    pendingSubtitleOptionId = option.id;
    showHiddenSubtitles();
    if (option.kind === "builtIn") send("selectBuiltInSubtitleTrack", option.index);
    else send("selectAddonSubtitle", option.index);
    renderSubtitleModal();
  });
  const copy = document.createElement("span");
  copy.className = "subtitle-option-copy";
  const sourceRow = document.createElement("span");
  sourceRow.className = "subtitle-source-row";
  const source = document.createElement("span");
  source.className = "subtitle-source-chip";
  source.textContent = option.sourceLabel;
  sourceRow.appendChild(source);
  if (option.formatBadge) {
    const badge = document.createElement("span");
    badge.className = "subtitle-source-chip subtitle-format-chip";
    badge.textContent = option.formatBadge;
    sourceRow.appendChild(badge);
  }
  if (option.autoSynced) {
    const chip = document.createElement("span");
    chip.className = "autosynced-chip";
    chip.innerHTML = '<svg aria-hidden="true"><use href="#icon-sync"></use></svg>';
    const text = document.createElement("span");
    text.textContent = state.autoSyncedLabel || "Auto synced";
    chip.appendChild(text);
    sourceRow.appendChild(chip);
  }
  copy.appendChild(sourceRow);
  const title = document.createElement("span");
  title.className = "subtitle-option-title";
  title.textContent = option.title;
  copy.appendChild(title);
  if (option.metadata) {
    const metadata = document.createElement("span");
    metadata.className = "subtitle-option-metadata";
    metadata.textContent = option.metadata;
    copy.appendChild(metadata);
  }
  row.appendChild(copy);
  row.appendChild(buildCheckIcon());
  addonSubtitleList.appendChild(row);
};

const appendSubtitleOptionsEmptyState = label => appendEmptyTrackState(addonSubtitleList, label);

const updateSubtitleRailRows = (list, signature, renderRows, isSelected, keepScroll = true) => {
  if (list.dataset.rowsSignature !== signature) {
    const focusedKey = list.contains(document.activeElement) ? document.activeElement.dataset.subtitleKey : null;
    const scrollTop = keepScroll ? list.scrollTop : 0;
    list.textContent = "";
    renderRows();
    list.scrollTop = scrollTop;
    if (focusedKey) {
      Array.from(list.children).find(row => row.dataset.subtitleKey === focusedKey)?.focus({ preventScroll: true });
    }
    list.dataset.rowsSignature = signature;
  }
  for (const row of list.children) {
    if (row.dataset.subtitleKey === undefined) continue;
    const selected = isSelected(row.dataset.subtitleKey);
    row.classList.toggle("selected", selected);
    row.setAttribute("aria-pressed", String(selected));
  }
};

const renderSubtitleSelectionRails = () => {
  const options = subtitleSelectionOptions();
  const languages = subtitleLanguages();
  const selected = selectedSubtitleOption(options);
  if (!languages.some(language => language.key === activeSubtitleLanguageKey)) {
    const selectedLanguage = languages.find(language => language.selected);
    activeSubtitleLanguageKey = selectedLanguage ? selectedLanguage.key : (selected ? selected.languageKey : "__off__");
  }
  if (!pendingSubtitleOptionId && selected && selected.languageKey === activeSubtitleLanguageKey) {
    pendingSubtitleOptionId = selected.id;
  }
  updateSubtitleRailRows(
    subtitleTrackList,
    JSON.stringify(languages.map(({ key, label, count }) => [key, label, count])),
    () => languages.forEach(appendSubtitleLanguageRow),
    key => key === activeSubtitleLanguageKey,
  );
  const activeOptions = options.filter(option => option.languageKey === activeSubtitleLanguageKey);
  const emptyLabel = activeSubtitleLanguageKey === "__off__" ? (state.noneLabel || "None")
    : state.isLoadingAddonSubtitles ? (state.loadingSubtitleLinesLabel || "Loading subtitles...")
    : (state.fetchSubtitlesLabel || "Tap to fetch subtitles");
  const canFetch = activeSubtitleLanguageKey !== "__off__" && !state.isLoadingAddonSubtitles;
  updateSubtitleRailRows(
    addonSubtitleList,
    JSON.stringify([activeSubtitleLanguageKey, emptyLabel, canFetch, state.autoSyncedLabel,
      activeOptions.map(({ selected, ...option }) => option)]),
    () => {
      if (activeOptions.length) activeOptions.forEach(appendSubtitleOptionRow);
      else appendSubtitleOptionsEmptyState(emptyLabel, canFetch);
    },
    key => key === (pendingSubtitleOptionId || selected?.id),
    addonSubtitleList.dataset.languageKey === activeSubtitleLanguageKey,
  );
  addonSubtitleList.dataset.languageKey = activeSubtitleLanguageKey;
  const styleVisible = state.secondarySubtitleMenu ||
    (activeSubtitleLanguageKey !== "__off__" && activeOptions.some(option =>
      option.id === pendingSubtitleOptionId || (!pendingSubtitleOptionId && option.selected)));
  if (state.playerUiMode === "codeine_xo") {
    subtitleStyleRail.hidden = codeineSubtitleActiveTab !== "customization";
    if (codeineSubtitleActiveTab === "customization") {
      renderSubtitleStylePanel();
    }
  } else {
    subtitleStyleRail.hidden = !styleVisible;
    subtitleStyleRail.parentElement.classList.toggle("style-visible", styleVisible);
    if (styleVisible) renderSubtitleStylePanel();
  }
};

const formatDelay = delayMs => {
  const value = Number(delayMs) || 0;
  const sign = value >= 0 ? "+" : "-";
  const absolute = Math.abs(value);
  const seconds = Math.floor(absolute / 1000);
  const millis = absolute % 1000;
  return `${sign}${seconds}.${String(millis).padStart(3, "0")}s`;
};

const parseArgb = value => {
  const raw = String(value || "").replace("#", "");
  const hex = raw.length === 8 ? raw : `FF${raw.padStart(6, "0")}`;
  const alpha = parseInt(hex.slice(0, 2), 16);
  const red = parseInt(hex.slice(2, 4), 16);
  const green = parseInt(hex.slice(4, 6), 16);
  const blue = parseInt(hex.slice(6, 8), 16);
  return { alpha, red, green, blue, css: `rgba(${red}, ${green}, ${blue}, ${(alpha / 255).toFixed(3)})` };
};

const sameRgb = (left, right) => {
  const a = parseArgb(left);
  const b = parseArgb(right);
  return a.red === b.red && a.green === b.green && a.blue === b.blue;
};

const rgbToHsv = (r, g, b) => {
  const red = r / 255;
  const green = g / 255;
  const blue = b / 255;
  const max = Math.max(red, green, blue);
  const min = Math.min(red, green, blue);
  const delta = max - min;
  let hue = 0;
  if (delta > 0) {
    if (max === red) {
      hue = ((green - blue) / delta) % 6;
    } else if (max === green) {
      hue = (blue - red) / delta + 2;
    } else {
      hue = (red - green) / delta + 4;
    }
    hue *= 60;
    if (hue < 0) hue += 360;
  }
  const saturation = max === 0 ? 0 : delta / max;
  const brightness = max;
  return { hue: Math.round(hue), saturation, brightness };
};

const hsvToRgb = (h, s, v) => {
  const c = v * s;
  const x = c * (1 - Math.abs(((h / 60) % 2) - 1));
  const m = v - c;
  let r = 0, g = 0, b = 0;
  if (h >= 0 && h < 60) {
    r = c; g = x; b = 0;
  } else if (h >= 60 && h < 120) {
    r = x; g = c; b = 0;
  } else if (h >= 120 && h < 180) {
    r = 0; g = c; b = x;
  } else if (h >= 180 && h < 240) {
    r = 0; g = x; b = c;
  } else if (h >= 240 && h < 300) {
    r = x; g = 0; b = c;
  } else {
    r = c; g = 0; b = x;
  }
  const red = Math.round((r + m) * 255);
  const green = Math.round((g + m) * 255);
  const blue = Math.round((b + m) * 255);
  return { red, green, blue, rgbInt: ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF) };
};

const toHex6 = (r, g, b) => "#" + [r, g, b].map(x => x.toString(16).padStart(2, "0")).join("").toUpperCase();

const syncColorPickerUi = (prefix, color) => {
  const parsed = parseArgb(color);
  const hsv = rgbToHsv(parsed.red, parsed.green, parsed.blue);
  const hueSlider = document.getElementById(`${prefix}HueSlider`);
  const hueValue = document.getElementById(`${prefix}HueValue`);
  const satSlider = document.getElementById(`${prefix}SatSlider`);
  const satValue = document.getElementById(`${prefix}SatValue`);
  const briSlider = document.getElementById(`${prefix}BriSlider`);
  const briValue = document.getElementById(`${prefix}BriValue`);
  const hexInput = document.getElementById(`${prefix}HexInput`);
  if (!hueSlider) return;
  hueSlider.value = hsv.hue;
  hueValue.textContent = `${hsv.hue}°`;
  satSlider.value = Math.round(hsv.saturation * 100);
  satValue.textContent = `${Math.round(hsv.saturation * 100)}%`;
  satSlider.style.background = `linear-gradient(to right, #ffffff, hsl(${hsv.hue}, 100%, 50%))`;
  briSlider.value = Math.round(hsv.brightness * 100);
  briValue.textContent = `${Math.round(hsv.brightness * 100)}%`;
  briSlider.style.background = `linear-gradient(to right, #000000, hsl(${hsv.hue}, ${Math.round(hsv.saturation * 100)}%, 50%))`;
  if (hexInput && document.activeElement !== hexInput) {
    hexInput.value = toHex6(parsed.red, parsed.green, parsed.blue);
  }
};

const renderSwatches = (container, colors, selectedColor, eventType) => {
  container.textContent = "";
  const items = Array.isArray(colors) ? colors : [];
  items.forEach((color, index) => {
    const parsed = parseArgb(color);
    const swatch = document.createElement("button");
    swatch.type = "button";
    swatch.className = `swatch${parsed.alpha === 0 ? " transparent" : ""}${sameRgb(color, selectedColor) ? " selected" : ""}`;
    swatch.style.setProperty("--swatch", parsed.css);
    swatch.addEventListener("click", event => {
      event.stopPropagation();
      send(eventType, index);
    });
    container.appendChild(swatch);
  });
};

const renderAutoSyncCues = () => {
  autoSyncCueList.textContent = "";
  autoSyncReload.disabled = !state.hasSelectedAddonSubtitle;
  autoSyncCapture.disabled = !state.hasSelectedAddonSubtitle;
  if (!state.hasSelectedAddonSubtitle) {
    autoSyncStatus.textContent = state.selectAddonSubtitleFirstLabel || "Select an addon subtitle first";
    return;
  }
  if (state.subtitleAutoSyncIsLoading) {
    autoSyncStatus.textContent = state.loadingSubtitleLinesLabel || "Loading subtitle lines...";
  } else if (state.subtitleAutoSyncErrorMessage) {
    autoSyncStatus.textContent = state.subtitleAutoSyncErrorMessage;
  } else if (Number(state.subtitleAutoSyncCapturedPositionMs) >= 0 && normalizeItems(state.subtitleAutoSyncCues).length === 0) {
    autoSyncStatus.textContent = state.noSubtitleLinesFoundLabel || "No subtitle lines found";
  } else {
    autoSyncStatus.textContent = "";
  }
  normalizeItems(state.subtitleAutoSyncCues).forEach(cue => {
    const row = document.createElement("button");
    row.type = "button";
    row.className = "sync-cue";
    row.addEventListener("click", event => {
      event.stopPropagation();
      send("subtitleAutoSyncCue", Number(cue.index) || 0);
    });
    const time = document.createElement("span");
    time.className = "sync-time";
    time.textContent = cue.timeLabel || "";
    const text = document.createElement("span");
    text.className = "sync-text";
    text.textContent = cue.text || "";
    row.appendChild(time);
    row.appendChild(text);
    autoSyncCueList.appendChild(row);
  });
};

const isBuiltInFont = id => !String(id).startsWith("custom-");
const fontSampleFamily = id => ({ sans: "sans-serif", serif: "serif", mono: "monospace" })[id] || "inherit";

const renderFontPicker = () => {
  subtitleFontModalTitle.textContent = state.fontLabel || "Font";
  subtitleFontImport.textContent = state.fontImportLabel || "Import font";
  subtitleFontDone.textContent = state.doneLabel || "Done";
  subtitleFontHint.textContent = state.fontImportHint || "";
  subtitleFontError.textContent = state.fontImportError || "";
  subtitleFontError.hidden = !state.subtitleFontImportFailed;
  if (!fontPickerOpen) return;
  const selectedId = (state.subtitleStyle || {}).fontId || "Arial";
  const focusedIndex = Array.from(subtitleFontList.querySelectorAll("button")).indexOf(document.activeElement);
  subtitleFontList.textContent = "";
  (state.subtitleFonts || []).forEach((font, index) => {
    const wrapper = document.createElement("div");
    wrapper.className = "font-option";
    const row = document.createElement("button");
    row.type = "button";
    row.className = `track-row${font.id === selectedId ? " selected" : ""}`;
    row.addEventListener("click", event => {
      event.stopPropagation();
      send("subtitleFont", index);
    });
    const sample = document.createElement("span");
    sample.className = "font-option-sample";
    sample.style.fontFamily = fontSampleFamily(font.id);
    sample.textContent = "Aa";
    const label = document.createElement("span");
    label.className = "track-label";
    label.textContent = font.label;
    row.append(sample, label);
    if (font.id === selectedId) row.appendChild(buildCheckIcon());
    wrapper.appendChild(row);
    if (!isBuiltInFont(font.id)) {
      const remove = document.createElement("button");
      remove.type = "button";
      remove.className = "panel-button";
      remove.textContent = "×";
      remove.setAttribute("aria-label", (state.fontRemoveLabel || "Remove {name}").replace("{name}", font.label));
      remove.addEventListener("click", event => {
        event.stopPropagation();
        send("subtitleFontRemove", index);
      });
      wrapper.appendChild(remove);
    }
    subtitleFontList.appendChild(wrapper);
  });
  if (focusedIndex >= 0) {
    const buttons = subtitleFontList.querySelectorAll("button");
    buttons[Math.min(focusedIndex, buttons.length - 1)]?.focus();
  }
};

const setFontPickerOpen = open => {
  if (open && !fontPickerOpen) fontPickerTrigger = document.activeElement;
  fontPickerOpen = open;
  if (open) renderFontPicker();
  setModalVisibility(subtitleFontModal, open);
  if (open) requestAnimationFrame(() => subtitleFontList.querySelector("button")?.focus());
  else (fontPickerTrigger || fontValue).focus();
};


const isPlayerBackKey = event => event.key === "Escape" ||
  (event.key === "Backspace" && !isTextEntryTarget(event.target));

const handleFontPickerKey = event => {
  if (!fontPickerOpen) return false;
  if (isPlayerBackKey(event)) {
    event.preventDefault();
    setFontPickerOpen(false);
  } else if (["ArrowUp", "ArrowDown", "ArrowLeft", "ArrowRight", "Tab"].includes(event.key)) {
    event.preventDefault();
    const buttons = Array.from(subtitleFontModal.querySelectorAll("button:not([disabled])"));
    const current = buttons.indexOf(document.activeElement);
    const delta = ["ArrowUp", "ArrowLeft"].includes(event.key) || (event.key === "Tab" && event.shiftKey) ? -1 : 1;
    if (buttons.length) buttons[(Math.max(0, current) + delta + buttons.length) % buttons.length].focus();
  }
  event.stopPropagation();
  return true;
};

const subtitleEffectColor = style => style.outlineEffect === "background_box" ? style.backgroundColor : style.outlineColor;

const renderSubtitleStylePanel = () => {
  subtitleFontManager.textContent = state.fontImportLabel || "Import font";
  const style = state.subtitleStyle || {};
  const isBackgroundBox = style.outlineEffect === "background_box";
  const effectColor = subtitleEffectColor(style);
  const storedCustomStyling = state.customSubtitleStylingEnabled !== false;
  if (pendingCustomSubtitleStyling === storedCustomStyling) {
    pendingCustomSubtitleStyling = null;
    window.clearTimeout(pendingCustomSubtitleStylingTimer);
  }
  const customStylingEnabled = pendingCustomSubtitleStyling ?? storedCustomStyling;
  customSubtitleStyleLabel.textContent = state.customSubtitleStyleLabel || "Use custom styling";
  customSubtitleStyleToggle.textContent = customStylingEnabled ? (state.onLabel || "On") : (state.offLabel || "Off");
  customSubtitleStyleToggle.classList.toggle("primary", customStylingEnabled);
  customSubtitleStyleToggle.setAttribute("aria-pressed", String(customStylingEnabled));
  customSubtitleStyleControls.classList.toggle("disabled", !customStylingEnabled);
  customSubtitleStyleControls.setAttribute("aria-disabled", String(!customStylingEnabled));
  subtitleDelayLabel.textContent = state.subtitleDelayLabel || "Subtitle Delay";
  subtitleDelayValue.textContent = formatDelay(state.subtitleDelayMs);
  subtitleDelayReset.textContent = state.resetLabel || "Reset";
  autoSyncLabel.textContent = state.autoSyncLabel || "Auto Sync";
  autoSyncReload.textContent = state.reloadSmallLabel || "Reload";
  autoSyncCapture.textContent = state.captureLineLabel || "Capture";
  fontSizeLabel.textContent = state.fontSizeLabel || "Font Size";
  fontSizeValue.textContent = `${Number(style.fontSizeSp) || 10}sp`;
  if (fontLabel) fontLabel.textContent = state.fontLabel || "Font";
  if (fontValue) {
    const font = (state.subtitleFonts || []).find(item => item.id === style.fontId)?.label || style.fontName || "Arial";
    fontValue.textContent = font;
    fontValue.title = font;
    fontValue.style.fontFamily = `"${font}", sans-serif`;
  }
  if (outlineEffectLabel) outlineEffectLabel.textContent = state.outlineEffectLabel || "Outline Style";
  if (outlineEffectValue) {
    const rawEffect = String(style.outlineEffect || "outline_shadow").toLowerCase();
    const effect = SubtitleOutlineEffects.find(e => e.id === rawEffect || e.id === rawEffect.replace("_", "")) ||
                   SubtitleOutlineEffects.find(e => e.id.toLowerCase() === rawEffect) ||
                   SubtitleOutlineEffects[0];
    outlineEffectValue.textContent = effect.label;
    const isNone = effect.id === "none";
    for (const section of [outlineColorSection, outlineOpacitySection]) {
      section.hidden = false;
      section.setAttribute("aria-disabled", String(!customStylingEnabled || isNone));
      section.inert = !customStylingEnabled || isNone;
    }
    if (outlineThicknessLabel) outlineThicknessLabel.textContent = state.outlineThicknessLabel || "Outline Thickness";
    if (outlineThicknessSection) {
      outlineThicknessSection.hidden = false;
      outlineThicknessSection.setAttribute("aria-disabled", String(!customStylingEnabled || isBackgroundBox || isNone));
    }
    if (outlineThicknessMinus)   outlineThicknessMinus.disabled = !customStylingEnabled || isBackgroundBox || isNone;
    if (outlineThicknessPlus)    outlineThicknessPlus.disabled  = !customStylingEnabled || isBackgroundBox || isNone;
  }
  if (outlineThicknessValue) {
    const outlineWidth = Number(style.outlineWidth);
    outlineThicknessValue.textContent = String(Number.isFinite(outlineWidth) && outlineWidth > 0 ? outlineWidth : 1);
  }
  boldLabel.textContent = state.boldLabel || "Bold";
  boldToggle.textContent = style.bold ? (state.onLabel || "On") : (state.offLabel || "Off");
  boldToggle.classList.toggle("primary", Boolean(style.bold));
  bottomOffsetLabel.textContent = state.bottomOffsetLabel || "Bottom Offset";
  bottomOffsetValue.textContent = String(Number(style.bottomOffset) || 0);
  subtitleColorLabel.textContent = state.colorLabel || "Color";
  textOpacityLabel.textContent = state.textOpacityLabel || "Text Opacity";
  const textAlpha = Math.round((parseArgb(style.textColor).alpha / 255) * 100);
  textOpacityValue.textContent = `${textAlpha}%`;
  outlineColorLabel.textContent = isBackgroundBox ? "Box Color" : (state.outlineColorLabel || "Outline Color");
  outlineOpacityLabel.textContent = isBackgroundBox ? "Box Opacity" : (state.outlineOpacityLabel || "Outline Opacity");
  outlineOpacityValue.textContent = `${Math.round((parseArgb(effectColor).alpha / 255) * 100)}%`;
  subtitleStyleReset.textContent = state.resetDefaultsLabel || "Reset Defaults";
  renderSwatches(subtitleColorSwatches, state.subtitleColorSwatches, style.textColor, "subtitleTextColor");
  renderSwatches(outlineColorSwatches, state.subtitleOutlineColorSwatches, effectColor, "subtitleOutlineColor");
  syncColorPickerUi("subtitleText", style.textColor);
  syncColorPickerUi("subtitleOutline", effectColor);
  customSubtitleStyleControls.querySelectorAll("button, input, select").forEach(control => {
    if (control !== outlineThicknessMinus && control !== outlineThicknessPlus) {
      const effectDisabled = control.closest("#outlineColorSection, #outlineOpacitySection")
        ?.getAttribute("aria-disabled") === "true";
      control.disabled = !customStylingEnabled || effectDisabled;
    }
  });
  if (!customStylingEnabled && fontPickerOpen) setFontPickerOpen(false);
  if (fontPickerOpen) renderFontPicker();
  renderAutoSyncCues();
};

let codeineSubtitleActiveTab = "subtitles";

const setSubtitleTab = tab => {
  codeineSubtitleActiveTab = tab;
  if (subtitleModal) {
    subtitleModal.dataset.codeineTab = tab;
  }
  if (subtitleTabSubtitlesBtn) {
    subtitleTabSubtitlesBtn.classList.toggle("selected", tab === "subtitles");
  }
  if (subtitleTabCustomizationBtn) {
    subtitleTabCustomizationBtn.classList.toggle("selected", tab === "customization");
  }
  if (state.playerUiMode === "codeine_xo") {
    if (tab === "customization") {
      subtitleStyleRail.hidden = false;
      renderSubtitleStylePanel();
    } else {
      subtitleStyleRail.hidden = true;
    }
  }
};

const subtitleSlotTabs = document.getElementById("subtitleSlotTabs");
const subtitlePrimaryTab = document.getElementById("subtitlePrimaryTab");
const subtitleSecondaryTab = document.getElementById("subtitleSecondaryTab");
subtitlePrimaryTab.addEventListener("click", () => send("subtitleSlot", 0));
subtitleSecondaryTab.addEventListener("click", () => send("subtitleSlot", 1));

const subtitleSyncStatusIcons = {
  synced: "icon-check",
  not_needed: "icon-sync-status-arrow",
  in_progress: "icon-sync",
  no_fit: "icon-sync-status-priority",
  no_reference: "icon-sync-status-minus",
  failed: "icon-sync-status-close",
};

const renderSubtitleSyncStatus = () => {
  // CodeineXO docks the status at the foot of the Languages rail (so the track column keeps its full height);
  // the official UI keeps it on the modal layer.
  const codeine = root.classList.contains("ui-codeinexo");
  const syncStatusHost = codeine ? subtitleModal.querySelector(".subtitle-language-rail") : subtitleModal;
  if (syncStatusHost && subtitleSyncStatus.parentElement !== syncStatusHost) syncStatusHost.appendChild(subtitleSyncStatus);
  const syncState = state.subtitleSyncState || "";
  const titleText = state.subtitleSyncStatusTitle || "Auto sync status";
  const labelText = state.subtitleSyncStateLabel || "";
  subtitleSyncStatus.hidden = !syncState;
  subtitleModal.classList.toggle("has-sync-status", Boolean(syncState));
  subtitleSyncStatus.dataset.state = syncState;
  subtitleSyncStatus.textContent = "";
  // The CodeineXO card is one line per row and may ellipsize; the tooltip carries the full text.
  subtitleSyncStatus.title = codeine && syncState ? `${titleText}: ${labelText}` : "";
  if (!syncState) return;
  const icon = document.createElement("span");
  icon.className = "subtitle-sync-status-icon";
  icon.innerHTML = `<svg aria-hidden="true"><use href="#${subtitleSyncStatusIcons[syncState] || "icon-sync"}"></use></svg>`;
  const text = document.createElement("span");
  text.className = "subtitle-sync-status-text";
  const title = document.createElement("span");
  title.className = "subtitle-sync-status-title";
  title.textContent = titleText;
  const label = document.createElement("span");
  label.className = "subtitle-sync-status-label";
  label.textContent = labelText;
  text.append(title, label);
  subtitleSyncStatus.append(icon, text);
};

const renderSubtitleModal = () => {
  subtitleSlotTabs.hidden = !state.secondarySubtitleSupported;
  subtitlePrimaryTab.textContent = state.primarySubtitleLabel || "Primary";
  subtitleSecondaryTab.textContent = state.secondarySubtitleLabel || "Secondary";
  for (const [tab, selected] of [
    [subtitlePrimaryTab, !state.secondarySubtitleMenu],
    [subtitleSecondaryTab, Boolean(state.secondarySubtitleMenu)],
  ]) {
    tab.classList.toggle("selected", selected);
    tab.setAttribute("aria-selected", String(selected));
  }
  subtitlePanelTitle.textContent = state.subtitlesPanelTitle || "Subtitles";
  subtitleLanguageRailTitle.textContent = state.subtitleLanguagesLabel || "Languages";
  subtitleOptionsRailTitle.textContent = state.subtitlesPanelTitle || "Subtitles";
  subtitleStyleRailTitle.textContent = state.subtitleStyleTabLabel || "Style";
  if (subtitleTabSubtitlesBtn) {
    subtitleTabSubtitlesBtn.textContent = state.subtitlesPanelTitle || "Subtitles";
  }
  if (subtitleTabCustomizationBtn) {
    subtitleTabCustomizationBtn.textContent = state.subtitleCustomizationTabLabel || "Customization";
  }
  renderSubtitleSelectionRails();
  renderSubtitleSyncStatus();
  lastRenderedModal = "subtitles";
  lastRenderedModalSignature = getSubtitlesModalSignature();
};

const filterRows = document.querySelectorAll(".filter-row");
let filterRowPointerId = null;
let filterRowStartX = null;
let filterRowStartY = null;
let filterRowDragging = false;

const resetFilterRowDragHelpers = () => {
  filterRowPointerId = null;
  filterRowStartX = null;
  filterRowStartY = null;
  filterRowDragging = false;
};

const releaseFilterRowPointerCaptures = () => {
  filterRows.forEach(filterRow => {
    if (filterRow?.hasPointerCapture(filterRowPointerId)) {
      filterRow.releasePointerCapture(filterRowPointerId);
      resetFilterRowDragHelpers();
    }
  });
};

filterRows.forEach(filterRow => {
  const setXYValues = (event) => {
    filterRowStartX = event.screenX;
    filterRowStartY = event.screenY;
  };
  const prepareDrag = (event) => {
    resetFilterRowDragHelpers();
    setXYValues(event);
  }
  const shouldDragStart = (event) => {
    const dx = Math.abs(event.screenX - filterRowStartX);
    const dy = Math.abs(event.screenY - filterRowStartY);
    if (dx > 8 || dy > 8) {
      filterRow.setPointerCapture(event.pointerId);
      filterRowPointerId = event.pointerId;
      filterRowDragging = true;
    }
  };
  const clearDrag = (event) => {
    filterRow.releasePointerCapture(event.pointerId);
    resetFilterRowDragHelpers();
  };
  const drag = (event) => {
    if (filterRowStartX && !filterRowDragging) shouldDragStart(event);
    if (filterRow.hasPointerCapture(event.pointerId)) filterRow.scrollLeft -= event.movementX;
  };

  filterRow.addEventListener("pointerdown", (event) => {
    if (event.button == 0) prepareDrag(event);
  });
  filterRow.addEventListener("pointermove", drag);
  filterRow.addEventListener("pointerup", clearDrag);
  filterRow.addEventListener("pointercancel", clearDrag);
});

const normalizeItems = items =>
  Array.isArray(items) ? items.filter(item => item && typeof item === "object") : [];

const enableHorizontalDragScroll = container => {
  if (!container || container.dataset.dragScrollEnabled) return;
  container.dataset.dragScrollEnabled = "true";

  let isDown = false;
  let startX = 0;
  let scrollLeft = 0;
  let hasDragged = false;
  let activePointerId = null;

  container.addEventListener("pointerdown", event => {
    if (event.button !== 0) return;
    isDown = true;
    hasDragged = false;
    startX = event.pageX;
    scrollLeft = container.scrollLeft;
    activePointerId = event.pointerId;
  });

  const onPointerMove = event => {
    if (!isDown) return;
    if (activePointerId !== null && event.pointerId !== activePointerId) return;
    const walk = event.pageX - startX;
    if (!hasDragged && Math.abs(walk) > 6) {
      hasDragged = true;
      container.classList.add("is-dragging");
      try {
        container.setPointerCapture(event.pointerId);
      } catch (_) {}
    }
    if (hasDragged) {
      container.scrollLeft = scrollLeft - walk;
      event.preventDefault();
    }
  };

  const onPointerUp = event => {
    if (!isDown) return;
    isDown = false;
    container.classList.remove("is-dragging");
    if (activePointerId !== null) {
      try {
        if (container.hasPointerCapture(activePointerId)) {
          container.releasePointerCapture(activePointerId);
        }
      } catch (_) {}
      activePointerId = null;
    }
    if (hasDragged) {
      window.setTimeout(() => {
        hasDragged = false;
      }, 50);
    }
  };

  container.addEventListener("pointermove", onPointerMove);
  container.addEventListener("pointerup", onPointerUp);
  container.addEventListener("pointercancel", onPointerUp);

  container.addEventListener(
    "click",
    event => {
      if (hasDragged) {
        event.stopPropagation();
        event.preventDefault();
        hasDragged = false;
      }
    },
    true
  );

  container.addEventListener(
    "wheel",
    event => {
      if (event.deltaX === 0 && event.deltaY !== 0) {
        container.scrollLeft += event.deltaY;
        event.preventDefault();
      }
    },
    { passive: false }
  );
};

// Patches a chip in place so its loading spinner keeps turning across state updates.
const updateFilterChip = (chip, selected, onSelect, isLoading, hasError) => {
  chip.className = `filter-chip${selected ? " selected" : ""}${hasError ? " has-error" : ""}`;
  chip.nuvioOnSelect = onSelect;
  const loading = chip.querySelector(".filter-chip-loading");
  if (isLoading && !loading) {
    const spinner = document.createElement("span");
    spinner.className = "filter-chip-loading";
    chip.insertBefore(spinner, chip.firstChild);
  } else if (!isLoading && loading) {
    loading.remove();
  }
};

const scrollChildIntoContainer = (container, child, axis = "x", behavior = "instant", blockAlign = "start") => {
  if (!container || !child) return;
  if (axis === "x") {
    const left = Math.max(0, child.offsetLeft - container.offsetLeft);
    if (behavior === "smooth" && typeof container.scrollTo === "function") {
      container.scrollTo({ left, behavior: "smooth" });
    } else {
      container.scrollLeft = left;
    }
    return;
  }
  const offset = blockAlign === "center"
    ? child.offsetTop - container.offsetTop - (container.clientHeight / 2)
    : child.offsetTop - container.offsetTop;
  container.scrollTop = Math.max(0, offset);
};

const appendFilterChip = (container, label, selected, onSelect, isLoading = false, hasError = false) => {
  const chip = document.createElement("button");
  chip.type = "button";
  const text = document.createElement("span");
  text.textContent = label;
  chip.appendChild(text);
  updateFilterChip(chip, selected, onSelect, isLoading, hasError);
  chip.addEventListener("click", event => {
    event.stopPropagation();
    if (!chip.classList.contains("selected")) {
      scrollChildIntoContainer(container, chip, "x", "smooth");
      chip.nuvioOnSelect?.();
    }
  });
  container.appendChild(chip);
  return chip;
};

const renderFilterRow = (container, filters, selectedId, onSelect) => {
  enableHorizontalDragScroll(container);
  const list = normalizeItems(filters);
  container.hidden = list.length === 0;
  const labels = list.map(filter => filter.label || state.allFilterLabel || "All");
  const keys = list.map((filter, index) => `${filter.id ?? ""}\u0001${labels[index]}`);
  const chips = Array.from(container.children);
  const reusable = chips.length === list.length &&
    chips.every((chip, index) => chip.dataset.filterKey === keys[index]);
  if (!reusable) container.textContent = "";
  list.forEach((filter, index) => {
    const selected = String(filter.id ?? "") === String(selectedId ?? "");
    const select = () => onSelect(String(filter.id ?? ""));
    if (reusable) {
      updateFilterChip(chips[index], selected, select, Boolean(filter.isLoading), Boolean(filter.hasError));
    } else {
      appendFilterChip(
        container,
        labels[index],
        selected,
        select,
        Boolean(filter.isLoading),
        Boolean(filter.hasError),
      ).dataset.filterKey = keys[index];
    }
  });
};

const SourceRowEstimatedHeight = 116;
const SourceRowGap = 8;
const SourceRowOverscanPx = 720;

// Sources arrive addon by addon. Rows and their measured heights are keyed by what they show,
// not by position, so a row that only moves keeps its element and height instead of flashing.
const sourceRowKeys = items => {
  const playingLabel = state.playingLabel || "";
  const seen = new Map();
  return items.map(item => {
    const { index, ...content } = item;
    const contentKey = `${playingLabel}\u0001${JSON.stringify(content)}`;
    const count = seen.get(contentKey) || 0;
    seen.set(contentKey, count + 1);
    return `${contentKey}\u0001${count}`;
  });
};

const setSourceVirtualItems = items => {
  if (sourceRowHeights.size > 4000) sourceRowHeights.clear();
  sourceVirtualItems = items;
  sourceVirtualRowKeys = sourceRowKeys(items);
  sourceVirtualHeights = sourceVirtualRowKeys.map(key => sourceRowHeights.get(key) || SourceRowEstimatedHeight);
};

const rebuildSourceVirtualLayout = () => {
  let offset = 0;
  sourceVirtualOffsets = sourceVirtualItems.map((_, index) => {
    const current = offset;
    offset += sourceVirtualHeights[index] || SourceRowEstimatedHeight;
    if (index < sourceVirtualItems.length - 1) offset += SourceRowGap;
    return current;
  });
  sourceVirtualTotalHeight = offset;
  if (sourceVirtualSpacer) {
    sourceVirtualSpacer.style.height = `${sourceVirtualTotalHeight}px`;
  }
};

const sourceIndexForOffset = offset => {
  let low = 0;
  let high = sourceVirtualOffsets.length - 1;
  let result = 0;
  while (low <= high) {
    const mid = Math.floor((low + high) / 2);
    const rowBottom = sourceVirtualOffsets[mid] + (sourceVirtualHeights[mid] || SourceRowEstimatedHeight);
    if (rowBottom < offset) {
      low = mid + 1;
    } else {
      result = mid;
      high = mid - 1;
    }
  }
  return result;
};

const buildSourceRow = (item, onSelect) => {
  const row = document.createElement("button");
  row.type = "button";
  row.className = `track-row stream-row source-row${item.isCurrent ? " selected" : ""}${item.isEnabled === false ? " disabled" : ""}`;
  row.disabled = item.isEnabled === false;
  row.addEventListener("click", event => {
    event.stopPropagation();
    onSelect(item);
  });

  const copy = document.createElement("span");
  copy.className = "track-copy";

  const top = document.createElement("span");
  top.className = "track-row-top";
  const name = document.createElement("span");
  name.className = "stream-name";
  name.textContent = item.label || "Stream";
  top.appendChild(name);
  if (item.isCurrent) {
    const chip = document.createElement("span");
    chip.className = "status-chip";
    chip.textContent = state.playingLabel || "Playing";
    top.appendChild(chip);
  }

  let subtitle = null;
  if (item.subtitle) {
    subtitle = document.createElement("span");
    subtitle.className = "stream-subtitle";
    subtitle.textContent = item.subtitle;
  }

  const isTopPlacement = (item.badgePlacement || "").toUpperCase() === "TOP";
  const badges = Array.isArray(item.badges) ? item.badges.filter(b => b && b.imageURL) : [];
  const hasSize = Boolean(item.formattedSize);
  let badgeRow = null;
  if (badges.length > 0 || hasSize) {
    badgeRow = document.createElement("span");
    badgeRow.className = `stream-badge-row${isTopPlacement ? " badge-placement-top" : ""}`;

    badges.forEach(badge => {
      const container = document.createElement("span");
      container.className = "stream-badge-chip-container";
      
      const tagStyle = (badge.tagStyle || "").trim().toLowerCase();
      const isFilled = tagStyle === "filled";
      
      if (badge.tagColor && isFilled) {
        const bg = formatCssColor(badge.tagColor);
        if (bg) container.style.backgroundColor = bg;
      }
      
      if (badge.borderColor) {
        const borderCol = formatCssColor(badge.borderColor);
        if (borderCol) container.style.border = `1px solid ${borderCol}`;
      }

      const img = document.createElement("img");
      img.className = "stream-badge-chip-img";
      img.alt = badge.name || "";
      img.loading = "lazy";
      setImageSource(img, badge.imageURL);
      container.appendChild(img);
      badgeRow.appendChild(container);
    });

    if (hasSize) {
      const sizeBadge = document.createElement("span");
      sizeBadge.className = "stream-size-badge";
      sizeBadge.textContent = item.formattedSize;
      badgeRow.appendChild(sizeBadge);
    }
  }

  if (isTopPlacement) {
    if (badgeRow) copy.appendChild(badgeRow);
    copy.appendChild(top);
    if (subtitle) copy.appendChild(subtitle);
  } else {
    copy.appendChild(top);
    if (subtitle) copy.appendChild(subtitle);
    if (badgeRow) copy.appendChild(badgeRow);
  }

  row.appendChild(copy);

  if (item.showAddonLogo && (item.addonLogo || item.addonName)) {
    const addonCol = document.createElement("span");
    addonCol.className = "stream-addon-col";

    if (item.addonLogo) {
      const logoImg = document.createElement("img");
      logoImg.className = "stream-addon-logo";
      logoImg.alt = item.addonName || "";
      setImageSource(logoImg, item.addonLogo);
      addonCol.appendChild(logoImg);
    }

    if (item.addonName) {
      const addonLabel = document.createElement("span");
      addonLabel.className = "stream-addon-label";
      addonLabel.textContent = item.addonName;
      addonCol.appendChild(addonLabel);
    }

    row.appendChild(addonCol);
  }

  return row;
};

const renderSourceVirtualRows = () => {
  sourceVirtualRenderRaf = 0;
  if (!sourceVirtualSpacer) return;
  const count = sourceVirtualItems.length;
  if (count === 0) return;

  const viewportTop = Math.max(0, sourceList.scrollTop - SourceRowOverscanPx);
  const viewportBottom = sourceList.scrollTop + sourceList.clientHeight + SourceRowOverscanPx;
  const start = sourceIndexForOffset(viewportTop);
  let end = start;
  while (end < count && sourceVirtualOffsets[end] <= viewportBottom) {
    end += 1;
  }
  end = Math.min(count, Math.max(end + 1, start + 1));

  const spacer = sourceVirtualSpacer;
  const fragment = document.createDocumentFragment();
  const rendered = [];
  const nextRows = new Map();
  for (let index = start; index < end; index += 1) {
    const item = sourceVirtualItems[index];
    const key = sourceVirtualRowKeys[index];
    let wrapper = sourceRenderedRows.get(key);
    if (wrapper && wrapper.parentNode === spacer) {
      sourceRenderedRows.delete(key);
    } else {
      wrapper = document.createElement("div");
      wrapper.className = "source-virtual-row";
      const owner = wrapper;
      wrapper.appendChild(buildSourceRow(item, () => {
        send("selectSource", Number(owner.nuvioSourceItem?.index) || 0);
        window.setTimeout(closePlayerModal, 120);
      }));
      fragment.appendChild(wrapper);
    }
    // The index can shift as results arrive, so a kept row reads its current item when clicked.
    wrapper.nuvioSourceItem = item;
    wrapper.style.transform = `translateY(${sourceVirtualOffsets[index]}px)`;
    nextRows.set(key, wrapper);
    rendered.push({ index, key, wrapper });
  }
  sourceRenderedRows.forEach(wrapper => wrapper.remove());
  sourceRenderedRows = nextRows;
  spacer.appendChild(fragment);

  window.requestAnimationFrame(() => {
    if (sourceVirtualSpacer !== spacer) return;
    let changed = false;
    rendered.forEach(({ index, key, wrapper }) => {
      if (sourceVirtualRowKeys[index] !== key) return;
      const measured = Math.ceil(wrapper.getBoundingClientRect().height);
      if (measured > 0) sourceRowHeights.set(key, measured);
      if (measured > 0 && Math.abs((sourceVirtualHeights[index] || SourceRowEstimatedHeight) - measured) > 1) {
        sourceVirtualHeights[index] = measured;
        changed = true;
      }
    });
    if (changed) {
      rebuildSourceVirtualLayout();
      requestSourceVirtualRender();
    }
  });
};

const requestSourceVirtualRender = () => {
  if (sourceVirtualRenderRaf) return;
  sourceVirtualRenderRaf = window.requestAnimationFrame(renderSourceVirtualRows);
};

const renderMetaRow = (container, released, rating, isFiller, isMixed) => {
  if (!container) return;
  container.replaceChildren();
  if (!released && !rating && !isFiller && !isMixed) {
    container.hidden = true;
    return;
  }
  container.hidden = false;
  if (released) {
    const relSpan = document.createElement("span");
    relSpan.className = "episode-release";
    relSpan.textContent = released;
    container.appendChild(relSpan);
  }
  if (released && (rating || isFiller || isMixed)) {
    const dot = document.createElement("span");
    dot.className = "episode-meta-dot";
    dot.textContent = "•";
    container.appendChild(dot);
  }
  if (rating) {
    const badge = document.createElement("span");
    badge.className = "episode-rating-badge";
    const imdb = document.createElement("span");
    imdb.className = "episode-rating-source";
    imdb.textContent = "IMDb";
    const val = document.createElement("span");
    val.className = "episode-rating-val";
    val.textContent = rating;
    badge.appendChild(imdb);
    badge.appendChild(val);
    container.appendChild(badge);
  }
  if (isFiller) {
    const fillerBadge = document.createElement("span");
    fillerBadge.className = "episode-filler-badge";
    const fillerDot = document.createElement("span");
    fillerDot.className = "episode-filler-dot";
    const fillerText = document.createElement("span");
    fillerText.className = "episode-filler-text";
    fillerText.textContent = "FILLER";
    fillerBadge.appendChild(fillerDot);
    fillerBadge.appendChild(fillerText);
    container.appendChild(fillerBadge);
  } else if (isMixed) {
    const mixedBadge = document.createElement("span");
    mixedBadge.className = "episode-mixed-badge";
    const mixedDot = document.createElement("span");
    mixedDot.className = "episode-mixed-dot";
    const mixedText = document.createElement("span");
    mixedText.className = "episode-mixed-text";
    mixedText.textContent = "MIXED";
    mixedBadge.appendChild(mixedDot);
    mixedBadge.appendChild(mixedText);
    container.appendChild(mixedBadge);
  }
};

const renderSourceModal = (modalOpened = false) => {
  sourcePanelTitle.textContent = state.sourcesPanelTitle || "Sources";
  sourceReloadButton.textContent = state.reloadLabel || "Reload";
  sourceCloseButton.textContent = state.panelCloseLabel || "Close";
  sourceContextLabel.textContent = state.episodeText || state.title || "";
  sourceContextLabel.hidden = !sourceContextLabel.textContent;
  renderMetaRow(
    sourceMetaRow,
    state.sourceReleaseDate,
    state.sourceRating,
    state.sourceIsFiller,
    state.sourceIsMixed
  );

  const filters = normalizeItems(state.sourceFilters);
  if (sourceFilterId && !filters.some(filter => String(filter.id || "") === sourceFilterId)) {
    sourceFilterId = "";
  }
  renderFilterRow(sourceFilterList, filters, sourceFilterId, id => {
    sourceFilterId = id;
    sourceScrollToCurrentPending = false;
    sourceList.scrollTop = 0;
    renderSourceModal(true);
  });

  // Only on open: doing it on every update snaps back a chip row the user scrolled.
  if (sourceFilterScrollPending) {
    sourceFilterScrollPending = false;
    window.requestAnimationFrame(() => {
      scrollChildIntoContainer(sourceFilterList, sourceFilterList.querySelector(".filter-chip.selected"), "x");
    });
  }

  const previousScrollTop = sourceList.scrollTop;
  let items = normalizeItems(state.sourceItems);
  if (sourceFilterId) {
    items = items.filter(item => String(item.filterId || "") === sourceFilterId);
  }
  window.cancelAnimationFrame(sourceVirtualRenderRaf);
  sourceVirtualRenderRaf = 0;
  if (items.length === 0) {
    sourceList.textContent = "";
    sourceList.classList.remove("virtualized");
    sourceVirtualItems = [];
    sourceVirtualRowKeys = [];
    sourceVirtualSpacer = null;
    sourceRenderedRows = new Map();
    appendEmptyTrackState(
      sourceList,
      state.sourceIsLoading ? "Loading streams..." : (state.noStreamsLabel || "No streams found"),
    );
    lastRenderedModal = "sources";
    lastRenderedModalSignature = getSourcesModalSignature();
    return;
  }
  setSourceVirtualItems(items);
  if (!sourceVirtualSpacer || sourceVirtualSpacer.parentNode !== sourceList) {
    sourceList.textContent = "";
    sourceList.classList.add("virtualized");
    sourceVirtualSpacer = document.createElement("div");
    sourceVirtualSpacer.className = "source-virtual-spacer";
    sourceList.appendChild(sourceVirtualSpacer);
    sourceRenderedRows = new Map();
  }
  rebuildSourceVirtualLayout();
  if (sourceList.scrollTop !== previousScrollTop) sourceList.scrollTop = previousScrollTop;
  renderSourceVirtualRows();
  if (sourceScrollToCurrentPending) {
    const spacer = sourceVirtualSpacer;
    window.requestAnimationFrame(() => {
      if (!sourceScrollToCurrentPending || activeModal !== "sources" || sourceVirtualSpacer !== spacer) return;
      const index = sourceVirtualItems.findIndex(item => item.isCurrent);
      if (index < 0) return;
      sourceScrollToCurrentPending = false;
      sourceList.scrollTop = sourceVirtualOffsets[index];
      requestSourceVirtualRender();
    });
  }
  lastRenderedModal = "sources";
  lastRenderedModalSignature = getSourcesModalSignature();
};

const appendEpisodeRow = (container, item) => {
  const row = document.createElement("button");
  row.type = "button";
  row.className = `track-row episode-row${item.isCurrent ? " selected" : ""}`;
  if (item.isCurrent) row.setAttribute("aria-current", "true");
  row.addEventListener("click", event => {
    event.stopPropagation();
    send("selectEpisode", Number(item.index) || 0);
  });

  const thumb = document.createElement("span");
  const blurThumb = state.blurUnwatchedEpisodes && !item.isWatched && !item.isCurrent;
  thumb.className = `episode-thumb${blurThumb ? " blurred" : ""}${blurThumb && state.unblurEpisodesOnHover ? " reveal-on-hover" : ""}`;
  if (item.thumbnail) {
    const image = document.createElement("img");
    image.alt = "";
    image.loading = "lazy";
    setImageSource(image, item.thumbnail);
    thumb.appendChild(image);
  }
  if (item.code) {
    const code = document.createElement("span");
    code.className = "episode-code";
    code.textContent = item.code;
    thumb.appendChild(code);
  }
  if (item.isWatched) {
    const watched = document.createElement("span");
    watched.className = "episode-watched";
    watched.appendChild(buildCheckIcon());
    thumb.appendChild(watched);
  }
  row.appendChild(thumb);

  const copy = document.createElement("span");
  copy.className = "episode-copy";
  const name = document.createElement("span");
  name.className = "episode-name";
  name.textContent = item.title || item.code || "Episode";
  copy.appendChild(name);
  if (item.released || item.rating || item.isFiller || item.isMixed) {
    const metaRow = document.createElement("span");
    metaRow.className = "episode-meta-row";
    if (item.released) {
      const released = document.createElement("span");
      released.className = "episode-release";
      released.textContent = item.released;
      metaRow.appendChild(released);
    }
    if (item.released && (item.rating || item.isFiller || item.isMixed)) {
      const dot = document.createElement("span");
      dot.className = "episode-meta-dot";
      dot.textContent = "•";
      metaRow.appendChild(dot);
    }
    if (item.rating) {
      const ratingBadge = document.createElement("span");
      ratingBadge.className = "episode-rating-badge";
      const imdbLabel = document.createElement("span");
      imdbLabel.className = "episode-rating-source";
      imdbLabel.textContent = "IMDb";
      const ratingVal = document.createElement("span");
      ratingVal.className = "episode-rating-val";
      ratingVal.textContent = item.rating;
      ratingBadge.appendChild(imdbLabel);
      ratingBadge.appendChild(ratingVal);
      metaRow.appendChild(ratingBadge);
    }
    if (item.isFiller) {
      const fillerBadge = document.createElement("span");
      fillerBadge.className = "episode-filler-badge";
      const fillerDot = document.createElement("span");
      fillerDot.className = "episode-filler-dot";
      const fillerText = document.createElement("span");
      fillerText.className = "episode-filler-text";
      fillerText.textContent = "FILLER";
      fillerBadge.appendChild(fillerDot);
      fillerBadge.appendChild(fillerText);
      metaRow.appendChild(fillerBadge);
    } else if (item.isMixed) {
      const mixedBadge = document.createElement("span");
      mixedBadge.className = "episode-mixed-badge";
      const mixedDot = document.createElement("span");
      mixedDot.className = "episode-mixed-dot";
      const mixedText = document.createElement("span");
      mixedText.className = "episode-mixed-text";
      mixedText.textContent = "MIXED";
      mixedBadge.appendChild(mixedDot);
      mixedBadge.appendChild(mixedText);
      metaRow.appendChild(mixedBadge);
    }
    copy.appendChild(metaRow);
  }
  if (item.overview) {
    const overview = document.createElement("span");
    overview.className = "episode-overview";
    overview.textContent = item.overview;
    copy.appendChild(overview);
  }
  row.appendChild(copy);
  container.appendChild(row);
};

const ensureEpisodeSeason = () => {
  const seasons = normalizeItems(state.episodeSeasons);
  if (seasons.length === 0) {
    selectedEpisodeSeason = null;
    return null;
  }
  if (
    selectedEpisodeSeason == null ||
    !seasons.some(season => Number(season.season) === Number(selectedEpisodeSeason))
  ) {
    const preferred = seasons.find(season => Boolean(season.isSelected)) || seasons[0];
    selectedEpisodeSeason = Number(preferred.season) || 0;
  }
  return selectedEpisodeSeason;
};

const compareArrays = (prevArray, currArray) => {
  if (prevArray === null || currArray === null) return false;
  if (!Array.isArray(prevArray) || !Array.isArray(currArray)) return false;
  if (prevArray.length !== currArray.length) return false;
  return (JSON.stringify(currArray) === JSON.stringify(prevArray));
};

const renderEpisodeList = (modalOpened = false) => {
  episodesPanelTitle.textContent = state.episodesPanelTitle || "Episodes";
  episodesCloseButton.textContent = state.panelCloseLabel || "Close";

  const selectedSeason = ensureEpisodeSeason();
  const seasons = normalizeItems(state.episodeSeasons);
  renderFilterRow(
    seasonFilterList,
    seasons.map(season => ({ id: String(season.season), label: season.label })),
    selectedSeason == null ? "" : String(selectedSeason),
    id => {
      selectedEpisodeSeason = Number(id);
      currentEpisodeItems = [];
      renderEpisodeList(true);
    },
  );

  if (!modalOpened) {
    window.requestAnimationFrame(() => {
      scrollChildIntoContainer(seasonFilterList, seasonFilterList.querySelector(".filter-chip.selected"), "x");
    });
  }

  let items = normalizeItems(state.episodeItems);
  if (selectedSeason != null) {
    items = items.filter(item => Number(item.season) === Number(selectedSeason));
  }
  if (items.length === 0) {
    episodeList.textContent = "";
    appendEmptyTrackState(episodeList, state.noEpisodesLabel || "No episodes available");
    return;
  }

  if (!compareArrays(currentEpisodeItems, items)) {
    episodeList.textContent = "";
    items.forEach(item => appendEpisodeRow(episodeList, item));
    currentEpisodeItems = items;

    window.requestAnimationFrame(() => {
      const selectedEpisode = episodeList.querySelector(".track-row.episode-row.selected");
      if (selectedEpisode) {
        scrollChildIntoContainer(episodeList, selectedEpisode, "y");
      } else {
        episodeList.scrollTop = 0;
      }
    });
  }
};

const renderEpisodeStreams = (modalOpened = false) => {
  streamsPanelTitle.textContent = state.streamsPanelTitle || "Streams";
  episodeBackButton.textContent = state.backLabel || "Back";
  episodeReloadButton.textContent = state.reloadLabel || "Reload";
  episodeStreamsCloseButton.textContent = state.panelCloseLabel || "Close";
  episodeStreamContextLabel.textContent = state.selectedEpisodeLabel || "";
  episodeStreamContextLabel.hidden = !episodeStreamContextLabel.textContent;
  renderMetaRow(
    episodeStreamMetaRow,
    state.selectedEpisodeReleaseDate,
    state.selectedEpisodeRating,
    state.selectedEpisodeIsFiller,
    state.selectedEpisodeIsMixed
  );

  const filters = normalizeItems(state.episodeStreamFilters);
  if (episodeStreamFilterId && !filters.some(filter => String(filter.id || "") === episodeStreamFilterId)) {
    episodeStreamFilterId = "";
  }
  renderFilterRow(episodeStreamFilterList, filters, episodeStreamFilterId, id => {
    episodeStreamFilterId = id;
    episodeStreamList.scrollTop = 0;
    currentEpisodeStreamItems = [];
    renderEpisodeStreams(true);
  });

  if (!modalOpened && currentEpisodeStreamItems?.length === 0) {
    window.requestAnimationFrame(() => {
      scrollChildIntoContainer(episodeStreamFilterList, episodeStreamFilterList.querySelector(".filter-chip.selected"), "x");
    });
  }

  let items = normalizeItems(state.episodeStreamItems);
  if (episodeStreamFilterId) {
    items = items.filter(item => String(item.filterId || "") === episodeStreamFilterId);
  }
  if (items.length === 0) {
    episodeStreamList.textContent = "";
    episodeStreamRows = new Map();
    currentEpisodeStreamItems = [];
    appendEmptyTrackState(
      episodeStreamList,
      state.episodeStreamsIsLoading ? "Loading streams..." : (state.noStreamsLabel || "No streams found"),
    );
    return;
  }
  if (!compareArrays(currentEpisodeStreamItems, items)) {
    // Streams arrive addon by addon: keep the rows already shown and only build new ones,
    // so their logos and badges do not reload and flash on every update.
    const keys = sourceRowKeys(items);
    const nextRows = new Map();
    const rows = items.map((item, index) => {
      let row = episodeStreamRows.get(keys[index]);
      if (!row || row.parentNode !== episodeStreamList) {
        row = buildSourceRow(item, () => {
          send("selectEpisodeStream", Number(row.nuvioSourceItem?.index) || 0);
          window.setTimeout(closePlayerModal, 120);
        });
      }
      // The index can shift as results arrive, so a kept row reads its current item when clicked.
      row.nuvioSourceItem = item;
      nextRows.set(keys[index], row);
      return row;
    });
    const kept = new Set(rows);
    Array.from(episodeStreamList.children).forEach(child => {
      if (!kept.has(child)) child.remove();
    });
    rows.forEach((row, index) => {
      const current = episodeStreamList.children[index];
      if (current !== row) episodeStreamList.insertBefore(row, current || null);
    });
    episodeStreamRows = nextRows;
    currentEpisodeStreamItems = items;
  }
};

const renderEpisodesModal = (modalOpened = false) => {
  const showStreams = Boolean(state.episodeStreamsVisible);
  episodeListView.hidden = showStreams;
  episodeStreamsView.hidden = !showStreams;
  if (showStreams) {
    renderEpisodeStreams();
  } else {
    renderEpisodeList(modalOpened);
  }
  lastRenderedModal = "episodes";
  lastRenderedModalSignature = getEpisodesModalSignature();
};

const setInputValue = (input, value) => {
  if (document.activeElement !== input && input.value !== value) {
    input.value = value;
  }
};

const renderSubmitIntroModal = () => {
  submitIntroPanelTitle.textContent = state.submitIntroPanelTitle || "Submit Timestamps";
  submitIntroCloseButton.textContent = state.panelCloseLabel || "Close";
  segmentTypeLabel.textContent = state.submitIntroSegmentTypeLabel || "SEGMENT TYPE";
  segmentIntroButton.textContent = state.submitIntroSegmentIntroLabel || "Intro";
  segmentRecapButton.textContent = state.submitIntroSegmentRecapLabel || "Recap";
  segmentOutroButton.textContent = state.submitIntroSegmentOutroLabel || "Outro";
  startTimeLabel.textContent = state.submitIntroStartTimeLabel || "START TIME (MM:SS)";
  endTimeLabel.textContent = state.submitIntroEndTimeLabel || "END TIME (MM:SS)";
  captureStartButton.textContent = state.submitIntroCaptureLabel || "Capture";
  captureEndButton.textContent = state.submitIntroCaptureLabel || "Capture";
  submitIntroCancelButton.textContent = state.cancelLabel || "Cancel";
  submitIntroSubmitButton.textContent = state.isSubmitIntroSubmitting
    ? `${state.submitIntroSubmitLabel || "Submit"}...`
    : (state.submitIntroSubmitLabel || "Submit");
  submitIntroSubmitButton.disabled = Boolean(state.isSubmitIntroSubmitting);

  [segmentIntroButton, segmentRecapButton, segmentOutroButton].forEach(button => {
    button.classList.toggle("selected", button.dataset.segment === submitIntroDraft.segmentType);
  });
  setInputValue(submitIntroStartInput, submitIntroDraft.startTime);
  setInputValue(submitIntroEndInput, submitIntroDraft.endTime);
  submitIntroStatus.textContent = submitIntroDraft.status || state.submitIntroStatusMessage || "";

  lastRenderedModal = "submitIntro";
  lastRenderedModalSignature = getSubmitIntroModalSignature();
};

const renderP2pConsentModal = () => {
  p2pConsentTitle.textContent = state.p2pConsentTitle || "P2P Streaming";
  p2pConsentBody.textContent = state.p2pConsentBody || "";
  p2pConsentCloseButton.textContent = state.p2pConsentCancelLabel || "Cancel";
  p2pConsentCancelButton.textContent = state.p2pConsentCancelLabel || "Cancel";
  p2pConsentEnableButton.textContent = state.p2pConsentEnableLabel || "Enable P2P";

  lastRenderedModal = "p2pConsent";
  lastRenderedModalSignature = getP2pConsentModalSignature();
};

const formatChapterClock = ms => {
  const total = Math.max(0, Math.floor(ms / 1000));
  const hours = Math.floor(total / 3600);
  const minutes = Math.floor((total % 3600) / 60);
  const seconds = total % 60;
  const pad = value => String(value).padStart(2, "0");
  return hours > 0 ? `${hours}:${pad(minutes)}:${pad(seconds)}` : `${pad(minutes)}:${pad(seconds)}`;
};

const currentChapterIndex = (chapters, atPositionMs = state.positionMs) => {
  const positionMs = Math.max(0, Number(atPositionMs) || 0);
  let index = -1;
  chapters.forEach((chapter, i) => {
    if (chapter.startMs <= positionMs) index = i;
  });
  return index;
};

let chapterListSignature = "";

const renderChaptersModal = (modalOpened = false) => {
  const chapters = Array.isArray(state.chapters) ? state.chapters : [];
  const durationMs = Math.max(0, Number(state.durationMs) || 0);
  const positionMs = Math.max(0, Number(state.positionMs) || 0);
  chaptersPanelTitle.textContent = state.chaptersPanelTitle || "Chapters";
  chaptersCloseButton.textContent = state.panelCloseLabel || "Close";
  const signature = JSON.stringify(chapters);
  if (signature !== chapterListSignature) {
    chapterListSignature = signature;
    chapterList.textContent = "";
    chapters.forEach((chapter, index) => {
      const row = document.createElement("button");
      row.type = "button";
      row.className = "chapter-row";
      row.addEventListener("click", event => {
        event.stopPropagation();
        send("selectChapter", index);
        window.setTimeout(closePlayerModal, 120);
      });
      const main = document.createElement("span");
      main.className = "chapter-row-main";
      const lead = document.createElement("span");
      lead.className = "chapter-row-lead";
      lead.textContent = String(index + 1);
      const name = document.createElement("span");
      name.className = "chapter-row-name";
      name.textContent = chapter.title;
      const time = document.createElement("span");
      time.className = "chapter-row-time";
      time.textContent = formatChapterClock(chapter.startMs);
      main.append(lead, name, time);
      const extra = document.createElement("span");
      extra.className = "chapter-row-extra";
      extra.hidden = true;
      const bar = document.createElement("span");
      bar.className = "chapter-row-bar";
      bar.appendChild(document.createElement("span"));
      const remaining = document.createElement("span");
      remaining.className = "chapter-row-remaining";
      extra.append(bar, remaining);
      row.append(main, extra);
      chapterList.appendChild(row);
    });
  }
  const current = currentChapterIndex(chapters);
  Array.from(chapterList.children).forEach((row, index) => {
    const isCurrent = index === current;
    row.classList.toggle("current", isCurrent);
    const lead = row.querySelector(".chapter-row-lead");
    const hasIcon = lead.firstElementChild !== null;
    if (isCurrent && !hasIcon) {
      lead.innerHTML = '<svg aria-hidden="true"><use href="#icon-play"></use></svg>';
    } else if (!isCurrent && hasIcon) {
      lead.textContent = String(index + 1);
    }
    const extra = row.querySelector(".chapter-row-extra");
    extra.hidden = !isCurrent;
    if (!isCurrent) return;
    const startMs = chapters[index].startMs;
    const endMs = chapters[index + 1] ? chapters[index + 1].startMs : durationMs;
    if (endMs > startMs) {
      const fraction = Math.min(1, Math.max(0, (positionMs - startMs) / (endMs - startMs)));
      row.querySelector(".chapter-row-bar > span").style.width = `${fraction * 100}%`;
      row.querySelector(".chapter-row-remaining").textContent = (state.chapterRemainingTemplate || "{time} left")
        .replace("{time}", formatChapterClock(Math.max(0, endMs - positionMs)));
    }
  });
  if (modalOpened && current >= 0) {
    const row = chapterList.children[current];
    if (row) scrollChildIntoContainer(chapterList, row, "y", "instant", "center");
  }
};

let chapterMarksSignature = "";
let chapterSegmentRanges = [];
let chapterSegmentHoverIndex = -1;

const updateChapterSegmentHover = positionMs => {
  const durationMs = Number(state.durationMs) || 0;
  if (codeineSeekContainer) {
    // Hover fill only while pointing, not during keyboard seeks.
    const hovering = positionMs !== null && durationMs > 0 && !seekDragActive && seekPointerPositionMs !== null;
    const hoverPercent = hovering ? Math.max(0, Math.min(100, positionMs / durationMs * 100)) : 0;
    codeineSeekContainer.style.setProperty("--hover", `${hoverPercent}%`);
  }
  let index = -1;
  if (positionMs !== null && durationMs > 0) {
    const fraction = Math.max(0, Math.min(1, positionMs / durationMs));
    index = chapterSegmentRanges.findIndex(([start, end], i) =>
      fraction >= start && (fraction < end || i === chapterSegmentRanges.length - 1));
  }
  if (index === chapterSegmentHoverIndex) return;
  chapterSegmentHoverIndex = index;
  chapterMarks.querySelectorAll(".chapter-segment").forEach((segment, i) => {
    segment.classList.toggle("hovered", i === index);
  });
};

const renderChapterMarks = () => {
  const chapters = Array.isArray(state.chapters) ? state.chapters : [];
  const durationMs = Math.max(0, Number(state.durationMs) || 0);
  const signature = `${durationMs}|${JSON.stringify(chapters.map(chapter => chapter.startMs))}`;
  if (signature !== chapterMarksSignature) {
    chapterMarksSignature = signature;
    chapterMarks.textContent = "";
    chapterSegmentRanges = [];
    chapterSegmentHoverIndex = -1;
    if (durationMs > 0) {
      const boundaries = [0];
      chapters.forEach(chapter => {
        const fraction = chapter.startMs / durationMs;
        if (fraction <= 0 || fraction >= 1) return;
        const mark = document.createElement("span");
        mark.className = "chapter-mark";
        mark.style.left = `${fraction * 100}%`;
        chapterMarks.appendChild(mark);
        if (fraction > boundaries[boundaries.length - 1]) boundaries.push(fraction);
      });
      boundaries.push(1);
      // CodeineXO draws one track segment per chapter, separated by small gaps.
      for (let i = 0; i < boundaries.length - 1; i++) {
        const start = boundaries[i] * 100;
        const length = (boundaries[i + 1] - boundaries[i]) * 100;
        const isLast = i === boundaries.length - 2;
        const segment = document.createElement("span");
        segment.className = "chapter-segment";
        segment.style.left = `${start}%`;
        segment.style.width = isLast ? `${length}%` : `calc(${length}% - var(--chapter-gap, 3px))`;
        segment.style.setProperty("--seg-start", `${start}%`);
        segment.style.setProperty("--seg-len", String(length));
        segment.innerHTML = '<span class="chapter-segment-buffer"></span><span class="chapter-segment-hover"></span><span class="chapter-segment-progress"></span>';
        chapterMarks.appendChild(segment);
        chapterSegmentRanges.push([boundaries[i], boundaries[i + 1]]);
      }
    }
  }
  const showChapterMarks = chapters.length > 1 && durationMs > 0;
  setVisible(chapterMarks, showChapterMarks);
  if (codeineSeekContainer) codeineSeekContainer.classList.toggle("has-chapter-segments", showChapterMarks);
  const index = currentChapterIndex(chapters);
  const showTitle = !state.isInPip && index >= 0 && state.chapterTitleEnabled !== false;
  const currentTitle = showTitle ? chapters[index].title : "";
  const uiMode = state.playerUiMode || "codeine_xo";
  setText(chapterTitle, uiMode === "official" ? currentTitle : "");
  setText(codeineChapterTitle, uiMode === "codeine_xo" ? currentTitle : "");
};

const renderChapterControls = () => {
  const hasChapters = Array.isArray(state.chapters) && state.chapters.length > 0;
  const showChapters = hasChapters && !state.isInPip;
  setVisible(chaptersButton, showChapters);
  setVisible(codeineChaptersButton, showChapters);
  codeineChaptersButton.querySelector("span").textContent = state.chaptersLabel || "Chapters";
  setAttr(codeineChaptersButton, "aria-label", state.chaptersLabel || "Chapters");
  setTextContent(chaptersLabel, state.chaptersLabel || "Chapters");
  setActionButtonLabel("chapters", state.chaptersLabel || "Chapters");
  renderChapterMarks();
  if (!showChapters && activeModal === "chapters") closePlayerModal(false);
  refreshSeekHover();
};

const trackListSignature = tracks =>
  normalizeTracks(tracks)
    .map(track => [
      track.id == null ? "" : String(track.id),
      track.index == null ? "" : String(track.index),
      track.label == null ? "" : String(track.label),
      track.language == null ? "" : String(track.language),
      Boolean(track.selected) ? "1" : "0",
    ].join(":"))
    .join("|");

let lastRenderedModal = "";
let lastRenderedModalSignature = "";

const getAudioModalSignature = () => [
  state.audioTracksPanelTitle || "",
  state.noAudioTracksLabel || "",
  state.audioNightMode || "off",
  (state.audioNightModeLabels || []).join("|"),
  trackListSignature(state.audioTracks),
].join("##");

const getQualityModalSignature = () => JSON.stringify([
  state.qualityPanelTitle || "",
  state.hlsQualityOptions || [],
  state.hlsQualitySelectedIndex,
  Boolean(state.hlsQualitySwitching),
]);

const getSpeedModalSignature = () => [
  state.speedPanelTitle || "",
  state.playbackSpeedLabel || "",
].join("##");

const getAspectModalSignature = () => JSON.stringify([
  state.resizeModePanelTitle || "",
  state.resizeModeValue,
  state.resizeModeOptions || [],
]);

const getSubtitlesModalSignature = () => {
  const style = state.subtitleStyle || {};
  return [
    state.subtitleSyncState || "",
    state.subtitleSyncStateLabel || "",
    Boolean(state.secondarySubtitleSupported),
    Boolean(state.secondarySubtitleMenu),
    state.primarySubtitleLabel || "",
    state.secondarySubtitleLabel || "",
    state.subtitlesPanelTitle || "",
    state.subtitleLanguagesLabel || "",
    state.subtitleBuiltInTabLabel || "",
    state.subtitleAddonsTabLabel || "",
    state.subtitleStyleTabLabel || "",
    state.customSubtitleStyleLabel || "",
    state.customSubtitleStylingEnabled !== false,
    state.noneLabel || "",
    state.fetchSubtitlesLabel || "",
    state.subtitleDelayLabel || "",
    state.resetLabel || "",
    state.autoSyncLabel || "",
    state.reloadSmallLabel || "",
    state.captureLineLabel || "",
    state.selectAddonSubtitleFirstLabel || "",
    state.loadingSubtitleLinesLabel || "",
    state.fontSizeLabel || "",
    state.fontLabel || "",
    state.outlineEffectLabel || "",
    state.outlineLabel || "",
    state.outlineThicknessLabel || "",
    state.boldLabel || "",
    state.bottomOffsetLabel || "",
    state.colorLabel || "",
    state.textOpacityLabel || "",
    state.outlineColorLabel || "",
    state.outlineOpacityLabel || "",
    state.noSubtitleLinesFoundLabel || "",
    state.resetDefaultsLabel || "",
    state.onLabel || "",
    state.offLabel || "",
    Boolean(state.isLoadingAddonSubtitles),
    activeSubtitleLanguageKey || "",
    pendingSubtitleOptionId || "",
    state.selectedSubtitleLanguageKey || "",
    state.selectedSubtitleOptionId || "",
    state.selectedAddonSubtitleId || "",
    Boolean(state.useCustomSubtitles),
    Number(state.subtitleDelayMs) || 0,
    Boolean(state.hasSelectedAddonSubtitle),
    Number(state.subtitleAutoSyncCapturedPositionMs) || 0,
    Boolean(state.subtitleAutoSyncIsLoading),
    state.subtitleAutoSyncErrorMessage || "",
    style.textColor || "",
    style.outlineColor || "",
    Boolean(style.outlineEnabled),
    Boolean(style.bold),
    style.fontSizeSp || 10,
    style.bottomOffset ?? 20,
    style.fontName || "",
    style.fontId || "",
    Boolean(state.subtitleFontImportFailed),
    JSON.stringify(state.subtitleFonts || []),
    style.outlineEffect || "",
    style.outlineWidth || 1,
    style.backgroundColor || "",
    (state.subtitleLanguageItems || []).map(l => `${l.key || ""}:${l.count || 0}:${l.label || ""}:${l.isSelected ? 1 : 0}`).join(";"),
    JSON.stringify(state.subtitleOptionItems || []),
    (state.subtitleAutoSyncCues || []).map(c => `${c.index}:${c.timeLabel || ""}:${c.text || ""}`).join(";"),
    (state.subtitleColorSwatches || []).join(","),
    (state.subtitleOutlineColorSwatches || []).join(","),
    state.secondarySubtitleMenu ? "" : trackListSignature(state.subtitleTracks),
  ].join("##");
};

const getSourcesModalSignature = () => [
  state.sourcesPanelTitle || "",
  state.reloadLabel || "",
  state.panelCloseLabel || "",
  state.episodeText || "",
  state.title || "",
  state.sourceReleaseDate || "",
  state.sourceRating || "",
  state.sourceIsFiller ? 1 : 0,
  state.sourceIsMixed ? 1 : 0,
  state.noStreamsLabel || "",
  Boolean(state.sourceIsLoading),
  sourceFilterId || "",
  (state.sourceFilters || []).map(f => `${f.id || ""}:${f.label || ""}:${f.isLoading ? 1 : 0}:${f.hasError ? 1 : 0}`).join(";"),
  (state.sourceItems || []).map(i => `${i.index}:${i.filterId || ""}:${i.title || ""}:${i.details || ""}:${i.quality || ""}:${i.addonName || ""}:${i.isCurrent ? 1 : 0}:${i.isCached ? 1 : 0}:${i.badgeText || ""}:${i.isDebrid ? 1 : 0}:${i.showAddonLogo ? 1 : 0}:${i.addonLogo || ""}`).join(";"),
].join("##");

const getEpisodesModalSignature = () => {
  const showStreams = Boolean(state.episodeStreamsVisible);
  return [
    showStreams ? "streams" : "episodes",
    state.episodesPanelTitle || "",
    state.streamsPanelTitle || "",
    state.panelCloseLabel || "",
    state.backLabel || "",
    state.reloadLabel || "",
    state.noEpisodesLabel || "",
    state.noStreamsLabel || "",
    Boolean(state.blurUnwatchedEpisodes),
    Boolean(state.unblurEpisodesOnHover),
    Boolean(state.episodeStreamsIsLoading),
    state.selectedEpisodeLabel || "",
    state.selectedEpisodeReleaseDate || "",
    state.selectedEpisodeRating || "",
    state.selectedEpisodeIsFiller ? 1 : 0,
    state.selectedEpisodeIsMixed ? 1 : 0,
    selectedEpisodeSeason == null ? "" : selectedEpisodeSeason,
    episodeStreamFilterId || "",
    (state.episodeSeasons || []).map(sea => `${sea.season}:${sea.label || ""}:${sea.isSelected ? 1 : 0}`).join(";"),
    (state.episodeItems || []).map(ep => `${ep.index}:${ep.season}:${ep.episode}:${ep.code || ""}:${ep.title || ""}:${ep.thumbnail || ""}:${ep.isCurrent ? 1 : 0}:${ep.isWatched ? 1 : 0}:${ep.released || ""}:${ep.rating || ""}:${ep.overview || ""}`).join(";"),
    (state.episodeStreamFilters || []).map(f => `${f.id || ""}:${f.label || ""}:${f.isLoading ? 1 : 0}:${f.hasError ? 1 : 0}`).join(";"),
    (state.episodeStreamItems || []).map(i => `${i.index}:${i.filterId || ""}:${i.title || ""}:${i.details || ""}:${i.quality || ""}:${i.addonName || ""}:${i.isSelected ? 1 : 0}:${i.isCached ? 1 : 0}:${i.badgeText || ""}:${i.isDebrid ? 1 : 0}:${i.showAddonLogo ? 1 : 0}:${i.addonLogo || ""}`).join(";"),
  ].join("##");
};

const getSubmitIntroModalSignature = () => [
  state.submitIntroPanelTitle || "",
  state.panelCloseLabel || "",
  state.submitIntroSegmentTypeLabel || "",
  state.submitIntroSegmentIntroLabel || "",
  state.submitIntroSegmentRecapLabel || "",
  state.submitIntroSegmentOutroLabel || "",
  state.submitIntroStartTimeLabel || "",
  state.submitIntroEndTimeLabel || "",
  state.submitIntroCaptureLabel || "",
  state.submitIntroSubmitLabel || "",
  state.cancelLabel || "",
  Boolean(state.isSubmitIntroSubmitting),
  state.submitIntroStatusMessage || "",
  submitIntroDraft.contentKey || "",
  submitIntroDraft.segmentType || "",
  submitIntroDraft.startTime || "",
  submitIntroDraft.endTime || "",
  submitIntroDraft.status || "",
].join("##");

const getP2pConsentModalSignature = () => [
  state.p2pConsentTitle || "",
  state.p2pConsentBody || "",
  state.p2pConsentCancelLabel || "",
  state.p2pConsentEnableLabel || "",
].join("##");

const getActiveModalSignature = modal => {
  if (modal === "audio") return getAudioModalSignature();
  if (modal === "subtitles") return getSubtitlesModalSignature();
  if (modal === "speed") return getSpeedModalSignature();
  if (modal === "aspect") return getAspectModalSignature();
  if (modal === "quality") return getQualityModalSignature();
  if (modal === "shaders") return getShaderModalSignature();
  if (modal === "eyeFilter") return `${state.eyeFilterEnabled}##${state.eyeFilterColor}##${state.eyeFilterOpacity}##${state.grainFilterEnabled}`;
  if (modal === "sources") return getSourcesModalSignature();
  if (modal === "episodes") return getEpisodesModalSignature();
  if (modal === "submitIntro") return getSubmitIntroModalSignature();
  if (modal === "p2pConsent") return getP2pConsentModalSignature();
  if (modal === "chapters") return JSON.stringify([
    state.chapters, state.durationMs, Math.floor((Number(state.positionMs) || 0) / 1000),
    state.chaptersPanelTitle, state.panelCloseLabel, state.chapterRemainingTemplate,
  ]);
  if (modal === "party") return JSON.stringify(currentParty());
  return "";
};

const renderActiveModal = (modalOpened = false, force = false) => {
  if (!activeModal) {
    lastRenderedModal = "";
    lastRenderedModalSignature = "";
    return;
  }
  const signature = getActiveModalSignature(activeModal);
  if (!force && activeModal === lastRenderedModal && signature === lastRenderedModalSignature) {
    return;
  }
  if (activeModal === "audio") renderAudioTrackList();
  else if (activeModal === "subtitles") renderSubtitleModal();
  else if (activeModal === "speed") renderSpeedOptionList();
  else if (activeModal === "aspect") renderAspectOptionList();
  else if (activeModal === "quality") renderQualityOptionList();
  else if (activeModal === "shaders") renderShaderOptionList();
  else if (activeModal === "eyeFilter") renderEyeFilterModal();
  else if (activeModal === "sources") renderSourceModal(modalOpened);
  else if (activeModal === "episodes") renderEpisodesModal(modalOpened);
  else if (activeModal === "chapters") renderChaptersModal(modalOpened);
  else if (activeModal === "submitIntro") renderSubmitIntroModal();
  else if (activeModal === "p2pConsent") renderP2pConsentModal();
  else if (activeModal === "party") renderPartyModal();

  lastRenderedModal = activeModal;
  lastRenderedModalSignature = signature;
};

window.nuvioNativeViewportChanged = () => {
  root.classList.add("native-resizing");
  window.clearTimeout(nativeViewportTimer);
  nativeViewportTimer = window.setTimeout(() => {
    root.classList.remove("native-resizing");
  }, state.isInPip ? 5000 : 180);
  syncSkipPromptPlacement(skipPrompt.classList.contains("visible"));
  if (activeModal) renderActiveModal(true);
};

window.nuvioNativeResizeEnded = () => {
  window.clearTimeout(nativeViewportTimer);
  lastPipResizeEndedAt = Date.now();
  pipPointerDown = false;
  clearSuppressNextRootClick();
  root.classList.remove("native-resizing");
  if (document.body.style.cursor && document.body.style.cursor.includes("resize")) {
    document.body.style.cursor = "";
  }
  noteChromeActivity(true);
  syncSkipPromptPlacement(skipPrompt.classList.contains("visible"));
  if (activeModal) renderActiveModal(false, true);
};
let openingHideTimer = 0;

const renderOpeningOverlay = suppress => {
  const progress = normalizedOpeningProgress();
  const openingBootstrap = !hasReceivedPlayerControls;
  const wantsOpening = Boolean(openingBootstrap || state.showOpeningOverlay);
  const showOpening = Boolean(!suppress && wantsOpening && state.isLoading);
  // A hidden overlay drops its artwork: a full-size backdrop would otherwise stay decoded for the whole video.
  const holdImages = showOpening || !openingOverlay.hidden;
  const artworkUrl = setImageSource(openingArtwork, holdImages ? state.openingArtwork : "");
  const logoUrl = setImageSource(openingLogoBase, holdImages ? state.openingLogo : "");
  setImageSource(openingLogoFill, holdImages ? state.openingLogo : "");

  const hasProgress = progress !== null;
  const titleText = String(state.openingTitle || state.title || "").trim();
  const messageText = String(state.openingMessage || "").trim();
  const showHorizontalProgress = hasProgress && !logoUrl;

  if (showOpening) {
    window.clearTimeout(openingHideTimer);
    openingHideTimer = 0;
    if (openingOverlay.hidden) {
      openingOverlay.hidden = false;
      void openingOverlay.offsetWidth;
    }
  } else if (!openingOverlay.hidden && !openingHideTimer) {
    openingHideTimer = window.setTimeout(() => {
      openingHideTimer = 0;
      openingOverlay.hidden = true;
      [openingArtwork, openingLogoBase, openingLogoFill].forEach(image => setImageSource(image, ""));
    }, 460);
  }
  root.classList.toggle("opening-active", showOpening);
  openingOverlay.classList.toggle("visible", showOpening);
  openingOverlay.classList.toggle("has-artwork", Boolean(artworkUrl));
  openingOverlay.classList.toggle("has-progress", hasProgress);
  setAttr(openingOverlay, "aria-hidden", showOpening ? "false" : "true");
  setAttr(openingBackButton, "aria-label", state.backLabel || "Go back");
  syncFullscreenButtons();

  openingLogoSlot.hidden = !logoUrl;
  openingLogoFillClip.style.width = `${(progress || 0) * 100}%`;

  setTextContent(openingTitle, titleText);
  openingTitle.hidden = Boolean(logoUrl || !titleText);
  openingSpinner.hidden = Boolean(logoUrl || titleText);
  openingLoadingIndicator.setActive(showOpening && !openingSpinner.hidden);

  setTextContent(openingMessage, messageText);
  openingStatus.hidden = !(messageText || showHorizontalProgress);
  openingProgressTrack.hidden = !showHorizontalProgress;
  openingProgressBar.style.width = `${(progress || 0) * 100}%`;

  return showOpening;
};

const renderPlaybackError = () => {
  const messageText = playbackErrorText();
  const showError = Boolean(messageText);
  const titleText = String(state.playbackErrorTitle || "Playback error").trim();
  const actionText = String(state.playbackErrorActionLabel || "Go back").trim();

  const wasShowingError = playbackError.classList.contains("visible");
  root.classList.toggle("error-active", showError);
  playbackError.classList.toggle("visible", showError);
  playbackError.setAttribute("aria-hidden", showError ? "false" : "true");
  playbackError.setAttribute("aria-label", titleText || "Playback error");
  playbackErrorTitle.textContent = titleText || "Playback error";
  playbackErrorMessage.textContent = messageText;
  playbackErrorActionLabel.textContent = actionText || "Go back";
  playbackErrorAction.setAttribute("aria-label", actionText || "Go back");
  setAttr(playbackErrorBackButton, "aria-label", state.backLabel || actionText || "Go back");

  if (showError && !wasShowingError) {
    playbackErrorAction.focus({ preventScroll: true });
  } else if (!showError && wasShowingError && playbackError.contains(document.activeElement)) {
    focusShortcutRoot();
  }
  return showError;
};

// Keyboard focus lives only on the centred action; the top-left arrow is pointer-only.
const handlePlaybackErrorKey = event => {
  switch (event.key) {
    case "ArrowLeft":
    case "ArrowUp":
    case "ArrowRight":
    case "ArrowDown":
    case "Tab":
      event.preventDefault();
      playbackErrorAction.focus({ preventScroll: true });
      return;
    case "Enter":
    case " ":
      event.preventDefault();
      if (event.repeat) return;
      playbackErrorAction.click();
      return;
    default:
  }
};

// Clicking the arrow must not pull focus off the action.
playbackErrorBackButton.addEventListener("mousedown", event => event.preventDefault());

const resetSkipPromptAutoHide = () => {
  window.clearTimeout(skipPromptAutoHideTimer);
  skipPromptAutoHideTimer = 0;
  skipPromptAutoHideActive = false;
  skipPromptAutoHidden = false;
  skipPromptProgress.style.transition = "none";
  skipPromptProgress.style.width = "0%";
};

const startSkipPromptAutoHide = () => {
  if (skipPromptAutoHideActive || skipPromptAutoHidden) return;
  skipPromptAutoHideActive = true;
  skipPromptProgress.style.transition = "none";
  skipPromptProgress.style.width = "0%";
  window.requestAnimationFrame(() => {
    window.requestAnimationFrame(() => {
      skipPromptProgress.style.transition = `width ${prefersReducedMotion ? 1 : 10000}ms linear`;
      skipPromptProgress.style.width = "100%";
    });
  });
  skipPromptAutoHideTimer = window.setTimeout(() => {
    skipPromptAutoHideActive = false;
    skipPromptAutoHidden = true;
    renderNativePlaybackPrompts();
  }, prefersReducedMotion ? 1 : 10000);
};

const syncSkipPromptPlacement = showSkip => {
  const currentLift = Math.max(0, Number.parseFloat(
    skipPrompt.style.getPropertyValue("--skip-prompt-lift"),
  ) || 0);
  let targetLift = 0;
  const isCodeineUi = root.classList.contains("ui-codeinexo");
  if (!isCodeineUi && showSkip && !state.isInPip && state.controlsVisible && (title.textContent || episode.textContent)) {
    const rootTop = root.getBoundingClientRect().top;
    const metadataTop = playbackMetadata.getBoundingClientRect().top - rootTop;
    const promptBottom = skipPrompt.offsetTop + skipPrompt.offsetHeight + currentLift;
    const requiredLift = Math.max(0, Math.ceil(promptBottom - metadataTop + 14));
    const availableLift = Math.max(0, skipPrompt.offsetTop + currentLift - 12);
    targetLift = Math.min(requiredLift, availableLift);
  }

  window.clearTimeout(skipPromptLiftTimer);
  const animateDown = showSkip && targetLift < currentLift;
  skipPrompt.classList.toggle("lift-down", animateDown);
  skipPrompt.style.setProperty("--skip-prompt-lift", `${targetLift}px`);
  if (animateDown) {
    skipPromptLiftTimer = window.setTimeout(() => {
      skipPromptLiftTimer = 0;
      skipPrompt.classList.remove("lift-down");
    }, 240);
  }
};

const renderNativePlaybackPrompts = () => {
  const nextSkipKey = [
    state.skipPromptStartMs || 0,
    state.skipPromptEndMs || 0,
    state.skipPromptLabel || "",
  ].join(":");
  if (
    nextSkipKey !== skipPromptKey ||
    !state.skipPromptVisible ||
    (skipPromptWasDismissed && !state.skipPromptDismissed)
  ) {
    skipPromptKey = nextSkipKey;
    resetSkipPromptAutoHide();
  }
  skipPromptWasDismissed = Boolean(state.skipPromptDismissed);

  // PiP hides the main window, which pauses the Compose state behind skipPromptVisible/Dismissed:
  // hide the pill locally once it is clicked or playback leaves its segment.
  const skipLivePositionMs = Math.max(0, Number(state.positionMs) || 0);
  const skipStartMs = Number(state.skipPromptStartMs) || 0;
  const skipEndMs = Number(state.skipPromptEndMs) || 0;
  if (!state.skipPromptVisible || skipPromptClickedKey !== nextSkipKey || skipLivePositionMs < skipStartMs) {
    skipPromptClickedKey = "";
  }
  const skipHiddenLocally = skipPromptClickedKey !== "" ||
    (Boolean(state.isInPip) && skipEndMs > 0 && skipLivePositionMs >= skipEndMs);

  const shouldShowSkip = Boolean(state.skipPromptVisible && !skipHiddenLocally &&
    (!state.skipPromptDismissed || state.controlsVisible));
  const showSkip = Boolean(shouldShowSkip && (!skipPromptAutoHidden || state.controlsVisible));
  const showSkipProgress = Boolean(showSkip && !state.controlsVisible && !skipPromptAutoHidden && !state.skipPromptDismissed);
  const skipPromptDisappeared = !showSkip && skipPrompt.classList.contains("visible");
  skipPromptLabel.textContent = state.skipPromptLabel || "Skip";
  skipPrompt.setAttribute("aria-label", state.skipPromptLabel || "Skip");
  skipPrompt.setAttribute("aria-hidden", showSkip ? "false" : "true");
  skipPrompt.classList.toggle("visible", showSkip);
  skipPrompt.classList.toggle("show-progress", showSkipProgress);
  if (skipPromptDisappeared) {
    // Hidden prompts no longer receive pointer events, but retain focus and our
    // cached hover state until another input event arrives.
    if (skipPrompt.contains(document.activeElement)) {
      focusShortcutRoot();
    }
    isChromeFocusInside = isChromeInteractionTarget(document.activeElement);
    const targetUnderPointer = (lastPointerClientX >= 0 && lastPointerClientY >= 0)
      ? document.elementFromPoint(lastPointerClientX, lastPointerClientY)
      : null;
    isChromePointerInside = isChromeInteractionTarget(targetUnderPointer);
    noteChromeActivity(true);
  }
  syncSkipPromptPlacement(showSkip);
  if (showSkipProgress) {
    startSkipPromptAutoHide();
  } else if (!showSkip || state.controlsVisible || state.skipPromptDismissed) {
    window.clearTimeout(skipPromptAutoHideTimer);
    skipPromptAutoHideTimer = 0;
    skipPromptAutoHideActive = false;
  }

  const showNextEpisode = Boolean(state.nextEpisodeVisible);
  const nextThumbUrl = setImageSource(nextEpisodeThumb, state.nextEpisodeThumbnail);
  const blurNextThumb = Boolean(nextThumbUrl) && Boolean(state.nextEpisodeThumbnailBlurred);
  nextEpisodeHeader.textContent = state.nextEpisodeHeaderLabel || "Next episode";
  const isFiller = Boolean(state.nextEpisodeIsFiller);
  const isMixed = Boolean(state.nextEpisodeIsMixed);
  if (nextEpisodeFillerBadge) nextEpisodeFillerBadge.hidden = !isFiller;
  if (nextEpisodeMixedBadge) nextEpisodeMixedBadge.hidden = isFiller || !isMixed;
  nextEpisodeTitle.textContent = state.nextEpisodeTitle || "";
  nextEpisodeStatus.textContent = state.nextEpisodeStatus || "";
  nextEpisodeStatus.hidden = !state.nextEpisodeStatus;
  nextEpisodeAction.textContent = state.nextEpisodeActionLabel || "Play";
  nextEpisodeExitLabel.textContent = state.nextEpisodeExitLabel || "";
  nextEpisodeExit.hidden = !state.nextEpisodeExitLabel;
  nextEpisodeCard.setAttribute("aria-hidden", showNextEpisode ? "false" : "true");
  nextEpisodeCard.classList.toggle("visible", showNextEpisode);
  nextEpisodeCard.classList.toggle("playable", Boolean(state.nextEpisodePlayable));
  nextEpisodeCard.classList.toggle("has-thumb", Boolean(nextThumbUrl));
  nextEpisodeCard.classList.toggle("blur-thumb", blurNextThumb);
};

const isOpeningOverlayActive = () =>
  Boolean((!hasReceivedPlayerControls || state.showOpeningOverlay) && state.isLoading);

const isChromeInteractionTarget = target =>
  Boolean(target && target.closest && target.closest(chromeInteractionSelector));

const isInteractingWithChrome = () =>
  Boolean(isChromePointerInside || isChromePointerDown ||
    (isChromeFocusInside && document.activeElement !== seek));

const canAutoHideChrome = showOpening => Boolean(
  state.controlsVisible &&
  !state.isEnded &&
  !chromeAutoHidePinned &&
  !isQuickMenuOpen &&
  !chromeHideSeesLoading() &&
  !state.nextEpisodeStatus &&
  !activeModal &&
  !isScrubbing &&
  !isInteractingWithChrome() &&
  !isChromeEdgeHoverActive() &&
  !playbackErrorText() &&
  !showOpening,
);

const currentChromeAutoHideKey = showOpening => {
  if (!canAutoHideChrome(showOpening)) return "";
  return [
    chromeAutoHideActivity,
    state.title || "",
    state.episodeText || "",
    state.controlsVisible ? "visible" : "hidden",
    state.isPlaying ? "playing" : "paused",
    !state.isPlaying ? "paused" : (chromeHideSeesLoading() ? "loading" : "ready"),
    activeModal || "none",
    isScrubbing ? "scrubbing" : "idle",
    isInteractingWithChrome() ? "interacting" : "idle-controls",
    showOpening ? "opening" : "ready",
    chromeAutoHideDelayMs(),
  ].join(":");
};

const clearChromeAutoHideTimer = () => {
  window.clearTimeout(chromeAutoHideTimer);
  chromeAutoHideTimer = 0;
  chromeAutoHideKey = "";
};

const shouldHideCursorForIdleChrome = () => Boolean(
  !playbackErrorText() &&
  !state.controlsVisible,
);

const clearHiddenCursorTimer = () => {
  window.clearTimeout(hiddenCursorTimer);
  hiddenCursorTimer = 0;
};

const syncHiddenCursor = () => {
  if (!shouldHideCursorForIdleChrome()) {
    clearHiddenCursorTimer();
    hiddenCursorTemporarilyVisible = false;
    root.classList.remove("cursor-hidden");
    return;
  }
  root.classList.toggle("cursor-hidden", !hiddenCursorTemporarilyVisible);
};

// revealChrome=false keeps the cursor wake-up local: Kotlin's cursorActivity always shows the chrome.
const noteCursorActivity = (revealChrome = true) => {
  if (!shouldHideCursorForIdleChrome()) {
    syncHiddenCursor();
    return;
  }

  const now = window.performance ? window.performance.now() : Date.now();
  hiddenCursorTemporarilyVisible = true;
  syncHiddenCursor();
  clearHiddenCursorTimer();
  hiddenCursorTimer = window.setTimeout(() => {
    hiddenCursorTimer = 0;
    hiddenCursorTemporarilyVisible = false;
    syncHiddenCursor();
  }, hiddenCursorHideDelayMs);

  if (revealChrome && now - cursorActivityLastSentAt >= cursorActivityThrottleMs) {
    cursorActivityLastSentAt = now;
    send("cursorActivity", 0);
  }
};

const hideChromeFromAutoTimer = () => {
  if (!canAutoHideChrome(isOpeningOverlayActive())) return;
  state = { ...state, controlsVisible: false };
  renderChrome();
  send("hideChrome", 0);
};

const syncChromeAutoHideTimer = showOpening => {
  const key = currentChromeAutoHideKey(showOpening);
  if (!key) {
    clearChromeAutoHideTimer();
    return;
  }
  if (chromeAutoHideKey === key) return;

  window.clearTimeout(chromeAutoHideTimer);
  chromeAutoHideKey = key;
  chromeAutoHideTimer = window.setTimeout(() => {
    chromeAutoHideTimer = 0;
    if (currentChromeAutoHideKey(isOpeningOverlayActive()) !== key) return;
    chromeAutoHideKey = "";
    hideChromeFromAutoTimer();
  }, chromeAutoHideDelayMs());
};

const noteChromeActivity = (force = false) => {
  if (!state.controlsVisible) return;
  const now = window.performance ? window.performance.now() : Date.now();
  if (!force && now - chromeInteractionLastNotedAt < chromeActivityThrottleMs) {
    syncChromeAutoHideTimer(isOpeningOverlayActive());
    return;
  }
  chromeInteractionLastNotedAt = now;
  chromeAutoHideActivity += 1;
  syncChromeAutoHideTimer(isOpeningOverlayActive());
  send("keepChromeVisible", 0);
};

const updateChromePointerInside = inside => {
  if (isChromePointerInside === inside) return;
  isChromePointerInside = inside;
  noteChromeActivity(true);
};

// Edge zones match the bars. Hidden chrome only drops to opacity 0, so the bars keep their layout.
const isPointerInChromeEdge = clientY => {
  const height = window.innerHeight || 0;
  if (!(height > 0) || typeof clientY !== "number") return false;
  const fallback = height * chromeEdgeFallbackFraction;
  const header = document.querySelector(".content > .header");
  const bottomBar = document.querySelector(".content > .progress");
  const headerRect = header ? header.getBoundingClientRect() : null;
  const bottomRect = bottomBar ? bottomBar.getBoundingClientRect() : null;
  const topEdge = headerRect && headerRect.height > 0 ? headerRect.bottom : fallback;
  const bottomEdge = bottomRect && bottomRect.height > 0 ? bottomRect.top : height - fallback;
  return clientY <= topEdge || clientY >= bottomEdge;
};

const clearChromeEdgeLeaveTimer = () => {
  window.clearTimeout(chromeEdgeLeaveTimer);
  chromeEdgeLeaveTimer = 0;
};

const syncChromeEdgeHover = atEdge => {
  if (atEdge) {
    clearChromeEdgeLeaveTimer();
    if (!isChromeEdgeHovered) {
      isChromeEdgeHovered = true;
      clearChromeAutoHideTimer();
    }
    if (!state.controlsVisible) {
      state = { ...state, controlsVisible: true };
      renderChrome();
      noteChromeActivity(true);
    }
    return;
  }
  if (!isChromeEdgeHovered) return;
  isChromeEdgeHovered = false;
  clearChromeEdgeLeaveTimer();
  // Regular timer stays armed as a fallback when the grace hide is blocked (menu open, scrubbing).
  syncChromeAutoHideTimer(isOpeningOverlayActive());
  chromeEdgeLeaveTimer = window.setTimeout(() => {
    chromeEdgeLeaveTimer = 0;
    if (isChromeEdgeHovered || !isEdgeOnlyAutoHide()) return;
    hideChromeFromAutoTimer();
  }, chromeEdgeLeaveGraceMs);
};

const finishChromePointerInteraction = event => {
  updatePointerCoordinates(event);
  isChromePointerDown = false;
  if (event && event.type !== "pointercancel") {
    isChromePointerInside = isChromeInteractionTarget(event.target);
  } else {
    isChromePointerInside = false;
  }
  clearPressedButton();
  noteChromeActivity(true);
};

const renderChrome = () => {
  const durationMs = Math.max(0, Number(state.durationMs) || 0);
  const positionMs = isScrubbing ? scrubPositionMs : Math.max(0, Number(state.positionMs) || 0);
  const bufferedPositionMs = Math.max(0, Number(state.bufferedPositionMs) || 0);
  const isPlaying = Boolean(state.isPlaying);
  const showError = renderPlaybackError();
  const isCodeineXo = (state.playerUiMode || "codeine_xo") === "codeine_xo";
  if (isQuickMenuOpen && (!isCodeineXo || state.isInPip || showError || activeModal || !state.controlsVisible)) {
    closeQuickMenu();
  }
  codeineDrawerItems.inert = !isQuickMenuOpen && !state.isInPip;
  setAttr(codeineDrawerItems, "aria-hidden", String(!isQuickMenuOpen && !state.isInPip));
  root.classList.toggle("ui-codeinexo", isCodeineXo);
  root.classList.toggle("ui-official", !isCodeineXo);
  root.dataset.playerUi = isCodeineXo ? "codeinexo" : "official";
  const timeLabelAria = timeLabelShowRemaining
    ? (state.showElapsedTimeLabel || "Show elapsed time")
    : (state.showRemainingTimeLabel || "Show remaining time");
  root.classList.toggle("pip-mode", Boolean(state.isInPip));
  root.classList.toggle("mini-player", Boolean(state.isInPip && state.isMiniPlayer));
  if ((!state.isInPip || state.isMiniPlayer) && isPipLocked) setPipLocked(false);
  if (state.isInPip && activeModal) closePlayerModal(false, false);
  const modalActive = hasOpenModal();
  root.classList.toggle("modal-active", modalActive);
  const pipPointerOutside = Boolean(state.isInPip && isPipPointerOutside);
  root.classList.toggle("pip-pointer-outside", pipPointerOutside);
  const chromeHidden = Boolean(showError || !state.controlsVisible || pipPointerOutside);
  if ((chromeHidden && (seekDragActive || seekPointerPositionMs !== null)) || state.isInPip || showError) clearSeekPreviewInteraction();
  root.classList.toggle("chrome-hidden", chromeHidden);
  if (!chromeHidden || state.showSeekbarWhileSeeking === false) {
    clearSeekbarOnly();
  }
  root.classList.toggle("modal-open", Boolean(activeModal));
  root.classList.toggle("source-visible", Boolean(!showError && !isPlaying && !state.isLoading && (state.streamTitle || state.providerName)));
  syncHiddenCursor();
  const showOpening = renderOpeningOverlay(showError);
  renderPauseMetadataOverlay(showOpening || showError);
  syncParentalGuide(showOpening || showError);
  syncTorrentStatsOverlay(showOpening || showError || modalActive);

  setTextContent(title, state.title || "");
  const parentalGuideUnavailable = !normalizedParentalWarnings().length || Boolean(state.isLocked || state.showParentalGuide);
  [title, codeineTitle].forEach(button => {
    if (!button) return;
    setAttr(button, "aria-disabled", String(parentalGuideUnavailable));
    if (parentalGuideUnavailable) button.removeAttribute("data-tooltip");
    else setAttr(button, "data-tooltip", "Show parental guide");
    button.inert = chromeHidden || showOpening || Boolean(state.isInPip) || (button === title ? isCodeineXo : !isCodeineXo);
  });
  setText(episode, state.episodeText);
  setText(streamTitle, state.streamTitle);
  setText(providerName, state.providerName);
  renderPlayerBadges();
  setTextContent(resizeLabel, state.resizeModeLabel || "Fit");
  setTextContent(speedLabel, state.playbackSpeedLabel || "1x");
  setTextContent(subtitlesLabel, state.subtitlesLabel || "Subs");
  setTextContent(audioLabel, state.audioLabel || "Audio");
  setTextContent(sourcesLabel, state.sourcesLabel || "Sources");
  setTextContent(episodesLabel, state.episodesLabel || "Episodes");
  setAttr(timeLabel, "aria-label", timeLabelAria);
  setAttr(timeLabel, "data-tooltip", timeLabelAria);
  setActionButtonLabel("resize", state.resizeModeLabel || "Fit");
  setActionButtonLabel("speed", state.playbackSpeedLabel || "1x");
  setActionButtonLabel("subtitles", state.subtitlesLabel || "Subs");
  setActionButtonLabel("audio", state.audioLabel || "Audio");
  setActionButtonLabel("sources", state.sourcesLabel || "Sources");
  setActionButtonLabel("episodes", state.episodesLabel || "Episodes");
  if (pipButton) {
    const pipLabel = String(state.pipLabel || "").trim();
    setAttr(pipButton, "aria-label", pipLabel);
    pipButton.hidden = !pipLabel;
  }
  const miniLabel = String(state.minimizeLabel || "Mini player").trim();
  if (miniPlayerButton) {
    setAttr(miniPlayerButton, "aria-label", miniLabel);
  }
  const isEnhancementActive = Boolean(state.animeUpscalerEnabled || (state.svpActive && state.svpAvailable !== false));
  const enhancementsTitle = isEnhancementActive ? "Enhancements (Active)" : "Enhancements";
  const classicShadersButton = shadersButton || document.querySelector('.action[data-command="shaders"]');
  if (classicShadersButton) {
    classicShadersButton.classList.toggle("active", isEnhancementActive);
    setAttr(classicShadersButton, "aria-label", enhancementsTitle);
  }
  syncPipLockLabels();
  const seekBufferingDelay = seekSuppressBufferingUntil - Date.now();
  const waitingOnSeekBuffer = state.isLoading && !isScrubbing && seekBufferingDelay > 0;
  if (waitingOnSeekBuffer && !seekBufferingRenderTimer) {
    seekBufferingRenderTimer = window.setTimeout(() => {
      seekBufferingRenderTimer = 0;
      renderChrome();
    }, seekBufferingDelay);
  } else if (!waitingOnSeekBuffer && seekBufferingRenderTimer) {
    window.clearTimeout(seekBufferingRenderTimer);
    seekBufferingRenderTimer = 0;
  }
  const isSeekingBuffered = isScrubbing || seekBufferingDelay > 0;
  const wantsBuffering = Boolean(!showError && state.isLoading && !isSeekingBuffered && !activeModal && !showOpening);
  if (wantsBuffering) {
    if (!bufferingDebounceTimer && !isBufferingVisible) {
      bufferingDebounceTimer = window.setTimeout(() => {
        bufferingDebounceTimer = 0;
        isBufferingVisible = true;
        renderChrome();
      }, 200);
    } else if (!bufferingDebounceTimer) {
      isBufferingVisible = true;
      bufferingStatus.classList.toggle("visible", true);
      setAttr(bufferingStatus, "aria-hidden", "false");
      bufferingLoadingIndicator.setActive(true);
    }
  } else {
    if (bufferingDebounceTimer) {
      window.clearTimeout(bufferingDebounceTimer);
      bufferingDebounceTimer = 0;
    }
    if (isBufferingVisible) {
      isBufferingVisible = false;
      bufferingStatus.classList.toggle("visible", false);
      setAttr(bufferingStatus, "aria-hidden", "true");
      bufferingLoadingIndicator.setActive(false);
    }
  }

  setVisible(submitIntroButton, Boolean(state.showSubmitIntro));
  setVisible(videoSettingsButton, Boolean(state.showVideoSettings));
  setVisible(sourcesButton, Boolean(state.showSources));
  setVisible(qualityButton, hasHlsQualityOptions());
  syncQualityTierIcons();
  setActionButtonLabel("quality", state.qualityPanelTitle || "Quality");
  const qualityLabelElement = document.getElementById("qualityLabel");
  if (qualityLabelElement) setTextContent(qualityLabelElement, state.qualityPanelTitle || "Quality");
  setVisible(episodesButton, Boolean(state.showEpisodes));
  renderChapterControls();
  syncActionFocusState();

  const playPauseLabel = isPlaying ? state.pauseLabel : state.playLabel;
  if (toggle) {
    setAttr(toggle, "aria-label", playPauseLabel || (isPlaying ? "Pause" : "Play"));
  }
  if (toggleIcon) {
    setAttr(toggleIcon, "href", isPlaying ? "#icon-pause" : "#icon-play");
  }
  if (toggleLabel) {
    setTextContent(toggleLabel, playPauseLabel || (isPlaying ? "Pause" : "Play"));
  }
  if (nextEpisodeButton) {
    nextEpisodeButton.hidden = !state.nextEpisodePlayable;
    const nextLabel = state.nextEpisodeHeaderLabel || "Next episode";
    setAttr(nextEpisodeButton, "aria-label", nextLabel);
    if (nextEpisodeButtonLabel) setTextContent(nextEpisodeButtonLabel, nextLabel);
  }

  if (isCodeineXo) {
    if (codeineTitle) setTextContent(codeineTitle, state.title || "");
    if (codeineEpisode) setText(codeineEpisode, state.episodeText);
    if (codeineToggle) {
      setAttr(codeineToggle, "aria-label", playPauseLabel || (isPlaying ? "Pause" : "Play"));
    }
    if (codeineToggleIcon) {
      setAttr(codeineToggleIcon, "href", isPlaying ? "#icon-pause" : "#icon-play");
    }
    if (codeineNextEpisodeButton) {
      codeineNextEpisodeButton.hidden = !state.nextEpisodePlayable;
      const nextLabel = state.nextEpisodeHeaderLabel || "Next episode";
      setAttr(codeineNextEpisodeButton, "aria-label", nextLabel);
    }
    if (codeinePipButton) {
      const pipLabel = String(state.pipLabel || "").trim();
      setAttr(codeinePipButton, "aria-label", pipLabel);
      codeinePipButton.hidden = !pipLabel;
      document.getElementById("codeinePipLabel").textContent = pipLabel;
    }
    if (codeineMiniPlayerButton) {
      setAttr(codeineMiniPlayerButton, "aria-label", miniLabel);
      document.getElementById("codeineMiniPlayerLabel").textContent = miniLabel;
    }
    if (codeineBackButton) {
      setAttr(codeineBackButton, "aria-label", state.closeLabel || "Close player");
    }
    setVisible(codeineSourcesButton, Boolean(state.showSources));
    setVisible(codeineQualityButton, hasHlsQualityOptions());
    if (codeineQualityButton) setAttr(codeineQualityButton, "aria-label", state.qualityPanelTitle || "Quality");
    setVisible(codeineEpisodesButton, Boolean(state.showEpisodes));
    if (codeineShadersButton) {
      codeineShadersButton.classList.toggle("active", isEnhancementActive);
      setAttr(codeineShadersButton, "aria-label", enhancementsTitle);
    }
  }

  syncFullscreenButtons();
  setAttr(backButton, "aria-label", state.closeLabel || "Close player");
  setAttr(submitIntroButton, "aria-label", state.submitIntroLabel || "Submit Intro");
  setAttr(videoSettingsButton, "aria-label", state.videoSettingsLabel || "Video settings");
  setProgress(positionMs, durationMs, bufferedPositionMs);
  if (showError) {
    skipPrompt.classList.remove("visible", "show-progress");
    setAttr(skipPrompt, "aria-hidden", "true");
    nextEpisodeCard.classList.remove("visible");
    setAttr(nextEpisodeCard, "aria-hidden", "true");
  } else {
    renderNativePlaybackPrompts();
  }
  renderPartyChrome();
  syncChromeAutoHideTimer(showOpening);
};

const render = (modalOpened = false) => {
  applyTheme();
  renderChrome();
  renderActiveModal(modalOpened);
  renderPlaybackStats();
};

const focusShortcutRoot = () => {
  if (document.activeElement !== root) {
    root.focus({ preventScroll: true });
  }
};

const isTextEntryTarget = target => {
  const element = target && target.closest && target.closest("input, textarea, select, [contenteditable='true']");
  return Boolean(element && element.type !== "range");
};

// Panel arrow navigation is spatial: Up/Down move vertically, Left/Right along a row or across
// columns, without wrapping. Close buttons stay reachable with Tab and the mouse only.
const panelArrowFocusables = scope => Array.from(scope.querySelectorAll(
  'button:not([disabled]):not([hidden]), input:not([disabled]):not([hidden]), [tabindex]:not([tabindex="-1"])'
)).filter(el => !(el.id && el.id.endsWith("CloseButton"))
  && !el.closest("[hidden]")
  && (el.offsetWidth > 0 || el.offsetHeight > 0));

// `cache` maps each visited ancestor to whether it scrolls, so a long list costs one style read
// per ancestor instead of one per row.
const panelScrollParent = (el, stop, cache = new Map()) => {
  for (let node = el.parentElement; node && node !== stop; node = node.parentElement) {
    let scrolls = cache.get(node);
    if (scrolls === undefined) {
      const style = getComputedStyle(node);
      scrolls = (/(auto|scroll)/.test(style.overflowY) && node.scrollHeight > node.clientHeight)
        || (/(auto|scroll)/.test(style.overflowX) && node.scrollWidth > node.clientWidth);
      cache.set(node, scrolls);
    }
    if (scrolls) return node;
  }
  return null;
};

const spatialPanelTarget = (from, code, candidates, stop) => {
  const origin = from.getBoundingClientRect();
  const scrollCache = new Map();
  const originScroller = panelScrollParent(from, stop, scrollCache);
  const vertical = code === "ArrowDown" || code === "ArrowUp";
  const slack = 4;
  const hits = [];
  for (const el of candidates) {
    if (el === from || el.contains(from) || from.contains(el)) continue;
    let rect = el.getBoundingClientRect();
    // Rows scrolled out of another list's viewport must not be picked by their off-screen position.
    const scroller = panelScrollParent(el, stop, scrollCache);
    if (scroller && scroller !== originScroller) {
      const clip = scroller.getBoundingClientRect();
      const left = Math.max(rect.left, clip.left);
      const right = Math.min(rect.right, clip.right);
      const top = Math.max(rect.top, clip.top);
      const bottom = Math.min(rect.bottom, clip.bottom);
      if (right <= left || bottom <= top) continue;
      rect = { left, right, top, bottom };
    }
    let primary;
    if (code === "ArrowDown") {
      if (rect.top < origin.bottom - slack) continue;
      primary = rect.top - origin.bottom;
    } else if (code === "ArrowUp") {
      if (rect.bottom > origin.top + slack) continue;
      primary = origin.top - rect.bottom;
    } else if (code === "ArrowRight") {
      if (rect.left < origin.right - slack) continue;
      primary = rect.left - origin.right;
    } else {
      if (rect.right > origin.left + slack) continue;
      primary = origin.left - rect.right;
    }
    const gap = vertical
      ? Math.max(0, rect.left - origin.right, origin.left - rect.right)
      : Math.max(0, rect.top - origin.bottom, origin.top - rect.bottom);
    // Left/Right only move along the same row (or across columns at the same height).
    if (!vertical && gap > 0) continue;
    const centerOffset = vertical
      ? Math.abs((rect.left + rect.right) - (origin.left + origin.right)) / 2
      : Math.abs((rect.top + rect.bottom) - (origin.top + origin.bottom)) / 2;
    // Anything inside the origin's scroll area counts as local, nested scrolling rows included.
    const local = Boolean(originScroller && originScroller.contains(el));
    hits.push({ el, rect, primary: Math.max(0, primary), gap, centerOffset, local });
  }
  if (!hits.length) return null;
  // Stay inside the current list/scroll area while it has something in that direction, so a long
  // list keeps scrolling instead of jumping to a neighbouring column or the tab row.
  const local = hits.filter(hit => hit.local);
  const pool = local.length ? local : hits;
  // Nearest row (or column) first: everything overlapping the closest candidate along the
  // movement axis counts as that row; then pick the one best aligned with the origin.
  const nearest = pool.reduce((a, b) => (b.primary < a.primary ? b : a));
  const band = pool.filter(hit => vertical
    ? hit.rect.top < nearest.rect.bottom && hit.rect.bottom > nearest.rect.top
    : hit.rect.left < nearest.rect.right && hit.rect.right > nearest.rect.left);
  band.sort((a, b) => a.gap - b.gap || a.centerOffset - b.centerOffset);
  let target = band[0].el;
  // Entering a tab/filter row from outside lands on its selected chip, not whichever is closest.
  const row = target.classList.contains("filter-chip") ? target.closest(".filter-row") : null;
  if (row && !row.contains(from)) {
    const selected = Array.from(row.querySelectorAll(".filter-chip.selected")).find(el => candidates.includes(el));
    if (selected) target = selected;
  }
  return target;
};

// Moves focus inside an open panel. Always consumes the arrow so it never falls through to seek/volume.
const handlePanelArrowKey = (event, modalEl) => {
  const active = document.activeElement;
  const horizontal = event.code === "ArrowLeft" || event.code === "ArrowRight";
  // Sliders keep Left/Right for adjusting their value.
  if (horizontal && active && active.type === "range" && modalEl.contains(active)) return;
  event.preventDefault();
  const candidates = panelArrowFocusables(modalEl);
  if (!candidates.length) return;
  const onCloseButton = Boolean(active && active.id && active.id.endsWith("CloseButton"));
  if (!active || !modalEl.contains(active) || (!candidates.includes(active) && !onCloseButton)) {
    focusPanelEntry(modalEl, candidates);
    return;
  }
  const target = spatialPanelTarget(active, event.code, candidates, modalEl);
  if (target) target.focus();
};

// First arrow press in a panel lands on the selected item of its main list (or its first control).
const focusPanelEntry = (modalEl, candidates) => {
  let items;
  if (activeModal === "subtitles") {
    items = candidates.filter(el => el.classList.contains("subtitle-language-row"));
  } else if (activeModal === "chapters") {
    items = candidates.filter(el => el.classList.contains("chapter-row"));
  } else {
    items = candidates.filter(el => el.classList.contains("track-row"));
  }
  // An empty result list falls back to the selected tab, so the user can pick another one.
  if (!items.length) items = candidates.filter(el => el.classList.contains("filter-chip") && el.classList.contains("selected"));
  const pool = items.length ? items : candidates;
  const target = pool.find(el => el.classList.contains("selected") || el.classList.contains("current")) || pool[0];
  target.focus();
};

// Switching a Sources/Episodes tab from its list rebuilds the list: keep focus on the new list's
// current/first row, or on the selected tab when the new list is empty.
const keepFocusInSwitchedList = modalEl => {
  const settle = () => {
    const active = document.activeElement;
    if (active && active !== document.body && active !== root && modalEl.contains(active) && active.isConnected) return true;
    const candidates = panelArrowFocusables(modalEl);
    const rows = candidates.filter(el => el.classList.contains("track-row") && el.closest(".track-list"));
    const target = rows.find(el => el.classList.contains("selected") || el.classList.contains("current"))
      || rows[0]
      || candidates.find(el => el.classList.contains("filter-chip") && el.classList.contains("selected"));
    if (!target) return false;
    target.focus({ preventScroll: false });
    return true;
  };
  // Lists may render on the next frame (or once the host answers), so check again after it.
  settle();
  window.requestAnimationFrame(settle);
};

const requestPlaybackState = (eventType, revealControls) => {
  const currentIsPlaying = pendingIsPlaying === null
    ? Boolean(state.isPlaying)
    : pendingIsPlaying;
  const nextIsPlaying = !currentIsPlaying;
  pendingIsPlaying = nextIsPlaying;
  state = {
    ...state,
    isPlaying: nextIsPlaying,
    controlsVisible: revealControls ? true : state.controlsVisible,
  };
  renderChrome();
  send(eventType, nextIsPlaying ? 1 : 0);
  showPlayerToast(nextIsPlaying ? toastLabel("toastPlayingLabel", "Playing") : toastLabel("toastPausedLabel", "Paused"));

  window.clearTimeout(pendingPlaybackTimer);
  pendingPlaybackTimer = window.setTimeout(() => {
    pendingPlaybackTimer = 0;
    pendingIsPlaying = null;
    state = { ...state, isPlaying: lastNativeIsPlaying };
    renderChrome();
  }, 1500);
};

const isInteractiveControlTarget = target => Boolean(
  target && target.closest && target.closest("button, input, textarea, select, a, [contenteditable='true']"),
);
// Keymap and step sizes come from the app's Shortcuts settings (state.shortcuts); these defaults
// apply until the first controls update arrives.
const defaultShortcutBindings = {
  "Space": "togglePlay", "KeyK": "togglePlay",
  "ArrowLeft": "seekBack", "ArrowRight": "seekForward",
  "KeyJ": "seekBackLong", "KeyL": "seekForwardLong",
  "Shift+ArrowLeft": "seekBackFine", "Shift+KeyJ": "seekBackFine",
  "Shift+ArrowRight": "seekForwardFine", "Shift+KeyL": "seekForwardFine",
  "Comma": "frameBack", "Period": "frameForward",
  "ArrowUp": "volumeUp", "ArrowDown": "volumeDown", "KeyM": "mute",
  "Shift+Comma": "speedDown", "Shift+Period": "speedUp", "Slash": "speedReset",
  "KeyN": "nextEpisode", "End": "goToLive", "KeyB": "cycleSubtitles", "Shift+KeyB": "cycleAudio", "KeyV": "toggleSubtitles",
  "KeyG": "subtitleDelayDown", "KeyH": "subtitleDelayUp", "KeyO": "subtitleOpacity",
  "KeyA": "audioPanel", "KeyS": "subtitlesPanel", "Backquote": "speedPanel", "KeyD": "qualityPanel",
  "KeyE": "episodesPanel", "KeyQ": "sourcesPanel", "KeyC": "chaptersPanel", "KeyU": "shadersPanel",
  "Equal": "eyeFilterPanel", "KeyW": "partyPanel",
  "KeyF": "fullscreen", "KeyY": "miniPlayer", "KeyP": "pictureInPicture", "KeyR": "resize",
  "KeyI": "streamStats", "Digit0": "eyeFilterToggle", "Numpad0": "eyeFilterToggle",
  "Digit9": "grainFilterToggle", "Numpad9": "grainFilterToggle",
  "Shift+KeyS": "screenshot", "F1": "cheatSheet", "Ctrl+Shift+KeyL": "toggleDebugLog",
};
let shortcutBindings = defaultShortcutBindings;
let shortcutSteps = { seekShortMs: 3000, seekLongMs: 10000, seekFineMs: 1000, volumePercent: 5, subtitleDelayMs: 100 };
let shortcutSheet = null;

const applyShortcutState = shortcuts => {
  if (!shortcuts || typeof shortcuts !== "object") return;
  if (shortcuts.bindings && typeof shortcuts.bindings === "object") {
    const changed = JSON.stringify(shortcuts.bindings) !== JSON.stringify(shortcutBindings);
    shortcutBindings = shortcuts.bindings;
    if (changed) refreshShortcutBadges();
  }
  if (shortcuts.steps && typeof shortcuts.steps === "object") shortcutSteps = { ...shortcutSteps, ...shortcuts.steps };
  if (shortcuts.sheet && typeof shortcuts.sheet === "object") {
    shortcutSheet = shortcuts.sheet;
    if (cheatSheetOverlay && !cheatSheetOverlay.hidden) renderCheatSheet();
  }
};

const shortcutCodeLabels = {
  ArrowLeft: "←", ArrowRight: "→", ArrowUp: "↑", ArrowDown: "↓",
  Comma: ",", Period: ".", Slash: "/", Backslash: "\\", Backquote: "`", Equal: "=", Minus: "-",
  BracketLeft: "[", BracketRight: "]", Semicolon: ";", Quote: "'", PageUp: "PgUp", PageDown: "PgDn",
  NumpadAdd: "Num+", NumpadSubtract: "Num-", NumpadMultiply: "Num*", NumpadDivide: "Num/", NumpadDecimal: "Num.",
};

const shortcutCodeLabel = code => {
  if (/^Key[A-Z]$/.test(code)) return code.slice(3);
  if (/^Digit\d$/.test(code)) return code.slice(5);
  if (/^Numpad\d$/.test(code)) return `Num${code.slice(6)}`;
  return shortcutCodeLabels[code] || code;
};

/** Each binding of [action] as its key labels, e.g. [["Shift", "B"]], in binding order. */
const shortcutKeysForAction = action => Object.keys(shortcutBindings)
  .filter(chord => shortcutBindings[chord] === action)
  .map(chord => {
    const parts = chord.split("+");
    const code = parts.pop();
    return [...parts, shortcutCodeLabel(code)];
  });

// Elements whose tooltip (data-shortcut) or menu badge shows the key for an action.
const shortcutTooltipTargets = {
  codeineToggle: "togglePlay",
  codeineNextEpisodeButton: "nextEpisode",
  codeineVolumeButton: "mute",
  codeineChapterTitle: "chaptersPanel",
  codeineQualityButton: "qualityPanel",
  codeineEpisodesButton: "episodesPanel",
  codeineSourcesButton: "sourcesPanel",
  codeineSubtitlesButton: "subtitlesPanel",
  codeineAudioButton: "audioPanel",
  codeineShadersButton: "shadersPanel",
  codeineFullscreenButton: "fullscreen",
  codeineLiveChip: "goToLive",
  // Official UI
  toggle: "togglePlay",
  nextEpisodeButton: "nextEpisode",
  resizeButton: "resize",
  speedButton: "speedPanel",
  subtitlesButton: "subtitlesPanel",
  audioButton: "audioPanel",
  sourcesButton: "sourcesPanel",
  episodesButton: "episodesPanel",
  chaptersButton: "chaptersPanel",
  shadersButton: "shadersPanel",
  eyeFilterButton: "eyeFilterPanel",
  qualityButton: "qualityPanel",
  statsButton: "streamStats",
  volumeButton: "mute",
  partyButton: "partyPanel",
  miniPlayerButton: "miniPlayer",
  pipButton: "pictureInPicture",
  fullscreenButton: "fullscreen",
  liveChip: "goToLive",
};
const shortcutMenuTargets = {
  codeineSpeedButton: "speedPanel",
  codeineResizeButton: "resize",
  codeinePipButton: "pictureInPicture",
  codeineMiniPlayerButton: "miniPlayer",
  codeinePartyButton: "partyPanel",
  codeineStatsButton: "streamStats",
  codeineEyeFilterButton: "eyeFilterPanel",
  codeineChaptersButton: "chaptersPanel",
};

const fillShortcutBadges = (container, keys) => {
  container.replaceChildren();
  keys.forEach((parts, index) => {
    if (index > 0) {
      const separator = document.createElement("span");
      separator.className = "kbd-separator";
      separator.textContent = "/";
      container.appendChild(separator);
    }
    for (const part of parts) {
      const kbd = document.createElement("kbd");
      kbd.className = "kbd-badge";
      kbd.textContent = part;
      container.appendChild(kbd);
    }
  });
  container.hidden = keys.length === 0;
};

const refreshShortcutBadges = () => {
  for (const [id, action] of Object.entries(shortcutTooltipTargets)) {
    const element = document.getElementById(id);
    if (!element) continue;
    const keys = shortcutKeysForAction(action);
    element.dataset.shortcutKeys = JSON.stringify(keys);
    element.setAttribute("data-shortcut", keys.map(parts => parts.join("+")).join(" "));
  }
  for (const [id, action] of Object.entries(shortcutMenuTargets)) {
    const container = document.getElementById(id)?.querySelector(".codeine-menu-keys");
    if (container) fillShortcutBadges(container, shortcutKeysForAction(action));
  }
  const filterTitles = document.querySelectorAll(".eye-filter-toggle-title");
  ["eyeFilterToggle", "grainFilterToggle"].forEach((action, index) => {
    const title = filterTitles[index];
    if (!title) return;
    title.querySelectorAll("kbd, .kbd-separator").forEach(el => el.remove());
    const holder = document.createElement("span");
    fillShortcutBadges(holder, shortcutKeysForAction(action).slice(0, 1));
    title.append(...holder.childNodes);
  });
  if (codeineTooltip) {
    const keysEl = codeineTooltip.querySelector(".codeine-tooltip-keys");
    if (keysEl) delete keysEl.dataset.keys;
  }
};

const shortcutModifierKeys = ["Shift", "Control", "Alt", "Meta", "AltGraph", "CapsLock", "OS"];

const shortcutChordForEvent = event => {
  if (!event.code || shortcutModifierKeys.includes(event.key)) return "";
  let chord = "";
  if (event.ctrlKey || event.metaKey) chord += "Ctrl+";
  if (event.altKey) chord += "Alt+";
  if (event.shiftKey) chord += "Shift+";
  return chord + event.code;
};

const shortcutActionForEvent = event => {
  const chord = shortcutChordForEvent(event);
  return chord ? (shortcutBindings[chord] || "") : "";
};

// Seek and volume actions keep the existing native command names.
const shortcutCommandForAction = action => ({
  seekBack: "keyboardSeekBack",
  seekForward: "keyboardSeekForward",
  seekBackLong: "keyboardSeek10Back",
  seekForwardLong: "keyboardSeek10Forward",
  seekBackFine: "keyboardFineSeekBack",
  seekForwardFine: "keyboardFineSeekForward",
  volumeUp: "keyboardVolumeUp",
  volumeDown: "keyboardVolumeDown",
}[action] || "");

let cheatSheetOverlay = null;

// Used until the app's localized sheet arrives (or if it never does): the current bindings with
// names derived from the action ids, e.g. "seekBackFine" -> "Seek back fine".
const fallbackCheatSheet = () => {
  const actions = [...new Set(Object.values(shortcutBindings))];
  const label = action => {
    const words = action.replace(/([A-Z])/g, " $1").toLowerCase().trim();
    return words.charAt(0).toUpperCase() + words.slice(1);
  };
  return {
    title: "Keyboard shortcuts",
    groups: [{
      title: "",
      items: actions.map(action => ({
        label: label(action),
        keys: shortcutKeysForAction(action).map(parts => parts.join(" + ")),
      })),
    }],
  };
};

const renderCheatSheet = () => {
  if (!cheatSheetOverlay) return;
  const hasSheet = shortcutSheet && Array.isArray(shortcutSheet.groups) &&
    shortcutSheet.groups.some(group => Array.isArray(group.items) && group.items.length > 0);
  const sheet = hasSheet ? shortcutSheet : fallbackCheatSheet();
  cheatSheetOverlay.replaceChildren();
  const panel = document.createElement("div");
  panel.className = "shortcut-sheet-panel";
  const heading = document.createElement("div");
  heading.className = "shortcut-sheet-title";
  heading.textContent = sheet.title || "Keyboard shortcuts";
  panel.appendChild(heading);
  const columns = document.createElement("div");
  columns.className = "shortcut-sheet-columns";
  for (const group of Array.isArray(sheet.groups) ? sheet.groups : []) {
    if (!Array.isArray(group.items) || group.items.length === 0) continue;
    const section = document.createElement("section");
    section.className = "shortcut-sheet-group";
    const groupTitle = document.createElement("div");
    groupTitle.className = "shortcut-sheet-group-title";
    groupTitle.textContent = group.title || "";
    section.appendChild(groupTitle);
    for (const item of group.items) {
      const row = document.createElement("div");
      row.className = "shortcut-sheet-row";
      const label = document.createElement("span");
      label.className = "shortcut-sheet-label";
      label.textContent = item.label || "";
      const keys = document.createElement("span");
      keys.className = "shortcut-sheet-keys";
      for (const key of Array.isArray(item.keys) ? item.keys : []) {
        const kbd = document.createElement("kbd");
        kbd.textContent = key;
        keys.appendChild(kbd);
      }
      row.append(label, keys);
      section.appendChild(row);
    }
    columns.appendChild(section);
  }
  panel.appendChild(columns);
  cheatSheetOverlay.appendChild(panel);
};

const isCheatSheetOpen = () => Boolean(cheatSheetOverlay && !cheatSheetOverlay.hidden);

const setCheatSheetOpen = open => {
  if (!cheatSheetOverlay) {
    if (!open) return;
    cheatSheetOverlay = document.createElement("div");
    cheatSheetOverlay.className = "shortcut-sheet-overlay cx-sheet";
    cheatSheetOverlay.hidden = true;
    cheatSheetOverlay.addEventListener("pointerdown", event => {
      event.stopPropagation();
      if (event.target === cheatSheetOverlay) setCheatSheetOpen(false);
    });
    cheatSheetOverlay.addEventListener("click", event => event.stopPropagation());
    cheatSheetOverlay.addEventListener("dblclick", event => event.stopPropagation());
    document.body.appendChild(cheatSheetOverlay);
  }
  if (open) renderCheatSheet();
  cheatSheetOverlay.hidden = !open;
};

const visibleActionButtons = () =>
  Array.from(document.querySelectorAll(".action-pill .action"))
    .filter(button => !button.hidden && !button.disabled && window.getComputedStyle(button).display !== "none");

const setFocusedActionButton = (button, { focus = true } = {}) => {
  if (!button || button.hidden || button.disabled) return false;
  visibleActionButtons().forEach(control => {
    if (control !== button) control.classList.remove("focused");
  });
  focusedActionCommand = button.dataset.command || "";
  button.classList.add("focused");
  if (focus) {
    button.focus({ preventScroll: true });
  }
  return true;
};

const ensureActionFocus = ({ focus = true } = {}) => {
  const controls = visibleActionButtons();
  if (!controls.length) {
    focusedActionCommand = "";
    return false;
  }
  const current = controls.find(button => button.classList.contains("focused"));
  const preferred = current ||
    controls.find(button => button.dataset.command === focusedActionCommand) ||
    controls[0];
  return setFocusedActionButton(preferred, { focus });
};

const syncActionFocusState = () => {
  const controls = visibleActionButtons();
  const visibleSet = new Set(controls);
  document.querySelectorAll(".action-pill .action.focused").forEach(button => {
    if (!visibleSet.has(button)) button.classList.remove("focused");
  });
  if (controls.some(button => button.classList.contains("focused"))) return;
  if (!focusedActionCommand) return;
  const preferred = controls.find(button => button.dataset.command === focusedActionCommand);
  if (preferred) {
    setFocusedActionButton(preferred, { focus: false });
  }
};

const moveActionFocus = delta => {
  const controls = visibleActionButtons();
  if (!controls.length) return false;
  const current = controls.find(button => button.classList.contains("focused"));
  const currentIndex = Math.max(0, current ? controls.indexOf(current) : 0);
  const nextIndex = Math.max(0, Math.min(controls.length - 1, currentIndex + delta));
  return setFocusedActionButton(controls[nextIndex], { focus: true });
};

const performActionCommand = command => {
  if (!command) return false;
  const button = visibleActionButtons().find(control => control.dataset.command === command);
  if (!button) return false;
  setFocusedActionButton(button, { focus: true });
  button.click();
  return true;
};

const keepChromeVisibleFromKeyboard = () => {
  noteChromeActivity(true);
};

let fineSeekTimer = 0;
let fineSeekAccumulatedMs = 0;
let fineSeekDirection = null;
let fineSeekBasePosMs = null;
let partySeekTimer = 0;
const partySeekSettleMs = 300;

const finishPartySeek = () => {
  partySeekTimer = 0;
  isScrubbing = false;
  state.positionMs = scrubPositionMs;
  send("scrubFinish", scrubPositionMs);
  render();
};

const fineSeek = (isForward, stepMsOverride) => {
  triggerSeekbarOnlyOnSeek();
  const direction = isForward ? "forward" : "backward";
  const step = Math.max(500, Number(stepMsOverride) || Number(shortcutSteps.seekFineMs) || 1000);
  const stepMs = isForward ? step : -step;

  if (fineSeekDirection === direction && fineSeekBasePosMs !== null) {
    fineSeekAccumulatedMs += stepMs;
  } else {
    fineSeekDirection = direction;
    fineSeekAccumulatedMs = stepMs;
    fineSeekBasePosMs = Math.max(0, Number(state.positionMs) || 0);
  }

  const partySeek = Boolean(partySeekTimer || currentParty().synced);
  const durationMs = Math.max(0, Number(state.durationMs) || 0);
  const targetPosMs = Math.max(0, durationMs > 0 ? Math.min(durationMs, fineSeekBasePosMs + fineSeekAccumulatedMs) : fineSeekBasePosMs + fineSeekAccumulatedMs);

  state.positionMs = targetPosMs;
  showKeyboardSeekPreview(targetPosMs);
  markSeek(targetPosMs);
  setProgress(targetPosMs, durationMs);

  const deltaSec = Math.round(fineSeekAccumulatedMs / 1000);
  const sign = deltaSec > 0 ? "+" : "";
  showPlayerToast(`${sign}${deltaSec}s`);

  if (partySeek) {
    isScrubbing = true;
    scrubPositionMs = targetPosMs;
    send("scrubChange", targetPosMs);
    window.clearTimeout(partySeekTimer);
    partySeekTimer = window.setTimeout(finishPartySeek, partySeekSettleMs);
  } else {
    send(isForward ? "keyboardFineSeekForward" : "keyboardFineSeekBack", targetPosMs);
  }

  if (fineSeekTimer) {
    window.clearTimeout(fineSeekTimer);
  }
  fineSeekTimer = window.setTimeout(() => {
    fineSeekAccumulatedMs = 0;
    fineSeekDirection = null;
    fineSeekBasePosMs = null;
  }, 800);
};

// Keys and the mouse wheel both use the volume step from the Shortcuts settings.
const shortcutVolumeStepLevel = () =>
  Number(shortcutSteps.volumePercent) > 0 ? Number(shortcutSteps.volumePercent) / 100 : volumeStepLevel;

const sendKeyboardVolume = (delta, stepLevel = shortcutVolumeStepLevel()) => {
  const currentLevel = typeof state.volumeLevel === "number" && Number.isFinite(state.volumeLevel)
    ? state.volumeLevel
    : 1;
  if (delta > 0 && currentLevel >= maxVolumeLevel()) {
    showPlayerToast(volumeToastLabel(delta));
    return;
  }
  const adjustedLevel = currentLevel + (delta * stepLevel);
  const nextLevel = clampVolumeLevel(adjustedLevel);
  state.volumeLevel = nextLevel;
  if (nextLevel > 0) {
    preMuteVolumeLevel = nextLevel;
  }
  syncVolumeControl();
  showPlayerToast(volumeToastLabel(delta));
  send("volumeChange", nextLevel);
};

const setChromeVisibleFromKeyboard = (visible, { focusAction = false } = {}) => {
  if (playbackErrorText()) return false;
  const nextVisible = Boolean(visible);
  if (state.controlsVisible !== nextVisible) {
    state = { ...state, controlsVisible: nextVisible };
    renderChrome();
    send(nextVisible ? "toggleChrome" : "hideChrome", 0);
  }
  if (nextVisible) {
    keepChromeVisibleFromKeyboard();
    if (focusAction) {
      ensureActionFocus({ focus: true });
    }
  } else {
    clearChromeAutoHideTimer();
    focusShortcutRoot();
  }
  return true;
};

const toggleChrome = () => {
  if (playbackErrorText()) return;
  const nextControlsVisible = !state.controlsVisible;
  if (nextControlsVisible) {
    chromeAutoHideActivity += 1;
  } else {
    clearChromeAutoHideTimer();
  }
  state = { ...state, controlsVisible: nextControlsVisible };
  renderChrome();
  send("toggleChrome", 0);
};

const clearPressedButton = () => {
  if (!pressedButton) return;
  pressedButton.classList.remove("is-pressed");
  pressedButton = null;
};

const isChromeContextButton = target => Boolean(
  !hasOpenModal() &&
  target && target.closest &&
  target.closest("button") &&
  root.contains(target),
);

const finishChromeContextInteraction = event => {
  if (isChromeContextButton(document.activeElement)) {
    focusShortcutRoot();
  }
  isChromeFocusInside = isChromeInteractionTarget(document.activeElement);
  finishChromePointerInteraction(event);
};

document.addEventListener("pointerdown", event => {
  updatePointerCoordinates(event);
  if (event.button === 2 && isChromeContextButton(event.target)) {
    // A secondary click must not leave a toolbar button focused or pressed.
    event.preventDefault();
    finishChromeContextInteraction(event);
    return;
  }
  if (event.button === 3) {
    showCommandToast("seekBack");
    send("seekBack", 0);
    return;
  } else if (event.button === 4) {
    showCommandToast("seekForward");
    send("seekForward", 0);
    return;
  }
  const interactingWithChrome = isChromeInteractionTarget(event.target);
  if (interactingWithChrome) {
    isChromePointerDown = true;
    isChromePointerInside = true;
    noteChromeActivity(true);
  }
  if (!isTextEntryTarget(event.target) && !isInteractiveControlTarget(event.target)) {
    focusShortcutRoot();
    if (!interactingWithChrome) {
      noteChromeActivity(true);
    }
  }
  const button = event.target.closest("button");
  if (!button || button.disabled) return;
  clearPressedButton();
  pressedButton = button;
  button.classList.add("is-pressed");
}, true);

document.addEventListener("contextmenu", event => {
  // Capture cleanup before audio/subtitle shortcuts stop propagation.
  // Keyboard context menus retain their focused control.
  if (event.button === 2 && isChromeContextButton(event.target)) {
    finishChromeContextInteraction(event);
  }
}, true);

document.addEventListener("pointermove", event => {
  updatePointerCoordinates(event);
  const edgeOnly = isEdgeOnlyAutoHide();
  const atEdge = edgeOnly && isPointerInChromeEdge(event.clientY);
  noteCursorActivity(!edgeOnly || atEdge);
  const inside = isChromeInteractionTarget(event.target);
  updateChromePointerInside(inside);
  if (edgeOnly) {
    syncChromeEdgeHover(atEdge);
    if (inside && state.controlsVisible) noteChromeActivity();
    return;
  }
  if (isChromeEdgeHovered) {
    // Mode left edges-only (setting change or PiP) while hovering an edge.
    isChromeEdgeHovered = false;
    clearChromeEdgeLeaveTimer();
  }
  if (!state.controlsVisible) {
    state = { ...state, controlsVisible: true };
    renderChrome();
    noteChromeActivity(true);
  } else if (inside) {
    noteChromeActivity();
  }
}, true);

document.addEventListener("pointerup", finishChromePointerInteraction, true);
document.addEventListener("pointercancel", finishChromePointerInteraction, true);
document.addEventListener("dragend", clearPressedButton, true);
document.documentElement.addEventListener("pointerleave", () => {
  updateChromePointerInside(false);
  syncChromeEdgeHover(false);
  if (!state.isInPip) return;
  isPipPointerOutside = true;
  clearChromeAutoHideTimer();
  state = { ...state, controlsVisible: false };
  renderChrome();
  send("hideChrome", 0);
});
document.documentElement.addEventListener("pointerenter", () => {
  isPipPointerOutside = false;
  if (!state.isInPip) return;
  state = { ...state, controlsVisible: true };
  renderChrome();
  noteChromeActivity(true);
});
document.addEventListener("focusin", event => {
  isChromeFocusInside = isChromeInteractionTarget(event.target);
  const actionButton = event.target.closest && event.target.closest(".action-pill .action");
  if (actionButton) {
    setFocusedActionButton(actionButton, { focus: false });
  }
  if (isChromeFocusInside) {
    noteChromeActivity(true);
  }
}, true);
document.addEventListener("focusout", () => {
  window.setTimeout(() => {
    isChromeFocusInside = isChromeInteractionTarget(document.activeElement);
    noteChromeActivity(true);
  }, 0);
}, true);
window.addEventListener("blur", () => {
  isChromePointerInside = false;
  isChromePointerDown = false;
  isChromeFocusInside = false;
  clearPressedButton();
  syncChromeAutoHideTimer(isOpeningOverlayActive());
  clearSpeedBoostTimers();
  clearNextEpisodeCardDrag();
  releaseFilterRowPointerCaptures();
  if (isHoldSpeedActive || isSpaceBoosting || isSpeedBoosting) {
    suppressNextRootClick = true;
    stopSpeedBoost();
  }
});

const cycleAudioTrack = () => {
  const tracks = normalizeTracks(state.audioTracks);
  if (!tracks || tracks.length === 0) {
    showPlayerToast(toastLabel("toastNoAudioTracksLabel", "No audio tracks available"));
    return;
  }
  const currentIndex = tracks.findIndex(t => t.selected);
  const nextIndex = currentIndex >= 0 ? (currentIndex + 1) % tracks.length : 0;
  const nextTrack = tracks[nextIndex];
  send("selectAudioTrack", trackIdValue(nextTrack));
  const trackLabel = nextTrack.label || nextTrack.title || nextTrack.language || `Track ${nextIndex + 1}`;
  showPlayerToast(`${toastLabel("toastAudioLabel", "Audio")}: ${trackLabel}`);
};

const cycleSubtitleTrack = () => {
  const options = subtitleSelectionOptions();
  if (options && options.length > 0) {
    const currentIndex = options.findIndex(o => o.selected || (state.selectedSubtitleOptionId && o.id === String(state.selectedSubtitleOptionId)));
    if (currentIndex === -1) {
      const next = options[0];
      if (next.kind === "addon") {
        send("selectAddonSubtitle", next.index);
      } else {
        send("selectBuiltInSubtitleTrack", next.index);
      }
      showPlayerToast(`${toastLabel("toastSubtitlesLabel", "Subtitles")}: ${next.title || next.sourceLabel || next.languageKey || "Track 1"}`);
    } else if (currentIndex >= options.length - 1) {
      send("selectBuiltInSubtitleTrack", -1);
      showPlayerToast(`${toastLabel("toastSubtitlesLabel", "Subtitles")}: ${toastLabel("toastOffLabel", "Off")}`);
    } else {
      const next = options[currentIndex + 1];
      if (next.kind === "addon") {
        send("selectAddonSubtitle", next.index);
      } else {
        send("selectBuiltInSubtitleTrack", next.index);
      }
      showPlayerToast(`${toastLabel("toastSubtitlesLabel", "Subtitles")}: ${next.title || next.sourceLabel || next.languageKey || `Track ${currentIndex + 2}`}`);
    }
    return;
  }

  const tracks = normalizeTracks(state.subtitleTracks);
  if (tracks && tracks.length > 0) {
    const currentIndex = tracks.findIndex(t => t.selected);
    if (currentIndex === -1) {
      const next = tracks[0];
      send("selectBuiltInSubtitleTrack", next.index);
      showPlayerToast(`${toastLabel("toastSubtitlesLabel", "Subtitles")}: ${next.label || next.title || next.language || "Track 1"}`);
    } else if (currentIndex >= tracks.length - 1) {
      send("selectBuiltInSubtitleTrack", -1);
      showPlayerToast(`${toastLabel("toastSubtitlesLabel", "Subtitles")}: ${toastLabel("toastOffLabel", "Off")}`);
    } else {
      const next = tracks[currentIndex + 1];
      send("selectBuiltInSubtitleTrack", next.index);
      showPlayerToast(`${toastLabel("toastSubtitlesLabel", "Subtitles")}: ${next.label || next.title || next.language || `Track ${currentIndex + 2}`}`);
    }
    return;
  }

  showPlayerToast(toastLabel("toastNoSubtitlesLabel", "No subtitles available"));
};

document.querySelectorAll("[data-command]").forEach(button => {
  button.addEventListener("contextmenu", event => {
    const command = button.dataset.command;
    if (command === "audio") {
      event.preventDefault();
      event.stopPropagation();
      noteChromeActivity(true);
      cycleAudioTrack();
      return;
    }
    if (command === "subtitles") {
      event.preventDefault();
      event.stopPropagation();
      noteChromeActivity(true);
      cycleSubtitleTrack();
      return;
    }
    if (command === "resize") {
      event.preventDefault();
      event.stopPropagation();
      noteChromeActivity(true);
      queueSettingToast("resize");
      send("resize", 0);
      return;
    }
  });
  button.addEventListener("click", event => {
    event.stopPropagation();
    if (button.closest(".action-pill")) {
      setFocusedActionButton(button, { focus: false });
    }
    noteChromeActivity(true);
    const command = button.dataset.command;
    if (command === "toggle") {
      if (event.detail !== 0 && suppressNextPointerToggleClick) {
        suppressNextPointerToggleClick = false;
        return;
      }
      requestPlaybackState("setPlaybackState", true);
      return;
    }
    if (command === "showParentalGuide") {
      // Returning focus lets auto-hide resume after the pointer leaves the title.
      focusShortcutRoot();
      isChromeFocusInside = false;
      noteChromeActivity(true);
      if (button.getAttribute("aria-disabled") !== "true") send(command, 0);
      return;
    }
    if (command === "audio") {
      openPlayerModal("audio");
      return;
    }
    if (command === "subtitles") {
      openPlayerModal("subtitles");
      return;
    }
    if (command === "speed") {
      openPlayerModal("speed");
      return;
    }
    if (command === "resize") {
      // The button opens the picker; the R shortcut and right-click still cycle.
      openPlayerModal("aspect");
      return;
    }
    if (command === "quality") {
      if (hasHlsQualityOptions()) openPlayerModal("quality");
      return;
    }
    if (command === "party") {
      // The CodeineXO party button already has its handler in party.js.
      if (button.id === "codeinePartyButton") return;
      openPlayerModal("party");
      return;
    }
    if (command === "shaders") {
      openPlayerModal("shaders");
      return;
    }
    if (command === "eyeFilter") {
      openPlayerModal("eyeFilter");
      return;
    }
    if (command === "sources") {
      sourceFilterId = "";
      openPlayerModal("sources");
      send("sources", 0);
      return;
    }
    if (command === "episodes") {
      if (activeModal === "episodes") {
        closePlayerModal(true);
        return;
      }
      if (state.episodeStreamsVisible) {
        state.episodeStreamsVisible = false;
        episodeStreamFilterId = "";
        if (episodeListView && episodeStreamsView) {
          episodeListView.hidden = false;
          episodeStreamsView.hidden = true;
        }
        send("backToEpisodes", 0);
      }
      episodeStreamFilterId = "";
      openPlayerModal("episodes");
      send("episodes", 0);
      return;
    }
    if (command === "chapters") {
      openPlayerModal("chapters");
      return;
    }
    if (command === "submitIntro") {
      openPlayerModal("submitIntro");
      return;
    }
    if (command === "toggleFullscreen") {
      togglePlayerFullscreen();
      return;
    }
    if (command === "goToLive") {
      goToLive();
      return;
    }
    showCommandToast(command);
    send(command, 0);
  });
});

document.querySelectorAll(".parental-guide-trigger").forEach(button => {
  button.addEventListener("dblclick", event => event.stopPropagation());
  for (const type of ["keydown", "keyup"]) {
    button.addEventListener(type, event => {
      if (event.code === "Space" || event.key === "Enter") event.stopPropagation();
    });
  }
});

toggle.addEventListener("pointerdown", event => {
  if (!event.isPrimary || event.button !== 0) return;
  suppressNextPointerToggleClick = true;
  requestPlaybackState("setPlaybackState", true);
});

if (codeineToggle) {
  codeineToggle.addEventListener("pointerdown", event => {
    if (!event.isPrimary || event.button !== 0) return;
    suppressNextPointerToggleClick = true;
    requestPlaybackState("setPlaybackState", true);
  });
}

openingOverlay.addEventListener("click", event => {
  event.stopPropagation();
  if (!event.target.closest("button,input")) {
    toggleChrome();
  }
});

modalElements.forEach(modal => {
  modal.addEventListener("click", event => {
    event.stopPropagation();
    const isInsideDialog = Boolean(event.target.closest(".track-panel, .party-confirm"));
    if (!isInsideDialog) {
      closePlayerModal(true);
    }
  });
});

const changeSubtitleDelay = (delta, showToast = true) => {
  const currentDelay = Number(state.subtitleDelayMs) || 0;
  const nextDelay = Math.max(-60000, Math.min(60000, currentDelay + delta));
  state.subtitleDelayMs = nextDelay;
  if (subtitleDelayValue) {
    subtitleDelayValue.textContent = formatDelay(nextDelay);
  }
  if (showToast) {
    const label = state.subtitleDelayLabel || "Subtitle Delay";
    showPlayerToast(`${label} ${formatDelay(nextDelay)}`);
  }
  send("subtitleDelayDelta", delta);
};

subtitleDelayMinus.addEventListener("click", event => {
  event.stopPropagation();
  changeSubtitleDelay(-100, false);
});
subtitleDelayPlus.addEventListener("click", event => {
  event.stopPropagation();
  changeSubtitleDelay(100, false);
});
subtitleDelayReset.addEventListener("click", event => {
  event.stopPropagation();
  state.subtitleDelayMs = 0;
  if (subtitleDelayValue) {
    subtitleDelayValue.textContent = formatDelay(0);
  }
  send("subtitleDelayReset", 0);
});
autoSyncReload.addEventListener("click", event => {
  event.stopPropagation();
  send("subtitleAutoSyncReload", 0);
});
autoSyncCapture.addEventListener("click", event => {
  event.stopPropagation();
  send("subtitleAutoSyncCapture", 0);
});
customSubtitleStyleToggle.addEventListener("click", event => {
  event.stopPropagation();
  if (pendingCustomSubtitleStyling !== null) return;
  pendingCustomSubtitleStyling = !(state.customSubtitleStylingEnabled !== false);
  renderSubtitleStylePanel();
  send("subtitleCustomStyleToggle", 0);
  window.clearTimeout(pendingCustomSubtitleStylingTimer);
  pendingCustomSubtitleStylingTimer = window.setTimeout(() => {
    pendingCustomSubtitleStyling = null;
    renderSubtitleStylePanel();
  }, 1500);
});
fontSizeMinus.addEventListener("click", event => {
  event.stopPropagation();
  send("subtitleFontSizeDelta", -1);
});
fontSizePlus.addEventListener("click", event => {
  event.stopPropagation();
  send("subtitleFontSizeDelta", 1);
});
fontValue.addEventListener("click", event => { event.stopPropagation(); setFontPickerOpen(true); });
subtitleFontManager.addEventListener("click", event => { event.stopPropagation(); setFontPickerOpen(true); });
subtitleFontImport.addEventListener("click", event => { event.stopPropagation(); send("subtitleFontImport"); });
subtitleFontDone.addEventListener("click", event => { event.stopPropagation(); setFontPickerOpen(false); });
subtitleFontModal.addEventListener("click", event => { if (event.target === subtitleFontModal) setFontPickerOpen(false); });
if (fontMinus) {
  fontMinus.addEventListener("click", event => {
    event.stopPropagation();
    send("subtitleFontDelta", -1);
  });
}
if (fontPlus) {
  fontPlus.addEventListener("click", event => {
    event.stopPropagation();
    send("subtitleFontDelta", 1);
  });
}
if (outlineEffectMinus) {
  outlineEffectMinus.addEventListener("click", event => {
    event.stopPropagation();
    send("subtitleOutlineEffectDelta", -1);
  });
}
if (outlineEffectPlus) {
  outlineEffectPlus.addEventListener("click", event => {
    event.stopPropagation();
    send("subtitleOutlineEffectDelta", 1);
  });
}
if (outlineThicknessMinus) {
  outlineThicknessMinus.addEventListener("click", event => {
    event.stopPropagation();
    send("subtitleOutlineThicknessDelta", -1);
  });
}
if (outlineThicknessPlus) {
  outlineThicknessPlus.addEventListener("click", event => {
    event.stopPropagation();
    send("subtitleOutlineThicknessDelta", 1);
  });
}
boldToggle.addEventListener("click", event => {
  event.stopPropagation();
  send("subtitleBoldToggle", 0);
});
bottomOffsetMinus.addEventListener("click", event => {
  event.stopPropagation();
  send("subtitleBottomOffsetDelta", -5);
});
bottomOffsetPlus.addEventListener("click", event => {
  event.stopPropagation();
  send("subtitleBottomOffsetDelta", 5);
});
textOpacityMinus.addEventListener("click", event => {
  event.stopPropagation();
  const style = state.subtitleStyle || {};
  const next = Math.max(0, Math.round((parseArgb(style.textColor).alpha / 255) * 100) - 10);
  send("subtitleTextOpacity", next);
});
textOpacityPlus.addEventListener("click", event => {
  event.stopPropagation();
  const style = state.subtitleStyle || {};
  const next = Math.min(100, Math.round((parseArgb(style.textColor).alpha / 255) * 100) + 10);
  send("subtitleTextOpacity", next);
});
outlineOpacityMinus.addEventListener("click", event => {
  event.stopPropagation();
  const opacity = Math.round(parseArgb(subtitleEffectColor(state.subtitleStyle || {})).alpha / 255 * 100);
  send("subtitleOutlineOpacity", Math.max(0, opacity - 10));
});
outlineOpacityPlus.addEventListener("click", event => {
  event.stopPropagation();
  const opacity = Math.round(parseArgb(subtitleEffectColor(state.subtitleStyle || {})).alpha / 255 * 100);
  send("subtitleOutlineOpacity", Math.min(100, opacity + 10));
});
subtitleStyleReset.addEventListener("click", event => {
  event.stopPropagation();
  send("subtitleStyleReset", 0);
});

if (subtitleColorCustomToggle) {
  subtitleColorCustomToggle.addEventListener("click", event => {
    event.stopPropagation();
    subtitleTextColorPicker.hidden = !subtitleTextColorPicker.hidden;
  });
}
if (subtitleOutlineCustomToggle) {
  subtitleOutlineCustomToggle.addEventListener("click", event => {
    event.stopPropagation();
    subtitleOutlineColorPicker.hidden = !subtitleOutlineColorPicker.hidden;
  });
}

const resolveSliderHsv = (channel, saturationSlider, brightnessSlider) => {
  let saturation = Number(saturationSlider.value) / 100;
  let brightness = Number(brightnessSlider.value) / 100;
  // Hue has no visible effect on gray or black, and saturation has no visible
  // effect on black. Lift only the hidden HSV components when the user edits
  // those channels so the custom sliders work from default white/black too.
  if (channel === "hue") {
    if (saturation === 0) saturation = 1;
    if (brightness === 0) brightness = 1;
  } else if (channel === "saturation" && saturation > 0 && brightness === 0) {
    brightness = 1;
  }
  saturationSlider.value = String(Math.round(saturation * 100));
  brightnessSlider.value = String(Math.round(brightness * 100));
  return { saturation, brightness };
};

const updateTextColorFromSliders = channel => {
  const h = Number(subtitleTextHueSlider.value);
  const { saturation: s, brightness: v } = resolveSliderHsv(
    channel,
    subtitleTextSatSlider,
    subtitleTextBriSlider,
  );
  subtitleTextHueValue.textContent = `${h}°`;
  subtitleTextSatValue.textContent = `${Math.round(s * 100)}%`;
  subtitleTextBriValue.textContent = `${Math.round(v * 100)}%`;
  subtitleTextSatSlider.style.background = `linear-gradient(to right, #ffffff, hsl(${h}, 100%, 50%))`;
  subtitleTextBriSlider.style.background = `linear-gradient(to right, #000000, hsl(${h}, ${Math.round(s * 100)}%, 50%))`;
  const rgb = hsvToRgb(h, s, v);
  subtitleTextHexInput.value = toHex6(rgb.red, rgb.green, rgb.blue);
  send("subtitleTextColorRgb", rgb.rgbInt);
};

if (subtitleTextHueSlider) {
  subtitleTextHueSlider.addEventListener("input", () => updateTextColorFromSliders("hue"));
  subtitleTextSatSlider.addEventListener("input", () => updateTextColorFromSliders("saturation"));
  subtitleTextBriSlider.addEventListener("input", () => updateTextColorFromSliders("brightness"));
  subtitleTextHexInput.addEventListener("change", () => {
    const hex = subtitleTextHexInput.value.trim().replace("#", "");
    if (/^[0-9a-fA-F]{6}$/.test(hex)) {
      const rgbInt = parseInt(hex, 16);
      send("subtitleTextColorRgb", rgbInt);
    }
  });
}

const updateOutlineColorFromSliders = channel => {
  const h = Number(subtitleOutlineHueSlider.value);
  const { saturation: s, brightness: v } = resolveSliderHsv(
    channel,
    subtitleOutlineSatSlider,
    subtitleOutlineBriSlider,
  );
  subtitleOutlineHueValue.textContent = `${h}°`;
  subtitleOutlineSatValue.textContent = `${Math.round(s * 100)}%`;
  subtitleOutlineBriValue.textContent = `${Math.round(v * 100)}%`;
  subtitleOutlineSatSlider.style.background = `linear-gradient(to right, #ffffff, hsl(${h}, 100%, 50%))`;
  subtitleOutlineBriSlider.style.background = `linear-gradient(to right, #000000, hsl(${h}, ${Math.round(s * 100)}%, 50%))`;
  const rgb = hsvToRgb(h, s, v);
  subtitleOutlineHexInput.value = toHex6(rgb.red, rgb.green, rgb.blue);
  send("subtitleOutlineColorRgb", rgb.rgbInt);
};

if (subtitleOutlineHueSlider) {
  subtitleOutlineHueSlider.addEventListener("input", () => updateOutlineColorFromSliders("hue"));
  subtitleOutlineSatSlider.addEventListener("input", () => updateOutlineColorFromSliders("saturation"));
  subtitleOutlineBriSlider.addEventListener("input", () => updateOutlineColorFromSliders("brightness"));
  subtitleOutlineHexInput.addEventListener("change", () => {
    const hex = subtitleOutlineHexInput.value.trim().replace("#", "");
    if (/^[0-9a-fA-F]{6}$/.test(hex)) {
      const rgbInt = parseInt(hex, 16);
      send("subtitleOutlineColorRgb", rgbInt);
    }
  });
}

sourceReloadButton.addEventListener("click", event => {
  event.stopPropagation();
  send("reloadSources", 0);
});
sourceCloseButton.addEventListener("click", event => {
  event.stopPropagation();
  closePlayerModal();
});
[speedCloseButton, aspectCloseButton, qualityCloseButton, shaderCloseButton, audioCloseButton, subtitleCloseButton].forEach(btn => {
  if (btn) {
    btn.addEventListener("click", event => {
      event.stopPropagation();
      closePlayerModal();
    });
  }
});
if (subtitleTabSubtitlesBtn) {
  subtitleTabSubtitlesBtn.addEventListener("click", event => {
    event.stopPropagation();
    setSubtitleTab("subtitles");
  });
}
if (subtitleTabCustomizationBtn) {
  subtitleTabCustomizationBtn.addEventListener("click", event => {
    event.stopPropagation();
    setSubtitleTab("customization");
  });
}const handleSubtitleImportClick = event => {
  event.stopPropagation();
  send("importSubtitle", 0);
};
if (subtitleImportBtn) {
  subtitleImportBtn.addEventListener("click", handleSubtitleImportClick);
}
if (subtitleImportBtnOfficial) {
  subtitleImportBtnOfficial.addEventListener("click", handleSubtitleImportClick);
}
for (const event of ["wheel", "pointerdown", "keydown"]) {
  sourceList.addEventListener(event, () => { sourceScrollToCurrentPending = false; });
}
sourceList.addEventListener("scroll", () => {
  if (activeModal === "sources") {
    requestSourceVirtualRender();
  }
}, { passive: true });
chaptersCloseButton.addEventListener("click", event => {
  event.stopPropagation();
  closePlayerModal();
});

episodesCloseButton.addEventListener("click", event => {
  event.stopPropagation();
  closePlayerModal();
});
episodeStreamsCloseButton.addEventListener("click", event => {
  event.stopPropagation();
  closePlayerModal();
});
episodeBackButton.addEventListener("click", event => {
  event.stopPropagation();
  episodeStreamFilterId = "";
  currentEpisodeStreamItems = [];
  state.episodeStreamsVisible = false;
  if (episodeListView && episodeStreamsView) {
    episodeListView.hidden = false;
    episodeStreamsView.hidden = true;
  }
  renderEpisodeList();
  send("backToEpisodes", 0);
});
episodeReloadButton.addEventListener("click", event => {
  event.stopPropagation();
  currentEpisodeStreamItems = [];
  send("reloadEpisodeStreams", 0);
});

[seasonFilterList, sourceFilterList, episodeStreamFilterList, subtitleTabFilter].filter(Boolean).forEach(enableHorizontalDragScroll);

const updateSubmitSegment = segment => {
  submitIntroDraft.segmentType = segment;
  submitIntroDraft.status = "";
  renderSubmitIntroModal();
};

[segmentIntroButton, segmentRecapButton, segmentOutroButton].forEach(button => {
  button.addEventListener("click", event => {
    event.stopPropagation();
    updateSubmitSegment(button.dataset.segment || "intro");
  });
});

const currentTimeText = () => formatTime(isScrubbing ? scrubPositionMs : state.positionMs);

captureStartButton.addEventListener("click", event => {
  event.stopPropagation();
  submitIntroDraft.startTime = currentTimeText();
  submitIntroDraft.status = "";
  renderSubmitIntroModal();
});
captureEndButton.addEventListener("click", event => {
  event.stopPropagation();
  submitIntroDraft.endTime = currentTimeText();
  submitIntroDraft.status = "";
  renderSubmitIntroModal();
});

submitIntroStartInput.addEventListener("input", () => {
  submitIntroDraft.startTime = submitIntroStartInput.value;
});

submitIntroEndInput.addEventListener("input", () => {
  submitIntroDraft.endTime = submitIntroEndInput.value;
});

submitIntroCloseButton.addEventListener("click", event => {
  event.stopPropagation();
  closePlayerModal();
});
submitIntroCancelButton.addEventListener("click", event => {
  event.stopPropagation();
  closePlayerModal();
});

const parseIntroTime = raw => {
  const value = String(raw || "").trim();
  if (!value) return null;
  const separator = value.includes(":") ? ":" : (value.includes(".") ? "." : "");
  if (separator) {
    const parts = value.split(separator);
    if (parts.length !== 2) return null;
    const minutes = Number(parts[0]);
    const seconds = Number(parts[1]);
    if (!Number.isFinite(minutes) || !Number.isFinite(seconds) || seconds < 0 || seconds >= 60) return null;
    return minutes * 60 + seconds;
  }
  const seconds = Number(value);
  return Number.isFinite(seconds) && seconds >= 0 ? seconds : null;
};

submitIntroSubmitButton.addEventListener("click", event => {
  event.stopPropagation();
  submitIntroDraft.startTime = submitIntroStartInput.value;
  submitIntroDraft.endTime = submitIntroEndInput.value;
  const start = parseIntroTime(submitIntroDraft.startTime);
  const end = parseIntroTime(submitIntroDraft.endTime);
  if (start == null || end == null || end <= start) {
    submitIntroDraft.status = "Check the start and end times.";
    renderSubmitIntroModal();
    return;
  }
  const segmentIndex = submitIntroDraft.segmentType === "recap" ? 1 : (submitIntroDraft.segmentType === "outro" ? 2 : 0);
  submitIntroDraft.status = "";
  send("submitIntroSegment", segmentIndex);
  send("submitIntroStart", start);
  send("submitIntroEnd", end);
  send("submitIntroCommit", 0);
});

const cancelP2pConsent = () => {
  send("cancelP2pForPlayerControls", 0);
  closePlayerModal();
};

p2pConsentCloseButton.addEventListener("click", event => {
  event.stopPropagation();
  cancelP2pConsent();
});
p2pConsentCancelButton.addEventListener("click", event => {
  event.stopPropagation();
  cancelP2pConsent();
});
p2pConsentEnableButton.addEventListener("click", event => {
  event.stopPropagation();
  send("enableP2pForPlayerControls", 0);
});

skipPrompt.addEventListener("click", event => {
  event.stopPropagation();
  markSeek(state.skipPromptEndMs);
  send("skipInterval", 0);
  skipPromptClickedKey = skipPromptKey;
  renderNativePlaybackPrompts();
});

let nextEpisodeCardStartRight =
  Number(getComputedStyle(nextEpisodeCard).getPropertyValue("--hp").replace(/[^0-9.-]/g, ''));
let nextEpisodeCardStartX = null;
let nextEpisodeCardPointerId = null;
let nextEpisodeCardDragging = false;

// Card actions run on pointerup (swipe-to-dismiss); keep its click from reaching the player surface.
nextEpisodeCard.addEventListener("click", event => event.stopPropagation());

nextEpisodeCard.addEventListener("pointerdown", event => {
  if (event.button == 0) nextEpisodeCardStartX = event.screenX;
});

nextEpisodeCard.addEventListener("pointermove", event => {
  if (nextEpisodeCardStartX) {
    const dx = event.screenX - nextEpisodeCardStartX;
    if (dx > 8) {
      if (!nextEpisodeCardDragging) {
        nextEpisodeCardDragging = true;
        nextEpisodeCard.setPointerCapture(event.pointerId);
        nextEpisodeCardPointerId = event.pointerId;
      }
      if (nextEpisodeCard.hasPointerCapture(event.pointerId)) {
        nextEpisodeCard.style.right = `${Number(nextEpisodeCardStartRight - dx)}px`;
      }
    }
  }
});

let seekrCues = [];
let seekrLoadedVttUrl = "";
let seekrExpiryReported = false;
const seekrProbedSheets = new Map();
let seekrContentKey = "";
let seekrRequestGeneration = 0;
let seekHoverPositionMs = null;
let seekHoverClientX = null;
let seekHoverContentKey = "";
let seekPointerPositionMs = null;
let seekPointerClientX = null;
let seekPointerDownX = null;
let seekDragActive = false;
let seekKeyboardPositionMs = null;
let seekKeyboardTimer = 0;

function seekHoverSourceKey() {
  return JSON.stringify([
    state.playerUiMode, state.title, state.episodeText, state.streamTitle, state.providerName,
    state.seekrImdbId, state.seekrTmdbId, state.seekrSeason, state.seekrEpisode, state.chapters,
  ]);
}

function clearSeekPreviewInteraction() {
  resetSeekPreviewPlaceholder();
  frozenSeekTimePositionMs = null;
  window.clearTimeout(seekKeyboardTimer);
  seekKeyboardTimer = 0;
  seekKeyboardPositionMs = null;
  seekPointerPositionMs = null;
  seekPointerClientX = null;
  seekPointerDownX = null;
  seekDragActive = false;
  updateChapterSegmentHover(null);
  hideSeekrPreview();
  seekFeedback.classList.remove("visible");
  seekFeedback.setAttribute("aria-hidden", "true");
}

function activeSeekPreview() {
  if (seekDragActive) return { positionMs: scrubPositionMs, clientX: null, trigger: "dragging" };
  if (seekKeyboardPositionMs !== null) return { positionMs: seekKeyboardPositionMs, clientX: null, trigger: "keyboard" };
  if (seekPointerPositionMs !== null) return { positionMs: seekPointerPositionMs, clientX: seekPointerClientX, trigger: "hovering" };
  return null;
}

function seekPreviewTriggerEnabled(trigger) {
  return Boolean(state.seekPreviewEnabled) && state[{
    dragging: "seekPreviewWhileDragging",
    hovering: "seekPreviewWhileHovering",
    keyboard: "seekPreviewWhileKeyboardSeeking",
  }[trigger]] !== false;
}

function refreshSeekHover() {
  if (seekHoverContentKey && (seekHoverContentKey !== seekHoverSourceKey() || state.isInPip || (state.controlsVisible === false && (seekDragActive || seekPointerPositionMs !== null)))) {
    clearSeekPreviewInteraction();
    return;
  }
  const mousePositionMs = seekDragActive ? scrubPositionMs : seekPointerPositionMs;
  const showFeedback = mousePositionMs !== null && state.durationMs > 0;
  // Keep both labels intact during the container's fade-out.
  if (showFeedback) {
    const chapters = Array.isArray(state.chapters) ? state.chapters : [];
    const chapterIndex = currentChapterIndex(chapters, mousePositionMs);
    setText(seekChapterLabel, chapterIndex >= 0 ? chapters[chapterIndex].title : "");
    seekPreviewPill.textContent = formatSeekTimeLabel(mousePositionMs);
  }
  updateChapterSegmentHover(showFeedback ? mousePositionMs : null);
  seekFeedback.classList.toggle("visible", showFeedback);
  seekFeedback.setAttribute("aria-hidden", String(!showFeedback));
  if (showFeedback) positionSeekFeedback(mousePositionMs, seekDragActive ? null : seekPointerClientX);
  const preview = activeSeekPreview();
  if (!preview) { resetSeekPreviewPlaceholder(); hideSeekrPreview(); return; }
  updateSeekrPreview(preview.positionMs, preview.clientX, preview.trigger);
}

function showKeyboardSeekPreview(positionMs) {
  seekHoverContentKey = seekHoverSourceKey();
  seekKeyboardPositionMs = positionMs;
  window.clearTimeout(seekKeyboardTimer);
  seekKeyboardTimer = window.setTimeout(() => {
    seekKeyboardTimer = 0;
    seekKeyboardPositionMs = null;
    refreshSeekHover();
  }, 1500);
  refreshSeekHover();
}

function seekPreviewCount(value) {
  return [1, 3, 5].includes(value) ? value : 5;
}

function seekPreviewSizeFactor(value) {
  return [75, 100, 125].includes(value) ? value / 100 : 1;
}

// The size setting scales the whole strip; a strip wider than the window still shrinks to fit.
function seekPreviewGeometry(count, tileWidth, viewportWidth, targetX, sizeFactor = 1) {
  const unscaledWidth = count * tileWidth + (count - 1) * 8 + tileWidth * 0.08;
  const scale = Math.min(sizeFactor, Math.max(0, viewportWidth - 32) / unscaledWidth);
  const width = unscaledWidth * scale;
  const center = Math.max(16 + width / 2, Math.min(viewportWidth - 16 - width / 2, targetX));
  return { scale, width, center };
}

// Rects and clientX are in zoomed viewport pixels, but style offsets are layout pixels that the player UI
// zoom scales again. Divide viewport distances by this before writing them to style.
function playerZoomRatio(rootRect = root.getBoundingClientRect()) {
  return root.offsetWidth > 0 && rootRect.width > 0 ? rootRect.width / root.offsetWidth : 1;
}

// Use one clamped center for the thumbnail strip and its caption, including text-only hover.
// previewWidth is in layout pixels; returns the center in viewport pixels.
function positionSeekFeedback(positionMs, clientX, previewWidth = 0) {
  const rootRect = root.getBoundingClientRect();
  const ratio = playerZoomRatio(rootRect);
  const timelineRect = seek.getBoundingClientRect();
  const fraction = state.durationMs > 0 ? Math.max(0, Math.min(1, positionMs / state.durationMs)) : 0;
  const targetX = clientX != null ? clientX : timelineRect.left + fraction * timelineRect.width;
  const groupWidth = Math.max(seekFeedback.getBoundingClientRect().width, previewWidth * ratio);
  const edge = 16 * ratio;
  const center = Math.max(rootRect.left + edge + groupWidth / 2,
    Math.min(rootRect.right - edge - groupWidth / 2, targetX));
  seekFeedback.style.left = ((center - rootRect.left) / ratio) + "px";
  seekFeedback.style.bottom = ((rootRect.bottom - timelineRect.top) / ratio + 12) + "px";
  return center;
}

function parseSeekrVtt(vttText, baseUrl) {
  const cues = [];
  const lines = vttText.split(/\r?\n/);
  let i = 0;
  const timeRegex = /(?:(\d{1,2}):)?(\d{2}):(\d{2})(?:\.(\d{3}))?\s*-->\s*(?:(\d{1,2}):)?(\d{2}):(\d{2})(?:\.(\d{3}))?/;
  const xywhRegex = /#xywh=(\d+),(\d+),(\d+),(\d+)/;

  while (i < lines.length) {
    const line = lines[i].trim();
    const timeMatch = line.match(timeRegex);
    if (timeMatch) {
      const parseMs = (h, m, s, ms) => {
        const hours = h ? parseInt(h, 10) : 0;
        const mins = parseInt(m, 10);
        const secs = parseInt(s, 10);
        const millis = ms ? parseInt(ms, 10) : 0;
        return (hours * 3600 + mins * 60 + secs) * 1000 + millis;
      };
      const startMs = parseMs(timeMatch[1], timeMatch[2], timeMatch[3], timeMatch[4]);
      const endMs = parseMs(timeMatch[5], timeMatch[6], timeMatch[7], timeMatch[8]);
      i++;
      while (i < lines.length && lines[i].trim() === "") i++;
      if (i < lines.length) {
        const urlLine = lines[i].trim();
        const xywhMatch = urlLine.match(xywhRegex);
        if (xywhMatch) {
          let sheetUrl = urlLine.substring(0, xywhMatch.index);
          if (baseUrl && sheetUrl && !sheetUrl.startsWith("http://") && !sheetUrl.startsWith("https://")) {
            try {
              sheetUrl = new URL(sheetUrl, baseUrl).href;
            } catch (_) {}
          }
          cues.push({
            startMs,
            endMs,
            sheetUrl,
            x: parseInt(xywhMatch[1], 10),
            y: parseInt(xywhMatch[2], 10),
            w: parseInt(xywhMatch[3], 10),
            h: parseInt(xywhMatch[4], 10)
          });
        }
      }
    }
    i++;
  }
  return cues;
}

function findSeekrCueIndex(cues, positionMs) {
  if (!cues || cues.length === 0) return -1;
  let low = 0;
  let high = cues.length - 1;
  while (low <= high) {
    const mid = (low + high) >>> 1;
    const cue = cues[mid];
    if (positionMs < cue.startMs) {
      high = mid - 1;
    } else if (positionMs >= cue.endMs) {
      low = mid + 1;
    } else {
      return mid;
    }
  }
  return Math.min(Math.max(0, low), cues.length - 1);
}

function resetSeekrState() {
  seekrRequestGeneration++;
  seekrCues = [];
  seekrLoadedVttUrl = "";
  seekrProbedSheets.clear();
  seekrExpiryReported = false;
}

function syncSeekrPreviews() {
  if (!state.seekPreviewEnabled) {
    resetSeekrState();
    window.clearTimeout(seekKeyboardTimer);
    seekKeyboardPositionMs = null;
    refreshSeekHover();
    return;
  }

  const newContentKey = `${state.seekrImdbId || ''}:${state.seekrTmdbId || 0}:${state.seekrSeason || 0}:${state.seekrEpisode || 0}`;
  if (newContentKey !== seekrContentKey) {
    clearSeekPreviewInteraction();
    seekrContentKey = newContentKey;
    resetSeekrState();
  }

  // Kotlin owns the /sprites lookup (and the API key); this only renders its VTT.
  const vttUrl = state.seekPreviewVttUrl || "";
  if (!vttUrl) {
    if (seekrLoadedVttUrl) {
      resetSeekrState();
      refreshSeekHover();
    }
    return;
  }
  if (vttUrl === seekrLoadedVttUrl) return;

  // A refreshed URL keeps the current cues on screen until the new VTT parses.
  const generation = ++seekrRequestGeneration;
  seekrLoadedVttUrl = vttUrl;
  fetch(vttUrl)
    .then(res => res.ok ? res.text() : Promise.reject(new Error(String(res.status))))
    .then(text => {
      if (generation !== seekrRequestGeneration) return;
      seekrCues = parseSeekrVtt(text, vttUrl);
      seekrProbedSheets.clear();
      seekrExpiryReported = false;
      refreshSeekHover();
    })
    .catch(() => {
      if (generation === seekrRequestGeneration) reportSeekrExpired();
    });
}

function reportSeekrExpired() {
  if (seekrExpiryReported) return;
  seekrExpiryReported = true;
  send("seekPreviewExpired", 0);
}

/**
 * Loads each signed sheet once into a held Image: it warms the cache the CSS tile backgrounds read from, and
 * reports failures (CSS backgrounds fail silently) so an expired URL (403) triggers a fresh lookup.
 */
function probeSeekrSheet(sheetUrl) {
  if (!sheetUrl || seekrProbedSheets.has(sheetUrl)) return;
  const vttUrl = seekrLoadedVttUrl;
  const probe = new Image();
  probe.onerror = () => {
    if (vttUrl === seekrLoadedVttUrl) reportSeekrExpired();
  };
  // Swaps the tile's shimmer for the sheet once it is ready.
  probe.onload = () => {
    if (vttUrl === seekrLoadedVttUrl && activeSeekPreview()) refreshSeekHover();
  };
  seekrProbedSheets.set(sheetUrl, probe);
  probe.src = sheetUrl;
}

function seekrSheetLoaded(sheetUrl) {
  probeSeekrSheet(sheetUrl);
  const probe = seekrProbedSheets.get(sheetUrl);
  return Boolean(probe && probe.complete && probe.naturalWidth > 0);
}

/** Preloads the sheet under the cursor and the nearest different sheets on either side. */
function preloadSeekrSheetsAround(index) {
  const center = seekrCues[index] && seekrCues[index].sheetUrl;
  if (!center) return;
  probeSeekrSheet(center);
  for (let i = index + 1; i < seekrCues.length; i++) {
    if (seekrCues[i].sheetUrl !== center) { probeSeekrSheet(seekrCues[i].sheetUrl); break; }
  }
  for (let i = index - 1; i >= 0; i--) {
    if (seekrCues[i].sheetUrl !== center) { probeSeekrSheet(seekrCues[i].sheetUrl); break; }
  }
}

function updateSeekrPreview(positionMs, clientX, trigger = "hovering") {
  if (!codeineSeekPreview || state.isInPip) {
    hideSeekrPreview();
    return;
  }

  const thumbfast = state.seekPreviewSource === "thumbfast";
  const triggerEnabled = seekPreviewTriggerEnabled(trigger);
  if (thumbfast && triggerEnabled) requestThumbfastFrame(positionMs);
  const frame = thumbfast && triggerEnabled ? currentThumbfastFrame() : null;
  const centerIdx = thumbfast ? (frame ? 0 : -1)
    : triggerEnabled ? findSeekrCueIndex(seekrCues, positionMs) : -1;
  const centerCue = thumbfast || centerIdx < 0 ? null : seekrCues[centerIdx];
  // Nothing to draw yet for the hovered time, but a frame is on its way: show the skeleton tile at once.
  const awaiting = triggerEnabled && (thumbfast ? !frame
    : centerIdx < 0 ? seekrPreviewPending() : !seekrSheetLoaded(centerCue.sheetUrl));
  const placeholder = awaiting && !seekPreviewPlaceholderExpired();
  if (!awaiting) resetSeekPreviewPlaceholder();
  const hasPreview = (centerIdx >= 0 && !awaiting) || placeholder;
  setVisible(seekFilmstripCarousel, hasPreview);
  if (!hasPreview) {
    hideSeekrPreview();
    return;
  }
  seekHoverPositionMs = positionMs;
  seekHoverClientX = clientX;
  seekHoverContentKey = seekHoverSourceKey();

  if (centerCue) preloadSeekrSheetsAround(centerIdx);
  const tileWidth = thumbfast ? THUMBFAST_TILE_WIDTH : (centerCue && centerCue.w) || (seekrCues[0] && seekrCues[0].w) || 144;
  const tileHeight = frame ? Math.round(THUMBFAST_TILE_WIDTH * frame.h / frame.w)
    : centerCue && centerCue.h ? centerCue.h : Math.round(tileWidth / seekPreviewVideoAspect());

  // Thumbfast decodes one frame per hovered time, so it always shows a single tile.
  const count = thumbfast ? 1 : seekPreviewCount(state.seekPreviewThumbnailCount);
  const sideFrames = (count - 1) / 2;
  const timelineRect = seek.getBoundingClientRect();
  const rootRect = root.getBoundingClientRect();
  const ratio = playerZoomRatio(rootRect);
  const windowWidth = rootRect.width / ratio;
  const fraction = state.durationMs > 0 ? Math.max(0, Math.min(1, positionMs / state.durationMs)) : 0;
  const targetX = clientX != null ? clientX : timelineRect.left + fraction * timelineRect.width;
  // Geometry is in layout pixels, like the tile sizes it scales.
  const geometry = seekPreviewGeometry(count, tileWidth, windowWidth, (targetX - rootRect.left) / ratio,
    seekPreviewSizeFactor(state.seekPreviewSizePercent));
  if (seekFilmstripCarousel) seekFilmstripCarousel.style.gap = (8 * geometry.scale) + "px";

  for (let index = 0; index < previewTiles.length; index++) {
    const tileEl = previewTiles[index];
    const offset = index - 2;
    const selected = Math.abs(offset) <= sideFrames;
    const cue = !selected ? null
      : frame ? { sheetUrl: frame.url, x: 0, y: 0 } : centerCue ? seekrCues[centerIdx + offset] : null;
    // Without cues yet every slot of the strip is a skeleton; with cues, a slot past either end stays empty.
    const loading = selected && (cue ? !thumbfast && !seekrSheetLoaded(cue.sheetUrl) : !centerCue && placeholder);
    tileEl.classList.toggle("loading", loading);
    tileEl.style.display = selected ? "block" : "none";
    tileEl.style.visibility = cue || loading ? "visible" : "hidden";
    if (!cue) tileEl.style.backgroundImage = "none";
    tileEl.style.width = tileWidth + "px";
    tileEl.style.height = tileHeight + "px";
    tileEl.style.zoom = String(geometry.scale);
    if (cue) {
      tileEl.style.backgroundImage = 'url("' + cue.sheetUrl + '")';
      tileEl.style.backgroundPosition = '-' + cue.x + 'px -' + cue.y + 'px';
      tileEl.style.backgroundSize = thumbfast ? "100% 100%" : "";
    }
  }
  const parentRect = codeineSeekPreview.offsetParent
    ? codeineSeekPreview.offsetParent.getBoundingClientRect() : { left: 0 };
  const showFeedback = seekFeedback.classList.contains("visible");
  const center = showFeedback ? positionSeekFeedback(positionMs, clientX, geometry.width)
    : geometry.center * ratio + rootRect.left;
  codeineSeekPreview.style.left = ((center - parentRect.left) / ratio) + "px";
  const parentBottom = codeineSeekPreview.offsetParent
    ? codeineSeekPreview.offsetParent.getBoundingClientRect().bottom : window.innerHeight;
  const captionHeight = showFeedback ? seekFeedback.getBoundingClientRect().height : 0;
  codeineSeekPreview.style.bottom = ((parentBottom - timelineRect.top + captionHeight) / ratio + 20 + tileHeight * geometry.scale * 0.04) + "px";

  codeineSeekPreview.classList.add("visible");
}

// Skeleton placeholder: shown while the hovered time has no frame yet, given up after a while so a source
// that never answers does not leave a shimmer up for good. The next hover interaction tries again.
const SEEK_PREVIEW_PLACEHOLDER_TIMEOUT_MS = 8000;
let seekPreviewPlaceholderSince = 0;
let seekPreviewPlaceholderTimer = 0;

function resetSeekPreviewPlaceholder() {
  seekPreviewPlaceholderSince = 0;
  window.clearTimeout(seekPreviewPlaceholderTimer);
  seekPreviewPlaceholderTimer = 0;
}

function seekPreviewPlaceholderExpired() {
  if (!seekPreviewPlaceholderSince) {
    seekPreviewPlaceholderSince = performance.now();
    seekPreviewPlaceholderTimer = window.setTimeout(() => {
      seekPreviewPlaceholderTimer = 0;
      if (activeSeekPreview()) refreshSeekHover();
    }, SEEK_PREVIEW_PLACEHOLDER_TIMEOUT_MS + 20);
  }
  return performance.now() - seekPreviewPlaceholderSince >= SEEK_PREVIEW_PLACEHOLDER_TIMEOUT_MS;
}

// Seekr has no cues yet but the lookup or the VTT download is still running.
function seekrPreviewPending() {
  return Boolean(state.seekPreviewLookupPending) || (Boolean(seekrLoadedVttUrl) && seekrCues.length === 0);
}

// The playing video's display aspect, so the skeleton has the frame's shape before a frame exists.
function seekPreviewVideoAspect() {
  const width = Number(state.videoWidth) || 0;
  const height = Number(state.videoHeight) || 0;
  return width > 0 && height > 0 ? Math.max(0.5, Math.min(4, width / height)) : 16 / 9;
}

// Thumbfast: the bridge decodes the hovered time on a second mpv instance and calls window.thumbfastFrame.
// Only the newest request matters; the last frame stays up until the next one lands, as in thumbfast.
const THUMBFAST_TILE_WIDTH = 224;
let thumbfastFrameData = null;
let thumbfastRequestedMs = null;
let thumbfastRequestKey = "";
// Which time the tile shows, and whether that frame is final.
let thumbfastShownMs = null;
let thumbfastShownFinal = false;
let thumbfastLastRawMs = null;
let thumbfastLastMoveAt = 0;
// The cursor counts as still moving while the hovered time changed this recently. Pointer moves arrive
// every 8-16 ms, so a stop is seen quickly.
const THUMBFAST_MOVING_MS = 100;
// At rest, a shown frame this close to the hovered time stays up until its exact frame replaces it.
const THUMBFAST_KEEP_NEARBY_MS = 10000;
// Decoded frames by whole second, newest last, so going back over hovered times needs no network.
// About 50 KB each as data URLs.
const THUMBFAST_CACHE_LIMIT = 100;
const thumbfastFrameCache = new Map();
// The bridge opens the stream ahead of the first hover once the player has been ready this long; the short wait
// keeps the open from competing with the main player's first buffering.
const THUMBFAST_PREWARM_AFTER_MS = 1000;
let thumbfastPrewarmKey = "";
let thumbfastPlayingSince = 0;

function syncThumbfastRequestKey() {
  const key = seekHoverSourceKey();
  if (key === thumbfastRequestKey) return;
  thumbfastRequestKey = key;
  thumbfastFrameData = null;
  thumbfastRequestedMs = null;
  thumbfastShownMs = null;
  thumbfastShownFinal = false;
  thumbfastFrameCache.clear();
}

function showThumbfastFrame(ms, frame) {
  thumbfastFrameData = { url: frame.url, w: frame.w, h: frame.h, key: thumbfastRequestKey };
  thumbfastShownMs = ms;
  thumbfastShownFinal = Boolean(frame.final);
}

function requestThumbfastFrame(positionMs) {
  syncThumbfastRequestKey();
  if (positionMs !== thumbfastLastRawMs) {
    thumbfastLastRawMs = positionMs;
    thumbfastLastMoveAt = performance.now();
  }
  // Whole seconds: keyframe seeks land on the same frame for nearby times anyway.
  const ms = Math.max(0, Math.round(positionMs / 1000) * 1000);
  if (ms === thumbfastRequestedMs) return;
  thumbfastRequestedMs = ms;
  const cached = thumbfastFrameCache.get(ms);
  if (cached) {
    thumbfastFrameCache.delete(ms);
    thumbfastFrameCache.set(ms, cached);
    showThumbfastFrame(ms, cached);
    // A keyframe-only frame still gets its exact pass.
    if (cached.final) return;
  }
  send("thumbfastRequest", ms);
}

// Paused counts too: a stream that starts paused would otherwise open only on the first hover.
function maybePrewarmThumbfast(isLoading) {
  if (!state.seekPreviewEnabled || state.seekPreviewSource !== "thumbfast" || isLoading ||
      !(state.durationMs > 0) || state.isInPip) {
    thumbfastPlayingSince = 0;
    return;
  }
  const key = seekHoverSourceKey();
  if (key === thumbfastPrewarmKey) return;
  const now = performance.now();
  if (!thumbfastPlayingSince) thumbfastPlayingSince = now;
  if (now - thumbfastPlayingSince < THUMBFAST_PREWARM_AFTER_MS) return;
  thumbfastPrewarmKey = key;
  send("thumbfastPrewarm", Math.max(0, state.positionMs));
}

function currentThumbfastFrame() {
  return thumbfastFrameData && thumbfastFrameData.key === seekHoverSourceKey() ? thumbfastFrameData : null;
}

window.thumbfastFrame = (positionMs, url, width, height, final) => {
  if (!url || !(width > 0) || !(height > 0)) return;
  // Cached under the current request key; the next request clears it if the source changed.
  const previous = thumbfastFrameCache.get(positionMs);
  if (!previous || !previous.final || final) {
    thumbfastFrameCache.delete(positionMs);
    thumbfastFrameCache.set(positionMs, { url, w: width, h: height, final: Boolean(final) });
    if (thumbfastFrameCache.size > THUMBFAST_CACHE_LIMIT) {
      thumbfastFrameCache.delete(thumbfastFrameCache.keys().next().value);
    }
  }
  if (positionMs !== thumbfastRequestedMs) {
    // A frame for a time the cursor passed is the live preview only while it still moves and nothing for the
    // hovered time is up yet; once it has come to rest, a late one would flash a time no longer hovered.
    if (thumbfastShownMs === thumbfastRequestedMs) return;
    if (performance.now() - thumbfastLastMoveAt > THUMBFAST_MOVING_MS) return;
  } else if (!final) {
    // Never step back from the exact frame to a keyframe one for the same time.
    if (thumbfastShownMs === positionMs && thumbfastShownFinal) return;
    // At rest, the keyframe frame can be seconds early and the exact one follows: keep a nearby frame already up
    // instead of flashing it. A first hover, or one far from what is shown, still gets it at once.
    const moving = performance.now() - thumbfastLastMoveAt <= THUMBFAST_MOVING_MS;
    if (!moving && thumbfastShownMs !== null && thumbfastShownMs !== positionMs &&
        Math.abs(thumbfastShownMs - positionMs) <= THUMBFAST_KEEP_NEARBY_MS) return;
  }
  showThumbfastFrame(positionMs, { url, w: width, h: height, final });
  if (state.seekPreviewSource === "thumbfast" && activeSeekPreview()) refreshSeekHover();
};

function hideSeekrPreview() {
  seekHoverPositionMs = null;
  seekHoverClientX = null;
  if (codeineSeekPreview) {
    codeineSeekPreview.classList.remove("visible");
  }
}

const syncClockTooltip = () => {
  if (!torrentStatsClock) return;
  setAttr(torrentStatsClock, "data-tooltip", chromeAutoHidePinned ? "Allow controls to hide" : "Keep controls visible");
};

if (torrentStatsClock) {
  syncClockTooltip();
  torrentStatsClock.addEventListener("click", event => {
    event.stopPropagation();
    chromeAutoHidePinned = !chromeAutoHidePinned;
    syncClockTooltip();
    noteChromeActivity(true);
  });
}

const checkNextEpisodeCardClickType = (event) => {
  let dismissed = false;
  if (nextEpisodeCardDragging) {
    const nextEpisodeCardRight =
      Number(getComputedStyle(nextEpisodeCard).right.replace(/[^0-9.]/g, ''));
    if (nextEpisodeCardRight > nextEpisodeCardStartRight) {
      dismissed = true;
      send("dismissNextEpisode", 0);
    }
  } else if (event && event.button == 0 && state.nextEpisodeExitLabel && event.target.closest("#nextEpisodeExit")) {
    send("exitStillWatching", 0);
  } else if (event && event.button == 0 && state.nextEpisodePlayable) {
    noteChromeActivity(true);
    send("playNextEpisode", 0);
  }
  clearNextEpisodeCardDrag(event, dismissed);
};

const clearNextEpisodeCardDrag = (event = null, dismissed = false) => {
  if (event || nextEpisodeCardDragging) {
    if (nextEpisodeCard.hasPointerCapture(nextEpisodeCardPointerId)) {
      nextEpisodeCard.releasePointerCapture(nextEpisodeCardPointerId);
    }
    nextEpisodeCardStartRight =
      Number(getComputedStyle(nextEpisodeCard).getPropertyValue("--hp").replace(/[^0-9.-]/g, ''));
    if (dismissed) {
      nextEpisodeCard.classList.toggle("dismissed", true);
      window.setTimeout(resetDismissedNextEpisodeCard, 320);
    } else {
      nextEpisodeCard.style.right = `${nextEpisodeCardStartRight}px`;
    }
    nextEpisodeCardStartX = null;
    nextEpisodeCardPointerId = null;
    nextEpisodeCardDragging = false;
  }
};

const resetDismissedNextEpisodeCard = () => {
  nextEpisodeCard.classList.toggle("dismissed", false);
  nextEpisodeCard.style.right = `${nextEpisodeCardStartRight}px`;
};

nextEpisodeCard.addEventListener("pointerup", checkNextEpisodeCardClickType);
nextEpisodeCard.addEventListener("pointercancel", checkNextEpisodeCardClickType);

seek.addEventListener("input", () => {
  noteChromeActivity();
  triggerSeekbarOnlyOnSeek();
  isScrubbing = true;
  scrubPositionMs = rangePositionMs();
  markSeek(scrubPositionMs);
  setProgress(scrubPositionMs, state.durationMs);
  send("scrubChange", scrubPositionMs);
  if (seekPointerDownX !== null) refreshSeekHover();
  else showKeyboardSeekPreview(scrubPositionMs);
});

seek.addEventListener("change", () => {
  frozenSeekTimePositionMs = null;
  noteChromeActivity();
  triggerSeekbarOnlyOnSeek();
  scrubPositionMs = rangePositionMs();
  isScrubbing = false;
  markSeek(scrubPositionMs);
  send("scrubFinish", scrubPositionMs);
  state.positionMs = scrubPositionMs;
  refreshSeekHover();
  render();
  if (!playerToast || !playerToast.classList.contains("visible")) {
    hideSeekbarOnly();
  }
});

function updateSeekPointer(event) {
  if (event.pointerType && event.pointerType !== "mouse") return;
  const rect = seek.getBoundingClientRect();
  if (!state.durationMs || !rect.width) { clearSeekPreviewInteraction(); return; }
  seekPointerClientX = Math.max(rect.left, Math.min(rect.right, event.clientX));
  // Map like the native range does (thumb center travels inset by half the thumb width), so the hovered
  // time and preview match where a click on the track actually seeks.
  const thumbPx = (seek.closest(".ui-codeinexo") ? 14 : 10) * (seek.offsetWidth > 0 ? rect.width / seek.offsetWidth : 1);
  const travel = rect.width - thumbPx;
  const fraction = travel > 0
    ? Math.max(0, Math.min(1, (seekPointerClientX - rect.left - thumbPx / 2) / travel))
    : Math.max(0, Math.min(1, (seekPointerClientX - rect.left) / rect.width));
  seekPointerPositionMs = Math.round(fraction * state.durationMs);
  seekHoverContentKey = seekHoverSourceKey();
  refreshSeekHover();
}

seek.addEventListener("pointerenter", updateSeekPointer);
function moveSeekPointer(event) {
  if (event.pointerType && event.pointerType !== "mouse") return;
  if (seekPointerDownX !== null && Math.abs(event.clientX - seekPointerDownX) >= 4) {
    seekDragActive = true;
  }
  updateSeekPointer(event);
}
seek.addEventListener("pointermove", moveSeekPointer);
window.addEventListener("pointermove", event => {
  if (seekPointerDownX !== null && event.target !== seek) moveSeekPointer(event);
});
seek.addEventListener("pointerleave", () => {
  seekPointerPositionMs = null;
  seekPointerClientX = null;
  refreshSeekHover();
});
seek.addEventListener("pointerdown", event => {
  if (event.pointerType && event.pointerType !== "mouse") return;
  frozenSeekTimePositionMs = renderedTimePositionMs;
  seekPointerDownX = event.clientX;
  seekDragActive = false;
  window.clearTimeout(seekKeyboardTimer);
  seekKeyboardTimer = 0;
  seekKeyboardPositionMs = null;
  scrubPositionMs = rangePositionMs();
  updateSeekPointer(event);
});
window.addEventListener("pointerup", event => {
  if (seekPointerDownX === null) return;
  frozenSeekTimePositionMs = null;
  seekPointerDownX = null;
  seekDragActive = false;
  const rect = seek.getBoundingClientRect();
  if (event.clientX >= rect.left && event.clientX <= rect.right && event.clientY >= rect.top && event.clientY <= rect.bottom) {
    updateSeekPointer(event);
  } else {
    seekPointerPositionMs = null;
    seekPointerClientX = null;
    refreshSeekHover();
  }
});
window.addEventListener("pointercancel", clearSeekPreviewInteraction);
window.addEventListener("blur", clearSeekPreviewInteraction);
window.addEventListener("resize", refreshSeekHover);

volumeSlider.addEventListener("input", event => {
  if (event && !event.isTrusted) return;
  noteChromeActivity();
  const percent = Math.max(0, Math.min(maxVolumeLevel() * 100, Number(volumeSlider.value) || 0));
  const nextLevel = percent / 100;
  state.volumeLevel = nextLevel;
  if (nextLevel > 0) {
    preMuteVolumeLevel = nextLevel;
  }
  syncVolumeControl();
  showPlayerToast(volumeToastLabel());
  send("volumeChange", nextLevel);
});

let preMuteVolumeLevel = 1.0;
let subtitlesHidden = false;

function showHiddenSubtitles() {
  if (!subtitlesHidden) return;
  subtitlesHidden = false;
  send("subtitleVisibility", 1);
}

volumeButton.addEventListener("click", () => {
  noteChromeActivity();
  if (state.volumeLevel > 0) {
    preMuteVolumeLevel = state.volumeLevel;
    state.volumeLevel = 0;
  } else {
    state.volumeLevel = preMuteVolumeLevel > 0 ? preMuteVolumeLevel : 1.0;
  }
  syncVolumeControl();
  send("volumeChangeTemporary", state.volumeLevel);
});

if (codeineVolumeSlider) {
  codeineVolumeSlider.addEventListener("pointerdown", () => {
    codeineVolumeControl?.classList.add("is-active");
  });
  window.addEventListener("pointerup", () => {
    codeineVolumeControl?.classList.remove("is-active");
  });
  codeineVolumeSlider.addEventListener("input", event => {
    if (event && !event.isTrusted) return;
    noteChromeActivity();
    const percent = Math.max(0, Math.min(maxVolumeLevel() * 100, Number(codeineVolumeSlider.value) || 0));
    const nextLevel = percent / 100;
    state.volumeLevel = nextLevel;
    if (nextLevel > 0) {
      preMuteVolumeLevel = nextLevel;
    }
    syncVolumeControl();
    showPlayerToast(volumeToastLabel());
    send("volumeChange", nextLevel);
  });
}

if (codeineVolumeButton) {
  codeineVolumeButton.addEventListener("click", () => {
    noteChromeActivity();
    if (state.volumeLevel > 0) {
      preMuteVolumeLevel = state.volumeLevel;
      state.volumeLevel = 0;
    } else {
      state.volumeLevel = preMuteVolumeLevel > 0 ? preMuteVolumeLevel : 1.0;
    }
    syncVolumeControl();
    send("volumeChangeTemporary", state.volumeLevel);
  });
}

const closeQuickMenu = () => {
  if (!isQuickMenuOpen) return;
  isQuickMenuOpen = false;
  const hadFocusInside = codeineDrawerItems.contains(document.activeElement);
  codeineDrawerItems.classList.remove("is-open");
  codeineDrawerItems.inert = true;
  codeineDrawerItems.setAttribute("aria-hidden", "true");
  codeineDrawerButton.setAttribute("aria-expanded", "false");
  codeineDrawerButton.classList.remove("active");
  if (hadFocusInside) codeineDrawerButton.focus({ preventScroll: true });
  noteChromeActivity(true);
};

const positionQuickMenu = () => {
  if (!isQuickMenuOpen) return;
  const wrapperRect = codeineQuickDrawer.getBoundingClientRect();
  const rootRect = root.getBoundingClientRect();
  const seekRect = document.getElementById("codeineSeekContainer").getBoundingClientRect();
  const fullscreenRect = document.getElementById("codeineFullscreenButton").getBoundingClientRect();
  const menuBottom = Math.min(wrapperRect.top, seekRect.top) - 12;
  const rightOffset = wrapperRect.right - fullscreenRect.right;
  codeineDrawerItems.style.bottom = (wrapperRect.bottom - menuBottom) + "px";
  codeineDrawerItems.style.right = rightOffset + "px";
  codeineDrawerItems.style.setProperty("--quick-menu-max-height", Math.max(0, menuBottom - Math.max(0, rootRect.top) - 12) + "px");
  const menuRect = codeineDrawerItems.getBoundingClientRect();
  const shift = Math.max(0, Math.max(0, rootRect.left) + 12 - menuRect.left) - Math.max(0, menuRect.right - window.innerWidth + 12);
  codeineDrawerItems.style.right = (rightOffset - shift) + "px";
};

codeineDrawerButton.addEventListener("click", event => {
  event.stopPropagation();
  const fromKeyboard = event.detail === 0;
  if (isQuickMenuOpen) {
    closeQuickMenu();
    return;
  }
  if (state.isInPip || playbackErrorText() || activeModal) return;
  isQuickMenuOpen = true;
  codeineDrawerItems.inert = false;
  codeineDrawerItems.setAttribute("aria-hidden", "false");
  codeineDrawerItems.classList.add("is-open");
  codeineDrawerButton.setAttribute("aria-expanded", "true");
  codeineDrawerButton.classList.add("active");
  positionQuickMenu();
  noteChromeActivity(true);
  if (fromKeyboard) quickMenuItems()[0]?.focus({ preventScroll: true });
});

// Mouse clicks must not move focus into the menu; keyboard users reach it with Tab and arrow keys.
codeineQuickDrawer.addEventListener("mousedown", event => event.preventDefault());
const quickMenuItems = () => Array.from(codeineDrawerItems.querySelectorAll("button"))
  .filter(button => !button.hidden && !button.disabled && button.offsetParent !== null);
codeineQuickDrawer.addEventListener("keydown", event => {
  if (isPlayerBackKey(event)) {
    if (!isQuickMenuOpen) return;
    event.preventDefault();
    event.stopImmediatePropagation();
    closeQuickMenu();
    codeineDrawerButton.focus({ preventScroll: true });
    return;
  }
  if (event.key === "Tab") return;
  event.stopImmediatePropagation();
  if (event.key === "Enter") return;
  event.preventDefault();
  if (event.code === "Space") {
    if (!event.repeat && event.target.closest("button")) event.target.closest("button").click();
    return;
  }
  if (!isQuickMenuOpen) return;
  const items = quickMenuItems();
  if (!items.length) return;
  const index = items.indexOf(document.activeElement);
  let next = -1;
  if (event.key === "ArrowDown" || event.key === "ArrowRight") next = index < 0 ? 0 : (index + 1) % items.length;
  else if (event.key === "ArrowUp" || event.key === "ArrowLeft") next = index < 0 ? items.length - 1 : (index - 1 + items.length) % items.length;
  else if (event.key === "Home") next = 0;
  else if (event.key === "End") next = items.length - 1;
  if (next >= 0) items[next].focus({ preventScroll: true });
});
codeineQuickDrawer.addEventListener("keyup", event => {
  if (event.code === "Space") {
    event.preventDefault();
    event.stopImmediatePropagation();
  }
});
codeineQuickDrawer.addEventListener("focusout", event => {
  if (isQuickMenuOpen && !codeineQuickDrawer.contains(event.relatedTarget)) closeQuickMenu();
});
codeineDrawerItems.addEventListener("click", event => {
  const action = event.target.closest("button");
  if (!action) return;
  closeQuickMenu();
}, true);

// Consume the complete outside pointer gesture before underlying controls see it.
let swallowQuickMenuGesture = false;
let quickMenuDismissedAt = 0;
window.addEventListener("pointerdown", event => {
  swallowQuickMenuGesture = false;
  if (!isQuickMenuOpen || codeineQuickDrawer.contains(event.target)) return;
  swallowQuickMenuGesture = true;
  quickMenuDismissedAt = Date.now();
  closeQuickMenu();
  event.preventDefault();
  event.stopImmediatePropagation();
}, true);
for (const type of ["pointerup", "click", "contextmenu"]) {
  window.addEventListener(type, event => {
    if (!swallowQuickMenuGesture) return;
    if (type === "click") swallowQuickMenuGesture = false;
    event.preventDefault();
    event.stopImmediatePropagation();
  }, true);
}
window.addEventListener("dblclick", event => {
  if (isQuickMenuOpen || Date.now() - quickMenuDismissedAt < 500) {
    event.preventDefault();
    event.stopImmediatePropagation();
  }
}, true);
window.addEventListener("resize", positionQuickMenu);
new ResizeObserver(positionQuickMenu).observe(root);
if (codeineStatsButton) {
  codeineStatsButton.addEventListener("click", event => {
    event.stopPropagation();
    noteChromeActivity();
    togglePlaybackStatsOverlay();
  });
}
if (statsButton) {
  statsButton.addEventListener("click", event => {
    event.stopPropagation();
    setFocusedActionButton(statsButton, { focus: false });
    noteChromeActivity();
    togglePlaybackStatsOverlay();
  });
}

if (playbackStatsCloseBtn) {
  playbackStatsCloseBtn.addEventListener("click", event => {
    event.stopPropagation();
    noteChromeActivity();
    if (isPlaybackStatsVisible) {
      togglePlaybackStatsOverlay();
    }
  });
}

if (playbackStatsOverlay) {
  playbackStatsOverlay.addEventListener("click", event => {
    event.stopPropagation();
  });
  playbackStatsOverlay.addEventListener("pointerdown", event => {
    event.stopPropagation();
  });
  playbackStatsOverlay.addEventListener("pointerup", event => {
    event.stopPropagation();
  });
  playbackStatsOverlay.addEventListener("dblclick", event => {
    event.stopPropagation();
  });
}

var activePlaybackStatsSection = activePlaybackStatsSection || "statsSectionVideo";
function selectPlaybackStatsTab(sectionId) {
  activePlaybackStatsSection = sectionId;
  document.querySelectorAll("#playbackStatsTabs .stats-tab").forEach(tab => {
    const active = tab.dataset.section === sectionId;
    tab.classList.toggle("is-active", active);
    tab.setAttribute("aria-selected", String(active));
  });
  document.querySelectorAll("#playbackStatsContent .stats-section").forEach(section => {
    section.classList.toggle("is-active", section.id === sectionId);
  });
  if (playbackStatsContent) playbackStatsContent.scrollTop = 0;
}
function syncPlaybackStatsTabs() {
  let activeAvailable = false;
  document.querySelectorAll("#playbackStatsTabs .stats-tab").forEach(tab => {
    const section = document.getElementById(tab.dataset.section);
    tab.hidden = !section || section.hidden;
    if (!tab.hidden && tab.dataset.section === activePlaybackStatsSection) activeAvailable = true;
  });
  if (!activeAvailable) selectPlaybackStatsTab("statsSectionVideo");
}
document.querySelectorAll("#playbackStatsTabs .stats-tab").forEach(tab => {
  tab.addEventListener("click", event => {
    event.stopPropagation();
    selectPlaybackStatsTab(tab.dataset.section);
  });
});

document.querySelectorAll(".stats-section-header").forEach(header => {
  header.addEventListener("click", event => {
    event.stopPropagation();
    const section = header.closest(".stats-section");
    if (section) {
      const isCollapsed = section.classList.toggle("collapsed");
      header.setAttribute("aria-expanded", String(!isCollapsed));
    }
  });
});

timeLabel.addEventListener("click", () => {
  if (isLiveMode()) return;
  noteChromeActivity();
  timeLabelShowRemaining = !timeLabelShowRemaining;
  codeineShowRemaining = timeLabelShowRemaining;
  send("setShowRemainingTime", timeLabelShowRemaining ? 1 : 0);
  renderChrome();
});

const toggleCodeineTimeRemaining = event => {
  if (event) event.stopPropagation();
  if (isLiveMode()) return;
  noteChromeActivity();
  codeineShowRemaining = !codeineShowRemaining;
  timeLabelShowRemaining = codeineShowRemaining;
  send("setShowRemainingTime", codeineShowRemaining ? 1 : 0);
  const durMs = Math.max(0, Number(state.durationMs) || 0);
  const posMs = isScrubbing ? scrubPositionMs : Math.max(0, Number(state.positionMs) || 0);
  setProgress(posMs, durMs);
};

if (codeineDuration) {
  codeineDuration.addEventListener("click", toggleCodeineTimeRemaining);
  codeineDuration.setAttribute("data-tooltip", "Toggle remaining time");
}
if (codeinePosition) {
  codeinePosition.addEventListener("click", toggleCodeineTimeRemaining);
  codeinePosition.setAttribute("data-tooltip", "Toggle remaining time");
}

let lastNativeAudioTracks = [];
let lastNativeSubtitleTracks = [];

// Windows posts playback ticks as web messages instead of running a new script for each one.
if (window.chrome && window.chrome.webview) {
  window.chrome.webview.addEventListener("message", event => {
    const data = event.data;
    if (!data) return;
    if (data.nuvioPlayerUpdate) window.playerUpdate(data.nuvioPlayerUpdate);
    const frame = data.nuvioThumbfastFrame;
    if (frame && window.thumbfastFrame) {
      window.thumbfastFrame(frame.positionMs, frame.url, frame.width, frame.height, frame.final);
    }
  });
}

window.playerUpdate = update => {
  const isFirstUpdate = !hasReceivedNativePlaybackUpdate;
  hasReceivedNativePlaybackUpdate = true;
  let durationMs = Math.round((Number(update.duration) || 0) * 1000);
  let positionMs = Math.round((Number(update.position) || 0) * 1000);
  const reportedVolumeLevel = Number(update.volumeLevel);
  const volumeLevel = Number.isFinite(reportedVolumeLevel)
    ? clampVolumeLevel(reportedVolumeLevel)
    : state.volumeLevel;
  const reportedBufferedMs = update.bufferedMs != null
    ? Number(update.bufferedMs)
    : update.bufferedPosition != null ? Number(update.bufferedPosition) * 1000 : NaN;
  let bufferedPositionMs = Number.isFinite(reportedBufferedMs)
    ? Math.round(reportedBufferedMs)
    : state.bufferedPositionMs;
  if (durationMs > 2000 && (bufferedPositionMs >= durationMs - 2000 || positionMs >= durationMs - 1500)) {
    bufferedPositionMs = durationMs;
  }
  if (isLiveMode()) {
    // Without a native buffered reading the previous one is already in window coordinates; skip it.
    const absoluteBufferedMs = Number.isFinite(reportedBufferedMs) ? bufferedPositionMs : positionMs;
    const view = updateLiveTimeline(positionMs, absoluteBufferedMs, !update.paused, Boolean(update.loading || update.isLoading));
    durationMs = view.durationMs;
    positionMs = view.positionMs;
    bufferedPositionMs = view.bufferedMs;
  }
  // The Windows host leaves out track lists that have not changed since its last update.
  if (update.audioTracks !== undefined) lastNativeAudioTracks = update.audioTracks;
  if (update.subtitleTracks !== undefined) lastNativeSubtitleTracks = update.subtitleTracks;
  const audioTracks = effectiveAudioTracks(lastNativeAudioTracks);
  const subtitleTracks = normalizeTracks(lastNativeSubtitleTracks);
  const audioTracksChanged = trackListSignature(audioTracks) !== trackListSignature(state.audioTracks);
  const subtitleTracksChanged = trackListSignature(subtitleTracks) !== trackListSignature(state.subtitleTracks);
  const nativeIsPlaying = !Boolean(update.paused);
  lastNativeIsPlaying = nativeIsPlaying;
  if (pendingIsPlaying !== null && nativeIsPlaying === pendingIsPlaying) {
    pendingIsPlaying = null;
    window.clearTimeout(pendingPlaybackTimer);
    pendingPlaybackTimer = 0;
  }
  const updateIsLoading = Boolean(update.loading || update.isLoading);
  const previousBufferingSuppression = seekSuppressBufferingUntil;
  const positionJumped = state.positionMs > 0 && Math.abs(positionMs - state.positionMs) > 1500;
  if (positionJumped && (positionMs <= bufferedPositionMs + 1000 || positionMs <= state.positionMs + 500)) {
    seekSuppressBufferingUntil = Date.now() + 800;
    seekSeenLoading = updateIsLoading;
  } else if (seekSuppressBufferingUntil > 0) {
    if (updateIsLoading) {
      seekSeenLoading = true;
    } else if (seekSeenLoading) {
      seekSuppressBufferingUntil = 0;
      seekSeenLoading = false;
    } else if (Date.now() > seekSuppressBufferingUntil) {
      seekSuppressBufferingUntil = 0;
      seekSeenLoading = false;
    }
  }
  const nextPositionMs = fineSeekBasePosMs !== null ? state.positionMs : positionMs;
  const nextIsPlaying = pendingIsPlaying === null ? nativeIsPlaying : pendingIsPlaying;
  const needsChromeRender = isFirstUpdate ||
    previousBufferingSuppression !== seekSuppressBufferingUntil ||
    durationMs !== state.durationMs || nextPositionMs !== state.positionMs ||
    bufferedPositionMs !== state.bufferedPositionMs || nextIsPlaying !== state.isPlaying ||
    updateIsLoading !== state.isLoading || volumeLevel !== state.volumeLevel ||
    audioTracksChanged || subtitleTracksChanged;
  state = {
    ...state,
    durationMs,
    positionMs: nextPositionMs,
    bufferedPositionMs,
    isPlaying: nextIsPlaying,
    isLoading: updateIsLoading,
    volumeLevel,
    audioTracks,
    subtitleTracks,
  };
  if (!appliedRememberedVolume) {
    appliedRememberedVolume = true;
    syncVolumeControl();
  }
  if (typeof volumeLevel === "number" && volumeLevel > 0) {
    preMuteVolumeLevel = volumeLevel;
  }
  if (subtitleTracksChanged && activeModal === "subtitles" && !state.secondarySubtitleMenu) {
    const selected = selectedSubtitleOption(subtitleSelectionOptions());
    if (selected) {
      activeSubtitleLanguageKey = selected.languageKey;
      pendingSubtitleOptionId = selected.id;
    }
  }
  if (needsChromeRender) renderChrome();
  maybePrewarmThumbfast(updateIsLoading);
  if (state.seekPreviewEnabled && (!seekrCues || seekrCues.length === 0)) {
    syncSeekrPreviews();
  }
  if ((audioTracksChanged && activeModal === "audio") ||
      (subtitleTracksChanged && activeModal === "subtitles" && !state.secondarySubtitleMenu) ||
      (nativeIsPlaying && activeModal === "chapters")) {
    try {
      renderActiveModal(true);
    } catch (err) {
      console.error("renderActiveModal error:", err);
    }
  }
};

// The host keeps this page's window collapsed behind an app-drawn loading screen until it reports a painted
// frame, so its first appearance shows the finished opening overlay instead of a black, half-loaded page.
let controlsPaintedAnnounced = false;
const announceControlsPainted = () => {
  if (controlsPaintedAnnounced) return;
  controlsPaintedAnnounced = true;
  openingOverlay.classList.add("instant");
  // setImageSource marks images loaded on the next animation frame, and frames can stall while the window is
  // parked. Promote a fully decoded image straight away so the reveal never shows it still at opacity 0.
  const promoteDecoded = image => {
    const src = image.getAttribute("src");
    if (!src || image.classList.contains("image-loaded") || !image.complete || image.naturalWidth <= 0) return;
    image.setAttribute("data-loaded-src", src);
    setImageVisualState(image, "loaded");
  };
  const settled = image => {
    promoteDecoded(image);
    return !image.getAttribute("src") ||
      image.classList.contains("image-loaded") || image.classList.contains("image-error");
  };
  // This page fetches its own artwork (the app's image cache is not shared), so allow a first download time;
  // the host reveals anyway once playback is ready or after its own timeout.
  const deadline = performance.now() + 4000;
  const waitForImages = () => {
    const logoReady = openingLogoSlot.hidden || (settled(openingLogoBase) && settled(openingLogoFill));
    const ready = settled(openingArtwork) && logoReady;
    // Timers, not animation frames: the window is parked off-screen meanwhile and frames may be throttled.
    if (!ready && performance.now() < deadline) {
      window.setTimeout(waitForImages, 16);
      return;
    }
    // Decode the loaded images now, while parked: otherwise Chromium decodes them on first display and paints
    // the overlay without its artwork and logo for several frames right after the window is revealed.
    const decodeImage = image => image.getAttribute("src") && image.classList.contains("image-loaded") &&
      typeof image.decode === "function" ? image.decode().catch(() => {}) : Promise.resolve();
    const decoded = Promise.all([openingArtwork, openingLogoBase, openingLogoFill].map(decodeImage));
    const decodeTimeout = new Promise(resolve => window.setTimeout(resolve, 1000));
    // Then a couple more frames so the decoded images are on screen, not just styled.
    Promise.race([decoded, decodeTimeout]).then(() => window.setTimeout(() => {
      send("controlsPainted", 0);
      // Keep transitions off until well after the host has moved the window into view, so nothing on the
      // overlay is still fading in from black at the moment it appears.
      window.setTimeout(() => openingOverlay.classList.remove("instant"), 700);
    }, 48));
  };
  waitForImages();
};

// Settings the controls change locally before the host confirms them. Host updates built before the
// host saw the change carry the old value; applying those flips the setting back for a moment
// (the eye filter visibly flickered). A pending value wins until the host echoes it or it expires.
const PENDING_HOST_VALUE_MS = 1500;
const pendingHostValues = new Map();

const markPendingHostValue = (key, value) => {
  pendingHostValues.set(key, { value, until: Date.now() + PENDING_HOST_VALUE_MS });
};

const setLocalState = (key, value) => {
  state[key] = value;
  markPendingHostValue(key, value);
};

const keepPendingHostValues = nextState => {
  if (!nextState || pendingHostValues.size === 0) return nextState;
  const now = Date.now();
  let patched = null;
  for (const [key, pending] of pendingHostValues) {
    if (now > pending.until) {
      pendingHostValues.delete(key);
      continue;
    }
    if (!(key in nextState)) continue;
    if (nextState[key] === pending.value) {
      pendingHostValues.delete(key);
      continue;
    }
    patched = patched || { ...nextState };
    patched[key] = pending.value;
  }
  return patched || nextState;
};

window.playerControls = nextState => {
  applyShortcutState(nextState && nextState.shortcuts);
  nextState = keepPendingHostValues(nextState);
  const previousCloseToken = Number(state.closeModalsToken) || 0;
  const previousRemoteClickToken = Number(state.remoteClickToken) || 0;
  const previousSubmitIntroSuccessToken = Number(state.submitIntroSuccessToken) || 0;
  const previousNotificationToken = Number(state.notificationToken) || 0;
  const previousResizeLabel = state.resizeModeLabel || "";
  const previousSpeedLabel = state.playbackSpeedLabel || "";
  const previousEpisodeStreamsVisible = Boolean(state.episodeStreamsVisible);
  const previousSelectedSubtitleLanguageKey = state.selectedSubtitleLanguageKey || "__off__";
  const previousSecondarySubtitleMenu = Boolean(state.secondarySubtitleMenu);
  const previousSelectedSubtitleOptionId = state.selectedSubtitleOptionId || "";
  const previousTitle = state.title || "";
  const previousEpisodeText = state.episodeText || "";
  const previousStreamTitle = state.streamTitle || "";
  const previousPlayerUiScale = state.playerUiScale;
  const previousParty = state.party;
  const replayingParty = !hasReceivedPlayerControls;
  const currentPlaybackState = pendingIsPlaying === null
    ? state.isPlaying
    : pendingIsPlaying;
  const currentVolumeLevel = hasReceivedPlayerControls ? state.volumeLevel : undefined;
  // Native progress owns the clock once initialized. Settings updates (including
  // wheel volume changes) carry a cached Kotlin snapshot that may be older. That includes loading: a stale
  // isLoading would bring the opening overlay back over the first frames until Kotlin's next poll.
  const currentProgress = hasReceivedNativePlaybackUpdate ? {
    positionMs: state.positionMs,
    durationMs: state.durationMs,
    bufferedPositionMs: state.bufferedPositionMs,
    isLoading: state.isLoading,
  } : {};
  state = {
    ...state,
    ...nextState,
    ...currentProgress,
    isPlaying: currentPlaybackState,
    volumeLevel: currentVolumeLevel ?? nextState.volumeLevel,
    controlsVisible: nextState.controlsVisible ?? true,
  };
  state.audioTracks = effectiveAudioTracks(state.audioTracks);
  const mediaMetadataChanged = (nextState.title !== undefined && nextState.title !== previousTitle) ||
    (nextState.episodeText !== undefined && nextState.episodeText !== previousEpisodeText) ||
    (nextState.streamTitle !== undefined && nextState.streamTitle !== previousStreamTitle);
  if (mediaMetadataChanged && state.controlsVisible) {
    noteChromeActivity(true);
  }
  if (typeof nextState.showRemainingTime === "boolean") {
    timeLabelShowRemaining = nextState.showRemainingTime;
    codeineShowRemaining = nextState.showRemainingTime;
  }
  if (typeof nextState.eyeFilterEnabled === "boolean") {
    state.eyeFilterEnabled = nextState.eyeFilterEnabled;
  }
  if (typeof nextState.eyeFilterColor === "string" && nextState.eyeFilterColor) {
    state.eyeFilterColor = nextState.eyeFilterColor;
  }
  if (typeof nextState.eyeFilterOpacity === "number") {
    state.eyeFilterOpacity = nextState.eyeFilterOpacity;
  }
  if (typeof nextState.grainFilterEnabled === "boolean") {
    state.grainFilterEnabled = nextState.grainFilterEnabled;
  }
  if (typeof nextState.debugLogging === "boolean") {
    const pill = document.getElementById("debugLogPill");
    if (pill) pill.hidden = !nextState.debugLogging;
  }
  if (typeof nextState.edgeButtonSize === "number" && typeof nextState.edgeButtonIconSize === "number") {
    const previous = state.edgeButtonGeometry;
    const next = {
      size: nextState.edgeButtonSize,
      iconSize: nextState.edgeButtonIconSize,
      left: Number(nextState.edgeButtonLeft) || 0,
      top: Number(nextState.edgeButtonTop) || 0,
    };
    if (!previous || previous.size !== next.size || previous.iconSize !== next.iconSize ||
      previous.left !== next.left || previous.top !== next.top) {
      state.edgeButtonGeometry = next;
      applyEdgeButtonGeometry();
    }
  }
  if (typeof nextState.playerUiScale === "number" && nextState.playerUiScale >= 50 && nextState.playerUiScale <= 150) {
    if (previousPlayerUiScale !== nextState.playerUiScale) {
      applyPlayerUiScale(nextState.playerUiScale, false);
    }
  }
  syncEyeFilterOverlay();
  if (activeModal === "eyeFilter") {
    renderEyeFilterModal();
  }
  if (typeof state.volumeLevel === "number" && state.volumeLevel > 0) {
    preMuteVolumeLevel = state.volumeLevel;
  }
  hasReceivedPlayerControls = true;
  const closeToken = Number(state.closeModalsToken) || 0;
  const submitIntroSuccessToken = Number(state.submitIntroSuccessToken) || 0;
  if (closeToken !== previousCloseToken) {
    closePlayerModal();
  }
  // The phone remote clicks a control here, so the PC opens the same panel the phone shows.
  const remoteClickToken = Number(state.remoteClickToken) || 0;
  if (!replayingParty && remoteClickToken !== previousRemoteClickToken && state.remoteClick) {
    const target = document.getElementById(state.remoteClick);
    if (target) target.dispatchEvent(new MouseEvent("click", { bubbles: true, cancelable: true, detail: 1 }));
  }
  if (submitIntroSuccessToken !== previousSubmitIntroSuccessToken) {
    submitIntroDraft.segmentType = "intro";
    submitIntroDraft.startTime = "00:00";
    submitIntroDraft.endTime = "00:00";
    submitIntroDraft.status = "";
  }
  const notificationToken = Number(state.notificationToken) || 0;
  if (notificationToken !== previousNotificationToken) {
    showPlayerToast(state.notificationMessage);
  }
  if (!replayingParty) applyPartyControls(previousParty);
  if (state.showP2pConsent && activeModal !== "p2pConsent") {
    openPlayerModal("p2pConsent");
  } else if (!state.showP2pConsent && activeModal === "p2pConsent") {
    closePlayerModal();
  } else if (state.episodeStreamsVisible && !previousEpisodeStreamsVisible && activeModal !== "episodes") {
    openPlayerModal("episodes");
  }
  if (
    activeModal === "subtitles" &&
    ((state.selectedSubtitleLanguageKey || "__off__") !== previousSelectedSubtitleLanguageKey ||
      (state.selectedSubtitleOptionId || "") !== previousSelectedSubtitleOptionId ||
      Boolean(state.secondarySubtitleMenu) !== previousSecondarySubtitleMenu ||
      (state.secondarySubtitleMenu && notificationToken !== previousNotificationToken))
  ) {
    resetSubtitleSelectionState();
  }
  const preventModalAutoScrolling = activeModal === "sources" || activeModal === "episodes";
  render(preventModalAutoScrolling);
  announceControlsPainted();
  syncSeekrPreviews();
  if (pendingSettingToastCommand === "resize" && (state.resizeModeLabel || "") !== previousResizeLabel) {
    pendingSettingToastCommand = "";
    showPlayerToast(settingToastLabel("resize"), { icon: "icon-aspect" });
  } else if (pendingSettingToastCommand === "speed" && (state.playbackSpeedLabel || "") !== previousSpeedLabel) {
    pendingSettingToastCommand = "";
    showPlayerToast(settingToastLabel("speed"), { icon: "icon-speed" });
  }
};


const isControlsSurfaceEvent = event => {
  if (activeModal) return true;
  if (event.target.closest("button, input, textarea, select, a, .action-pill, .volume-control, .modal-layer, .skip-prompt, .next-episode-card, #playbackStatsOverlay, .playback-stats-overlay, #torrentStatsClock")) {
    return true;
  }

  const seekEl = document.getElementById("seek");
  if (seekEl && event.clientY >= seekEl.getBoundingClientRect().top - 6) {
    return true;
  }

  const metaRow = document.querySelector(".meta-row");
  const mediaInfo = [title, episode, metaRow, playerBadges, chapterTitle];

  const infoClick = mediaInfo.some(info => info.checkVisibility() && info.contains(event.target));
  if (infoClick) return true;

  const header = document.querySelector(".header");
  if (header && event.clientY <= header.getBoundingClientRect().bottom + 10) {
    return true;
  }

  return false;
};

let preSpeedBoostRate = null;
let isSpeedBoosting = false;
let speedBoostHoldTimer = null;
let isHoldSpeedActive = false;
let suppressNextRootClick = false;
// Releasing the mouse after a PiP/mini resize still fires a click on the player surface (play/pause).
let lastPipResizeEndedAt = 0;
let suppressClickTimer = null;

const setSuppressNextRootClick = () => {
  suppressNextRootClick = true;
  if (suppressClickTimer) {
    window.clearTimeout(suppressClickTimer);
  }
  suppressClickTimer = window.setTimeout(() => {
    suppressNextRootClick = false;
    suppressClickTimer = null;
  }, 250);
};

const clearSuppressNextRootClick = () => {
  suppressNextRootClick = false;
  if (suppressClickTimer) {
    window.clearTimeout(suppressClickTimer);
    suppressClickTimer = null;
  }
};

let rootPointerStartX = 0;
let rootPointerStartY = 0;
let pipPointerStartX = 0;
let pipPointerStartY = 0;
let pipPointerDown = false;
let spaceHoldTimer = null;
let isSpaceBoosting = false;
let pausedBeforeSpeedBoosting = false;

const clearSpeedBoostHoldTimer = () => {
  if (speedBoostHoldTimer) {
    window.clearTimeout(speedBoostHoldTimer);
    speedBoostHoldTimer = null;
  }
}

// Play/pause keys share tap-to-toggle and hold-to-speed-boost behaviour.
const isPlayPauseHoldKey = event => shortcutActionForEvent(event) === "togglePlay";
// The physical key that armed the hold timer, so releasing a modifier first still ends the press.
let activePlayPauseCode = "";

const clearSpaceHoldTimer = () => {
  if (spaceHoldTimer) {
    window.clearTimeout(spaceHoldTimer);
    spaceHoldTimer = null;
  }
}

const clearSpeedBoostTimers = () => {
  clearSpeedBoostHoldTimer();
  clearSpaceHoldTimer();
}

const preventClickAndStopSpeedBoost = () => {
  if (isHoldSpeedActive) {
    suppressNextRootClick = true;
    isHoldSpeedActive = false;
    stopSpeedBoost();
  }
}

const clearSpaceHoldTimerAndStopSpeedBoost = () => {
  clearSpaceHoldTimer();
  if (isSpaceBoosting || isSpeedBoosting) {
    isSpaceBoosting = false;
    stopSpeedBoost();
    return true;
  }
  return false;
}

const normalizedSpeedBoost = () => {
  const speedValue = Number(state.holdToSpeedValue);
  return Number.isFinite(speedValue) ? Math.max(1.0, Math.min(4.0, speedValue)) : 2.0;
};

const formatSpeedBoostString = (speedValue) => {
  return Number.isSafeInteger(speedValue) ? speedValue.toPrecision(1) : speedValue;
};

const getCurrentPlaybackSpeed = () => {
  const currentSpeedStr = String(state.playbackSpeedLabel || "1x");
  return parseFloat(currentSpeedStr.replace("x", "")) || 1.0;
};

const canSpeedBoostStart = () => {
  return state.holdToSpeedEnabled && (getCurrentPlaybackSpeed() !== normalizedSpeedBoost());
};

const startSpeedBoost = () => {
  if (isSpeedBoosting) return;
  isSpeedBoosting = true;
  if (preSpeedBoostRate == null) preSpeedBoostRate = getCurrentPlaybackSpeed();
  if (!state.isPlaying) {
    pausedBeforeSpeedBoosting = true;
    requestPlaybackState("setPlaybackStateQuiet", false);
  }
  const speedBoostValue = normalizedSpeedBoost();
  showPlayerToast(`${formatSpeedBoostString(speedBoostValue)}x`, { icon: "icon-speed", persistent: true });
  send("setPlaybackSpeed", speedBoostValue);
};

const stopSpeedBoost = () => {
  clearSpeedBoostTimers();
  if (!isSpeedBoosting) return;
  isSpeedBoosting = false;
  isHoldSpeedActive = false;
  isSpaceBoosting = false;
  const restoreSpeed = preSpeedBoostRate != null ? preSpeedBoostRate : 1.0;
  preSpeedBoostRate = null;
  if (pausedBeforeSpeedBoosting) {
    pausedBeforeSpeedBoosting = false;
    requestPlaybackState("setPlaybackStateQuiet", false);
  }
  send("setPlaybackSpeed", restoreSpeed);
  hidePlayerToast();
};

root.addEventListener("contextmenu", event => {
  event.preventDefault();
});

root.addEventListener("pointerdown", event => {
  if (!canSpeedBoostStart() || state.isInPip || playbackErrorText() || isControlsSurfaceEvent(event)) return;
  if (event.button !== 0) return;

  rootPointerStartX = event.clientX;
  rootPointerStartY = event.clientY;
  isHoldSpeedActive = false;
  suppressNextRootClick = false;

  clearSpeedBoostHoldTimer();
  speedBoostHoldTimer = window.setTimeout(() => {
    isHoldSpeedActive = true;
    suppressNextRootClick = true;
    startSpeedBoost();
  }, 220);
});

const PIP_RESIZE_BORDER = 8;

const getPipEdgeHit = (clientX, clientY) => {
  if (!state.isInPip || isPipLocked) return null;
  const w = window.innerWidth;
  const h = window.innerHeight;
  if (w <= 0 || h <= 0) return null;
  const left = clientX < PIP_RESIZE_BORDER;
  const right = clientX >= w - PIP_RESIZE_BORDER;
  const top = clientY < PIP_RESIZE_BORDER;
  const bottom = clientY >= h - PIP_RESIZE_BORDER;

  if (top && left) return { hit: 13, cursor: "nwse-resize" };
  if (top && right) return { hit: 14, cursor: "nesw-resize" };
  if (bottom && left) return { hit: 16, cursor: "nesw-resize" };
  if (bottom && right) return { hit: 17, cursor: "nwse-resize" };
  if (left) return { hit: 10, cursor: "ew-resize" };
  if (right) return { hit: 11, cursor: "ew-resize" };
  if (top) return { hit: 12, cursor: "ns-resize" };
  if (bottom) return { hit: 15, cursor: "ns-resize" };
  return null;
};

window.addEventListener("pointermove", event => {
  if (speedBoostHoldTimer && !isHoldSpeedActive) {
    const dx = Math.abs(event.clientX - rootPointerStartX);
    const dy = Math.abs(event.clientY - rootPointerStartY);
    if (dx > 12 || dy > 12) clearSpeedBoostHoldTimer();
  }
  if (state.isInPip && !isPipLocked) {
    if (event.target && event.target.closest && event.target.closest("button, input, select, textarea, [data-command], a, #seek, .volume-control, .pip-lock-badge, .modal")) {
      if (document.body.style.cursor && document.body.style.cursor.includes("resize")) {
        document.body.style.cursor = "";
      }
    } else {
      const edge = getPipEdgeHit(event.clientX, event.clientY);
      if (edge) {
        document.body.style.cursor = edge.cursor;
      } else if (document.body.style.cursor && document.body.style.cursor.includes("resize")) {
        document.body.style.cursor = "";
      }
    }
  }
  if (pipPointerDown && state.isInPip) {
    const dx = Math.abs(event.clientX - pipPointerStartX);
    const dy = Math.abs(event.clientY - pipPointerStartY);
    if (dx > 6 || dy > 6) {
      pipPointerDown = false;
      setSuppressNextRootClick();
      if (event.target && event.target.releasePointerCapture) {
        try { event.target.releasePointerCapture(event.pointerId); } catch (_) {}
      }
      send("dragWindow", 0);
    }
  }
});

window.addEventListener("pointerup", event => {
  pipPointerDown = false;
  clearSpeedBoostHoldTimer();
  preventClickAndStopSpeedBoost();
});

window.addEventListener("pointercancel", () => {
  pipPointerDown = false;
  clearSuppressNextRootClick();
  clearSpeedBoostHoldTimer();
  preventClickAndStopSpeedBoost();
});

window.addEventListener("blur", () => {
  pipPointerDown = false;
  clearSuppressNextRootClick();
  if (document.body.style.cursor && document.body.style.cursor.includes("resize")) {
    document.body.style.cursor = "";
  }
});

root.addEventListener("click", event => {
  if (event.button !== 0) return;
  if (isPipLocked) return;
  if (isPipResizing || Date.now() - lastPipResizeEndedAt < 350) {
    clearSuppressNextRootClick();
    window.clearTimeout(tapTimer);
    event.stopPropagation();
    event.preventDefault();
    return;
  }
  if (suppressNextRootClick) {
    clearSuppressNextRootClick();
    window.clearTimeout(tapTimer);
    event.stopPropagation();
    event.preventDefault();
    return;
  }
  if (playbackErrorText() || isControlsSurfaceEvent(event)) return;
  window.clearTimeout(tapTimer);
  tapTimer = window.setTimeout(() => {
    requestPlaybackState("setPlaybackStateQuiet", false);
  }, 220);
});

let isPipResizing = false;
let pipResizeDir = null;
let pipResizeStartX = 0;
let pipResizeStartY = 0;
let pipResizeStartWidth = 0;
let pipResizeStartHeight = 0;

const getPipResizeDir = (event, threshold = 12) => {
  if (!state.isInPip) return null;
  const w = window.innerWidth;
  const h = window.innerHeight;
  const x = event.clientX;
  const y = event.clientY;
  const onLeft = x <= threshold;
  const onRight = x >= w - threshold;
  const onTop = y <= threshold;
  const onBottom = y >= h - threshold;
  if (onTop && onLeft) return "nw";
  if (onTop && onRight) return "ne";
  if (onBottom && onLeft) return "sw";
  if (onBottom && onRight) return "se";
  if (onLeft) return "w";
  if (onRight) return "e";
  if (onTop) return "n";
  if (onBottom) return "s";
  return null;
};

const pipResizeCursorMap = {
  nw: "nwse-resize",
  se: "nwse-resize",
  ne: "nesw-resize",
  sw: "nesw-resize",
  w: "ew-resize",
  e: "ew-resize",
  n: "ns-resize",
  s: "ns-resize",
};

root.addEventListener("pointermove", event => {
  if (!state.isInPip) return;
  if (isPipResizing) {
    event.preventDefault();
    const dx = event.screenX - pipResizeStartX;
    const dy = event.screenY - pipResizeStartY;
    let newW = pipResizeStartWidth;
    let anchor = 0; // 0: Top-Left, 1: Bottom-Right, 2: Bottom-Left, 3: Top-Right
    const aspect = pipResizeStartWidth / Math.max(1, pipResizeStartHeight);

    switch (pipResizeDir) {
      case "se":
      case "e":
        newW = pipResizeStartWidth + dx;
        anchor = 0;
        break;
      case "s":
        newW = pipResizeStartWidth + dy * aspect;
        anchor = 0;
        break;
      case "nw":
      case "w":
        newW = pipResizeStartWidth - dx;
        anchor = 1;
        break;
      case "n":
        newW = pipResizeStartWidth - dy * aspect;
        anchor = 1;
        break;
      case "ne":
        newW = pipResizeStartWidth + dx;
        anchor = 2;
        break;
      case "sw":
        newW = pipResizeStartWidth - dx;
        anchor = 3;
        break;
      default:
        break;
    }
    newW = Math.max(320, Math.min(1920, Math.round(newW)));
    send("resizePip", newW + anchor * 100000);
    return;
  }
  const dir = getPipResizeDir(event);
  if (dir) {
    root.style.cursor = pipResizeCursorMap[dir] || "";
  } else if (root.style.cursor && root.style.cursor.includes("resize")) {
    root.style.cursor = "";
  }
});

const stopPipResizing = event => {
  if (!isPipResizing) return;
  isPipResizing = false;
  lastPipResizeEndedAt = Date.now();
  pipResizeDir = null;
  root.style.cursor = "";
  if (root.releasePointerCapture && event && event.pointerId !== undefined) {
    try { root.releasePointerCapture(event.pointerId); } catch (_) {}
  }
};

root.addEventListener("pointerup", stopPipResizing);
root.addEventListener("pointercancel", stopPipResizing);

root.addEventListener("pointerdown", event => {
  if (!state.isInPip || event.button !== 0) return;
  if (activeModal) return;
  if (event.target.closest("button, input, select, textarea, [data-command], a, #seek, .volume-control, .pip-lock-badge, .modal")) return;

  if (!isPipLocked) {
    const dir = getPipResizeDir(event);
    if (dir) {
      event.preventDefault();
      event.stopPropagation();
      isPipResizing = true;
      pipResizeDir = dir;
      pipResizeStartX = event.screenX;
      pipResizeStartY = event.screenY;
      pipResizeStartWidth = window.innerWidth;
      pipResizeStartHeight = window.innerHeight;
      if (root.setPointerCapture) {
        try { root.setPointerCapture(event.pointerId); } catch (_) {}
      }
      return;
    }
  }

  event.preventDefault();
  if (event.target && event.target.releasePointerCapture) {
    try { event.target.releasePointerCapture(event.pointerId); } catch (_) {}
  }

  pipPointerStartX = event.clientX;
  pipPointerStartY = event.clientY;
  pipPointerDown = true;
});

if (pipLockButton) {
  pipLockButton.addEventListener("click", () => {
    setPipLocked(!isPipLocked);
  });
}

if (pipLockBadge) {
  pipLockBadge.addEventListener("click", event => {
    event.stopPropagation();
    setPipLocked(false);
  });
}

root.addEventListener("dblclick", event => {
  if (event.button !== 0) return;
  if (isPipLocked || isPipResizing) return;
  if (playbackErrorText() || isControlsSurfaceEvent(event)) return;
  event.preventDefault();
  window.clearTimeout(tapTimer);
  if (state.isInPip) {
    send("pictureInPicture", 0);
    return;
  }
  togglePlayerFullscreen();
});

// Two-finger touchpad swipes arrive as a burst of small wheel events. Accumulate them into steps: horizontal swipes
// fine seek, vertical swipes change volume. A gesture keeps its axis until it goes idle. Touchpad deltas follow the
// scroll direction (fingers right gives negative deltaX), so they are inverted here: fingers right seeks forward and
// fingers up raises volume. Mouse wheel notches (multiples of 120) keep the plain wheel behaviour.
const swipeSeekStepPx = 60;
const swipeVolumeStepPx = 90;
const swipeIdleMs = 180;
let swipeAxis = null;
let swipeAccumPx = 0;
let swipeActiveUntil = 0;

const isMouseWheelNotch = (event, axis) => {
  if (event.deltaMode !== 0) return true;
  const legacy = axis === "x" ? event.wheelDeltaX : event.wheelDeltaY;
  return typeof legacy === "number" && legacy !== 0 && legacy % 120 === 0;
};

// Over the seek bar both axes seek, as the mouse wheel does there.
let swipeSeeks = false;

const handleTouchpadSwipe = (event, overProgress) => {
  const now = performance.now();
  const absX = Math.abs(event.deltaX);
  const absY = Math.abs(event.deltaY);
  if (now >= swipeActiveUntil) {
    const axis = absX > absY ? "x" : absY > 0 ? "y" : null;
    if (!axis || isMouseWheelNotch(event, axis)) return false;
    swipeAxis = axis;
    swipeSeeks = axis === "x" || overProgress;
    swipeAccumPx = 0;
  }
  swipeActiveUntil = now + swipeIdleMs;
  event.preventDefault();
  // Positive means forward / louder.
  const deltaPx = swipeAxis === "x" ? -event.deltaX : event.deltaY;
  if (deltaPx !== 0 && Math.sign(deltaPx) !== Math.sign(swipeAccumPx)) swipeAccumPx = 0;
  swipeAccumPx += deltaPx;
  const stepPx = swipeSeeks ? swipeSeekStepPx : swipeVolumeStepPx;
  const steps = Math.min(3, Math.trunc(Math.abs(swipeAccumPx) / stepPx));
  if (steps > 0) {
    const up = swipeAccumPx > 0;
    swipeAccumPx -= Math.sign(swipeAccumPx) * steps * stepPx;
    if (swipeSeeks) {
      fineSeek(up, steps * (Number(shortcutSteps.seekFineMs) || 1000));
    } else {
      sendKeyboardVolume(up ? 1 : -1);
    }
  }
  return true;
};

root.addEventListener("wheel", event => {
  if (event.target.closest("#playbackStatsOverlay")) {
    return;
  }
  if (playbackErrorText() || activeModal) return;
  if (!event.shiftKey && !isPipLocked &&
    handleTouchpadSwipe(event, Boolean(event.target.closest("#seek, .time-row, .time-pill, .scrub")))) return;
  const isProgressTarget = Boolean(event.target.closest("#seek, .time-row, .time-pill, .scrub"));
  if (isProgressTarget || event.shiftKey) {
    event.preventDefault();
    const delta = event.deltaY !== 0 ? Math.sign(event.deltaY) * -1 : Math.sign(event.deltaX);
    if (delta !== 0) {
      fineSeek(delta > 0);
    }
    return;
  }
  event.preventDefault();
  const delta = Math.sign(event.deltaY) * -1;
  if (delta !== 0) {
    sendKeyboardVolume(delta);
  }
}, { passive: false });

document.addEventListener("keyup", event => {
  if (event.key === "Alt" || event.key === "Control" || event.key === "Meta" || event.metaKey || event.ctrlKey || event.altKey) {
    clearSpaceHoldTimerAndStopSpeedBoost();
    return;
  }
  if (isPlayPauseHoldKey(event) || (activePlayPauseCode && event.code === activePlayPauseCode)) {
    activePlayPauseCode = "";
    if (clearSpaceHoldTimerAndStopSpeedBoost()) return;
    if (event.metaKey || event.ctrlKey || event.altKey) return;
    if (activeModal || isTextEntryTarget(event.target)) return;
    event.preventDefault();
    focusShortcutRoot();
    noteChromeActivity();
    requestPlaybackState("setPlaybackStateQuiet", false);
  }
});

const modalSafeShortcutActions = new Set([
  "speedPanel", "audioPanel", "subtitlesPanel", "qualityPanel", "episodesPanel", "sourcesPanel",
  "shadersPanel", "eyeFilterPanel", "chaptersPanel", "partyPanel", "streamStats", "resize",
  "miniPlayer", "screenshot", "cheatSheet", "eyeFilterToggle", "grainFilterToggle", "toggleDebugLog",
]);

const toggleModalShortcut = name => {
  if (activeModal === name) closePlayerModal(true);
  else openPlayerModal(name);
};

const stepPlaybackSpeedShortcut = direction => {
  const currentSpeedStr = String(state.playbackSpeedLabel || "1x");
  const currentIndex = pendingSpeedIndex !== null
    ? pendingSpeedIndex
    : speedOptions.findIndex(o => currentSpeedStr.startsWith(o.label.split(" ")[0]));
  const nextIndex = direction === 0 ? speedOptions.findIndex(o => o.value === 1.0) : currentIndex + direction;
  if (direction !== 0 && (currentIndex < 0 || nextIndex < 0 || nextIndex >= speedOptions.length)) return;
  pendingSpeedIndex = nextIndex;
  window.clearTimeout(pendingSpeedTimer);
  pendingSpeedTimer = window.setTimeout(() => pendingSpeedIndex = null, 1000);
  queueSettingToast("speed");
  send("setPlaybackSpeed", speedOptions[nextIndex].value);
};

const keyboardSeekShortcut = action => {
  focusShortcutRoot();
  triggerSeekbarOnlyOnSeek();
  const isForward = action === "seekForward" || action === "seekForwardLong";
  const isLong = action === "seekBackLong" || action === "seekForwardLong";
  const stepMs = Number(isLong ? shortcutSteps.seekLongMs : shortcutSteps.seekShortMs) || (isLong ? 10000 : 3000);
  const deltaMs = stepMs * (isForward ? 1 : -1);
  const durationMs = Math.max(0, Number(state.durationMs) || 0);
  const currentMs = Number(state.positionMs) || 0;
  const nextPosMs = Math.max(0, durationMs > 0 ? Math.min(durationMs, currentMs + deltaMs) : currentMs + deltaMs);
  state.positionMs = nextPosMs;
  markSeek(nextPosMs);
  setProgress(nextPosMs, durationMs);
  showKeyboardSeekPreview(nextPosMs);
  const command = shortcutCommandForAction(action);
  showCommandToast(command);
  send(command, 0);
};

const toggleSubtitlesShortcut = () => {
  const isOff = !state.secondarySubtitleActive && !normalizeTracks(state.subtitleTracks).some(t => t.selected);
  if (subtitlesHidden && !isOff) {
    showHiddenSubtitles();
  } else if (isOff) {
    if (window.lastActiveSubtitle) {
      if (window.lastActiveSubtitle.kind === "builtIn") send("selectBuiltInSubtitleTrack", window.lastActiveSubtitle.index);
      else send("selectAddonSubtitle", window.lastActiveSubtitle.index);
    } else {
      const options = subtitleSelectionOptions();
      if (options.length > 0) {
        if (options[0].kind === "builtIn") send("selectBuiltInSubtitleTrack", options[0].index);
        else send("selectAddonSubtitle", options[0].index);
      } else if (state.subtitleTracks && state.subtitleTracks.length > 0) {
        send("selectBuiltInSubtitleTrack", state.subtitleTracks[0].index);
      }
    }
  } else {
    subtitlesHidden = true;
    send("subtitleVisibility", 0);
  }
};

/** Runs a keymap action; returns false when it does not apply right now. */
const runShortcutAction = (action, event) => {
  switch (action) {
    case "togglePlay":
      // Plain keys toggle on release (see keyup); this path is for Ctrl/Alt chords.
      focusShortcutRoot();
      noteChromeActivity();
      requestPlaybackState("setPlaybackStateQuiet", false);
      return true;
    case "seekBack":
    case "seekForward":
    case "seekBackLong":
    case "seekForwardLong":
      keyboardSeekShortcut(action);
      return true;
    case "seekBackFine":
    case "seekForwardFine":
      focusShortcutRoot();
      fineSeek(action === "seekForwardFine");
      return true;
    case "goToLive":
      // Only on live TV; otherwise the key is left alone.
      if (!isLiveMode()) return false;
      focusShortcutRoot();
      goToLive();
      return true;
    case "volumeUp":
    case "volumeDown":
      focusShortcutRoot();
      sendKeyboardVolume(action === "volumeUp" ? 1 : -1);
      return true;
    case "frameBack":
    case "frameForward":
      focusShortcutRoot();
      send(action === "frameForward" ? "frameStep" : "frameBackStep", 0);
      return true;
    case "mute":
      if (state.volumeLevel > 0) {
        preMuteVolumeLevel = state.volumeLevel;
        state.volumeLevel = 0;
      } else {
        state.volumeLevel = preMuteVolumeLevel > 0 ? preMuteVolumeLevel : 1.0;
      }
      syncVolumeControl();
      send("volumeChangeTemporary", state.volumeLevel);
      showPlayerToast(volumeToastLabel(0), { icon: state.volumeLevel > 0 ? "icon-volume" : "icon-volume-muted" });
      return true;
    case "speedDown":
      stepPlaybackSpeedShortcut(-1);
      return true;
    case "speedUp":
      stepPlaybackSpeedShortcut(1);
      return true;
    case "speedReset":
      stepPlaybackSpeedShortcut(0);
      return true;
    case "nextEpisode":
      noteChromeActivity(true);
      send("playNextEpisode", 0);
      return true;
    case "cycleAudio":
      if (state.audioTracks && state.audioTracks.length > 0) {
        const currentIndex = state.audioTracks.findIndex(t => t.selected);
        const nextIndex = currentIndex >= 0 ? (currentIndex + 1) % state.audioTracks.length : 0;
        send("selectAudioTrack", trackIdValue(state.audioTracks[nextIndex]));
      }
      return true;
    case "cycleSubtitles":
      noteChromeActivity(true);
      cycleSubtitleTrack();
      return true;
    case "toggleSubtitles":
      toggleSubtitlesShortcut();
      return true;
    case "subtitleDelayDown":
    case "subtitleDelayUp": {
      const step = Number(shortcutSteps.subtitleDelayMs) || 100;
      changeSubtitleDelay(action === "subtitleDelayUp" ? step : -step);
      return true;
    }
    case "subtitleOpacity": {
      const style = state.subtitleStyle || {};
      const currentOpacity = Math.round((parseArgb(style.textColor).alpha / 255) * 100);
      if (currentOpacity > 50) {
        window.lastSubtitleOpacity = currentOpacity;
        send("subtitleTextOpacity", 50);
      } else {
        send("subtitleTextOpacity", window.lastSubtitleOpacity && window.lastSubtitleOpacity > 50 ? window.lastSubtitleOpacity : 100);
      }
      return true;
    }
    case "pictureInPicture":
      send("pictureInPicture", 0);
      return true;
    case "fullscreen":
      focusShortcutRoot();
      togglePlayerFullscreen();
      return true;
    case "speedPanel":
      toggleModalShortcut("speed");
      return true;
    case "audioPanel":
      toggleModalShortcut("audio");
      return true;
    case "subtitlesPanel":
      toggleModalShortcut("subtitles");
      return true;
    case "qualityPanel":
      if (!hasHlsQualityOptions() && activeModal !== "quality") return false;
      toggleModalShortcut("quality");
      return true;
    case "episodesPanel":
      if (activeModal === "episodes") {
        closePlayerModal(true);
      } else {
        if (state.episodeStreamsVisible) {
          state.episodeStreamsVisible = false;
          episodeStreamFilterId = "";
          if (episodeListView && episodeStreamsView) {
            episodeListView.hidden = false;
            episodeStreamsView.hidden = true;
          }
          send("backToEpisodes", 0);
        }
        episodeStreamFilterId = "";
        openPlayerModal("episodes");
        send("episodes", 0);
      }
      return true;
    case "sourcesPanel":
      if (activeModal === "sources") {
        closePlayerModal(true);
      } else {
        sourceFilterId = "";
        openPlayerModal("sources");
        send("sources", 0);
      }
      return true;
    case "shadersPanel":
      toggleModalShortcut("shaders");
      return true;
    case "eyeFilterPanel":
      toggleModalShortcut("eyeFilter");
      return true;
    case "chaptersPanel":
      if (activeModal === "chapters") closePlayerModal(true);
      else if (Array.isArray(state.chapters) && state.chapters.length > 0 && !state.isInPip) openPlayerModal("chapters");
      return true;
    case "partyPanel":
      if (activeModal === "party") closePlayerModal(true);
      else if (!partyButton.hidden && !state.isInPip) openPlayerModal("party");
      return true;
    case "streamStats":
      togglePlaybackStatsOverlay();
      return true;
    case "resize":
      showCommandToast("resize");
      send("resize", 0);
      return true;
    case "miniPlayer":
      if (state.isMiniPlayer) {
        // Toggling the docked mini player window expands it back to the full player.
        send("pictureInPicture", 0);
      } else if (!state.isInPip) {
        if (activeModal) closePlayerModal(true);
        send("minimize", 0);
      }
      return true;
    case "eyeFilterToggle": {
      const next = !state.eyeFilterEnabled;
      setLocalState("eyeFilterEnabled", next);
      syncEyeFilterOverlay();
      if (activeModal === "eyeFilter") renderEyeFilterModal();
      send("setEyeFilterEnabled", next ? 1 : 0);
      showPlayerToast(`Eye filter: ${next ? toastLabel("toastOnLabel", "On") : toastLabel("toastOffLabel", "Off")}`);
      return true;
    }
    case "grainFilterToggle": {
      const next = !state.grainFilterEnabled;
      setLocalState("grainFilterEnabled", next);
      if (activeModal === "eyeFilter") renderEyeFilterModal();
      send("setGrainFilterEnabled", next ? 1 : 0);
      showPlayerToast(`Frosted matte filter: ${next ? toastLabel("toastOnLabel", "On") : toastLabel("toastOffLabel", "Off")}`);
      return true;
    }
    case "screenshot":
      send("screenshot", 0);
      return true;
    case "toggleDebugLog":
      send("toggleDebugLog", 0);
      return true;
    case "cheatSheet":
      clearSpaceHoldTimerAndStopSpeedBoost();
      setCheatSheetOpen(!isCheatSheetOpen());
      return true;
    default:
      return false;
  }
};

document.addEventListener("keydown", event => {
  if (handleFontPickerKey(event)) return;
  const isBackKey = isPlayerBackKey(event);
  if (isCheatSheetOpen()) {
    if (shortcutModifierKeys.includes(event.key)) return;
    event.preventDefault();
    if (isBackKey || shortcutActionForEvent(event) === "cheatSheet") setCheatSheetOpen(false);
    return;
  }
  if (isBackKey && isQuickMenuOpen) {
    event.preventDefault();
    closeQuickMenu();
    return;
  }
  if (isBackKey && isPartyConfirmOpen()) {
    event.preventDefault();
    closePartyConfirm();
    return;
  }
  if (isBackKey && activeModal) {
    clearSpaceHoldTimerAndStopSpeedBoost();
    event.preventDefault();
    closePlayerModal(true);
    focusShortcutRoot();
    return;
  }
  if (isBackKey) {
    clearSpaceHoldTimerAndStopSpeedBoost();
    event.preventDefault();
    if (state.isInPip) {
      send("pictureInPicture", 0);
    } else {
      send("back", 0);
    }
    return;
  }
  if (playbackErrorText()) {
    handlePlaybackErrorKey(event);
    return;
  }
  const shortcutAction = shortcutActionForEvent(event);
  const isMacFullscreenShortcut = event.code === "KeyF" && event.metaKey && event.ctrlKey && !event.altKey;
  if (event.code === "F11" || isMacFullscreenShortcut || (shortcutAction === "fullscreen" && !isTextEntryTarget(event.target))) {
    clearSpaceHoldTimerAndStopSpeedBoost();
    event.preventDefault();
    focusShortcutRoot();
    togglePlayerFullscreen();
    return;
  }
  if ((event.ctrlKey || event.metaKey) && !event.altKey) {
    if (event.key === "=" || event.key === "+" || event.code === "Equal" || event.code === "NumpadAdd") {
      clearSpaceHoldTimerAndStopSpeedBoost();
      event.preventDefault();
      applyPlayerUiScale((state.playerUiScale || 100) + 10, true);
      return;
    }
    if (event.key === "-" || event.code === "Minus" || event.code === "NumpadSubtract") {
      clearSpaceHoldTimerAndStopSpeedBoost();
      event.preventDefault();
      applyPlayerUiScale((state.playerUiScale || 100) - 10, true);
      return;
    }
    if (event.key === "0" || event.code === "Digit0" || event.code === "Numpad0") {
      clearSpaceHoldTimerAndStopSpeedBoost();
      event.preventDefault();
      applyPlayerUiScale(100, true);
      return;
    }
  }
  if (event.metaKey || event.ctrlKey || event.altKey || event.key === "Alt" || event.key === "Control" || event.key === "Meta") {
    clearSpaceHoldTimerAndStopSpeedBoost();
    // Chords with Ctrl/Alt never clash with focus navigation or text entry, so they fire anywhere.
    if (shortcutAction && !isTextEntryTarget(event.target) && runShortcutAction(shortcutAction, event, true)) {
      event.preventDefault();
    }
    return;
  }
  // Single-line hex fields keep Left/Right for the caret but must not trap Up/Down.
  if (activeModal && (event.code === "ArrowUp" || event.code === "ArrowDown")
      && event.target && event.target.classList && event.target.classList.contains("color-hex-input")) {
    const modalEl = isPartyConfirmOpen() ? partyConfirm : modalByName[activeModal];
    if (modalEl) handlePanelArrowKey(event, modalEl);
    return;
  }
  if (isTextEntryTarget(event.target)) {
    return;
  }

  if (shortcutAction === "eyeFilterToggle" || shortcutAction === "grainFilterToggle") {
    clearSpaceHoldTimerAndStopSpeedBoost();
    event.preventDefault();
    runShortcutAction(shortcutAction, event, true);
    return;
  }

  if (activeModal && event.code.startsWith("Arrow")) {
    const modalEl = isPartyConfirmOpen() ? partyConfirm : modalByName[activeModal];
    if (!modalEl) return;
    const active = document.activeElement;
    const horizontal = event.code === "ArrowLeft" || event.code === "ArrowRight";
    // Sources/Episodes: Left/Right from inside the episode/results list switch the season/addon tab
    // at once. On a tab they only move focus along the row (Enter selects), like every other panel.
    const inResultList = Boolean(active && modalEl.contains(active) && active.closest(".track-list"));
    if (horizontal && (activeModal === "episodes" || activeModal === "sources") && inResultList) {
      const chips = Array.from(modalEl.querySelectorAll(".filter-chip:not([hidden])"))
        .filter(el => !el.closest("[hidden]") && (el.offsetWidth > 0 || el.offsetHeight > 0));
      if (chips.length > 0) {
        event.preventDefault();
        let selectedIndex = chips.findIndex(el => el.classList.contains("selected"));
        if (selectedIndex === -1) selectedIndex = 0;
        const nextIndex = event.code === "ArrowRight"
          ? (selectedIndex + 1) % chips.length
          : (selectedIndex - 1 + chips.length) % chips.length;
        if (nextIndex !== selectedIndex) {
          chips[nextIndex].click();
          keepFocusInSwitchedList(modalEl);
        }
        return;
      }
    }
    handlePanelArrowKey(event, modalEl);
    return;
  }

  // Panels, overlays and filters also work while a panel is open; everything else waits for it to close.
  if (shortcutAction && modalSafeShortcutActions.has(shortcutAction)) {
    if (runShortcutAction(shortcutAction, event)) event.preventDefault();
    return;
  }

  if (activeModal) {
    return;
  }

  if (event.code === "Enter" && state.skipPromptVisible) {
    const activeEl = document.activeElement;
    if (!activeEl || activeEl.tagName === "BODY" || activeEl === root) {
      event.preventDefault();
      send("skipInterval", 0);
      return;
    }
  }

  // Play/pause toggles on key release; holding the key starts the speed boost instead.
  if (shortcutAction === "togglePlay") {
    activePlayPauseCode = event.code;
    if (!canSpeedBoostStart()) return;
    event.preventDefault();
    if (event.repeat) {
      if (!isSpeedBoosting) {
        isSpaceBoosting = true;
        startSpeedBoost();
      }
      return;
    }
    clearSpaceHoldTimer();
    isSpaceBoosting = false;
    spaceHoldTimer = window.setTimeout(() => {
      isSpaceBoosting = true;
      startSpeedBoost();
    }, 220);
    return;
  }
  if (shortcutAction && runShortcutAction(shortcutAction, event)) {
    event.preventDefault();
  }
});

let subtitleDragCounter = 0;
const hasDragFiles = (e) => {
  const types = e.dataTransfer?.types;
  return types && (types.includes ? types.includes("Files") : types.indexOf("Files") !== -1);
};

window.addEventListener("dragenter", event => {
  if (!hasDragFiles(event)) return;
  event.preventDefault();
  subtitleDragCounter++;
  if (subtitleDropOverlay) {
    subtitleDropOverlay.hidden = false;
  }
});

window.addEventListener("dragover", event => {
  if (!hasDragFiles(event)) return;
  event.preventDefault();
  if (event.dataTransfer) {
    event.dataTransfer.dropEffect = "copy";
  }
});

window.addEventListener("dragleave", event => {
  if (!hasDragFiles(event)) return;
  event.preventDefault();
  subtitleDragCounter--;
  if (subtitleDragCounter <= 0) {
    subtitleDragCounter = 0;
    if (subtitleDropOverlay) {
      subtitleDropOverlay.hidden = true;
    }
  }
});

window.addEventListener("drop", async event => {
  event.preventDefault();
  subtitleDragCounter = 0;
  if (subtitleDropOverlay) {
    subtitleDropOverlay.hidden = true;
  }
  const files = event.dataTransfer?.files;
  if (!files || files.length === 0) return;
  const file = files[0];
  const name = file.name || "";
  const ext = (name.split(".").pop() || "").toLowerCase();
  const validExtensions = ["srt", "vtt", "ass", "ssa", "sub"];
  if (!validExtensions.includes(ext)) return;
  let content = "";
  try {
    content = await file.text();
  } catch (err) {}
  const path = file.path || "";
  const webViewBridge = window.chrome && window.chrome.webview;
  if (webViewBridge) {
    webViewBridge.postMessage({
      type: "importSubtitleDrop",
      name: name,
      path: path,
      content: content
    });
    return;
  }
  const bridge = window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.player;
  if (bridge) {
    bridge.postMessage({
      type: "importSubtitleDrop",
      name: name,
      path: path,
      content: content
    });
  }
});

initEyeFilterListeners();
const overlayDirtyBridge = window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.overlayDirty;
if (overlayDirtyBridge) {
  let overlayDirtyQueued = false;
  const markOverlayDirty = () => {
    if (overlayDirtyQueued) return;
    overlayDirtyQueued = true;
    window.setTimeout(() => {
      overlayDirtyQueued = false;
      overlayDirtyBridge.postMessage(0);
    }, 0);
  };
  const isOverlayMutationVisible = record => {
    if (record.type === "attributes" &&
        record.oldValue === record.target.getAttribute(record.attributeName)) {
      return false;
    }
    if (record.type === "childList" &&
        record.addedNodes.length === 1 &&
        record.removedNodes.length === 1 &&
        record.addedNodes[0].nodeType === Node.TEXT_NODE &&
        record.removedNodes[0].nodeType === Node.TEXT_NODE &&
        record.addedNodes[0].data === record.removedNodes[0].data) {
      return false;
    }
    const node = record.type === "childList" ? record.target : record.target.parentElement;
    if (!node || typeof node.checkVisibility !== "function") return true;
    return node.checkVisibility({ opacityProperty: true, visibilityProperty: true });
  };
  new MutationObserver(records => {
    if (records.some(isOverlayMutationVisible)) markOverlayDirty();
  }).observe(document.documentElement, {
    subtree: true,
    childList: true,
    attributes: true,
    attributeOldValue: true,
    characterData: true,
  });
  [
    "transitionrun",
    "transitionend",
    "transitioncancel",
    "animationstart",
    "animationiteration",
    "animationend",
    "animationcancel",
    "load",
    "error",
    "scroll",
    "input",
    "focusin",
    "focusout",
    "pointerover",
    "pointerout",
    "pointerdown",
    "pointerup",
  ].forEach(type => document.addEventListener(type, markOverlayDirty, true));
  if (document.fonts) document.fonts.addEventListener("loadingdone", markOverlayDirty);
}

// CodeineXO tooltips: one shared bubble anchored above the seekbar, replacing native title boxes.
const codeineTooltip = document.getElementById("codeineTooltip");
const codeineTooltipTargetSelector =
  ".codeine-action-row button[aria-label], .codeine-action-row button[data-tooltip], .codeine-seek-row .codeine-time-pill[data-tooltip], " +
  ".ui-official .header-actions button[aria-label], .ui-official .official-action-row button, .ui-official #timeLabel, " +
  ".parental-guide-trigger[data-tooltip], #torrentStatsClock[data-tooltip]";
let codeineTooltipTarget = null;
let codeineTooltipShowTimer = 0;
let codeineTooltipHideTimer = 0;
let codeineTooltipWarm = false;

const codeineTooltipEligible = target => Boolean(
  target &&
  codeineTooltip &&
  !root.classList.contains("chrome-hidden") &&
  !root.classList.contains("pip-mode") &&
  !activeModal &&
  !(isQuickMenuOpen && target === codeineDrawerButton) &&
  !target.hidden &&
  !target.closest(".codeine-menu-items"),
);

const renderCodeineTooltipContent = target => {
  const text = String(target.getAttribute("data-tooltip") || target.getAttribute("aria-label") || "").trim();
  const shortcut = String(target.getAttribute("data-shortcut") || "").trim();
  const textEl = codeineTooltip.querySelector(".codeine-tooltip-text");
  const keysEl = codeineTooltip.querySelector(".codeine-tooltip-keys");
  if (textEl.textContent !== text) textEl.textContent = text;
  // Keymap-driven targets carry their bindings as [["Shift", "B"], ["K"]]; others fall back to data-shortcut.
  let keys;
  try {
    keys = target.dataset.shortcutKeys ? JSON.parse(target.dataset.shortcutKeys) : null;
  } catch (_) {
    keys = null;
  }
  if (!Array.isArray(keys)) keys = shortcut ? shortcut.split(/\s+/).map(alt => alt.split("+")) : [];
  const keysKey = JSON.stringify(keys);
  if (keysEl.dataset.keys !== keysKey) {
    keysEl.dataset.keys = keysKey;
    const children = [];
    keys.forEach((parts, index) => {
      if (index > 0) {
        const separator = document.createElement("span");
        separator.className = "codeine-tooltip-separator";
        separator.textContent = "/";
        children.push(separator);
      }
      for (const part of parts) {
        const kbd = document.createElement("kbd");
        kbd.className = "codeine-tooltip-key";
        kbd.textContent = part;
        children.push(kbd);
      }
    });
    keysEl.replaceChildren(...children);
  }
  keysEl.hidden = keys.length === 0;
  return Boolean(text);
};

const positionCodeineTooltip = target => {
  const host = codeineTooltip.offsetParent;
  const seekRow = document.querySelector(".codeine-seek-row");
  if (!host || !seekRow) return;
  const hostRect = host.getBoundingClientRect();
  // Rects are in zoomed viewport pixels; convert back to the host's layout pixels.
  const ratio = host.offsetWidth > 0 ? hostRect.width / host.offsetWidth : 1;
  const targetRect = target.getBoundingClientRect();
  // Official renders the seek row as display: contents (empty rect), so anchor on the scrub input there.
  let seekRect = seekRow.getBoundingClientRect();
  if (!seekRect.height) seekRect = (document.getElementById("seek") || seekRow).getBoundingClientRect();
  const width = codeineTooltip.offsetWidth;
  const edge = 4;
  const center = (targetRect.left + targetRect.width / 2 - hostRect.left) / ratio;
  const left = Math.max(edge, Math.min(host.offsetWidth - width - edge, center - width / 2));
  // Top-of-screen targets (header buttons, title, clock): hang below the target.
  // Targets sitting above the seekbar (Official title): just above the target.
  // Everything else (bottom controls): one line above the seekbar, in both UIs.
  const below = targetRect.top + targetRect.height / 2 < window.innerHeight / 2;
  let top;
  // Clock: clear the network stats under it. CodeineXO title: clear the episode line and stream badges.
  const belowAnchor = below ? (target.closest(".torrent-stats-overlay, .header-center") || target) : target;
  if (below) top = (belowAnchor.getBoundingClientRect().bottom - hostRect.top) / ratio + 8;
  else if (targetRect.bottom <= seekRect.top) top = (targetRect.top - hostRect.top) / ratio - 8;
  else top = (seekRect.top - hostRect.top) / ratio - 10;
  codeineTooltip.classList.toggle("is-below", below);
  codeineTooltip.style.left = `${left}px`;
  codeineTooltip.style.top = `${top}px`;
};

const showCodeineTooltip = target => {
  window.clearTimeout(codeineTooltipShowTimer);
  window.clearTimeout(codeineTooltipHideTimer);
  if (!codeineTooltipEligible(target) || !renderCodeineTooltipContent(target)) {
    hideCodeineTooltip(true);
    return;
  }
  codeineTooltipTarget = target;
  positionCodeineTooltip(target);
  codeineTooltip.classList.add("is-visible");
  codeineTooltipWarm = true;
};

function hideCodeineTooltip(immediate = false) {
  window.clearTimeout(codeineTooltipShowTimer);
  codeineTooltipTarget = null;
  if (!codeineTooltip) return;
  codeineTooltip.classList.remove("is-visible");
  window.clearTimeout(codeineTooltipHideTimer);
  if (immediate) {
    codeineTooltipWarm = false;
  } else {
    codeineTooltipHideTimer = window.setTimeout(() => { codeineTooltipWarm = false; }, 240);
  }
}

const scheduleCodeineTooltip = target => {
  window.clearTimeout(codeineTooltipShowTimer);
  window.clearTimeout(codeineTooltipHideTimer);
  if (codeineTooltipWarm) {
    showCodeineTooltip(target);
    return;
  }
  codeineTooltipTarget = target;
  codeineTooltipShowTimer = window.setTimeout(() => showCodeineTooltip(target), 380);
};

if (codeineTooltip) {
  document.addEventListener("pointerover", event => {
    const target = event.target.closest ? event.target.closest(codeineTooltipTargetSelector) : null;
    if (target === codeineTooltipTarget) return;
    if (target) scheduleCodeineTooltip(target);
    else if (codeineTooltipTarget) hideCodeineTooltip();
  }, true);
  document.addEventListener("pointerdown", () => {
    if (codeineTooltipTarget) hideCodeineTooltip(true);
  }, true);
  document.addEventListener("focusin", event => {
    const target = event.target.closest ? event.target.closest(codeineTooltipTargetSelector) : null;
    if (target && target.matches(":focus-visible")) showCodeineTooltip(target);
    else if (codeineTooltipTarget && !target) hideCodeineTooltip(true);
  });
  window.addEventListener("blur", () => hideCodeineTooltip(true));
  // Keep the bubble in sync with live labels (Play/Pause, Mute/Unmute) and hide it when chrome goes away.
  new MutationObserver(records => {
    if (!codeineTooltipTarget || !codeineTooltip.classList.contains("is-visible")) return;
    if (!codeineTooltipEligible(codeineTooltipTarget)) {
      hideCodeineTooltip(true);
      return;
    }
    if (records.some(record => record.target === codeineTooltipTarget)) {
      renderCodeineTooltipContent(codeineTooltipTarget);
      positionCodeineTooltip(codeineTooltipTarget);
    }
  }).observe(root, { subtree: true, attributes: true, attributeFilter: ["aria-label", "data-tooltip", "class", "hidden"] });
}


// CodeineXO: the player chrome never keeps keyboard focus, so keys always reach the player shortcuts.
// Panels and the quick menu keep normal focus behaviour.
const chromeNoFocusSelector = ".header, .progress, .center-controls, .skip-prompt, .opening-actions";
const chromeNoFocusExclusions = ".codeine-menu-items, .modal-layer";
const isChromeNoFocusTarget = element => Boolean(
  root.classList.contains("ui-codeinexo") &&
  element && element.closest &&
  element.closest(chromeNoFocusSelector) &&
  !element.closest(chromeNoFocusExclusions),
);
const isChromeNoFocusSlider = element => Boolean(element && element.tagName === "INPUT" && element.type === "range");

document.querySelectorAll(".header, .progress, .center-controls, .opening-actions").forEach(section => {
  section.querySelectorAll("button, input").forEach(control => {
    if (!control.closest(chromeNoFocusExclusions)) control.tabIndex = -1;
  });
});
const skipPromptButton = document.getElementById("skipPrompt");
if (skipPromptButton) skipPromptButton.tabIndex = -1;

// Stop buttons taking focus on press; clicks still fire.
document.addEventListener("mousedown", event => {
  const control = event.target.closest && event.target.closest("button");
  if (control && isChromeNoFocusTarget(control)) event.preventDefault();
}, true);
// Sliders need their default press to drag, so hand focus back once the drag ends.
const releaseChromeSliderFocus = () => {
  window.setTimeout(() => {
    if (isChromeNoFocusTarget(document.activeElement)) focusShortcutRoot();
  }, 0);
};
window.addEventListener("pointerup", releaseChromeSliderFocus, true);
window.addEventListener("pointercancel", releaseChromeSliderFocus, true);
// Anything that still lands on the chrome (programmatic focus) goes back to the player root.
document.addEventListener("focusin", event => {
  const target = event.target;
  if (!isChromeNoFocusTarget(target) || isChromeNoFocusSlider(target)) return;
  window.setTimeout(() => {
    if (document.activeElement === target) focusShortcutRoot();
  }, 0);
}, true);


setProgress(0, 0, 0);
focusShortcutRoot();
syncEyeFilterOverlay();
render();
syncSeekrPreviews();
refreshShortcutBadges();
send("controlsReady", 0);
// A freshly loaded page (new source, or a WebView reload) starts with the stats panel closed;
// tell the controller so it stops any stats polling left over from the previous page.
send("setPlaybackStatsVisible", 0);
