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
        // Reopened from Recents: the system replays the intent that first created the task (a share, a magnet, a
        // stream hand-off). It was handled then; handling it again would reopen an old sheet (audit ANDROID-5).
        if (savedInstanceState == null && !launchedFromHistory(intent)) handle(intent)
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
        val r1b = IncomingCapture.fromIntent(intent)
        if (r1b != null) {
            incoming.value = r1b
            return
        }
        Capture.fromIntent(intent)?.let { captured.value = it }
    }

    companion object {
        fun launchedFromHistory(intent: Intent?): Boolean =
            intent != null && (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0

        /** From the browser bridge (main process): open the quality picker for a handed-over HLS/DASH link. */
        const val ACTION_PICK_STREAM = "com.powerfast.downloader.action.PICK_STREAM"
        const val EXTRA_STREAM_TOKEN = "stream_token"
    }
}
