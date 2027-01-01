package com.powerfast.core.transport

import java.io.Closeable
import java.io.IOException
import java.io.InputStream

/** One HTTP request for a byte range. [rangeEndInclusive] null = open-ended range. */
data class TransportRequest(
    val url: String,
    val rangeStart: Long? = null,
    val rangeEndInclusive: Long? = null,
    /** Strong validator sent as If-Range (ADR-004 rule 5). */
    val ifRange: String? = null,
    /** Segment index; used by the pool-per-segment connection mode (ADR-003 option B). */
    val segmentIndex: Int = -1,
    val headers: Map<String, String> = emptyMap(),
    /** When set, the request is a POST with these bytes. */
    val post: ByteArray? = null,
)

/** A response whose body is streamed, never buffered whole (SR-5). */
class TransportResponse(
    val code: Int,
    val protocol: String,
    private val headerMap: Map<String, List<String>>,
    val body: InputStream,
    private val closer: Closeable,
    /** URL of the final response after redirects (R1a: file name and mirror refresh); null if unknown. */
    val finalUrl: String? = null,
) : Closeable {
    /** Same response with a wrapped body stream (e.g. for byte counting); closing still closes the original. */
    fun withBody(newBody: InputStream): TransportResponse = TransportResponse(code, protocol, headerMap, newBody, closer, finalUrl)

    /** All response headers as received (R1a inc2: evidence for the discovery engine). */
    fun allHeaders(): Map<String, List<String>> = headerMap

    fun header(name: String): String? =
        headerMap.entries.firstOrNull { it.key.equals(name, ignoreCase = true) }?.value?.firstOrNull()

    override fun close() {
        try {
            closer.close()
        } catch (_: IOException) {
            // closing a cancelled stream may throw; ignored on purpose
        }
    }
}

/** A call that can be cancelled from another thread by closing it — never by Thread.interrupt (SR-1). */
interface TransportCall {
    @Throws(IOException::class)
    fun execute(): TransportResponse

    fun cancel()
}

interface Transport {
    /** @throws ProxyUnsupportedException if the configured route cannot be honoured (fail closed, ADR-019). */
    fun newCall(request: TransportRequest): TransportCall
}

/** ADR-019 rule 4: a transport that cannot honour the resolved proxy refuses; it never connects directly. */
class ProxyUnsupportedException(message: String) : IOException(message)

/** The proxy refused our method or credentials: a configuration error, never retried as a transient fault. */
class ProxyAuthException(message: String) : IOException(message)
