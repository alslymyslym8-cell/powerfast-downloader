package com.powerfast.downloader.ui.common

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.powerfast.downloader.R
import com.powerfast.model.DownloadItem
import java.text.Normalizer
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Number and text formatting. The default is Western digits; Eastern Arabic digits can be selected.
 * Arguments are passed to string resources
 * as already-formatted text so Android's locale formatting cannot switch digits.
 */
object Fmt {
    internal var easternDigits by mutableStateOf(false)

    private fun digits(value: String): String = if (easternDigits) buildString(value.length) {
        for (c in value) append(if (c in '0'..'9') '٠' + (c - '0') else c)
    } else value

    private const val KB = 1024L
    private const val MB = KB * 1024
    private const val GB = MB * 1024

    fun bytes(value: Long): String {
        val b = value.coerceAtLeast(0)
        return digits(when {
            b < KB -> "$b B"
            b < MB -> "${b / KB} KB"
            b < GB -> {
                val mb = b.toDouble() / MB
                if (mb < 100) String.format(Locale.US, "%.1f MB", mb) else String.format(Locale.US, "%.0f MB", mb)
            }
            else -> String.format(Locale.US, "%.1f GB", b.toDouble() / GB)
        })
    }

    fun num(n: Long): String = digits(n.toString())
    fun num(n: Int): String = digits(n.toString())

    fun percent(item: DownloadItem): Int? {
        val total = item.totalBytes ?: return null
        if (total <= 0) return null
        return (item.downloadedBytes * 100 / total).toInt().coerceIn(0, 100)
    }

    fun fraction(item: DownloadItem): Float? {
        val total = item.totalBytes ?: return null
        if (total <= 0) return null
        return (item.downloadedBytes.toDouble() / total).toFloat().coerceIn(0f, 1f)
    }

    fun dateTime(millis: Long, locale: Locale): String =
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(locale)
            .withDecimalStyle(if (easternDigits) DecimalStyle.STANDARD.withZeroDigit('٠') else DecimalStyle.STANDARD)
            .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

    fun time(millis: Long, locale: Locale): String =
        DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
            .withLocale(locale)
            .withDecimalStyle(if (easternDigits) DecimalStyle.STANDARD.withZeroDigit('٠') else DecimalStyle.STANDARD)
            .format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))

    /** Unicode first-strong isolate: keeps file names, URLs and sizes intact inside Arabic sentences. */
    fun isolate(text: String): String = "\u2068$text\u2069"

    private val arabicMarks = Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")

    /** Search key: case-folded, Latin accents and Arabic diacritics removed, letter variants unified. */
    fun searchKey(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("[\\p{Mn}&&[^؀-ۿ]]"), "")
        return arabicMarks.replace(decomposed, "")
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ٱ', 'ا')
            .replace('ى', 'ي').replace('ة', 'ه').replace('ؤ', 'و').replace('ئ', 'ي')
    }
}

@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales.get(0) ?: Locale.getDefault()

@Composable
fun speedText(bytesPerSecond: Long): String = stringResource(R.string.speed_per_second, Fmt.bytes(bytesPerSecond))

@Composable
fun durationText(seconds: Long): String {
    val s = seconds.coerceAtLeast(0)
    return when {
        s < 60 -> stringResource(R.string.time_seconds, Fmt.num(s))
        s < 3600 -> stringResource(R.string.time_minutes, Fmt.num((s + 59) / 60))
        s < 86_400 -> stringResource(R.string.time_hours, Fmt.num(s / 3600), Fmt.num((s % 3600) / 60))
        else -> stringResource(R.string.time_days, Fmt.num(s / 86_400), Fmt.num((s % 86_400) / 3600))
    }
}
