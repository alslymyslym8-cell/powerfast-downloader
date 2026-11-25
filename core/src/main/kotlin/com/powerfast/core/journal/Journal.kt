package com.powerfast.core.journal

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.StandardOpenOption
import java.util.zip.CRC32

/**
 * Committed progress of one segment. [committed] is an absolute file offset in [start, end].
 * [tailCrc] is the CRC32 of the file bytes [[tailStart], [committed]) at commit time, checked on resume
 * (ADR-004 rule 5 "re-check the last committed blocks"); [NO_CRC] if none was taken.
 */
data class SegmentRecord(val start: Long, val end: Long, val committed: Long, val tailCrc: Long = NO_CRC) {
    val done: Boolean get() = committed >= end

    /** Start of the resume-check window: the last [TAIL_CHECK_BYTES] committed bytes of the segment. */
    val tailStart: Long get() = maxOf(start, committed - TAIL_CHECK_BYTES)

    companion object {
        const val NO_CRC = -1L
        const val TAIL_CHECK_BYTES = 64L * 1024
    }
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

    /** True if this journal stores the block ledger (N-004); the engine then hands it block checksums. */
    val supportsBlocks: Boolean get() = false

    /**
     * One checkpoint plus the ledger rows of blocks completed since the previous one, in the same durable
     * commit (Database_Design §4.4: the two cannot disagree). Default: no ledger.
     */
    fun commit(state: JournalState, newBlocks: List<BlockHash>) = commit(state)

    fun loadBlocks(): List<BlockHash> = emptyList()

    fun clearBlocks() {}
}

/** Block ledger row (N-004, FR-318): CRC32 of file block [index] (fixed block size per task), committed at tick [seq]. */
data class BlockHash(val index: Long, val crc: Long, val seq: Long)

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

    /** Synchronized: the engine's checkpoint thread and its final commit must never write one slot at once. */
    @Synchronized
    override fun commit(state: JournalState) {
        val payload = encode(state)
        val crc = CRC32().apply { update(payload) }.value
        val buf = ByteBuffer.allocate(4 + 4 + payload.size + 8)
        buf.putInt(MAGIC).putInt(payload.size).put(payload).putLong(crc)
        (buf as java.nio.Buffer).flip() // Buffer cast: covariant ByteBuffer overloads are missing on older Android
        val slot = slots[(state.seq and 1L).toInt()]
        val created = !slot.exists()
        RandomAccessFile(slot, "rw").use { raf ->
            val ch = raf.channel
            var pos = 0L
            while (buf.hasRemaining()) pos += ch.write(buf, pos)
            ch.truncate(pos)
            ch.force(true)
        }
        if (created) syncDirectory()
    }

    /** Makes a new slot's directory entry durable (Linux/Android). Not possible on every platform: best effort. */
    private fun syncDirectory() {
        try {
            FileChannel.open(dir.toPath(), StandardOpenOption.READ).use { it.force(true) }
        } catch (_: IOException) {
        } catch (_: UnsupportedOperationException) {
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
        private const val MAGIC = 0x50464a32 // "PFJ2": slot format with per-segment tail CRC
        private const val MAX_PAYLOAD = 16 * 1024 * 1024

        /** First field of every encoded state (also stored as-is by the S2 SQLite journal). */
        private const val FORMAT = 0x50460002

        fun encode(s: JournalState): ByteArray {
            val bos = ByteArrayOutputStream()
            DataOutputStream(bos).use { o ->
                o.writeInt(FORMAT)
                o.writeLong(s.seq)
                o.writeUTF(s.taskId)
                o.writeUTF(s.url)
                o.writeLong(s.totalSize)
                o.writeBoolean(s.validator != null)
                if (s.validator != null) o.writeUTF(s.validator)
                o.writeBoolean(s.complete)
                o.writeInt(s.segments.size)
                s.segments.forEach { o.writeLong(it.start); o.writeLong(it.end); o.writeLong(it.committed); o.writeLong(it.tailCrc) }
            }
            return bos.toByteArray()
        }

        /** @throws IOException if [b] is not a state in the current format (an older journal starts the task afresh). */
        fun decode(b: ByteArray): JournalState {
            DataInputStream(ByteArrayInputStream(b)).use { i ->
                if (b.size < 4 || i.readInt() != FORMAT) throw IOException("unsupported journal format")
                val seq = i.readLong()
                val task = i.readUTF()
                val url = i.readUTF()
                val size = i.readLong()
                val validator = if (i.readBoolean()) i.readUTF() else null
                val complete = i.readBoolean()
                val n = i.readInt()
                if (n < 0 || n > 1_000_000) throw IOException("bad segment count $n")
                val segs = List(n) { SegmentRecord(i.readLong(), i.readLong(), i.readLong(), i.readLong()) }
                return JournalState(task, url, size, validator, segs, complete, seq)
            }
        }
    }
}
