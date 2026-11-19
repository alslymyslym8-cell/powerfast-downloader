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
        resetJournalFields(taskId)
    }

    @Transaction
    open fun applyPositions(positions: Map<Long, Int>) {
        positions.forEach { (id, pos) -> setPosition(id, pos) }
    }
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
