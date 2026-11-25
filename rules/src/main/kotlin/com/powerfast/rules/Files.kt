package com.powerfast.rules

import com.powerfast.r3.common.SafeRegex
import com.powerfast.r3.common.Urls
import java.io.File

/** Renaming rules (B-0546 masks that create sub-folders, B-0547 regex clean-up maps, B-0548 path routing by file role). */
object Renaming {
    data class CleanStep(val pattern: String, val replacement: String)

    val DEFAULT_CLEANUP = listOf(CleanStep("[._]+", " "), CleanStep("\\s{2,}", " "), CleanStep("\\s+-\\s+-\\s+", " - "), CleanStep("^\\s+|\\s+$", ""))

    /** Applies the steps to the name without its extension. A bad pattern is skipped; an empty result keeps the old name. */
    fun clean(fileName: String, steps: List<CleanStep>): String {
        val dot = fileName.lastIndexOf('.')
        var base = if (dot > 0) fileName.substring(0, dot) else fileName
        val ext = if (dot > 0) fileName.substring(dot) else ""
        for (s in steps) {
            val r = SafeRegex.compile(s.pattern, ignoreCase = true) ?: continue
            val next = try { r.replace(base.take(SafeRegex.MAX_INPUT), s.replacement) } catch (_: Exception) { base }
            base = next
        }
        val safe = Templates.safeSegment(base)
        return if (base.isBlank() || safe == "_") fileName else safe + ext
    }

    /** A mask such as `{category}/{year}/{name}.{ext}`: the last segment is the file name, the rest are folders to create. */
    fun applyMask(mask: String, f: LinkFacts, zone: java.time.ZoneId = java.time.ZoneId.systemDefault()): Pair<String, String> {
        val expanded = mask.replace('\\', '/').split('/').map { seg -> Templates.expand(seg, f, zone = zone) }.filter { it.isNotEmpty() && it != "_" }
        if (expanded.isEmpty()) return "" to f.fileName
        var name = expanded.last()
        if (!mask.substringAfterLast('/').contains("{ext}") && !mask.substringAfterLast('/').contains("{filename}") && f.extension.isNotEmpty() && Urls.extension(name) != f.extension) name += "." + f.extension
        return expanded.dropLast(1).joinToString("/") to name
    }

    enum class Role { MAIN, SUBTITLE, THUMBNAIL, METADATA, AUDIO_TRACK, SAMPLE, CHECKSUM, TEMPORARY }

    fun roleOf(fileName: String): Role {
        val n = fileName.lowercase()
        return when (Urls.extension(n)) {
            "srt", "vtt", "ass", "ssa", "sub", "idx", "ttml", "lrc" -> Role.SUBTITLE
            "nfo", "json", "xml", "description", "txt" -> if (n.endsWith(".info.json") || n.endsWith(".nfo") || n.endsWith(".description")) Role.METADATA else Role.MAIN
            "sfv", "md5", "sha1", "sha256", "sha512", "par2" -> Role.CHECKSUM
            "part", "pfpart", "tmp", "crdownload", "ytdl" -> Role.TEMPORARY
            "jpg", "jpeg", "png", "webp" -> if (Regex("(thumb|poster|cover|folder|fanart)").containsMatchIn(n)) Role.THUMBNAIL else Role.MAIN
            else -> if (Regex("(^|[ ._-])sample([ ._-]|$)").containsMatchIn(n)) Role.SAMPLE else Role.MAIN
        }
    }

    /** Sub-folder for a file by its role; empty = next to the main file. */
    fun routeByRole(fileName: String, routes: Map<Role, String>): String = routes[roleOf(fileName)]?.let { Templates.safePath(it) } ?: ""
}

/** List and folder housekeeping (C-0308 auto-clean finished items, C-0301 delete empty sub-folders, C-0300 follow-through). */
object Housekeeping {
    data class CleanPolicy(val enabled: Boolean = false, val afterDays: Int = 0, val onlyWhenFileMissing: Boolean = false, val keepFailed: Boolean = true, val maxFinishedKept: Int = 0)
    data class Finished(val id: Long, val completedAtMillis: Long, val fileExists: Boolean, val failed: Boolean = false)

    /** Ids of list rows to remove (rows only; files are never deleted by auto-clean). */
    fun rowsToRemove(items: List<Finished>, policy: CleanPolicy, nowMillis: Long): List<Long> {
        if (!policy.enabled) return emptyList()
        val candidates = items.filter { !(it.failed && policy.keepFailed) }
        val byAge = candidates.filter { f ->
            val old = policy.afterDays <= 0 || nowMillis - f.completedAtMillis >= policy.afterDays * 86_400_000L
            old && (!policy.onlyWhenFileMissing || !f.fileExists)
        }.map { it.id }.toMutableSet()
        if (policy.maxFinishedKept > 0) candidates.sortedByDescending { it.completedAtMillis }.drop(policy.maxFinishedKept).forEach { byAge += it.id }
        return items.map { it.id }.filter { it in byAge }
    }

    /** Removes empty folders below [root] (never [root] itself, never through links). Returns how many were removed. */
    fun deleteEmptySubfolders(root: File, maxDepth: Int = 16): Int {
        var removed = 0
        fun visit(dir: File, depth: Int) {
            if (depth > maxDepth || java.nio.file.Files.isSymbolicLink(dir.toPath())) return
            dir.listFiles()?.filter { it.isDirectory }?.forEach { visit(it, depth + 1) }
            if (dir != root && dir.listFiles()?.isEmpty() == true && dir.delete()) removed++
        }
        if (root.isDirectory) visit(root, 0)
        return removed
    }

    /** Move / rename follow-through (C-0300): the new stored path of a row after the user moved or renamed its file. */
    fun followThrough(oldPath: String, movedFrom: String, movedTo: String): String =
        if (oldPath == movedFrom) movedTo else if (oldPath.startsWith(movedFrom.trimEnd('/') + "/")) movedTo.trimEnd('/') + oldPath.substring(movedFrom.trimEnd('/').length) else oldPath
}
