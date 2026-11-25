package com.powerfast.core.engine

/**
 * Token bucket for speed limits (ADR-017: global and per-task limiters are applied in turn).
 * [bytesPerSecond] ≤ 0 means unlimited and may be changed while transfers run (A-0112 "changeable live").
 * Waiting is done in short sleeps, never by interrupting a writer thread (SR-1).
 */
class RateLimiter(
    bytesPerSecond: Long = 0,
    private val clockNanos: () -> Long = System::nanoTime,
    private val sleeper: (Long) -> Unit = { ms -> Thread.sleep(ms) },
) {
    @Volatile var bytesPerSecond: Long = bytesPerSecond
        set(value) {
            synchronized(lock) {
                field = value
                tokens = 0.0
                lastNanos = clockNanos()
            }
        }

    private val lock = Any()
    private var tokens = 0.0
    private var lastNanos = clockNanos()

    val unlimited: Boolean get() = bytesPerSecond <= 0

    /** Burst size: a quarter second of traffic, at least 8 KiB. */
    private fun capacity(rate: Long): Double = maxOf(rate / 4.0, 8.0 * 1024)

    /**
     * Blocks until at least one byte may pass, then grants up to [want] bytes (≥ 1). Returns [want] when unlimited.
     * [shouldStop] lets a paused transfer leave the wait early; it then gets [want] and is cancelled by its caller.
     */
    fun acquire(want: Int, shouldStop: () -> Boolean = { false }): Int {
        if (want <= 0) return 0
        while (true) {
            val waitMs: Long
            synchronized(lock) {
                val rate = bytesPerSecond
                if (rate <= 0) return want
                refill(rate)
                if (tokens >= 1.0) {
                    val grant = minOf(want.toDouble(), tokens).toInt().coerceAtLeast(1)
                    tokens -= grant
                    return grant
                }
                waitMs = (((1.0 - tokens) / rate) * 1000).toLong().coerceIn(1, 100)
            }
            if (shouldStop()) return want
            sleeper(waitMs)
        }
    }

    /** Returns tokens that were granted but not used (a read returned fewer bytes). */
    fun refund(n: Int) {
        if (n <= 0) return
        synchronized(lock) {
            val rate = bytesPerSecond
            if (rate > 0) tokens = minOf(capacity(rate), tokens + n)
        }
    }

    private fun refill(rate: Long) {
        val now = clockNanos()
        val elapsed = (now - lastNanos).coerceAtLeast(0)
        lastNanos = now
        tokens = minOf(capacity(rate), tokens + elapsed / 1e9 * rate)
    }
}
