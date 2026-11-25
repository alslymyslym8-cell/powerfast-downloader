package com.powerfast.downloads.host

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.ServiceCompat
import com.powerfast.downloads.Downloads
import com.powerfast.downloads.notify.Notifier

/**
 * Foreground service of type dataSync (ADR-005; FOREGROUND_SERVICE_DATA_SYNC on Android 14+) that hosts
 * the download queue. Android 15+: [onTimeout] at the dataSync limit checkpoints (the engines stop through
 * their pause path, which commits the journal), stops within the allowed seconds, and hands over to a job
 * plus a one-tap "Continue" notification.
 */
class DownloadsService : Service(), HostManager.Host {
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var attached = false

    override val isForegroundService: Boolean get() = true

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Audit ENGINE-14 (STATIC): after startForegroundService() the service must reach startForeground() before it
        // stops, or the system crashes the app ("did not then call startForeground"). So nothing that can throw (the
        // runtime, the full notification) may come before it: a minimal notification is the fallback, and the call
        // itself is attempted even when the runtime cannot be built. Needs an emulator check (API 26, 31, 34, 35).
        val rt = try {
            Downloads.runtime(this)
        } catch (e: Exception) {
            null
        }
        val notification = try {
            rt!!.notifier.foreground(rt.activeCount(), 0)
        } catch (e: Exception) {
            minimalNotification()
        }
        try {
            val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0
            ServiceCompat.startForeground(this, Notifier.FOREGROUND_ID, notification, type)
        } catch (e: Exception) {
            // Restricted start (ForegroundServiceStartNotAllowedException, SecurityException for a missing type
            // permission): the call was made, so stopping is safe now; a job takes over.
            rt?.hosts?.onForegroundStartFailed()
            stopSelf()
            return START_NOT_STICKY
        }
        if (rt == null) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        rt.notifier.clearContinueNotice()
        if (!attached) {
            attached = true
            rt.hosts.attach(this)
        }
        return START_STICKY
    }

    /** A notification that needs nothing but a channel, for the start path when the normal one cannot be built. */
    private fun minimalNotification(): android.app.Notification {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(android.app.NotificationManager::class.java)
            if (nm.getNotificationChannel(Notifier.CH_PROGRESS) == null) {
                nm.createNotificationChannel(android.app.NotificationChannel(Notifier.CH_PROGRESS, "Downloads", android.app.NotificationManager.IMPORTANCE_LOW))
            }
        }
        return androidx.core.app.NotificationCompat.Builder(this, Notifier.CH_PROGRESS)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    override fun release() {
        main.post {
            if (attached) {
                attached = false
                Downloads.runtime(this).hosts.detach(this)
            }
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    /** Android 15+: the dataSync time limit was reached. Must stop within a few seconds. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        val rt = Downloads.runtime(this)
        if (attached) {
            attached = false
            rt.hosts.onForegroundTimeout(this)
        }
        rt.notifier.continueNotice()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        if (attached) {
            attached = false
            Downloads.runtime(this).hosts.detach(this)
        }
        super.onDestroy()
    }
}
