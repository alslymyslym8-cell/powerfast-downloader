package com.powerfast.browser.ui

import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

enum class BrowserSettingsSection { GENERAL, ADBLOCK, SITES }

/** Activity-owned tab session. Register results before the host starts, create WebViews only on demand. */
class BrowserSession(internal val activity: ComponentActivity, private val edgeToEdge: Boolean = false) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    var activeController by mutableStateOf<BrowserController?>(null)
        private set
    internal var visible = false
        private set
    private var resumed = false
    private var fullscreen = false
    var recovery by mutableStateOf<com.powerfast.model.DownloadItem?>(null)
    var onRecovered: (Long) -> Unit = {}
    var onExit: () -> Unit = { activity.finish() }
    var onSettings: ((BrowserSettingsSection) -> Unit)? = null

    private var fileCallback: ((Array<Uri>?) -> Unit)? = null
    private val filePicker = activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val callback = fileCallback
        fileCallback = null
        callback?.invoke(WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data))
    }
    internal var onImportPicked: ((Uri) -> Unit)? = null
    internal var onExportPicked: ((Uri) -> Unit)? = null
    internal val importBookmarks = activity.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onImportPicked?.invoke(uri)
    }
    internal val exportBookmarks = activity.registerForActivityResult(ActivityResultContracts.CreateDocument("text/html")) { uri ->
        if (uri != null) onExportPicked?.invoke(uri)
    }

    internal var onPagePicked: ((Uri) -> Unit)? = null
    internal val savePage = activity.registerForActivityResult(ActivityResultContracts.CreateDocument("text/html")) { uri ->
        if (uri != null) onPagePicked?.invoke(uri)
    }

    internal var onCallPicked: ((Uri) -> Unit)? = null
    internal val saveCall = activity.registerForActivityResult(ActivityResultContracts.CreateDocument("video/webm")) { uri ->
        if (uri != null) onCallPicked?.invoke(uri)
    }

    fun controller(): BrowserController = activeController ?: BrowserController(this, scope).also {
        activeController = it
        BrowserDebugHooks.attach(it)
        it.start()
    }

    fun open(url: String) = controller().openLink(url)

    fun setVisible(value: Boolean) {
        if (visible == value) return
        visible = value
        activeController?.let { controller ->
            if (value) controller.tab?.let(controller::ensureEngine)
            else controller.leaveBrowserTab()
        }
        updateVisibility()
    }

    fun setResumed(value: Boolean) {
        resumed = value
        if (!value) activeController?.saveTabs()
        updateVisibility()
    }

    internal fun updateVisibility() {
        val engine = activeController?.tab?.engineTab ?: return
        if (visible && resumed) engine.onResume() else engine.onPause()
    }

    internal fun pickFiles(intent: Intent, deliver: (Array<Uri>?) -> Unit): Boolean {
        fileCallback?.invoke(null)
        fileCallback = deliver
        return try {
            filePicker.launch(intent)
            true
        } catch (_: Exception) {
            fileCallback = null
            false
        }
    }

    internal fun setFullscreen(on: Boolean) {
        if (on == fullscreen) return
        fullscreen = on
        val window = activity.window
        val insets = WindowInsetsControllerCompat(window, window.decorView)
        if (on) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            insets.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insets.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            WindowCompat.setDecorFitsSystemWindows(window, !edgeToEdge)
            insets.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    fun destroy(finishing: Boolean) {
        fileCallback?.invoke(null)
        fileCallback = null
        activeController?.let {
            BrowserDebugHooks.detach(it)
            it.destroy(finishing)
        }
        scope.cancel()
    }
}
