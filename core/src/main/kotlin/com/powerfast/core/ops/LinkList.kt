package com.powerfast.core.ops

import com.powerfast.core.util.Json
import com.powerfast.core.util.Json.list
import com.powerfast.core.util.Json.obj
import com.powerfast.core.util.Json.str
import com.powerfast.core.util.UrlKey
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction

/** One link read from an imported list (AR-08, B-0117). */
data class ImportedLink(
    val url: String,
    val fileName: String? = null,
    val checksum: String? = null,
    val mirrors: List<String> = emptyList(),
)

data class ParsedList(val links: List<ImportedLink>, val rejectedLines: Int, val duplicatesInFile: Int)

/**
 * Reads a plain text list (one link per line, B-0063/B-0117), a CSV list (url[,name[,checksum[,mirrors]]],
 * separator comma, semicolon or tab, optional header row) or a PowerFast JSON export ([ExportFormat]).
 * Bytes are decoded as UTF-8 (BOM aware, UTF-16 by BOM) and fall back to windows-1251 (ADM-0552).
 */
object LinkListParser {
    private val URL_IN_TEXT = Regex("(?i)https?://[^\\s\"'<>]+")
    private val HEADER = Regex("(?i)^\"?url\"?\\s*([,;\t].*)?$")

    fun decode(bytes: ByteArray): String {
        if (bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()) {
            return String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        return try {
            Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(bytes)).toString()
        } catch (e: CharacterCodingException) {
            String(bytes, Charset.forName("windows-1251"))
        }
    }

    fun parse(text: String): ParsedList {
        val trimmed = text.trimStart('﻿', ' ', '\n', '\r', '\t')
        if (trimmed.startsWith("{")) ExportFormat.readLinks(trimmed)?.let { return dedupe(it, 0) }
        val out = ArrayList<ImportedLink>()
        var rejected = 0
        for (raw in trimmed.lines()) {
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) continue
            if (HEADER.matches(line)) continue
            val sep = when {
                '\t' in line -> '\t'
                line.startsWith("\"") || (',' in line && isUrl(splitCsv(line, ',').firstOrNull())) -> ','
                ';' in line && isUrl(splitCsv(line, ';').firstOrNull()) -> ';'
                else -> null
            }
            if (sep != null) {
                val f = splitCsv(line, sep).map { it.trim() }
                val url = f.getOrNull(0)
                if (url != null && url.equals("url", ignoreCase = true)) continue // header row
                if (isUrl(url)) {
                    out += ImportedLink(
                        url = url!!,
                        fileName = f.getOrNull(1)?.takeIf { it.isNotEmpty() },
                        checksum = f.getOrNull(2)?.takeIf { it.isNotEmpty() },
                        mirrors = f.getOrNull(3)?.split(' ', '|')?.map { it.trim() }?.filter { isUrl(it) }.orEmpty(),
                    )
                    continue
                }
            }
            val found = URL_IN_TEXT.findAll(line).map { it.value.trimEnd('.', ',', ')', ';') }.filter { isUrl(it) }.toList()
            if (found.isEmpty()) rejected++ else found.forEach { out += ImportedLink(it) }
        }
        return dedupe(out, rejected)
    }

    private fun dedupe(links: List<ImportedLink>, rejected: Int): ParsedList {
        val seen = HashSet<String>()
        val unique = links.filter { seen.add(UrlKey.normalize(it.url)) }
        return ParsedList(unique, rejected, links.size - unique.size)
    }

    fun isUrl(s: String?): Boolean {
        val t = s?.trim() ?: return false
        val lower = t.lowercase()
        return (lower.startsWith("http://") || lower.startsWith("https://")) && t.none { it.isWhitespace() } && t.toHttpUrlOrNull() != null
    }

    /** CSV fields with "quoted, values" and "" escapes. */
    fun splitCsv(line: String, sep: Char): List<String> {
        val out = ArrayList<String>()
        val sb = StringBuilder()
        var quoted = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                quoted && c == '"' && i + 1 < line.length && line[i + 1] == '"' -> { sb.append('"'); i++ }
                c == '"' -> quoted = !quoted
                !quoted && c == sep -> { out += sb.toString(); sb.setLength(0) }
                else -> sb.append(c)
            }
            i++
        }
        out += sb.toString()
        return out
    }
}

/**
 * The PowerFast export document (AR-08, C-0345/C-0357): queue and settings as JSON. Secrets (Cookie,
 * Authorization, proxy passwords) are never written: this increment has no password-encrypted export
 * (Database_Design CR-1), so "secretsIncluded" is always false and restored tasks need their logins again.
 */
object ExportFormat {
    const val FORMAT = "powerfast-export"
    const val VERSION = 1

    fun build(createdAtMillis: Long, appVersion: String, schemaVersion: Int, settings: Map<String, Any?>, tasks: List<Map<String, Any?>>): String =
        Json.stringify(
            linkedMapOf(
                "format" to FORMAT,
                "version" to VERSION,
                "schemaVersion" to schemaVersion,
                "createdAt" to createdAtMillis,
                "appVersion" to appVersion,
                "secretsIncluded" to false,
                "settings" to settings,
                "tasks" to tasks,
            ),
        )

    /** Links of a PowerFast export, or null if [text] is not one. Newer format versions are refused (migration rule 7). */
    fun readLinks(text: String): List<ImportedLink>? {
        val doc = try {
            Json.parseObject(text)
        } catch (e: Json.ParseException) {
            return null
        }
        if (doc.str("format") != FORMAT) return null
        val v = (doc["version"] as? Number)?.toInt() ?: return null
        if (v > VERSION) throw IllegalArgumentException("export version $v is newer than this app supports ($VERSION)")
        return doc.list("tasks").orEmpty().mapNotNull { t ->
            @Suppress("UNCHECKED_CAST")
            val m = t as? Map<String, Any?> ?: return@mapNotNull null
            val url = m.str("url")?.takeIf { LinkListParser.isUrl(it) } ?: return@mapNotNull null
            ImportedLink(
                url = url,
                fileName = m.str("fileName"),
                checksum = m.str("checksum"),
                mirrors = m.list("mirrors").orEmpty().filterIsInstance<String>().filter { LinkListParser.isUrl(it) && it != url },
            )
        }
    }

    /** The settings object of an export, or null. */
    fun readSettings(text: String): Map<String, Any?>? = try {
        Json.parseObject(text).takeIf { it.str("format") == FORMAT }?.obj("settings")
    } catch (e: Json.ParseException) {
        null
    }
}
