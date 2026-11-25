package com.powerfast.rules

import com.powerfast.r3.common.Glob
import com.powerfast.r3.common.Json
import com.powerfast.r3.common.SafeRegex
import com.powerfast.r3.common.Sizes
import com.powerfast.r3.common.Urls
import com.powerfast.r3.common.bool
import com.powerfast.r3.common.int
import com.powerfast.r3.common.list
import com.powerfast.r3.common.long
import com.powerfast.r3.common.obj
import com.powerfast.r3.common.str
import com.powerfast.r3.common.strings
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** What a rule looks at. */
data class LinkFacts(
    val url: String,
    val fileName: String,
    val sizeBytes: Long? = null,
    val mimeType: String? = null,
    val sourcePage: String? = null,
    val packageName: String? = null,
    val category: String? = null,
    val tags: Set<String> = emptySet(),
    val addedAtMillis: Long = 0,
) {
    val host: String get() = Urls.host(url) ?: ""
    val extension: String get() = Urls.extension(fileName)
}

enum class Field { URL, HOST, FILE_NAME, EXTENSION, SIZE, MIME, SOURCE_PAGE, PACKAGE, CATEGORY, TAG }
enum class Op { CONTAINS, NOT_CONTAINS, EQUALS, NOT_EQUALS, WILDCARD, REGEX, IN_LIST, GREATER, LESS, HOST_IS }

data class Condition(val field: Field, val op: Op, val value: String) {
    /** Groups of a REGEX match, for `{match:N}` in templates. */
    fun match(f: LinkFacts): List<String>? {
        if (field == Field.SIZE) {
            val want = Sizes.parse(value) ?: return null
            val have = f.sizeBytes ?: return null
            return when (op) { Op.GREATER -> have > want; Op.LESS -> have < want; Op.EQUALS -> have == want; Op.NOT_EQUALS -> have != want; else -> false }.let { if (it) emptyList() else null }
        }
        if (field == Field.TAG) {
            val has = f.tags.any { it.equals(value, true) }
            return (if (op == Op.NOT_EQUALS || op == Op.NOT_CONTAINS) !has else has).let { if (it) emptyList() else null }
        }
        val text = when (field) {
            Field.URL -> f.url; Field.HOST -> f.host; Field.FILE_NAME -> f.fileName; Field.EXTENSION -> f.extension; Field.MIME -> f.mimeType ?: ""
            Field.SOURCE_PAGE -> f.sourcePage ?: ""; Field.PACKAGE -> f.packageName ?: ""; Field.CATEGORY -> f.category ?: ""; else -> ""
        }
        val ok = when (op) {
            Op.CONTAINS -> text.contains(value, true)
            Op.NOT_CONTAINS -> !text.contains(value, true)
            Op.EQUALS -> text.equals(value, true)
            Op.NOT_EQUALS -> !text.equals(value, true)
            Op.WILDCARD -> Glob.matches(value, text)
            Op.IN_LIST -> value.split(',', ' ', ';').map { it.trim().trimStart('.').lowercase() }.filter { it.isNotEmpty() }.contains(text.lowercase())
            Op.HOST_IS -> Urls.hostMatches(value, text)
            Op.REGEX -> { val r = SafeRegex.compile(value) ?: return null; val m = SafeRegex.find(r, text) ?: return null; return m.groupValues }
            else -> false
        }
        return if (ok) emptyList() else null
    }
}

/** What a matching rule sets (B-0635, B-0636). Null = leave unchanged. Later rules do not override earlier ones. */
data class Actions(
    val folder: String? = null,
    val fileName: String? = null,
    val packageName: String? = null,
    val priority: Int? = null,
    val autoExtract: Boolean? = null,
    val autoStart: Boolean? = null,
    val connections: Int? = null,
    val speedLimitBytesPerSecond: Long? = null,
    val category: String? = null,
    val addTags: List<String> = emptyList(),
    val moveToAfterDownload: String? = null,
    val enabled: Boolean? = null,
    val comment: String? = null,
    /** Per-site queue recipe (A-0542): at most this many at once from the matched host. */
    val maxParallelPerHost: Int? = null,
    val waitBetweenMillis: Long? = null,
    val referer: String? = null,
    val userAgent: String? = null,
    /** Link filter (B-0638): do not add the link at all. */
    val drop: Boolean = false,
    /** Abort when the file is larger than this (R-0025). */
    val maxFileBytes: Long? = null,
)

data class Rule(val name: String, val conditions: List<Condition>, val actions: Actions, val enabled: Boolean = true, val matchAll: Boolean = true, val stopAfter: Boolean = false)

data class Decision(
    val folder: String? = null, val fileName: String? = null, val packageName: String? = null, val priority: Int? = null, val autoExtract: Boolean? = null,
    val autoStart: Boolean? = null, val connections: Int? = null, val speedLimitBytesPerSecond: Long? = null, val category: String? = null, val tags: List<String> = emptyList(),
    val moveToAfterDownload: String? = null, val enabled: Boolean? = null, val comment: String? = null, val maxParallelPerHost: Int? = null, val waitBetweenMillis: Long? = null,
    val referer: String? = null, val userAgent: String? = null, val drop: Boolean = false, val maxFileBytes: Long? = null, val appliedRules: List<String> = emptyList(),
)

/**
 * Template variables (B-0637): `{name}` file name without extension, `{ext}`, `{filename}`, `{host}`, `{domain}`,
 * `{package}`, `{category}`, `{source}` (host of the page the link was found on), `{date}` (yyyy-MM-dd),
 * `{date:PATTERN}`, `{year}`, `{month}`, `{day}`, `{match:N}` (group N of the rule's first REGEX condition).
 * Values are made safe for a path: a variable can never add a separator or "..".
 */
object Templates {
    private val VAR = Regex("\\{([a-z]+)(?::([^}]*))?}")

    fun safeSegment(s: String): String {
        val t = s.replace(Regex("[\\u0000-\\u001f<>:\"|?*\\\\/]"), "_").trim().trimEnd('.', ' ')
        return if (t.isEmpty() || t == "." || t == "..") "_" else t.take(120)
    }

    fun expand(template: String, f: LinkFacts, groups: List<String> = emptyList(), zone: ZoneId = ZoneId.systemDefault(), asPath: Boolean = false): String {
        val time = Instant.ofEpochMilli(f.addedAtMillis).atZone(zone)
        val out = VAR.replace(template) { m ->
            val arg = m.groupValues[2]
            val v = when (m.groupValues[1]) {
                "name" -> f.fileName.substringBeforeLast('.', f.fileName).ifEmpty { f.fileName }
                "ext" -> f.extension
                "filename" -> f.fileName
                "host" -> f.host
                "domain" -> f.host.split('.').takeLast(2).joinToString(".")
                "package" -> f.packageName ?: ""
                "category" -> f.category ?: ""
                "source" -> f.sourcePage?.let { Urls.host(it) } ?: ""
                "date" -> try { DateTimeFormatter.ofPattern(arg.ifEmpty { "yyyy-MM-dd" }).format(time) } catch (_: Exception) { DateTimeFormatter.ISO_LOCAL_DATE.format(time) }
                "year" -> time.year.toString()
                "month" -> "%02d".format(time.monthValue)
                "day" -> "%02d".format(time.dayOfMonth)
                "match" -> groups.getOrNull(arg.toIntOrNull() ?: 0) ?: ""
                else -> return@replace m.value
            }
            safeSegment(v).let { if (v.isEmpty()) "" else it }
        }
        // Only the template's own text can make a path absolute; an empty variable at the start cannot.
        return if (asPath) (if (template.startsWith("/")) "/" else "") + safePath(out.trimStart('/', '\\')) else safeSegment(out)
    }

    /** A relative folder path: separators kept, every segment made safe, no empty or parent segments. */
    fun safePath(path: String): String {
        val absolute = path.startsWith("/")
        val segs = path.replace('\\', '/').split('/').map { it.trim() }.filter { it.isNotEmpty() && it != "." && it != ".." }.map { safeSegment(it) }
        return (if (absolute) "/" else "") + segs.joinToString("/")
    }
}

/** Packagizer-style rule engine (B-0634): ordered rules, first value wins per setting, tags accumulate. No scripting. */
class Packagizer(val rules: List<Rule>, private val zone: ZoneId = ZoneId.systemDefault()) {
    fun decide(f: LinkFacts): Decision {
        var d = Decision()
        for (r in rules) {
            if (!r.enabled) continue
            val results = r.conditions.map { it.match(f) }
            val matched = if (r.conditions.isEmpty()) true else if (r.matchAll) results.all { it != null } else results.any { it != null }
            if (!matched) continue
            val groups = r.conditions.zip(results).firstOrNull { it.first.op == Op.REGEX && it.second != null }?.second ?: emptyList()
            val a = r.actions
            fun path(t: String?) = t?.let { Templates.expand(it, f, groups, zone, asPath = true) }?.takeIf { it.isNotEmpty() }
            fun name(t: String?) = t?.let { Templates.expand(it, f, groups, zone) }?.takeIf { it.isNotEmpty() && it != "_" }
            d = d.copy(
                folder = d.folder ?: path(a.folder), fileName = d.fileName ?: name(a.fileName), packageName = d.packageName ?: name(a.packageName), priority = d.priority ?: a.priority,
                autoExtract = d.autoExtract ?: a.autoExtract, autoStart = d.autoStart ?: a.autoStart, connections = d.connections ?: a.connections?.coerceIn(1, 32),
                speedLimitBytesPerSecond = d.speedLimitBytesPerSecond ?: a.speedLimitBytesPerSecond?.takeIf { it > 0 }, category = d.category ?: a.category,
                tags = (d.tags + a.addTags.map { Tags.normalize(it) }.filter { it.isNotEmpty() }).distinct(), moveToAfterDownload = d.moveToAfterDownload ?: path(a.moveToAfterDownload),
                enabled = d.enabled ?: a.enabled, comment = d.comment ?: a.comment, maxParallelPerHost = d.maxParallelPerHost ?: a.maxParallelPerHost?.coerceIn(1, 16),
                waitBetweenMillis = d.waitBetweenMillis ?: a.waitBetweenMillis?.coerceIn(0, 3_600_000), referer = d.referer ?: a.referer, userAgent = d.userAgent ?: a.userAgent,
                drop = d.drop || a.drop, maxFileBytes = d.maxFileBytes ?: a.maxFileBytes, appliedRules = d.appliedRules + r.name)
            if (r.stopAfter || a.drop) break
        }
        return d
    }

    companion object {
        const val MAX_RULES = 500

        fun toJson(rules: List<Rule>): String = Json.stringify(mapOf("version" to 1, "rules" to rules.map { r ->
            linkedMapOf("name" to r.name, "enabled" to r.enabled, "matchAll" to r.matchAll, "stopAfter" to r.stopAfter,
                "conditions" to r.conditions.map { linkedMapOf("field" to it.field.name, "op" to it.op.name, "value" to it.value) },
                "actions" to linkedMapOf<String, Any?>().apply {
                    val a = r.actions
                    a.folder?.let { put("folder", it) }; a.fileName?.let { put("fileName", it) }; a.packageName?.let { put("packageName", it) }; a.priority?.let { put("priority", it) }
                    a.autoExtract?.let { put("autoExtract", it) }; a.autoStart?.let { put("autoStart", it) }; a.connections?.let { put("connections", it) }
                    a.speedLimitBytesPerSecond?.let { put("speedLimit", it) }; a.category?.let { put("category", it) }; if (a.addTags.isNotEmpty()) put("addTags", a.addTags)
                    a.moveToAfterDownload?.let { put("moveTo", it) }; a.enabled?.let { put("enabled", it) }; a.comment?.let { put("comment", it) }
                    a.maxParallelPerHost?.let { put("maxParallelPerHost", it) }; a.waitBetweenMillis?.let { put("waitBetweenMillis", it) }; a.referer?.let { put("referer", it) }
                    a.userAgent?.let { put("userAgent", it) }; if (a.drop) put("drop", true); a.maxFileBytes?.let { put("maxFileBytes", it) }
                })
        }))

        /** Reads rules; entries that are not understood are skipped and reported, never guessed. */
        fun fromJson(text: String): Pair<List<Rule>, List<String>> {
            val errors = ArrayList<String>()
            val root = try { Json.parseObject(text) } catch (_: Json.ParseException) { return emptyList<Rule>() to listOf("not a rules file") }
            val out = ArrayList<Rule>()
            for ((i, raw) in (root.list("rules") ?: emptyList()).take(MAX_RULES).withIndex()) {
                @Suppress("UNCHECKED_CAST")
                val m = raw as? Map<String, Any?> ?: continue
                try {
                    val conds = (m.list("conditions") ?: emptyList()).map { c ->
                        @Suppress("UNCHECKED_CAST") val cm = c as Map<String, Any?>
                        val cond = Condition(Field.valueOf(cm.str("field")!!), Op.valueOf(cm.str("op")!!), cm.str("value") ?: "")
                        if (cond.op == Op.REGEX && SafeRegex.compile(cond.value) == null) throw IllegalArgumentException("bad regex")
                        cond
                    }
                    val a = m.obj("actions") ?: emptyMap()
                    out += Rule(m.str("name") ?: "rule ${i + 1}", conds, Actions(a.str("folder"), a.str("fileName"), a.str("packageName"), a.int("priority"), a.bool("autoExtract"), a.bool("autoStart"),
                        a.int("connections"), a.long("speedLimit"), a.str("category"), a.strings("addTags"), a.str("moveTo"), a.bool("enabled"), a.str("comment"), a.int("maxParallelPerHost"),
                        a.long("waitBetweenMillis"), a.str("referer"), a.str("userAgent"), a.bool("drop") ?: false, a.long("maxFileBytes")), m.bool("enabled") ?: true, m.bool("matchAll") ?: true, m.bool("stopAfter") ?: false)
                } catch (e: Exception) { errors += "rule ${i + 1}: ${e.message ?: "invalid"}" }
            }
            return out to errors
        }

        /** Domain rule (B-0633): shorthand for "host is X → these settings". */
        fun domainRule(hostPattern: String, actions: Actions): Rule = Rule("site: $hostPattern", listOf(Condition(Field.HOST, Op.HOST_IS, hostPattern)), actions)
    }
}

/** Tags / labels (A-0361, C-0048, B-0534) and categories with their own folder and limits (A-0360, C-0268, A-0526). */
object Tags {
    fun normalize(tag: String): String = tag.trim().replace(Regex("[\\s,;]+"), "-").trim('-').take(40)
    fun parse(text: String): List<String> = text.split(',', ';', '\n').map { normalize(it) }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
}

data class Category(val name: String, val folder: String, val extensions: Set<String> = emptySet(), val speedLimitBytesPerSecond: Long? = null, val maxParallel: Int? = null, val appendLabelToPath: Boolean = false)

object Categories {
    val DEFAULTS = listOf(
        Category("Video", "Video", setOf("mp4", "mkv", "webm", "avi", "mov", "flv", "wmv", "m4v", "3gp", "ts", "mpg", "mpeg")),
        Category("Music", "Music", setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "wma")),
        Category("Documents", "Documents", setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "epub", "txt", "csv")),
        Category("Compressed", "Compressed", setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz")),
        Category("Programs", "Programs", setOf("apk", "exe", "msi", "dmg", "deb", "iso", "xapk", "apks")),
        Category("Pictures", "Pictures", setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "avif")),
    )

    fun forFile(fileName: String, categories: List<Category> = DEFAULTS): Category? = Urls.extension(fileName).let { e -> categories.firstOrNull { e in it.extensions } }

    /** Save folder under [base]: the category folder, plus the label as a sub-folder when asked (C-0257). */
    fun folderFor(base: String, category: Category?, label: String? = null): String {
        val parts = ArrayList<String>()
        parts += base.trimEnd('/')
        if (category != null) parts += Templates.safePath(category.folder)
        if (category?.appendLabelToPath == true && !label.isNullOrBlank()) parts += Templates.safeSegment(label)
        return parts.filter { it.isNotEmpty() }.joinToString("/")
    }

    /** Granular limits (A-0377, A-0533): the effective limit is the lowest of those that apply; null = unlimited. */
    fun effectiveLimit(vararg limits: Long?): Long? = limits.filterNotNull().filter { it > 0 }.minOrNull()
}
