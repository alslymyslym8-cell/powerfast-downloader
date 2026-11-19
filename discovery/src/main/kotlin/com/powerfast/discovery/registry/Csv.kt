package com.powerfast.discovery.registry

/** Thrown when a registry file is malformed; the message names the registry and line. */
class RegistryFormatException(message: String) : RuntimeException(message)

/** Header of a registry file: `# registry=<name>; version=<n>; schema=<n>; updated=<date>; <note>`. */
data class RegistryInfo(val name: String, val version: Int, val schema: Int, val updated: String, val note: String)

/** A parsed registry table: info line, header and rows as column-name maps. */
class CsvTable(val info: RegistryInfo, val header: List<String>, val rows: List<Map<String, String>>)

/**
 * Minimal RFC 4180 reader (quoted fields, doubled quotes, commas and line breaks inside quotes).
 * The first line must be the `# registry=...` info line.
 */
object Csv {
    fun parse(name: String, text: String): CsvTable {
        val t = text.removePrefix("﻿")
        if (t.isBlank()) throw RegistryFormatException("$name: empty registry")
        val infoLine = t.substringBefore('\n').trimEnd('\r')
        if (!infoLine.startsWith("#")) throw RegistryFormatException("$name: first line must be '# registry=...'")
        val info = parseInfo(name, infoLine)
        val records = listOf(listOf(infoLine)) + records(name, t.substringAfter('\n', ""))
        if (records.size < 2) throw RegistryFormatException("$name: header row missing")
        val header = records[1].map { it.trim() }
        if (header.toSet().size != header.size) throw RegistryFormatException("$name: duplicate column in header")
        val rows = ArrayList<Map<String, String>>(records.size - 2)
        for (i in 2 until records.size) {
            val r = records[i]
            if (r.size == 1 && r[0].isEmpty()) continue
            if (r.size != header.size) {
                throw RegistryFormatException("$name: record ${i + 1} has ${r.size} fields, header has ${header.size}")
            }
            rows += header.zip(r).toMap()
        }
        return CsvTable(info, header, rows)
    }

    private fun parseInfo(name: String, line: String): RegistryInfo {
        val parts = line.removePrefix("#").split(';').map { it.trim() }
        val kv = parts.filter { it.contains('=') }.associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
        val note = parts.filterNot { it.contains('=') && it.substringBefore('=').trim() in setOf("registry", "version", "schema", "updated") }
            .joinToString("; ").trim()
        val reg = kv["registry"] ?: throw RegistryFormatException("$name: info line lacks registry=")
        if (reg != name) throw RegistryFormatException("$name: info line names registry '$reg'")
        val version = kv["version"]?.toIntOrNull() ?: throw RegistryFormatException("$name: info line lacks a numeric version=")
        val schema = kv["schema"]?.toIntOrNull() ?: throw RegistryFormatException("$name: info line lacks a numeric schema=")
        return RegistryInfo(reg, version, schema, kv["updated"] ?: "", note)
    }

    /** Splits text into records of fields. */
    fun records(name: String, text: String): List<List<String>> {
        val out = ArrayList<List<String>>()
        var fields = ArrayList<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        var fieldStarted = false
        while (i < text.length) {
            val c = text[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') {
                        sb.append('"'); i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    sb.append(c)
                }
            } else {
                when (c) {
                    '"' -> {
                        if (sb.isNotEmpty()) throw RegistryFormatException("$name: quote inside an unquoted field near offset $i")
                        inQuotes = true; fieldStarted = true
                    }
                    ',' -> { fields.add(sb.toString()); sb.setLength(0); fieldStarted = true }
                    '\r' -> {}
                    '\n' -> {
                        fields.add(sb.toString()); sb.setLength(0)
                        out.add(fields); fields = ArrayList(); fieldStarted = false
                    }
                    else -> { sb.append(c); fieldStarted = true }
                }
            }
            i++
        }
        if (inQuotes) throw RegistryFormatException("$name: unterminated quoted field")
        if (fieldStarted || sb.isNotEmpty() || fields.isNotEmpty()) {
            fields.add(sb.toString()); out.add(fields)
        }
        return out
    }
}
