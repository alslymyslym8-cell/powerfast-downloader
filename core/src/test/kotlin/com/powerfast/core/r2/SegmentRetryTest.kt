package com.powerfast.core.r2

import com.powerfast.core.r2.retry.AdaptiveConcurrency
import com.powerfast.core.r2.retry.Backoff
import com.powerfast.core.r2.retry.BackoffKind
import com.powerfast.core.r2.retry.DefensiveConnection
import com.powerfast.core.r2.retry.ErrorClass
import com.powerfast.core.r2.retry.RetryCounters
import com.powerfast.core.r2.retry.RetryDecision
import com.powerfast.core.r2.retry.RetryOptions
import com.powerfast.core.r2.retry.RetryRules
import com.powerfast.core.r2.segment.AdaptiveSegmentation
import com.powerfast.core.r2.segment.ChunkRequestPlanner
import com.powerfast.core.r2.segment.ConnectionBalancer
import com.powerfast.core.r2.segment.PieceAlignedPlanner
import com.powerfast.core.r2.segment.SegmentSelector
import com.powerfast.core.r2.segment.SelectionStrategy
import com.powerfast.core.r2.segment.SplitOptions
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class SegmentRetryTest {
    private val mib = 1L shl 20

    @Test
    fun planIsPieceAlignedAndCoversTheFile() {
        val size = 10 * mib + 123
        val parts = PieceAlignedPlanner.plan(size, SplitOptions(split = 4, pieceLength = mib))
        assertEquals(4, parts.size)
        assertEquals(0L, parts.first().start)
        assertEquals(size, parts.last().end)
        for (i in 1 until parts.size) {
            assertEquals(parts[i - 1].end, parts[i].start)
            assertEquals(0L, parts[i].start % mib)
        }
    }

    @Test
    fun planRespectsMinSplitAndExtraParts() {
        assertEquals(1, PieceAlignedPlanner.plan(mib + 5, SplitOptions(split = 8)).size)
        assertEquals(2, PieceAlignedPlanner.plan(2 * mib, SplitOptions(split = 8)).size)
        val extra = PieceAlignedPlanner.plan(100 * mib, SplitOptions(split = 4, extraQueuedParts = 4))
        assertEquals(8, extra.size)
        assertEquals(4, SplitOptions(split = 16, maxConnectionsPerServer = 4).activeConnections())
        assertEquals(64L * 1024, SplitOptions(pieceLength = 1).normalized().pieceLength)
    }

    @Test
    fun rebaseKeepsOnlyWholeNewPieces() {
        assertEquals(2 * mib, PieceAlignedPlanner.rebase(2 * mib + 500, 0, mib))
        assertEquals(mib, PieceAlignedPlanner.rebase(mib + 10, mib, 4 * mib))
        assertTrue(PieceAlignedPlanner.canChangePieceLength(mib, 2 * mib, listOf(0, 5)))
        assertFalse(PieceAlignedPlanner.canChangePieceLength(mib, 0, emptyList()))
    }

    @Test
    fun selectionStrategies() {
        val w = listOf(SegmentSelector.Waiting(0, 0, 0), SegmentSelector.Waiting(1, 100, 10), SegmentSelector.Waiting(2, 200, 50), SegmentSelector.Waiting(3, 300, 20))
        assertEquals(1, SegmentSelector.next(w, SelectionStrategy.IN_ORDER))
        assertEquals(2, SegmentSelector.next(w, SelectionStrategy.LARGEST_FIRST))
        assertEquals(1, SegmentSelector.next(w, SelectionStrategy.GEOMETRIC, 0))
        assertEquals(2, SegmentSelector.next(w, SelectionStrategy.GEOMETRIC, 1))
        assertEquals(1, SegmentSelector.next(w, SelectionStrategy.GEOMETRIC, 2))
        assertTrue(SegmentSelector.next(w, SelectionStrategy.RANDOM, random = Random(1)) in listOf(1, 2, 3))
        assertNull(SegmentSelector.next(emptyList(), SelectionStrategy.IN_ORDER))
        assertEquals(listOf(1, 2), SegmentSelector.sequentialWindow(w, 2))
    }

    @Test
    fun contiguousPrefixStopsAtTheFirstGap() {
        assertEquals(150L, SegmentSelector.contiguousPrefix(listOf(Triple(0L, 100L, 100L), Triple(100L, 200L, 150L), Triple(200L, 300L, 300L))))
        assertEquals(40L, SegmentSelector.contiguousPrefix(listOf(Triple(0L, 100L, 40L), Triple(100L, 200L, 200L))))
        assertEquals(200L, SegmentSelector.contiguousPrefix(listOf(Triple(100L, 200L, 200L), Triple(0L, 100L, 100L))))
    }

    @Test
    fun adaptivePlan() {
        assertEquals(1, AdaptiveSegmentation.plan(AdaptiveSegmentation.Input(null, true)).connections)
        assertEquals(1, AdaptiveSegmentation.plan(AdaptiveSegmentation.Input(500 * mib, false)).connections)
        assertEquals(3, AdaptiveSegmentation.plan(AdaptiveSegmentation.Input(3 * mib + 1, true)).connections)
        assertEquals(8, AdaptiveSegmentation.plan(AdaptiveSegmentation.Input(500 * mib, true)).connections)
        assertEquals(2, AdaptiveSegmentation.plan(AdaptiveSegmentation.Input(500 * mib, true, bandwidthBytesPerSecond = 100_000)).connections)
        assertEquals(4, AdaptiveSegmentation.plan(AdaptiveSegmentation.Input(500 * mib, true, metered = true)).connections)
        val turbo = AdaptiveSegmentation.plan(AdaptiveSegmentation.Input(500 * mib, true, metered = true, turbo = true))
        assertEquals(16, turbo.connections)
        assertEquals(AdaptiveSegmentation.TURBO_MIN_SPLIT, turbo.minSplitSize)
    }

    @Test
    fun chunkRequests() {
        val all = ChunkRequestPlanner.all(0, 3 * mib + 10, mib)
        assertEquals(4, all.size)
        assertEquals(ChunkRequestPlanner.Range(0, mib - 1), all[0])
        assertEquals(3 * mib + 9, all.last().endInclusive)
        assertNull(ChunkRequestPlanner.next(10, 10, mib))
    }

    @Test
    fun balancerSharesTheBudget() {
        val d = listOf(ConnectionBalancer.Demand(1, 8, 100), ConnectionBalancer.Demand(2, 8, 900), ConnectionBalancer.Demand(3, 2, 500))
        val s = ConnectionBalancer.share(d, 10)
        assertEquals(10, s.values.sum())
        assertEquals(2, s[3])
        assertEquals(4, s[2])
        assertEquals(4, s[1])
        assertEquals(mapOf(1L to 1, 2L to 1, 3L to 1), ConnectionBalancer.share(d, 2))
        assertEquals(18, ConnectionBalancer.share(d, 100).values.sum())
        assertEquals(ConnectionBalancer.LiveChange(4, 0), ConnectionBalancer.liveChange(4, 8))
        assertEquals(ConnectionBalancer.LiveChange(0, 6), ConnectionBalancer.liveChange(8, 2))
    }

    @Test
    fun backoffFunctions() {
        assertEquals(3_000L, Backoff(BackoffKind.FIXED, 3_000, 60_000).delayMs(9))
        val lin = Backoff(BackoffKind.LINEAR, 1_000, 10_000)
        assertEquals(1_000L, lin.delayMs(1)); assertEquals(3_000L, lin.delayMs(3)); assertEquals(10_000L, lin.delayMs(50))
        val exp = Backoff(BackoffKind.EXPONENTIAL, 2_000, 60_000)
        assertEquals(2_000L, exp.delayMs(1)); assertEquals(8_000L, exp.delayMs(3)); assertEquals(60_000L, exp.delayMs(30)); assertEquals(60_000L, exp.delayMs(1000))
        val full = Backoff(BackoffKind.FULL_JITTER, 2_000, 60_000)
        val r = Random(7)
        repeat(200) { val d = full.delayMs(3, random = r); assertTrue(d in 0..8_000) }
        val dec = Backoff(BackoffKind.DECORRELATED_JITTER, 1_000, 20_000)
        var prev = 0L
        repeat(200) { prev = dec.delayMs(it + 1, prev, r); assertTrue(prev in 1_000..20_000) }
    }

    @Test
    fun retryDecisions() {
        val c = RetryCounters()
        val fixed = RetryOptions(fixedDelayMs = 7_000)
        assertEquals(RetryDecision.Retry(7_000), RetryRules.decide(fixed, ErrorClass.READ_TIMEOUT, c))
        assertTrue(RetryRules.decide(RetryOptions(enabled = false), ErrorClass.READ_TIMEOUT, c) is RetryDecision.GiveUp)
        assertTrue(RetryRules.decide(fixed, ErrorClass.DISK, c) is RetryDecision.GiveUp)
        assertTrue(RetryRules.decide(RetryOptions(alwaysRetry = true), ErrorClass.DISK, c) is RetryDecision.GiveUp)
        // 4xx final unless always-retry or listed code
        assertTrue(RetryRules.decide(fixed, ErrorClass.HTTP_4XX, c, httpCode = 418) is RetryDecision.GiveUp)
        assertTrue(RetryRules.decide(fixed.copy(retryHttpCodes = setOf(418)), ErrorClass.HTTP_4XX, c, httpCode = 418) is RetryDecision.Retry)
        assertTrue(RetryRules.decide(fixed.copy(alwaysRetry = true), ErrorClass.HTTP_4XX, c) is RetryDecision.Retry)
        // 503: wait at least retryWait, Retry-After wins and is bounded
        assertEquals(RetryDecision.Retry(9_000), RetryRules.decide(RetryOptions(fixedDelayMs = 1_000, retryWait503Ms = 9_000), ErrorClass.HTTP_503, c))
        assertEquals(RetryDecision.Retry(30_000), RetryRules.decide(fixed, ErrorClass.HTTP_503, c, retryAfterMs = 30_000))
        assertEquals(RetryDecision.Retry(600_000), RetryRules.decide(fixed, ErrorClass.HTTP_503, c, retryAfterMs = 99_000_000))
        assertTrue(RetryRules.decide(fixed.copy(retryWait503Ms = 0), ErrorClass.HTTP_503, c) is RetryDecision.GiveUp)
        // switches
        assertTrue(RetryRules.decide(fixed.copy(retryConnectionRefused = false), ErrorClass.CONNECTION_REFUSED, c) is RetryDecision.GiveUp)
        assertTrue(RetryRules.decide(fixed.copy(retryHostErrors = false), ErrorClass.DNS_FAILURE, c) is RetryDecision.GiveUp)
        assertTrue(RetryRules.decide(fixed, ErrorClass.DNS_FAILURE, c) is RetryDecision.Retry)
    }

    @Test
    fun retryLimitsAndCounters() {
        val o = RetryOptions(fixedDelayMs = 1, maxTries = 3, maxFileNotFound = 2, maxTriesByClass = mapOf(ErrorClass.READ_TIMEOUT to 1))
        val c = RetryCounters()
        assertTrue(RetryRules.decide(o, ErrorClass.HTTP_404, c) is RetryDecision.Retry); c.record(ErrorClass.HTTP_404)
        assertTrue(RetryRules.decide(o, ErrorClass.HTTP_404, c) is RetryDecision.Retry); c.record(ErrorClass.HTTP_404)
        assertTrue(RetryRules.decide(o, ErrorClass.HTTP_404, c) is RetryDecision.GiveUp)
        assertTrue(RetryRules.decide(RetryOptions(), ErrorClass.HTTP_404, RetryCounters()) is RetryDecision.GiveUp)
        assertTrue(RetryRules.decide(o, ErrorClass.READ_TIMEOUT, c) is RetryDecision.Retry); c.record(ErrorClass.READ_TIMEOUT, 5)
        assertEquals(5L, c.lastDelayMs(ErrorClass.READ_TIMEOUT))
        assertTrue(RetryRules.decide(o, ErrorClass.READ_TIMEOUT, c) is RetryDecision.GiveUp)
        assertTrue(RetryRules.decide(o, ErrorClass.HTTP_5XX, c) is RetryDecision.GiveUp) // total 3 reached
        c.onProgress()
        assertEquals(2, c.total); assertEquals(0, c.count(ErrorClass.READ_TIMEOUT)); assertEquals(2, c.count(ErrorClass.HTTP_404))
        // unlimited
        val u = RetryCounters(); repeat(500) { u.record(ErrorClass.OTHER) }
        assertTrue(RetryRules.decide(RetryOptions(fixedDelayMs = 1), ErrorClass.OTHER, u) is RetryDecision.Retry)
    }

    @Test
    fun resumeFailurePolicy() {
        val c = RetryCounters()
        assertTrue(RetryRules.decide(RetryOptions(), ErrorClass.RESUME_REJECTED, c) is RetryDecision.GiveUp)
        val o = RetryOptions(alwaysResume = false, maxResumeFailures = 1, fixedDelayMs = 0)
        assertEquals(RetryDecision.Retry(0, restartFromZero = true), RetryRules.decide(o, ErrorClass.RESUME_REJECTED, c))
        c.record(ErrorClass.RESUME_REJECTED)
        assertTrue(RetryRules.decide(o, ErrorClass.RESUME_REJECTED, c) is RetryDecision.GiveUp)
    }

    @Test
    fun classification() {
        assertEquals(ErrorClass.HTTP_404, RetryRules.classifyHttp(410))
        assertEquals(ErrorClass.HTTP_429, RetryRules.classifyHttp(429))
        assertEquals(ErrorClass.HTTP_5XX, RetryRules.classifyHttp(502))
        assertEquals(ErrorClass.DNS_FAILURE, RetryRules.classify(java.net.UnknownHostException("x")))
        assertEquals(ErrorClass.CONNECTION_REFUSED, RetryRules.classify(java.net.ConnectException("Connection refused")))
        assertEquals(ErrorClass.READ_TIMEOUT, RetryRules.classify(java.net.SocketTimeoutException("Read timed out")))
        assertEquals(ErrorClass.CONNECT_TIMEOUT, RetryRules.classify(java.net.SocketTimeoutException("connect timed out")))
        assertEquals(ErrorClass.TLS_FAILURE, RetryRules.classify(javax.net.ssl.SSLHandshakeException("bad")))
        assertEquals(ErrorClass.DISK, RetryRules.classify(java.io.IOException("write failed: ENOSPC (No space left on device)")))
    }

    @Test
    fun bulkRetry() {
        val t = listOf(RetryRules.TaskState(1, "FAILED", "NETWORK"), RetryRules.TaskState(2, "FAILED", "CANCELLED_BY_USER"), RetryRules.TaskState(3, "COMPLETED", null), RetryRules.TaskState(4, "FAILED", "SIZE_CHANGED"))
        assertEquals(mapOf(1L to false, 4L to true), RetryRules.bulk(t, RetryRules.BulkAction.RETRY_FAILED))
        assertEquals(mapOf(1L to true, 4L to true), RetryRules.bulk(t, RetryRules.BulkAction.RESTART_FAILED))
    }

    @Test
    fun adaptiveConcurrencyAimd() {
        val a = AdaptiveConcurrency(min = 1, max = 8, start = 8, holdMs = 10_000, increaseEveryMs = 5_000)
        assertEquals(4, a.onSignal(AdaptiveConcurrency.Signal.HTTP_429, 0))
        assertEquals(4, a.onSignal(AdaptiveConcurrency.Signal.HTTP_429, 1_000)) // same burst
        assertEquals(4, a.onHealthy(5_000))
        assertEquals(5, a.onHealthy(10_000))
        assertEquals(5, a.onHealthy(12_000))
        assertEquals(5, a.onHealthy(15_000, speedGained = false))
        assertEquals(6, a.onHealthy(15_000))
        assertEquals(7, a.onHealthy(20_000))
        assertEquals(7, a.onHealthy(25_000)) // at the soft ceiling: slow probe
        assertEquals(8, a.onHealthy(50_000))
        assertEquals(6, a.onSignal(AdaptiveConcurrency.Signal.STALL, 60_000))
        val low = AdaptiveConcurrency(start = 1)
        assertEquals(1, low.onSignal(AdaptiveConcurrency.Signal.HTTP_503, 0))
    }

    @Test
    fun defensiveConnection() {
        assertEquals(DefensiveConnection.Plan(8, 0, false), DefensiveConnection.plan(8, false))
        val p = DefensiveConnection.plan(8, true)
        assertEquals(2, p.connections); assertTrue(p.chunkedRequests); assertEquals(1_500L, DefensiveConnection.startOffsetMs(1, p))
        assertEquals(4, DefensiveConnection.plan(8, false, recentThrottleSignals = 2).connections)
    }
}
