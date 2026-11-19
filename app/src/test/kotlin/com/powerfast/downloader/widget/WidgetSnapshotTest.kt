package com.powerfast.downloader.widget

import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import org.junit.Assert.*
import org.junit.Test

class WidgetSnapshotTest {
    private fun item(id: Long, state: DownloadState, total: Long? = 20L) = DownloadItem(
        id = id, url = "", fileName = "item-$id", mimeType = null, totalBytes = total, downloadedBytes = 5L,
        bytesPerSecond = 2L, etaSeconds = null, state = state, failure = null, failureDetail = null,
        resumable = true, connections = 1, segments = emptyList(), queuePosition = 0,
        networkRule = NetworkRule.ANY, destinationLabel = "", createdAtMillis = 0L, completedAtMillis = null,
        checksum = null, checksumVerified = null,
    )

    @Test fun activeDownloadsAppearFirstAndStatisticsIncludeTasksOutsideFiveRows() {
        val tasks = (1L..5L).map { item(it, DownloadState.SCHEDULED) } +
            listOf(item(6, DownloadState.RUNNING), item(7, DownloadState.RUNNING, total = null))
        val snapshot = WidgetSnapshot.from(tasks, "22:00-05:00")
        assertEquals(listOf("item-6", "item-7", "item-1", "item-2", "item-3"), snapshot.rows.map { it.name })
        assertEquals(7, snapshot.count)
        assertEquals(5, snapshot.scheduled)
        assertEquals(4L, snapshot.speed)
        assertEquals("22:00-05:00", snapshot.dailyWindow)
        assertEquals(0.25, snapshot.rows.first().fraction!!, 0.0001)
        assertNull(snapshot.rows[1].fraction)
    }

    @Test fun emptyQueueHasNoWidgetRowsOrStaleStatistics() {
        val empty = WidgetSnapshot.from(emptyList(), null)
        assertTrue(empty.rows.isEmpty())
        assertEquals(0L, empty.speed)
        assertEquals(0, empty.scheduled)
    }
}
