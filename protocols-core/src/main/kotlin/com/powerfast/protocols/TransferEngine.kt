package com.powerfast.protocols

import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.net.URI
import java.nio.charset.StandardCharsets
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Common contract of every non-HTTP transfer engine (Directive §4.5; D-109): probe (size, modification
 * time, resumable), ranged read, listing, remote integrity value, authentication, cancellation.
 *
 * Progress, resume, the segment journal, checkpoints and retry are NOT re-implemented per protocol: an
 * engine is exposed to `:core`'s `SegmentedDownloader` through [EngineTransport], so every protocol gets the
 * same crash-safe journal (ADR-004), checkpoint trigger and retry rules as HTTP.
 *
 * Rules for every implementation:
 *  - credentials are passed in memory, never logged and never placed in exception messages;
 *  - the proxy route is honoured or the engine refuses (`ProxyUnsupportedException`); never a silent direct connection (ADR-019);
 *  - TLS certificates and SSH host keys are always verified; there is no switch to turn that off;
 *  - names received from a server never become paths without [SafeNames].
 */
interface TransferEngine : Closeable {
    /** URL schemes (lower case) this engine handles. */
    val schemes: Set<String>

    /** Size, modification time and whether a read can start at an offset. */
    @Throws(IOException::class)
    fun probe(target: RemoteTarget, credentials: Credentials, cancel: CancelSignal = CancelSignal()): RemoteInfo

    /**
     * Opens a read of [length] bytes from [offset] ([length] null = to the end of the file).
     * @throws RangeNotSupportedException if [offset] > 0 and the server cannot start at an offset.
     */
    @Throws(IOException::class)
    fun open(target: RemoteTarget, credentials: Credentials, offset: Long = 0, length: Long? = null, cancel: CancelSignal = CancelSignal()): RangedRead

    /** Entries of a remote directory. Names are already checked with [SafeNames]; unsafe names are dropped and counted. */
    @Throws(IOException::class)
    fun list(target: RemoteTarget, credentials: Credentials, cancel: CancelSignal = CancelSignal()): RemoteListing

    /**
     * Checksum of the remote file computed by the server, as lower-case hex, or null when the protocol or
     * this server has no such command. [algorithm] is a JCA name ("SHA-256", "SHA-1", "MD5").
     */
    @Throws(IOException::class)
    fun remoteChecksum(target: RemoteTarget, credentials: Credentials, algorithm: String, cancel: CancelSignal = CancelSignal()): String? = null

    override fun close() {}
}

data class RemoteInfo(
    /** Size in bytes, or -1 if the server does not tell. */
    val size: Long,
    /** Modification time in milliseconds since the epoch, or null if unknown. */
    val modifiedEpochMs: Long?,
    /** True if a read can start at an offset (FTP REST, SFTP offset read, HTTP Range). */
    val resumable: Boolean,
    val isDirectory: Boolean = false,
    /** A validator the server itself supplied (e.g. a strong WebDAV ETag); null = derive one from size and time. */
    val serverValidator: String? = null,
    val contentType: String? = null,
) {
    /**
     * Value that changes when the remote file changes. Used as the journal validator: a resume is only
     * continued while it is unchanged (ADR-004 rule 5). Null when neither a server validator nor a
     * modification time is known; the download then runs as one stream and is never resumed.
     */
    val validator: String?
        get() = serverValidator ?: if (size >= 0 && modifiedEpochMs != null) "\"pf-$size-${modifiedEpochMs / 1000}\"" else null
}

data class RemoteEntry(val name: String, val isDirectory: Boolean, val size: Long, val modifiedEpochMs: Long?)

data class RemoteListing(val entries: List<RemoteEntry>, /** Names dropped because they were not safe file names. */ val rejectedNames: Int)

/** An open read. [stream] ends after the requested bytes. Close it when done; [cancel] may be called from any thread. */
class RangedRead(val info: RemoteInfo, val offset: Long, val stream: InputStream, private val onClose: () -> Unit) : Closeable {
    override fun close() {
        try { stream.close() } catch (_: IOException) { }
        try { onClose() } catch (_: Exception) { }
    }
    fun cancel() = close()
}

/**
 * Cancellation without thread interrupts (SR-1): the engine registers every socket or channel it opens;
 * [cancel] closes them all, which ends any blocked connect, handshake or read with an IOException.
 */
class CancelSignal {
    private val resources = CopyOnWriteArrayList<Closeable>()
    @Volatile var cancelled = false
        private set

    fun register(c: Closeable) {
        resources += c
        if (cancelled) quietClose(c)
    }

    fun unregister(c: Closeable) { resources -= c }

    fun cancel() {
        cancelled = true
        resources.forEach { quietClose(it) }
    }

    @Throws(IOException::class)
    fun throwIfCancelled() { if (cancelled) throw TransferCancelledException() }

    private fun quietClose(c: Closeable) { try { c.close() } catch (_: Exception) { } }
}

/**
 * Who the user is for one server. Secrets are held as arrays so the caller can [wipe] them; storing them
 * is the caller's job. `toString` never shows a secret.
 */
sealed class Credentials {
    abstract val user: String
    open fun wipe() {}

    /** FTP convention (RFC 1635): user "anonymous". Other protocols treat it as "no credentials". */
    data object Anonymous : Credentials() { override val user = "anonymous" }

    class Password(override val user: String, private val secret: CharArray) : Credentials() {
        fun password(): CharArray = secret
        override fun wipe() = secret.fill('\u0000')
        override fun toString() = "Password(user=<redacted>, password=<redacted>)"
    }

    /** SSH public-key authentication. [privateKey] is the key file content (OpenSSH or PEM), never a path. */
    class PrivateKey(override val user: String, private val key: ByteArray, private val passphrase: ByteArray? = null) : Credentials() {
        fun privateKey(): ByteArray = key
        fun passphrase(): ByteArray? = passphrase
        override fun wipe() { key.fill(0); passphrase?.fill(0) }
        override fun toString() = "PrivateKey(user=<redacted>, key=<redacted>)"
    }
}

/**
 * A parsed remote location. User name and password found in a URL are split off into [embeddedCredentials];
 * [redactedUrl] never contains them, so it is safe as a journal key, in events and in logs.
 */
class RemoteTarget private constructor(
    val scheme: String,
    val host: String,
    val port: Int,
    /** Decoded absolute path, always starting with "/". */
    val path: String,
    /** Raw query (WebDAV only), without "?". */
    val rawQuery: String?,
    val embeddedCredentials: Credentials?,
) {
    val redactedUrl: String
        get() {
            val h = if (host.contains(':')) "[$host]" else host
            val p = if (port == defaultPort(scheme)) "" else ":$port"
            return "$scheme://$h$p${encodePath(path)}${rawQuery?.let { "?$it" } ?: ""}"
        }

    /** Last path segment as a safe local file name, or null if there is none. */
    val fileName: String? get() = path.substringAfterLast('/').takeIf { it.isNotEmpty() }?.let { SafeNames.safeOrNull(it) }

    fun withPath(newPath: String): RemoteTarget = RemoteTarget(scheme, host, port, checkPath(newPath), null, embeddedCredentials)

    /** Target of a child entry returned by a listing of this directory. [name] must be a single safe segment. */
    fun child(name: String): RemoteTarget {
        val safe = SafeNames.safeOrNull(name) ?: throw UnsafeNameException("unsafe entry name")
        return withPath(path.trimEnd('/') + "/" + safe)
    }

    override fun toString(): String = redactedUrl

    companion object {
        fun defaultPort(scheme: String): Int = when (scheme) {
            "ftp", "ftpes" -> 21
            "ftps" -> 990
            "sftp", "scp" -> 22
            "http", "dav", "webdav" -> 80
            "https", "davs", "webdavs" -> 443
            "smb", "cifs" -> 445
            else -> -1
        }

        @Throws(InvalidTargetException::class)
        fun parse(url: String): RemoteTarget {
            val uri = try { URI(url.trim()) } catch (e: Exception) { throw InvalidTargetException("not a valid URL") }
            val scheme = uri.scheme?.lowercase() ?: throw InvalidTargetException("URL has no scheme")
            val host = uri.host?.removeSurrounding("[", "]")?.takeIf { it.isNotBlank() } ?: throw InvalidTargetException("URL has no host")
            val port = if (uri.port > 0) uri.port else defaultPort(scheme)
            if (port !in 1..65535) throw InvalidTargetException("no port known for scheme '$scheme'")
            var rawPath = uri.rawPath.orEmpty().ifEmpty { "/" }
            // RFC 1738 FTP type code (";type=i"): transfers are always binary here, so it is dropped.
            if (scheme.startsWith("ftp")) rawPath = rawPath.replace(Regex(";type=[aidAID]$"), "")
            val path = checkPath(percentDecode(rawPath))
            val info = uri.rawUserInfo
            val creds = if (info.isNullOrEmpty()) null else {
                val user = percentDecode(info.substringBefore(':'))
                if (info.contains(':')) Credentials.Password(user, percentDecode(info.substringAfter(':')).toCharArray())
                else Credentials.Password(user, CharArray(0))
            }
            return RemoteTarget(scheme, host, port, path, uri.rawQuery, creds)
        }

        private fun checkPath(p: String): String {
            if (p.any { it == '\r' || it == '\n' || it == '\u0000' }) throw InvalidTargetException("path contains a control character")
            return if (p.startsWith("/")) p else "/$p"
        }

        internal fun percentDecode(s: String): String {
            if (!s.contains('%')) return s
            val out = java.io.ByteArrayOutputStream()
            var i = 0
            while (i < s.length) {
                val c = s[i]
                if (c == '%' && i + 2 < s.length) {
                    val hex = s.substring(i + 1, i + 3).toIntOrNull(16)
                    if (hex != null) { out.write(hex); i += 3; continue }
                }
                out.write(c.toString().toByteArray(StandardCharsets.UTF_8))
                i++
            }
            return String(out.toByteArray(), StandardCharsets.UTF_8)
        }

        internal fun encodePath(path: String): String {
            val sb = StringBuilder()
            for (b in path.toByteArray(StandardCharsets.UTF_8)) {
                val c = (b.toInt() and 0xFF).toChar()
                if (c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c in "-._~/!$&'()*+,=:@") sb.append(c)
                else sb.append('%').append("%02X".format(b.toInt() and 0xFF))
            }
            return sb.toString()
        }
    }
}

/**
 * Server-provided names (directory listings, Metalink file names, WebDAV hrefs) are untrusted. A name is
 * accepted only as ONE path segment: no separators, no "." or "..", no control characters, no drive or
 * stream syntax. Anything else is rejected, never "repaired" into a different path.
 */
object SafeNames {
    private val reservedWindows = setOf("con", "prn", "aux", "nul") + (1..9).flatMap { listOf("com$it", "lpt$it") }

    fun isSafe(name: String): Boolean {
        if (name.isEmpty() || name.length > 255) return false
        if (name == "." || name == "..") return false
        if (name.any { it == '/' || it == '\\' || it == ':' || it < ' ' || it == '\u007f' }) return false
        if (name.any { it in '‪'..'‮' || it in '⁦'..'⁩' }) return false // bidi overrides hide the real extension
        if (name.endsWith(' ') || name.endsWith('.')) return false
        if (name.substringBefore('.').lowercase() in reservedWindows) return false
        return true
    }

    fun safeOrNull(name: String): String? = name.takeIf { isSafe(it) }

    /**
     * A relative path of several segments (Metalink allows "dir/file"). Every segment must be safe; an
     * absolute path, a back-reference or an empty segment makes the whole path unsafe (RFC 5854 §4.1.2.1).
     */
    fun safeRelativePathOrNull(path: String): String? {
        if (path.isEmpty() || path.startsWith("/") || path.contains('\\')) return null
        val parts = path.split('/')
        if (parts.any { !isSafe(it) }) return null
        return parts.joinToString("/")
    }

    /** Resolves [relative] under [root] and proves the result stays inside [root]. */
    @Throws(UnsafeNameException::class)
    fun resolveInside(root: java.io.File, relative: String): java.io.File {
        val rel = safeRelativePathOrNull(relative) ?: throw UnsafeNameException("unsafe relative path")
        val base = root.canonicalFile
        val f = java.io.File(base, rel).canonicalFile
        if (!f.path.startsWith(base.path + java.io.File.separator)) throw UnsafeNameException("path leaves the download folder")
        return f
    }
}

open class TransferException(message: String, cause: Throwable? = null) : IOException(message, cause)

/** Wrong or missing credentials. Not transient: the task must ask the user, never retry in a loop. */
class AuthFailedException(message: String) : TransferException(message)

class RemoteNotFoundException(message: String) : TransferException(message)

class RangeNotSupportedException(message: String) : TransferException(message)

class TransferCancelledException : TransferException("cancelled")

class InvalidTargetException(message: String) : TransferException(message)

class UnsafeNameException(message: String) : TransferException(message)

/** TLS certificate or host name check failed. Never retried and never bypassed. */
class TlsValidationException(message: String, cause: Throwable? = null) : TransferException(message, cause)

/** SSH host key unknown and not accepted, or different from the stored key. Never bypassed. */
class HostKeyRejectedException(message: String, val changed: Boolean) : TransferException(message)

/** A reply that does not follow the protocol. */
class ProtocolViolationException(message: String) : TransferException(message)

/** Explicit credentials win; user name and password embedded in the URL are used only when none were given. */
fun RemoteTarget.credentialsOr(given: Credentials): Credentials =
    if (given is Credentials.Anonymous) embeddedCredentials ?: given else given
