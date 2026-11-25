package com.powerfast.core.util

import java.io.File
import java.security.MessageDigest

/** Expected-hash verification after completion (A-0093…A-0095). Spec: "sha256:<hex>", "sha1:…", "md5:…" or bare hex. */
object Checksums {
    data class Expected(val algorithm: String, val hex: String) {
        override fun toString(): String = "${algorithm.lowercase().replace("-", "")}:$hex"
    }

    fun parse(spec: String?): Expected? {
        val s = spec?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val prefix = s.substringBefore(':', "").lowercase().replace("-", "")
        val hex = s.substringAfter(':').trim().lowercase()
        if (!hex.all { it in '0'..'9' || it in 'a'..'f' }) return null
        val alg = when (prefix) {
            "sha256" -> "SHA-256"
            "sha512" -> "SHA-512"
            "sha1" -> "SHA-1"
            "md5" -> "MD5"
            "" -> when (hex.length) { 128 -> "SHA-512"; 64 -> "SHA-256"; 40 -> "SHA-1"; 32 -> "MD5"; else -> return null }
            else -> return null
        }
        val expectedLen = when (alg) { "SHA-512" -> 128; "SHA-256" -> 64; "SHA-1" -> 40; else -> 32 }
        if (hex.length != expectedLen) return null
        return Expected(alg, hex)
    }

    /** Hex digest of [file]; [shouldStop] is polled between blocks so a cancel ends the work early (returns null). */
    fun digest(file: File, algorithm: String, shouldStop: () -> Boolean = { false }): String? {
        val md = MessageDigest.getInstance(algorithm)
        val buf = ByteArray(256 * 1024)
        file.inputStream().use { input ->
            while (true) {
                if (shouldStop()) return null
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}
