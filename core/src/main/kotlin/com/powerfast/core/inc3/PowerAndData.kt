package com.powerfast.core.inc3

/** Battery rules (B-0620 pause on low battery, B-0621 only while charging). */
object BatteryRule {
    enum class Wait { LOW_BATTERY, NOT_CHARGING }

    /** [percent] -1 = unknown (never blocks). A charging device is never stopped for a low battery. */
    fun check(percent: Int, charging: Boolean, pauseBelowPercent: Int, chargingOnly: Boolean): Wait? = when {
        chargingOnly && !charging -> Wait.NOT_CHARGING
        pauseBelowPercent > 0 && !charging && percent in 0 until pauseBelowPercent -> Wait.LOW_BATTERY
        else -> null
    }
}

/** Data-cost rules (A-0223 wait for Wi-Fi above a size, A-0514 separate cap on metered networks, metered prompt). */
object MeteredRule {
    /** True when a task of [totalBytes] must wait for an unmetered network. Unknown sizes are not held back. */
    fun mustWaitForUnmetered(totalBytes: Long?, thresholdBytes: Long?, unmeteredNow: Boolean): Boolean =
        !unmeteredNow && thresholdBytes != null && thresholdBytes > 0 && totalBytes != null && totalBytes > thresholdBytes

    /** Parallel downloads allowed now: [meteredCap] (0 = same as [normal]) applies on metered networks only. */
    fun parallelLimit(normal: Int, meteredCap: Int, unmeteredNow: Boolean): Int =
        if (!unmeteredNow && meteredCap > 0) minOf(normal, meteredCap).coerceAtLeast(1) else normal.coerceAtLeast(1)

    /** Ask before starting on a metered network? (the add sheet's prompt). Unknown sizes ask too when [askUnknown]. */
    fun shouldPrompt(totalBytes: Long?, promptAboveBytes: Long, meteredNow: Boolean, askUnknown: Boolean = false): Boolean =
        meteredNow && promptAboveBytes > 0 && (if (totalBytes == null) askUnknown else totalBytes > promptAboveBytes)
}

/**
 * Byte accounting (OD-1): bytes received per day, split into metered and unmetered. Days are "epoch days"
 * in the device's zone. Text form "day:metered:unmetered" joined by ';' so it fits a preference.
 */
class DataLedger(private val days: MutableMap<Long, LongArray> = sortedMapOf()) {
    data class Totals(val metered: Long, val unmetered: Long) {
        val total: Long get() = metered + unmetered
    }

    @Synchronized
    fun add(day: Long, metered: Boolean, bytes: Long) {
        if (bytes <= 0) return
        val a = days.getOrPut(day) { LongArray(2) }
        a[if (metered) 0 else 1] += bytes
    }

    @Synchronized
    fun day(day: Long): Totals = days[day]?.let { Totals(it[0], it[1]) } ?: Totals(0, 0)

    /** Sum over [fromDay]..[toDay] inclusive. */
    @Synchronized
    fun range(fromDay: Long, toDay: Long): Totals {
        var m = 0L
        var u = 0L
        for ((d, a) in days) if (d in fromDay..toDay) { m += a[0]; u += a[1] }
        return Totals(m, u)
    }

    @Synchronized
    fun prune(today: Long, keepDays: Int = KEEP_DAYS) {
        days.keys.filter { it < today - keepDays || it > today + 1 }.forEach { days.remove(it) }
    }

    @Synchronized
    fun clear() = days.clear()

    @Synchronized
    fun encode(): String = days.entries.joinToString(";") { (d, a) -> "$d:${a[0]}:${a[1]}" }

    companion object {
        const val KEEP_DAYS = 62

        fun decode(text: String?): DataLedger {
            val map = sortedMapOf<Long, LongArray>()
            for (part in text.orEmpty().split(';')) {
                val f = part.split(':')
                if (f.size != 3) continue
                val d = f[0].toLongOrNull() ?: continue
                val m = f[1].toLongOrNull() ?: continue
                val u = f[2].toLongOrNull() ?: continue
                if (m < 0 || u < 0) continue
                map[d] = longArrayOf(m, u)
            }
            return DataLedger(map)
        }
    }
}
