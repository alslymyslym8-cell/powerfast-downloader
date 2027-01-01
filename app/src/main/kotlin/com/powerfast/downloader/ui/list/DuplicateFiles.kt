package com.powerfast.downloader.ui.list

import java.io.InputStream
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

internal data class LibraryFile(val id: Long, val name: String, val bytes: Long)
internal data class DuplicateReport(val groups: List<List<LibraryFile>>, val skipped: Int) {
    val extraBytes: Long get() = groups.sumOf { it.first().bytes * (it.size - 1) }
}

/** Hash only same-sized candidates, then compare their full contents. Never treat two references to one URI as copies. */
internal suspend fun findDuplicates(
    files: List<LibraryFile>,
    resolve: suspend (Long) -> String?,
    progress: (Int, Int) -> Unit = { _, _ -> },
    open: (String) -> InputStream?,
): DuplicateReport {
    val groups = mutableListOf<List<LibraryFile>>()
    val seen = mutableSetOf<String>()
    var skipped = 0
    val context = currentCoroutineContext()
    val buffer = ByteArray(64 * 1024)
    val other = ByteArray(buffer.size)
    val digest = MessageDigest.getInstance("SHA-256")
    fun readChunk(stream: InputStream, bytes: ByteArray): Int {
        var used = 0
        while (used < bytes.size) {
            context.ensureActive()
            val count = stream.read(bytes, used, bytes.size - used)
            if (count < 0) break
            if (count == 0) throw java.io.IOException("Stalled provider")
            used += count
        }
        return used
    }
    fun fingerprint(uri: String, expected: Long): List<Byte> {
        digest.reset()
        var length = 0L
        requireNotNull(open(uri)).use { source ->
            while (true) {
                val count = readChunk(source, buffer)
                if (count == 0) break
                length += count
                digest.update(buffer, 0, count)
            }
        }
        require(length == expected)
        return digest.digest().toList()
    }
    fun equal(first: String, second: String, expected: Long): Boolean {
        requireNotNull(open(first)).use { a ->
            requireNotNull(open(second)).use { b ->
                var length = 0L
                while (true) {
                    val n = readChunk(a, buffer)
                    if (n != readChunk(b, other)) return false
                    if (n == 0) return length == expected
                    if (n == buffer.size) {
                        if (!buffer.contentEquals(other)) return false
                    } else {
                        for (i in 0 until n) if (buffer[i] != other[i]) return false
                    }
                    length += n
                }
            }
        }
    }
    val bySize = files.groupBy { it.bytes }.filterValues { it.size > 1 }
    val total = bySize.values.sumOf { it.size }
    var scanned = 0
    for ((size, candidates) in bySize) {
        val byDigest = mutableMapOf<List<Byte>, MutableList<Pair<String, LibraryFile>>>()
        for (file in candidates) {
            context.ensureActive()
            progress(++scanned, total)
            try {
                val uri = requireNotNull(resolve(file.id))
                if (!seen.add(uri)) continue
                val matches = byDigest.getOrPut(fingerprint(uri, size)) { mutableListOf() }
                if (matches.isEmpty() || equal(matches.first().first, uri, size)) {
                    matches += uri to file
                } else {
                    skipped++
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                skipped++
            }
        }
        byDigest.values.filter { it.size > 1 }.forEach { group -> groups += group.map { it.second } }
    }
    return DuplicateReport(groups.sortedByDescending { it.first().bytes * (it.size - 1) }, skipped)
}
