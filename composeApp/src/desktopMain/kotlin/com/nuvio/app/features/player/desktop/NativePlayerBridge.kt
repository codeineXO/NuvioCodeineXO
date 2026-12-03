package com.nuvio.app.features.player.desktop

import co.touchlab.kermit.Logger
import com.nuvio.app.core.storage.DesktopCache
import com.nuvio.app.core.storage.DesktopStorage
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

internal interface NativePlayerEventSink {
    fun onPlayerEvent(type: String, value: Double)
    fun onPlayerLog(prefix: String, level: Int, text: String)
}

internal object NativePlayerBridge {
    /** Directory the bridge library was loaded from; its libmpv is the one the bridge uses. */
    @Volatile
    var loadedRuntimeDirectory: File? = null
        private set

    private val windowsNativeRuntimeDependencyNames = listOf(
        "vcruntime140.dll",
        "vcruntime140_1.dll",
        "msvcp140.dll",
        "msvcp140_1.dll",
        "msvcp140_2.dll",
        "msvcp140_atomic_wait.dll",
        "msvcp140_codecvt_ids.dll",
        "concrt140.dll",
        "WebView2Loader.dll",
    )
    private val preloadStarted = AtomicBoolean(false)

    private val log = Logger.withTag("NativePlayerBridge")

    private val loadFailure: Throwable? = try {
        loadNativeLibrary()
        trimPlayerCaches()
        if (DesktopHostOs.current == DesktopHostOs.WINDOWS) {
            com.nuvio.app.features.player.SvpRuntimeInstaller.prepareForBridge(::configureSvpRuntime)
        }
        null
    } catch (error: Throwable) {
        log.e(error) { "native player library failed to load" }
        error
    }

    fun ensureLoaded() {
        val failure = loadFailure ?: return
        throw IllegalStateException(
            "Native player failed to load: ${failure.javaClass.simpleName}: ${failure.message}",
            failure,
        )
    }

    /**
     * Linux only: initialize GTK before any AWT/Compose/Skia code runs, so GDK's
     * types are registered once and canonically (prevents a GdkDisplayManager
     * GType conflict with Skiko on some JDK builds). Must be the first thing
     * main() calls. Approach from skoruppa's linux-webkitgtk branch.
     */
    external fun initGtkEarly(): Boolean

    external fun create(
        hostViewPtr: Long,
        sourceUrl: String,
        audioUrl: String,
        headerLines: Array<String>,
        lavfOptions: String,
        playWhenReady: Boolean,
        initialPositionMs: Long,
        controlsPageUrl: String,
        decoderPriority: Int,
        nvidiaRtxSuperResolutionEnabled: Boolean,
        nvidiaRtxHdrEnabled: Boolean,
        eventSink: NativePlayerEventSink,
    ): Long

    external fun createWindows(
        hostViewPtr: Long,
        sourceUrl: String,
        audioUrl: String,
        headerLines: Array<String>,
        lavfOptions: String,
        playWhenReady: Boolean,
        initialPositionMs: Long,
        controlsPageUrl: String,
        decoderPriority: Int,
        nvidiaRtxSuperResolutionEnabled: Boolean,
        nvidiaRtxHdrEnabled: Boolean,
        options: Array<String>?,
        /** Comma-separated mpv `alang`, applied before the first file opens; empty = none. */
        audioLanguages: String,
        eventSink: NativePlayerEventSink,
    ): Long

    /** Windows only: keep mpv at "v" and forward every message to [sinkClass].onMpvLog. */
    external fun setDebugLogging(enabled: Boolean, sinkClass: Class<*>)

    external fun validateWindowsMpvOptions(options: Array<String>): Array<String?>
    external fun usedDefaultWindowsMpvConfig(handle: Long): Boolean

    /** The player's mpv_handle pointer (Windows), or 0 when the player is gone. */
    external fun windowsMpvHandle(handle: Long): Long
    external fun windowsPlaybackStatsJson(handle: Long): String?
    /** The libmpv error the last file ended with, then its recent "level\tprefix\ttext" messages. */
    external fun windowsLoadErrorDetails(handle: Long): String?
    external fun setWindowsGlslShaders(handle: Long, shaders: Array<String>): Boolean
    external fun setWindowsAudioNightFilter(handle: Long, filter: String): Boolean
    /** Runs an mpv input command (e.g. `frame-step`) on the Windows player. */
    external fun windowsCommand(handle: Long, args: Array<String>): Boolean

    external fun dispose(handle: Long)
    external fun updateControls(handle: Long, controlsJson: String)

    /** macOS only: title, episode line, and poster for the system now-playing widget (Control Center). */
    external fun setNowPlayingMetadata(handle: Long, title: String, subtitle: String, artworkUrl: String)
    external fun requestFocus(handle: Long)
    external fun beginWindowDrag(handle: Long)
    external fun setWindowResizable(windowHwnd: Long, enabled: Boolean)
    external fun setWindowAspectRatio(windowHwnd: Long, ratio: Float)
    external fun layoutNativeSubviews(handle: Long)
    private external fun reparentSurfaceNative(handle: Long, hostViewPtr: Long)

    fun reparentSurface(handle: Long, hostViewPtr: Long): Boolean =
        runCatching { reparentSurfaceNative(handle, hostViewPtr) }.isSuccess
    external fun setPaused(handle: Long, paused: Boolean)
    external fun seekTo(handle: Long, positionMs: Long)
    external fun seekBy(handle: Long, offsetMs: Long)
    external fun setSpeed(handle: Long, speed: Float)
    external fun adjustVolume(handle: Long, delta: Float)
    external fun setVolume(handle: Long, level: Float)
    external fun volume(handle: Long): Float
    external fun setResizeMode(handle: Long, mode: Int)
    external fun durationMs(handle: Long): Long
    external fun positionMs(handle: Long): Long
    external fun bufferedPositionMs(handle: Long): Long
    external fun isLoading(handle: Long): Boolean
    external fun isOpeningWindowsSource(handle: Long): Boolean
    external fun isEnded(handle: Long): Boolean
    external fun isPaused(handle: Long): Boolean
    external fun speed(handle: Long): Float
    external fun audioTracksJson(handle: Long): String
    external fun subtitleTracksJson(handle: Long): String
    external fun stringProperty(handle: Long, name: String): String
    external fun selectAudioTrack(handle: Long, trackId: Int)
    external fun setAudioLanguages(handle: Long, languages: String)
    external fun selectSubtitleTrack(handle: Long, trackId: Int)
    external fun selectSecondarySubtitle(handle: Long, trackId: Int, path: String): Boolean
    external fun setSecondarySubtitleStyle(
        handle: Long,
        tags: String,
        box: String,
        fontsDir: String,
        offset: Int,
        delayMs: Int,
        useLibass: Boolean,
    )
    external fun setGlslShaders(handle: Long, shaders: String)
    external fun setAudioFilter(handle: Long, filter: String)
    external fun isSvpAvailable(): Boolean
    external fun configureSvpRuntime(directory: String): Boolean
    external fun setSvpFilter(handle: Long, enabled: Boolean, vpyPath: String): Boolean
    fun setPlaybackBufferPreset(handle: Long, preset: com.nuvio.app.features.player.PlaybackBufferPreset) {
        if (DesktopHostOs.current == DesktopHostOs.WINDOWS) {
            setPlaybackBufferPresetNative(handle, preset.nativeId)
        }
    }
    private external fun setPlaybackBufferPresetNative(handle: Long, presetId: Int)
    external fun addSubtitleUrl(handle: Long, url: String)
    external fun addAudioUrl(handle: Long, url: String)
    /** Windows only: replaces a source that has not started playing yet. */
    external fun reloadStartupSource(handle: Long, url: String): Boolean
    /** Windows only: swaps the playing file for [url], resuming at [positionMs]. */
    external fun replaceSource(handle: Long, url: String, positionMs: Long): Boolean
    external fun popLastImportedSubtitle(handle: Long): String?
    external fun clearExternalSubtitles(handle: Long)
    external fun clearExternalSubtitlesAndSelect(handle: Long, trackId: Int)
    external fun applyWindowChrome(
        windowHwnd: Long,
        darkMode: Boolean,
        captionColorRgb: Int,
        borderColorRgb: Int,
        textColorRgb: Int,
    )
    external fun setWindowBorderlessFullscreen(
        windowHwnd: Long,
        fullscreen: Boolean,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
    )
    external fun setMacosWindowFullscreen(windowViewPtr: Long, fullscreen: Boolean)

    external fun setSubtitleVisible(handle: Long, visible: Boolean)
    external fun setSubtitleDelayMs(handle: Long, delayMs: Int)
    external fun applySubtitleStyle(
        handle: Long,
        textColor: String,
        backgroundColor: String,
        outlineColor: String,
        outlineSize: Float,
        bold: Boolean,
        fontSize: Float,
        subPos: Int,
        useLibass: Boolean,
        stripSdh: Boolean,
    )
    external fun setSubtitleAppearance(
        handle: Long,
        font: String,
        fontsDir: String,
        shadowColor: String,
        shadowOffset: Float,
    )
    external fun warmupWebView2(controlsPageUrl: String): Boolean
    external fun shutdownWebView2Warmup()
    external fun setWindowsDisplaySleepInhibited(inhibited: Boolean): Boolean

    val controlsPageUrl: String by lazy {
        ensureLoaded()
        controlsPageAssets.url
    }
    private val controlsPageAssets: ControlsPageAssets by lazy { exportControlsPageAssets() }

    fun preloadAsync() {
        if (!preloadStarted.compareAndSet(false, true)) return
        Thread {
            val controlsPage = runCatching { controlsPageAssets }
                .getOrNull()
                ?: return@Thread
            // Linux warms the WebKitGTK engine through the same entry point
            // (the bridge maps warmupWebView2 to a hidden WebKitGTK view).
            if (DesktopHostOs.current == DesktopHostOs.WINDOWS ||
                DesktopHostOs.current == DesktopHostOs.LINUX
            ) {
                runCatching { warmupWebView2(controlsPage.url) }
            }
            if (DesktopHostOs.current == DesktopHostOs.WINDOWS) {
                runCatching { shutdownWebView2Warmup() }
            }
        }.apply {
            name = "nuvio-native-player-preload"
            isDaemon = true
            start()
        }
        if (DesktopHostOs.current == DesktopHostOs.LINUX) {
            Runtime.getRuntime().addShutdownHook(
                Thread {
                    runCatching { shutdownWebView2Warmup() }
                }.apply {
                    name = "nuvio-webview2-warmup-shutdown"
                }
            )
        }
    }

    /**
     * Downloaded subtitles and mpv's GPU shader cache (`gpu-shader-cache-dir`, set by the
     * Windows bridge) are never evicted by anything else, so bound them once per app run.
     */
    private fun trimPlayerCaches() {
        DesktopCache.trimDirectoryInBackground(
            DesktopStorage.cacheDir.resolve("subtitles"),
            maxAgeMs = SubtitleCacheMaxAgeMs,
            maxBytes = SubtitleCacheMaxBytes,
        )
        DesktopCache.trimDirectoryInBackground(
            DesktopStorage.cacheDir.resolve("mpv-shaders"),
            maxAgeMs = ShaderCacheMaxAgeMs,
            maxBytes = ShaderCacheMaxBytes,
        )
    }

    private fun loadNativeLibrary() {
        val platform = DesktopHostOs.current
        require(
            platform == DesktopHostOs.MACOS ||
                platform == DesktopHostOs.WINDOWS ||
                platform == DesktopHostOs.LINUX
        ) {
            "Native desktop playback is not implemented for $platform yet."
        }

        val libraryName = nativeLibraryName(platform)
        val platformDir = nativeDirectoryName(platform)
        findPackagedApplicationLibrary(platformDir, libraryName)?.let { packagedLibrary ->
            loadNativeRuntimeDependencies(platform, packagedLibrary.parentFile)
            System.load(packagedLibrary.absolutePath)
            loadedRuntimeDirectory = packagedLibrary.parentFile
            return
        }
        findLocalBuildLibrary(platformDir, libraryName)?.let { localLibrary ->
            copyLocalRuntimeResources(platformDir, localLibrary.parentFile)
            loadNativeRuntimeDependencies(platform, localLibrary.parentFile)
            System.load(localLibrary.absolutePath)
            loadedRuntimeDirectory = localLibrary.parentFile
            return
        }

        val resources = (listOf(libraryName) + bundledRuntimeResourceNames(platformDir))
            .mapNotNull { name ->
                NativePlayerBridge::class.java.getResource("/native/$platformDir/$name")?.let { url -> name to url }
            }
            .toMap()
        require(libraryName in resources) { "Missing native player resource: /native/$platformDir/$libraryName" }
        val directory = DesktopCache.installVersionedResources("native-player-bridge/$platformDir", resources).toFile()
        loadNativeRuntimeDependencies(platform, directory)
        System.load(directory.resolve(libraryName).absolutePath)
        loadedRuntimeDirectory = directory
        // Each bridge or libmpv change unpacks a new ~115 MB folder; drop the ones no instance has loaded.
        DesktopCache.pruneOtherVersionsInBackground(directory.toPath(), lockProbe = libraryName)
    }

    private fun findPackagedApplicationLibrary(platformDir: String, libraryName: String): File? {
        val resourcesDir = System.getProperty("compose.application.resources.dir")
            ?.takeIf(String::isNotBlank)
            ?.let(::File)
            ?: return null
        return resourcesDir.resolve("native/$platformDir/$libraryName").takeIf(File::isFile)
    }

    private fun loadNativeRuntimeDependencies(platform: DesktopHostOs, directory: File) {
        if (platform != DesktopHostOs.WINDOWS) return

        windowsNativeRuntimeDependencyNames.forEach { name ->
            val dependency = directory.resolve(name)
            if (dependency.exists()) {
                runCatching { System.load(dependency.absolutePath) }
                    .onFailure { error -> log.w(error) { "skipping runtime dependency $name" } }
            }
        }
    }

    private fun bundledRuntimeResourceNames(platformDir: String): List<String> {
        val indexResource = "/native/$platformDir/runtime-files.txt"
        val indexed = NativePlayerBridge::class.java.getResourceAsStream(indexResource)
            ?.bufferedReader()
            ?.useLines { lines ->
                lines.map(String::trim)
                    .filter { it.isNotEmpty() && !it.startsWith("#") }
                    .toList()
            }
            .orEmpty()
        if (indexed.isNotEmpty()) return indexed

        return when (platformDir) {
            "windows" -> listOf("libmpv-2.dll")
            else -> emptyList()
        }
    }

    private fun findLocalBuildLibrary(platformDir: String, libraryName: String): File? {
        val architectureDirectories = nativeArchitectureDirectoryNames(platformDir)
        val roots = listOf(
            File("composeApp/build/native/$platformDir"),
            File("build/native/$platformDir"),
        )
        val candidates = roots.map { it.resolve(libraryName) } + roots.flatMap { root ->
            architectureDirectories.map { architecture -> root.resolve(architecture).resolve(libraryName) }
        }
        return candidates.firstOrNull { it.exists() }
    }

    private fun nativeArchitectureDirectoryNames(platformDir: String): List<String> =
        when (platformDir) {
            "macos" -> when (System.getProperty("os.arch").lowercase()) {
                "aarch64", "arm64" -> listOf("arm64", "aarch64")
                "amd64", "x64", "x86_64" -> listOf("x86_64")
                else -> emptyList()
            }
            else -> emptyList()
        }

    private fun copyLocalRuntimeResources(platformDir: String, targetDir: File) {
        val runtimeRoots = listOf(
            File("composeApp/build/native/$platformDir-runtime"),
            File("build/native/$platformDir-runtime"),
        )
        val runtimeDirs = runtimeRoots.flatMap { root ->
            nativeArchitectureDirectoryNames(platformDir).map(root::resolve)
        } + runtimeRoots
        runtimeDirs.firstOrNull(File::isDirectory)
            ?.listFiles { file -> file.isFile }
            ?.forEach { runtimeFile ->
                val target = targetDir.resolve(runtimeFile.name)
                if (runtimeFile.absolutePath != target.absolutePath) {
                    runCatching { runtimeFile.copyTo(target, overwrite = true) }
                }
            }
    }

    private fun nativeDirectoryName(platform: DesktopHostOs): String =
        when (platform) {
            DesktopHostOs.MACOS -> "macos"
            DesktopHostOs.WINDOWS -> "windows"
            DesktopHostOs.LINUX -> "linux"
            DesktopHostOs.UNKNOWN -> "unknown"
        }

    private fun nativeLibraryName(platform: DesktopHostOs): String =
        when (platform) {
            DesktopHostOs.MACOS -> "libplayer_bridge.dylib"
            DesktopHostOs.WINDOWS -> "player_bridge.dll"
            DesktopHostOs.LINUX -> "libplayer_bridge.so"
            DesktopHostOs.UNKNOWN -> "player_bridge"
        }

    private fun exportControlsPageAssets(): ControlsPageAssets {
        val files = linkedMapOf(
            "controls.html" to readResourceBytes("/player-ui/controls.html"),
            "controls.css" to readTextResource("/player-ui/controls.css")
                .replace("/* __NUVIO_PLAYER_FONT_FACES__ */", nativePlayerFontFaces())
                .toByteArray(Charsets.UTF_8),
            "controls-codeinexo.css" to readResourceBytes("/player-ui/controls-codeinexo.css"),
            "controls.js" to readResourceBytes("/player-ui/controls.js"),
            "party.css" to readResourceBytes("/player-ui/party.css"),
            "party.js" to readResourceBytes("/player-ui/party.js"),
            "loading-indicator.js" to readResourceBytes("/player-ui/loading-indicator.js"),
            "fonts/jetbrains_sans_regular.ttf" to readResourceBytes(
                "/composeResources/nuvio.composeapp.generated.resources/font/jetbrains_sans_regular.ttf",
            ),
            "fonts/jetbrains_sans_semibold.ttf" to readResourceBytes(
                "/composeResources/nuvio.composeapp.generated.resources/font/jetbrains_sans_semibold.ttf",
            ),
            "fonts/jetbrains_sans_bold.ttf" to readResourceBytes(
                "/composeResources/nuvio.composeapp.generated.resources/font/jetbrains_sans_bold.ttf",
            ),
        )
        val rootPath = DesktopCache.installVersionedFiles("player-ui", files)
        DesktopCache.pruneOtherVersionsInBackground(rootPath)
        val root = rootPath.toFile()
        return ControlsPageAssets(
            url = root.resolve("controls.html").toURI().toASCIIString(),
        )
    }

    private fun nativePlayerFontFaces(): String =
        """
            @font-face {
              font-family: "Nuvio JetBrains Sans";
              src: url("fonts/jetbrains_sans_regular.ttf") format("truetype");
              font-weight: 400;
              font-style: normal;
              font-display: block;
            }
            @font-face {
              font-family: "Nuvio JetBrains Sans";
              src: url("fonts/jetbrains_sans_semibold.ttf") format("truetype");
              font-weight: 600;
              font-style: normal;
              font-display: block;
            }
            @font-face {
              font-family: "Nuvio JetBrains Sans";
              src: url("fonts/jetbrains_sans_bold.ttf") format("truetype");
              font-weight: 700 900;
              font-style: normal;
              font-display: block;
            }
        """.trimIndent()

    private fun readTextResource(resource: String): String =
        readResourceBytes(resource).toString(Charsets.UTF_8)

    private fun readResourceBytes(resource: String): ByteArray =
        resourceBytesOrNull(resource) ?: error("Missing native player resource: $resource")

    private fun resourceBytesOrNull(resource: String): ByteArray? =
        NativePlayerBridge::class.java.getResourceAsStream(resource)?.use { it.readBytes() }

    private data class ControlsPageAssets(
        val url: String,
    )
}

private const val SubtitleCacheMaxAgeMs = 14L * 24 * 60 * 60 * 1000
private const val SubtitleCacheMaxBytes = 100L * 1024 * 1024
private const val ShaderCacheMaxAgeMs = 60L * 24 * 60 * 60 * 1000
private const val ShaderCacheMaxBytes = 50L * 1024 * 1024

internal fun preloadNativePlayerBridgeAsync() {
    if (DesktopHostOs.current == DesktopHostOs.MACOS ||
        DesktopHostOs.current == DesktopHostOs.WINDOWS ||
        DesktopHostOs.current == DesktopHostOs.LINUX
    ) {
        runCatching {
            NativePlayerBridge.preloadAsync()
        }
    }
}
