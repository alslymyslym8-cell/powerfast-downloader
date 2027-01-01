package com.powerfast.mdm

/**
 * JSON for the engine's own list file (`downloads.json`), read and written without changing anything that is
 * not asked for: a number keeps the exact text it had (the engine reads 64-bit unsigned numbers and fractions
 * that a Long or a Double would not give back as they were), and an object keeps the order of its keys.
 * Values: [LinkedHashMap] (String keys), [ArrayList], String, [Num], Boolean and null.
 */
internal object MdmJson {
    /** A number as the file wrote it. */
    data class Num(val text: String)

    class Malformed(message: String) : Exception(message)

    fun number(value: Long): Num = Num(value.toString())

    fun parse(text: String): Any? {
        val p = Parser(text.removePrefix("\uFEFF"))
        p.space()
        val v = p.value(0)
        p.space()
        if (p.at < p.s.length) throw Malformed("text after the value")
        return v
    }

    fun write(value: Any?): String = StringBuilder().also { write(it, value) }.toString()

    private fun write(sb: StringBuilder, v: Any?) {
        when (v) {
            null -> sb.append("null")
            is Boolean -> sb.append(if (v) "true" else "false")
            is Num -> sb.append(v.text)
            is String -> quote(sb, v)
            is Map<*, *> -> {
                sb.append('{')
                var first = true
                for ((k, e) in v) {
                    if (!first) sb.append(',')
                    first = false
                    quote(sb, k as String)
                    sb.append(':')
                    write(sb, e)
                }
                sb.append('}')
            }
            is List<*> -> {
                sb.append('[')
                v.forEachIndexed { i, e ->
                    if (i > 0) sb.append(',')
                    write(sb, e)
                }
                sb.append(']')
            }
            else -> throw IllegalArgumentException("not a JSON value: ${v.javaClass.simpleName}")
        }
    }

    private fun quote(sb: StringBuilder, s: String) {
        sb.append('"')
        for (c in s) {
            when {
                c == '"' -> sb.append("\\\"")
                c == '\\' -> sb.append("\\\\")
                c == '\n' -> sb.append("\\n")
                c == '\r' -> sb.append("\\r")
                c == '\t' -> sb.append("\\t")
                c < ' ' -> sb.append("\\u").append(String.format("%04x", c.code))
                else -> sb.append(c)
            }
        }
        sb.append('"')
    }

    private class Parser(val s: String) {
        var at = 0

        fun space() {
            while (at < s.length && (s[at] == ' ' || s[at] == '\n' || s[at] == '\r' || s[at] == '\t')) at++
        }

        fun value(depth: Int): Any? {
            if (depth > MAX_DEPTH) throw Malformed("nested too deep")
            if (at >= s.length) throw Malformed("the text ends early")
            return when (val c = s[at]) {
                '{' -> obj(depth)
                '[' -> arr(depth)
                '"' -> str()
                't' -> word("true", true)
                'f' -> word("false", false)
                'n' -> word("null", null)
                else -> if (c == '-' || c in '0'..'9') num() else throw Malformed("an unexpected character at $at")
            }
        }

        private fun word(w: String, v: Any?): Any? {
            if (!s.startsWith(w, at)) throw Malformed("an unexpected word at $at")
            at += w.length
            return v
        }

        private fun obj(depth: Int): LinkedHashMap<String, Any?> {
            val out = LinkedHashMap<String, Any?>()
            at++
            space()
            if (at < s.length && s[at] == '}') {
                at++
                return out
            }
            while (true) {
                space()
                if (at >= s.length || s[at] != '"') throw Malformed("a key was expected at $at")
                val k = str()
                space()
                if (at >= s.length || s[at] != ':') throw Malformed("':' was expected at $at")
                at++
                space()
                out[k] = value(depth + 1)
                space()
                if (at >= s.length) throw Malformed("the text ends early")
                when (s[at++]) {
                    ',' -> Unit
                    '}' -> return out
                    else -> throw Malformed("',' or '}' was expected at ${at - 1}")
                }
            }
        }

        private fun arr(depth: Int): ArrayList<Any?> {
            val out = ArrayList<Any?>()
            at++
            space()
            if (at < s.length && s[at] == ']') {
                at++
                return out
            }
            while (true) {
                space()
                out += value(depth + 1)
                space()
                if (at >= s.length) throw Malformed("the text ends early")
                when (s[at++]) {
                    ',' -> Unit
                    ']' -> return out
                    else -> throw Malformed("',' or ']' was expected at ${at - 1}")
                }
            }
        }

        private fun str(): String {
            val sb = StringBuilder()
            at++
            while (true) {
                if (at >= s.length) throw Malformed("a text does not end")
                val c = s[at++]
                when {
                    c == '"' -> return sb.toString()
                    c == '\\' -> {
                        if (at >= s.length) throw Malformed("a text does not end")
                        when (val e = s[at++]) {
                            '"', '\\', '/' -> sb.append(e)
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (at + 4 > s.length) throw Malformed("a text does not end")
                                sb.append((s.substring(at, at + 4).toIntOrNull(16) ?: throw Malformed("a bad \\u escape at $at")).toChar())
                                at += 4
                            }
                            else -> throw Malformed("a bad escape at ${at - 1}")
                        }
                    }
                    c < ' ' -> throw Malformed("a control character in a text at ${at - 1}")
                    else -> sb.append(c)
                }
            }
        }

        private fun num(): Num {
            val from = at
            while (at < s.length && (s[at] in '0'..'9' || s[at] == '-' || s[at] == '+' || s[at] == '.' || s[at] == 'e' || s[at] == 'E')) at++
            val t = s.substring(from, at)
            if (!NUMBER.matches(t)) throw Malformed("a bad number at $from")
            return Num(t)
        }
    }

    private const val MAX_DEPTH = 200
    private val NUMBER = Regex("""-?(0|[1-9][0-9]*)(\.[0-9]+)?([eE][+-]?[0-9]+)?""")
}
