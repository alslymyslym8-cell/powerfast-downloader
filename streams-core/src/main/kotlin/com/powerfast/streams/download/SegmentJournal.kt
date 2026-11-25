package com.powerfast.streams.download

import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.util.zip.CRC32

/**
 * Resume journal of a stream job (ADR-004 spirit: durable before acknowledged). Append-only text file:
 *
 * ```
 * PFSJ1 <plan fingerprint>
 * D <track> <part> <size> <crc32>|<line crc>     part downloaded to its own file and synced
 * A <track> <part> <offset>|<line crc>           parts 0..part appended to the track file, which is <offset> bytes and synced
 * ```
 * Each line carries its own CRC32; a torn or damaged tail is cut off on [open]. A different fingerprint
 * (the playlist changed) starts the job afresh.
 */
class SegmentJournal private constructor(private val file: File, val state: State) {
    data class Done(val size: Long, val crc: Long)

    class State {
        /** track → part → downloaded part. */
        val downloaded = HashMap<Int, HashMap<Int, Done>>()

        /** track → (last appended part, track file length after it). */
        val appended = HashMap<Int, Pair<Int, Long>>()

        fun appendedUpTo(track: Int): Int = appended[track]?.first ?: -1
        fun appendedBytes(track: Int): Long = appended[track]?.second ?: 0L
    }

    @Synchronized
    fun recordDownloaded(track: Int, part: Int, size: Long, crc: Long) {
        append("D $track $part $size ${java.lang.Long.toHexString(crc)}")
        state.downloaded.getOrPut(track) { HashMap() }[part] = Done(size, crc)
    }

    @Synchronized
    fun recordAppended(track: Int, part: Int, offset: Long) {
        append("A $track $part $offset")
        state.appended[track] = part to offset
        state.downloaded[track]?.remove(part)
    }

    private fun append(body: String) {
        val line = "$body|${java.lang.Long.toHexString(crc(body))}\n"
        FileOutputStream(file, true).use { out ->
            out.write(line.toByteArray(Charsets.US_ASCII))
            out.fd.sync()
        }
    }

    fun delete() {
        file.delete()
    }

    companion object {
        private const val MAGIC = "PFSJ1"

        private fun crc(s: String): Long = CRC32().apply { update(s.toByteArray(Charsets.US_ASCII)) }.value

        /** Opens (or starts) the journal for [fingerprint]; a journal of another plan is discarded. */
        fun open(file: File, fingerprint: String): SegmentJournal {
            file.parentFile?.mkdirs()
            val state = State()
            var goodLength = 0L
            var valid = false
            if (file.isFile) {
                val bytes = file.readBytes()
                var pos = 0
                var first = true
                while (pos < bytes.size) {
                    var nl = pos
                    while (nl < bytes.size && bytes[nl] != '\n'.code.toByte()) nl++
                    if (nl >= bytes.size) nl = -1
                    if (nl < 0) break // torn tail
                    val line = String(bytes, pos, nl - pos, Charsets.US_ASCII)
                    if (first) {
                        if (line != "$MAGIC $fingerprint") break
                        valid = true
                        first = false
                    } else {
                        val body = line.substringBeforeLast('|', "")
                        val c = line.substringAfterLast('|', "").toLongOrNull(16)
                        if (body.isEmpty() || c != crc(body) || !apply(state, body)) break
                    }
                    pos = nl + 1
                    goodLength = pos.toLong()
                }
            }
            if (!valid) {
                file.writeText("$MAGIC $fingerprint\n", Charsets.US_ASCII)
                FileOutputStream(file, true).use { it.fd.sync() }
                return SegmentJournal(file, State())
            }
            if (goodLength < file.length()) RandomAccessFile(file, "rw").use { it.setLength(goodLength); it.fd.sync() }
            return SegmentJournal(file, state)
        }

        private fun apply(s: State, body: String): Boolean {
            val f = body.split(' ')
            return when (f.firstOrNull()) {
                "D" -> {
                    if (f.size != 5) return false
                    val t = f[1].toIntOrNull() ?: return false
                    val p = f[2].toIntOrNull() ?: return false
                    val size = f[3].toLongOrNull() ?: return false
                    val c = f[4].toLongOrNull(16) ?: return false
                    s.downloaded.getOrPut(t) { HashMap() }[p] = Done(size, c)
                    true
                }
                "A" -> {
                    if (f.size != 4) return false
                    val t = f[1].toIntOrNull() ?: return false
                    val p = f[2].toIntOrNull() ?: return false
                    val off = f[3].toLongOrNull() ?: return false
                    s.appended[t] = p to off
                    s.downloaded[t]?.keys?.removeIf { it <= p }
                    true
                }
                else -> false
            }
        }
    }
}
