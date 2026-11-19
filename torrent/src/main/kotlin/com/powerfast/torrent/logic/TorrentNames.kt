package com.powerfast.torrent.logic

import java.io.File
import java.nio.charset.StandardCharsets
import java.util.Locale

/**
 * Name sanitiser for torrent file lists (System_Architecture §9.5; FR-046 D-093 (2); TC-01148).
 * Torrent paths come from strangers: every component is cleaned on its own, so "..", absolute paths, drive letters,
 * separators inside a name, reserved device names, control and bidi-override characters never place a file outside
 * the save folder. The shared R1a sanitiser in :core should replace [component] when the lead merges R1a and R1b;
 * the rules are the same.
 */
object TorrentNames {
    private val reserved = setOf(
        "CON", "PRN", "AUX", "NUL",
        "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
        "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9",
    )
    // Characters FAT32/exFAT and MediaStore refuse, plus both separators.
    private const val ILLEGAL = "\\/:*?\"<>|"
    private const val MAX_BYTES = 255

    private fun isBidiOrInvisible(c: Char): Boolean =
        c in '‪'..'‮' || c in '⁦'..'⁩' || c == '‎' || c == '‏' || c == '؜' ||
            c == '﻿' || c in '​'..'‍'

    /** One path component; never empty, never "." or "..", never contains a separator. */
    fun component(raw: String, fallback: String = "_"): String {
        val sb = StringBuilder(raw.length)
        for (c in raw) {
            when {
                c.code < 0x20 || c.code == 0x7f -> {}
                isBidiOrInvisible(c) -> {}
                ILLEGAL.indexOf(c) >= 0 -> sb.append('_')
                else -> sb.append(c)
            }
        }
        var s = sb.toString().trim().trimEnd('.', ' ')
        if (s.isEmpty() || s.all { it == '.' }) s = fallback
        val base = s.substringBefore('.').uppercase(Locale.ROOT)
        if (base in reserved) s = "_$s"
        return truncateUtf8(s, MAX_BYTES)
    }

    /** Sanitised relative path: components joined with '/', no empty, "." or ".." parts, never absolute. */
    fun relativePath(raw: String): String {
        val parts = raw.split('/', '\\')
            .filter { it.isNotEmpty() && it != "." && it != ".." }
            .map { component(it) }
        return if (parts.isEmpty()) "_" else parts.joinToString("/")
    }

    /**
     * Sanitises every path and makes them unique, case-insensitively (FAT/exFAT and MediaStore are case-insensitive).
     * A collision gets " (2)", " (3)"… before the extension; nothing is ever overwritten.
     */
    fun fileList(rawPaths: List<String>): List<String> {
        val used = HashSet<String>()
        return rawPaths.map { raw ->
            val clean = relativePath(raw)
            var candidate = clean
            var n = 2
            while (!used.add(candidate.lowercase(Locale.ROOT))) {
                candidate = withSuffix(clean, n++)
            }
            candidate
        }
    }

    /** True when [relative] resolved under [root] stays inside it (canonical paths). */
    fun isContained(root: File, relative: String): Boolean {
        val rootPath = root.canonicalFile.path
        val target = File(root, relative).canonicalFile.path
        return target.startsWith(rootPath + File.separator)
    }

    /** Name of the folder a torrent is published under: Download/PowerFast/<name>. */
    fun folderName(torrentName: String?, id: String): String =
        component(torrentName?.takeIf { it.isNotBlank() } ?: id, fallback = id)

    private fun withSuffix(path: String, n: Int): String {
        val slash = path.lastIndexOf('/')
        val dir = if (slash >= 0) path.substring(0, slash + 1) else ""
        val name = path.substring(slash + 1)
        val dot = name.lastIndexOf('.')
        val stem = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        return dir + truncateUtf8("$stem ($n)", MAX_BYTES - ext.toByteArray(StandardCharsets.UTF_8).size) + ext
    }

    private fun truncateUtf8(s: String, maxBytes: Int): String {
        if (s.toByteArray(StandardCharsets.UTF_8).size <= maxBytes) return s
        // Keep the extension when possible.
        val dot = s.lastIndexOf('.')
        val ext = if (dot > 0 && s.length - dot <= 16) s.substring(dot) else ""
        val budget = maxBytes - ext.toByteArray(StandardCharsets.UTF_8).size
        val sb = StringBuilder()
        var used = 0
        var i = 0
        val stem = s.substring(0, s.length - ext.length)
        while (i < stem.length) {
            val cp = stem.codePointAt(i)
            val chunk = String(Character.toChars(cp))
            val b = chunk.toByteArray(StandardCharsets.UTF_8).size
            if (used + b > budget) break
            sb.append(chunk)
            used += b
            i += Character.charCount(cp)
        }
        return sb.toString() + ext
    }
}
