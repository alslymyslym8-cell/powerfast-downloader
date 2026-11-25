package com.powerfast.protocols.ftp

import com.powerfast.protocols.AuthFailedException
import com.powerfast.protocols.CancelSignal
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.ProtocolViolationException
import com.powerfast.protocols.RemoteNotFoundException
import com.powerfast.protocols.TransferException
import com.powerfast.protocols.net.ProxyConnector
import com.powerfast.protocols.net.TlsSettings
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.Socket
import java.nio.charset.StandardCharsets
import javax.net.ssl.SSLSocket

enum class FtpSecurity {
    /** RFC 959, no encryption (`ftp://`). User name and password cross the network in clear text. */
    PLAIN,
    /** RFC 4217 `AUTH TLS` on the normal port (`ftpes://`). */
    EXPLICIT_TLS,
    /** TLS from the first byte, usually port 990 (`ftps://`). */
    IMPLICIT_TLS,
}

internal class FtpReply(val code: Int, val lines: List<String>) {
    val text: String get() = lines.joinToString("\n")
    val positive: Boolean get() = code in 200..299
    val preliminary: Boolean get() = code in 100..199
    val intermediate: Boolean get() = code in 300..399
}

/**
 * One FTP control connection: minimal own client (RFC 959, 2228/4217 TLS, 2389 FEAT, 2428 EPSV,
 * 2640 UTF8, 3659 SIZE/MDTM/REST/MLSD). Passive mode only. Binary type only.
 * [trace] receives the dialogue with the password replaced; nothing else is logged anywhere.
 */
internal class FtpConnection(
    private val connector: ProxyConnector,
    private val tls: TlsSettings,
    private val security: FtpSecurity,
    val host: String,
    private val port: Int,
    private val cancel: CancelSignal,
    private val trace: ((String) -> Unit)?,
) : Closeable {
    private lateinit var socket: Socket
    private lateinit var input: InputStream
    private lateinit var output: OutputStream
    private var controlTls: SSLSocket? = null
    var features: Set<String> = emptySet()
        private set
    private var epsvRefused = false

    val secured: Boolean get() = controlTls != null

    fun has(feature: String): Boolean = feature.uppercase() in features

    @Throws(IOException::class)
    fun connectAndLogin(credentials: Credentials) {
        socket = connector.connect(host, port, cancel)
        if (security == FtpSecurity.IMPLICIT_TLS) startTls()
        bind()
        var greeting = readReply()
        while (greeting.code == 120) greeting = readReply()
        if (greeting.code == 421) throw TransferException("FTP server not available (421)")
        if (greeting.code != 220) throw ProtocolViolationException("unexpected FTP greeting ${greeting.code}")
        if (security == FtpSecurity.EXPLICIT_TLS) {
            val r = command("AUTH TLS")
            // Fail closed: a server (or an attacker stripping the command) that refuses TLS ends the session
            // before any credential is sent. There is no downgrade to clear text.
            if (r.code != 234) throw TransferException("FTP server refused AUTH TLS (${r.code}); not continuing without encryption")
            startTls()
            bind()
        }
        login(credentials)
        if (secured) {
            if (!command("PBSZ 0").positive) throw TransferException("FTP server refused PBSZ")
            // PROT P: the data channel is encrypted too. A refusal ends the session (no clear-text data channel).
            if (!command("PROT P").positive) throw TransferException("FTP server refused an encrypted data channel (PROT P)")
        }
        val feat = command("FEAT")
        features = if (feat.code == 211) {
            feat.lines.drop(1).dropLast(1).map { it.trim().uppercase() }.filter { it.isNotEmpty() }
                .flatMap { line -> listOf(line, line.substringBefore(' ')) }.toSet()
        } else emptySet()
        if (has("UTF8")) command("OPTS UTF8 ON") // RFC 2640; the reply is not needed
        val type = command("TYPE I")
        if (!type.positive) throw ProtocolViolationException("FTP server refused binary type (${type.code})")
    }

    private fun login(credentials: Credentials) {
        val user: String
        val pass: CharArray
        when (credentials) {
            is Credentials.Anonymous -> { user = "anonymous"; pass = "anonymous@".toCharArray() }
            is Credentials.Password -> { user = credentials.user; pass = credentials.password() }
            is Credentials.PrivateKey -> throw AuthFailedException("FTP does not use SSH keys")
        }
        checkArgument(user)
        checkArgument(String(pass))
        var r = command("USER $user")
        if (r.code == 331) r = command("PASS " + String(pass), shown = "PASS ****")
        when {
            r.code == 230 || r.code == 202 -> return
            r.code == 332 -> throw AuthFailedException("FTP server asks for an account (ACCT), which is not supported")
            r.code == 421 -> throw TransferException("FTP server not available (421)")
            r.code == 530 || r.code == 331 || r.code in 500..599 -> throw AuthFailedException("FTP login refused (${r.code})")
            else -> throw TransferException("FTP login failed (${r.code})")
        }
    }

    private fun startTls() {
        val ssl = tls.wrap(socket, host, port, cancel)
        controlTls = ssl
        socket = ssl
    }

    private fun bind() {
        input = BufferedInputStream(socket.getInputStream(), 4096)
        output = socket.getOutputStream()
    }

    /** Sends one command and returns its final reply. [shown] replaces the line in the trace (passwords). */
    @Throws(IOException::class)
    fun command(line: String, shown: String? = null): FtpReply {
        send(line, shown)
        return readReply()
    }

    @Throws(IOException::class)
    fun send(line: String, shown: String? = null) {
        cancel.throwIfCancelled()
        trace?.invoke("> " + (shown ?: line))
        output.write((line + "\r\n").toByteArray(StandardCharsets.UTF_8))
        output.flush()
    }

    @Throws(IOException::class)
    fun readReply(): FtpReply {
        val lines = ArrayList<String>()
        val first = readLine()
        lines += first
        val code = first.take(3).toIntOrNull()?.takeIf { first.length >= 3 && it in 100..599 }
            ?: throw ProtocolViolationException("bad FTP reply line")
        if (first.length > 3 && first[3] == '-') {
            val end = first.take(3) + " "
            while (true) {
                val l = readLine()
                lines += l
                if (lines.size > 4096) throw ProtocolViolationException("FTP reply too long")
                if (l.startsWith(end) || l == first.take(3)) break
            }
        }
        trace?.invoke("< " + lines.joinToString(" | "))
        return FtpReply(code, lines)
    }

    private fun readLine(): String {
        val buf = ByteArrayOutputStream()
        while (true) {
            val b = input.read()
            if (b < 0) {
                cancel.throwIfCancelled()
                throw TransferException("FTP control connection closed by the server")
            }
            if (b == '\n'.code) break
            if (b != '\r'.code) buf.write(b)
            if (buf.size() > 8192) throw ProtocolViolationException("FTP reply line too long")
        }
        return String(buf.toByteArray(), StandardCharsets.UTF_8)
    }

    /** Size of [path] in bytes, -1 if the server has no SIZE command. Throws [RemoteNotFoundException] on 550. */
    fun size(path: String): Long {
        val r = command("SIZE " + checkArgument(path))
        return when {
            r.code == 213 -> r.lines.last().substring(3).trim().toLongOrNull()?.takeIf { it >= 0 } ?: throw ProtocolViolationException("bad SIZE reply")
            r.code == 550 || r.code == 553 -> throw RemoteNotFoundException("FTP: no such file, or not readable (${r.code})")
            r.code == 530 -> throw AuthFailedException("FTP: not logged in (530)")
            r.code in 500..504 -> -1
            else -> throw TransferException("FTP SIZE failed (${r.code})")
        }
    }

    /** Modification time (UTC) in epoch milliseconds, or null if the server has no MDTM or gives no time. */
    fun modified(path: String): Long? {
        val r = command("MDTM " + checkArgument(path))
        if (r.code != 213) return null
        return parseTimeVal(r.lines.last().substring(3).trim())
    }

    fun isDirectory(path: String): Boolean = command("CWD " + checkArgument(path)).positive

    /** True if the server accepts a restart offset (RFC 3659 REST in stream mode). Leaves the marker at 0. */
    fun supportsRestart(): Boolean {
        if (!command("REST 1").intermediate) return false
        command("REST 0")
        return true
    }

    /**
     * Opens a passive data connection: EPSV first (RFC 2428; works with IPv6 and through proxies), PASV as
     * fallback. The address in a PASV reply is ignored and the control host is used: this is what makes
     * servers behind NAT work and it stops a server from directing the client to a third host.
     */
    @Throws(IOException::class)
    fun openDataSocket(): Socket {
        var dataPort = -1
        if (!epsvRefused) {
            val r = command("EPSV")
            if (r.code == 229) {
                dataPort = parseEpsv(r.lines.last()) ?: throw ProtocolViolationException("bad EPSV reply")
            } else {
                epsvRefused = true
            }
        }
        if (dataPort < 0) {
            val r = command("PASV")
            if (r.code != 227) throw TransferException("FTP server refused passive mode (${r.code}); active mode is not supported")
            dataPort = parsePasvPort(r.lines.last()) ?: throw ProtocolViolationException("bad PASV reply")
        }
        return connector.connect(host, dataPort, cancel)
    }

    /** After the 1xx reply to RETR/LIST: wraps the data socket in TLS when the control channel is protected. */
    @Throws(IOException::class)
    fun secureData(data: Socket): Socket = if (secured) tls.wrap(data, host, port, cancel) else data

    fun quitQuietly() {
        try {
            socket.soTimeout = 2_000
            send("QUIT")
        } catch (_: Exception) {
        }
    }

    override fun close() {
        if (::socket.isInitialized) {
            try { socket.close() } catch (_: IOException) { }
            cancel.unregister(socket)
        }
    }

    companion object {
        /** A command argument must not contain a line break: that would inject a second FTP command. */
        fun checkArgument(arg: String): String {
            if (arg.any { it == '\r' || it == '\n' || it == '\u0000' }) throw ProtocolViolationException("FTP argument contains a control character")
            return arg
        }

        private val EPSV = Regex("\\((.)\\1\\1(\\d{1,5})\\1\\)")
        private val PASV = Regex("(\\d{1,3}),(\\d{1,3}),(\\d{1,3}),(\\d{1,3}),(\\d{1,3}),(\\d{1,3})")

        fun parseEpsv(line: String): Int? = EPSV.find(line)?.groupValues?.get(2)?.toIntOrNull()?.takeIf { it in 1..65535 }

        fun parsePasvPort(line: String): Int? {
            val m = PASV.find(line.substringAfter(' ')) ?: return null
            val n = m.groupValues.drop(1).map { it.toInt() }
            if (n.any { it > 255 }) return null
            return (n[4] * 256 + n[5]).takeIf { it in 1..65535 }
        }

        /** RFC 3659 time-val `YYYYMMDDHHMMSS[.sss]`, always UTC. */
        fun parseTimeVal(v: String): Long? {
            val digits = v.substringBefore('.')
            if (digits.length != 14 || !digits.all { it.isDigit() }) return null
            return try {
                val t = java.time.LocalDateTime.of(
                    digits.substring(0, 4).toInt(), digits.substring(4, 6).toInt(), digits.substring(6, 8).toInt(),
                    digits.substring(8, 10).toInt(), digits.substring(10, 12).toInt(), digits.substring(12, 14).toInt(),
                )
                t.toInstant(java.time.ZoneOffset.UTC).toEpochMilli()
            } catch (_: java.time.DateTimeException) {
                null
            }
        }
    }
}
