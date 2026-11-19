package com.powerfast.core.journal

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.util.zip.CRC32

/** Committed progress of one segment. [committed] is an absolute file offset in [start, end]. */
data class SegmentRecord(val start: Long, val end: Long, val committed: Long) {
    val done: Boolean get() = committed >= end
}

data class JournalState(
    val taskId: String,
    val url: String,
    val totalSize: Long,
    val validator: String?,
    val segments: List<SegmentRecord>,
    val complete: Boolean,
    val seq: Long,
) {
    val committedBytes: Long get() = segments.sumOf { it.committed - it.start }
}

/**
 * Progress journal (ADR-004). Contract: [commit] returns only when the state is durable.
 * The caller must sync the data file before committing (write → fdatasync → journal).
 * On Android the product journal is SQLite WAL with synchronous=FULL (ADR-004 rule 4); the JVM core
 * ships this file journal so the engine and its tests have no Android dependency.
 */
interface Journal {
    fun load(): JournalState?

    fun commit(state: JournalState)

    fun clear()
}

/**
 * Two-slot file journal: each commit rewrites the slot (seq mod 2) with a CRC32 and forces it to disk.
 * A torn write damages at most one slot; [load] returns the newest slot with a valid CRC.
 */
class FileJournal(private val dir: File, private val taskId: String) : Journal {
    private val slots = arrayOf(File(dir, "$taskId.j0"), File(dir, "$taskId.j1"))

    init {
        dir.mkdirs()
    }

    override fun load(): JournalState? =
        slots.mapNotNull { readSlot(it) }.filter { it.taskId == taskId }.maxByOrNull { it.seq }

    override fun commit(state: JournalState) {
        val payload = encode(state)
        val crc = CRC32().apply { update(payload) }.value
        val buf = ByteBuffer.allocate(4 + 4 + payload.size + 8)
        buf.putInt(MAGIC).putInt(payload.size).put(payload).putLong(crc)
        (buf as java.nio.Buffer).flip() // Buffer cast: covariant ByteBuffer overloads are missing on older Android
        RandomAccessFile(slots[(state.seq and 1L).toInt()], "rw").use { raf ->
            val ch = raf.channel
            var pos = 0L
            while (buf.hasRemaining()) pos += ch.write(buf, pos)
            ch.truncate(pos)
            ch.force(true)
        }
    }

    override fun clear() {
        slots.forEach { it.delete() }
    }

    private fun readSlot(f: File): JournalState? {
        if (!f.isFile || f.length() < 16) return null
        return try {
            DataInputStream(f.inputStream().buffered()).use { inp ->
                if (inp.readInt() != MAGIC) return null
                val len = inp.readInt()
                if (len <= 0 || len > MAX_PAYLOAD) return null
                val payload = ByteArray(len)
                inp.readFully(payload)
                val crc = inp.readLong()
                if (CRC32().apply { update(payload) }.value != crc) return null
                decode(payload)
            }
        } catch (_: IOException) {
            null
        }
    }

    companion object {
        private const val MAGIC = 0x50464a31 // "PFJ1"
        private const val MAX_PAYLOAD = 16 * 1024 * 1024

        fun encode(s: JournalState): ByteArray {
            val bos = ByteArrayOutputStream()
            DataOutputStream(bos).use { o ->
                o.writeLong(s.seq)
                o.writeUTF(s.taskId)
                o.writeUTF(s.url)
                o.writeLong(s.totalSize)
                o.writeBoolean(s.validator != null)
                if (s.validator != null) o.writeUTF(s.validator)
                o.writeBoolean(s.complete)
                o.writeInt(s.segments.size)
                s.segments.forEach { o.writeLong(it.start); o.writeLong(it.end); o.writeLong(it.committed) }
            }
            return bos.toByteArray()
        }

        fun decode(b: ByteArray): JournalState {
            DataInputStream(ByteArrayInputStream(b)).use { i ->
                val seq = i.readLong()
                val task = i.readUTF()
                val url = i.readUTF()
                val size = i.readLong()
                val validator = if (i.readBoolean()) i.readUTF() else null
                val complete = i.readBoolean()
                val n = i.readInt()
                val segs = List(n) { SegmentRecord(i.readLong(), i.readLong(), i.readLong()) }
                return JournalState(task, url, size, validator, segs, complete, seq)
            }
        }
    }
}
