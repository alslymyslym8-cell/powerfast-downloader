package com.powerfast.mdmui

import com.powerfast.mdm.MdmQueue
import com.powerfast.mdm.MdmSnapshot
import com.powerfast.mdm.MdmVideo
import com.powerfast.mdm.MdmVideoChoice
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
import com.powerfast.model.NetworkRule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MdmLogicTest {
    private fun item(id: Long, state: DownloadState, total: Long? = 1000, done: Long = 0, speed: Long = 0, eta: Long? = null, error: String? = null, name: String = "f$id.bin") =
        DownloadItem(
            id = id, url = "https://example.com/$id", fileName = name, mimeType = null, totalBytes = total, downloadedBytes = done,
            bytesPerSecond = speed, etaSeconds = eta, state = state, failure = if (state == DownloadState.FAILED) FailureKind.UNKNOWN else null,
            failureDetail = error, resumable = true, connections = 0, segments = emptyList(), queuePosition = 0, networkRule = NetworkRule.ANY,
            destinationLabel = "", createdAtMillis = 0, completedAtMillis = null, checksum = null, checksumVerified = null,
        )

    private fun snap(items: List<DownloadItem>, queues: List<MdmQueue> = emptyList()) = MdmSnapshot(items, 0, queues, emptyList(), null)

    // ---- rows ----

    @Test
    fun `a running row has progress speed eta and can be paused`() {
        val r = MdmRows.row(item(1, DownloadState.RUNNING, total = 1000, done = 250, speed = 50, eta = 15))
        assertEquals(0.25f, r.fraction)
        assertEquals(25, r.percent)
        assertEquals(50L, r.bytesPerSecond)
        assertEquals(15L, r.etaSeconds)
        assertTrue(r.canPause)
        assertFalse(r.canStart)
        assertFalse(r.canRedownload)
        assertNull(r.error)
    }

    @Test
    fun `speed and eta are shown only while running and an unknown size has no fraction`() {
        val paused = MdmRows.row(item(1, DownloadState.PAUSED, total = null, done = 10, speed = 99, eta = 5))
        assertNull(paused.fraction)
        assertNull(paused.percent)
        assertEquals(0L, paused.bytesPerSecond)
        assertNull(paused.etaSeconds)
        assertTrue(paused.canStart)
        assertNull(MdmRows.row(item(2, DownloadState.RUNNING, total = 0, done = 10)).fraction)
        assertEquals(1f, MdmRows.row(item(3, DownloadState.RUNNING, total = 10, done = 50)).fraction)
    }

    @Test
    fun `a failed row shows the engine's error and can be started or downloaded again - a completed one is full`() {
        val failed = MdmRows.row(item(1, DownloadState.FAILED, error = "HTTP 404"))
        assertEquals("HTTP 404", failed.error)
        assertTrue(failed.canStart && failed.canRedownload && !failed.canPause)
        val done = MdmRows.row(item(2, DownloadState.COMPLETED, total = null, done = 5, error = "stale"))
        assertEquals(1f, done.fraction)
        assertNull(done.error)
        assertTrue(done.canRedownload && !done.canStart && !done.canPause)
    }

    @Test
    fun `rows keep the engine's order use the address for a nameless item and leave out items without an id`() {
        val rows = MdmRows.rows(snap(listOf(item(5, DownloadState.QUEUED), item(-1, DownloadState.QUEUED), item(2, DownloadState.PAUSED, name = " "))))
        assertEquals(listOf(5L, 2L), rows.map { it.id })
        assertEquals("https://example.com/2", rows[1].name)
        assertTrue(MdmRows.rows(null).isEmpty())
    }

    @Test
    fun `active means transferring or queued in a running queue`() {
        val items = listOf(item(1, DownloadState.RUNNING), item(2, DownloadState.QUEUED), item(3, DownloadState.QUEUED), item(4, DownloadState.PAUSED), item(5, DownloadState.COMPLETED))
        assertEquals(1, MdmRows.activeCount(snap(items)))
        assertEquals(1, MdmRows.activeCount(snap(items, listOf(MdmQueue("", false, listOf(2, 3))))))
        assertEquals(2, MdmRows.activeCount(snap(items, listOf(MdmQueue("", true, listOf(2)), MdmQueue("night", false, listOf(3))))))
        assertEquals(0, MdmRows.activeCount(null))
        assertTrue(MdmRows.hasFinished(snap(items)))
        assertFalse(MdmRows.hasFinished(snap(items.take(4))))
    }

    // ---- format ----

    @Test
    fun `sizes are formatted as in the app`() {
        assertEquals("0 B", MdmFormat.bytes(-5))
        assertEquals("1023 B", MdmFormat.bytes(1023))
        assertEquals("1 KB", MdmFormat.bytes(1024))
        assertEquals("1.5 MB", MdmFormat.bytes(1024 * 1024 * 3 / 2))
        assertEquals("150 MB", MdmFormat.bytes(150L * 1024 * 1024))
        assertEquals("2.0 GB", MdmFormat.bytes(2L * 1024 * 1024 * 1024))
        assertEquals("250 B / 1000 B", MdmFormat.progress(MdmRows.row(item(1, DownloadState.RUNNING, done = 250))))
        assertEquals("250 B", MdmFormat.progress(MdmRows.row(item(1, DownloadState.RUNNING, total = null, done = 250))))
    }

    @Test
    fun `eta picks the unit`() {
        assertEquals(MdmFormat.Eta(MdmFormat.EtaUnit.SECONDS, 59), MdmFormat.eta(59))
        assertEquals(MdmFormat.Eta(MdmFormat.EtaUnit.MINUTES, 2), MdmFormat.eta(61))
        assertEquals(MdmFormat.Eta(MdmFormat.EtaUnit.HOURS, 1, 1), MdmFormat.eta(3660))
        assertEquals(MdmFormat.Eta(MdmFormat.EtaUnit.DAYS, 1, 2), MdmFormat.eta(86_400 + 7200))
        assertEquals(MdmFormat.Eta(MdmFormat.EtaUnit.SECONDS, 0), MdmFormat.eta(-3))
    }

    // ---- links ----

    @Test
    fun `the add field takes http https ftp and magnet links only`() {
        assertEquals(MdmLinks.Kind.HTTP, MdmLinks.kind(" https://example.com/a.zip "))
        assertEquals(MdmLinks.Kind.HTTP, MdmLinks.kind("HTTP://example.com"))
        assertEquals(MdmLinks.Kind.FTP, MdmLinks.kind("ftp://host/file"))
        assertEquals(MdmLinks.Kind.MAGNET, MdmLinks.kind("magnet:?xt=urn:btih:abcdef"))
        for (bad in listOf("", "https://", "example.com/a", "file:///sdcard/a", "content://x", "javascript:alert(1)", "https://a b", "magnet:?dn=x", "https://a\nhttps://b")) {
            assertNull(bad, MdmLinks.kind(bad))
        }
        assertTrue(MdmLinks.isPage("https://example.com/watch?v=1"))
        assertFalse(MdmLinks.isPage("ftp://example.com/v"))
        assertFalse(MdmLinks.isPage("magnet:?xt=urn:btih:abc"))
    }

    @Test
    fun `a checksum is passed as the engine takes it`() {
        val sha = "a".repeat(64)
        assertEquals(MdmLinks.Checksum.None, MdmLinks.checksum("  "))
        assertEquals(MdmLinks.Checksum.Ok("sha256:$sha"), MdmLinks.checksum(sha.uppercase()))
        assertEquals(MdmLinks.Checksum.Ok("md5:" + "0".repeat(32)), MdmLinks.checksum("0".repeat(32)))
        assertEquals(MdmLinks.Checksum.Ok("sha1:" + "f".repeat(40)), MdmLinks.checksum("SHA1: " + "F".repeat(40)))
        assertEquals(MdmLinks.Checksum.Invalid, MdmLinks.checksum("abc"))
        assertEquals(MdmLinks.Checksum.Invalid, MdmLinks.checksum("sha256:xyz"))
        assertEquals(MdmLinks.Checksum.Invalid, MdmLinks.checksum("sha 256:" + sha))
    }

    @Test
    fun `the request carries a bare file name and the options`() {
        val r = MdmLinks.request(" https://example.com/a ", "../../etc/passwd", MdmLinks.checksum("b".repeat(64)), paused = true)
        assertEquals("https://example.com/a", r.url)
        assertEquals("passwd", r.fileName)
        assertEquals("sha256:" + "b".repeat(64), r.checksum)
        assertTrue(r.startPaused)
        assertNull(MdmLinks.request("https://example.com/a", " ", MdmLinks.Checksum.None, false).fileName)
        assertNull(MdmLinks.fileName("dir/.."))
        assertEquals("a.mp4", MdmLinks.fileName("C:\\x\\a.mp4"))
    }

    // ---- the protected-page gate ----

    @Test
    fun `a protected address is refused for both uses with the app's wording`() {
        val v = MdmPageVerdict.Protected("Protected content")
        assertEquals(MdmGate.Decision.RefuseProtected("Protected content"), MdmGate.decide(MdmGate.Use.VIDEO_LOOKUP, v))
        assertEquals(MdmGate.Decision.RefuseProtected("Protected content"), MdmGate.decide(MdmGate.Use.DIRECT_ADD, v))
    }

    @Test
    fun `an address that could not be classified is refused for a video look-up and allowed as a direct link`() {
        assertEquals(MdmGate.Decision.RefuseUnchecked, MdmGate.decide(MdmGate.Use.VIDEO_LOOKUP, MdmPageVerdict.Unknown()))
        assertEquals(MdmGate.Decision.Allow, MdmGate.decide(MdmGate.Use.DIRECT_ADD, MdmPageVerdict.Unknown()))
        assertEquals(MdmGate.Decision.Allow, MdmGate.decide(MdmGate.Use.VIDEO_LOOKUP, MdmPageVerdict.Clear))
        assertEquals(MdmGate.Decision.Allow, MdmGate.decide(MdmGate.Use.DIRECT_ADD, MdmPageVerdict.Clear))
    }

    @Test
    fun `the gate is asked for every video page and http link - not for ftp or magnet - and a throwing gate fails closed`(): Unit = runBlocking {
        val asked = mutableListOf<String>()
        val clear = MdmPageGate { asked += it; MdmPageVerdict.Clear }
        assertEquals(MdmGate.Decision.Allow, MdmGate.run(clear, MdmGate.Use.VIDEO_LOOKUP, " https://example.com/v "))
        assertEquals(MdmGate.Decision.Allow, MdmGate.run(clear, MdmGate.Use.DIRECT_ADD, "https://example.com/a.zip"))
        assertEquals(MdmGate.Decision.Allow, MdmGate.run(clear, MdmGate.Use.DIRECT_ADD, "ftp://example.com/a.zip"))
        assertEquals(MdmGate.Decision.Allow, MdmGate.run(clear, MdmGate.Use.DIRECT_ADD, "magnet:?xt=urn:btih:abc"))
        assertEquals(listOf("https://example.com/v", "https://example.com/a.zip"), asked)

        val drm = MdmPageGate { MdmPageVerdict.Protected("DRM") }
        assertEquals(MdmGate.Decision.RefuseProtected("DRM"), MdmGate.run(drm, MdmGate.Use.VIDEO_LOOKUP, "https://example.com/v"))
        assertEquals(MdmGate.Decision.RefuseProtected("DRM"), MdmGate.run(drm, MdmGate.Use.DIRECT_ADD, "https://example.com/v.mpd"))

        val broken = MdmPageGate { throw IllegalStateException("no network") }
        assertEquals(MdmGate.Decision.RefuseUnchecked, MdmGate.run(broken, MdmGate.Use.VIDEO_LOOKUP, "https://example.com/v"))
        assertEquals(MdmGate.Decision.Allow, MdmGate.run(broken, MdmGate.Use.DIRECT_ADD, "https://example.com/a.zip"))
    }

    // ---- video answers ----

    private fun video(state: String, token: String? = "t1", message: String? = null, choices: Int = 0) =
        MdmVideo(state, token, "Title", message, (0 until choices).map { MdmVideoChoice(it, "720p", null, false, false) }, emptyList())

    @Test
    fun `video answers are read as the engine sends them`() {
        assertEquals(MdmVideoOutcome.Pending("t1"), MdmVideoLogic.outcome(video("pending")))
        assertEquals(MdmVideoOutcome.Failed(null), MdmVideoLogic.outcome(video("pending", token = null)))
        val ready = video("ready", choices = 2)
        assertEquals(MdmVideoOutcome.Ready(ready), MdmVideoLogic.outcome(ready))
        assertEquals(MdmVideoOutcome.NoChoices, MdmVideoLogic.outcome(video("ready", choices = 0)))
        assertEquals(MdmVideoOutcome.NoHelper, MdmVideoLogic.outcome(video("failed", message = "no-ytdlp")))
        assertEquals(MdmVideoOutcome.NoChoices, MdmVideoLogic.outcome(video("failed", message = "no-choices")))
        assertEquals(MdmVideoOutcome.Failed(null), MdmVideoLogic.outcome(video("failed", message = "error")))
        assertEquals(MdmVideoOutcome.Failed("Unsupported URL"), MdmVideoLogic.outcome(video("failed", message = "Unsupported URL")))
        assertEquals(MdmVideoOutcome.Playlist, MdmVideoLogic.outcome(video("list")))
        assertEquals(MdmVideoOutcome.Busy, MdmVideoLogic.outcome(video("busy")))
        assertEquals(MdmVideoOutcome.Failed("gone"), MdmVideoLogic.outcome(video("gone")))
    }

    @Test
    fun `a helper error that names DRM is shown as protected content`() {
        assertEquals(MdmVideoOutcome.Protected, MdmVideoLogic.outcome(video("failed", message = "ERROR: This video is DRM protected")))
        assertEquals(MdmVideoOutcome.Protected, MdmVideoLogic.outcome(video("failed", message = "The requested site is known to use drm protection.")))
    }

    // ---- policy and polling ----

    @Test
    fun `the engine runs only when enabled and the app has no proxy`() {
        assertEquals(MdmHold.DISABLED, MdmPolicy.hold(false, MdmProxy.NONE))
        assertEquals(MdmHold.DISABLED, MdmPolicy.hold(false, MdmProxy.SET))
        assertEquals(MdmHold.PROXY_UNKNOWN, MdmPolicy.hold(true, MdmProxy.UNKNOWN))
        assertEquals(MdmHold.PROXY_SET, MdmPolicy.hold(true, MdmProxy.SET))
        assertEquals(MdmHold.NONE, MdmPolicy.hold(true, MdmProxy.NONE))
        assertEquals(MdmProxy.NONE, MdmPolicy.proxyOf(null))
        assertEquals(MdmProxy.NONE, MdmPolicy.proxyOf("  "))
        // A SOCKS5 proxy is given to the engine; every other kind, and one that cannot be read, holds it.
        assertEquals(MdmProxy.SOCKS5, MdmPolicy.proxyOf("socks5://127.0.0.1:9050"))
        assertEquals(MdmProxy.SET, MdmPolicy.proxyOf("http://127.0.0.1:8080"))
        assertEquals(MdmProxy.SET, MdmPolicy.proxyOf("socks4://127.0.0.1:1080"))
        assertEquals(MdmProxy.SET, MdmPolicy.proxyOf("nonsense"))
        assertEquals(MdmHold.NONE, MdmPolicy.hold(true, MdmProxy.SOCKS5))
        assertEquals(MdmHold.PROXY_SET, MdmPolicy.hold(true, MdmProxy.SOCKS5, canSet = false))
        assertEquals(MdmHold.DISABLED, MdmPolicy.hold(false, MdmProxy.SOCKS5))
    }

    @Test
    fun `the list is read fast when watched or active slowly when idle and not at all when stopped`() {
        assertNull(MdmPolling.intervalMs(running = false, observers = 3, active = 2))
        assertEquals(1_000L, MdmPolling.intervalMs(running = true, observers = 1, active = 0))
        assertEquals(1_000L, MdmPolling.intervalMs(running = true, observers = 0, active = 1))
        assertEquals(10_000L, MdmPolling.intervalMs(running = true, observers = 0, active = 0))
    }
}
