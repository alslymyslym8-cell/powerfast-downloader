package com.powerfast.discovery.registry

import com.powerfast.discovery.Capability
import com.powerfast.discovery.ProtectionClass
import com.powerfast.discovery.SupportStatus

/** A file format (Directive §21 fields that apply to formats). */
data class FormatEntry(
    val id: String,
    val name: String,
    val category: String,
    val subcategory: String,
    val family: String,
    val parent: String?,
    val extensions: List<String>,
    val mimeTypes: List<String>,
    val specification: String,
    val detectionMethods: List<String>,
    val requiredDependencies: String,
    val androidCompatibility: String,
    val authentication: String,
    val encryption: String,
    val supportStatus: SupportStatus,
    val capabilities: Map<Capability, SupportStatus>,
    val testStatus: String,
    val testEvidence: List<String>,
    val knownLimitations: String,
    val documentation: String,
    val priority: String,
    val lastVerified: String,
    /**
     * What backs the detection status (D-107 (2), review D105 H-1): `signature` (a verified rule),
     * `structural`, `text-sniff`, `extension:tika`, `extension:mime-db`. Empty when nothing sourced
     * backs it; the detection status is then Unsupported and [evidenceClass] is `F`.
     */
    val detectionBasis: List<String> = emptyList(),
    val evidenceClass: String = "F",
) {
    /** True when the format can be recognised from its content, not only from declared metadata. */
    val contentDetectable: Boolean get() = detectionMethods.any { it in CONTENT_METHODS }

    companion object {
        val CONTENT_METHODS = setOf("magic-bytes", "structural", "text-sniff")
    }
}

/** One byte-pattern clause of a [SignatureRule]. */
class SignatureClause(
    /** Start offset; for [fromEnd] clauses the distance from the end of the resource. */
    val offset: Int,
    /** Last allowed start offset for a search window; equals [offset] for a fixed clause. */
    val searchEnd: Int,
    val fromEnd: Boolean,
    val pattern: ByteArray,
    /** True where the pattern byte is a `??` wildcard. */
    val wildcard: BooleanArray,
    /** Optional AND mask applied to the input byte before comparison. */
    val mask: ByteArray?,
) {
    val isSearch: Boolean get() = searchEnd > offset
    val significantBytes: Int get() = wildcard.count { !it }

    /** Head bytes needed to evaluate this clause (0 for tail clauses). */
    val headBytesNeeded: Int get() = if (fromEnd) 0 else searchEnd + pattern.size

    fun matchesAt(data: ByteArray, at: Int): Boolean {
        if (at < 0 || at + pattern.size > data.size) return false
        for (i in pattern.indices) {
            if (wildcard[i]) continue
            var b = data[at + i].toInt() and 0xFF
            if (mask != null) b = b and (mask[i].toInt() and 0xFF)
            if (b != (pattern[i].toInt() and 0xFF)) return false
        }
        return true
    }

    /** Number of leading pattern bytes that match at [at] before the data ends (for truncated input). */
    fun prefixMatchLength(data: ByteArray, at: Int): Int {
        var n = 0
        while (n < pattern.size && at + n < data.size) {
            if (!wildcard[n]) {
                var b = data[at + n].toInt() and 0xFF
                if (mask != null) b = b and (mask[n].toInt() and 0xFF)
                if (b != (pattern[n].toInt() and 0xFF)) return -1
            }
            n++
        }
        return n
    }
}

/**
 * A magic-byte rule: every clause must match.
 *
 * Every rule records where its bytes come from (review D105 H-1). [evidenceClass] is `A` (primary
 * specification or official registry read verbatim), `C` (Apache Tika, libmagic or the format owner's
 * code read verbatim) or `F` (no primary source found). A class F rule is **unverified**: the
 * identifier treats it as weak evidence that can make a format Probable but never Identified,
 * unless an independent signal corroborates it.
 */
class SignatureRule(
    val id: String,
    val formatId: String,
    val clauses: List<SignatureClause>,
    val confidence: Double,
    val note: String,
    /** The clause text exactly as written in signatures.csv. */
    val source: String,
    /** False for a class F rule (no primary source). */
    val verified: Boolean = true,
    val evidenceClass: String = "C",
    /** Where the rule's bytes were read (keys are explained in tools/registry-gen/sig_sources.py). */
    val sourceReference: String = "",
) {
    /**
     * The weight this rule contributes as evidence: its [confidence] when verified, otherwise capped at
     * [UNVERIFIED_MAX_WEIGHT], which is below the Identified threshold.
     */
    val weight: Double get() = if (verified) confidence else minOf(confidence, UNVERIFIED_MAX_WEIGHT)

    /** True when this rule alone could support an Identified verdict. Never true for a class F rule. */
    val isStrong: Boolean get() = verified && confidence >= STRONG_CONFIDENCE

    val specificity: Int get() = clauses.sumOf { it.significantBytes }
    val needsTail: Boolean get() = clauses.any { it.fromEnd }
    val headBytesNeeded: Int get() = clauses.maxOf { it.headBytesNeeded }

    companion object {
        /** Highest evidence weight of an unverified (class F) rule. */
        const val UNVERIFIED_MAX_WEIGHT = 0.70
        /** Confidence from which a verdict is Identified (see ResourceIdentifier). */
        const val STRONG_CONFIDENCE = 0.80
        val EVIDENCE_CLASSES = setOf("A", "C", "F")

        /** Parses `OFFSET:HEX[/MASK] & ...`; OFFSET = n | a-b | -n. */
        fun parse(
            id: String, formatId: String, text: String, confidence: Double, note: String,
            verified: Boolean = true, evidenceClass: String = "C", sourceReference: String = "",
        ): SignatureRule {
            val clauses = text.split('&').map { it.trim() }.filter { it.isNotEmpty() }.map { parseClause(id, it) }
            if (clauses.isEmpty()) throw RegistryFormatException("signature $id: no clauses")
            if (confidence <= 0.0 || confidence >= 1.0) throw RegistryFormatException("signature $id: confidence must be in (0,1)")
            if (evidenceClass !in EVIDENCE_CLASSES) throw RegistryFormatException("signature $id: evidence_class must be one of A, C, F")
            if (verified == (evidenceClass == "F")) throw RegistryFormatException("signature $id: verified must be false for class F and true otherwise")
            return SignatureRule(id, formatId, clauses, confidence, note, text, verified, evidenceClass, sourceReference)
        }

        private fun parseClause(id: String, c: String): SignatureClause {
            val off = c.substringBefore(':').trim()
            val rest = c.substringAfter(':', "").trim()
            if (rest.isEmpty()) throw RegistryFormatException("signature $id: clause '$c' lacks ':HEX'")
            val hex = rest.substringBefore('/')
            val maskHex = rest.substringAfter('/', "").ifEmpty { null }
            if (hex.length % 2 != 0) throw RegistryFormatException("signature $id: odd hex length in '$c'")
            val n = hex.length / 2
            val pattern = ByteArray(n)
            val wild = BooleanArray(n)
            for (i in 0 until n) {
                val pair = hex.substring(2 * i, 2 * i + 2)
                if (pair == "??") {
                    wild[i] = true
                } else {
                    pattern[i] = (pair.toIntOrNull(16) ?: throw RegistryFormatException("signature $id: bad hex '$pair'")).toByte()
                }
            }
            val mask = maskHex?.let { m ->
                if (m.length != hex.length) throw RegistryFormatException("signature $id: mask length differs from pattern in '$c'")
                ByteArray(n) { i -> m.substring(2 * i, 2 * i + 2).toInt(16).toByte() }
            }
            if (mask != null) {
                for (i in 0 until n) {
                    if (!wild[i] && (pattern[i].toInt() and mask[i].toInt().inv() and 0xFF) != 0) {
                        throw RegistryFormatException("signature $id: pattern has bits outside its mask in '$c'")
                    }
                }
            }
            return when {
                off.startsWith("-") -> {
                    val d = off.removePrefix("-").toIntOrNull() ?: throw RegistryFormatException("signature $id: bad offset '$off'")
                    if (d < n) throw RegistryFormatException("signature $id: tail offset -$d shorter than its pattern")
                    SignatureClause(d, d, true, pattern, wild, mask)
                }
                off.contains('-') -> {
                    val a = off.substringBefore('-').toIntOrNull()
                    val b = off.substringAfter('-').toIntOrNull()
                    if (a == null || b == null || b < a) throw RegistryFormatException("signature $id: bad window '$off'")
                    SignatureClause(a, b, false, pattern, wild, mask)
                }
                else -> {
                    val a = off.toIntOrNull() ?: throw RegistryFormatException("signature $id: bad offset '$off'")
                    SignatureClause(a, a, false, pattern, wild, mask)
                }
            }
        }
    }
}

data class ProtocolEntry(
    val id: String,
    val name: String,
    val schemes: List<String>,
    val category: String,
    val defaultPort: String,
    val specification: String,
    val detectionSupport: SupportStatus,
    val downloadSupport: SupportStatus,
    val resumeSupport: SupportStatus,
    val adapterId: String?,
    val androidCompatibility: String,
    val authentication: String,
    val knownLimitations: String,
    val supportStatus: SupportStatus,
    val lastVerified: String,
) {
    val isRealTime: Boolean get() = category == "streaming-realtime"
}

data class ManifestEntry(
    val id: String,
    val formatId: String,
    val technology: String,
    val signalling: String,
    val liveVodDetection: String,
    val analysisSupport: SupportStatus,
    val testEvidence: String,
    val knownLimitations: String,
)

data class ContainerEntry(
    val id: String,
    val formatIds: List<String>,
    val name: String,
    val videoCodecs: List<String>,
    val audioCodecs: List<String>,
    val fragmented: String,
    val delivery: String,
)

data class DrmSystemEntry(
    val id: String,
    val name: String,
    /** Lower-case UUID with dashes. */
    val systemId: String,
    val hlsKeyFormats: List<String>,
    val commercial: Boolean,
    val drmClass: ProtectionClass,
    val verifiedAgainst: String,
    val verificationDate: String,
    val detectionSupport: SupportStatus,
    val supportStatus: SupportStatus,
    val notes: String,
)

data class EncryptionSchemeEntry(
    val id: String,
    val name: String,
    val signalling: String,
    val specification: String,
    val cipher: String,
    val defaultClass: ProtectionClass,
    val detectionSupport: SupportStatus,
    val decryptionSupport: SupportStatus,
    val notes: String,
)

data class MimeEntry(val mimeType: String, val formatIds: List<String>, val generic: Boolean)

/**
 * All registries of this module (Directive §12.1 subset owned by the discovery core), loaded from
 * versioned CSV files under `com/powerfast/discovery/registry/`. Immutable once loaded.
 */
class Registries(
    val formats: Map<String, FormatEntry>,
    val signatures: List<SignatureRule>,
    val extensions: Map<String, List<String>>,
    val mimeTypes: Map<String, MimeEntry>,
    val protocols: List<ProtocolEntry>,
    val manifests: List<ManifestEntry>,
    val containers: List<ContainerEntry>,
    val drmSystems: List<DrmSystemEntry>,
    val encryptionSchemes: List<EncryptionSchemeEntry>,
    val info: Map<String, RegistryInfo>,
    /** Where each extension mapping was read: `tika`, `mime-db`, `tika+mime-db` or `none` (model knowledge). */
    val extensionSources: Map<String, String> = emptyMap(),
) {
    private val protocolByScheme: Map<String, ProtocolEntry> =
        protocols.flatMap { p -> p.schemes.map { it to p } }.toMap()
    private val drmById: Map<String, DrmSystemEntry> = drmSystems.associateBy { it.systemId }
    private val drmByKeyFormat: Map<String, DrmSystemEntry> =
        drmSystems.flatMap { d -> d.hlsKeyFormats.map { it.lowercase() to d } }.toMap()

    fun format(id: String): FormatEntry? = formats[id]
    fun requireFormat(id: String): FormatEntry = formats[id] ?: throw IllegalArgumentException("Unknown format id '$id'")
    fun formatsForExtension(ext: String): List<String> = extensions[ext.lowercase().removePrefix(".")] ?: emptyList()
    fun mime(mime: String): MimeEntry? = mimeTypes[mime.lowercase().trim()]
    fun protocolForScheme(scheme: String): ProtocolEntry? = protocolByScheme[scheme.lowercase()]
    fun protocol(id: String): ProtocolEntry? = protocols.firstOrNull { it.id == id }
    fun drmBySystemId(uuid: String): DrmSystemEntry? = drmById[normalizeUuid(uuid)]
    fun drmByKeyFormat(keyFormat: String): DrmSystemEntry? {
        val k = keyFormat.trim().lowercase()
        return drmByKeyFormat[k] ?: if (k.startsWith("urn:uuid:")) drmBySystemId(k.removePrefix("urn:uuid:")) else null
    }
    fun manifestEntry(id: String): ManifestEntry? = manifests.firstOrNull { it.id == id }
    fun encryptionScheme(id: String): EncryptionSchemeEntry? = encryptionSchemes.firstOrNull { it.id == id }

    /** Ancestors of [id] via the parent column, nearest first (cycle-safe). */
    fun ancestors(id: String): List<String> {
        val out = ArrayList<String>()
        var cur = formats[id]?.parent
        while (cur != null && cur !in out && cur != id) {
            out += cur
            cur = formats[cur]?.parent
        }
        return out
    }

    fun depth(id: String): Int = ancestors(id).size

    /** True if [a] and [b] are the same format or one descends from the other. */
    fun related(a: String, b: String): Boolean = a == b || b in ancestors(a) || a in ancestors(b)

    /**
     * True when a declared format [declared] agrees with a content-identified format [actual]:
     * same id, ancestor/descendant, or same family for families where members are interchangeable
     * readings of the same bytes (for example ISOBMFF brands). Broad families (text, xml, zip, ...)
     * never count, so a `.docx` that is really an APK is a conflict.
     */
    fun compatible(declared: String, actual: String): Boolean {
        if (related(declared, actual)) return true
        val fa = formats[declared]?.family ?: return false
        val fb = formats[actual]?.family ?: return false
        return fa == fb && fa !in BROAD_FAMILIES
    }

    companion object {
        const val RESOURCE_DIR = "/com/powerfast/discovery/registry/"
        val NAMES = listOf("formats", "signatures", "extensions", "mime_types", "protocols", "manifests", "containers", "drm_systems", "encryption_schemes")
        val BROAD_FAMILIES = setOf("text", "xml", "zip", "cfb", "tiff", "riff", "iff", "unknown", "pe", "sqlite", "palmdb", "pak", "img", "dat")

        @Volatile private var cached: Registries? = null

        /** The registries shipped with this module (loaded once, then shared; immutable). */
        fun default(): Registries = cached ?: synchronized(this) {
            cached ?: load { name ->
                Registries::class.java.getResourceAsStream("$RESOURCE_DIR$name.csv")?.use { String(it.readBytes(), Charsets.UTF_8) }
            }.also { cached = it }
        }

        fun normalizeUuid(s: String): String {
            val hex = s.trim().lowercase().removePrefix("urn:uuid:").replace("-", "").replace("{", "").replace("}", "")
            if (hex.length != 32 || hex.any { it !in "0123456789abcdef" }) return s.trim().lowercase()
            return "${hex.substring(0, 8)}-${hex.substring(8, 12)}-${hex.substring(12, 16)}-${hex.substring(16, 20)}-${hex.substring(20)}"
        }

        private fun list(v: String?): List<String> = v?.split('|')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        private fun status(table: String, row: Map<String, String>, col: String): SupportStatus = try {
            SupportStatus.fromLabel(row[col] ?: "")
        } catch (e: IllegalArgumentException) {
            throw RegistryFormatException("$table row '${row["id"]}': column $col: ${e.message}")
        }

        /** Loads all registries through [read] (file name without extension -> text, or null if missing). */
        fun load(read: (String) -> String?): Registries {
            val tables = NAMES.associateWith { n -> Csv.parse(n, read(n) ?: throw RegistryFormatException("registry file '$n.csv' not found")) }
            val f = tables.getValue("formats")
            for (col in listOf("detection_basis", "evidence_class")) {
                if (col !in f.header) throw RegistryFormatException("formats: column '$col' is missing (schema 2)")
            }
            val formats = LinkedHashMap<String, FormatEntry>()
            for (r in f.rows) {
                val id = r.getValue("id")
                if (formats.containsKey(id)) throw RegistryFormatException("formats: duplicate id '$id'")
                val caps = mapOf(
                    Capability.DETECT to status("formats", r, "detection_support"),
                    Capability.ANALYSE to status("formats", r, "analysis_support"),
                    Capability.DOWNLOAD to status("formats", r, "download_support"),
                    Capability.RESUME to status("formats", r, "resume_support"),
                    Capability.PROCESS to status("formats", r, "processing_support"),
                    Capability.VALIDATE to status("formats", r, "validation_support"),
                    // Playback and export are not format-registry capabilities yet: no implementation exists.
                    Capability.PLAY to SupportStatus.UNSUPPORTED,
                    Capability.EXPORT to SupportStatus.UNSUPPORTED,
                )
                formats[id] = FormatEntry(
                    id = id, name = r.getValue("name"), category = r.getValue("category"), subcategory = r.getValue("subcategory"),
                    family = r.getValue("family"), parent = r.getValue("parent").ifEmpty { null },
                    extensions = list(r["extensions"]).map { it.lowercase() }, mimeTypes = list(r["mime_types"]).map { it.lowercase() },
                    specification = r.getValue("specification"), detectionMethods = list(r["detection_methods"]),
                    requiredDependencies = r.getValue("required_dependencies"), androidCompatibility = r.getValue("android_compatibility"),
                    authentication = r.getValue("authentication"), encryption = r.getValue("encryption"),
                    supportStatus = status("formats", r, "support_status"), capabilities = caps,
                    testStatus = r.getValue("test_status"), testEvidence = list(r["test_evidence"]),
                    knownLimitations = r.getValue("known_limitations"), documentation = r.getValue("documentation"),
                    priority = r.getValue("priority"), lastVerified = r.getValue("last_verified"),
                    detectionBasis = list(r.getValue("detection_basis")).filter { it != "none" }, evidenceClass = r.getValue("evidence_class").trim(),
                )
                val fe = formats.getValue(id)
                if (fe.evidenceClass !in setOf("C", "F")) throw RegistryFormatException("formats: '$id': evidence_class must be C or F")
                if ((fe.evidenceClass == "F") != fe.detectionBasis.isEmpty()) throw RegistryFormatException("formats: '$id': evidence_class F means no detection basis, and only then")
                if (fe.capabilities.getValue(Capability.DETECT).isWorking && fe.detectionBasis.isEmpty()) {
                    throw RegistryFormatException("formats: '$id' claims detection '${fe.capabilities[Capability.DETECT]?.label}' without a sourced basis")
                }
            }
            for (fe in formats.values) {
                if (fe.parent != null && fe.parent !in formats) throw RegistryFormatException("formats: '${fe.id}' has unknown parent '${fe.parent}'")
            }
            val sigTable = tables.getValue("signatures")
            for (col in listOf("verified", "evidence_class", "source")) {
                if (col !in sigTable.header) throw RegistryFormatException("signatures: column '$col' is missing (schema 2)")
            }
            val sigs = sigTable.rows.map { r ->
                val fid = r.getValue("format_id")
                if (fid !in formats) throw RegistryFormatException("signatures: '${r["id"]}' names unknown format '$fid'")
                val verified = when (r.getValue("verified")) {
                    "true" -> true
                    "false" -> false
                    else -> throw RegistryFormatException("signatures: '${r["id"]}': verified must be true or false")
                }
                val src = r.getValue("source").trim()
                if (src.isEmpty()) throw RegistryFormatException("signatures: '${r["id"]}' has no source (write 'none: <reason>' for class F)")
                if (verified == src.startsWith("none")) throw RegistryFormatException("signatures: '${r["id"]}': a verified rule needs a source reference; an unverified one must say 'none: <reason>'")
                SignatureRule.parse(r.getValue("id"), fid, r.getValue("clauses"),
                    r.getValue("confidence").toDoubleOrNull() ?: throw RegistryFormatException("signatures: bad confidence in '${r["id"]}'"),
                    r.getValue("note"), verified, r.getValue("evidence_class").trim(), src)
            }
            if (sigs.map { it.id }.toSet().size != sigs.size) throw RegistryFormatException("signatures: duplicate id")
            val extSources = tables.getValue("extensions").rows.associate { r -> r.getValue("extension").lowercase() to (r["source"] ?: "none") }
            val exts = tables.getValue("extensions").rows.associate { r ->
                val ids = list(r["format_ids"])
                ids.forEach { if (it !in formats) throw RegistryFormatException("extensions: '${r["extension"]}' names unknown format '$it'") }
                r.getValue("extension").lowercase() to ids
            }
            val mimes = tables.getValue("mime_types").rows.associate { r ->
                val ids = list(r["format_ids"])
                ids.forEach { if (it !in formats) throw RegistryFormatException("mime_types: '${r["mime_type"]}' names unknown format '$it'") }
                r.getValue("mime_type").lowercase() to MimeEntry(r.getValue("mime_type").lowercase(), ids, r["generic"] == "true")
            }
            val protocols = tables.getValue("protocols").rows.map { r ->
                ProtocolEntry(
                    id = r.getValue("id"), name = r.getValue("name"), schemes = list(r["schemes"]).map { it.lowercase() },
                    category = r.getValue("category"), defaultPort = r.getValue("default_port"), specification = r.getValue("specification"),
                    detectionSupport = status("protocols", r, "detection_support"), downloadSupport = status("protocols", r, "download_support"),
                    resumeSupport = status("protocols", r, "resume_support"), adapterId = r.getValue("adapter_id").ifEmpty { null },
                    androidCompatibility = r.getValue("android_compatibility"), authentication = r.getValue("authentication"),
                    knownLimitations = r.getValue("known_limitations"), supportStatus = status("protocols", r, "support_status"),
                    lastVerified = r.getValue("last_verified"),
                )
            }
            val manifests = tables.getValue("manifests").rows.map { r ->
                ManifestEntry(r.getValue("id"), r.getValue("format_id"), r.getValue("technology"), r.getValue("signalling"),
                    r.getValue("live_vod_detection"), status("manifests", r, "analysis_support"), r.getValue("test_evidence"), r.getValue("known_limitations"))
                    .also { if (it.formatId !in formats) throw RegistryFormatException("manifests: '${it.id}' names unknown format '${it.formatId}'") }
            }
            val containers = tables.getValue("containers").rows.map { r ->
                ContainerEntry(r.getValue("id"), list(r["format_ids"]), r.getValue("name"), list(r["video_codecs"]), list(r["audio_codecs"]),
                    r.getValue("fragmented"), r.getValue("delivery"))
                    .also { c -> c.formatIds.forEach { if (it !in formats) throw RegistryFormatException("containers: '${c.id}' names unknown format '$it'") } }
            }
            val drm = tables.getValue("drm_systems").rows.map { r ->
                DrmSystemEntry(
                    id = r.getValue("id"), name = r.getValue("name"), systemId = normalizeUuid(r.getValue("system_id")),
                    hlsKeyFormats = list(r["hls_keyformats"]), commercial = r["commercial"] == "true",
                    drmClass = ProtectionClass.fromLabel(r.getValue("drm_class")), verifiedAgainst = r.getValue("verified_against"),
                    verificationDate = r.getValue("verification_date"), detectionSupport = status("drm_systems", r, "detection_support"),
                    supportStatus = status("drm_systems", r, "support_status"), notes = r.getValue("notes"),
                )
            }
            if (drm.map { it.systemId }.toSet().size != drm.size) throw RegistryFormatException("drm_systems: duplicate system_id")
            val enc = tables.getValue("encryption_schemes").rows.map { r ->
                EncryptionSchemeEntry(r.getValue("id"), r.getValue("name"), r.getValue("signalling"), r.getValue("specification"), r.getValue("cipher"),
                    ProtectionClass.fromLabel(r.getValue("default_class")), status("encryption_schemes", r, "detection_support"),
                    status("encryption_schemes", r, "decryption_support"), r.getValue("notes"))
            }
            return Registries(formats, sigs, exts, mimes, protocols, manifests, containers, drm, enc, tables.mapValues { it.value.info }, extSources)
        }
    }
}
