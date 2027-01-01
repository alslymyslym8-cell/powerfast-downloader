package com.powerfast.media.core.subtitle

import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction

/**
 * Text encoding detection for subtitle files: byte-order marks, UTF-16 without a mark, strict
 * UTF-8, then a choice among common single-byte code pages by letter statistics.
 *
 * The legacy choice is a guess and says so through [Detection.confidence]: Arabic (Windows-1256),
 * Cyrillic (1251), Greek (1253) and Hebrew (1255) are told apart by their most frequent letters;
 * Latin text defaults to Windows-1252; Turkish (1254) and Polish/Slovak-style Central European (1250)
 * are recognised by marker letters, other Central European languages only with a language hint. Multi-byte East Asian code pages are not detected.
 */
object CharsetDetector {
    data class Detection(
        val charset: Charset,
        /** 0.0–1.0. 1.0 only for a byte-order mark; legacy code pages never exceed 0.8. */
        val confidence: Double,
        /** Length of the byte-order mark to skip. */
        val bomLength: Int,
        val reason: String,
    )

    private fun cs(name: String): Charset? = try { Charset.forName(name) } catch (_: Exception) { null }

    /** Most frequent letters of each script in its code page (byte values). */
    private val ARABIC_1256 = intArrayOf(0xC7, 0xE1, 0xED, 0xE3, 0xE4, 0xE6, 0xC9, 0xD1, 0xC8, 0xCA, 0xDA, 0xCF, 0xD3, 0xDD, 0xE5, 0xDE, 0xC3, 0xDF, 0xCD, 0xEC)
    private val CYRILLIC_1251 = intArrayOf(0xEE, 0xE5, 0xE0, 0xE8, 0xED, 0xF2, 0xF1, 0xF0, 0xE2, 0xEB, 0xEA, 0xEC, 0xE4, 0xEF, 0xF3, 0xFF, 0xFB, 0xFC, 0xE3, 0xE7)
    private val GREEK_1253 = intArrayOf(0xE1, 0xEF, 0xE5, 0xF4, 0xE9, 0xED, 0xF3, 0xE7, 0xF1, 0xF5, 0xEA, 0xF0, 0xEC, 0xF2, 0xDC, 0xDD, 0xDF, 0xFC, 0xEB, 0xF9)
    private val HEBREW_1255 = intArrayOf(0xE9, 0xE5, 0xE4, 0xE0, 0xEC, 0xF8, 0xFA, 0xEE, 0xF9, 0xE1, 0xF0, 0xEB, 0xF2, 0xE3, 0xED, 0xF7, 0xE7, 0xF4, 0xEF, 0xF1)
    private val TURKISH_1254 = intArrayOf(0xFD, 0xFE, 0xF0, 0xDD, 0xDE, 0xD0)
    /** Bytes that are letters in Windows-1250 (ą ł ś ź Ą Ł ľ Ľ Ż Ś Ź ť) and symbols or undefined in Windows-1252. */
    private val CENTRAL_1250 = intArrayOf(0xB9, 0xB3, 0x9C, 0x9F, 0xA5, 0xA3, 0xBE, 0xBC, 0xAF, 0x8C, 0x8F, 0x9D)

    fun detect(bytes: ByteArray, languageHint: String? = null): Detection {
        if (bytes.size >= 3 && u(bytes, 0) == 0xEF && u(bytes, 1) == 0xBB && u(bytes, 2) == 0xBF) return Detection(Charsets.UTF_8, 1.0, 3, "UTF-8 byte-order mark")
        if (bytes.size >= 4 && u(bytes, 0) == 0xFF && u(bytes, 1) == 0xFE && u(bytes, 2) == 0 && u(bytes, 3) == 0) return Detection(Charsets.UTF_32LE, 1.0, 4, "UTF-32 LE byte-order mark")
        if (bytes.size >= 4 && u(bytes, 0) == 0 && u(bytes, 1) == 0 && u(bytes, 2) == 0xFE && u(bytes, 3) == 0xFF) return Detection(Charsets.UTF_32BE, 1.0, 4, "UTF-32 BE byte-order mark")
        if (bytes.size >= 2 && u(bytes, 0) == 0xFF && u(bytes, 1) == 0xFE) return Detection(Charsets.UTF_16LE, 1.0, 2, "UTF-16 LE byte-order mark")
        if (bytes.size >= 2 && u(bytes, 0) == 0xFE && u(bytes, 1) == 0xFF) return Detection(Charsets.UTF_16BE, 1.0, 2, "UTF-16 BE byte-order mark")

        val n = minOf(bytes.size, 256 * 1024)
        if (n == 0) return Detection(Charsets.UTF_8, 0.5, 0, "empty input")

        // UTF-16 without a mark: line breaks, spaces and digits have a zero byte on one side
        if (n >= 4) {
            var evenZero = 0
            var oddZero = 0
            for (i in 0 until n - 1 step 2) { if (bytes[i].toInt() == 0) evenZero++; if (bytes[i + 1].toInt() == 0) oddZero++ }
            val pairs = n / 2
            if (oddZero > pairs * 0.2 && evenZero < pairs * 0.02) return Detection(Charsets.UTF_16LE, 0.85, 0, "UTF-16 LE pattern without a byte-order mark")
            if (evenZero > pairs * 0.2 && oddZero < pairs * 0.02) return Detection(Charsets.UTF_16BE, 0.85, 0, "UTF-16 BE pattern without a byte-order mark")
        }

        var high = 0
        for (i in 0 until n) if (bytes[i] < 0) high++
        if (high == 0) return Detection(Charsets.UTF_8, 0.95, 0, "ASCII only")
        if (validUtf8(bytes, n)) return Detection(Charsets.UTF_8, 0.97, 0, "valid UTF-8 with multi-byte sequences")

        return legacy(bytes, n, high, languageHint?.lowercase()?.take(2))
    }

    private fun u(b: ByteArray, i: Int) = b[i].toInt() and 0xFF

    private fun validUtf8(bytes: ByteArray, n: Int): Boolean {
        // a multi-byte sequence may be cut at the sampling limit: allow up to 3 bytes of slack at the end
        val decoder = Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
        for (cut in 0..(if (n < bytes.size) 3 else 0)) {
            try { decoder.reset(); decoder.decode(ByteBuffer.wrap(bytes, 0, n - cut)); return true } catch (_: CharacterCodingException) { }
        }
        return false
    }

    private fun legacy(bytes: ByteArray, n: Int, high: Int, hint: String?): Detection {
        val counts = IntArray(256)
        var inRun = 0
        var runBytes = 0
        for (i in 0 until n) {
            val v = u(bytes, i)
            counts[v]++
            if (v >= 0xC0) inRun++ else { if (inRun >= 2) runBytes += inRun; inRun = 0 }
        }
        if (inRun >= 2) runBytes += inRun
        var letters = 0
        for (v in 0xC0..0xFF) letters += counts[v]
        fun coverage(set: IntArray): Double = if (letters == 0) 0.0 else set.sumOf { counts[it] }.toDouble() / letters

        // Non-Latin scripts write whole words in high bytes; Latin text has isolated accented letters.
        val wordsInHighBytes = letters > 0 && runBytes.toDouble() / letters > 0.6
        if (wordsInHighBytes) {
            var lowerHalf = 0
            for (v in 0xC0..0xDF) lowerHalf += counts[v]
            val upperShare = lowerHalf.toDouble() / letters
            val scores = linkedMapOf(
                "windows-1256" to coverage(ARABIC_1256) + (if (upperShare > 0.25) 0.15 else 0.0) + (if (hint == "ar" || hint == "fa" || hint == "ur") 0.1 else 0.0),
                "windows-1251" to coverage(CYRILLIC_1251) + (if (hint == "ru" || hint == "uk" || hint == "bg") 0.1 else 0.0),
                "windows-1253" to coverage(GREEK_1253) + (if (hint == "el") 0.1 else 0.0),
                "windows-1255" to coverage(HEBREW_1255) - (if (upperShare > 0.05) 0.3 else 0.0) + (if (hint == "he" || hint == "iw") 0.1 else 0.0),
            )
            val ranked = scores.entries.sortedByDescending { it.value }
            val best = ranked[0]
            val margin = best.value - ranked[1].value
            val charset = cs(best.key)
            if (charset != null) {
                val confidence = (0.45 + margin).coerceIn(0.3, 0.8)
                return Detection(charset, confidence, 0, "letter statistics: ${best.key} covers %.0f%% of the letters, next ${ranked[1].key} %.0f%%".format(best.value * 100, ranked[1].value * 100))
            }
        }

        val turkish = TURKISH_1254.sumOf { counts[it] }
        val central = CENTRAL_1250.sumOf { counts[it] }
        val c1 = (0x80..0x9F).sumOf { counts[it] }
        if (hint in setOf("ar", "fa", "ur") && letters > 0) cs("windows-1256")?.let { return Detection(it, 0.35, 0, "language hint; too few letters for statistics") }
        if (turkish > high * 0.15 || (hint == "tr" && turkish > 0)) cs("windows-1254")?.let { return Detection(it, 0.55, 0, "Turkish marker letters") }
        if (central > high * 0.12 || (hint in setOf("pl", "cs", "sk", "hu", "ro", "hr", "sl") && letters + central > 0)) cs("windows-1250")?.let { return Detection(it, 0.5, 0, "Central European marker letters") }
        val w1252 = cs("windows-1252") ?: Charsets.ISO_8859_1
        return Detection(w1252, if (c1 > 0 || letters > 0) 0.5 else 0.4, 0, "not UTF-8; Western European default")
    }

    /** Decodes [bytes] with the detected (or the given) charset, without the byte-order mark. */
    fun decode(bytes: ByteArray, charset: Charset? = null, languageHint: String? = null): Pair<String, Detection> {
        val d = detect(bytes, languageHint)
        val used = charset ?: d.charset
        val skip = if (charset == null || charset == d.charset) d.bomLength else 0
        var text = String(bytes, skip, bytes.size - skip, used)
        if (text.startsWith('\uFEFF')) text = text.substring(1)
        return text to (if (charset == null) d else d.copy(charset = used, reason = "charset given by the caller"))
    }
}
