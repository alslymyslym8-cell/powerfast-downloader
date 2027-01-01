package com.powerfast.downloader.integration

import android.content.Context
import com.powerfast.core.transport.TransportRequest
import com.powerfast.downloads.DownloadsShared
import com.powerfast.torrent.TorrentSource
import com.powerfast.torrent.logic.TorrentLinkRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * A-0293 (r1b): an http(s) link to a .torrent file is fetched and opened in the torrent add dialog instead of
 * being saved as an ordinary download. The fetch uses the downloads module's transport, so the proxy rules
 * (ADR-019, fail-closed), TLS validation and the global speed limit are the same as for every download.
 * Nothing is added without the dialog: the user still chooses files and confirms.
 */
object TorrentUrl {
    /** @throws IOException when the link does not answer 200 with a .torrent of at most [TorrentLinkRules.MAX_LINK_BYTES]. */
    suspend fun fetch(context: Context, url: String, headers: Map<String, String>): TorrentSource.TorrentBytes =
        withContext(Dispatchers.IO) {
            val clean = url.trim()
            val call = DownloadsShared.transport(context.applicationContext).newCall(TransportRequest(url = clean, headers = headers))
            val bytes = call.execute().use { response ->
                if (response.code != 200) throw IOException("HTTP ${response.code}")
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(64 * 1024)
                var total = 0L
                while (true) {
                    val n = response.body.read(buffer)
                    if (n < 0) break
                    total += n
                    if (total > TorrentLinkRules.MAX_LINK_BYTES) throw IOException("torrent file too large")
                    out.write(buffer, 0, n)
                }
                out.toByteArray()
            }
            if (!TorrentLinkRules.looksLikeTorrentFile(bytes)) throw IOException("not a torrent file")
            TorrentSource.TorrentBytes(bytes, TorrentLinkRules.displayName(clean))
        }
}
