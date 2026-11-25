package com.powerfast.innovations

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.community.DataPacks
import com.powerfast.innovations.community.UpdateGate
import com.powerfast.innovations.share.*
import com.powerfast.innovations.trust.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.io.File
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URL
import java.nio.file.Files

class TrustShareTest {
    private fun data(seed: Int, n: Int) = ByteArray(n) { ((it * seed + it / 7) % 253).toByte() }

    @Test fun provenanceTravelsAndHidesSecrets() {
        val p = Provenance.create("كتاب.pdf", 1234, "ab".repeat(32), "https://user:pw@cdn.example/f.pdf?token=SECRET&id=7&X-Amz-Signature=abc#x", "https://site.example/page?session=zzz", listOf("https://r.example/a?sig=1"), "cd".repeat(32), 99, "wifi", true)
        val json = p.toJson(); assertFalse(json.contains("SECRET")); assertFalse(json.contains("pw@")); assertFalse(json.contains("zzz")); assertTrue(json.contains("id=7"))
        val back = Provenance.parse(json)!!; assertEquals(p, back); assertEquals("verified:sha256", back.verification)
        val hop = back.handedOver("هاتف أحمد", 500); assertEquals(1, Provenance.parse(hop.toJson())!!.hops.size)
        assertNull(Provenance.parse("{\"format\":\"other\"}")); assertNull(Provenance.parse("not json")); assertEquals("كتاب.pdf.provenance.json", Provenance.sidecarName("كتاب.pdf"))
    }
    @Test fun spoofGuardShowsTrueExtension() {
        val rlo = SpoofGuard.inspect("invoice‮fdp.exe"); assertEquals("exe", rlo.trueExtension); assertTrue(SpoofGuard.Warning.DIRECTION_OVERRIDE in rlo.warnings); assertTrue(SpoofGuard.Warning.EXECUTABLE in rlo.warnings); assertEquals("invoicefdp.exe", rlo.displayName)
        val dbl = SpoofGuard.inspect("صورة.jpg.exe"); assertTrue(SpoofGuard.Warning.DOUBLE_EXTENSION in dbl.warnings)
        assertTrue(SpoofGuard.Warning.DOUBLE_EXTENSION in SpoofGuard.inspect("report.pdf            .scr").warnings)
        assertTrue(SpoofGuard.Warning.TYPE_DISGUISED in SpoofGuard.inspect("film.mp4", "exe").warnings); assertTrue(SpoofGuard.Warning.TRAILING_SPACE_OR_DOT in SpoofGuard.inspect("a.exe. ").warnings)
        assertTrue(SpoofGuard.Warning.INVISIBLE_CHARACTERS in SpoofGuard.inspect("a​.pdf").warnings)
        assertTrue(SpoofGuard.inspect("تقرير السنة ٢٠٢٦.pdf", "pdf").safe); assertTrue(SpoofGuard.inspect("archive.tar.gz").safe); assertTrue(SpoofGuard.inspect("movie.mkv", "mkv").safe)
        val iso = SpoofGuard.isolate("a‮b.txt"); assertEquals('⁨', iso.first()); assertEquals('⁩', iso.last()); assertFalse(iso.contains('‮'))
    }
    @Test fun expectationAlarmStopsOnMismatch() {
        val exp = ExpectationAlarm.Expected(1_000_000, "video/mp4", "film.mp4")
        assertFalse(ExpectationAlarm.check(exp, ExpectationAlarm.Actual(1_005_000, "mp4", null)).stop)
        assertEquals(listOf(ExpectationAlarm.Mismatch.SIZE_DIFFERS), ExpectationAlarm.check(exp, ExpectationAlarm.Actual(1_020_000, "mp4", null)).mismatches)
        assertEquals(listOf(ExpectationAlarm.Mismatch.EXECUTABLE_INSTEAD_OF_MEDIA_OR_DOCUMENT), ExpectationAlarm.check(exp, ExpectationAlarm.Actual(1_000_000, "exe", null)).mismatches)
        assertEquals(listOf(ExpectationAlarm.Mismatch.WEB_PAGE_INSTEAD_OF_FILE), ExpectationAlarm.check(ExpectationAlarm.Expected(null, "application/zip", "a.zip"), ExpectationAlarm.Actual(900, "html", null)).mismatches)
        assertFalse(ExpectationAlarm.check(ExpectationAlarm.Expected(null, null, null), ExpectationAlarm.Actual(5, "exe", null)).stop)
        assertFalse(ExpectationAlarm.check(ExpectationAlarm.Expected(null, "application/octet-stream", "setup.exe"), ExpectationAlarm.Actual(5, "exe", null)).stop)
    }
    @Test fun familyProfileQueuesOutsideLimits() {
        val f = FamilyProfiles("4821", byteArrayOf(1, 2, 3)); f.put(FamilyProfiles.ChildProfile("c", "سارة", setOf("school.example"), setOf("pdf", "mp4"), 100))
        assertEquals(FamilyProfiles.Decision.ALLOWED, f.request("c", "u", "files.school.example", "pdf", 60).first); f.onBytes("c", 60)
        val (d, r) = f.request("c", "u", "files.school.example", "pdf", 60); assertEquals(FamilyProfiles.Decision.NEEDS_APPROVAL, d); assertEquals("over_data_allowance", r!!.reason)
        assertEquals("source_not_on_list", f.request("c", "u", "evilschool.example", "pdf", 1).second!!.reason); assertEquals("type_not_on_list", f.request("c", "u", "school.example", "apk", 1).second!!.reason)
        assertEquals(3, f.waiting().size); assertNull(f.decide(r.id, "0000", true, 0)); assertEquals("approved", f.decide(r.id, "4821", true, 0)!!.state); assertEquals(2, f.waiting().size)
        repeat(5) { f.decide(2, "1111", true, 10) }; assertNull(f.decide(2, "4821", true, 20)); assertEquals("declined", f.decide(2, "4821", false, 70_000)!!.state)
    }
    @Test fun privacyReceiptListsWhatWasSentWithoutValues() {
        val r = PrivacyReceipt(1)
        r.onRequest("https://a.example/f?x=1", "wifi", "direct", mapOf("User-Agent" to "PF/1", "Cookie" to "sid=SECRETVALUE; theme=dark", "Referer" to "https://p.example/?token=T"))
        r.onRequest("http://cdn.example:8080/f", "wifi", "direct", mapOf("User-Agent" to "PF/1", "Authorization" to "Bearer X"))
        val s = r.summary(); assertEquals(listOf("a.example", "cdn.example"), s.hosts); assertEquals(listOf("sid", "theme"), s.cookieNamesByHost["a.example"]); assertEquals(listOf("cdn.example"), s.authorizationSentTo)
        assertEquals(listOf("cdn.example"), s.plainHttpHosts); assertEquals(listOf("PF/1"), s.userAgents); assertFalse(s.toString().contains("SECRETVALUE")); assertFalse(s.toString().contains("token=T"))
    }
    @Test fun routePolicyFailsClosed() {
        val rules = listOf(RoutePolicy.Rule("*.onionsite.example", RoutePolicy.Route.TOR_APP), RoutePolicy.Rule("private.example", RoutePolicy.Route.VPN_ONLY), RoutePolicy.Rule("*", RoutePolicy.Route.PROXY, "home"))
        val up = RoutePolicy.NetState(true, setOf("home"), true); val down = RoutePolicy.NetState(false, emptySet(), false)
        assertEquals(RoutePolicy.Decision.Go(RoutePolicy.Route.VPN_ONLY, null), RoutePolicy.decide("private.example", rules, up)); assertEquals(RoutePolicy.Decision.Pause("vpn_down"), RoutePolicy.decide("private.example", rules, down))
        assertEquals(RoutePolicy.Decision.Pause("tor_app_not_running"), RoutePolicy.decide("a.onionsite.example", rules, down)); assertEquals(RoutePolicy.Decision.Pause("proxy_down"), RoutePolicy.decide("other.example", rules, down))
        assertEquals(RoutePolicy.Decision.Go(RoutePolicy.Route.DIRECT, null), RoutePolicy.decide("x.example", emptyList(), down))
        assertTrue(RoutePolicy.leakFree(listOf("private.example", "o.example"), rules, up)); assertFalse(RoutePolicy.leakFree(listOf("o.example", "private.example"), rules, up.copy(vpnUp = false)))
    }
    @Test fun shareServerResumesVerifiesAndRefusesWithoutCode() {
        val dir = Files.createTempDirectory("share").toFile(); val src = File(dir, "src.bin").apply { writeBytes(data(11, 700_000)) }
        val prov = Provenance.create("ملف <b>.bin", 700_000, Hashes.sha256Hex(src), "https://o.example/f", null, emptyList(), null, 5, "wifi", true)
        ShareServer(InetAddress.getLoopbackAddress(), shelfTitle = "رف أحمد").use { s ->
            val port = s.start(); s.offer(src, "ملف <b>.bin", prov.toJson()); val base = s.url("127.0.0.1")
            fun code(u: String) = (URL(u).openConnection() as HttpURLConnection).let { it.responseCode.also { _ -> it.disconnect() } }
            assertEquals(403, code("http://127.0.0.1:$port/")); assertEquals(403, code("http://127.0.0.1:$port/s/wrongcode/")); assertEquals(403, code("http://127.0.0.1:$port/s/wrongcode/f/x")); assertEquals(404, code(base + "f/nope")); assertEquals(404, code(base + "../../etc/passwd"))
            val html = URL(base).readText(); assertTrue(html.contains("dir=\"rtl\"")); assertTrue(html.contains("ملف &lt;b&gt;.bin")); assertFalse(html.contains("<b>.bin"))
            val items = ShareClient.shelf(base); assertEquals(1, items.size); val it0 = items[0]; assertEquals(700_000L, it0.size)
            val target = File(dir, "got.bin")
            val first = ShareClient.fetch(base, it0, target, limitBytes = 250_000); assertTrue(first is ShareClient.Result.Failed); assertEquals(250_000L, File(target.path + ".pfpart").length()); assertFalse(target.exists())
            val second = ShareClient.fetch(base, it0, target) as ShareClient.Result.Verified; assertEquals(450_000L, second.bytesFetchedNow); assertArrayEquals(src.readBytes(), target.readBytes())
            assertEquals(700_000L, s.bytesSent.get())
            assertEquals(prov, Provenance.parse(ShareClient.provenance(base, it0)!!))
            // a corrupted partial is caught by the hash and never becomes the final file
            val t2 = File(dir, "bad.bin"); File(t2.path + ".pfpart").writeBytes(ByteArray(100_000))
            assertTrue(ShareClient.fetch(base, it0, t2) is ShareClient.Result.Mismatch); assertFalse(t2.exists()); assertFalse(File(t2.path + ".pfpart").exists())
            val c = URL(base + "f/" + it0.id).openConnection() as HttpURLConnection; c.setRequestProperty("Range", "bytes=-100"); assertEquals(206, c.responseCode); assertEquals("bytes 699900-699999/700000", c.getHeaderField("Content-Range")); assertEquals(100, c.inputStream.readBytes().size)
            val c2 = URL(base + "f/" + it0.id).openConnection() as HttpURLConnection; c2.setRequestProperty("Range", "bytes=900000-"); assertEquals(416, c2.responseCode)
            assertTrue(URL(base + "f/" + it0.id + ".sha256").readText().startsWith(it0.sha256))
        }
        dir.deleteRecursively(); assertEquals(12, ShareServer.newCode().length); assertNotEquals(ShareServer.newCode(), ShareServer.newCode())
    }
    @Test fun shoppingListRoundTripAndImport() {
        val dir = Files.createTempDirectory("sneak").toFile(); val a = data(3, 5000); val b = data(4, 800)
        val l = ShoppingList.ListFile(1, "أحمد", listOf(ShoppingList.Request("1", "https://x.example/a.iso", "a.iso", 5000, Hashes.sha256Hex(a)), ShoppingList.Request("2", "https://x.example/b.zip", "b.zip", 800, null),
            ShoppingList.Request("3", "https://x.example/c", "c.bin", 10, null), ShoppingList.Request("4", "https://x.example/d", "d.bin", null, Hashes.sha256Hex(a)), ShoppingList.Request("5", "https://x.example/e", "e.bin", null, null)))
        val json = ShoppingList.export(l); assertTrue(json.length < 1200); assertEquals(l, ShoppingList.parse(json)); assertNull(ShoppingList.parse("{}"))
        File(dir, "A.ISO").writeBytes(a); File(dir, "b.zip").writeBytes(b); File(dir, "c.bin").writeBytes(ByteArray(11)); File(dir, "d.bin").writeBytes(b)
        val r = ShoppingList.import(l, dir)
        assertEquals(listOf(ShoppingList.Outcome.VERIFIED_HASH, ShoppingList.Outcome.ACCEPTED_SIZE_ONLY, ShoppingList.Outcome.SIZE_MISMATCH, ShoppingList.Outcome.HASH_MISMATCH, ShoppingList.Outcome.MISSING), r.lines.map { it.outcome })
        assertEquals(2, r.closed); assertEquals(0L, r.mobileBytesUsed); assertEquals(listOf("3", "4", "5"), r.open.map { it.id })
        assertTrue(ShoppingList.helperPage(l.copy(requests = listOf(ShoppingList.Request("9", "https://x/?a=\"><script>", "n<.bin", null, null)))).contains("&lt;")); dir.deleteRecursively()
    }
    @Test fun handOffKeepsOnlyProvenBlocks() {
        val dir = Files.createTempDirectory("hand").toFile(); val full = data(13, 1_000_000); val part = File(dir, "p.part")
        val bytes = ByteArray(1_000_000); full.copyInto(bytes, 0, 0, 400_000); full.copyInto(bytes, 524_288, 524_288, 800_000); part.writeBytes(bytes)
        val segs = listOf(HandOff.Segment(0, 524_287, 400_000), HandOff.Segment(524_288, 999_999, 275_712))
        val pkg = HandOff.Package("https://h.example/f?token=T", listOf("https://m.example/f"), "f.bin", 1_000_000, "\"e\"", null, null, segs, 65_536, HandOff.blockHashes(part, segs, 65_536), null)
        assertEquals(10, pkg.blockHashes.size); val json = HandOff.toJson(pkg); assertFalse(json.contains("token=T")); val back = HandOff.parse(json)!!; assertEquals(pkg.segments, back.segments); assertEquals(pkg.blockHashes, back.blockHashes)
        val ok = HandOff.accept(back, part); assertEquals(6 * 65_536L + 4 * 65_536L, ok.keptBytes); assertTrue(ok.damagedBlocks.isEmpty())
        val dmg = part.readBytes(); dmg[3 * 65_536 + 5] = (dmg[3 * 65_536 + 5] + 1).toByte(); part.writeBytes(dmg)
        val bad = HandOff.accept(back, part); assertEquals(listOf(3L), bad.damagedBlocks); assertEquals(3 * 65_536L, bad.segments[0].committed); assertEquals(4 * 65_536L, bad.segments[1].committed)
        assertTrue(HandOff.aria2Input(pkg).contains("continue=true")); dir.deleteRecursively()
    }
    @Test fun updateGateRefusesDowngradeAndForeignSigner() {
        val inst = UpdateGate.Installed("com.powerfast.downloader", 12, setOf("AA11"))
        fun c(pkg: String? = "com.powerfast.downloader", v: Long? = 13, sig: Set<String> = setOf("aa11"), pub: String? = "ff") = UpdateGate.Candidate(pkg, v, sig, "FF", pub)
        val ok = UpdateGate.check(inst, c()) as UpdateGate.Verdict.Acceptable; assertTrue(ok.needsUserConfirmation); assertTrue(ok.hashChecked)
        fun reasons(x: UpdateGate.Candidate) = (UpdateGate.check(inst, x) as UpdateGate.Verdict.Refused).reasons
        assertEquals(listOf(UpdateGate.Refusal.DOWNGRADE), reasons(c(v = 11))); assertEquals(listOf(UpdateGate.Refusal.SAME_VERSION), reasons(c(v = 12))); assertEquals(listOf(UpdateGate.Refusal.FOREIGN_SIGNATURE), reasons(c(sig = setOf("bb22"))))
        assertEquals(listOf(UpdateGate.Refusal.FOREIGN_SIGNATURE), reasons(c(sig = setOf("aa11", "bb22")))); assertEquals(listOf(UpdateGate.Refusal.UNSIGNED), reasons(c(sig = emptySet()))); assertEquals(listOf(UpdateGate.Refusal.DIFFERENT_APP), reasons(c(pkg = "com.other")))
        assertEquals(listOf(UpdateGate.Refusal.HASH_MISMATCH), reasons(c(pub = "00"))); assertEquals(listOf(UpdateGate.Refusal.NOT_AN_APP_PACKAGE), reasons(c(pkg = null)))
        assertEquals("advanced_flow_or_adb_needed", UpdateGate.preTransferNotice(36, true))
    }
    @Test fun dataPacksAcceptedOnlyWithMatchingHash() {
        val body = "{\"format\":\"powerfast-tariffs-1\"}".toByteArray(); val sha = Hashes.sha256Hex(body)
        assertTrue(DataPacks.check(null, DataPacks.Candidate("t", 2, "tariffs", body, sha)) is DataPacks.Verdict.Acceptable)
        fun reasons(c: DataPacks.Candidate, i: DataPacks.Installed? = null) = (DataPacks.check(i, c) as DataPacks.Verdict.Refused).reasons
        assertEquals(listOf(DataPacks.Refusal.HASH_MISMATCH), reasons(DataPacks.Candidate("t", 2, "tariffs", body, "00".repeat(32)))); assertEquals(listOf(DataPacks.Refusal.NO_PUBLISHED_HASH), reasons(DataPacks.Candidate("t", 2, "tariffs", body, null)))
        assertEquals(listOf(DataPacks.Refusal.OLDER_OR_SAME_VERSION), reasons(DataPacks.Candidate("t", 2, "tariffs", body, sha), DataPacks.Installed("t", 2, sha)))
        val elf = byteArrayOf(0x7F, 'E'.code.toByte(), 'L'.code.toByte(), 'F'.code.toByte(), 0); assertEquals(listOf(DataPacks.Refusal.NOT_DATA), reasons(DataPacks.Candidate("t", 2, "rules", elf, Hashes.sha256Hex(elf))))
        assertTrue(DataPacks.Refusal.UNKNOWN_KIND in reasons(DataPacks.Candidate("t", 2, "native", body, sha)))
        val cap = DataPacks.DataCap(1000); assertTrue(cap.allow(1000)); cap.onSpent(600); assertFalse(cap.allow(401)); assertTrue(cap.allow(400))
    }
}
