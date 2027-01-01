package com.powerfast.protocols.webdav

import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.FailReason
import com.powerfast.protocols.AuthFailedException
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.Integrity
import com.powerfast.protocols.ProtocolViolationException
import com.powerfast.protocols.RemoteNotFoundException
import com.powerfast.protocols.RemoteTarget
import com.powerfast.protocols.TestSupport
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
import java.time.Instant

class WebDavEngineTest {
    private val closeables = ArrayList<java.io.Closeable>()
    private val creds = Credentials.Password("alice", "s3cret-Pa55".toCharArray())
    private val data = TestSupport.bytes(1_500_000, 5)

    private fun server() = TestDavServer().also { closeables += it; it.put("/dav/file.bin", data) }
    private fun engine(basicOverHttp: Boolean = false) = WebDavEngine(OkHttpPort(), allowBasicOverCleartext = basicOverHttp)

    @AfterEach fun tearDown() { closeables.forEach { runCatching { it.close() } } }

    @Test fun probeReadsSizeTimeValidatorAndRangeSupport() {
        val s = server()
        val info = engine().probe(RemoteTarget.parse("dav://127.0.0.1:${s.port}/dav/file.bin"), Credentials.Anonymous)
        assertEquals(data.size.toLong(), info.size)
        assertEquals(Instant.parse("2026-01-02T03:04:05Z").toEpochMilli(), info.modifiedEpochMs)
        assertTrue(info.resumable)
        assertTrue(info.validator!!.startsWith("\""))
        assertTrue(engine().probe(RemoteTarget.parse("dav://127.0.0.1:${s.port}/dav"), Credentials.Anonymous).isDirectory)
        assertThrows(RemoteNotFoundException::class.java) { engine().probe(RemoteTarget.parse("dav://127.0.0.1:${s.port}/dav/none"), Credentials.Anonymous) }
    }

    @Test fun segmentedDownloadWithDigestAuth() {
        val s = server()
        s.auth = TestDavServer.Auth.DIGEST_MD5
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(engine(), "dav://127.0.0.1:${s.port}/dav/file.bin", dir, credentials = creds, expected = "sha256:" + TestSupport.sha256(data))
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertEquals(Integrity.VERIFIED, r.integrity)
        assertTrue(r.download.segmentsAtEnd >= 2)
        assertEquals(1, s.unauthorized.get(), "one challenge, then the nonce is reused with a rising counter")
        assertTrue(s.authorizationHeaders.all { it.startsWith("Digest ") })
        assertFalse(s.authorizationHeaders.any { it.contains("s3cret-Pa55") })
        assertTrue(s.requests.count { it.startsWith("GET") && it.contains("[bytes=") } >= 4)
    }

    @Test fun sha256DigestIsPreferredOverBasic() {
        val s = server()
        s.auth = TestDavServer.Auth.DIGEST_SHA256
        val info = engine().probe(RemoteTarget.parse("dav://alice:s3cret-Pa55@127.0.0.1:${s.port}/dav/file.bin"), Credentials.Anonymous)
        assertEquals(data.size.toLong(), info.size)
        assertTrue(s.authorizationHeaders.isNotEmpty() && s.authorizationHeaders.all { it.startsWith("Digest ") && it.contains("algorithm=SHA-256") })
    }

    @Test fun basicOverPlainHttpIsRefusedUnlessTheUserAllowsIt() {
        val s = server()
        s.auth = TestDavServer.Auth.BASIC
        val target = RemoteTarget.parse("dav://127.0.0.1:${s.port}/dav/file.bin")
        val e = assertThrows(AuthFailedException::class.java) { engine().probe(target, creds) }
        assertTrue(e.message!!.contains("unencrypted"))
        assertTrue(s.authorizationHeaders.isEmpty(), "the password must not have been sent")
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(engine(basicOverHttp = true), target.redactedUrl, dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
    }

    @Test fun wrongPasswordFailsWithoutARetryLoop() {
        val s = server()
        s.auth = TestDavServer.Auth.DIGEST_MD5
        val bad = Credentials.Password("alice", "wrong-Secret-77".toCharArray())
        val target = RemoteTarget.parse("dav://127.0.0.1:${s.port}/dav/file.bin")
        assertThrows(AuthFailedException::class.java) { engine().probe(target, bad) }
        assertThrows(AuthFailedException::class.java) { engine().probe(target, Credentials.Anonymous) }
        val before = s.requests.size
        val r = TestSupport.download(engine(), target.redactedUrl, TestSupport.tempDir(), credentials = bad)
        assertEquals(DownloadStatus.FAILED, r.download.status)
        assertTrue(s.requests.size - before <= 4, "a refused login must not be retried in a loop")
    }

    @Test fun pauseResumeAndChangedFile() {
        val s = server()
        s.throttleMsPerChunk = 60 // slow enough that a slow disk cannot let the file finish before the pause
        val dir = TestSupport.tempDir()
        val url = "dav://127.0.0.1:${s.port}/dav/file.bin"
        val events = TestSupport.Events()
        val first = TestSupport.download(engine(), url, dir, events = events) { d -> events.onProgressAt = 300_000L to { d.pause() } }
        assertEquals(DownloadStatus.PAUSED, first.download.status, first.download.message ?: "")
        s.throttleMsPerChunk = 0
        val second = TestSupport.download(engine(), url, dir, expected = "sha256:" + TestSupport.sha256(data))
        assertEquals(DownloadStatus.COMPLETE, second.download.status, second.download.message ?: "")
        assertTrue(second.download.resumedFromBytes > 0)
        assertEquals(Integrity.VERIFIED, second.integrity)

        val dir2 = TestSupport.tempDir()
        s.throttleMsPerChunk = 60 // slow enough that a slow disk cannot let the file finish before the pause
        val events2 = TestSupport.Events()
        val third = TestSupport.download(engine(), url, dir2, events = events2) { d -> events2.onProgressAt = 300_000L to { d.pause() } }
        assertEquals(DownloadStatus.PAUSED, third.download.status)
        s.throttleMsPerChunk = 0
        s.files["/dav/file.bin"]!!.data = TestSupport.bytes(data.size, 77)
        s.files["/dav/file.bin"]!!.modified = Instant.parse("2026-03-03T03:03:03Z")
        val fourth = TestSupport.download(engine(), url, dir2)
        assertEquals(DownloadStatus.FAILED, fourth.download.status)
        assertEquals(FailReason.RESOURCE_CHANGED, fourth.download.reason)
    }

    @Test fun serverWithoutRangesOrPropfindIsOneStream() {
        val s = server()
        s.supportRange = false
        s.supportPropfind = false
        val info = engine().probe(RemoteTarget.parse("http://127.0.0.1:${s.port}/dav/file.bin"), Credentials.Anonymous)
        assertFalse(info.resumable)
        assertEquals(data.size.toLong(), info.size)
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(engine(), "http://127.0.0.1:${s.port}/dav/file.bin", dir)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertEquals(1, r.download.segmentsAtEnd)
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
    }

    @Test fun listingKeepsOnlySafeDirectChildren() {
        val s = server()
        s.put("/dav/sub/inner.txt", ByteArray(3))
        s.put("/dav/ملف عربي.bin", ByteArray(7))
        s.extraResponses = listOf("/etc/passwd", "/dav/../secret", "/dav/sub/inner.txt", "/dav/a%2Fb", "http://other.example/dav/x.bin", "/dav/..%2F..%2Fup").joinToString("") {
            "<D:response><D:href>$it</D:href><D:propstat><D:prop><D:resourcetype/><D:getcontentlength>1</D:getcontentlength></D:prop><D:status>HTTP/1.1 200 OK</D:status></D:propstat></D:response>"
        }
        val l = engine().list(RemoteTarget.parse("dav://127.0.0.1:${s.port}/dav/"), Credentials.Anonymous)
        assertEquals(setOf("file.bin", "sub", "ملف عربي.bin", "x.bin"), l.entries.map { it.name }.toSet())
        assertEquals(5, l.rejectedNames)
        assertTrue(l.entries.first { it.name == "sub" }.isDirectory)
        assertEquals(7L, l.entries.first { it.name == "ملف عربي.bin" }.size)
    }

    @Test fun xmlWithDoctypeIsRefused() {
        val evil = "<?xml version=\"1.0\"?><!DOCTYPE x [<!ENTITY e SYSTEM \"file:///etc/passwd\">]><D:multistatus xmlns:D=\"DAV:\"><D:response><D:href>/&e;</D:href></D:response></D:multistatus>"
        assertThrows(ProtocolViolationException::class.java) { WebDavEngine.parseMultistatus(evil.toByteArray()) }
        assertThrows(ProtocolViolationException::class.java) { WebDavEngine.parseMultistatus("<html/>".toByteArray()) }
    }

    @Test fun authHeaderParsingAndDigestVector() {
        val c = HttpAuth.parseChallenges(listOf("Digest realm=\"a, b\", qop=\"auth, auth-int\", nonce=\"n\", algorithm=SHA-256, Basic realm=\"r\"", "Negotiate"))
        assertEquals(listOf("Digest", "Basic", "Negotiate"), c.map { it.scheme })
        assertEquals("a, b", c[0].params["realm"])
        assertEquals("SHA-256", HttpAuth.digestAlgorithm(c[0]))
        assertNull(HttpAuth.digestAlgorithm(AuthChallenge("Digest", mapOf("algorithm" to "SHA-512-256"))))
        assertFalse(HttpAuth.digestUsable(AuthChallenge("Digest", mapOf("nonce" to "n", "qop" to "auth-int"))))
        // RFC 7616 §3.9.1 example (MD5).
        val ch = AuthChallenge("Digest", mapOf("realm" to "http-auth@example.org", "qop" to "auth, auth-int", "algorithm" to "MD5",
            "nonce" to "7ypf/xlj9XXwfDPEoM4URrv/xwf94BcCAzFZH4GiTo0v", "opaque" to "FQhe/qaU925kfnzjCev0ciny7QMkPqMAFRtzCUYo5tdS"))
        val header = HttpAuth.digest(ch, "Mufasa", "Circle of Life".toCharArray(), "GET", "/dir/index.html", 1, "f2/wE4q74E6zIJEtWaHKaf5wv/H5QzzpXusqGemxURZJ")
        assertTrue(header.contains("response=\"8ca523f5e9506fed4657c9700eebdbec\""), header)
        assertNotNull(HttpAuth.newCnonce())
    }
}
