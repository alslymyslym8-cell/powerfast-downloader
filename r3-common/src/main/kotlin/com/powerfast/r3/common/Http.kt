package com.powerfast.r3.common

import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.Proxy
import java.net.URI

data class HttpRequest(
    val url: String,
    val method: String = "GET",
    val headers: Map<String, String> = emptyMap(),
    val body: ByteArray? = null,
)

/** A streamed response; the caller closes it. Header names are matched case-insensitively. */
class HttpResponse(
    val code: Int,
    private val headerMap: Map<String, List<String>>,
    val body: InputStream,
    val finalUrl: String,
    private val closer: Closeable = Closeable { },
) : Closeable {
    fun header(name: String): String? = headerMap.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value?.firstOrNull()
    fun headers(name: String): List<String> = headerMap.entries.filter { it.key.equals(name, ignoreCase = true) }.flatMap { it.value }
    fun allHeaders(): Map<String, List<String>> = headerMap

    /** Reads at most [limit] bytes; throws when the body is larger (never buffers unbounded input). */
    fun bytes(limit: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        while (true) {
            val n = body.read(buf)
            if (n < 0) break
            if (out.size() + n > limit) throw IOException("response larger than $limit bytes")
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }

    fun text(limit: Int = 4 shl 20): String = String(bytes(limit), Charsets.UTF_8)

    override fun close() {
        try { body.close() } catch (_: IOException) { }
        try { closer.close() } catch (_: IOException) { }
    }
}

/**
 * The only door to the network for the R3 modules. The app supplies an implementation that goes through
 * the user's proxy route and fails closed (ADR-019); TLS validation is never changed by an implementation.
 */
fun interface HttpClient {
    @Throws(IOException::class)
    fun execute(request: HttpRequest): HttpResponse
}

/**
 * JDK implementation for tests and JVM tools. [proxy] is always explicit ([Proxy.NO_PROXY] = direct), so the
 * system proxy selector is never consulted. Redirects are followed by hand: at most [maxRedirects], never from
 * https to http, and credentials (Authorization, Cookie) are dropped when the host changes (R-0016).
 */
class JdkHttpClient(
    private val proxy: Proxy = Proxy.NO_PROXY,
    private val connectTimeoutMs: Int = 15_000,
    private val readTimeoutMs: Int = 30_000,
    private val maxRedirects: Int = 10,
) : HttpClient {
    override fun execute(request: HttpRequest): HttpResponse {
        var url = request.url
        var method = request.method.uppercase()
        var body = request.body
        var headers = request.headers
        var hops = 0
        while (true) {
            val uri = URI(url)
            val scheme = uri.scheme?.lowercase()
            if (scheme != "http" && scheme != "https") throw IOException("unsupported scheme: $scheme")
            val c = uri.toURL().openConnection(proxy) as HttpURLConnection
            c.instanceFollowRedirects = false
            c.connectTimeout = connectTimeoutMs
            c.readTimeout = readTimeoutMs
            c.requestMethod = method
            c.useCaches = false
            for ((k, v) in headers) c.setRequestProperty(k, v)
            if (body != null) {
                c.doOutput = true
                c.setFixedLengthStreamingMode(body.size)
                c.outputStream.use { it.write(body) }
            }
            val code = c.responseCode
            if (code in setOf(301, 302, 303, 307, 308)) {
                val loc = c.getHeaderField("Location")
                if (loc != null) {
                    c.disconnect()
                    if (++hops > maxRedirects) throw IOException("too many redirects")
                    val next = uri.resolve(loc)
                    if (scheme == "https" && next.scheme?.lowercase() != "https") throw IOException("redirect from https to ${next.scheme} refused")
                    if (!next.host.orEmpty().equals(uri.host.orEmpty(), ignoreCase = true)) {
                        headers = headers.filterKeys { !it.equals("Authorization", true) && !it.equals("Cookie", true) }
                    }
                    if (code == 303 || ((code == 301 || code == 302) && method == "POST")) { method = "GET"; body = null }
                    url = next.toString()
                    continue
                }
            }
            val stream = (if (code >= 400) c.errorStream else c.inputStream) ?: java.io.ByteArrayInputStream(ByteArray(0)) // nullInputStream() needs Android API 33
            val map = LinkedHashMap<String, List<String>>()
            for ((k, v) in c.headerFields) if (k != null) map[k] = v
            return HttpResponse(code, map, stream, url, Closeable { c.disconnect() })
        }
    }
}

/**
 * Follows redirects on top of a client that does not (the app's OkHttp client is built with redirects off so
 * the same rules hold everywhere): at most [maxRedirects], never from https to http, and Authorization /
 * Cookie headers are dropped when the host changes (R-0016).
 */
class RedirectingClient(private val inner: HttpClient, private val maxRedirects: Int = 10) : HttpClient {
    override fun execute(request: HttpRequest): HttpResponse {
        var req = request
        var hops = 0
        while (true) {
            val r = inner.execute(req)
            val loc = if (r.code in setOf(301, 302, 303, 307, 308)) r.header("Location") else null
            if (loc == null) return HttpResponse(r.code, r.allHeaders(), r.body, req.url, r)
            r.close()
            if (++hops > maxRedirects) throw IOException("too many redirects")
            val from = URI(req.url)
            val next = from.resolve(loc.trim().replace(" ", "%20"))
            val scheme = next.scheme?.lowercase()
            if (scheme != "http" && scheme != "https") throw IOException("redirect to an unsupported address refused")
            if (from.scheme.equals("https", true) && scheme != "https") throw IOException("redirect from https to http refused")
            var headers = req.headers
            if (!next.host.orEmpty().equals(from.host.orEmpty(), ignoreCase = true)) headers = headers.filterKeys { !it.equals("Authorization", true) && !it.equals("Cookie", true) }
            val toGet = r.code == 303 || ((r.code == 301 || r.code == 302) && req.method.equals("POST", true))
            req = HttpRequest(next.toString(), if (toGet) "GET" else req.method, if (toGet) headers.filterKeys { !it.equals("Content-Type", true) } else headers, if (toGet) null else req.body)
        }
    }
}
