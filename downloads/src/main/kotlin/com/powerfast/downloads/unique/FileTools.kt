package com.powerfast.downloads.unique

import android.net.Uri
import com.powerfast.core.engine.Probe
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.unique.ArchiveRepair
import com.powerfast.core.unique.Blocks
import com.powerfast.core.unique.ChannelBlocks
import com.powerfast.core.unique.DeepZoom
import com.powerfast.core.unique.ForwardReader
import com.powerfast.core.unique.HttpRangeReader
import com.powerfast.core.unique.Mp4Clip
import com.powerfast.core.unique.PngWriter
import com.powerfast.core.unique.RemoteZip
import com.powerfast.core.unique.TarStream
import com.powerfast.core.unique.TimeProof
import com.powerfast.core.unique.ZipDelta
import com.powerfast.core.unique.ZipList
import com.powerfast.core.unique.Zsync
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
import com.powerfast.model.TimeProofState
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
        // Many small files next to each other come with one request.
        val reader = if (picked.size > 3) ForwardReader(s.reader) else s.reader
        for (e in picked.sortedBy { it.headerAt }) {
            val path = RemoteZip.safePath(e.name) ?: throw IOException("unsafe name in the archive: ${e.name.take(80)}")
            val f = temp("pick")
            try {
                FileOutputStream(f).use { out -> RemoteZip.extract(reader, list, e, out) { n -> done += n; report(done, total) } }
                val folder = path.substringBeforeLast('/', "")
                publish(f, path.substringAfterLast('/'), null, s.task, com.powerfast.core.r1ab.FolderNames.clean(if (folder.isEmpty()) base else "$base/$folder"))
            } finally {
                f.delete()
            }
        }
        "${picked.size}"
    }

    // ---- X17 ----

    fun unpack(id: Long) = start(id, FileJobKind.UNPACK) { report ->
        val s = source(id)
        val reader = ForwardReader(s.reader)
        val name = s.task.displayName
        val lower = name.lowercase()
        val base = listOf(Publisher.subOf(s.task.destinationLabel), name.replace(Regex("\\.(?:tar\\.gz|tgz|tar|zip|\\w{2,5})$", RegexOption.IGNORE_CASE), "")).filter { it.isNotEmpty() }.joinToString("/")
        var files = 0
        fun save(entry: String, size: Long, write: (FileOutputStream) -> Unit) {
            val path = RemoteZip.safePath(entry) ?: throw IOException("unsafe name in the archive: ${entry.take(80)}")
            needSpace(size)
            val f = temp("unpack")
            try {
                FileOutputStream(f).use(write)
                val folder = path.substringBeforeLast('/', "")
                publish(f, path.substringAfterLast('/'), null, s.task, com.powerfast.core.r1ab.FolderNames.clean(if (folder.isEmpty()) base else "$base/$folder"))
                files++
            } finally {
                f.delete()
            }
        }
        reader.use {
            if (TAR_ENDS.any { lower.endsWith(it) }) {
                var seen = 0L
                val counted = object : java.io.FilterInputStream(reader.open(0, reader.size)) {
                    override fun read(b: ByteArray, off: Int, len: Int): Int = super.read(b, off, len).also { if (it > 0) { seen += it; report(seen, reader.size) } }
                }
                val tar = TarStream(if (lower.endsWith("gz")) java.util.zip.GZIPInputStream(counted, 64 * 1024) else java.io.BufferedInputStream(counted, 64 * 1024))
                while (true) {
                    val e = tar.next() ?: break
                    if (e.isFile) save(e.name, e.size) { out -> tar.copyTo(out) }
                }
            } else {
                val list = ZipList.read(reader)
                val all = list.items.filter { !it.isFolder }.sortedBy { it.headerAt }
                all.firstOrNull { !it.readable }?.let { throw IOException("${it.name} is encrypted or packed in an unsupported way") }
                val total = all.sumOf { it.size }
                var done = 0L
                for (e in all) save(e.name, e.size) { out -> RemoteZip.extract(reader, list, e, out) { n -> done += n; report(done, total) } }
            }
        }
        if (files == 0) throw IOException("the archive is empty")
        "$files"
    }

    // ---- R23 ----

    fun join(url: String) = start(0, FileJobKind.JOIN) { report ->
        val transport = rt.unique.limited(rt.plainTransport(null))
        val d = DeepZoom.parse(url, rt.unique.fetchText(transport, url, "the site", 1 shl 20))
        val strip = d.width.toLong() * d.rowHeight * 3
        if (strip > Runtime.getRuntime().maxMemory() / 3) throw IOException("the picture is too wide for this phone")
        val f = temp("join")
        try {
            val total = d.cols.toLong() * d.rows
            var done = 0L
            java.io.BufferedOutputStream(FileOutputStream(f), 1 shl 16).use { out ->
                val png = PngWriter(out, d.width, d.height)
                val lineBytes = d.width * 3
                for (r in 0 until d.rows) {
                    val top = r * d.rowHeight
                    val lines = minOf(d.rowHeight, d.height - top)
                    val rgb = ByteArray(lineBytes * lines)
                    for (t in d.row(r)) {
                        val b = tile(transport, t.url)
                        try {
                            val w = minOf(b.width, t.width)
                            val px = IntArray(w)
                            for (y in maxOf(t.y, top) until minOf(t.y + minOf(b.height, t.height), top + lines)) {
                                b.getPixels(px, 0, w, 0, y - t.y, w, 1)
                                var o = (y - top) * lineBytes + t.x * 3
                                for (c in px) { rgb[o++] = (c shr 16).toByte(); rgb[o++] = (c shr 8).toByte(); rgb[o++] = c.toByte() }
                            }
                        } finally {
                            b.recycle()
                        }
                        report(++done, total)
                    }
                    for (y in 0 until lines) png.line(rgb, y * lineBytes)
                }
            }
            val name = url.substringBefore('?').removeSuffix("/info.json").removeSuffix("/ImageProperties.xml").removeSuffix(".dzi").substringAfterLast('/').ifEmpty { "picture" }
            rt.publisher.publish(f, com.powerfast.core.util.FileNames.sanitize("$name.png"), "image/png", ConflictPolicy.RENAME).name
        } finally {
            f.delete()
        }
    }

    private fun tile(t: Transport, url: String): android.graphics.Bitmap {
        var last: IOException? = null
        repeat(3) { n ->
            if (stopped) throw IOException("stopped")
            try {
                val c = t.newCall(com.powerfast.core.transport.TransportRequest(url, headers = mapOf("User-Agent" to DownloadsRuntime.DEFAULT_USER_AGENT)))
                call.set(c)
                return c.execute().use { r ->
                    if (r.code !in 200..299) throw IOException("HTTP ${r.code} for a piece of the picture")
                    android.graphics.BitmapFactory.decodeStream(r.body) ?: throw IOException("a piece of the picture cannot be read")
                }
            } catch (e: IOException) {
                last = e
                Thread.sleep(1_000L * (n + 1))
            }
        }
        throw last!!
    }

    // ---- R12 ----

    fun timeProof(id: Long, create: Boolean): TimeProofState? {
        val t = rt.dao.get(id) ?: return null
        val saved = rt.extras.task(id).timeProof?.let { runCatching { TimeProof.parse(java.util.Base64.getDecoder().decode(it)) }.getOrNull() }
        if (!create) return saved?.let { TimeProofState(it.blocks(), it.waiting().size) }
        val transport = rt.plainTransport(null)
        fun ask(url: String, post: ByteArray?): ByteArray? = runCatching {
            transport.newCall(com.powerfast.core.transport.TransportRequest(url, headers = mapOf("Accept" to "application/vnd.opentimestamps.v1", "User-Agent" to DownloadsRuntime.DEFAULT_USER_AGENT), post = post)).execute().use { r ->
                if (r.code !in 200..299) return@use null
                val b = ByteArray(10_000)
                var n = 0
                while (n < b.size) { val k = r.body.read(b, n, b.size - n); if (k < 0) break; n += k }
                b.copyOf(n)
            }
        }.getOrNull()
        val hash = withFile(finished(t), "r") { com.powerfast.core.unique.AppDelta.hash(it, "SHA-256") }.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        // A proof of an older version of the file is replaced.
        val proof = if (saved != null && saved.sha256.contentEquals(hash)) {
            saved.also { p -> for (w in p.waiting()) ask(w.url, null)?.let { a -> runCatching { p.upgrade(w, a) } } }
        } else {
            val salt = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
            val c = TimeProof.commitment(hash, salt)
            TimeProof.create(hash, salt, TimeProof.SERVERS.mapNotNull { ask("$it/digest", c) })
        }
        val bytes = proof.toBytes()
        rt.extras.putTask(id) { it.copy(timeProof = java.util.Base64.getEncoder().encodeToString(bytes)) }
        val f = temp("proof")
        try {
            f.writeBytes(bytes)
            publish(f, "${t.displayName}.ots", "application/vnd.opentimestamps.ots", t, policy = ConflictPolicy.OVERWRITE)
        } finally {
            f.delete()
        }
        return TimeProofState(proof.blocks(), proof.waiting().size)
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
                val zsync = runCatching { ZipDelta.plan(old, s.reader) }.getOrNull().let { zip ->
                    if (zip != null && zip.reused > 0) null else zsyncOf(t)?.takeIf { it.size == s.reader.size }
                }
                RandomAccessFile(f, "rw").use { raf ->
                    val out = ChannelBlocks(raf.channel)
                    if (zsync != null) {
                        zsync.plan(old) { stopped }.also { p ->
                            ZipDelta.copy(p, old, s.reader, out, { stopped }) { report(it, p.size) }
                            if (zsync.sha1 != null && com.powerfast.core.unique.AppDelta.hash(out, "SHA-1") != zsync.sha1) throw IOException("the rebuilt file failed its check")
                        }
                    } else {
                        ZipDelta.plan(old, s.reader).also { p -> ZipDelta.build(p, old, s.reader, out, { stopped }) { report(it, p.size) } }
                    }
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

    /** R31: the block list some sites publish beside a large file. */
    private fun zsyncOf(t: TaskEntity): Zsync? = runCatching {
        rt.transportFor(t).newCall(com.powerfast.core.transport.TransportRequest(t.url.substringBefore('#').substringBefore('?') + ".zsync")).execute().use { r ->
            if (r.code !in 200..299) return null
            val o = java.io.ByteArrayOutputStream()
            val b = ByteArray(64 * 1024)
            while (true) { val n = r.body.read(b); if (n < 0) break; o.write(b, 0, n); if (o.size() > 64 shl 20) return null }
            Zsync.parse(o.toByteArray())
        }
    }.getOrNull()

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

    private companion object {
        val TAR_ENDS = listOf(".tar", ".tar.gz", ".tgz")
    }

    /** Closes what a killed process left behind. */
    fun cleanUp() {
        rt.publisher.tempDir().listFiles { f -> f.name.startsWith("tool-") }?.forEach { it.delete() }
    }
}
