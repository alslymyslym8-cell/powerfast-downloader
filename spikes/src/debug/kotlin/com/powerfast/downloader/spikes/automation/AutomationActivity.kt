package com.powerfast.downloader.spikes.automation

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.os.SystemClock
import android.view.WindowManager
import android.widget.ScrollView
import android.widget.TextView
import com.powerfast.downloader.spikes.common.EventLog
import com.powerfast.downloader.spikes.common.SpikeSettings
import com.powerfast.downloader.spikes.s8.S8

/**
 * Debug-only headless entry for the emulator device tests: `adb shell am start -n
 * com.powerfast.downloader.spikes/.automation.AutomationActivity --es spike <id> [--es key value ...]`.
 * No taps needed. Being a visible activity, it puts the app in the foreground, which Android requires
 * for starting the spikes' foreground services (S2, S7, S8) and for scheduling a UIDT job (S6).
 *
 * Extras (all strings): run (status file id), spike, and per spike:
 *  S1 sizeMiB medium mediastore · S19 allocMiB big · S2 mode=A cycles sizeMiB rate backend journal reset finishLast ·
 *  S2 mode=B action=start|auto|final sizeMiB rate finishTimeoutS · S6 action=schedule|summarize|cancel targetBytes url ·
 *  S7 action=start|stop|summarize url · S8 action=arm|record method · S15 action=install|summarize apk ·
 *  S16 n segMiB url · STATUS · any spike: clearLogs=a,b finish=true (close the activity when done).
 * Results: files/automation/results/ and files/automation/status/<run>.json (read with run-as).
 */
class AutomationActivity : Activity() {
    private lateinit var view: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val created = SystemClock.elapsedRealtime()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        view = TextView(this).apply {
            setPadding(32, 32, 32, 32)
            textSize = 12f
            text = "PowerFast spikes — automation (debug build, emulator device tests)"
        }
        setContentView(ScrollView(this).apply { addView(view) })
        EventLog(this, "app").log("UI opened (automation)")
        S8.onUiOpen(this, created) // same hook as MainActivity: rebuilds the S8 alarm and job when armed
        handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }

    private var pickRun: String? = null

    private fun handle(i: Intent?) {
        if (i == null || i.getStringExtra("spike").isNullOrEmpty()) return
        val a = Args.of(i)
        if (a.str("spike").uppercase() == "SAFPICK") {
            // S1 SAF: opens the system folder picker; the host driver presses "Use this folder" / "Allow" with adb input.
            val run = a.str("run", "r" + System.currentTimeMillis())
            pickRun = run
            val pick = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
            a.str("initialUri").takeIf { it.isNotEmpty() }?.let { pick.putExtra(DocumentsContract.EXTRA_INITIAL_URI, Uri.parse(it)) }
            Automation.writeStatus(applicationContext, run, "RUNNING", "picker open")
            @Suppress("DEPRECATION") startActivityForResult(pick, PICK_TREE)
            return
        }
        Automation.start(applicationContext, a, onLine = { line ->
            runOnUiThread {
                view.append("\n" + line)
                if (view.length() > 20_000) view.text = view.text.takeLast(10_000)
            }
        }, onFinish = { if (a.bool("finish", false)) runOnUiThread { finish() } })
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != PICK_TREE) return
        val run = pickRun ?: return
        val uri = data?.data
        if (resultCode == RESULT_OK && uri != null) {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            SpikeSettings.put(this, "s1Tree", uri.toString())
            Automation.writeStatus(applicationContext, run, "DONE", "tree granted", mapOf("tree" to uri.toString()))
            Automation.log(this, "SAF tree granted: $uri")
        } else {
            Automation.writeStatus(applicationContext, run, "ERROR", "picker returned resultCode=$resultCode without a folder")
        }
    }

    private companion object {
        const val PICK_TREE = 4201
    }
}
