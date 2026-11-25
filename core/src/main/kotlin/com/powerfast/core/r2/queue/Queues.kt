package com.powerfast.core.r2.queue

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.random.Random

/**
 * A-0522 multiple named queues with A-0532 simultaneous files per queue, A-0534 per-queue start/stop schedule,
 * A-0525 periodic runs, A-0519 one at a time, A-0520 random delay, A-0552 kept-results limit.
 * Queue id 0 is the built-in main queue; a task with queue id null runs without a queue (A-0530).
 */
data class NamedQueue(
    val id: Long,
    val name: String,
    /** A-0532; A-0519 = 1. */
    val maxSimultaneous: Int = 3,
    /** A-0540: a stopped queue starts nothing until started (by the user or its schedule). */
    val running: Boolean = true,
    val schedule: QueueSchedule? = null,
    /** A-0525: run again every this many minutes (re-queues its "periodic" items); 0 = off. */
    val periodicMinutes: Int = 0,
    val lastPeriodicRunMillis: Long = 0,
    /** A-0520: wait a random time in this range before each start (ms). */
    val randomDelayMinMs: Long = 0,
    val randomDelayMaxMs: Long = 0,
    /** Speed limit shared by the queue's tasks; 0 = none. */
    val speedLimitBytesPerSecond: Long = 0,
    /** A-0552: completed entries kept in the list; 0 = keep all. */
    val keepResults: Int = 0,
    /** Order among queues when the global limit is the bottleneck (lower first). */
    val rank: Int = 0,
) {
    companion object {
        const val MAIN_ID = 0L
    }
}

/** A-0534: the queue may start downloads only inside [start, stop) on the chosen days; stop < start spans midnight. */
data class QueueSchedule(
    val startMinuteOfDay: Int,
    val stopMinuteOfDay: Int?,
    val days: Set<DayOfWeek> = DayOfWeek.values().toSet(),
    /** One-time schedule: after the first stop the schedule is dropped. */
    val once: Boolean = false,
) {
    fun isOpen(nowMillis: Long, zone: ZoneId): Boolean {
        val now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), zone)
        val minute = now.hour * 60 + now.minute
        val stop = stopMinuteOfDay
        if (stop == null) return now.dayOfWeek in days && minute >= startMinuteOfDay
        if (stop == startMinuteOfDay) return now.dayOfWeek in days
        return if (startMinuteOfDay < stop) {
            now.dayOfWeek in days && minute in startMinuteOfDay until stop
        } else {
            // spans midnight: the evening part belongs to today, the morning part to yesterday's day
            (now.dayOfWeek in days && minute >= startMinuteOfDay) || (now.dayOfWeek.minus(1) in days && minute < stop)
        }
    }

    /** Next time the window opens at or after [nowMillis] (now if open); null if no day is selected. */
    fun nextOpenMillis(nowMillis: Long, zone: ZoneId): Long? {
        if (days.isEmpty()) return null
        if (isOpen(nowMillis, zone)) return nowMillis
        val now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), zone)
        for (d in 0..7) {
            val day = now.toLocalDate().plusDays(d.toLong())
            if (day.dayOfWeek !in days) continue
            val t = day.atTime(LocalTime.of(startMinuteOfDay / 60, startMinuteOfDay % 60)).atZone(zone)
            if (!t.isBefore(now)) return t.toInstant().toEpochMilli()
        }
        return null
    }
}

/** R-0046 priority classes. Higher classes pre-empt lower ones; inside a class running time is shared. */
enum class PriorityClass(val level: Int) { BACKGROUND(0), NORMAL(1), HIGH(2), URGENT(3) }

data class QueuedTask(
    val id: Long,
    /** null = "download without a queue" (A-0530): only the global limit applies. */
    val queueId: Long?,
    val position: Int,
    /** A-0547 per-download priority inside the class: higher first. */
    val priority: Int = 0,
    val priorityClass: PriorityClass = PriorityClass.NORMAL,
    val eligible: Boolean = true,
    /** A-0540 "Start now": ignores queue limits, the queue's running flag and schedule (not the network rule). */
    val forced: Boolean = false,
    /** R-0044: ids of tasks that must complete first. */
    val dependsOn: Set<Long> = emptySet(),
    val notBeforeMillis: Long = 0,
    /** For time-sharing: when this run started (running tasks only). */
    val runningSinceMillis: Long = 0,
)

object QueueEngine {
    data class Limits(
        /** A-0515: independent limits. */
        val maxTasks: Int = 3,
        val maxStreamTasks: Int = 2,
        val maxTorrentTasks: Int = 3,
    )

    data class Decision(val start: List<Long>, val preempt: List<Long>, val waiting: Map<Long, String>)

    private val ORDER = compareByDescending<QueuedTask> { it.forced }
        .thenByDescending { it.priorityClass.level }
        .thenByDescending { it.priority }
        .thenBy { it.position }
        .thenBy { it.id }

    /**
     * Decides which waiting tasks start and which running ones yield.
     * [completed] / [failed] feed the dependency rules. Pre-emption (R-0046): a waiting task of a higher class
     * takes the slot of the lowest-class running task when no slot is free. Time-sharing: when [timeSliceMs] > 0
     * and a waiting task of the SAME class exists, a running task that has run longer than the slice yields.
     */
    fun decide(
        queues: List<NamedQueue>,
        waiting: List<QueuedTask>,
        running: List<QueuedTask>,
        maxTasks: Int,
        nowMillis: Long,
        zone: ZoneId,
        completed: Set<Long> = emptySet(),
        failed: Set<Long> = emptySet(),
        preemption: Boolean = true,
        timeSliceMs: Long = 0,
    ): Decision {
        val byId = queues.associateBy { it.id }
        val why = LinkedHashMap<Long, String>()
        val runningPerQueue = HashMap<Long, Int>()
        running.forEach { t -> t.queueId?.let { runningPerQueue[it] = (runningPerQueue[it] ?: 0) + 1 } }
        var free = maxTasks.coerceAtLeast(1) - running.size
        val start = ArrayList<Long>()
        val preempt = ArrayList<Long>()
        val victims = running.filter { !it.forced }.sortedWith(compareBy<QueuedTask>({ it.priorityClass.level }, { it.priority }, { -it.position })).toMutableList()

        val queueRank = Comparator<QueuedTask> { a, b ->
            val ra = a.queueId?.let { byId[it]?.rank } ?: -1
            val rb = b.queueId?.let { byId[it]?.rank } ?: -1
            ra.compareTo(rb)
        }
        for (t in waiting.sortedWith(ORDER.then(queueRank))) {
            if (!t.eligible) {
                why[t.id] = "NOT_ELIGIBLE"
                continue
            }
            if (t.dependsOn.any { it in failed }) {
                why[t.id] = "DEPENDENCY_FAILED"
                continue
            }
            if (!t.dependsOn.all { it in completed }) {
                why[t.id] = "WAITING_DEPENDENCY"
                continue
            }
            if (nowMillis < t.notBeforeMillis) {
                why[t.id] = "DELAY"
                continue
            }
            val q = t.queueId?.let { byId[it] }
            if (t.queueId != null && q == null) {
                why[t.id] = "QUEUE_MISSING"
                continue
            }
            if (q != null && !t.forced) {
                if (!q.running) {
                    why[t.id] = "QUEUE_STOPPED"
                    continue
                }
                if (q.schedule != null && !q.schedule.isOpen(nowMillis, zone)) {
                    why[t.id] = "OUTSIDE_QUEUE_SCHEDULE"
                    continue
                }
                if ((runningPerQueue[q.id] ?: 0) >= q.maxSimultaneous.coerceAtLeast(1)) {
                    why[t.id] = "QUEUE_LIMIT"
                    continue
                }
            }
            if (free > 0 || t.forced) {
                start += t.id
                if (!t.forced) free--
                q?.let { runningPerQueue[it.id] = (runningPerQueue[it.id] ?: 0) + 1 }
                continue
            }
            val victim = victims.firstOrNull()
            if (preemption && victim != null && victim.priorityClass.level < t.priorityClass.level) {
                victims.removeAt(0)
                preempt += victim.id
                start += t.id
                victim.queueId?.let { runningPerQueue[it] = (runningPerQueue[it] ?: 1) - 1 }
                q?.let { runningPerQueue[it.id] = (runningPerQueue[it.id] ?: 0) + 1 }
                continue
            }
            if (timeSliceMs > 0) {
                val share = victims.firstOrNull { it.priorityClass == t.priorityClass && nowMillis - it.runningSinceMillis >= timeSliceMs && (it.queueId == t.queueId || q == null || (runningPerQueue[q.id] ?: 0) < q.maxSimultaneous) }
                if (share != null) {
                    victims.remove(share)
                    preempt += share.id
                    start += t.id
                    share.queueId?.let { runningPerQueue[it] = (runningPerQueue[it] ?: 1) - 1 }
                    q?.let { runningPerQueue[it.id] = (runningPerQueue[it.id] ?: 0) + 1 }
                    continue
                }
            }
            why[t.id] = "GLOBAL_LIMIT"
        }
        return Decision(start, preempt, why)
    }

    /** A-0520: the delay before a start; 0 when the queue has no range. */
    fun randomDelayMs(q: NamedQueue, random: Random = Random.Default): Long {
        val lo = q.randomDelayMinMs.coerceAtLeast(0)
        val hi = q.randomDelayMaxMs.coerceAtLeast(lo)
        return if (hi == 0L) 0 else if (hi == lo) lo else lo + random.nextLong(hi - lo + 1)
    }

    /** A-0525: true when the queue's periodic run is due. */
    fun periodicDue(q: NamedQueue, nowMillis: Long): Boolean =
        q.periodicMinutes > 0 && nowMillis - q.lastPeriodicRunMillis >= q.periodicMinutes * 60_000L

    /** A-0515: the limit that applies to a task of [kind] ("HTTP", "STREAM", "TORRENT"). */
    fun limitFor(kind: String, l: Limits): Int = when (kind.uppercase()) {
        "STREAM", "HLS", "DASH" -> l.maxStreamTasks
        "TORRENT" -> l.maxTorrentTasks
        else -> l.maxTasks
    }.coerceAtLeast(1)
}

/** A-0545 queue position on add, A-0527 queue selection on add, A-0528 context actions, A-0541 clear, TDM-0163 enqueue / reset. */
object QueueOps {
    enum class AddPosition { TOP, BOTTOM, AFTER_CURRENT }

    /** New order of ids after inserting [newId]. [runningIds] are at the head for AFTER_CURRENT. */
    fun insert(orderedIds: List<Long>, newId: Long, where: AddPosition, runningIds: Set<Long> = emptySet()): List<Long> {
        val list = orderedIds.filter { it != newId }.toMutableList()
        when (where) {
            AddPosition.TOP -> list.add(0, newId)
            AddPosition.BOTTOM -> list.add(newId)
            AddPosition.AFTER_CURRENT -> list.add(list.indexOfLast { it in runningIds } + 1, newId)
        }
        return list
    }

    /** A-0527: the queue a new download goes to: the user's choice, else a rule by file type / host, else the default. */
    data class QueueRule(val queueId: Long, val extensions: Set<String> = emptySet(), val hostSuffixes: Set<String> = emptySet())

    fun chooseQueue(chosen: Long?, fileName: String?, host: String?, rules: List<QueueRule>, defaultQueueId: Long?, existing: Set<Long>): Long? {
        if (chosen != null && chosen in existing) return chosen
        val ext = fileName?.substringAfterLast('.', "")?.lowercase().orEmpty()
        val h = host?.lowercase().orEmpty()
        for (r in rules) {
            if (r.queueId !in existing) continue
            val extHit = ext.isNotEmpty() && ext in r.extensions.map { it.lowercase().trimStart('.') }
            val hostHit = h.isNotEmpty() && r.hostSuffixes.any { s -> val x = s.lowercase().trimStart('.'); h == x || h.endsWith(".$x") }
            if (extHit || hostHit) return r.queueId
        }
        return defaultQueueId?.takeIf { it in existing }
    }

    data class Item(val id: Long, val queueId: Long?, val state: String)

    /** A-0528: move items to another queue (null = no queue); running items are moved too and keep running. */
    fun moveToQueue(items: List<Item>, ids: Set<Long>, target: Long?): List<Item> = items.map { if (it.id in ids) it.copy(queueId = target) else it }

    private val ACTIVE = setOf("RUNNING", "PROBING", "VERIFYING")
    private val FINAL = setOf("COMPLETED")

    /** A-0541 clear all queue items: which ids leave the list. Running ones only when [includeRunning]; files are never deleted here. */
    fun clear(items: List<Item>, queueId: Long?, includeRunning: Boolean = false, onlyFinished: Boolean = false): List<Long> =
        items.filter { it.queueId == queueId }
            .filter { if (onlyFinished) it.state in FINAL else includeRunning || it.state !in ACTIVE }
            .map { it.id }

    /** TDM-0163 enqueue (all or selected): paused / failed / cancelled items go back to QUEUED. */
    fun enqueue(items: List<Item>, selected: Set<Long>? = null): List<Long> =
        items.filter { (selected == null || it.id in selected) && it.state in setOf("PAUSED", "FAILED", "CANCELLED") }.map { it.id }

    /** TDM-0163 reset (all or selected): progress is dropped and the item starts over; completed items only when selected explicitly. */
    fun reset(items: List<Item>, selected: Set<Long>? = null): List<Long> =
        items.filter { if (selected == null) it.state !in FINAL && it.state !in ACTIVE else it.id in selected && it.state !in ACTIVE }.map { it.id }

    /** A-0552 kept-results limit and purge: the oldest finished entries beyond [keep] are removed from the list (files stay). */
    data class Finished(val id: Long, val completedAtMillis: Long, val failed: Boolean = false)

    fun purge(finished: List<Finished>, keep: Int, maxAgeMillis: Long = 0, nowMillis: Long = 0, keepFailed: Boolean = true): List<Long> {
        val pool = finished.filter { !(keepFailed && it.failed) }.sortedByDescending { it.completedAtMillis }
        val out = LinkedHashSet<Long>()
        if (keep > 0) pool.drop(keep).forEach { out += it.id }
        if (maxAgeMillis > 0) pool.filter { nowMillis - it.completedAtMillis > maxAgeMillis }.forEach { out += it.id }
        return out.toList()
    }
}

/** R-0044 download dependencies and R-0045 failure policy. */
object Dependencies {
    enum class FailurePolicy { CANCEL, SKIP, HOLD }

    enum class Action { CANCEL, RUN_ANYWAY, HOLD }

    /** True if adding the edge [task] → depends on [dependsOn] keeps the graph free of cycles (and is not a self-edge). */
    fun canAdd(edges: Map<Long, Set<Long>>, task: Long, dependsOn: Long): Boolean {
        if (task == dependsOn) return false
        // a cycle appears iff `task` is reachable from `dependsOn`
        val seen = HashSet<Long>()
        val stack = ArrayDeque<Long>()
        stack.addLast(dependsOn)
        while (stack.isNotEmpty()) {
            val n = stack.removeLast()
            if (n == task) return false
            if (!seen.add(n)) continue
            edges[n]?.forEach { stack.addLast(it) }
        }
        return true
    }

    /** Start order that respects the dependencies (stable by id); null if the graph has a cycle. */
    fun order(tasks: Collection<Long>, edges: Map<Long, Set<Long>>): List<Long>? {
        val all = tasks.toSortedSet()
        val indeg = HashMap<Long, Int>()
        val children = HashMap<Long, MutableList<Long>>()
        for (t in all) {
            val deps = edges[t]?.filter { it in all } ?: emptyList()
            indeg[t] = deps.size
            deps.forEach { children.getOrPut(it) { ArrayList() }.add(t) }
        }
        val ready = java.util.TreeSet(all.filter { indeg[it] == 0 })
        val out = ArrayList<Long>()
        while (ready.isNotEmpty()) {
            val n = ready.pollFirst()!!
            out += n
            for (c in children[n] ?: emptyList<Long>()) {
                indeg[c] = indeg.getValue(c) - 1
                if (indeg[c] == 0) ready.add(c)
            }
        }
        return if (out.size == all.size) out else null
    }

    /** R-0045: what each direct or indirect dependant of the failed task does. SKIP = the dependant runs without it. */
    fun onFailure(failedId: Long, edges: Map<Long, Set<Long>>, policy: FailurePolicy): Map<Long, Action> {
        val out = LinkedHashMap<Long, Action>()
        val direct = edges.filter { failedId in it.value }.keys.sorted()
        when (policy) {
            FailurePolicy.SKIP -> direct.forEach { out[it] = Action.RUN_ANYWAY }
            FailurePolicy.CANCEL, FailurePolicy.HOLD -> {
                val a = if (policy == FailurePolicy.CANCEL) Action.CANCEL else Action.HOLD
                val stack = ArrayDeque(direct)
                while (stack.isNotEmpty()) {
                    val n = stack.removeFirst()
                    if (out.containsKey(n)) continue
                    out[n] = a
                    edges.filter { n in it.value }.keys.sorted().forEach { stack.addLast(it) }
                }
            }
        }
        return out
    }

    /** A dependant deleted or completed leaves the graph; a deleted dependency counts as satisfied. */
    fun remove(edges: Map<Long, Set<Long>>, id: Long): Map<Long, Set<Long>> =
        edges.filterKeys { it != id }.mapValues { it.value - id }.filterValues { it.isNotEmpty() }
}

/** A-0516 auto-increase parallel downloads on low speed, A-0517 auto-tune from bandwidth, A-0521 pause slow downloads. */
object ConcurrencyTuning {
    /**
     * A-0516: when the sum of speeds stays under [lowSpeedThreshold] with waiting tasks, one more may run
     * (up to [hardMax]); when the link is saturated again the extra slots are given back.
     */
    fun parallelLimit(base: Int, current: Int, totalSpeed: Long, lowSpeedThreshold: Long, waiting: Int, hardMax: Int, lowForMs: Long, holdMs: Long = 15_000): Int {
        val b = base.coerceAtLeast(1)
        val max = hardMax.coerceAtLeast(b)
        if (lowSpeedThreshold <= 0) return b
        return when {
            waiting > 0 && totalSpeed < lowSpeedThreshold && lowForMs >= holdMs -> (current + 1).coerceIn(b, max)
            totalSpeed >= lowSpeedThreshold * 2 && current > b -> current - 1
            else -> current.coerceIn(b, max)
        }
    }

    /** A-0517: tasks × connections from a measured bandwidth: about 1 MiB/s per task and 256 KiB/s per connection. */
    data class Tuned(val parallelTasks: Int, val connectionsPerTask: Int)

    fun fromBandwidth(bandwidthBytesPerSecond: Long, maxTasks: Int = 8, maxConnections: Int = 16, metered: Boolean = false): Tuned {
        if (bandwidthBytesPerSecond <= 0) return Tuned(2, 4)
        var tasks = (bandwidthBytesPerSecond / (1L shl 20)).coerceIn(1, maxTasks.toLong()).toInt()
        var conns = (bandwidthBytesPerSecond / tasks / (256L * 1024)).coerceIn(1, maxConnections.toLong()).toInt()
        if (metered) {
            tasks = minOf(tasks, 2)
            conns = minOf(conns, 4)
        }
        return Tuned(tasks, conns)
    }

    data class Speed(val id: Long, val bytesPerSecond: Long, val runningForMs: Long, val pausedBySlowRule: Int = 0)

    /**
     * A-0521 pause slow downloads so others go first: with tasks waiting, a task slower than [slowThreshold]
     * for longer than [graceMs] yields its slot; it goes to the back of the queue. A task that was already
     * demoted [maxDemotions] times is left alone, so a slow server still finishes.
     */
    fun slowToPause(running: List<Speed>, waiting: Int, slowThreshold: Long, graceMs: Long = 60_000, maxDemotions: Int = 2): List<Long> {
        if (waiting <= 0 || slowThreshold <= 0) return emptyList()
        return running.filter { it.bytesPerSecond < slowThreshold && it.runningForMs >= graceMs && it.pausedBySlowRule < maxDemotions }
            .sortedBy { it.bytesPerSecond }.take(waiting).map { it.id }
    }
}

/**
 * A-0044 parallel post-processing: finished downloads are verified / moved / scanned by a bounded pool so a
 * slow checksum does not block the next download. Pure planning: which jobs run now.
 */
object PostProcessing {
    data class Job(val taskId: Long, val step: String, val bytes: Long, val sameVolumeKey: String = "")

    /** At most [parallel] jobs, and at most [perVolume] on one storage volume (two heavy reads of one SD card only slow each other). */
    fun pick(pending: List<Job>, runningJobs: List<Job>, parallel: Int, perVolume: Int = 2): List<Job> {
        var free = parallel.coerceAtLeast(1) - runningJobs.size
        val perVol = HashMap<String, Int>()
        runningJobs.forEach { perVol[it.sameVolumeKey] = (perVol[it.sameVolumeKey] ?: 0) + 1 }
        val busyTasks = runningJobs.map { it.taskId }.toMutableSet()
        val out = ArrayList<Job>()
        for (j in pending.sortedBy { it.bytes }) {
            if (free <= 0) break
            if (j.taskId in busyTasks) continue
            if ((perVol[j.sameVolumeKey] ?: 0) >= perVolume.coerceAtLeast(1)) continue
            out += j
            busyTasks += j.taskId
            perVol[j.sameVolumeKey] = (perVol[j.sameVolumeKey] ?: 0) + 1
            free--
        }
        return out
    }
}

/** A-0551 pause the real download after metadata, and FDM-0032 "save and complete". */
object EarlyStop {
    enum class AfterProbe { CONTINUE, PAUSE_FOR_REVIEW }

    /** A-0551: stop after the probe (HTTP) or the metadata (torrent/stream) so the user can pick files or a name first. */
    fun afterMetadata(pauseAfterMetadata: Boolean, userAlreadyReviewed: Boolean): AfterProbe =
        if (pauseAfterMetadata && !userAlreadyReviewed) AfterProbe.PAUSE_FOR_REVIEW else AfterProbe.CONTINUE

    enum class SaveVerdict { ALLOWED, NEEDS_CONFIRMATION, REFUSED }

    /**
     * FDM-0032: keep what has arrived as the finished file. Allowed without a question only for a stream of
     * unknown length that was written in order; a known-length file would be truncated (confirmation, and it
     * is marked incomplete); a file with holes is refused.
     */
    fun saveAndComplete(totalBytes: Long?, contiguousPrefix: Long, downloadedBytes: Long): SaveVerdict = when {
        downloadedBytes <= 0 -> SaveVerdict.REFUSED
        contiguousPrefix < downloadedBytes -> SaveVerdict.REFUSED
        totalBytes == null || totalBytes <= 0 -> SaveVerdict.ALLOWED
        contiguousPrefix >= totalBytes -> SaveVerdict.ALLOWED
        else -> SaveVerdict.NEEDS_CONFIRMATION
    }
}
