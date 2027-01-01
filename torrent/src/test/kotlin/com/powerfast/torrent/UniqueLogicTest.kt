package com.powerfast.torrent

import com.powerfast.torrent.logic.AdoptFiles
import com.powerfast.torrent.logic.PeerRules
import com.powerfast.torrent.logic.SwarmMerge
import com.powerfast.torrent.logic.SwarmMerge.FileSpan
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UniqueLogicTest {
    private val mb = 1024L * 1024

    @Test fun `pieces move only where the other torrent has checked every byte`() {
        // The same 8 MB file: alone in B, after a 1.5 MB file in A. Pieces 1 MB and 512 KB.
        val a = SwarmMerge.Torrent("a", mb.toInt(), 9 * mb + mb / 2, listOf(FileSpan(0, 0, mb + mb / 2), FileSpan(1, mb + mb / 2, 8 * mb))) { it == 4 }
        val b = SwarmMerge.Torrent("b", (mb / 2).toInt(), 8 * mb, listOf(FileSpan(0, 0, 8 * mb))) { it in 2..5 }
        val plan = SwarmMerge.plan(listOf(a, b), emptySet(), 99)
        // B's pieces 2 to 5 are bytes 1 to 3 MB of the file = 2.5 to 4.5 MB of A, so only A's piece 3 is complete.
        assertEquals(SwarmMerge.Move("a", 3, "b", 0, 3 * mb - (mb + mb / 2), mb.toInt()), plan.single { it.to == "a" })
        // A's piece 4 is 4 to 5 MB of A = 2.5 to 3.5 MB of the file = B's pieces 5 and 6; 5 is there already.
        assertEquals(listOf(6), plan.filter { it.to == "b" }.map { it.piece })
        assertTrue(SwarmMerge.plan(listOf(a, b), setOf("a/1/b/0", "b/0/a/1"), 99).isEmpty())
        assertEquals(1, SwarmMerge.plan(listOf(a, b), emptySet(), 1).size)
    }

    @Test fun `files of another app are matched by path, then by a unique name`() {
        val files = listOf("Show/e1.mkv" to 100L, "Show/e2.mkv" to 100L, "Show/extra/info.txt" to 10L, "Show/other/info.txt" to 10L)
        val found = listOf(AdoptFiles.Found("torrents/Show/e1.mkv.!qB", 100), AdoptFiles.Found("loose/E2.mkv.part", 60), AdoptFiles.Found("x/info.txt", 10), AdoptFiles.Found("Show/e1.mkv", 500))
        assertEquals(mapOf(0 to 0, 1 to 1, 2 to 2), AdoptFiles.match(files, found))
    }

    private fun peer(client: String = "qBittorrent/4.6", up: Long = 0, progress: Double = 50.0, seconds: Long = 600, size: Long = 100 * mb, private: Boolean = false) =
        PeerRules.Peer(client, "8.8.8.8", up, 0, 0, 0, progress, 10.0, size, seconds, private)

    @Test fun `peer rules combine behaviours`() {
        val d = PeerRules.parse(PeerRules.DEFAULT)
        assertNull(d.match(peer()))
        assertNull(d.match(peer(up = 60 * mb, progress = 60.0)))
        assertNotNull(d.match(peer(up = 101 * mb, progress = 0.5)))
        assertNotNull(d.match(peer(up = 151 * mb, progress = 60.0)))
        assertNotNull(d.match(peer(client = "Xunlei 0.0.1.9")))
        fun fits(rule: String, p: PeerRules.Peer = peer()) = PeerRules.parse(rule).match(p) != null
        assertTrue(fits("not private and (uploaded = 0 or progress > 99%)"))
        assertTrue(fits("uploaded / size * 100 > progress + 1", peer(up = 52 * mb)))
        assertTrue(fits("client matches \"^qbit.*4\\.\""))
        assertTrue(!fits("private = true") && fits("2 + 3 * 2 = 8"))
        assertEquals(2, assertThrows(PeerRules.BadRule::class.java) { PeerRules.parse("# fine\nuploaded >") }.line)
        for (bad in listOf("uploaded", "client > 3", "foo = 1", "(up > 1", "up > 1 up", "up = \"x\"", "up > 1 & down > 1", "client matches \"(\"", "true and 5")) assertThrows(PeerRules.BadRule::class.java, { PeerRules.parse(bad) }, bad)
    }
}

class UniqueSettingsTest {
    @Test fun `new settings survive saving`() {
        val s = TorrentSettings(mergeSwarms = false, peerRulesOn = true, peerRules = "up > 1\ndown > 2", peerBlockHours = 3, bothNetworks = true, dhtIndex = true, i2pPort = 7656)
        assertEquals(s, com.powerfast.torrent.logic.SettingsCodec.decode(com.powerfast.torrent.logic.SettingsCodec.encode(s)))
    }

    @Test fun `two networks are used only when every rule allows it`() {
        val n = com.powerfast.torrent.logic.NetworkSnapshot(true, true, false, false, "wlan0", "rmnet0")
        fun config(n: com.powerfast.torrent.logic.NetworkSnapshot, rule: com.powerfast.model.NetworkRule = com.powerfast.model.NetworkRule.ANY, bind: Boolean = false, proxy: String? = null) =
            com.powerfast.torrent.logic.SessionConfig.build(TorrentSettings(), com.powerfast.torrent.logic.ProxyPlan.from(proxy), com.powerfast.torrent.logic.NetworkGate.decide(rule, bind, n) as com.powerfast.torrent.logic.NetworkDecision.Allowed).let { it.outgoingInterfaces to it.listenInterfaces }
        assertEquals("wlan0,rmnet0" to "wlan0:0,rmnet0:0", config(n))
        val normal = "" to "0.0.0.0:0,[::]:0"
        assertEquals(List(4) { normal }, listOf(config(n.copy(vpn = true)), config(n, com.powerfast.model.NetworkRule.WIFI_ONLY), config(n, proxy = "socks5://h:1080"), config(n.copy(mobileInterface = null))))
        assertEquals("wlan0" to "wlan0:0", config(n, bind = true))
    }

    @Test fun `index search text is made safe`() {
        assertEquals("\"ubuntu*\" \"24*\" \"عربي*\"", com.powerfast.torrent.logic.IndexQuery.fts("ubuntu-24 OR\" عربي".replace("OR", "")))
        assertNull(com.powerfast.torrent.logic.IndexQuery.fts("\"*- "))
    }

    @Test fun `an I2P torrent is never mixed with public trackers`() {
        val i = "http://tracker.i2p/announce"; val o = "udp://open.example:1337"
        assertEquals(listOf(i), com.powerfast.torrent.logic.TrackerRules.prepare(listOf(i), listOf(o), true, false))
        assertEquals(listOf(i, o), com.powerfast.torrent.logic.TrackerRules.prepare(listOf(i, o), emptyList(), false, false))
        assertEquals(listOf(true, true, false, false), listOf(listOf(i) to false, listOf(i, o) to true, listOf(i, o) to false, listOf(o) to true).map { (t, on) -> com.powerfast.torrent.logic.TrackerRules.goesI2p(t, on) })
    }
}
