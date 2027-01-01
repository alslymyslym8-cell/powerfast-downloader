package com.powerfast.browser.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.powerfast.browser.BrowserDeps
import com.powerfast.browser.logic.Urls

/** Compatibility entry for system browser intents and standalone library hosts. */
class BrowserActivity : ComponentActivity() {
    private var session: BrowserSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val url = urlFrom(intent)
        if (forward(url)) return
        if (Build.VERSION.SDK_INT >= 28) {
            try { WebView.setDataDirectorySuffix("browser") } catch (_: IllegalStateException) {}
        }
        val browser = BrowserSession(this).also { session = it }
        browser.setVisible(true)
        if (url != null && savedInstanceState == null) browser.open(url)
        setContent { BrowserApp(browser.controller()) }
    }

    private fun forward(url: String?): Boolean {
        val target = BrowserDeps.embeddedIntent(this, url) ?: return false
        startActivity(target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
        return true
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val url = urlFrom(intent)
        if (!forward(url) && url != null) session?.open(url)
    }

    private fun urlFrom(intent: Intent?): String? {
        val data = intent?.dataString ?: intent?.getStringExtra(Intent.EXTRA_TEXT)?.trim()
        return data?.takeIf { Urls.isHttp(it) && it.length < 8192 }
    }

    override fun onPause() { session?.setResumed(false); super.onPause() }
    override fun onResume() { super.onResume(); session?.setResumed(true) }
    override fun onDestroy() { session?.destroy(isFinishing); super.onDestroy() }
}
