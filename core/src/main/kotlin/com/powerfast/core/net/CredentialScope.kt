package com.powerfast.core.net

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Where the user's credentials may go (Directive §16 "safe redirect handling", "authentication token protection";
 * AGENTS.md "never forward cookies/tokens"). Cookie and Authorization headers belong to the site they were given
 * for; they are dropped when a request goes to another site, and whenever a request is downgraded from https to
 * http (they would travel in clear text).
 *
 * "Same site" is an approximation without the Public Suffix List: the registrable domain is the last two labels,
 * or the last three under common two-level country suffixes (co.uk, com.au, …). Known multi-tenant hosting
 * suffixes (cloudfront.net, github.io, …) compare by exact host, so one tenant never receives another's cookies.
 */
object CredentialScope {
    /** Headers that carry the user's login. */
    val SECRET_HEADERS = setOf("cookie", "authorization")

    /**
     * Internal marker header (never sent): the URL the credentials of a request were given for. Engines whose
     * requests fan out to URLs read from a document (HLS/DASH playlists, segments, keys) set it with [bind];
     * [OkHttpTransport][com.powerfast.core.transport.OkHttpTransport] applies [scoped] and removes it.
     */
    const val ORIGIN_HEADER = "X-PowerFast-Credential-Origin"

    private val SECOND_LEVEL = setOf("co", "com", "net", "org", "gov", "edu", "ac", "or", "ne", "go", "gob", "mil", "nic", "ltd", "plc", "sch", "gv")

    private val SHARED_HOSTING = listOf(
        "cloudfront.net", "amazonaws.com", "github.io", "githubusercontent.com", "googleusercontent.com", "googleapis.com",
        "blogspot.com", "appspot.com", "herokuapp.com", "azurewebsites.net", "blob.core.windows.net", "akamaized.net",
        "akamaihd.net", "fastly.net", "firebaseapp.com", "web.app", "pages.dev", "workers.dev", "netlify.app",
        "vercel.app", "b-cdn.net", "r2.dev", "ngrok.io", "ngrok-free.app", "duckdns.org", "glitch.me", "onrender.com",
    )

    /** Registrable-domain approximation of [host] (lower case, no trailing dot). IP literals stay whole. */
    fun site(host: String): String {
        val h = host.lowercase().trimEnd('.').removePrefix("[").removeSuffix("]")
        if (h.isEmpty() || h.contains(':') || h.all { it.isDigit() || it == '.' }) return h
        if (SHARED_HOSTING.any { h == it || h.endsWith(".$it") }) return h
        val labels = h.split('.')
        if (labels.size <= 2) return h
        val tld = labels[labels.size - 1]
        val sld = labels[labels.size - 2]
        val keep = if (tld.length == 2 && sld in SECOND_LEVEL) 3 else 2
        return labels.takeLast(keep).joinToString(".")
    }

    fun sameSite(hostA: String?, hostB: String?): Boolean {
        if (hostA.isNullOrEmpty() || hostB.isNullOrEmpty()) return false
        return site(hostA) == site(hostB)
    }

    /** True when the user's credentials given for [originUrl] may be sent to [targetUrl]. */
    fun allowed(originUrl: String, targetUrl: String): Boolean {
        val o = originUrl.toHttpUrlOrNull() ?: return false
        val t = targetUrl.toHttpUrlOrNull() ?: return false
        if (o.isHttps && !t.isHttps) return false
        return sameSite(o.host, t.host)
    }

    /** [headers] with [ORIGIN_HEADER] set to [originUrl] (replacing an earlier one). */
    fun bind(originUrl: String, headers: Map<String, String>): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        headers.forEach { (k, v) -> if (!k.equals(ORIGIN_HEADER, ignoreCase = true)) out[k] = v }
        out[ORIGIN_HEADER] = originUrl
        return out
    }

    /**
     * Headers to send to [targetUrl]: [ORIGIN_HEADER] removed; Cookie/Authorization removed too when the origin
     * is set and [allowed] says no. Without an origin the headers are returned unchanged (minus the marker).
     */
    fun scoped(targetUrl: String, headers: Map<String, String>): Map<String, String> {
        val origin = headers.entries.firstOrNull { it.key.equals(ORIGIN_HEADER, ignoreCase = true) }?.value
            ?: return headers
        val keep = allowed(origin, targetUrl)
        val out = LinkedHashMap<String, String>()
        headers.forEach { (k, v) ->
            val n = k.lowercase()
            if (n == ORIGIN_HEADER.lowercase()) return@forEach
            if (!keep && n in SECRET_HEADERS) return@forEach
            out[k] = v
        }
        return out
    }

    /** Caller headers that may follow any redirect (no credential in them). */
    private val SAFE_HEADERS = setOf("user-agent", "referer", "accept", "accept-language", "accept-encoding", "range", "if-range")

    /**
     * The one redirect credential guard of the app (integration R1: audit SECURITY S-01 `RedirectGuard` and audit
     * ENGINE-5 `CrossOriginHeaderGuard` merged; union of their rules). OkHttp network interceptor, installed by
     * [OkHttpTransport][com.powerfast.core.transport.OkHttpTransport] and by protocols-core's WebDAV OkHttpPort (S-18).
     * On every hop that does not go to the first URL's exact scheme, host and port:
     *  - Authorization and Proxy-Authorization are removed (another host);
     *  - when the hop leaves the first URL's site ([sameSite], shared-hosting suffixes by exact host) or goes from
     *    https to http, Cookie and every caller header outside [SAFE_HEADERS] (API keys, tokens) are removed too.
     * The caller's headers are those of the call's original request (`chain.call().request()`), so no tag is needed.
     * The internal [ORIGIN_HEADER] marker is never sent, on any hop.
     */
    object RedirectGuard : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val first = chain.call().request()
            val current = chain.request()
            val original = first.url
            val url = current.url
            val b = current.newBuilder()
            var changed = false
            if (current.header(ORIGIN_HEADER) != null) { b.removeHeader(ORIGIN_HEADER); changed = true }
            if (url.host == original.host && url.port == original.port && url.scheme == original.scheme) {
                return chain.proceed(if (changed) b.build() else current)
            }
            b.removeHeader("Authorization")
            b.removeHeader("Proxy-Authorization")
            val downgrade = original.isHttps && !url.isHttps
            if (downgrade || !sameSite(original.host, url.host)) {
                b.removeHeader("Cookie")
                for (name in first.headers.names()) if (name.lowercase() !in SAFE_HEADERS) b.removeHeader(name)
            }
            return chain.proceed(b.build())
        }
    }
}
