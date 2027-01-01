package com.powerfast.browser.net

import com.powerfast.browser.adblock.HttpListFetcher
import com.powerfast.core.net.CredentialScope
import com.powerfast.core.unique.LinkCheck
import java.io.IOException
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URL

/** Asks for the first byte of a link with the headers the download will use (X05), and sizes larger images (R24). */
object LinkProbe {
    class Answer(val code: Int, val mime: String?, val total: Long?, val url: String)

    /** @throws IOException when no answer arrives; that says nothing about the link. */
    fun ask(url: String, headers: Map<String, String>, proxy: String?, timeoutMs: Int = 8_000): Answer {
        val route: Proxy = if (proxy.isNullOrBlank()) Proxy.NO_PROXY else HttpListFetcher.toProxy(proxy)
        var current = url
        var h = headers
        repeat(6) {
            val conn = URL(current).openConnection(route) as HttpURLConnection
            try {
                conn.instanceFollowRedirects = false
                conn.connectTimeout = timeoutMs
                conn.readTimeout = timeoutMs
                h.forEach { (k, v) -> conn.setRequestProperty(k, v) }
                conn.setRequestProperty("Range", "bytes=0-0")
                conn.setRequestProperty("Accept-Encoding", "identity")
                val code = conn.responseCode
                if (code !in listOf(301, 302, 303, 307, 308)) {
                    return Answer(code, conn.contentType, LinkCheck.total(code, conn.getHeaderField("Content-Range"), conn.contentLengthLong, conn.contentEncoding), current)
                }
                val next = URL(URL(current), conn.getHeaderField("Location") ?: throw IOException("redirect without an address")).toString()
                if (!next.startsWith("http", true) || (current.startsWith("https:", true) && next.startsWith("http:", true))) throw IOException("unsafe redirect")
                // Cookies were read for the first address only.
                if (!CredentialScope.allowed(url, next)) h = h.filterKeys { !it.equals("Cookie", true) }
                current = next
            } finally {
                conn.disconnect()
            }
        }
        throw IOException("too many redirects")
    }
}
