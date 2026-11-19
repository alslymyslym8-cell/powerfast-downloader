package com.powerfast.core.inc2

import com.powerfast.core.TestSupport
import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.engine.VerifiedResume
import com.powerfast.core.journal.BlockHash
import com.powerfast.core.journal.Journal
import com.powerfast.core.journal.JournalState
import com.powerfast.core.journal.SegmentRecord
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.testserver.FaultServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.RandomAccessFile
import java.util.concurrent.TimeUnit
import java.util.zip.CRC32

/** R1a increment 2: verified resume (N-003) and the block ledger (N-004) against the fault server. */
@Timeout(value = 90, unit = TimeUnit.SECONDS)
class Inc2EngineTest {
    @TempDir lateinit var dir: File

    private class MemJournal : Journal {
        @Volatile var state: JournalState? = null
        val blocks = LinkedHashMap<Long, BlockHash>()
        override fun load() = state
        override fun commit(state: JournalState) { this.state = state }
        override fun clear() { state = null; blocks.clear() }
        override val supportsBlocks = true
        override fun commit(state: JournalState, newBlocks: List<BlockHash>) {
            this.state = state
            synchronized(blocks) { newBlocks.forEach { blocks[it.index] = it } }
        }
        override fun loadBlocks(): List<BlockHash> = synchronized(blocks) { blocks.values.toList() }
        override fun clearBlocks() = synchronized(blocks) { blocks.clear() }
    }

    private fun content(size: Long, version: Long = 1): ByteArray {
        val b = ByteArray(size.toInt())
        FaultServer.fill(42, b, b.size, 0, version)
        return b
    }

    private fun crc(b: ByteArray, from: Long, to: Long): Long = CRC32().apply { update(b, from.toInt(), (to - from).toInt()) }.value

    private fun transport() = OkHttpTransport(OkHttpClient(), readTimeoutMs = 5_000)

    @Test
    fun verifiedResumeAcceptsSameBytesAndRejectsOthers() {
        FaultServer().use { server ->
            val size = 2 * MIB + 77
            val bytes = content(size)
            val half = size / 2
            val records = listOf(
                SegmentRecord(0, half, 700_000, crc(bytes, 700_000 - SegmentRecord.TAIL_CHECK_BYTES, 700_000)),
                SegmentRecord(half, size, half + 300_000, crc(bytes, half + 300_000 - SegmentRecord.TAIL_CHECK_BYTES, half + 300_000)),
            )
            val t = transport()
            assertEquals(VerifiedResume.Outcome.Verified(2), VerifiedResume.verify(t, server.url("/f/a/$size?nofault"), size, records))
            // Same bytes, no validator at all (a mirror with another server): verified by content.
            assertEquals(VerifiedResume.Outcome.Verified(2), VerifiedResume.verify(t, server.url("/f/m/$size?nofault&novalidator=1"), size, records))
            // Different version of the file: never resumed.
            server.bumpVersion("v", size)
            assertTrue(VerifiedResume.verify(t, server.url("/f/v/$size?nofault"), size, records) is VerifiedResume.Outcome.Mismatch)
            // Different length: mismatch; ranges ignored: cannot verify.
            assertTrue(VerifiedResume.verify(t, server.url("/f/l/${size + 1}?nofault"), size, records) is VerifiedResume.Outcome.Mismatch)
            assertTrue(VerifiedResume.verify(t, server.url("/f/a/$size?nofault&ignorerange=1"), size, records) is VerifiedResume.Outcome.Unverifiable)
            // No progress: nothing to verify; progress without CRCs: unverifiable.
            assertEquals(VerifiedResume.Outcome.Verified(0), VerifiedResume.verify(t, server.url("/f/a/$size"), size, listOf(SegmentRecord(0, size, 0))))
            assertTrue(VerifiedResume.verify(t, server.url("/f/a/$size"), size, listOf(SegmentRecord(0, size, 10))) is VerifiedResume.Outcome.Unverifiable)
        }
    }

    @Test
    fun blockLedgerRecordsEveryBlockWithCorrectCrc() {
        FaultServer().use { server ->
            val size = 3 * MIB + 12_345
            val block = 256L * 1024
            val bytes = content(size)
            val j = MemJournal()
            val out = File(dir, "l.bin")
            val config = DownloadConfig(connections = 4, checkpointIntervalMs = 50, blockSize = block)
            val r = FileChannelStorage.open(out).use { SegmentedDownloader("t", server.url("/f/l/$size?nofault"), transport(), it, j, config).run() }
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            val blocks = j.loadBlocks().associateBy { it.index }
            val count = (size + block - 1) / block
            assertEquals((0 until count).toSet(), blocks.keys)
            for (i in 0 until count) {
                val from = i * block
                assertEquals(crc(bytes, from, minOf(from + block, size)), blocks[i]!!.crc, "block $i")
            }
        }
    }

    @Test
    fun blockLedgerCatchesCorruptedBlockOnResume() {
        FaultServer().use { server ->
            val size = 4 * MIB
            val block = 256L * 1024
            val url = server.url("/f/c/$size?nofault&rate=${400 * 1024}")
            val j = MemJournal()
            val out = File(dir, "c.bin")
            val config = DownloadConfig(connections = 4, checkpointIntervalMs = 100, blockSize = block, speedFloorBytesPerSec = 0)
            val first = FileChannelStorage.open(out).use { storage ->
                val holder = arrayOfNulls<SegmentedDownloader>(1)
                val d = SegmentedDownloader("t", url, transport(), storage, j, config, object : DownloadListener {
                    override fun onProgress(committedOrWritten: Long, total: Long) {
                        if (committedOrWritten >= 2 * MIB) holder[0]?.pause()
                    }
                })
                holder[0] = d
                d.run()
            }
            assertEquals(DownloadStatus.PAUSED, first.status, first.message)
            val recorded = j.loadBlocks()
            assertTrue(recorded.isNotEmpty())
            val victim = recorded.filter { it.seq == recorded.maxOf { b -> b.seq } }.first()
            RandomAccessFile(out, "rw").use { raf ->
                val pos = victim.index * block + 10
                raf.seek(pos)
                val b = raf.read()
                raf.seek(pos)
                raf.write(b xor 0xFF)
            }
            val second = FileChannelStorage.open(out).use { storage ->
                val d = SegmentedDownloader("t", url, transport(), storage, j, config)
                val res = d.run()
                assertTrue(d.ledgerMismatches >= 1, "the corrupted block was not detected")
                res
            }
            assertEquals(DownloadStatus.COMPLETE, second.status, second.message)
            assertEquals(TestSupport.expected(size), TestSupport.sha256(out))
        }
    }
}
