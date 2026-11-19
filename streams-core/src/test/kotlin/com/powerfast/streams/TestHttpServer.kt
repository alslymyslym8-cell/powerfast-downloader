package com.powerfast.streams

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

/**
 * Tiny self-hosted HTTP server for the stream tests (JDK built-in; own synthetic bytes, no media from
 * anyone else). Serves byte arrays with Range support; per-path fault hooks.
 */
class TestHttpServer : AutoCloseable {
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    private val routes = ConcurrentHashMap<String, ByteArray>()
    private val status = ConcurrentHashMap<String, Int>()
    private val failOnce = ConcurrentHashMap<String, AtomicInteger>()
    val hits = ConcurrentHashMap<String, AtomicInteger>()
    @Volatile var delayMs: Long = 0

    init {
        server.executor = Executors.newCachedThreadPool()
        server.createContext("/") { ex -> handle(ex) }
        server.start()
    }

    val base: String get() = "http://127.0.0.1:${server.address.port}"

    fun url(path: String) = base + path

    fun put(path: String, body: ByteArray) { routes[path] = body }
    fun put(path: String, text: String) = put(path, text.toByteArray())

    /** Answer [code] on every request to [path]. */
    fun status(path: String, code: Int) { status[path] = code }

    /** First [times] requests to [path] answer 500. */
    fun failFirst(path: String, times: Int) { failOnce[path] = AtomicInteger(times) }

    fun hitCount(path: String) = hits[path]?.get() ?: 0

    private fun handle(ex: HttpExchange) {
        val path = ex.requestURI.path
        hits.computeIfAbsent(path) { AtomicInteger() }.incrementAndGet()
        try {
            if (delayMs > 0) Thread.sleep(delayMs)
            status[path]?.let { ex.sendResponseHeaders(it, -1); return }
            failOnce[path]?.let { if (it.getAndDecrement() > 0) { ex.sendResponseHeaders(500, -1); return } }
            val body = routes[path] ?: run { ex.sendResponseHeaders(404, -1); return }
            val range = ex.requestHeaders.getFirst("Range")
            if (range != null && range.startsWith("bytes=")) {
                val spec = range.removePrefix("bytes=")
                val start = spec.substringBefore('-').toInt()
                val end = spec.substringAfter('-').takeIf { it.isNotEmpty() }?.toInt()?.coerceAtMost(body.size - 1) ?: (body.size - 1)
                ex.responseHeaders.add("Content-Range", "bytes $start-$end/${body.size}")
                ex.sendResponseHeaders(206, (end - start + 1).toLong())
                ex.responseBody.write(body, start, end - start + 1)
            } else {
                ex.sendResponseHeaders(200, body.size.toLong())
                ex.responseBody.write(body)
            }
        } catch (_: Exception) {
        } finally {
            ex.close()
        }
    }

    override fun close() = server.stop(0)
}
