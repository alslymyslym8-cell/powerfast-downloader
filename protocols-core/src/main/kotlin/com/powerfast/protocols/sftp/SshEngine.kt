package com.powerfast.protocols.sftp

import com.jcraft.jsch.Channel
import com.jcraft.jsch.ChannelExec
import com.jcraft.jsch.ChannelSftp
import com.jcraft.jsch.HostKey
import com.jcraft.jsch.HostKeyRepository
import com.jcraft.jsch.JSch
import com.jcraft.jsch.JSchException
import com.jcraft.jsch.Session
import com.jcraft.jsch.SftpException
import com.jcraft.jsch.SocketFactory
import com.jcraft.jsch.UIKeyboardInteractive
import com.jcraft.jsch.UserInfo
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.ProxyAuthException
import com.powerfast.core.transport.ProxyUnsupportedException
import com.powerfast.protocols.AuthFailedException
import com.powerfast.protocols.CancelSignal
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.HostKeyRejectedException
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
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.Socket
import java.nio.charset.StandardCharsets

/**
 * SFTP and SCP (read) engine on the maintained JSch fork `com.github.mwiede:jsch` (BSD-3-Clause, one
 * jar, pure Java, no required dependency).
 *
 *  - Host keys: always verified. A key is accepted only if it equals the stored key for host:port, or — for
 *    a host never seen — if [prompt] returns true, after which it is stored (trust on first use). A key that
 *    differs from the stored one is always refused; the prompt is not even asked. No user name or password
 *    is sent before the host key is accepted.
 *  - Authentication: password (also through keyboard-interactive) or a private key held in memory.
 *  - SFTP reads start at any offset, so a file is fetched as parallel segments: one SSH connection per
 *    server, one SFTP channel per segment.
 *  - SCP (`scp://`) is a single stream from the start: the protocol has no offset, so no resume.
 *  - Proxy: SOCKS5 and HTTP CONNECT through [ProxyConnector]; other routes are refused.
 */
class SshEngine(
    route: ProxyRoute = ProxyRoute.Direct,
    private val hostKeys: HostKeyStore,
    private val prompt: HostKeyPrompt = HostKeyPrompt.RejectUnknown,
    private val connectTimeoutMs: Int = 15_000,
    private val readTimeoutMs: Int = 30_000,
) : TransferEngine {
    private val connector = ProxyConnector(route, connectTimeoutMs, readTimeoutMs)
    private val sessions = HashMap<String, Session>()
    private val lock = Any()

    override val schemes: Set<String> = setOf("sftp", "scp")

    // ---- session ---------------------------------------------------------------------------------------------

    /** Outcome of the host key check of one connection attempt, read after JSch reports a failure. */
    private class Verdict { @Volatile var rejected: HostKeyRejectedException? = null; @Volatile var io: IOException? = null }

    private inner class TofuRepository(private val host: String, private val port: Int, private val verdict: Verdict) : HostKeyRepository {
        override fun check(ignoredHost: String?, key: ByteArray): Int {
            val type = HostKeys.keyType(key) ?: run {
                verdict.rejected = HostKeyRejectedException("SSH server sent a malformed host key", changed = false)
                return HostKeyRepository.NOT_INCLUDED
            }
            val known = hostKeys.find(host, port)
            if (known.any { it.key.contentEquals(key) }) return HostKeyRepository.OK
            if (known.any { it.keyType == type }) {
                verdict.rejected = HostKeyRejectedException(
                    "SSH host key of $host:$port is different from the stored key (now ${HostKeys.fingerprint(key)}). " +
                        "Possible interception; the connection was refused.", changed = true)
                return HostKeyRepository.CHANGED
            }
            // Unknown host (or a key type never stored for it): only an explicit answer makes it trusted.
            val accepted = try { prompt.acceptNewHost(host, port, type, HostKeys.fingerprint(key)) } catch (_: RuntimeException) { false }
            if (!accepted) {
                verdict.rejected = HostKeyRejectedException("SSH host key of $host:$port is not known and was not accepted (${HostKeys.fingerprint(key)})", changed = false)
                return HostKeyRepository.NOT_INCLUDED
            }
            hostKeys.add(KnownHostKey(host, port, type, key.copyOf()))
            return HostKeyRepository.OK
        }

        private fun stored(): Array<HostKey> = hostKeys.find(host, port).mapNotNull {
            try { HostKey(host, it.key) } catch (_: JSchException) { null }
        }.toTypedArray()

        override fun getHostKey(): Array<HostKey> = stored()
        override fun getHostKey(h: String?, type: String?): Array<HostKey> = stored().filter { type == null || it.type == type }.toTypedArray()
        override fun add(hostkey: HostKey?, ui: UserInfo?) {} // keys are added only in check(), after the prompt
        override fun remove(h: String?, type: String?) {}
        override fun remove(h: String?, type: String?, key: ByteArray?) {}
        override fun getKnownHostsRepositoryID(): String = "powerfast-tofu"
    }

    /** Answers a keyboard-interactive login that asks one hidden question (the password); never shows anything. */
    private class PasswordAnswers(private val password: CharArray) : UserInfo, UIKeyboardInteractive {
        override fun promptKeyboardInteractive(destination: String?, name: String?, instruction: String?, prompts: Array<out String>?, echo: BooleanArray?): Array<String>? {
            if (prompts == null || prompts.size != 1 || echo == null || echo[0]) return null
            return arrayOf(String(password))
        }
        override fun getPassphrase(): String? = null
        override fun getPassword(): String? = null
        override fun promptPassword(message: String?): Boolean = false
        override fun promptPassphrase(message: String?): Boolean = false
        override fun promptYesNo(message: String?): Boolean = false
        override fun showMessage(message: String?) {}
    }

    private fun session(target: RemoteTarget, given: Credentials, cancel: CancelSignal): Session {
        val credentials = target.credentialsOr(given)
        if (credentials is Credentials.Anonymous) throw AuthFailedException("SSH needs a user name with a password or a key")
        val key = "${target.host.lowercase()}:${target.port}:${credentials.user}"
        synchronized(lock) {
            sessions[key]?.let { if (it.isConnected) return it else sessions.remove(key) }
            cancel.throwIfCancelled()
            val verdict = Verdict()
            val jsch = JSch()
            jsch.hostKeyRepository = TofuRepository(target.host, target.port, verdict)
            val session = try {
                if (credentials is Credentials.PrivateKey) jsch.addIdentity("key", credentials.privateKey().copyOf(), null, credentials.passphrase()?.copyOf())
                jsch.getSession(credentials.user, target.host, target.port)
            } catch (e: JSchException) {
                throw AuthFailedException("SSH private key could not be read (wrong format or passphrase)")
            }
            session.setConfig("StrictHostKeyChecking", "yes")
            session.setConfig("NumberOfPasswordPrompts", "1")
            when (credentials) {
                is Credentials.Password -> {
                    session.setConfig("PreferredAuthentications", "password,keyboard-interactive")
                    session.setPassword(String(credentials.password()).toByteArray(StandardCharsets.UTF_8))
                    session.userInfo = PasswordAnswers(credentials.password())
                }
                else -> session.setConfig("PreferredAuthentications", "publickey")
            }
            session.setSocketFactory(object : SocketFactory {
                override fun createSocket(host: String, port: Int): Socket = try {
                    // The connection outlives this call (other segments share it), so it is not tied to this call's
                    // cancel signal; cancelling during the handshake goes through the session (see `stopper`).
                    connector.connect(host, port, CancelSignal())
                } catch (e: IOException) {
                    verdict.io = e
                    throw e
                }
                override fun getInputStream(socket: Socket): InputStream = socket.getInputStream()
                override fun getOutputStream(socket: Socket): OutputStream = socket.getOutputStream()
            })
            session.timeout = readTimeoutMs
            val stopper = Closeable { session.disconnect() }
            cancel.register(stopper)
            try {
                session.connect(connectTimeoutMs)
            } catch (e: JSchException) {
                session.disconnect()
                cancel.throwIfCancelled()
                verdict.rejected?.let { throw it }
                (verdict.io as? ProxyUnsupportedException)?.let { throw it }
                (verdict.io as? ProxyAuthException)?.let { throw it }
                val m = e.message.orEmpty()
                if (m.startsWith("Auth fail") || m.startsWith("Auth cancel") || m.contains("USERAUTH fail") || m.contains("Too many authentication failures")) {
                    throw AuthFailedException("SSH login refused")
                }
                throw TransferException("SSH connection failed: ${m.take(200)}", verdict.io)
            } finally {
                cancel.unregister(stopper)
            }
            sessions[key] = session
            return session
        }
    }

    private fun <T : Channel> channel(session: Session, type: String, cancel: CancelSignal, configure: (T) -> Unit = {}): T {
        try {
            @Suppress("UNCHECKED_CAST")
            val ch = session.openChannel(type) as T
            configure(ch)
            cancel.register(Closeable { ch.disconnect() })
            if (ch !is ChannelExec) ch.connect(connectTimeoutMs)
            return ch
        } catch (e: JSchException) {
            cancel.throwIfCancelled()
            // A dead connection is dropped so the retry of :core opens a new one.
            if (!session.isConnected) synchronized(lock) { sessions.values.remove(session) }
            throw TransferException("SSH channel failed: ${e.message.orEmpty().take(200)}")
        }
    }

    private fun translate(e: SftpException): IOException = when (e.id) {
        ChannelSftp.SSH_FX_NO_SUCH_FILE -> RemoteNotFoundException("SFTP: no such file")
        ChannelSftp.SSH_FX_PERMISSION_DENIED -> RemoteNotFoundException("SFTP: permission denied")
        else -> TransferException("SFTP error ${e.id}")
    }

    // ---- TransferEngine --------------------------------------------------------------------------------------

    override fun probe(target: RemoteTarget, credentials: Credentials, cancel: CancelSignal): RemoteInfo {
        val session = session(target, credentials, cancel)
        if (target.scheme == "scp") return scpOpen(session, target, cancel, headerOnly = true).info
        val ch = channel<ChannelSftp>(session, "sftp", cancel)
        try {
            return sftpStat(ch, target.path)
        } finally {
            ch.disconnect()
        }
    }

    private fun sftpStat(ch: ChannelSftp, path: String): RemoteInfo = try {
        val a = ch.stat(path)
        if (a.isDir) RemoteInfo(-1, null, resumable = false, isDirectory = true)
        else RemoteInfo(a.size, (a.mTime.toLong() and 0xFFFFFFFFL) * 1000L, resumable = true)
    } catch (e: SftpException) {
        throw translate(e)
    }

    override fun open(target: RemoteTarget, credentials: Credentials, offset: Long, length: Long?, cancel: CancelSignal): RangedRead {
        require(offset >= 0 && (length == null || length >= 0)) { "bad range" }
        val session = session(target, credentials, cancel)
        if (target.scheme == "scp") {
            if (offset > 0) throw RangeNotSupportedException("SCP cannot start at an offset")
            return scpOpen(session, target, cancel, headerOnly = false)
        }
        if (target.scheme != "sftp") throw InvalidTargetException("not an SFTP or SCP URL")
        val ch = channel<ChannelSftp>(session, "sftp", cancel)
        try {
            val info = sftpStat(ch, target.path)
            if (info.isDirectory || offset >= info.size || length == 0L) {
                ch.disconnect()
                return RangedRead(info, offset, ByteArrayInputStream(ByteArray(0))) {}
            }
            val raw = try { ch.get(target.path, null, offset) } catch (e: SftpException) { throw translate(e) }
            val limit = minOf(length ?: Long.MAX_VALUE, info.size - offset)
            return RangedRead(info, offset, Bounded(raw, limit, "SFTP")) { ch.disconnect() }
        } catch (e: IOException) {
            ch.disconnect()
            throw e
        }
    }

    override fun list(target: RemoteTarget, credentials: Credentials, cancel: CancelSignal): RemoteListing {
        val session = session(target, credentials, cancel)
        val ch = channel<ChannelSftp>(session, "sftp", cancel)
        try {
            var rejected = 0
            val entries = ArrayList<RemoteEntry>()
            for (e in ch.ls(target.path)) {
                val name = e.filename
                if (name == "." || name == "..") continue
                if (!SafeNames.isSafe(name)) { rejected++; continue }
                val a = e.attrs
                entries += RemoteEntry(name, a.isDir, if (a.isDir) -1 else a.size, (a.mTime.toLong() and 0xFFFFFFFFL) * 1000L)
            }
            return RemoteListing(entries, rejected)
        } catch (e: SftpException) {
            throw translate(e)
        } finally {
            ch.disconnect()
        }
    }

    // ---- SCP (source mode of the remote scp: `scp -p -f path`) -----------------------------------------------

    private fun scpOpen(session: Session, target: RemoteTarget, cancel: CancelSignal, headerOnly: Boolean): RangedRead {
        val path = target.path
        if (path.any { it < ' ' }) throw InvalidTargetException("path contains a control character")
        // The path is one single-quoted shell word: nothing in it is interpreted by the remote shell.
        val quoted = "'" + path.replace("'", "'\\''") + "'"
        val ch = channel<ChannelExec>(session, "exec", cancel) { it.setCommand("scp -p -f $quoted") }
        try {
            val out = ch.outputStream
            val inp = ch.inputStream
            ch.connect(connectTimeoutMs)
            fun ack() { out.write(0); out.flush() }
            ack()
            var mtime: Long? = null
            while (true) {
                val kind = inp.read()
                if (kind < 0) throw TransferException("SCP: connection closed before the file header")
                val line = readLine(inp)
                when (kind.toChar()) {
                    'T' -> { mtime = line.substringBefore(' ').toLongOrNull()?.times(1000); ack() }
                    'C' -> {
                        val parts = line.split(' ', limit = 3)
                        val size = parts.getOrNull(1)?.toLongOrNull()?.takeIf { it >= 0 } ?: throw ProtocolViolationException("bad SCP file header")
                        val info = RemoteInfo(size, mtime, resumable = false)
                        if (headerOnly) {
                            ch.disconnect()
                            return RangedRead(info, 0, ByteArrayInputStream(ByteArray(0))) {}
                        }
                        ack()
                        return RangedRead(info, 0, Bounded(inp, size, "SCP")) { ch.disconnect() }
                    }
                    'D' -> { ch.disconnect(); return RangedRead(RemoteInfo(-1, null, false, isDirectory = true), 0, ByteArrayInputStream(ByteArray(0))) {} }
                    '\u0001', '\u0002' -> {
                        if (line.contains("No such file", ignoreCase = true) || line.contains("not a regular file", ignoreCase = true) || line.contains("Permission denied", ignoreCase = true)) {
                            throw RemoteNotFoundException("SCP: no such file, or not readable")
                        }
                        throw TransferException("SCP: the server reported an error")
                    }
                    else -> throw ProtocolViolationException("unexpected SCP message")
                }
            }
        } catch (e: JSchException) {
            ch.disconnect()
            throw TransferException("SCP channel failed: ${e.message.orEmpty().take(200)}")
        } catch (e: IOException) {
            ch.disconnect()
            throw e
        }
    }

    private fun readLine(inp: InputStream): String {
        val b = ByteArrayOutputStream()
        while (true) {
            val c = inp.read()
            if (c < 0 || c == '\n'.code) break
            b.write(c)
            if (b.size() > 8192) throw ProtocolViolationException("SCP header line too long")
        }
        return String(b.toByteArray(), StandardCharsets.UTF_8)
    }

    /** Ends after [limit] bytes; an earlier end of the underlying stream is an error, never a short file. */
    private class Bounded(private val inner: InputStream, private val limit: Long, private val what: String) : InputStream() {
        private var read = 0L
        override fun read(): Int {
            val one = ByteArray(1)
            return if (read(one, 0, 1) < 0) -1 else one[0].toInt() and 0xFF
        }
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (len == 0) return 0
            if (read >= limit) return -1
            val n = inner.read(b, off, minOf(len.toLong(), limit - read).toInt())
            if (n < 0) throw TransferException("$what stream ended ${limit - read} bytes early")
            read += n
            return n
        }
        override fun close() { try { inner.close() } catch (_: IOException) { } }
    }

    override fun close() {
        synchronized(lock) {
            sessions.values.forEach { runCatching { it.disconnect() } }
            sessions.clear()
        }
    }
}
