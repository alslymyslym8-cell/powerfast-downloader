package com.powerfast.core.unique

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.GZIPOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class UnpackerTest {
    private val big = Random(1).nextBytes(400_000)

    private fun unpack(kind: Unpacker.Kind, b: ByteArray): Map<String, ByteArray> {
        val got = LinkedHashMap<String, ByteArrayOutputStream>()
        Unpacker.Checked({ p, _ -> ByteArrayOutputStream().also { got[p] = it } }, {}).use { s ->
            Unpacker.run(kind, Unpacker.Asked(b.size.toLong()) { at, n -> b.copyOfRange(at.toInt(), at.toInt() + n) }, s)
        }
        return got.mapValues { it.value.toByteArray() }
    }

    private fun zip(vararg f: Pair<String, ByteArray>) = ByteArrayOutputStream().also { o -> ZipOutputStream(o).use { z -> f.forEach { (n, b) -> z.putNextEntry(ZipEntry(n)); z.write(b); z.closeEntry() } } }.toByteArray()

    private fun tar(vararg f: Pair<String, ByteArray>): ByteArray {
        val o = ByteArrayOutputStream()
        for ((n, b) in f) {
            val h = ByteArray(512)
            n.toByteArray().copyInto(h); "0000644".toByteArray().copyInto(h, 100); "%011o".format(b.size).toByteArray().copyInto(h, 124); h[156] = '0'.code.toByte()
            "        ".toByteArray().copyInto(h, 148)
            "%06o".format(h.sumOf { it.toInt() and 0xFF }).toByteArray().copyInto(h, 148); h[154] = 0
            o.write(h); o.write(b); o.write(ByteArray((512 - b.size % 512) % 512))
        }
        return o.also { it.write(ByteArray(1024)) }.toByteArray()
    }

    @Test
    fun `all kinds come out whole through small messages`() {
        val t = tar("a/one.bin" to big, "two.txt" to "two".toByteArray())
        val gz = ByteArrayOutputStream().also { o -> GZIPOutputStream(o).use { it.write(t) } }.toByteArray()
        for ((k, b) in listOf(Unpacker.Kind.ZIP to zip("a/one.bin" to big, "two.txt" to "two".toByteArray()), Unpacker.Kind.TAR to t, Unpacker.Kind.TAR_GZ to gz)) {
            val r = unpack(k, b)
            assertEquals(listOf("a/one.bin", "two.txt"), r.keys.toList())
            assertArrayEquals(big, r["a/one.bin"])
        }
    }

    @Test
    fun `the trusted side believes nothing`() {
        assertThrows(IOException::class.java) { unpack(Unpacker.Kind.ZIP, zip("../../escape" to big)) }
        val o = ByteArrayOutputStream()
        fun sink() = Unpacker.Checked({ _, _ -> o }, {})
        assertThrows(IOException::class.java) { sink().apply { begin("a", 3); data(ByteArray(4), 0, 4) } }
        assertThrows(IOException::class.java) { sink().apply { begin("a", 3); data(ByteArray(2), 0, 2); end() } }
        assertThrows(IOException::class.java) { sink().apply { begin("a", 3); begin("b", 3) } }
        assertThrows(IOException::class.java) { sink().data(ByteArray(1), 0, 1) }
        assertEquals(2, o.size())
    }
}
