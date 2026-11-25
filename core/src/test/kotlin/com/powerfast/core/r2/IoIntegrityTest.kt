package com.powerfast.core.r2

import com.powerfast.core.r2.integrity.CorruptionPolicy
import com.powerfast.core.r2.integrity.DigestHeaders
import com.powerfast.core.r2.integrity.HashCheckOnly
import com.powerfast.core.r2.integrity.Hex
import com.powerfast.core.r2.integrity.PieceCheck
import com.powerfast.core.r2.integrity.StreamingChecksum
import com.powerfast.core.r2.io.AllocationMode
import com.powerfast.core.r2.io.DiskError
import com.powerfast.core.r2.io.DiskErrors
import com.powerfast.core.r2.io.DiskException
import com.powerfast.core.r2.io.FileAllocator
import com.powerfast.core.r2.io.IoOptions
import com.powerfast.core.r2.io.MappedFileWriter
import com.powerfast.core.r2.io.TimeLimit
import com.powerfast.core.r2.io.WriteCache
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.util.Base64

class IoIntegrityTest {
    private fun bytes(n: Int, seed: Int = 1): ByteArray = ByteArray(n) { ((it * 31 + seed) and 0xff).toByte() }

    private fun sha256(b: ByteArray) = Hex.of(MessageDigest.getInstance("SHA-256").digest(b))

    @Test
    fun optionsAreClamped() {
        val o = IoOptions(connectTimeoutMs = 1, ioTimeoutMs = Long.MAX_VALUE, writeBufferBytes = 1, diskCacheBytes = -5, socketReceiveBufferBytes = -1).normalized()
        assertEquals(1_000L, o.connectTimeoutMs); assertEquals(600_000L, o.ioTimeoutMs); assertEquals(4096, o.writeBufferBytes)
        assertEquals(0L, o.diskCacheBytes); assertEquals(0, o.socketReceiveBufferBytes)
    }

    @Test
    fun timeLimitCountsOnlyActiveTime() {
        val t = TimeLimit(10_000)
        t.start(0); t.stop(4_000)
        assertFalse(t.expired(100_000))
        t.start(100_000)
        assertEquals(6_000L, t.remainingMs(100_000))
        assertFalse(t.expired(105_999)); assertTrue(t.expired(106_000))
        assertNull(TimeLimit(0).remainingMs(5)); assertFalse(TimeLimit(0).expired(Long.MAX_VALUE / 2))
    }

    @Test
    fun allocationModes(@TempDir dir: File) {
        val a = File(dir, "a.bin")
        assertEquals(0L, FileAllocator.allocate(a, 5000, AllocationMode.NONE).length)
        assertEquals(5000L, FileAllocator.allocate(a, 5000, AllocationMode.SPARSE).length)
        assertEquals(5000L, a.length())
        assertEquals(AllocationMode.SPARSE, FileAllocator.allocate(File(dir, "f.bin"), 100, AllocationMode.FALLOCATE).mode)
        // PREALLOCATE keeps resumed bytes
        val p = File(dir, "p.bin")
        p.writeBytes(bytes(1000))
        val r = FileAllocator.allocate(p, 3_000_000, AllocationMode.PREALLOCATE, keepBytes = 1000)
        assertEquals(AllocationMode.PREALLOCATE, r.mode); assertEquals(3_000_000L, p.length())
        val got = p.readBytes()
        assertTrue(got.copyOfRange(0, 1000).contentEquals(bytes(1000)))
        assertTrue(got.copyOfRange(1000, got.size).all { it == 0.toByte() })
        val stopped = FileAllocator.allocate(File(dir, "s.bin"), 3_000_000, AllocationMode.PREALLOCATE, shouldStop = { true })
        assertEquals(AllocationMode.SPARSE, stopped.mode)
        val e = assertThrows<DiskException> { FileAllocator.allocate(File(File(dir, "missing"), "x.bin"), 10, AllocationMode.SPARSE) }
        assertEquals(DiskError.MISSING_FOLDER, e.kind)
    }

    @Test
    fun diskErrorClassesAndActions() {
        assertEquals(DiskError.NO_SPACE, DiskErrors.classify(java.io.IOException("write failed: ENOSPC (No space left on device)")))
        assertEquals(DiskError.READ_ONLY, DiskErrors.classify(java.io.IOException("EROFS (Read-only file system)")))
        assertEquals(DiskError.PERMISSION, DiskErrors.classify(java.io.IOException("open failed: EACCES (Permission denied)")))
        assertEquals(DiskError.MISSING_FOLDER, DiskErrors.classify(java.io.FileNotFoundException("x")))
        assertEquals(DiskError.IO, DiskErrors.classify(java.io.IOException("EIO")))
        assertEquals(DiskErrors.Action.PAUSE_LOW_SPACE, DiskErrors.action(DiskError.NO_SPACE, false))
        assertEquals(DiskErrors.Action.RECREATE_FOLDER_AND_RETRY, DiskErrors.action(DiskError.MISSING_FOLDER, false))
        assertEquals(DiskErrors.Action.ASK_NEW_FOLDER, DiskErrors.action(DiskError.MISSING_FOLDER, true))
        assertEquals(DiskErrors.Action.FAIL, DiskErrors.action(DiskError.IO, false))
    }

    @Test
    fun writeCacheJoinsAndFlushes() {
        val writes = ArrayList<Pair<Long, Int>>()
        val out = ByteArray(300)
        val c = WriteCache(1000) { off, data, len -> writes += off to len; System.arraycopy(data, 0, out, off.toInt(), len) }
        val src = bytes(300)
        c.write(200, src, 200, 100); c.write(0, src, 0, 100); c.write(100, src, 100, 100)
        assertEquals(300L, c.heldBytes); assertTrue(writes.isEmpty())
        c.flush()
        assertEquals(listOf(0L to 300), writes); assertTrue(out.contentEquals(src)); assertEquals(0L, c.heldBytes)
        // auto flush at capacity, and write-through when capacity is 0
        val n = ArrayList<Long>()
        val small = WriteCache(150) { off, _, _ -> n += off }
        small.write(0, src, 0, 100); assertTrue(n.isEmpty()); small.write(500, src, 0, 100); assertEquals(listOf(0L, 500L), n)
        val through = ArrayList<Int>()
        WriteCache(0) { _, d, len -> through += len; assertEquals(src[10], d[0]) }.write(5, src, 10, 20)
        assertEquals(listOf(20), through)
    }

    @Test
    fun mappedWriterCrossesWindows(@TempDir dir: File) {
        val f = File(dir, "m.bin")
        val data = bytes(10_000)
        MappedFileWriter(f, 10_000, windowBytes = 4096).use { w ->
            w.write(5000, data, 5000, 5000)
            w.write(0, data, 0, 5000)
            w.force()
        }
        assertTrue(f.readBytes().contentEquals(data))
    }

    @Test
    fun pieceCheckFindsAndPlansRepair(@TempDir dir: File) {
        val f = File(dir, "p.bin")
        val data = bytes(10 * 1024 + 100)
        f.writeBytes(data)
        val hashes = PieceCheck.compute(f, "sha-256", 1024)
        assertEquals(11, hashes.hashes.size)
        assertEquals(sha256(data.copyOfRange(0, 1024)), hashes.hashes[0])
        assertEquals(sha256(data.copyOfRange(10 * 1024, data.size)), hashes.hashes[10])
        assertTrue(PieceCheck.verify(f, hashes).ok)
        RandomAccessFile(f, "rw").use { it.seek(2048 + 5); it.write(0x55); it.seek(3072); it.write(0x56); it.seek(9 * 1024L); it.write(0x57) }
        val rep = PieceCheck.verify(f, hashes)
        assertEquals(listOf(2, 3, 9), rep.badPieces)
        assertEquals(listOf(PieceCheck.ByteRange(2048, 4096), PieceCheck.ByteRange(9216, 10240)), PieceCheck.repairRanges(rep.badPieces, 1024, f.length()))
        assertEquals(listOf(9), PieceCheck.verify(f, hashes, onlyPieces = setOf(0, 9)).badPieces)
        // a truncated file: missing pieces are bad
        RandomAccessFile(f, "rw").use { it.setLength(5 * 1024L) }
        assertEquals(listOf(2, 3, 5, 6, 7, 8, 9, 10), PieceCheck.verify(f, hashes).badPieces)
        assertEquals(listOf(PieceCheck.ByteRange(10240, 10340)), PieceCheck.repairRanges(listOf(10, 11), 1024, 10340))
    }

    @Test
    fun streamingChecksum() {
        val data = bytes(5000)
        val s = StreamingChecksum("sha256")
        s.update(0, data, 0, 2000); s.update(2000, data, 2000, 3000)
        assertEquals(sha256(data), s.finish())
        val bad = StreamingChecksum("SHA-256")
        bad.update(0, data, 0, 10); bad.update(500, data, 500, 10)
        assertFalse(bad.valid); assertNull(bad.finish())
        assertThrows<IllegalArgumentException> { StreamingChecksum("crc99") }
    }

    @Test
    fun hashCheckOnly(@TempDir dir: File) {
        val f = File(dir, "h.bin")
        val data = bytes(70_000)
        f.writeBytes(data)
        assertEquals(HashCheckOnly.Outcome.MATCH, HashCheckOnly.check(f, "sha256:" + sha256(data).uppercase()).outcome)
        val mm = HashCheckOnly.check(f, "sha-256=" + sha256(bytes(5)))
        assertEquals(HashCheckOnly.Outcome.MISMATCH, mm.outcome); assertEquals(sha256(data), mm.actual)
        assertEquals(HashCheckOnly.Outcome.FILE_MISSING, HashCheckOnly.check(File(dir, "none"), "md5:" + "0".repeat(32)).outcome)
        assertEquals(HashCheckOnly.Outcome.BAD_CHECKSUM_SPEC, HashCheckOnly.check(f, "sha256:xyz").outcome)
        assertEquals(HashCheckOnly.Outcome.BAD_CHECKSUM_SPEC, HashCheckOnly.check(f, "nohash").outcome)
        val md5 = Hex.of(MessageDigest.getInstance("MD5").digest(data))
        assertTrue(HashCheckOnly.check(f, "md5:$md5").weakAlgorithm)
    }

    @Test
    fun digestHeaders() {
        val raw = MessageDigest.getInstance("SHA-256").digest(bytes(10))
        val b64 = Base64.getEncoder().encodeToString(raw)
        val md5 = Base64.getEncoder().encodeToString(MessageDigest.getInstance("MD5").digest(bytes(10)))
        assertEquals(listOf(DigestHeaders.ServerDigest("MD5", Hex.of(Base64.getDecoder().decode(md5))), DigestHeaders.ServerDigest("SHA-256", Hex.of(raw))),
            DigestHeaders.parseLegacy("MD5=$md5, SHA-256=$b64, unknown=abc, broken"))
        assertEquals(listOf(DigestHeaders.ServerDigest("SHA-256", Hex.of(raw))), DigestHeaders.parseRfc9530("sha-256=:$b64:, sha-512=notbytes"))
        assertEquals("SHA-256", DigestHeaders.strongest(mapOf("digest" to "MD5=$md5", "Repr-Digest" to "sha-256=:$b64:"))!!.algorithm)
        assertNull(DigestHeaders.strongest(mapOf("Digest" to "!!!")))
        assertTrue(DigestHeaders.requestHeaders(DigestHeaders.Mode.OFF).isEmpty())
        assertEquals(setOf("Want-Digest", "Want-Repr-Digest"), DigestHeaders.requestHeaders(DigestHeaders.Mode.BOTH).keys)
    }

    @Test
    fun corruptionPolicy() {
        val base = CorruptionPolicy.Input(hasPieceHashes = true, badPieceFraction = 0.1, mirrorsLeft = 1, autoRepairsDone = 0)
        assertEquals(CorruptionPolicy.Action.REPAIR_PIECES, CorruptionPolicy.decide(base))
        assertEquals(CorruptionPolicy.Action.REDOWNLOAD_FROM_MIRROR, CorruptionPolicy.decide(base.copy(badPieceFraction = 0.9)))
        assertEquals(CorruptionPolicy.Action.REDOWNLOAD, CorruptionPolicy.decide(base.copy(hasPieceHashes = false, mirrorsLeft = 0)))
        assertEquals(CorruptionPolicy.Action.FAIL, CorruptionPolicy.decide(base.copy(autoRepairsDone = 2)))
        assertEquals(CorruptionPolicy.Action.KEEP_AND_FLAG, CorruptionPolicy.decide(base.copy(autoRepairsDone = 2, keepCorrupt = true)))
        assertEquals("a.zip.corrupt", CorruptionPolicy.flaggedName("a.zip"))
    }
}
