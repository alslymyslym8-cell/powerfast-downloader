package com.powerfast.core.unique

import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import java.io.DataInputStream
import java.io.IOException
import java.io.InputStream
import java.math.BigInteger
import java.security.AlgorithmParameters
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.interfaces.ECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.ECPoint
import java.security.spec.ECPublicKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * R30: transfers between phones are locked from end to end. The key comes from a classic exchange (P-256), from ML-KEM
 * and from the code on the ticket, which never goes over the network; all three would have to be broken.
 */
object Sealed {
    const val CHUNK = 64 * 1024
    const val TAG = 16
    private val random = SecureRandom()

    /** The public name of an offer; the code itself cannot be found from it. */
    fun door(code: String): String = hash("door".toByteArray(), code.toByteArray()).take(12).joinToString("") { "%02x".format(it) }

    private fun hash(vararg p: ByteArray) = MessageDigest.getInstance("SHA-256").apply { p.forEach { update(java.nio.ByteBuffer.allocate(4).putInt(it.size).array()); update(it) } }.digest()
    private fun mac(code: String, vararg p: ByteArray): ByteArray = Mac.getInstance("HmacSHA256").run { init(SecretKeySpec(code.toByteArray(), "HmacSHA256")); doFinal(hash(*p)) }

    private fun pair() = KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1"), random) }.generateKeyPair()
    private fun fixed(n: BigInteger) = n.toByteArray().let { b -> ByteArray(32).also { o -> val k = minOf(32, b.size); b.copyInto(o, 32 - k, b.size - k) } }
    private fun bytes(k: ECPublicKey) = fixed(k.w.affineX) + fixed(k.w.affineY)

    private fun agree(own: java.security.KeyPair, other: ByteArray): ByteArray {
        val spec = AlgorithmParameters.getInstance("EC").apply { init(ECGenParameterSpec("secp256r1")) }.getParameterSpec(ECParameterSpec::class.java)
        val x = BigInteger(1, other.copyOf(32)); val y = BigInteger(1, other.copyOfRange(32, 64))
        val p = (spec.curve.field as java.security.spec.ECFieldFp).p
        // A point beside the curve would give parts of the key away.
        if (x >= p || y >= p || (y * y - (x * x * x + spec.curve.a * x + spec.curve.b)).mod(p) != BigInteger.ZERO) throw IOException("damaged key")
        val pub = KeyFactory.getInstance("EC").generatePublic(ECPublicKeySpec(ECPoint(x, y), spec))
        return KeyAgreement.getInstance("ECDH").run { init(own.private); doPhase(pub, true); generateSecret() }
    }

    class Session(key: ByteArray) {
        val id: String = hash("id".toByteArray(), key).take(8).joinToString("") { "%02x".format(it) }
        private val key = SecretKeySpec(hash("data".toByteArray(), key), "AES")
        private fun cipher(mode: Int, n: Long) = Cipher.getInstance("AES/GCM/NoPadding").apply { init(mode, key, GCMParameterSpec(128, java.nio.ByteBuffer.allocate(12).putInt(0).putLong(n).array())) }
        fun lock(n: Long, b: ByteArray, size: Int): ByteArray = cipher(Cipher.ENCRYPT_MODE, n).doFinal(b, 0, size)
        fun open(n: Long, b: ByteArray, size: Int): ByteArray = try { cipher(Cipher.DECRYPT_MODE, n).doFinal(b, 0, size) } catch (e: java.security.GeneralSecurityException) { throw IOException("the data was changed on the way") }
    }

    private const val ASK = 64 + Kem.PUBLIC
    private const val ANSWER = 64 + Kem.CIPHER

    class Asker(private val code: String) {
        private val ec = pair()
        private val kem = Kem.keys(random)
        private val body = bytes(ec.public as ECPublicKey) + kem.public
        val message: ByteArray = body + mac(code, "ask".toByteArray(), body)

        fun finish(answer: ByteArray): Session {
            if (answer.size != ANSWER + 32) throw IOException("unknown answer")
            val a = answer.copyOf(ANSWER)
            if (!MessageDigest.isEqual(mac(code, "answer".toByteArray(), body, a), answer.copyOfRange(ANSWER, answer.size))) throw IOException("the other phone does not know the code")
            return Session(hash(agree(ec, a.copyOf(64)), Kem.unwrap(kem.secret, a.copyOfRange(64, ANSWER)), code.toByteArray(), body, a))
        }
    }

    /** The answer for the other phone and the session, or null when it does not know the code. */
    fun answer(code: String, ask: ByteArray): Pair<ByteArray, Session>? {
        if (ask.size != ASK + 32) return null
        val body = ask.copyOf(ASK)
        if (!MessageDigest.isEqual(mac(code, "ask".toByteArray(), body), ask.copyOfRange(ASK, ask.size))) return null
        val ec = pair()
        val (c, s) = Kem.wrap(body.copyOfRange(64, ASK), random)
        val a = bytes(ec.public as ECPublicKey) + c
        return (a + mac(code, "answer".toByteArray(), body, a)) to Session(hash(agree(ec, body.copyOf(64)), s, code.toByteArray(), body, a))
    }
}

/** The receiving side: looks like a normal web server to the download engine and unlocks what arrives. */
class SealedTransport(private val inner: Transport, private val ticket: Ticket, private val root: String) : Transport {
    private var session: Sealed.Session? = null

    @Synchronized
    private fun session(): Sealed.Session = session ?: run {
        val a = Sealed.Asker(ticket.code)
        inner.newCall(TransportRequest("$root/k", post = a.message)).execute().use { r ->
            if (r.code != 200) throw IOException("HTTP ${r.code}")
            a.finish(DataInputStream(r.body).let { i -> ByteArray(64 + Kem.CIPHER + 32).also(i::readFully) })
        }.also { session = it }
    }

    fun hello() { session() }

    override fun newCall(request: TransportRequest): TransportCall = object : TransportCall {
        @Volatile private var call: TransportCall? = null
        @Volatile private var cancelled = false

        override fun execute(): TransportResponse {
            val from = request.rangeStart ?: 0
            val to = minOf(request.rangeEndInclusive ?: Long.MAX_VALUE, ticket.size - 1)
            val head = mapOf("Content-Type" to listOf("application/octet-stream"), "Accept-Ranges" to listOf("bytes"), "ETag" to listOf("\"${Sealed.door(ticket.code)}\""))
            if (from > to) return TransportResponse(416, "http/1.1", head + ("Content-Range" to listOf("bytes */${ticket.size}")), ByteArray(0).inputStream(), {}, request.url)
            var s = session()
            fun ask(): TransportResponse { val c = inner.newCall(TransportRequest("$root/s/${s.id}/${from / Sealed.CHUNK}-${to / Sealed.CHUNK}")); call = c; if (cancelled) throw IOException("cancelled"); return c.execute() }
            var r = ask()
            if (r.code == 410) { r.close(); synchronized(this@SealedTransport) { if (session === s) session = null }; s = session(); r = ask() }
            if (r.code != 200) { r.close(); return TransportResponse(r.code, "http/1.1", emptyMap(), ByteArray(0).inputStream(), {}, request.url) }
            val length = head + ("Content-Length" to listOf("${to - from + 1}"))
            val ranged = request.rangeStart != null
            return TransportResponse(if (ranged) 206 else 200, "http/1.1", if (ranged) length + ("Content-Range" to listOf("bytes $from-$to/${ticket.size}")) else length, Plain(r.body, s, from, to), r, request.url)
        }

        override fun cancel() { cancelled = true; call?.cancel() }
    }

    private inner class Plain(private val i: InputStream, private val s: Sealed.Session, from: Long, private val to: Long) : InputStream() {
        private var pos = from
        private var chunk = ByteArray(0)
        private var at = 0
        private val buf = ByteArray(Sealed.CHUNK + Sealed.TAG)

        override fun read(): Int { val b = ByteArray(1); return if (read(b, 0, 1) < 0) -1 else b[0].toInt() and 255 }
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (pos > to) return -1
            if (len == 0) return 0
            if (at >= chunk.size) {
                val n = pos / Sealed.CHUNK
                val size = minOf(Sealed.CHUNK.toLong(), ticket.size - n * Sealed.CHUNK).toInt() + Sealed.TAG
                var k = 0
                while (k < size) { val x = i.read(buf, k, size - k); if (x < 0) throw IOException("the connection ended early"); k += x }
                chunk = s.open(n, buf, size)
                at = (pos % Sealed.CHUNK).toInt()
            }
            val n = minOf(len.toLong(), (chunk.size - at).toLong(), to - pos + 1).toInt()
            chunk.copyInto(b, off, at, at + n)
            at += n; pos += n
            return n
        }
    }
}
