package com.powerfast.core

import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.Segment
import com.powerfast.core.engine.SegmentPlanner
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SegmentPlannerTest {
    @Test
    fun planCoversWholeFileWithoutGaps() {
        val size = 10 * MIB + 12345
        val segs = SegmentPlanner.plan(size, 4, MIB)
        assertEquals(4, segs.size)
        assertEquals(0L, segs.first().start)
        assertEquals(size, segs.last().end)
        segs.zipWithNext().forEach { (a, b) -> assertEquals(a.end, b.start) }
        segs.dropLast(1).forEach { assertEquals(0L, it.end % SegmentPlanner.BLOCK) }
    }

    @Test
    fun arbitraryMinimumIsHonouredAlongWithBlockAlignment() {
        for (minimum in listOf(32_769L, 100_000L, 164_000L)) {
            for (size in listOf(100_000L, 210_000L, 240_000L, 900_000L)) {
                val parts = SegmentPlanner.plan(size, 32, minimum)
                assertEquals(0L, parts.first().start)
                assertEquals(size, parts.last().end)
                assertTrue(parts.size == 1 || parts.all { it.end - it.start >= minimum })
                parts.zipWithNext().forEach { (a, b) ->
                    assertEquals(a.end, b.start)
                    assertEquals(0L, b.start % SegmentPlanner.BLOCK)
                }
            }
        }
    }

    @Test
    fun smallFileGetsOneSegment() {
        assertEquals(1, SegmentPlanner.plan(300_000, 8, MIB).size)
    }

    @Test
    fun splitRespectsMinimumSegment() {
        val s = Segment(0, 0, 8 * MIB, MIB)
        val tail = SegmentPlanner.split(s, 1, MIB)
        assertNotNull(tail)
        assertEquals(s.end, tail!!.start)
        assertEquals(8 * MIB, tail.end)
        assertTrue(s.remaining >= MIB && tail.remaining >= MIB)
        assertNull(SegmentPlanner.split(Segment(2, 0, MIB, 0), 3, MIB))
    }
}
