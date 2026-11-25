package com.powerfast.innovations.insights

/** Arabic text normalisation shared by search (N-076), rules (N-035) and filing (N-039). */
object ArabicText {
    /** Eastern Arabic and Persian digits to ASCII. */
    fun digits(s: String): String = buildString(s.length) { for (c in s) append(when (c) { in '٠'..'٩' -> '0' + (c - '٠'); in '۰'..'۹' -> '0' + (c - '۰'); else -> c }) }

    /** Search key: no diacritics or tatweel; hamza forms → ا / و / ي; ta marbuta → ه; alef maqsura → ي; lower-case Latin; digits unified. */
    fun normalize(s: String): String = buildString(s.length) {
        for (c in digits(s)) when (c) {
            in 'ً'..'ٟ', 'ٰ', 'ـ', in 'ۖ'..'ۭ' -> Unit
            'أ', 'إ', 'آ', 'ٱ' -> append('ا'); 'ؤ' -> append('و'); 'ئ', 'ى', 'ی' -> append('ي'); 'ة' -> append('ه'); 'ک' -> append('ك'); 'ء' -> Unit
            '‌', '‍', '‎', '‏' -> Unit
            else -> append(c.lowercaseChar())
        }
    }

    private val TRANSLIT = mapOf('ا' to "a", 'ب' to "b", 'ت' to "t", 'ث' to "th", 'ج' to "j", 'ح' to "h", 'خ' to "kh", 'د' to "d", 'ذ' to "th", 'ر' to "r", 'ز' to "z", 'س' to "s", 'ش' to "sh", 'ص' to "s", 'ض' to "d",
        'ط' to "t", 'ظ' to "z", 'ع' to "a", 'غ' to "gh", 'ف' to "f", 'ق' to "q", 'ك' to "k", 'ل' to "l", 'م' to "m", 'ن' to "n", 'ه' to "h", 'و' to "w", 'ي' to "y")
    /** A consonant skeleton used to match Latin transliteration loosely: vowels dropped, digraphs and look-alikes folded. */
    fun skeleton(s: String): String {
        val n = normalize(s); val latin = StringBuilder()
        for (c in n) { val t = TRANSLIT[c]; if (t != null) latin.append(t) else if (c.isLetterOrDigit() && c.code < 128) latin.append(c) else if (c.isWhitespace()) latin.append(' ') }
        var x = latin.toString().replace("ph", "f").replace("kh", "k").replace("gh", "g").replace("sh", "s").replace("th", "t").replace("ch", "s").replace("ou", "w").replace("oo", "w").replace("ee", "y")
        x = x.replace('q', 'k').replace('c', 'k').replace('g', 'j').replace('z', 's').replace('p', 'b').replace('v', 'f').replace('e', 'a').replace('i', 'y').replace('o', 'w').replace('u', 'w')
        // drop vowels/semi-vowels and "h"; collapse doubles
        val sb = StringBuilder(); for (c in x) { if (c in "aywh") continue; if (sb.isNotEmpty() && sb.last() == c && c != ' ') continue; sb.append(c) }
        return sb.toString().trim().replace(Regex(" +"), " ")
    }
}

/** N-076 — Arabic-normalised full-text library search (names, sources, extracted text). */
class LibrarySearch {
    data class Doc(val id: Long, val name: String, val source: String? = null, val text: String? = null, val location: String? = null)
    data class Hit(val doc: Doc, val score: Int, val via: String)
    private class Indexed(val doc: Doc, val name: String, val source: String, val text: String, val skeletonWords: List<String>)
    private val docs = LinkedHashMap<Long, Indexed>()

    fun put(d: Doc) { docs[d.id] = Indexed(d, ArabicText.normalize(d.name), ArabicText.normalize(d.source ?: ""), ArabicText.normalize(d.text ?: ""), words(d.name).map { ArabicText.skeleton(it) }.filter { it.length >= 2 }) }
    fun remove(id: Long) { docs.remove(id) }
    private fun words(s: String) = s.split(Regex("[\\s._\\-()\\[\\]،,]+")).filter { it.isNotBlank() }

    /** All query words must match (AND). Exact normalised matches rank above transliteration matches. */
    fun search(query: String, limit: Int = 50): List<Hit> {
        val qs = words(query).map { ArabicText.normalize(it) }.filter { it.isNotEmpty() }; if (qs.isEmpty()) return emptyList()
        val out = ArrayList<Hit>()
        for (d in docs.values) { var score = 0; var via = "name"; var ok = true
            for (q in qs) { when {
                d.name.contains(q) -> score += 10
                d.source.contains(q) -> { score += 4; via = "source" }
                d.text.contains(q) -> { score += 3; via = "text" }
                else -> { val sk = ArabicText.skeleton(q)
                    if (sk.length >= 2 && d.skeletonWords.any { it == sk || (sk.length >= 3 && (it.startsWith(sk) || sk.startsWith(it) && it.length >= 3)) }) { score += 2; via = "transliteration" } else ok = false } }
                if (!ok) break }
            if (ok) out += Hit(d.doc, score, via) }
        return out.sortedByDescending { it.score }.take(limit)
    }
}

/** N-043 — paste-anything harvester with gap detection. */
object Harvester {
    data class Series(val pattern: String, val present: List<Int>, val missing: List<Int>, val urls: List<String>)
    data class Harvest(val urls: List<String>, val series: List<Series>, val singles: List<String>)
    private val URL = Regex("(?i)\\b((?:https?|ftp|sftp)://[^\\s<>\"'`]+|magnet:\\?[^\\s<>\"'`]+)")

    /** Extracts every link from mixed text; trailing punctuation and unbalanced brackets are trimmed; duplicates dropped. */
    fun links(text: String): List<String> = URL.findAll(text).map { m -> var u = m.value
        while (u.isNotEmpty() && (u.last() in ".,;:!?،؛»\"'" || (u.last() == ')' && u.count { it == ')' } > u.count { it == '(' }) || (u.last() == ']' && u.count { it == ']' } > u.count { it == '[' }))) u = u.dropLast(1)
        u }.filter { it.length > 10 }.distinct().toList()

    /** Groups numbered series by the LAST number of the file name ("part03.rar", "ep_12.mp4", ".r07", ".007") and flags gaps. */
    fun harvest(text: String): Harvest {
        val urls = links(text); val groups = LinkedHashMap<String, MutableList<Pair<Int, String>>>()
        val num = Regex("(\\d{1,4})(?=\\D*$)")
        for (u in urls) { if (u.startsWith("magnet:", true)) continue
            val path = u.substringBefore('?').substringBefore('#'); val name = path.substringAfterLast('/')
            // The number is searched in the extension only when the extension is the volume number (.007, .r07, .z01).
            val ext = name.substringAfterLast('.', ""); val numericExt = ext.matches(Regex("(?i)\\d{2,4}|[rz]\\d{2}"))
            val scope = if (numericExt || ext.isEmpty()) name else name.dropLast(ext.length + 1)
            val m = num.find(scope) ?: continue
            val key = path.substringBeforeLast('/') + "/" + name.replaceRange(m.range, "#")
            groups.getOrPut(key) { ArrayList() } += m.value.toInt() to u }
        val series = ArrayList<Series>(); val inSeries = HashSet<String>()
        for ((k, v) in groups) { if (v.size < 2) continue
            val nums = v.map { it.first }.distinct().sorted(); val start = if (nums.first() <= 1) nums.first() else nums.first()
            val missing = (start..nums.last()).filter { it !in nums } .let { if (nums.first() == 2) listOf(1) + it else it }
            series += Series(k, nums, missing, v.sortedBy { it.first }.map { it.second }); inSeries += v.map { it.second } }
        return Harvest(urls, series, urls.filter { it !in inSeries })
    }
}

/** N-044 — multi-volume archive doctor: is the set complete, and which volume is damaged? */
object VolumeDoctor {
    data class Volume(val name: String, val bytes: Long, val ok: Boolean? = null /* per-volume check result (CRC/hash) when known */)
    data class SetReport(val base: String, val scheme: String, val present: List<Int>, val missing: List<Int>, val suspectSizes: List<String>, val damaged: List<String>, val complete: Boolean, val refetch: List<String>)

    private val SCHEMES = listOf(
        "partN.rar" to Regex("(?i)^(.*)\\.part(\\d+)\\.rar$"), "7z.NNN" to Regex("(?i)^(.*\\.7z)\\.(\\d{3})$"), "zip.NNN" to Regex("(?i)^(.*\\.zip)\\.(\\d{3})$"), "NNN" to Regex("(?i)^(.*)\\.(\\d{3})$"),
        "rNN" to Regex("(?i)^(.*)\\.r(\\d{2})$"), "zNN" to Regex("(?i)^(.*)\\.z(\\d{2})$"))

    /**
     * All volumes but the last have the same size; a middle volume with a different size is suspect (truncated).
     * Old-style sets have a head volume without a number (name.rar + .r00…, name.zip + .z01…).
     */
    fun examine(files: List<Volume>): List<SetReport> {
        val sets = LinkedHashMap<Pair<String, String>, MutableList<Pair<Int, Volume>>>()
        for (f in files) for ((scheme, re) in SCHEMES) { val m = re.matchEntire(f.name) ?: continue; sets.getOrPut(m.groupValues[1].lowercase() to scheme) { ArrayList() } += m.groupValues[2].toInt() to f; break }
        return sets.map { (key, list) ->
            val (base, scheme) = key; val nums = list.map { it.first }.sorted()
            val first = when (scheme) { "rNN" -> 0; else -> 1 }
            val missing = ArrayList((first..nums.last()).filter { it !in nums })
            val head = when (scheme) { "rNN" -> "$base.rar"; "zNN" -> "$base.zip"; else -> null }
            val missingNames = ArrayList<String>()
            if (head != null && files.none { it.name.equals(head, true) }) missingNames += head
            val width = list.first().second.name.let { n -> SCHEMES.first { it.first == scheme }.second.matchEntire(n)!!.groupValues[2].length }
            missingNames += missing.map { n -> template(list.first().second.name, scheme, n, width) }
            val sorted = list.sortedBy { it.first }; val body = sorted.dropLast(1).map { it.second }
            val common = body.groupingBy { it.bytes }.eachCount().maxByOrNull { it.value }?.key
            val suspect = body.filter { common != null && it.bytes != common }.map { it.name } + (if (common != null && sorted.last().second.bytes > common) listOf(sorted.last().second.name) else emptyList())
            val damaged = list.filter { it.second.ok == false }.map { it.second.name }
            SetReport(base, scheme, nums, missing, suspect, damaged, missingNames.isEmpty() && suspect.isEmpty() && damaged.isEmpty(), (missingNames + suspect + damaged).distinct())
        }
    }
    private fun template(sample: String, scheme: String, n: Int, width: Int): String { val num = n.toString().padStart(width, '0')
        return when (scheme) { "partN.rar" -> sample.replace(Regex("(?i)\\.part\\d+\\.rar$"), ".part$num.rar"); "rNN" -> sample.dropLast(2) + num; "zNN" -> sample.dropLast(2) + num; else -> sample.dropLast(width) + num } }
}

/** N-042 — real-link finder on download pages: rank candidate links, mark fake "download" buttons, explain why. */
object RealLinkFinder {
    data class Candidate(val href: String, val text: String, val pageHost: String, val insideIframeOrAdSlot: Boolean = false, val rel: String? = null, val downloadAttr: Boolean = false, val imageOnly: Boolean = false, val declaredBytes: Long? = null)
    data class Ranked(val candidate: Candidate, val score: Int, val reasons: List<String>, val likelyFake: Boolean)
    private val FILE_EXT = Regex("(?i)\\.(zip|rar|7z|iso|apk|exe|msi|pdf|epub|mp4|mkv|mp3|m4a|tar|gz|xz|bin|img|dmg|deb|torrent|zim)(?:$|[?#])")
    private val AD_HOST = Regex("(?i)(doubleclick|adservice|adsystem|popads|propeller|adnxs|taboola|outbrain|clickadu|adsterra|exoclick|trafficjunky|\\bads?\\d*\\.|/ads?/|track(er|ing)?\\.|/go\\.php|/out\\.php|/redirect)")
    private fun host(u: String) = Regex("^[a-z]+://([^/:?#]+)", RegexOption.IGNORE_CASE).find(u)?.groupValues?.get(1)?.lowercase() ?: ""
    private fun site(h: String) = h.split('.').takeLast(2).joinToString(".")

    fun rank(cs: List<Candidate>, expectedName: String? = null): List<Ranked> = cs.map { c ->
        var s = 0; val why = ArrayList<String>(); val h = host(c.href)
        if (FILE_EXT.containsMatchIn(c.href)) { s += 40; why += "ends_with_file_extension" }
        if (c.downloadAttr) { s += 15; why += "download_attribute" }
        if (h.isEmpty() || site(h) == site(c.pageHost)) { s += 15; why += "same_site" } else if (Regex("(?i)(cdn|dl|download|files|storage|mirror)").containsMatchIn(h)) { s += 8; why += "file_host" }
        if (expectedName != null && c.href.contains(expectedName.substringBeforeLast('.'), true)) { s += 20; why += "matches_file_name" }
        if (c.declaredBytes != null) { s += 5; why += "size_stated" }
        if (c.href.startsWith("magnet:", true)) { s += 30; why += "magnet_link" }
        var fake = false
        if (c.insideIframeOrAdSlot) { s -= 50; why += "inside_ad_frame"; fake = true }
        if (AD_HOST.containsMatchIn(c.href)) { s -= 40; why += "ad_or_tracker_address"; fake = true }
        if (c.imageOnly && !FILE_EXT.containsMatchIn(c.href)) { s -= 15; why += "image_button_without_file" }
        if (c.rel?.contains("sponsored", true) == true || c.rel?.contains("nofollow", true) == true && !FILE_EXT.containsMatchIn(c.href)) { s -= 20; why += "sponsored_link" }
        if (Regex("(?i)(download|تحميل|تنزيل)").containsMatchIn(c.text) && !FILE_EXT.containsMatchIn(c.href) && h.isNotEmpty() && site(h) != site(c.pageHost)) { s -= 10; why += "download_word_but_other_site"; if (s < 0) fake = true }
        if (c.href.startsWith("javascript:", true) || c.href == "#") { s -= 30; why += "script_button" }
        Ranked(c, s, why, fake) }.sortedByDescending { it.score }
}

/** N-040 — standards-based mirror finder: only what the server itself declares (RFC 6249 Link headers, Metalink in headers). No content search. */
object MirrorFinder {
    data class Mirror(val url: String, val priority: Int?, val geo: String?)
    data class Declared(val mirrors: List<Mirror>, val metalinkUrl: String?, val digests: Map<String, String>)

    /** [linkHeaders] = all values of the `Link` response header. */
    fun fromHeaders(linkHeaders: List<String>, digestHeaders: Map<String, String> = emptyMap()): Declared {
        val mirrors = ArrayList<Mirror>(); var metalink: String? = null
        for (value in linkHeaders) for (part in splitLinks(value)) {
            val url = part.substringAfter('<', "").substringBefore('>', ""); if (url.isEmpty()) continue
            val params = part.substringAfter('>').split(';').map { it.trim() }.filter { it.contains('=') }.associate { it.substringBefore('=').trim().lowercase() to it.substringAfter('=').trim().trim('"') }
            val rel = params["rel"]?.lowercase() ?: continue
            if (rel.split(' ').contains("duplicate") && url.matches(Regex("(?i)^(https?|ftp)://.+"))) mirrors += Mirror(url, params["pri"]?.toIntOrNull(), params["geo"])
            if (rel.split(' ').contains("describedby") && (params["type"]?.contains("metalink", true) == true || url.endsWith(".meta4", true) || url.endsWith(".metalink", true))) metalink = url
        }
        return Declared(mirrors.sortedBy { it.priority ?: 999_999 }.distinctBy { it.url }, metalink, com.powerfast.innovations.datacost.DuplicateGuard.announcedDigests(digestHeaders))
    }
    private fun splitLinks(v: String): List<String> { val out = ArrayList<String>(); var depth = 0; var quote = false; val sb = StringBuilder()
        for (c in v) { when { c == '"' -> quote = !quote; c == '<' && !quote -> depth++; c == '>' && !quote -> depth-- }
            if (c == ',' && depth == 0 && !quote) { out += sb.toString(); sb.setLength(0) } else sb.append(c) }
        if (sb.isNotBlank()) out += sb.toString(); return out }

    enum class Check { SAME_BY_DIGEST, SAME_BY_OVERLAP, DIFFERENT, UNPROVEN }
    /** No mirror is used without a content check: an announced digest that matches, or equal size plus equal sampled bytes. */
    fun verify(primarySize: Long?, primaryDigests: Map<String, String>, mirrorSize: Long?, mirrorDigests: Map<String, String>, primarySample: ByteArray?, mirrorSample: ByteArray?): Check {
        for ((a, h) in primaryDigests) { val m = mirrorDigests[a] ?: continue; return if (com.powerfast.innovations.common.Hashes.sameDigest(h, m)) Check.SAME_BY_DIGEST else Check.DIFFERENT }
        if (primarySize != null && mirrorSize != null && primarySize != mirrorSize) return Check.DIFFERENT
        if (primarySample != null && mirrorSample != null && primarySample.isNotEmpty()) return if (primarySize != null && mirrorSize != null && primarySample.contentEquals(mirrorSample)) Check.SAME_BY_OVERLAP else if (!primarySample.contentEquals(mirrorSample)) Check.DIFFERENT else Check.UNPROVEN
        return Check.UNPROVEN
    }
    fun usable(c: Check) = c == Check.SAME_BY_DIGEST || c == Check.SAME_BY_OVERLAP
}

/** N-039 — learned filing and naming that keeps Arabic names. */
class FilingLearner {
    private val moves = HashMap<String, HashMap<String, Int>>() // feature -> folder -> count
    private var total = 0
    private fun features(name: String, host: String?, mime: String?): List<String> = listOfNotNull("ext:" + name.substringAfterLast('.', "").lowercase(), host?.let { "host:" + it.lowercase() }, mime?.let { "mime:" + it.substringBefore('/').lowercase() })
    fun onUserMove(name: String, host: String?, mime: String?, folder: String) { total++; for (f in features(name, host, mime)) moves.getOrPut(f) { HashMap() }.merge(folder, 1) { a, b -> a + b } }
    data class Suggestion(val folder: String, val confidence: Double)
    /** Suggests a folder once a feature has been filed the same way at least [minVotes] times. Host evidence outweighs the extension. */
    fun suggestFolder(name: String, host: String?, mime: String?, minVotes: Int = 3): Suggestion? {
        val score = HashMap<String, Double>(); var weightSum = 0.0
        for (f in features(name, host, mime)) { val m = moves[f] ?: continue; val n = m.values.sum(); val w = if (f.startsWith("host:")) 2.0 else 1.0
            for ((folder, c) in m) if (c >= minVotes) score.merge(folder, w * c / n) { a, b -> a + b }; weightSum += w }
        val best = score.maxByOrNull { it.value } ?: return null
        return Suggestion(best.key, best.value / weightSum)
    }

    companion object {
        private val RANDOM = Regex("(?i)^([0-9a-f]{16,}|[A-Za-z0-9_-]{20,}|download|file|index|get|attachment|videoplayback|\\d{6,})$")
        fun looksRandom(baseName: String): Boolean = RANDOM.matches(baseName) && !baseName.contains(' ')
        /**
         * A better name from a document title or audio tags when the current one is a random string. Arabic letters are
         * kept exactly as given (no transliteration, no normalisation); only path separators, control and bidi-control
         * characters are removed.
         */
        fun suggestName(current: String, title: String?, artist: String? = null): String? {
            val ext = current.substringAfterLast('.', ""); val base = if (ext.isEmpty()) current else current.dropLast(ext.length + 1)
            if (!looksRandom(base) || title.isNullOrBlank()) return null
            val t = (if (artist.isNullOrBlank()) title else "$artist - $title").filterNot { it < ' ' || it in "/\\:*?\"<>|" || it in '‪'..'‮' || it in '⁦'..'⁩' }.trim().trimEnd('.')
            if (t.isEmpty()) return null
            val cut = if (t.toByteArray(Charsets.UTF_8).size > 180) t.take(80).trim() else t
            return if (ext.isEmpty()) cut else "$cut.$ext"
        }
    }
}

/** N-035 — natural-language rules in Arabic and English: a limited grammar parser. The result is always shown as an editable structured rule before it is enabled. */
object RuleParser {
    data class Rule(val action: String /* download | block | ask | pause */, val types: Set<String> = emptySet(), val minBytes: Long? = null, val maxBytes: Long? = null, val network: String? = null /* wifi | mobile | unmetered */,
        val window: String? = null, val host: String? = null, val only: Boolean = false, val enabled: Boolean = false)

    private val TYPES = listOf("video" to Regex("(?i)\\b(videos?|movies?|films?)\\b|فيديو|الفيديوهات|فيديوهات|مقاطع|أفلام|افلام"), "audio" to Regex("(?i)\\b(audio|music|songs?|podcasts?)\\b|صوتيات|صوت|أغاني|اغاني|موسيقى"),
        "image" to Regex("(?i)\\b(images?|pictures?|photos?)\\b|صور"), "document" to Regex("(?i)\\b(documents?|pdfs?|books?)\\b|مستندات|وثائق|كتب|ملفات pdf"),
        "archive" to Regex("(?i)\\b(archives?|zips?|rars?)\\b|أرشيف|ارشيف|مضغوط"), "app" to Regex("(?i)\\b(apps?|apks?|applications?|programs?)\\b|تطبيقات|برامج"), "torrent" to Regex("(?i)\\btorrents?\\b|تورنت"))
    private val SIZE = Regex("(?i)(\\d+(?:[.,]\\d+)?)\\s*(gb|g|جيجابايت|جيجا|قيقا|mb|m|ميجابايت|ميجا|ميغا|kb|k|كيلوبايت|كيلو)")
    private val LARGER = Regex("(?i)(larger|bigger|greater|more|over|above|exceed\\w*)\\s*(than)?|أكبر من|اكبر من|أكثر من|اكثر من|تزيد عن|يزيد عن|فوق")
    private val SMALLER = Regex("(?i)(smaller|less|under|below)\\s*(than)?|أصغر من|اصغر من|أقل من|اقل من|تحت|دون")
    private val WINDOW = listOf("night" to Regex("(?i)night( bundle| window| time)?|at night|باقة الليل|الباقة الليلية|في الليل|ليلاً|ليلا|الليل"), "free-hours" to Regex("(?i)free hours|الساعات المجانية"), "charging" to Regex("(?i)(while |when )?charging|أثناء الشحن|اثناء الشحن|عند الشحن"))
    private val NET = listOf("wifi" to Regex("(?i)wi-?fi|واي ?فاي|الواي فاي|وايفاي"), "mobile" to Regex("(?i)mobile data|cellular|on mobile|بيانات الجوال|بيانات الهاتف|الباقة|الجوال|شريحة"), "unmetered" to Regex("(?i)unmetered|غير محدود"))
    private val BLOCK = Regex("(?i)\\b(never|don'?t|do not|block|no)\\b|لا تنزل|لا تنزّل|لا تحمل|لا تحمّل|امنع|ممنوع|بدون")
    private val ASK = Regex("(?i)\\bask( me)?\\b|اسألني|إسألني|اسالني")
    private val PAUSE = Regex("(?i)\\bpause\\b|أوقف|اوقف|توقف")
    private val ONLY = Regex("(?i)\\bonly\\b|فقط|إلا|الا")
    private val HOST = Regex("(?i)(?:from|من)\\s+((?:[a-z0-9-]+\\.)+[a-z]{2,})")

    /** Returns null when the sentence has no recognisable condition (the app then asks the user to use the rule editor). */
    fun parse(sentence: String): Rule? {
        val s = ArabicText.digits(sentence).trim(); if (s.isEmpty()) return null
        val types = TYPES.filter { it.second.containsMatchIn(s) }.map { it.first }.toSet()
        var min: Long? = null; var max: Long? = null
        for (m in SIZE.findAll(s)) { val before = s.substring(maxOf(0, m.range.first - 24), m.range.first)
            val u = m.groupValues[2].lowercase(); val mult = when { u.startsWith("g") || u.startsWith("ج") || u.startsWith("ق") -> 1_000_000_000L; u.startsWith("k") || u.startsWith("ك") -> 1_000L; else -> 1_000_000L }
            val v = Math.round(m.groupValues[1].replace(',', '.').toDouble() * mult)
            if (SMALLER.containsMatchIn(before)) max = v else if (LARGER.containsMatchIn(before)) min = v else min = v }
        val window = WINDOW.firstOrNull { it.second.containsMatchIn(s) }?.first
        val net = NET.firstOrNull { it.second.containsMatchIn(s) && !(it.first == "mobile" && window == "night" && !Regex("(?i)mobile|cellular|الجوال|الهاتف|شريحة").containsMatchIn(s)) }?.first
        val host = HOST.find(s)?.groupValues?.get(1)?.lowercase()
        val only = ONLY.containsMatchIn(s)
        if (types.isEmpty() && min == null && max == null && window == null && net == null && host == null) return null
        // "do not … except/only on X" is a positive rule limited to X; a plain negative is a block.
        val action = when { ASK.containsMatchIn(s) -> "ask"; PAUSE.containsMatchIn(s) -> "pause"; BLOCK.containsMatchIn(s) && !only -> "block"; else -> "download" }
        return Rule(action, types, min, max, net, window, host, only || (action == "download" && BLOCK.containsMatchIn(s)), enabled = false)
    }

    /** Structured, editable text of a rule (what the user confirms). */
    fun describe(r: Rule): String = buildString { append(r.action); if (r.types.isNotEmpty()) append(" type=").append(r.types.sorted().joinToString("|")); r.minBytes?.let { append(" size>").append(it) }; r.maxBytes?.let { append(" size<").append(it) }
        r.host?.let { append(" host=").append(it) }; r.network?.let { append(" network=").append(it) }; r.window?.let { append(" window=").append(it) }; if (r.only) append(" only") }

    data class Item(val type: String?, val bytes: Long?, val host: String?, val network: String?, val window: String?)
    enum class Effect { ALLOW, DEFER, BLOCK, ASK, PAUSE, NOT_APPLICABLE }
    /** Applies one rule to an item in the current conditions. An "only" rule defers matching items until its network/window holds. */
    fun evaluate(r: Rule, i: Item): Effect {
        val subject = (r.types.isEmpty() || i.type in r.types) && (r.minBytes == null || (i.bytes != null && i.bytes > r.minBytes)) && (r.maxBytes == null || (i.bytes != null && i.bytes < r.maxBytes)) && (r.host == null || i.host?.endsWith(r.host) == true)
        if (!subject) return Effect.NOT_APPLICABLE
        val conditions = (r.network == null || r.network == i.network || (r.network == "unmetered" && i.network == "wifi")) && (r.window == null || r.window == i.window)
        return when (r.action) { "block" -> if (conditions) Effect.BLOCK else Effect.NOT_APPLICABLE; "ask" -> if (conditions) Effect.ASK else Effect.NOT_APPLICABLE; "pause" -> if (conditions) Effect.PAUSE else Effect.NOT_APPLICABLE
            else -> if (conditions) Effect.ALLOW else if (r.only) Effect.DEFER else Effect.NOT_APPLICABLE }
    }
}

/** N-098 — rule simulator with history replay: megabytes saved (kept off the costly network), delayed and blocked. */
object RuleSimulator {
    data class Past(val atMs: Long, val item: RuleParser.Item, val costMicroPerMb: Long)
    data class Result(val examined: Int, val delayed: Int, val blocked: Int, val asked: Int, val bytesDelayed: Long, val bytesBlocked: Long, val microSaved: Long, val millis: Long)
    /** [cheapMicroPerMb] is the price the deferred bytes would have cost in the rule's window/network. */
    fun replay(rule: RuleParser.Rule, history: List<Past>, sinceMs: Long, cheapMicroPerMb: Long = 0): Result {
        val t0 = System.nanoTime(); var d = 0; var b = 0; var a = 0; var bd = 0L; var bb = 0L; var saved = 0L; var n = 0
        for (p in history) { if (p.atMs < sinceMs) continue; n++; val bytes = p.item.bytes ?: 0
            when (RuleParser.evaluate(rule, p.item)) { RuleParser.Effect.DEFER -> { d++; bd += bytes; saved += com.powerfast.innovations.datacost.costMicro(bytes, (p.costMicroPerMb - cheapMicroPerMb).coerceAtLeast(0)) }
                RuleParser.Effect.BLOCK -> { b++; bb += bytes; saved += com.powerfast.innovations.datacost.costMicro(bytes, p.costMicroPerMb) }; RuleParser.Effect.ASK -> a++; else -> Unit } }
        return Result(n, d, b, a, bd, bb, saved, (System.nanoTime() - t0) / 1_000_000)
    }
}
