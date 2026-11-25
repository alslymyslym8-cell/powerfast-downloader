package com.powerfast.innovations.datacost

/** A queued or wish-list item as the planners see it. Higher [importance] goes first. */
data class PlanItem(val id: Long, val name: String, val bytes: Long?, val importance: Int = 0, val queuePosition: Int = 0)

/**
 * N-016 / FR-314 — use-it-before-it-expires planner: when a bundle nears expiry with balance left, propose
 * items whose total fits (balance − the user's safety margin). One approval starts them.
 */
object ExpiryPlanner {
    data class Proposal(val bundleId: String, val items: List<PlanItem>, val totalBytes: Long, val budgetBytes: Long, val wouldBeLostBytes: Long)

    fun propose(ledger: BundleLedger, bundleId: String, nowMs: Long, candidates: List<PlanItem>, safetyMarginBytes: Long,
                nearExpiryMs: Long = 24 * 3_600_000L, bytesPerSecond: Long? = null): Proposal? {
        val b = ledger.bundles().firstOrNull { it.id == bundleId } ?: return null
        if (b.kind == BundleKind.VOUCHER_TIME) return null
        val left = b.expiresAtMs - nowMs
        if (left <= 0 || left > nearExpiryMs) return null
        var budget = (ledger.spendable(bundleId) - safetyMarginBytes).coerceAtLeast(0)
        // Never propose more than can physically arrive before the expiry at the measured speed.
        if (bytesPerSecond != null && bytesPerSecond > 0) budget = minOf(budget, bytesPerSecond * (left / 1000))
        if (budget == 0L) return null
        val picked = pick(candidates, budget)
        if (picked.isEmpty()) return null
        return Proposal(bundleId, picked, picked.sumOf { it.bytes!! }, budget, ledger.remaining(bundleId))
    }

    /** Importance first, then the best fill of the budget (largest that still fits). Items of unknown size are never proposed. */
    fun pick(candidates: List<PlanItem>, budget: Long): List<PlanItem> {
        var left = budget; val out = ArrayList<PlanItem>()
        val known = candidates.filter { it.bytes != null && it.bytes > 0 }
        for (c in known.sortedWith(compareByDescending<PlanItem> { it.importance }.thenByDescending { it.bytes }.thenBy { it.queuePosition }))
            if (c.bytes!! <= left) { out += c; left -= c.bytes }
        return out
    }
}

/**
 * N-021 / FR-316 — visit mode: the user says how long the connection lasts; only tasks predicted to finish in
 * that time start, ordered by importance. The prediction error is reported after the visit.
 */
object VisitMode {
    data class Plan(val start: List<PlanItem>, val notStarted: List<PlanItem>, val predictedBytes: Long, val capacityBytes: Long)
    data class Report(val predictedBytes: Long, val actualBytes: Long, val errorPercent: Int, val finished: Int, val planned: Int)

    /** [safety] keeps a share of the time unplanned (speed is never constant); [bundleBytes] caps a voucher sold by megabytes. */
    fun plan(queue: List<PlanItem>, visitSeconds: Long, bytesPerSecond: Long, safety: Double = 0.85, bundleBytes: Long? = null): Plan {
        require(safety > 0 && safety <= 1.0)
        var capacity = (visitSeconds * bytesPerSecond * safety).toLong().coerceAtLeast(0)
        if (bundleBytes != null) capacity = minOf(capacity, bundleBytes)
        var left = capacity; val start = ArrayList<PlanItem>()
        for (c in queue.sortedWith(compareByDescending<PlanItem> { it.importance }.thenBy { it.queuePosition })) {
            val b = c.bytes ?: continue           // unknown size: the prediction cannot say it finishes
            if (b in 1..left) { start += c; left -= b }
        }
        return Plan(start, queue - start.toSet(), start.sumOf { it.bytes!! }, capacity)
    }

    fun report(plan: Plan, actualCompletedBytes: Long, finishedTasks: Int): Report {
        val err = if (plan.predictedBytes == 0L) 0 else (Math.abs(plan.predictedBytes - actualCompletedBytes) * 100 / plan.predictedBytes).toInt()
        return Report(plan.predictedBytes, actualCompletedBytes, err, finishedTasks, plan.start.size)
    }
}

/**
 * N-018 — tariff windows with their own price ("night bundle", "free hours", "friend's Wi-Fi").
 * A window is a daily span in minutes of the local day, optionally limited to days of the week and a network label.
 */
data class TariffWindow(val id: String, val name: String, val startMinute: Int, val endMinute: Int, val microPerMb: Long,
    val networkLabel: String? = null, val days: Set<Int> = (0..6).toSet()) {
    init { require(startMinute in 0..1439 && endMinute in 0..1439) { "minutes of day" } }
    val wraps: Boolean get() = endMinute <= startMinute
    val lengthMinutes: Int get() = if (wraps) 1440 - startMinute + endMinute else endMinute - startMinute
}

object TariffWindows {
    /** [dayOfWeek] 0..6 and [minuteOfDay] are local. A wrapping window belongs to the day it starts on. */
    fun isOpen(w: TariffWindow, dayOfWeek: Int, minuteOfDay: Int): Boolean =
        if (!w.wraps) dayOfWeek in w.days && minuteOfDay >= w.startMinute && minuteOfDay < w.endMinute
        else (dayOfWeek in w.days && minuteOfDay >= w.startMinute) || ((dayOfWeek + 6) % 7 in w.days && minuteOfDay < w.endMinute)

    fun openNow(ws: List<TariffWindow>, dayOfWeek: Int, minuteOfDay: Int): List<TariffWindow> = ws.filter { isOpen(it, dayOfWeek, minuteOfDay) }.sortedBy { it.microPerMb }

    /** Minutes from now until [w] next opens (0 when open). Used to arm the exact alarm. */
    fun minutesUntilOpen(w: TariffWindow, dayOfWeek: Int, minuteOfDay: Int): Int {
        if (isOpen(w, dayOfWeek, minuteOfDay)) return 0
        for (d in 0..7) { val dow = (dayOfWeek + d) % 7; if (dow !in w.days) continue
            val delta = d * 1440 + w.startMinute - minuteOfDay; if (delta > 0) return delta }
        return -1 // no day selected
    }
    fun minutesUntilClose(w: TariffWindow, dayOfWeek: Int, minuteOfDay: Int): Int {
        if (!isOpen(w, dayOfWeek, minuteOfDay)) return 0
        return if (!w.wraps || minuteOfDay < w.endMinute && !(dayOfWeek in w.days && minuteOfDay >= w.startMinute)) w.endMinute - minuteOfDay
        else if (minuteOfDay >= w.startMinute) 1440 - minuteOfDay + w.endMinute else w.endMinute - minuteOfDay
    }

    data class PriceLine(val windowId: String, val name: String, val costMicro: Long, val startsInMinutes: Int)
    /** The commit card: the price of [bytes] in every window, cheapest first. */
    fun priceCard(ws: List<TariffWindow>, bytes: Long, dayOfWeek: Int, minuteOfDay: Int): List<PriceLine> =
        ws.map { PriceLine(it.id, it.name, costMicro(bytes, it.microPerMb), minutesUntilOpen(it, dayOfWeek, minuteOfDay)) }.filter { it.startsInMinutes >= 0 }.sortedWith(compareBy({ it.costMicro }, { it.startsInMinutes }))
}

/**
 * N-019 — deadline planner: "have it by Friday morning, the cheapest way". Simulates minute by minute over the
 * windows, fills the cheapest windows first, and warns when the predicted completion passes the deadline.
 */
object DeadlinePlanner {
    data class Slot(val windowId: String, val fromMinute: Long, val toMinute: Long, val bytes: Long, val costMicro: Long)
    data class Plan(val slots: List<Slot>, val costMicro: Long, val plannedBytes: Long, val completesAtMinute: Long?, val feasible: Boolean, val shortfallBytes: Long)

    /**
     * Minutes are absolute minutes since the start of the week containing "now" (dayOfWeek*1440 + minuteOfDay).
     * [speed] gives bytes/second expected in a window (N-020 speed map or the measured speed).
     */
    fun plan(bytes: Long, nowMinute: Long, deadlineMinute: Long, windows: List<TariffWindow>, speed: (TariffWindow) -> Long): Plan {
        require(deadlineMinute >= nowMinute)
        // Open intervals of each window between now and the deadline.
        data class Iv(val w: TariffWindow, val from: Long, val to: Long)
        val ivs = ArrayList<Iv>()
        for (w in windows) { var start: Long? = null
            for (m in nowMinute until deadlineMinute) {
                val open = TariffWindows.isOpen(w, ((m / 1440) % 7).toInt(), (m % 1440).toInt())
                if (open && start == null) start = m
                if (!open && start != null) { ivs += Iv(w, start, m); start = null }
            }
            if (start != null) ivs += Iv(w, start, deadlineMinute) }
        // Cheapest first; among equal prices the earliest. A minute is used by one window only.
        val used = java.util.TreeMap<Long, Long>() // from -> to
        var left = bytes; val slots = ArrayList<Slot>()
        for (iv in ivs.sortedWith(compareBy({ it.w.microPerMb }, { it.from }))) {
            if (left <= 0) break
            var from = iv.from
            while (from < iv.to && left > 0) {
                val busy = used.floorEntry(from)?.takeIf { it.value > from }
                if (busy != null) { from = busy.value; continue }
                val to = minOf(iv.to, used.higherKey(from) ?: Long.MAX_VALUE)
                val perMinute = speed(iv.w) * 60; if (perMinute <= 0) break
                val can = (to - from) * perMinute; val take = minOf(can, left)
                val minutes = (take + perMinute - 1) / perMinute
                slots += Slot(iv.w.id, from, from + minutes, take, costMicro(take, iv.w.microPerMb)); used[from] = from + minutes
                left -= take; from += minutes
            }
        }
        val sorted = slots.sortedBy { it.fromMinute }
        return Plan(sorted, sorted.sumOf { it.costMicro }, bytes - left.coerceAtLeast(0), if (left <= 0) sorted.maxOfOrNull { it.toMinute } else null, left <= 0, left.coerceAtLeast(0))
    }

    enum class Risk { ON_TRACK, AT_RISK, WILL_MISS }
    /** Re-evaluated while running: predicted completion vs the deadline; AT_RISK inside [warnMinutes] of slack. */
    fun risk(remainingBytes: Long, nowMinute: Long, deadlineMinute: Long, windows: List<TariffWindow>, speed: (TariffWindow) -> Long, warnMinutes: Long = 60): Risk {
        if (nowMinute >= deadlineMinute) return if (remainingBytes > 0) Risk.WILL_MISS else Risk.ON_TRACK
        val p = plan(remainingBytes, nowMinute, deadlineMinute, windows, speed)
        if (!p.feasible) return Risk.WILL_MISS
        // Would it still fit if the last [warnMinutes] were lost?
        val tight = deadlineMinute - warnMinutes <= nowMinute || !plan(remainingBytes, nowMinute, deadlineMinute - warnMinutes, windows, speed).feasible
        return if (tight) Risk.AT_RISK else Risk.ON_TRACK
    }
}

/** N-020 — learned speed map: real speed by hour of week and network label. */
class SpeedMap(private val minDays: Int = 7) {
    private class Cell { var bytes = 0L; var ms = 0L }
    private val cells = HashMap<String, Cell>(); private val days = HashSet<Long>()
    private fun key(net: String, dow: Int, hour: Int) = "$net|$dow|$hour"
    fun record(network: String, dayIndex: Long, dayOfWeek: Int, hour: Int, bytes: Long, activeMs: Long) {
        if (activeMs <= 0) return; val c = cells.getOrPut(key(network, dayOfWeek, hour)) { Cell() }; c.bytes += bytes; c.ms += activeMs; days += dayIndex
    }
    val ready: Boolean get() = days.size >= minDays
    /** Bytes per second learned for the hour; falls back to the same hour on any day; null when unknown. */
    fun speed(network: String, dayOfWeek: Int, hour: Int): Long? {
        cells[key(network, dayOfWeek, hour)]?.let { return it.bytes * 1000 / it.ms }
        var b = 0L; var ms = 0L; for (d in 0..6) cells[key(network, d, hour)]?.let { b += it.bytes; ms += it.ms }
        return if (ms == 0L) null else b * 1000 / ms
    }
    fun bestHours(network: String, dayOfWeek: Int, top: Int = 3): List<Int> = (0..23).mapNotNull { h -> speed(network, dayOfWeek, h)?.let { h to it } }.sortedByDescending { it.second }.take(top).map { it.first }

    /** Seconds to fetch [bytes] starting at ([dayOfWeek],[hour],[minute]), walking the map hour by hour; [fallback] where the map is empty. */
    fun estimateSeconds(network: String, bytes: Long, dayOfWeek: Int, hour: Int, minute: Int, fallback: Long): Long? {
        var left = bytes; var d = dayOfWeek; var h = hour; var secInHour = (60 - minute) * 60L; var total = 0L
        repeat(24 * 14) {
            val s = (if (ready) speed(network, d, h) else null) ?: fallback
            if (s > 0) { val can = s * secInHour; if (can >= left) return total + (left + s - 1) / s; left -= can }
            total += secInHour; secInHour = 3600; h++; if (h == 24) { h = 0; d = (d + 1) % 7 }
        }
        return null
    }
}
