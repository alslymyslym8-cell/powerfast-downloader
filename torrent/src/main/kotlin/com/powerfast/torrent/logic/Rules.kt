package com.powerfast.torrent.logic

import com.powerfast.torrent.FilePriority
import com.powerfast.torrent.SeedLimitAction
import com.powerfast.torrent.SeedingOverride
import com.powerfast.torrent.TorrentSettings

/** FilePriority <-> libtorrent download priority 0…7 (0 = dont_download, 4 = default, 7 = top). */
object PriorityMapping {
    fun toLibtorrent(p: FilePriority): Int = when (p) {
        FilePriority.SKIP -> 0
        FilePriority.LOW -> 1
        FilePriority.NORMAL -> 4
        FilePriority.HIGH -> 7
    }

    fun fromLibtorrent(v: Int): FilePriority = when {
        v <= 0 -> FilePriority.SKIP
        v <= 3 -> FilePriority.LOW
        v <= 5 -> FilePriority.NORMAL
        else -> FilePriority.HIGH
    }

    /** Full priority vector for [fileCount] files; indices outside 0 until fileCount are ignored. */
    fun vector(fileCount: Int, chosen: Map<Int, FilePriority>?): IntArray {
        val out = IntArray(fileCount) { toLibtorrent(FilePriority.NORMAL) }
        chosen?.forEach { (i, p) -> if (i in 0 until fileCount) out[i] = toLibtorrent(p) }
        return out
    }

    /** Bytes the user asked for (selected files only); shared pieces are not counted. */
    fun selectedBytes(sizes: List<Long>, chosen: Map<Int, FilePriority>?): Long =
        sizes.withIndex().sumOf { (i, s) -> if ((chosen?.get(i) ?: FilePriority.NORMAL) == FilePriority.SKIP) 0L else s }
}

/** Inputs of the seeding decision for one torrent at one moment. */
data class SeedingInput(
    val complete: Boolean,
    val uploadedBytes: Long,
    val downloadedBytes: Long,
    val wantedBytes: Long,
    val seedingSeconds: Long,
    val onMeteredNetwork: Boolean,
)

sealed interface SeedDecision {
    /** Not complete yet: seeding rules do not apply. */
    data object NotSeeding : SeedDecision
    data object KeepSeeding : SeedDecision
    data class Stop(val reason: Reason) : SeedDecision
    data class Remove(val deleteData: Boolean, val reason: Reason) : SeedDecision

    enum class Reason { SEEDING_OFF, METERED_NETWORK, RATIO_REACHED, TIME_REACHED }
}

/**
 * Seeding rules (FR-049: A-0380 scope, A-0381 ratio, A-0382 time + action). The first limit reached wins.
 * "Seeding off" and "metered network" always only stop (pause) — they never delete anything.
 */
object SeedingRules {
    fun ratio(uploaded: Long, downloaded: Long, wanted: Long): Double {
        // qBittorrent/libtorrent convention: divide by the larger of downloaded and wanted so a re-checked
        // torrent (downloaded = 0) does not show an infinite ratio.
        val base = maxOf(downloaded, wanted)
        return if (base <= 0) 0.0 else uploaded.toDouble() / base.toDouble()
    }

    fun evaluate(settings: TorrentSettings, override: SeedingOverride?, input: SeedingInput): SeedDecision {
        if (!input.complete) return SeedDecision.NotSeeding
        val seed = override?.seed ?: settings.seedingEnabled
        if (!seed) return SeedDecision.Stop(SeedDecision.Reason.SEEDING_OFF)
        // A per-torrent "seed" = true is the user's explicit choice and also overrides the metered default.
        if (input.onMeteredNetwork && settings.stopSeedingOnMeteredNetwork && override?.seed != true) {
            return SeedDecision.Stop(SeedDecision.Reason.METERED_NETWORK)
        }
        val ratioLimit = override?.ratioLimit ?: settings.seedRatioLimit
        val timeLimit = override?.timeLimitMinutes ?: settings.seedTimeLimitMinutes
        val action = override?.action ?: settings.seedLimitAction
        val reason = when {
            ratioLimit != null && ratioLimit >= 0 &&
                ratio(input.uploadedBytes, input.downloadedBytes, input.wantedBytes) >= ratioLimit -> SeedDecision.Reason.RATIO_REACHED
            timeLimit != null && timeLimit >= 0 && input.seedingSeconds >= timeLimit * 60L -> SeedDecision.Reason.TIME_REACHED
            else -> return SeedDecision.KeepSeeding
        }
        return when (action) {
            SeedLimitAction.STOP -> SeedDecision.Stop(reason)
            SeedLimitAction.REMOVE -> SeedDecision.Remove(deleteData = false, reason = reason)
            SeedLimitAction.REMOVE_WITH_DATA -> SeedDecision.Remove(deleteData = true, reason = reason)
        }
    }
}

/** ETA from remaining bytes and a smoothed rate; null when unknown or not moving. */
object Eta {
    fun seconds(remaining: Long, rate: Long): Long? = if (remaining <= 0) 0 else if (rate <= 0) null else (remaining + rate - 1) / rate
}

/** Downsamples a piece bitfield to at most [MAX_CELLS] cells for the Pieces tab (ADM-0149). */
object PieceMap {
    const val MAX_CELLS = 512

    fun cells(pieceCount: Int, have: (Int) -> Boolean, maxCells: Int = MAX_CELLS): List<Float> {
        if (pieceCount <= 0) return emptyList()
        val n = minOf(pieceCount, maxCells)
        return List(n) { c ->
            val from = (c.toLong() * pieceCount / n).toInt()
            val to = maxOf(from + 1, ((c + 1).toLong() * pieceCount / n).toInt())
            var got = 0
            for (p in from until to) if (have(p)) got++
            got.toFloat() / (to - from)
        }
    }
}
