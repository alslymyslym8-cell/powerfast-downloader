package com.powerfast.core.unique

import com.powerfast.core.unique.Be.p32
import com.powerfast.core.unique.Be.p64
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * X08: a part of a remote MP4 or MOV without downloading the rest. The file's own index says where every picture and
 * sound sample is; only the samples of the clip are fetched and a new index is written for them. Nothing is re-encoded.
 * The clip starts at the last full picture (key frame) at or before the chosen time. Protected tracks are refused.
 */
object Mp4Clip {
    class Piece(val from: Long, val length: Long)

    /** [head] is written first, then the bytes of [pieces] in order. */
    class Plan(val head: ByteArray, val pieces: List<Piece>, val startMs: Long, val endMs: Long) {
        val size: Long get() = head.size + pieces.sumOf { it.length }
    }

    internal class Box(val type: String, val data: ByteArray, val from: Int, val to: Int) {
        fun children(skip: Int = 0): List<Box> = boxes(data, from + skip, to)
        fun find(path: String): Box? = path.split('/').fold(this as Box?) { b, t -> b?.children()?.firstOrNull { it.type == t } }
        fun bytes(): ByteArray = data.copyOfRange(from, to)
    }

    internal fun boxes(b: ByteArray, from: Int, to: Int): List<Box> {
        val out = ArrayList<Box>()
        var p = from
        while (p + 8 <= to) {
            var len = Be.u32(b, p)
            var head = 8
            if (len == 1L && p + 16 <= to) { len = Be.u64(b, p + 8); head = 16 }
            if (len == 0L) len = (to - p).toLong()
            if (len < head || p + len > to) throw IOException("damaged video index")
            out += Box(String(b, p + 4, 4, Charsets.ISO_8859_1), b, p + head, (p + len).toInt())
            p += len.toInt()
        }
        return out
    }

    internal class Track(val trak: Box, val timescale: Long, val kind: String, val offset: LongArray, val size: LongArray, val dts: LongArray, val cts: IntArray, val desc: IntArray, val sync: BooleanArray?) {
        val count get() = size.size
        /** Presentation time shift of the track's edit list, in its own timescale. */
        var shift = 0L
        fun pts(i: Int) = dts[i] + cts[i] - shift
    }

    /** Reads the index (moov), wherever it is. */
    private fun index(r: RangeReader): ByteArray {
        var at = 0L
        var steps = 0
        while (at + 8 <= r.size && steps++ < 200) {
            val h = r.read(at, minOf(16L, r.size - at).toInt())
            var len = Be.u32(h, 0)
            val type = String(h, 4, 4, Charsets.ISO_8859_1)
            val head = if (len == 1L) 16 else 8
            if (len == 1L) { if (h.size < 16) break; len = Be.u64(h, 8) }
            if (len == 0L) len = r.size - at
            if (len < head || at + len > r.size) break
            if (type == "moov") {
                if (len > MAX_INDEX) throw IOException("the video index is too large")
                return r.read(at + head, (len - head).toInt())
            }
            if (type == "moof" || type == "sidx") throw IOException("this is a fragmented stream file; use the stream downloader")
            at += len
        }
        throw IOException("no MP4 index found")
    }

    /** The index of a video that is somewhere else; read once, then used for clips, pictures, sound and subtitles. */
    class Movie internal constructor(internal val mvhd: Box, internal val scale: Long, internal val tracks: List<Track>, val durationMs: Long, val indexBytes: Int) {
        internal val picture: Track? get() = tracks.firstOrNull { it.kind == "vide" }
        internal val sound: Track? get() = tracks.firstOrNull { it.kind == "soun" }
    }

    fun open(r: RangeReader): Movie {
        val moov = index(r)
        val top = boxes(moov, 0, moov.size)
        if (top.any { it.type == "mvex" }) throw IOException("this is a fragmented stream file; use the stream downloader")
        val mvhd = top.firstOrNull { it.type == "mvhd" } ?: throw IOException("damaged video index")
        val (scale, length) = times(mvhd)
        return Movie(mvhd, scale, top.filter { it.type == "trak" }.mapNotNull { track(it, scale, r.size) }, length * 1000 / scale, moov.size)
    }

    fun durationMs(r: RangeReader): Long = index(r).let { b ->
        val mvhd = boxes(b, 0, b.size).firstOrNull { it.type == "mvhd" } ?: throw IOException("damaged video index")
        val (scale, dur) = times(mvhd)
        dur * 1000 / scale
    }

    private fun times(h: Box): Pair<Long, Long> {
        val v1 = h.data[h.from].toInt() == 1
        val scale = Be.u32(h.data, h.from + if (v1) 20 else 12)
        val dur = if (v1) Be.u64(h.data, h.from + 24) else Be.u32(h.data, h.from + 16)
        if (scale <= 0) throw IOException("damaged video index")
        return scale to dur
    }

    fun plan(r: RangeReader, startMs: Long, endMs: Long): Plan {
        require(startMs in 0 until endMs) { "the end must be after the start" }
        return plan(open(r), startMs, endMs)
    }

    fun plan(m: Movie, startMs: Long, endMs: Long): Plan {
        require(startMs in 0 until endMs) { "the end must be after the start" }
        val tracks = m.tracks.filter { it.kind == "vide" || it.kind == "soun" }
        if (tracks.isEmpty()) throw IOException("no video or sound track")
        // The picture decides where the clip can begin.
        val lead = tracks.firstOrNull { it.kind == "vide" } ?: tracks.first()
        val want = startMs * lead.timescale / 1000
        if (lead.dts.last() - lead.shift + delta(lead, lead.count - 1) <= want) throw IOException("the video ends before the chosen time")
        val key = (0 until lead.count).lastOrNull { (lead.sync == null || lead.sync[it]) && lead.pts(it) <= want } ?: 0
        val realStartMs = (lead.pts(key) * 1000 / lead.timescale).coerceAtLeast(0)

        val cuts = tracks.mapNotNull { t ->
            val first = if (t === lead) key else (0 until t.count).firstOrNull { t.pts(it) * 1000 >= realStartMs * t.timescale } ?: return@mapNotNull null
            val last = (first until t.count).lastOrNull { t.dts[it] - t.shift < endMs * t.timescale / 1000 } ?: return@mapNotNull null
            Cut(t, first, last)
        }
        if (cuts.none { it.t === lead }) throw IOException("the video ends before the chosen time")
        return build(m, cuts, realStartMs, GAP)
    }

    internal class Cut(val t: Track, val first: Int, val last: Int)

    /** A new file with the samples of [cuts]. With [gap] 0 the pieces hold nothing else. */
    internal fun build(m: Movie, cuts: List<Cut>, realStartMs: Long, gap: Long): Plan {
        val mvhd = m.mvhd
        val movieScale = m.scale

        // Samples keep the order of the original file, so neighbouring ones become one request and playback stays interleaved.
        class S(val cut: Int, val i: Int, val at: Long, val len: Long)
        val all = cuts.flatMapIndexed { c, cut -> (cut.first..cut.last).map { S(c, it, cut.t.offset[it], cut.t.size[it]) } }.sortedBy { it.at }
        val pieces = ArrayList<Piece>()
        val newAt = cuts.map { LongArray(it.last - it.first + 1) }
        var out = 0L
        var runFrom = -1L; var runTo = -1L
        for (s in all) {
            // A small gap is fetched along with its neighbours: cheaper than another request.
            if (runFrom < 0 || s.at > runTo + gap || s.at < runTo) {
                if (runFrom >= 0) { pieces += Piece(runFrom, runTo - runFrom); out += runTo - runFrom }
                runFrom = s.at; runTo = s.at
            }
            newAt[s.cut][s.i - cuts[s.cut].first] = out + (s.at - runFrom)
            runTo = s.at + s.len
        }
        if (runFrom >= 0) pieces += Piece(runFrom, runTo - runFrom)
        val dataSize = pieces.sumOf { it.length }

        val spanMs = cuts.maxOf { c -> (c.t.dts[c.last] - c.t.dts[c.first] + delta(c.t, c.last)) * 1000 / c.t.timescale }
        fun moovWith(base: Long): ByteArray {
            val b = Be.out()
            b.write(box("mvhd", patchedDuration(mvhd, spanMs * movieScale / 1000)))
            cuts.forEachIndexed { k, c -> b.write(trak(c.t, c.first, c.last, newAt[k], base, movieScale, realStartMs)) }
            return box("moov", b.toByteArray())
        }
        val ftyp = box("ftyp", "isom".toByteArray() + byteArrayOf(0, 0, 2, 0) + "isomiso2avc1mp41".toByteArray())
        val moovLen = moovWith(0).size
        val head = Be.out()
        head.write(ftyp)
        head.write(moovWith(ftyp.size + moovLen + 16L))
        head.p32(1); head.write("mdat".toByteArray()); head.p64(dataSize + 16)
        return Plan(head.toByteArray(), pieces, realStartMs, realStartMs + spanMs)
    }

    fun write(r: RangeReader, plan: Plan, target: Blocks, shouldStop: () -> Boolean = { false }, onProgress: (Long) -> Unit = {}) {
        target.write(0, plan.head, 0, plan.head.size)
        var at = plan.head.size.toLong()
        for (p in plan.pieces) {
            r.open(p.from, p.length).use { s ->
                var done = at
                s.copyInto(target, at, p.length) { n ->
                    if (shouldStop()) throw IOException("stopped")
                    done += n
                    onProgress(done)
                }
            }
            at += p.length
        }
    }

    private fun track(trak: Box, movieScale: Long, fileSize: Long): Track? {
        val mdia = trak.find("mdia") ?: return null
        val kind = mdia.find("hdlr")?.let { String(it.data, it.from + 8, 4, Charsets.ISO_8859_1) } ?: return null
        if (kind !in setOf("vide", "soun", "text", "sbtl", "subt")) return null
        val scale = times(mdia.find("mdhd") ?: return null).first
        val stbl = mdia.find("minf/stbl") ?: return null
        val t = stbl.children().associateBy { it.type }
        val stsd = t["stsd"] ?: return null
        if (stsd.children(8).any { it.type == "encv" || it.type == "enca" }) throw IOException("this video is protected")
        fun n(b: Box, at: Int) = Be.u32(b.data, b.from + at)
        fun count(b: Box, at: Int, each: Int): Int {
            val c = n(b, at)
            if (c * each > b.to - b.from) throw IOException("damaged video index")
            return c.toInt()
        }
        val stsz = t["stsz"] ?: throw IOException("unsupported video index")
        val fixed = n(stsz, 4)
        val total = if (fixed != 0L) n(stsz, 8).also { if (it > MAX_SAMPLES) throw IOException("damaged video index") }.toInt() else count(stsz, 8, 4)
        if (total == 0) return null
        val size = LongArray(total) { if (fixed != 0L) fixed else n(stsz, 12 + 4 * it) }
        val stts = t["stts"] ?: throw IOException("damaged video index")
        val dts = LongArray(total)
        var k = 0; var time = 0L
        for (e in 0 until count(stts, 4, 8)) {
            val c = n(stts, 8 + 8 * e); val d = n(stts, 12 + 8 * e)
            var j = 0L
            while (j < c && k < total) { dts[k++] = time; time += d; j++ }
        }
        if (k < total) throw IOException("damaged video index")
        val cts = IntArray(total)
        t["ctts"]?.let { b ->
            var i = 0
            for (e in 0 until count(b, 4, 8)) {
                val c = n(b, 8 + 8 * e); val d = n(b, 12 + 8 * e).toInt()
                var j = 0L
                while (j < c && i < total) { cts[i++] = d; j++ }
            }
        }
        val sync = t["stss"]?.let { b -> BooleanArray(total).also { a -> for (e in 0 until count(b, 4, 4)) { val s = n(b, 8 + 4 * e).toInt() - 1; if (s in 0 until total) a[s] = true } } }
        val co = t["stco"]; val co64 = t["co64"]
        val chunks = when {
            co != null -> LongArray(count(co, 4, 4)) { n(co, 8 + 4 * it) }
            co64 != null -> LongArray(count(co64, 4, 8)) { Be.u64(co64.data, co64.from + 8 + 8 * it) }
            else -> throw IOException("damaged video index")
        }
        val stsc = t["stsc"] ?: throw IOException("damaged video index")
        val runs = count(stsc, 4, 12)
        val offset = LongArray(total); val desc = IntArray(total)
        var s = 0
        for (e in 0 until runs) {
            val first = n(stsc, 8 + 12 * e).toInt() - 1
            val per = n(stsc, 12 + 12 * e).toInt()
            val d = n(stsc, 16 + 12 * e).toInt()
            val until = if (e + 1 < runs) n(stsc, 8 + 12 * (e + 1)).toInt() - 1 else chunks.size
            if (first < 0) throw IOException("damaged video index")
            for (c in first until minOf(until, chunks.size)) {
                var at = chunks[c]
                for (j in 0 until per) { if (s >= total) break; offset[s] = at; desc[s] = d; at += size[s]; s++ }
            }
        }
        if (s < total || (0 until total).any { offset[it] < 0 || offset[it] + size[it] > fileSize }) throw IOException("damaged video index")
        val track = Track(trak, scale, kind, offset, size, dts, cts, desc, sync)
        // Edit list: an empty edit delays the track, a media start skips priming samples.
        trak.find("edts/elst")?.let { b ->
            val v1 = b.data[b.from].toInt() == 1
            val each = if (v1) 20 else 12
            for (e in 0 until count(b, 4, each)) {
                val p = 8 + each * e
                val dur = if (v1) Be.u64(b.data, b.from + p) else n(b, p)
                val start = if (v1) Be.u64(b.data, b.from + p + 8) else n(b, p + 4).toInt().toLong()
                if (start < 0) track.shift -= dur * scale / movieScale else { track.shift += start; break }
            }
        }
        return track
    }

    private fun delta(t: Track, i: Int): Long = when {
        i + 1 < t.count -> t.dts[i + 1] - t.dts[i]
        i > 0 -> t.dts[i] - t.dts[i - 1]
        else -> 1
    }

    private fun box(type: String, body: ByteArray): ByteArray = Be.out().apply { p32(body.size + 8L); write(type.toByteArray(Charsets.ISO_8859_1)); write(body) }.toByteArray()

    private fun full(type: String, f: ByteArrayOutputStream.() -> Unit) = box(type, Be.out().apply { p32(0); f() }.toByteArray())

    /** mvhd, mdhd or tkhd with another duration. */
    private fun patchedDuration(h: Box, duration: Long, tkhd: Boolean = false): ByteArray {
        val b = h.bytes()
        val v1 = b[0].toInt() == 1
        val at = if (tkhd) (if (v1) 28 else 20) else (if (v1) 24 else 16)
        val v = Be.out().apply { if (v1) p64(duration) else p32(minOf(duration, 0xFFFFFFFFL)) }.toByteArray()
        v.copyInto(b, at)
        return b
    }

    private fun trak(t: Track, first: Int, last: Int, at: LongArray, base: Long, movieScale: Long, startMs: Long): ByteArray {
        val span = t.dts[last] - t.dts[first] + delta(t, last)
        // The first picture of the clip is shown at zero, and every track keeps its distance to it.
        val lead = t.pts(first) * 1000 - startMs * t.timescale
        val mediaStart = t.cts[first].toLong()
        val movieSpan = span * movieScale / t.timescale
        val delay = (lead * movieScale / 1000 / t.timescale).coerceAtLeast(0)
        val elst = full("elst") {
            p32(if (delay > 0) 2 else 1)
            if (delay > 0) { p32(delay); p32(0xFFFFFFFFL); p32(0x10000) }
            p32(movieSpan); p32(mediaStart.coerceAtLeast(0)); p32(0x10000)
        }
        val mdia = t.trak.find("mdia")!!
        val stbl = Be.out()
        for (c in mdia.find("minf/stbl")!!.children()) if (c.type == "stsd") stbl.write(box("stsd", c.bytes()))
        fun <T> runs(get: (Int) -> T): List<Pair<Int, T>> {
            val out = ArrayList<Pair<Int, T>>()
            for (i in first..last) { val v = get(i); val l = out.lastOrNull(); if (l != null && l.second == v) out[out.size - 1] = l.first + 1 to v else out += 1 to v }
            return out
        }
        stbl.write(full("stts") { val r = runs { delta(t, it) }; p32(r.size.toLong()); r.forEach { (n, d) -> p32(n.toLong()); p32(d) } })
        if (t.cts.any { it != 0 }) stbl.write(box("ctts", Be.out().apply {
            p32(if (t.cts.any { it < 0 }) 0x01000000 else 0)
            val r = runs { t.cts[it] }; p32(r.size.toLong()); r.forEach { (n, d) -> p32(n.toLong()); p32(d.toLong() and 0xFFFFFFFFL) }
        }.toByteArray()))
        t.sync?.let { y -> stbl.write(full("stss") { val s = (first..last).filter { y[it] }; p32(s.size.toLong()); s.forEach { p32(it - first + 1L) } }) }
        // Samples that lie next to each other form one chunk.
        val chunkAt = ArrayList<Long>(); val per = ArrayList<Int>(); val desc = ArrayList<Int>()
        for (i in first..last) {
            val k = i - first
            val joined = k > 0 && at[k] == at[k - 1] + t.size[i - 1] && desc.last() == t.desc[i] && per.last() < 500
            if (joined) per[per.size - 1]++ else { chunkAt += at[k]; per += 1; desc += t.desc[i] }
        }
        stbl.write(full("stsc") {
            val rows = per.indices.filter { it == 0 || per[it] != per[it - 1] || desc[it] != desc[it - 1] }
            p32(rows.size.toLong()); rows.forEach { p32(it + 1L); p32(per[it].toLong()); p32(desc[it].toLong()) }
        })
        stbl.write(full("stsz") { p32(0); p32(last - first + 1L); for (i in first..last) p32(t.size[i]) })
        stbl.write(full("co64") { p32(chunkAt.size.toLong()); chunkAt.forEach { p64(it + base) } })

        val minf = Be.out()
        for (c in mdia.find("minf")!!.children()) minf.write(if (c.type == "stbl") box("stbl", stbl.toByteArray()) else box(c.type, c.bytes()))
        val m = Be.out()
        for (c in mdia.children()) m.write(
            when (c.type) {
                "mdhd" -> box("mdhd", patchedDuration(c, span))
                "minf" -> box("minf", minf.toByteArray())
                else -> box(c.type, c.bytes())
            },
        )
        val out = Be.out()
        for (c in t.trak.children()) when (c.type) {
            "tkhd" -> { out.write(box("tkhd", patchedDuration(c, movieSpan + delay, tkhd = true))); out.write(box("edts", elst)) }
            "mdia" -> out.write(box("mdia", m.toByteArray()))
            else -> Unit // edit list is new; references to dropped tracks and user data are left out
        }
        return box("trak", out.toByteArray())
    }

    private const val MAX_INDEX = 64L shl 20
    private const val MAX_SAMPLES = 20_000_000L
    private const val GAP = 32L * 1024
}
