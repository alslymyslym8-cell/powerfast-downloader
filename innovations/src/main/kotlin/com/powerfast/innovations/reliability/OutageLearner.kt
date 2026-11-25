package com.powerfast.innovations.reliability

/**
 * N-005 — outage pattern learner. Learns, per hour of the week, how often power/network was absent, from the
 * app's own observations (one sample = one observed hour: up or down). Can be switched off by the caller.
 */
class OutageLearner(private val minDays: Int = 14) {
    private val up = IntArray(168); private val down = IntArray(168)
    private val days = HashSet<Long>()

    /** [dayIndex] = days since epoch (local), [dayOfWeek] 0..6, [hour] 0..23. */
    fun observe(dayIndex: Long, dayOfWeek: Int, hour: Int, available: Boolean) {
        val i = dayOfWeek * 24 + hour; if (available) up[i]++ else down[i]++; days += dayIndex
    }
    val ready: Boolean get() = days.size >= minDays

    /** Probability 0..1 that the hour is an outage; null before [minDays] of history or with no sample. */
    fun outageProbability(dayOfWeek: Int, hour: Int): Double? {
        if (!ready) return null
        val i = dayOfWeek * 24 + hour; val n = up[i] + down[i]
        if (n == 0) { // fall back to the same hour on all days
            var u = 0; var d = 0; for (w in 0..6) { u += up[w * 24 + hour]; d += down[w * 24 + hour] }
            return if (u + d == 0) null else d.toDouble() / (u + d)
        }
        return down[i].toDouble() / n
    }
    fun predictedOutage(dayOfWeek: Int, hour: Int): Boolean = (outageProbability(dayOfWeek, hour) ?: 0.0) >= 0.5

    /** The expected timetable of one day: 24 flags. */
    fun timetable(dayOfWeek: Int): List<Boolean> = (0..23).map { predictedOutage(dayOfWeek, it) }

    /** Checkpoint interval halves in the hour before a predicted cut (GIP criterion). */
    fun checkpointIntervalMs(baseMs: Long, dayOfWeek: Int, hour: Int): Long {
        val nextDow = if (hour == 23) (dayOfWeek + 1) % 7 else dayOfWeek
        return if (!predictedOutage(dayOfWeek, hour) && predictedOutage(nextDow, (hour + 1) % 24)) baseMs / 2 else baseMs
    }

    /** Hours of uninterrupted availability expected from [hour] (0 when the hour itself is an outage; max 48). */
    fun windowHours(dayOfWeek: Int, hour: Int): Int {
        var d = dayOfWeek; var h = hour; var n = 0
        while (n < 48 && !predictedOutage(d, h)) { n++; h++; if (h == 24) { h = 0; d = (d + 1) % 7 } }
        return n
    }

    /** Large files are kept for the long windows: does a task needing [neededHours] fit the window that starts now? */
    fun fitsWindow(neededHours: Double, dayOfWeek: Int, hour: Int): Boolean = !ready || neededHours <= windowHours(dayOfWeek, hour)

    /** Share of [actual] hours (dow, hour, wasOutage) that the model predicted correctly. */
    fun accuracy(actual: List<Triple<Int, Int, Boolean>>): Double =
        if (actual.isEmpty()) 0.0 else actual.count { predictedOutage(it.first, it.second) == it.third }.toDouble() / actual.size
}
