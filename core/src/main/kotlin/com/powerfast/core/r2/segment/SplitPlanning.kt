package com.powerfast.core.r2.segment

import kotlin.random.Random

/**
 * R2a segmentation options (FR-007): A-0007 total split count per file, A-0008 piece-length boundary,
 * A-0025 max connections per server, A-0015 extra queued parts, A-0010 sequential mode.
 * Pure data; [normalized] clamps every value to a safe range instead of failing.
 */
data class SplitOptions(
    /** A-0007: how many parts the file is cut into at most (aria2 `--split`). */
    val split: Int = 8,
    /** A-0025: at most this many connections to one server for one download. */
    val maxConnectionsPerServer: Int = 8,
    /** A part is never planned smaller than this. */
    val minSplitSize: Long = 1L shl 20,
    /** A-0008: part borders fall on multiples of this (also the piece size of piece hashes). */
    val pieceLength: Long = 1L shl 20,
    /** A-0015 "advanced method": parts planned beyond the active connections; they wait in a queue and are claimed as connections free up. */
    val extraQueuedParts: Int = 0,
    /** A-0010: download in file order so the head of the file is usable early (preview). */
    val sequential: Boolean = false,
) {
    fun normalized(): SplitOptions = copy(
        split = split.coerceIn(1, MAX_SPLIT),
        maxConnectionsPerServer = maxConnectionsPerServer.coerceIn(1, MAX_CONNECTIONS),
        minSplitSize = minSplitSize.coerceIn(MIN_PIECE, 1L shl 30),
        pieceLength = roundPiece(pieceLength),
        extraQueuedParts = extraQueuedParts.coerceIn(0, MAX_SPLIT),
    )

    /** Connections actually opened: bounded by the split count and by the per-server limit. */
    fun activeConnections(): Int = minOf(split.coerceAtLeast(1), maxConnectionsPerServer.coerceAtLeast(1))

    companion object {
        const val MAX_SPLIT = 64
        const val MAX_CONNECTIONS = 32
        const val MIN_PIECE = 64L * 1024

        /** Piece lengths are multiples of 64 KiB between 64 KiB and 1 GiB. */
        fun roundPiece(v: Long): Long {
            val c = v.coerceIn(MIN_PIECE, 1L shl 30)
            return c - (c % MIN_PIECE)
        }
    }
}

/** A planned byte range [start, end). */
data class PlannedPart(val index: Int, val start: Long, val end: Long) {
    val length: Long get() = end - start
}

/**
 * Piece-aligned planner (A-0007, A-0008, A-0015): cuts [0, size) into at most split + extraQueuedParts parts,
 * each at least minSplitSize long and every inner border on a piece boundary. The last part takes the remainder.
 */
object PieceAlignedPlanner {
    fun plan(size: Long, options: SplitOptions): List<PlannedPart> {
        require(size > 0) { "size must be positive" }
        val o = options.normalized()
        val wanted = (o.split + o.extraQueuedParts).toLong()
        val byMin = (size / o.minSplitSize).coerceAtLeast(1)
        val pieces = (size + o.pieceLength - 1) / o.pieceLength
        val n = minOf(wanted, byMin, pieces).coerceAtLeast(1)
        val piecesPerPart = pieces / n
        val extra = pieces % n
        val out = ArrayList<PlannedPart>(n.toInt())
        var startPiece = 0L
        for (i in 0 until n.toInt()) {
            val count = piecesPerPart + if (i < extra) 1 else 0
            val start = startPiece * o.pieceLength
            val end = minOf(size, (startPiece + count) * o.pieceLength)
            if (start >= end) break
            out += PlannedPart(i, start, if (i == n.toInt() - 1) size else end)
            startPiece += count
        }
        return out
    }

    /** A-0054: true if progress recorded with [oldPiece] can be kept when the piece length becomes [newPiece]. */
    fun canChangePieceLength(oldPiece: Long, newPiece: Long, committedOffsets: List<Long>): Boolean {
        if (newPiece <= 0 || oldPiece <= 0) return false
        if (newPiece == oldPiece) return true
        // Byte offsets stay valid; only piece hashes are tied to the old length. Offsets must stay block-aligned.
        return committedOffsets.all { it >= 0 }
    }

    /** A-0054: the committed offset rounded down to the new piece border (bytes after it are fetched again when hashes are in use). */
    fun rebase(committed: Long, start: Long, newPiece: Long): Long {
        if (committed <= start) return start
        val aligned = committed - (committed % newPiece)
        return aligned.coerceAtLeast(start)
    }
}

/** A-0009: which waiting part a free connection takes next. */
enum class SelectionStrategy {
    /** Lowest offset first (also used by sequential mode, A-0010). */
    IN_ORDER,
    /** Largest remaining part first: balances finish times. */
    LARGEST_FIRST,
    /** Random waiting part: spreads load over a multi-server file. */
    RANDOM,
    /** aria2 "geom": near the head pieces are dense, later ones exponentially sparser, so a preview works while speed stays high. */
    GEOMETRIC,
}

object SegmentSelector {
    data class Waiting(val index: Int, val start: Long, val remaining: Long)

    /** Returns the index of the part to claim, or null when nothing waits. [claimsSoFar] drives GEOMETRIC. */
    fun next(waiting: List<Waiting>, strategy: SelectionStrategy, claimsSoFar: Int = 0, random: Random = Random.Default): Int? {
        val w = waiting.filter { it.remaining > 0 }
        if (w.isEmpty()) return null
        val ordered = w.sortedBy { it.start }
        return when (strategy) {
            SelectionStrategy.IN_ORDER -> ordered.first().index
            SelectionStrategy.LARGEST_FIRST -> w.sortedWith(compareByDescending<Waiting> { it.remaining }.thenBy { it.start }).first().index
            SelectionStrategy.RANDOM -> w[random.nextInt(w.size)].index
            SelectionStrategy.GEOMETRIC -> {
                // Claim k jumps 2^k - 1 positions ahead (0, 1, 3, 7 …), wrapped into the waiting list.
                val jump = (1L shl claimsSoFar.coerceIn(0, 30)) - 1
                ordered[(jump % ordered.size).toInt()].index
            }
        }
    }

    /** A-0010: in sequential mode only the lowest [window] waiting parts may be claimed, in order. */
    fun sequentialWindow(waiting: List<Waiting>, window: Int): List<Int> =
        waiting.filter { it.remaining > 0 }.sortedBy { it.start }.take(window.coerceAtLeast(1)).map { it.index }

    /** A-0010: bytes from the file start that are complete and contiguous (what a preview may read). */
    fun contiguousPrefix(parts: List<Triple<Long, Long, Long>>): Long {
        var prefix = 0L
        for ((start, end, committed) in parts.sortedBy { it.first }) {
            if (start > prefix) break
            prefix = maxOf(prefix, committed.coerceIn(start, end))
            if (committed < end) break
        }
        return prefix
    }
}

/**
 * A-0021 adaptive segmentation and A-0017 turbo mode: the connection count comes from the probe (size, range
 * support) and the measured bandwidth, instead of one fixed number.
 */
object AdaptiveSegmentation {
    data class Input(
        val size: Long?,
        val rangeSupported: Boolean,
        /** Measured or estimated link bandwidth in bytes per second; null = unknown. */
        val bandwidthBytesPerSecond: Long? = null,
        val metered: Boolean = false,
        val turbo: Boolean = false,
        val userMaxConnections: Int = 8,
    )

    data class Plan(val connections: Int, val minSplitSize: Long, val reason: String)

    /** A-0017: turbo raises the ceiling and shrinks the smallest part; it never exceeds [SplitOptions.MAX_CONNECTIONS]. */
    const val TURBO_CONNECTIONS = 16
    const val TURBO_MIN_SPLIT = 512L * 1024

    fun plan(i: Input): Plan {
        if (!i.rangeSupported || i.size == null || i.size <= 0) return Plan(1, 1L shl 20, "no ranges or unknown size: single stream")
        val ceiling = if (i.turbo) maxOf(i.userMaxConnections, TURBO_CONNECTIONS) else i.userMaxConnections
        val minSplit = if (i.turbo) TURBO_MIN_SPLIT else 1L shl 20
        // Size rule: one connection per minSplit, so small files are not shredded.
        val bySize = (i.size / minSplit).coerceIn(1, SplitOptions.MAX_CONNECTIONS.toLong()).toInt()
        // Bandwidth rule: aim for at least 256 KiB/s per connection; a slow link gains nothing from more sockets.
        val byBandwidth = i.bandwidthBytesPerSecond?.let { (it / (256L * 1024)).coerceIn(1, SplitOptions.MAX_CONNECTIONS.toLong()).toInt() }
        var n = minOf(ceiling.coerceIn(1, SplitOptions.MAX_CONNECTIONS), bySize)
        if (byBandwidth != null && !i.turbo) n = minOf(n, maxOf(byBandwidth, 2))
        if (i.metered && !i.turbo) n = minOf(n, 4)
        val why = buildString {
            append("size→").append(bySize)
            if (byBandwidth != null) append(", bandwidth→").append(byBandwidth)
            if (i.metered) append(", metered")
            if (i.turbo) append(", turbo")
        }
        return Plan(n.coerceAtLeast(1), minSplit, why)
    }
}

/**
 * A-0033 fixed-size chunk requests: instead of one open-ended range per part, the part is fetched as a chain of
 * bounded requests ("bytes=a-b" of [chunkSize]) so a server that throttles long-lived responses is asked again.
 */
object ChunkRequestPlanner {
    data class Range(val start: Long, val endInclusive: Long)

    const val MIN_CHUNK = 256L * 1024

    /** Next bounded range for a part at [offset] ending (exclusive) at [end]; null when the part is done. */
    fun next(offset: Long, end: Long, chunkSize: Long): Range? {
        if (offset >= end) return null
        val c = chunkSize.coerceAtLeast(MIN_CHUNK)
        return Range(offset, minOf(end, offset + c) - 1)
    }

    fun all(start: Long, end: Long, chunkSize: Long): List<Range> {
        val out = ArrayList<Range>()
        var o = start
        while (true) {
            val r = next(o, end, chunkSize) ?: break
            out += r
            o = r.endInclusive + 1
        }
        return out
    }
}

/**
 * A-0030 live change of the connection limit and TDM-0094 connection balancer: a global budget of connections
 * is shared between running downloads; each keeps at least one, none gets more than it asked for, and spare
 * connections go to the downloads with the most remaining bytes.
 */
object ConnectionBalancer {
    data class Demand(val id: Long, val wanted: Int, val remainingBytes: Long)

    fun share(demands: List<Demand>, budget: Int): Map<Long, Int> {
        if (demands.isEmpty()) return emptyMap()
        val out = LinkedHashMap<Long, Int>()
        demands.forEach { out[it.id] = 1 }
        var left = budget - demands.size
        if (left <= 0) return out
        val order = demands.sortedWith(compareByDescending<Demand> { it.remainingBytes }.thenBy { it.id })
        var progressed = true
        while (left > 0 && progressed) {
            progressed = false
            for (d in order) {
                if (left <= 0) break
                val cur = out.getValue(d.id)
                if (cur < d.wanted.coerceAtLeast(1)) {
                    out[d.id] = cur + 1
                    left--
                    progressed = true
                }
            }
        }
        return out
    }

    /** A-0030: what a running download does when its limit changes from [current] to [target]. */
    data class LiveChange(val open: Int, val closeAfterCheckpoint: Int)

    fun liveChange(current: Int, target: Int): LiveChange {
        val t = target.coerceIn(1, SplitOptions.MAX_CONNECTIONS)
        return if (t >= current) LiveChange(t - current, 0) else LiveChange(0, current - t)
    }
}
