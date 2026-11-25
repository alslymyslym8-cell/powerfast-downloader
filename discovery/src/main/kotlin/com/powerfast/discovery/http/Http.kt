package com.powerfast.discovery.http

import java.net.URLDecoder
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction

/** Case-insensitive view of response headers (first value wins for [get]). */
class HttpHeaders(raw: Map<String, List<String>>) {
    val all: Map<String, List<String>> = raw.entries.groupBy({ it.key.trim().lowercase() }, { it.value }).mapValues { e -> e.value.flatten() }
    operator fun get(name: String): String? = all[name.lowercase()]?.firstOrNull()
    fun values(name: String): List<String> = all[name.lowercase()] ?: emptyList()
    fun has(name: String): Boolean = all.containsKey(name.lowercase())
    val names: Set<String> get() = all.keys
}

/** `type/subtype; params` (RFC 9110 §8.3.1). [essence] is lower-case `type/subtype`. */
data class MediaType(val essence: String, val params: Map<String, String>) {
    val type: String get() = essence.substringBefore('/')
    val subtype: String get() = essence.substringAfter('/', "")
    val charset: String? get() = params["charset"]

    companion object {
        fun parse(value: String?): MediaType? {
            val v = value?.trim() ?: return null
            if (v.isEmpty()) return null
            val parts = v.split(';')
            val essence = parts[0].trim().lowercase()
            if (!essence.contains('/') || essence.startsWith("/") || essence.endsWith("/")) return null
            val params = LinkedHashMap<String, String>()
            for (p in parts.drop(1)) {
                val eq = p.indexOf('=')
                if (eq <= 0) continue
                params.putIfAbsent(p.substring(0, eq).trim().lowercase(), p.substring(eq + 1).trim().trim('"'))
            }
            return MediaType(essence, params)
        }
    }
}

/**
 * Parsed Content-Disposition (RFC 6266, with RFC 8187/5987 `filename*` ext-values).
 * [fileName] applies the RFC 6266 §4.3 precedence (filename* over filename); [safeFileName]
 * is the same name made safe for storage (no directories, control or reserved characters).
 */
data class ContentDisposition(
    val type: String?,
    val fileName: String?,
    val fileNameStar: String?,
    val plainFileName: String?,
    val safeFileName: String?,
    val params: Map<String, String>,
    val issues: List<String>,
) {
    val isAttachment: Boolean get() = type == "attachment"

    companion object {
        private val TOKEN_CHARS: (Char) -> Boolean = { c -> c.code in 0x21..0x7E && c !in "()<>@,;:\\\"/[]?={}" }

        fun parse(header: String?): ContentDisposition? {
            val h = header?.trim() ?: return null
            if (h.isEmpty()) return null
            val issues = ArrayList<String>()
            var i = 0
            fun ws() { while (i < h.length && (h[i] == ' ' || h[i] == '\t')) i++ }
            ws()
            val typeStart = i
            while (i < h.length && h[i] != ';' && h[i] != '=') i++
            var type: String? = h.substring(typeStart, i).trim().lowercase()
            if (i < h.length && h[i] == '=') {
                // No disposition type: "filename=x". Lenient: re-parse as parameters.
                issues += "missing disposition type"
                type = null
                i = typeStart
            } else if (type.isNullOrEmpty()) {
                issues += "missing disposition type"
                type = null
            } else if (!type.all(TOKEN_CHARS)) {
                issues += "disposition type is not a token"
            }
            val params = LinkedHashMap<String, String>()
            while (i < h.length) {
                ws()
                if (i < h.length && h[i] == ';') { i++; ws() }
                if (i >= h.length) break
                val ns = i
                while (i < h.length && h[i] != '=' && h[i] != ';') i++
                val name = h.substring(ns, i).trim().lowercase()
                if (i >= h.length || h[i] == ';') {
                    if (name.isNotEmpty()) issues += "parameter '$name' without value"
                    continue
                }
                i++ // '='
                ws()
                val value: String
                if (i < h.length && h[i] == '"') {
                    i++
                    val sb = StringBuilder()
                    var closed = false
                    while (i < h.length) {
                        val c = h[i]
                        if (c == '\\' && i + 1 < h.length) { sb.append(h[i + 1]); i += 2; continue }
                        if (c == '"') { closed = true; i++; break }
                        sb.append(c); i++
                    }
                    if (!closed) issues += "unterminated quoted-string in '$name'"
                    value = sb.toString()
                    ws()
                    if (i < h.length && h[i] != ';') {
                        issues += "garbage after quoted value of '$name'"
                        while (i < h.length && h[i] != ';') i++
                    }
                } else {
                    val vs = i
                    while (i < h.length && h[i] != ';') i++
                    value = h.substring(vs, i).trim()
                    if (!value.all(TOKEN_CHARS) && !name.endsWith("*")) issues += "unquoted value of '$name' is not a token"
                }
                if (name.isEmpty()) continue
                if (params.containsKey(name)) issues += "duplicate parameter '$name' (first kept)" else params[name] = value
            }
            val plain = params["filename"]?.let { repairLatin1Utf8(it, issues) }
            val star = params["filename*"]?.let { decodeExtValue(it, issues) }
            if (params["filename*"] != null && star == null) issues += "filename* could not be decoded; fell back to filename"
            val chosen = star ?: plain
            if (plain != null && plain.contains('%') && star == null) {
                issues += "filename contains '%': left as is (RFC 6266 §4.3 does not percent-decode filename)"
            }
            return ContentDisposition(type, chosen, star, plain, chosen?.let { FileNames.sanitize(it) }, params, issues)
        }

        /** RFC 8187 ext-value: charset "'" [language] "'" value-chars (pct-encoded). */
        fun decodeExtValue(v: String, issues: MutableList<String>): String? {
            val raw = v.trim().trim('"')
            val q1 = raw.indexOf('\'')
            val q2 = if (q1 >= 0) raw.indexOf('\'', q1 + 1) else -1
            if (q1 < 0 || q2 < 0) { issues += "filename* is not charset'lang'value"; return null }
            val charsetName = raw.substring(0, q1).trim()
            val encoded = raw.substring(q2 + 1)
            val charset = try { Charset.forName(charsetName) } catch (_: Exception) { issues += "unsupported charset '$charsetName' in filename*"; return null }
            if (!charsetName.equals("UTF-8", true) && !charsetName.equals("ISO-8859-1", true)) issues += "filename* charset '$charsetName' beyond the RFC 8187 minimum"
            val bytes = java.io.ByteArrayOutputStream()
            var i = 0
            while (i < encoded.length) {
                val c = encoded[i]
                if (c == '%') {
                    if (i + 2 >= encoded.length) { issues += "truncated percent-escape in filename*"; return null }
                    val hx = encoded.substring(i + 1, i + 3)
                    val b = if (hx.all { it in "0123456789abcdefABCDEF" }) hx.toInt(16) else null
                    if (b == null) { issues += "bad percent-escape in filename*"; return null }
                    bytes.write(b); i += 3
                } else {
                    if (c.code > 0x7E || c.code < 0x21) issues += "raw non-attr-char in filename*"
                    val enc = c.toString().toByteArray(Charsets.UTF_8)
                    bytes.write(enc, 0, enc.size); i++
                }
            }
            return try {
                charset.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes.toByteArray())).toString()
            } catch (_: CharacterCodingException) {
                issues += "filename* bytes are not valid $charsetName"; null
            }
        }

        /**
         * Header strings reach us as ISO-8859-1 code points. Servers often send raw UTF-8 bytes in
         * `filename=`; if every char is <= 0xFF and the bytes decode as UTF-8, use the UTF-8 reading.
         */
        fun repairLatin1Utf8(s: String, issues: MutableList<String>): String {
            if (s.all { it.code < 0x80 } || s.any { it.code > 0xFF }) return s
            val bytes = s.toByteArray(Charsets.ISO_8859_1)
            return try {
                val d = Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes)).toString()
                issues += "filename carried raw UTF-8 bytes (decoded)"
                d
            } catch (_: CharacterCodingException) {
                s
            }
        }
    }
}

/** File-name helpers shared by Content-Disposition and URL handling (Directive §16 path traversal). */
object FileNames {
    private val RESERVED = setOf("con", "prn", "aux", "nul") + (1..9).flatMap { listOf("com$it", "lpt$it") }

    /**
     * Makes a name safe for storage: keeps only the last path segment, replaces control and
     * reserved characters with '_', strips leading dots/spaces, avoids Windows device names
     * (SD cards may be FAT), and limits the UTF-8 length to 255 bytes keeping the extension.
     * Returns null if nothing usable remains.
     */
    fun sanitize(name: String): String? {
        var n = name.replace('\\', '/').substringAfterLast('/')
        n = buildString {
            for (c in n) append(if (c.code < 0x20 || c.code == 0x7F || c in "<>:\"|?*" || c == '\u0000') '_' else c)
        }
        n = n.trim().trimStart('.', ' ').trimEnd('.', ' ')
        if (n.isEmpty() || n == "_") return null
        val base = n.substringBefore('.').lowercase()
        if (base in RESERVED) n = "_$n"
        if (n.toByteArray(Charsets.UTF_8).size > 255) {
            val ext = extension(n)?.let { ".$it" } ?: ""
            var stem = n.removeSuffix(ext)
            while ((stem + ext).toByteArray(Charsets.UTF_8).size > 255 && stem.isNotEmpty()) stem = stem.dropLast(1)
            n = stem + ext
        }
        return n
    }

    /** Lower-case extension without the dot, or null. Handles a few double extensions (tar.gz). */
    fun extension(name: String?): String? {
        val n = name?.substringAfterLast('/')?.substringAfterLast('\\') ?: return null
        val dot = n.lastIndexOf('.')
        if (dot <= 0 || dot == n.length - 1) return null
        val ext = n.substring(dot + 1).lowercase()
        if (ext.length > 16 || !ext.all { it.isLetterOrDigit() || it == '-' || it == '+' || it == '_' }) return null
        return ext
    }

    /** Last path segment of a URL path, percent-decoded (lenient), or null. */
    fun lastSegment(path: String): String? {
        val seg = path.substringBefore('?').substringBefore('#').trimEnd('/').substringAfterLast('/')
        if (seg.isEmpty()) return null
        return try { URLDecoder.decode(seg.replace("+", "%2B"), "UTF-8") } catch (_: IllegalArgumentException) { seg }
    }
}
