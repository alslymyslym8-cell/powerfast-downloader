package com.powerfast.core.unique

/**
 * R36: the global limit is lifted while nobody uses the phone (the screen has been off for [graceMs]), and comes back
 * the moment the screen turns on. Returns the limit that applies now, 0 = unlimited.
 */
object IdleBoost {
    const val GRACE_MS = 60_000L

    fun limit(configured: Long, enabled: Boolean, screenOn: Boolean, screenOffForMs: Long, graceMs: Long = GRACE_MS): Long =
        if (enabled && !screenOn && screenOffForMs >= graceMs) 0 else configured.coerceAtLeast(0)
}

/**
 * X16 / G03, polite speed: keeps the connection responsive for everything else on the same network. The delay to the
 * download server is sampled; when it grows well above the lowest delay seen, the phone is filling a queue somewhere,
 * so the limit drops; when the delay is low again the limit climbs back (the idea of LEDBAT, applied to HTTP).
 *
 * [update] is called about once a second with the current speed and the last delay (null = no sample) and returns the
 * limit in bytes/s, 0 = no limit needed.
 */
class LatencyGovernor(
    private val targetExtraMs: Long = 60,
    private val minimum: Long = 64L * 1024,
) {
    private var baseMs = Long.MAX_VALUE
    private val recent = ArrayDeque<Long>()
    private var limit = 0L
    private var calm = 0

    val baselineMs: Long? get() = baseMs.takeIf { it != Long.MAX_VALUE }
    val currentLimit: Long get() = limit

    fun update(speedBytesPerSec: Long, delayMs: Long?): Long {
        if (delayMs == null || delayMs < 0) return limit
        // The baseline is the lowest delay of the last minutes: a route change is accepted after WINDOW samples.
        recent.addLast(delayMs)
        if (recent.size > WINDOW) recent.removeFirst()
        baseMs = recent.min()
        val extra = delayMs - baseMs
        when {
            extra > targetExtraMs -> {
                calm = 0
                val from = if (limit > 0) minOf(limit, speedBytesPerSec.coerceAtLeast(minimum)) else speedBytesPerSec
                // The further above the target, the deeper the cut: 10 % to 40 %.
                val cut = (10 + 10 * (extra / targetExtraMs).coerceAtMost(3)).toInt()
                limit = (from * (100 - cut) / 100).coerceAtLeast(minimum)
            }
            limit > 0 -> {
                calm++
                limit += maxOf(limit / 10, 16L * 1024)
                // Not reaching the limit for a while: the limit is not what slows the download, so drop it.
                if (calm >= RELEASE && speedBytesPerSec < limit / 2) limit = 0
            }
        }
        return limit
    }

    fun reset() {
        baseMs = Long.MAX_VALUE
        recent.clear()
        limit = 0
        calm = 0
    }

    companion object {
        const val WINDOW = 180
        const val RELEASE = 20
    }
}

/**
 * R10: space promised to running downloads is not free. [running] holds the bytes each running download still has to
 * write; a new download starts only if its own rest also fits.
 */
object StorageReserve {
    /** Free bytes after every running download has finished; -1 stays "unknown". */
    fun uncommitted(freeBytes: Long, running: Collection<Long>): Long =
        if (freeBytes < 0) freeBytes else (freeBytes - running.sumOf { it.coerceAtLeast(0) }).coerceAtLeast(0)
}
