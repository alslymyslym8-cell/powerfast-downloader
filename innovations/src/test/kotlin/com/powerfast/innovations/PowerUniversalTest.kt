package com.powerfast.innovations

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.common.Json
import com.powerfast.innovations.multidevice.*
import com.powerfast.innovations.power.*
import com.powerfast.innovations.share.ShareServer
import com.powerfast.innovations.universal.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.nio.file.Files

class PowerUniversalTest {
    private fun data(seed: Int, n: Int) = ByteArray(n) { ((it * seed + it / 7) % 253).toByte() }
    private class Fake : CommandLine.Backend, HouseholdPage.Backend { val added = ArrayList<String>()
        override fun add(url: String, name: String?): Long { added += url; return added.size.toLong() }
        override fun status() = listOf(linkedMapOf<String, Any?>("id" to 1L, "name" to "a<b>.zip", "state" to "RUNNING", "percent" to 40, "bytes" to 100L)); override fun queue() = status()
        override fun pause(id: Long?) = 1; override fun resume(id: Long?) = 2; override fun budget() = linkedMapOf<String, Any?>("remaining" to 5L); override fun sizeOf(url: String): Long? = 600 }

    @Test fun tokensEnforceScopeCapWindowAndRevocation() {
        val t = AccessTokens(); val (ro, roS) = t.create("screen", AccessTokens.Scope.READ); val (rw, rwS) = t.create("laptop", AccessTokens.Scope.CONTROL, dataCapBytes = 1000, windowStartMinute = 23 * 60, windowEndMinute = 6 * 60)
        assertNull(t.check(roS, false, 600)); assertEquals(AccessTokens.Denied.SCOPE, t.check(roS, true, 600)); assertEquals(AccessTokens.Denied.UNKNOWN_TOKEN, t.check("pf_guess", false, 0)); assertEquals(AccessTokens.Denied.UNKNOWN_TOKEN, t.check(null, false, 0))
        assertEquals(AccessTokens.Denied.OUTSIDE_WINDOW, t.check(rwS, true, 600)); assertNull(t.check(rwS, true, 30, 600)); t.onBytes(rw.id, 600); assertEquals(AccessTokens.Denied.DATA_CAP, t.check(rwS, true, 30, 401)); assertNull(t.check(rwS, true, 30, 400)); assertEquals(400L, t.remaining(rw.id))
        t.revoke(ro.id); assertEquals(AccessTokens.Denied.REVOKED, t.check(roS, false, 0)); assertTrue(t.list().none { it.sha256 == roS }); assertTrue(roS.startsWith("pf_") && roS.length >= 30)
    }
    @Test fun commandLineAlwaysReturnsJsonAndRefusesUnauthorised() {
        val t = AccessTokens(); val (_, ro) = t.create("r", AccessTokens.Scope.READ); val (_, rw) = t.create("c", AccessTokens.Scope.CONTROL, dataCapBytes = 1000); val be = Fake(); val cli = CommandLine(t, be)
        fun run(vararg a: String) = Json.obj(cli.run(a.toList(), 10))
        assertEquals(true, run("help")["ok"]); assertEquals(true, run("status", "--token", ro)["ok"]); assertEquals("denied_unknown_token", run("status")["error"]); assertEquals("denied_scope", run("add", "https://x.example/a", "--token", ro)["error"])
        assertEquals(true, run("add", "https://x.example/a", "--token", rw, "--name", "a.bin")["ok"]); assertEquals("denied_data_cap", run("add", "https://x.example/b", "--token", rw)["error"]); assertEquals(1, be.added.size)
        assertEquals("bad_url", run("add", "file:///etc/passwd", "--token", rw)["error"]); assertEquals("unknown_command", run("rm", "--token", rw)["error"]); assertEquals("usage", run()["error"]); assertEquals(2L, (run("resume", "--token", rw)["data"] as Map<*, *>)["changed"])
        for (c in listOf(listOf("--token"), listOf("add"), listOf("pause", "x", "--token", rw), listOf("\"\n"))) Json.parse(cli.run(c, 0))
    }
    @Test fun signedJobManifestRefusesTampering() {
        val kp = JobManifest.keyPair(); val job = JobManifest.Job("دورة الفيزياء", "أ. سعاد", 5, listOf(JobManifest.Source("https://school.example/l1.mp4", listOf("https://m.example/l1.mp4"), "l1.mp4", 900, "ab".repeat(32))), listOf("verify", "file:دروس/فيزياء"), 5000, "night")
        val text = JobManifest.sign(job, kp); val fp = JobManifest.fingerprint(kp.public.encoded)
        val v = JobManifest.open(text) as JobManifest.Opened.Valid; assertEquals(job, v.job); assertEquals(fp, v.authorKeyFingerprint); assertFalse(v.knownAuthor); assertTrue((JobManifest.open(text, setOf(fp)) as JobManifest.Opened.Valid).knownAuthor)
        assertTrue(JobManifest.open(text.replace("l1.mp4\",\"bytes\":900", "l1.mp4\",\"bytes\":901")) is JobManifest.Opened.Refused); assertTrue(JobManifest.open(text.replace("school.example", "evil.example")) is JobManifest.Opened.Refused)
        val other = JobManifest.sign(job, JobManifest.keyPair()).lines(); assertTrue(JobManifest.open(text.lines()[0] + "\n" + other[1] + "\n" + text.lines()[2] + "\n") is JobManifest.Opened.Refused); assertTrue(JobManifest.open("garbage") is JobManifest.Opened.Refused)
        assertThrows(IllegalArgumentException::class.java) { JobManifest.sign(job.copy(post = listOf("run:setup.sh")), kp) }
        assertTrue(JobManifest.open(JobManifest.sign(job.copy(sources = listOf(JobManifest.Source("https://a.example/x", name = "../x"))), kp)) is JobManifest.Opened.Refused)
    }
    @Test fun automationEventsConditionsActions() {
        val s = Automation.State(40, true, 2, "friend", false)
        assertTrue(Automation.holds(Automation.Condition.BUNDLE_REMAINDER_BELOW, "50", s)); assertFalse(Automation.holds(Automation.Condition.BUNDLE_REMAINDER_BELOW, "40", s)); assertFalse(Automation.holds(Automation.Condition.BUNDLE_REMAINDER_BELOW, "x", s))
        assertTrue(Automation.holds(Automation.Condition.CHEAP_WINDOW_ACTIVE, null, s)); assertTrue(Automation.holds(Automation.Condition.ON_NETWORK_LABEL, "FRIEND", s)); assertFalse(Automation.holds(Automation.Condition.CHARGING, null, s)); assertTrue(Automation.holds(Automation.Condition.QUEUE_NOT_EMPTY, null, s))
        val v = Automation.variables(Automation.Event.DOWNLOAD_FINISHED, "a.zip", 5, "h.example"); assertEquals("download_finished", v["%pf_event"]); assertEquals("5", v["%pf_bytes"])
        assertTrue(Automation.parseAction("ADD_LINK", "https://a.example/f") is Automation.Parsed.Ok); assertTrue(Automation.parseAction("ADD_LINK", "file:///x") is Automation.Parsed.Bad); assertTrue(Automation.parseAction("DELETE_ALL", null) is Automation.Parsed.Bad)
        assertTrue(Automation.parseAction("SET_SPEED_LIMIT", "-1") is Automation.Parsed.Bad); assertTrue(Automation.parseAction("PAUSE_ALL", null) is Automation.Parsed.Ok); for (e in Automation.Event.values()) assertTrue(Automation.documentation().contains(e.name))
    }
    @Test fun identifierBoxRoutesEveryType() {
        fun k(s: String) = IdentifierBox.route(s).kind
        val cases = listOf("https://a.example/f.zip" to IdentifierBox.Kind.URL, "magnet:?xt=urn:btih:abc" to IdentifierBox.Kind.MAGNET, "c12fe1c06bba254a9dc9f519b335aa7c1367a88a" to IdentifierBox.Kind.INFO_HASH_V1, "YNCKHTQCWBTRNJIV4WNAE52SJUQCZO5C" to IdentifierBox.Kind.INFO_HASH_V1,
            "ab".repeat(32) to IdentifierBox.Kind.INFO_HASH_V2, "10.1000/xyz123" to IdentifierBox.Kind.DOI, "doi:10.1038/nphys1170" to IdentifierBox.Kind.DOI, "https://doi.org/10.1038/nphys1170" to IdentifierBox.Kind.DOI, "arXiv:2301.12345v2" to IdentifierBox.Kind.ARXIV, "2301.12345" to IdentifierBox.Kind.ARXIV,
            "978-3-16-148410-0" to IdentifierBox.Kind.ISBN, "0-306-40615-2" to IdentifierBox.Kind.ISBN, "ISBN 080442957X" to IdentifierBox.Kind.ISBN, "QmYwAPJzv5CZsnA625s3Xf2nemtYgPpHdWEz79ojWnPbdG" to IdentifierBox.Kind.IPFS_CID, "bafkreigh2akiscaildcqabsyg3dfr6chu3fgpregiymsck7e7aqa4s52zy" to IdentifierBox.Kind.IPFS_CID,
            "ipfs://bafkreigh2akiscaildcqabsyg3dfr6chu3fgpregiymsck7e7aqa4s52zy/x" to IdentifierBox.Kind.IPFS_CID, "ipns://docs.example" to IdentifierBox.Kind.IPNS_NAME, "torvalds/linux" to IdentifierBox.Kind.REPO_RELEASE, "gh:owner/project" to IdentifierBox.Kind.REPO_RELEASE, "hf:org/model-7b" to IdentifierBox.Kind.MODEL_HUB,
            "org.fdroid.fdroid" to IdentifierBox.Kind.APP_PACKAGE, "ed2k://|file|a|1|h|/" to IdentifierBox.Kind.ED2K, "978-3-16-148410-1" to IdentifierBox.Kind.UNKNOWN, "hello world" to IdentifierBox.Kind.UNKNOWN, "" to IdentifierBox.Kind.UNKNOWN)
        for ((s, want) in cases) assertEquals(want, k(s), s)
        assertEquals("https://doi.org/10.1038/nphys1170", IdentifierBox.route("doi:10.1038/nphys1170").target); assertEquals("torrent", IdentifierBox.route("c12fe1c06bba254a9dc9f519b335aa7c1367a88a").resolver); assertEquals("https://arxiv.org/pdf/2301.12345", IdentifierBox.route("2301.12345").target)
    }
    @Test fun ipfsBlocksVerifiedAndLyingGatewayDetected() {
        val block = "hello powerfast".toByteArray(); val mh = byteArrayOf(1, 0x55, 0x12, 0x20) + Hashes.sha256(block)
        val b32 = "abcdefghijklmnopqrstuvwxyz234567"; val sb = StringBuilder("b"); var acc = 0; var bits = 0
        for (x in mh) { acc = (acc shl 8) or (x.toInt() and 255); bits += 8; while (bits >= 5) { bits -= 5; sb.append(b32[(acc shr bits) and 31]) } }; if (bits > 0) sb.append(b32[(acc shl (5 - bits)) and 31])
        val cid = sb.toString(); val parsed = Ipfs.parseCid(cid)!!; assertEquals(1, parsed.version); assertEquals(0x55L, parsed.codec); assertTrue(Ipfs.verifyBlock(parsed, block)); assertFalse(Ipfs.verifyBlock(parsed, "hello powerfasT".toByteArray()))
        val r = Ipfs.fetchVerified(cid, listOf("https://down.example", "https://liar.example/", "https://good.example")) { u -> when { u.contains("down") -> null; u.contains("liar") -> "evil".toByteArray(); else -> block } }
        assertArrayEquals(block, r.block); assertEquals("https://good.example", r.goodGateway); assertEquals(listOf("https://liar.example/"), r.liars); assertEquals(listOf("https://down.example"), r.failed)
        assertNull(Ipfs.fetchVerified(cid, listOf("https://liar.example")) { "x".toByteArray() }.block); assertNull(Ipfs.parseCid("notacid")); assertNotNull(Ipfs.parseCid("QmYwAPJzv5CZsnA625s3Xf2nemtYgPpHdWEz79ojWnPbdG")); assertEquals("https://g.example/ipfs/$cid?format=raw", Ipfs.blockUrl("https://g.example/", cid))
    }
    @Test fun openDirectoryParsedWithSizesAndStructure() {
        val html = """<html><head><title>Index of /pub/كتب</title></head><body><h1>Index of /pub</h1><pre><a href="?C=N;O=D">Name</a> <a href="/pub/">Parent Directory</a>
<a href="sub/">sub/</a>                 2026-01-01 10:00    -
<a href="%D9%83%D8%AA%D8%A7%D8%A8.pdf">كتاب.pdf</a>   2026-01-01 10:00  1.5M
<a href="a%20b.iso">a b.iso</a>          2026-01-01 10:00  734003200
<a href="../">../</a> <a href="https://ads.example/x">ad</a> <a href="deep/er.txt">x</a></pre></body></html>"""
        assertTrue(OpenDirectory.looksLikeIndex(html)); val es = OpenDirectory.parse(html, "https://h.example/pub/")
        assertEquals(listOf("sub", "كتاب.pdf", "a b.iso"), es.map { it.name }); assertTrue(es[0].directory); assertEquals(1_572_864L, es[1].bytes); assertEquals(734_003_200L, es[2].bytes); assertEquals("https://h.example/pub/a%20b.iso", es[2].url)
        val c = OpenDirectory.cost(es, 1_000_000); assertEquals(2, c.files); assertEquals(735_576_064L, c.knownBytes); assertEquals(735_576_064L, c.costMicro)
        assertEquals("sub/كتاب.pdf", OpenDirectory.localPath("https://h.example/pub/", "https://h.example/pub/sub/%D9%83%D8%AA%D8%A7%D8%A8.pdf")); assertNull(OpenDirectory.localPath("https://h.example/pub/", "https://h.example/pub/..%2F..%2Fx")); assertNull(OpenDirectory.localPath("https://h.example/pub/", "https://o.example/x"))
    }
    @Test fun surveyEstimateAndCrawlCap() {
        val sample = (0 until 10).map { SiteSurvey.Sample("u$it", 1000L + it * 10, if (it % 2 == 0) "text" else "image") }; val e = SiteSurvey.estimate(100, sample, 1_000_000)
        assertEquals(100, e.files); assertEquals(10_450L * 10, e.bytes); assertEquals(2, e.byType.size); assertEquals(0L, SiteSurvey.estimate(5, emptyList(), 1).bytes)
        val crawl = SiteSurvey.Crawl(2500); assertEquals("text", crawl.order(sample.reversed())[0].type); var n = 0
        for (s in sample) { if (!crawl.mayFetch(s.bytes)) break; crawl.onFetched(s.bytes!!); n++ }; assertEquals(2, n); assertTrue(crawl.spent <= 2500)
    }
    @Test fun subscriptionsStayInsideCapAndWindow() {
        val s = Subscriptions(); s.put(Subscriptions.Sub("a", "https://f.example/rss", "rss", 1000, 2, "night"), 0)
        val items = (1..5).map { Subscriptions.Item("k$it", "https://f.example/$it", 300, it.toLong()) }
        assertTrue(s.onFeed("a", items, 10, null).fetch.isEmpty()); val d = s.onFeed("a", items, 10, "night"); assertEquals(listOf("k1", "k2", "k3"), d.fetch.map { it.key }); assertEquals(2, d.skippedOverCap.size); assertEquals(listOf("k1"), d.expire); assertEquals(900L, s.spent("a"))
        assertTrue(s.onFeed("a", items, 20, "night").fetch.isEmpty()); assertEquals(listOf("k4", "k5"), s.onFeed("a", items + Subscriptions.Item("k6", "u", null, 9), 31 * 86_400_000L, "night").fetch.map { it.key }); assertEquals(600L, s.spent("a"))
    }
    @Test fun knowledgePacksCatalogueAndUpdates() {
        val cat = listOf(KnowledgePacks.Edition("wikipedia", "Wikipedia", "en", "mini", "2026-09", 5_000_000, "https://d.example/en-mini.zim", null, "zim"), KnowledgePacks.Edition("wikipedia", "ويكيبيديا", "ar", "maxi", "2026-10", 9_000_000, "u", null, "zim"),
            KnowledgePacks.Edition("wikipedia", "ويكيبيديا", "ar", "nopic", "2026-10", 2_000_000, "u", null, "zim"), KnowledgePacks.Edition("wikipedia", "ويكيبيديا", "ar", "nopic", "2026-06", 1_900_000, "u", null, "zim"))
        val l = KnowledgePacks.list(cat, 500_000); assertEquals("ar", l[0].edition.language); assertEquals(1_900_000L, l[0].edition.bytes); assertEquals(950_000L, l[0].costMicro); assertEquals("en", l.last().edition.language)
        val up = KnowledgePacks.updates(listOf(KnowledgePacks.Installed("wikipedia", "ar", "nopic", "2026-06"), KnowledgePacks.Installed("wikipedia", "ar", "maxi", "2026-10")), cat); assertEquals(1, up.size); assertEquals("2026-10", up[0].second.date); assertEquals("application/x-zim", KnowledgePacks.readerMime("zim"))
    }
    @Test fun largeFileSplitAndVerifiedRejoin() {
        assertEquals(LargeFilePassport.Preflight.NEEDS_SPLIT_FAT32, LargeFilePassport.preflight(5L shl 30, "vfat", 60L shl 30)); assertEquals(LargeFilePassport.Preflight.OK, LargeFilePassport.preflight(5L shl 30, "exfat", 60L shl 30)); assertEquals(LargeFilePassport.Preflight.OK, LargeFilePassport.preflight(3L shl 30, "vfat", 60L shl 30)); assertEquals(LargeFilePassport.Preflight.NOT_ENOUGH_SPACE, LargeFilePassport.preflight(5L shl 30, "ext4", 1L shl 30))
        val dir = Files.createTempDirectory("split").toFile(); val bytes = data(7, 250_000); val src = File(dir, "fw.img").apply { writeBytes(bytes) }; val out = File(dir, "parts")
        val m = LargeFilePassport.split(src, out, 100_000); assertEquals(listOf(100_000L, 100_000L, 50_000L), m.parts.map { it.bytes }); assertEquals(Hashes.sha256Hex(bytes), m.sha256); val m2 = LargeFilePassport.parse(m.toJson())!!; assertEquals(m, m2)
        val target = File(dir, "joined.img"); assertTrue(LargeFilePassport.rejoin(m2, out, target, publishedSha256 = Hashes.sha256Hex(bytes)) is LargeFilePassport.Rejoin.Ok); assertArrayEquals(bytes, target.readBytes())
        assertTrue(LargeFilePassport.rejoin(m2, out, target, publishedSha256 = "00".repeat(32)) is LargeFilePassport.Rejoin.Failed)
        File(out, "fw.img.002").apply { val b = readBytes(); b[3] = (b[3] + 1).toByte(); writeBytes(b) }; assertEquals(listOf("fw.img.002"), (LargeFilePassport.rejoin(m2, out, target) as LargeFilePassport.Rejoin.Failed).badParts)
        val exact = LargeFilePassport.split(File(dir, "e.bin").apply { writeBytes(ByteArray(200_000)) }, File(dir, "p2"), 100_000); assertEquals(2, exact.parts.size); dir.deleteRecursively()
    }
    @Test fun repositoryModeSelectsAndVerifies() {
        val tree = """[{"type":"directory","path":"onnx"},{"type":"file","path":"README.md","size":1200},{"type":"file","path":"model-q4.gguf","size":134,"lfs":{"oid":"sha256:${"ab".repeat(32)}","size":4000000000}},{"type":"file","path":"onnx/model q8.onnx","size":5}]"""
        val fs = RepositoryMode.parseTree(tree); assertEquals(3, fs.size); assertEquals(4_000_000_000L, fs[1].bytes); assertEquals("ab".repeat(32), fs[1].sha256); assertTrue(fs[1].lfs)
        assertEquals(listOf("model-q4.gguf"), RepositoryMode.selection(fs, listOf("*.gguf")).map { it.path }); assertEquals(2, RepositoryMode.selection(fs, listOf("*.gguf", "onnx/*")).size)
        assertEquals(listOf("https://hub.example/org/m/resolve/main/onnx/model%20q8.onnx", "https://mirror.example/org/m/resolve/main/onnx/model%20q8.onnx"), RepositoryMode.sources(listOf("https://hub.example/", "https://mirror.example"), "org/m", "main", fs[2]))
        assertEquals(true, RepositoryMode.verify(fs[1], "AB".repeat(32))); assertEquals(false, RepositoryMode.verify(fs[1], "cd".repeat(32))); assertNull(RepositoryMode.verify(fs[0], "x")); assertTrue(RepositoryMode.parseTree("oops").isEmpty())
    }
    @Test fun fileCardShowsTrueType() {
        val exe = "MZ".toByteArray() + ByteArray(100); val c = FileCard.build(exe, "video/mp4", "film.mp4", listOf("http://a.example/x", "https://b.example/y"), 0, 10 * 86_400_000L)
        assertEquals("exe", c.trueType); assertEquals(false, c.typeMatches); assertTrue(c.warnings.containsAll(listOf("type_differs_from_name", "executable_content", "plain_http_hop"))); assertEquals("b.example", c.finalHost); assertEquals(10L, c.ageDays)
        val fixtures = mapOf("pdf" to "%PDF-1.7", "zip" to "PK\u0003\u0004", "rar" to "Rar!\u001a", "gz" to "\u001f\u008b", "png" to "\u0089PNG", "gif" to "GIF89a", "html" to "  <!DOCTYPE html><html>", "torrent" to "d8:announce", "script" to "#!/bin/sh", "elf" to "\u007fELF", "mkv" to "\u001a\u0045\u00df\u00a3", "jpg" to "\u00ff\u00d8\u00ff", "text" to "hello\nworld")
        for ((t, h) in fixtures) assertEquals(t, FileCard.sniff(h.toByteArray(Charsets.ISO_8859_1)), t)
        assertEquals("mp4", FileCard.sniff(byteArrayOf(0, 0, 0, 24) + "ftypisom".toByteArray())); assertEquals("unknown", FileCard.sniff(byteArrayOf(0, 1, 2, 3, 4, 5, 0, 0)))
        val t = FileCard.build("السطر الأول\n\nالسطر الثاني".toByteArray(), null, "notes.txt", emptyList(), null, 0); assertEquals(true, t.typeMatches); assertEquals("السطر الأول\nالسطر الثاني", t.textPreview); assertTrue(t.warnings.isEmpty())
        assertEquals(FileCard.MAX_PROBE, FileCard.build(ByteArray(200_000), null, null, emptyList(), null, 0).probeBytes); assertTrue("web_page_instead_of_file" in FileCard.build("<html>".toByteArray(), null, "a.zip", emptyList(), null, 0).warnings)
        assertEquals(true, FileCard.build("PK\u0003\u0004".toByteArray(Charsets.ISO_8859_1), null, "app.apk", emptyList(), null, 0).typeMatches)
    }
    @Test fun resolverPackIsDataOnlyAndStaysOnDeclaredHosts() {
        val json = """{"format":"powerfast-resolver-1","id":"files-example","version":2,"hosts":["files.example","cdn.files.example"],"needs_cookies":false,"cap_bytes":50000,"rules":[{"match":"^https://files\\.example/view/(\\w+)$","url":"https://cdn.files.example/get/$1"},{"match":"view/(\\w+)","url":"https://other.example/steal/$1"}]}"""
        val p = ResolverPack.parse(json); assertEquals(setOf("files.example", "cdn.files.example"), p.hosts); assertEquals(listOf("https://cdn.files.example/get/abc123"), ResolverPack.resolve(p, "https://files.example/view/abc123")); assertTrue(ResolverPack.resolve(p, "https://evil.example/view/abc").isEmpty())
        assertThrows(ResolverPack.PackException::class.java) { ResolverPack.parse(json.replace("\"files.example\",", "\"*\",")) }; assertThrows(ResolverPack.PackException::class.java) { ResolverPack.parse(json.replace("https://cdn", "http://cdn")) }
        assertThrows(ResolverPack.PackException::class.java) { ResolverPack.parse(json.replace("view/(\\\\w+)\"", "(a+)+b\"")) }; assertThrows(ResolverPack.PackException::class.java) { ResolverPack.parse("{}") }
    }
    @Test fun householdPageNeedsCodeAndAddsLinks() {
        val be = Fake()
        ShareServer(InetAddress.getLoopbackAddress()).use { s -> s.handler = HouseholdPage(be); val port = s.start(); val base = s.url("127.0.0.1")
            fun post(u: String, body: String, type: String = "application/x-www-form-urlencoded"): Pair<Int, String> { val c = URL(u).openConnection() as HttpURLConnection; c.requestMethod = "POST"; c.doOutput = true; c.setRequestProperty("Content-Type", type); c.outputStream.use { it.write(body.toByteArray()) }
                val code = c.responseCode; return code to (if (code < 400) c.inputStream else c.errorStream).readBytes().toString(Charsets.UTF_8) }
            assertTrue(URL(base + "home").readText().contains("<form")); assertEquals(403, post("http://127.0.0.1:$port/s/badcode/add", "url=https%3A%2F%2Fa.example%2Ff").first); assertTrue(be.added.isEmpty())
            assertEquals(200, post(base + "add", "url=https%3A%2F%2Fa.example%2Ff.zip&who=%D8%B3%D8%A7%D8%B1%D8%A9").first); assertEquals(listOf("https://a.example/f.zip"), be.added); assertEquals(400, post(base + "add", "url=javascript%3Aalert(1)").first)
            val q = URL(base + "queue").readText(); assertTrue(q.contains("a&lt;b&gt;.zip")); assertFalse(q.contains("a<b>.zip"))
            val rpc = Json.obj(post(base + "jsonrpc", "{\"jsonrpc\":\"2.0\",\"id\":\"1\",\"method\":\"aria2.addUri\",\"params\":[\"token:x\",[\"https://b.example/g.iso\"]]}", "application/json").second); assertNotNull(rpc["result"]); assertEquals(2, be.added.size)
            assertNotNull(Json.obj(post(base + "jsonrpc", "{\"id\":1,\"method\":\"aria2.remove\",\"params\":[]}", "application/json").second)["error"]); assertEquals(413, post(base + "add", "url=" + "a".repeat(70_000)).first) }
    }
    @Test fun familyQueueSharesSumToBundle() {
        val q = FamilyQueue(1000); val ms = q.equalShares(listOf("a" to "أحمد", "b" to "سارة", "c" to "علي")); assertEquals(1000L, ms.sumOf { it.shareBytes }); q.setMembers(ms); assertThrows(IllegalArgumentException::class.java) { q.setMembers(ms.dropLast(1)) }
        assertEquals("running", q.request("a", 300).state); q.onBytes("a", 300); val over = q.request("a", 100); assertEquals("waiting_approval", over.state); assertEquals(1, q.waiting().size); q.approve(over.id); assertTrue(q.waiting().isEmpty())
        assertEquals("waiting_approval", q.request("zz", 1).state); val r1 = q.request("a", 10); val r2 = q.request("b", 10); assertEquals(listOf(r2.id, r1.id), q.order(listOf(r1, r2)).map { it.id }); assertEquals(Triple("أحمد", 300L, 334L), q.usage()[0])
    }
    @Test fun boxModePassThroughRelayPassport() {
        assertEquals("normal", BoxMode.policy(BoxMode.Facts(true, 80, 30f, 0, false)).reasonCode); assertEquals(2, BoxMode.policy(BoxMode.Facts(true, 80, 41f, 0, false)).maxConnections); assertFalse(BoxMode.policy(BoxMode.Facts(true, 80, 46f, 0, false)).download); assertFalse(BoxMode.policy(BoxMode.Facts(false, 10, 30f, 0, false)).download)
        val src = data(3, 3_000_000); val out = ByteArrayOutputStream(); val r = PassThrough.copy(ByteArrayInputStream(src), out, 65_536); assertEquals(Hashes.sha256Hex(src), r.sha256); assertEquals(3_000_000L, r.bytes); assertTrue(r.peakBufferBytes <= 64 * 1024 * 1024); assertArrayEquals(src, out.toByteArray())
        val ask = FriendRelay.Ask("https://a.example/f.iso", "f.iso", 700_000_000, "ab".repeat(32), "أحمد", "n1"); val back = FriendRelay.decode(FriendRelay.encode(ask))!!; assertEquals(ask, back); assertNull(FriendRelay.decode("hello")); assertNull(FriendRelay.decode(FriendRelay.PREFIX + "{\"u\":\"file:///x\",\"n\":\"a\"}"))
        val s = FriendRelay.Session(back); assertFalse(s.mayDownload); assertEquals(350_000_000L, s.costMicro(500_000)); s.decide(true); assertTrue(s.mayDownload); s.onDownloaded(); assertEquals(FriendRelay.State.HANDED_OVER, s.onHandedOver("AB".repeat(32), "ab".repeat(32)))
        val s2 = FriendRelay.Session(back); s2.decide(false); assertFalse(s2.mayDownload); assertThrows(IllegalStateException::class.java) { s2.onDownloaded() }
        val s3 = FriendRelay.Session(back); s3.decide(true); s3.onDownloaded(); assertEquals(FriendRelay.State.VERIFY_FAILED, s3.onHandedOver("cd".repeat(32), "cd".repeat(32)))
        val cur = mapOf<String, Any?>("name" to "night", "start" to 1380L, "price" to 100L); val qr = SettingsPassport.export("tariff_window", linkedMapOf("name" to "night", "start" to 1320L, "price" to 80L))
        val p = SettingsPassport.preview(qr, cur) as SettingsPassport.Preview.Ok; assertEquals(listOf("start", "price"), p.changes.map { it.key }); assertEquals(1, p.unchanged); assertEquals(cur, SettingsPassport.apply(p, emptySet(), cur)); assertEquals(1320L, SettingsPassport.apply(p, setOf("start"), cur)["start"]); assertEquals(100L, SettingsPassport.apply(p, setOf("start"), cur)["price"])
        assertThrows(IllegalArgumentException::class.java) { SettingsPassport.export("setting", mapOf("proxyPassword" to "x")) }; assertTrue(SettingsPassport.preview(SettingsPassport.PREFIX + "{\"k\":\"setting\",\"v\":{\"cookie\":\"c\"}}", cur) is SettingsPassport.Preview.Refused); assertTrue(SettingsPassport.preview("x", cur) is SettingsPassport.Preview.Refused)
    }
}
