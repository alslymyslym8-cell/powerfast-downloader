package com.powerfast.innovations.library

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.datacost.costMicro
import java.io.File
import java.io.RandomAccessFile

/** N-077 — storage forecast: pre-check the whole queue including temporary space for merging and extraction. */
object StorageForecast {
    data class QueueItem(val id: Long, val bytes: Long?, val downloaded: Long = 0, /** merge = HLS/DASH parts then the merged file; extract = archive then its contents. */ val post: String? = null, val extractedBytes: Long? = null, val volume: String = "internal")
    data class Warning(val itemId: Long, val volume: String, val shortBytes: Long, val phase: String)
    data class Result(val warnings: List<Warning>, val peakBytesByVolume: Map<String, Long>, val unknownSizes: Int)

    /** Items run in order; each adds its remaining bytes; a post step needs temporary space on top (merge: ×2 until parts are deleted; extract: archive + contents). */
    fun precheck(queue: List<QueueItem>, freeByVolume: Map<String, Long>, reserveBytes: Long = 200L shl 20): Result {
        val used = HashMap<String, Long>(); val peak = HashMap<String, Long>(); val warns = ArrayList<Warning>(); var unknown = 0
        for (q in queue) { val b = q.bytes; if (b == null) { unknown++; continue }
            val free = (freeByVolume[q.volume] ?: 0) - reserveBytes; val base = used[q.volume] ?: 0; val remaining = (b - q.downloaded).coerceAtLeast(0)
            if (base + remaining > free) warns += Warning(q.id, q.volume, base + remaining - free, "download")
            val temp = when (q.post) { "merge" -> b; "extract" -> q.extractedBytes ?: b * 2; else -> 0 }
            if (temp > 0 && base + remaining + temp > free && warns.none { it.itemId == q.id }) warns += Warning(q.id, q.volume, base + remaining + temp - free, q.post!!)
            peak[q.volume] = maxOf(peak[q.volume] ?: 0, base + remaining + temp)
            used[q.volume] = base + remaining + (if (q.post == "extract") (q.extractedBytes ?: b * 2) else 0) }
        return Result(warns, peak, unknown)
    }
    /** Days until the volume is full at the user's recent habit ([dailyBytes] = mean of the last weeks); null = not filling. */
    fun daysUntilFull(freeBytes: Long, dailyBytes: List<Long>): Int? { if (dailyBytes.isEmpty()) return null; val avg = dailyBytes.sum() / dailyBytes.size; return if (avg <= 0) null else (freeBytes / avg).toInt() }
}

/** N-078 — cost-aware cleanup with a recycle bin. */
class Cleanup(private val binDir: File, private val keepMs: Long = 7 * 86_400_000L) {
    data class Rule(val category: String, val afterDays: Int, val onlyIfInstalledOrOpened: Boolean = false)
    data class Candidate(val file: File, val category: String, val completedAtMs: Long, val usedAtMs: Long?, val sourceAlive: Boolean?, val redownloadMicroPerMb: Long)
    data class Proposal(val candidate: Candidate, val redownloadCostMicro: Long, val sourceAlive: Boolean?, val warn: Boolean)
    data class Binned(val original: String, val binName: String, val deletedAtMs: Long)

    /** Before deleting: what downloading again would cost and whether the source still answers. A dead or unknown source warns. */
    fun propose(cs: List<Candidate>, rules: List<Rule>, nowMs: Long): List<Proposal> = cs.mapNotNull { c ->
        val r = rules.firstOrNull { it.category == c.category } ?: return@mapNotNull null
        val ref = if (r.onlyIfInstalledOrOpened) c.usedAtMs ?: return@mapNotNull null else c.completedAtMs
        if (nowMs - ref < r.afterDays * 86_400_000L) return@mapNotNull null
        Proposal(c, costMicro(c.file.length(), c.redownloadMicroPerMb), c.sourceAlive, c.sourceAlive != true) }

    private val index = File(binDir, "bin-index.tsv")
    fun binned(): List<Binned> = if (!index.exists()) emptyList() else index.readLines().mapNotNull { l -> val p = l.split('\t'); if (p.size == 3) Binned(p[0], p[1], p[2].toLong()) else null }
    private fun save(l: List<Binned>) { binDir.mkdirs(); index.writeText(l.joinToString("") { "${it.original}\t${it.binName}\t${it.deletedAtMs}\n" }) }

    /** Moves the file into the bin (same volume → a rename, no bytes rewritten). */
    fun delete(f: File, nowMs: Long): Binned? { binDir.mkdirs(); val name = "$nowMs-${f.name}"; if (!f.renameTo(File(binDir, name))) return null; return Binned(f.path, name, nowMs).also { save(binned() + it) } }
    fun restore(b: Binned): Boolean { val src = File(binDir, b.binName); val dst = File(b.original); if (!src.exists() || dst.exists()) return false; dst.parentFile?.mkdirs(); if (!src.renameTo(dst)) return false; save(binned() - b); return true }
    /** Empties what is older than the set period. Returns the bytes freed. */
    fun purge(nowMs: Long): Long { var freed = 0L; val keep = ArrayList<Binned>(); for (b in binned()) { if (nowMs - b.deletedAtMs >= keepMs) { val f = File(binDir, b.binName); freed += f.length(); f.delete() } else keep += b }; save(keep); return freed }
}

/** N-079 — offload with verified restore: a large file is replaced by a small card that keeps its origin and hash. */
object Offload {
    data class Card(val name: String, val bytes: Long, val sha256: String, val sourceUrl: String, val mirrors: List<String>, val offloadedAtMs: Long, val sourceLastSeenAliveMs: Long?)
    fun offload(f: File, sourceUrl: String, mirrors: List<String>, nowMs: Long): Card { val c = Card(f.name, f.length(), Hashes.sha256Hex(f), com.powerfast.innovations.trust.Provenance.redact(sourceUrl), mirrors, nowMs, nowMs); check(f.delete()) { "cannot remove the file" }; return c }
    enum class Restore { IDENTICAL, DIFFERENT_CONTENT, DIFFERENT_SIZE }
    /** The re-downloaded file must be proven identical before it replaces the card. */
    fun verifyRestored(c: Card, f: File): Restore = when { f.length() != c.bytes -> Restore.DIFFERENT_SIZE; Hashes.sameDigest(Hashes.sha256Hex(f), c.sha256) -> Restore.IDENTICAL; else -> Restore.DIFFERENT_CONTENT }
    /** Periodic liveness probe result: warn in advance when the source has disappeared (after [graceMs] of failures). */
    fun sourceWarning(c: Card, aliveNow: Boolean, nowMs: Long, graceMs: Long = 3 * 86_400_000L): Pair<Card, Boolean> =
        if (aliveNow) c.copy(sourceLastSeenAliveMs = nowMs) to false else c to (c.sourceLastSeenAliveMs == null || nowMs - c.sourceLastSeenAliveMs >= graceMs)
}

/** N-080 — archive guard: scheduled scrub (block hashes) and optional parity (XOR per group: repairs one damaged block per group). */
object ArchiveGuard {
    data class Guard(val blockSize: Int, val fileBytes: Long, val blockSha256: List<String>, val groupSize: Int, val parity: List<ByteArray>)

    fun build(f: File, blockSize: Int = 256 * 1024, groupSize: Int = 16, withParity: Boolean = true): Guard {
        val hashes = ArrayList<String>(); val parity = ArrayList<ByteArray>(); var cur: ByteArray? = null; var n = 0
        f.inputStream().buffered().use { inp -> val buf = ByteArray(blockSize)
            while (true) { val got = inp.readNBytes(buf, 0, blockSize); if (got <= 0) break
                hashes += Hashes.hex(Hashes.sha256(buf, 0, got))
                if (withParity) { if (cur == null) cur = ByteArray(blockSize); for (i in 0 until got) cur!![i] = (cur!![i].toInt() xor buf[i].toInt()).toByte(); n++; if (n == groupSize) { parity += cur!!; cur = null; n = 0 } } } }
        if (withParity && cur != null) parity += cur!!
        return Guard(blockSize, f.length(), hashes, groupSize, parity)
    }
    /** Indices of blocks whose hash no longer matches (silent corruption). */
    fun scrub(f: File, g: Guard): List<Int> { val bad = ArrayList<Int>(); if (f.length() != g.fileBytes) return g.blockSha256.indices.toList()
        f.inputStream().buffered().use { inp -> val buf = ByteArray(g.blockSize); var i = 0
            while (true) { val got = inp.readNBytes(buf, 0, g.blockSize); if (got <= 0) break; if (Hashes.hex(Hashes.sha256(buf, 0, got)) != g.blockSha256[i]) bad += i; i++ } }
        return bad }
    data class Repair(val repaired: List<Int>, val needDownload: List<Int>)
    /** Repairs every damaged block that is the only damaged one in its parity group; the rest must be re-fetched (only those blocks). */
    fun repair(f: File, g: Guard, bad: List<Int>): Repair {
        if (g.parity.isEmpty()) return Repair(emptyList(), bad)
        val fixed = ArrayList<Int>(); val need = ArrayList<Int>()
        RandomAccessFile(f, "rw").use { raf -> for ((group, list) in bad.groupBy { it / g.groupSize }) {
            if (list.size != 1) { need += list; continue }
            val target = list[0]; val acc = g.parity[group].copyOf(); val buf = ByteArray(g.blockSize)
            for (b in group * g.groupSize until minOf((group + 1) * g.groupSize, g.blockSha256.size)) { if (b == target) continue
                raf.seek(b.toLong() * g.blockSize); val len = minOf(g.blockSize.toLong(), g.fileBytes - b.toLong() * g.blockSize).toInt(); raf.readFully(buf, 0, len); for (i in 0 until len) acc[i] = (acc[i].toInt() xor buf[i].toInt()).toByte() }
            val len = minOf(g.blockSize.toLong(), g.fileBytes - target.toLong() * g.blockSize).toInt()
            if (Hashes.hex(Hashes.sha256(acc, 0, len)) == g.blockSha256[target]) { raf.seek(target.toLong() * g.blockSize); raf.write(acc, 0, len); fixed += target } else need += target } }
        return Repair(fixed.sorted(), need.sorted())
    }
}

/** N-081 — storage health check for fake or failing cards: write-and-read-back with position-dependent data. */
object CardCheck {
    data class Result(val testedBytes: Long, val firstBadOffset: Long?, val fakeCapacitySuspected: Boolean, val writeBytesPerSecond: Long, val error: String?)
    /** Storage abstraction so the logic is testable; the Android side maps it to a test file on the card. */
    interface Target { fun write(offset: Long, data: ByteArray); fun read(offset: Long, length: Int): ByteArray; fun sync() {} }

    private fun pattern(block: Long, size: Int, seed: Long): ByteArray { val out = ByteArray(size); var x = seed xor (block * -0x61c8864680b583ebL)
        for (i in 0 until size step 8) { x = x xor (x shl 13); x = x xor (x ushr 7); x = x xor (x shl 17); var v = x; for (j in 0 until minOf(8, size - i)) { out[i + j] = v.toByte(); v = v ushr 8 } }
        for (j in 0 until 8) out[j] = (block ushr (j * 8)).toByte() // the block number itself reveals wrapped (aliased) writes
        return out }

    /**
     * Writes [bytes] in blocks, then reads everything back AFTER all writes (a fake card overwrites early blocks
     * when it wraps, or returns zeros beyond its real size). Stops at the first error. [nanoTime] is injectable for tests.
     */
    fun run(t: Target, bytes: Long, blockSize: Int = 1 shl 20, seed: Long = 0x5eed, nanoTime: () -> Long = System::nanoTime): Result {
        val blocks = bytes / blockSize; val t0 = nanoTime()
        try { for (b in 0 until blocks) t.write(b * blockSize, pattern(b, blockSize, seed)); t.sync() } catch (e: Exception) { return Result(0, null, false, 0, "write failed: ${e.message}") }
        val dt = (nanoTime() - t0).coerceAtLeast(1); val speed = blocks * blockSize * 1_000_000_000L / dt
        for (b in 0 until blocks) { val got = try { t.read(b * blockSize, blockSize) } catch (e: Exception) { return Result(b * blockSize, b * blockSize, false, speed, "read failed: ${e.message}") }
            if (!got.contentEquals(pattern(b, blockSize, seed))) return Result(b * blockSize, b * blockSize, true, speed, null) }
        return Result(blocks * blockSize, null, false, speed, null)
    }
}

/** N-082 — tiered storage with a live index; N-083 — catalogue of detached media. */
class TieredLibrary {
    data class Entry(val id: Long, val name: String, val bytes: Long, val sha256: String?, val volumeId: String, val volumeLabel: String, val path: String, val lastOpenedMs: Long, val completedAtMs: Long)
    data class MoveRule(val minBytes: Long, val olderThanDays: Int, val fromVolume: String, val toVolume: String, val toLabel: String)
    private val entries = LinkedHashMap<Long, Entry>(); private val attached = HashSet<String>()
    fun put(e: Entry) { entries[e.id] = e }
    fun get(id: Long) = entries[id]
    fun setAttached(volumeId: String, isAttached: Boolean) { if (isAttached) attached += volumeId else attached -= volumeId }

    /** Files to move when internal storage runs low: largest and least recently opened first, until [needBytes] is freed. */
    fun plan(rule: MoveRule, nowMs: Long, needBytes: Long): List<Entry> { var freed = 0L
        return entries.values.filter { it.volumeId == rule.fromVolume && it.bytes >= rule.minBytes && nowMs - maxOf(it.lastOpenedMs, it.completedAtMs) >= rule.olderThanDays * 86_400_000L }
            .sortedWith(compareBy<Entry> { it.lastOpenedMs }.thenByDescending { it.bytes }).takeWhile { e -> (freed < needBytes).also { if (it) freed += e.bytes } } }
    /** After the bytes were copied and verified at the new place, the index points there (the library opens it from the new place). */
    fun moved(id: Long, rule: MoveRule, newPath: String) { entries[id]?.let { entries[id] = it.copy(volumeId = rule.toVolume, volumeLabel = rule.toLabel, path = newPath) } }

    sealed class Where { data class Here(val path: String) : Where(); data class Detached(val volumeLabel: String, val path: String) : Where(); object Unknown : Where() }
    fun locate(id: Long): Where { val e = entries[id] ?: return Where.Unknown; return if (e.volumeId == "internal" || e.volumeId in attached) Where.Here(e.path) else Where.Detached(e.volumeLabel, e.path) }
    /** Search by name across attached and detached media ("this file is on the blue flash drive"). */
    fun search(query: String): List<Pair<Entry, Where>> { val q = com.powerfast.innovations.insights.ArabicText.normalize(query)
        return entries.values.filter { com.powerfast.innovations.insights.ArabicText.normalize(it.name).contains(q) }.map { it to locate(it.id) } }
    /** Duplicate warning before downloading a file that is already owned, even on media that is not attached now. */
    fun alreadyOwned(name: String?, bytes: Long?, sha256: String?): Pair<Entry, Where>? {
        val e = entries.values.firstOrNull { sha256 != null && it.sha256 != null && Hashes.sameDigest(it.sha256, sha256) } ?: entries.values.firstOrNull { name != null && bytes != null && it.bytes == bytes && it.name.equals(name, true) } ?: return null
        return e to locate(e.id) }
}
