package com.powerfast.links

import com.powerfast.r3.common.Urls
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/**
 * A URL that carries its own expiry (R-0053 S3 presigned, R-0055 GCS V4 signed, R-0056 Azure SAS, CloudFront,
 * generic `expires=`). Nothing is re-signed or guessed: the app only reads the times to plan around them.
 */
data class SignedUrlInfo(
    val kind: Kind,
    val startsAtMillis: Long?,
    val expiresAtMillis: Long?,
    /** Azure SAS `sp` permissions (e.g. "r"); null for other kinds. */
    val permissions: String? = null,
) {
    enum class Kind { S3_PRESIGNED_V4, S3_PRESIGNED_V2, GCS_V4, AZURE_SAS, CLOUDFRONT, GENERIC_EXPIRES }

    fun isExpired(nowMillis: Long): Boolean = expiresAtMillis != null && nowMillis >= expiresAtMillis
    fun notYetValid(nowMillis: Long): Boolean = startsAtMillis != null && nowMillis < startsAtMillis
    fun remainingMillis(nowMillis: Long): Long? = expiresAtMillis?.let { it - nowMillis }
}

object SignedUrls {
    private val BASIC = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")

    private fun basicTime(s: String): Long? = try { LocalDateTime.parse(s, BASIC).toInstant(ZoneOffset.UTC).toEpochMilli() } catch (_: Exception) { null }

    private fun isoTime(s: String): Long? = try { Instant.parse(s).toEpochMilli() } catch (_: Exception) {
        try { OffsetDateTime.parse(s).toInstant().toEpochMilli() } catch (_: Exception) {
            try { java.time.LocalDate.parse(s).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli() } catch (_: Exception) { null }
        }
    }

    private fun epoch(s: String): Long? {
        val v = s.toLongOrNull() ?: return null
        return when {
            v in 1_000_000_000L..9_999_999_999L -> v * 1000
            v in 1_000_000_000_000L..9_999_999_999_999L -> v
            else -> null
        }
    }

    fun inspect(url: String): SignedUrlInfo? {
        val q = HashMap<String, String>()
        for ((k, v) in Urls.query(url)) q.putIfAbsent(k.lowercase(), v)
        if (q.isEmpty()) return null
        q["x-amz-signature"]?.let {
            val start = q["x-amz-date"]?.let { d -> basicTime(d) }
            val secs = q["x-amz-expires"]?.toLongOrNull()
            return SignedUrlInfo(SignedUrlInfo.Kind.S3_PRESIGNED_V4, start, if (start != null && secs != null) start + secs * 1000 else null)
        }
        q["x-goog-signature"]?.let {
            val start = q["x-goog-date"]?.let { d -> basicTime(d) }
            val secs = q["x-goog-expires"]?.toLongOrNull()
            return SignedUrlInfo(SignedUrlInfo.Kind.GCS_V4, start, if (start != null && secs != null) start + secs * 1000 else null)
        }
        if (q.containsKey("sig") && q.containsKey("se") && q.containsKey("sv")) {
            return SignedUrlInfo(SignedUrlInfo.Kind.AZURE_SAS, q["st"]?.let { isoTime(it) }, isoTime(q["se"]!!), q["sp"])
        }
        if (q.containsKey("key-pair-id") && q.containsKey("signature")) {
            return SignedUrlInfo(SignedUrlInfo.Kind.CLOUDFRONT, null, q["expires"]?.let { epoch(it) })
        }
        if (q.containsKey("awsaccesskeyid") && q.containsKey("signature")) {
            return SignedUrlInfo(SignedUrlInfo.Kind.S3_PRESIGNED_V2, null, q["expires"]?.let { epoch(it) })
        }
        for (k in listOf("expires", "expire", "exp", "e", "validto", "expiry")) {
            val t = q[k]?.let { epoch(it) }
            if (t != null && (q.keys.any { it in setOf("signature", "sig", "token", "hash", "hmac", "st", "md5", "sign", "key", "policy") } || k != "e")) {
                return SignedUrlInfo(SignedUrlInfo.Kind.GENERIC_EXPIRES, null, t)
            }
        }
        return null
    }

    enum class Advice { OK, START_NOW, WILL_NOT_FINISH, EXPIRED, NOT_YET_VALID }

    /**
     * Planning around the expiry: a link that expires before the transfer can finish at [bytesPerSecond]
     * is flagged so the user can raise its priority or fetch a fresh link (the app never forges one).
     * Servers check the signature when a request starts, so each new range request must begin before expiry.
     */
    fun advise(info: SignedUrlInfo, nowMillis: Long, remainingBytes: Long?, bytesPerSecond: Long, soonMillis: Long = 15 * 60_000L): Advice {
        if (info.notYetValid(nowMillis)) return Advice.NOT_YET_VALID
        val left = info.remainingMillis(nowMillis) ?: return Advice.OK
        if (left <= 0) return Advice.EXPIRED
        if (remainingBytes != null && bytesPerSecond > 0 && remainingBytes / bytesPerSecond * 1000 > left) return Advice.WILL_NOT_FINISH
        return if (left < soonMillis) Advice.START_NOW else Advice.OK
    }
}
