package com.powerfast.downloads.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * In-memory progress of running tasks, between checkpoints: committed bytes from the last journal commit
 * plus body bytes received since, and a smoothed speed (sampled once per second).
 */
internal class LiveProgress {
    data class Snapshot(val downloaded: Long, val bytesPerSecond: Long)

    class Entry(@Volatile var base: Long, @Volatile var total: Long?) {
        val session = AtomicLong()
        @Volatile var sessionAtBase = 0L
        @Volatile var bps = 0L
        var lastSession = 0L
        var lastNanos = System.nanoTime()

        fun downloaded(): Long {
            val d = base + (session.get() - sessionAtBase)
            val t = total
            return if (t != null && t > 0) d.coerceAtMost(t) else d
        }
    }

    private val entries = ConcurrentHashMap<Long, Entry>()
    private val _flow = MutableStateFlow<Map<Long, Snapshot>>(emptyMap())
    val flow: StateFlow<Map<Long, Snapshot>> = _flow

    fun begin(id: Long, committed: Long, total: Long?): Entry = Entry(committed, total).also { entries[id] = it }

    fun end(id: Long) {
        entries.remove(id)
        _flow.value = _flow.value - id
    }

    fun get(id: Long): Entry? = entries[id]

    fun activeIds(): Set<Long> = entries.keys.toSet()

    /** A journal commit: [committed] bytes are durable now. */
    fun onCheckpoint(id: Long, committed: Long) {
        val e = entries[id] ?: return
        e.sessionAtBase = e.session.get()
        e.base = committed
    }

    fun tick() {
        if (entries.isEmpty()) {
            if (_flow.value.isNotEmpty()) _flow.value = emptyMap()
            return
        }
        val now = System.nanoTime()
        val out = HashMap<Long, Snapshot>(entries.size)
        for ((id, e) in entries) {
            val s = e.session.get()
            val dt = (now - e.lastNanos) / 1e9
            if (dt > 0.2) {
                val inst = ((s - e.lastSession) / dt).toLong()
                e.bps = if (e.bps == 0L) inst else (e.bps * 0.6 + inst * 0.4).toLong()
                e.lastSession = s
                e.lastNanos = now
            }
            out[id] = Snapshot(e.downloaded(), e.bps)
        }
        _flow.value = out
    }

    fun totalSpeed(): Long = entries.values.sumOf { it.bps }
}
