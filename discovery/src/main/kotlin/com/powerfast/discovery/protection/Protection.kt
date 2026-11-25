package com.powerfast.discovery.protection

import com.powerfast.discovery.ProtectionClass
import com.powerfast.discovery.detect.ZipListing
import com.powerfast.discovery.http.HttpHeaders
import com.powerfast.discovery.registry.Registries
import com.powerfast.discovery.util.Bytes

enum class SignalSource {
    HLS_KEY, HLS_SESSION_KEY, DASH_CONTENT_PROTECTION, SMOOTH_PROTECTION_HEADER, HDS_DRM_HEADER,
    PSSH_BOX, TENC_BOX, SCHM_BOX, ENCRYPTED_SAMPLE_ENTRY, ZIP_FLAG, PDF_ENCRYPT, FORMAT, HTTP_STATUS,
}

/**
 * One observed encryption/DRM signal. Only metadata is kept: no key, no key URI, no license URL,
 * no PSSH payload (Directive §7.3: inspect signalling, never extract keys).
 */
data class EncryptionSignal(
    val source: SignalSource,
    /** HLS METHOD (NONE, AES-128, SAMPLE-AES, SAMPLE-AES-CTR, ...). */
    val method: String?,
    /** CENC protection scheme four-cc (cenc, cens, cbc1, cbcs). */
    val scheme: String?,
    /** DRM system ID (lower-case UUID) where signalled. */
    val systemId: String?,
    /** HLS KEYFORMAT or another DRM key-format string. */
    val keyFormat: String?,
    val keyUriPresent: Boolean,
    val licenseUrlPresent: Boolean,
    val detail: String,
)

data class DrmSystemRef(val id: String?, val name: String, val systemId: String?, val commercial: Boolean?)

/**
 * Directive §7.5 assessment. [primary] is the class that decides what may happen next; [classes]
 * lists every class the evidence supports. [verified] is false when the assessment rests on the
 * absence of signals in partial data rather than on positive evidence.
 */
data class ProtectionAssessment(
    val primary: ProtectionClass,
    val classes: Set<ProtectionClass>,
    val drmSystems: List<DrmSystemRef>,
    val schemes: Set<String>,
    val signals: List<EncryptionSignal>,
    val verified: Boolean,
    val notes: List<String>,
)

/** Finds CENC boxes in ISOBMFF bytes (pssh, tenc, schm, encv/enca) and /Encrypt in PDF bytes. Metadata only. */
object BinaryProtectionScanner {
    private val PSSH = "pssh".toByteArray(Charsets.US_ASCII)
    private val SCHM = "schm".toByteArray(Charsets.US_ASCII)
    private val TENC = "tenc".toByteArray(Charsets.US_ASCII)
    private val ENCV = "encv".toByteArray(Charsets.US_ASCII)
    private val ENCA = "enca".toByteArray(Charsets.US_ASCII)
    private val PDF_ENCRYPT = "/Encrypt".toByteArray(Charsets.US_ASCII)

    fun scanIsobmff(b: ByteArray): List<EncryptionSignal> {
        val out = ArrayList<EncryptionSignal>()
        var p = Bytes.indexOf(b, PSSH, 4)
        while (p >= 4) {
            val size = Bytes.u32be(b, p - 4)
            if (size != null && size >= 32 && p + 24 <= b.size) {
                val version = b[p + 4].toInt() and 0xFF
                val sys = uuid(b, p + 8)
                out += EncryptionSignal(SignalSource.PSSH_BOX, null, null, sys, null, false, false, "pssh box v$version at offset ${p - 4}, system $sys")
            }
            p = Bytes.indexOf(b, PSSH, p + 4)
        }
        p = Bytes.indexOf(b, SCHM, 4)
        while (p >= 4) {
            val scheme = Bytes.ascii(b, p + 8, 4)
            if (scheme != null && scheme.all { it.isLetterOrDigit() }) {
                out += EncryptionSignal(SignalSource.SCHM_BOX, null, scheme.lowercase(), null, null, false, false, "schm box scheme_type '$scheme'")
            }
            p = Bytes.indexOf(b, SCHM, p + 4)
        }
        val tenc = Bytes.indexOf(b, TENC, 4)
        if (tenc >= 4) out += EncryptionSignal(SignalSource.TENC_BOX, null, null, null, null, false, false, "tenc box (track encryption defaults) at offset ${tenc - 4}")
        val encv = Bytes.indexOf(b, ENCV, 4)
        val enca = Bytes.indexOf(b, ENCA, 4)
        if (encv >= 0 || enca >= 0) out += EncryptionSignal(SignalSource.ENCRYPTED_SAMPLE_ENTRY, null, null, null, null, false, false,
            "encrypted sample entry ${listOfNotNull(if (encv >= 0) "encv" else null, if (enca >= 0) "enca" else null).joinToString("+")}")
        return out
    }

    fun scanPdf(head: ByteArray, tail: ByteArray?): List<EncryptionSignal> {
        val hit = Bytes.indexOf(head, PDF_ENCRYPT) >= 0 || (tail != null && Bytes.indexOf(tail, PDF_ENCRYPT) >= 0)
        return if (hit) listOf(EncryptionSignal(SignalSource.PDF_ENCRYPT, null, null, null, null, false, false, "/Encrypt dictionary reference (password-protected PDF)")) else emptyList()
    }

    private fun uuid(b: ByteArray, at: Int): String? {
        if (at + 16 > b.size) return null
        val h = Bytes.hex(b, at, 16, "")
        return "${h.substring(0, 8)}-${h.substring(8, 12)}-${h.substring(12, 16)}-${h.substring(16, 20)}-${h.substring(20)}"
    }
}

class ProtectionAssessor(private val registries: Registries = Registries.default()) {

    fun assess(
        formatId: String?,
        signals: List<EncryptionSignal>,
        httpStatus: Int?,
        headers: HttpHeaders,
        zip: ZipListing?,
        entropy: Double?,
        inspectedBytes: Int,
        completeContent: Boolean,
    ): ProtectionAssessment {
        val classes = LinkedHashSet<ProtectionClass>()
        val notes = ArrayList<String>()
        val drm = LinkedHashMap<String, DrmSystemRef>()
        val schemes = LinkedHashSet<String>()
        val all = ArrayList(signals)

        // A 2xx answer delivered the resource: a stray WWW-Authenticate on it (some servers send one with every
        // response) is not a refusal (bug-discovery 0.3.0: such files were refused as "authorization required").
        val delivered = httpStatus != null && httpStatus in 200..299
        if (httpStatus == 401 || httpStatus == 407 || (!delivered && (headers.has("www-authenticate") || headers.has("proxy-authenticate")))) {
            classes += ProtectionClass.AUTHENTICATION_REQUIRED
            all += EncryptionSignal(SignalSource.HTTP_STATUS, null, null, null, null, false, false, "HTTP ${httpStatus ?: "?"} with an authentication challenge")
            notes += "access needs the user's own authorization; nothing is bypassed"
        } else if (httpStatus == 403) {
            classes += ProtectionClass.AUTHENTICATION_REQUIRED
            notes += "HTTP 403: access denied (authorization, expired signature, geo or policy restriction)"
        }

        for (s in signals) {
            s.scheme?.let { schemes += it }
            when (s.source) {
                SignalSource.HLS_KEY, SignalSource.HLS_SESSION_KEY -> {
                    val kf = s.keyFormat?.trim()
                    val sys = kf?.takeIf { !it.equals("identity", true) }?.let { registries.drmByKeyFormat(it) }
                    when {
                        s.method == "NONE" -> {}
                        sys != null -> { addDrm(drm, sys.id, sys.name, sys.systemId, sys.commercial); classes += if (sys.commercial) ProtectionClass.DRM_PROTECTED else ProtectionClass.REQUIRES_LICENSE }
                        kf != null && !kf.equals("identity", true) -> { classes += ProtectionClass.UNKNOWN_PROTECTION_MECHANISM; notes += "unrecognised HLS KEYFORMAT '$kf'" }
                        s.method == "AES-128" || s.method == "SAMPLE-AES" -> {
                            classes += ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS
                            schemes += s.method.lowercase()
                            notes += "${s.method} with the identity key format: the key is served by the playlist's key URI to the authorized session (not fetched or verified here)"
                        }
                        s.method == "SAMPLE-AES-CTR" -> { classes += ProtectionClass.UNKNOWN_PROTECTION_MECHANISM; notes += "SAMPLE-AES-CTR without a DRM KEYFORMAT" }
                        s.method == null -> classes += ProtectionClass.UNKNOWN_PROTECTION_MECHANISM
                        else -> { classes += ProtectionClass.UNSUPPORTED_ENCRYPTION; notes += "HLS METHOD '${s.method}' is not defined by RFC 8216" }
                    }
                }
                SignalSource.DASH_CONTENT_PROTECTION, SignalSource.PSSH_BOX, SignalSource.SMOOTH_PROTECTION_HEADER -> {
                    val id = s.systemId
                    if (id != null) {
                        val sys = registries.drmBySystemId(id)
                        if (sys != null) {
                            addDrm(drm, sys.id, sys.name, sys.systemId, sys.commercial)
                            classes += if (sys.commercial) ProtectionClass.DRM_PROTECTED else ProtectionClass.REQUIRES_LICENSE
                        } else {
                            addDrm(drm, null, "unregistered system", Registries.normalizeUuid(id), null)
                            classes += ProtectionClass.UNKNOWN_PROTECTION_MECHANISM
                            notes += "DRM system ID $id is not in the DRM registry"
                        }
                    } else if (s.source == SignalSource.DASH_CONTENT_PROTECTION && s.scheme == null) {
                        classes += ProtectionClass.UNKNOWN_PROTECTION_MECHANISM
                    }
                    if (s.licenseUrlPresent) classes += ProtectionClass.REQUIRES_LICENSE
                }
                SignalSource.HDS_DRM_HEADER -> {
                    val sys = registries.drmByKeyFormat("com.adobe.primetime")
                    if (sys != null) addDrm(drm, sys.id, sys.name, sys.systemId, sys.commercial)
                    classes += ProtectionClass.DRM_PROTECTED
                }
                SignalSource.SCHM_BOX, SignalSource.TENC_BOX, SignalSource.ENCRYPTED_SAMPLE_ENTRY -> {}
                SignalSource.ZIP_FLAG, SignalSource.PDF_ENCRYPT -> {
                    classes += ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS
                    notes += "password-protected content: usable only with the password the user holds"
                }
                SignalSource.FORMAT, SignalSource.HTTP_STATUS -> {}
            }
        }
        // CENC signalled without any DRM system: encryption is certain, the mechanism is not.
        val cenc = signals.any { it.source in setOf(SignalSource.SCHM_BOX, SignalSource.TENC_BOX, SignalSource.ENCRYPTED_SAMPLE_ENTRY) } ||
            signals.any { it.source == SignalSource.DASH_CONTENT_PROTECTION && it.scheme != null }
        if (cenc && drm.isEmpty()) {
            classes += ProtectionClass.UNKNOWN_PROTECTION_MECHANISM
            notes += "Common Encryption signalled without a DRM system ID in the inspected data"
        }
        if (zip != null && zip.anyEncrypted) {
            classes += ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS
            all += EncryptionSignal(SignalSource.ZIP_FLAG, null, if (zip.anyAes) "zip-aes" else "zip-traditional", null, null, false, false,
                "${zip.entries.count { it.encrypted }} encrypted ZIP entr${if (zip.entries.count { it.encrypted } == 1) "y" else "ies"}")
            schemes += if (zip.anyAes) "zip-aes" else "zip-traditional"
            notes += "password-protected archive: usable only with the password the user holds"
        }
        when (formatId) {
            "aax" -> { classes += ProtectionClass.DRM_PROTECTED; all += EncryptionSignal(SignalSource.FORMAT, null, null, null, null, false, false, "Audible AAX is DRM protected by design"); notes += "Audible DRM: detection only" }
            "luks" -> { classes += ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS; all += EncryptionSignal(SignalSource.FORMAT, null, "luks", null, null, false, false, "LUKS encrypted volume") }
        }

        var verified = true
        if (classes.isEmpty()) {
            if (formatId == null && entropy != null && entropy >= 7.5 && inspectedBytes >= 256) {
                classes += ProtectionClass.UNKNOWN_PROTECTION_MECHANISM
                notes += "unidentified high-entropy data (%.2f bits/byte): compressed or encrypted; cannot tell which".format(entropy)
                verified = false
            } else {
                classes += ProtectionClass.UNENCRYPTED
                if (!completeContent) {
                    verified = false
                    notes += "no encryption signalling in the inspected bytes; signalling later in the resource cannot be excluded"
                }
            }
        }
        val primary = PRIORITY.first { it in classes }
        return ProtectionAssessment(primary, classes, drm.values.toList(), schemes, all, verified, notes)
    }

    private fun addDrm(m: MutableMap<String, DrmSystemRef>, id: String?, name: String, sys: String?, commercial: Boolean?) {
        m.putIfAbsent(sys ?: name, DrmSystemRef(id, name, sys, commercial))
    }

    companion object {
        val PRIORITY = listOf(
            ProtectionClass.AUTHENTICATION_REQUIRED, ProtectionClass.DRM_PROTECTED, ProtectionClass.REQUIRES_LICENSE,
            ProtectionClass.UNSUPPORTED_ENCRYPTION, ProtectionClass.UNKNOWN_PROTECTION_MECHANISM,
            ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS, ProtectionClass.UNENCRYPTED,
        )
    }
}
