package com.powerfast.protocols.net

import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.net.Socks5SocketFactory
import com.powerfast.core.transport.ProxyAuthException
import com.powerfast.core.transport.ProxyUnsupportedException
import com.powerfast.protocols.CancelSignal
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.util.Base64

/**
 * Opens TCP connections for the non-HTTP engines along the resolved [ProxyRoute] (ADR-019):
 *  - Direct: a plain socket that never consults the JVM-wide proxy selector;
 *  - SOCKS5: `:core`'s own handshake with remote name resolution (no DNS query for the target leaves the device);
 *  - HTTP proxy: a CONNECT tunnel (RFC 9110 §9.3.6), host name sent to the proxy;
 *  - anything else: refused. There is no path that falls back to a direct connection.
 */
class ProxyConnector(val route: ProxyRoute, private val connectTimeoutMs: Int = 15_000, private val readTimeoutMs: Int = 30_000) {

    val isProxied: Boolean get() = route !is ProxyRoute.Direct

    @Throws(IOException::class)
    fun connect(host: String, port: Int, cancel: CancelSignal): Socket {
        cancel.throwIfCancelled()
        val socket: Socket = when (route) {
            is ProxyRoute.Direct -> Socket(Proxy.NO_PROXY)
            is ProxyRoute.Socks5 -> Socks5SocketFactory(route.host, route.port, route.user, route.password).createSocket()
            is ProxyRoute.Http -> Socket(Proxy.NO_PROXY)
            is ProxyRoute.Socks4 -> throw ProxyUnsupportedException("SOCKS4/4a is not supported; refusing instead of connecting directly")
        }
        cancel.register(socket)
        try {
            when (route) {
                is ProxyRoute.Direct -> socket.connect(InetSocketAddress(host, port), connectTimeoutMs)
                // Unresolved address: the name goes to the proxy; it is not looked up on the device.
                is ProxyRoute.Socks5 -> socket.connect(InetSocketAddress.createUnresolved(host, port), connectTimeoutMs)
                is ProxyRoute.Http -> {
                    socket.connect(InetSocketAddress(route.host, route.port), connectTimeoutMs)
                    socket.soTimeout = readTimeoutMs
                    httpConnect(socket, route, host, port)
                }
                is ProxyRoute.Socks4 -> throw ProxyUnsupportedException("SOCKS4/4a is not supported")
            }
            socket.soTimeout = readTimeoutMs
            socket.tcpNoDelay = true
            return socket
        } catch (e: IOException) {
            try { socket.close() } catch (_: IOException) { }
            cancel.unregister(socket)
            cancel.throwIfCancelled()
            throw e
        }
    }

    private fun httpConnect(socket: Socket, proxy: ProxyRoute.Http, host: String, port: Int) {
        val authority = (if (host.contains(':')) "[$host]" else host) + ":" + port
        val sb = StringBuilder("CONNECT $authority HTTP/1.1\r\nHost: $authority\r\n")
        if (proxy.user != null) {
            val token = Base64.getEncoder().encodeToString("${proxy.user}:${proxy.password ?: ""}".toByteArray(StandardCharsets.UTF_8))
            sb.append("Proxy-Authorization: Basic ").append(token).append("\r\n")
        }
        sb.append("\r\n")
        val out = socket.getOutputStream()
        out.write(sb.toString().toByteArray(StandardCharsets.ISO_8859_1))
        out.flush()
        // Read the reply head byte by byte: nothing after the blank line may be consumed (it belongs to the tunnel).
        val inp = socket.getInputStream()
        val head = ByteArrayOutputStream()
        var state = 0
        while (state < 4) {
            val b = inp.read()
            if (b < 0) throw IOException("HTTP proxy closed the connection during CONNECT")
            head.write(b)
            if (head.size() > 16 * 1024) throw IOException("HTTP proxy reply too long")
            state = when {
                b == '\r'.code && (state == 0 || state == 2) -> state + 1
                b == '\n'.code && (state == 1 || state == 3) -> state + 1
                else -> 0
            }
        }
        val status = String(head.toByteArray(), StandardCharsets.ISO_8859_1).lineSequence().firstOrNull().orEmpty()
        val code = status.split(' ').getOrNull(1)?.toIntOrNull() ?: throw IOException("HTTP proxy sent a bad status line")
        when {
            code in 200..299 -> return
            code == 407 -> throw ProxyAuthException("HTTP proxy refused the credentials (407)")
            code == 403 || code == 405 || code == 501 -> throw ProxyUnsupportedException("HTTP proxy does not allow CONNECT to port $port (HTTP $code); refusing instead of connecting directly")
            else -> throw IOException("HTTP proxy CONNECT failed with HTTP $code")
        }
    }
}
