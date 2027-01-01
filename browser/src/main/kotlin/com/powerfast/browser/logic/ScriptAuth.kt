package com.powerfast.browser.logic

import java.security.SecureRandom

/**
 * Authenticity of page-script reports (BUG-BROWSER-0.3.0 #8, static audit). The `pfBridge` object must exist in
 * every frame (embedded players live in third-party iframes), so any script of any frame can call it. Only our
 * injected sniffer knows the per-tab random token (a closure variable of the document-start script, never in the
 * DOM); it sends it as `"k"`. Messages without the right token are dropped before parsing. The script also keeps
 * its own references to `postMessage` and `JSON.stringify`, so page scripts cannot read the token by wrapping them.
 * Accepted reports stay data only: http(s) URLs, listed for the user, never fetched or downloaded without a tap.
 */
object ScriptAuth {
    const val PLACEHOLDER = "__PF_TOKEN__"
    private val random = SecureRandom()

    fun newToken(): String {
        val b = ByteArray(16)
        random.nextBytes(b)
        return b.joinToString("") { "%02x".format(it) }
    }

    /** The sniffer script with [token] in place of the placeholder. */
    fun scriptWithToken(script: String, token: String): String = script.replace(PLACEHOLDER, token)

    private val K = Regex("\"k\"\\s*:\\s*\"([0-9a-f]{32})\"")

    fun isAuthentic(json: String?, token: String): Boolean {
        if (json == null || json.length > 8192 || token.length != 32) return false
        val found = K.findAll(json).toList()
        if (found.size != 1) return false
        return java.security.MessageDigest.isEqual(found[0].groupValues[1].toByteArray(), token.toByteArray())
    }
}
