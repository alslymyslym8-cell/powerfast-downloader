package com.powerfast.rules

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

enum class HourState(val code: Char) { OFF('0'), LIMITED('1'), NORMAL('2') }

/**
 * Weekly 7 × 24 grid (S-0038): each hour of each weekday is off, limited speed, or normal. Row 0 is Monday.
 * [enabled] is the separate "scheduler on" switch: when off the grid has no effect (always NORMAL).
 * The LIMITED state also drives the torrent alternative limits (A-0376).
 */
data class WeeklyGrid(val cells: String = NORMAL_ALL, val enabled: Boolean = true, val limitedBytesPerSecond: Long = 256 * 1024) {
    init { require(cells.length == 168 && cells.all { it in "012" }) { "grid needs 168 cells of 0, 1 or 2" } }

    fun stateAt(day: DayOfWeek, hour: Int): HourState = HourState.values()[cells[(day.value - 1) * 24 + hour] - '0']

    fun stateAt(millis: Long, zone: ZoneId): HourState {
        if (!enabled) return HourState.NORMAL
        val t = ZonedDateTime.ofInstant(Instant.ofEpochMilli(millis), zone)
        return stateAt(t.dayOfWeek, t.hour)
    }

    fun set(day: DayOfWeek, hours: IntRange, state: HourState): WeeklyGrid {
        val c = cells.toCharArray()
        for (h in hours) if (h in 0..23) c[(day.value - 1) * 24 + h] = state.code
        return copy(cells = String(c))
    }

    /** Speed limit in force: 0 = downloads stopped (OFF), null = unlimited by the grid. */
    fun limitAt(millis: Long, zone: ZoneId): Long? = when (stateAt(millis, zone)) { HourState.OFF -> 0L; HourState.LIMITED -> limitedBytesPerSecond; HourState.NORMAL -> null }

    /** Next instant after [millis] when the state changes (for the wake-up alarm); null if the grid is uniform or off. */
    fun nextChange(millis: Long, zone: ZoneId): Long? {
        if (!enabled) return null
        val now = stateAt(millis, zone)
        var t = ZonedDateTime.ofInstant(Instant.ofEpochMilli(millis), zone).truncatedTo(ChronoUnit.HOURS)
        repeat(7 * 24 + 2) {
            t = t.plusHours(1)
            if (stateAt(t.dayOfWeek, t.hour) != now) return t.toInstant().toEpochMilli()
        }
        return null
    }

    companion object {
        val NORMAL_ALL = "2".repeat(168)
        fun parse(cells: String?): WeeklyGrid? = if (cells != null && cells.length == 168 && cells.all { it in "012" }) WeeklyGrid(cells) else null
    }
}

/** Named speed-limit profile (A-0120), e.g. "Night", "Mobile data". 0 or less = unlimited. */
data class SpeedProfile(val name: String, val downloadBytesPerSecond: Long, val uploadBytesPerSecond: Long = 0, val maxParallel: Int? = null, val connections: Int? = null)

/** One line of the speed schedule (A-0121): on these weekdays between [start] and [end] use [profile]. End before start wraps past midnight. */
data class SpeedSlot(val days: Set<DayOfWeek>, val start: LocalTime, val end: LocalTime, val profile: String) {
    fun covers(t: ZonedDateTime): Boolean {
        val time = t.toLocalTime()
        return if (start <= end) t.dayOfWeek in days && time >= start && time < end
        else (t.dayOfWeek in days && time >= start) || (t.dayOfWeek.minus(1) in days && time < end)
    }
}

class SpeedSchedule(val profiles: List<SpeedProfile>, val slots: List<SpeedSlot>, val defaultProfile: String? = null) {
    /** The profile in force; the first matching slot wins. Null = no limit set by the schedule. */
    fun profileAt(millis: Long, zone: ZoneId): SpeedProfile? {
        val t = ZonedDateTime.ofInstant(Instant.ofEpochMilli(millis), zone)
        val name = slots.firstOrNull { it.covers(t) }?.profile ?: defaultProfile ?: return null
        return profiles.firstOrNull { it.name.equals(name, true) }
    }

    fun nextChange(millis: Long, zone: ZoneId): Long? {
        val now = profileAt(millis, zone)
        var t = ZonedDateTime.ofInstant(Instant.ofEpochMilli(millis), zone).truncatedTo(ChronoUnit.MINUTES)
        val points = slots.flatMap { listOf(it.start, it.end) }.toSet()
        if (points.isEmpty()) return null
        repeat(8 * 24 * 60) {
            t = t.plusMinutes(1)
            if (t.toLocalTime().withSecond(0).withNano(0) in points && profileAt(t.toInstant().toEpochMilli(), zone) != now) return t.toInstant().toEpochMilli()
        }
        return null
    }
}

/** Scheduler rule types (B-0605) and what they do (B-0607, B-0601, B-0610, B-0463). Actions are a closed list: nothing runs a program. */
enum class Repeat { ONCE, HOURLY, DAILY, WEEKLY, INTERVAL }
enum class ScheduledActionType { START_ALL, STOP_ALL, SET_SPEED_LIMIT, SET_SPEED_PROFILE, SET_CONNECTIONS, SET_MAX_PARALLEL, SET_STOP_MARK, PAUSE_FOR, START_QUEUE, STOP_QUEUE, RUN_GRABBER_PROJECT, SYNC_RUN, CHECK_FEEDS, ADD_URL }

data class ScheduledAction(val type: ScheduledActionType, val value: String = "")

data class ScheduleRule(
    val id: String,
    val name: String,
    val repeat: Repeat,
    val action: ScheduledAction,
    /** ONCE: the instant. INTERVAL: first run. Others: unused. */
    val atMillis: Long = 0,
    /** DAILY / WEEKLY: local time of day. HOURLY: only the minute is used. */
    val time: LocalTime = LocalTime.MIDNIGHT,
    val days: Set<DayOfWeek> = emptySet(),
    val intervalMinutes: Long = 0,
    val enabled: Boolean = true,
    /** How late a missed run may still fire (e.g. the phone was off); later than this it is skipped. */
    val graceMinutes: Long = 30,
) {
    /** First fire time strictly after [afterMillis]; null when the rule will never fire again. */
    fun nextFire(afterMillis: Long, zone: ZoneId): Long? {
        if (!enabled) return null
        val after = ZonedDateTime.ofInstant(Instant.ofEpochMilli(afterMillis), zone)
        return when (repeat) {
            Repeat.ONCE -> atMillis.takeIf { it > afterMillis }
            Repeat.INTERVAL -> {
                if (intervalMinutes <= 0) return null
                val step = intervalMinutes * 60_000
                if (afterMillis < atMillis) atMillis else atMillis + ((afterMillis - atMillis) / step + 1) * step
            }
            Repeat.HOURLY -> {
                var t = after.truncatedTo(ChronoUnit.HOURS).withMinute(time.minute)
                if (!t.isAfter(after)) t = t.plusHours(1)
                t.toInstant().toEpochMilli()
            }
            Repeat.DAILY, Repeat.WEEKLY -> {
                val wanted = if (repeat == Repeat.WEEKLY) days else DayOfWeek.values().toSet()
                if (wanted.isEmpty()) return null
                for (d in 0L..7L) {
                    val day = after.toLocalDate().plusDays(d)
                    if (day.dayOfWeek !in wanted) continue
                    val t = ZonedDateTime.of(day, time, zone)
                    if (t.isAfter(after)) return t.toInstant().toEpochMilli()
                }
                null
            }
        }
    }
}

object Scheduler {
    data class Due(val rule: ScheduleRule, val scheduledForMillis: Long, val missed: Boolean)

    /**
     * Rules to run now, given when the scheduler last looked. A run scheduled while the app was not running
     * fires once if still inside its grace time, otherwise it is reported as missed and skipped.
     */
    fun due(rules: List<ScheduleRule>, lastCheckMillis: Long, nowMillis: Long, zone: ZoneId): List<Due> = rules.mapNotNull { r ->
        val first = r.nextFire(lastCheckMillis, zone) ?: return@mapNotNull null
        if (first > nowMillis) return@mapNotNull null
        var latest = first
        var guard = 0
        while (guard++ < 10_000) { val n = r.nextFire(latest, zone) ?: break; if (n > nowMillis) break; latest = n }
        Due(r, latest, nowMillis - latest > r.graceMinutes * 60_000)
    }.sortedBy { it.scheduledForMillis }

    fun nextWake(rules: List<ScheduleRule>, nowMillis: Long, zone: ZoneId): Long? = rules.mapNotNull { it.nextFire(nowMillis, zone) }.minOrNull()

    /** Start mode per download (B-0611, A-0550): how a new item enters the queue. */
    enum class StartMode { NOW, QUEUED, PAUSED, AT_TIME, WITH_QUEUE_START }

    /** Launch countdown before auto-start (C-0324): seconds left, or 0 = start now; negative = cancelled by the user. */
    fun countdownLeft(startedAtMillis: Long, nowMillis: Long, seconds: Int, cancelled: Boolean): Int =
        if (cancelled) -1 else (seconds - ((nowMillis - startedAtMillis) / 1000).toInt()).coerceAtLeast(0)
}
