package com.powerfast.core.unique

/** Times of a video as people write them: 75, 1:15, 1:02:03.5. */
object Clock {
    /** Milliseconds, or null when [text] is not a time. */
    fun parse(text: String): Long? {
        val parts = text.trim().split(':')
        if (parts.size !in 1..3 || !Regex("\\d{1,6}(?:\\.\\d{1,3})?").matches(parts.last())) return null
        if (parts.dropLast(1).any { !Regex("\\d{1,4}").matches(it) }) return null
        if (parts.size > 1 && (parts.last().toDouble() >= 60 || (parts.size == 3 && parts[1].toInt() >= 60))) return null
        return parts.dropLast(1).fold(0L) { a, p -> a * 60 + p.toLong() } * (if (parts.size > 1) 60_000 else 0) + Math.round(parts.last().toDouble() * 1000)
    }

    fun format(ms: Long): String {
        val s = ms / 1000
        return if (s >= 3600) "%d:%02d:%02d".format(java.util.Locale.ROOT, s / 3600, s / 60 % 60, s % 60) else "%d:%02d".format(java.util.Locale.ROOT, s / 60, s % 60)
    }
}
