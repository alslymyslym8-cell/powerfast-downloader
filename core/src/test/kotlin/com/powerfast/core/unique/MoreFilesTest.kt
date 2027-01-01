package com.powerfast.core.unique

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.util.Random
import java.util.zip.ZipInputStream

class MoreFilesTest {
    private class Mem(var data: ByteArray) : Blocks, RangeReader {
        var opened = 0
        var breakAfter = Int.MAX_VALUE
        override val size get() = data.size.toLong()
        override fun read(position: Long, into: ByteArray, offset: Int, length: Int): Int { if (position >= data.size) return -1; val n = minOf(length, data.size - position.toInt()); data.copyInto(into, offset, position.toInt(), position.toInt() + n); return n }
        override fun write(position: Long, from: ByteArray, offset: Int, length: Int) { if (position + length > data.size) data = data.copyOf((position + length).toInt()); from.copyInto(data, position.toInt(), offset, offset + length) }
        override fun open(from: Long, length: Long): InputStream {
            opened++
            val s = ByteArrayInputStream(data, from.toInt(), length.toInt())
            return object : InputStream() {
                var n = 0
                override fun read() = throw UnsupportedOperationException()
                override fun read(b: ByteArray, off: Int, len: Int): Int { if (n >= breakAfter) throw IOException("cut"); return s.read(b, off, minOf(len, 1000)).also { n += it } }
            }
        }
    }

    private fun random(n: Int, seed: Long) = ByteArray(n).also { Random(seed).nextBytes(it) }
    private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }

    @Test fun `neighbouring reads share one request and a cut connection continues`() {
        val m = Mem(random(300_000, 1)).apply { breakAfter = 120_000 }
        val f = ForwardReader(m, pauseMs = 0)
        val out = ByteArrayOutputStream()
        for (i in 0 until 30) out.write(f.read(i * 10_000L + 100, 9_000))
        assertArrayEquals((0 until 30).flatMap { i -> m.data.slice(i * 10_000 + 100 until i * 10_000 + 9_100) }.toByteArray(), out.toByteArray())
        assertTrue(m.opened <= 4, "requests: ${m.opened}")
        m.breakAfter = 0
        assertThrows(IOException::class.java) { ForwardReader(m, pauseMs = 0).read(0, 10) }
    }

    @Test fun `tar archives written by gnu tar are read from a stream`() {
        for (format in listOf("gnu", "pax", "ustar")) {
            val b = javaClass.getResourceAsStream("/unique/$format.tar.gz")!!.use { java.util.zip.GZIPInputStream(it).readBytes() }
            val t = TarStream(ByteArrayInputStream(b))
            val got = LinkedHashMap<String, String?>()
            while (true) { val e = t.next() ?: break; got[e.name] = if (e.isFile && !e.name.endsWith("skip.txt")) ByteArrayOutputStream().also { t.copyTo(it) }.toString("UTF-8") else null }
            val long = "d/" + "long".repeat(if (format == "ustar") 20 else 40) + ".txt"
            assertEquals(mapOf("d/a.txt" to "one\n", "d/skip.txt" to null, "d/ملف.txt" to "عربي\n", long to "deep\n", "d/" to null), got.toSortedMap().toMap(), format)
        }
        assertThrows(IOException::class.java) { TarStream(ByteArrayInputStream(random(2048, 3))).next() }
    }

    @Test fun md4() {
        assertEquals("31d6cfe0d16ae931b73c59d7e0c089c0", hex(Md4.hash(ByteArray(0))))
        assertEquals("d79e1c308aa5bbcdeea8ed63df412da9", hex(Md4.hash("abcdefghijklmnopqrstuvwxyz".toByteArray())))
        assertEquals("e33b4ddc9c38f2199c3e7b164fcc0536", hex(Md4.hash("12345678901234567890123456789012345678901234567890123456789012345678901234567890".toByteArray())))
    }

    /** Writes what zsyncmake writes, from the format description. */
    private fun zsync(b: ByteArray, bs: Int, row: Int, weak: Int, strong: Int): ByteArray {
        val o = ByteArrayOutputStream()
        o.write("zsync: 0.6.2\nFilename: x\nBlocksize: $bs\nLength: ${b.size}\nHash-Lengths: $row,$weak,$strong\nURL: x\nSHA-1: ${hex(MessageDigest.getInstance("SHA-1").digest(b))}\n\n".toByteArray())
        for (at in b.indices step bs) {
            val k = b.copyOfRange(at, minOf(at + bs, b.size)).copyOf(bs)
            var a = 0; var s = 0
            for (i in k.indices) { a += k[i].toInt() and 0xFF; s += (bs - i) * (k[i].toInt() and 0xFF) }
            o.write(byteArrayOf((a shr 8).toByte(), a.toByte(), (s shr 8).toByte(), s.toByte()).copyOfRange(4 - weak, 4))
            o.write(Md4.hash(k).copyOf(strong))
        }
        return o.toByteArray()
    }

    @Test fun `zsync reuses blocks that moved`() {
        val old = random(900_000, 5)
        val new = old.copyOfRange(0, 200_000) + random(777, 6) + old.copyOfRange(200_000, 600_000) + old.copyOfRange(650_003, 900_000)
        for ((row, weak, strong) in listOf(Triple(1, 4, 16), Triple(2, 2, 5), Triple(2, 3, 4))) {
            val z = Zsync.parse(zsync(new, 2048, row, weak, strong))
            val p = z.plan(Mem(old))
            assertTrue(p.fetched < 4 * 2048 + 777, "fetched ${p.fetched}")
            val out = Mem(ByteArray(0))
            for (q in p.parts) out.write(q.at, if (q.oldAt != null) old else new, (q.oldAt ?: q.at).toInt(), q.length.toInt())
            assertArrayEquals(new, out.data)
            assertEquals(z.sha1, AppDelta.hash(out, "SHA-1"))
        }
        assertThrows(IOException::class.java) { Zsync.parse("<html>\n\n".toByteArray()) }
    }

    @Test fun `zoomable pictures are described in three formats`() {
        val dzi = DeepZoom.parse("https://x.org/a/pic.dzi?k=1", """<Image TileSize="254" Overlap="1" Format="png"><Size Width="1000" Height="600"/></Image>""")
        assertEquals(4 to 3, dzi.cols to dzi.rows)
        dzi.row(1)[3].let { assertEquals(listOf("https://x.org/a/pic_files/10/3_1.png?k=1", 761, 253, 239, 256), listOf(it.url, it.x, it.y, it.width, it.height)) }
        val zoom = DeepZoom.parse("https://x.org/z/ImageProperties.xml", """<IMAGE_PROPERTIES WIDTH="9372" HEIGHT="8508" NUMTILES="1701" TILESIZE="256"/>""")
        assertEquals(37 to 34, zoom.cols to zoom.rows)
        // 1701 tiles in total, so the last one has number 1700.
        assertEquals("https://x.org/z/TileGroup6/6-36-33.jpg", zoom.row(33).last().url)
        assertEquals("https://x.org/z/TileGroup1/6-0-0.jpg", zoom.row(0).first().url)
        val v2 = DeepZoom.parse("https://x.org/i/id%2F1/info.json", """{"@context":"http://iiif.io/api/image/2/context.json","@id":"http://inner/1","width":1500,"height":900,"tiles":[{"width":1024,"scaleFactors":[1,2]}]}""")
        assertEquals(listOf("https://x.org/i/id%2F1/0,0,1024,900/1024,/0/default.jpg", "https://x.org/i/id%2F1/1024,0,476,900/476,/0/default.jpg"), v2.row(0).map { it.url })
        val v3 = DeepZoom.parse("https://x.org/3/info.json", """{"@context":"http://iiif.io/api/image/3/context.json","width":100,"height":50}""")
        assertEquals("https://x.org/3/0,0,100,50/100,50/0/default.jpg", v3.row(0).single().url)
        assertThrows(IOException::class.java) { DeepZoom.parse("https://x.org/a.dzi", "<html></html>") }
        assertTrue(DeepZoom.isDescription("https://a/b/info.json?x") && !DeepZoom.isDescription("https://a/b/info.html"))
    }

    @Test fun `png lines give the same picture back`() {
        val w = 701; val h = 333
        val rgb = random(w * h * 3, 9)
        val o = ByteArrayOutputStream()
        PngWriter(o, w, h).run { for (y in 0 until h) line(rgb, y * w * 3) }
        val i = javax.imageio.ImageIO.read(ByteArrayInputStream(o.toByteArray()))
        assertEquals(w to h, i.width to i.height)
        for (y in 0 until h step 7) for (x in 0 until w) { val p = (y * w + x) * 3; assertEquals(((rgb[p].toInt() and 255) shl 16) or ((rgb[p + 1].toInt() and 255) shl 8) or (rgb[p + 2].toInt() and 255), i.getRGB(x, y) and 0xFFFFFF) }
    }

    @Test fun `look-alike pictures are found, different ones are not`() {
        fun grey(seed: Long, noise: Int) = Random(seed).let { r -> val q = Random(seed + 99); IntArray(81) { (r.nextInt(200) + 20 + if (noise > 0) q.nextInt(noise) - noise / 2 else 0) } }
        fun e(n: String, seed: Long, noise: Int = 0, video: Long = 0) = LookAlike.Entry(n, List(if (video > 0) 3 else 1) { LookAlike.print(grey(seed + it * 50, noise))!! }, video)
        val g = LookAlike.groups(listOf(e("a", 1), e("b", 2), e("a small", 1, 6), e("film", 10, video = 60_000), e("film long", 10, video = 90_000), e("film copy", 10, 5, video = 60_400), e("c", 3)))
        assertEquals(listOf(listOf("a", "a small"), listOf("film", "film copy")), g)
        assertNull(LookAlike.print(IntArray(81) { 100 }))
    }

    @Test fun `time proof written by the reference library is read, upgraded and written back`() {
        val b = javaClass.getResourceAsStream("/unique/sample.ots")!!.use { it.readBytes() }
        val p = TimeProof.parse(b)
        assertArrayEquals(b, p.toBytes())
        assertEquals(listOf("https://a.pool.opentimestamps.org"), p.waiting().map { it.server })
        assertEquals(listOf(358391L), p.blocks())
        val w = p.waiting().single()
        // append "xy", sha256, bitcoin block 900000
        val claim = byteArrayOf(0, 0x05, 0x88.toByte(), 0x96.toByte(), 0x0d, 0x73, 0xd7.toByte(), 0x19, 0x01, 3, 0xA0.toByte(), 0xF7.toByte(), 0x36)
        p.upgrade(w, byteArrayOf(0xF0.toByte(), 2, 'x'.code.toByte(), 'y'.code.toByte(), 8) + claim)
        assertEquals(setOf(358391L, 900_000L), TimeProof.parse(p.toBytes()).blocks().toSet())
        assertTrue(p.waiting().isEmpty())

        val hash = MessageDigest.getInstance("SHA-256").digest("file".toByteArray())
        val made = TimeProof.create(hash, ByteArray(16) { 7 }, listOf(claim, byteArrayOf(1), byteArrayOf(8) + claim))
        assertEquals(listOf(900_000L, 900_000L), TimeProof.parse(made.toBytes()).blocks())
        assertThrows(IOException::class.java) { TimeProof.create(hash, ByteArray(16), listOf(byteArrayOf(5))) }
    }

    @Test fun `a saved page is one html file and a zip`() {
        val png = random(40_000, 4)
        val b64 = java.util.Base64.getMimeEncoder().encodeToString(png)
        val mht = listOf(
            "From: <Saved by Blink>", "MIME-Version: 1.0", "Content-Type: multipart/related;", "\ttype=\"text/html\";", "\tboundary=\"----X\"", "", "",
            "------X", "Content-Type: text/html", "Content-ID: <f@b>", "Content-Transfer-Encoding: quoted-printable", "Content-Location: https://x.org/p/", "",
            "<html><head><title>=D8=B3</title><link rel=3D\"stylesheet\" href=3D\"https://x.org/s.css?a=3D1&amp;b=3D2\"><script>bad()</script></head><body><a href=3D\"https://x.org/i.png\">l</a><img src=3D\"../i.=", "png\"></body></html>",
            "------X", "Content-Type: text/css", "Content-Transfer-Encoding: binary", "Content-Location: https://x.org/s.css?a=1&b=2", "", "body{background:url(\"i.png\")}",
            "------X", "Content-Type: image/png", "Content-Transfer-Encoding: base64", "Content-Location: https://x.org/i.png", "", b64, "------X--", "",
        ).joinToString("\r\n").toByteArray()
        val parts = Mhtml.parse(mht)
        assertEquals(listOf("text/html", "text/css", "image/png"), parts.map { it.mime })
        assertArrayEquals(png, parts[2].data)
        val page = WholePage.build(parts, "صفحة <1>", "2027-01-01")
        val files = HashMap<String, ByteArray>()
        val list = ZipList.read(Mem(page))
        for (i in list.items) files[i.name] = ByteArrayOutputStream().also { RemoteZip.extract(Mem(page), list, i, it) }.toByteArray()
        assertEquals(setOf("index.html", "files/1.css", "files/2.png"), files.keys)
        assertArrayEquals(png, files["files/2.png"])
        assertEquals("body{background:url(\"2.png\")}", String(files["files/1.css"]!!))
        assertEquals("<html><head><title>س</title><link rel=\"stylesheet\" href=\"files/1.css\"></head><body><a href=\"https://x.org/i.png\">l</a><img src=\"files/2.png\"></body></html>", String(files["index.html"]!!))
        assertNotNull(Regex("<title>&#1589;").find(String(page, 0, 20_000.coerceAtMost(page.size), Charsets.ISO_8859_1)))
    }
}
