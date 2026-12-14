package com.nuvio.app.core.storage

import kotlinx.atomicfu.locks.SynchronizedObject
import kotlinx.atomicfu.locks.synchronized

/**
 * Session cache that keeps at most [maxEntries], evicting the oldest write first.
 *
 * Thread-safe: callers write from the UI thread and from `Dispatchers.Default` at once, and an
 * unguarded [LinkedHashMap] corrupts under that and throws from the eviction loop. [keys],
 * [values] and [entries] are detached snapshots: changing them does not change the cache.
 */
internal class BoundedCacheMap<K, V>(
    private val maxEntries: Int,
) : MutableMap<K, V> {
    private val lock = SynchronizedObject()
    private val delegate = LinkedHashMap<K, V>()

    init {
        require(maxEntries > 0)
    }

    override val size: Int get() = synchronized(lock) { delegate.size }

    override fun isEmpty(): Boolean = synchronized(lock) { delegate.isEmpty() }

    override fun containsKey(key: K): Boolean = synchronized(lock) { delegate.containsKey(key) }

    override fun containsValue(value: V): Boolean = synchronized(lock) { delegate.containsValue(value) }

    override fun get(key: K): V? = synchronized(lock) { delegate[key] }

    override fun put(key: K, value: V): V? = synchronized(lock) { putLocked(key, value) }

    override fun putAll(from: Map<out K, V>) {
        synchronized(lock) { from.forEach { (key, value) -> putLocked(key, value) } }
    }

    override fun remove(key: K): V? = synchronized(lock) { delegate.remove(key) }

    override fun clear() {
        synchronized(lock) { delegate.clear() }
    }

    override val keys: MutableSet<K> get() = synchronized(lock) { LinkedHashSet(delegate.keys) }

    override val values: MutableCollection<V> get() = synchronized(lock) { ArrayList(delegate.values) }

    override val entries: MutableSet<MutableMap.MutableEntry<K, V>>
        get() = synchronized(lock) { LinkedHashMap(delegate).entries }

    private fun putLocked(key: K, value: V): V? {
        val previous = delegate.remove(key)
        delegate[key] = value
        while (delegate.size > maxEntries) {
            val iterator = delegate.keys.iterator()
            iterator.next()
            iterator.remove()
        }
        return previous
    }
}
