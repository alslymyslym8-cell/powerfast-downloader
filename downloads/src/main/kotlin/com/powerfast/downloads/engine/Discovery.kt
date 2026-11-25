package com.powerfast.downloads.engine

import com.powerfast.core.engine.ProbeResult
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.discovery.ConflictType
import com.powerfast.discovery.DiscoveryEngine
import com.powerfast.discovery.DiscoveryResult
import com.powerfast.discovery.ResourceEvidence
import com.powerfast.discovery.ResourceIdentifier
import com.powerfast.discovery.SupportStatus
import com.powerfast.discovery.adapter.EngineSelection
import com.powerfast.model.Identification
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

/**
 * Wiring of the Universal Resource Discovery Engine (:discovery, D-105) into the probe, as
 * UNIVERSAL_ACQUISITION_ARCHITECTURE.md §8 describes: after the :core probe, the first 4096 body bytes
 * (Range bytes=0-4095, or the first bytes of a plain GET when the server refuses ranges) and — when ranges
 * work — the last 64 KiB are read, and the engine identifies the resource and selects the download engine.
 *
 * Download policy (bug-discovery, docs/bugs/DISCOVERY_0.3.0.md): discovery identifies, it does not gate.
 * - Refused (DRM / protected, authorization required, licence, expired signed URL) → not downloaded.
 * - HLS / DASH manifest → [Verdict.streamManifest]: the stream quality picker takes it, never the file engine.
 * - Everything else — including Unknown types and resources without a dedicated adapter — is downloaded as a
 *   plain file by the HTTP engine, with [Verdict.warning] telling the user what could not be checked.
 * Discovery never breaks a download by itself failing: an exception gives an [Inspection] without a verdict
 * and with the reason, so the add sheet can say why nothing was identified.
 */
internal object Discovery {
    val engine: DiscoveryEngine by lazy { DiscoveryEngine() }

    const val HTTP_ADAPTER = "core.http-segmented"

    /** Event-log code of the compact identification record (read back by the details screen). */
    const val EVENT_CODE = "IDENTIFICATION"

    /** Failure detail of a queued task that turned out to be a stream manifest (the details screen offers the picker). */
    const val STREAM_DETAIL = "stream manifest (HLS/DASH): choose a quality in the stream picker"

    /** Last identification per task id (the event log is the durable copy). */
    val cache = ConcurrentHashMap<Long, Identification>()

    /** What the runner and the add dialog act on. */
    data class Verdict(
        val result: DiscoveryResult,
        /** Non-null: do not download (Refused only: DRM / protection / authorization), with the §22 status label and the reason. */
        val blockReason: String?,
        val htmlInsteadOfFile: Boolean,
        val suggestedFileName: String?,
        val detectedType: String?,
        val supportStatus: String,
        val conflicts: List<String>,
        val reportJson: String,
        /** HLS / DASH: route to the stream quality picker. */
        val streamManifest: Boolean,
        /** Downloaded as a plain file, but the user should know this. */
        val warning: String?,
        val identification: Identification,
    )

    /** Result of [inspect]: a verdict, or the reason there is none (shown, never swallowed). */
    data class Inspection(val verdict: Verdict?, val error: String?, val headBytesRead: Int, val rangeFallback: Boolean) {
        /** The identification to show: the verdict's, or an Unknown one that carries the error as its warning. */
        val identification: Identification
            get() = verdict?.identification ?: Identification(
                supportStatus = SupportStatus.PARTIALLY_SUPPORTED.label,
                warning = "identification not possible (${error ?: "no evidence"}): the link is downloaded as a plain file",
            )
    }

    /** Debug/test seam: the last inspection of this process (emulator team, branch e2e-media). Never holds bytes or URLs. */
    @Volatile var lastInspection: Inspection? = null
        private set

    fun run(transport: Transport, url: String, p: ProbeResult, onCall: (TransportCall) -> Unit = {}): Verdict? = inspect(transport, url, p, onCall).verdict

    fun inspect(transport: Transport, url: String, p: ProbeResult, onCall: (TransportCall) -> Unit = {}): Inspection {
        var headRead = 0
        var fallback = false
        val out = try {
            val headLen = ResourceEvidence.DEFAULT_HEAD_BYTES.toLong()
            var head = readRange(transport, url, 0, headLen, onCall)
            if (head == null || (head.isEmpty() && p.totalSize != 0L)) {
                // Server without (working) Range support: the first bytes of a normal GET are the same bytes.
                fallback = true
                head = readPlain(transport, url, headLen, onCall) ?: head
            }
            headRead = head?.size ?: 0
            val total = p.totalSize.takeIf { it > 0 }
            val tailLen = ResourceEvidence.DEFAULT_TAIL_BYTES.toLong()
            val tail = if (p.rangeSupported && total != null && total > ResourceEvidence.DEFAULT_HEAD_BYTES + tailLen) {
                readRange(transport, url, total - tailLen, tailLen, onCall)
            } else if (head != null && total != null && head.size.toLong() == total) {
                head // the whole resource is in the head (ZIP central directory, trailers)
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
            val v = verdictOf(engine.discover(evidence))
            val noBytes = if (head == null || head.isEmpty()) "the first bytes could not be read; identified from headers only" else null
            Inspection(if (noBytes == null) v else v.withWarning(noBytes), null, headRead, fallback)
        } catch (e: Exception) {
            Inspection(null, "${e.javaClass.simpleName}: ${e.message ?: "discovery failed"}".take(300), headRead, fallback)
        } catch (e: LinkageError) {
            // A missing class or method on this Android version must not break the add sheet either.
            Inspection(null, "${e.javaClass.simpleName}: ${e.message ?: "discovery unavailable"}".take(300), headRead, fallback)
        }
        lastInspection = out
        return out
    }

    private fun Verdict.withWarning(w: String): Verdict {
        val all = listOfNotNull(warning, w).joinToString("; ")
        return copy(warning = all, identification = identification.copy(warning = all))
    }

    fun verdictOf(r: DiscoveryResult): Verdict {
        val id = r.identification
        val best = id.best
        val manifest = best != null && (best.formatId in ResourceIdentifier.MANIFESTS || best.category == "streaming-manifest")
        val d = r.download
        val block = when (d) {
            is EngineSelection.Refused -> "${d.status.label}: ${d.reason}"
            else -> null
        }
        val warnings = ArrayList<String>()
        if (block == null && !manifest) {
            when (d) {
                is EngineSelection.Selected -> if (d.adapterId != HTTP_ADAPTER) warnings += "needs ${d.adapterId}, not in this build: downloaded as a plain file"
                is EngineSelection.NotAvailable -> warnings += "no dedicated engine (${d.reason}): downloaded as a plain file"
                is EngineSelection.Refused -> Unit
            }
            if (best == null) warnings += "type not identified: downloaded as a plain file, without format validation"
        }
        val status = when {
            d is EngineSelection.Refused -> d.status.label
            manifest -> (d as? EngineSelection.Selected)?.status?.label ?: statusOf(d).label
            d is EngineSelection.Selected && d.adapterId == HTTP_ADAPTER -> d.status.label
            // Plain-file fallback: the bytes go through the HTTP engine, whose own status this is.
            else -> engine.adapters.get(HTTP_ADAPTER)?.status(com.powerfast.discovery.Capability.DOWNLOAD)?.label ?: SupportStatus.PARTIALLY_SUPPORTED.label
        }
        val html = id.conflicts.any { it.type == ConflictType.HTML_INSTEAD_OF_FILE }
        val conflicts = id.conflicts.map { "${it.type.name}: ${it.message}" }
        val warning = warnings.joinToString("; ").ifEmpty { null }
        val identification = Identification(
            typeName = best?.name,
            formatId = best?.formatId,
            category = best?.category,
            verdict = id.verdict.name,
            confidencePercent = ((best?.confidence ?: 0.0) * 100).toInt().coerceIn(0, 100),
            supportStatus = status,
            conflicts = conflicts,
            htmlInsteadOfFile = html,
            streamManifest = manifest,
            warning = warning,
            blockedReason = block,
        )
        return Verdict(
            result = r,
            blockReason = block,
            htmlInsteadOfFile = html,
            suggestedFileName = id.suggestedFileName,
            detectedType = best?.let { "${it.name} (${it.formatId})" },
            supportStatus = status,
            conflicts = conflicts,
            reportJson = r.report.toJson(indent = false),
            streamManifest = manifest,
            warning = warning,
            identification = identification,
        )
    }

    private fun statusOf(d: EngineSelection): SupportStatus = when (d) {
        is EngineSelection.Selected -> d.status
        is EngineSelection.Refused -> d.status
        is EngineSelection.NotAvailable -> d.status
    }

    /**
     * Why a blocked resource is not downloaded: PROTECTED for DRM / protection refusals (never circumvented),
     * UNSUPPORTED_RESOURCE for everything else that is refused (authorization, expired signature).
     */
    fun failureKind(v: Verdict): com.powerfast.model.FailureKind = failureKind(v.result.download)

    fun failureKind(d: EngineSelection): com.powerfast.model.FailureKind =
        if (statusOf(d) == SupportStatus.PROTECTED_NOT_DOWNLOADABLE) com.powerfast.model.FailureKind.PROTECTED
        else com.powerfast.model.FailureKind.UNSUPPORTED_RESOURCE

    /** Up to [len] body bytes from [from]; a server that ignores ranges sends 200 and is read from 0 only. Null = not usable. */
    private fun readRange(transport: Transport, url: String, from: Long, len: Long, onCall: (TransportCall) -> Unit): ByteArray? {
        val call = transport.newCall(TransportRequest(url = url, rangeStart = from, rangeEndInclusive = from + len - 1, segmentIndex = -1))
        onCall(call)
        return try {
            call.execute().use { r ->
                val ok = r.code == 206 || (r.code == 200 && from == 0L)
                if (!ok) return null
                readUpTo(r.body, len, call)
            }
        } catch (e: IOException) {
            null
        }
    }

    /** The first [len] bytes of a plain GET (no Range; identity encoding, as the file engine stores them). */
    private fun readPlain(transport: Transport, url: String, len: Long, onCall: (TransportCall) -> Unit): ByteArray? {
        val call = transport.newCall(TransportRequest(url = url, segmentIndex = -1, headers = mapOf("Accept-Encoding" to "identity")))
        onCall(call)
        return try {
            call.execute().use { r -> if (r.code in 200..299) readUpTo(r.body, len, call) else null }
        } catch (e: IOException) {
            null
        }
    }

    /** Reads at most [len] bytes; a connection cut part-way keeps what arrived. Never drains the rest. */
    private fun readUpTo(body: java.io.InputStream, len: Long, call: TransportCall): ByteArray {
        val out = ByteArrayOutputStream(minOf(len, 1L shl 17).toInt())
        val buf = ByteArray(8192)
        try {
            while (out.size() < len) {
                val n = body.read(buf, 0, minOf(buf.size.toLong(), len - out.size()).toInt())
                if (n < 0) break
                out.write(buf, 0, n)
            }
        } catch (e: IOException) {
            if (out.size() == 0) throw e
        } finally {
            call.cancel()
        }
        return out.toByteArray()
    }

    // ---- compact, durable record of an identification (event log; tab-separated, no secrets, no URL)

    fun encode(i: Identification): String = buildList<Pair<String, String>> {
        i.typeName?.let { add("type" to it) }
        i.formatId?.let { add("format" to it) }
        i.category?.let { add("category" to it) }
        add("verdict" to i.verdict)
        add("confidence" to i.confidencePercent.toString())
        i.supportStatus?.let { add("status" to it) }
        i.conflicts.forEach { add("conflict" to it) }
        if (i.htmlInsteadOfFile) add("html" to "1")
        if (i.streamManifest) add("stream" to "1")
        i.warning?.let { add("warning" to it) }
        i.blockedReason?.let { add("blocked" to it) }
    }.joinToString("\n") { (k, v) -> k + "\t" + v.replace('\n', ' ').replace('\t', ' ') }

    fun decode(s: String?): Identification? {
        if (s.isNullOrBlank()) return null
        val pairs = s.lines().mapNotNull { l -> l.indexOf('\t').takeIf { it > 0 }?.let { l.substring(0, it) to l.substring(it + 1) } }
        if (pairs.none { it.first == "verdict" }) return null
        fun one(k: String) = pairs.firstOrNull { it.first == k }?.second
        return Identification(
            typeName = one("type"),
            formatId = one("format"),
            category = one("category"),
            verdict = one("verdict") ?: Identification.UNKNOWN,
            confidencePercent = one("confidence")?.toIntOrNull() ?: 0,
            supportStatus = one("status"),
            conflicts = pairs.filter { it.first == "conflict" }.map { it.second },
            htmlInsteadOfFile = one("html") == "1",
            streamManifest = one("stream") == "1",
            warning = one("warning"),
            blockedReason = one("blocked"),
        )
    }
}
