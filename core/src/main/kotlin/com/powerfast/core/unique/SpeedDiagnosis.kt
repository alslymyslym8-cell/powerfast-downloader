package com.powerfast.core.unique

/** R11: why a download is slow, from what the app already measures. Codes are stable; the UI turns them into text. */
object SpeedDiagnosis {
    enum class Cause {
        NOT_RUNNING, WAITING_FOR_NETWORK, APP_LIMIT, TASK_LIMIT, POLITE_LIMIT, SERVER_REFUSED, SERVER_CAP, SERVER_SLOW, ONE_CONNECTION,
        NO_RESUME, SHARED_WITH_OTHERS, WEAK_NETWORK, HIGH_DELAY, TRICKLE, NOTHING_FOUND,
    }

    /** [value] is a number for the text (bytes/s, connections, or ms, by cause); [canFix] = a setting here changes it. */
    data class Finding(val cause: Cause, val value: Long = 0, val canFix: Boolean = false)

    data class Input(
        val running: Boolean,
        val networkOk: Boolean = true,
        val speed: Long = 0,
        val globalLimit: Long = 0,
        val taskLimit: Long = 0,
        val politeLimit: Long = 0,
        val connectionsWanted: Int = 1,
        val connectionsUsed: Int = 1,
        val learnedCap: Int? = null,
        val refusals: Int = 0,
        val resumable: Boolean = true,
        val trickle: Boolean = false,
        /** Speed of every running download together. */
        val totalSpeed: Long = 0,
        val runningCount: Int = 1,
        /** What the system estimates for this network, 0 = unknown. */
        val linkEstimate: Long = 0,
        val delayMs: Long? = null,
        /** Best average this site ever gave, 0 = unknown. */
        val bestFromHost: Long = 0,
    )

    /** Most important first; never empty. */
    fun explain(i: Input): List<Finding> {
        if (!i.networkOk) return listOf(Finding(Cause.WAITING_FOR_NETWORK))
        if (!i.running) return listOf(Finding(Cause.NOT_RUNNING))
        val out = ArrayList<Finding>()
        fun atLimit(speed: Long, limit: Long) = limit > 0 && speed * 100 >= limit * 75
        if (atLimit(i.speed, i.taskLimit)) out += Finding(Cause.TASK_LIMIT, i.taskLimit, true)
        if (atLimit(i.totalSpeed, i.globalLimit)) out += Finding(Cause.APP_LIMIT, i.globalLimit, true)
        if (atLimit(i.totalSpeed, i.politeLimit)) out += Finding(Cause.POLITE_LIMIT, i.politeLimit, true)
        if (i.trickle) out += Finding(Cause.TRICKLE, 1, true)
        if (i.refusals > 0) out += Finding(Cause.SERVER_REFUSED, i.refusals.toLong())
        if (i.learnedCap != null && i.learnedCap < i.connectionsWanted) out += Finding(Cause.SERVER_CAP, i.learnedCap.toLong())
        if (!i.resumable) out += Finding(Cause.NO_RESUME, 1)
        else if (i.connectionsUsed <= 1 && !i.trickle && i.learnedCap != 1) out += Finding(Cause.ONE_CONNECTION, 1, true)
        // The download gets less than half of what moves in total: others take the rest.
        if (i.runningCount > 1 && i.speed * 2 < i.totalSpeed) out += Finding(Cause.SHARED_WITH_OTHERS, (i.runningCount - 1).toLong(), true)
        if (i.linkEstimate > 0 && i.totalSpeed * 100 >= i.linkEstimate * 60) out += Finding(Cause.WEAK_NETWORK, i.linkEstimate)
        if (i.delayMs != null && i.delayMs >= 400) out += Finding(Cause.HIGH_DELAY, i.delayMs)
        if (out.isEmpty() && i.linkEstimate > 0 && i.speed * 4 < i.linkEstimate) {
            // No limit on this side and the network could carry far more: the site itself is the slow part.
            out += Finding(Cause.SERVER_SLOW, i.bestFromHost)
        }
        return out.ifEmpty { listOf(Finding(Cause.NOTHING_FOUND)) }
    }
}
