package com.powerfast.core.ot

import com.powerfast.core.TestSupport
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.transport.ConnectionMode
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportRequest
import com.powerfast.testserver.CountingTcpRelay
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * OT-1 (ADR-002, ADR-003): N segments → N TCP connections, counted at the server side by a TCP relay.
 * (a) HTTP/1.1 forced on segment calls toward an HTTP/2-capable (TLS + ALPN) server;
 * (b) a separate connection pool per segment toward an HTTP/2-only (prior knowledge) server.
 * Pass: connections = N + 1 (probe).
 */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class OT1ConnectionsPerSegmentTest {
    @TempDir lateinit var dir: File

    private val n = 4
    private val size = 8 * 1024 * 1024
    private val content: ByteArray = ByteArray(size) { i -> ('a'.code + ((i * 31 + i / 7) % 26)).toByte() }

    /** Serves [content] with Range/206 and a strong ETag. ASCII bytes so a String body is byte-exact. */
    private inner class RangeDispatcher : Dispatcher() {
        override fun dispatch(request: RecordedRequest): MockResponse {
            val range = request.headers["Range"]
            var start = 0
            var end = size - 1
            var partial = false
            if (range != null && range.startsWith("bytes=")) {
                val spec = range.removePrefix("bytes=")
                start = spec.substringBefore('-').toInt()
                spec.substringAfter('-').takeIf { it.isNotEmpty() }?.let { end = minOf(it.toInt(), size - 1) }
                partial = true
            }
            val body = String(content, start, end - start + 1, Charsets.ISO_8859_1)
            val b = MockResponse.Builder()
                .code(if (partial) 206 else 200)
                .addHeader("ETag", "\"ot1\"")
                .addHeader("Accept-Ranges", "bytes")
                .addHeader("Content-Type", "application/octet-stream")
            if (partial) b.addHeader("Content-Range", "bytes $start-$end/$size")
            return b.body(body).build()
        }
    }

    private val noSplit = DownloadConfig(connections = n, dynamicSplit = false, checkpointIntervalMs = 200)

    @Test
    fun a_http11ForcedTowardHttp2CapableServer() {
        val held = HeldCertificate.Builder().commonName("localhost")
            .addSubjectAlternativeName("127.0.0.1").addSubjectAlternativeName("localhost").build()
        val serverCerts = HandshakeCertificates.Builder().heldCertificate(held).build()
        val clientCerts = HandshakeCertificates.Builder().addTrustedCertificate(held.certificate).build()
        val server = MockWebServer()
        server.useHttps(serverCerts.sslSocketFactory())
        server.protocols = listOf(Protocol.HTTP_2, Protocol.HTTP_1_1)
        server.dispatcher = RangeDispatcher()
        server.start()
        try {
            CountingTcpRelay(server.hostName, server.port).use { relay ->
                // A fresh client (and so a fresh connection pool) for each part, so no connection is reused across parts.
                fun base() = OkHttpClient.Builder().sslSocketFactory(clientCerts.sslSocketFactory(), clientCerts.trustManager).build()
                val url = "https://127.0.0.1:${relay.port()}/file"

                // Control: the shared multiplexed client (option C) shows why SR-10 exists.
                val shared = OkHttpTransport(base(), mode = ConnectionMode.SHARED_MULTIPLEXED)
                val (rc, _) = TestSupport.download(File(dir, "c").apply { mkdirs() }, url, shared, noSplit, "c")
                assertEquals(DownloadStatus.COMPLETE, rc.status, rc.message)
                val sharedConnections = relay.accepted.get()
                println("OT-1 control: shared HTTP/2 client used $sharedConnections TCP connection(s) for $n segments")
                assertTrue(sharedConnections < n + 1, "HTTP/2 multiplexing should collapse segments onto fewer connections")
                shared.newCall(TransportRequest(url, 0, 0)).execute().use { assertEquals("h2", it.protocol) }

                relay.accepted.set(0)
                val t = OkHttpTransport(base(), mode = ConnectionMode.HTTP11_SHARED_POOL)
                val (r, out) = TestSupport.download(File(dir, "a").apply { mkdirs() }, url, t, noSplit, "a")
                assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
                assertEquals(TestSupport.sha256(content), TestSupport.sha256(out))
                println("OT-1(a): HTTP/1.1 forced: ${relay.accepted.get()} connections for $n segments + 1 probe")
                assertEquals((n + 1).toLong(), relay.accepted.get())
                relay.accepted.set(0)
                t.newCall(TransportRequest(url, 0, 0)).execute().use { assertEquals("http/1.1", it.protocol) }
            }
        } finally {
            server.close()
        }
    }

    @Test
    fun b_poolPerSegmentTowardHttp2OnlyServer() {
        val server = MockWebServer()
        server.protocols = listOf(Protocol.H2_PRIOR_KNOWLEDGE)
        server.dispatcher = RangeDispatcher()
        server.start()
        try {
            CountingTcpRelay(server.hostName, server.port).use { relay ->
                val base = OkHttpClient.Builder().protocols(listOf(Protocol.H2_PRIOR_KNOWLEDGE)).build()
                val url = "http://127.0.0.1:${relay.port()}/file"
                val t = OkHttpTransport(base, mode = ConnectionMode.POOL_PER_SEGMENT)
                val (r, out) = TestSupport.download(dir, url, t, noSplit, "b")
                assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
                assertEquals(TestSupport.sha256(content), TestSupport.sha256(out))
                println("OT-1(b): pool per segment, HTTP/2-only: ${relay.accepted.get()} connections for $n segments + 1 probe")
                assertEquals((n + 1).toLong(), relay.accepted.get())
            }
        } finally {
            server.close()
        }
    }
}
