package com.powerfast.core.unique

import com.powerfast.core.engine.SegmentPlanner
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UniqueRulesTest {
    private val mib = 1L shl 20

    // ---- R04, R05 ----
    @Test fun `a refusal teaches a lower limit, and it is forgotten after a week`() {
        var now = 1_000L
        val m = HostMemory { now }
        assertEquals(8, m.connections("a.com", 8))
        m.refused("A.com", 8)
        assertEquals(7, m.cap("a.com"))
        m.refused("a.com", 3)
        assertEquals(2, m.connections("a.com", 8))
        m.refused("a.com", 6) // a later refusal with more connections does not raise the limit
        assertEquals(2, m.cap("a.com"))
        m.refused("a.com", 1)
        assertEquals(1, m.cap("a.com"))
        now += HostMemory.CAP_TTL_MS
        assertNull(m.cap("a.com"))
        assertEquals(8, m.connections("a.com", 8))
    }

    @Test fun `fewer connections are used when they are just as fast`() {
        val m = HostMemory()
        repeat(2) { m.measured("a.com", 8, 1000_000) }
        assertEquals(4, m.connections("a.com", 8)) // tries one step down
        repeat(2) { m.measured("a.com", 4, 980_000) }
        assertEquals(2, m.connections("a.com", 8))
        repeat(2) { m.measured("a.com", 2, 400_000) }
        assertEquals(4, m.connections("a.com", 8)) // 2 is slower, 4 is as good as 8
    }

    @Test fun `more connections stay when they are faster`() {
        val m = HostMemory()
        repeat(2) { m.measured("a.com", 8, 1000_000); m.measured("a.com", 4, 500_000) }
        assertEquals(8, m.connections("a.com", 8))
        assertEquals(1000_000L, m.bestSpeed("a.com"))
    }

    @Test fun `memory survives saving, and damaged text is ignored`() {
        val m = HostMemory { 5 }
        m.refused("a.com", 5); m.measured("a.com", 4, 77); m.measuredPath("a.com", "mobile", 99)
        val n = HostMemory { 5 }
        n.load(m.toJson())
        assertEquals(m.entry("a.com"), n.entry("a.com"))
        n.load("{broken")
        assertEquals(0, n.size())
    }

    @Test fun `the least recently used sites are dropped`() {
        var now = 0L
        val m = HostMemory { now++ }
        repeat(HostMemory.MAX_HOSTS + 5) { m.measured("h$it.com", 1, 10) }
        assertEquals(HostMemory.MAX_HOSTS, m.size())
        assertNull(m.entry("h0.com"))
    }

    // ---- R36 ----
    @Test fun `the limit is lifted only after the screen was off for a while`() {
        assertEquals(100, IdleBoost.limit(100, true, screenOn = true, screenOffForMs = 999_999))
        assertEquals(100, IdleBoost.limit(100, true, screenOn = false, screenOffForMs = 1_000))
        assertEquals(0, IdleBoost.limit(100, true, screenOn = false, screenOffForMs = 60_000))
        assertEquals(100, IdleBoost.limit(100, false, screenOn = false, screenOffForMs = 60_000))
    }

    // ---- X16 / G03 ----
    @Test fun `polite speed settles below the capacity and keeps the delay low`() {
        // A 2 MiB/s line with a queue: what does not fit waits, and the wait is the extra delay.
        val capacity = 2.0 * mib
        fun run(polite: Boolean): Pair<Double, Double> {
            val g = LatencyGovernor()
            var queue = 0.0
            var limit = 0L
            var delaySum = 0.0
            var moved = 0.0
            g.update(0, 30)
            repeat(300) { t ->
                val offered = if (limit > 0) minOf(limit.toDouble(), capacity * 1.5) else capacity * 1.5
                queue = (queue + offered - capacity).coerceIn(0.0, capacity) // at most one second of queue
                val speed = minOf(offered, capacity)
                val delay = 30 + (queue / capacity * 1000).toLong()
                if (t >= 60) { delaySum += delay; moved += speed }
                if (polite) limit = g.update(speed.toLong(), delay)
            }
            return delaySum / 240 to moved / 240 / capacity
        }
        val (rudeDelay, _) = run(false)
        val (politeDelay, used) = run(true)
        assertTrue(rudeDelay > 900, "without it the queue is full: $rudeDelay ms")
        assertTrue(politeDelay < 200, "average delay $politeDelay ms")
        assertTrue(used > 0.6, "still uses most of the line: $used")
    }

    @Test fun `polite speed without delay never limits`() {
        val g = LatencyGovernor()
        repeat(50) { assertEquals(0, g.update(5 * mib, 25L + it % 5)) }
        assertEquals(0, g.update(5 * mib, null))
    }

    // ---- R10 ----
    @Test fun `space promised to running downloads is not free`() {
        assertEquals(40, StorageReserve.uncommitted(100, listOf(50, 10)))
        assertEquals(0, StorageReserve.uncommitted(100, listOf(500)))
        assertEquals(-1, StorageReserve.uncommitted(-1, listOf(500)))
    }

    // ---- R02 ----
    @Test fun `the data cap counts per month and zero means never`() {
        var month = "2027-01"
        val cap = DataCap(100, "2027-01", 90) { month }
        assertTrue(cap.allows(10))
        cap.add(10)
        assertFalse(cap.allows())
        month = "2027-02"
        assertEquals(100, cap.left())
        assertEquals("2027-02", cap.monthKey())
        cap.limitBytes = 0
        assertFalse(cap.allows())
    }

    // ---- R28 ----
    @Test fun `the end of the file comes second and the plan still covers every byte`() {
        for (size in listOf(1L, 100_000, 3 * mib, 50 * mib + 7, 900 * mib)) for (n in listOf(1, 4, 16)) {
            val p = SegmentPlanner.planEdgesFirst(size, n, mib)
            var at = 0L
            p.sortedBy { it.start }.forEach { assertEquals(at, it.start); at = it.end }
            assertEquals(size, at)
            assertEquals(0L, p.first().start)
            if (size > 10 * mib) assertEquals(size, p[1].end)
            assertEquals(p.indices.toList(), p.map { it.index })
        }
    }

    // ---- R11 ----
    private fun causes(i: SpeedDiagnosis.Input) = SpeedDiagnosis.explain(i).map { it.cause }

    @Test fun `the explanation names what holds the download back`() {
        assertEquals(listOf(SpeedDiagnosis.Cause.WAITING_FOR_NETWORK), causes(SpeedDiagnosis.Input(running = true, networkOk = false)))
        assertEquals(SpeedDiagnosis.Cause.APP_LIMIT, causes(SpeedDiagnosis.Input(true, speed = 95, totalSpeed = 95, globalLimit = 100, connectionsUsed = 4)).first())
        assertEquals(listOf(SpeedDiagnosis.Cause.SERVER_LIMIT), causes(SpeedDiagnosis.Input(true, speed = 10, totalSpeed = 10, linkEstimate = 1000, connectionsUsed = 4)))
        assertEquals(listOf(SpeedDiagnosis.Cause.NOTHING_FOUND), causes(SpeedDiagnosis.Input(true, speed = 10, totalSpeed = 10, connectionsUsed = 4)))
        assertTrue(SpeedDiagnosis.Cause.SHARED_WITH_OTHERS in causes(SpeedDiagnosis.Input(true, speed = 10, totalSpeed = 100, runningCount = 3, connectionsUsed = 4)))
        assertTrue(SpeedDiagnosis.Cause.WEAK_NETWORK in causes(SpeedDiagnosis.Input(true, speed = 90, totalSpeed = 90, linkEstimate = 100, connectionsUsed = 4)))
    }

    // ---- G02 / R13 ----
    @Test fun `private and local links are never sent to the archive`() {
        assertNull(DeadLinkRescue.refusal("https://example.com/files/a.zip?version=2"))
        assertEquals(DeadLinkRescue.Refusal.PRIVATE_LINK, DeadLinkRescue.refusal("https://example.com/a.zip?token=abc"))
        assertEquals(DeadLinkRescue.Refusal.PRIVATE_LINK, DeadLinkRescue.refusal("https://u:p@example.com/a.zip"))
        for (h in listOf("localhost", "nas", "192.168.1.5", "10.0.0.1", "172.20.1.1", "[::1]", "printer.local"))
            assertEquals(DeadLinkRescue.Refusal.LOCAL_ADDRESS, DeadLinkRescue.refusal("http://$h/a.zip"), h)
        assertEquals(DeadLinkRescue.Refusal.NOT_HTTP, DeadLinkRescue.refusal("ftp://example.com/a.zip"))
        assertTrue(DeadLinkRescue.lookupUrl("https://example.com/a b?x=1&y=2#z").endsWith("url=https%3A%2F%2Fexample.com%2Fa+b%3Fx%3D1%26y%3D2"))
    }

    @Test fun `archive copies are newest first, without the error pages`() {
        val json = """[["timestamp","original","mimetype","length"],["20190102030405","http://example.com/a.zip","application/zip","10"],
            ["20230102030405","http://example.com/a.zip","application/zip","10"],["20240102030405","http://example.com/a.zip","text/html","10"],["bad","x","y","z"]]"""
        val c = DeadLinkRescue.parse(json, expectsPage = false)
        assertEquals(listOf("2023-01-02", "2019-01-02"), c.map { it.date })
        assertEquals("https://web.archive.org/web/20230102030405id_/http://example.com/a.zip", c[0].url)
        assertEquals(3, DeadLinkRescue.parse(json, expectsPage = true).size)
        assertTrue(DeadLinkRescue.parse("[]", false).isEmpty())
        assertTrue(DeadLinkRescue.parse("<html>", false).isEmpty())
    }

    // ---- X06 ----
    @Test fun `a finished file is compared with what the site serves now`() {
        fun d(v: String?, s: Long?, code: Int, nv: String?, ns: Long?, html: Boolean = false) = SyncCheck.decide(v, s, code, nv, ns, html)
        assertEquals(SyncCheck.Result.SAME, d("\"a\"", 5, 206, "\"a\"", 5))
        assertEquals(SyncCheck.Result.CHANGED, d("\"a\"", 5, 206, "\"b\"", 5))
        assertEquals(SyncCheck.Result.CHANGED, d(null, 5, 200, null, 6))
        assertEquals(SyncCheck.Result.UNKNOWN, d(null, 5, 200, null, 5))
        assertEquals(SyncCheck.Result.UNKNOWN, d("\"a\"", 5, 206, "Wed, 21 Oct 2015 07:28:00 GMT", 5))
        assertEquals(SyncCheck.Result.GONE, d("\"a\"", 5, 404, null, null))
        assertEquals(SyncCheck.Result.UNKNOWN, d("\"a\"", 5, 503, null, null))
        assertEquals(SyncCheck.Result.UNKNOWN, d("\"a\"", 5, 200, null, 9, html = true))
        assertEquals(SyncCheck.DAY_MS, SyncCheck.nextCheckAt(0, 0))
        assertEquals(14 * SyncCheck.DAY_MS, SyncCheck.nextCheckAt(0, 9))
    }
}
