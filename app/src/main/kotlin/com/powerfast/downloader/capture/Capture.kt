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

/** A request for an R1b engine: a torrent (magnet: or .torrent) or an HLS/DASH stream handed over by the browser. */
sealed interface Incoming {
    data class Torrent(val source: com.powerfast.torrent.TorrentSource, val nonce: Long = System.nanoTime()) : Incoming
    data class Stream(val pick: com.powerfast.downloader.ui.streams.StreamPick) : Incoming
}

object IncomingCapture {
    private const val TORRENT_MIME = "application/x-bittorrent"

    private fun looksLikeTorrent(uri: android.net.Uri?, type: String?): Boolean {
        if (uri == null) return false
        val scheme = uri.scheme?.lowercase()
        if (scheme != "content" && scheme != "file") return false
        return type.equals(TORRENT_MIME, ignoreCase = true) || (uri.path ?: "").lowercase().endsWith(".torrent")
    }

    /**
     * Debug seam for the emulator tests (branch e2e-media), honoured only in debuggable builds:
     * `adb shell am start -n <pkg>/com.powerfast.downloader.MainActivity -a com.powerfast.downloader.debug.PICK_STREAM --es url <manifest>`
     * opens the quality picker for the URL exactly as a browser hand-off does (no headers).
     */
    const val ACTION_DEBUG_PICK_STREAM = "com.powerfast.downloader.debug.PICK_STREAM"
    const val EXTRA_DEBUG_URL = "url"

    /**
     * An "open with" of an http(s) link whose type is HLS / DASH goes straight to the quality picker: the type is
     * known only here (a URL like /playlist?id=1 says nothing), so it must not be lost on the way to the add sheet.
     */
    fun streamFromView(url: String?, type: String?): Incoming.Stream? {
        val u = url ?: return null
        if (!(u.startsWith("http://", true) || u.startsWith("https://", true))) return null
        if (com.powerfast.downloader.integration.StreamRouting.kindOfMime(type) == null) return null
        return Incoming.Stream(com.powerfast.downloader.ui.streams.StreamPick(u, emptyMap(), null))
    }

    /** magnet: links (VIEW and shared text), .torrent files (VIEW / SEND of content:// or file://), browser stream hand-offs. */
    fun fromIntent(intent: Intent?, debuggable: Boolean = false): Incoming? {
        intent ?: return null
        when (intent.action) {
            ACTION_DEBUG_PICK_STREAM -> {
                if (!debuggable) return null
                val url = intent.getStringExtra(EXTRA_DEBUG_URL)?.trim() ?: return null
                if (!(url.startsWith("http://", true) || url.startsWith("https://", true))) return null
                return Incoming.Stream(com.powerfast.downloader.ui.streams.StreamPick(url, emptyMap(), null))
            }
            com.powerfast.downloader.MainActivity.ACTION_PICK_STREAM -> {
                val token = intent.getLongExtra(com.powerfast.downloader.MainActivity.EXTRA_STREAM_TOKEN, -1)
                val p = com.powerfast.downloader.integration.StreamHandoff.take(token) ?: return null
                return Incoming.Stream(com.powerfast.downloader.ui.streams.StreamPick(p.url, p.headers, p.fileName, privateFolder = p.privateFolder))
            }
            Intent.ACTION_VIEW -> {
                val data = intent.data ?: return null
                if (data.scheme.equals("magnet", ignoreCase = true)) {
                    return Incoming.Torrent(com.powerfast.torrent.TorrentSource.Magnet(data.toString()))
                }
                if (looksLikeTorrent(data, intent.type)) {
                    return Incoming.Torrent(com.powerfast.torrent.TorrentSource.ContentUri(data.toString()))
                }
                streamFromView(intent.dataString, intent.type)?.let { return it }
            }
            Intent.ACTION_SEND -> {
                @Suppress("DEPRECATION")
                val stream = intent.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM)
                if (looksLikeTorrent(stream, intent.type)) {
                    return Incoming.Torrent(com.powerfast.torrent.TorrentSource.ContentUri(stream.toString()))
                }
                val text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
                val magnet = text?.let { Regex("""magnet:\?[^\s<>"']+""", RegexOption.IGNORE_CASE).find(it)?.value }
                if (magnet != null) return Incoming.Torrent(com.powerfast.torrent.TorrentSource.Magnet(magnet))
            }
        }
        return null
    }
}
