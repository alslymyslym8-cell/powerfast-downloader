package com.powerfast.media

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.powerfast.discovery.SupportStatus
import com.powerfast.media.core.Codecs
import com.powerfast.media.core.ContainerFormat
import com.powerfast.media.core.ProtectionStatus
import com.powerfast.media.core.plan.OutputContainer
import com.powerfast.media.core.plan.PlanReason
import com.powerfast.media.core.plan.TranscodeTarget
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer

/**
 * Functional tests of [MediaApi] on a device or emulator (D-103 emulator workflow). CI only compiles
 * them (`:media:assembleDebugAndroidTest`); until a run passes, the Android operations are not
 * claimed as working (D-107, docs/MEDIA_PROCESSING_STATUS.md).
 *
 * All media is generated on the device with its own encoders: silence in AAC and grey frames in
 * H.264. No third-party content is used.
 */
@RunWith(AndroidJUnit4::class)
class MediaApiInstrumentedTest {
    private lateinit var dir: File
    private lateinit var api: MediaApi

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        dir = File(context.cacheDir, "pf-media-test-${System.nanoTime()}").apply { mkdirs() }
        api = Media.api(context)
    }

    @After
    fun tearDown() { dir.deleteRecursively() }

    /** Encodes [frames] buffers of [frameBytes] zero/grey bytes with [format] into an MP4 with one track. */
    private fun encode(format: MediaFormat, out: File, frames: Int, frameBytes: Int, fill: Byte, frameUs: Long) {
        val mime = format.getString(MediaFormat.KEY_MIME)!!
        val codec = MediaCodec.createEncoderByType(mime)
        val muxer = MediaMuxer(out.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()
            val info = MediaCodec.BufferInfo()
            val data = ByteArray(frameBytes) { fill }
            var sent = 0
            var track = -1
            var done = false
            var guard = 0
            while (!done && guard++ < 20_000) {
                if (sent <= frames) {
                    val i = codec.dequeueInputBuffer(10_000)
                    if (i >= 0) {
                        if (sent == frames) codec.queueInputBuffer(i, 0, 0, sent * frameUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM) else {
                            val buf = codec.getInputBuffer(i)!!
                            buf.clear()
                            val n = minOf(buf.remaining(), data.size)
                            buf.put(data, 0, n)
                            codec.queueInputBuffer(i, 0, n, sent * frameUs, 0)
                        }
                        sent++
                    }
                }
                val o = codec.dequeueOutputBuffer(info, 10_000)
                if (o == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) { track = muxer.addTrack(codec.outputFormat); muxer.start() } else if (o >= 0) {
                    val buf: ByteBuffer = codec.getOutputBuffer(o)!!
                    if (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG == 0 && info.size > 0 && track >= 0) muxer.writeSampleData(track, buf, info)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) done = true
                    codec.releaseOutputBuffer(o, false)
                }
            }
            assertTrue("encoder did not finish", done)
            muxer.stop()
        } finally {
            runCatching { codec.stop() }
            codec.release()
            runCatching { muxer.release() }
        }
    }

    /** Two seconds of AAC-LC silence, 44.1 kHz mono. */
    private fun audioFile(name: String = "audio.m4a"): File {
        val f = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 44_100, 1)
        f.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
        f.setInteger(MediaFormat.KEY_BIT_RATE, 64_000)
        f.setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 4096)
        val out = File(dir, name)
        // 1024 samples of 16-bit mono per buffer
        encode(f, out, frames = 86, frameBytes = 2048, fill = 0, frameUs = 1024L * 1_000_000 / 44_100)
        return out
    }

    /** Two seconds of grey H.264, 320x240 at 30 fps, a key frame every second. Skips the test when the device has no such encoder. */
    private fun videoFile(name: String = "video.mp4"): File {
        val f = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, 320, 240)
        f.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
        f.setInteger(MediaFormat.KEY_BIT_RATE, 400_000)
        f.setInteger(MediaFormat.KEY_FRAME_RATE, 30)
        f.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        val out = File(dir, name)
        try {
            encode(f, out, frames = 60, frameBytes = 320 * 240 * 3 / 2, fill = 0x80.toByte(), frameUs = 33_333)
        } catch (e: Exception) {
            assumeTrue("no usable H.264 encoder on this device: ${e.message}", false)
        }
        return out
    }

    private fun target(name: String, policy: ExistsPolicy = ExistsPolicy.RENAME) = OutputTarget(File(dir, "out"), name, policy)

    private fun done(r: MediaResult): MediaResult.Done {
        assertTrue("expected Done but was $r", r is MediaResult.Done)
        return r as MediaResult.Done
    }

    @Test
    fun inspectReadsAGeneratedFile() = runBlocking {
        val info = api.inspect(audioFile())
        assertEquals(ContainerFormat.MP4, info.container)
        assertEquals(Codecs.AAC, info.audio.single().codec)
        assertEquals(44_100, info.audio.single().sampleRate)
        assertTrue("duration ${info.durationMs}", info.durationMs!! in 1700..2400)
        assertEquals(ProtectionStatus.NONE_DETECTED, info.protection.status)
    }

    @Test
    fun remuxKeepsTheStreamAndHonoursTheExistsPolicy() = runBlocking {
        val src = audioFile()
        val first = done(api.remux(src, target("copy")))
        assertEquals("copy.m4a", first.file.name)
        assertEquals(OutputContainer.M4A, first.plan.container)
        assertEquals(Codecs.AAC, first.output.audio.single().codec)
        assertEquals(SupportStatus.PARTIALLY_SUPPORTED, first.plan.status)
        assertEquals("copy (1).m4a", done(api.remux(src, target("copy"))).file.name)
        assertTrue(api.remux(src, target("copy", ExistsPolicy.SKIP)) is MediaResult.Skipped)
        assertEquals("copy.m4a", done(api.remux(src, target("copy", ExistsPolicy.OVERWRITE))).file.name)
        assertTrue(File(dir, "out").listFiles()!!.none { it.name.endsWith(".pfpart") })
    }

    @Test
    fun mergeThenExtractAudioAndVideo() = runBlocking {
        val video = videoFile(); val audio = audioFile()
        val merged = done(api.merge(video, audio, target("merged")))
        assertEquals("merged.mp4", merged.file.name)
        assertEquals(Codecs.H264, merged.output.video.single().codec)
        assertEquals(Codecs.AAC, merged.output.audio.single().codec)

        val onlyAudio = done(api.extractAudio(merged.file, target("sound")))
        assertEquals("sound.m4a", onlyAudio.file.name)
        assertTrue(onlyAudio.output.video.isEmpty())
        assertEquals(Codecs.AAC, onlyAudio.output.audio.single().codec)

        val onlyVideo = done(api.extractVideo(merged.file, target("picture")))
        assertTrue(onlyVideo.output.audio.isEmpty())
        assertEquals(Codecs.H264, onlyVideo.output.video.single().codec)
        assertEquals(320, onlyVideo.output.video.single().width)
    }

    @Test
    fun trimCutsOnKeyFramesWithoutReEncoding() = runBlocking {
        val video = videoFile()
        val cut = done(api.trim(video, 1000, 2000, target("clip")))
        assertEquals(Codecs.H264, cut.output.video.single().codec)
        assertTrue("duration ${cut.output.durationMs}", cut.output.durationMs!! in 500..1500)
        assertTrue(cut.engine.contains("sample copy"))
        val refused = api.trim(video, 5000, 1000, target("bad"))
        assertEquals(PlanReason.INVALID_RANGE, (refused as MediaResult.Refused).plan.reason)
    }

    @Test
    fun transcodeRunsOnlyOnAnExplicitRequest() = runBlocking {
        val src = audioFile()
        val unasked = api.transcode(src, target("t"), TranscodeTarget(videoCodec = null), userRequested = false)
        assertEquals(PlanReason.TRANSCODE_NOT_REQUESTED, (unasked as MediaResult.Refused).plan.reason)
        // AAC to AAC on request: already in the target codec, so it is copied
        val asked = done(api.transcode(src, target("t"), TranscodeTarget(videoCodec = null), userRequested = true))
        assertEquals(Codecs.AAC, asked.output.audio.single().codec)
        val noCodec = api.transcode(src, target("x"), TranscodeTarget(videoCodec = null, audioCodec = Codecs.DTS), userRequested = true)
        assertEquals(SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, (noCodec as MediaResult.Refused).plan.status)
    }

    @Test
    fun thumbnailOfAVideo() = runBlocking {
        val bitmap = api.thumbnail(videoFile(), maxSizePx = 128)
        assertNotNull(bitmap)
        assertTrue(bitmap!!.width <= 128 && bitmap.height <= 128)
    }

    private fun box(type: String, vararg parts: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        val size = 8 + parts.sumOf { it.size }
        out.write(byteArrayOf((size ushr 24).toByte(), (size ushr 16).toByte(), (size ushr 8).toByte(), size.toByte()))
        out.write(type.toByteArray(Charsets.ISO_8859_1))
        parts.forEach { out.write(it) }
        return out.toByteArray()
    }

    @Test
    fun protectedFilesAreRefusedByEveryOperation() = runBlocking {
        // A structure-only MP4 that signals Widevine: ftyp + moov(mvhd, pssh). Nothing in it is real content.
        val widevine = byteArrayOf(0xED.toByte(), 0xEF.toByte(), 0x8B.toByte(), 0xA9.toByte(), 0x79, 0xD6.toByte(), 0x4A, 0xCE.toByte(), 0xA3.toByte(), 0xC8.toByte(), 0x27, 0xDC.toByte(), 0xD5.toByte(), 0x1D, 0x21, 0xED.toByte())
        val mvhd = ByteArray(100).also { it[14] = 0x03; it[15] = 0xE8.toByte(); it[18] = 0x03; it[19] = 0xE8.toByte() }
        val file = File(dir, "protected.mp4")
        file.writeBytes(box("ftyp", "isomisom".toByteArray()) + box("moov", box("mvhd", mvhd), box("pssh", ByteArray(4), widevine, ByteArray(4))))
        assertEquals(ProtectionStatus.DRM_SIGNALLED, api.inspect(file).protection.status)
        val results = listOf(
            api.remux(file, target("p")), api.extractAudio(file, target("p")), api.extractVideo(file, target("p")), api.trim(file, 0, 500, target("p")),
            api.transcode(file, target("p"), TranscodeTarget(), userRequested = true), api.merge(file, audioFile(), target("p")),
        )
        for (r in results) {
            assertTrue(r is MediaResult.Refused)
            assertEquals(SupportStatus.PROTECTED_NOT_DOWNLOADABLE, r.plan.status)
        }
        assertEquals(null, api.thumbnail(file))
        assertTrue(File(dir, "out").listFiles().isNullOrEmpty())
    }
}
