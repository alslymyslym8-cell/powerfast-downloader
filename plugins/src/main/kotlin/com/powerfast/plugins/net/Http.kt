package com.powerfast.plugins.net

import java.net.InetAddress
import java.net.URI

/**
 * The only door to the network for R4 modules (:plugins, :extractors, :cloud, :sources, :recording).
 * The app supplies the implementation (OkHttp through :core, so proxy fail-closed ADR-019 and TLS
 * validation apply); tests supply a fake. Nothing in these modules opens a socket for HTTP itself.
 */
class HttpRequest(
    val method: String,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val body: ByteArray? = null,
) {
    /** Never prints header values or the body: they may carry tokens. */
    override fun toString(): String = "HttpRequest($method ${com.powerfast.discovery.util.Redactor.url(url)}, headers=${headers.keys})"

    companion object {
        fun get(url: String, headers: Map<String, String> = emptyMap()) = HttpRequest("GET", url, headers)
        fun postForm(url: String, form: Map<String, String>, headers: Map<String, String> = emptyMap()) = HttpRequest(
            "POST", url, headers + ("Content-Type" to "application/x-www-form-urlencoded"), Urls.formEncode(form).toByteArray(Charsets.UTF_8),
        )
        fun postJson(url: String, json: String, headers: Map<String, String> = emptyMap()) =
            HttpRequest("POST", url, headers + ("Content-Type" to "application/json"), json.toByteArray(Charsets.UTF_8))
    }
}

class HttpResponse(
    val status: Int,
    headers: Map<String, List<String>> = emptyMap(),
    val body: ByteArray = ByteArray(0),
) {
    val headers: Map<String, List<String>> = headers.entries.associate { it.key.lowercase() to it.value }
    fun header(name: String): String? = headers[name.lowercase()]?.firstOrNull()
    fun text(): String = String(body, Charsets.UTF_8)
    val isSuccess: Boolean get() = status in 200..299
    override fun toString(): String = "HttpResponse($status, ${body.size} bytes)"
}

fun interface HttpFetcher {
    @Throws(java.io.IOException::class)
    fun fetch(request: HttpRequest): HttpResponse
}

/** Error with a stable code the UI can translate; the message never contains secrets. */
class SourceException(val code: String, message: String, val retryAfterSeconds: Long? = null) : Exception(message)

object Urls {
    fun encode(s: String): String = java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20")
    fun decode(s: String): String = try { java.net.URLDecoder.decode(s, "UTF-8") } catch (e: IllegalArgumentException) { s }
    fun formEncode(form: Map<String, String>): String = form.entries.joinToString("&") { encode(it.key) + "=" + encode(it.value) }
    fun withQuery(base: String, params: Map<String, String?>): String {
        val q = params.filterValues { it != null }.entries.joinToString("&") { encode(it.key) + "=" + encode(it.value!!) }
        if (q.isEmpty()) return base
        return base + (if (base.contains('?')) "&" else "?") + q
    }
    fun parseQuery(q: String): Map<String, String> = q.split('&').filter { it.isNotEmpty() }.associate {
        val i = it.indexOf('=')
        if (i < 0) decode(it) to "" else decode(it.substring(0, i)) to decode(it.substring(i + 1))
    }
    /** Resolves [ref] against [base]; null when either is not a valid URI. */
    fun resolve(base: String, ref: String): String? = try {
        val r = ref.trim().replace(" ", "%20")
        // java.net.URI drops the last path segment for a query-only reference; RFC 3986 keeps it.
        if (r.startsWith("?")) { URI(base); base.substringBefore('#').substringBefore('?') + r } else URI(base).resolve(r).toString()
    } catch (e: Exception) { null }
    fun host(url: String): String? = try { URI(url).host?.lowercase() } catch (e: Exception) { null }
    fun scheme(url: String): String? = try { URI(url).scheme?.lowercase() } catch (e: Exception) { null }
}

/**
 * SSRF guard for requests whose target a plug-in, a rule or a remote document chose (webhooks, oEmbed
 * endpoints, catalogue links). It never relaxes TLS; it only refuses targets.
 */
object UrlSafety {
    sealed class Verdict {
        object Allowed : Verdict()
        data class Refused(val reason: String) : Verdict()
    }

    fun check(url: String, allowHttp: Boolean = false, allowLocal: Boolean = false): Verdict {
        val u = try { URI(url) } catch (e: Exception) { return Verdict.Refused("not a valid URL") }
        val scheme = u.scheme?.lowercase() ?: return Verdict.Refused("no scheme")
        if (scheme != "https" && !(scheme == "http" && allowHttp)) return Verdict.Refused("scheme '$scheme' is not allowed")
        if (u.userInfo != null) return Verdict.Refused("credentials in the URL are not allowed")
        val host = u.host?.lowercase()?.trim('[', ']') ?: return Verdict.Refused("no host")
        if (!allowLocal && isLocalHostName(host)) return Verdict.Refused("local or private address")
        return Verdict.Allowed
    }

    fun isLocalHostName(host: String): Boolean {
        val h = host.lowercase().trimEnd('.')
        if (h == "localhost" || h.endsWith(".localhost") || h.endsWith(".local") || h.endsWith(".internal") || h.endsWith(".lan")) return true
        if (looksLikeIpLiteral(h)) {
            val a = try { InetAddress.getByName(h) } catch (e: Exception) { return true }
            return isPrivate(a)
        }
        return false
    }

    /** For the app's DNS hook: refuse a resolved address that is private. */
    fun isPrivate(a: InetAddress): Boolean {
        if (a.isAnyLocalAddress || a.isLoopbackAddress || a.isLinkLocalAddress || a.isSiteLocalAddress || a.isMulticastAddress) return true
        val b = a.address
        if (b.size == 4) {
            val b0 = b[0].toInt() and 0xff
            val b1 = b[1].toInt() and 0xff
            if (b0 == 100 && b1 in 64..127) return true // CGNAT 100.64/10
            if (b0 == 0) return true
        }
        if (b.size == 16 && (b[0].toInt() and 0xfe) == 0xfc) return true // unique local fc00::/7
        return false
    }

    private fun looksLikeIpLiteral(h: String): Boolean = h.contains(':') || (h.isNotEmpty() && h.all { it.isDigit() || it == '.' }) || h.startsWith("0x")
}
