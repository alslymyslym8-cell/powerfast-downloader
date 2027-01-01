package com.powerfast.downloader

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.powerfast.downloader.capture.Capture
import com.powerfast.downloader.capture.CaptureRequest
import com.powerfast.downloader.capture.Incoming
import com.powerfast.downloader.capture.IncomingCapture
import com.powerfast.downloader.ui.AppRoot
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Single activity. AppCompatActivity so per-app language (AppCompatDelegate.setApplicationLocales)
 * also works below Android 13. Shared and opened links arrive here (B-0001, B-0003) and open the add sheet;
 * magnet: links and .torrent files open the torrent add dialog; streams from the browser open the quality picker.
 */
class BrowserOpenRequest(val url: String?)

class MainActivity : AppCompatActivity() {

    private lateinit var browser: com.powerfast.browser.ui.BrowserSession
    private val browserRequest = MutableStateFlow<BrowserOpenRequest?>(null)
    private val captured = MutableStateFlow<CaptureRequest?>(null)
    private val incoming = MutableStateFlow<Incoming?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        browser = com.powerfast.browser.ui.BrowserSession(this, edgeToEdge = true)
        // Reopened from Recents: the system replays the intent that first created the task (a share, a magnet, a
        // stream hand-off). It was handled then; handling it again would reopen an old sheet (audit ANDROID-5).
        if (savedInstanceState == null && !launchedFromHistory(intent)) handle(intent)
        setContent {
            AppRoot(
                browser = browser,
                browserRequest = browserRequest,
                onBrowserConsumed = { browserRequest.value = null },
                captured = captured,
                onCaptureConsumed = { captured.value = null },
                incoming = incoming,
                onIncomingConsumed = { incoming.value = null },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }

    override fun onResume() {
        super.onResume()
        browser.setResumed(true)
    }

    override fun onPause() {
        browser.setResumed(false)
        super.onPause()
    }

    override fun onStart() {
        super.onStart()
        com.powerfast.downloads.vault.PrivateFolder.get(this).onReturn()
    }

    override fun onStop() {
        // Leaving the app locks the private folder.
        if (!isChangingConfigurations) com.powerfast.downloads.vault.PrivateFolder.get(this).onLeave()
        super.onStop()
    }

    override fun onDestroy() {
        browser.destroy(isFinishing)
        super.onDestroy()
    }

    private fun handle(intent: Intent?) {
        if (intent?.action == ACTION_OPEN_BROWSER ||
            intent?.action == com.powerfast.downloads.r1ac.R1acActions.OPEN_BROWSER) {
            val url = intent.dataString?.takeIf { it.length < 8192 && com.powerfast.browser.logic.Urls.isHttp(it) }
            browserRequest.value = BrowserOpenRequest(url)
            return
        }
        // Tapped update notification: open the update sheet.
        if (com.powerfast.downloader.integration.AppUpdater.consumeShowRequest(intent)) return
        // Integration R1 (B-0002 / C-0447, audit S-13): the one SEND_MULTIPLE filter is here; team B's batch screen
        // (links and shared link-list files, sort, de-duplicate, confirm) shows it. R1abActivity is not exported.
        if (intent?.action == Intent.ACTION_SEND_MULTIPLE) {
            val forward = Intent(intent).setClass(this, com.powerfast.downloader.r1ab.R1abActivity::class.java)
                .putExtra(com.powerfast.downloader.r1ab.R1ab.EXTRA_ROUTE, com.powerfast.downloader.r1ab.R1ab.ROUTE_BATCH)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            forward.setPackage(null)
            runCatching { startActivity(forward) }
            return
        }
        // R1a Team C: notification commands, the tile, the add API with extras, several shared links.
        if (com.powerfast.downloader.r1ac.R1acIntents.handle(this, intent)) return
        val debuggable = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val r1b = IncomingCapture.fromIntent(intent, debuggable)
        if (r1b != null) {
            incoming.value = r1b
            return
        }
        // R1a team B: rich requests (several links, intent API, link-list files) and quick auto-add.
        if (com.powerfast.downloader.r1ab.R1ab.intercept(this, intent)) return
        Capture.fromIntent(intent)?.let { captured.value = it }
    }

    companion object {
        const val ACTION_OPEN_BROWSER = "com.powerfast.downloader.action.OPEN_BROWSER_TAB"
        fun launchedFromHistory(intent: Intent?): Boolean =
            intent != null && (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0

        /** From the browser bridge (main process): open the quality picker for a handed-over HLS/DASH link. */
        const val ACTION_PICK_STREAM = "com.powerfast.downloader.action.PICK_STREAM"
        const val EXTRA_STREAM_TOKEN = "stream_token"
    }
}
