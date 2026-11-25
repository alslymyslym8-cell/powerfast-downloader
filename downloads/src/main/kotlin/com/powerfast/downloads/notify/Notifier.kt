package com.powerfast.downloads.notify

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.powerfast.downloads.R
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.model.DownloadState

/**
 * Notifications (C-0136 service notification, C-0139 per download, C-0142 channels, C-0151 finished/failed).
 * POST_NOTIFICATIONS is asked for by the UI; if it is denied every post is skipped quietly and the
 * foreground service still runs (its notification is then hidden by the system).
 */
internal class Notifier(private val context: Context) {
    private val nm = NotificationManagerCompat.from(context)

    /** C-0151: switches for the finished / failed notifications (set by the runtime). */
    @Volatile var showFinished: () -> Boolean = { true }
    @Volatile var showFailed: () -> Boolean = { true }

    fun ensureChannels() {
        if (Build.VERSION.SDK_INT < 26) return
        val sys = context.getSystemService(NotificationManager::class.java)
        sys.createNotificationChannel(
            NotificationChannel(CH_PROGRESS, context.getString(R.string.pf_channel_downloads), NotificationManager.IMPORTANCE_LOW).apply {
                description = context.getString(R.string.pf_channel_downloads_desc)
                setShowBadge(false)
            },
        )
        sys.createNotificationChannel(
            NotificationChannel(CH_FINISHED, context.getString(R.string.pf_channel_finished), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = context.getString(R.string.pf_channel_finished_desc)
            },
        )
    }

    private fun allowed(): Boolean =
        (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            nm.areNotificationsEnabled()

    @SuppressLint("MissingPermission")
    private fun post(tag: String?, id: Int, n: Notification) {
        if (!allowed()) return
        try {
            nm.notify(tag, id, n)
        } catch (e: SecurityException) {
            // permission revoked between the check and the post
        }
    }

    private fun launchIntent(): PendingIntent? {
        val i = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return PendingIntent.getActivity(context, 0, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun action(action: String, id: Long): PendingIntent {
        val i = Intent(context, NotificationActionReceiver::class.java).setAction(action).putExtra(NotificationActionReceiver.EXTRA_ID, id)
        return PendingIntent.getBroadcast(context, (action.hashCode() * 31) xor id.toInt(), i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    /** The foreground-service notification, also the group summary of the per-download notifications. */
    fun foreground(active: Int, bytesPerSecond: Long): Notification {
        ensureChannels()
        val text = if (active == 0) context.getString(R.string.pf_service_idle)
        else context.getString(R.string.pf_service_text, active, speed(bytesPerSecond))
        return NotificationCompat.Builder(context, CH_PROGRESS)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(context.getString(R.string.pf_service_title))
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setGroup(GROUP)
            .setGroupSummary(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(launchIntent())
            .build()
    }

    fun updateForeground(active: Int, bytesPerSecond: Long) {
        post(null, FOREGROUND_ID, foreground(active, bytesPerSecond))
    }

    fun progress(t: TaskEntity, state: DownloadState, downloaded: Long, bytesPerSecond: Long) {
        ensureChannels()
        val total = t.totalBytes
        val b = NotificationCompat.Builder(context, CH_PROGRESS)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(t.displayName)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setGroup(GROUP)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setContentIntent(launchIntent())
        when (state) {
            DownloadState.WAITING_NETWORK -> b.setContentText(context.getString(R.string.pf_state_waiting))
            DownloadState.WAITING_WIFI -> b.setContentText(context.getString(R.string.pf_state_waiting_wifi))
            DownloadState.RETRYING -> b.setContentText(context.getString(R.string.pf_state_retrying))
            DownloadState.VERIFYING -> b.setContentText(context.getString(R.string.pf_state_verifying)).setProgress(0, 0, true)
            else -> {
                if (total != null && total > 0) {
                    val pct = (downloaded * 100 / total).toInt().coerceIn(0, 100)
                    b.setProgress(100, pct, false)
                    b.setContentText("$pct% · ${size(downloaded)} / ${size(total)} · ${speed(bytesPerSecond)}")
                } else {
                    b.setProgress(0, 0, true)
                    b.setContentText("${size(downloaded)} · ${speed(bytesPerSecond)}")
                }
            }
        }
        if (state == DownloadState.PAUSED) {
            b.addAction(0, context.getString(R.string.pf_action_resume), action(NotificationActionReceiver.ACTION_RESUME, t.id))
        } else {
            b.addAction(0, context.getString(R.string.pf_action_pause), action(NotificationActionReceiver.ACTION_PAUSE, t.id))
        }
        b.addAction(0, context.getString(R.string.pf_action_cancel), action(NotificationActionReceiver.ACTION_CANCEL, t.id))
        post(TAG_TASK, t.id.toInt(), b.build())
    }

    fun cancelProgress(id: Long) {
        nm.cancel(TAG_TASK, id.toInt())
    }

    fun cancelAll(id: Long) {
        nm.cancel(TAG_TASK, id.toInt())
        nm.cancel(TAG_DONE, id.toInt())
    }

    fun completed(t: TaskEntity, uri: String?, mime: String?) {
        ensureChannels()
        cancelProgress(t.id)
        if (!showFinished()) return
        val b = NotificationCompat.Builder(context, CH_FINISHED)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(context.getString(R.string.pf_done_title))
            .setContentText(t.displayName)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
        val open = uri?.let { openIntent(it, mime, t.id) }
        if (open != null) {
            b.setContentIntent(open)
            b.addAction(0, context.getString(R.string.pf_action_open), open)
        } else {
            b.setContentIntent(launchIntent())
        }
        post(TAG_DONE, t.id.toInt(), b.build())
    }

    fun failed(t: TaskEntity, detail: String?) {
        ensureChannels()
        cancelProgress(t.id)
        if (!showFailed()) return
        val b = NotificationCompat.Builder(context, CH_FINISHED)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(context.getString(R.string.pf_failed_title))
            .setContentText(listOfNotNull(t.displayName, detail).joinToString(" — "))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setContentIntent(launchIntent())
            .addAction(0, context.getString(R.string.pf_action_retry), action(NotificationActionReceiver.ACTION_RETRY, t.id))
        post(TAG_DONE, t.id.toInt(), b.build())
    }

    /** After the Android 15 dataSync limit: one tap brings the app forward, which resets the limit (ADR-005). */
    fun continueNotice() {
        ensureChannels()
        val b = NotificationCompat.Builder(context, CH_FINISHED)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(context.getString(R.string.pf_continue_title))
            .setContentText(context.getString(R.string.pf_continue_text))
            .setAutoCancel(true)
            .setContentIntent(launchIntent())
        post(TAG_FGS, CONTINUE_ID, b.build())
    }

    /** Exact alarms are not allowed (Android 12+ grant missing): scheduled starts may be late; one tap opens the grant screen. */
    fun inexactAlarmNotice() {
        ensureChannels()
        val intent = if (Build.VERSION.SDK_INT >= 31) {
            Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            null
        }
        val pi = intent?.let { PendingIntent.getActivity(context, ALARM_ID, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT) }
        val b = NotificationCompat.Builder(context, CH_FINISHED)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(context.getString(R.string.pf_alarm_inexact_title))
            .setContentText(context.getString(R.string.pf_alarm_inexact_text))
            .setStyle(NotificationCompat.BigTextStyle().bigText(context.getString(R.string.pf_alarm_inexact_text)))
            .setAutoCancel(true)
            .setContentIntent(pi ?: launchIntent())
        post(TAG_FGS, ALARM_ID, b.build())
    }

    fun clearContinueNotice() {
        nm.cancel(TAG_FGS, CONTINUE_ID)
    }

    private fun openIntent(uri: String, mime: String?, id: Long): PendingIntent {
        val view = Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(uri), mime ?: "*/*")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val chooser = Intent.createChooser(view, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(context, id.toInt(), chooser, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    companion object {
        const val CH_PROGRESS = "pf_downloads"
        const val CH_FINISHED = "pf_finished"
        const val GROUP = "pf_downloads_group"
        const val FOREGROUND_ID = 0x5046
        const val ALARM_ID = 0x5048
        const val CONTINUE_ID = 0x5047
        private const val TAG_FGS = "pf_service"
        private const val TAG_TASK = "pf_task"
        private const val TAG_DONE = "pf_done"

        fun size(b: Long): String = when {
            b >= 1L shl 30 -> "%.2f GB".format(b / 1073741824.0)
            b >= 1L shl 20 -> "%.1f MB".format(b / 1048576.0)
            b >= 1L shl 10 -> "%.0f KB".format(b / 1024.0)
            else -> "$b B"
        }

        fun speed(bps: Long): String = size(bps) + "/s"
    }
}
