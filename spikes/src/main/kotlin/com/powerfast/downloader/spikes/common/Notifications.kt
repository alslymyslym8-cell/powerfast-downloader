package com.powerfast.downloader.spikes.common

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat

object Notifications {
    const val CHANNEL = "spikes"

    fun ensureChannel(c: Context) {
        val nm = c.getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(NotificationChannel(CHANNEL, "Spike runs", NotificationManager.IMPORTANCE_LOW))
        }
    }

    fun build(c: Context, title: String, text: String, progress: Int = -1): Notification {
        ensureChannel(c)
        val b = NotificationCompat.Builder(c, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
        if (progress in 0..100) b.setProgress(100, progress, false)
        return b.build()
    }
}
