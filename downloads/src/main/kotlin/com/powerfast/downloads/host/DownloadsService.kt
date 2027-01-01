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
        // Promote before opening the runtime or resolving actions for the full notification.
        val promoted = try {
            val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC else 0
            ServiceCompat.startForeground(this, Notifier.FOREGROUND_ID, minimalNotification(), type)
            true
        } catch (_: Exception) {
            false
        }
        val rt = try {
            Downloads.runtime(this)
        } catch (_: Exception) {
            null
        }
        if (!promoted) {
            rt?.hosts?.onForegroundStartFailed()
            stopSelf(startId)
            return START_NOT_STICKY
        }
        if (rt == null) {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        runCatching { rt.notifier.updateForeground(rt.activeCount(), 0) }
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
            if (nm.getNotificationChannel(Notifier.CH_SERVICE) == null) {
                nm.createNotificationChannel(android.app.NotificationChannel(Notifier.CH_SERVICE, getString(com.powerfast.downloads.R.string.pf_channel_service), android.app.NotificationManager.IMPORTANCE_LOW))
            }
        }
        return android.app.Notification.Builder(this, Notifier.CH_SERVICE)
            .setContentTitle(getString(com.powerfast.downloads.R.string.pf_service_title))
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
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
