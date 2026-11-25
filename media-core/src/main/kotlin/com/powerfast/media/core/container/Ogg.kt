package com.powerfast.media.core.container

import com.powerfast.media.core.Buf
import com.powerfast.media.core.ByteSource
import com.powerfast.media.core.Codecs
import com.powerfast.media.core.ContainerFormat
import com.powerfast.media.core.IntegrityCode
import com.powerfast.media.core.IntegrityWarning
import com.powerfast.media.core.MalformedMedia
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.TrackInfo
import com.powerfast.media.core.TrackType
import com.powerfast.media.core.cleanLanguage
import com.powerfast.media.core.cleanTag
import com.powerfast.media.core.readAt
import com.powerfast.media.core.startsWithAscii
import kotlin.math.roundToLong

/** Ogg: identification and comment headers of Opus, Vorbis, Theora, FLAC and Speex; duration from the last granule position. */
internal object OggInspector {
    fun looksLike(head: ByteArray): Boolean = head.startsWithAscii("OggS")

    private class Stream(val serial: Long) {
        val packets = ArrayList<ByteArray>()
        var pending = java.io.ByteArrayOutputStream()
        var codec = Codecs.UNKNOWN
        var tag = "unknown"
        var type = TrackType.OTHER
        var channels: Int? = null
        var sampleRate: Int? = null
        var preSkip = 0
        var bitrate: Long? = null
        var width: Int? = null
        var height: Int? = null
        var fpsNum = 0L
        var fpsDen = 0L
        var kfShift = 0
        var bitDepth: Int? = null
        var lastGranule = -1L
        var language: String? = null
        var skeleton = false
    }

    private class Page(val start: Long, val flags: Int, val granule: Long, val serial: Long, val lacing: ByteArray, val bodyAt: Long) {
        val bodySize: Int get() = lacing.sumOf { it.toInt() and 0xFF }
        val end: Long get() = bodyAt + bodySize
    }

    private fun page(src: ByteSource, pos: Long): Page? {
        val h = src.readAt(pos, 27 + 255)
        if (h.size < 27 || !h.startsWithAscii("OggS") || h[4].toInt() != 0) return null
        val b = Buf(h, 5)
        val flags = b.u8()
        val granule = b.u64le()
        val serial = b.u32le()
        b.skip(8)
        val n = b.u8()
        if (h.size < 27 + n) return null
        return Page(pos, flags, granule, serial, h.copyOfRange(27, 27 + n), pos + 27 + n)
    }

    fun inspect(src: ByteSource): MediaInfo {
        val warnings = ArrayList<IntegrityWarning>()
        val size = src.size
        val streams = LinkedHashMap<Long, Stream>()
        var pos = 0L
        var pages = 0
        while (pages++ < 400 && pos < 4L shl 20) {
            val pg = page(src, pos) ?: break
            val bos = pg.flags and 0x02 != 0
            if (bos) streams.getOrPut(pg.serial) { Stream(pg.serial) }
            val s = streams[pg.serial]
            if (s != null && s.packets.size < 2) {
                val body = src.readAt(pg.bodyAt, pg.bodySize)
                var at = 0
                for (l in pg.lacing) {
                    val n = l.toInt() and 0xFF
                    if (at + n > body.size) break
                    if (s.pending.size() < 512 * 1024) s.pending.write(body, at, n)
                    at += n
                    if (n < 255) {
                        if (s.packets.size < 2) s.packets += s.pending.toByteArray()
                        s.pending = java.io.ByteArrayOutputStream()
                    }
                }
            }
            if (!bos && streams.isNotEmpty() && streams.values.all { it.packets.size >= 2 }) break
            pos = pg.end
        }

        val tags = LinkedHashMap<String, String>()
        for (s in streams.values) {
            try {
                s.packets.getOrNull(0)?.let { ident(it, s) }
                s.packets.getOrNull(1)?.let { comments(it, s, tags) }
            } catch (e: MalformedMedia) {
                warnings += IntegrityWarning(IntegrityCode.MALFORMED, "stream ${s.serial}: ${e.message}")
            }
        }

        // Last page: scan the tail for the last page of each stream.
        var sawEos = false
        var lastEnd = -1L
        if (size > 0) {
            val window = minOf(size, 256L * 1024).toInt()
            val base = size - window
            val tail = src.readAt(base, window)
            var i = 0
            while (i + 27 <= tail.size) {
                if (tail[i] == 'O'.code.toByte() && tail.startsWithAscii("OggS", i) && tail[i + 4].toInt() == 0) {
                    val b = Buf(tail, i + 5)
                    val flags = b.u8(); val granule = b.u64le(); val serial = b.u32le()
                    b.skip(8)
                    val n = b.u8()
                    val st = streams[serial]
                    if (st != null && i + 27 + n <= tail.size) {
                        var bodySize = 0
                        for (k in 0 until n) bodySize += tail[i + 27 + k].toInt() and 0xFF
                        if (granule != -1L) st.lastGranule = granule
                        if (flags and 0x04 != 0) sawEos = true
                        lastEnd = base + i + 27 + n + bodySize
                        i += 27 + n + bodySize
                        continue
                    }
                }
                i++
            }
        }

        val real = streams.values.filter { !it.skeleton }
        val tracks = real.mapIndexed { i, s ->
            val dur = durationMs(s)
            TrackInfo(
                index = i, id = s.serial, type = s.type, codec = s.codec, codecTag = s.tag, width = s.width, height = s.height,
                frameRate = if (s.fpsDen > 0 && s.fpsNum > 0) (s.fpsNum * 1000.0 / s.fpsDen).roundToLong() / 1000.0 else null,
                channels = s.channels, sampleRate = s.sampleRate, bitDepth = s.bitDepth, bitrate = s.bitrate, language = s.language, durationMs = dur,
            )
        }
        val durationMs = tracks.mapNotNull { it.durationMs }.maxOrNull()

        if (size < 0) warnings += IntegrityWarning(IntegrityCode.SIZE_UNKNOWN, "source size unknown: duration and truncation not checked")
        if (tracks.isEmpty()) warnings += IntegrityWarning(IntegrityCode.NO_TRACKS, "no stream with a readable identification header")
        if (size > 0) {
            if (lastEnd > size) warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "the last page declares ${lastEnd - size} bytes more than the file has")
            else if (!sawEos && tracks.isNotEmpty()) warnings += IntegrityWarning(IntegrityCode.NO_END_MARKER, "no end-of-stream page: the file was cut or the recording was not closed")
            if (durationMs == null && tracks.isNotEmpty()) warnings += IntegrityWarning(IntegrityCode.DURATION_UNKNOWN, "no granule position found in the last pages")
        }
        return MediaInfo(
            container = ContainerFormat.OGG,
            containerDetail = "streams=${streams.size}",
            tracks = tracks,
            durationMs = durationMs,
            bitrate = if (size > 0 && durationMs != null && durationMs > 0) size * 8000 / durationMs else null,
            sizeBytes = size.takeIf { it >= 0 },
            tags = tags,
            warnings = warnings,
        )
    }

    private fun durationMs(s: Stream): Long? {
        val g = s.lastGranule
        if (g < 0) return null
        return when (s.codec) {
            Codecs.OPUS -> ((g - s.preSkip).coerceAtLeast(0)) * 1000 / 48_000
            Codecs.THEORA -> if (s.fpsNum > 0) { val frames = (g ushr s.kfShift) + (g and ((1L shl s.kfShift) - 1)); frames * 1000 * s.fpsDen / s.fpsNum } else null
            else -> s.sampleRate?.takeIf { it > 0 }?.let { g * 1000 / it }
        }
    }

    private fun ident(p: ByteArray, s: Stream) {
        when {
            p.startsWithAscii("OpusHead") -> {
                val b = Buf(p, 8)
                b.skip(1)
                s.codec = Codecs.OPUS; s.tag = "OpusHead"; s.type = TrackType.AUDIO
                s.channels = b.u8(); s.preSkip = b.u16le()
                b.u32le()
                s.sampleRate = 48_000
            }
            p.size > 7 && p[0].toInt() == 1 && p.startsWithAscii("vorbis", 1) -> {
                val b = Buf(p, 7)
                b.skip(4)
                s.codec = Codecs.VORBIS; s.tag = "vorbis"; s.type = TrackType.AUDIO
                s.channels = b.u8(); s.sampleRate = b.u32le().toInt()
                b.skip(4)
                val nominal = b.i32le()
                if (nominal > 0) s.bitrate = nominal.toLong()
            }
            p.size > 7 && (p[0].toInt() and 0xFF) == 0x80 && p.startsWithAscii("theora", 1) -> {
                val b = Buf(p, 7)
                b.skip(3 + 2 + 2)
                s.codec = Codecs.THEORA; s.tag = "theora"; s.type = TrackType.VIDEO
                s.width = b.u24(); s.height = b.u24()
                b.skip(2)
                s.fpsNum = b.u32(); s.fpsDen = b.u32()
                b.skip(3 + 3 + 1)
                val nombr = b.u24()
                if (nombr > 0) s.bitrate = nombr.toLong()
                val x = b.u16()
                s.kfShift = x shr 5 and 31
            }
            p.size > 13 && (p[0].toInt() and 0xFF) == 0x7F && p.startsWithAscii("FLAC", 1) -> {
                s.codec = Codecs.FLAC; s.tag = "FLAC"; s.type = TrackType.AUDIO
                // 0x7F "FLAC" major minor headers(2) "fLaC" block header(4) STREAMINFO
                if (p.size >= 17 + 18) BmffInspector.flacStreamInfo(p.copyOfRange(17, 17 + 18))?.let { s.sampleRate = it.sampleRate; s.channels = it.channels; s.bitDepth = it.bitsPerSample }
            }
            p.startsWithAscii("Speex   ") -> {
                val b = Buf(p, 36)
                s.codec = Codecs.SPEEX; s.tag = "Speex"; s.type = TrackType.AUDIO
                s.sampleRate = b.u32le().toInt()
                b.skip(8)
                s.channels = b.u32le().toInt()
            }
            p.startsWithAscii("fishead") -> s.skeleton = true
        }
    }

    private fun comments(p: ByteArray, s: Stream, tags: MutableMap<String, String>) {
        val start = when {
            p.startsWithAscii("OpusTags") -> 8
            p.size > 7 && p[0].toInt() == 3 && p.startsWithAscii("vorbis", 1) -> 7
            p.size > 7 && (p[0].toInt() and 0xFF) == 0x81 && p.startsWithAscii("theora", 1) -> 7
            else -> return
        }
        vorbisComments(Buf(p, start), tags)?.let { s.language = it }
    }

    /** Parses a Vorbis comment block into [tags]; returns the LANGUAGE value if any. */
    internal fun vorbisComments(b: Buf, tags: MutableMap<String, String>): String? {
        var language: String? = null
        val vendor = b.u32le()
        if (vendor > b.remaining) return null
        b.utf8(vendor.toInt()).cleanTag()?.let { tags.putIfAbsent("encoder", it) }
        val n = b.u32le()
        var i = 0L
        while (i++ < n && b.remaining >= 4) {
            val len = b.u32le()
            if (len > b.remaining) break
            if (len > 2048) { b.skip(len.toInt()); continue }
            val text = b.utf8(len.toInt())
            val eq = text.indexOf('=')
            if (eq <= 0) continue
            val key = text.substring(0, eq).lowercase()
            val value = text.substring(eq + 1).cleanTag() ?: continue
            if (key == "language") language = value.cleanLanguage()
            if (key != "metadata_block_picture") tags.putIfAbsent(key, value)
        }
        return language
    }
}
