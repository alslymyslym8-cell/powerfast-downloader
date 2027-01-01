package com.powerfast.downloader.ui.inc3

import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId

class ListLogicTest {
    private val utc = ZoneId.of("UTC")
    private val day = 86_400_000L
    private val now = 100 * day + 3_600_000L

    private fun item(
        id: Long, name: String, size: Long? = 100, done: Long = 0, pos: Int = id.toInt(), created: Long = now,
        state: DownloadState = DownloadState.QUEUED, mime: String? = null, started: Long? = null, completed: Long? = null,
    ) = DownloadItem(
        id = id, url = "https://a.example/$name", fileName = name, mimeType = mime, totalBytes = size, downloadedBytes = done,
        bytesPerSecond = 0, etaSeconds = null, state = state, failure = null, failureDetail = null, resumable = true,
        connections = 4, segments = emptyList(), queuePosition = pos, networkRule = NetworkRule.ANY, destinationLabel = "Download/PowerFast",
        createdAtMillis = created, completedAtMillis = completed, checksum = null, checksumVerified = null, startedAtMillis = started,
    )

    @Test
    fun fileKinds() {
        assertEquals(FileKind.VIDEO, FileKind.of("Film.MKV", null))
        assertEquals(FileKind.ARCHIVE, FileKind.of("a.tar.gz", null))
        assertEquals(FileKind.AUDIO, FileKind.of("noext", "audio/mpeg; q=1"))
        assertEquals(FileKind.DOCUMENT, FileKind.of("ملف", "application/pdf"))
        assertEquals(FileKind.OTHER, FileKind.of(".hidden", null))
        assertEquals(FileKind.APP, FileKind.of("x.apk", "application/octet-stream"))
    }

    @Test
    fun sortsByEveryKeyAndKeepsQueueOrderForTies() {
        val items = listOf(
            item(1, "b.zip", size = 300, done = 30),
            item(2, "A.mp4", size = 100, done = 90, created = now - day),
            item(3, "c.pdf", size = null),
            item(4, "a.mp4", size = 100, done = 90, created = now - 2 * day),
        )
        fun ids(q: ListQuery) = ListLogic.apply(items, q, now, utc).map { it.id }
        assertEquals(listOf(1L, 2L, 3L, 4L), ids(ListQuery()))
        assertEquals(listOf(2L, 4L, 1L, 3L), ids(ListQuery(SortKey.NAME)))
        assertEquals(listOf(3L, 2L, 4L, 1L), ids(ListQuery(SortKey.SIZE)))
        assertEquals(listOf(1L, 2L, 4L, 3L), ids(ListQuery(SortKey.SIZE, descending = true)))
        assertEquals(listOf(4L, 2L, 1L, 3L), ids(ListQuery(SortKey.ADDED)))
        assertEquals(listOf(2L, 4L, 1L, 3L), ids(ListQuery(SortKey.PROGRESS, descending = true)))
        assertEquals(listOf(2L, 4L, 3L, 1L), ids(ListQuery(SortKey.TYPE)))
    }

    @Test
    fun filtersByTypeAndDate() {
        val items = listOf(
            item(1, "a.mp4"), item(2, "b.zip", created = now - 3 * day), item(3, "c.mp3", created = now - 20 * day),
            item(4, "d.mkv", created = now - 40 * day),
        )
        fun ids(q: ListQuery) = ListLogic.apply(items, q, now, utc).map { it.id }
        assertEquals(listOf(1L, 4L), ids(ListQuery(kinds = setOf(FileKind.VIDEO))))
        assertEquals(listOf(1L), ids(ListQuery(date = DateFilter.TODAY)))
        assertEquals(listOf(1L, 2L), ids(ListQuery(date = DateFilter.WEEK)))
        assertEquals(listOf(1L, 2L, 3L), ids(ListQuery(date = DateFilter.MONTH)))
        assertEquals(listOf(1L), ids(ListQuery(kinds = setOf(FileKind.VIDEO, FileKind.AUDIO), date = DateFilter.WEEK)))
        assertTrue(ListQuery().isDefault)
        assertEquals(2, ListQuery(kinds = setOf(FileKind.APP), date = DateFilter.TODAY).filterCount)
        assertFalse(ListQuery(SortKey.NAME).isDefault)
    }

    @Test
    fun dateFilterUsesCalendarDays() {
        // 23:30 yesterday is not "today" even though it is less than 24 hours ago.
        val lateYesterday = 100 * day - 1_800_000L
        assertFalse(ListLogic.matchesDate(lateYesterday, DateFilter.TODAY, now, utc))
        assertTrue(ListLogic.matchesDate(lateYesterday, DateFilter.WEEK, now, utc))
        assertFalse(ListLogic.matchesDate(now + 2 * day, DateFilter.WEEK, now, utc))
    }

    @Test
    fun queueOrderSkipsFinishedAndIgnoresFilters() {
        val items = listOf(item(1, "c.zip"), item(2, "a.zip", state = DownloadState.COMPLETED), item(3, "b.mp4"))
        val order = ListLogic.queueOrderFor(items, ListQuery(SortKey.NAME, kinds = setOf(FileKind.VIDEO)), now, utc)
        assertEquals(listOf(3L, 1L), order)
    }

    @Test
    fun moveTargets() {
        val ids = listOf(10L, 20L, 30L)
        assertEquals(0, ListLogic.moveTarget(ids, 30, MoveTo.TOP))
        assertEquals(1, ListLogic.moveTarget(ids, 30, MoveTo.UP))
        assertEquals(2, ListLogic.moveTarget(ids, 20, MoveTo.DOWN))
        assertEquals(2, ListLogic.moveTarget(ids, 10, MoveTo.BOTTOM))
        assertNull(ListLogic.moveTarget(ids, 10, MoveTo.UP))
        assertNull(ListLogic.moveTarget(ids, 10, MoveTo.TOP))
        assertNull(ListLogic.moveTarget(ids, 30, MoveTo.DOWN))
        assertNull(ListLogic.moveTarget(ids, 99, MoveTo.TOP))
    }

    @Test
    fun averageSpeed() {
        assertEquals(50L, ListLogic.averageSpeed(item(1, "a", done = 500, started = now - 10_000), now))
        assertEquals(100L, ListLogic.averageSpeed(item(1, "a", done = 500, started = now - 10_000, completed = now - 5_000), now))
        assertNull(ListLogic.averageSpeed(item(1, "a", done = 500), now))
        assertNull(ListLogic.averageSpeed(item(1, "a", done = 0, started = now - 10_000), now))
        assertNull(ListLogic.averageSpeed(item(1, "a", done = 5, started = now), now))
    }

    @Test
    fun headerLines() {
        val (ok, bad) = ListLogic.parseHeaderLines("X-Token: abc\n\nAccept : text/html\nno colon\n: empty\nBad Name: v\nEmpty:\n")
        assertEquals(mapOf("X-Token" to "abc", "Accept" to "text/html"), ok)
        assertEquals(listOf("no colon", ": empty", "Bad Name: v", "Empty:"), bad)
        assertEquals("X-Token: abc\nAccept: text/html", ListLogic.headerLines(ok))
    }

    @Test
    fun hashCompare() {
        val h = "ab".repeat(32)
        assertEquals(true, ListLogic.hashMatches(h, "SHA-256: ${h.uppercase()}  file.zip"))
        assertEquals(false, ListLogic.hashMatches(h, "cd".repeat(32)))
        assertNull(ListLogic.hashMatches(h, "hello"))
        assertNull(ListLogic.hashMatches(h, null))
        assertEquals("00ff10", ListLogic.toHex(byteArrayOf(0, -1, 16)))
    }

    @Test
    fun unitStyles() {
        assertEquals("512 B", UnitFormat.bytes(512))
        assertEquals("1 KB", UnitFormat.bytes(2047))
        assertEquals("1.5 MB", UnitFormat.bytes(1_572_864))
        assertEquals("1.5 MiB", UnitFormat.bytes(1_572_864, iec = true))
        assertEquals("1.6 MB", UnitFormat.bytes(1_572_864, decimal = true))
        assertEquals("150 MB", UnitFormat.bytes(150L * 1024 * 1024))
        assertEquals("2.0 GB", UnitFormat.bytes(2L * 1024 * 1024 * 1024))
        assertEquals("0 B", UnitFormat.bytes(-5))
        assertEquals("800 bit", UnitFormat.bits(100))
        assertEquals("800 kbit", UnitFormat.bits(100_000))
        assertEquals("8.0 Mbit", UnitFormat.bits(1_000_000))
        assertEquals("1.60 Gbit", UnitFormat.bits(200_000_000))
    }

    @Test
    fun speedHistoryKeepsTheLastSamples() {
        val h = SpeedHistory(3)
        assertTrue(h.samples().isEmpty())
        assertEquals(0L, h.peak())
        h.add(1); h.add(2)
        assertEquals(listOf(1L, 2L), h.samples())
        h.add(3); h.add(4); h.add(-9)
        assertEquals(listOf(3L, 4L, 0L), h.samples())
        assertEquals(4L, h.peak())
    }

    @Test
    fun listPrefsRoundTripAndBadValues() {
        val p = ListPrefs(
            showSpeed = false, showStats = true, averageSpeed = true, sizeUnits = "decimal", speedInBits = true, showFab = false,
            barAtBottom = true, longPressMenu = false,
            query = ListQuery(SortKey.SIZE, true, setOf(FileKind.VIDEO, FileKind.APP), DateFilter.WEEK),
        )
        assertEquals(p, ListPrefs.fromMap(p.toMap()))
        assertEquals(ListPrefs(), ListPrefs.fromMap(emptyMap()))
        assertEquals(ListPrefs(), ListPrefs.fromMap(mapOf("sizeUnits" to "furlongs", "sort" to "COLOUR", "kinds" to "X,,Y", "showFab" to "maybe", "date" to null)))
    }

    @Test
    fun twoPaneFromWideScreens() {
        assertFalse(PaneLogic.twoPane(600))
        assertTrue(PaneLogic.twoPane(840))
        assertTrue(PaneLogic.listWeight(1300) < PaneLogic.listWeight(900))
    }
}

class RowMenuLogicTest {
    private fun item(id: Long, state: DownloadState) = DownloadItem(
        id = id, url = "https://a.example/f", fileName = "f.zip", mimeType = null, totalBytes = 10, downloadedBytes = 0,
        bytesPerSecond = 0, etaSeconds = null, state = state, failure = null, failureDetail = null, resumable = true,
        connections = 4, segments = emptyList(), queuePosition = id.toInt(), networkRule = NetworkRule.ANY, destinationLabel = "Download/PowerFast",
        createdAtMillis = 0, completedAtMillis = null, checksum = null, checksumVerified = null,
    )

    @Test
    fun finishedItemsGetFileActionsOnly() {
        val a = RowMenuLogic.actionsFor(item(1, DownloadState.COMPLETED), listOf(2L, 3L))
        assertTrue(a.containsAll(listOf(MenuAction.OPEN, MenuAction.OPEN_WITH, MenuAction.OPEN_FOLDER, MenuAction.SHARE_FILE, MenuAction.HASH, MenuAction.REDOWNLOAD)))
        assertFalse(MenuAction.EDIT in a)
        assertFalse(MenuAction.PAUSE in a)
        assertFalse(MenuAction.MOVE_UP in a)
        val missing = RowMenuLogic.actionsFor(item(1, DownloadState.COMPLETED), emptyList(), fileMissing = true)
        assertFalse(MenuAction.OPEN in missing)
        assertTrue(MenuAction.MOVE_PRIVATE in a)
        assertFalse(MenuAction.MOVE_PRIVATE in missing)
        assertTrue(MenuAction.REDOWNLOAD in missing)
        assertEquals(MenuAction.DELETE, missing.last())
    }

    @Test
    fun queueActionsFollowTheState() {
        val ids = listOf(1L, 2L, 3L)
        val first = RowMenuLogic.actionsFor(item(1, DownloadState.QUEUED), ids)
        assertTrue(MenuAction.FORCE_START in first && MenuAction.PAUSE in first && MenuAction.EDIT in first)
        assertFalse(MenuAction.MOVE_UP in first)
        assertTrue(MenuAction.MOVE_DOWN in first && MenuAction.MOVE_BOTTOM in first)
        val last = RowMenuLogic.actionsFor(item(3, DownloadState.PAUSED), ids)
        assertTrue(MenuAction.RESUME in last && MenuAction.MOVE_TOP in last)
        assertFalse(MenuAction.MOVE_DOWN in last)
        assertFalse(MenuAction.FORCE_START in last)
        val scheduled = RowMenuLogic.actionsFor(item(2, DownloadState.SCHEDULED), ids)
        assertTrue(MenuAction.START_NOW in scheduled)
        val failed = RowMenuLogic.actionsFor(item(2, DownloadState.FAILED), ids)
        assertTrue(MenuAction.RETRY in failed && MenuAction.REFRESH_LINK in failed && MenuAction.ADD_MIRROR in failed)
        assertFalse(MenuAction.START_NOW in failed)
        assertEquals(MoveTo.TOP, RowMenuLogic.moveOf(MenuAction.MOVE_TOP))
        assertNull(RowMenuLogic.moveOf(MenuAction.OPEN))
    }
}

class WhyLogicTest {
    @Test
    fun waitReasonsComeFirst() {
        assertEquals(WhyKind.PORTAL, WhyLogic.kindOf(DownloadState.WAITING_NETWORK, com.powerfast.model.WaitReason.CAPTIVE_PORTAL))
        assertEquals(WhyKind.LOW_SPACE, WhyLogic.kindOf(DownloadState.PAUSED, com.powerfast.model.WaitReason.LOW_SPACE))
        assertEquals(WhyKind.OUTSIDE_WINDOW, WhyLogic.kindOf(DownloadState.SCHEDULED, com.powerfast.model.WaitReason.OUTSIDE_WINDOW))
        assertEquals(WhyKind.HOST_LIMIT, WhyLogic.kindOf(DownloadState.QUEUED, com.powerfast.model.WaitReason.HOST_LIMIT))
        assertEquals(WhyKind.NO_NETWORK, WhyLogic.kindOf(DownloadState.WAITING_NETWORK, null))
        assertEquals(WhyKind.WAIT_WIFI, WhyLogic.kindOf(DownloadState.WAITING_WIFI, null))
        assertEquals(WhyKind.SCHEDULED, WhyLogic.kindOf(DownloadState.SCHEDULED, null))
        assertEquals(WhyKind.RETRYING, WhyLogic.kindOf(DownloadState.RETRYING, null))
        assertEquals(WhyKind.QUEUED, WhyLogic.kindOf(DownloadState.QUEUED, null))
        assertEquals(WhyKind.PAUSED_OTHER, WhyLogic.kindOf(DownloadState.PAUSED, com.powerfast.model.WaitReason.HOST_LIMIT))
    }

    @Test
    fun everyKindOffersAWayForward() {
        for (k in WhyKind.entries) assertTrue(k.name, WhyLogic.buttonsFor(k).isNotEmpty())
        assertEquals(WhyButton.START_NOW, WhyLogic.buttonsFor(WhyKind.OUTSIDE_WINDOW).first())
        assertEquals(WhyButton.FORCE_START, WhyLogic.buttonsFor(WhyKind.HOST_LIMIT).first())
        assertEquals(WhyButton.STORAGE, WhyLogic.buttonsFor(WhyKind.LOW_SPACE).first())
        assertFalse(WhyButton.START_NOW in WhyLogic.buttonsFor(WhyKind.WAIT_WIFI))
    }
}
