package com.nuvio.app.features.player.desktop

import androidx.compose.ui.graphics.Color
import co.touchlab.kermit.Logger
import com.nuvio.app.features.player.AnimeShaderProvider
import com.nuvio.app.features.player.EyeFilterShaderProvider
import com.nuvio.app.features.remote.RemotePlayerLink
import com.nuvio.app.features.player.AnimeUpscalerMode
import com.nuvio.app.features.player.AnimeUpscalerOption
import com.nuvio.app.features.player.MediaContentType
import com.nuvio.app.features.player.NightMode
import com.nuvio.app.features.player.PlayerAutoHideMode
import com.nuvio.app.features.player.PlayerSettingsRepository
import com.nuvio.app.features.player.SvpMotionOption
import com.nuvio.app.features.player.PlaybackBufferPreset
import com.nuvio.app.features.player.SvpProfile
import com.nuvio.app.features.player.SvpScriptProvider
import com.nuvio.app.features.player.PlayerControlAddonSubtitleItem
import com.nuvio.app.features.player.PlayerControlEpisodeItem
import com.nuvio.app.features.player.PlayerControlFilterItem
import com.nuvio.app.features.player.PlayerControlPartyState
import com.nuvio.app.features.player.PlayerControlSeasonItem
import com.nuvio.app.features.player.PlayerControlSourceItem
import com.nuvio.app.features.player.PlayerControlSubtitleCueItem
import com.nuvio.app.features.player.PlayerControlSubtitleLanguageItem
import com.nuvio.app.features.player.PlayerControlSubtitleOptionItem
import com.nuvio.app.features.player.AudioTrack
import com.nuvio.app.features.player.ImportedSubtitleFile
import com.nuvio.app.features.player.SubtitleImportBridge
import com.nuvio.app.features.player.findPreferredAudioTrackIndex
import com.nuvio.app.features.player.ParentalWarning
import com.nuvio.app.features.player.PlayerControlsAction
import com.nuvio.app.features.player.PlayerControlsState
import com.nuvio.app.features.player.PlayerEdgeButtonGeometry
import com.nuvio.app.features.player.PlayerEdgeButtonGeometryStore
import com.nuvio.app.features.player.PlayerChapter
import com.nuvio.app.features.player.PlayerEngineController
import com.nuvio.app.features.player.PlayerMediaInfo
import com.nuvio.app.features.player.mpvMediaInfo
import com.nuvio.app.features.player.PlayerPlaybackSnapshot
import com.nuvio.app.features.player.PlayerPlaybackStats
import com.nuvio.app.features.player.PlayerResizeMode
import com.nuvio.app.features.player.SUBTITLE_DELAY_MAX_MS
import com.nuvio.app.features.player.SUBTITLE_DELAY_MIN_MS
import com.nuvio.app.features.player.SubtitleColorSwatches
import com.nuvio.app.features.player.SubtitleFontResolver
import com.nuvio.app.features.player.SubtitleOutlineColorSwatches
import com.nuvio.app.features.player.SubtitleOutlineEffect
import com.nuvio.app.features.player.backgroundBoxColor
import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.storage.ProfileScopedKey
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.nuvio.app.features.streams.StreamSubtitle
import com.nuvio.app.features.addons.encodeUnsafeHttpUrlCharacters
import com.nuvio.app.features.player.SubtitleStyleState
import com.nuvio.app.features.player.SubtitleTrack
import com.nuvio.app.features.player.subtitleFormatBadgeForCodec
import com.nuvio.app.features.player.inferForcedSubtitleTrack
import com.nuvio.app.features.player.toStorageHexString
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.swing.Swing
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import okhttp3.Request
import nuvio.composeapp.generated.resources.Res
import nuvio.composeapp.generated.resources.hls_quality_title
import nuvio.composeapp.generated.resources.hls_quality_switching
import nuvio.composeapp.generated.resources.settings_playback_mpv_config_fallback
import nuvio.composeapp.generated.resources.settings_playback_mpv_night_filter_error
import nuvio.composeapp.generated.resources.player_shortcut_screenshot_failed
import nuvio.composeapp.generated.resources.player_shortcut_screenshot_saved
import nuvio.composeapp.generated.resources.debug_log_toast_off
import nuvio.composeapp.generated.resources.debug_log_toast_on
import org.jetbrains.compose.resources.getString
import java.awt.Component
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import javax.swing.SwingUtilities
import javax.swing.Timer
import kotlin.concurrent.Volatile

internal typealias NativePlayerCreate = (
    Long,
    String,
    String,
    Array<String>,
    String,
    Boolean,
    Long,
    String,
    Int,
    Boolean,
    Boolean,
    NativePlayerEventSink,
) -> Long

internal class NativePlayerController(
    private val host: NativePlayerHost,
    private val nativeCreate: NativePlayerCreate? = null,
    private val nativeDispose: (Long) -> Unit = NativePlayerBridge::dispose,
    private val nativeSeekTo: (Long, Long) -> Unit = NativePlayerBridge::seekTo,
    private val nativeSeekBy: (Long, Long) -> Unit = NativePlayerBridge::seekBy,
    private val nativePositionMs: (Long) -> Long = NativePlayerBridge::positionMs,
    private val nativeDurationMs: (Long) -> Long = { handle ->
        if (handle <= 0x10000L) 0L else runCatching { NativePlayerBridge.durationMs(handle) }.getOrDefault(0L)
    },
    private val isHostDisplayable: () -> Boolean = { host.isDisplayable },
    private val resolveHostView: () -> Long = { AwtNativeViewResolver.resolveNativeViewPointer(host) },
    private val createWaitTimeoutMs: Long = 5_000L,
    private val releaseTimeoutMs: Long = 10_000L,
    private val onCreateWaitCompleted: () -> Unit = {},
    private val nativeSetPlaybackBufferPreset: (Long, PlaybackBufferPreset) -> Unit = NativePlayerBridge::setPlaybackBufferPreset,
) : PlayerEngineController {
    private val hlsDeferredSubtitles = MutableStateFlow<List<StreamSubtitle>>(emptyList())
    override val engineStreamSubtitles: StateFlow<List<StreamSubtitle>> = hlsDeferredSubtitles.asStateFlow()

    /** The trimmed HLS master playing now; its variants back the player's Quality picker. */
    @Volatile
    private var hlsPrepared: HlsStartupTrim.Prepared? = null

    /**
     * Parallel-proxy session per native handle. A session is closed only after its handle's
     * native teardown ends, so mpv's last reads during shutdown do not fail.
     */
    private val parallelProxyTokens = java.util.concurrent.ConcurrentHashMap<Long, String>()

    private fun releaseParallelProxy(nativeHandle: Long) {
        ParallelStreamProxy.unregister(parallelProxyTokens.remove(nativeHandle))
    }

    /**
     * A quality switch resuming at [positionMs]. Until [replaced], the old file keeps playing as
     * usual; after it, snapshots hold [positionMs] until the new file has started ([fileStarted])
     * and plays near that position. [sinceNanos] times out whichever phase is current.
     */
    private class QualitySwitch(
        @Volatile var positionMs: Long,
        val durationMs: Long,
        @Volatile var sinceNanos: Long,
        val audioLabel: String?,
        val audioLanguage: String?,
    ) {
        @Volatile var replaced = false
        @Volatile var fileStarted = false
    }

    @Volatile
    private var qualitySwitch: QualitySwitch? = null

    @Volatile
    private var qualityPanelTitle: String? = null
    private var qualityPanelTitleRequested = false
    @Volatile private var shortcutLabels: com.nuvio.app.features.player.shortcuts.PlayerShortcutLabels? = null
    private var shortcutLabelsRequested = false
    private var shortcutsJsonCache: Pair<
        Triple<
            com.nuvio.app.features.player.shortcuts.PlayerKeymap,
            com.nuvio.app.features.player.shortcuts.PlayerShortcutSteps,
            com.nuvio.app.features.player.shortcuts.PlayerShortcutLabels?,
        >,
        String,
    >? = null

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
        val log = Logger.withTag("NativePlayerControls")

        const val LIVE_WATCHDOG_TICK_MS = 1_000L

        /** Cap on waiting for the previous player's teardown so a hung one cannot block playback. */
        const val TEARDOWN_WAIT_MS = 5_000L

        /** A keyframe resume may land a few seconds before the requested position. */
        const val QUALITY_SWITCH_LANDING_SLACK_MS = 6_000L
        const val QUALITY_SWITCH_TIMEOUT_MS = 20_000L

        @Volatile
        var rememberedVolumeLevel: Float = DesktopPlayerVolumeStorage.loadVolumeLevel() ?: 1f

        @Volatile
        var rememberedResizeMode: PlayerResizeMode = PlayerResizeMode.Fit

        val subtitleDownloadClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .addInterceptor(com.nuvio.app.core.network.DebugLogHttpInterceptor)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
        }
    }

    private data class ReleaseCallback(
        val onReleased: () -> Unit,
        val onFailed: (String) -> Unit,
    )

    @Volatile
    private var startupAudioLanguages: String = ""

    /** The title's saved audio track name; the HLS trim keeps that rendition when it has one. */
    @Volatile
    private var startupAudioName: String? = null

    private fun startupAudioLanguageList(): List<String> =
        startupAudioLanguages.split(',').map(String::trim).filter(String::isNotEmpty)

    private val _releasingForNavigation = MutableStateFlow(false)

    /** True from a Back request until its release fails; the host parks the video window meanwhile. */
    val releasingForNavigation: StateFlow<Boolean> = _releasingForNavigation.asStateFlow()

    private val lifecycleLock = Any()
    private val playerCommandDispatcher = Dispatchers.IO.limitedParallelism(1)
    @Volatile
    private var playerScope = CoroutineScope(SupervisorJob() + playerCommandDispatcher)
    @Volatile
    private var downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    private var inFlightSubtitleDownloadJob: Job? = null
    @Volatile
    private var cachedSubtitleTracks: List<NativeMpvTrack> = emptyList()
    @Volatile
    private var cachedAudioTracks: List<NativeMpvTrack> = emptyList()
    @Volatile
    private var pendingSubtitleUri: String? = null
    @Volatile
    private var pendingAudioUri: String? = null

    private fun ensureScopesActive() {
        synchronized(lifecycleLock) {
            if (!playerScope.isActive) {
                playerScope = CoroutineScope(SupervisorJob() + playerCommandDispatcher)
            }
            if (!downloadScope.isActive) {
                downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            }
        }
    }

    private fun cancelInFlightSubtitleDownload() {
        inFlightSubtitleDownloadJob?.cancel()
        inFlightSubtitleDownloadJob = null
    }

    private fun executePlayerCommand(action: (Long) -> Unit) {
        val current = handle.takeIf { it != 0L } ?: return
        val source = pendingSource
        ensureScopesActive()
        playerScope.launch {
            val activeHandle = handle.takeIf { it != 0L } ?: return@launch
            if (activeHandle != current || pendingSource !== source) return@launch
            action(activeHandle)
        }
    }

    private val stateReadLock = Any()
    private var currentNowPlayingTitle: String = ""
    private var currentNowPlayingSubtitle: String = ""
    private var currentArtworkUrl: String = ""

    @Volatile
    private var handle: Long = 0L
    private var playbackBufferPreset = PlayerSettingsRepository.uiState.value.playbackBufferPreset
    private var lastAppliedPlaybackBuffer: Pair<Long, PlaybackBufferPreset>? = null

    /** Native teardown of the previous player, if one is still running. */
    @Volatile
    private var disposeInFlight: Thread? = null

    @Volatile
    private var pendingSource: PendingSource? = null
    @Volatile
    private var attachedSource: PendingSource? = null

    fun isAttachedTo(sourceUrl: String, sourceHeaders: Map<String, String>): Boolean =
        synchronized(lifecycleLock) {
            val attached = attachedSource
            !releaseRequested && handle != 0L && attached != null && attached === pendingSource &&
                attached.sourceUrl == sourceUrl &&
                attached.requestedHeaders == DesktopPlaybackUserAgent.withDefaultUserAgent(sourceHeaders)
        }
    @Volatile
    private var fallbackUserAgentHostToRemember: String? = null
    @Volatile
    private var releaseRequested: Boolean = false
    val isReleasing: Boolean
        get() = releaseRequested
    private val createsInFlight = mutableSetOf<Thread>()
    private var createWaitInFlight: Thread? = null
    private val releaseCallbacks = mutableListOf<ReleaseCallback>()
    private var releaseInFlight: Thread? = null
    private var releaseTimedOut: Boolean = false
    private var terminalReleaseFailure: String? = null
    private var controlsState = PlayerControlsState()
    // Live TV: the handle running with live cache options, its rewind window, and the reconnect watchdog.
    @Volatile
    private var liveModeHandle: Long = 0L
    private var liveModeRewindSeconds: Int = -1
    private val liveReconnect = LiveReconnectPolicy()
    private var liveWatchdogJob: Job? = null
    /** Bumped on every live (re)start so the controls restart their live timeline. */
    private var liveSessionToken: Long = 0L
    /** Live or recorded, for the handle it was made for: manifest probe plus a growing-duration fallback. */
    @Volatile
    private var liveStreamDetection: Pair<Long, LiveStreamDetector>? = null
    private var pictureInPictureActive = false
    @Volatile
    private var currentVolumeLevel = rememberedVolumeLevel.coerceDesktopPlayerVolumeLevel(volumeLimit())
    private var pendingSubtitleDelayMs: Int? = null
    private var pendingSubtitleStyle: SubtitleStyleState? = null
    private var pendingUseLibass: Boolean = false
    private var mediaContentType: MediaContentType = MediaContentType.UNKNOWN
    private var animeUpscalerOption: AnimeUpscalerOption = AnimeUpscalerOption.OFF
    private var animeUpscalerMode: AnimeUpscalerMode = AnimeUpscalerMode.FAST
    private var svpMotionOption: SvpMotionOption = SvpMotionOption.AUTO
    private var overrideAnimeUpscaler: Boolean? = null
    private var overrideSvpProfile: String? = null
    @Volatile
    private var animeUpscalerActive: Boolean = false
    @Volatile
    private var isAutoBypassed: Boolean = false
    @Volatile
    private var svpActive: Boolean = false
    @Volatile
    private var currentSvpProfile: String = ""
    private var rememberedNightMode: NightMode = NightMode.OFF
    private var isPlaybackStatsActive: Boolean = false
    private data class MpvConfigSession(val snapshot: WindowsMpvConfig.Snapshot, val status: String)

    @Volatile
    private var mpvConfigSession: MpvConfigSession? = null
    private var currentPlaybackStats: JsonObject? = null
    private var statsJob: Job? = null
    private var lastSentControlsStructureKey: NativeControlsStructureKey? = null
    private var lastLoggedControlsSummary: String? = null
    private var lastEnhancementShadersKey: String? = null
    private var onAction: (PlayerControlsAction) -> Boolean = { false }
    private var onEvent: (String, Double) -> Boolean = { _, _ -> false }
    private var onScrubChange: (Long) -> Boolean = { false }
    private var onScrubFinished: (Long) -> Boolean = { false }

    /** Fired on the EDT once the controls page has painted its first opening overlay. */
    @Volatile
    var onControlsPainted: (() -> Unit)? = null
    private fun setPlaybackStatsActive(active: Boolean) {
        if (isPlaybackStatsActive == active) return
        isPlaybackStatsActive = active
        statsJob?.cancel()
        statsJob = null
        if (active) {
            ensureScopesActive()
            statsJob = playerScope.launch {
                while (isActive && isPlaybackStatsActive) {
                    val current = handle
                    val session = mpvConfigSession
                    if (current != 0L && session != null) {
                        val stats = runCatching {
                            NativePlayerBridge.windowsPlaybackStatsJson(current)?.let { Json.parseToJsonElement(it).jsonObject }
                        }.getOrNull()
                        val reopen = session.snapshot.needsReopen(WindowsMpvConfig.settings.value)
                        val parallel = ParallelStreamProxy.stats(parallelProxyTokens[current])
                        val job = coroutineContext[Job]
                        SwingUtilities.invokeLater {
                            if (!releaseRequested && isPlaybackStatsActive && statsJob === job &&
                                handle == current && mpvConfigSession === session
                            ) {
                                currentPlaybackStats = stats?.let {
                                    JsonObject(it + mapOf(
                                        "mpvConfigStatus" to JsonPrimitive(session.status),
                                        "mpvConfigReopen" to JsonPrimitive(reopen),
                                    ) + parallel.toStatsEntries())
                                }
                                lastSentControlsStructureKey = null
                                updateControls(controlsState)
                            }
                        }
                    }
                    delay(350L)
                }
            }
        } else {
            currentPlaybackStats = null
            lastSentControlsStructureKey = null
            updateControls(controlsState)
        }
    }

    fun attach(
        sourceUrl: String,
        sourceAudioUrl: String? = null,
        sourceHeaders: Map<String, String>,
        // libmpv `demuxer-lavf-o` value (ClearKey keys), empty for clear streams.
        lavfOptions: String = "",
        playWhenReady: Boolean,
        initialPositionMs: Long,
        decoderPriority: Int,
        nvidiaRtxSuperResolutionEnabled: Boolean,
        nvidiaRtxHdrEnabled: Boolean = false,
        disableAudio: Boolean = false,
        onError: (String?) -> Unit,
    ) {
        ensureScopesActive()
        pendingAudioUri = sourceAudioUrl
        val requestedHeaders = DesktopPlaybackUserAgent.withDefaultUserAgent(sourceHeaders)
        val fallbackFromHostCache = DesktopPlaybackUserAgent.usesFallbackForHost(sourceUrl, requestedHeaders)
        val sentHeaders = if (fallbackFromHostCache) {
            DesktopPlaybackUserAgent.withFallbackUserAgent(requestedHeaders)
        } else {
            requestedHeaders
        }
        fallbackUserAgentHostToRemember = null
        attachSource(
            PendingSource(
                sourceUrl = sourceUrl,
                sourceAudioUrl = sourceAudioUrl,
                headerLines = sentHeaders.toHeaderLines(),
                lavfOptions = lavfOptions,
                requestedHeaders = requestedHeaders,
                fallbackFromHostCache = fallbackFromHostCache,
                userAgentRetried = false,
                playWhenReady = playWhenReady,
                initialPositionMs = initialPositionMs.coerceAtLeast(0L),
                decoderPriority = decoderPriority,
                nvidiaRtxSuperResolutionEnabled = nvidiaRtxSuperResolutionEnabled,
                nvidiaRtxHdrEnabled = nvidiaRtxHdrEnabled,
                disableAudio = disableAudio,
                onError = onError,
            )
        )
    }

    private fun retryWithOtherUserAgent(source: PendingSource, httpStatus: Int?): Boolean {
        val retryHeaders = DesktopPlaybackUserAgent.retryHeaders(
            httpStatus = httpStatus,
            sentHeaders = source.headerLines.toHeaderMap(),
            requestedHeaders = source.requestedHeaders,
            fallbackFromHostCache = source.fallbackFromHostCache,
            alreadyRetried = source.userAgentRetried,
        ) ?: return false
        if (source.fallbackFromHostCache) {
            DesktopPlaybackUserAgent.forgetFallbackUserAgentHost(source.sourceUrl)
        }
        val positionMs = handle.takeIf { it != 0L }
            ?.let { current -> runCatching { NativePlayerBridge.positionMs(current) }.getOrNull() }
            ?.takeIf { it > 0L }
            ?: source.initialPositionMs
        log.w {
            "retrying source=${source.sourceUrl.toPlaybackLogKey()} with " +
                "${if (source.fallbackFromHostCache) "browser" else "fallback"} User-Agent after HTTP $httpStatus"
        }
        fallbackUserAgentHostToRemember = source.sourceUrl.takeIf { !source.fallbackFromHostCache }
        attachSource(
            source.copy(
                headerLines = retryHeaders.toHeaderLines(),
                fallbackFromHostCache = false,
                userAgentRetried = true,
                initialPositionMs = positionMs,
            )
        )
        return true
    }

    private fun attachSource(pending: PendingSource) {
        var terminalFailure: String? = null
        val accepted = synchronized(lifecycleLock) {
            when {
                releaseRequested -> false
                terminalReleaseFailure != null -> {
                    terminalFailure = terminalReleaseFailure
                    false
                }
                else -> {
                    pendingSource = pending
                    true
                }
            }
        }
        if (!accepted) {
            terminalFailure?.let { message -> SwingUtilities.invokeLater { pending.onError(message) } }
            return
        }
        log.d {
            "attach requested source=${pending.sourceUrl.toPlaybackLogKey()} headers=${pending.headerLines.size} " +
                "playWhenReady=${pending.playWhenReady} initialPositionMs=${pending.initialPositionMs} " +
                "decoderPriority=${pending.decoderPriority}"
        }
        host.onPeerReady = { attachPending() }
        if (isHostDisplayable()) {
            attachPending()
        }
    }

    private fun attachPending() {
        val pending = pendingSource ?: return
        SwingUtilities.invokeLater {
            val terminalFailure = synchronized(lifecycleLock) { terminalReleaseFailure }
            if (terminalFailure != null) {
                if (!releaseRequested && pendingSource === pending) pending.onError(terminalFailure)
                return@invokeLater
            }
            if (
                releaseRequested ||
                pendingSource !== pending ||
                !isHostDisplayable()
            ) {
                return@invokeLater
            }
            if (deferAttachUntilCreatesComplete()) return@invokeLater
            disposePlayerHandle()
            val teardown = disposeInFlight
            if (teardown == null || !teardown.isAlive) {
                createPlayer(pending)
                return@invokeLater
            }
            // The previous player is still tearing down natively. It owns child windows of this
            // same host, so creating the next one on top of it races its teardown and can leave the
            // new player wedged (controls never resized, playback never starts). Wait for it, but
            // off the EDT, because the teardown itself needs the EDT to keep pumping messages.
            Thread({
                runCatching { teardown.join(TEARDOWN_WAIT_MS) }
                val teardownCompleted = !teardown.isAlive
                SwingUtilities.invokeLater {
                    val terminalFailure = synchronized(lifecycleLock) { terminalReleaseFailure }
                    if (terminalFailure != null) {
                        if (!releaseRequested && pendingSource === pending) pending.onError(terminalFailure)
                        return@invokeLater
                    }
                    if (!releaseRequested && isHostDisplayable() && pendingSource === pending) {
                        if (teardownCompleted) {
                            createPlayer(pending)
                        } else {
                            log.w { "attach aborted because previous native teardown exceeded ${TEARDOWN_WAIT_MS}ms" }
                            if (!releaseRequested && pendingSource === pending) {
                                pending.onError("Previous player is still shutting down. Please try again.")
                            }
                        }
                    }
                }
            }, "nuvio-player-attach").apply {
                isDaemon = true
                start()
            }
        }
    }

    private fun deferAttachUntilCreatesComplete(): Boolean = synchronized(lifecycleLock) {
        createsInFlight.removeAll { worker -> !worker.isAlive }
        if (createsInFlight.isEmpty()) return@synchronized false
        if (createWaitInFlight?.isAlive == true) return@synchronized true
        val workers = createsInFlight.toList()
        val pendingAtWaitStart = pendingSource
        val worker = Thread({
            val deadlineNanos = System.nanoTime() + createWaitTimeoutMs * 1_000_000L
            var interrupted = false
            workers.forEach { create ->
                while (create.isAlive) {
                    val remainingNanos = deadlineNanos - System.nanoTime()
                    if (remainingNanos <= 0L) break
                    try {
                        val millis = (remainingNanos / 1_000_000L).coerceAtLeast(1L)
                        create.join(millis)
                    } catch (_: InterruptedException) {
                        interrupted = true
                    }
                }
            }
            if (interrupted) Thread.currentThread().interrupt()
            synchronized(lifecycleLock) {
                if (createWaitInFlight === Thread.currentThread()) createWaitInFlight = null
            }
            runCatching { onCreateWaitCompleted() }
            SwingUtilities.invokeLater {
                if (releaseRequested || !runCatching { isHostDisplayable() }.getOrDefault(false)) {
                    return@invokeLater
                }
                val (current, terminalFailure) = synchronized(lifecycleLock) {
                    createsInFlight.removeAll { create -> !create.isAlive }
                    pendingSource to terminalReleaseFailure
                }
                if (terminalFailure != null) {
                    current?.onError(terminalFailure)
                    return@invokeLater
                }
                val capturedCreatesRemain = workers.any { create -> create.isAlive }
                when {
                    current == null -> Unit
                    !capturedCreatesRemain -> attachPending()
                    current !== pendingAtWaitStart -> attachPending()
                    else -> current.onError("Previous player is still starting. Please try again.")
                }
            }
        }, "nuvio-player-create-wait").apply { isDaemon = true }
        createWaitInFlight = worker
        worker.start()
        true
    }

    private fun createPlayer(pending: PendingSource) {
        val terminalFailure = synchronized(lifecycleLock) { terminalReleaseFailure }
        if (terminalFailure != null) {
            if (!releaseRequested && pendingSource === pending) pending.onError(terminalFailure)
            return
        }
        // Resolving the AWT peer must happen on the EDT; everything after it must not.
        val hostViewPtr = runCatching { resolveHostView() }
            .getOrElse { error ->
                log.w(error) { "attach failed to resolve host source=${pending.sourceUrl.toPlaybackLogKey()}" }
                if (!releaseRequested && pendingSource === pending) pending.onError(error.message)
                return
            }
        val resolvedSource = if (pending.sourceUrl.startsWith("file:", ignoreCase = true)) {
            runCatching { java.io.File(java.net.URI(pending.sourceUrl)).absolutePath }.getOrElse {
                val stripped = pending.sourceUrl.replaceFirst(Regex("^file:/{1,3}", RegexOption.IGNORE_CASE), "")
                runCatching { java.net.URLDecoder.decode(stripped, "UTF-8") }.getOrDefault(stripped)
            }
        } else {
            pending.sourceUrl
        }

        // Native create blocks until the player's own UI thread finishes initialising, and that
        // thread creates child windows of the AWT host, which needs the EDT to keep pumping
        // messages. Creating on the EDT is therefore the same circular wait that the teardown had:
        // the app stops responding and Windows closes it as "stopped interacting" (Hang 1002).
        // Create off the EDT and come back to it for the parts that touch Swing state.
        val createWorker = Thread({
            val eventSink = object : NativePlayerEventSink {
                override fun onPlayerEvent(type: String, value: Double) {
                    SwingUtilities.invokeLater {
                        if (!releaseRequested && pendingSource === pending &&
                            (attachedSource === pending || type == "controlsUnavailable")
                        ) {
                            handlePlayerEvent(type, value)
                        }
                    }
                }

                // Windows reports load failures through windowsLoadErrorDetails; this only logs warnings.
                override fun onPlayerLog(prefix: String, level: Int, text: String) {
                    mpvDiagnosticLogLine(prefix, level, text)?.let { line -> log.w { line } }
                }
            }
            try {
                val config = if (nativeCreate == null && DesktopHostOs.current == DesktopHostOs.WINDOWS) {
                    WindowsMpvConfig.settings.value
                } else {
                    null
                }
                val parsed = config?.takeIf { it.enabled }?.let { WindowsMpvConfig.parse(it.text) }
                val create: NativePlayerCreate = nativeCreate ?: { host, source, audio, headers, lavf, play, position, controls, decoder, rtx, rtxHdr, sink ->
                    NativePlayerBridge.ensureLoaded()
                    if (config != null) {
                        val options = if (parsed == null) emptyArray()
                            else if (parsed.issues.isEmpty()) parsed.nativeOptions() else null
                        NativePlayerBridge.createWindows(
                            host, source, audio, headers, lavf, play, position, controls, decoder, rtx, rtxHdr, options,
                            startupAudioLanguages, sink,
                        )
                    } else {
                        NativePlayerBridge.create(host, source, audio, headers, lavf, play, position, controls, decoder, rtx, rtxHdr, sink)
                    }
                }
                // Windows only: play a local master trimmed to the top variant, and offer its
                // subtitle renditions as stream subtitles instead of opening them all up front.
                val hlsTrim = if (config != null) {
                    HlsStartupTrim.prepare(
                        resolvedSource,
                        pending.headerLines,
                        maxHeight = PlayerSettingsRepository.uiState.value.hlsMaxResolution,
                        audioLanguages = startupAudioLanguageList(),
                        audioName = startupAudioName,
                    )
                } else {
                    null
                }
                // Windows only: serve direct HTTP files through the parallel-connection proxy. Its one
                // probe also follows redirects, so it replaces the redirect check below.
                val playerSettings = PlayerSettingsRepository.uiState.value
                val parallelDecision = if (config != null && hlsTrim == null && playerSettings.parallelConnectionsEnabled) {
                    ParallelStreamProxy.register(resolvedSource, pending.headerLines, playerSettings.parallelConnectionCount)
                } else {
                    null
                }
                val parallelProxy = parallelDecision?.registration
                // Windows only: open a gateway's redirect target directly, so mpv's opens and
                // seeks do not each go through the gateway again (HLS sources are left as is).
                val playSource = when {
                    hlsTrim != null -> hlsTrim.localUrl
                    parallelProxy != null -> parallelProxy.localUrl
                    parallelDecision != null -> parallelDecision.directUrl ?: resolvedSource
                    config != null -> DirectSourceRedirect.resolve(resolvedSource, pending.headerLines)
                    else -> resolvedSource
                }
                if (pendingSource === pending) {
                    hlsDeferredSubtitles.value = hlsTrim?.subtitles.orEmpty()
                    hlsPrepared = hlsTrim
                    qualitySwitch = null
                }
                runCatching {
                    create(
                        hostViewPtr,
                        playSource,
                        pending.sourceAudioUrl.orEmpty(),
                        pending.headerLines.toTypedArray(),
                        pending.lavfOptions,
                        pending.playWhenReady,
                        pending.initialPositionMs,
                        NativePlayerBridge.controlsPageUrl,
                        pending.decoderPriority,
                        pending.nvidiaRtxSuperResolutionEnabled,
                        pending.nvidiaRtxHdrEnabled,
                        eventSink,
                    ).also { if (it == 0L) error("Native player did not return a handle.") }
                }.onSuccess { created ->
                    val usedDefaultConfig = config != null &&
                        runCatching { NativePlayerBridge.usedDefaultWindowsMpvConfig(created) }.getOrDefault(false)
                    val configSession = config?.let {
                        val status = when {
                            !it.enabled -> "off"
                            usedDefaultConfig -> "fallback"
                            parsed?.options.isNullOrEmpty() -> "empty"
                            else -> "loaded"
                        }
                        MpvConfigSession(it, status)
                    }
                    val accepted = synchronized(lifecycleLock) {
                        if (!releaseRequested && terminalReleaseFailure == null && pendingSource === pending) {
                            mpvConfigSession = configSession
                            handle = created
                            attachedSource = pending
                            lastAppliedPlaybackBuffer = null
                            liveStreamDetection = created to LiveStreamDetector()
                            // A new player may reuse a released one's address: never take it for one already in live mode.
                            liveModeHandle = 0L
                            liveModeRewindSeconds = -1
                            parallelProxy?.let { parallelProxyTokens[created] = it.token }
                            if (pending.disableAudio) {
                                runCatching { NativePlayerBridge.selectAudioTrack(created, -1) }
                            }
                            true
                        } else {
                            false
                        }
                    }
                    if (!accepted) {
                        runCatching { nativeDispose(created) }
                            .onFailure { error -> recordTerminalDisposeFailure(error, "superseded create", created) }
                        ParallelStreamProxy.unregister(parallelProxy?.token)
                        return@onSuccess
                    }
                    probeLiveManifest(created, resolvedSource, pending.headerLines)
                    SwingUtilities.invokeLater {
                        val shouldConfigure = synchronized(lifecycleLock) {
                            when {
                                handle != created -> false
                                pendingSource !== pending || !isHostDisplayable() -> {
                                    handle = 0L
                                    attachedSource = null
                                    lastSentControlsStructureKey = null
                                    startTrackedDisposeLocked(created)
                                    false
                                }
                                else -> true
                            }
                        }
                        if (!shouldConfigure) return@invokeLater
                        log.d {
                            "attach created handle=$created source=${resolvedSource.toPlaybackLogKey()} " +
                                "initialPositionMs=${pending.initialPositionMs}"
                        }
                        applyRememberedVolume()
                        updateControls(controlsState)
                        setResizeMode(rememberedResizeMode)
                        if (currentNowPlayingTitle.isNotEmpty() || currentArtworkUrl.isNotEmpty()) {
                            setNowPlayingMetadata(currentNowPlayingTitle, currentNowPlayingSubtitle, currentArtworkUrl)
                        }
                        applyPendingSubtitleSettings(created)
                        applyPlaybackBufferPreset(created)
                        pendingSubtitleUri?.let { setSubtitleUri(it) }
                        pendingAudioUri?.let { if (attachedSource?.sourceAudioUrl != it) setAudioUri(it) }
                        applyCoordinatedEnhancements(created)
                        applyNightMode(created, rememberedNightMode)
                        if (usedDefaultConfig) {
                            showMpvNotice(created) { getString(Res.string.settings_playback_mpv_config_fallback) }
                        }
                    }
                }.onFailure { error ->
                    ParallelStreamProxy.unregister(parallelProxy?.token)
                    log.w(error) { "attach failed source=${pending.sourceUrl.toPlaybackLogKey()}" }
                    SwingUtilities.invokeLater {
                        if (!releaseRequested && pendingSource === pending) pending.onError(error.message)
                    }
                }
            } finally {
                synchronized(lifecycleLock) {
                    createsInFlight.remove(Thread.currentThread())
                }
            }
        }, "nuvio-player-create").apply { isDaemon = true }
        var admissionFailure: String? = null
        val admitted = synchronized(lifecycleLock) {
            when {
                releaseRequested || pendingSource !== pending -> false
                terminalReleaseFailure != null -> {
                    admissionFailure = terminalReleaseFailure
                    false
                }
                else -> {
                    createsInFlight += createWorker
                    createWorker.start()
                    true
                }
            }
        }
        if (!admitted) {
            admissionFailure?.let { message ->
                SwingUtilities.invokeLater {
                    if (!releaseRequested && pendingSource === pending) pending.onError(message)
                }
            }
            return
        }
    }

    fun setControlCallbacks(
        onAction: (PlayerControlsAction) -> Boolean,
        onEvent: (String, Double) -> Boolean,
        onScrubChange: (Long) -> Boolean,
        onScrubFinished: (Long) -> Boolean,
    ) {
        this.onAction = onAction
        this.onEvent = onEvent
        this.onScrubChange = onScrubChange
        this.onScrubFinished = onScrubFinished
        log.d { "control callbacks attached handle=$handle" }
        host.onCursorActivity = {
            this.onEvent("cursorActivity", 0.0)
        }
    }

    // The embedded controls WebView can lose keyboard focus when the desktop
    // window is reactivated (for example after alt-tab). Re-apply native focus
    // whenever the host window gains focus. Returns the uninstaller; null until
    // the host is inside a window (the ancestor does not exist before first paint).
    fun installWindowFocusForwarding(): (() -> Unit)? {
        val window = SwingUtilities.getWindowAncestor(host) ?: return null
        val listener = object : WindowAdapter() {
            override fun windowGainedFocus(event: WindowEvent) {
                requestKeyboardFocus()
            }
        }
        window.addWindowFocusListener(listener)
        return { window.removeWindowFocusListener(listener) }
    }

    @Synchronized
    fun updateControls(state: PlayerControlsState) {
        host.setControlsVisible(state.controlsVisible)
        val currentHandle = handle
        val current = currentHandle.takeIf { it != 0L } ?: run {
            controlsState = state
            return
        }
        val limit = volumeLimit()
        val stateWithVolume = state.copy(
            maxVolumeLevel = limit,
            volumeLevel = resolveDesktopPlayerVolumeLevel(
                requestedLevel = state.volumeLevel,
                currentLevel = currentVolumeLevel,
                rememberedLevel = rememberedVolumeLevel,
                maxLevel = limit,
            ),
        )
        val stateWithEnhancements = stateWithVolume.copy(
            animeUpscalerActive = animeUpscalerActive,
            animeUpscalerEnabled = animeUpscalerActive,
            isAutoBypassed = isAutoBypassed,
            animeUpscalerOption = animeUpscalerOption,
            animeUpscalerModeIndex = animeUpscalerMode.index,
            svpMode = overrideSvpProfile ?: when (svpMotionOption) {
                SvpMotionOption.OFF -> "off"
                SvpMotionOption.AUTO -> "auto"
                SvpMotionOption.GLOBAL -> "global"
            },
            svpActive = svpActive,
            svpProfile = currentSvpProfile,
            svpAvailable = runCatching { NativePlayerBridge.isSvpAvailable() }.getOrDefault(false),
            mediaContentType = mediaContentType,
        )
        if (currentVolumeLevel > limit) {
            // Max volume was lowered: clamp the live and remembered level down.
            NativePlayerBridge.setVolume(current, limit)
            if (rememberedVolumeLevel > limit) {
                rememberedVolumeLevel = limit
                DesktopPlayerVolumeStorage.saveVolumeLevel(limit)
            }
        }
        currentVolumeLevel = stateWithEnhancements.volumeLevel ?: currentVolumeLevel
        controlsState = stateWithEnhancements
        syncLiveMode(current, stateWithEnhancements.playback.isLive)
        RemotePlayerLink.publish(this, stateWithEnhancements)
        val hlsQuality = currentHlsQualityControls()
        RemotePlayerLink.publishQuality(this, hlsQuality)
        val isBwActive = stateWithEnhancements.eyeFilterEnabled &&
            (stateWithEnhancements.eyeFilterColor.equals("BW", ignoreCase = true) || stateWithEnhancements.eyeFilterColor.equals("#BW", ignoreCase = true))
        val isGrainActive = PlayerSettingsRepository.uiState.value.grainFilterEnabled
        val desiredShadersKey = "$animeUpscalerActive-${animeUpscalerMode.index}-$isBwActive-$isGrainActive"
        if (desiredShadersKey != lastEnhancementShadersKey) {
            lastEnhancementShadersKey = desiredShadersKey
            applyCoordinatedEnhancements(current)
        }
        val isFullscreen = isDesktopAppFullscreen(SwingUtilities.getWindowAncestor(host))
        val currentUiScale = PlayerSettingsRepository.uiState.value.playerUiScale
        val structureKey = NativeControlsStructureKey(
            state = stateWithEnhancements.nativeControlsStructureKey(),
            isFullscreen = isFullscreen,
            isInPip = DesktopPlayerPictureInPicture.isEnabled,
            playerUiScale = currentUiScale,
            edgeButtonGeometry = PlayerEdgeButtonGeometryStore.current,
            hlsQuality = hlsQuality,
            shortcutsJson = currentShortcutsJson(),
            debugLogging = com.nuvio.app.core.diagnostics.DebugLog.isEnabled,
            liveSessionToken = liveSessionToken,
            liveRewindSeconds = PlayerSettingsRepository.uiState.value.liveRewindBufferSeconds,
        )
        if (structureKey == lastSentControlsStructureKey) return
        lastSentControlsStructureKey = structureKey
        // Position ticks every second; log only when something else in the summary changes.
        val controlsLogSummary = "handle=$current title=${stateWithEnhancements.title.take(40)} " +
            "duration=${stateWithEnhancements.durationMs} speed=${stateWithEnhancements.playbackSpeedLabel} " +
            "audioLabel=${stateWithEnhancements.audioLabel} subsLabel=${stateWithEnhancements.subtitlesLabel} " +
            "fullscreen=$isFullscreen " +
            "eyeFilter=${stateWithEnhancements.eyeFilterEnabled}/${stateWithEnhancements.eyeFilterColor}/${stateWithEnhancements.eyeFilterOpacity} " +
            "grain=${PlayerSettingsRepository.uiState.value.grainFilterEnabled} " +
            "upscaler=${stateWithEnhancements.animeUpscalerOption}/bypassed=${stateWithEnhancements.isAutoBypassed} " +
            "svp=${stateWithEnhancements.svpMode} nightMode=${stateWithEnhancements.audioNightMode}"
        if (controlsLogSummary != lastLoggedControlsSummary) {
            lastLoggedControlsSummary = controlsLogSummary
            log.d { "updateControls $controlsLogSummary pos=${stateWithEnhancements.positionMs}" }
        }
        val stateToSend = stateWithEnhancements.copy(
            closeModalsToken = stateWithEnhancements.closeModalsToken + remoteCloseCount,
        )
        val controlsJson = stateToSend.toControlsJson(isFullscreen, ::refreshControlsForImage, currentPlaybackStats)
            .dropLast(1) + ",\"remoteClick\":${JsonPrimitive(remoteClickTarget)},\"remoteClickToken\":$remoteClickCount" +
            structureKey.hlsQuality.toJsonFields() + ",\"shortcuts\":" + structureKey.shortcutsJson +
            ",\"debugLogging\":${structureKey.debugLogging}" +
            ",\"liveSessionToken\":${structureKey.liveSessionToken},\"liveRewindMs\":${structureKey.liveRewindSeconds * 1000L}}"
        NativePlayerBridge.updateControls(current, controlsJson)
    }

    /** Keymap, step sizes and cheat sheet for the controls script. */
    private fun currentShortcutsJson(): String {
        val labels = shortcutLabels
        if (labels == null && !shortcutLabelsRequested) {
            shortcutLabelsRequested = true
            playerScope.launch {
                shortcutLabels = runCatching { com.nuvio.app.features.player.shortcuts.PlayerShortcutLabels.load() }
                    .onFailure { log.w(it) { "Failed to load shortcut labels" } }
                    .getOrNull()
                SwingUtilities.invokeLater { refreshControlsForQuality() }
            }
        }
        val keymap = com.nuvio.app.features.player.shortcuts.PlayerShortcutSettings.keymap.value
        val steps = com.nuvio.app.features.player.shortcuts.PlayerShortcutSettings.steps.value
        val inputs = Triple(keymap, steps, labels)
        // Controls update many times a second during playback; rebuild only when an input changed.
        shortcutsJsonCache?.let { (cachedInputs, json) -> if (cachedInputs == inputs) return json }
        val json = com.nuvio.app.features.player.shortcuts.playerShortcutsJson(keymap, steps, labels)
        shortcutsJsonCache = inputs to json
        return json
    }

    /** Quality picker state; kept off [PlayerControlsState], whose constructor is at the JVM parameter limit. */
    private fun currentHlsQualityControls(): HlsQualityControls {
        val prepared = hlsPrepared
        val title = qualityPanelTitle ?: run {
            if (!qualityPanelTitleRequested) {
                qualityPanelTitleRequested = true
                playerScope.launch {
                    qualityPanelTitle = runCatching { getString(Res.string.hls_quality_title) }.getOrDefault("Quality")
                    SwingUtilities.invokeLater { refreshControlsForQuality() }
                }
            }
            "Quality"
        }
        return HlsQualityControls(
            options = prepared?.let { hlsQualityOptions(it.variants) }.orEmpty(),
            selectedIndex = prepared?.let { selectedQualityOption(it) } ?: -1,
            switching = qualitySwitch != null,
            title = title,
            audioTracks = prepared?.let(::hlsAudioTracks).orEmpty(),
        )
    }

    /** All renditions of the playing audio group, when the trimmed master kept one of several. */
    private fun hlsAudioTracks(prepared: HlsStartupTrim.Prepared): List<AudioTrack>? {
        if (prepared.audioRenditions.size <= 1) return null
        return prepared.audioRenditions.map { rendition ->
            AudioTrack(
                index = rendition.index,
                id = "hls-audio-${rendition.index}",
                label = rendition.name ?: rendition.language ?: "Audio ${rendition.index + 1}",
                language = rendition.language,
                isSelected = rendition.index == prepared.selectedAudioIndex,
            )
        }
    }

    /** Each phone remote "close" bumps the token the controls page watches to close its open panel. */
    private var remoteCloseCount = 0L

    /** A control message from the phone remote, handled like one from the on-screen controls. */
    fun remoteEvent(type: String, value: Double) {
        SwingUtilities.invokeLater {
            if (type == "skipInterval" &&
                (!controlsState.skipPromptVisible || value != controlsState.skipPromptEndMs.toDouble())
            ) return@invokeLater
            handlePlayerEvent(type, value)
        }
    }

    fun closeRemotePanels() {
        SwingUtilities.invokeLater {
            remoteCloseCount++
            lastSentControlsStructureKey = null
            updateControls(controlsState)
        }
    }

    /** The phone remote clicks the on-screen control with this element id, e.g. to open its panel. */
    private var remoteClickTarget = ""
    private var remoteClickCount = 0L

    fun remoteClick(elementId: String) {
        SwingUtilities.invokeLater {
            remoteClickTarget = elementId
            remoteClickCount++
            lastSentControlsStructureKey = null
            updateControls(controlsState)
        }
    }

    private fun refreshControlsForImage() {
        SwingUtilities.invokeLater {
            if (releaseRequested) return@invokeLater
            lastSentControlsStructureKey = null
            updateControls(controlsState)
        }
    }

    fun onDesktopFullscreenChanged() {
        lastSentControlsStructureKey = null
        updateControls(controlsState)
        requestKeyboardFocus()
    }

    fun reparentSurface(host: Component): Boolean {
        val current = handle.takeIf { it != 0L } ?: return false
        if (!host.isDisplayable) return false
        val pointer = runCatching { AwtNativeViewResolver.resolveNativeViewPointer(host) }
            .onFailure { error -> log.w(error) { "failed to resolve PiP native host ${host.javaClass.name}" } }
            .getOrNull() ?: return false
        return NativePlayerBridge.reparentSurface(current, pointer)
    }

    fun layoutNativeSubviews() {
        val current = handle.takeIf { it != 0L } ?: return
        NativePlayerBridge.layoutNativeSubviews(current)
    }

    override fun requestKeyboardFocus() {
        SwingUtilities.invokeLater {
            val current = handle.takeIf { it != 0L } ?: return@invokeLater
            if (DesktopPlayerPictureInPicture.isEnabled) {
                val pip = DesktopPlayerPictureInPicture.pipWindow
                // Never pull keyboard focus out of the page the user is browsing into the docked mini player.
                if (DesktopPlayerPictureInPicture.isDocked && pip?.window?.isFocused != true) return@invokeLater
                pip?.videoHolderPanel?.requestFocusInWindow()
                NativePlayerBridge.requestFocus(current)
                return@invokeLater
            }
            if (!isHostDisplayable()) return@invokeLater
            val window = SwingUtilities.getWindowAncestor(host)
            if (window != null && !window.isFocused) {
                window.toFront()
                window.requestFocus()
            }
            if (!host.requestFocusInWindow()) {
                host.requestFocus()
            }
            NativePlayerBridge.requestFocus(current)
        }
    }

    fun setNowPlayingMetadata(title: String?, subtitle: String?, artworkUrl: String?) {
        if (DesktopHostOs.current != DesktopHostOs.MACOS) return
        currentNowPlayingTitle = title.orEmpty()
        currentNowPlayingSubtitle = subtitle.orEmpty()
        currentArtworkUrl = artworkUrl.orEmpty()
        handle.takeIf { it != 0L }?.let { current ->
            NativePlayerBridge.setNowPlayingMetadata(
                current,
                currentNowPlayingTitle,
                currentNowPlayingSubtitle,
                currentArtworkUrl,
            )
        }
    }

    fun isPausedForMediaControls(): Boolean = readState(true) { current ->
        NativePlayerBridge.isPaused(current) || NativePlayerBridge.isEnded(current)
    }

    fun dispatchMediaPlayback(play: Boolean?) {
        SwingUtilities.invokeLater {
            if (handle == 0L || releaseRequested) return@invokeLater
            val paused = runCatching { NativePlayerBridge.isPaused(handle) }.getOrDefault(true)
            if (play == null || play == paused) {
                handlePlayerEvent("keyboardToggle", 0.0)
            }
        }
    }

    @Synchronized
    fun setResizeMode(mode: PlayerResizeMode) {
        rememberedResizeMode = mode
        applyResizeMode()
    }

    @Synchronized
    fun setPictureInPictureActive(active: Boolean) {
        pictureInPictureActive = active
        applyResizeMode()
    }

    private fun applyResizeMode() {
        val mode = desktopEffectiveResizeMode(rememberedResizeMode, pictureInPictureActive)
        handle.takeIf { it != 0L }?.let { current ->
            NativePlayerBridge.setResizeMode(
                handle = current,
                mode = when (mode) {
                    PlayerResizeMode.Fit -> 0
                    PlayerResizeMode.Fill -> 1
                    PlayerResizeMode.Zoom -> 2
                    PlayerResizeMode.Stretch -> 3
                    PlayerResizeMode.SlightZoom -> 4
                    PlayerResizeMode.CinemaZoom -> 5
                    PlayerResizeMode.FitHeight -> 6
                    PlayerResizeMode.FitWidth -> 7
                },
            )
        }
    }

    fun setAnimeUpscaler(enabled: Boolean, mode: AnimeUpscalerMode) {
        animeUpscalerOption = if (enabled) AnimeUpscalerOption.ALWAYS_ON else AnimeUpscalerOption.OFF
        animeUpscalerMode = mode
        overrideAnimeUpscaler = enabled
        handle.takeIf { it != 0L }?.let { current ->
            applyCoordinatedEnhancements(current)
        }
    }

    fun setVideoEnhancements(
        mediaContentType: MediaContentType,
        animeUpscalerOption: AnimeUpscalerOption,
        animeUpscalerMode: AnimeUpscalerMode,
        svpMotionOption: SvpMotionOption,
    ) {
        this.mediaContentType = mediaContentType
        this.animeUpscalerOption = animeUpscalerOption
        this.animeUpscalerMode = animeUpscalerMode
        this.svpMotionOption = svpMotionOption
        handle.takeIf { it != 0L }?.let { current ->
            applyCoordinatedEnhancements(current)
        }
    }

    fun setPlaybackBufferPreset(preset: PlaybackBufferPreset) = synchronized(lifecycleLock) {
        playbackBufferPreset = preset
        handle.takeIf { it != 0L }?.let(::applyPlaybackBufferPreset)
    }

    private fun applyPlaybackBufferPreset(target: Long) = synchronized(lifecycleLock) {
        if (handle != target || releaseRequested || liveModeHandle == target) return@synchronized
        val update = target to playbackBufferPreset
        if (lastAppliedPlaybackBuffer == update) return@synchronized
        runCatching { nativeSetPlaybackBufferPreset(target, playbackBufferPreset) }
            .onSuccess { lastAppliedPlaybackBuffer = update }
            .onFailure { log.w(it) { "Failed to update playback buffer handle=$target" } }
    }

    /**
     * Puts [current] into live mode (live cache window, reconnect watchdog) while the app says the
     * playback is live, and back to the normal cache when an item it took for live turns out to be
     * a recording. Windows only: the live options go through mpv commands.
     */
    private fun syncLiveMode(current: Long, live: Boolean) {
        if (DesktopHostOs.current != DesktopHostOs.WINDOWS) return
        val rewindSeconds = PlayerSettingsRepository.uiState.value.liveRewindBufferSeconds
        if (live) {
            if (liveModeHandle == current && liveModeRewindSeconds == rewindSeconds) return
            val newSession = liveModeHandle != current
            liveModeHandle = current
            liveModeRewindSeconds = rewindSeconds
            LiveCacheWindow.forRewindSeconds(rewindSeconds).mpvProperties().forEach { (name, value) ->
                runCatching { NativePlayerBridge.windowsCommand(current, arrayOf("set", name, value)) }
                    .onFailure { log.w(it) { "live option $name failed handle=$current" } }
            }
            log.d { "live mode on handle=$current rewindSeconds=$rewindSeconds" }
            if (newSession) {
                liveSessionToken += 1
                startLiveWatchdog(current)
            }
        } else if (liveModeHandle == current) {
            liveModeHandle = 0L
            liveModeRewindSeconds = -1
            liveWatchdogJob?.cancel()
            liveWatchdogJob = null
            runCatching { NativePlayerBridge.windowsCommand(current, arrayOf("set", "force-seekable", "yes")) }
            lastAppliedPlaybackBuffer = null
            applyPlaybackBufferPreset(current)
            log.d { "live mode off handle=$current" }
        }
    }

    private fun startLiveWatchdog(target: Long) {
        liveWatchdogJob?.cancel()
        liveReconnect.reset()
        ensureScopesActive()
        liveWatchdogJob = playerScope.launch {
            while (isActive) {
                delay(LIVE_WATCHDOG_TICK_MS)
                val sample = readState<LiveReconnectPolicy.Sample?>(null) { current ->
                    if (current != target) return@readState null
                    LiveReconnectPolicy.Sample(
                        isLoading = NativePlayerBridge.isLoading(current),
                        isPaused = NativePlayerBridge.isPaused(current),
                        isEnded = NativePlayerBridge.isEnded(current),
                        positionMs = NativePlayerBridge.positionMs(current),
                    )
                }
                val keepGoing = withContext(Dispatchers.Swing) {
                    if (releaseRequested || handle != target || liveModeHandle != target) return@withContext false
                    if (sample != null) {
                        when (val action = liveReconnect.onSample(sample, System.currentTimeMillis())) {
                            is LiveReconnectPolicy.Action.Reconnect -> reconnectLive(target, action.attempt)
                            LiveReconnectPolicy.Action.GiveUp -> giveUpLive(target)
                            LiveReconnectPolicy.Action.Recovered -> log.d { "live stream recovered handle=$target" }
                            LiveReconnectPolicy.Action.None -> Unit
                        }
                    }
                    true
                }
                if (!keepGoing) break
            }
        }
    }

    /** Reads the source's manifest beside playback; the answer reaches the app through the next snapshot. */
    private fun probeLiveManifest(target: Long, sourceUrl: String, headerLines: List<String>) {
        ensureScopesActive()
        playerScope.launch(Dispatchers.IO) {
            val verdict = LiveManifestProbe.probe(sourceUrl, headerLines) ?: return@launch
            val detection = liveStreamDetection?.takeIf { it.first == target } ?: return@launch
            detection.second.manifestVerdict = verdict
            log.d { "manifest says ${if (verdict) "live" else "recorded"} handle=$target" }
        }
    }

    /** True when the live watchdog takes a failed (re)open over from the normal error path. */
    private fun handleLiveLoadFailure(): Boolean {
        val current = handle
        if (current == 0L || liveModeHandle != current) return false
        val handled = liveReconnect.onLoadFailed(System.currentTimeMillis())
        if (handled) log.w { "live stream failed to open; retrying handle=$current" }
        return handled
    }

    private fun reconnectLive(target: Long, attempt: Int) {
        val source = attachedSource ?: return
        // The trimmed master is served locally and stays valid; otherwise reopen the original URL,
        // which also re-resolves a gateway's short-lived redirect.
        val url = hlsPrepared?.localUrl ?: source.sourceUrl
        log.w { "live stream stalled; reconnect attempt=$attempt handle=$target" }
        liveSessionToken += 1
        controlsState = controlsState.copy(
            notificationMessage = controlsState.playback.liveLabels.reconnecting,
            notificationToken = System.currentTimeMillis(),
        )
        updateControls(controlsState)
        val replaced = runCatching { NativePlayerBridge.replaceSource(target, url, 0L) }
            .onFailure { error -> log.w(error) { "live reconnect failed handle=$target" } }
            .getOrDefault(false)
        if (!replaced) liveReconnect.onLoadFailed(System.currentTimeMillis())
    }

    private fun giveUpLive(target: Long) {
        log.w { "live stream lost; giving up handle=$target" }
        liveWatchdogJob?.cancel()
        liveWatchdogJob = null
        val source = pendingSource ?: return
        source.onError(controlsState.playback.liveLabels.streamLost)
    }

    private fun computeUpscalerState(): Pair<Boolean, Boolean> {
        if (overrideAnimeUpscaler != null) {
            val active = overrideAnimeUpscaler == true
            return Pair(active, false)
        }
        return when (animeUpscalerOption) {
            AnimeUpscalerOption.OFF -> Pair(false, false)
            AnimeUpscalerOption.ALWAYS_ON -> Pair(true, false)
            AnimeUpscalerOption.AUTO -> {
                when (mediaContentType) {
                    MediaContentType.ANIME, MediaContentType.CARTOON -> Pair(true, false)
                    MediaContentType.LIVE_ACTION, MediaContentType.UNKNOWN -> Pair(false, true)
                }
            }
        }
    }

    private fun computeSvpState(): Pair<Boolean, String> {
        val resolvedMode = overrideSvpProfile ?: when (svpMotionOption) {
            SvpMotionOption.OFF -> "off"
            SvpMotionOption.AUTO -> "auto"
            SvpMotionOption.GLOBAL -> "global"
        }
        return when (resolvedMode) {
            "off" -> Pair(false, "")
            "anime" -> Pair(true, "anime")
            "cinema" -> Pair(true, "cinema")
            "auto" -> {
                if (mediaContentType == MediaContentType.ANIME || mediaContentType == MediaContentType.CARTOON) {
                    Pair(true, "anime")
                } else {
                    Pair(false, "")
                }
            }
            "global" -> {
                if (mediaContentType == MediaContentType.ANIME || mediaContentType == MediaContentType.CARTOON) {
                    Pair(true, "anime")
                } else {
                    Pair(true, "cinema")
                }
            }
            else -> Pair(false, "")
        }
    }

    private fun applyCoordinatedEnhancements(targetHandle: Long) {
        val (upscalerActive, autoBypassed) = computeUpscalerState()
        animeUpscalerActive = upscalerActive
        isAutoBypassed = autoBypassed

        val isSvpRuntimeAvailable = runCatching { NativePlayerBridge.isSvpAvailable() }.getOrDefault(false)
        val (rawSvpIsActive, svpProf) = computeSvpState()
        val svpIsActive = rawSvpIsActive && isSvpRuntimeAvailable
        svpActive = svpIsActive
        currentSvpProfile = if (isSvpRuntimeAvailable) svpProf else ""

        val shaderPaths = mutableListOf<String>()
        if (upscalerActive) {
            AnimeShaderProvider.getShaderPath(animeUpscalerMode)?.let { shaderPaths.add(it) }
        }
        val isBwActive = controlsState.eyeFilterEnabled &&
            (controlsState.eyeFilterColor.equals("BW", ignoreCase = true) || controlsState.eyeFilterColor.equals("#BW", ignoreCase = true))
        if (isBwActive) {
            EyeFilterShaderProvider.getBwShaderPath()?.let { shaderPaths.add(it) }
        }
        if (PlayerSettingsRepository.uiState.value.grainFilterEnabled) {
            EyeFilterShaderProvider.getGrainShaderPath()?.let { shaderPaths.add(it) }
        }
        runCatching {
            val paths = shaderPaths.filter { it.isNotBlank() }
            if (DesktopHostOs.current == DesktopHostOs.WINDOWS) {
                check(NativePlayerBridge.setWindowsGlslShaders(targetHandle, paths.toTypedArray()))
            } else {
                NativePlayerBridge.setGlslShaders(targetHandle, paths.joinToString(java.io.File.pathSeparator))
            }
        }.onFailure { error ->
            log.w(error) { "Failed to set GLSL shaders handle=$targetHandle active=$upscalerActive mode=$animeUpscalerMode" }
        }

        val scriptPath = if (svpIsActive && svpProf.isNotEmpty()) {
            val prof = if (svpProf == "cinema") SvpProfile.CINEMA else SvpProfile.ANIME
            SvpScriptProvider.getScriptPath(prof).orEmpty()
        } else {
            ""
        }
        val svpEnabled = svpIsActive && scriptPath.isNotEmpty()
        runCatching {
            NativePlayerBridge.setSvpFilter(targetHandle, svpEnabled, scriptPath)
        }.onFailure { error ->
            log.w(error) { "Failed to set SVP filter handle=$targetHandle enabled=$svpEnabled script=$scriptPath" }
        }

        lastSentControlsStructureKey = null
        updateControls(controlsState)
    }

    override val supportsNightMode: Boolean get() = true

    override fun setNightMode(mode: NightMode) {
        rememberedNightMode = mode
        handle.takeIf { it != 0L }?.let { current ->
            applyNightMode(current, mode)
        }
    }

    private fun applyNightMode(targetHandle: Long, mode: NightMode) {
        val filter = nightModeAudioFilter(mode)
        runCatching {
            if (DesktopHostOs.current == DesktopHostOs.WINDOWS) {
                if (!NativePlayerBridge.setWindowsAudioNightFilter(targetHandle, filter)) {
                    showMpvNotice(targetHandle) { getString(Res.string.settings_playback_mpv_night_filter_error) }
                }
            } else {
                NativePlayerBridge.setAudioFilter(targetHandle, filter)
            }
        }.onFailure { error ->
            log.w(error) { "Failed to set audio filter handle=$targetHandle mode=$mode" }
        }
    }

    private fun showMpvNotice(targetHandle: Long, message: suspend () -> String) {
        playerScope.launch {
            val text = message()
            SwingUtilities.invokeLater {
                if (handle == targetHandle && handle != 0L) {
                    updateControls(controlsState.copy(notificationMessage = text, notificationToken = System.currentTimeMillis()))
                }
            }
        }
    }

    /** mpv ended the file with an error: show why on the playback error screen, as the mobile app does. */
    private fun reportLoadFailure() {
        val targetHandle = handle
        val source = pendingSource
        if (targetHandle == 0L || source == null) return
        playerScope.launch {
            val details = runCatching { NativePlayerBridge.windowsLoadErrorDetails(targetHandle) }.getOrNull()
            val httpStatus = mpvLoadErrorHttpStatus(details)
            val retried = httpStatus != null && withContext(Dispatchers.Swing) {
                !releaseRequested && handle == targetHandle && pendingSource === source &&
                    retryWithOtherUserAgent(source, httpStatus)
            }
            if (retried) return@launch
            val message = mpvLoadErrorMessage(details) { name ->
                runCatching { NativePlayerBridge.stringProperty(targetHandle, name) }.getOrNull()
            }
            log.w { "Playback failed handle=$targetHandle: ${message.replace('\n', ' ')}" }
            SwingUtilities.invokeLater {
                if (!releaseRequested && handle == targetHandle && pendingSource === source) source.onError(message)
            }
        }
    }

    private fun runShortcutCommand(vararg args: String): Boolean {
        val current = handle
        if (current == 0L || DesktopHostOs.current != DesktopHostOs.WINDOWS) return false
        return runCatching { NativePlayerBridge.windowsCommand(current, arrayOf(*args)) }
            .onFailure { log.w(it) { "mpv command ${args.firstOrNull()} failed" } }
            .getOrDefault(false)
    }

    private fun takeScreenshot() {
        val current = handle
        val directory = java.io.File(PicturesFolder.directory, "NuvioCodeineXO")
        val safeTitle = controlsState.title.replace(Regex("[\\\\/:*?\"<>|]"), "").trim().take(60).ifEmpty { "screenshot" }
        val stamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))
        val file = java.io.File(directory, "$safeTitle-$stamp.png")
        val saved = directory.mkdirs().let { directory.isDirectory } &&
            runShortcutCommand("screenshot-to-file", file.absolutePath, "subtitles")
        showMpvNotice(current) {
            if (saved) getString(Res.string.player_shortcut_screenshot_saved, file.name)
            else getString(Res.string.player_shortcut_screenshot_failed)
        }
    }

    private fun handlePlayerEvent(type: String, value: Double) {
        if (type.shouldLogNativeControlEvent()) {
            log.d { "event received handle=$handle type=$type value=$value" }
        }
        when (type) {
            "controlsPainted" -> {
                SwingUtilities.invokeLater { onControlsPainted?.invoke() }
            }
            "hlsDetected" -> reloadDetectedHlsSource()
            "selectHlsQuality" -> switchHlsQuality(value.toInt())
            "startupSourceReplaced" -> {
                // A quality switch's new file has started; its position readings can now count.
                qualitySwitch?.takeIf { it.replaced }?.fileStarted = true
                // The replaced file took its externally added tracks with it.
                pendingSubtitleUri?.let { setSubtitleUri(it) }
                pendingAudioUri?.let { if (attachedSource?.sourceAudioUrl != it) setAudioUri(it) }
            }
            "controlsUnavailable" -> {
                log.e { "Player controls initialization failed HRESULT=${value.toLong()} handle=$handle" }
                pendingSource?.onError("Player controls could not be loaded. Please reopen the player.")
            }
            "svp_unavailable" -> {
                log.w { "SVP unavailable: VapourSynth runtime is missing." }
                controlsState = controlsState.copy(
                    notificationMessage = if (DesktopHostOs.current == DesktopHostOs.WINDOWS)
                        "Motion smoothing is unavailable. Check its status in Settings."
                    else "Motion Smoothing requires VapourSynth or SVP 4 to be installed.",
                    notificationToken = System.currentTimeMillis()
                )
                overrideSvpProfile = "off"
                svpActive = false
                currentSvpProfile = ""
                lastSentControlsStructureKey = null
                updateControls(controlsState)
            }
            "svp_error" -> {
                log.w { "SVP error occurred during script execution." }
                controlsState = controlsState.copy(
                    notificationMessage = "Motion Smoothing error occurred. Disabled SVP.",
                    notificationToken = System.currentTimeMillis()
                )
                overrideSvpProfile = "off"
                svpActive = false
                currentSvpProfile = ""
                lastSentControlsStructureKey = null
                updateControls(controlsState)
            }
            "audio_night_filter_error" -> {
                showMpvNotice(handle) { getString(Res.string.settings_playback_mpv_night_filter_error) }
            }
            "loadFailed" -> if (!handleLiveLoadFailure()) reportLoadFailure()
            "cursorActivity" -> host.noteCursorActivity()
            "scrubChange" -> {
                // Fires for every drag step; scrubFinish/seekTo log where the scrub landed.
                val handled = onScrubChange(value.toLong())
                if (!handled) {
                    updateLocalProgress(value.toLong())
                }
            }
            "scrubFinish" -> {
                val scrubHandled = onScrubFinished(value.toLong())
                log.d { "scrubFinish positionMs=${value.toLong()} handled=$scrubHandled handle=$handle" }
                if (!scrubHandled) {
                    seekTo(value.toLong())
                }
            }
            "keyboardFineSeekBack",
            "keyboardFineSeekForward" -> {
                val handled = onScrubFinished(value.toLong())
                log.d { "$type positionMs=${value.toLong()} handled=$handled handle=$handle" }
                if (!handled) {
                    seekTo(value.toLong())
                }
            }
            "frameStep", "frameBackStep" -> runShortcutCommand(if (type == "frameStep") "frame-step" else "frame-back-step")
            "screenshot" -> takeScreenshot()
            "toggleDebugLog" -> {
                val enabled = com.nuvio.app.core.diagnostics.DebugLogSettings.toggle()
                updateControls(controlsState)
                showMpvNotice(handle) {
                    getString(if (enabled) Res.string.debug_log_toast_on else Res.string.debug_log_toast_off)
                }
            }
            "playerUiScale" -> {
                PlayerSettingsRepository.setPlayerUiScale(kotlin.math.round(value).toInt().coerceIn(50, 150))
            }
            "setGrainFilterEnabled" -> {
                if (onEvent(type, value)) return
                PlayerSettingsRepository.setGrainFilterEnabled(value >= 0.5)
            }
            "setEyeFilterBw" -> {
                if (onEvent(type, value)) return
                if (value >= 0.5) {
                    PlayerSettingsRepository.setEyeFilterColor("BW")
                } else if (PlayerSettingsRepository.uiState.value.eyeFilterColor.equals("BW", ignoreCase = true)) {
                    PlayerSettingsRepository.setEyeFilterColor("#000000")
                }
            }
            "toggleFullscreen" -> {
                if (onEvent(type, value)) 
                    return
                if (DesktopPlayerPictureInPicture.isEnabled) {
                    DesktopPlayerPictureInPicture.toggle()
                } else {
                    toggleDesktopAppFullscreen(SwingUtilities.getWindowAncestor(host))
                    onDesktopFullscreenChanged()
                }
            }
            "dragWindow" -> NativePlayerBridge.beginWindowDrag(handle)
            "externalSubtitleImported" -> {
                val activeHandle = handle
                if (activeHandle != 0L) {
                    val info = runCatching { NativePlayerBridge.popLastImportedSubtitle(activeHandle) }.getOrNull()
                    if (!info.isNullOrBlank()) {
                        val parts = info.split("|", limit = 2)
                        val filePath = parts.getOrNull(0).orEmpty()
                        val fileName = parts.getOrNull(1).takeIf { !it.isNullOrBlank() }
                            ?: filePath.substringAfterLast('\\').substringAfterLast('/')
                        if (filePath.isNotBlank()) {
                            SubtitleImportBridge.onImport?.invoke(ImportedSubtitleFile(filePath, fileName))
                        }
                    }
                }
            }
            "resizePip" -> DesktopPlayerPictureInPicture.resizeWindow(value)
            "volumeChange" -> setFallbackVolume(value.toFloat())
            "volumeChangeTemporary" -> setTemporaryVolume(value.toFloat())
            "setPlaybackSpeed" -> {
                if (onEvent(type, value)) return
                setPlaybackSpeed(value.toFloat())
            }
            "setAnimeUpscalerOption" -> {
                overrideAnimeUpscaler = null
                val option = when (value.toInt()) {
                    0 -> AnimeUpscalerOption.OFF
                    1 -> AnimeUpscalerOption.AUTO
                    2 -> AnimeUpscalerOption.ALWAYS_ON
                    else -> AnimeUpscalerOption.OFF
                }
                animeUpscalerOption = option
                PlayerSettingsRepository.setAnimeUpscalerOption(option)
                handle.takeIf { it != 0L }?.let { applyCoordinatedEnhancements(it) }
            }
            "forceAnimeUpscalerOn" -> {
                overrideAnimeUpscaler = true
                animeUpscalerOption = AnimeUpscalerOption.ALWAYS_ON
                PlayerSettingsRepository.setAnimeUpscalerOption(AnimeUpscalerOption.ALWAYS_ON)
                handle.takeIf { it != 0L }?.let { applyCoordinatedEnhancements(it) }
            }
            "setAnimeUpscalerMode" -> {
                val mode = AnimeUpscalerMode.fromIndex(value.toInt())
                animeUpscalerMode = mode
                PlayerSettingsRepository.setAnimeUpscalerMode(mode)
                handle.takeIf { it != 0L }?.let { applyCoordinatedEnhancements(it) }
            }
            "setSvpMode" -> {
                val mode = value.toInt()
                if (mode != 0 && !runCatching { NativePlayerBridge.isSvpAvailable() }.getOrDefault(false)) {
                    controlsState = controlsState.copy(
                        notificationMessage = if (DesktopHostOs.current == DesktopHostOs.WINDOWS)
                            "Motion smoothing is unavailable. Check its status in Settings."
                        else "Motion Smoothing requires VapourSynth or SVP 4 to be installed.",
                        notificationToken = System.currentTimeMillis()
                    )
                    overrideSvpProfile = "off"
                    svpMotionOption = SvpMotionOption.OFF
                    PlayerSettingsRepository.setSvpMotionOption(SvpMotionOption.OFF)
                    lastSentControlsStructureKey = null
                    updateControls(controlsState)
                } else {
                    overrideSvpProfile = null
                    when (mode) {
                        0 -> {
                            svpMotionOption = SvpMotionOption.OFF
                            PlayerSettingsRepository.setSvpMotionOption(SvpMotionOption.OFF)
                        }
                        1 -> {
                            svpMotionOption = SvpMotionOption.AUTO
                            PlayerSettingsRepository.setSvpMotionOption(SvpMotionOption.AUTO)
                        }
                        2, 3 -> {
                            svpMotionOption = SvpMotionOption.GLOBAL
                            PlayerSettingsRepository.setSvpMotionOption(SvpMotionOption.GLOBAL)
                        }
                    }
                    handle.takeIf { it != 0L }?.let { applyCoordinatedEnhancements(it) }
                }
            }
            "toggleAnimeUpscaler" -> {
                val enabled = value >= 0.5
                overrideAnimeUpscaler = enabled
                val option = if (enabled) AnimeUpscalerOption.ALWAYS_ON else AnimeUpscalerOption.OFF
                animeUpscalerOption = option
                PlayerSettingsRepository.setAnimeUpscalerOption(option)
                handle.takeIf { it != 0L }?.let { applyCoordinatedEnhancements(it) }
            }
            "setPlaybackStatsVisible" -> setPlaybackStatsActive(value > 0.5)
            else -> {
                val eventHandled = onEvent(type, value)
                if (type.shouldLogNativeControlEvent()) {
                    log.d { "event delegated type=$type handled=$eventHandled handle=$handle" }
                }
                if (eventHandled) return
                val action = type.toPlayerControlsAction()
                if (action == null) return
                val actionHandled = onAction(action)
                log.d { "action delegated action=$action handled=$actionHandled handle=$handle" }
                if (!actionHandled) {
                    handleFallbackAction(action)
                }
            }
        }
    }

    @Synchronized
    /**
     * mpv reported an HLS response for a URL the up-front trim did not recognise (no "m3u8").
     * Trim its master and swap the still-opening source for the local trimmed copy, so FFmpeg
     * stops opening and probing every rendition. Native refuses once playback has started.
     */
    private fun reloadDetectedHlsSource() {
        val source = attachedSource ?: return
        val target = handle.takeIf { it != 0L } ?: return
        if (HlsStartupTrim.looksLikeHls(source.sourceUrl)) return // Already trimmed (or untrimmable).
        ensureScopesActive()
        downloadScope.launch {
            val trim = HlsStartupTrim.prepare(
                source.sourceUrl,
                source.headerLines,
                knownHls = true,
                maxHeight = PlayerSettingsRepository.uiState.value.hlsMaxResolution,
                audioLanguages = startupAudioLanguageList(),
                audioName = startupAudioName,
            ) ?: return@launch
            if (handle != target || attachedSource !== source) return@launch
            val reloaded = runCatching { NativePlayerBridge.reloadStartupSource(target, trim.localUrl) }
                .onFailure { error -> log.w(error) { "HLS startup reload failed handle=$target" } }
                .getOrDefault(false)
            log.d { "HLS detected by content type; trimmed reload=$reloaded handle=$target" }
            if (reloaded && attachedSource === source) {
                hlsDeferredSubtitles.value = trim.subtitles
                hlsPrepared = trim
                SwingUtilities.invokeLater { refreshControlsForQuality() }
            }
        }
    }

    private fun refreshControlsForQuality() {
        if (handle != 0L) updateControls(controlsState)
    }

    /**
     * Plays another variant of the trimmed HLS master: re-trims the cached master to it and swaps
     * the playing file, resuming at the current position. Lasts for this stream only.
     */
    private fun switchHlsQuality(variantIndex: Int) {
        val prepared = hlsPrepared ?: return
        if (variantIndex == prepared.selectedIndex) return
        val optionLabel = hlsQualityOptions(prepared.variants).firstOrNull { it.variantIndex == variantIndex }?.label
        log.d { "HLS quality switch variant=$variantIndex label=$optionLabel handle=$handle" }
        switchHlsSource(prepared, noticeLabel = optionLabel) { it.withVariant(variantIndex) }
    }

    /**
     * The trimmed master keeps one audio rendition (FFmpeg would otherwise open them all), so
     * picking another one plays the master re-trimmed to it, like a quality switch.
     */
    private fun switchHlsAudio(audioIndex: Int) {
        val prepared = hlsPrepared ?: return
        if (audioIndex == prepared.selectedAudioIndex) return
        log.d { "HLS audio switch rendition=$audioIndex handle=$handle" }
        switchHlsSource(prepared, noticeLabel = null) { it.withAudio(audioIndex) }
    }

    /** Swaps the playing file for [retrim]'s master, resuming at the current position. */
    private fun switchHlsSource(
        prepared: HlsStartupTrim.Prepared,
        noticeLabel: String?,
        retrim: (HlsStartupTrim.Prepared) -> HlsStartupTrim.Prepared?,
    ) {
        val target = handle.takeIf { it != 0L } ?: return
        val source = attachedSource ?: return
        if (qualitySwitch != null) return
        // With several audio renditions the re-trim carries the audio choice itself.
        val selectedAudio = cachedAudioTracks.firstOrNull { it.selected }
            .takeIf { prepared.audioRenditions.size <= 1 }
        val startPosition = runCatching { NativePlayerBridge.positionMs(target) }.getOrDefault(0L)
        val startDuration = runCatching { NativePlayerBridge.durationMs(target) }.getOrDefault(0L)
        val pending = QualitySwitch(
            positionMs = startPosition,
            durationMs = startDuration,
            sinceNanos = System.nanoTime(),
            audioLabel = selectedAudio?.label,
            audioLanguage = selectedAudio?.language,
        )
        qualitySwitch = pending
        val optionLabel = noticeLabel
        refreshControlsForQuality()
        ensureScopesActive()
        downloadScope.launch {
            val next = retrim(prepared)
            SwingUtilities.invokeLater {
                if (handle != target || attachedSource !== source || hlsPrepared !== prepared) return@invokeLater
                if (qualitySwitch !== pending) return@invokeLater // Timed out meanwhile.
                // Resume from where playback is now: the re-trim may have taken a moment.
                val resumeAt = runCatching { NativePlayerBridge.positionMs(target) }.getOrDefault(0L)
                    .takeIf { it > 0L } ?: startPosition
                val replaced = next != null && runCatching {
                    NativePlayerBridge.replaceSource(target, next.localUrl, resumeAt)
                }.onFailure { error -> log.w(error) { "HLS quality switch failed handle=$target" } }.getOrDefault(false)
                if (replaced && next != null) {
                    hlsPrepared = next
                    pending.positionMs = resumeAt
                    pending.sinceNanos = System.nanoTime()
                    pending.replaced = true
                    if (optionLabel != null) {
                        showMpvNotice(target) {
                            runCatching { getString(Res.string.hls_quality_switching, optionLabel) }.getOrDefault(optionLabel)
                        }
                    }
                } else {
                    qualitySwitch = null
                }
                refreshControlsForQuality()
            }
        }
    }

    /**
     * While a quality switch reloads, report the resume position (and loading) instead of the
     * new file's 0 so progress, the seek bar and watch history do not jump back. Ends once the
     * new file plays near that position, or after a timeout.
     */
    private fun applyQualitySwitch(snapshot: PlayerPlaybackSnapshot): PlayerPlaybackSnapshot {
        val pending = qualitySwitch ?: return snapshot
        val elapsedMs = (System.nanoTime() - pending.sinceNanos) / 1_000_000L
        if (!pending.replaced) {
            // The old file is still the one playing: report it as is.
            if (elapsedMs > QUALITY_SWITCH_TIMEOUT_MS && qualitySwitch === pending) {
                qualitySwitch = null
                SwingUtilities.invokeLater { refreshControlsForQuality() }
            }
            return snapshot
        }
        // Only the new file's readings count: the old one sat near the same position.
        val landed = pending.fileStarted && !snapshot.isLoading && snapshot.durationMs > 0L &&
            snapshot.positionMs >= pending.positionMs - QUALITY_SWITCH_LANDING_SLACK_MS
        if (landed || elapsedMs > QUALITY_SWITCH_TIMEOUT_MS) {
            qualitySwitch = null
            SwingUtilities.invokeLater {
                restoreAudioAfterQualitySwitch(pending)
                refreshControlsForQuality()
            }
            return snapshot
        }
        return snapshot.copy(
            isLoading = true,
            isOpening = false,
            isPlaying = false,
            isEnded = false,
            positionMs = pending.positionMs,
            durationMs = maxOf(snapshot.durationMs, pending.durationMs),
            bufferedPositionMs = pending.positionMs,
        )
    }

    /** The new variant may order its audio tracks differently; re-pick the one that was playing. */
    private fun restoreAudioAfterQualitySwitch(pending: QualitySwitch) {
        if (pending.audioLabel == null && pending.audioLanguage == null) return
        val tracks = getAudioTracks()
        if (tracks.any { it.isSelected && it.label == pending.audioLabel && it.language == pending.audioLanguage }) return
        val match = tracks.firstOrNull { it.label == pending.audioLabel && it.language == pending.audioLanguage }
            ?: tracks.firstOrNull { pending.audioLanguage != null && it.language == pending.audioLanguage }
            ?: return
        selectAudioTrack(match.index)
    }

    private fun updateLocalProgress(positionMs: Long) {
        controlsState = controlsState.copy(positionMs = positionMs)
        updateControls(controlsState)
    }

    private val shortcutSteps get() = com.nuvio.app.features.player.shortcuts.PlayerShortcutSettings.steps.value

    private fun handleFallbackAction(action: PlayerControlsAction) {
        log.d { "fallback action=$action handle=$handle" }
        when (action) {
            PlayerControlsAction.TogglePlayback,
            PlayerControlsAction.KeyboardTogglePlayback -> {
                val current = handle
                if (current == 0L) return
                val isEnded = NativePlayerBridge.isEnded(current)
                val isPaused = NativePlayerBridge.isPaused(current)
                val duration = nativeDurationMs(current)
                val pos = nativePositionMs(current)
                val trulyEnded = isEnded && (duration <= 0L || pos >= duration - 3_000L)
                if (trulyEnded) {
                    NativePlayerBridge.seekTo(current, 0L)
                    NativePlayerBridge.setPaused(current, false)
                } else {
                    NativePlayerBridge.setPaused(current, !isPaused)
                }
            }
            PlayerControlsAction.SeekBack -> fallbackSeekBy(-3_000L)
            PlayerControlsAction.KeyboardSeekBack -> fallbackSeekBy(-shortcutSteps.seekShortMs.toLong())
            PlayerControlsAction.KeyboardSeek10Back -> fallbackSeekBy(-shortcutSteps.seekLongMs.toLong())
            PlayerControlsAction.SeekForward -> fallbackSeekBy(3_000L)
            PlayerControlsAction.KeyboardSeekForward -> fallbackSeekBy(shortcutSteps.seekShortMs.toLong())
            PlayerControlsAction.KeyboardSeek10Forward -> fallbackSeekBy(shortcutSteps.seekLongMs.toLong())
            PlayerControlsAction.KeyboardFineSeekBack -> fallbackSeekBy(-shortcutSteps.seekFineMs.toLong())
            PlayerControlsAction.KeyboardFineSeekForward -> fallbackSeekBy(shortcutSteps.seekFineMs.toLong())
            PlayerControlsAction.KeyboardVolumeDown -> adjustFallbackVolume(-shortcutSteps.volumePercent.toFloat())
            PlayerControlsAction.KeyboardVolumeUp -> adjustFallbackVolume(shortcutSteps.volumePercent.toFloat())
            PlayerControlsAction.PictureInPicture -> togglePictureInPictureFromShortcut()
            PlayerControlsAction.Speed -> cycleFallbackSpeed()
            else -> Unit
        }
    }

    fun togglePictureInPictureFromShortcut() {
        DesktopPlayerPictureInPicture.toggle()
    }

    private fun volumeLimit(): Float =
        desktopPlayerVolumeLimit(PlayerSettingsRepository.uiState.value.maxVolumePercent)

    override fun adjustVolumeBy(deltaFraction: Float): Boolean {
        adjustFallbackVolume(deltaFraction * 100f)
        return true
    }

    @Synchronized
    private fun adjustFallbackVolume(delta: Float) {
        val current = handle
        if (current != 0L) {
            val currentLevel = resolveDesktopPlayerVolumeLevel(
                requestedLevel = null,
                currentLevel = currentVolumeLevel,
                rememberedLevel = rememberedVolumeLevel,
                maxLevel = volumeLimit(),
            )
            val nextLevel = (currentLevel + (delta / 100f)).coerceDesktopPlayerVolumeLevel(volumeLimit())
            setFallbackVolume(nextLevel)
        }
    }

    @Synchronized
    private fun setFallbackVolume(level: Float) {
        val current = handle
        if (current != 0L) {
            val nextLevel = level.coerceDesktopPlayerVolumeLevel(volumeLimit())
            rememberedVolumeLevel = nextLevel
            currentVolumeLevel = nextLevel
            log.d { "setVolume level=$nextLevel handle=$current" }
            DesktopPlayerVolumeStorage.saveVolumeLevel(nextLevel)
            NativePlayerBridge.setVolume(current, nextLevel)
            controlsState = controlsState.copy(volumeLevel = nextLevel)
            updateControls(controlsState)
        }
    }

    @Synchronized
    private fun setTemporaryVolume(level: Float) {
        val current = handle
        if (current != 0L) {
            val nextLevel = level.coerceDesktopPlayerVolumeLevel(volumeLimit())
            currentVolumeLevel = nextLevel
            NativePlayerBridge.setVolume(current, nextLevel)
            controlsState = controlsState.copy(volumeLevel = nextLevel)
            updateControls(controlsState)
        }
    }

    @Synchronized
    private fun applyRememberedVolume() {
        val current = handle
        if (current == 0L) return
        val level = rememberedVolumeLevel.coerceDesktopPlayerVolumeLevel(volumeLimit())
        if (level != rememberedVolumeLevel) {
            rememberedVolumeLevel = level
            DesktopPlayerVolumeStorage.saveVolumeLevel(level)
        }
        currentVolumeLevel = level
        NativePlayerBridge.setVolume(current, level)
        controlsState = controlsState.copy(volumeLevel = level)
        log.d { "applied remembered volume level=$level handle=$current" }
    }

    private fun fallbackSeekBy(offsetMs: Long) {
        val current = handle
        if (current != 0L) {
            nativeSeekBy(current, offsetMs)
        }
    }

    private fun cycleFallbackSpeed() {
        val current = handle
        if (current == 0L) return
        val speeds = listOf(1f, 1.25f, 1.5f, 2f)
        val currentSpeed = NativePlayerBridge.speed(current)
        val next = speeds.firstOrNull { it > currentSpeed + 0.01f } ?: speeds.first()
        NativePlayerBridge.setSpeed(current, next)
    }

    private var firstFrameHandle = 0L
    private var firstFrameShown = false
    private var firstFrameReadySinceNanos = 0L
    private var firstFrameVoReadySinceNanos = 0L

    /**
     * mpv reports the file as loaded before its first frame reaches the screen. Keep the opening overlay up until
     * the video output is configured and a few frames have had time to present, so it fades onto the picture
     * instead of onto a black window. Only the first load of each player is held, and never for long.
     */
    @Synchronized
    private fun awaitingFirstVideoFrame(current: Long): Boolean {
        if (firstFrameHandle != current) {
            firstFrameHandle = current
            firstFrameShown = false
            firstFrameReadySinceNanos = 0L
            firstFrameVoReadySinceNanos = 0L
        }
        if (firstFrameShown) return false
        val now = System.nanoTime()
        if (firstFrameReadySinceNanos == 0L) firstFrameReadySinceNanos = now
        fun flag(name: String): Boolean =
            NativePlayerBridge.stringProperty(current, name).trim().lowercase() in setOf("yes", "true", "1")
        val video = NativePlayerBridge.stringProperty(current, "vid").trim().lowercase()
        val hasVideo = video.isNotEmpty() && video != "no" && video != "false"
        if (hasVideo && flag("vo-configured")) {
            if (firstFrameVoReadySinceNanos == 0L) firstFrameVoReadySinceNanos = now
        }
        val presented = !hasVideo ||
            (firstFrameVoReadySinceNanos != 0L && now - firstFrameVoReadySinceNanos >= FIRST_FRAME_GRACE_NANOS)
        val timedOut = now - firstFrameReadySinceNanos >= FIRST_FRAME_TIMEOUT_NANOS
        if (presented || timedOut) firstFrameShown = true
        return !firstFrameShown
    }

    /** Safe off the EDT: native reads hold [stateReadLock], which teardown waits on before dispose. */
    fun snapshot(): PlayerPlaybackSnapshot = readState(PlayerPlaybackSnapshot(isLoading = true)) { current ->
        val isLoading = NativePlayerBridge.isLoading(current) || awaitingFirstVideoFrame(current)
        val isPaused = NativePlayerBridge.isPaused(current)
        val durationMs = NativePlayerBridge.durationMs(current)
        val positionMs = NativePlayerBridge.positionMs(current)
        val rawBufferedMs = NativePlayerBridge.bufferedPositionMs(current)
        val rawIsEnded = NativePlayerBridge.isEnded(current)
        // A live stream that ends has dropped: the live watchdog reloads it, so the app never sees it end.
        val isEnded = rawIsEnded && (durationMs <= 0L || positionMs >= durationMs - 3_000L) &&
            liveModeHandle != current
        val bufferedPositionMs = if (durationMs > 2_000L && (rawBufferedMs >= durationMs - 2_000L || positionMs >= durationMs - 1_500L)) {
            durationMs
        } else {
            rawBufferedMs
        }
        val cacheSpeed = WindowsMpvSubStyleHelper.getCacheSpeed(current)
        val videoSize = desktopMpvVideoSize { name -> NativePlayerBridge.stringProperty(current, name) }
        fallbackUserAgentHostToRemember?.let { url ->
            if (!isLoading && videoSize.width > 0) {
                fallbackUserAgentHostToRemember = null
                DesktopPlaybackUserAgent.rememberFallbackUserAgentHost(url)
            }
        }
        PlayerPlaybackSnapshot(
            isLoading = isLoading,
            isOpening = isLoading && (
                DesktopHostOs.current != DesktopHostOs.WINDOWS ||
                    NativePlayerBridge.isOpeningWindowsSource(current)
                ),
            isPlaying = !isPaused && !isLoading && !isEnded,
            isPaused = isPaused,
            isEnded = isEnded,
            durationMs = durationMs,
            positionMs = positionMs,
            bufferedPositionMs = bufferedPositionMs,
            playbackSpeed = NativePlayerBridge.speed(current),
            downloadSpeedBytes = cacheSpeed,
            downloadSpeedAvailable = WindowsMpvSubStyleHelper.supportsCacheSpeed(),
            videoWidth = videoSize.width,
            videoHeight = videoSize.height,
            isLiveStream = liveStreamDetection?.takeIf { it.first == current }?.second
                ?.onSample(durationMs, isPlaying = !isPaused && !isLoading && !isEnded, nowMs = System.currentTimeMillis()),
        ).let(::applyQualitySwitch)
    }

    private inline fun <T> readState(fallback: T, read: (Long) -> T): T = synchronized(stateReadLock) {
        val current = handle
        if (current == 0L) fallback else runCatching { read(current) }.getOrDefault(fallback)
    }

    private fun awaitStateReads() = synchronized(stateReadLock) {}

    fun releaseBeforeNavigation(onReleased: () -> Unit) {
        releaseBeforeNavigation(onReleased, onReleaseFailed = {})
    }

    override fun releaseBeforeNavigation(
        onReleased: () -> Unit,
        onReleaseFailed: (String) -> Unit,
    ) {
        // The native window drops to black as it parks and shuts down, above anything the app draws. Hold a picture of
        // the last frame over the app window instead, and fade it onto the page that comes back beneath.
        if (!_releasingForNavigation.value && SwingUtilities.isEventDispatchThread()) {
            NativeTransitionShield.cover(host)?.let { shield ->
                Timer(EXIT_SHIELD_HOLD_MS) { shield.fadeOut(EXIT_SHIELD_FADE_MS) }.apply {
                    isRepeats = false
                    start()
                }
            }
        }
        synchronized(lifecycleLock) {
            releaseRequested = true
        }
        _releasingForNavigation.value = true
        host.resetCursorVisibility()
        invalidateForRelease()
        val callback = ReleaseCallback(onReleased) { message ->
            _releasingForNavigation.value = false
            onReleaseFailed(message)
        }
        var shouldStart = false
        var immediateFailure: String? = null
        val worker = synchronized(lifecycleLock) {
            val active = releaseInFlight?.takeIf { it.isAlive }
            when {
                terminalReleaseFailure != null -> {
                    immediateFailure = terminalReleaseFailure
                    active ?: Thread.currentThread()
                }
                active != null && releaseTimedOut -> {
                    immediateFailure = "Native player is still shutting down. Please retry or quit Nuvio."
                    active
                }
                else -> {
                    releaseCallbacks += callback
                    active ?: Thread({
                    awaitThreadCompletion(disposeInFlight, "native teardown")
                    awaitInFlightCreates()
                    // A create worker publishes/configures its result on the EDT before leaving
                    // createsInFlight. Release must drain those already-queued callbacks before
                    // taking the final disposal snapshot: a stale publication can reject its
                    // handle and start a tracked disposal after the create thread has exited.
                    awaitSwingCallbacksQueuedByCreates()
                    awaitThreadCompletion(disposeInFlight, "native teardown queued by create")
                    var failureMessage = synchronized(lifecycleLock) { terminalReleaseFailure }
                    val current = if (failureMessage == null) detachPlayerHandle() else 0L
                    if (current != 0L) {
                        log.d { "pre-navigation dispose started handle=$current" }
                        awaitStateReads()
                        runCatching { nativeDispose(current) }
                            .onSuccess { log.d { "pre-navigation dispose completed handle=$current" } }
                            .onFailure { error ->
                                failureMessage = "Native player shutdown failed. Quit Nuvio before removing the player."
                                log.w(error) { "pre-navigation dispose failed handle=$current" }
                            }
                        releaseParallelProxy(current)
                    }
                    val callbacks = synchronized(lifecycleLock) {
                        releaseInFlight = null
                        releaseTimedOut = false
                        if (failureMessage != null) terminalReleaseFailure = failureMessage
                        releaseCallbacks.toList().also { releaseCallbacks.clear() }
                    }
                    SwingUtilities.invokeLater {
                        callbacks.forEach { pending ->
                            val invoke = if (failureMessage == null) {
                                { pending.onReleased() }
                            } else {
                                { pending.onFailed(failureMessage) }
                            }
                            runCatching(invoke)
                                .onFailure { error -> log.w(error) { "release callback failed" } }
                        }
                    }
                }, "nuvio-player-release").apply {
                    isDaemon = true
                    releaseInFlight = this
                    releaseTimedOut = false
                    shouldStart = true
                }
            }
        }
        }
        if (immediateFailure != null) {
            SwingUtilities.invokeLater {
                runCatching { callback.onFailed(immediateFailure) }
                    .onFailure { error -> log.w(error) { "immediate release failure callback failed" } }
            }
            return
        }
        if (shouldStart) {
            worker.start()
            startReleaseWatchdog(worker)
        }
    }

    private fun startReleaseWatchdog(worker: Thread) {
        Thread({
            try {
                Thread.sleep(releaseTimeoutMs)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
                return@Thread
            }
            val callbacks = synchronized(lifecycleLock) {
                if (releaseInFlight !== worker || !worker.isAlive) return@synchronized emptyList()
                releaseTimedOut = true
                releaseCallbacks.toList().also { releaseCallbacks.clear() }
            }
            if (callbacks.isEmpty()) return@Thread
            SwingUtilities.invokeLater {
                callbacks.forEach { pending ->
                    runCatching {
                        pending.onFailed("Native player shutdown timed out. Please retry or quit Nuvio.")
                    }.onFailure { error -> log.w(error) { "release timeout callback failed" } }
                }
            }
        }, "nuvio-player-release-watchdog").apply {
            isDaemon = true
            start()
        }
    }

    fun dispose() {
        host.resetCursorVisibility()
        val accepted = synchronized(lifecycleLock) {
            if (releaseRequested) {
                false
            } else {
                pendingSource = null
                true
            }
        }
        if (!accepted) return
        RemotePlayerLink.clear(this)
        host.onPeerReady = null
        cancelInFlightSubtitleDownload()
        statsJob?.cancel()
        statsJob = null
        isPlaybackStatsActive = false
        currentPlaybackStats = null
        playerScope.cancel()
        downloadScope.cancel()
        disposePlayerHandle()
    }

    private fun cancelPendingAttachment() {
        synchronized(lifecycleLock) {
            pendingSource = null
        }
        host.onPeerReady = null
    }

    private fun invalidateForRelease() {
        RemotePlayerLink.clear(this)
        cancelPendingAttachment()
        cancelInFlightSubtitleDownload()
        statsJob?.cancel()
        statsJob = null
        isPlaybackStatsActive = false
        currentPlaybackStats = null
        host.onCursorActivity = null
        onAction = { false }
        onEvent = { _, _ -> false }
        onScrubChange = { false }
        onScrubFinished = { false }
    }

    private fun awaitInFlightCreates() {
        while (true) {
            val workers = synchronized(lifecycleLock) {
                createsInFlight.removeAll { worker -> !worker.isAlive }
                createsInFlight.toList()
            }
            if (workers.isEmpty()) return
            workers.forEach { worker -> awaitThreadCompletion(worker, "native create") }
        }
    }

    private fun awaitSwingCallbacksQueuedByCreates() {
        val completed = CountDownLatch(1)
        SwingUtilities.invokeLater { completed.countDown() }
        var interrupted = false
        while (true) {
            try {
                completed.await()
                break
            } catch (_: InterruptedException) {
                interrupted = true
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt()
            log.w { "interrupted while awaiting queued native create callbacks; completion was preserved" }
        }
    }

    private fun awaitThreadCompletion(thread: Thread?, operation: String) {
        if (thread == null || thread === Thread.currentThread()) return
        var interrupted = false
        while (thread.isAlive) {
            try {
                thread.join()
            } catch (_: InterruptedException) {
                interrupted = true
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt()
            log.w { "interrupted while awaiting $operation; completion was preserved" }
        }
    }

    private fun detachPlayerHandle(): Long = synchronized(lifecycleLock) {
        val current = handle
        handle = 0L
        attachedSource = null
        cancelInFlightSubtitleDownload()
        cachedSubtitleTracks = emptyList()
        cachedAudioTracks = emptyList()
        hlsPrepared = null
        qualitySwitch = null
        pendingSubtitleUri = null
        pendingAudioUri = null
        lastSentControlsStructureKey = null
        current
    }

    private fun recordTerminalDisposeFailure(error: Throwable, operation: String, nativeHandle: Long) {
        synchronized(lifecycleLock) {
            terminalReleaseFailure = "Native player shutdown failed. Quit Nuvio before removing the player."
        }
        log.w(error) { "$operation dispose failed handle=$nativeHandle" }
    }

    /** Must be called while holding [lifecycleLock]. */
    private fun startTrackedDisposeLocked(current: Long) {
        val prior = disposeInFlight?.takeIf { it.isAlive }
        disposeInFlight = Thread(
            {
                awaitThreadCompletion(prior, "prior native teardown")
                awaitStateReads()
                runCatching { nativeDispose(current) }
                .onFailure { error -> recordTerminalDisposeFailure(error, "native", current) }
                releaseParallelProxy(current)
            },
            "nuvio-player-dispose",
        ).apply {
            isDaemon = true
            start()
        }
    }

    private fun disposePlayerHandle() {
        synchronized(lifecycleLock) {
            if (releaseRequested) return
            val current = handle
            if (current == 0L) return
            handle = 0L
            attachedSource = null
            mpvConfigSession = null
            currentPlaybackStats = null
            cancelInFlightSubtitleDownload()
            cachedSubtitleTracks = emptyList()
            cachedAudioTracks = emptyList()
            hlsPrepared = null
            qualitySwitch = null
            pendingSubtitleUri = null
            pendingAudioUri = null
            lastSentControlsStructureKey = null
            // Register and start teardown atomically so terminal release cannot sample an empty
            // worker slot between detaching the handle and starting native disposal.
            startTrackedDisposeLocked(current)
        }
    }

    override fun play() {
        log.d { "play handle=$handle" }
        handle.takeIf { it != 0L }?.let { NativePlayerBridge.setPaused(it, false) }
    }

    override fun pause() {
        log.d { "pause handle=$handle" }
        handle.takeIf { it != 0L }?.let { NativePlayerBridge.setPaused(it, true) }
    }

    override fun seekTo(positionMs: Long) {
        log.d { "seekTo positionMs=$positionMs handle=$handle" }
        handle.takeIf { it != 0L }?.let { performSeekTo(it, positionMs) }
    }

    override fun trySeekTo(positionMs: Long): Boolean {
        val current = handle.takeIf { it != 0L } ?: return false
        log.d { "trySeekTo positionMs=$positionMs handle=$current" }
        performSeekTo(current, positionMs)
        return true
    }

    override fun seekBy(offsetMs: Long) {
        log.d { "seekBy offsetMs=$offsetMs handle=$handle" }
        handle.takeIf { it != 0L }?.let { current ->
            val durationMs = controlsState.durationMs.takeIf { it > 0L }
                ?: nativeDurationMs(current).takeIf { it > 0L }
                ?: 0L
            val currentPos = nativePositionMs(current).takeIf { it > 0L }
                ?: controlsState.positionMs.takeIf { it > 0L }
                ?: 0L
            if (durationMs > 2_000L) {
                val targetMs = (currentPos + offsetMs).coerceIn(0L, durationMs - 1_500L)
                val nearEnd = targetMs >= durationMs - 45_000L
                if (nearEnd) {
                    nativeSeekTo(current, targetMs)
                    return@let
                }
                val safeOffset = targetMs - currentPos
                nativeSeekBy(current, safeOffset)
            } else {
                nativeSeekBy(current, offsetMs)
            }
        }
    }

    private fun performSeekTo(current: Long, positionMs: Long) {
        val durationMs = controlsState.durationMs.takeIf { it > 0L }
            ?: nativeDurationMs(current).takeIf { it > 0L }
            ?: 0L
        val clampedPosition = if (durationMs > 2_000L) {
            positionMs.coerceIn(0L, durationMs - 1_500L)
        } else {
            positionMs.coerceAtLeast(0L)
        }
        // Keep the requested destination independent of an earlier seek still in flight.
        // The native bridge seeks exactly to this absolute target.
        nativeSeekTo(current, clampedPosition)
    }

    override fun playWithoutAudio() {
        val pending = pendingSource ?: return
        val positionMs = handle.takeIf { it != 0L }
            ?.let { current -> runCatching { NativePlayerBridge.positionMs(current) }.getOrNull() }
            ?: pending.initialPositionMs
        attach(
            sourceUrl = pending.sourceUrl,
            sourceHeaders = pending.headerLines.toHeaderMap(),
            lavfOptions = pending.lavfOptions,
            playWhenReady = pending.playWhenReady,
            initialPositionMs = positionMs.coerceAtLeast(0L),
            decoderPriority = pending.decoderPriority,
            nvidiaRtxSuperResolutionEnabled = pending.nvidiaRtxSuperResolutionEnabled,
            nvidiaRtxHdrEnabled = pending.nvidiaRtxHdrEnabled,
            disableAudio = true,
            onError = pending.onError,
        )
    }

    override fun retry() {
        val pending = pendingSource ?: return
        attach(
            sourceUrl = pending.sourceUrl,
            sourceAudioUrl = pending.sourceAudioUrl,
            sourceHeaders = pending.requestedHeaders,
            lavfOptions = pending.lavfOptions,
            playWhenReady = pending.playWhenReady,
            initialPositionMs = pending.initialPositionMs,
            decoderPriority = pending.decoderPriority,
            nvidiaRtxSuperResolutionEnabled = pending.nvidiaRtxSuperResolutionEnabled,
            nvidiaRtxHdrEnabled = pending.nvidiaRtxHdrEnabled,
            onError = pending.onError,
        )
    }

    override fun setPlaybackSpeed(speed: Float) {
        log.d { "setPlaybackSpeed speed=$speed handle=$handle" }
        handle.takeIf { it != 0L }?.let { NativePlayerBridge.setSpeed(it, speed) }
    }

    override fun getAudioTracks(): List<AudioTrack> {
        val tracks = decodeTracks { NativePlayerBridge.audioTracksJson(it) }
        cachedAudioTracks = tracks
        // mpv only sees the one rendition the trimmed master keeps; list them all so they can
        // still be picked (each pick re-trims the master, see switchHlsAudio).
        hlsPrepared?.let(::hlsAudioTracks)?.let { return it }
        return tracks.map { track ->
            AudioTrack(
                index = track.index,
                id = track.id,
                label = track.label,
                language = track.language.takeUnless(String::isBlank),
                isSelected = track.selected,
            )
        }
    }

    override suspend fun getChapters(): List<PlayerChapter> {
        if (!PlayerSettingsRepository.uiState.value.androidExoChaptersEnabled) return emptyList()
        val current = handle.takeIf { it != 0L } ?: return emptyList()
        val count = NativePlayerBridge.stringProperty(current, "chapter-list/count").toIntOrNull() ?: return emptyList()
        return (0 until count).mapNotNull { index ->
            val seconds = NativePlayerBridge.stringProperty(current, "chapter-list/$index/time").toDoubleOrNull()
                ?: return@mapNotNull null
            PlayerChapter(
                startMs = (seconds * 1000.0).toLong(),
                title = NativePlayerBridge.stringProperty(current, "chapter-list/$index/title").takeIf { it.isNotBlank() },
            )
        }
    }

    override suspend fun getMediaInfo(): PlayerMediaInfo {
        val current = handle.takeIf { it != 0L } ?: return PlayerMediaInfo()
        return mpvMediaInfo { name -> NativePlayerBridge.stringProperty(current, name).takeIf { it.isNotBlank() } }
    }

    override fun getSubtitleTracks(): List<SubtitleTrack> {
        val tracks = decodeTracks { NativePlayerBridge.subtitleTracksJson(it) }
        cachedSubtitleTracks = tracks
        // Files loaded with sub-add (addon or imported subtitles) are listed by the app, not as built-in tracks.
        val externalTrackIds = externalSubtitleTrackIds()
        return tracks
            .filterNot { it.id in externalTrackIds }
            .map { track ->
                SubtitleTrack(
                    index = track.index,
                    id = track.id,
                    label = track.label,
                    language = track.language.takeUnless(String::isBlank),
                    isSelected = track.selected,
                    isForced = track.forced || inferForcedSubtitleTrack(
                        label = track.label,
                        language = track.language,
                        trackId = track.id,
                    ),
                    formatBadge = subtitleFormatBadgeForCodec(track.codec),
                )
            }
    }

    private fun externalSubtitleTrackIds(): Set<String> {
        val current = handle.takeIf { it != 0L } ?: return emptySet()
        val count = NativePlayerBridge.stringProperty(current, "track-list/count").toIntOrNull() ?: return emptySet()
        return (0 until count)
            .filter { index ->
                NativePlayerBridge.stringProperty(current, "track-list/$index/type") == "sub" &&
                    NativePlayerBridge.stringProperty(current, "track-list/$index/external") == "yes"
            }
            .map { index -> NativePlayerBridge.stringProperty(current, "track-list/$index/id") }
            .toSet()
    }

    override fun applyAudioLanguagePreferences(languages: List<String>) {
        // The runtime sends preferences before mpv exists; keep them so the player opens the
        // preferred track instead of switching tracks (and re-seeking) after the first frame.
        startupAudioLanguages = languages.joinToString(",")
        handle.takeIf { it != 0L }?.let { NativePlayerBridge.setAudioLanguages(it, startupAudioLanguages) }
        val trackIndex = findPreferredAudioTrackIndex(getAudioTracks(), languages)
        if (trackIndex >= 0) selectAudioTrack(trackIndex)
    }

    override fun primeStartupAudioName(name: String?) {
        startupAudioName = name
    }

    override fun selectAudioTrack(index: Int) {
        val current = handle.takeIf { it != 0L } ?: return
        if ((hlsPrepared?.audioRenditions?.size ?: 0) > 1) {
            SwingUtilities.invokeLater { switchHlsAudio(index) }
            return
        }
        val cachedTrackId = resolveTrackId(index, cachedAudioTracks)
        executePlayerCommand { activeHandle ->
            val trackId = cachedTrackId ?: run {
                val tracks = decodeTracks(activeHandle) { NativePlayerBridge.audioTracksJson(it) }
                cachedAudioTracks = tracks
                resolveTrackId(index, tracks)
            }
            if (trackId == null) {
                log.w { "selectAudioTrack missing track index=$index count=${cachedAudioTracks.size} handle=$activeHandle" }
                return@executePlayerCommand
            }
            log.d { "selectAudioTrack index=$index trackId=$trackId count=${cachedAudioTracks.size} handle=$activeHandle" }
            val alreadyPlaying = cachedAudioTracks.any { it.selected && it.id.toIntOrNull() == trackId }
            NativePlayerBridge.selectAudioTrack(activeHandle, trackId)
            if (!alreadyPlaying && isHlsPlayback(activeHandle)) {
                // FFmpeg only downloads the playing HLS rendition, so a newly picked one starts at
                // the demuxer's read-ahead point: mpv stays muted until it arrives, then speeds the
                // video up to catch up. An exact seek to here restarts every stream in sync.
                val position = runCatching { NativePlayerBridge.positionMs(activeHandle) }.getOrDefault(0L)
                if (position > 0L) {
                    log.d { "HLS in-place audio switch; resyncing at positionMs=$position handle=$activeHandle" }
                    performSeekTo(activeHandle, position)
                }
            }
        }
    }

    /** An HLS source mpv plays itself (untrimmed, or trimmed with its audio group left whole). */
    private fun isHlsPlayback(handle: Long): Boolean {
        if (hlsPrepared != null) return true
        if (attachedSource?.sourceUrl?.let(HlsStartupTrim::looksLikeHls) == true) return true
        val format = runCatching { NativePlayerBridge.stringProperty(handle, "file-format") }.getOrDefault("")
        return format.split(',').any { it.trim() == "hls" || it.trim() == "applehttp" }
    }

    override fun selectSubtitleTrack(index: Int) {
        cancelInFlightSubtitleDownload()
        pendingSubtitleUri = null
        val current = handle.takeIf { it != 0L } ?: return
        if (index < 0) {
            log.d { "selectSubtitleTrack off handle=$current" }
            executePlayerCommand { activeHandle ->
                NativePlayerBridge.selectSubtitleTrack(activeHandle, -1)
            }
            return
        }
        val cachedTrackId = resolveTrackId(index, cachedSubtitleTracks)
        executePlayerCommand { activeHandle ->
            val trackId = cachedTrackId ?: run {
                val tracks = decodeTracks(activeHandle) { NativePlayerBridge.subtitleTracksJson(it) }
                cachedSubtitleTracks = tracks
                resolveTrackId(index, tracks)
            }
            if (trackId == null) {
                log.w { "selectSubtitleTrack missing track index=$index count=${cachedSubtitleTracks.size} handle=$activeHandle" }
                return@executePlayerCommand
            }
            log.d { "selectSubtitleTrack index=$index trackId=$trackId count=${cachedSubtitleTracks.size} handle=$activeHandle" }
            NativePlayerBridge.selectSubtitleTrack(activeHandle, trackId)
            applyPendingSubtitleSettingsDirect(activeHandle)
        }
    }

    override val supportsSecondarySubtitles: Boolean
        get() = DesktopHostOs.current == DesktopHostOs.WINDOWS

    override fun loadSecondarySubtitlePreference(key: String): String? =
        DesktopStorage.store("nuvio_player_track_preferences").getString(ProfileScopedKey.of("secondary_subtitle|$key"))

    override fun saveSecondarySubtitlePreference(key: String, value: String) {
        DesktopStorage.store("nuvio_player_track_preferences").putString(ProfileScopedKey.of("secondary_subtitle|$key"), value)
    }

    override suspend fun selectSecondarySubtitle(trackId: String?, url: String?): Boolean {
        if (!supportsSecondarySubtitles) return false
        val current = handle.takeIf { it != 0L } ?: return false
        val source = pendingSource
        return withContext(Dispatchers.IO) {
            val path = if (url != null && (url.startsWith("http://", true) || url.startsWith("https://", true))) {
                resolveCachedSubtitlePath(url) ?: downloadSubtitleToCache(url)
            } else url
            ensureActive()
            if (current != handle || source !== pendingSource) return@withContext false
            if (url != null && path == null) return@withContext false
            NativePlayerBridge.selectSecondarySubtitle(current, trackId?.toIntOrNull() ?: -1, path.orEmpty())
        }
    }

    override fun applySecondarySubtitleStyle(style: SubtitleStyleState, delayMs: Int, useLibass: Boolean) {
        if (!supportsSecondarySubtitles) return
        val importedFont = style.importedFontId?.let(SubtitleFontResolver::resolveImported)
        val fontsDir = if (importedFont != null) SubtitleFontResolver.fontsDir(style.importedFontId) else ""
        val safeFont = (importedFont ?: style.fontName).filterNot { it in "\\{}\r\n" }
        val outline = style.resolveWindowsSubtitleOutline()
        // mpv's text subtitle blur uses a 288-unit script height. ASS overlay tags use 720.
        val overlayBlur = outline.blur.toDouble() * (720.0 / 288.0)
        val size = style.toMpvSubtitleFontSize()
        val tags = buildString {
            append("\\fn").append(safeFont).append("\\fs").append(size)
            append("\\b").append(if (style.bold) 1 else 0)
            append("\\bord").append(outline.strokeWidth)
            append("\\shad").append(outline.shadowOffset).append("\\blur").append(overlayBlur)
            append(style.textColor.toAssColorTags(1))
            append(style.outlineColor.toAssColorTags(3))
            append(outline.shadowColor.toAssColorTags(4))
        }
        executePlayerCommand { current ->
            val boxTags = if (outline.boxColor.alpha > 0f) outline.boxColor.toAssColorTags(1) else ""
            NativePlayerBridge.setSecondarySubtitleStyle(current, tags, boxTags, fontsDir, style.bottomOffset, delayMs, useLibass)
        }
    }

    override fun setSubtitleUri(url: String) {
        log.d { "setSubtitleUri ${url.toPlaybackLogKey()} handle=$handle" }
        cancelInFlightSubtitleDownload()
        pendingSubtitleUri = url
        val current = handle.takeIf { it != 0L } ?: return

        val isRemote = url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)
        if (!isRemote) {
            executePlayerCommand { activeHandle ->
                NativePlayerBridge.clearExternalSubtitles(activeHandle)
                NativePlayerBridge.addSubtitleUrl(activeHandle, url)
                applyPendingSubtitleSettingsDirect(activeHandle)
            }
            return
        }

        val cachedPath = resolveCachedSubtitlePath(url)
        if (cachedPath != null) {
            log.d { "setSubtitleUri using cached file=$cachedPath handle=$current" }
            executePlayerCommand { activeHandle ->
                NativePlayerBridge.clearExternalSubtitles(activeHandle)
                NativePlayerBridge.addSubtitleUrl(activeHandle, cachedPath)
                applyPendingSubtitleSettingsDirect(activeHandle)
            }
            return
        }

        ensureScopesActive()
        inFlightSubtitleDownloadJob = downloadScope.launch {
            log.d { "setSubtitleUri downloading asynchronously url=${url.toPlaybackLogKey()}" }
            val downloadedPath = downloadSubtitleToCache(url)
            if (!isActive) return@launch
            if (downloadedPath != null) {
                log.d { "setSubtitleUri download complete file=$downloadedPath handle=$handle" }
                executePlayerCommand { activeHandle ->
                    NativePlayerBridge.clearExternalSubtitles(activeHandle)
                    NativePlayerBridge.addSubtitleUrl(activeHandle, downloadedPath)
                    applyPendingSubtitleSettingsDirect(activeHandle)
                }
            } else {
                log.w { "setSubtitleUri download failed for ${url.toPlaybackLogKey()}" }
            }
        }
    }

    override fun clearExternalSubtitle() {
        cancelInFlightSubtitleDownload()
        pendingSubtitleUri = null
        log.d { "clearExternalSubtitle handle=$handle" }
        executePlayerCommand { activeHandle ->
            NativePlayerBridge.clearExternalSubtitles(activeHandle)
        }
    }

    override fun clearExternalSubtitleAndSelect(trackIndex: Int) {
        cancelInFlightSubtitleDownload()
        pendingSubtitleUri = null
        val current = handle.takeIf { it != 0L } ?: return
        val cachedTrackId = if (trackIndex < 0) -1 else resolveTrackId(trackIndex, cachedSubtitleTracks)
        executePlayerCommand { activeHandle ->
            val trackId = if (trackIndex < 0) {
                -1
            } else {
                cachedTrackId ?: run {
                    val tracks = decodeTracks(activeHandle) { NativePlayerBridge.subtitleTracksJson(it) }
                    cachedSubtitleTracks = tracks
                    resolveTrackId(trackIndex, tracks)
                } ?: run {
                    log.w { "clearExternalSubtitleAndSelect missing track index=$trackIndex count=${cachedSubtitleTracks.size} handle=$activeHandle" }
                    return@executePlayerCommand
                }
            }
            log.d { "clearExternalSubtitleAndSelect trackIndex=$trackIndex trackId=$trackId handle=$activeHandle" }
            NativePlayerBridge.clearExternalSubtitlesAndSelect(activeHandle, trackId)
            applyPendingSubtitleSettingsDirect(activeHandle)
        }
    }

    override fun setAudioUri(url: String) {
        log.d { "setAudioUri ${url.toPlaybackLogKey()} handle=$handle" }
        pendingAudioUri = url
        val current = handle.takeIf { it != 0L } ?: return
        if (attachedSource?.sourceAudioUrl == url) return
        executePlayerCommand { activeHandle ->
            NativePlayerBridge.addAudioUrl(activeHandle, url)
        }
    }

    override fun setSubtitleVisible(visible: Boolean) {
        handle.takeIf { it != 0L }?.let { NativePlayerBridge.setSubtitleVisible(it, visible) }
    }

    override fun setSubtitleDelayMs(delayMs: Int) {
        val clamped = delayMs.coerceIn(SUBTITLE_DELAY_MIN_MS, SUBTITLE_DELAY_MAX_MS)
        pendingSubtitleDelayMs = clamped
        executePlayerCommand { activeHandle ->
            NativePlayerBridge.setSubtitleDelayMs(activeHandle, clamped)
        }
    }

    override fun applySubtitleStyle(style: SubtitleStyleState, useLibass: Boolean) {
        pendingSubtitleStyle = style
        pendingUseLibass = useLibass
        executePlayerCommand { activeHandle ->
            applySubtitleStyle(activeHandle, style, useLibass)
        }
    }

    private fun applyPendingSubtitleSettings(targetHandle: Long = handle) {
        val target = targetHandle.takeIf { it != 0L } ?: handle.takeIf { it != 0L } ?: return
        ensureScopesActive()
        playerScope.launch {
            val activeHandle = synchronized(lifecycleLock) {
                if (handle == target) handle else target
            }.takeIf { it != 0L } ?: return@launch
            applyPendingSubtitleSettingsDirect(activeHandle)
        }
    }

    private fun applyPendingSubtitleSettingsDirect(handle: Long) {
        if (handle == 0L) return
        pendingSubtitleDelayMs?.let { delayMs ->
            NativePlayerBridge.setSubtitleDelayMs(handle, delayMs)
        }
        pendingSubtitleStyle?.let { style ->
            applySubtitleStyle(handle, style, pendingUseLibass)
        }
    }

    private fun applySubtitleStyle(handle: Long, style: SubtitleStyleState, useLibass: Boolean) {
        val applyLibass = useLibass
        val isBackgroundBox = style.outlineEffect == SubtitleOutlineEffect.BACKGROUND_BOX
        val resolvedBoxColor = style.backgroundBoxColor
        val resolvedOutlineSize = if (!style.outlineEnabled) 0f else when (style.outlineEffect) {
            SubtitleOutlineEffect.NONE -> 0f
            SubtitleOutlineEffect.BACKGROUND_BOX -> 0f
            SubtitleOutlineEffect.SOFT_GLOW -> (style.outlineWidth.toFloat() * 1.5f).coerceAtLeast(3f)
            SubtitleOutlineEffect.OUTLINE,
            SubtitleOutlineEffect.OUTLINE_AND_SHADOW -> if (style.outlineEffect.needsOutline) {
                style.outlineWidth.toFloat()
            } else {
                0f
            }
        }

        val resolvedBackgroundColor = if (isBackgroundBox) {
            resolvedBoxColor.toMpvColorString()
        } else {
            androidx.compose.ui.graphics.Color.Transparent.toMpvColorString()
        }
        val resolvedOutlineColor = if (isBackgroundBox) {
            resolvedBoxColor.toMpvColorString()
        } else {
            style.outlineColor.toMpvColorString()
        }

        NativePlayerBridge.applySubtitleStyle(
            handle = handle,
            textColor = style.textColor.toMpvColorString(),
            backgroundColor = resolvedBackgroundColor,
            outlineColor = resolvedOutlineColor,
            outlineSize = resolvedOutlineSize,
            bold = style.bold,
            fontSize = style.toMpvSubtitleFontSize(),
            subPos = style.toMpvSubtitlePosition(),
            useLibass = applyLibass,
            stripSdh = style.stripSdh,
        )

        if (!applyLibass) {
            val importedFont = style.importedFontId?.let {
                com.nuvio.app.features.player.SubtitleFontResolver.resolveImported(it)
            }
            NativePlayerBridge.setSubtitleAppearance(
                handle = handle,
                font = importedFont ?: style.fontName,
                fontsDir = if (importedFont != null) com.nuvio.app.features.player.SubtitleFontResolver.fontsDir() else "",
                shadowColor = style.outlineColor.toMpvColorString(),
                shadowOffset = if (style.outlineEnabled && style.outlineEffect == SubtitleOutlineEffect.OUTLINE_AND_SHADOW) {
                    (style.outlineWidth + 1f).coerceIn(2f, 5f)
                } else if (isBackgroundBox) 4f else 0f,
            )
        }
        WindowsMpvSubStyleHelper.applyExtendedSubtitleStyle(
            bridgeHandle = handle,
            style = style,
            useLibass = applyLibass,
        )
    }

    private fun decodeTracks(readJson: (Long) -> String): List<NativeMpvTrack> =
        decodeTracks(handle, readJson)

    private fun decodeTracks(handle: Long, readJson: (Long) -> String): List<NativeMpvTrack> {
        val current = handle.takeIf { it != 0L } ?: return emptyList()
        return runCatching {
            json.decodeFromString<List<NativeMpvTrack>>(readJson(current))
        }.getOrDefault(emptyList())
    }

    private fun resolveCachedSubtitlePath(url: String): String? {
        val subtitlesDir = DesktopStorage.cacheDir.resolve("subtitles")
        if (!Files.exists(subtitlesDir)) return null
        val hash = hashUrl(url)
        val extensions = listOf(resolveSubtitleExtension(url), "srt", "vtt", "ass", "ssa", "sub").distinct()
        for (ext in extensions) {
            val file = subtitlesDir.resolve("$hash.$ext")
            if (Files.exists(file) && Files.isRegularFile(file) && Files.size(file) > 0L) {
                // Keep reused subtitles fresh for the age-based cache trim in NativePlayerBridge.
                runCatching { Files.setLastModifiedTime(file, java.nio.file.attribute.FileTime.fromMillis(System.currentTimeMillis())) }
                return file.toAbsolutePath().toString()
            }
        }
        return null
    }

    private suspend fun downloadSubtitleToCache(url: String): String? = withContext(Dispatchers.IO) {
        val subtitlesDir = DesktopStorage.cacheDir.resolve("subtitles")
        runCatching { Files.createDirectories(subtitlesDir) }
        val hash = hashUrl(url)
        val initialExt = resolveSubtitleExtension(url)
        val tempFile = subtitlesDir.resolve("$hash-${System.nanoTime()}.tmp")

        try {
            val encodedUrl = url.encodeUnsafeHttpUrlCharacters()
            val request = Request.Builder()
                .url(encodedUrl)
                .header("User-Agent", "Mozilla/5.0")
                .build()
            val call = subtitleDownloadClient.newCall(request)

            val response = suspendCancellableCoroutine { continuation ->
                continuation.invokeOnCancellation {
                    call.cancel()
                }
                call.enqueue(object : okhttp3.Callback {
                    override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                        continuation.resumeWith(Result.success(response))
                    }
                    override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {
                        continuation.resumeWith(Result.failure(e))
                    }
                })
            }

            val finalUrl = response.use { resp ->
                if (!resp.isSuccessful) {
                    log.w { "downloadSubtitleToCache HTTP ${resp.code} for ${url.toPlaybackLogKey()}" }
                    return@withContext null
                }
                val body = resp.body ?: return@withContext null
                body.byteStream().use { input ->
                    Files.copy(input, tempFile, StandardCopyOption.REPLACE_EXISTING)
                }
                resp.request.url.toString()
            }
            if (!expandHlsSubtitlePlaylist(tempFile, finalUrl)) return@withContext null

            if (!Files.exists(tempFile) || Files.size(tempFile) == 0L) {
                Files.deleteIfExists(tempFile)
                return@withContext null
            }

            val headerBytes = ByteArray(128)
            val readCount = Files.newInputStream(tempFile).use { it.read(headerBytes) }
            val finalExt = if (readCount > 0) {
                detectSubtitleExtension(headerBytes.copyOf(readCount), initialExt)
            } else {
                initialExt
            }
            val finalTargetFile = subtitlesDir.resolve("$hash.$finalExt")
            try {
                Files.move(tempFile, finalTargetFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            } catch (_: Exception) {
                Files.move(tempFile, finalTargetFile, StandardCopyOption.REPLACE_EXISTING)
            }
            finalTargetFile.toAbsolutePath().toString()
        } catch (e: Exception) {
            if (e is CancellationException) {
                log.d { "downloadSubtitleToCache cancelled for ${url.toPlaybackLogKey()}" }
            } else {
                log.w(e) { "downloadSubtitleToCache error for ${url.toPlaybackLogKey()}" }
            }
            null
        } finally {
            runCatching { Files.deleteIfExists(tempFile) }
        }
    }

    /**
     * An HLS subtitle rendition (offered by [HlsStartupTrim]) is a playlist of WebVTT segments:
     * replace [file] with the segments joined into one WebVTT file. Leaves other files alone.
     */
    private fun expandHlsSubtitlePlaylist(file: Path, playlistUrl: String): Boolean {
        val head = Files.newInputStream(file).use { it.readNBytes(16) }
        if (!String(head, Charsets.UTF_8).trimStart('﻿').startsWith("#EXTM3U")) return true
        val base = java.net.URI(playlistUrl)
        val segments = Files.readAllLines(file, Charsets.UTF_8)
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .take(4_000)
            .map { segment -> base.resolve(segment).toString() }
        if (segments.isEmpty()) return false
        val merged = StringBuilder()
        for ((index, segmentUrl) in segments.withIndex()) {
            val request = Request.Builder()
                .url(segmentUrl.encodeUnsafeHttpUrlCharacters())
                .header("User-Agent", "Mozilla/5.0")
                .build()
            val text = subtitleDownloadClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    log.w { "HLS subtitle segment HTTP ${resp.code} for ${segmentUrl.toPlaybackLogKey()}" }
                    return false
                }
                resp.body?.string().orEmpty().removePrefix("﻿").replace("\r\n", "\n")
            }
            // Every segment repeats the WEBVTT header block; keep only the first one.
            merged.append(if (index == 0) text else text.substringAfter("\n\n", "")).append("\n\n")
        }
        Files.writeString(file, merged.toString())
        return true
    }
}

private fun hashUrl(url: String): String {
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest(url.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}

private fun resolveSubtitleExtension(url: String): String {
    val cleanUrl = url.substringBefore('?').substringBefore('#')
    val ext = cleanUrl.substringAfterLast('.', "").lowercase(Locale.ROOT)
    return when (ext) {
        "srt", "vtt", "ass", "ssa", "sub" -> ext
        else -> "srt"
    }
}

private fun detectSubtitleExtension(firstBytes: ByteArray, fallbackExt: String): String {
    val header = String(firstBytes, 0, minOf(firstBytes.size, 128), Charsets.UTF_8).trimStart()
    return when {
        header.startsWith("WEBVTT", ignoreCase = true) -> "vtt"
        header.startsWith("[Script Info]", ignoreCase = true) -> "ass"
        else -> fallbackExt
    }
}

private fun String.toPlaybackLogKey(): String {
    val scheme = substringBefore(':', missingDelimiterValue = "unknown")
        .takeIf { it.isNotBlank() }
        ?: "unknown"
    return "scheme=$scheme length=$length hash=${hashCode()}"
}

private fun String.shouldLogNativeControlEvent(): Boolean {
    val normalized = lowercase()
    if (com.nuvio.app.core.diagnostics.DebugLog.isEnabled) {
        return listOf("temporary", "hover", "preview", "pointer", "mouse", "activity", "heartbeat", "keepchromevisible", "scrubchange").none(normalized::contains)
    }
    return normalized.contains("audio") ||
        normalized.contains("subtitle") ||
        normalized.contains("speed") ||
        normalized.contains("scrub") ||
        normalized.contains("seek") ||
        normalized.contains("episode") ||
        normalized == "resize" ||
        normalized == "toggle"
}

@Serializable
private data class NativeMpvTrack(
    val index: Int = 0,
    val id: String = "",
    val label: String = "",
    val language: String = "",
    val codec: String = "",
    val selected: Boolean = false,
    val forced: Boolean = false,
)

private fun resolveTrackId(index: Int, tracks: List<NativeMpvTrack>): Int? =
    tracks.firstNotNullOfOrNull { track ->
        if (track.index == index) {
            track.id.toIntOrNull()
        } else {
            null
        }
    } ?: tracks.getOrNull(index)?.id?.toIntOrNull()

private fun Color.toAssColorTags(channel: Int): String {
    val argb = toMpvColorString().removePrefix("#")
    val opacity = 255 - argb.substring(0, 2).toInt(16)
    val bgr = argb.substring(6, 8) + argb.substring(4, 6) + argb.substring(2, 4)
    return "\\${channel}c&H$bgr&\\${channel}a&H${opacity.toHexByte()}&"
}

private fun Color.toMpvColorString(): String {
    val alphaInt = (alpha * 255f).toInt().coerceIn(0, 255)
    val redInt = (red * 255f).toInt().coerceIn(0, 255)
    val greenInt = (green * 255f).toInt().coerceIn(0, 255)
    val blueInt = (blue * 255f).toInt().coerceIn(0, 255)
    return buildString {
        append('#')
        append(alphaInt.toHexByte())
        append(redInt.toHexByte())
        append(greenInt.toHexByte())
        append(blueInt.toHexByte())
    }
}

private fun SubtitleStyleState.toMpvSubtitlePosition(): Int =
    (100 - (bottomOffset / 2)).coerceIn(0, 150)

private fun SubtitleStyleState.toMpvSubtitleFontSize(): Float =
    (fontSizeSp * 3f).coerceIn(18f, 96f)

private fun Int.toHexByte(): String {
    val digits = "0123456789ABCDEF"
    val value = coerceIn(0, 255)
    return buildString {
        append(digits[value / 16])
        append(digits[value % 16])
    }
}

private data class PendingSource(
    val sourceUrl: String,
    val sourceAudioUrl: String? = null,
    val headerLines: List<String>,
    val requestedHeaders: Map<String, String>,
    val fallbackFromHostCache: Boolean,
    val userAgentRetried: Boolean,
    val lavfOptions: String,
    val playWhenReady: Boolean,
    val initialPositionMs: Long,
    val decoderPriority: Int,
    val nvidiaRtxSuperResolutionEnabled: Boolean,
    val nvidiaRtxHdrEnabled: Boolean,
    val disableAudio: Boolean = false,
    val onError: (String?) -> Unit,
)

private fun Map<String, String>.toHeaderLines(): List<String> =
    entries.mapNotNull { (key, value) ->
        val cleanKey = key.trim()
        val cleanValue = value.trim()
        if (cleanKey.isBlank() || cleanValue.isBlank()) {
            null
        } else {
            "$cleanKey: $cleanValue"
        }
    }

private fun List<String>.toHeaderMap(): Map<String, String> =
    mapNotNull { line ->
        val separator = line.indexOf(':')
        if (separator <= 0) return@mapNotNull null
        line.substring(0, separator).trim() to line.substring(separator + 1).trim()
    }.toMap()

private fun String.toPlayerControlsAction(): PlayerControlsAction? =
    when (this) {
        "toggleChrome" -> PlayerControlsAction.ToggleChrome
        "back" -> PlayerControlsAction.Back
        "toggle" -> PlayerControlsAction.TogglePlayback
        "keyboardToggle" -> PlayerControlsAction.KeyboardTogglePlayback
        "seekBack" -> PlayerControlsAction.SeekBack
        "keyboardSeekBack" -> PlayerControlsAction.KeyboardSeekBack
        "keyboardSeek10Back" -> PlayerControlsAction.KeyboardSeek10Back
        "keyboardFineSeekBack" -> PlayerControlsAction.KeyboardFineSeekBack
        "seekForward" -> PlayerControlsAction.SeekForward
        "keyboardSeekForward" -> PlayerControlsAction.KeyboardSeekForward
        "keyboardSeek10Forward" -> PlayerControlsAction.KeyboardSeek10Forward
        "keyboardFineSeekForward" -> PlayerControlsAction.KeyboardFineSeekForward
        "keyboardVolumeDown" -> PlayerControlsAction.KeyboardVolumeDown
        "keyboardVolumeUp" -> PlayerControlsAction.KeyboardVolumeUp
        "pictureInPicture", "pip" -> PlayerControlsAction.PictureInPicture
        "resize" -> PlayerControlsAction.ResizeMode
        "speed" -> PlayerControlsAction.Speed
        "subtitles" -> PlayerControlsAction.Subtitles
        "audio" -> PlayerControlsAction.Audio
        "sources" -> PlayerControlsAction.Sources
        "episodes" -> PlayerControlsAction.Episodes
        "external" -> PlayerControlsAction.OpenExternalPlayer
        "submitIntro" -> PlayerControlsAction.SubmitIntro
        "videoSettings" -> PlayerControlsAction.VideoSettings
        "minimize" -> PlayerControlsAction.Minimize
        "expand" -> PlayerControlsAction.Expand
        else -> null
    }

private data class NativeControlsStructureKey(
    val state: PlayerControlsState,
    val isFullscreen: Boolean,
    val isInPip: Boolean,
    val playerUiScale: Int = 100,
    val edgeButtonGeometry: PlayerEdgeButtonGeometry = PlayerEdgeButtonGeometry(),
    val hlsQuality: HlsQualityControls = HlsQualityControls(),
    val shortcutsJson: String = "{}",
    val debugLogging: Boolean = false,
    val liveSessionToken: Long = 0L,
    val liveRewindSeconds: Int = 0,
)

internal data class HlsQualityControls(
    val options: List<PlayerControlQualityOption> = emptyList(),
    val selectedIndex: Int = -1,
    val switching: Boolean = false,
    val title: String = "Quality",
    /** The HLS audio renditions when the trimmed master kept one of several; empty otherwise. */
    val audioTracks: List<AudioTrack> = emptyList(),
) {
    /** Leading-comma JSON fields appended to the controls object. */
    fun toJsonFields(): String = buildString {
        // Same shape as the native track list; the controls page shows it instead of mpv's,
        // which only has the one rendition. The id is the rendition index the runtime maps back.
        append(",\"hlsAudioTracks\":[")
        audioTracks.forEachIndexed { i, track ->
            if (i > 0) append(',')
            append("{\"index\":").append(track.index)
            append(",\"id\":").append(JsonPrimitive(track.index.toString()))
            append(",\"label\":").append(JsonPrimitive(track.label))
            append(",\"language\":").append(JsonPrimitive(track.language.orEmpty()))
            append(",\"selected\":").append(track.isSelected)
            append(",\"forced\":false}")
        }
        append(']')
        append(",\"hlsQualityOptions\":[")
        options.forEachIndexed { i, option ->
            if (i > 0) append(',')
            append("{\"variantIndex\":").append(option.variantIndex)
            append(",\"label\":").append(JsonPrimitive(option.label))
            append('}')
        }
        append("],\"hlsQualitySelectedIndex\":").append(selectedIndex)
        append(",\"hlsQualitySwitching\":").append(switching)
        append(",\"qualityPanelTitle\":").append(JsonPrimitive(title))
    }
}

internal fun PlayerControlsState.toControlsJson(
    isFullscreen: Boolean,
    onImageReady: () -> Unit = {},
    windowsPlaybackStats: JsonObject? = null,
): String =
    buildString {
        append('{')
        appendJsonField("playerUiMode", playerUiMode)
        append(',')
        appendJsonField("seekPreviewEnabled", seekPreviewEnabled)
        append(",")
        appendJsonField("seekPreviewWhileDragging", seekPreviewWhileDragging)
        append(",")
        appendJsonField("seekPreviewWhileHovering", seekPreviewWhileHovering)
        append(",")
        appendJsonField("seekPreviewWhileKeyboardSeeking", seekPreviewWhileKeyboardSeeking)
        append(",")
        appendJsonField("seekPreviewThumbnailCount", seekPreviewThumbnailCount)
        append(',')
        appendJsonField("seekPreviewSizePercent", seekPreviewSizePercent)
        append(',')
        appendJsonField("seekPreviewSource", seekPreviewSource)
        append(',')
        appendJsonField("seekPreviewVttUrl", seekPreviewRuntime.vttUrl)
        append(',')
        appendJsonField("seekPreviewLookupPending", seekPreviewRuntime.lookupPending)
        append(',')
        appendJsonField("videoWidth", seekPreviewRuntime.videoWidth)
        append(',')
        appendJsonField("videoHeight", seekPreviewRuntime.videoHeight)
        append(',')
        appendJsonField("seekrImdbId", seekrImdbId)
        append(',')
        appendJsonField("seekrTmdbId", seekrTmdbId)
        append(',')
        appendJsonField("seekrSeason", seekrSeason)
        append(',')
        appendJsonField("seekrEpisode", seekrEpisode)
        append(',')
        appendJsonField("animeUpscalerEnabled", animeUpscalerEnabled)
        append(',')
        appendJsonField("animeUpscalerModeIndex", animeUpscalerModeIndex)
        append(',')
        appendJsonField("animeUpscalerOption", animeUpscalerOption.name.lowercase())
        append(',')
        appendJsonField("animeUpscalerActive", animeUpscalerActive)
        append(',')
        appendJsonField("mediaContentType", mediaContentType.name.lowercase())
        append(',')
        appendJsonField("isAutoBypassed", isAutoBypassed)
        append(',')
        appendJsonField("svpMode", svpMode)
        append(',')
        appendJsonField("svpActive", svpActive)
        append(',')
        appendJsonField("svpProfile", svpProfile)
        append(',')
        appendJsonField("svpAvailable", svpAvailable)
        append(',')
        appendJsonField("svpRuntimeBundled", DesktopHostOs.current == DesktopHostOs.WINDOWS)
        append(',')
        appendJsonField("audioNightMode", audioNightMode)
        append(',')
        append("\"audioNightModeLabels\":[")
        audioNightModeLabels.forEachIndexed { index, label ->
            if (index > 0) append(',')
            append(label.toJsonString())
        }
        append(']')
        append(',')
        appendJsonField("showSeekbarWhileSeeking", showSeekbarWhileSeeking)
        append(',')
        appendJsonField("showRemainingTime", showRemainingTime)
        append(',')
        appendJsonField("eyeFilterEnabled", eyeFilterEnabled)
        append(',')
        appendJsonField("eyeFilterColor", eyeFilterColor)
        append(',')
        appendJsonField("eyeFilterOpacity", eyeFilterOpacity)
        append(',')
        appendJsonField("grainFilterEnabled", PlayerSettingsRepository.uiState.value.grainFilterEnabled)
        append(',')
        appendJsonField("playerUiScale", PlayerSettingsRepository.uiState.value.playerUiScale)
        append(',')
        val autoHideMode = PlayerSettingsRepository.uiState.value.playerAutoHideMode
        appendJsonField("chromeAutoHideMs", autoHideMode.delayMs)
        append(',')
        appendJsonField("chromeAutoHideEdgesOnly", autoHideMode == PlayerAutoHideMode.EDGES_ONLY)
        append(',')
        appendJsonPixels("edgeButtonSize", PlayerEdgeButtonGeometryStore.current.size)
        append(',')
        appendJsonPixels("edgeButtonIconSize", PlayerEdgeButtonGeometryStore.current.iconSize)
        append(',')
        appendJsonPixels("edgeButtonLeft", PlayerEdgeButtonGeometryStore.current.left)
        append(',')
        appendJsonPixels("edgeButtonTop", PlayerEdgeButtonGeometryStore.current.top)
        append(',')
        appendJsonField("title", title)
        append(',')
        appendJsonField("episodeText", episodeText)
        append(',')
        appendJsonField("streamTitle", streamTitle)
        append(',')
        appendJsonField("providerName", providerName)
        append(',')
        appendJsonField("pauseOverlayEnabled", pauseOverlayEnabled)
        append(',')
        appendJsonField("pauseOverlayWatchingLabel", pauseOverlayWatchingLabel)
        append(',')
        appendJsonField("pauseOverlayLogo", pauseOverlayLogo.orEmpty())
        append(',')
        appendJsonField("pauseOverlayEpisodeInfo", pauseOverlayEpisodeInfo)
        append(',')
        appendJsonField("pauseOverlayEpisodeTitle", pauseOverlayEpisodeTitle)
        append(',')
        appendJsonField("pauseOverlayDescription", pauseOverlayDescription)
        append(',')
        appendJsonField("resizeModeLabel", resizeModeLabel)
        append(',')
        append("\"resizeModeOptions\":[")
        resizeModeOptions.forEachIndexed { index, option ->
            if (index > 0) append(',')
            append("{\"value\":").append(option.value).append(",\"label\":").append(option.label.toJsonString()).append('}')
        }
        append(']')
        append(',')
        appendJsonField("resizeModeValue", resizeModeValue)
        append(',')
        appendJsonField("resizeModePanelTitle", resizeModePanelTitle)
        append(',')
        appendJsonField("playbackSpeedLabel", playbackSpeedLabel)
        append(',')
        appendJsonField("holdToSpeedEnabled", holdToSpeedEnabled)
        append(',')
        appendJsonField("holdToSpeedValue", holdToSpeedValue)
        append(',')
        appendJsonField("isFullscreen", isFullscreen)
        append(',')
        appendJsonVolumeLevel("volumeLevel", volumeLevel)
        append(',')
        appendJsonVolumeLevel("maxVolumeLevel", maxVolumeLevel)
        append(',')
        appendJsonField("subtitlesLabel", subtitlesLabel)
        append(',')
        appendJsonField("audioLabel", audioLabel)
        append(',')
        appendJsonField("sourcesLabel", sourcesLabel)
        append(',')
        appendJsonField("episodesLabel", episodesLabel)
        append(',')
        appendJsonField("externalPlayerLabel", externalPlayerLabel)
        append(',')
        appendJsonField("playLabel", playLabel)
        append(',')
        appendJsonField("pauseLabel", pauseLabel)
        append(',')
        appendJsonField("toastPlayingLabel", toastLabels.playing)
        append(',')
        appendJsonField("toastPausedLabel", toastLabels.paused)
        append(',')
        appendJsonField("toastOnLabel", toastLabels.on)
        append(',')
        appendJsonField("toastOffLabel", toastLabels.off)
        append(',')
        appendJsonField("toastAudioLabel", toastLabels.audio)
        append(',')
        appendJsonField("toastSubtitlesLabel", toastLabels.subtitles)
        append(',')
        appendJsonField("toastNoAudioTracksLabel", toastLabels.noAudioTracks)
        append(',')
        appendJsonField("toastNoSubtitlesLabel", toastLabels.noSubtitles)
        append(',')
        appendJsonField("closeLabel", closeLabel)
        append(',')
        appendJsonField("mutedLabel", mutedLabel)
        append(',')
        appendJsonField("muteLabel", muteLabel)
        append(',')
        appendJsonField("unmuteLabel", unmuteLabel)
        append(',')
        appendJsonField("showRemainingTimeLabel", showRemainingTimeLabel)
        append(',')
        appendJsonField("showElapsedTimeLabel", showElapsedTimeLabel)
        append(',')
        appendJsonField("volumeLevelLabelFormat", volumeLevelLabelFormat)
        append(',')
        appendJsonField("submitIntroLabel", submitIntroLabel)
        append(',')
        appendJsonField("videoSettingsLabel", videoSettingsLabel)
        append(',')
        appendJsonField("playbackErrorTitle", playbackErrorTitle)
        append(',')
        appendJsonField("playbackErrorMessage", playbackErrorMessage)
        append(',')
        appendJsonField("playbackErrorActionLabel", playbackErrorActionLabel)
        append(',')
        appendJsonField("sourcesPanelTitle", sourcesPanelTitle)
        append(',')
        appendJsonField("episodesPanelTitle", episodesPanelTitle)
        append(',')
        appendJsonField("streamsPanelTitle", streamsPanelTitle)
        append(',')
        appendJsonField("allFilterLabel", allFilterLabel)
        append(',')
        appendJsonField("reloadLabel", reloadLabel)
        append(',')
        appendJsonField("backLabel", backLabel)
        append(',')
        appendJsonField("panelCloseLabel", panelCloseLabel)
        append(',')
        appendJsonField("cancelLabel", cancelLabel)
        append(',')
        appendJsonField("playingLabel", playingLabel)
        append(',')
        appendJsonField("noStreamsLabel", noStreamsLabel)
        append(',')
        appendJsonField("noEpisodesLabel", noEpisodesLabel)
        append(',')
        appendJsonField("submitIntroPanelTitle", submitIntroPanelTitle)
        append(',')
        appendJsonField("submitIntroSegmentTypeLabel", submitIntroSegmentTypeLabel)
        append(',')
        appendJsonField("submitIntroSegmentIntroLabel", submitIntroSegmentIntroLabel)
        append(',')
        appendJsonField("submitIntroSegmentRecapLabel", submitIntroSegmentRecapLabel)
        append(',')
        appendJsonField("submitIntroSegmentOutroLabel", submitIntroSegmentOutroLabel)
        append(',')
        appendJsonField("submitIntroStartTimeLabel", submitIntroStartTimeLabel)
        append(',')
        appendJsonField("submitIntroEndTimeLabel", submitIntroEndTimeLabel)
        append(',')
        appendJsonField("submitIntroCaptureLabel", submitIntroCaptureLabel)
        append(',')
        appendJsonField("submitIntroSubmitLabel", submitIntroSubmitLabel)
        append(',')
        appendJsonField("p2pConsentTitle", p2pConsentTitle)
        append(',')
        appendJsonField("p2pConsentBody", p2pConsentBody)
        append(',')
        appendJsonField("p2pConsentEnableLabel", p2pConsentEnableLabel)
        append(',')
        appendJsonField("p2pConsentCancelLabel", p2pConsentCancelLabel)
        append(',')
        appendJsonField("speedPanelTitle", speedPanelTitle)
        append(',')
        appendJsonField("audioTracksPanelTitle", audioTracksPanelTitle)
        append(',')
        appendJsonField("noAudioTracksLabel", noAudioTracksLabel)
        append(',')
        appendJsonField("subtitlesPanelTitle", subtitlesPanelTitle)
        append(',')
        appendJsonField("subtitleLanguagesLabel", subtitleLanguagesLabel)
        append(',')
        appendJsonField("subtitleBuiltInTabLabel", subtitleBuiltInTabLabel)
        append(',')
        appendJsonField("subtitleAddonsTabLabel", subtitleAddonsTabLabel)
        append(',')
        appendJsonField("subtitleStyleTabLabel", subtitleStyleTabLabel)
        append(',')
        appendJsonField("customSubtitleStyleLabel", customSubtitleStyleLabel)
        append(',')
        appendJsonField("forcedLabel", forcedLabel)
        append(',')
        appendJsonField("noneLabel", noneLabel)
        append(',')
        appendJsonField("fetchSubtitlesLabel", fetchSubtitlesLabel)
        append(',')
        appendJsonField("subtitleDelayLabel", subtitleDelayLabel)
        append(',')
        appendJsonField("resetLabel", resetLabel)
        append(',')
        appendJsonField("autoSyncLabel", autoSyncLabel)
        append(',')
        appendJsonField("reloadSmallLabel", reloadSmallLabel)
        append(',')
        appendJsonField("captureLineLabel", captureLineLabel)
        append(',')
        appendJsonField("selectAddonSubtitleFirstLabel", selectAddonSubtitleFirstLabel)
        append(',')
        appendJsonField("loadingSubtitleLinesLabel", loadingSubtitleLinesLabel)
        append(',')
        appendJsonField("fontSizeLabel", fontSizeLabel)
        append(',')
        appendJsonField("outlineLabel", outlineLabel)
        append(',')
        appendJsonField("boldLabel", boldLabel)
        append(',')
        appendJsonField("bottomOffsetLabel", bottomOffsetLabel)
        append(',')
        appendJsonField("colorLabel", colorLabel)
        append(',')
        appendJsonField("textOpacityLabel", textOpacityLabel)
        append(',')
        appendJsonField("outlineColorLabel", outlineColorLabel)
        append(',')
        appendJsonField("fontLabel", fontPicker.label)
        append(',')
        appendJsonField("fontImportLabel", fontPicker.importLabel)
        append(',')
        appendJsonField("fontImportHint", fontPicker.importHint)
        append(',')
        appendJsonField("fontImportError", fontPicker.importError)
        append(',')
        appendJsonField("doneLabel", fontPicker.doneLabel)
        append(',')
        appendJsonField("fontRemoveLabel", fontPicker.removeLabel)
        append(',')
        appendJsonField("subtitleFontImportFailed", fontPicker.importFailed)
        append(',')
        appendJsonArrayField("subtitleFonts", fontPicker.items) {
            append("{\"id\":").append(it.id.toJsonString())
            append(",\"label\":").append(it.label.toJsonString())
            append('}')
        }
        append(',')
        appendJsonField("noSubtitleLinesFoundLabel", noSubtitleLinesFoundLabel)
        append(',')
        appendJsonField("resetDefaultsLabel", resetDefaultsLabel)
        append(',')
        appendJsonField("onLabel", onLabel)
        append(',')
        appendJsonField("offLabel", offLabel)
        append(',')
        appendJsonField("themeAccentColor", theme.themeAccentColor)
        append(',')
        appendJsonArrayField("themeAccentGradientColors", theme.themeAccentGradientColors) { append(it.toJsonString()) }
        append(',')
        appendJsonField("themeAccentStrongColor", theme.themeAccentStrongColor)
        append(',')
        appendJsonField("themeOnAccentColor", theme.themeOnAccentColor)
        append(',')
        appendJsonField("themeFocusColor", theme.themeFocusColor)
        append(',')
        appendJsonField("themeSelectedSurfaceColor", theme.themeSelectedSurfaceColor)
        append(',')
        appendJsonField("themeSelectedSurfaceHoverColor", theme.themeSelectedSurfaceHoverColor)
        append(',')
        appendJsonField("themeSelectedRingColor", theme.themeSelectedRingColor)
        append(',')
        appendJsonField("themeTimelineFillColor", theme.themeTimelineFillColor)
        append(',')
        appendJsonField("themeTimelineTrackColor", theme.themeTimelineTrackColor)
        append(',')
        appendJsonField("themeBufferingColor", theme.themeBufferingColor)
        append(',')
        appendJsonField("themeBufferingTrackColor", theme.themeBufferingTrackColor)
        append(',')
        appendJsonField("themeControlForegroundColor", theme.themeControlForegroundColor)
        append(',')
        appendJsonField("themeSurfaceElevatedColor", theme.themeSurfaceElevatedColor)
        append(',')
        appendJsonField("themeSurfaceCardColor", theme.themeSurfaceCardColor)
        append(',')
        appendJsonField("themeSurfacePopoverColor", theme.themeSurfacePopoverColor)
        append(',')
        appendJsonField("themeTextPrimaryColor", theme.themeTextPrimaryColor)
        append(',')
        appendJsonField("themeTextSecondaryColor", theme.themeTextSecondaryColor)
        append(',')
        appendJsonField("themeTextMutedColor", theme.themeTextMutedColor)
        append(',')
        appendJsonField("themeBorderDefaultColor", theme.themeBorderDefaultColor)
        append(',')
        appendJsonField("themeDangerColor", theme.themeDangerColor)
        append(',')
        appendJsonField("isPlaying", isPlaying)
        append(',')
        appendJsonField("isEnded", isEnded)
        append(',')
        appendJsonField("isLoading", isLoading)
        append(',')
        appendJsonField("isLive", playback.isLive)
        append(',')
        appendJsonField("liveLabel", playback.liveLabels.live)
        append(',')
        appendJsonField("goToLiveLabel", playback.liveLabels.goToLive)
        append(',')
        appendJsonField(
            "pipLabel",
            if (DesktopHostOs.current == DesktopHostOs.WINDOWS ||
                DesktopHostOs.current == DesktopHostOs.MACOS
            ) {
                pipLabel
            } else {
                ""
            },
        )
        append(',')
        appendJsonField("minimizeLabel", minimizeLabel)
        append(',')
        appendJsonField("lockLabel", lockLabel)
        append(',')
        appendJsonField("unlockLabel", unlockLabel)
        append(',')
        appendJsonField("isInPip", DesktopPlayerPictureInPicture.isEnabled)
        append(',')
        appendJsonField("isMiniPlayer", DesktopPlayerPictureInPicture.isEnabled && DesktopPlayerPictureInPicture.isDocked)
        append(',')
        appendJsonField("controlsVisible", controlsVisible)
        append(',')
        appendJsonArrayField("parentalWarnings", parentalWarnings) { appendParentalWarningJson(it) }
        append(',')
        appendJsonField("showParentalGuide", showParentalGuide)
        append(',')
        appendJsonField("showOpeningOverlay", showOpeningOverlay)
        append(',')
        appendJsonField("openingArtwork", openingArtwork.orEmpty())
        append(',')
        appendJsonField("openingLogo", openingLogo.orEmpty())
        append(',')
        appendJsonField("openingTitle", openingTitle)
        append(',')
        appendJsonField("openingMessage", openingMessage.orEmpty())
        append(',')
        appendJsonField("openingProgress", openingProgress)
        append(',')
        appendJsonField("skipPromptVisible", skipPromptVisible)
        append(',')
        appendJsonField("skipPromptLabel", skipPromptLabel)
        append(',')
        appendJsonField("skipPromptStartMs", skipPromptStartMs)
        append(',')
        appendJsonField("skipPromptEndMs", skipPromptEndMs)
        append(',')
        appendJsonField("skipPromptDismissed", skipPromptDismissed)
        append(',')
        appendJsonField("nextEpisodeVisible", nextEpisodeVisible)
        append(',')
        appendJsonField("nextEpisodeHeaderLabel", nextEpisodeHeaderLabel)
        append(',')
        appendJsonField("nextEpisodeTitle", nextEpisodeTitle)
        append(',')
        appendJsonField("nextEpisodeThumbnail", nextEpisodeThumbnail)
        append(',')
        appendJsonField("nextEpisodeThumbnailBlurred", nextEpisodeThumbnailBlurred)
        append(',')
        appendJsonField("nextEpisodeStatus", nextEpisodeStatus)
        append(',')
        appendJsonField("nextEpisodeActionLabel", nextEpisodeActionLabel)
        append(',')
        appendJsonField("nextEpisodePlayable", nextEpisodePlayable)
        append(',')
        appendJsonField("nextEpisodeIsFiller", nextEpisodeIsFiller)
        append(',')
        appendJsonField("nextEpisodeIsMixed", nextEpisodeIsMixed)
        append(',')
        appendJsonField("nextEpisodeExitLabel", nextEpisodeExitLabel)
        append(',')
        appendJsonField("showSubmitIntro", showSubmitIntro)
        append(',')
        appendJsonField("showVideoSettings", showVideoSettings)
        append(',')
        appendJsonField("showSources", showSources)
        append(',')
        appendJsonField("showEpisodes", showEpisodes)
        append(',')
        appendJsonField("showExternalPlayer", showExternalPlayer)
        append(',')
        appendJsonField("durationMs", durationMs)
        append(',')
        appendJsonField("positionMs", positionMs)
        append(',')
        appendJsonField("bufferedPositionMs", bufferedPositionMs)
        append(',')
        appendJsonField("sourceIsLoading", sourceIsLoading)
        append(',')
        appendJsonArrayField("sourceFilters", sourceFilters) { appendFilterItemJson(it) }
        append(',')
        appendJsonArrayField("sourceItems", sourceItems) { appendSourceItemJson(it) }
        append(',')
        appendJsonField("sourceReleaseDate", sourceReleaseDate)
        append(',')
        appendJsonField("sourceRating", sourceRating)
        append(',')
        appendJsonField("sourceIsFiller", sourceIsFiller)
        append(',')
        appendJsonField("sourceIsMixed", sourceIsMixed)
        append(',')
        appendJsonArrayField("episodeItems", episodeItems) { appendEpisodeItemJson(it) }
        append(',')
        appendJsonArrayField("episodeSeasons", episodeSeasons) { appendSeasonItemJson(it) }
        append(',')
        appendJsonField("episodeStreamsVisible", episodeStreamsVisible)
        append(',')
        appendJsonField("episodeStreamsIsLoading", episodeStreamsIsLoading)
        append(',')
        appendJsonField("selectedEpisodeLabel", selectedEpisodeLabel)
        append(',')
        appendJsonField("selectedEpisodeReleaseDate", selectedEpisodeReleaseDate)
        append(',')
        appendJsonField("selectedEpisodeRating", selectedEpisodeRating)
        append(',')
        appendJsonField("selectedEpisodeIsFiller", selectedEpisodeIsFiller)
        append(',')
        appendJsonField("selectedEpisodeIsMixed", selectedEpisodeIsMixed)
        append(',')
        appendJsonArrayField("episodeStreamFilters", episodeStreamFilters) { appendFilterItemJson(it) }
        append(',')
        appendJsonArrayField("episodeStreamItems", episodeStreamItems) { appendSourceItemJson(it) }
        append(',')
        appendJsonField("blurUnwatchedEpisodes", blurUnwatchedEpisodes)
        append(',')
        appendJsonField("unblurEpisodesOnHover", unblurEpisodesOnHover)
        append(',')
        appendJsonField("submitIntroSegmentType", submitIntroSegmentType)
        append(',')
        appendJsonField("submitIntroContentKey", submitIntroContentKey)
        append(',')
        appendJsonField("submitIntroStartTime", submitIntroStartTime)
        append(',')
        appendJsonField("submitIntroEndTime", submitIntroEndTime)
        append(',')
        appendJsonField("isSubmitIntroSubmitting", isSubmitIntroSubmitting)
        append(',')
        appendJsonField("submitIntroStatusMessage", submitIntroStatusMessage)
        append(',')
        appendJsonField("showP2pConsent", showP2pConsent)
        append(',')
        appendJsonField("secondarySubtitleSupported", subtitleAppearance.slots.supported)
        append(',')
        appendJsonField("secondarySubtitleMenu", subtitleAppearance.slots.secondarySelected)
        append(',')
        appendJsonField("secondarySubtitleActive", subtitleAppearance.slots.secondaryActive)
        append(',')
        appendJsonField("primarySubtitleLabel", subtitleAppearance.slots.primaryLabel)
        append(',')
        appendJsonField("secondarySubtitleLabel", subtitleAppearance.slots.secondaryLabel)
        append(',')
        appendJsonField("subtitleActiveTab", subtitleActiveTab)
        append(',')
        appendJsonArrayField("subtitleLanguageItems", subtitleLanguageItems) { appendSubtitleLanguageItemJson(it) }
        append(',')
        appendJsonArrayField("subtitleOptionItems", subtitleOptionItems) { appendSubtitleOptionItemJson(it) }
        append(',')
        appendJsonField("selectedSubtitleLanguageKey", selectedSubtitleLanguageKey)
        append(',')
        appendJsonField("selectedSubtitleOptionId", selectedSubtitleOptionId)
        append(',')
        appendJsonArrayField("addonSubtitleItems", addonSubtitleItems) { appendAddonSubtitleItemJson(it) }
        append(',')
        appendJsonField("isLoadingAddonSubtitles", isLoadingAddonSubtitles)
        append(',')
        appendJsonField("selectedAddonSubtitleId", selectedAddonSubtitleId)
        append(',')
        appendJsonField("useCustomSubtitles", useCustomSubtitles)
        append(',')
        appendJsonField("customSubtitleStylingEnabled", customSubtitleStylingEnabled)
        append(',')
        appendJsonField("subtitleDelayMs", subtitleDelayMs)
        append(',')
        appendJsonField("hasSelectedAddonSubtitle", hasSelectedAddonSubtitle)
        append(',')
        appendJsonField("subtitleAutoSyncCapturedPositionMs", subtitleAutoSyncCapturedPositionMs)
        append(',')
        appendJsonArrayField("subtitleAutoSyncCues", subtitleAutoSyncCues) { appendSubtitleCueItemJson(it) }
        append(',')
        appendJsonField("subtitleAutoSyncIsLoading", subtitleAutoSyncIsLoading)
        append(',')
        appendJsonField("subtitleAutoSyncErrorMessage", subtitleAutoSyncErrorMessage)
        append(',')
        appendJsonField("subtitleStyle", subtitleStyle)
        append(',')
        appendJsonArrayField("subtitleColorSwatches", SubtitleColorSwatches.map { it.toStorageHexString() }) { append(it.toJsonString()) }
        append(',')
        appendJsonArrayField("subtitleOutlineColorSwatches", SubtitleOutlineColorSwatches.map { it.toStorageHexString() }) { append(it.toJsonString()) }
        append(',')
        appendJsonField("closeModalsToken", closeModalsToken)
        append(',')
        appendJsonField("submitIntroSuccessToken", submitIntroSuccessToken)
        append(',')
        appendJsonField("notificationMessage", notificationMessage)
        append(',')
        appendJsonField("notificationToken", notificationToken)
        append(',')
        appendJsonField("showPlaybackTimeOverlay", showPlaybackTimeOverlay)
        append(',')
        appendJsonField("showTorrentStatsOverlay", showTorrentStatsOverlay)
        append(',')
        appendJsonField("torrentStatsText", torrentStatsText)
        if (windowsPlaybackStats != null) {
            append(",\"playbackStats\":").append(windowsPlaybackStats)
        } else if (playbackStats != null) {
            append(",\"playbackStats\":{")
            appendJsonField("videoCodec", playbackStats.videoCodec)
            append(',')
            appendJsonField("videoDecoder", playbackStats.videoDecoder)
            append(',')
            appendJsonField("videoResolution", playbackStats.videoResolution)
            append(',')
            appendJsonField("videoColor", playbackStats.videoColor)
            append(',')
            append("\"containerFps\":").append(playbackStats.containerFps)
            append(',')
            append("\"outputFps\":").append(playbackStats.outputFps)
            append(',')
            append("\"displayFps\":").append(playbackStats.displayFps)
            append(',')
            appendJsonField("videoBitrateKbps", playbackStats.videoBitrateKbps)
            append(',')
            appendJsonField("droppedFrames", playbackStats.droppedFrames)
            append(',')
            appendJsonField("voDroppedFrames", playbackStats.voDroppedFrames)
            append(',')
            appendJsonField("audioCodec", playbackStats.audioCodec)
            append(',')
            appendJsonField("audioChannels", playbackStats.audioChannels)
            append(',')
            appendJsonField("audioSampleRateHz", playbackStats.audioSampleRateHz)
            append(',')
            appendJsonField("audioBitrateKbps", playbackStats.audioBitrateKbps)
            append(',')
            append("\"cacheDurationSec\":").append(playbackStats.cacheDurationSec)
            append(',')
            appendJsonField("cacheUsedBytes", playbackStats.cacheUsedBytes)
            append(',')
            appendJsonField("cacheSpeedBytes", playbackStats.cacheSpeedBytes)
            append('}')
        } else {
            append(",\"playbackStats\":null")
        }
        append(',')
        appendJsonArrayField("badges", badges) {
            append("{\"name\":").append(it.name.toJsonString())
            append(",\"imageUrl\":").append(it.imageURL.toJsonString())
            append(",\"tagColor\":").append(it.tagColor.toJsonString())
            append(",\"tagStyle\":").append(it.tagStyle.toJsonString())
            append(",\"borderColor\":").append(it.borderColor.toJsonString())
            append('}')
        }
        append(',')
        appendJsonArrayField("chapters", chapterControls.chapters) {
            append("{\"startMs\":").append(it.startMs)
            append(",\"title\":").append(it.title.toJsonString())
            append('}')
        }
        append(',')
        appendJsonField("chapterTitleEnabled", chapterControls.chapterTitleEnabled)
        append(',')
        appendJsonField("chaptersLabel", chapterControls.chaptersLabel)
        append(',')
        appendJsonField("chaptersPanelTitle", chapterControls.chaptersPanelTitle)
        append(',')
        appendJsonField("chapterRemainingTemplate", chapterControls.chapterRemainingTemplate)
        append(',')
        appendJsonField("autoSyncedLabel", autoSyncedLabel)
        append(',')
        appendJsonField("subtitleSyncState", subtitleSyncState)
        append(',')
        appendJsonField("subtitleSyncStateLabel", subtitleSyncStateLabel)
        append(',')
        appendJsonField("subtitleSyncStatusTitle", subtitleSyncStatusTitle)
        append(',')
        append("\"playbackStatsMetadata\":")
        val metadata = playbackStatsMetadata?.let {
            it.copy(providerLogo = it.providerLogo?.let { logo -> WebviewImages.resolve(logo, onImageReady) })
        }
        append(partyJson.encodeToString(metadata))
        append(",\"party\":")
        append(partyJson.encodeToString(PlayerControlPartyState.serializer(), party.withWebviewImages(onImageReady)))
        append('}')
    }

private val partyJson = Json { encodeDefaults = true }

private fun PlayerControlPartyState.withWebviewImages(onImageReady: () -> Unit): PlayerControlPartyState =
    copy(profile = profile.copy(imageUrl = if (active) "" else WebviewImages.resolve(profile.imageUrl, onImageReady)))

private fun PlayerControlsState.nativeControlsStructureKey(): PlayerControlsState =
    copy(
        playback = playback.copy(isPlaying = false, isLoading = false),
        durationMs = 0L,
        positionMs = 0L,
        bufferedPositionMs = 0L,
    )

private fun StringBuilder.appendJsonField(name: String, value: String) {
    append('"').append(name).append("\":")
    append(value.toJsonString())
}

private fun StringBuilder.appendJsonField(name: String, value: Boolean) {
    append('"').append(name).append("\":").append(value)
}

private fun StringBuilder.appendJsonField(name: String, value: Long) {
    append('"').append(name).append("\":").append(value)
}

private fun StringBuilder.appendJsonField(name: String, value: Float?) {
    append('"').append(name).append("\":")
    if (value == null || value.isNaN() || value.isInfinite()) {
        append("null")
    } else if (name == "holdToSpeedValue") {
        append(value.coerceIn(1f, 4f))
    } else if (name == "outlineWidth") {
        append(value.coerceIn(0.5f, 8f))
    } else {
        append(value.coerceIn(0f, 1f))
    }
}

private fun StringBuilder.appendJsonPixels(name: String, value: Float) {
    append('"').append(name).append("\":")
    append(if (value.isNaN() || value.isInfinite()) 0f else value.coerceIn(0f, 512f))
}

private fun StringBuilder.appendJsonVolumeLevel(name: String, value: Float?) {
    append('"').append(name).append("\":")
    if (value == null || value.isNaN() || value.isInfinite()) {
        append("null")
    } else {
        append(value.coerceDesktopPlayerVolumeLevel())
    }
}

private fun StringBuilder.appendJsonField(name: String, value: Int) {
    append('"').append(name).append("\":").append(value)
}

private fun StringBuilder.appendJsonField(name: String, value: SubtitleStyleState) {
    append('"').append(name).append("\":")
    appendSubtitleStyleJson(value)
}

private inline fun <T> StringBuilder.appendJsonArrayField(
    name: String,
    values: List<T>,
    appendValue: StringBuilder.(T) -> Unit,
) {
    append('"').append(name).append("\":[")
    values.forEachIndexed { index, value ->
        if (index > 0) append(',')
        appendValue(value)
    }
    append(']')
}

private fun StringBuilder.appendFilterItemJson(item: PlayerControlFilterItem) {
    append('{')
    appendJsonField("id", item.id)
    append(',')
    appendJsonField("label", item.label)
    append(',')
    appendJsonField("isSelected", item.isSelected)
    append(',')
    appendJsonField("isLoading", item.isLoading)
    append(',')
    appendJsonField("hasError", item.hasError)
    append('}')
}

private fun StringBuilder.appendSeasonItemJson(item: PlayerControlSeasonItem) {
    append('{')
    appendJsonField("season", item.season)
    append(',')
    appendJsonField("label", item.label)
    append(',')
    appendJsonField("isSelected", item.isSelected)
    append('}')
}

private fun StringBuilder.appendSourceItemJson(item: PlayerControlSourceItem) {
    append('{')
    appendJsonField("index", item.index)
    append(',')
    appendJsonField("filterId", item.filterId)
    append(',')
    appendJsonField("label", item.label)
    append(',')
    appendJsonField("subtitle", item.subtitle)
    append(',')
    appendJsonField("addonName", item.addonName)
    append(',')
    appendJsonField("addonLogo", item.addonLogo)
    append(',')
    appendJsonField("showAddonLogo", item.showAddonLogo)
    append(',')
    appendJsonField("isCurrent", item.isCurrent)
    append(',')
    appendJsonField("isEnabled", item.isEnabled)
    append(',')
    appendJsonField("formattedSize", item.formattedSize)
    append(',')
    appendJsonField("badgePlacement", item.badgePlacement)
    append(',')
    appendJsonArrayField("badges", item.badges) { badge ->
        append('{')
        appendJsonField("name", badge.name)
        append(',')
        appendJsonField("imageURL", badge.imageURL)
        append(',')
        appendJsonField("tagColor", badge.tagColor)
        append(',')
        appendJsonField("tagStyle", badge.tagStyle)
        append(',')
        appendJsonField("borderColor", badge.borderColor)
        append('}')
    }
    append('}')
}

private fun StringBuilder.appendEpisodeItemJson(item: PlayerControlEpisodeItem) {
    append('{')
    appendJsonField("index", item.index)
    append(',')
    appendJsonField("id", item.id)
    append(',')
    appendJsonField("title", item.title)
    append(',')
    appendJsonField("code", item.code)
    append(',')
    appendJsonField("overview", item.overview)
    append(',')
    appendJsonField("thumbnail", item.thumbnail)
    append(',')
    appendJsonField("released", item.released)
    append(',')
    appendJsonField("rating", item.rating)
    append(',')
    appendJsonField("season", item.season)
    append(',')
    appendJsonField("episode", item.episode)
    append(',')
    appendJsonField("isCurrent", item.isCurrent)
    append(',')
    appendJsonField("isWatched", item.isWatched)
    append(',')
    appendJsonField("isFiller", item.isFiller)
    append(',')
    appendJsonField("isMixed", item.isMixed)
    append('}')
}

private fun StringBuilder.appendAddonSubtitleItemJson(item: PlayerControlAddonSubtitleItem) {
    append('{')
    appendJsonField("index", item.index)
    append(',')
    appendJsonField("id", item.id)
    append(',')
    appendJsonField("display", item.display)
    append(',')
    appendJsonField("language", item.language)
    append(',')
    appendJsonField("languageLabel", item.languageLabel)
    append(',')
    appendJsonField("addonName", item.addonName)
    append(',')
    appendJsonField("isSelected", item.isSelected)
    append('}')
}

private fun StringBuilder.appendSubtitleLanguageItemJson(item: PlayerControlSubtitleLanguageItem) {
    append('{')
    appendJsonField("key", item.key)
    append(',')
    appendJsonField("label", item.label)
    append(',')
    appendJsonField("count", item.count)
    append(',')
    appendJsonField("isSelected", item.isSelected)
    append('}')
}

private fun StringBuilder.appendSubtitleOptionItemJson(item: PlayerControlSubtitleOptionItem) {
    append('{')
    appendJsonField("id", item.id)
    append(',')
    appendJsonField("languageKey", item.languageKey)
    append(',')
    appendJsonField("kind", item.kind)
    append(',')
    appendJsonField("index", item.index)
    append(',')
    appendJsonField("sourceLabel", item.sourceLabel)
    append(',')
    appendJsonField("title", item.title)
    append(',')
    appendJsonField("metadata", item.metadata)
    append(',')
    appendJsonField("formatBadge", item.formatBadge)
    append(',')
    appendJsonField("isSelected", item.isSelected)
    append(',')
    appendJsonField("isAutoSynced", item.isAutoSynced)
    append('}')
}

private fun StringBuilder.appendSubtitleCueItemJson(item: PlayerControlSubtitleCueItem) {
    append('{')
    appendJsonField("index", item.index)
    append(',')
    appendJsonField("timeMs", item.timeMs)
    append(',')
    appendJsonField("timeLabel", item.timeLabel)
    append(',')
    appendJsonField("text", item.text)
    append('}')
}

private fun StringBuilder.appendParentalWarningJson(item: ParentalWarning) {
    append('{')
    appendJsonField("label", item.label)
    append(',')
    appendJsonField("severity", item.severity)
    append(',')
    appendJsonField("level", item.level.name.lowercase())
    append('}')
}

private fun StringBuilder.appendSubtitleStyleJson(style: SubtitleStyleState) {
    append('{')
    appendJsonField("textColor", style.textColor.toStorageHexString())
    append(',')
    appendJsonField("outlineColor", style.outlineColor.toStorageHexString())
    append(',')
    appendJsonField("backgroundColor", (if (style.outlineEffect == SubtitleOutlineEffect.BACKGROUND_BOX) style.backgroundBoxColor else style.backgroundColor).toStorageHexString())
    append(',')
    appendJsonField("outlineEnabled", style.outlineEnabled)
    append(',')
    appendJsonField("bold", style.bold)
    append(',')
    appendJsonField("fontSizeSp", style.fontSizeSp)
    append(',')
    appendJsonField("bottomOffset", style.bottomOffset)
    append(',')
    appendJsonField("fontId", style.importedFontId ?: style.fontName)
    append(',')
    appendJsonField("fontName", style.fontName)
    append(',')
    appendJsonField("outlineEffect", style.outlineEffect.id)
    append(',')
    appendJsonField("outlineWidth", style.outlineWidth)
    append('}')
}

private fun String.toJsonString(): String =
    buildString(length + 2) {
        append('"')
        for (char in this@toJsonString) {
            when (char) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> {
                    if (char.code < 0x20) {
                        append("\\u")
                        append(char.code.toString(16).padStart(4, '0'))
                    } else {
                        append(char)
                    }
                }
            }
        }
        append('"')
    }

private const val FIRST_FRAME_GRACE_NANOS = 120_000_000L
private const val FIRST_FRAME_TIMEOUT_NANOS = 2_000_000_000L

/** How long the exit shield holds the last frame fully up while the page beneath comes back. */
private const val EXIT_SHIELD_HOLD_MS = 120

private const val EXIT_SHIELD_FADE_MS = 300
