package com.powerfast.core.ideas

import com.powerfast.core.engine.DailyWindow
import com.powerfast.core.unique.Blocks
import com.powerfast.core.unique.Mp4Clip
import com.powerfast.core.unique.RangeReader
import com.powerfast.core.unique.Speech
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** docs/ORIGINAL_IDEAS.md: one or more tests for the logic of every idea. */
class IdeasTest {
    private class Site(val data: ByteArray) : RangeReader {
        var sent = 0L; var requests = 0
        override val size get() = data.size.toLong()
        override fun open(from: Long, length: Long): java.io.InputStream { requests++; sent += length; return ByteArrayInputStream(data, from.toInt(), length.toInt()) }
    }

    private class Mem(var data: ByteArray = ByteArray(0)) : Blocks {
        override val size get() = data.size.toLong()
        @Synchronized override fun read(position: Long, into: ByteArray, offset: Int, length: Int): Int { if (position >= data.size) return -1; val n = minOf(length.toLong(), data.size - position).toInt(); data.copyInto(into, offset, position.toInt(), position.toInt() + n); return n }
        @Synchronized override fun write(position: Long, from: ByteArray, offset: Int, length: Int) { if (position + length > data.size) data = data.copyOf((position + length).toInt()); from.copyInto(data, position.toInt(), offset, offset + length) }
    }

    private fun file(n: String) = javaClass.getResourceAsStream("/ideas/$n")!!.readBytes()
    private fun noise(n: Int, seed: Long) = ByteArray(n).also { java.util.Random(seed).nextBytes(it) }
    private fun sha(b: ByteArray) = java.security.MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }
    private val utc: ZoneId = ZoneOffset.UTC

    // ---- 2, 6, 7: looking into a far video ----

    @Test fun `nine pictures of a film cost a small part of it`() {
        val site = Site(file("lecture.mp4"))
        val m = Mp4Clip.open(site)
        assertEquals(24_000.0, m.durationMs.toDouble(), 200.0)
        val s = RemoteVideo.stills(m, 9)
        assertEquals(9, s.size)
        s.forEachIndexed { i, x -> assertEquals(m.durationMs * (2 * i + 1) / 18.0, x.timeMs.toDouble(), 1_300.0) }
        val got = ArrayList<ByteArray>()
        RemoteVideo.fetchStills(site, m, s) { _, b -> got += b }
        assertEquals(9, got.size)
        assertTrue(site.sent < site.size / 4, "sent ${site.sent} of ${site.size}")
        // Each picture is a complete little film with one full picture.
        System.getenv("PF_IDEAS_OUT")?.let { d -> got.forEachIndexed { i, b -> File(d, "still$i.mp4").writeBytes(b) } }
        got.forEach { b -> val one = Mp4Clip.open(Site(b)); assertEquals(1, one.picture!!.count); assertTrue(one.picture!!.sync!![0]) }
        System.getenv("PF_IDEAS_OUT")?.let { d -> got.forEachIndexed { i, b -> File(d, "still$i.mp4").writeBytes(b) } }
    }

    @Test fun `small holes are fetched along and large ones are not`() {
        fun p(a: Long, n: Long) = Mp4Clip.Piece(a, n)
        val w = listOf(p(0, 10), p(1_000, 10), p(500_000, 10), p(700_000, 10))
        assertEquals(listOf(0L to 1_010L, 500_000L to 10L, 700_000L to 10L), Gather.ranges(w, 10).map { it.from to it.length })
        assertEquals(listOf(0L to 1_010L, 500_000L to 200_010L), Gather.ranges(w, 2).map { it.from to it.length })
        val site = Site(noise(800_000, 3)); val got = HashMap<Int, ByteArray>()
        Gather.fetch(site, w, 2) { i, b -> got[i] = b }
        w.forEachIndexed { i, x -> assertArrayEquals(site.data.copyOfRange(x.from.toInt(), (x.from + x.length).toInt()), got[i]) }
        assertEquals(2, site.requests)
    }

    @Test fun `lecture mode takes the sound alone and one picture per slide`() {
        val site = Site(file("lecture.mp4")); val m = Mp4Clip.open(site)
        val l = RemoteVideo.lecture(site, m, 4_000)
        assertEquals(6, l.slides.size)
        val out = Mem(); out.write(0, l.sound.head, 0, l.sound.head.size); var at = l.sound.head.size.toLong()
        Gather.fetch(site, l.sound.pieces, 400) { _, b -> out.write(at, b, 0, b.size); at += b.size }
        assertEquals(l.sound.size, at)
        val s = Mp4Clip.open(Site(out.data))
        assertNull(s.picture); assertEquals(m.sound!!.count, s.sound!!.count); assertEquals(24_000.0, s.durationMs.toDouble(), 300.0)
        // The sound itself is the same, byte for byte.
        val a = m.sound!!; val b = s.sound!!
        for (i in listOf(0, 1, 500, a.count - 1)) assertArrayEquals(site.read(a.offset[i], a.size[i].toInt()), Site(out.data).read(b.offset[i], b.size[i].toInt()))
        System.getenv("PF_IDEAS_OUT")?.let { File(it, "sound.m4a").writeBytes(out.data) }
        assertTrue(RemoteVideo.slideChanged(null, IntArray(100)))
        assertFalse(RemoteVideo.slideChanged(IntArray(100), IntArray(100) { if (it < 3) 200 else 5 }))
        assertTrue(RemoteVideo.slideChanged(IntArray(100), IntArray(100) { if (it < 10) 200 else 0 }))
    }

    @Test fun `a word in the subtitles gives the minute`() {
        val site = Site(file("lecture.mp4")); val m = Mp4Clip.open(site); site.sent = 0
        assertEquals(1, RemoteVideo.subtitleTracks(m))
        val lines = RemoteVideo.subtitles(site, m)
        assertEquals(listOf(1_000L, 12_000L, 20_000L), lines.map { it.fromMs })
        assertEquals(14_500, lines[1].toMs)
        assertTrue(site.sent < 2_000, "sent ${site.sent}")
        assertEquals(12_000, FindMinute.find(lines, "law of Thermo").single().fromMs)
        assertEquals(20_000, FindMinute.find(lines, "الطاقه").single().fromMs)
        assertTrue(FindMinute.find(lines, "chemistry").isEmpty())
        assertEquals(2_000L..64_500L, FindMinute.window(lines[1], 3_600_000))
        assertEquals(2_000L..24_000L, FindMinute.window(lines[1], m.durationMs))
    }

    @Test fun `SRT and WebVTT are read`() {
        val srt = "\uFEFF1\r\n00:00:01,000 --> 00:00:02,500\r\n<i>Hello</i> there\r\n\r\n2\r\n01:02:03,004 --> 01:02:04,000\r\nBye &amp; thanks\r\n"
        assertEquals(listOf(Speech.Line("Hello there", 1_000, 2_500), Speech.Line("Bye & thanks", 3_723_004, 3_724_000)), FindMinute.parse(srt))
        assertEquals(listOf(Speech.Line("one", 1_000, 2_000), Speech.Line("two", 2_000, 3_000)), FindMinute.parse("WEBVTT\n\n00:01.000 --> 00:02.000 align:start\none\n\n00:02.000 --> 00:03.000\ntwo"))
        assertEquals(listOf(Speech.Line("one", 1_000, 2_000), Speech.Line("two", 2_000, 3_000)), FindMinute.parse("1\n00:00:01,000 --> 00:00:02,000\none\n2\n00:00:02,000 --> 00:00:03,000\ntwo"))
        assertEquals(listOf("https://a.org/f/x.srt?k=1", "https://a.org/f/x.vtt?k=1", "https://a.org/f/x.ar.srt?k=1", "https://a.org/f/x.ar.vtt?k=1"), FindMinute.guesses("https://a.org/f/x.mp4?k=1", listOf("ar", "ar")))
        assertTrue(FindMinute.guesses("https://a.org/watch", listOf("ar")).isEmpty())
    }

    // ---- 1: ghost files ----

    @Test fun `a file leaves the phone only when it can surely come back`() {
        fun no(url: String = "https://a.org/f.zip", size: Long = 5L shl 20, hash: String? = "x", secret: Boolean = false, tag: String? = "\"1\"", code: Int = 206, now: Long = 5L shl 20, newTag: String? = "\"1\"", page: Boolean = false, done: Boolean = true) =
            GhostRule.refusal(done, url, size, hash, secret, tag, code, now, newTag, page)
        assertNull(no())
        assertEquals(GhostRule.No.NOT_FINISHED, no(done = false))
        assertEquals(GhostRule.No.TOO_SMALL, no(size = 1000))
        assertEquals(GhostRule.No.NO_FINGERPRINT, no(hash = null))
        assertEquals(GhostRule.No.LOCAL_LINK, no(url = "http://192.168.1.4:80/f"))
        assertEquals(GhostRule.No.NEEDS_LOGIN, no(secret = true))
        assertEquals(GhostRule.No.LINK_DEAD, no(code = 404))
        assertEquals(GhostRule.No.LINK_DEAD, no(page = true))
        assertEquals(GhostRule.No.FILE_CHANGED, no(now = 7))
        assertEquals(GhostRule.No.FILE_CHANGED, no(newTag = "\"2\""))
        for (u in listOf("https://b.s3.amazonaws.com/f?X-Amz-Signature=1", "https://c.org/f?Expires=17&Signature=x", "https://d.org/f?token=3")) assertEquals(GhostRule.No.LINK_EXPIRES, no(url = u), u)
        assertNull(no(url = "https://e.org/get?id=7&name=x"))
    }

    // ---- 4: future slider ----

    @Test fun `the queue is played forward with the rules`() {
        val now = ZonedDateTime.of(2027, 1, 1, 20, 0, 0, 0, utc).toInstant().toEpochMilli()
        val h = SpeedHistory(); for (hour in 0..23) { h.measured(hour, 1_000_000); repeat(5) { h.network(hour, hour >= 22 || hour < 6) } }
        val gb = 3_600_000_000L // one hour at this speed
        fun t(id: Long, size: Long = gb, wifi: Boolean = false, limit: Long = 0, startAt: Long = 0) = Forecast.Task(id, "$id", 0, size, wifi, limit, startAt)
        fun hours(l: Long?) = l?.let { Math.round((it - now) / 360_000.0) / 10.0 }
        // One after the other.
        val one = Forecast.run(listOf(t(1), t(2)), Forecast.Rules(1, null), h, now, utc)
        assertEquals(listOf(1.0, 2.0), one.lines.map { hours(it.likely) })
        assertEquals(0.5f, one.at(one.lines[0], now + 1_800_000), 0.01f)
        assertEquals(1f, one.at(one.lines[0], now + 5_000_000), 0f)
        // Two at once share the line.
        assertEquals(listOf(2.0, 2.0), Forecast.run(listOf(t(1), t(2)), Forecast.Rules(2, null), h, now, utc).lines.map { hours(it.likely) })
        // A file with its own limit leaves the rest to the other.
        assertEquals(1.3, hours(Forecast.run(listOf(t(1, limit = 200_000), t(2)), Forecast.Rules(2, null), h, now, utc).lines[1].likely)!!, 0.11)
        // The window opens at 23:00, the Wi-Fi is there from 22:00, the third starts at a fixed time.
        assertEquals(4.0, hours(Forecast.run(listOf(t(1)), Forecast.Rules(1, DailyWindow.parse("23:00-06:00")), h, now, utc).lines[0].likely))
        assertEquals(3.0, hours(Forecast.run(listOf(t(1, wifi = true)), Forecast.Rules(1, null, onWifiNow = false), h, now, utc).lines[0].likely))
        assertEquals(6.0, hours(Forecast.run(listOf(t(1, startAt = now + 5 * 3_600_000)), Forecast.Rules(1, null), h, now, utc).lines[0].likely))
        // Too large for a day, and of unknown size: no time is invented.
        assertNull(Forecast.run(listOf(t(1, gb * 50)), Forecast.Rules(1, null), h, now, utc).lines[0].late)
        assertNull(Forecast.run(listOf(Forecast.Task(1, "", 0, null, false)), Forecast.Rules(1, null), h, now, utc).lines[0].likely)
    }

    @Test fun `different speeds in the past give a range`() {
        val now = ZonedDateTime.of(2027, 1, 1, 20, 0, 0, 0, utc).toInstant().toEpochMilli()
        val h = SpeedHistory(); for (hour in 0..23) for (v in listOf(250_000L, 500_000L, 1_000_000L, 2_000_000L, 4_000_000L)) h.measured(hour, v)
        val l = Forecast.run(listOf(Forecast.Task(1, "", 0, 3_600_000_000, false)), Forecast.Rules(1, null), h, now, utc).lines[0]
        assertTrue(l.early!! < l.likely!! && l.likely!! < l.late!!, "$l")
        val copy = SpeedHistory().apply { load(h.toJson()) }
        assertEquals(h.toJson(), copy.toJson()); assertEquals(1_000_000, copy.speed(3, 0.5))
        assertNull(SpeedHistory().speed(3, 0.5)); SpeedHistory().load("nonsense")
    }

    // ---- 5: hand over while downloading ----

    @Test fun `a file can be read while it still grows`() {
        val all = noise(300_000, 5); var have = listOf(0L to 50_000L, 150_000L to 200_000L)
        var slept = 0
        val g = GrowingFile(all.size.toLong(), { have }, { p, b, o, n -> all.copyInto(b, o, p.toInt(), p.toInt() + n); n }, sleep = { slept++; if (slept == 3) have = listOf(0L to 150_000L, 150_000L to 200_000L); if (slept == 6) have = listOf(0L to 300_000L) })
        assertEquals(50_000, g.ready(0)); assertEquals(0, g.ready(60_000)); assertEquals(20_000, g.ready(180_000))
        assertArrayEquals(all, g.open(0).readBytes())
        assertArrayEquals(all.copyOfRange(170_000, 300_000), g.open(170_000).readBytes())
        val stuck = GrowingFile(100, { listOf(0L to 40L) }, { _, _, _, n -> n }, sleep = {})
        assertEquals(40, stuck.open(0).let { s -> var n = 0; assertThrows(IOException::class.java) { while (s.read() >= 0) n++ }; n })
        assertThrows(IOException::class.java) { GrowingFile(100, { emptyList() }, { _, _, _, n -> n }, alive = { false }).open(0).read() }
    }

    @Test fun `a growing file goes through the sealed way of phones`() {
        val all = noise(1_000_000, 6); val have = java.util.concurrent.atomic.AtomicLong(100_000)
        val g = GrowingFile(all.size.toLong(), { listOf(0L to have.get()) }, { p, b, o, n -> all.copyInto(b, o, p.toInt(), p.toInt() + n); n })
        val code = com.powerfast.core.unique.Ticket.newCode()
        com.powerfast.core.unique.FileShare(code, all.size.toLong(), local = false, open = g::open).use { s ->
            val port = s.start()
            val feed = Thread { while (have.get() < all.size) { Thread.sleep(30); have.set(minOf(all.size.toLong(), have.get() + 90_000)) } }.apply { start() }
            val t = com.powerfast.core.unique.Ticket(com.powerfast.core.unique.Ticket.Kind.FILE, "f", listOf("127.0.0.1"), port, code, all.size.toLong())
            val way = com.powerfast.core.unique.SealedTransport(com.powerfast.core.transport.OkHttpTransport(okhttp3.OkHttpClient()), t, t.root("127.0.0.1"))
            way.hello()
            val got = way.newCall(com.powerfast.core.transport.TransportRequest(t.url("127.0.0.1"), 0, all.size - 1L)).execute().use { it.body.readBytes() }
            assertArrayEquals(all, got); feed.join()
        }
    }

    // ---- 8: pages of a far PDF ----

    @Test fun `pages are taken out of a far PDF without the rest`() {
        for (name in listOf("book.pdf", "packed.pdf")) {
            val site = Site(file(name)); val p = PdfFile(site)
            assertEquals(12, p.pageCount)
            val out = p.take(listOf(6, 2))
            assertTrue(site.sent < site.size / 2, "$name: ${site.sent} of ${site.size}")
            val small = PdfFile(Site(out))
            assertEquals(2, small.pageCount)
            val text = small.text().split(DocDiff.PAGE)
            assertTrue("page 7" in text[0] && "12 May" in text[0], text[0]); assertTrue("page 3" in text[1])
            System.getenv("PF_IDEAS_OUT")?.let { File(it, "pages-$name").writeBytes(out) }
            assertThrows(IllegalArgumentException::class.java) { p.take(listOf(12)) }
        }
        assertThrows(IOException::class.java) { PdfFile(Site(noise(5000, 2))) }
        assertEquals(listOf(0, 1, 2, 6), PdfFile.parsePages("1-3, 7", 12)); assertEquals(listOf(4), PdfFile.parsePages("٥", 12))
        for (bad in listOf("", "0", "13", "5-2", "a")) assertNull(PdfFile.parsePages(bad, 12), bad)
    }

    // ---- 9 to 18: small rules ----

    @Test fun `regret counts only what had a chance to be opened`() {
        val r = Regret(); val day = 86_400_000L; val now = 100 * day
        for (i in 1..9L) r.finished(i, "www.films.org", "video", 1L shl 30, now - (10 - i) * 2 * day)
        r.opened(3)
        assertEquals(Regret.Answer(1, 9, true), r.about("films.org", "video", 1L shl 30, now))
        assertEquals(Regret.Answer(1, 9, false), r.about("other.org", "video", 2L shl 30, now))
        assertNull(r.about("other.org", "video", 20L shl 30, now)); assertNull(r.about("films.org", "audio", 1, now))
        r.finished(20, "films.org", "video", 1L shl 30, now - 1000)
        assertEquals(9, r.about("films.org", "video", 1L shl 30, now)!!.of)
        val copy = Regret().apply { load(r.toJson()) }; assertEquals(r.all, copy.all); copy.load("bad"); assertTrue(copy.all.isEmpty())
        assertEquals("document", Regret.kindOf("a.PDF", null)); assertEquals("video", Regret.kindOf("x", "video/mp4"))
    }

    @Test fun `a face belongs to one file`() {
        val a = Face.of(sha("a".toByteArray()))!!; val b = Face.of(sha("b".toByteArray()))!!
        fun pic(f: Face) = (0 until 36).map { f.cell(it % 6, it / 6) } + f.hue + f.shape
        assertEquals(pic(a), pic(Face.of("sha256:" + sha("a".toByteArray()).uppercase())!!)); assertNotEquals(pic(a), pic(b)); assertNotEquals(a.word, b.word)
        for (y in 0..5) for (x in 0..2) assertEquals(a.cell(x, y), a.cell(5 - x, y))
        assertEquals(2_000, (0 until 2_000).map { val f = Face.of(sha("$it".toByteArray()))!!; f.word + pic(f) }.toSet().size)
        assertTrue((0 until 500).all { val f = Face.of(sha("$it".toByteArray()))!!; (0 until 36).any { c -> f.cell(c % 6, c / 6) > 0 } })
        assertNull(Face.of("abc"))
    }

    @Test fun `the picture fills where the file arrived`() {
        val c = Develop.cells(listOf(Develop.Span(0, 250), Develop.Span(500, 50)), 1000, 10)
        assertArrayEquals(floatArrayOf(1f, 1f, .5f, 0f, 0f, .5f, 0f, 0f, 0f, 0f), c, 0.001f)
        assertTrue(Develop.cells(listOf(Develop.Span(0, 333), Develop.Span(333, 667)), 1000, 7).all { it == 1f })
        assertTrue(Develop.cells(emptyList(), 0, 3).all { it == 0f })
    }

    @Test fun `seven of ten is one long and two short`() {
        fun beats(f: Double) = Pulse.pattern(f).filterIndexed { i, _ -> i % 2 == 1 }
        assertEquals(listOf(350L, 80L, 80L), beats(0.7)); assertEquals(listOf(80L, 80L, 80L), beats(0.39)); assertEquals(listOf(700L), beats(1.0)); assertEquals(listOf(350L), beats(0.5)); assertEquals(2, beats(0.0).size)
        assertEquals(7, Pulse.tenth(79, 100)); assertEquals(0, Pulse.tenth(5, 0))
        val s = Pulse.Shake(); var hit = 0
        for (i in 0 until 40) if (s.add(if (i % 10 == 0) 20f else 1f, i * 30L)) hit++
        assertEquals(1, hit)
        val walk = Pulse.Shake(); assertFalse((0 until 400).any { walk.add(if (it % 30 == 0) 16f else 2f, it * 30L) })
    }

    @Test fun `balance messages of operators are understood`() {
        val gb = 1L shl 30
        assertEquals(3 * gb / 2, BalanceText.parse("Your remaining internet balance is 1.5 GB valid until 12/01/2027")!!.bytes)
        assertEquals("12/01/2027", BalanceText.parse("Your remaining internet balance is 1.5 GB valid until 12/01/2027")!!.until)
        assertEquals(7 * gb, BalanceText.parse("You used 3 GB of 10 GB. Remaining: 7 GB")!!.bytes)
        assertEquals(850L shl 20, BalanceText.parse("رصيدك المتبقي ٨٥٠ ميجابايت صالح حتى ٢٠٢٧/٠١/٣٠")!!.bytes)
        assertEquals((2.25 * gb).toLong(), BalanceText.parse("المتبقي من الباقة: 2٫25 جيجا")!!.bytes)
        assertEquals(1024L shl 20, BalanceText.parse("left 1,024 MB")!!.bytes)
        assertEquals("1500 ريال", BalanceText.parse("رصيدك 1500 ريال")!!.money)
        assertNull(BalanceText.parse("Welcome. 1- Internet 2- Calls"))
        for (ok in listOf("*100#", "*123*4#", "#100#")) assertTrue(BalanceText.codeOk(ok), ok)
        for (bad in listOf("777123456", "*21*777123456#", "**21*1#", "##002#", "*#06#", "*100", "*33*0000#", "*100#;rm")) assertFalse(BalanceText.codeOk(bad), bad)
        assertTrue(BalanceText.enough(gb, gb / 2)); assertFalse(BalanceText.enough(gb, gb))
    }

    @Test fun `the brake ends by itself and cannot be held for ever`() {
        var t = 1_000_000L; val b = FamilyBrake({ t })
        assertEquals(FamilyBrake.Answer.STARTED, b.press()); assertTrue(b.active); assertEquals(600, b.leftSeconds)
        assertEquals(FamilyBrake.SLOW, b.limit(0)); assertEquals(FamilyBrake.SLOW, b.limit(5_000_000)); assertEquals(1_000, b.limit(1_000))
        assertEquals(FamilyBrake.Answer.LONGER, b.press())
        t += 601_000; assertFalse(b.active); assertEquals(5_000_000, b.limit(5_000_000))
        repeat(5) { assertNotEquals(FamilyBrake.Answer.TOO_OFTEN, b.press()); t += 30_000 }
        assertEquals(FamilyBrake.Answer.TOO_OFTEN, b.press()); t += 3_600_000; assertEquals(FamilyBrake.Answer.STARTED, b.press()); b.release(); assertFalse(b.active)
    }

    @Test fun `tomorrow's links are found and meeting rooms are not`() {
        val e = listOf(
            CalendarLinks.Event(2, "Chemistry", "Room https://zoom.us/j/123 notes: <a href=\"https://uni.edu/ch.pdf\">https://uni.edu/ch.pdf</a>.", 200),
            CalendarLinks.Event(1, "Physics https://uni.edu/a/lecture3.mp4?x=1", "see (https://uni.edu/page)", 100))
        val f = CalendarLinks.find(e)
        assertEquals(listOf("https://uni.edu/a/lecture3.mp4?x=1", "https://uni.edu/page", "https://uni.edu/ch.pdf"), f.map { it.url })
        assertEquals(listOf(true, false, true), f.map { CalendarLinks.sure(it.url) })
        val r = CalendarLinks.tomorrow(ZonedDateTime.of(2027, 1, 1, 23, 59, 0, 0, ZoneId.of("Asia/Aden")))
        assertEquals(ZonedDateTime.of(2027, 1, 2, 0, 0, 0, 0, ZoneId.of("Asia/Aden")).toInstant().toEpochMilli(), r.first); assertEquals(86_400_000, r.last - r.first + 1)
    }

    @Test fun `a printed link is put together again`() {
        assertEquals("https://uni.edu/files/book.pdf", PrintedLink.candidates("Download: https: // uni.edu/files/book.pdf.").first())
        assertEquals("https://www.site.org/a", PrintedLink.candidates("visit www . site.org/a today").first())
        assertEquals("https://archive.org/download/long-name/part-two.zip", PrintedLink.candidates("https://archive.org/download/long-name/\npart-two.zip").first())
        assertTrue("https://x.org/f/B0OK1" in PrintedLink.candidates("x.org/f/BOOK1") && "https://x.org/f/BOOKl" in PrintedLink.candidates("x.org/f/BOOK1"))
        assertTrue(PrintedLink.candidates("no address here. Just text, e.g. this").isEmpty())
        assertTrue(PrintedLink.candidates("x.org/" + "l1O0".repeat(50)).size <= 24)
    }

    @Test fun `a sticker carries the fingerprint`() {
        val l = Sticker.Link("https://a.org/f.zip", "f.zip", 77, "ab".repeat(32))
        assertEquals(l, Sticker.parse(l.toText())); assertEquals(Sticker.StartQueue, Sticker.parse(Sticker.StartQueue.toText())); assertEquals(Sticker.PauseAll, Sticker.parse(Sticker.PauseAll.toText()))
        for (bad in listOf("", "PF1", "PF1\nlink", "PF1\nlink\nfile:///etc/passwd", "PF1\nlink\njavascript:1", "PF1\nlink\nhttps://u:p@a.org/", "PF1\nlink\nhttps://a.org/\nh=zz", "PF1\ndelete")) assertNull(Sticker.parse(bad), bad)
        assertFalse('/' in (Sticker.parse("PF1\nlink\nhttps://a.org/\nn=../../x") as Sticker.Link).name!!)
    }

    // ---- 13: what changed ----

    @Test fun `a changed date is found in a new version`() {
        val old = "Syllabus. The final exam is on 12 May in hall B. Bring a pen."
        val r = DocDiff.compare(old, old.replace("12 May", "19 May"))
        assertEquals(1, r.changes.size); assertTrue("12" in r.changes[0].before && "19" in r.changes[0].after); assertTrue(r.samePercent > 90)
        assertTrue(DocDiff.compare(old, old.uppercase().replace(" ", "\n")).same)
        val added = DocDiff.compare(old, "$old A new rule applies."); assertEquals(4, added.addedWords); assertEquals(0, added.removedWords); assertEquals("", added.changes.single().before)
        assertEquals(2, DocDiff.compare("one two three four${DocDiff.PAGE}five six seven eight", "one two three four${DocDiff.PAGE}five six 7 eight").changes.single().page)
    }

    @Test fun `long documents are compared in reasonable time`() {
        val words = List(60_000) { "w${java.util.Random(it.toLong()).nextInt(3000)}" }
        val next = words.toMutableList().also { it[100] = "first"; it[30_000] = "middle"; it.subList(50_000, 50_010).clear() }
        val t = System.nanoTime(); val r = DocDiff.compare(words.joinToString(" "), next.joinToString(" "))
        assertEquals(3, r.changes.size); assertEquals(12, r.removedWords); assertTrue((System.nanoTime() - t) / 1_000_000 < 10_000)
    }

    @Test fun `text comes out of PDF and Word files`() {
        val t = DocDiff.text("x.pdf", Site(file("office.pdf"))) { throw IOException() }!!
        assertTrue("The final exam is on 12 May in hall B." in t, t); assertEquals(2, t.split(DocDiff.PAGE).size); assertTrue("energy" in t.split(DocDiff.PAGE)[1]); assertTrue(t.any { it in '\u0600'..'\u06FF' })
        val z = ByteArrayOutputStream().also { o -> java.util.zip.ZipOutputStream(o).use { it.putNextEntry(java.util.zip.ZipEntry("word/document.xml")); it.write("<w:p><w:t>The exam &amp; the lab are on Monday</w:t></w:p><w:p><w:t>Second line</w:t></w:p>".toByteArray()) } }.toByteArray()
        assertEquals("The exam & the lab are on Monday\nSecond line", DocDiff.text("a.docx", Site(z)) { ByteArrayInputStream(z) }!!.trim())
        assertNull(DocDiff.text("a.png", Site(z)) { ByteArrayInputStream(z) })
    }

    // ---- 19: repairs itself ----

    private val page = """<html><body><p>Hi ali@example.org</p><a class="dl" href="/files/setup-4.2.zip?token=SECRETabc123">Get it</a><input name=csrf value="abcdef0123456789"><style>a{}</style></body></html>"""

    @Test fun `a repair is tried on the recording before the site is asked`() {
        val t = FailureTape.record("https://soft.org/get?session=QQ11", "a page came instead of the file", page)
        for (s in listOf("ali@example.org", "SECRETabc123", "abcdef0123456789", "QQ11")) { assertFalse(s in t.page, s); assertFalse(s in t.url, s) }
        val asked = ArrayList<String>()
        val answers = ArrayDeque(listOf("sorry", """{"steps":["get {url}","find a.nothing [href]"]}""", """{"steps":["make https://evil.org/x.zip"]}""", """{"steps":["get {url}","find a.dl [href]"]}"""))
        val r = t.repair(5) { m -> asked += m.joinToString("\n") { it.text }; answers.removeFirst() }!!
        assertEquals("https://soft.org/files/setup-4.2.zip?token=SECRETabc123", r.second)
        assertEquals(4, asked.size); assertTrue(asked.none { "SECRETabc123" in it || "ali@" in it }); assertTrue("nothing on the page" in asked[2]); assertTrue("not on the page" in asked[3])
        val p = t.final(r.first, "setup-4.2.zip", 9)!!; assertTrue(p.handles("https://soft.org/other")); assertFalse(p.handles("https://evil.org/")); assertTrue("QQ11" in p.test.url)
        assertNull(FailureTape.record("https://soft.org/get", "x", page).repair(2) { "no" })
    }

    // ---- 20: one download for a classroom ----

    /** Air with losses: every phone loses other packets. */
    private class Room(val lossPercent: Int) {
        val phones = ArrayList<LinkedBlockingQueue<ByteArray>>(); val desk = LinkedBlockingQueue<ByteArray>(); val shouted = java.util.concurrent.atomic.AtomicLong()
        inner class Desk : Classroom.Air { override fun shout(b: ByteArray) { shouted.incrementAndGet(); phones.forEachIndexed { i, p -> if (java.util.Random(shouted.get() * 31 + i * 7919L).nextInt(100) >= lossPercent) p.put(b) } }; override fun tell(b: ByteArray) = Unit; override fun hear(timeoutMs: Int) = desk.poll(timeoutMs.toLong(), TimeUnit.MILLISECONDS); override fun close() = Unit }
        inner class Seat(val q: LinkedBlockingQueue<ByteArray>) : Classroom.Air { override fun shout(b: ByteArray) = Unit; override fun tell(b: ByteArray) { desk.put(b) }; override fun hear(timeoutMs: Int) = q.poll(timeoutMs.toLong(), TimeUnit.MILLISECONDS); override fun close() = Unit }
    }

    @Test fun `five phones get a file with one sending although each loses a fifth`() {
        val data = noise(700_123, 9); val room = Room(20); val info = Classroom.Info("book.pdf", data.size.toLong(), sha(data))
        val got = List(5) { Mem(ByteArray(data.size)) }
        val seats = got.map { LinkedBlockingQueue<ByteArray>().also(room.phones::add) }
        val errors = java.util.Collections.synchronizedList(ArrayList<Throwable>())
        val t = got.mapIndexed { i, m -> Thread { runCatching { if (i == 4) Thread.sleep(50); Classroom.Receiver("code-of-the-room-1234", room.Seat(seats[i]), m).run() }.onFailure { errors += it } }.apply { start() } }
        // Somebody who does not know the code hears nothing of use.
        room.desk.put(ByteArray(100)); room.phones.forEach { it.put(ByteArray(1100)) }
        var last: Classroom.Progress? = null
        Classroom.Sender(info, Mem(data), "code-of-the-room-1234", room.Desk(), 20_000_000).run(1_500) { last = it }
        t.forEach { it.join(20_000) }
        assertTrue(errors.isEmpty(), "$errors"); got.forEach { assertArrayEquals(data, it.data) }
        assertEquals(5, last!!.finished)
        // Far less than five separate transfers of 684 packets with a fifth lost.
        assertTrue(room.shouted.get() < 2_200, "${room.shouted.get()} packets")
    }

    @Test fun `a wrong code gives nothing`() {
        val data = noise(5_000, 1); val room = Room(0); val q = LinkedBlockingQueue<ByteArray>().also(room.phones::add)
        Classroom.Sender(Classroom.Info("a", 5_000, sha(data)), Mem(data), "right", room.Desk()).run(300)
        var n = 0
        assertThrows(IOException::class.java) { Classroom.Receiver("wrong", room.Seat(q), Mem()).run(stop = { n++ > 20 }) }
    }

    // ---- 21: files from a satellite recording ----

    private class Ts { val out = ByteArrayOutputStream(); private val count = HashMap<Int, Int>()
        fun raw(pid: Int, start: Boolean, body: ByteArray) { var p = 0; var first = start
            while (p < body.size) { val n = minOf(184, body.size - p); val c = count.merge(pid, 1) { a, b -> (a + b) % 16 }!!
                val pad = 184 - n; out.write(0x47); out.write((if (first) 0x40 else 0) or (pid shr 8)); out.write(pid and 255); out.write((if (pad > 0) 0x30 else 0x10) or c)
                if (pad > 0) { out.write(pad - 1); if (pad > 1) { out.write(0); repeat(pad - 2) { out.write(0xFF) } } }
                out.write(body, p, n); p += n; first = false } }
        fun section(pid: Int, table: Int, ext: Int, body: ByteArray) { val len = body.size + 9; val h = byteArrayOf(table.toByte(), (0xB0 or (len shr 8)).toByte(), len.toByte(), (ext shr 8).toByte(), ext.toByte(), 1, 0, 0) + body; val c = SkyFiles.crc(h); raw(pid, true, byteArrayOf(0) + h + byteArrayOf((c ushr 24).toByte(), (c ushr 16).toByte(), (c ushr 8).toByte(), c.toByte())) } }

    private fun bytes(f: java.io.DataOutputStream.() -> Unit): ByteArray = ByteArrayOutputStream().also { java.io.DataOutputStream(it).f() }.toByteArray()

    private fun carousel(ts: Ts, pid: Int, modules: List<Pair<String?, ByteArray>>, rounds: Int = 1) {
        fun msg(id: Int, tr: Long, body: ByteArray) = bytes { writeByte(0x11); writeByte(3); writeShort(id); writeInt(tr.toInt()); writeByte(0xFF); writeByte(0); writeShort(body.size); write(body) }
        repeat(rounds) {
            ts.section(pid, 0x3B, 2, msg(0x1002, 0x80000002, bytes { writeInt(77); writeShort(4000); write(ByteArray(10)); writeShort(0); writeShort(modules.size); modules.forEachIndexed { i, (n, d) -> writeShort(i); writeInt(d.size); writeByte(1); val nm = n?.toByteArray()?.let { byteArrayOf(2, it.size.toByte()) + it } ?: ByteArray(0); writeByte(nm.size); write(nm) }; writeShort(0) }))
            modules.forEachIndexed { i, (_, d) -> d.asList().chunked(4000).forEachIndexed { n, c -> ts.section(pid, 0x3C, i, msg(0x1003, 77, bytes { writeShort(i); writeByte(1); writeByte(0xFF); writeShort(n); write(c.toByteArray()) })) } }
        }
    }

    private fun read(b: ByteArray) = SkyFiles({ Mem() }).run { read(ByteArrayInputStream(b)); files() }.associate { f -> f.path to (f.complete to ByteArrayOutputStream().also { if (f.complete) f.copy(it) }.toByteArray()) }

    @Test fun `files come out of a data carousel`() {
        val news = noise(90_000, 1); val book = noise(12_345, 2)
        val ts = Ts(); repeat(5) { ts.raw(0x1FFF, false, ByteArray(184)) }; ts.raw(256, true, byteArrayOf(0, 0, 1, 0xE0.toByte()) + noise(3000, 4))
        carousel(ts, 300, listOf("news/today.zip" to news, "../evil" to book), 2)
        val f = read(noise(77, 3) + ts.out.toByteArray())
        assertArrayEquals(news, f.getValue("news/today.zip").second); assertEquals(2, f.size); assertTrue(f.keys.none { ".." in it })
        // One part missing: listed as not complete.
        val cut = ts.out.toByteArray().let { b -> b.copyOfRange(0, 188 * 60) }
        assertFalse(read(cut).getValue("news/today.zip").first)
        assertThrows(IOException::class.java) { read(noise(20_000, 8)) }
    }

    @Test fun `folders of an object carousel keep their names`() {
        fun biop(key: Int, kind: String, body: ByteArray) = bytes { val rest = bytes { writeByte(4); writeInt(key); writeInt(4); writeBytes("$kind\u0000"); writeShort(0); writeByte(0); writeInt(body.size); write(body) }; writeBytes("BIOP"); writeByte(1); writeByte(0); writeByte(0); writeByte(0); writeInt(rest.size); write(rest) }
        fun dir(vararg e: Triple<String, String, Int>) = bytes { writeShort(e.size); for ((n, k, key) in e) { writeByte(1); writeByte(n.length + 1); writeBytes("$n\u0000"); writeByte(4); writeBytes("$k\u0000"); writeByte(1); writeInt(4); writeBytes("$k\u0000"); writeInt(1); writeInt(0x49534F06); val loc = bytes { writeInt(5); writeShort(0); writeByte(1); writeByte(0); writeByte(4); writeInt(key) }; val prof = bytes { writeByte(0); writeByte(1); writeInt(0x49534F50); writeByte(loc.size); write(loc) }; writeInt(prof.size); write(prof); writeShort(0) } }
        val text = "hello from the sky".toByteArray()
        val module = biop(1, "srg", dir(Triple("docs", "dir", 2))) + biop(2, "dir", dir(Triple("a.txt", "fil", 3))) + biop(3, "fil", bytes { writeInt(text.size); write(text) })
        val ts = Ts(); carousel(ts, 400, listOf(null to module), 3)
        assertArrayEquals(text, read(ts.out.toByteArray()).getValue("docs/a.txt").second)
    }

    @Test fun `an archive sent as plain bytes is found`() {
        val zip = ByteArrayOutputStream().also { o -> java.util.zip.ZipOutputStream(o).use { it.putNextEntry(java.util.zip.ZipEntry("x.bin")); it.write(noise(50_000, 4)) } }.toByteArray()
        val ts = Ts(); ts.raw(500, false, noise(1_000, 6) + zip + noise(2_000, 7))
        val f = read(ts.out.toByteArray()); assertArrayEquals(zip, f.values.single().second)
    }

    // ---- 22: home computer ----

    @Test fun `orders to the home computer are signed and the code stays at home`() {
        val c = HomeComputer.fromText("pfshrink:http://192.168.1.7:8722#" + "k".repeat(24))!!
        val o = c.order(HomeComputer.Order("https://a.org/f.mkv", "f", 480, null), 1_700_000_000_000)
        assertEquals("http://192.168.1.7:8722/orders", o.url); assertFalse("k".repeat(24) in o.headers.toString() + String(o.body!!)); assertEquals(64, o.headers.getValue("X-PF-Sign").length)
        assertNotEquals(o.headers["X-PF-Sign"], c.order(HomeComputer.Order("https://a.org/f.mkv", "f", 480, null), 1_700_000_000_000).headers["X-PF-Sign"])
        assertTrue(Regex("http://192.168.1.7:8722/files/ab12cd34\\?until=1700086400&sign=[0-9a-f]{64}").matches(c.fileUrl("ab12cd34", 1_700_000_000_000)))
        val s = HomeComputer.parse("""{"id":"ab12cd34","step":"ready","percent":100,"in":9,"out":3,"name":"a/b.mp4","sha256":"${"0".repeat(64)}"}"""); assertTrue(s.ready); assertFalse('/' in s.name); assertNotNull(s.sha256)
        assertThrows(IOException::class.java) { HomeComputer.parse("""{"id":"../x"}""") }
        assertNull(HomeComputer.fromText("pfshrink:ftp://x#" + "k".repeat(24))); assertEquals(c.toText(), HomeComputer.fromText(c.toText())!!.toText())
    }
}
