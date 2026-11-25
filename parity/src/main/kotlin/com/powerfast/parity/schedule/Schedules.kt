package com.powerfast.parity.schedule

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

enum class ScheduledAction { START, STOP, PAUSE, UNPAUSE }

/**
 * A weekly scheduler rule (B-0594, B-0597, B-0600, B-0603, B-0606, B-0612): on the chosen weekdays at a time,
 * do an action for a queue (null = all downloads). Rules are evaluated in the device time zone.
 */
data class ScheduleRule(
    val id: String, val enabled: Boolean, val days: Set<DayOfWeek>, val time: LocalTime, val action: ScheduledAction,
    val queue: String? = null, val wifiOnly: Boolean = false, val wakeDevice: Boolean = false,
) {
    /** The next time this rule fires strictly after [afterMillis], or null if it can never fire. */
    fun nextFire(afterMillis: Long, zone: ZoneId): Long? {
        if (!enabled || days.isEmpty()) return null
        val after = Instant.ofEpochMilli(afterMillis).atZone(zone)
        for (add in 0L..7L) {
            val day = after.toLocalDate().plusDays(add)
            if (day.dayOfWeek !in days) continue
            // A time skipped by a daylight-saving change moves forward to the next valid time (ZonedDateTime rule).
            val t = ZonedDateTime.of(day, time, zone)
            if (t.isAfter(after)) return t.toInstant().toEpochMilli()
        }
        return null
    }

    fun encode(): String = listOf(id, if (enabled) "1" else "0", days.sortedBy { it.value }.joinToString(",") { it.value.toString() }, "%02d:%02d".format(java.util.Locale.ROOT, time.hour, time.minute),
        action.name, queue ?: "", if (wifiOnly) "1" else "0", if (wakeDevice) "1" else "0").joinToString("|")

    companion object {
        fun decode(line: String): ScheduleRule? = runCatching {
            val p = line.split('|'); val (h, m) = p[3].split(':').map { it.toInt() }
            ScheduleRule(p[0], p[1] == "1", p[2].split(',').filter { it.isNotEmpty() }.map { DayOfWeek.of(it.toInt()) }.toSet(), LocalTime.of(h, m), ScheduledAction.valueOf(p[4]),
                p.getOrNull(5)?.ifEmpty { null }, p.getOrNull(6) == "1", p.getOrNull(7) == "1")
        }.getOrNull()
    }
}

class Scheduler(val rules: List<ScheduleRule>, val autoSchedulingDisabled: Boolean = false) {
    data class Due(val rule: ScheduleRule, val atMillis: Long)

    /** The earliest upcoming fire of any rule (for one exact alarm), or null. */
    fun next(afterMillis: Long, zone: ZoneId): Due? =
        if (autoSchedulingDisabled) null else rules.mapNotNull { r -> r.nextFire(afterMillis, zone)?.let { Due(r, it) } }.minByOrNull { it.atMillis }

    /** Rules that fired in (lastCheckMillis, nowMillis], oldest first; used after a missed alarm or a reboot. */
    fun firedBetween(lastCheckMillis: Long, nowMillis: Long, zone: ZoneId): List<Due> {
        if (autoSchedulingDisabled) return emptyList()
        val out = ArrayList<Due>()
        for (r in rules) { var t = r.nextFire(lastCheckMillis, zone); var guard = 0
            while (t != null && t <= nowMillis && guard++ < 64) { out += Due(r, t); t = r.nextFire(t, zone) } }
        return out.sortedBy { it.atMillis }
    }

    /**
     * The state each queue should be in now: the last action that fired wins. A START with wifiOnly on a
     * metered network is held back (B-0597).
     */
    fun effective(lastCheckMillis: Long, nowMillis: Long, zone: ZoneId, onUnmetered: Boolean): Map<String?, ScheduledAction> {
        val out = LinkedHashMap<String?, ScheduledAction>()
        for (d in firedBetween(lastCheckMillis, nowMillis, zone)) {
            if ((d.rule.action == ScheduledAction.START || d.rule.action == ScheduledAction.UNPAUSE) && d.rule.wifiOnly && !onUnmetered) continue
            out[d.rule.queue] = d.rule.action
        }
        return out
    }

    fun encode(): String = rules.joinToString("\n") { it.encode() }
    companion object { fun decode(text: String?, disabled: Boolean = false) = Scheduler(text?.lines()?.mapNotNull { ScheduleRule.decode(it) } ?: emptyList(), disabled) }
}

/** What the app does when everything is finished (B-0613, C-0329, C-0185): a cancellable warning comes first. */
enum class AfterAction { NOTHING, STOP_SERVICE, CLOSE_APP, NOTIFY_ONLY }

object AfterCompletion {
    const val WARNING_SECONDS = 15
    data class Plan(val action: AfterAction, val warnSeconds: Int)

    /** Nothing happens while anything is active, waiting or scheduled; destructive actions always get a countdown. */
    fun plan(action: AfterAction, active: Int, waiting: Int, justFinished: Boolean): Plan? {
        if (action == AfterAction.NOTHING || !justFinished || active > 0 || waiting > 0) return null
        return Plan(action, if (action == AfterAction.CLOSE_APP) WARNING_SECONDS else 0)
    }
}

/** Quit warning listing the downloads that cannot be resumed (FDM-0028) and back-press behaviour (C-0331, TDM-0064). */
object ExitRules {
    enum class BackAction { EXIT, PRESS_AGAIN_TO_EXIT, MINIMIZE, ASK }
    const val PRESS_AGAIN_WINDOW_MILLIS = 2000L

    /** True = leave now. [lastBackMillis] is the previous back press, or null. */
    fun shouldExit(action: BackAction, lastBackMillis: Long?, nowMillis: Long): Boolean = when (action) {
        BackAction.EXIT, BackAction.MINIMIZE -> true
        BackAction.PRESS_AGAIN_TO_EXIT -> lastBackMillis != null && nowMillis - lastBackMillis in 0..PRESS_AGAIN_WINDOW_MILLIS
        BackAction.ASK -> false
    }

    data class Running(val name: String, val resumable: Boolean, val downloadedBytes: Long)
    /** Names that would lose progress if the app stopped now (not resumable and already started). */
    fun notResumable(running: List<Running>): List<String> = running.filter { !it.resumable && it.downloadedBytes > 0 }.map { it.name }
}
