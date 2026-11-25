package com.powerfast.torrent

import com.powerfast.torrent.logic.EdgePieces
import com.powerfast.torrent.logic.SiteProfiles
import com.powerfast.torrent.logic.TorrentFilter
import com.powerfast.torrent.logic.TorrentFilters
import com.powerfast.torrent.logic.TorrentSiteProfile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

private fun item(
    id: String,
    state: TorrentState,
    wanted: Long = 100,
    done: Long = 0,
    completedAt: Long? = null,
    hasMetadata: Boolean = true,
) = TorrentItem(
    id = id, name = id, state = state, progress = 0f, totalWanted = wanted, doneBytes = done, downloadRate = 0,
    uploadRate = 0, uploadedBytes = 0, downloadedBytes = 0, ratio = 0.0, seedingSeconds = 0, peers = 0, seeds = 0,
    etaSeconds = null, sequential = false, error = null, destinationLabel = "", addedAtMillis = 0,
    completedAtMillis = completedAt, downloadLimit = null, uploadLimit = null, queuePosition = 0,
    hasMetadata = hasMetadata, availability = 0f, publishedUris = emptyList(),
)

class TorrentFiltersTest {
    private val list = listOf(
        item("down", TorrentState.DOWNLOADING, done = 10),
        item("meta", TorrentState.FETCHING_METADATA, wanted = 0, hasMetadata = false),
        item("queued", TorrentState.QUEUED),
        item("seed", TorrentState.SEEDING, done = 100),
        item("done", TorrentState.COMPLETED, done = 100, completedAt = 5),
        item("pausedHalf", TorrentState.PAUSED, done = 50),
        item("pausedFull", TorrentState.PAUSED, done = 100),
        item("err", TorrentState.ERROR, done = 100),
        item("waitDone", TorrentState.WAITING_NETWORK, done = 100, completedAt = 9),
    )

    private fun ids(f: TorrentFilter) = TorrentFilters.apply(f, list).map { it.id }

    @Test fun `all keeps the list as it is`() {
        assertEquals(list, TorrentFilters.apply(TorrentFilter.ALL, list))
    }

    @Test fun `downloading holds unfinished active torrents only`() {
        assertEquals(listOf("down", "meta", "queued"), ids(TorrentFilter.DOWNLOADING))
    }

    @Test fun `seeding holds only torrents that upload now`() {
        assertEquals(listOf("seed"), ids(TorrentFilter.SEEDING))
    }

    @Test fun `completed holds every finished torrent that has no error`() {
        assertEquals(listOf("seed", "done", "pausedFull", "waitDone"), ids(TorrentFilter.COMPLETED))
    }

    @Test fun `paused holds unfinished paused torrents`() {
        assertEquals(listOf("pausedHalf"), ids(TorrentFilter.PAUSED))
    }

    @Test fun `errors and counts`() {
        assertEquals(listOf("err"), ids(TorrentFilter.ERRORS))
        val c = TorrentFilters.counts(list)
        assertEquals(9, c[TorrentFilter.ALL])
        assertEquals(3, c[TorrentFilter.DOWNLOADING])
        assertEquals(1, c[TorrentFilter.SEEDING])
        assertEquals(4, c[TorrentFilter.COMPLETED])
    }

    @Test fun `unknown filter name falls back to all`() {
        assertEquals(TorrentFilter.ALL, TorrentFilters.byName("nope"))
        assertEquals(TorrentFilter.ALL, TorrentFilters.byName(null))
        assertEquals(TorrentFilter.SEEDING, TorrentFilters.byName("SEEDING"))
    }

    @Test fun `a magnet without metadata is never complete`() {
        assertFalse(TorrentFilters.isComplete(item("m", TorrentState.PAUSED, wanted = 0, done = 0, hasMetadata = false)))
    }
}

class EdgePiecesTest {
    private val mb = 1024L * 1024

    @Test fun `first and last two megabytes of a large file`() {
        // 100 MiB file at offset 0, 1 MiB pieces: pieces 0,1 and 98,99.
        assertEquals(listOf(0, 1, 98, 99), EdgePieces.forFile(0, 100 * mb, mb.toInt(), 100))
    }

    @Test fun `file that starts in the middle of a piece`() {
        // offset 1.5 MiB, size 10 MiB, 1 MiB pieces: first edge covers bytes 1.5..3.5 -> pieces 1,2,3; last edge 9.5..11.5 -> 9,10,11.
        val got = EdgePieces.forFile(mb + mb / 2, 10 * mb, mb.toInt(), 20)
        assertEquals(listOf(1, 2, 3, 9, 10, 11), got)
    }

    @Test fun `big pieces give one piece per end`() {
        assertEquals(listOf(0, 3), EdgePieces.forFile(0, 64 * mb, (16 * mb).toInt(), 4))
    }

    @Test fun `small files and bad input give nothing`() {
        assertTrue(EdgePieces.forFile(0, 1 * mb, mb.toInt(), 1).isEmpty())
        assertTrue(EdgePieces.forFile(0, 0, mb.toInt(), 10).isEmpty())
        assertTrue(EdgePieces.forFile(-1, 100 * mb, mb.toInt(), 100).isEmpty())
        assertTrue(EdgePieces.forFile(0, 100 * mb, 0, 100).isEmpty())
        assertTrue(EdgePieces.forFile(0, 100 * mb, mb.toInt(), 0).isEmpty())
    }

    @Test fun `piece index never leaves the torrent`() {
        // A file that claims to end after the last piece is clamped.
        val got = EdgePieces.forFile(0, 100 * mb, mb.toInt(), 50)
        assertTrue(got.all { it in 0..49 })
    }

    @Test fun `torrent union skips unwanted files and is capped`() {
        val files = listOf(
            EdgePieces.FileSpan(0, 20 * mb, wanted = true),
            EdgePieces.FileSpan(20 * mb, 20 * mb, wanted = false),
            EdgePieces.FileSpan(40 * mb, 20 * mb, wanted = true),
        )
        assertEquals(listOf(0, 1, 18, 19, 40, 41, 58, 59), EdgePieces.forTorrent(files, mb.toInt(), 60))
        assertEquals(3, EdgePieces.forTorrent(files, mb.toInt(), 60, maxPieces = 3).size)
    }
}

class SiteProfilesTest {
    private val a = TorrentSiteProfile("A", "tracker.example.org", downloadLimit = 1000, seed = false, sequential = true)
    private val wild = TorrentSiteProfile("W", "*.linux.org", uploadLimit = 2000, ratioLimit = 1.5, timeLimitMinutes = 30)

    @Test fun `host of tracker urls`() {
        assertEquals("tracker.example.org", SiteProfiles.hostOf("udp://Tracker.Example.org:6969/announce"))
        assertEquals("t.linux.org", SiteProfiles.hostOf("https://t.linux.org/announce?x=1"))
        assertNull(SiteProfiles.hostOf("not a url"))
    }

    @Test fun `exact and wildcard patterns`() {
        assertTrue(SiteProfiles.matches("tracker.example.org", "tracker.example.org"))
        assertFalse(SiteProfiles.matches("tracker.example.org", "x.tracker.example.org"))
        assertTrue(SiteProfiles.matches("*.linux.org", "linux.org"))
        assertTrue(SiteProfiles.matches("*.linux.org", "a.b.linux.org"))
        assertFalse(SiteProfiles.matches("*.linux.org", "notlinux.org"))
        assertFalse(SiteProfiles.matches("", "linux.org"))
    }

    @Test fun `pattern is cleaned`() {
        assertEquals("tracker.example.org", SiteProfiles.normalisePattern(" HTTPS://Tracker.Example.org:443/announce "))
        assertEquals("*.example.org", SiteProfiles.normalisePattern("*.example.org"))
        assertEquals("", SiteProfiles.normalisePattern("bad host!"))
        assertEquals("", SiteProfiles.normalisePattern("*."))
    }

    @Test fun `first matching profile wins and no tracker means no profile`() {
        val trackers = listOf("udp://other.net:1/announce", "http://a.linux.org/announce", "http://tracker.example.org/a")
        assertEquals(a, SiteProfiles.find(listOf(a, wild), trackers))
        assertEquals(wild, SiteProfiles.find(listOf(wild, a), trackers))
        assertNull(SiteProfiles.find(listOf(a, wild), emptyList()))
        assertNull(SiteProfiles.find(listOf(a), listOf("http://nobody.net/announce")))
    }

    @Test fun `profile fills only what the user left open`() {
        val open = SiteProfiles.apply(a, AddTorrentOptions())
        assertEquals(true, open.sequential)
        assertEquals(1000L, open.downloadLimit)
        assertEquals(false, open.seeding?.seed)
        val chosen = SiteProfiles.apply(a, AddTorrentOptions(sequential = false, downloadLimit = 5, seeding = SeedingOverride(seed = true)))
        assertEquals(false, chosen.sequential)
        assertEquals(5L, chosen.downloadLimit)
        assertEquals(true, chosen.seeding?.seed)
        val w = SiteProfiles.apply(wild, AddTorrentOptions())
        assertEquals(1.5, w.seeding?.ratioLimit)
        assertEquals(30, w.seeding?.timeLimitMinutes)
        assertNull(w.sequential)
        assertEquals(AddTorrentOptions(), SiteProfiles.apply(null, AddTorrentOptions()))
        assertNull(SiteProfiles.apply(TorrentSiteProfile("n", "x.org"), AddTorrentOptions()).seeding)
    }

    @Test fun `text round trip and broken lines`() {
        val named = a.copy(name = "My site & more = yes")
        val text = SiteProfiles.encode(listOf(named, wild))
        assertEquals(listOf(named, wild), SiteProfiles.decode(text))
        assertEquals(listOf(wild), SiteProfiles.decode("garbage\nname=x&host=\n" + SiteProfiles.encode(listOf(wild))))
        assertTrue(SiteProfiles.decode(null).isEmpty())
        assertTrue(SiteProfiles.decode("").isEmpty())
    }
}

class TorrentLinkRulesTest {
    private val rules = com.powerfast.torrent.logic.TorrentLinkRules

    @Test fun `torrent link by ending or by type`() {
        assertTrue(rules.looksLikeTorrentLink("https://example.org/files/Ubuntu.TORRENT?x=1#y", null))
        assertTrue(rules.looksLikeTorrentLink(" http://example.org/dl?id=7 ", "application/x-bittorrent; charset=binary"))
        assertFalse(rules.looksLikeTorrentLink("https://example.org/dl?id=7", "application/octet-stream"))
        assertFalse(rules.looksLikeTorrentLink("https://example.org/a.zip?name=x.torrent", null))
        assertFalse(rules.looksLikeTorrentLink("ftp://example.org/a.torrent", null))
        assertFalse(rules.looksLikeTorrentLink("magnet:?xt=urn:btih:abc", "application/x-bittorrent"))
        assertFalse(rules.looksLikeTorrentLink("https://site.torrent", null))
    }

    @Test fun `torrent bytes are one dictionary with an info key`() {
        val good = "d8:announce18:http://t.example/a4:infod6:lengthi1e4:name1:a12:piece lengthi16384e6:pieces0:ee".toByteArray()
        assertTrue(rules.looksLikeTorrentFile(good))
        assertFalse(rules.looksLikeTorrentFile("<html><body>Please sign in</body></html>".toByteArray()))
        assertFalse(rules.looksLikeTorrentFile("d3:foo3:bar3:baz3:quxe".toByteArray()))
        assertFalse(rules.looksLikeTorrentFile(ByteArray(0)))
        assertFalse(rules.looksLikeTorrentFile(good.copyOf(good.size - 2)))
    }

    @Test fun `display name from the link`() {
        assertEquals("Ubuntu 24.04", rules.displayName("https://example.org/f/Ubuntu%2024.04.torrent?x=1"))
        assertEquals("a+b", rules.displayName("https://example.org/a+b.torrent"))
        assertNull(rules.displayName("https://example.org/"))
        assertNull(rules.displayName("https://example.org/.torrent"))
    }
}

class TorrentRecordTableTest {
    private val idA = "a".repeat(40)
    private val idB = "b".repeat(40)

    private class FakeTable : com.powerfast.torrent.logic.TorrentRecordTable {
        val rows = LinkedHashMap<String, com.powerfast.torrent.logic.TorrentRecord>()
        var failUpsert = false
        override fun upsert(record: com.powerfast.torrent.logic.TorrentRecord) {
            if (failUpsert) throw IllegalStateException("table down")
            rows[record.id] = record
        }
        override fun delete(id: String) { rows.remove(id) }
        override fun get(id: String) = rows[id]
        override fun all() = rows.values.toList()
    }

    private fun record(id: String, added: Long = 1) = com.powerfast.torrent.logic.TorrentRecord(
        id = id, addedAtMillis = added, savePath = "/data/$id", userPaused = true, comment = "line one\nline two",
        seeding = SeedingOverride(seed = false, ratioLimit = 1.5, timeLimitMinutes = 10, action = SeedLimitAction.REMOVE),
        publishedUris = listOf("content://x/1", "content://x/2"), publishedFiles = setOf(3, 1),
        downloadLimit = 100, uploadLimit = 200, completedAtMillis = 7, creationDateSeconds = 9, createdBy = "tool",
    )

    @Test fun `old meta files move into the table once and are deleted`(@org.junit.jupiter.api.io.TempDir dir: java.io.File) {
        val files = com.powerfast.torrent.logic.TorrentStore(dir)
        files.writeRecord(record(idA))
        files.writeResume(idA, byteArrayOf(1, 2, 3))
        assertTrue(files.metaFile(idA).isFile)

        val table = FakeTable()
        val store = com.powerfast.torrent.logic.TorrentStore(dir, table)
        assertEquals(record(idA), table.get(idA))
        assertFalse(store.metaFile(idA).exists())
        assertEquals(record(idA), store.readRecord(idA))
        assertEquals(listOf(idA), store.ids())
    }

    @Test fun `a row already in the table is not overwritten by an old file`(@org.junit.jupiter.api.io.TempDir dir: java.io.File) {
        com.powerfast.torrent.logic.TorrentStore(dir).writeRecord(record(idA, added = 1))
        val table = FakeTable()
        table.upsert(record(idA, added = 99))
        com.powerfast.torrent.logic.TorrentStore(dir, table)
        assertEquals(99L, table.get(idA)?.addedAtMillis)
    }

    @Test fun `a failing table keeps the old file readable`(@org.junit.jupiter.api.io.TempDir dir: java.io.File) {
        com.powerfast.torrent.logic.TorrentStore(dir).writeRecord(record(idA))
        val table = FakeTable().apply { failUpsert = true }
        val store = com.powerfast.torrent.logic.TorrentStore(dir, table)
        assertTrue(store.metaFile(idA).isFile)
        assertEquals(record(idA), store.readRecord(idA))
    }

    @Test fun `writes and deletes go to the table`(@org.junit.jupiter.api.io.TempDir dir: java.io.File) {
        val table = FakeTable()
        val store = com.powerfast.torrent.logic.TorrentStore(dir, table)
        store.writeRecord(record(idB))
        store.writeResume(idB, byteArrayOf(9))
        assertFalse(store.metaFile(idB).exists())
        assertEquals(record(idB), table.get(idB))
        store.delete(idB)
        assertNull(table.get(idB))
        assertFalse(store.resumeFile(idB).exists())
    }

    @Test fun `entity mapping round trip`() {
        val m = com.powerfast.torrent.data.TorrentMetaMapping
        val full = record(idA)
        assertEquals(full, m.toRecord(m.toEntity(full)))
        val bare = com.powerfast.torrent.logic.TorrentRecord(id = idB, addedAtMillis = 5, savePath = "/p")
        assertEquals(bare, m.toRecord(m.toEntity(bare)))
        assertEquals("1,3", m.toEntity(full).publishedFiles)
    }
}
