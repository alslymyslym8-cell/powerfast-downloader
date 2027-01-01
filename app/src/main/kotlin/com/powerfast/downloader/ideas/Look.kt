package com.powerfast.downloader.ideas

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.pdf.PdfDocument
import android.media.MediaMetadataRetriever
import com.powerfast.core.ideas.Develop
import com.powerfast.core.ideas.FindMinute
import com.powerfast.core.ideas.PdfFile
import com.powerfast.core.ideas.Regret
import com.powerfast.core.ideas.RemoteVideo
import com.powerfast.core.unique.ChannelBlocks
import com.powerfast.core.unique.Mp4Clip
import com.powerfast.core.unique.Speech
import com.powerfast.downloader.lab.Lab
import com.powerfast.downloads.ideas.Far
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Ideas 2, 6, 7 and 8: takes what is wanted out of a file on a site. Nothing here downloads the whole file. */
internal object Look {
    fun clock(ms: Long): String = if (ms >= 3_600_000) "%d:%02d:%02d".format(Locale.ROOT, ms / 3_600_000, ms / 60_000 % 60, ms / 1000 % 60) else "%d:%02d".format(Locale.ROOT, ms / 60_000, ms / 1000 % 60)

    /** The picture in a one-picture film, at most [width] wide. */
    fun picture(mp4: ByteArray, width: Int): Bitmap? {
        val f = Lab.temp("still")
        val m = MediaMetadataRetriever()
        return try {
            f.writeBytes(mp4)
            m.setDataSource(f.path)
            val b = m.getFrameAtTime(0) ?: return null
            if (b.width <= width) b else Bitmap.createScaledBitmap(b, width, (b.height.toLong() * width / b.width).toInt().coerceAtLeast(1), true)
        } catch (e: RuntimeException) {
            null
        } finally {
            runCatching { m.release() }
            f.delete()
        }
    }

    class Shot(val timeMs: Long, val picture: Bitmap)
    class Tasted(val shots: List<Shot>, val network: Long, val durationMs: Long)

    fun taste(far: Far, count: Int = 9, onShot: (Shot) -> Unit = {}): Tasted {
        val m = Mp4Clip.open(far)
        val shots = ArrayList<Shot>()
        val n = RemoteVideo.fetchStills(far, m, RemoteVideo.stills(m, count), shouldStop = { far.stopped }) { s, b -> picture(b, 480)?.let { p -> Shot(s.timeMs, p).also { shots += it; onShot(it) } } }
        if (shots.isEmpty()) throw IOException("this phone cannot show pictures of this film")
        return Tasted(shots, n + m.indexBytes, m.durationMs)
    }

    // ---- 6 ----

    class Subtitles(val lines: List<Speech.Line>, val from: String, val movie: Mp4Clip.Movie)

    /** Subtitles inside the film, else a subtitle file beside it, else the one the user gives. */
    fun subtitles(far: Far, given: String): Subtitles {
        val m = Mp4Clip.open(far)
        if (given.isNotBlank()) return Subtitles(FindMinute.parse(Lab.page(given.trim())).ifEmpty { throw IOException("no subtitles in this address") }, given, m)
        for (k in 0 until RemoteVideo.subtitleTracks(m)) {
            val l = RemoteVideo.subtitles(far, m, k, shouldStop = { far.stopped })
            if (l.isNotEmpty()) return Subtitles(l, "", m)
        }
        val languages = (listOf(Locale.getDefault().language) + listOf("ar", "en")).distinct()
        for (u in FindMinute.guesses(far.url, languages).take(12)) {
            if (far.stopped) throw IOException("stopped")
            val l = runCatching { Lab.load(u).takeIf { it.code == 200 && !it.type.startsWith("text/html") }?.let { FindMinute.parse(it.text) } }.getOrNull()
            if (!l.isNullOrEmpty()) return Subtitles(l, u, m)
        }
        throw IOException("no subtitles")
    }

    fun clip(far: Far, m: Mp4Clip.Movie, line: Speech.Line, onPart: (Float) -> Unit): String {
        val w = FindMinute.window(line, m.durationMs)
        val plan = Mp4Clip.plan(m, w.first, w.last)
        return save("${base(far.name)} ${clock(plan.startMs).replace(':', '-')}.mp4", "video/mp4") { f -> write(far, plan, f, onPart) }
    }

    private fun write(far: Far, plan: Mp4Clip.Plan, f: File, onPart: (Float) -> Unit) =
        RandomAccessFile(f, "rw").use { raf -> Mp4Clip.write(far, plan, ChannelBlocks(raf.channel), { far.stopped }) { onPart(it.toFloat() / plan.size) } }

    fun base(n: String) = n.substringBeforeLast('.').ifBlank { n }

    /** Publishes what [make] writes; the work goes on while the screen is closed. */
    fun save(name: String, mime: String?, make: (File) -> Unit): String {
        val f = Lab.temp("idea")
        Lab.hold(f)
        try { make(f); return Lab.publish(f, name, mime).name } finally { f.delete(); Lab.release(f) }
    }

    // ---- 7 ----

    fun lecture(far: Far): Pair<Mp4Clip.Movie, RemoteVideo.Lecture> { val m = Mp4Clip.open(far); return m to RemoteVideo.lecture(far, m, everyMs(m.durationMs)) }
    private fun everyMs(duration: Long) = (duration / 240).coerceIn(5_000, 20_000)

    /** The sound as M4A and every slide that differs from the one before it as one page of a PDF, with its time. Returns both names and the number of slides. */
    fun saveLecture(far: Far, m: Mp4Clip.Movie, l: RemoteVideo.Lecture, onPart: (Float) -> Unit): Triple<String, String, Int> {
        val doc = PdfDocument(); var last: IntArray? = null; var n = 0
        val title = base(far.name)
        try {
            val pdf = save("$title slides.pdf", "application/pdf") { f ->
                var k = 0
                RemoteVideo.fetchStills(far, m, l.slides, maxRequests = 60, shouldStop = { far.stopped }) { s, b ->
                    onPart(0.5f * ++k / l.slides.size)
                    val p = picture(b, 1280) ?: return@fetchStills
                    val small = Bitmap.createScaledBitmap(p, 32, 18, true)
                    val px = IntArray(32 * 18).also { small.getPixels(it, 0, 32, 0, 0, 32, 18) }
                    val grey = IntArray(px.size) { i -> (Color.red(px[i]) * 3 + Color.green(px[i]) * 6 + Color.blue(px[i])) / 10 }
                    if (RemoteVideo.slideChanged(last, grey)) {
                        last = grey; n++
                        val h = 842 * p.height / p.width
                        val page = doc.startPage(PdfDocument.PageInfo.Builder(842, h + 24, n).create())
                        page.canvas.drawBitmap(p, null, RectF(0f, 0f, 842f, h.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG))
                        page.canvas.drawText(clock(s.timeMs), 12f, h + 17f, Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 13f })
                        doc.finishPage(page)
                    }
                    small.recycle(); p.recycle()
                }
                if (n == 0) throw IOException("this phone cannot show pictures of this film")
                f.outputStream().use { doc.writeTo(it) }
            }
            val sound = save("$title.m4a", "audio/mp4") { f -> write(far, l.sound, f) { onPart(0.5f + it / 2) } }
            return Triple(sound, pdf, n)
        } finally {
            doc.close()
        }
    }

    // ---- 8 ----

    fun pages(far: Far, pdf: PdfFile, pages: List<Int>, label: String, onPart: (Float) -> Unit): String =
        save("${base(far.name)} p${label.replace(Regex("[^0-9,-]"), "")}.pdf", "application/pdf") { f -> f.writeBytes(pdf.take(pages, { far.stopped }) { onPart(it.toFloat() / pages.size) }) }
}

/** Idea 15: the picture of a download that gets its colour with the bytes. */
internal object Posters {
    class Now(val id: Long, val name: String, val picture: Bitmap, val cells: FloatArray)

    const val COLUMNS = 12
    const val ROWS = 8
    private val dir by lazy { File(Lab.app.filesDir, "ideas-posters").apply { mkdirs() } }
    private val _now = MutableStateFlow<Now?>(null)
    /** The running download that is furthest; for the wallpaper. */
    val now: StateFlow<Now?> = _now
    /** The wallpaper is on; only then pictures are fetched without being asked for. */
    @Volatile var wanted = false
    private val made = java.util.Collections.synchronizedMap(object : LinkedHashMap<Long, Bitmap>(8, 0.75f, true) { override fun removeEldestEntry(e: Map.Entry<Long, Bitmap>) = size > 6 })
    private val asked = java.util.Collections.synchronizedSet(HashSet<Long>())

    fun cells(i: DownloadItem): FloatArray = if (i.state == DownloadState.COMPLETED) FloatArray(COLUMNS * ROWS) { 1f }
        else if (i.segments.isEmpty()) Develop.cells(listOf(Develop.Span(0, i.downloadedBytes)), i.totalBytes ?: 0, COLUMNS * ROWS)
        else Develop.cells(i.segments.map { Develop.Span(it.start, it.committed - it.start) }, i.totalBytes ?: 0, COLUMNS * ROWS)

    fun saved(id: Long): Bitmap? = made[id] ?: File(dir, "$id.jpg").takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.path) }?.also { made[id] = it }

    fun isFilm(i: DownloadItem) = Regret.kindOf(i.fileName, i.mimeType) == "video"

    /** A picture out of the film itself, about a quarter in; other files get a picture painted from their name. */
    fun make(i: DownloadItem): Bitmap {
        saved(i.id)?.let { return it }
        val p = (if (isFilm(i)) runCatching { Look.taste(IdeaApp.core.far(i.id), 4).shots.let { it[minOf(1, it.size - 1)].picture } }.getOrNull() else null) ?: return painted(i.fileName)
        File(dir, "${i.id}.jpg").outputStream().use { p.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        made[i.id] = p
        return p
    }

    fun painted(name: String): Bitmap {
        val r = java.util.Random(name.hashCode().toLong() * 31 + name.length)
        val b = Bitmap.createBitmap(480, 320, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        val h = r.nextInt(360).toFloat()
        fun hsv(a: Float, s: Float, v: Float) = Color.HSVToColor(floatArrayOf((h + a) % 360, s, v))
        c.drawPaint(Paint().apply { shader = LinearGradient(0f, 0f, 480f, 320f, hsv(0f, 0.55f, 0.95f), hsv(70f, 0.75f, 0.45f), Shader.TileMode.CLAMP) })
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(7) { k -> p.color = hsv(20f * k, 0.6f, 0.95f); p.alpha = 90; c.drawCircle(r.nextInt(480).toFloat(), 90f + r.nextInt(260), 40f + r.nextInt(120), p) }
        return b
    }

    private var ids: Set<Long>? = null

    /** A download that left the list (deleted, or moved into the private folder) leaves no picture and no older copy. */
    private fun forgetGone(l: List<DownloadItem>) {
        val live = l.mapTo(HashSet()) { it.id }
        if (live == ids) return
        ids?.filter { it !in live }?.forEach { IdeaApp.core.forgetOld(it) }
        ids = live
        dir.listFiles()?.filter { it.name.removeSuffix(".jpg").toLongOrNull() !in live }?.forEach { it.delete() }
        synchronized(made) { made.keys.retainAll(live) }
        if (_now.value?.let { it.id !in live } == true) _now.value = null
    }

    fun update(l: List<DownloadItem>) {
        forgetGone(l)
        if (!wanted) return
        val i = l.filter { it.state == DownloadState.RUNNING && (it.totalBytes ?: 0) > 0 }.maxByOrNull { it.downloadedBytes.toDouble() / it.totalBytes!! }
        if (i == null) { _now.value = _now.value?.let { n -> l.firstOrNull { it.id == n.id && it.state == DownloadState.COMPLETED }?.let { Now(n.id, n.name, n.picture, cells(it)) } ?: n }; return }
        if (asked.add(i.id)) Lab.scope.launch { runCatching { make(i) } }
        _now.value = Now(i.id, i.fileName, saved(i.id) ?: painted(i.fileName), cells(i))
        if (asked.size > 200) asked.clear()
    }

    private val grey = Paint(Paint.FILTER_BITMAP_FLAG).apply { colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f); postConcat(ColorMatrix(floatArrayOf(0.55f, 0f, 0f, 0f, 20f, 0f, 0.55f, 0f, 0f, 20f, 0f, 0f, 0.55f, 0f, 20f, 0f, 0f, 0f, 1f, 0f))) }) }
    private val colour = Paint(Paint.FILTER_BITMAP_FLAG)

    /** Fills [to] with the picture; each place has as much colour as it has bytes. */
    fun draw(c: Canvas, b: Bitmap, cells: FloatArray, to: RectF) {
        val scale = maxOf(to.width() / b.width, to.height() / b.height)
        val w = to.width() / scale; val h = to.height() / scale
        val from = RectF((b.width - w) / 2, (b.height - h) / 2, (b.width + w) / 2, (b.height + h) / 2)
        fun rect(r: RectF) = Rect(r.left.toInt(), r.top.toInt(), r.right.toInt(), r.bottom.toInt())
        if (cells.any { it < 1f }) c.drawBitmap(b, rect(from), to, grey)
        if (cells.all { it >= 1f }) { c.drawBitmap(b, rect(from), to, colour.apply { alpha = 255 }); return }
        for (k in cells.indices) {
            if (cells[k] <= 0f) continue
            val x = k % COLUMNS; val y = k / COLUMNS
            c.save()
            c.clipRect(to.left + to.width() * x / COLUMNS, to.top + to.height() * y / ROWS, to.left + to.width() * (x + 1) / COLUMNS, to.top + to.height() * (y + 1) / ROWS)
            colour.alpha = (cells[k] * 255).toInt()
            c.drawBitmap(b, rect(from), to, colour)
            c.restore()
        }
    }
}
