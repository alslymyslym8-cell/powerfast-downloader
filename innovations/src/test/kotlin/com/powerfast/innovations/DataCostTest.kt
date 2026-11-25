package com.powerfast.innovations

import com.powerfast.innovations.common.MB
import com.powerfast.innovations.datacost.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class DataCostTest {
    private val day = 86_400_000L
    private fun ledger() = BundleLedger().apply {
        put(Bundle("b1", "Night 1GB", "sim1", BundleKind.DATA_BYTES, 1000 * MB, 500_000_000, 0, 10 * day, softLimitBytes = 200 * MB, hardReserveBytes = 50 * MB))
    }
    @Test fun ledgerSubtractsEveryProtocolAndAppliesLimits() {
        val l = ledger()
        l.record("sim1", day, 300 * MB, Direction.DOWN, "http", 1, "a.example", "a.zip")
        l.record("sim1", day, 100 * MB, Direction.UP, "torrent", 2)
        assertEquals(600 * MB, l.remaining("b1")); assertEquals(550 * MB, l.spendable("b1")); assertEquals(LimitState.OK, l.state("b1", day))
        l.record("sim1", day, 420 * MB, Direction.DOWN, "hls", 3)
        assertEquals(LimitState.SOFT_LIMIT, l.state("b1", day)); assertTrue(l.allows("b1", 100 * MB, day)); assertFalse(l.allows("b1", 131 * MB, day))
        l.record("sim1", day, 140 * MB, Direction.DOWN, "http", 4)
        assertEquals(LimitState.HARD_LIMIT, l.state("b1", day)); assertFalse(l.allows("b1", 1, day))
        assertEquals(LimitState.EXPIRED, l.state("b1", 11 * day))
        l.correctRemaining("b1", 700 * MB); assertEquals(700 * MB, l.remaining("b1"))
        assertNull(l.record("wifi:home", day, 5, Direction.DOWN, "http").bundleId)
    }
    @Test fun spendHistoryTotalsEqualLedgerSums() {
        val l = ledger()
        l.record("sim1", day + 5, 10 * MB, Direction.DOWN, "http", 1, "a.example", "a.zip")
        l.record("sim1", day + 6, 4 * MB, Direction.DOWN, "http", 1, "a.example", "a.zip", redownload = true)
        l.record("sim1", 2 * day + 6, 6 * MB, Direction.DOWN, "http", 2, "b.example", "=cmd,\"x\".bin")
        val es = l.entries(); val all = SpendHistory.all(es)
        assertEquals(20 * MB, all.bytes); assertEquals(4 * MB, all.redownloadBytes); assertEquals(10_000_000L, all.costMicro)
        assertEquals(all.bytes, SpendHistory.byFile(es).sumOf { it.bytes }); assertEquals(all.bytes, SpendHistory.bySite(es).sumOf { it.bytes })
        assertEquals(all.costMicro, SpendHistory.byDay(es).sumOf { it.costMicro })
        assertEquals(listOf("1970-01-02", "1970-01-03"), SpendHistory.byDay(es).map { it.key }); assertEquals("1970-01", SpendHistory.byMonth(es)[0].key)
        val csv = SpendHistory.csv(es); assertEquals(4, csv.trim().lines().size); assertTrue(csv.contains("\"'=cmd,\"\"x\"\".bin\""))
        val big = (0 until 10_000).map { LedgerEntry("b1", "sim1", it.toLong(), 1, Direction.DOWN, "http", 1, "h", "f") }
        val t0 = System.nanoTime(); SpendHistory.csv(big); assertTrue((System.nanoTime() - t0) / 1_000_000 < 5000)
    }
    @Test fun uploadBudgetStopsExactlyAtLimit() {
        val l = ledger(); val u = UploadBudget(l, "b1", 10 * MB)
        assertEquals(4 * MB, u.grant(4 * MB)); u.onUploaded("sim1", day, 4 * MB, 9)
        assertEquals(6 * MB, u.grant(50 * MB)); u.onUploaded("sim1", day, 6 * MB, 9)
        assertTrue(u.shouldStop); assertEquals(10 * MB, u.uploaded); assertEquals(990 * MB, l.remaining("b1"))
        assertEquals(5_000_000L, u.plannedCostMicro(500_000))
    }
    @Test fun expiryPlannerNeverExceedsBalanceMinusMargin() {
        val l = ledger(); l.record("sim1", day, 700 * MB, Direction.DOWN, "http")
        val items = listOf(PlanItem(1, "big", 400 * MB), PlanItem(2, "mid", 150 * MB, importance = 1), PlanItem(3, "small", 40 * MB), PlanItem(4, "unknown", null))
        assertNull(ExpiryPlanner.propose(l, "b1", day, items, 20 * MB))            // not near expiry
        val p = ExpiryPlanner.propose(l, "b1", 10 * day - 3_600_000, items, 20 * MB)!!
        assertEquals(listOf(2L, 3L), p.items.map { it.id }); assertEquals(230 * MB, p.budgetBytes); assertTrue(p.totalBytes <= p.budgetBytes)
        val slow = ExpiryPlanner.propose(l, "b1", 10 * day - 3_600_000, items, 20 * MB, bytesPerSecond = 20_000)!!
        assertEquals(listOf(3L), slow.items.map { it.id })
    }
    @Test fun visitModeStartsOnlyWhatFinishes() {
        val q = listOf(PlanItem(1, "film", 900 * MB, 0, 0), PlanItem(2, "doc", 20 * MB, 5, 1), PlanItem(3, "app", 80 * MB, 1, 2), PlanItem(4, "?", null, 9, 3))
        val p = VisitMode.plan(q, 600, 250_000)                                    // 127.5 MB capacity
        assertEquals(listOf(2L, 3L), p.start.map { it.id }); assertEquals(listOf(1L, 4L), p.notStarted.map { it.id }); assertTrue(p.predictedBytes <= p.capacityBytes)
        assertEquals(listOf(2L), VisitMode.plan(q, 600, 250_000, bundleBytes = 30 * MB).start.map { it.id })
        val r = VisitMode.report(p, 90 * MB, 1); assertEquals(10, r.errorPercent)
    }
    @Test fun tariffWindowsOpenWrapAndPrice() {
        val night = TariffWindow("n", "night", 23 * 60, 6 * 60, 100_000, days = setOf(0, 1))
        val dayW = TariffWindow("d", "day", 6 * 60, 23 * 60, 900_000)
        assertTrue(TariffWindows.isOpen(night, 0, 23 * 60 + 30)); assertTrue(TariffWindows.isOpen(night, 2, 60)); assertFalse(TariffWindows.isOpen(night, 3, 60)); assertFalse(TariffWindows.isOpen(night, 0, 60 * 12))
        assertEquals(60, TariffWindows.minutesUntilOpen(night, 0, 22 * 60)); assertEquals(0, TariffWindows.minutesUntilOpen(night, 2, 30))
        assertEquals(5 * 1440 + 60, TariffWindows.minutesUntilOpen(night, 2, 22 * 60))
        assertEquals(390, TariffWindows.minutesUntilClose(night, 0, 23 * 60 + 30)); assertEquals(300, TariffWindows.minutesUntilClose(night, 1, 60))
        val card = TariffWindows.priceCard(listOf(dayW, night), 200 * MB, 0, 12 * 60)
        assertEquals("n", card[0].windowId); assertEquals(20_000_000L, card[0].costMicro); assertEquals(180_000_000L, card[1].costMicro); assertEquals(660, card[0].startsInMinutes)
    }
    @Test fun deadlinePlannerPicksCheapestAndWarns() {
        val night = TariffWindow("n", "night", 0, 6 * 60, 100_000); val dayW = TariffWindow("d", "day", 6 * 60, 0, 900_000)
        val speed = { _: TariffWindow -> 100_000L }                                 // 6 MB per minute
        val p = DeadlinePlanner.plan(1800 * MB, 12 * 60L, 12 * 60L + 2880, listOf(night, dayW), speed)
        assertTrue(p.feasible); assertTrue(p.slots.all { it.windowId == "n" }); assertEquals(180_000_000L, p.costMicro); assertEquals(1800 * MB, p.plannedBytes)
        val mixed = DeadlinePlanner.plan(2400 * MB, 12 * 60L, 12 * 60L + 1440, listOf(night, dayW), speed)
        assertTrue(mixed.feasible); assertEquals(2160 * MB, mixed.slots.filter { it.windowId == "n" }.sumOf { it.bytes })
        val miss = DeadlinePlanner.plan(20_000 * MB, 0, 1440, listOf(night, dayW), speed); assertFalse(miss.feasible); assertEquals(20_000 * MB - 8640 * MB, miss.shortfallBytes)
        assertEquals(DeadlinePlanner.Risk.ON_TRACK, DeadlinePlanner.risk(100 * MB, 0, 1440, listOf(night, dayW), speed))
        assertEquals(DeadlinePlanner.Risk.AT_RISK, DeadlinePlanner.risk(8500 * MB, 0, 1440, listOf(night, dayW), speed))
        assertEquals(DeadlinePlanner.Risk.WILL_MISS, DeadlinePlanner.risk(9000 * MB, 0, 1440, listOf(night, dayW), speed))
    }
    @Test fun speedMapLearnsHoursAndEstimates() {
        val m = SpeedMap()
        for (d in 0L until 7) { m.record("home", d, (d % 7).toInt(), 2, 3_600_000_000, 3_600_000); m.record("home", d, (d % 7).toInt(), 20, 360_000_000, 3_600_000) }
        assertTrue(m.ready); assertEquals(1_000_000L, m.speed("home", 3, 2)); assertEquals(100_000L, m.speed("home", 3, 20)); assertNull(m.speed("home", 3, 9))
        assertEquals(2, m.bestHours("home", 1)[0])
        // starts 20:00 at 100 kB/s for one hour (360 MB), then falls back to 50 kB/s
        assertEquals(3600L + 2000, m.estimateSeconds("home", 460_000_000, 3, 20, 0, 50_000))
    }
}
