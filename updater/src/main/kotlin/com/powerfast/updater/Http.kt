package com.powerfast.updater

import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/** One HTTP response. Header names are lower-case. Close it to release the connection. */
class HttpResponse(
    val code: Int,
    val headers: Map<String, String>,
    val body: InputStream,
    private val onClose: () -> Unit = {},
) : Closeable {
    override fun close() {
        try { body.close() } catch (_: IOException) { }
        onClose()
    }
}

/**
 * The only network seam of the module. The default is [UrlConnectionFetcher] (platform trust store, no
 * pinning — ADR-015 item 1). The app may inject its own (OkHttp with the user's proxy, ADR-019).
 */
fun interface HttpFetcher {
    @Throws(IOException::class)
    fun get(url: String, headers: Map<String, String>): HttpResponse
}

/**
 * HTTPS only. Redirects are followed by hand so that every hop is https and request headers supplied by
 * the app (for example an Authorization header) are sent to the first host only.
 */
class UrlConnectionFetcher(
    private val connectTimeoutMs: Int = 20_000,
    private val readTimeoutMs: Int = 30_000,
    private val userAgent: String = "PowerFast-Updater",
) : HttpFetcher {
    override fun get(url: String, headers: Map<String, String>): HttpResponse {
        var current = url
        var sendHeaders = headers
        val firstHost = hostOf(url)
        repeat(MAX_REDIRECTS) {
            if (!ManifestParser.isHttps(current)) throw IOException("Refused non-https URL")
            val conn = URL(current).openConnection() as HttpURLConnection
            conn.instanceFollowRedirects = false
            conn.connectTimeout = connectTimeoutMs
            conn.readTimeout = readTimeoutMs
            conn.setRequestProperty("User-Agent", userAgent)
            conn.setRequestProperty("Accept-Encoding", "identity")
            sendHeaders.forEach { (k, v) -> conn.setRequestProperty(k, v) }
            val code = conn.responseCode
            if (code in 300..399 && code != 304) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location == null) throw IOException("Redirect without Location")
                current = URL(URL(current), location).toString()
                if (hostOf(current) != firstHost) {
                    // Keep Range / If-Range for resume; drop credentials on a cross-host hop.
                    sendHeaders = sendHeaders.filterKeys { it.equals("Range", true) || it.equals("If-Range", true) || it.equals("Accept", true) }
                }
                return@repeat
            }
            val map = HashMap<String, String>()
            conn.headerFields.forEach { (k, v) -> if (k != null && v != null && v.isNotEmpty()) map[k.lowercase()] = v.last() }
            val stream = if (code >= 400) (conn.errorStream ?: ByteArray(0).inputStream()) else conn.inputStream
            return HttpResponse(code, map, stream) { conn.disconnect() }
        }
        throw IOException("Too many redirects")
    }

    private fun hostOf(u: String): String = try { URL(u).host.lowercase() } catch (e: Exception) { "" }

    private companion object { const val MAX_REDIRECTS = 8 }
}

internal fun InputStream.readLimited(maxBytes: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buf = ByteArray(8192)
    while (true) {
        val n = read(buf)
        if (n < 0) break
        if (out.size() + n > maxBytes) throw IOException("Response larger than $maxBytes bytes")
        out.write(buf, 0, n)
    }
    return out.toByteArray()
}
