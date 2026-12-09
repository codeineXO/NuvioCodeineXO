package com.nuvio.app.features.player.desktop

import com.nuvio.app.features.player.desktop.LiveReconnectPolicy.Action
import com.nuvio.app.features.player.desktop.LiveReconnectPolicy.Sample
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LivePlaybackTest {
    private fun playing(positionMs: Long) = Sample(isLoading = false, isPaused = false, isEnded = false, positionMs = positionMs)
    private fun buffering(positionMs: Long) = Sample(isLoading = true, isPaused = false, isEnded = false, positionMs = positionMs)
    private fun paused(positionMs: Long) = Sample(isLoading = false, isPaused = true, isEnded = false, positionMs = positionMs)
    private fun ended(positionMs: Long) = Sample(isLoading = false, isPaused = true, isEnded = true, positionMs = positionMs)

    /** Plays for a few seconds so the policy is armed; returns the next clock value. */
    private fun LiveReconnectPolicy.armAt(startMs: Long): Long {
        var now = startMs
        for (i in 0..3) {
            onSample(playing(i * 1_000L), now)
            now += 1_000L
        }
        return now
    }

    @Test
    fun cacheWindowFollowsRewindSetting() {
        assertEquals(0L, LiveCacheWindow.forRewindSeconds(0).maxBackBytes)
        assertEquals(16L * 1024 * 1024, LiveCacheWindow.forRewindSeconds(5).maxBackBytes)
        assertTrue(LiveCacheWindow.forRewindSeconds(120).maxBackBytes > LiveCacheWindow.forRewindSeconds(60).maxBackBytes)
        val properties = LiveCacheWindow.forRewindSeconds(60).mpvProperties().toMap()
        assertEquals("no", properties["force-seekable"])
        assertEquals("yes", properties["demuxer-seekable-cache"])
    }

    @Test
    fun notArmedUntilTheStreamHasPlayed() {
        val policy = LiveReconnectPolicy()
        var now = 0L
        repeat(30) {
            assertEquals(Action.None, policy.onSample(buffering(0L), now))
            now += 1_000L
        }
        assertFalse(policy.onLoadFailed(now))
    }

    @Test
    fun pauseIsNotAStall() {
        val policy = LiveReconnectPolicy()
        var now = policy.armAt(0L)
        repeat(60) {
            assertEquals(Action.None, policy.onSample(paused(3_000L), now))
            now += 1_000L
        }
        assertFalse(policy.isReconnecting)
    }

    @Test
    fun endedStreamReconnectsAfterFirstBackoff() {
        val policy = LiveReconnectPolicy()
        val now = policy.armAt(0L)
        assertEquals(Action.None, policy.onSample(ended(4_000L), now))
        assertTrue(policy.isReconnecting)
        assertEquals(Action.Reconnect(1), policy.onSample(ended(4_000L), now + 1_000L))
    }

    @Test
    fun bufferingStallReconnectsAfterTimeout() {
        val policy = LiveReconnectPolicy(stallTimeoutMs = 10_000L)
        var now = policy.armAt(0L)
        repeat(9) {
            assertEquals(Action.None, policy.onSample(buffering(3_000L), now))
            now += 1_000L
        }
        assertFalse(policy.isReconnecting)
        now += 1_000L
        policy.onSample(buffering(3_000L), now)
        assertTrue(policy.isReconnecting)
    }

    @Test
    fun failedReloadsBackOffThenGiveUp() {
        val policy = LiveReconnectPolicy(giveUpAfterMs = 60_000L)
        var now = policy.armAt(0L)
        policy.onSample(ended(4_000L), now)
        val attemptTimes = mutableListOf<Long>()
        var gaveUpAt = -1L
        while (now < 200_000L && gaveUpAt < 0) {
            now += 500L
            when (policy.onSample(ended(4_000L), now)) {
                is Action.Reconnect -> {
                    attemptTimes += now
                    // The reload fails straight away.
                    assertTrue(policy.onLoadFailed(now))
                }
                Action.GiveUp -> gaveUpAt = now
                else -> Unit
            }
        }
        val gaps = attemptTimes.zipWithNext { a, b -> b - a }
        assertEquals(listOf(2_000L, 5_000L, 10_000L), gaps.take(3))
        assertTrue(gaveUpAt in 60_000L..75_000L, "gave up at $gaveUpAt")
        assertEquals(Action.None, policy.onSample(ended(4_000L), now + 20_000L))
    }

    @Test
    fun steadyPlaybackAfterReconnectRecovers() {
        val policy = LiveReconnectPolicy(recoveredAfterMs = 3_000L)
        var now = policy.armAt(0L)
        policy.onSample(ended(4_000L), now)
        now += 1_000L
        assertEquals(Action.Reconnect(1), policy.onSample(ended(4_000L), now))
        var position = 0L
        var recovered = false
        repeat(6) {
            now += 1_000L
            position += 1_000L
            if (policy.onSample(playing(position), now) == Action.Recovered) recovered = true
        }
        assertTrue(recovered)
        assertFalse(policy.isReconnecting)
    }

    @Test
    fun hlsMediaPlaylistWithoutEndMarkerIsLive() {
        val live = "#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXT-X-MEDIA-SEQUENCE:120\n#EXTINF:6.0,\nseg120.ts\n#EXTINF:6.0,\nseg121.ts\n"
        assertEquals(true, LiveManifestProbe.classifyHlsMedia(live))
        assertEquals(false, LiveManifestProbe.classifyHlsMedia(live + "#EXT-X-ENDLIST\n"))
        assertEquals(false, LiveManifestProbe.classifyHlsMedia("#EXTM3U\n#EXT-X-PLAYLIST-TYPE:VOD\n#EXTINF:6.0,\na.ts\n"))
    }

    @Test
    fun masterPlaylistNamesItsFirstVariant() {
        val master = "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=800000\n\nlow/index.m3u8\n#EXT-X-STREAM-INF:BANDWIDTH=2000000\nhigh/index.m3u8\n"
        assertEquals("low/index.m3u8", LiveManifestProbe.firstVariantUri(master))
        assertEquals(null, LiveManifestProbe.firstVariantUri("#EXTM3U\n#EXTINF:6.0,\na.ts\n"))
        assertTrue(LiveManifestProbe.isHlsPlaylist("﻿#EXTM3U\n"))
    }

    @Test
    fun dashTypeDecidesLive() {
        val dynamic = "<?xml version=\"1.0\"?>\n<MPD xmlns=\"urn:mpeg:dash:schema:mpd:2011\" type=\"dynamic\" minimumUpdatePeriod=\"PT2S\">\n<Period/></MPD>"
        assertTrue(LiveManifestProbe.isDashManifest(dynamic))
        assertTrue(LiveManifestProbe.classifyDash(dynamic))
        assertFalse(LiveManifestProbe.classifyDash(dynamic.replace("dynamic", "static")))
        assertFalse(LiveManifestProbe.classifyDash("<MPD mediaPresentationDuration=\"PT1H\"><Period type=\"dynamic\"/></MPD>"))
    }

    @Test
    fun growingDurationMeansLive() {
        val detector = LiveStreamDetector(growthMs = 4_000L, settleMs = 15_000L)
        var now = 0L
        var duration = 20_000L
        var verdict: Boolean? = null
        repeat(10) {
            verdict = detector.onSample(duration, isPlaying = true, nowMs = now)
            now += 1_000L
            duration += 1_000L
        }
        assertEquals(true, verdict)
    }

    @Test
    fun steadyDurationMeansRecordedOnlyAfterPlaying() {
        val detector = LiveStreamDetector(growthMs = 4_000L, settleMs = 15_000L)
        var now = 0L
        repeat(30) {
            assertEquals(null, detector.onSample(3_600_000L, isPlaying = false, nowMs = now))
            now += 1_000L
        }
        var verdict: Boolean? = null
        repeat(17) {
            verdict = detector.onSample(3_600_000L, isPlaying = true, nowMs = now)
            now += 1_000L
        }
        assertEquals(false, verdict)
    }

    @Test
    fun manifestVerdictWins() {
        val detector = LiveStreamDetector()
        detector.manifestVerdict = true
        assertEquals(true, detector.onSample(3_600_000L, isPlaying = false, nowMs = 0L))
    }
}
