package com.powerfast.protocols.ftp

import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.FailReason
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.ProxyUnsupportedException
import com.powerfast.protocols.AuthFailedException
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.Integrity
import com.powerfast.protocols.InvalidTargetException
import com.powerfast.protocols.RemoteNotFoundException
import com.powerfast.protocols.RemoteTarget
import com.powerfast.protocols.TestHttpConnectProxy
import com.powerfast.protocols.TestSocks5Proxy
import com.powerfast.protocols.TestSupport
import com.powerfast.protocols.TlsValidationException
import com.powerfast.protocols.net.TlsSettings
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.io.IOException
import java.util.Collections

class FtpEngineTest {
    private val closeables = ArrayList<java.io.Closeable>()
    private val creds = Credentials.Password("alice", "s3cret-Pa55".toCharArray())
    private val data = TestSupport.bytes(1_500_000)

    private fun server(implicit: Boolean = false) = FakeFtpServer(implicitTls = implicit).also { closeables += it; it.put("/pub/file.bin", data) }
    private fun trusted() = TlsSettings(TlsSettings.trustManagerFor(FakeFtpServer.testTrustStore()))

    @AfterEach fun tearDown() { closeables.forEach { runCatching { it.close() } } }

    @Test fun probeReportsSizeTimeAndRestart() {
        val s = server()
        val info = FtpEngine().probe(RemoteTarget.parse("ftp://127.0.0.1:${s.port}/pub/file.bin"), creds)
        assertEquals(data.size.toLong(), info.size)
        assertEquals(java.time.Instant.parse("2026-01-02T03:04:05Z").toEpochMilli(), info.modifiedEpochMs)
        assertTrue(info.resumable)
        assertNotNull(info.validator)
        assertTrue(s.sawCommand("OPTS UTF8 ON"))
        assertTrue(s.sawCommand("TYPE I"))
    }

    @Test fun segmentedDownloadUsesRestAndEpsv() {
        val s = server()
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(FtpEngine(), "ftp://127.0.0.1:${s.port}/pub/file.bin", dir, credentials = creds, remoteChecksum = true)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
        assertEquals(Integrity.VERIFIED, r.integrity)
        assertTrue(s.count("REST ") >= 3, "parallel segments must start at offsets")
        assertTrue(s.sawCommand("EPSV"))
        assertFalse(s.sawCommand("PASV"))
        assertTrue(s.sawCommand("XSHA256"))
    }

    @Test fun credentialsInUrlAreUsedButNeverReachTheJournalOrEvents() {
        val s = server()
        val dir = TestSupport.tempDir()
        val events = TestSupport.Events()
        val r = TestSupport.download(FtpEngine(), "ftp://alice:s3cret-Pa55@127.0.0.1:${s.port}/pub/file.bin", dir, events = events)
        assertEquals(DownloadStatus.COMPLETE, r.download.status)
        val journalBytes = File(dir, "journal").listFiles()!!.joinToString("") { String(it.readBytes(), Charsets.ISO_8859_1) }
        assertFalse(journalBytes.contains("s3cret-Pa55"))
        assertFalse(journalBytes.contains("alice"))
        assertFalse(events.messages.any { it.contains("s3cret-Pa55") })
        assertFalse(RemoteTarget.parse("ftp://alice:s3cret-Pa55@h/x").toString().contains("s3cret"))
    }

    @Test fun droppedDataConnectionsAreRetriedFromTheOffset() {
        val s = server()
        s.dropAfterBytes = 100_000
        s.dropTransfers.set(5)
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(FtpEngine(), "ftp://127.0.0.1:${s.port}/pub/file.bin", dir, credentials = creds, expected = "sha256:" + TestSupport.sha256(data))
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertEquals(Integrity.VERIFIED, r.integrity)
        assertTrue(r.download.retries >= 1)
    }

    @Test fun pauseThenResumeContinuesFromTheJournal() {
        val s = server()
        s.throttleMsPerChunk = 60 // slow enough that a slow disk cannot let the file finish before the pause
        val dir = TestSupport.tempDir()
        val url = "ftp://127.0.0.1:${s.port}/pub/file.bin"
        val events = TestSupport.Events()
        val first = TestSupport.download(FtpEngine(), url, dir, credentials = creds, events = events) { d ->
            events.onProgressAt = 300_000L to { d.pause() }
        }
        assertEquals(DownloadStatus.PAUSED, first.download.status, first.download.message ?: "")
        s.throttleMsPerChunk = 0
        val second = TestSupport.download(FtpEngine(), url, dir, credentials = creds, expected = "sha256:" + TestSupport.sha256(data))
        assertEquals(DownloadStatus.COMPLETE, second.download.status, second.download.message ?: "")
        assertTrue(second.download.resumedFromBytes > 0, "resume must start from committed bytes")
        assertTrue(second.download.bytesReceived < data.size, "resume must not download everything again")
        assertEquals(Integrity.VERIFIED, second.integrity)
    }

    @Test fun changedRemoteFileIsNotResumed() {
        val s = server()
        s.throttleMsPerChunk = 60 // slow enough that a slow disk cannot let the file finish before the pause
        val dir = TestSupport.tempDir()
        val url = "ftp://127.0.0.1:${s.port}/pub/file.bin"
        val events = TestSupport.Events()
        val first = TestSupport.download(FtpEngine(), url, dir, credentials = creds, events = events) { d -> events.onProgressAt = 300_000L to { d.pause() } }
        assertEquals(DownloadStatus.PAUSED, first.download.status)
        s.throttleMsPerChunk = 0
        s.put("/pub/file.bin", TestSupport.bytes(data.size, seed = 7), mtime = "20260303030303")
        val second = TestSupport.download(FtpEngine(), url, dir, credentials = creds)
        assertEquals(DownloadStatus.FAILED, second.download.status)
        assertEquals(FailReason.RESOURCE_CHANGED, second.download.reason)
    }

    @Test fun pasvFallbackIgnoresTheAddressInTheReply() {
        val s = server()
        s.supportEpsv = false
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(FtpEngine(), "ftp://127.0.0.1:${s.port}/pub/file.bin", dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertTrue(s.sawCommand("PASV"))
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
    }

    @Test fun serverWithoutRestOrMdtmDownloadsAsOneStream() {
        val s = server()
        s.supportRest = false
        s.supportMdtm = false
        val info = FtpEngine().probe(RemoteTarget.parse("ftp://127.0.0.1:${s.port}/pub/file.bin"), creds)
        assertFalse(info.resumable)
        assertNull(info.validator)
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(FtpEngine(), "ftp://127.0.0.1:${s.port}/pub/file.bin", dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertEquals(1, s.count("RETR "))
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
    }

    @Test fun utf8FileNamesRoundTrip() {
        val s = server()
        val small = TestSupport.bytes(70_000, 3)
        s.put("/عربي/ملف تجربة.bin", small)
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(FtpEngine(), "ftp://127.0.0.1:${s.port}/%D8%B9%D8%B1%D8%A8%D9%8A/%D9%85%D9%84%D9%81%20%D8%AA%D8%AC%D8%B1%D8%A8%D8%A9.bin", dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(small, File(dir, "out.bin").readBytes())
        val listing = FtpEngine().list(RemoteTarget.parse("ftp://127.0.0.1:${s.port}/%D8%B9%D8%B1%D8%A8%D9%8A"), creds)
        assertEquals(listOf("ملف تجربة.bin"), listing.entries.map { it.name })
    }

    @Test fun wrongPasswordFailsOnceAndIsNeverTraced() {
        val s = server()
        val trace = Collections.synchronizedList(ArrayList<String>())
        val engine = FtpEngine(trace = { trace += it })
        val bad = Credentials.Password("alice", "wrong-Secret-77".toCharArray())
        val target = RemoteTarget.parse("ftp://127.0.0.1:${s.port}/pub/file.bin")
        val e = assertThrows(AuthFailedException::class.java) { engine.probe(target, bad) }
        assertFalse(e.message!!.contains("wrong-Secret-77"))
        assertTrue(trace.any { it == "> PASS ****" })
        assertFalse(trace.any { it.contains("wrong-Secret-77") })
        assertFalse(bad.toString().contains("wrong") || bad.toString().contains("alice"))
        val before = s.controlConnections.get()
        val r = TestSupport.download(engine, "ftp://127.0.0.1:${s.port}/pub/file.bin", TestSupport.tempDir(), credentials = bad)
        assertEquals(DownloadStatus.FAILED, r.download.status)
        assertEquals(1, s.controlConnections.get() - before, "a refused login must not be retried in a loop")
    }

    @Test fun anonymousLoginAndMissingFile() {
        val s = server()
        s.allowAnonymous = true
        val engine = FtpEngine()
        assertEquals(data.size.toLong(), engine.probe(RemoteTarget.parse("ftp://127.0.0.1:${s.port}/pub/file.bin"), Credentials.Anonymous).size)
        assertThrows(RemoteNotFoundException::class.java) { engine.probe(RemoteTarget.parse("ftp://127.0.0.1:${s.port}/pub/none.bin"), Credentials.Anonymous) }
        assertTrue(engine.probe(RemoteTarget.parse("ftp://127.0.0.1:${s.port}/pub"), Credentials.Anonymous).isDirectory)
        val r = TestSupport.download(engine, "ftp://127.0.0.1:${s.port}/pub/none.bin", TestSupport.tempDir())
        assertEquals(DownloadStatus.FAILED, r.download.status)
    }

    @Test fun explicitTlsEncryptsControlAndDataChannels() {
        val s = server()
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(FtpEngine(tls = trusted()), "ftpes://localhost:${s.port}/pub/file.bin", dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
        assertTrue(s.sawCommand("AUTH TLS"))
        assertTrue(s.sawCommand("PROT P"))
        assertTrue(s.tlsDataConnections.get() >= 1)
        assertEquals(0, s.plainDataAfterProtP.get())
    }

    @Test fun implicitTlsWorks() {
        val s = server(implicit = true)
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(FtpEngine(tls = trusted()), "ftps://localhost:${s.port}/pub/file.bin", dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
        assertFalse(s.sawCommand("AUTH TLS"))
    }

    @Test fun untrustedCertificateIsRefusedBeforeAnyCredentialIsSent() {
        val s = server()
        // Platform trust store: the self-signed test certificate is not in it.
        assertThrows(TlsValidationException::class.java) { FtpEngine().probe(RemoteTarget.parse("ftpes://localhost:${s.port}/pub/file.bin"), creds) }
        assertFalse(s.sawCommand("USER"))
        assertTrue(s.passwordsSeen.isEmpty())
        val before = s.controlConnections.get()
        var task: com.powerfast.protocols.EngineDownload? = null
        val r = TestSupport.download(FtpEngine(), "ftpes://localhost:${s.port}/pub/file.bin", TestSupport.tempDir(), credentials = creds) { task = it }
        assertEquals(DownloadStatus.FAILED, r.download.status)
        assertTrue(s.passwordsSeen.isEmpty())
        assertEquals(1, s.controlConnections.get() - before, "an untrusted server is not contacted again and again")
        assertTrue(task!!.refusal is TlsValidationException)
    }

    @Test fun certificateForAnotherHostNameIsRefused() {
        val s = server()
        // The certificate is trusted but names "localhost" only; 127.0.0.1 is not in it.
        assertThrows(TlsValidationException::class.java) { FtpEngine(tls = trusted()).probe(RemoteTarget.parse("ftpes://127.0.0.1:${s.port}/pub/file.bin"), creds) }
        assertTrue(s.passwordsSeen.isEmpty())
    }

    @Test fun serverRefusingTlsGetsNoCredentials() {
        val s = server()
        s.supportAuthTls = false
        val e = assertThrows(IOException::class.java) { FtpEngine(tls = trusted()).probe(RemoteTarget.parse("ftpes://localhost:${s.port}/pub/file.bin"), creds) }
        assertTrue(e.message!!.contains("AUTH TLS"))
        assertFalse(s.sawCommand("USER"))
    }

    @Test fun listingsDropUnsafeNames() {
        val s = server()
        s.put("/pub/sub/inner.txt", ByteArray(10))
        s.extraListLines["/pub"] = listOf(
            "type=file;size=5;modify=20260101000000; ../../etc/passwd",
            "type=file;size=5;modify=20260101000000; a/b.txt",
            "type=file;size=5;modify=20260101000000; ..",
            "type=file;size=5;modify=20260101000000; evil\\x.txt",
        )
        val target = RemoteTarget.parse("ftp://127.0.0.1:${s.port}/pub")
        val l = FtpEngine().list(target, creds)
        assertEquals(setOf("file.bin", "sub"), l.entries.map { it.name }.toSet())
        assertEquals(3, l.rejectedNames)
        assertTrue(l.entries.first { it.name == "sub" }.isDirectory)
        assertEquals(data.size.toLong(), l.entries.first { it.name == "file.bin" }.size)
        assertEquals("/pub/sub", target.child("sub").path)
        assertThrows(IOException::class.java) { target.child("../x") }

        s.supportMlsd = false
        s.extraListLines["/pub"] = listOf("-rw-r--r--   1 ftp      ftp      5 Jan 02 03:04 ../up.txt", "lrwxrwxrwx   1 ftp      ftp      5 Jan 02 03:04 link -> /etc/passwd")
        val l2 = FtpEngine().list(target, creds)
        assertEquals(setOf("file.bin", "sub", "link"), l2.entries.map { it.name }.toSet())
        assertEquals(1, l2.rejectedNames)
    }

    @Test fun commandInjectionThroughThePathIsRefused() {
        assertThrows(InvalidTargetException::class.java) { RemoteTarget.parse("ftp://h/a%0D%0ADELE%20x") }
        assertThrows(IOException::class.java) { FtpConnection.checkArgument("a\r\nDELE x") }
    }

    @Test fun socks5CarriesControlAndDataWithRemoteNameResolution() {
        val s = server()
        val proxy = TestSocks5Proxy("pu", "pp").also { closeables += it }
        val dir = TestSupport.tempDir()
        val engine = FtpEngine(route = ProxyRoute.Socks5("127.0.0.1", proxy.port, "pu", "pp"))
        val r = TestSupport.download(engine, "ftp://localhost:${s.port}/pub/file.bin", dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
        val targets = synchronized(proxy.targets) { proxy.targets.toList() }
        assertTrue(targets.contains("localhost:${s.port}"), "control connection must go through the proxy by name")
        assertEquals(s.controlConnections.get() + s.dataConnections.get(), targets.size, "every control and data connection must go through the proxy")
        assertTrue(targets.all { it.startsWith("localhost:") }, "the host name, not a locally resolved address, must reach the proxy")
    }

    @Test fun httpConnectProxyCarriesFtp() {
        val s = server()
        val proxy = TestHttpConnectProxy().also { closeables += it }
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(FtpEngine(route = ProxyRoute.Http("127.0.0.1", proxy.port)), "ftp://localhost:${s.port}/pub/file.bin", dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertEquals(s.controlConnections.get() + s.dataConnections.get(), proxy.targets.size)
    }

    @Test fun unusableProxyNeverFallsBackToADirectConnection() {
        val s = server()
        val target = RemoteTarget.parse("ftp://127.0.0.1:${s.port}/pub/file.bin")
        assertThrows(ProxyUnsupportedException::class.java) { FtpEngine(route = ProxyRoute.Socks4("127.0.0.1", 1)).probe(target, creds) }
        val refusing = TestHttpConnectProxy(refuseWith = 403).also { closeables += it }
        assertThrows(ProxyUnsupportedException::class.java) { FtpEngine(route = ProxyRoute.Http("127.0.0.1", refusing.port)).probe(target, creds) }
        // A dead proxy: connection refused, and still no direct connection.
        val dead = java.net.ServerSocket(0).let { val p = it.localPort; it.close(); p }
        assertThrows(IOException::class.java) { FtpEngine(route = ProxyRoute.Socks5("127.0.0.1", dead), connectTimeoutMs = 2000).probe(target, creds) }
        val r = TestSupport.download(FtpEngine(route = ProxyRoute.Socks4("127.0.0.1", 1)), target.redactedUrl, TestSupport.tempDir(), credentials = creds)
        assertEquals(DownloadStatus.FAILED, r.download.status)
        assertEquals(0, s.controlConnections.get(), "the server must never be contacted directly")
    }

    @Test fun rangedReadReturnsExactlyTheRequestedBytes() {
        val s = server()
        val read = FtpEngine().open(RemoteTarget.parse("ftp://127.0.0.1:${s.port}/pub/file.bin"), creds, offset = 1000, length = 5000)
        val got = read.use { it.stream.readBytes() }
        assertArrayEquals(data.copyOfRange(1000, 6000), got)
    }

    @Test fun replyParsersAcceptOnlyWellFormedValues() {
        assertEquals(50000, FtpConnection.parseEpsv("229 Entering Extended Passive Mode (|||50000|)"))
        assertNull(FtpConnection.parseEpsv("229 Entering Extended Passive Mode (|||70000|)"))
        assertEquals(4 * 256 + 1, FtpConnection.parsePasvPort("227 Entering Passive Mode (10,0,0,1,4,1)"))
        assertNull(FtpConnection.parsePasvPort("227 Entering Passive Mode (10,0,0,1,400,1)"))
        assertNull(FtpConnection.parseTimeVal("2026130100000"))
        assertEquals("f", FtpListParser.parseList("01-02-26  03:04PM                  12 f")!!.name)
        assertTrue(FtpListParser.parseList("01-02-26  03:04PM       <DIR>          d")!!.isDirectory)
    }
}
