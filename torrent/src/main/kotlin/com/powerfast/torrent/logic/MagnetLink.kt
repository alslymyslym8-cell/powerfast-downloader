package com.powerfast.torrent.logic

import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

/**
 * Magnet link parsing (BEP 9; BEP 52 `urn:btmh`), pure JVM so it is tested without libtorrent.
 * Used to validate input before the native parser sees it, to show name/trackers in the add dialog, and to rebuild
 * a filtered link (WebTorrent and, behind a proxy, UDP trackers removed) for the session (ADR-019).
 */
data class MagnetLink(
    /** v1 info-hash as 40 lower-case hex chars, or null for a v2-only link. */
    val infoHashV1: String?,
    /** v2 info-hash as 64 lower-case hex chars, or null. */
    val infoHashV2: String?,
    val displayName: String?,
    val trackers: List<String>,
    val webSeeds: List<String>,
    val exactLength: Long?,
    /** BEP 53 `so=` file indices, kept for a later release (not applied in R1b). */
    val selectOnly: String?,
) {
    /** libtorrent's "best" id: the v1 hash, else the first 40 hex chars of the v2 hash. */
    val id: String get() = infoHashV1 ?: infoHashV2!!.substring(0, 40)

    fun toUri(trackers: List<String> = this.trackers, webSeeds: List<String> = this.webSeeds): String {
        val parts = mutableListOf<String>()
        infoHashV1?.let { parts += "xt=urn:btih:$it" }
        infoHashV2?.let { parts += "xt=urn:btmh:1220$it" }
        displayName?.let { parts += "dn=" + enc(it) }
        exactLength?.let { parts += "xl=$it" }
        trackers.forEach { parts += "tr=" + enc(it) }
        webSeeds.forEach { parts += "ws=" + enc(it) }
        return "magnet:?" + parts.joinToString("&")
    }

    companion object {
        const val MAX_LENGTH = 64 * 1024

        fun isMagnet(text: String): Boolean = text.trim().lowercase(Locale.ROOT).startsWith("magnet:?")

        /** Parses [uri]; throws [IllegalArgumentException] with a short reason when it is not a usable magnet. */
        fun parse(uri: String): MagnetLink {
            val text = uri.trim()
            require(text.length <= MAX_LENGTH) { "magnet link too long" }
            require(isMagnet(text)) { "not a magnet link" }
            var v1: String? = null
            var v2: String? = null
            var name: String? = null
            var xl: Long? = null
            var so: String? = null
            val trackers = LinkedHashSet<String>()
            val seeds = LinkedHashSet<String>()
            val query = text.substring(text.indexOf('?') + 1)
            for (pair in query.split('&')) {
                if (pair.isEmpty()) continue
                val eq = pair.indexOf('=')
                if (eq <= 0) continue
                // Keys may carry an index suffix: xt.1, tr.2 (BEP 9).
                val key = pair.substring(0, eq).substringBefore('.').lowercase(Locale.ROOT)
                val value = dec(pair.substring(eq + 1))
                when (key) {
                    "xt" -> {
                        val lower = value.lowercase(Locale.ROOT)
                        when {
                            lower.startsWith("urn:btih:") -> v1 = v1 ?: btih(value.substring(9))
                            lower.startsWith("urn:btmh:") -> v2 = v2 ?: btmh(value.substring(9))
                        }
                    }
                    "dn" -> if (name == null && value.isNotBlank()) name = value.trim()
                    "tr" -> if (value.isNotBlank()) trackers += value.trim()
                    "ws" -> if (value.isNotBlank()) seeds += value.trim()
                    "xl" -> xl = value.toLongOrNull()?.takeIf { it >= 0 }
                    "so" -> so = value
                }
            }
            require(v1 != null || v2 != null) { "magnet link has no BitTorrent info-hash" }
            return MagnetLink(v1, v2, name, trackers.toList(), seeds.toList(), xl, so)
        }

        private fun btih(raw: String): String {
            val s = raw.trim()
            return when (s.length) {
                40 -> {
                    require(s.all { it.isHexDigit() }) { "info-hash is not hex" }
                    s.lowercase(Locale.ROOT)
                }
                32 -> hex(base32(s))
                else -> throw IllegalArgumentException("info-hash has a wrong length")
            }
        }

        private fun btmh(raw: String): String {
            val s = raw.trim().lowercase(Locale.ROOT)
            // multihash: 0x12 = sha2-256, 0x20 = 32 bytes.
            require(s.startsWith("1220") && s.length == 68 && s.all { it.isHexDigit() }) { "v2 info-hash is not a sha2-256 multihash" }
            return s.substring(4)
        }

        private fun Char.isHexDigit() = this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'

        private fun base32(s: String): ByteArray {
            val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
            val out = java.io.ByteArrayOutputStream()
            var buffer = 0
            var bits = 0
            for (c in s.uppercase(Locale.ROOT)) {
                val v = alphabet.indexOf(c)
                require(v >= 0) { "info-hash is not base32" }
                buffer = (buffer shl 5) or v
                bits += 5
                if (bits >= 8) {
                    bits -= 8
                    out.write((buffer shr bits) and 0xff)
                }
            }
            return out.toByteArray()
        }

        private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it.toInt() and 0xff) }

        private fun dec(s: String): String = try {
            URLDecoder.decode(s, StandardCharsets.UTF_8.name())
        } catch (e: IllegalArgumentException) {
            s
        }

        private fun enc(s: String): String = URLEncoder.encode(s, StandardCharsets.UTF_8.name()).replace("+", "%20")
    }
}
