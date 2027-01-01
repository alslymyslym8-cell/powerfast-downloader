package com.powerfast.core.engine

/**
 * Picks which waiting tasks start (A-0509 maximum simultaneous downloads, A-0510 implicit queue,
 * A-0543 manual order): FIFO by queue position, then by id; only eligible tasks (network rule met,
 * not scheduled for later, not in back-off) are considered.
 */
object QueueSelector {
    data class Candidate(val id: Long, val queuePosition: Int, val eligible: Boolean)

    fun select(waiting: List<Candidate>, runningCount: Int, maxParallel: Int): List<Long> {
        val free = (maxParallel.coerceAtLeast(1) - runningCount).coerceAtLeast(0)
        if (free == 0) return emptyList()
        return waiting.asSequence()
            .filter { it.eligible }
            .sortedWith(compareBy<Candidate>({ it.queuePosition }, { it.id }))
            .take(free)
            .map { it.id }
            .toList()
    }

    /** Running tasks beyond [maxParallel] that should yield (the ones furthest back in the queue). */
    fun excess(running: List<Candidate>, maxParallel: Int): List<Long> {
        val over = running.size - maxParallel.coerceAtLeast(1)
        if (over <= 0) return emptyList()
        return running.sortedWith(compareBy<Candidate>({ it.queuePosition }, { it.id })).takeLast(over).map { it.id }
    }

    /** New positions after moving [id] to index [toPosition] (clamped); returns id → position for every task. */
    fun move(orderedIds: List<Long>, id: Long, toPosition: Int): Map<Long, Int> {
        val list = orderedIds.toMutableList()
        if (!list.remove(id)) return list.withIndex().associate { it.value to it.index }
        list.add(toPosition.coerceIn(0, list.size), id)
        return list.withIndex().associate { it.value to it.index }
    }

    /** [move] where [toPosition] counts only the ids outside [hidden]; hidden ids stay in their slots. */
    fun moveVisible(orderedIds: List<Long>, hidden: Set<Long>, id: Long, toPosition: Int): Map<Long, Int> {
        if (hidden.isEmpty() || id in hidden) return move(orderedIds, id, toPosition)
        val moved = move(orderedIds.filterNot { it in hidden }, id, toPosition).entries.sortedBy { it.value }.map { it.key }.iterator()
        return orderedIds.withIndex().associate { (i, v) -> (if (v in hidden) v else moved.next()) to i }
    }
}
