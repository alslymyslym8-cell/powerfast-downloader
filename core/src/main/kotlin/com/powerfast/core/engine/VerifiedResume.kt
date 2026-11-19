package com.powerfast.core.engine

import com.powerfast.core.journal.SegmentRecord
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportRequest
import java.io.IOException
import java.util.zip.CRC32

/**
 * Verified resume (N-003): before a partial download continues from a DIFFERENT source — a mirror or a
 * refreshed (replacement) link whose validator is not the journal's — the last committed bytes of every
 * segment are fetched from the new source (no If-Range) and their CRC32 compared with the tail CRC the
 * journal recorded at commit time (ADR-004 rule 5). Only if every checked tail matches (and the length is the
 * same) may the transfer continue; anything else means "different file": never resume blindly.
 */
object VerifiedResume {
    sealed class Outcome {
        data class Verified(val checkedSegments: Int) : Outcome()
        data class Mismatch(val segment: Int, val why: String) : Outcome()
        data class Unverifiable(val why: String) : Outcome()
    }

    /** Segments with progress and a recorded tail CRC, at most [maxChecks] (spread over the file). */
    fun checkable(records: List<SegmentRecord>, maxChecks: Int = 16): List<Int> {
        val idx = records.indices.filter { records[it].committed > records[it].start && records[it].tailCrc != SegmentRecord.NO_CRC }
        if (idx.size <= maxChecks) return idx
        val step = idx.size.toDouble() / maxChecks
        return (0 until maxChecks).map { idx[(it * step).toInt()] }.distinct()
    }

    fun verify(transport: Transport, url: String, totalSize: Long, records: List<SegmentRecord>, maxChecks: Int = 16): Outcome {
        val withProgress = records.count { it.committed > it.start }
        if (withProgress == 0) return Outcome.Verified(0) // nothing written yet: nothing to mix
        val toCheck = checkable(records, maxChecks)
        if (toCheck.isEmpty()) return Outcome.Unverifiable("no tail checksums in the journal")
        for (i in toCheck) {
            val r = records[i]
            val from = r.tailStart
            val toExclusive = r.committed
            val call = transport.newCall(TransportRequest(url = url, rangeStart = from, rangeEndInclusive = toExclusive - 1, segmentIndex = -1))
            try {
                call.execute().use { resp ->
                    if (resp.code != 206) return Outcome.Unverifiable("HTTP ${resp.code} to a range request")
                    val cr = ContentRange.parse(resp.header("Content-Range")) ?: return Outcome.Unverifiable("no Content-Range")
                    if (cr.start != from) return Outcome.Unverifiable("Content-Range starts at ${cr.start}, not $from")
                    if (cr.total >= 0 && cr.total != totalSize) return Outcome.Mismatch(i, "length ${cr.total} != $totalSize")
                    val crc = CRC32()
                    val buf = ByteArray(16 * 1024)
                    var left = toExclusive - from
                    while (left > 0) {
                        val n = resp.body.read(buf, 0, minOf(buf.size.toLong(), left).toInt())
                        if (n < 0) return Outcome.Unverifiable("short body while verifying segment $i")
                        crc.update(buf, 0, n)
                        left -= n
                    }
                    if (crc.value != r.tailCrc) return Outcome.Mismatch(i, "bytes before offset $toExclusive differ")
                }
            } catch (e: IOException) {
                return Outcome.Unverifiable(e.message ?: e.javaClass.simpleName)
            }
        }
        return Outcome.Verified(toCheck.size)
    }
}
