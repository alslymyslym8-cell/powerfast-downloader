package com.powerfast.torrent

import com.powerfast.model.NetworkRule
import com.powerfast.torrent.logic.Check
import com.powerfast.torrent.logic.FileSort
import com.powerfast.torrent.logic.FileTree
import com.powerfast.torrent.logic.MagnetLink
import com.powerfast.torrent.logic.NetworkDecision
import com.powerfast.torrent.logic.NetworkGate
import com.powerfast.torrent.logic.NetworkSnapshot
import com.powerfast.torrent.logic.PieceMap
import com.powerfast.torrent.logic.PriorityMapping
import com.powerfast.torrent.logic.ProxyPlan
import com.powerfast.torrent.logic.SeedDecision
import com.powerfast.torrent.logic.SeedingInput
import com.powerfast.torrent.logic.SeedingRules
import com.powerfast.torrent.logic.SessionConfig
import com.powerfast.torrent.logic.SettingsCodec
import com.powerfast.torrent.logic.TorrentNames
import com.powerfast.torrent.logic.TorrentRecord
import com.powerfast.torrent.logic.TorrentStore
import com.powerfast.torrent.logic.TrackerRules
import com.powerfast.torrent.logic.WatchFolderRules
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.io.File

class MagnetLinkTest {
    private val hex = "c9e15763f722f23e98a29decdfae341b98d53056"

    @Test fun `parses v1 hex magnet with name trackers and web seeds`() {
        val m = MagnetLink.parse("magnet:?xt=urn:btih:${hex.uppercase()}&dn=Cosmos+Laundromat&tr=udp%3A%2F%2Fexplodie.org%3A6969&tr.1=wss%3A%2F%2Ftracker.btorrent.xyz&ws=https%3A%2F%2Fexample.org%2F&xl=1234")
        assertEquals(hex, m.infoHashV1)
        assertNull(m.infoHashV2)
        assertEquals("Cosmos Laundromat", m.displayName)
        assertEquals(listOf("udp://explodie.org:6969", "wss://tracker.btorrent.xyz"), m.trackers)
        assertEquals(listOf("https://example.org/"), m.webSeeds)
        assertEquals(1234L, m.exactLength)
        assertEquals(hex, m.id)
    }

    @Test fun `parses base32 v1 hash`() {
        // base32 of the 20 bytes c9e1…3056
        val m = MagnetLink.parse("magnet:?xt=urn:btih:ZHQVOY7XELZD5GFCTXWN7LRUDOMNKMCW")
        assertEquals(hex, m.infoHashV1)
    }

    @Test fun `parses v2 and hybrid links`() {
        val v2 = "caf1e1c30e81cb361b9ee167c4aa64228a7fa4fa9f6105232b28ad099f3a302e"
        val only = MagnetLink.parse("magnet:?xt=urn:btmh:1220$v2&dn=bittorrent-v2-test")
        assertNull(only.infoHashV1)
        assertEquals(v2, only.infoHashV2)
        assertEquals(v2.substring(0, 40), only.id)
        val hybrid = MagnetLink.parse("magnet:?xt=urn:btih:$hex&xt=urn:btmh:1220$v2")
        assertEquals(hex, hybrid.id)
        assertEquals(v2, hybrid.infoHashV2)
    }

    @Test fun `rejects links without a usable hash`() {
        assertThrows<IllegalArgumentException> { MagnetLink.parse("https://example.org") }
        assertThrows<IllegalArgumentException> { MagnetLink.parse("magnet:?dn=nothing") }
        assertThrows<IllegalArgumentException> { MagnetLink.parse("magnet:?xt=urn:btih:1234") }
        assertThrows<IllegalArgumentException> { MagnetLink.parse("magnet:?xt=urn:btih:" + "z".repeat(40)) }
        assertThrows<IllegalArgumentException> { MagnetLink.parse("magnet:?xt=urn:btmh:1114" + "a".repeat(64)) }
    }

    @Test fun `rebuilds a filtered link that parses back`() {
        val m = MagnetLink.parse("magnet:?xt=urn:btih:$hex&dn=a b&tr=udp://t:1&tr=https://t/announce")
        val back = MagnetLink.parse(m.toUri(trackers = listOf("https://t/announce"), webSeeds = emptyList()))
        assertEquals(hex, back.infoHashV1)
        assertEquals("a b", back.displayName)
        assertEquals(listOf("https://t/announce"), back.trackers)
    }
}

class PriorityAndTreeTest {
    @Test fun `priority mapping round trips and covers libtorrent range`() {
        FilePriority.entries.forEach { assertEquals(it, PriorityMapping.fromLibtorrent(PriorityMapping.toLibtorrent(it))) }
        assertEquals(FilePriority.SKIP, PriorityMapping.fromLibtorrent(0))
        assertEquals(FilePriority.LOW, PriorityMapping.fromLibtorrent(2))
        assertEquals(FilePriority.NORMAL, PriorityMapping.fromLibtorrent(4))
        assertEquals(FilePriority.HIGH, PriorityMapping.fromLibtorrent(7))
    }

    @Test fun `vector fills defaults and ignores bad indices`() {
        val v = PriorityMapping.vector(4, mapOf(1 to FilePriority.SKIP, 3 to FilePriority.HIGH, 9 to FilePriority.SKIP))
        assertEquals(listOf(4, 0, 4, 7), v.toList())
        assertEquals(30L, PriorityMapping.selectedBytes(listOf(10, 100, 20), mapOf(1 to FilePriority.SKIP)))
    }

    private fun f(i: Int, p: String, size: Long) = TorrentFileInfo(i, p, p, size, FilePriority.NORMAL, 0)

    @Test fun `folder checkbox is tri-state and toggles all children`() {
        val files = listOf(f(0, "ubuntu/iso/a.iso", 100), f(1, "ubuntu/iso/b.iso", 50), f(2, "ubuntu/SHA256SUMS", 1))
        var prio = emptyMap<Int, FilePriority>()
        var rows = FileTree.rows(files, prio)
        val iso = rows.first { it.isFolder && it.name == "iso" }
        assertEquals(Check.ALL, iso.check)
        assertEquals(150L, iso.size)
        prio = FileTree.toggle(rows.first { it.key == "#0" }, prio)
        rows = FileTree.rows(files, prio)
        assertEquals(Check.SOME, rows.first { it.name == "iso" }.check)
        prio = FileTree.toggle(rows.first { it.name == "iso" }, prio)
        assertEquals(FilePriority.NORMAL, prio[0])
        assertEquals(FilePriority.NORMAL, prio[1])
        prio = FileTree.toggle(FileTree.rows(files, prio).first { it.name == "iso" }, prio)
        assertEquals(Check.NONE, FileTree.rows(files, prio).first { it.name == "iso" }.check)
    }

    @Test fun `search and sort on a 10000 file list`() {
        val files = (0 until 10_000).map { f(it, "big/dir${it % 10}/file$it.bin", (10_000 - it).toLong()) }
        val hits = FileTree.rows(files, emptyMap(), query = "FILE99", sort = FileSort.SIZE_ASC)
        assertEquals(111, hits.size) // file99, file990-999, file9900-9999
        assertTrue(hits.all { it.name.contains("file99") })
        assertEquals(hits.map { it.size }.sorted(), hits.map { it.size })
        val desc = FileTree.rows(files.take(3), emptyMap(), query = "file", sort = FileSort.NAME_DESC)
        assertEquals(listOf("big/dir2/file2.bin", "big/dir1/file1.bin", "big/dir0/file0.bin"), desc.map { it.name })
    }
}

class SeedingRulesTest {
    private val base = TorrentSettings(seedRatioLimit = 2.0, seedTimeLimitMinutes = 60)
    private fun input(up: Long = 0, secs: Long = 0, metered: Boolean = false, complete: Boolean = true) =
        SeedingInput(complete, up, 1000, 1000, secs, metered)

    @Test fun `not complete is not seeding`() =
        assertEquals(SeedDecision.NotSeeding, SeedingRules.evaluate(base, null, input(complete = false)))

    @Test fun `seeding off stops even with an upload`() =
        assertEquals(SeedDecision.Stop(SeedDecision.Reason.SEEDING_OFF), SeedingRules.evaluate(base.copy(seedingEnabled = false), null, input()))

    @Test fun `per torrent scope overrides the global switch`() {
        assertEquals(SeedDecision.KeepSeeding, SeedingRules.evaluate(base.copy(seedingEnabled = false), SeedingOverride(seed = true), input()))
        assertEquals(SeedDecision.Stop(SeedDecision.Reason.SEEDING_OFF), SeedingRules.evaluate(base, SeedingOverride(seed = false), input()))
    }

    @Test fun `metered network stops by default, not when the user forced seeding`() {
        assertEquals(SeedDecision.Stop(SeedDecision.Reason.METERED_NETWORK), SeedingRules.evaluate(base, null, input(metered = true)))
        assertEquals(SeedDecision.KeepSeeding, SeedingRules.evaluate(base.copy(stopSeedingOnMeteredNetwork = false), null, input(metered = true)))
        assertEquals(SeedDecision.KeepSeeding, SeedingRules.evaluate(base, SeedingOverride(seed = true), input(metered = true)))
    }

    @Test fun `first limit reached applies the action`() {
        assertEquals(SeedDecision.KeepSeeding, SeedingRules.evaluate(base, null, input(up = 1999, secs = 3599)))
        assertEquals(SeedDecision.Stop(SeedDecision.Reason.RATIO_REACHED), SeedingRules.evaluate(base, null, input(up = 2000)))
        assertEquals(SeedDecision.Stop(SeedDecision.Reason.TIME_REACHED), SeedingRules.evaluate(base, null, input(secs = 3600)))
        assertEquals(SeedDecision.Remove(false, SeedDecision.Reason.RATIO_REACHED),
            SeedingRules.evaluate(base.copy(seedLimitAction = SeedLimitAction.REMOVE), null, input(up = 5000)))
        assertEquals(SeedDecision.Remove(true, SeedDecision.Reason.TIME_REACHED),
            SeedingRules.evaluate(base, SeedingOverride(action = SeedLimitAction.REMOVE_WITH_DATA), input(secs = 7200)))
    }

    @Test fun `no limits keep seeding and negative override means unlimited`() {
        val unlimited = base.copy(seedRatioLimit = null, seedTimeLimitMinutes = null)
        assertEquals(SeedDecision.KeepSeeding, SeedingRules.evaluate(unlimited, null, input(up = 1_000_000, secs = 1_000_000)))
        assertEquals(SeedDecision.KeepSeeding, SeedingRules.evaluate(base, SeedingOverride(ratioLimit = -1.0, timeLimitMinutes = -1), input(up = 9999, secs = 99999)))
    }

    @Test fun `ratio uses the larger of downloaded and wanted`() {
        assertEquals(0.5, SeedingRules.ratio(500, 0, 1000))
        assertEquals(0.0, SeedingRules.ratio(500, 0, 0))
    }
}

class TorrentNamesTest {
    @Test fun `hostile paths stay inside the save folder`(@TempDir root: File) {
        val hostile = listOf(
            "../../etc/passwd", "/abs/path.txt", "C:\\Windows\\system32\\x.dll", "a/../../b.txt", "..", ".",
            "dir/CON.txt", "NUL", "na\u202Eme.exe", "ctrl\u0001char", "trailing. . .", "x/y:z*?.txt", "",
        )
        for (p in TorrentNames.fileList(hostile)) {
            assertFalse(p.split('/').any { it == ".." || it == "." || it.isEmpty() }, p)
            assertFalse(p.startsWith("/"), p)
            assertTrue(TorrentNames.isContained(root, p), p)
        }
        assertEquals("etc/passwd", TorrentNames.relativePath("../../etc/passwd"))
        assertEquals("C_/Windows/system32/x.dll", TorrentNames.relativePath("C:\\Windows\\system32\\x.dll"))
        assertEquals("dir/_CON.txt", TorrentNames.relativePath("dir/CON.txt"))
        assertEquals("name.exe", TorrentNames.component("na\u202Eme.exe"))
        assertEquals("trailing", TorrentNames.component("trailing. . ."))
    }

    @Test fun `collisions are renamed case-insensitively`() {
        assertEquals(listOf("a/File.txt", "a/file (2).txt", "a/file (3).txt"),
            TorrentNames.fileList(listOf("a/File.txt", "a/file.txt", "a\\file.txt")))
    }

    @Test fun `long names are cut to 255 UTF-8 bytes keeping the extension`() {
        val n = TorrentNames.component("ع".repeat(300) + ".mkv")
        assertTrue(n.toByteArray(Charsets.UTF_8).size <= 255)
        assertTrue(n.endsWith(".mkv"))
    }

    @Test fun `folder name falls back to id`() {
        assertEquals("abc", TorrentNames.folderName("  ", "abc"))
        assertEquals("abc", TorrentNames.folderName("..", "abc"))
    }
}

class ProxyAndSessionTest {
    private val wifi = NetworkSnapshot(connected = true, wifi = true, metered = false, vpn = false, interfaceName = "wlan0")
    private val cell = NetworkSnapshot(connected = true, wifi = false, metered = true, vpn = false, interfaceName = "rmnet0")

    @Test fun `proxy strings map to plans`() {
        assertEquals(ProxyPlan.Direct, ProxyPlan.from(null))
        assertEquals(ProxyPlan.Direct, ProxyPlan.from(" "))
        assertEquals(ProxyPlan.Proxied(ProxyPlan.Proxied.Type.SOCKS5, "10.0.0.1", 1080, null, null), ProxyPlan.from("socks5://10.0.0.1:1080"))
        assertEquals(ProxyPlan.Proxied(ProxyPlan.Proxied.Type.HTTP, "proxy.lan", 3128, "u", "p@ss"), ProxyPlan.from("http://u:p%40ss@proxy.lan:3128"))
        assertTrue(ProxyPlan.from("socks4://h:1080") is ProxyPlan.Refused)
        assertTrue(ProxyPlan.from("https://h:443") is ProxyPlan.Refused)
        assertTrue(ProxyPlan.from("pac://h:1") is ProxyPlan.Refused)
        assertTrue(ProxyPlan.from("socks5://h") is ProxyPlan.Refused)
        assertTrue(ProxyPlan.from("not a uri ::") is ProxyPlan.Refused)
        assertFalse(ProxyPlan.from("http://u:secret@h:1").toString().contains("secret"))
    }

    @Test fun `behind a proxy nothing can leave directly`() {
        val s = TorrentSettings(dht = true, lsd = true, utp = true, portMapping = true, incomingConnections = true)
        val c = SessionConfig.build(s, ProxyPlan.from("socks5://h:1080"), NetworkDecision.Allowed(null, false))
        assertTrue(c.proxied)
        assertFalse(c.enableDht); assertFalse(c.enableLsd); assertFalse(c.enableUpnp); assertFalse(c.enableNatpmp)
        assertFalse(c.enableIncomingTcp); assertFalse(c.enableIncomingUtp); assertFalse(c.enableOutgoingUtp)
        assertTrue(c.stripUdpTrackers); assertTrue(c.stripWebSeeds)
        assertThrows<IllegalArgumentException> {
            SessionConfig.build(s, ProxyPlan.Refused("x"), NetworkDecision.Allowed(null, false))
        }
    }

    @Test fun `direct session follows the switches`() {
        val s = TorrentSettings(dht = false, lsd = true, utp = false, incomingConnections = false, randomPort = false, listenPort = 40000)
        val c = SessionConfig.build(s, ProxyPlan.Direct, NetworkDecision.Allowed("wlan0", false), budgetDown = 5000, budgetUp = null)
        assertFalse(c.enableDht); assertTrue(c.enableLsd); assertFalse(c.enableOutgoingUtp)
        assertFalse(c.enableIncomingTcp); assertFalse(c.enableUpnp)
        assertEquals("wlan0:40000", c.listenInterfaces)
        assertEquals("wlan0", c.outgoingInterfaces)
        assertEquals(5000, c.downloadRateLimit)
        assertEquals(0, c.uploadRateLimit)
        assertEquals("PowerFast", c.userAgent)
        assertEquals("", SessionConfig.build(s.copy(anonymousMode = true), ProxyPlan.Direct, NetworkDecision.Allowed(null, false)).userAgent)
    }

    @Test fun `rate takes the smaller cap and treats null as unlimited`() {
        assertEquals(0, SessionConfig.rate(null, null))
        assertEquals(100, SessionConfig.rate(100, 200))
        assertEquals(100, SessionConfig.rate(300, 100))
        assertEquals(0, SessionConfig.rate(Long.MAX_VALUE, null))
    }

    @Test fun `network rule gate`() {
        assertEquals(NetworkDecision.Blocked(NetworkDecision.Reason.WAITING_WIFI), NetworkGate.decide(NetworkRule.WIFI_ONLY, false, cell))
        assertEquals(NetworkDecision.Allowed(null, false), NetworkGate.decide(NetworkRule.WIFI_ONLY, false, wifi))
        assertEquals(NetworkDecision.Blocked(NetworkDecision.Reason.WAITING_UNMETERED), NetworkGate.decide(NetworkRule.UNMETERED_ONLY, false, cell))
        assertEquals(NetworkDecision.Allowed("rmnet0", true), NetworkGate.decide(NetworkRule.ANY, true, cell))
        assertEquals(NetworkDecision.Blocked(NetworkDecision.Reason.NO_INTERFACE), NetworkGate.decide(NetworkRule.ANY, true, wifi.copy(interfaceName = null)))
        assertEquals(NetworkDecision.Blocked(NetworkDecision.Reason.NO_NETWORK), NetworkGate.decide(NetworkRule.ANY, false, wifi.copy(connected = false)))
    }

    @Test fun `tracker rules drop webtorrent always and udp behind a proxy`() {
        val own = listOf("udp://a:1", "wss://w", "https://b/announce", "http://c/a", "ftp://x")
        assertEquals(listOf("udp://a:1", "https://b/announce", "http://c/a", "udp://d:2"),
            TrackerRules.prepare(own, listOf("udp://d:2", "http://c/a"), addDefaults = true, proxied = false))
        assertEquals(listOf("https://b/announce", "http://c/a"), TrackerRules.prepare(own, listOf("udp://d:2"), addDefaults = true, proxied = true))
        assertEquals(listOf("udp://a:1", "https://b/announce", "http://c/a"), TrackerRules.prepare(own, listOf("udp://d:2"), addDefaults = false, proxied = false))
        assertEquals(listOf("udp://x:1", "https://y/a"), TrackerRules.parseList("# c\nudp://x:1\n\nhttps://y/a\nhttps://y/a\nws://z"))
    }
}

class StoreAndCodecTest {
    private val id = "c9e15763f722f23e98a29decdfae341b98d53056"

    @Test fun `record and resume round trip atomically`(@TempDir dir: File) {
        val store = TorrentStore(dir)
        val rec = TorrentRecord(id, 42, savePath = "/x/y", publishedUris = listOf("content://a/1", "content://a/2"),
            publishedFiles = setOf(3, 1), seeding = SeedingOverride(seed = true, ratioLimit = 1.5, action = SeedLimitAction.REMOVE),
            downloadLimit = 1000, userPaused = true, comment = "Debian CD\nline=2", createdBy = "mktorrent 1.1", creationDateSeconds = 1700000000)
        store.writeRecord(rec)
        store.writeResume(id, byteArrayOf(1, 2, 3))
        assertEquals(rec, store.readRecord(id))
        assertEquals(listOf<Byte>(1, 2, 3), store.readResume(id)!!.toList())
        assertEquals(listOf(id), store.ids())
        File(dir, "$id.resume.tmp").writeText("half")
        store.cleanTemp()
        assertFalse(File(dir, "$id.resume.tmp").exists())
        store.writeResume(id, byteArrayOf(9))
        assertEquals(listOf<Byte>(9), store.readResume(id)!!.toList())
        store.delete(id)
        assertTrue(store.ids().isEmpty())
        assertThrows<IllegalArgumentException> { store.writeResume("../evil", byteArrayOf()) }
    }

    @Test fun `settings codec round trips and survives garbage`() {
        val s = TorrentSettings(enabled = false, defaultTrackers = listOf("udp://a:1"), seedRatioLimit = null,
            downloadLimit = 1234, encryption = EncryptionMode.REQUIRE, networkRule = NetworkRule.WIFI_ONLY, watchFolderUri = "content://t")
        assertEquals(s, SettingsCodec.decode(SettingsCodec.encode(s)))
        assertEquals(TorrentSettings(), SettingsCodec.decode(mapOf("encryption" to "bogus", "maxConnections" to "x")))
    }

    @Test fun `watched folder picks new torrents and deletes only after success`() {
        val e = listOf(
            WatchFolderRules.Entry("1", "a.torrent", 100, 5), WatchFolderRules.Entry("2", "b.TORRENT", 100, 5),
            WatchFolderRules.Entry("3", "c.txt", 100, 5), WatchFolderRules.Entry("4", "d.torrent", 0, 5),
        )
        assertEquals(listOf("1", "2"), WatchFolderRules.pending(e, emptySet()).map { it.documentId })
        assertEquals(listOf("2"), WatchFolderRules.pending(e, setOf("1@5")).map { it.documentId })
        assertTrue(WatchFolderRules.deleteAfter(true, true))
        assertFalse(WatchFolderRules.deleteAfter(false, true))
        assertFalse(WatchFolderRules.deleteAfter(true, false))
    }

    @Test fun `piece map downsamples`() {
        assertEquals(listOf(1f, 0f, 1f), PieceMap.cells(3, { it != 1 }))
        val cells = PieceMap.cells(2000, { it < 1000 }, maxCells = 4)
        assertEquals(listOf(1f, 1f, 0f, 0f), cells)
        assertTrue(PieceMap.cells(0, { true }).isEmpty())
    }
}
