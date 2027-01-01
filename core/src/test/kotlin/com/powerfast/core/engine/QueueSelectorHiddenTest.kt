package com.powerfast.core.engine

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class QueueSelectorHiddenTest {
    private fun order(ids: List<Long>, hidden: Set<Long>, id: Long, to: Int) =
        QueueSelector.moveVisible(ids, hidden, id, to).entries.sortedBy { it.value }.map { it.key }

    @Test
    fun positionsCountOnlyWhatTheListShows() {
        val ids = listOf(1L, 90L, 2L, 3L, 91L)
        assertEquals(listOf(3L, 90L, 1L, 2L, 91L), order(ids, setOf(90, 91), 3, 0))
        assertEquals(listOf(2L, 90L, 1L, 3L, 91L), order(ids, setOf(90, 91), 1, 1))
        assertEquals(listOf(2L, 90L, 3L, 1L, 91L), order(ids, setOf(90, 91), 1, Int.MAX_VALUE))
        assertEquals(listOf(2L, 1L, 3L), order(listOf(1, 2, 3), emptySet(), 1, 1))
    }
}
