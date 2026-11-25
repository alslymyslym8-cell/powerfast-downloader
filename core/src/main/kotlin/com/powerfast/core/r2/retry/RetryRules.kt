package com.powerfast.core.r2.retry

import kotlin.random.Random

/** Why an attempt failed, as the retry rules see it (A-0074 separate counters, R-0009 classification switches). */
enum class ErrorClass {
    CONNECTION_REFUSED,
    CONNECT_TIMEOUT,
    READ_TIMEOUT,
    HOST_UNREACHABLE,
    DNS_FAILURE,
    TLS_FAILURE,
    HTTP_404,
    HTTP_429,
    HTTP_503,
    HTTP_5XX,
    HTTP_4XX,
    RESUME_REJECTED,
    DISK,
    OTHER,
}

/** A-0074 / R-0041 / R-0009: the available back-off functions. */
enum class BackoffKind { FIXED, LINEAR, EXPONENTIAL, FULL_JITTER, DECORRELATED_JITTER }

data class Backoff(val kind: BackoffKind = BackoffKind.FULL_JITTER, val baseMs: Long = 2_000, val capMs: Long = 60_000) {
    init {
        require(baseMs >= 0 && capMs >= baseMs) { "bad back-off bounds" }
    }

    /**
     * Delay before retry number [attempt] (1 = first retry). [previousMs] is the delay used last time
     * (DECORRELATED_JITTER only; 0 on the first retry).
     */
    fun delayMs(attempt: Int, previousMs: Long = 0, random: Random = Random.Default): Long {
        val a = attempt.coerceAtLeast(1)
        return when (kind) {
            BackoffKind.FIXED -> baseMs
            // R-0009: linear growth with a cap (wget style: 1 s, 2 s, 3 s … up to the cap).
            BackoffKind.LINEAR -> saturatingMul(baseMs, a.toLong()).coerceAtMost(capMs)
            BackoffKind.EXPONENTIAL -> ceiling(a)
            // R-0041 "full jitter": uniform in [0, ceiling].
            BackoffKind.FULL_JITTER -> ceiling(a).let { if (it <= 0) 0 else random.nextLong(it + 1) }
            // R-0041 "decorrelated jitter": uniform in [base, 3 × previous], capped.
            BackoffKind.DECORRELATED_JITTER -> {
                val prev = if (previousMs <= 0) baseMs else previousMs
                val hi = saturatingMul(prev, 3).coerceAtMost(capMs).coerceAtLeast(baseMs)
                if (hi <= baseMs) baseMs else baseMs + random.nextLong(hi - baseMs + 1)
            }
        }
    }

    fun ceiling(attempt: Int): Long {
        val shift = (attempt - 1).coerceIn(0, 40)
        if (baseMs == 0L) return 0
        if (shift >= 40 || baseMs > capMs shr shift) return capMs
        return (baseMs shl shift).coerceAtMost(capMs)
    }

    private fun saturatingMul(a: Long, b: Long): Long = if (a != 0L && b > Long.MAX_VALUE / a) Long.MAX_VALUE else a * b
}

/**
 * R2a retry options. A-0066 unlimited retries with custom delay, A-0067 always retry, A-0068 retry wait and 503,
 * A-0069 max file-not-found, A-0072 per-download flag, A-0052 max resume-failure tries, R-0009 switches.
 */
data class RetryOptions(
    /** A-0072: false = this download never retries on its own. */
    val enabled: Boolean = true,
    /** A-0066: 0 = unlimited. */
    val maxTries: Int = 0,
    /** A-0066: user delay; null = use [backoff]. */
    val fixedDelayMs: Long? = null,
    val backoff: Backoff = Backoff(),
    /** A-0067: also retry errors that are normally final (4xx, TLS); never DISK errors and never a proxy refusal. */
    val alwaysRetry: Boolean = false,
    /** A-0068: wait this long after a 503 without Retry-After; 0 = a 503 is final unless [alwaysRetry]. */
    val retryWait503Ms: Long = 5_000,
    val maxRetryAfterMs: Long = 10L * 60_000,
    /** A-0069: give up after this many 404 answers; 0 = a 404 is final at once. */
    val maxFileNotFound: Int = 0,
    /** A-0052: how often a rejected resume (range refused, validator changed) may restart from zero; 0 = never restart silently. */
    val maxResumeFailures: Int = 0,
    /** A-0052 always-resume: true = never restart from zero on our own; the task fails instead. */
    val alwaysResume: Boolean = true,
    // R-0009 classification switches.
    val retryConnectionRefused: Boolean = true,
    val retryHostErrors: Boolean = true,
    /** Extra HTTP status codes treated as transient (wget `--retry-on-http-error`). */
    val retryHttpCodes: Set<Int> = emptySet(),
    /** A-0074: a class may have its own back-off; others use [backoff]. */
    val backoffByClass: Map<ErrorClass, Backoff> = emptyMap(),
    /** A-0074: a class may have its own maximum; others share [maxTries]. */
    val maxTriesByClass: Map<ErrorClass, Int> = emptyMap(),
)

sealed class RetryDecision {
    data class Retry(val delayMs: Long, val restartFromZero: Boolean = false) : RetryDecision()
    data class GiveUp(val reason: String) : RetryDecision()
}

/** A-0074: one counter per error class plus the total; cleared when the transfer makes real progress. */
class RetryCounters {
    private val byClass = HashMap<ErrorClass, Int>()
    private val lastDelay = HashMap<ErrorClass, Long>()
    var total: Int = 0
        private set

    fun count(c: ErrorClass): Int = byClass[c] ?: 0

    fun lastDelayMs(c: ErrorClass): Long = lastDelay[c] ?: 0

    fun record(c: ErrorClass, delayMs: Long = 0) {
        byClass[c] = count(c) + 1
        lastDelay[c] = delayMs
        total++
    }

    /** Progress resets the transient counters; 404 and resume-failure counts are kept (they bound a different budget). */
    fun onProgress() {
        val keep = setOf(ErrorClass.HTTP_404, ErrorClass.RESUME_REJECTED)
        val kept = byClass.filterKeys { it in keep }
        byClass.clear()
        byClass.putAll(kept)
        lastDelay.clear()
        total = kept.values.sum()
    }

    fun snapshot(): Map<ErrorClass, Int> = byClass.toMap()
}

object RetryRules {
    fun classifyHttp(code: Int): ErrorClass = when {
        code == 404 || code == 410 -> ErrorClass.HTTP_404
        code == 429 -> ErrorClass.HTTP_429
        code == 503 -> ErrorClass.HTTP_503
        code in 500..599 -> ErrorClass.HTTP_5XX
        code in 400..499 -> ErrorClass.HTTP_4XX
        else -> ErrorClass.OTHER
    }

    /** Maps a transport exception to a class by type name and message, without Android classes. */
    fun classify(e: Throwable): ErrorClass {
        val name = e.javaClass.simpleName
        val msg = (e.message ?: "").lowercase()
        return when {
            e is java.net.UnknownHostException -> ErrorClass.DNS_FAILURE
            e is java.net.ConnectException && "refused" in msg -> ErrorClass.CONNECTION_REFUSED
            e is java.net.NoRouteToHostException || "unreachable" in msg -> ErrorClass.HOST_UNREACHABLE
            e is java.net.SocketTimeoutException && ("connect" in msg) -> ErrorClass.CONNECT_TIMEOUT
            e is java.net.SocketTimeoutException -> ErrorClass.READ_TIMEOUT
            e is javax.net.ssl.SSLException -> ErrorClass.TLS_FAILURE
            e is java.net.ConnectException -> ErrorClass.CONNECTION_REFUSED
            "enospc" in msg || "no space" in msg || name == "FileNotFoundException" -> ErrorClass.DISK
            else -> ErrorClass.OTHER
        }
    }

    private val TRANSIENT = setOf(
        ErrorClass.CONNECT_TIMEOUT, ErrorClass.READ_TIMEOUT, ErrorClass.HTTP_429, ErrorClass.HTTP_5XX, ErrorClass.OTHER,
    )

    /**
     * Decides what happens after a failure of class [c]. [counters] holds failures BEFORE this one; the caller
     * records this failure with the returned delay. [httpCode] refines the R-0009 code switch.
     */
    fun decide(
        o: RetryOptions,
        c: ErrorClass,
        counters: RetryCounters,
        retryAfterMs: Long = 0,
        httpCode: Int? = null,
        random: Random = Random.Default,
    ): RetryDecision {
        if (!o.enabled) return RetryDecision.GiveUp("automatic retry is off for this download")
        if (c == ErrorClass.DISK) return RetryDecision.GiveUp("storage error: not retried")
        val nth = counters.count(c) + 1
        val classMax = o.maxTriesByClass[c]
        if (classMax != null && classMax > 0 && nth > classMax) return RetryDecision.GiveUp("retry limit for ${c.name} reached ($classMax)")
        if (o.maxTries > 0 && counters.total + 1 > o.maxTries) return RetryDecision.GiveUp("retry limit reached (${o.maxTries})")

        val extraCode = httpCode != null && httpCode in o.retryHttpCodes
        val retryable = when (c) {
            ErrorClass.HTTP_404 -> o.maxFileNotFound > 0 && nth <= o.maxFileNotFound
            ErrorClass.HTTP_503 -> o.retryWait503Ms > 0 || retryAfterMs > 0 || o.alwaysRetry
            ErrorClass.CONNECTION_REFUSED -> o.retryConnectionRefused || o.alwaysRetry
            ErrorClass.HOST_UNREACHABLE, ErrorClass.DNS_FAILURE -> o.retryHostErrors || o.alwaysRetry
            ErrorClass.HTTP_4XX, ErrorClass.TLS_FAILURE -> o.alwaysRetry || extraCode
            ErrorClass.RESUME_REJECTED -> !o.alwaysResume && nth <= o.maxResumeFailures
            else -> c in TRANSIENT
        }
        if (!retryable) {
            return RetryDecision.GiveUp(
                when (c) {
                    ErrorClass.HTTP_404 -> "file not found ${nth} time(s)"
                    ErrorClass.RESUME_REJECTED -> "the server refused to resume; not restarting from zero"
                    else -> "${c.name} is not retried"
                },
            )
        }
        val b = o.backoffByClass[c] ?: o.backoff
        var delay = o.fixedDelayMs ?: b.delayMs(nth, counters.lastDelayMs(c), random)
        if (c == ErrorClass.HTTP_503 && retryAfterMs <= 0) delay = maxOf(delay, o.retryWait503Ms)
        delay = maxOf(delay, retryAfterMs.coerceIn(0, o.maxRetryAfterMs))
        return RetryDecision.Retry(delay, restartFromZero = c == ErrorClass.RESUME_REJECTED)
    }

    /** A-0073 retry all failed / restart failed: which tasks a bulk action touches. */
    enum class BulkAction { RETRY_FAILED, RESTART_FAILED }

    data class TaskState(val id: Long, val state: String, val failure: String?)

    /** Returns id → restartFromZero. Cancelled-by-user and storage-denied failures are left alone. */
    fun bulk(tasks: List<TaskState>, action: BulkAction): Map<Long, Boolean> {
        val skip = setOf("CANCELLED_BY_USER", "STORAGE_DENIED")
        return tasks.filter { it.state == "FAILED" && it.failure !in skip }
            .associate { it.id to (action == BulkAction.RESTART_FAILED || it.failure == "SIZE_CHANGED") }
    }
}

/**
 * R-0042 adaptive concurrency: additive increase while the transfer is healthy, multiplicative decrease on a
 * throttling signal (429, 503, stall), with a hold period after a decrease so one burst of errors is one signal.
 */
class AdaptiveConcurrency(
    private val min: Int = 1,
    private val max: Int = 16,
    start: Int = 4,
    private val holdMs: Long = 10_000,
    private val increaseEveryMs: Long = 5_000,
) {
    enum class Signal { HTTP_429, HTTP_503, STALL, CONNECTION_RESET }

    var limit: Int = start.coerceIn(min, max)
        private set
    private var lastDecreaseAt = Long.MIN_VALUE / 2
    private var lastIncreaseAt = Long.MIN_VALUE / 2
    /** After a decrease the old limit becomes a ceiling that is probed again only slowly. */
    private var softCeiling = max

    fun onSignal(s: Signal, nowMs: Long): Int {
        if (nowMs - lastDecreaseAt < holdMs) return limit
        val factor = if (s == Signal.STALL || s == Signal.CONNECTION_RESET) 0.75 else 0.5
        softCeiling = (limit - 1).coerceAtLeast(min)
        limit = (limit * factor).toInt().coerceIn(min, max)
        lastDecreaseAt = nowMs
        lastIncreaseAt = nowMs
        return limit
    }

    /** Call while bytes flow without errors; [speedGained] = the last added connection raised the total speed. */
    fun onHealthy(nowMs: Long, speedGained: Boolean = true): Int {
        if (nowMs - lastDecreaseAt < holdMs || nowMs - lastIncreaseAt < increaseEveryMs) return limit
        if (!speedGained) return limit
        val wait = if (limit >= softCeiling) increaseEveryMs * 6 else increaseEveryMs
        if (nowMs - lastIncreaseAt < wait) return limit
        if (limit < max) {
            limit++
            if (limit > softCeiling) softCeiling = max
            lastIncreaseAt = nowMs
        }
        return limit
    }
}

/** TDM-0016 "defensive connection": open connections one after another with a gap, and fewer of them, for servers that ban bursts. */
object DefensiveConnection {
    data class Plan(val connections: Int, val staggerMs: Long, val chunkedRequests: Boolean)

    fun plan(requested: Int, defensive: Boolean, recentThrottleSignals: Int = 0): Plan {
        if (!defensive && recentThrottleSignals == 0) return Plan(requested.coerceAtLeast(1), 0, false)
        val n = if (defensive) minOf(requested, 2) else (requested / 2).coerceAtLeast(1)
        return Plan(n.coerceAtLeast(1), if (defensive) 1_500 else 500, defensive)
    }

    /** Start time offset of connection [i] (0-based). */
    fun startOffsetMs(i: Int, plan: Plan): Long = i.toLong() * plan.staggerMs
}
