package com.powerfast.downloads.engine

import com.powerfast.core.engine.AlarmPlan
import com.powerfast.core.engine.DailyWindow
import com.powerfast.core.engine.HostLimits
import com.powerfast.core.engine.PortalWait
import com.powerfast.core.engine.QueueSelector
import com.powerfast.core.engine.SpaceRule
import com.powerfast.core.util.UrlKey
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.Mapping
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import com.powerfast.model.WaitReason
import java.time.ZoneId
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
        val zone = ZoneId.systemDefault()
        val window = DailyWindow.parse(settings.dailyWindow)
        // Team B: weekly days of the window (B-0595) and the power rules (B-0620/B-0621) gate the queue like the window.
        val opts = rt.extras.now()
        val hold = com.powerfast.core.r1ab.PowerRule.hold(rt.power.levelPercent, rt.power.charging, opts.pauseBelowBatteryPercent, opts.onlyWhenCharging)
        val holdDetail = when (hold) {
            com.powerfast.core.r1ab.PowerRule.Hold.BATTERY_LOW -> "battery below ${opts.pauseBelowBatteryPercent}%: waiting for the charger"
            com.powerfast.core.r1ab.PowerRule.Hold.NOT_CHARGING -> "waiting for the charger (download only when charging)"
            com.powerfast.core.r1ab.PowerRule.Hold.NONE -> null
        }
        val scheduleOpen = com.powerfast.core.r1ab.WeeklyWindow.isOpen(window, opts.windowDays, now, zone)
        val windowOpen = scheduleOpen && holdDetail == null
        val onMobile = net.connected && !net.wifi && !net.unmetered
        // A change from Wi-Fi to mobile can happen well after the initial file probe.
        fun rule(t: TaskEntity): NetworkRule {
            val configured = Mapping.enumOr(t.networkPolicy, NetworkRule.ANY)
            if (!onMobile || configured != NetworkRule.ANY || t.dataComplete) return configured
            val decision = com.powerfast.core.r1ab.MobileSizeRule.decide(
                t.totalBytes, onMobile, opts.maxSizeOnMobileBytes, opts.wifiAboveBytes,
            )
            return if (decision == com.powerfast.core.r1ab.MobileSizeRule.Decision.START) configured
                else NetworkRule.WIFI_ONLY
        }
        val maxParallel = com.powerfast.core.r1ab.ParallelCap.effective(settings.maxParallelDownloads, opts.maxParallelOnMobile, onMobile)
        val tasks = rt.dao.inStates(WORK_STATES)
        val lowSpacePaused = rt.dao.inStates(listOf(DownloadState.PAUSED.name)).filter { it.waitReason == WaitReason.LOW_SPACE.name }
        rt.unfinishedWork = tasks.isNotEmpty()
        val byId = tasks.associateBy { it.id }
        // "Start now" / "force start" overrides end when the task is no longer waiting or running.
        rt.overrides.retain(tasks.mapTo(HashSet()) { it.id })
        val running = synchronized(runners) { runners.toMap() }
        // ADM-0303: the schedule closed while there was work → tell the app (it may close itself).
        if (lastScheduleOpen && !scheduleOpen && tasks.isNotEmpty()) rt.extras.emitScheduledStop(now)
        lastScheduleOpen = scheduleOpen
        val free = rt.freeSpace()
        val threshold = settings.lowSpaceThresholdBytes

        // 1. Running tasks whose network rule no longer holds, outside the daily window, with low space,
        //    or beyond the parallel limit, yield (all through the engine's pause path: journal committed).
        for ((id, r) in running) {
            val t = byId[id] ?: continue
            when {
                !rt.network.satisfies(rule(t), net) -> r.stop(TaskRunner.Stop.NETWORK, rt.network.waitState(net))
                !windowOpen && id !in rt.overrides -> r.stop(TaskRunner.Stop.WINDOW)
                SpaceRule.shouldPause(free, threshold, null) -> r.stop(TaskRunner.Stop.LOW_SPACE)
            }
        }
        // A-0518: force-started tasks do not count against the parallel limit and are never asked to yield; A-0514: the mobile-data cap.
        val runningCandidates = running.keys.filter { !rt.overrides.isForced(it) }.mapNotNull { byId[it] }.map { QueueSelector.Candidate(it.id, it.queuePosition, true) }
        QueueSelector.excess(runningCandidates, maxParallel).forEach { running[it]?.stop(TaskRunner.Stop.YIELD) }

        // R10: bytes that running downloads still have to write are promised, not free (a real reservation is already gone from [free]).
        fun rest(t: TaskEntity): Long = if (t.dataComplete) 0 else t.totalBytes?.let { it - t.doneBytes }?.coerceAtLeast(0) ?: 0
        val promised = ArrayList<Long>()
        if (!opts.preallocate) running.keys.forEach { id -> byId[id]?.let { promised += rest(it) } }
        fun unpromised() = com.powerfast.core.unique.StorageReserve.uncommitted(free, promised)

        // 1b. Tasks paused for low space resume when space returns (API §2.2).
        for (t in lowSpacePaused) {
            val remaining = t.totalBytes?.let { it - t.doneBytes }
            if (SpaceRule.canResume(free, threshold, remaining) && SpaceRule.canResume(unpromised(), 0, remaining)) {
                rt.mutate(t.id, { it.state == DownloadState.PAUSED.name && it.waitReason == WaitReason.LOW_SPACE.name }) {
                    it.copy(state = DownloadState.QUEUED.name, waitReason = null, errorDetail = null)
                }
                rt.events.info(t.id, "SPACE_BACK", "free ${free shr 20} MiB")
            }
        }
        rt.spaceWatch = lowSpacePaused.isNotEmpty()

        // 2. Waiting tasks: park (network, portal, window, schedule, back-off, space) or make candidates.
        val candidates = ArrayList<TaskEntity>()
        var nextWake: Long? = null
        var waitingForNetwork = false
        var unmeteredOnly = true
        fun wakeAt(at: Long) { nextWake = minOf(nextWake ?: at, at) }
        for (t in tasks) {
            if (t.id in running) continue
            val state = Mapping.enumOr(t.state, DownloadState.QUEUED)
            val outsideWindow = state == DownloadState.SCHEDULED && t.waitReason == WaitReason.OUTSIDE_WINDOW.name
            val due = when {
                outsideWindow -> null
                state == DownloadState.SCHEDULED -> t.scheduledAt
                state == DownloadState.RETRYING -> t.nextRetryAt
                else -> null
            }
            if (due != null && due > now) {
                wakeAt(due)
                continue
            }
            // Captive portal: wait for a validated network (new epoch) or the growing re-check time (no budget used).
            if (state == DownloadState.WAITING_NETWORK && t.waitReason == WaitReason.CAPTIVE_PORTAL.name) {
                if (!PortalWait.canResume(net.validated, t.portalEpoch, rt.network.validationEpoch, now, t.portalRecheckAt)) {
                    t.portalRecheckAt?.let { wakeAt(it) }
                    if (!net.validated) waitingForNetwork = true
                    continue
                }
                rt.events.info(t.id, "PORTAL_CLEARED", "network validated; resuming")
            }
            if (!rt.network.satisfies(rule(t), net)) {
                waitingForNetwork = true
                if (rule(t) == NetworkRule.ANY) unmeteredOnly = false
                val wait = rt.network.waitState(net)
                if (state != wait || t.waitReason != null) rt.mutate(t.id, { it.state == t.state }) { it.copy(state = wait.name, waitReason = null) }
                continue
            }
            if (!windowOpen && t.id !in rt.overrides) {
                if (!outsideWindow || (holdDetail != null && t.errorDetail != holdDetail)) {
                    rt.mutate(t.id, { it.state == t.state }) {
                        it.copy(state = DownloadState.SCHEDULED.name, waitReason = WaitReason.OUTSIDE_WINDOW.name, errorDetail = holdDetail ?: it.errorDetail)
                    }
                }
                continue
            }
            val remaining = t.totalBytes?.let { it - t.doneBytes }
            if (!t.dataComplete && SpaceRule.shouldPause(free, threshold, remaining)) {
                rt.mutate(t.id, { it.state == t.state }) {
                    it.copy(state = DownloadState.PAUSED.name, waitReason = WaitReason.LOW_SPACE.name, errorDetail = "free space ${free shr 20} MiB is below the limit")
                }
                rt.events.warn(t.id, "LOW_SPACE", "free ${free shr 20} MiB, threshold ${threshold shr 20} MiB")
                rt.spaceWatch = true
                continue
            }
            if (state != DownloadState.QUEUED || (t.waitReason != null && t.waitReason != WaitReason.HOST_LIMIT.name)) {
                rt.mutate(t.id, { it.state == t.state }) { it.copy(state = DownloadState.QUEUED.name, waitReason = null) }
            }
            candidates += t
        }

        val stillRunning = synchronized(runners) { runners.toMap() }
        val soon = nextWake != null && nextWake!! - now <= KEEP_HOST_FOR_WAKE_MS
        // Hosted work (torrent, streams) keeps whichever host is attached alive: UIDT job, dataSync service or job.
        val wantHost = stillRunning.isNotEmpty() || candidates.isNotEmpty() || soon || rt.worksNeedHost()

        var hostCheckAt: Long? = null
        if (wantHost && !rt.hosts.ready) {
            rt.hosts.request(fromBoot)
            fromBoot = false
            // The system can drop a start without a word: look again, or the queue would stand still.
            hostCheckAt = now + com.powerfast.downloads.host.HostManager.START_MS + 1_000
        }
        if (rt.hosts.ready) {
            // A-0513: at most N downloads per host at once (0 = no limit).
            val runningByHost = stillRunning.keys.mapNotNull { byId[it] ?: rt.dao.get(it) }
                .mapNotNull { UrlKey.host(it.url) }.groupingBy { it }.eachCount()
            val counted = stillRunning.keys.count { !rt.overrides.isForced(it) }
            val free0 = (maxParallel - counted).coerceAtLeast(0)
            // A-0518: forced tasks start above the limit, up to the configured extra slots.
            val forcedNow = com.powerfast.core.r1ab.ForceSlots.select(
                candidates.filter { rt.overrides.isForced(it.id) }.map { it.id },
                stillRunning.keys.count { rt.overrides.isForced(it) },
                opts.forceExtraSlots,
            )
            val waiting = candidates.filter { !rt.overrides.isForced(it.id) }.map { HostLimits.Waiting(it.id, it.queuePosition, UrlKey.host(it.url)) }
            val toStart = forcedNow + HostLimits.select(waiting, runningByHost, free0, settings.maxDownloadsPerHost)
            if (settings.maxDownloadsPerHost > 0 && toStart.size - forcedNow.size < free0) {
                val started = toStart.toSet()
                candidates.filter { it.id !in started && !rt.overrides.isForced(it.id) && it.waitReason != WaitReason.HOST_LIMIT.name }.forEach { c ->
                    rt.mutate(c.id, { it.state == DownloadState.QUEUED.name }) { it.copy(waitReason = WaitReason.HOST_LIMIT.name) }
                }
            }
            for (id in toStart) {
                val t = byId[id] ?: continue
                if (rest(t) > 0 && SpaceRule.shouldPause(unpromised(), 0, rest(t))) {
                    rt.mutate(id, { it.state == DownloadState.QUEUED.name || it.state == t.state }) {
                        it.copy(state = DownloadState.PAUSED.name, waitReason = WaitReason.LOW_SPACE.name, errorDetail = "the free space is needed by the downloads that are already running")
                    }
                    rt.spaceWatch = true
                    continue
                }
                if (!opts.preallocate) promised += rest(t)
                val first = if (t.probed || t.dataComplete) DownloadState.RUNNING else DownloadState.PROBING
                val marked = rt.mutate(id, { it.state == DownloadState.QUEUED.name || it.state == t.state }) {
                    it.copy(state = first.name, stateReason = null, nextRetryAt = null, waitReason = null)
                } ?: continue
                val r = TaskRunner(rt, id, settings, rt.effectiveTaskLimit(marked)) { done -> onRunnerDone(done) }
                synchronized(runners) { runners[id] = r }
                r.start()
            }
        }
        if (!wantHost && synchronized(runners) { runners.isEmpty() }) {
            rt.hosts.releaseAll()
        }

        // System alarm for scheduled starts and daily-window changes (exact when allowed; B-0591).
        val scheduledStarts = tasks.filter { it.state == DownloadState.SCHEDULED.name && it.waitReason == null }.mapNotNull { it.scheduledAt }
        val weeklyChange = if (tasks.isNotEmpty()) com.powerfast.core.r1ab.WeeklyWindow.nextChange(window, opts.windowDays, now, zone) else null
        val alarmAt = listOfNotNull(AlarmPlan.nextWake(now, scheduledStarts, window, zone, hasWork = tasks.isNotEmpty()), weeklyChange).minOrNull()
        if (alarmAt != null) {
            val mode = rt.alarms.set(alarmAt, settings.exactAlarms)
            if (mode == AlarmPlan.Mode.INEXACT_NO_PERMISSION && !inexactNoticeShown) {
                inexactNoticeShown = true
                rt.events.warn(null, "ALARM_INEXACT", "exact alarms not allowed; scheduled starts may be late")
                rt.notifier.inexactAlarmNotice()
            }
            if (mode == AlarmPlan.Mode.EXACT) inexactNoticeShown = false
            wakeAt(alarmAt)
        } else {
            rt.alarms.cancel()
        }

        // Persisted wake-up for parked work (survives process death and reboot; ADR-005 second path).
        val wake = nextWake
        if (waitingForNetwork || wake != null) {
            val delayMs = if (waitingForNetwork) null else (wake!! - now).coerceAtLeast(0)
            rt.hosts.scheduleWake(unmeteredOnly = waitingForNetwork && unmeteredOnly, delayMs = delayMs)
        } else if (tasks.isEmpty()) {
            rt.hosts.cancelWake()
        }
        // Torrents and streams that wait for a network have a wake-up of their own. While a host is there they see
        // the network themselves.
        val works = if (wantHost) com.powerfast.downloads.NetworkWait.NONE else rt.worksWait()
        rt.hosts.worksWake(WakePlan.of(works, net.connected, net.unmetered))
        // In-process timer for the nearest start time, back-off end or portal re-check.
        timer?.cancel()
        listOfNotNull(wake, hostCheckAt).minOrNull()?.let { at ->
            timer = scope.launch(brain) {
                delay((at - System.currentTimeMillis()).coerceAtLeast(0) + 50)
                kick()
            }
        }
    }

    @Volatile private var inexactNoticeShown = false
    private var lastScheduleOpen = true

    private fun onRunnerDone(r: TaskRunner) {
        synchronized(runners) { if (runners[r.taskId] === r) runners.remove(r.taskId) }
        kick()
    }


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
