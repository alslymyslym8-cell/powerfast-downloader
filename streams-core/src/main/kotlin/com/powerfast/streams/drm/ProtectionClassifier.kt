package com.powerfast.streams.drm

import com.powerfast.streams.dash.DashContentProtection
import com.powerfast.streams.hls.HlsKey
import com.powerfast.streams.model.Protection
import com.powerfast.streams.model.ProtectionClass
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamPolicy
import com.powerfast.streams.model.StreamRefusedException

/**
 * DRM detection and refusal (Research_Standards §24 essential safety / §23; NFR-LEG-01; FR-149 refusal rule;
 * FR-384 A-0157; X-8). Fail-closed: anything that is not plainly "no encryption" or plainly
 * "clear-key AES-128 from the playlist's own http(s) key URI" is PROTECTED. Nothing here fetches a key.
 */
object ProtectionClassifier {
    /** KEYFORMAT values and DASH scheme UUIDs of DRM systems, for the refusal detail only. */
    private val SYSTEMS = mapOf(
        "com.widevine" to "Widevine",
        "urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed" to "Widevine",
        "com.microsoft.playready" to "PlayReady",
        "urn:uuid:9a04f079-9840-4286-ab92-e65be0885f95" to "PlayReady",
        "urn:uuid:79f0049a-4098-8642-ab92-e65be0885f95" to "PlayReady",
        "com.apple.streamingkeydelivery" to "FairPlay",
        "urn:uuid:94ce86fb-07ff-4f43-adb8-93d2fa968ca2" to "FairPlay",
        "urn:uuid:e2719d58-a985-b3c9-781a-b030af78d30e" to "ClearKey (EME)",
        "org.w3.clearkey" to "ClearKey (EME)",
        "urn:uuid:1077efec-c0b2-4d02-ace3-3c1e52e2fb4b" to "ClearKey (EME)",
        "urn:uuid:f239e769-efa3-4850-9c16-a903c6932efb" to "Adobe Primetime",
        "urn:uuid:3ea8778f-7742-4bf9-b18b-e834b2acbd47" to "ChinaDRM",
        "urn:uuid:5e629af5-38da-4063-8977-97ffbd9902d4" to "Marlin",
        "urn:mpeg:dash:mp4protection:2011" to "Common Encryption (CENC)",
    )

    private val DRM_METHODS = setOf("SAMPLE-AES", "SAMPLE-AES-CTR", "SAMPLE-AES-CENC", "ISO-23001-7")

    fun systemName(id: String?): String? = id?.let { SYSTEMS[it.trim().lowercase()] }

    /** DRM system for a name, or REQUIRES_LICENSE for the W3C EME ClearKey licence flow, or UNKNOWN. */
    private fun classOfSystem(name: String?): ProtectionClass = when {
        name == null -> ProtectionClass.UNKNOWN_PROTECTION
        name.startsWith("ClearKey") -> ProtectionClass.REQUIRES_LICENSE
        name.startsWith("Common") -> ProtectionClass.UNKNOWN_PROTECTION
        else -> ProtectionClass.DRM_PROTECTED
    }

    /** HLS: EXT-X-KEY and EXT-X-SESSION-KEY tags of every playlist read. */
    fun classifyHls(keys: List<HlsKey>): Protection {
        var result = Protection.NONE
        for (k in keys) {
            val method = k.method.uppercase()
            if (method == "NONE") continue
            val format = k.keyFormat?.trim()
            val p = when {
                format != null && !format.equals("identity", ignoreCase = true) -> {
                    val name = systemName(format)
                    Protection(classOfSystem(name), name ?: format, "KEYFORMAT=$format")
                }
                // FR-149 refusal rule: SAMPLE-AES and SAMPLE-AES-CTR are DRM signals.
                method in DRM_METHODS -> Protection(ProtectionClass.DRM_PROTECTED, "SAMPLE-AES", "METHOD=$method")
                method != "AES-128" -> Protection(ProtectionClass.UNKNOWN_PROTECTION, null, "unknown METHOD=$method")
                else -> {
                    val uri = k.uri ?: throw StreamRefusedException(RefusalReason.MALFORMED, "AES-128 key without URI")
                    when (val scheme = uri.substringBefore(':').lowercase()) {
                        "http", "https" -> Protection(ProtectionClass.ENCRYPTED_AUTHORIZED_KEY, null, "METHOD=AES-128, KEYFORMAT=identity, key from the playlist's key URI")
                        "skd" -> Protection(ProtectionClass.DRM_PROTECTED, "FairPlay", "skd:// key URI")
                        "data" -> Protection(ProtectionClass.UNSUPPORTED_ENCRYPTION, null, "AES-128 key inline in a data: URI")
                        else -> Protection(ProtectionClass.UNKNOWN_PROTECTION, null, "AES-128 key URI scheme '$scheme'")
                    }
                }
            }
            result = worst(result, p)
        }
        return result
    }

    /** DASH: every ContentProtection element is a protection signal (FR-384 A-0157, FR-149). */
    fun classifyDash(protections: List<DashContentProtection>): Protection {
        var result = Protection.NONE
        for (cp in protections) {
            val name = systemName(cp.schemeIdUri)
            var cls = classOfSystem(name)
            if (cls == ProtectionClass.UNKNOWN_PROTECTION && cp.licenseUrl != null) cls = ProtectionClass.REQUIRES_LICENSE
            result = worst(result, Protection(cls, name ?: cp.schemeIdUri, "ContentProtection ${cp.schemeIdUri}"))
        }
        return result
    }

    /**
     * Scans an ISO-BMFF init segment for protection boxes: `pssh` (system id read), `sinf`/`tenc`,
     * protected sample entries (`encv`, `enca`, `enct`, `encs`). Catches protection the manifest did not declare.
     */
    fun classifyInitSegment(bytes: ByteArray): Protection {
        val found = Mp4BoxScanner.findProtection(bytes) ?: return Protection.NONE
        val name = found.second?.let { systemName("urn:uuid:$it") }
        return Protection(if (name != null) classOfSystem(name) else ProtectionClass.UNKNOWN_PROTECTION, name, "init segment box '${found.first}'")
    }

    /** Throws the refusal for [p] under [policy]; returns normally when the stream may be downloaded. */
    fun enforce(p: Protection, policy: StreamPolicy) {
        when (p.cls) {
            ProtectionClass.UNENCRYPTED -> Unit
            ProtectionClass.ENCRYPTED_AUTHORIZED_KEY -> if (!policy.allowClearKeyAes128) {
                throw StreamRefusedException(RefusalReason.ENCRYPTION_NOT_ALLOWED, "clear-key AES-128 is switched off by policy", p)
            }
            ProtectionClass.AUTHENTICATION_REQUIRED -> throw StreamRefusedException(RefusalReason.AUTHENTICATION_REQUIRED, "authorisation required (${p.detail})", p)
            else -> throw StreamRefusedException(
                if (p.cls == ProtectionClass.UNSUPPORTED_ENCRYPTION) RefusalReason.UNSUPPORTED else RefusalReason.DRM_PROTECTED,
                "${p.cls} refused (${p.system ?: "unknown system"}; ${p.detail ?: ""})",
                p,
            )
        }
    }

    private fun rank(c: ProtectionClass): Int = when (c) {
        ProtectionClass.UNENCRYPTED -> 0
        ProtectionClass.ENCRYPTED_AUTHORIZED_KEY -> 1
        ProtectionClass.UNKNOWN_PROTECTION -> 2
        ProtectionClass.UNSUPPORTED_ENCRYPTION -> 3
        ProtectionClass.AUTHENTICATION_REQUIRED -> 4
        ProtectionClass.REQUIRES_LICENSE -> 5
        ProtectionClass.DRM_PROTECTED -> 6
    }

    /** Joins two results: the more specific refusal wins; DRM_PROTECTED wins over everything. */
    fun worst(a: Protection, b: Protection): Protection = if (rank(b.cls) > rank(a.cls)) b else a
}

internal object Mp4BoxScanner {
    private val CONTAINERS = setOf("moov", "trak", "mdia", "minf", "stbl", "mvex", "moof", "traf", "edts", "dinf", "schi", "sinf")
    private val PROTECTED_ENTRIES = setOf("encv", "enca", "enct", "encs")
    private val PROTECTION_BOXES = setOf("tenc", "sinf", "senc")

    /** (box type, pssh system id as a lower-case UUID or null). */
    fun findProtection(b: ByteArray): Pair<String, String?>? = walk(b, 0, b.size, 0)

    private fun uuid(b: ByteArray, p: Int): String {
        val h = (0 until 16).joinToString("") { "%02x".format(b[p + it]) }
        return "${h.substring(0, 8)}-${h.substring(8, 12)}-${h.substring(12, 16)}-${h.substring(16, 20)}-${h.substring(20)}"
    }

    private fun walk(b: ByteArray, from: Int, to: Int, depth: Int): Pair<String, String?>? {
        if (depth > 10) return null
        var pos = from
        while (pos + 8 <= to) {
            var size = u32(b, pos)
            val type = String(b, pos + 4, 4, Charsets.ISO_8859_1)
            var header = 8
            if (size == 1L) {
                if (pos + 16 > to) return null
                size = (u32(b, pos + 8) shl 32) or u32(b, pos + 12)
                header = 16
            } else if (size == 0L) {
                size = (to - pos).toLong()
            }
            if (size < header || pos + size > to) return null
            val end = (pos + size).toInt()
            if (type == "pssh") return type to (if (pos + header + 20 <= end) uuid(b, pos + header + 4) else null)
            if (type in PROTECTION_BOXES) return type to null
            if (type in CONTAINERS) walk(b, pos + header, end, depth + 1)?.let { return it }
            if (type == "stsd" && pos + header + 8 <= end) {
                // full box (4) + entry_count (4), then sample entries
                var e = pos + header + 8
                while (e + 8 <= end) {
                    val es = u32(b, e).toInt()
                    val et = String(b, e + 4, 4, Charsets.ISO_8859_1)
                    if (et in PROTECTED_ENTRIES) return et to null
                    if (es < 8) break
                    e += es
                }
            }
            pos = end
        }
        return null
    }

    private fun u32(b: ByteArray, p: Int): Long =
        ((b[p].toLong() and 0xff) shl 24) or ((b[p + 1].toLong() and 0xff) shl 16) or ((b[p + 2].toLong() and 0xff) shl 8) or (b[p + 3].toLong() and 0xff)
}
