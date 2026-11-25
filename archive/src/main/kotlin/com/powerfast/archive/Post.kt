package com.powerfast.archive

import com.powerfast.r3.common.Hex
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Joins raw split files (.001, .002 … / HJSplit) in order (B-0524). */
object SplitJoiner {
    fun join(parts: List<File>, target: File, limits: ArchiveLimits = ArchiveLimits(), shouldStop: () -> Boolean = { false }): Long {
        require(parts.isNotEmpty()) { "no parts" }
        val total = parts.sumOf { it.length() }
        if (total > limits.maxTotalBytes) throw ArchiveSafetyException(ArchiveSafetyException.Reason.TOO_LARGE, "joined file would pass the size limit")
        val tmp = File(target.parentFile, target.name + ".pfpart")
        try {
            tmp.outputStream().use { out ->
                val buf = ByteArray(256 * 1024)
                for (p in parts) p.inputStream().use { input ->
                    while (true) {
                        if (shouldStop()) throw IOException("cancelled")
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                    }
                }
            }
            if (target.exists()) throw IOException("${target.name} already exists")
            if (!tmp.renameTo(target)) throw IOException("cannot finish ${target.name}")
        } finally {
            tmp.delete()
        }
        return total
    }

    /** Files of [dir] that form the set of [anyPart], in order, when no part is missing; else null. */
    fun partsFor(dir: File, anyPart: String): List<File>? {
        val p = MultipartSets.partOf(anyPart) ?: return null
        if (p.kind !in setOf(PartName.Kind.NUMBERED, PartName.Kind.ZIP_NUMBERED, PartName.Kind.SEVEN_ZIP_NUMBERED)) return null
        val names = dir.list()?.toList() ?: return null
        val set = MultipartSets.group(names).firstOrNull { it.kind == p.kind && it.base.equals(p.base, ignoreCase = true) } ?: return null
        return if (set.complete) set.parts.map { File(dir, it) } else null
    }
}

object FileHashes {
    fun crc32(file: File, shouldStop: () -> Boolean = { false }): Long? {
        val crc = CRC32()
        val buf = ByteArray(256 * 1024)
        file.inputStream().use { while (true) { if (shouldStop()) return null; val n = it.read(buf); if (n < 0) break; crc.update(buf, 0, n) } }
        return crc.value
    }

    fun digest(file: File, algorithm: String, shouldStop: () -> Boolean = { false }, maxBytes: Long = Long.MAX_VALUE): String? {
        val md = MessageDigest.getInstance(algorithm)
        val buf = ByteArray(256 * 1024)
        var left = maxBytes
        file.inputStream().use {
            while (left > 0) {
                if (shouldStop()) return null
                val n = it.read(buf, 0, minOf(buf.size.toLong(), left).toInt())
                if (n < 0) break
                md.update(buf, 0, n); left -= n
            }
        }
        return Hex.encode(md.digest())
    }
}

data class ChecksumLine(val fileName: String, val algorithm: String, val hex: String)
data class ChecksumOutcome(val fileName: String, val status: Status, val expected: String, val actual: String?) {
    enum class Status { OK, MISMATCH, MISSING }
}

/** SFV (CRC32) and sidecar digest files: `.sfv`, `.md5`, `.sha1`, `.sha256`, `.sha512`, `SHA256SUMS` (A-0096, B-0499, B-0505). */
object ChecksumFiles {
    private val SFV = Regex("^(.+?)\\s+([0-9a-fA-F]{8})$")
    private val GNU = Regex("^([0-9a-fA-F]{32,128})\\s+[* ]?(.+)$")
    private val BSD = Regex("^(MD5|SHA1|SHA256|SHA512)\\s*\\((.+)\\)\\s*=\\s*([0-9a-fA-F]+)$", RegexOption.IGNORE_CASE)

    private fun algorithmFor(hexLength: Int): String? = when (hexLength) { 8 -> "CRC32"; 32 -> "MD5"; 40 -> "SHA-1"; 64 -> "SHA-256"; 128 -> "SHA-512"; else -> null }

    fun parseSfv(text: String): List<ChecksumLine> = text.lineSequence().map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith(";") }
        .mapNotNull { SFV.find(it)?.let { m -> ChecksumLine(m.groupValues[1].trim(), "CRC32", m.groupValues[2].lowercase()) } }.toList()

    /** Parses GNU (`hash  name`) and BSD (`SHA256 (name) = hash`) lines; a bare hash applies to [defaultFile]. */
    fun parseDigests(text: String, defaultFile: String? = null): List<ChecksumLine> {
        val out = ArrayList<ChecksumLine>()
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            val b = BSD.find(line)
            if (b != null) {
                val alg = when (b.groupValues[1].uppercase()) { "MD5" -> "MD5"; "SHA1" -> "SHA-1"; "SHA256" -> "SHA-256"; else -> "SHA-512" }
                if (algorithmFor(b.groupValues[3].length) == alg) out += ChecksumLine(b.groupValues[2], alg, b.groupValues[3].lowercase())
                continue
            }
            val g = GNU.find(line)
            if (g != null) { algorithmFor(g.groupValues[1].length)?.let { out += ChecksumLine(g.groupValues[2].trim(), it, g.groupValues[1].lowercase()) }; continue }
            if (defaultFile != null && line.all { it.isLetterOrDigit() }) algorithmFor(line.length)?.let { out += ChecksumLine(defaultFile, it, line.lowercase()) }
        }
        return out
    }

    /** Sidecar names to look for next to [fileName], most trusted digest first. */
    fun sidecarNames(fileName: String): List<String> = listOf("sha512", "sha256", "sha1", "md5", "sfv").map { "$fileName.$it" }

    /** Verifies lines against files in [dir]. Names are resolved safely (a line cannot point outside [dir]). */
    fun verify(lines: List<ChecksumLine>, dir: File, shouldStop: () -> Boolean = { false }): List<ChecksumOutcome> = lines.map { l ->
        val f = try { PathSafety.resolve(dir, l.fileName) } catch (_: ArchiveSafetyException) { null }
        if (f == null || !f.isFile) ChecksumOutcome(l.fileName, ChecksumOutcome.Status.MISSING, l.hex, null)
        else {
            val actual = if (l.algorithm == "CRC32") FileHashes.crc32(f, shouldStop)?.let { "%08x".format(it) } else FileHashes.digest(f, l.algorithm, shouldStop)
            ChecksumOutcome(l.fileName, if (actual == l.hex) ChecksumOutcome.Status.OK else ChecksumOutcome.Status.MISMATCH, l.hex, actual)
        }
    }

    /** B-0504: what to do after a failed check — retry the download up to [maxRetries] times, then keep the file marked bad. */
    fun afterMismatch(retriesSoFar: Int, maxRetries: Int = 2): String = if (retriesSoFar < maxRetries) "RETRY_DOWNLOAD" else "KEEP_MARKED_BAD"
}

/**
 * Duplicate detection by content (B-0560): candidates are narrowed by size, then by the hash of the first
 * 64 KiB, and confirmed by a full SHA-256, so most files are never read whole.
 */
class ContentHashIndex {
    private val bySize = HashMap<Long, MutableList<File>>()
    private val quick = HashMap<File, String>()
    private val full = HashMap<File, String>()

    private fun quickHash(f: File) = quick.getOrPut(f) { FileHashes.digest(f, "SHA-256", maxBytes = 64 * 1024)!! }
    private fun fullHash(f: File) = full.getOrPut(f) { FileHashes.digest(f, "SHA-256")!! }

    fun add(file: File) { bySize.getOrPut(file.length()) { ArrayList() }.let { if (file !in it) it += file } }

    /** An indexed file with the same content as [file] (not [file] itself), or null. */
    fun findDuplicate(file: File): File? {
        val same = bySize[file.length()]?.filter { it != file && it.isFile } ?: return null
        if (same.isEmpty()) return null
        val q = quickHash(file)
        return same.filter { quickHash(it) == q }.firstOrNull { fullHash(it) == fullHash(file) }
    }

    /** Groups of identical files among everything added. */
    fun duplicateGroups(): List<List<File>> = bySize.values.filter { it.size > 1 }.flatMap { files ->
        files.filter { it.isFile }.groupBy { quickHash(it) }.values.filter { it.size > 1 }.flatMap { g -> g.groupBy { fullHash(it) }.values.filter { it.size > 1 } }
    }
}

/** Creates a ZIP from files (B-0521). Entry names are relative to [baseDir]; nothing outside it is added. */
object ArchiveCreator {
    fun zip(files: List<File>, baseDir: File, target: File, shouldStop: () -> Boolean = { false }): Int {
        val root = baseDir.canonicalFile
        var count = 0
        val tmp = File(target.parentFile, target.name + ".pfpart")
        try {
            ZipOutputStream(tmp.outputStream().buffered()).use { zip ->
                for (f in files) {
                    val c = f.canonicalFile
                    if (!c.isFile || !c.path.startsWith(root.path + File.separator)) continue
                    if (shouldStop()) throw IOException("cancelled")
                    val e = ZipEntry(c.path.substring(root.path.length + 1).replace(File.separatorChar, '/'))
                    e.time = c.lastModified()
                    zip.putNextEntry(e)
                    c.inputStream().use { it.copyTo(zip, 64 * 1024) }
                    zip.closeEntry()
                    count++
                }
            }
            if (target.exists() && !target.delete()) throw IOException("cannot replace ${target.name}")
            if (!tmp.renameTo(target)) throw IOException("cannot finish ${target.name}")
        } finally {
            tmp.delete()
        }
        return count
    }
}
