package com.powerfast.protocols.sftp

import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.FailReason
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.ProxyUnsupportedException
import com.powerfast.protocols.AuthFailedException
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.HostKeyRejectedException
import com.powerfast.protocols.Integrity
import com.powerfast.protocols.RangeNotSupportedException
import com.powerfast.protocols.RemoteNotFoundException
import com.powerfast.protocols.RemoteTarget
import com.powerfast.protocols.TestSocks5Proxy
import com.powerfast.protocols.TestSupport
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.security.KeyPairGenerator
import java.util.Base64
import java.util.Collections

class SshEngineTest {
    private val closeables = ArrayList<java.io.Closeable>()
    private val creds = Credentials.Password("alice", "s3cret-Pa55".toCharArray())
    private val data = TestSupport.bytes(1_500_000, 11)
    private val root = TestSupport.tempDir()

    private fun server(): TestSshServer {
        File(root, "pub").mkdirs()
        File(root, "pub/file.bin").writeBytes(data)
        File(root, "pub/file.bin").setLastModified(1_767_322_645_000L)
        return TestSshServer(root).also { closeables += it }
    }

    private fun engine(store: HostKeyStore = MemoryHostKeyStore(), route: ProxyRoute = ProxyRoute.Direct, accept: Boolean = true, asked: MutableList<String>? = null) =
        SshEngine(route, store, HostKeyPrompt { h, p, t, fp -> asked?.add("$h:$p $t $fp"); accept }).also { closeables += it }

    @AfterEach fun tearDown() { closeables.forEach { runCatching { it.close() } } }

    @Test fun firstUseAsksOnceWithTheFingerprintThenTrustsTheStoredKey() {
        val s = server()
        val storeFile = File(TestSupport.tempDir(), "known_hosts")
        val asked = Collections.synchronizedList(ArrayList<String>())
        val target = RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub/file.bin")
        val info = engine(FileHostKeyStore(storeFile), asked = asked).probe(target, creds)
        assertEquals(data.size.toLong(), info.size)
        assertEquals(1_767_322_645_000L, info.modifiedEpochMs)
        assertTrue(info.resumable)
        assertEquals(1, asked.size)
        assertTrue(asked[0].startsWith("127.0.0.1:${s.port} ecdsa-sha2-nistp256 SHA256:"), asked[0])
        // A new engine with the same store: the key is known, nobody is asked, and a "reject" prompt does not matter.
        val again = engine(FileHostKeyStore(storeFile), accept = false, asked = asked)
        assertEquals(data.size.toLong(), again.probe(target, creds).size)
        assertEquals(1, asked.size)
        assertEquals(1, FileHostKeyStore(storeFile).find("127.0.0.1", s.port).size)
        assertFalse(storeFile.readText().contains("s3cret"))
    }

    @Test fun unknownHostIsRefusedByDefaultBeforeAnyLogin() {
        val s = server()
        val target = RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub/file.bin")
        val e = assertThrows(HostKeyRejectedException::class.java) { engine(accept = false).probe(target, creds) }
        assertFalse(e.changed)
        assertTrue(e.message!!.contains("SHA256:"))
        assertEquals(0, s.passwordAttempts.get(), "no credential may be sent to an unverified host")
        val asked = Collections.synchronizedList(ArrayList<String>())
        var task: com.powerfast.protocols.EngineDownload? = null
        val r = TestSupport.download(engine(accept = false, asked = asked), target.redactedUrl, TestSupport.tempDir(), credentials = creds) { task = it }
        assertEquals(DownloadStatus.FAILED, r.download.status)
        assertEquals(0, s.passwordAttempts.get())
        assertEquals(1, asked.size, "a refused host is final: the user is asked once, not once per retry")
        assertTrue(task!!.refusal is HostKeyRejectedException)
    }

    @Test fun changedHostKeyIsAlwaysRefusedAndThePromptIsNotAsked() {
        val s = server()
        val store = MemoryHostKeyStore()
        val asked = Collections.synchronizedList(ArrayList<String>())
        val target = RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub/file.bin")
        engine(store, asked = asked).probe(target, creds)
        // Replace the stored key with another key of the same type: the server now "has a different key".
        val real = store.find("127.0.0.1", s.port).single()
        val other = TestSshServer(TestSupport.tempDir()).also { closeables += it }
        val probeStore = MemoryHostKeyStore()
        engine(probeStore).probe(RemoteTarget.parse("sftp://127.0.0.1:${other.port}/"), creds)
        val foreign = probeStore.find("127.0.0.1", other.port).single()
        store.remove("127.0.0.1", s.port)
        store.add(KnownHostKey("127.0.0.1", s.port, real.keyType, foreign.key))
        val before = s.passwordAttempts.get()
        val e = assertThrows(HostKeyRejectedException::class.java) { engine(store, asked = asked).probe(target, creds) }
        assertTrue(e.changed)
        assertEquals(1, asked.size, "a changed key must never be offered for acceptance")
        assertEquals(before, s.passwordAttempts.get())
    }

    @Test fun parallelSegmentsOverOneConnectionAndResumeAfterPause() {
        val s = server()
        val dir = TestSupport.tempDir()
        val url = "sftp://127.0.0.1:${s.port}/pub/file.bin"
        val store = MemoryHostKeyStore()
        val events = TestSupport.Events()
        val first = TestSupport.download(engine(store), url, dir, credentials = creds, events = events) { d -> events.onProgressAt = 200_000L to { d.pause() } }
        if (first.download.status == DownloadStatus.PAUSED) {
            val second = TestSupport.download(engine(store), url, dir, credentials = creds, expected = "sha256:" + TestSupport.sha256(data))
            assertEquals(DownloadStatus.COMPLETE, second.download.status, second.download.message ?: "")
            assertTrue(second.download.resumedFromBytes > 0)
            assertEquals(Integrity.VERIFIED, second.integrity)
        } else {
            assertEquals(DownloadStatus.COMPLETE, first.download.status, first.download.message ?: "")
        }
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
    }

    @Test fun segmentedDownloadIsByteExact() {
        val s = server()
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(engine(), "sftp://alice:s3cret-Pa55@127.0.0.1:${s.port}/pub/file.bin", dir, expected = "sha256:" + TestSupport.sha256(data))
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertEquals(Integrity.VERIFIED, r.integrity)
        assertTrue(r.download.segmentsAtEnd >= 2, "SFTP must be fetched as parallel ranged reads")
        assertEquals(1, s.passwordAttempts.get(), "all segments share one SSH connection")
        val journal = File(dir, "journal").listFiles()!!.joinToString("") { String(it.readBytes(), Charsets.ISO_8859_1) }
        assertFalse(journal.contains("s3cret-Pa55"))
    }

    @Test fun changedRemoteFileIsNotResumed() {
        val s = server()
        val dir = TestSupport.tempDir()
        val url = "sftp://127.0.0.1:${s.port}/pub/file.bin"
        val store = MemoryHostKeyStore()
        val events = TestSupport.Events()
        val first = TestSupport.download(engine(store), url, dir, credentials = creds, events = events) { d -> events.onProgressAt = 100_000L to { d.pause() } }
        if (first.download.status != DownloadStatus.PAUSED) return // the transfer was faster than the pause: nothing to resume
        File(root, "pub/file.bin").writeBytes(TestSupport.bytes(data.size, 99))
        File(root, "pub/file.bin").setLastModified(1_777_000_000_000L)
        val second = TestSupport.download(engine(store), url, dir, credentials = creds)
        assertEquals(DownloadStatus.FAILED, second.download.status)
        assertEquals(FailReason.RESOURCE_CHANGED, second.download.reason)
    }

    @Test fun rangedReadAndListing() {
        val s = server()
        File(root, "pub/sub").mkdirs()
        val e = engine()
        val target = RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub/file.bin")
        assertArrayEquals(data.copyOfRange(700_000, 700_000 + 4321), e.open(target, creds, 700_000, 4321).use { it.stream.readBytes() })
        assertArrayEquals(data.copyOfRange(data.size - 10, data.size), e.open(target, creds, data.size - 10L, null).use { it.stream.readBytes() })
        val l = e.list(RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub"), creds)
        assertEquals(setOf("file.bin", "sub"), l.entries.map { it.name }.toSet())
        assertTrue(l.entries.first { it.name == "sub" }.isDirectory)
        assertThrows(RemoteNotFoundException::class.java) { e.probe(RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub/none"), creds) }
        assertTrue(e.probe(RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub"), creds).isDirectory)
    }

    @Test fun wrongPasswordIsAnAuthFailureAndNotRetried() {
        val s = server()
        val bad = Credentials.Password("alice", "wrong-Secret-77".toCharArray())
        val target = RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub/file.bin")
        val e = assertThrows(AuthFailedException::class.java) { engine().probe(target, bad) }
        assertFalse(e.message!!.contains("wrong-Secret-77"))
        val perConnection = s.passwordAttempts.get()
        val r = TestSupport.download(engine(), target.redactedUrl, TestSupport.tempDir(), credentials = bad)
        assertEquals(DownloadStatus.FAILED, r.download.status)
        assertEquals(perConnection, s.passwordAttempts.get() - perConnection, "a refused login must not be retried in a loop: one connection only")
        assertThrows(AuthFailedException::class.java) { engine().probe(target, Credentials.Anonymous) }
    }

    @Test fun privateKeyLogin() {
        val s = server()
        val pair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        s.acceptedKey = pair.public
        val pem = "-----BEGIN PRIVATE KEY-----\n" + Base64.getMimeEncoder(64, "\n".toByteArray()).encodeToString(pair.private.encoded) + "\n-----END PRIVATE KEY-----\n"
        val key = Credentials.PrivateKey("alice", pem.toByteArray())
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(engine(), "sftp://127.0.0.1:${s.port}/pub/file.bin", dir, credentials = key)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
        assertEquals(0, s.passwordAttempts.get())
        assertFalse(key.toString().contains("BEGIN"))
        // A key the server does not know is an authentication failure.
        val otherPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        val otherPem = "-----BEGIN PRIVATE KEY-----\n" + Base64.getMimeEncoder(64, "\n".toByteArray()).encodeToString(otherPair.private.encoded) + "\n-----END PRIVATE KEY-----\n"
        assertThrows(AuthFailedException::class.java) { engine().probe(RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub/file.bin"), Credentials.PrivateKey("alice", otherPem.toByteArray())) }
    }

    @Test fun scpReadsAWholeFileAsOneStream() {
        val s = server()
        File(root, "pub/it's a file.bin").writeBytes(data.copyOf(300_000))
        val e = engine()
        val target = RemoteTarget.parse("scp://127.0.0.1:${s.port}/pub/file.bin")
        val info = e.probe(target, creds)
        assertEquals(data.size.toLong(), info.size)
        assertFalse(info.resumable)
        assertThrows(RangeNotSupportedException::class.java) { e.open(target, creds, 10, null) }
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(e, target.redactedUrl, dir, credentials = creds, expected = "sha256:" + TestSupport.sha256(data))
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertEquals(Integrity.VERIFIED, r.integrity)
        assertEquals(1, r.download.segmentsAtEnd)
        val quoted = e.open(RemoteTarget.parse("scp://127.0.0.1:${s.port}/pub/it's%20a%20file.bin"), creds).use { it.stream.readBytes() }
        assertArrayEquals(data.copyOf(300_000), quoted)
        assertThrows(RemoteNotFoundException::class.java) { e.probe(RemoteTarget.parse("scp://127.0.0.1:${s.port}/pub/none"), creds) }
    }

    @Test fun socks5ProxyCarriesSshByNameAndUnsupportedRoutesAreRefused() {
        val s = server()
        val proxy = TestSocks5Proxy().also { closeables += it }
        val dir = TestSupport.tempDir()
        val r = TestSupport.download(engine(route = ProxyRoute.Socks5("127.0.0.1", proxy.port)), "sftp://localhost:${s.port}/pub/file.bin", dir, credentials = creds)
        assertEquals(DownloadStatus.COMPLETE, r.download.status, r.download.message ?: "")
        assertArrayEquals(data, File(dir, "out.bin").readBytes())
        assertEquals(listOf("localhost:${s.port}"), synchronized(proxy.targets) { proxy.targets.toList() })
        val attempts = s.passwordAttempts.get()
        assertThrows(ProxyUnsupportedException::class.java) {
            engine(route = ProxyRoute.Socks4("127.0.0.1", 1)).probe(RemoteTarget.parse("sftp://127.0.0.1:${s.port}/pub/file.bin"), creds)
        }
        assertEquals(attempts, s.passwordAttempts.get(), "no direct connection when the proxy cannot be used")
    }
}
