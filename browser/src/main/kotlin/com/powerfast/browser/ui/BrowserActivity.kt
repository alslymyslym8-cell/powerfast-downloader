package com.powerfast.browser.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.powerfast.browser.logic.Urls
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * Built-in browser screen, process ":browser" (ADR-008). Configuration changes are handled in place
 * (manifest configChanges) so WebViews survive rotation. Incoming VIEW intents (system browser entry,
 * B-0269) are accepted for http/https only.
 */
class BrowserActivity : ComponentActivity() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    lateinit var controller: BrowserController
        private set

    private var fileCallback: ((Array<Uri>?) -> Unit)? = null
    private val filePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        fileCallback?.invoke(WebChromeClient.FileChooserParams.parseResult(r.resultCode, r.data))
        fileCallback = null
    }
    var onExportPicked: ((Uri) -> Unit)? = null
    var onImportPicked: ((Uri) -> Unit)? = null
    val exportBookmarks = registerForActivityResult(ActivityResultContracts.CreateDocument("text/html")) { uri -> if (uri != null) onExportPicked?.invoke(uri) }
    val importBookmarks = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) onImportPicked?.invoke(uri) }

    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT >= 28) {
            // The browser process keeps its own WebView data directory (cookies, cache) apart from any other process.
            try { WebView.setDataDirectorySuffix("browser") } catch (e: IllegalStateException) { }
        }
        super.onCreate(savedInstanceState)
        controller = BrowserController(this, scope)
        controller.start(urlFrom(intent))
        setContent { BrowserApp(controller) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        urlFrom(intent)?.let { controller.newTab(it, incognito = false, background = false) }
    }

    private fun urlFrom(intent: Intent?): String? {
        val shared = intent?.getCharSequenceExtra(Intent.EXTRA_TEXT)
        val data = intent?.dataString ?: shared?.let { android.util.Patterns.WEB_URL.matcher(it) }?.let { match ->
            generateSequence { if (match.find()) match.group() else null }.firstOrNull { Urls.isHttp(it) }
        }
        return data?.takeIf { Urls.isHttp(it) && it.length < 8192 }
    }

    /** onShowFileChooser (B-0195): the system picker; the result goes back to the page only. */
    fun pickFiles(intent: Intent, deliver: (Array<Uri>?) -> Unit): Boolean {
        fileCallback?.invoke(null)
        fileCallback = deliver
        return try { filePicker.launch(intent); true } catch (e: Exception) { fileCallback = null; false }
    }

    fun setFullscreen(on: Boolean) {
        val c = WindowInsetsControllerCompat(window, window.decorView)
        if (on) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            c.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            c.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            c.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onPause() {
        super.onPause()
        controller.tab?.engineTab?.onPause()
        controller.saveTabs()
    }

    override fun onResume() {
        super.onResume()
        controller.tab?.engineTab?.onResume()
    }

    override fun onDestroy() {
        if (isFinishing) controller.onActivityFinishing()
        controller.tabs.forEach { it.engineTab?.destroy(); it.engineTab = null }
        scope.cancel()
        super.onDestroy()
    }
}
