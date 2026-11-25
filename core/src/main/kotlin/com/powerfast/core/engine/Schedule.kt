package com.powerfast.core.engine

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Daily download window (B-0593 start and stop times, B-0596 daily window): downloads run only between
 * [startMinute] and [endMinute] (minutes of the local day). A window whose start is after its end wraps
 * midnight (e.g. 01:00–07:00 is normal, 23:00–06:00 wraps). start == end means "always open".
 */
data class DailyWindow(val startMinute: Int, val endMinute: Int) {
    init {
        require(startMinute in 0 until DAY && endMinute in 0 until DAY) { "minutes must be in 0..1439" }
    }

    fun isOpen(minuteOfDay: Int): Boolean = when {
        startMinute == endMinute -> true
        startMinute < endMinute -> minuteOfDay in startMinute until endMinute
        else -> minuteOfDay >= startMinute || minuteOfDay < endMinute
    }

    fun isOpen(atMillis: Long, zone: ZoneId): Boolean = isOpen(minuteOf(atMillis, zone))

    /** The next instant after [atMillis] at which the window opens or closes; null if it never changes. */
    fun nextChange(atMillis: Long, zone: ZoneId): Long? {
        if (startMinute == endMinute) return null
        val now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(atMillis), zone)
        val candidates = listOf(startMinute, endMinute).flatMap { m ->
            (0L..1L).map { d -> at(now.toLocalDate().plusDays(d), m, zone) }
        }
        return candidates.filter { it > atMillis }.minOrNull()
    }

    /** The next opening at or after [atMillis] (now if already open). */
    fun nextOpen(atMillis: Long, zone: ZoneId): Long {
        if (isOpen(atMillis, zone)) return atMillis
        val now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(atMillis), zone)
        return (0L..1L).map { d -> at(now.toLocalDate().plusDays(d), startMinute, zone) }.filter { it > atMillis }.min()
    }

    fun format(): String = "%02d:%02d-%02d:%02d".format(startMinute / 60, startMinute % 60, endMinute / 60, endMinute % 60)

    companion object {
        const val DAY = 24 * 60

        private fun at(date: LocalDate, minute: Int, zone: ZoneId): Long =
            ZonedDateTime.of(date, LocalTime.of(minute / 60, minute % 60), zone).toInstant().toEpochMilli()

        fun minuteOf(atMillis: Long, zone: ZoneId): Int {
            val t = ZonedDateTime.ofInstant(Instant.ofEpochMilli(atMillis), zone)
            return t.hour * 60 + t.minute
        }

        /** "HH:MM-HH:MM" (also "H:MM–HH:MM"); null for blank or invalid text. */
        fun parse(text: String?): DailyWindow? {
            val m = Regex("^\\s*(\\d{1,2}):(\\d{2})\\s*[-–]\\s*(\\d{1,2}):(\\d{2})\\s*$").find(text ?: return null) ?: return null
            val (h1, m1, h2, m2) = m.destructured.toList().map { it.toInt() }
            if (h1 > 23 || h2 > 23 || m1 > 59 || m2 > 59) return null
            return DailyWindow(h1 * 60 + m1, h2 * 60 + m2)
        }
    }
}

/** Planning of the system alarm that wakes the queue (B-0590, B-0591, B-0599). */
object AlarmPlan {
    enum class Mode { EXACT, INEXACT_NO_PERMISSION, INEXACT_BY_CHOICE }

    /**
     * Android 12+ needs SCHEDULE_EXACT_ALARM granted for an exact alarm (Android 14 denies it by default on new
     * installs); below 12 exact alarms need no grant. Without it the alarm is inexact and the user is told.
     */
    fun mode(sdk: Int, canScheduleExact: Boolean, userWantsExact: Boolean): Mode = when {
        !userWantsExact -> Mode.INEXACT_BY_CHOICE
        sdk < 31 || canScheduleExact -> Mode.EXACT
        else -> Mode.INEXACT_NO_PERMISSION
    }

    /**
     * Next wake-up: the earliest future scheduled start, and — with a daily window and work waiting or running —
     * the window's next opening or closing. Null when nothing needs a wake-up.
     */
    fun nextWake(nowMillis: Long, scheduledStarts: List<Long>, window: DailyWindow?, zone: ZoneId, hasWork: Boolean): Long? {
        val starts = scheduledStarts.filter { it > nowMillis }
        val windowChange = if (window != null && hasWork) window.nextChange(nowMillis, zone) else null
        return (starts + listOfNotNull(windowChange)).minOrNull()
    }
}
