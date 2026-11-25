package com.powerfast.updater.android

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.IntentCompat
import com.powerfast.updater.ApkInstaller
import com.powerfast.updater.InstallStatus
import com.powerfast.updater.UpdateError
import com.powerfast.updater.UpdateEvent
import com.powerfast.updater.UpdateRelease
import java.io.File
import java.io.IOException

/**
 * Installs through a PackageInstaller session so the app is the installer of record (ADR-015 item 4).
 * The system shows its confirmation dialog. With [unattendedWhenAllowed] the session asks, on API 31+,
 * for USER_ACTION_NOT_REQUIRED: the system then skips its dialog only when its own conditions for a
 * self-update hold, and shows it otherwise. Never a downgrade request, never another package.
 */
class SessionApkInstaller(context: Context, private val unattendedWhenAllowed: Boolean) : ApkInstaller {
    private val context = context.applicationContext

    override fun install(apk: File, release: UpdateRelease) {
        val installer = context.packageManager.packageInstaller
        // Sessions left over from an earlier attempt are dropped; there is one attempt at a time.
        installer.mySessions.forEach { old ->
            try { installer.abandonSession(old.sessionId) } catch (_: RuntimeException) { }
        }
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        params.setAppPackageName(context.packageName)
        params.setSize(apk.length())
        params.setInstallReason(PackageManager.INSTALL_REASON_USER)
        if (Build.VERSION.SDK_INT >= 31) {
            params.setRequireUserAction(
                if (unattendedWhenAllowed) PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED
                else PackageInstaller.SessionParams.USER_ACTION_REQUIRED,
            )
        }
        if (Build.VERSION.SDK_INT >= 33) {
            params.setPackageSource(PackageInstaller.PACKAGE_SOURCE_OTHER)
        }
        val sessionId = installer.createSession(params)
        try {
            installer.openSession(sessionId).use { session ->
                apk.inputStream().use { input ->
                    session.openWrite("base.apk", 0, apk.length()).use { out ->
                        input.copyTo(out, 256 * 1024)
                        session.fsync(out)
                    }
                }
                val intent = Intent(context, InstallStatusReceiver::class.java)
                    .setAction(InstallStatusReceiver.ACTION)
                    .setPackage(context.packageName)
                // Mutable: the system adds the status extras.
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= 31) PendingIntent.FLAG_MUTABLE else 0)
                val pending = PendingIntent.getBroadcast(context, sessionId, intent, flags)
                session.commit(pending.intentSender)
            }
        } catch (e: IOException) {
            abandon(installer, sessionId)
            throw e
        } catch (e: RuntimeException) {
            abandon(installer, sessionId)
            throw e
        }
    }

    private fun abandon(installer: PackageInstaller, sessionId: Int) {
        try { installer.abandonSession(sessionId) } catch (_: RuntimeException) { }
    }
}

/**
 * Session results. STATUS_PENDING_USER_ACTION: the system confirmation screen is started (and kept in
 * [Updater.pendingUserAction] so the sheet can open it again). A refusal posts one notification with
 * install help when the update sheet may not be visible (FR-294, D-077). No retry happens here.
 */
class InstallStatusReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
            val confirm = IntentCompat.getParcelableExtra(intent, Intent.EXTRA_INTENT, Intent::class.java)
            Updater.pendingUserAction = confirm
            if (confirm != null) {
                try {
                    context.startActivity(Intent(confirm).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (e: RuntimeException) {
                    // Background start refused: the sheet's "show the system dialog" button opens it.
                }
            }
        } else {
            Updater.pendingUserAction = null
        }
        Updater.peek()?.onInstallerStatus(status, message)
        val event = InstallStatus.toEvent(status, message)
        if (event is UpdateEvent.InstallFailed && event.error != UpdateError.INSTALL_ABORTED) {
            UpdateNotifier.installRefused(context, event.error)
        }
    }

    companion object {
        const val ACTION = "com.powerfast.updater.INSTALL_STATUS"
    }
}
