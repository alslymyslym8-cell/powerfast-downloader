package com.powerfast.sources

import com.powerfast.discovery.util.Json
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.SourceException

/** A file a source offers, with what is needed to download and verify it. */
data class SourceFile(
    val name: String,
    val url: String,
    val sizeBytes: Long? = null,
    /** algorithm → lower-case hex digest, as published by the source. */
    val hashes: Map<String, String> = emptyMap(),
    val mimeType: String? = null,
    /** Other servers holding the same file (R-0077). */
    val mirrors: List<String> = emptyList(),
    /** Headers the download needs (the user's own token). Not printed. */
    val headers: Map<String, String> = emptyMap(),
    val note: String? = null,
) {
    override fun toString(): String = "SourceFile($name, $sizeBytes bytes, hashes=${hashes.keys})"
}

data class SourceRecord(val id: String, val title: String?, val authors: List<String> = emptyList(), val published: String? = null, val summary: String? = null,
    val pageUrl: String? = null, val license: String? = null, val files: List<SourceFile> = emptyList(), val doi: String? = null)

/** Keeps a minimum gap between requests to one service (arXiv asks for 3 s; R-0065). */
class Pacer(private val minGapMillis: Long, private val clock: () -> Long = System::currentTimeMillis, private val sleep: (Long) -> Unit = { Thread.sleep(it) }) {
    private var last = Long.MIN_VALUE / 2
    @Synchronized fun pace() {
        val wait = last + minGapMillis - clock()
        if (wait > 0) sleep(wait)
        last = clock()
    }
}

abstract class SourceClient(protected val http: HttpFetcher, protected val userAgent: String = "PowerFastDownloader/1 (generic client)") {
    protected fun get(url: String, headers: Map<String, String> = emptyMap()): HttpResponse {
        val r = http.fetch(HttpRequest.get(url, mapOf("User-Agent" to userAgent) + headers))
        if (r.isSuccess) return r
        val retry = r.header("retry-after")?.toLongOrNull() ?: r.header("x-ratelimit-reset")?.toLongOrNull()?.let { reset -> (reset - System.currentTimeMillis() / 1000).coerceIn(1, 3600) }
        throw when (r.status) {
            401 -> SourceException("auth-required", "the service asks for the user's own token")
            403 -> if (r.header("x-ratelimit-remaining") == "0") SourceException("rate-limited", "rate limit reached", retry ?: 60) else SourceException("forbidden", "access was refused")
            404 -> SourceException("not-found", "not found")
            429 -> SourceException("rate-limited", "the service asks to slow down", retry ?: 60)
            in 500..599 -> SourceException("server-error", "the service answered HTTP ${r.status}", retry)
            else -> SourceException("http-${r.status}", "the service answered HTTP ${r.status}")
        }
    }

    protected fun jsonObject(r: HttpResponse): Map<*, *> = try { Json.parse(r.text()) as? Map<*, *> } catch (e: Exception) { null } ?: throw SourceException("bad-answer", "the answer is not a JSON object")
    protected fun jsonAny(r: HttpResponse): Any? = try { Json.parse(r.text()) } catch (e: Exception) { throw SourceException("bad-answer", "the answer is not JSON") }
}

internal fun Any?.str(): String? = (this as? String)?.trim()?.takeIf { it.isNotEmpty() }
internal fun Any?.long(): Long? = when (this) { is Number -> toLong(); is String -> toLongOrNull(); else -> null }
internal fun Any?.list(): List<Any?> = this as? List<*> ?: emptyList<Any?>()
internal fun Any?.obj(): Map<*, *>? = this as? Map<*, *>

/** Safe id segment for URLs built from user input. */
internal fun requireSegment(s: String, what: String): String {
    if (s.isEmpty() || s.length > 200 || !s.all { it.isLetterOrDigit() || it in "-_.~" } || s == "." || s == "..") throw SourceException("bad-id", "not a valid $what")
    return s
}
