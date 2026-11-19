package com.powerfast.discovery.detect

import com.powerfast.discovery.DetectionMethod
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

/** Result of decoding the head bytes as text. */
data class DecodedText(val text: String, val encoding: String, val bom: Boolean)

/**
 * Text-format sniffing (manifests, subtitles, markup, data and line formats). Works on the head
 * bytes only and tolerates truncation at the end. Never executes or renders anything.
 */
class TextSniffer : ContentDetector {
    override val id = "text-sniff"
    override val producedFormatIds = setOf(
        "html", "xml", "json", "yaml", "csv", "tsv", "text", "svg", "hls", "m3u", "dash-mpd", "smooth-client-manifest",
        "smooth-server-manifest", "hds-f4m", "pls", "xspf", "asx", "smil", "ram", "qtl", "srt", "webvtt", "ass", "ssa", "ttml",
        "scc", "microdvd", "vobsub-idx", "sbv", "lrc", "sami", "rss", "atom", "plist-xml", "fb2", "kml", "gpx", "geojson",
        "gltf", "collada", "amf", "x3d", "ovf", "metalink", "nzb", "ics", "vcard", "eml", "mbox", "mhtml", "cue", "stl", "obj",
        "iges", "ipynb", "har", "intel-hex",
    )

    override fun detect(input: ContentInput): List<Finding> {
        val decoded = decode(input.head) ?: return emptyList()
        return sniff(decoded)
    }

    fun sniff(d: DecodedText): List<Finding> {
        val out = ArrayList<Finding>()
        fun add(id: String, c: Double, why: String) { out += Finding(id, c, DetectionMethod.TEXT_SNIFF, "$why (${d.encoding}${if (d.bom) ", BOM" else ""})") }
        val t = d.text.trimStart()
        val lower = t.lowercase()
        val lines = t.lineSequence().take(200).toList()

        // ---- playlists and manifests
        if (t.startsWith("#EXTM3U")) {
            if (HLS_TAGS.any { t.contains(it) }) add("hls", 0.97, "#EXTM3U with HLS tags") else add("m3u", 0.9, "#EXTM3U without HLS tags")
        }
        if (lower.startsWith("[playlist]")) add("pls", 0.95, "[playlist] section")
        if (t.startsWith("WEBVTT") && (t.length == 6 || t[6] in " \t\r\n")) add("webvtt", 0.97, "WEBVTT header")
        if (lower.startsWith("[script info]")) {
            when {
                Regex("(?im)^ScriptType:\\s*v4\\.00\\+").containsMatchIn(t) -> add("ass", 0.95, "[Script Info] ScriptType v4.00+")
                Regex("(?im)^ScriptType:\\s*v4\\.00\\s*$").containsMatchIn(t) -> add("ssa", 0.95, "[Script Info] ScriptType v4.00")
                else -> add("ass", 0.8, "[Script Info] section")
            }
        }
        if (t.startsWith("Scenarist_SCC V1.0")) add("scc", 0.97, "Scenarist_SCC header")
        if (t.startsWith("# VobSub index file")) add("vobsub-idx", 0.97, "VobSub index header")
        if (Regex("^\\d+\\s*\\r?\\n\\d{1,2}:\\d{2}:\\d{2}[,.]\\d{1,3}\\s*-->\\s*\\d{1,2}:\\d{2}:\\d{2}[,.]\\d{1,3}").containsMatchIn(t)) add("srt", 0.92, "SubRip cue number + timing line")
        if (Regex("^\\d+:\\d{2}:\\d{2}\\.\\d{3},\\d+:\\d{2}:\\d{2}\\.\\d{3}\\s*\\r?\\n").containsMatchIn(t)) add("sbv", 0.85, "SBV timing line")
        if (Regex("^\\{\\d+\\}\\{\\d*\\}").containsMatchIn(t)) add("microdvd", 0.85, "MicroDVD {start}{end} frame line")
        if (lines.count { Regex("^\\[(\\d{1,3}:\\d{2}([.:]\\d{1,3})?|ti:|ar:|al:|by:|length:|offset:)").containsMatchIn(it) } >= 2) add("lrc", 0.75, "LRC time tags")
        if (lower.startsWith("begin:vcalendar")) add("ics", 0.97, "BEGIN:VCALENDAR")
        if (lower.startsWith("begin:vcard")) add("vcard", 0.97, "BEGIN:VCARD")

        // ---- markup
        if (t.startsWith("<")) markup(t, lower, ::add)

        // ---- JSON family
        if ((t.startsWith("{") || t.startsWith("[")) && looksLikeJson(t)) {
            when {
                Regex("\"asset\"\\s*:\\s*\\{").containsMatchIn(t) && t.contains("\"version\"") -> add("gltf", 0.85, "JSON with an 'asset' object (glTF)")
                t.contains("\"nbformat\"") -> add("ipynb", 0.92, "JSON with nbformat (Jupyter)")
                t.contains("\"log\"") && t.contains("\"entries\"") && t.contains("\"creator\"") -> add("har", 0.85, "JSON log/creator/entries (HAR)")
                Regex("\"type\"\\s*:\\s*\"(FeatureCollection|Feature|GeometryCollection)\"").containsMatchIn(t) -> add("geojson", 0.85, "GeoJSON type member")
            }
            add("json", 0.8, "JSON text")
        }

        // ---- line formats
        if (lower.startsWith("solid ")) {
            if (lower.contains("facet normal") || lower.contains("endsolid")) add("stl", 0.85, "ASCII STL 'solid' + facets")
            else add("stl", 0.45, "'solid' header (binary STL headers may start like this too)")
        }
        val objLines = lines.count { Regex("^(v|vn|vt|f|o|g|mtllib|usemtl) ").containsMatchIn(it) }
        if (objLines >= 3 && objLines * 2 >= lines.count { it.isNotBlank() && !it.startsWith("#") }) add("obj", 0.55, "Wavefront OBJ statements")
        val first = lines.firstOrNull() ?: ""
        if (first.length >= 80 && first[72] == 'S' && first.substring(73, 80).trim() == "1") add("iges", 0.8, "IGES fixed-column start record")
        if (Regex("(?m)^\\s*FILE\\s+\".+\"\\s+\\w+").containsMatchIn(t) && Regex("(?m)^\\s*TRACK\\s+\\d+").containsMatchIn(t)) add("cue", 0.85, "CUE FILE + TRACK commands")
        val nonEmpty = lines.filter { it.isNotBlank() }
        if (nonEmpty.size >= 2 && nonEmpty.all { Regex("^:[0-9A-Fa-f]{10,}\\s*$").matches(it) }) add("intel-hex", 0.8, "Intel HEX records")
        if (t.startsWith("%YAML")) add("yaml", 0.95, "%YAML directive")
        else if (t.startsWith("---") && nonEmpty.drop(1).take(10).count { Regex("^[A-Za-z_][\\w .-]*:( |$)").containsMatchIn(it) } >= 2) add("yaml", 0.6, "'---' document start + key: value lines")
        // E-mail and web archives
        val headerLines = lines.takeWhile { it.isNotBlank() }.count { Regex("^[A-Za-z][A-Za-z0-9-]*: ").containsMatchIn(it) }
        if (lower.startsWith("from: <saved by")) add("mhtml", 0.9, "MHTML 'Saved by' header")
        else if (headerLines >= 3 && lower.contains("mime-version:") && lower.contains("multipart/related")) add("mhtml", 0.85, "MIME multipart/related message")
        else if (headerLines >= 3 && MAIL_HEADERS.count { h -> lines.any { it.lowercase().startsWith(h) } } >= 2) add("eml", 0.65, "RFC 5322 header lines")
        if (t.startsWith("From ") && (lower.contains("\nfrom:") || lower.contains("\nsubject:"))) add("mbox", 0.8, "mbox 'From ' separator line")
        // Plain URL lists: M3U without header, RealMedia metafiles
        if (nonEmpty.isNotEmpty() && nonEmpty.size <= 50 && out.isEmpty()) {
            if (nonEmpty.all { Regex("^(rtsp|pnm)://\\S+$", RegexOption.IGNORE_CASE).matches(it.trim()) || it.trim().startsWith("#") }) add("ram", 0.5, "only rtsp:// or pnm:// lines")
            else if (nonEmpty.all { Regex("^(https?|rtmp|rtsp|mms)://\\S+$", RegexOption.IGNORE_CASE).matches(it.trim()) || it.trim().startsWith("#") }) add("m3u", 0.4, "only URL lines (headerless M3U)")
        }
        // Delimited data
        if (out.isEmpty()) delimited(nonEmpty)?.let { (id, why) -> add(id, 0.5, why) }
        if (out.isEmpty()) add("text", 0.55, "printable text with no recognised structure")
        return out
    }

    private fun markup(t: String, lower: String, add: (String, Double, String) -> Unit) {
        if (lower.startsWith("<?quicktime") && lower.contains("quicktime-media-link")) { add("qtl", 0.95, "<?quicktime media-link?>"); return }
        if (Regex("^<!doctype\\s+html").containsMatchIn(lower)) { add("html", 0.97, "<!DOCTYPE html>"); return }
        val root = rootElement(t)
        val name = root?.lowercase()?.substringAfter(':')
        val ns = lower.substring(0, minOf(lower.length, 4096))
        when (name) {
            null -> if (lower.startsWith("<?xml")) add("xml", 0.8, "XML declaration")
            "html" -> add("html", 0.95, "<html> root element")
            "head", "body", "meta", "title", "script", "div", "link", "style", "p", "table", "form", "iframe", "noscript" -> add("html", 0.75, "HTML element <$name> at top level")
            "svg" -> add("svg", 0.95, "<svg> root element")
            "mpd" -> add("dash-mpd", 0.97, "<MPD> root element")
            "smoothstreamingmedia" -> add("smooth-client-manifest", 0.97, "<SmoothStreamingMedia> root element")
            "manifest" -> if (ns.contains("ns.adobe.com/f4m")) add("hds-f4m", 0.97, "<manifest> in the Adobe F4M namespace") else add("xml", 0.7, "XML root <$root>")
            "smil" -> if (ns.contains(".ism") || ns.contains("clientmanifestrelativepath") || ns.contains(".ismc")) add("smooth-server-manifest", 0.9, "<smil> referencing Smooth Streaming files")
                else add("smil", 0.9, "<smil> root element")
            "playlist" -> if (ns.contains("xspf.org/ns/0")) add("xspf", 0.95, "<playlist> in the XSPF namespace") else add("xml", 0.7, "XML root <$root>")
            "asx" -> add("asx", 0.95, "<asx> root element")
            "tt" -> add("ttml", if (ns.contains("www.w3.org/ns/ttml") || ns.contains("www.w3.org/2006/10/ttaf1")) 0.97 else 0.75, "<tt> root element")
            "sami" -> add("sami", 0.95, "<SAMI> root element")
            "rss" -> add("rss", 0.95, "<rss> root element")
            "feed" -> if (ns.contains("www.w3.org/2005/atom")) add("atom", 0.95, "<feed> in the Atom namespace") else add("xml", 0.7, "XML root <$root>")
            "plist" -> add("plist-xml", 0.92, "<plist> root element")
            "fictionbook" -> add("fb2", 0.95, "<FictionBook> root element")
            "kml" -> add("kml", 0.95, "<kml> root element")
            "gpx" -> add("gpx", 0.95, "<gpx> root element")
            "collada" -> add("collada", 0.95, "<COLLADA> root element")
            "amf" -> add("amf", 0.85, "<amf> root element")
            "x3d" -> add("x3d", 0.95, "<X3D> root element")
            "envelope" -> if (ns.contains("schemas.dmtf.org/ovf")) add("ovf", 0.92, "<Envelope> in the DMTF OVF namespace") else add("xml", 0.7, "XML root <$root>")
            "metalink" -> add("metalink", 0.95, "<metalink> root element")
            "nzb" -> add("nzb", 0.95, "<nzb> root element")
            else -> add("xml", if (lower.startsWith("<?xml")) 0.85 else 0.6, "XML root <$root>")
        }
    }

    companion object {
        val HLS_TAGS = listOf("#EXT-X-", "#EXTINF")
        private val MAIL_HEADERS = listOf("received:", "return-path:", "message-id:", "mime-version:", "subject:", "from:", "to:", "date:")

        /**
         * Decodes the head as text if it is text: BOM-marked UTF-8/UTF-16, or BOM-less UTF-8 that is
         * at least 95 % printable, contains no NUL, and decodes (a sequence cut at the end is allowed).
         * BOM-less UTF-16 is recognised from alternating zero bytes.
         */
        fun decode(b: ByteArray, max: Int = 16 * 1024): DecodedText? {
            if (b.isEmpty()) return null
            val n = minOf(b.size, max)
            fun dec(cs: java.nio.charset.Charset, from: Int, name: String, bom: Boolean): DecodedText? {
                var len = n - from
                if (cs == Charsets.UTF_16LE || cs == Charsets.UTF_16BE) len -= len % 2
                for (cut in 0..3) {
                    if (len - cut <= 0) break
                    try {
                        val s = cs.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
                            .decode(ByteBuffer.wrap(b, from, len - cut)).toString()
                        val printable = s.count { it == '\t' || it == '\n' || it == '\r' || (!it.isISOControl()) }
                        if (s.isEmpty() || printable < s.length * 0.95 || s.contains('\u0000')) return null
                        return DecodedText(s, name, bom)
                    } catch (_: java.nio.charset.CharacterCodingException) {
                        if (cut == 3) return null
                    }
                }
                return null
            }
            val u0 = b[0].toInt() and 0xFF
            val u1 = if (n > 1) b[1].toInt() and 0xFF else -1
            val u2 = if (n > 2) b[2].toInt() and 0xFF else -1
            if (u0 == 0xEF && u1 == 0xBB && u2 == 0xBF) return dec(Charsets.UTF_8, 3, "UTF-8", true)
            if (u0 == 0xFF && u1 == 0xFE) return dec(Charsets.UTF_16LE, 2, "UTF-16LE", true)
            if (u0 == 0xFE && u1 == 0xFF) return dec(Charsets.UTF_16BE, 2, "UTF-16BE", true)
            if (n >= 8) {
                val evenZero = (0 until minOf(n, 64) step 2).count { b[it].toInt() == 0 }
                val oddZero = (1 until minOf(n, 64) step 2).count { b[it].toInt() == 0 }
                val pairs = minOf(n, 64) / 2
                if (oddZero >= pairs * 0.9 && evenZero == 0) return dec(Charsets.UTF_16LE, 0, "UTF-16LE", false)
                if (evenZero >= pairs * 0.9 && oddZero == 0) return dec(Charsets.UTF_16BE, 0, "UTF-16BE", false)
            }
            for (i in 0 until n) if (b[i].toInt() == 0) return null
            return dec(Charsets.UTF_8, 0, "UTF-8", false)
        }

        /** Name of the first element, skipping the XML declaration, processing instructions, comments and DOCTYPE. */
        fun rootElement(t: String): String? {
            var i = 0
            while (i < t.length) {
                while (i < t.length && t[i].isWhitespace()) i++
                if (i >= t.length || t[i] != '<') return null
                when {
                    t.startsWith("<?", i) -> { val e = t.indexOf("?>", i); if (e < 0) return null; i = e + 2 }
                    t.startsWith("<!--", i) -> { val e = t.indexOf("-->", i); if (e < 0) return null; i = e + 3 }
                    t.startsWith("<!", i) -> {
                        // DOCTYPE, possibly with an internal subset in [ ... ]
                        var depth = 0; var j = i + 2
                        while (j < t.length) { if (t[j] == '[') depth++; if (t[j] == ']') depth--; if (t[j] == '>' && depth <= 0) break; j++ }
                        if (j >= t.length) return null
                        i = j + 1
                    }
                    else -> {
                        val m = Regex("^<([A-Za-z_][\\w.:-]*)").find(t.substring(i, minOf(t.length, i + 128))) ?: return null
                        return m.groupValues[1]
                    }
                }
            }
            return null
        }

        /** Structural JSON prefix check tolerant of truncation: balanced brackets, valid tokens between strings. */
        fun looksLikeJson(t: String): Boolean {
            val stack = ArrayDeque<Char>()
            var i = 0
            var inStr = false
            var tokens = 0
            while (i < t.length) {
                val c = t[i]
                if (inStr) {
                    if (c == '\\') i++ else if (c == '"') inStr = false
                } else when (c) {
                    '"' -> { inStr = true; tokens++ }
                    '{', '[' -> { stack.addLast(c); tokens++ }
                    '}' -> { if (stack.removeLastOrNull() != '{') return false }
                    ']' -> { if (stack.removeLastOrNull() != '[') return false }
                    ',', ':', ' ', '\t', '\r', '\n' -> {}
                    else -> if (!(c.isDigit() || c in "-+.eE" || c in "truefalsn")) return false
                }
                if (stack.isEmpty() && tokens > 0 && !inStr) {
                    return t.substring(i + 1).isBlank()
                }
                i++
            }
            return tokens > 0
        }

        private fun delimited(lines: List<String>): Pair<String, String>? {
            val sample = lines.take(20)
            if (sample.size < 3) return null
            for ((ch, id) in listOf('\t' to "tsv", ',' to "csv", ';' to "csv")) {
                val counts = sample.map { l -> l.count { it == ch } }
                val head = counts.dropLast(1) // the last line may be truncated
                if (head.isNotEmpty() && head[0] >= 1 && head.all { it == head[0] }) return id to "consistent '${if (ch == '\t') "\\t" else ch.toString()}' count (${head[0]}) on ${head.size} lines"
            }
            return null
        }
    }
}
