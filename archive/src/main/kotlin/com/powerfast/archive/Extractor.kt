package com.powerfast.archive

import com.powerfast.r3.common.Glob
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.zip.GZIPInputStream

enum class OverwritePolicy { SKIP, OVERWRITE, RENAME }

data class ExtractOptions(
    val limits: ArchiveLimits = ArchiveLimits(),
    val overwrite: OverwritePolicy = OverwritePolicy.RENAME,
    /** Wildcards of entries that are never unpacked (B-0517), matched against the entry's file name and full path. */
    val skipPatterns: List<String> = emptyList(),
    /** Sub-folder under the destination; `{archive}` = archive name without extension, `{ext}` its extension (B-0515). Empty = none. */
    val subfolderPattern: String = "{archive}",
    /** Unpack archives found inside the archive, up to [ArchiveLimits.maxNesting] levels (B-0516). */
    val deep: Boolean = false,
    /** After a fully successful extraction the caller may delete [ExtractResult.sourceFiles] (B-0514). */
    val deleteArchiveAfter: Boolean = false,
)

data class ExtractResult(
    val status: Status,
    val files: List<File> = emptyList(),
    val bytes: Long = 0,
    val skipped: List<String> = emptyList(),
    val warnings: List<String> = emptyList(),
    val message: String? = null,
    /** Set when a password from the list opened the archive (the caller may remember it; never log it). */
    val passwordUsed: String? = null,
    val sourceFiles: List<File> = emptyList(),
    val deletedSources: List<File> = emptyList(),
) {
    enum class Status { OK, PASSWORD_REQUIRED, WRONG_PASSWORD, UNSUPPORTED_FORMAT, UNSAFE, CORRUPT, INCOMPLETE_SET, CANCELLED, IO_ERROR }
    override fun toString(): String = "ExtractResult($status, files=${files.size}, bytes=$bytes, skipped=${skipped.size}, message=$message)"
}

fun interface ExtractProgress {
    /** [entry] is the current entry name; return false to cancel. */
    fun onProgress(entry: String, bytesDone: Long, bytesTotal: Long): Boolean
}

/**
 * Unpacks ZIP, TAR, GZIP and TAR.GZ into a folder. Extracted files are plain data: nothing is opened,
 * executed, or given an executable bit. On any refusal or error the files written by this call are removed.
 */
class Extractor(private val options: ExtractOptions = ExtractOptions()) {
    private val skipRegexes = options.skipPatterns.filter { it.isNotBlank() }.map { Glob.toRegex(it.trim()) }

    private class Run(val limits: ArchiveLimits, val progress: ExtractProgress?) {
        val written = ArrayList<File>()
        val createdDirs = ArrayList<File>()
        val skipped = ArrayList<String>()
        val warnings = ArrayList<String>()
        var entries = 0
        var bytes = 0L
        var total = 0L
        class Cancelled : IOException("cancelled")

        fun countEntry() {
            if (++entries > limits.maxEntries) throw ArchiveSafetyException(ArchiveSafetyException.Reason.TOO_MANY_ENTRIES, "more than ${limits.maxEntries} entries")
        }
    }

    fun subfolderFor(archiveName: String): String {
        if (options.subfolderPattern.isBlank()) return ""
        val part = MultipartSets.partOf(archiveName)
        var base = part?.base ?: archiveName
        var ext = ""
        for (suffix in listOf(".tar.gz", ".tgz", ".zip", ".tar", ".gz", ".rar", ".7z")) {
            if (base.lowercase().endsWith(suffix)) { ext = suffix.substring(1); base = base.dropLast(suffix.length); break }
        }
        val name = options.subfolderPattern.replace("{archive}", base).replace("{ext}", ext)
        return PathSafety.segments(name, options.limits).joinToString("/")
    }

    /** Lists a ZIP without unpacking (B-0108 preview). */
    fun listZip(src: RandomRead): List<ZipEntryInfo> = ZipDirectory.read(src, options.limits)

    fun extract(archive: File, destRoot: File, passwords: List<String> = emptyList(), progress: ExtractProgress? = null): ExtractResult {
        val run = Run(options.limits, progress)
        val sources = listOf(archive)
        return try {
            val sub = subfolderFor(archive.name)
            val dest = if (sub.isEmpty()) destRoot else File(destRoot, sub)
            val used = extractInto(archive, dest, passwords, run, 0)
            val deleted = ArrayList<File>()
            if (options.deleteArchiveAfter) for (s in sources) if (s.delete()) deleted += s
            ExtractResult(ExtractResult.Status.OK, run.written, run.bytes, run.skipped, run.warnings, null, used, sources, deleted)
        } catch (e: Exception) {
            run.written.forEach { it.delete() }
            run.createdDirs.asReversed().forEach { it.delete() }
            val status = when (e) {
                is PasswordRequiredException -> ExtractResult.Status.PASSWORD_REQUIRED
                is WrongPasswordException -> ExtractResult.Status.WRONG_PASSWORD
                is Run.Cancelled -> ExtractResult.Status.CANCELLED
                is ArchiveSafetyException -> when (e.reason) {
                    ArchiveSafetyException.Reason.UNSUPPORTED -> ExtractResult.Status.UNSUPPORTED_FORMAT
                    ArchiveSafetyException.Reason.CORRUPT -> ExtractResult.Status.CORRUPT
                    else -> ExtractResult.Status.UNSAFE
                }
                is java.util.zip.ZipException, is java.io.EOFException -> ExtractResult.Status.CORRUPT
                is IOException -> ExtractResult.Status.IO_ERROR
                else -> throw e
            }
            ExtractResult(status, emptyList(), 0, run.skipped, run.warnings, e.message, null, sources)
        }
    }

    private fun extractInto(archive: File, dest: File, passwords: List<String>, run: Run, depth: Int): String? {
        if (depth > options.limits.maxNesting) throw ArchiveSafetyException(ArchiveSafetyException.Reason.NESTING, "archives nested deeper than ${options.limits.maxNesting}")
        val format = ArchiveFormats.detect(archive)
        var used: String? = null
        val before = run.written.size
        when (format) {
            ArchiveFormat.ZIP -> used = unzip(archive, dest, passwords, run)
            ArchiveFormat.TAR -> archive.inputStream().buffered().use { untar(it, archive.length(), dest, run) }
            ArchiveFormat.TAR_GZ -> archive.inputStream().buffered().use { raw ->
                val counter = CountingInput(raw)
                untar(GZIPInputStream(counter, 32 * 1024), archive.length(), dest, run, counter)
            }
            ArchiveFormat.GZIP -> archive.inputStream().buffered().use { raw ->
                val counter = CountingInput(raw)
                val name = archive.name.let { if (it.lowercase().endsWith(".gz")) it.dropLast(3) else "$it.out" }
                val target = target(dest, name, run) ?: return@use
                writeFile(GZIPInputStream(counter, 32 * 1024), target, name, run) { counter.count }
            }
            else -> throw ArchiveSafetyException(ArchiveSafetyException.Reason.UNSUPPORTED,
                if (format == ArchiveFormat.UNKNOWN) "not a known archive format" else "${format.name} archives are recognised but cannot be unpacked in this version")
        }
        if (options.deep) {
            val inner = run.written.subList(before, run.written.size).toList().filter { ArchiveFormats.looksLikeArchiveName(it.name) && ArchiveFormats.detect(it).extractable }
            for (f in inner) {
                val sub = File(f.parentFile, PathSafety.segments(f.name.substringBeforeLast('.') + "_extracted", options.limits).last())
                extractInto(f, sub, passwords, run, depth + 1)
                if (f.delete()) run.written.remove(f)
            }
        }
        return used
    }

    private fun shouldSkip(entryName: String): Boolean {
        val leaf = entryName.replace('\\', '/').trimEnd('/').substringAfterLast('/')
        return skipRegexes.any { it.matches(leaf) || it.matches(entryName) }
    }

    /** Destination for an entry, or null when it is skipped by pattern or by the overwrite policy. */
    private fun target(dest: File, entryName: String, run: Run): File? {
        if (shouldSkip(entryName)) { run.skipped += entryName; return null }
        var f = PathSafety.resolve(dest, entryName, options.limits)
        if (f.exists()) {
            when (options.overwrite) {
                OverwritePolicy.SKIP -> { run.skipped += entryName; return null }
                OverwritePolicy.OVERWRITE -> if (f.isDirectory) throw IOException("a folder is in the way of ${f.name}")
                OverwritePolicy.RENAME -> {
                    val base = f.name.substringBeforeLast('.', f.name)
                    val ext = if (f.name.contains('.') && f.name.lastIndexOf('.') > 0) "." + f.name.substringAfterLast('.') else ""
                    var i = 1
                    while (f.exists()) { f = File(f.parentFile, "$base ($i)$ext"); i++ }
                }
            }
        }
        mkdirs(f.parentFile, run)
        return f
    }

    private fun mkdirs(dir: File, run: Run) {
        val missing = ArrayList<File>()
        var d: File? = dir
        while (d != null && !d.exists()) { missing += d; d = d.parentFile }
        if (!dir.isDirectory && !dir.mkdirs() && !dir.isDirectory) throw IOException("cannot create folder ${dir.name}")
        run.createdDirs += missing.asReversed()
    }

    private fun writeFile(input: InputStream, target: File, entryName: String, run: Run, consumed: () -> Long) {
        val tmp = File(target.parentFile, target.name + ".pfpart")
        run.written += tmp
        var entryBytes = 0L
        tmp.outputStream().use { out ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                entryBytes += n
                run.bytes += n
                if (entryBytes > options.limits.maxEntryBytes) throw ArchiveSafetyException(ArchiveSafetyException.Reason.TOO_LARGE, "entry larger than the limit")
                if (run.bytes > options.limits.maxTotalBytes) throw ArchiveSafetyException(ArchiveSafetyException.Reason.TOO_LARGE, "archive unpacks to more than the limit")
                options.limits.checkRatio(run.bytes, consumed())
                out.write(buf, 0, n)
                if (run.progress != null && !run.progress.onProgress(entryName, run.bytes, run.total)) throw Run.Cancelled()
            }
        }
        if (target.exists() && !target.delete()) throw IOException("cannot replace ${target.name}")
        if (!tmp.renameTo(target)) throw IOException("cannot finish ${target.name}")
        run.written[run.written.indexOf(tmp)] = target
    }

    private fun unzip(archive: File, dest: File, passwords: List<String>, run: Run): String? {
        FileRandomRead(archive).use { src ->
            val entries = ZipDirectory.read(src, options.limits)
            val declared = entries.sumOf { it.size }
            if (declared > options.limits.maxTotalBytes) throw ArchiveSafetyException(ArchiveSafetyException.Reason.TOO_LARGE, "archive declares more than the size limit")
            run.total += declared
            val encrypted = entries.filter { it.isEncrypted && !it.isDirectory }
            var password: String? = null
            if (encrypted.isNotEmpty()) {
                if (passwords.isEmpty()) throw PasswordRequiredException()
                // Auto-try (B-0513): the smallest encrypted entry is decoded to /dev/null with each candidate.
                val probe = encrypted.minByOrNull { it.compressedSize }!!
                password = passwords.firstOrNull { pw ->
                    try {
                        ZipEntryReader.open(src, probe, pw).use { s ->
                            val buf = ByteArray(32 * 1024); var total = 0L
                            while (true) { val n = s.read(buf); if (n < 0) break; total += n; options.limits.checkRatio(total, probe.compressedSize) }
                        }
                        true
                    } catch (_: WrongPasswordException) { false } catch (e: ArchiveSafetyException) { if (e.reason == ArchiveSafetyException.Reason.CORRUPT) false else throw e } catch (_: java.util.zip.ZipException) { false }
                } ?: throw WrongPasswordException()
            }
            var consumed = 0L
            for (e in entries) {
                run.countEntry()
                if (e.isSymlink) { run.warnings += "link not created: ${e.name}"; run.skipped += e.name; continue }
                if (e.isDirectory) {
                    if (!shouldSkip(e.name)) mkdirs(PathSafety.resolve(dest, e.name, options.limits), run)
                    continue
                }
                val target = target(dest, e.name, run) ?: continue
                consumed += e.compressedSize
                val c = consumed
                ZipEntryReader.open(src, e, password).use { writeFile(it, target, e.name, run) { c } }
            }
            return password
        }
    }

    private fun untar(input: InputStream, archiveSize: Long, dest: File, run: Run, counter: CountingInput? = null) {
        val tar = TarReader(input)
        if (counter == null) run.total += archiveSize
        var consumed = 0L
        while (true) {
            val e = tar.next() ?: break
            run.countEntry()
            when {
                e.isDirectory -> if (!shouldSkip(e.name)) mkdirs(PathSafety.resolve(dest, e.name, options.limits), run)
                e.isLinkOrSpecial -> { run.warnings += "link or special file not created: ${e.name}"; run.skipped += e.name }
                e.isFile -> {
                    val target = target(dest, e.name, run) ?: continue
                    consumed += e.size + 512
                    val c = consumed
                    writeFile(tar.data(), target, e.name, run) { counter?.count ?: c }
                }
                else -> { run.skipped += e.name }
            }
        }
    }

    private class CountingInput(private val inner: InputStream) : InputStream() {
        var count = 0L
        override fun read(): Int { val v = inner.read(); if (v >= 0) count++; return v }
        override fun read(b: ByteArray, off: Int, len: Int): Int { val n = inner.read(b, off, len); if (n > 0) count += n; return n }
        override fun close() = inner.close()
    }
}
