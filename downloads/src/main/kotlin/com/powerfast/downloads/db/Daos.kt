package com.powerfast.downloads.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TaskDao {
    @Query("SELECT * FROM task ORDER BY queuePosition, id")
    abstract fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM segment ORDER BY taskId, idx")
    abstract fun observeSegments(): Flow<List<SegmentEntity>>

    @Query("SELECT * FROM task WHERE id = :id")
    abstract fun get(id: Long): TaskEntity?

    @Query("SELECT * FROM task ORDER BY queuePosition, id")
    abstract fun all(): List<TaskEntity>

    @Query("SELECT * FROM task WHERE state IN (:states) ORDER BY queuePosition, id")
    abstract fun inStates(states: List<String>): List<TaskEntity>

    @Query("SELECT COALESCE(MAX(queuePosition), -1) FROM task")
    abstract fun maxPosition(): Int

    @Insert
    abstract fun insert(task: TaskEntity): Long

    @Update
    abstract fun update(task: TaskEntity)

    @Query("DELETE FROM task WHERE id = :id")
    abstract fun delete(id: Long)

    @Query("UPDATE task SET queuePosition = :position WHERE id = :id")
    abstract fun setPosition(id: Long, position: Int)

    @Query("SELECT * FROM segment WHERE taskId = :taskId ORDER BY idx")
    abstract fun segments(taskId: Long): List<SegmentEntity>

    @Query("DELETE FROM segment WHERE taskId = :taskId")
    abstract fun deleteSegments(taskId: Long)

    @Insert
    abstract fun insertSegments(segments: List<SegmentEntity>)

    @Query(
        "UPDATE task SET totalBytes = :total, validator = :validator, journalSeq = :seq, journalComplete = :complete, " +
            "doneBytes = :done WHERE id = :taskId",
    )
    abstract fun updateJournalFields(taskId: Long, total: Long, validator: String?, seq: Long, complete: Boolean, done: Long)

    /** One checkpoint: segments and the task's journal fields in one transaction (ADR-004 rule 1, after the data sync). */
    @Transaction
    open fun commitJournal(taskId: Long, total: Long, validator: String?, seq: Long, complete: Boolean, done: Long, segments: List<SegmentEntity>) {
        deleteSegments(taskId)
        insertSegments(segments)
        updateJournalFields(taskId, total, validator, seq, complete, done)
    }

    @Query("UPDATE task SET journalSeq = 0, journalComplete = 0, validator = NULL, doneBytes = 0, dataComplete = 0 WHERE id = :taskId")
    abstract fun resetJournalFields(taskId: Long)

    @Transaction
    open fun clearJournal(taskId: Long) {
        deleteSegments(taskId)
        deleteBlocks(taskId)
        resetJournalFields(taskId)
    }

    // ---- block ledger (N-004) ----
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun upsertBlocks(blocks: List<BlockHashEntity>)

    @Query("SELECT * FROM block_hash WHERE taskId = :taskId ORDER BY blockIndex")
    abstract fun blocks(taskId: Long): List<BlockHashEntity>

    @Query("DELETE FROM block_hash WHERE taskId = :taskId")
    abstract fun deleteBlocks(taskId: Long)

    /** Checkpoint with ledger rows: segments, task journal fields and new block rows in one transaction. */
    @Transaction
    open fun commitJournalWithBlocks(
        taskId: Long, total: Long, validator: String?, seq: Long, complete: Boolean, done: Long,
        segments: List<SegmentEntity>, blocks: List<BlockHashEntity>,
    ) {
        deleteSegments(taskId)
        insertSegments(segments)
        updateJournalFields(taskId, total, validator, seq, complete, done)
        if (blocks.isNotEmpty()) upsertBlocks(blocks)
    }

    // ---- sources / mirrors ----
    @Query("SELECT * FROM source ORDER BY taskId, mirrorRank")
    abstract fun observeSources(): Flow<List<SourceEntity>>

    @Query("SELECT * FROM source ORDER BY taskId, mirrorRank")
    abstract fun allSources(): List<SourceEntity>

    @Query("SELECT * FROM source WHERE taskId = :taskId ORDER BY mirrorRank, id")
    abstract fun sources(taskId: Long): List<SourceEntity>

    @Insert
    abstract fun insertSource(source: SourceEntity): Long

    @Update
    abstract fun updateSource(source: SourceEntity)

    @Query("DELETE FROM source WHERE taskId = :taskId AND url = :url AND mirrorRank > 0")
    abstract fun deleteMirror(taskId: Long, url: String)

    @Query("SELECT COALESCE(MAX(mirrorRank), -1) FROM source WHERE taskId = :taskId")
    abstract fun maxMirrorRank(taskId: Long): Int

    /** A new task with its primary source and mirrors in one transaction. */
    @Transaction
    open fun insertWithSources(task: TaskEntity, mirrors: List<String>, now: Long): Long {
        val id = insert(task)
        insertSource(SourceEntity(taskId = id, url = task.url, mirrorRank = 0, createdAt = now))
        mirrors.distinct().filter { it != task.url }.forEachIndexed { i, u ->
            insertSource(SourceEntity(taskId = id, url = u, mirrorRank = i + 1, userAdded = true, createdAt = now))
        }
        return id
    }

    @Query("SELECT COUNT(*) FROM task")
    abstract fun count(): Int

    @Transaction
    open fun applyPositions(positions: Map<Long, Int>) {
        positions.forEach { (id, pos) -> setPosition(id, pos) }
    }
}

@Dao
abstract class EventDao {
    @Insert
    abstract fun insertAll(events: List<EventEntity>)

    @Query("SELECT * FROM event_log ORDER BY time DESC, id DESC LIMIT :limit")
    abstract fun recent(limit: Int): List<EventEntity>

    /** Newest event of [code] for one task (the details screen reads the recorded identification). */
    @Query("SELECT * FROM event_log WHERE taskId = :taskId AND code = :code ORDER BY id DESC LIMIT 1")
    abstract fun latest(taskId: Long, code: String): EventEntity?

    @Query("DELETE FROM event_log WHERE taskId = :taskId")
    abstract fun deleteFor(taskId: Long)

    @Query("SELECT COUNT(*) FROM event_log")
    abstract fun count(): Int

    /** Ring buffer: keeps the newest [keep] rows. */
    @Query("DELETE FROM event_log WHERE id NOT IN (SELECT id FROM event_log ORDER BY id DESC LIMIT :keep)")
    abstract fun prune(keep: Int)
}

@Dao
abstract class SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1")
    abstract fun observe(): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE id = 1")
    abstract fun get(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun put(settings: SettingsEntity)
}
