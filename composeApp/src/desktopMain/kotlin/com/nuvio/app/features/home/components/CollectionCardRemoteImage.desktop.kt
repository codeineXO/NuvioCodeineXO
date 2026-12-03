package com.nuvio.app.features.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.nuvio.app.core.storage.DesktopStorage
import com.nuvio.app.core.ui.NuvioAsyncImage as AsyncImage
import com.nuvio.app.core.ui.LocalPosterGlowImageState
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.http.isSuccess
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import org.jetbrains.skia.Bitmap
import org.jetbrains.skia.Codec
import org.jetbrains.skia.Data
import org.jetbrains.skia.ImageInfo

// How many decoded gif bytes we're willing to keep on disk between app runs.
private const val MAX_DISK_CACHE_FILES = 200

private val desktopGifHttpClient by lazy {
    HttpClient(CIO) {
        followRedirects = true
        engine {
            requestTimeout = 15_000
        }
    }
}

private val downloadSemaphore = Semaphore(4)

// Disk-persisted cache of raw gif bytes, so a gif that was ever shown doesn't need to hit
// the network again on the next app launch - only the very first display ever pays network cost.
private val gifDiskCacheDir: Path by lazy {
    DesktopStorage.cacheDir.resolve("gif-cache").also {
        runCatching { Files.createDirectories(it) }
    }
}

private fun gifDiskCacheFile(url: String): Path {
    val hash = MessageDigest.getInstance("SHA-256")
        .digest(url.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
    return gifDiskCacheDir.resolve("$hash.gif")
}

private fun readGifDiskCache(url: String): ByteArray? = runCatching {
    val file = gifDiskCacheFile(url)
    if (Files.exists(file)) Files.readAllBytes(file) else null
}.getOrNull()

private fun writeGifDiskCache(url: String, bytes: ByteArray) {
    runCatching {
        val target = gifDiskCacheFile(url)
        Files.createDirectories(target.parent)
        val pending = Files.createTempFile(target.parent, target.fileName.toString(), ".part")
        try {
            Files.write(pending, bytes)
            runCatching {
                Files.move(pending, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            }.getOrElse {
                Files.move(pending, target, StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            Files.deleteIfExists(pending)
        }
        trimGifDiskCache()
    }
}

// Best-effort LRU trim so the cache folder doesn't grow unbounded over many app sessions.
private fun trimGifDiskCache() {
    runCatching {
        val files = Files.list(gifDiskCacheDir).use { it.toList() }
        if (files.size <= MAX_DISK_CACHE_FILES) return
        files
            .sortedBy { runCatching { Files.getLastModifiedTime(it) }.getOrNull() }
            .take(files.size - MAX_DISK_CACHE_FILES)
            .forEach { runCatching { Files.deleteIfExists(it) } }
    }
}

internal class GifCodecHolder(
    val codec: Codec,
    val frameDelaysMs: List<Long>,
    val width: Int,
    val height: Int,
)

// LRU Cache holding raw GIF Codecs (max 15 items in memory, tiny compressed bytes ~10-20MB total)
private val gifCodecCache = object : LinkedHashMap<String, GifCodecHolder?>(16, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, GifCodecHolder?>?): Boolean {
        // A visible/hovered card can retain this holder after cache eviction.
        // Codec is a Skia Managed object: let its cleaner release native memory
        // after the last user drops it. Explicit close here invalidates a live
        // card's codec and makes its next readPixels call crash in native code.
        return size > 15
    }
}

// Long-lived scope for background prefetch/decode work that should survive a single card's
// composition (e.g. the card scrolls off-screen right after a prefetch was kicked off).
private val gifLoaderScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

// Tracks in-flight loads so two composables hovering/prefetching the same url concurrently
// share one download+decode instead of racing two network requests.
private val inFlightGifLoads = mutableMapOf<String, Deferred<GifCodecHolder?>>()

// A decoded still image can be remembered without an animation. A failed load is retryable.
private class DecodedGif(val holder: GifCodecHolder?)

internal suspend fun loadDesktopGifCodec(url: String): GifCodecHolder? {
    val deferred = synchronized(gifCodecCache) {
        if (gifCodecCache.containsKey(url)) return gifCodecCache[url]

        inFlightGifLoads[url] ?: gifLoaderScope.async(start = CoroutineStart.LAZY) {
            val decoded = downloadSemaphore.withPermit { loadGifContent(url) }
            if (decoded != null) {
                synchronized(gifCodecCache) { gifCodecCache[url] = decoded.holder }
            }
            decoded?.holder
        }.also { load ->
            inFlightGifLoads[url] = load
            load.invokeOnCompletion {
                synchronized(gifCodecCache) {
                    if (inFlightGifLoads[url] === load) inFlightGifLoads.remove(url)
                }
            }
        }
    }
    return deferred.await()
}

private suspend fun loadGifContent(url: String): DecodedGif? {
    val cachedBytes = readGifDiskCache(url)
    if (cachedBytes != null) {
        decodeGifBytes(cachedBytes)?.let { return it }
        runCatching { Files.deleteIfExists(gifDiskCacheFile(url)) }
    }

    return try {
        val response = desktopGifHttpClient.get(url) {
            header(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36",
            )
        }
        if (!response.status.isSuccess()) return null

        val bytes = response.body<ByteArray>()
        val decoded = decodeGifBytes(bytes) ?: return null
        writeGifDiskCache(url, bytes)
        decoded
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        null
    }
}

private fun decodeGifBytes(bytes: ByteArray): DecodedGif? {
    val codec = try {
        Codec.makeFromData(Data.makeFromBytes(bytes))
    } catch (_: Exception) {
        return null
    }

    var retained = false
    try {
        val count = codec.frameCount
        val w = codec.width
        val h = codec.height
        if (count < 1 || w <= 0 || h <= 0) return null
        if (count == 1) return DecodedGif(null)

        val delays = List(count) { i ->
            val duration = codec.getFrameInfo(i).duration
            if (duration > 0) duration.toLong() else 100L
        }
        val decoded = DecodedGif(GifCodecHolder(codec, delays, w, h))
        retained = true
        return decoded
    } catch (_: Exception) {
        return null
    } finally {
        if (!retained) codec.close()
    }
}

@Composable
internal actual fun CollectionCardRemoteImage(
    imageUrl: String,
    staticImageUrl: String?,
    contentDescription: String,
    modifier: Modifier,
    contentScale: ContentScale,
    animateIfPossible: Boolean,
) {
    val glow = LocalPosterGlowImageState.current
    val shouldAnimate = animateIfPossible
    var composeBitmap by remember(imageUrl) { mutableStateOf<ImageBitmap?>(null) }
    var frameIndex by remember(imageUrl) { mutableStateOf(0) }

    if (shouldAnimate) {
        var codecHolder by remember(imageUrl) {
            mutableStateOf(synchronized(gifCodecCache) { gifCodecCache[imageUrl] })
        }
        LaunchedEffect(imageUrl) {
            if (codecHolder == null) codecHolder = loadDesktopGifCodec(imageUrl)
        }

        val currentHolder = codecHolder
        if (currentHolder != null && currentHolder.frameDelaysMs.isNotEmpty()) {

            // Allocate ONLY ONE single reusable Skia Bitmap for this card while animating
            val singleBitmap = remember(imageUrl, currentHolder) {
                try {
                    Bitmap().apply {
                        allocPixels(ImageInfo.makeN32Premul(currentHolder.width, currentHolder.height))
                    }
                } catch (_: Exception) {
                    null
                }
            }

            DisposableEffect(singleBitmap) {
                onDispose {
                    composeBitmap = null
                    try {
                        singleBitmap?.close()
                    } catch (_: Exception) {}
                }
            }

            if (singleBitmap != null) {
                LaunchedEffect(imageUrl, currentHolder, singleBitmap) {
                    while (true) {
                        try {
                            currentHolder.codec.readPixels(singleBitmap, frameIndex)
                            composeBitmap = singleBitmap.asComposeImageBitmap()
                        } catch (_: Exception) {}

                        val delayMs = currentHolder.frameDelaysMs.getOrElse(frameIndex) { 100L }
                        delay(delayMs)
                        frameIndex = (frameIndex + 1) % currentHolder.frameDelaysMs.size
                    }
                }
            }
        }
    }

    val context = LocalPlatformContext.current
    val displayImageUrl = staticImageUrl?.takeIf { it.isNotBlank() } ?: imageUrl
    val request = remember(context, displayImageUrl) {
        ImageRequest.Builder(context)
            .data(displayImageUrl)
            .memoryCacheKey("home-collection:$displayImageUrl")
            .diskCacheKey(displayImageUrl)
            .build()
    }

    Box(modifier = modifier) {
        // Stacked Base Layer: uses NuvioAsyncImage with desktop high-quality anti-aliased scaling
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            modifier = Modifier.matchParentSize(),
            contentScale = contentScale,
            filterQuality = FilterQuality.High,
            onSuccess = { result -> glow?.painter = result.painter },
        )

        val animatedFrame = composeBitmap.takeIf { shouldAnimate }
        if (animatedFrame != null) {
            Image(
                bitmap = animatedFrame,
                contentDescription = contentDescription,
                modifier = Modifier.matchParentSize(),
                contentScale = contentScale,
                filterQuality = FilterQuality.High,
            )
        }
    }
}
