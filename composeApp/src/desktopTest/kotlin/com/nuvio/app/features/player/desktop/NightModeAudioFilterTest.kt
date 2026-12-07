package com.nuvio.app.features.player.desktop

import com.nuvio.app.features.player.NightMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NightModeAudioFilterTest {

    @Test
    fun offHasNoFilter() {
        assertEquals("", nightModeAudioFilter(NightMode.OFF))
    }

    @Test
    fun levelsMatchAndroidPresets() {
        // makeup dB, ratio -> threshold dB = -makeup * ratio / (ratio - 1); gate ratio = 1 + makeup / 15.
        val expected = mapOf(
            NightMode.LIGHT to listOf("threshold=0.251189", "ratio=2.000000", "makeup=1.995262", "ratio=1.400000", "range=0.501187"),
            NightMode.MEDIUM to listOf("threshold=0.177828", "ratio=3.000000", "makeup=3.162278", "ratio=1.666667", "range=0.316228"),
            NightMode.STRONG to listOf("threshold=0.100000", "ratio=4.000000", "makeup=5.623413", "ratio=2.000000", "range=0.177828"),
        )
        expected.forEach { (mode, parts) ->
            val filter = nightModeAudioFilter(mode)
            assertTrue(filter.startsWith("lavfi=[agate="), "$mode: $filter")
            assertTrue(filter.endsWith(":level=0]"), "$mode: $filter")
            parts.forEach { assertTrue(it in filter, "$mode missing $it: $filter") }
            assertTrue("limit=0.891251" in filter, "$mode: $filter")
            assertTrue("link=maximum" in filter && "detection=peak" in filter, "$mode: $filter")
        }
    }
}
