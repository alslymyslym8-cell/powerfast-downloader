package com.powerfast.downloader.ui.inc3

import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/** Pure logic of the list lane (R1a increment 3). No Android types here: everything is tested on the JVM. */

enum class SortKey { QUEUE, NAME, SIZE, ADDED, PROGRESS, TYPE }

enum class DateFilter { ANY, TODAY, WEEK, MONTH }

/** File type derived from the name, then the MIME type (C-0033 filter by type, ADM-0129 category in properties). */
enum class FileKind {
    VIDEO, AUDIO, IMAGE, DOCUMENT, ARCHIVE, APP, OTHER;

    companion object {
        private val EXT: Map<String, FileKind> = buildMap {
            fun reg(kind: FileKind, vararg e: String) { for (x in e) this[x] = kind }
            reg(VIDEO, "mp4", "mkv", "webm", "avi", "mov", "flv", "wmv", "m4v", "3gp", "ts", "mpg", "mpeg")
            reg(AUDIO, "mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma", "amr")
            reg(IMAGE, "jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "heic", "avif", "tif", "tiff")
            reg(DOCUMENT, "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "epub", "odt", "ods", "odp", "rtf", "csv", "mobi", "djvu")
            reg(ARCHIVE, "zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "zst", "iso", "img", "cab")
            reg(APP, "apk", "apks", "xapk", "apkm", "exe", "msi", "dmg", "deb", "rpm", "jar")
        }

        fun extensionOf(fileName: String): String {
            val dot = fileName.lastIndexOf('.')
            return if (dot <= 0 || dot == fileName.length - 1) "" else fileName.substring(dot + 1).lowercase(Locale.ROOT)
        }

        fun of(fileName: String, mime: String?): FileKind {
            EXT[extensionOf(fileName)]?.let { return it }
            val m = mime?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT) ?: return OTHER
            return when {
                m.startsWith("video/") -> VIDEO
                m.startsWith("audio/") -> AUDIO
                m.startsWith("image/") -> IMAGE
                m == "application/pdf" || m.startsWith("text/") -> DOCUMENT
                m == "application/zip" || m == "application/x-7z-compressed" || m == "application/vnd.rar" || m == "application/gzip" -> ARCHIVE
                m == "application/vnd.android.package-archive" -> APP
                else -> OTHER
            }
        }
    }
}

enum class MoveTo { TOP, UP, DOWN, BOTTOM }

/** What the list shows and in which order (FilterSort.dc.html). */
data class ListQuery(
    val sort: SortKey = SortKey.QUEUE,
    val descending: Boolean = false,
    val kinds: Set<FileKind> = emptySet(),
    val date: DateFilter = DateFilter.ANY,
) {
    val isDefault: Boolean get() = sort == SortKey.QUEUE && !descending && kinds.isEmpty() && date == DateFilter.ANY
    val filterCount: Int get() = (if (kinds.isEmpty()) 0 else 1) + (if (date == DateFilter.ANY) 0 else 1)
}

object ListLogic {
    private fun dayOf(millis: Long, zone: ZoneId): Long = Instant.ofEpochMilli(millis).atZone(zone).toLocalDate().toEpochDay()

    fun matchesDate(createdAtMillis: Long, filter: DateFilter, nowMillis: Long, zone: ZoneId): Boolean {
        if (filter == DateFilter.ANY) return true
        val age = dayOf(nowMillis, zone) - dayOf(createdAtMillis, zone)
        return when (filter) {
            DateFilter.TODAY -> age == 0L
            DateFilter.WEEK -> age in 0..6
            DateFilter.MONTH -> age in 0..29
            DateFilter.ANY -> true
        }
    }

    fun progress(item: DownloadItem): Double {
        if (item.state == DownloadState.COMPLETED) return 1.0
        val total = item.totalBytes ?: return 0.0
        return if (total <= 0) 0.0 else (item.downloadedBytes.toDouble() / total).coerceIn(0.0, 1.0)
    }

    private fun comparator(key: SortKey): Comparator<DownloadItem> = when (key) {
        SortKey.QUEUE -> compareBy { it.queuePosition }
        SortKey.NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.fileName }
        SortKey.SIZE -> compareBy { it.totalBytes ?: -1L }
        SortKey.ADDED -> compareBy { it.createdAtMillis }
        SortKey.PROGRESS -> compareBy { progress(it) }
        SortKey.TYPE -> compareBy<DownloadItem> { FileKind.of(it.fileName, it.mimeType).ordinal }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.fileName }
    }

    /** Filter, then a stable sort: ties keep the queue order (and then the id). */
    fun apply(items: List<DownloadItem>, q: ListQuery, nowMillis: Long, zone: ZoneId): List<DownloadItem> {
        val filtered = items.filter { i ->
            (q.kinds.isEmpty() || FileKind.of(i.fileName, i.mimeType) in q.kinds) && matchesDate(i.createdAtMillis, q.date, nowMillis, zone)
        }
        val base = comparator(q.sort)
        val ordered = if (q.descending) base.reversed() else base
        return filtered.sortedWith(ordered.thenBy { it.queuePosition }.thenBy { it.id })
    }

    /**
     * C-0028 "apply sorting to queue order": the new position of every unfinished task, in the order [q] shows
     * them. Finished entries keep their place after the queue. Returns id → position for tasks that move.
     */
    fun queueOrderFor(items: List<DownloadItem>, q: ListQuery, nowMillis: Long, zone: ZoneId): List<Long> {
        val sortOnly = q.copy(kinds = emptySet(), date = DateFilter.ANY)
        return apply(items.filter { it.state != DownloadState.COMPLETED }, sortOnly, nowMillis, zone).map { it.id }
    }

    /** Target index for [DownloadsApi.move] inside [orderedIds] (queue order), or null when nothing would change. */
    fun moveTarget(orderedIds: List<Long>, id: Long, to: MoveTo): Int? {
        val i = orderedIds.indexOf(id)
        if (i < 0) return null
        val target = when (to) {
            MoveTo.TOP -> 0
            MoveTo.UP -> i - 1
            MoveTo.DOWN -> i + 1
            MoveTo.BOTTOM -> orderedIds.lastIndex
        }
        return if (target == i || target < 0 || target > orderedIds.lastIndex) null else target
    }

    /** Average speed since the transfer first started (C-0019); null when it cannot be known. */
    fun averageSpeed(item: DownloadItem, nowMillis: Long): Long? {
        val start = item.startedAtMillis ?: return null
        val end = item.completedAtMillis ?: nowMillis
        val seconds = (end - start) / 1000
        if (seconds <= 0 || item.downloadedBytes <= 0) return null
        return item.downloadedBytes / seconds
    }

    /** "Name: value" lines to headers (C-0105). Lines without a colon or with an empty name are returned as bad. */
    fun parseHeaderLines(text: String): Pair<Map<String, String>, List<String>> {
        val ok = LinkedHashMap<String, String>()
        val bad = ArrayList<String>()
        for (raw in text.lines()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            val colon = line.indexOf(':')
            val name = if (colon > 0) line.substring(0, colon).trim() else ""
            val value = if (colon > 0) line.substring(colon + 1).trim() else ""
            if (name.isEmpty() || value.isEmpty() || name.any { it.isWhitespace() || it.code >= 0x7F }) bad += line else ok[name] = value
        }
        return ok to bad
    }

    fun headerLines(headers: Map<String, String>): String = headers.entries.joinToString("\n") { "${it.key}: ${it.value}" }

    /** Compares a computed hash with text from the clipboard: case and surrounding text do not matter. */
    fun hashMatches(computedHex: String, clipboardText: String?): Boolean? {
        val clip = clipboardText?.trim()?.lowercase(Locale.ROOT)?.takeIf { it.isNotEmpty() } ?: return null
        val hexRuns = Regex("[0-9a-f]{32,128}").findAll(clip).map { it.value }.toList()
        if (hexRuns.isEmpty()) return null
        return computedHex.lowercase(Locale.ROOT) in hexRuns
    }

    fun toHex(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }
}

/** Size and speed text (C-0020 size units style, C-0021 bits or bytes). Western digits; the caller isolates for RTL. */
object UnitFormat {
    /** [decimal] = powers of 1000 with "kB, MB, GB"; otherwise powers of 1024 with [iec] labels "KiB" or the usual "KB". */
    fun bytes(value: Long, decimal: Boolean = false, iec: Boolean = false): String {
        val b = value.coerceAtLeast(0)
        val k = if (decimal) 1000.0 else 1024.0
        val units = when {
            decimal -> arrayOf("B", "kB", "MB", "GB", "TB")
            iec -> arrayOf("B", "KiB", "MiB", "GiB", "TiB")
            else -> arrayOf("B", "KB", "MB", "GB", "TB")
        }
        var v = b.toDouble()
        var i = 0
        while (v >= k && i < units.lastIndex) { v /= k; i++ }
        return when {
            i == 0 -> "$b ${units[0]}"
            i == 1 -> String.format(Locale.US, "%.0f %s", Math.floor(v), units[i])
            v < 100 -> String.format(Locale.US, "%.1f %s", v, units[i])
            else -> String.format(Locale.US, "%.0f %s", v, units[i])
        }
    }

    /** Bits per second, always decimal: "850 kbit", "12.4 Mbit". The caller adds "/s". */
    fun bits(bytesPerSecond: Long): String {
        val bits = bytesPerSecond.coerceAtLeast(0) * 8
        return when {
            bits < 1000 -> "$bits bit"
            bits < 1_000_000 -> String.format(Locale.US, "%.0f kbit", bits / 1000.0)
            bits < 1_000_000_000 -> String.format(Locale.US, "%.1f Mbit", bits / 1_000_000.0)
            else -> String.format(Locale.US, "%.2f Gbit", bits / 1_000_000_000.0)
        }
    }
}

/** Fixed-size history of total speed samples for the live graph (C-0068). Oldest first. */
class SpeedHistory(private val capacity: Int = 60) {
    private val data = LongArray(capacity)
    private var size = 0
    private var next = 0

    @Synchronized
    fun add(bytesPerSecond: Long) {
        data[next] = bytesPerSecond.coerceAtLeast(0)
        next = (next + 1) % capacity
        if (size < capacity) size++
    }

    @Synchronized
    fun samples(): List<Long> = List(size) { i -> data[(next - size + i + capacity * 2) % capacity] }

    @Synchronized
    fun peak(): Long = samples().maxOrNull() ?: 0
}

/** Preferences of the list screen (C-0015 card info, C-0019…C-0021 units, C-0070/C-0071/C-0126 bars). */
data class ListPrefs(
    val showSpeed: Boolean = true,
    val showEta: Boolean = true,
    val showBadges: Boolean = true,
    val showSegments: Boolean = true,
    /** C-0121: connections, average speed and the date added on every row. */
    val showStats: Boolean = false,
    val averageSpeed: Boolean = false,
    /** "binary" (KB = 1024), "iec" (KiB) or "decimal" (kB = 1000). */
    val sizeUnits: String = "binary",
    val speedInBits: Boolean = false,
    val showFab: Boolean = true,
    val showHeaderButtons: Boolean = true,
    val barAtBottom: Boolean = false,
    /** C-0063: long-press opens the row menu (false: long-press starts selection). */
    val longPressMenu: Boolean = true,
    val query: ListQuery = ListQuery(),
) {
    fun toMap(): Map<String, String> = linkedMapOf(
        "showSpeed" to showSpeed.toString(), "showEta" to showEta.toString(), "showBadges" to showBadges.toString(),
        "showSegments" to showSegments.toString(), "showStats" to showStats.toString(), "averageSpeed" to averageSpeed.toString(),
        "sizeUnits" to sizeUnits, "speedInBits" to speedInBits.toString(), "showFab" to showFab.toString(),
        "showHeaderButtons" to showHeaderButtons.toString(), "barAtBottom" to barAtBottom.toString(),
        "longPressMenu" to longPressMenu.toString(), "sort" to query.sort.name, "descending" to query.descending.toString(),
        "kinds" to query.kinds.joinToString(",") { it.name }, "date" to query.date.name,
    )

    companion object {
        val SIZE_UNITS = listOf("binary", "iec", "decimal")

        /** Unknown or damaged values fall back to the defaults. */
        fun fromMap(m: Map<String, String?>): ListPrefs {
            val d = ListPrefs()
            fun b(k: String, def: Boolean) = when (m[k]) { "true" -> true; "false" -> false; else -> def }
            return ListPrefs(
                showSpeed = b("showSpeed", d.showSpeed), showEta = b("showEta", d.showEta), showBadges = b("showBadges", d.showBadges),
                showSegments = b("showSegments", d.showSegments), showStats = b("showStats", d.showStats),
                averageSpeed = b("averageSpeed", d.averageSpeed),
                sizeUnits = m["sizeUnits"]?.takeIf { it in SIZE_UNITS } ?: d.sizeUnits,
                speedInBits = b("speedInBits", d.speedInBits), showFab = b("showFab", d.showFab),
                showHeaderButtons = b("showHeaderButtons", d.showHeaderButtons), barAtBottom = b("barAtBottom", d.barAtBottom),
                longPressMenu = b("longPressMenu", d.longPressMenu),
                query = ListQuery(
                    sort = SortKey.entries.firstOrNull { it.name == m["sort"] } ?: SortKey.QUEUE,
                    descending = b("descending", false),
                    kinds = m["kinds"].orEmpty().split(',').mapNotNull { n -> FileKind.entries.firstOrNull { it.name == n } }.toSet(),
                    date = DateFilter.entries.firstOrNull { it.name == m["date"] } ?: DateFilter.ANY,
                ),
            )
        }
    }
}

/** Two panes on wide screens (Tablet.dc.html, C-0239, C-0246): list and details side by side from 840 dp. */
object PaneLogic {
    const val TWO_PANE_MIN_DP = 840

    fun twoPane(widthDp: Int): Boolean = widthDp >= TWO_PANE_MIN_DP

    /** Share of the width for the list pane. */
    fun listWeight(widthDp: Int): Float = if (widthDp >= 1200) 0.38f else 0.45f
}

/** Everything the row menu can offer (RowMenu.dc.html, C-0081…C-0088, C-0125). */
enum class MenuAction {
    OPEN, OPEN_WITH, OPEN_FOLDER, SHARE_FILE, PAUSE, RESUME, RETRY, START_NOW, FORCE_START, REDOWNLOAD, EDIT, REFRESH_LINK, ADD_MIRROR,
    MOVE_PRIVATE, HASH, COPY_LINK, SHARE_LINK, MOVE_TOP, MOVE_UP, MOVE_DOWN, MOVE_BOTTOM, SELECT, PROPERTIES, DELETE,
}

object RowMenuLogic {
    private val PAUSABLE = setOf(
        DownloadState.QUEUED, DownloadState.PROBING, DownloadState.RUNNING, DownloadState.WAITING_NETWORK,
        DownloadState.WAITING_WIFI, DownloadState.SCHEDULED, DownloadState.RETRYING,
    )
    private val STARTABLE_NOW = setOf(DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI, DownloadState.SCHEDULED, DownloadState.RETRYING)
    private val FAILED = setOf(DownloadState.FAILED, DownloadState.CANCELLED)

    /**
     * Actions for [item], in menu order. [queueIds] is the queue order of unfinished tasks (for the move
     * entries). File actions appear only for finished downloads; edit and link actions only for unfinished ones.
     */
    fun actionsFor(item: DownloadItem, queueIds: List<Long>, fileMissing: Boolean = false): List<MenuAction> = buildList {
        val done = item.state == DownloadState.COMPLETED
        if (done && !fileMissing) {
            add(MenuAction.OPEN); add(MenuAction.OPEN_WITH); add(MenuAction.OPEN_FOLDER); add(MenuAction.SHARE_FILE); add(MenuAction.MOVE_PRIVATE); add(MenuAction.HASH)
        }
        if (item.state in PAUSABLE) add(MenuAction.PAUSE)
        if (item.state == DownloadState.PAUSED) add(MenuAction.RESUME)
        if (item.state in FAILED) add(MenuAction.RETRY)
        if (item.state in STARTABLE_NOW) add(MenuAction.START_NOW)
        if (item.state == DownloadState.QUEUED) add(MenuAction.FORCE_START)
        add(MenuAction.REDOWNLOAD)
        if (!done) {
            add(MenuAction.EDIT); add(MenuAction.REFRESH_LINK); add(MenuAction.ADD_MIRROR)
            if (ListLogic.moveTarget(queueIds, item.id, MoveTo.UP) != null) { add(MenuAction.MOVE_TOP); add(MenuAction.MOVE_UP) }
            if (ListLogic.moveTarget(queueIds, item.id, MoveTo.DOWN) != null) { add(MenuAction.MOVE_DOWN); add(MenuAction.MOVE_BOTTOM) }
        }
        add(MenuAction.COPY_LINK); add(MenuAction.SHARE_LINK); add(MenuAction.SELECT); add(MenuAction.PROPERTIES); add(MenuAction.DELETE)
    }

    fun moveOf(action: MenuAction): MoveTo? = when (action) {
        MenuAction.MOVE_TOP -> MoveTo.TOP
        MenuAction.MOVE_UP -> MoveTo.UP
        MenuAction.MOVE_DOWN -> MoveTo.DOWN
        MenuAction.MOVE_BOTTOM -> MoveTo.BOTTOM
        else -> null
    }
}
