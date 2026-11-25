package com.powerfast.protocols.sftp

import java.io.File
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Base64

/** One stored SSH host key: the server's public key blob as sent in the key exchange. */
class KnownHostKey(val host: String, val port: Int, val keyType: String, val key: ByteArray) {
    val fingerprint: String get() = HostKeys.fingerprint(key)
}

/**
 * Trust-on-first-use store of SSH host keys. The engine only reads and adds; removing a key (after the
 * user confirmed that a server really changed its key) is a deliberate action of the caller.
 */
interface HostKeyStore {
    fun find(host: String, port: Int): List<KnownHostKey>
    fun add(key: KnownHostKey)
    fun remove(host: String, port: Int)
}

/**
 * Asked once when a server is seen for the first time. Show [fingerprint] (the `SHA256:…` form that
 * `ssh-keygen -lf` prints) to the user and return true only if the user accepts it. The default
 * ([RejectUnknown]) accepts nothing: a host is trusted only through a stored key or an explicit answer.
 */
fun interface HostKeyPrompt {
    fun acceptNewHost(host: String, port: Int, keyType: String, fingerprint: String): Boolean

    companion object {
        val RejectUnknown = HostKeyPrompt { _, _, _, _ -> false }
    }
}

object HostKeys {
    /** OpenSSH-style SHA-256 fingerprint of a public key blob. */
    fun fingerprint(key: ByteArray): String =
        "SHA256:" + Base64.getEncoder().withoutPadding().encodeToString(MessageDigest.getInstance("SHA-256").digest(key))

    /** Key type name at the start of an SSH public key blob (RFC 4253 §6.6), or null if the blob is malformed. */
    fun keyType(key: ByteArray): String? {
        if (key.size < 4) return null
        val n = ((key[0].toInt() and 0xFF) shl 24) or ((key[1].toInt() and 0xFF) shl 16) or ((key[2].toInt() and 0xFF) shl 8) or (key[3].toInt() and 0xFF)
        if (n <= 0 || n > 64 || 4 + n > key.size) return null
        val name = String(key, 4, n, StandardCharsets.US_ASCII)
        return name.takeIf { it.all { c -> c.isLetterOrDigit() || c in "-@._" } }
    }
}

class MemoryHostKeyStore : HostKeyStore {
    private val keys = ArrayList<KnownHostKey>()
    @Synchronized override fun find(host: String, port: Int) = keys.filter { it.host.equals(host, ignoreCase = true) && it.port == port }
    @Synchronized override fun add(key: KnownHostKey) { keys += key }
    @Synchronized override fun remove(host: String, port: Int) { keys.removeAll { it.host.equals(host, ignoreCase = true) && it.port == port } }
}

/**
 * File store, one key per line: `host port key-type base64-key`. Written through a temporary file and a
 * rename so a crash never leaves half a file. Host keys are public values; the file holds no secret.
 */
class FileHostKeyStore(private val file: File) : HostKeyStore {
    private fun load(): MutableList<KnownHostKey> {
        if (!file.isFile) return ArrayList()
        return file.readLines(StandardCharsets.UTF_8).mapNotNull { line ->
            val p = line.trim().split(' ')
            if (p.size != 4) return@mapNotNull null
            val port = p[1].toIntOrNull() ?: return@mapNotNull null
            val key = try { Base64.getDecoder().decode(p[3]) } catch (_: IllegalArgumentException) { return@mapNotNull null }
            KnownHostKey(p[0], port, p[2], key)
        }.toMutableList()
    }

    private fun save(keys: List<KnownHostKey>) {
        file.parentFile?.mkdirs()
        val tmp = File(file.path + ".tmp")
        tmp.writeText(keys.joinToString("") { "${it.host} ${it.port} ${it.keyType} ${Base64.getEncoder().encodeToString(it.key)}\n" }, StandardCharsets.UTF_8)
        if (!tmp.renameTo(file)) {
            file.delete()
            if (!tmp.renameTo(file)) throw java.io.IOException("cannot write the host key store")
        }
    }

    @Synchronized override fun find(host: String, port: Int) = load().filter { it.host.equals(host, ignoreCase = true) && it.port == port }
    @Synchronized override fun add(key: KnownHostKey) = save(load().apply { add(key) })
    @Synchronized override fun remove(host: String, port: Int) = save(load().filterNot { it.host.equals(host, ignoreCase = true) && it.port == port })
}
