package com.powerfast.core.unique

/**
 * R02: how much mobile data the "Wi-Fi and mobile together" mode may use. [limitBytes] per calendar month, 0 = the
 * mode may not use mobile data at all (a cap must be chosen, so nobody is surprised by a bill). Thread-safe.
 */
class DataCap(@Volatile var limitBytes: Long, month: String, used: Long, private val monthNow: () -> String) {
    private val lock = Any()
    private var month = month
    private var used = used.coerceAtLeast(0)

    fun usedBytes(): Long = synchronized(lock) { roll(); used }

    fun monthKey(): String = synchronized(lock) { roll(); month }

    fun add(n: Long) = synchronized(lock) {
        roll()
        if (n > 0) used += n
    }

    fun left(): Long = synchronized(lock) { roll(); (limitBytes - used).coerceAtLeast(0) }

    /** False when [next] more bytes would pass the cap. */
    fun allows(next: Long = 1): Boolean = limitBytes > 0 && left() >= next.coerceAtLeast(1)

    private fun roll() {
        val now = monthNow()
        if (now != month) {
            month = now
            used = 0
        }
    }
}
