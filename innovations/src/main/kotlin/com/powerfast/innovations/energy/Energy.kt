package com.powerfast.innovations.energy

/** N-102 — battery budget and energy estimate: learns battery % per megabyte on each network; respects "keep N%". */
class BatteryBudget {
    private class Cell { var bytes = 0L; var percentMilli = 0L }
    private val cells = HashMap<String, Cell>()
    /** One finished stretch on battery: [percentDrop] of battery while [bytes] moved on [network] (screen-off stretches only, so the display is not counted). */
    fun record(network: String, bytes: Long, percentDrop: Double) { if (bytes <= 0 || percentDrop < 0) return; val c = cells.getOrPut(network) { Cell() }; c.bytes += bytes; c.percentMilli += Math.round(percentDrop * 1000) }
    /** Default before any history: mobile data costs more than Wi-Fi (rough, labelled as an estimate by the UI). */
    private fun perMb(network: String): Double { val c = cells[network]; return if (c != null && c.bytes >= 50_000_000) c.percentMilli / 1000.0 / (c.bytes / 1_000_000.0) else if (network.startsWith("sim") || network == "cellular") 0.012 else 0.006 }
    fun learned(network: String): Boolean = (cells[network]?.bytes ?: 0) >= 50_000_000

    data class Estimate(val percent: Double, val learned: Boolean, val allowedNow: Boolean, val bytesAllowed: Long, val reasonCode: String)
    /** "This will take about X% of the battery"; with a reserve of [keepPercent] the start is allowed only for the bytes that fit. Charging lifts the limit. */
    fun estimate(network: String, bytes: Long, batteryPercent: Int, keepPercent: Int, charging: Boolean): Estimate {
        val per = perMb(network); val need = per * bytes / 1_000_000.0
        if (charging) return Estimate(need, learned(network), true, bytes, "charging")
        val spare = (batteryPercent - keepPercent).coerceAtLeast(0)
        val fit = if (per <= 0) bytes else minOf(bytes, (spare / per * 1_000_000).toLong())
        return Estimate(need, learned(network), need <= spare, fit, if (need <= spare) "fits_reserve" else if (spare == 0) "at_reserve" else "exceeds_reserve")
    }
    /** While running: must the task pause now to keep the reserve? */
    fun mustPause(batteryPercent: Int, keepPercent: Int, charging: Boolean): Boolean = !charging && batteryPercent <= keepPercent
}

/** N-103 — flash-friendly write mode. */
object FlashFriendly {
    data class Policy(val preallocate: String /* none | sparse | fallocate */, val writeBatchBytes: Int, val journalFlushMs: Long, val journalFlushBytes: Long, val warnOnWholeFileRewrite: Boolean)
    /** Removable cards: no zero-fill pre-allocation, larger batches, fewer journal flushes (bounded so a power cut loses at most [journalFlushBytes]). */
    fun policy(removable: Boolean, lowEnd: Boolean): Policy = if (removable) Policy("none", 1 shl 20, 4000, 16L shl 20, true) else Policy("sparse", if (lowEnd) 256 * 1024 else 512 * 1024, 2000, 16L shl 20, false)

    class WriteMeter { var payloadBytes = 0L; private set; var journalBytes = 0L; private set; var rewriteBytes = 0L; private set
        fun onPayload(n: Long) { payloadBytes += n }; fun onJournal(n: Long) { journalBytes += n }; fun onRewrite(n: Long) { rewriteBytes += n }
        val totalWritten: Long get() = payloadBytes + journalBytes + rewriteBytes
        /** Written bytes ÷ file size; the target on removable cards is ≤ 1.1. */
        fun ratio(fileBytes: Long): Double = if (fileBytes == 0L) 0.0 else totalWritten.toDouble() / fileBytes }

    /** Operations that rewrite a whole file (merge, convert, extract-in-place, move across volumes): warn first on a card. */
    fun rewriteWarning(operation: String, fileBytes: Long, removable: Boolean): String? = if (removable && operation in setOf("merge", "convert", "remux", "move_across_volumes", "repair")) "rewrites_${fileBytes}_bytes_on_card" else null
}

/** N-104 — heavy-work scheduler for cool and charging periods. */
object HeavyWork {
    enum class Kind { MERGE, CONVERT, EXTRACT, HASH_CHECK, SCRUB, PARITY }
    data class Conditions(val charging: Boolean, val batteryPercent: Int, /** 0 none … 6 shutdown (PowerManager thermal status); null when the platform gives none. */ val thermalStatus: Int?, val batteryTempC: Float?, val screenOn: Boolean)
    enum class Decision { RUN, DEFER_UNTIL_CHARGING, DEFER_UNTIL_COOL, RUN_USER_FORCED }
    fun cool(c: Conditions) = (c.thermalStatus == null || c.thermalStatus <= 1) && (c.batteryTempC == null || c.batteryTempC < 40f)
    /** "Do it now" always runs unless the phone is at a severe thermal state (≥ 4), where the platform would throttle anyway. */
    fun decide(kind: Kind, c: Conditions, doItNow: Boolean = false, requireCharging: Boolean = true): Decision = when {
        doItNow && (c.thermalStatus ?: 0) < 4 -> Decision.RUN_USER_FORCED
        !cool(c) -> Decision.DEFER_UNTIL_COOL
        requireCharging && !c.charging && !(kind == Kind.HASH_CHECK && c.batteryPercent >= 50) -> Decision.DEFER_UNTIL_CHARGING
        else -> Decision.RUN
    }
}

/** N-105 — device impact report (monthly). */
object ImpactReport {
    data class Month(val bytesWritten: Long, val radioMs: Long, val batteryPercentUsedByApp: Double, val batteryPercentUsedTotal: Double, val thermalBackOffs: Int, val bytesDownloaded: Long, val wastedBytes: Long)
    data class Report(val bytesWritten: Long, val radioHours: Double, val batterySharePercent: Int, val thermalEvents: Int, val writeRatio: Double, val adviceCode: String)
    fun build(m: Month): Report {
        val share = if (m.batteryPercentUsedTotal <= 0) 0 else Math.round(m.batteryPercentUsedByApp * 100 / m.batteryPercentUsedTotal).toInt().coerceIn(0, 100)
        val ratio = if (m.bytesDownloaded == 0L) 0.0 else m.bytesWritten.toDouble() / m.bytesDownloaded
        val advice = when { m.thermalBackOffs >= 10 -> "download_while_cool_or_fewer_connections"; ratio > 1.5 -> "avoid_whole_file_rewrites"; m.bytesDownloaded > 0 && m.wastedBytes * 10 > m.bytesDownloaded -> "use_windows_with_stable_power"
            share >= 30 -> "use_wifi_or_charge_while_downloading"; else -> "all_good" }
        return Report(m.bytesWritten, m.radioMs / 3_600_000.0, share, m.thermalBackOffs, ratio, advice)
    }
}
