package com.powerfast.core

import com.powerfast.core.journal.FileJournal
import com.powerfast.core.journal.JournalState
import com.powerfast.core.journal.SegmentRecord
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.RandomAccessFile

class JournalTest {
    @TempDir lateinit var dir: File

    private fun state(seq: Long, committed: Long) = JournalState(
        "task", "http://x/y", 100, "\"e\"", listOf(SegmentRecord(0, 50, committed, 0x1234L), SegmentRecord(50, 100, 60)), false, seq,
    )

    @Test
    fun emptyJournalLoadsNull() {
        assertNull(FileJournal(dir, "task").load())
    }

    @Test
    fun newestValidSlotWins() {
        val j = FileJournal(dir, "task")
        j.commit(state(1, 10))
        j.commit(state(2, 20))
        j.commit(state(3, 30))
        val loaded = FileJournal(dir, "task").load()!!
        assertEquals(3L, loaded.seq)
        assertEquals(30L, loaded.segments[0].committed)
        assertEquals(40L, loaded.committedBytes)
    }

    @Test
    fun tornSlotFallsBackToPreviousState() {
        val j = FileJournal(dir, "task")
        j.commit(state(4, 40)) // slot 0
        j.commit(state(5, 45)) // slot 1
        // Simulate a torn write of slot 1: flip a byte in the payload, CRC no longer matches.
        RandomAccessFile(File(dir, "task.j1"), "rw").use { raf ->
            raf.seek(12)
            val b = raf.read()
            raf.seek(12)
            raf.write(b xor 0xFF)
        }
        val loaded = FileJournal(dir, "task").load()!!
        assertEquals(4L, loaded.seq)
        assertEquals(40L, loaded.segments[0].committed)
    }

    /** A slot of the older format (no format marker, no tail CRC) is ignored, so the task starts afresh. */
    @Test
    fun olderFormatIsIgnored() {
        val old = java.io.ByteArrayOutputStream()
        java.io.DataOutputStream(old).use { o -> o.writeLong(1); o.writeUTF("task"); o.writeUTF("u"); o.writeLong(1); o.writeBoolean(false); o.writeBoolean(false); o.writeInt(0) }
        org.junit.jupiter.api.Assertions.assertThrows(java.io.IOException::class.java) { FileJournal.decode(old.toByteArray()) }
    }

    @Test
    fun encodeDecodeRoundTrip() {
        val s = state(9, 33).copy(validator = null, complete = true)
        assertEquals(s, FileJournal.decode(FileJournal.encode(s)))
    }
}
