package com.powerfast.discovery.report

import com.powerfast.discovery.ResourceEvidence
import com.powerfast.discovery.ResourceIdentification
import com.powerfast.discovery.Verdict
import com.powerfast.discovery.adapter.AdapterCategory
import com.powerfast.discovery.adapter.CapabilityAssessment
import com.powerfast.discovery.detect.TextSniffer
import com.powerfast.discovery.detect.ZipInspector
import com.powerfast.discovery.registry.Registries
import com.powerfast.discovery.util.Bytes
import com.powerfast.discovery.util.Json
import com.powerfast.discovery.util.Redactor
import java.time.Instant

/** A guess about the structure of unidentified bytes, with the observation behind it. */
data class ContainerGuess(val structure: String, val detail: String)

/**
 * Structured diagnostic report for a resource, built for unknown resources (Directive §2.2 steps
 * 2–10, §18 steps 1–10) but valid for any identification. Everything that could identify the user
 * or a session (cookies, authorization, tokens, signatures, secrets in byte strings) is redacted.
 * Serialise with [toJson]; [REPORT_VERSION] versions the layout.
 */
class DiagnosticReport private constructor(val content: Map<String, Any?>) {

    fun toJson(indent: Boolean = true): String = Json.write(content, indent)

    companion object {
        const val REPORT_VERSION = 1
        const val HEX_BYTES = 64

        fun build(
            evidence: ResourceEvidence,
            id: ResourceIdentification,
            capabilities: List<CapabilityAssessment> = emptyList(),
            registries: Registries = Registries.default(),
            now: Instant = Instant.now(),
        ): DiagnosticReport {
            val head = evidence.headBytes ?: ByteArray(0)
            val m = LinkedHashMap<String, Any?>()
            m["reportVersion"] = REPORT_VERSION
            m["generatedAt"] = now.toString()
            m["engine"] = mapOf("module" to "discovery", "registries" to registries.info.mapValues { "v${it.value.version} (${it.value.updated})" })
            m["source"] = evidence.source
            m["verdict"] = id.verdict.name
            m["format"] = id.formatId
            m["confidence"] = round(id.confidence)
            m["candidates"] = id.candidates.take(8).map { c ->
                mapOf(
                    "format" to c.formatId, "name" to c.name, "category" to c.category, "confidence" to round(c.confidence),
                    "contentVerified" to c.contentVerified, "weakEvidenceOnly" to c.weakEvidenceOnly,
                    "evidence" to c.evidence.take(6).map { mapOf("method" to it.method.name, "detail" to Redactor.freeText(it.detail), "weight" to round(it.weight), "verified" to it.verified) },
                )
            }
            m["conflicts"] = id.conflicts.map { mapOf("type" to it.type.name, "message" to Redactor.freeText(it.message)) }
            m["observable"] = linkedMapOf(
                "url" to evidence.url?.let { Redactor.url(it) },
                "finalUrl" to id.url?.redactedUrl,
                "scheme" to id.url?.scheme,
                "host" to id.url?.host,
                "redirectCount" to (id.url?.redirectCount ?: 0),
                "redirectChain" to evidence.redirectChain.map { Redactor.url(it) },
                "httpStatus" to evidence.httpStatus,
                "httpProtocol" to evidence.httpProtocol,
                "declaredExtension" to id.declared.urlExtension,
                "contentType" to id.declared.contentType?.essence,
                "contentDispositionFileName" to id.declared.contentDisposition?.safeFileName,
                "contentEncoding" to id.declared.contentEncoding,
                "totalSize" to evidence.totalSize,
                "headBytesInspected" to id.headBytesInspected,
                "tailBytesInspected" to id.tailBytesInspected,
                "zipEntriesSample" to (evidence.zipEntries ?: ZipInspector.inspect(head, evidence.tailBytes)?.names)?.take(20)?.map { Redactor.freeText(it) },
            )
            m["headers"] = Redactor.headers(evidence.headers).mapValues { if (it.value.size == 1) it.value[0] else it.value }
            val decoded = if (head.isNotEmpty()) TextSniffer.decode(head) else null
            m["bytes"] = if (head.isEmpty()) null else linkedMapOf(
                "hexFirstBytes" to Bytes.hex(head, 0, HEX_BYTES),
                "hexLastBytes" to evidence.tailBytes?.let { t -> Bytes.hex(t, maxOf(0, t.size - 32), 32) },
                "entropyBitsPerByte" to round(Bytes.entropy(head)),
                "printableRatio" to round(Bytes.printableRatio(head)),
                "nullRatio" to round(Bytes.nullRatio(head)),
                "looksLikeText" to (decoded != null),
                "textEncoding" to decoded?.encoding,
                "asciiStrings" to Bytes.asciiStrings(head).map { Redactor.freeText(it) },
            )
            m["containerGuesses"] = containerGuesses(head, evidence.totalSize).map { mapOf("structure" to it.structure, "detail" to it.detail) }
            m["transport"] = id.url?.let { u ->
                linkedMapOf(
                    "protocol" to u.protocol?.id, "protocolCategory" to u.protocol?.category, "kinds" to u.kinds.map { it.name },
                    "cdn" to u.cdn, "signedBy" to u.signed?.provider, "signedExpiresAt" to u.signed?.expiresAt?.toString(),
                    "signedExpired" to u.signed?.expired, "manifestHint" to u.manifestHint,
                    "resemblesKnownProtocol" to (u.protocol?.name ?: "no (scheme ${u.scheme} not registered)"),
                )
            }
            m["manifest"] = id.manifest?.let { mf ->
                linkedMapOf("manifestId" to mf.manifestId, "kind" to mf.kind.name, "live" to mf.live, "lowLatency" to mf.lowLatency,
                    "variants" to mf.variantCount, "renditions" to mf.renditionCount, "segments" to mf.segmentCount, "truncated" to mf.truncated, "issues" to mf.issues)
            }
            m["protection"] = linkedMapOf(
                "class" to id.protection.primary.label,
                "classes" to id.protection.classes.map { it.label },
                "drmSystems" to id.protection.drmSystems.map { mapOf("name" to it.name, "systemId" to it.systemId) },
                "schemes" to id.protection.schemes.toList(),
                "signals" to id.protection.signals.map { it.detail },
                "verified" to id.protection.verified,
                "notes" to id.protection.notes,
            )
            m["capabilities"] = capabilities.associate { it.capability.name to mapOf("status" to it.status.label, "adapter" to it.adapterId, "reason" to it.reason) }
            m["rulesNeedingMoreBytes"] = id.needsMoreBytes
            m["dependenciesNeeded"] = dependenciesNeeded(id)
            m["suggestedAdapterCategory"] = suggestedCategory(id, head).name
            m["notes"] = id.notes.map { Redactor.freeText(it) }
            m["nextSteps"] = nextSteps(id, evidence)
            return DiagnosticReport(m)
        }

        private fun round(d: Double): Double = Math.round(d * 1000.0) / 1000.0

        /** Heuristic structure guesses for bytes no rule identified (Directive §18 step 4). */
        fun containerGuesses(b: ByteArray, totalSize: Long?): List<ContainerGuess> {
            val out = ArrayList<ContainerGuess>()
            if (b.isEmpty()) return out
            fun fourcc(at: Int): String? = Bytes.ascii(b, at, 4)?.takeIf { s -> s.all { it in ' '..'~' } && s.any { it.isLetter() } }
            val size0 = Bytes.u32be(b, 0)
            val cc4 = fourcc(4)
            if (size0 != null && cc4 != null && size0 >= 8 && (totalSize == null || size0 <= totalSize)) {
                out += ContainerGuess("ISOBMFF/QuickTime-like box", "big-endian size $size0 followed by four-cc '$cc4' at offset 4")
            }
            val cc0 = fourcc(0); val cc8 = fourcc(8); val le = Bytes.u32le(b, 4)
            if (cc0 != null && cc8 != null && le != null && le > 4 && (totalSize == null || le <= totalSize)) {
                out += ContainerGuess("RIFF/IFF-like chunk", "four-cc '$cc0', little-endian size $le, form type '$cc8'")
            }
            for (period in listOf(188, 192, 204)) {
                val first = if (period == 192) 4 else 0
                if (b.size > first + 2 * period && (0..2).all { k -> b.getOrNull(first + k * period)?.toInt() == 0x47 }) {
                    out += ContainerGuess("MPEG transport stream-like", "0x47 sync byte every $period bytes")
                }
            }
            val zipAt = Bytes.indexOf(b, byteArrayOf(0x50, 0x4B, 0x03, 0x04), 1)
            if (zipAt > 0) out += ContainerGuess("embedded ZIP", "ZIP local file header at offset $zipAt (self-extracting archive or polyglot)")
            for ((sig, name) in EMBEDDED) {
                val at = Bytes.indexOf(b, sig, 1)
                if (at > 0) out += ContainerGuess("embedded $name", "$name signature at offset $at")
            }
            val leadingZeros = b.indexOfFirst { it.toInt() != 0 }.let { if (it < 0) b.size else it }
            if (leadingZeros >= 512) {
                out += ContainerGuess("zero-filled header", "$leadingZeros leading zero bytes: ISO 9660/UDF system area, disk image, sparse or preallocated file (supply >= 36 KiB of head bytes)")
            }
            val ent = Bytes.entropy(b)
            if (b.size >= 256 && ent >= 7.5) out += ContainerGuess("compressed or encrypted payload", "entropy %.2f bits/byte with no recognised header".format(ent))
            else if (b.size >= 256 && ent < 1.0) out += ContainerGuess("highly repetitive data", "entropy %.2f bits/byte".format(ent))
            val text = TextSniffer.decode(b)
            if (text != null) {
                val t = text.text.trimStart()
                when {
                    Regex("(?m)^[A-Za-z0-9_.-]+\\s*[=:]\\s*\\S").findAll(t).count() >= 3 -> out += ContainerGuess("key/value text", "several 'name = value' lines (configuration-like)")
                    t.startsWith("<") -> out += ContainerGuess("markup", "text starting with '<'")
                    else -> out += ContainerGuess("text", "decodes as ${text.encoding}")
                }
            }
            val tlv = Bytes.u8(b, 0)
            if (tlv == 0x30 && (Bytes.u8(b, 1) ?: 0) in 0x80..0x84) out += ContainerGuess("ASN.1 DER-like", "SEQUENCE tag 0x30 with long-form length (certificate, key or signed data)")
            return out
        }

        private val EMBEDDED = listOf(
            byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A) to "PNG",
            byteArrayOf(0x25, 0x50, 0x44, 0x46, 0x2D) to "PDF",
            byteArrayOf(0x4F, 0x67, 0x67, 0x53) to "Ogg page",
            byteArrayOf(0x1A, 0x45, 0xDF.toByte(), 0xA3.toByte()) to "EBML (Matroska/WebM)",
            byteArrayOf(0x66, 0x74, 0x79, 0x70) to "ISOBMFF ftyp",
        )

        private fun dependenciesNeeded(id: ResourceIdentification): List<String> {
            val out = ArrayList<String>()
            val p = id.protocol
            if (p != null && p.downloadSupport.isWorking.not()) out += "protocol ${p.id}: ${p.androidCompatibility}"
            if (id.manifest != null) out += "streaming engine (R1b) to acquire segments"
            if (id.protection.drmSystems.isNotEmpty()) out += "none legitimate in this app: DRM systems are detection only (Directive §7.3)"
            if (id.best?.category in setOf("archive") && id.protection.classes.any { it.name.startsWith("ENCRYPTED") }) out += "the archive password from the user"
            return out
        }

        private fun suggestedCategory(id: ResourceIdentification, head: ByteArray): AdapterCategory {
            val p = id.protocol
            return when {
                p?.isRealTime == true -> AdapterCategory.STREAMING_ENGINE
                id.url?.scheme != null && p == null -> AdapterCategory.PROTOCOL_CLIENT
                p != null && !p.downloadSupport.isWorking && p.category != "web" -> AdapterCategory.PROTOCOL_CLIENT
                id.manifest != null || id.url?.manifestHint != null -> AdapterCategory.STREAMING_ENGINE
                id.protection.drmSystems.isNotEmpty() -> AdapterCategory.DRM_RESEARCH
                id.best?.formatId == "html" -> AdapterCategory.EXTRACTOR
                id.verdict == Verdict.UNKNOWN && head.isNotEmpty() -> AdapterCategory.FORMAT_DETECTOR
                else -> AdapterCategory.FORMAT_DETECTOR
            }
        }

        private fun nextSteps(id: ResourceIdentification, e: ResourceEvidence): List<String> {
            val out = ArrayList<String>()
            if (e.headBytes == null) out += "inspect the first ${ResourceEvidence.DEFAULT_HEAD_BYTES} bytes of the body"
            if (id.needsMoreBytes.isNotEmpty()) out += "supply more head bytes or the tail bytes: ${id.needsMoreBytes.size} rule(s) could not be evaluated"
            if (e.tailBytes == null && id.candidates.any { it.formatId == "zip" }) out += "supply tail bytes to read the ZIP central directory"
            if (id.verdict == Verdict.UNKNOWN) out += "keep this report for adapter research (Directive §18 step 10); do not discard the resource"
            if (id.conflicts.any { it.type.name == "HTML_INSTEAD_OF_FILE" }) out += "open the page in the browser with the user's own session; the link is not the file itself"
            if (id.url?.signed?.expired == true) out += "obtain a fresh signed URL from the authorized source"
            return out
        }
    }
}
