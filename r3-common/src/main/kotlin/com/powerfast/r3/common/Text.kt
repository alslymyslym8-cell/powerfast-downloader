package com.powerfast.r3.common

import java.net.URI

/** Shell-style wildcards: `*` any run, `?` one character. Case-insensitive by default. No regex from user text. */
object Glob {
    fun toRegex(pattern: String, ignoreCase: Boolean = true): Regex {
        val sb = StringBuilder("^")
        for (c in pattern) {
            when (c) {
                '*' -> sb.append(".*")
                '?' -> sb.append('.')
                else -> sb.append(Regex.escape(c.toString()))
            }
        }
        sb.append('$')
        return if (ignoreCase) Regex(sb.toString(), setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)) else Regex(sb.toString(), RegexOption.DOT_MATCHES_ALL)
    }

    fun matches(pattern: String, text: String, ignoreCase: Boolean = true): Boolean = toRegex(pattern, ignoreCase).matches(text)
}

/**
 * User-supplied regular expressions are compiled defensively: a bad pattern gives null (never a crash), and
 * matching runs on a length-capped input so a hostile pattern cannot stall a worker for long.
 */
object SafeRegex {
    const val MAX_PATTERN = 512
    const val MAX_INPUT = 8192

    fun compile(pattern: String, ignoreCase: Boolean = true): Regex? {
        if (pattern.isEmpty() || pattern.length > MAX_PATTERN) return null
        return try {
            if (ignoreCase) Regex(pattern, RegexOption.IGNORE_CASE) else Regex(pattern)
        } catch (_: Exception) {
            null
        }
    }

    fun find(regex: Regex, input: String): MatchResult? = regex.find(if (input.length > MAX_INPUT) input.substring(0, MAX_INPUT) else input)
    fun contains(regex: Regex, input: String): Boolean = find(regex, input) != null
}

object Urls {
    fun parse(url: String): URI? = try {
        URI(url.trim()).takeIf { it.scheme != null }
    } catch (_: Exception) {
        null
    }

    fun host(url: String): String? = parse(url)?.host?.lowercase()

    fun scheme(url: String): String? = parse(url)?.scheme?.lowercase()

    fun isHttp(url: String): Boolean = scheme(url).let { it == "http" || it == "https" }

    /** "example.com" matches the host and its sub-domains; "*.example.com" only sub-domains. */
    fun hostMatches(pattern: String, host: String): Boolean {
        val p = pattern.trim().lowercase().trimEnd('.')
        val h = host.lowercase().trimEnd('.')
        if (p.isEmpty()) return false
        return if (p.startsWith("*.")) h.endsWith(p.substring(1)) else h == p || h.endsWith(".$p")
    }

    /** Last path segment, percent-decoded; null when the path ends with '/'. */
    fun fileName(url: String): String? {
        val path = parse(url)?.rawPath ?: return null
        val seg = path.substringAfterLast('/')
        if (seg.isEmpty()) return null
        return percentDecode(seg)
    }

    fun extension(nameOrUrl: String): String {
        val n = (if (nameOrUrl.contains("://")) fileName(nameOrUrl) else nameOrUrl) ?: return ""
        val dot = n.lastIndexOf('.')
        return if (dot <= 0 || dot == n.length - 1) "" else n.substring(dot + 1).lowercase()
    }

    fun percentDecode(s: String): String {
        if (!s.contains('%')) return s
        val out = java.io.ByteArrayOutputStream()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '%' && i + 2 < s.length) {
                val v = if (i + 3 <= s.length) s.substring(i + 1, i + 3).toIntOrNull(16) else null
                if (v != null) { out.write(v); i += 3; continue }
            }
            out.write(c.toString().toByteArray(Charsets.UTF_8))
            i++
        }
        return String(out.toByteArray(), Charsets.UTF_8)
    }

    fun percentEncode(s: String): String {
        val sb = StringBuilder()
        for (b in s.toByteArray(Charsets.UTF_8)) {
            val c = (b.toInt() and 0xff).toChar()
            if (c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c in "-._~") sb.append(c) else sb.append("%%%02X".format(b.toInt() and 0xff))
        }
        return sb.toString()
    }

    /** Query parameters in order (decoded); a key may repeat. */
    fun query(url: String): List<Pair<String, String>> {
        val q = parse(url)?.rawQuery ?: return emptyList()
        return q.split('&').filter { it.isNotEmpty() }.map {
            val k = it.substringBefore('=')
            val v = it.substringAfter('=', "")
            percentDecode(k.replace('+', ' ')) to percentDecode(v.replace('+', ' '))
        }
    }

    /** For logs and reports: no user-info, no query, no fragment (they may hold tokens or signatures). */
    fun redact(url: String?): String {
        val u = url?.let { parse(it) } ?: return "<url>"
        val port = if (u.port > 0) ":${u.port}" else ""
        val hadSecret = u.rawQuery != null || u.rawUserInfo != null
        return "${u.scheme}://${u.host ?: ""}$port${u.rawPath ?: ""}${if (hadSecret) "?<redacted>" else ""}"
    }
}

object Sizes {
    private val RE = Regex("^\\s*([0-9]+(?:\\.[0-9]+)?)\\s*([kmgt]?)(i?b?)\\s*$", RegexOption.IGNORE_CASE)

    /** "10M", "1.5 GiB", "300k", "42" → bytes (binary multiples, as aria2 does); null when not a size. */
    fun parse(text: String): Long? {
        val m = RE.find(text) ?: return null
        val n = m.groupValues[1].toDoubleOrNull() ?: return null
        val mul = when (m.groupValues[2].lowercase()) { "k" -> 1L shl 10; "m" -> 1L shl 20; "g" -> 1L shl 30; "t" -> 1L shl 40; else -> 1L }
        val v = n * mul
        return if (v > Long.MAX_VALUE.toDouble()) null else v.toLong()
    }

    fun format(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val units = listOf("KiB", "MiB", "GiB", "TiB")
        var v = bytes.toDouble() / 1024
        var u = 0
        while (v >= 1024 && u < units.size - 1) { v /= 1024; u++ }
        return String.format(java.util.Locale.ROOT, "%.1f %s", v, units[u])
    }
}

object Hex {
    fun encode(bytes: ByteArray): String {
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) { sb.append("0123456789abcdef"[(b.toInt() shr 4) and 15]); sb.append("0123456789abcdef"[b.toInt() and 15]) }
        return sb.toString()
    }

    fun decode(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        val out = ByteArray(hex.length / 2)
        for (i in out.indices) out[i] = (hex.substring(2 * i, 2 * i + 2).toIntOrNull(16) ?: return null).toByte()
        return out
    }
}

/** Constant-time comparison for secrets (tokens, MACs). */
object Secrets {
    fun equal(a: String, b: String): Boolean = java.security.MessageDigest.isEqual(a.toByteArray(Charsets.UTF_8), b.toByteArray(Charsets.UTF_8))

    /** URL-safe random token from a cryptographic source (S-0022). */
    fun randomToken(bytes: Int = 24, random: java.security.SecureRandom = java.security.SecureRandom()): String {
        val b = ByteArray(bytes.coerceIn(16, 64))
        random.nextBytes(b)
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(b)
    }
}
