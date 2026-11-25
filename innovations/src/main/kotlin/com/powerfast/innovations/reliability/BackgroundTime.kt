package com.powerfast.innovations.reliability

/**
 * N-009 / FR-374 — background time meter and execution-host hand-over. Pure decision logic; the Android side
 * feeds it the platform facts (dataSync foreground-service budget of Android 15+: 6 h per 24 h; a
 * user-initiated data transfer job has no such budget but needs the network constraint and a user start).
 */
object BackgroundTime {
    enum class Host { USER_INITIATED_JOB, FOREGROUND_SERVICE, NONE }
    enum class Action { STAY, MOVE_TO_JOB, MOVE_TO_SERVICE, ASK_ONE_TAP, PAUSE_SAFELY }

    data class Facts(
        val host: Host,
        /** Milliseconds of dataSync service time already used in the rolling 24 h; null when the platform has no budget (API < 35). */
        val serviceUsedMs: Long?,
        val serviceBudgetMs: Long = 6 * 3_600_000L,
        val jobAllowed: Boolean,            // API 34+, permission and network constraint satisfied
        val appVisible: Boolean,            // a job/service may only be started while visible (or with an exemption)
        val remainingWorkMs: Long?,         // ETA of the running queue; null = unknown
    )
    data class Meter(val leftMs: Long?, val unlimited: Boolean, val action: Action, val reasonCode: String)

    /** Hand over [marginMs] before the budget ends so the checkpoint is written by the old host first. */
    fun evaluate(f: Facts, marginMs: Long = 5 * 60_000L): Meter {
        val left = f.serviceUsedMs?.let { (f.serviceBudgetMs - it).coerceAtLeast(0) }
        return when (f.host) {
            Host.USER_INITIATED_JOB -> Meter(null, true, Action.STAY, "job_no_budget")
            Host.NONE -> when {
                f.jobAllowed && f.appVisible -> Meter(left, true, Action.MOVE_TO_JOB, "start_job")
                left != null && left <= marginMs -> Meter(left, false, Action.ASK_ONE_TAP, "budget_spent_needs_tap")
                f.appVisible -> Meter(left, left == null, Action.MOVE_TO_SERVICE, "start_service")
                else -> Meter(left, false, Action.ASK_ONE_TAP, "needs_visible_start")
            }
            Host.FOREGROUND_SERVICE -> when {
                left == null -> Meter(null, true, Action.STAY, "service_no_budget")
                left > marginMs && (f.remainingWorkMs == null || f.remainingWorkMs + marginMs <= left) -> Meter(left, false, Action.STAY, "fits_budget")
                f.jobAllowed && f.appVisible -> Meter(left, false, Action.MOVE_TO_JOB, "budget_low_move_to_job")
                left > marginMs -> Meter(left, false, Action.ASK_ONE_TAP, "work_exceeds_budget")
                f.jobAllowed -> Meter(left, false, Action.ASK_ONE_TAP, "budget_low_needs_tap")
                else -> Meter(left, false, Action.PAUSE_SAFELY, "budget_spent")
            }
        }
    }

    /** After a reboot: one "continue downloads" card when unfinished tasks were running before the shutdown. */
    data class RebootCard(val show: Boolean, val taskCount: Int, val bytesLeft: Long)
    fun rebootCard(interrupted: List<Long?>): RebootCard = RebootCard(interrupted.isNotEmpty(), interrupted.size, interrupted.sumOf { it ?: 0L })
}
