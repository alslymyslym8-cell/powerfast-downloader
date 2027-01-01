package com.powerfast.core.engine

import com.powerfast.core.journal.SegmentRecord

/** A live segment: bytes [start, end) of which [start, offset) are written. [end] may shrink when split. */
class Segment(val index: Int, val start: Long, @Volatile var end: Long, @Volatile var offset: Long) {
    @Volatile var assigned: Boolean = false

    /** When and where the current worker took this segment: its own speed decides whether it needs a backup (R06). */
    @Volatile internal var claimedAtNanos: Long = 0
    @Volatile internal var claimedOffset: Long = offset

    /** A second connection races this segment. At most one per segment. */
    @Volatile internal var hedged: Boolean = false
    @Volatile internal var primaryCall: com.powerfast.core.transport.TransportCall? = null
    @Volatile internal var hedgeCall: com.powerfast.core.transport.TransportCall? = null

    val remaining: Long get() = (end - offset).coerceAtLeast(0)
    val done: Boolean get() = offset >= end

    fun toRecord(): SegmentRecord = SegmentRecord(start, end, offset.coerceAtMost(end))

    override fun toString(): String = "Segment#$index[$start,$end) at $offset"
}

object SegmentPlanner {
    const val BLOCK = 64L * 1024

    /** Splits [0, size) into at most [connections] segments of at least [minSegment] bytes, block-aligned. */
    fun plan(size: Long, connections: Int, minSegment: Long): List<Segment> {
        require(size > 0) { "size must be positive" }
        val n = connections.coerceAtLeast(1).toLong().coerceAtMost((size / minSegment).coerceAtLeast(1))
        val base = alignDown(size / n).coerceAtLeast(BLOCK)
        val out = ArrayList<Segment>()
        var start = 0L
        for (i in 0 until n.toInt()) {
            val end = if (i == n.toInt() - 1) size else (start + base).coerceAtMost(size)
            if (start >= end) break
            out += Segment(i, start, end, start)
            start = end
        }
        return out
    }

    /**
     * R28: the same plan with the last [tail] bytes as a piece of their own that is fetched right after the first one.
     * MP4 and ZIP files often keep their index at the end, so a player or the ZIP list can open the file early.
     */
    fun planEdgesFirst(size: Long, connections: Int, minSegment: Long, tail: Long = 2L shl 20): List<Segment> {
        val base = plan(size, connections, minSegment)
        val cut = alignDown(size - tail)
        val last = base.last()
        if (cut <= last.start || size - cut <= 0) return base
        val pieces = base.dropLast(1).map { it.start to it.end } + listOf(last.start to cut)
        val ordered = listOf(pieces.first(), cut to size) + pieces.drop(1)
        return ordered.mapIndexed { i, (a, b) -> Segment(i, a, b, a) }
    }

    /**
     * Dynamic split (ADR-003 decision 2, SR-11): returns the new tail segment taken from [victim], or null
     * if both halves would fall below [minSegment]. The caller holds the segment lock.
     */
    fun split(victim: Segment, newIndex: Int, minSegment: Long): Segment? {
        val remaining = victim.remaining
        if (remaining < 2 * minSegment) return null
        val mid = alignDown(victim.offset + remaining / 2).coerceAtLeast(victim.offset + minSegment)
        if (victim.end - mid < minSegment) return null
        val tail = Segment(newIndex, mid, victim.end, mid)
        victim.end = mid
        return tail
    }

    fun alignDown(v: Long): Long = v - (v % BLOCK)
}
