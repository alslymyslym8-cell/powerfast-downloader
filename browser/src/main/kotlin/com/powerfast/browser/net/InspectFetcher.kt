package com.powerfast.browser.net

import com.powerfast.browser.adblock.HttpListFetcher
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL

/** Result of fetching a manifest for inspection; [text] is null on failure. Response metadata feeds AR-03 diagnostics. */
data class InspectResult(
    val text: String?,
    val status: Int?,
    val contentType: String?,
    val contentLength: Long?,
    val redirects: Int,
    val finalUrl: String,
    val elapsedMillis: Long,
    val error: String?,
)

/**
 * Reads an HLS/DASH manifest so the sniffer can list qualities and detect DRM (never segments or keys).
 * Sends the page Referer and User-Agent; cookies only when the user allowed cookies for that site.
 * Honours the configured proxy fail-closed (ADR-019): an unusable proxy means no request.
 */
object InspectFetcher {
    private const val MAX = 2 * 1024 * 1024

    fun fetch(url: String, referer: String?, userAgent: String?, cookie: String?, proxy: String?): InspectResult {
        val start = System.currentTimeMillis()
        var current = url
        // The cookies were read for [url]'s origin: a redirect to another site never receives them.
        var cookieForHop = cookie
        var redirects = 0
        try {
            val p: Proxy = if (proxy.isNullOrBlank()) Proxy.NO_PROXY else HttpListFetcher.toProxy(proxy)
            while (true) {
                val conn = URL(current).openConnection(p) as HttpURLConnection
                try {
                    conn.instanceFollowRedirects = false
                    conn.connectTimeout = 15_000
                    conn.readTimeout = 20_000
                    referer?.let { conn.setRequestProperty("Referer", it) }
                    userAgent?.let { conn.setRequestProperty("User-Agent", it) }
                    cookieForHop?.let { conn.setRequestProperty("Cookie", it) }
                    val code = conn.responseCode
                    if (code in 300..399 && redirects < 5) {
                        val loc = conn.getHeaderField("Location") ?: return InspectResult(null, code, null, null, redirects, current, System.currentTimeMillis() - start, "Redirect without Location")
                        val next = URL(URL(current), loc).toString()
                        // https -> http downgrade is refused (NFR-SAF-02: no silent downgrade).
                        if (current.startsWith("https:", true) && next.startsWith("http:", true)) return InspectResult(null, code, null, null, redirects, current, System.currentTimeMillis() - start, "Refused https to http redirect")
                        if (cookieForHop != null && !com.powerfast.core.net.CredentialScope.allowed(url, next)) cookieForHop = null
                        current = next; redirects++; continue
                    }
                    val type = conn.contentType
                    val len = conn.contentLengthLong.takeIf { it >= 0 }
                    if (code !in 200..299) return InspectResult(null, code, type, len, redirects, current, System.currentTimeMillis() - start, "HTTP $code")
                    val bytes = conn.inputStream.use { input ->
                        val out = java.io.ByteArrayOutputStream()
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            if (out.size() > MAX) throw java.io.IOException("Manifest larger than 2 MB")
                        }
                        out.toByteArray()
                    }
                    return InspectResult(String(bytes, Charsets.UTF_8), code, type, len ?: bytes.size.toLong(), redirects, current, System.currentTimeMillis() - start, null)
                } finally {
                    conn.disconnect()
                }
            }
        } catch (e: Exception) {
            return InspectResult(null, null, null, null, redirects, current, System.currentTimeMillis() - start, e.javaClass.simpleName + (e.message?.let { ": " + it.take(120) } ?: ""))
        }
    }
}
