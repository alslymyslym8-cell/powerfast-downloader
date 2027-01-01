package com.powerfast.torrent.engine

import com.powerfast.torrent.logic.PeerRules
import com.powerfast.torrent.logic.SwarmMerge
import org.libtorrent4j.SessionHandle
import org.libtorrent4j.SessionManager
import org.libtorrent4j.TorrentHandle
import org.libtorrent4j.swig.address
import org.libtorrent4j.swig.error_code
import org.libtorrent4j.swig.ip_filter
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile

/**
 * Torrent features that few clients have (docs/UNIQUE_FEATURES.md X01, X23), on top of a running libtorrent session.
 * Called only on the engine's own thread. No Android types, so it runs in JVM tests with the Linux library.
 */
internal class TorrentUnique {
    // ---- X01 ----

    private val refused = HashSet<String>()
    private val given = HashMap<Pair<String, Int>, Pair<SwarmMerge.Move, Int>>()

    /** Moves up to [max] pieces between torrents that hold the same file; returns how many were handed over. */
    fun mergeSwarms(handles: Map<String, TorrentHandle>, max: Int = 16): Int {
        if (handles.size < 2) return 0
        val known = handles.filterValues { it.isValid && it.torrentFile() != null }
        val torrents = known.map { (id, th) ->
            val ti = th.torrentFile()
            val fs = ti.files()
            val bits = th.status(TorrentHandle.QUERY_PIECES).pieces()
            SwarmMerge.Torrent(id, ti.pieceLength(), ti.totalSize(), (0 until fs.numFiles()).filter { !fs.padFileAt(it) }.map { SwarmMerge.FileSpan(it, fs.fileOffset(it), fs.fileSize(it)) }) { p -> p < bits.size() && bits.getBit(p) }
        }
        // A piece that was handed over and is still missing after some rounds had other bytes: not the same file.
        val byId = torrents.associateBy { it.id }
        val it = given.entries.iterator()
        while (it.hasNext()) {
            val e = it.next()
            val (m, round) = e.value
            val t = byId[m.to]
            if (t == null || t.have(m.piece)) it.remove()
            else if (round >= 10) {
                val f = t.files.first { f -> m.piece.toLong() * t.pieceLength in f.offset until f.offset + f.size }
                refused += SwarmMerge.pair(m.to, f.index, m.from, m.file)
                it.remove()
            } else e.setValue(m to round + 1)
        }
        var n = 0
        for (m in SwarmMerge.plan(torrents, refused, max + given.size)) {
            if (n >= max) break
            if (m.to to m.piece in given) continue
            val src = known.getValue(m.from)
            val dst = known.getValue(m.to)
            // Only a torrent that is allowed to run is filled.
            if (dst.status(true).flags().and_(org.libtorrent4j.TorrentFlags.PAUSED).non_zero()) continue
            val file = File(src.savePath(), src.torrentFile().files().filePath(m.file))
            val data = try {
                RandomAccessFile(file, "r").use { f -> f.seek(m.fileOffset); ByteArray(m.length).also(f::readFully) }
            } catch (e: IOException) {
                continue
            }
            dst.addPiece(m.piece, data)
            given[m.to to m.piece] = m to 0
            n++
        }
        return n
    }

    // ---- X23 ----

    private val firstSeen = HashMap<String, Long>()
    private val strikes = HashMap<String, Int>()
    /** Blocked address to the time it is free again and the rule that fitted. */
    val blocked = LinkedHashMap<String, Pair<Long, String>>()

    /**
     * Blocks peers that fit [rules] in three looks in a row, for [hours]. Peers in the local network are never blocked.
     * Returns true when the list changed.
     */
    fun judgePeers(sm: SessionManager, handles: Map<String, TorrentHandle>, rules: PeerRules, now: Long, hours: Int): Boolean {
        var changed = blocked.values.removeAll { it.first <= now }
        val seen = HashSet<String>()
        if (!rules.isEmpty) for ((id, th) in handles) {
            if (!th.isValid) continue
            val ti = th.torrentFile() ?: continue
            val st = th.status(true)
            for (p in th.peerInfo()) {
                val ip = host(p.ip())
                if (local(ip)) continue
                val key = "$id/$ip"
                seen += key
                val since = firstSeen.getOrPut(key) { now }
                val fit = rules.match(PeerRules.Peer(p.client(), ip, p.totalUpload(), p.totalDownload(), p.upSpeed().toLong(), p.downSpeed().toLong(), p.progress() * 100.0, st.progress() * 100.0, ti.totalSize(), (now - since) / 1000, ti.isPrivate))
                if (fit == null) { strikes.remove(key); continue }
                val n = (strikes[key] ?: 0) + 1
                strikes[key] = n
                if (n >= 3) { blocked[ip] = now + hours * 3_600_000L to fit; changed = true }
            }
        }
        firstSeen.keys.retainAll(seen)
        strikes.keys.retainAll(seen)
        while (blocked.size > 5_000) { blocked.remove(blocked.keys.first()); changed = true }
        if (changed) apply(sm)
        return changed
    }

    /** The block list goes into libtorrent's own filter, which also cuts open connections. */
    fun apply(sm: SessionManager) {
        val f = ip_filter()
        for (ip in blocked.keys) {
            val ec = error_code()
            val a = address.from_string(ip, ec)
            if (ec.value() == 0) f.add_rule(a, a, ip_filter.access_flags.blocked.swigValue().toLong())
        }
        SessionHandle(sm.swig()).swig().set_ip_filter(f)
    }

    companion object {
        /** "1.2.3.4:5" and "[::1]:5" without the port. */
        fun host(endpoint: String): String = if (endpoint.startsWith("[")) endpoint.substring(1).substringBefore(']') else if (endpoint.count { it == ':' } == 1) endpoint.substringBefore(':') else endpoint

        fun local(ip: String): Boolean = Regex("^(?:10\\.|127\\.|192\\.168\\.|169\\.254\\.|172\\.(?:1[6-9]|2\\d|3[01])\\.|::1$|f[cde][0-9a-f]{2}:)", RegexOption.IGNORE_CASE).containsMatchIn(ip)
    }
}
