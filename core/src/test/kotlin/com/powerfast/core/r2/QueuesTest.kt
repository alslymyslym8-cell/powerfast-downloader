package com.powerfast.core.r2

import com.powerfast.core.r2.queue.ConcurrencyTuning
import com.powerfast.core.r2.queue.Dependencies
import com.powerfast.core.r2.queue.EarlyStop
import com.powerfast.core.r2.queue.NamedQueue
import com.powerfast.core.r2.queue.PostProcessing
import com.powerfast.core.r2.queue.PriorityClass
import com.powerfast.core.r2.queue.QueueEngine
import com.powerfast.core.r2.queue.QueueOps
import com.powerfast.core.r2.queue.QueueSchedule
import com.powerfast.core.r2.queue.QueuedTask
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.ZoneId
import kotlin.random.Random

class QueuesTest {
    private val utc = ZoneId.of("UTC")
    private val mon = 1704067200000L // Monday 2024-01-01T00:00Z
    private fun at(day: Int, h: Int, m: Int = 0) = mon + day * 86_400_000L + h * 3_600_000L + m * 60_000L

    @Test
    fun scheduleWindows() {
        val s = QueueSchedule(22 * 60, 6 * 60, setOf(DayOfWeek.MONDAY))
        assertFalse(s.isOpen(at(0, 21, 59), utc)); assertTrue(s.isOpen(at(0, 22), utc)); assertTrue(s.isOpen(at(1, 5, 59), utc))
        assertFalse(s.isOpen(at(1, 6), utc)); assertFalse(s.isOpen(at(1, 23), utc)); assertFalse(s.isOpen(at(0, 3), utc))
        assertEquals(at(0, 22), s.nextOpenMillis(at(0, 10), utc)); assertEquals(at(7, 22), s.nextOpenMillis(at(1, 10), utc))
        assertEquals(at(1, 2), s.nextOpenMillis(at(1, 2), utc))
        val day = QueueSchedule(9 * 60, 17 * 60)
        assertTrue(day.isOpen(at(3, 12), utc)); assertFalse(day.isOpen(at(3, 17), utc)); assertEquals(at(4, 9), day.nextOpenMillis(at(3, 18), utc))
        assertTrue(QueueSchedule(9 * 60, null).isOpen(at(2, 23), utc)); assertFalse(QueueSchedule(9 * 60, null).isOpen(at(2, 8), utc))
        assertNull(QueueSchedule(0, 60, emptySet()).nextOpenMillis(mon, utc))
    }

    private fun t(id: Long, q: Long? = 0, pos: Int = id.toInt(), prio: Int = 0, cls: PriorityClass = PriorityClass.NORMAL, forced: Boolean = false, deps: Set<Long> = emptySet(), since: Long = 0, eligible: Boolean = true, notBefore: Long = 0) =
        QueuedTask(id, q, pos, prio, cls, eligible, forced, deps, notBefore, since)

    @Test
    fun perQueueAndGlobalLimits() {
        val queues = listOf(NamedQueue(0, "main", maxSimultaneous = 1), NamedQueue(1, "night", maxSimultaneous = 2, running = false), NamedQueue(2, "docs", maxSimultaneous = 2))
        val waiting = listOf(t(1), t(2), t(3, 1), t(4, 2), t(5, 2), t(6, 2), t(7, null), t(8, 9))
        val d = QueueEngine.decide(queues, waiting, emptyList(), maxTasks = 4, nowMillis = mon, zone = utc)
        assertEquals(listOf(1L, 4L, 5L, 7L), d.start)
        assertEquals("QUEUE_LIMIT", d.waiting[2]); assertEquals("QUEUE_STOPPED", d.waiting[3]); assertEquals("QUEUE_LIMIT", d.waiting[6]); assertEquals("QUEUE_MISSING", d.waiting[8])
        // global limit and running counts
        val d2 = QueueEngine.decide(queues, listOf(t(4, 2), t(7, null)), listOf(t(9, 2), t(10, null)), maxTasks = 3, nowMillis = mon, zone = utc)
        assertEquals(listOf(4L), d2.start); assertEquals("GLOBAL_LIMIT", d2.waiting[7])
        // start now ignores the stopped queue and the limits
        val d3 = QueueEngine.decide(queues, listOf(t(3, 1, forced = true)), listOf(t(9, 2), t(10, null), t(11, null)), maxTasks = 3, nowMillis = mon, zone = utc)
        assertEquals(listOf(3L), d3.start); assertTrue(d3.preempt.isEmpty())
    }

    @Test
    fun scheduleDelayPriorityAndEligibility() {
        val queues = listOf(NamedQueue(0, "main", maxSimultaneous = 5, schedule = QueueSchedule(60, 120)))
        assertEquals("OUTSIDE_QUEUE_SCHEDULE", QueueEngine.decide(queues, listOf(t(1)), emptyList(), 3, at(0, 0), utc).waiting[1])
        val w = listOf(t(1), t(2, prio = 5), t(3, cls = PriorityClass.HIGH), t(4, eligible = false), t(5, notBefore = at(0, 2)))
        val d = QueueEngine.decide(queues, w, emptyList(), 2, at(0, 1, 30), utc)
        assertEquals(listOf(3L, 2L), d.start); assertEquals("GLOBAL_LIMIT", d.waiting[1]); assertEquals("NOT_ELIGIBLE", d.waiting[4]); assertEquals("DELAY", d.waiting[5])
    }

    @Test
    fun preemptionAndTimeSharing() {
        val queues = listOf(NamedQueue(0, "main", maxSimultaneous = 5))
        val running = listOf(t(1, cls = PriorityClass.BACKGROUND, since = 0), t(2, since = 0))
        val d = QueueEngine.decide(queues, listOf(t(3, cls = PriorityClass.URGENT), t(4)), running, 2, 10_000, utc)
        assertEquals(listOf(3L), d.start); assertEquals(listOf(1L), d.preempt); assertEquals("GLOBAL_LIMIT", d.waiting[4])
        assertTrue(QueueEngine.decide(queues, listOf(t(3, cls = PriorityClass.URGENT)), running, 2, 10_000, utc, preemption = false).start.isEmpty())
        // equal class: no pre-emption, but a time slice hands over
        val same = QueueEngine.decide(queues, listOf(t(4)), running, 2, 10_000, utc, preemption = false, timeSliceMs = 5_000)
        assertEquals(listOf(4L), same.start); assertEquals(listOf(2L), same.preempt)
        assertTrue(QueueEngine.decide(queues, listOf(t(4)), running, 2, 10_000, utc, preemption = false, timeSliceMs = 60_000).start.isEmpty())
    }

    @Test
    fun dependenciesInTheEngine() {
        val queues = listOf(NamedQueue(0, "main", maxSimultaneous = 5))
        val w = listOf(t(2, deps = setOf(1)), t(3, deps = setOf(9)), t(4, deps = setOf(1, 8)))
        val d = QueueEngine.decide(queues, w, emptyList(), 5, mon, utc, completed = setOf(1), failed = setOf(9))
        assertEquals(listOf(2L), d.start); assertEquals("DEPENDENCY_FAILED", d.waiting[3]); assertEquals("WAITING_DEPENDENCY", d.waiting[4])
    }

    @Test
    fun randomDelayPeriodicAndLimits() {
        assertEquals(0L, QueueEngine.randomDelayMs(NamedQueue(0, "m")))
        val q = NamedQueue(0, "m", randomDelayMinMs = 1000, randomDelayMaxMs = 3000)
        val r = Random(3)
        repeat(100) { assertTrue(QueueEngine.randomDelayMs(q, r) in 1000..3000) }
        assertEquals(500L, QueueEngine.randomDelayMs(q.copy(randomDelayMinMs = 500, randomDelayMaxMs = 100)))
        val p = NamedQueue(1, "p", periodicMinutes = 30, lastPeriodicRunMillis = mon)
        assertFalse(QueueEngine.periodicDue(p, mon + 29 * 60_000L)); assertTrue(QueueEngine.periodicDue(p, mon + 30 * 60_000L)); assertFalse(QueueEngine.periodicDue(NamedQueue(0, "m"), Long.MAX_VALUE))
        val l = QueueEngine.Limits(5, 2, 3)
        assertEquals(2, QueueEngine.limitFor("hls", l)); assertEquals(3, QueueEngine.limitFor("TORRENT", l)); assertEquals(5, QueueEngine.limitFor("HTTP", l))
    }

    @Test
    fun queueOps() {
        assertEquals(listOf(9L, 1L, 2L, 3L), QueueOps.insert(listOf(1, 2, 3), 9, QueueOps.AddPosition.TOP))
        assertEquals(listOf(1L, 2L, 3L, 9L), QueueOps.insert(listOf(1, 9, 2, 3), 9, QueueOps.AddPosition.BOTTOM))
        assertEquals(listOf(1L, 2L, 9L, 3L), QueueOps.insert(listOf(1, 2, 3), 9, QueueOps.AddPosition.AFTER_CURRENT, setOf(1, 2)))
        assertEquals(listOf(9L, 1L), QueueOps.insert(listOf(1), 9, QueueOps.AddPosition.AFTER_CURRENT))
        val rules = listOf(QueueOps.QueueRule(5, extensions = setOf(".PDF", "epub")), QueueOps.QueueRule(6, hostSuffixes = setOf("example.org")), QueueOps.QueueRule(99, extensions = setOf("zip")))
        val ex = setOf(0L, 5L, 6L)
        assertEquals(6L, QueueOps.chooseQueue(6, "a.pdf", "x", rules, 0, ex)); assertEquals(5L, QueueOps.chooseQueue(77, "a.pdf", "x", rules, 0, ex))
        assertEquals(6L, QueueOps.chooseQueue(null, "a.bin", "dl.example.org", rules, 0, ex)); assertEquals(0L, QueueOps.chooseQueue(null, "a.zip", "h", rules, 0, ex))
        assertNull(QueueOps.chooseQueue(null, null, null, rules, 42, ex))
        val items = listOf(QueueOps.Item(1, 0, "RUNNING"), QueueOps.Item(2, 0, "PAUSED"), QueueOps.Item(3, 0, "COMPLETED"), QueueOps.Item(4, 1, "FAILED"), QueueOps.Item(5, null, "CANCELLED"))
        assertEquals(listOf(2L, 3L), QueueOps.clear(items, 0)); assertEquals(listOf(1L, 2L, 3L), QueueOps.clear(items, 0, includeRunning = true)); assertEquals(listOf(3L), QueueOps.clear(items, 0, onlyFinished = true))
        assertEquals(listOf(2L, 4L, 5L), QueueOps.enqueue(items)); assertEquals(listOf(4L), QueueOps.enqueue(items, setOf(1, 3, 4)))
        assertEquals(listOf(2L, 4L, 5L), QueueOps.reset(items)); assertEquals(listOf(3L), QueueOps.reset(items, setOf(1, 3)))
        assertEquals(1L, QueueOps.moveToQueue(items, setOf(2), 1)[1].queueId); assertNull(QueueOps.moveToQueue(items, setOf(1), null)[0].queueId)
        val fin = listOf(QueueOps.Finished(1, 100), QueueOps.Finished(2, 200), QueueOps.Finished(3, 300), QueueOps.Finished(4, 50, failed = true))
        assertEquals(listOf(1L), QueueOps.purge(fin, keep = 2)); assertEquals(listOf(1L, 4L), QueueOps.purge(fin, keep = 2, keepFailed = false).sorted())
        assertEquals(listOf(1L, 2L), QueueOps.purge(fin, keep = 0, maxAgeMillis = 100, nowMillis = 350).sorted()); assertTrue(QueueOps.purge(fin, 0).isEmpty())
    }

    @Test
    fun dependencyGraph() {
        val e = mapOf(2L to setOf(1L), 3L to setOf(2L), 4L to setOf(1L))
        assertFalse(Dependencies.canAdd(e, 1, 3)); assertFalse(Dependencies.canAdd(e, 1, 1)); assertTrue(Dependencies.canAdd(e, 4, 3)); assertTrue(Dependencies.canAdd(e, 5, 1))
        assertEquals(listOf(1L, 2L, 3L, 4L, 5L), Dependencies.order(listOf(5, 4, 3, 2, 1), e))
        assertEquals(listOf(5L, 1L, 2L), Dependencies.order(listOf(1, 2, 5), mapOf(1L to setOf(5L), 2L to setOf(1L))))
        assertNull(Dependencies.order(listOf(1, 2), mapOf(1L to setOf(2L), 2L to setOf(1L))))
        assertEquals(mapOf(2L to Dependencies.Action.CANCEL, 4L to Dependencies.Action.CANCEL, 3L to Dependencies.Action.CANCEL), Dependencies.onFailure(1, e, Dependencies.FailurePolicy.CANCEL))
        assertEquals(mapOf(2L to Dependencies.Action.RUN_ANYWAY, 4L to Dependencies.Action.RUN_ANYWAY), Dependencies.onFailure(1, e, Dependencies.FailurePolicy.SKIP))
        assertEquals(mapOf(3L to Dependencies.Action.HOLD), Dependencies.onFailure(2, e, Dependencies.FailurePolicy.HOLD))
        assertEquals(mapOf(3L to setOf(2L)), Dependencies.remove(e, 1).filterKeys { it == 3L }); assertFalse(Dependencies.remove(e, 1).containsKey(2))
    }

    @Test
    fun concurrencyTuning() {
        assertEquals(4, ConcurrencyTuning.parallelLimit(3, 3, 50_000, 100_000, waiting = 2, hardMax = 6, lowForMs = 20_000))
        assertEquals(3, ConcurrencyTuning.parallelLimit(3, 3, 50_000, 100_000, waiting = 2, hardMax = 6, lowForMs = 1_000))
        assertEquals(3, ConcurrencyTuning.parallelLimit(3, 3, 50_000, 100_000, waiting = 0, hardMax = 6, lowForMs = 20_000))
        assertEquals(6, ConcurrencyTuning.parallelLimit(3, 6, 50_000, 100_000, waiting = 2, hardMax = 6, lowForMs = 20_000))
        assertEquals(4, ConcurrencyTuning.parallelLimit(3, 5, 500_000, 100_000, waiting = 2, hardMax = 6, lowForMs = 0))
        assertEquals(3, ConcurrencyTuning.parallelLimit(3, 5, 1, 0, 2, 6, 99_999))
        assertEquals(ConcurrencyTuning.Tuned(2, 4), ConcurrencyTuning.fromBandwidth(0))
        assertEquals(ConcurrencyTuning.Tuned(1, 1), ConcurrencyTuning.fromBandwidth(100_000))
        assertEquals(ConcurrencyTuning.Tuned(8, 6), ConcurrencyTuning.fromBandwidth(12L shl 20))
        assertEquals(ConcurrencyTuning.Tuned(2, 4), ConcurrencyTuning.fromBandwidth(12L shl 20, metered = true))
        val run = listOf(ConcurrencyTuning.Speed(1, 500, 90_000), ConcurrencyTuning.Speed(2, 100, 90_000), ConcurrencyTuning.Speed(3, 50, 10_000), ConcurrencyTuning.Speed(4, 10, 90_000, pausedBySlowRule = 2), ConcurrencyTuning.Speed(5, 9_999_999, 90_000))
        assertEquals(listOf(2L), ConcurrencyTuning.slowToPause(run, waiting = 1, slowThreshold = 1000)); assertEquals(listOf(2L, 1L), ConcurrencyTuning.slowToPause(run, 5, 1000))
        assertTrue(ConcurrencyTuning.slowToPause(run, 0, 1000).isEmpty())
    }

    @Test
    fun postProcessingAndEarlyStop() {
        val pending = listOf(PostProcessing.Job(1, "verify", 900, "sd"), PostProcessing.Job(2, "verify", 100, "sd"), PostProcessing.Job(3, "move", 500, "sd"), PostProcessing.Job(4, "verify", 700, "int"), PostProcessing.Job(2, "move", 50, "int"))
        assertEquals(listOf(2L, 3L), PostProcessing.pick(pending, emptyList(), parallel = 3, perVolume = 1).map { it.taskId })
        assertEquals(listOf(2L, 3L, 4L, 1L), PostProcessing.pick(pending, emptyList(), parallel = 9, perVolume = 2).map { it.taskId })
        val one = PostProcessing.pick(pending, listOf(PostProcessing.Job(2, "verify", 1, "sd")), parallel = 2, perVolume = 1)
        assertEquals(listOf(4L), one.map { it.taskId })
        assertEquals(EarlyStop.AfterProbe.PAUSE_FOR_REVIEW, EarlyStop.afterMetadata(true, false)); assertEquals(EarlyStop.AfterProbe.CONTINUE, EarlyStop.afterMetadata(true, true))
        assertEquals(EarlyStop.SaveVerdict.ALLOWED, EarlyStop.saveAndComplete(null, 500, 500)); assertEquals(EarlyStop.SaveVerdict.NEEDS_CONFIRMATION, EarlyStop.saveAndComplete(1000, 500, 500))
        assertEquals(EarlyStop.SaveVerdict.REFUSED, EarlyStop.saveAndComplete(1000, 200, 500)); assertEquals(EarlyStop.SaveVerdict.REFUSED, EarlyStop.saveAndComplete(null, 0, 0))
        assertEquals(EarlyStop.SaveVerdict.ALLOWED, EarlyStop.saveAndComplete(1000, 1000, 1000))
    }
}
