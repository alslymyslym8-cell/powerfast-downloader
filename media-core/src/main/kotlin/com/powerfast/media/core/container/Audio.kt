package com.powerfast.media.core.container

import com.powerfast.media.core.Bits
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

/** ID3v2 tag at the start of MP3, AAC and FLAC files: its size, and the common text frames. */
internal object Id3 {
    class Tag(val size: Long, val tags: Map<String, String>)

    private val FRAMES = mapOf(
        "TIT2" to "title", "TPE1" to "artist", "TALB" to "album", "TDRC" to "date", "TYER" to "date", "TCON" to "genre", "TRCK" to "track", "TPE2" to "album_artist",
        "TSSE" to "encoder", "TT2" to "title", "TP1" to "artist", "TAL" to "album", "TYE" to "date", "TCO" to "genre", "TRK" to "track",
    )

    private fun syncsafe(b: Buf): Long = ((b.u8() and 0x7F).toLong() shl 21) or ((b.u8() and 0x7F).toLong() shl 14) or ((b.u8() and 0x7F).toLong() shl 7) or (b.u8() and 0x7F).toLong()

    fun read(src: ByteSource): Tag {
        val h = src.readAt(0, 10)
        if (h.size < 10 || !h.startsWithAscii("ID3")) return Tag(0, emptyMap())
        val b = Buf(h, 3)
        val major = b.u8(); b.skip(1)
        val flags = b.u8()
        val bodySize = syncsafe(b)
        val total = 10 + bodySize + (if (flags and 0x10 != 0) 10 else 0)
        val tags = LinkedHashMap<String, String>()
        try {
            val body = Buf(src.readAt(10, minOf(bodySize, 256L * 1024).toInt()))
            if (flags and 0x40 != 0 && major >= 3) { val ext = if (major == 4) syncsafe(body) - 4 else body.u32(); body.skip(ext.toInt()) }
            val idLen = if (major == 2) 3 else 4
            while (body.remaining > idLen + 6) {
                val id = body.ascii(idLen)
                if (id[0].code == 0) break
                val size = when (major) { 2 -> body.u24().toLong(); 4 -> syncsafe(body); else -> body.u32() }
                if (major != 2) body.skip(2)
                if (size <= 0 || size > body.remaining) break
                val frame = body.bytes(size.toInt())
                val key = FRAMES[id] ?: continue
                if (frame.size < 2 || frame.size > 2048) continue
                val text = when (frame[0].toInt()) {
                    0 -> String(frame, 1, frame.size - 1, Charsets.ISO_8859_1)
                    1 -> String(frame, 1, frame.size - 1, Charsets.UTF_16)
                    2 -> String(frame, 1, frame.size - 1, Charsets.UTF_16BE)
                    else -> String(frame, 1, frame.size - 1, Charsets.UTF_8)
                }
                text.cleanTag()?.let { tags.putIfAbsent(key, it) }
            }
        } catch (_: MalformedMedia) {
            // tags are best effort
        }
        return Tag(total, tags)
    }
}

/** Native FLAC: STREAMINFO and Vorbis comments. */
internal object FlacInspector {
    fun inspect(src: ByteSource, id3: Id3.Tag): MediaInfo {
        val warnings = ArrayList<IntegrityWarning>()
        val size = src.size
        val tags = LinkedHashMap(id3.tags)
        var pos = id3.size + 4
        var info: BmffInspector.FlacInfo? = null
        var blocks = 0
        var complete = false
        while (blocks++ < 128) {
            val h = src.readAt(pos, 4)
            if (h.size < 4) break
            val last = h[0].toInt() and 0x80 != 0
            val type = h[0].toInt() and 0x7F
            val len = Buf(h, 1).u24()
            if (type == 0 && len >= 34) info = BmffInspector.flacStreamInfo(src.readAt(pos + 4, 18))
            if (type == 4 && len <= 1 shl 20) runCatching { OggInspector.vorbisComments(Buf(src.readAt(pos + 4, len)), tags) }
            pos += 4 + len
            if (last) { complete = true; break }
        }
        if (size < 0) warnings += IntegrityWarning(IntegrityCode.SIZE_UNKNOWN, "source size unknown: truncation not checked")
        if (!complete || (size >= 0 && pos > size)) warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "the metadata blocks run past the end of the file")
        else if (size >= 0 && pos == size) warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "metadata only: no audio frames")
        val i = info
        if (i == null) warnings += IntegrityWarning(IntegrityCode.NO_TRACKS, "no STREAMINFO block")
        val durationMs = if (i != null && i.totalSamples > 0) i.totalSamples * 1000 / i.sampleRate else null
        if (i != null && durationMs == null) warnings += IntegrityWarning(IntegrityCode.DURATION_UNKNOWN, "STREAMINFO does not state the total number of samples")
        val bitrate = if (size > pos && durationMs != null && durationMs > 0) (size - pos) * 8000 / durationMs else null
        val tracks = if (i == null) emptyList() else listOf(
            TrackInfo(index = 0, id = null, type = TrackType.AUDIO, codec = Codecs.FLAC, codecTag = "fLaC", codecString = "flac", channels = i.channels,
                sampleRate = i.sampleRate, bitDepth = i.bitsPerSample, bitrate = bitrate, durationMs = durationMs),
        )
        return MediaInfo(ContainerFormat.FLAC, tracks = tracks, durationMs = durationMs, bitrate = bitrate, sizeBytes = size.takeIf { it >= 0 }, tags = tags, warnings = warnings)
    }
}

/** MPEG audio (MP3, also layers I/II): first frame header, Xing/Info and VBRI headers, ID3. */
internal object Mp3Inspector {
    private val BITRATES_V1 = arrayOf(
        intArrayOf(0, 32, 64, 96, 128, 160, 192, 224, 256, 288, 320, 352, 384, 416, 448),
        intArrayOf(0, 32, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 384),
        intArrayOf(0, 32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320),
    )
    private val BITRATES_V2 = arrayOf(
        intArrayOf(0, 32, 48, 56, 64, 80, 96, 112, 128, 144, 160, 176, 192, 224, 256),
        intArrayOf(0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160),
        intArrayOf(0, 8, 16, 24, 32, 40, 48, 56, 64, 80, 96, 112, 128, 144, 160),
    )
    private val RATES = intArrayOf(44100, 48000, 32000)

    class Frame(val version: Int, val layer: Int, val bitrate: Int, val sampleRate: Int, val channels: Int, val length: Int, val samples: Int)

    /** Parses a 4-byte frame header; null when it is not a valid one. [version]: 1, 2 or 25 (MPEG 2.5). */
    fun frame(a: ByteArray, at: Int): Frame? {
        if (at + 4 > a.size) return null
        val h = Buf(a, at).u32()
        if (h ushr 21 != 0x7FFL) return null
        val v = (h ushr 19 and 3).toInt(); val l = (h ushr 17 and 3).toInt()
        val bi = (h ushr 12 and 15).toInt(); val si = (h ushr 10 and 3).toInt()
        val pad = (h ushr 9 and 1).toInt(); val mode = (h ushr 6 and 3).toInt()
        if (v == 1 || l == 0 || bi == 0 || bi == 15 || si == 3) return null
        val version = when (v) { 3 -> 1; 2 -> 2; else -> 25 }
        val layer = 4 - l
        val kbps = (if (version == 1) BITRATES_V1 else BITRATES_V2)[layer - 1][bi]
        val rate = RATES[si] / (when (version) { 1 -> 1; 2 -> 2; else -> 4 })
        val samples = when (layer) { 1 -> 384; 2 -> 1152; else -> if (version == 1) 1152 else 576 }
        val length = if (layer == 1) (12 * kbps * 1000 / rate + pad) * 4 else samples / 8 * kbps * 1000 / rate + pad
        return Frame(version, layer, kbps * 1000, rate, if (mode == 3) 1 else 2, length, samples)
    }

    /** Offset of the first frame that is followed by another valid frame, or -1. */
    fun firstFrame(a: ByteArray, from: Int = 0): Int {
        var i = from
        while (i + 4 <= a.size) {
            if (a[i] == 0xFF.toByte()) {
                val f = frame(a, i)
                if (f != null && f.length > 4) {
                    val next = i + f.length
                    if (next + 4 > a.size || frame(a, next)?.let { it.layer == f.layer && it.sampleRate == f.sampleRate } == true) return i
                }
            }
            i++
        }
        return -1
    }

    fun inspect(src: ByteSource, id3: Id3.Tag): MediaInfo {
        val warnings = ArrayList<IntegrityWarning>()
        val size = src.size
        val window = src.readAt(id3.size, 64 * 1024)
        val at = firstFrame(window)
        if (at < 0) return MediaInfo(ContainerFormat.MP3, sizeBytes = size.takeIf { it >= 0 }, tags = id3.tags,
            warnings = listOf(IntegrityWarning(IntegrityCode.NO_TRACKS, "no MPEG audio frame after the ID3 tag")))
        val f = frame(window, at)!!
        val audioStart = id3.size + at
        var audioEnd = size
        if (size >= 128 && src.readAt(size - 128, 3).startsWithAscii("TAG")) audioEnd -= 128

        var frames = -1L
        var bytes = -1L
        var vbr: String? = null
        val side = if (f.layer != 3) 0 else if (f.version == 1) (if (f.channels == 1) 17 else 32) else (if (f.channels == 1) 9 else 17)
        val x = at + 4 + side
        if (f.layer == 3 && (window.startsWithAscii("Xing", x) || window.startsWithAscii("Info", x))) {
            vbr = String(window, x, 4, Charsets.ISO_8859_1)
            runCatching {
                val b = Buf(window, x + 4)
                val flags = b.u32()
                if (flags and 1 != 0L) frames = b.u32()
                if (flags and 2 != 0L) bytes = b.u32()
            }
        } else if (window.startsWithAscii("VBRI", at + 36)) {
            vbr = "VBRI"
            runCatching { val b = Buf(window, at + 36 + 10); bytes = b.u32(); frames = b.u32() }
        }

        var durationMs: Long? = null
        var estimated = false
        var bitrate: Long? = f.bitrate.toLong()
        val audioBytes = if (size >= 0) audioEnd - audioStart else -1
        if (frames > 0) {
            durationMs = frames * f.samples * 1000 / f.sampleRate
            val total = if (bytes > 0) bytes else audioBytes
            if (total > 0 && durationMs > 0) bitrate = total * 8000 / durationMs
            if (bytes > 0 && audioBytes >= 0 && audioBytes < bytes * 0.98) {
                warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "the $vbr header declares $bytes audio bytes, the file has $audioBytes")
            }
        } else if (audioBytes > 0 && f.bitrate > 0) {
            durationMs = audioBytes * 8000 / f.bitrate
            estimated = true
        }
        if (size < 0) warnings += IntegrityWarning(IntegrityCode.SIZE_UNKNOWN, "source size unknown: duration and truncation not checked")
        if (durationMs == null) warnings += IntegrityWarning(IntegrityCode.DURATION_UNKNOWN, "no Xing/VBRI header and the size is unknown")
        val codec = when (f.layer) { 3 -> Codecs.MP3; else -> Codecs.MP2 }
        val versionName = when (f.version) { 1 -> "MPEG-1"; 2 -> "MPEG-2"; else -> "MPEG-2.5" }
        val track = TrackInfo(
            index = 0, id = null, type = TrackType.AUDIO, codec = codec, codecTag = "$versionName Layer ${"I".repeat(f.layer)}",
            profile = when (vbr) { "Xing", "VBRI" -> "VBR"; "Info" -> "CBR"; else -> null },
            channels = f.channels, sampleRate = f.sampleRate, bitrate = bitrate, durationMs = durationMs,
        )
        return MediaInfo(
            container = ContainerFormat.MP3, containerDetail = listOfNotNull("id3v2=${id3.size}".takeIf { id3.size > 0 }, vbr).joinToString(" ").ifEmpty { null },
            tracks = listOf(track), durationMs = durationMs, durationEstimated = estimated, bitrate = bitrate, sizeBytes = size.takeIf { it >= 0 }, tags = id3.tags, warnings = warnings,
        )
    }
}

/** AAC in ADTS framing: header fields, and duration by walking frame headers (estimated beyond the scan limit). */
internal object AdtsInspector {
    private val RATES = intArrayOf(96000, 88200, 64000, 48000, 44100, 32000, 24000, 22050, 16000, 12000, 11025, 8000, 7350)
    private const val SCAN = 4L shl 20

    class Header(val profile: Int, val sampleRate: Int, val channels: Int, val length: Int, val blocks: Int)

    fun header(a: ByteArray, at: Int): Header? {
        if (at + 7 > a.size) return null
        if (a[at] != 0xFF.toByte() || a[at + 1].toInt() and 0xF6 != 0xF0) return null
        val bits = Bits(a, (at + 2) * 8)
        val profile = bits.int(2) + 1
        val fi = bits.int(4)
        bits.skip(1)
        val ch = bits.int(3)
        bits.skip(4)
        val len = bits.int(13)
        bits.skip(11)
        val blocks = bits.int(2) + 1
        if (fi >= RATES.size || len < 7) return null
        return Header(profile, RATES[fi], if (ch == 7) 8 else ch, len, blocks)
    }

    fun looksLike(a: ByteArray, at: Int): Boolean {
        val h = header(a, at) ?: return false
        val next = at + h.length
        return next + 7 > a.size || header(a, next)?.sampleRate == h.sampleRate
    }

    fun inspect(src: ByteSource, id3: Id3.Tag): MediaInfo {
        val warnings = ArrayList<IntegrityWarning>()
        val size = src.size
        val start = id3.size
        val first = header(src.readAt(start, 7), 0)
            ?: return MediaInfo(ContainerFormat.AAC_ADTS, sizeBytes = size.takeIf { it >= 0 }, warnings = listOf(IntegrityWarning(IntegrityCode.NO_TRACKS, "no ADTS frame after the ID3 tag")))
        var pos = start
        var blocks = 0L
        var chunkAt = -1L
        var chunk = ByteArray(0)
        var cut = false
        while (pos - start < SCAN) {
            if (pos < chunkAt || pos + 7 > chunkAt + chunk.size) { chunkAt = pos; chunk = src.readAt(pos, 256 * 1024) }
            val h = header(chunk, (pos - chunkAt).toInt()) ?: break
            if (size >= 0 && pos + h.length > size) { cut = true; break }
            blocks += h.blocks
            pos += h.length
        }
        val scanned = pos - start
        val whole = size >= 0 && pos >= size
        var durationMs: Long? = null
        var estimated = false
        if (blocks > 0) {
            val scannedMs = blocks * 1024 * 1000 / first.sampleRate
            if (whole || cut || size < 0 || scanned < SCAN) durationMs = scannedMs else { durationMs = (scannedMs.toDouble() * (size - start) / scanned).toLong(); estimated = true }
        }
        if (cut) warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "the last frame is incomplete")
        else if (size >= 0 && !whole && scanned < SCAN) warnings += IntegrityWarning(IntegrityCode.MALFORMED, "frame sync lost at offset $pos")
        if (size < 0) warnings += IntegrityWarning(IntegrityCode.SIZE_UNKNOWN, "source size unknown: truncation not checked")
        val bitrate = if (durationMs != null && durationMs > 0 && size > 0) (size - start) * 8000 / durationMs else null
        val aot = first.profile
        val track = TrackInfo(
            index = 0, id = null, type = TrackType.AUDIO, codec = Codecs.AAC, codecTag = "ADTS", codecString = "mp4a.40.$aot",
            profile = when (aot) { 1 -> "AAC Main"; 2 -> "AAC-LC"; 3 -> "AAC SSR"; else -> "AAC LTP" },
            channels = first.channels.takeIf { it > 0 }, sampleRate = first.sampleRate, bitrate = bitrate, durationMs = durationMs,
        )
        return MediaInfo(ContainerFormat.AAC_ADTS, tracks = listOf(track), durationMs = durationMs, durationEstimated = estimated, bitrate = bitrate,
            sizeBytes = size.takeIf { it >= 0 }, tags = id3.tags, warnings = warnings)
    }
}
