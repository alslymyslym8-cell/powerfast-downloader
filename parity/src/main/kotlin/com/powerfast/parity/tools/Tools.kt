package com.powerfast.parity.tools

import java.io.InputStream
import java.security.MessageDigest
import java.security.SecureRandom

/** Stand-alone checksum checker for several files (B-0503, FDM-0155): MD5, SHA-1, SHA-256, SHA-512 in one pass. */
object ChecksumTool {
    enum class Algo(val jca: String, val hexLength: Int) { MD5("MD5", 32), SHA1("SHA-1", 40), SHA256("SHA-256", 64), SHA512("SHA-512", 128) }
    enum class Verdict { MATCH, MISMATCH, NO_EXPECTED, UNKNOWN_FORMAT }
    data class Result(val name: String, val bytes: Long, val hashes: Map<Algo, String>, val expected: String?, val verdict: Verdict, val matchedAlgo: Algo?)

    /** Reads the stream once and feeds every wanted digest. [onProgress] gets the bytes read so far; return false to cancel. */
    fun hash(input: InputStream, algos: Set<Algo> = Algo.entries.toSet(), onProgress: (Long) -> Boolean = { true }): Pair<Long, Map<Algo, String>>? {
        val digests = algos.associateWith { MessageDigest.getInstance(it.jca) }
        val buf = ByteArray(256 * 1024); var total = 0L
        while (true) {
            val n = input.read(buf); if (n < 0) break
            for (d in digests.values) d.update(buf, 0, n)
            total += n
            if (!onProgress(total)) return null
        }
        return total to digests.mapValues { hex(it.value.digest()) }
    }

    fun hex(b: ByteArray): String { val sb = StringBuilder(b.size * 2); for (x in b) { sb.append("0123456789abcdef"[(x.toInt() shr 4) and 15]); sb.append("0123456789abcdef"[x.toInt() and 15]) }; return sb.toString() }

    /** Accepts "abc…", "sha256:abc…", "SHA256=abc…" and hashes written with spaces. */
    fun normalizeExpected(raw: String?): String? {
        val s = raw?.trim()?.substringAfterLast(':')?.substringAfterLast('=')?.filter { !it.isWhitespace() }?.lowercase() ?: return null
        return s.ifEmpty { null }
    }

    fun algoForLength(hexLength: Int): Algo? = Algo.entries.firstOrNull { it.hexLength == hexLength }

    fun verdict(hashes: Map<Algo, String>, expectedRaw: String?): Pair<Verdict, Algo?> {
        val e = normalizeExpected(expectedRaw) ?: return Verdict.NO_EXPECTED to null
        if (!e.all { it in "0123456789abcdef" }) return Verdict.UNKNOWN_FORMAT to null
        val algo = algoForLength(e.length) ?: return Verdict.UNKNOWN_FORMAT to null
        val actual = hashes[algo] ?: return Verdict.UNKNOWN_FORMAT to algo
        // Constant-time comparison is not needed for a public file hash; MessageDigest.isEqual is used anyway.
        return (if (MessageDigest.isEqual(actual.toByteArray(), e.toByteArray())) Verdict.MATCH else Verdict.MISMATCH) to algo
    }

    fun check(name: String, input: InputStream, expected: String?, onProgress: (Long) -> Boolean = { true }): Result? {
        val (bytes, hashes) = hash(input, onProgress = onProgress) ?: return null
        val (v, a) = verdict(hashes, expected)
        return Result(name, bytes, hashes, normalizeExpected(expected), v, a)
    }

    /**
     * Reads a checksum list file ("<hash>  <file name>" or "<hash> *<file name>", also "SHA256 (name) = hash")
     * and returns file name -> hash, so several picked files get their expected value at once.
     */
    fun parseSumFile(text: String): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        val bsd = Regex("""^(?:MD5|SHA1|SHA256|SHA512)\s*\((.+)\)\s*=\s*([0-9a-fA-F]{32,128})$""")
        val gnu = Regex("""^([0-9a-fA-F]{32,128})\s+\*?(.+)$""")
        for (line in text.lines()) {
            val l = line.trim(); if (l.isEmpty() || l.startsWith("#")) continue
            bsd.find(l)?.let { out[it.groupValues[1].substringAfterLast('/')] = it.groupValues[2].lowercase() }
                ?: gnu.find(l)?.let { out[it.groupValues[2].trim().substringAfterLast('/')] = it.groupValues[1].lowercase() }
        }
        return out
    }

    fun report(results: List<Result>): String = results.joinToString("\n") { r ->
        "${r.name}\t${r.bytes}\t${r.verdict}\t" + r.hashes.entries.joinToString("\t") { "${it.key.name.lowercase()}:${it.value}" }
    }
}

/** Password generator (C-0378). Uses SecureRandom; every chosen character class appears at least once. */
object PasswordGenerator {
    data class Options(val length: Int = 20, val lower: Boolean = true, val upper: Boolean = true, val digits: Boolean = true, val symbols: Boolean = true, val avoidAmbiguous: Boolean = true)

    private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#$%^&*()-_=+[]{};:,.?"
    private const val AMBIGUOUS = "Il1O0o"

    fun classes(o: Options): List<String> = listOfNotNull(LOWER.takeIf { o.lower }, UPPER.takeIf { o.upper }, DIGITS.takeIf { o.digits }, SYMBOLS.takeIf { o.symbols })
        .map { s -> if (o.avoidAmbiguous) s.filter { it !in AMBIGUOUS } else s }.ifEmpty { listOf(LOWER) }

    fun generate(o: Options = Options(), random: java.util.Random = SecureRandom()): String {
        val cls = classes(o)
        val length = o.length.coerceIn(maxOf(4, cls.size), 128)
        val all = cls.joinToString("")
        val chars = CharArray(length) { i -> if (i < cls.size) cls[i][random.nextInt(cls[i].length)] else all[random.nextInt(all.length)] }
        for (i in chars.indices.reversed()) { val j = random.nextInt(i + 1); val t = chars[i]; chars[i] = chars[j]; chars[j] = t }
        return String(chars)
    }

    /** Bits of entropy of a password made with these options. */
    fun entropyBits(o: Options): Double = o.length.coerceIn(4, 128) * (Math.log(classes(o).sumOf { it.length }.toDouble()) / Math.log(2.0))
}

/** Validation of traffic settings (FDM-0183): returns stable problem codes for the settings form. */
object TrafficValidation {
    enum class Problem { NOT_A_NUMBER, NEGATIVE, TOO_SMALL, TOO_LARGE, LOW_ABOVE_HIGH }
    const val MIN_LIMIT_KB = 8L
    const val MAX_LIMIT_KB = 10L * 1024 * 1024

    /** Empty text = no limit (null problem and null value). */
    fun parseLimitKb(text: String): Pair<Long?, Problem?> {
        val s = text.trim(); if (s.isEmpty() || s == "0") return null to null
        val v = s.toLongOrNull() ?: return null to (if (s.startsWith("-") && s.drop(1).all { it.isDigit() }) Problem.NEGATIVE else Problem.NOT_A_NUMBER)
        return when { v < 0 -> null to Problem.NEGATIVE; v < MIN_LIMIT_KB -> null to Problem.TOO_SMALL; v > MAX_LIMIT_KB -> null to Problem.TOO_LARGE; else -> v to null }
    }

    /** Speed presets (C-0342): low / medium / high must be ordered. */
    fun checkPresets(lowKb: Long?, mediumKb: Long?, highKb: Long?): Problem? {
        val l = listOfNotNull(lowKb, mediumKb, highKb)
        return if (l.zipWithNext().any { it.first > it.second }) Problem.LOW_ABOVE_HIGH else null
    }
}

/** Speed mode presets and the limiter on/off switch (C-0342, C-0344, FDM-0238 "snail mode"). */
data class SpeedModes(val lowKb: Long = 64, val mediumKb: Long = 512, val highKb: Long? = null, val mode: Mode = Mode.HIGH, val limiterOn: Boolean = true, val customKb: Long? = null) {
    enum class Mode { LOW, MEDIUM, HIGH, CUSTOM }
    /** The global limit in bytes per second to hand to the engine; null = no limit. */
    val effectiveBytesPerSecond: Long? get() = if (!limiterOn) null else when (mode) { Mode.LOW -> lowKb; Mode.MEDIUM -> mediumKb; Mode.HIGH -> highKb; Mode.CUSTOM -> customKb }?.let { it * 1024 }
    val snail: Boolean get() = limiterOn && mode == Mode.LOW
    fun toggleSnail(): SpeedModes = if (snail) copy(mode = Mode.HIGH) else copy(mode = Mode.LOW, limiterOn = true)
    fun encode(): String = "$lowKb;$mediumKb;${highKb ?: ""};${mode.name};${if (limiterOn) 1 else 0};${customKb ?: ""}"
    companion object {
        fun decode(s: String?): SpeedModes { val p = s?.split(';') ?: return SpeedModes(); val d = SpeedModes()
            return runCatching { SpeedModes(p[0].toLong(), p[1].toLong(), p[2].toLongOrNull(), Mode.valueOf(p[3]), p[4] == "1", p.getOrNull(5)?.toLongOrNull()) }.getOrDefault(d) }
    }
}
