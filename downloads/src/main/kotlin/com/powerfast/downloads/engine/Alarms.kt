package com.powerfast.downloads.engine

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.powerfast.core.engine.AlarmPlan
import com.powerfast.downloads.Downloads

/**
 * System alarm for scheduled starts and daily-window changes (B-0590, B-0591, B-0596). Exact
 * (setExactAndAllowWhileIdle) when SCHEDULE_EXACT_ALARM is granted on Android 12+ (always below 12);
 * otherwise inexact (setAndAllowWhileIdle) and the user is told once. USE_EXACT_ALARM is not requested:
 * it is reserved for alarm-clock and calendar apps. Alarms do not survive a reboot; the boot receiver
 * starts the queue, which sets the alarm again.
 */
internal class Alarms(private val context: Context) {
    @Volatile var lastMode: AlarmPlan.Mode? = null
        private set
    private var lastAt: Long? = null

    private fun pending(): PendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        Intent(context, ScheduleAlarmReceiver::class.java).setAction(ACTION_ALARM),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    fun canScheduleExact(): Boolean = try {
        Build.VERSION.SDK_INT < 31 || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
    } catch (e: Exception) {
        false
    }

    /** Sets (or keeps) the alarm at [atMillis]; returns the mode used. */
    @Synchronized
    fun set(atMillis: Long, wantExact: Boolean): AlarmPlan.Mode {
        var mode = AlarmPlan.mode(Build.VERSION.SDK_INT, canScheduleExact(), wantExact)
        if (lastAt == atMillis && lastMode == mode) return mode
        val am = context.getSystemService(AlarmManager::class.java) ?: return mode
        try {
            if (mode == AlarmPlan.Mode.EXACT) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending())
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending())
        } catch (e: SecurityException) {
            // The grant was revoked between the check and the call.
            mode = AlarmPlan.Mode.INEXACT_NO_PERMISSION
            runCatching { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pending()) }
        }
        lastAt = atMillis
        lastMode = mode
        return mode
    }

    @Synchronized
    fun cancel() {
        if (lastAt == null) return
        runCatching { context.getSystemService(AlarmManager::class.java)?.cancel(pending()) }
        lastAt = null
        lastMode = null
    }

    @Synchronized
    fun forget() {
        lastAt = null
    }

    companion object {
        const val ACTION_ALARM = "com.powerfast.downloads.action.SCHEDULE_ALARM"
    }
}

/** Alarm fired, or the exact-alarm grant changed: the queue re-evaluates (an exact alarm may start the service). */
class ScheduleAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val rt = Downloads.runtime(context)
        if (intent.action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED) rt.alarms.forget()
        rt.kick()
    }
}
