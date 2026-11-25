package com.powerfast.browser.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.powerfast.browser.R
import com.powerfast.parity.browser.PasteAndGo

/**
 * Team R2b browser additions kept in one file so the R1b files change by single lines only:
 * reopen a closed tab (B-0176), clone the tab (B-0173), paste-and-go (B-0179) and clear browsing data on exit
 * (B-0212). Private tabs are never remembered for reopening.
 */
internal object R2bBrowser {
    private const val MAX_CLOSED = 25
    private val closed = ArrayDeque<String>()

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences("pf_browser_r2b", Context.MODE_PRIVATE)
    fun clearOnExit(context: Context): Boolean = prefs(context).getBoolean("clearOnExit", false)
    fun setClearOnExit(context: Context, on: Boolean) = prefs(context).edit().putBoolean("clearOnExit", on).apply()

    val hasClosed: Boolean get() = synchronized(closed) { closed.isNotEmpty() }

    /** Called from BrowserController.close before the tab goes away. */
    fun onTabClosed(t: TabState) {
        if (t.incognito || t.isBlank || !(t.url.startsWith("http://") || t.url.startsWith("https://"))) return
        synchronized(closed) { closed.remove(t.url); closed.addFirst(t.url); while (closed.size > MAX_CLOSED) closed.removeLast() }
    }

    fun reopen(c: BrowserController): Boolean {
        val url = synchronized(closed) { closed.removeFirstOrNull() } ?: return false
        c.newTab(url, false, false)
        return true
    }

    fun clone(c: BrowserController) {
        val t = c.tab ?: return
        if (t.isBlank) return
        c.newTab(t.url, t.incognito, false)
    }

    /** The clipboard is read only when the user taps the menu row. A link is opened, other text is searched. */
    fun pasteAndGo(c: BrowserController): Boolean {
        val cm = c.activity.getSystemService(ClipboardManager::class.java) ?: return false
        val text = runCatching { cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(c.activity)?.toString() }.getOrNull()
        return when (val target = PasteAndGo.target(text)) {
            is PasteAndGo.Target.Url -> { c.load(target.url); true }
            is PasteAndGo.Target.Search -> { c.submitAddress(target.query); true }
            null -> false
        }
    }

    /** Called from BrowserController.onActivityFinishing. */
    fun onExit(c: BrowserController) {
        if (!clearOnExit(c.activity)) return
        synchronized(closed) { closed.clear() }
        runCatching { c.clearBrowsingData(history = true, cookies = true, cache = true) }
    }
}

/** Rows for the options menu. */
@Composable
internal fun R2bMenuRows(c: BrowserController, close: () -> Unit) {
    var clear by remember { mutableStateOf(R2bBrowser.clearOnExit(c.activity)) }
    MenuRow(stringResource(R.string.r2b_paste_and_go)) { R2bBrowser.pasteAndGo(c); close() }
    if (c.tab?.isBlank == false) MenuRow(stringResource(R.string.r2b_clone_tab)) { R2bBrowser.clone(c); close() }
    if (R2bBrowser.hasClosed) MenuRow(stringResource(R.string.r2b_reopen_tab)) { R2bBrowser.reopen(c); close() }
    SwitchRow(stringResource(R.string.r2b_clear_on_exit), clear, stringResource(R.string.r2b_clear_on_exit_sub)) { clear = it; R2bBrowser.setClearOnExit(c.activity, it) }
}
