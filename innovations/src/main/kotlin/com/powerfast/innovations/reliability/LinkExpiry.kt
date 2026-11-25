package com.powerfast.innovations.reliability

import java.net.URLDecoder
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Base64

/**
 * N-001 / FR-317 — link-expiry clock and expiry-aware queue. Reads an expiry only when it is VISIBLE in the
 * URL or the response headers; otherwise the answer is [Expiry.Unknown] ("expiry unknown", never guessed).
 */
sealed class Expiry {
    /** [exact] is false when the value is an estimate (for example a cache header rather than a signature). */
    data class Known(val atEpochSeconds: Long, val source: String, val exact: Boolean) : Expiry()
    object Unknown : Expiry()
}

object LinkExpiry {
    private val ABS_PARAMS = setOf("expires", "expire", "exp", "e", "expiry", "expiration", "expires_at", "validto", "se", "x-expires", "token_expires", "oe", "deadline", "ttl_until")
    private const val MIN_EPOCH = 946_684_800L      // 2000-01-01: smaller numbers are not dates
    private const val MAX_EPOCH = 4_102_444_800L    // 2100-01-01

    fun fromUrl(url: String): Expiry {
        val q = url.substringAfter('?', "").substringBefore('#')
        if (q.isEmpty()) return Expiry.Unknown
        val p = LinkedHashMap<String, String>()
        for (kv in q.split('&')) { val k = kv.substringBefore('='); if (k.isNotEmpty()) p[k.lowercase()] = runCatching { URLDecoder.decode(kv.substringAfter('=', ""), "UTF-8") }.getOrDefault("") }
        // AWS SigV4 / Google V4: signing date + lifetime in seconds.
        for ((d, e) in listOf("x-amz-date" to "x-amz-expires", "x-goog-date" to "x-goog-expires")) {
            val date = p[d]; val secs = p[e]?.toLongOrNull()
            if (date != null && secs != null) parseBasicIso(date)?.let { return Expiry.Known(it + secs, e, true) }
        }
        for ((k, v) in p) {
            if (k !in ABS_PARAMS) continue
            epoch(v)?.let { return Expiry.Known(it, k, true) }
            if (k == "oe") v.toLongOrNull(16)?.takeIf { it in MIN_EPOCH..MAX_EPOCH }?.let { return Expiry.Known(it, k, true) } // hex epoch
            parseIso(v)?.let { return Expiry.Known(it, k, true) }
        }
        // A JWT carried in the query (dated token): read the unverified "exp" claim only as a clock.
        for ((k, v) in p) jwtExp(v)?.let { return Expiry.Known(it, "$k(jwt exp)", true) }
        return Expiry.Unknown
    }

    /** [headers] are response headers; names are matched case-insensitively. */
    fun fromHeaders(headers: Map<String, String>, nowEpochSeconds: Long): Expiry {
        val h = headers.mapKeys { it.key.lowercase() }
        h["x-amz-expiration"]?.let { v -> Regex("expiry-date=\"([^\"]+)\"").find(v)?.let { m -> parseHttpDate(m.groupValues[1])?.let { return Expiry.Known(it, "x-amz-expiration", true) } } }
        h["x-link-expires"]?.let { v -> (epoch(v) ?: parseHttpDate(v))?.let { return Expiry.Known(it, "x-link-expires", true) } }
        // Cache headers say when the response goes stale, not when the link dies: estimate only.
        h["expires"]?.let { v -> parseHttpDate(v)?.takeIf { it > nowEpochSeconds }?.let { return Expiry.Known(it, "expires header", false) } }
        return Expiry.Unknown
    }

    fun of(url: String, headers: Map<String, String>, nowEpochSeconds: Long): Expiry =
        fromUrl(url).let { if (it is Expiry.Known) it else fromHeaders(headers, nowEpochSeconds) }

    private fun epoch(v: String): Long? {
        val n = v.toLongOrNull() ?: return null
        return when { n in MIN_EPOCH..MAX_EPOCH -> n; n / 1000 in MIN_EPOCH..MAX_EPOCH -> n / 1000; else -> null }
    }
    private fun parseBasicIso(v: String): Long? = runCatching { LocalDateTime.parse(v, DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")).toEpochSecond(ZoneOffset.UTC) }.getOrNull()
    private fun parseIso(v: String): Long? = runCatching { Instant.parse(v).epochSecond }.getOrNull()
    private fun parseHttpDate(v: String): Long? = runCatching { ZonedDateTime.parse(v.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toEpochSecond() }.getOrNull()
    private fun jwtExp(v: String): Long? {
        val parts = v.split('.'); if (parts.size != 3 || parts[1].length < 8) return null
        val body = runCatching { String(Base64.getUrlDecoder().decode(parts[1]), Charsets.UTF_8) }.getOrNull() ?: return null
        return Regex("\"exp\"\\s*:\\s*(\\d{9,13})").find(body)?.groupValues?.get(1)?.let { epoch(it) }
    }

    data class Task(val id: Long, val remainingBytes: Long?, val expiry: Expiry, val queuePosition: Int)
    enum class Verdict { FITS, WILL_EXPIRE_FIRST, ALREADY_EXPIRED, EXPIRY_UNKNOWN, SIZE_OR_SPEED_UNKNOWN }
    data class Countdown(val secondsLeft: Long?, val verdict: Verdict, val estimate: Boolean, val shortfallSeconds: Long = 0)

    /** Countdown and the "will it finish before the link dies at this speed?" warning. */
    fun countdown(t: Task, bytesPerSecond: Long, nowEpochSeconds: Long): Countdown {
        val e = t.expiry as? Expiry.Known ?: return Countdown(null, Verdict.EXPIRY_UNKNOWN, false)
        val left = e.atEpochSeconds - nowEpochSeconds
        if (left <= 0) return Countdown(0, Verdict.ALREADY_EXPIRED, !e.exact)
        if (t.remainingBytes == null || bytesPerSecond <= 0) return Countdown(left, Verdict.SIZE_OR_SPEED_UNKNOWN, !e.exact)
        val need = (t.remainingBytes + bytesPerSecond - 1) / bytesPerSecond
        return if (need <= left) Countdown(left, Verdict.FITS, !e.exact) else Countdown(left, Verdict.WILL_EXPIRE_FIRST, !e.exact, need - left)
    }

    /** Soonest-expiring first; tasks without a visible expiry keep their queue order after the dated ones. */
    fun order(tasks: List<Task>): List<Task> = tasks.sortedWith(
        compareBy<Task> { (it.expiry as? Expiry.Known)?.atEpochSeconds ?: Long.MAX_VALUE }.thenBy { it.queuePosition })
}
