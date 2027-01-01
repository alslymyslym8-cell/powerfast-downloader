package com.powerfast.media.core.container

import com.powerfast.media.core.ByteSource
import com.powerfast.media.core.Codecs
import com.powerfast.media.core.ContainerFormat
import com.powerfast.media.core.IntegrityCode
import com.powerfast.media.core.IntegrityWarning
import com.powerfast.media.core.MediaInfo
import com.powerfast.media.core.ProtectionInfo
import com.powerfast.media.core.ProtectionStatus
import com.powerfast.media.core.TrackInfo
import com.powerfast.media.core.TrackProtection
import com.powerfast.media.core.TrackType
import com.powerfast.media.core.cleanLanguage
import com.powerfast.media.core.readAt

/**
 * MPEG transport stream (188-byte packets, 192-byte M2TS, 204-byte with FEC): PAT, PMT, stream
 * types and descriptors, and a duration estimate from the first and last PCR. Elementary streams
 * are not parsed, so resolution and sample rate are not reported for TS.
 */
internal object MpegTsInspector {
    private const val SCAN = 2 shl 20
    private const val PCR_MAX = (1L shl 33) * 300

    /** Returns (offset of first sync byte, packet size) or null. */
    fun detect(head: ByteArray): Pair<Int, Int>? {
        for (size in intArrayOf(188, 192, 204)) {
            for (o in 0 until minOf(size, head.size)) {
                if (head[o] != 0x47.toByte()) continue
                var k = 1
                while (k < 6 && o + k * size < head.size && head[o + k * size] == 0x47.toByte()) k++
                val possible = (head.size - o + size - 1) / size
                if (k >= minOf(6, possible) && k >= 2) return o to size
            }
        }
        return null
    }

    private class Es(val pid: Int, val streamType: Int) {
        var language: String? = null
        var registration: String? = null
        var descriptorCodec: String? = null
        var subtitleKind: String? = null
        var ca = false
        var scrambled = false
    }

    private fun u(b: ByteArray, i: Int) = b[i].toInt() and 0xFF

    fun inspect(src: ByteSource, head: ByteArray): MediaInfo {
        val (offset, ps) = detect(head) ?: return MediaInfo(ContainerFormat.UNKNOWN)
        val warnings = ArrayList<IntegrityWarning>()
        val size = src.size
        val data = if (head.size >= SCAN || (size >= 0 && head.size.toLong() >= size)) head else src.readAt(0, SCAN)

        val pmtPids = LinkedHashSet<Int>()
        val pmtBuffers = HashMap<Int, java.io.ByteArrayOutputStream>()
        val pmtDone = HashSet<Int>()
        val streams = LinkedHashMap<Int, Es>()
        val pcrPids = HashSet<Int>()
        val caSystems = LinkedHashSet<String>()
        var firstPcr = -1L
        var firstPcrPid = -1
        var sawPat = false

        var p = offset
        while (p + ps <= data.size) {
            if (u(data, p) != 0x47) { p += ps; continue }
            val pusi = u(data, p + 1) and 0x40 != 0
            val pid = ((u(data, p + 1) and 0x1F) shl 8) or u(data, p + 2)
            val tsc = u(data, p + 3) shr 6
            val afc = u(data, p + 3) shr 4 and 3
            var pay = p + 4
            val end = p + 188
            if (afc and 2 != 0) {
                val afLen = u(data, p + 4)
                if (afLen >= 7 && u(data, p + 5) and 0x10 != 0) {
                    val pcr = pcrAt(data, p + 6)
                    if (firstPcr < 0 && (pcrPids.isEmpty() || pid in pcrPids)) { firstPcr = pcr; firstPcrPid = pid }
                }
                pay += 1 + afLen
            }
            if (tsc != 0) streams[pid]?.scrambled = true
            if (afc and 1 != 0 && pay < end) {
                if (pid == 0 && pusi) {
                    val s = pay + 1 + u(data, pay)
                    if (s + 8 <= end && u(data, s) == 0x00) {
                        sawPat = true
                        val len = ((u(data, s + 1) and 0x0F) shl 8) or u(data, s + 2)
                        var i = s + 8
                        val stop = minOf(s + 3 + len - 4, end)
                        while (i + 4 <= stop) {
                            val program = (u(data, i) shl 8) or u(data, i + 1)
                            val pmt = ((u(data, i + 2) and 0x1F) shl 8) or u(data, i + 3)
                            if (program != 0) pmtPids += pmt
                            i += 4
                        }
                    }
                } else if (pid in pmtPids && pid !in pmtDone) {
                    var from = pay
                    if (pusi) { from = pay + 1 + u(data, pay); pmtBuffers[pid] = java.io.ByteArrayOutputStream() }
                    val buf = pmtBuffers[pid]
                    if (buf != null && from < end) {
                        buf.write(data, from, end - from)
                        val sec = buf.toByteArray()
                        if (sec.size >= 3) {
                            val len = ((u(sec, 1) and 0x0F) shl 8) or u(sec, 2)
                            if (sec.size >= 3 + len) {
                                if (u(sec, 0) == 0x02) parsePmt(sec, 3 + len, streams, pcrPids, caSystems)
                                pmtDone += pid
                            }
                        }
                    }
                }
            }
            p += ps
        }
        if (firstPcrPid >= 0 && pcrPids.isNotEmpty() && firstPcrPid !in pcrPids) firstPcr = -1
        if (firstPcr < 0) {
            // the first PCR may have come before the PMT named the PCR PID: second pass
            p = offset
            while (p + ps <= data.size && firstPcr < 0) {
                val pid = ((u(data, p + 1) and 0x1F) shl 8) or u(data, p + 2)
                if (u(data, p) == 0x47 && u(data, p + 3) and 0x20 != 0 && u(data, p + 4) >= 7 && u(data, p + 5) and 0x10 != 0 && (pcrPids.isEmpty() || pid in pcrPids)) {
                    firstPcr = pcrAt(data, p + 6); firstPcrPid = pid
                }
                p += ps
            }
        }

        var durationMs: Long? = null
        if (firstPcr >= 0 && size > 0) {
            val packets = (size - offset) / ps
            val tailPackets = minOf(packets, (SCAN / ps).toLong())
            val tailStart = offset + (packets - tailPackets) * ps
            val tail = if (tailStart == 0L + offset && data.size.toLong() >= size) data.copyOfRange(offset, data.size) else src.readAt(tailStart, (tailPackets * ps).toInt(), SCAN + ps)
            var last = -1L
            var q = 0
            while (q + ps <= tail.size) {
                val pid = ((u(tail, q + 1) and 0x1F) shl 8) or u(tail, q + 2)
                if (u(tail, q) == 0x47 && pid == firstPcrPid && u(tail, q + 3) and 0x20 != 0 && u(tail, q + 4) >= 7 && u(tail, q + 5) and 0x10 != 0) last = pcrAt(tail, q + 6)
                q += ps
            }
            if (last >= 0) {
                var span = last - firstPcr
                if (span < 0) span += PCR_MAX
                if (span > 0) durationMs = span / 27_000
            }
        }

        if (size >= 0 && (size - offset) % ps != 0L) {
            warnings += IntegrityWarning(IntegrityCode.TRUNCATED, "the last packet is incomplete (${(size - offset) % ps} of $ps bytes)")
        }
        if (size < 0) warnings += IntegrityWarning(IntegrityCode.SIZE_UNKNOWN, "source size unknown: duration and truncation not checked")
        if (!sawPat) warnings += IntegrityWarning(IntegrityCode.MALFORMED, "no program association table in the first ${data.size} bytes")
        if (streams.isEmpty()) warnings += IntegrityWarning(IntegrityCode.NO_TRACKS, "no program map table with elementary streams was found")
        if (durationMs == null) warnings += IntegrityWarning(IntegrityCode.DURATION_UNKNOWN, "fewer than two PCR values: duration cannot be estimated")

        val tracks = streams.values.mapIndexed { i, es -> toTrack(i, es) }
        val scrambled = tracks.any { it.encrypted }
        val protection = when {
            caSystems.isNotEmpty() -> ProtectionInfo(ProtectionStatus.DRM_SIGNALLED, setOfNotNull("ts-scrambling".takeIf { scrambled }), caSystems.toList())
            scrambled -> ProtectionInfo(ProtectionStatus.ENCRYPTED, setOf("ts-scrambling"))
            else -> ProtectionInfo()
        }
        return MediaInfo(
            container = ContainerFormat.MPEG_TS,
            containerDetail = "packet=$ps programs=${pmtPids.size}",
            tracks = tracks,
            durationMs = durationMs,
            durationEstimated = durationMs != null,
            bitrate = if (size > 0 && durationMs != null && durationMs > 0) size * 8000 / durationMs else null,
            sizeBytes = size.takeIf { it >= 0 },
            protection = protection,
            warnings = warnings,
        )
    }

    private fun pcrAt(b: ByteArray, i: Int): Long {
        val base = (u(b, i).toLong() shl 25) or (u(b, i + 1).toLong() shl 17) or (u(b, i + 2).toLong() shl 9) or (u(b, i + 3).toLong() shl 1) or (u(b, i + 4).toLong() shr 7)
        val ext = ((u(b, i + 4) and 1) shl 8) or u(b, i + 5)
        return base * 300 + ext
    }

    private fun parsePmt(sec: ByteArray, total: Int, streams: MutableMap<Int, Es>, pcrPids: MutableSet<Int>, ca: MutableSet<String>) {
        if (total < 16) return
        val stop = total - 4
        pcrPids += ((u(sec, 8) and 0x1F) shl 8) or u(sec, 9)
        val infoLen = ((u(sec, 10) and 0x0F) shl 8) or u(sec, 11)
        descriptors(sec, 12, minOf(12 + infoLen, stop), null, ca)
        var i = 12 + infoLen
        while (i + 5 <= stop) {
            val type = u(sec, i)
            val pid = ((u(sec, i + 1) and 0x1F) shl 8) or u(sec, i + 2)
            val esLen = ((u(sec, i + 3) and 0x0F) shl 8) or u(sec, i + 4)
            val es = streams.getOrPut(pid) { Es(pid, type) }
            descriptors(sec, i + 5, minOf(i + 5 + esLen, stop), es, ca)
            i += 5 + esLen
        }
    }

    private fun descriptors(b: ByteArray, from: Int, to: Int, es: Es?, ca: MutableSet<String>) {
        var i = from
        while (i + 2 <= to) {
            val tag = u(b, i)
            val len = u(b, i + 1)
            val d = i + 2
            if (d + len > to) break
            when (tag) {
                0x09 -> if (len >= 2) { ca += "CA system 0x%04X".format((u(b, d) shl 8) or u(b, d + 1)); es?.ca = true }
                0x05 -> if (len >= 4) es?.registration = String(b, d, 4, Charsets.ISO_8859_1)
                0x0A -> if (len >= 3) es?.language = String(b, d, 3, Charsets.ISO_8859_1).cleanLanguage()
                0x6A -> es?.descriptorCodec = Codecs.AC3
                0x7A -> es?.descriptorCodec = Codecs.EAC3
                0x7B -> es?.descriptorCodec = Codecs.DTS
                0x7C -> es?.descriptorCodec = Codecs.AAC
                0x59 -> { es?.subtitleKind = Codecs.SUB_DVB; if (len >= 3) es?.language = String(b, d, 3, Charsets.ISO_8859_1).cleanLanguage() }
                0x56 -> { es?.subtitleKind = Codecs.SUB_TELETEXT; if (len >= 3) es?.language = String(b, d, 3, Charsets.ISO_8859_1).cleanLanguage() }
            }
            i = d + len
        }
    }

    private fun toTrack(index: Int, es: Es): TrackInfo {
        val reg = es.registration
        val (type, codec) = when (es.streamType) {
            0x01 -> TrackType.VIDEO to Codecs.MPEG1_VIDEO
            0x02 -> TrackType.VIDEO to Codecs.MPEG2_VIDEO
            0x03, 0x04 -> TrackType.AUDIO to Codecs.MP2
            0x0F, 0x11 -> TrackType.AUDIO to Codecs.AAC
            0x10 -> TrackType.VIDEO to Codecs.MPEG4
            0x1B -> TrackType.VIDEO to Codecs.H264
            0x24 -> TrackType.VIDEO to Codecs.HEVC
            0x33 -> TrackType.VIDEO to Codecs.VVC
            0x81 -> TrackType.AUDIO to Codecs.AC3
            0x87 -> TrackType.AUDIO to Codecs.EAC3
            0x82, 0x85, 0x86, 0x8A -> if (reg == "HDMV" || reg == "DTS1" || reg == "DTS2" || reg == "DTS3") TrackType.AUDIO to Codecs.DTS else TrackType.OTHER to Codecs.UNKNOWN
            0x83 -> if (reg == "HDMV") TrackType.AUDIO to Codecs.TRUEHD else TrackType.OTHER to Codecs.UNKNOWN
            0x84 -> if (reg == "HDMV") TrackType.AUDIO to Codecs.EAC3 else TrackType.OTHER to Codecs.UNKNOWN
            0x80 -> if (reg == "HDMV") TrackType.AUDIO to Codecs.PCM else TrackType.OTHER to Codecs.UNKNOWN
            0x90 -> if (reg == "HDMV") TrackType.SUBTITLE to Codecs.SUB_PGS else TrackType.OTHER to Codecs.UNKNOWN
            0xEA -> TrackType.VIDEO to Codecs.VC1
            0x06 -> when {
                es.subtitleKind != null -> TrackType.SUBTITLE to es.subtitleKind!!
                es.descriptorCodec != null -> TrackType.AUDIO to es.descriptorCodec!!
                reg == "AC-3" -> TrackType.AUDIO to Codecs.AC3
                reg == "EAC3" -> TrackType.AUDIO to Codecs.EAC3
                reg == "Opus" -> TrackType.AUDIO to Codecs.OPUS
                reg == "HEVC" -> TrackType.VIDEO to Codecs.HEVC
                reg == "AV01" -> TrackType.VIDEO to Codecs.AV1
                reg != null && reg.startsWith("DTS") -> TrackType.AUDIO to Codecs.DTS
                else -> TrackType.OTHER to Codecs.UNKNOWN
            }
            else -> TrackType.OTHER to Codecs.UNKNOWN
        }
        return TrackInfo(
            index = index, id = es.pid.toLong(), type = type, codec = codec,
            codecTag = "stream_type 0x%02X".format(es.streamType) + (reg?.let { " ($it)" } ?: ""),
            language = es.language,
            protection = if (es.scrambled || es.ca) TrackProtection("ts-scrambling", null, null) else null,
        )
    }
}
