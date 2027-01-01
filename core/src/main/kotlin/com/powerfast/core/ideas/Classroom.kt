package com.powerfast.core.ideas

import com.powerfast.core.unique.Blocks
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Idea 20: one phone sends, a whole room receives, and the air is used once. The file goes out in groups of [GROUP]
 * packets. Phones lose different packets; a repair packet is a mix of its whole group, so the same one repair packet
 * helps every phone, whichever packet that phone lost. Any [GROUP] packets of a group are enough.
 */
object Classroom {
    const val PART = 1024
    const val GROUP = 64
    private const val MAX_INDEX = 256

    /** Where packets go: a multicast address on a phone, a list in a test. */
    interface Air : AutoCloseable {
        /** To everybody. */
        fun shout(b: ByteArray)
        /** To the one phone that sends the file. */
        fun tell(b: ByteArray)
        /** The next packet, or null after [timeoutMs]. */
        fun hear(timeoutMs: Int): ByteArray?
    }

    data class Info(val name: String, val size: Long, val sha256: String) { val groups: Int get() = ((size + GROUP.toLong() * PART - 1) / (GROUP.toLong() * PART)).toInt() }

    /** Parts of group [g]; the last one is smaller. */
    private fun parts(i: Info, g: Int): Int = if (g < i.groups - 1) GROUP else (((i.size - g.toLong() * GROUP * PART) + PART - 1) / PART).toInt()

    // ---- packets: type 1, lesson 8, group 4, index 2, then sealed content ----

    private const val DATA = 1; private const val CARD = 2; private const val WISH = 3

    private class Seal(code: String) {
        private val key = SecretKeySpec(Mac.getInstance("HmacSHA256").run { init(SecretKeySpec(code.toByteArray(), "HmacSHA256")); doFinal("classroom".toByteArray()) }, "AES")
        private val random = SecureRandom()

        /** The head is never used twice for data; cards and wishes carry a random number instead of a place. */
        fun pack(type: Int, lesson: Long, a: Int, b: Int, body: ByteArray): ByteArray {
            val x = if (type == DATA) a else random.nextInt(); val y = if (type == DATA) b else random.nextInt(65536)
            val head = ByteBuffer.allocate(HEAD).put(type.toByte()).putLong(lesson).putInt(x).putShort(y.toShort()).array()
            return head + cipher(Cipher.ENCRYPT_MODE, head).doFinal(body)
        }

        fun open(p: ByteArray): Packet? {
            if (p.size < HEAD + 16) return null
            val h = ByteBuffer.wrap(p); val type = h.get().toInt(); val lesson = h.long; val a = h.int; val b = h.short.toInt() and 0xFFFF
            return try { Packet(type, lesson, a, b, cipher(Cipher.DECRYPT_MODE, p.copyOf(HEAD)).doFinal(p, HEAD, p.size - HEAD)) } catch (e: java.security.GeneralSecurityException) { null }
        }

        private fun cipher(mode: Int, head: ByteArray): Cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            // 15 bytes of head become the 12 bytes of the nonce through a hash.
            init(mode, key, GCMParameterSpec(128, MessageDigest.getInstance("SHA-256").digest(head).copyOf(12)))
            updateAAD(head)
        }
    }

    private class Packet(val type: Int, val lesson: Long, val a: Int, val b: Int, val body: ByteArray)
    private const val HEAD = 15

    // ---- arithmetic in a field of 256 numbers ----

    private val EXP = IntArray(512); private val LOG = IntArray(256)
    init { var x = 1; for (i in 0 until 255) { EXP[i] = x; LOG[x] = i; x = x shl 1; if (x > 255) x = x xor 0x11D }; for (i in 255 until 512) EXP[i] = EXP[i - 255] }
    private fun inv(a: Int) = EXP[255 - LOG[a]]
    private fun mul(a: Int, b: Int) = if (a == 0 || b == 0) 0 else EXP[LOG[a] + LOG[b]]
    private fun addTimes(into: ByteArray, from: ByteArray, f: Int) {
        if (f == 0) return
        val lf = LOG[f]
        for (i in into.indices) { val v = from[i].toInt() and 255; if (v != 0) into[i] = (into[i].toInt() xor EXP[lf + LOG[v]]).toByte() }
    }

    /** How part [i] is mixed into repair packet [index]; every square of this table can be solved (Cauchy). */
    private fun mix(index: Int, i: Int) = inv(index xor i)

    private fun part(f: Blocks, i: Info, g: Int, k: Int): ByteArray {
        val at = (g.toLong() * GROUP + k) * PART
        val b = ByteArray(PART); var n = 0; val want = minOf(PART.toLong(), i.size - at).toInt()
        while (n < want) { val x = f.read(at + n, b, n, want - n); if (x < 0) throw IOException("the file became shorter"); n += x }
        return b
    }

    data class Progress(val round: Int, val sentBytes: Long, val listeners: Int, val finished: Int)

    class Sender(private val info: Info, private val file: Blocks, code: String, private val air: Air, private val bytesPerSecond: Long = 1_500_000, private val now: () -> Long = System::currentTimeMillis, private val sleep: (Long) -> Unit = { Thread.sleep(it) }) {
        private val seal = Seal(code)
        private val lesson = SecureRandom().nextLong()
        private val next = IntArray(info.groups) { GROUP }
        private val card = ByteArrayOutputStream().also { o -> DataOutputStream(o).run { writeUTF(info.name.take(80)); writeLong(info.size); writeUTF(info.sha256) } }.toByteArray()
        private val phones = HashMap<Long, Boolean>()
        private var sent = 0L
        private var began = 0L; private var paced = 0L
        private var rate = bytesPerSecond

        init { require(info.size > 0 && info.groups < 4_000_000) }

        private fun shout(b: ByteArray) {
            air.shout(b); sent += b.size; paced += b.size
            val ahead = paced * 1000 / rate - (now() - began)
            if (ahead > 15) sleep(ahead)
        }

        /** Runs until everybody who ever answered has the file and nobody new came for a while, or [stop]. */
        fun run(idleMs: Long = 20_000, stop: () -> Boolean = { false }, onProgress: (Progress) -> Unit = {}) {
            began = now()
            var round = 0
            fun tell() = onProgress(Progress(round, sent, phones.size, phones.count { it.value }))
            fun card() = shout(seal.pack(CARD, lesson, 0, 0, card))
            card()
            for (g in 0 until info.groups) {
                if (stop()) return
                for (k in 0 until parts(info, g)) shout(seal.pack(DATA, lesson, g, k, part(file, info, g, k)))
                repeat(2) { repair(g) }
                if (g % 8 == 0) { card(); tell() }
            }
            var quiet = now()
            while (!stop()) {
                round++
                card()
                // What is missing where; for one group the phone with most holes decides.
                val wishes = HashMap<Int, Int>()
                val until = now() + 600
                while (now() < until) {
                    val p = air.hear(100)?.let(seal::open) ?: continue
                    if (p.type != WISH || p.lesson != lesson) continue
                    runCatching {
                        val d = DataInputStream(ByteArrayInputStream(p.body)); val phone = d.readLong(); val left = d.readInt()
                        phones[phone] = left == 0
                        quiet = if (left == 0) quiet else now()
                        repeat(d.readUnsignedShort()) { val g = d.readInt(); val n = d.readUnsignedByte(); if (g in 0 until info.groups) wishes.merge(g, n) { a, b -> maxOf(a, b) } }
                    }
                }
                tell()
                if (wishes.isEmpty() && now() - quiet > idleMs) return
                // Half of everything lost: the air cannot carry this much.
                if (wishes.size > 20 && wishes.values.average() > GROUP / 2) rate = maxOf(bytesPerSecond / 8, rate * 2 / 3)
                began = now(); paced = 0
                for ((g, n) in wishes.toSortedMap()) { if (stop()) return; repeat(n + (if (round > 2) n / 4 + 1 else 0)) { repair(g) } }
            }
        }

        private fun repair(g: Int) {
            val n = parts(info, g)
            val index = next[g]
            next[g] = if (index + 1 >= MAX_INDEX) 0 else index + 1
            // After all repair packets were used, the parts themselves come again.
            if (index < GROUP) { if (index < n) shout(seal.pack(DATA, lesson, g, index, part(file, info, g, index))) else { next[g] = GROUP; repair(g) }; return }
            val b = ByteArray(PART)
            for (k in 0 until n) addTimes(b, part(file, info, g, k), mix(index, k))
            shout(seal.pack(DATA, lesson, g, index, b))
        }
    }

    class Receiver(code: String, private val air: Air, private val file: Blocks, private val now: () -> Long = System::currentTimeMillis) {
        private val seal = Seal(code)
        private val me = SecureRandom().nextLong()
        private var lesson = 0L
        private var have: Array<java.util.BitSet> = emptyArray()
        private var extra: Array<HashMap<Int, ByteArray>?> = emptyArray()
        private var ready = java.util.BitSet()
        private var lastGroup = 0
        @Volatile var info: Info? = null
            private set
        val done: Float get() = info?.let { ready.cardinality().toFloat() / it.groups } ?: 0f

        /** Listens until the file is complete and its fingerprint is right. Packets before the first card are missed and asked for later. */
        fun run(space: (Info) -> Unit = {}, stop: () -> Boolean = { false }, onProgress: (Float) -> Unit = {}): Info {
            var asked = now(); var heard = now()
            while (!stop()) {
                val p = air.hear(200)?.let(seal::open)
                val t = now()
                if (p != null && p.type == CARD) {
                    heard = t
                    if (info == null) {
                        val d = DataInputStream(ByteArrayInputStream(p.body))
                        val i = Info(com.powerfast.core.util.FileNames.sanitize(d.readUTF()), d.readLong(), d.readUTF())
                        if (i.size <= 0 || i.groups <= 0) throw IOException("damaged offer")
                        space(i)
                        lesson = p.lesson; have = Array(i.groups) { java.util.BitSet(GROUP) }; extra = arrayOfNulls(i.groups); info = i
                    }
                } else if (p != null && p.type == DATA && info != null && p.lesson == lesson) {
                    heard = t
                    take(p)
                    onProgress(done)
                }
                val i = info
                if (i != null && ready.cardinality() == i.groups) {
                    repeat(4) { wish(i); Thread.sleep(20) }
                    if (hash(i) != i.sha256) throw IOException("the file is not the same as on the other phone")
                    return i
                }
                // Asks only when the sender is past the groups with holes; not all phones at the same moment.
                if (i != null && t - asked > 700 + (me and 255) && (t - heard > 150 || lastGroup >= i.groups - 1 || p?.type == CARD)) { asked = t; wish(i) }
                if (t - heard > 60_000) throw IOException("the other phone is silent")
            }
            throw IOException("stopped")
        }

        private fun take(p: Packet) {
            val i = info!!; val g = p.a
            if (g !in 0 until i.groups || p.b >= MAX_INDEX || p.body.size != PART) return
            lastGroup = maxOf(lastGroup, g)
            if (ready[g]) return
            val n = parts(i, g)
            if (p.b < GROUP) { if (p.b >= n || have[g][p.b]) return; store(i, g, p.b, p.body); have[g].set(p.b) } else (extra[g] ?: HashMap<Int, ByteArray>().also { extra[g] = it })[p.b] = p.body
            val missing = n - have[g].cardinality()
            if (missing > 0 && missing > (extra[g]?.size ?: 0)) return
            if (missing > 0) solve(i, g, n)
            extra[g] = null
            ready.set(g)
        }

        private fun store(i: Info, g: Int, k: Int, b: ByteArray) { val at = (g.toLong() * GROUP + k) * PART; file.write(at, b, 0, minOf(PART.toLong(), i.size - at).toInt()) }

        private fun solve(i: Info, g: Int, n: Int) {
            val holes = (0 until n).filter { !have[g][it] }
            val rows = extra[g]!!.entries.take(holes.size).map { it.key to it.value.clone() }
            val m = Array(rows.size) { r -> IntArray(holes.size) { mix(rows[r].first, holes[it]) } }
            for (k in 0 until n) if (have[g][k]) { val b = part(file, i, g, k); rows.forEach { (x, d) -> addTimes(d, b, mix(x, k)) } }
            for (c in holes.indices) {
                val r = (c until rows.size).first { m[it][c] != 0 }
                if (r != c) { val t = m[r]; m[r] = m[c]; m[c] = t; java.util.Collections.swap(rows as MutableList<*>, r, c) }
                val f = inv(m[c][c])
                for (x in holes.indices) m[c][x] = mul(m[c][x], f)
                val d = rows[c].second; for (x in d.indices) d[x] = mul(d[x].toInt() and 255, f).toByte()
                for (o in rows.indices) if (o != c && m[o][c] != 0) { val q = m[o][c]; for (x in holes.indices) m[o][x] = m[o][x] xor mul(q, m[c][x]); addTimes(rows[o].second, d, q) }
            }
            holes.forEachIndexed { c, k -> store(i, g, k, rows[c].second); have[g].set(k) }
        }

        private fun wish(i: Info) {
            val o = ByteArrayOutputStream(); val d = DataOutputStream(o)
            val open = (0 until i.groups).asSequence().filter { !ready[it] }.take(200).toList()
            d.writeLong(me); d.writeInt(i.groups - ready.cardinality()); d.writeShort(open.size)
            for (g in open) { d.writeInt(g); d.writeByte(parts(i, g) - have[g].cardinality() - (extra[g]?.size ?: 0)) }
            air.tell(seal.pack(WISH, lesson, 0, 0, o.toByteArray()))
        }

        private fun hash(i: Info): String {
            val h = MessageDigest.getInstance("SHA-256"); val b = ByteArray(256 * 1024); var at = 0L
            while (at < i.size) { val n = file.read(at, b, 0, minOf(b.size.toLong(), i.size - at).toInt()); if (n < 0) break; h.update(b, 0, n); at += n }
            return h.digest().joinToString("") { "%02x".format(it) }
        }
    }
}
