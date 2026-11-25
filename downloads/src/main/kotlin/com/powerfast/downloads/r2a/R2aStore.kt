package com.powerfast.downloads.r2a

import com.powerfast.core.r2.mirror.ServerStat
import com.powerfast.core.r2.mirror.ServerStats
import com.powerfast.core.r2.queue.Dependencies
import com.powerfast.core.r2.queue.NamedQueue
import com.powerfast.core.r2.queue.PriorityClass
import com.powerfast.core.r2.queue.QueueSchedule
import com.powerfast.core.r2.speed.LimiterState
import com.powerfast.core.r2.speed.Quota
import com.powerfast.core.r2.speed.QuotaUsage
import com.powerfast.core.r2.speed.SpeedLimits
import com.powerfast.downloads.db.DownloadsDatabase
import java.time.DayOfWeek

/**
 * Persistence for the R2a rules (main.db v3). All calls block: use them off the main thread, as the
 * scheduler does. The scheduler wiring is listed in docs/coverage/R2A_COVERAGE.md ("lead wiring").
 */
class R2aStore(private val db: DownloadsDatabase) {
    private val dao: R2aDao get() = db.r2a()

    // ---- queues (A-0522, A-0532, A-0534, A-0525, A-0520, A-0540, A-0541) ----

    /** The built-in queue exists from the first call on; it cannot be deleted. */
    fun mainQueueId(): Long = dao.queues().firstOrNull { it.name == MAIN_NAME }?.id ?: dao.insertQueue(toEntity(NamedQueue(0, MAIN_NAME)))

    fun queues(): List<NamedQueue> {
        mainQueueId()
        return dao.queues().map { fromEntity(it) }
    }

    /** @throws IllegalArgumentException for an empty or duplicate name. */
    fun createQueue(q: NamedQueue): Long {
        val name = q.name.trim()
        require(name.isNotEmpty() && name.length <= 60) { "queue name must have 1 to 60 characters" }
        require(dao.queues().none { it.name.equals(name, ignoreCase = true) }) { "a queue with this name exists" }
        return dao.insertQueue(toEntity(q.copy(id = 0, name = name)))
    }

    fun updateQueue(q: NamedQueue) {
        val old = dao.queue(q.id) ?: throw IllegalArgumentException("no such queue")
        val name = if (old.name == MAIN_NAME) MAIN_NAME else q.name.trim()
        require(name.isNotEmpty() && dao.queues().none { it.id != q.id && it.name.equals(name, ignoreCase = true) }) { "bad or duplicate queue name" }
        dao.updateQueue(toEntity(q.copy(name = name)).copy(id = q.id))
    }

    /** A-0540 start / stop queue. */
    fun setRunning(queueId: Long, running: Boolean) {
        val q = dao.queue(queueId) ?: return
        dao.updateQueue(q.copy(running = running))
    }

    /** Deleting a queue moves its tasks to the main queue; the main queue stays. */
    fun deleteQueue(queueId: Long): Boolean {
        val main = mainQueueId()
        if (queueId == main || dao.queue(queueId) == null) return false
        db.runInTransaction(Runnable {
            dao.moveTasks(queueId, main)
            dao.deleteQueue(queueId)
        })
        return true
    }

    // ---- per-task options (A-0527, A-0528, A-0530, A-0547, R-0046) ----

    data class TaskOptions(val queueId: Long?, val priorityClass: PriorityClass = PriorityClass.NORMAL, val forced: Boolean = false, val optionsJson: String? = null)

    fun options(taskId: Long): TaskOptions? = dao.option(taskId)?.let { fromEntity(it) }

    fun allOptions(): Map<Long, TaskOptions> = dao.options().associate { it.taskId to fromEntity(it) }

    /** [queueId] null = no queue. A queue id that does not exist falls back to the main queue. */
    fun setOptions(taskId: Long, o: TaskOptions) {
        val q = o.queueId?.let { if (dao.queue(it) != null) it else mainQueueId() }
        dao.putOption(TaskOptionEntity(taskId, q, o.priorityClass.name, o.forced, o.optionsJson))
    }

    // ---- dependencies (R-0044, R-0045) ----

    fun dependencies(): Map<Long, Set<Long>> = dao.deps().groupBy({ it.taskId }, { it.dependsOnId }).mapValues { it.value.toSet() }

    /** False when the edge would close a cycle (nothing is stored). */
    fun addDependency(taskId: Long, dependsOnId: Long): Boolean {
        var ok = false
        db.runInTransaction(Runnable {
            if (Dependencies.canAdd(dependencies(), taskId, dependsOnId)) {
                dao.addDep(TaskDepEntity(taskId, dependsOnId))
                ok = true
            }
        })
        return ok
    }

    fun removeDependency(taskId: Long, dependsOnId: Long) = dao.removeDep(taskId, dependsOnId)

    /** Call when a task is deleted: edges pointing at it go away (edges from it cascade with the task row). */
    fun onTaskDeleted(taskId: Long) = dao.removeDepsOn(taskId)

    // ---- server profile (A-0105) ----

    fun loadStats(into: ServerStats) {
        into.load(dao.stats().joinToString("\n") {
            "host=${it.host}, protocol=${it.protocol}, sc_avg_speed=${it.singleSpeed}, mc_avg_speed=${it.multiSpeed}, last_updated=${it.lastUpdated}, counter=${it.counter}, status=${it.status}"
        })
    }

    fun saveStats(stats: ServerStats, nowSeconds: Long, timeoutSeconds: Long = 86_400) {
        db.runInTransaction(Runnable {
            dao.expireStats(nowSeconds - timeoutSeconds)
            dao.putStats(stats.all().map { toEntity(it) })
        })
    }

    // ---- small state (A-0118 limiter, A-0127 quota) ----

    fun limiterState(nowMillis: Long): LimiterState = SpeedLimits.restore(SpeedLimits.decode(dao.get(KEY_LIMITER)), nowMillis)

    fun saveLimiterState(s: LimiterState) = dao.put(KvEntity(KEY_LIMITER, SpeedLimits.encode(s)))

    fun quotaUsage(): QuotaUsage = Quota.decode(dao.get(KEY_QUOTA))

    fun saveQuotaUsage(u: QuotaUsage) = dao.put(KvEntity(KEY_QUOTA, Quota.encode(u)))

    fun value(key: String): String? = dao.get(USER_PREFIX + key)

    fun setValue(key: String, value: String?) = if (value == null) dao.remove(USER_PREFIX + key) else dao.put(KvEntity(USER_PREFIX + key, value))

    companion object {
        const val MAIN_NAME = "main"
        private const val KEY_LIMITER = "limiter"
        private const val KEY_QUOTA = "quota"
        private const val USER_PREFIX = "u."

        private val DAYS = DayOfWeek.values()

        fun daysToMask(days: Set<DayOfWeek>): Int = days.fold(0) { m, d -> m or (1 shl (d.value - 1)) }

        fun maskToDays(mask: Int): Set<DayOfWeek> = DAYS.filter { mask and (1 shl (it.value - 1)) != 0 }.toSet()

        fun toEntity(q: NamedQueue): QueueEntity = QueueEntity(
            id = q.id, name = q.name, maxSimultaneous = q.maxSimultaneous.coerceIn(1, 32), running = q.running,
            scheduleStart = q.schedule?.startMinuteOfDay?.coerceIn(0, 1439), scheduleStop = q.schedule?.stopMinuteOfDay?.coerceIn(0, 1439),
            scheduleDays = q.schedule?.let { daysToMask(it.days) } ?: 127, scheduleOnce = q.schedule?.once ?: false,
            periodicMinutes = q.periodicMinutes.coerceAtLeast(0), lastPeriodicRun = q.lastPeriodicRunMillis,
            randomDelayMin = q.randomDelayMinMs.coerceAtLeast(0), randomDelayMax = q.randomDelayMaxMs.coerceAtLeast(0),
            speedLimit = q.speedLimitBytesPerSecond.coerceAtLeast(0), keepResults = q.keepResults.coerceAtLeast(0), sortRank = q.rank,
        )

        fun fromEntity(e: QueueEntity): NamedQueue = NamedQueue(
            id = e.id, name = e.name, maxSimultaneous = e.maxSimultaneous, running = e.running,
            schedule = e.scheduleStart?.let { QueueSchedule(it, e.scheduleStop, maskToDays(e.scheduleDays), e.scheduleOnce) },
            periodicMinutes = e.periodicMinutes, lastPeriodicRunMillis = e.lastPeriodicRun,
            randomDelayMinMs = e.randomDelayMin, randomDelayMaxMs = e.randomDelayMax,
            speedLimitBytesPerSecond = e.speedLimit, keepResults = e.keepResults, rank = e.sortRank,
        )

        fun fromEntity(e: TaskOptionEntity): TaskOptions =
            TaskOptions(e.queueId, PriorityClass.values().firstOrNull { it.name == e.priorityClass } ?: PriorityClass.NORMAL, e.forced, e.optionsJson)

        fun toEntity(s: ServerStat): ServerStatEntity = ServerStatEntity(s.host, s.protocol, s.singleSpeed, s.multiSpeed, s.lastUpdatedSeconds, s.counter, s.status.name)
    }
}
