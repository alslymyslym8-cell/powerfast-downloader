package com.powerfast.mdmui

import com.powerfast.mdm.MdmFile
import com.powerfast.mdm.MdmSnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException
import java.net.URLDecoder
import java.net.URLEncoder

/** Puts files into the public download folder; set by :app (MediaStore on Android 10+, plain files before). */
interface MdmPublicFolder {
    /** Copies [source] to [relativePath] below the public folder and returns the address of the copy. Blocking. */
    @Throws(IOException::class)
    fun copy(source: File, relativePath: String): String

    /** Deletes a copy made by [copy]; no error when it is gone already. */
    fun delete(address: String)

    /** Free bytes there, or -1 when not known. */
    fun freeBytes(): Long = -1
}

/** The public copy of one finished download. [finishedAt] tells a download from the same one downloaded again. */
data class MdmExport(val finishedAt: Long, val addresses: List<String>)

/**
 * The engine writes into the app's own folder, which Android hides from other apps and deletes with the app. Each
 * finished download is therefore put into the public folder, with the folder tree it has below [root]. The engine's
 * own file is deleted afterwards, unless it is still needed: a torrent goes on seeding from it, and [keepOriginals]
 * says whether other devices may ask for it. Nothing is deleted before every file of the download is copied.
 */
class MdmExports(
    private val root: File,
    private val target: MdmPublicFolder,
    private val load: () -> String?,
    private val save: (String) -> Unit,
    private val keepOriginals: () -> Boolean = { false },
    private val now: () -> Long = System::currentTimeMillis,
    private val sleep: (Long) -> Unit = { Thread.sleep(it) },
    private val settleMs: Long = 5_000,
    private val retryMs: Long = 5 * 60_000L,
) {
    private val done = MutableStateFlow(decode(load()))

    /** By download id; the screen offers "open" for these. */
    val exported: StateFlow<Map<Long, MdmExport>> = done

    private val failedState = MutableStateFlow<Set<Long>>(emptySet())

    /** Downloads that could not be copied the last time; tried again later. */
    val failed: StateFlow<Set<Long>> = failedState

    private val busyState = MutableStateFlow(false)

    /** True while files are copied: the app must be kept running. */
    val busy: StateFlow<Boolean> = busyState

    private val jobs = Channel<MdmSnapshot>(Channel.CONFLATED)
    private val notBefore = HashMap<Pair<Long, Long>, Long>()
    private val gone = HashSet<Pair<Long, Long>>()

    /** Runs the copies one after the other on [scope] (a blocking dispatcher). */
    fun start(scope: CoroutineScope) {
        scope.launch { for (s in jobs) runCatching { work(s) } }
    }

    /** A list just read. */
    fun onList(s: MdmSnapshot) {
        if (s.files.isNotEmpty()) jobs.trySend(s)
    }

    /** Copies what is due in [s]. Blocking; one caller at a time. */
    internal fun work(s: MdmSnapshot) {
        val time = now()
        val due = s.files.filter { (id, f) ->
            val key = id to f.finishedAt
            done.value[id]?.finishedAt != f.finishedAt && key !in gone && time >= (notBefore[key] ?: 0)
        }
        if (due.isEmpty()) return
        busyState.value = true // also during the wait: the engine is idle now and nothing else keeps the app running
        try {
            // Given a moment: the engine may still rename the file or write a subtitle beside it.
            sleep(settleMs)
            for ((id, f) in due) export(id, f, s)
        } finally {
            busyState.value = false
        }
    }

    private fun export(id: Long, f: MdmFile, s: MdmSnapshot) {
        val key = id to f.finishedAt
        val files = try {
            filesOf(f, s.files.filterKeys { it != id }.values.map { it.path })
        } catch (e: IOException) {
            emptyList()
        }
        if (files.isEmpty()) {
            gone += key // moved or deleted by the user, or not a place of ours
            return
        }
        val copies = ArrayList<String>()
        try {
            val free = target.freeBytes()
            val need = files.sumOf { it.length() }
            if (free in 0 until need + SPARE) throw IOException("not enough free space")
            for (file in files) copies += target.copy(file, file.relativeTo(root.canonicalFile).invariantSeparatorsPath)
        } catch (e: Exception) {
            copies.forEach { c -> runCatching { target.delete(c) } }
            notBefore[key] = now() + retryMs
            failedState.update { it + id }
            return
        }
        // Noted before the originals go: a process that ends here leaves a file too many, never one too few.
        put { it + (id to MdmExport(f.finishedAt, copies)) }
        failedState.update { it - id }
        if (f.kind != "torrent" && !keepOriginals()) {
            files.forEach { it.delete() }
            emptyFoldersUp(files.first().parentFile)
        }
    }

    /** The files of a download: its file (with a video's subtitles beside it), or all files of its folder. */
    private fun filesOf(f: MdmFile, others: List<String>): List<File> {
        val base = root.canonicalFile
        val at = File(f.path).canonicalFile
        if (!at.path.startsWith(base.path + File.separator)) return emptyList()
        if (at.isDirectory) {
            // A folder that other downloads share is not this download's own.
            if (others.any { File(it).canonicalFile.path.let { p -> p == at.path || p.startsWith(at.path + File.separator) } }) return emptyList()
            return at.walkTopDown().filter { it.isFile && it.canonicalFile.path.startsWith(at.path + File.separator) }.sortedBy { it.path }.toList()
        }
        if (!at.isFile) return emptyList()
        if (f.kind != "video") return listOf(at)
        val beside = at.parentFile?.listFiles().orEmpty().filter { b ->
            b.isFile && b != at && b.name.startsWith(at.nameWithoutExtension + ".") && b.extension.lowercase() in SUBTITLES
        }
        return listOf(at) + beside.sortedBy { it.name }
    }

    private fun emptyFoldersUp(from: File?) {
        val base = root.canonicalFile
        var d = from?.canonicalFile
        while (d != null && d != base && d.path.startsWith(base.path + File.separator) && d.list()?.isEmpty() == true) {
            if (!d.delete()) return
            d = d.parentFile
        }
    }

    /** The downloads left the list. [deleteFiles]: with their public copies. */
    fun forget(ids: Collection<Long>, deleteFiles: Boolean) {
        val old = done.value.filterKeys { it in ids }
        if (deleteFiles) old.values.flatMap { it.addresses }.forEach { a -> runCatching { target.delete(a) } }
        if (old.isNotEmpty()) put { it - ids.toSet() }
        failedState.update { it - ids.toSet() }
    }

    @Synchronized
    private fun put(change: (Map<Long, MdmExport>) -> Map<Long, MdmExport>) {
        val next = change(done.value)
        done.value = next
        save(encode(next))
    }

    companion object {
        private const val SPARE = 32L shl 20
        private val SUBTITLES = setOf("srt", "vtt", "ass", "ssa", "sub", "ttml", "lrc")

        /** One line per download: its id, when it finished, and the addresses, percent-encoded. */
        fun encode(m: Map<Long, MdmExport>): String = m.entries.joinToString("\n") { (id, e) ->
            (listOf(id.toString(), e.finishedAt.toString()) + e.addresses.map { URLEncoder.encode(it, "UTF-8") }).joinToString(" ")
        }

        fun decode(text: String?): Map<Long, MdmExport> = text.orEmpty().lines().mapNotNull { line ->
            val p = line.split(' ')
            val id = p[0].toLongOrNull() ?: return@mapNotNull null
            val at = p.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
            id to MdmExport(at, p.drop(2).mapNotNull { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrNull() })
        }.toMap()
    }
}
