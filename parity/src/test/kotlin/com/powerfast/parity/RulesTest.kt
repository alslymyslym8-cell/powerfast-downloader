package com.powerfast.parity

import com.powerfast.parity.adblock.*
import com.powerfast.parity.browser.*
import com.powerfast.parity.notify.*
import com.powerfast.parity.schedule.*
import com.powerfast.parity.stats.*
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class RulesTest {
    @Test fun notificationDecisions() {
        val p = NotifyPrefs(hideProgressWhenScreenOff = true, sounds = mapOf(NotifyEvent.COMPLETED to "content://s/1"))
        assertEquals(NotifyRules.Decision(true, true, true, "content://s/1"), NotifyRules.decide(p, NotifyEvent.COMPLETED))
        assertFalse(NotifyRules.decide(p, NotifyEvent.PROGRESS, screenOn = false).show)
        assertFalse(NotifyRules.decide(p, NotifyEvent.PROGRESS).sound)
        assertFalse(NotifyRules.decide(p, NotifyEvent.PENDING).show)
        val quiet = p.copy(enabled = emptySet(), style = NotifyStyle.SOUND_ONLY)
        assertFalse(NotifyRules.decide(quiet, NotifyEvent.COMPLETED).show)
        assertTrue(NotifyRules.decide(quiet, NotifyEvent.ACTION_REQUIRED).show)
        assertFalse(NotifyRules.decide(p.copy(style = NotifyStyle.VISUAL_ONLY), NotifyEvent.FAILED).sound)
        assertFalse(NotifyRules.shouldUpdate(p.copy(updateIntervalMillis = 3000), 0, 2000, false)); assertTrue(NotifyRules.shouldUpdate(p, 0, 10, true))
        assertEquals(TapAction.OPEN_DETAILS, NotifyRules.tapTarget(p.copy(tapAction = TapAction.OPEN_FILE), false))
        assertEquals(p, NotifyPrefs.decode(p.encode())); assertEquals(NotifyPrefs(), NotifyPrefs.decode(null))
        assertEquals(1, NotifyRules.searchSounds(listOf("Soft Chime" to "1", "Bell" to "2"), "chime soft").size)
        assertEquals(LargeFileAlert.Advice.LARGE_ON_MOBILE, LargeFileAlert.advise(600, null, true, 500, null))
        assertEquals(LargeFileAlert.Advice.NOT_ENOUGH_SPACE, LargeFileAlert.advise(600, null, false, null, 100))
        assertEquals(LargeFileAlert.Advice.LARGE_FILE, LargeFileAlert.advise(600, 500, false, null, null))
        assertEquals(LargeFileAlert.Advice.NONE, LargeFileAlert.advise(null, 1, true, 1, 1))
    }

    @Test fun weeklyScheduler() {
        val zone = ZoneId.of("Asia/Riyadh")
        fun at(d: Int, h: Int, m: Int) = ZonedDateTime.of(2026, 11, d, h, m, 0, 0, zone).toInstant().toEpochMilli() // 2026-11-25 is a Wednesday
        val start = ScheduleRule("s", true, setOf(DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY), LocalTime.of(1, 0), ScheduledAction.START, wifiOnly = true)
        val stop = ScheduleRule("p", true, setOf(DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY), LocalTime.of(7, 0), ScheduledAction.STOP)
        assertEquals(at(25, 1, 0), start.nextFire(at(24, 23, 0), zone)); assertEquals(at(27, 1, 0), start.nextFire(at(25, 1, 0), zone))
        assertNull(start.copy(enabled = false).nextFire(0, zone)); assertNull(start.copy(days = emptySet()).nextFire(0, zone))
        val s = Scheduler(listOf(start, stop))
        assertEquals("p", s.next(at(25, 2, 0), zone)!!.rule.id)
        assertEquals(listOf("s", "p", "s"), s.firedBetween(at(24, 0, 0), at(27, 2, 0), zone).map { it.rule.id })
        assertEquals(mapOf<String?, ScheduledAction>(null to ScheduledAction.START), s.effective(at(24, 0, 0), at(25, 3, 0), zone, onUnmetered = true))
        assertTrue(s.effective(at(24, 0, 0), at(25, 3, 0), zone, onUnmetered = false).isEmpty())
        assertNull(Scheduler(listOf(start), autoSchedulingDisabled = true).next(0, zone))
        assertEquals(s.rules, Scheduler.decode(s.encode()).rules)
        assertNull(AfterCompletion.plan(AfterAction.CLOSE_APP, 1, 0, true)); assertEquals(15, AfterCompletion.plan(AfterAction.CLOSE_APP, 0, 0, true)!!.warnSeconds)
        assertFalse(ExitRules.shouldExit(ExitRules.BackAction.PRESS_AGAIN_TO_EXIT, null, 1000)); assertTrue(ExitRules.shouldExit(ExitRules.BackAction.PRESS_AGAIN_TO_EXIT, 1000, 2500))
        assertFalse(ExitRules.shouldExit(ExitRules.BackAction.PRESS_AGAIN_TO_EXIT, 1000, 9000))
        assertEquals(listOf("b"), ExitRules.notResumable(listOf(ExitRules.Running("a", true, 5), ExitRules.Running("b", false, 5), ExitRules.Running("c", false, 0))))
    }

    @Test fun statisticsCommitCardThermal() {
        val day = 86_400_000L
        var s = TransferStats().record(10 * day, downloaded = 1000, completed = 1, activeSeconds = 10).record(10 * day + 5, downloaded = 500, wasted = 500, failed = 1).record(3 * day, downloaded = 7)
        assertEquals(2, s.days.size)
        val w = s.summary(7, 10 * day)
        assertEquals(1500, w.downloadedBytes); assertEquals(0.25, w.wasteRatio, 1e-9); assertEquals(0.5, w.successRatio, 1e-9); assertEquals(150, w.averageBytesPerSecond)
        assertEquals(1507, s.summary(null, 10 * day).downloadedBytes)
        assertEquals(listOf(0L, 0L, 1500L), s.series(3, 10 * day).map { it.downloadedBytes })
        s = TransferStats.decode(s.encode()); assertEquals(1507, s.summary(null, 10 * day).downloadedBytes)
        assertEquals(listOf(0f, 0.5f, 1f), TransferStats.normalise(listOf(0, 5, 10)))
        val card = CommitCard.build(1000, 10, onMetered = false, resumable = false, freeBytes = 5000, linkExpiresInSeconds = 50)
        assertEquals(100L, card.etaSeconds); assertEquals(CommitCard.Risk.HIGH, card.risk); assertEquals(0, card.meteredCostBytes)
        assertEquals(CommitCard.Risk.LOW, CommitCard.build(1000, 10, false, true, 5000, null).risk)
        assertEquals(ThermalBackoff.Limits(1, 4, false), ThermalBackoff.limits(2, 3, 8)); assertTrue(ThermalBackoff.limits(4, 3, 8).pause)
    }

    @Test fun tabListOperations() {
        var t = TabList(listOf(TabInfo("1", "https://a/", "A"), TabInfo("2", "https://b/", "B", frozen = true), TabInfo("3", "https://c/", "C", incognito = true), TabInfo("4", "about:blank", "")))
        assertEquals(listOf("2", "1", "3", "4"), t.reorder(0, 1).tabs.map { it.id })
        assertEquals(listOf("1", "2", "n", "3", "4"), t.clone("2", "n").tabs.map { it.id }); assertFalse(t.clone("2", "n").tabs[2].frozen)
        assertEquals(setOf("2", "3", "4"), t.range("4", "2"))
        assertEquals(listOf("https://a/", "https://b/"), t.bookmarkable().map { it.url })
        t = t.closeAll()
        assertEquals(listOf("2"), t.tabs.map { it.id }); assertEquals(listOf("https://a/"), t.closed.map { it.url }) // private and blank tabs are not remembered
        val (t2, back) = t.reopen("r"); assertEquals("https://a/", back!!.url); assertEquals(listOf("2", "r"), t2.tabs.map { it.id }); assertNull(t2.reopen("z").second)
        assertTrue(t.close(setOf("2"), force = true).tabs.isEmpty())
    }

    @Test fun pasteAndGoHeadersAndExternalLinks() {
        assertEquals(PasteAndGo.Target.Url("https://e.com/a"), PasteAndGo.target("\n https://e.com/a \nmore"))
        assertEquals(PasteAndGo.Target.Url("https://example.com/x"), PasteAndGo.target("example.com/x"))
        assertEquals(PasteAndGo.Target.Search("javascript:alert(1)"), PasteAndGo.target("javascript:alert(1)"))
        assertEquals(PasteAndGo.Target.Search("two words"), PasteAndGo.target("two words")); assertNull(PasteAndGo.target("  "))
        assertEquals(mapOf("DNT" to "1", "Sec-GPC" to "1", "Save-Data" to "on"), PrivacyHeaders(true, true).headers()); assertTrue(PrivacyHeaders().headers().isEmpty())
        assertEquals(ExternalLinks.Decision.ASK, ExternalLinks.decide("intent://x#Intent;end", false)); assertEquals(ExternalLinks.Decision.BLOCK, ExternalLinks.decide("file:///x", false))
        assertEquals(ExternalLinks.Decision.HANDLE_INTERNALLY, ExternalLinks.decide("magnet:?xt=urn:btih:1", false)); assertEquals(ExternalLinks.Decision.OPEN_IN_BROWSER, ExternalLinks.decide("https://e.com", true))
        assertEquals(QrContent.Result.Links(listOf("https://e.com/a")), QrContent.parse(" https://e.com/a "))
        assertEquals(QrContent.Result.Links(listOf("https://e.com/b")), QrContent.parse("powerfast://add?url=https%3A%2F%2Fe.com%2Fb"))
        assertEquals(QrContent.Result.Text("WIFI:S:x;;"), QrContent.parse("WIFI:S:x;;")); assertEquals(QrContent.Result.Empty, QrContent.parse(null))
    }

    @Test fun capturedListFiltersAndAutoClear() {
        fun c(n: String, kind: String = "video", size: Long? = null, dur: Long? = null, h: Int? = null, lang: String? = null, at: Long = 0, audio: Boolean? = null, exp: Boolean = false) =
            CapturedView("https://e.com/$n", n, kind, null, size, dur, h, lang, "Page $n", at, audio, exp)
        val l = listOf(c("a.mp4", size = 100, dur = 5, h = 360), c("b.mp4", size = 5000, dur = 600, h = 1080, lang = "ar-SA"), c("c.m3u8", lang = "en", audio = false, exp = true), c("d.mp3", kind = "audio"))
        assertEquals(listOf("b.mp4", "c.m3u8", "d.mp3"), CapturedFilter(minBytes = 1000).apply(l).map { it.name }) // unknown sizes stay
        assertEquals(listOf("b.mp4", "c.m3u8", "d.mp3"), CapturedFilter(minDurationSeconds = 60, minHeight = 720).apply(l).map { it.name })
        assertEquals(listOf("a.mp4", "b.mp4", "d.mp3"), CapturedFilter(languages = setOf("ar")).apply(l).map { it.name })
        assertEquals(listOf("a.mp4", "b.mp4", "d.mp3"), CapturedFilter(hideExperimental = true, hideNoAudio = true).apply(l).map { it.name })
        assertEquals(listOf("d.mp3"), CapturedFilter(nameRegex = """\.mp3$""").apply(l).map { it.name }); assertEquals(listOf("d.mp3"), CapturedFilter(kinds = setOf("audio")).apply(l).map { it.name })
        val now = 5 * 86_400_000L
        val timed = listOf(c("new", at = now - 10), c("old", at = now - 2 * 3_600_000L))
        assertEquals(listOf("new"), CapturedList.retain(timed, CapturedList.AutoClear.AFTER_1_HOUR, "tick", now).map { it.name })
        assertTrue(CapturedList.retain(timed, CapturedList.AutoClear.ON_PAGE_CHANGE, "page", now).isEmpty()); assertEquals(2, CapturedList.retain(timed, CapturedList.AutoClear.ON_EXIT, "page", now).size)
        assertEquals("https://e.com/new\nhttps://e.com/old", CapturedList.shareText(timed))
        assertTrue(CustomSnifferTypes(listOf(".XYZ", "bad ext!"), listOf("application/x-custom*")).let { it.matches("https://e.com/a.xyz", null) && it.matches("https://e.com/a", "application/x-custom-1") && !it.matches("https://e.com/a.zip", "text/html") })
    }

    @Test fun userScriptsBookmarkletsCertsReader() {
        val src = "// ==UserScript==\n// @name  Demo\n// @version 1.10\n// @match *://*.example.com/watch*\n// @exclude *://ads.example.com/*\n// @grant GM_xmlhttpRequest\n// @grant none\n// @updateURL http://insecure/x.js\n// ==/UserScript==\nconsole.log(1)"
        val s = UserScripts.parse(src)!!
        assertEquals("Demo", s.name); assertEquals(listOf("GM_xmlhttpRequest"), s.grants); assertNull(s.updateUrl)
        assertTrue(s.runsOn("https://www.example.com/watch?v=1")); assertTrue(s.runsOn("http://example.com/watch")); assertFalse(s.runsOn("https://ads.example.com/watch")); assertFalse(s.runsOn("https://example.org/watch"))
        assertFalse(s.copy(enabled = false).runsOn("https://www.example.com/watch")); assertNull(UserScripts.parse("alert(1)")); assertNull(UserScripts.parse("// ==UserScript==\n// @name x\n// ==/UserScript=="))
        assertTrue(UserScripts.isNewer("1.10", "1.9")); assertFalse(UserScripts.isNewer("1.9", "1.9"))
        assertEquals("alert('a b')", Bookmarklets.script("javascript:alert('a%20b')")); assertNull(Bookmarklets.script("https://e.com"))
        val fp = CertExceptions.fingerprint(byteArrayOf(1, 2, 3))
        var c = CertExceptions().accept("Self.Example", fp, 5, "self-signed")
        assertTrue(c.isAccepted("self.example", CertExceptions.pretty(fp))); assertFalse(c.isAccepted("self.example", CertExceptions.fingerprint(byteArrayOf(9)))); assertFalse(c.isAccepted("other.example", fp))
        c = CertExceptions.decode(c.encode()); assertTrue(c.isAccepted("self.example", fp)); assertFalse(c.remove("self.example").isAccepted("self.example", fp))
        assertTrue(CertExceptions().accept("h", "abc", 0, "").entries.isEmpty())
        val a = Reader.extract("<html><head><title>T</title><script>var x='<p>no</p>'</script></head><body><nav><p>menu menu menu</p></nav><article><h1>Head &amp; line</h1><p>" + "First paragraph. ".repeat(10) + "</p><p>" + "Second one. ".repeat(10) + "</p></article><footer><p>foot</p></footer></body></html>")
        assertEquals("Head & line", a.title); assertEquals(2, a.paragraphs.size); assertFalse(a.text.contains("menu")); assertFalse(a.text.contains("no"))
        val chunks = Reader.speechChunks("One. Two! Three? " + "x".repeat(50), 20); assertTrue(chunks.all { it.length <= 20 }); assertEquals("One. Two! Three?", chunks[0])
    }

    @Test fun adblockNetworkFilters() {
        val e = FilterEngine.build(listOf("""
            ! comment
            [Adblock Plus 2.0]
            ||ads.example.com^
            ||tracker.example^${'$'}third-party
            /banner/*/img^
            @@||ads.example.com/allowed/${'$'}script
            |https://exact.example/a.js|
            ||cdn.example^${'$'}image,domain=news.example|~sport.news.example
            ||media.example^${'$'}~image
            ||redir.example^${'$'}redirect=noop.js
            /ad[0-9]+\.js/
            ||imp.example^${'$'}important
            @@||imp.example^
        """.trimIndent()), disabledSites = setOf("trusted.example"))
        assertEquals(1, e.unsupportedCount)
        assertTrue(e.shouldBlock("https://ads.example.com/x.js", "site.example", ResourceType.SCRIPT)); assertTrue(e.shouldBlock("http://sub.ads.example.com/", "site.example"))
        assertFalse(e.shouldBlock("https://notads.example.com/x", "site.example")); assertFalse(e.shouldBlock("https://ads.example.com.evil.test/x", "site.example"))
        assertFalse(e.shouldBlock("https://ads.example.com/allowed/a.js", "site.example", ResourceType.SCRIPT)); assertTrue(e.shouldBlock("https://ads.example.com/allowed/a.png", "site.example", ResourceType.IMAGE))
        assertTrue(e.shouldBlock("https://tracker.example/t", "site.test")); assertFalse(e.shouldBlock("https://tracker.example/t", "www.tracker.example"))
        assertTrue(e.shouldBlock("https://x.test/banner/1/img?x", "x.test")); assertFalse(e.shouldBlock("https://x.test/banner/1/imgs", "x.test"))
        assertTrue(e.shouldBlock("https://exact.example/a.js", "x.test")); assertFalse(e.shouldBlock("https://exact.example/a.js?v=2", "x.test"))
        assertTrue(e.shouldBlock("https://cdn.example/a.png", "www.news.example", ResourceType.IMAGE)); assertFalse(e.shouldBlock("https://cdn.example/a.png", "sport.news.example", ResourceType.IMAGE))
        assertFalse(e.shouldBlock("https://cdn.example/a.png", "other.example", ResourceType.IMAGE)); assertFalse(e.shouldBlock("https://cdn.example/a.js", "news.example", ResourceType.SCRIPT))
        assertFalse(e.shouldBlock("https://media.example/a.png", "x.test", ResourceType.IMAGE)); assertTrue(e.shouldBlock("https://media.example/a.mp4", "x.test", ResourceType.MEDIA))
        assertTrue(e.shouldBlock("https://x.test/AD12.js", "x.test", ResourceType.SCRIPT)); assertTrue(e.shouldBlock("https://imp.example/x", "x.test"))
        assertFalse(e.shouldBlock("https://ads.example.com/", null, ResourceType.DOCUMENT)) // never blocks the page itself
        assertFalse(e.shouldBlock("https://ads.example.com/x.js", "www.trusted.example", ResourceType.SCRIPT)) // per-site disable
        assertEquals("@@||ads.example.com/allowed/\$script", e.check(Request("https://ads.example.com/allowed/a.js", "s.example", ResourceType.SCRIPT)).exceptionFilter)
    }

    @Test fun adblockCosmeticsAndTools() {
        val e = FilterEngine.build(listOf("##.ad-banner\nexample.com,~shop.example.com##.promo\nexample.com#@#.ad-banner\nexample.com#?#div:has-text(Ad)\nexample.com##+js(nowebrtc)\n##div[data-ad=\"1\"]"))
        assertEquals(listOf(".promo", "div[data-ad=\"1\"]"), e.selectorsFor("www.example.com")); assertEquals(listOf("div[data-ad=\"1\"]"), e.selectorsFor("shop.example.com"))
        assertFalse(".promo" in e.selectorsFor("shop.example.com")); assertEquals(2, e.unsupportedCount)
        assertEquals(".ad-banner,div[data-ad=\"1\"]{display:none!important}", e.hidingCss("other.test"))
        assertEquals(FilterTools.Subscription("My list", "https://lists.example/a.txt"), FilterTools.subscribeLink("abp:subscribe?location=https%3A%2F%2Flists.example%2Fa.txt&title=My%20list"))
        assertNull(FilterTools.subscribeLink("abp:subscribe?location=http%3A%2F%2Flists.example%2Fa.txt")); assertNull(FilterTools.subscribeLink("https://e.com/?location=https://x/y"))
        assertEquals("||ads.example^", FilterTools.blockFilter(FilterTools.BlockKind.DOMAIN, "https://ads.example/x?y", "p.example"))
        val img = FilterTools.blockFilter(FilterTools.BlockKind.IMAGE, "https://i.example/a.png", "p.example")!!
        assertTrue(FilterEngine.build(emptyList(), listOf(img)).shouldBlock("https://i.example/a.png", "p.example", ResourceType.IMAGE))
        assertEquals("p.example###sidebar-ad", FilterTools.hideFilter("p.example", "DIV", "sidebar-ad", emptyList())); assertEquals("p.example##div.a.b", FilterTools.hideFilter("p.example", "div", "1bad", listOf("a", "b", "x y")))
        assertNull(FilterTools.hideFilter("p.example", "body", "x", emptyList())); assertNull(FilterTools.hideFilter("p.example", "div", null, listOf("{}")))
        assertNull(FilterTools.validate("||ok.example^")); assertNotNull(FilterTools.validate("||x.example^\$redirect=a"))
    }
}
