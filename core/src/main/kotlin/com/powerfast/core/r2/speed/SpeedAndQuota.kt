package com.powerfast.core.r2.speed

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** A-0113 speed presets / traffic modes (FDM style Low / Medium / High; "High" = no limit). */
enum class TrafficMode { LOW, MEDIUM, HIGH }

data class TrafficPreset(val downloadBytesPerSecond: Long, val uploadBytesPerSecond: Long, val maxConnections: Int, val maxParallelDownloads: Int)

/** A-0118: the limiter state that survives a restart. */
data class LimiterState(
    val mode: TrafficMode = TrafficMode.HIGH,
    val presets: Map<TrafficMode, TrafficPreset> = DEFAULT_PRESETS,
    /** A-0123 snail mode: a one-tap temporary throttle; null end = until switched off. */
    val snailOn: Boolean = false,
    val snailUntilMillis: Long? = null,
    val snailBytesPerSecond: Long = 64L * 1024,
    /** User's manual global limit (0 = none); the effective limit is the lowest active one. */
    val manualBytesPerSecond: Long = 0,
) {
    companion object {
        val DEFAULT_PRESETS: Map<TrafficMode, TrafficPreset> = mapOf(
            TrafficMode.LOW to TrafficPreset(256L * 1024, 16L * 1024, 2, 1),
            TrafficMode.MEDIUM to TrafficPreset(2L * 1024 * 1024, 128L * 1024, 4, 2),
            TrafficMode.HIGH to TrafficPreset(0, 0, 8, 3),
        )
    }
}

object SpeedLimits {
    private fun minPositive(vararg v: Long): Long = v.filter { it > 0 }.minOrNull() ?: 0

    fun snailActive(s: LimiterState, nowMillis: Long): Boolean = s.snailOn && (s.snailUntilMillis == null || nowMillis < s.snailUntilMillis)

    /** Effective global download limit in bytes per second; 0 = unlimited. */
    fun effectiveDownload(s: LimiterState, nowMillis: Long): Long {
        val preset = s.presets[s.mode]?.downloadBytesPerSecond ?: 0
        val snail = if (snailActive(s, nowMillis)) s.snailBytesPerSecond.coerceAtLeast(1024) else 0
        return minPositive(preset, snail, s.manualBytesPerSecond)
    }

    fun toggleSnail(s: LimiterState, nowMillis: Long, forMillis: Long? = null): LimiterState =
        if (snailActive(s, nowMillis)) s.copy(snailOn = false, snailUntilMillis = null)
        else s.copy(snailOn = true, snailUntilMillis = forMillis?.let { nowMillis + it })

    /** A-0118: state restored at start; an expired snail period is cleared. */
    fun restore(s: LimiterState, nowMillis: Long): LimiterState =
        if (s.snailOn && !snailActive(s, nowMillis)) s.copy(snailOn = false, snailUntilMillis = null) else s

    /** A-0115 speed limit per piece (segment): a task limit is split over its active connections, with a floor so none starves. */
    fun perSegment(taskLimit: Long, perSegmentLimit: Long, activeSegments: Int): Long {
        val n = activeSegments.coerceAtLeast(1)
        val share = if (taskLimit > 0) (taskLimit / n).coerceAtLeast(4 * 1024) else 0
        return minPositive(share, perSegmentLimit)
    }

    fun encode(s: LimiterState): String = buildString {
        append("mode=").append(s.mode.name)
        append(";snail=").append(s.snailOn)
        append(";snailUntil=").append(s.snailUntilMillis ?: -1)
        append(";snailRate=").append(s.snailBytesPerSecond)
        append(";manual=").append(s.manualBytesPerSecond)
        for ((m, p) in s.presets) append(";p.").append(m.name).append('=').append(p.downloadBytesPerSecond).append(',').append(p.uploadBytesPerSecond).append(',').append(p.maxConnections).append(',').append(p.maxParallelDownloads)
    }

    fun decode(text: String?): LimiterState {
        if (text.isNullOrBlank()) return LimiterState()
        val f = text.split(';').mapNotNull { val i = it.indexOf('='); if (i <= 0) null else it.substring(0, i) to it.substring(i + 1) }.toMap()
        val presets = LinkedHashMap(LimiterState.DEFAULT_PRESETS)
        for (m in TrafficMode.values()) {
            val v = f["p.${m.name}"]?.split(',')?.mapNotNull { it.toLongOrNull() } ?: continue
            if (v.size == 4) presets[m] = TrafficPreset(v[0].coerceAtLeast(0), v[1].coerceAtLeast(0), v[2].toInt().coerceIn(1, 32), v[3].toInt().coerceIn(1, 16))
        }
        return LimiterState(
            mode = TrafficMode.values().firstOrNull { it.name == f["mode"] } ?: TrafficMode.HIGH,
            presets = presets,
            snailOn = f["snail"] == "true",
            snailUntilMillis = f["snailUntil"]?.toLongOrNull()?.takeIf { it >= 0 },
            snailBytesPerSecond = f["snailRate"]?.toLongOrNull()?.coerceAtLeast(1024) ?: 64L * 1024,
            manualBytesPerSecond = f["manual"]?.toLongOrNull()?.coerceAtLeast(0) ?: 0,
        )
    }
}

/**
 * A-0127 daily download / data-usage limit and A-0128 limit inside the scheduler: bytes are counted per
 * local day and per network class; when a limit is reached new bytes wait until the next day (or window).
 */
data class QuotaConfig(
    /** Bytes per day on any network; 0 = none. */
    val dailyBytes: Long = 0,
    /** Bytes per day on metered (mobile) networks; 0 = none. */
    val dailyMeteredBytes: Long = 0,
    /** A-0128: bytes allowed inside one scheduler window; 0 = none. */
    val perWindowBytes: Long = 0,
)

data class QuotaUsage(val day: String = "", val bytes: Long = 0, val meteredBytes: Long = 0, val windowId: String = "", val windowBytes: Long = 0)

object Quota {
    fun dayOf(nowMillis: Long, zone: ZoneId): String = LocalDate.ofInstant(Instant.ofEpochMilli(nowMillis), zone).toString()

    /** Adds [bytes]; a new day or a new window starts its counter from zero. */
    fun add(u: QuotaUsage, bytes: Long, metered: Boolean, nowMillis: Long, zone: ZoneId, windowId: String = ""): QuotaUsage {
        val day = dayOf(nowMillis, zone)
        val base = if (u.day == day) u else QuotaUsage(day = day, windowId = u.windowId, windowBytes = u.windowBytes)
        val win = if (base.windowId == windowId) base else base.copy(windowId = windowId, windowBytes = 0)
        val b = bytes.coerceAtLeast(0)
        return win.copy(bytes = win.bytes + b, meteredBytes = win.meteredBytes + if (metered) b else 0, windowBytes = win.windowBytes + if (windowId.isNotEmpty()) b else 0)
    }

    enum class Block { NONE, DAILY, DAILY_METERED, WINDOW }

    /** Bytes still allowed right now (Long.MAX_VALUE = unlimited) and which limit is the binding one. */
    fun remaining(c: QuotaConfig, u: QuotaUsage, metered: Boolean, nowMillis: Long, zone: ZoneId, windowId: String = ""): Pair<Long, Block> {
        val today = u.day == dayOf(nowMillis, zone)
        val used = if (today) u.bytes else 0
        val usedMetered = if (today) u.meteredBytes else 0
        val usedWindow = if (u.windowId == windowId) u.windowBytes else 0
        var left = Long.MAX_VALUE
        var block = Block.NONE
        fun consider(limit: Long, usedBytes: Long, b: Block) {
            if (limit <= 0) return
            val l = (limit - usedBytes).coerceAtLeast(0)
            if (l < left) {
                left = l
                block = b
            }
        }
        consider(c.dailyBytes, used, Block.DAILY)
        if (metered) consider(c.dailyMeteredBytes, usedMetered, Block.DAILY_METERED)
        if (windowId.isNotEmpty()) consider(c.perWindowBytes, usedWindow, Block.WINDOW)
        return left to if (left == Long.MAX_VALUE) Block.NONE else block
    }

    fun blocked(c: QuotaConfig, u: QuotaUsage, metered: Boolean, nowMillis: Long, zone: ZoneId, windowId: String = ""): Block {
        val (left, b) = remaining(c, u, metered, nowMillis, zone, windowId)
        return if (left <= 0) b else Block.NONE
    }

    /** When a DAILY block ends: the next local midnight. */
    fun nextDayMillis(nowMillis: Long, zone: ZoneId): Long =
        LocalDate.ofInstant(Instant.ofEpochMilli(nowMillis), zone).plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()

    fun encode(u: QuotaUsage): String = listOf(u.day, u.bytes, u.meteredBytes, u.windowId.replace("|", "_"), u.windowBytes).joinToString("|")

    fun decode(s: String?): QuotaUsage {
        val p = s?.split('|') ?: return QuotaUsage()
        if (p.size != 5) return QuotaUsage()
        return QuotaUsage(p[0], p[1].toLongOrNull() ?: 0, p[2].toLongOrNull() ?: 0, p[3], p[4].toLongOrNull() ?: 0)
    }
}

/** A-0130 data-usage optimisation options: what changes on a metered network when "data saver" is on. */
object DataSaver {
    data class Options(
        val enabled: Boolean = false,
        val pauseLargeAboveBytes: Long = 100L shl 20,
        val skipThumbnailsAndPreviews: Boolean = true,
        val skipUpdateChecks: Boolean = true,
        val noSeedingOnMetered: Boolean = true,
        val maxConnectionsOnMetered: Int = 2,
    )

    data class Effect(val startDownload: Boolean, val connections: Int, val fetchPreviews: Boolean, val checkUpdates: Boolean, val seed: Boolean, val reason: String?)

    fun apply(o: Options, metered: Boolean, systemDataSaverOn: Boolean, sizeBytes: Long?, requestedConnections: Int, userForced: Boolean = false): Effect {
        val active = metered && (o.enabled || systemDataSaverOn)
        if (!active) return Effect(true, requestedConnections, true, true, true, null)
        val tooLarge = !userForced && sizeBytes != null && o.pauseLargeAboveBytes > 0 && sizeBytes > o.pauseLargeAboveBytes
        return Effect(
            startDownload = !tooLarge,
            connections = minOf(requestedConnections, o.maxConnectionsOnMetered.coerceAtLeast(1)),
            fetchPreviews = !o.skipThumbnailsAndPreviews,
            checkUpdates = !o.skipUpdateChecks,
            seed = !o.noSeedingOnMetered,
            reason = if (tooLarge) "large file on mobile data (data saver)" else null,
        )
    }
}
