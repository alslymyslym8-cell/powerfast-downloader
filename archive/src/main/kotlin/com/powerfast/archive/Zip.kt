package com.powerfast.archive

import java.io.Closeable
import java.io.EOFException
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.RandomAccessFile
import java.nio.charset.Charset
import java.util.zip.CRC32
import java.util.zip.Inflater
import java.util.zip.InflaterInputStream
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Random access to archive bytes: a local file, or a remote file read by HTTP Range (B-0108, B-0109). */
interface RandomRead : Closeable {
    val size: Long
    @Throws(IOException::class)
    fun read(position: Long, length: Int): ByteArray
    override fun close() {}
}

class FileRandomRead(file: File) : RandomRead {
    private val raf = RandomAccessFile(file, "r")
    override val size: Long = raf.length()
    @Synchronized override fun read(position: Long, length: Int): ByteArray {
        if (position < 0 || length < 0 || position + length > size) throw EOFException("read past end of archive")
        val b = ByteArray(length)
        raf.seek(position)
        raf.readFully(b)
        return b
    }
    override fun close() = raf.close()
}

class BytesRandomRead(private val data: ByteArray) : RandomRead {
    override val size: Long = data.size.toLong()
    override fun read(position: Long, length: Int): ByteArray {
        if (position < 0 || length < 0 || position + length > size) throw EOFException("read past end of archive")
        return data.copyOfRange(position.toInt(), position.toInt() + length)
    }
}

data class ZipEntryInfo(
    val name: String,
    val method: Int,
    val compressedSize: Long,
    val size: Long,
    val crc: Long,
    val flags: Int,
    val localHeaderOffset: Long,
    val dosTime: Int,
    val externalAttributes: Long,
    val madeBy: Int,
    /** WinZip AES: key strength 1..3 and the real compression method; null when not AES. */
    val aesStrength: Int? = null,
    val aesVersion: Int = 0,
    val aesMethod: Int = 0,
) {
    val isDirectory: Boolean get() = name.endsWith("/") || name.endsWith("\\")
    val isEncrypted: Boolean get() = flags and 1 != 0
    /** Unix symbolic link (mode S_IFLNK in the external attributes of a Unix-made archive). */
    val isSymlink: Boolean get() = (madeBy shr 8) == 3 && ((externalAttributes shr 16) and 0xF000L) == 0xA000L
    val effectiveMethod: Int get() = if (aesStrength != null) aesMethod else method
}

/** Reader of the ZIP central directory (with ZIP64), independent of java.util.zip so it works over Range reads. */
object ZipDirectory {
    private const val EOCD = 0x06054b50
    private const val EOCD64_LOC = 0x07064b50
    private const val EOCD64 = 0x06064b50
    private const val CEN = 0x02014b50
    private val CP437: Charset = try { Charset.forName("IBM437") } catch (_: Exception) { Charsets.ISO_8859_1 }

    internal fun u16(b: ByteArray, o: Int): Int = (b[o].toInt() and 0xff) or ((b[o + 1].toInt() and 0xff) shl 8)
    internal fun u32(b: ByteArray, o: Int): Long = u16(b, o).toLong() or (u16(b, o + 2).toLong() shl 16)
    internal fun u64(b: ByteArray, o: Int): Long {
        val v = u32(b, o) or (u32(b, o + 4) shl 32)
        if (v < 0) corrupt("64-bit value out of range")
        return v
    }

    private fun corrupt(why: String): Nothing = throw ArchiveSafetyException(ArchiveSafetyException.Reason.CORRUPT, "not a valid ZIP file: $why")

    /** Bytes of the tail that must be fetched to find the directory of a remote file (comment ≤ 65535). */
    const val MAX_TAIL = 65_557 + 20

    fun read(src: RandomRead, limits: ArchiveLimits = ArchiveLimits()): List<ZipEntryInfo> {
        if (src.size < 22) corrupt("too short")
        val tailLen = minOf(src.size, MAX_TAIL.toLong()).toInt()
        val tailPos = src.size - tailLen
        val tail = src.read(tailPos, tailLen)
        var p = tailLen - 22
        while (p >= 0 && u32(tail, p) != EOCD.toLong()) p--
        if (p < 0) corrupt("end of central directory not found")
        var count = u16(tail, p + 10).toLong()
        var cdSize = u32(tail, p + 12)
        var cdOffset = u32(tail, p + 16)
        if (u16(tail, p + 4) != 0 || u16(tail, p + 6) != 0) {
            if (u16(tail, p + 4) != 0xffff) throw ArchiveSafetyException(ArchiveSafetyException.Reason.UNSUPPORTED, "multi-disk ZIP: join the parts first")
        }
        if (count == 0xffffL || cdSize == 0xffffffffL || cdOffset == 0xffffffffL) {
            val lp = p - 20
            if (lp < 0 || u32(tail, lp) != EOCD64_LOC.toLong()) corrupt("ZIP64 locator missing")
            val e64 = u64(tail, lp + 8)
            val rec = src.read(e64, 56)
            if (u32(rec, 0) != EOCD64.toLong()) corrupt("ZIP64 record missing")
            count = u64(rec, 32)
            cdSize = u64(rec, 40)
            cdOffset = u64(rec, 48)
        }
        if (count > limits.maxEntries) throw ArchiveSafetyException(ArchiveSafetyException.Reason.TOO_MANY_ENTRIES, "archive lists $count entries (limit ${limits.maxEntries})")
        if (cdOffset < 0 || cdSize < 0 || cdOffset + cdSize > src.size) corrupt("central directory outside the file")
        if (cdSize > 256L * 1024 * 1024) throw ArchiveSafetyException(ArchiveSafetyException.Reason.TOO_LARGE, "central directory too large")
        val cd = src.read(cdOffset, cdSize.toInt())
        val out = ArrayList<ZipEntryInfo>()
        var o = 0
        for (i in 0 until count) {
            if (o + 46 > cd.size || u32(cd, o) != CEN.toLong()) corrupt("bad central directory entry")
            val madeBy = u16(cd, o + 4)
            val flags = u16(cd, o + 8)
            var method = u16(cd, o + 10)
            val dosTime = u32(cd, o + 12).toInt()
            val crc = u32(cd, o + 16)
            var csize = u32(cd, o + 20)
            var size = u32(cd, o + 24)
            val n = u16(cd, o + 28); val m = u16(cd, o + 30); val k = u16(cd, o + 32)
            val ext = u32(cd, o + 38)
            var lho = u32(cd, o + 42)
            if (o + 46 + n + m + k > cd.size) corrupt("truncated central directory")
            val nameBytes = cd.copyOfRange(o + 46, o + 46 + n)
            val name = String(nameBytes, if (flags and 0x800 != 0) Charsets.UTF_8 else CP437)
            var aesStrength: Int? = null; var aesVersion = 0; var aesMethod = 0
            var x = o + 46 + n
            val xEnd = x + m
            while (x + 4 <= xEnd) {
                val id = u16(cd, x); val len = u16(cd, x + 2)
                if (x + 4 + len > xEnd) break
                if (id == 0x0001) {
                    var q = x + 4
                    if (size == 0xffffffffL && q + 8 <= x + 4 + len) { size = u64(cd, q); q += 8 }
                    if (csize == 0xffffffffL && q + 8 <= x + 4 + len) { csize = u64(cd, q); q += 8 }
                    if (lho == 0xffffffffL && q + 8 <= x + 4 + len) { lho = u64(cd, q) }
                } else if (id == 0x9901 && len >= 7) {
                    aesVersion = u16(cd, x + 4)
                    aesStrength = cd[x + 8].toInt() and 0xff
                    aesMethod = u16(cd, x + 9)
                }
                x += 4 + len
            }
            if (method == 99 && aesStrength == null) corrupt("AES entry without AES header")
            if (method != 99) aesStrength = null
            out += ZipEntryInfo(name, method, csize, size, crc, flags, lho, dosTime, ext, madeBy, aesStrength, aesVersion, aesMethod)
            o += 46 + n + m + k
        }
        checkOverlap(out, cdOffset)
        return out
    }

    /** Entries that share or overlap file data are the mark of a "better zip bomb"; refuse the archive. */
    private fun checkOverlap(entries: List<ZipEntryInfo>, cdOffset: Long) {
        val sorted = entries.sortedBy { it.localHeaderOffset }
        var prevEnd = 0L
        for (e in sorted) {
            if (e.localHeaderOffset < prevEnd) throw ArchiveSafetyException(ArchiveSafetyException.Reason.OVERLAP, "entries overlap inside the archive (possible decompression bomb)")
            val end = e.localHeaderOffset + 30 + e.compressedSize
            if (end > cdOffset || end < e.localHeaderOffset) corrupt("entry data outside the file")
            prevEnd = end
        }
    }

    /** Offset of the entry's data and the byte range (header + data) needed to fetch only this entry. */
    fun dataOffset(src: RandomRead, e: ZipEntryInfo): Long {
        val h = src.read(e.localHeaderOffset, 30)
        if (u32(h, 0) != 0x04034b50L) corrupt("bad local header")
        return e.localHeaderOffset + 30 + u16(h, 26) + u16(h, 28)
    }

    /** Upper bound of the range that holds one entry (local header + name/extra ≤ 64 KiB each + data). */
    fun entryRange(e: ZipEntryInfo): LongRange = e.localHeaderOffset until (e.localHeaderOffset + 30 + 2 * 65_535 + e.compressedSize)
}

class WrongPasswordException : IOException("wrong archive password")
class PasswordRequiredException : IOException("archive password required")

/** Opens one entry as a stream of plain bytes: decrypts (ZipCrypto, WinZip AES), inflates, and checks the CRC. */
object ZipEntryReader {
    fun open(src: RandomRead, e: ZipEntryInfo, password: String?): InputStream {
        if (e.flags and 0x40 != 0) throw ArchiveSafetyException(ArchiveSafetyException.Reason.UNSUPPORTED, "strong (PKWARE) encryption is not supported")
        val method = e.effectiveMethod
        if (method != 0 && method != 8) throw ArchiveSafetyException(ArchiveSafetyException.Reason.UNSUPPORTED, "compression method $method is not supported")
        val start = ZipDirectory.dataOffset(src, e)
        var raw: InputStream = RangeStream(src, start, e.compressedSize)
        var checkCrc = true
        if (e.isEncrypted) {
            val pw = password ?: throw PasswordRequiredException()
            if (e.aesStrength != null) {
                raw = AesDecryptStream.open(raw, e, pw)
                checkCrc = e.aesVersion != 2 // AE-2 stores no CRC; the HMAC authenticates the data
            } else {
                raw = ZipCryptoStream.open(raw, e, pw)
            }
        }
        val plain: InputStream = if (method == 8) InflaterInputStream(raw, Inflater(true), 32 * 1024) else raw
        return if (checkCrc) CrcCheckStream(plain, e.crc, e.isEncrypted) else plain
    }

    private class RangeStream(val src: RandomRead, var pos: Long, var left: Long) : InputStream() {
        private var buf = ByteArray(0)
        private var off = 0
        private fun fill(): Boolean {
            if (off < buf.size) return true
            if (left <= 0) return false
            val n = minOf(left, 64L * 1024).toInt()
            buf = src.read(pos, n); off = 0; pos += n; left -= n
            return true
        }
        override fun read(): Int = if (fill()) buf[off++].toInt() and 0xff else -1
        override fun read(b: ByteArray, o: Int, len: Int): Int {
            if (len == 0) return 0
            if (!fill()) return -1
            val n = minOf(len, buf.size - off)
            System.arraycopy(buf, off, b, o, n); off += n
            return n
        }
    }

    private class CrcCheckStream(val inner: InputStream, val expected: Long, val encrypted: Boolean) : InputStream() {
        private val crc = CRC32()
        private var done = false
        private fun end() {
            if (!done) {
                done = true
                if (crc.value != expected) {
                    if (encrypted) throw WrongPasswordException()
                    throw ArchiveSafetyException(ArchiveSafetyException.Reason.CORRUPT, "CRC mismatch (file is damaged)")
                }
            }
        }
        override fun read(): Int {
            val v = try { inner.read() } catch (e: java.util.zip.ZipException) { if (encrypted) throw WrongPasswordException() else throw e }
            if (v < 0) end() else crc.update(v)
            return v
        }
        override fun read(b: ByteArray, o: Int, len: Int): Int {
            val n = try { inner.read(b, o, len) } catch (e: java.util.zip.ZipException) { if (encrypted) throw WrongPasswordException() else throw e }
            if (n < 0) end() else crc.update(b, o, n)
            return n
        }
        override fun close() = inner.close()
    }
}

/** Traditional PKWARE stream cipher (weak; kept only to open existing archives). */
internal class ZipCryptoStream private constructor(private val inner: InputStream, private val keys: IntArray) : InputStream() {
    companion object {
        private val TABLE = IntArray(256) { n -> var c = n; repeat(8) { c = if (c and 1 != 0) (c ushr 1) xor 0xEDB88320.toInt() else c ushr 1 }; c }
        internal fun crc32(crc: Int, b: Int): Int = (crc ushr 8) xor TABLE[(crc xor b) and 0xff]
        internal fun initKeys(password: String): IntArray {
            val k = intArrayOf(0x12345678, 0x23456789, 0x34567890)
            for (b in password.toByteArray(Charsets.UTF_8)) update(k, b.toInt() and 0xff)
            return k
        }
        internal fun update(k: IntArray, b: Int) {
            k[0] = crc32(k[0], b)
            k[1] = (k[1] + (k[0] and 0xff)) * 134775813 + 1
            k[2] = crc32(k[2], (k[1] ushr 24) and 0xff)
        }
        internal fun streamByte(k: IntArray): Int { val t = (k[2] or 2) and 0xffff; return ((t * (t xor 1)) ushr 8) and 0xff }

        fun open(raw: InputStream, e: ZipEntryInfo, password: String): InputStream {
            val keys = initKeys(password)
            val header = ByteArray(12)
            var got = 0
            while (got < 12) { val n = raw.read(header, got, 12 - got); if (n < 0) throw EOFException("truncated encryption header"); got += n }
            var last = 0
            for (i in 0 until 12) { last = (header[i].toInt() and 0xff) xor streamByte(keys); update(keys, last) }
            val check = if (e.flags and 8 != 0) (e.dosTime ushr 8) and 0xff else ((e.crc ushr 24) and 0xff).toInt()
            if (last != check) throw WrongPasswordException()
            return ZipCryptoStream(raw, keys)
        }
    }
    override fun read(): Int {
        val c = inner.read()
        if (c < 0) return -1
        val p = c xor streamByte(keys); update(keys, p); return p
    }
    override fun read(b: ByteArray, o: Int, len: Int): Int {
        val n = inner.read(b, o, len)
        for (i in 0 until maxOf(n, 0)) { val p = (b[o + i].toInt() and 0xff) xor streamByte(keys); update(keys, p); b[o + i] = p.toByte() }
        return n
    }
    override fun close() = inner.close()
}

/** WinZip AES (AE-1 / AE-2): PBKDF2-HMAC-SHA1 keys, AES-CTR with a little-endian counter, HMAC-SHA1-80 tag. */
internal class AesDecryptStream private constructor(
    private val inner: InputStream, private var left: Long, private val cipher: Cipher, private val mac: Mac,
) : InputStream() {
    private val counter = ByteArray(16)
    private val pad = ByteArray(16)
    private var padPos = 16
    private var verified = false

    companion object {
        internal fun derive(password: String, salt: ByteArray, keyLen: Int): ByteArray =
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(PBEKeySpec(password.toCharArray(), salt, 1000, (2 * keyLen + 2) * 8)).encoded

        fun open(raw: InputStream, e: ZipEntryInfo, password: String): InputStream {
            val keyLen = when (e.aesStrength) { 1 -> 16; 2 -> 24; 3 -> 32; else -> throw ArchiveSafetyException(ArchiveSafetyException.Reason.UNSUPPORTED, "unknown AES strength") }
            val saltLen = keyLen / 2
            val head = readFully(raw, saltLen + 2)
            val keys = derive(password, head.copyOfRange(0, saltLen), keyLen)
            if (keys[2 * keyLen] != head[saltLen] || keys[2 * keyLen + 1] != head[saltLen + 1]) throw WrongPasswordException()
            val cipher = Cipher.getInstance("AES/ECB/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keys, 0, keyLen, "AES"))
            val mac = Mac.getInstance("HmacSHA1")
            mac.init(SecretKeySpec(keys, keyLen, keyLen, "HmacSHA1"))
            val dataLen = e.compressedSize - saltLen - 2 - 10
            if (dataLen < 0) throw ArchiveSafetyException(ArchiveSafetyException.Reason.CORRUPT, "AES entry too short")
            return AesDecryptStream(raw, dataLen, cipher, mac)
        }

        private fun readFully(s: InputStream, n: Int): ByteArray {
            val b = ByteArray(n); var got = 0
            while (got < n) { val r = s.read(b, got, n - got); if (r < 0) throw EOFException("truncated AES data"); got += r }
            return b
        }
    }

    private fun nextPad() {
        var i = 0
        while (i < 16) { counter[i]++; if (counter[i].toInt() != 0) break; i++ }
        cipher.update(counter, 0, 16, pad, 0)
        padPos = 0
    }

    private fun finish() {
        if (verified) return
        verified = true
        val tag = readFully(inner, 10)
        val full = mac.doFinal()
        if (!java.security.MessageDigest.isEqual(tag, full.copyOfRange(0, 10))) {
            throw ArchiveSafetyException(ArchiveSafetyException.Reason.CORRUPT, "AES authentication failed (file is damaged or was changed)")
        }
    }

    override fun read(): Int { val one = ByteArray(1); val n = read(one, 0, 1); return if (n < 0) -1 else one[0].toInt() and 0xff }

    override fun read(b: ByteArray, o: Int, len: Int): Int {
        if (len == 0) return 0
        if (left <= 0) { finish(); return -1 }
        val n = inner.read(b, o, minOf(len.toLong(), left).toInt())
        if (n < 0) throw EOFException("truncated AES data")
        mac.update(b, o, n)
        for (i in 0 until n) {
            if (padPos == 16) nextPad()
            b[o + i] = (b[o + i].toInt() xor pad[padPos++].toInt()).toByte()
        }
        left -= n
        if (left == 0L) finish()
        return n
    }
    override fun close() = inner.close()
}
