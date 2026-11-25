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
class MainActivity : AppCompatActivity() {

    private val captured = MutableStateFlow<CaptureRequest?>(null)
    private val incoming = MutableStateFlow<Incoming?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handle(intent)
        setContent {
            AppRoot(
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

    private fun handle(intent: Intent?) {
        // Tapped update notification: open the update sheet.
        if (com.powerfast.downloader.integration.AppUpdater.consumeShowRequest(intent)) return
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
        /** From the browser bridge (main process): open the quality picker for a handed-over HLS/DASH link. */
        const val ACTION_PICK_STREAM = "com.powerfast.downloader.action.PICK_STREAM"
        const val EXTRA_STREAM_TOKEN = "stream_token"
    }
}
