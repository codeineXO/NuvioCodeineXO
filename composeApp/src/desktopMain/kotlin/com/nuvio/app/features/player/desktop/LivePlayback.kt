package com.nuvio.app.features.player.desktop

import co.touchlab.kermit.Logger
import java.io.ByteArrayInputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.Locale
import java.util.zip.GZIPInputStream

/**
 * mpv cache for a live stream. Forward, the cache keeps filling in real time while paused so the
 * "behind live" count stays right; backward, it holds only the rewind window the user picked.
 */
internal data class LiveCacheWindow(
    val readaheadSeconds: Int,
    val maxBytes: Long,
    val maxBackBytes: Long,
) {
    /** mpv `set` commands for an already-open player; property updates reach its running demuxer. */
    fun mpvProperties(): List<Pair<String, String>> = listOf(
        // A live source cannot seek on the network; only the cached window is seekable.
        "force-seekable" to "no",
        "demuxer-seekable-cache" to "yes",
        "cache-secs" to readaheadSeconds.toString(),
        "demuxer-readahead-secs" to readaheadSeconds.toString(),
        "demuxer-max-bytes" to maxBytes.toString(),
        "demuxer-max-back-bytes" to maxBackBytes.toString(),
    )

    companion object {
        private const val MiB = 1024L * 1024L
        private const val READAHEAD_SECONDS = 3_600
        private const val MAX_FORWARD_BYTES = 128L * MiB
        /** About 10 Mbit/s: the back buffer covers the window for all but the heaviest channels. */
        private const val BACK_BYTES_PER_SECOND = MiB + MiB / 4
        private const val MIN_BACK_BYTES = 16L * MiB

        fun forRewindSeconds(seconds: Int): LiveCacheWindow = LiveCacheWindow(
            readaheadSeconds = READAHEAD_SECONDS,
            maxBytes = MAX_FORWARD_BYTES,
            maxBackBytes = if (seconds <= 0) 0L else maxOf(MIN_BACK_BYTES, seconds * BACK_BYTES_PER_SECOND),
        )
    }
}

/**
 * Keeps a live stream going when it drops. Watches 1 s samples; a stream that ended, or made no
 * progress for [stallTimeoutMs] while not paused, is reloaded after the next [backoffMs] delay.
 * After [giveUpAfterMs] of failing it gives up. Not armed until the stream has played once, so a
 * source that never opens still reports its own load error.
 * Thread-safe: mpv reports failed opens on its own thread, apart from the watchdog's samples.
 */
internal class LiveReconnectPolicy(
    private val stallTimeoutMs: Long = 10_000L,
    private val backoffMs: List<Long> = listOf(1_000L, 2_000L, 5_000L, 10_000L),
    private val giveUpAfterMs: Long = 60_000L,
    private val recoveredAfterMs: Long = 3_000L,
) {
    data class Sample(
        val isLoading: Boolean,
        val isPaused: Boolean,
        val isEnded: Boolean,
        val positionMs: Long,
    )

    sealed interface Action {
        data object None : Action
        data class Reconnect(val attempt: Int) : Action
        data object Recovered : Action
        data object GiveUp : Action
    }

    private var armed = false
    private var lastPositionMs = Long.MIN_VALUE
    private var lastProgressAtMs = 0L
    private var failingSinceMs: Long? = null
    private var attempts = 0
    private var nextAttemptAtMs: Long? = null
    private var awaitingLoadUntilMs: Long? = null
    private var progressSinceMs: Long? = null
    private var gaveUp = false

    val isReconnecting: Boolean @Synchronized get() = failingSinceMs != null

    @Synchronized
    fun reset() {
        armed = false
        lastPositionMs = Long.MIN_VALUE
        lastProgressAtMs = 0L
        clearFailure()
        gaveUp = false
    }

    private fun clearFailure() {
        failingSinceMs = null
        attempts = 0
        nextAttemptAtMs = null
        awaitingLoadUntilMs = null
        progressSinceMs = null
    }

    @Synchronized
    fun onSample(sample: Sample, nowMs: Long): Action {
        if (gaveUp) return Action.None
        val progressing = !sample.isLoading && !sample.isPaused && !sample.isEnded &&
            lastPositionMs != Long.MIN_VALUE && sample.positionMs != lastPositionMs
        lastPositionMs = sample.positionMs
        if (progressing) {
            armed = true
            lastProgressAtMs = nowMs
        }
        if (!armed) return Action.None

        val failingSince = failingSinceMs
        if (failingSince == null) {
            // A user pause is not a stall; keep the clock fresh so resuming does not count as one.
            if (sample.isPaused && !sample.isEnded) {
                lastProgressAtMs = nowMs
                return Action.None
            }
            val stalled = sample.isEnded || nowMs - lastProgressAtMs >= stallTimeoutMs
            if (!stalled) return Action.None
            failingSinceMs = nowMs
            nextAttemptAtMs = nowMs + backoffMs.first()
            return Action.None
        }

        if (progressing) {
            val since = progressSinceMs ?: nowMs.also { progressSinceMs = it }
            if (nowMs - since >= recoveredAfterMs) {
                clearFailure()
                return Action.Recovered
            }
            return Action.None
        }
        progressSinceMs = null

        // A reload that neither failed nor started within the stall timeout counts as failed.
        awaitingLoadUntilMs?.let { until ->
            if (nowMs < until) return Action.None
            awaitingLoadUntilMs = null
            nextAttemptAtMs = nowMs + backoffFor(attempts)
        }
        val next = nextAttemptAtMs ?: return Action.None
        if (nowMs < next) return Action.None
        if (nowMs - failingSince >= giveUpAfterMs) {
            gaveUp = true
            clearFailure()
            return Action.GiveUp
        }
        attempts += 1
        nextAttemptAtMs = null
        awaitingLoadUntilMs = nowMs + stallTimeoutMs
        return Action.Reconnect(attempts)
    }

    /** mpv could not open the stream. True when the policy handles it; false leaves it to the error path. */
    @Synchronized
    fun onLoadFailed(nowMs: Long): Boolean {
        if (!armed || gaveUp) return false
        if (failingSinceMs == null) failingSinceMs = nowMs
        awaitingLoadUntilMs = null
        nextAttemptAtMs = nowMs + backoffFor(attempts)
        return true
    }

    private fun backoffFor(attempt: Int): Long = backoffMs[attempt.coerceIn(0, backoffMs.lastIndex)]
}

/**
 * Reads a stream's manifest to tell live from recorded: an HLS media playlist without an end marker,
 * or a DASH manifest of type "dynamic", is live. mpv cannot say: it grows a live stream's duration as
 * it reads ahead, so a live stream looks like a recording with a length.
 */
internal object LiveManifestProbe {
    private val log = Logger.withTag("LiveManifestProbe")
    private const val MAX_MANIFEST_BYTES = 4 shl 20
    private const val PEEK_BYTES = 256

    private val client: HttpClient by lazy {
        HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(4))
            .build()
    }

    /** True for live, false for recorded, null when the source is no HLS or DASH manifest or cannot be read. */
    fun probe(url: String, headerLines: List<String>): Boolean? {
        val lower = url.lowercase(Locale.ROOT)
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return null
        return runCatching {
            val (body, base) = fetch(url, headerLines) ?: return null
            when {
                isHlsPlaylist(body) -> {
                    val variant = firstVariantUri(body)
                    if (variant == null) {
                        classifyHlsMedia(body)
                    } else {
                        val media = fetch(base.resolve(variant).toString(), headerLines)?.first ?: return null
                        classifyHlsMedia(media)
                    }
                }
                isDashManifest(body) -> classifyDash(body)
                else -> null
            }
        }.onFailure { error -> log.w(error) { "live manifest probe failed" } }.getOrNull()
    }

    fun isHlsPlaylist(text: String): Boolean = text.trimStart('\uFEFF', ' ', '\r', '\n', '\t').startsWith("#EXTM3U")

    fun isDashManifest(text: String): Boolean = "<MPD" in text

    private fun looksLikeManifest(head: String): Boolean {
        val start = head.trimStart('﻿', ' ', '\r', '\n', '\t')
        return start.startsWith("#EXTM3U") || start.startsWith("<?xml") || start.startsWith("<MPD")
    }

    /** The first variant of a master playlist, or null for a media playlist. */
    fun firstVariantUri(master: String): String? {
        val lines = master.lines().map { it.trim() }
        val index = lines.indexOfFirst { it.startsWith("#EXT-X-STREAM-INF") }
        if (index < 0) return null
        return lines.drop(index + 1).firstOrNull { it.isNotEmpty() && !it.startsWith("#") }
    }

    fun classifyHlsMedia(media: String): Boolean? {
        if ("#EXTINF" !in media) return null
        if ("#EXT-X-ENDLIST" in media) return false
        if (Regex("""#EXT-X-PLAYLIST-TYPE:\s*VOD""", RegexOption.IGNORE_CASE).containsMatchIn(media)) return false
        return true
    }

    fun classifyDash(mpd: String): Boolean {
        val root = Regex("""<MPD\b[^>]*>""", RegexOption.IGNORE_CASE).find(mpd)?.value ?: return false
        return Regex("""\btype\s*=\s*["']dynamic["']""", RegexOption.IGNORE_CASE).containsMatchIn(root)
    }

    private fun fetch(url: String, headerLines: List<String>): Pair<String, URI>? {
        val request = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(6))
            .GET()
            .withSourceHeaders(headerLines)
            .build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofInputStream())
        response.body().use { stream ->
            if (response.statusCode() !in 200..299) return null
            val gzip = response.headers().firstValue("Content-Encoding").orElse("").equals("gzip", ignoreCase = true)
            // Peek first: a video file is closed after a few bytes instead of being downloaded.
            val head = stream.readNBytes(PEEK_BYTES)
            if (!gzip && !looksLikeManifest(String(head, Charsets.UTF_8))) return null
            var bytes = head + stream.readNBytes(MAX_MANIFEST_BYTES + 1 - head.size)
            if (gzip) {
                bytes = GZIPInputStream(ByteArrayInputStream(bytes)).use { it.readNBytes(MAX_MANIFEST_BYTES + 1) }
            }
            // A media file, not a manifest.
            if (bytes.size > MAX_MANIFEST_BYTES) return null
            return String(bytes, Charsets.UTF_8) to response.uri()
        }
    }
}

/**
 * Decides live or recorded for one player. The manifest's answer wins once known. Without one, a
 * duration that keeps growing while playing means live; one that stays put for [settleMs] means recorded.
 */
internal class LiveStreamDetector(
    private val growthMs: Long = 4_000L,
    private val settleMs: Long = 15_000L,
) {
    @Volatile
    var manifestVerdict: Boolean? = null
    private var baseDurationMs = -1L
    private var basePlayedAtMs = -1L
    private var playedMs = 0L
    private var lastSampleAtMs = -1L
    private var growthVerdict: Boolean? = null

    @Synchronized
    fun onSample(durationMs: Long, isPlaying: Boolean, nowMs: Long): Boolean? {
        manifestVerdict?.let { return it }
        growthVerdict?.let { return it }
        val last = lastSampleAtMs
        lastSampleAtMs = nowMs
        if (!isPlaying || durationMs <= 0L) return null
        if (last >= 0L) playedMs += (nowMs - last).coerceIn(0L, 2_000L)
        if (baseDurationMs < 0L) {
            baseDurationMs = durationMs
            basePlayedAtMs = playedMs
            return null
        }
        if (durationMs - baseDurationMs >= growthMs) {
            growthVerdict = true
        } else if (playedMs - basePlayedAtMs >= settleMs) {
            growthVerdict = false
        }
        return growthVerdict
    }
}
