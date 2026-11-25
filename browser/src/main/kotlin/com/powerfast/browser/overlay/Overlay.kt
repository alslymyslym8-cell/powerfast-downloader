package com.powerfast.browser.overlay

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.powerfast.browser.BrowserDeps
import com.powerfast.browser.R
import com.powerfast.browser.logic.OverlayFormat
import com.powerfast.browser.logic.OverlayPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/** Overlay settings store (main process). */
class OverlaySettings private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("pf_overlay", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())
    val flow: StateFlow<OverlayPrefs> = state
    val current: OverlayPrefs get() = state.value

    fun update(t: (OverlayPrefs) -> OverlayPrefs) {
        val n = t(state.value)
        prefs.edit()
            .putBoolean("enabled", n.enabled).putBoolean("pct", n.showPercent).putBoolean("speed", n.showSpeed).putBoolean("eta", n.showEta)
            .putBoolean("count", n.showCount).putBoolean("names", n.showNames).putLong("text", n.textColor).putLong("bg", n.backgroundColor)
            .putLong("bar", n.progressColor).putInt("alpha", n.transparency).putInt("width", n.widthDp).putInt("line", n.lineHeightDp)
            .putInt("size", n.textSizeSp).putString("v", n.vertical).putString("h", n.horizontal).putInt("x", n.offsetXDp).putInt("y", n.offsetYDp)
            .apply()
        state.value = n
    }

    private fun read(): OverlayPrefs {
        val d = OverlayPrefs()
        val p = prefs
        return OverlayPrefs(
            p.getBoolean("enabled", d.enabled), p.getBoolean("pct", d.showPercent), p.getBoolean("speed", d.showSpeed), p.getBoolean("eta", d.showEta),
            p.getBoolean("count", d.showCount), p.getBoolean("names", d.showNames), p.getLong("text", d.textColor), p.getLong("bg", d.backgroundColor),
            p.getLong("bar", d.progressColor), p.getInt("alpha", d.transparency), p.getInt("width", d.widthDp), p.getInt("line", d.lineHeightDp),
            p.getInt("size", d.textSizeSp), p.getString("v", d.vertical) ?: d.vertical, p.getString("h", d.horizontal) ?: d.horizontal,
            p.getInt("x", d.offsetXDp), p.getInt("y", d.offsetYDp),
        )
    }

    companion object {
        @Volatile private var instance: OverlaySettings? = null
        fun get(c: Context) = instance ?: synchronized(this) { instance ?: OverlaySettings(c).also { instance = it } }
    }
}

/** Entry points for the lead: call [sync] from the app (main process) when it starts and after settings change. */
object OverlayControl {
    fun canDraw(context: Context): Boolean = Settings.canDrawOverlays(context)

    /** Opens the system "Display over other apps" page for this app (sideloaded apps may first need "Allow restricted settings"). */
    fun permissionIntent(context: Context): Intent =
        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun sync(context: Context) {
        val want = OverlaySettings.get(context).current.enabled && canDraw(context)
        val i = Intent(context, OverlayService::class.java)
        try { if (want) context.startService(i) else context.stopService(i) } catch (e: IllegalStateException) { /* background start not allowed; retried on next foreground sync */ }
    }
}

/**
 * Floating progress window over all apps (FR-221 C-0175, C-0176). Main process; reads DownloadsApi.downloads
 * through the BrowserHost seam. Not touchable or focusable, so it never blocks other apps. Without the
 * "display over other apps" permission it does not start, and nothing else changes.
 */
class OverlayService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var view: LinearLayout? = null
    private var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val api = BrowserDeps.downloads(this)
        if (!Settings.canDrawOverlays(this) || api == null || !OverlaySettings.get(this).current.enabled) { stopSelf(); return START_NOT_STICKY }
        if (job == null) job = scope.launch {
            // r1b: torrents and stream jobs join the list (BrowserDeps.extraTransfers); a failing extra source is ignored.
            val extras = (BrowserDeps.extraTransfers ?: kotlinx.coroutines.flow.flowOf(emptyList()))
                .onStart { emit(emptyList()) }
                .catch { emit(emptyList()) }
            combine(api.downloads, extras, OverlaySettings.get(this@OverlayService).flow) { list, extra, prefs -> (list + extra) to prefs }.collect { (list, prefs) ->
                if (!prefs.enabled) { stopSelf(); return@collect }
                render(OverlayFormat.content(list, prefs, OverlayFormat.Labels(
                    count = { n -> resources.getQuantityString(R.plurals.overlay_count, n, n) },
                    eta = { e -> getString(R.string.overlay_eta, e) },
                )), prefs)
            }
        }
        return START_STICKY
    }

    private fun dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    private fun render(c: com.powerfast.browser.logic.OverlayContent, p: OverlayPrefs) {
        val wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        if (!c.visible) { view?.let { try { wm.removeView(it) } catch (e: Exception) {} }; view = null; return }
        val v = view ?: LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }.also { layout ->
            val lp = WindowManager.LayoutParams(dp(p.widthDp), WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT)
            applyPosition(lp, p)
            try { wm.addView(layout, lp) } catch (e: Exception) { stopSelf(); return }
            view = layout
        }
        val alpha = OverlayFormat.alpha(p.transparency)
        v.background = GradientDrawable().apply { cornerRadius = dp(6).toFloat(); setColor(p.backgroundColor.toInt()); this.alpha = alpha }
        v.setPadding(dp(8), dp(4), dp(8), dp(4))
        v.removeAllViews()
        fun line(text: String) = TextView(this).apply {
            this.text = text
            setTextColor(p.textColor.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, p.textSizeSp.toFloat())
            minHeight = 0
            height = dp(p.lineHeightDp) / 2 + dp(p.textSizeSp)
            textDirection = View.TEXT_DIRECTION_LOCALE
            maxLines = 1
        }
        v.addView(line(c.summary))
        c.fraction?.let { f ->
            v.addView(ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 1000; progress = (f * 1000).toInt()
                progressTintList = android.content.res.ColorStateList.valueOf(p.progressColor.toInt())
            }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(4)))
        }
        for (l in c.lines) v.addView(line(l))
        (v.layoutParams as? WindowManager.LayoutParams)?.let { lp ->
            lp.width = dp(p.widthDp); applyPosition(lp, p)
            try { wm.updateViewLayout(v, lp) } catch (e: Exception) {}
        }
    }

    private fun applyPosition(lp: WindowManager.LayoutParams, p: OverlayPrefs) {
        val vg = when (p.vertical) { "BOTTOM" -> Gravity.BOTTOM; "CENTER" -> Gravity.CENTER_VERTICAL; else -> Gravity.TOP }
        val hg = when (p.horizontal) { "START" -> Gravity.START; "CENTER" -> Gravity.CENTER_HORIZONTAL; else -> Gravity.END }
        lp.gravity = vg or hg
        lp.x = dp(p.offsetXDp); lp.y = dp(p.offsetYDp)
    }

    override fun onDestroy() {
        view?.let { try { (getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(it) } catch (e: Exception) {} }
        view = null
        scope.cancel()
        super.onDestroy()
    }
}
