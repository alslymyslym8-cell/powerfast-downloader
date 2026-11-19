package com.powerfast.core.engine

import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

/**
 * When the next journal checkpoint is due (ADR-004 decision 3): every [intervalMs] milliseconds OR every
 * [everyBytes] bytes written, whichever comes first. [everyBytes] <= 0 means time only.
 *
 * Why bytes too (S2, first device run): at ~30 MB/s a 2 s checkpoint covers ~60 MB, and a kill inside the
 * first 2 s of a run loses the whole run. A byte bound caps the loss on fast links.
 *
 * Only the trigger lives here; the checkpoint itself keeps the write → fdatasync → journal order and runs on
 * the engine's checkpoint thread, never on a writer thread. Writers only count bytes ([onBytesWritten]).
 * The waiting thread is woken by [stop] or a byte threshold, never by an interrupt (SR-1).
 */
class CheckpointTrigger(
    val intervalMs: Long,
    val everyBytes: Long,
    private val nanoTime: () -> Long = System::nanoTime,
) {
    enum class Reason { TIME, BYTES }

    private val lock = ReentrantLock()
    private val wake = lock.newCondition()
    private val bytesSince = AtomicLong()
    private val intervalNanos = TimeUnit.MILLISECONDS.toNanos(intervalMs.coerceAtLeast(1))

    @Volatile private var stopped = false

    @Volatile private var periodStart = nanoTime()

    init {
        require(intervalMs > 0) { "checkpoint interval must be > 0 ms" }
    }

    val byteTriggerEnabled: Boolean get() = everyBytes > 0

    /** Bytes written since the current period began. */
    val bytesSinceLast: Long get() = bytesSince.get()

    /** Called by writer threads after each successful write. Cheap: one atomic add; locks only on the crossing. */
    fun onBytesWritten(n: Long) {
        if (n <= 0) return
        val after = bytesSince.addAndGet(n)
        if (everyBytes > 0 && after >= everyBytes && after - n < everyBytes) {
            lock.withLock { wake.signalAll() }
        }
    }

    /** Pure decision (for tests and for [awaitDue]): the reason a checkpoint is due at [now], or null. Bytes win a tie. */
    fun dueReason(now: Long = nanoTime()): Reason? = when {
        everyBytes > 0 && bytesSince.get() >= everyBytes -> Reason.BYTES
        now - periodStart >= intervalNanos -> Reason.TIME
        else -> null
    }

    /** Starts a new period now: the time window restarts and the byte count goes back to zero. */
    fun restart(now: Long = nanoTime()) {
        periodStart = now
        bytesSince.set(0)
    }

    /**
     * Blocks until a checkpoint is due, then starts the next period and returns the reason; returns null once
     * [stop] was called. Bytes written while the checkpoint runs count toward the next period: the checkpoint
     * copies the offsets after this returns, so they may be covered twice, never not at all.
     */
    fun awaitDue(): Reason? {
        lock.lock()
        try {
            while (!stopped) {
                val now = nanoTime()
                val reason = dueReason(now)
                if (reason != null) {
                    restart(now)
                    return reason
                }
                val waitNanos = (periodStart + intervalNanos - now).coerceAtLeast(1)
                try {
                    wake.awaitNanos(waitNanos)
                } catch (_: InterruptedException) {
                    return null // nobody interrupts this thread; end quietly if something does
                }
            }
            return null
        } finally {
            lock.unlock()
        }
    }

    /** Releases [awaitDue] for good. */
    fun stop() {
        stopped = true
        lock.withLock { wake.signalAll() }
    }
}
