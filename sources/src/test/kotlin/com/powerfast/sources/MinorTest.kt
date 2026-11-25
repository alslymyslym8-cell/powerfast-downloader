package com.powerfast.sources

import com.powerfast.plugins.net.SourceException
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Base64

class MinorTest {
    @Test
    fun thunderLinksDecodeToPlainUrlsOnly() {
        fun enc(s: String) = "thunder://" + Base64.getEncoder().encodeToString(s.toByteArray())
        assertEquals("https://files.example.org/a.zip", ThunderLink.decode(enc("AAhttps://files.example.org/a.zipZZ")))
        assertNull(ThunderLink.decode(enc("AAjavascript:alert(1)ZZ"))); assertNull(ThunderLink.decode(enc("https://x.example.org/")))
        assertNull(ThunderLink.decode("thunder://!!!")); assertNull(ThunderLink.decode("https://x.example.org/"))
    }

    @Test
    fun ed2kLinks() {
        val f = Ed2kLink.parse("ed2k://|file|My%20File.iso|734003200|0123456789ABCDEF0123456789abcdef|h=ABCD|/")!!
        assertEquals("My File.iso", f.name); assertEquals(734003200L, f.sizeBytes); assertEquals("0123456789abcdef0123456789abcdef", f.md4Hex); assertEquals("ABCD", f.aichRoot)
        assertNull(Ed2kLink.parse("ed2k://|file|x|12|nothex|/")); assertNull(Ed2kLink.parse("ed2k://|server|1.2.3.4|4661|/"))
    }

    @Test
    fun ipfsReferencesGatewayUrlsAndRawBlockVerification() {
        val block = "hello ipfs".toByteArray()
        val cid = Ipfs.rawCidOf(block)
        assertTrue(cid.startsWith("bafkrei"))
        assertTrue(Ipfs.verifyRawBlock(cid, block)); assertFalse(Ipfs.verifyRawBlock(cid, "tampered".toByteArray()))
        val c = Ipfs.decodeCid(cid)!!
        assertTrue(c.isRaw && c.isSha256 && c.version == 1)
        val v0 = Ipfs.decodeCid("QmYwAPJzv5CZsnA625s3Xf2nemtYgPpHdWEz79ojWnPbdG")!!
        assertEquals(0, v0.version); assertFalse(v0.isRaw); assertEquals(32, v0.digest.size)
        assertNull(Ipfs.decodeCid("not-a-cid")); assertNull(Ipfs.decodeCid("b0000"))
        val ref = Ipfs.parse("ipfs://$cid/dir/a.txt")!!
        assertEquals("https://ipfs.io/ipfs/$cid/dir/a.txt", Ipfs.gatewayUrl(ref))
        assertEquals("https://gw.example.org/ipfs/$cid/dir/a.txt?format=raw", Ipfs.gatewayUrl(ref, "https://gw.example.org/", raw = true))
        assertEquals(ref, Ipfs.parse("https://dweb.link/ipfs/$cid/dir/a.txt")); assertEquals(cid, Ipfs.parse("https://$cid.ipfs.dweb.link/")!!.root)
        val name = Ipfs.parse("ipns://docs.example.org/guide")!!
        assertTrue(name.ipns); assertEquals("https://ipfs.io/ipns/docs.example.org/guide", Ipfs.gatewayUrl(name))
        assertNull(Ipfs.parse("ipfs://$cid/../x")); assertNull(Ipfs.parse("ipfs://nope")); assertNull(Ipfs.parse("https://example.org/a"))
        assertThrows(IllegalArgumentException::class.java) { Ipfs.gatewayUrl(ref, "http://gw.example.org") }
    }

    @Test
    fun gopherRequestsAndMenus() {
        val r = Gopher.request("gopher://gopher.example.org/9/files/a%20b.zip")!!
        assertEquals("gopher.example.org", r.host); assertEquals(70, r.port); assertEquals('9', r.type); assertEquals("/files/a b.zip\r\n", r.line)
        assertEquals("\r\n", Gopher.request("gopher://gopher.example.org")!!.line)
        assertNull(Gopher.request("gopher://gopher.example.org/0/x%0D%0Asecond")); assertNull(Gopher.request("gopher://h.example.org:99999/1"))
        val menu = "iWelcome\tfake\t(NULL)\t0\r\n1Docs\t/docs\tgopher.example.org\t70\r\n9Tool\t/bin/tool.zip\tOther.Example.org\t7070\r\nbroken line\r\n.\r\n0After\t/x\th.example.org\t70\r\n"
        val items = Gopher.parseMenu(menu)
        assertEquals(listOf('i', '1', '9'), items.map { it.type })
        assertEquals("gopher://other.example.org:7070/9/bin/tool.zip", items[2].url); assertTrue(items[2].isDownloadable); assertFalse(items[1].isDownloadable)
    }

    @Test
    fun geminiHeadersAndLinks() {
        assertEquals(GeminiHeader(20, "text/gemini; lang=ar"), Gemini.header("20 text/gemini; lang=ar\r\n"))
        assertTrue(Gemini.header("31 gemini://x.example.org/new")!!.isRedirect); assertTrue(Gemini.header("60 cert needed")!!.needsClientCertificate)
        assertNull(Gemini.header("2 x")); assertNull(Gemini.header("200 x")); assertNull(Gemini.header("20" + " x".repeat(600)))
        val links = Gemini.links("# T\n=> /docs/a.gmi Docs\n```\n=> ignored\n```\n=>https://www.example.org/f.zip\n=>   rel.txt  A  label\n", "gemini://cap.example.org/dir/index.gmi")
        assertEquals(listOf("gemini://cap.example.org/docs/a.gmi" to "Docs", "https://www.example.org/f.zip" to null, "gemini://cap.example.org/dir/rel.txt" to "A  label"), links)
    }

    @Test
    fun nzbParsing() {
        val nzb = """<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE nzb PUBLIC "-//newzBin//DTD NZB 1.1//EN" "http://www.newzbin.com/DTD/nzb/nzb-1.1.dtd">
<nzb xmlns="http://www.newzbin.com/DTD/2003/nzb"><head><meta type="title">Linux ISO</meta><meta type="password">not-used</meta></head>
<file poster="a@example.org" date="1700000000" subject="[1/2] - &quot;distro.iso&quot; yEnc (1/3)"><groups><group>alt.binaries.test</group></groups>
<segments><segment bytes="100" number="3">c@example</segment><segment bytes="100" number="1">a@example</segment><segment bytes="5" number="x">bad</segment></segments></file>
<file subject="no quotes"><segments/></file></nzb>"""
        val n = NzbParser.parse(nzb.toByteArray())
        assertEquals("Linux ISO", n.meta["title"]); assertEquals(2, n.files.size)
        val f = n.files[0]
        assertEquals("distro.iso", f.fileName); assertEquals(listOf(1, 3), f.segments.map { it.number }); assertEquals(listOf(2), f.missingSegments()); assertEquals(200L, n.totalBytes)
        assertNull(n.files[1].fileName)
        assertThrows(SourceException::class.java) { NzbParser.parse("<rss/>".toByteArray()) }
        assertThrows(SourceException::class.java) { NzbParser.parse("""<!DOCTYPE nzb [<!ENTITY x SYSTEM "file:///etc/passwd">]><nzb>&x;</nzb>""".toByteArray()) }
    }

    @Test
    fun yencRoundTripCrcAndDamage() {
        val data = ByteArray(700) { (it * 31 + 7).toByte() } + byteArrayOf(0, 10, 13, 61, 46, -42 /* +42 = 0 */, (214 - 256).toByte())
        val enc = Yenc.encode(data, "bin file.dat", lineLength = 64)
        val part = Yenc.decode(enc)
        assertArrayEquals(data, part.data); assertEquals("bin file.dat", part.name); assertEquals(true, part.crcOk); assertEquals(data.size.toLong(), part.totalSize)
        val damaged = enc.copyOf(); damaged[60] = (damaged[60] + 1).toByte()
        assertEquals(false, Yenc.decode(damaged).crcOk)
        val text = String(enc, Charsets.ISO_8859_1)
        assertEquals("yenc-size", assertThrows(SourceException::class.java) { Yenc.decode(text.replace("=yend size=${data.size}", "=yend size=5").toByteArray(Charsets.ISO_8859_1)) }.code)
        assertEquals("yenc-invalid", assertThrows(SourceException::class.java) { Yenc.decode("hello".toByteArray()) }.code)
        val multi = "=ybegin part=2 line=128 size=10 name=x.bin\r\n=ypart begin=6 end=10\r\n" + String(ByteArray(5) { (it + 42).toByte() }, Charsets.ISO_8859_1) + "\r\n=yend size=5 part=2 pcrc32=515ad3cc\r\n"
        val p2 = Yenc.decode(multi.toByteArray(Charsets.ISO_8859_1))
        assertEquals(6L, p2.begin); assertEquals(10L, p2.end); assertEquals(2, p2.part); assertArrayEquals(byteArrayOf(0, 1, 2, 3, 4), p2.data); assertEquals(true, p2.crcOk)
    }

    @Test
    fun uudecode() {
        val (name, data) = Yenc.uudecode("begin 644 cat.txt\n#0V%T\n`\nend\n")
        assertEquals("cat.txt", name); assertEquals("Cat", String(data))
        assertThrows(SourceException::class.java) { Yenc.uudecode("begin 644 x\n#0V%T\n") }
    }
}
