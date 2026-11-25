package com.powerfast.core.r1a

import com.powerfast.core.engine.CheckpointTrigger
import com.powerfast.core.engine.QueueSelector
import com.powerfast.core.engine.QueueSelector.Candidate
import com.powerfast.core.engine.RateLimiter
import com.powerfast.core.engine.RetryPolicy
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.net.ProxySpec
import com.powerfast.core.util.Checksums
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import kotlin.random.Random

class LogicTest {
    @TempDir lateinit var dir: File

    @Test
    fun backoffDoublesFromTwoSecondsToSixtySecondCap() {
        val p = RetryPolicy()
        assertEquals(listOf(2_000L, 4_000, 8_000, 16_000, 32_000, 60_000, 60_000), (1..7).map { p.ceilingMs(it) })
        assertEquals(60_000L, p.ceilingMs(1_000)) // no overflow
        val r = Random(7)
        repeat(500) {
            val a = 1 + it % 10
            val d = p.delayMs(a, random = r)
            assertTrue(d >= p.ceilingMs(a) / 2 && d <= p.ceilingMs(a), "attempt $a delay $d")
        }
        // Jitter actually spreads the values.
        assertTrue((1..50).map { p.delayMs(6, random = r) }.toSet().size > 10)
        // Retry-After wins when longer, but is bounded.
        assertEquals(30_000L, p.delayMs(1, retryAfterMs = 30_000, random = r))
        assertEquals(p.maxRetryAfterMs, p.delayMs(1, retryAfterMs = 24L * 3600_000, random = r))
    }

    @Test
    fun retryBudgetNeedsBothTimeAndAttempts() {
        val p = RetryPolicy(budgetMs = 34L * 60_000, minAttempts = 3)
        assertFalse(p.exhausted(attempts = 100, episodeStartMs = 0, nowMs = 33L * 60_000))
        assertFalse(p.exhausted(attempts = 2, episodeStartMs = 0, nowMs = 60L * 60_000))
        assertTrue(p.exhausted(attempts = 3, episodeStartMs = 0, nowMs = 34L * 60_000))
        // A full schedule of capped back-offs reaches the budget after a bounded number of attempts.
        var t = 0L
        var n = 0
        while (!p.exhausted(n, 0, t)) { n++; t += p.ceilingMs(n) }
        assertTrue(n in 30..45, "attempts until budget: $n")
    }

    @Test
    fun queueSelectionIsFifoByPositionAndRespectsLimit() {
        val waiting = listOf(
            Candidate(id = 5, queuePosition = 2, eligible = true),
            Candidate(id = 3, queuePosition = 0, eligible = false), // e.g. waiting for Wi-Fi
            Candidate(id = 9, queuePosition = 1, eligible = true),
            Candidate(id = 4, queuePosition = 1, eligible = true),
            Candidate(id = 7, queuePosition = 3, eligible = true),
        )
        assertEquals(listOf(4L, 9L), QueueSelector.select(waiting, runningCount = 1, maxParallel = 3))
        assertEquals(emptyList<Long>(), QueueSelector.select(waiting, runningCount = 3, maxParallel = 3))
        assertEquals(listOf(4L, 9L, 5L, 7L), QueueSelector.select(waiting, runningCount = 0, maxParallel = 10))
        assertEquals(listOf(4L), QueueSelector.select(waiting, runningCount = 0, maxParallel = 0)) // at least one
        val running = listOf(Candidate(1, 0, true), Candidate(2, 5, true), Candidate(3, 2, true))
        assertEquals(listOf(2L), QueueSelector.excess(running, 2))
        assertEquals(mapOf(2L to 0, 1L to 1, 3L to 2), QueueSelector.move(listOf(1, 2, 3), 2, 0))
        assertEquals(mapOf(2L to 0, 3L to 1, 1L to 2), QueueSelector.move(listOf(1, 2, 3), 1, 99))
    }

    @Test
    fun checkpointEveryTwoSecondsOrSixteenMiB() {
        // The R1a values used by :downloads (TaskRunner) on main's single CheckpointTrigger.
        var now = 0L
        val ms = 1_000_000L
        val t = CheckpointTrigger(2_000, 16L shl 20) { now }
        t.restart(0)
        t.onBytesWritten((16L shl 20) - 1)
        now = 1_999 * ms
        assertNull(t.dueReason(now))
        now = 2_000 * ms
        assertEquals(CheckpointTrigger.Reason.TIME, t.dueReason(now))
        t.restart(now)
        t.onBytesWritten(16L shl 20)
        assertEquals(CheckpointTrigger.Reason.BYTES, t.dueReason(now + 10 * ms))
        t.restart(now + 10 * ms)
        assertNull(t.dueReason(now + 20 * ms))
    }

    @Test
    fun rateLimiterHoldsTheRate() {
        var now = 0L
        val l = RateLimiter(100_000, clockNanos = { now }, sleeper = { ms -> now += ms * 1_000_000 })
        var got = 0L
        while (got < 1_000_000) got += l.acquire(64 * 1024)
        val seconds = now / 1e9
        // 1 MB at 100 kB/s ≈ 10 s (the first burst is free of waiting but starts empty).
        assertTrue(seconds in 9.0..10.5, "took $seconds s")
        val free = RateLimiter(0)
        assertEquals(4096, free.acquire(4096))
    }

    @Test
    fun proxySpecFailsClosed() {
        assertEquals(ProxyRoute.Direct, ProxySpec.parse(null))
        assertEquals(ProxyRoute.Direct, ProxySpec.parse(" "))
        assertEquals(ProxyRoute.Socks5("10.0.0.1", 1080, "u", "p@ss"), ProxySpec.parse("socks5://u:p%40ss@10.0.0.1:1080"))
        assertEquals(ProxyRoute.Http("proxy.example", 3128), ProxySpec.parse("http://proxy.example:3128"))
        assertEquals(ProxyRoute.Socks4("h", 1080), ProxySpec.parse("socks4://h"))
        assertThrows(ProxySpec.InvalidProxyException::class.java) { ProxySpec.parse("ftp://h:21") }
        assertThrows(ProxySpec.InvalidProxyException::class.java) { ProxySpec.parse("https://h:443") }
        assertThrows(ProxySpec.InvalidProxyException::class.java) { ProxySpec.parse("not a proxy") }
    }

    @Test
    fun checksums() {
        val f = File(dir, "x.bin").apply { writeText("abc") }
        val e = Checksums.parse("sha256:BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD")!!
        assertEquals("SHA-256", e.algorithm)
        assertEquals(e.hex, Checksums.digest(f, e.algorithm))
        assertEquals("MD5", Checksums.parse("900150983cd24fb0d6963f7d28e17f72")!!.algorithm)
        val e512 = Checksums.parse("sha512:ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f")!!
        assertEquals("SHA-512", e512.algorithm)
        assertEquals(e512.hex, Checksums.digest(f, e512.algorithm))
        assertEquals("sha512:${e512.hex}", e512.toString())
        assertEquals("SHA-1", Checksums.parse("sha1:a9993e364706816aba3e25717850c26c9cd0d89d")!!.algorithm)
        assertNull(Checksums.parse("sha256:1234"))
        assertNull(Checksums.parse("crc:abcd"))
        assertNull(Checksums.parse("sha256:zz"))
    }
}
