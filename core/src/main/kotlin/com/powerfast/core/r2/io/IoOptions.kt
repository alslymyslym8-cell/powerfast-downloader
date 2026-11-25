package com.powerfast.core.r2.io

import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

/**
 * R2a engine tuning: A-0076 connection timeout, A-0077 I/O timeout, A-0079 time limit, A-0080 write buffer,
 * A-0081 disk cache, A-0083 socket receive buffer. [normalized] clamps instead of failing.
 */
data class IoOptions(
    val connectTimeoutMs: Long = 15_000,
    val ioTimeoutMs: Long = 30_000,
    /** A-0079: stop the download after this long; 0 = no limit. */
    val timeLimitMs: Long = 0,
    val writeBufferBytes: Int = 64 * 1024,
    /** A-0081: bytes held in memory before they are written; 0 = write through. */
    val diskCacheBytes: Long = 0,
    /** A-0083: SO_RCVBUF; 0 = system default. */
    val socketReceiveBufferBytes: Int = 0,
    val allocation: AllocationMode = AllocationMode.SPARSE,
    /** A-0082: memory-mapped writes (only on app-private storage; never on SAF or FUSE paths). */
    val memoryMapped: Boolean = false,
) {
    fun normalized(): IoOptions = copy(
        connectTimeoutMs = connectTimeoutMs.coerceIn(1_000, 600_000),
        ioTimeoutMs = ioTimeoutMs.coerceIn(1_000, 600_000),
        timeLimitMs = timeLimitMs.coerceAtLeast(0),
        writeBufferBytes = writeBufferBytes.coerceIn(4 * 1024, 4 * 1024 * 1024),
        diskCacheBytes = diskCacheBytes.coerceIn(0, 64L shl 20),
        socketReceiveBufferBytes = socketReceiveBufferBytes.coerceIn(0, 16 * 1024 * 1024),
    )
}

/** A-0079: a download may run for a limited time; the time counted is active transfer time, not waiting. */
class TimeLimit(private val limitMs: Long) {
    private var activeMs = 0L
    private var runningSince: Long? = null

    fun start(nowMs: Long) {
        if (runningSince == null) runningSince = nowMs
    }

    fun stop(nowMs: Long) {
        runningSince?.let { activeMs += (nowMs - it).coerceAtLeast(0) }
        runningSince = null
    }

    fun elapsedMs(nowMs: Long): Long = activeMs + (runningSince?.let { (nowMs - it).coerceAtLeast(0) } ?: 0)

    fun expired(nowMs: Long): Boolean = limitMs > 0 && elapsedMs(nowMs) >= limitMs

    fun remainingMs(nowMs: Long): Long? = if (limitMs <= 0) null else (limitMs - elapsedMs(nowMs)).coerceAtLeast(0)
}

/** A-0086 file allocation modes (aria2 names in brackets). */
enum class AllocationMode {
    /** [none] the file grows as bytes arrive. */
    NONE,
    /** [trunc] set the length at once; the file system keeps it sparse (A-0087). */
    SPARSE,
    /** [prealloc] write zeros over the whole file: slow, but the space is really reserved. */
    PREALLOCATE,
    /** [falloc] ask the file system to reserve blocks; falls back to SPARSE where that is impossible on the JVM. */
    FALLOCATE,
}

object FileAllocator {
    data class Result(val mode: AllocationMode, val length: Long, val note: String? = null)

    /**
     * Prepares [file] for [size] bytes. Existing bytes below [keepBytes] are never overwritten (resume).
     * [shouldStop] lets a pause leave PREALLOCATE early; the file then keeps its sparse length.
     */
    @Throws(IOException::class)
    fun allocate(file: File, size: Long, mode: AllocationMode, keepBytes: Long = 0, shouldStop: () -> Boolean = { false }): Result {
        require(size >= 0) { "size must not be negative" }
        val parent = file.absoluteFile.parentFile
        if (parent != null && !parent.isDirectory) throw DiskException(DiskError.MISSING_FOLDER, "folder is missing: ${parent.name}")
        RandomAccessFile(file, "rw").use { raf ->
            when (mode) {
                AllocationMode.NONE -> return Result(mode, raf.length())
                AllocationMode.SPARSE -> {
                    if (raf.length() != size) raf.setLength(size)
                    return Result(mode, size)
                }
                AllocationMode.FALLOCATE -> {
                    // The JVM has no posix_fallocate; the length is set and the caller is told it is sparse.
                    if (raf.length() != size) raf.setLength(size)
                    return Result(AllocationMode.SPARSE, size, "fallocate is not available here; sparse length set")
                }
                AllocationMode.PREALLOCATE -> {
                    if (raf.length() < size) raf.setLength(size)
                    val zeros = ByteBuffer.allocate(1 shl 20)
                    val ch = raf.channel
                    var pos = keepBytes.coerceIn(0, size)
                    while (pos < size) {
                        if (shouldStop()) return Result(AllocationMode.SPARSE, size, "pre-allocation stopped at $pos")
                        zeros.clear()
                        zeros.limit(minOf(zeros.capacity().toLong(), size - pos).toInt())
                        while (zeros.hasRemaining()) pos += ch.write(zeros, pos)
                    }
                    ch.force(false)
                    return Result(mode, size)
                }
            }
        }
    }
}

/** A-0092 disk-error safety: storage failures are told apart so the task pauses or fails with the right reason. */
enum class DiskError { NO_SPACE, MISSING_FOLDER, READ_ONLY, PERMISSION, QUOTA, IO }

class DiskException(val kind: DiskError, message: String) : IOException(message)

object DiskErrors {
    fun classify(e: Throwable): DiskError {
        if (e is DiskException) return e.kind
        val m = (e.message ?: "").lowercase()
        return when {
            "enospc" in m || "no space left" in m || "not enough space" in m -> DiskError.NO_SPACE
            "edquot" in m || "quota" in m -> DiskError.QUOTA
            "erofs" in m || "read-only file system" in m -> DiskError.READ_ONLY
            "eacces" in m || "eperm" in m || "permission denied" in m || e is SecurityException -> DiskError.PERMISSION
            "enoent" in m || "no such file or directory" in m || e is java.io.FileNotFoundException || e is java.nio.file.NoSuchFileException -> DiskError.MISSING_FOLDER
            else -> DiskError.IO
        }
    }

    enum class Action { PAUSE_LOW_SPACE, RECREATE_FOLDER_AND_RETRY, ASK_NEW_FOLDER, FAIL }

    /** What the task does: full disk pauses (resumes when space returns); a missing folder is re-created once. */
    fun action(kind: DiskError, folderRecreateTried: Boolean): Action = when (kind) {
        DiskError.NO_SPACE, DiskError.QUOTA -> Action.PAUSE_LOW_SPACE
        DiskError.MISSING_FOLDER -> if (folderRecreateTried) Action.ASK_NEW_FOLDER else Action.RECREATE_FOLDER_AND_RETRY
        DiskError.READ_ONLY, DiskError.PERMISSION -> Action.ASK_NEW_FOLDER
        DiskError.IO -> Action.FAIL
    }
}

/**
 * A-0081 disk cache: positional writes are collected in memory and written in offset order when the cache
 * is full or on [flush]. The engine must call [flush] before every checkpoint, so a journal offset never
 * points past bytes that are only in memory (ADR-004).
 */
class WriteCache(private val capacityBytes: Long, private val sink: (offset: Long, data: ByteArray, length: Int) -> Unit) {
    private class Chunk(val offset: Long, val data: ByteArray)

    private val chunks = ArrayList<Chunk>()
    private var held = 0L

    val heldBytes: Long get() = synchronized(this) { held }

    fun write(offset: Long, src: ByteArray, off: Int, len: Int) {
        if (len <= 0) return
        if (capacityBytes <= 0) {
            sink(offset, if (off == 0) src else src.copyOfRange(off, off + len), len)
            return
        }
        synchronized(this) {
            chunks += Chunk(offset, src.copyOfRange(off, off + len))
            held += len
            if (held >= capacityBytes) flushLocked()
        }
    }

    fun flush() = synchronized(this) { flushLocked() }

    private fun flushLocked() {
        if (chunks.isEmpty()) return
        chunks.sortBy { it.offset }
        // Adjacent chunks are joined so the sink sees few large writes.
        var i = 0
        while (i < chunks.size) {
            var j = i
            var total = chunks[i].data.size.toLong()
            while (j + 1 < chunks.size && chunks[j + 1].offset == chunks[j].offset + chunks[j].data.size && total + chunks[j + 1].data.size <= MAX_JOIN) {
                j++
                total += chunks[j].data.size
            }
            if (j == i) {
                sink(chunks[i].offset, chunks[i].data, chunks[i].data.size)
            } else {
                val joined = ByteArray(total.toInt())
                var p = 0
                for (k in i..j) {
                    System.arraycopy(chunks[k].data, 0, joined, p, chunks[k].data.size)
                    p += chunks[k].data.size
                }
                sink(chunks[i].offset, joined, joined.size)
            }
            i = j + 1
        }
        chunks.clear()
        held = 0
    }

    private companion object {
        const val MAX_JOIN = 8L shl 20
    }
}

/**
 * A-0082 memory-mapped file I/O: writes go through mapped windows of [windowBytes]; [force] syncs every
 * mapped window (the checkpoint's durability point). For app-private files only.
 */
class MappedFileWriter(file: File, private val size: Long, private val windowBytes: Int = 16 shl 20) : AutoCloseable {
    private val raf = RandomAccessFile(file, "rw")
    private val channel: FileChannel = raf.channel
    private val windows = HashMap<Long, java.nio.MappedByteBuffer>()

    init {
        require(size > 0 && windowBytes > 0)
        if (raf.length() < size) raf.setLength(size)
    }

    @Synchronized
    fun write(offset: Long, src: ByteArray, off: Int, len: Int) {
        require(offset >= 0 && offset + len <= size) { "write outside the file" }
        var done = 0
        while (done < len) {
            val pos = offset + done
            val w = pos / windowBytes
            val inWindow = (pos % windowBytes).toInt()
            val buf = windows.getOrPut(w) {
                val start = w * windowBytes
                channel.map(FileChannel.MapMode.READ_WRITE, start, minOf(windowBytes.toLong(), size - start))
            }
            val n = minOf(len - done, buf.capacity() - inWindow)
            val dup = buf.duplicate()
            dup.position(inWindow)
            dup.put(src, off + done, n)
            done += n
        }
    }

    @Synchronized
    fun force() {
        windows.values.forEach { it.force() }
    }

    @Synchronized
    override fun close() {
        force()
        windows.clear()
        channel.close()
        raf.close()
    }
}

/** A-0083: a socket factory that sets SO_RCVBUF before connecting (the size must be set before the handshake). */
class ReceiveBufferSocketFactory(private val delegate: javax.net.SocketFactory, private val receiveBufferBytes: Int) : javax.net.SocketFactory() {
    private fun tune(s: java.net.Socket): java.net.Socket {
        if (receiveBufferBytes > 0) s.receiveBufferSize = receiveBufferBytes
        return s
    }

    override fun createSocket(): java.net.Socket = tune(delegate.createSocket())

    override fun createSocket(host: String, port: Int): java.net.Socket = tune(delegate.createSocket(host, port))

    override fun createSocket(host: String, port: Int, localHost: java.net.InetAddress, localPort: Int): java.net.Socket =
        tune(delegate.createSocket(host, port, localHost, localPort))

    override fun createSocket(host: java.net.InetAddress, port: Int): java.net.Socket = tune(delegate.createSocket(host, port))

    override fun createSocket(address: java.net.InetAddress, port: Int, localAddress: java.net.InetAddress, localPort: Int): java.net.Socket =
        tune(delegate.createSocket(address, port, localAddress, localPort))
}
