package com.powerfast.core.inc3

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class Inc3LogicTest {
    // ---- batch links ----
    @Test
    fun extractsLinksFromLinesAndProse() {
        val r = BatchLinks.extract("https://a.example/1.zip\nsee http://b.example/x.iso, and https://a.example/1.zip.\nnot a link\n")
        assertEquals(listOf("https://a.example/1.zip", "http://b.example/x.iso"), r.links)
        assertEquals(1, r.duplicates)
        assertFalse(r.truncated)
    }

    @Test
    fun extractStopsAtTheLimit() {
        val text = (1..12).joinToString("\n") { "https://a.example/$it.bin" }
        val r = BatchLinks.extract(text, max = 10)
        assertEquals(10, r.links.size)
        assertTrue(r.truncated)
    }

    @Test
    fun numberRanges() {
        assertEquals(listOf("http://h/f1.zip", "http://h/f2.zip", "http://h/f3.zip"), BatchLinks.expandRanges("http://h/f[1-3].zip"))
        assertEquals(listOf("http://h/008", "http://h/009", "http://h/010"), BatchLinks.expandRanges("http://h/[008-010]"))
        assertEquals(listOf("http://h/0", "http://h/10", "http://h/20"), BatchLinks.expandRanges("http://h/[0-20:10]"))
    }

    @Test
    fun letterRangesAndProducts() {
        assertEquals(listOf("http://h/a", "http://h/b", "http://h/c"), BatchLinks.expandRanges("http://h/[a-c]"))
        assertEquals(listOf("http://h/a1", "http://h/a2", "http://h/b1", "http://h/b2"), BatchLinks.expandRanges("http://h/[a-b][1-2]"))
        assertEquals(listOf("http://h/A", "http://h/B"), BatchLinks.expandRanges("http://h/[A-B]"))
    }

    @Test
    fun badRangesAreRefused() {
        assertNull(BatchLinks.expandRanges("http://h/plain.zip"))
        assertNull(BatchLinks.expandRanges("http://h/[5-1]"))
        assertNull(BatchLinks.expandRanges("http://h/[a-Z]"))
        assertNull(BatchLinks.expandRanges("http://h/[1-100000]"))
        assertNull(BatchLinks.expandRanges("http://h/[1-100][1-100]"))
    }

    @Test
    fun starPlaceholder() {
        assertEquals(listOf("http://h/p01.jpg", "http://h/p02.jpg"), BatchLinks.expandStar("http://h/p*.jpg", 1, 2, width = 2))
        assertNull(BatchLinks.expandStar("http://h/p.jpg", 1, 2))
        assertNull(BatchLinks.expandStar("http://h/p*.jpg", 3, 2))
        assertTrue(BatchLinks.hasPattern("http://h/p*.jpg"))
        assertTrue(BatchLinks.hasPattern("http://h/[1-2]"))
        assertFalse(BatchLinks.hasPattern("http://h/p.jpg"))
    }

    // ---- categories ----
    @Test
    fun categoriesFromExtensionThenMime() {
        assertEquals(Categories.VIDEO, Categories.of("film.MKV", null))
        assertEquals(Categories.ARCHIVE, Categories.of("a.tar.gz", null))
        assertEquals(Categories.APP, Categories.of("app.apk", "application/octet-stream"))
        assertEquals(Categories.AUDIO, Categories.of("noext", "audio/mpeg"))
        assertEquals(Categories.DOCUMENT, Categories.of("ملف", "application/pdf; charset=x"))
        assertEquals(Categories.OTHER, Categories.of("x.unknownext", null))
        assertEquals(Categories.OTHER, Categories.of(".hidden", null))
    }

    @Test
    fun customCategoriesWin() {
        val custom = Categories.parseCustom("Books=epub, .PDF\nbad line\n=x\nEmpty=\nكتب=mobi")
        assertEquals(2, custom.size)
        assertEquals("custom:books", Categories.of("a.pdf", null, custom))
        assertEquals("Books", Categories.folderOf("custom:books", custom))
        assertEquals("Video", Categories.folderOf(Categories.VIDEO))
        assertNull(Categories.folderOf(Categories.OTHER))
        assertEquals(custom, Categories.parseCustom(Categories.formatCustom(custom)))
    }

    // ---- destinations ----
    @Test
    fun destinationsNeverLeaveDownload() {
        assertEquals(Destinations.Target.Public("PowerFast"), Destinations.parse(null))
        assertEquals(Destinations.Target.Public("PowerFast/Video"), Destinations.parse("Download/PowerFast/Video"))
        assertEquals(Destinations.Target.Public("PowerFast"), Destinations.parse("Download/../../etc"))
        assertEquals(Destinations.Target.Public("Movies"), Destinations.parse("/Download//Movies/"))
        assertEquals(Destinations.Target.Public("a/b/c/d"), Destinations.parse("Download/a/b/c/d/e/f"))
        assertEquals(Destinations.Target.Tree("content://x/tree/1"), Destinations.parse("content://x/tree/1"))
        assertNull(Destinations.cleanSegment(".."))
        assertNull(Destinations.cleanSegment("  "))
        assertEquals("a b", Destinations.cleanSegment(" a/b:".replace("/", " ")))
    }

    @Test
    fun subfolderIsAppendedOnce() {
        assertEquals("Download/PowerFast/Video", Destinations.withSubfolder("Download/PowerFast", "Video"))
        assertEquals("Download/PowerFast/Video", Destinations.withSubfolder("Download/PowerFast/Video", "video"))
        assertEquals("Download/PowerFast", Destinations.withSubfolder("Download/PowerFast", null))
        assertEquals("content://t", Destinations.withSubfolder("content://t", "Video"))
        assertEquals(listOf("b", "a"), Destinations.pushRecent(listOf("a", "b"), "b"))
        assertEquals(2, Destinations.pushRecent(listOf("a", "b", "c"), "d", max = 2).size)
    }

    // ---- names, numerals, announcements ----
    @Test
    fun beautifulNames() {
        assertEquals("My file name.zip", NameCleanup.beautify("My_file%20name.zip"))
        assertEquals("a b c.tar", NameCleanup.beautify("a.b+c.tar"))
        assertEquals("___", NameCleanup.beautify("___"))
        assertEquals("ملف جديد.pdf", NameCleanup.beautify("ملف_جديد.pdf"))
    }

    @Test
    fun numeralStyles() {
        assertEquals("١٢.٥ MB", Numerals.apply("12.5 MB", Numerals.ARABIC))
        assertEquals("12.5 MB", Numerals.apply("12.5 MB", Numerals.WESTERN))
        assertEquals("1234", Numerals.toWestern("١٢۳۴"))
    }

    @Test
    fun progressIsAnnouncedEveryTenPercent() {
        assertTrue(ProgressAnnounce.shouldAnnounce(null, 0))
        assertFalse(ProgressAnnounce.shouldAnnounce(11, 19))
        assertTrue(ProgressAnnounce.shouldAnnounce(19, 20))
        assertFalse(ProgressAnnounce.shouldAnnounce(50, 45))
        assertFalse(ProgressAnnounce.shouldAnnounce(50, null))
        assertEquals(100, ProgressAnnounce.bucket(100))
        var count = 0
        var prev: Int? = null
        for (p in 0..100) { if (ProgressAnnounce.shouldAnnounce(prev, p)) count++; prev = p }
        assertEquals(11, count)
    }

    // ---- battery and data cost ----
    @Test
    fun batteryRules() {
        assertNull(BatteryRule.check(50, false, 15, false))
        assertEquals(BatteryRule.Wait.LOW_BATTERY, BatteryRule.check(10, false, 15, false))
        assertNull(BatteryRule.check(10, true, 15, false))
        assertNull(BatteryRule.check(-1, false, 15, false))
        assertEquals(BatteryRule.Wait.NOT_CHARGING, BatteryRule.check(90, false, 0, true))
        assertNull(BatteryRule.check(5, true, 0, true))
    }

    @Test
    fun meteredRules() {
        assertTrue(MeteredRule.mustWaitForUnmetered(200, 100, unmeteredNow = false))
        assertFalse(MeteredRule.mustWaitForUnmetered(200, 100, unmeteredNow = true))
        assertFalse(MeteredRule.mustWaitForUnmetered(null, 100, unmeteredNow = false))
        assertFalse(MeteredRule.mustWaitForUnmetered(200, null, unmeteredNow = false))
        assertEquals(1, MeteredRule.parallelLimit(3, 1, unmeteredNow = false))
        assertEquals(3, MeteredRule.parallelLimit(3, 1, unmeteredNow = true))
        assertEquals(3, MeteredRule.parallelLimit(3, 0, unmeteredNow = false))
        assertTrue(MeteredRule.shouldPrompt(500, 100, meteredNow = true))
        assertFalse(MeteredRule.shouldPrompt(500, 100, meteredNow = false))
        assertFalse(MeteredRule.shouldPrompt(null, 100, meteredNow = true))
        assertFalse(MeteredRule.shouldPrompt(500, 0, meteredNow = true))
    }

    @Test
    fun dataLedgerCountsAndSurvivesText() {
        val l = DataLedger()
        l.add(100, metered = true, bytes = 10)
        l.add(100, metered = false, bytes = 5)
        l.add(101, metered = true, bytes = 7)
        l.add(101, metered = true, bytes = -3)
        assertEquals(DataLedger.Totals(10, 5), l.day(100))
        assertEquals(22, l.range(100, 101).total)
        val back = DataLedger.decode(l.encode())
        assertEquals(DataLedger.Totals(17, 5), back.range(0, 1000))
        back.prune(today = 200, keepDays = 62)
        assertEquals(0, back.range(0, 1000).total)
        assertEquals(0, DataLedger.decode("junk;1:2;x:1:1;5:-1:2").range(0, 10).total)
    }

    // ---- password export ----
    @Test
    fun passwordBoxRoundTrip() {
        val secret = "{\"proxy\":\"socks5://u:p@h:1\",\"اسم\":\"قيمة\"}"
        val env = PasswordBox.encrypt(secret, "correct horse".toCharArray(), iterations = 2_000)
        assertTrue(PasswordBox.isEnvelope(env))
        assertFalse(env.contains("socks5"))
        assertEquals(secret, PasswordBox.decrypt(env, "correct horse".toCharArray()))
        assertNotEquals(env, PasswordBox.encrypt(secret, "correct horse".toCharArray(), iterations = 2_000))
    }

    @Test
    fun passwordBoxRefusesWrongPasswordAndDamage() {
        val env = PasswordBox.encrypt("data", "password1".toCharArray(), iterations = 2_000)
        assertThrows(PasswordBox.WrongPasswordException::class.java) { PasswordBox.decrypt(env, "password2".toCharArray()) }
        val i = env.indexOf("\"data\":\"") + 8
        val flipped = env.substring(0, i) + (if (env[i] == 'A') 'B' else 'A') + env.substring(i + 1)
        assertThrows(PasswordBox.WrongPasswordException::class.java) { PasswordBox.decrypt(flipped, "password1".toCharArray()) }
        assertThrows(IllegalArgumentException::class.java) { PasswordBox.decrypt("{\"a\":1}", "password1".toCharArray()) }
        assertThrows(IllegalArgumentException::class.java) { PasswordBox.encrypt("x", "short".toCharArray()) }
        assertFalse(PasswordBox.isEnvelope("https://a.example/x"))
    }
}
