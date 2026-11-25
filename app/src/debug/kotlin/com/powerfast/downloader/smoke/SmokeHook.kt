package com.powerfast.downloader.smoke

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.powerfast.downloader.AppGraph
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Debug-only hook for the emulator smoke suite (D-108 condition C3):
 * `adb shell am broadcast -n com.powerfast.downloader/.smoke.SmokeHook --es op <op> --es run <id> …`.
 * Every call writes `files/smoke/<run>.json` (read by the driver with run-as): the result of the operation and
 * the current download list from [AppGraph.api] — the same DownloadsApi the screens use.
 * ops: state · add (url, name) · pause (id) · resume (id) · pauseAll · resumeAll · lang (code = ar | en | system).
 */
class SmokeHook : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val app = context.applicationContext
        val op = intent.getStringExtra("op") ?: "state"
        val run = (intent.getStringExtra("run") ?: "r${System.currentTimeMillis()}").replace(Regex("[^A-Za-z0-9_.-]"), "_")
        Thread({
            val out = JSONObject().put("op", op).put("run", run)
            try {
                runBlocking {
                    withTimeout(8_000) {
                        val api = AppGraph.api
                        val id = intent.getStringExtra("id")?.toLongOrNull()
                        when (op) {
                            "add" -> out.put(
                                "id",
                                api.add(AddRequest(url = intent.getStringExtra("url") ?: error("url missing"), fileName = intent.getStringExtra("name"), onDuplicate = ConflictPolicy.RENAME)),
                            )
                            "pause" -> api.pause(id ?: error("id missing"))
                            "resume" -> api.resume(id ?: error("id missing"))
                            "pauseAll" -> api.pauseAll()
                            "resumeAll" -> api.resumeAll()
                            "lang" -> {
                                val code = intent.getStringExtra("code") ?: "system"
                                api.updateSettings { it.copy(language = code) }
                                // Same call as SettingsViewModel.setLanguage.
                                Handler(Looper.getMainLooper()).post {
                                    AppCompatDelegate.setApplicationLocales(
                                        if (code == "system") LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(code),
                                    )
                                }
                            }
                            "state" -> Unit
                            else -> error("unknown op $op")
                        }
                        val arr = JSONArray()
                        api.downloads.first().forEach { d ->
                            arr.put(
                                JSONObject()
                                    .put("id", d.id).put("url", d.url).put("fileName", d.fileName).put("state", d.state.name)
                                    .put("downloadedBytes", d.downloadedBytes).put("totalBytes", d.totalBytes ?: -1L)
                                    .put("bytesPerSecond", d.bytesPerSecond).put("failure", d.failure?.name ?: "")
                                    .put("failureDetail", d.failureDetail ?: "").put("connections", d.connections)
                                    .put("resumable", d.resumable).put("destination", d.destinationLabel)
                                    .put("waitReason", d.waitReason?.name ?: ""),
                            )
                        }
                        out.put("downloads", arr)
                    }
                }
                out.put("ok", true)
            } catch (t: Throwable) {
                out.put("ok", false).put("error", "${t.javaClass.simpleName}: ${t.message}")
                Log.w("PFSmoke", "op $op failed", t)
            }
            try {
                val dir = File(app.filesDir, "smoke").apply { mkdirs() }
                val tmp = File(dir, "$run.json.tmp")
                tmp.writeText(out.toString())
                tmp.renameTo(File(dir, "$run.json"))
            } finally {
                pending.finish()
            }
        }, "pf-smoke").start()
    }
}
