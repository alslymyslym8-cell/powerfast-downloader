package com.powerfast.downloader.spikes.s2

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.journal.Journal
import com.powerfast.core.journal.JournalState

/**
 * ADR-004 decision 4 on the device: SQLite in WAL mode with synchronous=FULL for the tick
 * transaction. Implements the :core [Journal] interface; one row per task holding the encoded state.
 */
class SqliteJournal(context: Context, private val taskId: String) : Journal {
    private val helper = object : SQLiteOpenHelper(context, "s2_journal.db", null, 1) {
        override fun onConfigure(db: SQLiteDatabase) {
            db.enableWriteAheadLogging()
        }

        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("CREATE TABLE journal (task TEXT PRIMARY KEY, seq INTEGER NOT NULL, state BLOB NOT NULL)")
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }

    private val db: SQLiteDatabase = helper.writableDatabase.also { d ->
        d.rawQuery("PRAGMA synchronous=FULL", null).use { it.moveToFirst() }
    }

    /** Read inside a transaction so the query runs on the primary (writing) connection, not a WAL reader. */
    private fun pragma(name: String): String {
        db.beginTransaction()
        try {
            return db.rawQuery("PRAGMA $name", null).use { if (it.moveToFirst()) it.getString(0) else "?" }
        } finally {
            db.endTransaction()
        }
    }

    /** The synchronous mode in force on the writing connection (2 = FULL), for the result file. */
    val synchronousMode: String = pragma("synchronous")

    val journalMode: String = pragma("journal_mode")

    override fun load(): JournalState? =
        db.rawQuery("SELECT state FROM journal WHERE task = ?", arrayOf(taskId)).use { c ->
            if (c.moveToFirst()) FileJournal.decode(c.getBlob(0)) else null
        }

    override fun commit(state: JournalState) {
        val v = ContentValues().apply {
            put("task", taskId)
            put("seq", state.seq)
            put("state", FileJournal.encode(state))
        }
        db.beginTransaction()
        try {
            db.insertWithOnConflict("journal", null, v, SQLiteDatabase.CONFLICT_REPLACE)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun clear() {
        db.delete("journal", "task = ?", arrayOf(taskId))
    }
}
