package com.powerfast.streams.sharp

import com.powerfast.core.transport.Transport
import com.powerfast.core.unique.NearbyServer
import com.powerfast.streams.download.StreamDownloadConfig
import com.powerfast.streams.download.StreamDownloader
import com.powerfast.streams.download.StreamStatus
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.StreamPolicy
import com.powerfast.streams.plan.SegmentRef
import com.powerfast.streams.plan.StreamPlan
import com.powerfast.streams.plan.TrackPlan
import java.io.File
import java.io.IOException
import java.net.InetAddress
import java.net.Socket
import java.util.concurrent.atomic.AtomicReference

/**
 * Idea 3: the whole film first, sharp later. All parts come in the small version first, so there is a complete film
 * early; then each part is replaced by the sharp one, starting where the viewer is. The player always gets the best
 * part that is here at that moment, and never notices the change of place.
 */
class SharpLater(val small: TrackPlan, val sharp: TrackPlan, val sound: TrackPlan?, private val dir: File) {
    enum class Layer { SOUND, SMALL, SHARP }
    data class Part(val layer: Layer, val index: Int)
    data class Progress(val small: Int, val sharp: Int, val parts: Int, val bytes: Long) { val playable get() = small == parts; val done get() = sharp == parts }

    private val starts = DoubleArray(small.segments.size + 1).also { a -> small.segments.forEachIndexed { i, s -> a[i + 1] = a[i] + s.durationSec } }
    val parts: Int get() = small.segments.size
    val durationSec: Double get() = starts.last()
    @Volatile var playingSec = 0.0

    init {
        why(small, sharp)?.let { throw IOException(it) }
        dir.mkdirs()
    }

    private fun track(l: Layer) = when (l) { Layer.SOUND -> sound!!; Layer.SMALL -> small; Layer.SHARP -> sharp }
    fun file(p: Part) = File(dir, "${p.layer.name.lowercase()}-${p.index}")
    private fun init(l: Layer) = File(dir, "${l.name.lowercase()}-init")
    fun has(p: Part) = file(p).exists()

    fun progress(): Progress {
        val names = dir.listFiles().orEmpty()
        return Progress(small.segments.indices.count { has(Part(Layer.SMALL, it)) }, sharp.segments.indices.count { has(Part(Layer.SHARP, it)) }, parts, names.sumOf { it.length() })
    }

    private fun at(sec: Double): Int = starts.indexOfLast { it <= sec }.coerceIn(0, parts - 1)

    /** Sound first, it is small and the same for both; then the whole small film; then sharp parts from the viewer onwards. */
    fun next(skip: Set<Part> = emptySet()): Part? {
        fun first(l: Layer, order: Iterable<Int>) = order.asSequence().map { Part(l, it) }.firstOrNull { it !in skip && !has(it) }
        sound?.let { s -> first(Layer.SOUND, s.segments.indices)?.let { return it } }
        first(Layer.SMALL, 0 until parts)?.let { return it }
        // The part on the screen is already in the player; the one after it is the first that can still change.
        val here = at(playingSec)
        return first(Layer.SHARP, ((here + 1) until parts) + (0..here))
    }

    /** What the player gets for part [i] of the picture now; null while nothing is here. */
    fun best(i: Int): Pair<Layer, File>? = listOf(Layer.SHARP, Layer.SMALL).firstOrNull { has(Part(it, i)) }?.let { it to file(Part(it, i)) }
    fun initOf(l: Layer): File? = init(l).takeIf { it.exists() }

    /** One fetch through the normal stream downloader: same retries, same rules for keys and protection. */
    inner class Worker(private val transport: Transport, private val headers: Map<String, String>, private val policy: StreamPolicy = StreamPolicy(), private val config: StreamDownloadConfig = StreamDownloadConfig(parallelSegments = 1, maxRetriesPerSegment = 5)) {
        private val running = AtomicReference<StreamDownloader?>()
        @Volatile private var stopped = false

        fun stop() { stopped = true; running.get()?.pause() }

        /** False when stopped. */
        fun fetch(p: Part): Boolean {
            val t = track(p.layer)
            if (t.init != null && !init(p.layer).exists() && !get(t, t.init, init(p.layer), true)) return false
            return get(t, t.segments[p.index], file(p), false)
        }

        private fun get(t: TrackPlan, s: SegmentRef, to: File, head: Boolean): Boolean {
            if (stopped) return false
            val work = File(dir, "work-${Thread.currentThread().id}").apply { deleteRecursively(); mkdirs() }
            try {
                val d = StreamDownloader(StreamPlan(listOf(t.copy(init = if (head) s else null, segments = if (head) emptyList() else listOf(s)))), transport, work, headers, config, policy = policy)
                running.set(d)
                if (stopped) return false
                val r = d.run()
                if (r.status == StreamStatus.PAUSED || r.status == StreamStatus.CANCELLED) return false
                if (r.status != StreamStatus.COMPLETE) throw IOException(r.message ?: r.failure?.name ?: "the part did not arrive")
                val f = r.trackFiles.single()
                if (!f.exists()) f.createNewFile() // a part the site itself leaves out
                if (!f.renameTo(to)) throw IOException("no space")
                return true
            } finally { running.set(null); work.deleteRecursively() }
        }
    }

    /** All sharp parts in one file, ready for the normal finishing step. Gives the plan that fits the files. */
    fun join(into: File): Pair<StreamPlan, List<File>> {
        if (!progress().done) throw IOException("not all parts are here")
        val tracks = listOfNotNull(Layer.SHARP to sharp, sound?.let { Layer.SOUND to it })
        val files = tracks.mapIndexed { k, (l, t) ->
            File(into, "track$k.${t.container.extension}").also { o -> o.outputStream().buffered().use { out ->
                initOf(l)?.inputStream()?.use { it.copyTo(out) }
                t.segments.indices.forEach { i -> file(Part(l, i)).inputStream().use { it.copyTo(out) } }
            } }
        }
        return StreamPlan(tracks.map { it.second }) to files
    }

    fun delete() { dir.deleteRecursively() }

    // ---- what the player sees ----

    fun master(): String = buildString {
        append("#EXTM3U\n#EXT-X-VERSION:7\n")
        if (sound != null) append("#EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID=\"a\",NAME=\"a\",DEFAULT=YES,AUTOSELECT=YES,URI=\"sound.m3u8\"\n")
        append("#EXT-X-STREAM-INF:BANDWIDTH=4000000${if (sound != null) ",AUDIO=\"a\"" else ""}\nfilm.m3u8\n")
    }

    /** Every part has a name without a version in it; which version it is gets decided when the player asks. */
    fun playlist(soundOnly: Boolean): String = buildString {
        val t = if (soundOnly) sound!! else small
        append("#EXTM3U\n#EXT-X-VERSION:7\n#EXT-X-TARGETDURATION:${Math.ceil(t.maxSegmentDurationSec).toInt().coerceAtLeast(1)}\n#EXT-X-PLAYLIST-TYPE:VOD\n#EXT-X-MEDIA-SEQUENCE:0\n")
        if (soundOnly && t.init != null) append("#EXT-X-MAP:URI=\"sound/init\"\n")
        t.segments.forEachIndexed { i, s ->
            if (!soundOnly && t.init != null) append("#EXT-X-MAP:URI=\"film/init-$i\"\n")
            append("#EXTINF:%.5f,\n${if (soundOnly) "sound" else "film"}/$i\n".format(java.util.Locale.ROOT, s.durationSec))
        }
        append("#EXT-X-ENDLIST\n")
    }

    /** Serves the film to the player of this phone only. */
    inner class Server(private val secret: String) : NearbyServer(8) {
        /** A head and its part must be of the same version, also when the sharp one arrives between the two requests. */
        private val given = java.util.concurrent.ConcurrentHashMap<Int, Layer>()

        override fun allowed(a: InetAddress) = a.isLoopbackAddress
        fun url() = "http://127.0.0.1:$port/$secret/master.m3u8"

        override fun serve(r: Request, s: Socket) {
            val p = r.target.substringBefore('?').removePrefix("/").split('/')
            if (r.method !in setOf("GET", "HEAD") || !same(p[0], secret)) return answer(s, "404 Not Found")
            val rest = p.drop(1).joinToString("/")
            val text = when (rest) { "master.m3u8" -> master(); "film.m3u8" -> playlist(false); "sound.m3u8" -> if (sound == null) null else playlist(true); else -> null }
            if (text != null) { val b = text.toByteArray(); answer(s, "200 OK", listOf("Content-Type: application/vnd.apple.mpegurl", "Content-Length: ${b.size}")); if (r.method == "GET") s.getOutputStream().write(b); return }
            val n = rest.substringAfterLast('/').removePrefix("init-").toIntOrNull()
            val f = when {
                rest == "sound/init" -> initOf(Layer.SOUND)
                rest.startsWith("sound/") && n != null && sound != null && n in sound.segments.indices -> wait { file(Part(Layer.SOUND, n)).takeIf { it.exists() } }
                rest.startsWith("film/init-") && n != null && n in 0 until parts -> wait { best(n) }?.let { (l, _) -> given[n] = l; initOf(l) }
                rest.startsWith("film/") && n != null && n in 0 until parts -> wait { best(n) }?.let { (l, f) -> given.remove(n)?.takeIf { it != l }?.let { file(Part(it, n)) } ?: f }
                else -> null
            } ?: return answer(s, "404 Not Found")
            val range = r.header("Range")?.let { Regex("bytes=(\\d+)-(\\d*)").find(it) }
            val from = range?.groupValues?.get(1)?.toLongOrNull() ?: 0; val to = range?.groupValues?.get(2)?.toLongOrNull()?.coerceAtMost(f.length() - 1) ?: (f.length() - 1)
            if (range != null && (from >= f.length() || to < from)) return answer(s, "416 Range Not Satisfiable")
            answer(s, if (range == null) "200 OK" else "206 Partial Content", listOfNotNull("Content-Type: ${if (small.container == Container.MPEG_TS) "video/mp2t" else "video/mp4"}", "Accept-Ranges: bytes", "Content-Length: ${to - from + 1}", range?.let { "Content-Range: bytes $from-$to/${f.length()}" }))
            if (r.method == "GET") f.inputStream().use { i -> i.skip(from); var left = to - from + 1; val b = ByteArray(64 * 1024); while (left > 0) { val k = i.read(b, 0, minOf(left, b.size.toLong()).toInt()); if (k < 0) break; s.getOutputStream().write(b, 0, k); left -= k } }
        }

        private fun <T> wait(f: () -> T?): T? { repeat(80) { f()?.let { return it }; Thread.sleep(250) }; return f() }
    }

    companion object {
        /** Why two versions cannot be exchanged part by part; null = they can. */
        fun why(a: TrackPlan, b: TrackPlan): String? {
            if (a.segments.size < 2 || a.segments.size != b.segments.size) return "the versions of this film are cut in different places"
            if (a.container != b.container || (a.init == null) != (b.init == null)) return "the versions of this film are packed differently"
            if (a.container != Container.MPEG_TS && a.container != Container.FMP4) return "the versions of this film are packed differently"
            var x = 0.0; var y = 0.0
            for (i in a.segments.indices) { x += a.segments[i].durationSec; y += b.segments[i].durationSec; if (Math.abs(x - y) > 0.5) return "the versions of this film are cut in different places" }
            return null
        }
    }
}
