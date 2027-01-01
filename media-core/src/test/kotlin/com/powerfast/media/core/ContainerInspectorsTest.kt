package com.powerfast.media.core

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Random

class ContainerInspectorsTest {
    // ---------- Matroska / WebM ----------
    private fun webm(): ByteArray = cat(
        Mkv.header("webm"),
        Mkv.segment(
            Mkv.info(12_345.0, "اختبار"),
            Mkv.tracks(
                Mkv.video(1, "V_VP9", 1920, 1080, 16_666_667),
                Mkv.audio(2, "A_OPUS", 48_000.0, 2, Mkv.str(0x22B59C, "ara"), Mkv.uint(0x55AA, 1), Mkv.str(0x536E, "العربية")),
                Mkv.subtitle(3, "S_TEXT/WEBVTT", Mkv.str(0x22B59C, "eng"), Mkv.str(0x22B59D, "en-GB"), Mkv.uint(0x88, 0)),
            ),
            Mkv.cluster(128),
        ),
    )

    @Test
    fun webmTracksCodecsLanguagesAndFlags() {
        val info = MediaInspector.inspect(webm())
        eq(ContainerFormat.WEBM, info.container); eq("DocType=webm", info.containerDetail)
        eq(12_345L, info.durationMs); eq("اختبار", info.tags["title"])
        val v = info.video.single()
        eq(Codecs.VP9, v.codec); eq("V_VP9", v.codecTag); eq(1920, v.width); eq(1080, v.height); eq(60.0, v.frameRate); eq(true, v.isDefault); eq(false, v.isForced)
        eq("eng", v.language)
        val a = info.audio.single()
        eq(Codecs.OPUS, a.codec); eq(2, a.channels); eq(48_000, a.sampleRate); eq("ara", a.language); eq(true, a.isForced); eq("العربية", a.title)
        val s = info.subtitles.single()
        eq(Codecs.SUB_WEBVTT, s.codec); eq("en-gb", s.language); eq(false, s.isDefault)
        assertTrue(info.warnings.isEmpty(), info.warnings.toString())
    }

    @Test
    fun matroskaChaptersAndTagsAfterTheClustersAreFoundThroughSeekHead() {
        val info = Mkv.info(60_000.0)
        val avcPrivate = hexBytes("01 4D 40 28 FF E1 00 00")
        val tracks = Mkv.tracks(
            Mkv.video(1, "V_MPEG4/ISO/AVC", 1280, 720, 40_000_000, Mkv.el(0x63A2, avcPrivate)),
            Mkv.audio(2, "A_AAC", 44_100.0, 2), Mkv.audio(3, "A_AC3", 48_000.0, 6), Mkv.audio(4, "A_FLAC", 96_000.0, 2, Mkv.el(0xE1)),
            Mkv.subtitle(5, "S_TEXT/UTF8"), Mkv.subtitle(6, "S_TEXT/ASS"), Mkv.subtitle(7, "S_HDMV/PGS"), Mkv.video(8, "V_MPEGH/ISO/HEVC", 3840, 2160, 0), Mkv.video(9, "V_AV1", 1, 1, 0),
        )
        val clusters = cat(Mkv.cluster(500), Mkv.cluster(500))
        val chapters = Mkv.chapters(Mkv.chapter(0, 30_000_000_000, "المقدمة"), Mkv.chapter(30_000_000_000, 60_000_000_000, "Part 2"))
        val tags = Mkv.tags("TITLE" to "Film", "DATE_RELEASED" to "2026")
        // SeekHead has a fixed size, so the positions can be computed before it is written.
        val seekSize = Mkv.el(0x114D9B74, Mkv.seek(0x1043A770, 0), Mkv.seek(0x1254C367, 0)).size
        val chaptersAt = (seekSize + info.size + tracks.size + clusters.size).toLong()
        val seekHead = Mkv.el(0x114D9B74, Mkv.seek(0x1043A770, chaptersAt), Mkv.seek(0x1254C367, chaptersAt + chapters.size))
        val file = cat(Mkv.header("matroska"), Mkv.segment(seekHead, info, tracks, clusters, chapters, tags))
        val r = MediaInspector.inspect(file)
        eq(ContainerFormat.MATROSKA, r.container)
        eq(listOf(Codecs.H264, Codecs.AAC, Codecs.AC3, Codecs.FLAC, Codecs.SUB_SRT, Codecs.SUB_ASS, Codecs.SUB_PGS, Codecs.HEVC, Codecs.AV1), r.tracks.map { it.codec })
        eq("avc1.4d4028", r.tracks[0].codecString); eq("Main L4", r.tracks[0].profile); eq(25.0, r.tracks[0].frameRate)
        eq(6, r.tracks[2].channels)
        assertNull(r.tracks[7].frameRate)
        eq(2, r.chapters.size); eq("المقدمة", r.chapters[0].title); eq(30_000L, r.chapters[1].startMs); eq(60_000L, r.chapters[1].endMs); eq("ara", r.chapters[0].language)
        eq("Film", r.tags["title"]); eq("2026", r.tags["date_released"])
        assertTrue(r.warnings.isEmpty(), r.warnings.toString())

        // The same file cut inside the clusters: SeekHead points past the end.
        val cut = MediaInspector.inspect(file.copyOf(file.size - chapters.size - tags.size - 300))
        assertTrue(cut.has(IntegrityCode.TRUNCATED)); eq(9, cut.tracks.size); assertTrue(cut.chapters.isEmpty())
    }

    @Test
    fun matroskaWithoutDurationOrTracksAndEncryptedTrack() {
        val live = MediaInspector.inspect(cat(Mkv.header("matroska"), Mkv.segment(Mkv.info(null), Mkv.cluster(10))))
        assertTrue(live.has(IntegrityCode.DURATION_UNKNOWN)); assertTrue(live.has(IntegrityCode.NO_TRACKS)); assertNull(live.durationMs)

        val enc = Mkv.el(0x6D80, Mkv.el(0x6240, Mkv.el(0x5035, Mkv.uint(0x47E1, 5))))
        val e = MediaInspector.inspect(cat(Mkv.header("webm"), Mkv.segment(Mkv.info(1000.0), Mkv.tracks(Mkv.video(1, "V_VP8", 320, 240, 0, enc)))))
        eq(ProtectionStatus.ENCRYPTED, e.protection.status); assertTrue(e.video.single().encrypted); eq(Codecs.VP8, e.video.single().codec)

        val headerOnly = MediaInspector.inspect(Mkv.header("matroska"))
        eq(ContainerFormat.MATROSKA, headerOnly.container); assertTrue(headerOnly.has(IntegrityCode.TRUNCATED))
    }

    // ---------- MPEG-TS ----------
    private val tsStreams = listOf(
        Ts.Stream(0x1B, 0x100), Ts.Stream(0x0F, 0x101, Ts.language("ara")), Ts.Stream(0x06, 0x102, cat(Ts.descriptor(0x6A, ByteArray(1)), Ts.language("eng"))),
        Ts.Stream(0x06, 0x103, Ts.descriptor(0x59, w { s("fra"); u8(0x10); u16(1); u16(1) })), Ts.Stream(0x24, 0x104), Ts.Stream(0x06, 0x105, Ts.descriptor(0x05, w { s("Opus") })),
        Ts.Stream(0x87, 0x106), Ts.Stream(0x02, 0x107), Ts.Stream(0x15, 0x108),
    )

    @Test
    fun transportStreamProgramTablesStreamTypesAndPcrDuration() {
        val bytes = Ts.stream(12.5, tsStreams)
        val info = MediaInspector.inspect(bytes)
        eq(ContainerFormat.MPEG_TS, info.container); eq("packet=188 programs=1", info.containerDetail)
        eq(listOf(Codecs.H264, Codecs.AAC, Codecs.AC3, Codecs.SUB_DVB, Codecs.HEVC, Codecs.OPUS, Codecs.EAC3, Codecs.MPEG2_VIDEO, Codecs.UNKNOWN), info.tracks.map { it.codec })
        eq(listOf(TrackType.VIDEO, TrackType.AUDIO, TrackType.AUDIO, TrackType.SUBTITLE, TrackType.VIDEO, TrackType.AUDIO, TrackType.AUDIO, TrackType.VIDEO, TrackType.OTHER), info.tracks.map { it.type })
        eq(0x100L, info.tracks[0].id); eq("ara", info.tracks[1].language); eq("eng", info.tracks[2].language); eq("fra", info.tracks[3].language)
        eq(12_500L, info.durationMs); assertTrue(info.durationEstimated)
        eq(bytes.size * 8000L / 12_500, info.bitrate)
        eq(ProtectionStatus.NONE_DETECTED, info.protection.status)
        assertTrue(info.warnings.isEmpty(), info.warnings.toString())
        // resolution is not claimed: the elementary stream is not parsed
        assertNull(info.tracks[0].width)
    }

    @Test
    fun transportStreamLongerThanTheScanWindowUsesTheTail() {
        // ~5.6 MiB: head and tail windows do not overlap
        val bytes = Ts.stream(1500.0, listOf(Ts.Stream(0x1B, 0x100)))
        assertTrue(bytes.size > 5 * 1024 * 1024)
        eq(1_500_000L, MediaInspector.inspect(bytes).durationMs)
    }

    @Test
    fun transportStreamTruncationScramblingConditionalAccessAndM2ts() {
        val plain = Ts.stream(2.0, tsStreams.take(2))
        val cut = MediaInspector.inspect(plain.copyOf(plain.size - 50))
        assertTrue(cut.has(IntegrityCode.TRUNCATED)); eq(2, cut.tracks.size)

        val scrambled = MediaInspector.inspect(Ts.stream(2.0, tsStreams.take(2), scrambledPid = 0x101))
        eq(ProtectionStatus.ENCRYPTED, scrambled.protection.status); assertFalse(scrambled.tracks[0].encrypted); assertTrue(scrambled.tracks[1].encrypted)

        val ca = MediaInspector.inspect(Ts.stream(2.0, tsStreams.take(2), programInfo = Ts.descriptor(0x09, w { u16(0x0B00); u16(0xE050) })))
        eq(ProtectionStatus.DRM_SIGNALLED, ca.protection.status); eq(listOf("CA system 0x0B00"), ca.protection.drmSystems)

        val m2ts = MediaInspector.inspect(Ts.stream(3.0, tsStreams.take(2), prefix = 4))
        eq("packet=192 programs=1", m2ts.containerDetail); eq(3000L, m2ts.durationMs); eq(2, m2ts.tracks.size)

        val noTables = MediaInspector.inspect(w { repeat(20) { raw(Ts.packet(0x100, ByteArray(184))) } })
        eq(ContainerFormat.MPEG_TS, noTables.container); assertTrue(noTables.has(IntegrityCode.NO_TRACKS)); assertTrue(noTables.has(IntegrityCode.DURATION_UNKNOWN))
    }

    @Test
    fun programMapSpanningTwoPacketsIsReassembled() {
        val many = (0 until 25).map { Ts.Stream(0x0F, 0x200 + it, Ts.language("ara")) }
        val section = Ts.pmtSection(0x200, many)
        assertTrue(section.size > 184 && section.size <= 184 + 183)
        val bytes = cat(Ts.pat(0x1000), Ts.packet(0x1000, section.copyOf(184), start = true), Ts.packet(0x1000, section.copyOfRange(184, section.size), counter = 1),
            Ts.packet(0x200, ByteArray(10), pcr = 0), Ts.packet(0x200, ByteArray(10), pcr = 27_000_000))
        val info = MediaInspector.inspect(bytes)
        eq(25, info.tracks.size); eq(1000L, info.durationMs)
    }

    // ---------- Ogg ----------
    @Test
    fun oggOpusVorbisTheoraHeadersCommentsAndDuration() {
        val opus = cat(
            OggF.page(7, 0, 0, 0x02, OggF.opusHead(2, 312)),
            OggF.page(7, 1, 0, 0, OggF.comments("OpusTags".toByteArray(), "TITLE=نشيد", "ARTIST=PF", "LANGUAGE=ara", "METADATA_BLOCK_PICTURE=" + "A".repeat(600))),
            OggF.page(7, 2, 48_000L * 30 + 312, 0x04, ByteArray(300)),
        )
        val o = MediaInspector.inspect(opus)
        eq(ContainerFormat.OGG, o.container)
        val t = o.audio.single()
        eq(Codecs.OPUS, t.codec); eq(2, t.channels); eq(48_000, t.sampleRate); eq("ara", t.language); eq(7L, t.id)
        eq(30_000L, o.durationMs); eq("نشيد", o.tags["title"]); eq("PF", o.tags["artist"]); assertNull(o.tags["metadata_block_picture"])
        assertTrue(o.warnings.isEmpty(), o.warnings.toString())

        val av = cat(
            OggF.page(1, 0, 0, 0x02, OggF.theoraIdent()), OggF.page(2, 0, 0, 0x02, OggF.vorbisIdent()),
            OggF.page(1, 1, 0, 0, OggF.comments(w { u8(0x81); s("theora") })), OggF.page(2, 1, 0, 0, OggF.comments(w { u8(3); s("vorbis") }, "TITLE=clip")),
            OggF.page(2, 2, 44_100L * 20, 0x04, ByteArray(100)), OggF.page(1, 2, (590L shl 6) or 10, 0x04, ByteArray(100)),
        )
        val r = MediaInspector.inspect(av)
        val v = r.video.single(); val a = r.audio.single()
        eq(Codecs.THEORA, v.codec); eq(640, v.width); eq(360, v.height); eq(30.0, v.frameRate); eq(20_000L, v.durationMs); eq(500_000L, v.bitrate)
        eq(Codecs.VORBIS, a.codec); eq(44_100, a.sampleRate); eq(128_000L, a.bitrate); eq(20_000L, a.durationMs)
        eq(20_000L, r.durationMs); eq("clip", r.tags["title"])
    }

    @Test
    fun oggWithoutEndOfStreamPageOrWithACutPageWarns() {
        val head = cat(OggF.page(7, 0, 0, 0x02, OggF.opusHead()), OggF.page(7, 1, 0, 0, OggF.comments("OpusTags".toByteArray())))
        val open = MediaInspector.inspect(cat(head, OggF.page(7, 2, 48_000, 0, ByteArray(100))))
        assertTrue(open.has(IntegrityCode.NO_END_MARKER)); eq((48_000L - 312) * 1000 / 48_000, open.durationMs)
        val whole = cat(head, OggF.page(7, 2, 48_000, 0x04, ByteArray(100)))
        val cut = MediaInspector.inspect(whole.copyOf(whole.size - 40))
        assertTrue(cut.has(IntegrityCode.TRUNCATED))
        // a comment packet spread over two pages is reassembled
        val longComment = OggF.comments("OpusTags".toByteArray(), "TITLE=" + "x".repeat(300), "ALBUM=two pages")
        val spread = cat(OggF.page(7, 0, 0, 0x02, OggF.opusHead()), w { s("OggS"); u8(0); u8(0); u64le(-1); u32le(7); u32le(1); u32le(0); u8(1); u8(255); raw(longComment.copyOf(255)) },
            OggF.page(7, 2, 0, 0x01, longComment.copyOfRange(255, longComment.size)), OggF.page(7, 3, 4800, 0x04, ByteArray(10)))
        eq("two pages", MediaInspector.inspect(spread).tags["album"])
    }

    // ---------- WAV / AVI ----------
    private fun wav(dataBytes: Int, declared: Long = dataBytes.toLong(), tag: Int = 1, extra: ByteArray = ByteArray(0)): ByteArray {
        val fmt = w { u16le(tag); u16le(2); u32le(48_000); u32le(48_000L * 4); u16le(4); u16le(16); raw(extra) }
        val list = w { s("INFO"); s("INAM"); u32le(5); s("Take"); u8(0); u8(0) }
        val body = w { s("WAVE"); s("fmt "); u32le(fmt.size.toLong()); raw(fmt); s("LIST"); u32le(list.size.toLong()); raw(list); s("data"); u32le(declared); zero(dataBytes) }
        return w { s("RIFF"); u32le(body.size.toLong() + (declared - dataBytes)); raw(body) }
    }

    @Test
    fun wavFormatDurationTagsTruncationAndExtensible() {
        val info = MediaInspector.inspect(wav(48_000 * 4 * 2))
        eq(ContainerFormat.WAV, info.container); eq(2000L, info.durationMs); eq("Take", info.tags["title"])
        val t = info.audio.single()
        eq(Codecs.PCM, t.codec); eq(2, t.channels); eq(48_000, t.sampleRate); eq(16, t.bitDepth); eq(1_536_000L, t.bitrate)
        assertTrue(info.warnings.isEmpty(), info.warnings.toString())

        val cut = MediaInspector.inspect(wav(48_000 * 4, declared = 48_000L * 4 * 10))
        assertTrue(cut.has(IntegrityCode.TRUNCATED)); eq(1000L, cut.durationMs)

        val ext = MediaInspector.inspect(wav(1000, tag = 0xFFFE, extra = w { u16le(22); u16le(16); u32le(3); u16le(3); zero(14) }))
        eq(Codecs.PCM_FLOAT, ext.audio.single().codec)
        eq(Codecs.UNKNOWN, MediaInspector.inspect(wav(1000, tag = 0x1234)).audio.single().codec)
    }

    private fun chunk(id: String, body: ByteArray) = w { s(id); u32le(body.size.toLong()); raw(body); if (body.size % 2 == 1) u8(0) }
    private fun list(type: String, vararg parts: ByteArray) = chunk("LIST", cat(type.toByteArray(), *parts))

    private fun avi(withIndex: Boolean, moviDeclaredExtra: Int = 0): ByteArray {
        val avih = chunk("avih", w { u32le(40_000); u32le(0); u32le(0); u32le(0x10); u32le(250); u32le(0); u32le(2); u32le(0); u32le(720); u32le(576); zero(16) })
        val vstrh = chunk("strh", w { s("vids"); s("XVID"); u32le(0); u16le(0); u16le(0); u32le(0); u32le(1); u32le(25); u32le(0); u32le(250); zero(20) })
        val vstrf = chunk("strf", w { u32le(40); u32le(720); u32le(576); u16le(1); u16le(24); s("XVID"); zero(20) })
        val astrh = chunk("strh", w { s("auds"); u32le(0); u32le(0); u16le(0); u16le(0); u32le(0); u32le(1); u32le(16_000); u32le(0); u32le(160_000); zero(20) })
        val astrf = chunk("strf", w { u16le(0x55); u16le(2); u32le(44_100); u32le(16_000); u16le(1); u16le(0); u16le(0) })
        val hdrl = list("hdrl", avih, list("strl", vstrh, vstrf, chunk("strn", "Main video".toByteArray())), list("strl", astrh, astrf))
        var movi = list("movi", chunk("00dc", ByteArray(64)))
        if (moviDeclaredExtra > 0) movi = w { s("LIST"); u32le(movi.size - 8L + moviDeclaredExtra); raw(movi.copyOfRange(8, movi.size)) }
        val body = cat("AVI ".toByteArray(), hdrl, movi, if (withIndex) chunk("idx1", ByteArray(16)) else ByteArray(0))
        return w { s("RIFF"); u32le(body.size.toLong() + moviDeclaredExtra); raw(body) }
    }

    @Test
    fun aviStreamsFrameRateDurationAndMissingIndex() {
        val info = MediaInspector.inspect(avi(withIndex = true))
        eq(ContainerFormat.AVI, info.container); eq(10_000L, info.durationMs)
        val v = info.video.single(); val a = info.audio.single()
        eq(Codecs.MPEG4, v.codec); eq("XVID", v.codecTag); eq(720, v.width); eq(576, v.height); eq(25.0, v.frameRate); eq("Main video", v.title)
        eq(Codecs.MP3, a.codec); eq(2, a.channels); eq(44_100, a.sampleRate); eq(128_000L, a.bitrate); eq(10_000L, a.durationMs)
        assertTrue(info.warnings.isEmpty(), info.warnings.toString())

        assertTrue(MediaInspector.inspect(avi(withIndex = false)).has(IntegrityCode.INDEX_MISSING))
        val cut = MediaInspector.inspect(avi(withIndex = false, moviDeclaredExtra = 5000))
        assertTrue(cut.has(IntegrityCode.TRUNCATED)); eq(2, cut.tracks.size)
    }

    // ---------- FLAC / MP3 / ADTS ----------
    private fun flac(totalSamples: Long, audioBytes: Int = 1000): ByteArray {
        val comment = OggF.comments(ByteArray(0), "TITLE=Song", "ARTIST=Band")
        return w { s("fLaC"); u8(0); u24(34); raw(Mp4.streamInfo(44_100, 2, 16, totalSamples)); u8(0x84); u24(comment.size); raw(comment); zero(audioBytes) }
    }

    private fun id3(vararg frames: Pair<String, String>): ByteArray {
        val body = w { frames.forEach { (id, text) -> val t = text.toByteArray(Charsets.UTF_8); s(id); u32(t.size + 1L); u16(0); u8(3); raw(t) } }
        return w { s("ID3"); u8(3); u8(0); u8(0); u8(body.size shr 21 and 0x7F); u8(body.size shr 14 and 0x7F); u8(body.size shr 7 and 0x7F); u8(body.size and 0x7F); raw(body) }
    }

    @Test
    fun flacStreamInfoCommentsAndId3Prefix() {
        val info = MediaInspector.inspect(flac(44_100L * 5))
        eq(ContainerFormat.FLAC, info.container); eq(5000L, info.durationMs); eq("Song", info.tags["title"]); eq("Band", info.tags["artist"])
        val t = info.audio.single()
        eq(Codecs.FLAC, t.codec); eq(44_100, t.sampleRate); eq(2, t.channels); eq(16, t.bitDepth); eq(1000L * 8000 / 5000, t.bitrate)
        assertTrue(info.warnings.isEmpty(), info.warnings.toString())

        val tagged = MediaInspector.inspect(cat(id3("TIT2" to "From ID3"), flac(44_100)))
        eq(ContainerFormat.FLAC, tagged.container); eq(1000L, tagged.durationMs); eq("From ID3", tagged.tags["title"])
        assertTrue(MediaInspector.inspect(flac(0)).has(IntegrityCode.DURATION_UNKNOWN))
        assertTrue(MediaInspector.inspect(flac(44_100).copyOf(30)).has(IntegrityCode.TRUNCATED))
        assertTrue(MediaInspector.inspect(flac(44_100, audioBytes = 0)).has(IntegrityCode.TRUNCATED))
    }

    /** MPEG-1 Layer III, 128 kbit/s, 44.1 kHz, stereo: 417-byte frames. */
    private fun mp3Frame(first: ByteArray? = null): ByteArray = w { raw(hexBytes("FF FB 90 00")); val body = ByteArray(413); first?.copyInto(body, 32); raw(body) }
    private fun xing(tag: String, frames: Long, bytes: Long) = w { s(tag); u32(3); u32(frames); u32(bytes) }

    @Test
    fun mp3FrameHeaderXingVbriId3AndConstantBitrateEstimate() {
        val audio = w { repeat(100) { raw(mp3Frame()) } }
        val cbr = MediaInspector.inspect(audio)
        eq(ContainerFormat.MP3, cbr.container)
        val t = cbr.audio.single()
        eq(Codecs.MP3, t.codec); eq("MPEG-1 Layer III", t.codecTag); eq(44_100, t.sampleRate); eq(2, t.channels); eq(128_000L, t.bitrate)
        eq(audio.size * 8000L / 128_000, cbr.durationMs); assertTrue(cbr.durationEstimated)

        val vbrBytes = cat(id3("TIT2" to "أغنية", "TPE1" to "Artist"), mp3Frame(xing("Xing", 1000, 417L * 101)), audio, w { s("TAG"); zero(125) })
        val vbr = MediaInspector.inspect(vbrBytes)
        eq(1000L * 1152 * 1000 / 44_100, vbr.durationMs); assertFalse(vbr.durationEstimated)
        eq("VBR", vbr.audio.single().profile); eq("أغنية", vbr.tags["title"]); eq("Artist", vbr.tags["artist"])
        assertTrue(vbr.warnings.isEmpty(), vbr.warnings.toString())

        val short = MediaInspector.inspect(cat(mp3Frame(xing("Info", 1000, 417L * 1000)), audio))
        assertTrue(short.has(IntegrityCode.TRUNCATED)); eq("CBR", short.audio.single().profile)

        val vbri = w { raw(hexBytes("FF FB 90 00")); zero(32); s("VBRI"); u16(1); u16(0); u16(0); u32(417L * 51); u32(500); zero(417 - 4 - 32 - 18) }
        eq(500L * 1152 * 1000 / 44_100, MediaInspector.inspect(cat(vbri, w { repeat(50) { raw(mp3Frame()) } })).durationMs)

        // MPEG-2 Layer III 64 kbit/s 22.05 kHz mono: 576 samples per frame
        val v2 = com.powerfast.media.core.container.Mp3Inspector.frame(hexBytes("FF F3 80 C0"), 0)!!
        eq(listOf(2, 3, 64_000, 22_050, 1, 576), listOf(v2.version, v2.layer, v2.bitrate, v2.sampleRate, v2.channels, v2.samples))
    }

    private fun adtsFrame(size: Int = 200, profile: Int = 1, freqIndex: Int = 4, channels: Int = 2): ByteArray = w {
        u8(0xFF); u8(0xF1); u8((profile shl 6) or (freqIndex shl 2) or (channels shr 2)); u8(((channels and 3) shl 6) or (size shr 11))
        u8(size shr 3); u8(((size and 7) shl 5) or 0x1F); u8(0xFC); zero(size - 7)
    }

    @Test
    fun adtsHeaderDurationAndCutFrame() {
        val bytes = w { repeat(431) { raw(adtsFrame()) } }
        val info = MediaInspector.inspect(bytes)
        eq(ContainerFormat.AAC_ADTS, info.container)
        val t = info.audio.single()
        eq(Codecs.AAC, t.codec); eq("AAC-LC", t.profile); eq("mp4a.40.2", t.codecString); eq(44_100, t.sampleRate); eq(2, t.channels)
        eq(431L * 1024 * 1000 / 44_100, info.durationMs); assertFalse(info.durationEstimated)
        assertTrue(info.warnings.isEmpty(), info.warnings.toString())

        assertTrue(MediaInspector.inspect(bytes.copyOf(bytes.size - 50)).has(IntegrityCode.TRUNCATED))
        val hls = MediaInspector.inspect(cat(id3("TIT2" to "seg"), w { repeat(10) { raw(adtsFrame(freqIndex = 3)) } }))
        eq(ContainerFormat.AAC_ADTS, hls.container); eq(48_000, hls.audio.single().sampleRate)
    }

    // ---------- dispatcher ----------
    @Test
    fun unknownEmptyAndTextInputsAreUnknownNotGuessed() {
        eq(ContainerFormat.UNKNOWN, MediaInspector.inspect(ByteArray(0)).container)
        eq(ContainerFormat.UNKNOWN, MediaInspector.inspect("<html><body>captive portal</body></html>".toByteArray()).container)
        val random = ByteArray(5000).also { Random(7).nextBytes(it) }
        random[0] = 0
        val r = MediaInspector.inspect(random)
        eq(ContainerFormat.UNKNOWN, r.container); assertTrue(r.has(IntegrityCode.MALFORMED)); assertTrue(r.tracks.isEmpty())
        eq(ContainerFormat.UNKNOWN, MediaInspector.inspect(ByteArray(4096)).container)
    }

    @Test
    fun fileSourceGivesTheSameAnswerAsMemory() {
        val f = java.io.File.createTempFile("pf-media", ".bin")
        try {
            f.writeBytes(Mp4.progressive(moovFirst = false))
            eq(MediaInspector.inspect(Mp4.progressive(moovFirst = false)), MediaInspector.inspect(f))
        } finally { f.delete() }
    }

    @Test
    fun noInputMakesAnInspectorThrow() {
        val fixtures = listOf(
            Mp4.progressive(), Mp4.progressive(moovFirst = false), Mp4.fragmented(), webm(), Ts.stream(1.0, tsStreams), wav(4000), avi(true), flac(44_100),
            cat(id3("TIT2" to "t"), mp3Frame(xing("Xing", 10, 4170)), mp3Frame(), mp3Frame()), w { repeat(5) { raw(adtsFrame()) } },
            cat(OggF.page(7, 0, 0, 0x02, OggF.opusHead()), OggF.page(7, 1, 0, 0, OggF.comments("OpusTags".toByteArray(), "A=b")), OggF.page(7, 2, 4800, 0x04, ByteArray(10))),
        )
        val rnd = Random(20261125)
        var runs = 0
        for (f in fixtures) {
            // every prefix length for the small ones, sampled for the larger
            val step = maxOf(1, f.size / 400)
            var n = 0
            while (n < f.size) { MediaInspector.inspect(f.copyOf(n)); runs++; n += step }
            // random byte corruption
            repeat(300) {
                val c = f.copyOf()
                repeat(1 + rnd.nextInt(8)) { c[rnd.nextInt(c.size)] = rnd.nextInt(256).toByte() }
                MediaInspector.inspect(c); runs++
            }
        }
        assertTrue(runs > 5000)
    }
}
