package com.powerfast.downloader.spikes.s6

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.spikes.CheckRow
import com.powerfast.downloader.spikes.Field
import com.powerfast.downloader.spikes.SpikeCatalog
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.SpikeFooter
import com.powerfast.downloader.spikes.SpikeHeader
import com.powerfast.downloader.spikes.common.EventLog
import com.powerfast.downloader.spikes.common.Notifications
import com.powerfast.downloader.spikes.common.ResultWriter
import com.powerfast.downloader.spikes.common.SpikeSettings
import com.powerfast.downloader.spikes.common.TransferLoop

object S6 {
    const val JOB_ID = 6006
    const val LOG = "s6"

    fun target(c: Context): Long = SpikeSettings.getLong(c, "s6Target", 20_000_000_000L)

    @RequiresApi(34)
    fun schedule(c: Context, targetBytes: Long, persisted: Boolean, reset: Boolean): String {
        SpikeSettings.putLong(c, "s6Target", targetBytes)
        if (reset) TransferLoop(c, "s6", SpikeSettings.testUrls(c), targetBytes) {}.reset()
        val job = JobInfo.Builder(JOB_ID, ComponentName(c, S6UidtJobService::class.java))
            .setUserInitiated(true)
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setEstimatedNetworkBytes(targetBytes, 0)
            .setPersisted(persisted)
            .build()
        val r = c.getSystemService(JobScheduler::class.java).schedule(job)
        val msg = "schedule UIDT job persisted=$persisted target=$targetBytes -> ${if (r == JobScheduler.RESULT_SUCCESS) "SUCCESS" else "FAILURE"}"
        EventLog(c, LOG).log(msg)
        return msg
    }

    fun summarize(c: Context, console: SpikeConsole) {
        val lines = EventLog(c, LOG).lines()
        val loop = TransferLoop(c, "s6", SpikeSettings.testUrls(c), target(c)) {}
        val starts = lines.count { it.contains("onStartJob") }
        val stops = lines.filter { it.contains("onStopJob") }
        val summary = linkedMapOf<String, Any?>(
            "targetBytes" to target(c),
            "bytesTransferred" to loop.total,
            "testUrls" to SpikeSettings.testUrls(c).joinToString(" | "),
            "urlInUse" to loop.currentUrl,
            "completed" to lines.any { it.contains("TARGET REACHED") },
            "jobStarts" to starts,
            "jobStops" to stops.size,
            "stopReasons" to stops.joinToString(" | ") { it.substringAfter("onStopJob") },
            "bootsLogged" to EventLog(c, "boot").lines().size,
            "note" to "Restore after reboot without opening the app: compare 'onStartJob' lines after a BOOT_COMPLETED line with the first 'UI opened' line in the app log.",
            "criterion" to SpikeCatalog.S6.passCriterion,
        )
        val rows = lines.map { l -> l.split('\t').let { mapOf("time" to it.getOrNull(0), "elapsedMs" to it.getOrNull(1), "event" to it.getOrNull(2)) } }
        val files = ResultWriter.write(c, "S6", summary, rows, listOf(LOG, "boot", "app"))
        console.setFiles(files)
        console.log("Saved ${files.joinToString { it.name }}")
    }
}

/** The UIDT job: downloads until the target with a user-visible notification (required for UIDT). */
class S6UidtJobService : JobService() {
    @Volatile private var loop: TransferLoop? = null

    override fun onStartJob(params: JobParameters): Boolean {
        val log = EventLog(this, S6.LOG)
        val pm = getSystemService(PowerManager::class.java)
        log.log("onStartJob network=${if (Build.VERSION.SDK_INT >= 28) params.network else null} interactive=${pm.isInteractive} idle=${pm.isDeviceIdleMode}")
        if (com.powerfast.downloader.spikes.common.SpikeSettings.testUrls(this).isEmpty()) {
            log.log("No test URL set: job ends without work") // IR-10 #21: never hold a job with nothing to do
            return false
        }
        if (Build.VERSION.SDK_INT >= 34) {
            setNotification(params, 6, Notifications.build(this, "S6 UIDT", "Downloading test data"), JOB_END_NOTIFICATION_POLICY_DETACH)
        }
        val target = S6.target(this)
        val l = TransferLoop(this, "s6", com.powerfast.downloader.spikes.common.SpikeSettings.testUrls(this), target) { log.log(it) }
        loop = l
        Thread({
            val done = l.runLoop { t ->
                if (Build.VERSION.SDK_INT >= 34) {
                    val pct = (t * 100 / target).toInt().coerceIn(0, 100)
                    setNotification(params, 6, Notifications.build(this, "S6 UIDT", "${t / 1_000_000} MB of ${target / 1_000_000} MB", pct), JOB_END_NOTIFICATION_POLICY_DETACH)
                }
            }
            if (done) {
                log.log("TARGET REACHED total=${l.total} interactive=${pm.isInteractive}")
                jobFinished(params, false)
            }
        }, "s6-transfer").start()
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        val reason = if (Build.VERSION.SDK_INT >= 31) params.stopReason else -1
        EventLog(this, S6.LOG).log("onStopJob reason=$reason (${stopReasonName(reason)}) total=${loop?.total}")
        loop?.stop()
        return true // reschedule
    }

    private fun stopReasonName(r: Int): String = when (r) {
        0 -> "UNDEFINED"; 1 -> "CANCELLED_BY_APP"; 2 -> "PREEMPT"; 3 -> "TIMEOUT"; 4 -> "DEVICE_STATE"
        5 -> "CONSTRAINT_BATTERY_NOT_LOW"; 6 -> "CONSTRAINT_CHARGING"; 7 -> "CONSTRAINT_CONNECTIVITY"
        8 -> "CONSTRAINT_DEVICE_IDLE"; 9 -> "CONSTRAINT_STORAGE_NOT_LOW"; 10 -> "QUOTA"; 11 -> "BACKGROUND_RESTRICTION"
        12 -> "APP_STANDBY"; 13 -> "USER"; 14 -> "SYSTEM_PROCESSING"; 15 -> "ESTIMATED_APP_LAUNCH_TIME_CHANGED"
        else -> "?"
    }
}

@Composable
fun S6Screen() {
    val context = LocalContext.current
    val console = remember { SpikeConsole.of("S6") }
    var gb by remember { mutableStateOf("20") }
    var persisted by remember { mutableStateOf(true) }
    SpikeHeader(SpikeCatalog.S6)
    if (Build.VERSION.SDK_INT < 34) {
        Text("UIDT jobs need Android 14 or later; this device runs SDK ${Build.VERSION.SDK_INT}. Record it as not applicable.")
    }
    Text("Test URLs (in order, next after repeated failures): ${SpikeSettings.testUrls(context).joinToString(" · ").ifBlank { "NOT SET — set them on the first screen" }}")
    Field("Target in GB", gb) { gb = it }
    CheckRow("Persisted (survives reboot)", persisted) { persisted = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = Build.VERSION.SDK_INT >= 34, onClick = {
            if (Build.VERSION.SDK_INT >= 34) {
                console.log(S6.schedule(context, ((gb.toDoubleOrNull() ?: 20.0) * 1e9).toLong(), persisted, reset = true))
            }
        }) { Text("جدولة مهمة UIDT") }
        OutlinedButton(onClick = { console.launch("s6-save") { S6.summarize(context, console) } }) { Text("حفظ النتائج") }
    }
    OutlinedButton(onClick = {
        context.getSystemService(JobScheduler::class.java).cancel(S6.JOB_ID)
        EventLog(context, S6.LOG).log("job cancelled by user")
        console.log("Job cancelled")
    }) { Text("إلغاء المهمة") }
    EventLog(context, S6.LOG).lines().takeLast(8).forEach { Text(it.substringAfter('\t').substringAfter('\t')) }
    SpikeFooter(SpikeCatalog.S6, console)
}
