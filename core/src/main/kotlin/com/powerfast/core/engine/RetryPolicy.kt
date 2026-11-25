package com.powerfast.core.engine

import kotlin.random.Random

/**
 * Task-level retry with exponential back-off and jitter (S7 device finding; API_Specifications §2.1c).
 *
 * Delays grow from [baseMs] and double per attempt up to [capMs]; "equal jitter" keeps half the delay fixed
 * and randomises the other half so many tasks do not retry in lock-step. A failure episode starts with the
 * first failure and ends with any committed progress (the caller then starts a new episode). The task fails
 * only when the episode has lasted at least [budgetMs] AND at least [minAttempts] attempts were made, so a
 * long outage of up to the budget (≈ 34 min, ADM's persistence) is ridden out.
 */
class RetryPolicy(
    val baseMs: Long = 2_000,
    val capMs: Long = 60_000,
    val budgetMs: Long = 34L * 60_000,
    val minAttempts: Int = 3,
    /** Upper bound honoured for a server's Retry-After. */
    val maxRetryAfterMs: Long = 10L * 60_000,
) {
    init {
        require(baseMs > 0 && capMs >= baseMs) { "bad back-off bounds" }
    }

    /** Un-jittered delay before retry number [attempt] (1 = first retry). */
    fun ceilingMs(attempt: Int): Long {
        val shift = (attempt - 1).coerceIn(0, 30)
        val raw = baseMs.toDouble() * (1L shl shift)
        return if (raw >= capMs) capMs else raw.toLong()
    }

    /** Jittered delay in [ceiling/2, ceiling]; a server's Retry-After wins when it is longer (bounded). */
    fun delayMs(attempt: Int, retryAfterMs: Long = 0, random: Random = Random.Default): Long {
        val c = ceilingMs(attempt)
        val half = c / 2
        val jittered = half + if (c - half > 0) random.nextLong(c - half + 1) else 0L
        return maxOf(jittered, retryAfterMs.coerceIn(0, maxRetryAfterMs))
    }

    /** True when the episode that started at [episodeStartMs] has spent its budget after [attempts] attempts. */
    fun exhausted(attempts: Int, episodeStartMs: Long, nowMs: Long): Boolean =
        attempts >= minAttempts && nowMs - episodeStartMs >= budgetMs
}
