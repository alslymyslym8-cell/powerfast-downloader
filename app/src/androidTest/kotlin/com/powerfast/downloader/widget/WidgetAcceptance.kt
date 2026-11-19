package com.powerfast.downloader.widget

import android.app.Activity
import android.app.Instrumentation
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.model.AddRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/** TC-00941. The Android test runner hosts the real provider; run before other tests on a clean emulator. */
class WidgetAcceptance : Instrumentation() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        start()
    }

    override fun onStart() {
        val result = Bundle()
        val status = runCatching { verify(result) }
        result.putString("widget_result", if (status.isSuccess) "PASS" else "FAIL")
        status.exceptionOrNull()?.let { result.putString("widget_error", it.stackTraceToString()) }
        finish(if (status.isSuccess) Activity.RESULT_OK else Activity.RESULT_CANCELED, result)
    }

    private fun verify(result: Bundle) {
        waitForIdleSync()
        val app = targetContext
        check(runBlocking { AppGraph.api.downloads.first().isEmpty() }) { "Start with an empty test installation" }
        val host = AppWidgetHost(app, 9117)
        val manager = AppWidgetManager.getInstance(app)
        val component = ComponentName(app, DownloadWidget::class.java)
        val ids = mutableListOf<Long>()
        uiAutomation.adoptShellPermissionIdentity("android.permission.BIND_APPWIDGET")
        try {
            val widgetId = host.allocateAppWidgetId()
            check(manager.bindAppWidgetIdIfAllowed(widgetId, component)) { "Test host could not bind provider" }
            lateinit var widget: AppWidgetHostView
            runOnMainSync {
                host.startListening()
                widget = host.createView(app, widgetId, manager.getAppWidgetInfo(widgetId))
            }
            val settings = startActivitySync(Intent(app, WidgetSettingsActivity::class.java)
                .setAction(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
            runOnMainSync {
                val root = settings.window.decorView
                root.findViewWithTag<CheckBox>("dark").isChecked = false
                root.findViewWithTag<CheckBox>("statistics").isChecked = false
                val translucency = root.findViewWithTag<CheckBox>("translucent")
                translucency.isChecked = true
                val layout = translucency.parent as LinearLayout
                (layout.getChildAt(layout.childCount - 1) as Button).performClick()
            }
            await(10_000, "widget configuration") {
                val bg = widget.findViewById<View>(R.id.widget_background)?.background as? ColorDrawable
                bg?.color == Color.argb(175, 250, 250, 250) &&
                    widget.findViewById<View>(R.id.widget_statistics)?.visibility == View.GONE
            }
            fun add(name: String, schedule: Boolean) {
                ids += runBlocking {
                    AppGraph.api.add(AddRequest(url = "https://example.invalid/$name", fileName = name,
                        startPaused = !schedule,
                        scheduledAtMillis = if (schedule) System.currentTimeMillis() + 3_600_000 else null))
                }
            }
            val start = SystemClock.elapsedRealtime()
            add("widget-scheduled.bin", true)
            await(2_000 - (SystemClock.elapsedRealtime() - start), "queue change within two seconds") {
                val rows = widget.findViewById<LinearLayout>(R.id.widget_items)
                val schedule = widget.findViewById<TextView>(R.id.widget_schedule)
                (rows?.getChildAt(0) as? TextView)?.text?.contains("widget-scheduled.bin") == true &&
                    schedule?.text == app.getString(R.string.widget_schedule, 1)
            }
            result.putLong("widget_latency_ms", SystemClock.elapsedRealtime() - start)
            for (i in 1..5) add("paused-$i.bin", false)
            await(2_000, "five rows from six downloads") {
                widget.findViewById<LinearLayout>(R.id.widget_items)?.childCount == 5
            }
        } finally {
            runCatching { host.stopListening() }
            host.deleteHost()
            uiAutomation.dropShellPermissionIdentity()
            runBlocking { ids.forEach { AppGraph.api.delete(it, deleteFile = false) } }
        }
    }

    private fun await(timeoutMs: Long, description: String, condition: () -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + timeoutMs
        while (SystemClock.elapsedRealtime() <= deadline) {
            var ready = false
            runOnMainSync { ready = condition() }
            if (ready) return
            SystemClock.sleep(35)
        }
        error("Timed out waiting for $description")
    }
}
