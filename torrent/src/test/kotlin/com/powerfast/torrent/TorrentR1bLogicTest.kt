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
