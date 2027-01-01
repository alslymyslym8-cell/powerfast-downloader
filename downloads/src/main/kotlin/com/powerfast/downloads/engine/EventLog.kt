package com.powerfast.downloads.engine

import com.powerfast.core.util.Redactor
import com.powerfast.downloads.db.EventDao
import com.powerfast.downloads.db.EventEntity
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Structured event log (AR-09, Database_Design §4.8 `event_log`): a capped ring of redacted events, written in
 * batches on its own thread so no engine thread waits for it. Messages pass [Redactor.redact] before storage:
 * cookies, tokens, Authorization values and URL credentials never reach the table.
 */
internal class EventLog(private val dao: EventDao) {
    enum class Level { INFO, WARN, ERROR }

    private val pending = ConcurrentLinkedQueue<EventEntity>()
    private val scheduled = AtomicBoolean(false)
    private val writer = Executors.newSingleThreadExecutor { r -> Thread(r, "pf-events").apply { isDaemon = true } }
    private var sincePrune = 0

    fun log(taskId: Long?, level: Level, code: String, message: String? = null, maxLength: Int = MAX_MESSAGE) {
        pending += EventEntity(
            time = System.currentTimeMillis(),
            taskId = taskId,
            level = level.name,
            code = code.take(40),
            message = Redactor.redact(message.orEmpty()).take(maxLength),
        )
        if (scheduled.compareAndSet(false, true)) writer.execute(Runnable { flush() })
    }

    fun info(taskId: Long?, code: String, message: String? = null) = log(taskId, Level.INFO, code, message)
    fun warn(taskId: Long?, code: String, message: String? = null) = log(taskId, Level.WARN, code, message)
    fun error(taskId: Long?, code: String, message: String? = null) = log(taskId, Level.ERROR, code, message)

    /** Waits until queued events are written (diagnostic export, tests). */
    fun sync() {
        writer.submit(Runnable { flush() }).get()
    }

    /** Removes every event of a private download, also the ones still waiting to be written. */
    fun forget(taskId: Long) {
        writer.execute { flush(); runCatching { dao.deleteFor(taskId) } }
    }

    fun recent(limit: Int): List<EventEntity> {
        sync()
        return dao.recent(limit)
    }

    private fun flush() {
        scheduled.set(false)
        val batch = ArrayList<EventEntity>()
        while (true) batch += pending.poll() ?: break
        if (batch.isEmpty()) return
        try {
            dao.insertAll(batch)
            sincePrune += batch.size
            if (sincePrune >= PRUNE_EVERY) {
                dao.prune(KEEP)
                sincePrune = 0
            }
        } catch (e: Exception) {
            // diagnostics must never break downloads
        }
    }

    companion object {
        const val KEEP = 5_000
        const val PRUNE_EVERY = 200
        const val MAX_MESSAGE = 500
        /** A discovery report (already redacted by :discovery) may be longer. */
        const val MAX_REPORT = 16 * 1024
    }
}
