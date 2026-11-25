package com.powerfast.sources

import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.SourceException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class Script(private val handler: (HttpRequest) -> HttpResponse) : HttpFetcher {
    val requests = ArrayList<HttpRequest>()
    override fun fetch(request: HttpRequest): HttpResponse { requests += request; return handler(request) }
}
fun ok(body: String, headers: Map<String, List<String>> = emptyMap()) = HttpResponse(200, headers, body.toByteArray())

class SourcesTest {
    @Test
    fun arxivSearchIsPacedAndGivesPdfLinks() {
        val atom = """<feed xmlns="http://www.w3.org/2005/Atom" xmlns:arxiv="http://arxiv.org/schemas/atom"><entry><id>http://arxiv.org/abs/2401.01234v2</id>
          <title>A  Title
          wrapped</title><summary>Sum</summary><published>2024-01-02T00:00:00Z</published><author><name>A. One</name></author><author><name>B. Two</name></author>
          <arxiv:doi>10.1000/xyz</arxiv:doi><link href="http://arxiv.org/abs/2401.01234v2" rel="alternate" type="text/html"/><link title="pdf" href="http://arxiv.org/pdf/2401.01234v2" rel="related" type="application/pdf"/></entry></feed>"""
        var now = 0L; val sleeps = ArrayList<Long>()
        val http = Script { ok(atom) }
        val client = ArxivClient(http, Pacer(3000, { now }, { sleeps += it; now += it }))
        val r = client.search("all:electron", max = 5).single()
        now += 1000
        client.byId("2401.01234v2")
        assertEquals(listOf(2000L), sleeps)
        assertEquals("2401.01234v2", r.id); assertEquals("A Title wrapped", r.title); assertEquals(listOf("A. One", "B. Two"), r.authors)
        assertEquals("https://arxiv.org/pdf/2401.01234v2", r.files.single().url); assertEquals("10.1000/xyz", r.doi)
        assertTrue(http.requests[0].url.contains("search_query=all%3Aelectron"))
        assertThrows(SourceException::class.java) { client.byId("../etc") }
    }

    @Test
    fun zenodoRecordsCarryMd5AndRateLimitsAreReported() {
        val rec = """{"id":123,"doi":"10.5281/zenodo.123","metadata":{"title":"Data","creators":[{"name":"Doe, J"}],"publication_date":"2026-01-01","license":{"id":"cc-by-4.0"}},
          "links":{"self_html":"https://zenodo.org/records/123"},"files":[{"key":"d.csv","size":10,"checksum":"md5:ABCDEF0123456789abcdef0123456789","links":{"self":"https://zenodo.org/api/records/123/files/d.csv/content"}}]}"""
        val r = ZenodoClient(Script { ok(rec) }).record("123")
        assertEquals("abcdef0123456789abcdef0123456789", r.files.single().hashes["md5"]); assertEquals("cc-by-4.0", r.license)
        val limited = ZenodoClient(Script { HttpResponse(429, mapOf("Retry-After" to listOf("42"))) })
        val e = assertThrows(SourceException::class.java) { limited.record("123") }
        assertEquals("rate-limited", e.code); assertEquals(42L, e.retryAfterSeconds)
        assertEquals(1, ZenodoClient(Script { ok("""{"hits":{"hits":[$rec]}}""") }).search("x").size)
    }

    private val oai1 = """<OAI-PMH xmlns="http://www.openarchives.org/OAI/2.0/"><ListRecords>
      <record><header><identifier>oai:r:1</identifier></header><metadata><oai_dc:dc xmlns:oai_dc="http://www.openarchives.org/OAI/2.0/oai_dc/" xmlns:dc="http://purl.org/dc/elements/1.1/">
        <dc:title>One</dc:title><dc:creator>A</dc:creator><dc:creator>B</dc:creator><dc:identifier>https://repo.example.org/1</dc:identifier><dc:identifier>https://doi.org/10.1234/ABC</dc:identifier><dc:date>2026</dc:date></oai_dc:dc></metadata></record>
      <record><header status="deleted"><identifier>oai:r:2</identifier></header></record>
      <resumptionToken completeListSize="3">tok+2</resumptionToken></ListRecords></OAI-PMH>"""
    private val oai2 = """<OAI-PMH xmlns="http://www.openarchives.org/OAI/2.0/"><ListRecords><record><header><identifier>oai:r:3</identifier></header><metadata>
      <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#" xmlns:dcat="http://www.w3.org/ns/dcat#" xmlns:dct="http://purl.org/dc/terms/"><dcat:Dataset><dct:title>Three</dct:title>
      <dcat:distribution><dcat:Distribution><dcat:downloadURL rdf:resource="https://zenodo.org/records/3/files/a%20b.zip"/><dcat:byteSize>77</dcat:byteSize><dcat:mediaType>application/zip</dcat:mediaType></dcat:Distribution></dcat:distribution>
      </dcat:Dataset></rdf:RDF></metadata></record><resumptionToken/></ListRecords></OAI-PMH>"""

    @Test
    fun oaiPmhHarvestFollowsResumptionTokensAndReadsDcat() {
        val http = Script { r -> ok(if (r.url.contains("resumptionToken")) oai2 else oai1) }
        val pages = ArrayList<OaiPage>()
        OaiPmhClient(http, "https://repo.example.org/oai").harvest { pages += it }
        assertEquals(2, pages.size)
        assertEquals("https://repo.example.org/oai?verb=ListRecords&resumptionToken=tok%2B2", http.requests[1].url)
        assertEquals(listOf("oai:r:2"), pages[0].deleted)
        val one = pages[0].records.single()
        assertEquals("One", one.title); assertEquals(listOf("A", "B"), one.authors); assertEquals("10.1234/abc", one.doi)
        val f = pages[1].records.single().files.single()
        assertEquals("a b.zip", f.name); assertEquals(77L, f.sizeBytes); assertEquals("application/zip", f.mimeType)
        assertTrue(OaiPmhClient.parse("""<OAI-PMH><error code="noRecordsMatch"/></OAI-PMH>""".toByteArray()).records.isEmpty())
        assertEquals("oai-badArgument", assertThrows(SourceException::class.java) { OaiPmhClient.parse("""<OAI-PMH><error code="badArgument"/></OAI-PMH>""".toByteArray()) }.code)
    }

    @Test
    fun doiNormalisationContentNegotiationAndUnpaywall() {
        assertEquals("10.1000/abc(1)x", Doi.normalise("https://doi.org/10.1000/ABC(1)X")); assertEquals("10.1234/x", Doi.normalise("doi:10.1234/x"))
        assertNull(Doi.normalise("11.1000/x")); assertNull(Doi.normalise("10.1000/"))
        val http = Script { ok("""{"title":"Paper","author":[{"given":"Ada","family":"L"},{"literal":"Group"}],"issued":{"date-parts":[[2026,3,5]]},"URL":"https://pub.example.org/p"}""") }
        val rec = DoiClient(http).metadata("doi:10.1000/J.X(99)1")
        assertEquals("https://doi.org/10.1000/j.x%2899%291", http.requests[0].url); assertEquals("application/vnd.citationstyles.csl+json", http.requests[0].headers["Accept"])
        assertEquals(listOf("Ada L", "Group"), rec.authors); assertEquals("2026-03-05", rec.published)
        val up = Script { r -> if (r.url.contains("closed")) ok("""{"is_oa":false,"oa_locations":[]}""") else ok("""{"is_oa":true,"best_oa_location":{"url":"https://repo.example.org/p","url_for_pdf":"https://repo.example.org/p.pdf","host_type":"repository","license":"cc-by","version":"acceptedVersion"},"oa_locations":[{"url":"https://repo.example.org/p"},{"url":"https://other.example.org/p"}]}""") }
        val client = UnpaywallClient(up, "reader@example.org")
        val copies = client.lookup("10.1000/open")
        assertEquals(2, copies.size); assertEquals("https://repo.example.org/p.pdf", copies[0].pdfUrl)
        assertTrue(up.requests[0].url.endsWith("?email=reader%40example.org"))
        assertTrue(client.lookup("10.1000/closed").isEmpty())
        assertTrue(UnpaywallClient(Script { HttpResponse(404) }, "reader@example.org").lookup("10.1000/none").isEmpty())
        assertThrows(IllegalArgumentException::class.java) { UnpaywallClient(up, "") }
    }

    @Test
    fun huggingFacePlanWithPatternsRevisionPinAndDryRun() {
        val tree = """[{"type":"directory","path":"onnx"},{"type":"file","path":"config.json","size":100},{"type":"file","path":"model.safetensors","size":134,"lfs":{"oid":"AA11","size":5000000}},
          {"type":"file","path":"onnx/model.onnx","size":7},{"type":"file","path":"../evil","size":1},{"type":"file","path":"README.md","size":9}]"""
        val http = Script { r -> if (r.url.contains("/revision/")) ok("""{"sha":"0123abcd"}""") else ok(tree) }
        val hf = HuggingFaceClient(http, token = "hf_USERTOKEN")
        val sha = hf.resolveRevision("model", "org/name", "main")
        val plan = hf.plan("model", "org/name", sha, include = listOf("*.json", "*.safetensors"), exclude = listOf("onnx/*"))
        assertEquals(listOf("config.json", "model.safetensors"), plan.files.map { it.name })
        assertEquals(5000100L, plan.totalBytes); assertEquals(2, plan.skipped)
        assertEquals("https://huggingface.co/org/name/resolve/0123abcd/model.safetensors", plan.files[1].url); assertEquals("aa11", plan.files[1].hashes["sha256"])
        assertEquals(2, http.requests.size) // dry run: no file bytes requested
        assertFalse(plan.files[1].toString().contains("hf_USERTOKEN"))
        assertTrue(hf.plan("dataset", "org/name", sha).files[0].url.startsWith("https://huggingface.co/datasets/org/name/resolve/"))
        assertThrows(SourceException::class.java) { hf.plan("model", "org/../x", sha) }
    }

    @Test
    fun kaggleUsesTheUsersTokenAndExplainsUnacceptedRules() {
        val http = Script { r -> if (r.url.contains("competitions")) HttpResponse(403) else ok("""{"datasetFiles":[{"name":"train data.csv","totalBytes":12}]}""") }
        val k = KaggleClient(http, "user", "KEY123")
        val f = k.datasetFiles("owner", "set").single()
        assertEquals("https://www.kaggle.com/api/v1/datasets/download/owner/set/train%20data.csv", f.url)
        assertEquals("Basic dXNlcjpLRVkxMjM=", http.requests[0].headers["Authorization"])
        assertFalse(k.toString().contains("KEY123")); assertFalse(http.requests[0].toString().contains("dXNlcjpLRVkxMjM"))
        assertEquals("rules-not-accepted", assertThrows(SourceException::class.java) { k.competitionFiles("titanic") }.code)
    }

    @Test
    fun githubReleaseAssetsWithDigestAndRateLimit() {
        val rel = """{"tag_name":"v1.2.0","name":"R","prerelease":false,"published_at":"2026-01-01T00:00:00Z","assets":[{"name":"app.apk","size":9,"content_type":"application/vnd.android.package-archive",
          "browser_download_url":"https://github.com/o/r/releases/download/v1.2.0/app.apk","digest":"sha256:AABBCC"},{"name":"old.zip","size":1,"browser_download_url":"https://github.com/o/r/releases/download/v1.2.0/old.zip","digest":null}]}"""
        val http = Script { ok(rel) }
        val r = GitHubReleasesClient(http).latest("o", "r")
        assertEquals("v1.2.0", r.tag); assertEquals(mapOf("sha256" to "aabbcc"), r.assets[0].hashes); assertTrue(r.assets[1].hashes.isEmpty())
        assertEquals("https://api.github.com/repos/o/r/releases/latest", http.requests[0].url)
        assertFalse(http.requests[0].headers.containsKey("Authorization"))
        val limited = GitHubReleasesClient(Script { HttpResponse(403, mapOf("X-RateLimit-Remaining" to listOf("0"))) })
        assertEquals("rate-limited", assertThrows(SourceException::class.java) { limited.latest("o", "r") }.code)
        assertThrows(SourceException::class.java) { GitHubReleasesClient(http).latest("o/..", "r") }
    }

    @Test
    fun pypiFilesWithDigestsAndYankedFlag() {
        val body = """{"urls":[{"filename":"p-1.0-py3-none-any.whl","url":"https://files.pythonhosted.org/p.whl","size":5,"packagetype":"bdist_wheel","requires_python":">=3.9","yanked":false,"digests":{"sha256":"AA","blake2b_256":"BB","md5":"CC"}},
          {"filename":"p-1.0.tar.gz","url":"https://files.pythonhosted.org/p.tar.gz","size":6,"packagetype":"sdist","yanked":true,"yanked_reason":"broken","digests":{"sha256":"DD"}}]}"""
        val http = Script { ok(body) }
        val files = PyPiClient(http).files("p", "1.0")
        assertEquals(listOf("p-1.0-py3-none-any.whl"), files.map { it.name }); assertEquals("aa", files[0].hashes["sha256"]); assertEquals("bb", files[0].hashes["blake2b256"])
        assertEquals("https://pypi.org/pypi/p/1.0/json", http.requests[0].url)
        val all = PyPiClient(http).files("p", includeYanked = true)
        assertTrue(all[1].note!!.contains("yanked: broken"))
    }

    @Test
    fun internetArchiveChecksumsAndAlternativeServers() {
        val body = """{"d1":"ia800100.us.archive.org","d2":"ia600100.us.archive.org","dir":"/12/items/my-item","workable_servers":["ia800100.us.archive.org","evil.example.org"],
          "metadata":{"title":"Item","creator":["A","B"],"date":"1999"},"files":[{"name":"dir/a b.pdf","source":"original","size":"100","md5":"AA","sha1":"BB","crc32":"CC","format":"Text PDF"},
          {"name":"a_thumb.jpg","source":"derivative","size":"5"},{"name":"../x","source":"original"},{"name":"hidden.bin","source":"original","private":"true"}]}"""
        val rec = InternetArchiveClient(Script { ok(body) }).item("my-item", includeDerivatives = false)
        val f = rec.files.single()
        assertEquals("https://archive.org/download/my-item/dir/a%20b.pdf", f.url)
        assertEquals(listOf("https://ia800100.us.archive.org/12/items/my-item/dir/a%20b.pdf", "https://ia600100.us.archive.org/12/items/my-item/dir/a%20b.pdf"), f.mirrors)
        assertEquals(mapOf("md5" to "aa", "sha1" to "bb", "crc32" to "cc"), f.hashes); assertEquals(listOf("A", "B"), rec.authors)
        assertEquals("not-found", assertThrows(SourceException::class.java) { InternetArchiveClient(Script { ok("{}") }).item("nope") }.code)
        assertEquals("unavailable", assertThrows(SourceException::class.java) { InternetArchiveClient(Script { ok("""{"is_dark":true}""") }).item("dark") }.code)
    }

    private val opds = """<feed xmlns="http://www.w3.org/2005/Atom" xmlns:opds="http://opds-spec.org/2010/catalog"><title>Library</title><link rel="next" href="/opds?page=2"/><link rel="search" href="/search.xml"/>
      <entry><id>urn:1</id><title>Free Book</title><author><name>Writer</name></author><link rel="http://opds-spec.org/image" href="/c/1.jpg"/>
        <link rel="http://opds-spec.org/acquisition/open-access" type="application/epub+zip" href="/b/1.epub"/><link rel="http://opds-spec.org/acquisition" type="application/pdf" href="/b/1.pdf"/></entry>
      <entry><id>urn:2</id><title>Shop Book</title><link rel="http://opds-spec.org/acquisition/buy" type="text/html" href="https://shop.example.org/2"/>
        <link rel="http://opds-spec.org/acquisition/sample" type="application/epub+zip" href="/b/2-sample.epub"/></entry>
      <entry><id>urn:3</id><title>Protected</title><link rel="http://opds-spec.org/acquisition" type="application/vnd.adobe.adept+xml" href="/b/3.acsm"><opds:indirectAcquisition type="application/epub+zip"/></link>
        <link rel="http://opds-spec.org/acquisition/borrow" type="application/atom+xml;type=entry;profile=opds-catalog" href="/borrow/3"><opds:indirectAcquisition type="application/vnd.readium.lcp.license.v1.0+json"><opds:indirectAcquisition type="application/epub+zip"/></opds:indirectAcquisition></link></entry>
      <entry><id>urn:nav</id><title>New titles</title><link rel="subsection" type="application/atom+xml;profile=opds-catalog;kind=acquisition" href="/opds/new"/></entry></feed>"""

    @Test
    fun opdsAcquisitionTypeFiltering() {
        val feed = OpdsClient.parse(opds.toByteArray(), "https://lib.example.org/opds")
        assertEquals("https://lib.example.org/opds?page=2", feed.nextUrl); assertEquals("https://lib.example.org/search.xml", feed.searchUrl)
        val free = feed.entries[0]
        assertEquals(listOf("https://lib.example.org/b/1.epub", "https://lib.example.org/b/1.pdf"), OpdsClient.downloadable(free).map { it.url })
        assertEquals(listOf("https://lib.example.org/b/1.pdf"), OpdsClient.downloadable(free, setOf("application/pdf")).map { it.url })
        assertEquals("https://lib.example.org/c/1.jpg", free.coverUrl)
        assertTrue(OpdsClient.downloadable(feed.entries[1]).isEmpty())
        assertEquals(1, OpdsClient.downloadable(feed.entries[1], allowSamples = true).size)
        assertTrue(OpdsClient.downloadable(feed.entries[2], allowSamples = true).isEmpty())
        assertTrue(feed.entries[2].acquisitions.all { OpdsClient.isProtected(it) || it.indirectType != null })
        assertEquals("https://lib.example.org/opds/new", feed.entries[3].navigationUrl)
    }

    @Test
    fun ckanDiscourseAndMoodle() {
        val ckan = CkanClient(Script { ok("""{"success":true,"result":{"count":1,"results":[{"id":"d1","name":"air","title":"Air","license_id":"odc-by","organization":{"title":"City"},
          "resources":[{"name":"2026","url":"https://data.example.org/air.csv","format":"CSV","size":33,"hash":"md5:AB"},{"name":"bad","url":"ftp-like"}]}]}}""") }, "https://data.example.org/")
        val ds = ckan.search("air").single()
        assertEquals("https://data.example.org/dataset/air", ds.pageUrl); assertEquals(mapOf("md5" to "ab"), ds.files.single().hashes)
        assertEquals("portal-error", assertThrows(SourceException::class.java) { CkanClient(Script { ok("""{"success":false}""") }, "https://data.example.org").search("x") }.code)
        assertThrows(IllegalArgumentException::class.java) { CkanClient(Script { ok("") }, "http://data.example.org") }

        val topic = """{"post_stream":{"posts":[{"cooked":"<p>See <a class=\"attachment\" href=\"/uploads/short-url/abc.pdf?dl=1&amp;x=2\">spec.pdf</a> (1 MB) and <a href=\"https://else.example.org/x\">link</a></p>"},
          {"cooked":"<a class=\"attachment\" href=\"/uploads/short-url/abc.pdf?dl=1&amp;x=2\">spec.pdf</a>"}]}}"""
        val http = Script { ok(topic) }
        val files = DiscourseClient(http, "https://forum.example.org", apiKey = "APIKEY9").attachments(42)
        assertEquals(listOf(SourceFile("spec.pdf", "https://forum.example.org/uploads/short-url/abc.pdf?dl=1&x=2").url), files.map { it.url })
        assertEquals("https://forum.example.org/t/42.json", http.requests[0].url); assertEquals("APIKEY9", http.requests[0].headers["Api-Key"])

        val moodle = Script { r -> if (String(r.body!!).contains("courseid=9")) ok("""{"errorcode":"invalidtoken","message":"x"}""") else ok("""[{"name":"Week 1","modules":[{"name":"Slides","contents":[
          {"type":"file","filename":"l1.pdf","filesize":10,"fileurl":"https://lms.example.org/webservice/pluginfile.php/1/l1.pdf","mimetype":"application/pdf"},{"type":"url","fileurl":"https://ext.example.org/"},
          {"type":"file","filename":"x.pdf","fileurl":"https://elsewhere.example.org/x.pdf"}]}]}]""") }
        val mc = MoodleClient(moodle, "https://lms.example.org", "TOK777")
        val cf = mc.courseFiles(5).single()
        assertEquals("Week 1/Slides/l1.pdf", cf.name); assertFalse(cf.url.contains("TOK777")); assertFalse(cf.toString().contains("TOK777")); assertFalse(mc.toString().contains("TOK777"))
        assertEquals("auth-required", assertThrows(SourceException::class.java) { mc.courseFiles(9) }.code)
    }
}
