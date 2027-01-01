package com.powerfast.core.transport

import com.powerfast.core.net.CredentialScope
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
import okhttp3.RequestBody.Companion.toRequestBody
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
            // Credentials never follow a redirect to another host / site or from https to http (Directive §16;
            // audit SECURITY S-01 + ENGINE-5, one guard: CredentialScope.RedirectGuard).
            .apply { if (CredentialScope.RedirectGuard !in baseClient.networkInterceptors) addNetworkInterceptor(CredentialScope.RedirectGuard) },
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
        val builder = Request.Builder().url(request.url).let { b -> request.post?.let { b.post(it.toRequestBody()) } ?: b.get() }
        if (request.rangeStart != null) {
            val end = request.rangeEndInclusive?.toString() ?: ""
            builder.header("Range", "bytes=${request.rangeStart}-$end")
        }
        request.ifRange?.let { builder.header("If-Range", it) }
        // Audit ENGINE-5: raw bytes only. Without this OkHttp asks for gzip on plain GETs and unpacks it, so a file
        // served with Content-Encoding would be saved unpacked (and its length would not match the probe).
        if (request.headers.keys.none { it.equals("Accept-Encoding", ignoreCase = true) }) builder.header("Accept-Encoding", "identity")
        // Engines that fan out to URLs read from a document bind their credentials to an origin (CredentialScope, S-02);
        // the marker header is removed here and never sent.
        CredentialScope.scoped(request.url, request.headers).forEach { (k, v) ->
            // Only the configured proxy authenticator may supply proxy credentials.
            if (!k.trim().equals("Proxy-Authorization", ignoreCase = true)) builder.header(k, v)
        }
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

    // Integration R1: audit ENGINE-5's CrossOriginHeaderGuard (and its Origin tag) is merged into
    // CredentialScope.RedirectGuard (union of rules); see core/net/CredentialScope.kt.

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
