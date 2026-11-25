package com.powerfast.protocols.webdav

import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.protocols.CancelSignal
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.Closeable
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * [HttpPort] on the project's OkHttp transport (ADR-002). The proxy route is applied with the same
 * function as `:core`'s `OkHttpTransport` (ADR-019: explicit proxy or NO_PROXY, SOCKS5 with remote name
 * resolution, unsupported routes refused). TLS validation is OkHttp's default and is not altered here.
 * A redirect from https to http is not followed.
 */
class OkHttpPort(
    private val baseClient: OkHttpClient = OkHttpClient(),
    private val route: ProxyRoute = ProxyRoute.Direct,
    private val readTimeoutMs: Long = 30_000,
    private val connectTimeoutMs: Long = 15_000,
) : HttpPort {
    // Lazy: a route that cannot be honoured is reported by the first request (as ProxyUnsupportedException), not by the constructor.
    private val client: OkHttpClient by lazy {
        OkHttpTransport.applyRoute(
            baseClient.newBuilder()
                .readTimeout(readTimeoutMs, TimeUnit.MILLISECONDS)
                .connectTimeout(connectTimeoutMs, TimeUnit.MILLISECONDS)
                .followRedirects(true)
                .followSslRedirects(false)
                // Integration R1 (audit SECURITY S-18): the same redirect credential guard as OkHttpTransport.
                .apply { if (networkInterceptors().none { it === com.powerfast.core.net.CredentialScope.RedirectGuard }) addNetworkInterceptor(com.powerfast.core.net.CredentialScope.RedirectGuard) },
            route,
        ).build()
    }

    override fun execute(request: HttpRequestSpec, cancel: CancelSignal): HttpResponseData {
        cancel.throwIfCancelled()
        val builder = Request.Builder().url(request.url)
        request.headers.forEach { (k, v) -> builder.header(k, v) }
        val body = request.body?.toRequestBody((request.contentType ?: "application/xml; charset=utf-8").toMediaType())
        builder.method(request.method, body)
        val call = client.newCall(builder.build())
        val stopper = Closeable { call.cancel() }
        cancel.register(stopper)
        val response = try {
            call.execute()
        } catch (e: IOException) {
            cancel.unregister(stopper)
            cancel.throwIfCancelled()
            throw e
        }
        return HttpResponseData(
            response.code, response.headers.toMultimap(), response.body.byteStream(),
            Closeable { response.close(); cancel.unregister(stopper) }, response.request.url.toString(),
        )
    }
}
