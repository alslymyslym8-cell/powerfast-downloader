package com.powerfast.core.storage

import java.io.Closeable
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel

/** Destination of downloaded bytes (ADR-006). Android adapters wrap MediaStore / SAF descriptors. */
interface Storage : Closeable {
    /** Positional write; thread-safe for distinct ranges. Never cancelled by interrupt (SR-1). */
    fun write(position: Long, src: ByteBuffer)

    /** Makes written data durable (fdatasync). Called before every journal commit (ADR-004 rule 1). */
    fun sync()

    fun length(): Long

    /** Sparse pre-size (ADR-006: never zero-fill). */
    fun presize(size: Long)

    val isOpen: Boolean
}

/** Storage on a [FileChannel] that supports positional I/O (direct path, or a seekable descriptor). */
open class FileChannelStorage(
    private val channel: FileChannel,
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

    override fun presize(size: Long) {
        if (size > 0 && channel.size() < size) {
            channel.write(ByteBuffer.wrap(byteArrayOf(0)), size - 1)
        }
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
            return FileChannelStorage(raf.channel) { raf.close() }
        }
    }
}
