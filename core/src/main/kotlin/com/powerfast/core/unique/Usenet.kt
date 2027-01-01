package com.powerfast.core.unique

import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.RandomAccessFile
import java.net.Socket
import java.util.BitSet
import java.util.zip.CRC32
import org.jsoup.Jsoup
import org.jsoup.parser.Parser

/** An NZB file: which articles make up which file. */
object Nzb {
    class Part(val number: Int, val bytes: Long, val id: String)
    class Item(val subject: String, val parts: List<Part>) {
        val bytes get() = parts.sumOf { it.bytes }
        /** The name in quotes in the subject line; the article itself may say something better. */
        val name: String get() = Regex("\"([^\"]+)\"").find(subject)?.groupValues?.get(1) ?: Regex("([^\\s\"/]+\\.[A-Za-z0-9]{2,4})(?=\\s|$)").find(subject)?.groupValues?.get(1) ?: subject.take(60)
    }

    fun parse(xml: String): List<Item> {
        // The XML parser of jsoup reads no outside files.
        val d = Jsoup.parse(xml, "", Parser.xmlParser())
        val l = d.select("file").map { f ->
            Item(f.attr("subject"), f.select("segment").mapNotNull { s ->
                val id = s.text().trim().removePrefix("<").removeSuffix(">")
                if (id.isEmpty() || id.any { it <= ' ' || it == '<' || it == '>' }) null else Part(s.attr("number").toIntOrNull() ?: return@mapNotNull null, s.attr("bytes").toLongOrNull() ?: 0, id)
            }.distinctBy { it.number }.sortedBy { it.number })
        }.filter { it.parts.isNotEmpty() }
        if (l.isEmpty()) throw IOException("this is not an NZB file")
        return l
    }
}

/** One decoded article: [data] belongs at [offset] of the file [name] with [size] bytes. */
class YencPart(val name: String, val size: Long, val offset: Long, val data: ByteArray) {
    companion object {
        fun decode(body: ByteArray): YencPart {
            var name = ""; var size = 0L; var begin = 1L; var end = 0L; var crc: Long? = null
            val out = ByteArrayOutputStream(body.size)
            var p = 0
            var inside = false
            while (p < body.size) {
                var e = p
                while (e < body.size && body[e] != '\n'.code.toByte()) e++
                val stop = if (e > p && body[e - 1] == '\r'.code.toByte()) e - 1 else e
                val word = if (body[p] == '='.code.toByte() && p + 1 < stop && body[p + 1] == 'y'.code.toByte()) String(body, p, stop - p, Charsets.UTF_8) else null
                fun n(k: String) = word?.let { Regex("\\b$k=(\\d+)").find(it)?.groupValues?.get(1)?.toLongOrNull() }
                when {
                    word?.startsWith("=ybegin ") == true -> { inside = true; size = n("size") ?: 0; end = size; name = word.substringAfter(" name=", "").trim() }
                    word?.startsWith("=ypart ") == true -> { begin = n("begin") ?: 1; end = n("end") ?: size }
                    word?.startsWith("=yend") == true -> { crc = (Regex("\\bpcrc32=([0-9a-fA-F]{1,8})").find(word) ?: Regex("\\bcrc32=([0-9a-fA-F]{1,8})").find(word))?.groupValues?.get(1)?.toLong(16); inside = false }
                    inside -> { var i = p; while (i < stop) { var c = body[i].toInt() and 255; if (c == '='.code && i + 1 < stop) { i++; c = (body[i].toInt() and 255) - 64 }; out.write(c - 42); i++ } }
                }
                p = e + 1
            }
            val d = out.toByteArray()
            if (d.isEmpty() || size <= 0 || begin < 1 || end - begin + 1 != d.size.toLong() || end > size) throw IOException("damaged article")
            if (crc != null && CRC32().apply { update(d) }.value != crc) throw IOException("damaged article")
            return YencPart(name, size, begin - 1, d)
        }
    }
}

/** One connection to the news server of the user. */
class NewsConnection(private val socket: Socket, user: String?, password: String?) : Closeable {
    class Missing : IOException("the article is gone")

    private val input = BufferedInputStream(socket.getInputStream(), 64 * 1024)
    private val output = socket.getOutputStream()

    init {
        val hello = line()
        if (!hello.startsWith("20")) throw IOException("the news server refused: ${hello.take(80)}")
        if (!user.isNullOrEmpty()) {
            var r = ask("AUTHINFO USER $user")
            if (r.startsWith("381")) r = ask("AUTHINFO PASS ${password.orEmpty()}")
            if (!r.startsWith("281")) throw IOException("the news server refused the login")
        }
    }

    private fun ask(s: String): String { require(s.none { it == '\r' || it == '\n' }); output.write((s + "\r\n").toByteArray()); output.flush(); return line() }

    private fun line(): String {
        val b = ByteArrayOutputStream()
        while (true) { val c = input.read(); if (c < 0) throw IOException("the news server closed the connection"); if (c == 10) break; if (c != 13) b.write(c); if (b.size() > 4096) throw IOException("bad answer") }
        return b.toString("ISO-8859-1")
    }

    fun body(id: String): ByteArray {
        val r = ask("BODY <$id>")
        if (r.startsWith("430") || r.startsWith("423") || r.startsWith("420")) throw Missing()
        if (!r.startsWith("222")) throw IOException("the news server answered: ${r.take(80)}")
        val o = ByteArrayOutputStream(800 * 1024)
        var start = true // at the beginning of a line
        while (true) {
            val c = input.read()
            if (c < 0) throw IOException("the news server closed the connection")
            if (start && c == '.'.code) {
                val d = input.read()
                if (d == 13) { input.read(); return o.toByteArray() }
                if (d == 10) return o.toByteArray()
                o.write(d) // a doubled dot is one dot
                start = d == 10
                continue
            }
            o.write(c)
            start = c == 10
            if (o.size() > 16 shl 20) throw IOException("the article is too long")
        }
    }

    override fun close() { runCatching { socket.close() } }
}

/** Where the stored file lies inside one volume of a RAR archive without compression. */
class RarVolume(val name: String, val dataAt: Long, val dataSize: Long, val fullSize: Long, val before: Boolean, val after: Boolean) {
    companion object {
        /** Null when [b], the beginning of the file, is not a RAR volume with one stored, unlocked file. */
        fun read(b: ByteArray): RarVolume? = runCatching {
            when {
                b.size > 8 && String(b, 0, 7, Charsets.ISO_8859_1) == "Rar!\u001a\u0007\u0001" -> five(b)
                b.size > 7 && String(b, 0, 7, Charsets.ISO_8859_1) == "Rar!\u001a\u0007\u0000" -> four(b)
                else -> null
            }
        }.getOrNull()

        private fun five(b: ByteArray): RarVolume? {
            var p = 8
            fun v(): Long { var r = 0L; var s = 0; while (true) { val c = b[p++].toInt(); r = r or ((c and 127).toLong() shl s); if (c and 128 == 0) return r; s += 7 } }
            while (true) {
                p += 4
                val size = v()
                val next = p + size.toInt()
                val type = v(); val flags = v()
                if (flags and 1 != 0L) v()
                val data = if (flags and 2 != 0L) v() else 0
                if (type == 4L) return null // locked with a password
                if (type == 2L) {
                    val ff = v(); val full = v(); v()
                    if (ff and 2 != 0L) p += 4
                    if (ff and 4 != 0L) p += 4
                    val method = v().toInt() shr 7 and 7
                    v()
                    val length = v().toInt()
                    val name = String(b, p, length, Charsets.UTF_8)
                    if (method != 0 || ff and 1 != 0L) return null
                    return RarVolume(name, next.toLong(), data, full, flags and 8 != 0L, flags and 16 != 0L)
                }
                p = next + data.toInt()
            }
        }

        private fun four(b: ByteArray): RarVolume? {
            fun u(p: Int, n: Int) = (0 until n).fold(0L) { a, i -> a or ((b[p + i].toLong() and 255) shl (8 * i)) }
            var p = 7
            while (true) {
                val type = b[p + 2].toInt() and 255; val flags = u(p + 3, 2).toInt(); val head = u(p + 5, 2).toInt()
                if (type == 0x73 && flags and 0x80 != 0) return null
                if (type == 0x74) {
                    var pack = u(p + 7, 4); var full = u(p + 11, 4)
                    val method = b[p + 25].toInt() and 255; val n = u(p + 26, 2).toInt()
                    var q = p + 32
                    if (flags and 0x100 != 0) { pack = pack or (u(q, 4) shl 32); full = full or (u(q + 4, 4) shl 32); q += 8 }
                    if (method != 0x30 || flags and 4 != 0) return null
                    return RarVolume(String(b, q, n, Charsets.UTF_8).substringBefore('\u0000'), (p + head).toLong(), pack, full, flags and 1 != 0, flags and 2 != 0)
                }
                p += head + (if (flags and 0x8000 != 0) u(p + 7, 4).toInt() else 0)
            }
        }
    }
}

/**
 * R08 and R09: fetches an NZB in one pass. The first article of every file is read first; it shows where the stored
 * file lies inside the RAR volumes. From then on each article is written straight to its place in the finished file, so
 * nothing is unpacked afterwards, no space is used twice, and the file can be played while it arrives. Damaged blocks are
 * rebuilt with PAR2 in the same place.
 */
class UsenetJob(
    private val items: List<Nzb.Item>,
    private val dir: File,
    private val connections: Int,
    private val connect: () -> NewsConnection,
) {
    /** A finished file, or one on its way: [file] is where its bytes are collected. */
    class Output(val name: String, val size: Long, val file: File)
    data class Progress(val done: Long, val total: Long, val missing: Int, val repairing: Boolean)

    private class Source(val item: Nzb.Item, val index: Int) {
        var name = item.name
        var size = 0L
        var partSize = 0L
        lateinit var done: BitSet
        val lost = HashSet<Int>()
        /** Parts of this file on the disk: from, to (not included), file, place in that file. */
        val map = ArrayList<Place>()
        var protectedBy: Par2.Protected? = null
    }
    private class Place(val from: Long, val to: Long, val file: File, val at: Long)

    private val sources = items.mapIndexed { i, n -> Source(n, i) }
    private val isPar = { s: Source -> s.name.lowercase().endsWith(".par2") }
    private val par = Par2()
    private val open = HashMap<File, RandomAccessFile>()
    private val lock = Object()
    private var fetched = 0L
    private var total = 0L
    private var repairing = false
    private var failed: IOException? = null
    @Volatile private var wanted: Pair<Output, Long>? = null
    @Volatile private var finished = false
    @Volatile var stopped = false
    var outputs: List<Output> = emptyList(); private set

    /** Runs to the end. [onPlayable] is called as soon as the outputs are known, long before they are complete. */
    fun run(onPlayable: (List<Output>) -> Unit, onProgress: (Progress) -> Unit): List<Output> {
        dir.mkdirs()
        try {
            total = sources.filter { !isPar(it) }.sumOf { it.item.bytes }
            val first = HashMap<Source, YencPart>()
            // The smallest .par2 file holds the names and checksums; the large ones come only when they are needed.
            val small = sources.filter(isPar).minByOrNull { it.item.bytes }
            each(sources.filter { !isPar(it) || it === small }.map { it to 0 }, onProgress) { s, _, d -> if (d != null) synchronized(first) { first[s] = d } }
            if (small != null) each(small.item.parts.indices.drop(1).map { small to it }, onProgress) { _, _, d -> if (d != null) synchronized(first) { par.add(d.data) } }
            first[small]?.let { par.add(it.data) }
            layout(first)
            onPlayable(outputs)
            val rest = sources.filter { !isPar(it) }.flatMap { s -> s.item.parts.indices.filter { !s.done[it] && it !in s.lost }.map { s to it } }
            each(rest, onProgress) { s, i, d -> if (d == null) synchronized(lock) { s.lost += i } else keep(s, i, d) }
            mend(onProgress)
            finished = true
            return outputs
        } catch (e: IOException) {
            failed = e
            throw e
        } finally {
            synchronized(lock) { lock.notifyAll() }
            if (failed != null) closeFiles()
        }
    }

    /** Fetches [jobs] on all connections, the part that is being watched first. Null = the article is gone or damaged. */
    private fun each(jobs: List<Pair<Source, Int>>, onProgress: (Progress) -> Unit, use: (Source, Int, YencPart?) -> Unit) {
        val left = ArrayDeque(jobs)
        val errors = java.util.Collections.synchronizedList(ArrayList<IOException>())
        fun next(): Pair<Source, Int>? = synchronized(left) {
            if (left.isEmpty()) return null
            val w = wanted ?: return left.removeFirst()
            val i = left.indexOfFirst { (s, n) -> covers(s, n, w) }
            if (i >= 0) left.removeAt(i) else left.removeFirst()
        }
        val threads = (0 until minOf(connections, jobs.size)).map {
            Thread({
                var c: NewsConnection? = null
                try {
                    while (!stopped && errors.isEmpty()) {
                        val (s, n) = next() ?: break
                        var d: YencPart? = null
                        for (attempt in 0 until 3) {
                            try {
                                val con = c ?: connect().also { c = it }
                                d = YencPart.decode(con.body(s.item.parts[n].id))
                                break
                            } catch (e: NewsConnection.Missing) {
                                break
                            } catch (e: IOException) {
                                c?.close(); c = null
                                if (stopped) break
                                if (attempt == 2 && e.message != "damaged article") throw e
                            }
                        }
                        if (stopped) break
                        use(s, n, d)
                        onProgress(synchronized(lock) { if (!isPar(s)) fetched += s.item.parts[n].bytes; Progress(minOf(fetched, total), total, sources.sumOf { it.lost.size }, repairing) })
                    }
                } catch (e: IOException) {
                    errors += e
                } finally {
                    c?.close()
                }
            }, "pf-news-$it").apply { isDaemon = true; start() }
        }
        threads.forEach { it.join() }
        if (stopped) throw IOException("stopped")
        errors.firstOrNull()?.let { throw it }
    }

    private fun covers(s: Source, n: Int, w: Pair<Output, Long>): Boolean {
        val from = n * s.partSize; val to = from + s.partSize
        return s.map.any { p -> p.file == w.first.file && p.at < w.second + AHEAD && p.at + (p.to - p.from) > w.second && maxOf(from, p.from) < minOf(to, p.to) && p.at + (maxOf(from, p.from) - p.from) < w.second + AHEAD && p.at + (minOf(to, p.to) - p.from) > w.second }
    }

    private fun layout(first: Map<Source, YencPart>) {
        val data = sources.filter { !isPar(it) }
        for (s in data) {
            s.done = BitSet(s.item.parts.size)
            val f = first[s]
            if (f == null) { s.lost += 0; continue }
            s.size = f.size; s.partSize = f.data.size.toLong()
            if (f.name.isNotBlank() && '.' in f.name) s.name = f.name
        }
        // Names are often scrambled; the checksum of the first 16 KB gives the real one.
        for (s in data) {
            val start = first[s]?.data
            s.protectedBy = par.files.firstOrNull { it.name == s.name && (s.size == 0L || it.size == s.size) }
                ?: start?.takeIf { s.size <= 16384 || it.size >= 16384 }?.let { b -> val h = java.security.MessageDigest.getInstance("MD5").apply { update(b, 0, minOf(b.size, 16384)) }.digest(); par.files.firstOrNull { it.md5Start.contentEquals(h) && it.size == s.size } }
        }
        // A file whose first article is gone: what remains over in the PAR2 list, in order.
        val free = ArrayDeque(par.files.filter { p -> data.none { it.protectedBy === p } }.sortedBy { it.name })
        for (s in data.filter { it.protectedBy == null }) if (s.size == 0L) s.protectedBy = free.firstOrNull { it.name == s.item.name } ?: free.removeFirstOrNull()
        for (s in data) s.protectedBy?.let { s.name = it.name; if (s.size == 0L) s.size = it.size }
        val partSize = data.firstOrNull { it.item.parts.size > 1 && it.partSize > 0 }?.partSize ?: 0
        for (s in data) { if (s.partSize == 0L) s.partSize = partSize; if (s.size == 0L) throw IOException("the beginning of ${s.name} is gone and there is nothing to repair it with") }

        val made = ArrayList<Output>()
        val volumes = data.filter { Regex("(?i)\\.(?:rar|r\\d\\d|s\\d\\d|\\d{3})$").containsMatchIn(it.name) }.groupBy { it.name.lowercase().replace(Regex("(?:\\.part\\d+)?\\.(?:rar|[rs]\\d\\d|\\d{3})$"), "") }
        val placed = HashSet<Source>()
        for ((_, group) in volumes) {
            val order = group.sortedBy { order(it.name) }
            val heads = order.map { first[it]?.data?.let(RarVolume::read) }
            val one = heads.filterNotNull().firstOrNull() ?: continue
            if (heads.filterNotNull().any { it.name != one.name }) continue // several files in one archive: kept as volumes
            // A volume without its first article looks like its neighbour.
            val full = heads.mapIndexed { i, h -> h ?: heads.filterNotNull().firstOrNull { it.before && it.after }?.takeIf { i in 1 until heads.size - 1 } }
            if (full.any { it == null } || full.sumOf { it!!.dataSize } != one.fullSize) continue
            val out = Output(safe(one.name), one.fullSize, File(dir, "out-${made.size}"))
            var at = 0L
            order.forEachIndexed { i, s ->
                val h = full[i]!!
                val side = File(dir, "side-${s.index}")
                s.map += Place(0, h.dataAt, side, 0)
                s.map += Place(h.dataAt, h.dataAt + h.dataSize, out.file, at)
                if (s.size > h.dataAt + h.dataSize) s.map += Place(h.dataAt + h.dataSize, s.size, side, h.dataAt)
                at += h.dataSize
                placed += s
            }
            made += out
        }
        for (s in data.filter { it !in placed }) { val o = Output(safe(s.name), s.size, File(dir, "out-${made.size}")); s.map += Place(0, s.size, o.file, 0); made += o }
        outputs = made
        for (s in data) first[s]?.let { keep(s, 0, it) }
    }

    private fun order(n: String): Int {
        val l = n.lowercase()
        Regex("\\.part(\\d+)\\.rar$").find(l)?.let { return it.groupValues[1].toInt() }
        if (l.endsWith(".rar")) return -1
        return Regex("\\.([rs]?)(\\d+)$").find(l)?.let { it.groupValues[2].toInt() + if (it.groupValues[1] == "s") 100 else 0 } ?: 0
    }

    private fun safe(n: String) = n.replace('\\', '/').substringAfterLast('/').ifBlank { "file" }
    private fun file(f: File): RandomAccessFile = open.getOrPut(f) { RandomAccessFile(f, "rw") }

    private fun write(s: Source, offset: Long, d: ByteArray, length: Int = d.size) = synchronized(lock) {
        for (p in s.map) {
            val a = maxOf(offset, p.from); val b = minOf(offset + length, p.to)
            if (a < b) { val f = file(p.file); f.seek(p.at + a - p.from); f.write(d, (a - offset).toInt(), (b - a).toInt()) }
        }
    }

    private fun read(s: Source, offset: Long, d: ByteArray, length: Int) = synchronized(lock) {
        for (p in s.map) {
            val a = maxOf(offset, p.from); val b = minOf(offset + length, p.to)
            if (a < b) { val f = file(p.file); f.seek(p.at + a - p.from); var k = 0; while (k < b - a) { val n = f.read(d, (a - offset).toInt() + k, (b - a).toInt() - k); if (n < 0) break; k += n } }
        }
    }

    private fun keep(s: Source, n: Int, d: YencPart) {
        if (d.size != s.size || d.offset != n * s.partSize) { synchronized(lock) { s.lost += n }; return }
        write(s, d.offset, d.data)
        synchronized(lock) { s.done.set(n); lock.notifyAll() }
    }

    private fun mend(onProgress: (Progress) -> Unit) {
        val data = sources.filter { !isPar(it) }
        val hurt = data.sumOf { it.lost.size }
        if (!par.ready) { if (hurt > 0) throw IOException("$hurt articles are gone and there are no repair files"); return }
        repairing = true
        onProgress(Progress(fetched, total, hurt, true))
        // Blocks in the order of the repair files. A block is bad when an article of it is gone or its checksum is wrong.
        val at = ArrayList<Triple<Source?, Par2.Protected, Int>>()
        for (f in par.files) { val s = data.firstOrNull { it.protectedBy === f }; for (i in 0 until par.sliceCount(f)) at += Triple(s, f, i) }
        fun block(i: Int): ByteArray { val (s, f, n) = at[i]; return ByteArray(par.slice).also { if (s != null) read(s, n.toLong() * par.slice, it, minOf(par.slice.toLong(), f.size - n.toLong() * par.slice).toInt()) } }
        val bad = at.indices.filter { i -> val (s, f, n) = at[i]; if (stopped) throw IOException("stopped"); s == null || !par.good(f, n, block(i)) }
        if (bad.isNotEmpty()) {
            for (v in sources.filter { isPar(it) }.sortedBy { it.item.bytes }) {
                if (par.recoveryBlocks >= bad.size) break
                val b = java.util.TreeMap<Long, ByteArray>()
                each(v.item.parts.indices.map { v to it }, onProgress) { _, _, d -> if (d != null) synchronized(b) { b[d.offset] = d.data } }
                par.add(ByteArrayOutputStream().also { o -> b.values.forEach(o::write) }.toByteArray())
            }
            par.repair(bad, ::block, { i, d ->
                val (s, f, n) = at[i]
                if (!par.good(f, n, d)) throw IOException("the repair did not work")
                if (s != null) write(s, n.toLong() * par.slice, d, minOf(par.slice.toLong(), f.size - n.toLong() * par.slice).toInt())
            }, { stopped })
        }
        if (data.any { it.protectedBy == null && it.lost.isNotEmpty() }) throw IOException("a file without repair data is damaged")
        synchronized(lock) { data.forEach { it.lost.clear(); it.done.set(0, it.item.parts.size) }; repairing = false; lock.notifyAll() }
    }

    /** Reads [o] while it arrives (R09). Waits for parts that are on their way or have to be repaired first. */
    fun play(o: Output, from: Long): InputStream = object : InputStream() {
        private var pos = from
        override fun read(): Int { val b = ByteArray(1); return if (read(b, 0, 1) < 0) -1 else b[0].toInt() and 255 }
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (pos >= o.size) return -1
            if (len == 0) return 0
            wanted = o to pos
            synchronized(lock) {
                while (true) {
                    if (stopped || failed != null) throw IOException("the download stopped")
                    val n = if (finished) o.size - pos else ready(o, pos)
                    if (n > 0) {
                        val want = minOf(len.toLong(), n, 256 * 1024).toInt()
                        val f = file(o.file)
                        f.seek(pos)
                        val k = f.read(b, off, want)
                        if (k > 0) pos += k
                        return k
                    }
                    lock.wait(1_000)
                }
            }
        }
    }

    /** How many bytes from [pos] on are here. */
    private fun ready(o: Output, pos: Long): Long {
        for (s in sources) for (p in s.map) {
            if (p.file != o.file || pos < p.at || pos >= p.at + p.to - p.from) continue
            val inside = p.from + pos - p.at
            val n = (inside / s.partSize).toInt()
            if (!s.done[n]) return 0
            return minOf((n + 1) * s.partSize, p.to, s.size) - inside
        }
        return 0
    }

    fun closeFiles() = synchronized(lock) { open.values.forEach { runCatching { it.close() } }; open.clear() }

    private companion object { const val AHEAD = 32L shl 20 }
}
