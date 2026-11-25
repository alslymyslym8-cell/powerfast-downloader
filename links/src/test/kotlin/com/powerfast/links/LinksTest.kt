package com.powerfast.links

import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.HttpResponse
import org.junit.Assert.*
import org.junit.Test
import java.util.Base64

class LinksTest {
    /** Scripted server: path → (code, headers, body). */
    private class FakeHttp(val routes: Map<String, (HttpRequest) -> Triple<Int, Map<String, String>, String>>) : HttpClient {
        val seen = ArrayList<HttpRequest>()
        override fun execute(request: HttpRequest): HttpResponse {
            synchronized(seen) { seen += request }
            val h = routes[request.url] ?: throw java.io.IOException("unreachable")
            val (code, headers, body) = h(request)
            return HttpResponse(code, headers.mapValues { listOf(it.value) }, body.toByteArray().inputStream(), headers["X-Final"] ?: request.url)
        }
    }

    // ---- patterns ----
    @Test fun expandsSetsAndRanges() {
        assertEquals(listOf("http://h/a1.zip", "http://h/a2.zip", "http://h/b1.zip", "http://h/b2.zip"), UrlPatterns.expand("http://h/{a,b}[1-2].zip").toList())
        assertEquals(listOf("f008", "f009", "f010"), UrlPatterns.expand("f[008-010]").toList())
        assertEquals(listOf("p1", "p4", "p7", "p10"), UrlPatterns.expand("p[1-10:3]").toList())
        assertEquals(listOf("xa", "xc", "xe"), UrlPatterns.expand("x[a-e:2]").toList())
        assertEquals(listOf("A", "B", "C"), UrlPatterns.expand("[A-C]").toList())
        assertEquals(6, UrlPatterns.count("{a,b,c}[1-2]"))
    }

    @Test fun literalBracketsAndEscapes() {
        assertEquals(listOf("http://[::1]/x?a[]=1"), UrlPatterns.expand("http://[::1]/x?a[]=1").toList())
        assertEquals(listOf("a[1-2]{x}"), UrlPatterns.expand("a\\[1-2\\]\\{x\\}").toList())
        assertFalse(UrlPatterns.isPattern("http://h/plain.zip"))
        assertTrue(UrlPatterns.isPattern("http://h/[1-3].zip"))
    }

    @Test fun patternLimitsAndErrors() {
        for (bad in listOf("[10-1]", "{a,,b}", "{open", "[1-5:0]", "[a-Z]")) {
            try { UrlPatterns.expand(bad).toList(); fail("accepted $bad") } catch (_: UrlPatterns.PatternException) { }
        }
        try { UrlPatterns.expand("[1-100000]"); fail() } catch (e: UrlPatterns.PatternException) { assertTrue(e.message!!.contains("limit")) }
        assertEquals(Long.MAX_VALUE, UrlPatterns.count("[1-999999999999][1-999999999999]"))
        assertEquals(3, UrlPatterns.expand("[1-2000000000:999999999]").count())
    }

    @Test fun wildcardBatchAndInference() {
        assertEquals(listOf("http://h/img07.jpg", "http://h/img08.jpg"), UrlPatterns.expandWildcard("http://h/img*.jpg", 7, 8, width = 2))
        assertEquals(listOf("pa", "pb"), UrlPatterns.expandWildcardLetters("p*", 'a', 'b'))
        try { UrlPatterns.expandWildcard("http://h/x.jpg", 1, 2); fail() } catch (_: UrlPatterns.PatternException) { }
        assertEquals("http://h/ep[01-12].mp4", UrlPatterns.inferFromSamples("http://h/ep01.mp4", "http://h/ep12.mp4"))
        assertEquals("http://h/p[9-120]/a", UrlPatterns.inferFromSamples("http://h/p9/a", "http://h/p120/a"))
        assertNull(UrlPatterns.inferFromSamples("http://h/a", "http://h/b"))
        assertEquals(12, UrlPatterns.expand(UrlPatterns.inferFromSamples("http://h/ep01.mp4", "http://h/ep12.mp4")!!).count())
    }

    // ---- foreign schemes ----
    private fun b64(s: String) = Base64.getEncoder().encodeToString(s.toByteArray())

    @Test fun decodesThunderFlashgetQqdlMotrixEd2k() {
        assertEquals(DecodedLink.Direct("http://h/f.zip", scheme = "thunder"), SchemeLinks.decode("thunder://" + b64("AAhttp://h/f.zipZZ")))
        assertEquals(DecodedLink.Direct("http://h/f.zip", scheme = "flashget"), SchemeLinks.decode("flashget://" + b64("[FLASHGET]http://h/f.zip[FLASHGET]") + "&abc"))
        assertEquals(DecodedLink.Direct("https://h/q", scheme = "qqdl"), SchemeLinks.decode("qqdl://" + b64("https://h/q")))
        assertEquals(DecodedLink.Direct("https://h/a b.zip", "x.zip", "https://r/", "motrix"), SchemeLinks.decode("motrix://new-task?uri=https%3A%2F%2Fh%2Fa%20b.zip&out=x.zip&referer=https%3A%2F%2Fr%2F"))
        assertEquals(DecodedLink.Ed2k("My File.avi", 1234, "0123456789abcdef0123456789abcdef"), SchemeLinks.decode("ed2k://|file|My%20File.avi|1234|0123456789ABCDEF0123456789ABCDEF|/"))
        assertTrue(SchemeLinks.decode("thunder://" + b64("AAmagnet:?xt=urn:btih:abcZZ")) is DecodedLink.Magnet)
        // nested and hostile payloads
        assertEquals(DecodedLink.Direct("http://h/n", scheme = "qqdl"), SchemeLinks.decode("thunder://" + b64("AAqqdl://" + b64("http://h/n") + "ZZ")))
        for (bad in listOf("thunder://!!!", "thunder://" + b64("nope"), "thunder://" + b64("AAfile:///etc/passwdZZ"), "thunder://" + b64("AAjavascript:alert(1)ZZ"), "ed2k://|file|x|notanumber|00|/", "motrix://new-task?x=1", "other://x")) {
            assertTrue(bad, SchemeLinks.decode(bad) is DecodedLink.Invalid)
        }
        assertTrue(SchemeLinks.handles("THUNDER://x")); assertFalse(SchemeLinks.handles("http://x"))
    }

    // ---- signed urls ----
    @Test fun readsExpiryOfSignedUrls() {
        val s3 = SignedUrls.inspect("https://b.s3.amazonaws.com/k?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Date=20260101T000000Z&X-Amz-Expires=3600&X-Amz-Signature=ab")!!
        assertEquals(SignedUrlInfo.Kind.S3_PRESIGNED_V4, s3.kind)
        assertEquals(1767225600000L, s3.startsAtMillis); assertEquals(1767225600000L + 3_600_000, s3.expiresAtMillis)
        val gcs = SignedUrls.inspect("https://storage.googleapis.com/b/o?X-Goog-Date=20260101T000000Z&X-Goog-Expires=60&X-Goog-Signature=ff")!!
        assertEquals(SignedUrlInfo.Kind.GCS_V4, gcs.kind); assertEquals(1767225660000L, gcs.expiresAtMillis)
        val sas = SignedUrls.inspect("https://a.blob.core.windows.net/c/b?sv=2022-11-02&st=2026-01-01T00%3A00%3A00Z&se=2026-01-02T00%3A00%3A00Z&sp=r&sig=x%2B")!!
        assertEquals(SignedUrlInfo.Kind.AZURE_SAS, sas.kind); assertEquals("r", sas.permissions); assertEquals(1767312000000L, sas.expiresAtMillis); assertEquals(1767225600000L, sas.startsAtMillis)
        assertEquals(SignedUrlInfo.Kind.S3_PRESIGNED_V2, SignedUrls.inspect("https://b.s3.amazonaws.com/k?AWSAccessKeyId=A&Expires=1767225600&Signature=s")!!.kind)
        assertEquals(SignedUrlInfo.Kind.CLOUDFRONT, SignedUrls.inspect("https://d.cloudfront.net/k?Expires=1767225600&Signature=s&Key-Pair-Id=K")!!.kind)
        assertEquals(1767225600000L, SignedUrls.inspect("https://cdn/x?token=abc&expires=1767225600")!!.expiresAtMillis)
        assertNull(SignedUrls.inspect("https://h/x?page=2&e=5"))
        assertNull(SignedUrls.inspect("https://h/x"))
    }

    @Test fun adviceAroundExpiry() {
        val info = SignedUrlInfo(SignedUrlInfo.Kind.GENERIC_EXPIRES, 1_000_000, 2_000_000)
        assertEquals(SignedUrls.Advice.NOT_YET_VALID, SignedUrls.advise(info, 500_000, null, 0))
        assertEquals(SignedUrls.Advice.EXPIRED, SignedUrls.advise(info, 2_000_000, null, 0))
        assertEquals(SignedUrls.Advice.WILL_NOT_FINISH, SignedUrls.advise(info, 1_500_000, 10_000_000, 1000))
        assertEquals(SignedUrls.Advice.START_NOW, SignedUrls.advise(info, 1_500_000, 1000, 1000))
        assertEquals(SignedUrls.Advice.OK, SignedUrls.advise(info.copy(expiresAtMillis = 99_000_000), 1_500_000, 1000, 1000))
    }

    // ---- link checker ----
    @Test fun checksLinksAndClassifies() {
        val http = FakeHttp(mapOf(
            "http://h/ok.zip" to { _ -> Triple(200, mapOf("Content-Length" to "1234", "Accept-Ranges" to "bytes", "Content-Type" to "application/zip"), "") },
            "http://h/gone" to { _ -> Triple(404, emptyMap(), "") },
            "http://h/busy" to { _ -> Triple(503, emptyMap(), "") },
            "http://h/login" to { _ -> Triple(401, emptyMap(), "") },
            "http://h/nohead" to { r -> if (r.method == "HEAD") Triple(405, emptyMap(), "") else Triple(206, mapOf("Content-Range" to "bytes 0-0/9999", "Content-Disposition" to "attachment; filename*=UTF-8''na%C3%AFve%20file.bin"), "x") },
            "http://h/page" to { _ -> Triple(200, mapOf("Content-Type" to "text/html; charset=utf-8"), "") },
            "http://h/evilname" to { _ -> Triple(200, mapOf("Content-Length" to "1", "Content-Disposition" to "attachment; filename=\"../../etc/passwd\""), "") },
        ))
        val c = LinkChecker(http)
        val ok = c.check("http://h/ok.zip")
        assertEquals(LinkStatus.ONLINE, ok.status); assertEquals(1234L, ok.sizeBytes); assertEquals(true, ok.resumable); assertEquals("ok.zip", ok.fileName)
        assertEquals(LinkStatus.OFFLINE, c.check("http://h/gone").status)
        assertEquals(LinkStatus.TEMPORARILY_UNAVAILABLE, c.check("http://h/busy").status)
        assertEquals(LinkStatus.NEEDS_LOGIN, c.check("http://h/login").status)
        val nh = c.check("http://h/nohead")
        assertEquals(LinkStatus.ONLINE, nh.status); assertEquals(9999L, nh.sizeBytes); assertEquals("naïve file.bin", nh.fileName)
        assertEquals(LinkStatus.WEB_PAGE, c.check("http://h/page").status)
        assertEquals(LinkStatus.ONLINE, c.check("http://h/page", expectFile = false).status)
        assertEquals("passwd", c.check("http://h/evilname").fileName)
        assertEquals(LinkStatus.UNKNOWN, c.check("http://h/unreachable").status)
        assertEquals(LinkStatus.UNSUPPORTED, c.check("ftp://h/x").status)
        assertEquals(LinkStatus.EXPIRED, LinkChecker(http) { 1767225600000L + 1 }.check("https://cdn/x?token=abc&expires=1767225600").status)
        assertEquals("green", LinkStatus.ONLINE.colour); assertEquals("red", LinkStatus.OFFLINE.colour)
        assertTrue(http.seen.none { it.method == "GET" && it.headers["Range"] == null })
    }

    @Test fun bulkCheckKeepsOrderAndSummarises() {
        val http = FakeHttp(mapOf("http://h/a" to { _ -> Triple(200, mapOf("Content-Length" to "10", "Content-Type" to "x/y"), "") }, "http://h/b" to { _ -> Triple(404, emptyMap(), "") },
            "http://h/c" to { _ -> Triple(200, mapOf("Content-Type" to "x/y", "Transfer-Encoding" to "chunked"), "") }))
        val urls = listOf("http://h/b", "http://h/a", "http://h/b", "http://h/c")
        val res = LinkChecker(http).checkAll(urls, parallel = 3)
        assertEquals(urls, res.map { it.url })
        assertEquals(LinkChecker.Summary(2, 2, 0, 10, 1), LinkChecker.summarize(res))
    }

    @Test fun recoversBrokenLinkFromMirrorOrHttps() {
        val http = FakeHttp(mapOf("http://h/f.zip" to { _ -> Triple(404, emptyMap(), "") }, "https://h/f.zip" to { _ -> Triple(200, mapOf("Content-Length" to "5", "Content-Type" to "a/b"), "") },
            "http://m/f.zip" to { _ -> Triple(200, mapOf("Content-Length" to "5", "Content-Type" to "a/b"), "") }))
        val c = LinkChecker(http)
        val broken = c.check("http://h/f.zip")
        assertEquals("https://h/f.zip", c.recover(broken).recoveredUrl)
        assertEquals("http://m/f.zip", c.recover(broken, listOf("http://dead/f.zip", "http://m/f.zip")).recoveredUrl)
        assertNull(c.recover(c.check("http://h/unreachable")).recoveredUrl)
    }

    // ---- import / export ----
    @Test fun importsAria2InputFileWithMirrorsAndOptions() {
        val text = "# comment\nhttp://a/f.iso\thttp://b/f.iso\tfile:///etc/passwd\n  out=f.iso\n  dir=/dl\n  header=X-A: 1\n  header=Cookie: zz=1\n  referer=http://r/\n  checksum=sha-256=ABCDEF\n  split=5\n" +
            "  max-download-limit=100K\n  on-download-complete=/bin/evil.sh\n\nhttps://c/second.bin\n  pause=true\njavascript:alert(1)\n"
        val out = ForeignLists.import(text)
        assertEquals(ListFormat.ARIA2_INPUT, out.format)
        assertEquals(2, out.entries.size); assertEquals(1, out.rejected)
        val e = out.entries[0]
        assertEquals("http://a/f.iso", e.url); assertEquals(listOf("http://b/f.iso"), e.mirrors); assertEquals("f.iso", e.fileName); assertEquals("/dl", e.folder)
        assertEquals(mapOf("X-A" to "1", "Cookie" to "zz=1", "Referer" to "http://r/"), e.headers)
        assertEquals("sha256:abcdef", e.checksum); assertEquals(5, e.connections); assertEquals(102400L, e.speedLimitBytesPerSecond)
        assertEquals(false, out.entries[1].autoStart)
        assertEquals(listOf("option 'on-download-complete' ignored"), out.warnings)
        assertFalse("secrets must not leak through toString", e.toString().contains("zz=1"))
        // round trip without secrets
        val exported = ForeignLists.exportAria2(out.entries)
        assertFalse(exported.contains("Cookie"))
        val again = ForeignLists.import(exported).entries
        assertEquals(e.copy(headers = e.headers - "Cookie"), again[0])
        assertTrue(ForeignLists.exportAria2(out.entries, includeSecrets = true).contains("header=Cookie: zz=1"))
    }

    @Test fun importsIdmEf2() {
        val text = "<\r\nhttp://h/a.zip\r\nreferer: http://h/\r\ncookie: sid=9\r\nUser-Agent: UA/1\r\n>\r\n<\r\nhttps://h/b.zip\r\n>\r\n<\r\nnot a url\r\n>\r\n"
        val out = ForeignLists.import(text, "export.ef2")
        assertEquals(ListFormat.IDM_EF2, out.format)
        assertEquals(listOf("http://h/a.zip", "https://h/b.zip"), out.entries.map { it.url }); assertEquals(1, out.rejected)
        assertEquals("UA/1", out.entries[0].headers["User-Agent"]); assertEquals("sid=9", out.entries[0].headers["Cookie"])
        assertEquals(ListFormat.IDM_EF2, ForeignLists.detect(text))
        val back = ForeignLists.import(ForeignLists.exportEf2(out.entries), "x.ef2")
        assertEquals(2, back.entries.size); assertNull(back.entries[0].headers["Cookie"])
    }

    @Test fun importsCrawljobBothShapes() {
        val props = "# job\ntext=http://h/1.rar http://h/2.rar\ndownloadFolder=/sd/Movies\npackageName=My Pack\nextractPasswords=[\"p1\",\"p2\"]\nautoStart=TRUE\nenabled=true\npriority=HIGHER\nchunks=4\n\ntext=https://h/single.bin\nfilename=renamed.bin\nautoStart=FALSE\n"
        val out = ForeignLists.import(props, "a.crawljob")
        assertEquals(3, out.entries.size)
        assertEquals("My Pack", out.entries[0].packageName); assertEquals(listOf("p1", "p2"), out.entries[1].archivePasswords); assertEquals(true, out.entries[0].autoStart)
        assertEquals(2, out.entries[0].priority); assertEquals(4, out.entries[0].connections); assertNull(out.entries[0].fileName)
        assertEquals("renamed.bin", out.entries[2].fileName); assertEquals(false, out.entries[2].autoStart)
        val json = ForeignLists.exportCrawljob(out.entries)
        val back = ForeignLists.import(json, "b.crawljob")
        assertEquals(out.entries.map { it.url }, back.entries.map { it.url }); assertEquals("/sd/Movies", back.entries[0].folder)
        assertEquals(1, ForeignLists.import("{bad", "c.crawljob").rejected)
    }

    @Test fun importsHtmlPlaylistsFeedsBookmarksCsv() {
        val html = "<!DOCTYPE NETSCAPE-Bookmark-file-1><DL><DT><A HREF=\"https://h/one.zip\">One</A><DT><A HREF=\"/rel.pdf\">Rel</A><DT><A HREF=\"javascript:x()\">J</A></DL>"
        val h = ForeignLists.import(html, baseUrl = "https://base/")
        assertEquals(ListFormat.HTML, h.format); assertEquals(listOf("https://h/one.zip", "https://base/rel.pdf"), h.entries.map { it.url }); assertEquals("One", h.entries[0].comment)
        val m3u = ForeignLists.import("#EXTM3U\n#EXTINF:123,Song A\nhttp://h/a.mp3\nrelative/b.mp3\n#EXTINF:1,C\nhttps://h/c.mp3\n")
        assertEquals(ListFormat.M3U, m3u.format); assertEquals(listOf("http://h/a.mp3", "https://h/c.mp3"), m3u.entries.map { it.url }); assertEquals("Song A", m3u.entries[0].comment); assertEquals(1, m3u.rejected)
        assertEquals(listOf("http://h/1.mp3", "http://h/2.mp3"), ForeignLists.import("[playlist]\nFile1=http://h/1.mp3\nTitle1=x\nFile2=http://h/2.mp3\n").entries.map { it.url })
        assertEquals(listOf("https://f/feed.xml"), ForeignLists.import("<opml><body><outline text=\"F\" xmlUrl=\"https://f/feed.xml\"/></body></opml>").entries.map { it.url })
        val feed = ForeignLists.import("<rss><channel><item><enclosure url=\"https://p/ep1.mp3?a=1&amp;b=2\" type=\"audio/mpeg\"/></item></channel></rss>")
        assertEquals(ListFormat.FEED_XML, feed.format); assertEquals(listOf("https://p/ep1.mp3?a=1&b=2"), feed.entries.map { it.url })
        val bm = ForeignLists.import("{\"children\":[{\"title\":\"T\",\"uri\":\"https://b/x\"},{\"children\":[{\"uri\":\"place:sort=8\"},{\"uri\":\"https://b/y\"}]}]}")
        assertEquals(ListFormat.BOOKMARKS_JSON, bm.format); assertEquals(listOf("https://b/x", "https://b/y"), bm.entries.map { it.url }); assertEquals(1, bm.rejected)
        val csv = ForeignLists.import("title,url,time_added\n\"A, with comma\",https://r/1,1\nB,notaurl,2\n", "pocket.csv")
        assertEquals(ListFormat.CSV, csv.format); assertEquals(listOf("https://r/1"), csv.entries.map { it.url }); assertEquals("A, with comma", csv.entries[0].comment); assertEquals(1, csv.rejected)
    }

    @Test fun plainTextAndEncryptedContainersAndLazyReading() {
        val p = ForeignLists.import("\uFEFFhttp://h/1\n\n# c\nsee https://h/2 here\nnothing\nmagnet:?xt=urn:btih:abc\n")
        assertEquals(ListFormat.PLAIN_TEXT, p.format); assertEquals(3, p.entries.size); assertEquals(1, p.rejected)
        val dlc = ForeignLists.import("AAAA", "links.dlc")
        assertTrue(dlc.entries.isEmpty()); assertEquals(1, dlc.warnings.size)
        // B-0126: a list far larger than memory would allow is consumed lazily
        var produced = 0
        val endless = object : java.io.Reader() {
            var n = 0L
            var pending = ""
            override fun read(cbuf: CharArray, off: Int, len: Int): Int {
                if (pending.isEmpty()) { pending = "http://h/${n++}\n"; produced++ }
                val k = minOf(len, pending.length); pending.toCharArray(cbuf, off, 0, k); pending = pending.substring(k); return k
            }
            override fun close() {}
        }
        assertEquals(listOf("http://h/0", "http://h/1", "http://h/2"), ForeignLists.plainSequence(endless).take(3).map { it!!.url }.toList())
        assertTrue(produced < 5000)
        assertEquals(2, ForeignLists.aria2Sequence("http://a/1\n  out=x\nhttp://a/2\n".reader()).count())
        assertEquals(1, ForeignLists.ef2Sequence("<\nhttp://a/1\n>\n".reader()).count())
    }

    @Test fun exportsNeverBreakLines() {
        val e = ImportedEntry("http://h/a\nINJECT", fileName = "x\n  on-download-complete=/bin/sh")
        assertEquals(2, ForeignLists.exportAria2(listOf(e)).trim().lines().size)
        assertEquals(1, ForeignLists.exportPlain(listOf(e)).lines().size)
    }

    // ---- clipboard ----
    @Test fun clipboardRules() {
        val text = "Get it: https://dl.site/file.zip, mirror (http://user:secret@m.site/file.zip) and https://ads.bad/x.zip\nhttps://dl.site/page.html\nmagnet:?xt=urn:btih:abc\nPassword: Tr0ub4dor&3\nكلمة السر: سر123\n"
        val f = ClipboardScanner.scan(text, ClipboardRules(extensions = setOf("zip", ".rar"), excludedSites = listOf("ads.bad"), skipEditor = true))
        assertEquals(listOf("https://dl.site/file.zip", "http://m.site/file.zip", "magnet:?xt=urn:btih:abc"), f.links)
        assertEquals(listOf("http://m.site/file.zip"), f.linksWithCredentials)
        assertEquals(listOf("Tr0ub4dor&3", "سر123"), f.archivePasswords)
        assertEquals(2, f.ignored)
        assertFalse("credentials found: the editor must be shown", f.addWithoutEditor)
        assertTrue(ClipboardScanner.scan("https://a/b.zip", ClipboardRules(skipEditor = true)).addWithoutEditor)
        assertTrue(ClipboardScanner.scan("https://a/b.zip", ClipboardRules(enabled = false)).links.isEmpty())
        assertEquals(1, ClipboardScanner.scan("https://a/private/b.zip https://a/c.zip", ClipboardRules(excludedAddresses = listOf("*/private/*"))).links.size)
        assertTrue(ClipboardScanner.extractPasswords("my password manager is nice").isEmpty())
    }

    // ---- staging ----
    @Test fun stagingPackagesFiltersAndAutoConfirm() {
        fun l(u: String, size: Long? = 100, st: LinkStatus = LinkStatus.ONLINE) = StagedLink(u, u.substringAfterLast('/'), size, st)
        val links = listOf(l("http://a.com/Movie.part1.rar"), l("http://b.com/Movie.part2.rar"), l("http://a.com/doc.pdf"), l("http://a.com/dead.zip", null, LinkStatus.OFFLINE),
            l("http://a.com/setup.exe"), l("http://a.com/song.mp3", 5), l("http://a.com/Movie.part1.rar"), l("http://a.com/disc.7z.001"), l("http://a.com/disc.7z.002"))
        val opts = StagingOptions(exclusions = listOf(LinkFilter(extensions = setOf("exe"))))
        val pk = Staging.stage(links, opts).associateBy { it.name }
        assertEquals(setOf("Movie", "Various", "Offline", "disc"), pk.keys)
        assertEquals(2, pk["Movie"]!!.links.size); assertEquals(200L, pk["Movie"]!!.totalBytes)
        assertEquals(listOf("doc.pdf", "song.mp3"), pk["Various"]!!.links.map { it.fileName })
        assertEquals(setOf("Movie (a.com)", "Movie (b.com)", "Various", "Offline", "disc"), Staging.stage(links, opts.copy(splitByHost = true)).map { it.name }.toSet())
        val packages = Staging.stage(links, opts)
        assertTrue(Staging.autoConfirm(packages, opts).toDownload.isEmpty())
        val c = Staging.autoConfirm(packages, opts.copy(autoConfirm = true, autoStart = true))
        assertEquals(6, c.toDownload.size); assertTrue(c.startNow); assertEquals(listOf("dead.zip"), c.kept.map { it.fileName })
        val small = LinkFilter(maxBytes = 10)
        assertEquals(listOf("song.mp3"), Staging.view(packages, small).flatMap { it.links }.map { it.fileName })
        assertEquals(5, Staging.autoConfirm(Staging.select(packages, small, selected = false), opts.copy(autoConfirm = true)).toDownload.size)
        assertTrue(LinkFilter(nameRegex = "part\\d+", hostPatterns = listOf("b.com")).matches(links[1])); assertFalse(LinkFilter(nameRegex = "(bad").matches(links[1]))
        assertNull(Staging.packageNameFor("plain.zip"))
    }

    @Test fun directHttpPolicyAndHistory() {
        assertTrue(Staging.acceptDirect(LinkCheck("http://h/a.bin", LinkStatus.ONLINE, sizeBytes = 5000, contentType = "application/octet-stream"), minBytes = 1000))
        assertFalse(Staging.acceptDirect(LinkCheck("http://h/a", LinkStatus.ONLINE, sizeBytes = 5000, contentType = "text/html")))
        assertFalse(Staging.acceptDirect(LinkCheck("http://h/a.bin", LinkStatus.ONLINE, sizeBytes = 10, contentType = "application/octet-stream"), minBytes = 1000))
        assertTrue(Staging.acceptDirect(LinkCheck("http://h/a.zip", LinkStatus.ONLINE, sizeBytes = 10, contentType = "text/html", fileName = "a.zip"), extensions = setOf("zip")))
        assertFalse(Staging.acceptDirect(LinkCheck("http://h/a.zip", LinkStatus.OFFLINE)))
        val h = AddHistory(max = 2)
        h.remember("/a", "P1", mapOf("connections" to "8", "cookieHeader" to "x"), "https://h/f.zip?token=SECRET")
        h.remember("/b", null); h.remember("/c", null); h.remember("/b", null)
        assertEquals(listOf("/b", "/c"), h.folders()); assertEquals(mapOf("connections" to "8"), h.lastSettings)
        assertEquals(listOf("https://h/f.zip?<redacted>"), h.urls())
        val copy = AddHistory(2).also { it.load(h.toMap()) }
        assertEquals(h.folders(), copy.folders()); assertEquals(h.lastSettings, copy.lastSettings)
        h.clearUrls(); assertTrue(h.urls().isEmpty())
    }

    // ---- crawler rules / recipe ----
    @Test fun crawlerRulesFiveTypes() {
        val json = """[
          {"rule":"REWRITE","name":"rw","pattern":"https?://short\\.test/(\\w+)","rewriteReplaceWith":"https://full.test/file/$1"},
          {"rule":"DIRECTHTTP","name":"direct","pattern":"https?://cdn\\.test/.+"},
          {"rule":"FOLLOWREDIRECT","name":"redir","pattern":"https?://r\\.test/.+"},
          {"rule":"DEEPDECRYPT","name":"deep","pattern":"https?://list\\.test/.+","deepPattern":"href=\"([^\"]+\\.zip)\"","packageNamePattern":"<h1>(.*?)</h1>"},
          {"rule":"SUBMITFORM","name":"form","pattern":"https?://form\\.test/.+"},
          {"rule":"BOGUS","pattern":"x"}, {"rule":"REWRITE","pattern":"(bad"}, {"rule":"REWRITE","pattern":"x"}, 5 ]"""
        val parsed = CrawlerRules.parse(json)
        assertEquals(5, parsed.rules.size); assertEquals(4, parsed.errors.size)
        val http = FakeHttp(mapOf("http://r.test/x" to { _ -> Triple(200, mapOf("X-Final" to "https://final.test/f.bin"), "") },
            "http://list.test/p" to { _ -> Triple(200, emptyMap(), "<h1>My &amp; Pack</h1><a href=\"/a.zip\">a</a> <a href=\"b.txt\">b</a> <a href=\"https://o.test/c.zip\">c</a>") }))
        assertEquals(listOf("https://full.test/file/abc"), CrawlerRules.apply("http://short.test/abc", parsed.rules).links)
        assertTrue(CrawlerRules.apply("https://cdn.test/a.bin", parsed.rules).direct)
        assertEquals(listOf("https://final.test/f.bin"), CrawlerRules.apply("http://r.test/x", parsed.rules, http).links)
        val deep = CrawlerRules.apply("http://list.test/p", parsed.rules, http)
        assertEquals(listOf("http://list.test/a.zip", "https://o.test/c.zip"), deep.links); assertEquals("My & Pack", deep.packageName)
        val form = CrawlerRules.apply("http://form.test/x", parsed.rules, http)
        assertNotNull(form.note); assertTrue(http.seen.none { it.url.contains("form.test") })
        assertEquals(listOf("http://none.test/"), CrawlerRules.apply("http://none.test/", parsed.rules).links)
        assertTrue(CrawlerRules.parse("nope").errors.isNotEmpty())
    }

    @Test fun apiRecipeResolvesRealUrl() {
        val http = FakeHttp(mapOf("https://api.test/rel" to { _ -> Triple(200, emptyMap(), """{"assets":[{"name":"a.apk","browser_download_url":"https://dl.test/a.apk"},{"name":"b","browser_download_url":"file:///x"}]}""") },
            "https://api.test/bad" to { _ -> Triple(500, emptyMap(), "") }))
        assertEquals(ApiRecipe.Resolved("https://dl.test/a.apk", "a.apk"), ApiRecipe("https://api.test/rel", "assets.0.browser_download_url", fileNamePath = "assets.0.name").resolve(http))
        assertNull(ApiRecipe("https://api.test/rel", "assets.1.browser_download_url").resolve(http))
        assertNull(ApiRecipe("https://api.test/rel", "assets.9.x").resolve(http))
        assertNull(ApiRecipe("https://api.test/bad", "a").resolve(http))
        assertEquals("b", ApiRecipe.walk(mapOf("l" to listOf("a", "b")), "l.-1"))
        assertEquals("GET", http.seen.first().method)
    }

    // ---- session file ----
    @Test fun sessionFileRoundTripAndImportIsAlwaysPaused() {
        val s = SessionFile(listOf(SessionTask("https://h/big.iso", "big.iso", listOf("https://m/big.iso"), "Download/ISO", 1000, 300, "\"etag1\"", listOf(0L until 200L, 500L until 600L), "sha256:ab", "ISO", "RUNNING")), "ISO", 42)
        val text = SessionFile.encode(s)
        val back = SessionFile.decode(text)
        assertEquals("PAUSED", back.tasks[0].state)
        assertEquals(s.tasks[0].copy(state = "PAUSED"), back.tasks[0]); assertEquals("ISO", back.category)
        assertFalse(text.contains("cookie", true))
    }

    @Test fun sessionFileRejectsHostileContent() {
        fun task(extra: String) = """{"format":"powerfast-session","version":1,"tasks":[$extra]}"""
        val t = SessionFile.decode(task("""{"url":"https://h/a","fileName":"../../x/evil.sh","totalBytes":100,"downloadedBytes":999999,"doneRanges":[[0,50],[40,60],[90,200],[-5,3],[70,80]],"state":"RUNNING"},{"url":"file:///etc/passwd","fileName":"p"},{"url":"javascript:1"}, 7""")).tasks
        assertEquals(1, t.size)
        assertEquals("evil.sh", t[0].fileName); assertEquals(listOf(0L until 50L, 70L until 80L), t[0].doneRanges); assertEquals(60L, t[0].downloadedBytes); assertEquals("PAUSED", t[0].state)
        for (bad in listOf("x", "{}", """{"format":"other","version":1}""", """{"format":"powerfast-session","version":99}""")) {
            try { SessionFile.decode(bad); fail(bad) } catch (_: SessionFile.Companion.InvalidSessionException) { }
        }
    }
}
