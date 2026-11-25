package com.powerfast.core.transport

import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.net.RemoteResolutionDns
import com.powerfast.core.net.Socks5SocketFactory
import okhttp3.Authenticator
import okhttp3.Call
import okhttp3.ConnectionPool
import okhttp3.Credentials
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.Closeable
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/** How segments map to TCP connections (ADR-003). */
enum class ConnectionMode {
    /** Option A (default): HTTP/1.1 forced on segment calls; one connection per active segment. */
    HTTP11_SHARED_POOL,

    /** Option B: a separate connection pool per segment (for HTTP/2-only origins). */
    POOL_PER_SEGMENT,

    /** Option C: one shared client, HTTP/2 multiplexing allowed. Never used for segmented transfers (SR-10). Tests only. */
    SHARED_MULTIPLEXED,
}

/**
 * OkHttp 5 transport (ADR-002). OkHttp is only the transport: segmentation, resume, retry and
 * watchdog live in the engine.
 */
class OkHttpTransport(
    baseClient: OkHttpClient,
    route: ProxyRoute = ProxyRoute.Direct,
    private val mode: ConnectionMode = ConnectionMode.HTTP11_SHARED_POOL,
    readTimeoutMs: Long = 30_000,
    connectTimeoutMs: Long = 15_000,
) : Transport {

    private val routedClient: OkHttpClient = applyRoute(
        baseClient.newBuilder()
            .readTimeout(readTimeoutMs, TimeUnit.MILLISECONDS) // SR-4: every call has a body read timeout
            .connectTimeout(connectTimeoutMs, TimeUnit.MILLISECONDS)
            .addNetworkInterceptor(CrossOriginHeaderGuard),
        route,
    ).build()

    private val http11Client: OkHttpClient by lazy {
        routedClient.newBuilder().protocols(listOf(Protocol.HTTP_1_1)).build()
    }

    private val perSegmentClients = ConcurrentHashMap<Int, OkHttpClient>()

    /** Number of distinct OkHttpClient connection pools created (diagnostics for OT-1). */
    val poolsCreated: Int get() = perSegmentClients.size

    private fun clientFor(request: TransportRequest): OkHttpClient = when (mode) {
        ConnectionMode.HTTP11_SHARED_POOL -> http11Client
        ConnectionMode.SHARED_MULTIPLEXED -> routedClient
        ConnectionMode.POOL_PER_SEGMENT -> perSegmentClients.computeIfAbsent(request.segmentIndex) {
            routedClient.newBuilder().connectionPool(ConnectionPool()).build()
        }
    }

    override fun newCall(request: TransportRequest): TransportCall {
        val builder = Request.Builder().url(request.url).get()
        if (request.rangeStart != null) {
            val end = request.rangeEndInclusive?.toString() ?: ""
            builder.header("Range", "bytes=${request.rangeStart}-$end")
        }
        request.ifRange?.let { builder.header("If-Range", it) }
        // Audit ENGINE-5: raw bytes only. Without this OkHttp asks for gzip on plain GETs and unpacks it, so a file
        // served with Content-Encoding would be saved unpacked (and its length would not match the probe).
        if (request.headers.keys.none { it.equals("Accept-Encoding", ignoreCase = true) }) builder.header("Accept-Encoding", "identity")
        request.headers.forEach { (k, v) -> builder.header(k, v) }
        builder.tag(Origin::class.java, Origin(request.url.toHttpUrl(), request.headers.keys))
        val call = clientFor(request).newCall(builder.build())
        return OkHttpTransportCall(call)
    }

    private class OkHttpTransportCall(private val call: Call) : TransportCall {
        override fun execute(): TransportResponse {
            val response: Response = call.execute()
            // OkHttp 5: Response.body is non-null. (InputStream.nullInputStream() would need Android API 33; IR-10 #13.)
            val stream: InputStream = response.body.byteStream()
            return TransportResponse(
                code = response.code,
                protocol = response.protocol.toString(),
                headerMap = response.headers.toMultimap(),
                body = stream,
                closer = Closeable { response.close() },
                finalUrl = response.request.url.toString(),
            )
        }

        override fun cancel() = call.cancel()
    }

    /** The first URL of a call and the names of the caller's own headers (to strip them after a cross-site redirect). */
    internal class Origin(val url: HttpUrl, val callerHeaders: Set<String>)

    /**
     * Audit ENGINE-5 (P0): OkHttp follows redirects itself and drops only Authorization when the host changes; a
     * Cookie (or any other header the user gave for the site) went on to whatever host the redirect named, and over
     * plain http after an https → http redirect. On every hop that is not the first, this network interceptor removes:
     *  - all caller headers except harmless ones ([SAFE]) when the scheme went from https to http;
     *  - Authorization and Proxy-Authorization when the host, port or scheme changed (as curl does);
     *  - Cookie and every other non-[SAFE] caller header when the new host is not on the same site.
     */
    internal object CrossOriginHeaderGuard : Interceptor {
        private val SAFE = setOf("user-agent", "referer", "accept", "accept-language", "accept-encoding", "range", "if-range")

        override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
            val req = chain.request()
            val origin = req.tag(Origin::class.java) ?: return chain.proceed(req)
            val now = req.url
            val first = origin.url
            if (now.host == first.host && now.port == first.port && now.scheme == first.scheme) return chain.proceed(req)
            val b = req.newBuilder()
            b.removeHeader("Authorization")
            b.removeHeader("Proxy-Authorization")
            val downgrade = first.isHttps && !now.isHttps
            if (downgrade || !sameSite(first.host, now.host)) {
                for (name in origin.callerHeaders) if (name.lowercase() !in SAFE) b.removeHeader(name)
                b.removeHeader("Cookie")
            }
            return chain.proceed(b.build())
        }

        private val SECOND_LEVEL = setOf("co", "com", "net", "org", "gov", "edu", "ac", "or", "ne", "go")

        /** Same registrable domain, roughly: the last two labels (three under a country "co.uk"-style suffix); IPs must match exactly. */
        fun sameSite(a: String, b: String): Boolean {
            val x = a.lowercase().trimEnd('.')
            val y = b.lowercase().trimEnd('.')
            if (x == y) return true
            if (isIp(x) || isIp(y)) return false
            return site(x) == site(y)
        }

        private fun isIp(h: String): Boolean = h.contains(':') || h.all { it.isDigit() || it == '.' }

        private fun site(h: String): String {
            val l = h.split('.')
            if (l.size <= 2) return h
            val n = if (l.last().length == 2 && l[l.size - 2] in SECOND_LEVEL) 3 else 2
            return l.takeLast(n).joinToString(".")
        }
    }

    companion object {
        /**
         * Applies the resolved route. The system proxy selector is never consulted: an explicit
         * proxy (or NO_PROXY) is always set, so no silent bypass is possible (ADR-019, S16 defect 7).
         */
        fun applyRoute(builder: OkHttpClient.Builder, route: ProxyRoute): OkHttpClient.Builder = when (route) {
            is ProxyRoute.Direct -> builder.proxy(Proxy.NO_PROXY)
            is ProxyRoute.Http -> {
                builder.proxy(Proxy(Proxy.Type.HTTP, InetSocketAddress.createUnresolved(route.host, route.port)))
                if (route.user != null) {
                    val credential = Credentials.basic(route.user, route.password ?: "")
                    builder.proxyAuthenticator(object : Authenticator {
                        override fun authenticate(route: Route?, response: Response): Request? {
                            if (response.request.header("Proxy-Authorization") != null) return null // give up
                            return response.request.newBuilder().header("Proxy-Authorization", credential).build()
                        }
                    })
                }
                builder
            }
            is ProxyRoute.Socks5 -> builder
                .proxy(Proxy.NO_PROXY)
                .socketFactory(Socks5SocketFactory(route.host, route.port, route.user, route.password))
                .dns(RemoteResolutionDns())
            is ProxyRoute.Socks4 -> throw ProxyUnsupportedException("SOCKS4/4a is not supported before R2 (FR-037); refusing instead of connecting directly")
        }
    }
}
