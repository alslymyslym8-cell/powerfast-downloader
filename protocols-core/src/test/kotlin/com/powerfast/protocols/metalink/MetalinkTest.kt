package com.powerfast.protocols.metalink

import com.powerfast.core.engine.DownloadStatus
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.Integrity
import com.powerfast.protocols.ProtocolViolationException
import com.powerfast.protocols.SafeNames
import com.powerfast.protocols.TestSupport
import com.powerfast.protocols.UnsafeNameException
import com.powerfast.protocols.ftp.FakeFtpServer
import com.powerfast.protocols.ftp.FtpEngine
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.security.MessageDigest

class MetalinkTest {
    private fun hex(alg: String, b: ByteArray) = MessageDigest.getInstance(alg).digest(b).joinToString("") { "%02x".format(it) }

    private val v4 = """<?xml version="1.0" encoding="UTF-8"?>
<metalink xmlns="urn:ietf:params:xml:ns:metalink">
  <generator>test/1.0</generator>
  <origin dynamic="true">https://example.org/example.ext.meta4</origin>
  <file name="example.ext">
    <size>14471447</size>
    <identity>Example</identity>
    <version>1.0</version>
    <description>A description of the example file for download.</description>
    <hash type="sha-256">3d6fece8033d146d8611eab4f032df738c8c1283620fd02a1f2bfec6e27d590d</hash>
    <hash type="md5">05c7d97c0e3a16ffd09a6c1b5ba6c0e2</hash>
    <hash type="whirlpool">abcdef</hash>
    <signature mediatype="application/pgp-signature">-----BEGIN PGP SIGNATURE-----</signature>
    <url location="de" priority="1">ftp://ftp.example.com/example.ext</url>
    <url location="fr" priority="1">http://example.com/example.ext</url>
    <url location="us" priority="2">https://us.example.com/example.ext</url>
    <url priority="1">rsync://rsync.example.com/example.ext</url>
    <url>not a url</url>
    <metaurl mediatype="torrent" priority="2">http://example.com/example.ext.torrent</metaurl>
  </file>
  <file name="dir/second.bin"><url>https://example.com/second.bin</url></file>
  <file name="../../etc/passwd"><url>https://example.com/x</url></file>
  <file name="/abs/olute"><url>https://example.com/x</url></file>
  <file name="a\b"><url>https://example.com/x</url></file>
  <file name="nosource.bin"><size>1</size></file>
</metalink>"""

    @Test fun parsesMetalink4() {
        val m = MetalinkParser.parse(v4.toByteArray())
        assertEquals(MetalinkVersion.V4, m.version)
        assertEquals(listOf("example.ext", "dir/second.bin"), m.files.map { it.name })
        assertTrue(m.dynamic)
        assertEquals("https://example.org/example.ext.meta4", m.origin)
        val f = m.files[0]
        assertEquals(14471447L, f.size)
        assertEquals(listOf("SHA-256", "MD5"), f.hashes.map { it.algorithm })
        assertTrue(f.hasSignature)
        assertEquals(4, f.sources.size)
        assertEquals("torrent", f.metaUrls.single().mediaType)
        assertEquals("1.0", f.version)
        // Three unsafe names, one file without a source, one bad URL: all reported, none silently lost.
        assertEquals(5, m.rejected.size, m.rejected.toString())
    }

    @Test fun mirrorPlanOrdersSourcesAndPicksTheStrongestHash() {
        val f = MetalinkParser.parse(v4.toByteArray()).files[0]
        val plan = MirrorPlan(f, setOf("http", "https", "ftp"), preferredLocation = "FR")
        assertEquals(listOf("http://example.com/example.ext", "ftp://ftp.example.com/example.ext", "https://us.example.com/example.ext"), plan.sources.map { it.url })
        assertEquals(listOf("rsync"), plan.skipped.map { it.first })
        assertEquals("sha256:3d6fece8033d146d8611eab4f032df738c8c1283620fd02a1f2bfec6e27d590d", plan.checksumSpec)
        assertFalse(plan.weakHashOnly)
        assertEquals("ftp://ftp.example.com/example.ext", plan.next(setOf("http://example.com/example.ext"))!!.url)
        assertNull(plan.next(plan.sources.map { it.url }.toSet()))
        val noPreference = MirrorPlan(f, setOf("http", "https", "ftp"))
        assertEquals("ftp://ftp.example.com/example.ext", noPreference.sources[0].url)
    }

    @Test fun parsesMetalink3WithPieces() {
        val content = TestSupport.bytes(2500, 1)
        val pieceHashes = (0 until 3).map { hex("SHA-1", content.copyOfRange(it * 1000, minOf(2500, (it + 1) * 1000))) }
        val v3 = """<?xml version="1.0" encoding="UTF-8"?>
<metalink version="3.0" xmlns="http://www.metalinker.org/" type="dynamic" origin="http://example.org/f.metalink" generator="gen">
 <files><file name="f.bin">
  <size>2500</size>
  <verification>
   <hash type="md5">${hex("MD5", content)}</hash>
   <hash type="sha1">${hex("SHA-1", content)}</hash>
   <pieces length="1000" type="sha1">
    <hash piece="2">${pieceHashes[2]}</hash><hash piece="0">${pieceHashes[0]}</hash><hash piece="1">${pieceHashes[1]}</hash>
   </pieces>
  </verification>
  <resources maxconnections="2">
   <url type="http" location="us" preference="10">http://slow.example.com/f.bin</url>
   <url type="ftp" preference="100">ftp://fast.example.com/f.bin</url>
   <url type="bittorrent" preference="100">http://example.com/f.bin.torrent</url>
  </resources>
 </file></files>
</metalink>"""
        val m = MetalinkParser.parse(v3.toByteArray())
        assertEquals(MetalinkVersion.V3, m.version)
        assertTrue(m.dynamic)
        val f = m.files.single()
        val plan = MirrorPlan(f, setOf("http", "ftp"))
        assertEquals(listOf("ftp://fast.example.com/f.bin", "http://slow.example.com/f.bin"), plan.sources.map { it.url })
        assertEquals(2, plan.sources[0].maxConnections)
        assertEquals("sha1:" + hex("SHA-1", content), plan.checksumSpec)
        assertTrue(plan.weakHashOnly)
        assertEquals("torrent", f.metaUrls.single().mediaType)
        val pieces = plan.bestPieces!!
        assertEquals(pieceHashes, pieces.hashes)

        val local = File(TestSupport.tempDir(), "f.bin")
        local.writeBytes(content)
        assertEquals(emptyList<Int>(), PieceVerifier.badPieces(local, pieces))
        val damaged = content.copyOf().also { it[1500] = (it[1500] + 1).toByte() }
        local.writeBytes(damaged)
        assertEquals(listOf(1), PieceVerifier.badPieces(local, pieces))
        assertEquals(1000L..1999L, PieceVerifier.range(pieces, 1, 2500))
        local.writeBytes(content.copyOf(1200))
        assertEquals(listOf(1, 2), PieceVerifier.badPieces(local, pieces))
    }

    @Test fun hostileDocumentsAreRefused() {
        val xxe = """<?xml version="1.0"?><!DOCTYPE m [<!ENTITY x SYSTEM "file:///etc/passwd">]><metalink xmlns="urn:ietf:params:xml:ns:metalink"><file name="&x;"><url>http://e/x</url></file></metalink>"""
        assertThrows(ProtocolViolationException::class.java) { MetalinkParser.parse(xxe.toByteArray()) }
        assertThrows(ProtocolViolationException::class.java) { MetalinkParser.parse(xxe.toByteArray(Charsets.UTF_16)) }
        assertThrows(ProtocolViolationException::class.java) { MetalinkParser.parse("<metalink xmlns=\"urn:other\"/>".toByteArray()) }
        assertThrows(ProtocolViolationException::class.java) { MetalinkParser.parse("<html/>".toByteArray()) }
        assertThrows(ProtocolViolationException::class.java) { MetalinkParser.parse("not xml".toByteArray()) }
        val badPieces = """<metalink xmlns="urn:ietf:params:xml:ns:metalink"><file name="a"><size>10</size><pieces length="4" type="sha-1"><hash>zz</hash></pieces><url>http://e/a</url></file></metalink>"""
        val m = MetalinkParser.parse(badPieces.toByteArray())
        assertTrue(m.files.single().pieces.isEmpty())
        assertEquals(1, m.rejected.size)
    }

    @Test fun namesCannotLeaveTheDownloadFolder() {
        val root = TestSupport.tempDir()
        assertEquals(File(root.canonicalFile, "dir/second.bin").path, SafeNames.resolveInside(root, "dir/second.bin").path)
        for (bad in listOf("../x", "a/../../x", "/etc/passwd", "a//b", "a\\b", "C:x", "con", "a/./b", "x\u0000y", "trailing.", "‮gnp.exe")) {
            assertThrows(UnsafeNameException::class.java) { SafeNames.resolveInside(root, bad) }
        }
    }

    @Test fun downloadFallsBackToTheNextMirrorAndVerifiesTheHash() {
        val content = TestSupport.bytes(300_000, 21)
        FakeFtpServer().use { good ->
            FakeFtpServer().use { wrongContent ->
                good.allowAnonymous = true
                wrongContent.allowAnonymous = true
                good.put("/f.bin", content)
                wrongContent.put("/f.bin", TestSupport.bytes(300_000, 22)) // a mirror serving different bytes
                val dead = java.net.ServerSocket(0).let { val p = it.localPort; it.close(); p }
                val xml = """<metalink xmlns="urn:ietf:params:xml:ns:metalink"><file name="f.bin"><size>300000</size>
                    <hash type="sha-256">${hex("SHA-256", content)}</hash>
                    <url priority="1">ftp://127.0.0.1:$dead/f.bin</url>
                    <url priority="2">ftp://127.0.0.1:${wrongContent.port}/f.bin</url>
                    <url priority="3">ftp://127.0.0.1:${good.port}/f.bin</url>
                    </file></metalink>"""
                val plan = MirrorPlan.of(MetalinkParser.parse(xml.toByteArray()), FtpEngine().schemes).single()
                val dir = TestSupport.tempDir()
                val failed = LinkedHashSet<String>()
                val outcomes = ArrayList<String>()
                while (true) {
                    val source = plan.next(failed) ?: break
                    val attemptDir = File(dir, "try${failed.size}").apply { mkdirs() }
                    val r = TestSupport.download(FtpEngine(connectTimeoutMs = 2000), source.url, attemptDir, credentials = Credentials.Anonymous, expected = plan.checksumSpec, name = plan.file.name)
                    outcomes += "${r.download.status}/${r.integrity}"
                    if (r.download.status == DownloadStatus.COMPLETE && r.integrity == Integrity.VERIFIED) {
                        assertArrayEquals(content, File(attemptDir, "f.bin").readBytes())
                        break
                    }
                    failed += source.url
                }
                assertEquals(listOf("FAILED/NOT_CHECKED", "COMPLETE/MISMATCH", "COMPLETE/VERIFIED"), outcomes)
            }
        }
    }
}
