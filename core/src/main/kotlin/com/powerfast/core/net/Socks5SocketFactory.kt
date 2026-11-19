package com.powerfast.core.net

import com.powerfast.core.transport.ProxyAuthException
import java.io.DataInputStream
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import java.net.SocketAddress
import java.net.UnknownHostException
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import javax.net.SocketFactory

/**
 * Socket factory that tunnels every connection through a SOCKS5 proxy (ADR-019 rule 3).
 *
 * The target host name is sent to the proxy (ATYP 3, remote resolution), so no DNS query for the
 * target leaves the device. Use together with [RemoteResolutionDns].
 */
class Socks5SocketFactory(
    private val proxyHost: String,
    private val proxyPort: Int,
    private val user: String? = null,
    private val password: String? = null,
) : SocketFactory() {
    val tunnelsOpened = AtomicLong()

    override fun createSocket(): Socket = Socks5Socket()

    override fun createSocket(host: String, port: Int): Socket =
        Socks5Socket().also { it.connect(InetSocketAddress.createUnresolved(host, port)) }

    override fun createSocket(host: String, port: Int, localHost: InetAddress?, localPort: Int): Socket =
        createSocket(host, port)

    override fun createSocket(host: InetAddress, port: Int): Socket =
        Socks5Socket().also { it.connect(InetSocketAddress(host, port)) }

    override fun createSocket(address: InetAddress, port: Int, localAddress: InetAddress?, localPort: Int): Socket =
        createSocket(address, port)

    /** Socket(Proxy.NO_PROXY): the hop to our proxy never consults the JVM-wide ProxySelector (IR-10 #10). */
    private inner class Socks5Socket : Socket(Proxy.NO_PROXY) {
        override fun connect(endpoint: SocketAddress, timeout: Int) {
            val target = endpoint as? InetSocketAddress
                ?: throw IOException("SOCKS5: unsupported address type ${endpoint.javaClass.name}")
            // hostString never triggers a reverse lookup; for RemoteResolutionDns addresses it is the original name.
            val targetHost = target.hostString
            super.connect(InetSocketAddress(proxyHost, proxyPort), timeout)
            val previousTimeout = soTimeout
            if (timeout > 0) soTimeout = timeout
            try {
                handshake(targetHost, target.port)
            } catch (e: IOException) {
                try { super.close() } catch (_: IOException) { }
                throw e
            } finally {
                if (!isClosed) soTimeout = previousTimeout
            }
            tunnelsOpened.incrementAndGet()
        }

        private fun handshake(host: String, port: Int) {
            val out = super.getOutputStream()
            val inp = DataInputStream(super.getInputStream())
            val withAuth = user != null
            out.write(byteArrayOf(5, 1, if (withAuth) 2 else 0))
            out.flush()
            if (inp.readUnsignedByte() != 5) throw IOException("SOCKS5: bad version in method reply")
            val method = inp.readUnsignedByte()
            if (method == 0xFF) throw ProxyAuthException("SOCKS5: proxy accepted none of the offered methods")
            val offered = if (withAuth) 2 else 0
            if (method != offered) throw ProxyAuthException("SOCKS5: proxy chose method $method, which was not offered") // IR-10 #11
            if (method == 2) {
                val u = (user ?: "").toByteArray(StandardCharsets.UTF_8)
                val p = (password ?: "").toByteArray(StandardCharsets.UTF_8)
                require(u.size <= 255 && p.size <= 255) { "SOCKS5 credentials longer than 255 bytes" }
                out.write(byteArrayOf(1, u.size.toByte()) + u + byteArrayOf(p.size.toByte()) + p)
                out.flush()
                inp.readUnsignedByte()
                if (inp.readUnsignedByte() != 0) throw ProxyAuthException("SOCKS5: authentication failed")
            }
            val h = host.toByteArray(StandardCharsets.UTF_8)
            require(h.size <= 255) { "SOCKS5 host name longer than 255 bytes" }
            out.write(byteArrayOf(5, 1, 0, 3, h.size.toByte()) + h + byteArrayOf((port shr 8).toByte(), port.toByte()))
            out.flush()
            if (inp.readUnsignedByte() != 5) throw IOException("SOCKS5: bad version in connect reply")
            val rep = inp.readUnsignedByte()
            inp.readUnsignedByte()
            val skip = when (val atyp = inp.readUnsignedByte()) {
                1 -> 4
                4 -> 16
                3 -> inp.readUnsignedByte()
                else -> throw IOException("SOCKS5: bad address type $atyp")
            }
            inp.readFully(ByteArray(skip + 2))
            if (rep != 0) throw IOException("SOCKS5: connect refused by proxy, reply code $rep")
        }
    }
}

/**
 * DNS that never resolves target names locally (ADR-019 rule 3). It returns a placeholder address in
 * 198.18.0.0/15 (benchmark range, never routed) that carries the original name; [Socks5SocketFactory]
 * sends that name to the proxy. If any code path bypassed the socket factory it would hit the
 * unroutable placeholder and fail — it fails closed.
 *
 * Each distinct name gets its own placeholder from a counter (IR-10 #12), so two names never share an
 * address and OkHttp cannot coalesce their HTTP/2 connections. The 2^17 addresses wrap only after
 * 131 072 distinct names in one transport.
 */
class RemoteResolutionDns : okhttp3.Dns {
    val lookups = AtomicLong()
    private val next = AtomicInteger()
    private val assigned = ConcurrentHashMap<String, Int>()

    override fun lookup(hostname: String): List<InetAddress> {
        lookups.incrementAndGet()
        if (hostname.isEmpty()) throw UnknownHostException("empty host")
        val n = assigned.computeIfAbsent(hostname.lowercase()) { next.getAndIncrement() and 0x1FFFF }
        val placeholder = byteArrayOf(198.toByte(), (18 + (n ushr 16)).toByte(), (n ushr 8).toByte(), n.toByte())
        return listOf(InetAddress.getByAddress(hostname, placeholder))
    }
}
