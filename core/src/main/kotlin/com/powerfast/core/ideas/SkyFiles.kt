package com.powerfast.core.ideas

import com.powerfast.core.unique.Blocks
import com.powerfast.core.unique.bytes
import java.io.IOException
import java.io.InputStream
import java.util.BitSet

/**
 * Idea 21: files that came from a satellite. A receiver box records a data channel to a USB stick as a .ts file; this
 * takes the files out again. Understood are the public ways of sending files over DVB: data carousels and object
 * carousels (DSM-CC, ISO 13818-6), and ZIP archives sent as plain bytes. Services that use a secret packing are not.
 */
class SkyFiles(private val scratch: (size: Long) -> Blocks, private val maxModule: Long = 2L shl 30) {
    class Found(val path: String, val size: Long, val complete: Boolean, private val from: Blocks, private val at: Long) {
        fun copy(out: java.io.OutputStream) { var p = 0L; while (p < size) { val n = minOf(64L * 1024, size - p).toInt(); out.write(from.bytes(at + p, n)); p += n } }
    }

    private class Module(val size: Long, val block: Int, val version: Int, val name: String?, val packed: Boolean) { var data: Blocks? = null; val got = BitSet(); val blocks get() = ((size + block - 1) / block).toInt(); val whole get() = got.cardinality() == blocks }
    private class Section { val b = java.io.ByteArrayOutputStream(); var need = 0; var next = -1 }

    private val sections = HashMap<Int, Section>()
    private val modules = LinkedHashMap<Triple<Int, Long, Int>, Module>()
    private val early = HashMap<Triple<Int, Long, Int>, HashMap<Int, ByteArray>>()
    private val pipes = HashMap<Int, Pipe>()
    private val withSections = HashSet<Int>(); private val withMedia = HashSet<Int>()
    private var earlyBytes = 0L
    var packets = 0L
        private set

    /** Reads the whole recording once. */
    fun read(input: InputStream, onBytes: (Long) -> Unit = {}, stop: () -> Boolean = { false }) {
        val i = java.io.BufferedInputStream(input, 1 shl 18)
        // Plain packets are 188 bytes; some boxes put a time before each (192) or spare bytes behind it (204).
        i.mark(204 * 12)
        val head = ByteArray(204 * 10); var n = 0
        while (n < head.size) { val x = i.read(head, n, head.size - n); if (x < 0) break; n += x }
        i.reset()
        val (size, skip) = listOf(188 to 0, 192 to 4, 204 to 0).flatMap { (s, o) -> (0 until s).map { s to it + 0 * o } }
            .firstOrNull { (s, o) -> n >= o + 4 * s && (0 until minOf(8, (n - o) / s)).all { head[o + it * s].toInt() == 0x47 } } ?: throw IOException("this is not a recording of a TV channel")
        var left = skip
        while (left > 0) left -= i.skip(left.toLong()).toInt().coerceAtLeast(1)
        val b = ByteArray(size); var all = 0L
        while (!stop()) {
            var k = 0
            while (k < size) { val x = i.read(b, k, size - k); if (x < 0) break; k += x }
            if (k < 188) break
            all += size
            if (b[0].toInt() == 0x47) { packets++; packet(b) } else {
                // Lost in the middle: step on byte by byte to the next sign.
                var z: Int; do { z = i.read(); all++ } while (z >= 0 && z != 0x47)
                if (z < 0) break
                b[0] = 0x47; k = 1
                while (k < size) { val x = i.read(b, k, size - k); if (x < 0) break; k += x }
                if (k < 188) break
                packet(b)
            }
            if (packets % 4096 == 0L) onBytes(all)
        }
        if (stop()) throw IOException("stopped")
    }

    private fun packet(b: ByteArray) {
        fun u(k: Int) = b[k].toInt() and 255
        val pid = ((u(1) and 0x1F) shl 8) or u(2)
        if (pid == 0x1FFF || u(1) and 0x80 != 0 || u(3) and 0xC0 != 0 || u(3) and 0x10 == 0) return
        var p = 4
        if (u(3) and 0x20 != 0) p += 1 + u(4)
        if (p >= 188) return
        val start = u(1) and 0x40 != 0; val count = u(3) and 15
        if (start && p + 3 < 188 && u(p) == 0 && u(p + 1) == 0 && u(p + 2) == 1) { withMedia += pid; pipes.remove(pid)?.drop(); return }
        if (pid in withMedia) return
        // Sections. A packet that begins one says where.
        val s = sections.getOrPut(pid) { Section() }
        if (s.next >= 0 && count != s.next) { if (count == (s.next + 15) % 16) return; s.b.reset(); s.need = 0; pipes[pid]?.lost() }
        s.next = (count + 1) % 16
        if (start) {
            val to = p + 1 + u(p)
            if (s.need > 0 && to <= 188) feed(pid, s, b, p + 1, to)
            s.b.reset(); s.need = 0
            if (to < 188) feed(pid, s, b, to, 188)
        } else if (s.need > 0) feed(pid, s, b, p, 188)
        if (pid !in withSections) pipes.getOrPut(pid) { Pipe(scratch) }.add(b, p, 188 - p)
    }

    private fun feed(pid: Int, s: Section, b: ByteArray, from: Int, to: Int) {
        var p = from
        while (p < to) {
            if (s.b.size() == 0 && (b[p].toInt() and 255) == 0xFF) return
            if (s.b.size() < 3) { s.b.write(b[p++].toInt()); if (s.b.size() < 3) { s.need = 3; continue }; val h = s.b.toByteArray(); s.need = 3 + (((h[1].toInt() and 15) shl 8) or (h[2].toInt() and 255)) }
            val n = minOf(s.need - s.b.size(), to - p)
            if (n > 0) { s.b.write(b, p, n); p += n }
            if (s.b.size() == s.need) { val d = s.b.toByteArray(); s.b.reset(); s.need = 0; section(pid, d) }
        }
    }

    private fun section(pid: Int, d: ByteArray) {
        val table = d[0].toInt() and 255
        if (d.size < 12) return
        if (d[1].toInt() and 0x80 != 0 && crc(d) != 0) return
        if (table != 0x3B && table != 0x3C) { if (d[1].toInt() and 0x80 != 0) { withSections += pid; pipes.remove(pid)?.drop() }; return }
        withSections += pid; pipes.remove(pid)?.drop()
        val r = Bytes(d, 8, d.size - 4)
        runCatching {
            if (r.u8() != 0x11 || r.u8() != 3) return
            val id = r.u16(); val transaction = r.u32(); r.u8(); val extra = r.u8(); r.u16(); r.skip(extra)
            if (table == 0x3B && id == 0x1002) {
                val download = r.u32(); val block = r.u16(); r.skip(10); r.skip(r.u16())
                repeat(r.u16()) {
                    val module = r.u16(); val size = r.u32(); val version = r.u8(); val info = r.part(r.u8())
                    if (size in 1..maxModule && block > 0) module(Triple(pid, download, module), size, block, version, info)
                }
            } else if (table == 0x3C && id == 0x1003) {
                // In a data block the number of the download stands in place of the transaction.
                val key = Triple(pid, transaction, r.u16()); val version = r.u8(); r.u8(); val n = r.u16(); val body = r.rest()
                val m = modules[key]
                if (m == null) { if (earlyBytes < 32L shl 20) { early.getOrPut(key) { HashMap() }[n] = body; earlyBytes += body.size } } else if (m.version == version) put(m, n, body)
            }
        }
    }

    private fun module(key: Triple<Int, Long, Int>, size: Long, block: Int, version: Int, info: Bytes) {
        val old = modules[key]
        if (old != null && old.version == version && old.size == size) return
        // A complete older version is kept beside the new one.
        if (old != null && old.whole) modules[key.copy(third = key.third + 65536 * (1 + old.version))] = old
        var name: String? = null; var packed = false
        fun descriptors(x: Bytes) { runCatching { while (x.left > 2) { val tag = x.u8(); val v = x.part(x.u8()); if (tag == 2) name = String(v.rest(), Charsets.UTF_8) else if (tag == 9) packed = true } } }
        val copy = info.copy()
        descriptors(copy)
        if (name == null && !packed && info.left > 14) runCatching { // object carousel: times, then the tap, then the descriptors
            info.skip(12); repeat(info.u8()) { info.skip(6); info.skip(info.u8()) }; descriptors(info.part(info.u8()))
        }
        val m = Module(size, block, version, name, packed)
        modules[key] = m
        early.remove(key)?.forEach { (n, b) -> earlyBytes -= b.size; put(m, n, b) }
    }

    private fun put(m: Module, n: Int, b: ByteArray) {
        if (n >= m.blocks || m.got[n]) return
        val want = minOf(m.block.toLong(), m.size - n.toLong() * m.block).toInt()
        if (b.size != want) return
        val d = m.data ?: scratch(m.size).also { m.data = it }
        d.write(n.toLong() * m.block, b, 0, want); m.got.set(n)
    }

    /** After [read]: everything that is a file. Unfinished ones are listed as such, so the user can record longer. */
    fun files(): List<Found> {
        val out = ArrayList<Found>()
        for ((pid, group) in modules.entries.groupBy { it.key.first }) {
            val objects = LinkedHashMap<String, Triple<Blocks, Long, Long>>(); val names = HashMap<String, Pair<String?, String>>()
            var carousel = false
            for ((key, m) in group) {
                val d = m.data ?: continue
                val first = if (m.got[0]) d.bytes(0, minOf(4L, m.size).toInt()) else ByteArray(0)
                val (data, size) = if (m.packed && m.whole) inflate(d, m.size) ?: (d to m.size) else d to m.size
                val start = if (m.packed) data.bytes(0, minOf(4L, size).toInt()) else first
                if (start.size == 4 && String(start, Charsets.ISO_8859_1) == "BIOP") { carousel = true; if (m.whole) runCatching { biop(data, size, objects, names) } }
                else if (!carousel || m.name != null) out += Found(safe(m.name) ?: "file-$pid-${key.third}${ending(start)}", size, m.whole, data, 0)
            }
            fun path(k: String, deep: Int = 0): String { val (up, n) = names[k] ?: return "object-$k"; return if (up == null || deep > 20 || names[up] == null) n else path(up, deep + 1) + "/" + n }
            objects.forEach { (k, v) -> out += Found(safe(path(k)) ?: "object-$k", v.third, true, v.first, v.second) }
        }
        pipes.values.forEach { p -> p.files().forEachIndexed { i, (b, at, n) -> out += Found("archive-${out.size + i + 1}.zip", n, true, b, at) } }
        return out.sortedByDescending { it.complete }
    }

    private fun safe(n: String?): String? = n?.trim('\u0000', ' ', '/')?.takeIf { it.isNotEmpty() }?.let { com.powerfast.core.unique.RemoteZip.safePath(it) }
    private fun ending(h: ByteArray): String = when { h.size < 4 -> ".bin"; h[0].toInt() == 'P'.code && h[1].toInt() == 'K'.code -> ".zip"; String(h, Charsets.ISO_8859_1) == "%PDF" -> ".pdf"; String(h, Charsets.ISO_8859_1) == "Rar!" -> ".rar"; h[0] == 0xFF.toByte() && h[1] == 0xD8.toByte() -> ".jpg"; else -> ".bin" }

    private fun inflate(d: Blocks, size: Long): Pair<Blocks, Long>? = runCatching {
        if (size > 64 shl 20) return null
        val all = java.util.zip.InflaterInputStream(java.io.ByteArrayInputStream(d.bytes(0, size.toInt()))).use { it.readBytes() }
        scratch(all.size.toLong()).also { it.write(0, all, 0, all.size) } to all.size.toLong()
    }.getOrNull()

    /** Messages of an object carousel: files and folders. The key of an object is only a number; folders give the names. */
    private fun biop(d: Blocks, size: Long, objects: MutableMap<String, Triple<Blocks, Long, Long>>, names: MutableMap<String, Pair<String?, String>>) {
        var at = 0L
        while (at + 12 <= size) {
            val h = d.bytes(at, 12)
            if (String(h, 0, 4, Charsets.ISO_8859_1) != "BIOP") return
            val length = Bytes(h, 8, 12).u32()
            if (at + 12 + length > size) return
            val r = Bytes(d.bytes(at + 12, minOf(length, 1L shl 20).toInt()), 0)
            val key = hex(r.part(r.u8()).rest())
            val kind = String(r.part(r.u32().toInt()).rest(), Charsets.ISO_8859_1).trim('\u0000')
            r.skip(r.u16())
            repeat(r.u8()) { r.skip(4); r.skip(r.u16()) }
            val body = r.u32(); val bodyAt = at + 12 + r.at
            if (kind == "fil") { val n = r.u32(); if (n + 4 <= body) objects[key] = Triple(d, bodyAt + 4, n) }
            else if (kind == "dir" || kind == "srg") repeat(r.u16()) {
                val parts = ArrayList<String>()
                repeat(r.u8()) { parts += String(r.part(r.u8()).rest(), Charsets.UTF_8).trim('\u0000'); r.skip(r.u8()) }
                r.u8()
                // IOR: a type name, then profiles; the one of BIOP holds the key.
                val t = r.u32().toInt(); r.skip(t); r.skip((4 - t % 4) % 4)
                var child: String? = null
                repeat(r.u32().toInt()) {
                    val tag = r.u32(); val x = r.part(r.u32().toInt())
                    if (tag == 0x49534F06L) runCatching { x.u8(); repeat(x.u8()) { val c = x.u32(); val y = x.part(x.u8()); if (c == 0x49534F50L) { y.skip(4); y.skip(2); y.skip(2); child = hex(y.part(y.u8()).rest()) } } }
                }
                r.skip(r.u16())
                child?.let { names[it] = (if (kind == "srg") null else key) to parts.joinToString("/") }
            }
            at += 12 + length
        }
    }

    private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }

    private class Bytes(private val b: ByteArray, from: Int, private val end: Int = b.size) {
        private val zero = from
        private var p = from
        val at get() = p - zero
        val left get() = end - p
        fun u8(): Int { if (p >= end) throw IOException("short"); return b[p++].toInt() and 255 }
        fun u16() = (u8() shl 8) or u8()
        fun u32() = (u16().toLong() shl 16) or u16().toLong()
        fun skip(n: Int) { if (n < 0 || n > left) throw IOException("short"); p += n }
        fun part(n: Int): Bytes { if (n < 0 || n > left) throw IOException("short"); return Bytes(b, p, p + n).also { p += n } }
        fun rest(): ByteArray = b.copyOfRange(p, end).also { p = end }
        fun copy() = Bytes(b, p, end)
    }

    /** Looks for whole ZIP archives in a plain row of bytes. */
    private class Pipe(private val scratch: (Long) -> Blocks) {
        private var f: Blocks? = null
        private var size = 0L; private var open = -1L
        private val last = ByteArray(4); private var seen = 0L
        private var tail = -1; private val end = ByteArray(22)
        private val found = ArrayList<Triple<Blocks, Long, Long>>()
        private val hold = ByteArray(1 shl 16); private var held = 0

        fun add(b: ByteArray, off: Int, len: Int) { for (k in off until off + len) one(b[k]) }

        private fun one(c: Byte) {
            last[0] = last[1]; last[1] = last[2]; last[2] = last[3]; last[3] = c; seen++
            if (open < 0) { if (sign(3, 4)) { open = size; byteArrayOf(0x50, 0x4B, 3, 4).forEach(::store) }; return }
            store(c)
            if (tail >= 0) {
                if (tail < 22) end[tail] = c
                tail++
                val note = if (tail >= 22) (end[20].toInt() and 255) or ((end[21].toInt() and 255) shl 8) else 0
                if (tail >= 22 && tail == 22 + note) { flush(); found += Triple(f!!, open, size - open); open = -1; tail = -1 }
            } else if (sign(5, 6)) { tail = 4 }
            if (size - open > MAX) lost()
        }

        private fun sign(a: Int, z: Int) = seen >= 4 && last[0].toInt() == 0x50 && last[1].toInt() == 0x4B && last[2].toInt() == a && last[3].toInt() == z
        private fun store(c: Byte) { hold[held++] = c; size++; if (held == hold.size) flush() }
        private fun flush() { if (held > 0) { (f ?: scratch(0).also { f = it }).write(size - held, hold, 0, held); held = 0 } }
        /** Bytes are missing: the archive that was open cannot be whole. */
        fun lost() { if (open >= 0) { flush(); size = open; held = 0; open = -1; tail = -1 }; seen = 0 }
        fun drop() { found.clear(); open = -1 }
        fun files(): List<Triple<Blocks, Long, Long>> = found.filter { (b, at, n) -> runCatching { com.powerfast.core.unique.ZipList.read(object : com.powerfast.core.unique.RangeReader { override val size = n; override fun open(from: Long, length: Long): InputStream = java.io.ByteArrayInputStream(b.bytes(at + from, length.toInt())) }).items.isNotEmpty() }.getOrDefault(false) }
        private companion object { const val MAX = 4L shl 30 }
    }

    companion object {
        private val TABLE = IntArray(256) { n -> var c = n shl 24; repeat(8) { c = if (c < 0) (c shl 1) xor 0x04C11DB7 else c shl 1 }; c }
        fun crc(d: ByteArray): Int { var c = -1; for (x in d) c = (c shl 8) xor TABLE[((c ushr 24) xor x.toInt()) and 255]; return c }
    }
}
