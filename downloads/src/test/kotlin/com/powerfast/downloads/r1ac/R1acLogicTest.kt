package com.powerfast.downloads.r1ac

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM tests of the Team C rules (notifications, save locations, categories, site profiles, accessibility steps). */
class R1acLogicTest {
    // ---- quiet hours (C-0196) ----
    @Test
    fun windowInsideOneDay() {
        assertTrue(TimeWindow.contains("09:00-17:00", 9 * 60))
        assertTrue(TimeWindow.contains("09:00-17:00", 16 * 60 + 59))
        assertFalse(TimeWindow.contains("09:00-17:00", 17 * 60))
        assertFalse(TimeWindow.contains("09:00-17:00", 8 * 60 + 59))
    }

    @Test
    fun windowAcrossMidnight() {
        assertTrue(TimeWindow.contains("23:00-07:00", 23 * 60 + 30))
        assertTrue(TimeWindow.contains("23:00-07:00", 3 * 60))
        assertFalse(TimeWindow.contains("23:00-07:00", 7 * 60))
        assertFalse(TimeWindow.contains("23:00-07:00", 12 * 60))
    }

    @Test
    fun badWindowsAreRejected() {
        assertFalse(TimeWindow.valid("25:00-07:00"))
        assertFalse(TimeWindow.valid("07:00"))
        assertFalse(TimeWindow.valid("a-b"))
        assertFalse(TimeWindow.contains(null, 10))
        assertTrue(TimeWindow.contains("00:00-00:00", 700))
    }

    @Test
    fun quietHoursSilenceSoundAndVibration() {
        val c = NotifyConfig(quietOn = true, quietWindow = "22:00-06:00")
        assertTrue(NotifyRules.quietNow(c, 23 * 60))
        assertFalse(NotifyRules.quietNow(c, 12 * 60))
        assertEquals("none", NotifyRules.sound(c, NotifyEvent.FINISHED, quiet = true))
        assertEquals(0, NotifyRules.vibrationMs(c, NotifyEvent.FINISHED, quiet = true))
        assertEquals("default", NotifyRules.sound(c, NotifyEvent.FINISHED, quiet = false))
        assertEquals(250, NotifyRules.vibrationMs(c, NotifyEvent.FINISHED, quiet = false))
        assertFalse(NotifyRules.quietNow(c.copy(quietOn = false), 23 * 60))
    }

    // ---- events, vibration, channels (C-0151, C-0164, C-0165, C-0145) ----
    @Test
    fun disabledEventsDoNotPost() {
        val c = NotifyConfig()
        assertTrue(NotifyRules.posts(c, NotifyEvent.FINISHED))
        assertTrue(NotifyRules.posts(c, NotifyEvent.FAILED))
        assertFalse(NotifyRules.posts(c, NotifyEvent.QUEUED))
        val off = c.copy(signals = c.signals + (NotifyEvent.FINISHED to c.signal(NotifyEvent.FINISHED).copy(enabled = false)))
        assertFalse(NotifyRules.posts(off, NotifyEvent.FINISHED))
    }

    @Test
    fun vibrationMasterSwitchWins() {
        val c = NotifyConfig(vibrationMaster = false)
        assertEquals(0, NotifyRules.vibrationMs(c, NotifyEvent.FAILED, quiet = false))
        val long = NotifyConfig(signals = NotifyConfig.defaultSignals + (NotifyEvent.FAILED to EventSignal(true, "default", true, 99_000)))
        assertEquals(3000, NotifyRules.vibrationMs(long, NotifyEvent.FAILED, quiet = false))
    }

    @Test
    fun channelIdIsStableAndDependsOnEveryChoice() {
        val a = NotifyRules.channelId("pf_ev_done", 3, "default", 250, "notification", 0)
        assertEquals(a, NotifyRules.channelId("pf_ev_done", 3, "default", 250, "notification", 0))
        assertNotEquals(a, NotifyRules.channelId("pf_ev_done", 4, "default", 250, "notification", 0))
        assertNotEquals(a, NotifyRules.channelId("pf_ev_done", 3, "none", 250, "notification", 0))
        assertNotEquals(a, NotifyRules.channelId("pf_ev_done", 3, "default", 300, "notification", 0))
        assertNotEquals(a, NotifyRules.channelId("pf_ev_done", 3, "default", 250, "alarm", 0))
        assertNotEquals(a, NotifyRules.channelId("pf_ev_done", 3, "default", 250, "notification", 2))
        assertTrue(a.startsWith("pf_ev_done_"))
    }

    @Test
    fun atMostThreeCommands() {
        val c = NotifyConfig(commands = listOf(NotifyCommand.ADD, NotifyCommand.ADD, NotifyCommand.EXIT, NotifyCommand.SETTINGS, NotifyCommand.BROWSER))
        assertEquals(listOf(NotifyCommand.ADD, NotifyCommand.EXIT, NotifyCommand.SETTINGS), NotifyRules.commands(c))
    }

    // ---- service statistics (C-0193) ----
    @Test
    fun statsLineKeepsTheChosenOrderAndSkipsUnknownValues() {
        val values = mapOf(ServiceStat.PERCENT to "40%", ServiceStat.SPEED to "2.0 MB/s", ServiceStat.LEFT to null, ServiceStat.SIZE to "1.00 GB")
        assertEquals("2.0 MB/s · 40%", NotifyRules.statsLine(listOf(ServiceStat.SPEED, ServiceStat.LEFT, ServiceStat.PERCENT), values))
        assertEquals("", NotifyRules.statsLine(emptyList(), values))
    }

    @Test
    fun percentEtaAndDuration() {
        assertEquals(40, NotifyRules.percent(400, 1000))
        assertNull(NotifyRules.percent(400, 0))
        assertEquals(60L, NotifyRules.etaSeconds(400, 1000, 10))
        assertNull(NotifyRules.etaSeconds(400, 1000, 0))
        assertEquals("1:05", NotifyRules.duration(65))
        assertEquals("2:00:05", NotifyRules.duration(7205))
    }

    // ---- folders (FR-242, FR-246 containment) ----
    @Test
    fun folderSegmentsNeverEscape() {
        assertNull(Folders.cleanSegment(".."))
        assertNull(Folders.cleanSegment("  "))
        assertEquals("ab", Folders.cleanSegment("a/b"))
        assertEquals("a/b", Folders.cleanPath("a//../b/"))
        assertEquals("b", Folders.cleanPath("../../b"))
        assertEquals("PowerFast/Video", FolderRef.DEFAULT.child("Video").value)
        assertEquals(FolderRef.DEFAULT, FolderRef.DEFAULT.child(".."))
    }

    @Test
    fun folderRefRoundTrip() {
        val tree = FolderRef(FolderRef.KIND_TREE, "content://com.android.externalstorage.documents/tree/1234-5678%3AMovies", "SD card/Movies").child("Kids")
        assertEquals("Kids", tree.sub)
        assertEquals(tree, FolderRef.decode(tree.encode()))
        assertEquals(FolderRef.mediaStore("PowerFast/Docs"), FolderRef.decode(FolderRef.mediaStore("PowerFast/Docs").encode()))
        assertNull(FolderRef.decode("nonsense"))
        assertNull(FolderRef.decode(null))
        assertEquals("b", FolderRef.decode(FolderRef(FolderRef.KIND_MEDIASTORE, "../b", "x").encode())!!.value)
    }

    @Test
    fun recentFoldersAreMostRecentFirstWithoutDuplicates() {
        var list = emptyList<FolderRef>()
        for (i in 1..10) list = Folders.pushRecent(list, FolderRef.mediaStore("F$i"))
        assertEquals(Folders.MAX_RECENT, list.size)
        assertEquals("F10", list.first().value)
        list = Folders.pushRecent(list, FolderRef.mediaStore("F5"))
        assertEquals("F5", list.first().value)
        assertEquals(1, list.count { it.value == "F5" })
        assertEquals(list, Folders.decodeList(Folders.encodeList(list)))
    }

    @Test
    fun favouritesToggle() {
        val f = FolderRef.mediaStore("Fav")
        val on = Folders.toggleFavourite(emptyList(), f)
        assertEquals(listOf(f), on)
        assertTrue(Folders.toggleFavourite(on, f).isEmpty())
    }

    // ---- categories (FR-243) ----
    @Test
    fun builtInCategories() {
        assertEquals("video", Categories.categoryFor("Movie.MKV", emptyList()).id)
        assertEquals("archives", Categories.categoryFor("a.tar.gz", emptyList()).id)
        assertEquals("programs", Categories.categoryFor("app.apk", emptyList()).id)
        assertEquals("music", Categories.categoryFor("song.mp3", emptyList()).id)
        assertEquals("images", Categories.categoryFor("p.jpeg", emptyList()).id)
        assertEquals("documents", Categories.categoryFor("كتاب.pdf", emptyList()).id)
        assertEquals("others", Categories.categoryFor("noext", emptyList()).id)
        assertEquals("others", Categories.categoryFor("x.unknownext", emptyList()).id)
    }

    @Test
    fun customCategoryWinsAndRoundTrips() {
        val custom = listOf(Category("c1", "Subtitles", "Subs", Categories.parseExtensions(".srt, *.ass;vtt"), false))
        assertEquals(setOf("srt", "ass", "vtt"), custom[0].extensions)
        assertEquals("c1", Categories.categoryFor("film.srt", custom).id)
        val mine = listOf(Category("c2", "My video", "MyVideo", setOf("mp4")))
        assertEquals("c2", Categories.categoryFor("a.mp4", mine).id)
        assertEquals(custom, Categories.decode(Categories.encode(custom)))
        assertTrue(Categories.decode("broken").isEmpty())
    }

    @Test
    fun routingOrder() {
        val def = FolderRef.mediaStore("Mine")
        val task = FolderRef.mediaStore("Task")
        assertNull(Routing.destination(null, null, false, null, "a.mp4", emptyList()))
        assertEquals(def, Routing.destination(null, def, false, null, "a.mp4", emptyList()))
        assertEquals(task, Routing.destination(task, def, false, null, "a.mp4", emptyList()))
        assertEquals("Mine/Video", Routing.destination(null, def, true, null, "a.mp4", emptyList())!!.value)
        assertEquals("PowerFast/Video", Routing.destination(null, null, true, null, "a.mp4", emptyList())!!.value)
        // ADM-0113: the per-task checkbox wins in both directions.
        assertEquals(def, Routing.destination(null, def, true, false, "a.mp4", emptyList()))
        assertEquals("Task/Music", Routing.destination(task, def, false, true, "a.mp3", emptyList())!!.value)
    }

    // ---- site profiles (C-0336, C-0434) ----
    @Test
    fun siteProfileMatching() {
        assertEquals("example.com", SiteProfiles.hostOf("https://user:pw@Example.com:8443/a/b?x=1"))
        assertEquals("example.com", SiteProfiles.normalisePattern("*.Example.com"))
        assertEquals("example.com", SiteProfiles.normalisePattern("https://example.com/path"))
        assertNull(SiteProfiles.normalisePattern("localhost"))
        assertTrue(SiteProfiles.matches("example.com", "cdn.example.com"))
        assertTrue(SiteProfiles.matches("example.com", "example.com"))
        assertFalse(SiteProfiles.matches("example.com", "notexample.com"))
        val list = listOf(SiteProfile("example.com", connections = 2), SiteProfile("cdn.example.com", connections = 4, note = "Sign in first"))
        assertEquals(4, SiteProfiles.find(list, "https://cdn.example.com/f.zip")!!.connections)
        assertEquals(2, SiteProfiles.find(list, "https://www.example.com/f.zip")!!.connections)
        assertNull(SiteProfiles.find(list, "https://other.org/f.zip"))
    }

    @Test
    fun sitePrefixIsSpecificSafeAndBackwardCompatible() {
        val url = "https://cdn.example.com/file"
        val site = SiteProfile("cdn.example.com", namePrefix = "عمل")
        val profiles = listOf(SiteProfile("example.com", namePrefix = "Other"), site)
        assertEquals(site, SiteProfiles.fromMap(SiteProfiles.toMap(site)))
        assertNull(SiteProfiles.fromMap(mapOf("pattern" to "example.com"))!!.namePrefix)
        assertNull(SiteProfiles.fromMap(mapOf("pattern" to "example.com", "namePrefix" to "../bad"))!!.namePrefix)
        assertFalse(SiteProfiles.validPrefix("a".repeat(41)))
        assertEquals("عمل - photo.jpg", SiteProfiles.suggestName(profiles, url, "../photo.jpg"))
        assertEquals("عمل - photo.jpg", SiteProfiles.suggestName(profiles, url, "عمل - photo.jpg"))
        assertEquals("photo.jpg", SiteProfiles.suggestName(profiles, "https://notexample.com", "photo.jpg"))
        val long = SiteProfiles.suggestName(profiles, url, "ص".repeat(240) + ".jpg")
        assertTrue(long.endsWith(".jpg"))
        assertTrue(long.toByteArray().size <= 240)
    }

    @Test
    fun siteProfileMapRoundTripAndHeaderSafety() {
        val p = SiteProfile("example.com", 4, 512, "UA/1.0", "https://example.com/", FolderRef.mediaStore("Site"), true, "note")
        assertEquals(p, SiteProfiles.fromMap(SiteProfiles.toMap(p)))
        val evil = SiteProfiles.fromMap(mapOf("pattern" to "example.com", "userAgent" to "a\r\nHost: x", "connections" to 99L))!!
        assertNull(evil.userAgent)
        assertEquals(16, evil.connections)
        assertNull(SiteProfiles.fromMap(mapOf("pattern" to "")))
    }

    // ---- TalkBack progress steps (C-0467) ----
    @Test
    fun progressIsAnnouncedOncePerTenPercent() {
        val s = ProgressSteps()
        assertNull(s.step(1, 37)) // first sight
        assertNull(s.step(1, 39))
        assertEquals(40, s.step(1, 41))
        assertNull(s.step(1, 49))
        assertEquals(60, s.step(1, 63)) // a jump over 50 announces the step reached
        assertEquals(100, s.step(1, 100))
        assertNull(s.step(1, 100))
        assertNull(s.step(2, null))
        assertNull(s.step(1, 20)) // going back (restart) is not announced
        s.forget(1)
        assertNull(s.step(1, 90))
    }

    // ---- numerals (C-0238) ----
    @Test
    fun numeralStyles() {
        assertEquals("12.5 MB", Numerals.convert("12.5 MB", Numerals.WESTERN))
        assertEquals("١٢٫٥ MB", Numerals.convert("12.5 MB", Numerals.ARABIC_INDIC))
        assertEquals("۱۲٫۵ MB", Numerals.convert("12.5 MB", Numerals.PERSIAN))
        assertEquals("file.zip ٣", Numerals.convert("file.zip 3", Numerals.ARABIC_INDIC))
    }

    // ---- contrast (FR-233) ----
    @Test
    fun contrastRatio() {
        assertEquals(21.0, Contrast.ratio(0x000000, 0xFFFFFF), 0.01)
        assertTrue(Contrast.readable(0xFF15202B.toInt(), 0xFFF8FAFB.toInt()))
        assertFalse(Contrast.readable(0xFFAAAAAA.toInt(), 0xFFFFFFFF.toInt()))
        assertEquals(0xFFFFFFFF.toInt(), Contrast.onColor(0xFF0B5F86.toInt()))
        assertEquals(0xFF000000.toInt(), Contrast.onColor(0xFFFFE082.toInt()))
        assertEquals(0xFF0B5F86.toInt(), Contrast.parseHex("#0B5F86"))
        assertEquals(0x800B5F86.toInt(), Contrast.parseHex("800B5F86"))
        assertNull(Contrast.parseHex("zzz"))
        assertEquals("#FF0B5F86", Contrast.toHex(0xFF0B5F86.toInt()))
        // 50 % black over white is mid grey.
        assertEquals(0xFF7F7F7F.toInt(), Contrast.over(0x80000000.toInt(), 0xFFFFFFFF.toInt()))
    }

    // ---- clean-up (C-0307), clock-shifted ----
    @Test
    fun oldFinishedEntriesExpire() {
        val now = 100 * Cleanup.DAY_MS
        val items = listOf(1L to now - 8 * Cleanup.DAY_MS, 2L to now - 6 * Cleanup.DAY_MS, 3L to null)
        assertEquals(listOf(1L), Cleanup.expired(items, 7, now))
        assertTrue(Cleanup.expired(items, 0, now).isEmpty())
        assertEquals(listOf(1L, 2L), Cleanup.expired(items, 7, now + 2 * Cleanup.DAY_MS))
    }

    // ---- auto-open (C-0184) ----
    @Test
    fun onlyPassiveFilesOpenAutomatically() {
        assertTrue(AutoOpen.allowed("film.mp4", "video/mp4"))
        assertTrue(AutoOpen.allowed("doc.pdf", null))
        assertFalse(AutoOpen.allowed("app.apk", "application/vnd.android.package-archive"))
        assertFalse(AutoOpen.allowed("run.exe", null))
        assertFalse(AutoOpen.allowed("x.sh", "text/x-sh"))
        assertFalse(AutoOpen.allowed("photo.jpg", "application/vnd.android.package-archive"))
        assertFalse(AutoOpen.allowed("noext", null))
    }

    // ---- external intents (FR-293, C-0447) ----
    @Test
    fun linkListsAreParsed() {
        val l = IntentLinks.parseList("https://a.example/1.zip<info>one.zip<line>https://a.example/2.zip<line>ftp://x/y<line>https://a.example/1.zip")
        assertEquals(2, l.size)
        assertEquals(ExternalLink("https://a.example/1.zip", "one.zip"), l[0])
        assertNull(l[1].name)
        assertEquals("evil.zip", IntentLinks.parseList("https://a.example/1<info>../../evil.zip")[0].name)
        assertTrue(IntentLinks.parseList(null).isEmpty())
    }

    @Test
    fun sharedTextsGiveEveryLinkOnce() {
        val links = IntentLinks.fromTexts(listOf("see https://a.example/x.zip, and http://b.example/y.", null, "https://a.example/x.zip"))
        assertEquals(listOf("https://a.example/x.zip", "http://b.example/y"), links)
    }

    @Test
    fun externalHeadersAreFiltered() {
        val h = IntentLinks.cleanHeaders(mapOf("Referer" to "https://a.example/", "X-Evil" to "1", "Cookie" to "a=b\r\nHost: x", "User-Agent" to " UA ", "Accept" to null))
        assertEquals(mapOf("Referer" to "https://a.example/", "User-Agent" to "UA"), h)
    }
}
