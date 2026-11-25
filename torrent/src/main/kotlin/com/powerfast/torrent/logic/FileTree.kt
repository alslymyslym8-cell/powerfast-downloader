package com.powerfast.torrent.logic

import com.powerfast.torrent.FilePriority
import com.powerfast.torrent.TorrentFileInfo
import java.util.Locale

/** Tri-state of a folder checkbox in the add dialog / Files tab (A-0343 file and folder selection). */
enum class Check { ALL, NONE, SOME }

/** One visible row of the flattened file tree. */
data class FileRow(
    val key: String,           // folder path or "#<index>" for a file
    val name: String,
    val depth: Int,
    val isFolder: Boolean,
    val size: Long,
    val doneBytes: Long,
    val fileIndices: List<Int>,
    val check: Check,
    val priority: FilePriority?,
)

enum class FileSort { NAME_ASC, NAME_DESC, SIZE_ASC, SIZE_DESC, PROGRESS_ASC, PROGRESS_DESC, DEFAULT }

/**
 * Folder tree, selection and search/sort over a torrent file list (A-0343, A-0344). Pure; a 10,000-file list is a
 * few milliseconds. With a search query the tree is shown flat (matching files only, full paths), as in TorrentFiles.
 */
object FileTree {
    private class Node(val name: String, val path: String) {
        val folders = LinkedHashMap<String, Node>()
        val files = ArrayList<TorrentFileInfo>()
    }

    fun rows(
        files: List<TorrentFileInfo>,
        priorities: Map<Int, FilePriority>,
        collapsed: Set<String> = emptySet(),
        query: String = "",
        sort: FileSort = FileSort.DEFAULT,
    ): List<FileRow> {
        fun prio(f: TorrentFileInfo) = priorities[f.index] ?: f.priority
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isNotEmpty()) {
            return sortFiles(files.filter { it.path.lowercase(Locale.ROOT).contains(q) }, sort).map { f ->
                FileRow("#${f.index}", f.path, 0, false, f.size, f.doneBytes, listOf(f.index),
                    if (prio(f) == FilePriority.SKIP) Check.NONE else Check.ALL, prio(f))
            }
        }
        val root = Node("", "")
        for (f in files) {
            val parts = f.path.split('/')
            var n = root
            for (i in 0 until parts.size - 1) {
                val p = parts.subList(0, i + 1).joinToString("/")
                n = n.folders.getOrPut(parts[i]) { Node(parts[i], p) }
            }
            n.files += f
        }
        // A single top folder (the usual multi-file layout) is shown as the tree itself.
        val start = if (root.files.isEmpty() && root.folders.size == 1) root.folders.values.first() else root
        val out = ArrayList<FileRow>()
        fun all(n: Node): List<TorrentFileInfo> = n.files + n.folders.values.flatMap { all(it) }
        fun walk(n: Node, depth: Int) {
            val folderList = n.folders.values.toList().let { l ->
                when (sort) {
                    FileSort.NAME_DESC -> l.sortedByDescending { it.name.lowercase(Locale.ROOT) }
                    FileSort.SIZE_ASC -> l.sortedBy { f -> all(f).sumOf { it.size } }
                    FileSort.SIZE_DESC -> l.sortedByDescending { f -> all(f).sumOf { it.size } }
                    FileSort.DEFAULT -> l
                    else -> l.sortedBy { it.name.lowercase(Locale.ROOT) }
                }
            }
            for (folder in folderList) {
                val inside = all(folder)
                val skipped = inside.count { prio(it) == FilePriority.SKIP }
                val check = when (skipped) { 0 -> Check.ALL; inside.size -> Check.NONE; else -> Check.SOME }
                out += FileRow(folder.path, folder.name, depth, true, inside.sumOf { it.size }, inside.sumOf { it.doneBytes },
                    inside.map { it.index }, check, null)
                if (folder.path !in collapsed) walk(folder, depth + 1)
            }
            for (f in sortFiles(n.files, sort)) {
                out += FileRow("#${f.index}", f.path.substringAfterLast('/'), depth, false, f.size, f.doneBytes,
                    listOf(f.index), if (prio(f) == FilePriority.SKIP) Check.NONE else Check.ALL, prio(f))
            }
        }
        walk(start, 0)
        return out
    }

    /** Toggling a row: a fully selected row becomes skipped, anything else becomes selected (NORMAL). */
    fun toggle(row: FileRow, priorities: Map<Int, FilePriority>): Map<Int, FilePriority> {
        val target = if (row.check == Check.ALL) FilePriority.SKIP else FilePriority.NORMAL
        return priorities + row.fileIndices.associateWith { target }
    }

    fun selectAll(files: List<TorrentFileInfo>, selected: Boolean): Map<Int, FilePriority> =
        files.associate { it.index to if (selected) FilePriority.NORMAL else FilePriority.SKIP }

    private fun sortFiles(l: List<TorrentFileInfo>, sort: FileSort): List<TorrentFileInfo> = when (sort) {
        FileSort.NAME_ASC -> l.sortedBy { it.path.lowercase(Locale.ROOT) }
        FileSort.NAME_DESC -> l.sortedByDescending { it.path.lowercase(Locale.ROOT) }
        FileSort.SIZE_ASC -> l.sortedBy { it.size }
        FileSort.SIZE_DESC -> l.sortedByDescending { it.size }
        FileSort.PROGRESS_ASC -> l.sortedBy { if (it.size == 0L) 1.0 else it.doneBytes.toDouble() / it.size }
        FileSort.PROGRESS_DESC -> l.sortedByDescending { if (it.size == 0L) 1.0 else it.doneBytes.toDouble() / it.size }
        FileSort.DEFAULT -> l.sortedBy { it.index }
    }
}
