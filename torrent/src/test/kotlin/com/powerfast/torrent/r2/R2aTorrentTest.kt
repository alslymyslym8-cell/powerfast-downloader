package com.powerfast.torrent.r2

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class R2aTorrentTest {
    private val hex = "c12fe1c06bba254a9dc9f519b335aa7c1367a88a"

    @Test
    fun bareInfoHash() {
        assertEquals(BareInfoHash.Kind.V1_HEX, BareInfoHash.kind(" ${hex.uppercase()} ")); assertEquals(hex, BareInfoHash.v1Hex(hex.uppercase()))
        assertEquals(BareInfoHash.Kind.V1_BASE32, BareInfoHash.kind("YEX6DQDLXISUVHOJ6UM3GNNKPQJWPKEK")); assertEquals(hex, BareInfoHash.v1Hex("YEX6DQDLXISUVHOJ6UM3GNNKPQJWPKEK"))
        assertEquals(BareInfoHash.Kind.V2_HEX, BareInfoHash.kind("a".repeat(64))); assertNull(BareInfoHash.kind("hello")); assertNull(BareInfoHash.kind("g".repeat(40)))
        assertEquals("magnet:?xt=urn:btih:$hex&dn=My%20File&tr=udp%3A%2F%2Ft.example%3A6969", BareInfoHash.toMagnet(hex, listOf("udp://t.example:6969"), "My File"))
        assertEquals("magnet:?xt=urn:btmh:1220" + "a".repeat(64), BareInfoHash.toMagnet("A".repeat(64))); assertNull(BareInfoHash.toMagnet("nope"))
        assertEquals(15, MagnetOptions(metadataTimeoutSeconds = 1).normalized().metadataTimeoutSeconds)
    }

    @Test
    fun torrentFileDetectionAndArchive() {
        val head = "d8:announce30:http://tracker.example/announce4:infod6:lengthi5e4:name1:a12:piece lengthi16384eee".toByteArray()
        assertTrue(TorrentFiles.looksLikeTorrent("x.torrent", null, head)); assertTrue(TorrentFiles.looksLikeTorrent("download", "application/octet-stream", head))
        assertFalse(TorrentFiles.looksLikeTorrent("x.torrent", "application/x-bittorrent", "<html>".toByteArray())); assertFalse(TorrentFiles.looksLikeTorrent("x.torrent", null, ByteArray(0)))
        assertEquals(TorrentFiles.Follow.IGNORE, TorrentFiles.follow(TorrentFiles.Follow.ADD_AND_START, torrentsEnabled = false, userStartedDownload = true))
        assertEquals(TorrentFiles.Follow.ASK, TorrentFiles.follow(TorrentFiles.Follow.ADD_AND_START, true, userStartedDownload = false))
        assertEquals(TorrentFiles.Follow.ADD_AND_START, TorrentFiles.follow(TorrentFiles.Follow.ADD_AND_START, true, true))
        assertEquals("My_Show S01 (1080p).c12fe1c0.torrent", TorrentFiles.archiveName("My/Show S01 (1080p)", hex)); assertEquals("torrent.c12fe1c0.torrent", TorrentFiles.archiveName(null, hex))
        assertFalse(TorrentFiles.archiveName("../../etc/passwd", hex).contains('/'))
        assertEquals(listOf(TorrentFiles.ArchiveAction.COPY_TO_ARCHIVE, TorrentFiles.ArchiveAction.DELETE_SOURCE), TorrentFiles.afterAdd(true, true, true))
        assertEquals(listOf(TorrentFiles.ArchiveAction.KEEP_SOURCE), TorrentFiles.afterAdd(false, false, true))
    }

    @Test
    fun trackerEdits() {
        val text = "udp://a.example:6969/announce\nhttp://b.example/announce\n\n# comment\nhttps://c.example/announce\nws://web.example\nudp://noport.example/announce\nUDP://A.example:6969/announce/\n"
        val tiers = TrackerEdits.parseTiers(text)
        assertEquals(listOf(listOf("udp://a.example:6969/announce", "http://b.example/announce"), listOf("https://c.example/announce")), tiers)
        assertEquals(tiers, TrackerEdits.parseTiers(TrackerEdits.formatTiers(tiers)))
        val merged = TrackerEdits.merge(tiers, listOf(listOf("http://B.example/announce", "udp://d.example:1/announce"), listOf("bad")), isPrivate = false)
        assertEquals(3, merged.size); assertEquals(listOf("udp://d.example:1/announce"), merged[2])
        assertEquals(tiers, TrackerEdits.merge(tiers, listOf(listOf("udp://d.example:1/announce")), isPrivate = true))
        assertEquals(1, TrackerEdits.merge(emptyList(), listOf(listOf("udp://a.example:1/x", "udp://b.example:1/x")), false, maxTrackers = 1).flatten().size)
        assertEquals(tiers, TrackerEdits.replace(tiers, "udp://z.example:1/a", isPrivate = true)); assertEquals(listOf(listOf("udp://z.example:1/a")), TrackerEdits.replace(tiers, "udp://z.example:1/a", false))
        assertEquals(TrackerEdits.DuplicateAction.MERGE_TRACKERS, TrackerEdits.onDuplicate(true, true, false, listOf("udp://n.example:1/a"), tiers))
        assertEquals(TrackerEdits.DuplicateAction.ASK, TrackerEdits.onDuplicate(false, true, false, listOf("udp://n.example:1/a"), tiers))
        assertEquals(TrackerEdits.DuplicateAction.IGNORE, TrackerEdits.onDuplicate(true, true, false, listOf("http://b.example/announce"), tiers))
        assertEquals(TrackerEdits.DuplicateAction.IGNORE, TrackerEdits.onDuplicate(true, true, true, listOf("udp://n.example:1/a"), tiers))
        val sub = TrackerEdits.Subscription("https://lists.example/trackers.txt", refreshHours = 24, lastFetchedMillis = 0)
        assertFalse(TrackerEdits.subscriptionDue(sub, 23 * 3_600_000L)); assertTrue(TrackerEdits.subscriptionDue(sub, 24 * 3_600_000L)); assertFalse(TrackerEdits.subscriptionDue(sub.copy(url = "http://lists.example/t.txt"), Long.MAX_VALUE / 2))
        assertEquals(3, TrackerEdits.fromSubscriptionBody(text)!!.size); assertNull(TrackerEdits.fromSubscriptionBody("<html>error</html>")); assertNull(TrackerEdits.fromSubscriptionBody("nothing here"))
    }

    @Test
    fun tuningIsClampedAndMapped() {
        val t = TorrentTuning(dhtBootstrapNodes = listOf("router.example:6881", "bad node", "router.example:6881"), maxOpenFiles = 100_000, peerDscp = 999, announceIp = "not-an-ip;rm", hashingThreads = 99, announceToAllTrackers = true)
        val n = t.normalized()
        assertEquals(listOf("router.example:6881"), n.dhtBootstrapNodes); assertEquals(500, n.maxOpenFiles); assertEquals(63, n.peerDscp); assertEquals("", n.announceIp); assertEquals(4, n.hashingThreads)
        val m = t.toLibtorrent(dhtEnabled = true, proxied = false, anonymous = false)
        assertEquals("router.example:6881", m["dht_bootstrap_nodes"]); assertEquals(true, m["announce_to_all_trackers"]); assertEquals(500, m["file_pool_size"])
        assertEquals("", t.toLibtorrent(dhtEnabled = false, proxied = false, anonymous = false)["dht_bootstrap_nodes"])
        val ip = TorrentTuning(announceIp = "203.0.113.9")
        assertEquals("203.0.113.9", ip.toLibtorrent(true, false, false)["announce_ip"]); assertEquals("", ip.toLibtorrent(true, true, false)["announce_ip"]); assertEquals("", ip.toLibtorrent(true, false, true)["announce_ip"])
    }

    @Test
    fun privateV2AndWebTorrent() {
        assertEquals(PrivateTorrents.Discovery(false, false, false, false, false), PrivateTorrents.discovery(true, true, true, true, true))
        assertEquals(PrivateTorrents.Discovery(true, false, true, true, true), PrivateTorrents.discovery(false, true, false, true, true))
        assertEquals(V2Rules.Kind.HYBRID, V2Rules.kind("a", "b")); assertEquals(V2Rules.Kind.V2, V2Rules.kind(null, "b")); assertNull(V2Rules.kind(null, null))
        assertTrue(V2Rules.validPieceLength(V2Rules.Kind.V2, 16384)); assertFalse(V2Rules.validPieceLength(V2Rules.Kind.V2, 20000)); assertFalse(V2Rules.validPieceLength(V2Rules.Kind.HYBRID, 8192)); assertTrue(V2Rules.validPieceLength(V2Rules.Kind.V1, 20000))
        assertTrue(V2Rules.isPadFile(".pad/1234")); assertTrue(V2Rules.isPadFile("dir/_____padding_file_0_")); assertFalse(V2Rules.isPadFile("dir/file.pad"))
        assertTrue(V2Rules.sameTorrent("AA", null, "aa", "x")); assertTrue(V2Rules.sameTorrent(null, "v2", "q", "V2")); assertFalse(V2Rules.sameTorrent("a", null, null, "a"))
        assertNull(WebTorrentSupport.note(false, true)); assertTrue(WebTorrentSupport.note(true, false)!!.contains("only")); assertFalse(WebTorrentSupport.AVAILABLE)
    }

    @Test
    fun ipFilter() {
        val text = "# list\nBad Org: with colon:1.2.3.0-1.2.3.255\nOther:1.2.4.0-1.2.4.10\n010.000.000.000 - 010.255.255.255 , 000 , private\n5.5.5.0 - 5.5.5.255 , 200 , allowed range\n192.0.2.0/24\nsingle:8.8.8.8\nrubbish line\nrev:9.9.9.9-9.9.9.1\n"
        val p = IpFilter.parse(text)
        assertEquals(2, p.badLines); assertEquals(4, p.filter.rangeCount) // 1.2.3.0-1.2.4.10 merged
        val f = p.filter
        assertTrue(f.blocked("1.2.3.77")); assertTrue(f.blocked("1.2.4.10")); assertFalse(f.blocked("1.2.4.11")); assertTrue(f.blocked("10.200.1.1")); assertFalse(f.blocked("11.0.0.0"))
        assertFalse(f.blocked("5.5.5.5")); assertTrue(f.blocked("192.0.2.255")); assertFalse(f.blocked("192.0.3.0")); assertTrue(f.blocked("8.8.8.8")); assertFalse(f.blocked("8.8.8.9"))
        assertFalse(f.blocked("0.0.0.1")); assertFalse(f.blocked("not an ip")); assertFalse(f.blocked("2001:db8::1"))
        assertEquals("1.2.3.0" to "1.2.4.10", f.ranges()[0]); assertEquals(0, IpFilter.parse("").filter.rangeCount); assertFalse(IpFilter.parse("").filter.blocked("1.1.1.1"))
    }

    @Test
    fun firstLastAndStreaming() {
        val files = listOf(FirstLastPieces.FileSpan(0, 0, 10_000, true, "a/movie.mkv"), FirstLastPieces.FileSpan(1, 10_000, 500, true, "a/readme.txt"), FirstLastPieces.FileSpan(2, 10_500, 4_000, false, "a/skip.mp4"), FirstLastPieces.FileSpan(3, 14_500, 300, true, "a/s.mp3"))
        assertEquals(setOf(0, 1, 8, 9, 14), FirstLastPieces.pieces(files, 1000, headBytes = 2000, tailBytes = 1500))
        assertEquals(setOf(0, 1, 8, 9, 10, 14), FirstLastPieces.pieces(files, 1000, 2000, 1500, mediaOnly = false))
        assertTrue(FirstLastPieces.isMedia("X.MP4")); assertFalse(FirstLastPieces.isMedia("x.zip"))
        val have = setOf(5, 6, 8)
        val d = StreamingWindow.deadlines(fileOffset = 500, fileSize = 9_000, readPosition = 4_600, pieceLength = 1000, windowPieces = 4, urgent = 2) { it in have }
        assertEquals(listOf(7, 9), d.map { it.piece }); assertEquals(listOf(500, 750), d.map { it.deadlineMs })
        assertEquals(1_900L, StreamingWindow.readable(500, 9_000, 4_600, 1000) { it in have }) // pieces 5,6 → file bytes up to 6500
        assertEquals(0L, StreamingWindow.readable(500, 9_000, 0, 1000) { it in have }); assertEquals(0L, StreamingWindow.readable(500, 9_000, 9_000, 1000) { true })
        assertEquals(9_000L, StreamingWindow.readable(500, 9_000, 0, 1000) { true })
        assertTrue(StreamingWindow.canStart(0, 5_000, 1000, { it in setOf(0, 1, 4) }, headBytes = 2000)); assertFalse(StreamingWindow.canStart(0, 5_000, 1000, { it in setOf(0, 1) }, headBytes = 2000))
        assertTrue(StreamingWindow.deadlines(0, 100, 100, 10).isEmpty())
    }

    @Test
    fun fileOps() {
        val others = listOf("dir/a.mkv", "dir/b.mkv")
        assertEquals(TorrentFileOps.Rename.Ok("dir/c.mkv"), TorrentFileOps.rename("dir/a.mkv", " c.mkv ", others)); assertEquals(TorrentFileOps.Rename.Ok("dir/A.mkv"), TorrentFileOps.rename("dir/a.mkv", "A.mkv", others))
        assertTrue(TorrentFileOps.rename("dir/a.mkv", "B.MKV", others) is TorrentFileOps.Rename.Rejected); assertTrue(TorrentFileOps.rename("dir/a.mkv", "../x", others) is TorrentFileOps.Rename.Rejected)
        assertTrue(TorrentFileOps.rename("dir/a.mkv", "..", others) is TorrentFileOps.Rename.Rejected); assertTrue(TorrentFileOps.rename("dir/a.mkv", "x.", others) is TorrentFileOps.Rename.Rejected)
        assertTrue(TorrentFileOps.rename("a", "n".repeat(300), emptyList()) is TorrentFileOps.Rename.Rejected); assertEquals(TorrentFileOps.Rename.Ok("new"), TorrentFileOps.rename("a", "new", emptyList()))
        val root = File("/data/torrents/Show")
        assertTrue(TorrentFileOps.contained(root, "s1/e1.mkv")); assertFalse(TorrentFileOps.contained(root, "../other/e1.mkv")); assertFalse(TorrentFileOps.contained(root, "/etc/passwd")); assertFalse(TorrentFileOps.contained(root, "a/../../x")); assertFalse(TorrentFileOps.contained(root, ""))
        val st = listOf(TorrentFileOps.FileState("s1/e1.mkv", true, 100, 100), TorrentFileOps.FileState("s1/e2.mkv", false, 100, 30), TorrentFileOps.FileState("s1/extra/n.nfo", false, 10, 10), TorrentFileOps.FileState("../evil", false, 10, 1))
        assertEquals(listOf("s1/e2.mkv"), TorrentFileOps.unselectedToRemove(st, root))
        val plan = TorrentFileOps.removalPlan(st, root, singleFile = false)
        assertEquals(listOf("s1/e1.mkv", "s1/e2.mkv", "s1/extra/n.nfo"), plan.deleteFiles); assertEquals(listOf("s1/extra", "s1"), plan.deleteEmptyDirs); assertEquals(listOf("../evil"), plan.skipped)
        val o = TorrentFileOps.IncompleteOptions(suffixEnabled = true)
        assertEquals("a/b.mkv.!pf", TorrentFileOps.workingName("a/b.mkv", false, o)); assertEquals("a/b.mkv", TorrentFileOps.workingName("a/b.mkv", true, o)); assertEquals("a/b.mkv", TorrentFileOps.finalName("a/b.mkv.!pf", o))
        assertEquals("a/b.mkv", TorrentFileOps.workingName("a/b.mkv", false, TorrentFileOps.IncompleteOptions()))
        assertEquals(TorrentFileOps.MoveVerdict.SAME_FOLDER, TorrentFileOps.checkMove(root, File("/data/torrents/x/../Show"), 1, true, 0, true)); assertEquals(TorrentFileOps.MoveVerdict.INSIDE_ITSELF, TorrentFileOps.checkMove(root, File(root, "sub"), 1, true, 0, true))
        assertEquals(TorrentFileOps.MoveVerdict.NOT_ENOUGH_SPACE, TorrentFileOps.checkMove(root, File("/sd/Show"), 100, false, 99, true)); assertEquals(TorrentFileOps.MoveVerdict.OK, TorrentFileOps.checkMove(root, File("/data/x"), 100, true, 5, true))
        assertEquals(TorrentFileOps.MoveVerdict.TARGET_NOT_WRITABLE, TorrentFileOps.checkMove(root, File("/sd/Show"), 100, false, 999, false))
        assertEquals(TorrentFileOps.StorageRoute.APP_FOLDER_THEN_PUBLISH, TorrentFileOps.storageRoute(true, false)); assertEquals(TorrentFileOps.StorageRoute.DIRECT_PATH, TorrentFileOps.storageRoute(false, false))
        assertEquals(150L, TorrentFileOps.spaceNeeded(100, 50, TorrentFileOps.StorageRoute.APP_FOLDER_THEN_PUBLISH)); assertEquals(100L, TorrentFileOps.spaceNeeded(100, 50, TorrentFileOps.StorageRoute.DIRECT_PATH))
    }

    @Test
    fun runtimeRules() {
        assertTrue(TorrentRuntimeRules.stopAtZeroSpeed(true, 1900, 30, 0, 0.4f, 0.5f)); assertFalse(TorrentRuntimeRules.stopAtZeroSpeed(true, 1700, 30, 0, 0.4f, 0.5f))
        assertFalse(TorrentRuntimeRules.stopAtZeroSpeed(false, 9999, 30, 0, 0f, 0.5f)); assertFalse(TorrentRuntimeRules.stopAtZeroSpeed(true, 9999, 30, 0, 0f, 1f)); assertFalse(TorrentRuntimeRules.stopAtZeroSpeed(true, 9999, 30, 2, 1.5f, 0.5f))
        assertTrue(TorrentRuntimeRules.modeAllowed(TorrentRuntimeRules.Mode.SEED_MODE, true, true, false, false)); assertFalse(TorrentRuntimeRules.modeAllowed(TorrentRuntimeRules.Mode.SEED_MODE, true, false, false, false))
        assertFalse(TorrentRuntimeRules.modeAllowed(TorrentRuntimeRules.Mode.SHARE_MODE, true, false, true, false)); assertFalse(TorrentRuntimeRules.modeAllowed(TorrentRuntimeRules.Mode.SHARE_MODE, true, false, false, true)); assertTrue(TorrentRuntimeRules.modeAllowed(TorrentRuntimeRules.Mode.SHARE_MODE, true, false, false, false))
        assertEquals(TorrentRuntimeRules.Slots(3, 5, 8), TorrentRuntimeRules.slots(3, 5, false)); assertEquals(TorrentRuntimeRules.Slots(3, 5, 3), TorrentRuntimeRules.slots(3, 5, true))
        assertEquals(listOf(TorrentRuntimeRules.HookAction.NOTIFY, TorrentRuntimeRules.HookAction.MEDIA_RESCAN), TorrentRuntimeRules.hookActions(listOf("notify", "run /sdcard/x.sh", "MEDIA_RESCAN", "notify"), true))
        assertTrue(TorrentRuntimeRules.hookActions(listOf("notify"), hashCheckPassed = false).isEmpty())
        val full = TorrentRuntimeRules.Power(false, 80, false)
        assertEquals(TorrentRuntimeRules.Gate.RUN, TorrentRuntimeRules.gate(true, false, false, full, false, 20)); assertEquals(TorrentRuntimeRules.Gate.PAUSE_NETWORK, TorrentRuntimeRules.gate(false, false, false, full, false, 20))
        assertEquals(TorrentRuntimeRules.Gate.PAUSE_BATTERY, TorrentRuntimeRules.gate(true, false, false, full, true, 20)); assertEquals(TorrentRuntimeRules.Gate.PAUSE_BATTERY, TorrentRuntimeRules.gate(true, false, false, full.copy(batteryPercent = 10), false, 20))
        assertEquals(TorrentRuntimeRules.Gate.RUN, TorrentRuntimeRules.gate(true, false, false, TorrentRuntimeRules.Power(true, 5, true), true, 20)); assertEquals(TorrentRuntimeRules.Gate.DOWNLOAD_ONLY, TorrentRuntimeRules.gate(true, true, false, full, false, 20))
        assertEquals(TorrentRuntimeRules.Gate.DOWNLOAD_ONLY, TorrentRuntimeRules.gate(true, false, false, full.copy(powerSaveMode = true), false, 20))
        assertEquals(50L, TorrentRuntimeRules.lastSeenComplete(10, 1, 0.2f, 50)); assertEquals(50L, TorrentRuntimeRules.lastSeenComplete(null, 0, 1.0f, 50)); assertEquals(10L, TorrentRuntimeRules.lastSeenComplete(10, 0, 0.9f, 50)); assertNull(TorrentRuntimeRules.lastSeenComplete(null, 0, 0f, 50))
        assertEquals("1.50", TorrentRuntimeRules.availabilityText(1.5f))
        assertEquals("https://s.example/?q=ubuntu+24.04+iso", TorrentRuntimeRules.searchUrl("https://s.example/?q=%s", " ubuntu 24.04 iso ")); assertNull(TorrentRuntimeRules.searchUrl("https://s.example/", "x")); assertNull(TorrentRuntimeRules.searchUrl("javascript:%s", "x"))
    }

    @Test
    fun feedRules() {
        val c = FeedRules.compile(FeedRules.Filter(include = "ubuntu.*(iso|img)", exclude = "beta|daily", minBytes = 100, maxBytes = 1000)) as FeedRules.Compiled.Ok
        assertTrue(FeedRules.matches(c, "Ubuntu 24.04 desktop ISO", 500)); assertFalse(FeedRules.matches(c, "Ubuntu 24.10 BETA iso", 500)); assertFalse(FeedRules.matches(c, "Fedora iso", 500))
        assertFalse(FeedRules.matches(c, "ubuntu iso", 50)); assertFalse(FeedRules.matches(c, "ubuntu iso", 5000)); assertTrue(FeedRules.matches(c, "ubuntu iso"))
        assertFalse(FeedRules.matches(FeedRules.compile(FeedRules.Filter(include = "ubuntu", caseSensitive = true)) as FeedRules.Compiled.Ok, "Ubuntu"))
        assertTrue(FeedRules.matches(FeedRules.compile(FeedRules.Filter()) as FeedRules.Compiled.Ok, "anything"))
        assertTrue(FeedRules.compile(FeedRules.Filter(include = "(unclosed")) is FeedRules.Compiled.Bad); assertTrue(FeedRules.compile(FeedRules.Filter(exclude = "a".repeat(501))) is FeedRules.Compiled.Bad)
        assertEquals(15, FeedRules.refreshMinutes(1)); assertEquals(60, FeedRules.refreshMinutes(60, 30)); assertEquals(120, FeedRules.refreshMinutes(60, 120)); assertEquals(FeedRules.MAX_REFRESH_MINUTES, FeedRules.refreshMinutes(Int.MAX_VALUE))
        assertEquals(3_600_000L, FeedRules.nextRefreshMillis(0, 60)); assertEquals(14_400_000L, FeedRules.nextRefreshMillis(0, 60, failures = 2)); assertEquals(86_400_000L, FeedRules.nextRefreshMillis(0, 60, failures = 9))
        assertEquals(listOf("g1" to "l1", null to "l3"), FeedRules.fresh(listOf("g1" to "l1", "g1" to "l1b", "g2" to "l2", null to "l3", "" to "l3"), setOf("g2")))
    }
}
