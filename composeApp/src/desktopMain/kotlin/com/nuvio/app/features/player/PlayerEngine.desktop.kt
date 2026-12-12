package com.nuvio.app.features.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.AppPresenceState
import com.nuvio.app.core.ui.LocalNuvioPlatformDensity
import com.nuvio.app.core.ui.PresenceSnapshot
import com.nuvio.app.features.player.desktop.DesktopHostOs
import com.nuvio.app.features.player.desktop.DesktopPlayerPictureInPicture
import com.nuvio.app.features.player.desktop.NativePlayerController
import com.nuvio.app.features.player.desktop.NativePlayerHost
import com.nuvio.app.features.player.desktop.NativeTransitionShield
import com.nuvio.app.features.player.desktop.desktopFullscreenChanges
import com.nuvio.app.features.audiosync.createDesktopAudioSyncFallback
import com.nuvio.app.features.autosync.AutoSyncMpvCoordinator
import com.nuvio.app.features.autosync.DesktopAutoSyncMpvPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger

internal object DesktopMainPlayerActivity {
    private val activeSurfaces = AtomicInteger(0)
    val isActive: Boolean
        get() = activeSurfaces.get() > 0

    fun acquire() {
        activeSurfaces.incrementAndGet()
    }

    fun release() {
        activeSurfaces.updateAndGet { current -> (current - 1).coerceAtLeast(0) }
    }
}

@Composable
actual fun PlatformPlayerSurface(
    sourceUrl: String,
    sourceAudioUrl: String?,
    sourceHeaders: Map<String, String>,
    sourceResponseHeaders: Map<String, String>,
    clearKeys: String?,
    externalSubtitles: List<com.nuvio.app.features.streams.StreamSubtitle>,
    streamType: String?,
    useYoutubeChunkedPlayback: Boolean,
    modifier: Modifier,
    playWhenReady: Boolean,
    initialPositionMs: Long?,
    initialPositionRequestKey: String?,
    resizeMode: PlayerResizeMode,
    playbackEngine: com.nuvio.app.features.player.AndroidPlaybackEngine?,
    useNativeController: Boolean,
    playerControlsState: PlayerControlsState,
    onPlayerControlsAction: (PlayerControlsAction) -> Boolean,
    onPlayerControlsEvent: (String, Double) -> Boolean,
    onPlayerControlsScrubChange: (Long) -> Boolean,
    onPlayerControlsScrubFinished: (Long) -> Boolean,
    onInitialPositionHandled: (key: String, handled: Boolean) -> Unit,
    onControllerReady: (PlayerEngineController) -> Unit,
    onSnapshot: (PlayerPlaybackSnapshot) -> Unit,
    onError: (String?) -> Unit,
    sourceAvailable: Boolean,
) {
    if (DesktopHostOs.current == DesktopHostOs.MACOS ||
        DesktopHostOs.current == DesktopHostOs.WINDOWS ||
        DesktopHostOs.current == DesktopHostOs.LINUX
    ) {
        NativePlayerSurface(
            sourceUrl = sourceUrl,
            sourceAudioUrl = sourceAudioUrl,
            sourceAvailable = sourceAvailable,
            sourceHeaders = sourceHeaders,
            clearKeys = clearKeys,
            externalSubtitles = externalSubtitles,
            modifier = modifier,
            playWhenReady = playWhenReady,
            resizeMode = resizeMode,
            initialPositionMs = initialPositionMs ?: 0L,
            initialPositionRequestKey = initialPositionRequestKey,
            playerControlsState = playerControlsState,
            useNativeController = useNativeController,
            onPlayerControlsAction = onPlayerControlsAction,
            onPlayerControlsEvent = onPlayerControlsEvent,
            onPlayerControlsScrubChange = onPlayerControlsScrubChange,
            onPlayerControlsScrubFinished = onPlayerControlsScrubFinished,
            onInitialPositionHandled = onInitialPositionHandled,
            onControllerReady = onControllerReady,
            onSnapshot = onSnapshot,
            onError = onError,
        )
        return
    }

    DesktopStubPlayerSurface(
        modifier = modifier,
        initialPositionRequestKey = initialPositionRequestKey,
        onInitialPositionHandled = onInitialPositionHandled,
        onControllerReady = onControllerReady,
        onSnapshot = onSnapshot,
    )
}

@Composable
private fun NativePlayerSurface(
    sourceUrl: String,
    sourceAudioUrl: String? = null,
    sourceAvailable: Boolean,
    sourceHeaders: Map<String, String>,
    clearKeys: String?,
    externalSubtitles: List<com.nuvio.app.features.streams.StreamSubtitle>,
    modifier: Modifier,
    playWhenReady: Boolean,
    resizeMode: PlayerResizeMode,
    initialPositionMs: Long,
    initialPositionRequestKey: String?,
    playerControlsState: PlayerControlsState,
    useNativeController: Boolean = true,
    onPlayerControlsAction: (PlayerControlsAction) -> Boolean,
    onPlayerControlsEvent: (String, Double) -> Boolean,
    onPlayerControlsScrubChange: (Long) -> Boolean,
    onPlayerControlsScrubFinished: (Long) -> Boolean,
    onInitialPositionHandled: (key: String, handled: Boolean) -> Unit,
    onControllerReady: (PlayerEngineController) -> Unit,
    onSnapshot: (PlayerPlaybackSnapshot) -> Unit,
    onError: (String?) -> Unit,
) {
    val platformDensity = LocalNuvioPlatformDensity.current
    val host = remember { NativePlayerHost() }
    val controller = remember(host) { NativePlayerController(host) }
    val hostFirstPaintComplete = remember { mutableStateOf(false) }
    val hostFirstFullSizePaintComplete = remember { mutableStateOf(false) }
    val playbackHeaders = remember(sourceHeaders) { sanitizePlaybackHeaders(sourceHeaders) }
    val latestExternalSubtitles = rememberUpdatedState(externalSubtitles)
    val autoSyncScope = rememberCoroutineScope()
    val autoSyncCoordinator = remember(sourceUrl, playbackHeaders, autoSyncScope) {
        val subtitleHeaders: (String) -> Map<String, String> = { subtitleUrl ->
            latestExternalSubtitles.value
                .firstOrNull { it.url == subtitleUrl }
                ?.headers
                .orEmpty()
        }
        AutoSyncMpvCoordinator(
            scope = autoSyncScope,
            sourceUrl = sourceUrl,
            sourceHeaders = playbackHeaders,
            getSubtitleHeaders = subtitleHeaders,
            getPreferredLanguage = { PlayerSettingsRepository.uiState.value.preferredSubtitleLanguage },
            platform = DesktopAutoSyncMpvPlatform,
            audioFallbackFactory = {
                createDesktopAudioSyncFallback(
                    scope = autoSyncScope,
                    controller = controller,
                    sourceUrl = sourceUrl,
                    sourceHeaders = playbackHeaders,
                    getSubtitleHeaders = subtitleHeaders,
                )
            },
        )
    }
    DisposableEffect(autoSyncCoordinator) {
        onDispose { autoSyncCoordinator.dispose() }
    }
    val readyController = remember(controller, autoSyncCoordinator) {
        // setSubtitleUri replaces the external subtitles, so the retimed copy takes the original's place.
        autoSyncCoordinator.wrap(controller) { _, path -> controller.setSubtitleUri(path) }
    }
    val latestControlsState = rememberUpdatedState(playerControlsState)
    val latestOnPlayerControlsAction = rememberUpdatedState(onPlayerControlsAction)
    val latestOnPlayerControlsEvent = rememberUpdatedState(onPlayerControlsEvent)
    val latestOnPlayerControlsScrubChange = rememberUpdatedState(onPlayerControlsScrubChange)
    val latestOnPlayerControlsScrubFinished = rememberUpdatedState(onPlayerControlsScrubFinished)
    val latestOnInitialPositionHandled = rememberUpdatedState(onInitialPositionHandled)
    val latestOnError = rememberUpdatedState(onError)
    val playerSettings by PlayerSettingsRepository.uiState.collectAsState()
    val decoderPriority = playerSettings.decoderPriority
    val nvidiaRtxSuperResolutionEnabled = playerSettings.nvidiaRtxSuperResolutionEnabled
    val animeUpscalerOption = playerSettings.animeUpscalerOption
    val animeUpscalerMode = playerSettings.animeUpscalerMode
    val svpMotionOption = playerSettings.svpMotionOption
    val playerUiScale = playerSettings.playerUiScale
    val playerAutoHideMode = playerSettings.playerAutoHideMode
    val nvidiaRtxHdrEnabled = playerSettings.nvidiaRtxHdrEnabled

    SideEffect {
        if (!sourceAvailable || !controller.isAttachedTo(sourceUrl, playbackHeaders)) {
            onSnapshot(PlayerPlaybackSnapshot(isLoading = true))
        }
        // Publish early for navigation's release barrier, but keep track restoration gated on
        // a loaded snapshot belonging to this source.
        onControllerReady(readyController)
    }

    DisposableEffect(host) {
        DesktopMainPlayerActivity.acquire()
        DesktopPlayerPictureInPicture.setHost(host)
        DesktopPlayerPictureInPicture.setController(controller)
        host.onDisplayableChanged = { displayable ->
            if (!displayable) {
                hostFirstPaintComplete.value = false
                hostFirstFullSizePaintComplete.value = false
            }
        }
        host.onFirstPaint = {
            hostFirstPaintComplete.value = true
        }
        host.onFirstFullSizePaint = {
            hostFirstFullSizePaintComplete.value = true
        }
        onDispose {
            DesktopMainPlayerActivity.release()
            DesktopPlayerPictureInPicture.release()
            host.onDisplayableChanged = null
            host.onFirstPaint = null
            host.onFirstFullSizePaint = null
        }
    }

    LaunchedEffect(controller) {
        controller.setControlCallbacks(
            onAction = { action -> latestOnPlayerControlsAction.value(action) },
            onEvent = { type, value -> latestOnPlayerControlsEvent.value(type, value) },
            onScrubChange = { positionMs -> latestOnPlayerControlsScrubChange.value(positionMs) },
            onScrubFinished = { positionMs -> latestOnPlayerControlsScrubFinished.value(positionMs) },
        )
    }

    DisposableEffect(controller) {
        onDispose { controller.dispose() }
    }

    // The controls overlay owns the player shortcuts. After alt-tab, desktop
    // window focus can return to the AWT/Compose host instead of the embedded
    // WebView, so explicitly hand keyboard focus back to the native controls
    // whenever the player window becomes active again.
    DisposableEffect(controller, hostFirstFullSizePaintComplete.value) {
        val uninstall = if (hostFirstFullSizePaintComplete.value) {
            controller.installWindowFocusForwarding()
        } else {
            null
        }
        onDispose { uninstall?.invoke() }
    }

    LaunchedEffect(host, useNativeController) {
        if (!useNativeController) {
            host.setControlsVisible(false)
        }
    }

    LaunchedEffect(controller, sourceAudioUrl) {
        if (!sourceAudioUrl.isNullOrBlank()) {
            controller.setAudioUri(sourceAudioUrl)
        }
    }

    LaunchedEffect(
        controller,
        sourceAvailable,
        sourceUrl,
        sourceAudioUrl,
        playbackHeaders,
        clearKeys,
        decoderPriority,
        nvidiaRtxSuperResolutionEnabled,
        nvidiaRtxHdrEnabled,
        hostFirstFullSizePaintComplete.value,
        initialPositionMs,
        initialPositionRequestKey,
    ) {
        if (!sourceAvailable || !hostFirstFullSizePaintComplete.value) {
            return@LaunchedEffect
        }
        delay(16L)
        controller.attach(
            sourceUrl = sourceUrl,
            sourceAudioUrl = sourceAudioUrl,
            sourceHeaders = playbackHeaders,
            lavfOptions = clearKeys?.let(::clearKeyLavfOptions).orEmpty(),
            playWhenReady = playWhenReady,
            initialPositionMs = initialPositionMs,
            decoderPriority = decoderPriority,
            nvidiaRtxSuperResolutionEnabled = nvidiaRtxSuperResolutionEnabled,
            nvidiaRtxHdrEnabled = nvidiaRtxHdrEnabled,
            onError = { message -> latestOnError.value(message) },
        )
        initialPositionRequestKey?.let { key ->
            latestOnInitialPositionHandled.value(key, initialPositionMs > 0L)
        }
    }

    LaunchedEffect(controller, sourceAvailable, playWhenReady) {
        if (!sourceAvailable) return@LaunchedEffect
        if (playWhenReady) {
            controller.play()
        } else {
            controller.pause()
        }
    }

    LaunchedEffect(controller, resizeMode) {
        controller.setResizeMode(resizeMode)
    }

    LaunchedEffect(controller, playerSettings.playbackBufferPreset) {
        controller.setPlaybackBufferPreset(playerSettings.playbackBufferPreset)
    }

    LaunchedEffect(controller, animeUpscalerOption, animeUpscalerMode, svpMotionOption, playerControlsState.mediaContentType) {
        controller.setVideoEnhancements(
            mediaContentType = playerControlsState.mediaContentType,
            animeUpscalerOption = animeUpscalerOption,
            animeUpscalerMode = animeUpscalerMode,
            svpMotionOption = svpMotionOption,
        )
    }

    LaunchedEffect(controller, playerControlsState, playerUiScale, playerAutoHideMode) {
        controller.updateControls(playerControlsState)
        DesktopPlayerPictureInPicture.setWindowTitle(playerControlsState.pipWindowTitle)
    }

    LaunchedEffect(controller) {
        DesktopPlayerPictureInPicture.changes.drop(1).collect {
            controller.updateControls(latestControlsState.value)
        }
    }

    val mprisPlayer = remember(controller) {
        if (DesktopHostOs.current == DesktopHostOs.LINUX) {
            LinuxMprisPlayer(onCommand = { command ->
                controller.dispatchMediaPlayback(
                    when (command) {
                        LinuxMediaCommand.Play -> true
                        LinuxMediaCommand.Pause, LinuxMediaCommand.Stop -> false
                        LinuxMediaCommand.PlayPause -> null
                    },
                )
            })
        } else {
            null
        }
    }

    DisposableEffect(mprisPlayer) {
        mprisPlayer?.start()
        onDispose { mprisPlayer?.close() }
    }

    LaunchedEffect(controller) {
        AppPresenceState.current.collect { snapshot ->
            val player = snapshot as? PresenceSnapshot.Player
            controller.setNowPlayingMetadata(player?.title, player?.episodeLabel, player?.posterUrl)
            mprisPlayer?.setMetadata(player?.title, player?.episodeLabel, player?.posterUrl)
        }
    }

    LaunchedEffect(controller) {
        desktopFullscreenChanges.drop(1).collect {
            controller.onDesktopFullscreenChanged()
        }
    }

    // Do not label snapshots or tracks from the outgoing native handle as the new episode.
    LaunchedEffect(controller, readyController, sourceAvailable, sourceUrl, playbackHeaders) {
        while (true) {
            if (sourceAvailable && controller.isAttachedTo(sourceUrl, playbackHeaders)) {
                onControllerReady(readyController)
                // Native reads block on libmpv; keep them off the UI thread.
                val (snapshot, paused) = withContext(Dispatchers.IO) {
                    controller.snapshot() to controller.isPausedForMediaControls()
                }
                // The source may have changed while reading: drop a snapshot from the outgoing handle.
                if (controller.isAttachedTo(sourceUrl, playbackHeaders)) {
                    onSnapshot(snapshot)
                    mprisPlayer?.setPlaying(!paused)
                }
            }
            delay(250L)
        }
    }

    val pipChanges by DesktopPlayerPictureInPicture.changes.collectAsState()
    val isInPip = pipChanges >= 0 && DesktopPlayerPictureInPicture.isEnabled

    val surfaceRevealReady = LocalPlayerSurfaceRevealReady.current
    // The native window paints solid black from the moment it is shown, while mpv and the controls page are still
    // starting. Keep it collapsed behind an app-drawn loading screen until the page reports its first painted frame.
    val controlsPainted = remember(host, sourceUrl) { mutableStateOf(false) }
    DisposableEffect(controller, controlsPainted) {
        controller.onControlsPainted = { controlsPainted.value = true }
        onDispose { controller.onControlsPainted = null }
    }
    LaunchedEffect(controlsPainted) {
        // Never strand the video behind the placeholder if the page cannot report back.
        delay(CONTROLS_PAINT_TIMEOUT_MS)
        controlsPainted.value = true
    }
    // On Back the player shuts down before navigation; park the window at once so the frozen last frame is not
    // left on screen meanwhile, and let the black player page fade away once the release completes.
    val releasingForNavigation by controller.releasingForNavigation.collectAsState()
    // Stop waiting for the page once there is no loading screen to show (loaded, failed, or turned off), so the
    // handshake never holds back the picture or an error.
    val revealWanted = !releasingForNavigation &&
        surfaceRevealReady && (controlsPainted.value || !playerControlsState.showOpeningOverlay)
    // Moving the parked window into view shows it black for a few frames while it repaints, and nothing inside the
    // app window can cover it. Hold a screenshot of the loading screen above the app window across the move instead.
    val revealShieldUp = remember(host) { mutableStateOf(false) }
    LaunchedEffect(revealWanted) {
        revealShieldUp.value = false
        if (!revealWanted) return@LaunchedEffect
        val shield = if (isInPip) null else NativeTransitionShield.cover(host)
        var fading = false
        try {
            if (shield != null) delay(REVEAL_SHIELD_SETTLE_MS)
            revealShieldUp.value = true
            if (shield != null) {
                delay(REVEAL_SHIELD_HOLD_MS)
                shield.fadeOut(REVEAL_SHIELD_FADE_MS)
                fading = true
            }
        } finally {
            // Cancelled before the fade (closing, or a new source parked the window again): drop it at once.
            if (!fading) shield?.dispose()
        }
    }
    val surfaceRevealed = revealWanted && revealShieldUp.value

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        // SwingPanel keeps the stable AWT host. PiP moves only the native player
        // surface to the independent window, so Compose never loses its host peer.
        CompositionLocalProvider(LocalDensity provides platformDensity) {
            SwingPanel(
                factory = { host },
                // Docked, the player page is parked off-screen at full size, so the host keeps its size and the video
                // comes back without a resize.
                modifier = if (isInPip && !DesktopPlayerPictureInPicture.isDocked) {
                    Modifier
                        .align(Alignment.BottomEnd)
                        .requiredSize(1.dp)
                } else if (hostFirstPaintComplete.value) {
                    Modifier
                        .fillMaxSize()
                        .then(
                            if (surfaceRevealed) Modifier else Modifier.layout { measurable, constraints ->
                                // Full size so the player is created and starts loading right away (attach waits
                                // for a full-size paint), but parked below the window with one row left on screen
                                // so it still receives paints, until the controls page has drawn its overlay.
                                val placeable = measurable.measure(constraints)
                                layout(placeable.width, placeable.height) {
                                    // The row is only needed for the host's first full-size paint, which unlocks
                                    // the attach. After that, and while closing, keep it off screen too: the controls
                                    // page is transparent until it draws its overlay, and the row would show the
                                    // video along the bottom edge.
                                    val parkedRow = if (
                                        releasingForNavigation ||
                                        controlsPainted.value ||
                                        hostFirstFullSizePaintComplete.value
                                    ) 0 else 1
                                    placeable.place(0, (placeable.height - parkedRow).coerceAtLeast(0))
                                }
                            }
                        )
                } else {
                    Modifier
                        .align(Alignment.BottomEnd)
                        .requiredSize(1.dp)
                },
                background = Color.Black,
            )
        }

        // The app-level loading cover stands in for the controls page until it has painted. It mirrors that page: no
        // loading screen when the loading overlay is turned off, and it drops at once while closing. The docked or
        // PiP player stays out of it, so it never hides another title's loading screen.
        PublishPlaybackLoadingCover(
            owner = PlaybackLoadingCoverOwner.PlayerSurface,
            mode = when {
                isInPip -> null
                releasingForNavigation || surfaceRevealed -> PlaybackLoadingCoverMode.Revealed
                playerControlsState.showOpeningOverlay -> PlaybackLoadingCoverMode.Show
                else -> null
            },
            artwork = playerControlsState.openingArtwork,
            logo = playerControlsState.openingLogo,
            title = playerControlsState.openingTitle,
            message = playerControlsState.openingMessage,
            progress = playerControlsState.openingProgress,
            onBack = { latestOnPlayerControlsAction.value(PlayerControlsAction.Back) },
        )

        // Placeholder overlay shown when video has moved to PiP window. The docked mini player only shows this page
        // for the moment it takes to move the video back on expand, so keep it plain black then.
        if (isInPip) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                if (!DesktopPlayerPictureInPicture.isDocked) Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp),
                ) {
                    Text(
                        text = playerControlsState.pipPlaceholderTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { DesktopPlayerPictureInPicture.clear() },
                    ) {
                        Text(playerControlsState.pipRestoreLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopStubPlayerSurface(
    modifier: Modifier,
    initialPositionRequestKey: String?,
    onInitialPositionHandled: (key: String, handled: Boolean) -> Unit,
    onControllerReady: (PlayerEngineController) -> Unit,
    onSnapshot: (PlayerPlaybackSnapshot) -> Unit,
) {
    val controller = remember { DesktopStubPlayerController() }

    LaunchedEffect(controller) {
        onControllerReady(controller)
        onSnapshot(PlayerPlaybackSnapshot(isLoading = false))
    }

    LaunchedEffect(initialPositionRequestKey) {
        initialPositionRequestKey?.let { key -> onInitialPositionHandled(key, false) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Desktop in-app playback is not available yet.",
            color = Color.White,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private class DesktopStubPlayerController : PlayerEngineController {
    override fun play() = Unit
    override fun pause() = Unit
    override fun seekTo(positionMs: Long) = Unit
    override fun seekBy(offsetMs: Long) = Unit
    override fun retry() = Unit
    override fun setPlaybackSpeed(speed: Float) = Unit
    override fun getAudioTracks(): List<AudioTrack> = emptyList()
    override fun getSubtitleTracks(): List<SubtitleTrack> = emptyList()
    override fun applyAudioLanguagePreferences(languages: List<String>) = Unit
    override fun selectAudioTrack(index: Int) = Unit
    override fun selectSubtitleTrack(index: Int) = Unit
    override fun setSubtitleUri(url: String) = Unit
    override fun clearExternalSubtitle() = Unit
    override fun clearExternalSubtitleAndSelect(trackIndex: Int) = Unit
}

private const val CONTROLS_PAINT_TIMEOUT_MS = 5_000L

/** Time for the reveal shield window to reach the screen before the player window moves under it. */
private const val REVEAL_SHIELD_SETTLE_MS = 50L

/** How long the shield stays fully up once the player window is in view, while its controls page repaints. */
private const val REVEAL_SHIELD_HOLD_MS = 250L

private const val REVEAL_SHIELD_FADE_MS = 150
