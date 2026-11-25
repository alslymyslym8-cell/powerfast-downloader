package com.powerfast.core.r2.http

import java.net.URI
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** HTTP-date helpers (RFC 9110 §5.6.7). */
object HttpDates {
    private val FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US).withZone(ZoneOffset.UTC)

    fun parseMillis(value: String?): Long? {
        if (value.isNullOrBlank()) return null
        return try {
            ZonedDateTime.parse(value.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli()
        } catch (_: java.time.format.DateTimeParseException) {
            null
        }
    }

    fun format(epochMillis: Long): String = FMT.format(java.time.Instant.ofEpochMilli(epochMillis))
}

/**
 * Request-header policy for R2a rows: S-0002 identity encoding, A-0155 no-cache, A-0057 conditional GET,
 * A-0273 Referer, FDM-0197 default User-Agent, A-0154 content decoding. User headers always win, except that
 * a ranged request is never sent with a compressed Accept-Encoding (byte offsets must match the file).
 */
object RequestHeaders {
    /** FDM-0197: the default User-Agent imitates Chrome on Android (no device model, no app name: less fingerprint). */
    const val CHROME_ANDROID_UA =
        "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

    enum class Decoding {
        /** Ask for the stored bytes (default for file downloads). */
        IDENTITY,
        /** Allow gzip / deflate / br for text-like pages that are saved decoded (never with ranges). */
        COMPRESSED,
    }

    data class Options(
        val userAgent: String? = null,
        val referer: String? = null,
        val noCache: Boolean = false,
        val decoding: Decoding = Decoding.IDENTITY,
        /** A-0057: only fetch when newer than this local time (epoch ms). */
        val ifModifiedSinceMillis: Long? = null,
        val ifNoneMatch: String? = null,
        val brotliAvailable: Boolean = false,
    )

    fun build(o: Options, ranged: Boolean, userHeaders: Map<String, String> = emptyMap()): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        out["User-Agent"] = o.userAgent?.takeIf { it.isNotBlank() } ?: CHROME_ANDROID_UA
        o.referer?.takeIf { it.isNotBlank() }?.let { out["Referer"] = it }
        out["Accept-Encoding"] = if (ranged || o.decoding == Decoding.IDENTITY) "identity" else if (o.brotliAvailable) "gzip, deflate, br" else "gzip, deflate"
        if (o.noCache) {
            out["Cache-Control"] = "no-cache"
            out["Pragma"] = "no-cache"
        }
        if (!ranged) {
            o.ifModifiedSinceMillis?.let { out["If-Modified-Since"] = HttpDates.format(it) }
            o.ifNoneMatch?.takeIf { it.isNotBlank() }?.let { out["If-None-Match"] = it }
        }
        for ((k, v) in userHeaders) {
            if (ranged && k.equals("Accept-Encoding", ignoreCase = true)) continue
            val existing = out.keys.firstOrNull { it.equals(k, ignoreCase = true) }
            if (existing != null) out.remove(existing)
            out[k] = v
        }
        return out
    }

    /** A-0154: how a response body must be decoded before it is written; null = an encoding we cannot decode (the transfer fails cleanly). */
    fun decoder(contentEncoding: String?, brotliAvailable: Boolean): String? {
        val e = contentEncoding?.trim()?.lowercase().orEmpty()
        return when (e) {
            "", "identity" -> "identity"
            "gzip", "x-gzip" -> "gzip"
            "deflate" -> "deflate"
            "br" -> if (brotliAvailable) "br" else null
            else -> null
        }
    }

    /** Wraps [body] for "gzip" or "deflate" (zlib-wrapped, with a raw-deflate fallback decided by the first byte). */
    fun decode(body: java.io.InputStream, decoder: String): java.io.InputStream = when (decoder) {
        "gzip" -> java.util.zip.GZIPInputStream(body)
        "deflate" -> {
            val pb = java.io.PushbackInputStream(body, 1)
            val first = pb.read()
            if (first >= 0) pb.unread(first)
            // A zlib stream starts with CMF whose low nibble is 8 (deflate).
            val zlib = first >= 0 && (first and 0x0f) == 8
            java.util.zip.InflaterInputStream(pb, java.util.zip.Inflater(!zlib))
        }
        "identity" -> body
        else -> throw java.io.IOException("unsupported content encoding: $decoder")
    }
}

/** A-0057 conditional GET and A-0058 "check for update": is the remote file different from what we have? */
object UpdateCheck {
    enum class Result { NOT_MODIFIED, CHANGED, UNKNOWN, GONE }

    data class Known(val etag: String?, val lastModifiedMillis: Long?, val length: Long?)

    /** Evaluates the answer to a conditional or plain probe. */
    fun evaluate(known: Known, code: Int, etag: String?, lastModified: String?, length: Long?): Result {
        if (code == 304) return Result.NOT_MODIFIED
        if (code == 404 || code == 410) return Result.GONE
        if (code !in 200..299) return Result.UNKNOWN
        val strongNew = etag?.takeIf { !it.startsWith("W/") }
        val strongOld = known.etag?.takeIf { !it.startsWith("W/") }
        if (strongNew != null && strongOld != null) return if (strongNew == strongOld) Result.NOT_MODIFIED else Result.CHANGED
        if (known.length != null && length != null && length >= 0 && known.length != length) return Result.CHANGED
        val lm = HttpDates.parseMillis(lastModified)
        if (lm != null && known.lastModifiedMillis != null) return if (lm > known.lastModifiedMillis) Result.CHANGED else Result.NOT_MODIFIED
        if (known.length != null && length != null && known.length == length && lm == null && strongNew == null) return Result.UNKNOWN
        return Result.UNKNOWN
    }

    /** A-0058: what a re-download does with the old file. */
    enum class OnChanged { REPLACE, KEEP_BOTH, ASK }
}

/** A-0036 dry run and A-0037 HEAD for the first request. */
object FirstRequest {
    enum class Method { HEAD, RANGE_GET }

    /** HEAD first only when asked; servers that answer HEAD with 405/501 (or anything but 2xx/3xx) are probed again with a ranged GET. */
    fun method(headFirst: Boolean): Method = if (headFirst) Method.HEAD else Method.RANGE_GET

    fun needsGetFallback(headCode: Int): Boolean = headCode == 405 || headCode == 501 || headCode == 400 || headCode == 403

    data class DryRun(val exists: Boolean, val code: Int, val size: Long?, val resumable: Boolean, val fileName: String?, val message: String)

    /** A-0036: the result of an existence check; nothing is written and no task is created. */
    fun dryRun(code: Int, size: Long?, acceptRanges: Boolean, fileName: String?): DryRun {
        val exists = code in 200..299
        val msg = when {
            exists -> "available"
            code == 401 || code == 407 -> "needs sign-in"
            code == 403 -> "refused"
            code == 404 || code == 410 -> "not found"
            code == 429 || code == 503 -> "server busy"
            else -> "HTTP $code"
        }
        return DryRun(exists, code, size?.takeIf { it >= 0 }, exists && acceptRanges, fileName, msg)
    }
}

/**
 * Redirect rules: R-0015 file name after redirects / from Content-Disposition as explicit options,
 * S-0005 keep temporary redirects (302/307) as the item's URL only when asked, A-0135 expired redirect retry.
 */
object RedirectRules {
    enum class NameSource { CONTENT_DISPOSITION, FINAL_URL, ORIGINAL_URL }

    data class NameOptions(
        /** curl -J / wget --content-disposition. */
        val useContentDisposition: Boolean = true,
        /** wget --trust-server-names: name from the last URL of the redirect chain. */
        val useRedirectedName: Boolean = true,
    )

    fun nameOrder(o: NameOptions): List<NameSource> = buildList {
        if (o.useContentDisposition) add(NameSource.CONTENT_DISPOSITION)
        if (o.useRedirectedName) add(NameSource.FINAL_URL)
        add(NameSource.ORIGINAL_URL)
    }

    /** Last path segment of [url], percent-decoded; null when the path ends in "/" or is empty. */
    fun nameFromUrl(url: String): String? {
        val path = try {
            URI(url.trim()).rawPath
        } catch (_: Exception) {
            null
        } ?: return null
        val seg = path.substringAfterLast('/')
        if (seg.isEmpty()) return null
        return try {
            java.net.URLDecoder.decode(seg.replace("+", "%2B"), "UTF-8")
        } catch (_: Exception) {
            seg
        }.takeIf { it.isNotBlank() }
    }

    fun pickName(o: NameOptions, fromDisposition: String?, originalUrl: String, finalUrl: String?): Pair<String?, NameSource> {
        for (s in nameOrder(o)) {
            val n = when (s) {
                NameSource.CONTENT_DISPOSITION -> fromDisposition?.takeIf { it.isNotBlank() }
                NameSource.FINAL_URL -> finalUrl?.let { nameFromUrl(it) }
                NameSource.ORIGINAL_URL -> nameFromUrl(originalUrl)
            }
            if (n != null) return n to s
        }
        return null to NameSource.ORIGINAL_URL
    }

    data class Hop(val code: Int, val location: String)

    /**
     * S-0005: the URL saved for later resumes. Permanent redirects (301/308) always replace the stored URL.
     * Temporary ones (302/303/307) replace it only when [storeTemporary] is on (they are often short-lived
     * signed links, so the default keeps the original and follows the redirect again on resume).
     */
    fun urlToStore(original: String, hops: List<Hop>, storeTemporary: Boolean): String {
        var stored = original
        var chainPermanent = true
        for (h in hops) {
            val permanent = h.code == 301 || h.code == 308
            if (!permanent) chainPermanent = false
            if (storeTemporary || chainPermanent) stored = h.location
        }
        return stored
    }

    /**
     * A-0135: a 401/403/404/410 on a URL reached through a redirect usually means the signed target expired.
     * Then the engine goes back to the original URL (which redirects to a fresh target) instead of failing.
     */
    fun retryFromOriginal(code: Int, usedUrl: String, originalUrl: String, alreadyRetried: Int, maxRetries: Int = 2): Boolean =
        code in setOf(401, 403, 404, 410) && usedUrl != originalUrl && alreadyRetried < maxRetries
}

/** A-0137 server file time on the local file. */
object ServerTime {
    /** Modification time to set (epoch ms) or null: only a sane Last-Modified (not in the future by more than a day, not before 1980) is used. */
    fun mtime(lastModified: String?, nowMillis: Long, enabled: Boolean = true): Long? {
        if (!enabled) return null
        val t = HttpDates.parseMillis(lastModified) ?: return null
        if (t > nowMillis + 86_400_000L || t < 315_532_800_000L) return null
        return t
    }
}

/** A-0132 block HTML page downloads and TDM-0154 web-page URL choice. */
object HtmlRules {
    enum class Choice { DOWNLOAD_HTML, OPEN_IN_BROWSER, GET_FILES, ASK, BLOCK }

    fun isHtml(contentType: String?, head: ByteArray? = null): Boolean {
        val ct = contentType?.substringBefore(';')?.trim()?.lowercase()
        if (ct == "text/html" || ct == "application/xhtml+xml") return true
        if (ct != null && ct != "application/octet-stream" && ct != "text/plain") return false
        if (head == null || head.isEmpty()) return false
        val s = String(head, 0, minOf(head.size, 512), Charsets.ISO_8859_1).trimStart('﻿', ' ', '\n', '\r', '\t').lowercase()
        return s.startsWith("<!doctype html") || s.startsWith("<html")
    }

    /**
     * What to do with a link that answers with a web page. [expectedFile] = the user or the URL said this is a
     * file (name with a non-HTML extension): then a page is an error page or a login wall and is blocked.
     */
    fun decide(isHtml: Boolean, blockHtml: Boolean, userDefault: Choice, expectedFile: Boolean): Choice = when {
        !isHtml -> Choice.DOWNLOAD_HTML
        expectedFile && blockHtml -> Choice.BLOCK
        blockHtml && userDefault == Choice.DOWNLOAD_HTML -> Choice.ASK
        else -> userDefault
    }

    fun looksLikeFileUrl(url: String): Boolean {
        val n = RedirectRules.nameFromUrl(url)?.lowercase() ?: return false
        val ext = n.substringAfterLast('.', "")
        return ext.isNotEmpty() && ext.length <= 5 && ext !in setOf("html", "htm", "php", "asp", "aspx", "jsp", "xhtml")
    }
}

/**
 * A-0141 distinct error codes: one stable number per outcome for logs, exports and automation
 * (the numbers follow aria2's exit statuses where an equal case exists).
 */
enum class ErrorCode(val code: Int, val text: String) {
    OK(0, "completed"),
    UNKNOWN(1, "unknown error"),
    TIMEOUT(2, "timed out"),
    NOT_FOUND(3, "resource not found"),
    NOT_FOUND_LIMIT(4, "resource not found too many times"),
    TOO_SLOW(5, "aborted: speed too low"),
    NETWORK(6, "network problem"),
    UNFINISHED(7, "stopped with unfinished downloads"),
    RESUME_NOT_SUPPORTED(8, "server does not support resume"),
    NO_SPACE(9, "not enough disk space"),
    PIECE_LENGTH_CHANGED(10, "piece length differs from the control file"),
    DUPLICATE_ACTIVE(11, "the same file is already downloading"),
    FILE_EXISTS(13, "file already exists"),
    RENAME_FAILED(14, "renaming the file failed"),
    OPEN_FAILED(15, "could not open the file"),
    CREATE_FAILED(16, "could not create the file"),
    IO(17, "file I/O error"),
    MKDIR_FAILED(18, "could not create the folder"),
    DNS(19, "name resolution failed"),
    BAD_RESPONSE_HEADER(22, "bad or unexpected response header"),
    TOO_MANY_REDIRECTS(23, "too many redirects"),
    AUTH_FAILED(24, "authorization failed"),
    BAD_URL(28, "bad or unsupported URL"),
    SERVER_BUSY(29, "server overloaded"),
    CHECKSUM(32, "checksum mismatch"),
    // PowerFast additions (≥ 100).
    LINK_EXPIRED(100, "link expired"),
    SIZE_CHANGED(101, "the file changed on the server"),
    PROXY_FAILED_CLOSED(102, "proxy unusable; no direct connection made"),
    CAPTIVE_PORTAL(103, "sign-in page instead of the file"),
    HTML_BLOCKED(104, "web page instead of a file"),
    TIME_LIMIT(105, "download time limit reached"),
    QUOTA(106, "data limit reached"),
    CANCELLED(107, "cancelled by the user"),
    STORAGE_DENIED(108, "no permission for the folder"),
    DEPENDENCY_FAILED(109, "a download this one depends on failed"),
    ;

    companion object {
        fun of(code: Int): ErrorCode = values().firstOrNull { it.code == code } ?: UNKNOWN

        /** Maps the model's FailureKind name (and HTTP status when known) to a code. */
        fun fromFailure(failureKind: String?, httpCode: Int? = null): ErrorCode = when (failureKind) {
            null -> OK
            "NETWORK" -> NETWORK
            "HTTP" -> when (httpCode) {
                404, 410 -> NOT_FOUND
                401, 407 -> AUTH_FAILED
                429, 503 -> SERVER_BUSY
                else -> BAD_RESPONSE_HEADER
            }
            "LINK_EXPIRED" -> LINK_EXPIRED
            "NO_SPACE" -> NO_SPACE
            "STORAGE_DENIED" -> STORAGE_DENIED
            "CHECKSUM_MISMATCH" -> CHECKSUM
            "SIZE_CHANGED" -> SIZE_CHANGED
            "PROXY_FAILED_CLOSED" -> PROXY_FAILED_CLOSED
            "CANCELLED_BY_USER" -> CANCELLED
            "CAPTIVE_PORTAL" -> CAPTIVE_PORTAL
            else -> UNKNOWN
        }
    }
}

/** A-0144 "listen for URL update" and A-0146 change URL / headers / proxy mid-download. */
object LiveSourceChange {
    data class Current(val url: String, val length: Long?, val validator: String?, val committedBytes: Long)

    data class Candidate(val url: String, val code: Int, val length: Long?, val validator: String?, val rangeSupported: Boolean)

    enum class Verdict { ACCEPT_RESUME, ACCEPT_RESTART_NEEDED, REJECT_DIFFERENT_FILE, REJECT_UNREACHABLE }

    /** A new URL is accepted for resume only if it serves the same bytes (never resumed blindly). */
    fun verify(cur: Current, c: Candidate): Verdict {
        if (c.code !in 200..299) return Verdict.REJECT_UNREACHABLE
        if (cur.length != null && c.length != null && cur.length != c.length) return Verdict.REJECT_DIFFERENT_FILE
        if (cur.validator != null && c.validator != null && sameHost(cur.url, c.url) && cur.validator != c.validator) return Verdict.REJECT_DIFFERENT_FILE
        if (cur.committedBytes > 0 && !c.rangeSupported) return Verdict.ACCEPT_RESTART_NEEDED
        return Verdict.ACCEPT_RESUME
    }

    /** A-0144: a URL caught again (browser, clipboard, share) updates a waiting task when it points at the same resource. */
    fun matchesWaitingTask(taskUrl: String, taskName: String?, newUrl: String): Boolean {
        val a = strip(taskUrl)
        val b = strip(newUrl)
        if (a == b) return true
        val an = RedirectRules.nameFromUrl(taskUrl) ?: taskName
        val bn = RedirectRules.nameFromUrl(newUrl)
        return an != null && an == bn && sameSite(taskUrl, newUrl)
    }

    /** Changing headers or proxy needs no verification of bytes, only a checkpoint and reconnect. */
    enum class Apply { RECONNECT_AFTER_CHECKPOINT, NEXT_REQUEST }

    fun applyMode(headersChanged: Boolean, proxyChanged: Boolean): Apply =
        if (proxyChanged) Apply.RECONNECT_AFTER_CHECKPOINT else if (headersChanged) Apply.NEXT_REQUEST else Apply.NEXT_REQUEST

    private fun strip(u: String): String = u.trim().substringBefore('#').substringBefore('?')

    private fun host(u: String): String? = try {
        URI(u.trim()).host?.lowercase()
    } catch (_: Exception) {
        null
    }

    private fun sameHost(a: String, b: String): Boolean = host(a) != null && host(a) == host(b)

    private fun sameSite(a: String, b: String): Boolean {
        val ha = host(a) ?: return false
        val hb = host(b) ?: return false
        fun site(h: String) = h.split('.').takeLast(2).joinToString(".")
        return site(ha) == site(hb)
    }
}

/** R-0052 temporary-credential awareness for signed links: read the expiry from well-known query parameters. */
object SignedLinks {
    data class Info(val provider: String, val expiresAtMillis: Long?)

    private val AMZ_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC)

    fun inspect(url: String): Info? {
        val q = try {
            URI(url.trim()).rawQuery
        } catch (_: Exception) {
            null
        } ?: return null
        val p = HashMap<String, String>()
        for (kv in q.split('&')) {
            val i = kv.indexOf('=')
            if (i > 0) p[kv.substring(0, i).lowercase()] = try {
                java.net.URLDecoder.decode(kv.substring(i + 1), "UTF-8")
            } catch (_: Exception) {
                kv.substring(i + 1)
            }
        }
        fun startPlus(dateKey: String, expKey: String): Long? {
            val d = p[dateKey] ?: return null
            val e = p[expKey]?.toLongOrNull() ?: return null
            return try {
                java.time.Instant.from(AMZ_DATE.parse(d)).toEpochMilli() + e * 1000
            } catch (_: Exception) {
                null
            }
        }
        return when {
            "x-amz-signature" in p || "x-amz-expires" in p -> Info("aws-sigv4", startPlus("x-amz-date", "x-amz-expires"))
            "x-goog-signature" in p || "x-goog-expires" in p -> Info("gcs-v4", startPlus("x-goog-date", "x-goog-expires"))
            "sig" in p && "se" in p -> Info("azure-sas", try {
                java.time.Instant.parse(p.getValue("se")).toEpochMilli()
            } catch (_: Exception) {
                null
            })
            ("signature" in p || "key-pair-id" in p) && "expires" in p -> Info("signed-expires", p.getValue("expires").toLongOrNull()?.let { it * 1000 })
            "hdnts" in p || "hdnea" in p -> Info("akamai-token", Regex("exp=(\\d+)").find(p["hdnts"] ?: p["hdnea"] ?: "")?.groupValues?.get(1)?.toLongOrNull()?.let { it * 1000 })
            "expires" in p && ("token" in p || "sig" in p || "signature" in p || "hash" in p || "md5" in p) -> Info("signed-expires", p.getValue("expires").toLongOrNull()?.let { if (it < 100_000_000_000L) it * 1000 else it })
            else -> null
        }
    }

    enum class Advice { OK, FINISH_SOON, REFRESH_BEFORE_START, EXPIRED }

    /** [etaMillis] = expected remaining transfer time; null = unknown. */
    fun advise(info: Info?, nowMillis: Long, etaMillis: Long?): Advice {
        val exp = info?.expiresAtMillis ?: return Advice.OK
        val left = exp - nowMillis
        return when {
            left <= 0 -> Advice.EXPIRED
            etaMillis != null && etaMillis > left -> Advice.REFRESH_BEFORE_START
            left < 5 * 60_000 -> Advice.FINISH_SOON
            else -> Advice.OK
        }
    }
}
