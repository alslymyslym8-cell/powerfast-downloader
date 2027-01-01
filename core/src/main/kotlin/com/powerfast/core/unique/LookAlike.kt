package com.powerfast.core.unique

/** R16: finds pictures and videos that look the same although their bytes differ (another size, format or quality). */
object LookAlike {
    /** [prints] holds one fingerprint for a picture and several, over time, for a video. */
    class Entry<T>(val item: T, val prints: List<Print>, val durationMs: Long = 0)

    /** Brightness steps to the right ([across]) and down ([down]) in a tiny grey copy. */
    data class Print(val across: Long, val down: Long)

    /** Edge of the grey copy the caller must deliver to [print]. */
    const val SIDE = 9

    /** [grey] = 81 brightness values, line by line; null for a picture with nothing in it (one flat colour). */
    fun print(grey: IntArray): Print? {
        require(grey.size == SIDE * SIDE)
        if (grey.max() - grey.min() < 12) return null
        var a = 0L; var d = 0L
        for (y in 0 until 8) for (x in 0 until 8) {
            a = (a shl 1) or if (grey[y * SIDE + x] < grey[y * SIDE + x + 1]) 1 else 0
            d = (d shl 1) or if (grey[y * SIDE + x] < grey[(y + 1) * SIDE + x]) 1 else 0
        }
        return Print(a, d)
    }

    fun distance(a: Print, b: Print): Int = java.lang.Long.bitCount(a.across xor b.across) + java.lang.Long.bitCount(a.down xor b.down)

    private fun same(a: Entry<*>, b: Entry<*>, limit: Int): Boolean {
        if (a.prints.isEmpty() || a.prints.size != b.prints.size) return false
        if (kotlin.math.abs(a.durationMs - b.durationMs) > maxOf(1_500L, maxOf(a.durationMs, b.durationMs) / 50)) return false
        return a.prints.zip(b.prints).sumOf { (x, y) -> distance(x, y) } <= limit * a.prints.size
    }

    /** Groups of two or more. [limit] of 128 bits may differ: 10 finds other sizes and qualities of the same picture. */
    fun <T> groups(all: List<Entry<T>>, limit: Int = 10): List<List<T>> {
        val head = IntArray(all.size) { it }
        fun top(i: Int): Int { var k = i; while (head[k] != k) { head[k] = head[head[k]]; k = head[k] }; return k }
        for (i in all.indices) for (k in i + 1 until all.size) if (top(i) != top(k) && same(all[i], all[k], limit)) head[top(k)] = top(i)
        return all.indices.groupBy(::top).values.filter { it.size > 1 }.map { g -> g.map { all[it].item } }
    }
}
