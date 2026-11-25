package com.powerfast.core.r1ab

import com.powerfast.core.engine.DailyWindow
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class R1abRulesTest {
    private val zone = ZoneId.of("Asia/Aden")
    private fun at(y: Int, m: Int, d: Int, h: Int, min: Int): Long = LocalDateTime.of(y, m, d, h, min).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun mobileCapAppliesOnlyOnMobileData() {
        assertEquals(1, ParallelCap.effective(3, 1, onMobileData = true))
        assertEquals(3, ParallelCap.effective(3, 1, onMobileData = false))
        assertEquals(3, ParallelCap.effective(3, 0, onMobileData = true))
        assertEquals(3, ParallelCap.effective(3, 9, onMobileData = true))
    }

    @Test
    fun forcedDownloadsUseExtraSlotsAndDoNotCount() {
        assertEquals(listOf(7L, 8L), ForceSlots.select(listOf(7, 8, 9), forcedRunning = 0, extraSlots = 2))
        assertEquals(listOf(7L), ForceSlots.select(listOf(7, 8, 9), forcedRunning = 1, extraSlots = 2))
        assertEquals(emptyList<Long>(), ForceSlots.select(listOf(7), forcedRunning = 2, extraSlots = 2))
        assertEquals(2, ForceSlots.countedRunning(listOf(1L, 2L, 3L), setOf(3L)))
    }

    @Test
    fun retryCountIsExact() {
        assertTrue(RetryCount.exhausted(0, 1))          // 0 = no retries: the first failure fails
        assertFalse(RetryCount.exhausted(3, 3))         // third failure → third retry still allowed
        assertTrue(RetryCount.exhausted(3, 4))          // exactly 3 retries were made
        assertFalse(RetryCount.exhausted(-1, 1000))     // no count limit
    }

    @Test
    fun fat32RefusesFourGigabytes() {
        val mounts = """
            /dev/block/dm-5 /data f2fs rw 0 0
            /dev/fuse /storage/emulated fuse rw 0 0
            /dev/block/vold/public:179,1 /mnt/media_rw/1A2B-3C4D vfat rw 0 0
            /dev/fuse /storage/1A2B-3C4D fuse rw 0 0
        """.trimIndent()
        assertEquals("vfat", Fat32.fsTypeFor("/mnt/media_rw/1A2B-3C4D/Download", mounts))
        assertEquals("f2fs", Fat32.fsTypeFor("/data/media/0", mounts))
        assertEquals(null, Fat32.fsTypeFor("/nowhere", mounts))
        assertTrue(Fat32.refuses(4L shl 30, "vfat"))
        assertFalse(Fat32.refuses((4L shl 30) - 1, "vfat"))
        assertFalse(Fat32.refuses(5L shl 30, "f2fs"))
        assertFalse(Fat32.refuses(null, "vfat"))
    }

    @Test
    fun sizeRulesOnMobileData() {
        val mb = 1L shl 20
        assertEquals(MobileSizeRule.Decision.START, MobileSizeRule.decide(500 * mb, false, 100 * mb, 50 * mb))
        assertEquals(MobileSizeRule.Decision.REFUSE, MobileSizeRule.decide(500 * mb, true, 100 * mb, 50 * mb))
        assertEquals(MobileSizeRule.Decision.WAIT_FOR_WIFI, MobileSizeRule.decide(80 * mb, true, 100 * mb, 50 * mb))
        assertEquals(MobileSizeRule.Decision.START, MobileSizeRule.decide(10 * mb, true, 100 * mb, 50 * mb))
        assertEquals(MobileSizeRule.Decision.START, MobileSizeRule.decide(null, true, 100 * mb, 50 * mb))
        assertEquals(MobileSizeRule.Decision.START, MobileSizeRule.decide(500 * mb, true, 0, 0))
    }

    @Test
    fun weeklyWindowOverASimulatedWeek() {
        // 2026-11-23 is a Monday. Window 23:00–06:00 on Monday and Thursday.
        val w = DailyWindow.parse("23:00-06:00")!!
        val days = setOf(1, 4)
        assertFalse(WeeklyWindow.isOpen(w, days, at(2026, 11, 23, 22, 59), zone))
        assertTrue(WeeklyWindow.isOpen(w, days, at(2026, 11, 23, 23, 0), zone))
        assertTrue(WeeklyWindow.isOpen(w, days, at(2026, 11, 24, 5, 59), zone))   // Tuesday morning belongs to Monday's window
        assertFalse(WeeklyWindow.isOpen(w, days, at(2026, 11, 24, 6, 0), zone))
        assertFalse(WeeklyWindow.isOpen(w, days, at(2026, 11, 24, 23, 30), zone)) // Tuesday is not chosen
        assertFalse(WeeklyWindow.isOpen(w, days, at(2026, 11, 25, 3, 0), zone))
        assertTrue(WeeklyWindow.isOpen(w, days, at(2026, 11, 26, 23, 30), zone))  // Thursday
        assertTrue(WeeklyWindow.isOpen(w, days, at(2026, 11, 27, 1, 0), zone))
        assertFalse(WeeklyWindow.isOpen(w, days, at(2026, 11, 28, 1, 0), zone))
        // every day when no days are chosen; days alone without a window
        assertTrue(WeeklyWindow.isOpen(w, emptySet(), at(2026, 11, 25, 3, 0), zone))
        assertTrue(WeeklyWindow.isOpen(null, setOf(3), at(2026, 11, 25, 12, 0), zone))
        assertFalse(WeeklyWindow.isOpen(null, setOf(3), at(2026, 11, 26, 12, 0), zone))
        assertTrue(WeeklyWindow.isOpen(null, emptySet(), at(2026, 11, 26, 12, 0), zone))
        // next change: midnight when days are limited, else the window edge
        assertEquals(at(2026, 11, 26, 0, 0), WeeklyWindow.nextChange(null, setOf(3), at(2026, 11, 25, 12, 0), zone))
        assertEquals(at(2026, 11, 25, 23, 0), WeeklyWindow.nextChange(w, emptySet(), at(2026, 11, 25, 12, 0), zone))
        assertEquals(null, WeeklyWindow.nextChange(null, emptySet(), at(2026, 11, 25, 12, 0), zone))
    }

    @Test
    fun powerRules() {
        assertEquals(PowerRule.Hold.BATTERY_LOW, PowerRule.hold(14, false, 15, false))
        assertEquals(PowerRule.Hold.NONE, PowerRule.hold(15, false, 15, false))
        assertEquals(PowerRule.Hold.NONE, PowerRule.hold(5, true, 15, false))
        assertEquals(PowerRule.Hold.NOT_CHARGING, PowerRule.hold(90, false, 0, true))
        assertEquals(PowerRule.Hold.NONE, PowerRule.hold(90, true, 0, true))
        assertEquals(PowerRule.Hold.NONE, PowerRule.hold(-1, false, 15, false))
    }

    @Test
    fun trickleSwitchesOnUnderTheThreshold() {
        assertTrue(Trickle.active("ON", null, false))
        assertFalse(Trickle.active("OFF", 100, true))
        assertFalse(Trickle.active("AUTO", null, false))
        assertTrue(Trickle.active("AUTO", 8_000, false))
        assertFalse(Trickle.active("AUTO", 800_000, false))
        assertTrue(Trickle.active("AUTO", 800_000, true))
        assertEquals(null, Trickle.measured(1000, 5_000))
        assertEquals(5_000L, Trickle.measured(150_000, 30_000))
    }

    @Test
    fun tlsAndUserAgents() {
        assertEquals(listOf("TLSv1.3"), TlsChoice.versions("1.3"))
        assertEquals(listOf("TLSv1.3", "TLSv1.2"), TlsChoice.versions("1.0"))
        assertEquals("1.2", TlsChoice.normalize("1.1"))
        assertEquals("app", UserAgents.resolve(null, "app"))
        assertEquals("app", UserAgents.resolve("  ", "app"))
        assertTrue(UserAgents.resolve("preset:mobile", "app").contains("Mobile Safari"))
        assertFalse(UserAgents.resolve("preset:desktop", "app").contains("Mobile"))
        assertEquals("app", UserAgents.resolve("preset:nope", "app"))
        assertEquals("My Agent/1.0", UserAgents.resolve("My Agent/1.0\r\n", "app"))
    }

    @Test
    fun hostProfilesMatchByHost() {
        assertEquals("example.com", HostMatch.hostOf("https://user:pw@Example.com:8443/a/b?x=1"))
        assertTrue(HostMatch.matches("example.com", "example.com"))
        assertTrue(HostMatch.matches("example.com", "cdn.example.com"))
        assertTrue(HostMatch.matches("*.example.com", "cdn.example.com"))
        assertFalse(HostMatch.matches("example.com", "notexample.com"))
        assertFalse(HostMatch.matches("example.com", "example.com.evil.org"))
        val rules = listOf("a.org", "*.example.com")
        assertEquals("*.example.com", HostMatch.first("https://dl.example.com/f.zip", rules) { it })
        assertEquals(null, HostMatch.first("https://other.net/f.zip", rules) { it })
        assertEquals("Basic dXNlcjpwYXNz", HostMatch.basic("user", "pass"))
    }

    @Test
    fun filesThatCanRunCodeAreNeverOpenedAutomatically() {
        assertTrue(SafeOpen.autoOpenAllowed("film.mp4", "video/mp4"))
        assertTrue(SafeOpen.autoOpenAllowed("book.pdf", null))
        assertFalse(SafeOpen.autoOpenAllowed("app.apk", null))
        assertFalse(SafeOpen.autoOpenAllowed("photo.jpg", "application/vnd.android.package-archive"))
        assertFalse(SafeOpen.autoOpenAllowed("setup.EXE", null))
        assertFalse(SafeOpen.autoOpenAllowed("page.html", "text/html"))
        assertFalse(SafeOpen.autoOpenAllowed("noextension", null))
        assertTrue(SafeOpen.isApk("A.APK", null))
    }

    @Test
    fun exitReasonCodes() {
        assertEquals("LOW_MEMORY", ExitReasons.code(3))
        assertEquals("USER_REQUESTED", ExitReasons.code(10))
        assertTrue(ExitReasons.killedBySystem(9))
        assertFalse(ExitReasons.killedBySystem(4))
        assertTrue(ExitReasons.stoppedByUser(11))
    }

    @Test
    fun multiLineEntryKeepsInvalidLines() {
        val lines = LinkLines.parse("https://a.org/1.zip\n\nnot a link\nsee http://b.org/x.mp4, please\nmagnet:?xt=urn:btih:abc\nhttps://a.org/1.zip\n")
        assertEquals(5, lines.size)
        assertEquals(LinkLines.Kind.HTTP, lines[0].kind)
        assertEquals(LinkLines.Kind.INVALID, lines[1].kind)
        assertEquals(3, lines[1].number)
        assertEquals("http://b.org/x.mp4", lines[2].url)
        assertEquals(LinkLines.Kind.MAGNET, lines[3].kind)
        val unique = LinkLines.dedupe(lines)
        assertEquals(4, unique.size)
        assertEquals(listOf("https://a.org/1.zip", "http://b.org/x.mp4"), LinkLines.allUrls("x https://a.org/1.zip y http://b.org/x.mp4. https://a.org/1.zip"))
        val sorted = LinkLines.sort(unique, LinkLines.Sort.URL).mapNotNull { it.url }
        assertEquals(listOf("http://b.org/x.mp4", "https://a.org/1.zip", "magnet:?xt=urn:btih:abc"), sorted)
        assertEquals(lines.map { it.number }, LinkLines.sort(lines.reversed(), LinkLines.Sort.ORIGINAL).map { it.number })
        assertEquals("a.org", LinkLines.sort(unique, LinkLines.Sort.HOST).first().url?.let { HostMatch.hostOf(it) })
    }

    @Test
    fun batchPatternsExpandExactly() {
        assertEquals(
            listOf("http://h/f008.jpg", "http://h/f009.jpg", "http://h/f010.jpg"),
            BatchPattern.expandNumbers("http://h/f*.jpg", 8, 10, width = 3),
        )
        assertEquals(listOf("http://h/5", "http://h/3", "http://h/1"), BatchPattern.expandNumbers("http://h/*", 5, 1, step = 2))
        assertEquals(listOf("http://h/a.zip", "http://h/b.zip", "http://h/c.zip"), BatchPattern.expandLetters("http://h/*.zip", 'a', 'c'))
        assertEquals(listOf("http://h/C", "http://h/B"), BatchPattern.expandLetters("http://h/*", 'C', 'B'))
        assertEquals(listOf("http://h/p01", "http://h/p02", "http://h/p03"), BatchPattern.expandInline("http://h/p[01-03]"))
        assertEquals(listOf("http://h/1", "http://h/3", "http://h/5"), BatchPattern.expandInline("http://h/[1-5:2]"))
        assertEquals(listOf("http://h/a1", "http://h/a2", "http://h/b1", "http://h/b2"), BatchPattern.expandInline("http://h/[a-b][1-2]"))
        assertEquals(listOf("http://h/plain"), BatchPattern.expandInline("http://h/plain"))
        assertTrue(BatchPattern.hasInlineRange("http://h/[1-2]"))
        assertFalse(BatchPattern.hasInlineRange("http://h/[v6]"))
        assertThrows(BatchPattern.TooManyException::class.java) { BatchPattern.expandNumbers("http://h/*", 1, 100_000) }
        assertThrows(BatchPattern.TooManyException::class.java) { BatchPattern.expandInline("http://h/[1-100][1-100]") }
        assertThrows(IllegalArgumentException::class.java) { BatchPattern.expandNumbers("http://h/x", 1, 2) }
        assertThrows(IllegalArgumentException::class.java) { BatchPattern.expandLetters("http://h/*", 'a', 'Z') }
    }

    @Test
    fun headerLinesAndAdmList() {
        val p = HeaderLines.parse("X-Token: abc:def\nAccept-Language: ar\nbad line\nBad Name: x\n: v")
        assertEquals(mapOf("X-Token" to "abc:def", "Accept-Language" to "ar"), p.headers)
        assertEquals(3, p.rejected.size)
        assertEquals("X-Token: abc:def\nAccept-Language: ar", HeaderLines.format(p.headers))
        val list = AdmIntentList.parse("https://a.org/1.bin<info>one.bin<line>https://a.org/2.bin<line>ftp://no<line>https://a.org/3.bin<info> ")
        assertEquals(3, list.size)
        assertEquals("one.bin", list[0].fileName)
        assertEquals(null, list[1].fileName)
        assertEquals(null, list[2].fileName)
        assertEquals(emptyList<AdmIntentList.Entry>(), AdmIntentList.parse(null))
    }

    @Test
    fun beautifulNamesKeepTheRealExtension() {
        assertEquals("My file.zip", NameBeautifier.beautify("My%20file.zip"))
        assertEquals("My file.zip", NameBeautifier.beautify("My%2520file.zip"))
        assertEquals("big buck bunny.mp4", NameBeautifier.beautify("big_buck+bunny.mp4.mp4"))
        assertEquals("report.pdf", NameBeautifier.beautify("report.pdf?utm_source=mail&token=9"))
        assertEquals("ملف عربي.pdf", NameBeautifier.beautify("%D9%85%D9%84%D9%81_%D8%B9%D8%B1%D8%A8%D9%8A.pdf"))
        assertEquals("a%2Fb.zip", NameBeautifier.beautify("a%2Fb.zip"))            // never decodes to a path separator
        assertEquals("archive.tar.gz", NameBeautifier.beautify("archive.tar.gz"))  // real extension untouched
        assertEquals("___.bin", NameBeautifier.beautify("___.bin"))                // nothing readable left: unchanged
        assertEquals("100%.txt", NameBeautifier.beautify("100%.txt"))
    }

    @Test
    fun categoriesAndFolders() {
        assertEquals(Categories.Category.VIDEO, Categories.of("a.MKV", null))
        assertEquals(Categories.Category.MUSIC, Categories.of("a", "audio/mpeg"))
        assertEquals(Categories.Category.APPS, Categories.of("a.apk", null))
        assertEquals(Categories.Category.ARCHIVES, Categories.of("a.7z", null))
        assertEquals(Categories.Category.DOCUMENTS, Categories.of("a.pdf", null))
        assertEquals(Categories.Category.IMAGES, Categories.of("a.webp", null))
        assertEquals(Categories.Category.OTHER, Categories.of("a.xyz", "application/octet-stream"))
        assertEquals("Movies/2024", FolderNames.clean(" /Movies//2024/ "))
        assertEquals("etc", FolderNames.clean("../../etc"))
        assertEquals("", FolderNames.clean(".. / . "))
        assertEquals("a/b/c/d", FolderNames.clean("a/b/c/d/e/f"))
        assertEquals("ab", FolderNames.clean("a<>b"))
        assertEquals("Mine", FolderNames.resolve("Mine", "Def", true, "a.mp4", null))
        assertEquals("", FolderNames.resolve("", "Def", true, "a.mp4", null))
        assertEquals("Video", FolderNames.resolve(null, "Def", true, "a.mp4", null))
        assertEquals("Def", FolderNames.resolve(null, "Def", false, "a.mp4", null))
        assertEquals(listOf("B", "A"), FolderNames.remember(listOf("A", "b"), "B"))
        assertEquals(FolderNames.MAX_RECENT, FolderNames.remember((1..20).map { "f$it" }, "new").size)
    }

    @Test
    fun numeralsAndHelpSearch() {
        assertEquals("١٢٫٥ MB", Numerals.localize("12٫5 MB", true))
        assertEquals("12.5 MB", Numerals.localize("12.5 MB", false))
        assertEquals("2026", Numerals.toLatin("٢٠٢٦"))
        assertEquals("19", Numerals.toLatin("۱۹"))
        assertTrue(HelpSearch.matches("الواي فاي", "الانتظار حتى الوايْ فاي", ""))
        assertTrue(HelpSearch.matches("اعادة المحاوله", "إعادة المحاولة", ""))
        assertTrue(HelpSearch.matches("", "x", "y"))
        assertFalse(HelpSearch.matches("بطارية شبكة", "البطارية", "الشحن"))
    }
}
