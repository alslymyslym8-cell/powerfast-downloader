package com.powerfast.innovations

import com.powerfast.innovations.insights.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class InsightsTest {
    @Test fun everyStateHasAWhy() {
        for (s in DecisionTrace.ALL_STATES) assertTrue(DecisionTrace.explain(DecisionTrace.Facts(s)).isNotEmpty(), s)
        val w = DecisionTrace.explain(DecisionTrace.Facts("SCHEDULED", windowName = "night", windowOpensInMinutes = 95, savingMicro = 4_000_000))[0]
        assertEquals(DecisionTrace.Code.SCHEDULED_TARIFF_WINDOW, w.code); assertEquals("tariffWindow", w.rule); assertEquals("4000000", w.args["saving_micro"])
        val r = DecisionTrace.explain(DecisionTrace.Facts("RUNNING", connections = 2, defaultConnections = 8, hostRuleConnections = 2, politeCap = 5000))
        assertEquals(listOf(DecisionTrace.Code.RUNNING_FEWER_CONNECTIONS_HOST_RULE, DecisionTrace.Code.RUNNING_SPEED_CAPPED_POLITE), r.map { it.code })
        assertEquals(DecisionTrace.Code.RUNNING_FEWER_CONNECTIONS_FIX_MEMORY, DecisionTrace.explain(DecisionTrace.Facts("RUNNING", connections = 1, fixMemoryConnections = 1))[0].code)
        assertEquals(DecisionTrace.Code.PAUSED_LOW_SPACE, DecisionTrace.explain(DecisionTrace.Facts("PAUSED", waitReason = "LOW_SPACE"))[0].code)
        assertEquals(DecisionTrace.Code.HOST_LIMIT, DecisionTrace.explain(DecisionTrace.Facts("QUEUED", waitReason = "HOST_LIMIT"))[0].code)
        assertEquals(DecisionTrace.Code.WAITING_CAPTIVE_PORTAL, DecisionTrace.explain(DecisionTrace.Facts("WAITING_NETWORK", waitReason = "CAPTIVE_PORTAL"))[0].code)
        assertEquals(DecisionTrace.Code.SCHEDULED_DAILY_WINDOW, DecisionTrace.explain(DecisionTrace.Facts("SCHEDULED", waitReason = "OUTSIDE_WINDOW"))[0].code)
    }
    @Test fun fixMemoryRemembersWhatWorked() {
        val m = FixMemory(); assertEquals(FixMemory.Fix.FEWER_CONNECTIONS, m.suggest("h.example", "HTTP_429")[0].fix); assertFalse(m.suggest("h.example", "HTTP_429")[0].remembered)
        m.onResult("H.example", "HTTP_429", FixMemory.Fix.FEWER_CONNECTIONS, false, 1); m.onResult("h.example", "HTTP_429", FixMemory.Fix.FEWER_CONNECTIONS, false, 2)
        m.onResult("h.example", "HTTP_429", FixMemory.Fix.SINGLE_CONNECTION, true, 3); m.onResult("h.example", "HTTP_429", FixMemory.Fix.SINGLE_CONNECTION, true, 4)
        val s = m.suggest("h.example", "HTTP_429"); assertEquals(FixMemory.Fix.SINGLE_CONNECTION, s[0].fix); assertTrue(s[0].remembered); assertTrue(s.none { it.fix == FixMemory.Fix.FEWER_CONNECTIONS })
        assertEquals(FixMemory.Fix.SINGLE_CONNECTION, m.proactive("h.example")!!.fix); assertNull(m.proactive("other.example"))
        val n = FixMemory(); n.import(m.export()); assertEquals(FixMemory.Fix.SINGLE_CONNECTION, n.suggest("h.example", "HTTP_429")[0].fix); n.forget("h.example"); assertNull(n.proactive("h.example"))
        assertEquals(listOf(FixMemory.Fix.REFRESH_LINK), m.candidates("LINK_EXPIRED"))
    }
    @Test fun slowExplainerNamesTheBottleneck() {
        fun f(bps: Long = 100_000, pc: List<Long> = listOf(25_000, 25_000, 25_000, 25_000), limit: Long? = null, polite: Long? = null, thermal: Boolean = false, rssi: Int? = -55, link: Long? = null, other: Long = 0, best: Long? = 1_000_000, lat: Long? = 40, base: Long? = 40) =
            SlowExplainer.explain(SlowExplainer.Facts(bps, pc.size, pc, limit, polite, thermal, rssi, link, other, best, lat, base))
        assertEquals(SlowExplainer.Bottleneck.OWN_RULE, f(limit = 100_000).bottleneck); assertEquals("polite_mode_is_on", f(polite = 110_000).stepCode)
        assertEquals(SlowExplainer.Bottleneck.THERMAL, f(thermal = true).bottleneck); assertEquals(SlowExplainer.Bottleneck.WIFI_SIGNAL, f(rssi = -82).bottleneck)
        assertEquals(SlowExplainer.Bottleneck.HOME_LINE, f(link = 120_000).bottleneck); assertEquals(SlowExplainer.Bottleneck.SHARED_LINE, f(lat = 190).bottleneck)
        assertEquals(SlowExplainer.Answer(SlowExplainer.Bottleneck.SERVER_LIMIT, "server_limits_each_connection"), f()); assertEquals(SlowExplainer.Bottleneck.NOT_SLOW, f(bps = 900_000).bottleneck)
        assertEquals(SlowExplainer.Bottleneck.UNKNOWN, f(best = null).bottleneck)
    }
    @Test fun riskForecastIsCalibratedOnHistoryAndProposesAlternative() {
        val r = RiskForecast()
        repeat(20) { r.record(RiskForecast.Outcome("bad.example", 20, "sim1", 3, false)) }; repeat(2) { r.record(RiskForecast.Outcome("bad.example", 20, "sim1", 3, true)) }
        repeat(30) { r.record(RiskForecast.Outcome("good.example", 3, "wifi", 1, true)) }
        val bad = r.forecast("bad.example", 20, "sim1", 500_000_000, hasMirror = true); assertTrue(bad.failureRisk > 0.7, "risk ${bad.failureRisk}"); assertTrue("mirror" in bad.alternatives)
        val good = r.forecast("good.example", 3, "wifi", 1_000_000); assertTrue(good.failureRisk < 0.2, "risk ${good.failureRisk}"); assertTrue(good.alternatives.isEmpty())
        val fit = r.forecast("good.example", 3, "wifi", 1_000_000, secondsNeeded = 500, secondsAvailable = 100); assertEquals(1.0, fit.failureRisk, 0.0); assertEquals(listOf("another_window"), fit.alternatives)
        assertEquals(0.2, RiskForecast().forecast("x", 1, "n", null).failureRisk, 0.0001)
    }
    @Test fun arabicSearchMatchesSpellingVariants() {
        val s = LibrarySearch()
        s.put(LibrarySearch.Doc(1, "مُحاضرة الأحياء - الفصل الثاني.pdf", "https://school.example/bio")); s.put(LibrarySearch.Doc(2, "رواية مدينة النحاس.epub", text = "قال الراوي إنّ المدينة بعيدة"))
        s.put(LibrarySearch.Doc(3, "Ahmad Shawqi - Diwan.mp3")); s.put(LibrarySearch.Doc(4, "أحمد شوقي - الشوقيات.pdf")); s.put(LibrarySearch.Doc(5, "linux-6.1.iso", location = "blue flash"))
        fun ids(q: String) = s.search(q).map { it.doc.id }
        assertEquals(listOf(1L), ids("محاضره الاحياء")); assertEquals(listOf(1L), ids("الأحياء الثانى")); assertEquals(listOf(2L), ids("مدينه")); assertEquals(listOf(2L), ids("الراوى")); assertEquals(listOf(1L), ids("school"))
        assertTrue(ids("احمد شوقى").containsAll(listOf(3L, 4L)), "translit ${ids("احمد شوقى")}"); assertEquals(4L, ids("احمد شوقى")[0]); assertTrue(4L in ids("ahmed shawki")); assertEquals(listOf(5L), ids("LINUX")); assertTrue(ids("غير موجود").isEmpty())
        assertEquals("احمد", ArabicText.normalize("أَحْمَد")); assertEquals("123", ArabicText.digits("١٢٣")); assertEquals(ArabicText.normalize("مدرسة"), ArabicText.normalize("مدرسه")); assertEquals(ArabicText.normalize("مسؤول"), ArabicText.normalize("مسوول"))
    }
    @Test fun harvesterExtractsAllLinksAndFlagsGaps() {
        val text = """شوف الروابط: https://h.example/s/film.part1.rar، و https://h.example/s/film.part2.rar
            (https://h.example/s/film.part4.rar) ثم https://h.example/s/film.part5.rar.
            حلقات http://v.example/ep_07.mp4 http://v.example/ep_08.mp4 http://v.example/ep_10.mp4 وكذلك magnet:?xt=urn:btih:abcdef0123456789abcdef0123456789abcdef01&dn=x
            and one file https://x.example/readme.txt, plus dup https://x.example/readme.txt"""
        val h = Harvester.harvest(text); assertEquals(9, h.urls.size); assertEquals(2, h.series.size)
        assertEquals(listOf(3), h.series[0].missing); assertEquals(listOf(1, 2, 4, 5), h.series[0].present); assertEquals(listOf(9), h.series[1].missing)
        assertEquals(2, h.singles.size); assertTrue(h.urls.none { it.endsWith(".") || it.endsWith(")") || it.endsWith("،") || it.endsWith(",") })
        assertEquals(listOf(1), Harvester.harvest("http://a.example/x.part2.rar http://a.example/x.part3.rar").series[0].missing)
        assertEquals(listOf("https://en.wikipedia.org/wiki/A_(b)"), Harvester.links("see https://en.wikipedia.org/wiki/A_(b)."))
    }
    @Test fun volumeDoctorPinpointsTheBadVolume() {
        fun v(n: String, b: Long, ok: Boolean? = null) = VolumeDoctor.Volume(n, b, ok)
        val full = VolumeDoctor.examine(listOf(v("a.part1.rar", 100), v("a.part2.rar", 100), v("a.part3.rar", 40)))[0]; assertTrue(full.complete)
        val miss = VolumeDoctor.examine(listOf(v("a.part01.rar", 100), v("a.part03.rar", 100), v("a.part04.rar", 40)))[0]; assertEquals(listOf(2), miss.missing); assertEquals(listOf("a.part02.rar"), miss.refetch)
        val trunc = VolumeDoctor.examine(listOf(v("b.7z.001", 100), v("b.7z.002", 60), v("b.7z.003", 100), v("b.7z.004", 10)))[0]; assertEquals(listOf("b.7z.002"), trunc.refetch); assertFalse(trunc.complete)
        val dmg = VolumeDoctor.examine(listOf(v("c.zip.001", 100, true), v("c.zip.002", 100, false), v("c.zip.003", 5, true)))[0]; assertEquals(listOf("c.zip.002"), dmg.refetch)
        val old = VolumeDoctor.examine(listOf(v("d.r00", 100), v("d.r02", 30)))[0]; assertEquals(listOf("d.rar", "d.r01"), old.refetch)
        assertTrue(VolumeDoctor.examine(listOf(v("plain.zip", 5))).isEmpty())
    }
    @Test fun realLinkFinderRanksTheFileAboveFakeButtons() {
        val cs = listOf(RealLinkFinder.Candidate("https://ads.popads.example/click?id=1", "DOWNLOAD NOW", "site.example", imageOnly = true), RealLinkFinder.Candidate("https://other.example/landing", "تحميل مباشر", "site.example", insideIframeOrAdSlot = true),
            RealLinkFinder.Candidate("https://dl.site.example/files/book-v2.pdf?t=1", "book-v2.pdf (3 MB)", "site.example", declaredBytes = 3_000_000), RealLinkFinder.Candidate("javascript:void(0)", "Download", "site.example"), RealLinkFinder.Candidate("https://site.example/about", "About", "site.example"))
        val r = RealLinkFinder.rank(cs, "book-v2.pdf"); assertEquals("https://dl.site.example/files/book-v2.pdf?t=1", r[0].candidate.href); assertFalse(r[0].likelyFake); assertTrue("ends_with_file_extension" in r[0].reasons)
        assertTrue(r.first { it.candidate.href.contains("popads") }.likelyFake); assertTrue(r.first { it.candidate.href.contains("landing") }.likelyFake); assertFalse(r.first { it.candidate.href.endsWith("/about") }.likelyFake)
    }
    @Test fun mirrorFinderUsesOnlyDeclaredAndVerifiedMirrors() {
        val d = MirrorFinder.fromHeaders(listOf("<https://m2.example/f.iso>; rel=duplicate; pri=2; geo=de, <https://m1.example/f.iso>; rel=\"duplicate\"; pri=1", "<https://o.example/f.iso.meta4>; rel=describedby; type=\"application/metalink4+xml\", <https://o.example/x,y>; rel=next"))
        assertEquals(listOf("https://m1.example/f.iso", "https://m2.example/f.iso"), d.mirrors.map { it.url }); assertEquals("https://o.example/f.iso.meta4", d.metalinkUrl); assertEquals("de", d.mirrors[1].geo)
        val a = byteArrayOf(1, 2, 3)
        assertEquals(MirrorFinder.Check.SAME_BY_DIGEST, MirrorFinder.verify(10, mapOf("sha256" to "AB"), 10, mapOf("sha256" to "ab"), null, null)); assertEquals(MirrorFinder.Check.DIFFERENT, MirrorFinder.verify(10, mapOf("sha256" to "ab"), 10, mapOf("sha256" to "cd"), a, a))
        assertEquals(MirrorFinder.Check.SAME_BY_OVERLAP, MirrorFinder.verify(10, emptyMap(), 10, emptyMap(), a, a)); assertEquals(MirrorFinder.Check.DIFFERENT, MirrorFinder.verify(10, emptyMap(), 11, emptyMap(), a, a))
        assertEquals(MirrorFinder.Check.DIFFERENT, MirrorFinder.verify(10, emptyMap(), 10, emptyMap(), a, byteArrayOf(1, 2, 4))); assertEquals(MirrorFinder.Check.UNPROVEN, MirrorFinder.verify(10, emptyMap(), 10, emptyMap(), null, null)); assertFalse(MirrorFinder.usable(MirrorFinder.Check.UNPROVEN))
    }
    @Test fun filingKeepsArabicNamesExactly() {
        val title = "مُقدِّمة ابن خلدون — الجزء الأوّل"
        assertEquals("$title.pdf", FilingLearner.suggestName("a3f9c2e4b7d81f06a3f9c2e4.pdf", title)); assertArrayEquals("$title.pdf".toByteArray(), FilingLearner.suggestName("download.pdf", title)!!.toByteArray())
        assertNull(FilingLearner.suggestName("تقرير.pdf", title)); assertNull(FilingLearner.suggestName("download.pdf", " ")); assertEquals("فيروز - نسّم علينا الهوى.mp3", FilingLearner.suggestName("videoplayback.mp3", "نسّم علينا الهوى", "فيروز"))
        assertEquals("a b.pdf", FilingLearner.suggestName("file.pdf", "a/‮b".replace("/", " ")))
        val l = FilingLearner(); assertNull(l.suggestFolder("x.pdf", "school.example", "application/pdf"))
        repeat(3) { l.onUserMove("m$it.pdf", "school.example", "application/pdf", "دراسة") }; repeat(4) { l.onUserMove("n$it.pdf", "news.example", "application/pdf", "Docs") }
        assertEquals("دراسة", l.suggestFolder("new.pdf", "school.example", "application/pdf")!!.folder); assertEquals("Docs", l.suggestFolder("new.pdf", "unknown.example", "application/pdf")!!.folder)
    }
    @Test fun naturalLanguageRulesBecomeStructuredRules() {
        val a = RuleParser.parse("نزّل الفيديوهات الأكبر من ٢٠٠ ميجا فقط في باقة الليل")!!
        assertEquals(RuleParser.Rule("download", setOf("video"), minBytes = 200_000_000, window = "night", only = true), a); assertFalse(a.enabled)
        val b = RuleParser.parse("download videos larger than 200 MB only in the night bundle")!!; assertEquals(a, b); assertEquals("download type=video size>200000000 window=night only", RuleParser.describe(b))
        assertEquals(RuleParser.Rule("block", setOf("app")), RuleParser.parse("never download apps")); assertEquals(RuleParser.Rule("block", setOf("torrent"), network = "mobile"), RuleParser.parse("لا تنزل تورنت على بيانات الجوال"))
        assertEquals(RuleParser.Rule("ask", maxBytes = null, minBytes = 1_000_000_000), RuleParser.parse("ask me for files over 1 GB")); assertEquals(RuleParser.Rule("download", setOf("document"), maxBytes = 5_000_000, network = "wifi", only = true), RuleParser.parse("PDFs smaller than 5 MB only on Wi-Fi"))
        assertEquals("cdn.example.com", RuleParser.parse("block archives from cdn.example.com")!!.host); assertNull(RuleParser.parse("hello there")); assertNull(RuleParser.parse(""))
        val big = RuleParser.Item("video", 300_000_000, "v.example", "wifi", null)
        assertEquals(RuleParser.Effect.DEFER, RuleParser.evaluate(a, big)); assertEquals(RuleParser.Effect.ALLOW, RuleParser.evaluate(a, big.copy(window = "night"))); assertEquals(RuleParser.Effect.NOT_APPLICABLE, RuleParser.evaluate(a, big.copy(bytes = 100)))
    }
    @Test fun ruleSimulatorReplaysThirtyDaysFast() {
        val rule = RuleParser.parse("download videos larger than 200 MB only in the night bundle")!!
        val hist = (0 until 20_000).map { RuleSimulator.Past(it * 100_000L, RuleParser.Item(if (it % 2 == 0) "video" else "document", if (it % 4 == 0) 300_000_000 else 1_000_000, "h", "sim1", if (it % 8 == 0) "night" else null), 500_000) }
        val r = RuleSimulator.replay(rule, hist, 0, cheapMicroPerMb = 100_000); assertEquals(20_000, r.examined); assertEquals(2500, r.delayed); assertEquals(2500L * 300_000_000, r.bytesDelayed); assertEquals(2500L * 120_000_000, r.microSaved); assertTrue(r.millis < 10_000)
        val block = RuleSimulator.replay(RuleParser.parse("never download documents")!!, hist, 1_000_000_000); assertEquals(10_000, block.examined); assertEquals(5000, block.blocked)
    }
}
