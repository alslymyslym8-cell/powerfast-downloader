package com.powerfast.parity

import com.powerfast.parity.batch.BatchPattern
import com.powerfast.parity.batch.BatchPlan
import com.powerfast.parity.capture.*
import com.powerfast.parity.grabber.*
import org.junit.Assert.*
import org.junit.Test
import java.math.BigInteger

class CaptureTest {
    @Test fun findsEveryKindOfLinkOnceAndTrimsPunctuation() {
        val text = "See https://a.example/x.zip, then (ftp://b.example/y.iso) and sftp://u@c.example:22/z.\nAgain https://a.example/x.zip؟ magnet:?xt=urn:btih:ABCDEF0123456789ABCDEF0123456789ABCDEF01&dn=x"
        val l = LinkExtractor.all(text)
        assertEquals(listOf("https://a.example/x.zip", "ftp://b.example/y.iso", "sftp://u@c.example:22/z", "magnet:?xt=urn:btih:ABCDEF0123456789ABCDEF0123456789ABCDEF01&dn=x"), l.map { it.url })
        assertEquals(listOf(LinkKind.HTTP, LinkKind.FTP, LinkKind.SFTP, LinkKind.MAGNET), l.map { it.kind })
    }

    @Test fun keepsBalancedBracketInLink() {
        assertEquals("https://en.example/wiki/A_(b)", LinkExtractor.first("(https://en.example/wiki/A_(b))")!!.url)
        assertNull(LinkExtractor.first("no links, http:// alone"))
    }

    @Test fun urlValidationCodes() {
        assertNull(UrlValidation.check("https://example.com/a"))
        assertNull(UrlValidation.check("ftp://example.com/a"))
        assertEquals(UrlProblem.EMPTY, UrlValidation.check("  "))
        assertEquals(UrlProblem.NO_SCHEME, UrlValidation.check("example.com/a.zip"))
        assertEquals(UrlProblem.UNSUPPORTED_SCHEME, UrlValidation.check("gopher://example.com/a"))
        assertEquals(UrlProblem.NO_HOST, UrlValidation.check("https:///a"))
        assertEquals(UrlProblem.HAS_SPACES, UrlValidation.check("https://example.com/a b"))
        assertEquals(UrlProblem.LOCAL_FILE, UrlValidation.check("file:///sdcard/a"))
        assertEquals("https://example.com/a.zip", UrlValidation.suggestFix("example.com/a.zip"))
        assertNull(UrlValidation.suggestFix("just words"))
    }

    @Test fun intentExtrasAndDeepLink() {
        val r = IntentSpec.parse(mapOf("url" to "https://e.com/a.zip", "name" to "../../etc/x.zip", "referer" to "https://e.com/", "cookies" to "a=b", "headers" to listOf("X-Token: 1", "Range: bytes=0-", "Bad: a\rb", "No colon"),
            "connections" to 99, "wifi_only" to true, "checksum" to "SHA256:" + "a".repeat(64)), null)
        assertEquals(1, r.entries.size); assertEquals("x.zip", r.entries[0].name)
        assertEquals(mapOf("X-Token" to "1", "Referer" to "https://e.com/", "Cookie" to "a=b"), r.headers)
        assertEquals(16, r.connections); assertTrue(r.wifiOnly); assertTrue(r.showEditor)
        assertEquals("sha256:" + "a".repeat(64), r.checksum)
        val d = IntentSpec.parse(emptyMap(), IntentSpec.deepLink("https://e.com/b%20c.zip?x=1&y=2", "n.zip"))
        assertEquals(listOf(IntentSpec.Entry("https://e.com/b%20c.zip?x=1&y=2", "n.zip")), d.entries)
        assertEquals("https://e.com/direct.zip", IntentSpec.parse(emptyMap(), "https://e.com/direct.zip").entries.single().url)
    }

    @Test fun intentMultiFileAndFlags() {
        val r = IntentSpec.parse(mapOf("urls" to listOf("https://e.com/1", "https://e.com/2", "javascript:alert(1)", "https://e.com/1"), "names" to listOf("a", "b"), "background" to "true", "secure_uri" to true), null)
        assertEquals(listOf("https://e.com/1", "https://e.com/2"), r.entries.map { it.url })
        assertEquals(listOf("a", "b"), r.entries.map { it.name })
        assertEquals(listOf("javascript:alert(1)"), r.rejected)
        assertFalse(r.showEditor); assertTrue(r.secureUri)
        assertEquals("https://e.com/•••", IntentSpec.displayUrl("https://e.com/secret?token=1", true))
    }

    @Test fun signedUrlCaveat() {
        val u = "https://b.s3.amazonaws.com/f?X-Amz-Algorithm=AWS4&X-Amz-Date=20261125T100000Z&X-Amz-Expires=3600&X-Amz-Signature=ab"
        val i = SignedUrls.inspect(u, 0)!!
        assertEquals("S3", i.provider)
        val t0 = SignedUrls.amzDate("20261125T100000Z")!!
        assertEquals(t0 + 3600, i.expiresAtEpochSeconds)
        assertFalse(SignedUrls.isExpired(i, t0 + 10)); assertTrue(SignedUrls.isExpired(i, t0 + 3600))
        assertNull(SignedUrls.inspect("https://e.com/f.zip?v=2", 0))
    }

    @Test fun optOutAndCaptureRules() {
        val o = SiteOptOut.decode("bank.example\n*.health.example\n# note")
        assertTrue(o.isOptedOut("https://www.bank.example/x")); assertTrue(o.isOptedOut("https://a.health.example/")); assertFalse(o.isOptedOut("https://other.example/"))
        val c = CaptureRules(CaptureRules.defaultExtensions, listOf(CaptureRule("cdn", """/dl/\d+$"""), CaptureRule("bad", "(")))
        assertEquals(CaptureRules.Decision.CAPTURE_BY_TYPE, c.decide("https://e.com/a/file.ZIP?x=1").decision)
        assertEquals("cdn", c.decide("https://e.com/dl/123").rule)
        assertEquals(CaptureRules.Decision.PAGE_ONLY, c.decide("https://e.com/page.html").decision)
        assertEquals(CaptureRules.Decision.PAGE_ONLY, c.decide("https://e.com/watch", "text/html; charset=utf-8").decision)
        assertEquals(CaptureRules.Decision.CAPTURE_BY_TYPE, c.decide("https://e.com/get", "video/mp4").decision)
    }

    @Test fun regexTesterReportsMatchesAndErrors() {
        val ok = RegexTester.test("""ep(\d+)\.mp4""", listOf("https://e.com/ep12.mp4", "https://e.com/x.zip"))
        assertNull(ok.error); assertEquals(1, ok.matchedCount); assertEquals(listOf("12"), ok.lines[0].groups)
        assertNotNull(RegexTester.test("(unclosed", listOf("a")).error)
    }

    @Test fun templatesAndHandOffArguments() {
        val item = Templates.Item("https://e.com/a.mp4", name = "a.mp4", referer = "https://e.com/")
        assertEquals("[a.mp4](https://e.com/a.mp4)", Templates.fill(Templates.builtIn.getValue("markdown"), item))
        assertEquals("{nope} e.com", Templates.fill("{nope} {host}", item))
        assertEquals(listOf("--referer=https://e.com/", "https://e.com/a.mp4"), Templates.arguments("--referer={referer}\n--cookie={cookies}\n{url}", item))
    }

    @Test fun shareCodesRecognisedLocally() {
        val hits = ShareCodes.recognise("hash 0123456789abcdef0123456789abcdef01234567 and https://e.com/a and powerfast://add?url=https%3A%2F%2Fe.com%2Fb")
        assertTrue(hits.any { it.kind == ShareCodes.Kind.INFO_HASH && it.asLink == "magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567" })
        assertTrue(hits.any { it.kind == ShareCodes.Kind.POWERFAST_LINK && it.asLink == "https://e.com/b" })
        assertTrue(hits.any { it.kind == ShareCodes.Kind.LINK && it.text == "https://e.com/a" })
    }

    @Test fun savedLinksRoundTrip() {
        val s = SavedLinks().add("https://e.com/1", "one\ttab", 1).add("https://e.com/2", "two", 2).add("https://e.com/1", "again", 3).add("nope", "x", 4)
        assertEquals(listOf("https://e.com/1", "https://e.com/2"), s.entries.map { it.url })
        assertEquals(s.entries, SavedLinks.decode(s.encode()).entries)
    }

    @Test fun batchPatternWithBigNumbersAndCap() {
        assertEquals(listOf("f08.zip", "f09.zip", "f10.zip"), BatchPattern.expand("f[08-10].zip"))
        assertEquals(listOf("a1", "a3", "a5"), BatchPattern.expand("a[1-5:2]"))
        assertEquals(listOf("c", "b", "a"), BatchPattern.expand("[c-a]"))
        assertEquals(listOf("x-red-1", "x-red-2", "x-blue-1", "x-blue-2"), BatchPattern.expand("x-{red,blue}-[1-2]"))
        val big = BatchPattern.preview("p[99999999999999999999-100000000000000000005].bin", cap = 4, show = 2)
        assertEquals(BigInteger.valueOf(7), big.total); assertTrue(big.capped); assertEquals(4, big.produced)
        assertEquals(listOf("p99999999999999999999.bin", "p100000000000000000000.bin"), big.first)
        assertEquals("p100000000000000000002.bin", big.last)
        val huge = BatchPattern.preview("[1-1000000000000000000000000]")
        assertTrue(huge.capped); assertEquals(1000, huge.produced)
        assertFalse(BatchPattern.hasPattern("https://e.com/plain[1].zip"))
        try { BatchPattern.parse("[1-5:0]"); fail() } catch (e: BatchPattern.PatternError) {}
    }

    @Test fun batchPlanCapsAndSummarises() {
        val urls = (1..105).map { "https://e.com/$it" } + listOf("https://e.com/1", "bad", "https://e.com/old")
        val p = BatchPlan.plan(urls, setOf("https://e.com/old"), "My: pack?", isValid = { UrlValidation.check(it) == null })
        assertEquals(100, p.accepted.size)
        assertEquals(mapOf(BatchPlan.SkipReason.OVER_CAP to 5, BatchPlan.SkipReason.DUPLICATE_IN_BATCH to 1, BatchPlan.SkipReason.INVALID to 1, BatchPlan.SkipReason.ALREADY_IN_LIST to 1), p.skippedByReason)
        assertEquals("My_ pack_", p.groupFolder)
        assertEquals(100, BatchPlan.page(urls, 0).size); assertEquals(108, BatchPlan.page(urls, 100).size)
    }

    private val page = """<html><head><title>Files &amp; more</title><base href="https://cdn.example/base/"></head><body>
        <a href="a.zip">Archive <b>one</b></a> <a href='/abs/b.pdf'>B</a> <a href="javascript:void(0)">x</a> <a href="#top">t</a>
        <a href="https://other.example/page">Other</a> <a href=next.html>Next</a>
        <img src="i/1.jpg" alt="pic" srcset="i/1@2x.jpg 2x, i/1@3x.jpg 3x"> <video src="v.mp4" poster="p.png"></video>
        <audio><source src="s.mp3" type="audio/mpeg"></audio> <iframe src="https://frames.example/f"></iframe>
        magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567&amp;dn=x </body></html>"""

    @Test fun pageLinksAreResolvedAndTyped() {
        val l = HtmlLinks.extract(page, "https://www.example/dir/index.html")
        val by = l.associateBy { it.url }
        assertEquals(GrabKind.ARCHIVE, by.getValue("https://cdn.example/base/a.zip").kind)
        assertEquals("Archive one", by.getValue("https://cdn.example/base/a.zip").text)
        assertEquals(GrabKind.DOCUMENT, by.getValue("https://cdn.example/abs/b.pdf").kind)
        assertEquals(GrabKind.IMAGE, by.getValue("https://cdn.example/base/i/1@3x.jpg").kind)
        assertEquals(GrabKind.VIDEO, by.getValue("https://cdn.example/base/v.mp4").kind)
        assertEquals(GrabKind.AUDIO, by.getValue("https://cdn.example/base/s.mp3").kind)
        assertEquals(GrabKind.FRAME, by.getValue("https://frames.example/f").kind)
        assertTrue(l.any { it.kind == GrabKind.MAGNET && it.url.endsWith("&dn=x") })
        assertTrue(l.none { it.url.startsWith("javascript") })
        assertEquals("Files & more", HtmlLinks.title(page))
    }

    @Test fun grabFilters() {
        val l = HtmlLinks.extract(page, "https://cdn.example/x").map { if (it.url.endsWith("a.zip")) it.copy(sizeBytes = 5_000) else it }
        assertEquals(setOf(GrabKind.IMAGE), GrabFilter(kinds = setOf(GrabKind.IMAGE)).apply(l).map { it.kind }.toSet())
        assertEquals(listOf("https://cdn.example/base/a.zip"), GrabFilter(extensions = setOf("zip")).apply(l).map { it.url })
        assertTrue(GrabFilter(minBytes = 10_000).apply(l).none { it.url.endsWith("a.zip") })
        assertTrue(GrabFilter(regex = """\.(mp3|mp4)$""").apply(l).all { it.url.endsWith("mp3") || it.url.endsWith("mp4") })
        assertTrue(GrabFilter(regex = "(").regexInvalid)
        assertTrue(GrabFilter(sameHostOnly = true).apply(l).none { it.url.contains("other.example") })
    }

    @Test fun crawlerHonoursDepthFramesLimitsAndErrors() {
        val site = mapOf(
            "https://s.example/" to """<a href="/p1">1</a><a href="/p2">2</a><a href="https://x.example/out">o</a><iframe src="/frame"></iframe><a href="/f0.zip">z</a>""",
            "https://s.example/p1" to """<a href="/f1.zip">z</a><a href="/p3">3</a>""",
            "https://s.example/frame" to """<a href="/in-frame.mp4">v</a>""",
            "https://s.example/p3" to """<a href="/f3.zip">z</a>""",
        )
        val fetch = PageFetcher { site[it] ?: throw java.io.IOException("404") }
        val d0 = Grabber(fetch, GrabOptions(maxDepth = 0)).run(listOf("https://s.example/"))
        assertEquals(2, d0.pagesRead) // start page + its frame
        assertTrue(d0.links.any { it.url.endsWith("in-frame.mp4") }); assertTrue(d0.links.none { it.url.endsWith("f1.zip") })
        val d1 = Grabber(fetch, GrabOptions(maxDepth = 1)).run(listOf("https://s.example/"))
        assertTrue(d1.links.any { it.url.endsWith("f1.zip") }); assertTrue(d1.links.none { it.url.endsWith("f3.zip") })
        assertEquals(setOf("https://s.example/p2"), d1.errors.keys); assertTrue(GrabNotice.SOME_PAGES_FAILED in d1.notices)
        val capped = Grabber(fetch, GrabOptions(maxDepth = 3, maxPages = 2)).run(listOf("https://s.example/"))
        assertEquals(2, capped.pagesRead); assertTrue(GrabNotice.PAGE_LIMIT_REACHED in capped.notices)
        val none = Grabber(fetch).run(listOf("https://s.example/missing"))
        assertTrue(GrabNotice.NOTHING_FOUND in none.notices)
        assertEquals("Files & more", GrabExport.packageFolder("Files & more", "https://e.com/"))
        assertEquals("a b", GrabExport.packageFolder("a/b", "https://e.com/"))
    }
}
