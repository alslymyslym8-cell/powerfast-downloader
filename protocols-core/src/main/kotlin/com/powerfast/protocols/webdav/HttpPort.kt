package com.powerfast.protocols.webdav

import com.powerfast.protocols.CancelSignal
import java.io.Closeable
import java.io.IOException
import java.io.InputStream

class HttpRequestSpec(
    val method: String,
    val url: String,
    val headers: List<Pair<String, String>> = emptyList(),
    val body: ByteArray? = null,
    val contentType: String? = null,
)

/** A streamed HTTP response. Close it when done. */
class HttpResponseData(
    val code: Int,
    private val headerMap: Map<String, List<String>>,
    val body: InputStream,
    private val closer: Closeable,
    val finalUrl: String,
) : Closeable {
    fun headers(name: String): List<String> = headerMap.entries.filter { it.key.equals(name, ignoreCase = true) }.flatMap { it.value }
    fun header(name: String): String? = headers(name).firstOrNull()
    override fun close() { try { closer.close() } catch (_: IOException) { } }
}

/** The HTTP exchange WebDAV needs (methods beyond GET, a request body). The product implementation is [OkHttpPort]. */
interface HttpPort {
    @Throws(IOException::class)
    fun execute(request: HttpRequestSpec, cancel: CancelSignal): HttpResponseData
}
