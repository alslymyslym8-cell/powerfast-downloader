package com.powerfast.core.unique

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.util.Random
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** R29, R01, R03 and X08: work on parts of remote files. */
class FilesTest {
    private class Site(val data: ByteArray) : RangeReader {
        var sent = 0L
        var requests = 0
        override val size: Long get() = data.size.toLong()
        override fun open(from: Long, length: Long): java.io.InputStream {
            requests++
            sent += length
            return ByteArrayInputStream(data, from.toInt(), length.toInt())
        }
    }

    private class Mem(var data: ByteArray = ByteArray(0)) : Blocks {
        override val size: Long get() = data.size.toLong()
        override fun read(position: Long, into: ByteArray, offset: Int, length: Int): Int {
            if (position >= data.size) return -1
            val n = minOf(length.toLong(), data.size - position).toInt()
            data.copyInto(into, offset, position.toInt(), position.toInt() + n)
            return n
        }
        override fun write(position: Long, from: ByteArray, offset: Int, length: Int) {
            if (position + length > data.size) data = data.copyOf((position + length).toInt())
            from.copyInto(data, position.toInt(), offset, offset + length)
        }
    }

    private fun noise(n: Int, seed: Long) = ByteArray(n).also { Random(seed).nextBytes(it) }

    private fun zip(files: Map<String, ByteArray>, stored: Set<String> = emptySet()): ByteArray = ByteArrayOutputStream().also { o ->
        ZipOutputStream(o).use { z ->
            for ((n, d) in files) {
                val e = ZipEntry(n).apply { time = 1_000_000_000_000 }
                if (n in stored) { e.method = ZipEntry.STORED; e.size = d.size.toLong(); e.crc = CRC32().apply { update(d) }.value }
                z.putNextEntry(e); z.write(d); z.closeEntry()
            }
        }
    }.toByteArray()

    private val files = linkedMapOf(
        "a/readme.txt" to "hello".repeat(1000).toByteArray(), "صورة.bin" to noise(300_000, 1), "big.bin" to noise(900_000, 2), "c.txt" to ByteArray(0),
    )

    @Test fun `one file is taken out of a remote archive without the rest`() {
        val site = Site(zip(files, setOf("big.bin")))
        val list = ZipList.read(site)
        assertEquals(files.keys.toList(), list.items.map { it.name })
        val out = ByteArrayOutputStream()
        RemoteZip.extract(site, list, list.items[1], out)
        assertArrayEquals(files["صورة.bin"], out.toByteArray())
        assertTrue(site.sent < 400_000, "sent ${site.sent}")
        for (i in list.items) ByteArrayOutputStream().also { RemoteZip.extract(site, list, i, it); assertArrayEquals(files[i.name], it.toByteArray()) }
    }

    @Test fun `an archive with more than 65535 files is read`() {
        val site = Site(zip((0 until 66_000).associate { "f$it" to byteArrayOf(it.toByte()) }))
        val list = ZipList.read(site)
        assertEquals(66_000, list.items.size)
        assertEquals("f65999", list.items.last().name)
    }

    @Test fun `damaged lists and files are refused`() {
        assertThrows(IOException::class.java) { ZipList.read(Site(ByteArray(10))) }
        assertThrows(IOException::class.java) { ZipList.read(Site(noise(200_000, 3))) }
        val z = zip(files)
        // Any single wrong byte in the list must give an error or a list, never a crash of another kind.
        val at = ZipList.read(Site(z)).listAt.toInt()
        for (p in at until z.size) for (v in listOf(0, 0xFF)) {
            val c = z.copyOf().also { it[p] = v.toByte() }
            try {
                val l = ZipList.read(Site(c))
                l.items.forEach { runCatching { l.endOf(it) }.getOrThrow() }
            } catch (e: IOException) {
                // refused
            }
        }
        val list = ZipList.read(Site(z))
        val bad = z.copyOf().also { it[list.items[2].headerAt.toInt() + 5000] = 7; it[list.items[2].headerAt.toInt() + 5001] = 7 }
        assertThrows(IOException::class.java) { RemoteZip.extract(Site(bad), list, list.items[2], ByteArrayOutputStream()) }
    }

    @Test fun `entry names cannot leave the folder`() {
        assertEquals("a/b.txt", RemoteZip.safePath("a/b.txt"))
        for (n in listOf("../a", "/etc/x", "a/../../b", "C:\\x", "a\\..\\b", "dir/")) assertNull(RemoteZip.safePath(n), n)
    }

    @Test fun `only the damaged part of an archive is fetched again`() {
        val good = zip(files, setOf("big.bin"))
        val site = Site(good)
        val list = ZipList.read(site)
        val local = Mem(good.copyOf())
        val at = list.items[1].headerAt.toInt() + 1000
        for (i in at until at + 4096) local.data[i] = 0
        site.sent = 0
        val r = ArchiveRepair.repair(local, site)
        assertEquals(listOf("صورة.bin"), r.damaged)
        assertTrue(r.stillDamaged.isEmpty())
        assertArrayEquals(good, local.data)
        assertTrue(site.sent < 400_000, "sent ${site.sent} of ${good.size}")
        // The list itself is damaged.
        local.data[list.listAt.toInt() + 2] = 9
        assertEquals(listOf("(list)"), ArchiveRepair.repair(local, site).damaged)
        assertArrayEquals(good, local.data)
        assertTrue(ArchiveRepair.repair(local, site).damaged.isEmpty())
        assertThrows(IOException::class.java) { ArchiveRepair.repair(Mem(ByteArray(5)), site) }
    }

    @Test fun `a new version reuses the files that did not change`() {
        val old = Mem(zip(files, setOf("big.bin")))
        val next = zip(linkedMapOf("new.txt" to noise(20_000, 9)) + files + ("a/readme.txt" to "changed".toByteArray()), setOf("big.bin"))
        val site = Site(next)
        val plan = ZipDelta.plan(old, site)
        assertTrue(plan.reused >= 1_200_000, "reused ${plan.reused}")
        val target = Mem()
        ZipDelta.build(plan, old, site, target)
        assertArrayEquals(next, target.data)
        assertTrue(site.sent < 200_000, "sent ${site.sent} of ${next.size}")
    }

    @Test fun `the clip starts at a key frame and carries the same samples`() {
        val src = javaClass.getResourceAsStream("/unique/clip-source.mp4")!!.readBytes()
        val site = Site(src)
        assertEquals(12.0, Mp4Clip.durationMs(site) / 1000.0, 0.1)
        site.sent = 0
        val plan = Mp4Clip.plan(site, 5_000, 7_000)
        // Key frames are 2 s apart (50 pictures at 25 per second).
        assertEquals(4_000, plan.startMs)
        assertEquals(3_000.0, (plan.endMs - plan.startMs).toDouble(), 150.0)
        val out = Mem()
        Mp4Clip.write(site, plan, out)
        assertEquals(plan.size, out.size)
        assertTrue(site.sent < src.size / 2, "sent ${site.sent} of ${src.size}")
        assertEquals(3.0, Mp4Clip.durationMs(Site(out.data)) / 1000.0, 0.15)
        // The clip is a complete file itself: cutting it again finds its first key frame at zero.
        assertEquals(0, Mp4Clip.plan(Site(out.data), 100, 1_000).startMs)
        System.getenv("PF_CLIP_OUT")?.let { File(it).writeBytes(out.data) }
        assertThrows(IOException::class.java) { Mp4Clip.plan(Site(noise(5000, 1)), 0, 10) }
        assertThrows(IOException::class.java) { Mp4Clip.plan(site, 60_000, 61_000) }
    }

    // ---- R24 ----
    @Test fun `larger versions of an image are guessed from its address`() {
        fun first(u: String) = LargestImage.candidates(u).firstOrNull()
        assertEquals("https://pbs.twimg.com/media/AbC?format=jpg&name=orig", first("https://pbs.twimg.com/media/AbC?format=jpg&name=small"))
        assertEquals("https://lh3.googleusercontent.com/abc=s0", first("https://lh3.googleusercontent.com/abc=w200-h200-rw"))
        assertEquals("https://i.ytimg.com/vi/X/maxresdefault.jpg", first("https://i.ytimg.com/vi/X/hqdefault.jpg?sqp=1"))
        assertEquals("https://i.pinimg.com/originals/a/b/c.jpg", first("https://i.pinimg.com/236x/a/b/c.jpg"))
        assertEquals("https://upload.wikimedia.org/wikipedia/commons/a/ab/F.jpg", first("https://upload.wikimedia.org/wikipedia/commons/thumb/a/ab/F.jpg/220px-F.jpg"))
        assertEquals("https://i.redd.it/abc.png", first("https://preview.redd.it/title-v0-abc.png?width=640&s=1"))
        assertEquals("https://blog.example/wp/photo.jpg", first("https://blog.example/wp/photo-300x200.jpg"))
        assertEquals("https://cdn.example/a.jpg?id=5", first("https://cdn.example/a.jpg?id=5&w=300&h=200"))
        assertTrue(LargestImage.candidates("https://cdn.example/a.jpg?w=300&sig=abc").isEmpty()) // signed: changing it breaks it
        assertTrue(LargestImage.candidates("https://nottwimg.com/a.jpg:small").isEmpty())
        assertTrue(LargestImage.candidates("data:image/png;base64,x").isEmpty())
    }

    // ---- R25 ----
    @Test fun `the release file for this phone comes first`() {
        val names = listOf("App-1.0-x86_64.apk", "App-1.0-arm64-v8a.apk", "App-1.0-armeabi-v7a.apk", "App-1.0-universal.apk", "App-1.0-arm64-v8a.apk.sha256", "App-1.0-debug.apk", "app.tar.gz")
        assertEquals(listOf("App-1.0-arm64-v8a.apk", "App-1.0-armeabi-v7a.apk", "App-1.0-universal.apk"), ReleasePicker.rank(names, listOf("arm64-v8a", "armeabi-v7a")))
        assertEquals("x86_64", ReleasePicker.abiOf("a_x86_64.apk"))
        assertEquals("x86", ReleasePicker.abiOf("a-x86.apk"))
        assertNull(ReleasePicker.abiOf("charm64x.apk"))
    }
}

class SmallRulesTest {
    @org.junit.jupiter.api.Test fun clock() {
        org.junit.jupiter.api.Assertions.assertEquals(listOf(75_000L, 75_000L, 3_723_500L, 0L, null, null, null, null), listOf("75", "1:15", "1:02:03.5", "0:00", "1:75", "a", "", "1:60:00").map(Clock::parse))
        org.junit.jupiter.api.Assertions.assertEquals(listOf("0:09", "1:01:01"), listOf(9_999L, 3_661_000L).map(Clock::format))
    }

    @org.junit.jupiter.api.Test fun linkCheck() {
        fun v(code: Int, mime: String? = "application/zip", total: Long? = 10, cookies: Boolean = false) = LinkCheck.verdict(code, mime, total, "application/zip", 10, cookies)
        org.junit.jupiter.api.Assertions.assertEquals(
            listOf("GOOD", "GOOD", "GOOD", "NEEDS_LOGIN", "EXPIRED", "NEEDS_LOGIN", "WEB_PAGE", "GONE", "OTHER_FILE", "SERVER_ERROR"),
            listOf(v(206), v(405), v(206, total = null), v(403), v(403, cookies = true), v(200, "text/html; charset=utf-8"), v(200, "text/html", cookies = true), v(404), v(206, total = 11), v(503)).map { it.name },
        )
        org.junit.jupiter.api.Assertions.assertEquals(99L, LinkCheck.total(206, "bytes 0-0/99", 1, null))
        org.junit.jupiter.api.Assertions.assertNull(LinkCheck.total(200, null, 50, "gzip"))
    }

    @org.junit.jupiter.api.Test fun releasePages() {
        val api = "https://api.github.com/repos/o/r.x/releases/"
        org.junit.jupiter.api.Assertions.assertEquals(listOf(api + "latest", api + "latest", api + "latest", api + "tags/v1.2", "https://codeberg.org/api/v1/repos/o/r/releases/latest", null, null, null),
            listOf("https://github.com/o/r.x", "https://github.com/o/r.x/releases/", "https://github.com/o/r.x/releases/latest", "https://github.com/o/r.x/releases/tag/v1.2", "https://codeberg.org/o/r", "https://github.com/o", "https://github.com/o/r/blob/main/a", "https://evil.org/github.com/o/r").map(ReleasePicker::apiUrl))
    }

    @org.junit.jupiter.api.Test fun betterQuality() {
        fun o(h: Int, b: Long) = BetterQuality.Offer("$h/$b", h, b)
        fun best(h: Int, b: Long, vararg l: BetterQuality.Offer) = BetterQuality.find(h, b, l.toList())?.id
        org.junit.jupiter.api.Assertions.assertEquals(listOf("1080/5", null, "720/40", null, "2160/9"), listOf(best(720, 20, o(720, 20), o(1080, 5)), best(720, 20, o(720, 21), o(480, 90)), best(720, 20, o(720, 40)), best(0, 0, o(720, 1)), best(1080, 5, o(1440, 8), o(2160, 9))))
        org.junit.jupiter.api.Assertions.assertEquals(listOf(7_200_001L, null), listOf(BetterQuality.nextCheckAt(1, 0), BetterQuality.nextCheckAt(1, 5)))
    }
}
