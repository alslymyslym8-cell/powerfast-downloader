package com.powerfast.links

import com.powerfast.r3.common.Html
import com.powerfast.r3.common.Json
import com.powerfast.r3.common.Sizes
import com.powerfast.r3.common.Urls
import com.powerfast.r3.common.bool
import com.powerfast.r3.common.int
import com.powerfast.r3.common.str
import com.powerfast.r3.common.strings
import java.io.BufferedReader
import java.io.Reader

/** One download described by another manager's list (B-0124…B-0130, C-0356). */
data class ImportedEntry(
    val url: String,
    val mirrors: List<String> = emptyList(),
    val fileName: String? = null,
    val folder: String? = null,
    /** May hold Cookie / Authorization: never logged ([toString] hides values). */
    val headers: Map<String, String> = emptyMap(),
    val checksum: String? = null,
    val connections: Int? = null,
    val speedLimitBytesPerSecond: Long? = null,
    val packageName: String? = null,
    val comment: String? = null,
    val archivePasswords: List<String> = emptyList(),
    val downloadPassword: String? = null,
    val autoStart: Boolean? = null,
    val enabled: Boolean = true,
    val priority: Int? = null,
    val extractAfterDownload: Boolean? = null,
) {
    override fun toString(): String = "ImportedEntry(url=${Urls.redact(url)}, mirrors=${mirrors.size}, fileName=$fileName, headers=${headers.keys})"
}

enum class ListFormat { ARIA2_INPUT, IDM_EF2, JD_CRAWLJOB, HTML, M3U, PLS, OPML, FEED_XML, BOOKMARKS_JSON, CSV, PLAIN_TEXT }

data class ImportOutcome(val format: ListFormat, val entries: List<ImportedEntry>, val rejected: Int, val warnings: List<String> = emptyList())

/**
 * Importers for other download managers' export formats. Text only; nothing in a list is executed, and
 * option names that would run a program (aria2 `on-download-complete`, …) are dropped with a warning.
 * Encrypted link containers (DLC, CCF, RSDF) are refused: opening them needs keys that are not ours to use.
 */
object ForeignLists {
    private val ACCEPTED = setOf("http", "https", "ftp", "ftps", "sftp", "magnet")

    fun acceptable(url: String): Boolean = Urls.scheme(url) in ACCEPTED || (url.startsWith("magnet:?", true))

    fun detect(text: String, fileName: String = ""): ListFormat {
        val n = fileName.lowercase()
        val head = text.trimStart().take(2048)
        val lower = head.lowercase()
        return when {
            n.endsWith(".ef2") || (head.startsWith("<") && Regex("^<\\s*\\r?\\n\\s*\\S+://", RegexOption.MULTILINE).containsMatchIn(head)) -> ListFormat.IDM_EF2
            n.endsWith(".crawljob") -> ListFormat.JD_CRAWLJOB
            n.endsWith(".m3u") || n.endsWith(".m3u8") || head.startsWith("#EXTM3U") -> ListFormat.M3U
            n.endsWith(".pls") || lower.startsWith("[playlist]") -> ListFormat.PLS
            n.endsWith(".opml") || lower.contains("<opml") -> ListFormat.OPML
            lower.contains("<rss") || lower.contains("<feed") -> ListFormat.FEED_XML
            lower.contains("<!doctype netscape-bookmark") || lower.contains("<html") || lower.contains("<a ") -> ListFormat.HTML
            (head.startsWith("{") || head.startsWith("[")) && lower.contains("\"uri\"") -> ListFormat.BOOKMARKS_JSON
            (head.startsWith("[") && lower.contains("\"text\"")) || Regex("^(text|downloadFolder|packageName)\\s*=", RegexOption.MULTILINE).containsMatchIn(head) -> ListFormat.JD_CRAWLJOB
            Regex("^[ \\t]+[a-z][a-z0-9-]*=", RegexOption.MULTILINE).containsMatchIn(text.take(8192)) || head.lineSequence().any { it.contains('\t') && it.split('\t').all { p -> Urls.scheme(p) != null } } -> ListFormat.ARIA2_INPUT
            n.endsWith(".csv") || Regex("^[^\\n]*\\b(url|link|address)\\b[^\\n]*,", RegexOption.IGNORE_CASE).containsMatchIn(head) -> ListFormat.CSV
            else -> ListFormat.PLAIN_TEXT
        }
    }

    fun isEncryptedContainer(fileName: String): Boolean = fileName.substringAfterLast('.', "").lowercase() in setOf("dlc", "ccf", "rsdf")

    fun import(text: String, fileName: String = "", baseUrl: String = "http://localhost/"): ImportOutcome {
        if (isEncryptedContainer(fileName)) return ImportOutcome(ListFormat.PLAIN_TEXT, emptyList(), 0, listOf("encrypted link containers (.dlc, .ccf, .rsdf) are not opened"))
        val clean = text.removePrefix("\uFEFF")
        return when (val f = detect(clean, fileName)) {
            ListFormat.ARIA2_INPUT -> collect(f, aria2(clean.reader()))
            ListFormat.IDM_EF2 -> collect(f, ef2(clean.reader()))
            ListFormat.JD_CRAWLJOB -> crawljob(clean)
            ListFormat.HTML -> fromUrls(f, Html.links(clean, baseUrl).filter { it.kind == "a" || it.kind == "media" }.map { ImportedEntry(it.url, comment = it.text.takeIf { t -> t.isNotEmpty() }, fileName = it.download?.takeIf { d -> d.isNotBlank() }) })
            ListFormat.M3U -> m3u(clean, baseUrl)
            ListFormat.PLS -> fromUrls(f, clean.lineSequence().filter { it.trim().startsWith("File", true) && it.contains('=') }.map { ImportedEntry(it.substringAfter('=').trim()) }.toList())
            ListFormat.OPML -> fromUrls(f, Regex("xmlUrl\\s*=\\s*[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE).findAll(clean).map { ImportedEntry(Html.decodeEntities(it.groupValues[1])) }.toList())
            ListFormat.FEED_XML -> fromUrls(f, feedEnclosures(clean))
            ListFormat.BOOKMARKS_JSON -> fromUrls(f, bookmarksJson(clean))
            ListFormat.CSV -> csv(clean)
            ListFormat.PLAIN_TEXT -> collect(f, plain(clean.reader()))
        }
    }

    private fun fromUrls(f: ListFormat, list: List<ImportedEntry>): ImportOutcome {
        val ok = list.filter { acceptable(it.url) }.distinctBy { it.url }
        return ImportOutcome(f, ok, list.size - list.count { acceptable(it.url) })
    }

    private class Counted(val seq: Sequence<ImportedEntry?>, val warnings: MutableList<String>)

    private fun collect(f: ListFormat, c: Counted): ImportOutcome {
        var rejected = 0
        val out = ArrayList<ImportedEntry>()
        for (e in c.seq) if (e == null) rejected++ else out += e
        return ImportOutcome(f, out, rejected, c.warnings.distinct())
    }

    // ---- lazy readers (B-0126: huge lists are read line by line, never loaded whole by these functions) ----

    /** One URL per line; `#` comments; lines that are not acceptable links are counted as null. */
    fun plainSequence(reader: Reader): Sequence<ImportedEntry?> = plain(reader).seq

    private fun plain(reader: Reader): Counted = Counted(BufferedReader(reader).lineSequence().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.map { line ->
        val url = line.split(Regex("\\s+")).firstOrNull { acceptable(it) }
        if (url == null) null else ImportedEntry(url)
    }, ArrayList())

    private val ARIA2_REFUSED = setOf("on-download-complete", "on-download-start", "on-download-error", "on-download-pause", "on-download-stop", "on-bt-download-complete", "rpc-secret", "rpc-user", "rpc-passwd", "load-cookies", "save-cookies", "netrc-path", "conf-path", "input-file", "log")

    /** aria2 `--input-file` format (B-0125): URIs (mirrors separated by TAB), then indented `option=value` lines. */
    fun aria2Sequence(reader: Reader): Sequence<ImportedEntry?> = aria2(reader).seq

    private fun aria2(reader: Reader): Counted {
        val warnings = ArrayList<String>()
        val lines = BufferedReader(reader).lineSequence().iterator()
        val seq = sequence<ImportedEntry?> {
            var uris: List<String>? = null
            val opts = LinkedHashMap<String, MutableList<String>>()
            fun build(): ImportedEntry? {
                val u = uris ?: return null
                val good = u.filter { acceptable(it) }
                if (good.isEmpty()) return null
                val headers = LinkedHashMap<String, String>()
                opts["header"]?.forEach { h -> if (h.contains(':')) headers[h.substringBefore(':').trim()] = h.substringAfter(':').trim() }
                opts["referer"]?.lastOrNull()?.let { headers["Referer"] = it }
                opts["user-agent"]?.lastOrNull()?.let { headers["User-Agent"] = it }
                val checksum = opts["checksum"]?.lastOrNull()?.let { c -> val alg = c.substringBefore('=').lowercase().replace("-", ""); "$alg:${c.substringAfter('=').lowercase()}" }
                return ImportedEntry(good.first(), good.drop(1), opts["out"]?.lastOrNull(), opts["dir"]?.lastOrNull(), headers, checksum,
                    (opts["split"] ?: opts["max-connection-per-server"])?.lastOrNull()?.toIntOrNull(), opts["max-download-limit"]?.lastOrNull()?.let { Sizes.parse(it) }?.takeIf { it > 0 },
                    autoStart = opts["pause"]?.lastOrNull()?.let { it != "true" })
            }
            while (lines.hasNext()) {
                val raw = lines.next()
                if (raw.isBlank() || raw.trimStart().startsWith("#")) continue
                if (raw[0] == ' ' || raw[0] == '\t') {
                    val t = raw.trim()
                    val k = t.substringBefore('=').lowercase()
                    if (!t.contains('=')) continue
                    if (k in ARIA2_REFUSED) { warnings += "option '$k' ignored"; continue }
                    opts.getOrPut(k) { ArrayList() } += t.substringAfter('=')
                } else {
                    if (uris != null) yield(build())
                    uris = raw.trim().split('\t').map { it.trim() }.filter { it.isNotEmpty() }
                    opts.clear()
                }
            }
            if (uris != null) yield(build())
        }
        return Counted(seq, warnings)
    }

    /** Internet Download Manager export (`.ef2`): blocks `<` URL, `referer:`, `cookie:`, `User-Agent:` … `>`. */
    fun ef2Sequence(reader: Reader): Sequence<ImportedEntry?> = ef2(reader).seq

    private fun ef2(reader: Reader): Counted {
        val lines = BufferedReader(reader).lineSequence().iterator()
        return Counted(sequence<ImportedEntry?> {
            var inBlock = false
            var url: String? = null
            val headers = LinkedHashMap<String, String>()
            var name: String? = null
            while (lines.hasNext()) {
                val line = lines.next().trim()
                when {
                    line == "<" -> { inBlock = true; url = null; headers.clear(); name = null }
                    line == ">" -> { if (inBlock) yield(url?.takeIf { acceptable(it) }?.let { ImportedEntry(it, fileName = name, headers = LinkedHashMap(headers)) }); inBlock = false }
                    !inBlock || line.isEmpty() -> {}
                    url == null -> url = line
                    line.contains(':') -> {
                        val k = line.substringBefore(':').trim(); val v = line.substringAfter(':').trim()
                        when (k.lowercase()) {
                            "referer" -> headers["Referer"] = v
                            "cookie" -> headers["Cookie"] = v
                            "user-agent" -> headers["User-Agent"] = v
                            "filename" -> name = v
                        }
                    }
                }
            }
        }, ArrayList())
    }

    /** JDownloader Folder Watch job (B-0678, B-0679): `key=value` blocks separated by blank lines, or a JSON array. */
    private fun crawljob(text: String): ImportOutcome {
        val jobs = ArrayList<Map<String, Any?>>()
        val warnings = ArrayList<String>()
        val t = text.trim()
        if (t.startsWith("[") || t.startsWith("{")) {
            try {
                val v = Json.parse(t)
                @Suppress("UNCHECKED_CAST")
                (if (v is List<*>) v else listOf(v)).forEach { (it as? Map<String, Any?>)?.let { m -> jobs += m } }
            } catch (_: Json.ParseException) { return ImportOutcome(ListFormat.JD_CRAWLJOB, emptyList(), 1, listOf("the job file is not valid JSON")) }
        } else {
            var cur = LinkedHashMap<String, Any?>()
            for (raw in text.lineSequence()) {
                val line = raw.trim()
                if (line.startsWith("#")) continue
                if (line.isEmpty()) { if (cur.isNotEmpty()) { jobs += cur; cur = LinkedHashMap() }; continue }
                if (!line.contains('=')) continue
                val k = line.substringBefore('=').trim(); val v = line.substringAfter('=').trim()
                if (k in cur && k == "text") { jobs += cur; cur = LinkedHashMap() }
                cur[k] = when {
                    v.startsWith("[") -> try { Json.parse(v) } catch (_: Json.ParseException) { v }
                    v.equals("true", true) || v.equals("false", true) -> v.equals("true", true)
                    v.equals("null", true) -> null
                    else -> v
                }
            }
            if (cur.isNotEmpty()) jobs += cur
        }
        val out = ArrayList<ImportedEntry>()
        var rejected = 0
        fun tri(m: Map<String, Any?>, k: String): Boolean? = m.bool(k) ?: when (m.str(k)?.uppercase()) { "TRUE" -> true; "FALSE" -> false; else -> null }
        for (j in jobs) {
            val urls = (j.str("text") ?: "").split(Regex("[\\s,;]+")).filter { acceptable(it) }
            if (urls.isEmpty()) { rejected++; continue }
            val priority = when (j.str("priority")?.uppercase()) { "HIGHEST" -> 3; "HIGHER" -> 2; "HIGH" -> 1; "DEFAULT" -> 0; "LOW", "LOWER" -> -1; "LOWEST" -> -2; else -> null }
            for (u in urls) out += ImportedEntry(u, fileName = j.str("filename")?.takeIf { urls.size == 1 }, folder = j.str("downloadFolder"), packageName = j.str("packageName"), comment = j.str("comment"),
                archivePasswords = j.strings("extractPasswords"), downloadPassword = j.str("downloadPassword"), autoStart = tri(j, "autoStart"), enabled = tri(j, "enabled") ?: true,
                priority = priority, connections = j.int("chunks")?.takeIf { it > 0 }, extractAfterDownload = tri(j, "extractAfterDownload"))
        }
        return ImportOutcome(ListFormat.JD_CRAWLJOB, out, rejected, warnings)
    }

    private fun m3u(text: String, baseUrl: String): ImportOutcome {
        val out = ArrayList<ImportedEntry>()
        var title: String? = null
        var rejected = 0
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.startsWith("#EXTINF", true)) { title = line.substringAfter(',', "").trim().takeIf { it.isNotEmpty() }; continue }
            if (line.isEmpty() || line.startsWith("#")) continue
            val u = if (Urls.scheme(line) != null) line else Html.resolve(baseUrl, line)
            if (u != null && acceptable(u) && !(baseUrl == "http://localhost/" && Urls.scheme(line) == null)) out += ImportedEntry(u, comment = title) else rejected++
            title = null
        }
        return ImportOutcome(ListFormat.M3U, out.distinctBy { it.url }, rejected)
    }

    private val ENCLOSURE = Regex("<enclosure\\b[^>]*\\burl\\s*=\\s*[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
    private val ATOM_ENCLOSURE = Regex("<link\\b(?=[^>]*\\brel\\s*=\\s*[\"']enclosure[\"'])[^>]*\\bhref\\s*=\\s*[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)
    private val MEDIA_CONTENT = Regex("<media:content\\b[^>]*\\burl\\s*=\\s*[\"']([^\"']+)[\"']", RegexOption.IGNORE_CASE)

    private fun feedEnclosures(xml: String): List<ImportedEntry> =
        (ENCLOSURE.findAll(xml) + ATOM_ENCLOSURE.findAll(xml) + MEDIA_CONTENT.findAll(xml)).map { ImportedEntry(Html.decodeEntities(it.groupValues[1])) }.toList()

    private fun bookmarksJson(text: String): List<ImportedEntry> {
        val out = ArrayList<ImportedEntry>()
        fun walk(v: Any?, depth: Int) {
            if (depth > 40) return
            when (v) {
                is Map<*, *> -> {
                    ((v["uri"] ?: v["url"]) as? String)?.let { out += ImportedEntry(it, comment = v["title"] as? String ?: v["name"] as? String) }
                    v.values.forEach { walk(it, depth + 1) }
                }
                is List<*> -> v.forEach { walk(it, depth + 1) }
            }
        }
        try { walk(Json.parse(text), 0) } catch (_: Json.ParseException) { }
        return out
    }

    /** CSV with a header naming a url/link column (read-later and history exports, B-0130). */
    private fun csv(text: String): ImportOutcome {
        val lines = text.lineSequence().filter { it.isNotBlank() }.toList()
        if (lines.isEmpty()) return ImportOutcome(ListFormat.CSV, emptyList(), 0)
        val sep = if (lines[0].count { it == ';' } > lines[0].count { it == ',' }) ';' else if (lines[0].contains('\t')) '\t' else ','
        val header = splitCsv(lines[0], sep).map { it.trim().lowercase() }
        val uc = header.indexOfFirst { it in setOf("url", "link", "address", "uri", "href") }
        val tc = header.indexOfFirst { it in setOf("title", "name") }
        val out = ArrayList<ImportedEntry>()
        var rejected = 0
        for (l in lines.drop(if (uc >= 0) 1 else 0)) {
            val cells = splitCsv(l, sep)
            val u = (if (uc >= 0) cells.getOrNull(uc) else cells.firstOrNull { acceptable(it.trim()) })?.trim()
            if (u != null && acceptable(u)) out += ImportedEntry(u, comment = cells.getOrNull(tc)?.trim()?.takeIf { it.isNotEmpty() }) else rejected++
        }
        return ImportOutcome(ListFormat.CSV, out.distinctBy { it.url }, rejected)
    }

    fun splitCsv(line: String, sep: Char): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        var q = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                q && c == '"' && i + 1 < line.length && line[i + 1] == '"' -> { sb.append('"'); i++ }
                c == '"' -> q = !q
                c == sep && !q -> { out += sb.toString(); sb.clear() }
                else -> sb.append(c)
            }
            i++
        }
        out += sb.toString()
        return out
    }

    // ---- exporters ----

    private fun oneLine(s: String): String = s.replace('\r', ' ').replace('\n', ' ')

    /** aria2 input file. Secret headers (Cookie, Authorization) are left out unless [includeSecrets]. */
    fun exportAria2(entries: List<ImportedEntry>, includeSecrets: Boolean = false): String = buildString {
        for (e in entries) {
            append((listOf(e.url) + e.mirrors).joinToString("\t") { oneLine(it) }).append('\n')
            e.fileName?.let { append("  out=").append(oneLine(it)).append('\n') }
            e.folder?.let { append("  dir=").append(oneLine(it)).append('\n') }
            for ((k, v) in e.headers) {
                if (!includeSecrets && (k.equals("Cookie", true) || k.equals("Authorization", true))) continue
                when {
                    k.equals("Referer", true) -> append("  referer=").append(oneLine(v)).append('\n')
                    k.equals("User-Agent", true) -> append("  user-agent=").append(oneLine(v)).append('\n')
                    else -> append("  header=").append(oneLine("$k: $v")).append('\n')
                }
            }
            e.checksum?.takeIf { it.contains(':') }?.let { append("  checksum=").append(it.substringBefore(':').replace("sha", "sha-")).append('=').append(it.substringAfter(':')).append('\n') }
            e.connections?.let { append("  split=").append(it).append('\n') }
            e.speedLimitBytesPerSecond?.let { append("  max-download-limit=").append(it).append('\n') }
        }
    }

    fun exportEf2(entries: List<ImportedEntry>, includeSecrets: Boolean = false): String = buildString {
        for (e in entries) {
            append("<\r\n").append(oneLine(e.url)).append("\r\n")
            e.headers.entries.firstOrNull { it.key.equals("Referer", true) }?.let { append("referer: ").append(oneLine(it.value)).append("\r\n") }
            e.headers.entries.firstOrNull { it.key.equals("User-Agent", true) }?.let { append("User-Agent: ").append(oneLine(it.value)).append("\r\n") }
            if (includeSecrets) e.headers.entries.firstOrNull { it.key.equals("Cookie", true) }?.let { append("cookie: ").append(oneLine(it.value)).append("\r\n") }
            append(">\r\n")
        }
    }

    fun exportCrawljob(entries: List<ImportedEntry>): String = Json.stringify(entries.map { e ->
        LinkedHashMap<String, Any?>().apply {
            put("text", e.url); e.fileName?.let { put("filename", it) }; e.folder?.let { put("downloadFolder", it) }; e.packageName?.let { put("packageName", it) }
            e.comment?.let { put("comment", it) }; put("enabled", if (e.enabled) "TRUE" else "FALSE"); e.autoStart?.let { put("autoStart", if (it) "TRUE" else "FALSE") }
        }
    })

    fun exportPlain(entries: List<ImportedEntry>): String = entries.joinToString("\n") { oneLine(it.url) }
}
