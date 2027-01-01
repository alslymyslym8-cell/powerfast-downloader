package com.powerfast.media.core

import com.powerfast.discovery.Capability
import com.powerfast.discovery.SupportStatus
import com.powerfast.discovery.adapter.AdapterRegistry
import com.powerfast.discovery.adapter.RegistrationResult
import com.powerfast.media.core.plan.AndroidMime
import com.powerfast.media.core.plan.DeviceCodecs
import com.powerfast.media.core.plan.MediaPlanner
import com.powerfast.media.core.plan.OutputContainer
import com.powerfast.media.core.plan.PlanAction
import com.powerfast.media.core.plan.PlanReason
import com.powerfast.media.core.plan.TranscodeTarget
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MediaPlannerTest {
    private fun v(codec: String, index: Int = 0) = TrackInfo(index, null, TrackType.VIDEO, codec, codec)
    private fun a(codec: String, index: Int = 1, default: Boolean? = true) = TrackInfo(index, null, TrackType.AUDIO, codec, codec, isDefault = default)
    private fun s(index: Int = 2) = TrackInfo(index, null, TrackType.SUBTITLE, Codecs.SUB_SRT, "S_TEXT/UTF8")
    private fun info(container: ContainerFormat, vararg tracks: TrackInfo, duration: Long? = 60_000) = MediaInfo(container, tracks = tracks.toList(), durationMs = duration)

    private val device = object : DeviceCodecs {
        override fun hasDecoder(codec: String) = codec in setOf(Codecs.H264, Codecs.HEVC, Codecs.VP9, Codecs.AAC, Codecs.OPUS, Codecs.FLAC, Codecs.MP3, Codecs.VORBIS)
        override fun hasEncoder(codec: String) = codec in setOf(Codecs.H264, Codecs.AAC)
    }
    private val planner = MediaPlanner(apiLevel = 35, codecs = device)

    @Test
    fun remuxChoosesTheContainerByCodecNeverAssumingMp4() {
        val ts = planner.remux(info(ContainerFormat.MPEG_TS, v(Codecs.H264), a(Codecs.AAC)))
        eq(OutputContainer.MP4, ts.container); eq(PlanAction.COPY_STREAMS, ts.action); eq(SupportStatus.PARTIALLY_SUPPORTED, ts.status); eq(listOf(0, 1), ts.keptTracks)

        val webm = planner.remux(info(ContainerFormat.MATROSKA, v(Codecs.VP9), a(Codecs.OPUS), s()))
        eq(OutputContainer.WEBM, webm.container); eq(listOf(2), webm.droppedTracks.map { it.first }); assertTrue(webm.droppedTracks[0].second.contains("subtitle"))

        // H.264 + Opus: neither device muxer holds both. Not forced into MP4, not silently transcoded.
        val mixed = planner.remux(info(ContainerFormat.MATROSKA, v(Codecs.H264), a(Codecs.OPUS)))
        assertFalse(mixed.possible); eq(SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, mixed.status); eq(PlanReason.NO_DEVICE_MUXER, mixed.reason); assertTrue(mixed.transcodeWouldWork)
        assertTrue(mixed.detail.contains("FFmpeg"))

        val ac3 = planner.remux(info(ContainerFormat.MPEG_TS, v(Codecs.H264), a(Codecs.AC3)))
        eq(PlanReason.NO_DEVICE_MUXER, ac3.reason); assertFalse(ac3.transcodeWouldWork)

        val forced = planner.remux(info(ContainerFormat.MATROSKA, v(Codecs.VP9), a(Codecs.OPUS)), preferred = OutputContainer.MP4)
        assertFalse(forced.possible); assertTrue(forced.detail.contains("MP4 cannot hold"))
        eq(SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, planner.remux(info(ContainerFormat.MP4, v(Codecs.H264), a(Codecs.AAC)), preferred = OutputContainer.MKV).status)

        eq(OutputContainer.M4A, planner.remux(info(ContainerFormat.AAC_ADTS, a(Codecs.AAC, 0))).container)
    }

    @Test
    fun apiLevelChangesWhatTheDeviceMuxersAccept() {
        val av1 = info(ContainerFormat.MP4, v(Codecs.AV1), a(Codecs.AAC))
        eq(OutputContainer.MP4, MediaPlanner(34).remux(av1).container)
        eq(PlanReason.NO_DEVICE_MUXER, MediaPlanner(33).remux(av1).reason)
        val opus = info(ContainerFormat.WEBM, v(Codecs.VP9), a(Codecs.OPUS))
        eq(OutputContainer.OGG, MediaPlanner(29).extractAudio(opus).container)
        eq(OutputContainer.WEBM_AUDIO, MediaPlanner(28).extractAudio(opus).container)
        eq("mka", OutputContainer.WEBM_AUDIO.extension)
    }

    @Test
    fun audioExtractionCopiesWhenAContainerFitsElseSaysWhatIsNeeded() {
        val mp4 = info(ContainerFormat.MP4, v(Codecs.H264), a(Codecs.AAC, 1, default = false), a(Codecs.AAC, 2))
        val aac = planner.extractAudio(mp4)
        eq(OutputContainer.M4A, aac.container); eq(listOf(2), aac.keptTracks); eq(PlanAction.COPY_STREAMS, aac.action)
        eq(listOf(1), planner.extractAudio(mp4, trackIndex = 1).keptTracks)
        eq(PlanReason.NO_SUITABLE_TRACK, planner.extractAudio(mp4, trackIndex = 9).reason)

        eq(OutputContainer.WEBM_AUDIO, planner.extractAudio(info(ContainerFormat.OGG, a(Codecs.VORBIS, 0))).container)
        val mp3 = planner.extractAudio(info(ContainerFormat.AVI, v(Codecs.MPEG4), a(Codecs.MP3)))
        eq(OutputContainer.MP3, mp3.container); eq(PlanAction.RAW_STREAM_COPY, mp3.action)

        val flac = planner.extractAudio(info(ContainerFormat.MATROSKA, v(Codecs.H264), a(Codecs.FLAC)))
        assertFalse(flac.possible); eq(SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, flac.status); assertTrue(flac.transcodeWouldWork)
        val dts = planner.extractAudio(info(ContainerFormat.MATROSKA, v(Codecs.H264), a(Codecs.DTS)))
        assertFalse(dts.possible); assertFalse(dts.transcodeWouldWork)
        eq(PlanReason.NO_SUITABLE_TRACK, planner.extractAudio(info(ContainerFormat.MP4, v(Codecs.H264))).reason)
    }

    @Test
    fun videoExtractionMergeAndTrim() {
        val src = info(ContainerFormat.MP4, v(Codecs.HEVC), a(Codecs.AAC), s())
        val video = planner.extractVideo(src)
        eq(OutputContainer.MP4, video.container); eq(listOf(0), video.keptTracks)
        eq(OutputContainer.WEBM, planner.extractVideo(info(ContainerFormat.WEBM, v(Codecs.VP8), a(Codecs.VORBIS))).container)
        eq(PlanReason.NO_SUITABLE_TRACK, planner.extractVideo(info(ContainerFormat.MP3, a(Codecs.MP3, 0))).reason)

        val dashVideo = info(ContainerFormat.MP4, v(Codecs.H264)); val dashAudio = info(ContainerFormat.MP4, a(Codecs.AAC, 0), duration = 30_000)
        val merged = planner.merge(dashVideo, dashAudio)
        eq(OutputContainer.MP4, merged.container); assertTrue(merged.detail.startsWith("merge h264 video and aac audio into MP4")); assertTrue(merged.notes.any { it.contains("differ in length") })
        eq(OutputContainer.WEBM, planner.merge(info(ContainerFormat.WEBM, v(Codecs.VP9)), info(ContainerFormat.WEBM, a(Codecs.OPUS, 0))).container)
        eq(PlanReason.NO_DEVICE_MUXER, planner.merge(info(ContainerFormat.WEBM, v(Codecs.VP9)), dashAudio).reason)
        eq(PlanReason.NO_SUITABLE_TRACK, planner.merge(dashAudio, dashAudio).reason)

        val trim = planner.trim(src, 5_000, 20_000)
        eq(OutputContainer.MP4, trim.container); eq(PlanAction.COPY_STREAMS, trim.action); assertTrue(trim.notes.any { it.contains("key frame") }); eq(listOf(2), trim.droppedTracks.map { it.first })
        eq(PlanReason.INVALID_RANGE, planner.trim(src, 20_000, 5_000).reason); eq(PlanReason.INVALID_RANGE, planner.trim(src, 70_000, 80_000).reason); eq(PlanReason.INVALID_RANGE, planner.trim(src, -1, 10).reason)
    }

    @Test
    fun transcodingNeedsAnExplicitRequestAndDeviceCodecs() {
        val vp9 = info(ContainerFormat.WEBM, v(Codecs.VP9), a(Codecs.OPUS))
        val unasked = planner.transcode(vp9, TranscodeTarget(), userRequested = false)
        assertFalse(unasked.possible); eq(PlanReason.TRANSCODE_NOT_REQUESTED, unasked.reason)

        val asked = planner.transcode(vp9, TranscodeTarget(), userRequested = true)
        eq(PlanAction.TRANSCODE, asked.action); eq(OutputContainer.MP4, asked.container); eq(SupportStatus.PARTIALLY_SUPPORTED, asked.status)

        val noEncoder = planner.transcode(vp9, TranscodeTarget(videoCodec = Codecs.AV1), userRequested = true)
        assertFalse(noEncoder.possible); eq(SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, noEncoder.status); eq(PlanReason.NO_DEVICE_CODEC, noEncoder.reason); assertTrue(noEncoder.detail.contains("encoder for av1"))
        val noDecoder = planner.transcode(info(ContainerFormat.AVI, v(Codecs.MSMPEG4), a(Codecs.MP3)), TranscodeTarget(), userRequested = true)
        eq(PlanReason.NO_DEVICE_CODEC, noDecoder.reason); assertTrue(noDecoder.detail.contains("decoder for msmpeg4"))
        eq(PlanReason.NO_DEVICE_CODEC, MediaPlanner(35).transcode(vp9, TranscodeTarget(), userRequested = true).reason)

        // already in the target codecs: copied, never re-encoded
        val same = planner.transcode(info(ContainerFormat.MPEG_TS, v(Codecs.H264), a(Codecs.AAC)), TranscodeTarget(), userRequested = true)
        eq(PlanAction.COPY_STREAMS, same.action)
        // audio only to AAC
        val audioOnly = planner.transcode(info(ContainerFormat.FLAC, a(Codecs.FLAC, 0)), TranscodeTarget(videoCodec = null), userRequested = true)
        eq(PlanAction.TRANSCODE, audioOnly.action); eq(OutputContainer.M4A, audioOnly.container)
        // video copied, audio transcoded
        val half = planner.transcode(info(ContainerFormat.MATROSKA, v(Codecs.H264), a(Codecs.FLAC)), TranscodeTarget(), userRequested = true)
        eq(PlanAction.TRANSCODE, half.action); assertTrue(half.notes.any { it.contains("h264 already matches") })
    }

    @Test
    fun protectedOrUnreadableInputIsRefusedForEveryOperation() {
        val drm = MediaInspector.inspect(cat(Mp4.ftyp(), Mp4.box("moov", Mp4.mvhd(1000, 1000),
            Mp4.trak(1, "vide", 1000, 1000, Mp4.visual("encv", 16, 16, Mp4.avcC(), Mp4.sinf("avc1", "cenc", ByteArray(16))), Mp4.stts(25L to 40L), Mp4.stsz(25, 10)),
            Mp4.pssh("edef8ba979d64acea3c827dcd51d21ed"))))
        val plans = listOf(planner.remux(drm), planner.extractAudio(drm), planner.extractVideo(drm), planner.trim(drm, 0, 500), planner.transcode(drm, TranscodeTarget(), true),
            planner.merge(drm, info(ContainerFormat.MP4, a(Codecs.AAC, 0))), planner.merge(info(ContainerFormat.MP4, v(Codecs.H264)), drm))
        for (p in plans) { assertFalse(p.possible); eq(SupportStatus.PROTECTED_NOT_DOWNLOADABLE, p.status); eq(PlanReason.PROTECTED, p.reason) }
        assertTrue(plans[0].detail.contains("Widevine"))

        val scrambled = info(ContainerFormat.MPEG_TS, v(Codecs.H264).copy(protection = TrackProtection("ts-scrambling", null, null)))
        eq(PlanReason.PROTECTED, planner.remux(scrambled).reason)
        eq(PlanReason.SOURCE_NOT_READABLE, planner.remux(MediaInspector.inspect(Mp4.progressive(moovFirst = false).copyOf(2000))).reason)
        eq(SupportStatus.UNKNOWN, planner.remux(MediaInspector.inspect("not media".toByteArray())).status)
        eq(PlanReason.SOURCE_NOT_READABLE, planner.remux(info(ContainerFormat.MP4, s(0))).reason)
        // a truncated but readable source is processed, with a note
        val cutNote = planner.remux(info(ContainerFormat.MP4, v(Codecs.H264)).copy(warnings = listOf(IntegrityWarning(IntegrityCode.TRUNCATED, "cut"))))
        assertTrue(cutNote.possible); eq(listOf("source: cut"), cutNote.notes)
    }

    @Test
    fun inspectedFixturesPlanEndToEnd() {
        eq(OutputContainer.MP4, planner.remux(MediaInspector.inspect(Mp4.fragmented())).container)
        eq(OutputContainer.M4A, planner.extractAudio(MediaInspector.inspect(Mp4.progressive())).container)
        eq("video/avc", AndroidMime.of(Codecs.H264)); eq(Codecs.OPUS, AndroidMime.codecOf("audio/opus")); eq(Codecs.UNKNOWN, AndroidMime.codecOf("audio/x-nope"))
    }

    @Test
    fun adaptersRegisterWithHonestStatuses() {
        val registry = AdapterRegistry()
        for (adapter in MediaProcessingAdapters.all()) assertTrue(registry.register(adapter) is RegistrationResult.Registered, adapter.descriptor.id)
        val inspector = MediaProcessingAdapters.inspector.descriptor
        eq(SupportStatus.PARTIALLY_SUPPORTED, inspector.status(Capability.ANALYSE)); eq(SupportStatus.PARTIALLY_SUPPORTED, inspector.status(Capability.VALIDATE))
        eq(SupportStatus.UNSUPPORTED, inspector.status(Capability.DOWNLOAD)); eq(SupportStatus.UNSUPPORTED, inspector.status(Capability.PROCESS))
        eq(SupportStatus.PARTIALLY_SUPPORTED, MediaProcessingAdapters.subtitles.descriptor.status(Capability.PROCESS))
        // D-107: nothing is Fully Supported on JVM evidence, and the device processor claims nothing until it has run on a device
        for (adapter in MediaProcessingAdapters.all(deviceVerified = true)) assertFalse(adapter.descriptor.capabilities.values.any { it == SupportStatus.FULLY_SUPPORTED })
        eq(SupportStatus.UNSUPPORTED, MediaProcessingAdapters.androidProcessor().descriptor.status(Capability.PROCESS))
        eq(SupportStatus.PARTIALLY_SUPPORTED, MediaProcessingAdapters.androidProcessor(deviceVerified = true).descriptor.status(Capability.PROCESS))
        assertTrue(AdapterRegistry().register(MediaProcessingAdapters.androidProcessor(deviceVerified = true)) is RegistrationResult.Registered)
        // every container the inspector reads maps to a registered format id
        for (c in ContainerFormat.entries) c.formatId?.let { assertTrue(it in MediaProcessingAdapters.CONTAINER_FORMATS, it) }
    }
}
