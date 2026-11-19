package com.powerfast.core.engine

import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

data class ProbeResult(
    val code: Int,
    val totalSize: Long,
    val rangeSupported: Boolean,
    /** Strong ETag, else a strong Last-Modified (RFC 9110 §13.1.5); null if the server gives no strong validator. */
    val validator: String?,
    val contentType: String?,
    val protocol: String,
    /** Retry-After of a 429/503 answer in milliseconds, or 0 if absent. */
    val retryAfterMs: Long = 0,
    /** Raw Content-Disposition header (R1a: file name, FR-035). */
    val contentDisposition: String? = null,
    /** URL after redirects, if the transport reports it. */
    val finalUrl: String? = null,
    /** All response headers (R1a inc2: discovery evidence, D-105 §8). */
    val headers: Map<String, List<String>> = emptyMap(),
)

/**
 * Streaming probe (SR-5, OT-5): sends `Range: bytes=0-`, reads the status line and headers, then
 * closes the body without reading it. A server that ignores Range and sends a huge 200 costs only
 * what is already in socket buffers.
 */
class Probe(private val transport: Transport) {
    /** [onCall] sees the call before it executes, so the caller can cancel it (pause). */
    fun probe(url: String, onCall: (TransportCall) -> Unit = {}): ProbeResult {
        val call = transport.newCall(TransportRequest(url = url, rangeStart = 0, segmentIndex = -1))
        onCall(call)
        call.execute().use { r ->
            val etag = r.header("ETag")?.takeIf { !it.startsWith("W/") }
            val validator = etag ?: strongLastModified(r.header("Last-Modified"), r.header("Date"))
            val total: Long
            val ranged: Boolean
            if (r.code == 206) {
                total = r.header("Content-Range")?.substringAfterLast('/')?.trim()?.toLongOrNull() ?: -1L
                ranged = total > 0
            } else {
                total = r.header("Content-Length")?.trim()?.toLongOrNull() ?: -1L
                ranged = false
            }
            val retryAfter = if (r.code == 429 || r.code == 503) retryAfterMs(r.header("Retry-After")) else 0L
            call.cancel() // close after headers; never drain or buffer the body
            return ProbeResult(
                r.code, total, ranged, validator, r.header("Content-Type"), r.protocol, retryAfter,
                contentDisposition = r.header("Content-Disposition"),
                finalUrl = r.finalUrl,
                headers = r.allHeaders(),
            )
        }
    }

    companion object {
        /** Retry-After in delta-seconds; an HTTP-date or a missing value counts as 1 s. */
        fun retryAfterMs(value: String?): Long = (value?.trim()?.toLongOrNull()?.coerceAtLeast(0) ?: 1L) * 1000

        /**
         * RFC 9110 §13.1.5: a Last-Modified date may be used in If-Range only if it is strong, that is
         * at least 1 s older than the response's Date. Without a Date header it is treated as weak.
         */
        fun strongLastModified(lastModified: String?, date: String?): String? {
            if (lastModified == null || date == null) return null
            return try {
                val lm = ZonedDateTime.parse(lastModified.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()
                val d = ZonedDateTime.parse(date.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()
                if (d.epochSecond - lm.epochSecond >= 1) lastModified else null
            } catch (_: java.time.format.DateTimeParseException) {
                null
            }
        }
    }
}
