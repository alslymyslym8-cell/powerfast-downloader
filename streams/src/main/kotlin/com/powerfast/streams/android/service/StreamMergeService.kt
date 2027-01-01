package com.powerfast.streams.android.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.powerfast.streams.android.R
import java.util.concurrent.atomic.AtomicInteger

/**
 * Hook the stream engine calls around every remux/merge. The lead may replace the default
 * [ForegroundMergeHost] with one that runs the step inside the downloads service's own foreground
 * service (ADR-005: `mediaProcessing` on Android 15+, `dataSync` below).
 */
interface MergeHost {
    suspend fun <T> run(label: String, block: suspend () -> T): T
}

/** Runs the step without any host (tests, or when the caller already holds a suitable foreground service). */
object InlineMergeHost : MergeHost {
    override suspend fun <T> run(label: String, block: suspend () -> T): T = block()
}

/**
 * Keeps [StreamMergeService] in the foreground while at least one merge runs. If Android refuses the
 * start (background start limits, Android 12+), the step still runs inline and the refusal is logged.
 */
class ForegroundMergeHost(private val context: Context) : MergeHost {
    override suspend fun <T> run(label: String, block: suspend () -> T): T {
        val started = StreamMergeService.acquire(context, label)
        try {
            return block()
        } finally {
            if (started) StreamMergeService.release(context)
        }
    }
}

/**
 * Foreground service for merging (ADR-005 row "Mux": FGS `mediaProcessing` on Android 15+, `dataSync` on
 * Android 10–14). Android 15 gives `mediaProcessing` 6 h per 24 h; [onTimeout] stops the service in time.
 */
class StreamMergeService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            if (active.get() <= 0) {
                ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            return START_NOT_STICKY
        }
        val label = intent?.getStringExtra(EXTRA_LABEL) ?: getString(R.string.pf_streams_merge_title)
        ensureChannel(this)
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(getString(R.string.pf_streams_merge_title))
            .setContentText(label)
            .setOngoing(true)
            .setProgress(0, 0, true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .build()
        try {
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, foregroundType())
        } catch (e: Exception) {
            // Android 14/15 can refuse here (mediaProcessing budget used up, type not allowed, background start):
            // never crash the app; the merge runs inline in the engine and goes on without the service
            // (audit ANDROID-4, bug-streams 0.3.0 and audit STATIC-3: one guard).
            Log.w(TAG, "startForeground refused (${e.javaClass.simpleName}); merging without the merge service")
            stopSelf()
        }
        return START_NOT_STICKY
    }

    /** Android 15: the `mediaProcessing` time budget ran out; stop within seconds (the step itself is re-runnable). */
    override fun onTimeout(startId: Int, fgsType: Int) {
        Log.w(TAG, "mediaProcessing time limit reached; stopping the merge service")
        timedOut = true
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    companion object {
        private const val TAG = "PfStreamMerge"
        const val CHANNEL_ID = "pf_streams_merge"
        const val NOTIFICATION_ID = 0x5f5e
        private const val ACTION_START = "com.powerfast.streams.MERGE_START"
        private const val ACTION_STOP = "com.powerfast.streams.MERGE_STOP"
        private const val EXTRA_LABEL = "label"

        private val active = AtomicInteger()

        /** True after Android 15 ended the service for the mediaProcessing budget; the lead may re-run later. */
        @Volatile var timedOut: Boolean = false
            private set

        /** ADR-005: mediaProcessing on API 35+, dataSync on API 29–34, untyped below. */
        fun foregroundType(): Int = when {
            Build.VERSION.SDK_INT >= 35 -> ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING
            Build.VERSION.SDK_INT >= 29 -> ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            else -> 0
        }

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT < 26) return
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, context.getString(R.string.pf_streams_merge_channel), NotificationManager.IMPORTANCE_LOW),
                )
            }
        }

        /** @return true if the service was asked to start in the foreground. */
        fun acquire(context: Context, label: String): Boolean {
            active.incrementAndGet()
            return try {
                val i = Intent(context, StreamMergeService::class.java).setAction(ACTION_START).putExtra(EXTRA_LABEL, label)
                ContextCompat.startForegroundService(context, i)
                true
            } catch (e: Exception) {
                val refused = e.javaClass.simpleName == "ForegroundServiceStartNotAllowedException"
                Log.w(TAG, if (refused) "foreground start not allowed now; merging inline" else "merge service start failed", e)
                active.decrementAndGet()
                false
            }
        }

        fun release(context: Context) {
            if (active.decrementAndGet() <= 0) {
                active.set(0)
                runCatching { context.startService(Intent(context, StreamMergeService::class.java).setAction(ACTION_STOP)) }
            }
        }
    }
}
