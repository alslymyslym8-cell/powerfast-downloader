package com.powerfast.core.unique

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.security.MessageDigest

/**
 * R12: a proof that a file existed at a certain time, in the open OpenTimestamps format (.ots). Only a salted hash
 * leaves the phone. Public servers put it into the Bitcoin chain some hours later; [upgrade] then completes the proof.
 */
class TimeProof private constructor(val sha256: ByteArray, private val root: Node) {
    private sealed interface Step
    private class Op(val tag: Int, val arg: ByteArray?, val next: Node) : Step
    private class Claim(val tag: ByteArray, val payload: ByteArray) : Step
    private class Node(val msg: ByteArray, val steps: MutableList<Step> = ArrayList())

    class Waiting internal constructor(val server: String, val commitment: ByteArray) {
        val url: String get() = "${server.trimEnd('/')}/timestamp/${commitment.joinToString("") { "%02x".format(it) }}"
    }

    private fun claims(n: Node = root): List<Pair<Node, Claim>> = n.steps.flatMap { if (it is Claim) listOf(n to it) else claims((it as Op).next) }

    /** Servers that hold a part of the proof which is not in the chain yet. */
    fun waiting(): List<Waiting> = claims().filter { it.second.tag.contentEquals(PENDING) }
        .map { (n, c) -> Waiting(String(In(c.payload).bytes(1000), Charsets.UTF_8), n.msg) }.filter { w -> SERVERS.any { w.server.trimEnd('/') == it } || Regex("https://[a-z0-9.-]+\\.(?:opentimestamps\\.org|eternitywall\\.com|catallaxy\\.com)").matches(w.server.trimEnd('/')) }

    /** Bitcoin block heights that confirm the time; empty while the proof is still waiting. */
    fun blocks(): List<Long> = claims().filter { it.second.tag.contentEquals(BITCOIN) }.map { In(it.second.payload).number() }

    /** Adds the answer of [w]'s server to the proof. */
    fun upgrade(w: Waiting, answer: ByteArray) {
        val node = claims().firstOrNull { it.first.msg.contentEquals(w.commitment) && it.second.tag.contentEquals(PENDING) }?.first ?: return
        val more = In(answer).node(node.msg, 0)
        if (more.steps.isEmpty()) return
        node.steps.removeAll { it is Claim && it.tag.contentEquals(PENDING) }
        node.steps.addAll(more.steps)
    }

    fun toBytes(): ByteArray = ByteArrayOutputStream().also { o ->
        o.write(MAGIC); o.write(1); o.write(SHA256); o.write(sha256); write(o, root)
    }.toByteArray()

    private fun write(o: ByteArrayOutputStream, n: Node) {
        n.steps.forEachIndexed { i, s ->
            if (i < n.steps.size - 1) o.write(0xFF)
            when (s) {
                is Claim -> { o.write(0); o.write(s.tag); varBytes(o, s.payload) }
                is Op -> { o.write(s.tag); s.arg?.let { varBytes(o, it) }; write(o, s.next) }
            }
        }
    }

    private class In(val b: ByteArray) {
        var p = 0
        fun byte(): Int = if (p < b.size) b[p++].toInt() and 0xFF else throw IOException("the time proof ends early")
        fun number(): Long { var v = 0L; var s = 0; while (true) { val x = byte(); v = v or ((x.toLong() and 0x7F) shl s); if (x and 0x80 == 0) return v; s += 7; if (s > 56) throw IOException("damaged time proof") } }
        fun take(n: Int): ByteArray { if (n < 0 || p + n > b.size) throw IOException("the time proof ends early"); return b.copyOfRange(p, p + n).also { p += n } }
        fun bytes(max: Int): ByteArray { val n = number(); if (n > max) throw IOException("damaged time proof"); return take(n.toInt()) }

        fun node(msg: ByteArray, depth: Int): Node {
            if (depth > 256 || msg.size > 4096) throw IOException("damaged time proof")
            val n = Node(msg)
            while (true) {
                var tag = byte()
                val more = tag == 0xFF
                if (more) tag = byte()
                n.steps += step(tag, msg, depth)
                if (!more) return n
            }
        }

        private fun step(tag: Int, msg: ByteArray, depth: Int): Step {
            if (tag == 0) return Claim(take(8), bytes(8192))
            val arg = if (tag == APPEND || tag == PREPEND) bytes(4096) else null
            return Op(tag, arg, node(apply(tag, arg, msg), depth + 1))
        }
    }

    companion object {
        /** Public calendar servers; the proof works when one of them answers. */
        val SERVERS = listOf("https://a.pool.opentimestamps.org", "https://b.pool.opentimestamps.org", "https://a.pool.eternitywall.com")
        private val MAGIC = byteArrayOf(0) + "OpenTimestamps".toByteArray() + byteArrayOf(0, 0) + "Proof".toByteArray() + byteArrayOf(0, 0xbf.toByte(), 0x89.toByte(), 0xe2.toByte(), 0xe8.toByte(), 0x84.toByte(), 0xe8.toByte(), 0x92.toByte(), 0x94.toByte())
        private val PENDING = hex("83dfe30d2ef90c8e")
        private val BITCOIN = hex("0588960d73d71901")
        private const val APPEND = 0xF0
        private const val PREPEND = 0xF1
        private const val SHA256 = 0x08

        private fun hex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        private fun sha(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b)
        private fun varBytes(o: ByteArrayOutputStream, b: ByteArray) { var n = b.size; while (n > 127) { o.write(n and 0x7F or 0x80); n = n ushr 7 }; o.write(n); o.write(b) }

        private fun apply(tag: Int, arg: ByteArray?, m: ByteArray): ByteArray = when (tag) {
            APPEND -> m + arg!!
            PREPEND -> arg!! + m
            SHA256 -> sha(m)
            0x02 -> MessageDigest.getInstance("SHA-1").digest(m)
            else -> throw IOException("the time proof uses an unknown step ($tag)")
        }

        /** What is sent to the servers for a file: its hash mixed with [salt], so they cannot recognise the file. */
        fun commitment(sha256: ByteArray, salt: ByteArray): ByteArray = sha(sha256 + salt)

        /** Builds the proof from the servers' [answers] to [commitment]. */
        fun create(sha256: ByteArray, salt: ByteArray, answers: List<ByteArray>): TimeProof {
            require(sha256.size == 32 && salt.size == 16)
            val c = Node(commitment(sha256, salt))
            answers.forEach { a -> runCatching { In(a).node(c.msg, 0) }.getOrNull()?.let { c.steps += it.steps } }
            if (c.steps.isEmpty()) throw IOException("no time server gave a usable answer")
            return TimeProof(sha256, Node(sha256, mutableListOf(Op(APPEND, salt, Node(sha256 + salt, mutableListOf(Op(SHA256, null, c)))))))
        }

        fun parse(b: ByteArray): TimeProof {
            if (b.size < MAGIC.size + 34 || !b.copyOf(MAGIC.size).contentEquals(MAGIC)) throw IOException("not a time proof")
            val i = In(b).apply { p = MAGIC.size }
            if (i.byte() != 1 || i.byte() != SHA256) throw IOException("unsupported time proof")
            val h = i.take(32)
            return TimeProof(h, i.node(h, 0))
        }
    }
}
