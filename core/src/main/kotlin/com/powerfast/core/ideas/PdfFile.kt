package com.powerfast.core.ideas

import com.powerfast.core.unique.RangeReader
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.zip.Inflater

/**
 * Ideas 8 and 13: a PDF that is somewhere else. The table at its end says where every part is, so single pages can be
 * taken out without the rest, and the text can be read without a PDF program. Locked files are refused.
 */
class PdfFile(private val site: RangeReader) {
    data class Name(val v: String)
    data class Ref(val num: Int, val gen: Int)
    class Str(val b: ByteArray)
    class Stream(val dict: Map<String, Any?>, val raw: ByteArray)
    private object End

    /** Bytes that were asked from the site. */
    var fetched = 0L
        private set

    // ---- reading through a small store, so that neighbouring parts cost one request ----

    private val blocks = object : LinkedHashMap<Long, ByteArray>(16, 0.75f, true) { override fun removeEldestEntry(e: Map.Entry<Long, ByteArray>) = size > 512 }

    private fun bytes(from: Long, want: Int): ByteArray {
        val length = minOf(want.toLong(), site.size - from).toInt()
        if (from < 0 || length <= 0) throw IOException("damaged PDF")
        val first = from / BLOCK; val last = (from + length - 1) / BLOCK
        val out = ByteArray(length)
        var k = first
        while (k <= last) {
            var b = blocks[k]
            if (b == null) {
                // All missing neighbours in one request.
                var e = k
                while (e < last && blocks[e + 1] == null && e - k < 4095) e++
                val a = k * BLOCK; val n = (minOf((e + 1) * BLOCK, site.size) - a).toInt()
                val all = site.read(a, n); fetched += n
                for (x in k..e) { val o = ((x - k) * BLOCK).toInt(); val part = all.copyOfRange(o, minOf(all.size, o + BLOCK.toInt())); put(part, x * BLOCK, out, from); blocks[x] = part }
                k = e + 1
                continue
            }
            put(b, k * BLOCK, out, from)
            k++
        }
        return out
    }

    private fun put(b: ByteArray, at: Long, out: ByteArray, from: Long) {
        val a = maxOf(at, from); val z = minOf(at + b.size, from + out.size)
        if (z > a) b.copyInto(out, (a - from).toInt(), (a - at).toInt(), (z - at).toInt())
    }

    // ---- the language of PDF ----

    private class Short : IOException("the part is longer")

    private inner class Lexer(val b: ByteArray, var p: Int = 0, val whole: Boolean = true) {
        fun end(): Nothing = if (whole) throw IOException("damaged PDF") else throw Short()
        fun white(c: Int) = c == 32 || c in 9..10 || c in 12..13 || c == 0
        fun delim(c: Int) = c.toChar() in "()<>[]{}/%"
        fun skip() {
            while (p < b.size) {
                val c = b[p].toInt()
                if (white(c)) p++ else if (c == '%'.code) { while (p < b.size && b[p].toInt() != 10 && b[p].toInt() != 13) p++ } else return
            }
        }

        fun word(): String { val s = p; while (p < b.size && !white(b[p].toInt()) && !delim(b[p].toInt())) p++; if (p == b.size && !whole) end(); return String(b, s, p - s, Charsets.ISO_8859_1) }

        /** A value, an operator as a plain String, or [End] for a closing bracket or the end. */
        fun next(depth: Int = 0): Any? {
            if (depth > 100) throw IOException("damaged PDF")
            skip()
            if (p >= b.size) return if (whole) End else end()
            when (val c = b[p].toInt().toChar()) {
                '/' -> { p++; val w = word(); return Name(if ('#' in w) Regex("#([0-9A-Fa-f]{2})").replace(w) { it.groupValues[1].toInt(16).toChar().toString() } else w) }
                '(' -> return text()
                '[' -> { p++; val l = ArrayList<Any?>(); while (true) { val v = item(depth + 1); if (v === End) return l; l += v } }
                '<' -> {
                    if (p + 1 >= b.size) end()
                    if (b[p + 1].toInt() != '<'.code) { p++; val s = p; while (p < b.size && b[p].toInt() != '>'.code) p++; if (p >= b.size) end(); val h = String(b, s, p++ - s, Charsets.ISO_8859_1).filter { it.isLetterOrDigit() }.let { if (it.length % 2 == 1) it + "0" else it }; return Str(ByteArray(h.length / 2) { (h.substring(2 * it, 2 * it + 2).toIntOrNull(16) ?: 0).toByte() }) }
                    p += 2
                    val m = LinkedHashMap<String, Any?>()
                    while (true) { val k = next(depth + 1); if (k === End) return m; val v = item(depth + 1); if (v === End) return m; if (k is Name) m[k.v] = v }
                }
                '>' -> { p++; if (p < b.size && b[p].toInt() == '>'.code) p++; return End }
                ']' -> { p++; return End }
                '{', '}', ')' -> { p++; return c.toString() }
                else -> {
                    val w = word()
                    if (w.isEmpty()) { p++; return null }
                    val f = w[0]
                    if (f.isDigit() || f in "+-.") { w.toLongOrNull()?.let { return it }; w.toDoubleOrNull()?.let { return it }; return 0L }
                    return when (w) { "true" -> true; "false" -> false; "null" -> null; else -> w }
                }
            }
        }

        /** Like [next], and "12 0 R" becomes a reference. */
        fun item(depth: Int = 0): Any? {
            val v = next(depth)
            if (v !is Long || v < 0 || v > Int.MAX_VALUE) return v
            val back = p
            val g = try { next(depth) } catch (e: Short) { throw e }
            if (g is Long && g in 0..65535) { skip(); if (p >= b.size && !whole) end(); if (p < b.size && b[p].toInt() == 'R'.code && (p + 1 >= b.size || white(b[p + 1].toInt()) || delim(b[p + 1].toInt()))) { p++; return Ref(v.toInt(), g.toInt()) } }
            p = back
            return v
        }

        private fun text(): Str {
            p++
            val o = ByteArrayOutputStream(); var deep = 1
            while (true) {
                if (p >= b.size) end()
                val c = b[p++].toInt() and 255
                when (c.toChar()) {
                    '(' -> { deep++; o.write(c) }
                    ')' -> { if (--deep == 0) return Str(o.toByteArray()); o.write(c) }
                    '\\' -> {
                        if (p >= b.size) end()
                        when (val e = (b[p++].toInt() and 255).toChar()) {
                            'n' -> o.write(10); 'r' -> o.write(13); 't' -> o.write(9); 'b' -> o.write(8); 'f' -> o.write(12)
                            '\r' -> if (p < b.size && b[p].toInt() == 10) p++
                            '\n' -> Unit
                            in '0'..'7' -> { var v = e - '0'; var n = 1; while (n < 3 && p < b.size && b[p].toInt().toChar() in '0'..'7') { v = v * 8 + (b[p++].toInt() - 48); n++ }; o.write(v) }
                            else -> o.write(e.code)
                        }
                    }
                    else -> o.write(c)
                }
            }
        }
    }

    // ---- where everything is ----

    private class Place(val at: Long, val inside: Int, val index: Int)
    private val places = HashMap<Int, Place>()
    private val root: Map<String, Any?>
    private val loaded = HashMap<Int, Any?>()
    private val packs = HashMap<Int, Pair<List<Pair<Int, Int>>, ByteArray>>()

    init {
        if (!String(bytes(0, 1024), Charsets.ISO_8859_1).contains("%PDF-")) throw IOException("this is not a PDF")
        val tail = minOf(2048L, site.size).toInt()
        val end = String(bytes(site.size - tail, tail), Charsets.ISO_8859_1)
        val first = Regex("startxref\\s+(\\d+)").findAll(end).lastOrNull()?.groupValues?.get(1)?.toLongOrNull() ?: throw IOException("the table of this PDF is missing")
        var found: Map<String, Any?>? = null
        val todo = ArrayDeque(listOf(first)); val seen = HashSet<Long>()
        while (todo.isNotEmpty()) {
            val at = todo.removeFirst()
            if (!seen.add(at) || seen.size > 200) continue
            val t = table(at)
            if (t["Encrypt"] != null) throw IOException("this PDF is locked")
            if (found == null) found = t
            (t["XRefStm"] as? Long)?.let { todo.addFirst(it) }
            (t["Prev"] as? Number)?.toLong()?.let { todo += it }
        }
        root = dict(found!!["Root"]) ?: throw IOException("damaged PDF")
    }

    private fun <T> growing(at: Long, f: (ByteArray, Boolean) -> T): T {
        var n = 4096
        while (true) {
            val whole = at + n >= site.size || n >= MAX_PART
            try { return f(bytes(at, n), whole) } catch (e: Short) { n *= 4 }
        }
    }

    private fun table(at: Long): Map<String, Any?> {
        val head = String(bytes(at, 32), Charsets.ISO_8859_1).trimStart()
        if (!head.startsWith("xref")) {
            val s = read(at) as? Stream ?: throw IOException("the table of this PDF is damaged")
            val d = decode(s); val w = (s.dict["W"] as? List<*>)?.map { (it as Number).toInt() } ?: throw IOException("damaged PDF")
            val size = (s.dict["Size"] as Number).toInt()
            val index = (s.dict["Index"] as? List<*>)?.map { (it as Number).toInt() } ?: listOf(0, size)
            var p = 0
            fun num(n: Int, default: Long): Long { if (n == 0) return default; var v = 0L; repeat(n) { v = (v shl 8) or (d[p++].toLong() and 255) }; return v }
            for ((a, c) in index.chunked(2).map { it[0] to it[1] }) for (k in a until a + c) {
                if (p + w.sum() > d.size) break
                val type = num(w[0], 1); val x = num(w[1], 0); val y = num(w[2], 0)
                if (type == 1L) places.putIfAbsent(k, Place(x, 0, 0)) else if (type == 2L) places.putIfAbsent(k, Place(0, x.toInt(), y.toInt())) else places.putIfAbsent(k, Place(-1, 0, 0))
            }
            return s.dict
        }
        return growing(at) { b, whole ->
            val l = Lexer(b, 0, whole)
            l.skip(); l.word()
            val new = ArrayList<Pair<Int, Place>>()
            while (true) {
                val a = l.next()
                if (a == "trailer") break
                if (a !is Long) throw IOException("the table of this PDF is damaged")
                val c = l.next() as? Long ?: throw IOException("the table of this PDF is damaged")
                for (k in 0 until c) { val o = l.next() as? Long ?: throw IOException("damaged PDF"); l.next(); val used = l.next() == "n"; new += (a + k).toInt() to Place(if (used) o else -1, 0, 0) }
            }
            @Suppress("UNCHECKED_CAST")
            val t = l.next() as? Map<String, Any?> ?: throw IOException("damaged PDF")
            new.forEach { (k, v) -> places.putIfAbsent(k, v) }
            t
        }
    }

    /** The object written at [at]. */
    private fun read(at: Long): Any? {
        var bodyAt = 0L
        val v = growing(at) { b, whole ->
            val l = Lexer(b, 0, whole)
            if (l.next() !is Long || l.next() !is Long || l.next() != "obj") throw IOException("damaged PDF")
            val v = l.item()
            l.skip()
            if (v is Map<*, *>) {
                if (!whole && l.p + 8 > b.size) throw Short()
                if (l.p + 6 <= b.size && String(b, l.p, 6, Charsets.ISO_8859_1) == "stream") {
                    var p = l.p + 6
                    if (p < b.size && b[p].toInt() == 13) p++
                    if (p < b.size && b[p].toInt() == 10) p++
                    bodyAt = at + p
                }
            }
            v
        }
        if (bodyAt == 0L) return v
        @Suppress("UNCHECKED_CAST") val d = v as Map<String, Any?>
        val n = (get(d["Length"]) as? Number)?.toLong() ?: throw IOException("damaged PDF")
        if (n > MAX_PART * 4L) throw IOException("a part of this PDF is too large")
        return Stream(d, if (n <= 0) ByteArray(0) else bytes(bodyAt, n.toInt()))
    }

    fun get(v: Any?): Any? {
        if (v !is Ref) return v
        if (v.num in loaded) return loaded[v.num]
        val p = places[v.num] ?: return null
        val o = if (p.at < 0) null else if (p.inside > 0) packed(p, v.num) else read(p.at)
        // Pictures are not kept in memory.
        if (o !is Stream || o.raw.size < 256 * 1024) loaded[v.num] = o
        return o
    }

    private fun packed(p: Place, num: Int): Any? {
        val (list, data) = packs.getOrPut(p.inside) {
            val s = get(Ref(p.inside, 0)) as? Stream ?: throw IOException("damaged PDF")
            val d = decode(s); val n = (get(s.dict["N"]) as Number).toInt(); val first = (get(s.dict["First"]) as Number).toInt()
            val l = Lexer(d)
            List(n) { (l.next() as Long).toInt() to first + (l.next() as Long).toInt() } to d
        }
        val at = list.getOrNull(p.index)?.takeIf { it.first == num } ?: list.firstOrNull { it.first == num } ?: return null
        return Lexer(data, at.second).item()
    }

    @Suppress("UNCHECKED_CAST")
    private fun dict(v: Any?): Map<String, Any?>? = when (val o = get(v)) { is Map<*, *> -> o as Map<String, Any?>; is Stream -> o.dict; else -> null }

    private fun decode(s: Stream): ByteArray {
        val filters = when (val f = get(s.dict["Filter"])) { null -> emptyList(); is List<*> -> f.map { get(it) }; else -> listOf(f) }
        val parms = when (val f = get(s.dict["DecodeParms"])) { is List<*> -> f.map { dict(it) }; is Map<*, *> -> listOf(dict(f)); else -> emptyList() }
        var b = s.raw
        filters.forEachIndexed { i, f ->
            b = when ((f as? Name)?.v) {
                "FlateDecode", "Fl" -> predict(inflate(b), parms.getOrNull(i))
                "ASCIIHexDecode", "AHx" -> String(b, Charsets.ISO_8859_1).substringBefore('>').filter { it.isLetterOrDigit() }.chunked(2).map { it.padEnd(2, '0').toInt(16).toByte() }.toByteArray()
                "ASCII85Decode", "A85" -> ascii85(b)
                else -> throw IOException("this PDF packs its text in an unusual way")
            }
        }
        return b
    }

    private fun inflate(b: ByteArray): ByteArray {
        val i = Inflater(); i.setInput(b)
        val o = ByteArrayOutputStream(b.size * 4); val buf = ByteArray(64 * 1024)
        try {
            while (!i.finished()) { val n = try { i.inflate(buf) } catch (e: java.util.zip.DataFormatException) { if (o.size() > 0) break; throw IOException("damaged PDF") }; if (n == 0 && (i.needsInput() || i.needsDictionary())) break; o.write(buf, 0, n); if (o.size() > MAX_PART * 4) throw IOException("a part of this PDF is too large") }
        } finally { i.end() }
        return o.toByteArray()
    }

    private fun ascii85(b: ByteArray): ByteArray {
        val o = ByteArrayOutputStream(); val g = ArrayList<Int>()
        fun flush(n: Int) { var v = 0L; for (k in 0 until 5) v = v * 85 + g.getOrElse(k) { 84 }; for (k in 0 until n) o.write((v ushr (24 - 8 * k)).toInt()); g.clear() }
        for (x in b) { val c = x.toInt().toChar(); if (c == '~') break; if (c == 'z' && g.isEmpty()) { repeat(4) { o.write(0) }; continue }; if (c in '!'..'u') { g += c - '!'; if (g.size == 5) flush(4) } }
        if (g.size > 1) flush(g.size - 1)
        return o.toByteArray()
    }

    private fun predict(b: ByteArray, p: Map<String, Any?>?): ByteArray {
        fun n(k: String, d: Int) = (get(p?.get(k)) as? Number)?.toInt() ?: d
        val kind = n("Predictor", 1)
        if (kind < 10) return if (kind == 1) b else throw IOException("this PDF packs its text in an unusual way")
        val each = maxOf(1, n("Colors", 1) * n("BitsPerComponent", 8) / 8); val row = (n("Columns", 1) * n("Colors", 1) * n("BitsPerComponent", 8) + 7) / 8
        val rows = b.size / (row + 1)
        val o = ByteArray(rows * row)
        for (r in 0 until rows) {
            val f = b[r * (row + 1)].toInt()
            for (c in 0 until row) {
                val left = if (c >= each) o[r * row + c - each].toInt() and 255 else 0
                val up = if (r > 0) o[(r - 1) * row + c].toInt() and 255 else 0
                val corner = if (r > 0 && c >= each) o[(r - 1) * row + c - each].toInt() and 255 else 0
                val add = when (f) { 1 -> left; 2 -> up; 3 -> (left + up) / 2; 4 -> { val e = left + up - corner; val x = Math.abs(e - left); val y = Math.abs(e - up); val z = Math.abs(e - corner); if (x <= y && x <= z) left else if (y <= z) up else corner }; else -> 0 }
                o[r * row + c] = (b[r * (row + 1) + 1 + c] + add).toByte()
            }
        }
        return o
    }

    // ---- pages ----

    val pageCount: Int by lazy { (get(dict(root["Pages"])?.get("Count")) as? Number)?.toInt() ?: throw IOException("damaged PDF") }

    /** The page number [n] (from 0) with everything it inherits. */
    private fun page(n: Int): Map<String, Any?> {
        var node = dict(root["Pages"]) ?: throw IOException("damaged PDF")
        var skip = n
        val got = HashMap<String, Any?>()
        repeat(60) {
            for (k in INHERIT) node[k]?.let { got[k] = it }
            val kids = get(node["Kids"]) as? List<*> ?: return node + got.filterKeys { it !in node }
            // A list with as many entries as pages has one page each: no need to look at the others.
            if ((get(node["Count"]) as? Number)?.toInt() == kids.size && dict(kids.getOrNull(skip))?.get("Kids") == null) { node = dict(kids.getOrNull(skip)) ?: throw IOException("this PDF has no page ${n + 1}"); skip = 0; return@repeat }
            node = kids.asSequence().mapNotNull { dict(it) }.firstOrNull { k ->
                val c = if (k["Kids"] == null) 1 else (get(k["Count"]) as? Number)?.toInt() ?: 0
                if (skip < c) true else { skip -= c; false }
            } ?: throw IOException("this PDF has no page ${n + 1}")
        }
        throw IOException("damaged PDF")
    }

    /** A new PDF with only these pages (from 0), in this order. */
    fun take(pages: List<Int>, shouldStop: () -> Boolean = { false }, onPage: (Int) -> Unit = {}): ByteArray {
        require(pages.isNotEmpty() && pages.all { it in 0 until pageCount }) { "no such page" }
        val out = ByteArrayOutputStream(); val at = ArrayList<Int>()
        fun w(s: String) = out.write(s.toByteArray(Charsets.ISO_8859_1))
        w("%PDF-1.7\n%\u00E2\u00E3\u00CF\u00D3\n")
        val ids = HashMap<Int, Int>(); val todo = ArrayDeque<Int>()
        var last = 2 + pages.size
        fun id(r: Ref) = ids.getOrPut(r.num) { todo += r.num; ++last }
        fun begin(n: Int) { while (at.size < n) at += 0; at[n - 1] = out.size(); w("$n 0 obj\n") }
        fun write(v: Any?) {
            when (v) {
                null -> w("null")
                is Name -> w("/" + v.v.map { c -> if (c.code in 33..126 && c !in "()<>[]{}/%#") c.toString() else "#%02X".format(c.code and 255) }.joinToString(""))
                is Str -> w("<" + v.b.joinToString("") { "%02X".format(it) } + ">")
                // A link to another page would pull in the whole book.
                is Ref -> { val o = if (v.num in ids) null else dictType(v); if (o == "Page" || o == "Pages" || o == "Catalog") w("null") else w("${id(v)} 0 R") }
                is List<*> -> { w("["); v.forEachIndexed { i, x -> if (i > 0) w(" "); write(x) }; w("]") }
                is Map<*, *> -> { w("<<"); v.forEach { (k, x) -> if (k !in DROP) { write(Name(k as String)); w(" "); write(x) } }; w(">>") }
                is Double -> w(java.math.BigDecimal(v).setScale(6, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString())
                else -> w(v.toString())
            }
        }
        begin(1); w("<</Type/Catalog/Pages 2 0 R>>\nendobj\n")
        begin(2); w("<</Type/Pages/Count ${pages.size}/Kids[${pages.indices.joinToString(" ") { "${it + 3} 0 R" }}]>>\nendobj\n")
        pages.forEachIndexed { i, n ->
            if (shouldStop()) throw IOException("stopped")
            val p = page(n)
            begin(3 + i); w("<</Type/Page/Parent 2 0 R")
            for (k in PAGE_KEYS) if (p[k] != null) { write(Name(k)); w(" "); write(p[k]) }
            w(">>\nendobj\n")
            while (todo.isNotEmpty()) {
                if (shouldStop()) throw IOException("stopped")
                val num = todo.removeFirst()
                val v = get(Ref(num, 0))
                begin(ids.getValue(num))
                if (v is Stream) { write(v.dict - "Length" + ("Length" to v.raw.size.toLong())); w("\nstream\n"); out.write(v.raw); w("\nendstream") } else write(v)
                w("\nendobj\n")
                if (out.size() > MAX_OUT) throw IOException("these pages are too large")
            }
            onPage(i + 1)
        }
        val table = out.size()
        w("xref\n0 ${last + 1}\n0000000000 65535 f \n")
        for (k in 1..last) w("%010d 00000 n \n".format(java.util.Locale.ROOT, at[k - 1]))
        w("trailer\n<</Size ${last + 1}/Root 1 0 R>>\nstartxref\n$table\n%%EOF\n")
        return out.toByteArray()
    }

    private fun dictType(r: Ref): String? { val p = places[r.num] ?: return null; if (p.at < 0) return null; return (dict(r)?.get("Type") as? Name)?.v }

    // ---- text ----

    private class Font(val two: Boolean, val map: Map<Int, String>)

    /** The words of all pages, with [DocDiff.PAGE] between pages. */
    fun text(maxPages: Int = 400): String = (0 until minOf(pageCount, maxPages)).joinToString(DocDiff.PAGE.toString()) { n ->
        val p = page(n)
        val o = StringBuilder()
        val parts = when (val c = get(p["Contents"])) { is Stream -> listOf(c); is List<*> -> c.mapNotNull { get(it) as? Stream }; else -> emptyList() }
        val all = ByteArrayOutputStream(); parts.forEach { all.write(decode(it)); all.write(10) }
        runCatching { words(all.toByteArray(), dict(p["Resources"]), o, 0) }
        o.toString()
    }

    private val fonts = HashMap<Any, Font>()

    private fun font(res: Map<String, Any?>?, name: String): Font {
        val ref = dict(res?.get("Font"))?.get(name)
        return fonts.getOrPut(ref ?: name) {
            val f = dict(ref)
            val two = (get(f?.get("Subtype")) as? Name)?.v == "Type0"
            val map = HashMap<Int, String>()
            (get(f?.get("ToUnicode")) as? Stream)?.let { s -> runCatching { cmap(decode(s), map) } }
            Font(two, map)
        }
    }

    private fun cmap(b: ByteArray, map: HashMap<Int, String>) {
        fun code(s: Str) = s.b.fold(0) { v, x -> (v shl 8) or (x.toInt() and 255) }
        fun uni(s: Str) = String(s.b, Charsets.UTF_16BE)
        val l = Lexer(b); val stack = ArrayList<Any?>()
        while (true) {
            val v = l.next()
            if (v === End) break
            if (v is String) {
                when (v) {
                    "endbfchar" -> stack.filterIsInstance<Str>().chunked(2).forEach { if (it.size == 2) map[code(it[0])] = uni(it[1]) }
                    "endbfrange" -> stack.chunked(3).forEach { t ->
                        val a = t.getOrNull(0) as? Str ?: return@forEach; val z = t.getOrNull(1) as? Str ?: return@forEach
                        val from = code(a)
                        for (k in from..minOf(code(z), from + 65535)) when (val u = t.getOrNull(2)) {
                            is Str -> { val s = uni(u); if (s.isNotEmpty()) map[k] = s.dropLast(1) + (s.last() + (k - from)) }
                            is List<*> -> (u.getOrNull(k - from) as? Str)?.let { map[k] = uni(it) }
                        }
                    }
                }
                stack.clear()
            } else stack += v
        }
    }

    private fun words(b: ByteArray, res: Map<String, Any?>?, o: StringBuilder, depth: Int) {
        val l = Lexer(b); val stack = ArrayList<Any?>()
        var f: Font? = null; var y = 0.0; var size = 1.0
        fun say(s: Str) {
            val g = f
            if (g == null || (g.map.isEmpty() && !g.two)) { o.append(String(s.b, WIN)); return }
            if (g.two) for (k in 0 until s.b.size / 2) o.append(g.map[((s.b[2 * k].toInt() and 255) shl 8) or (s.b[2 * k + 1].toInt() and 255)] ?: "")
            else for (c in s.b) o.append(g.map[c.toInt() and 255] ?: (c.toInt() and 255).toChar())
        }
        fun n(k: Int) = (stack.getOrNull(stack.size - k) as? Number)?.toDouble() ?: 0.0
        fun gap(line: Boolean) { if (o.isNotEmpty() && !o.last().isWhitespace()) o.append(if (line) '\n' else ' ') }
        while (true) {
            val v = l.next()
            if (v === End) { if (l.p >= b.size) return; continue }
            if (v !is String) { stack += v; if (stack.size > 1000) stack.clear(); continue }
            when (v) {
                "Tf" -> { f = (stack.getOrNull(stack.size - 2) as? Name)?.let { font(res, it.v) }; size = Math.abs(n(1)).coerceAtLeast(0.1) }
                "Tj" -> (stack.lastOrNull() as? Str)?.let(::say)
                "'", "\"" -> { gap(true); (stack.lastOrNull() as? Str)?.let(::say) }
                "TJ" -> (stack.lastOrNull() as? List<*>)?.forEach { x -> if (x is Str) say(x) else if (x is Number && x.toDouble() < -180) gap(false) }
                "Td", "TD" -> gap(Math.abs(n(1)) > 0.1)
                "T*" -> gap(true)
                "Tm" -> { val ny = n(1); gap(Math.abs(ny - y) > size / 2); y = ny }
                "ET" -> gap(false)
                "Do" -> if (depth < 5) (stack.lastOrNull() as? Name)?.let { nm -> (get(dict(res?.get("XObject"))?.get(nm.v)) as? Stream)?.takeIf { (get(it.dict["Subtype"]) as? Name)?.v == "Form" }?.let { s -> runCatching { words(decode(s), dict(s.dict["Resources"]) ?: res, o, depth + 1) } } }
                "BI" -> { // a small picture inside the text: skip to its end
                    var p = l.p; while (p + 3 < b.size && !(b[p].toInt() == 'E'.code && b[p + 1].toInt() == 'I'.code && l.white(b[p + 2].toInt()) && l.white(b[maxOf(0, p - 1)].toInt()))) p++; l.p = p + 2
                }
            }
            stack.clear()
        }
    }

    companion object {
        private const val BLOCK = 8L * 1024
        private const val MAX_PART = 32 shl 20
        private const val MAX_OUT = 400 shl 20
        private val WIN = charset("windows-1252")
        private val INHERIT = listOf("Resources", "MediaBox", "CropBox", "Rotate")
        private val PAGE_KEYS = listOf("Resources", "MediaBox", "CropBox", "BleedBox", "TrimBox", "ArtBox", "Rotate", "Contents", "Group", "UserUnit", "Annots")
        private val DROP = setOf("Parent", "P", "StructParent", "StructParents", "B", "Metadata", "PieceInfo", "LastModified")

        /** "1-3, 7" as page indexes from 0. Null = not understood. */
        fun parsePages(text: String, count: Int): List<Int>? {
            val out = LinkedHashSet<Int>()
            for (part in com.powerfast.core.r1ab.Numerals.toLatin(text).replace('،', ',').split(',', ';').map { it.trim() }.filter { it.isNotEmpty() }) {
                val m = Regex("(\\d{1,6})(?:\\s*[-–]\\s*(\\d{1,6}))?").matchEntire(part) ?: return null
                val a = m.groupValues[1].toInt(); val z = m.groupValues[2].toIntOrNull() ?: a
                if (a < 1 || z < a || z > count) return null
                (a..z).forEach { out += it - 1 }
            }
            return out.toList().takeIf { it.isNotEmpty() }
        }
    }
}
