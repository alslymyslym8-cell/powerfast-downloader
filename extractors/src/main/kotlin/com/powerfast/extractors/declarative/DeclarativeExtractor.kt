package com.powerfast.extractors.declarative

import com.powerfast.discovery.util.Json
import com.powerfast.extractors.Durations
import com.powerfast.extractors.Extraction
import com.powerfast.extractors.ExtractionContext
import com.powerfast.extractors.Extractor
import com.powerfast.extractors.FormatKind
import com.powerfast.extractors.MediaFormat
import com.powerfast.extractors.MediaInfo
import com.powerfast.extractors.MediaList
import com.powerfast.extractors.Mime
import com.powerfast.extractors.SubtitleTrack
import com.powerfast.plugins.HostPattern
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.UrlSafety
import com.powerfast.plugins.net.Urls

class SpecException(message: String) : Exception(message)

/**
 * A site extractor written as data (B-0283 extractor plug-ins, B-0673 site add-ons, A-0441):
 *
 *     { "id": "example.videos",
 *       "match": "https://video.example.org/watch/{id}",
 *       "request": "https://api.example.org/v1/videos/{id}",
 *       "fields": { "title": "$.data.title", "duration": "$.data.duration", "thumbnail": "$.data.poster" },
 *       "formats": { "list": "$.data.sources[*]", "url": "$.src", "height": "$.height", "mime": "$.type" },
 *       "subtitles": { "list": "$.data.captions[*]", "url": "$.src", "language": "$.lang" },
 *       "entries": { "list": "$.items[*]", ... same keys as the top level ... } }
 *
 * The grammar has URL templates and JSON paths only: no regular expressions, no script, no way to
 * compute a signature or decode an obfuscated value. A site that needs any of that cannot be described
 * here, by design. The request URL must be covered by the plug-in's granted host permissions, and it is
 * a public JSON interface of the site.
 */
class DeclarativeSpec(
    val id: String,
    val match: UrlTemplate,
    val request: String,
    val fields: Map<String, JsonPath>,
    val formats: ListSpec?,
    val subtitles: ListSpec?,
    val entries: ListSpec?,
) {
    class ListSpec(val list: JsonPath, val fields: Map<String, JsonPath>, val formats: ListSpec?)

    companion object {
        private val ID = Regex("^[a-z0-9]+(?:[.-][a-z0-9]+)*$")
        private val INFO_FIELDS = setOf("id", "title", "description", "uploader", "duration", "thumbnail", "published", "ageLimit", "album", "artist", "pageUrl")
        private val FORMAT_FIELDS = setOf("url", "height", "width", "mime", "bitrate", "size", "language", "fps", "vcodec", "acodec", "label")

        fun parse(json: String): DeclarativeSpec {
            val m = try { Json.parse(json) as? Map<*, *> } catch (e: Exception) { null } ?: throw SpecException("extractor spec is not a JSON object")
            val id = (m["id"] as? String)?.takeIf { ID.matches(it) } ?: throw SpecException("bad or missing id")
            val known = setOf("id", "match", "request", "fields", "formats", "subtitles", "entries", "comment")
            (m.keys - known).firstOrNull()?.let { throw SpecException("unknown key '$it' (scripts and expressions are not part of the grammar)") }
            val match = UrlTemplate.parse(m["match"] as? String ?: throw SpecException("match is missing"))
            val request = m["request"] as? String ?: throw SpecException("request is missing")
            if (!request.startsWith("https://")) throw SpecException("request must be https")
            Regex("\\{([a-zA-Z0-9_]+)\\}").findAll(request).forEach { if (it.groupValues[1] !in match.names) throw SpecException("request uses unknown variable '${it.groupValues[1]}'") }
            fun fieldMap(v: Any?, allowed: Set<String>): Map<String, JsonPath> = (v as? Map<*, *>).orEmpty().entries
                .filter { it.key != "list" && it.key != "formats" }
                .associate { (k, p) ->
                    if (k !in allowed) throw SpecException("unknown field '$k'")
                    k as String to JsonPath.parse(p as? String ?: throw SpecException("field '$k' must be a JSON path"))
                }
            fun listSpec(v: Any?, allowed: Set<String>, nestedFormats: Boolean): ListSpec? {
                val lm = v as? Map<*, *> ?: return null
                val list = JsonPath.parse(lm["list"] as? String ?: throw SpecException("list path is missing"))
                return ListSpec(list, fieldMap(lm, allowed), if (nestedFormats) listSpec(lm["formats"], FORMAT_FIELDS, false) else null)
            }
            val formats = listSpec(m["formats"], FORMAT_FIELDS, false)
            val entries = listSpec(m["entries"], INFO_FIELDS, true)
            if (formats == null && entries == null) throw SpecException("the spec needs formats or entries")
            if (formats != null && "url" !in formats.fields) throw SpecException("formats need a url path")
            return DeclarativeSpec(id, match, request, fieldMap(m["fields"], INFO_FIELDS), formats, listSpec(m["subtitles"], setOf("url", "language", "label"), false), entries)
        }
    }
}

/** `https://host/path/{name}/more` — literal text with named segments; a segment matches up to the next '/', '?' or '#'. */
class UrlTemplate private constructor(private val parts: List<String>, val names: List<String>) {
    fun match(url: String): Map<String, String>? {
        var pos = 0
        val out = LinkedHashMap<String, String>()
        for ((i, lit) in parts.withIndex()) {
            if (!url.startsWith(lit, pos)) return null
            pos += lit.length
            if (i < names.size) {
                var end = pos
                while (end < url.length && url[end] != '/' && url[end] != '?' && url[end] != '#' && url[end] != '&') end++
                if (end == pos) return null
                val v = url.substring(pos, end)
                if (!v.all { it.isLetterOrDigit() || it in "-_.~%" } || v.length > 200) return null
                out[names[i]] = v
                pos = end
            }
        }
        val rest = url.substring(pos)
        return if (rest.isEmpty() || rest[0] == '?' || rest[0] == '#' || rest == "/") out else null
    }

    companion object {
        fun parse(t: String): UrlTemplate {
            if (!t.startsWith("https://")) throw SpecException("match must be an https URL template")
            val parts = ArrayList<String>(); val names = ArrayList<String>()
            var i = 0
            while (true) {
                val open = t.indexOf('{', i)
                if (open < 0) { parts += t.substring(i); break }
                val close = t.indexOf('}', open)
                if (close < 0) throw SpecException("unclosed { in match")
                val name = t.substring(open + 1, close)
                if (!name.matches(Regex("^[a-zA-Z][a-zA-Z0-9_]{0,30}$")) || name in names) throw SpecException("bad variable '{$name}'")
                parts += t.substring(i, open); names += name
                i = close + 1
            }
            val host = parts[0].removePrefix("https://")
            if (!host.contains('/') ) throw SpecException("the host must be literal in match")
            return UrlTemplate(parts, names)
        }
    }

    fun fill(template: String, vars: Map<String, String>): String = Regex("\\{([a-zA-Z0-9_]+)\\}").replace(template) { Urls.encode(vars[it.groupValues[1]] ?: "") }
}

/** `$.a.b[0].c` and `[*]`; nothing else (no filters, no functions). */
class JsonPath private constructor(private val steps: List<Any>) {
    fun all(root: Any?): List<Any?> {
        var cur: List<Any?> = listOf(root)
        for (s in steps) {
            cur = when (s) {
                is String -> cur.mapNotNull { (it as? Map<*, *>)?.get(s) }
                is Int -> if (s < 0) cur.flatMap { (it as? List<*>) ?: emptyList() } else cur.mapNotNull { (it as? List<*>)?.getOrNull(s) }
                else -> cur
            }
            if (cur.size > 5000) cur = cur.take(5000)
        }
        return cur
    }
    fun first(root: Any?): Any? = all(root).firstOrNull()
    fun string(root: Any?): String? = when (val v = first(root)) { is String -> v.takeIf { it.isNotBlank() }; is Number, is Boolean -> v.toString(); else -> null }

    companion object {
        private val STEP = Regex("\\.([A-Za-z_][A-Za-z0-9_-]*)|\\[(\\d{1,4}|\\*)\\]")
        fun parse(p: String): JsonPath {
            if (!p.startsWith("$")) throw SpecException("a JSON path starts with $")
            val steps = ArrayList<Any>()
            var i = 1
            while (i < p.length) {
                val m = STEP.matchAt(p, i) ?: throw SpecException("bad JSON path '$p'")
                if (m.groupValues[1].isNotEmpty()) steps += m.groupValues[1] else steps += (m.groupValues[2].toIntOrNull() ?: -1)
                i = m.range.last + 1
            }
            if (steps.size > 20) throw SpecException("JSON path too deep")
            return JsonPath(steps)
        }
    }
}

/**
 * Runs a [DeclarativeSpec]. [hostPermissions] are the plug-in's granted patterns: the page URL and the
 * request URL must both be covered, and every media URL in the answer must be a plain http(s) URL.
 */
class DeclarativeExtractor(private val spec: DeclarativeSpec, private val hostPermissions: List<HostPattern>) : Extractor {
    override val id: String = spec.id
    override fun suitable(url: String): Boolean = spec.match.match(url) != null && hostPermissions.any { it.matches(url) }

    override fun extract(ctx: ExtractionContext, url: String, page: HttpResponse?): Extraction {
        val vars = spec.match.match(url) ?: return Extraction.NoMatch
        val api = spec.match.fill(spec.request, vars)
        if (hostPermissions.none { it.matches(api) }) return Extraction.Failed("no-host-permission", "the plug-in has no permission for its request address", false)
        val res = ctx.get(api, "application/json")
        ExtractorRegistryRefusal.of(res)?.let { return it }
        val root = try { Json.parse(res.text()) } catch (e: Exception) { return Extraction.Failed("bad-answer", "the site did not answer with JSON", false) }
        if (spec.entries != null) {
            val items = spec.entries.list.all(root).mapIndexedNotNull { i, node -> info(node, spec.entries.fields, spec.entries.formats, null, url, "${vars.values.firstOrNull() ?: "item"}-$i") }
            if (items.isEmpty()) return Extraction.NoMatch
            return Extraction.Many(MediaList(vars.values.firstOrNull() ?: url, url, id, spec.fields["title"]?.string(root), items))
        }
        val one = info(root, spec.fields, spec.formats, spec.subtitles, url, vars.values.firstOrNull() ?: "item") ?: return Extraction.Failed("no-formats", "the answer lists no media", false)
        return Extraction.Single(one)
    }

    private fun info(node: Any?, fields: Map<String, JsonPath>, formats: DeclarativeSpec.ListSpec?, subtitles: DeclarativeSpec.ListSpec?, pageUrl: String, fallbackId: String): MediaInfo? {
        fun f(k: String) = fields[k]?.string(node)
        val fs = formats?.list?.all(node).orEmpty().mapIndexedNotNull { i, fn ->
            fun g(k: String) = formats!!.fields[k]?.string(fn)
            val u = g("url")?.let { Urls.resolve(pageUrl, it) } ?: return@mapIndexedNotNull null
            if (UrlSafety.check(u) !is UrlSafety.Verdict.Allowed) return@mapIndexedNotNull null
            var kind = Mime.kindOf(u, g("mime"))
            if (kind == FormatKind.UNKNOWN) kind = FormatKind.MUXED
            MediaFormat("$id-$i", u, kind, Mime.extOf(u), g("mime"), g("width")?.toDoubleOrNull()?.toInt(), g("height")?.toDoubleOrNull()?.toInt(), g("fps")?.toDoubleOrNull(),
                g("vcodec"), g("acodec"), g("bitrate")?.toDoubleOrNull()?.toInt(), g("size")?.toDoubleOrNull()?.toLong(), g("language"), note = g("label"))
        }
        if (fs.isEmpty()) return null
        val subs = subtitles?.list?.all(node).orEmpty().mapNotNull { sn ->
            val u = subtitles!!.fields["url"]?.string(sn)?.let { Urls.resolve(pageUrl, it) } ?: return@mapNotNull null
            SubtitleTrack(u, subtitles.fields["language"]?.string(sn), subtitles.fields["label"]?.string(sn), Mime.extOf(u))
        }
        return MediaInfo(
            id = (f("id") ?: fallbackId).take(200), pageUrl = f("pageUrl")?.let { Urls.resolve(pageUrl, it) } ?: pageUrl, extractor = id, title = f("title"),
            description = f("description")?.take(5000), uploader = f("uploader"), durationSeconds = Durations.parse(f("duration")),
            thumbnailUrl = f("thumbnail")?.let { Urls.resolve(pageUrl, it) }, published = f("published"), ageLimit = f("ageLimit")?.toIntOrNull(),
            formats = fs, subtitles = subs, album = f("album"), artist = f("artist"),
        )
    }
}

internal object ExtractorRegistryRefusal {
    fun of(res: HttpResponse): Extraction? = if (res.isSuccess) null else
        (com.powerfast.extractors.ExtractorRegistry.refusalFor(res) ?: Extraction.Failed("http-${res.status}", "the site answered HTTP ${res.status}", false))
}
