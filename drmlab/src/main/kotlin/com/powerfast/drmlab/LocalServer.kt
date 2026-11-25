package com.powerfast.drmlab

import com.sun.net.httpserver.HttpServer
import java.net.InetAddress
import java.net.InetSocketAddress

/** The simulator on a loopback-only HTTP port, for lab players that need a licence URL. JVM only. */
class LocalLicenseServer(private val simulator: LicenseServerSimulator) : AutoCloseable {
    private val server: HttpServer = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
    val url: String get() = "http://127.0.0.1:${server.address.port}/license"

    init {
        server.createContext("/") { ex ->
            val body = ex.requestBody.readNBytes(64 * 1024).toString(Charsets.UTF_8)
            val (status, answer) = simulator.handleHttp(ex.requestMethod, ex.requestURI.path, body)
            val bytes = answer.toByteArray(Charsets.UTF_8)
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(status, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        server.start()
    }

    override fun close() = server.stop(0)
}
