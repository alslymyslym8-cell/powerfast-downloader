package com.powerfast.protocols.webdav

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/** One challenge of a `WWW-Authenticate` header: scheme plus parameters (RFC 9110 §11.6.1). */
class AuthChallenge(val scheme: String, val params: Map<String, String>)

object HttpAuth {
    /** Parses all challenges of one or more `WWW-Authenticate` header values. Unknown syntax is skipped, never guessed. */
    fun parseChallenges(values: List<String>): List<AuthChallenge> {
        val out = ArrayList<AuthChallenge>()
        for (value in values) {
            var scheme: String? = null
            var params = LinkedHashMap<String, String>()
            for (part in splitTopLevel(value)) {
                var p = part.trim()
                if (p.isEmpty()) continue
                // "Scheme key=value" starts a new challenge; "key=value" continues the current one.
                val space = p.indexOf(' ')
                val eq = p.indexOf('=')
                if (space > 0 && (eq < 0 || space < eq) || (eq < 0)) {
                    scheme?.let { out += AuthChallenge(it, params) }
                    scheme = (if (space > 0) p.substring(0, space) else p)
                    params = LinkedHashMap()
                    p = if (space > 0) p.substring(space + 1).trim() else ""
                    if (p.isEmpty()) continue
                }
                val e = p.indexOf('=')
                if (e <= 0) continue
                params[p.substring(0, e).trim().lowercase()] = unquote(p.substring(e + 1).trim())
            }
            scheme?.let { out += AuthChallenge(it, params) }
        }
        return out
    }

    private fun splitTopLevel(s: String): List<String> {
        val parts = ArrayList<String>()
        val cur = StringBuilder()
        var quoted = false
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                quoted && c == '\\' && i + 1 < s.length -> { cur.append(c).append(s[i + 1]); i++ }
                c == '"' -> { quoted = !quoted; cur.append(c) }
                c == ',' && !quoted -> { parts += cur.toString(); cur.setLength(0) }
                else -> cur.append(c)
            }
            i++
        }
        parts += cur.toString()
        return parts
    }

    private fun unquote(v: String): String =
        if (v.length >= 2 && v.startsWith('"') && v.endsWith('"')) v.substring(1, v.length - 1).replace(Regex("\\\\(.)"), "$1") else v

    private fun quote(v: String): String = "\"" + v.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    fun basic(user: String, password: CharArray): String =
        "Basic " + Base64.getEncoder().encodeToString("$user:${String(password)}".toByteArray(StandardCharsets.UTF_8))

    /** Digest algorithms this client implements (RFC 7616): MD5 and SHA-256, plain and `-sess`. */
    fun digestAlgorithm(challenge: AuthChallenge): String? {
        val a = (challenge.params["algorithm"] ?: "MD5").uppercase()
        return a.takeIf { it in setOf("MD5", "MD5-SESS", "SHA-256", "SHA-256-SESS") }
    }

    /** True if the challenge can be answered: a known algorithm and qop "auth" (or no qop, RFC 2069 style). */
    fun digestUsable(challenge: AuthChallenge): Boolean {
        if (digestAlgorithm(challenge) == null || challenge.params["nonce"] == null) return false
        val qop = challenge.params["qop"] ?: return true
        return qop.split(',').any { it.trim().equals("auth", ignoreCase = true) }
    }

    private val random = SecureRandom()

    /** `Authorization: Digest …` for one request. [nc] counts the uses of this nonce, starting at 1. */
    fun digest(challenge: AuthChallenge, user: String, password: CharArray, method: String, uri: String, nc: Int, cnonce: String = newCnonce()): String {
        val algorithm = digestAlgorithm(challenge) ?: error("unsupported digest algorithm")
        val md = if (algorithm.startsWith("SHA-256")) "SHA-256" else "MD5"
        fun h(s: String) = MessageDigest.getInstance(md).digest(s.toByteArray(StandardCharsets.UTF_8)).joinToString("") { "%02x".format(it) }
        val realm = challenge.params["realm"].orEmpty()
        val nonce = challenge.params["nonce"].orEmpty()
        var ha1 = h("$user:$realm:${String(password)}")
        if (algorithm.endsWith("-SESS")) ha1 = h("$ha1:$nonce:$cnonce")
        val ha2 = h("$method:$uri")
        val qop = challenge.params["qop"]?.let { "auth" }
        val ncText = "%08x".format(nc)
        val response = if (qop != null) h("$ha1:$nonce:$ncText:$cnonce:$qop:$ha2") else h("$ha1:$nonce:$ha2")
        val sb = StringBuilder("Digest username=").append(quote(user))
            .append(", realm=").append(quote(realm)).append(", nonce=").append(quote(nonce))
            .append(", uri=").append(quote(uri)).append(", response=").append(quote(response))
            .append(", algorithm=").append(challenge.params["algorithm"] ?: "MD5")
        if (qop != null) sb.append(", qop=auth, nc=").append(ncText).append(", cnonce=").append(quote(cnonce))
        challenge.params["opaque"]?.let { sb.append(", opaque=").append(quote(it)) }
        return sb.toString()
    }

    fun newCnonce(): String = ByteArray(16).also { random.nextBytes(it) }.joinToString("") { "%02x".format(it) }
}
