package com.powerfast.discovery.util

/**
 * Minimal JSON writer and reader (RFC 8259) so the module needs no third-party dependency.
 * Writer accepts Map (string keys), Iterable/Array, String, Number, Boolean, null, Enum.
 */
object Json {
    fun write(value: Any?, indent: Boolean = true): String {
        val sb = StringBuilder()
        write(sb, value, if (indent) 0 else -1)
        return sb.toString()
    }

    private fun nl(sb: StringBuilder, level: Int) {
        if (level < 0) return
        sb.append('\n')
        repeat(level) { sb.append("  ") }
    }

    private fun write(sb: StringBuilder, v: Any?, level: Int) {
        val next = if (level < 0) -1 else level + 1
        when (v) {
            null -> sb.append("null")
            is String -> quote(sb, v)
            is Boolean -> sb.append(v)
            is Double -> if (v.isNaN() || v.isInfinite()) sb.append("null") else sb.append(v)
            is Float -> write(sb, v.toDouble(), level)
            is Number -> sb.append(v)
            is Enum<*> -> quote(sb, v.name)
            is Map<*, *> -> {
                if (v.isEmpty()) { sb.append("{}"); return }
                sb.append('{')
                var first = true
                for ((k, value) in v) {
                    if (!first) sb.append(',')
                    first = false
                    nl(sb, next)
                    quote(sb, k.toString())
                    sb.append(if (level < 0) ":" else ": ")
                    write(sb, value, next)
                }
                nl(sb, level)
                sb.append('}')
            }
            is Iterable<*> -> writeList(sb, v.toList(), level)
            is Array<*> -> writeList(sb, v.toList(), level)
            is IntArray -> writeList(sb, v.toList(), level)
            else -> quote(sb, v.toString())
        }
    }

    private fun writeList(sb: StringBuilder, list: List<Any?>, level: Int) {
        if (list.isEmpty()) { sb.append("[]"); return }
        val next = if (level < 0) -1 else level + 1
        sb.append('[')
        list.forEachIndexed { i, e ->
            if (i > 0) sb.append(',')
            nl(sb, next)
            write(sb, e, next)
        }
        nl(sb, level)
        sb.append(']')
    }

    fun quote(sb: StringBuilder, s: String) {
        sb.append('"')
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                else -> if (c < ' ' || c == ' ' || c == ' ') sb.append(String.format("\\u%04x", c.code)) else sb.append(c)
            }
        }
        sb.append('"')
    }

    class ParseException(message: String) : RuntimeException(message)

    /** Parses a complete JSON text into Map/List/String/Double/Long/Boolean/null. */
    fun parse(text: String): Any? {
        val p = Parser(text)
        p.ws()
        val v = p.value()
        p.ws()
        if (p.i != text.length) throw ParseException("trailing data at ${p.i}")
        return v
    }

    private class Parser(val s: String) {
        var i = 0
        fun ws() { while (i < s.length && s[i] in " \t\r\n") i++ }
        fun value(): Any? {
            if (i >= s.length) throw ParseException("unexpected end")
            return when (s[i]) {
                '{' -> obj()
                '[' -> arr()
                '"' -> str()
                't' -> lit("true", true)
                'f' -> lit("false", false)
                'n' -> lit("null", null)
                else -> num()
            }
        }
        fun lit(w: String, v: Any?): Any? {
            if (!s.startsWith(w, i)) throw ParseException("bad literal at $i")
            i += w.length
            return v
        }
        fun obj(): Map<String, Any?> {
            val m = LinkedHashMap<String, Any?>()
            i++; ws()
            if (i < s.length && s[i] == '}') { i++; return m }
            while (true) {
                ws()
                if (i >= s.length || s[i] != '"') throw ParseException("expected key at $i")
                val k = str()
                ws()
                if (i >= s.length || s[i] != ':') throw ParseException("expected ':' at $i")
                i++; ws()
                m[k] = value()
                ws()
                if (i >= s.length) throw ParseException("unterminated object")
                if (s[i] == ',') { i++; continue }
                if (s[i] == '}') { i++; return m }
                throw ParseException("expected ',' or '}' at $i")
            }
        }
        fun arr(): List<Any?> {
            val l = ArrayList<Any?>()
            i++; ws()
            if (i < s.length && s[i] == ']') { i++; return l }
            while (true) {
                ws(); l += value(); ws()
                if (i >= s.length) throw ParseException("unterminated array")
                if (s[i] == ',') { i++; continue }
                if (s[i] == ']') { i++; return l }
                throw ParseException("expected ',' or ']' at $i")
            }
        }
        fun str(): String {
            val sb = StringBuilder()
            i++
            while (true) {
                if (i >= s.length) throw ParseException("unterminated string")
                val c = s[i++]
                when {
                    c == '"' -> return sb.toString()
                    c == '\\' -> {
                        if (i >= s.length) throw ParseException("bad escape")
                        when (val e = s[i++]) {
                            '"' -> sb.append('"'); '\\' -> sb.append('\\'); '/' -> sb.append('/')
                            'b' -> sb.append('\b'); 'f' -> sb.append('\u000C'); 'n' -> sb.append('\n')
                            'r' -> sb.append('\r'); 't' -> sb.append('\t')
                            'u' -> {
                                if (i + 4 > s.length) throw ParseException("bad unicode escape")
                                sb.append(s.substring(i, i + 4).toInt(16).toChar()); i += 4
                            }
                            else -> throw ParseException("bad escape '$e'")
                        }
                    }
                    c < ' ' -> throw ParseException("control character in string")
                    else -> sb.append(c)
                }
            }
        }
        fun num(): Any {
            val st = i
            while (i < s.length && s[i] in "+-0123456789.eE") i++
            val t = s.substring(st, i)
            if (t.isEmpty()) throw ParseException("unexpected '${s[st]}' at $st")
            return t.toLongOrNull() ?: t.toDoubleOrNull() ?: throw ParseException("bad number '$t'")
        }
    }
}
