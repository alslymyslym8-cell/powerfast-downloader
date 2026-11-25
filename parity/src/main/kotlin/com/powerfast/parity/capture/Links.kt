package com.powerfast.parity.capture

/** What kind of link was found in a piece of text. */
enum class LinkKind { HTTP, FTP, SFTP, MAGNET }

data class FoundLink(val url: String, val kind: LinkKind)

/**
 * Finds every download link in free text (B-0004, B-0005, B-0009, B-0010, B-0032, B-0047): shared text, a
 * selected paragraph (PROCESS_TEXT), the clipboard, or a shared .txt file. Order is kept, duplicates are dropped.
 */
object LinkExtractor {
    private val linkRegex = Regex("""(?i)\b(?:https?|ftps?|sftp)://[^\s<>"'«»]+|magnet:\?[^\s<>"'«»]+""")
    private const val TRAILING = ".,;:)]}!?،»\"'"

    fun kindOf(url: String): LinkKind? {
        val u = url.trim().lowercase()
        return when {
            u.startsWith("http://") || u.startsWith("https://") -> LinkKind.HTTP
            u.startsWith("ftp://") || u.startsWith("ftps://") -> LinkKind.FTP
            u.startsWith("sftp://") -> LinkKind.SFTP
            u.startsWith("magnet:?") -> LinkKind.MAGNET
            else -> null
        }
    }

    fun all(text: CharSequence, limit: Int = 5000): List<FoundLink> {
        val seen = LinkedHashSet<String>()
        val out = ArrayList<FoundLink>()
        for (m in linkRegex.findAll(text)) {
            val url = clean(m.value)
            val kind = kindOf(url) ?: continue
            if (!hasHost(url, kind)) continue
            if (seen.add(url)) out += FoundLink(url, kind)
            if (out.size >= limit) break
        }
        return out
    }

    fun first(text: CharSequence): FoundLink? = all(text, 1).firstOrNull()

    /** Strips sentence punctuation; a closing bracket is kept when the link has its opening one. */
    internal fun clean(raw: String): String {
        var s = raw
        while (s.isNotEmpty() && s.last() in TRAILING) {
            val c = s.last()
            if (c == ')' && s.count { it == '(' } >= s.count { it == ')' }) break
            if (c == ']' && s.count { it == '[' } >= s.count { it == ']' }) break
            s = s.dropLast(1)
        }
        return s
    }

    private fun hasHost(url: String, kind: LinkKind): Boolean {
        if (kind == LinkKind.MAGNET) return url.contains("xt=urn:", ignoreCase = true)
        val rest = url.substringAfter("://")
        val authority = rest.substringBefore('/').substringBefore('?').substringBefore('#')
        val host = authority.substringAfterLast('@').substringBefore(':')
        return host.isNotEmpty() || authority.startsWith("[")
    }
}

/** Why a typed link is not accepted, as a stable code the UI maps to a message (TDM-0155). */
enum class UrlProblem { EMPTY, NO_SCHEME, UNSUPPORTED_SCHEME, NO_HOST, HAS_SPACES, TOO_LONG, LOCAL_FILE }

object UrlValidation {
    const val MAX_LENGTH = 8192

    fun check(input: String): UrlProblem? {
        val s = input.trim()
        if (s.isEmpty()) return UrlProblem.EMPTY
        if (s.length > MAX_LENGTH) return UrlProblem.TOO_LONG
        if (s.any { it.isWhitespace() }) return UrlProblem.HAS_SPACES
        val lower = s.lowercase()
        if (lower.startsWith("magnet:")) return if (lower.contains("xt=urn:")) null else UrlProblem.NO_HOST
        if (lower.startsWith("file:") || lower.startsWith("content:")) return UrlProblem.LOCAL_FILE
        val scheme = Regex("^([a-z][a-z0-9+.-]*):").find(lower)?.groupValues?.get(1)
        if (scheme == null || !lower.startsWith("$scheme://")) return if (scheme == null) UrlProblem.NO_SCHEME else UrlProblem.UNSUPPORTED_SCHEME
        if (LinkExtractor.kindOf(s) == null) return UrlProblem.UNSUPPORTED_SCHEME
        val authority = s.substringAfter("://").substringBefore('/').substringBefore('?').substringBefore('#')
        val host = authority.substringAfterLast('@').let { if (it.startsWith("[")) it.substringBefore(']') + "]" else it.substringBefore(':') }
        if (host.isEmpty() || host == "[]") return UrlProblem.NO_HOST
        return null
    }

    /** "example.com/file.zip" typed without a scheme: offer https (never silently changes a link that has a scheme). */
    fun suggestFix(input: String): String? {
        val s = input.trim()
        if (check(s) != UrlProblem.NO_SCHEME) return null
        if (!Regex("""^[A-Za-z0-9.-]+\.[A-Za-z]{2,}(:\d+)?(/.*)?$""").matches(s)) return null
        return "https://$s"
    }
}

/**
 * Presigned links (R-0054): the signature covers the request, so some hosts reject extra headers and the link
 * expires. The UI shows a caveat; nothing is changed in the request.
 */
object SignedUrls {
    data class Info(val provider: String, val expiresAtEpochSeconds: Long?)

    fun inspect(url: String, nowEpochSeconds: Long): Info? {
        val q = Query.parse(url)
        fun has(k: String) = q.keys.any { it.equals(k, ignoreCase = true) }
        fun get(k: String) = q.entries.firstOrNull { it.key.equals(k, ignoreCase = true) }?.value
        return when {
            has("X-Amz-Signature") -> {
                val date = get("X-Amz-Date"); val exp = get("X-Amz-Expires")?.toLongOrNull()
                Info("S3", if (date != null && exp != null) amzDate(date)?.plus(exp) else null)
            }
            has("X-Goog-Signature") -> {
                val date = get("X-Goog-Date"); val exp = get("X-Goog-Expires")?.toLongOrNull()
                Info("GCS", if (date != null && exp != null) amzDate(date)?.plus(exp) else null)
            }
            has("sig") && has("se") && has("sv") -> Info("Azure", null)
            has("Signature") && has("Expires") && (has("AWSAccessKeyId") || has("Key-Pair-Id") || has("GoogleAccessId")) ->
                Info("signed", get("Expires")?.toLongOrNull())
            (has("token") || has("signature") || has("sig")) && (has("expires") || has("expire") || has("exp")) ->
                Info("signed", (get("expires") ?: get("expire") ?: get("exp"))?.toLongOrNull()?.takeIf { it > 1_000_000_000L })
            else -> null
        }?.let { it.copy(expiresAtEpochSeconds = it.expiresAtEpochSeconds?.takeIf { e -> e > 0 }) }
            .also { _ -> nowEpochSeconds.hashCode() }
    }

    fun isExpired(info: Info, nowEpochSeconds: Long): Boolean = info.expiresAtEpochSeconds?.let { it <= nowEpochSeconds } ?: false

    /** 20261125T101500Z -> epoch seconds (UTC). */
    internal fun amzDate(s: String): Long? {
        val m = Regex("""^(\d{4})(\d{2})(\d{2})T(\d{2})(\d{2})(\d{2})Z$""").find(s) ?: return null
        val (y, mo, d, h, mi, se) = m.destructured
        return runCatching {
            java.time.LocalDateTime.of(y.toInt(), mo.toInt(), d.toInt(), h.toInt(), mi.toInt(), se.toInt()).toEpochSecond(java.time.ZoneOffset.UTC)
        }.getOrNull()
    }
}

/** Minimal query-string reader (keys keep their case; values are percent-decoded). */
object Query {
    fun parse(url: String): Map<String, String> {
        val q = url.substringAfter('?', "").substringBefore('#')
        if (q.isEmpty()) return emptyMap()
        val out = LinkedHashMap<String, String>()
        for (part in q.split('&')) {
            if (part.isEmpty()) continue
            val k = decode(part.substringBefore('='))
            val v = decode(part.substringAfter('=', ""))
            if (k.isNotEmpty() && k !in out) out[k] = v
        }
        return out
    }

    fun decode(s: String): String = runCatching { java.net.URLDecoder.decode(s, "UTF-8") }.getOrDefault(s)
    fun encode(s: String): String = java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20")
}

object Hosts {
    fun of(url: String): String? {
        val rest = url.substringAfter("://", "")
        if (rest.isEmpty()) return null
        val authority = rest.substringBefore('/').substringBefore('?').substringBefore('#').substringAfterLast('@')
        val host = if (authority.startsWith("[")) authority.substringBefore(']') + "]" else authority.substringBefore(':')
        return host.lowercase().trimEnd('.').ifEmpty { null }
    }

    /** "*.example.com", "example.com" (also covers sub-domains), or a plain "*" wildcard anywhere. */
    fun matches(pattern: String, host: String): Boolean {
        val p = pattern.trim().lowercase().trimEnd('.')
        val h = host.lowercase().trimEnd('.')
        if (p.isEmpty()) return false
        if (!p.contains('*')) return h == p || h.endsWith(".$p")
        val rx = Regex(p.split('*').joinToString(".*") { Regex.escape(it) })
        return rx.matches(h) || (p.startsWith("*.") && h == p.removePrefix("*."))
    }
}
