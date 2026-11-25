package com.powerfast.downloads.engine

import com.powerfast.core.engine.ProbeResult
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.discovery.ConflictType
import com.powerfast.discovery.DiscoveryEngine
import com.powerfast.discovery.DiscoveryResult
import com.powerfast.discovery.ResourceEvidence
import com.powerfast.discovery.adapter.EngineSelection
import java.io.IOException

/**
 * Wiring of the Universal Resource Discovery Engine (:discovery, D-105) into the probe, as
 * UNIVERSAL_ACQUISITION_ARCHITECTURE.md §8 describes: after the :core probe, the first 4096 body bytes
 * (Range bytes=0-4095) and — when ranges work — the last 64 KiB are read, and the engine identifies the
 * resource and selects the download engine. One engine per process (immutable, thread-safe).
 * Discovery never breaks a download by itself failing: any exception means "no verdict".
 */
internal object Discovery {
    val engine: DiscoveryEngine by lazy { DiscoveryEngine() }

    const val HTTP_ADAPTER = "core.http-segmented"

    /** What the runner and the add dialog act on. */
    data class Verdict(
        val result: DiscoveryResult,
        /** Non-null: do not download (Refused or NotAvailable), with the §22 status label and the reason. */
        val blockReason: String?,
        val htmlInsteadOfFile: Boolean,
        val suggestedFileName: String?,
        val detectedType: String?,
        val supportStatus: String,
        val conflicts: List<String>,
        val reportJson: String,
    )

    fun run(transport: Transport, url: String, p: ProbeResult, onCall: (TransportCall) -> Unit = {}): Verdict? = try {
        val head = readRange(transport, url, 0, ResourceEvidence.DEFAULT_HEAD_BYTES.toLong(), onCall)
        val total = p.totalSize.takeIf { it > 0 }
        val tailLen = ResourceEvidence.DEFAULT_TAIL_BYTES.toLong()
        val tail = if (p.rangeSupported && total != null && total > ResourceEvidence.DEFAULT_HEAD_BYTES + tailLen) {
            readRange(transport, url, total - tailLen, tailLen, onCall)
        } else {
            null
        }
        val evidence = ResourceEvidence(
            url = url,
            redirectChain = listOfNotNull(p.finalUrl?.takeIf { it != url }),
            httpStatus = p.code,
            httpProtocol = p.protocol,
            headers = p.headers,
            headBytes = head,
            tailBytes = tail,
            totalSize = total,
            source = "probe",
        )
        verdictOf(engine.discover(evidence))
    } catch (e: Exception) {
        null
    }

    /**
     * Why a blocked resource is not downloaded: PROTECTED for DRM / protection refusals (never circumvented),
     * UNSUPPORTED_RESOURCE for everything this build has no engine for.
     */
    fun failureKind(v: Verdict): com.powerfast.model.FailureKind = failureKind(v.result.download)

    fun failureKind(d: EngineSelection): com.powerfast.model.FailureKind = when (d) {
        is EngineSelection.Refused ->
            if (d.status == com.powerfast.discovery.SupportStatus.PROTECTED_NOT_DOWNLOADABLE) com.powerfast.model.FailureKind.PROTECTED
            else com.powerfast.model.FailureKind.UNSUPPORTED_RESOURCE
        is EngineSelection.NotAvailable ->
            if (d.status == com.powerfast.discovery.SupportStatus.PROTECTED_NOT_DOWNLOADABLE) com.powerfast.model.FailureKind.PROTECTED
            else com.powerfast.model.FailureKind.UNSUPPORTED_RESOURCE
        is EngineSelection.Selected -> com.powerfast.model.FailureKind.UNSUPPORTED_RESOURCE
    }

    fun verdictOf(r: DiscoveryResult): Verdict {
        val block = when (val d = r.download) {
            is EngineSelection.Selected -> if (d.adapterId == HTTP_ADAPTER) null else "${d.status.label}: needs ${d.adapterId}, not in this build"
            is EngineSelection.Refused -> "${d.status.label}: ${d.reason}"
            is EngineSelection.NotAvailable -> "${d.status.label}: ${d.reason}"
        }
        val status = when (val d = r.download) {
            is EngineSelection.Selected -> d.status.label
            is EngineSelection.Refused -> d.status.label
            is EngineSelection.NotAvailable -> d.status.label
        }
        val id = r.identification
        return Verdict(
            result = r,
            blockReason = block,
            htmlInsteadOfFile = id.conflicts.any { it.type == ConflictType.HTML_INSTEAD_OF_FILE },
            suggestedFileName = id.suggestedFileName,
            detectedType = id.best?.let { "${it.name} (${it.formatId})" },
            supportStatus = status,
            conflicts = id.conflicts.map { "${it.type.name}: ${it.message}" },
            reportJson = r.report.toJson(indent = false),
        )
    }

    /** Up to [len] decoded body bytes from [from]; a server that ignores ranges sends 200 and is read from 0 only. */
    private fun readRange(transport: Transport, url: String, from: Long, len: Long, onCall: (TransportCall) -> Unit): ByteArray? {
        val call = transport.newCall(TransportRequest(url = url, rangeStart = from, rangeEndInclusive = from + len - 1, segmentIndex = -1))
        onCall(call)
        return try {
            call.execute().use { r ->
                val ok = r.code == 206 || (r.code == 200 && from == 0L)
                if (!ok) return null
                val out = java.io.ByteArrayOutputStream(len.toInt())
                val buf = ByteArray(8192)
                while (out.size() < len) {
                    val n = r.body.read(buf, 0, minOf(buf.size.toLong(), len - out.size()).toInt())
                    if (n < 0) break
                    out.write(buf, 0, n)
                }
                call.cancel()
                out.toByteArray()
            }
        } catch (e: IOException) {
            null
        }
    }
}
