package com.powerfast.browser.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// browser.db (Database_Design §1): opened only in process ":browser". Not part of main.db; excluded
// from backup unless the user opts in (Database_Design §6).

@Entity(tableName = "tab")
data class TabEntity(
    @PrimaryKey val id: String,
    val url: String,
    val title: String,
    val position: Int,
    val desktopMode: Boolean,
    val selected: Boolean,
    val lastActiveMillis: Long,
)

@Entity(tableName = "history", indices = [Index("visitedAtMillis"), Index("url")])
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val title: String,
    val visitedAtMillis: Long,
)

@Entity(tableName = "bookmark", indices = [Index("parentId")])
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val parentId: Long?,          // null = root
    val isFolder: Boolean,
    val title: String,
    val url: String?,
    val position: Int,
    val createdAtMillis: Long,
)

/** Per-site settings; null = use the browser-wide setting. Key = host without "www.". */
@Entity(tableName = "site_permission")
data class SitePermissionEntity(
    @PrimaryKey val site: String,
    val javascript: Boolean? = null,
    val images: Boolean? = null,
    val desktopMode: Boolean? = null,
    val adblock: Boolean? = null,
    val popups: Boolean? = null,
    /** Cookies attached to downloads from this site: ASK, ALLOW, DENY (ADR-008 consequence 2). */
    val cookieConsent: String = "ASK",
    /** Camera / microphone / location requested by the page: R1b always denies; kept for R2. */
    val mediaCapture: String = "DENY",
    val updatedAtMillis: Long = 0,
)

/** Ad-block hosts-list sources (ADR-018; B-0224). The list text lives in filesDir/adblock/<fileName>. */
@Entity(tableName = "adblock_source")
data class AdblockSourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val url: String,               // "" for the bundled starter list (not updatable)
    val enabled: Boolean,
    val builtIn: Boolean,
    val licence: String?,
    val lastSuccessMillis: Long?,
    val lastAttemptMillis: Long?,
    val lastError: String?,
    val hostCount: Int,
    val fileName: String,
)

@Dao
abstract class TabDao {
    @Query("SELECT * FROM tab ORDER BY position")
    abstract suspend fun all(): List<TabEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(tabs: List<TabEntity>)

    @Query("DELETE FROM tab")
    abstract suspend fun clear()

    @Transaction
    open suspend fun replaceAll(tabs: List<TabEntity>) { clear(); insertAll(tabs) }
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY visitedAtMillis DESC LIMIT :limit")
    fun recent(limit: Int = 2000): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history WHERE url LIKE '%' || :q || '%' OR title LIKE '%' || :q || '%' ORDER BY visitedAtMillis DESC LIMIT 8")
    suspend fun search(q: String): List<HistoryEntity>

    @Insert
    suspend fun insert(e: HistoryEntity): Long

    @Query("UPDATE history SET title = :title WHERE id = (SELECT id FROM history WHERE url = :url ORDER BY visitedAtMillis DESC LIMIT 1)")
    suspend fun updateLatestTitle(url: String, title: String)

    @Query("SELECT * FROM history ORDER BY visitedAtMillis DESC LIMIT 1")
    suspend fun latest(): HistoryEntity?

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM history")
    suspend fun clear()

    @Query("SELECT COUNT(*) FROM history")
    suspend fun count(): Int
}

@Dao
abstract class BookmarkDao {
    @Query("SELECT * FROM bookmark ORDER BY parentId, position")
    abstract fun all(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmark ORDER BY parentId, position")
    abstract suspend fun allNow(): List<BookmarkEntity>

    @Query("SELECT * FROM bookmark WHERE isFolder = 0 AND url = :url LIMIT 1")
    abstract suspend fun byUrl(url: String): BookmarkEntity?

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM bookmark WHERE (parentId IS :parentId)")
    abstract suspend fun nextPosition(parentId: Long?): Int

    @Insert
    abstract suspend fun insert(e: BookmarkEntity): Long

    @Update
    abstract suspend fun update(e: BookmarkEntity)

    @Update
    abstract suspend fun updateAll(e: List<BookmarkEntity>)

    @Query("DELETE FROM bookmark WHERE id = :id")
    abstract suspend fun deleteOne(id: Long)

    @Query("SELECT id FROM bookmark WHERE parentId = :id")
    abstract suspend fun childIds(id: Long): List<Long>

    @Transaction
    open suspend fun deleteTree(id: Long) {
        for (c in childIds(id)) deleteTree(c)
        deleteOne(id)
    }
}

@Dao
interface SitePermissionDao {
    @Query("SELECT * FROM site_permission ORDER BY site")
    fun all(): Flow<List<SitePermissionEntity>>

    @Query("SELECT * FROM site_permission")
    suspend fun allNow(): List<SitePermissionEntity>

    @Query("SELECT * FROM site_permission WHERE site = :site")
    suspend fun get(site: String): SitePermissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(e: SitePermissionEntity)

    @Query("DELETE FROM site_permission WHERE site = :site")
    suspend fun delete(site: String)

    @Query("DELETE FROM site_permission")
    suspend fun clear()
}

@Dao
interface AdblockSourceDao {
    @Query("SELECT * FROM adblock_source ORDER BY builtIn DESC, id")
    fun all(): Flow<List<AdblockSourceEntity>>

    @Query("SELECT * FROM adblock_source ORDER BY builtIn DESC, id")
    suspend fun allNow(): List<AdblockSourceEntity>

    @Insert
    suspend fun insert(e: AdblockSourceEntity): Long

    @Update
    suspend fun update(e: AdblockSourceEntity)

    @Query("DELETE FROM adblock_source WHERE id = :id AND builtIn = 0")
    suspend fun delete(id: Long)

    @Query("SELECT COUNT(*) FROM adblock_source")
    suspend fun count(): Int
}

@Database(
    entities = [TabEntity::class, HistoryEntity::class, BookmarkEntity::class, SitePermissionEntity::class, AdblockSourceEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class BrowserDb : RoomDatabase() {
    abstract fun tabs(): TabDao
    abstract fun history(): HistoryDao
    abstract fun bookmarks(): BookmarkDao
    abstract fun sites(): SitePermissionDao
    abstract fun adblockSources(): AdblockSourceDao

    companion object {
        const val NAME = "browser.db"
        @Volatile private var instance: BrowserDb? = null

        fun get(context: Context): BrowserDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, BrowserDb::class.java, NAME)
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .build().also { instance = it }
        }
    }
}
