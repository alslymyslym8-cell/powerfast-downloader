package com.powerfast.protocols.ftp

import com.powerfast.core.net.ProxyRoute
import com.powerfast.protocols.CancelSignal
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.InvalidTargetException
import com.powerfast.protocols.ProtocolViolationException
import com.powerfast.protocols.RangeNotSupportedException
import com.powerfast.protocols.RangedRead
import com.powerfast.protocols.RemoteEntry
import com.powerfast.protocols.RemoteInfo
import com.powerfast.protocols.RemoteListing
import com.powerfast.protocols.RemoteNotFoundException
import com.powerfast.protocols.RemoteTarget
import com.powerfast.protocols.SafeNames
import com.powerfast.protocols.TransferEngine
import com.powerfast.protocols.TransferException
import com.powerfast.protocols.credentialsOr
import com.powerfast.protocols.net.ProxyConnector
import com.powerfast.protocols.net.TlsSettings
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.Socket
import java.nio.charset.StandardCharsets

/**
 * FTP and FTPS engine (Directive §4.2; A-0159…A-0164). Schemes: `ftp://` plain, `ftpes://` explicit
 * TLS, `ftps://` implicit TLS. Passive mode (EPSV, then PASV), binary type, REST resume, UTF-8 names,
 * MLSD/LIST listing. One control connection per operation: every parallel segment has its own
 * control + data connection pair, which is how segmented FTP works on any server.
 *
 * Proxy: SOCKS5 and HTTP CONNECT carry both the control and the data connections; any other route is refused.
 */
class FtpEngine(
    route: ProxyRoute = ProxyRoute.Direct,
    private val tls: TlsSettings = TlsSettings(),
    connectTimeoutMs: Int = 15_000,
    readTimeoutMs: Int = 30_000,
    /** Receives the control dialogue with the password masked (diagnostics; null = nothing is recorded). */
    private val trace: ((String) -> Unit)? = null,
) : TransferEngine {
    private val connector = ProxyConnector(route, connectTimeoutMs, readTimeoutMs)

    override val schemes: Set<String> = setOf("ftp", "ftpes", "ftps")

    private fun securityOf(target: RemoteTarget): FtpSecurity = when (target.scheme) {
        "ftp" -> FtpSecurity.PLAIN
        "ftpes" -> FtpSecurity.EXPLICIT_TLS
        "ftps" -> FtpSecurity.IMPLICIT_TLS
        else -> throw InvalidTargetException("not an FTP URL")
    }

    private fun connect(target: RemoteTarget, credentials: Credentials, cancel: CancelSignal): FtpConnection {
        val c = FtpConnection(connector, tls, securityOf(target), target.host, target.port, cancel, trace)
        try {
            c.connectAndLogin(target.credentialsOr(credentials))
            return c
        } catch (e: IOException) {
            c.close()
            throw e
        }
    }

    private fun stat(c: FtpConnection, path: String, testRestart: Boolean): RemoteInfo {
        val size = try {
            c.size(path)
        } catch (e: RemoteNotFoundException) {
            if (c.isDirectory(path)) return RemoteInfo(-1, null, resumable = false, isDirectory = true)
            throw e
        }
        val modified = c.modified(path)
        val resumable = if (testRestart) c.supportsRestart() else c.has("REST STREAM") || c.features.isEmpty()
        return RemoteInfo(size, modified, resumable)
    }

    override fun probe(target: RemoteTarget, credentials: Credentials, cancel: CancelSignal): RemoteInfo =
        connect(target, credentials, cancel).use { c ->
            val info = stat(c, target.path, testRestart = true)
            c.quitQuietly()
            info
        }

    override fun open(target: RemoteTarget, credentials: Credentials, offset: Long, length: Long?, cancel: CancelSignal): RangedRead {
        require(offset >= 0 && (length == null || length >= 0)) { "bad range" }
        val c = connect(target, credentials, cancel)
        var data: Socket? = null
        try {
            var info = stat(c, target.path, testRestart = false)
            if (info.isDirectory || (info.size >= 0 && offset >= info.size && offset > 0) || length == 0L) {
                c.quitQuietly(); c.close()
                return RangedRead(info, offset, ByteArrayInputStream(ByteArray(0))) {}
            }
            data = c.openDataSocket()
            if (offset > 0) {
                val rest = c.command("REST $offset")
                if (!rest.intermediate) throw RangeNotSupportedException("FTP server does not support REST (${rest.code})")
            }
            info = info.copy(resumable = info.resumable || offset > 0)
            val retr = c.command("RETR " + FtpConnection.checkArgument(target.path))
            when {
                retr.preliminary -> Unit
                retr.code == 550 -> throw RemoteNotFoundException("FTP: no such file, or not readable (550)")
                else -> throw TransferException("FTP RETR failed (${retr.code})")
            }
            val secured = c.secureData(data)
            data = secured
            val remaining = if (info.size >= 0) info.size - offset else -1L
            val limit = when {
                length != null && remaining >= 0 -> minOf(length, remaining)
                length != null -> length
                else -> remaining
            }
            val stream = TransferStream(secured.getInputStream(), limit, toNaturalEnd = length == null || (remaining >= 0 && length >= remaining), c)
            return RangedRead(info, offset, stream) {
                try { secured.close() } catch (_: IOException) { }
                cancel.unregister(secured)
                c.close()
            }
        } catch (e: IOException) {
            data?.let { try { it.close() } catch (_: IOException) { } }
            c.close()
            throw e
        }
    }

    /**
     * Data stream of one RETR. It ends after [limit] bytes when the limit is known. When the stream runs to
     * the natural end of the file, the server's completion reply is checked: an end of data that the server
     * does not confirm with 226 is an error, not a complete file.
     */
    private class TransferStream(
        private val inner: InputStream,
        private val limit: Long,
        private val toNaturalEnd: Boolean,
        private val control: FtpConnection,
    ) : InputStream() {
        private var read = 0L
        private var finished = false

        override fun read(): Int {
            val one = ByteArray(1)
            val n = read(one, 0, 1)
            return if (n < 0) -1 else one[0].toInt() and 0xFF
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (len == 0) return 0
            if (limit in 0..read) { confirm(); return -1 }
            val want = if (limit >= 0) minOf(len.toLong(), limit - read).toInt() else len
            val n = inner.read(b, off, want)
            if (n < 0) {
                if (limit >= 0) throw TransferException("FTP data connection ended ${limit - read} bytes early")
                confirm()
                return -1
            }
            read += n
            return n
        }

        private fun confirm() {
            if (finished || !toNaturalEnd) return
            finished = true
            try { inner.close() } catch (_: IOException) { }
            val r = control.readReply()
            if (!r.positive) throw TransferException("FTP transfer not completed by the server (${r.code})")
            control.quitQuietly()
        }

        override fun close() = inner.close()
    }

    override fun list(target: RemoteTarget, credentials: Credentials, cancel: CancelSignal): RemoteListing =
        connect(target, credentials, cancel).use { c ->
            val machine = c.has("MLST") || c.has("MLSD")
            val raw = c.openDataSocket()
            var data: Socket = raw
            try {
                val cmd = (if (machine) "MLSD " else "LIST ") + FtpConnection.checkArgument(target.path)
                val r = c.command(cmd)
                when {
                    r.preliminary -> Unit
                    r.code == 550 -> throw RemoteNotFoundException("FTP: no such directory (550)")
                    else -> throw TransferException("FTP listing failed (${r.code})")
                }
                data = c.secureData(raw)
                val bytes = ByteArrayOutputStream()
                val buf = ByteArray(8192)
                val inp = data.getInputStream()
                while (true) {
                    val n = inp.read(buf)
                    if (n < 0) break
                    bytes.write(buf, 0, n)
                    if (bytes.size() > MAX_LISTING_BYTES) throw ProtocolViolationException("FTP listing larger than ${MAX_LISTING_BYTES / (1024 * 1024)} MiB")
                }
                data.close()
                val done = c.readReply()
                if (!done.positive) throw TransferException("FTP listing not completed by the server (${done.code})")
                c.quitQuietly()
                val lines = String(bytes.toByteArray(), StandardCharsets.UTF_8).split('\n').map { it.trimEnd('\r') }.filter { it.isNotEmpty() }
                var rejected = 0
                val entries = ArrayList<RemoteEntry>()
                for (line in lines) {
                    val e = (if (machine) FtpListParser.parseMlsx(line) else FtpListParser.parseList(line)) ?: continue
                    if (e.name == "." || e.name == "..") continue
                    if (!SafeNames.isSafe(e.name)) { rejected++; continue }
                    entries += e
                }
                RemoteListing(entries, rejected)
            } finally {
                try { data.close() } catch (_: IOException) { }
                cancel.unregister(data)
            }
        }

    /**
     * Server-side checksum through the widely deployed non-standard commands (XSHA256, XSHA1, XMD5, XSHA512)
     * or `HASH` (draft-bryan-ftpext-hash). Null when the server advertises none of them in FEAT.
     */
    override fun remoteChecksum(target: RemoteTarget, credentials: Credentials, algorithm: String, cancel: CancelSignal): String? {
        val (x, hashName, hexLength) = when (algorithm.uppercase().replace("-", "")) {
            "SHA256" -> Triple("XSHA256", "SHA-256", 64)
            "SHA512" -> Triple("XSHA512", "SHA-512", 128)
            "SHA1" -> Triple("XSHA1", "SHA-1", 40)
            "MD5" -> Triple("XMD5", "MD5", 32)
            else -> return null
        }
        return connect(target, credentials, cancel).use { c ->
            val path = FtpConnection.checkArgument(target.path)
            val reply = when {
                c.has(x) -> c.command("$x $path")
                c.has("HASH") -> {
                    if (!c.command("OPTS HASH $hashName").positive) return@use null
                    c.command("HASH $path")
                }
                else -> return@use null
            }
            c.quitQuietly()
            if (!reply.positive) return@use null
            reply.lines.last().substring(3).split(' ', '\t').map { it.trim().lowercase() }
                .firstOrNull { it.length == hexLength && it.all { ch -> ch in '0'..'9' || ch in 'a'..'f' } }
        }
    }

    private companion object {
        const val MAX_LISTING_BYTES = 16 * 1024 * 1024
    }
}

/** Parsers for directory listings. They only extract fields; name safety is checked by the caller. */
internal object FtpListParser {
    /** RFC 3659 §7: `fact=value;fact=value; name`. */
    fun parseMlsx(line: String): RemoteEntry? {
        val sep = line.indexOf(' ')
        if (sep < 0) return null
        val name = line.substring(sep + 1)
        val facts = line.substring(0, sep).split(';').filter { it.contains('=') }
            .associate { it.substringBefore('=').lowercase() to it.substringAfter('=') }
        val type = facts["type"]?.lowercase() ?: "file"
        if (type == "cdir" || type == "pdir") return null
        return RemoteEntry(name, type == "dir", facts["size"]?.toLongOrNull() ?: -1, facts["modify"]?.let { FtpConnection.parseTimeVal(it) })
    }

    private val UNIX = Regex("^([\\-dlbcps])[\\-rwxsStTlL+.@]{9,11}\\s+\\d+\\s+\\S+\\s+\\S+\\s+(\\d+)\\s+\\S+\\s+\\S+\\s+\\S+\\s(.+)$")
    private val DOS = Regex("^\\d{2}-\\d{2}-\\d{2,4}\\s+\\d{1,2}:\\d{2}(?:[AP]M)?\\s+(<DIR>|\\d+)\\s+(.+)$")

    /** `ls -l` style (most servers) and the DOS style of IIS. Time is not parsed: it has no year or zone. */
    fun parseList(line: String): RemoteEntry? {
        UNIX.find(line)?.let { m ->
            val kind = m.groupValues[1]
            var name = m.groupValues[3]
            if (kind == "l") name = name.substringBefore(" -> ")
            return RemoteEntry(name, kind == "d", m.groupValues[2].toLongOrNull() ?: -1, null)
        }
        DOS.find(line)?.let { m ->
            val dir = m.groupValues[1] == "<DIR>"
            return RemoteEntry(m.groupValues[2], dir, if (dir) -1 else m.groupValues[1].toLongOrNull() ?: -1, null)
        }
        return null
    }
}
