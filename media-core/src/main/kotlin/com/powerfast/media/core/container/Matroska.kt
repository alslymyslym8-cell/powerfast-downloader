package com.powerfast.media.core.container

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
import com.powerfast.media.core.readAt
import kotlin.math.roundToLong

/**
 * Matroska / WebM: reads the EBML header, Segment Info, Tracks, Chapters and Tags. Clusters (the
 * media data) are skipped by their size; SeekHead is used to find elements stored after them.
 */
internal object MatroskaInspector {
    private const val EBML = 0x1A45DFA3L
    private const val SEGMENT = 0x18538067L
    private const val SEEK_HEAD = 0x114D9B74L
    private const val INFO = 0x1549A966L
    private const val TRACKS = 0x1654AE6BL
    private const val CHAPTERS = 0x1043A770L
    private const val TAGS = 0x1254C367L
    private const val CLUSTER = 0x1F43B675L
    private const val UNKNOWN_SIZE = -1L

    fun looksLike(head: ByteArray): Boolean = head.size >= 4 && Buf(head).u32() == EBML

    private class El(val id: Long, val body: Long, val size: Long) {
        val end: Long get() = if (size == UNKNOWN_SIZE) Long.MAX_VALUE else body + size
    }

    private fun element(src: ByteSource, pos: Long): El? {
        val h = src.readAt(pos, 12)
        if (h.size < 2) return null
        val first = h[0].toInt() and 0xFF
        val idLen = Integer.numberOfLeadingZeros(first) - 24 + 1
        if (idLen > 4 || h.size < idLen + 1) return null
        var id = 0L
        for (i in 0 until idLen) id = (id shl 8) or (h[i].toLong() and 0xFF)
        val s0 = h[idLen].toInt() and 0xFF
        val sLen = Integer.numberOfLeadingZeros(s0) - 24 + 1
        if (sLen > 8 || h.size < idLen + sLen) return null
        var size = (s0 and (0xFF ushr sLen)).toLong()
        var allOnes = size == (0xFF ushr sLen).toLong()
        for (i in 1 until sLen) {
            val b = h[idLen + i].toLong() and 0xFF
            if (b != 0xFFL) allOnes = false
            size = (size shl 8) or b
        }
        return El(id, pos + idLen + sLen, if (allOnes) UNKNOWN_SIZE else size)
    }

    private fun kids(src: ByteSource, from: Long, to: Long, limit: Int = 100_000): Sequence<El> = sequence {
        var pos = from
        var n = 0
        while (pos < to && n++ < limit) {
            val e = element(src, pos) ?: break
            yield(e)
            if (e.size == UNKNOWN_SIZE) break
            pos = e.end
        }
    }

    private fun bytes(src: ByteSource, e: El, cap: Int = 1 shl 20): ByteArray = if (e.size == UNKNOWN_SIZE) ByteArray(0) else src.readAt(e.body, minOf(e.size, cap.toLong()).toInt(), cap)
    private fun uint(src: ByteSource, e: El): Long { var v = 0L; for (b in bytes(src, e, 8)) v = (v shl 8) or (b.toLong() and 0xFF); return v }
    private fun str(src: ByteSource, e: El): String = String(bytes(src, e, 64 * 1024), Charsets.UTF_8).trimEnd('\u0000')
    private fun float(src: ByteSource, e: El): Double {
        val b = bytes(src, e, 8)
        return when (b.size) {
            4 -> java.lang.Float.intBitsToFloat(Buf(b).u32().toInt()).toDouble()
            8 -> java.lang.Double.longBitsToDouble(Buf(b).u64())
            else -> 0.0
        }
    }

    private val CODECS = mapOf(
        "V_MPEG4/ISO/AVC" to Codecs.H264, "V_MPEGH/ISO/HEVC" to Codecs.HEVC, "V_MPEGI/ISO/VVC" to Codecs.VVC, "V_AV1" to Codecs.AV1, "V_VP9" to Codecs.VP9,
        "V_VP8" to Codecs.VP8, "V_THEORA" to Codecs.THEORA, "V_MPEG2" to Codecs.MPEG2_VIDEO, "V_MPEG1" to Codecs.MPEG1_VIDEO, "V_MPEG4/ISO/ASP" to Codecs.MPEG4,
        "V_MPEG4/ISO/SP" to Codecs.MPEG4, "V_MPEG4/ISO/AP" to Codecs.MPEG4, "V_MPEG4/MS/V3" to Codecs.MSMPEG4, "V_MJPEG" to Codecs.MJPEG, "V_PRORES" to Codecs.PRORES,
        "A_OPUS" to Codecs.OPUS, "A_VORBIS" to Codecs.VORBIS, "A_FLAC" to Codecs.FLAC, "A_AC3" to Codecs.AC3, "A_EAC3" to Codecs.EAC3, "A_DTS" to Codecs.DTS,
        "A_TRUEHD" to Codecs.TRUEHD, "A_MPEG/L3" to Codecs.MP3, "A_MPEG/L2" to Codecs.MP2, "A_PCM/INT/LIT" to Codecs.PCM, "A_PCM/INT/BIG" to Codecs.PCM,
        "A_PCM/FLOAT/IEEE" to Codecs.PCM_FLOAT, "A_ALAC" to Codecs.ALAC,
        "S_TEXT/UTF8" to Codecs.SUB_SRT, "S_TEXT/ASS" to Codecs.SUB_ASS, "S_TEXT/SSA" to Codecs.SUB_SSA, "S_TEXT/WEBVTT" to Codecs.SUB_WEBVTT,
        "S_HDMV/PGS" to Codecs.SUB_PGS, "S_VOBSUB" to Codecs.SUB_VOBSUB, "S_DVBSUB" to Codecs.SUB_DVB, "S_ASS" to Codecs.SUB_ASS, "S_SSA" to Codecs.SUB_SSA,
    )

    private fun codecOf(id: String): String = CODECS[id] ?: when {
        id.startsWith("A_AAC") -> Codecs.AAC
        id.startsWith("A_DTS") -> Codecs.DTS
        id.startsWith("A_AC3") -> Codecs.AC3
        else -> Codecs.UNKNOWN
    }

    fun inspect(src: ByteSource): MediaInfo {
        val warnings = ArrayList<IntegrityWarning>()
        val size = src.size
        if (size < 0) warnings += IntegrityWarning(IntegrityCode.SIZE_UNKNOWN, "source size unknown: truncation not checked")
        val limit = if (size >= 0) size else Long.MAX_VALUE
        var docType = "matroska"
        val header = element(src, 0) ?: return MediaInfo(ContainerFormat.UNKNOWN, warnings = listOf(IntegrityWarning(IntegrityCode.MALFORMED, "EBML header unreadable")))
        for (e in kids(src, header.body, minOf(header.end, limit), 64)) if (e.id == 0x4282L) docType = str(src, e)

        var segment: El? = null
        for (e in kids(src, header.end, limit, 16)) if (e.id == SEGMENT) { segment = e; break }
        val container = if (docType == "webm") ContainerFormat.WEBM else ContainerFormat.MATROSKA
        val seg = segment ?: return MediaInfo(container, "DocType=$docType", sizeBytes = size.takeIf { it >= 0 },
            warnings = warnings + IntegrityWarning(IntegrityCode.TRUNCATED, "no Segment element after the EBML header"))
        if (size >= 0 && seg.size != UNKNOWN_SIZE && seg.end > size) {
            warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "Segment declares ${seg.size} bytes but the file ends ${seg.end - size} bytes early")
        }
        val segEnd = minOf(seg.end, limit)

        val found = HashMap<Long, El>()
        val seek = HashMap<Long, Long>()
        var sawCluster = false
        var walked = 0
        var pos = seg.body
        while (pos < segEnd && walked++ < 50_000) {
            val e = element(src, pos) ?: break
            when (e.id) {
                INFO, TRACKS, CHAPTERS, TAGS -> found.putIfAbsent(e.id, e)
                SEEK_HEAD -> runCatching {
                    for (s in kids(src, e.body, minOf(e.end, segEnd), 256)) {
                        if (s.id != 0x4DBBL) continue
                        var id = 0L
                        var at = -1L
                        for (f in kids(src, s.body, s.end, 8)) { if (f.id == 0x53ABL) id = uint(src, f); if (f.id == 0x53ACL) at = uint(src, f) }
                        if (at >= 0) seek.putIfAbsent(id, seg.body + at)
                    }
                }
                CLUSTER -> sawCluster = true
            }
            if (e.size == UNKNOWN_SIZE) break
            // Once the media data starts, jump with SeekHead instead of walking every cluster.
            if (sawCluster && seek.isNotEmpty()) break
            if (found.size == 4) break
            pos = e.end
        }
        for (id in listOf(INFO, TRACKS, CHAPTERS, TAGS)) {
            if (id in found) continue
            val at = seek[id] ?: continue
            if (at >= segEnd) { warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "SeekHead points past the end of the file (element %X at $at)".format(id)); continue }
            element(src, at)?.takeIf { it.id == id }?.let { found[id] = it }
        }

        var scale = 1_000_000L
        var duration: Double? = null
        val tags = LinkedHashMap<String, String>()
        found[INFO]?.let { info ->
            try {
                for (e in kids(src, info.body, minOf(info.end, segEnd), 256)) when (e.id) {
                    0x2AD7B1L -> scale = uint(src, e).takeIf { it > 0 } ?: scale
                    0x4489L -> duration = float(src, e)
                    0x7BA9L -> str(src, e).cleanTag()?.let { tags["title"] = it }
                    0x4D80L -> str(src, e).cleanTag()?.let { tags["muxer"] = it }
                    0x5741L -> str(src, e).cleanTag()?.let { tags["encoder"] = it }
                }
            } catch (e: MalformedMedia) { warnings += IntegrityWarning(IntegrityCode.MALFORMED, "Segment Info: ${e.message}") }
        }
        val durationMs = duration?.takeIf { it > 0 }?.let { (it * scale / 1_000_000.0).roundToLong() }

        val tracks = ArrayList<TrackInfo>()
        found[TRACKS]?.let { tr ->
            for (e in kids(src, tr.body, minOf(tr.end, segEnd), 512)) {
                if (e.id != 0xAEL) continue
                try { tracks += track(src, e, tracks.size, durationMs) } catch (ex: MalformedMedia) { warnings += IntegrityWarning(IntegrityCode.MALFORMED, "TrackEntry: ${ex.message}") }
            }
        }

        val chapters = ArrayList<Chapter>()
        found[CHAPTERS]?.let { ch ->
            runCatching {
                for (edition in kids(src, ch.body, minOf(ch.end, segEnd), 64)) {
                    if (edition.id != 0x45B9L) continue
                    for (atom in kids(src, edition.body, edition.end, 2000)) {
                        if (atom.id != 0xB6L) continue
                        var start = 0L
                        var end: Long? = null
                        var title: String? = null
                        var lang: String? = null
                        for (f in kids(src, atom.body, atom.end, 64)) when (f.id) {
                            0x91L -> start = uint(src, f) / 1_000_000
                            0x92L -> end = uint(src, f) / 1_000_000
                            0x80L -> for (d in kids(src, f.body, f.end, 16)) { if (d.id == 0x85L && title == null) title = str(src, d).cleanTag(); if (d.id == 0x437CL && lang == null) lang = str(src, d).cleanLanguage() }
                        }
                        chapters += Chapter(start, end, title, lang)
                    }
                    break
                }
            }
        }

        found[TAGS]?.let { tg ->
            runCatching {
                for (tag in kids(src, tg.body, minOf(tg.end, segEnd), 512)) {
                    if (tag.id != 0x7373L) continue
                    var targeted = false
                    val simple = ArrayList<El>()
                    for (f in kids(src, tag.body, tag.end, 512)) {
                        if (f.id == 0x63C0L) for (t in kids(src, f.body, f.end, 16)) if (t.id == 0x63C5L || t.id == 0x63C4L || t.id == 0x63C6L) targeted = true
                        if (f.id == 0x67C8L) simple += f
                    }
                    if (targeted) continue
                    for (s in simple) {
                        var name: String? = null
                        var value: String? = null
                        for (f in kids(src, s.body, s.end, 16)) { if (f.id == 0x45A3L) name = str(src, f); if (f.id == 0x4487L) value = str(src, f) }
                        val n = name?.cleanTag()?.lowercase() ?: continue
                        value?.cleanTag()?.let { tags.putIfAbsent(n, it) }
                    }
                }
            }
        }

        if (found[TRACKS] == null) warnings += IntegrityWarning(IntegrityCode.NO_TRACKS, "no Tracks element found")
        else if (tracks.isEmpty()) warnings += IntegrityWarning(IntegrityCode.NO_TRACKS, "Tracks element has no TrackEntry")
        if (durationMs == null) warnings += IntegrityWarning(IntegrityCode.DURATION_UNKNOWN, "Segment Info has no Duration (live recording or unfinished file)")

        val protectedTracks = tracks.filter { it.encrypted }
        return MediaInfo(
            container = container,
            containerDetail = "DocType=$docType",
            tracks = tracks,
            durationMs = durationMs,
            bitrate = if (size > 0 && durationMs != null && durationMs > 0) size * 8000 / durationMs else null,
            sizeBytes = size.takeIf { it >= 0 },
            tags = tags,
            chapters = chapters,
            protection = if (protectedTracks.isEmpty()) ProtectionInfo() else ProtectionInfo(ProtectionStatus.ENCRYPTED, protectedTracks.mapNotNull { it.protection?.scheme }.toSet()),
            warnings = warnings,
        )
    }

    private fun track(src: ByteSource, entry: El, index: Int, movieMs: Long?): TrackInfo {
        var number: Long? = null
        var type = 0L
        var codecId = ""
        var default = true
        var forced = false
        var name: String? = null
        var lang: String? = "eng"
        var bcp47: String? = null
        var defaultDuration = 0L
        var w: Int? = null
        var h: Int? = null
        var rate = 8000.0
        var outRate: Double? = null
        var channels = 1
        var depth: Int? = null
        var privateData: ByteArray? = null
        var enc: TrackProtection? = null
        for (e in kids(src, entry.body, entry.end, 256)) when (e.id) {
            0xD7L -> number = uint(src, e)
            0x83L -> type = uint(src, e)
            0x86L -> codecId = str(src, e)
            0x88L -> default = uint(src, e) != 0L
            0x55AAL -> forced = uint(src, e) != 0L
            0x536EL -> name = str(src, e).cleanTag()
            0x22B59CL -> lang = str(src, e)
            0x22B59DL -> bcp47 = str(src, e)
            0x23E383L -> defaultDuration = uint(src, e)
            0x63A2L -> privateData = bytes(src, e, 64 * 1024)
            0xE0L -> for (v in kids(src, e.body, e.end, 64)) { if (v.id == 0xB0L) w = uint(src, v).toInt(); if (v.id == 0xBAL) h = uint(src, v).toInt() }
            0xE1L -> for (a in kids(src, e.body, e.end, 64)) when (a.id) {
                0xB5L -> rate = float(src, a)
                0x78B5L -> outRate = float(src, a)
                0x9FL -> channels = uint(src, a).toInt()
                0x6264L -> depth = uint(src, a).toInt()
            }
            0x6D80L -> for (ce in kids(src, e.body, e.end, 16)) for (f in kids(src, ce.body, ce.end, 16)) if (f.id == 0x5035L) {
                var algo = 0L
                for (x in kids(src, f.body, f.end, 16)) if (x.id == 0x47E1L) algo = uint(src, x)
                enc = TrackProtection(if (algo == 5L) "aes" else "matroska-encryption-$algo", null, null)
            }
        }
        val codec = codecOf(codecId)
        val tt = when (type) { 1L -> TrackType.VIDEO; 2L -> TrackType.AUDIO; 0x11L -> TrackType.SUBTITLE; else -> TrackType.OTHER }
        var profile: String? = null
        var codecString: String? = null
        val pd = privateData
        if (codec == Codecs.H264 && pd != null && pd.size >= 4) {
            val p = pd[1].toInt() and 0xFF; val c = pd[2].toInt() and 0xFF; val l = pd[3].toInt() and 0xFF
            codecString = "avc1.%02x%02x%02x".format(p, c, l)
            profile = BmffInspector.h264Profile(p, c) + " L" + (l / 10) + (if (l % 10 != 0) "." + l % 10 else "")
        }
        val audio = tt == TrackType.AUDIO
        val video = tt == TrackType.VIDEO
        return TrackInfo(
            index = index, id = number, type = tt, codec = codec, codecTag = codecId, codecString = codecString, profile = profile,
            width = w.takeIf { video }, height = h.takeIf { video },
            frameRate = if (video && defaultDuration > 0) ((1e9 / defaultDuration) * 1000).roundToLong() / 1000.0 else null,
            channels = channels.takeIf { audio }, sampleRate = (outRate ?: rate).toInt().takeIf { audio }, bitDepth = depth.takeIf { audio },
            language = (bcp47 ?: lang)?.cleanLanguage(), isDefault = default, isForced = forced, durationMs = movieMs, title = name, protection = enc,
        )
    }
}
