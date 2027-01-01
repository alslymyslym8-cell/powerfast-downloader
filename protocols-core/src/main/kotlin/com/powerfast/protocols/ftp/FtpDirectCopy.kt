package com.powerfast.protocols.ftp

import com.powerfast.core.net.ProxyRoute
import com.powerfast.protocols.CancelSignal
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.InvalidTargetException
import com.powerfast.protocols.RemoteTarget
import com.powerfast.protocols.TransferException
import com.powerfast.protocols.credentialsOr
import com.powerfast.protocols.net.ProxyConnector
import com.powerfast.protocols.net.TlsSettings
import java.io.IOException
import java.net.Inet4Address
import java.net.InetAddress

/**
 * X15: one FTP server sends a file straight to another (RFC 959, section 5.2); nothing passes through this phone.
 * Plain `ftp://` only: with TLS the servers would have to know each other's certificates. Many servers switch this
 * off, because strangers misused it; then their own answer is shown.
 */
class FtpDirectCopy(route: ProxyRoute = ProxyRoute.Direct, private val resolve: (String) -> Array<InetAddress> = InetAddress::getAllByName) {
    // A large file takes long and the control lines are silent until the end.
    private val connector = ProxyConnector(route, 15_000, 6 * 3_600_000)

    /** Copies [from] to [to] and returns the size. [onProgress] gets what has arrived, when the target server can say it. */
    @Throws(IOException::class)
    fun copy(from: RemoteTarget, to: RemoteTarget, cancel: CancelSignal, overwrite: Boolean = false, onProgress: (Long, Long) -> Unit = { _, _ -> }): Long {
        if (from.scheme != "ftp" || to.scheme != "ftp") throw InvalidTargetException("both addresses must start with ftp://")
        open(from, cancel).use { a ->
            open(to, cancel).use { b ->
                val size = a.size(from.path)
                val there = runCatching { b.size(to.path) }.getOrDefault(-1)
                if (there >= 0 && !overwrite) throw TransferException("the file is already on the other server")
                val pasv = a.command("PASV")
                val port = FtpConnection.parsePasvPort(pasv.lines.last()).takeIf { pasv.code == 227 } ?: throw TransferException("the first server does not take part (${pasv.code})")
                // Only the address of the first server itself is passed on, whatever its answer says.
                val ip = resolve(from.host).firstOrNull { it is Inet4Address } ?: throw TransferException("the first server has no IPv4 address")
                val p = b.command("PORT " + ip.address.joinToString(",") { "${it.toInt() and 255}" } + ",${port / 256},${port % 256}")
                if (!p.positive) throw TransferException("the second server does not accept files from other servers (${p.code})")
                b.send("STOR " + checked(to.path))
                a.send("RETR " + checked(from.path))
                // The second server opens the connection, so it can always answer at once; the first one may wait for it.
                val second = b.readReply()
                if (!second.preliminary) throw TransferException("the second server refused to store the file (${second.code})")
                val first = a.readReply()
                if (!first.preliminary) throw TransferException("the first server refused to send the file (${first.code})")
                val watch = Thread({
                    runCatching { open(to, cancel).use { c -> while (!Thread.interrupted()) { Thread.sleep(2_000); val n = runCatching { c.size(to.path) }.getOrDefault(-1); if (n >= 0) onProgress(n, size) } } }
                }, "pf-fxp").apply { isDaemon = true; start() }
                try {
                    val x = a.readReply(); val y = b.readReply()
                    if (!x.positive || !y.positive) throw TransferException("the copy stopped (${x.code}, ${y.code})")
                } finally {
                    watch.interrupt()
                }
                val done = runCatching { b.size(to.path) }.getOrDefault(-1)
                if (size >= 0 && done >= 0 && size != done) throw TransferException("only $done of $size bytes arrived")
                onProgress(maxOf(done, size), size)
                return maxOf(done, size)
            }
        }
    }

    private fun checked(path: String): String { if (path.any { it == '\r' || it == '\n' || it == '\u0000' }) throw InvalidTargetException("bad path"); return path }

    private fun open(t: RemoteTarget, cancel: CancelSignal): FtpConnection {
        val c = FtpConnection(connector, TlsSettings(), FtpSecurity.PLAIN, t.host, t.port, cancel, null)
        try { c.connectAndLogin(t.credentialsOr(Credentials.Anonymous)); return c } catch (e: IOException) { c.close(); throw e }
    }
}
