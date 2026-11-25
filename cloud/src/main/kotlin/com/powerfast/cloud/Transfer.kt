package com.powerfast.cloud

import com.powerfast.discovery.util.Json
import com.powerfast.plugins.net.SourceException
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Accepts the relayed bytes in order (a tus, S3 or resumable upload behind it). */
interface ChunkSink {
    /** Bytes the destination already holds; the relay continues from there. */
    fun committed(): Long
    fun write(offset: Long, chunk: ByteArray)
    fun finish(totalBytes: Long, sha256Hex: String)
}

data class RelayResult(val bytes: Long, val sha256Hex: String, val resumedFrom: Long)

/**
 * Cloud-to-cloud transfer relayed through the device as a stream (R-0059): bytes go from the source's
 * download stream to the destination's upload in bounded chunks and are never written to device storage.
 * After an interruption the caller reopens the source at [ChunkSink.committed] with a Range request.
 */
object Relay {
    fun run(open: (fromOffset: Long) -> InputStream, sink: ChunkSink, totalBytes: Long?, chunkSize: Int = 4 shl 20, onProgress: (Long) -> Unit = {}): RelayResult {
        val start = sink.committed()
        if (totalBytes != null && start > totalBytes) throw SourceException("relay-offset", "the destination holds more bytes than the source has")
        val md = MessageDigest.getInstance("SHA-256")
        var off = start
        open(start).use { input ->
            val buf = ByteArray(chunkSize)
            while (true) {
                var n = 0
                while (n < chunkSize) { val r = input.read(buf, n, chunkSize - n); if (r < 0) break; n += r }
                if (n == 0) break
                val chunk = buf.copyOf(n)
                md.update(chunk)
                sink.write(off, chunk)
                off += n
                onProgress(off)
                if (n < chunkSize) break
            }
        }
        if (totalBytes != null && off != totalBytes) throw SourceException("relay-short", "the source ended at $off of $totalBytes bytes")
        // The digest covers only the bytes of this run; it is the whole file's digest when the run started at 0.
        val digest = md.digest().joinToString("") { "%02x".format(it) }
        sink.finish(off, if (start == 0L) digest else "")
        return RelayResult(off, if (start == 0L) digest else "", start)
    }
}

data class SyncEntry(val path: String, val sizeBytes: Long, val modifiedEpochSeconds: Long, val hash: String? = null)

enum class SyncActionType { COPY_NEW, OVERWRITE, BACKUP_THEN_OVERWRITE, SKIP_IMMUTABLE, DELETE, BACKUP_THEN_DELETE, KEEP_EXTRA, UP_TO_DATE }

data class SyncAction(val type: SyncActionType, val path: String, val backupPath: String? = null)

/**
 * Sync safety options (R-0060): with [immutable] an existing destination file is never modified or
 * deleted; with [backupDir] every file about to be overwritten or deleted is first moved there.
 * Deletion happens only when [deleteExtraneous] is set.
 */
data class SyncOptions(val immutable: Boolean = false, val backupDir: String? = null, val deleteExtraneous: Boolean = false, val backupSuffix: String = "")

object SyncPlanner {
    fun plan(source: List<SyncEntry>, destination: List<SyncEntry>, options: SyncOptions): List<SyncAction> {
        val dest = destination.associateBy { it.path }
        val src = source.associateBy { it.path }
        val out = ArrayList<SyncAction>()
        fun backup(path: String): String? = options.backupDir?.let { it.trimEnd('/') + "/" + path + options.backupSuffix }
        for (s in source.sortedBy { it.path }) {
            if (s.path.split('/').any { it == ".." } || s.path.startsWith("/")) throw SourceException("unsafe-path", "path escapes the sync folder")
            val d = dest[s.path]
            out += when {
                d == null -> SyncAction(SyncActionType.COPY_NEW, s.path)
                same(s, d) -> SyncAction(SyncActionType.UP_TO_DATE, s.path)
                options.immutable -> SyncAction(SyncActionType.SKIP_IMMUTABLE, s.path)
                options.backupDir != null -> SyncAction(SyncActionType.BACKUP_THEN_OVERWRITE, s.path, backup(s.path))
                else -> SyncAction(SyncActionType.OVERWRITE, s.path)
            }
        }
        for (d in destination.sortedBy { it.path }) {
            if (d.path in src) continue
            if (options.backupDir != null && d.path.startsWith(options.backupDir.trimEnd('/') + "/")) continue
            out += when {
                !options.deleteExtraneous -> SyncAction(SyncActionType.KEEP_EXTRA, d.path)
                options.immutable -> SyncAction(SyncActionType.SKIP_IMMUTABLE, d.path)
                options.backupDir != null -> SyncAction(SyncActionType.BACKUP_THEN_DELETE, d.path, backup(d.path))
                else -> SyncAction(SyncActionType.DELETE, d.path)
            }
        }
        return out
    }

    private fun same(a: SyncEntry, b: SyncEntry): Boolean =
        if (a.hash != null && b.hash != null) a.hash.equals(b.hash, ignoreCase = true) else a.sizeBytes == b.sizeBytes && a.modifiedEpochSeconds <= b.modifiedEpochSeconds
}

/**
 * Encrypted backup of app data for cloud backup and restore (A-0499). The archive is sealed on the
 * device with a passphrase only the user knows (PBKDF2-HMAC-SHA256 → AES-256-GCM); the cloud provider
 * stores ciphertext. Layout: "PFBK" 0x01 | iterations (4) | salt (16) | iv (12) | ciphertext+tag.
 */
object BackupCodec {
    private val MAGIC = byteArrayOf('P'.code.toByte(), 'F'.code.toByte(), 'B'.code.toByte(), 'K'.code.toByte(), 1)
    const val ITERATIONS = 210_000
    const val MAX_PLAIN_BYTES = 64 shl 20

    private fun key(passphrase: CharArray, salt: ByteArray, iterations: Int): SecretKeySpec =
        SecretKeySpec(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(PBEKeySpec(passphrase, salt, iterations, 256)).encoded, "AES")

    /** [sections] name → JSON text (settings, queue snapshot, plug-in state, subscriptions…). Secrets and tokens are never put in a backup. */
    fun seal(sections: Map<String, String>, passphrase: CharArray, random: SecureRandom = SecureRandom(), iterations: Int = ITERATIONS): ByteArray {
        require(passphrase.size >= 8) { "passphrase too short" }
        val plain = Json.write(mapOf("format" to 1, "sections" to sections.mapValues { Base64.getEncoder().encodeToString(it.value.toByteArray(Charsets.UTF_8)) }), indent = false).toByteArray(Charsets.UTF_8)
        require(plain.size <= MAX_PLAIN_BYTES) { "backup too large" }
        val salt = ByteArray(16).also { random.nextBytes(it) }
        val iv = ByteArray(12).also { random.nextBytes(it) }
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, key(passphrase, salt, iterations), GCMParameterSpec(128, iv))
        val header = MAGIC + byteArrayOf((iterations ushr 24).toByte(), (iterations ushr 16).toByte(), (iterations ushr 8).toByte(), iterations.toByte()) + salt + iv
        c.updateAAD(header)
        val out = ByteArrayOutputStream()
        out.write(header); out.write(c.doFinal(plain))
        return out.toByteArray()
    }

    fun open(sealed: ByteArray, passphrase: CharArray): Map<String, String> {
        if (sealed.size < MAGIC.size + 4 + 16 + 12 + 16 || !sealed.copyOf(MAGIC.size).contentEquals(MAGIC)) throw SourceException("backup-format", "not a PowerFast backup")
        var p = MAGIC.size
        val iterations = ((sealed[p].toInt() and 0xff) shl 24) or ((sealed[p + 1].toInt() and 0xff) shl 16) or ((sealed[p + 2].toInt() and 0xff) shl 8) or (sealed[p + 3].toInt() and 0xff)
        if (iterations !in 10_000..5_000_000) throw SourceException("backup-format", "backup header is damaged")
        p += 4
        val salt = sealed.copyOfRange(p, p + 16); p += 16
        val iv = sealed.copyOfRange(p, p + 12); p += 12
        val plain = try {
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.DECRYPT_MODE, key(passphrase, salt, iterations), GCMParameterSpec(128, iv))
            c.updateAAD(sealed.copyOf(p))
            c.doFinal(sealed, p, sealed.size - p)
        } catch (e: java.security.GeneralSecurityException) { throw SourceException("backup-passphrase", "wrong passphrase or damaged backup") }
        val m = try { Json.parse(String(plain, Charsets.UTF_8)) as? Map<*, *> } catch (e: Exception) { null } ?: throw SourceException("backup-format", "backup content is damaged")
        return (m["sections"] as? Map<*, *>).orEmpty().entries.associate { (k, v) -> k.toString() to String(Base64.getDecoder().decode(v as String), Charsets.UTF_8) }
    }
}
