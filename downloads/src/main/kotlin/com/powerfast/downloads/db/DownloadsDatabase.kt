package com.powerfast.downloads.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteDatabaseCorruptException
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.File

/**
 * main.db (Database_Design §1): Room on SQLite WAL, one writer (the main process). Every version's schema is
 * exported to downloads/schemas; every later version adds a written, tested migration and never drops user data.
 * v2 (R1a increment 2): `source` (mirrors), `block_hash` (N-004), `event_log` (AR-09), new task/settings columns.
 */
@Database(
    entities = [TaskEntity::class, SegmentEntity::class, SettingsEntity::class, SourceEntity::class, BlockHashEntity::class, EventEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class DownloadsDatabase : RoomDatabase() {
    abstract fun tasks(): TaskDao

    abstract fun settings(): SettingsDao

    abstract fun events(): EventDao

    /** What [openWithRecovery] found at start-up (AR-10). */
    data class OpenReport(val corrupt: Boolean, val movedTo: String?, val reason: String?)

    companion object {
        const val NAME = "main.db"

        /** v1 → v2: additive only (Database_Design §6 rule 5); the existing URL of every task becomes its primary source. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `task` ADD COLUMN `waitReason` TEXT")
                db.execSQL("ALTER TABLE `task` ADD COLUMN `proxyName` TEXT")
                db.execSQL("ALTER TABLE `task` ADD COLUMN `blockSize` INTEGER NOT NULL DEFAULT 1048576")
                db.execSQL("ALTER TABLE `task` ADD COLUMN `sizeRechecks` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `task` ADD COLUMN `portalEpoch` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `task` ADD COLUMN `portalRecheckAt` INTEGER")
                db.execSQL("ALTER TABLE `task` ADD COLUMN `portalAttempts` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `settings` ADD COLUMN `duplicatePolicy` TEXT NOT NULL DEFAULT 'ASK'")
                db.execSQL("ALTER TABLE `settings` ADD COLUMN `fileExistsPolicy` TEXT NOT NULL DEFAULT 'RENAME'")
                db.execSQL("ALTER TABLE `settings` ADD COLUMN `maxPerHost` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `settings` ADD COLUMN `hostRulesJson` TEXT")
                db.execSQL("ALTER TABLE `settings` ADD COLUMN `proxiesCipher` TEXT")
                db.execSQL("ALTER TABLE `settings` ADD COLUMN `lowSpaceBytes` INTEGER NOT NULL DEFAULT 209715200")
                db.execSQL("ALTER TABLE `settings` ADD COLUMN `exactAlarms` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `settings` ADD COLUMN `dailyWindow` TEXT")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `source` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `taskId` INTEGER NOT NULL, " +
                        "`url` TEXT NOT NULL, `mirrorRank` INTEGER NOT NULL, `validatorValue` TEXT, `contentLength` INTEGER, " +
                        "`failureCount` INTEGER NOT NULL, `lastStatus` INTEGER, `userAdded` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`taskId`) REFERENCES `task`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_source_taskId_mirrorRank` ON `source` (`taskId`, `mirrorRank`)")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `block_hash` (`taskId` INTEGER NOT NULL, `blockIndex` INTEGER NOT NULL, " +
                        "`checksum` INTEGER NOT NULL, `tickAt` INTEGER NOT NULL, `seq` INTEGER NOT NULL, PRIMARY KEY(`taskId`, `blockIndex`), " +
                        "FOREIGN KEY(`taskId`) REFERENCES `task`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `event_log` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `time` INTEGER NOT NULL, " +
                        "`taskId` INTEGER, `level` TEXT NOT NULL, `code` TEXT NOT NULL, `message` TEXT NOT NULL)",
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_event_log_time` ON `event_log` (`time`)")
                db.execSQL(
                    "INSERT INTO `source` (`taskId`, `url`, `mirrorRank`, `validatorValue`, `contentLength`, `failureCount`, `userAdded`, `createdAt`) " +
                        "SELECT `id`, `url`, 0, `validator`, `totalBytes`, 0, 0, `createdAt` FROM `task`",
                )
            }
        }

        fun builder(context: Context, name: String?): RoomDatabase.Builder<DownloadsDatabase> {
            val b = if (name == null) {
                Room.inMemoryDatabaseBuilder(context.applicationContext, DownloadsDatabase::class.java)
            } else {
                Room.databaseBuilder(context.applicationContext, DownloadsDatabase::class.java, name)
            }
            return b.addMigrations(MIGRATION_1_2)
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .addCallback(object : Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        // X2 result: the checkpoint transaction needs synchronous=FULL to be durable on power loss (ADR-004 rule 4).
                        db.query("PRAGMA synchronous = FULL").use { it.moveToFirst() }
                        db.query("PRAGMA foreign_keys = ON").use { it.moveToFirst() }
                    }
                })
        }

        fun open(context: Context): DownloadsDatabase = openWithRecovery(context).first

        /**
         * AR-10 recovery on corruption: main.db is checked before Room opens it (with an error handler that never
         * deletes the file, unlike SQLite's default). A file that fails `PRAGMA quick_check` or is reported as
         * corrupt is moved aside with its -wal/-shm files (kept for support), and a fresh database is created; the
         * caller then rebuilds the queue from the snapshot file.
         *
         * A full or unreadable storage is not corruption: the list is healthy and only cannot be opened now. It is
         * left where it is and [OpenWait] says how long to try again ([DatabaseTrouble]).
         */
        fun openWithRecovery(
            context: Context,
            name: String = NAME,
            waiting: OpenWait = OpenWait(),
            check: (File) -> Throwable? = ::problemOf,
            open: () -> DownloadsDatabase = { openRoom(context, name) },
        ): Pair<DownloadsDatabase, OpenReport> {
            val file = context.getDatabasePath(name)
            var report = OpenReport(false, null, null)
            val problem = try {
                waiting.until { check(file)?.also { if (DatabaseTrouble.isPassing(it)) throw it } }
            } catch (e: Exception) {
                e // there is free space and it still cannot be read after several tries
            }
            if (problem != null) report = OpenReport(true, moveAside(file), "${problem.javaClass.simpleName}: ${problem.message}")
            return try {
                waiting.until(open) to report
            } catch (e: Exception) {
                // Room itself could not open it (e.g. a failed migration): move aside once and start empty.
                val moved = moveAside(file)
                waiting.until(open) to OpenReport(true, moved, "open failed: ${e.javaClass.simpleName}: ${e.message}")
            }
        }

        private fun openRoom(context: Context, name: String): DownloadsDatabase {
            val db = builder(context, name).build()
            try {
                db.openHelper.writableDatabase.query("SELECT COUNT(*) FROM task").use { it.moveToFirst() }
            } catch (e: Exception) {
                runCatching { db.close() }
                throw e
            }
            return db
        }

        /** Null if [file] is absent or healthy; otherwise why it is not usable. */
        fun check(file: File): String? = problemOf(file)?.let { "${it.javaClass.simpleName}: ${it.message}" }

        private fun problemOf(file: File): Throwable? {
            if (!file.exists()) return null
            return try {
                val db = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READWRITE) { /* never delete */ }
                try {
                    db.rawQuery("PRAGMA quick_check", null).use { c ->
                        val ok = c.moveToFirst() && c.getString(0).equals("ok", ignoreCase = true)
                        if (ok) null else SQLiteDatabaseCorruptException("quick_check: " + (if (c.count > 0) c.getString(0) else "no result"))
                    }
                } finally {
                    db.close()
                }
            } catch (e: Exception) {
                e
            }
        }

        private fun moveAside(file: File): String? {
            if (!file.exists()) return null
            val stamp = System.currentTimeMillis()
            val target = File(file.parentFile, "${file.name}.corrupt-$stamp")
            val ok = file.renameTo(target)
            for (suffix in listOf("-wal", "-shm", "-journal")) {
                val f = File(file.path + suffix)
                if (f.exists() && !f.renameTo(File(target.path + suffix))) f.delete()
            }
            if (!ok) file.delete()
            return if (ok) target.path else null
        }
    }
}
