package com.powerfast.streams

import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.streams.download.StreamDownloadConfig
import com.powerfast.streams.download.StreamDownloader
import com.powerfast.streams.download.StreamStatus
import com.powerfast.streams.hls.HlsMediaPlaylist
import com.powerfast.streams.hls.HlsParser
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamProtocol
import com.powerfast.streams.model.StreamRefusedException
import com.powerfast.streams.plan.StreamDetector
import com.powerfast.streams.plan.StreamPlan
import com.powerfast.streams.plan.StreamResolver
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/**
 * bug-streams (0.3.0): HLS and DASH end to end — probe, plan, download, join — against self-made playlists and
 * MPDs served by an in-process HTTP server (JDK built-in). Every media byte is synthetic (seeded random), no
 * third-party media. Covers: master HLS with 3 variants + an audio group, a media-only playlist, fMP4 HLS
 * (EXT-X-MAP), DASH SegmentTemplate, DASH SegmentBase (sidx), redirects with relative URIs, query-string URLs
 * (signed links, EXT-X-DEFINE QUERYPARAM / IMPORT), playlists served as text/plain or octet-stream, BYTERANGE,
 * and network errors that must come back with a reason.
 */
@Timeout(value = 120, unit = TimeUnit.SECONDS)
class StreamsEndToEndTest {
    @TempDir lateinit var dir: File

    private val transport = OkHttpTransport(OkHttpClient())
    private val fast = StreamDownloadConfig(parallelSegments = 4, retryBaseMs = 20, retryMaxMs = 50, progressIntervalMs = 10)

    /** In-process server: per-path body + Content-Type, redirects, required query parameters, Range. */
    class Server : AutoCloseable {
        private class Route(val body: ByteArray, val type: String?, val needQuery: String?)

        private val http = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        private val routes = ConcurrentHashMap<String, Route>()
        private val redirects = ConcurrentHashMap<String, String>()

        init {
            http.executor = Executors.newCachedThreadPool()
            http.createContext("/") { ex -> handle(ex) }
            http.start()
        }

        val base: String get() = "http://127.0.0.1:${http.address.port}"
        fun url(path: String) = base + path

        /** [needQuery]: the request must carry this exact query fragment (a "signed link"), else 403. */
        fun put(path: String, body: ByteArray, type: String? = "application/octet-stream", needQuery: String? = null) {
            routes[path] = Route(body, type, needQuery)
        }

        fun put(path: String, text: String, type: String? = "application/vnd.apple.mpegurl", needQuery: String? = null) =
            put(path, text.toByteArray(), type, needQuery)

        /** 302 from [path] to [location] (absolute or relative). */
        fun redirect(path: String, location: String) { redirects[path] = location }

        private fun handle(ex: HttpExchange) {
            try {
                val path = ex.requestURI.rawPath
                redirects[path]?.let {
                    ex.responseHeaders.add("Location", it)
                    ex.sendResponseHeaders(302, -1)
                    return
                }
                val r = routes[path] ?: run { ex.sendResponseHeaders(404, -1); return }
                if (r.needQuery != null && ex.requestURI.rawQuery?.contains(r.needQuery) != true) {
                    ex.sendResponseHeaders(403, -1); return
                }
                r.type?.let { ex.responseHeaders.add("Content-Type", it) }
                val body = r.body
                val range = ex.requestHeaders.getFirst("Range")
                if (range != null && range.startsWith("bytes=")) {
                    val spec = range.removePrefix("bytes=")
                    val start = spec.substringBefore('-').toInt()
                    val end = spec.substringAfter('-').takeIf { it.isNotEmpty() }?.toInt()?.coerceAtMost(body.size - 1) ?: (body.size - 1)
                    ex.responseHeaders.add("Content-Range", "bytes $start-$end/${body.size}")
                    ex.sendResponseHeaders(206, (end - start + 1).toLong())
                    ex.responseBody.write(body, start, end - start + 1)
                } else {
                    ex.sendResponseHeaders(200, body.size.toLong())
                    ex.responseBody.write(body)
                }
            } catch (_: Exception) {
            } finally {
                ex.close()
            }
        }

        override fun close() = http.stop(0)
    }

    private fun bytes(seed: Int, size: Int = 1500 + seed * 13) = Random(seed).nextBytes(size)

    /** A VOD media playlist of [n] parts at [dir]; returns the joined bytes. */
    private fun mediaPlaylist(
        s: Server,
        dir: String,
        n: Int,
        seed: Int,
        ext: String = "ts",
        type: String? = "application/vnd.apple.mpegurl",
        query: String? = null,
        init: ByteArray? = null,
    ): ByteArray {
        val sb = StringBuilder("#EXTM3U\n#EXT-X-VERSION:7\n#EXT-X-TARGETDURATION:4\n#EXT-X-PLAYLIST-TYPE:VOD\n")
        val all = ByteArrayOutputStream()
        if (init != null) {
            sb.append("#EXT-X-MAP:URI=\"init.mp4\"\n")
            s.put("$dir/init.mp4", init)
            all.write(init)
        }
        for (i in 0 until n) {
            val b = bytes(seed * 100 + i)
            sb.append("#EXTINF:4.0,\nseg$i.$ext").append(if (query != null) "?$query" else "").append('\n')
            s.put("$dir/seg$i.$ext", b, needQuery = query)
            all.write(b)
        }
        sb.append("#EXT-X-ENDLIST\n")
        s.put("$dir/index.m3u8", sb.toString(), type, needQuery = query)
        return all.toByteArray()
    }

    private fun download(plan: StreamPlan, name: String): List<File> {
        val res = StreamDownloader(plan, transport, File(dir, name), config = fast).run()
        assertEquals(StreamStatus.COMPLETE, res.status, res.message)
        return res.trackFiles
    }

    private fun resolver() = StreamResolver(transport)

    // ------------------------------------------------------------------ HLS

    @Test
    fun masterWithThreeVariantsAndAudioGroup() {
        Server().use { s ->
            val v = listOf(
                mediaPlaylist(s, "/m/v360", 3, 1),
                mediaPlaylist(s, "/m/v720", 3, 2),
                mediaPlaylist(s, "/m/v1080", 3, 3),
            )
            val en = mediaPlaylist(s, "/m/a-en", 3, 4, ext = "aac")
            mediaPlaylist(s, "/m/a-ar", 3, 5, ext = "aac")
            s.put(
                "/m/master.m3u8",
                """
                #EXTM3U
                #EXT-X-VERSION:4
                #EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="aud",NAME="English",LANGUAGE="en",DEFAULT=YES,AUTOSELECT=YES,URI="a-en/index.m3u8"
                #EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="aud",NAME="Arabic",LANGUAGE="ar",DEFAULT=NO,AUTOSELECT=YES,URI="a-ar/index.m3u8"
                #EXT-X-STREAM-INF:BANDWIDTH=800000,RESOLUTION=640x360,CODECS="avc1.4d401e,mp4a.40.2",AUDIO="aud"
                v360/index.m3u8
                #EXT-X-STREAM-INF:BANDWIDTH=2500000,RESOLUTION=1280x720,CODECS="avc1.4d401f,mp4a.40.2",AUDIO="aud"
                v720/index.m3u8
                #EXT-X-STREAM-INF:BANDWIDTH=5000000,RESOLUTION=1920x1080,CODECS="avc1.640028,mp4a.40.2",AUDIO="aud"
                v1080/index.m3u8
                """.trimIndent(),
            )
            val r = resolver()
            val m = r.probe(s.url("/m/master.m3u8"))
            assertNull(m.refusal)
            assertEquals(StreamProtocol.HLS, m.protocol)
            assertEquals(listOf(1080, 720, 360), m.variants.map { it.height })
            assertTrue(m.variants.all { it.kind == MediaKind.VIDEO })
            assertEquals(12.0, m.durationSec!!, 1e-9)
            val audio = m.audioFor(m.variants[1])
            assertEquals(listOf("en", "ar"), audio.map { it.language })

            val plan = r.plan(m, m.variants[1], audio.first { it.language == "en" }, emptyList())
            assertEquals(listOf("video", "audio"), plan.tracks.map { it.name })
            assertEquals(Container.ADTS_AAC, plan.tracks[1].container)
            val files = download(plan, "master")
            assertArrayEquals(v[1], files[0].readBytes())
            assertArrayEquals(en, files[1].readBytes())
        }
    }

    @Test
    fun mediaOnlyPlaylist() {
        Server().use { s ->
            val expected = mediaPlaylist(s, "/media", 5, 7)
            val r = resolver()
            val m = r.probe(s.url("/media/index.m3u8"))
            assertNull(m.refusal)
            assertEquals(1, m.variants.size)
            assertEquals(MediaKind.MUXED, m.variants[0].kind)
            val plan = r.plan(m, m.variants[0], null, emptyList())
            assertEquals(Container.MPEG_TS, plan.tracks.single().container)
            assertArrayEquals(expected, download(plan, "media").single().readBytes())
        }
    }

    @Test
    fun fmp4HlsWithInitSection() {
        Server().use { s ->
            val init = bytes(999, 700)
            val expected = mediaPlaylist(s, "/f", 4, 8, ext = "m4s", init = init)
            val r = resolver()
            val m = r.probe(s.url("/f/index.m3u8"))
            val plan = r.plan(m, m.variants[0], null, emptyList())
            val t = plan.tracks.single()
            assertEquals(Container.FMP4, t.container)
            assertEquals(s.url("/f/init.mp4"), t.init!!.url)
            assertArrayEquals(expected, download(plan, "fmp4").single().readBytes())
        }
    }

    @Test
    fun redirectedMasterResolvesRelativeUrisAgainstTheFinalUrl() {
        Server().use { s ->
            // The link is /short/abc; the playlists live in /cdn/vod/x/ and use relative URIs.
            val expected = mediaPlaylist(s, "/cdn/vod/x/lo", 3, 11)
            s.put(
                "/cdn/vod/x/master.m3u8",
                "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=500000,RESOLUTION=320x180\nlo/index.m3u8\n",
            )
            s.redirect("/short/abc", "/cdn/vod/x/master.m3u8")
            val r = resolver()
            val m = r.probe(s.url("/short/abc"))
            assertNull(m.refusal, m.refusal?.message)
            assertEquals(s.url("/short/abc"), m.sourceUrl) // a later re-read follows the redirect again
            assertEquals(s.url("/cdn/vod/x/lo/index.m3u8"), m.variants.single().playlistUrl)
            val plan = r.plan(m, m.variants.single(), null, emptyList())
            assertEquals(s.url("/cdn/vod/x/lo/seg0.ts"), plan.tracks.single().segments[0].url)
            assertArrayEquals(expected, download(plan, "redirect").single().readBytes())
        }
    }

    @Test
    fun redirectedMediaPlaylistAndMpd() {
        Server().use { s ->
            val expected = mediaPlaylist(s, "/real/p", 2, 12)
            s.redirect("/go/p.m3u8", "/real/p/index.m3u8")
            val r = resolver()
            val m = r.probe(s.url("/go/p.m3u8"))
            val plan = r.plan(m, m.variants[0], null, emptyList())
            assertEquals(s.url("/real/p/seg1.ts"), plan.tracks.single().segments[1].url)
            assertArrayEquals(expected, download(plan, "redir-media").single().readBytes())

            dashTemplate(s, "/dash/real")
            s.redirect("/go/d.mpd", "/dash/real/manifest.mpd")
            val d = r.probe(s.url("/go/d.mpd"))
            val dp = r.plan(d, d.variants[0], d.audio.firstOrNull(), emptyList())
            assertTrue(dp.tracks[0].segments[0].url.startsWith(s.url("/dash/real/")), dp.tracks[0].segments[0].url)
        }
    }

    @Test
    fun queryStringSignedLinksAndQueryParamDefine() {
        Server().use { s ->
            val q = "token=abc123&exp=99"
            val expected = mediaPlaylist(s, "/sig/lo", 3, 13, query = q)
            s.put("/sig/master.m3u8", "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1,RESOLUTION=320x180\nlo/index.m3u8?$q\n", needQuery = q)
            val r = resolver()
            val m = r.probe(s.url("/sig/master.m3u8?$q"))
            assertNull(m.refusal, m.refusal?.message)
            val plan = r.plan(m, m.variants.single(), null, emptyList())
            assertArrayEquals(expected, download(plan, "signed").single().readBytes())

            // EXT-X-DEFINE QUERYPARAM: the token comes from the playlist URL's own query.
            val seg = bytes(77)
            s.put("/qp/s0.ts", seg, needQuery = "t=zz9")
            s.put(
                "/qp/index.m3u8",
                "#EXTM3U\n#EXT-X-VERSION:11\n#EXT-X-DEFINE:QUERYPARAM=\"t\"\n#EXT-X-TARGETDURATION:4\n#EXTINF:4,\ns0.ts?t={\$t}\n#EXT-X-ENDLIST\n",
                needQuery = "t=zz9",
            )
            val m2 = r.probe(s.url("/qp/index.m3u8?t=zz9"))
            val p2 = r.plan(m2, m2.variants.single(), null, emptyList())
            assertEquals(s.url("/qp/s0.ts?t=zz9"), p2.tracks.single().segments.single().url)
            assertArrayEquals(seg, download(p2, "qp").single().readBytes())
        }
    }

    @Test
    fun importDefineFromTheMaster() {
        Server().use { s ->
            val seg = bytes(55)
            s.put("/imp/v/a.ts", seg)
            s.put("/imp/v/index.m3u8", "#EXTM3U\n#EXT-X-DEFINE:IMPORT=\"dir\"\n#EXT-X-TARGETDURATION:4\n#EXTINF:4,\n{\$dir}/a.ts\n#EXT-X-ENDLIST\n")
            s.put("/imp/master.m3u8", "#EXTM3U\n#EXT-X-DEFINE:NAME=\"dir\",VALUE=\"v\"\n#EXT-X-STREAM-INF:BANDWIDTH=1\n{\$dir}/index.m3u8\n")
            val r = resolver()
            val m = r.probe(s.url("/imp/master.m3u8"))
            assertNull(m.refusal, m.refusal?.message)
            val plan = r.plan(m, m.variants.single(), null, emptyList())
            assertEquals(s.url("/imp/v/v/a.ts"), plan.tracks.single().segments.single().url)
        }
    }

    @Test
    fun playlistsServedAsTextPlainOrOctetStream() {
        Server().use { s ->
            val expected = mediaPlaylist(s, "/tp", 2, 14, type = "text/plain; charset=utf-8")
            val r = resolver()
            val m = r.probe(s.url("/tp/index.m3u8"))
            assertNull(m.refusal)
            assertArrayEquals(expected, download(r.plan(m, m.variants[0], null, emptyList()), "tp").single().readBytes())

            // No extension and a generic type: detected by the #EXTM3U signature alone.
            s.put("/api/stream", "#EXTM3U\n#EXT-X-TARGETDURATION:4\n#EXTINF:4,\n/tp/seg0.ts\n#EXT-X-ENDLIST\n", type = "application/octet-stream")
            val m2 = r.probe(s.url("/api/stream"))
            assertEquals(StreamProtocol.HLS, m2.protocol)
            assertNull(m2.refusal)

            dashTemplate(s, "/dx", type = "text/xml")
            val d = r.probe(s.url("/dx/manifest.mpd"))
            assertEquals(StreamProtocol.DASH, d.protocol)
            assertNull(d.refusal)
        }
    }

    @Test
    fun byteRangeWithoutOffsetOnTheFirstPart() {
        Server().use { s ->
            val whole = bytes(31, 3000)
            s.put("/br/all.ts", whole)
            s.put(
                "/br/index.m3u8",
                "#EXTM3U\n#EXT-X-VERSION:4\n#EXT-X-TARGETDURATION:4\n#EXTINF:4,\n#EXT-X-BYTERANGE:1000\nall.ts\n#EXTINF:4,\n#EXT-X-BYTERANGE:2000\nall.ts\n#EXT-X-ENDLIST\n",
            )
            val r = resolver()
            val m = r.probe(s.url("/br/index.m3u8"))
            val plan = r.plan(m, m.variants[0], null, emptyList())
            assertEquals(listOf(0L, 1000L), plan.tracks.single().segments.map { it.range!!.offset })
            assertArrayEquals(whole, download(plan, "br").single().readBytes())
        }
    }

    // ------------------------------------------------------------------ DASH

    /** Video (2 representations, $Number%05d$) + audio SegmentTemplate MPD at [dir]; returns video-hi and audio bytes. */
    private fun dashTemplate(s: Server, dir: String, type: String = "application/dash+xml"): Pair<ByteArray, ByteArray> {
        val vid = ByteArrayOutputStream()
        val aud = ByteArrayOutputStream()
        for (rep in listOf("v1", "v2", "a1")) {
            val init = bytes(rep.hashCode() and 0xff, 300)
            s.put("$dir/$rep/init.mp4", init)
            if (rep == "v2") vid.write(init)
            if (rep == "a1") aud.write(init)
            for (n in 1..5) {
                val b = bytes((rep.hashCode() and 0xff) * 10 + n)
                s.put("$dir/$rep/seg-${"%05d".format(n)}.m4s", b)
                if (rep == "v2") vid.write(b)
                if (rep == "a1") aud.write(b)
            }
        }
        val d = "$"
        s.put(
            "$dir/manifest.mpd",
            """
            <?xml version="1.0" encoding="UTF-8"?>
            <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT10S" profiles="urn:mpeg:dash:profile:isoff-live:2011">
              <Period>
                <AdaptationSet contentType="video" mimeType="video/mp4">
                  <SegmentTemplate timescale="1000" duration="2000" startNumber="1" initialization="${d}RepresentationID$d/init.mp4" media="${d}RepresentationID$d/seg-${d}Number%05d$d.m4s"/>
                  <Representation id="v1" bandwidth="500000" width="640" height="360" codecs="avc1.4d401e"/>
                  <Representation id="v2" bandwidth="2000000" width="1280" height="720" codecs="avc1.4d401f"/>
                </AdaptationSet>
                <AdaptationSet contentType="audio" mimeType="audio/mp4" lang="en">
                  <Role schemeIdUri="urn:mpeg:dash:role:2011" value="main"/>
                  <SegmentTemplate timescale="1000" duration="2000" startNumber="1" initialization="${d}RepresentationID$d/init.mp4" media="${d}RepresentationID$d/seg-${d}Number%05d$d.m4s"/>
                  <Representation id="a1" bandwidth="128000" codecs="mp4a.40.2"/>
                </AdaptationSet>
              </Period>
            </MPD>
            """.trimIndent(),
            type,
        )
        return vid.toByteArray() to aud.toByteArray()
    }

    @Test
    fun dashSegmentTemplate() {
        Server().use { s ->
            val (video, audio) = dashTemplate(s, "/dt")
            val r = resolver()
            val m = r.probe(s.url("/dt/manifest.mpd"))
            assertNull(m.refusal, m.refusal?.message)
            assertEquals(StreamProtocol.DASH, m.protocol)
            assertEquals(listOf(720, 360), m.variants.map { it.height })
            assertEquals(1, m.audio.size)
            val plan = r.plan(m, m.variants[0], m.audio[0], emptyList())
            assertEquals(5, plan.tracks[0].segments.size)
            assertEquals(s.url("/dt/v2/seg-00001.m4s"), plan.tracks[0].segments[0].url)
            val files = download(plan, "dt")
            assertArrayEquals(video, files[0].readBytes())
            assertArrayEquals(audio, files[1].readBytes())
        }
    }

    /** A synthetic ISO-BMFF-shaped file: [init][sidx][media parts]. Only the sidx box is real structure. */
    private fun segmentBaseFile(parts: List<ByteArray>, initSize: Int): Triple<ByteArray, Int, Int> {
        val sidx = ByteArrayOutputStream()
        fun u32(v: Long) { sidx.write(byteArrayOf((v ushr 24).toByte(), (v ushr 16).toByte(), (v ushr 8).toByte(), v.toByte())) }
        fun u16(v: Int) { sidx.write(byteArrayOf((v ushr 8).toByte(), v.toByte())) }
        val size = 8 + 4 + 4 + 4 + 4 + 4 + 2 + 2 + parts.size * 12
        u32(size.toLong()); sidx.write("sidx".toByteArray())
        u32(0) // version 0, flags 0
        u32(1) // reference_ID
        u32(1000) // timescale
        u32(0) // earliest_presentation_time
        u32(0) // first_offset: media starts right after the sidx box
        u16(0); u16(parts.size)
        parts.forEach { p -> u32(p.size.toLong()); u32(2000); u32(0x90000000L) }
        val out = ByteArrayOutputStream()
        out.write(bytes(4242, initSize))
        out.write(sidx.toByteArray())
        parts.forEach { out.write(it) }
        return Triple(out.toByteArray(), initSize, size)
    }

    @Test
    fun dashSegmentBaseWithSidx() {
        Server().use { s ->
            val parts = (1..4).map { bytes(500 + it, 800 + it * 10) }
            val (file, initSize, sidxSize) = segmentBaseFile(parts, 400)
            s.put("/sb/media/video.mp4", file)
            s.put(
                "/sb/manifest.mpd",
                """
                <MPD xmlns="urn:mpeg:dash:schema:mpd:2011" type="static" mediaPresentationDuration="PT8S">
                  <Period>
                    <AdaptationSet mimeType="video/mp4">
                      <Representation id="v" bandwidth="1000000" width="640" height="360" codecs="avc1.4d401e">
                        <BaseURL>media/video.mp4</BaseURL>
                        <SegmentBase indexRange="$initSize-${initSize + sidxSize - 1}"><Initialization range="0-${initSize - 1}"/></SegmentBase>
                      </Representation>
                    </AdaptationSet>
                  </Period>
                </MPD>
                """.trimIndent(),
                "application/dash+xml",
            )
            val r = resolver()
            val m = r.probe(s.url("/sb/manifest.mpd"))
            assertNull(m.refusal, m.refusal?.message)
            val plan = r.plan(m, m.variants.single(), null, emptyList())
            val t = plan.tracks.single()
            assertEquals(4, t.segments.size)
            assertEquals(8.0, t.durationSec, 1e-9)
            assertEquals((initSize + sidxSize).toLong(), t.segments[0].range!!.offset)
            // The init part covers init + sidx (everything before the first media part): the joined file equals the original.
            assertArrayEquals(file, download(plan, "sb").single().readBytes())
        }
    }

    // ------------------------------------------------------------------ errors come back with a reason

    @Test
    fun networkErrorIsReportedWithAReasonNotAsMalformed() {
        val port = ServerSocket(0).use { it.localPort } // nothing listens here any more
        val e = assertThrows<StreamRefusedException> { resolver().probe("http://127.0.0.1:$port/x.m3u8") }
        assertEquals(RefusalReason.NETWORK, e.reason)
        assertTrue(e.message!!.startsWith("network:"), e.message)
    }

    @Test
    fun httpStatusesAndNonStreamsHaveTheirReasons() {
        Server().use { s ->
            val r = resolver()
            assertEquals(RefusalReason.LINK_EXPIRED, assertThrows<StreamRefusedException> { r.probe(s.url("/missing.m3u8")) }.reason)
            s.put("/sig2/index.m3u8", "#EXTM3U\n", needQuery = "k=1")
            assertEquals(RefusalReason.LINK_EXPIRED, assertThrows<StreamRefusedException> { r.probe(s.url("/sig2/index.m3u8")) }.reason)
            s.put("/page.html", "<html><body>hi</body></html>", "text/html")
            assertEquals(RefusalReason.NOT_A_STREAM, assertThrows<StreamRefusedException> { r.probe(s.url("/page.html")) }.reason)
        }
    }

    @Test
    fun masterFallsBackToTheNextVariantWhenTheFirstCannotBeRead() {
        Server().use { s ->
            mediaPlaylist(s, "/fb/b", 2, 21)
            s.put("/fb/master.m3u8", "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=2,RESOLUTION=640x360\na/index.m3u8\n#EXT-X-STREAM-INF:BANDWIDTH=1,RESOLUTION=320x180\nb/index.m3u8\n")
            val m = resolver().probe(s.url("/fb/master.m3u8"))
            assertEquals(2, m.variants.size)
            assertEquals(8.0, m.durationSec!!, 1e-9)
        }
    }

    @Test
    fun detectorAndParserIgnoreBomAndXmlDeclaration() {
        assertNotNull(StreamDetector.detect("﻿#EXTM3U\n#EXT-X-ENDLIST\n"))
        assertNotNull(StreamDetector.detect("<?xml version=\"1.0\"?>\n<!-- c -->\n<MPD xmlns=\"urn:mpeg:dash:schema:mpd:2011\">"))
        val pl = HlsParser.parse("﻿#EXTM3U\n#EXTINF:2,\na.ts\n#EXT-X-ENDLIST\n", "https://h.test/p/i.m3u8") as HlsMediaPlaylist
        assertEquals("https://h.test/p/a.ts", pl.segments.single().uri)
    }
}
