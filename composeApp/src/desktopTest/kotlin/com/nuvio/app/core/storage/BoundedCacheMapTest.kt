package com.nuvio.app.core.storage

import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BoundedCacheMapTest {
    @Test
    fun evictsOldestWrite() {
        val cache = BoundedCacheMap<String, Int>(2)
        cache["a"] = 1
        cache["b"] = 2
        cache["a"] = 3
        cache["c"] = 4

        assertNull(cache["b"])
        assertEquals(listOf("a", "c"), cache.keys.toList())
    }

    @Test
    fun concurrentWritesNeverCorruptTheMap() {
        val cache = BoundedCacheMap<Int, Int>(64)
        val threads = 8
        val pool = Executors.newFixedThreadPool(threads)
        val start = CountDownLatch(1)
        val failures = java.util.concurrent.ConcurrentLinkedQueue<Throwable>()
        repeat(threads) { worker ->
            pool.execute {
                start.await()
                runCatching {
                    repeat(20_000) { i ->
                        val key = worker * 100_000 + i
                        cache[key] = i
                        cache[key - 1]
                        if (i % 997 == 0) cache.clear()
                    }
                }.onFailure(failures::add)
            }
        }
        start.countDown()
        pool.shutdown()
        assertTrue(pool.awaitTermination(60, TimeUnit.SECONDS))

        assertTrue(failures.isEmpty(), "Concurrent writes threw: ${failures.firstOrNull()}")
        assertTrue(cache.size <= 64)
        assertEquals(cache.size, cache.keys.size)
    }
}
