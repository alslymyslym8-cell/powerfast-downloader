package com.powerfast.parity.listing

import com.powerfast.parity.capture.Hosts
import com.powerfast.parity.naming.NameTemplate

/** The fields of a download that list rules need; the app maps DownloadItem to this. */
data class Entry(
    val id: Long, val name: String, val url: String, val mimeType: String?, val totalBytes: Long?, val downloadedBytes: Long,
    val bytesPerSecond: Long, val etaSeconds: Long?, val state: String, val createdAtMillis: Long, val completedAtMillis: Long?,
    val queuePosition: Int = 0, val fileMissing: Boolean = false, val isUpload: Boolean = false,
) {
    val fraction: Double get() = if (totalBytes == null || totalBytes <= 0) 0.0 else (downloadedBytes.toDouble() / totalBytes).coerceIn(0.0, 1.0)
    val type: String get() = NameTemplate.typeOf(name.substringAfterLast('.', ""), mimeType)
    val completed: Boolean get() = state == "COMPLETED"
    val stopped: Boolean get() = state == "PAUSED" || state == "FAILED" || state == "CANCELLED"
}

/** Natural order: "file2" before "file10", case-insensitive, digits compared as numbers of any length (C-0029). */
object NaturalOrder : Comparator<String> {
    override fun compare(a: String, b: String): Int {
        var i = 0; var j = 0
        while (i < a.length && j < b.length) {
            val ca = a[i]; val cb = b[j]
            if (ca.isDigit() && cb.isDigit()) {
                var si = i; while (si < a.length && a[si] == '0') si++
                var sj = j; while (sj < b.length && b[sj] == '0') sj++
                var ei = si; while (ei < a.length && a[ei].isDigit()) ei++
                var ej = sj; while (ej < b.length && b[ej].isDigit()) ej++
                val la = ei - si; val lb = ej - sj
                if (la != lb) return la - lb
                for (k in 0 until la) { val d = a[si + k] - b[sj + k]; if (d != 0) return d }
                i = ei; j = ej
            } else {
                val d = ca.lowercaseChar().compareTo(cb.lowercaseChar())
                if (d != 0) return d
                i++; j++
            }
        }
        val rest = (a.length - i) - (b.length - j)
        return if (rest != 0) rest else a.compareTo(b)
    }
}

enum class SortKey { QUEUE, NAME, SIZE, DATE_ADDED, DATE_FINISHED, PROGRESS, SPEED, REMAINING_TIME, STATUS, TYPE, SITE }

/** Sorting (C-0027, TTL-0083). Unknown values (no size, no ETA) always go last, whatever the direction. */
object Sorting {
    private val statusRank = listOf("RUNNING", "RETRYING", "VERIFYING", "PROBING", "QUEUED", "WAITING_NETWORK", "WAITING_WIFI", "SCHEDULED", "PAUSED", "FAILED", "CANCELLED", "COMPLETED")

    fun sort(list: List<Entry>, key: SortKey, ascending: Boolean = true): List<Entry> {
        fun <T : Comparable<T>> by(sel: (Entry) -> T?): Comparator<Entry> = Comparator { a, b ->
            val x = sel(a); val y = sel(b)
            when { x == null && y == null -> 0; x == null -> 1; y == null -> -1; else -> if (ascending) x.compareTo(y) else y.compareTo(x) }
        }
        val c: Comparator<Entry> = when (key) {
            SortKey.QUEUE -> by { it.queuePosition }
            SortKey.NAME -> Comparator { a, b -> NaturalOrder.compare(a.name, b.name).let { if (ascending) it else -it } }
            SortKey.SIZE -> by { it.totalBytes }
            SortKey.DATE_ADDED -> by { it.createdAtMillis }
            SortKey.DATE_FINISHED -> by { it.completedAtMillis }
            SortKey.PROGRESS -> by { it.fraction }
            SortKey.SPEED -> by { it.bytesPerSecond }
            SortKey.REMAINING_TIME -> by { it.etaSeconds }
            SortKey.STATUS -> by { statusRank.indexOf(it.state).let { i -> if (i < 0) statusRank.size else i } }
            SortKey.TYPE -> by { it.type }
            SortKey.SITE -> by { Hosts.of(it.url) }
        }
        return list.sortedWith(c.thenComparing { a, b -> NaturalOrder.compare(a.name, b.name) }.thenComparingLong { it.id })
    }
}

/** History and list filters (C-0040, FDM-0004, FDM-0010). */
data class ListFilter(val sites: Set<String> = emptySet(), val types: Set<String> = emptySet(), val states: Set<String> = emptySet(), val missingFilesOnly: Boolean = false, val query: String = "") {
    fun accepts(e: Entry): Boolean {
        if (sites.isNotEmpty() && (Hosts.of(e.url)?.let { h -> sites.any { Hosts.matches(it, h) } } != true)) return false
        if (types.isNotEmpty() && e.type !in types) return false
        if (states.isNotEmpty() && e.state !in states) return false
        if (missingFilesOnly && !(e.completed && e.fileMissing)) return false
        if (query.isNotBlank() && !e.name.contains(query.trim(), true) && !e.url.contains(query.trim(), true)) return false
        return true
    }
    fun apply(list: List<Entry>): List<Entry> = list.filter(::accepts)

    companion object {
        /** Sites present in a list, most frequent first: the choices of the site filter. */
        fun sitesOf(list: List<Entry>): List<Pair<String, Int>> = list.mapNotNull { Hosts.of(it.url) }.groupingBy { it }.eachCount().toList().sortedWith(compareBy({ -it.second }, { it.first }))
    }
}

enum class SelectMenu { ALL, DOWNLOADS_ONLY, UPLOADS_ONLY, COMPLETED, STOPPED, NONE, INVERT }

object Selection {
    fun apply(menu: SelectMenu, list: List<Entry>, current: Set<Long>): Set<Long> = when (menu) {
        SelectMenu.ALL -> list.map { it.id }.toSet()
        SelectMenu.DOWNLOADS_ONLY -> list.filter { !it.isUpload && !it.completed }.map { it.id }.toSet()
        SelectMenu.UPLOADS_ONLY -> list.filter { it.isUpload }.map { it.id }.toSet()
        SelectMenu.COMPLETED -> list.filter { it.completed }.map { it.id }.toSet()
        SelectMenu.STOPPED -> list.filter { it.stopped }.map { it.id }.toSet()
        SelectMenu.NONE -> emptySet()
        SelectMenu.INVERT -> list.map { it.id }.filter { it !in current }.toSet()
    }

    data class Total(val count: Int, val knownBytes: Long, val downloadedBytes: Long, val unknownSizes: Int)

    /** Total size of the selection (C-0051); items without a known size are counted apart, never guessed. */
    fun total(list: List<Entry>, selected: Set<Long>): Total {
        val s = list.filter { it.id in selected }
        return Total(s.size, s.sumOf { it.totalBytes ?: 0L }, s.sumOf { it.downloadedBytes }, s.count { it.totalBytes == null })
    }
}

enum class GroupBy { NONE, TYPE, TIME, SITE, STATE }
enum class TimeBucket { TODAY, YESTERDAY, THIS_WEEK, THIS_MONTH, OLDER }

/** Grouping by file type or time (C-0044, C-0045) and captured-list grouping by time (S-0072). */
object Grouping {
    fun bucket(millis: Long, nowMillis: Long, zone: java.time.ZoneId): TimeBucket {
        val d = java.time.Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
        val today = java.time.Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        val days = java.time.temporal.ChronoUnit.DAYS.between(d, today)
        return when {
            days <= 0 -> TimeBucket.TODAY
            days == 1L -> TimeBucket.YESTERDAY
            days < 7 -> TimeBucket.THIS_WEEK
            d.year == today.year && d.month == today.month || days < 31 -> TimeBucket.THIS_MONTH
            else -> TimeBucket.OLDER
        }
    }

    /** Group keys are stable codes; groups keep the order of first appearance except TIME, which is newest first. */
    fun group(list: List<Entry>, by: GroupBy, nowMillis: Long, zone: java.time.ZoneId = java.time.ZoneOffset.UTC): List<Pair<String, List<Entry>>> = when (by) {
        GroupBy.NONE -> listOf("" to list)
        GroupBy.TYPE -> list.groupBy { it.type }.toList()
        GroupBy.SITE -> list.groupBy { Hosts.of(it.url) ?: "" }.toList()
        GroupBy.STATE -> list.groupBy { it.state }.toList()
        GroupBy.TIME -> list.groupBy { bucket(it.completedAtMillis ?: it.createdAtMillis, nowMillis, zone) }.toList().sortedBy { it.first.ordinal }.map { it.first.name to it.second }
    }
}

/** Relative or absolute dates (C-0022) as a code + number the UI turns into words. */
object RelativeTime {
    enum class Unit { NOW, MINUTES, HOURS, DAYS, ABSOLUTE }
    data class Value(val unit: Unit, val amount: Long)
    fun of(millis: Long, nowMillis: Long): Value {
        val s = (nowMillis - millis) / 1000
        return when {
            s < 0 -> Value(Unit.ABSOLUTE, 0)
            s < 60 -> Value(Unit.NOW, 0)
            s < 3600 -> Value(Unit.MINUTES, s / 60)
            s < 86400 -> Value(Unit.HOURS, s / 3600)
            s < 7 * 86400 -> Value(Unit.DAYS, s / 86400)
            else -> Value(Unit.ABSOLUTE, 0)
        }
    }
}

/** What the progress line of a row shows (C-0014, TTL-0049 speed first). */
data class ProgressDisplay(val percent: Boolean = true, val sizes: Boolean = true, val speed: Boolean = true, val eta: Boolean = true, val speedFirst: Boolean = false) {
    /** Ordered part keys: "speed", "percent", "sizes", "eta". */
    fun parts(running: Boolean): List<String> {
        val l = ArrayList<String>()
        if (percent) l += "percent"; if (sizes) l += "sizes"
        if (running && speed) { if (speedFirst) l.add(0, "speed") else l += "speed" }
        if (running && eta) l += "eta"
        return l
    }
}

/** History housekeeping (B-0561, C-0408, C-0411): duplicates and records whose file is gone. */
object HistoryCleanup {
    data class Plan(val duplicateIds: List<Long>, val missingFileIds: List<Long>)

    /** Among finished records with the same link, the newest is kept. */
    fun plan(list: List<Entry>): Plan {
        val done = list.filter { it.completed }
        val dup = done.groupBy { it.url }.values.flatMap { g -> g.sortedByDescending { it.completedAtMillis ?: it.createdAtMillis }.drop(1) }.map { it.id }
        return Plan(dup, done.filter { it.fileMissing && it.id !in dup }.map { it.id })
    }

    /** "Remove finished entries automatically" (B-0644, C-0309): ids finished longer ago than [afterMillis]; 0 = at once. */
    fun autoRemove(list: List<Entry>, afterMillis: Long, nowMillis: Long): List<Long> =
        list.filter { it.completed && nowMillis - (it.completedAtMillis ?: nowMillis) >= afterMillis }.map { it.id }
}
