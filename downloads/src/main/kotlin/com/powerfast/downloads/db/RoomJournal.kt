package com.powerfast.downloads.db

import com.powerfast.core.journal.BlockHash
import com.powerfast.core.journal.Journal
import com.powerfast.core.journal.BlockHash
import com.powerfast.core.journal.JournalState
import com.powerfast.core.journal.SegmentRecord

/**
 * The product journal (ADR-004): the engine's [Journal] contract on the `segment` table. [commit] returns
 * after the Room transaction is durable (WAL, synchronous=FULL); the engine has synced the data file first.
 * Offsets are folded into `segment` (Database_Design §4.4) — no separate journal table.
 */
class RoomJournal(private val dao: TaskDao, private val taskId: Long, private val publicId: String, private val lock: Any = Any()) : Journal {
    override fun load(): JournalState? {
        val t = dao.get(taskId) ?: return null
        if (t.journalSeq <= 0) return null
        val segs = dao.segments(taskId)
        if (segs.isEmpty()) return null
        return JournalState(
            taskId = publicId,
            url = t.url,
            totalSize = t.totalBytes ?: return null,
            validator = t.validator,
            segments = segs.map { SegmentRecord(it.startOffset, it.endOffset, it.committedOffset, it.tailCrc) },
            complete = t.journalComplete,
            seq = t.journalSeq,
        )
    }

    /** Under the runtime's row lock, so a read-modify-write of the task row never interleaves with a checkpoint. */
    override fun commit(state: JournalState) {
        val now = System.currentTimeMillis()
        val rows = state.segments.mapIndexed { i, r ->
            SegmentEntity(taskId = taskId, idx = i, startOffset = r.start, endOffset = r.end, committedOffset = r.committed, tailCrc = r.tailCrc, updatedAt = now)
        }
        synchronized(lock) {
            if (dao.get(taskId) == null) return // deleted while running: nothing to journal
            dao.commitJournal(taskId, state.totalSize, state.validator, state.seq, state.complete, state.committedBytes, rows)
        }
    }

    override fun clear() {
        synchronized(lock) { dao.clearJournal(taskId) }
    }

    // Block ledger (N-004): same transaction as the segment rows.
    override val supportsBlocks: Boolean get() = true

    override fun commit(state: JournalState, newBlocks: List<BlockHash>) {
        val now = System.currentTimeMillis()
        val rows = state.segments.mapIndexed { i, r ->
            SegmentEntity(taskId = taskId, idx = i, startOffset = r.start, endOffset = r.end, committedOffset = r.committed, tailCrc = r.tailCrc, updatedAt = now)
        }
        val blocks = newBlocks.map { BlockHashEntity(taskId, it.index, it.crc, now, it.seq) }
        synchronized(lock) {
            if (dao.get(taskId) == null) return
            dao.commitJournalWithBlocks(taskId, state.totalSize, state.validator, state.seq, state.complete, state.committedBytes, rows, blocks)
        }
    }

    override fun loadBlocks(): List<BlockHash> = dao.blocks(taskId).map { BlockHash(it.blockIndex, it.checksum, it.seq) }

    override fun clearBlocks() {
        synchronized(lock) { dao.deleteBlocks(taskId) }
    }
}
