package com.powerfast.core.unique

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * R30: ML-KEM-768 (FIPS 203), a key exchange that later quantum computers are not expected to break. It is only used
 * together with a classic exchange and the secret code of the ticket, so it can add protection but never take any away.
 */
object Kem {
    private const val N = 256
    private const val Q = 3329
    private const val K = 3
    const val PUBLIC = 384 * K + 32
    const val SECRET = 768 * K + 96
    const val CIPHER = 32 * (10 * K + 4)

    private val ZETA = IntArray(128).also { z -> for (i in 0 until 128) { var r = 1; val e = Integer.reverse(i) ushr 25; repeat(e) { r = r * 17 % Q }; z[i] = r } }
    private val GAMMA = IntArray(128) { i -> var r = 1; repeat(2 * (Integer.reverse(i) ushr 25) + 1) { r = r * 17 % Q }; r }

    class Keys(val public: ByteArray, val secret: ByteArray)

    fun keys(random: SecureRandom): Keys = keys(ByteArray(32).also(random::nextBytes), ByteArray(32).also(random::nextBytes))

    internal fun keys(d: ByteArray, z: ByteArray): Keys {
        val g = Keccak.sha3(512, d + K.toByte())
        val rho = g.copyOf(32); val sigma = g.copyOfRange(32, 64)
        val a = matrix(rho)
        val s = Array(K) { ntt(noise(sigma, it)) }
        val e = Array(K) { ntt(noise(sigma, K + it)) }
        val t = Array(K) { i -> e[i].also { r -> for (j in 0 until K) addTo(r, mul(a[i][j], s[j])) } }
        val pub = t.map { pack(it, 12) }.reduce(ByteArray::plus) + rho
        return Keys(pub, s.map { pack(it, 12) }.reduce(ByteArray::plus) + pub + Keccak.sha3(256, pub) + z)
    }

    /** The message for the owner of [public] and the shared secret. */
    fun wrap(public: ByteArray, random: SecureRandom): Pair<ByteArray, ByteArray> = wrap(public, ByteArray(32).also(random::nextBytes))

    internal fun wrap(public: ByteArray, m: ByteArray): Pair<ByteArray, ByteArray> {
        require(public.size == PUBLIC) { "damaged key" }
        for (i in 0 until K) require(pack(unpack(public, 384 * i, 12), 12).contentEquals(public.copyOfRange(384 * i, 384 * i + 384))) { "damaged key" }
        val g = Keccak.sha3(512, m + Keccak.sha3(256, public))
        return encrypt(public, m, g.copyOfRange(32, 64)) to g.copyOf(32)
    }

    fun unwrap(secret: ByteArray, c: ByteArray): ByteArray {
        require(secret.size == SECRET && c.size == CIPHER) { "damaged message" }
        val s = Array(K) { unpack(secret, 384 * it, 12) }
        val pub = secret.copyOfRange(384 * K, 384 * K + PUBLIC)
        val h = secret.copyOfRange(SECRET - 64, SECRET - 32); val z = secret.copyOfRange(SECRET - 32, SECRET)
        val u = Array(K) { i -> ntt(unpack(c, 320 * i, 10).also { p -> for (k in 0 until N) p[k] = open(p[k], 10) }) }
        val v = unpack(c, 320 * K, 4).also { p -> for (k in 0 until N) p[k] = open(p[k], 4) }
        val w = IntArray(N).also { r -> for (i in 0 until K) addTo(r, mul(s[i], u[i])) }
        back(w)
        val m = pack(IntArray(N) { shut((v[it] - w[it] + Q) % Q, 1) }, 1)
        val g = Keccak.sha3(512, m + h)
        // A wrong message gives a secret that only looks right, so nothing is learned from trying.
        return if (MessageDigest.isEqual(encrypt(pub, m, g.copyOfRange(32, 64)), c)) g.copyOf(32) else Keccak.shake(256, z + c, 32)
    }

    private fun encrypt(pub: ByteArray, m: ByteArray, r: ByteArray): ByteArray {
        val t = Array(K) { unpack(pub, 384 * it, 12) }
        val a = matrix(pub.copyOfRange(384 * K, PUBLIC))
        val y = Array(K) { ntt(noise(r, it)) }
        val u = Array(K) { i ->
            val p = IntArray(N); for (j in 0 until K) addTo(p, mul(a[j][i], y[j]))
            back(p); addTo(p, noise(r, K + i)); p
        }
        val v = IntArray(N); for (i in 0 until K) addTo(v, mul(t[i], y[i]))
        back(v); addTo(v, noise(r, 2 * K)); addTo(v, unpack(m, 0, 1).also { p -> for (k in 0 until N) p[k] = open(p[k], 1) })
        return u.map { p -> pack(IntArray(N) { shut(p[it], 10) }, 10) }.reduce(ByteArray::plus) + pack(IntArray(N) { shut(v[it], 4) }, 4)
    }

    private fun shut(x: Int, d: Int) = ((x.toLong() * (1 shl d) * 2 + Q) / (2 * Q)).toInt() and ((1 shl d) - 1)
    private fun open(y: Int, d: Int) = (y * Q + (1 shl (d - 1))) shr d
    private fun addTo(a: IntArray, b: IntArray) { for (i in 0 until N) a[i] = (a[i] + b[i]) % Q }

    private fun matrix(rho: ByteArray) = Array(K) { i -> Array(K) { j -> uniform(rho + byteArrayOf(j.toByte(), i.toByte())) } }

    private fun uniform(seed: ByteArray): IntArray {
        val b = Keccak.shake(128, seed, 168 * 8)
        val o = IntArray(N); var n = 0; var p = 0
        while (n < N) {
            check(p + 3 <= b.size) // 1344 bytes are always enough in practice
            val x = b[p].toInt() and 255; val y = b[p + 1].toInt() and 255; val z = b[p + 2].toInt() and 255
            val d1 = x or ((y and 15) shl 8); val d2 = (y shr 4) or (z shl 4)
            if (d1 < Q) o[n++] = d1
            if (d2 < Q && n < N) o[n++] = d2
            p += 3
        }
        return o
    }

    private fun noise(seed: ByteArray, n: Int): IntArray {
        val b = Keccak.shake(256, seed + n.toByte(), 128)
        fun bit(i: Int) = b[i shr 3].toInt() shr (i and 7) and 1
        return IntArray(N) { (bit(4 * it) + bit(4 * it + 1) - bit(4 * it + 2) - bit(4 * it + 3) + Q) % Q }
    }

    private fun ntt(f: IntArray): IntArray {
        var i = 1; var len = 128
        while (len >= 2) {
            var s = 0
            while (s < N) { val z = ZETA[i++]; for (j in s until s + len) { val t = z * f[j + len] % Q; f[j + len] = (f[j] - t + Q) % Q; f[j] = (f[j] + t) % Q }; s += 2 * len }
            len = len shr 1
        }
        return f
    }

    private fun back(f: IntArray) {
        var i = 127; var len = 2
        while (len <= 128) {
            var s = 0
            while (s < N) { val z = ZETA[i--]; for (j in s until s + len) { val t = f[j]; f[j] = (t + f[j + len]) % Q; f[j + len] = z * ((f[j + len] - t + Q) % Q) % Q }; s += 2 * len }
            len = len shl 1
        }
        for (k in 0 until N) f[k] = f[k] * 3303 % Q
    }

    private fun mul(a: IntArray, b: IntArray) = IntArray(N).also { o ->
        for (i in 0 until 128) {
            val a0 = a[2 * i]; val a1 = a[2 * i + 1]; val b0 = b[2 * i]; val b1 = b[2 * i + 1]
            o[2 * i] = (a0 * b0 + a1 * b1 % Q * GAMMA[i]) % Q
            o[2 * i + 1] = (a0 * b1 + a1 * b0) % Q
        }
    }

    private fun pack(f: IntArray, d: Int): ByteArray { val o = ByteArray(32 * d); for (i in 0 until N) for (k in 0 until d) if (f[i] shr k and 1 != 0) { val p = i * d + k; o[p shr 3] = (o[p shr 3].toInt() or (1 shl (p and 7))).toByte() }; return o }
    private fun unpack(b: ByteArray, at: Int, d: Int) = IntArray(N) { i -> var v = 0; for (k in 0 until d) { val p = i * d + k; v = v or ((b[at + (p shr 3)].toInt() shr (p and 7) and 1) shl k) }; if (d == 12) v % Q else v }
}

/** SHA-3 and SHAKE (FIPS 202); Android has them only from version 9 on or not at all. */
internal object Keccak {
    private val RC = LongArray(24).also { r -> var lfsr = 1; for (i in 0 until 24) for (j in 0 until 7) { if (lfsr and 1 != 0) r[i] = r[i] xor (1L shl ((1 shl j) - 1)); lfsr = lfsr shl 1; if (lfsr and 0x100 != 0) lfsr = lfsr xor 0x171 } }

    private fun f(a: LongArray) {
        val c = LongArray(5)
        for (round in 0 until 24) {
            for (x in 0 until 5) c[x] = a[x] xor a[x + 5] xor a[x + 10] xor a[x + 15] xor a[x + 20]
            for (x in 0 until 5) { val d = c[(x + 4) % 5] xor java.lang.Long.rotateLeft(c[(x + 1) % 5], 1); for (y in 0 until 25 step 5) a[x + y] = a[x + y] xor d }
            var x = 1; var y = 0; var cur = a[1]
            for (t in 0 until 24) { val ny = (2 * x + 3 * y) % 5; x = y; y = ny; val n = a[x + 5 * y]; a[x + 5 * y] = java.lang.Long.rotateLeft(cur, (t + 1) * (t + 2) / 2 % 64); cur = n }
            for (r in 0 until 25 step 5) { for (i in 0 until 5) c[i] = a[r + i]; for (i in 0 until 5) a[r + i] = c[i] xor (c[(i + 1) % 5].inv() and c[(i + 2) % 5]) }
            a[0] = a[0] xor RC[round]
        }
    }

    private fun sponge(rate: Int, end: Int, data: ByteArray, out: Int): ByteArray {
        val a = LongArray(25)
        val p = data.copyOf((data.size / rate + 1) * rate)
        p[data.size] = end.toByte(); p[p.size - 1] = (p[p.size - 1].toInt() or 0x80).toByte()
        for (b in p.indices step rate) { for (i in 0 until rate) a[i shr 3] = a[i shr 3] xor ((p[b + i].toLong() and 255) shl (8 * (i and 7))); f(a) }
        val o = ByteArray(out)
        for (i in 0 until out) { if (i > 0 && i % rate == 0) f(a); val k = i % rate; o[i] = (a[k shr 3] ushr (8 * (k and 7))).toByte() }
        return o
    }

    fun sha3(bits: Int, data: ByteArray) = sponge(200 - bits / 4, 6, data, bits / 8)
    fun shake(bits: Int, data: ByteArray, out: Int) = sponge(200 - bits / 4, 0x1F, data, out)
}
