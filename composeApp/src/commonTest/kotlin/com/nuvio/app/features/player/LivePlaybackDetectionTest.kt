package com.nuvio.app.features.player

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LivePlaybackDetectionTest {
    @Test
    fun channelAndTvTypesAreLiveHints() {
        assertTrue(LivePlaybackDetection.isLiveContentType("channel", null, null, null))
        assertTrue(LivePlaybackDetection.isLiveContentType("movie", " TV ", null, null))
    }

    @Test
    fun episodesAndOtherTypesAreNotLiveHints() {
        assertFalse(LivePlaybackDetection.isLiveContentType("tv", "tv", 1, 2))
        assertFalse(LivePlaybackDetection.isLiveContentType("channel", null, null, 5))
        assertFalse(LivePlaybackDetection.isLiveContentType("series", "movie", null, null))
    }

    @Test
    fun noVerdictWhileOpening() {
        assertNull(LivePlaybackDetection.engineVerdict(PlayerPlaybackSnapshot(isLoading = true)))
        assertNull(
            LivePlaybackDetection.engineVerdict(
                PlayerPlaybackSnapshot(isLoading = false, isPlaying = false, positionMs = 0L),
            ),
        )
    }

    @Test
    fun openSourceWithoutLengthIsLive() {
        val snapshot = PlayerPlaybackSnapshot(isLoading = false, isPlaying = true, durationMs = 0L, positionMs = 1_200L)
        assertEquals(true, LivePlaybackDetection.engineVerdict(snapshot))
    }

    @Test
    fun lengthAloneGivesNoVerdict() {
        // mpv reports a growing length for live HLS and DASH, so a length proves nothing.
        val snapshot = PlayerPlaybackSnapshot(isLoading = false, isPlaying = true, durationMs = 600_000L, positionMs = 900L)
        assertNull(LivePlaybackDetection.engineVerdict(snapshot))
    }

    @Test
    fun engineVerdictWins() {
        val playing = PlayerPlaybackSnapshot(isLoading = false, isPlaying = true, durationMs = 30_000L, positionMs = 900L)
        assertEquals(true, LivePlaybackDetection.engineVerdict(playing.copy(isLiveStream = true)))
        assertEquals(false, LivePlaybackDetection.engineVerdict(playing.copy(isLiveStream = false, durationMs = 0L)))
    }

    @Test
    fun endedSourceGivesNoVerdict() {
        val snapshot = PlayerPlaybackSnapshot(isLoading = false, isPlaying = false, isEnded = true, positionMs = 5_000L)
        assertNull(LivePlaybackDetection.engineVerdict(snapshot))
    }
}
