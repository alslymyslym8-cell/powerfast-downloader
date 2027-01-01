package com.powerfast.torrent.engine

import com.powerfast.torrent.logic.PeerRules
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.libtorrent4j.SessionManager
import org.libtorrent4j.SessionParams
import org.libtorrent4j.SettingsPack
import org.libtorrent4j.Sha1Hash
import org.libtorrent4j.TorrentBuilder
import org.libtorrent4j.TorrentHandle
import org.libtorrent4j.TorrentInfo
import org.libtorrent4j.swig.settings_pack
import java.io.File
import java.util.Random

/** Real libtorrent sessions on the build machine (the Linux build of the same version). Nothing leaves the machine. */
class UniqueNativeTest {
    companion object {
        private var loaded = false

        @BeforeAll @JvmStatic fun load(@TempDir dir: File) {
            val so = UniqueNativeTest::class.java.getResourceAsStream("/lib/x86_64/libtorrent4j.so")
            if (so == null || System.getProperty("os.arch") !in setOf("amd64", "x86_64") || "linux" !in System.getProperty("os.name").lowercase()) return
            val f = File(File(System.getProperty("java.io.tmpdir")), "pf-lt4j-${System.nanoTime()}.so").apply { deleteOnExit() }
            so.use { i -> f.outputStream().use { i.copyTo(it) } }
            System.setProperty("libtorrent4j.jni.path", f.path)
            loaded = true
        }

        fun session(port: Int): SessionManager = SessionManager(false).also { sm ->
            val sp = SettingsPack()
            fun b(k: settings_pack.bool_types, v: Boolean) { sp.setBoolean(k.swigValue(), v) }
            b(settings_pack.bool_types.enable_dht, false); b(settings_pack.bool_types.enable_lsd, false)
            b(settings_pack.bool_types.enable_upnp, false); b(settings_pack.bool_types.enable_natpmp, false)
            b(settings_pack.bool_types.allow_multiple_connections_per_ip, true)
            sp.setString(settings_pack.string_types.listen_interfaces.swigValue(), "127.0.0.1:$port")
            sm.start(SessionParams(sp))
        }

        fun torrent(content: File, piece: Int): TorrentInfo = TorrentInfo(TorrentBuilder().path(content).pieceSize(piece).flags(TorrentBuilder.V1_ONLY).generate().entry().bencode())

        fun add(sm: SessionManager, ti: TorrentInfo, save: File): TorrentHandle {
            sm.download(ti, save)
            return wait("torrent added") { sm.find(ti.infoHashes().v1) ?: null }!!
        }

        fun <T> wait(what: String, seconds: Int = 20, f: () -> T?): T? {
            val end = System.currentTimeMillis() + seconds * 1000
            while (System.currentTimeMillis() < end) { f()?.let { if (it != false) return it }; Thread.sleep(50) }
            throw AssertionError("timeout: $what")
        }
    }

    @Test fun `a finished torrent fills another one that holds the same file`(@TempDir dir: File) {
        assumeTrue(loaded)
        val film = ByteArray(6 * 1024 * 1024 + 12_345).also { Random(1).nextBytes(it) }
        val one = File(dir, "one/film.bin").apply { parentFile.mkdirs(); writeBytes(film) }
        val two = File(dir, "two/pack").apply { mkdirs() }
        File(two, "a-info.txt").writeBytes(ByteArray(100_000) { 7 })
        File(two, "film copy.bin").writeBytes(film)
        // Same size, other bytes: must be noticed and left alone.
        val three = File(dir, "three/other.bin").apply { parentFile.mkdirs(); writeBytes(ByteArray(film.size).also { Random(2).nextBytes(it) }) }
        val sm = session(0)
        try {
            val a = add(sm, torrent(one, 64 * 1024), one.parentFile)
            val b = add(sm, torrent(two, 32 * 1024), File(dir, "empty2").apply { mkdirs() })
            val c = add(sm, torrent(three, 64 * 1024), File(dir, "empty3").apply { mkdirs() })
            wait("first torrent checked") { a.status(true).isFinished }
            val u = TorrentUnique()
            val all = mapOf("a" to a, "b" to b, "c" to c)
            val total = b.torrentFile().numPieces()
            fun have(h: TorrentHandle) = h.status(TorrentHandle.QUERY_PIECES).pieces().let { p -> (0 until p.size()).count { p.getBit(it) } }
            wait("pieces moved", 40) { u.mergeSwarms(all, 64); have(b) >= total - 4 }
            assertEquals(0, have(c))
            val out = File(dir, "empty2/pack/film copy.bin").readBytes()
            val first = b.torrentFile().files().fileOffset(1).let { ((32 * 1024 - it % (32 * 1024)) % (32 * 1024)).toInt() }
            assertArrayEquals(film.copyOfRange(first, film.size - 40_000), out.copyOfRange(first, film.size - 40_000))
        } finally {
            sm.stop()
        }
    }

    @Test fun `addresses are read and local ones are never judged`() {
        assertEquals(listOf("1.2.3.4", "2001:db8::1", "1.2.3.4"), listOf("1.2.3.4:6881", "[2001:db8::1]:80", "1.2.3.4").map(TorrentUnique::host))
        assertTrue(listOf("192.168.1.5", "10.0.0.1", "172.20.1.1", "127.0.0.1", "fe80::1").all(TorrentUnique::local) && listOf("8.8.8.8", "172.32.0.1", "2001:db8::1").none(TorrentUnique::local))
    }

    @Test fun `a blocked address cannot connect`(@TempDir dir: File) {
        assumeTrue(loaded)
        val f = File(dir, "s/data.bin").apply { parentFile.mkdirs(); writeBytes(ByteArray(3_000_000).also { Random(3).nextBytes(it) }) }
        val seed = session(0); val leech = session(0)
        try {
            val ti = torrent(f, 32 * 1024)
            val s = add(seed, ti, f.parentFile)
            wait("seed checked") { s.status(true).isFinished }
            val u = TorrentUnique()
            u.blocked["127.0.0.1"] = Long.MAX_VALUE to "test"
            u.apply(seed)
            val l = add(leech, ti, File(dir, "l").apply { mkdirs() })
            val port = org.libtorrent4j.SessionHandle(seed.swig()).listenPort
            l.swig().connect_peer(org.libtorrent4j.TcpEndpoint("127.0.0.1", port).swig())
            Thread.sleep(1_500)
            assertEquals(0L, l.status(true).totalDone())
            u.blocked["127.0.0.1"] = 0L to "test"
            assertTrue(u.judgePeers(seed, mapOf("s" to s), PeerRules.parse(""), 5, 1))
            wait("connected after the block ended", 30) { l.swig().connect_peer(org.libtorrent4j.TcpEndpoint("127.0.0.1", port).swig()); Thread.sleep(300); l.status(true).isFinished }
        } finally {
            leech.stop(); seed.stop()
        }
    }

    @Test fun `a torrent with a tracker inside I2P goes to the I2P app`(@TempDir dir: File) {
        assumeTrue(loaded)
        val heard = java.util.concurrent.CopyOnWriteArrayList<String>()
        val sam = java.net.ServerSocket(0, 50, java.net.InetAddress.getByName("127.0.0.1"))
        val name = "A".repeat(516)
        Thread {
            while (!sam.isClosed) {
                val k = try { sam.accept() } catch (e: java.io.IOException) { break }
                Thread {
                    try {
                        val r = k.getInputStream().bufferedReader(Charsets.ISO_8859_1)
                        fun say(t: String) { k.getOutputStream().write("$t\n".toByteArray()); k.getOutputStream().flush() }
                        while (true) {
                            val l = r.readLine() ?: break
                            heard += l
                            when {
                                l.startsWith("HELLO") -> say("HELLO REPLY RESULT=OK VERSION=3.1")
                                l.startsWith("SESSION CREATE") -> say("SESSION STATUS RESULT=OK DESTINATION=$name")
                                l.startsWith("NAMING LOOKUP") -> say("NAMING REPLY RESULT=OK NAME=${l.substringAfter("NAME=").substringBefore(' ')} VALUE=$name")
                                l.startsWith("STREAM CONNECT") -> say("STREAM STATUS RESULT=OK")
                            }
                        }
                    } catch (e: java.io.IOException) {
                    }
                }.start()
            }
        }.start()
        val sm = session(0)
        try {
            val sp = SettingsPack()
            sp.setString(settings_pack.string_types.i2p_hostname.swigValue(), "127.0.0.1")
            sp.setInteger(settings_pack.int_types.i2p_port.swigValue(), sam.localPort)
            sm.applySettings(sp)
            wait("I2P session") { heard.any { it.startsWith("SESSION CREATE") } }
            val f = File(dir, "x/film.bin").apply { parentFile.mkdirs(); writeBytes(ByteArray(100_000)) }
            val ti = TorrentInfo(TorrentBuilder().path(f).pieceSize(16 * 1024).flags(TorrentBuilder.V1_ONLY).generate().entry().bencode())
            // libtorrent 2.1 keeps trackers outside TorrentInfo.
            add(sm, ti, File(dir, "empty").apply { mkdirs() }).addTracker(org.libtorrent4j.AnnounceEntry("http://tracker.i2p/announce"))
            try { wait("the tracker asked through I2P", 25) { heard.any { it.startsWith("GET /announce") } } } catch (e: AssertionError) { throw AssertionError("heard: ${heard.map { it.take(160) }}") }
            assertTrue(heard.any { it.startsWith("STREAM CONNECT") })
        } finally {
            sm.stop()
            sam.close()
        }
    }
}
