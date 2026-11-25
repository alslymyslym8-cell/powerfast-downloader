package com.powerfast.plugins

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import java.util.zip.ZipInputStream

class PackageException(val code: String, message: String) : Exception(message)

/**
 * A plug-in package: a ZIP with `manifest.json`, data files and `SIGNATURE` (S-0024).
 * It can only hold data. Any entry that looks like executable code is refused, so a package can never
 * be a vehicle for dynamic code loading (Directive §12.3; team brief: no code from downloads).
 */
class PluginPackage(val files: Map<String, ByteArray>, val signature: PackageSignature?) {
    val manifestJson: String get() = String(files[MANIFEST] ?: throw PackageException("no-manifest", "manifest.json is missing"), Charsets.UTF_8)

    /** SHA-256 over the sorted list of (name, size, SHA-256 of content): the bytes that are signed. */
    fun digest(): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        for (name in files.keys.sorted()) {
            val content = files.getValue(name)
            md.update(name.toByteArray(Charsets.UTF_8)); md.update(0)
            md.update(content.size.toString().toByteArray(Charsets.US_ASCII)); md.update(0)
            md.update(MessageDigest.getInstance("SHA-256").digest(content))
        }
        return md.digest()
    }

    companion object {
        const val MANIFEST = "manifest.json"
        const val SIGNATURE = "SIGNATURE"
        const val MAX_ENTRIES = 64
        const val MAX_ENTRY_BYTES = 1 shl 20
        const val MAX_TOTAL_BYTES = 4 shl 20
        private val DATA_EXTENSIONS = setOf("json", "txt", "md", "csv", "png", "webp", "svg")
        private val NAME = Regex("^[A-Za-z0-9_][A-Za-z0-9_.-]{0,63}(?:/[A-Za-z0-9_][A-Za-z0-9_.-]{0,63}){0,3}$")

        fun isSafeEntryName(name: String): Boolean {
            if (!NAME.matches(name) || name.contains("..")) return false
            return name.substringAfterLast('.', "").lowercase() in DATA_EXTENSIONS
        }

        fun read(zip: InputStream): PluginPackage {
            val files = LinkedHashMap<String, ByteArray>()
            var signature: PackageSignature? = null
            var total = 0L
            ZipInputStream(zip).use { z ->
                while (true) {
                    val e = z.nextEntry ?: break
                    if (e.isDirectory) continue
                    if (files.size >= MAX_ENTRIES) throw PackageException("too-many-entries", "more than $MAX_ENTRIES files")
                    val out = ByteArrayOutputStream()
                    val buf = ByteArray(8192)
                    while (true) {
                        val n = z.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        total += n
                        if (out.size() > MAX_ENTRY_BYTES || total > MAX_TOTAL_BYTES) throw PackageException("too-large", "package is too large")
                    }
                    if (e.name == SIGNATURE) { signature = PackageSignature.parse(String(out.toByteArray(), Charsets.US_ASCII)); continue }
                    if (!isSafeEntryName(e.name)) throw PackageException("unsafe-entry", "entry '${e.name.take(60)}' is not an allowed data file (packages cannot contain code)")
                    if (files.put(e.name, out.toByteArray()) != null) throw PackageException("duplicate-entry", "entry '${e.name}' appears twice")
                }
            }
            if (MANIFEST !in files) throw PackageException("no-manifest", "manifest.json is missing")
            return PluginPackage(files, signature)
        }
    }
}

/** `SIGNATURE` file: two lines, `keyId: <id>` and `sig: <base64 SHA256withECDSA over PluginPackage.digest()>`. */
data class PackageSignature(val keyId: String, val signature: ByteArray) {
    override fun equals(other: Any?): Boolean = other is PackageSignature && other.keyId == keyId && other.signature.contentEquals(signature)
    override fun hashCode(): Int = keyId.hashCode()
    fun encode(): String = "keyId: $keyId\nsig: ${Base64.getEncoder().encodeToString(signature)}\n"

    companion object {
        fun parse(text: String): PackageSignature {
            val kv = text.lines().filter { it.contains(':') }.associate { it.substringBefore(':').trim() to it.substringAfter(':').trim() }
            val key = kv["keyId"]?.takeIf { it.matches(Regex("^[A-Za-z0-9._-]{1,64}$")) } ?: throw PackageException("bad-signature", "SIGNATURE has no keyId")
            val sig = try { Base64.getDecoder().decode(kv["sig"] ?: "") } catch (e: IllegalArgumentException) { ByteArray(0) }
            if (sig.isEmpty() || sig.size > 256) throw PackageException("bad-signature", "SIGNATURE has no valid sig")
            return PackageSignature(key, sig)
        }
    }
}

/** Publisher keys the user or the app trusts (ECDSA P-256 public keys, X.509 encoded). */
class TrustStore(keys: Map<String, PublicKey> = emptyMap()) {
    private val keys = HashMap(keys)
    private val revoked = HashSet<String>()
    @Synchronized fun add(keyId: String, key: PublicKey) { keys[keyId] = key }
    @Synchronized fun addBase64(keyId: String, x509Base64: String) {
        keys[keyId] = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(x509Base64)))
    }
    @Synchronized fun revoke(keyId: String) { revoked += keyId }
    @Synchronized fun get(keyId: String): PublicKey? = if (keyId in revoked) null else keys[keyId]
    @Synchronized fun isRevoked(keyId: String): Boolean = keyId in revoked
}

sealed class Verification {
    data class Verified(val keyId: String) : Verification()
    /** No SIGNATURE file. Installable only in developer mode, and marked as such. */
    object Unsigned : Verification()
    data class Invalid(val reason: String) : Verification()
}

object PackageVerifier {
    fun verify(pkg: PluginPackage, trust: TrustStore): Verification {
        val s = pkg.signature ?: return Verification.Unsigned
        if (trust.isRevoked(s.keyId)) return Verification.Invalid("publisher key '${s.keyId}' is revoked")
        val key = trust.get(s.keyId) ?: return Verification.Invalid("publisher key '${s.keyId}' is not trusted")
        return try {
            val v = Signature.getInstance("SHA256withECDSA")
            v.initVerify(key)
            v.update(pkg.digest())
            if (v.verify(s.signature)) Verification.Verified(s.keyId) else Verification.Invalid("signature does not match the package")
        } catch (e: java.security.GeneralSecurityException) {
            Verification.Invalid("signature could not be checked")
        }
    }

    fun sha256Hex(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
