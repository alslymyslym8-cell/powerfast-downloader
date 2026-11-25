package com.powerfast.parity.stats

/**
 * Transfer statistics (C-0412, C-0413, N-022): per-day totals kept as a small text table, with the waste
 * (bytes fetched again after a failed resume) counted apart. Days are UTC day numbers.
 */
data class DayStat(val day: Long, val downloadedBytes: Long = 0, val wastedBytes: Long = 0, val meteredBytes: Long = 0, val completed: Int = 0, val failed: Int = 0, val activeSeconds: Long = 0)

class TransferStats(days: List<DayStat> = emptyList(), private val keepDays: Int = 400) {
    val days: List<DayStat> = days.groupBy { it.day }.map { (d, l) -> l.reduce { a, b -> merge(a, b) }.copy(day = d) }.sortedBy { it.day }.takeLast(keepDays)

    private fun merge(a: DayStat, b: DayStat) = DayStat(a.day, a.downloadedBytes + b.downloadedBytes, a.wastedBytes + b.wastedBytes, a.meteredBytes + b.meteredBytes, a.completed + b.completed, a.failed + b.failed, a.activeSeconds + b.activeSeconds)

    fun record(nowMillis: Long, downloaded: Long = 0, wasted: Long = 0, metered: Long = 0, completed: Int = 0, failed: Int = 0, activeSeconds: Long = 0): TransferStats =
        TransferStats(days + DayStat(dayOf(nowMillis), maxOf(0, downloaded), maxOf(0, wasted), maxOf(0, metered), completed, failed, maxOf(0, activeSeconds)), keepDays)

    data class Summary(val downloadedBytes: Long, val wastedBytes: Long, val meteredBytes: Long, val completed: Int, val failed: Int, val activeSeconds: Long) {
        val averageBytesPerSecond: Long get() = if (activeSeconds <= 0) 0 else downloadedBytes / activeSeconds
        /** Share of traffic that was fetched twice, 0..1. */
        val wasteRatio: Double get() = if (downloadedBytes + wastedBytes <= 0) 0.0 else wastedBytes.toDouble() / (downloadedBytes + wastedBytes)
        val successRatio: Double get() = if (completed + failed == 0) 1.0 else completed.toDouble() / (completed + failed)
    }

    fun summary(lastDays: Int?, nowMillis: Long): Summary {
        val from = if (lastDays == null) Long.MIN_VALUE else dayOf(nowMillis) - lastDays + 1
        val l = days.filter { it.day >= from }
        return Summary(l.sumOf { it.downloadedBytes }, l.sumOf { it.wastedBytes }, l.sumOf { it.meteredBytes }, l.sumOf { it.completed }, l.sumOf { it.failed }, l.sumOf { it.activeSeconds })
    }

    /** One value per day for the last [n] days (missing days = 0), oldest first: the bar chart. */
    fun series(n: Int, nowMillis: Long): List<DayStat> { val today = dayOf(nowMillis); val by = days.associateBy { it.day }; return (today - n + 1..today).map { by[it] ?: DayStat(it) } }

    fun encode(): String = days.joinToString("\n") { "${it.day},${it.downloadedBytes},${it.wastedBytes},${it.meteredBytes},${it.completed},${it.failed},${it.activeSeconds}" }

    companion object {
        fun dayOf(millis: Long): Long = Math.floorDiv(millis, 86_400_000L)
        fun decode(text: String?): TransferStats = TransferStats(text?.lines()?.mapNotNull { l ->
            val p = l.split(',').map { it.toLongOrNull() ?: return@mapNotNull null }
            if (p.size < 7) null else DayStat(p[0], p[1], p[2], p[3], p[4].toInt(), p[5].toInt(), p[6])
        } ?: emptyList())

        /** Bar heights 0..1 for a chart; an all-zero series gives zeros. */
        fun normalise(values: List<Long>): List<Float> { val max = values.maxOrNull() ?: 0; return values.map { if (max <= 0) 0f else it.toFloat() / max } }
    }
}

/** Commit card (N-013): cost, time and risk shown before a download starts. Estimates are labelled as estimates. */
object CommitCard {
    enum class Risk { LOW, MEDIUM, HIGH }
    data class Card(val etaSeconds: Long?, val meteredCostBytes: Long, val risk: Risk, val reasons: List<String>)

    fun build(sizeBytes: Long?, recentBytesPerSecond: Long?, onMetered: Boolean, resumable: Boolean, freeBytes: Long?, linkExpiresInSeconds: Long?): Card {
        val eta = if (sizeBytes != null && recentBytesPerSecond != null && recentBytesPerSecond > 0) sizeBytes / recentBytesPerSecond else null
        val reasons = ArrayList<String>()
        if (!resumable) reasons += "NOT_RESUMABLE"
        if (sizeBytes == null) reasons += "UNKNOWN_SIZE"
        if (freeBytes != null && sizeBytes != null && sizeBytes > freeBytes) reasons += "NO_SPACE"
        if (eta != null && linkExpiresInSeconds != null && eta > linkExpiresInSeconds) reasons += "LINK_EXPIRES_FIRST"
        if (onMetered && sizeBytes != null && sizeBytes > 200L * 1024 * 1024) reasons += "LARGE_ON_METERED"
        val risk = when { "NO_SPACE" in reasons || "LINK_EXPIRES_FIRST" in reasons && !resumable -> Risk.HIGH; reasons.isNotEmpty() -> Risk.MEDIUM; else -> Risk.LOW }
        return Card(eta, if (onMetered) sizeBytes ?: 0 else 0, risk, reasons)
    }
}

/** Thermal back-off (N-101): fewer connections as the device heats. Status codes follow Android's PowerManager (0 none … 6 shutdown). */
object ThermalBackoff {
    data class Limits(val maxParallel: Int, val maxConnections: Int, val pause: Boolean)
    fun limits(thermalStatus: Int, maxParallel: Int, maxConnections: Int): Limits = when {
        thermalStatus <= 1 -> Limits(maxParallel, maxConnections, false)
        thermalStatus == 2 -> Limits(maxOf(1, maxParallel / 2), maxOf(1, maxConnections / 2), false)
        thermalStatus == 3 -> Limits(1, minOf(2, maxConnections), false)
        else -> Limits(0, 0, true)
    }
}
