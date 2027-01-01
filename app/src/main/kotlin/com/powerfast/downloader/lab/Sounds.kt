package com.powerfast.downloader.lab

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.unique.AdCut
import com.powerfast.core.unique.RemoteZip
import com.powerfast.core.unique.SoundPrint
import com.powerfast.core.unique.Speech
import com.powerfast.core.util.Json
import com.powerfast.downloader.AppGraph
import com.powerfast.model.DownloadItem
import java.io.File
import java.io.IOException
import java.nio.ByteOrder
import java.util.zip.ZipInputStream
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.vosk.Model
import org.vosk.Recognizer

/** R17, R18 and X11: work on the sound of finished downloads, one job at a time. */
object Sounds {
    enum class Kind { ADS, SONG, WORDS, MODEL }
    data class Job(val id: Long, val kind: Kind, val percent: Int = 0, val running: Boolean = true, val result: String? = null, val songs: List<SoundPrint.Song> = emptyList(), val error: String? = null)

    private val _job = MutableStateFlow<Job?>(null)
    val job: StateFlow<Job?> = _job
    @Volatile private var stopped = false

    private fun start(id: Long, kind: Kind, work: suspend (report: (Int) -> Unit) -> Job) {
        synchronized(this) { if (_job.value?.running == true) throw IllegalStateException("busy"); stopped = false; _job.value = Job(id, kind) }
        Lab.hold(this)
        Lab.scope.launch {
            val done = try { work { p -> check(); _job.value.let { j -> if (j?.percent != p) _job.value = Job(id, kind, p) } } } catch (e: Throwable) { Job(id, kind, error = if (stopped) "stopped" else e.message ?: e.javaClass.simpleName) }
            _job.value = done.copy(running = false)
            Lab.release(Sounds)
        }
    }

    private fun check() { if (stopped) throw IOException("stopped") }
    fun stop() { stopped = true }
    fun clear() { if (_job.value?.running != true) _job.value = null }

    /** Decodes the first sound track; [use] gets 16-bit samples and says whether it wants more. */
    fun decode(uri: Uri, maxSeconds: Int = Int.MAX_VALUE, report: (Int) -> Unit, use: (ShortArray, rate: Int, channels: Int) -> Boolean) {
        val x = MediaExtractor()
        var c: MediaCodec? = null
        try {
            x.setDataSource(Lab.app, uri, null)
            val n = (0 until x.trackCount).firstOrNull { x.getTrackFormat(it).getString(MediaFormat.KEY_MIME).orEmpty().startsWith("audio/") } ?: throw IOException("the file has no sound")
            x.selectTrack(n)
            val f = x.getTrackFormat(n)
            val total = if (f.containsKey(MediaFormat.KEY_DURATION)) f.getLong(MediaFormat.KEY_DURATION) else 0
            val codec = MediaCodec.createDecoderByType(f.getString(MediaFormat.KEY_MIME)!!).also { c = it }
            codec.configure(f, null, null, 0)
            codec.start()
            var rate = f.getInteger(MediaFormat.KEY_SAMPLE_RATE); var channels = f.getInteger(MediaFormat.KEY_CHANNEL_COUNT); var float = false
            val info = MediaCodec.BufferInfo()
            var ended = false
            while (true) {
                check()
                if (!ended) {
                    val i = codec.dequeueInputBuffer(10_000)
                    if (i >= 0) {
                        val k = x.readSampleData(codec.getInputBuffer(i)!!, 0)
                        if (k < 0) { codec.queueInputBuffer(i, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM); ended = true } else { codec.queueInputBuffer(i, 0, k, x.sampleTime, 0); x.advance() }
                    }
                }
                val o = codec.dequeueOutputBuffer(info, 10_000)
                if (o == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val g = codec.outputFormat
                    rate = g.getInteger(MediaFormat.KEY_SAMPLE_RATE); channels = g.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    float = g.containsKey(MediaFormat.KEY_PCM_ENCODING) && g.getInteger(MediaFormat.KEY_PCM_ENCODING) == android.media.AudioFormat.ENCODING_PCM_FLOAT
                } else if (o >= 0) {
                    val b = codec.getOutputBuffer(o)!!.order(ByteOrder.nativeOrder())
                    b.position(info.offset); b.limit(info.offset + info.size)
                    val s = if (float) b.asFloatBuffer().let { q -> ShortArray(q.remaining()) { (q.get() * 32767).coerceIn(-32768f, 32767f).toInt().toShort() } } else b.asShortBuffer().let { q -> ShortArray(q.remaining()).also(q::get) }
                    codec.releaseOutputBuffer(o, false)
                    if (total > 0) report((info.presentationTimeUs * 100 / total).toInt().coerceIn(0, 99))
                    if (s.isNotEmpty() && !use(s, rate, channels)) return
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0 || info.presentationTimeUs > maxSeconds * 1_000_000L) return
                }
            }
        } finally {
            runCatching { c?.stop() }
            c?.release()
            x.release()
        }
    }

    private fun base(d: DownloadItem) = d.fileName.substringBeforeLast('.')

    // ---- X11 ----

    fun cutAds(d: DownloadItem) = start(d.id, Kind.ADS) { report ->
        val uri = Lab.uriOf(d.id)
        val a = Lab.app.contentResolver.openInputStream(uri)?.use { i -> i.readBytes() } ?: throw IOException("the file is gone")
        report(10)
        // A second copy of the episode, asked for like the first one; the server picks other adverts by itself.
        val b = Lab.load(d.url, 400 shl 20).let { if (it.code != 200) throw IOException("HTTP ${it.code}"); it.body }
        report(60)
        val r = AdCut.compare(AdCut.frames(a), AdCut.frames(b))
        if (r.cuts.isEmpty()) return@start Job(d.id, Kind.ADS, result = "0")
        val t = Lab.temp("ads")
        try {
            val tag = SoundPrint.tagSize(a.copyOf(10))
            t.outputStream().buffered(1 shl 16).use { o -> o.write(a, 0, tag); r.keep.forEach { o.write(a, it.at, it.size) } }
            val p = Lab.publish(t, "${base(d)} (without adverts).mp3", "audio/mpeg")
            Job(d.id, Kind.ADS, result = "${r.cuts.size}/${r.cuts.sumOf { it.toMs - it.fromMs } / 1000}/${p.name}")
        } finally {
            t.delete()
        }
    }

    // ---- R18 ----

    fun recognise(d: DownloadItem) = start(d.id, Kind.SONG) { report ->
        val key = Lab.secret("acoustid_key").ifEmpty { throw IOException("key") }
        var all = ShortArray(0); var n = 0; var hz = 0; var ch = 0
        val uri = Lab.uriOf(d.id)
        decode(uri, SoundPrint.SECONDS + 5, {}) { s, rate, channels ->
            if (hz == 0) { hz = rate; ch = channels; all = ShortArray(rate * channels * (SoundPrint.SECONDS + 10)) }
            val k = minOf(s.size, all.size - n); s.copyInto(all, n, 0, k); n += k
            n < all.size
        }
        report(60)
        if (hz == 0) throw IOException("the file has no sound")
        val print = SoundPrint.raw(SoundPrint.prepare(all.copyOf(n), hz, ch))
        val seconds = android.media.MediaMetadataRetriever().let { m -> try { m.setDataSource(Lab.app, uri); (m.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0) / 1000 } finally { m.release() } }.toInt()
        val a = Lab.load("https://api.acoustid.org/v2/lookup", 2 shl 20, mapOf("Content-Type" to "application/x-www-form-urlencoded"), SoundPrint.lookupForm(key, seconds, SoundPrint.text(print)).toByteArray())
        Job(d.id, Kind.SONG, result = "", songs = try { SoundPrint.songs(a.text) } catch (e: Json.ParseException) { throw IOException("HTTP ${a.code}") })
    }

    /** A copy of the file with the right name and, for MP3, with the right title inside. */
    suspend fun saveAs(d: DownloadItem, s: SoundPrint.Song): String {
        val t = Lab.temp("song")
        try {
            Lab.app.contentResolver.openInputStream(Lab.uriOf(d.id))!!.buffered().use { i ->
                t.outputStream().buffered().use { o ->
                    if (d.fileName.endsWith(".mp3", true)) {
                        val h = ByteArray(10); var k = 0
                        while (k < 10) { val n = i.read(h, k, 10 - k); if (n < 0) break; k += n }
                        val tag = SoundPrint.tagSize(h)
                        o.write(SoundPrint.id3(s))
                        if (tag == 0) o.write(h, 0, k) else { var left = tag - 10L; while (left > 0) { val n = i.skip(left); if (n <= 0) { if (i.read() < 0) break; left-- } else left -= n } }
                    }
                    i.copyTo(o)
                }
            }
            return Lab.publish(t, "${s.artist} - ${s.title}.${d.fileName.substringAfterLast('.', "mp3")}", d.mimeType).name
        } finally {
            t.delete()
        }
    }

    // ---- R17 ----

    /** Speech models by Alpha Cephei (Apache-2.0); they are downloaded once and then work without the internet. */
    data class Language(val code: String, val model: String, val megabytes: Int)
    val LANGUAGES = listOf(
        Language("ar", "vosk-model-ar-mgb2-0.4", 318), Language("en", "vosk-model-small-en-us-0.15", 40), Language("fr", "vosk-model-small-fr-0.22", 41),
        Language("de", "vosk-model-small-de-0.15", 45), Language("es", "vosk-model-small-es-0.42", 39), Language("tr", "vosk-model-small-tr-0.3", 35),
        Language("ru", "vosk-model-small-ru-0.22", 45), Language("it", "vosk-model-small-it-0.22", 48), Language("pt", "vosk-model-small-pt-0.3", 31),
        Language("fa", "vosk-model-small-fa-0.42", 53), Language("hi", "vosk-model-small-hi-0.22", 42), Language("zh", "vosk-model-small-cn-0.22", 42),
    )
    private val models get() = File(Lab.app.filesDir, "speech").apply { mkdirs() }
    private val words get() = File(Lab.app.filesDir, "speech-words").apply { mkdirs() }
    fun has(l: Language) = File(models, "${l.code}/ready").exists()
    fun removeModel(l: Language) { File(models, l.code).deleteRecursively() }

    fun getModel(l: Language) = start(0, Kind.MODEL) { report ->
        val dir = File(models, l.code).apply { deleteRecursively(); mkdirs() }
        val t = Lab.temp("model")
        try {
            Lab.request(TransportRequest("https://alphacephei.com/vosk/models/${l.model}.zip")).execute().use { r ->
                if (r.code != 200) throw IOException("HTTP ${r.code}")
                val total = r.header("Content-Length")?.toLongOrNull() ?: (l.megabytes.toLong() shl 20)
                t.outputStream().use { o -> val b = ByteArray(64 * 1024); var done = 0L; while (true) { val n = r.body.read(b); if (n < 0) break; o.write(b, 0, n); done += n; report((done * 90 / total).toInt().coerceAtMost(90)) } }
            }
            ZipInputStream(t.inputStream().buffered()).use { z ->
                while (true) {
                    val e = z.nextEntry ?: break
                    val path = RemoteZip.safePath(e.name.substringAfter('/')) ?: continue
                    if (e.isDirectory) continue
                    check()
                    File(dir, path).apply { parentFile!!.mkdirs() }.outputStream().use { z.copyTo(it) }
                }
            }
            if (!File(dir, "am").exists()) throw IOException("the speech model is not complete")
            File(dir, "ready").writeText(l.model)
            Job(0, Kind.MODEL, result = l.code)
        } catch (e: Throwable) {
            dir.deleteRecursively()
            throw e
        } finally {
            t.delete()
        }
    }

    fun listen(d: DownloadItem, l: Language) = start(d.id, Kind.WORDS) { report ->
        val found = ArrayList<Speech.Word>()
        fun take(json: String) { (Json.parseObject(json)["result"] as? List<*>)?.forEach { w -> val m = w as Map<*, *>; val t = { k: String -> ((m[k] as Number).toDouble() * 1000).toLong() }; found.add(Speech.Word(m["word"].toString(), t("start"), t("end"))) } }
        Model(File(models, l.code).path).use { model ->
            var r: Recognizer? = null
            try {
                decode(Lab.uriOf(d.id), report = report) { s, rate, ch ->
                    val rec = r ?: Recognizer(model, rate.toFloat()).also { it.setWords(true); r = it }
                    val mono = if (ch == 1) s else ShortArray(s.size / ch) { i -> var v = 0; for (c in 0 until ch) v += s[i * ch + c]; (v / ch).toShort() }
                    if (rec.acceptWaveForm(mono, mono.size)) take(rec.result)
                    true
                }
                r?.let { take(it.finalResult) }
            } finally {
                r?.close()
            }
        }
        if (found.isEmpty()) throw IOException("no words were understood")
        File(words, "${d.id}.txt").writeText("${d.fileName}\n${Speech.store(found)}")
        val t = Lab.temp("srt")
        try {
            t.writeText(Speech.srt(Speech.lines(found)))
            Job(d.id, Kind.WORDS, result = Lab.publish(t, "${base(d)}.srt", "application/x-subrip").name)
        } finally {
            t.delete()
        }
    }

    data class Spoken(val id: Long, val file: String, val line: Speech.Line)

    fun search(phrase: String): List<Spoken> = words.listFiles().orEmpty().flatMap { f ->
        val text = f.readText()
        val id = f.nameWithoutExtension.toLongOrNull() ?: return@flatMap emptyList()
        Speech.find(Speech.load(text.substringAfter('\n')), phrase).take(20).map { Spoken(id, text.substringBefore('\n'), it) }
    }.take(200)

    /** Opens the file; players that understand it begin at the spoken word. */
    suspend fun open(context: android.content.Context, s: Spoken) {
        val type = AppGraph.api.openTarget(s.id)?.let { Lab.app.contentResolver.getType(Uri.parse(it)) } ?: "video/*"
        val i = android.content.Intent(android.content.Intent.ACTION_VIEW).setDataAndType(Lab.uriOf(s.id), type).addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra("position", maxOf(0, s.line.fromMs - 1_000).toInt())
        try { context.startActivity(i) } catch (e: android.content.ActivityNotFoundException) { throw IOException("no player is installed") }
    }
}
