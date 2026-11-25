package com.powerfast.protocols.webdav

import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.ProxyUnsupportedException
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.RemoteTarget
import com.powerfast.protocols.TestSocks5Proxy
import com.powerfast.protocols.TestSupport
import com.powerfast.protocols.ftp.FakeFtpServer
import com.powerfast.protocols.net.TlsSettings
import okhttp3.OkHttpClient
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.io.IOException
import java.security.KeyStore
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext

/** WebDAV behaviour that depends on OkHttp itself: TLS validation and the proxy route (ADR-019). */
class WebDavOkHttpTest {
    private val closeables = ArrayList<java.io.Closeable>()
    private val creds = Credentials.Password("alice", "s3cret-Pa55".toCharArray())
    private val data = TestSupport.bytes(400_000, 9)

    @AfterEach fun tearDown() { closeables.forEach { runCatching { it.close() } } }

    private fun serverTls(): SSLContext {
        val ks = KeyStore.getInstance("PKCS12")
        FakeFtpServer::class.java.getResourceAsStream("/ftps-test.p12").use { ks.load(it, FakeFtpServer.STORE_PASSWORD) }
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm()).apply { init(ks, FakeFtpServer.STORE_PASSWORD) }
        return SSLContext.getInstance("TLS").apply { init(kmf.keyManagers, null, null) }
    }

    @Test fun httpsWithBasicAuthAndCertificateValidation() {
        val s = TestDavServer(serverTls()).also { closeables += it; it.put("/dav/file.bin", data); it.auth = TestDavServer.Auth.BASIC }
        val tm = TlsSettings.trustManagerFor(FakeFtpServer.testTrustStore())
        val ctx = SSLContext.getInstance("TLS").apply { init(null, arrayOf(tm), null) }
        val trusting = OkHttpClient.Builder().sslSocketFactory(ctx.socketFactory, tm).build()
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(WebDavEngine(OkHttpPort(trusting)), "davs://localhost:${s.port}/dav/file.bin", dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
        assertEquals(1, s.unauthorized.get())
        // Default trust store: the self-signed certificate is refused and no credential is sent.
        val sent = s.authorizationHeaders.size
        assertThrows(IOException::class.java) { WebDavEngine(OkHttpPort()).probe(RemoteTarget.parse("davs://localhost:${s.port}/dav/file.bin"), creds) }
        // Trusted certificate but another host name: refused as well.
        assertThrows(IOException::class.java) { WebDavEngine(OkHttpPort(trusting)).probe(RemoteTarget.parse("davs://127.0.0.1:${s.port}/dav/file.bin"), creds) }
        assertEquals(sent, s.authorizationHeaders.size)
    }

    @Test fun socks5RouteIsUsedAndUnsupportedRoutesAreRefused() {
        val s = TestDavServer().also { closeables += it; it.put("/dav/file.bin", data) }
        val proxy = TestSocks5Proxy().also { closeables += it }
        val dir = TestSupport.tempDir()
        val engine = WebDavEngine(OkHttpPort(route = ProxyRoute.Socks5("127.0.0.1", proxy.port)))
        val r = TestSupport.download(engine, "dav://localhost:${s.port}/dav/file.bin", dir)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
        val targets = synchronized(proxy.targets) { proxy.targets.toList() }
        assertTrue(targets.isNotEmpty() && targets.all { it == "localhost:${s.port}" }, "requests must reach the proxy by host name: $targets")
        val before = s.requests.size
        assertThrows(ProxyUnsupportedException::class.java) {
            WebDavEngine(OkHttpPort(route = ProxyRoute.Socks4("127.0.0.1", 1))).probe(RemoteTarget.parse("dav://127.0.0.1:${s.port}/dav/file.bin"), Credentials.Anonymous)
        }
        assertEquals(before, s.requests.size, "no direct request when the route cannot be honoured")
    }
}
