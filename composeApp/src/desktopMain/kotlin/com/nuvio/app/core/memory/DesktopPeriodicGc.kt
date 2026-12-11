package com.nuvio.app.core.memory

import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Skia images and bitmaps hold their pixels in native memory, freed only once a GC finds their small JVM
 * wrappers unreachable. Those wrappers barely move the Java heap, so on their own collections come rarely and
 * dropped artwork piles up natively. A collection a minute frees it; with -XX:+ExplicitGCInvokesConcurrent
 * this starts a concurrent G1 cycle, not a stop-the-world full GC.
 */
internal object DesktopPeriodicGc {
    private const val IntervalSeconds = 60L

    @Volatile private var started = false

    fun start() {
        if (started) return
        started = true
        val executor = Executors.newSingleThreadScheduledExecutor { runnable ->
            Thread(runnable, "nuvio-periodic-gc").apply {
                isDaemon = true
                priority = Thread.MIN_PRIORITY
            }
        }
        executor.scheduleWithFixedDelay({ System.gc() }, IntervalSeconds, IntervalSeconds, TimeUnit.SECONDS)
    }
}
