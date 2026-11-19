package com.powerfast.downloader.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import com.powerfast.downloader.R

class WidgetSettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val owner = AppWidgetManager.getInstance(this).getAppWidgetInfo(id)?.provider
        if (owner != ComponentName(this, DownloadWidget::class.java)) {
            finish()
            return
        }
        val prefs = DownloadWidget.options(this, id)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (24 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        fun toggle(key: String, label: Int, default: Boolean): CheckBox =
            CheckBox(this).apply {
                setText(label)
                isChecked = savedInstanceState?.getBoolean(key) ?: prefs.getBoolean(key, default)
                tag = key
                box.addView(this)
            }
        val dark = toggle("dark", R.string.widget_dark, true)
        val translucent = toggle("translucent", R.string.widget_transparency, false)
        val statistics = toggle("statistics", R.string.widget_show_stats, true)
        box.addView(Button(this).apply {
            setText(R.string.widget_apply)
            setOnClickListener {
                prefs.edit().putBoolean("dark", dark.isChecked)
                    .putBoolean("translucent", translucent.isChecked)
                    .putBoolean("statistics", statistics.isChecked).apply()
                DownloadWidget.refresh(this@WidgetSettingsActivity)
                setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id))
                finish()
            }
        })
        setContentView(ScrollView(this).apply { addView(box) })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        for (key in listOf("dark", "translucent", "statistics")) {
            window.decorView.findViewWithTag<CheckBox>(key)?.let { outState.putBoolean(key, it.isChecked) }
        }
    }
}
