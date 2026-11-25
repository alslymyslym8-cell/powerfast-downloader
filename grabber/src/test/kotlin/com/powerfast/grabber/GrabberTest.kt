package com.powerfast.grabber

import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.HttpResponse
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

class GrabberTest {
    private lateinit var dir: File
    @Before fun setUp() { dir = java.nio.file.Files.createTempDirectory("pf-grabber").toFile() }
    @After fun tearDown() { dir.deleteRecursively() }

    private class Page(val body: ByteArray, val type: String = "text/html; charset=utf-8", val code: Int = 200, val headers: Map<String, String> = emptyMap(), var failFirst: Int = 0)

    private class Site(val pages: MutableMap<String, Page> = HashMap()) : HttpClient {
        val log = java.util.Collections.synchronizedList(ArrayList<HttpRequest>())
        fun html(url: String, body: String) { pages[url] = Page(body.toByteArray()) }
        fun file(url: String, size: Int, type: String = "application/octet-stream", headers: Map<String, String> = emptyMap()) { pages[url] = Page(ByteArray(size) { 1 }, type, headers = headers) }
        fun requested(url: String) = log.count { it.url == url }
        override fun execute(request: HttpRequest): HttpResponse {
            log += request
            val p = pages[request.url] ?: return HttpResponse(404, emptyMap(), ByteArray(0).inputStream(), request.url)
            synchronized(p) { if (p.failFirst > 0) { p.failFirst--; throw java.io.IOException("reset") } }
            if (request.headers["If-Modified-Since"] != null && p.headers["Last-Modified"] != null) return HttpResponse(304, emptyMap(), ByteArray(0).inputStream(), request.url)
            val h = HashMap<String, List<String>>()
            h["Content-Type"] = listOf(p.type); h["Content-Length"] = listOf(p.body.size.toString())
            p.headers.forEach { (k, v) -> h[k] = listOf(v) }
            return HttpResponse(p.code, h, (if (request.method == "HEAD") ByteArray(0) else p.body).inputStream(), request.url)
        }
    }

    private fun site(): Site = Site().apply {
        html("http://s.test/", """<title>Home</title><a href="/a.html">A</a> <a href="/docs/">Docs</a> <a href="/files/one.zip">One archive</a>
            <a href="http://other.test/x.html">ext</a> <a href="/account/logout">bye</a> <img src="/img/logo.png"><link rel="stylesheet" href="/s.css"><a href="/private/p.html">P</a>""")
        html("http://s.test/a.html", """<a href="/b.html">B</a> <a href="/files/two.pdf">Two</a> <a href="/files/one.zip">again</a> <a href="/missing.bin">gone</a>""")
        html("http://s.test/b.html", """<a href="/c.html">C</a> <a href="/files/deep.zip">deep</a>""")
        html("http://s.test/c.html", """<a href="/files/deeper.zip">deeper</a>""")
        html("http://s.test/docs/", """<a href="guide.pdf">Guide</a> <a href="../">up</a> <a href="sub/">sub</a>""")
        html("http://s.test/docs/sub/", """<a href="x.txt">x</a>""")
        html("http://s.test/private/p.html", """<a href="/files/secret.zip">s</a>""")
        html("http://other.test/x.html", """<a href="/y.zip">y</a>""")
        file("http://s.test/files/one.zip", 5000); file("http://s.test/files/two.pdf", 300, "application/pdf"); file("http://s.test/files/deep.zip", 10); file("http://s.test/files/deeper.zip", 10)
        file("http://s.test/docs/guide.pdf", 800, "application/pdf"); file("http://s.test/docs/sub/x.txt", 3, "text/plain"); file("http://s.test/img/logo.png", 50, "image/png")
        pages["http://s.test/s.css"] = Page("body{background:url(/img/bg.png)}".toByteArray(), "text/css")
        file("http://s.test/img/bg.png", 60, "image/png"); file("http://s.test/files/secret.zip", 9); file("http://other.test/y.zip", 9)
        pages["http://s.test/robots.txt"] = Page("User-agent: *\nDisallow: /private/\n".toByteArray(), "text/plain")
    }

    private fun project(change: (GrabberProject) -> GrabberProject = { it }) = change(GrabberProject("t", listOf("http://s.test/"), depth = 1, waitMillis = 0))
    private fun grab(s: Site, p: GrabberProject, out: File? = null, inline: Boolean = false, login: Map<String, String> = emptyMap()) = SiteGrabber(p, s, out, login, inline, sleeper = {}).run()

    @Test fun exploresToDepthAndListsFilesWithSizes() {
        val s = site()
        val r = grab(s, project())
        val files = r.items.filter { it.kind == ItemKind.FILE && it.status == ItemStatus.FOUND }.associateBy { it.fileName }
        assertEquals(setOf("one.zip", "two.pdf", "guide.pdf", "logo.png"), files.keys)
        assertEquals(5000L, files["one.zip"]!!.sizeBytes); assertEquals("One archive", files["one.zip"]!!.description); assertEquals("http://s.test/", files["one.zip"]!!.foundOn)
        assertEquals(setOf("http://s.test/", "http://s.test/a.html", "http://s.test/docs/"), r.items.filter { it.kind == ItemKind.PAGE }.map { it.url }.toSet())
        assertEquals(3, r.stats.pagesFetched); assertEquals("DONE", r.stats.endedBy)
        assertEquals(1, r.broken().size); assertEquals("missing.bin", r.broken()[0].fileName); assertEquals(404, r.broken()[0].httpCode)
        assertEquals(1, s.requested("http://s.test/files/one.zip"))
        assertEquals(listOf("logo.png"), r.pictures().map { it.fileName })
        assertEquals(4, r.filesForDownloadList().size)
        assertTrue(s.log.none { it.method !in setOf("GET", "HEAD") })
    }

    @Test fun neverRequestsLogoutOtherHostsOrRobotsDisallowed() {
        val s = site()
        val r = grab(s, project { it.copy(depth = 3) })
        assertEquals(0, s.requested("http://s.test/account/logout")); assertEquals(0, s.requested("http://other.test/x.html")); assertEquals(0, s.requested("http://s.test/private/p.html"))
        assertEquals(1, r.stats.skipped[SkipReason.LOGOUT]); assertEquals(1, r.stats.skipped[SkipReason.HOST]); assertEquals(1, r.stats.skipped[SkipReason.ROBOTS])
        assertTrue(r.items.any { it.fileName == "deeper.zip" })
        // robots can be switched off by the user for their own site
        val s2 = site()
        grab(s2, project { it.copy(obeyRobots = false) })
        assertEquals(1, s2.requested("http://s.test/private/p.html")); assertEquals(0, s2.requested("http://s.test/robots.txt"))
    }

    @Test fun depthZeroAndInfiniteDepth() {
        assertEquals(1, grab(site(), project { it.copy(depth = 0) }).stats.pagesFetched)
        val r = grab(site(), project { it.copy(depth = -1) })
        assertEquals(6, r.stats.pagesFetched)
        assertEquals(1, r.stats.skipped[SkipReason.ROBOTS])
    }

    @Test fun filtersByTypeSizeRegexAndDirectories() {
        var r = grab(site(), project { it.copy(depth = 3, acceptExtensions = setOf("zip")) })
        assertEquals(setOf("one.zip", "deep.zip", "deeper.zip"), r.items.filter { it.kind == ItemKind.FILE }.map { it.fileName }.toSet())
        r = grab(site(), project { it.copy(depth = 3, acceptExtensions = setOf("zip"), minBytes = 100) })
        assertEquals(listOf("one.zip"), r.items.filter { it.kind == ItemKind.FILE }.map { it.fileName }); assertEquals(2, r.stats.skipped[SkipReason.SIZE])
        r = grab(site(), project { it.copy(rejectExtensions = setOf("png"), rejectRegex = "two\\.") })
        assertEquals(setOf("one.zip", "guide.pdf"), r.items.filter { it.kind == ItemKind.FILE && it.status == ItemStatus.FOUND }.map { it.fileName }.toSet())
        r = grab(site(), project { it.copy(depth = 3, excludeDirs = listOf("/docs")) })
        assertTrue(r.items.none { it.url.contains("/docs/") })
        r = grab(site(), project { it.copy(depth = 3, pageExclude = listOf("*/a.html")) })
        assertTrue(r.items.none { it.fileName == "two.pdf" }); assertEquals(1, r.stats.skipped[SkipReason.PAGE_FILTER])
    }

    @Test fun noParentKeepsTheCrawlBelowTheStartFolder() {
        val s = site()
        val r = SiteGrabber(GrabberProject("d", listOf("http://s.test/docs/"), depth = 5, noParent = true, waitMillis = 0), s, sleeper = {}).run()
        assertEquals(setOf("guide.pdf", "x.txt"), r.items.filter { it.kind == ItemKind.FILE }.map { it.fileName }.toSet())
        assertEquals(0, s.requested("http://s.test/")); assertEquals(1, r.stats.skipped[SkipReason.PARENT])
    }

    @Test fun hostScopes() {
        val s = site(); s.html("http://cdn.s.test/p.html", "<a href='/f.zip'>f</a>"); s.file("http://cdn.s.test/f.zip", 7)
        s.html("http://s.test/", "<a href='http://cdn.s.test/p.html'>cdn</a> <a href='http://other.test/x.html'>o</a>")
        assertEquals(1, grab(s, project { it.copy(depth = 2) }).stats.pagesFetched)
        val main = grab(s, project { it.copy(depth = 2, hostScope = HostScope.MAIN_DOMAIN) })
        assertEquals(listOf("f.zip"), main.items.filter { it.kind == ItemKind.FILE }.map { it.fileName }); assertEquals(0, s.requested("http://other.test/x.html"))
        val span = grab(s, project { it.copy(depth = 2, hostScope = HostScope.SPAN_HOSTS, allowedDomains = listOf("other.test")) })
        assertEquals(listOf("y.zip"), span.items.filter { it.kind == ItemKind.FILE }.map { it.fileName })
        assertEquals("example.co.uk", Scope.registrable("a.b.example.co.uk")); assertEquals("example.com", Scope.registrable("www.example.com")); assertEquals("10.0.0.1", Scope.registrable("10.0.0.1"))
    }

    @Test fun limitsStopTheCrawl() {
        assertEquals("MAX_PAGES", grab(site(), project { it.copy(depth = -1, maxPages = 2) }).stats.endedBy)
        val r = grab(site(), project { it.copy(depth = -1, maxFiles = 2) })
        assertEquals("MAX_FILES", r.stats.endedBy); assertEquals(2, r.items.count { it.kind == ItemKind.FILE })
        var n = 0
        val stopped = SiteGrabber(project { it.copy(depth = -1) }, site(), sleeper = {}).run { n++ > 1 }
        assertEquals("STOPPED", stopped.stats.endedBy)
    }

    @Test fun retriesTransientErrorsUpToTheLimit() {
        val s = site(); s.pages["http://s.test/a.html"]!!.failFirst = 2
        var r = grab(s, project { it.copy(retryLimit = 2) })
        assertEquals(2, r.stats.retries); assertTrue(r.items.any { it.fileName == "two.pdf" })
        val s2 = site(); s2.pages["http://s.test/a.html"]!!.failFirst = 5
        r = grab(s2, project { it.copy(retryLimit = 1) })
        assertEquals(1, r.stats.errors); assertTrue(r.items.none { it.fileName == "two.pdf" }); assertTrue(r.broken().any { it.url.endsWith("/a.html") })
    }

    @Test fun politePacingUsesWaitRandomWaitAndCrawlDelay() {
        val s = site(); s.pages["http://s.test/robots.txt"] = Page("User-agent: PowerFast\nCrawl-delay: 2\n".toByteArray(), "text/plain")
        val sleeps = ArrayList<Long>()
        var now = 0L
        SiteGrabber(project { it.copy(waitMillis = 100, randomWait = false, concurrency = 1) }, s, sleeper = { ms -> synchronized(sleeps) { sleeps += ms; now += ms } }, clock = { now }).run()
        assertTrue(sleeps.count { it == 2000L } >= 5)
        sleeps.clear(); now = 0
        SiteGrabber(project { it.copy(waitMillis = 1000, randomWait = true, concurrency = 1, obeyRobots = false) }, site(), sleeper = { ms -> synchronized(sleeps) { sleeps += ms; now += ms } }, random = java.util.Random(7), clock = { now }).run()
        val waits = sleeps.filter { it > 0 }
        assertTrue(waits.all { it in 500..1500 }); assertTrue(waits.distinct().size > 3)
    }

    @Test fun loginHeadersGoOnlyToTheStartHost() {
        val s = site()
        grab(s, project { it.copy(depth = 2, hostScope = HostScope.SPAN_HOSTS, userAgent = "UA") }, login = mapOf("Cookie" to "sid=1"))
        assertTrue(s.log.filter { it.url.startsWith("http://s.test/") && !it.url.endsWith("robots.txt") }.all { it.headers["Cookie"] == "sid=1" })
        val other = s.log.filter { it.url.startsWith("http://other.test/") }
        assertTrue(other.isNotEmpty()); assertTrue(other.all { it.headers["Cookie"] == null && it.headers["User-Agent"] == "UA" })
        assertTrue(s.log.filter { it.url.endsWith("robots.txt") }.all { it.headers["Cookie"] == null })
    }

    @Test fun spiderModeSavesNothingAndReportsBrokenLinks() {
        val out = File(dir, "o")
        val r = grab(site(), project { it.copy(spiderOnly = true, convertLinks = true, pageRequisites = true) }, out)
        assertEquals(1, r.broken().size); assertFalse(out.exists()); assertEquals(1, r.stats.brokenLinks)
    }

    @Test fun mirrorSavesPagesAndRequisitesWithConvertedLinks() {
        val out = File(dir, "m")
        val p = GrabberTemplates.create("mirror", "m", "http://s.test/")!!.copy(waitMillis = 0)
        val r = grab(site(), p, out, inline = true)
        val home = File(out, "s.test/index.html").readText()
        assertTrue(home.contains("href=\"a.html\"")); assertTrue(home.contains("href=\"docs/index.html\"")); assertTrue(home.contains("src=\"img/logo.png\""))
        assertTrue(home.contains("href=\"files/one.zip\"")); assertTrue("unsaved targets become absolute", home.contains("href=\"http://other.test/x.html\""))
        assertTrue(File(out, "s.test/docs/index.html").readText().contains("href=\"../index.html\""))
        assertEquals(50, File(out, "s.test/img/logo.png").length()); assertEquals(5000, File(out, "s.test/files/one.zip").length())
        assertTrue(File(out, "s.test/s.css").exists())
        assertTrue(r.items.filter { it.kind == ItemKind.REQUISITE }.all { it.status == ItemStatus.SAVED })
        assertTrue(out.walk().none { it.name.endsWith(".pfpart") })
        assertTrue(r.filesForDownloadList().isEmpty())
    }

    @Test fun timestampingSkipsUnchangedFiles() {
        val out = File(dir, "t")
        val s = site(); s.pages["http://s.test/files/one.zip"] = Page(ByteArray(5000), "application/zip", headers = mapOf("Last-Modified" to "Wed, 01 Jan 2025 00:00:00 GMT"))
        val p = project { it.copy(acceptExtensions = setOf("zip"), existing = ExistingFilePolicy.NEWER_ONLY, depth = 0) }
        assertEquals(ItemStatus.SAVED, grab(s, p, out, inline = true).items.first { it.fileName == "one.zip" }.status)
        assertEquals(1735689600000L, File(out, "s.test/files/one.zip").lastModified())
        val second = grab(s, p, out, inline = true).items.first { it.fileName == "one.zip" }
        assertEquals(ItemStatus.UNCHANGED, second.status)
        assertTrue(s.log.last { it.url.endsWith("one.zip") && it.method == "GET" }.headers.containsKey("If-Modified-Since"))
        s.log.clear()
        assertEquals(ItemStatus.UNCHANGED, grab(s, p.copy(existing = ExistingFilePolicy.SKIP), out, inline = true).items.first { it.fileName == "one.zip" }.status)
        assertEquals(0, s.requested("http://s.test/files/one.zip"))
        assertTrue(Timestamping.needsDownload(true, 10, 1000, 11, null)); assertFalse(Timestamping.needsDownload(true, 10, 5000, 10, 4000)); assertTrue(Timestamping.needsDownload(true, 10, 5000, 10, 9000)); assertTrue(Timestamping.needsDownload(false, 0, 0, null, null))
        assertEquals("Wed, 1 Jan 2025 00:00:00 GMT", Timestamping.formatHttpDate(1735689600000L))
    }

    @Test fun deleteAfterKeepsNothing() {
        val out = File(dir, "d")
        val r = grab(site(), project { it.copy(depth = 0, deleteAfter = true, pageRequisites = true, convertLinks = true) }, out, inline = true)
        assertTrue(r.stats.bytesFetched > 5000); assertTrue(!out.exists() || out.walk().none { it.isFile })
    }

    @Test fun hidesDuplicatesFoundInDifferentPlaces() {
        val s = site(); s.html("http://s.test/", "<a href='/m1/setup.zip'>1</a><a href='/m2/setup.zip'>2</a><a href='/m3/setup.zip'>3</a>")
        s.file("http://s.test/m1/setup.zip", 77); s.file("http://s.test/m2/setup.zip", 77); s.file("http://s.test/m3/setup.zip", 78)
        assertEquals(2, grab(s, project()).items.count { it.kind == ItemKind.FILE })
        assertEquals(3, grab(s, project { it.copy(hideDuplicates = false) }).items.count { it.kind == ItemKind.FILE })
    }

    @Test fun mirrorPathsAreSafeAndUnique() {
        val m = MirrorPaths(SaveLayout.KEEP_STRUCTURE)
        assertEquals("h.test/index.html", m.pathFor("http://h.test/", true))
        assertEquals("h.test/a/b.html", m.pathFor("http://h.test/a/b", true))
        val q1 = m.pathFor("http://h.test/dl.php?id=1", false); val q2 = m.pathFor("http://h.test/dl.php?id=2", false)
        assertNotEquals(q1, q2); assertTrue(q1.startsWith("h.test/dl_")); assertEquals(q1, m.pathFor("http://h.test/dl.php?id=1", false))
        val evil = m.pathFor("http://h.test/%2e%2e/%2e%2e/etc/passwd", false)
        assertFalse(evil.split('/').any { it == ".." }); assertTrue(m.fileFor(dir, evil).path.startsWith(dir.canonicalPath))
        assertFalse(m.pathFor("http://h.test/a%2Fb%5Cc/con.txt", false).contains('\\'))
        assertNotEquals(m.pathFor("http://h.test/Same.txt", false).lowercase(), m.pathFor("http://h.test/same.txt", false).lowercase())
        val single = MirrorPaths(SaveLayout.SINGLE_FOLDER)
        assertEquals("a.zip", single.pathFor("http://h/x/a.zip", false)); assertEquals("a (2).zip", single.pathFor("http://h/y/a.zip", false))
        val cat = MirrorPaths(SaveLayout.BY_CATEGORY)
        assertEquals("Images/p.png", cat.pathFor("http://h/p.png", false)); assertEquals("Documents/d.pdf", cat.pathFor("http://h/d.pdf", false)); assertEquals("Pages/index.html", cat.pathFor("http://h/", true))
        assertEquals("../img/a%20b.png", MirrorPaths.relative("h/docs/index.html", "h/img/a b.png")); assertEquals("b.html", MirrorPaths.relative("h/a.html", "h/b.html"))
    }

    @Test fun linkConverterKeepsMarkupAndFragments() {
        val html = "<base href=\"/x/\"><p class=a>t</p><a class=\"k\" href='page.html#sec'>l</a><img alt=\"q\" src=pic.png><a href=\"mailto:a@b.c\">m</a>"
        val out = LinkConverter.convert(html, "http://h/dir/index.html", "h/dir/index.html") { if (it == "http://h/x/page.html") "h/x/page.html" else null }
        assertEquals("<p class=a>t</p><a class=\"k\" href=\"../x/page.html#sec\">l</a><img alt=\"q\" src=\"http://h/x/pic.png\"><a href=\"mailto:a@b.c\">m</a>", out)
    }

    @Test fun robotsRules() {
        val r = Robots.parse("User-agent: *\nDisallow: /a/\nAllow: /a/public/\nDisallow: /*.pdf$\nCrawl-delay: 1.5\nSitemap: http://h/s.xml\n\nUser-agent: PowerFast\nUser-agent: Other\nDisallow: /only-us/\n", "PowerFast")
        assertTrue(r.allows("/a/x")); assertFalse(r.allows("/only-us/x")); assertNull(r.crawlDelayMillis)
        val g = Robots.parse("User-agent: *\nDisallow: /a/\nAllow: /a/public/\nDisallow: /*.pdf$\nCrawl-delay: 1.5\nSitemap: http://h/s.xml\n", "PowerFast")
        assertFalse(g.allows("/a/x")); assertTrue(g.allows("/a/public/x")); assertFalse(g.allows("/d/f.pdf")); assertTrue(g.allows("/d/f.pdf?x")); assertTrue(g.allows("/b"))
        assertEquals(1500L, g.crawlDelayMillis); assertEquals(listOf("http://h/s.xml"), g.sitemaps)
        assertTrue(Robots.parse("garbage\n\u0000<html>").allows("/x")); assertFalse(Robots.parse("User-agent: *\nDisallow: /").allows("/x"))
    }

    @Test fun projectJsonRoundTripTemplatesAndWizard() {
        val p = GrabberTemplates.create("images", "My pics", "https://s.test/gallery/")!!.copy(scheduleDaily = "03:30", allowedDomains = listOf("cdn.test"))
        assertEquals(p, GrabberProject.fromJson(GrabberProject.toJson(p)))
        assertTrue(GrabberTemplates.ids.all { GrabberTemplates.create(it, "n", "http://h/") != null }); assertNull(GrabberTemplates.create("nope", "n", "http://h/"))
        assertEquals(-1, GrabberTemplates.create("mirror", "n", "http://h/")!!.depth)
        val hostile = GrabberProject.fromJson("""{"name":"x","startUrls":["file:///etc","http://ok/"],"depth":999,"concurrency":500,"hostScope":"BOGUS","waitMillis":-5,"scheduleDaily":"rm -rf"}""")!!
        assertEquals(listOf("http://ok/"), hostile.startUrls); assertEquals(50, hostile.depth); assertEquals(8, hostile.concurrency); assertEquals(HostScope.SAME_HOST, hostile.hostScope); assertEquals(0, hostile.waitMillis); assertEquals("", hostile.scheduleDaily)
        assertNull(GrabberProject.fromJson("[]")); assertNull(GrabberProject.fromJson("{}"))
        assertFalse(GrabberProject.toJson(p).contains("Cookie", true))
        val w = GrabberWizard()
        assertFalse(w.next()); assertEquals(listOf("name_missing", "start_missing"), w.problems())
        w.update { it.copy(name = "N", startUrls = listOf("ftp://x")) }; assertEquals(listOf("start_invalid"), w.problems())
        w.update { it.copy(startUrls = listOf("https://s.test/")) }
        assertTrue(w.next()); assertTrue(w.next()); assertEquals(3, w.step)
        w.update { it.copy(hostScope = HostScope.SPAN_HOSTS) }; assertFalse(w.next())
        assertTrue(w.back()); assertEquals("N", w.project.name); assertTrue(w.next())
        w.update { it.copy(allowedDomains = listOf("a.test")) }; assertTrue(w.next())
        w.update { it.copy(acceptRegex = "(bad") }; assertFalse(w.canFinish)
        w.update { it.copy(acceptRegex = null, minBytes = 5, maxBytes = 1) }; assertFalse(w.canFinish)
        w.update { it.copy(maxBytes = 10) }; assertTrue(w.canFinish); assertFalse(w.next())
    }

    // ---- page saving ----
    private fun snapshotSite(): Site = Site().apply {
        html("http://p.test/page", """<html><head><title>T &amp; é</title><link rel="stylesheet" href="/s.css"><script src="/evil.js"></script><script>alert(1)</script></head>
            <body onload="x()"><img src="a.png" srcset="b.png 2x" alt="A"><a href="next.html#k" onclick="y()">n</a><a href="javascript:z()">j</a><p style="background:url(a.png)">é</p></body></html>""")
        pages["http://p.test/s.css"] = Page("@import 'more.css'; body{background:url(bg.png)} .x{background:url(/missing.png)}".toByteArray(), "text/css")
        pages["http://p.test/more.css"] = Page("p{color:red}".toByteArray(), "text/css")
        file("http://p.test/a.png", 30, "image/png"); file("http://p.test/b.png", 31, "image/png"); file("http://p.test/bg.png", 32, "image/png"); file("http://p.test/evil.js", 5, "text/javascript")
    }

    @Test fun captureAndSingleFileHtml() {
        val s = snapshotSite()
        val snap = PageSaver.capture("http://p.test/page", s, clock = { 1735689600000L })
        assertEquals(setOf("http://p.test/s.css", "http://p.test/a.png", "http://p.test/b.png", "http://p.test/more.css", "http://p.test/bg.png"), snap.resources.map { it.url }.toSet())
        assertEquals(listOf("http://p.test/missing.png"), snap.skipped); assertEquals(0, s.requested("http://p.test/evil.js")); assertEquals("T & é", snap.title)
        val one = PageSaver.singleFileHtml(snap)
        assertFalse(one.contains("<script")); assertFalse(one.contains("alert(1)")); assertFalse(one.contains("onload")); assertFalse(one.contains("onclick")); assertFalse(one.contains("javascript:"))
        assertTrue(one.contains("src=\"data:image/png;base64,")); assertTrue(one.contains("<style>p{color:red}")); assertTrue(one.contains("href=\"http://p.test/next.html#k\""))
        assertTrue(one.contains("url(&quot;data:image/png;base64,") || one.contains("url(\"data:image/png;base64,")); assertFalse(one.contains("srcset")); assertTrue(one.startsWith("<!-- Saved by PowerFast"))
        assertTrue(one.contains("</body></html>"))
    }

    @Test fun mhtmlAndWarcAndBundle() {
        val snap = PageSaver.capture("http://p.test/page", snapshotSite(), clock = { 1735689600000L })
        val m = String(PageSaver.mhtml(snap), Charsets.UTF_8)
        assertTrue(m.contains("Content-Type: multipart/related; type=\"text/html\"; boundary=\"")); assertTrue(m.contains("Content-Location: http://p.test/a.png")); assertTrue(m.contains("=C3=A9"))
        val boundary = Regex("boundary=\"([^\"]+)\"").find(m)!!.groupValues[1]
        assertEquals(snap.resources.size + 2, m.split("--$boundary").size - 1); assertTrue(m.trimEnd().endsWith("--$boundary--"))
        assertTrue(m.lines().filter { !it.startsWith("Content-Type: multipart") }.all { it.length <= 78 })
        var n = 0
        val w = PageSaver.warc(snap) { "00000000-0000-0000-0000-%012d".format(n++) }
        val text = String(w, Charsets.ISO_8859_1)
        assertEquals(snap.resources.size + 2, Regex("WARC/1\\.1\r\n").findAll(text).count()); assertTrue(text.contains("WARC-Type: warcinfo")); assertTrue(text.contains("WARC-Target-URI: http://p.test/a.png"))
        assertTrue(text.contains("WARC-Date: 2025-01-01T00:00:00Z")); assertTrue(text.contains("WARC-Record-ID: <urn:uuid:00000000-0000-0000-0000-000000000001>"))
        // every record's Content-Length is exact
        var pos = 0
        var records = 0
        while (pos < w.size) {
            val headEnd = text.indexOf("\r\n\r\n", pos); val len = Regex("Content-Length: (\\d+)").find(text.substring(pos, headEnd))!!.groupValues[1].toInt()
            pos = headEnd + 4 + len; assertEquals("\r\n\r\n", text.substring(pos, pos + 4)); pos += 4; records++
        }
        assertEquals(snap.resources.size + 2, records)
        val gz = PageSaver.warc(snap, gzip = true)
        assertEquals(0x1f, gz[0].toInt() and 0xff)
        val all = java.util.zip.GZIPInputStream(gz.inputStream()).readBytes()
        assertEquals(w.size, all.size)
        val names = ArrayList<String>()
        java.util.zip.ZipInputStream(PageSaver.bundle(snap).inputStream()).use { z -> while (true) { val e = z.nextEntry ?: break; names += e.name } }
        assertEquals(listOf("page.html", "page.mhtml", "page.warc", "manifest.json"), names)
    }

    @Test fun captureFailsCleanlyOnErrorPage() {
        try { PageSaver.capture("http://p.test/none", snapshotSite()); fail() } catch (_: java.io.IOException) { }
    }
}
