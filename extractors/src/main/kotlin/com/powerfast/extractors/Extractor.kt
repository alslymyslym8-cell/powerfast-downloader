package com.powerfast.extractors

import com.powerfast.discovery.util.Redactor
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.Urls

/**
 * Gives an extractor the user's own session cookies for one origin (B-0402), only when the user
 * turned that on for the site. Cookies are passed to the fetcher and never stored, logged or dumped.
 */
fun interface CookieSource {
    fun cookieHeaderFor(url: String): String?
}

/** Redacted record of what an extraction requested and received (S-0045 request and page dump). */
class ExtractionDump(private val maxBodyChars: Int = 20_000, private val maxEntries: Int = 50) {
    data class Entry(val method: String, val url: String, val requestHeaders: Map<String, List<String>>, val status: Int, val responseHeaders: Map<String, List<String>>, val bodyExcerpt: String)

    private val list = ArrayList<Entry>()
    @Synchronized fun entries(): List<Entry> = list.toList()

    @Synchronized
    internal fun record(req: HttpRequest, res: HttpResponse) {
        if (list.size >= maxEntries) return
        val type = res.header("content-type") ?: ""
        val textual = type.startsWith("text/") || type.contains("json") || type.contains("xml") || type.contains("mpegurl")
        val body = if (textual) Redactor.freeText(res.text().take(maxBodyChars)) else "(${res.body.size} bytes, $type)"
        list += Entry(req.method, Redactor.url(req.url), Redactor.headers(req.headers.mapValues { listOf(it.value) }), res.status, Redactor.headers(res.headers), body)
    }

    @Synchronized fun toText(): String = list.joinToString("\n\n") { e ->
        "${e.method} ${e.url}\n" + e.requestHeaders.entries.joinToString("\n") { "> ${it.key}: ${it.value.joinToString()}" } +
            "\n< HTTP ${e.status}\n" + e.responseHeaders.entries.joinToString("\n") { "< ${it.key}: ${it.value.joinToString()}" } + "\n\n" + e.bodyExcerpt
    }
}

class ExtractionContext(
    private val http: HttpFetcher,
    /** Free-form extractor arguments "extractorId.key" → value (B-0281). */
    val args: Map<String, String> = emptyMap(),
    private val cookies: CookieSource? = null,
    val dump: ExtractionDump? = null,
    val userAgent: String? = null,
    val acceptLanguage: String? = null,
    private val maxRequests: Int = 20,
) {
    var requestCount = 0
        private set

    fun arg(extractorId: String, key: String): String? = args["$extractorId.$key"]

    /** GET with the request budget, optional per-origin cookies and the diagnostic dump. */
    fun get(url: String, accept: String? = null): HttpResponse {
        if (++requestCount > maxRequests) throw java.io.IOException("extractor request budget exhausted")
        val headers = LinkedHashMap<String, String>()
        accept?.let { headers["Accept"] = it }
        userAgent?.let { headers["User-Agent"] = it }
        acceptLanguage?.let { headers["Accept-Language"] = it }
        cookies?.cookieHeaderFor(url)?.let { headers["Cookie"] = it }
        val req = HttpRequest("GET", url, headers)
        val res = http.fetch(req)
        dump?.record(req, res)
        return res
    }
}

interface Extractor {
    /** Stable id: lower-case letters, digits, dots, dashes. */
    val id: String
    /** True when this extractor wants to look at [url]. Must not do I/O. */
    fun suitable(url: String): Boolean
    /** [page] is the already fetched page, when the caller has it. */
    fun extract(ctx: ExtractionContext, url: String, page: HttpResponse?): Extraction
}

data class ExtractorStatus(val id: String, val enabled: Boolean, val broken: Boolean, val failures: Int, val lastError: String?)

/** What the registry did, extractor by extractor. */
data class ExtractionTrace(val result: Extraction, val tried: List<String>, val usedExtractor: String?)

/**
 * Site extractor framework (B-0273) with a generic fallback chain (B-0274), allow/deny list (S-0044)
 * and a per-extractor "currently broken" flag (S-0046). Specific extractors run before generic ones.
 */
class ExtractorRegistry(private val maxFailures: Int = 3) {
    private class Slot(val extractor: Extractor, val generic: Boolean) { var failures = 0; var lastError: String? = null; var broken = false }

    private val slots = ArrayList<Slot>()
    private val allow = HashSet<String>()
    private val deny = HashSet<String>()

    @Synchronized fun register(e: Extractor, generic: Boolean = false) {
        require(Regex("^[a-z0-9]+(?:[.-][a-z0-9]+)*$").matches(e.id)) { "bad extractor id '${e.id}'" }
        slots.removeAll { it.extractor.id == e.id }
        slots += Slot(e, generic)
    }
    @Synchronized fun unregister(id: String) { slots.removeAll { it.extractor.id == id } }
    @Synchronized fun setAllowList(ids: Collection<String>) { allow.clear(); allow += ids }
    @Synchronized fun setDenyList(ids: Collection<String>) { deny.clear(); deny += ids }
    @Synchronized fun markBroken(id: String, broken: Boolean) { slots.firstOrNull { it.extractor.id == id }?.let { it.broken = broken; if (!broken) it.failures = 0 } }
    @Synchronized fun statuses(): List<ExtractorStatus> = slots.map { ExtractorStatus(it.extractor.id, enabled(it), it.broken, it.failures, it.lastError) }

    private fun enabled(s: Slot) = s.extractor.id !in deny && (allow.isEmpty() || s.extractor.id in allow)

    fun extract(ctx: ExtractionContext, url: String): ExtractionTrace {
        val scheme = Urls.scheme(url)
        if (scheme != "https" && scheme != "http") return ExtractionTrace(Extraction.Failed("bad-url", "only http(s) pages can be analysed", false), emptyList(), null)
        val candidates = synchronized(this) { slots.filter { enabled(it) && !it.broken }.sortedBy { if (it.generic) 1 else 0 } }
            .filter { try { it.extractor.suitable(url) } catch (e: Exception) { false } }
        val tried = ArrayList<String>()
        var page: HttpResponse? = null
        var firstFailure: Extraction.Failed? = null
        for (s in candidates) {
            tried += s.extractor.id
            if (s.generic && page == null) {
                page = try { ctx.get(url, "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8") } catch (e: java.io.IOException) {
                    return ExtractionTrace(Extraction.Failed("network", "the page could not be loaded", true), tried, null)
                }
                refusalFor(page)?.let { return ExtractionTrace(it, tried, null) }
            }
            val r = try { s.extractor.extract(ctx, url, page) } catch (e: java.io.IOException) {
                Extraction.Failed("network", "network error", true)
            } catch (e: Exception) {
                Extraction.Failed("extractor-error", e.javaClass.simpleName, false)
            }
            when (r) {
                is Extraction.NoMatch -> {}
                is Extraction.Failed -> {
                    synchronized(this) {
                        if (!r.temporary) { s.failures++; s.lastError = r.code; if (s.failures >= maxFailures) s.broken = true }
                    }
                    if (firstFailure == null) firstFailure = r
                }
                else -> { synchronized(this) { s.failures = 0 }; return ExtractionTrace(r, tried, s.extractor.id) }
            }
        }
        return ExtractionTrace(firstFailure ?: Extraction.NoMatch, tried, null)
    }

    companion object {
        /** Sign-in walls and blocks are reported as they are; the product does not try to get around them. */
        fun refusalFor(page: HttpResponse): Extraction? = when (page.status) {
            401, 407 -> Extraction.Refused("auth-required", "the site asks for sign-in")
            403 -> Extraction.Refused("forbidden", "the site refused access to this page")
            451 -> Extraction.Refused("unavailable-legal", "the site says this page is unavailable for legal reasons")
            404, 410 -> Extraction.Failed("not-found", "the page does not exist", false)
            429 -> Extraction.Failed("rate-limited", "the site asks to slow down", true)
            in 500..599 -> Extraction.Failed("server-error", "the site answered with an error", true)
            else -> null
        }
    }
}
