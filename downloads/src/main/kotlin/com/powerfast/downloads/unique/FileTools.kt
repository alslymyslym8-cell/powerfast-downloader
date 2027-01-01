package com.powerfast.downloads.unique

import android.net.Uri
import com.powerfast.core.engine.Probe
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.unique.ArchiveRepair
import com.powerfast.core.unique.Blocks
import com.powerfast.core.unique.ChannelBlocks
import com.powerfast.core.unique.HttpRangeReader
import com.powerfast.core.unique.Mp4Clip
import com.powerfast.core.unique.RemoteZip
import com.powerfast.core.unique.ZipDelta
import com.powerfast.core.unique.ZipList
import com.powerfast.core.util.Redactor
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.HostedWork
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.downloads.storage.Publisher
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DownloadState
import com.powerfast.model.FileJob
import com.powerfast.model.FileJobKind
import com.powerfast.model.RemoteFile
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Work on parts of files (docs/UNIQUE_FEATURES.md R29, R01, R03, X08): one job at a time, in the download service, so
 * it goes on when the screen is closed. Results are published like every other download.
 */
internal class FileTools(private val rt: DownloadsRuntime) {
    private val state = MutableStateFlow<FileJob?>(null)
    val job: StateFlow<FileJob?> get() = state

    private val busy = MutableStateFlow(false)
    private val call = AtomicReference<TransportCall?>()
    @Volatile private var stopped = false
    @Volatile private var proxyChanged = false

    private val host = object : HostedWork {
        override val needsHost: StateFlow<Boolean> get() = busy
        override suspend fun onHostAttached() = Unit
        override suspend fun onHostReleased() = Unit
        override suspend fun checkpoint() = Unit
        override fun applyRateBudget(downloadBytesPerSecond: Long?) = Unit
        override suspend fun onProxy(proxy: String?) {
            // Registration calls this once; a later change stops the job, because its route is no longer the chosen one.
            if (proxyChanged) cancel()
            proxyChanged = true
        }
        override fun activeCount(): Int = if (busy.value) 1 else 0
    }

    private class Source(val task: TaskEntity, val reader: HttpRangeReader)

    private fun source(id: Long): Source {
        val t = rt.dao.get(id) ?: throw IllegalArgumentException("no such download")
        val transport: Transport = rt.unique.limited(rt.transportFor(t))
        val p = Probe(transport).probe(t.url) { call.set(it) }
        if (p.code !in 200..299) throw IOException("HTTP ${p.code}")
        if (!p.rangeSupported || p.totalSize <= 0) throw IOException("the site does not allow parts of this file")
        return Source(t, HttpRangeReader(transport, t.url, p.totalSize, p.validator) { call.set(it); if (stopped) it.cancel() })
    }

    fun cancel() {
        stopped = true
        call.get()?.cancel()
    }

    fun clear() {
        if (!busy.value) state.value = null
    }

    private fun start(id: Long, kind: FileJobKind, block: (report: (Long, Long) -> Unit) -> String) {
        if (!busy.compareAndSet(false, true)) throw IllegalStateException("another file job is running")
        stopped = false
        state.value = FileJob(id, kind)
        rt.registerWork(host)
        rt.kick()
        rt.scope.launch {
            var last = 0L
            val result = try {
                val text = block { done, total ->
                    if (stopped) throw IOException("stopped")
                    val now = System.currentTimeMillis()
                    if (now - last > 300) { last = now; state.value = FileJob(id, kind, done, total) }
                }
                rt.events.info(id, "FILE_JOB", "${kind.name}: $text")
                FileJob(id, kind, finished = true, result = text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val why = if (stopped) "stopped" else Redactor.redact(e.message ?: e.javaClass.simpleName)
                rt.events.warn(id, "FILE_JOB", "${kind.name}: $why")
                FileJob(id, kind, finished = true, error = why)
            } finally {
                call.set(null)
                busy.value = false
            }
            state.value = result
            rt.kick()
        }
    }

    private fun temp(name: String): File = File(rt.publisher.tempDir().apply { mkdirs() }, "tool-$name").also { it.delete() }

    private fun needSpace(bytes: Long) {
        val free = rt.freeSpace()
        if (free >= 0 && free < bytes + rt.settingsNow().lowSpaceThresholdBytes) throw IOException("needs ${bytes shr 20} MiB, ${free shr 20} MiB free")
    }

    private fun publish(f: File, name: String, mime: String?, t: TaskEntity, sub: String = Publisher.subOf(t.destinationLabel), policy: ConflictPolicy = ConflictPolicy.RENAME) =
        rt.publisher.publish(f, name, mime, policy, sub)

    // ---- R29 ----

    fun remoteFiles(id: Long): List<RemoteFile> {
        val s = source(id)
        return ZipList.read(s.reader).items.withIndex().filter { !it.value.isFolder }
            .map { (i, e) -> RemoteFile(i, e.name, e.size, e.packedSize, e.readable && RemoteZip.safePath(e.name) != null) }
    }

    fun fetchRemoteFiles(id: Long, indexes: Set<Int>) = start(id, FileJobKind.PICK) { report ->
        val s = source(id)
        val list = ZipList.read(s.reader)
        val picked = indexes.sorted().mapNotNull { list.items.getOrNull(it) }.filter { !it.isFolder }
        if (picked.isEmpty()) throw IOException("no file chosen")
        val total = picked.sumOf { it.size }
        needSpace(picked.maxOf { it.size })
        val base = com.powerfast.core.r1ab.FolderNames.clean(listOf(Publisher.subOf(s.task.destinationLabel), s.task.displayName.substringBeforeLast('.')).filter { it.isNotEmpty() }.joinToString("/"))
        var done = 0L
        for (e in picked) {
            val path = RemoteZip.safePath(e.name) ?: throw IOException("unsafe name in the archive: ${e.name.take(80)}")
            val f = temp("pick")
            try {
                FileOutputStream(f).use { out -> RemoteZip.extract(s.reader, list, e, out) { n -> done += n; report(done, total) } }
                val folder = path.substringBeforeLast('/', "")
                publish(f, path.substringAfterLast('/'), null, s.task, com.powerfast.core.r1ab.FolderNames.clean(if (folder.isEmpty()) base else "$base/$folder"))
            } finally {
                f.delete()
            }
        }
        "${picked.size}"
    }

    // ---- R01 ----

    private fun finished(t: TaskEntity): Uri = t.destinationRef?.takeIf { t.state == DownloadState.COMPLETED.name }?.let { Uri.parse(it) } ?: throw IllegalStateException("the download is not finished")

    private fun <T> withFile(uri: Uri, mode: String, f: (Blocks) -> T): T {
        val fd = rt.context.contentResolver.openFileDescriptor(uri, mode) ?: throw IOException("the file cannot be opened")
        return fd.use { d ->
            // One descriptor gives a read channel and a write channel; positions are always explicit.
            val read = FileInputStream(d.fileDescriptor).channel
            val write = if (mode == "r") null else FileOutputStream(d.fileDescriptor).channel
            f(object : Blocks {
                private val r = ChannelBlocks(read)
                override val size: Long get() = read.size()
                override fun read(position: Long, into: ByteArray, offset: Int, length: Int) = r.read(position, into, offset, length)
                override fun write(position: Long, from: ByteArray, offset: Int, length: Int) =
                    ChannelBlocks(write ?: throw IOException("the file is open for reading only")).write(position, from, offset, length)
            }).also { write?.force(false) }
        }
    }

    fun repair(id: Long) = start(id, FileJobKind.REPAIR) { report ->
        val s = source(id)
        // A different version on the site must never be mixed into the local file.
        val v = s.task.validator
        val now = Probe(rt.transportFor(s.task)).probe(s.task.url).validator
        if (v != null && now != null && v != now) throw IOException("the file on the site is a newer version; download it again instead")
        val r = withFile(finished(s.task), "rw") { file ->
            ArchiveRepair.repair(file, s.reader, { stopped }) { i, n -> report(i.toLong(), n.toLong()) }
        }
        if (r.stillDamaged.isNotEmpty()) throw IOException("${r.stillDamaged.size} files are damaged on the site too")
        if (r.damaged.isNotEmpty()) rt.extras.putTask(id) { it.copy(hashes = emptyMap()) }
        "${r.damaged.size}/${r.checked}/${r.fetchedBytes}"
    }

    // ---- R03, R31, X21 ----

    /** The new version built from the finished copy and the changed parts; the task then points to the new file. */
    fun update(id: Long) = start(id, FileJobKind.UPDATE) { report ->
        val s = source(id)
        val t = s.task
        val probe = Probe(rt.transportFor(t)).probe(t.url)
        needSpace(s.reader.size)
        val f = temp("update")
        try {
            val plan = withFile(finished(t), "r") { old ->
                ZipDelta.plan(old, s.reader).also { p ->
                    RandomAccessFile(f, "rw").use { raf -> ZipDelta.build(p, old, s.reader, ChannelBlocks(raf.channel), { stopped }) { report(it, p.size) } }
                }
            }
            val out = publish(f, t.displayName, t.mimeType, t, policy = rt.settingsNow().fileExistsPolicy.let { if (it == ConflictPolicy.SKIP) ConflictPolicy.RENAME else it })
            rt.mutate(id, { it.state == DownloadState.COMPLETED.name }) {
                it.copy(destinationRef = out.uri, displayName = out.name, totalBytes = plan.size, doneBytes = plan.size, validator = probe.validator, completedAt = System.currentTimeMillis())
            }
            rt.extras.putTask(id) { it.copy(hashes = emptyMap(), syncTag = UniqueRuntime.tagOf(probe.headers) ?: it.syncTag, syncSame = 0) }
            "${plan.fetched}/${plan.size}"
        } finally {
            f.delete()
        }
    }

    // ---- X08 ----

    fun videoDurationMs(id: Long): Long = Mp4Clip.durationMs(source(id).reader)

    fun clip(id: Long, startMs: Long, endMs: Long) = start(id, FileJobKind.CLIP) { report ->
        val s = source(id)
        val plan = Mp4Clip.plan(s.reader, startMs, endMs)
        needSpace(plan.size)
        val f = temp("clip")
        try {
            RandomAccessFile(f, "rw").use { raf -> Mp4Clip.write(s.reader, plan, ChannelBlocks(raf.channel), { stopped }) { report(it, plan.size) } }
            val name = s.task.displayName
            fun clock(ms: Long) = "%02d-%02d-%02d".format(java.util.Locale.ROOT, ms / 3_600_000, ms / 60_000 % 60, ms / 1000 % 60)
            publish(f, "${name.substringBeforeLast('.')} ${clock(plan.startMs)}.mp4", "video/mp4", s.task).name
        } finally {
            f.delete()
        }
    }

    /** Closes what a killed process left behind. */
    fun cleanUp() {
        rt.publisher.tempDir().listFiles { f -> f.name.startsWith("tool-") }?.forEach { it.delete() }
    }
}
