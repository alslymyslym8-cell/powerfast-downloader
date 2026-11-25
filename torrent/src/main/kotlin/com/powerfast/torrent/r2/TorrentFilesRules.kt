package com.powerfast.torrent.r2

import java.io.File

/** A-0348 first and last piece priority: the pieces that hold the head and tail of each wanted media file. */
object FirstLastPieces {
    data class FileSpan(val index: Int, val offset: Long, val size: Long, val wanted: Boolean, val path: String = "")

    private val MEDIA = setOf("mp4", "mkv", "avi", "mov", "webm", "m4v", "ts", "flv", "wmv", "mpg", "mpeg", "mp3", "flac", "m4a", "ogg", "opus", "wav", "aac")

    fun isMedia(path: String): Boolean = path.substringAfterLast('.', "").lowercase() in MEDIA

    /** Piece indices to raise: the first [headBytes] and last [tailBytes] of every wanted (media, when [mediaOnly]) file. */
    fun pieces(files: List<FileSpan>, pieceLength: Int, headBytes: Long = 2L shl 20, tailBytes: Long = 1L shl 20, mediaOnly: Boolean = true): Set<Int> {
        require(pieceLength > 0)
        val out = sortedSetOf<Int>()
        for (f in files) {
            if (!f.wanted || f.size <= 0) continue
            if (mediaOnly && !isMedia(f.path)) continue
            val first = f.offset / pieceLength
            val last = (f.offset + f.size - 1) / pieceLength
            val headEnd = minOf(last, (f.offset + minOf(headBytes, f.size) - 1) / pieceLength)
            val tailStart = maxOf(first, (f.offset + f.size - minOf(tailBytes, f.size)) / pieceLength)
            for (p in first..headEnd) out += p.toInt()
            for (p in tailStart..last) out += p.toInt()
        }
        return out
    }
}

/**
 * A-0349 streaming while downloading: a sliding window of piece deadlines ahead of the player's read position,
 * and the byte range a local reader may serve now.
 */
object StreamingWindow {
    data class Deadline(val piece: Int, val deadlineMs: Int)

    /** Pieces from the read position: the first [urgent] with short deadlines, the next ones staggered. */
    fun deadlines(fileOffset: Long, fileSize: Long, readPosition: Long, pieceLength: Int, windowPieces: Int = 16, urgent: Int = 3, have: (Int) -> Boolean = { false }): List<Deadline> {
        if (fileSize <= 0 || readPosition >= fileSize) return emptyList()
        val first = ((fileOffset + readPosition.coerceAtLeast(0)) / pieceLength).toInt()
        val last = ((fileOffset + fileSize - 1) / pieceLength).toInt()
        val out = ArrayList<Deadline>()
        var k = 0
        var p = first
        while (p <= last && out.size < windowPieces) {
            if (!have(p)) {
                out += Deadline(p, if (k < urgent) 500 + k * 250 else 2_000 + (k - urgent) * 1_000)
                k++
            }
            p++
        }
        return out
    }

    /** Bytes of the file readable from [readPosition] without a gap (0 = the reader must wait). */
    fun readable(fileOffset: Long, fileSize: Long, readPosition: Long, pieceLength: Int, have: (Int) -> Boolean): Long {
        if (readPosition >= fileSize) return 0
        var p = ((fileOffset + readPosition) / pieceLength).toInt()
        val last = ((fileOffset + fileSize - 1) / pieceLength).toInt()
        var end = readPosition
        while (p <= last && have(p)) {
            end = minOf(fileSize, (p + 1).toLong() * pieceLength - fileOffset)
            p++
        }
        return (end - readPosition).coerceAtLeast(0)
    }

    /** A file can start playing when its head and tail (container index) are present. */
    fun canStart(fileOffset: Long, fileSize: Long, pieceLength: Int, have: (Int) -> Boolean, headBytes: Long = 1L shl 20): Boolean {
        if (fileSize <= 0) return false
        val lastPiece = ((fileOffset + fileSize - 1) / pieceLength).toInt()
        return readable(fileOffset, fileSize, 0, pieceLength, have) >= minOf(headBytes, fileSize) && have(lastPiece)
    }
}

/** A-0350 rename files inside a torrent, A-0351 remove unselected files, A-0366 safe removal, A-0357 move, A-0356 incomplete handling. */
object TorrentFileOps {
    private val FORBIDDEN = charArrayOf('/', '\\', ':', '*', '?', '"', '<', '>', '|', '\u0000')

    sealed class Rename {
        data class Ok(val newRelativePath: String) : Rename()
        data class Rejected(val reason: String) : Rename()
    }

    /** Renames the last path component only; never moves a file out of its folder; no clash with another file of the torrent. */
    fun rename(relativePath: String, newName: String, otherPaths: Collection<String>): Rename {
        val n = newName.trim()
        if (n.isEmpty() || n == "." || n == "..") return Rename.Rejected("empty or reserved name")
        if (n.any { it in FORBIDDEN || it.code < 32 }) return Rename.Rejected("the name has a character that is not allowed")
        if (n.toByteArray(Charsets.UTF_8).size > 255) return Rename.Rejected("the name is too long")
        if (n.endsWith(".") || n.endsWith(" ")) return Rename.Rejected("the name must not end with a dot or space")
        val dir = relativePath.substringBeforeLast('/', "")
        val target = if (dir.isEmpty()) n else "$dir/$n"
        if (target == relativePath) return Rename.Ok(target)
        if (otherPaths.any { it.equals(target, ignoreCase = true) && it != relativePath }) return Rename.Rejected("another file of this torrent has that name")
        return Rename.Ok(target)
    }

    data class FileState(val relativePath: String, val wanted: Boolean, val size: Long, val doneBytes: Long)

    /** True if [relative] stays inside [root] after normalisation (no "..", no absolute path, no symlink escape check here). */
    fun contained(root: File, relative: String): Boolean {
        if (relative.isEmpty() || relative.startsWith("/") || relative.contains('\u0000')) return false
        val r = root.absoluteFile.normalize()
        val t = File(r, relative).normalize()
        return t.path.startsWith(r.path + File.separator)
    }

    /**
     * A-0351: unselected files to delete on completion — only partial files libtorrent had to create because a
     * piece is shared with a wanted file; a complete unselected file the user had before is kept.
     */
    fun unselectedToRemove(files: List<FileState>, root: File): List<String> =
        files.filter { !it.wanted && it.doneBytes < it.size && contained(root, it.relativePath) }.map { it.relativePath }

    data class RemovalPlan(val deleteFiles: List<String>, val deleteEmptyDirs: List<String>, val skipped: List<String>)

    /**
     * A-0366 safe removal: only paths listed by the torrent and contained in its folder are deleted; folders
     * only when they become empty, deepest first; the torrent's root folder last and never the download root.
     */
    fun removalPlan(files: List<FileState>, root: File, singleFile: Boolean): RemovalPlan {
        val del = ArrayList<String>()
        val skipped = ArrayList<String>()
        val dirs = sortedSetOf<String>(compareByDescending<String> { it.count { c -> c == '/' } }.thenBy { it })
        for (f in files) {
            if (!contained(root, f.relativePath)) {
                skipped += f.relativePath
                continue
            }
            del += f.relativePath
            var d = f.relativePath.substringBeforeLast('/', "")
            while (d.isNotEmpty()) {
                dirs += d
                d = d.substringBeforeLast('/', "")
            }
        }
        return RemovalPlan(del, if (singleFile) emptyList() else dirs.toList(), skipped)
    }

    /** A-0356 incomplete-download handling: a suffix on unfinished files, or a separate folder. */
    data class IncompleteOptions(val suffixEnabled: Boolean = false, val suffix: String = ".!pf", val separateFolder: String? = null)

    fun workingName(relativePath: String, complete: Boolean, o: IncompleteOptions): String =
        if (!complete && o.suffixEnabled && o.suffix.isNotEmpty() && !relativePath.endsWith(o.suffix)) relativePath + o.suffix else relativePath

    fun finalName(workingPath: String, o: IncompleteOptions): String =
        if (o.suffixEnabled && o.suffix.isNotEmpty() && workingPath.endsWith(o.suffix)) workingPath.removeSuffix(o.suffix) else workingPath

    enum class MoveVerdict { OK, SAME_FOLDER, INSIDE_ITSELF, NOT_ENOUGH_SPACE, TARGET_NOT_WRITABLE }

    /** A-0357 move on completion / move storage. A cross-volume move needs the full size free on the target. */
    fun checkMove(from: File, to: File, totalBytes: Long, sameVolume: Boolean, freeOnTarget: Long, targetWritable: Boolean): MoveVerdict {
        val a = from.absoluteFile.normalize().path
        val b = to.absoluteFile.normalize().path
        return when {
            a == b -> MoveVerdict.SAME_FOLDER
            b.startsWith(a + File.separator) -> MoveVerdict.INSIDE_ITSELF
            !targetWritable -> MoveVerdict.TARGET_NOT_WRITABLE
            !sameVolume && freeOnTarget >= 0 && freeOnTarget < totalBytes -> MoveVerdict.NOT_ENOUGH_SPACE
            else -> MoveVerdict.OK
        }
    }

    /** A-0359 SAF / SD-card storage: libtorrent writes to a real path; a tree URI is the publish target after completion. */
    enum class StorageRoute { DIRECT_PATH, APP_FOLDER_THEN_PUBLISH }

    fun storageRoute(targetIsTreeUri: Boolean, appHasAllFilesAccess: Boolean): StorageRoute =
        if (targetIsTreeUri && !appHasAllFilesAccess) StorageRoute.APP_FOLDER_THEN_PUBLISH else StorageRoute.DIRECT_PATH

    /** Space needed in the app folder for the publish route: the selected bytes, plus a second copy while publishing unless moved file by file. */
    fun spaceNeeded(selectedBytes: Long, largestFile: Long, route: StorageRoute): Long =
        if (route == StorageRoute.DIRECT_PATH) selectedBytes else selectedBytes + largestFile
}

/**
 * A-0367 stop torrent at zero speed, A-0384 seed / share mode, A-0372 seeding outside the download limit,
 * A-0410 completion hook after the hash check, A-0411 network / battery rules, FDM-0080 availability.
 */
object TorrentRuntimeRules {
    /** A-0367: a download with no payload for [stallMinutes] and no seeds is stopped (never one that still fetches metadata under the timeout). */
    fun stopAtZeroSpeed(enabled: Boolean, zeroForSeconds: Long, stallMinutes: Int, connectedSeeds: Int, availability: Float, progress: Float): Boolean =
        enabled && progress < 1f && zeroForSeconds >= stallMinutes.coerceAtLeast(1) * 60L && (connectedSeeds == 0 || availability < 1f)

    enum class Mode { NORMAL, SEED_MODE, SHARE_MODE, UPLOAD_ONLY }

    /**
     * A-0384. SEED_MODE: files are assumed complete and checked lazily — only for data the user says is there.
     * SHARE_MODE: download only what improves the share ratio; needs a multi-piece torrent and no file selection.
     */
    fun modeAllowed(mode: Mode, hasMetadata: Boolean, allFilesPresent: Boolean, filesSkipped: Boolean, isPrivate: Boolean): Boolean = when (mode) {
        Mode.NORMAL, Mode.UPLOAD_ONLY -> true
        Mode.SEED_MODE -> hasMetadata && allFilesPresent
        Mode.SHARE_MODE -> hasMetadata && !filesSkipped && !isPrivate
    }

    /** A-0372: active slots. Seeding items do not use download slots unless the user counts them together. */
    data class Slots(val activeDownloads: Int, val activeSeeds: Int, val activeLimit: Int)

    fun slots(maxDownloads: Int, maxSeeds: Int, seedsCountTowardDownloadLimit: Boolean): Slots {
        val d = maxDownloads.coerceAtLeast(1)
        val s = maxSeeds.coerceAtLeast(0)
        return if (seedsCountTowardDownloadLimit) Slots(d, s, d) else Slots(d, s, d + s)
    }

    /**
     * A-0410 completion hook: actions run only after the final hash check passed. Allowed actions are built-in
     * (notify, move, rescan media, stop seeding, open folder); a downloaded file is never executed.
     */
    enum class HookAction { NOTIFY, MOVE_TO_FOLDER, MEDIA_RESCAN, STOP_SEEDING, REMOVE_FROM_LIST }

    fun hookActions(configured: List<String>, hashCheckPassed: Boolean): List<HookAction> {
        if (!hashCheckPassed) return emptyList()
        return configured.mapNotNull { name -> HookAction.values().firstOrNull { it.name.equals(name.trim(), true) } }.distinct()
    }

    data class Power(val charging: Boolean, val batteryPercent: Int, val powerSaveMode: Boolean)

    enum class Gate { RUN, DOWNLOAD_ONLY, PAUSE_BATTERY, PAUSE_NETWORK }

    /** A-0411: Wi-Fi-only and battery rules for torrents (seeding stops first, downloading at the lower limit). */
    fun gate(networkAllowed: Boolean, metered: Boolean, seedOnMetered: Boolean, power: Power, onlyWhenCharging: Boolean, minBatteryPercent: Int): Gate = when {
        !networkAllowed -> Gate.PAUSE_NETWORK
        onlyWhenCharging && !power.charging -> Gate.PAUSE_BATTERY
        !power.charging && power.batteryPercent < minBatteryPercent.coerceIn(0, 100) -> Gate.PAUSE_BATTERY
        (metered && !seedOnMetered) || (power.powerSaveMode && !power.charging) -> Gate.DOWNLOAD_ONLY
        else -> Gate.RUN
    }

    /** FDM-0080: "last seen complete" is updated whenever a seed is connected or the distributed copies reach 1. */
    fun lastSeenComplete(previousMillis: Long?, connectedSeeds: Int, availability: Float, nowMillis: Long): Long? =
        if (connectedSeeds > 0 || availability >= 1f) nowMillis else previousMillis

    /** Availability text value: distributed copies with two decimals, capped for display. */
    fun availabilityText(availability: Float): String = "%.2f".format(java.util.Locale.ROOT, availability.coerceIn(0f, 999f))

    /** TTL-0047 custom search app: a URL template with %s (must be https or a market/app link) filled with the encoded query. */
    fun searchUrl(template: String, query: String): String? {
        val t = template.trim()
        if (!t.contains("%s") || !(t.startsWith("https://") || t.startsWith("http://"))) return null
        return t.replace("%s", java.net.URLEncoder.encode(query.trim(), "UTF-8"))
    }
}

/** FLD-0071 regex filter for feed items, FLD-0074 / TTL-0062 feed refresh interval. */
object FeedRules {
    data class Filter(val include: String = "", val exclude: String = "", val caseSensitive: Boolean = false, val minBytes: Long = 0, val maxBytes: Long = 0)

    sealed class Compiled {
        class Ok(val include: Regex?, val exclude: Regex?, val filter: Filter) : Compiled()
        data class Bad(val reason: String) : Compiled()
    }

    private const val MAX_PATTERN = 500

    fun compile(f: Filter): Compiled {
        fun rx(p: String): Regex? = if (p.isBlank()) null else Regex(p, if (f.caseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE))
        if (f.include.length > MAX_PATTERN || f.exclude.length > MAX_PATTERN) return Compiled.Bad("pattern too long")
        return try {
            Compiled.Ok(rx(f.include), rx(f.exclude), f)
        } catch (e: java.util.regex.PatternSyntaxException) {
            Compiled.Bad(e.description ?: "bad pattern")
        }
    }

    /** Titles are cut to 500 chars before matching so a hostile feed cannot make a pattern run long. */
    fun matches(c: Compiled.Ok, title: String, sizeBytes: Long? = null): Boolean {
        val t = title.take(500)
        if (c.include != null && !c.include.containsMatchIn(t)) return false
        if (c.exclude != null && c.exclude.containsMatchIn(t)) return false
        if (sizeBytes != null) {
            if (c.filter.minBytes > 0 && sizeBytes < c.filter.minBytes) return false
            if (c.filter.maxBytes > 0 && sizeBytes > c.filter.maxBytes) return false
        }
        return true
    }

    const val MIN_REFRESH_MINUTES = 15
    const val MAX_REFRESH_MINUTES = 7 * 24 * 60

    /** Refresh interval in minutes, clamped; a feed's own `<ttl>` may only lengthen it. */
    fun refreshMinutes(userMinutes: Int, feedTtlMinutes: Int? = null): Int {
        val u = userMinutes.coerceIn(MIN_REFRESH_MINUTES, MAX_REFRESH_MINUTES)
        return if (feedTtlMinutes != null && feedTtlMinutes > u) feedTtlMinutes.coerceAtMost(MAX_REFRESH_MINUTES) else u
    }

    /** Next refresh; after [failures] failed fetches the interval doubles each time, up to a day. */
    fun nextRefreshMillis(lastMillis: Long, minutes: Int, failures: Int = 0): Long {
        val base = minutes.coerceIn(MIN_REFRESH_MINUTES, MAX_REFRESH_MINUTES) * 60_000L
        val backoff = if (failures <= 0) base else minOf(base shl failures.coerceAtMost(10), maxOf(base, 86_400_000L))
        return lastMillis + backoff
    }

    /** Items already seen (by guid, else link) are not added twice. */
    fun fresh(items: List<Pair<String?, String>>, seen: Set<String>): List<Pair<String?, String>> {
        val now = HashSet<String>()
        return items.filter { (guid, link) -> val k = guid?.takeIf { it.isNotBlank() } ?: link; k !in seen && now.add(k) }
    }
}
