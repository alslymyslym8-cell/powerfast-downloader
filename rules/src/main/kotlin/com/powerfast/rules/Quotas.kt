package com.powerfast.rules

/**
 * Rolling download quota (A-0126): at most [limitBytes] in any window of [windowMillis]. Usage is kept as
 * coarse buckets so the record stays small. Also used for the overall transfer cap (A-0378) and data-plan caps.
 */
class RollingQuota(val limitBytes: Long, val windowMillis: Long, private val bucketMillis: Long = 60_000) {
    private val buckets = java.util.TreeMap<Long, Long>()

    init { require(limitBytes > 0 && windowMillis > 0 && bucketMillis > 0) }

    @Synchronized fun record(bytes: Long, nowMillis: Long) {
        if (bytes <= 0) return
        prune(nowMillis)
        buckets.merge(nowMillis / bucketMillis * bucketMillis, bytes, Long::plus)
    }

    private fun prune(nowMillis: Long) { buckets.headMap(nowMillis - windowMillis, true).clear() }

    @Synchronized fun used(nowMillis: Long): Long { prune(nowMillis); return buckets.values.sum() }
    fun remaining(nowMillis: Long): Long = (limitBytes - used(nowMillis)).coerceAtLeast(0)
    fun exhausted(nowMillis: Long): Boolean = remaining(nowMillis) <= 0

    /** When at least [needBytes] will be free again; [nowMillis] if they already are. */
    @Synchronized fun availableAt(nowMillis: Long, needBytes: Long = 1): Long {
        prune(nowMillis)
        var used = buckets.values.sum()
        val need = needBytes.coerceIn(1, limitBytes)
        if (limitBytes - used >= need) return nowMillis
        for ((start, b) in buckets) { used -= b; if (limitBytes - used >= need) return start + windowMillis + 1 }
        return nowMillis
    }

    @Synchronized fun snapshot(): Map<Long, Long> = java.util.TreeMap(buckets)
    @Synchronized fun restore(saved: Map<Long, Long>, nowMillis: Long) { buckets.clear(); buckets.putAll(saved.filter { it.value > 0 }); prune(nowMillis) }
}

/** Byte quota for one automatic batch (R-0012): new items stop being started once the batch has fetched the quota. */
class BatchQuota(val limitBytes: Long) {
    private var used = 0L
    @Synchronized fun record(bytes: Long) { if (bytes > 0) used += bytes }
    @Synchronized fun used(): Long = used
    @Synchronized fun mayStartNext(): Boolean = limitBytes <= 0 || used < limitBytes
    /** Would starting an item of [sizeBytes] pass the quota? Unknown sizes are allowed while any quota is left. */
    @Synchronized fun fits(sizeBytes: Long?): Boolean = limitBytes <= 0 || (if (sizeBytes == null) used < limitBytes else used + sizeBytes <= limitBytes)
}

/** Abort rule on maximum file size (R-0025), applied when the size becomes known and again while bytes arrive. */
object MaxSizeRule {
    enum class Verdict { CONTINUE, ABORT_DECLARED_TOO_LARGE, ABORT_RECEIVED_TOO_MUCH }
    fun check(maxBytes: Long?, declaredBytes: Long?, receivedBytes: Long): Verdict = when {
        maxBytes == null || maxBytes <= 0 -> Verdict.CONTINUE
        declaredBytes != null && declaredBytes > maxBytes -> Verdict.ABORT_DECLARED_TOO_LARGE
        receivedBytes > maxBytes -> Verdict.ABORT_RECEIVED_TOO_MUCH
        else -> Verdict.CONTINUE
    }
}

/** Queue pacing rules that are pure arithmetic (S-0036 fixed wait, R-0024 start-rate limit, S-0032 reverse order, A-0548 stop mark, A-0535 retry limit, B-0639 restart failed). */
object QueueRules {
    /** Earliest start of the next item after one finished at [lastFinishedMillis]. */
    fun nextStartAfterWait(lastFinishedMillis: Long, waitMillis: Long, nowMillis: Long): Long = maxOf(nowMillis, lastFinishedMillis + waitMillis.coerceAtLeast(0))

    /** At most [maxStarts] starts per [perMillis]: when may the next transfer start, given recent start times? */
    fun nextStartByRate(recentStartsMillis: List<Long>, maxStarts: Int, perMillis: Long, nowMillis: Long): Long {
        if (maxStarts <= 0 || perMillis <= 0) return nowMillis
        val inWindow = recentStartsMillis.filter { it > nowMillis - perMillis }.sorted()
        return if (inWindow.size < maxStarts) nowMillis else inWindow[inWindow.size - maxStarts] + perMillis
    }

    fun order(ids: List<Long>, reverse: Boolean): List<Long> = if (reverse) ids.asReversed() else ids

    /** Items that may still start when a stop mark sits after [stopAfterId]: everything up to and including it. */
    fun beforeStopMark(orderedIds: List<Long>, stopAfterId: Long?): List<Long> {
        if (stopAfterId == null) return orderedIds
        val i = orderedIds.indexOf(stopAfterId)
        return if (i < 0) orderedIds else orderedIds.subList(0, i + 1)
    }

    data class RestartPolicy(val enabled: Boolean = false, val waitMinutes: Int = 10, val maxRestarts: Int = 3, val onlyTransient: Boolean = true)

    /** Restart failed downloads automatically (B-0639). Permanent failures (gone, checksum, no space, cancelled) are never looped. */
    fun restartAt(policy: RestartPolicy, failureKind: String, failedAtMillis: Long, restartsSoFar: Int): Long? {
        if (!policy.enabled || restartsSoFar >= policy.maxRestarts) return null
        val transient = failureKind in setOf("NETWORK", "HTTP", "UNKNOWN", "PROXY_FAILED_CLOSED", "LINK_EXPIRED").minus(if (policy.onlyTransient) setOf("LINK_EXPIRED") else emptySet())
        return if (transient) failedAtMillis + policy.waitMinutes.coerceAtLeast(1) * 60_000L else null
    }

    fun retriesLeft(perFileLimit: Int, used: Int): Int = if (perFileLimit <= 0) Int.MAX_VALUE else (perFileLimit - used).coerceAtLeast(0)
}
