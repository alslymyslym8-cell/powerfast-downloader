package com.powerfast.parity.storage

import com.powerfast.parity.listing.NaturalOrder
import java.io.File

/** Built-in file manager rules (C-0310, FLD-0013, C-0249): listing, sorting, hidden files, safe paths. */
object FileBrowser {
    enum class Sort { NAME, SIZE, DATE, TYPE }
    data class Item(val file: File, val name: String, val isDirectory: Boolean, val sizeBytes: Long, val modifiedMillis: Long, val hidden: Boolean, val childCount: Int?)

    fun list(dir: File, showHidden: Boolean = false, sort: Sort = Sort.NAME, ascending: Boolean = true, query: String = ""): List<Item> {
        val files = dir.listFiles() ?: return emptyList()
        val items = files.map { f -> Item(f, f.name, f.isDirectory, if (f.isDirectory) 0 else f.length(), f.lastModified(), f.name.startsWith("."), if (f.isDirectory) f.list()?.size else null) }
            .filter { (showHidden || !it.hidden) && (query.isBlank() || it.name.contains(query.trim(), true)) }
        val c: Comparator<Item> = when (sort) {
            Sort.NAME -> Comparator { a, b -> NaturalOrder.compare(a.name, b.name) }
            Sort.SIZE -> compareBy { it.sizeBytes }
            Sort.DATE -> compareBy { it.modifiedMillis }
            Sort.TYPE -> compareBy<Item> { it.name.substringAfterLast('.', "").lowercase() }.thenComparator { a, b -> NaturalOrder.compare(a.name, b.name) }
        }
        // Folders always come first.
        return items.sortedWith(compareBy<Item> { !it.isDirectory }.then(if (ascending) c else c.reversed()))
    }

    /** True when [target] is [root] or inside it after resolving "..": browsing and file actions never leave the roots. */
    fun isInside(root: File, target: File): Boolean {
        val r = runCatching { root.canonicalPath }.getOrNull() ?: return false
        val t = runCatching { target.canonicalPath }.getOrNull() ?: return false
        return t == r || t.startsWith(r + File.separator)
    }

    fun writableRoots(candidates: List<File>): List<File> = candidates.filter { it.isDirectory && it.canWrite() }

    /** A new name from the user: one path segment only. */
    fun validName(name: String): Boolean = name.isNotBlank() && name != "." && name != ".." && name.none { it == '/' || it == '\\' || it.code < 32 } && name.toByteArray().size <= 255

    fun rename(root: File, file: File, newName: String): File? {
        if (!validName(newName) || !isInside(root, file)) return null
        val target = File(file.parentFile, newName)
        if (target.exists() || !isInside(root, target)) return null
        return if (file.renameTo(target)) target else null
    }

    enum class FailureChoice { TRY_AGAIN, IGNORE, IGNORE_ALL, ABORT }
    data class DeleteResult(val deleted: Int, val failed: List<File>, val aborted: Boolean)

    /** Deletes files and folders inside [root]; on a failure asks [onFailure] (FDM-0047). Never follows a path outside the root. */
    fun delete(root: File, targets: List<File>, onFailure: (File) -> FailureChoice = { FailureChoice.IGNORE }): DeleteResult {
        var deleted = 0; val failed = ArrayList<File>(); var ignoreAll = false
        for (t in targets) {
            if (!isInside(root, t) || t.canonicalPath == root.canonicalPath) { failed += t; continue }
            var done = false
            while (!done) {
                if (deleteTree(t)) { deleted++; done = true } else if (ignoreAll) { failed += t; done = true } else when (onFailure(t)) {
                    FailureChoice.TRY_AGAIN -> {}
                    FailureChoice.IGNORE -> { failed += t; done = true }
                    FailureChoice.IGNORE_ALL -> { ignoreAll = true; failed += t; done = true }
                    FailureChoice.ABORT -> return DeleteResult(deleted, failed + t, true)
                }
            }
        }
        return DeleteResult(deleted, failed, false)
    }

    private fun deleteTree(f: File): Boolean {
        if (!f.exists()) return true
        // A symbolic link is removed itself; its target is never walked.
        if (f.isDirectory && !java.nio.file.Files.isSymbolicLink(f.toPath())) f.listFiles()?.forEach { if (!deleteTree(it)) return false }
        return f.delete()
    }

    /** Files in a download's folder that the download did not create (FDM-0048): shown before the folder is deleted. */
    fun extraneous(folder: File, ownFiles: Set<String>): List<File> =
        (folder.walkTopDown().filter { it.isFile }.filter { it.relativeTo(folder).path.replace(File.separatorChar, '/') !in ownFiles }.take(500).toList())
}

/** Temporary files (C-0293, C-0294, C-0295, C-0296): what is safe to clear and how much space it frees. */
object TempFiles {
    data class Temp(val file: File, val sizeBytes: Long, val modifiedMillis: Long, val inUse: Boolean)
    data class Summary(val items: List<Temp>, val totalBytes: Long, val clearableBytes: Long)

    /** [suffixes] such as ".part", ".journal"; [inUseNames] = names that belong to downloads still in the list. */
    fun scan(dirs: List<File>, suffixes: Set<String>, inUseNames: Set<String>): Summary {
        val items = dirs.flatMap { d -> d.walkTopDown().maxDepth(4).filter { it.isFile && suffixes.any { s -> it.name.endsWith(s) } }.toList() }
            .distinctBy { it.absolutePath }.map { f -> Temp(f, f.length(), f.lastModified(), f.name in inUseNames || suffixes.any { f.name.removeSuffix(it) in inUseNames }) }
            .sortedByDescending { it.sizeBytes }
        return Summary(items, items.sumOf { it.sizeBytes }, items.filter { !it.inUse }.sumOf { it.sizeBytes })
    }

    /** Deletes only files that no download uses. Returns freed bytes. */
    fun clear(summary: Summary): Long = summary.items.filter { !it.inUse }.sumOf { t -> val n = t.sizeBytes; if (t.file.delete()) n else 0L }
}

/** Storage info screen (C-0277) and removable-storage monitoring (FDM-0234, C-0273). */
object StorageInfo {
    data class Volume(val id: String, val label: String, val totalBytes: Long, val freeBytes: Long, val removable: Boolean, val writable: Boolean) {
        val usedBytes: Long get() = (totalBytes - freeBytes).coerceAtLeast(0)
        val usedFraction: Float get() = if (totalBytes <= 0) 0f else (usedBytes.toFloat() / totalBytes).coerceIn(0f, 1f)
    }
    enum class Level { OK, LOW, CRITICAL }
    fun level(v: Volume, lowThresholdBytes: Long): Level = when { v.freeBytes < lowThresholdBytes / 4 || v.freeBytes < 20L * 1024 * 1024 -> Level.CRITICAL; v.freeBytes < lowThresholdBytes -> Level.LOW; else -> Level.OK }

    data class Change(val removed: List<String>, val added: List<String>)
    /** Compares the volumes seen before and now; downloads saving to a removed volume must pause. */
    fun diff(before: Set<String>, now: Set<String>): Change = Change((before - now).sorted(), (now - before).sorted())

    /** Size per category of files in a folder tree, largest first (the breakdown bar). */
    fun breakdown(root: File, typeOf: (String) -> String, maxFiles: Int = 20_000): List<Pair<String, Long>> =
        root.walkTopDown().filter { it.isFile }.take(maxFiles).groupBy { typeOf(it.name) }.map { it.key to it.value.sumOf { f -> f.length() } }.sortedByDescending { it.second }
}

/** Hidden folder (C-0311): a ".nomedia" marker keeps a folder out of galleries; the files stay where they are. */
object HiddenFolder {
    const val MARKER = ".nomedia"
    fun isHidden(dir: File): Boolean = File(dir, MARKER).exists()
    fun setHidden(dir: File, hidden: Boolean): Boolean {
        if (!dir.isDirectory) return false
        val m = File(dir, MARKER)
        return if (hidden) m.exists() || runCatching { m.createNewFile() }.getOrDefault(false) else !m.exists() || m.delete()
    }
}

/** Move after download (C-0298) and "use server time" (B-0539, C-0303). */
object FileMoves {
    /** Same volume: rename; else copy then delete the source only after the copy is complete and the size matches. */
    fun move(source: File, targetDir: File, unique: (String, (String) -> Boolean) -> String): File? {
        if (!source.isFile) return null
        if (!targetDir.isDirectory && !targetDir.mkdirs()) return null
        val target = File(targetDir, unique(source.name) { File(targetDir, it).exists() })
        if (source.renameTo(target)) return target
        return try {
            source.inputStream().use { i -> target.outputStream().use { o -> i.copyTo(o, 1 shl 16); o.fd.sync() } }
            if (target.length() != source.length()) { target.delete(); null } else { target.setLastModified(source.lastModified()); source.delete(); target }
        } catch (e: java.io.IOException) { target.delete(); null }
    }

    /** Parses an HTTP Last-Modified value; null when missing, malformed, in the future or before 1980. */
    fun serverTimeMillis(lastModified: String?, nowMillis: Long): Long? {
        val s = lastModified?.trim()?.ifEmpty { null } ?: return null
        val t = runCatching { java.time.ZonedDateTime.parse(s, java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli() }.getOrNull() ?: return null
        return t.takeIf { it in 315_532_800_000L..nowMillis + 86_400_000L }
    }

    fun applyServerTime(file: File, lastModified: String?, nowMillis: Long): Boolean = serverTimeMillis(lastModified, nowMillis)?.let { file.setLastModified(it) } ?: false
}
