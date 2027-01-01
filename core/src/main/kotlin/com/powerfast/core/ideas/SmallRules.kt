package com.powerfast.core.ideas

import com.powerfast.core.util.Json
import java.security.MessageDigest

/** Idea 9: how often files like this one were really opened. Counts only what was opened from this app. */
class Regret {
    data class Entry(val id: Long, val host: String, val kind: String, val size: Long, val at: Long, val opened: Boolean)
    data class Answer(val opened: Int, val of: Int, val sameSite: Boolean)

    private val entries = LinkedHashMap<Long, Entry>()
    val all: List<Entry> @Synchronized get() = entries.values.toList()

    @Synchronized
    fun finished(id: Long, host: String, kind: String, size: Long, at: Long) {
        if (id in entries) return
        entries[id] = Entry(id, host.lowercase().removePrefix("www."), kind, size, at, false)
        while (entries.size > MAX) entries.remove(entries.keys.first())
    }

    @Synchronized fun opened(id: Long): Boolean { val e = entries[id] ?: return false; if (e.opened) return false; entries[id] = e.copy(opened = true); return true }
    @Synchronized fun clear() = entries.clear()

    /**
     * The last files like this one: same kind and site, else same kind and about the same size. Files of the last day
     * do not count yet, there was no time to open them. Null while there are too few to say anything.
     */
    @Synchronized
    fun about(host: String, kind: String, size: Long, now: Long): Answer? {
        val h = host.lowercase().removePrefix("www.")
        val old = entries.values.filter { it.kind == kind && (it.opened || now - it.at > DAY) }.sortedByDescending { it.at }
        val site = old.filter { it.host == h }.take(LAST)
        if (site.size >= ENOUGH) return Answer(site.count { it.opened }, site.size, true)
        val like = old.filter { size <= 0 || it.size <= 0 || (it.size < size * 4 && size < it.size * 4) }.take(LAST)
        return if (like.size >= ENOUGH) Answer(like.count { it.opened }, like.size, false) else null
    }

    fun toJson(): String = Json.stringify(all.map { listOf(it.id, it.host, it.kind, it.size, it.at, if (it.opened) 1 else 0) })

    @Synchronized
    fun load(text: String?) {
        entries.clear()
        val rows = runCatching { Json.parse(text ?: "[]") as? List<*> }.getOrNull() ?: return
        for (r in rows.filterIsInstance<List<*>>()) {
            fun n(i: Int): Long = (r.getOrNull(i) as? Number)?.toLong() ?: 0
            entries[n(0)] = Entry(n(0), r.getOrNull(1).toString(), r.getOrNull(2).toString(), n(3), n(4), n(5) == 1L)
        }
    }

    companion object {
        const val LAST = 9
        const val ENOUGH = 4
        private const val MAX = 1_000
        private const val DAY = 86_400_000L

        fun kindOf(name: String, mime: String?): String = when {
            mime?.startsWith("video/") == true -> "video"
            mime?.startsWith("audio/") == true -> "audio"
            mime?.startsWith("image/") == true -> "image"
            else -> when (name.substringAfterLast('.', "").lowercase()) {
                "mp4", "mkv", "webm", "avi", "mov", "ts", "m4v" -> "video"
                "mp3", "m4a", "flac", "ogg", "opus", "wav", "aac" -> "audio"
                "jpg", "jpeg", "png", "gif", "webp", "avif" -> "image"
                "pdf", "epub", "doc", "docx", "ppt", "pptx", "xls", "xlsx", "txt" -> "document"
                "apk", "apks", "xapk" -> "app"
                "zip", "rar", "7z", "tar", "gz", "xz" -> "archive"
                else -> "other"
            }
        }
    }
}

/** Idea 16: a small coloured emblem that belongs to exactly one content. The same file looks the same on every phone. */
class Face private constructor(val hue: Int, val hue2: Int, private val bits: Int, val shape: Int) {
    /** A 6 by 6 picture, the same on the left and on the right. 0 = empty, 1 = first colour, 2 = second colour. */
    fun cell(x: Int, y: Int): Int {
        val k = y * 3 + minOf(x, 5 - x)
        return if (bits ushr k and 1 == 0) 0 else if (((bits ushr 18) xor (k * 5)) and 3 == 0) 2 else 1
    }

    /** Four letters to read out on the phone. Letters that sound or look alike are not used. */
    lateinit var word: String
        private set

    companion object {
        const val SIZE = 6
        fun of(sha256Hex: String): Face? {
            val hex = sha256Hex.substringAfter(':').lowercase()
            if (!Regex("[0-9a-f]{64}").matches(hex)) return null
            // Hashed again, so that files whose hash was chosen to look alike in the first digits still differ.
            val b = MessageDigest.getInstance("SHA-256").digest(("face:$hex").toByteArray()).map { it.toInt() and 255 }
            val hue = (b[0] * 256 + b[1]) % 360
            val bits = (b[2] or (b[3] shl 8) or (b[4] shl 16)) or (if (b[2] or b[3] == 0) 0x15 else 0)
            return Face(hue, (hue + 120 + b[5] % 120) % 360, bits, b[6] % 3).also { f -> f.word = (7..12).map { "ACEFHKLMPRTWXY347"[b[it] % 17] }.joinToString("").chunked(3).joinToString("-") }
        }
    }
}

/** Idea 15: which places of the poster have colour. The picture is a grid that fills in reading order of the file. */
object Develop {
    class Span(val from: Long, val done: Long)

    /** For each of [cells] places, how much of it has arrived: 0 to 1. */
    fun cells(spans: List<Span>, total: Long, cells: Int): FloatArray {
        val out = FloatArray(cells)
        if (total <= 0) return out
        val each = total.toDouble() / cells
        for (s in spans) {
            val a = s.from.coerceIn(0, total).toDouble(); val b = (s.from + s.done).coerceIn(0, total).toDouble()
            if (b <= a) continue
            for (i in (a / each).toInt()..minOf(cells - 1, (b / each).toInt())) {
                val part = (minOf(b, (i + 1) * each) - maxOf(a, i * each)) / each
                if (part > 0) out[i] = minOf(1f, out[i] + part.toFloat())
            }
        }
        // Rounding must not leave a finished picture grey.
        for (i in out.indices) if (out[i] > 0.9999f) out[i] = 1f
        return out
    }
}

/** Idea 14: progress as a feeling. Long beats are fives, short beats are ones: 7 of 10 is one long and two short. */
object Pulse {
    /** Times for a vibrator: wait, on, wait, on… */
    fun pattern(fraction: Double): LongArray {
        val n = (fraction.coerceIn(0.0, 1.0) * 10 + 1e-9).toInt()
        if (n == 0) return longArrayOf(0, 20, 60, 20)
        if (n == 10) return longArrayOf(0, 700)
        return buildList {
            var wait = 0L
            repeat(n / 5) { add(wait); add(350L); wait = 200 }
            repeat(n % 5) { add(wait); add(80L); wait = 170 }
        }.toLongArray()
    }

    fun tenth(done: Long, total: Long): Int = if (total <= 0) 0 else (done.coerceIn(0, total) * 10 / total).toInt()

    /** Two clear shakes within a second and a half; walking and putting the phone down do not count. */
    class Shake(private val strong: Float = 14f) {
        private val hits = ArrayDeque<Long>()
        private var quiet = true
        private var last = -10_000L

        /** [g] is the force in m/s² without gravity. */
        fun add(g: Float, atMs: Long): Boolean {
            if (g < strong / 2) quiet = true
            if (g < strong || !quiet) return false
            quiet = false
            hits += atMs
            while (hits.isNotEmpty() && atMs - hits.first() > 1_500) hits.removeFirst()
            if (hits.size < 4 || atMs - last < 4_000) return false
            hits.clear(); last = atMs
            return true
        }
    }
}

/** Idea 11: what an operator's answer says about the rest of the internet package. */
object BalanceText {
    data class Balance(val bytes: Long?, val money: String?, val until: String?)

    private val UNIT = Regex("(\\d[\\d,.]*)\\s*(TB|GB|MB|KB|G|M|تيرا(?:بايت)?|جيجا(?:بايت)?|غيغا(?:بايت)?|جيغا(?:بايت)?|ميجا(?:بايت)?|ميغا(?:بايت)?|كيلو(?:بايت)?|ج\\.?ب|م\\.?ب|قيقا|قيقابايت|ميقا|ميقابايت)(?![A-Za-z])", RegexOption.IGNORE_CASE)
    private val REST = Regex("remain|left|available|balance|متبقي|المتبقي|متبقى|باقي|الباقي|رصيد|متاح", RegexOption.IGNORE_CASE)
    private val MONEY = Regex("(\\d[\\d,.]*)\\s*(YER|SAR|AED|EGP|USD|\\$|ريال|ر\\.ي|ر\\.س|جنيه|درهم|دينار|ليرة)", RegexOption.IGNORE_CASE)
    private val DATE = Regex("\\b(\\d{4}[-/.]\\d{1,2}[-/.]\\d{1,2}|\\d{1,2}[-/.]\\d{1,2}[-/.]\\d{2,4})\\b")

    fun parse(text: String): Balance? {
        val t = com.powerfast.core.r1ab.Numerals.toLatin(text).replace('٫', '.').replace('٬', ',').replace(Regex("[\u200e\u200f\u202a-\u202e]"), "")
        val sizes = UNIT.findAll(t).mapNotNull { m -> number(m.groupValues[1])?.let { m.range.first to (it * unit(m.groupValues[2])).toLong() } }.toList()
        // With several amounts ("used 3 GB of 10 GB, 7 GB left") the one next to "left" counts, else the last.
        val words = REST.findAll(t).toList()
        val bytes = if (sizes.size <= 1) sizes.firstOrNull()?.second else sizes.minByOrNull { (at, _) -> words.minOfOrNull { w -> val gap = if (at >= w.range.last) at - w.range.last else w.range.first - at; if (gap < 0) 0 else gap } ?: -at }?.second
        val money = MONEY.find(t)?.value?.trim()
        if (bytes == null && money == null) return null
        return Balance(bytes, money, DATE.find(t)?.value)
    }

    private fun number(s: String): Double? {
        val c = s.trimEnd('.', ',')
        // "1,024" is a thousand, "1,5" is one and a half.
        return if (Regex("\\d{1,3}(,\\d{3})+(\\.\\d+)?").matches(c)) c.replace(",", "").toDoubleOrNull() else c.replace(',', '.').toDoubleOrNull()
    }

    private fun unit(u: String): Double {
        val x = u.lowercase()
        return when {
            x.startsWith("t") || x.startsWith("تير") -> 1L shl 40
            x.startsWith("g") || x[0] == 'ج' || x[0] == 'غ' || x.startsWith("قي") -> 1L shl 30
            x.startsWith("k") || x[0] == 'ك' -> 1L shl 10
            else -> 1L shl 20
        }.toDouble()
    }

    /** `*123#`, `*123*4#`: short codes only, never a phone number and never a code that changes call forwarding or locks. */
    fun codeOk(code: String): Boolean {
        val c = code.trim()
        return Regex("[*#]{1,2}\\d{1,4}(\\*\\d{1,6}){0,4}#").matches(c) && !Regex("^(\\*\\*|##|\\*#|\\*(21|61|62|67|002|004|03|04|33|330|331|332|35|351|43)([*#]))").containsMatchIn(c)
    }

    /** What a list of downloads needs against what is left. */
    fun enough(balance: Long, needed: Long): Boolean = needed * 103 / 100 <= balance
}

/** Idea 12: for ten minutes the downloads make room. The time is counted here; the page only asks. */
class FamilyBrake(private val now: () -> Long, val minutes: Int = 10, private val perHour: Int = 6, private val onChange: () -> Unit = {}) {
    private val asked = ArrayDeque<Long>()
    @Volatile var until = 0L
        private set

    enum class Answer { STARTED, LONGER, TOO_OFTEN }

    /** Anyone at home may press; a child who never stops pressing may not hold the brake the whole evening. */
    @Synchronized
    fun press(): Answer {
        val t = now()
        while (asked.isNotEmpty() && t - asked.first() > 3_600_000) asked.removeFirst()
        if (asked.size >= perHour) return Answer.TOO_OFTEN
        // Pressing twice in a row is one wish.
        if (active && asked.isNotEmpty() && t - asked.last() < 20_000) return Answer.LONGER
        asked += t
        val was = active
        until = t + minutes * 60_000L
        onChange()
        return if (was) Answer.LONGER else Answer.STARTED
    }

    @Synchronized fun release() { until = 0; onChange() }
    val active: Boolean get() = now() < until
    val leftSeconds: Long get() = ((until - now()) / 1000).coerceAtLeast(0)
    /** The limit while the brake is on; a stricter limit of the owner stays. 0 = no limit. */
    fun limit(configured: Long): Long = if (!active) configured else if (configured in 1 until SLOW) configured else SLOW

    companion object { const val SLOW = 32L * 1024 }
}

/** Idea 10: links in tomorrow's appointments. */
object CalendarLinks {
    data class Event(val id: Long, val title: String, val text: String, val startMs: Long)
    data class Find(val event: Event, val url: String)

    private val URL = Regex("https?://[^\\s<>\"'()\\[\\]{}«»،؛]+", RegexOption.IGNORE_CASE)
    private val MEETING = Regex("(^|\\.)(zoom\\.us|meet\\.google\\.com|teams\\.microsoft\\.com|teams\\.live\\.com|webex\\.com|meet\\.jit\\.si|calendar\\.google\\.com|calendly\\.com|maps\\.google\\.com|maps\\.app\\.goo\\.gl|aka\\.ms)$")
    private val FILE = Regex("\\.(pdf|docx?|pptx?|xlsx?|epub|zip|rar|7z|mp4|mkv|webm|mov|m4v|mp3|m4a|ogg|wav|txt|csv|odt|odp|jpg|jpeg|png)$", RegexOption.IGNORE_CASE)

    /** Everything that can be a file. Meeting rooms and maps are left out; [sure] ones end like a file. */
    fun find(events: List<Event>): List<Find> = events.sortedBy { it.startMs }.flatMap { e ->
        URL.findAll(e.title + "\n" + e.text.replace("&amp;", "&").replace(Regex("<[^>]*>"), " ")).map { it.value.trimEnd('.', ',', ';', ':', '!', '?', '"', '\'') }
            .filter { u -> val h = runCatching { java.net.URI(u).host }.getOrNull()?.lowercase(); h != null && !MEETING.containsMatchIn(h) }.distinct().map { Find(e, it) }.toList()
    }.distinctBy { it.url }

    fun sure(url: String): Boolean = FILE.containsMatchIn(url.substringBefore('#').substringBefore('?'))

    /** The whole of tomorrow in the phone's own time. */
    fun tomorrow(now: java.time.ZonedDateTime): LongRange {
        val d = now.toLocalDate().plusDays(1)
        return d.atStartOfDay(now.zone).toInstant().toEpochMilli() until d.plusDays(1).atStartOfDay(now.zone).toInstant().toEpochMilli()
    }
}

/** Idea 17: a link printed on paper or shown on a screen, read by the camera. */
object PrintedLink {
    private val TLD = "com|org|net|edu|gov|io|co|me|info|app|dev|tv|ly|be|gl|gg|ai|cc|to|us|uk|de|fr|ye|sa|ae|eg|iq|jo|kw|qa|bh|om|lb|sy|ps|ma|dz|tn|sd|tr|in|eu|ru|cn|jp|ca|au|nl|it|es|ch|se|no|link|site|online|xyz|page|pub|news|live|cloud|store|shop"
    private val HOSTLIKE = Regex("^(?:https?://)?(?:[a-z0-9](?:[a-z0-9-]*[a-z0-9])?\\.)+(?:$TLD)(?::\\d{2,5})?(?:[/?#]\\S*)?$", RegexOption.IGNORE_CASE)

    /** Best guess first. Characters that are read wrongly most often give further guesses; the caller asks the sites. */
    fun candidates(ocr: String): List<String> {
        val lines = ocr.lines().map { it.trim() }
        val first = LinkedHashSet<String>()
        for ((i, l) in lines.withIndex()) {
            // "https: // site" and "www . site"
            val tight = l.replace(Regex("(?i)h\\s*t\\s*t\\s*p\\s*(s?)\\s*[:;]\\s*/\\s*/\\s*"), "http$1://").replace(Regex("(?i)www\\s*[.,]\\s*"), "www.")
            for (w in tight.split(Regex("\\s+"))) {
                val c = clean(w)
                if (!HOSTLIKE.matches(c)) continue
                // An address broken at the end of a line goes on in the next one; the whole is tried before the half.
                val ends = l.endsWith(w) && Regex("[-/_=&?%.]$|/[\\w.-]{12,}$").containsMatchIn(w)
                val next = lines.getOrNull(i + 1)?.split(Regex("\\s+"))?.firstOrNull()?.takeIf { ends && it.length > 1 && Regex("[\\w./?=&%#~+-]+").matches(it) }
                if (next != null) first += full(clean(w.trimEnd() + next))
                first += full(c)
            }
        }
        val out = LinkedHashSet(first)
        for (u in first) {
            val at = u.indexOf('/', 8).takeIf { it > 0 } ?: continue
            val path = u.substring(at)
            for ((a, b) in SWAPS) for (k in path.indices) if (out.size < MAX && path.startsWith(a, k)) out += u.substring(0, at) + path.substring(0, k) + b + path.substring(k + a.length)
        }
        return out.take(MAX)
    }

    private fun clean(w: String) = w.trim('"', '\'', '(', ')', '[', ']', '<', '>', '«', '»', '“', '”', '،', ',', ';', '|', '.', ':', '!').replace("\\", "/")
    private fun full(u: String) = if (u.startsWith("http", true)) u.replace(Regex("^https?", RegexOption.IGNORE_CASE)) { it.value.lowercase() } else "https://$u"

    private val SWAPS = listOf("O" to "0", "0" to "O", "l" to "1", "1" to "l", "I" to "l", "l" to "I", "rn" to "m", "S" to "5", "5" to "S", "B" to "8", "Z" to "2")
    private const val MAX = 24
}

/** Idea 18: what a sticker says. A link on a sticker carries the fingerprint of the file, so nobody can swap the file. */
sealed interface Sticker {
    data object StartQueue : Sticker
    data object PauseAll : Sticker
    data class Link(val url: String, val name: String?, val size: Long?, val sha256: String?) : Sticker

    fun toText(): String = when (this) {
        StartQueue -> "$MAGIC\nstart"
        PauseAll -> "$MAGIC\npause"
        is Link -> listOfNotNull(MAGIC, "link", url, name?.let { "n=" + it.take(60) }, size?.let { "s=$it" }, sha256?.let { "h=$it" }).joinToString("\n")
    }

    companion object {
        const val MIME = "application/vnd.powerfast.sticker"
        private const val MAGIC = "PF1"

        fun parse(text: String): Sticker? {
            val l = text.lines()
            if (l.firstOrNull() != MAGIC) return null
            return when (l.getOrNull(1)) {
                "start" -> StartQueue
                "pause" -> PauseAll
                "link" -> {
                    val url = l.getOrNull(2)?.takeIf { u -> runCatching { java.net.URI(u) }.getOrNull()?.let { it.scheme?.lowercase() in setOf("http", "https") && it.host != null && it.userInfo == null } == true } ?: return null
                    fun v(k: String) = l.drop(3).firstOrNull { it.startsWith("$k=") }?.substring(2)
                    val hash = v("h")
                    if (hash != null && !Regex("[0-9a-f]{64}").matches(hash)) return null
                    Link(url, v("n")?.let { com.powerfast.core.util.FileNames.sanitize(it) }, v("s")?.toLongOrNull()?.takeIf { it > 0 }, hash)
                }
                else -> null
            }
        }
    }
}
