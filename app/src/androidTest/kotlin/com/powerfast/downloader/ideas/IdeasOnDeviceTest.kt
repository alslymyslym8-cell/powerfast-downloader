package com.powerfast.downloader.ideas

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.os.Build
import android.provider.DocumentsContract
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.powerfast.core.ideas.FindMinute
import com.powerfast.core.ideas.GhostRule
import com.powerfast.core.ideas.PdfFile
import com.powerfast.core.ideas.Sticker
import com.powerfast.core.ideas.Classroom
import com.powerfast.core.unique.Mp4Clip
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.lab.Lab
import com.powerfast.downloader.nearby.Nearby
import com.powerfast.downloader.r1ab.R1ab
import com.powerfast.downloader.r1ab.R1abActivity
import com.powerfast.downloads.DownloadsShared
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DownloadState
import java.io.File
import java.net.HttpURLConnection
import java.net.ServerSocket
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** docs/ORIGINAL_IDEAS.md in the real app on an emulator, against a small web server inside the test. */
@RunWith(AndroidJUnit4::class)
class IdeasOnDeviceTest {
    private val ins = InstrumentationRegistry.getInstrumentation()
    private val app = ins.targetContext
    private val site = Site()
    private lateinit var screen: ActivityScenario<R1abActivity>

    private fun asset(n: String) = ins.context.assets.open(n).use { it.readBytes() }
    private fun sha(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }
    private fun noise(n: Int, seed: Long) = ByteArray(n).also { java.util.Random(seed).nextBytes(it) }

    /** A few-lines web server with ranges; [slow] bytes a second when set. */
    class Site : AutoCloseable {
        val files = ConcurrentHashMap<String, ByteArray>()
        val sent = AtomicLong()
        @Volatile var slow = 0
        private val s = ServerSocket(0, 50, java.net.InetAddress.getByName("127.0.0.1"))
        fun url(p: String) = "http://127.0.0.1:${s.localPort}$p"

        init {
            thread(isDaemon = true) {
                while (!s.isClosed) {
                    val c = try { s.accept() } catch (e: Exception) { break }
                    thread(isDaemon = true) {
                        runCatching {
                            c.use {
                                val r = c.getInputStream().bufferedReader(Charsets.ISO_8859_1)
                                val first = r.readLine() ?: return@use
                                var range: String? = null
                                while (true) { val l = r.readLine() ?: break; if (l.isEmpty()) break; if (l.startsWith("Range:", true)) range = l.substringAfter("bytes=").trim() }
                                val o = c.getOutputStream()
                                val b = files[first.split(' ')[1].substringBefore('?')]
                                if (b == null) { o.write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray()); return@use }
                                val from = range?.substringBefore('-')?.toIntOrNull() ?: 0
                                val to = range?.substringAfter('-')?.toIntOrNull()?.coerceAtMost(b.size - 1) ?: (b.size - 1)
                                o.write(("HTTP/1.1 ${if (range != null) "206 Partial Content\r\nContent-Range: bytes $from-$to/${b.size}" else "200 OK"}\r\nAccept-Ranges: bytes\r\nETag: \"${b.size}-${b.contentHashCode()}\"\r\nContent-Length: ${to - from + 1}\r\nConnection: close\r\n\r\n").toByteArray())
                                if (first.startsWith("HEAD")) return@use
                                var at = from
                                while (at <= to) { val n = minOf(16 * 1024, to - at + 1); o.write(b, at, n); sent.addAndGet(n.toLong()); at += n; if (slow > 0) Thread.sleep(n * 1000L / slow) }
                            }
                        }
                    }
                }
            }
        }
        override fun close() = s.close()
    }

    @Before fun start() {
        if (Build.VERSION.SDK_INT < 29) for (p in com.powerfast.downloader.ui.LEGACY_STORAGE) {
            // Read to the end: the command is done then.
            android.os.ParcelFileDescriptor.AutoCloseInputStream(ins.uiAutomation.executeShellCommand("pm grant ${app.packageName} $p")).use { it.readBytes() }
        }
        IdeaApp.core.allowLocalLinks = true
        // An open screen lets the app start its download service.
        screen = ActivityScenario.launch(R1ab.screenIntent(app, R1ab.ROUTE_IDEAS))
    }

    @After fun end() { screen.close(); site.close(); IdeaApp.core.allowLocalLinks = false }

    private fun add(path: String, body: ByteArray): Long { site.files[path] = body; return runBlocking { AppGraph.api.add(AddRequest(site.url(path), onDuplicate = ConflictPolicy.RENAME)) } }
    private fun wait(id: Long, s: DownloadState = DownloadState.COMPLETED) = until("$id is not $s", 90_000) { l -> l.firstOrNull { it.id == id }.let { i -> if (i?.state == DownloadState.FAILED && s != DownloadState.FAILED) throw AssertionError("failed: ${i.failure} ${i.failureDetail}"); i?.state == s } }.first { it.id == id }
    /** A time-out alone says nothing about the reason. */
    private fun until(what: String, ms: Long = 60_000, ok: (List<com.powerfast.model.DownloadItem>) -> Boolean) = runBlocking {
        kotlinx.coroutines.withTimeoutOrNull(ms) { AppGraph.api.downloads.first(ok) } ?: throw AssertionError(
            "$what; site sent ${site.sent.get()}; " + AppGraph.api.downloads.first().joinToString { "${it.id} ${it.fileName} ${it.state} ${it.waitReason} ${it.failureDetail} ${it.downloadedBytes}/${it.totalBytes}" })
    }
    private fun bytes(id: Long) = runBlocking { app.contentResolver.openInputStream(Lab.uriOf(id))!!.use { it.readBytes() } }

    @Test fun nine_pictures_are_shown_without_the_film() {
        site.files["/lecture.mp4"] = asset("lecture.mp4")
        // As fast as a good line: without it the phone's own buffers swallow parts that nobody asked for.
        site.slow = 2_000_000
        val t = Look.taste(IdeaApp.core.far(site.url("/lecture.mp4")))
        assertEquals(9, t.shots.size)
        assertTrue(t.shots.all { it.picture.width > 100 })
        assertTrue("sent ${site.sent.get()}", site.sent.get() < 500_000)
    }

    @Test fun the_minute_with_the_words_is_cut_out() {
        site.files["/lecture.mp4"] = asset("lecture.mp4")
        val far = IdeaApp.core.far(site.url("/lecture.mp4"))
        val s = Look.subtitles(far, "")
        val line = FindMinute.find(s.lines, "law of thermo").single()
        assertEquals(12_000L, line.fromMs)
        assertTrue(Look.clip(far, s.movie, line) {}.endsWith(".mp4"))
    }

    @Test fun a_lecture_becomes_sound_and_slides() {
        site.files["/lecture.mp4"] = asset("lecture.mp4")
        val far = IdeaApp.core.far(site.url("/lecture.mp4"))
        val (m, l) = Look.lecture(far)
        val (sound, slides, n) = Look.saveLecture(far, m, l) {}
        assertTrue(sound.endsWith(".m4a") && slides.endsWith(".pdf") && n >= 1)
    }

    @Test fun single_pages_open_in_androids_own_reader() {
        site.files["/book.pdf"] = asset("book.pdf")
        val far = IdeaApp.core.far(site.url("/book.pdf"))
        val p = PdfFile(far)
        val f = File(app.cacheDir, "pages.pdf").apply { writeBytes(p.take(listOf(6, 2))) }
        android.graphics.pdf.PdfRenderer(android.os.ParcelFileDescriptor.open(f, android.os.ParcelFileDescriptor.MODE_READ_ONLY)).use { r ->
            assertEquals(2, r.pageCount)
            val b = Bitmap.createBitmap(200, 280, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.WHITE) }
            r.openPage(0).use { it.render(b, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY) }
            val px = IntArray(200 * 280).also { b.getPixels(it, 0, 200, 0, 0, 200, 280) }
            assertTrue("the page is empty", px.any { it != Color.WHITE })
        }
    }

    @Test fun a_ghost_leaves_the_phone_and_comes_back_when_an_app_opens_it() {
        val body = noise(3_000_000, 1)
        val id = add("/ghost.bin", body)
        wait(id)
        assertEquals(GhostRule.No.FILE_CHANGED, run { site.files["/ghost.bin"] = noise(3_000_000, 2); IdeaApp.core.letGo(id, sha(body)) })
        site.files["/ghost.bin"] = body
        val before = runBlocking { Lab.uriOf(id) }
        assertNull(IdeaApp.core.letGo(id, sha(body)))
        assertTrue(IdeaApp.core.isGhost(id))
        assertTrue("the file is still there", runCatching { app.contentResolver.openFileDescriptor(before, "r")!!.close() }.isFailure)
        val doc = DocumentsContract.buildDocumentUri(app.packageName + ".files", id.toString())
        assertArrayEquals(body, app.contentResolver.openInputStream(doc)!!.use { it.readBytes() })
        assertFalse(IdeaApp.core.isGhost(id))
    }

    @Test fun a_ghost_with_another_content_on_the_site_does_not_count_as_back() {
        val body = noise(2_000_000, 3)
        val id = add("/ghost2.bin", body)
        wait(id)
        assertNull(IdeaApp.core.letGo(id, sha(body)))
        site.files["/ghost2.bin"] = noise(2_000_000, 4)
        assertEquals(DownloadState.FAILED, runBlocking { withTimeout(90_000) { IdeaApp.back(id) } })
        assertTrue(IdeaApp.core.isGhost(id))
    }

    @Test fun another_phone_gets_a_file_that_is_still_coming_in() {
        assumeTrue("no Wi-Fi address", DownloadsShared.nearby(app).localAddresses().isNotEmpty())
        val body = noise(4_000_000, 5)
        site.slow = 250_000
        val id = add("/grow.bin", body)
        until("no first part") { l -> l.any { it.id == id && it.downloadedBytes > 300_000 } }
        runBlocking {
            val o = Nearby.offerGrowing(id)
            try {
                val got = Nearby.receive(o.ticket)
                assertTrue("it was already finished", AppGraph.api.downloads.first().first { it.id == id }.state != DownloadState.COMPLETED)
                site.slow = 0
                wait(got)
                assertArrayEquals(body, bytes(got))
            } finally { Nearby.stopOffer() }
        }
        wait(id)
    }

    /** A start right after the last download ended: the old host is still leaving then. */
    @Test fun downloads_one_right_after_the_other_never_stand_still() {
        for (i in 1..15) { wait(add("/row$i.bin", noise(50_000, i.toLong()))); Thread.sleep(i * 20L) }
    }

    @Test fun a_new_version_of_a_text_shows_what_changed() {
        val a = "The exam is on Monday at nine. Bring a pen, a ruler and your card to the large hall."
        val id = add("/exam.txt", a.toByteArray())
        wait(id)
        site.files["/exam.txt"] = a.replace("Monday", "Thursday").toByteArray()
        runBlocking { AppGraph.api.redownload(id) }
        until("not started again") { l -> l.first { it.id == id }.state != DownloadState.COMPLETED }
        val i = wait(id)
        val r = runBlocking { IdeaApp.changes(i) }
        assertTrue(r.changes.toString(), r.changes.any { "Monday" in it.before && "Thursday" in it.after })
    }

    @Test fun the_film_plays_while_it_gets_sharp_and_is_saved() {
        for (kind in listOf("mpegts", "fmp4")) {
            for (q in listOf("small", "sharp")) for (n in ins.context.assets.list("hls/$kind/$q")!!) site.files["/$kind/$q/$n"] = asset("hls/$kind/$q/$n")
            site.files["/$kind/master.m3u8"] = asset("hls/$kind/master.m3u8")
            site.slow = 200_000
            val fail = AtomicReference<Throwable?>()
            val w = thread { try { Sharp.run(site.url("/$kind/master.m3u8"), "test $kind", 1080) } catch (e: Throwable) { fail.set(e) } }
            val until = System.currentTimeMillis() + 60_000
            while ((Sharp.now.value?.progress?.small ?: 0) < 1 && fail.get() == null && System.currentTimeMillis() < until) Thread.sleep(50)
            fail.get()?.let { throw it }
            val end = CountDownLatch(1); val error = AtomicReference<PlaybackException?>()
            val p = AtomicReference<ExoPlayer>()
            val view = AtomicReference<androidx.media3.ui.PlayerView>()
            screen.onActivity { a -> view.set(androidx.media3.ui.PlayerView(a).also { a.addContentView(it, android.view.ViewGroup.LayoutParams(640, 360)) }) }
            ins.runOnMainSync {
                p.set(ExoPlayer.Builder(app).build().apply {
                    addListener(object : Player.Listener {
                        override fun onPlaybackStateChanged(s: Int) { if (s == Player.STATE_ENDED) end.countDown() }
                        override fun onPlayerError(e: PlaybackException) { error.set(e); end.countDown() }
                    })
                    view.get().player = this
                    setMediaItem(MediaItem.Builder().setUri(Sharp.now.value!!.url).setMimeType(MimeTypes.APPLICATION_M3U8).build())
                    prepare(); play()
                })
            }
            val done = end.await(60, TimeUnit.SECONDS)
            var at = 0L
            ins.runOnMainSync { at = p.get().currentPosition; view.get().player = null; p.get().release(); (view.get().parent as android.view.ViewGroup).removeView(view.get()) }
            error.get()?.let { throw AssertionError("$kind: player", it) }
            assertTrue("$kind: the film did not end, it is at $at", done)
            assertTrue("$kind: $at", at > 11_000)
            w.join(60_000)
            fail.get()?.let { throw AssertionError("$kind: download", it) }
            assertNotNull("$kind: ${Sharp.now.value}", Sharp.now.value?.saved)
            Sharp.clear()
        }
    }

    @Test fun anybody_in_the_wifi_can_press_the_brake() {
        assumeTrue("no Wi-Fi address", DownloadsShared.nearby(app).localAddresses().isNotEmpty())
        val u = BrakePage.start()
        try {
            fun ask(m: String, url: String) = (URL(url).openConnection() as HttpURLConnection).run { requestMethod = m; if (m == "POST") { doOutput = true; outputStream.use { } }; responseCode }
            assertEquals(200, ask("GET", u)); assertFalse(IdeaApp.core.brake.active)
            assertEquals(404, ask("POST", u.dropLast(1))); assertFalse(IdeaApp.core.brake.active)
            assertEquals(200, ask("POST", u)); assertTrue(IdeaApp.core.brake.active)
            val t = System.currentTimeMillis()
            val id = add("/brake.bin", noise(400_000, 6)); wait(id)
            assertTrue("it was not slow", System.currentTimeMillis() - t > 6_000)
        } finally { BrakePage.stop(); IdeaApp.core.brake.release() }
    }

    @Test fun the_picture_is_grey_until_the_bytes_are_here() {
        val b = Posters.painted("x")
        fun colour(cells: FloatArray): List<Float> { val o = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888); Posters.draw(Canvas(o), b, cells, RectF(0f, 0f, 480f, 320f)); return listOf(10 to 10, 470 to 310).map { (x, y) -> FloatArray(3).also { Color.colorToHSV(o.getPixel(x, y), it) }[1] } }
        val half = colour(FloatArray(Posters.COLUMNS * Posters.ROWS) { if (it < Posters.COLUMNS) 1f else 0f })
        assertTrue("$half", half[0] > 0.2f && half[1] < 0.05f)
        assertTrue(colour(FloatArray(Posters.COLUMNS * Posters.ROWS) { 1f }).all { it > 0.2f })
    }

    @Test fun a_printed_link_is_read() {
        val y = Bitmap.createBitmap(1280, 720, Bitmap.Config.ARGB_8888)
        Canvas(y).apply { drawColor(Color.WHITE); drawText("https://example.org/files/book.pdf", 90f, 380f, Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 58f }) }
        val px = IntArray(1280 * 720).also { y.getPixels(it, 0, 1280, 0, 0, 1280, 720) }
        val luma = ByteArray(px.size) { (px[it] and 255).toByte() }
        PaperLink.Reader().use { r -> assertEquals("https://example.org/files/book.pdf", r.read(PaperLink.upright(luma, 1280, 1280, 720, 0)).firstOrNull()) }
    }

    @Test fun a_sticker_pauses_and_starts_the_queue() {
        site.slow = 60_000
        val id = add("/sticker.bin", noise(3_000_000, 7))
        wait(id, DownloadState.RUNNING)
        fun touch(s: Sticker) = app.startActivity(Intent(app, StickerActivity::class.java).setAction(NfcAdapter.ACTION_NDEF_DISCOVERED).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra(NfcAdapter.EXTRA_NDEF_MESSAGES, arrayOf(NdefMessage(NdefRecord.createMime(Sticker.MIME, s.toText().toByteArray())))))
        touch(Sticker.PauseAll); wait(id, DownloadState.PAUSED)
        touch(Sticker.StartQueue); wait(id, DownloadState.RUNNING)
        site.slow = 0
        runBlocking { AppGraph.api.delete(id, true) }
    }

    @Test fun packets_reach_the_room_over_the_network_of_the_phone() {
        assumeTrue("no Wi-Fi address", DownloadsShared.nearby(app).localAddresses().isNotEmpty())
        val body = noise(300_000, 8)
        class Mem(val b: ByteArray) : com.powerfast.core.unique.Blocks {
            override val size get() = b.size.toLong()
            override fun read(position: Long, into: ByteArray, offset: Int, length: Int): Int { val n = minOf(length, b.size - position.toInt()); if (n <= 0) return -1; b.copyInto(into, offset, position.toInt(), position.toInt() + n); return n }
            override fun write(position: Long, from: ByteArray, offset: Int, length: Int) { from.copyInto(b, position.toInt(), offset, offset + length) }
        }
        val got = Mem(ByteArray(body.size)); val error = AtomicReference<Throwable?>(); var over = false
        val listen = thread { try { WifiAir(false).use { Classroom.Receiver("0123456789abcdefghij", it, got).run() } } catch (e: Throwable) { error.set(e) } finally { over = true } }
        Thread.sleep(300)
        WifiAir(true).use { Classroom.Sender(Classroom.Info("x.bin", body.size.toLong(), sha(body)), Mem(body), "0123456789abcdefghij", it, 600_000).run(3_000, { over }) }
        listen.join(65_000)
        error.get()?.let { throw it }
        assertArrayEquals(body, got.b)
    }

    @Test fun every_screen_opens_in_arabic_and_english() {
        // No open screen while the language changes: Android 13+ would build it anew at a moment of its own.
        screen.close()
        fun language(tag: String) = if (Build.VERSION.SDK_INT >= 33) app.getSystemService(android.app.LocaleManager::class.java).applicationLocales = android.os.LocaleList.forLanguageTags(tag)
            else ins.runOnMainSync { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) }
        for (language in listOf("ar", "en")) {
            language(language)
            val end = System.currentTimeMillis() + 5_000
            while (Build.VERSION.SDK_INT >= 33 && app.resources.configuration.locales[0].language != language && System.currentTimeMillis() < end) Thread.sleep(100)
            Thread.sleep(1_000)
            for (i in listOf<Idea?>(null) + Idea.entries) ActivityScenario.launch<R1abActivity>(R1ab.screenIntent(app, R1ab.ROUTE_IDEAS).putExtra(R1ab.EXTRA_TEXT, i?.name)).use { s ->
                ins.waitForIdleSync(); Thread.sleep(400)
                assertEquals("$language $i", androidx.lifecycle.Lifecycle.State.RESUMED, s.state)
                s.onActivity { assertFalse("$language $i", it.isFinishing); assertEquals("$i", language, it.resources.configuration.locales[0].language) }
                ins.uiAutomation.takeScreenshot()?.let { b -> File(app.getExternalFilesDir(null), "screens").apply { mkdirs() }.resolve("$language-${i ?: "list"}.png").outputStream().use { o -> b.compress(Bitmap.CompressFormat.PNG, 90, o) } }
            }
        }
        language("")
    }

    @Test fun the_tools_of_a_download_open() {
        val id = add("/lecture.mp4", asset("lecture.mp4")); wait(id)
        ActivityScenario.launch<R1abActivity>(R1ab.toolsIntent(app, id)).use { s -> ins.waitForIdleSync(); Thread.sleep(1_500); s.onActivity { assertFalse(it.isFinishing) } }
        val m = Mp4Clip.open(IdeaApp.core.far(id)); assertTrue(m.durationMs > 20_000)
    }
}
