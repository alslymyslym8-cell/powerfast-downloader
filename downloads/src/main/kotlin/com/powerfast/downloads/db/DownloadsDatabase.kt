package com.powerfast.downloads.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * main.db (Database_Design §1): Room on SQLite WAL, one writer (the main process). Schema v1 is exported
 * to downloads/schemas; every later version adds a written, tested migration and never drops user data.
 */
@Database(entities = [TaskEntity::class, SegmentEntity::class, SettingsEntity::class], version = 1, exportSchema = true)
abstract class DownloadsDatabase : RoomDatabase() {
    abstract fun tasks(): TaskDao

    abstract fun settings(): SettingsDao

    companion object {
        const val NAME = "main.db"

        fun open(context: Context): DownloadsDatabase =
            Room.databaseBuilder(context.applicationContext, DownloadsDatabase::class.java, NAME)
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .addCallback(object : Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        // X2 result: the checkpoint transaction needs synchronous=FULL to be durable on power loss (ADR-004 rule 4).
                        db.query("PRAGMA synchronous = FULL").use { it.moveToFirst() }
                        db.query("PRAGMA foreign_keys = ON").use { it.moveToFirst() }
                    }
                })
                .build()
    }
}
