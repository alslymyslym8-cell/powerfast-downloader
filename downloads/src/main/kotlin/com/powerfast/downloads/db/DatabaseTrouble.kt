package com.powerfast.downloads.db

import android.database.sqlite.SQLiteCantOpenDatabaseException
import android.database.sqlite.SQLiteDatabaseLockedException
import android.database.sqlite.SQLiteDiskIOException
import android.database.sqlite.SQLiteFullException
import android.database.sqlite.SQLiteOutOfMemoryException
import android.database.sqlite.SQLiteReadOnlyDatabaseException
import android.database.sqlite.SQLiteTableLockedException

/** Tells a damaged main.db from one that only cannot be opened at the moment. */
internal object DatabaseTrouble {
    /** With less free space than this, SQLite may fail to make its -wal and -shm files. */
    const val LOW_SPACE = 16L shl 20

    /** True when trying again later can work: the storage is full, busy or not readable now; the file itself is not reported as damaged. */
    fun isPassing(e: Throwable): Boolean = generateSequence(e) { it.cause }.take(8).any {
        it is SQLiteFullException || it is SQLiteDiskIOException || it is SQLiteCantOpenDatabaseException ||
            it is SQLiteDatabaseLockedException || it is SQLiteTableLockedException ||
            it is SQLiteReadOnlyDatabaseException || it is SQLiteOutOfMemoryException
    }

    fun isFull(e: Throwable, freeBytes: Long): Boolean =
        generateSequence(e) { it.cause }.take(8).any { it is SQLiteFullException } || freeBytes in 0 until LOW_SPACE
}

/**
 * How long a failure that can pass is waited for: as long as the storage is full (the list must not be thrown away
 * for that), otherwise [tries] times. [onFull] is called once, when the wait for free space begins.
 */
class OpenWait(
    private val tries: Int = 5,
    private val freeBytes: () -> Long = { -1 },
    private val onFull: () -> Unit = {},
    private val sleep: (Long) -> Unit = { Thread.sleep(it) },
) {
    private var told = false

    internal fun <T> until(block: () -> T): T {
        var failed = 0
        while (true) {
            try {
                return block()
            } catch (e: Exception) {
                if (!DatabaseTrouble.isPassing(e)) throw e
                if (DatabaseTrouble.isFull(e, freeBytes())) {
                    if (!told) { told = true; onFull() }
                    sleep(FULL_MS)
                } else {
                    if (++failed >= tries) throw e
                    sleep(RETRY_MS * failed)
                }
            }
        }
    }

    private companion object {
        const val FULL_MS = 3_000L
        const val RETRY_MS = 300L
    }
}
