package com.powerfast.parity

import com.powerfast.parity.backup.*
import com.powerfast.parity.category.*
import com.powerfast.parity.listing.*
import com.powerfast.parity.naming.*
import com.powerfast.parity.storage.*
import com.powerfast.parity.tools.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class FilesTest {
    @Test fun sanitizerHandlesIllegalReservedLongAndBidi() {
        assertEquals("a_b_c.txt", NameSanitizer.sanitize("a/b:c.txt"))
        assertEquals("_con.txt", NameSanitizer.sanitize("con.txt"))
        assertEquals("download", NameSanitizer.sanitize(" .. "))
        assertEquals("photo_gpj.exe", NameSanitizer.sanitize("photo‮gpj.exe").replace("photogpj", "photo_gpj"))
        val long = NameSanitizer.sanitize("ي".repeat(300) + ".mp4")
        assertTrue(long.toByteArray().size <= 200); assertTrue(long.endsWith(".mp4"))
        assertEquals("r_sum_.pdf", NameSanitizer.sanitize("résumé.pdf", NameOptions(asciiOnly = true)))
        assertEquals("a" to "tar.gz", NameSanitizer.split("a.tar.gz"))
        assertEquals("f (2).zip", NameSanitizer.unique("f.zip") { it == "f.zip" })
        assertEquals("f (4).zip", NameSanitizer.unique("f (2).zip") { it in setOf("f (2).zip", "f (3).zip") })
        assertEquals(".tmp-1", NameSanitizer.incompleteSuffix(" .tmp-1/ ")); assertEquals(".part", NameSanitizer.incompleteSuffix("///"))
    }

    @Test fun mimeExtensionAndMislabelFix() {
        assertEquals("video.mp4", MimeNames.withExtension("video", "video/mp4; codecs=avc1"))
        assertEquals("a.bin", MimeNames.withExtension("a.bin", "video/mp4"))
        assertEquals("blob", MimeNames.withExtension("blob", "application/octet-stream"))
        assertEquals(MimeNames.Fix("movie.mp4", "html", "mp4"), MimeNames.fixMislabelled("movie.html", "mp4"))
        assertNull(MimeNames.fixMislabelled("pic.jpeg", "jpg")); assertNull(MimeNames.fixMislabelled("app.apk", "zip"))
    }

    @Test fun nameAndFolderTemplates() {
        val c = NameContext("clip.mp4", url = "https://www.video.example.co.uk/w/1", pageTitle = "My: Title", playlist = "List/One", index = 7, epochMillis = 1_795_600_000_000L)
        assertEquals("My_ Title.mp4", NameTemplate.fileName("{title}", c))
        assertEquals("007 - clip.mp4", NameTemplate.fileName("{index:3} - {name}.{ext}", c))
        assertEquals("clip.mp4", NameTemplate.fileName("{element|name}", c))
        assertEquals("clip.mp4", NameTemplate.fileName("", c))
        assertEquals("video/example/List_One", NameTemplate.folder("{type}/{site}/../{playlist}//", c))
        assertEquals("", NameTemplate.folder("../..", c))
        assertEquals(listOf("nope"), NameTemplate.unknownPlaceholders("{name}-{nope}"))
        assertEquals("2026", NameTemplate.values(c).getValue("year"))
    }

    @Test fun categoriesByRegexSiteExtensionAndOrder() {
        var r = CategoryRules(CategoryRules.defaults).upsert(Category("work", "Work", "Work/Files", sites = listOf("*.corp.example"), urlRegex = "/reports/"))
        assertEquals("work", r.categorize("https://x.example/reports/a.zip", "a.zip")!!.id)
        assertEquals("work", r.categorize("https://dl.corp.example/a.mp4", "a.mp4")!!.id)
        assertEquals("archives", r.categorize("https://x.example/a.ZIP", "a.ZIP")!!.id)
        assertEquals("video", r.categorize("https://x.example/get", "get", "video/webm")!!.id)
        assertNull(r.categorize("https://x.example/get", "get"))
        assertEquals("Archives", r.folderFor("https://x.example/a.zip", "a.zip"))
        r = r.move("work", -100); assertEquals("work", r.categories.first().id)
        assertEquals(r.categories, CategoryRules.decode(r.encode()).categories)
        assertEquals(CategoryRules.defaults, r.reset().categories)
        assertEquals("", CategoryRules(CategoryRules.defaults, useCategoryFolder = false).folderFor("https://x/a.zip", "a.zip"))
        assertEquals(ApkFamily.Kind.XAPK, ApkFamily.of("game.XAPK")); assertFalse(ApkFamily.openableBySystemInstaller(ApkFamily.Kind.XAPK))
        assertEquals(FileTypeIcons.Icon.SUBTITLE, FileTypeIcons.of("a.srt")); assertEquals(FileTypeIcons.Icon.VIDEO, FileTypeIcons.of("x", "video/mp4"))
    }

    private fun e(id: Long, name: String, state: String = "COMPLETED", total: Long? = 100, done: Long = 100, speed: Long = 0, eta: Long? = null, url: String = "https://a.example/$name", created: Long = id, finished: Long? = id, missing: Boolean = false) =
        Entry(id, name, url, null, total, done, speed, eta, state, created, finished, fileMissing = missing)

    @Test fun naturalSortAndSortKeys() {
        assertEquals(listOf("a1", "a2", "A10", "a010b", "b"), listOf("b", "A10", "a2", "a010b", "a1").sortedWith(NaturalOrder))
        assertTrue(NaturalOrder.compare("f99999999999999999999", "f100000000000000000000") < 0)
        val l = listOf(e(1, "x10.zip", total = null), e(2, "x2.zip", total = 50), e(3, "x1.zip", total = 500, state = "RUNNING", done = 100, speed = 9, eta = 5))
        assertEquals(listOf(3L, 2L, 1L), Sorting.sort(l, SortKey.NAME).map { it.id })
        assertEquals(listOf(2L, 3L, 1L), Sorting.sort(l, SortKey.SIZE).map { it.id })
        assertEquals(listOf(3L, 2L, 1L), Sorting.sort(l, SortKey.SIZE, ascending = false).map { it.id }) // unknown size stays last
        assertEquals(3L, Sorting.sort(l, SortKey.STATUS).first().id)
        assertEquals(3L, Sorting.sort(l, SortKey.SPEED, false).first().id)
        assertEquals(3L, Sorting.sort(l, SortKey.REMAINING_TIME).first().id)
    }

    @Test fun filtersSelectionGroupingAndCleanup() {
        val now = 10L * 86_400_000 + 43_200_000
        val l = listOf(e(1, "a.mp4", finished = now - 1000), e(2, "b.zip", url = "https://b.example/b.zip", finished = now - 86_400_000, missing = true),
            e(3, "c.mp3", state = "PAUSED", total = null, done = 10, finished = null, created = now - 40L * 86_400_000), e(4, "a.mp4", finished = now - 5000))
        assertEquals(listOf(2L), ListFilter(sites = setOf("b.example")).apply(l).map { it.id })
        assertEquals(listOf(1L, 4L), ListFilter(types = setOf("video")).apply(l).map { it.id })
        assertEquals(listOf(2L), ListFilter(missingFilesOnly = true).apply(l).map { it.id })
        assertEquals("a.example" to 3, ListFilter.sitesOf(l).first())
        assertEquals(setOf(3L), Selection.apply(SelectMenu.STOPPED, l, emptySet()))
        assertEquals(setOf(2L, 3L, 4L), Selection.apply(SelectMenu.INVERT, l, setOf(1L)))
        assertEquals(Selection.Total(2, 100, 110, 1), Selection.total(l, setOf(1L, 3L)))
        val g = Grouping.group(l, GroupBy.TIME, now)
        assertEquals(listOf("TODAY", "YESTERDAY", "OLDER"), g.map { it.first })
        assertEquals(listOf("video", "archive", "audio"), Grouping.group(l, GroupBy.TYPE, now).map { it.first })
        val plan = HistoryCleanup.plan(l)
        assertEquals(listOf(4L), plan.duplicateIds); assertEquals(listOf(2L), plan.missingFileIds)
        assertEquals(listOf(2L), HistoryCleanup.autoRemove(l, 3_600_000, now))
        assertEquals(RelativeTime.Value(RelativeTime.Unit.HOURS, 2), RelativeTime.of(now - 7_200_000, now))
        assertEquals(listOf("speed", "percent", "eta"), ProgressDisplay(sizes = false, speedFirst = true).parts(true))
        assertEquals(listOf("percent"), ProgressDisplay(sizes = false).parts(false))
    }

    @Test fun checksumToolKnownVectorsAndSumFile() {
        val r = ChecksumTool.check("abc.txt", "abc".byteInputStream(), "SHA256: BA7816BF 8F01CFEA 414140DE 5DAE2223 B00361A3 96177A9C B410FF61 F20015AD")!!
        assertEquals(3, r.bytes); assertEquals(ChecksumTool.Verdict.MATCH, r.verdict); assertEquals(ChecksumTool.Algo.SHA256, r.matchedAlgo)
        assertEquals("900150983cd24fb0d6963f7d28e17f72", r.hashes[ChecksumTool.Algo.MD5]); assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", r.hashes[ChecksumTool.Algo.SHA1])
        assertEquals(128, r.hashes.getValue(ChecksumTool.Algo.SHA512).length)
        assertEquals(ChecksumTool.Verdict.MISMATCH, ChecksumTool.check("x", "abd".byteInputStream(), "900150983cd24fb0d6963f7d28e17f72")!!.verdict)
        assertEquals(ChecksumTool.Verdict.UNKNOWN_FORMAT, ChecksumTool.check("x", "a".byteInputStream(), "xyz")!!.verdict)
        assertEquals(ChecksumTool.Verdict.NO_EXPECTED, ChecksumTool.check("x", "a".byteInputStream(), " ")!!.verdict)
        assertNull(ChecksumTool.check("x", ByteArray(1 shl 20).inputStream(), null) { false })
        val sums = ChecksumTool.parseSumFile("# c\n900150983cd24fb0d6963f7d28e17f72  dir/abc.txt\nSHA256 (b.iso) = " + "A".repeat(64))
        assertEquals("900150983cd24fb0d6963f7d28e17f72", sums["abc.txt"]); assertEquals("a".repeat(64), sums["b.iso"])
    }

    @Test fun passwordGeneratorAndTrafficRules() {
        val o = PasswordGenerator.Options(length = 16)
        repeat(50) {
            val p = PasswordGenerator.generate(o)
            assertEquals(16, p.length); assertTrue(p.any { it.isLowerCase() } && p.any { it.isUpperCase() } && p.any { it.isDigit() } && p.any { !it.isLetterOrDigit() })
            assertTrue(p.none { it in "Il1O0o" })
        }
        assertEquals(4, PasswordGenerator.generate(PasswordGenerator.Options(length = 1, upper = false, digits = false, symbols = false)).length)
        assertTrue(PasswordGenerator.entropyBits(o) > 90)
        assertEquals(null to null, TrafficValidation.parseLimitKb(""))
        assertEquals(512L to null, TrafficValidation.parseLimitKb(" 512 "))
        assertEquals(TrafficValidation.Problem.TOO_SMALL, TrafficValidation.parseLimitKb("3").second)
        assertEquals(TrafficValidation.Problem.NEGATIVE, TrafficValidation.parseLimitKb("-5").second)
        assertEquals(TrafficValidation.Problem.NOT_A_NUMBER, TrafficValidation.parseLimitKb("fast").second)
        assertEquals(TrafficValidation.Problem.LOW_ABOVE_HIGH, TrafficValidation.checkPresets(600, 512, null))
        val m = SpeedModes().toggleSnail(); assertTrue(m.snail); assertEquals(64L * 1024, m.effectiveBytesPerSecond)
        assertNull(m.toggleSnail().effectiveBytesPerSecond); assertNull(m.copy(limiterOn = false).effectiveBytesPerSecond)
        assertEquals(m, SpeedModes.decode(m.encode()))
    }

    @Test fun encryptedBackupRoundTripAndTamperDetection() {
        val packed = BackupSections.pack(linkedMapOf(BackupSections.DOWNLOADS to "{\"a\":1}\n== fake 3\nabc", BackupSections.CATEGORIES to "فئة"), 42)
        val enc = BackupCrypto.encrypt(packed, "correct horse".toCharArray(), rounds = 12_000)
        assertTrue(BackupCrypto.isEncrypted(enc)); assertFalse(BackupCrypto.isEncrypted(packed))
        val u = BackupSections.unpack(BackupCrypto.decrypt(enc, "correct horse".toCharArray()))
        assertEquals(42, u.createdAtMillis); assertEquals("{\"a\":1}\n== fake 3\nabc", u.sections[BackupSections.DOWNLOADS]); assertEquals("فئة", u.sections[BackupSections.CATEGORIES])
        assertEquals(setOf(BackupSections.CATEGORIES), BackupSections.select(u, setOf(BackupSections.CATEGORIES, BackupSections.NAMING)).keys)
        try { BackupCrypto.decrypt(enc, "wrong horse!".toCharArray()); fail() } catch (e: BadBackupException) {}
        val bad = enc.clone(); bad[bad.size - 1] = (bad[bad.size - 1] + 1).toByte()
        try { BackupCrypto.decrypt(bad, "correct horse".toCharArray()); fail() } catch (e: BadBackupException) {}
        val hdr = enc.clone(); hdr[10] = (hdr[10] + 1).toByte()
        try { BackupCrypto.decrypt(hdr, "correct horse".toCharArray()); fail() } catch (e: BadBackupException) {}
        try { BackupCrypto.encrypt(packed, "short".toCharArray()); fail() } catch (e: IllegalArgumentException) {}
        assertArrayEquals(enc, BackupCrypto.dearmor("text before\n" + BackupCrypto.armor(enc) + "\nafter"))
        assertNull(BackupCrypto.dearmor("nothing"))
        try { BackupSections.unpack("junk".toByteArray()); fail() } catch (e: BadBackupException) {}
    }

    @Test fun backupScheduleAndRetention() {
        val day = 86_400_000L
        val s = BackupSchedule(enabled = true, everyDays = 7, keepCount = 2, keepDays = 30)
        assertTrue(s.isDue(null, 0, true)); assertFalse(s.isDue(null, 0, false)); assertFalse(s.isDue(100 * day, 103 * day, true)); assertTrue(s.isDue(100 * day, 107 * day, true))
        assertEquals(listOf("c", "d"), s.toDelete(mapOf("a" to 100 * day, "b" to 99 * day, "c" to 98 * day, "d" to 10 * day), 101 * day))
        assertEquals(emptyList<String>(), s.toDelete(mapOf("old" to 1L), 500 * day))
        assertEquals("powerfast-backup-19700101-0000.pfbk", s.fileName(0, true))
    }

    @Test fun fileBrowserStaysInsideRootAndDeletesSafely() {
        val root = java.nio.file.Files.createTempDirectory("pfroot").toFile()
        val outside = java.nio.file.Files.createTempDirectory("pfout").toFile()
        try {
            File(root, "b10.txt").writeText("12345"); File(root, "b2.txt").writeText("1"); File(root, ".hidden").writeText("h"); File(root, "dir").mkdir(); File(root, "dir/in.part").writeText("xx")
            File(outside, "keep.txt").writeText("k")
            assertEquals(listOf("dir", "b2.txt", "b10.txt"), FileBrowser.list(root).map { it.name })
            assertEquals(listOf("dir", ".hidden", "b2.txt", "b10.txt"), FileBrowser.list(root, showHidden = true).map { it.name })
            assertEquals(listOf("dir", "b10.txt", "b2.txt"), FileBrowser.list(root, sort = FileBrowser.Sort.SIZE, ascending = false).map { it.name })
            assertTrue(FileBrowser.isInside(root, File(root, "dir/in.part"))); assertFalse(FileBrowser.isInside(root, File(root, "../" + outside.name + "/keep.txt")))
            assertNull(FileBrowser.rename(root, File(root, "b2.txt"), "../x")); assertNull(FileBrowser.rename(root, File(root, "b2.txt"), "b10.txt"))
            assertEquals("c.txt", FileBrowser.rename(root, File(root, "b2.txt"), "c.txt")!!.name)
            val r = FileBrowser.delete(root, listOf(File(root, "dir"), File(outside, "keep.txt"), root))
            assertEquals(1, r.deleted); assertEquals(2, r.failed.size); assertTrue(File(outside, "keep.txt").exists()); assertTrue(root.exists()); assertFalse(File(root, "dir").exists())
            assertTrue(HiddenFolder.setHidden(root, true)); assertTrue(HiddenFolder.isHidden(root)); assertTrue(HiddenFolder.setHidden(root, false)); assertFalse(HiddenFolder.isHidden(root))
            assertEquals(listOf("b10.txt"), FileBrowser.extraneous(root, setOf("c.txt", ".hidden")).map { it.name })
        } finally { root.deleteRecursively(); outside.deleteRecursively() }
    }

    @Test fun tempFilesMovesAndStorage() {
        val root = java.nio.file.Files.createTempDirectory("pftmp").toFile()
        try {
            File(root, "a.zip.part").writeBytes(ByteArray(10)); File(root, "b.iso.part").writeBytes(ByteArray(30)); File(root, "c.txt").writeText("x")
            val s = TempFiles.scan(listOf(root), setOf(".part"), setOf("b.iso"))
            assertEquals(40, s.totalBytes); assertEquals(10, s.clearableBytes)
            assertEquals(10, TempFiles.clear(s)); assertTrue(File(root, "b.iso.part").exists()); assertFalse(File(root, "a.zip.part").exists())
            val dest = File(root, "moved"); File(dest, "c.txt").also { dest.mkdirs() }.writeText("old")
            val moved = FileMoves.move(File(root, "c.txt"), dest) { n, ex -> NameSanitizer.unique(n, ex) }!!
            assertEquals("c (2).txt", moved.name); assertEquals("x", moved.readText()); assertFalse(File(root, "c.txt").exists())
            val t = FileMoves.serverTimeMillis("Wed, 25 Nov 2026 10:15:00 GMT", 1_800_000_000_000L)!!
            assertEquals(1_795_601_700_000L, t); assertTrue(FileMoves.applyServerTime(moved, "Wed, 25 Nov 2026 10:15:00 GMT", 1_800_000_000_000L)); assertEquals(t, moved.lastModified())
            assertNull(FileMoves.serverTimeMillis("yesterday", 0)); assertNull(FileMoves.serverTimeMillis("Wed, 25 Nov 2026 10:15:00 GMT", 0))
        } finally { root.deleteRecursively() }
        val v = StorageInfo.Volume("sd", "SD", 1000, 100, true, true)
        assertEquals(0.9f, v.usedFraction, 0.001f)
        assertEquals(StorageInfo.Level.CRITICAL, StorageInfo.level(v, 200L shl 20))
        assertEquals(StorageInfo.Change(listOf("sd"), listOf("usb")), StorageInfo.diff(setOf("int", "sd"), setOf("int", "usb")))
    }
}
