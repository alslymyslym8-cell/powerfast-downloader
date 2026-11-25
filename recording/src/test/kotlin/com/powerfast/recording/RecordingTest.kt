package com.powerfast.recording

import com.powerfast.discovery.SupportStatus
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class RecordingTest {
    private class MemorySink : RecordSink {
        val files = LinkedHashMap<String, ByteArrayOutputStream>(); private var cur: ByteArrayOutputStream? = null; var closes = 0
        override fun open(fileName: String) { cur = ByteArrayOutputStream(); files[fileName] = cur!! }
        override fun write(bytes: ByteArray, offset: Int, length: Int) { cur!!.write(bytes, offset, length) }
        override fun close() { closes++ }
    }

    private fun meta(title: String?): ByteArray {
        if (title == null) return byteArrayOf(0)
        val raw = "StreamTitle='$title';StreamUrl='';".toByteArray(Charsets.UTF_8)
        val blocks = (raw.size + 15) / 16
        return byteArrayOf(blocks.toByte()) + raw.copyOf(blocks * 16)
    }

    /** Audio bytes are 1..n so the test can see that no metadata byte leaked into the recording. */
    private fun icyStream(metaInt: Int, titles: List<String?>): Pair<ByteArray, ByteArray> {
        val out = ByteArrayOutputStream(); val audio = ByteArrayOutputStream()
        var b = 0
        for (t in titles) { val chunk = ByteArray(metaInt) { ((b++ % 250) + 1).toByte() }; out.write(chunk); audio.write(chunk); out.write(meta(t)) }
        return out.toByteArray() to audio.toByteArray()
    }

    @Test
    fun liveProtocolsAreRecordWorkflowsWithHonestStatuses() {
        val ice = LiveDetector.assess("https://radio.example.org/live", mapOf("icy-name" to "R", "Content-Type" to "audio/mpeg"))
        assertEquals(Workflow.RECORD, ice.workflow); assertEquals(SupportStatus.PARTIALLY_SUPPORTED, ice.status)
        assertEquals(LiveProtocol.ICECAST, LiveDetector.assess("http://r.example.org:8000/s", mapOf("Content-Type" to "audio/aacp")).protocol)
        assertEquals(Workflow.DOWNLOAD, LiveDetector.assess("https://files.example.org/a.mp3", mapOf("Content-Type" to "audio/mpeg", "Content-Length" to "123")).workflow)
        assertEquals(SupportStatus.ANALYSIS_ONLY, LiveDetector.assess("rtsp://cam.example.org/stream").status)
        assertEquals(SupportStatus.DETECTION_ONLY, LiveDetector.assess("rtmp://live.example.org/app/key").status)
        val enc = LiveDetector.assess("rtmpe://live.example.org/app")
        assertEquals(Workflow.REFUSE, enc.workflow); assertEquals(SupportStatus.PROTECTED_NOT_DOWNLOADABLE, enc.status)
        assertTrue(listOf("rtsp://a.example.org/x", "rtmp://a.example.org/x", "srt://a.example.org:9000", "udp://239.0.0.1:1234", "mms://a.example.org/x").none { LiveDetector.assess(it).status.isWorking })
    }

    @Test
    fun icyMetadataIsStrippedAndTitlesCollected() {
        val (stream, audio) = icyStream(100, listOf("Artist - One", null, "Artist - Two", null))
        val info = IcyInfo.of(mapOf("icy-metaint" to "100", "Content-Type" to "audio/mpeg", "icy-name" to "Radio", "icy-br" to "128"))
        val sink = MemorySink()
        val r = IcyRecorder(info, RecordLimits(60, 1 shl 20)).record(ByteArrayInputStream(stream), sink, "Radio")
        assertEquals(StopReason.STREAM_ENDED, r.reason)
        assertEquals(listOf("Radio.mp3"), r.files); assertEquals(listOf("Artist - One", "Artist - Two"), r.titles)
        assertArrayEquals(audio, sink.files.getValue("Radio.mp3").toByteArray())
        assertEquals(1, sink.closes); assertEquals(128, info.bitrateKbps)
    }

    @Test
    fun splitOnTitleStartsNewFilesWithSafeNames() {
        val (stream, audio) = icyStream(50, listOf("A/B: One", null, "Two?", "Two?", "../Three"))
        val sink = MemorySink()
        val r = IcyRecorder(IcyInfo(null, null, null, 50, "audio/aacp"), RecordLimits(60, 1 shl 20, splitOnTitle = true)).record(ByteArrayInputStream(stream), sink, "My:Station")
        assertEquals(listOf("My_Station - 001.aac", "My_Station - 002 - Two_.aac", "My_Station - 003 - _Three.aac"), r.files)
        assertArrayEquals(audio, sink.files.values.fold(ByteArray(0)) { acc, o -> acc + o.toByteArray() })
        assertTrue(r.files.none { it.contains('/') || it.contains("..") })
        assertEquals(3, sink.closes)
        assertEquals(listOf("A/B: One", "Two?", "../Three"), r.titles)
    }

    @Test
    fun recordingsAlwaysStopAtTheirLimits() {
        val endless = object : java.io.InputStream() { override fun read(): Int = 7; override fun read(b: ByteArray, off: Int, len: Int): Int { java.util.Arrays.fill(b, off, off + len, 7); return len } }
        val info = IcyInfo(null, null, null, null, "audio/mpeg")
        val bySize = IcyRecorder(info, RecordLimits(3600, 50_000)).record(endless, MemorySink(), "x")
        assertEquals(StopReason.SIZE_LIMIT, bySize.reason); assertEquals(50_000L, bySize.bytes)
        var now = 0L
        val byTime = IcyRecorder(info, RecordLimits(10, Long.MAX_VALUE), clock = { now.also { now += 1000 } }).record(endless, MemorySink(), "x")
        assertEquals(StopReason.DURATION_LIMIT, byTime.reason)
        var calls = 0
        assertEquals(StopReason.CANCELLED, IcyRecorder(info, RecordLimits(10, Long.MAX_VALUE), cancelled = { ++calls > 3 }).record(endless, MemorySink(), "x").reason)
        assertThrows(IllegalArgumentException::class.java) { RecordLimits(0, 10) }
        assertThrows(IllegalArgumentException::class.java) { RecordLimits(49 * 3600L, 10) }
    }

    @Test
    fun titleParsingHandlesArabicLatin1AndEmptyBlocks() {
        assertEquals("فيروز - نسم علينا", IcyRecorder.parseTitle("StreamTitle='فيروز - نسم علينا';".toByteArray(Charsets.UTF_8) + ByteArray(5)))
        assertEquals("Beyoncé", IcyRecorder.parseTitle("StreamTitle='Beyoncé';".toByteArray(Charsets.ISO_8859_1)))
        assertNull(IcyRecorder.parseTitle("StreamTitle='';".toByteArray())); assertNull(IcyRecorder.parseTitle(ByteArray(16)))
    }

    private val sdp = "v=0\r\no=- 1 1 IN IP4 10.0.0.1\r\ns=Cam 1\r\na=control:*\r\na=range:npt=0-\r\nm=video 0 RTP/AVP 96\r\na=rtpmap:96 H264/90000\r\na=control:trackID=0\r\nm=audio 0 RTP/AVP 97\r\na=rtpmap:97 MPEG4-GENERIC/48000/2\r\na=control:rtsp://cam.example.org/s/trackID=1\r\n"

    @Test
    fun sdpIsAnalysedAndEncryptedSessionsAreRefused() {
        val s = Sdp.parse(sdp, "rtsp://cam.example.org/s")
        assertEquals("Cam 1", s.name); assertTrue(s.live); assertFalse(s.encrypted)
        assertEquals(listOf("video" to "H264", "audio" to "MPEG4-GENERIC"), s.media.map { it.type to it.codecs.values.single() })
        assertEquals("rtsp://cam.example.org/s/trackID=0", s.media[0].control); assertEquals("rtsp://cam.example.org/s/trackID=1", s.media[1].control)
        val a = Sdp.assess(s)
        assertEquals(Workflow.RECORD, a.workflow); assertEquals(SupportStatus.ANALYSIS_ONLY, a.status)
        val srtp = Sdp.parse(sdp.replace("RTP/AVP 96", "RTP/SAVP 96"))
        assertEquals(Workflow.REFUSE, Sdp.assess(srtp).workflow)
        assertTrue(Sdp.parse(sdp + "a=crypto:1 AES_CM_128_HMAC_SHA1_80 inline:xxxx\r\n").encrypted)
        assertTrue(Sdp.parse("v=0\r\na=key-mgmt:mikey AQAF\r\nm=video 0 RTP/AVP 96\r\n").encrypted)
        val vod = Sdp.parse(sdp.replace("npt=0-", "npt=0-90.5"))
        assertFalse(vod.live); assertEquals(90.5, vod.rangeSeconds)
        assertEquals(Workflow.REFUSE, Sdp.assess(Sdp.parse("v=0\r\ns=x\r\n")).workflow)
    }

    @Test
    fun rtspRequestsCarryNoCredentialsAndOnlyDescribe() {
        val req = Rtsp.request("DESCRIBE", "rtsp://admin:pw123@cam.example.org:554/s", 2)
        assertTrue(req.startsWith("DESCRIBE rtsp://cam.example.org:554/s RTSP/1.0\r\nCSeq: 2\r\n")); assertFalse(req.contains("pw123")); assertTrue(req.contains("Accept: application/sdp"))
        assertThrows(IllegalArgumentException::class.java) { Rtsp.request("PLAY", "rtsp://cam.example.org/s", 1) }
        assertThrows(IllegalArgumentException::class.java) { Rtsp.request("OPTIONS", "rtsp://cam.example.org/s\r\nX: y", 1) }
        assertThrows(IllegalArgumentException::class.java) { Rtsp.request("OPTIONS", "http://cam.example.org/s", 1) }
        val res = Rtsp.parseResponse("RTSP/1.0 200 OK\r\nCSeq: 2\r\nContent-Type: application/sdp\r\n\r\n$sdp")!!
        assertEquals(200, res.status); assertEquals("application/sdp", res.headers["content-type"]); assertEquals(2, Sdp.parse(res.body).media.size)
        assertEquals(401, Rtsp.parseResponse("RTSP/1.0 401 Unauthorized\r\nWWW-Authenticate: Digest realm=\"x\"\r\n\r\n")!!.status)
        assertNull(Rtsp.parseResponse("HTTP/1.1 200 OK\r\n\r\n"))
    }
}
