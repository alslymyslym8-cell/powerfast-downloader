package com.powerfast.downloader.ui.list

import com.powerfast.downloader.integration.StreamEntry
import com.powerfast.model.DownloadState
import com.powerfast.streams.android.StreamJob
import com.powerfast.streams.android.StreamJobState
import com.powerfast.torrent.TorrentItem
import com.powerfast.torrent.TorrentState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransferRowsTest {
    private val completed = StreamJob(42, "https://example.test/index.m3u8", "clip.mp4", "720p", StreamJobState.COMPLETED)

    @Test
    fun libraryExcludesFailedPublication() {
        val success = HostedTransfer.Stream(StreamEntry(completed, listOf("content://videos/42")), 0)
        val failed = HostedTransfer.Stream(StreamEntry(completed, publishFailed = true), 1)
        assertTrue(DownloadsViewModel.inTab(success.item, ListTab.FINISHED))
        assertFalse(DownloadsViewModel.inTab(failed.item, ListTab.FINISHED))
        assertEquals(DownloadState.FAILED, failed.item.state)
    }

    @Test
    fun streamKeepsIdentityWhenOtherTransfersMove() {
        val entry = StreamEntry(completed.copy(state = StreamJobState.MERGING))
        val row = HostedTransfer.Stream(entry, 0)
        assertEquals(HostedTransfer.Stream(entry, 8).key, row.key)
        assertTrue(DownloadsViewModel.inTab(row.item, ListTab.QUEUE))
        assertEquals(DownloadState.VERIFYING, row.item.state)
    }

    @Test
    fun seedingTorrentIsAvailableInLibraryAndUsesNativeKey() {
        val torrent = TorrentItem(
            id = "42", name = "archive.zip", state = TorrentState.SEEDING, progress = 1f,
            totalWanted = 512, doneBytes = 512, downloadRate = 0, uploadRate = 4,
            uploadedBytes = 12, downloadedBytes = 512, ratio = 0.0, seedingSeconds = 1,
            peers = 2, seeds = 1, etaSeconds = null, sequential = false, error = null,
            destinationLabel = "Downloads", addedAtMillis = 10, completedAtMillis = 20,
            downloadLimit = null, uploadLimit = null, queuePosition = 1, hasMetadata = true,
            availability = 1f, publishedUris = listOf("content://files/42"),
        )
        val row = HostedTransfer.Torrent(torrent, 3)
        assertEquals("torrent:42", row.key)
        assertTrue(DownloadsViewModel.inTab(row.item, ListTab.FINISHED))
        assertFalse(DownloadsViewModel.inTab(row.item, ListTab.QUEUE))
        assertEquals(10L, row.item.createdAtMillis)
    }
}
