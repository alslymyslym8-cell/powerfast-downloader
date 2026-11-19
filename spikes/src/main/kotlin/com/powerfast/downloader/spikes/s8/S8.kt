package com.powerfast.downloader.spikes.s8

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.Service
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Process
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ServiceCompat
import com.powerfast.downloader.spikes.Choice
import com.powerfast.downloader.spikes.SpikeCatalog
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.SpikeFooter
import com.powerfast.downloader.spikes.SpikeHeader
import com.powerfast.downloader.spikes.common.EventLog
import com.powerfast.downloader.spikes.common.ExitInfo
import com.powerfast.downloader.spikes.common.Notifications
import com.powerfast.downloader.spikes.common.ResultWriter
import com.powerfast.downloader.spikes.common.SpikeSettings

object S8 {
    const val LOG = "s8"
    const val JOB_ID = 8008
    private const val ALARM_DELAY_MS = 120_000L
    private const val JOB_DELAY_MS = 90_000L

    private fun alarmIntent(c: Context): PendingIntent =
        PendingIntent.getBroadcast(c, 8, Intent(c, S8AlarmReceiver::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    /** Schedules the alarm and the job; returns a description of what was scheduled. */
    fun scheduleAlarmAndJob(c: Context): String {
        val am = c.getSystemService(AlarmManager::class.java)
        val at = SystemClock.elapsedRealtime() + ALARM_DELAY_MS
        val exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()
        if (exact) am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, at, alarmIntent(c))
        else am.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, at, alarmIntent(c))
        val job = JobInfo.Builder(JOB_ID, ComponentName(c, S8JobService::class.java))
            .setMinimumLatency(JOB_DELAY_MS)
            .setOverrideDeadline(JOB_DELAY_MS + 60_000)
            .setPersisted(true)
            .build()
        c.getSystemService(JobScheduler::class.java).schedule(job)
        return "alarm(${if (exact) "exact" else "inexact"}) in ${ALARM_DELAY_MS / 1000}s, job in ${JOB_DELAY_MS / 1000}s"
    }

    fun arm(c: Context, method: String) {
        SpikeSettings.put(c, "s8Method", method)
        SpikeSettings.put(c, "s8Armed", "1")
        SpikeSettings.putLong(c, "s8ArmedAtWall", System.currentTimeMillis())
        val what = scheduleAlarmAndJob(c)
        c.startForegroundService(Intent(c, S8HeartbeatService::class.java))
        EventLog(c, LOG).log("ARMED method=$method $what")
    }

    /**
     * Called when the UI opens. When armed, it rebuilds alarms and jobs (as the product must on every
     * start, ADR-005) and records how long after "opening" that took: from process start if the process
     * was started for this opening, else from the activity's creation.
     */
    fun onUiOpen(c: Context, uiCreatedElapsed: Long) {
        if (SpikeSettings.get(c, "s8Armed") != "1") return
        val processStart = Process.getStartElapsedRealtime()
        val base = if (uiCreatedElapsed - processStart < 10_000) processStart else uiCreatedElapsed
        val what = scheduleAlarmAndJob(c)
        val done = SystemClock.elapsedRealtime()
        EventLog(c, LOG).log("REBUILT $what processAgeAtUiMs=${uiCreatedElapsed - processStart} rebuildMsSinceProcessStart=${done - base}")
    }

    fun record(c: Context, console: SpikeConsole) {
        val log = EventLog(c, LOG)
        val lines = log.lines()
        val armedIdx = lines.indexOfLast { it.contains("ARMED") }
        val trial = if (armedIdx >= 0) lines.drop(armedIdx) else lines
        val lastBeat = trial.lastOrNull { it.contains("heartbeat") }
        val rebuild = trial.lastOrNull { it.contains("REBUILT") }?.substringAfter("rebuildMsSinceProcessStart=")?.trim()?.toLongOrNull()
        val exits = ExitInfo.recent(c, 5)
        val row = linkedMapOf<String, Any?>(
            "method" to SpikeSettings.get(c, "s8Method"),
            "device" to "${Build.MANUFACTURER} ${Build.MODEL} (SDK ${Build.VERSION.SDK_INT}, ${Build.DISPLAY})",
            "alarmFiredWhileAway" to trial.any { it.contains("ALARM fired") },
            "jobRanWhileAway" to trial.any { it.contains("JOB ran") },
            "lastHeartbeat" to lastBeat?.substringBefore('\t'),
            "heartbeats" to trial.count { it.contains("heartbeat") },
            "lastExitReason" to exits.firstOrNull()?.get("reason"),
            "lastExitDescription" to exits.firstOrNull()?.get("description"),
            "rebuildMs" to rebuild,
            "rebuildWithin1s" to (rebuild != null && rebuild <= 1000),
        )
        val rowsFile = java.io.File(c.filesDir, "s8_rows.txt")
        rowsFile.appendText(org.json.JSONObject(row.mapValues { it.value?.toString() ?: "" }).toString() + "\n")
        val rows = rowsFile.readLines().filter { it.isNotBlank() }.map { l ->
            val o = org.json.JSONObject(l)
            val m = LinkedHashMap<String, Any?>()
            o.keys().forEach { k -> m[k] = o.getString(k) }
            m
        }
        val summary = linkedMapOf<String, Any?>(
            "trials" to rows.size,
            "allRebuiltWithin1s" to rows.all { it["rebuildWithin1s"] == "true" },
            "criterion" to SpikeCatalog.S8.passCriterion,
            "swipeEqualsForceStop" to "Compare rows: if after a swipe the alarm and job did not run and the exit reason is USER_REQUESTED/USER_STOPPED, swipe behaves like force stop on this device.",
        )
        SpikeSettings.put(c, "s8Armed", "0")
        c.stopService(Intent(c, S8HeartbeatService::class.java))
        val files = ResultWriter.write(c, "S8", summary, rows, listOf(LOG, "app"))
        console.setFiles(files)
        console.log("Trial recorded: $row")
    }
}

class S8HeartbeatService : Service() {
    @Volatile private var running = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(this, 8, Notifications.build(this, "S8", "Heartbeat running — now swipe the app away or force-stop it"), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        if (!running) {
            running = true
            Thread({
                val log = EventLog(this, S8.LOG)
                while (running) {
                    log.log("heartbeat")
                    try { Thread.sleep(5_000) } catch (_: InterruptedException) { return@Thread }
                }
            }, "s8-heartbeat").start()
        }
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        running = false
        stopSelf()
    }

    override fun onDestroy() {
        running = false
        EventLog(this, S8.LOG).log("heartbeat service destroyed")
        super.onDestroy()
    }
}

class S8AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        EventLog(context, S8.LOG).log("ALARM fired")
    }
}

class S8JobService : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        EventLog(this, S8.LOG).log("JOB ran")
        return false
    }

    override fun onStopJob(params: JobParameters): Boolean = false
}

@Composable
fun S8Screen() {
    val context = LocalContext.current
    val console = remember { SpikeConsole.of("S8") }
    var method by remember { mutableStateOf(SpikeSettings.get(context, "s8Method", "swipe")) }
    SpikeHeader(SpikeCatalog.S8)
    Text("Armed: ${SpikeSettings.get(context, "s8Armed") == "1"}")
    Choice("Method for this trial", listOf("swipe", "force-stop"), method, {
        if (it == "swipe") "Swipe from Recents (السحب من التطبيقات الأخيرة)" else "Settings → Apps → Force stop (إيقاف قسري)"
    }) { method = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { S8.arm(context, method); console.log("Armed ($method). Do it now, wait 3 minutes, reopen.") }) { Text("تجهيز / Arm") }
        OutlinedButton(onClick = { console.launch("s8-record") { S8.record(context, console) } }) { Text("تسجيل التجربة") }
    }
    EventLog(context, S8.LOG).lines().takeLast(6).forEach { Text(it.substringAfter('\t').substringAfter('\t'), style = MaterialTheme.typography.bodySmall) }
    SpikeFooter(SpikeCatalog.S8, console)
}
