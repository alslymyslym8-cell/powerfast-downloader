package com.powerfast.core.unique

import com.powerfast.core.util.Json
import com.powerfast.core.util.Redactor
import java.net.URI
import java.net.URLEncoder

/**
 * G02 / R13: a copy of a file whose link is dead, from the Internet Archive's public Wayback Machine. The lookup sends
 * the link to archive.org, so it runs only when the user asks for it, and never for links that carry a login or token.
 */
object DeadLinkRescue {
    enum class Refusal { NOT_HTTP, PRIVATE_LINK, LOCAL_ADDRESS }

    data class Copy(val url: String, val timestamp: String) {
        /** "2024-05-31". */
        val date: String get() = "${timestamp.substring(0, 4)}-${timestamp.substring(4, 6)}-${timestamp.substring(6, 8)}"
    }

    /** Null = the link may be looked up. */
    fun refusal(url: String): Refusal? {
        val u = try {
            URI(url.trim())
        } catch (e: java.net.URISyntaxException) {
            return Refusal.NOT_HTTP
        }
        val scheme = u.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return Refusal.NOT_HTTP
        val host = u.host?.lowercase() ?: return Refusal.NOT_HTTP
        if (u.userInfo != null || Redactor.redact(url) != url) return Refusal.PRIVATE_LINK
        return if (isLocal(host)) Refusal.LOCAL_ADDRESS else null
    }

    private fun isLocal(host: String): Boolean {
        if (host == "localhost" || host.endsWith(".local") || host.endsWith(".lan") || host.endsWith(".internal") || '.' !in host) return true
        if (host.startsWith("[")) return true
        val p = host.split('.').map { it.toIntOrNull() ?: return false }
        if (p.size != 4) return false
        return p[0] == 10 || p[0] == 127 || p[0] == 0 || (p[0] == 172 && p[1] in 16..31) || (p[0] == 192 && p[1] == 168) ||
            (p[0] == 169 && p[1] == 254) || (p[0] == 100 && p[1] in 64..127)
    }

    /** Successful captures only, newest first. */
    fun lookupUrl(url: String): String =
        "https://web.archive.org/cdx/search/cdx?output=json&fl=timestamp,original,mimetype,length&filter=statuscode:200&limit=-20&url=" +
            URLEncoder.encode(url.trim().substringBefore('#'), "UTF-8")

    /**
     * Copies from the archive's answer, newest first. Web pages are left out when the lost file was not a page:
     * sites often answer a dead download link with an HTML page, and the archive keeps those too.
     */
    fun parse(json: String, expectsPage: Boolean): List<Copy> {
        val rows = try {
            Json.parse(json) as? List<*>
        } catch (e: Json.ParseException) {
            null
        } ?: return emptyList()
        return rows.drop(1).mapNotNull { r ->
            val f = r as? List<*> ?: return@mapNotNull null
            val ts = f.getOrNull(0) as? String ?: return@mapNotNull null
            val original = f.getOrNull(1) as? String ?: return@mapNotNull null
            val mime = (f.getOrNull(2) as? String).orEmpty().lowercase()
            if (ts.length != 14 || ts.any { !it.isDigit() } || !original.startsWith("http")) return@mapNotNull null
            if (!expectsPage && mime.contains("html")) return@mapNotNull null
            // "id_" returns the stored bytes unchanged, without the archive's toolbar.
            Copy("https://web.archive.org/web/${ts}id_/$original", ts)
        }.sortedByDescending { it.timestamp }.distinctBy { it.timestamp }
    }
}

/** X06: is the file behind a finished download still the one that was downloaded? */
object SyncCheck {
    enum class Result { SAME, CHANGED, GONE, UNKNOWN }

    fun decide(oldValidator: String?, oldSize: Long?, code: Int, validator: String?, size: Long?, htmlInsteadOfFile: Boolean = false): Result {
        if (code == 404 || code == 410) return Result.GONE
        if (code !in 200..299 || htmlInsteadOfFile) return Result.UNKNOWN
        val newSize = size?.takeIf { it > 0 }
        if (oldValidator != null && validator != null) {
            if (oldValidator == validator) return Result.SAME
            // An ETag compared with a date says nothing: the server changed the kind of validator it sends.
            val sameKind = ('"' in oldValidator) == ('"' in validator)
            if (sameKind) return Result.CHANGED
        }
        if (oldSize != null && oldSize > 0 && newSize != null) return if (oldSize == newSize) Result.UNKNOWN else Result.CHANGED
        return Result.UNKNOWN
    }

    /** When the next automatic check is due; a file that stays the same is asked about less and less often. */
    fun nextCheckAt(lastCheckAt: Long, unchangedInARow: Int): Long =
        lastCheckAt + DAY_MS * (1L shl unchangedInARow.coerceIn(0, 4)).coerceAtMost(14)

    const val DAY_MS = 24 * 3_600_000L
}
