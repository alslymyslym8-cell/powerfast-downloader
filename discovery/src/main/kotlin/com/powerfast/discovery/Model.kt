package com.powerfast.discovery

import com.powerfast.discovery.http.ContentDisposition
import com.powerfast.discovery.http.MediaType
import com.powerfast.discovery.manifest.ManifestInfo
import com.powerfast.discovery.protection.ProtectionAssessment
import com.powerfast.discovery.registry.ProtocolEntry
import com.powerfast.discovery.url.UrlClassification

/**
 * Observable evidence about one resource (Directive §2.1, §13 steps 1–2). Everything is optional:
 * the identifier uses what it is given and says what it did not have.
 *
 * Collection guidance for callers (for example the :downloads probe): [headBytes] = the first
 * [DEFAULT_HEAD_BYTES] bytes of the body (more if available: ISO 9660/UDF need 36 KiB);
 * [tailBytes] = the last [DEFAULT_TAIL_BYTES] bytes when a Range request is cheap (ZIP central
 * directory, DMG/VHD/TGA/Parquet trailers); [headers] = the response headers as received.
 * Bytes must be the decoded entity (after Content-Encoding), as stored on disk.
 */
class ResourceEvidence(
    val url: String? = null,
    /** Redirect targets in order; the last element is the final URL. */
    val redirectChain: List<String> = emptyList(),
    val httpStatus: Int? = null,
    /** Negotiated protocol as reported by the transport (e.g. "h2", "http/1.1"). */
    val httpProtocol: String? = null,
    val headers: Map<String, List<String>> = emptyMap(),
    val headBytes: ByteArray? = null,
    val tailBytes: ByteArray? = null,
    /** Total resource size if known (Content-Length / Content-Range total / file size). */
    val totalSize: Long? = null,
    /** ZIP entry names if the caller already has them (e.g. from a full local file). */
    val zipEntries: List<String>? = null,
    /** Free-form origin of the evidence ("probe", "browser", "file", ...), reported back as is. */
    val source: String? = null,
) {
    val finalUrl: String? get() = redirectChain.lastOrNull() ?: url

    companion object {
        const val DEFAULT_HEAD_BYTES = 4096
        const val DEFAULT_TAIL_BYTES = 65_536 + 22

        fun headers(vararg pairs: Pair<String, String>): Map<String, List<String>> =
            pairs.groupBy({ it.first }, { it.second })
    }
}

/**
 * One reason that supports a candidate. [weight] is this evidence's own confidence. [verified] is
 * false for a match of an unverified (evidence class F) signature rule and for evidence derived
 * only from such a match.
 */
data class Evidence(val method: DetectionMethod, val detail: String, val weight: Double, val verified: Boolean = true)

data class Candidate(
    val formatId: String,
    val name: String,
    val category: String,
    /** Combined confidence 0..1 from all evidence (noisy-OR), capped at 0.99. */
    val confidence: Double,
    /** True if at least one piece of evidence came from the content itself. */
    val contentVerified: Boolean,
    val evidence: List<Evidence>,
    /**
     * True when everything that supports this candidate comes from unverified (evidence class F)
     * signature rules. Its [confidence] is then capped below the Identified threshold: such a
     * candidate can be Probable, never Identified, until an independent signal corroborates it.
     */
    val weakEvidenceOnly: Boolean = false,
)

enum class ConflictType {
    /** URL extension says one thing, content another. */
    EXTENSION_MISMATCH,
    CONTENT_DISPOSITION_MISMATCH,
    /** Content-Type says one thing, content another. */
    MIME_MISMATCH,
    /** An HTML (or other page) body where a file was expected: login page, captive portal, error page. */
    HTML_INSTEAD_OF_FILE,
    /** Declared metadata disagree among themselves and no content decides. */
    DECLARED_METADATA_DISAGREE,
    /** Declared format has a content signature, but the inspected bytes do not show it. */
    CONTENT_DOES_NOT_CONFIRM_DECLARED,
    /** The server answered with an error status; the body is not the resource. */
    ERROR_STATUS,
    /** The manifest is internally inconsistent. */
    MANIFEST_INCONSISTENT,
}

data class Conflict(val type: ConflictType, val message: String, val declared: String?, val observed: String?)

enum class Verdict {
    /** Content-verified with confidence >= 0.8, and not resting on unverified signature rules alone. */
    IDENTIFIED,
    /** Plausible but not content-verified, or content evidence of modest strength. */
    PROBABLE,
    /** Inconclusive (Directive §2.2 step 8). [ResourceIdentification.best] is null. */
    UNKNOWN,
}

/** Declared (non-content) metadata as parsed from URL and headers. */
data class DeclaredMetadata(
    val urlExtension: String?,
    val contentType: MediaType?,
    val contentDisposition: ContentDisposition?,
    val contentDispositionExtension: String?,
    val contentEncoding: String?,
    val contentLength: Long?,
)

data class ResourceIdentification(
    val verdict: Verdict,
    /** Best candidate, or null when [verdict] is UNKNOWN. */
    val best: Candidate?,
    /** All candidates, best first. Kept even when UNKNOWN so the evidence is preserved. */
    val candidates: List<Candidate>,
    val conflicts: List<Conflict>,
    val declared: DeclaredMetadata,
    val url: UrlClassification?,
    val protocol: ProtocolEntry?,
    val manifest: ManifestInfo?,
    val protection: ProtectionAssessment,
    /** Storage-safe file name suggestion (Content-Disposition, else URL), with a corrected extension when content disagrees. */
    val suggestedFileName: String?,
    val headBytesInspected: Int,
    val tailBytesInspected: Int,
    /** Signature rules that could not be evaluated with the supplied bytes but did not fail either. */
    val needsMoreBytes: List<String>,
    val notes: List<String>,
) {
    val formatId: String get() = best?.formatId ?: "unknown"
    val confidence: Double get() = best?.confidence ?: 0.0
}
