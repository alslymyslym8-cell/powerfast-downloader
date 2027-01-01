package com.powerfast.core.unique

/** R15: sites often add the best version of a video hours after publishing it. */
object BetterQuality {
    data class Offer(val id: String, val height: Int, val bandwidth: Long)

    /** The best offer that is clearly better than what was saved, or null. */
    fun find(savedHeight: Int, savedBandwidth: Long, offers: List<Offer>): Offer? = offers
        .filter { o -> if (savedHeight > 0 && o.height > 0 && o.height != savedHeight) o.height > savedHeight * 1.1 else savedBandwidth > 0 && o.bandwidth > savedBandwidth * 1.3 }
        .maxWithOrNull(compareBy<Offer> { it.height }.thenBy { it.bandwidth })

    private val AFTER_HOURS = longArrayOf(2, 8, 24, 72, 168)

    /** When to look again after [checks] looks; null = stop looking. */
    fun nextCheckAt(savedAt: Long, checks: Int): Long? = AFTER_HOURS.getOrNull(checks)?.let { savedAt + it * 3_600_000 }
}
