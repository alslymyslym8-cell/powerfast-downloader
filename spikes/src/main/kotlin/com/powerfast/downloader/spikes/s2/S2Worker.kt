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
    fun checkpoints(c: Context, task: String) = File(dir(c), "ckpt_$task.txt")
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
        Thread({ runDownload(url, task, backend, uri, journalType) }, "s2-worker").start()
        return START_NOT_STICKY
    }

    private fun runDownload(url: String, task: String, backend: String, uri: Uri?, journalType: String) {
        val runStart = SystemClock.elapsedRealtime()
        val props = java.util.Properties()
        val received = AtomicLong()
        val committed = AtomicLong()
        val ckptCount = AtomicLong()
        val ckptSum = AtomicLong()
        fun publish(status: String, message: String = "") {
            synchronized(props) {
                props["task"] = task
                props["pid"] = Process.myPid().toString()
                props["runStartElapsed"] = runStart.toString()
                props["status"] = status
                props["message"] = message
                props["received"] = received.get().toString()
                props["committed"] = committed.get().toString()
                props["ckptCount"] = ckptCount.get().toString()
                props["ckptSumMicros"] = ckptSum.get().toString()
                props["runElapsedMs"] = (SystemClock.elapsedRealtime() - runStart).toString()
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
            val listener = object : DownloadListener {
                override fun onCheckpoint(seq: Long, latencyMicros: Long) {
                    ckptCount.incrementAndGet()
                    ckptSum.addAndGet(latencyMicros)
                    ckptFile.appendText("$latencyMicros\n")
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
            val r = SegmentedDownloader(task, url, counting, storage, journal, DownloadConfig(checkpointIntervalMs = 2_000)).run()
            ticker.interrupt() // the ticker does no file I/O on a shared channel, so interrupting it is safe
            completed = r.status == DownloadStatus.COMPLETE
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
