package com.powerfast.parity.backup

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Password-protected backup container (C-0348, C-0380): PBKDF2-HMAC-SHA256 (210,000 rounds, random 16-byte
 * salt) -> AES-256-GCM with a random 12-byte nonce. The header is authenticated. A wrong password or a changed
 * file fails with [BadBackupException]; the password is never stored or logged.
 *
 * Layout: "PFBK" | version(1) | rounds(4, big endian) | salt(16) | nonce(12) | ciphertext+tag.
 */
class BadBackupException(message: String) : Exception(message)

object BackupCrypto {
    private val MAGIC = byteArrayOf('P'.code.toByte(), 'F'.code.toByte(), 'B'.code.toByte(), 'K'.code.toByte())
    const val VERSION: Byte = 1
    const val ROUNDS = 210_000
    const val MIN_PASSWORD = 8
    private const val HEADER = 4 + 1 + 4 + 16 + 12

    fun isEncrypted(data: ByteArray): Boolean = data.size >= HEADER && data.copyOfRange(0, 4).contentEquals(MAGIC)

    private fun key(password: CharArray, salt: ByteArray, rounds: Int): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, rounds, 256)
        try { return SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded, "AES") } finally { spec.clearPassword() }
    }

    fun encrypt(plain: ByteArray, password: CharArray, random: SecureRandom = SecureRandom(), rounds: Int = ROUNDS): ByteArray {
        require(password.size >= MIN_PASSWORD) { "password too short" }
        val salt = ByteArray(16).also(random::nextBytes); val nonce = ByteArray(12).also(random::nextBytes)
        val header = MAGIC + byteArrayOf(VERSION) + byteArrayOf((rounds ushr 24).toByte(), (rounds ushr 16).toByte(), (rounds ushr 8).toByte(), rounds.toByte()) + salt + nonce
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, key(password, salt, rounds), GCMParameterSpec(128, nonce))
        c.updateAAD(header)
        return header + c.doFinal(plain)
    }

    fun decrypt(data: ByteArray, password: CharArray): ByteArray {
        if (!isEncrypted(data)) throw BadBackupException("not a PowerFast encrypted backup")
        if (data[4] != VERSION) throw BadBackupException("unsupported backup version")
        val rounds = ((data[5].toInt() and 255) shl 24) or ((data[6].toInt() and 255) shl 16) or ((data[7].toInt() and 255) shl 8) or (data[8].toInt() and 255)
        if (rounds < 10_000 || rounds > 5_000_000) throw BadBackupException("bad header")
        val salt = data.copyOfRange(9, 25); val nonce = data.copyOfRange(25, 37)
        return try {
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.DECRYPT_MODE, key(password, salt, rounds), GCMParameterSpec(128, nonce))
            c.updateAAD(data, 0, HEADER)
            c.doFinal(data, HEADER, data.size - HEADER)
        } catch (e: java.security.GeneralSecurityException) { throw BadBackupException("wrong password or damaged file") }
    }

    /** Text form for "backup to clipboard" (C-0352): base64 in 76-character lines between markers. */
    fun armor(data: ByteArray): String = "-----BEGIN POWERFAST BACKUP-----\n" + java.util.Base64.getMimeEncoder(76, "\n".toByteArray()).encodeToString(data) + "\n-----END POWERFAST BACKUP-----"

    fun dearmor(text: String): ByteArray? {
        val body = text.substringAfter("-----BEGIN POWERFAST BACKUP-----", "").substringBefore("-----END POWERFAST BACKUP-----", "")
        if (body.isBlank()) return null
        return runCatching { java.util.Base64.getMimeDecoder().decode(body.trim()) }.getOrNull()
    }
}

/**
 * Selective export / restore (C-0346, C-0349): a backup is a set of named sections, each a text blob. The user
 * picks sections on export and again on restore. Format: one header line per section "== <id> <byte length>".
 */
object BackupSections {
    const val DOWNLOADS = "downloads"      // DownloadsApi.exportJson (queue + engine settings; no secrets)
    const val LINKS = "links"
    const val CATEGORIES = "categories"
    const val NAMING = "naming"
    const val CAPTURE = "capture"
    const val NOTIFICATIONS = "notifications"
    const val SCHEDULE = "schedule"
    const val APPEARANCE = "appearance"
    const val SAVED_LINKS = "saved_links"
    val all = listOf(DOWNLOADS, LINKS, CATEGORIES, NAMING, CAPTURE, NOTIFICATIONS, SCHEDULE, APPEARANCE, SAVED_LINKS)
    private const val FIRST = "POWERFAST-BACKUP 1"

    fun pack(sections: Map<String, String>, createdAtMillis: Long): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        out.write("$FIRST $createdAtMillis\n".toByteArray())
        for ((id, text) in sections) {
            require(id.matches(Regex("[a-z_]{1,40}"))) { "bad section id" }
            val b = text.toByteArray()
            out.write("== $id ${b.size}\n".toByteArray()); out.write(b); out.write('\n'.code)
        }
        return out.toByteArray()
    }

    data class Unpacked(val createdAtMillis: Long, val sections: Map<String, String>)

    fun unpack(data: ByteArray): Unpacked {
        var pos = 0
        fun line(): String? { if (pos >= data.size) return null; var e = pos; while (e < data.size && data[e] != '\n'.code.toByte()) e++; val s = String(data, pos, e - pos); pos = e + 1; return s }
        val first = line() ?: throw BadBackupException("empty backup")
        if (!first.startsWith(FIRST)) throw BadBackupException("not a PowerFast backup")
        val created = first.substringAfter("$FIRST ", "0").trim().toLongOrNull() ?: 0
        val out = LinkedHashMap<String, String>()
        while (true) {
            val h = line() ?: break
            if (h.isEmpty()) continue
            val m = Regex("^== ([a-z_]{1,40}) (\\d{1,10})$").find(h) ?: throw BadBackupException("damaged backup")
            val len = m.groupValues[2].toInt()
            if (len > data.size - pos) throw BadBackupException("damaged backup")
            out[m.groupValues[1]] = String(data, pos, len); pos += len + 1
        }
        return Unpacked(created, out)
    }

    fun select(u: Unpacked, wanted: Set<String>): Map<String, String> = u.sections.filterKeys { it in wanted }
}

/** Automatic backups (C-0350, C-0351): when one is due and which old files to delete. */
data class BackupSchedule(val enabled: Boolean = false, val everyDays: Int = 7, val wifiOnly: Boolean = true, val keepCount: Int = 5, val keepDays: Int = 0) {
    fun isDue(lastBackupMillis: Long?, nowMillis: Long, onUnmetered: Boolean): Boolean {
        if (!enabled) return false
        if (wifiOnly && !onUnmetered) return false
        return lastBackupMillis == null || nowMillis - lastBackupMillis >= everyDays.coerceAtLeast(1) * 86_400_000L
    }

    /** [files]: name -> modified time. Keeps the newest [keepCount] and, when [keepDays] > 0, nothing older than that. The newest file is always kept. */
    fun toDelete(files: Map<String, Long>, nowMillis: Long): List<String> {
        val sorted = files.entries.sortedByDescending { it.value }
        return sorted.filterIndexed { i, e -> i > 0 && (i >= keepCount.coerceAtLeast(1) || (keepDays > 0 && nowMillis - e.value > keepDays * 86_400_000L)) }.map { it.key }
    }

    fun fileName(nowMillis: Long, encrypted: Boolean): String {
        val t = java.time.Instant.ofEpochMilli(nowMillis).atZone(java.time.ZoneOffset.UTC)
        return "powerfast-backup-%04d%02d%02d-%02d%02d.%s".format(java.util.Locale.ROOT, t.year, t.monthValue, t.dayOfMonth, t.hour, t.minute, if (encrypted) "pfbk" else "txt")
    }
}
