package com.powerfast.extractors.playlist

import com.powerfast.extractors.MediaInfo
import com.powerfast.extractors.MediaList
import com.powerfast.plugins.rules.RuleEngine
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/** Why an item of a list is not downloaded. */
enum class SkipReason { DATE, MATCH_FILTER, SIZE, AGE_LIMIT, IN_ARCHIVE, MAX_DOWNLOADS, DESELECTED, RANGE }

data class Decision(val index: Int, val item: MediaInfo, val skip: SkipReason?)

/**
 * Item filters of a list download (B-0324 dates, B-0325 match filters, B-0326 sizes, B-0327 age limit,
 * B-0328 max downloads / break on existing, B-0483 ranges).
 */
data class ListFilters(
    val dateAfter: LocalDate? = null,
    val dateBefore: LocalDate? = null,
    /** Simple conditions on title/uploader/duration, same grammar as rule conditions: "title*=live", "duration>600", "!title*=trailer". */
    val match: List<String> = emptyList(),
    val minSizeBytes: Long? = null,
    val maxSizeBytes: Long? = null,
    /** The viewer's age limit: items rated above it are skipped. */
    val ageLimit: Int? = null,
    val maxDownloads: Int? = null,
    val breakOnExisting: Boolean = false,
    /** 1-based item ranges such as "1-5,8,10-" (B-0483). */
    val ranges: String? = null,
)

object ListPlanner {
    fun parseDate(s: String?): LocalDate? {
        val t = s?.trim() ?: return null
        if (t.isEmpty()) return null
        runCatching { return LocalDate.parse(t.take(10)) }
        runCatching { return OffsetDateTime.parse(t).toLocalDate() }
        runCatching { return ZonedDateTime.parse(t, DateTimeFormatter.RFC_1123_DATE_TIME).toLocalDate() }
        if (t.length == 8 && t.all { it.isDigit() }) runCatching { return LocalDate.parse(t, DateTimeFormatter.BASIC_ISO_DATE) }
        return null
    }

    fun parseRanges(spec: String?, size: Int): Set<Int>? {
        val s = spec?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val out = HashSet<Int>()
        for (part in s.split(',')) {
            val p = part.trim()
            if (p.isEmpty()) continue
            if (p.contains('-')) {
                val a = p.substringBefore('-').trim().toIntOrNull() ?: 1
                val b = p.substringAfter('-').trim().toIntOrNull() ?: size
                for (i in maxOf(1, a)..minOf(size, b)) out += i
            } else p.toIntOrNull()?.let { if (it in 1..size) out += it } ?: throw IllegalArgumentException("bad range '$p'")
        }
        return out
    }

    private val COND = Regex("^(!)?\\s*([a-z_]+)\\s*(\\*=|\\^=|\\$=|!=|<=|>=|=|<|>)\\s*(.*)$")

    fun matches(item: MediaInfo, condition: String): Boolean {
        val m = COND.matchEntire(condition.trim()) ?: throw IllegalArgumentException("bad match filter '$condition'")
        val (neg, key, op, raw) = m.destructured
        val value = raw.trim().trim('"', '\'')
        val text: String? = when (key) {
            "title" -> item.title; "uploader" -> item.uploader; "description" -> item.description; "id" -> item.id
            "duration" -> item.durationSeconds?.toString(); "is_live" -> item.liveNow.toString(); "age_limit" -> item.ageLimit?.toString()
            "album" -> item.album; "artist" -> item.artist; "tags" -> item.tags.joinToString(",")
            else -> throw IllegalArgumentException("unknown match key '$key'")
        }
        val r = if (text == null) false else when (op) {
            "*=" -> text.contains(value, true); "^=" -> text.startsWith(value, true); "$=" -> text.endsWith(value, true)
            "=" -> text.equals(value, true) || (text.toDoubleOrNull() != null && text.toDoubleOrNull() == value.toDoubleOrNull())
            "!=" -> !text.equals(value, true)
            else -> {
                val a = text.toDoubleOrNull(); val b = value.toDoubleOrNull()
                if (a == null || b == null) false else when (op) { "<" -> a < b; "<=" -> a <= b; ">" -> a > b; else -> a >= b }
            }
        }
        return if (neg.isNotEmpty()) !r else r
    }

    fun plan(list: MediaList, filters: ListFilters, archive: DownloadArchive? = null, deselected: Set<String> = emptySet()): List<Decision> {
        val range = parseRanges(filters.ranges, list.entries.size)
        var taken = 0
        var stop = false
        return list.entries.mapIndexed { i, item ->
            val skip: SkipReason? = when {
                stop -> SkipReason.MAX_DOWNLOADS
                range != null && (i + 1) !in range -> SkipReason.RANGE
                item.id in deselected -> SkipReason.DESELECTED
                archive != null && archive.contains(item.extractor, item.id) -> { if (filters.breakOnExisting) stop = true; SkipReason.IN_ARCHIVE }
                filters.ageLimit != null && item.ageLimit != null && item.ageLimit > filters.ageLimit -> SkipReason.AGE_LIMIT
                dateSkip(item, filters) -> SkipReason.DATE
                filters.match.any { !matches(item, it) } -> SkipReason.MATCH_FILTER
                sizeSkip(item, filters) -> SkipReason.SIZE
                filters.maxDownloads != null && taken >= filters.maxDownloads -> SkipReason.MAX_DOWNLOADS
                else -> null
            }
            if (skip == null) taken++
            Decision(i + 1, item, skip)
        }
    }

    private fun dateSkip(item: MediaInfo, f: ListFilters): Boolean {
        if (f.dateAfter == null && f.dateBefore == null) return false
        val d = parseDate(item.published) ?: return true
        return (f.dateAfter != null && d.isBefore(f.dateAfter)) || (f.dateBefore != null && d.isAfter(f.dateBefore))
    }

    private fun sizeSkip(item: MediaInfo, f: ListFilters): Boolean {
        if (f.minSizeBytes == null && f.maxSizeBytes == null) return false
        val size = item.formats.mapNotNull { it.sizeBytes }.maxOrNull() ?: return false
        return (f.minSizeBytes != null && size < f.minSizeBytes) || (f.maxSizeBytes != null && size > f.maxSizeBytes)
    }

    /** "Skip the rest after N errors" (B-0329): true when the list download should stop. */
    fun shouldAbort(errorsSoFar: Int, skipAfterErrors: Int?): Boolean = skipAfterErrors != null && skipAfterErrors > 0 && errorsSoFar >= skipAfterErrors
}

enum class ListOrder { SOURCE, REVERSE, TITLE, DATE_NEWEST, DATE_OLDEST, DURATION, RANDOM }

/** Per-item and bulk edits before a list is queued (B-0316, B-0317) and the order of download (S-0050). */
object ListEditor {
    fun order(items: List<MediaInfo>, order: ListOrder, seed: Long = 0): List<MediaInfo> = when (order) {
        ListOrder.SOURCE -> items
        ListOrder.REVERSE -> items.reversed()
        ListOrder.TITLE -> items.sortedBy { it.title?.lowercase() ?: "" }
        ListOrder.DATE_NEWEST -> items.sortedByDescending { ListPlanner.parseDate(it.published) ?: LocalDate.MIN }
        ListOrder.DATE_OLDEST -> items.sortedBy { ListPlanner.parseDate(it.published) ?: LocalDate.MAX }
        ListOrder.DURATION -> items.sortedBy { it.durationSeconds ?: Double.MAX_VALUE }
        ListOrder.RANDOM -> items.shuffled(java.util.Random(seed))
    }

    fun rename(item: MediaInfo, title: String): MediaInfo = item.copy(title = title.trim().take(300))

    /** Applies a name template to every item: {index}, {title}, {uploader}, {id}, {album}. */
    fun bulkRename(items: List<MediaInfo>, template: String, pad: Int = 2): List<MediaInfo> = items.mapIndexed { i, it ->
        it.copy(title = RuleEngine.template(template, mapOf("index" to (i + 1).toString().padStart(pad, '0'), "title" to (it.title ?: ""), "uploader" to (it.uploader ?: ""), "id" to it.id, "album" to (it.album ?: ""))).take(300))
    }

    /** Playlist-as-album and album-artist options (B-0407). */
    fun asAlbum(list: MediaList, albumArtist: String? = null): List<MediaInfo> =
        list.entries.map { it.copy(album = list.title ?: it.album, artist = albumArtist ?: it.artist ?: it.uploader) }

    /** "This video or the whole list?" (B-0318): the entry the URL points at, if the list has it. */
    fun entryFor(list: MediaList, url: String): MediaInfo? = list.entries.firstOrNull { it.pageUrl == url || it.formats.any { f -> f.url == url } }
}

/** Download archive (B-0330): one "extractor id" line per finished item, so nothing is fetched twice. */
class DownloadArchive(lines: Collection<String> = emptyList()) {
    private val keys = LinkedHashSet<String>()
    init { lines.forEach { l -> l.trim().takeIf { it.isNotEmpty() && !it.startsWith("#") }?.let { keys += it } } }

    @Synchronized fun contains(extractor: String, id: String): Boolean = key(extractor, id) in keys
    @Synchronized fun add(extractor: String, id: String): Boolean = keys.add(key(extractor, id))
    @Synchronized fun remove(extractor: String, id: String): Boolean = keys.remove(key(extractor, id))
    @Synchronized fun size(): Int = keys.size
    @Synchronized fun serialize(): String = keys.joinToString("\n", postfix = if (keys.isEmpty()) "" else "\n")

    private fun key(extractor: String, id: String) = extractor.trim() + " " + id.trim().replace('\n', ' ').replace('\r', ' ')

    companion object { fun parse(text: String) = DownloadArchive(text.lines()) }
}

/** How an observed source is followed (B-0320 subscriptions, B-0321 future uploads only, B-0322 sync, B-0323 retry missing). */
data class Subscription(
    val sourceUrl: String,
    val futureOnly: Boolean,
    /** Ids known when the subscription was made; with [futureOnly] they are never downloaded. */
    val baselineIds: Set<String>,
    val downloadedIds: Set<String>,
    val failedIds: Set<String> = emptySet(),
)

data class SyncPlan(val toDownload: List<MediaInfo>, val toRetry: List<MediaInfo>, val removedAtSource: Set<String>, val updated: Subscription)

object SourceSync {
    fun subscribe(list: MediaList, futureOnly: Boolean): Subscription =
        Subscription(list.pageUrl, futureOnly, if (futureOnly) list.entries.map { it.id }.toSet() else emptySet(), emptySet())

    /** Compares the source as it is now with what was downloaded. Never deletes local files: removals are only reported. */
    fun plan(sub: Subscription, now: MediaList): SyncPlan {
        val ids = now.entries.map { it.id }.toSet()
        val fresh = now.entries.filter { it.id !in sub.downloadedIds && it.id !in sub.baselineIds && it.id !in sub.failedIds }
        val retry = now.entries.filter { it.id in sub.failedIds && it.id !in sub.downloadedIds }
        return SyncPlan(fresh, retry, sub.downloadedIds - ids, sub)
    }

    fun markDownloaded(sub: Subscription, id: String) = sub.copy(downloadedIds = sub.downloadedIds + id, failedIds = sub.failedIds - id)
    fun markFailed(sub: Subscription, id: String) = sub.copy(failedIds = sub.failedIds + id)
}
