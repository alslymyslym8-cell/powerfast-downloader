package com.powerfast.browser.logic

import java.security.MessageDigest

/** X25: messages of pf_recorder.js, "pfrec:token:kind:number:data". Without the token of the tab they are dropped. */
sealed interface CallEvent {
    /** How many live sound and picture tracks the call in this frame has. */
    data class Tracks(val count: Int) : CallEvent
    /** [sound] = false: the browser still blocks sound until the page is touched once. */
    data class Started(val sound: Boolean) : CallEvent
    class Data(val number: Int, val bytes: ByteArray) : CallEvent
    data class End(val count: Int) : CallEvent
    data object Failed : CallEvent

    companion object {
        const val PREFIX = "pfrec:"
        private const val MAX = 400_000

        fun parse(m: String?, token: String): CallEvent? {
            if (m == null || m.length > MAX || !m.startsWith(PREFIX)) return null
            val p = m.split(':', limit = 5)
            if (p.size != 5 || token.length != 32 || !MessageDigest.isEqual(p[1].toByteArray(), token.toByteArray())) return null
            val n = p[3].toIntOrNull()?.takeIf { it >= 0 } ?: return null
            return when (p[2]) {
                "tracks" -> Tracks(n)
                "started" -> Started(n == 1)
                "data" -> try { Data(n, java.util.Base64.getDecoder().decode(p[4])) } catch (e: IllegalArgumentException) { null }
                "end" -> End(n)
                "error" -> Failed
                else -> null
            }
        }
    }
}
