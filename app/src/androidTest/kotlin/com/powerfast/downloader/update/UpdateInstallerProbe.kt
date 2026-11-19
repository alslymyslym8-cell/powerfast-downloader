package com.powerfast.downloader.update

import android.app.Activity
import android.app.Instrumentation
import android.content.Intent
import android.content.IntentFilter
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.powerfast.downloader.R
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest

/** System installer test. Substitute only the Files picker to select the runner's known APK.
 * The product performs verification, submits the install and receives the real platform result. */
class UpdateInstallerProbe : Instrumentation() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        try {
            val ctx = targetContext
            val apk = File(ctx.filesDir, "candidate.apk")
            val md = MessageDigest.getInstance("SHA-256")
            apk.inputStream().use { source ->
                val buf = ByteArray(65536)
                while (true) {
                    val n = source.read(buf)
                    if (n < 0) break
                    md.update(buf, 0, n)
                }
            }
            val digest = md.digest().joinToString("") { "%02x".format(it) }
            val prefs = ctx.getSharedPreferences("release-updates", Context.MODE_PRIVATE)
            val raw = JSONObject().put("versionCode", 2).put("changes", "Installer acceptance").put("sha256", digest)
            check(prefs.edit().putString("manifest", raw.toString()).commit())
            val activity = startActivitySync(Intent(ctx, UpdateActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            val chooseFile = IntentFilter(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                addDataType("*/*")
            }
            val chosenFile = Instrumentation.ActivityResult(Activity.RESULT_OK, Intent().setData(Uri.fromFile(apk)))
            val monitor = addMonitor(chooseFile, chosenFile, true)
            fun clickInstall() {
                runOnMainSync {
                    val pick = requireNotNull(findButton(activity.window.decorView, ctx.getString(R.string.pf_pick_apk)))
                    check(pick.isEnabled && pick.performClick())
                }
            }
            clickInstall()
            // The host cancels the first real system confirmation.
            await { prefs.getBoolean("refused", false) && !prefs.getBoolean("awaitingInstaller", false) }
            check(ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionCode == 1)
            val notices = ctx.getSystemService(android.app.NotificationManager::class.java).activeNotifications
            check(notices.count { it.id == 0x504655 } == 1)
            File(ctx.filesDir, "refusal-proven").writeText("kept version 1; one refusal notification")
            clickInstall()
            // Accepting the second confirmation replaces the instrumented process. The host
            // checks the installed version and the retained refusal marker across replacement.
            await { monitor.hits >= 2 && prefs.getBoolean("awaitingInstaller", false) }
            Thread.sleep(120000)
            error("Android did not replace the installed app")
        } catch (e: Exception) {
            finish(Activity.RESULT_CANCELED, Bundle().apply { putString("probeFailure", e.toString()) })
        }
    }

    private fun await(condition: () -> Boolean) {
        val end = android.os.SystemClock.elapsedRealtime() + 120000
        while (!condition()) {
            check(android.os.SystemClock.elapsedRealtime() < end) { "timed out waiting for installer result" }
            Thread.sleep(250)
        }
    }

    private fun findButton(view: View, label: String): Button? {
        if (view is Button && view.text.toString() == label) return view
        if (view is ViewGroup) for (i in 0 until view.childCount) {
            findButton(view.getChildAt(i), label)?.let { return it }
        }
        return null
    }
}
