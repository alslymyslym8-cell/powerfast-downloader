package com.powerfast.browser.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaClassifierTest {
    @Test
    fun viewerDiagnosticsAreTransientAndDoNotCreateDownloadCandidates() {
        val report = ScriptReports.parse(
            """{"t":"viewer","pages":2,"first":7,"last":8,"flags":"canvas,text,virtual,preview"}"""
        )!!
        val store = SnifferStore()
        store.updateViewer(report.viewer, 10)
        store.resetForNavigation(9)
        assertEquals(ViewerSummary(2, 7, 8, setOf("canvas", "text", "virtual", "preview")), store.viewer)
        assertEquals(0, store.size())
        store.resetForNavigation(11)
        assertNull(store.viewer)
        assertNull(ScriptReports.parse("""{"t":"viewer","pages":-1}""")?.viewer)
    }

    @Test
    fun citationMetadataMergesIntoNetworkDocument() {
        val report = ScriptReports.parse(
            """{"t":"doc","u":"https://books.example/1.pdf#page=3","title":"البحث/الأول","author":"A. Smith","pages":8,"mime":"application/pdf"}"""
        )!!
        val store = SnifferStore()
        store.add("https://books.example/1.pdf", null, "", "", DetectionMethod.NETWORK_REQUEST, 0)
        store.add(report.url, report.mime, "", "", DetectionMethod.DOCUMENT_ELEMENT, 1, document = report.document)
        val item = store.snapshot().single()
        assertEquals("البحث_الأول.pdf", item.documentName)
        assertEquals("A. Smith", item.document?.author)
        assertEquals(8, item.document?.pages)
        assertEquals(1, store.documentCount())
    }

    @Test
    fun untrustedLabelsCannotReplaceTheDocumentType() {
        assertEquals("Book.apk.pdf", FileNames.documentName("https://library.example/export", "application/pdf", "Book.apk"))
        assertEquals("Book.pdf", FileNames.documentName("https://library.example/book.PDF?x=7", null, "Book.pdf"))
        val mime = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        assertEquals("Book.docx", FileNames.documentName("https://library.example/export", mime, "Book"))
        assertEquals(null, ScriptReports.parse("""{"t":"doc","u":"https://books.example/1.pdf","pages":-2}""")?.document)
        assertEquals(null, ScriptReports.parse("""{"t":"net","u":"https://books.example/1.pdf","title":"Other"}""")?.document)
    }

    @Test
    fun documentsUseMimeOrExtensionWithoutCountingAsMedia() {
        assertEquals(MediaKind.DOCUMENT, MediaClassifier.classify("https://library.example/download?id=1", "application/pdf; charset=binary"))
        assertEquals(MediaKind.DOCUMENT, MediaClassifier.classify("https://library.example/guide.DOCX?download=1", "application/octet-stream"))
        assertEquals(MediaKind.NONE, MediaClassifier.classify("https://library.example/guide.pdf", "text/html"))
        assertEquals(MediaKind.NONE, MediaClassifier.classify("blob:https://library.example/pdf", "application/pdf"))

        val sniffer = SnifferStore()
        val url = "https://library.example/guide.pdf"
        sniffer.add(url, "application/pdf", "https://library.example", "Library", DetectionMethod.DOCUMENT_ELEMENT, 10)
        sniffer.add("$url#page=2", "application/pdf", "https://library.example", "Library", DetectionMethod.NETWORK_REQUEST, 11)
        assertEquals(1, sniffer.documentCount())
        assertEquals(0, sniffer.badgeCount())
        assertEquals(true, MediaFilter.DOCUMENTS.accepts(sniffer.snapshot().single()))

        val report = ScriptReports.parse("""{"t":"doc","u":"https://library.example/download","mime":"application/pdf"}""")
        assertEquals(MediaKind.DOCUMENT, report?.kind())
        assertEquals(null, ScriptReports.parse("""{"t":"doc","u":"file:///sdcard/guide.pdf"}"""))
    }

    @Test
    fun byExtension() {
        assertEquals(MediaKind.HLS, MediaClassifier.classify("https://cdn.example/v/12/master.m3u8"))
        assertEquals(MediaKind.HLS, MediaClassifier.classify("https://cdn.example/v/master.M3U8?token=abc&x=1#t=3"))
        assertEquals(MediaKind.DASH, MediaClassifier.classify("https://cdn.example/manifest.mpd"))
        assertEquals(MediaKind.VIDEO, MediaClassifier.classify("https://cdn.example/clip.mp4"))
        assertEquals(MediaKind.VIDEO, MediaClassifier.classify("https://cdn.example/clip.webm?sig=1"))
        assertEquals(MediaKind.AUDIO, MediaClassifier.classify("https://cdn.example/song.mp3"))
        assertEquals(MediaKind.AUDIO, MediaClassifier.classify("https://cdn.example/a.opus"))
        assertEquals(MediaKind.SEGMENT, MediaClassifier.classify("https://cdn.example/seg-00012.ts"))
        assertEquals(MediaKind.SEGMENT, MediaClassifier.classify("https://cdn.example/chunk-1.m4s"))
        assertEquals(MediaKind.NONE, MediaClassifier.classify("https://cdn.example/player.js"))
        assertEquals(MediaKind.NONE, MediaClassifier.classify("https://cdn.example/"))
        assertEquals(MediaKind.NONE, MediaClassifier.classify("https://cdn.example/v.mp4.html"))
    }

    @Test
    fun byMimeType() {
        assertEquals(MediaKind.HLS, MediaClassifier.classify("https://cdn.example/play?id=1", "application/vnd.apple.mpegurl"))
        assertEquals(MediaKind.HLS, MediaClassifier.classify("https://cdn.example/play?id=1", "application/x-mpegURL; charset=utf-8"))
        assertEquals(MediaKind.DASH, MediaClassifier.classify("https://cdn.example/play", "application/dash+xml"))
        assertEquals(MediaKind.VIDEO, MediaClassifier.classify("https://cdn.example/stream", "video/mp4"))
        assertEquals(MediaKind.AUDIO, MediaClassifier.classify("https://cdn.example/stream", "audio/mpeg"))
        assertEquals(MediaKind.SEGMENT, MediaClassifier.classify("https://cdn.example/s", "video/mp2t"))
        // Generic MIME falls back to the extension; a specific non-media MIME wins over the extension.
        assertEquals(MediaKind.VIDEO, MediaClassifier.classify("https://cdn.example/a.mp4", "application/octet-stream"))
        assertEquals(MediaKind.NONE, MediaClassifier.classify("https://cdn.example/a.mp4", "text/html"))
    }

    @Test
    fun nonHttpSchemesAreNeverMedia() {
        assertEquals(MediaKind.NONE, MediaClassifier.classify("blob:https://site.example/1234-5678", "video/mp4"))
        assertEquals(MediaKind.NONE, MediaClassifier.classify("data:video/mp4;base64,AAAA"))
        assertEquals(MediaKind.NONE, MediaClassifier.classify("file:///sdcard/a.mp4"))
    }

    @Test
    fun extensionParsing() {
        assertEquals("m3u8", MediaClassifier.extensionOf("https://h.example/a/b/index.m3u8?x=y.mp4"))
        assertNull(MediaClassifier.extensionOf("https://h.example.mp4/"))
        assertNull(MediaClassifier.extensionOf("https://h.example"))
        assertNull(MediaClassifier.extensionOf("https://h.example/.hidden"))
    }

    @Test
    fun snifferListsMediaOnceAndCountsSegments() {
        val s = SnifferStore()
        assertTrue(s.add("https://cdn.example/master.m3u8", null, "https://site.example/p", "Page", DetectionMethod.NETWORK_REQUEST, 1))
        assertFalse(s.add("https://cdn.example/master.m3u8", null, "https://site.example/p", "Page", DetectionMethod.NETWORK_REQUEST, 2))
        assertFalse(s.add("https://cdn.example/seg1.ts", null, "https://site.example/p", "Page", DetectionMethod.NETWORK_REQUEST, 3))
        assertFalse(s.add("https://cdn.example/app.js", null, "https://site.example/p", "Page", DetectionMethod.NETWORK_REQUEST, 3))
        assertTrue(s.add("https://cdn.example/file.mp4", "video/mp4", "https://site.example/p", "Page", DetectionMethod.NETWORK_REQUEST, 4))
        assertEquals(2, s.size())
        assertEquals(1, s.segmentTotal())
        assertEquals(1, s.offerableCount()) // the manifest waits for inspection
        assertEquals(2, s.badgeCount())
        s.clear()
        assertEquals(0, s.size())
    }

    @Test
    fun emeMarksEverythingOnThePageProtected() {
        val s = SnifferStore()
        s.add("https://cdn.example/a.mpd", null, "https://site.example/p", "Page", DetectionMethod.NETWORK_REQUEST, 1)
        s.markEme("com.widevine.alpha")
        s.add("https://cdn.example/b.mp4", null, "https://site.example/p", "Page", DetectionMethod.NETWORK_REQUEST, 2)
        val items = s.snapshot()
        assertTrue(items.all { it.protection == Protection.DRM && !it.downloadable })
        assertTrue(items.all { "Widevine" in it.drmSystems })
        assertEquals(0, s.offerableCount())
    }

    @Test
    fun scriptReportsAreValidated() {
        val r = ScriptReports.parse("""{"t":"el","u":"https://cdn.example/v.mp4","p":"https://site.example/","mime":"video/mp4"}""")!!
        assertEquals("el", r.type)
        assertEquals("https://cdn.example/v.mp4", r.url)
        assertEquals("video/mp4", r.mime)
        assertEquals("com.widevine.alpha", ScriptReports.parse("""{"t":"eme","u":"","ks":"com.widevine.alpha"}""")!!.keySystem)
        val meta = ScriptReports.parse("""{"t":"meta","u":"https:\/\/cdn.example\/v.mp4","w":1920,"h":1080,"d":12.5}""")!!
        assertEquals("https://cdn.example/v.mp4", meta.url)
        assertEquals(1080, meta.height)
        assertNull(ScriptReports.parse("""{"t":"el","u":"javascript:alert(1)"}"""))
        assertNull(ScriptReports.parse("""{"t":"evil","u":"https://x.example/"}"""))
        assertNull(ScriptReports.parse("not json"))
    }
}
