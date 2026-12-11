package com.nuvio.app.features.trailer.desktop

import androidx.compose.runtime.IntState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import com.nuvio.app.features.player.desktop.HlsStartupTrim
import com.nuvio.app.features.trailer.TrailerExtractionPlatform
import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.Pointer
import com.sun.jna.ptr.PointerByReference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.ColorAlphaType
import org.jetbrains.skia.ColorInfo
import org.jetbrains.skia.ColorSpace
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.ImageInfo
import java.nio.ByteOrder
import javax.swing.SwingUtilities
import kotlin.concurrent.thread
import kotlin.math.roundToInt

/** Sources never exceed 1440p, so rendering larger frames only adds CPU scaling and memory. */
private const val MaxFrameWidth = 2560
private const val MaxFrameHeight = 1440
private const val MinFrameSide = 16
/**
 * Autoplay trailers never go to 4K. Large surfaces (heroes) get up to 1440p: fill mode crops baked-in letterbox
 * bars and the sides, so a 1080p source ends up stretched ~1.35x on a 1080p screen. Small ones (hover cards) stop
 * at 1080p.
 */
private const val SmallSurfaceMaxHeight = 1080
private const val LargeSurfaceMaxHeight = 1440
/** Surfaces at least this tall (px) count as large. */
private const val LargeSurfaceMinHeight = 720
/** Fallbacks when the HLS master can't be trimmed: roughly the top of YouTube's variants at each cap. */
private const val SmallSurfaceFallbackBitrate = 6_000_000
private const val LargeSurfaceFallbackBitrate = 12_000_000
private const val SizeWaitNanos = 500_000_000L
private const val FirstFrameTimeoutNanos = 15_000_000_000L
private const val EventWaitSeconds = 0.008
private const val EndOfFilePollIntervalNanos = 250_000_000L
private const val OpaqueAlphaMask = 0xFF000000.toInt()
private const val AspectPollIntervalNanos = 100_000_000L
private const val BarScanIntervalNanos = 400_000_000L
private const val BarScanSamples = 48
/** How long fill mode holds back the first frame waiting for a non-black frame to measure bars on. */
private const val BarWaitNanos = 1_500_000_000L
private const val BarLumaThreshold = 32
/** Bars larger than this fraction per side are a dark scene or a logo card, not letterboxing. */
private const val MaxBarFraction = 0.2f
private val FullFrame = Rect(0f, 0f, 1f, 1f)

/**
 * Plays one trailer with libmpv's software render API and exposes the frames as Compose images.
 *
 * Every libmpv call happens on the player's own thread, so creating and tearing down a player never
 * blocks the UI thread and a late render can never touch a destroyed handle.
 */
internal class NativeMpvSurfacePlayer(
    private val videoUrl: String,
    private val audioUrl: String?,
    private val startPositionMillis: Long,
    playWhenReady: Boolean,
    initialMuted: Boolean,
    initialVolume: Float,
    private val fillFrame: Boolean,
    private val scope: CoroutineScope,
    private val onReady: () -> Unit,
    private val onEnded: () -> Unit,
    private val onError: () -> Unit,
) {
    private class FrameBuffer(val bitmap: Bitmap, val pixels: Pointer, val width: Int, val height: Int) {
        val image: ImageBitmap = bitmap.asComposeImageBitmap()
    }

    @Volatile private var disposed = false
    @Volatile private var paused = !playWhenReady
    @Volatile private var muted = initialMuted
    @Volatile private var volume = mpvVolume(initialVolume)
    @Volatile private var requestedSize = 0L
    @Volatile private var frontBuffer: FrameBuffer? = null

    private val frameCounter = mutableIntStateOf(0)
    private val contentBoundsState = mutableStateOf(FullFrame)
    @Volatile private var boundsAtReveal = FullFrame

    /** Changes whenever [currentFrame] holds new pixels; read it while drawing to redraw on each frame. */
    val frameTick: IntState get() = frameCounter

    val currentFrame: ImageBitmap? get() = frontBuffer?.image

    /**
     * Fraction of [currentFrame] that holds picture, with black bars baked into the video cropped away.
     * Only narrows below the full frame when the player was created with fillFrame.
     */
    val contentBounds: State<Rect> get() = contentBoundsState

    /** The [contentBounds] in place when the first frame was shown; apply it without animating. */
    val initialContentBounds: Rect get() = boundsAtReveal

    init {
        thread(name = "nuvio-trailer-mpv", isDaemon = true) { run() }
    }

    fun setSize(width: Int, height: Int) {
        if (width < MinFrameSide || height < MinFrameSide) return
        requestedSize = (width.toLong() shl 32) or height.toLong()
    }

    fun setPaused(paused: Boolean) {
        this.paused = paused
    }

    fun setMuted(muted: Boolean) {
        this.muted = muted
    }

    fun setVolume(volume: Float) {
        this.volume = mpvVolume(volume)
    }

    fun dispose() {
        disposed = true
    }

    private fun run() {
        val api = LibMpv.instance
        if (api == null) {
            report("libmpv unavailable", onError)
            return
        }
        var mpv: Pointer? = null
        var renderContext: Pointer? = null
        try {
            mpv = api.mpv_create() ?: error("mpv_create failed")
            configure(api, mpv)
            check(api.mpv_initialize(mpv), api, "mpv_initialize")
            renderContext = createRenderContext(api, mpv)
            check(api.mpv_command(mpv, loadCommand(cappedVideoUrl(api, mpv))), api, "loadfile")
            TrailerExtractionPlatform.diagnostic(
                "mpv surface open ${TrailerExtractionPlatform.describeUrl(videoUrl)} " +
                    "separateAudio=${!audioUrl.isNullOrBlank()} startMs=$startPositionMillis",
            )
            playbackLoop(api, mpv, renderContext)
        } catch (error: Throwable) {
            if (!disposed) {
                report("mpv surface failed detail=${error.message}", onError)
            }
        } finally {
            frontBuffer = null
            renderContext?.let { runCatching { api.mpv_render_context_free(it) } }
            mpv?.let { runCatching { api.mpv_terminate_destroy(it) } }
        }
    }

    private fun configure(api: LibMpv, mpv: Pointer) {
        fun option(name: String, value: String) = api.mpv_set_option_string(mpv, name, value)
        option("vo", "libmpv")
        option("hwdec", "auto-copy")
        option("ytdl", "no")
        option("osc", "no")
        option("input-default-bindings", "no")
        option("input-vo-keyboard", "no")
        option("sid", "no")
        option("audio-display", "no")
        option("keep-open", "yes")
        option("loop-file", "no")
        option("volume", volume.toString())
        option("mute", if (muted) "yes" else "no")
        option("pause", if (paused) "yes" else "no")
        option("cache", "yes")
        option("demuxer-max-bytes", "64MiB")
        option("demuxer-readahead-secs", "2")
        TrailerExtractionPlatform.defaultHeaders["user-agent"]?.let { option("user-agent", it) }
        if (startPositionMillis > 0L) {
            option("start", "%d.%03d".format(startPositionMillis / 1_000L, startPositionMillis % 1_000L))
        }
    }

    /**
     * For an HLS master, a local copy trimmed to the best variant up to the surface's cap, like the main player's
     * max-resolution setting. Separate video/audio sources are already capped at 1080p by the extractor.
     */
    private fun cappedVideoUrl(api: LibMpv, mpv: Pointer): String {
        if (!audioUrl.isNullOrBlank()) return videoUrl
        val isHls = videoUrl.contains("m3u8", ignoreCase = true) || videoUrl.contains("/manifest/hls", ignoreCase = true)
        if (!isHls) return videoUrl
        val large = awaitSurfaceHeight() >= LargeSurfaceMinHeight
        val maxHeight = if (large) LargeSurfaceMaxHeight else SmallSurfaceMaxHeight
        HlsStartupTrim.prepare(videoUrl, emptyList(), knownHls = true, maxHeight = maxHeight)?.let {
            TrailerExtractionPlatform.diagnostic(
                "mpv surface hls cap=$maxHeight variant=${it.variants.getOrNull(it.selectedIndex)}",
            )
            return it.localUrl
        }
        val fallback = if (large) LargeSurfaceFallbackBitrate else SmallSurfaceFallbackBitrate
        api.mpv_set_property_string(mpv, "hls-bitrate", fallback.toString())
        return videoUrl
    }

    /** The surface height in px, waiting briefly for the first layout; 0 when it never arrives. */
    private fun awaitSurfaceHeight(): Int {
        val waitUntil = System.nanoTime() + SizeWaitNanos
        while (requestedSize == 0L && !disposed && System.nanoTime() < waitUntil) {
            Thread.sleep(10L)
        }
        return requestedSize.toInt()
    }

    private fun loadCommand(videoUrl: String): Array<String> {
        if (audioUrl.isNullOrBlank()) return arrayOf("loadfile", videoUrl)
        // %<byte length>% quoting passes the URL verbatim, so its commas and semicolons are never split.
        val audioLength = audioUrl.toByteArray(Charsets.UTF_8).size
        return arrayOf("loadfile", videoUrl, "replace", "-1", "audio-files-append=%$audioLength%$audioUrl")
    }

    private fun createRenderContext(api: LibMpv, mpv: Pointer): Pointer {
        val apiType = nativeString("sw")
        val params = Memory(RenderParamSize * 2L)
        params.clear()
        params.setInt(0L, LibMpv.RENDER_PARAM_API_TYPE)
        params.setPointer(8L, apiType)
        val result = PointerByReference()
        check(api.mpv_render_context_create(result, mpv, params), api, "mpv_render_context_create")
        return result.value ?: error("mpv_render_context_create returned no context")
    }

    private fun playbackLoop(api: LibMpv, mpv: Pointer, renderContext: Pointer) {
        val renderer = SoftwareRenderer(api, renderContext)
        var buffers: Array<FrameBuffer>? = null
        // Buffers replaced by a resize; one may still be on screen until a frame from the new pair is shown.
        val replacedBuffers = ArrayList<FrameBuffer>()
        try {
            playbackLoopBody(api, mpv, renderContext, renderer, replacedBuffers) { buffers = it }
        } finally {
            // Frame pixels are native memory: without this every trailer's frames waited for a GC to be freed.
            frontBuffer = null
            buffers?.let { replacedBuffers += it }
            releaseOnUiThread(replacedBuffers)
        }
    }

    private fun playbackLoopBody(
        api: LibMpv,
        mpv: Pointer,
        renderContext: Pointer,
        renderer: SoftwareRenderer,
        replacedBuffers: MutableList<FrameBuffer>,
        onBuffers: (Array<FrameBuffer>) -> Unit,
    ) {
        var buffers: Array<FrameBuffer>? = null
        var backIndex = 0
        var appliedPaused = paused
        var appliedMuted = muted
        var appliedVolume = volume
        var ready = false
        var ended = false
        val startedAt = System.nanoTime()
        var lastEndCheckAt = startedAt
        // In fill mode frames render at the video's own aspect so the crop happens in Compose, not as mpv letterboxing.
        var videoAspect = 0.0
        var lastAspectPollAt = 0L
        var lastBarScanAt = 0L
        var bars: Rect? = null
        var firstFrameAt = 0L

        while (!disposed) {
            val event = api.mpv_wait_event(mpv, EventWaitSeconds)
            when (event?.getInt(0L) ?: LibMpv.EVENT_NONE) {
                LibMpv.EVENT_SHUTDOWN -> return
                LibMpv.EVENT_END_FILE -> {
                    val data = event?.getPointer(16L)
                    if (data != null && data.getInt(0L) == LibMpv.END_FILE_REASON_ERROR) {
                        error("playback error ${api.mpv_error_string(data.getInt(4L))}")
                    }
                }
            }
            if (disposed) return

            if (paused != appliedPaused) {
                appliedPaused = paused
                api.mpv_set_property_string(mpv, "pause", if (appliedPaused) "yes" else "no")
            }
            if (muted != appliedMuted) {
                appliedMuted = muted
                api.mpv_set_property_string(mpv, "mute", if (appliedMuted) "yes" else "no")
            }
            if (volume != appliedVolume) {
                appliedVolume = volume
                api.mpv_set_property_string(mpv, "volume", appliedVolume.toString())
            }

            val loopNow = System.nanoTime()
            if (fillFrame && videoAspect <= 0.0 && loopNow - lastAspectPollAt > AspectPollIntervalNanos) {
                lastAspectPollAt = loopNow
                videoAspect = readDouble(api, mpv, "video-params/aspect") ?: 0.0
            }
            val size = requestedSize
            val (width, height) = when {
                !fillFrame -> frameSize((size ushr 32).toInt(), size.toInt(), 0.0)
                videoAspect > 0.0 -> frameSize((size ushr 32).toInt(), size.toInt(), videoAspect)
                else -> 0 to 0
            }
            var forceRender = false
            if (width > 0 && height > 0 && (buffers == null || buffers[0].width != width || buffers[0].height != height)) {
                buffers?.let { replacedBuffers += it }
                buffers = arrayOf(allocateBuffer(width, height), allocateBuffer(width, height))
                onBuffers(buffers)
                backIndex = 0
                forceRender = ready
            }

            val frameAvailable = (api.mpv_render_context_update(renderContext) and LibMpv.RENDER_UPDATE_FRAME) != 0L
            if (buffers != null && (frameAvailable || forceRender)) {
                val target = buffers[backIndex]
                if (renderer.render(target)) {
                    // Scan every frame until the bars are known so the first visible frame is already cropped.
                    if (fillFrame && (!ready || loopNow - lastBarScanAt > BarScanIntervalNanos)) {
                        lastBarScanAt = loopNow
                        scanBars(target)?.let { found ->
                            val merged = bars?.let { current ->
                                Rect(
                                    minOf(current.left, found.left),
                                    minOf(current.top, found.top),
                                    minOf(current.right, found.right),
                                    minOf(current.bottom, found.bottom),
                                )
                            } ?: found
                            if (merged != bars) {
                                bars = merged
                                contentBoundsState.value = Rect(merged.left, merged.top, 1f - merged.right, 1f - merged.bottom)
                            }
                        }
                    }
                    if (firstFrameAt == 0L) firstFrameAt = loopNow
                    val reveal = ready || !fillFrame || bars != null || loopNow - firstFrameAt > BarWaitNanos
                    if (reveal) {
                        backIndex = 1 - backIndex
                        if (!ready) boundsAtReveal = contentBoundsState.value
                        frontBuffer = target
                        frameCounter.intValue++
                        // A frame from the current pair is up: nothing reads the replaced buffers any more.
                        if (replacedBuffers.isNotEmpty()) {
                            releaseOnUiThread(replacedBuffers.toList())
                            replacedBuffers.clear()
                        }
                    }
                    if (!ready && reveal) {
                        ready = true
                        report("mpv surface ready with first frame ${target.width}x${target.height}", onReady)
                    }
                }
            }

            val now = System.nanoTime()
            if (!ready && now - startedAt > FirstFrameTimeoutNanos) {
                error("no frame within ${FirstFrameTimeoutNanos / 1_000_000_000L}s")
            }
            if (ready && !ended && now - lastEndCheckAt > EndOfFilePollIntervalNanos) {
                lastEndCheckAt = now
                if (readFlag(api, mpv, "eof-reached")) {
                    ended = true
                    report("mpv surface ended", onEnded)
                }
            }
        }
    }

    /**
     * Closes [buffers] on the UI thread, which is where Compose draws them: a draw in progress finishes first, and
     * later draws no longer see them because [frontBuffer] has already moved on.
     */
    private fun releaseOnUiThread(buffers: List<FrameBuffer>) {
        if (buffers.isEmpty()) return
        val released = buffers.toList()
        SwingUtilities.invokeLater {
            released.forEach { runCatching { it.bitmap.close() } }
        }
    }

    private fun allocateBuffer(width: Int, height: Int): FrameBuffer {
        val bitmap = Bitmap()
        val info = ImageInfo(ColorInfo(ColorType.BGRA_8888, ColorAlphaType.OPAQUE, ColorSpace.sRGB), width, height)
        check(bitmap.allocPixels(info)) { "unable to allocate ${width}x$height trailer frame" }
        bitmap.erase(0xFF000000.toInt())
        val address = bitmap.peekPixels()?.addr ?: 0L
        check(address != 0L) { "trailer frame has no pixel storage" }
        return FrameBuffer(bitmap, Pointer(address), width, height)
    }

    /** Frame size for a [boxWidth]x[boxHeight] surface; with an [aspect] it covers the box at that aspect. */
    private fun frameSize(boxWidth: Int, boxHeight: Int, aspect: Double): Pair<Int, Int> {
        if (boxWidth < MinFrameSide || boxHeight < MinFrameSide) return 0 to 0
        var width = boxWidth.toDouble()
        var height = boxHeight.toDouble()
        if (aspect > 0.0) {
            height = width / aspect
            if (height < boxHeight) {
                height = boxHeight.toDouble()
                width = height * aspect
            }
        }
        val scale = minOf(1.0, MaxFrameWidth / width, MaxFrameHeight / height)
        return (width * scale).roundToInt().coerceAtLeast(MinFrameSide) to
            (height * scale).roundToInt().coerceAtLeast(MinFrameSide)
    }

    /**
     * Measures black bars on each side of [frame] as fractions of its size, or null when a side is darker
     * than [MaxBarFraction] allows (a dark scene or logo card, which says nothing about the bars).
     */
    private fun scanBars(frame: FrameBuffer): Rect? {
        val width = frame.width
        val height = frame.height
        val pixels = frame.pixels
        fun dark(x: Int, y: Int): Boolean {
            val pixel = pixels.getInt((y.toLong() * width + x) * 4L)
            return (pixel shr 16 and 0xFF) < BarLumaThreshold &&
                (pixel shr 8 and 0xFF) < BarLumaThreshold &&
                (pixel and 0xFF) < BarLumaThreshold
        }
        fun rowDark(y: Int) = (0 until BarScanSamples).all { dark(((it + 0.5f) * width / BarScanSamples).toInt(), y) }
        fun columnDark(x: Int) = (0 until BarScanSamples).all { dark(x, ((it + 0.5f) * height / BarScanSamples).toInt()) }
        fun measure(limit: Int, isDark: (Int) -> Boolean): Int? {
            var count = 0
            while (count <= limit && isDark(count)) count++
            return if (count > limit) null else count
        }
        val rowLimit = (height * MaxBarFraction).toInt()
        val columnLimit = (width * MaxBarFraction).toInt()
        val top = measure(rowLimit) { rowDark(it) } ?: return null
        val bottom = measure(rowLimit) { rowDark(height - 1 - it) } ?: return null
        val left = measure(columnLimit) { columnDark(it) } ?: return null
        val right = measure(columnLimit) { columnDark(width - 1 - it) } ?: return null
        return Rect(
            left.toFloat() / width,
            top.toFloat() / height,
            right.toFloat() / width,
            bottom.toFloat() / height,
        )
    }

    private fun readDouble(api: LibMpv, mpv: Pointer, name: String): Double? {
        val value = api.mpv_get_property_string(mpv, name) ?: return null
        return try {
            value.getString(0L).toDoubleOrNull()
        } finally {
            api.mpv_free(value)
        }
    }

    private fun readFlag(api: LibMpv, mpv: Pointer, name: String): Boolean {
        val value = api.mpv_get_property_string(mpv, name) ?: return false
        return try {
            value.getString(0L) == "yes"
        } finally {
            api.mpv_free(value)
        }
    }

    private fun check(result: Int, api: LibMpv, stage: String) {
        if (result < 0) error("$stage failed: ${api.mpv_error_string(result)}")
    }

    private fun report(message: String, callback: () -> Unit) {
        TrailerExtractionPlatform.diagnostic(message)
        if (disposed) return
        // The scope belongs to the composition: callbacks run on the UI thread and are dropped once it leaves.
        scope.launch {
            if (!disposed) callback()
        }
    }

    private class SoftwareRenderer(private val api: LibMpv, private val renderContext: Pointer) {
        private val size = Memory(8L)
        private val stride = Memory(Native.SIZE_T_SIZE.toLong())
        private val format = nativeString("bgr0")
        private val params = Memory(RenderParamSize * 5L).apply {
            clear()
            setInt(0L, LibMpv.RENDER_PARAM_SW_SIZE)
            setPointer(8L, size)
            setInt(RenderParamSize, LibMpv.RENDER_PARAM_SW_FORMAT)
            setPointer(RenderParamSize + 8L, format)
            setInt(RenderParamSize * 2L, LibMpv.RENDER_PARAM_SW_STRIDE)
            setPointer(RenderParamSize * 2L + 8L, stride)
            setInt(RenderParamSize * 3L, LibMpv.RENDER_PARAM_SW_POINTER)
        }

        fun render(target: FrameBuffer): Boolean {
            size.setInt(0L, target.width)
            size.setInt(4L, target.height)
            val rowBytes = target.width.toLong() * 4L
            if (Native.SIZE_T_SIZE == 8) stride.setLong(0L, rowBytes) else stride.setInt(0L, rowBytes.toInt())
            params.setPointer(RenderParamSize * 3L + 8L, target.pixels)
            if (api.mpv_render_context_render(renderContext, params) < 0) return false
            forceOpaque(target)
            target.bitmap.notifyPixelsChanged()
            return true
        }

        // "bgr0" leaves the fourth byte undefined; only rewrite the frame when it is not already opaque.
        private fun forceOpaque(target: FrameBuffer) {
            val pixelCount = target.width * target.height
            val pixels = target.pixels
            val alreadyOpaque = intArrayOf(0, pixelCount / 2, pixelCount - 1).all { index ->
                pixels.getInt(index * 4L) and OpaqueAlphaMask == OpaqueAlphaMask
            }
            if (alreadyOpaque) return
            val buffer = pixels.getByteBuffer(0L, pixelCount * 4L).order(ByteOrder.nativeOrder()).asIntBuffer()
            for (index in 0 until pixelCount) {
                buffer.put(index, buffer.get(index) or OpaqueAlphaMask)
            }
        }
    }

    private companion object {
        /** sizeof(mpv_render_param) on 64-bit Windows: a 4-byte type, padding, then an 8-byte pointer. */
        const val RenderParamSize = 16L

        fun mpvVolume(volume: Float): Int = (volume.coerceIn(0f, 1f) * 100f).roundToInt()

        fun nativeString(value: String): Memory {
            val bytes = value.toByteArray(Charsets.US_ASCII)
            return Memory(bytes.size + 1L).apply {
                write(0L, bytes, 0, bytes.size)
                setByte(bytes.size.toLong(), 0)
            }
        }
    }
}
