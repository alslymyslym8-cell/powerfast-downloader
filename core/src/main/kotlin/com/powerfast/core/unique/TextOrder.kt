package com.powerfast.core.unique

import java.security.SecureRandom
import java.text.Normalizer

/**
 * "Text your home phone": what an SMS asks this phone to do. An SMS sender can be forged, so an order needs both a
 * number the user trusts and the secret word in front. Anything else is not for the app and gets no answer.
 */
sealed interface TextOrder {
    data class Links(val links: List<String>) : TextOrder
    data object Status : TextOrder
    data object Pause : TextOrder
    data object Resume : TextOrder

    /** The word was right, but there was nothing to do in the message. */
    data object Nothing : TextOrder

    companion object {
        const val MIN_WORD = 5
        const val MAX_LINKS = 5

        private val LINK = Regex("""(?:https?://|magnet:\?)[^\s<>"'«»]+""", RegexOption.IGNORE_CASE)
        /** Typed by hand without https://: a host with a dot, then a path. */
        private val BARE = Regex("""(?:[a-z0-9-]+\.)+[a-z]{2,}/[^\s<>"'«»]+""", RegexOption.IGNORE_CASE)
        private val STATUS = setOf("status", "list", "حاله", "الحاله")
        private val PAUSE = setOf("pause", "stop", "توقف", "اوقف", "ايقاف")
        private val RESUME = setOf("resume", "start", "continue", "استمر", "اكمل", "استئناف", "ابدا")

        /** Null: the message does not begin with the secret word. */
        fun read(text: String, word: String): TextOrder? {
            val w = key(word)
            if (w.length < MIN_WORD) return null
            val t = clean(text).trim()
            val first = t.takeWhile { !it.isWhitespace() }
            if (key(first) != w) return null
            val rest = t.substring(first.length).trim()
            val links = LINK.findAll(rest).map { trimEnd(it.value) }.toList().ifEmpty {
                BARE.findAll(rest).map { "https://" + trimEnd(it.value) }.toList()
            }.distinct()
            if (links.isNotEmpty()) return Links(links.take(MAX_LINKS))
            return when (key(rest.trimEnd('.', '!', '?', '؟'))) {
                in STATUS -> Status
                in PAUSE -> Pause
                in RESUME -> Resume
                else -> Nothing
            }
        }

        /** The same number written in two ways: +967 771 234 567, 00967771234567, 0771234567. Names never match. */
        fun sameNumber(a: String, b: String): Boolean {
            val x = digits(a) ?: return false
            val y = digits(b) ?: return false
            val (short, long) = if (x.length <= y.length) x to y else y to x
            return short.length >= 7 && long.endsWith(short) && long.length - short.length <= 4
        }

        fun validNumber(n: String): Boolean = (digits(n)?.length ?: 0) in 7..15

        fun validWord(w: String): Boolean = w.none { it.isWhitespace() } && key(w).length >= MIN_WORD

        /** Easy to type on any keyboard: no letters or digits that look alike. */
        fun newWord(random: java.util.Random = SecureRandom()): String =
            String(CharArray(4) { "abcdefghkmnprstuvwxyz"[random.nextInt(21)] } + CharArray(4) { "23456789"[random.nextInt(8)] })

        fun write(word: String, link: String): String = "${word.trim()} ${link.trim()}"

        private fun digits(n: String): String? {
            val t = key(n)
            if (t.any { it.isLetter() }) return null
            return t.filter { it in '0'..'9' }.trimStart('0').ifEmpty { null }
        }

        /** Invisible direction marks travel with Arabic messages. */
        private fun clean(s: String): String = s.filter { Character.getType(it) != Character.FORMAT.toInt() }

        /** One spelling for capitals, Arabic digits, hamza forms and vowel marks. */
        private fun key(s: String): String = buildString {
            for (c in Normalizer.normalize(clean(s), Normalizer.Form.NFKC).trim().lowercase(java.util.Locale.ROOT)) when {
                Character.isDigit(c) -> append(Character.digit(c, 10))
                c in 'ً'..'ٟ' || c == 'ـ' -> Unit
                c == 'أ' || c == 'إ' || c == 'آ' -> append('ا')
                c == 'ة' -> append('ه')
                c == 'ى' -> append('ي')
                else -> append(c)
            }
        }

        private fun trimEnd(u: String): String {
            val t = u.trimEnd('.', ',', ';', ':', '!', '?', '،', '؛', '؟', ']', '}')
            return if (t.endsWith(')') && '(' !in t) t.trimEnd(')') else t
        }
    }
}

/** At most [max] times a day, so a fault or a forged sender cannot empty the phone credit or fill the phone. */
class DailyCount(private val max: Int) {
    /** [saved] is "day:count"; returns the new value to save, or null when today's share is used up. */
    fun take(saved: String, day: Long): String? {
        val n = saved.split(':').takeIf { it.size == 2 && it[0].toLongOrNull() == day }?.get(1)?.toIntOrNull() ?: 0
        return if (n >= max) null else "$day:${n + 1}"
    }
}
