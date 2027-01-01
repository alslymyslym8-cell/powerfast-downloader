package com.powerfast.torrent.engine

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.powerfast.torrent.IndexedTorrent
import com.powerfast.torrent.logic.IndexQuery
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.libtorrent4j.Pair
import org.libtorrent4j.SessionHandle
import org.libtorrent4j.SessionManager
import org.libtorrent4j.Sha1Hash
import org.libtorrent4j.TorrentInfo
import org.libtorrent4j.UdpEndpoint
import org.libtorrent4j.alerts.DhtSampleInfohashesAlert
import java.io.File
import java.net.Inet4Address
import java.net.InetAddress
import java.util.ArrayDeque
import java.util.concurrent.atomic.AtomicInteger

/**
 * R21: the user's own search index of the torrent network. It asks DHT nodes for a sample of the torrents they know
 * (BEP 51), reads the name and the file list from peers (BEP 9), and keeps them in a database on the phone. Off by
 * default; runs only while charging on an unmetered network. It never downloads the content of a torrent.
 */
internal class DhtIndex(context: Context, private val scope: CoroutineScope, private val temp: File) {
    private val db by lazy { Db(context) }
    private val nodes = ArrayDeque<UdpEndpoint>()
    private val asked = LinkedHashMap<String, Long>()
    private val wanted = ArrayDeque<String>()
    private val running = AtomicInteger()

    /** One small step; called about once a second. */
    fun tick(sm: SessionManager) {
        if (!sm.isDhtRunning) return
        val now = System.currentTimeMillis()
        val node = synchronized(nodes) { nodes.pollFirst() }
        if (node == null) scope.launch(Dispatchers.IO) { bootstrap() }
        else {
            asked[node.toString()] = now
            while (asked.size > 5_000) asked.remove(asked.keys.first())
            SessionHandle(sm.swig()).swig().dht_sample_infohashes(node.swig(), Sha1Hash.parseHex(random()).swig())
        }
        if (running.get() < 3) {
            val hash = synchronized(wanted) { wanted.pollFirst() } ?: return
            running.incrementAndGet()
            scope.launch(Dispatchers.IO) {
                try {
                    if (db.has(hash)) return@launch
                    val bytes = sm.fetchMagnet("magnet:?xt=urn:btih:$hash", 20, temp) ?: return@launch
                    val ti = TorrentInfo(bytes)
                    if (ti.isPrivate) return@launch
                    val fs = ti.files()
                    db.put(hash, ti.name(), ti.totalSize(), fs.numFiles(), (0 until minOf(fs.numFiles(), 50)).joinToString("\n") { fs.fileName(it) }, System.currentTimeMillis())
                } catch (e: Exception) {
                } finally {
                    running.decrementAndGet()
                }
            }
        }
    }

    fun onAlert(a: DhtSampleInfohashesAlert) {
        synchronized(nodes) {
            for (n: Pair<Sha1Hash, UdpEndpoint> in a.nodes()) if (nodes.size < 1_000 && n.second.toString() !in asked) nodes.addLast(n.second)
        }
        synchronized(wanted) { for (h in a.samples()) if (wanted.size < 500) wanted.addLast(h.toHex()) }
    }

    fun search(text: String, limit: Int): List<IndexedTorrent> = db.search(text, limit)
    fun count(): Long = db.count()
    fun clear() = db.clear()

    private fun bootstrap() {
        for ((host, port) in listOf("dht.libtorrent.org" to 25401, "router.bittorrent.com" to 6881, "dht.transmissionbt.com" to 6881)) {
            val ip = runCatching { InetAddress.getAllByName(host).firstOrNull { it is Inet4Address }?.hostAddress }.getOrNull() ?: continue
            synchronized(nodes) { nodes.addLast(UdpEndpoint(ip, port)) }
        }
    }

    private fun random() = ByteArray(20).also { java.util.concurrent.ThreadLocalRandom.current().nextBytes(it) }.joinToString("") { "%02x".format(it) }

    private class Db(context: Context) : SQLiteOpenHelper(context, "dht_index.db", null, 1) {
        override fun onCreate(d: SQLiteDatabase) {
            d.execSQL("CREATE TABLE torrent(id INTEGER PRIMARY KEY, hash TEXT UNIQUE NOT NULL, size INTEGER NOT NULL, files INTEGER NOT NULL, seen INTEGER NOT NULL)")
            d.execSQL("CREATE VIRTUAL TABLE words USING fts4(name, list, tokenize=unicode61)")
        }

        override fun onUpgrade(d: SQLiteDatabase, from: Int, to: Int) = Unit

        fun has(hash: String): Boolean = readableDatabase.rawQuery("SELECT 1 FROM torrent WHERE hash=?", arrayOf(hash)).use { it.moveToFirst() }

        fun put(hash: String, name: String, size: Long, files: Int, list: String, now: Long) {
            val d = writableDatabase
            d.beginTransaction()
            try {
                val id = d.insertWithOnConflict("torrent", null, ContentValues().apply { put("hash", hash); put("size", size); put("files", files); put("seen", now) }, SQLiteDatabase.CONFLICT_IGNORE)
                if (id > 0) d.insert("words", null, ContentValues().apply { put("docid", id); put("name", name); put("list", list) })
                // The oldest entries leave first.
                if (id > MAX && id % 500 == 0L) {
                    d.execSQL("DELETE FROM words WHERE docid<=?", arrayOf<Any>(id - MAX))
                    d.execSQL("DELETE FROM torrent WHERE id<=?", arrayOf<Any>(id - MAX))
                }
                d.setTransactionSuccessful()
            } finally {
                d.endTransaction()
            }
        }

        fun search(text: String, limit: Int): List<IndexedTorrent> {
            val q = IndexQuery.fts(text) ?: return emptyList()
            return readableDatabase.rawQuery("SELECT t.hash, w.name, t.size, t.files, t.seen FROM words w JOIN torrent t ON t.id=w.docid WHERE words MATCH ? ORDER BY t.seen DESC LIMIT $limit", arrayOf(q)).use { c ->
                buildList { while (c.moveToNext()) add(IndexedTorrent(c.getString(0), c.getString(1), c.getLong(2), c.getInt(3), c.getLong(4))) }
            }
        }

        fun count(): Long = readableDatabase.rawQuery("SELECT count(*) FROM torrent", null).use { if (it.moveToFirst()) it.getLong(0) else 0 }
        fun clear() { writableDatabase.execSQL("DELETE FROM words"); writableDatabase.execSQL("DELETE FROM torrent") }
    }

    private companion object {
        const val MAX = 200_000L
    }
}
