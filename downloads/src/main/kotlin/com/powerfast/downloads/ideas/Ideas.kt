package com.powerfast.downloads.ideas

import android.content.Context
import android.net.Uri
import com.powerfast.core.engine.Probe
import com.powerfast.core.ideas.DocDiff
import com.powerfast.core.ideas.FamilyBrake
import com.powerfast.core.ideas.GhostRule
import com.powerfast.core.ideas.GrowingFile
import com.powerfast.core.ideas.SpeedHistory
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.unique.HttpRangeReader
import com.powerfast.core.unique.RangeReader
import com.powerfast.core.util.Json
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.downloads.engine.TaskRunner
import com.powerfast.downloads.storage.Publisher
import com.powerfast.downloads.unique.UniqueRuntime
import com.powerfast.model.DownloadState
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.time.LocalTime
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** A file on a site, readable at any place. [stop] ends a running request. */
class Far internal constructor(val url: String, val name: String, private val inner: HttpRangeReader, private val call: AtomicReference<TransportCall?>) : RangeReader {
    @Volatile var stopped = false
        private set
    override val size: Long get() = inner.size
    override fun open(from: Long, length: Long): java.io.InputStream { if (stopped) throw IOException("stopped"); return inner.open(from, length) }
    fun stop() { stopped = true; call.get()?.cancel() }
}

/** What the original ideas (docs/ORIGINAL_IDEAS.md) need from the download service. The rules are pure code in :core `ideas`. */
class Ideas internal constructor(private val rt: DownloadsRuntime) {
    private val prefs = rt.context.getSharedPreferences("pf_ideas", Context.MODE_PRIVATE)

    // ---- 12: family brake ----

    /** Works at once, also for a small file that starts right after the press. */
    val brake = FamilyBrake(System::currentTimeMillis, onChange = { rt.unique.applyGlobalLimit() })

    // ---- 4: what this phone's line can do at each hour ----

    val speeds = SpeedHistory().apply { load(prefs.getString("speeds", null)) }
    private var sum = 0L
    private var n = 0
    private var ticks = 0L

    /** Once a second. */
    internal fun tick() {
        ticks++
        val v = rt.live.totalSpeed()
        // A limit of the user says nothing about the line.
        if (v > 0 && rt.globalLimiter.bytesPerSecond == 0L) { sum += v; n++ }
        if (n >= 180) { speeds.measured(LocalTime.now().hour, sum / n); sum = 0; n = 0; save() }
        if (ticks % 600 == 60L && rt.network.state.connected) { speeds.network(LocalTime.now().hour, rt.network.state.unmetered); save() }
    }

    private fun save() = prefs.edit().putString("speeds", speeds.toJson()).apply()
    fun onWifi(): Boolean = rt.network.state.unmetered

    // ---- 2, 3, 6, 7, 8: a look into a file without downloading it ----

    /** The file behind a link, with the user's proxy and speed limits. */
    @Throws(IOException::class)
    fun far(url: String): Far = far(url, rt.unique.limited(rt.plainTransport(null)).let { com.powerfast.core.transport.DecoratingTransport(it, mapOf("User-Agent" to DownloadsRuntime.DEFAULT_USER_AGENT), emptyList()) }, null)

    @Throws(IOException::class)
    fun far(id: Long): Far { val t = task(id); return far(t.url, rt.unique.limited(rt.transportFor(t)), t.displayName) }

    private fun far(url: String, transport: Transport, name: String?): Far {
        val call = AtomicReference<TransportCall?>()
        val p = Probe(transport).probe(url) { call.set(it) }
        if (p.code !in 200..299) throw IOException("HTTP ${p.code}")
        if (!p.rangeSupported || p.totalSize <= 0) throw IOException("no parts")
        val title = name ?: runCatching { java.net.URLDecoder.decode(url.substringBefore('#').substringBefore('?').substringAfterLast('/'), "UTF-8") }.getOrNull().orEmpty().ifBlank { "file" }
        return Far(url, title, HttpRangeReader(transport, url, p.totalSize, p.validator) { call.set(it) }, call)
    }

    private fun task(id: Long): TaskEntity = rt.dao.get(id) ?: throw IllegalArgumentException("no such download")

    // ---- 5: a file that is still coming in ----

    class Growing internal constructor(val name: String, val file: GrowingFile, private val channel: java.nio.channels.FileChannel) : AutoCloseable {
        override fun close() = channel.close()
    }

    /** [id] as a file others can already read. Close it when nobody reads any more. */
    @Throws(IOException::class)
    fun growing(id: Long): Growing {
        val t = task(id)
        val size = t.totalBytes?.takeIf { it > 0 } ?: throw IOException("the size of the file is unknown")
        if (t.state == DownloadState.COMPLETED.name) throw IllegalStateException("finished")
        val f = rt.publisher.tempFile(t.publicId)
        if (!f.exists()) throw IOException("nothing has arrived yet")
        // The open channel stays readable after the finished file was moved away.
        val c = RandomAccessFile(f, "r").channel
        return Growing(t.displayName, GrowingFile(
            size,
            stored = {
                val now = rt.dao.get(id)
                when {
                    now == null || now.validator != t.validator && t.validator != null -> emptyList()
                    now.dataComplete || now.state == DownloadState.COMPLETED.name -> listOf(0L to size)
                    // Only what is safely written and counted; the last block may still be on its way to the disk.
                    else -> rt.dao.segments(id).filter { it.committedOffset > it.startOffset }.map { it.startOffset to it.committedOffset }
                }
            },
            read = { at, b, off, len -> c.read(ByteBuffer.wrap(b, off, len), at) },
            alive = {
                val now = rt.dao.get(id)
                now != null && now.state != DownloadState.FAILED.name && now.state != DownloadState.CANCELLED.name && (t.validator == null || now.validator == null || now.validator == t.validator)
            },
        ), c)
    }

    // ---- 1: ghost files ----

    data class Ghost(val id: Long, val sha256: String, val size: Long, val at: Long)

    private val ghostList = MutableStateFlow(readGhosts())
    val ghosts: StateFlow<Map<Long, Ghost>> get() = ghostList

    private fun readGhosts(): Map<Long, Ghost> = runCatching {
        (Json.parse(prefs.getString("ghosts", "[]")!!) as List<*>).filterIsInstance<Map<*, *>>().map { m ->
            fun n(k: String) = (m[k] as Number).toLong()
            Ghost(n("id"), m["sha"].toString(), n("size"), n("at"))
        }.associateBy { it.id }
    }.getOrDefault(emptyMap())

    /** Written before the file is touched, so a crash in between leaves a file and never a loss. */
    @Synchronized
    private fun setGhosts(l: Map<Long, Ghost>) {
        prefs.edit().putString("ghosts", Json.stringify(l.values.map { mapOf("id" to it.id, "sha" to it.sha256, "size" to it.size, "at" to it.at) })).commit()
        ghostList.value = l
    }

    /** Only for tests: their web server is on the phone itself, and such links are refused otherwise. */
    @Volatile var allowLocalLinks = false
    private fun judged(url: String) = if (allowLocalLinks) url.replace("//127.0.0.1", "//test.example") else url

    fun isGhost(id: Long): Boolean = id in ghostList.value

    /**
     * Lets the file of a finished download go and keeps its name. The site must still serve the same file: size, mark
     * of the version and samples from its start, middle and end are compared with the copy here. Returns why not, or null.
     */
    @Throws(IOException::class)
    fun letGo(id: Long, sha256: String): GhostRule.No? {
        val t = task(id)
        val ref = t.destinationRef
        val finished = t.state == DownloadState.COMPLETED.name && ref != null
        val size = if (finished) rt.context.contentResolver.openFileDescriptor(Uri.parse(ref), "r")?.use { it.statSize } ?: 0 else 0
        // What can be refused without asking the site is refused first.
        GhostRule.refusal(finished, judged(t.url), size, sha256, t.secretHeaders != null || rt.memorySecrets.containsKey(id), null, 200, size, null, false)?.let { return it }
        val transport = rt.transportFor(t)
        val p = Probe(transport).probe(t.url)
        val page = TaskRunner.isHtml(p.contentType) && TaskRunner.expectsBinary(t.displayName, t.mimeType)
        val tag = rt.extras.task(id).syncTag ?: t.validator
        GhostRule.refusal(true, judged(t.url), size, sha256, false, tag, p.code, p.totalSize, UniqueRuntime.tagOf(p.headers), page)?.let { return it }
        if (!p.rangeSupported) return GhostRule.No.LINK_DEAD
        val far = HttpRangeReader(transport, t.url, size, p.validator)
        rt.context.contentResolver.openFileDescriptor(Uri.parse(ref), "r")!!.use { fd ->
            val c = FileInputStream(fd.fileDescriptor).channel
            val part = minOf(SAMPLE.toLong(), size).toInt()
            for (at in listOf(0L, (size - part) / 2, size - part).distinct()) {
                val b = ByteBuffer.allocate(part)
                while (b.hasRemaining()) if (c.read(b, at + b.position()) < 0) return GhostRule.No.FILE_CHANGED
                if (!b.array().contentEquals(far.read(at, part))) return GhostRule.No.FILE_CHANGED
            }
        }
        setGhosts(ghostList.value + (id to Ghost(id, sha256, size, System.currentTimeMillis())))
        rt.publisher.deletePublished(ref, t.displayName, Publisher.subOf(t.destinationLabel))
        if (com.powerfast.downloads.r1ac.StorageRouter.exists(rt.context, ref!!)) { setGhosts(ghostList.value - id); throw IOException("the file could not be removed") }
        rt.events.info(id, "GHOST", "$size")
        return null
    }

    /** Downloads the file of a ghost again. It counts as back only when its fingerprint is the old one. */
    suspend fun bringBack(id: Long) {
        val g = ghostList.value[id] ?: return
        val t = task(id)
        if (t.state != DownloadState.COMPLETED.name) { when (t.state) { DownloadState.FAILED.name -> rt.api.retry(id); DownloadState.PAUSED.name -> rt.api.resume(id) }; return }
        synchronized(rt.dbLock) { rt.dao.get(id)?.let { rt.dao.update(it.copy(expectedHash = "sha256:${g.sha256}")) } }
        rt.api.redownload(id)
        rt.events.info(id, "GHOST_BACK", null)
    }

    /** Called when a download finished: a ghost with a file is no ghost any more. */
    fun settled(id: Long) { if (isGhost(id)) setGhosts(ghostList.value - id) }
    internal fun pruneGhosts(live: Set<Long>) { if (ghostList.value.keys.any { it !in live }) setGhosts(ghostList.value.filterKeys { it in live }) }

    // ---- 13: what changed ----

    private val oldDir = File(rt.context.filesDir, "ideas-old")

    /** Before a document is downloaded again, its present copy is kept aside for the comparison. */
    internal fun keepOld(t: TaskEntity) {
        if (t.state != DownloadState.COMPLETED.name || isGhost(t.id) || !DocDiff.readable(t.displayName) || (t.totalBytes ?: 0) > MAX_DOCUMENT) return
        runCatching {
            oldDir.mkdirs()
            val to = File(oldDir, "${t.id}.part")
            rt.context.contentResolver.openInputStream(Uri.parse(t.destinationRef ?: return))?.use { i -> to.outputStream().use { i.copyTo(it) } } ?: return
            to.renameTo(File(oldDir, "${t.id}"))
        }
    }

    fun oldCopy(id: Long): File? = File(oldDir, "$id").takeIf { it.exists() }
    fun forgetOld(id: Long) { File(oldDir, "$id").delete() }
    internal fun pruneOld(live: Set<Long>) { oldDir.listFiles()?.forEach { f -> if (f.name.toLongOrNull() !in live) f.delete() } }

    private companion object {
        const val SAMPLE = 64 * 1024
        const val MAX_DOCUMENT = 60L shl 20
    }
}
