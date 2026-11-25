package com.powerfast.torrent.data

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.powerfast.torrent.SeedLimitAction
import com.powerfast.torrent.SeedingOverride
import com.powerfast.torrent.logic.TorrentRecord
import com.powerfast.torrent.logic.TorrentRecordTable

/**
 * torrent.db (r1b; Database_Design §4.7 torrent_meta): our own facts per torrent, one row each. libtorrent's
 * fast-resume blob stays a file next to it (`<id>.resume`, atomic replace) — it is rewritten every few seconds
 * and can be megabytes, which does not belong in a row.
 */
@Entity(tableName = "torrent_meta")
data class TorrentMetaEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "added_at") val addedAt: Long,
    @ColumnInfo(name = "completed_at") val completedAt: Long?,
    @ColumnInfo(name = "save_path") val savePath: String,
    /** Published URIs, one per line. */
    @ColumnInfo(name = "published_uris") val publishedUris: String,
    /** Published file indices, comma separated. */
    @ColumnInfo(name = "published_files") val publishedFiles: String,
    @ColumnInfo(name = "seed") val seed: Boolean?,
    @ColumnInfo(name = "seed_ratio") val seedRatio: Double?,
    @ColumnInfo(name = "seed_time_minutes") val seedTimeMinutes: Int?,
    @ColumnInfo(name = "seed_action") val seedAction: String?,
    @ColumnInfo(name = "down_limit") val downLimit: Long?,
    @ColumnInfo(name = "up_limit") val upLimit: Long?,
    @ColumnInfo(name = "user_paused") val userPaused: Boolean,
    @ColumnInfo(name = "seed_stopped") val seedStopped: Boolean,
    @ColumnInfo(name = "seeding_seconds_base") val seedingSecondsBase: Long,
    @ColumnInfo(name = "comment") val comment: String?,
    @ColumnInfo(name = "created_by") val createdBy: String?,
    @ColumnInfo(name = "creation_date") val creationDate: Long?,
)

@Dao
interface TorrentMetaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsert(entity: TorrentMetaEntity)

    @Query("DELETE FROM torrent_meta WHERE id = :id")
    fun delete(id: String)

    @Query("SELECT * FROM torrent_meta WHERE id = :id")
    fun get(id: String): TorrentMetaEntity?

    @Query("SELECT * FROM torrent_meta ORDER BY added_at, id")
    fun all(): List<TorrentMetaEntity>
}

@Database(entities = [TorrentMetaEntity::class], version = 1, exportSchema = true)
abstract class TorrentDb : RoomDatabase() {
    abstract fun meta(): TorrentMetaDao
}

/** Entity <-> [TorrentRecord]. Pure. */
object TorrentMetaMapping {
    fun toEntity(r: TorrentRecord): TorrentMetaEntity = TorrentMetaEntity(
        id = r.id,
        addedAt = r.addedAtMillis,
        completedAt = r.completedAtMillis,
        savePath = r.savePath,
        publishedUris = r.publishedUris.joinToString("\n"),
        publishedFiles = r.publishedFiles.sorted().joinToString(","),
        seed = r.seeding?.seed,
        seedRatio = r.seeding?.ratioLimit,
        seedTimeMinutes = r.seeding?.timeLimitMinutes,
        seedAction = r.seeding?.action?.name,
        downLimit = r.downloadLimit,
        upLimit = r.uploadLimit,
        userPaused = r.userPaused,
        seedStopped = r.stoppedBySeedRule,
        seedingSecondsBase = r.seedingSecondsBase,
        comment = r.comment,
        createdBy = r.createdBy,
        creationDate = r.creationDateSeconds,
    )

    fun toRecord(e: TorrentMetaEntity): TorrentRecord {
        val seeding = SeedingOverride(
            seed = e.seed,
            ratioLimit = e.seedRatio,
            timeLimitMinutes = e.seedTimeMinutes,
            action = e.seedAction?.let { name -> SeedLimitAction.values().firstOrNull { it.name == name } },
        ).takeIf { it != SeedingOverride() }
        return TorrentRecord(
            id = e.id,
            addedAtMillis = e.addedAt,
            completedAtMillis = e.completedAt,
            savePath = e.savePath,
            publishedUris = e.publishedUris.split('\n').filter { it.isNotEmpty() },
            publishedFiles = e.publishedFiles.split(',').mapNotNull { it.toIntOrNull() }.toSet(),
            seeding = seeding,
            downloadLimit = e.downLimit,
            uploadLimit = e.upLimit,
            userPaused = e.userPaused,
            stoppedBySeedRule = e.seedStopped,
            seedingSecondsBase = e.seedingSecondsBase,
            comment = e.comment,
            createdBy = e.createdBy,
            creationDateSeconds = e.creationDate,
        )
    }
}

/** [TorrentRecordTable] on Room. Calls are synchronous and short (one small row). */
class RoomRecordTable private constructor(private val dao: TorrentMetaDao) : TorrentRecordTable {
    override fun upsert(record: TorrentRecord) = dao.upsert(TorrentMetaMapping.toEntity(record))
    override fun delete(id: String) = dao.delete(id)
    override fun get(id: String): TorrentRecord? = dao.get(id)?.let { TorrentMetaMapping.toRecord(it) }
    override fun all(): List<TorrentRecord> = dao.all().map { TorrentMetaMapping.toRecord(it) }

    companion object {
        const val FILE = "torrent.db"

        /**
         * TRUNCATE journal: every commit is synced, like the atomic file replace it takes over from (a pause or a
         * seeding stop must survive a power cut). Main-thread queries are allowed because the engine reads its few
         * rows once when it is created (in Application.onCreate), as the file store did before.
         */
        fun open(context: Context): RoomRecordTable {
            val db = Room.databaseBuilder(context.applicationContext, TorrentDb::class.java, FILE)
                .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
                .allowMainThreadQueries()
                .build()
            return RoomRecordTable(db.meta())
        }
    }
}
