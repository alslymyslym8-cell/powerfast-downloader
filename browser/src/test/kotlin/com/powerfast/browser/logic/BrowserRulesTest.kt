package com.powerfast.browser.logic

import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadsApi
import com.powerfast.model.ProbeResult
import com.powerfast.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class BrowserRulesTest {
    private class FakeApi : DownloadsApi {
        var refreshed: Triple<Long, String, Map<String, String>>? = null
        override suspend fun refreshLink(id: Long, newUrl: String, headers: Map<String, String>) {
            refreshed = Triple(id, newUrl, headers)
        }
        val added = ArrayList<AddRequest>()
        override val downloads: Flow<List<DownloadItem>> = flowOf(emptyList())
        override val settings: Flow<Settings> = flowOf(Settings())
        override suspend fun probe(url: String, headers: Map<String, String>) = ProbeResult(url, "f", null, null, false, null)
        override suspend fun add(request: AddRequest): Long { added.add(request); return added.size.toLong() }
        override suspend fun pause(id: Long) {}
        override suspend fun resume(id: Long) {}
        override suspend fun retry(id: Long) {}
        override suspend fun cancel(id: Long) {}
        override suspend fun delete(id: Long, deleteFile: Boolean) {}
        override suspend fun move(id: Long, toPosition: Int) {}
        override suspend fun pauseAll() {}
        override suspend fun resumeAll() {}
        override suspend fun updateSettings(transform: (Settings) -> Settings) {}
        override suspend fun openTarget(id: Long): String? = null
    }

    @Test
    fun handOffSendsRefererUaAndCookiesOnlyWithConsent() = runBlocking {
        val api = FakeApi()
        val h = DownloadHandOff(api)
        val c = DownloadCandidate("https://files.example/a.zip", "a.zip", "application/zip", 10, "https://files.example/page#x", "UA/1")
        h.add(c, cookie = "sid=1", cookieConsent = false)
        h.add(c, cookie = "sid=1", cookieConsent = true)
        assertEquals(mapOf("Referer" to "https://files.example/page", "User-Agent" to "UA/1"), api.added[0].headers)
        assertEquals("sid=1", api.added[1].headers["Cookie"])
        assertEquals("a.zip", api.added[1].fileName)
    }

    @Test
    fun recoveryKeepsTaskAndRequiresCookieConsent() = runBlocking {
        val api = FakeApi()
        val handoff = DownloadHandOff(api)
        val candidate = DownloadCandidate("https://example.org/new", "test.pdf", "application/pdf", 20, null, null)
        handoff.recover(77, candidate, "session=test", false)
        assertEquals(Triple(77L, candidate.url, emptyMap<String, String>()), api.refreshed)
        handoff.recover(77, candidate, "session=test", true)
        assertEquals("session=test", api.refreshed?.third?.get("Cookie"))
        assertTrue(api.added.isEmpty())
    }

    @Test
    fun protectedItemsAreNeverHandedOver() = runBlocking {
        val api = FakeApi()
        val h = DownloadHandOff(api)
        for (p in listOf(Protection.DRM, Protection.UNKNOWN)) {
            try {
                h.add(DownloadCandidate("https://cdn.example/a.mpd", "a.mpd", null, null, null, null, p), null, false)
                fail("protected item was accepted")
            } catch (expected: IllegalArgumentException) {
            }
        }
        assertTrue(api.added.isEmpty())
    }

    @Test
    fun headerRules() {
        assertNull(DownloadHeaders.build("http://x.example/f", "https://p.example/", null, null, false)["Referer"])
        assertFalse(DownloadHeaders.build("https://x.example/f", null, "bad\r\nX: y", "c=1\r\n", true).containsKey("User-Agent"))
        assertFalse(DownloadHeaders.build("https://x.example/f", null, null, "c=1\nX: y", true).containsKey("Cookie"))
    }

    @Test
    fun fileNames() {
        assertEquals("report 2026.pdf", FileNames.guess("https://x.example/dl?id=1", "attachment; filename=\"report 2026.pdf\"", "application/pdf"))
        assertEquals("تقرير.pdf", FileNames.guess("https://x.example/dl", "attachment; filename*=UTF-8''%D8%AA%D9%82%D8%B1%D9%8A%D8%B1.pdf", null))
        assertEquals("video.mp4", FileNames.guess("https://x.example/v/video.mp4?sig=abc", null, "video/mp4"))
        assertEquals("file.zip", FileNames.guess("https://x.example/get/file", null, "application/zip"))
        assertEquals("download", FileNames.guess("https://x.example/", null, null))
        assertEquals("_.._etc_passwd", FileNames.sanitize("/../etc/passwd"))
        assertFalse(FileNames.sanitize("evil‮gpj.exe").contains('‮'))
        assertEquals("1.5 MB", FileNames.formatBytes(1572864))
    }

    @Test
    fun popupDecisions() {
        assertEquals(PopupDecision.BLOCK, PopupPolicy.decide(false, true, null, NewWindowAction.NEW_TAB))
        assertEquals(PopupDecision.NEW_TAB, PopupPolicy.decide(true, true, null, NewWindowAction.NEW_TAB))
        assertEquals(PopupDecision.ASK, PopupPolicy.decide(true, true, null, NewWindowAction.ASK))
        assertEquals(PopupDecision.BACKGROUND_TAB, PopupPolicy.decide(false, false, null, NewWindowAction.BACKGROUND_TAB))
        assertEquals(PopupDecision.SAME_TAB, PopupPolicy.decide(false, true, true, NewWindowAction.SAME_TAB))
        assertEquals(PopupDecision.BLOCK, PopupPolicy.decide(false, false, false, NewWindowAction.NEW_TAB))
    }

    @Test
    fun userAgents() {
        val def = "Mozilla/5.0 (Linux; Android 15; Pixel 8 Build/AP3A; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/131.0.6778.39 Mobile Safari/537.36"
        val d = UserAgents.desktop(def)
        assertTrue(d.contains("Chrome/131.0.0.0"))
        assertFalse(d.contains("Mobile"))
        assertFalse(d.contains("Android"))
        assertNull(UserAgents.effective(UserAgentMode.DEFAULT, null, false, def))
        assertEquals("Custom/1", UserAgents.effective(UserAgentMode.CUSTOM, "Custom/1", false, def))
        assertEquals(d, UserAgents.effective(UserAgentMode.CUSTOM, "Custom/1", true, def))
        assertNull(UserAgents.effective(UserAgentMode.CUSTOM, "a\nb", false, def))
        assertTrue(WebDarkMode.SYSTEM.darken(true))
        assertFalse(WebDarkMode.SYSTEM.darken(false))
        assertTrue(WebDarkMode.ON.darken(false))
    }

    @Test
    fun bookmarksRoundTrip() {
        val tree = listOf(
            BookmarkNode("محاضرات", null, listOf(
                BookmarkNode("المحاضرة ١٢", "https://lectures.example.edu/12", addDateSeconds = 1700000000),
                BookmarkNode("Sub & <folder>", null, listOf(BookmarkNode("Q \"quoted\"", "https://q.example/?a=1&b=2"))),
            )),
            BookmarkNode("Top", "http://top.example/"),
        )
        val html = BookmarkHtml.export(tree)
        val back = BookmarkHtml.import(html)
        assertEquals(tree, back)
        assertEquals(3, back.sumOf { it.count() })
    }

    @Test
    fun bookmarkImportSkipsScriptsAndAcceptsOtherBrowsersFiles() {
        val chrome = """
            <!DOCTYPE NETSCAPE-Bookmark-file-1>
            <DL><p>
                <DT><H3 ADD_DATE="1" PERSONAL_TOOLBAR_FOLDER="true">Bookmarks bar</H3>
                <DL><p>
                    <DT><A HREF="https://a.example/" ADD_DATE="2" ICON="data:image/png;base64,AA">A &amp; B</A>
                    <DT><A HREF="javascript:alert(1)">bookmarklet</A>
                </DL><p>
                <DT><A HREF="https://b.example/">B</A>
            </DL><p>
        """.trimIndent()
        val r = BookmarkHtml.import(chrome)
        assertEquals(2, r.size)
        assertEquals("Bookmarks bar", r[0].title)
        assertEquals(listOf(BookmarkNode("A & B", "https://a.example/", addDateSeconds = 2)), r[0].children)
        assertEquals("https://b.example/", r[1].url)
    }
}
