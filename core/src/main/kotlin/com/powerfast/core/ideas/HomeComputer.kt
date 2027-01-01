package com.powerfast.core.ideas

import com.powerfast.core.util.Json
import java.io.IOException
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Idea 22: a computer at home fetches the big film over its own line, makes a small copy, and only the small copy
 * comes to the phone. The other side is tools/shrinker/powerfast_shrink.py. The code from its QR picture never goes
 * over the network; every request carries a signature made with it.
 */
class HomeComputer(val address: String, private val code: String) {
    data class Order(val url: String, val name: String, val height: Int, val targetBytes: Long?)
    data class State(val id: String, val step: String, val percent: Int, val inBytes: Long, val outBytes: Long, val name: String, val error: String?, val sha256: String?) { val ready get() = step == "ready" }

    class Call(val url: String, val headers: Map<String, String>, val body: ByteArray?)

    fun order(o: Order, now: Long): Call = signed("POST", "/orders", Json.stringify(mapOf("url" to o.url, "name" to o.name, "height" to o.height, "target" to o.targetBytes)).toByteArray(), now)
    fun state(id: String, now: Long): Call = signed("GET", "/orders/$id", null, now)
    fun cancel(id: String, now: Long): Call = signed("POST", "/orders/$id/cancel", ByteArray(0), now)

    /** An address the normal downloader can use for a day, with resume. */
    fun fileUrl(id: String, now: Long): String { val end = now / 1000 + 86_400; return "$address/files/$id?until=$end&sign=${mac("GET\n/files/$id\n$end\n")}" }

    private fun signed(method: String, path: String, body: ByteArray?, now: Long): Call {
        val t = (now / 1000).toString(); val nonce = hex(ByteArray(8).also { java.security.SecureRandom().nextBytes(it) })
        val hash = hex(MessageDigest.getInstance("SHA-256").digest(body ?: ByteArray(0)))
        return Call(address + path, mapOf("X-PF-Time" to t, "X-PF-Once" to nonce, "X-PF-Sign" to mac("$method\n$path\n$t\n$nonce\n$hash")), body)
    }

    private fun mac(s: String) = hex(Mac.getInstance("HmacSHA256").run { init(SecretKeySpec(code.toByteArray(), "HmacSHA256")); doFinal(s.toByteArray()) })

    fun toText() = "$PREFIX$address#$code"

    companion object {
        const val PREFIX = "pfshrink:"
        private fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }

        fun fromText(s: String): HomeComputer? {
            val m = Regex("pfshrink:(https?://[A-Za-z0-9.:\\[\\]-]+)#([A-Za-z0-9]{20,64})").matchEntire(s.trim()) ?: return null
            return HomeComputer(m.groupValues[1].trimEnd('/'), m.groupValues[2])
        }

        fun parse(body: String): State {
            val o = Json.parseObject(body)
            fun n(k: String) = (o[k] as? Number)?.toLong() ?: 0
            val id = (o["id"] as? String)?.takeIf { Regex("[a-f0-9]{8,64}").matches(it) } ?: throw IOException("the computer gave an unknown answer")
            return State(id, o["step"]?.toString().orEmpty(), n("percent").toInt().coerceIn(0, 100), n("in"), n("out"), com.powerfast.core.util.FileNames.sanitize(o["name"]?.toString() ?: "film.mp4"), o["error"]?.toString()?.take(300), (o["sha256"] as? String)?.takeIf { Regex("[0-9a-f]{64}").matches(it) })
        }
    }
}
