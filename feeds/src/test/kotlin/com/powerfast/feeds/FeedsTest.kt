package com.powerfast.feeds

import com.powerfast.feeds.torrent.Bencode
import com.powerfast.feeds.torrent.MagnetSelect
import com.powerfast.feeds.torrent.TorrentCreator
import com.powerfast.feeds.torrent.TorrentFormatException
import com.powerfast.feeds.torrent.TorrentLimits
import com.powerfast.feeds.torrent.TorrentReader
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class FeedsTest {
    private val rss = """<?xml version="1.0"?><rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/" xmlns:torrent="x"><channel><title>My &amp; Show</title><link>https://site.test/</link>
        <item><title>Show S01E01 720p</title><link>https://site.test/e1</link><guid>g1</guid><pubDate>Mon, 05 Jan 2026 10:00:00 GMT</pubDate><enclosure url="https://cdn.test/e1.mp3?a=1&amp;b=2" type="audio/mpeg" length="1000"/><description>&lt;b&gt;Bold&lt;/b&gt; text</description></item>
        <item><title>Show S01E02 1080p</title><link>/e2.torrent</link><pubDate>Tue, 06 Jan 2026 10:00:00 +0300</pubDate></item>
        <item><title>Video</title><guid>g3</guid><media:content url="https://cdn.test/v.mp4" type="video/mp4" fileSize="77"/><torrent:magnetURI>magnet:?xt=urn:btih:abc</torrent:magnetURI></item>
        <item><title>Just text</title><link>https://site.test/article</link></item>
        <item><title>Bad</title><guid>g5</guid><enclosure url="javascript:alert(1)"/></item>
        </channel></rss>""".toByteArray()

    private val atom = """<feed xmlns="http://www.w3.org/2005/Atom"><title>Atom feed</title><link href="https://a.test/"/><entry><id>tag:1</id><title>Ep 5</title><updated>2026-01-05T10:00:00Z</updated>
        <link rel="alternate" href="/post/5"/><link rel="enclosure" href="files/ep5.ogg" type="audio/ogg" length="42"/></entry></feed>""".toByteArray()

    @Test fun parsesRssWithEnclosuresMediaAndMagnets() {
        val f = FeedParser.parse(rss, "https://site.test/feed.xml")
        assertEquals("My & Show", f.title); assertEquals(5, f.items.size)
        val a = f.items[0]
        assertEquals("g1", a.id); assertEquals(listOf(Enclosure("https://cdn.test/e1.mp3?a=1&b=2", "audio/mpeg", 1000)), a.enclosures); assertEquals(1767607200000L, a.publishedMillis); assertEquals("Bold text", a.summary)
        assertEquals(listOf("https://site.test/e2.torrent"), f.items[1].downloadUrls()); assertEquals("https://site.test/e2.torrent", f.items[1].id); assertEquals(1767682800000L, f.items[1].publishedMillis)
        assertEquals(listOf("https://cdn.test/v.mp4", "magnet:?xt=urn:btih:abc"), f.items[2].downloadUrls())
        assertTrue(f.items[3].downloadUrls().isEmpty()); assertTrue("script addresses are dropped", f.items[4].enclosures.isEmpty())
    }

    @Test fun parsesAtomAndRdf() {
        val f = FeedParser.parse(atom, "https://a.test/atom.xml")
        assertEquals("Atom feed", f.title); assertEquals("https://a.test/post/5", f.items[0].link); assertEquals(listOf(Enclosure("https://a.test/files/ep5.ogg", "audio/ogg", 42)), f.items[0].enclosures)
        val rdf = FeedParser.parse("""<rdf:RDF xmlns:rdf="r" xmlns:dc="d"><channel><title>R</title></channel><item rdf:about="https://r.test/1"><title>One</title><link>https://r.test/1.zip</link><dc:date>2026-01-05</dc:date></item></rdf:RDF>""".toByteArray())
        assertEquals("R", rdf.title); assertEquals("https://r.test/1", rdf.items[0].id); assertEquals(listOf("https://r.test/1.zip"), rdf.items[0].downloadUrls()); assertNotNull(rdf.items[0].publishedMillis)
    }

    @Test fun refusesEntityAttacksAndGarbage() {
        val xxe = """<?xml version="1.0"?><!DOCTYPE rss [<!ENTITY x SYSTEM "file:///etc/passwd">]><rss><channel><title>&x;</title></channel></rss>"""
        val bomb = """<?xml version="1.0"?><!DOCTYPE l [<!ENTITY a "aaaaaaaaaa"><!ENTITY b "&a;&a;&a;&a;&a;&a;&a;&a;">]><rss><channel><title>&b;</title></channel></rss>"""
        for (bad in listOf(xxe, bomb, "not xml", "<html><body/></html>", "<rss></rss>", "")) {
            try { FeedParser.parse(bad.toByteArray()); fail("accepted: ${bad.take(30)}") } catch (_: FeedParseException) { }
        }
        try { FeedParser.parse(ByteArray(FeedParser.MAX_BYTES + 1)); fail() } catch (_: FeedParseException) { }
        assertNull(FeedParser.parseDate("yesterday")); assertEquals(1767607200000L, FeedParser.parseDate("Mon, 05 Jan 2026 05:00:00 EST"))
    }

    @Test fun episodesAndFilters() {
        assertEquals(Episode(2, 5), Episode.find("Show.S02E05.1080p")); assertEquals(Episode(1, 12), Episode.find("Show 1x12 HDTV")); assertEquals(Episode(3, 4), Episode.find("Show Season 3 Episode 4"))
        assertEquals(Episode(1, 7), Episode.find("Anime - 07 [720p]")); assertEquals(Episode(1, 5), Episode.find("Podcast Ep 5")); assertNull(Episode.find("A Movie 2026 1080p"))
        assertTrue(Episode.isRepackOrProper("Show S01E01 PROPER")); assertFalse(Episode.isRepackOrProper("Property Show S01E01"))
        val r = FeedRule("r", episodeFilter = "1x03-05;2x10-;3x01;4x")
        fun ok(s: Int, e: Int) = r.episodeAllowed(Episode(s, e))
        assertTrue(ok(1, 3)); assertTrue(ok(1, 5)); assertFalse(ok(1, 6)); assertFalse(ok(2, 9)); assertTrue(ok(2, 99)); assertTrue(ok(3, 1)); assertFalse(ok(3, 2)); assertTrue(ok(4, 50)); assertFalse(ok(5, 1)); assertFalse(r.episodeAllowed(null))
        assertEquals("S02E05", Episode(2, 5).toString())
    }

    private fun item(title: String, id: String = title, size: Long = 0) = FeedItem(id, title, null, null, listOf(Enclosure("https://h/$id.torrent", length = size)))

    @Test fun ruleTextMatching() {
        val r = FeedRule("r", mustContain = "show 1080p | other*x265", mustNotContain = "cam|ts")
        assertTrue(r.matches(item("The Show S01E01 1080p WEB"), "f")); assertTrue(r.matches(item("Other.Thing.x265"), "f")); assertFalse(r.matches(item("The Show S01E01 720p"), "f")); assertFalse(r.matches(item("Show 1080p CAM"), "f"))
        val re = FeedRule("re", mustContain = "^Show\\.S\\d+E\\d+", mustNotContain = "720p$", useRegex = true)
        assertTrue(re.matches(item("Show.S01E02.1080p"), "f")); assertFalse(re.matches(item("Show.S01E02.720p"), "f")); assertFalse(re.matches(item("A Show.S01E02"), "f"))
        assertFalse(FeedRule("bad", mustContain = "(unclosed", useRegex = true).matches(item("x"), "f"))
        assertFalse(FeedRule("off", enabled = false).matches(item("x"), "f")); assertFalse(FeedRule("feed", feeds = listOf("a")).matches(item("x"), "b")); assertTrue(FeedRule("all").matches(item("x"), "b"))
        assertFalse(FeedRule("size", minBytes = 100).matches(item("x", size = 50), "f")); assertTrue(FeedRule("size", minBytes = 100).matches(item("x", size = 0), "f")); assertFalse(FeedRule("size", maxBytes = 10).matches(item("x", size = 50), "f"))
        assertEquals("r (copy 2)", r.clone(listOf("r", "r (copy)")).name); assertEquals(r.mustContain, r.clone(emptyList()).mustContain)
    }

    @Test fun watcherQueuesOnlyNewItemsAndHonoursSmartEpisodes() {
        val sub = Subscription("https://f.test/rss", folder = "TV")
        val rules = listOf(FeedRule("show", mustContain = "show", smartEpisodes = true, folder = "TV/Show", addPaused = true))
        val state = FeedState()
        fun feed(vararg titles: String) = Feed("f", null, titles.map { item(it) })
        assertTrue("first read only records what is there", FeedWatcher.process(feed("Show S01E01 720p"), sub, rules, state, 1000).isEmpty())
        val m = FeedWatcher.process(feed("Show S01E01 720p", "Show S01E02 720p", "Other S01E01", "Show S01E02 1080p"), sub, rules, state, 2000)
        assertEquals(listOf("Show S01E02 720p"), m.map { it.item.title }); assertEquals("TV/Show", m[0].folder); assertTrue(m[0].addPaused); assertEquals("show", m[0].rule)
        val again = FeedWatcher.process(feed("Show S01E02 720p", "Show S01E02 REPACK", "Show S01E02 PROPER", "Show S01E03"), sub, rules, state, 3000)
        assertEquals(listOf("Show S01E02 REPACK", "Show S01E03"), again.map { it.item.title })
        assertTrue(FeedWatcher.process(feed("Show S01E03"), sub, rules, state, 4000).isEmpty())
        // state survives a restart
        val restored = FeedState.fromJson(state.toJson())
        assertTrue(FeedWatcher.process(feed("Show S01E03", "Show S01E02 again"), sub, rules, restored, 5000).isEmpty()); assertEquals(5000L, restored.lastCheck[sub.url])
        assertTrue(FeedState.fromJson("garbage").seen.isEmpty())
    }

    @Test fun podcastModeIgnoreDaysAndFirstRead() {
        val sub = Subscription("https://p.test/rss", folder = "Podcasts", downloadAllNew = true, category = "Music")
        val state = FeedState()
        val first = FeedWatcher.process(FeedParser.parse(rss, sub.url), sub, emptyList(), state, 1000, queueOnFirstRead = true)
        assertEquals(listOf("https://cdn.test/e1.mp3?a=1&b=2", "https://p.test/e2.torrent", "https://cdn.test/v.mp4", "magnet:?xt=urn:btih:abc"), first.map { it.url }); assertEquals("Podcasts", first[0].folder); assertNull(first[0].rule)
        assertTrue(FeedWatcher.process(FeedParser.parse(rss, sub.url), sub, emptyList(), state, 2000).isEmpty())
        val day = 86_400_000L
        val s2 = FeedState(); val quiet = Subscription("https://q.test/rss"); val rule = listOf(FeedRule("weekly", ignoreDays = 7))
        FeedWatcher.process(Feed("f", null, emptyList()), quiet, rule, s2, 0)
        assertEquals(1, FeedWatcher.process(Feed("f", null, listOf(item("a"))), quiet, rule, s2, day).size)
        assertEquals(0, FeedWatcher.process(Feed("f", null, listOf(item("b"))), quiet, rule, s2, 3 * day).size)
        assertEquals(1, FeedWatcher.process(Feed("f", null, listOf(item("c"))), quiet, rule, s2, 9 * day).size)
        assertTrue(Subscription("u", refreshMinutes = 30).isDue(0, 30 * 60_000)); assertFalse(Subscription("u", refreshMinutes = 30).isDue(0, 29 * 60_000)); assertFalse(Subscription("u", refreshMinutes = 1).isDue(0, 4 * 60_000)); assertFalse(Subscription("u", enabled = false).isDue(0, Long.MAX_VALUE / 2))
    }

    @Test fun oldItemsAreForgotten() {
        val day = 86_400_000L
        val sub = Subscription("https://o.test/rss", keepDays = 10, keepItems = 3)
        val state = FeedState()
        FeedWatcher.process(Feed("f", null, (1..5).map { item("old$it") }), sub, emptyList(), state, 0)
        FeedWatcher.process(Feed("f", null, listOf(item("new1"), item("new2"))), sub, emptyList(), state, 5 * day)
        assertEquals(3, state.seen[sub.url]!!.size); assertTrue(state.seen[sub.url]!!.containsKey("new1"))
        FeedWatcher.process(Feed("f", null, listOf(item("new1"), item("new2"))), sub, emptyList(), state, 11 * day)
        assertEquals(setOf("new1", "new2"), state.seen[sub.url]!!.keys)
    }

    @Test fun opmlAndJsonExportImport() {
        val subs = listOf(Subscription("https://a.test/rss?x=1&y=2", "A \"quoted\" <feed>", "F", 30, false, true, 100, 20, "C"), Subscription("https://b.test/atom"))
        val opml = FeedExport.toOpml(subs)
        assertEquals(listOf("https://a.test/rss?x=1&y=2", "https://b.test/atom"), FeedExport.fromOpml(opml).map { it.url }); assertEquals("A \"quoted\" <feed>", FeedExport.fromOpml(opml)[0].title)
        assertEquals(1, FeedExport.fromOpml("<opml><body><outline text='x' xmlUrl='https://c.test/f'/><outline text='folder'><outline xmlUrl='ftp://no/'/><outline xmlUrl='https://c.test/f'/></outline></body></opml>").size)
        assertTrue(FeedExport.fromOpml("<!DOCTYPE opml [<!ENTITY x 'y'>]><opml/>").isEmpty())
        val rules = listOf(FeedRule("r", "a", "b", true, "1x01-", true, listOf("https://a.test/rss?x=1&y=2"), "F", "C", true, false, 3, 10, 20))
        val (s2, r2) = FeedExport.fromJson(FeedExport.toJson(subs, rules))
        assertEquals(subs, s2); assertEquals(rules, r2)
        val (s3, r3) = FeedExport.fromJson("""{"feeds":[{"url":"file:///x"},{"url":"https://ok.test/","refreshMinutes":0}],"rules":[{"name":"bad","useRegex":true,"mustContain":"("},{"mustContain":"noname"}]}""")
        assertEquals(listOf(5), s3.map { it.refreshMinutes }); assertTrue(r3.isEmpty())
    }

    // ---- torrent files ----
    private fun withTempDir(block: (File) -> Unit) { val d = java.nio.file.Files.createTempDirectory("pf-feeds").toFile(); try { block(d) } finally { d.deleteRecursively() } }

    @Test fun bencodeRoundTripAndStrictness() {
        val v = mapOf("b" to listOf(1L, "x".toByteArray()), "a" to -5L, "c" to mapOf("z" to 0L))
        val enc = Bencode.encode(v)
        assertEquals("d1:ai-5e1:bli1e1:xe1:cd1:zi0eee", String(enc))
        @Suppress("UNCHECKED_CAST") val back = Bencode.decode(enc).value as Map<String, Any>
        assertEquals(listOf("a", "b", "c"), back.keys.toList()); assertEquals(-5L, back["a"])
        for (bad in listOf("", "i", "i12", "ie", "i-0e", "i03e", "i99999999999999999999e", "5:abc", "-1:a", "l", "d1:a", "di1e1:ae", "d1:ai1e1:ai2ee", "x", "i1ei2e", "d1:ai1e", "9999999999999999999:a")) {
            try { Bencode.decode(bad.toByteArray()); fail("accepted '$bad'") } catch (_: TorrentFormatException) { }
        }
        try { Bencode.decode(("l".repeat(100) + "e".repeat(100)).toByteArray()); fail() } catch (e: TorrentFormatException) { assertTrue(e.message!!.contains("deep")) }
        try { Bencode.decode(("l" + "i1e".repeat(50) + "e").toByteArray(), TorrentLimits(maxNodes = 10)); fail() } catch (_: TorrentFormatException) { }
        try { Bencode.decode(ByteArray(100), TorrentLimits(maxFileBytes = 10)); fail() } catch (_: TorrentFormatException) { }
    }

    @Test fun createsTorrentThatReadsBackWithKnownHashes() = withTempDir { d ->
        val dir = File(d, "My Album").also { it.mkdirs() }
        File(dir, "b.bin").writeBytes(ByteArray(40_000) { 2 }); File(dir, "a.bin").writeBytes(ByteArray(20_000) { 1 }); File(dir, "sub").mkdirs(); File(dir, "sub/c.txt").writeText("hello"); File(dir, "x.pfpart").writeText("tmp")
        var calls = 0
        val bytes = TorrentCreator.create(dir, TorrentCreator.Options(listOf(listOf("https://t.test/announce", "file:///bad"), listOf("udp://u.test:6969")), listOf("https://seed.test/files/"), true, "c", 16 * 1024, creationDateSeconds = 1_700_000_000)) { _, _ -> calls++; true }
        val t = TorrentReader.read(bytes)
        assertEquals("My Album", t.name); assertEquals(listOf("a.bin", "b.bin", "sub/c.txt"), t.files.map { it.displayPath }); assertEquals(60_005L, t.totalBytes)
        assertEquals(16 * 1024L, t.pieceLength); assertEquals(4, t.pieceCount); assertTrue(t.isPrivate); assertEquals(listOf(listOf("https://t.test/announce"), listOf("udp://u.test:6969")), t.trackers)
        assertEquals(listOf("https://seed.test/files/"), t.webSeeds); assertEquals("PowerFast Downloader", t.createdBy); assertEquals(1_700_000_000L, t.creationDateSeconds); assertTrue(calls > 0)
        // piece hashes: recompute the first piece by hand
        @Suppress("UNCHECKED_CAST") val info = (Bencode.decode(bytes).value as Map<String, Any>)["info"] as Map<String, Any>
        val firstPiece = java.security.MessageDigest.getInstance("SHA-1").digest(ByteArray(16 * 1024) { 1 })
        assertArrayEquals(firstPiece, (info["pieces"] as ByteArray).copyOfRange(0, 20))
        assertEquals(40, t.infoHashV1.length); assertEquals(t.infoHashV1, TorrentReader.read(TorrentCreator.create(dir, TorrentCreator.Options(pieceLength = 16 * 1024, isPrivate = true))).infoHashV1)
        assertNotEquals(t.infoHashV1, TorrentReader.read(TorrentCreator.create(dir, TorrentCreator.Options(pieceLength = 16 * 1024))).infoHashV1)
        assertTrue(t.magnet().startsWith("magnet:?xt=urn:btih:${t.infoHashV1}&dn=My%20Album&tr=https%3A%2F%2Ft.test%2Fannounce"))
        val single = TorrentReader.read(TorrentCreator.create(File(dir, "a.bin")))
        assertEquals(listOf("a.bin"), single.files.map { it.displayPath }); assertEquals(2, single.pieceCount)
        try { TorrentCreator.create(File(d, "empty").also { it.mkdirs() }); fail() } catch (_: java.io.IOException) { }
        try { TorrentCreator.create(dir, TorrentCreator.Options(pieceLength = 1000)); fail() } catch (_: IllegalArgumentException) { }
        try { TorrentCreator.create(dir) { _, _ -> false }; fail() } catch (_: java.io.IOException) { }
        assertEquals(16 * 1024L, TorrentCreator.autoPieceLength(1000)); assertEquals(16L * 1024 * 1024, TorrentCreator.autoPieceLength(1L shl 40)); assertEquals(1024 * 1024L, TorrentCreator.autoPieceLength(1L shl 30))
    }

    private fun torrent(info: Map<String, Any>, extra: Map<String, Any> = emptyMap()) = Bencode.encode(mapOf("info" to info) + extra)
    private val twenty = ByteArray(20)

    @Test fun readerRefusesMalformedAndHostileTorrents() {
        val good = mapOf("name" to "n", "piece length" to 16384L, "pieces" to twenty, "length" to 100L)
        assertEquals(100L, TorrentReader.read(torrent(good)).totalBytes)
        fun files(vararg f: Map<String, Any>) = mapOf("name" to "n", "piece length" to 16384L, "pieces" to twenty, "files" to f.toList())
        val bad = listOf(
            good - "name", good + ("name" to "../x"), good + ("name" to "a/b"), good + ("name" to ".."), good + ("name" to "C:"), good - "pieces", good + ("pieces" to ByteArray(19)), good + ("pieces" to ByteArray(0)),
            good + ("piece length" to 0L), good + ("piece length" to (1L shl 40)), good + ("length" to -1L), good + ("length" to 16384L * 5), good - "length",
            files(mapOf("length" to 1L, "path" to listOf("..", "etc", "passwd"))), files(mapOf("length" to 1L, "path" to listOf("a/b"))), files(mapOf("length" to 1L, "path" to emptyList<String>())),
            files(mapOf("length" to 1L, "path" to listOf("a")), mapOf("length" to 1L, "path" to listOf("A"))), files(mapOf("length" to Long.MAX_VALUE, "path" to listOf("a")), mapOf("length" to Long.MAX_VALUE, "path" to listOf("b"))),
            files(mapOf("path" to listOf("a"))), files(mapOf("length" to 1L, "path" to List(40) { "d" })),
        )
        for ((i, b) in bad.withIndex()) { try { TorrentReader.read(torrent(b)); fail("accepted hostile torrent #$i") } catch (_: TorrentFormatException) { } }
        try { TorrentReader.read(torrent(files(*Array(20) { mapOf("length" to 1L, "path" to listOf("f$it")) }), emptyMap()), TorrentLimits(maxFiles = 10)); fail() } catch (_: TorrentFormatException) { }
        for (junk in listOf("le", "i1e", "d4:infoi1ee", "de")) { try { TorrentReader.read(junk.toByteArray()); fail(junk) } catch (_: TorrentFormatException) { } }
        val odd = TorrentReader.read(torrent(files(mapOf("length" to 5L, "path" to listOf("ok.txt")), mapOf("length" to 0L, "path" to listOf("link"), "attr" to "l")),
            mapOf("announce" to "http://t/a", "announce-list" to listOf(listOf("javascript:x", "udp://u:1"), listOf("ftp://no")), "url-list" to "https://w/seed", "comment" to "c")))
        assertEquals(listOf("ok.txt"), odd.files.map { it.displayPath }); assertEquals(1, odd.warnings.size); assertEquals(listOf(listOf("http://t/a"), listOf("udp://u:1")), odd.trackers); assertEquals(listOf("https://w/seed"), odd.webSeeds)
    }

    @Test fun magnetFileIndexSelection() {
        assertEquals(listOf(0, 2, 4, 5, 6), MagnetSelect.fileIndices("magnet:?xt=urn:btih:abc&so=0,2,4-6")); assertEquals(listOf(1, 2), MagnetSelect.fileIndices("magnet:?so=2%2C1,1&xt=urn:btih:abc"))
        assertNull(MagnetSelect.fileIndices("magnet:?xt=urn:btih:abc"))
        for (bad in listOf("so=", "so=a", "so=5-1", "so=-1", "so=1,,2", "so=0-999999999", "so=1-x")) assertNull(bad, MagnetSelect.fileIndices("magnet:?xt=urn:btih:abc&$bad"))
        assertEquals("0,2,4-6", MagnetSelect.format(listOf(6, 4, 0, 5, 2, 2, -1))); assertEquals("", MagnetSelect.format(emptyList()))
        assertArrayEquals(booleanArrayOf(true, false, true), MagnetSelect.selection(listOf(0, 2, 9), 3))
        assertNull(MagnetSelect.afterTimeout(null, 3, 5, 30)); assertArrayEquals(booleanArrayOf(true, true, true), MagnetSelect.afterTimeout(null, 3, 30, 30))
        assertArrayEquals(booleanArrayOf(false, true), MagnetSelect.afterTimeout(booleanArrayOf(false, true), 2, 99, 30))
    }
}
