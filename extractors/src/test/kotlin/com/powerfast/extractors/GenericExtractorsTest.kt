package com.powerfast.extractors

import com.powerfast.extractors.declarative.DeclarativeExtractor
import com.powerfast.extractors.declarative.DeclarativeSpec
import com.powerfast.extractors.declarative.JsonPath
import com.powerfast.extractors.declarative.SpecException
import com.powerfast.extractors.declarative.UrlTemplate
import com.powerfast.extractors.generic.FeedDiscovery
import com.powerfast.extractors.generic.FeedExtractor
import com.powerfast.extractors.generic.GenericExtractors
import com.powerfast.extractors.generic.M3uList
import com.powerfast.extractors.generic.OEmbedExtractor
import com.powerfast.plugins.HostPattern
import com.powerfast.plugins.net.SourceException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GenericExtractorsTest {
    private fun registry() = ExtractorRegistry().also { GenericExtractors.registerAll(it) }
    private fun run(url: String, pages: Map<String, com.powerfast.plugins.net.HttpResponse>, ctx: (FakeHttp) -> ExtractionContext = { ExtractionContext(it) }): Pair<ExtractionTrace, FakeHttp> {
        val http = FakeHttp(pages)
        return registry().extract(ctx(http), url) to http
    }

    @Test
    fun htmlScannerReadsAttributesEntitiesAndScripts() {
        val tags = HtmlScanner.scan("""<!-- <meta name=x content=y> --><META Property="og:title" content='A &amp; B &#x645;'><script type=application/ld+json>{"a":"</b>"}</script><video src=/v.mp4 controls>""")
        assertEquals(listOf("meta", "script", "video"), tags.map { it.name })
        assertEquals("A & B م", tags[0].attr("content"))
        assertEquals("{\"a\":\"</b>\"}", tags[1].text)
        assertEquals("/v.mp4", tags[2].attr("src"))
        assertTrue(tags[2].attrs.containsKey("controls"))
    }

    @Test
    fun jsonLdVideoObject() {
        val page = """<html><head><script type="application/ld+json">{"@context":"https://schema.org","@graph":[{"@type":"WebPage"},
          {"@type":"VideoObject","name":"Lecture 1","description":"Intro","duration":"PT1H2M3S","contentUrl":"/media/lecture1.mp4","thumbnailUrl":["/t.jpg"],
           "uploadDate":"2026-01-02","author":{"@type":"Person","name":"Dr A"},"width":1920,"height":1080,
           "hasPart":[{"@type":"Clip","name":"Start","startOffset":0,"endOffset":60}]}]}</script></head></html>"""
        val (t, _) = run("https://edu.example.org/l/1", mapOf("https://edu.example.org/l/1" to FakeHttp.html(page)))
        val info = (t.result as Extraction.Single).info
        assertEquals("generic.jsonld", t.usedExtractor)
        assertEquals("Lecture 1", info.title)
        assertEquals(3723.0, info.durationSeconds)
        assertEquals("https://edu.example.org/media/lecture1.mp4", info.formats.single().url)
        assertEquals(FormatKind.MUXED, info.formats.single().kind)
        assertEquals(1080, info.formats.single().height)
        assertEquals("Dr A", info.uploader)
        assertEquals("https://edu.example.org/t.jpg", info.thumbnailUrl)
        assertEquals(1, info.chapters.size)
    }

    @Test
    fun jsonLdNotFreeWithoutContentUrlIsRefusedNotWorkedAround() {
        val page = """<script type="application/ld+json">{"@type":"VideoObject","name":"Paid","isAccessibleForFree":false,"embedUrl":"https://p.example.org/embed/1"}</script>"""
        val (t, http) = run("https://p.example.org/v/1", mapOf("https://p.example.org/v/1" to FakeHttp.html(page)))
        // JSON-LD refuses; no later extractor finds media either, and the embed URL is never requested.
        assertTrue(t.result is Extraction.Refused, t.result.toString())
        assertEquals(1, http.requests.size)
    }

    @Test
    fun openGraphVideoGroups() {
        val page = """<title>T</title><meta property="og:title" content="Clip"><meta property="og:image" content="https://cdn.example.org/i.jpg">
          <meta property="og:video" content="https://player.example.org/embed/1"><meta property="og:video:type" content="text/html">
          <meta property="og:video" content="http://cdn.example.org/v_720.mp4"><meta property="og:video:secure_url" content="https://cdn.example.org/v_720.mp4">
          <meta property="og:video:type" content="video/mp4"><meta property="og:video:width" content="1280"><meta property="og:video:height" content="720">
          <meta property="og:audio" content="https://cdn.example.org/a.mp3"><meta property="og:audio:type" content="audio/mpeg">"""
        val (t, _) = run("https://www.example.org/c/1", mapOf("https://www.example.org/c/1" to FakeHttp.html(page)))
        val info = (t.result as Extraction.Single).info
        assertEquals(listOf("https://cdn.example.org/v_720.mp4", "https://cdn.example.org/a.mp3"), info.formats.map { it.url })
        assertEquals(720, info.formats[0].height)
        assertEquals(FormatKind.AUDIO, info.formats[1].kind)
        assertEquals("Clip", info.title)
    }

    @Test
    fun html5MediaWithSourcesAndTracksSkipsBlobUrls() {
        val page = """<title>Page</title><video poster="p.jpg"><source src="v1080.mp4" type="video/mp4" size="1080"><source src="v.webm" type="video/webm">
          <track kind="subtitles" src="en.vtt" srclang="en" label="English"><track kind="metadata" src="thumbs.vtt"></video>
          <video src="blob:https://www.example.org/abc"></video><audio src="/a/pod.mp3"></audio>"""
        val (t, _) = run("https://www.example.org/watch/", mapOf("https://www.example.org/watch/" to FakeHttp.html(page)))
        val list = (t.result as Extraction.Many).list
        assertEquals(2, list.entries.size)
        assertEquals(listOf("https://www.example.org/watch/v1080.mp4", "https://www.example.org/watch/v.webm"), list.entries[0].formats.map { it.url })
        assertEquals(1080, list.entries[0].formats[0].height)
        assertEquals("en", list.entries[0].subtitles.single().language)
        assertEquals(FormatKind.AUDIO, list.entries[1].formats.single().kind)
    }

    @Test
    fun hlsManifestInPageIsHandedOverAsManifestKind() {
        val page = """<video><source src="https://cdn.example.org/live/master.m3u8" type="application/vnd.apple.mpegurl"></video>"""
        val (t, _) = run("https://www.example.org/live", mapOf("https://www.example.org/live" to FakeHttp.html(page)))
        assertEquals(FormatKind.MANIFEST_HLS, (t.result as Extraction.Single).info.formats.single().kind)
    }

    @Test
    fun signInWallsAndBlocksAreReportedNotBypassed() {
        for ((status, code) in listOf(401 to "auth-required", 403 to "forbidden", 451 to "unavailable-legal")) {
            val (t, http) = run("https://www.example.org/x", mapOf("https://www.example.org/x" to FakeHttp.html("<video src=a.mp4>", status)))
            assertEquals(code, (t.result as Extraction.Refused).code)
            assertEquals(1, http.requests.size)
        }
        val (t, _) = run("https://www.example.org/x", mapOf("https://www.example.org/x" to FakeHttp.html("", 503)))
        assertTrue((t.result as Extraction.Failed).temporary)
    }

    @Test
    fun pagesWithoutMediaGiveNoMatchAndNonHttpIsRejected() {
        val (t, _) = run("https://www.example.org/x", mapOf("https://www.example.org/x" to FakeHttp.html("<p>hello</p>")))
        assertEquals(Extraction.NoMatch, t.result)
        assertTrue(registry().extract(ExtractionContext(FakeHttp(emptyMap())), "file:///sdcard/x.html").result is Extraction.Failed)
    }

    @Test
    fun oEmbedPhotoIsMediaButPlayerSnippetIsNot() {
        val page = """<link rel="alternate" type="application/json+oembed" href="https://www.example.org/oembed?url=x">"""
        val pages = mapOf("https://www.example.org/p/1" to FakeHttp.html(page),
            "https://www.example.org/oembed?url=x" to FakeHttp.json("""{"type":"photo","title":"Pic","author_name":"Ann","url":"https://img.example.org/full.jpg","width":4000,"height":3000}"""))
        val (t, _) = run("https://www.example.org/p/1", pages)
        val info = (t.result as Extraction.Single).info
        assertEquals("https://img.example.org/full.jpg", info.formats.single().url)
        assertEquals(FormatKind.IMAGE, info.formats.single().kind)
        val video = OEmbedExtractor().parse("""{"type":"video","title":"V","html":"<iframe src='https://player.example.org/1'></iframe>"}""", "https://www.example.org/p/2")
        assertNotNull(video)
        assertTrue(video!!.formats.isEmpty())
    }

    @Test
    fun oEmbedEndpointOnLocalAddressIsNotContacted() {
        val page = """<link rel="alternate" type="application/json+oembed" href="http://192.168.0.1/oembed">"""
        val (t, http) = run("https://www.example.org/p/1", mapOf("https://www.example.org/p/1" to FakeHttp.html(page)))
        assertEquals(Extraction.NoMatch, t.result)
        assertEquals(1, http.requests.size)
    }

    private val rss = """<?xml version="1.0"?><rss version="2.0" xmlns:itunes="http://www.itunes.com/dtds/podcast-1.0.dtd" xmlns:media="http://search.yahoo.com/mrss/" xmlns:podcast="https://podcastindex.org/namespace/1.0">
      <channel><title>My Show</title><itunes:author>Host</itunes:author><itunes:image href="https://pod.example.org/cover.jpg"/>
      <item><title>Ep 2</title><guid>ep-2</guid><pubDate>Tue, 03 Feb 2026 10:00:00 GMT</pubDate><itunes:duration>01:02:03</itunes:duration><itunes:explicit>yes</itunes:explicit>
        <enclosure url="https://pod.example.org/ep2.mp3" length="12345" type="audio/mpeg"/><podcast:transcript url="https://pod.example.org/ep2.vtt" type="text/vtt" language="en"/></item>
      <item><title>Ep 1</title><guid>ep-1</guid><pubDate>Mon, 02 Feb 2026 10:00:00 GMT</pubDate><description>&lt;p&gt;First &amp;amp; best&lt;/p&gt;</description>
        <media:content url="https://pod.example.org/ep1.mp4" type="video/mp4" height="720" duration="90"/></item>
      <item><title>Text only</title><guid>t</guid></item></channel></rss>"""

    @Test
    fun rssPodcastFeed() {
        val (t, _) = run("https://pod.example.org/feed.xml", mapOf("https://pod.example.org/feed.xml" to FakeHttp.xml(rss)))
        val list = (t.result as Extraction.Many).list
        assertEquals("generic.feed", t.usedExtractor)
        assertEquals("My Show", list.title)
        assertEquals(listOf("ep-2", "ep-1"), list.entries.map { it.id })
        val e2 = list.entries[0]
        assertEquals(3723.0, e2.durationSeconds)
        assertEquals(12345L, e2.formats.single().sizeBytes)
        assertEquals(FormatKind.AUDIO, e2.formats.single().kind)
        assertEquals("vtt", e2.subtitles.single().format)
        assertEquals(18, e2.ageLimit)
        assertEquals("https://pod.example.org/cover.jpg", e2.thumbnailUrl)
        assertEquals("First & best", list.entries[1].description)
        assertEquals(720, list.entries[1].formats.single().height)
    }

    @Test
    fun atomFeedWithEnclosureLinks() {
        val atom = """<feed xmlns="http://www.w3.org/2005/Atom"><title>Talks</title><id>urn:talks</id><link rel="next" href="?page=2"/>
          <entry><id>urn:t1</id><title>Talk 1</title><published>2026-03-01T00:00:00Z</published><link rel="alternate" href="/t/1"/>
          <link rel="enclosure" type="video/webm" href="/t/1.webm" length="99"/></entry></feed>"""
        val list = FeedExtractor.parse(atom.toByteArray(), "https://talks.example.org/feed")
        assertEquals("https://talks.example.org/t/1.webm", list.entries.single().formats.single().url)
        assertEquals("https://talks.example.org/t/1", list.entries.single().pageUrl)
        assertEquals("https://talks.example.org/feed?page=2", list.nextPageUrl)
    }

    @Test
    fun xmlWithDoctypeIsRefused() {
        val evil = """<?xml version="1.0"?><!DOCTYPE rss [<!ENTITY xxe SYSTEM "file:///etc/passwd">]><rss><channel><title>&xxe;</title></channel></rss>"""
        assertEquals("xml-doctype", assertThrows(SourceException::class.java) { FeedExtractor.parse(evil.toByteArray(), "https://x.example.org/f") }.code)
    }

    @Test
    fun feedLinksAreDiscovered() {
        val links = FeedDiscovery.feedLinks("""<link rel="alternate" type="application/rss+xml" title="Feed" href="/feed.xml"><link rel="stylesheet" href="a.css">""", "https://b.example.org/")
        assertEquals(listOf("https://b.example.org/feed.xml" to "Feed"), links)
    }

    @Test
    fun m3uChannelLists() {
        val text = "#EXTM3U\n#EXTINF:-1 tvg-id=\"news.ar\" tvg-logo=\"https://l.example.org/n.png\" group-title=\"News, World\",News Channel, HD\nhttps://tv.example.org/news/index.m3u8\n" +
            "#EXTGRP:Radio\n#EXTINF:0,Radio One\nhttp://radio.example.org:8000/stream\n#EXTINF:-1,Bad\njavascript:alert(1)\n#EXTINF:120,Clip\nclips/a.mp4\n"
        val ch = M3uList.parse(text, "https://lists.example.org/tv.m3u")
        assertEquals(3, ch.size)
        assertEquals("News Channel, HD", ch[0].name)
        assertEquals("news.ar", ch[0].tvgId)
        assertEquals("News, World", ch[0].group)
        assertEquals("Radio", ch[1].group)
        assertEquals("https://lists.example.org/clips/a.mp4", ch[2].url)
        assertEquals(120L, ch[2].durationSeconds)
        assertTrue(M3uList.parse("#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXTINF:6,\nseg1.ts\n", null).isEmpty())
    }

    // ---- registry behaviour ----

    @Test
    fun specificExtractorsRunFirstAndDenyListAndBrokenFlagAreHonoured() {
        val r = registry()
        val special = object : Extractor {
            override val id = "site.special"
            override fun suitable(url: String) = url.contains("special")
            override fun extract(ctx: ExtractionContext, url: String, page: com.powerfast.plugins.net.HttpResponse?): Extraction =
                Extraction.Single(MediaInfo("s", url, id, formats = listOf(MediaFormat("f", "https://cdn.example.org/s.mp4", FormatKind.MUXED))))
        }
        r.register(special)
        val pages = mapOf("https://www.example.org/special" to FakeHttp.html("<video src=a.mp4>"))
        val t1 = r.extract(ExtractionContext(FakeHttp(pages)), "https://www.example.org/special")
        assertEquals("site.special", t1.usedExtractor)
        r.setDenyList(listOf("site.special"))
        assertEquals("generic.html5", r.extract(ExtractionContext(FakeHttp(pages)), "https://www.example.org/special").usedExtractor)
        r.setDenyList(emptyList()); r.markBroken("site.special", true)
        assertEquals("generic.html5", r.extract(ExtractionContext(FakeHttp(pages)), "https://www.example.org/special").usedExtractor)
        assertTrue(r.statuses().first { it.id == "site.special" }.broken)
    }

    @Test
    fun failingExtractorBecomesBrokenAfterRepeatedPermanentFailures() {
        val r = ExtractorRegistry(maxFailures = 2)
        r.register(object : Extractor {
            override val id = "site.bad"
            override fun suitable(url: String) = true
            override fun extract(ctx: ExtractionContext, url: String, page: com.powerfast.plugins.net.HttpResponse?): Extraction = throw IllegalStateException("layout changed")
        })
        repeat(2) { assertTrue(r.extract(ExtractionContext(FakeHttp(emptyMap())), "https://a.example.org/").result is Extraction.Failed) }
        assertTrue(r.statuses().single().broken)
        assertEquals(Extraction.NoMatch, r.extract(ExtractionContext(FakeHttp(emptyMap())), "https://a.example.org/").result)
    }

    @Test
    fun cookiesGoOnlyWhereTheUserAllowedAndNeverIntoTheDump() {
        val dump = ExtractionDump()
        val pages = mapOf("https://www.example.org/v?token=SECRET12345" to FakeHttp.html("<video src=a.mp4></video> token=PAGESECRET999"))
        val http = FakeHttp(pages)
        val ctx = ExtractionContext(http, cookies = CookieSource { u -> if (u.startsWith("https://www.example.org/")) "sid=COOKIEVALUE" else null }, dump = dump)
        registry().extract(ctx, "https://www.example.org/v?token=SECRET12345")
        assertEquals("sid=COOKIEVALUE", http.requests[0].headers["Cookie"])
        val text = dump.toText()
        assertFalse(text.contains("COOKIEVALUE")); assertFalse(text.contains("SECRET12345")); assertFalse(text.contains("PAGESECRET999"))
        assertTrue(text.contains("GET https://www.example.org/v"))
        assertFalse(http.requests[0].toString().contains("COOKIEVALUE"))
    }

    @Test
    fun requestBudgetStopsRunawayExtractors() {
        val ctx = ExtractionContext(FakeHttp(emptyMap()), maxRequests = 2)
        ctx.get("https://a.example.org/1"); ctx.get("https://a.example.org/2")
        assertThrows(java.io.IOException::class.java) { ctx.get("https://a.example.org/3") }
    }

    // ---- declarative extractors ----

    private val specJson = """{"id":"example.videos","match":"https://video.example.org/watch/{id}","request":"https://api.example.org/v1/videos/{id}",
      "fields":{"title":"$.data.title","duration":"$.data.duration","thumbnail":"$.data.poster","uploader":"$.data.owner.name"},
      "formats":{"list":"$.data.sources[*]","url":"$.src","height":"$.height","mime":"$.type"},
      "subtitles":{"list":"$.data.captions[*]","url":"$.src","language":"$.lang"}}"""
    private fun hosts(vararg p: String) = p.map { (HostPattern.parse(it) as HostPattern.Parsed.Ok).pattern }

    @Test
    fun declarativeExtractorReadsAPublicJsonInterface() {
        val api = """{"data":{"title":"Demo","duration":"PT90S","poster":"https://cdn.example.org/p.jpg","owner":{"name":"Org"},
          "sources":[{"src":"https://cdn.example.org/v720.mp4","height":720,"type":"video/mp4"},{"src":"https://cdn.example.org/v.m3u8","type":"application/x-mpegURL"},{"src":"javascript:alert(1)"},{"src":"https://127.0.0.1/x.mp4"}],
          "captions":[{"src":"/c/ar.vtt","lang":"ar"}]}}"""
        val ex = DeclarativeExtractor(DeclarativeSpec.parse(specJson), hosts("https://video.example.org/*", "https://api.example.org/v1/*"))
        assertTrue(ex.suitable("https://video.example.org/watch/abc123"))
        assertFalse(ex.suitable("https://video.example.org/user/abc123"))
        val http = FakeHttp(mapOf("https://api.example.org/v1/videos/abc123" to FakeHttp.json(api)))
        val info = (ex.extract(ExtractionContext(http), "https://video.example.org/watch/abc123?t=1", null) as Extraction.Single).info
        assertEquals("Demo", info.title)
        assertEquals(90.0, info.durationSeconds)
        assertEquals(2, info.formats.size)
        assertEquals(FormatKind.MANIFEST_HLS, info.formats[1].kind)
        assertEquals("https://video.example.org/c/ar.vtt", info.subtitles.single().url)
    }

    @Test
    fun declarativeExtractorCannotLeaveItsHostPermissions() {
        val ex = DeclarativeExtractor(DeclarativeSpec.parse(specJson), hosts("https://video.example.org/*"))
        val http = FakeHttp(emptyMap())
        val r = ex.extract(ExtractionContext(http), "https://video.example.org/watch/abc", null)
        assertEquals("no-host-permission", (r as Extraction.Failed).code)
        assertTrue(http.requests.isEmpty())
        val gated = DeclarativeExtractor(DeclarativeSpec.parse(specJson), hosts("https://video.example.org/*", "https://api.example.org/*"))
        val res = gated.extract(ExtractionContext(FakeHttp(mapOf("https://api.example.org/v1/videos/abc" to FakeHttp.json("{}", 401)))), "https://video.example.org/watch/abc", null)
        assertEquals("auth-required", (res as Extraction.Refused).code)
    }

    @Test
    fun declarativeGrammarHasNoScriptsOrRegularExpressions() {
        for (bad in listOf(
            specJson.replace("\"fields\"", "\"script\":\"decode(sig)\",\"fields\""),
            specJson.replace("$.data.title", "$.data[?(@.x)]"),
            specJson.replace("https://api.example.org", "http://api.example.org"),
            specJson.replace("videos/{id}", "videos/{other}"),
            specJson.replace("https://video.example.org/watch/{id}", "https://{host}/watch"),
            """{"id":"x.y","match":"https://a.example.org/{id}","request":"https://a.example.org/api/{id}"}""",
        )) assertThrows(SpecException::class.java) { DeclarativeSpec.parse(bad) }
    }

    @Test
    fun urlTemplateAndJsonPath() {
        val t = UrlTemplate.parse("https://v.example.org/c/{channel}/v/{id}")
        assertEquals(mapOf("channel" to "news", "id" to "42"), t.match("https://v.example.org/c/news/v/42"))
        assertNull(t.match("https://v.example.org/c/news/v/42/extra"))
        assertNull(t.match("https://v.example.org/c//v/42"))
        assertNull(t.match("https://evil.example.org/c/news/v/42"))
        val root = com.powerfast.discovery.util.Json.parse("""{"a":{"b":[{"c":1},{"c":2}]}}""")
        assertEquals(listOf<Any?>(1L, 2L), JsonPath.parse("$.a.b[*].c").all(root))
        assertEquals("2", JsonPath.parse("$.a.b[1].c").string(root))
        assertNull(JsonPath.parse("$.a.x.y").first(root))
    }
}
