package com.powerfast.core.unique

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.zip.CRC32
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class UsenetTest {
    @TempDir
    lateinit var dir: File

    private fun res(n: String) = javaClass.getResourceAsStream("/unique/$n")!!.readBytes()
    private val volumes = (1..4).map { "five.part$it.rar" }
    private val repair = listOf("five.par2", "five.vol00+08.par2", "five.vol08+11.par2")

    /** What the volumes hold, by joining the stored data. */
    private val show by lazy { volumes.map { n -> val b = res("usenet/$n"); val h = RarVolume.read(b)!!; b.copyOfRange(h.dataAt.toInt(), (h.dataAt + h.dataSize).toInt()) }.reduce { a, b -> a + b } }

    /** A small news server: accepts one login and speaks BODY. */
    private class News(val articles: Map<String, ByteArray>) : AutoCloseable {
        val asked = java.util.Collections.synchronizedList(ArrayList<String>())
        val server = ServerSocket(0, 50, InetAddress.getLoopbackAddress())
        init {
            Thread { while (!server.isClosed) { val s = try { server.accept() } catch (e: IOException) { break }; Thread { runCatching { talk(s) } }.apply { isDaemon = true }.start() } }.apply { isDaemon = true }.start()
        }
        private fun talk(s: Socket) = s.use {
            val i = s.getInputStream().bufferedReader(Charsets.ISO_8859_1); val o = s.getOutputStream()
            fun say(t: String) { o.write("$t\r\n".toByteArray()); o.flush() }
            say("200 hi")
            while (true) {
                val l = i.readLine() ?: break
                when {
                    l.startsWith("AUTHINFO USER") -> say("381 more")
                    l.startsWith("AUTHINFO PASS") -> say(if (l.endsWith("good")) "281 ok" else "481 no")
                    l.startsWith("BODY") -> { val id = l.substringAfter('<').substringBefore('>'); asked += id; val b = articles[id]; if (b == null) say("430 gone") else { say("222 body"); o.write(b); say(".") } }
                }
            }
        }
        override fun close() = server.close()
    }

    private fun yenc(name: String, size: Int, at: Int, part: Int, d: ByteArray): ByteArray {
        val o = ByteArrayOutputStream()
        o.write("=ybegin part=$part line=128 size=$size name=$name\r\n=ypart begin=${at + 1} end=${at + d.size}\r\n".toByteArray())
        var n = 0
        for (x in d) {
            val c = (x.toInt() + 42) and 255
            if (n == 0 && c == '.'.code) o.write('.'.code)
            if (c in setOf(0, 10, 13, '='.code)) { o.write('='.code); o.write((c + 64) and 255); n += 2 } else { o.write(c); n++ }
            if (n >= 128) { o.write("\r\n".toByteArray()); n = 0 }
        }
        o.write("\r\n=yend size=${d.size} part=$part pcrc32=%08x\r\n".format(CRC32().apply { update(d) }.value).toByteArray())
        return o.toByteArray()
    }

    private fun post(names: List<String>, hide: Boolean, lose: (String, Int) -> Boolean): Pair<List<Nzb.Item>, Map<String, ByteArray>> {
        val articles = HashMap<String, ByteArray>()
        val xml = StringBuilder("<?xml version=\"1.0\"?><nzb xmlns=\"http://www.newzbin.com/DTD/2003/nzb\">")
        for ((k, n) in names.withIndex()) {
            val b = res("usenet/$n")
            val shown = if (hide && !n.endsWith(".par2")) "x$k.bin" else n
            xml.append("<file subject=\"post &quot;$shown&quot; yEnc (1/9)\"><segments>")
            b.toList().chunked(17_000).forEachIndexed { i, c ->
                xml.append("<segment bytes=\"${c.size}\" number=\"${i + 1}\">$k-$i@x</segment>")
                if (!lose(n, i)) articles["$k-$i@x"] = yenc(shown, b.size, i * 17_000, i + 1, c.toByteArray())
            }
            xml.append("</segments></file>")
        }
        return Nzb.parse(xml.append("</nzb>").toString()) to articles
    }

    private fun job(items: List<Nzb.Item>, n: News) = UsenetJob(items, File(dir, "u"), 3) { NewsConnection(Socket(InetAddress.getLoopbackAddress(), n.server.localPort), "me", "good") }

    @Test
    fun `stored volumes become the file in one pass and repair files stay on the server`() {
        val (items, articles) = post(volumes + repair, hide = false) { _, _ -> false }
        News(articles).use { n ->
            val j = job(items, n)
            var early: List<UsenetJob.Output>? = null
            val out = j.run({ early = it }, {})
            j.closeFiles()
            assertEquals(listOf("show.mkv"), out.map { it.name })
            assertEquals(out, early)
            assertArrayEquals(show, out[0].file.readBytes())
            assertTrue(n.asked.none { it.startsWith("5-") || it.startsWith("6-") })
            assertEquals(n.asked.size, n.asked.toSet().size)
        }
    }

    @Test
    fun `lost articles and scrambled names are repaired in place, also when a volume has lost its beginning`() {
        val (items, articles) = post(volumes + repair, hide = true) { n, i -> n == "five.part2.rar" && i in setOf(0, 4) || n == "five.part4.rar" && i == 2 }
        News(articles).use { n ->
            val j = job(items, n)
            var played: ByteArray? = null
            var watcher: Thread? = null
            val out = j.run({ o -> watcher = Thread { played = j.play(o[0], 90_000).readBytes() }.apply { start() } }, {})
            watcher!!.join(10_000)
            j.closeFiles()
            assertArrayEquals(show, out.single().file.readBytes())
            assertArrayEquals(show.copyOfRange(90_000, show.size), played)
        }
    }

    @Test
    fun `too much damage and a wrong login are reported`() {
        val (items, articles) = post(volumes + repair, hide = false) { n, i -> n == "five.part2.rar" && i > 0 || n == "five.part3.rar" && i > 2 }
        News(articles).use { n ->
            assertTrue("blocks are missing" in assertThrows(IOException::class.java) { job(items, n).run({}, {}) }.message!!)
            assertThrows(IOException::class.java) { NewsConnection(Socket(InetAddress.getLoopbackAddress(), n.server.localPort), "me", "bad") }
        }
    }

    @Test
    fun `packed volumes are kept as they are`() {
        assertNull(RarVolume.read(res("usenet/packed.rar")))
        val (items, articles) = post(listOf("packed.rar"), hide = false) { _, _ -> false }
        News(articles).use { n ->
            val j = job(items, n); val o = j.run({}, {}); j.closeFiles()
            assertEquals("packed.rar", o.single().name)
            assertArrayEquals(res("usenet/packed.rar"), o.single().file.readBytes())
        }
    }

    @Test
    fun `an old RAR volume is read too`() {
        fun le(v: Int, n: Int) = ByteArray(n) { (v shr (8 * it)).toByte() }
        val name = "a.avi".toByteArray()
        val main = le(0, 2) + byteArrayOf(0x73) + le(1, 2) + le(13, 2) + ByteArray(6)
        val head = le(0, 2) + byteArrayOf(0x74) + le(0x8002, 2) + le(32 + name.size, 2) + le(50, 4) + le(90, 4) + byteArrayOf(2) + le(0, 4) + le(0, 4) + byteArrayOf(29, 0x30) + le(name.size, 2) + le(0, 4) + name
        val v = RarVolume.read("Rar!\u001a\u0007\u0000".toByteArray(Charsets.ISO_8859_1) + main + head + ByteArray(50))!!
        assertEquals(listOf("a.avi", 7L + 13 + 37, 50L, 90L, false, true), listOf(v.name, v.dataAt, v.dataSize, v.fullSize, v.before, v.after))
    }

    @Test
    fun `the fingerprint of a sound is the one of the original program`() {
        val w = res("tone.wav")
        val at = String(w, 0, 200, Charsets.ISO_8859_1).indexOf("data") + 8
        val pcm = ShortArray((w.size - at) / 2) { ((w[at + 2 * it].toInt() and 255) or (w[at + 2 * it + 1].toInt() shl 8)).toShort() }
        val raw = SoundPrint.raw(SoundPrint.prepare(pcm, 11_025, 1))
        val want = String(res("tone.raw")).trim().substringAfter('=').split(',').map { it.toLong().toInt() }
        assertEquals(want.size, raw.size)
        val wrong = raw.indices.sumOf { Integer.bitCount(raw[it] xor want[it]) }
        assertTrue(wrong < raw.size * 32 / 500, "$wrong bits of ${raw.size * 32} differ")
        // The packing itself is exact.
        assertEquals(String(res("tone.fp")).trim().substringAfter('='), SoundPrint.text(want.toIntArray()))
        // Another rate and two channels give nearly the same print.
        val up = ShortArray(pcm.size * 8) { pcm[it / 8] }
        val again = SoundPrint.raw(SoundPrint.prepare(up, 44_100, 2))
        val off = (0 until minOf(again.size, raw.size)).sumOf { Integer.bitCount(raw[it] xor again[it]) }
        assertTrue(off < raw.size * 32 / 20, "$off bits differ")
        val songs = SoundPrint.songs("""{"status":"ok","results":[{"score":0.9,"id":"x","recordings":[{"title":"T","artists":[{"name":"A","joinphrase":" & "},{"name":"B"}],"releasegroups":[{"title":"Best","type":"Album","secondarytypes":["Compilation"]},{"title":"R","type":"Album"}]}]}]}""")
        assertEquals(SoundPrint.Song("T", "A & B", "R", 90), songs.single())
        val tag = SoundPrint.id3(songs[0])
        assertEquals(tag.size, SoundPrint.tagSize(tag))
        assertThrows(IOException::class.java) { SoundPrint.songs("""{"status":"error","error":{"message":"invalid API key"}}""") }
    }
}
