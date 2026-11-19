package com.powerfast.core.engine

import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportRequest

data class ProbeResult(
    val code: Int,
    val totalSize: Long,
    val rangeSupported: Boolean,
    /** Strong ETag, else Last-Modified; null if the server gives no validator. */
    val validator: String?,
    val contentType: String?,
    val protocol: String,
)

/**
 * Streaming probe (SR-5, OT-5): sends `Range: bytes=0-`, reads the status line and headers, then
 * closes the body without reading it. A server that ignores Range and sends a huge 200 costs only
 * what is already in socket buffers.
 */
class Probe(private val transport: Transport) {
    fun probe(url: String): ProbeResult {
        val call = transport.newCall(TransportRequest(url = url, rangeStart = 0, segmentIndex = -1))
        call.execute().use { r ->
            val etag = r.header("ETag")?.takeIf { !it.startsWith("W/") }
            val validator = etag ?: r.header("Last-Modified")
            val total: Long
            val ranged: Boolean
            if (r.code == 206) {
                total = r.header("Content-Range")?.substringAfterLast('/')?.trim()?.toLongOrNull() ?: -1L
                ranged = total > 0
            } else {
                total = r.header("Content-Length")?.trim()?.toLongOrNull() ?: -1L
                ranged = false
            }
            call.cancel() // close after headers; never drain or buffer the body
            return ProbeResult(r.code, total, ranged, validator, r.header("Content-Type"), r.protocol)
        }
    }
}
