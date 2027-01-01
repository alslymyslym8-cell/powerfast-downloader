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
import com.powerfast.media.core.cleanTag
import com.powerfast.media.core.readAt
import com.powerfast.media.core.startsWithAscii
import kotlin.math.roundToLong

/** RIFF containers: WAV (incl. RF64 and WAVE_FORMAT_EXTENSIBLE) and basic AVI (avih, strh, strf). */
internal object RiffInspector {
    fun isWav(head: ByteArray): Boolean = (head.startsWithAscii("RIFF") || head.startsWithAscii("RF64")) && head.startsWithAscii("WAVE", 8)
    fun isAvi(head: ByteArray): Boolean = head.startsWithAscii("RIFF") && head.startsWithAscii("AVI ", 8)

    private class Chunk(val id: String, val body: Long, val size: Long) {
        val next: Long get() = body + size + (size and 1)
    }

    private fun chunks(src: ByteSource, from: Long, to: Long, limit: Int = 10_000): Sequence<Chunk> = sequence {
        var pos = from
        var n = 0
        while (pos + 8 <= to && n++ < limit) {
            val h = src.readAt(pos, 8)
            if (h.size < 8) break
            val b = Buf(h)
            val c = Chunk(b.ascii(4), pos + 8, b.u32le())
            yield(c)
            pos = c.next
        }
    }

    private val INFO_KEYS = mapOf("INAM" to "title", "IART" to "artist", "IPRD" to "album", "ICRD" to "date", "IGNR" to "genre", "ICMT" to "comment", "ISFT" to "encoder", "ICOP" to "copyright")

    private fun info(src: ByteSource, list: Chunk, end: Long, tags: MutableMap<String, String>) {
        for (c in chunks(src, list.body + 4, minOf(list.body + list.size, end), 200)) {
            val key = INFO_KEYS[c.id] ?: continue
            if (c.size > 4096) continue
            String(src.readAt(c.body, c.size.toInt()), Charsets.UTF_8).cleanTag()?.let { tags.putIfAbsent(key, it) }
        }
    }

    internal fun waveCodec(tag: Int): String = when (tag) {
        0x0001 -> Codecs.PCM
        0x0003 -> Codecs.PCM_FLOAT
        0x0006 -> Codecs.PCM_ALAW
        0x0007 -> Codecs.PCM_MULAW
        0x0002, 0x0011 -> Codecs.ADPCM
        0x0050 -> Codecs.MP2
        0x0055 -> Codecs.MP3
        0x00FF, 0x1600, 0x1610, 0x706D -> Codecs.AAC
        0x0160, 0x0161, 0x0162, 0x0163 -> Codecs.WMA
        0x2000 -> Codecs.AC3
        0x2001 -> Codecs.DTS
        0xF1AC -> Codecs.FLAC
        0x704F -> Codecs.OPUS
        0x566F, 0x6771 -> Codecs.VORBIS
        else -> Codecs.UNKNOWN
    }

    private class WaveFormat(val tag: Int, val channels: Int, val sampleRate: Int, val byteRate: Long, val bits: Int)

    private fun waveFormat(b: Buf): WaveFormat {
        var tag = b.u16le()
        val ch = b.u16le(); val rate = b.u32le().toInt(); val byteRate = b.u32le()
        b.skip(2)
        val bits = if (b.remaining >= 2) b.u16le() else 0
        if (tag == 0xFFFE && b.remaining >= 2 + 2 + 4 + 2) { b.skip(8); tag = b.u16le() }
        return WaveFormat(tag, ch, rate, byteRate, bits)
    }

    fun inspectWav(src: ByteSource): MediaInfo {
        val warnings = ArrayList<IntegrityWarning>()
        val size = src.size
        val limit = if (size >= 0) size else Long.MAX_VALUE
        val head = Buf(src.readAt(0, 12))
        val rf64 = head.ascii(4) == "RF64"
        val riffSize = head.u32le()
        var fmt: WaveFormat? = null
        var dataAt = -1L
        var dataSize = -1L
        var ds64Data = -1L
        val tags = LinkedHashMap<String, String>()
        for (c in chunks(src, 12, limit)) {
            try {
                when (c.id) {
                    "ds64" -> { val b = Buf(src.readAt(c.body, 24)); b.skip(8); ds64Data = b.u64le() }
                    "fmt " -> fmt = waveFormat(Buf(src.readAt(c.body, minOf(c.size, 64).toInt())))
                    "data" -> { dataAt = c.body; dataSize = if (c.size == 0xFFFFFFFFL && ds64Data >= 0) ds64Data else c.size }
                    "LIST" -> if (src.readAt(c.body, 4).startsWithAscii("INFO")) info(src, c, limit, tags)
                }
            } catch (e: MalformedMedia) {
                warnings += IntegrityWarning(IntegrityCode.MALFORMED, "chunk '${c.id}': ${e.message}")
            }
            if (c.id == "data" && c.size == 0xFFFFFFFFL) break
        }
        if (size < 0) warnings += IntegrityWarning(IntegrityCode.SIZE_UNKNOWN, "source size unknown: truncation not checked")
        val f = fmt
        var available = dataSize
        if (dataAt < 0) warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "no data chunk")
        else if (size >= 0 && dataAt + dataSize > size) {
            available = size - dataAt
            warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "data chunk declares $dataSize bytes, the file has $available")
        } else if (size >= 0 && !rf64 && riffSize + 8 > size) {
            warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "RIFF declares ${riffSize + 8} bytes, the file has $size")
        }
        if (f == null) warnings += IntegrityWarning(IntegrityCode.NO_TRACKS, "no fmt chunk")
        val durationMs = if (f != null && f.byteRate > 0 && available >= 0) available * 1000 / f.byteRate else null
        if (f != null && durationMs == null) warnings += IntegrityWarning(IntegrityCode.DURATION_UNKNOWN, "byte rate or data size missing")
        val tracks = if (f == null) emptyList() else listOf(
            TrackInfo(
                index = 0, id = null, type = TrackType.AUDIO, codec = waveCodec(f.tag), codecTag = "wFormatTag 0x%04X".format(f.tag),
                channels = f.channels, sampleRate = f.sampleRate, bitDepth = f.bits.takeIf { it > 0 }, bitrate = (f.byteRate * 8).takeIf { it > 0 }, durationMs = durationMs,
            ),
        )
        return MediaInfo(
            container = ContainerFormat.WAV, containerDetail = if (rf64) "RF64" else "RIFF", tracks = tracks, durationMs = durationMs,
            bitrate = f?.let { (it.byteRate * 8).takeIf { r -> r > 0 } }, sizeBytes = size.takeIf { it >= 0 }, tags = tags, warnings = warnings,
        )
    }

    private val VIDEO_FOURCC = mapOf(
        "H264" to Codecs.H264, "X264" to Codecs.H264, "AVC1" to Codecs.H264, "DAVC" to Codecs.H264, "HEVC" to Codecs.HEVC, "H265" to Codecs.HEVC, "X265" to Codecs.HEVC,
        "HVC1" to Codecs.HEVC, "XVID" to Codecs.MPEG4, "DIVX" to Codecs.MPEG4, "DX50" to Codecs.MPEG4, "FMP4" to Codecs.MPEG4, "MP4V" to Codecs.MPEG4,
        "MJPG" to Codecs.MJPEG, "MP42" to Codecs.MSMPEG4, "MP43" to Codecs.MSMPEG4, "DIV3" to Codecs.MSMPEG4, "WMV1" to Codecs.WMV, "WMV2" to Codecs.WMV,
        "WMV3" to Codecs.WMV, "WVC1" to Codecs.VC1, "MPG1" to Codecs.MPEG1_VIDEO, "MPG2" to Codecs.MPEG2_VIDEO, "VP80" to Codecs.VP8, "VP90" to Codecs.VP9,
        "AV01" to Codecs.AV1, "DVSD" to Codecs.DV, "H263" to Codecs.H263,
    )

    fun inspectAvi(src: ByteSource): MediaInfo {
        val warnings = ArrayList<IntegrityWarning>()
        val size = src.size
        val limit = if (size >= 0) size else Long.MAX_VALUE
        val riffSize = Buf(src.readAt(4, 4)).u32le()
        val riffEnd = minOf(8 + riffSize, limit)
        var microPerFrame = 0L
        var totalFrames = 0L
        var flags = 0L
        var mainW = 0
        var mainH = 0
        var hasIndex = false
        var hasMovi = false
        val tracks = ArrayList<TrackInfo>()
        val tags = LinkedHashMap<String, String>()
        for (c in chunks(src, 12, riffEnd)) {
            try {
                when (c.id) {
                    "LIST" -> when (String(src.readAt(c.body, 4), Charsets.ISO_8859_1)) {
                        "hdrl" -> for (h in chunks(src, c.body + 4, minOf(c.body + c.size, limit), 200)) {
                            if (h.id == "avih") {
                                val b = Buf(src.readAt(h.body, 56))
                                microPerFrame = b.u32le(); b.skip(8); flags = b.u32le(); totalFrames = b.u32le(); b.skip(12)
                                mainW = b.u32le().toInt(); mainH = b.u32le().toInt()
                            }
                            if (h.id == "LIST" && src.readAt(h.body, 4).startsWithAscii("strl")) {
                                stream(src, h, minOf(h.body + h.size, limit), tracks.size)?.let { tracks += it }
                                if (src.readAt(h.body, 4).startsWithAscii("strl")) for (x in chunks(src, h.body + 4, minOf(h.body + h.size, limit), 20)) if (x.id == "indx") hasIndex = true
                            }
                        }
                        "INFO" -> info(src, c, limit, tags)
                        "movi" -> {
                            hasMovi = true
                            if (size >= 0 && c.body + c.size > size) warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "the movi list declares ${c.size} bytes, the file has ${size - c.body}")
                        }
                    }
                    "idx1" -> hasIndex = true
                }
            } catch (e: MalformedMedia) {
                warnings += IntegrityWarning(IntegrityCode.MALFORMED, "chunk '${c.id}': ${e.message}")
            }
        }
        if (size < 0) warnings += IntegrityWarning(IntegrityCode.SIZE_UNKNOWN, "source size unknown: truncation not checked")
        if (size >= 0 && 8 + riffSize > size && warnings.none { it.code == IntegrityCode.TRUNCATED }) {
            warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "RIFF declares ${8 + riffSize} bytes, the file has $size")
        }
        if (!hasMovi) warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "no movi list (media data)")
        if (flags and 0x10 != 0L && !hasIndex) warnings += IntegrityWarning(IntegrityCode.INDEX_MISSING, "the header announces an index (idx1) that is not in the file: seeking may not work")
        if (tracks.isEmpty()) warnings += IntegrityWarning(IntegrityCode.NO_TRACKS, "no stream list in the header")
        var durationMs = if (microPerFrame > 0 && totalFrames > 0) microPerFrame * totalFrames / 1000 else null
        if (durationMs == null) durationMs = tracks.mapNotNull { it.durationMs }.maxOrNull()
        if (durationMs == null) warnings += IntegrityWarning(IntegrityCode.DURATION_UNKNOWN, "frame count or frame time missing")
        val fixed = tracks.map { if (it.type == TrackType.VIDEO && (it.width == null || it.width == 0) && mainW > 0) it.copy(width = mainW, height = mainH) else it }
        return MediaInfo(
            container = ContainerFormat.AVI, tracks = fixed, durationMs = durationMs,
            bitrate = if (size > 0 && durationMs != null && durationMs > 0) size * 8000 / durationMs else null,
            sizeBytes = size.takeIf { it >= 0 }, tags = tags, warnings = warnings,
        )
    }

    private fun stream(src: ByteSource, strl: Chunk, end: Long, index: Int): TrackInfo? {
        var type = ""
        var handler = ""
        var scale = 0L
        var rate = 0L
        var length = 0L
        var name: String? = null
        var strf: ByteArray? = null
        for (c in chunks(src, strl.body + 4, end, 20)) when (c.id) {
            "strh" -> {
                val b = Buf(src.readAt(c.body, 56))
                type = b.ascii(4); handler = b.ascii(4)
                b.skip(4 + 2 + 2 + 4)
                scale = b.u32le(); rate = b.u32le(); b.skip(4); length = b.u32le()
            }
            "strf" -> strf = src.readAt(c.body, minOf(c.size, 64).toInt())
            "strn" -> name = String(src.readAt(c.body, minOf(c.size, 256).toInt()), Charsets.UTF_8).cleanTag()
        }
        val f = strf ?: return null
        val durationMs = if (rate > 0 && scale > 0 && length > 0) length * scale * 1000 / rate else null
        return when (type) {
            "vids" -> {
                val b = Buf(f)
                b.skip(4)
                val w = b.i32le(); val h = b.i32le()
                b.skip(4)
                val fourcc = b.ascii(4)
                val tag = if (fourcc.all { it.code in 32..126 }) fourcc else handler
                TrackInfo(
                    index = index, id = index.toLong(), type = TrackType.VIDEO, codec = VIDEO_FOURCC[tag.uppercase()] ?: VIDEO_FOURCC[handler.uppercase()] ?: Codecs.UNKNOWN,
                    codecTag = tag.trim(), width = w, height = kotlin.math.abs(h),
                    frameRate = if (scale > 0 && rate > 0) (rate * 1000.0 / scale).roundToLong() / 1000.0 else null, durationMs = durationMs, title = name,
                )
            }
            "auds" -> {
                val w = waveFormat(Buf(f))
                TrackInfo(
                    index = index, id = index.toLong(), type = TrackType.AUDIO, codec = waveCodec(w.tag), codecTag = "wFormatTag 0x%04X".format(w.tag),
                    channels = w.channels, sampleRate = w.sampleRate, bitDepth = w.bits.takeIf { it > 0 }, bitrate = (w.byteRate * 8).takeIf { it > 0 }, durationMs = durationMs, title = name,
                )
            }
            "txts" -> TrackInfo(index = index, id = index.toLong(), type = TrackType.SUBTITLE, codec = Codecs.UNKNOWN, codecTag = handler.trim(), durationMs = durationMs, title = name)
            else -> null
        }
    }
}
