package com.powerfast.core.util

import java.io.ByteArrayOutputStream
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

/**
 * File-name rules (FR-035 name before start, C-0283 Unicode/Arabic names, §24 file-name containment).
 * A name from a server or URL is never trusted: only its last path component survives, control and
 * reserved characters are replaced, bidi overrides (spoofed extensions) are removed, and "." / ".." or
 * an empty result become a fixed fallback. The result can never leave the destination folder.
 */
object FileNames {
    const val FALLBACK = "download"
    private const val MAX_BYTES = 240 // below the usual 255-byte limit, leaves room for " (99)"

    private val RESERVED = setOf('<', '>', ':', '"', '/', '\\', '|', '?', '*')

    /** Bidi controls (U+202A–U+202E, U+2066–U+2069, U+200E/F, U+061C) can disguise "exe.pdf" as "fdp.exe". */
    private fun isBidiControl(c: Char): Boolean =
        c in '‪'..'‮' || c in '⁦'..'⁩' || c == '‎' || c == '‏' || c == '؜'

    fun sanitize(raw: String?): String {
        if (raw == null) return FALLBACK
        // Containment: keep only the last path component for both separators.
        var name = raw.substringAfterLast('/').substringAfterLast('\\')
        val sb = StringBuilder(name.length)
        for (c in name) {
            when {
                c.code < 0x20 || c.code == 0x7F -> sb.append('_')
                isBidiControl(c) -> Unit
                c in RESERVED -> sb.append('_')
                else -> sb.append(c)
            }
        }
        name = sb.toString().trim().trimEnd('.', ' ').trimStart(' ')
        // No hidden or relative names.
        name = name.trimStart('.')
        if (name.isEmpty() || name.all { it == '_' || it == '.' }) return FALLBACK
        return truncateUtf8(name, MAX_BYTES)
    }

    /** Optional display-name cleanup, applied before enqueue so the user sees the saved name. */
    fun cleaned(raw: String): String {
        val withoutQuery = raw.substringBefore('?')
        val decoded = percentDecode(withoutQuery, StandardCharsets.UTF_8)
        val name = sanitize(decoded)
        val (base, extension) = split(name)
        return if (extension.isNotEmpty() && base.endsWith(".$extension", ignoreCase = true)) base else name
    }

    /** Shortens [name] to at most [maxBytes] UTF-8 bytes, keeping the extension and whole code points. */
    fun truncateUtf8(name: String, maxBytes: Int): String {
        if (name.toByteArray(StandardCharsets.UTF_8).size <= maxBytes) return name
        val (base, ext) = split(name)
        val extPart = if (ext.isNotEmpty() && ext.toByteArray(StandardCharsets.UTF_8).size < maxBytes / 2) ".$ext" else ""
        val budget = maxBytes - extPart.toByteArray(StandardCharsets.UTF_8).size
        val out = StringBuilder()
        var used = 0
        var i = 0
        while (i < base.length) {
            val cp = base.codePointAt(i)
            val s = String(Character.toChars(cp))
            val n = s.toByteArray(StandardCharsets.UTF_8).size
            if (used + n > budget) break
            out.append(s)
            used += n
            i += Character.charCount(cp)
        }
        return out.toString().trimEnd() + extPart
    }

    /** Splits "a.tar.gz" into ("a.tar", "gz"); a leading-dot or dot-less name has no extension. */
    fun split(name: String): Pair<String, String> {
        val dot = name.lastIndexOf('.')
        return if (dot <= 0 || dot == name.length - 1) name to "" else name.substring(0, dot) to name.substring(dot + 1)
    }

    /** "name.ext" → "name (n).ext" for the first n ≥ 1 where [exists] is false (A-0148 duplicate name policy). */
    fun deduplicate(name: String, exists: (String) -> Boolean): String {
        if (!exists(name)) return name
        val (base, ext) = split(name)
        for (n in 1..9_999) {
            val candidate = if (ext.isEmpty()) "$base ($n)" else "$base ($n).$ext"
            if (!exists(candidate)) return candidate
        }
        return if (ext.isEmpty()) "$base (${System.currentTimeMillis()})" else "$base (${System.currentTimeMillis()}).$ext"
    }

    /** Adds ".[ext]" when [name] has no extension and [ext] is known. */
    fun withExtension(name: String, ext: String?): String {
        if (ext.isNullOrBlank()) return name
        return if (split(name).second.isEmpty()) "$name.${ext.trim().trimStart('.')}" else name
    }

    /** Last non-empty path segment of [url], percent-decoded as UTF-8; null if there is none. */
    fun fromUrl(url: String): String? {
        val noFragment = url.substringBefore('#')
        val noQuery = noFragment.substringBefore('?')
        val afterScheme = noQuery.substringAfter("://", noQuery)
        val path = afterScheme.substringAfter('/', "")
        val last = path.split('/').lastOrNull { it.isNotEmpty() } ?: return null
        return percentDecode(last, StandardCharsets.UTF_8).takeIf { it.isNotBlank() }
    }

    /**
     * File name from a Content-Disposition header (RFC 6266): `filename*` (RFC 8187 ext-value) wins over
     * `filename`. Returns the raw name (call [sanitize] on it) or null.
     */
    fun fromContentDisposition(header: String?): String? {
        if (header.isNullOrBlank()) return null
        val params = parseParams(header)
        params["filename*"]?.let { ext ->
            decodeExtValue(ext)?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return params["filename"]?.takeIf { it.isNotBlank() }
    }

    /** Parameters of a header value like `attachment; filename="a b.txt"; filename*=UTF-8''a%20b.txt`. */
    internal fun parseParams(header: String): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        var i = header.indexOf(';')
        if (i < 0) return out
        i++
        val n = header.length
        while (i < n) {
            while (i < n && (header[i] == ' ' || header[i] == '\t' || header[i] == ';')) i++
            val keyStart = i
            while (i < n && header[i] != '=' && header[i] != ';') i++
            val key = header.substring(keyStart, i).trim().lowercase()
            if (i >= n || header[i] == ';') {
                continue
            }
            i++ // '='
            while (i < n && (header[i] == ' ' || header[i] == '\t')) i++
            val value: String
            if (i < n && header[i] == '"') {
                i++
                val sb = StringBuilder()
                while (i < n && header[i] != '"') {
                    if (header[i] == '\\' && i + 1 < n) i++
                    sb.append(header[i])
                    i++
                }
                i++ // closing quote
                value = sb.toString()
                while (i < n && header[i] != ';') i++
            } else {
                val vs = i
                while (i < n && header[i] != ';') i++
                value = header.substring(vs, i).trim()
            }
            if (key.isNotEmpty() && key !in out) out[key] = value
        }
        return out
    }

    /** RFC 8187 `charset'lang'pct-encoded`; UTF-8 and ISO-8859-1 are accepted. */
    internal fun decodeExtValue(v: String): String? {
        val first = v.indexOf('\'')
        if (first < 0) return null
        val second = v.indexOf('\'', first + 1)
        if (second < 0) return null
        val charsetName = v.substring(0, first).trim()
        val charset = when (charsetName.uppercase()) {
            "UTF-8" -> StandardCharsets.UTF_8
            "ISO-8859-1" -> StandardCharsets.ISO_8859_1
            else -> runCatching { Charset.forName(charsetName) }.getOrNull() ?: return null
        }
        return percentDecode(v.substring(second + 1), charset)
    }

    private fun isHex(c: Char): Boolean = c in '0'..'9' || c in 'a'..'f' || c in 'A'..'F'

    /** Percent-decoding that leaves '+' alone (it is a literal in paths and ext-values). */
    fun percentDecode(s: String, charset: Charset): String {
        val out = ByteArrayOutputStream(s.length)
        var i = 0
        while (i < s.length) {
            if (s[i] == '%' && i + 2 <= s.length - 1 && isHex(s[i + 1]) && isHex(s[i + 2])) {
                out.write(s.substring(i + 1, i + 3).toInt(16))
                i += 3
                continue
            }
            // Copy a run of literal characters at once so surrogate pairs stay whole.
            var j = i + 1
            while (j < s.length && s[j] != '%') j++
            val bytes = s.substring(i, j).toByteArray(charset)
            out.write(bytes, 0, bytes.size)
            i = j
        }
        return String(out.toByteArray(), charset)
    }
}
