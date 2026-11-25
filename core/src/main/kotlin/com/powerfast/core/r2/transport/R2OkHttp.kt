package com.powerfast.core.r2.transport

import com.powerfast.core.r2.dns.DnsExchange
import com.powerfast.core.r2.dns.DohExchange
import com.powerfast.core.r2.dns.Resolver
import com.powerfast.core.r2.io.IoOptions
import com.powerfast.core.r2.io.ReceiveBufferSocketFactory
import com.powerfast.core.r2.tls.ClientCertificates
import okhttp3.Dns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.net.InetAddress
import java.util.concurrent.TimeUnit
import javax.net.SocketFactory

/**
 * Applies the R2a options to an OkHttp client builder (A-0076, A-0077, A-0083, A-0255…A-0260, A-0264, A-0235).
 * Fail closed (ADR-019): when the task is [proxied], the custom DNS and socket factory are NOT installed —
 * name resolution and sockets then belong to the proxy route set by OkHttpTransport, so nothing can leak.
 */
object R2OkHttp {
    fun apply(
        builder: OkHttpClient.Builder,
        io: IoOptions = IoOptions(),
        resolver: Resolver? = null,
        proxied: Boolean = false,
        /** A-0235: a factory bound to an interface or network; null = default. */
        boundSockets: SocketFactory? = null,
        clientCertificate: ClientCertificates.Loaded? = null,
    ): OkHttpClient.Builder {
        val o = io.normalized()
        builder.connectTimeout(o.connectTimeoutMs, TimeUnit.MILLISECONDS)
        builder.readTimeout(o.ioTimeoutMs, TimeUnit.MILLISECONDS)
        builder.writeTimeout(o.ioTimeoutMs, TimeUnit.MILLISECONDS)
        if (!proxied) {
            val base = boundSockets ?: SocketFactory.getDefault()
            if (boundSockets != null || o.socketReceiveBufferBytes > 0) {
                builder.socketFactory(if (o.socketReceiveBufferBytes > 0) ReceiveBufferSocketFactory(base, o.socketReceiveBufferBytes) else base)
            }
            if (resolver != null) builder.dns(dns(resolver))
        }
        if (clientCertificate != null) {
            val trust = ClientCertificates.defaultTrustManager()
            builder.sslSocketFactory(ClientCertificates.sslContext(clientCertificate, trust).socketFactory, trust)
        }
        return builder
    }

    fun dns(resolver: Resolver): Dns = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> = resolver.resolve(hostname)
    }

    /**
     * A-0256: DoH exchange over [client]. The client used for DoH must resolve the DoH host itself with the
     * system resolver (or the URL uses an IP literal), otherwise the lookup would need itself.
     */
    fun doh(client: OkHttpClient, url: String): DnsExchange = DohExchange(url) { u, contentType, body ->
        val request = Request.Builder().url(u).header("Accept", contentType).post(body.toRequestBody(contentType.toMediaType())).build()
        client.newCall(request).execute().use { r ->
            if (r.code != 200) throw IOException("DoH server answered HTTP ${r.code}")
            r.body.bytes()
        }
    }
}
