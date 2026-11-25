package com.powerfast.links

import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.Urls
import java.util.concurrent.Callable
import java.util.concurrent.Executors

enum class LinkStatus(val colour: String) {
    /** Colour classes for the checker list (B-0732): green / red / amber / grey. */
    ONLINE("green"), OFFLINE("red"), TEMPORARILY_UNAVAILABLE("amber"), NEEDS_LOGIN("amber"), WEB_PAGE("amber"), EXPIRED("red"), UNSUPPORTED("grey"), UNKNOWN("grey")
}

data class LinkCheck(
    val url: String,
    val status: LinkStatus,
    val httpCode: Int? = null,
    val sizeBytes: Long? = null,
    val fileName: String? = null,
    val contentType: String? = null,
    val resumable: Boolean? = null,
    val finalUrl: String? = null,
    val detail: String? = null,
    /** Set when a recovery step found a working address (B-0734). */
    val recoveredUrl: String? = null,
)

/**
 * Link checker before download (A-0139) and bulk online-status check (B-0731). A check is a HEAD request,
 * or a 1-byte ranged GET when the server refuses HEAD. No file data is fetched.
 */
class LinkChecker(private val http: HttpClient, private val now: () -> Long = System::currentTimeMillis) {

    fun check(url: String, headers: Map<String, String> = emptyMap(), expectFile: Boolean = true): LinkCheck {
        if (!Urls.isHttp(url)) return LinkCheck(url, LinkStatus.UNSUPPORTED, detail = "only http and https links can be checked")
        SignedUrls.inspect(url)?.let { if (it.isExpired(now())) return LinkCheck(url, LinkStatus.EXPIRED, detail = "the signed link has expired") }
        return try {
            var r = probe(url, "HEAD", headers)
            if (r.httpCode in setOf(400, 403, 405, 501) || (r.httpCode == 200 && r.sizeBytes == null && r.contentType == null)) {
                val g = probe(url, "GET", headers + ("Range" to "bytes=0-0"))
                if (g.httpCode != null && (g.httpCode < 400 || r.httpCode == 405 || r.httpCode == 501)) r = g
            }
            if (expectFile && r.status == LinkStatus.ONLINE && r.contentType?.lowercase()?.startsWith("text/html") == true && r.fileName?.contains('.') != true) {
                r.copy(status = LinkStatus.WEB_PAGE, detail = "the address answers with a web page, not a file")
            } else r
        } catch (e: java.io.IOException) {
            LinkCheck(url, LinkStatus.UNKNOWN, detail = e.javaClass.simpleName)
        }
    }

    private fun probe(url: String, method: String, headers: Map<String, String>): LinkCheck = http.execute(HttpRequest(url, method, headers)).use { r ->
        val code = r.code
        val status = when {
            code in 200..299 -> LinkStatus.ONLINE
            code == 404 || code == 410 || code == 451 -> LinkStatus.OFFLINE
            code == 401 || code == 407 -> LinkStatus.NEEDS_LOGIN
            code == 403 -> LinkStatus.NEEDS_LOGIN
            code == 429 || code in 500..599 || code == 408 -> LinkStatus.TEMPORARILY_UNAVAILABLE
            else -> LinkStatus.UNKNOWN
        }
        val range = r.header("Content-Range")
        val size = range?.substringAfterLast('/')?.toLongOrNull() ?: if (code == 206) null else r.header("Content-Length")?.toLongOrNull()
        val name = contentDispositionName(r.header("Content-Disposition")) ?: Urls.fileName(r.finalUrl)
        LinkCheck(url, status, code, size, name, r.header("Content-Type")?.substringBefore(';')?.trim(), code == 206 || r.header("Accept-Ranges")?.contains("bytes", true) == true,
            r.finalUrl.takeIf { it != url }, if (status == LinkStatus.ONLINE) null else "HTTP $code")
    }

    /** Bulk check on a small pool; results keep the input order. Duplicate URLs are checked once. */
    fun checkAll(urls: List<String>, parallel: Int = 4, headers: Map<String, String> = emptyMap(), onResult: (LinkCheck) -> Unit = {}): List<LinkCheck> {
        val unique = urls.distinct()
        val pool = Executors.newFixedThreadPool(parallel.coerceIn(1, 16)) { r -> Thread(r, "pf-linkcheck").apply { isDaemon = true } }
        try {
            val futures = unique.associateWith { u -> pool.submit(Callable { check(u, headers).also(onResult) }) }
            val done = futures.mapValues { it.value.get() }
            return urls.map { done.getValue(it) }
        } finally {
            pool.shutdownNow()
        }
    }

    /**
     * Broken-link recovery (B-0734): for an OFFLINE / UNKNOWN link, try in order the given mirrors, the
     * https form of an http link, and the address without tracking fragments. Returns the original
     * result with [LinkCheck.recoveredUrl] set when one works.
     */
    fun recover(broken: LinkCheck, mirrors: List<String> = emptyList()): LinkCheck {
        if (broken.status == LinkStatus.ONLINE) return broken
        val candidates = LinkedHashSet<String>()
        candidates += mirrors
        if (broken.url.startsWith("http://", true)) candidates += "https://" + broken.url.substring(7)
        if (broken.url.contains('#')) candidates += broken.url.substringBefore('#')
        candidates.remove(broken.url)
        for (c in candidates) {
            val r = check(c)
            if (r.status == LinkStatus.ONLINE) return broken.copy(recoveredUrl = c, sizeBytes = r.sizeBytes, fileName = r.fileName ?: broken.fileName)
        }
        return broken
    }

    data class Summary(val online: Int, val offline: Int, val other: Int, val totalBytes: Long, val unknownSizes: Int)

    companion object {
        fun summarize(results: List<LinkCheck>): Summary = Summary(
            results.count { it.status == LinkStatus.ONLINE }, results.count { it.status == LinkStatus.OFFLINE || it.status == LinkStatus.EXPIRED },
            results.count { it.status !in setOf(LinkStatus.ONLINE, LinkStatus.OFFLINE, LinkStatus.EXPIRED) },
            results.filter { it.status == LinkStatus.ONLINE }.sumOf { it.sizeBytes ?: 0 }, results.count { it.status == LinkStatus.ONLINE && it.sizeBytes == null })

        private val CD_STAR = Regex("filename\\*\\s*=\\s*([^']*)'[^']*'([^;]+)", RegexOption.IGNORE_CASE)
        private val CD_PLAIN = Regex("filename\\s*=\\s*(\"([^\"]*)\"|[^;]+)", RegexOption.IGNORE_CASE)

        fun contentDispositionName(header: String?): String? {
            if (header == null) return null
            CD_STAR.find(header)?.let { m ->
                val cs = try { charset(m.groupValues[1].ifEmpty { "UTF-8" }) } catch (_: Exception) { Charsets.UTF_8 }
                return cleanName(decodePercent(m.groupValues[2].trim(), cs))
            }
            CD_PLAIN.find(header)?.let { m -> return cleanName(m.groupValues[2].ifEmpty { m.groupValues[1].trim().trim('"') }) }
            return null
        }

        private fun decodePercent(s: String, cs: java.nio.charset.Charset): String = try { java.net.URLDecoder.decode(s.replace("+", "%2B"), cs.name()) } catch (_: Exception) { s }

        /** A server-supplied name is only a name: any folder part is dropped. */
        private fun cleanName(n: String): String? = n.replace('\\', '/').substringAfterLast('/').trim().takeIf { it.isNotEmpty() && it != "." && it != ".." }
    }
}
