package com.powerfast.downloader.spikes.s15

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.core.content.IntentCompat
import com.powerfast.downloader.spikes.Choice
import com.powerfast.downloader.spikes.SpikeCatalog
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.SpikeFooter
import com.powerfast.downloader.spikes.SpikeHeader
import com.powerfast.downloader.spikes.common.EventLog
import com.powerfast.downloader.spikes.common.ResultWriter
import com.powerfast.downloader.spikes.common.SpikeSettings

object S15 {
    const val LOG = "s15"

    fun versionCode(c: Context): Long {
        val pi = c.packageManager.getPackageInfo(c.packageName, 0)
        return if (Build.VERSION.SDK_INT >= 28) pi.longVersionCode else pi.versionCode.toLong()
    }

    /** Streams the chosen APK into a PackageInstaller session and commits it. */
    fun install(c: Context, apk: Uri, console: SpikeConsole) {
        val log = EventLog(c, LOG)
        val installer = c.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        if (Build.VERSION.SDK_INT >= 31) params.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
        val sessionId = installer.createSession(params)
        log.log("session $sessionId created; installed versionCode=${versionCode(c)}; canRequestPackageInstalls=${c.packageManager.canRequestPackageInstalls()}; advancedFlow=${SpikeSettings.get(c, "s15Flow", "unknown")}")
        installer.openSession(sessionId).use { session ->
            c.contentResolver.openInputStream(apk)!!.use { input ->
                session.openWrite("base.apk", 0, -1).use { out ->
                    input.copyTo(out)
                    session.fsync(out)
                }
            }
            val pi = PendingIntent.getBroadcast(
                c, sessionId, Intent(c, S15StatusReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
            )
            session.commit(pi.intentSender)
        }
        log.log("session $sessionId committed")
        console.log("Committed; watch for the system prompt (one tap) or a silent update.")
    }

    fun summarize(c: Context, console: SpikeConsole) {
        val lines = EventLog(c, LOG).lines()
        val summary = linkedMapOf<String, Any?>(
            "currentVersionCode" to versionCode(c),
            "updatesCompleted" to lines.count { it.contains("MY_PACKAGE_REPLACED") },
            "userActionRequired" to lines.count { it.contains("PENDING_USER_ACTION") },
            "silentSuccess" to "an install with 0 PENDING_USER_ACTION lines before its MY_PACKAGE_REPLACED was silent",
            "advancedFlow" to SpikeSettings.get(c, "s15Flow", "unknown"),
            "criterion" to SpikeCatalog.S15.passCriterion,
        )
        val rows = lines.map { l -> l.split('\t').let { mapOf("time" to it.getOrNull(0), "elapsedMs" to it.getOrNull(1), "event" to it.getOrNull(2)) } }
        val files = ResultWriter.write(c, "S15", summary, rows, listOf(LOG))
        console.setFiles(files)
        console.log("Saved ${files.joinToString { it.name }}")
    }
}

/** Receives PackageInstaller status; starts the confirmation screen when the system needs one tap. */
class S15StatusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, -999)
        val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        val name = when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> "PENDING_USER_ACTION"
            PackageInstaller.STATUS_SUCCESS -> "SUCCESS"
            PackageInstaller.STATUS_FAILURE -> "FAILURE"
            PackageInstaller.STATUS_FAILURE_ABORTED -> "FAILURE_ABORTED"
            PackageInstaller.STATUS_FAILURE_BLOCKED -> "FAILURE_BLOCKED"
            PackageInstaller.STATUS_FAILURE_CONFLICT -> "FAILURE_CONFLICT"
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> "FAILURE_INCOMPATIBLE"
            PackageInstaller.STATUS_FAILURE_INVALID -> "FAILURE_INVALID"
            PackageInstaller.STATUS_FAILURE_STORAGE -> "FAILURE_STORAGE"
            else -> "STATUS_$status"
        }
        EventLog(context, S15.LOG).log("status $name message=$msg")
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            val confirm = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
            if (confirm != null) context.startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}

class S15UpdatedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        EventLog(context, S15.LOG).log("MY_PACKAGE_REPLACED now versionCode=${S15.versionCode(context)}")
    }
}

@Composable
fun S15Screen() {
    val context = LocalContext.current
    val console = remember { SpikeConsole.of("S15") }
    var flow by remember { mutableStateOf(SpikeSettings.get(context, "s15Flow", "unknown")) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) console.launch("s15-install") { S15.install(context, uri, console) }
    }
    SpikeHeader(SpikeCatalog.S15)
    Text("Installed versionCode: ${S15.versionCode(context)} · Android SDK ${Build.VERSION.SDK_INT}")
    Text("May install apps: ${context.packageManager.canRequestPackageInstalls()}")
    Choice("Developer-verification advanced flow (D77-4)", listOf("unknown", "on", "off", "not shown"), flow, { it }) {
        flow = it
        SpikeSettings.put(context, "s15Flow", it)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = {
            context.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + context.packageName)))
        }) { Text("الإعدادات: السماح بالتثبيت") }
        Button(onClick = { picker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream")) }) { Text("اختيار ملف التحديث وتثبيته") }
    }
    OutlinedButton(onClick = { console.launch("s15-save") { S15.summarize(context, console) } }) { Text("حفظ النتائج") }
    EventLog(context, S15.LOG).lines().takeLast(8).forEach { Text(it.substringAfter('\t').substringAfter('\t'), style = MaterialTheme.typography.bodySmall) }
    SpikeFooter(SpikeCatalog.S15, console)
}
