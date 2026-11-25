package com.powerfast.archive

import java.io.File

enum class ArchiveFormat(val extractable: Boolean) {
    ZIP(true), TAR(true), GZIP(true), TAR_GZ(true),
    /** Recognised but not unpacked in this build (no permissive pure-JVM decoder bundled). */
    RAR4(false), RAR5(false), SEVEN_ZIP(false), BZIP2(false), XZ(false), ZSTD(false), LZIP(false), CAB(false),
    UNKNOWN(false),
}

object ArchiveFormats {
    private fun starts(b: ByteArray, vararg sig: Int): Boolean = b.size >= sig.size && sig.indices.all { (b[it].toInt() and 0xff) == sig[it] }

    /** By magic bytes first (at least 512 bytes of [head] make TAR detection possible), then by name. */
    fun detect(head: ByteArray, fileName: String = ""): ArchiveFormat {
        val n = fileName.lowercase()
        return when {
            starts(head, 0x50, 0x4B, 0x03, 0x04) || starts(head, 0x50, 0x4B, 0x05, 0x06) || starts(head, 0x50, 0x4B, 0x07, 0x08) -> ArchiveFormat.ZIP
            starts(head, 0x52, 0x61, 0x72, 0x21, 0x1A, 0x07, 0x01, 0x00) -> ArchiveFormat.RAR5
            starts(head, 0x52, 0x61, 0x72, 0x21, 0x1A, 0x07, 0x00) -> ArchiveFormat.RAR4
            starts(head, 0x37, 0x7A, 0xBC, 0xAF, 0x27, 0x1C) -> ArchiveFormat.SEVEN_ZIP
            starts(head, 0x1F, 0x8B) -> if (n.endsWith(".tar.gz") || n.endsWith(".tgz")) ArchiveFormat.TAR_GZ else ArchiveFormat.GZIP
            starts(head, 0x42, 0x5A, 0x68) -> ArchiveFormat.BZIP2
            starts(head, 0xFD, 0x37, 0x7A, 0x58, 0x5A, 0x00) -> ArchiveFormat.XZ
            starts(head, 0x28, 0xB5, 0x2F, 0xFD) -> ArchiveFormat.ZSTD
            starts(head, 0x4C, 0x5A, 0x49, 0x50) -> ArchiveFormat.LZIP
            starts(head, 0x4D, 0x53, 0x43, 0x46) -> ArchiveFormat.CAB
            head.size >= 262 && String(head, 257, 5, Charsets.US_ASCII) == "ustar" -> ArchiveFormat.TAR
            n.endsWith(".tar") && head.size >= 512 -> ArchiveFormat.TAR
            else -> ArchiveFormat.UNKNOWN
        }
    }

    fun detect(file: File): ArchiveFormat {
        val head = ByteArray(minOf(file.length(), 512L).toInt())
        file.inputStream().use { var got = 0; while (got < head.size) { val r = it.read(head, got, head.size - got); if (r < 0) break; got += r } }
        return detect(head, file.name)
    }

    private val ARCHIVE_EXT = setOf("zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "xz", "zst", "cab", "jar", "001")

    fun looksLikeArchiveName(name: String): Boolean = name.substringAfterLast('.', "").lowercase() in ARCHIVE_EXT || MultipartSets.partOf(name) != null
}

/** One member of a multi-part set. [index] starts at 1; [recovery] marks .rev / .par2 volumes (B-0523). */
data class PartName(val base: String, val index: Int, val kind: Kind, val recovery: Boolean = false) {
    enum class Kind { RAR_PART, RAR_OLD, ZIP_SPLIT, NUMBERED, SEVEN_ZIP_NUMBERED, ZIP_NUMBERED }
}

data class PartSet(val base: String, val kind: PartName.Kind, val parts: List<String>, val missing: List<Int>, val recoveryVolumes: List<String>) {
    val complete: Boolean get() = missing.isEmpty() && parts.isNotEmpty()
    /** The file to open (first volume). */
    val first: String? get() = parts.firstOrNull()
}

/** Recognition and grouping of multi-part archives and split files (B-0511, B-0145, B-0147, A-0045, B-0524). */
object MultipartSets {
    private val RAR_PART = Regex("^(.*)\\.part(\\d{1,4})\\.rar$", RegexOption.IGNORE_CASE)
    private val RAR_OLD = Regex("^(.*)\\.r(\\d{2})$", RegexOption.IGNORE_CASE)
    private val RAR_FIRST = Regex("^(.*)\\.rar$", RegexOption.IGNORE_CASE)
    private val ZIP_SPLIT = Regex("^(.*)\\.z(\\d{2})$", RegexOption.IGNORE_CASE)
    private val NUMBERED = Regex("^(.*)\\.(\\d{3})$")
    private val REV = Regex("^(.*?)(?:\\.part\\d+)?\\.rev$", RegexOption.IGNORE_CASE)
    private val PAR2 = Regex("^(.*?)(?:\\.vol\\d+\\+\\d+)?\\.par2$", RegexOption.IGNORE_CASE)

    fun partOf(fileName: String): PartName? {
        REV.find(fileName)?.let { return PartName(it.groupValues[1], 0, PartName.Kind.RAR_PART, recovery = true) }
        PAR2.find(fileName)?.let { return PartName(it.groupValues[1], 0, PartName.Kind.NUMBERED, recovery = true) }
        RAR_PART.find(fileName)?.let { return PartName(it.groupValues[1], it.groupValues[2].toInt(), PartName.Kind.RAR_PART) }
        RAR_OLD.find(fileName)?.let { return PartName(it.groupValues[1], it.groupValues[2].toInt() + 2, PartName.Kind.RAR_OLD) }
        ZIP_SPLIT.find(fileName)?.let { return PartName(it.groupValues[1], it.groupValues[2].toInt(), PartName.Kind.ZIP_SPLIT) }
        NUMBERED.find(fileName)?.let {
            val base = it.groupValues[1]
            val idx = it.groupValues[2].toInt()
            if (idx == 0) return null
            val kind = when {
                base.endsWith(".7z", true) -> PartName.Kind.SEVEN_ZIP_NUMBERED
                base.endsWith(".zip", true) -> PartName.Kind.ZIP_NUMBERED
                else -> PartName.Kind.NUMBERED
            }
            return PartName(base, idx, kind)
        }
        return null
    }

    /** Groups file names into sets. For old-style RAR (.rar, .r00, …) and split ZIP (.z01 … .zip) the main file joins its set. */
    fun group(fileNames: Collection<String>): List<PartSet> {
        val byKey = LinkedHashMap<Pair<String, PartName.Kind>, MutableList<Pair<Int, String>>>()
        val recovery = HashMap<String, MutableList<String>>()
        val plain = ArrayList<String>()
        for (f in fileNames) {
            val p = partOf(f)
            when {
                p == null -> plain += f
                p.recovery -> recovery.getOrPut(p.base.lowercase()) { ArrayList() } += f
                else -> byKey.getOrPut(p.base.lowercase() to p.kind) { ArrayList() } += p.index to f
            }
        }
        for (f in plain) {
            val m = RAR_FIRST.find(f)
            if (m != null) byKey[m.groupValues[1].lowercase() to PartName.Kind.RAR_OLD]?.add(1 to f)
            if (f.endsWith(".zip", true)) {
                val list = byKey[f.dropLast(4).lowercase() to PartName.Kind.ZIP_SPLIT]
                list?.add(((list.maxOfOrNull { it.first } ?: 0) + 1) to f)
            }
        }
        return byKey.map { (key, list) ->
            val sorted = list.sortedBy { it.first }
            val have = sorted.map { it.first }.toSet()
            val start = if (key.second == PartName.Kind.RAR_OLD) 1 else minOf(1, sorted.first().first)
            val last = sorted.last().first
            val missing = (maxOf(1, start)..last).filter { it !in have }.toMutableList()
            if (key.second == PartName.Kind.ZIP_SPLIT && sorted.none { it.second.endsWith(".zip", true) }) missing += last + 1
            val display = sorted.first().second.let { partOf(it)?.base ?: it.substringBeforeLast('.') }
            PartSet(display, key.second, sorted.map { it.second }, missing, recovery[key.first] ?: emptyList())
        }
    }

    /**
     * File-name correction across split parts (B-0147): when most parts share one base name and a part differs
     * only by letter case, it is renamed to the majority spelling. Returns old name → new name.
     */
    fun correctNames(fileNames: Collection<String>): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        val parts = fileNames.mapNotNull { f -> partOf(f)?.takeIf { !it.recovery }?.let { f to it } }
        for ((_, members) in parts.groupBy { it.second.base.lowercase() to it.second.kind }) {
            val majority = members.groupingBy { it.second.base }.eachCount().maxByOrNull { it.value }!!.key
            for ((file, p) in members) if (p.base != majority) out[file] = majority + file.substring(p.base.length)
        }
        return out
    }
}
