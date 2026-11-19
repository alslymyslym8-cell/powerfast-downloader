package com.powerfast.downloader.capture

import android.content.Intent

/** A link handed to the app from outside: share sheet, "open with", or the launcher shortcut. */
data class CaptureRequest(val url: String?, val fromShare: Boolean, val nonce: Long = System.nanoTime(), val sharedLinks: List<String> = emptyList())

object Capture {
    const val ACTION_ADD = "com.powerfast.downloader.action.ADD"

    private val urlRegex = Regex("""https?://[^\s<>"'«»]+""", RegexOption.IGNORE_CASE)

    fun urls(text: CharSequence): List<String> = urlRegex.findAll(text).map { match ->
        var candidate = match.value.trimEnd('.', ',', ';', ':', '!', '?', '،')
        for ((open, close) in listOf('(' to ')', '[' to ']', '{' to '}')) {
            val excess = candidate.count { it == close } - candidate.count { it == open }
            if (excess > 0) candidate = candidate.dropLast(minOf(excess, candidate.takeLastWhile { it == close }.length))
        }
        candidate
    }.toList()

    fun firstUrl(text: CharSequence): String? = urls(text).firstOrNull()

    /** Read text and web URIs supplied by the sender without opening any content providers. */
    private fun sharedLinks(intent: Intent): List<String> {
        val result = linkedSetOf<String>()
        if (intent.action == Intent.ACTION_SEND_MULTIPLE) {
            intent.getCharSequenceArrayListExtra(Intent.EXTRA_TEXT)?.forEach { result.addAll(urls(it)) }
            @Suppress("DEPRECATION")
            intent.getParcelableArrayListExtra<android.net.Uri>(Intent.EXTRA_STREAM)?.forEach { result.addAll(urls(it.toString())) }
        } else {
            intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.let { result.addAll(urls(it)) }
        }
        intent.clipData?.let { clip ->
            for (i in 0 until clip.itemCount) {
                val item = clip.getItemAt(i)
                item.text?.let { result.addAll(urls(it)) }
                item.uri?.let { result.addAll(urls(it.toString())) }
            }
        }
        if (result.isEmpty()) intent.getStringExtra(Intent.EXTRA_SUBJECT)?.let { result.addAll(urls(it)) }
        return result.toList()
    }

    /** Share, multi-share, open-with, launcher shortcut and Quick Settings tile. */
    fun fromIntent(intent: Intent?): CaptureRequest? {
        intent ?: return null
        return when (intent.action) {
            Intent.ACTION_SEND, Intent.ACTION_SEND_MULTIPLE -> {
                val links = sharedLinks(intent)
                CaptureRequest(links.firstOrNull(), fromShare = true, sharedLinks = links)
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

    /** magnet: links (VIEW and shared text), .torrent files (VIEW / SEND of content:// or file://), browser stream hand-offs. */
    fun fromIntent(intent: Intent?): Incoming? {
        intent ?: return null
        when (intent.action) {
            com.powerfast.downloader.MainActivity.ACTION_PICK_STREAM -> {
                val token = intent.getLongExtra(com.powerfast.downloader.MainActivity.EXTRA_STREAM_TOKEN, -1)
                val p = com.powerfast.downloader.integration.StreamHandoff.take(token) ?: return null
                return Incoming.Stream(com.powerfast.downloader.ui.streams.StreamPick(p.url, p.headers, p.fileName))
            }
            Intent.ACTION_VIEW -> {
                val data = intent.data ?: return null
                if (data.scheme.equals("magnet", ignoreCase = true)) {
                    return Incoming.Torrent(com.powerfast.torrent.TorrentSource.Magnet(data.toString()))
                }
                if (looksLikeTorrent(data, intent.type)) {
                    return Incoming.Torrent(com.powerfast.torrent.TorrentSource.ContentUri(data.toString()))
                }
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
