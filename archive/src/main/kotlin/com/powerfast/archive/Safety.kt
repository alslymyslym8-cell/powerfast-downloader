package com.powerfast.archive

import java.io.File
import java.io.IOException

/** Why an archive (or one entry) was refused. Shown to the user; never contains a password. */
class ArchiveSafetyException(val reason: Reason, message: String) : IOException(message) {
    enum class Reason { PATH_TRAVERSAL, TOO_MANY_ENTRIES, TOO_LARGE, RATIO, OVERLAP, LINK, NESTING, CORRUPT, UNSUPPORTED }
}

/**
 * Limits applied while extracting (S-0008, the negative lesson: never trust sizes or paths written in an
 * archive). Sizes are checked against the bytes actually produced, not against the header fields.
 */
data class ArchiveLimits(
    val maxEntries: Int = 100_000,
    val maxTotalBytes: Long = 64L shl 30,
    val maxEntryBytes: Long = 32L shl 30,
    /** Output / input above this is a decompression bomb, once the output passes [ratioFloorBytes]. */
    val maxRatio: Int = 250,
    val ratioFloorBytes: Long = 8L shl 20,
    /** Archives inside archives (deep extraction, B-0516). */
    val maxNesting: Int = 3,
    val maxPathChars: Int = 1024,
    val maxNameBytes: Int = 255,
) {
    fun checkRatio(produced: Long, consumed: Long) {
        if (produced > ratioFloorBytes && produced / maxOf(1, consumed) > maxRatio) {
            throw ArchiveSafetyException(ArchiveSafetyException.Reason.RATIO, "compression ratio above $maxRatio:1 (possible decompression bomb)")
        }
    }
}

object PathSafety {
    private val WINDOWS_RESERVED = setOf("con", "prn", "aux", "nul") + (1..9).flatMap { listOf("com$it", "lpt$it") }

    /**
     * Normalises an entry name to safe relative segments. Refuses absolute paths, drive letters, "..",
     * NUL and control characters, over-long paths, and names that only differ from a device name.
     * Backslashes are treated as separators (archives made on Windows).
     */
    fun segments(entryName: String, limits: ArchiveLimits = ArchiveLimits()): List<String> {
        fun bad(why: String): Nothing = throw ArchiveSafetyException(ArchiveSafetyException.Reason.PATH_TRAVERSAL, "unsafe entry path: $why")
        if (entryName.length > limits.maxPathChars) bad("too long")
        if (entryName.any { it == '\u0000' || it < ' ' }) bad("control character")
        val unified = entryName.replace('\\', '/')
        if (unified.startsWith("/")) bad("absolute path")
        if (unified.length >= 2 && unified[1] == ':' && unified[0].isLetter()) bad("drive letter")
        val out = ArrayList<String>()
        for (raw in unified.split('/')) {
            if (raw.isEmpty() || raw == ".") continue
            if (raw == "..") bad("parent directory")
            val seg = raw.trimEnd(' ', '.')
            if (seg.isEmpty()) bad("empty name")
            if (seg.substringBefore('.').lowercase() in WINDOWS_RESERVED) bad("reserved device name")
            if (seg.toByteArray(Charsets.UTF_8).size > limits.maxNameBytes) bad("name too long")
            out += seg.map { if (it in "<>:\"|?*") '_' else it }.joinToString("")
        }
        if (out.isEmpty()) bad("empty path")
        return out
    }

    /** The file for [entryName] under [destDir]; the canonical result must stay inside the canonical root. */
    fun resolve(destDir: File, entryName: String, limits: ArchiveLimits = ArchiveLimits()): File {
        var f = destDir
        for (s in segments(entryName, limits)) f = File(f, s)
        val root = destDir.canonicalFile
        val target = f.canonicalFile
        if (target != root && !target.path.startsWith(root.path + File.separator)) {
            throw ArchiveSafetyException(ArchiveSafetyException.Reason.PATH_TRAVERSAL, "entry escapes the destination folder")
        }
        return target
    }
}

/** Passwords tried for an archive. Never logged; [toString] hides the values. */
class PasswordList(initial: List<String> = emptyList(), private val max: Int = 200) {
    private val items = ArrayList<String>()

    init { initial.forEach { add(it) } }

    @Synchronized fun add(password: String) {
        if (password.isEmpty() || password.length > 256) return
        items.remove(password)
        items.add(password)
        while (items.size > max) items.removeAt(0)
    }

    /** Moves a password that worked to the front so the next archive tries it first (B-0513). */
    @Synchronized fun markWorked(password: String) {
        items.remove(password)
        items.add(0, password)
    }

    @Synchronized fun candidates(): List<String> = ArrayList(items)
    @Synchronized fun size(): Int = items.size
    override fun toString(): String = "PasswordList(${size()} entries)"
}
