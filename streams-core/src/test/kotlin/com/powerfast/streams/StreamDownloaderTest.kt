package com.powerfast.streams

import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.streams.download.SegmentJournal
import com.powerfast.streams.download.StreamDownloadConfig
import com.powerfast.streams.download.StreamDownloadListener
import com.powerfast.streams.download.StreamDownloader
import com.powerfast.streams.download.StreamFailure
import com.powerfast.streams.download.StreamProgress
import com.powerfast.streams.download.StreamStatus
import com.powerfast.streams.job.StreamFinisher
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.StreamProtocol
import com.powerfast.streams.plan.OutputAction
import com.powerfast.streams.plan.OutputFormat
import com.powerfast.streams.plan.StreamResolver
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlin.random.Random

@Timeout(value = 120, unit = TimeUnit.SECONDS)
class StreamDownloaderTest {
    @TempDir lateinit var dir: File

    private val transport = OkHttpTransport(OkHttpClient())
    private val fast = StreamDownloadConfig(parallelSegments = 4, retryBaseMs = 20, retryMaxMs = 50, progressIntervalMs = 10)

    /** Own synthetic bytes standing in for TS packets (no third-party media). */
    private fun seg(i: Int, size: Int = 3000 + i * 17) = Random(i).nextBytes(size)

    private fun hlsVod(s: TestHttpServer, n: Int, prefix: String = "/v"): ByteArray {
        val sb = StringBuilder("#EXTM3U\n#EXT-X-VERSION:3\n#EXT-X-TARGETDURATION:4\n#EXT-X-PLAYLIST-TYPE:VOD\n")
        val all = ByteArrayOutputStream()
        for (i in 0 until n) {
            sb.append("#EXTINF:4.0,\nseg$i.ts\n")
            s.put("$prefix/seg$i.ts", seg(i))
            all.write(seg(i))
        }
        sb.append("#EXT-X-ENDLIST\n")
        s.put("$prefix/index.m3u8", sb.toString())
        return all.toByteArray()
    }

    @Test
    fun hlsTsSegmentsJoinedInOrderAndKeptAsTsWithoutAMuxer() {
        TestHttpServer().use { s ->
            val expected = hlsVod(s, 12)
            val r = StreamResolver(transport)
            val m = r.probe(s.url("/v/index.m3u8"))
            assertEquals(StreamProtocol.HLS, m.protocol)
            assertEquals(48.0, m.durationSec!!, 1e-9)
            val plan = r.plan(m, m.variants[0], null, emptyList())
            val progress = ArrayList<StreamProgress>()
            val d = StreamDownloader(plan, transport, File(dir, "w"), config = fast, listener = object : StreamDownloadListener {
                override fun onProgress(p: StreamProgress) { synchronized(progress) { progress += p } }
            })
            val res = d.run()
            assertEquals(StreamStatus.COMPLETE, res.status, res.message)
            assertArrayEquals(expected, res.trackFiles[0].readBytes())
            assertEquals(12, progress.last().partsDone)
            assertEquals(12, progress.last().partsTotal)
            // On the JVM there is no muxer: the planned TS → MP4 remux falls back to TS (FR-143 B-0366).
            val out = StreamFinisher().finish(plan, res.trackFiles, File(dir, "out"), "My: clip?")
            assertEquals(OutputAction.REMUX, out.decision.action)
            assertTrue(out.fellBack)
            assertEquals("My_ clip_.ts", out.files.single().name)
            assertArrayEquals(expected, out.files.single().readBytes())
        }
    }

    @Test
    fun transientErrorsRetriedAndMissingPartFailsNotSkipped() {
        TestHttpServer().use { s ->
            val expected = hlsVod(s, 6)
            s.failFirst("/v/seg2.ts", 2)
            val r = StreamResolver(transport)
            val m = r.probe(s.url("/v/index.m3u8"))
            val plan = r.plan(m, m.variants[0], null, emptyList())
            val ok = StreamDownloader(plan, transport, File(dir, "a"), config = fast).run()
            assertEquals(StreamStatus.COMPLETE, ok.status, ok.message)
            assertArrayEquals(expected, ok.trackFiles[0].readBytes())
            assertEquals(3, s.hitCount("/v/seg2.ts"))

            s.status("/v/seg4.ts", 503)
            val bad = StreamDownloader(plan, transport, File(dir, "b"), config = fast.copy(maxRetriesPerSegment = 2)).run()
            assertEquals(StreamStatus.FAILED, bad.status)
            assertEquals(StreamFailure.NETWORK, bad.failure)
            assertTrue(bad.message!!.contains("part 4"), bad.message)
            s.status("/v/seg4.ts", 404)
            val gone = StreamDownloader(plan, transport, File(dir, "c"), config = fast).run()
            assertEquals(StreamFailure.HTTP, gone.failure)
        }
    }

    @Test
    fun pauseThenResumeFetchesOnlyMissingParts() {
        TestHttpServer().use { s ->
            val n = 30
            val expected = hlsVod(s, n)
            s.delayMs = 40
            val r = StreamResolver(transport)
            val m = r.probe(s.url("/v/index.m3u8"))
            val plan = r.plan(m, m.variants[0], null, emptyList())
            val work = File(dir, "w")
            val first = StreamDownloader(plan, transport, work, config = fast)
            val seen = AtomicInteger()
            val t = Thread { Thread.sleep(120); first.pause() }
            t.start()
            val r1 = first.run()
            t.join()
            assertEquals(StreamStatus.PAUSED, r1.status)
            val fetched1 = r1.partsFetched
            assertTrue(fetched1 in 1 until n, "paused part-way: $fetched1")

            // The journal survives; a new downloader (as after a process restart) continues.
            val hitsBefore = (0 until n).sumOf { s.hitCount("/v/seg$it.ts") }
            val r2 = StreamDownloader(plan, transport, work, config = fast, listener = object : StreamDownloadListener {
                override fun onEvent(message: String) { seen.incrementAndGet() }
            }).run()
            assertEquals(StreamStatus.COMPLETE, r2.status, r2.message)
            assertArrayEquals(expected, r2.trackFiles[0].readBytes())
            val hitsAfter = (0 until n).sumOf { s.hitCount("/v/seg$it.ts") }
            // Only the parts the first run did not finish were fetched again (a cancelled in-flight part may repeat).
            assertTrue(hitsAfter - hitsBefore <= n - fetched1 + fast.parallel, "refetched ${hitsAfter - hitsBefore} with $fetched1 already done")
            assertEquals(r2.partsFetched, hitsAfter - hitsBefore)
        }
    }

    @Test
    fun resumeAfterCrashWithTornJournalAndDamagedLoosePart() {
        TestHttpServer().use { s ->
            val n = 8
            val expected = hlsVod(s, n)
            val r = StreamResolver(transport)
            val m = r.probe(s.url("/v/index.m3u8"))
            val plan = r.plan(m, m.variants[0], null, emptyList())
            val work = File(dir, "w")
            // Simulate the state a killed process leaves: parts 0-2 joined, part 5 loose but damaged, part 6 loose and fine.
            File(work, "parts").mkdirs()
            val j = SegmentJournal.open(File(work, "journal"), plan.fingerprint())
            val track = File(work, "track0.ts")
            val head = (0..2).map { seg(it) }.reduce { a, b -> a + b }
            track.writeBytes(head + ByteArray(999)) // garbage past the journalled length is cut off
            j.recordAppended(0, 2, head.size.toLong())
            File(work, "parts/t0_5.part").writeBytes(seg(5).copyOf(10))
            j.recordDownloaded(0, 5, seg(5).size.toLong(), 1234)
            val crc6 = java.util.zip.CRC32().apply { update(seg(6)) }.value
            File(work, "parts/t0_6.part").writeBytes(seg(6))
            j.recordDownloaded(0, 6, seg(6).size.toLong(), crc6)
            File(work, "journal").appendText("D 0 7 12") // torn line without newline
            val res = StreamDownloader(plan, transport, work, config = fast).run()
            assertEquals(StreamStatus.COMPLETE, res.status, res.message)
            assertArrayEquals(expected, res.trackFiles[0].readBytes())
            for (i in 0..2) assertEquals(0, s.hitCount("/v/seg$i.ts"), "joined part $i must not be fetched again")
            assertEquals(0, s.hitCount("/v/seg6.ts"))
            assertEquals(1, s.hitCount("/v/seg5.ts"))
            assertEquals(4, res.partsFetched) // 3, 4, 5, 7
        }
    }

    @Test
    fun clearKeyAes128DecryptsWithKeyFromPlaylistKeyUri() {
        TestHttpServer().use { s ->
            val key = ByteArray(16) { (it * 7 + 3).toByte() }
            s.put("/k/key.bin", key)
            val sb = StringBuilder("#EXTM3U\n#EXT-X-TARGETDURATION:4\n#EXT-X-MEDIA-SEQUENCE:9\n#EXT-X-KEY:METHOD=AES-128,URI=\"/k/key.bin\"\n")
            val plain = ByteArrayOutputStream()
            for (i in 0 until 4) {
                val iv = ByteArray(16).also { it[15] = (9 + i).toByte() }
                val c = Cipher.getInstance("AES/CBC/PKCS5Padding").apply { init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(iv)) }
                s.put("/e/s$i.ts", c.doFinal(seg(i)))
                plain.write(seg(i))
                sb.append("#EXTINF:4,\ns$i.ts\n")
            }
            sb.append("#EXT-X-ENDLIST\n")
            s.put("/e/index.m3u8", sb.toString())
            val r = StreamResolver(transport)
            val m = r.probe(s.url("/e/index.m3u8"))
            val plan = r.plan(m, m.variants[0], null, emptyList())
            val res = StreamDownloader(plan, transport, File(dir, "w"), config = fast).run()
            assertEquals(StreamStatus.COMPLETE, res.status, res.message)
            assertArrayEquals(plain.toByteArray(), res.trackFiles[0].readBytes())
            assertEquals(1, s.hitCount("/k/key.bin")) // cached in memory; never written to disk
            assertTrue(File(dir, "w").walk().none { f -> f.isFile && f.readBytes().contentEquals(key) })

            s.status("/k/key.bin", 403)
            val denied = StreamDownloader(plan, transport, File(dir, "w2"), config = fast).run()
            assertEquals(StreamFailure.AUTHENTICATION_REQUIRED, denied.failure)
        }
    }

    @Test
    fun dashSeparateVideoAudioAndSegmentBaseSidx() {
        TestHttpServer().use { s ->
            // Video: SegmentTemplate with init + 3 parts. Audio: one file with a sidx (SegmentBase indexRange).
            s.put("/d/v/init.mp4", box("ftyp", ByteArray(8)) + box("moov", box("mvhd", ByteArray(20))))
            for (i in 1..3) s.put("/d/v/$i.m4s", seg(i))
            val audioInit = box("ftyp", ByteArray(8)) + box("moov", box("mvhd", ByteArray(20)))
            val a1 = seg(10, 4000); val a2 = seg(11, 5000)
            val sidx = sidx(listOf(a1.size, a2.size))
            val audioFile = audioInit + sidx + a1 + a2
            s.put("/d/a.mp4", audioFile)
            val idxStart = audioInit.size; val idxEnd = audioInit.size + sidx.size - 1
            val mpd = """
                <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT6S">
                 <Period>
                  <AdaptationSet mimeType="video/mp4" codecs="avc1.64001f">
                   <SegmentTemplate timescale="1" duration="2" startNumber="1" initialization="v/init.mp4" media="v/${'$'}Number${'$'}.m4s"/>
                   <Representation id="v1" bandwidth="1000000" height="720" width="1280"/>
                  </AdaptationSet>
                  <AdaptationSet mimeType="audio/mp4" lang="ar" codecs="mp4a.40.2">
                   <Representation id="a1" bandwidth="128000"><BaseURL>a.mp4</BaseURL>
                    <SegmentBase indexRange="$idxStart-$idxEnd"><Initialization range="0-${audioInit.size - 1}"/></SegmentBase>
                   </Representation>
                  </AdaptationSet>
                 </Period>
                </MPD>
            """.trimIndent()
            s.put("/d/m.mpd", mpd)
            val r = StreamResolver(transport)
            val m = r.probe(s.url("/d/m.mpd"))
            assertEquals(1, m.variants.size)
            assertEquals(MediaKind.VIDEO, m.variants[0].kind)
            val audio = m.audioFor(m.variants[0]).single()
            assertEquals("ar", audio.language)
            val plan = r.plan(m, m.variants[0], audio, emptyList())
            assertEquals(2, plan.tracks.size)
            assertEquals(2, plan.tracks[1].segments.size)
            val res = StreamDownloader(plan, transport, File(dir, "w"), config = fast).run()
            assertEquals(StreamStatus.COMPLETE, res.status, res.message)
            val v = box("ftyp", ByteArray(8)) + box("moov", box("mvhd", ByteArray(20))) + seg(1) + seg(2) + seg(3)
            assertArrayEquals(v, res.trackFiles[0].readBytes())
            assertArrayEquals(audioFile, res.trackFiles[1].readBytes()) // init+sidx then the referenced ranges = the whole file
            val out = StreamFinisher().finish(plan, res.trackFiles, File(dir, "out"), "clip")
            assertEquals(OutputFormat.MP4, out.decision.format)
            assertEquals(OutputAction.MERGE, out.decision.action)
            assertTrue(out.fellBack) // no muxer on the JVM: kept as two files
            assertEquals(listOf("clip.video.mp4", "clip.audio.m4a"), out.files.map { it.name })
        }
    }

    @Test
    fun drmInInitSegmentStopsTheJob() {
        TestHttpServer().use { s ->
            val wvId = "edef8ba979d64acea3c827dcd51d21ed".chunked(2).map { it.toInt(16).toByte() }.toByteArray()
            s.put("/p/init.mp4", box("ftyp", ByteArray(8)) + box("moov", box("pssh", ByteArray(4) + wvId + ByteArray(4))))
            s.put("/p/1.m4s", seg(1)); s.put("/p/2.m4s", seg(2))
            s.put("/p/index.m3u8", "#EXTM3U\n#EXT-X-TARGETDURATION:2\n#EXT-X-MAP:URI=\"init.mp4\"\n#EXTINF:2,\n1.m4s\n#EXTINF:2,\n2.m4s\n#EXT-X-ENDLIST\n")
            val r = StreamResolver(transport)
            val m = r.probe(s.url("/p/index.m3u8"))
            val res = StreamDownloader(r.plan(m, m.variants[0], null, emptyList()), transport, File(dir, "w"), config = fast.copy(parallelSegments = 1)).run()
            assertEquals(StreamStatus.FAILED, res.status)
            assertEquals(StreamFailure.DRM_PROTECTED, res.failure)
        }
    }

    @Test
    fun hlsSubtitleSideFileJoined() {
        TestHttpServer().use { s ->
            hlsVod(s, 2)
            s.put("/v/master.m3u8", "#EXTM3U\n#EXT-X-MEDIA:TYPE=SUBTITLES,GROUP-ID=\"s\",LANGUAGE=\"ar\",NAME=\"ع\",URI=\"sub.m3u8\"\n#EXT-X-STREAM-INF:BANDWIDTH=1,SUBTITLES=\"s\"\nindex.m3u8\n")
            s.put("/v/sub.m3u8", "#EXTM3U\n#EXT-X-TARGETDURATION:4\n#EXTINF:4,\nc0.vtt\n#EXTINF:4,\nc1.vtt\n#EXT-X-ENDLIST\n")
            s.put("/v/c0.vtt", "WEBVTT\nX-TIMESTAMP-MAP=MPEGTS:0,LOCAL:00:00:00.000\n\n00:00:00.000 --> 00:00:02.000\nمرحبا\n")
            s.put("/v/c1.vtt", "WEBVTT\n\n00:00:04.000 --> 00:00:06.000\nأهلا\n")
            val r = StreamResolver(transport)
            val m = r.probe(s.url("/v/master.m3u8"))
            val sub = m.subtitlesFor(m.variants[0]).single()
            val plan = r.plan(m, m.variants[0], null, listOf(sub))
            val res = StreamDownloader(plan, transport, File(dir, "w"), config = fast).run()
            assertEquals(StreamStatus.COMPLETE, res.status, res.message)
            val out = StreamFinisher().finish(plan, res.trackFiles, File(dir, "out"), "clip")
            val vtt = out.subtitleFiles.single()
            assertEquals("clip.ar.vtt", vtt.name)
            val text = vtt.readText()
            assertEquals(1, Regex("WEBVTT").findAll(text).count())
            assertTrue(text.contains("مرحبا") && text.contains("أهلا"))
        }
    }

    private fun box(type: String, payload: ByteArray): ByteArray {
        val bos = ByteArrayOutputStream()
        DataOutputStream(bos).use { it.writeInt(8 + payload.size); it.writeBytes(type); it.write(payload) }
        return bos.toByteArray()
    }

    private fun sidx(sizes: List<Int>): ByteArray {
        val bos = ByteArrayOutputStream()
        DataOutputStream(bos).use { o ->
            o.writeInt(32 + 12 * sizes.size); o.writeBytes("sidx")
            o.writeInt(0); o.writeInt(1); o.writeInt(1)
            o.writeInt(0); o.writeInt(0)
            o.writeShort(0); o.writeShort(sizes.size)
            sizes.forEach { o.writeInt(it); o.writeInt(3); o.writeInt(0x90000000.toInt()) }
        }
        return bos.toByteArray()
    }
}
