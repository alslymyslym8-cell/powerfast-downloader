package com.powerfast.drmlab

import com.powerfast.discovery.registry.Registries
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

class LabException(val code: String, message: String) : Exception(message)

fun hex(b: ByteArray): String = b.joinToString("") { "%02x".format(it) }
fun unhex(s: String): ByteArray = ByteArray(s.length / 2) { s.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
fun uuid(b: ByteArray): String = hex(b).let { "${it.substring(0, 8)}-${it.substring(8, 12)}-${it.substring(12, 16)}-${it.substring(16, 20)}-${it.substring(20)}" }
fun uuidBytes(s: String): ByteArray = unhex(s.replace("-", "")).also { require(it.size == 16) }

/** Minimal ISO BMFF writing, enough for the protection boxes the lab generates. */
object BmffWriter {
    fun box(type: String, vararg payload: ByteArray): ByteArray {
        require(type.length == 4)
        val size = 8 + payload.sumOf { it.size }
        val out = ByteArrayOutputStream(size)
        out.write(ByteBuffer.allocate(4).putInt(size).array()); out.write(type.toByteArray(Charsets.ISO_8859_1)); payload.forEach { out.write(it) }
        return out.toByteArray()
    }

    fun fullBox(type: String, version: Int, flags: Int, vararg payload: ByteArray): ByteArray =
        box(type, byteArrayOf(version.toByte(), (flags shr 16).toByte(), (flags shr 8).toByte(), flags.toByte()), *payload)

    private fun u32(v: Int) = ByteBuffer.allocate(4).putInt(v).array()

    fun pssh(systemId: String, kids: List<ByteArray>, data: ByteArray = ByteArray(0)): ByteArray {
        val body = ByteArrayOutputStream()
        body.write(uuidBytes(systemId))
        if (kids.isNotEmpty()) { body.write(u32(kids.size)); kids.forEach { require(it.size == 16); body.write(it) } }
        body.write(u32(data.size)); body.write(data)
        return fullBox("pssh", if (kids.isEmpty()) 0 else 1, 0, body.toByteArray())
    }

    fun tenc(defaultKid: ByteArray, perSampleIvSize: Int, isProtected: Boolean = true, cryptBlocks: Int = 0, skipBlocks: Int = 0, constantIv: ByteArray? = null): ByteArray {
        require(defaultKid.size == 16 && perSampleIvSize in setOf(0, 8, 16))
        val pattern = cryptBlocks != 0 || skipBlocks != 0
        val body = ByteArrayOutputStream()
        body.write(0); body.write(if (pattern) ((cryptBlocks shl 4) or skipBlocks) else 0)
        body.write(if (isProtected) 1 else 0); body.write(perSampleIvSize); body.write(defaultKid)
        if (isProtected && perSampleIvSize == 0) { val iv = constantIv ?: throw IllegalArgumentException("constant IV needed"); body.write(iv.size); body.write(iv) }
        return fullBox("tenc", if (pattern) 1 else 0, 0, body.toByteArray())
    }

    fun schm(scheme: String, version: Int = 0x00010000): ByteArray = fullBox("schm", 0, 0, scheme.toByteArray(Charsets.ISO_8859_1), u32(version))
    fun frma(original: String): ByteArray = box("frma", original.toByteArray(Charsets.ISO_8859_1))
    fun sinf(original: String, scheme: String, tenc: ByteArray): ByteArray = box("sinf", frma(original), schm(scheme), box("schi", tenc))

    /** Protected visual sample entry (encv) with the fixed 78-byte VisualSampleEntry body followed by sinf. */
    fun encv(sinf: ByteArray, width: Int, height: Int): ByteArray {
        val v = ByteBuffer.allocate(78)
        v.position(6); v.putShort(1)            // data_reference_index
        v.position(24); v.putShort(width.toShort()); v.putShort(height.toShort())
        v.putInt(0x00480000); v.putInt(0x00480000); v.putInt(0); v.putShort(1)
        v.position(74); v.putShort(0x0018); v.putShort(-1)
        return box("encv", v.array(), sinf)
    }

    /** An init segment skeleton: ftyp + moov{ pssh*, trak{mdia{minf{stbl{stsd{encv{sinf}}}}}} }. */
    fun protectedInit(psshBoxes: List<ByteArray>, sinf: ByteArray, width: Int = 320, height: Int = 180): ByteArray {
        val stsd = fullBox("stsd", 0, 0, u32(1), encv(sinf, width, height))
        val trak = box("trak", box("mdia", box("minf", box("stbl", stsd))))
        return box("ftyp", "iso6".toByteArray(), u32(0), "iso6".toByteArray(), "dash".toByteArray()) + box("moov", *psshBoxes.toTypedArray(), trak)
    }
}

data class PsshInfo(val version: Int, val systemId: String, val systemName: String?, val commercial: Boolean?, val keyIds: List<String>, val dataSize: Int)
data class TencInfo(val version: Int, val isProtected: Boolean, val perSampleIvSize: Int, val defaultKid: String, val cryptByteBlock: Int, val skipByteBlock: Int, val constantIvSize: Int)
data class ProtectionMetadata(val pssh: List<PsshInfo>, val tenc: List<TencInfo>, val schemes: List<String>, val originalFormats: List<String>, val sampleEntries: List<String>, val warnings: List<String>) {
    val isEncrypted: Boolean get() = tenc.any { it.isProtected } || schemes.isNotEmpty() || sampleEntries.any { it == "encv" || it == "enca" }
    val systemIds: Set<String> get() = pssh.map { it.systemId }.toSet()
}

/**
 * Reads protection METADATA from ISO BMFF bytes: PSSH (system ID, key IDs, size of the opaque data),
 * tenc (default KID, IV size, pattern), scheme type. It reads identifiers and sizes only. PSSH data of
 * commercial systems is never decoded, and nothing here derives, requests or extracts a key.
 */
object ProtectionInspector {
    private val CONTAINERS = setOf("moov", "trak", "mdia", "minf", "stbl", "moof", "traf", "mvex", "sinf", "schi", "edts", "udta")
    private const val MAX_BOXES = 20_000

    fun inspect(bytes: ByteArray, registries: Registries = Registries.default()): ProtectionMetadata {
        val pssh = ArrayList<PsshInfo>(); val tenc = ArrayList<TencInfo>(); val schemes = ArrayList<String>(); val formats = ArrayList<String>(); val entries = ArrayList<String>(); val warnings = ArrayList<String>()
        var count = 0
        fun walk(start: Int, end: Int, depth: Int) {
            var p = start
            while (p + 8 <= end) {
                if (++count > MAX_BOXES || depth > 16) { warnings += "box limit reached"; return }
                var size = ByteBuffer.wrap(bytes, p, 4).int.toLong() and 0xffffffffL
                val type = String(bytes, p + 4, 4, Charsets.ISO_8859_1)
                var header = 8
                if (size == 1L) { if (p + 16 > end) { warnings += "truncated box '$type'"; return }; size = ByteBuffer.wrap(bytes, p + 8, 8).long; header = 16 }
                if (size == 0L) size = (end - p).toLong()
                if (size < header || p + size > end) { warnings += "box '${type.filter { it.code in 32..126 }}' overruns its parent"; return }
                val bs = p + header; val be = (p + size).toInt()
                try {
                    when (type) {
                        "pssh" -> {
                            val version = bytes[bs].toInt() and 0xff
                            var q = bs + 4
                            val sys = uuid(bytes.copyOfRange(q, q + 16)); q += 16
                            val kids = ArrayList<String>()
                            if (version > 0) { val n = ByteBuffer.wrap(bytes, q, 4).int; q += 4; if (n < 0 || n > 4096 || q + n * 16 > be) throw IndexOutOfBoundsException(); repeat(n) { kids += uuid(bytes.copyOfRange(q, q + 16)); q += 16 } }
                            val dataSize = ByteBuffer.wrap(bytes, q, 4).int
                            if (dataSize < 0 || q + 4 + dataSize > be) throw IndexOutOfBoundsException()
                            val entry = registries.drmBySystemId(sys)
                            pssh += PsshInfo(version, sys, entry?.name, entry?.commercial, kids, dataSize)
                        }
                        "tenc" -> {
                            val version = bytes[bs].toInt() and 0xff
                            val pattern = bytes[bs + 5].toInt() and 0xff
                            val prot = bytes[bs + 6].toInt() != 0; val iv = bytes[bs + 7].toInt() and 0xff
                            val kid = uuid(bytes.copyOfRange(bs + 8, bs + 24))
                            val constIv = if (prot && iv == 0 && bs + 24 < be) bytes[bs + 24].toInt() and 0xff else 0
                            tenc += TencInfo(version, prot, iv, kid, if (version > 0) pattern shr 4 else 0, if (version > 0) pattern and 15 else 0, constIv)
                        }
                        "schm" -> schemes += String(bytes, bs + 4, 4, Charsets.ISO_8859_1)
                        "frma" -> formats += String(bytes, bs, 4, Charsets.ISO_8859_1)
                        "stsd" -> walk(bs + 8, be, depth + 1)
                        "encv" -> { entries += type; walk(bs + 78, be, depth + 1) }
                        "enca" -> { entries += type; walk(bs + 28, be, depth + 1) }
                        in CONTAINERS -> walk(bs, be, depth + 1)
                    }
                } catch (e: IndexOutOfBoundsException) { warnings += "malformed '$type' box" }
                p = be
            }
        }
        walk(0, bytes.size, 0)
        return ProtectionMetadata(pssh, tenc, schemes, formats, entries, warnings)
    }

    /** A text report for the lab log (Directive §7.4 "metadata validation, error diagnostics"). */
    fun report(m: ProtectionMetadata): String = buildString {
        append("encrypted: ").append(m.isEncrypted).append('\n')
        m.schemes.forEach { append("scheme: ").append(it).append('\n') }
        m.originalFormats.forEach { append("original format: ").append(it).append('\n') }
        m.tenc.forEach { append("tenc: KID ").append(it.defaultKid).append(", IV ").append(it.perSampleIvSize).append(" bytes").append(if (it.cryptByteBlock + it.skipByteBlock > 0) ", pattern ${it.cryptByteBlock}:${it.skipByteBlock}" else "").append('\n') }
        m.pssh.forEach { append("pssh v").append(it.version).append(": ").append(it.systemName ?: "unknown system").append(" (").append(it.systemId).append("), ").append(it.keyIds.size).append(" KID(s), ").append(it.dataSize).append(" data bytes").append('\n') }
        m.warnings.forEach { append("warning: ").append(it).append('\n') }
    }
}
