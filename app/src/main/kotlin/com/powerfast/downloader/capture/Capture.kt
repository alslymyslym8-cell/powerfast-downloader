package com.powerfast.downloader.capture

import android.content.Intent

/** A link handed to the app from outside: share sheet, "open with", or the launcher shortcut. */
data class CaptureRequest(val url: String?, val fromShare: Boolean, val nonce: Long = System.nanoTime())

object Capture {
    const val ACTION_ADD = "com.powerfast.downloader.action.ADD"

    private val urlRegex = Regex("""https?://[^\s<>"'«»]+""", RegexOption.IGNORE_CASE)

    fun firstUrl(text: CharSequence): String? =
        urlRegex.find(text)?.value?.trimEnd('.', ',', ';', ':', ')', ']', '}', '!', '?', '،')

    /** B-0001 (ACTION_SEND text/plain), B-0003 (ACTION_VIEW http/https), B-0166 (shortcut). */
    fun fromIntent(intent: Intent?): CaptureRequest? {
        intent ?: return null
        return when (intent.action) {
            Intent.ACTION_SEND -> {
                val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT) ?: intent.getStringExtra(Intent.EXTRA_SUBJECT)
                CaptureRequest(text?.let { firstUrl(it) }, fromShare = true)
            }
            Intent.ACTION_VIEW -> {
                val data = intent.dataString
                if (data != null && (data.startsWith("http://", true) || data.startsWith("https://", true))) {
                    CaptureRequest(data, fromShare = true)
                } else null
            }
            ACTION_ADD -> CaptureRequest(null, fromShare = false)
            else -> null
        }
    }
}
