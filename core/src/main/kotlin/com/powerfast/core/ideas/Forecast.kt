package com.powerfast.core.ideas

import com.powerfast.core.engine.DailyWindow
import com.powerfast.core.r1ab.WeeklyWindow
import com.powerfast.core.util.Json
import java.time.Instant
import java.time.ZoneId

/** How fast this phone really was at each hour of the day, and whether it was on Wi-Fi then. Stays on the phone. */
class SpeedHistory {
    private val speeds = Array(24) { ArrayList<Long>() }
    private val seen = IntArray(24)
    private val wifi = IntArray(24)

    /** Average of a few minutes of real downloading. */
    @Synchronized fun measured(hour: Int, bytesPerSecond: Long) { if (bytesPerSecond > 0) speeds[hour].run { add(bytesPerSecond); if (size > KEEP) removeAt(0) } }

    @Synchronized
    fun network(hour: Int, onWifi: Boolean) {
        seen[hour]++; if (onWifi) wifi[hour]++
        // Old habits fade.
        if (seen[hour] > 200) { seen[hour] /= 2; wifi[hour] /= 2 }
    }

    val samples: Int @Synchronized get() = speeds.sumOf { it.size }

    /** The speed that was not reached in [q] of the cases, at this hour, else in the hours beside it, else at any time. */
    @Synchronized
    fun speed(hour: Int, q: Double): Long? {
        for (near in listOf(listOf(0), listOf(0, 1, 23), (0..23).toList())) {
            val s = near.flatMap { speeds[(hour + it) % 24] }.sorted()
            if (s.size >= (if (near.size == 24) 1 else 3)) return s[((s.size - 1) * q).toInt()]
        }
        return null
    }

    @Synchronized fun wifiShare(hour: Int): Double? = if (seen[hour] < 3) null else wifi[hour].toDouble() / seen[hour]

    @Synchronized fun toJson(): String = Json.stringify(mapOf("speeds" to speeds.map { it.toList() }, "seen" to seen.toList(), "wifi" to wifi.toList()))

    @Synchronized
    fun load(text: String?) {
        val o = runCatching { Json.parseObject(text ?: return) }.getOrNull() ?: return
        fun ints(k: String) = (o[k] as? List<*>)?.map { (it as? Number)?.toInt() ?: 0 }?.takeIf { it.size == 24 }
        (o["speeds"] as? List<*>)?.takeIf { it.size == 24 }?.forEachIndexed { h, l -> speeds[h].clear(); (l as? List<*>)?.forEach { n -> (n as? Number)?.let { speeds[h].add(it.toLong()) } } }
        ints("seen")?.forEachIndexed { h, n -> seen[h] = n }
        ints("wifi")?.forEachIndexed { h, n -> wifi[h] = n }
    }

    private companion object { const val KEEP = 30 }
}

/**
 * Idea 4: plays the queue forward with the app's own rules. Three runs (slow, usual, fast hours of the past) give a
 * range, because one exact time would be a lie.
 */
object Forecast {
    data class Task(val id: Long, val name: String, val done: Long, val total: Long?, val wifiOnly: Boolean, val limit: Long = 0, val startAt: Long = 0, val paused: Boolean = false)
    data class Rules(val parallel: Int, val window: DailyWindow?, val days: Set<Int> = emptySet(), val globalLimit: Long = 0, val onWifiNow: Boolean = true)
    data class Line(val id: Long, val name: String, val early: Long?, val likely: Long?, val late: Long?, val course: List<Float>)

    class Result(val startMs: Long, val stepMs: Long, val lines: List<Line>) {
        /** How far [line] usually is at [at]: 0 to 1. */
        fun at(line: Line, at: Long): Float = line.course[((at - startMs) / stepMs).toInt().coerceIn(0, line.course.size - 1)]
        val hours: Int get() = ((lines.firstOrNull()?.course?.size ?: 1) - 1) * (stepMs / 60_000).toInt() / 60
    }

    fun run(tasks: List<Task>, rules: Rules, h: SpeedHistory, now: Long, zone: ZoneId, hours: Int = 24, fallbackSpeed: Long = 0): Result {
        val runs = listOf(0.8 to 0.25, 0.5 to 0.5, 0.2 to 0.75).map { (q, need) -> play(tasks, rules, h, now, zone, hours, q, need, fallbackSpeed) }
        return Result(now, STEP, tasks.map { t ->
            Line(t.id, t.name, runs[0].first[t.id], runs[1].first[t.id], runs[2].first[t.id], runs[1].second.getValue(t.id))
        })
    }

    private fun play(tasks: List<Task>, r: Rules, h: SpeedHistory, now: Long, zone: ZoneId, hours: Int, q: Double, wifiNeed: Double, fallback: Long): Pair<Map<Long, Long>, Map<Long, List<Float>>> {
        val left = tasks.associateTo(LinkedHashMap()) { it.id to (it.total?.let { s -> (s - it.done).toDouble().coerceAtLeast(0.0) } ?: Double.MAX_VALUE) }
        val end = HashMap<Long, Long>()
        val course = tasks.associate { it.id to ArrayList<Float>() }
        fun note() = tasks.forEach { t -> course.getValue(t.id) += if (t.total == null || t.total <= 0) 0f else (1 - left.getValue(t.id) / t.total).toFloat().coerceIn(0f, 1f) }
        note()
        for (s in 0 until (hours * 3_600_000L / STEP).toInt()) {
            val at = now + s * STEP
            val hour = Instant.ofEpochMilli(at).atZone(zone).hour
            // For the next half hour the network of now is the best guess.
            val wifi = if (at - now < 1_800_000) r.onWifiNow else h.wifiShare(hour)?.let { it >= wifiNeed } ?: r.onWifiNow
            if (WeeklyWindow.isOpen(r.window, r.days, at, zone)) {
                var line = h.speed(hour, q) ?: fallback
                if (r.globalLimit > 0) line = minOf(line, r.globalLimit)
                var seconds = STEP / 1000.0
                // A file that ends inside the step gives its place to the next one at once.
                while (seconds > 0.01 && line > 0) {
                    val run = tasks.filter { left.getValue(it.id) > 0 && !it.paused && it.startAt <= at && (wifi || !it.wifiOnly) }.take(r.parallel.coerceAtLeast(1))
                    if (run.isEmpty()) break
                    // Files with a limit of their own leave the rest to the others.
                    val rate = HashMap<Long, Double>()
                    var free = line.toDouble(); var open = run.sortedBy { if (it.limit > 0) it.limit else Long.MAX_VALUE }
                    while (open.isNotEmpty()) { val t = open.first(); val fair = free / open.size; val v = if (t.limit > 0) minOf(fair, t.limit.toDouble()) else fair; rate[t.id] = v; free -= v; open = open.drop(1) }
                    val step = minOf(seconds, run.minOf { left.getValue(it.id) / rate.getValue(it.id) })
                    for (t in run) {
                        val l = left.getValue(t.id) - rate.getValue(t.id) * step
                        left[t.id] = if (l < 1) 0.0 else l
                        if (l < 1) end[t.id] = at + ((STEP / 1000.0 - seconds + step) * 1000).toLong()
                    }
                    seconds -= maxOf(step, 0.001)
                }
            }
            note()
        }
        return end to course
    }

    const val STEP = 300_000L
}
