package com.powerfast.torrent.logic

/**
 * X23: rules written by the user that block torrent peers by several behaviours together. One rule per line, `#` starts
 * a comment. Example: `uploaded > 50 MB and progress < 1 and seconds > 120` blocks a peer that takes much and
 * never reports progress.
 *
 * Values: client, ip (text); uploaded, downloaded, size (bytes); up, down (bytes per second); progress, torrent
 * (percent); seconds (since first seen); private (true or false).
 * Words: and, or, not, contains, starts, matches, + - * /, < <= > >= = !=, brackets; numbers may end in KB, MB, GB or %.
 */
class PeerRules private constructor(private val rules: List<Rule>) {
    class Peer(
        val client: String, val ip: String, val uploaded: Long, val downloaded: Long, val up: Long, val down: Long,
        val progress: Double, val torrent: Double, val size: Long, val seconds: Long, val private: Boolean,
    )

    private class Rule(val text: String, val test: (Peer) -> Any)

    val isEmpty: Boolean get() = rules.isEmpty()

    /** The text of the first rule that fits, or null. */
    fun match(p: Peer): String? = rules.firstOrNull { it.test(p) == true }?.text

    class BadRule(val line: Int, message: String) : IllegalArgumentException(message)

    companion object {
        /** A careful start: peers that take and never give, and clients known only to take. */
        val DEFAULT = """
            # Takes a lot and its progress does not move
            uploaded > 100 MB and progress < 1 and seconds > 300
            # Took more than the whole torrent
            uploaded > size * 1.5 and progress < 90 and size > 50 MB
            # Clients that only take
            client contains "xunlei" or client contains "-XL00" or client starts "XL"
        """.trimIndent()

        fun parse(text: String): PeerRules = PeerRules(text.lines().mapIndexedNotNull { i, l ->
            val t = l.trim()
            if (t.isEmpty() || t.startsWith("#")) null
            else try { Rule(t, Parser(t).all()) } catch (e: IllegalArgumentException) { throw BadRule(i + 1, e.message ?: "?") }
        })
    }

    private class Parser(s: String) {
        private val t: List<String> = TOKEN.findAll(s).map { it.value }.toList().also { l -> if (l.sumOf { it.length } != s.count { !it.isWhitespace() } + l.sumOf { x -> x.count(Char::isWhitespace) }) throw IllegalArgumentException("unknown character") }
        private var i = 0
        private fun peek() = t.getOrNull(i)?.lowercase()
        private fun next() = t.getOrNull(i++) ?: throw IllegalArgumentException("the rule ends too early")
        private fun take(vararg w: String): String? = peek()?.takeIf { it in w }?.also { i++ }

        fun all(): (Peer) -> Any { val e = or(); if (i < t.size) throw IllegalArgumentException("unexpected \"${t[i]}\""); return bool(e) }

        private fun bool(e: (Peer) -> Any): (Peer) -> Any { if (e(PROBE) !is Boolean) throw IllegalArgumentException("a comparison is missing"); return e }
        private fun num(e: (Peer) -> Any): (Peer) -> Double { if (e(PROBE) !is Double) throw IllegalArgumentException("a number is missing"); return { p -> e(p) as Double } }
        private fun str(e: (Peer) -> Any): (Peer) -> String { if (e(PROBE) !is String) throw IllegalArgumentException("a text is missing"); return { p -> e(p) as String } }

        private fun or(): (Peer) -> Any { var a = and(); while (take("or") != null) { val l = bool(a); val r = bool(and()); a = { p -> l(p) == true || r(p) == true } }; return a }
        private fun and(): (Peer) -> Any { var a = not(); while (take("and") != null) { val l = bool(a); val r = bool(not()); a = { p -> l(p) == true && r(p) == true } }; return a }
        private fun not(): (Peer) -> Any = if (take("not") != null) bool(not()).let { e -> { p: Peer -> e(p) != true } } else compare()

        private fun compare(): (Peer) -> Any {
            val a = sum()
            val op = take("<", "<=", ">", ">=", "=", "==", "!=", "contains", "starts", "matches") ?: return a
            val b = sum()
            if (op == "contains" || op == "starts") { val l = str(a); val r = str(b); return if (op == "contains") { p -> l(p).contains(r(p), true) } else { p -> l(p).startsWith(r(p), true) } }
            if (op == "matches") {
                val l = str(a)
                val re = try { Regex(str(b)(PROBE), RegexOption.IGNORE_CASE) } catch (e: java.util.regex.PatternSyntaxException) { throw IllegalArgumentException("the pattern is not valid") }
                return { p -> re.containsMatchIn(l(p).take(200)) }
            }
            if (op == "=" || op == "==" || op == "!=") {
                if (a(PROBE)::class != b(PROBE)::class) throw IllegalArgumentException("the two sides do not fit together")
                val same: (Peer) -> Boolean = { p -> val x = a(p); val y = b(p); if (x is String && y is String) x.equals(y, true) else x == y }
                return if (op == "!=") { p -> !same(p) } else same
            }
            val l = num(a); val r = num(b)
            return when (op) { "<" -> { p -> l(p) < r(p) }; "<=" -> { p -> l(p) <= r(p) }; ">" -> { p -> l(p) > r(p) }; else -> { p -> l(p) >= r(p) } }
        }

        private fun sum(): (Peer) -> Any { var a = product(); while (true) { val op = take("+", "-") ?: return a; val l = num(a); val r = num(product()); a = if (op == "+") { p -> l(p) + r(p) } else { p -> l(p) - r(p) } } }
        private fun product(): (Peer) -> Any { var a = value(); while (true) { val op = take("*", "/") ?: return a; val l = num(a); val r = num(value()); a = if (op == "*") { p -> l(p) * r(p) } else { p -> r(p).let { d -> if (d == 0.0) 0.0 else l(p) / d } } } }

        private fun value(): (Peer) -> Any {
            val w = next()
            if (w == "(") { val e = or(); if (take(")") == null) throw IllegalArgumentException("a closing bracket is missing"); return e }
            if (w[0] == '"') { val s = w.substring(1, w.length - 1); return { s } }
            if (w[0].isDigit()) {
                val n = w.toDouble() * when (take("kb", "mb", "gb", "%")) { "kb" -> 1024.0; "mb" -> 1048576.0; "gb" -> 1073741824.0; else -> 1.0 }
                return { n }
            }
            return when (w.lowercase()) {
                "client" -> { p -> p.client }
                "ip" -> { p -> p.ip }
                "uploaded" -> { p -> p.uploaded.toDouble() }
                "downloaded" -> { p -> p.downloaded.toDouble() }
                "up" -> { p -> p.up.toDouble() }
                "down" -> { p -> p.down.toDouble() }
                "progress" -> { p -> p.progress }
                "torrent" -> { p -> p.torrent }
                "size" -> { p -> p.size.toDouble() }
                "seconds" -> { p -> p.seconds.toDouble() }
                "private" -> { p -> p.private }
                "true" -> { _ -> true }
                "false" -> { _ -> false }
                else -> throw IllegalArgumentException("unknown word \"$w\"")
            }
        }

        private companion object {
            val TOKEN = Regex("\"[^\"]*\"|\\d+(?:\\.\\d+)?|[A-Za-z]+|<=|>=|==|!=|[<>=()+*/%-]")
            val PROBE = Peer("", "", 0, 0, 0, 0, 0.0, 0.0, 0, 0, false)
        }
    }
}

/** R21: what the user typed, as a safe full-text query: every word must occur, the last one may be unfinished. */
object IndexQuery {
    fun fts(text: String): String? = Regex("[\\p{L}\\p{N}]+").findAll(text).map { it.value }.take(8).toList()
        .takeIf { it.isNotEmpty() }?.joinToString(" ") { "\"$it*\"" }
}
