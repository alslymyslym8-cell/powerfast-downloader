package com.powerfast.media.core.container

import com.powerfast.media.core.Bits
import com.powerfast.media.core.Buf
import com.powerfast.media.core.ByteSource
import com.powerfast.media.core.Chapter
import com.powerfast.media.core.Codecs
import com.powerfast.media.core.ContainerFormat
import com.powerfast.media.core.IntegrityCode
import com.powerfast.media.core.IntegrityWarning
import com.powerfast.media.core.MalformedMedia
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.ProtectionInfo
import com.powerfast.media.core.ProtectionStatus
import com.powerfast.media.core.TrackInfo
import com.powerfast.media.core.TrackProtection
import com.powerfast.media.core.TrackType
import com.powerfast.media.core.cleanLanguage
import com.powerfast.media.core.cleanTag
import com.powerfast.media.core.hex
import com.powerfast.media.core.readAt
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * ISO base media file format: MP4, M4A, MOV, 3GP, fragmented MP4 / CMAF / DASH segments.
 * Reads the box tree only (ftyp, moov, trak, stsd configuration records, timing tables, protection
 * boxes). Sample data in `mdat` is never read, and nothing is decrypted: `sinf`/`pssh` are reported.
 */
internal object BmffInspector {
    private val TOP_LEVEL = setOf(
        "ftyp", "styp", "moov", "moof", "mdat", "free", "skip", "wide", "pnot", "sidx", "ssix", "prft", "emsg", "uuid", "meta", "mfra", "pdin", "junk",
    )

    private class Box(val type: String, val start: Long, val body: Long, val end: Long, val declaredEnd: Long) {
        val bodySize: Long get() = end - body
    }

    fun looksLike(head: ByteArray): Boolean {
        if (head.size < 8) return false
        val type = String(head, 4, 4, Charsets.ISO_8859_1)
        if (type !in TOP_LEVEL) return false
        val size = Buf(head).u32()
        return size == 0L || size == 1L || size >= 8
    }

    /** Walks sibling boxes in [from, to). A box that claims to pass [to] is clipped; [Box.declaredEnd] keeps the claim. */
    private fun boxes(src: ByteSource, from: Long, to: Long, limit: Int = 200_000): Sequence<Box> = sequence {
        var pos = from
        var n = 0
        while (pos + 8 <= to && n++ < limit) {
            val h = src.readAt(pos, 16)
            if (h.size < 8) break
            val b = Buf(h)
            var size = b.u32()
            val type = b.ascii(4)
            var header = 8
            if (size == 1L) {
                if (h.size < 16) break
                size = b.u64(); header = 16
            } else if (size == 0L) {
                size = if (to == Long.MAX_VALUE) Long.MAX_VALUE - pos else to - pos
            }
            if (size < header) break
            val declaredEnd = if (size > Long.MAX_VALUE - pos) Long.MAX_VALUE else pos + size
            yield(Box(type, pos, pos + header, minOf(declaredEnd, to), declaredEnd))
            if (declaredEnd >= to) break
            pos = declaredEnd
        }
    }

    private fun body(src: ByteSource, box: Box, cap: Int = 4 shl 20): Buf = Buf(src.readAt(box.body, minOf(box.bodySize, cap.toLong()).toInt(), cap))

    /** Child boxes inside an in-memory buffer (sample entries, sinf, udta items). */
    private fun children(b: Buf): List<Pair<String, Buf>> {
        val out = ArrayList<Pair<String, Buf>>()
        while (b.remaining >= 8) {
            var size = b.u32()
            val type = b.ascii(4)
            var header = 8
            if (size == 1L) { if (b.remaining < 8) break; size = b.u64(); header = 16 } else if (size == 0L) size = (b.remaining + 8).toLong()
            val payload = size - header
            if (payload < 0 || payload > b.remaining) break
            out += type to b.sub(payload.toInt())
        }
        return out
    }

    private class Trak {
        var id: Long? = null
        var enabled = true
        var tkhdWidth = 0
        var tkhdHeight = 0
        var timescale = 0L
        var mediaDuration = 0L
        var language: String? = null
        var handler = ""
        var name: String? = null
        var fourcc = ""
        var codec = Codecs.UNKNOWN
        var codecString: String? = null
        var profile: String? = null
        var width: Int? = null
        var height: Int? = null
        var channels: Int? = null
        var sampleRate: Int? = null
        var bitDepth: Int? = null
        var statedBitrate: Long? = null
        var protection: TrackProtection? = null
        var samples = 0L
        var totalDelta = 0L
        var totalBytes: Long? = null
        var defaultSampleDuration = 0L
        var fragmentEnd = 0L
    }

    fun inspect(src: ByteSource): MediaInfo {
        val warnings = ArrayList<IntegrityWarning>()
        val size = src.size
        val limit = if (size >= 0) size else Long.MAX_VALUE
        if (size < 0) warnings += IntegrityWarning(IntegrityCode.SIZE_UNKNOWN, "source size unknown: truncation not checked")

        var major: String? = null
        val brands = ArrayList<String>()
        var moov: Box? = null
        var hasFtyp = false
        var segmentOnly = false
        var hasMdat = false
        var lastMoof: Box? = null
        var moofCount = 0
        var sidxDurationMs: Long? = null
        val drm = LinkedHashSet<String>()

        for (box in boxes(src, 0, limit)) {
            when (box.type) {
                "ftyp", "styp" -> runCatching {
                    val b = body(src, box, 4096)
                    val m = b.ascii(4); b.skip(4)
                    if (box.type == "ftyp") { hasFtyp = true; major = m } else if (!hasFtyp) segmentOnly = true
                    if (major == null) major = m
                    while (b.remaining >= 4) b.ascii(4).let { if (it.isNotBlank() && it !in brands) brands += it }
                }
                "moov" -> if (moov == null) moov = box
                "moof" -> { lastMoof = box; moofCount++ }
                "mdat" -> hasMdat = true
                "sidx" -> runCatching { sidxDurationMs = (sidxDurationMs ?: 0) + sidxDuration(body(src, box, 1 shl 20)) }
                "pssh" -> runCatching { drm += psshSystem(body(src, box, 64)) }
            }
            if (size >= 0 && box.declaredEnd > size) {
                warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "box '${box.type}' at ${box.start} declares ${box.declaredEnd - box.start} bytes but the file ends ${box.declaredEnd - size} bytes early")
            }
        }

        val traks = ArrayList<Trak>()
        var movieTimescale = 0L
        var movieDuration = 0L
        var fragmentDuration = 0L
        var hasMvex = false
        val tags = LinkedHashMap<String, String>()
        val chapters = ArrayList<Chapter>()
        val trex = HashMap<Long, Long>()
        val moovBox = moov
        if (moovBox != null) {
            for (box in boxes(src, moovBox.body, moovBox.end)) {
                try {
                    when (box.type) {
                        "mvhd" -> {
                            val b = body(src, box, 256)
                            val v = b.u8(); b.skip(3)
                            if (v == 1) { b.skip(16); movieTimescale = b.u32(); movieDuration = b.u64() } else { b.skip(8); movieTimescale = b.u32(); movieDuration = b.u32().let { if (it == 0xFFFFFFFFL) 0 else it } }
                        }
                        "trak" -> traks += parseTrak(src, box)
                        "mvex" -> {
                            hasMvex = true
                            for (c in boxes(src, box.body, box.end)) {
                                val b = body(src, c, 64)
                                if (c.type == "mehd") { val v = b.u8(); b.skip(3); fragmentDuration = if (v == 1) b.u64() else b.u32() }
                                if (c.type == "trex") { b.skip(4); val id = b.u32(); b.skip(4); val d = b.u32(); trex[id] = d }
                            }
                        }
                        "udta" -> parseUdta(src, box, tags, chapters)
                        "meta" -> parseMeta(src, box, tags)
                        "pssh" -> drm += psshSystem(body(src, box, 64))
                    }
                } catch (e: MalformedMedia) {
                    warnings += IntegrityWarning(IntegrityCode.MALFORMED, "box '${box.type}' in moov: ${e.message}")
                }
            }
            // trex may come before or after the trak boxes
            traks.forEach { t -> t.id?.let { id -> trex[id]?.let { t.defaultSampleDuration = it } } }
        }

        val fragmented = hasMvex || moofCount > 0
        val moof = lastMoof
        if (moof != null && traks.isNotEmpty()) runCatching { parseLastFragment(src, moof, traks) }

        // Duration
        var durationMs: Long? = null
        if (movieTimescale > 0 && movieDuration > 0) durationMs = movieDuration * 1000 / movieTimescale
        if (durationMs == null && movieTimescale > 0 && fragmentDuration > 0) durationMs = fragmentDuration * 1000 / movieTimescale
        if (durationMs == null) durationMs = traks.mapNotNull { t -> if (t.timescale > 0 && t.fragmentEnd > 0) t.fragmentEnd * 1000 / t.timescale else null }.maxOrNull()
        if (durationMs == null) durationMs = sidxDurationMs?.takeIf { it > 0 }
        if (durationMs == null) durationMs = traks.mapNotNull { trackDurationMs(it) }.maxOrNull()

        val tracks = traks.mapIndexed { i, t -> toTrack(i, t, durationMs) }

        // Integrity
        if (moovBox == null) {
            val why = when {
                moofCount > 0 || segmentOnly -> "media fragment without its initialization segment (moov): track configuration is not in this file"
                hasMdat -> "movie box (moov) missing: the recording was not finalised or the file was cut before the index at its end"
                else -> "movie box (moov) missing"
            }
            warnings += IntegrityWarning(IntegrityCode.MOOV_MISSING, why)
        } else {
            if (tracks.isEmpty()) warnings += IntegrityWarning(IntegrityCode.NO_TRACKS, "moov has no trak box")
            if (durationMs == null || durationMs == 0L) warnings += IntegrityWarning(IntegrityCode.DURATION_UNKNOWN, "no duration in mvhd, mehd, sidx or the last fragment")
            if (!fragmented && durationMs != null) {
                val longest = traks.mapNotNull { trackDurationMs(it) }.maxOrNull()
                if (longest != null && abs(longest - durationMs) > maxOf(1000.0, durationMs * 0.03)) {
                    warnings += IntegrityWarning(IntegrityCode.DURATION_MISMATCH, "mvhd says $durationMs ms, the longest track says $longest ms")
                }
                val v = traks.filter { it.handler == "vide" }.mapNotNull { trackDurationMs(it) }.maxOrNull()
                val a = traks.filter { it.handler == "soun" }.mapNotNull { trackDurationMs(it) }.maxOrNull()
                if (v != null && a != null && abs(v - a) > maxOf(2000.0, maxOf(v, a) * 0.05)) {
                    warnings += IntegrityWarning(IntegrityCode.DURATION_MISMATCH, "video lasts $v ms, audio lasts $a ms")
                }
            }
        }

        val schemes = tracks.mapNotNull { it.protection?.scheme }.toSet()
        val protection = when {
            drm.isNotEmpty() -> ProtectionInfo(ProtectionStatus.DRM_SIGNALLED, schemes, drm.toList())
            tracks.any { it.encrypted } -> ProtectionInfo(ProtectionStatus.ENCRYPTED, schemes)
            else -> ProtectionInfo()
        }

        val container = if (major == "qt  " || (!hasFtyp && !segmentOnly && moovBox != null && moofCount == 0)) ContainerFormat.MOV else ContainerFormat.MP4
        val detail = buildList {
            major?.let { add("major=${it.trim()}") }
            if (brands.isNotEmpty()) add("compatible=${brands.joinToString(",") { it.trim() }}")
            if (fragmented) add("fragments=$moofCount")
            if (segmentOnly) add("media segment")
        }.joinToString(" ").ifEmpty { null }

        return MediaInfo(
            container = container,
            containerDetail = detail,
            tracks = tracks,
            durationMs = durationMs,
            bitrate = if (size > 0 && durationMs != null && durationMs > 0) size * 8000 / durationMs else null,
            sizeBytes = size.takeIf { it >= 0 },
            fragmented = fragmented,
            tags = tags,
            chapters = chapters,
            protection = protection,
            warnings = warnings,
        )
    }

    private fun trackDurationMs(t: Trak): Long? = if (t.timescale > 0 && t.mediaDuration > 0) t.mediaDuration * 1000 / t.timescale else null

    private fun toTrack(index: Int, t: Trak, movieDurationMs: Long?): TrackInfo {
        val type = when (t.handler) {
            "vide" -> TrackType.VIDEO
            "soun" -> TrackType.AUDIO
            "subt", "sbtl", "text", "clcp" -> TrackType.SUBTITLE
            else -> when (t.codec) {
                in Codecs.VIDEO -> TrackType.VIDEO
                in Codecs.AUDIO -> TrackType.AUDIO
                else -> TrackType.OTHER
            }
        }
        val durMs = trackDurationMs(t) ?: (if (t.timescale > 0 && t.fragmentEnd > 0) t.fragmentEnd * 1000 / t.timescale else null)
        var fps: Double? = null
        if (type == TrackType.VIDEO && t.timescale > 0) {
            fps = when {
                t.samples > 1 && t.totalDelta > 0 -> t.samples.toDouble() * t.timescale / t.totalDelta
                t.defaultSampleDuration > 0 -> t.timescale.toDouble() / t.defaultSampleDuration
                else -> null
            }?.let { (it * 1000).roundToLong() / 1000.0 }
        }
        val bytes = t.totalBytes
        val forBitrate = durMs ?: movieDurationMs
        val bitrate = t.statedBitrate?.takeIf { it > 0 } ?: if (bytes != null && bytes > 0 && forBitrate != null && forBitrate > 0) bytes * 8000 / forBitrate else null
        val w = t.width?.takeIf { it > 0 } ?: t.tkhdWidth.takeIf { it > 0 && type == TrackType.VIDEO }
        val h = t.height?.takeIf { it > 0 } ?: t.tkhdHeight.takeIf { it > 0 && type == TrackType.VIDEO }
        return TrackInfo(
            index = index, id = t.id, type = type, codec = t.codec, codecTag = t.fourcc, codecString = t.codecString, profile = t.profile,
            width = if (type == TrackType.VIDEO) w else null, height = if (type == TrackType.VIDEO) h else null, frameRate = fps,
            channels = t.channels, sampleRate = t.sampleRate, bitDepth = t.bitDepth, bitrate = bitrate, language = t.language,
            isDefault = t.enabled, isForced = null, durationMs = durMs, title = t.name, protection = t.protection,
        )
    }

    private fun parseTrak(src: ByteSource, trak: Box): Trak {
        val t = Trak()
        for (box in boxes(src, trak.body, trak.end)) {
            when (box.type) {
                "tkhd" -> {
                    val b = body(src, box, 256)
                    val v = b.u8(); val flags = b.u24()
                    t.enabled = flags and 1 != 0
                    if (v == 1) { b.skip(16); t.id = b.u32(); b.skip(4 + 8) } else { b.skip(8); t.id = b.u32(); b.skip(4 + 4) }
                    b.skip(8 + 2 + 2 + 2 + 2 + 36)
                    t.tkhdWidth = (b.u32() ushr 16).toInt(); t.tkhdHeight = (b.u32() ushr 16).toInt()
                }
                "mdia" -> for (m in boxes(src, box.body, box.end)) when (m.type) {
                    "mdhd" -> {
                        val b = body(src, m, 64)
                        val v = b.u8(); b.skip(3)
                        if (v == 1) { b.skip(16); t.timescale = b.u32(); t.mediaDuration = b.u64() } else { b.skip(8); t.timescale = b.u32(); t.mediaDuration = b.u32().let { if (it == 0xFFFFFFFFL) 0 else it } }
                        val lang = b.u16()
                        if (t.language == null && lang >= 0x400 && lang != 0x7FFF) {
                            t.language = String(charArrayOf(((lang shr 10 and 31) + 0x60).toChar(), ((lang shr 5 and 31) + 0x60).toChar(), ((lang and 31) + 0x60).toChar())).cleanLanguage()
                        }
                    }
                    "elng" -> { val b = body(src, m, 64); b.skip(4); t.language = b.utf8(b.remaining).cleanLanguage() ?: t.language }
                    "hdlr" -> { val b = body(src, m, 256); b.skip(8); t.handler = b.ascii(4) }
                    "minf" -> for (mi in boxes(src, m.body, m.end)) if (mi.type == "stbl") parseStbl(src, mi, t)
                }
                "udta" -> for (u in boxes(src, box.body, box.end)) if (u.type == "name") t.name = body(src, u, 512).let { it.utf8(it.remaining) }.cleanTag()
            }
        }
        return t
    }

    private fun parseStbl(src: ByteSource, stbl: Box, t: Trak) {
        for (box in boxes(src, stbl.body, stbl.end)) when (box.type) {
            "stsd" -> {
                val b = body(src, box, 1 shl 20)
                val stsdVersion = b.u8(); b.skip(3)
                val count = b.u32()
                if (count > 0 && b.remaining >= 8) {
                    val size = b.u32().toInt(); val fourcc = b.ascii(4)
                    val entry = b.sub((size - 8).coerceIn(0, b.remaining))
                    parseSampleEntry(fourcc, entry, t, stsdVersion)
                }
            }
            "stts" -> {
                val head = body(src, box, 8)
                head.skip(4)
                val n = head.u32()
                var pos = box.body + 8
                var left = minOf(n, (box.end - pos) / 8)
                while (left > 0) {
                    val take = minOf(left, 32_768).toInt()
                    val b = Buf(src.readAt(pos, take * 8))
                    if (b.remaining < 8) break
                    while (b.remaining >= 8) { val c = b.u32(); val d = b.u32(); t.samples += c; t.totalDelta += c * d }
                    pos += take * 8L; left -= take
                }
            }
            "stsz" -> {
                val head = body(src, box, 12)
                head.skip(4)
                val fixed = head.u32(); val n = head.u32()
                if (fixed != 0L) t.totalBytes = fixed * n else {
                    var pos = box.body + 12
                    var left = minOf(n, (box.end - pos) / 4)
                    var sum = 0L
                    while (left > 0) {
                        val take = minOf(left, 65_536).toInt()
                        val b = Buf(src.readAt(pos, take * 4))
                        if (b.remaining < 4) break
                        while (b.remaining >= 4) sum += b.u32()
                        pos += take * 4L; left -= take
                    }
                    if (n > 0) t.totalBytes = sum
                }
            }
        }
    }

    private val VIDEO_FOURCC = mapOf(
        "avc1" to Codecs.H264, "avc3" to Codecs.H264, "hvc1" to Codecs.HEVC, "hev1" to Codecs.HEVC, "dvh1" to Codecs.HEVC, "dvhe" to Codecs.HEVC,
        "vvc1" to Codecs.VVC, "vvi1" to Codecs.VVC, "av01" to Codecs.AV1, "dav1" to Codecs.AV1, "vp09" to Codecs.VP9, "vp08" to Codecs.VP8,
        "mp4v" to Codecs.MPEG4, "s263" to Codecs.H263, "h263" to Codecs.H263, "jpeg" to Codecs.MJPEG, "mjpa" to Codecs.MJPEG, "mjpb" to Codecs.MJPEG,
        "apch" to Codecs.PRORES, "apcn" to Codecs.PRORES, "apcs" to Codecs.PRORES, "apco" to Codecs.PRORES, "ap4h" to Codecs.PRORES, "ap4x" to Codecs.PRORES,
        "vc-1" to Codecs.VC1, "dvc " to Codecs.DV, "dvcp" to Codecs.DV,
    )
    private val AUDIO_FOURCC = mapOf(
        "mp4a" to Codecs.AAC, "ac-3" to Codecs.AC3, "ec-3" to Codecs.EAC3, "ac-4" to Codecs.AC4, "Opus" to Codecs.OPUS, "fLaC" to Codecs.FLAC,
        "alac" to Codecs.ALAC, ".mp3" to Codecs.MP3, "samr" to Codecs.AMR_NB, "sawb" to Codecs.AMR_WB, "sowt" to Codecs.PCM, "twos" to Codecs.PCM,
        "lpcm" to Codecs.PCM, "ipcm" to Codecs.PCM, "in24" to Codecs.PCM, "in32" to Codecs.PCM, "raw " to Codecs.PCM, "fl32" to Codecs.PCM_FLOAT,
        "fl64" to Codecs.PCM_FLOAT, "fpcm" to Codecs.PCM_FLOAT, "ulaw" to Codecs.PCM_MULAW, "alaw" to Codecs.PCM_ALAW, "dtsc" to Codecs.DTS,
        "dtsh" to Codecs.DTS, "dtsl" to Codecs.DTS, "dtse" to Codecs.DTS, "dtsx" to Codecs.DTS, "mlpa" to Codecs.TRUEHD,
    )
    private val TEXT_FOURCC = mapOf(
        "tx3g" to Codecs.SUB_TX3G, "text" to Codecs.SUB_TX3G, "wvtt" to Codecs.SUB_WEBVTT, "stpp" to Codecs.SUB_TTML, "c608" to Codecs.SUB_CEA608,
    )

    private fun parseSampleEntry(fourccIn: String, e: Buf, t: Trak, stsdVersion: Int) {
        t.fourcc = fourccIn
        val kind = when {
            fourccIn == "encv" || fourccIn in VIDEO_FOURCC -> 'v'
            fourccIn == "enca" || fourccIn in AUDIO_FOURCC -> 'a'
            fourccIn in TEXT_FOURCC || fourccIn == "enct" -> 't'
            t.handler == "vide" -> 'v'
            t.handler == "soun" -> 'a'
            else -> '?'
        }
        var kids: List<Pair<String, Buf>> = emptyList()
        when (kind) {
            'v' -> if (e.remaining >= 78) {
                e.skip(8 + 16)
                t.width = e.u16(); t.height = e.u16()
                e.skip(4 + 4 + 4 + 2 + 32)
                t.bitDepth = null
                e.skip(2 + 2)
                kids = children(e)
            }
            'a' -> if (e.remaining >= 28) {
                e.skip(8)
                val version = e.u16(); e.skip(6)
                t.channels = e.u16(); t.bitDepth = e.u16().takeIf { it > 0 }
                e.skip(4)
                t.sampleRate = (e.u32() ushr 16).toInt().takeIf { it > 0 }
                if (version == 1 && stsdVersion == 0 && e.remaining >= 16) e.skip(16)
                if (version == 2 && e.remaining >= 36) {
                    e.skip(4)
                    t.sampleRate = java.lang.Double.longBitsToDouble(e.u64()).toInt().takeIf { it > 0 } ?: t.sampleRate
                    t.channels = e.u32().toInt()
                    e.skip(4)
                    t.bitDepth = e.u32().toInt().takeIf { it > 0 }
                    e.skip(12)
                }
                kids = children(e)
            }
            't' -> { if (e.remaining >= 8) e.skip(8); kids = if (fourccIn == "enct") children(e) else emptyList() }
            else -> {}
        }

        var fourcc = fourccIn
        kids.firstOrNull { it.first == "sinf" }?.let { (_, sinf) ->
            var scheme: String? = null
            var original: String? = null
            var kid: String? = null
            for ((type, b) in children(sinf)) when (type) {
                "frma" -> original = b.ascii(4)
                "schm" -> { b.skip(4); scheme = b.ascii(4) }
                "schi" -> for ((st, sb) in children(b)) if (st == "tenc" && sb.remaining >= 24) { sb.skip(8); kid = sb.bytes(16).hex() }
            }
            t.protection = TrackProtection(scheme, original, kid)
            original?.let { fourcc = it }
        }
        if (fourccIn.startsWith("enc") && t.protection == null) t.protection = TrackProtection(null, null, null)

        t.codec = VIDEO_FOURCC[fourcc] ?: AUDIO_FOURCC[fourcc] ?: TEXT_FOURCC[fourcc] ?: Codecs.UNKNOWN
        t.codecString = fourcc.takeIf { t.codec != Codecs.UNKNOWN }

        // QuickTime audio keeps esds inside 'wave'
        val all = kids + kids.filter { it.first == "wave" }.flatMap { children(Buf(it.second.a, it.second.p, it.second.end)) }
        for ((type, b) in all) {
            try {
                when (type) {
                    "avcC" -> if (b.remaining >= 4) {
                        b.skip(1)
                        val p = b.u8(); val c = b.u8(); val l = b.u8()
                        t.codecString = "%s.%02x%02x%02x".format(fourcc, p, c, l)
                        t.profile = h264Profile(p, c) + " L" + (l / 10) + (if (l % 10 != 0) "." + l % 10 else "")
                    }
                    "hvcC" -> if (b.remaining >= 13) hevc(fourcc, b, t)
                    "av1C" -> if (b.remaining >= 3) {
                        b.skip(1)
                        val x = b.u8(); val y = b.u8()
                        val profile = x shr 5; val level = x and 31
                        val tier = y shr 7; val high = y shr 6 and 1; val twelve = y shr 5 and 1
                        val depth = if (profile == 2 && high == 1) (if (twelve == 1) 12 else 10) else if (high == 1) 10 else 8
                        t.codecString = "av01.%d.%02d%s.%02d".format(profile, level, if (tier == 1) "H" else "M", depth)
                        t.profile = listOf("Main", "High", "Professional").getOrElse(profile) { "profile $profile" }
                        t.bitDepth = depth
                    }
                    "vpcC" -> if (b.remaining >= 7) {
                        b.skip(4)
                        val p = b.u8(); val l = b.u8(); val d = b.u8() shr 4
                        t.codecString = "%s.%02d.%02d.%02d".format(fourcc, p, l, d)
                        t.profile = "Profile $p"
                        t.bitDepth = d
                    }
                    "esds" -> esds(b, t)
                    "dOps" -> if (b.remaining >= 11) { b.skip(1); t.channels = b.u8(); b.skip(2); b.skip(4); t.sampleRate = 48_000 }
                    "dfLa" -> if (b.remaining >= 4 + 4 + 18) { b.skip(8); flacStreamInfo(b.bytes(18))?.let { (rate, ch, bits, _) -> t.sampleRate = rate; t.channels = ch; t.bitDepth = bits } }
                    "dac3" -> if (b.remaining >= 3) {
                        val bits = Bits(b.bytes(3))
                        bits.skip(2 + 5 + 3)
                        val acmod = bits.int(3); val lfe = bits.int(1); val code = bits.int(5)
                        t.channels = AC3_CHANNELS[acmod] + lfe
                        AC3_BITRATES.getOrNull(code)?.let { t.statedBitrate = it * 1000L }
                    }
                    "dec3" -> if (b.remaining >= 5) {
                        val bits = Bits(b.bytes(5))
                        val rate = bits.int(13); bits.skip(3)
                        bits.skip(2 + 5 + 1 + 1 + 3)
                        val acmod = bits.int(3); val lfe = bits.int(1)
                        t.channels = AC3_CHANNELS[acmod] + lfe
                        if (rate > 0) t.statedBitrate = rate * 1000L
                    }
                    "btrt" -> if (b.remaining >= 12) { b.skip(8); val avg = b.u32(); if (avg > 0 && t.statedBitrate == null) t.statedBitrate = avg }
                }
            } catch (_: MalformedMedia) {
                // a broken configuration record leaves the fields it could not give empty
            }
        }
    }

    private val AC3_CHANNELS = intArrayOf(2, 1, 2, 3, 3, 4, 4, 5)
    private val AC3_BITRATES = listOf(32, 40, 48, 56, 64, 80, 96, 112, 128, 160, 192, 224, 256, 320, 384, 448, 512, 576, 640)

    internal fun h264Profile(profile: Int, constraints: Int): String = when (profile) {
        66 -> if (constraints and 0x40 != 0) "Constrained Baseline" else "Baseline"
        77 -> "Main"
        88 -> "Extended"
        100 -> "High"
        110 -> "High 10"
        122 -> "High 4:2:2"
        244 -> "High 4:4:4 Predictive"
        else -> "profile $profile"
    }

    private fun hevc(fourcc: String, b: Buf, t: Trak) {
        b.skip(1)
        val x = b.u8()
        val space = x shr 6; val tier = x shr 5 and 1; val idc = x and 31
        val compat = b.u32()
        val constraint = b.bytes(6)
        val level = b.u8()
        var reversed = 0L
        for (i in 0 until 32) if (compat shr i and 1L == 1L) reversed = reversed or (1L shl (31 - i))
        val sb = StringBuilder(fourcc).append('.')
        if (space > 0) sb.append(('A' + space - 1))
        sb.append(idc).append('.').append(reversed.toString(16).uppercase()).append('.').append(if (tier == 1) 'H' else 'L').append(level)
        val last = constraint.indexOfLast { it.toInt() != 0 }
        for (i in 0..last) sb.append('.').append("%02X".format(constraint[i].toInt() and 0xFF).trimStart('0').ifEmpty { "0" })
        t.codecString = sb.toString()
        val name = when (idc) { 1 -> "Main"; 2 -> "Main 10"; 3 -> "Main Still Picture"; 4 -> "Range Extensions"; else -> "profile $idc" }
        t.profile = "$name L${level / 30}" + (if (level % 30 != 0) ".${level % 30 / 3}" else "")
        if (idc == 2) t.bitDepth = 10
    }

    private fun descriptorLength(b: Buf): Int {
        var len = 0
        repeat(4) {
            val c = b.u8()
            len = (len shl 7) or (c and 0x7F)
            if (c and 0x80 == 0) return len
        }
        return len
    }

    private val AAC_RATES = intArrayOf(96000, 88200, 64000, 48000, 44100, 32000, 24000, 22050, 16000, 12000, 11025, 8000, 7350)

    private fun esds(b: Buf, t: Trak) {
        b.skip(4)
        if (b.u8() != 0x03) return
        descriptorLength(b)
        b.skip(2)
        val flags = b.u8()
        if (flags and 0x80 != 0) b.skip(2)
        if (flags and 0x40 != 0) b.skip(b.u8())
        if (flags and 0x20 != 0) b.skip(2)
        if (b.u8() != 0x04) return
        descriptorLength(b)
        val oti = b.u8()
        b.skip(1 + 3)
        b.skip(4)
        val avg = b.u32()
        if (avg > 0) t.statedBitrate = avg
        when (oti) {
            0x40, 0x66, 0x67, 0x68 -> t.codec = Codecs.AAC
            0x69, 0x6B -> { t.codec = Codecs.MP3; t.codecString = "mp4a.%02x".format(oti) }
            0xA5 -> t.codec = Codecs.AC3
            0xA6 -> t.codec = Codecs.EAC3
            0xA9, 0xAC -> t.codec = Codecs.DTS
            0xDD -> t.codec = Codecs.VORBIS
            0xAD -> t.codec = Codecs.OPUS
            0x20 -> t.codec = Codecs.MPEG4
            0x60, 0x61, 0x62, 0x63, 0x64, 0x65 -> t.codec = Codecs.MPEG2_VIDEO
            0x6A -> t.codec = Codecs.MPEG1_VIDEO
            0x6C -> t.codec = Codecs.MJPEG
        }
        if (t.codec != Codecs.AAC) { if (t.codecString == "mp4a" || t.codecString == "mp4v") t.codecString = "%s.%02x".format(t.codecString, oti); return }
        t.codecString = "mp4a.%02x".format(oti)
        if (b.remaining < 2 || b.u8() != 0x05) return
        val len = descriptorLength(b)
        val bits = Bits(b.bytes(minOf(len, b.remaining)))
        var aot = bits.int(5)
        if (aot == 31) aot = 32 + bits.int(6)
        val fi = bits.int(4)
        val rate = if (fi == 15) bits.int(24) else AAC_RATES.getOrNull(fi)
        val ch = bits.int(4)
        t.codecString = "mp4a.40.$aot"
        t.profile = when (aot) { 1 -> "AAC Main"; 2 -> "AAC-LC"; 3 -> "AAC SSR"; 4 -> "AAC LTP"; 5 -> "HE-AAC"; 29 -> "HE-AAC v2"; 23 -> "AAC-LD"; 39 -> "AAC-ELD"; 42 -> "xHE-AAC"; else -> "AAC object type $aot" }
        rate?.let { t.sampleRate = it }
        if (ch in 1..7) t.channels = if (ch == 7) 8 else ch
        if (aot == 29) t.channels = 2
        if (aot == 5 || aot == 29) {
            // SBR: the output rate is the extension rate
            val efi = bits.int(4)
            (if (efi == 15) bits.int(24) else AAC_RATES.getOrNull(efi))?.let { t.sampleRate = it }
        }
    }

    /** STREAMINFO bytes 10..17: sample rate (20 bits), channels-1 (3), bits-1 (5), total samples (36). */
    internal fun flacStreamInfo(tail18: ByteArray): FlacInfo? {
        if (tail18.size < 18) return null
        val bits = Bits(tail18, 10 * 8)
        val rate = bits.int(20); val ch = bits.int(3) + 1; val bps = bits.int(5) + 1
        val total = bits.read(36)
        return if (rate > 0) FlacInfo(rate, ch, bps, total) else null
    }

    internal data class FlacInfo(val sampleRate: Int, val channels: Int, val bitsPerSample: Int, val totalSamples: Long)

    private fun sidxDuration(b: Buf): Long {
        val v = b.u8(); b.skip(3)
        b.skip(4)
        val timescale = b.u32()
        if (v == 0) b.skip(8) else b.skip(16)
        b.skip(2)
        val n = b.u16()
        var total = 0L
        repeat(n) { if (b.remaining >= 12) { b.skip(4); total += b.u32(); b.skip(4) } }
        return if (timescale > 0) total * 1000 / timescale else 0
    }

    private val DRM_SYSTEMS = mapOf(
        "edef8ba979d64acea3c827dcd51d21ed" to "Widevine",
        "9a04f07998404286ab92e65be0885f95" to "PlayReady",
        "94ce86fb07ff4f43adb893d2fa968ca2" to "FairPlay",
        "1077efecc0b24d02ace33c1e52e2fb4b" to "W3C Common PSSH (Clear Key)",
        "e2719d58a985b3c9781ab030af78d30e" to "Clear Key (DASH-IF)",
        "5e629af538da4063897797ffbd9902d4" to "Marlin",
        "f239e769efa348509c16a903c6932efb" to "Adobe Primetime",
        "3d5e6d359b9a41e8b843dd3c6e72c42c" to "ChinaDRM",
        "adb41c242dbf4a6d958b4457c0d27b95" to "Nagra",
    )

    /** Only the 16-byte system id is read; the pssh payload (license request data) is not touched. */
    private fun psshSystem(b: Buf): String {
        b.skip(4)
        val id = b.bytes(16).hex()
        return DRM_SYSTEMS[id] ?: "system $id"
    }

    private fun parseLastFragment(src: ByteSource, moof: Box, traks: List<Trak>) {
        for (traf in boxes(src, moof.body, moof.end)) {
            if (traf.type != "traf") continue
            var trak: Trak? = null
            var base = 0L
            var defDuration = 0L
            var total = 0L
            for (box in boxes(src, traf.body, traf.end)) when (box.type) {
                "tfhd" -> {
                    val b = body(src, box, 64)
                    b.skip(1); val flags = b.u24()
                    val id = b.u32()
                    trak = traks.firstOrNull { it.id == id }
                    if (flags and 0x1 != 0) b.skip(8)
                    if (flags and 0x2 != 0) b.skip(4)
                    defDuration = if (flags and 0x8 != 0) b.u32() else trak?.defaultSampleDuration ?: 0
                }
                "tfdt" -> { val b = body(src, box, 16); val v = b.u8(); b.skip(3); base = if (v == 1) b.u64() else b.u32() }
                "trun" -> {
                    val b = body(src, box, 4 shl 20)
                    b.skip(1); val flags = b.u24()
                    val n = b.u32()
                    if (flags and 0x1 != 0) b.skip(4)
                    if (flags and 0x4 != 0) b.skip(4)
                    if (flags and 0x100 == 0) total += n * defDuration else {
                        val per = 4 + (if (flags and 0x200 != 0) 4 else 0) + (if (flags and 0x400 != 0) 4 else 0) + (if (flags and 0x800 != 0) 4 else 0)
                        var i = 0L
                        while (i < n && b.remaining >= per) { total += b.u32(); b.skip(per - 4); i++ }
                    }
                }
            }
            trak?.let { if (base + total > it.fragmentEnd) it.fragmentEnd = base + total }
        }
    }

    private val ILST_KEYS = mapOf(
        "©nam" to "title", "©ART" to "artist", "©alb" to "album", "©day" to "date", "©gen" to "genre", "©too" to "encoder",
        "©cmt" to "comment", "aART" to "album_artist", "desc" to "description", "©wrt" to "composer", "cprt" to "copyright", "©swr" to "encoder",
    )

    private fun parseUdta(src: ByteSource, udta: Box, tags: MutableMap<String, String>, chapters: MutableList<Chapter>) {
        for (box in boxes(src, udta.body, udta.end)) when {
            box.type == "meta" -> parseMeta(src, box, tags)
            box.type == "chpl" -> runCatching {
                val b = body(src, box, 1 shl 20)
                val v = b.u8(); b.skip(3)
                if (v == 1) b.skip(4)
                val n = b.u8()
                repeat(n) {
                    val start = b.u64() / 10_000
                    val title = b.utf8(b.u8()).cleanTag()
                    chapters.lastOrNull()?.let { last -> if (last.endMs == null) chapters[chapters.size - 1] = last.copy(endMs = start) }
                    chapters += Chapter(start, null, title)
                }
            }
            box.type in ILST_KEYS && box.bodySize in 5..4096 -> runCatching {
                // QuickTime user data text: length, language, text
                val b = body(src, box, 4096)
                val len = b.u16(); b.skip(2)
                b.utf8(minOf(len, b.remaining)).cleanTag()?.let { tags.putIfAbsent(ILST_KEYS.getValue(box.type), it) }
            }
        }
    }

    private fun parseMeta(src: ByteSource, meta: Box, tags: MutableMap<String, String>) {
        // ISO: FullBox (4 bytes) then children. QuickTime: children directly.
        val probe = src.readAt(meta.body, 8)
        val from = if (probe.size >= 8 && String(probe, 4, 4, Charsets.ISO_8859_1) == "hdlr") meta.body else meta.body + 4
        for (box in boxes(src, from, meta.end)) {
            if (box.type != "ilst") continue
            for (item in boxes(src, box.body, box.end, 2000)) {
                val key = ILST_KEYS[item.type] ?: continue
                if (item.bodySize > 16 * 1024) continue
                for ((type, b) in children(body(src, item, 16 * 1024))) {
                    if (type != "data" || b.remaining < 8) continue
                    val kind = b.u32(); b.skip(4)
                    if (kind == 1L) b.utf8(b.remaining).cleanTag()?.let { tags.putIfAbsent(key, it) }
                }
            }
        }
    }
}
