package com.powerfast.core.storage

import java.io.Closeable
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.channels.NonReadableChannelException

/** Destination of downloaded bytes (ADR-006). Android adapters wrap MediaStore / SAF descriptors. */
interface Storage : Closeable {
    /** Positional write; thread-safe for distinct ranges. Never cancelled by interrupt (SR-1). */
    fun write(position: Long, src: ByteBuffer)

    /** Makes written data durable (fdatasync). Called before every journal commit (ADR-004 rule 1). */
    fun sync()

    fun length(): Long

    /**
     * Positional read used by the resume check (ADR-004 rule 5); returns the bytes read, or -1 at end of file.
     * A back-end that cannot read throws [UnsupportedOperationException]; the engine then skips the check.
     */
    fun read(position: Long, dst: ByteBuffer): Int = throw UnsupportedOperationException("read not supported by this storage")

    /** Sparse pre-size (ADR-006: never zero-fill). */
    fun presize(size: Long)

    /** Cuts the file to [size] bytes (a fresh plan over a longer leftover file). Back-ends that cannot, ignore it. */
    fun truncate(size: Long) {}

    val isOpen: Boolean
}

/**
 * Storage on a [FileChannel] that supports positional I/O (direct path, or a seekable descriptor).
 * [readChannel] is a readable channel on the same file, for back-ends whose [channel] is write-only
 * (a channel taken from a FileOutputStream); null = read through [channel].
 */
open class FileChannelStorage(
    private val channel: FileChannel,
    private val readChannel: FileChannel? = null,
    private val onClose: () -> Unit = {},
) : Storage {
    override fun write(position: Long, src: ByteBuffer) {
        var pos = position
        while (src.hasRemaining()) {
            pos += channel.write(src, pos)
        }
    }

    override fun sync() = channel.force(false)

    override fun length(): Long = channel.size()

    override fun read(position: Long, dst: ByteBuffer): Int = try {
        (readChannel ?: channel).read(dst, position)
    } catch (e: NonReadableChannelException) {
        throw UnsupportedOperationException("storage channel is write-only", e)
    }

    override fun presize(size: Long) {
        if (size > 0 && channel.size() < size) {
            channel.write(ByteBuffer.wrap(byteArrayOf(0)), size - 1)
        }
    }

    override fun truncate(size: Long) {
        if (size >= 0 && channel.size() > size) channel.truncate(size)
    }

    override val isOpen: Boolean get() = channel.isOpen

    override fun close() {
        try {
            channel.close()
        } finally {
            onClose()
        }
    }

    companion object {
        fun open(file: File): FileChannelStorage {
            val raf = RandomAccessFile(file, "rw")
            return FileChannelStorage(raf.channel, null) { raf.close() }
        }
    }
}
