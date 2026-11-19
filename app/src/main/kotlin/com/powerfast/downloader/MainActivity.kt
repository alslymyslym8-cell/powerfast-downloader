package com.powerfast.downloader

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.powerfast.downloader.capture.Capture
import com.powerfast.downloader.capture.CaptureRequest
import com.powerfast.downloader.ui.AppRoot
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Single activity. AppCompatActivity so per-app language (AppCompatDelegate.setApplicationLocales)
 * also works below Android 13. Shared and opened links arrive here (B-0001, B-0003) and open the add sheet.
 */
class MainActivity : AppCompatActivity() {

    private val captured = MutableStateFlow<CaptureRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handle(intent)
        setContent {
            AppRoot(captured = captured, onCaptureConsumed = { captured.value = null })
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent?) {
        Capture.fromIntent(intent)?.let { captured.value = it }
    }
}
