package com.powerfast.torrent.logic

import java.util.Locale

/** http(s) links to a .torrent file (A-0293 "Add .torrent file / URL"). */
object TorrentLinkRules {
    /** A .torrent bigger than this is not fetched from a link (the engine itself accepts up to 32 MiB from a file). */
    const val MAX_LINK_BYTES = 10 * 1024 * 1024

    const val MIME = "application/x-bittorrent"

    /** True for an http(s) address whose path ends in .torrent, or whose Content-Type says BitTorrent. */
    fun looksLikeTorrentLink(url: String, mimeType: String?): Boolean {
        val u = url.trim()
        val lower = u.lowercase(Locale.ROOT)
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
        val mime = mimeType?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT)
        if (mime == MIME) return true
        val path = lower.substringBefore('#').substringBefore('?')
        return path.endsWith(".torrent") && path.substringAfter("://").contains('/')
    }

    /**
     * Cheap check before the bytes go to libtorrent: a .torrent is one bencoded dictionary with an "info" key.
     * (An HTML error page or a login page fails here and is reported as "not a torrent".)
     */
    fun looksLikeTorrentFile(bytes: ByteArray): Boolean {
        if (bytes.size < 20 || bytes.size > 32 * 1024 * 1024) return false
        if (bytes[0] != 'd'.code.toByte() || bytes[bytes.size - 1] != 'e'.code.toByte()) return false
        val key = "4:info".toByteArray(Charsets.US_ASCII)
        outer@ for (i in 0..bytes.size - key.size) {
            for (j in key.indices) if (bytes[i + j] != key[j]) continue@outer
            return true
        }
        return false
    }

    /** Display name from the link: last path segment without ".torrent", percent-decoded; null when empty. */
    fun displayName(url: String): String? {
        val last = url.substringBefore('#').substringBefore('?').substringAfterLast('/')
        val decoded = try {
            java.net.URLDecoder.decode(last.replace("+", "%2B"), "UTF-8")
        } catch (e: Exception) {
            last
        }
        val cleaned = decoded.filter { it >= ' ' && it != '/' && it != '\\' }.trim()
        val name = if (cleaned.lowercase(Locale.ROOT).endsWith(".torrent")) cleaned.dropLast(".torrent".length) else cleaned
        return name.trim().takeIf { it.isNotEmpty() }
    }
}
