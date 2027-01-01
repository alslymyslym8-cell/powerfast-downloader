package com.powerfast.media.core

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BmffInspectorTest {
    @Test
    fun progressiveMp4ReportsTracksCodecsAndTiming() {
        val bytes = Mp4.progressive()
        val info = MediaInspector.inspect(bytes)
        eq(ContainerFormat.MP4, info.container)
        assertFalse(info.fragmented)
        eq(10_000L, info.durationMs)
        eq(bytes.size.toLong(), info.sizeBytes)
        eq(bytes.size * 8000L / 10_000, info.bitrate)
        eq(2, info.tracks.size)
        assertTrue(info.containerDetail!!.contains("major=isom"))

        val v = info.video.single()
        eq(Codecs.H264, v.codec); eq("avc1", v.codecTag); eq("avc1.64001f", v.codecString); eq("High L3.1", v.profile)
        eq(1280, v.width); eq(720, v.height); eq(25.0, v.frameRate); eq(10_000L, v.durationMs)
        eq(250L * 5000 * 8000 / 10_000, v.bitrate)
        assertNull(v.language)
        eq(true, v.isDefault)

        val a = info.audio.single()
        eq(Codecs.AAC, a.codec); eq("mp4a.40.2", a.codecString); eq("AAC-LC", a.profile)
        eq(2, a.channels); eq(44_100, a.sampleRate); eq(128_000L, a.bitrate); eq("ara", a.language)

        eq("عنوان تجريبي", info.tags["title"]); eq("PowerFast", info.tags["artist"])
        eq(ProtectionStatus.NONE_DETECTED, info.protection.status)
        assertTrue(info.warnings.isEmpty(), info.warnings.toString())
    }

    @Test
    fun moovAtEndIsFoundAndCutFileReportsMoovMissingAndTruncated() {
        val whole = Mp4.progressive(moovFirst = false)
        val ok = MediaInspector.inspect(whole)
        eq(2, ok.tracks.size); assertTrue(ok.warnings.isEmpty())

        val cut = MediaInspector.inspect(whole.copyOf(2000))
        eq(ContainerFormat.MP4, cut.container)
        assertTrue(cut.has(IntegrityCode.MOOV_MISSING)); assertTrue(cut.has(IntegrityCode.TRUNCATED))
        assertTrue(cut.tracks.isEmpty())
    }

    @Test
    fun cutInsideMoovKeepsWhatWasReadAndWarns() {
        val whole = Mp4.progressive()
        val cut = MediaInspector.inspect(whole.copyOf(whole.size - 4096 - 8 - 200))
        assertTrue(cut.has(IntegrityCode.TRUNCATED))
        eq(Codecs.H264, cut.video.single().codec)
    }

    @Test
    fun fragmentedMp4DurationComesFromTheLastFragmentOrMehd() {
        val info = MediaInspector.inspect(Mp4.fragmented())
        assertTrue(info.fragmented)
        val v = info.video.single()
        eq(Codecs.HEVC, v.codec); eq("hvc1.1.6.L93.B0", v.codecString); eq("Main L3.1", v.profile)
        eq(1920, v.width); eq(1080, v.height); eq(29.97, v.frameRate)
        eq((60_060L + 60 * 1001) * 1000 / 30_000, info.durationMs)
        assertTrue(info.warnings.isEmpty(), info.warnings.toString())
        assertTrue(info.containerDetail!!.contains("fragments=2"))

        eq(4004L, MediaInspector.inspect(Mp4.fragmented(withMehd = true)).durationMs)
    }

    @Test
    fun mediaSegmentWithoutInitSegmentIsReportedNotGuessed() {
        val seg = cat(Mp4.box("styp", w { s("msdh"); u32(0); s("msdh") }), Mp4.moof(1, 0, 10), Mp4.mdat(64))
        val info = MediaInspector.inspect(seg)
        eq(ContainerFormat.MP4, info.container)
        assertTrue(info.fragmented); assertTrue(info.tracks.isEmpty())
        assertTrue(info.warnings.single { it.code == IntegrityCode.MOOV_MISSING }.detail.contains("initialization segment"))
    }

    @Test
    fun everyListedCodecIsIdentifiedFromItsSampleEntry() {
        val t = { id: Long, handler: String, entry: ByteArray -> Mp4.trak(id, handler, 48_000, 480_000, entry, Mp4.stts(100L to 480L), Mp4.stsz(100, 100)) }
        val moov = Mp4.box(
            "moov", Mp4.mvhd(1000, 10_000),
            t(1, "vide", Mp4.visual("av01", 3840, 2160, Mp4.av1C())),
            t(2, "vide", Mp4.visual("vp09", 1920, 1080, Mp4.vpcC())),
            t(3, "soun", Mp4.audio("ac-3", 6, 48_000, Mp4.dac3())),
            t(4, "soun", Mp4.audio("ec-3", 6, 48_000, Mp4.dec3())),
            t(5, "soun", Mp4.audio("Opus", 2, 48_000, Mp4.dOps())),
            t(6, "soun", Mp4.audio("fLaC", 2, 0, Mp4.dfLa())),
            t(7, "soun", Mp4.audio("mp4a", 2, 24_000, Mp4.esds(aot = 5, freqIndex = 6, avg = 64_000))),
            t(8, "subt", Mp4.box("wvtt", ByteArray(8))),
            t(9, "vide", Mp4.visual("hev1", 1280, 720, Mp4.hvcC(), Mp4.btrt(2_000_000))),
            t(10, "soun", Mp4.audio("zzzz", 2, 48_000)),
        )
        val tracks = MediaInspector.inspect(cat(Mp4.ftyp(), moov, Mp4.mdat(16))).tracks
        eq(listOf(Codecs.AV1, Codecs.VP9, Codecs.AC3, Codecs.EAC3, Codecs.OPUS, Codecs.FLAC, Codecs.AAC, Codecs.SUB_WEBVTT, Codecs.HEVC, Codecs.UNKNOWN), tracks.map { it.codec })
        eq("av01.0.08M.10", tracks[0].codecString); eq("Main", tracks[0].profile); eq(10, tracks[0].bitDepth); eq(3840, tracks[0].width)
        eq("vp09.00.31.08", tracks[1].codecString)
        eq(6, tracks[2].channels); eq(384_000L, tracks[2].bitrate)
        eq(6, tracks[3].channels); eq(640_000L, tracks[3].bitrate)
        eq(2, tracks[4].channels); eq(48_000, tracks[4].sampleRate)
        eq(96_000, tracks[5].sampleRate); eq(24, tracks[5].bitDepth)
        eq("HE-AAC", tracks[6].profile); eq("mp4a.40.5", tracks[6].codecString); eq(48_000, tracks[6].sampleRate)
        eq(TrackType.SUBTITLE, tracks[7].type)
        eq(2_000_000L, tracks[8].bitrate); eq("hev1.1.6.L93.B0", tracks[8].codecString)
        eq(TrackType.AUDIO, tracks[9].type); eq("zzzz", tracks[9].codecTag)
        // audio frame rate is never reported
        assertNull(tracks[2].frameRate)
    }

    @Test
    fun encryptionBoxesAreReportedAndTheOriginalCodecIsKept() {
        val kid = hexBytes("00112233445566778899aabbccddeeff")
        val encv = Mp4.visual("encv", 1280, 720, Mp4.avcC(), Mp4.sinf("avc1", "cenc", kid))
        val enca = Mp4.audio("enca", 2, 44_100, Mp4.esds(), Mp4.sinf("mp4a", "cbcs", kid))
        val moov = Mp4.box(
            "moov", Mp4.mvhd(1000, 1000),
            Mp4.trak(1, "vide", 1000, 1000, encv, Mp4.stts(25L to 40L), Mp4.stsz(25, 10)),
            Mp4.trak(2, "soun", 1000, 1000, enca, Mp4.stts(10L to 100L), Mp4.stsz(10, 10)),
            Mp4.pssh("edef8ba979d64acea3c827dcd51d21ed"), Mp4.pssh("9a04f07998404286ab92e65be0885f95"),
        )
        val info = MediaInspector.inspect(cat(Mp4.ftyp(), moov, Mp4.mdat(16)))
        eq(ProtectionStatus.DRM_SIGNALLED, info.protection.status)
        eq(listOf("Widevine", "PlayReady"), info.protection.drmSystems)
        eq(setOf("cenc", "cbcs"), info.protection.schemes)
        val v = info.video.single()
        assertTrue(v.encrypted); eq(Codecs.H264, v.codec); eq("encv", v.codecTag); eq("cenc", v.protection!!.scheme)
        eq("00112233445566778899aabbccddeeff", v.protection!!.defaultKeyId); eq("avc1", v.protection!!.originalFormat)
        eq(Codecs.AAC, info.audio.single().codec)

        // sinf without pssh: encrypted, no DRM system named
        val plain = Mp4.box("moov", Mp4.mvhd(1000, 1000), Mp4.trak(1, "vide", 1000, 1000, encv, Mp4.stts(25L to 40L), Mp4.stsz(25, 10)))
        eq(ProtectionStatus.ENCRYPTED, MediaInspector.inspect(cat(Mp4.ftyp(), plain)).protection.status)
    }

    @Test
    fun durationMismatchesAreFlagged() {
        val longMovie = MediaInspector.inspect(Mp4.progressive(movieDuration = 60_000))
        assertTrue(longMovie.warnings.any { it.code == IntegrityCode.DURATION_MISMATCH && it.detail.contains("mvhd") })
        val shortAudio = MediaInspector.inspect(Mp4.progressive(audioDuration = 44_100 * 3L))
        assertTrue(shortAudio.warnings.any { it.code == IntegrityCode.DURATION_MISMATCH && it.detail.contains("audio") })
    }

    @Test
    fun quickTimeBrandAndFilesWithoutFtypAreMov() {
        val moov = Mp4.box("moov", Mp4.mvhd(600, 1200), Mp4.trak(1, "vide", 600, 1200, Mp4.visual("apch", 1920, 1080), Mp4.stts(48L to 25L), Mp4.stsz(48, 1000)))
        val qt = MediaInspector.inspect(cat(Mp4.ftyp("qt  ", "qt  "), moov))
        eq(ContainerFormat.MOV, qt.container); eq(Codecs.PRORES, qt.video.single().codec); eq(24.0, qt.video.single().frameRate); eq(2000L, qt.durationMs)
        eq(ContainerFormat.MOV, MediaInspector.inspect(cat(moov, Mp4.mdat(8))).container)
    }

    @Test
    fun variableSampleSizesAndDisabledTracks() {
        val moov = Mp4.box("moov", Mp4.mvhd(1000, 2000), Mp4.trak(7, "soun", 1000, 2000, Mp4.audio("Opus", 2, 48_000, Mp4.dOps()), Mp4.stts(4L to 500L), Mp4.stszTable(100, 200, 300, 400), enabled = false))
        val a = MediaInspector.inspect(cat(Mp4.ftyp(), moov)).audio.single()
        eq(1000L * 8000 / 2000, a.bitrate); eq(false, a.isDefault); eq(7L, a.id)
        assertNotNull(a.durationMs)
    }

    @Test
    fun largeSizeBoxesAndEmptyMoov() {
        val big = w { u32(1); s("mdat"); u64(16 + 32); zero(32) }
        val info = MediaInspector.inspect(cat(Mp4.ftyp(), big, Mp4.box("moov", Mp4.mvhd(1000, 0))))
        assertTrue(info.has(IntegrityCode.NO_TRACKS)); assertTrue(info.has(IntegrityCode.DURATION_UNKNOWN)); assertFalse(info.has(IntegrityCode.TRUNCATED))
    }
}
