package com.powerfast.downloader.spikes.automation

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import android.widget.ScrollView
import android.widget.TextView
import com.powerfast.downloader.spikes.common.EventLog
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

    private fun handle(i: Intent?) {
        if (i == null || i.getStringExtra("spike").isNullOrEmpty()) return
        val a = Args.of(i)
        Automation.start(applicationContext, a, onLine = { line ->
            runOnUiThread {
                view.append("\n" + line)
                if (view.length() > 20_000) view.text = view.text.takeLast(10_000)
            }
        }, onFinish = { if (a.bool("finish", false)) runOnUiThread { finish() } })
    }
}
