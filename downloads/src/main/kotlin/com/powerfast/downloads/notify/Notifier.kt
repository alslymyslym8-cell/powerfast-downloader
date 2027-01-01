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
import com.powerfast.downloads.vault.PrivateId
import com.powerfast.downloads.r1ac.NotifyCommand
import com.powerfast.downloads.r1ac.NotifyConfig
import com.powerfast.downloads.r1ac.NotifyEvent
import com.powerfast.downloads.r1ac.NotifyRules
import com.powerfast.downloads.r1ac.R1acActions
import com.powerfast.downloads.r1ac.R1acCommandReceiver
import com.powerfast.downloads.r1ac.R1acStore
import com.powerfast.model.DownloadState

/**
 * Notifications (C-0136 service notification, C-0139 per download, C-0142 channels, C-0151 finished/failed).
 * POST_NOTIFICATIONS is asked for by the UI; if it is denied every post is skipped quietly and the
 * foreground service still runs (its notification is then hidden by the system).
 */
internal class Notifier(private val context: Context) {
    private val nm = NotificationManagerCompat.from(context)

    /** The choices of Settings › Notifications (FR-217…FR-220), re-read at most once a second. */
    @Volatile private var cfgCache: NotifyConfig? = null
    @Volatile private var cfgAt = 0L

    internal fun config(): NotifyConfig {
        val now = android.os.SystemClock.elapsedRealtime()
        cfgCache?.let { if (now - cfgAt < 1_000) return it }
        return R1acStore.notifyConfig(context).also { cfgCache = it; cfgAt = now }
    }

    private fun minuteOfDay(): Int {
        val c = java.util.Calendar.getInstance()
        return c.get(java.util.Calendar.HOUR_OF_DAY) * 60 + c.get(java.util.Calendar.MINUTE)
    }

    private fun quiet(c: NotifyConfig): Boolean = NotifyRules.quietNow(c, minuteOfDay())

    private val made = HashSet<String>()

    private fun importanceOf(level: Int): Int = when (NotifyRules.clampImportance(level)) {
        1 -> NotificationManager.IMPORTANCE_MIN
        2 -> NotificationManager.IMPORTANCE_LOW
        3 -> NotificationManager.IMPORTANCE_DEFAULT
        else -> NotificationManager.IMPORTANCE_HIGH
    }

    private fun lockOf(level: Int): Int = when (level) {
        1 -> NotificationCompat.VISIBILITY_PRIVATE
        2 -> NotificationCompat.VISIBILITY_SECRET
        else -> NotificationCompat.VISIBILITY_PUBLIC
    }

    private fun usageOf(stream: String): Int = when (stream) {
        "music" -> android.media.AudioAttributes.USAGE_MEDIA
        "alarm" -> android.media.AudioAttributes.USAGE_ALARM
        "ring" -> android.media.AudioAttributes.USAGE_NOTIFICATION_RINGTONE
        "system" -> android.media.AudioAttributes.USAGE_ASSISTANCE_SONIFICATION
        else -> android.media.AudioAttributes.USAGE_NOTIFICATION
    }

    /**
     * Creates (once) the channel for these choices and returns its id. A channel's sound, vibration and importance
     * are fixed at creation on Android 8+, so each distinct choice has its own id (C-0145, C-0161…C-0166, C-0197).
     */
    private fun channel(base: String, nameRes: Int, descRes: Int, level: Int, sound: String, vibrationMs: Int, stream: String, lock: Int, badge: Boolean): String {
        val id = NotifyRules.channelId(base, level, sound, vibrationMs, stream, lock)
        if (Build.VERSION.SDK_INT < 26) return id
        synchronized(made) {
            if (!made.add(id)) return id
        }
        try {
            val sys = context.getSystemService(NotificationManager::class.java)
            val ch = NotificationChannel(id, context.getString(nameRes), importanceOf(level)).apply {
                description = context.getString(descRes)
                setShowBadge(badge)
                lockscreenVisibility = lockOf(lock)
                val attrs = android.media.AudioAttributes.Builder()
                    .setUsage(usageOf(stream))
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                when (sound) {
                    "none" -> setSound(null, null)
                    "default" -> setSound(android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION), attrs)
                    else -> setSound(runCatching { Uri.parse(sound) }.getOrNull(), attrs)
                }
                if (vibrationMs > 0) {
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, vibrationMs.toLong())
                } else {
                    enableVibration(false)
                }
            }
            sys.createNotificationChannel(ch)
        } catch (e: Exception) {
            synchronized(made) { made.remove(id) }
        }
        return id
    }

    private fun serviceChannel(c: NotifyConfig): String =
        channel(CH_SERVICE, R.string.pf_channel_service, R.string.pf_channel_service_desc, c.serviceImportance, "none", 0, "notification", c.serviceLock, false)

    private fun taskChannel(c: NotifyConfig): String =
        channel(CH_PROGRESS, R.string.pf_channel_downloads, R.string.pf_channel_downloads_desc, c.taskImportance, "none", 0, "notification", c.taskLock, false)

    private fun eventChannel(c: NotifyConfig, e: NotifyEvent): String {
        val q = quiet(c)
        val (name, desc) = when (e) {
            NotifyEvent.FINISHED -> R.string.pf_channel_finished to R.string.pf_channel_finished_desc
            NotifyEvent.FAILED -> R.string.pf_channel_failed to R.string.pf_channel_failed_desc
            NotifyEvent.QUEUED -> R.string.pf_channel_queued to R.string.pf_channel_queued_desc
            NotifyEvent.ALL_DONE -> R.string.pf_channel_all_done to R.string.pf_channel_all_done_desc
            NotifyEvent.INTERCEPT -> R.string.pf_channel_intercept to R.string.pf_channel_intercept_desc
        }
        // Quiet hours (C-0196): no sound, no vibration, no heads-up.
        val level = if (q) minOf(c.eventImportance, 2) else c.eventImportance
        return channel(CH_EVENT + e.code, name, desc, level, NotifyRules.sound(c, e, q), NotifyRules.vibrationMs(c, e, q), c.stream, c.taskLock, true)
    }

    /** Channels for system notices of the app itself (Android 15 limit, alarms): default importance, default sound. */
    private fun noticeChannel(): String =
        channel(CH_NOTICE, R.string.pf_channel_notice, R.string.pf_channel_notice_desc, 3, "default", 0, "notification", 0, false)

    fun ensureChannels() {
        if (Build.VERSION.SDK_INT < 26) return
        cfgCache = null
        val c = config()
        val keep = HashSet<String>()
        keep += serviceChannel(c)
        keep += taskChannel(c)
        keep += noticeChannel()
        for (e in NotifyEvent.entries) keep += eventChannel(c, e)
        // Channels of earlier choices (and the two channels of 0.3.0) go away; one that still carries the
        // foreground-service notification cannot be deleted yet and is tried again on the next call.
        try {
            val sys = context.getSystemService(NotificationManager::class.java)
            for (ch in sys.notificationChannels) {
                val id = ch.id
                val ours = id == "pf_downloads" || id == "pf_finished" || id.startsWith(CH_SERVICE + "_") || id.startsWith(CH_PROGRESS + "_") ||
                    id.startsWith(CH_EVENT) || id.startsWith(CH_NOTICE + "_")
                if (ours && id !in keep) runCatching { sys.deleteNotificationChannel(id) }.onSuccess { synchronized(made) { made.remove(id) } }
            }
        } catch (e: Exception) {
            // listing channels failed: nothing to clean
        }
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

    private fun activityAction(action: String, requestCode: Int): PendingIntent? {
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        val i = Intent(action).setComponent(launch.component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(context, requestCode, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun commandIntent(cmd: NotifyCommand): PendingIntent? = when (cmd) {
        NotifyCommand.START_ALL -> R1acCommandReceiver.pending(context, R1acActions.START_ALL)
        NotifyCommand.STOP_ALL -> R1acCommandReceiver.pending(context, R1acActions.STOP_ALL)
        NotifyCommand.EXIT -> R1acCommandReceiver.pending(context, R1acActions.EXIT)
        NotifyCommand.ADD -> activityAction(R1acActions.OPEN_ADD, 0x51)
        NotifyCommand.SETTINGS -> activityAction(R1acActions.OPEN_SETTINGS, 0x52)
        NotifyCommand.BROWSER -> activityAction(R1acActions.OPEN_BROWSER, 0x53)
        NotifyCommand.SCHEDULER -> activityAction(R1acActions.OPEN_SCHEDULER, 0x54)
    }

    private fun commandLabel(cmd: NotifyCommand, names: Boolean): String {
        if (!names) {
            return when (cmd) {
                NotifyCommand.START_ALL -> "\u25B6"
                NotifyCommand.STOP_ALL -> "\u25A0"
                NotifyCommand.ADD -> "+"
                NotifyCommand.SCHEDULER -> "\u23F0"
                NotifyCommand.SETTINGS -> "\u2699"
                NotifyCommand.BROWSER -> "\u25CE"
                NotifyCommand.EXIT -> "\u2715"
            }
        }
        return context.getString(
            when (cmd) {
                NotifyCommand.START_ALL -> R.string.pf_cmd_start_all
                NotifyCommand.STOP_ALL -> R.string.pf_cmd_stop_all
                NotifyCommand.ADD -> R.string.pf_cmd_add
                NotifyCommand.SCHEDULER -> R.string.pf_cmd_scheduler
                NotifyCommand.SETTINGS -> R.string.pf_cmd_settings
                NotifyCommand.BROWSER -> R.string.pf_cmd_browser
                NotifyCommand.EXIT -> R.string.pf_cmd_exit
            },
        )
    }

    /**
     * The foreground-service notification, also the group summary of the per-download notifications.
     * [stats] is the statistics line the user chose (C-0193); the command buttons are the chosen ones (C-0143).
     */
    fun foreground(active: Int, bytesPerSecond: Long, stats: String? = null): Notification {
        val c = config()
        val text = when {
            active == 0 -> context.getString(R.string.pf_service_idle)
            !stats.isNullOrBlank() -> context.getString(R.string.pf_service_text, active, stats)
            else -> context.getString(R.string.pf_service_text, active, speed(bytesPerSecond))
        }
        val b = NotificationCompat.Builder(context, serviceChannel(c))
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(context.getString(R.string.pf_service_title))
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setGroup(GROUP)
            .setGroupSummary(true)
            .setVisibility(lockOf(c.serviceLock))
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(launchIntent())
        for (cmd in NotifyRules.commands(c)) {
            val pi = commandIntent(cmd) ?: continue
            b.addAction(0, commandLabel(cmd, c.showCommandNames), pi)
        }
        return b.build()
    }

    fun updateForeground(active: Int, bytesPerSecond: Long, stats: String? = null) {
        post(null, FOREGROUND_ID, foreground(active, bytesPerSecond, stats))
    }

    fun progress(t: TaskEntity, state: DownloadState, downloaded: Long, bytesPerSecond: Long) {
        val c = config()
        if (!c.progress) {
            // C-0148: the progress-notification toggle hides per-download progress (the service notification stays).
            cancelProgress(t.id)
            return
        }
        val total = t.totalBytes
        val b = NotificationCompat.Builder(context, taskChannel(c))
            .setVisibility(lockOf(c.taskLock))
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(nameOf(t))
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

    /** Private downloads show no name, no address and no picture in notifications. */
    private fun nameOf(t: TaskEntity): String = if (PrivateId.isPrivate(t.publicId)) context.getString(R.string.pf_private_name) else t.displayName

    fun completedPrivate(t: TaskEntity) = completed(t, null, null)

    fun completed(t: TaskEntity, uri: String?, mime: String?) {
        cancelProgress(t.id)
        val c = config()
        if (!NotifyRules.posts(c, NotifyEvent.FINISHED)) return
        val b = NotificationCompat.Builder(context, eventChannel(c, NotifyEvent.FINISHED))
            .setVisibility(lockOf(c.taskLock))
            .setSilent(quiet(c))
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(context.getString(R.string.pf_done_title))
            .setContentText(nameOf(t))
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
        cancelProgress(t.id)
        val c = config()
        if (!NotifyRules.posts(c, NotifyEvent.FAILED)) return
        // C-0434: the help text the user wrote for this site, when there is one.
        val private = PrivateId.isPrivate(t.publicId)
        val siteNote = if (private) null else runCatching { com.powerfast.downloads.r1ac.SiteProfiles.find(R1acStore.siteProfiles(context), t.url)?.note }.getOrNull()
        val body = listOfNotNull(nameOf(t), detail.takeUnless { private }).joinToString(" — ")
        val b = NotificationCompat.Builder(context, eventChannel(c, NotifyEvent.FAILED))
            .setVisibility(lockOf(c.taskLock))
            .setSilent(quiet(c))
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(context.getString(R.string.pf_failed_title))
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(listOfNotNull(body, siteNote).joinToString("\n")))
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_ERROR)
            .setContentIntent(launchIntent())
            .addAction(0, context.getString(R.string.pf_action_retry), action(NotificationActionReceiver.ACTION_RETRY, t.id))
        post(TAG_DONE, t.id.toInt(), b.build())
    }

    /** After the Android 15 dataSync limit: one tap brings the app forward, which resets the limit (ADR-005). */
    fun continueNotice() {
        val b = NotificationCompat.Builder(context, noticeChannel())
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(context.getString(R.string.pf_continue_title))
            .setContentText(context.getString(R.string.pf_continue_text))
            .setAutoCancel(true)
            .setContentIntent(launchIntent())
        post(TAG_FGS, CONTINUE_ID, b.build())
    }

    /** Exact alarms are not allowed (Android 12+ grant missing): scheduled starts may be late; one tap opens the grant screen. */
    fun inexactAlarmNotice() {
        val intent = if (Build.VERSION.SDK_INT >= 31) {
            Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            null
        }
        val pi = intent?.let { PendingIntent.getActivity(context, ALARM_ID, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT) }
        val b = NotificationCompat.Builder(context, noticeChannel())
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(context.getString(R.string.pf_alarm_inexact_title))
            .setContentText(context.getString(R.string.pf_alarm_inexact_text))
            .setStyle(NotificationCompat.BigTextStyle().bigText(context.getString(R.string.pf_alarm_inexact_text)))
            .setAutoCancel(true)
            .setContentIntent(pi ?: launchIntent())
        post(TAG_FGS, ALARM_ID, b.build())
    }

    /** The phone is full, so the download list cannot be opened yet; it opens by itself when there is space again. */
    fun storageFullNotice() {
        val text = context.getString(R.string.pf_storage_full_text)
        val b = NotificationCompat.Builder(context, noticeChannel())
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(context.getString(R.string.pf_storage_full_title))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setContentIntent(launchIntent())
        post(TAG_FGS, STORAGE_ID, b.build())
    }

    /** C-0151 "queued": a download was added and waits for its turn. */
    fun queued(id: Long, name: String) {
        val c = config()
        if (!NotifyRules.posts(c, NotifyEvent.QUEUED)) return
        val b = NotificationCompat.Builder(context, eventChannel(c, NotifyEvent.QUEUED))
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(context.getString(R.string.pf_queued_title))
            .setContentText(name)
            .setVisibility(lockOf(c.taskLock))
            .setSilent(quiet(c))
            .setAutoCancel(true)
            .setTimeoutAfter(20_000)
            .setContentIntent(launchIntent())
        post(TAG_QUEUED, id.toInt(), b.build())
    }

    /** C-0198: every download of the queue has finished. */
    fun allDone(count: Int) {
        val c = config()
        if (!NotifyRules.posts(c, NotifyEvent.ALL_DONE)) return
        val b = NotificationCompat.Builder(context, eventChannel(c, NotifyEvent.ALL_DONE))
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(context.getString(R.string.pf_all_done_title))
            .setContentText(context.getString(R.string.pf_all_done_text, count))
            .setVisibility(lockOf(c.taskLock))
            .setSilent(quiet(c))
            .setAutoCancel(true)
            .setContentIntent(launchIntent())
        post(TAG_FGS, ALL_DONE_ID, b.build())
    }

    /** C-0198: a link was caught from another app or the clipboard. */
    fun intercepted(text: String) {
        val c = config()
        if (!NotifyRules.posts(c, NotifyEvent.INTERCEPT)) return
        val b = NotificationCompat.Builder(context, eventChannel(c, NotifyEvent.INTERCEPT))
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(context.getString(R.string.pf_intercept_title))
            .setContentText(text)
            .setVisibility(lockOf(c.taskLock))
            .setSilent(quiet(c))
            .setAutoCancel(true)
            .setTimeoutAfter(8_000)
            .setContentIntent(activityAction(R1acActions.OPEN_ADD, 0x55) ?: launchIntent())
        post(TAG_FGS, INTERCEPT_ID, b.build())
    }

    /** C-0147: every notification of the app goes away on exit. */
    fun clearAll() {
        runCatching { nm.cancelAll() }
    }

    fun clearStorageFullNotice() {
        nm.cancel(TAG_FGS, STORAGE_ID)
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
        /** Channel id bases; the full id carries a suffix for the chosen importance, sound and vibration. */
        const val CH_SERVICE = "pf_service"
        const val CH_PROGRESS = "pf_progress"
        const val CH_EVENT = "pf_ev_"
        const val CH_NOTICE = "pf_notice"
        const val ALL_DONE_ID = 0x5049
        const val INTERCEPT_ID = 0x504A
        private const val TAG_QUEUED = "pf_queued"
        const val GROUP = "pf_downloads_group"
        const val FOREGROUND_ID = 0x5046
        const val ALARM_ID = 0x5048
        const val STORAGE_ID = 0x504B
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
