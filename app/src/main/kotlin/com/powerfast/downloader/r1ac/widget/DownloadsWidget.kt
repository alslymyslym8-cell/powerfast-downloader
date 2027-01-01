package com.powerfast.downloader.r1ac.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.view.View
import android.widget.RemoteViews
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.r1ac.K
import com.powerfast.downloader.r1ac.PrefStep
import com.powerfast.downloader.r1ac.PrefSwitch
import com.powerfast.downloader.r1ac.R1acApp
import com.powerfast.downloader.r1ac.R1acLive
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.theme.PowerFastTheme
import com.powerfast.downloads.notify.NotificationActionReceiver
import com.powerfast.downloads.r1ac.R1acActions
import com.powerfast.downloads.r1ac.R1acCommandReceiver
import com.powerfast.downloads.r1ac.R1acControl
import com.powerfast.downloads.r1ac.R1acStore
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** What the widget shows, kept apart from the Android views. */
object WidgetModel {
    const val MAX_ROWS = 5

    private fun rank(s: DownloadState): Int = when (s) {
        DownloadState.RUNNING, DownloadState.PROBING, DownloadState.VERIFYING -> 0
        DownloadState.RETRYING, DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI -> 1
        DownloadState.QUEUED, DownloadState.SCHEDULED -> 2
        DownloadState.PAUSED -> 3
        DownloadState.FAILED -> 4
        else -> 9
    }

    /** Up to five unfinished downloads: running first, then waiting, queued, paused, failed (C-0170). */
    fun rows(items: List<DownloadItem>): List<DownloadItem> =
        items.filter { rank(it.state) < 9 }.sortedWith(compareBy({ rank(it.state) }, { it.queuePosition })).take(MAX_ROWS)

    fun activeCount(items: List<DownloadItem>): Int = items.count { rank(it.state) <= 1 }

    fun totalSpeed(items: List<DownloadItem>): Long = items.filter { it.state == DownloadState.RUNNING }.sumOf { it.bytesPerSecond }

    fun scheduled(items: List<DownloadItem>): Boolean = items.any { it.state == DownloadState.SCHEDULED }

    /** Background colour: [transparencyPercent] 0 = solid, 100 = fully see-through. */
    fun background(dark: Boolean, transparencyPercent: Int): Int {
        val alpha = (255 * (100 - transparencyPercent.coerceIn(0, 100)) / 100)
        val rgb = if (dark) 0x1B2125 else 0xFFFFFF
        return (alpha shl 24) or rgb
    }
}

/** Home-screen widget (C-0170, C-0199; WidgetTiles.dc.html): up to five downloads with progress, totals, Start all / Stop all / Add. */
class DownloadsWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        refresh(context)
    }

    companion object {
        private val rowIds = intArrayOf(R.id.r1ac_row1, R.id.r1ac_row2, R.id.r1ac_row3, R.id.r1ac_row4, R.id.r1ac_row5)
        private val nameIds = intArrayOf(R.id.r1ac_name1, R.id.r1ac_name2, R.id.r1ac_name3, R.id.r1ac_name4, R.id.r1ac_name5)
        private val barIds = intArrayOf(R.id.r1ac_bar1, R.id.r1ac_bar2, R.id.r1ac_bar3, R.id.r1ac_bar4, R.id.r1ac_bar5)
        private val stateIds = intArrayOf(R.id.r1ac_state1, R.id.r1ac_state2, R.id.r1ac_state3, R.id.r1ac_state4, R.id.r1ac_state5)

        /** Reads the list once and redraws (settings changed, widget added, system update period). */
        fun refresh(context: Context) {
            val app = context.applicationContext
            CoroutineScope(Dispatchers.Default).launch {
                val list = runCatching { withTimeoutOrNull(3_000) { AppGraph.api.downloads.first() } }.getOrNull() ?: emptyList()
                runCatching { update(app, list) }
            }
        }

        fun update(context: Context, items: List<DownloadItem>) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, DownloadsWidget::class.java))
            if (ids.isEmpty()) return
            manager.updateAppWidget(ids, build(context, items))
        }

        private fun stateText(context: Context, item: DownloadItem): String {
            val pct = Fmt.percent(item)?.let { Fmt.num(it) + "%" }
            val label = context.getString(
                when (item.state) {
                    DownloadState.RUNNING, DownloadState.PROBING -> R.string.r1ac_w_state_running
                    DownloadState.VERIFYING -> R.string.r1ac_w_state_verifying
                    DownloadState.PAUSED -> R.string.r1ac_w_state_paused
                    DownloadState.FAILED -> R.string.r1ac_w_state_failed
                    DownloadState.SCHEDULED -> R.string.r1ac_w_state_scheduled
                    DownloadState.QUEUED -> R.string.r1ac_w_state_queued
                    else -> R.string.r1ac_w_state_waiting
                },
            )
            return listOfNotNull(label, pct).joinToString(" · ")
        }

        fun build(context: Context, items: List<DownloadItem>): RemoteViews {
            val p = R1acStore.prefs(context)
            val dark = p.getBoolean(K.WIDGET_DARK, false)
            val text = if (dark) 0xFFE1E6EA.toInt() else 0xFF15202B.toInt()
            val secondary = if (dark) 0xFFBFC8D0.toInt() else 0xFF4A5560.toInt()
            val v = RemoteViews(context.packageName, R.layout.r1ac_widget)
            v.setInt(R.id.r1ac_root, "setBackgroundColor", WidgetModel.background(dark, p.getInt(K.WIDGET_ALPHA, 0)))
            v.setTextColor(R.id.r1ac_title, text)
            v.setTextColor(R.id.r1ac_stats, secondary)
            v.setTextColor(R.id.r1ac_empty, secondary)
            for (id in intArrayOf(R.id.r1ac_btn_start, R.id.r1ac_btn_stop, R.id.r1ac_btn_add)) v.setTextColor(id, text)

            val active = WidgetModel.activeCount(items)
            if (p.getBoolean(K.WIDGET_STATS, true)) {
                val parts = listOfNotNull(
                    context.getString(R.string.r1ac_w_active, Fmt.num(active)),
                    if (active > 0) context.getString(R.string.speed_per_second, Fmt.bytes(WidgetModel.totalSpeed(items))) else null,
                    if (WidgetModel.scheduled(items)) context.getString(R.string.r1ac_w_scheduled) else null,
                )
                v.setTextViewText(R.id.r1ac_stats, parts.joinToString(" · "))
                v.setViewVisibility(R.id.r1ac_stats, View.VISIBLE)
            } else {
                v.setViewVisibility(R.id.r1ac_stats, View.GONE)
            }

            val rows = WidgetModel.rows(items)
            v.setViewVisibility(R.id.r1ac_empty, if (rows.isEmpty()) View.VISIBLE else View.GONE)
            for (i in 0 until WidgetModel.MAX_ROWS) {
                val item = rows.getOrNull(i)
                if (item == null) {
                    v.setViewVisibility(rowIds[i], View.GONE)
                    continue
                }
                v.setViewVisibility(rowIds[i], View.VISIBLE)
                v.setTextViewText(nameIds[i], item.fileName)
                v.setTextColor(nameIds[i], text)
                val state = stateText(context, item)
                v.setTextViewText(stateIds[i], state)
                v.setTextColor(stateIds[i], secondary)
                val pct = Fmt.percent(item)
                v.setProgressBar(barIds[i], 100, pct ?: 0, pct == null && item.state == DownloadState.RUNNING)
                v.setContentDescription(rowIds[i], item.fileName + ", " + state)
                // A tap on a row pauses a running download or resumes a stopped one.
                val action = when (item.state) {
                    DownloadState.PAUSED -> NotificationActionReceiver.ACTION_RESUME
                    DownloadState.FAILED -> NotificationActionReceiver.ACTION_RETRY
                    else -> NotificationActionReceiver.ACTION_PAUSE
                }
                val intent = Intent(context, NotificationActionReceiver::class.java).setAction(action).putExtra(NotificationActionReceiver.EXTRA_ID, item.id)
                v.setOnClickPendingIntent(
                    rowIds[i],
                    PendingIntent.getBroadcast(context, 0x5700 + i, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT),
                )
            }

            v.setOnClickPendingIntent(R.id.r1ac_btn_start, R1acCommandReceiver.pending(context, R1acActions.START_ALL))
            v.setOnClickPendingIntent(R.id.r1ac_btn_stop, R1acCommandReceiver.pending(context, R1acActions.STOP_ALL))
            activity(context, R1acActions.OPEN_ADD, 0x5711)?.let { v.setOnClickPendingIntent(R.id.r1ac_btn_add, it) }
            activity(context, null, 0x5712)?.let { v.setOnClickPendingIntent(R.id.r1ac_title, it) }
            return v
        }

        internal fun activity(context: Context, action: String?, requestCode: Int): PendingIntent? {
            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
            val i = (if (action == null) launch else Intent(action).setComponent(launch.component)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return PendingIntent.getActivity(context, requestCode, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        }
    }
}

/** Widget configuration (C-0199): dark theme, transparency, statistics. Opened when a widget is added and from Settings. */
class WidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val widgetId = intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
        setResult(RESULT_CANCELED, result)
        setContent {
            PowerFastTheme(theme = "system", dynamicColor = true) {
                R1acLive.tick
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.safeDrawingPadding().padding(16.dp)) {
                        Text(stringResource(R.string.r1ac_w_group_widget), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                        PrefSwitch(K.WIDGET_DARK, false, stringResource(R.string.r1ac_w_dark))
                        PrefStep(K.WIDGET_ALPHA, 0, stringResource(R.string.r1ac_w_alpha), 0..100, step = 10, format = { Fmt.num(it) + "%" })
                        PrefSwitch(K.WIDGET_STATS, true, stringResource(R.string.r1ac_w_stats), stringResource(R.string.r1ac_w_stats_note))
                        Button(
                            onClick = {
                                DownloadsWidget.refresh(applicationContext)
                                setResult(RESULT_OK, result)
                                finish()
                            },
                            modifier = Modifier.padding(top = 16.dp),
                        ) { Text(stringResource(R.string.action_save)) }
                    }
                }
            }
        }
    }
}

/** What a Quick Settings tile does (C-0200). */
enum class TileAction(val code: String, val label: Int) {
    TOGGLE("toggle", R.string.r1ac_tile_toggle),
    LIST("list", R.string.r1ac_tile_list),
    ADD("add", R.string.r1ac_tile_add),
    BROWSER("browser", R.string.r1ac_tile_browser),
    SETTINGS("settings", R.string.r1ac_tile_settings);

    companion object {
        fun of(code: String?, default: TileAction): TileAction = entries.firstOrNull { it.code == code } ?: default
    }
}

object Tiles {
    fun requestUpdate(context: Context) {
        runCatching { TileService.requestListeningState(context, ComponentName(context, PfTile1::class.java)) }
        runCatching { TileService.requestListeningState(context, ComponentName(context, PfTile2::class.java)) }
    }
}

/**
 * Quick Settings tile (C-0171, C-0200). The default action starts or stops all downloads; the tile is "on"
 * while downloads are active. A long press opens the app's settings (QS_TILE_PREFERENCES).
 */
abstract class BaseTile(private val number: Int, private val defaultAction: TileAction) : TileService() {
    private val scope = CoroutineScope(Dispatchers.Default)

    private fun action(): TileAction = TileAction.of(R1acStore.prefs(this).getString(K.tile(number), null), defaultAction)

    override fun onStartListening() {
        super.onStartListening()
        val a = action()
        scope.launch {
            val items = runCatching { withTimeoutOrNull(2_000) { AppGraph.api.downloads.first() } }.getOrNull() ?: emptyList()
            val active = items.count { it.state in R1acApp.ACTIVE }
            val anything = active > 0 || R1acControl.othersActive()
            runCatching {
                val tile = qsTile ?: return@runCatching
                if (a == TileAction.TOGGLE) {
                    tile.state = if (anything) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
                    tile.label = getString(if (anything) R.string.action_stop_all else R.string.action_start_all)
                } else {
                    tile.state = Tile.STATE_INACTIVE
                    tile.label = getString(a.label)
                }
                val sub = getString(R.string.r1ac_w_active, Fmt.num(active))
                if (Build.VERSION.SDK_INT >= 29) tile.subtitle = sub
                tile.contentDescription = tile.label.toString() + ", " + sub
                tile.updateTile()
            }
        }
    }

    override fun onClick() {
        super.onClick()
        when (action()) {
            TileAction.TOGGLE -> scope.launch {
                runCatching {
                    val items = withTimeoutOrNull(2_000) { AppGraph.api.downloads.first() } ?: emptyList()
                    if (items.any { it.state in R1acApp.ACTIVE } || R1acControl.othersActive()) R1acControl.stopAll(applicationContext) else R1acControl.startAll(applicationContext)
                }
                Tiles.requestUpdate(applicationContext)
            }
            TileAction.LIST -> open(null)
            TileAction.ADD -> open(R1acActions.OPEN_ADD)
            TileAction.BROWSER -> open(R1acActions.OPEN_BROWSER)
            TileAction.SETTINGS -> open(R1acActions.OPEN_SETTINGS)
        }
    }

    @Suppress("DEPRECATION")
    private fun open(action: String?) {
        runCatching {
            if (Build.VERSION.SDK_INT >= 34) {
                val pi = DownloadsWidget.activity(this, action, 0x5720 + number) ?: return
                startActivityAndCollapse(pi)
            } else {
                val launch = packageManager.getLaunchIntentForPackage(packageName) ?: return
                val i = (if (action == null) launch else Intent(action).setComponent(launch.component)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivityAndCollapse(i)
            }
        }
    }
}

class PfTile1 : BaseTile(1, TileAction.TOGGLE)

class PfTile2 : BaseTile(2, TileAction.ADD)
