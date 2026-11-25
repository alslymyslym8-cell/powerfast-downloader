package com.powerfast.innovations.common

/**
 * Minimal JSON reader/writer (objects = LinkedHashMap, arrays = List, numbers = Long or Double, strings,
 * booleans, null). Keeps :innovations free of third-party dependencies. Output is deterministic (insertion
 * order), which the signed/hashed manifests rely on.
 */
object Json {
    fun write(v: Any?): String = StringBuilder().also { write(v, it) }.toString()

    private fun write(v: Any?, sb: StringBuilder) {
        when (v) {
            null -> sb.append("null")
            is Boolean -> sb.append(v)
            is Int, is Long, is Short, is Byte -> sb.append(v.toString())
            is Number -> sb.append(if (v.toDouble().isFinite()) v.toString() else "null")
            is Map<*, *> -> {
                sb.append('{'); var first = true
                for ((k, x) in v) { if (!first) sb.append(','); first = false; quote(k.toString(), sb); sb.append(':'); write(x, sb) }
                sb.append('}')
            }
            is Iterable<*> -> { sb.append('['); var first = true; for (x in v) { if (!first) sb.append(','); first = false; write(x, sb) }; sb.append(']') }
            else -> quote(v.toString(), sb)
        }
    }

    private fun quote(s: String, sb: StringBuilder) {
        sb.append('"')
        for (c in s) when {
            c == '"' -> sb.append("\\\""); c == '\\' -> sb.append("\\\\"); c == '\n' -> sb.append("\\n")
            c == '\r' -> sb.append("\\r"); c == '\t' -> sb.append("\\t")
            c < ' ' || c in '‪'..'‮' || c in '⁦'..'⁩' -> sb.append("\\u").append(c.code.toString(16).padStart(4, '0'))
            else -> sb.append(c)
        }
        sb.append('"')
    }

    class ParseException(message: String) : IllegalArgumentException(message)

    /** Parses [text]; throws [ParseException] on malformed input or nesting deeper than 64 levels. */
    fun parse(text: String): Any? { val p = P(text); p.ws(); val v = p.value(0); p.ws(); if (p.i != text.length) throw ParseException("trailing data at ${p.i}"); return v }

    @Suppress("UNCHECKED_CAST")
    fun obj(text: String): Map<String, Any?> = parse(text) as? Map<String, Any?> ?: throw ParseException("not an object")

    private class P(val s: String) {
        var i = 0
        fun ws() { while (i < s.length && s[i].isWhitespace()) i++ }
        fun fail(m: String): Nothing = throw ParseException("$m at $i")
        fun value(depth: Int): Any? {
            if (depth > 64) fail("too deep")
            if (i >= s.length) fail("end of input")
            return when (val c = s[i]) {
                '{' -> { i++; val m = LinkedHashMap<String, Any?>(); ws()
                    if (peek() == '}') { i++; return m }
                    while (true) { ws(); if (peek() != '"') fail("key expected"); val k = string(); ws(); if (peek() != ':') fail("':' expected"); i++; ws(); m[k] = value(depth + 1); ws()
                        when (peek()) { ',' -> i++; '}' -> { i++; return m }; else -> fail("',' or '}' expected") } } }
                '[' -> { i++; val l = ArrayList<Any?>(); ws()
                    if (peek() == ']') { i++; return l }
                    while (true) { ws(); l += value(depth + 1); ws()
                        when (peek()) { ',' -> i++; ']' -> { i++; return l }; else -> fail("',' or ']' expected") } } }
                '"' -> string()
                't' -> lit("true", true); 'f' -> lit("false", false); 'n' -> lit("null", null)
                else -> if (c == '-' || c.isDigit()) number() else fail("unexpected '$c'")
            }
        }
        fun peek(): Char = if (i < s.length) s[i] else fail("end of input")
        fun lit(w: String, v: Any?): Any? { if (!s.startsWith(w, i)) fail("bad literal"); i += w.length; return v }
        fun number(): Any { val st = i; if (s[i] == '-') i++
            while (i < s.length && (s[i].isDigit() || s[i] in ".eE+-")) i++
            val t = s.substring(st, i); return t.toLongOrNull() ?: t.toDoubleOrNull() ?: fail("bad number") }
        fun string(): String { i++; val sb = StringBuilder()
            while (true) { if (i >= s.length) fail("unterminated string"); val c = s[i++]
                when (c) { '"' -> return sb.toString()
                    '\\' -> { if (i >= s.length) fail("bad escape"); when (val e = s[i++]) { 'n' -> sb.append('\n'); 'r' -> sb.append('\r'); 't' -> sb.append('\t'); 'b' -> sb.append('\b'); 'f' -> sb.append('\u000C')
                        'u' -> { if (i + 4 > s.length) fail("bad \\u"); sb.append((s.substring(i, i + 4).toIntOrNull(16) ?: fail("bad \\u")).toChar()); i += 4 }
                        else -> sb.append(e) } }
                    else -> sb.append(c) } } }
    }
}

fun Map<String, Any?>.str(k: String): String? = this[k] as? String
fun Map<String, Any?>.long(k: String): Long? = (this[k] as? Number)?.toLong()
fun Map<String, Any?>.bool(k: String): Boolean? = this[k] as? Boolean
@Suppress("UNCHECKED_CAST") fun Map<String, Any?>.list(k: String): List<Any?> = this[k] as? List<Any?> ?: emptyList()
@Suppress("UNCHECKED_CAST") fun Map<String, Any?>.map(k: String): Map<String, Any?>? = this[k] as? Map<String, Any?>
