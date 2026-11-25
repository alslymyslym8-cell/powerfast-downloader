package com.powerfast.browser.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for BUG-BROWSER-0.3.0 (docs/bugs/BROWSER_MEDIA_0.3.0.md). */
class BrowserMedia030BugTest {
    private val page = "https://site.example/watch"

    // ---- #2 element sources without a media extension ----

    @Test
    fun videoElementSourceWithoutExtensionIsVideo() {
        val r = ScriptReports.parse("""{"t":"el","u":"https://cdn.example/stream?id=42&sig=abc","mime":"","tag":"video"}""")!!
        assertEquals("video", r.tag)
        assertEquals(MediaKind.NONE, MediaClassifier.classify(r.url, r.mime)) // the old path dropped it
        assertEquals(MediaKind.VIDEO, r.kind())
        val s = SnifferStore()
        assertTrue(s.add(r.url, null, page, "", DetectionMethod.MEDIA_ELEMENT, 1, forceKind = r.kind()))
        assertEquals(1, s.badgeCount())
        assertTrue(s.snapshot().single().downloadable)
    }

    @Test
    fun audioElementAndMetaReportsKeepTheirKind() {
        assertEquals(MediaKind.AUDIO, ScriptReports.parse("""{"t":"el","u":"https://a.example/play/77","tag":"audio"}""")!!.kind())
        assertEquals(MediaKind.VIDEO, ScriptReports.parse("""{"t":"meta","u":"https://a.example/v/9","w":1280,"h":720,"d":12.5,"tag":"video"}""")!!.kind())
    }

    @Test
    fun elementKindNeverOverridesManifestsOrNonElementReports() {
        assertEquals(MediaKind.HLS, ScriptReports.parse("""{"t":"el","u":"https://a.example/x/master.m3u8","tag":"video"}""")!!.kind())
        assertEquals(MediaKind.NONE, ScriptReports.parse("""{"t":"net","u":"https://a.example/api/thing","tag":"video"}""")!!.kind())
        // An unknown tag value is ignored.
        assertNull(ScriptReports.parse("""{"t":"el","u":"https://a.example/x","tag":"iframe"}""")!!.tag)
    }

    @Test
    fun manifestFoundOnlyByResponseContentTypeIsHls() {
        val r = ScriptReports.parse("""{"t":"net","u":"https://api.example/playlist?id=5","mime":"application/vnd.apple.mpegurl"}""")!!
        assertEquals(MediaKind.HLS, r.kind())
        val d = ScriptReports.parse("""{"t":"net","u":"https://api.example/manifest/5","mime":"application/dash+xml; charset=utf-8"}""")!!
        assertEquals(MediaKind.DASH, d.kind())
    }

    @Test
    fun drmPageStillRefusesElementMedia() {
        val s = SnifferStore()
        s.markEme("com.widevine.alpha", 5)
        s.add("https://cdn.example/stream?id=1", null, page, "", DetectionMethod.MEDIA_ELEMENT, 6, forceKind = MediaKind.VIDEO)
        assertFalse(s.snapshot().single().downloadable)
        assertEquals(1, s.badgeCount())
    }

    // ---- #3 navigation race ----

    @Test
    fun mediaReportedBeforeOnPageStartedSurvivesTheReset() {
        val s = SnifferStore()
        s.add("https://old.example/old.mp4", null, "https://old.example/", "", DetectionMethod.NETWORK_REQUEST, 100)
        // Main-frame request of the new page at 200; its video request at 250; onPageStarted (late) at 300.
        s.add("https://new.example/new.mp4", null, "https://new.example/", "", DetectionMethod.NETWORK_REQUEST, 250)
        val start = NavigationStart.resetPoint(NavigationStart("https://new.example/", 200), "https://new.example/", 300)
        assertEquals(200, start)
        s.resetForNavigation(start)
        assertEquals(listOf("https://new.example/new.mp4"), s.snapshot().map { it.url })
    }

    @Test
    fun emeOfTheNewPageIsKeptAndOldEmeIsDropped() {
        val s = SnifferStore()
        s.markEme("com.widevine.alpha", 100)
        s.resetForNavigation(200)
        assertFalse(s.pageUsesEme)
        s.markEme("com.widevine.alpha", 250)
        s.resetForNavigation(200)
        assertTrue(s.pageUsesEme)
        s.add("https://new.example/v.mp4", null, page, "", DetectionMethod.NETWORK_REQUEST, 260)
        assertFalse(s.snapshot().single().downloadable)
    }

    @Test
    fun resetPointFallsBackToNowWhenTheRequestDoesNotMatch() {
        assertEquals(300, NavigationStart.resetPoint(null, "https://a.example/", 300))
        assertEquals(300, NavigationStart.resetPoint(NavigationStart("https://other.example/", 200), "https://a.example/", 300))
        assertEquals(300, NavigationStart.resetPoint(NavigationStart("https://a.example/", 400), "https://a.example/", 300))
        assertEquals(100_000, NavigationStart.resetPoint(NavigationStart("https://a.example/", 1), "https://a.example/", 100_000))
        assertEquals(200, NavigationStart.resetPoint(NavigationStart("https://a.example/#x", 200), "https://a.example/", 300))
    }

    @Test
    fun resetKeepsGroupingOfKeptChildren() {
        val s = SnifferStore()
        val master = "https://cdn.example/v/master.m3u8"
        s.add(master, null, page, "", DetectionMethod.NETWORK_REQUEST, 250)
        s.attachManifest(master, ManifestInspector.inspectHls("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1,RESOLUTION=640x360\n360/i.m3u8\n")!!)
        s.add("https://cdn.example/v/360/i.m3u8", null, page, "", DetectionMethod.NETWORK_REQUEST, 260)
        s.resetForNavigation(200)
        assertEquals(1, s.badgeCount())
        assertEquals(1, s.children(master).size)
    }

    // ---- #5 long press script hit test ----

    @Test
    fun longPressScriptResultIsParsed() {
        val raw = "\"{\\\"i\\\":\\\"https://img.example/a.jpg\\\",\\\"l\\\":\\\"https://site.example/post\\\",\\\"m\\\":null}\""
        val hit = LongPressScript.parse(raw, page)!!
        assertEquals("https://img.example/a.jpg", hit.imageUrl)
        assertEquals("https://site.example/post", hit.linkUrl)
        assertNull(hit.mediaUrl)
        assertEquals(page, hit.pageUrl)
    }

    @Test
    fun longPressOnVideoGivesMediaUrl() {
        val hit = LongPressScript.parse("\"{\\\"i\\\":null,\\\"l\\\":null,\\\"m\\\":\\\"https://cdn.example/v.mp4\\\"}\"", page)!!
        assertEquals("https://cdn.example/v.mp4", hit.mediaUrl)
        val blob = LongPressScript.parse("\"{\\\"i\\\":null,\\\"l\\\":null,\\\"m\\\":\\\"blob:https://site.example/1\\\"}\"", page)!!
        assertEquals("blob:https://site.example/1", blob.mediaUrl)
    }

    @Test
    fun longPressScriptRejectsNothingAndUnsafeSchemes() {
        assertNull(LongPressScript.parse("null", page))
        assertNull(LongPressScript.parse(null, page))
        assertNull(LongPressScript.parse("\"{\\\"i\\\":null,\\\"l\\\":null,\\\"m\\\":null}\"", page))
        assertNull(LongPressScript.parse("\"{\\\"i\\\":\\\"javascript:alert(1)\\\",\\\"l\\\":\\\"file:///etc/hosts\\\",\\\"m\\\":\\\"content://x\\\"}\"", page))
    }

    @Test
    fun longPressScriptEmbedsTheTouchPoint() {
        val js = LongPressScript.script(540f, 1200f)
        assertTrue(js.endsWith("(540.0,1200.0)"))
        assertTrue(LongPressScript.script(Float.NaN, -3f).endsWith("(0.0,0.0)"))
    }

    // ---- debug seam ----

    @Test
    fun dumpIsJsonWithRedactedUrls() {
        val s = SnifferStore()
        s.add("https://cdn.example/v.mp4?token=secret123", null, page, "", DetectionMethod.NETWORK_REQUEST, 1)
        val json = MediaDump.json(page, true, true, s.badgeCount(), s.snapshot(), false, false,
            com.powerfast.browser.engine.HitInfo(null, "https://img.example/a.jpg", page))
        assertTrue(json, json.contains("\"badge\":1"))
        assertTrue(json, json.contains("\"kind\":\"VIDEO\""))
        assertTrue(json, json.contains("\"downloadable\":true"))
        assertTrue(json, json.contains("\"image\":\"https://img.example/a.jpg\""))
        assertFalse(json, json.contains("secret123"))
        assertNotNull(json)
        assertEquals("\"a\\\"b\\\\c\\n\"", MediaDump.str("a\"b\\c\n"))
    }
}

/** BUG-BROWSER-0.3.0 #8: only reports of our injected sniffer (per-tab token) are accepted. */
class ScriptAuthTest {
    private val token = ScriptAuth.newToken()

    @Test
    fun tokenIsRandomHex() {
        assertTrue(Regex("[0-9a-f]{32}").matches(token))
        assertFalse(token == ScriptAuth.newToken())
    }

    @Test
    fun onlyTheRightTokenIsAccepted() {
        assertTrue(ScriptAuth.isAuthentic("""{"t":"net","u":"https://a.example/x.mp4","k":"$token"}""", token))
        assertFalse(ScriptAuth.isAuthentic("""{"t":"net","u":"https://evil.example/x.mp4"}""", token))
        assertFalse(ScriptAuth.isAuthentic("""{"t":"net","u":"https://evil.example/x.mp4","k":"${ScriptAuth.newToken()}"}""", token))
        assertFalse(ScriptAuth.isAuthentic("""{"t":"net","k":"$token","k":"$token"}""", token)) // no smuggling of a second key
        assertFalse(ScriptAuth.isAuthentic(null, token))
        assertFalse(ScriptAuth.isAuthentic("""{"k":"$token","u":"${"a".repeat(9000)}"}""", token))
    }

    @Test
    fun placeholderIsReplaced() {
        assertEquals("var TOKEN = '$token';", ScriptAuth.scriptWithToken("var TOKEN = '${ScriptAuth.PLACEHOLDER}';", token))
    }
}
