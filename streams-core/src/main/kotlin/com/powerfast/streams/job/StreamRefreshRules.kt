package com.powerfast.streams.job

/**
 * What the host does when a stream job fails because its signed links ran out (FR-384): fetch the manifest
 * again from the address the user gave and go on from the segment journal (the plan fingerprint ignores query
 * strings, so fresh tokens resume the same parts). Only a link the user already had is asked again; a 401, a
 * DRM refusal or any other failure is never retried this way, and nothing is bypassed.
 */
object StreamRefreshRules {
    /** Refreshes per job before it stays failed. */
    const val MAX_REFRESHES = 3

    /** Failure code of an expired link, as the engine reports it (StreamFailure / RefusalReason name). */
    const val LINK_EXPIRED = "LINK_EXPIRED"

    fun shouldRefresh(failureCode: String?, refreshesSoFar: Int, userPaused: Boolean = false): Boolean =
        !userPaused && failureCode == LINK_EXPIRED && refreshesSoFar in 0 until MAX_REFRESHES

    /** A new job starts with a clean count; progress since the last refresh earns the job its tries back. */
    fun nextCount(refreshesSoFar: Int, partsDoneAtLastRefresh: Int, partsDoneNow: Int): Int =
        if (partsDoneNow > partsDoneAtLastRefresh) 1 else refreshesSoFar + 1

    /**
     * The address kept in the finished-jobs list: no query string, no fragment and no user-info, because signed
     * links carry their token there (never stored in clear).
     */
    fun redactUrl(url: String): String {
        var u = url.trim().substringBefore('#').substringBefore('?')
        val schemeEnd = u.indexOf("://")
        if (schemeEnd > 0) {
            val authorityEnd = u.indexOf('/', schemeEnd + 3).let { if (it < 0) u.length else it }
            val at = u.lastIndexOf('@', authorityEnd - 1)
            if (at > schemeEnd) u = u.substring(0, schemeEnd + 3) + u.substring(at + 1)
        }
        return u
    }

    /** Keeps the newest [max] finished jobs (by id, which grows with time). */
    fun <T> trim(items: List<T>, max: Int, id: (T) -> Long): List<T> =
        if (items.size <= max) items else items.sortedByDescending(id).take(max)
}
