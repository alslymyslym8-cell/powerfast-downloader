package com.powerfast.downloader.spikes.s2

import android.app.Service
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.Process
import android.os.SystemClock
import android.provider.MediaStore
import androidx.core.app.ServiceCompat
import com.powerfast.core.engine.CheckpointTiming
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.journal.Journal
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.storage.Storage
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.downloader.spikes.common.Notifications
import com.powerfast.downloader.spikes.common.Targets
import okhttp3.OkHttpClient
import java.io.File
import java.util.Properties
import java.util.concurrent.atomic.AtomicLong

/** Files shared between the UI process and the :s2worker process. */
object S2Files {
    fun dir(c: Context) = File(c.filesDir, "s2").apply { mkdirs() }
    fun progress(c: Context) = File(dir(c), "progress.properties")
    /** One line per checkpoint of the task, all runs: seq,cause,syncMicros,tailCrcMicros,commitMicros,totalMicros. */
    fun checkpoints(c: Context, task: String) = File(dir(c), "ckpt_$task.txt")

    /** Wall time of each run of the task (key = run start, value = ms so far), rewritten every 250 ms by the worker. */
    fun wallTimes(c: Context, task: String) = File(dir(c), "wall_$task.properties")
    fun dataFile(c: Context) = File(dir(c), "data.bin")
    fun fileJournalDir(c: Context) = File(dir(c), "journal")

    fun readProps(f: File): Properties = Properties().apply { if (f.exists()) f.inputStream().use { load(it) } }

    fun writeProps(f: File, p: Properties) {
        val tmp = File(f.parentFile, f.name + ".tmp")
        tmp.outputStream().use { p.store(it, null) }
        tmp.renameTo(f)
    }
}

/**
 * Runs one :core download in its own process so the UI can SIGKILL it. Extras: url, task, backend
 * (file | mediastore | saf), uri (for content back-ends), journal (sqlite | file).
 */
class S2WorkerService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(
            this, 2, Notifications.build(this, "S2 worker", "Downloading (journal durability test)"),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        val url = intent.getStringExtra("url")
        val task = intent.getStringExtra("task")
        if (url == null || task == null) {
            // IR-10 #21: never stay in the foreground with no work
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        val backend = intent.getStringExtra("backend") ?: "file"
        val uri = intent.getStringExtra("uri")?.let(Uri::parse)
        val journalType = intent.getStringExtra("journal") ?: "sqlite"
        val ckpt = S2Checkpoint.fromExtras(intent)
        Thread({ runDownload(url, task, backend, uri, journalType, ckpt) }, "s2-worker").start()
        return START_NOT_STICKY
    }

    private fun runDownload(url: String, task: String, backend: String, uri: Uri?, journalType: String, ckpt: S2Checkpoint) {
        val runStart = SystemClock.elapsedRealtime()
        val props = java.util.Properties()
        val received = AtomicLong()
        val committed = AtomicLong()
        val ckptCount = AtomicLong()
        val ckptSum = AtomicLong()
        val ckptSyncCommitSum = AtomicLong()
        val runSyncCommit = java.util.Collections.synchronizedList(ArrayList<Long>())
        val wallFile = S2Files.wallTimes(this, task)
        val wall = S2Files.readProps(wallFile)
        val wallKey = "r${System.currentTimeMillis()}_$runStart" // unique per run, across reboots too
        fun publish(status: String, message: String = "") {
            synchronized(props) {
                val elapsed = SystemClock.elapsedRealtime() - runStart
                // Per-download wall time across runs: a SIGKILL loses at most the last 250 ms of a run.
                wall[wallKey] = elapsed.toString()
                S2Files.writeProps(wallFile, wall)
                props["task"] = task
                props["pid"] = Process.myPid().toString()
                props["runStartElapsed"] = runStart.toString()
                props["status"] = status
                props["message"] = message
                props["received"] = received.get().toString()
                props["committed"] = committed.get().toString()
                props["ckptCount"] = ckptCount.get().toString()
                props["ckptSumMicros"] = ckptSum.get().toString()
                props["ckptSyncCommitSumMicros"] = ckptSyncCommitSum.get().toString()
                props["runCheckpointP95Micros"] = S2Stats.p95(synchronized(runSyncCommit) { runSyncCommit.toList() }).toString()
                props["runCheckpointCostFraction"] = "%.4f".format(java.util.Locale.ROOT, ckptSyncCommitSum.get() / 1000.0 / elapsed.coerceAtLeast(1))
                props["checkpointTrigger"] = ckpt.label
                props["runElapsedMs"] = elapsed.toString()
                S2Files.writeProps(S2Files.progress(this), props)
            }
        }
        var storage: Storage? = null
        var completed = false
        try {
            storage = when (backend) {
                "file" -> FileChannelStorage.open(S2Files.dataFile(this))
                else -> {
                    val t = Targets.reopen(this, backend, uri ?: error("uri missing")) ?: error("cannot open $uri")
                    FileChannelStorage(t.channel, t.readChannel) { t.close() }
                }
            }
            val journal: Journal = if (journalType == "sqlite") SqliteJournal(this, task) else FileJournal(S2Files.fileJournalDir(this), task)
            props["journalInfo"] = if (journal is SqliteJournal) "sqlite journal_mode=${journal.journalMode} synchronous=${journal.synchronousMode}" else "file journal (two slots, force(true))"
            props["journalSyncFull"] = if (journal is SqliteJournal) journal.isSynchronousFull.toString() else "n/a"
            props["resumedFrom"] = (journal.load()?.committedBytes ?: 0L).toString()
            props["resumedAtElapsed"] = SystemClock.elapsedRealtime().toString()
            committed.set(props["resumedFrom"].toString().toLong())
            publish("RUNNING")
            val ckptFile = S2Files.checkpoints(this, task)
            // The listener must reach the engine: without it the first device run reported committed = start and
            // checkpoint cost 0 (S2 SM-T970, finding 2).
            val listener = object : DownloadListener {
                override fun onCheckpointTiming(timing: CheckpointTiming) {
                    ckptCount.incrementAndGet()
                    ckptSum.addAndGet(timing.totalMicros)
                    ckptSyncCommitSum.addAndGet(timing.syncCommitMicros)
                    runSyncCommit += timing.syncCommitMicros
                    // Written after the timed part: this file I/O is not counted as checkpoint cost.
                    ckptFile.appendText("${timing.seq},${timing.cause},${timing.syncMicros},${timing.tailCrcMicros},${timing.commitMicros},${timing.totalMicros}\n")
                }

                override fun onProgress(committedOrWritten: Long, total: Long) {
                    committed.set(committedOrWritten)
                }
            }
            val counting = CountingTransport(OkHttpTransport(OkHttpClient()), received)
            val ticker = Thread {
                while (true) {
                    try { Thread.sleep(250) } catch (_: InterruptedException) { return@Thread }
                    publish("RUNNING")
                }
            }.apply { isDaemon = true; start() }
            val config = DownloadConfig(checkpointIntervalMs = ckpt.intervalMs, checkpointEveryBytes = ckpt.everyBytes)
            val r = SegmentedDownloader(task, url, counting, storage, journal, config, listener).run()
            ticker.interrupt() // the ticker does no file I/O on a shared channel, so interrupting it is safe
            completed = r.status == DownloadStatus.COMPLETE
            if (completed) {
                // Per download (all runs): p95 and cost of fdatasync + journal commit over the download's wall time.
                val d = S2Stats.forTask(this, task)
                synchronized(props) {
                    props["dlCheckpointP95Micros"] = d.p95SyncCommitMicros.toString()
                    props["dlCheckpointCostFraction"] = "%.4f".format(java.util.Locale.ROOT, d.costFraction)
                    props["dlCheckpointP95MicrosInclCrc"] = d.p95TotalMicros.toString()
                    props["dlCheckpointCostFractionInclCrc"] = "%.4f".format(java.util.Locale.ROOT, d.costFractionInclCrc)
                    props["dlCheckpoints"] = d.checkpoints.toString()
                    props["dlCheckpointsByBytes"] = d.byBytes.toString()
                    props["dlCheckpointsByTime"] = d.byTime.toString()
                    props["dlWallMs"] = d.wallMs.toString()
                }
            }
            publish(r.status.name, r.message ?: "")
        } catch (t: Throwable) {
            publish("FAILED", "${t.javaClass.simpleName}: ${t.message}")
        } finally {
            try { storage?.close() } catch (_: Exception) { }
            if (completed && backend == "mediastore" && uri != null) publishMediaStoreEntry(uri)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }
}

/** IR-10 #22: a finished MediaStore download leaves the pending state, so the system does not remove it after ~7 days. */
private fun android.content.Context.publishMediaStoreEntry(uri: Uri) {
    if (Build.VERSION.SDK_INT < 29) return
    try {
        contentResolver.update(uri, ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }, null, null)
    } catch (_: Exception) {
        // best effort; the S2 result already holds the SHA-256 check
    }
}

/** Counts body bytes as the engine reads them (for re-download estimates). */
private class CountingTransport(
    private val inner: com.powerfast.core.transport.Transport,
    private val counter: AtomicLong,
) : com.powerfast.core.transport.Transport {
    override fun newCall(request: com.powerfast.core.transport.TransportRequest): com.powerfast.core.transport.TransportCall {
        val call = inner.newCall(request)
        return object : com.powerfast.core.transport.TransportCall {
            override fun execute(): com.powerfast.core.transport.TransportResponse {
                val r = call.execute()
                val counted = object : java.io.FilterInputStream(r.body) {
                    override fun read(b: ByteArray, off: Int, len: Int): Int = super.read(b, off, len).also { if (it > 0) counter.addAndGet(it.toLong()) }
                }
                return r.withBody(counted)
            }

            override fun cancel() = call.cancel()
        }
    }
}

/** Checkpoint trigger chosen in S2: time only (2 s), or time OR bytes (2 s or 16 MiB), both configurable. */
data class S2Checkpoint(val mode: String, val intervalMs: Long, val everyBytes: Long) {
    val label: String get() = if (mode == TIME) "time-only ${intervalMs} ms" else "time-or-bytes ${intervalMs} ms or ${everyBytes / (1024 * 1024)} MiB"

    fun putExtras(i: Intent): Intent = i.putExtra("ckptMode", mode).putExtra("ckptIntervalMs", intervalMs).putExtra("ckptEveryBytes", everyBytes)

    companion object {
        const val TIME = "time"
        const val TIME_OR_BYTES = "time-or-bytes"
        const val DEFAULT_INTERVAL_MS = 2_000L
        const val DEFAULT_EVERY_BYTES = 16L * 1024 * 1024

        fun of(mode: String, intervalMs: Long = DEFAULT_INTERVAL_MS, everyMiB: Long = DEFAULT_EVERY_BYTES shr 20): S2Checkpoint =
            S2Checkpoint(mode, intervalMs.coerceAtLeast(1), if (mode == TIME) 0L else everyMiB.coerceAtLeast(1) shl 20)

        fun fromExtras(i: Intent): S2Checkpoint {
            val mode = i.getStringExtra("ckptMode") ?: TIME_OR_BYTES
            return S2Checkpoint(
                mode,
                i.getLongExtra("ckptIntervalMs", DEFAULT_INTERVAL_MS).coerceAtLeast(1),
                if (mode == TIME) 0L else i.getLongExtra("ckptEveryBytes", DEFAULT_EVERY_BYTES),
            )
        }
    }
}

/** Per-download checkpoint statistics from the files both processes share. */
object S2Stats {
    data class Download(
        val checkpoints: Int,
        val byTime: Int,
        val byBytes: Int,
        val p95SyncCommitMicros: Long,
        val p95TotalMicros: Long,
        val syncCommitSumMicros: Long,
        val totalSumMicros: Long,
        val wallMs: Long,
    ) {
        /** fdatasync + journal commit ÷ wall time (the S2 criterion: ≤ 5 %). */
        val costFraction: Double get() = syncCommitSumMicros / 1000.0 / wallMs.coerceAtLeast(1)
        val costFractionInclCrc: Double get() = totalSumMicros / 1000.0 / wallMs.coerceAtLeast(1)
    }

    fun p95(v: List<Long>): Long {
        if (v.isEmpty()) return 0
        val s = v.sorted()
        return s[((s.size - 1) * 95) / 100]
    }

    fun forTask(c: Context, task: String): Download {
        val f = S2Files.checkpoints(c, task)
        // A line cut by SIGKILL has fewer fields and is skipped.
        val lines = if (f.exists()) f.readLines().map { it.trim().split(',') }.filter { it.size == 6 && it[5].toLongOrNull() != null } else emptyList()
        val syncCommit = lines.mapNotNull { l -> val s = l[2].toLongOrNull(); val m = l[4].toLongOrNull(); if (s != null && m != null) s + m else null }
        val total = lines.map { it[5].toLong() }
        val wall = S2Files.readProps(S2Files.wallTimes(c, task)).values.sumOf { it.toString().toLongOrNull() ?: 0L }
        return Download(
            checkpoints = lines.size,
            byTime = lines.count { it[1] == "TIME" },
            byBytes = lines.count { it[1] == "BYTES" },
            p95SyncCommitMicros = p95(syncCommit),
            p95TotalMicros = p95(total),
            syncCommitSumMicros = syncCommit.sum(),
            totalSumMicros = total.sum(),
            wallMs = wall,
        )
    }
}

/** Reads the task's journal from the controller (UI) process — only while no worker runs. */
object S2JournalReader {
    /** Committed bytes in the journal now, or 0 if there is none. */
    fun committed(c: Context, journalType: String, task: String): Long = if (journalType == "sqlite") {
        val j = SqliteJournal(c, task)
        try {
            j.load()?.committedBytes ?: 0L
        } finally {
            j.close()
        }
    } else {
        FileJournal(S2Files.fileJournalDir(c), task).load()?.committedBytes ?: 0L
    }
}
