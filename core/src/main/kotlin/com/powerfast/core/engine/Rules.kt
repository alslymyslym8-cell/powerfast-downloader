package com.powerfast.core.engine

import com.powerfast.core.util.UrlKey

/**
 * Low-space rule (API §2.2 freeSpace event, ADR-006 SC-6, Directive §9.3): below the threshold a task
 * checkpoints and pauses with reason LOW_SPACE (not FAILED); it resumes when space returns. A hysteresis
 * margin stops pause/resume flapping around the threshold. A negative free value means "unknown" (no pause).
 */
object SpaceRule {
    const val HYSTERESIS = 32L shl 20
    const val NEED_MARGIN = 16L shl 20

    fun shouldPause(freeBytes: Long, thresholdBytes: Long, remainingBytes: Long?): Boolean {
        if (freeBytes < 0) return false
        if (freeBytes < thresholdBytes) return true
        return remainingBytes != null && remainingBytes > 0 && freeBytes - maxOf(thresholdBytes, NEED_MARGIN) < remainingBytes
    }

    fun canResume(freeBytes: Long, thresholdBytes: Long, remainingBytes: Long?): Boolean {
        if (freeBytes < 0) return true
        if (freeBytes < thresholdBytes + HYSTERESIS) return false
        return remainingBytes == null || remainingBytes <= 0 || freeBytes - maxOf(thresholdBytes, NEED_MARGIN) - HYSTERESIS >= remainingBytes
    }
}

/**
 * Per-host limits (A-0513 max simultaneous downloads per host; A-0026/A-0027/C-0338 per-server connection
 * exceptions). A rule pattern "example.com" matches the host and its subdomains; "*.example.com" only subdomains.
 */
object HostLimits {
    data class HostRule(val pattern: String, val maxConnections: Int)

    data class Waiting(val id: Long, val queuePosition: Int, val host: String?)

    fun matches(pattern: String, host: String): Boolean {
        val p = pattern.trim().lowercase().trimEnd('.')
        val h = host.lowercase().trimEnd('.')
        if (p.isEmpty()) return false
        return if (p.startsWith("*.")) h.endsWith(p.substring(1)) else h == p || h.endsWith(".$p")
    }

    /** Connections for one download: the task's request capped by the most specific matching rule. */
    fun connectionsFor(url: String, requested: Int, rules: List<HostRule>): Int {
        val host = UrlKey.host(url) ?: return requested
        val rule = rules.filter { it.maxConnections > 0 && matches(it.pattern, host) }.maxByOrNull { it.pattern.length } ?: return requested
        return minOf(requested, rule.maxConnections).coerceAtLeast(1)
    }

    /**
     * Which waiting tasks start: FIFO by position (as [QueueSelector]), at most [freeSlots], and at most
     * [perHost] running per host (0 = no host limit). [runningByHost] counts tasks already running.
     */
    fun select(waiting: List<Waiting>, runningByHost: Map<String, Int>, freeSlots: Int, perHost: Int): List<Long> {
        if (freeSlots <= 0) return emptyList()
        val counts = HashMap(runningByHost)
        val out = ArrayList<Long>()
        for (w in waiting.sortedWith(compareBy<Waiting>({ it.queuePosition }, { it.id }))) {
            if (out.size >= freeSlots) break
            val h = w.host
            if (perHost > 0 && h != null && (counts[h] ?: 0) >= perHost) continue
            out += w.id
            if (h != null) counts[h] = (counts[h] ?: 0) + 1
        }
        return out
    }
}

/**
 * X-6 / S2 defect 2 (TC-00603, Reliability F-11): on a length or Content-Range total mismatch (or a 200 to an
 * If-Range request) the engine re-probes ONCE. If the server still reports the journal's length and validator
 * the mismatch was a server inconsistency and the transfer resumes; otherwise, or on a second mismatch, the
 * task fails SIZE_CHANGED. Never a retry loop.
 */
object LengthChangeRule {
    enum class Decision { RESUME, FAIL_SIZE_CHANGED, RETRY_PROBE_LATER }

    fun decide(
        knownTotal: Long?,
        knownValidator: String?,
        probeCode: Int?,
        probeTotal: Long?,
        probeValidator: String?,
        alreadyRechecked: Boolean,
    ): Decision {
        if (alreadyRechecked) return Decision.FAIL_SIZE_CHANGED
        if (probeCode == null || probeCode !in 200..299) return Decision.RETRY_PROBE_LATER
        val sameLength = knownTotal != null && knownTotal > 0 && probeTotal == knownTotal
        val sameValidator = knownValidator == null || knownValidator == probeValidator
        return if (sameLength && sameValidator) Decision.RESUME else Decision.FAIL_SIZE_CHANGED
    }
}

/**
 * Captive portal (API §2.1a row 2, X5): the task waits in WAITING_NETWORK (reason CAPTIVE_PORTAL), uses no
 * retry budget, and resumes when the network validates again (NET_CAPABILITY_VALIDATED, a new validation epoch)
 * or, on a network that already reports validated, at a growing re-check time.
 */
object PortalWait {
    const val FIRST_RECHECK_MS = 60_000L
    const val MAX_RECHECK_MS = 30 * 60_000L

    fun recheckDelayMs(attempt: Int): Long {
        val n = attempt.coerceIn(1, 16)
        return minOf(MAX_RECHECK_MS, FIRST_RECHECK_MS shl (n - 1))
    }

    fun canResume(validatedNow: Boolean, epochAtWait: Long, epochNow: Long, nowMillis: Long, recheckAtMillis: Long?): Boolean {
        if (!validatedNow) return false
        if (epochNow > epochAtWait) return true
        return recheckAtMillis != null && nowMillis >= recheckAtMillis
    }
}

/** Estimated network bytes for a user-initiated data transfer job (Android 14+ setEstimatedNetworkBytes). */
object TransferEstimate {
    /** Sum of known remaining bytes; unknown sizes count [unknownGuess]. Never negative. */
    fun remainingBytes(tasks: List<Pair<Long?, Long>>, unknownGuess: Long = 0): Long =
        tasks.sumOf { (total, done) -> if (total == null || total <= 0) unknownGuess else (total - done).coerceAtLeast(0) }
}
