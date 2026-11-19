package com.powerfast.core.engine

import com.powerfast.core.journal.SegmentRecord

/** A live segment: bytes [start, end) of which [start, offset) are written. [end] may shrink when split. */
class Segment(val index: Int, val start: Long, @Volatile var end: Long, @Volatile var offset: Long) {
    @Volatile var assigned: Boolean = false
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
        require(minSegment > 0) { "minimum segment size must be positive" }
        // Interior boundaries must be aligned, so each interior segment needs this many full blocks.
        val blocksPerSegment = 1 + (minSegment - 1) / BLOCK
        val maxAlignedSegments = 1 + ((size - minSegment).coerceAtLeast(0) / BLOCK) / blocksPerSegment
        val n = connections.coerceAtLeast(1).toLong().coerceAtMost(maxAlignedSegments)
        val base = if (n == 1L) size else maxOf(alignDown(size / n), blocksPerSegment * BLOCK)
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
