package com.powerfast.downloader.spikes.s2

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Build
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.journal.Journal
import com.powerfast.core.journal.JournalState
import java.io.IOException

/**
 * ADR-004 decision 4 on the device: SQLite in WAL mode with synchronous=FULL for the tick
 * transaction. Implements the :core [Journal] interface; one row per task holding the encoded state.
 */
class SqliteJournal(context: Context, private val taskId: String) : Journal {
    private val helper = object : SQLiteOpenHelper(context, "s2_journal.db", null, 1) {
        override fun onConfigure(db: SQLiteDatabase) {
            db.enableWriteAheadLogging()
            // IR-10 #7: set FULL on every connection of the pool, the primary (writing) one included. Run after
            // enableWriteAheadLogging, which resets the sync mode to the platform's WAL default when it reconfigures.
            if (Build.VERSION.SDK_INT >= 30) db.execPerConnectionSQL("PRAGMA synchronous=FULL", null)
        }

        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("CREATE TABLE journal (task TEXT PRIMARY KEY, seq INTEGER NOT NULL, state BLOB NOT NULL)")
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }

    private val db: SQLiteDatabase = helper.writableDatabase.also { d ->
        if (Build.VERSION.SDK_INT < 30) {
            // No per-connection SQL before API 30: inside a transaction the session holds the primary connection,
            // so the pragma lands on the connection that writes (a bare rawQuery may run on a WAL reader).
            d.beginTransaction()
            try {
                d.rawQuery("PRAGMA synchronous=FULL", null).use { it.moveToFirst() }
                d.setTransactionSuccessful()
            } finally {
                d.endTransaction()
            }
        }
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

    /** True when the writing connection really runs synchronous=FULL (2); S2 results are not valid otherwise. */
    val isSynchronousFull: Boolean get() = synchronousMode.trim() == "2"

    override fun load(): JournalState? =
        db.rawQuery("SELECT state FROM journal WHERE task = ?", arrayOf(taskId)).use { c ->
            if (!c.moveToFirst()) {
                null
            } else {
                try {
                    FileJournal.decode(c.getBlob(0))
                } catch (_: IOException) {
                    null // older encoding: start the task afresh
                }
            }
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

    /** Closes the database (the S2 controller reads the journal between runs, then lets the worker open it). */
    fun close() = helper.close()
}
