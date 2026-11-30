@file:JvmName("TrailerPlaybackPreference")

package com.nuvio.app.features.trailer

import com.nuvio.app.isDesktop
import kotlin.jvm.JvmName

expect object TrailerPlaybackResolver {
    suspend fun resolveFromYouTubeUrl(youtubeUrl: String): TrailerPlaybackSource?

    /** One URL with video and audio together, for playing a YouTube video as a stream. */
    suspend fun resolveSingleUrlFromYouTubeUrl(youtubeUrl: String): String?
}

/**
 * Desktop prefers the HLS master: it lists every quality, while the separate-stream path can only offer what one
 * client returns and falls back to the 360p progressive stream. Separate video and audio are the fallback.
 */
suspend fun resolvePreferredTrailerPlaybackSource(youtubeUrl: String): TrailerPlaybackSource? {
    val hlsMaster = if (isDesktop) {
        runCatching { TrailerPlaybackResolver.resolveSingleUrlFromYouTubeUrl(youtubeUrl) }
            .getOrNull()
            ?.takeIf { it.contains("m3u8", ignoreCase = true) || it.contains("/manifest/hls", ignoreCase = true) }
    } else {
        null
    }
    return hlsMaster?.let { TrailerPlaybackSource(videoUrl = it) }
        ?: TrailerPlaybackResolver.resolveFromYouTubeUrl(youtubeUrl)
}
