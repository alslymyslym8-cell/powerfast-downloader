package com.powerfast.browser.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** D-105 §6.3 media source correlation and §7.5 classification. */
class CorrelationTest {
    private val page = "https://site.example/watch"
    private fun SnifferStore.net(url: String, mime: String? = null, range: Boolean = false) =
        add(url, mime, page, "Page", DetectionMethod.NETWORK_REQUEST, 1, hasRangeHeader = range)

    @Test
    fun variantsSegmentsAndRenditionsGroupUnderTheMaster() {
        val s = SnifferStore()
        s.net("https://cdn.example/v/master.m3u8")
        s.attachManifest("https://cdn.example/v/master.m3u8", ManifestInspector.inspectHls(
            "#EXTM3U\n#EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID=\"a\",LANGUAGE=\"ar\",NAME=\"العربية\",URI=\"audio/ar.m3u8\"\n" +
                "#EXT-X-MEDIA:TYPE=SUBTITLES,GROUP-ID=\"s\",LANGUAGE=\"en\",NAME=\"English\",URI=\"subs/en.m3u8\"\n" +
                "#EXT-X-STREAM-INF:BANDWIDTH=5000000,RESOLUTION=1920x1080,FRAME-RATE=29.970,AUDIO=\"a\"\n1080/index.m3u8\n")!!)
        s.net("https://cdn.example/v/1080/index.m3u8")
        s.net("https://cdn.example/v/audio/ar.m3u8")
        s.net("https://cdn.example/v/subs/en.m3u8")
        repeat(40) { s.net("https://cdn.example/v/1080/seg$it.ts") }
        s.net("https://cdn.example/v/thumbs/sprite-1.jpg")
        s.net("https://cdn.example/other/unrelated.ts")
        val top = s.topLevel()
        assertEquals(listOf("https://cdn.example/v/master.m3u8"), top.filter { it.kind.isMedia }.map { it.url })
        val kids = s.children("https://cdn.example/v/master.m3u8").associate { it.url.substringAfterLast("/v/") to it.role }
        assertEquals(MediaRole.VARIANT, kids["1080/index.m3u8"])
        assertEquals(MediaRole.AUDIO_TRACK, kids["audio/ar.m3u8"])
        assertEquals(MediaRole.SUBTITLE_TRACK, kids["subs/en.m3u8"])
        // Segments: 40 go to the 1080 playlist (deepest manifest directory), the unrelated one is an orphan.
        assertEquals(40, s.snapshot().single { it.url.endsWith("1080/index.m3u8") }.segmentCount)
        assertEquals(1, s.orphanSegments)
        assertEquals(1, s.badgeCount())
        val sprite = s.snapshot().single { it.url.endsWith("sprite-1.jpg") }
        assertEquals(MediaRole.PREVIEW, sprite.role)
        val master = s.snapshot().single { it.url.endsWith("master.m3u8") }
        assertEquals("ar", master.manifest!!.audioTracks.single().language)
        assertEquals(29.97, master.manifest!!.bestFrameRate!!, 0.001)
    }

    @Test
    fun byteRangeRequestsCollapseIntoOneFile() {
        val s = SnifferStore()
        s.net("https://cdn.example/f/movie.mp4?range=0-65535&sig=1")
        s.net("https://cdn.example/f/movie.mp4?range=65536-131071&sig=1")
        s.net("https://cdn.example/f/movie.mp4?sig=1", range = true)
        val items = s.snapshot()
        assertEquals(1, items.size)
        assertTrue(DetectionMethod.BYTE_RANGE in items.single().methods)
        assertEquals(3, items.single().rangeRequests)
    }

    @Test
    fun binaryRequestsThatAreNotMediaAreIgnored() {
        val s = SnifferStore()
        assertFalse(s.net("https://cdn.example/app.wasm", "application/wasm"))
        assertFalse(s.net("https://cdn.example/data.bin", "application/octet-stream"))
        assertFalse(s.net("https://cdn.example/font.woff2", "font/woff2"))
        assertEquals(0, s.size())
    }

    @Test
    fun encryptedChildMakesMasterProtected() {
        val s = SnifferStore()
        s.net("https://cdn.example/v/master.m3u8")
        s.attachManifest("https://cdn.example/v/master.m3u8", ManifestInspector.inspectHls("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1\nlow/i.m3u8\n")!!)
        s.net("https://cdn.example/v/low/i.m3u8")
        s.attachManifest("https://cdn.example/v/low/i.m3u8", ManifestInspector.inspectHls("#EXTM3U\n#EXT-X-KEY:METHOD=SAMPLE-AES,URI=\"skd://k\"\n#EXTINF:1,\na.ts\n")!!)
        val master = s.snapshot().single { it.url.endsWith("master.m3u8") }
        assertEquals(DrmClass.DRM_PROTECTED, master.drmClass)
        assertFalse(master.downloadable)
    }

    @Test
    fun sevenClasses() {
        fun item(p: Protection, eme: Boolean = false, st: InspectState = InspectState.DONE, code: Int? = null) =
            CapturedItem("https://a.example/x.m3u8", MediaKind.HLS, null, null, page, "", setOf(DetectionMethod.NETWORK_REQUEST), 0, protection = p, emeOnPage = eme, inspect = st, inspectHttpStatus = code)
        assertEquals(DrmClass.UNENCRYPTED, item(Protection.NONE).drmClass)
        assertEquals(DrmClass.ENCRYPTED_AUTHORIZED_KEY, item(Protection.ENCRYPTED).drmClass)
        assertEquals(DrmClass.DRM_PROTECTED, item(Protection.DRM).drmClass)
        assertEquals(DrmClass.REQUIRES_LICENSE, item(Protection.DRM, eme = true).drmClass)
        assertEquals(DrmClass.AUTH_REQUIRED, item(Protection.NONE, st = InspectState.FAILED, code = 403).drmClass)
        assertEquals(DrmClass.UNSUPPORTED_ENCRYPTION, item(Protection.UNKNOWN).drmClass)
        assertEquals(DrmClass.UNKNOWN, item(Protection.NONE, st = InspectState.PENDING).drmClass)
        assertTrue(item(Protection.NONE).downloadable)
        assertFalse(item(Protection.NONE, st = InspectState.PENDING).downloadable)
        assertFalse(item(Protection.UNKNOWN).downloadable)
        assertEquals(Protection.UNKNOWN, ManifestInspector.classifyHlsKey("FUTURE-CIPHER", null, null))
    }

    @Test
    fun sourceBufferCodecsAndFilters() {
        val s = SnifferStore()
        s.addSourceBufferType("video/mp4; codecs=\"avc1.64001F, mp4a.40.2\"")
        assertEquals(setOf("avc1.64001F", "mp4a.40.2"), s.codecsSeen())
        assertTrue(s.mseSeen)
        s.net("https://cdn.example/a.mp3")
        s.net("https://cdn.example/c.vtt")
        s.net("https://cdn.example/v.webm")
        val all = s.snapshot()
        assertEquals(listOf("https://cdn.example/a.mp3"), all.filter { MediaFilter.AUDIO.accepts(it) }.map { it.url })
        assertEquals(listOf("https://cdn.example/c.vtt"), all.filter { MediaFilter.SUBTITLES.accepts(it) }.map { it.url })
        assertEquals(listOf("https://cdn.example/v.webm"), all.filter { MediaFilter.VIDEO.accepts(it) }.map { it.url })
    }

    @Test
    fun redaction() {
        val r = Redact.url("https://user:pw@cdn.example/v/abcdefghijabcdefghijabcdefghijabcdefghijabcdefghijXYZ/m.m3u8?token=SECRET&quality=720&Signature=abc&Key-Pair-Id=K#frag")
        assertFalse(r.contains("SECRET")); assertFalse(r.contains("pw@")); assertFalse(r.contains("frag")); assertFalse(r.contains("Signature=abc"))
        assertTrue(r.contains("quality=720"))
        assertTrue(r.startsWith("https://cdn.example/v/abcdefgh…/m.m3u8?"))
        val log = NetworkLog(2)
        log.request(1, "GET", "https://a.example/x?sig=1", false, false, mapOf("Cookie" to "sid=1", "Range" to "bytes=0-", "Authorization" to "Bearer x"))
        log.request(2, "GET", "https://b.example/", true, true, null)
        log.request(3, "GET", "https://c.example/", false, false, null)
        assertEquals(2, log.snapshot().size)
        assertEquals(3, log.total)
        assertEquals(1, log.blocked)
        assertTrue(Redact.isSecretHeader("cookie"))
    }
}
