package com.powerfast.media.core

import org.junit.jupiter.api.Assertions
import java.io.ByteArrayOutputStream

/** Synthetic media built in code: no third-party or copyrighted bytes are used in these tests. */
class W {
    val out = ByteArrayOutputStream()
    fun u8(v: Int) = apply { out.write(v and 0xFF) }
    fun u16(v: Int) = u8(v shr 8).u8(v)
    fun u24(v: Int) = u8(v shr 16).u16(v)
    fun u32(v: Long) = u16((v shr 16).toInt()).u16(v.toInt())
    fun u64(v: Long) = u32(v ushr 32).u32(v and 0xFFFFFFFFL)
    fun u16le(v: Int) = u8(v).u8(v shr 8)
    fun u32le(v: Long) = u16le(v.toInt()).u16le((v shr 16).toInt())
    fun u64le(v: Long) = u32le(v and 0xFFFFFFFFL).u32le(v ushr 32)
    fun s(text: String) = apply { out.write(text.toByteArray(Charsets.ISO_8859_1)) }
    fun utf8(text: String) = apply { out.write(text.toByteArray(Charsets.UTF_8)) }
    fun raw(b: ByteArray) = apply { out.write(b) }
    fun zero(n: Int) = apply { repeat(n) { out.write(0) } }
    fun bytes(): ByteArray = out.toByteArray()
}

fun w(block: W.() -> Unit): ByteArray = W().apply(block).bytes()
fun cat(vararg parts: ByteArray): ByteArray = w { parts.forEach { raw(it) } }
fun eq(expected: Any?, actual: Any?) = Assertions.assertEquals(expected, actual)
fun hexBytes(hex: String): ByteArray = hex.replace(" ", "").chunked(2).map { it.toInt(16).toByte() }.toByteArray()

// ---------- ISO BMFF ----------
object Mp4 {
    fun box(type: String, vararg content: ByteArray): ByteArray {
        val body = cat(*content)
        return w { u32(8L + body.size); s(type); raw(body) }
    }

    fun ftyp(major: String = "isom", vararg compatible: String = arrayOf("isom", "iso2", "avc1", "mp41")) =
        box("ftyp", w { s(major); u32(512); compatible.forEach { s(it) } })

    fun mvhd(timescale: Long, duration: Long) = box("mvhd", w { u32(0); u32(0); u32(0); u32(timescale); u32(duration); zero(80) })

    fun tkhd(id: Long, width: Int = 0, height: Int = 0, enabled: Boolean = true) = box("tkhd", w {
        u8(0); u24(if (enabled) 3 else 2); u32(0); u32(0); u32(id); u32(0); u32(0); zero(8 + 8 + 36); u32(width.toLong() shl 16); u32(height.toLong() shl 16)
    })

    fun mdhd(timescale: Long, duration: Long, language: String = "und") = box("mdhd", w {
        u32(0); u32(0); u32(0); u32(timescale); u32(duration)
        u16(((language[0].code - 0x60) shl 10) or ((language[1].code - 0x60) shl 5) or (language[2].code - 0x60)); u16(0)
    })

    fun hdlr(type: String) = box("hdlr", w { u32(0); u32(0); s(type); zero(12); s("handler"); u8(0) })
    fun stts(vararg runs: Pair<Long, Long>) = box("stts", w { u32(0); u32(runs.size.toLong()); runs.forEach { u32(it.first); u32(it.second) } })
    fun stsz(count: Long, each: Long) = box("stsz", w { u32(0); u32(each); u32(count) })
    fun stszTable(vararg sizes: Long) = box("stsz", w { u32(0); u32(0); u32(sizes.size.toLong()); sizes.forEach { u32(it) } })

    fun visual(fourcc: String, width: Int, height: Int, vararg children: ByteArray) = box(fourcc, w {
        zero(6); u16(1); zero(16); u16(width); u16(height); u32(0x00480000); u32(0x00480000); u32(0); u16(1); zero(32); u16(24); u16(0xFFFF)
    }, *children)

    fun audio(fourcc: String, channels: Int, sampleRate: Int, vararg children: ByteArray) = box(fourcc, w {
        zero(6); u16(1); u16(0); u16(0); u32(0); u16(channels); u16(16); u16(0); u16(0); u32((sampleRate.toLong() and 0xFFFF) shl 16)
    }, *children)

    fun stsd(vararg entries: ByteArray) = box("stsd", w { u32(0); u32(entries.size.toLong()) }, *entries)

    fun avcC(profile: Int = 100, compat: Int = 0, level: Int = 31) = box("avcC", w { u8(1); u8(profile); u8(compat); u8(level); u8(0xFF); u8(0xE0); u8(0) })

    /** Main profile, compatibility 0x60000000, level 93 (3.1), constraint B0 → "hvc1.1.6.L93.B0". */
    fun hvcC() = box("hvcC", w { u8(1); u8(0x01); u32(0x60000000L); u8(0xB0); zero(5); u8(93); zero(10) })
    fun av1C() = box("av1C", w { u8(0x81); u8((0 shl 5) or 8); u8(0x40); u8(0) })
    fun vpcC() = box("vpcC", w { u32(0x01000000L); u8(0); u8(31); u8(0x80); u8(1); u8(1); u8(1); u16(0) })

    /** AAC-LC AudioSpecificConfig for [freqIndex] and [channels], average bitrate [avg]. */
    fun esds(avg: Long = 128_000, aot: Int = 2, freqIndex: Int = 4, channels: Int = 2): ByteArray {
        // HE-AAC (object type 5) adds the extension sampling frequency index (3 = 48 kHz) and the core object type
        val asc = w { u8((aot shl 3) or (freqIndex shr 1)); u8(((freqIndex and 1) shl 7) or (channels shl 3) or (if (aot == 5) 1 else 0)); if (aot == 5) u8(0x88) }
        val dcd = w { u8(0x40); u8(0x15); u24(0); u32(avg * 2); u32(avg); u8(0x05); u8(asc.size); raw(asc) }
        val es = w { u16(1); u8(0); u8(0x04); u8(dcd.size); raw(dcd); u8(0x06); u8(1); u8(2) }
        return box("esds", w { u32(0); u8(0x03); u8(es.size); raw(es) })
    }

    fun dOps(channels: Int = 2) = box("dOps", w { u8(0); u8(channels); u16(312); u32(48_000); u16(0); u8(0) })
    fun streamInfo(sampleRate: Int, channels: Int, bits: Int, totalSamples: Long): ByteArray = w {
        u16(4096); u16(4096); u24(0); u24(0)
        val v = (sampleRate.toLong() shl 44) or ((channels - 1).toLong() shl 41) or ((bits - 1).toLong() shl 36) or totalSamples
        u64(v); zero(16)
    }
    fun dfLa(sampleRate: Int = 96_000, channels: Int = 2, bits: Int = 24) = box("dfLa", w { u32(0); u8(0x80); u24(34); raw(streamInfo(sampleRate, channels, bits, 0)) })
    /** fscod 0, bsid 8, bsmod 0, acmod 7 (3/2), lfe 1, bit rate code 14 (384 kbit/s). */
    fun dac3() = box("dac3", hexBytes("10 3D C0"))
    /** data_rate 640, one substream, acmod 7, lfe 1. */
    fun dec3() = box("dec3", w { u16((640 shl 3) or 0); u8(0x20); u8(0x0F); u8(0) })
    fun btrt(avg: Long) = box("btrt", w { u32(0); u32(avg * 2); u32(avg) })

    fun sinf(original: String, scheme: String, kid: ByteArray) = box(
        "sinf", box("frma", w { s(original) }), box("schm", w { u32(0); s(scheme); u32(0x10000) }),
        box("schi", box("tenc", w { u32(0); u8(0); u8(0); u8(1); u8(8); raw(kid) })),
    )

    fun pssh(systemId: String) = box("pssh", w { u32(0); raw(hexBytes(systemId)); u32(4); zero(4) })

    fun trak(id: Long, handler: String, timescale: Long, duration: Long, entry: ByteArray, vararg tables: ByteArray, language: String = "und", width: Int = 0, height: Int = 0, enabled: Boolean = true) =
        box("trak", tkhd(id, width, height, enabled), box("mdia", mdhd(timescale, duration, language), hdlr(handler), box("minf", box("stbl", stsd(entry), *tables))))

    fun ilst(vararg items: Pair<String, String>) = box("udta", box("meta", w { u32(0) }, hdlr("mdir"), box("ilst", *items.map { (k, v) ->
        box(k, box("data", w { u32(1); u32(0); utf8(v) }))
    }.toTypedArray())))

    fun mdat(size: Int) = box("mdat", ByteArray(size))

    val h264Entry get() = visual("avc1", 1280, 720, avcC())
    val aacEntry get() = audio("mp4a", 2, 44_100, esds())

    /** 10 s, H.264 High 1280x720 at 25 fps + AAC-LC stereo 44.1 kHz (Arabic), moov first. */
    fun progressive(moovFirst: Boolean = true, movieDuration: Long = 10_000, audioDuration: Long = 441_000): ByteArray {
        val moov = box(
            "moov", mvhd(1000, movieDuration),
            trak(1, "vide", 25_000, 250_000, h264Entry, stts(250L to 1000L), stsz(250, 5000), width = 1280, height = 720),
            trak(2, "soun", 44_100, audioDuration, aacEntry, stts(430L to 1024L), stsz(430, 372), language = "ara"),
            ilst("©nam" to "عنوان تجريبي", "©ART" to "PowerFast"),
        )
        return if (moovFirst) cat(ftyp(), moov, mdat(4096)) else cat(ftyp(), mdat(4096), moov)
    }

    fun trex(id: Long, defaultDuration: Long) = box("trex", w { u32(0); u32(id); u32(1); u32(defaultDuration); u32(0); u32(0) })

    fun moof(trackId: Long, baseTime: Long, samples: Long) = box(
        "moof", box("mfhd", w { u32(0); u32(1) }),
        box("traf", box("tfhd", w { u8(0); u24(0x020000); u32(trackId) }), box("tfdt", w { u8(1); u24(0); u64(baseTime) }), box("trun", w { u8(0); u24(0); u32(samples) })),
    )

    /** fMP4: HEVC 1920x1080, trex default duration 1001 at 30000 → 29.97 fps; two fragments of 60 samples. */
    fun fragmented(withMehd: Boolean = false): ByteArray {
        val mvex = if (withMehd) box("mvex", box("mehd", w { u32(0); u32(4004) }), trex(1, 1001)) else box("mvex", trex(1, 1001))
        val moov = box("moov", mvhd(1000, 0), trak(1, "vide", 30_000, 0, visual("hvc1", 1920, 1080, hvcC()), stts(), stsz(0, 0), width = 1920, height = 1080), mvex)
        return cat(ftyp("iso5", "iso5", "iso6", "mp41"), moov, moof(1, 0, 60), mdat(256), moof(1, 60_060, 60), mdat(256))
    }
}

// ---------- Matroska ----------
object Mkv {
    fun el(id: Long, vararg content: ByteArray): ByteArray {
        val body = cat(*content)
        return w {
            val idBytes = generateSequence(id) { it ushr 8 }.takeWhile { it != 0L }.map { it.toInt() and 0xFF }.toList().reversed()
            idBytes.forEach { u8(it) }
            u8(0x01); u8(0); u24(0); u24(body.size)
            raw(body)
        }
    }

    fun uint(id: Long, v: Long) = el(id, w { u64(v) })
    fun str(id: Long, v: String) = el(id, v.toByteArray(Charsets.UTF_8))
    fun f64(id: Long, v: Double) = el(id, w { u64(java.lang.Double.doubleToLongBits(v)) })
    fun f32(id: Long, v: Float) = el(id, w { u32(java.lang.Float.floatToIntBits(v).toLong() and 0xFFFFFFFFL) })

    fun header(docType: String) = el(0x1A45DFA3, uint(0x4286, 1), str(0x4282, docType), uint(0x4287, 4))
    fun info(durationTicks: Double?, title: String? = null) = el(0x1549A966, *listOfNotNull(
        uint(0x2AD7B1, 1_000_000), durationTicks?.let { f64(0x4489, it) }, title?.let { str(0x7BA9, it) }, str(0x4D80, "pf-test-muxer"),
    ).toTypedArray())

    fun video(number: Long, codec: String, w: Long, h: Long, frameNs: Long, vararg extra: ByteArray) =
        el(0xAE, uint(0xD7, number), uint(0x83, 1), str(0x86, codec), uint(0x23E383, frameNs), el(0xE0, uint(0xB0, w), uint(0xBA, h)), *extra)

    fun audio(number: Long, codec: String, rate: Double, channels: Long, vararg extra: ByteArray) =
        el(0xAE, uint(0xD7, number), uint(0x83, 2), str(0x86, codec), el(0xE1, f64(0xB5, rate), uint(0x9F, channels)), *extra)

    fun subtitle(number: Long, codec: String, vararg extra: ByteArray) = el(0xAE, uint(0xD7, number), uint(0x83, 0x11), str(0x86, codec), *extra)
    fun tracks(vararg entries: ByteArray) = el(0x1654AE6B, *entries)
    fun cluster(size: Int) = el(0x1F43B675, uint(0xE7, 0), ByteArray(size))
    fun chapter(startNs: Long, endNs: Long, title: String) = el(0xB6, uint(0x91, startNs), uint(0x92, endNs), el(0x80, str(0x85, title), str(0x437C, "ara")))
    fun chapters(vararg atoms: ByteArray) = el(0x1043A770, el(0x45B9, *atoms))
    fun tags(vararg kv: Pair<String, String>) = el(0x1254C367, el(0x7373, el(0x63C0), *kv.map { el(0x67C8, str(0x45A3, it.first), str(0x4487, it.second)) }.toTypedArray()))
    fun seek(id: Long, position: Long) = el(0x4DBB, el(0x53AB, w { u32(id) }), uint(0x53AC, position))
    fun segment(vararg children: ByteArray) = el(0x18538067, *children)
}

// ---------- MPEG-TS ----------
object Ts {
    fun packet(pid: Int, payload: ByteArray, start: Boolean = false, pcr: Long? = null, scrambled: Boolean = false, counter: Int = 0): ByteArray = w {
        u8(0x47); u8((if (start) 0x40 else 0) or (pid shr 8)); u8(pid)
        val afc = if (pcr != null || payload.size < 184) 3 else 1
        u8((if (scrambled) 0x80 else 0) or (afc shl 4) or (counter and 15))
        var room = 184
        if (afc == 3) {
            val afLen = 183 - payload.size
            u8(afLen); room -= 1
            if (afLen > 0) {
                u8(if (pcr != null) 0x10 else 0)
                var used = 1
                if (pcr != null) {
                    val base = pcr / 300; val ext = (pcr % 300).toInt()
                    u8((base shr 25).toInt()); u8((base shr 17).toInt()); u8((base shr 9).toInt()); u8((base shr 1).toInt())
                    u8((((base and 1) shl 7).toInt()) or 0x7E or (ext shr 8)); u8(ext)
                    used += 6
                }
                repeat(afLen - used) { u8(0xFF) }
                room -= afLen
            }
        }
        raw(payload.copyOf(minOf(payload.size, room)))
    }

    private fun crc(b: ByteArray): Long {
        var c = 0xFFFFFFFFL
        for (x in b) {
            c = c xor ((x.toLong() and 0xFF) shl 24)
            repeat(8) { c = if (c and 0x80000000L != 0L) ((c shl 1) xor 0x04C11DB7L) and 0xFFFFFFFFL else (c shl 1) and 0xFFFFFFFFL }
        }
        return c
    }

    private fun section(tableId: Int, idExt: Int, body: ByteArray): ByteArray {
        val noCrc = w { u8(tableId); u16(0xB000 or (body.size + 5 + 4)); u16(idExt); u8(0xC1); u8(0); u8(0); raw(body) }
        return w { u8(0); raw(noCrc); u32(crc(noCrc)) }
    }

    fun pat(pmtPid: Int) = packet(0, section(0x00, 1, w { u16(1); u16(0xE000 or pmtPid) }), start = true)

    class Stream(val type: Int, val pid: Int, val descriptors: ByteArray = ByteArray(0))

    fun descriptor(tag: Int, body: ByteArray) = w { u8(tag); u8(body.size); raw(body) }
    fun language(code: String) = descriptor(0x0A, w { s(code); u8(0) })

    fun pmtSection(pcrPid: Int, streams: List<Stream>, programInfo: ByteArray = ByteArray(0)) = section(0x02, 1, w {
        u16(0xE000 or pcrPid); u16(0xF000 or programInfo.size); raw(programInfo)
        streams.forEach { u8(it.type); u16(0xE000 or it.pid); u16(0xF000 or it.descriptors.size); raw(it.descriptors) }
    })

    fun pmt(pmtPid: Int, pcrPid: Int, streams: List<Stream>, programInfo: ByteArray = ByteArray(0)) = packet(pmtPid, pmtSection(pcrPid, streams, programInfo), start = true)

    /** [seconds] of stream: PAT, PMT, then one PCR packet per 100 ms on the video PID and filler payload. */
    fun stream(seconds: Double, streams: List<Stream>, programInfo: ByteArray = ByteArray(0), scrambledPid: Int? = null, prefix: Int = 0): ByteArray = w {
        fun put(p: ByteArray) { zero(prefix); raw(p) }
        put(pat(0x1000)); put(pmt(0x1000, streams[0].pid, streams, programInfo))
        val steps = (seconds * 10).toInt()
        for (i in 0..steps) {
            put(packet(streams[0].pid, ByteArray(100), pcr = 27_000_000L * 10 + i * 2_700_000L, counter = i))
            for (s in streams) put(packet(s.pid, ByteArray(184), scrambled = s.pid == scrambledPid, counter = i))
        }
    }
}

// ---------- Ogg ----------
object OggF {
    fun page(serial: Long, sequence: Long, granule: Long, flags: Int, vararg packets: ByteArray): ByteArray = w {
        s("OggS"); u8(0); u8(flags); u64le(granule); u32le(serial); u32le(sequence); u32le(0)
        val lacing = ArrayList<Int>()
        for (p in packets) { var n = p.size; while (n >= 255) { lacing += 255; n -= 255 }; lacing += n }
        u8(lacing.size); lacing.forEach { u8(it) }
        packets.forEach { raw(it) }
    }

    fun comments(prefix: ByteArray, vararg kv: String) = w { raw(prefix); u32le(7); s("pf-test"); u32le(kv.size.toLong()); kv.forEach { val b = it.toByteArray(Charsets.UTF_8); u32le(b.size.toLong()); raw(b) } }
    fun opusHead(channels: Int = 2, preSkip: Int = 312) = w { s("OpusHead"); u8(1); u8(channels); u16le(preSkip); u32le(48_000); u16le(0); u8(0) }
    fun vorbisIdent(channels: Int = 2, rate: Long = 44_100, nominal: Long = 128_000) = w { u8(1); s("vorbis"); u32le(0); u8(channels); u32le(rate); u32le(0); u32le(nominal); u32le(0); u8(0xB8); u8(1) }
    fun theoraIdent(w: Int = 640, h: Int = 360, fpsNum: Long = 30, fpsDen: Long = 1, kfShift: Int = 6) = w {
        u8(0x80); s("theora"); u8(3); u8(2); u8(1); u16(w / 16); u16((h + 15) / 16); u24(w); u24(h); u8(0); u8(0); u32(fpsNum); u32(fpsDen); u24(1); u24(1); u8(0); u24(500_000)
        u16((32 shl 10) or (kfShift shl 5))
    }
}
