package com.powerfast.browser.logic

import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule

/**
 * Rows of other engines for the floating window (C-0176, r1b). The window only reads name, bytes, speed and
 * state, so a torrent or a stream job is shown as a running row; ids are negative so they never collide with
 * download ids.
 */
object OverlayExtras {
    fun row(index: Int, name: String, totalBytes: Long?, doneBytes: Long, bytesPerSecond: Long): DownloadItem = DownloadItem(
        id = -(index.toLong() + 1),
        url = "",
        fileName = name,
        mimeType = null,
        totalBytes = totalBytes?.takeIf { it > 0 },
        downloadedBytes = doneBytes.coerceAtLeast(0),
        bytesPerSecond = bytesPerSecond.coerceAtLeast(0),
        etaSeconds = null,
        state = DownloadState.RUNNING,
        failure = null,
        failureDetail = null,
        resumable = true,
        connections = 0,
        segments = emptyList(),
        queuePosition = index,
        networkRule = NetworkRule.ANY,
        destinationLabel = "",
        createdAtMillis = 0,
        completedAtMillis = null,
        checksum = null,
        checksumVerified = null,
    )

    /**
     * Total size of a segmented stream from what is known: bytes so far scaled by the parts still to come.
     * Null until at least one part is done (then the window shows no percentage instead of a wrong one).
     */
    fun estimateStreamTotal(bytes: Long, partsDone: Int, partsTotal: Int): Long? {
        if (bytes <= 0 || partsDone <= 0 || partsTotal <= 0 || partsDone > partsTotal) return null
        val estimate = bytes.toDouble() * partsTotal / partsDone
        return if (estimate >= Long.MAX_VALUE.toDouble()) null else maxOf(bytes, estimate.toLong())
    }
}
