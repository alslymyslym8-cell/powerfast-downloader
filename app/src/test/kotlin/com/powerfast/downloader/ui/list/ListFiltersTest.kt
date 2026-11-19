package com.powerfast.downloader.ui.list

import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ListFiltersTest {
    private val zone = ZoneId.of("Asia/Aden")
    private val first = LocalDate.of(2026, 11, 1)
    private val midnight = first.atStartOfDay(zone).toInstant().toEpochMilli()

    private fun item(i: Int): DownloadItem = DownloadItem(
        id = i.toLong(), url = "https://example.org/" + i, fileName = if (i % 2 == 0) "مقطع.mp3" else "notes.txt",
        mimeType = null, totalBytes = (5 - i).toLong(), downloadedBytes = 0, bytesPerSecond = 0,
        etaSeconds = null, state = listOf(DownloadState.COMPLETED, DownloadState.FAILED, DownloadState.QUEUED)[i % 3],
        failure = null, failureDetail = null, resumable = true, connections = 1, segments = emptyList(),
        queuePosition = i, networkRule = NetworkRule.ANY, destinationLabel = "", createdAtMillis = midnight + i * 3_600_000L,
        completedAtMillis = null, checksum = null, checksumVerified = null,
    )

    @Test fun categoryStateAndLocalDatesOnTenThousandRecords() {
        val rows = (0 until 10_000).map(::item)
        val result = filterItems(rows, "audio", DownloadState.QUEUED,
            first.plusDays(1).toEpochDay(), first.plusDays(7).toEpochDay(), zone)
        val expected = (24 until 192).filter { it % 2 == 0 && it % 3 == 2 }.map { it.toLong() }
        assertEquals(expected, result.map { it.id })
        assertEquals(24, filterItems(rows, null, null, first.toEpochDay(), first.toEpochDay(), zone).size)
    }

    @Test fun allSortKeysAndDirections() {
        val rows = (0..2).map(::item).reversed()
        val expected = mapOf(SortKey.ORDER to listOf(0L, 1L, 2L), SortKey.TIME to listOf(0L, 1L, 2L),
            SortKey.SIZE to listOf(2L, 1L, 0L), SortKey.NAME to listOf(1L, 0L, 2L),
            SortKey.CATEGORY to listOf(0L, 2L, 1L))
        val reverse = mapOf(SortKey.ORDER to listOf(2L, 1L, 0L), SortKey.TIME to listOf(2L, 1L, 0L),
            SortKey.SIZE to listOf(0L, 1L, 2L), SortKey.NAME to listOf(0L, 2L, 1L),
            SortKey.CATEGORY to listOf(1L, 0L, 2L))
        for (key in SortKey.entries) {
            assertEquals(expected[key], sortItems(rows, key, false).map { it.id })
            assertEquals(reverse[key], sortItems(rows, key, true).map { it.id })
        }
    }

    @Test fun clearGroupsResolveExactlyTheMatchingIds() {
        val rows = (0..4).map(::item)
        assertEquals(listOf(0L, 3L), purgeIds(rows, PurgeGroup.FINISHED))
        assertEquals(listOf(1L, 4L), purgeIds(rows, PurgeGroup.FAILED))
        assertEquals(rows.map { it.id }, purgeIds(rows, PurgeGroup.ALL))
    }
}
