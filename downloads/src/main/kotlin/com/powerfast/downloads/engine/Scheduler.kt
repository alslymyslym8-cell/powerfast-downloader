package com.powerfast.downloads.engine

import com.powerfast.core.engine.QueueSelector
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.Mapping
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The queue (A-0509 max simultaneous, A-0510 implicit queue, A-0543 order): one decision loop on a single
 * thread. Every change (add, pause, network, host, runner end, timer) calls [kick]; the loop then
 * re-reads the database and starts, stops or parks tasks.
 */
internal class Scheduler(private val rt: DownloadsRuntime, private val scope: CoroutineScope, private val brain: CoroutineDispatcher) {
    private val runners = HashMap<Long, TaskRunner>() // brain thread only
    private val kicks = Channel<Unit>(Channel.CONFLATED)
    private var timer: Job? = null
    @Volatile var fromBoot = false

    fun start() {
        scope.launch(brain) {
            for (k in kicks) {
                try {
                    evaluate()
                } catch (e: Exception) {
                    // a bad row must not stop the queue; the next kick retries
                }
            }
        }
    }

    fun kick() {
        kicks.trySend(Unit)
    }

    fun runner(id: Long): TaskRunner? = synchronized(runners) { runners[id] }

    fun activeCount(): Int = synchronized(runners) { runners.size }

    /** Stops running tasks with [reason] (used on host loss and on settings that need a fresh transport). */
    fun stopAll(reason: TaskRunner.Stop, filter: (TaskRunner) -> Boolean = { true }) {
        val list = synchronized(runners) { runners.values.toList() }
        list.filter(filter).forEach { it.stop(reason) }
    }

    private fun evaluate() {
        val settings = rt.settingsNow()
        val net = rt.network.state
        val now = System.currentTimeMillis()
        val tasks = rt.dao.inStates(WORK_STATES)
        rt.unfinishedWork = tasks.isNotEmpty()
        val byId = tasks.associateBy { it.id }
        val running = synchronized(runners) { runners.toMap() }

        // 1. Running tasks whose network rule no longer holds, or beyond the parallel limit, yield.
        for ((id, r) in running) {
            val t = byId[id] ?: continue
            if (!rt.network.satisfies(rule(t), net)) r.stop(TaskRunner.Stop.NETWORK, rt.network.waitState(net))
        }
        val runningCandidates = running.keys.mapNotNull { byId[it] }.map { QueueSelector.Candidate(it.id, it.queuePosition, true) }
        QueueSelector.excess(runningCandidates, settings.maxParallelDownloads).forEach { running[it]?.stop(TaskRunner.Stop.YIELD) }

        // 2. Waiting tasks: park (network, schedule, back-off) or make candidates.
        val candidates = ArrayList<QueueSelector.Candidate>()
        var nextWake: Long? = null
        var waitingForNetwork = false
        var unmeteredOnly = true
        for (t in tasks) {
            if (t.id in running) continue
            val state = Mapping.enumOr(t.state, DownloadState.QUEUED)
            val due = when (state) {
                DownloadState.SCHEDULED -> t.scheduledAt
                DownloadState.RETRYING -> t.nextRetryAt
                else -> null
            }
            if (due != null && due > now) {
                nextWake = minOf(nextWake ?: due, due)
                continue
            }
            if (!rt.network.satisfies(rule(t), net)) {
                waitingForNetwork = true
                if (rule(t) == NetworkRule.ANY) unmeteredOnly = false
                val wait = rt.network.waitState(net)
                if (state != wait) rt.mutate(t.id, { it.state == t.state }) { it.copy(state = wait.name) }
                continue
            }
            if (state != DownloadState.QUEUED) rt.mutate(t.id, { it.state == t.state }) { it.copy(state = DownloadState.QUEUED.name) }
            candidates += QueueSelector.Candidate(t.id, t.queuePosition, true)
        }

        val stillRunning = synchronized(runners) { runners.size }
        val soon = nextWake != null && nextWake - now <= KEEP_HOST_FOR_WAKE_MS
        val wantHost = stillRunning > 0 || candidates.isNotEmpty() || soon || rt.worksNeedHost()

        if (wantHost && !rt.hosts.ready) {
            rt.hosts.request(fromBoot)
            fromBoot = false
        }
        if (rt.hosts.ready) {
            val toStart = QueueSelector.select(candidates, stillRunning, settings.maxParallelDownloads)
            for (id in toStart) {
                val t = byId[id] ?: continue
                val first = if (t.probed || t.dataComplete) DownloadState.RUNNING else DownloadState.PROBING
                val marked = rt.mutate(id, { it.state == DownloadState.QUEUED.name || it.state == t.state }) {
                    it.copy(state = first.name, stateReason = null, nextRetryAt = null)
                } ?: continue
                val r = TaskRunner(rt, id, settings, marked.speedLimit) { done -> onRunnerDone(done) }
                synchronized(runners) { runners[id] = r }
                r.start()
            }
        }
        if (!wantHost && synchronized(runners) { runners.isEmpty() }) {
            rt.hosts.releaseAll()
        }
        // Persisted wake-up for parked work (survives process death and reboot; ADR-005 second path).
        if (waitingForNetwork || nextWake != null) {
            val delayMs = if (waitingForNetwork) null else (nextWake!! - now).coerceAtLeast(0)
            rt.hosts.scheduleWake(unmeteredOnly = waitingForNetwork && unmeteredOnly, delayMs = delayMs)
        } else if (tasks.isEmpty()) {
            rt.hosts.cancelWake()
        }
        // In-process timer for the nearest start time or back-off end.
        timer?.cancel()
        nextWake?.let { at ->
            timer = scope.launch(brain) {
                delay((at - System.currentTimeMillis()).coerceAtLeast(0) + 50)
                kick()
            }
        }
    }

    private fun onRunnerDone(r: TaskRunner) {
        synchronized(runners) { if (runners[r.taskId] === r) runners.remove(r.taskId) }
        kick()
    }

    private fun rule(t: TaskEntity): NetworkRule = Mapping.enumOr(t.networkPolicy, NetworkRule.ANY)

    companion object {
        /** States the queue looks after (PAUSED, COMPLETED, FAILED and CANCELLED wait for the user). */
        val WORK_STATES = listOf(
            DownloadState.QUEUED, DownloadState.PROBING, DownloadState.RUNNING, DownloadState.WAITING_NETWORK,
            DownloadState.WAITING_WIFI, DownloadState.SCHEDULED, DownloadState.RETRYING, DownloadState.VERIFYING,
        ).map { it.name }

        val RUNNING_STATES = setOf(DownloadState.PROBING.name, DownloadState.RUNNING.name, DownloadState.VERIFYING.name)

        /** Keep the host through a short back-off rather than stopping and restarting it. */
        const val KEEP_HOST_FOR_WAKE_MS = 90_000L
    }
}
