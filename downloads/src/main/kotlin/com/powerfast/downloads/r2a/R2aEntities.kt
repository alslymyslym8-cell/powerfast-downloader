package com.powerfast.downloads.r2a

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.powerfast.downloads.db.TaskEntity

/*
 * main.db v3 (team r2a): additive only — five new tables, no change to the R1a tables.
 * `dl_queue` named queues (A-0522…), `task_option` per-task R2 options and queue membership,
 * `task_dep` dependencies (R-0044), `server_stat` per-server profile (A-0105), `r2_kv` small state
 * (limiter state A-0118, quota usage A-0127, R2 settings JSON).
 */

@Entity(tableName = "dl_queue", indices = [Index(value = ["name"], unique = true)])
data class QueueEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val maxSimultaneous: Int,
    val running: Boolean,
    /** Minute of day; null = no schedule. */
    val scheduleStart: Int?,
    val scheduleStop: Int?,
    /** Bit 0 = Monday … bit 6 = Sunday. */
    val scheduleDays: Int,
    val scheduleOnce: Boolean,
    val periodicMinutes: Int,
    val lastPeriodicRun: Long,
    val randomDelayMin: Long,
    val randomDelayMax: Long,
    val speedLimit: Long,
    val keepResults: Int,
    val sortRank: Int,
)

@Entity(
    tableName = "task_option",
    foreignKeys = [ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["queueId"])],
)
data class TaskOptionEntity(
    @PrimaryKey val taskId: Long,
    /** null = download without a queue (A-0530). */
    val queueId: Long?,
    val priorityClass: String,
    val forced: Boolean,
    /** R2 options as JSON (retry, split, network policy …); never holds secrets. */
    val optionsJson: String?,
)

@Entity(
    tableName = "task_dep",
    primaryKeys = ["taskId", "dependsOnId"],
    foreignKeys = [ForeignKey(entity = TaskEntity::class, parentColumns = ["id"], childColumns = ["taskId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index(value = ["dependsOnId"])],
)
data class TaskDepEntity(val taskId: Long, val dependsOnId: Long)

@Entity(tableName = "server_stat", primaryKeys = ["host", "protocol"])
data class ServerStatEntity(
    val host: String,
    val protocol: String,
    val singleSpeed: Long,
    val multiSpeed: Long,
    val lastUpdated: Long,
    val counter: Int,
    val status: String,
)

@Entity(tableName = "r2_kv")
data class KvEntity(@PrimaryKey val k: String, val v: String)

@Dao
abstract class R2aDao {
    @Query("SELECT * FROM dl_queue ORDER BY sortRank, id")
    abstract fun queues(): List<QueueEntity>

    @Query("SELECT * FROM dl_queue WHERE id = :id")
    abstract fun queue(id: Long): QueueEntity?

    @Insert
    abstract fun insertQueue(q: QueueEntity): Long

    @Update
    abstract fun updateQueue(q: QueueEntity)

    @Query("DELETE FROM dl_queue WHERE id = :id")
    abstract fun deleteQueue(id: Long)

    @Query("UPDATE task_option SET queueId = :toId WHERE queueId = :fromId")
    abstract fun moveTasks(fromId: Long, toId: Long?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun putOption(o: TaskOptionEntity)

    @Query("SELECT * FROM task_option WHERE taskId = :taskId")
    abstract fun option(taskId: Long): TaskOptionEntity?

    @Query("SELECT * FROM task_option")
    abstract fun options(): List<TaskOptionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract fun addDep(d: TaskDepEntity)

    @Query("DELETE FROM task_dep WHERE taskId = :taskId AND dependsOnId = :dependsOnId")
    abstract fun removeDep(taskId: Long, dependsOnId: Long)

    @Query("DELETE FROM task_dep WHERE dependsOnId = :id")
    abstract fun removeDepsOn(id: Long)

    @Query("SELECT * FROM task_dep")
    abstract fun deps(): List<TaskDepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun putStats(stats: List<ServerStatEntity>)

    @Query("SELECT * FROM server_stat")
    abstract fun stats(): List<ServerStatEntity>

    @Query("DELETE FROM server_stat WHERE lastUpdated < :before")
    abstract fun expireStats(before: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun put(kv: KvEntity)

    @Query("SELECT v FROM r2_kv WHERE k = :k")
    abstract fun get(k: String): String?

    @Query("DELETE FROM r2_kv WHERE k = :k")
    abstract fun remove(k: String)
}

object R2aMigration {
    /** v2 → v3: creates the five R2a tables. Existing rows are not touched (Database_Design §6 rule 5). */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `dl_queue` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, " +
                    "`maxSimultaneous` INTEGER NOT NULL, `running` INTEGER NOT NULL, `scheduleStart` INTEGER, `scheduleStop` INTEGER, " +
                    "`scheduleDays` INTEGER NOT NULL, `scheduleOnce` INTEGER NOT NULL, `periodicMinutes` INTEGER NOT NULL, " +
                    "`lastPeriodicRun` INTEGER NOT NULL, `randomDelayMin` INTEGER NOT NULL, `randomDelayMax` INTEGER NOT NULL, " +
                    "`speedLimit` INTEGER NOT NULL, `keepResults` INTEGER NOT NULL, `sortRank` INTEGER NOT NULL)",
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_dl_queue_name` ON `dl_queue` (`name`)")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `task_option` (`taskId` INTEGER NOT NULL, `queueId` INTEGER, `priorityClass` TEXT NOT NULL, " +
                    "`forced` INTEGER NOT NULL, `optionsJson` TEXT, PRIMARY KEY(`taskId`), " +
                    "FOREIGN KEY(`taskId`) REFERENCES `task`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_task_option_queueId` ON `task_option` (`queueId`)")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `task_dep` (`taskId` INTEGER NOT NULL, `dependsOnId` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`taskId`, `dependsOnId`), " +
                    "FOREIGN KEY(`taskId`) REFERENCES `task`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_task_dep_dependsOnId` ON `task_dep` (`dependsOnId`)")
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `server_stat` (`host` TEXT NOT NULL, `protocol` TEXT NOT NULL, `singleSpeed` INTEGER NOT NULL, " +
                    "`multiSpeed` INTEGER NOT NULL, `lastUpdated` INTEGER NOT NULL, `counter` INTEGER NOT NULL, `status` TEXT NOT NULL, " +
                    "PRIMARY KEY(`host`, `protocol`))",
            )
            db.execSQL("CREATE TABLE IF NOT EXISTS `r2_kv` (`k` TEXT NOT NULL, `v` TEXT NOT NULL, PRIMARY KEY(`k`))")
        }
    }
}
