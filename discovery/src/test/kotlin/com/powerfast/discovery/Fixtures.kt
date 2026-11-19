package com.powerfast.discovery

import com.powerfast.discovery.registry.Registries
import com.powerfast.discovery.registry.SignatureRule
import java.io.ByteArrayOutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Tiny synthetic fixtures built in code. No third-party or copyrighted media is used. */
object Fixtures {
    val registries: Registries by lazy { Registries.default() }
    val identifier: ResourceIdentifier by lazy { ResourceIdentifier(registries) }

    fun ascii(s: String): ByteArray = s.toByteArray(Charsets.ISO_8859_1)
    fun utf8(s: String): ByteArray = s.toByteArray(Charsets.UTF_8)
    fun hex(s: String): ByteArray = com.powerfast.discovery.util.Bytes.fromHex(s)

    /** Bytes of [size] filled with [fill], with [parts] written at their offsets. */
    fun bytes(size: Int, vararg parts: Pair<Int, ByteArray>, fill: Byte = 0): ByteArray {
        val b = ByteArray(size) { fill }
        for ((at, p) in parts) System.arraycopy(p, 0, b, at, p.size)
        return b
    }

    /** Deterministic pseudo-random bytes (xorshift), high entropy, no structure. */
    fun noise(size: Int, seed: Long = 0x9E3779B97F4A7C15uL.toLong()): ByteArray {
        var x = seed
        return ByteArray(size) {
            x = x xor (x shl 13); x = x xor (x ushr 7); x = x xor (x shl 17)
            (x ushr 24).toByte()
        }
    }

    class Entry(val name: String, val data: ByteArray, val stored: Boolean = false)

    /** A real ZIP built with java.util.zip. Stored entries get CRC/size set as required. */
    fun zip(vararg entries: Entry): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { z ->
            for (e in entries) {
                val ze = ZipEntry(e.name)
                if (e.stored) {
                    ze.method = ZipEntry.STORED
                    ze.size = e.data.size.toLong()
                    ze.compressedSize = e.data.size.toLong()
                    ze.crc = CRC32().also { it.update(e.data) }.value
                }
                z.putNextEntry(ze)
                z.write(e.data)
                z.closeEntry()
            }
        }
        return bos.toByteArray()
    }

    fun zipOf(vararg names: String): ByteArray = zip(*names.map { Entry(it, utf8("x")) }.toTypedArray())

    fun evidence(
        bytes: ByteArray? = null,
        url: String? = null,
        headers: Map<String, List<String>> = emptyMap(),
        status: Int? = null,
        whole: Boolean = true,
        tail: ByteArray? = null,
        redirects: List<String> = emptyList(),
        zipEntries: List<String>? = null,
    ) = ResourceEvidence(
        url = url, redirectChain = redirects, httpStatus = status, headers = headers, headBytes = bytes,
        tailBytes = tail, totalSize = if (whole && bytes != null) bytes.size.toLong() else null, zipEntries = zipEntries,
    )

    fun identify(bytes: ByteArray?, url: String? = null, headers: Map<String, List<String>> = emptyMap(), status: Int? = null, whole: Boolean = true, tail: ByteArray? = null) =
        identifier.identify(evidence(bytes, url, headers, status, whole, tail))

    fun h(vararg pairs: Pair<String, String>) = ResourceEvidence.headers(*pairs)

    /**
     * Synthesises bytes that satisfy [rule]: fixed clauses at their offsets, window clauses at the
     * first free position of their window, tail clauses in a separate tail array.
     */
    fun synthesize(rule: SignatureRule): Pair<ByteArray, ByteArray?> {
        val headSize = maxOf(512, rule.clauses.filter { !it.fromEnd }.maxOfOrNull { it.offset + it.pattern.size + (it.searchEnd - it.offset) } ?: 0)
        val head = ByteArray(headSize)
        val used = BooleanArray(headSize)
        val tailSize = rule.clauses.filter { it.fromEnd }.maxOfOrNull { it.offset } ?: 0
        val tail = if (tailSize > 0) ByteArray(maxOf(tailSize, 64)) else null
        for (c in rule.clauses) {
            if (c.fromEnd) {
                val at = tail!!.size - c.offset
                for (i in c.pattern.indices) if (!c.wildcard[i]) tail[at + i] = c.pattern[i]
                continue
            }
            var at = c.offset
            if (c.isSearch) {
                while (at <= c.searchEnd && (at until at + c.pattern.size).any { used[it] }) at++
            }
            for (i in c.pattern.indices) {
                if (!c.wildcard[i]) head[at + i] = c.pattern[i]
                used[at + i] = true
            }
        }
        return head to tail
    }
}
