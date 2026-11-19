package com.powerfast.downloader.spikes.s7

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ServiceCompat
import com.powerfast.downloader.spikes.SpikeCatalog
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.SpikeFooter
import com.powerfast.downloader.spikes.SpikeHeader
import com.powerfast.downloader.spikes.common.EventLog
import com.powerfast.downloader.spikes.common.ExitInfo
import com.powerfast.downloader.spikes.common.Notifications
import com.powerfast.downloader.spikes.common.ResultWriter
import com.powerfast.downloader.spikes.common.SpikeSettings
import com.powerfast.downloader.spikes.common.TransferLoop

object S7 {
    const val LOG = "s7"

    val adbCommands = listOf(
        "Force deep Doze:      adb shell dumpsys deviceidle force-idle",
        "Leave Doze:           adb shell dumpsys deviceidle unforce",
        "Shorten dataSync limit to 60 s [to verify on device]:  adb shell cmd device_config put activity_manager data_sync_fgs_timeout_duration 60000",
        "Restore the limit:    adb shell cmd device_config delete activity_manager data_sync_fgs_timeout_duration",
    )

    fun start(c: Context) {
        EventLog(c, LOG).log("start requested from UI")
        try {
            c.startForegroundService(Intent(c, S7FgsService::class.java))
        } catch (e: Exception) {
            // e.g. ForegroundServiceStartNotAllowedException (Android 12+): no service, no crash (IR-10 #20)
            EventLog(c, LOG).log("startForegroundService refused ${e.javaClass.simpleName}: ${e.message} (run not counted)")
        }
    }

    fun stop(c: Context) {
        c.stopService(Intent(c, S7FgsService::class.java))
        EventLog(c, LOG).log("stop requested from UI")
    }

    fun summarize(c: Context, console: SpikeConsole) {
        val lines = EventLog(c, LOG).lines()
        val timeouts = lines.filter { it.contains("onTimeout") }
        val heartbeats = lines.filter { it.contains("heartbeat") }
        val idleWithBytes = heartbeats.count { it.contains("idle=true") && !it.contains("bytesLastMin=0 ") }
        val idleBeats = heartbeats.count { it.contains("idle=true") }
        val exits = ExitInfo.recent(c, 20)
        val crashes = exits.filter { it["reason"] == "CRASH" || it["reason"] == "ANR" }
        // A failed foreground start can end in a platform crash ("did not then call startForeground"); such a run is not counted.
        val fgsStartFailures = lines.count { it.contains("startForeground FAILED") || it.contains("startForegroundService refused") }
        val summary = linkedMapOf<String, Any?>(
            "fgsStarts" to lines.count { it.contains("startForeground ok") },
            "testUrls" to SpikeSettings.testUrls(c).joinToString(" | "),
            "transferAttemptsFailed" to lines.count { it.contains("; retry in ") || it.contains("; switching to url#") },
            "urlSwitches" to lines.count { it.contains("; switching to url#") },
            "timeoutsSeen" to timeouts.size,
            "crashesOrAnrsInExitInfo" to crashes.size,
            "fgsStartFailures" to fgsStartFailures,
            "heartbeatsInDoze" to idleBeats,
            "heartbeatsInDozeWithBytes" to idleWithBytes,
            "q1_networkUpUnderFgsInDoze" to if (idleBeats == 0) "no Doze observed yet" else if (idleWithBytes > 0) "yes ($idleWithBytes of $idleBeats Doze minutes moved bytes)" else "no (0 bytes in Doze minutes)",
            "q2_window" to "Derive from the start/onTimeout timestamps in rows: if the limit counts total FGS time over a rolling 24 h it is sliding; if it resets at fixed times it is fixed.",
            "verdictSoFar" to when {
                fgsStartFailures > 0 -> "NOT COUNTED: $fgsStartFailures foreground start failure(s); clear the log and repeat the run"
                timeouts.size >= 20 && crashes.isEmpty() -> "PASS: 20 timeouts, no crash"
                else -> "${timeouts.size}/20 timeouts, ${crashes.size} crash/ANR"
            },
            "criterion" to SpikeCatalog.S7.passCriterion,
        )
        val rows = lines.map { l -> l.split('\t').let { mapOf("time" to it.getOrNull(0), "elapsedMs" to it.getOrNull(1), "event" to it.getOrNull(2)) } } +
            exits.map { it + ("event" to "exit-info") }
        val files = ResultWriter.write(c, "S7", summary, rows, listOf(LOG, "boot", "app"))
        console.setFiles(files)
        console.log("Saved ${files.joinToString { it.name }}")
    }
}

/** dataSync foreground service: transfers from the test URL and writes a heartbeat every minute. */
class S7FgsService : Service() {
    @Volatile private var loop: TransferLoop? = null
    @Volatile private var running = false
    private var startedElapsed = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val log = EventLog(this, S7.LOG)
        try {
            ServiceCompat.startForeground(this, 7, Notifications.build(this, "S7 FGS", "dataSync test running"), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            log.log("startForeground ok")
        } catch (e: Exception) {
            log.log("startForeground FAILED ${e.javaClass.simpleName}: ${e.message} (run not counted; the system may record a crash for it)")
            stopSelf()
            return START_NOT_STICKY
        }
        if (running) return START_NOT_STICKY
        running = true
        startedElapsed = SystemClock.elapsedRealtime()
        val l = TransferLoop(this, "s7", com.powerfast.downloader.spikes.common.SpikeSettings.testUrls(this), Long.MAX_VALUE) { log.log(it) }
        l.reset()
        loop = l
        Thread({ l.runLoop() }, "s7-transfer").start()
        Thread({ heartbeat(log, l) }, "s7-heartbeat").start()
        return START_NOT_STICKY
    }

    private fun heartbeat(log: EventLog, l: TransferLoop) {
        val pm = getSystemService(PowerManager::class.java)
        val cm = getSystemService(ConnectivityManager::class.java)
        var last = l.total
        while (running) {
            try { Thread.sleep(60_000) } catch (_: InterruptedException) { return }
            val now = l.total
            log.log("heartbeat bytesLastMin=${now - last} idle=${pm.isDeviceIdleMode} interactive=${pm.isInteractive} network=${cm.activeNetwork != null} runMin=${(SystemClock.elapsedRealtime() - startedElapsed) / 60_000}")
            last = now
        }
    }

    /** Android 15+: called when the dataSync time limit is reached. Must stop within a few seconds. */
    override fun onTimeout(startId: Int, fgsType: Int) {
        val t0 = SystemClock.elapsedRealtime()
        val log = EventLog(this, S7.LOG)
        log.log("onTimeout fgsType=$fgsType runMs=${t0 - startedElapsed} sdk=${Build.VERSION.SDK_INT}")
        running = false
        loop?.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        log.log("stopped after onTimeout in ${SystemClock.elapsedRealtime() - t0} ms")
    }

    override fun onDestroy() {
        running = false
        loop?.stop()
        EventLog(this, S7.LOG).log("onDestroy total=${loop?.total}")
        super.onDestroy()
    }
}

@Composable
fun S7Screen() {
    val context = LocalContext.current
    val console = remember { SpikeConsole.of("S7") }
    SpikeHeader(SpikeCatalog.S7)
    Text("Test URLs (in order, next after repeated failures): ${SpikeSettings.testUrls(context).joinToString(" · ").ifBlank { "NOT SET — set them on the first screen" }}")
    if (Build.VERSION.SDK_INT < 35) Text("The 6-hour dataSync limit exists from Android 15; this device runs SDK ${Build.VERSION.SDK_INT}. The Doze part still applies.")
    Text("adb (optional, needs a PC):", style = MaterialTheme.typography.labelLarge)
    S7.adbCommands.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { S7.start(context); console.log("FGS start requested") }) { Text("تشغيل الخدمة") }
        OutlinedButton(onClick = { S7.stop(context); console.log("FGS stop requested") }) { Text("إيقاف") }
        OutlinedButton(onClick = { console.launch("s7-save") { S7.summarize(context, console) } }) { Text("حفظ النتائج") }
    }
    val lines = EventLog(context, S7.LOG).lines()
    Text("Timeouts so far: ${lines.count { it.contains("onTimeout") }} / 20")
    lines.takeLast(8).forEach { Text(it.substringAfter('\t').substringAfter('\t'), style = MaterialTheme.typography.bodySmall) }
    SpikeFooter(SpikeCatalog.S7, console)
}
