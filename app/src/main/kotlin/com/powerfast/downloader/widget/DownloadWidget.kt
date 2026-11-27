package com.powerfast.downloader.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.text.format.Formatter
import android.view.View
import android.widget.RemoteViews
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.MainActivity
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.labelRes
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.text.NumberFormat

internal data class WidgetRow(val name: String, val state: DownloadState, val fraction: Double?)
internal data class WidgetSnapshot(
    val rows: List<WidgetRow>,
    val count: Int,
    val scheduled: Int,
    val dailyWindow: String?,
    val speed: Long,
) {
    companion object {
        fun from(items: List<DownloadItem>, window: String?): WidgetSnapshot {
            val active = items.filter { it.state == DownloadState.RUNNING }
            val displayed = (active.asSequence() + items.asSequence().filter { it.state != DownloadState.RUNNING }).take(5)
            return WidgetSnapshot(
                rows = displayed.map { item ->
                    val fraction = item.totalBytes?.takeIf { it > 0 }?.let {
                        (item.downloadedBytes.toDouble() / it).coerceIn(0.0, 1.0)
                    }
                    WidgetRow(item.fileName.take(160), item.state, fraction)
                }.toList(),
                count = items.size,
                scheduled = items.count { it.state == DownloadState.SCHEDULED },
                dailyWindow = window,
                speed = active.sumOf { it.bytesPerSecond },
            )
        }
    }
}

/** C-0170/C-0199. Subscribe only while a launcher owns at least one widget. */
class DownloadWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = refresh(context)
    override fun onEnabled(context: Context) = refresh(context)
    override fun onDisabled(context: Context) {
        updates?.cancel()
        updates = null
    }
    override fun onDeleted(context: Context, ids: IntArray) {
        ids.forEach { context.deleteSharedPreferences(preferencesName(it)) }
    }
    override fun onRestored(context: Context, oldWidgetIds: IntArray, newWidgetIds: IntArray) {
        oldWidgetIds.zip(newWidgetIds.toList()).forEach { (old, new) ->
            val previous = options(context, old)
            options(context, new).edit()
                .putBoolean("dark", previous.getBoolean("dark", true))
                .putBoolean("translucent", previous.getBoolean("translucent", false))
                .putBoolean("statistics", previous.getBoolean("statistics", true))
                .apply()
        }
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private var updates: Job? = null
        private fun preferencesName(id: Int) = "download-widget-$id"
        internal fun options(context: Context, id: Int) =
            context.getSharedPreferences(preferencesName(id), Context.MODE_PRIVATE)

        fun refresh(context: Context) {
            val app = context.applicationContext
            val manager = AppWidgetManager.getInstance(app)
            val component = ComponentName(app, DownloadWidget::class.java)
            updates?.cancel()
            if (manager.getAppWidgetIds(component).isEmpty()) return
            updates = scope.launch {
                combine(AppGraph.api.downloads, AppGraph.api.settings) { items, settings ->
                    WidgetSnapshot.from(items, settings.dailyWindow)
                }.distinctUntilChanged().conflate().collect { snapshot ->
                    for (id in manager.getAppWidgetIds(component)) {
                        manager.updateAppWidget(id, render(app, id, snapshot))
                    }
                    // Bound launcher binder updates while delivering the most recent progress.
                    delay(500)
                }
            }
        }

        private fun render(context: Context, id: Int, state: WidgetSnapshot): RemoteViews {
            val prefs = options(context, id)
            val dark = prefs.getBoolean("dark", true)
            val alpha = if (prefs.getBoolean("translucent", false)) 175 else 255
            val background = if (dark) Color.argb(alpha, 32, 33, 36) else Color.argb(alpha, 250, 250, 250)
            val text = if (dark) Color.WHITE else Color.BLACK
            val view = RemoteViews(context.packageName, R.layout.download_widget)
            view.setInt(R.id.widget_background, "setBackgroundColor", background)
            view.setTextColor(R.id.widget_heading, text)
            view.setTextColor(R.id.widget_schedule, text)
            view.setTextColor(R.id.widget_statistics, text)
            view.removeAllViews(R.id.widget_items)
            fun addRow(label: String) {
                val child = RemoteViews(context.packageName, R.layout.download_widget_row)
                child.setTextViewText(R.id.widget_row, label)
                child.setTextColor(R.id.widget_row, text)
                view.addView(R.id.widget_items, child)
            }
            if (state.rows.isEmpty()) addRow(context.getString(R.string.widget_empty))
            val percentages = NumberFormat.getPercentInstance(context.resources.configuration.locales[0])
            for (row in state.rows) {
                val status = context.getString(row.state.labelRes())
                val progress = row.fraction?.let { "$status ${percentages.format(it)}" } ?: status
                addRow(context.getString(R.string.widget_item, row.name, progress))
            }
            val scheduled = context.getString(R.string.widget_schedule, state.scheduled)
            val schedule = state.dailyWindow?.let { context.getString(R.string.widget_window, scheduled, it) } ?: scheduled
            view.setTextViewText(R.id.widget_schedule, schedule)
            view.setTextViewText(R.id.widget_statistics, context.getString(R.string.widget_summary,
                state.count, Formatter.formatShortFileSize(context, state.speed)))
            view.setViewVisibility(R.id.widget_statistics, if (prefs.getBoolean("statistics", true)) View.VISIBLE else View.GONE)
            val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            view.setOnClickPendingIntent(R.id.widget_background, PendingIntent.getActivity(context, id, open, PendingIntent.FLAG_IMMUTABLE))
            return view
        }
    }
}
