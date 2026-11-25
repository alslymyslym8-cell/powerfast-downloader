package com.powerfast.innovations.common

import java.io.File
import java.io.InputStream
import java.security.MessageDigest

object Hashes {
    fun hex(b: ByteArray): String { val sb = StringBuilder(b.size * 2); for (x in b) { sb.append(HEX[(x.toInt() shr 4) and 15]); sb.append(HEX[x.toInt() and 15]) }; return sb.toString() }
    private const val HEX = "0123456789abcdef"
    fun unhex(s: String): ByteArray { require(s.length % 2 == 0) { "odd hex length" }; return ByteArray(s.length / 2) { ((Character.digit(s[it * 2], 16) shl 4) or Character.digit(s[it * 2 + 1], 16)).also { v -> require(v >= 0) { "bad hex" } }.toByte() } }
    fun sha256(b: ByteArray, off: Int = 0, len: Int = b.size): ByteArray = MessageDigest.getInstance("SHA-256").also { it.update(b, off, len) }.digest()
    fun sha256Hex(b: ByteArray): String = hex(sha256(b))
    fun sha256Hex(input: InputStream): String { val md = MessageDigest.getInstance("SHA-256"); val buf = ByteArray(64 * 1024)
        while (true) { val n = input.read(buf); if (n < 0) break; md.update(buf, 0, n) }; return hex(md.digest()) }
    fun sha256Hex(f: File): String = f.inputStream().use { sha256Hex(it) }
    /** Constant-time comparison of two hex digests (case-insensitive). */
    fun sameDigest(a: String, b: String): Boolean = MessageDigest.isEqual(a.trim().lowercase().toByteArray(), b.trim().lowercase().toByteArray())
}

/** Whole megabytes shown to users are decimal (1 MB = 1,000,000 bytes) like operator bundles. */
const val MB: Long = 1_000_000L
