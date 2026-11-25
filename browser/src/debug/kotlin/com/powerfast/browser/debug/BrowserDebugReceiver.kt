package com.powerfast.browser.debug

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.powerfast.browser.logic.Urls
import com.powerfast.browser.ui.BrowserDebugHooks

/**
 * Debug-only test seam (BUG-BROWSER-0.3.0; see docs/bugs/BROWSER_MEDIA_0.3.0.md):
 * - DUMP_MEDIA: result data = JSON of the selected tab's detected media, badge count and last long-press hit.
 * - OPEN_URL (extra "url", http/https): opens the URL in a new tab of the running browser.
 * Result code 1 = done, 0 = the browser activity is not running.
 */
class BrowserDebugReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        Handler(Looper.getMainLooper()).post {
            try {
                val c = BrowserDebugHooks.controller()
                if (c == null) {
                    pending.setResult(0, "{\"error\":\"browser not running\"}", null)
                } else when (intent.action) {
                    ACTION_OPEN -> {
                        val url = intent.getStringExtra("url")
                        if (Urls.isHttp(url)) { c.newTab(url, incognito = false, background = false); pending.setResult(1, "{\"opened\":true}", null) }
                        else pending.setResult(0, "{\"error\":\"http(s) url required\"}", null)
                    }
                    else -> pending.setResult(1, BrowserDebugHooks.dump(c), null)
                }
            } catch (e: Throwable) {
                pending.setResult(0, "{\"error\":\"" + e.javaClass.simpleName + "\"}", null)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_DUMP = "com.powerfast.browser.debug.DUMP_MEDIA"
        const val ACTION_OPEN = "com.powerfast.browser.debug.OPEN_URL"
    }
}
