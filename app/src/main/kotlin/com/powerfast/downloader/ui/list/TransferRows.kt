package com.powerfast.downloader.ui.list

import com.powerfast.browser.logic.OverlayExtras
import com.powerfast.downloader.integration.StreamEntry
import com.powerfast.downloader.integration.StreamGate
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.streams.android.StreamJobState
import com.powerfast.torrent.TorrentItem
import com.powerfast.torrent.TorrentState

/** Project non-HTTP jobs into ListLogic for sorting and filtering only. Actions always use their native IDs. */
internal sealed interface HostedTransfer {
    val key: String
    val item: DownloadItem

    class Torrent(val torrent: TorrentItem, index: Int) : HostedTransfer {
        override val key = "torrent:${torrent.id}"
        override val item = OverlayExtras.row(
            index, torrent.name, torrent.totalWanted.takeIf { torrent.hasMetadata }, torrent.doneBytes, torrent.downloadRate,
        ).copy(
            state = when (torrent.state) {
                TorrentState.SEEDING, TorrentState.COMPLETED -> DownloadState.COMPLETED
                TorrentState.CHECKING -> DownloadState.VERIFYING
                TorrentState.FETCHING_METADATA -> DownloadState.PROBING
                TorrentState.DOWNLOADING -> DownloadState.RUNNING
                TorrentState.QUEUED -> DownloadState.QUEUED
                TorrentState.PAUSED -> DownloadState.PAUSED
                TorrentState.WAITING_NETWORK -> DownloadState.WAITING_NETWORK
                TorrentState.ERROR -> DownloadState.FAILED
            },
            createdAtMillis = torrent.addedAtMillis,
            completedAtMillis = torrent.completedAtMillis,
            queuePosition = torrent.queuePosition,
        )
    }

    class Stream(val entry: StreamEntry, index: Int) : HostedTransfer {
        override val key = "stream:${entry.job.id}"
        override val item = with(entry.job) {
            OverlayExtras.row(
                index, fileName, OverlayExtras.estimateStreamTotal(bytes, partsDone, partsTotal), bytes, bytesPerSecond,
            ).copy(
                state = when {
                    entry.waitsFor == StreamGate.NETWORK_RULE -> DownloadState.WAITING_WIFI
                    entry.waitsFor == StreamGate.OFFLINE -> DownloadState.WAITING_NETWORK
                    entry.publishFailed || entry.restoreFailed -> DownloadState.FAILED
                    else -> when (state) {
                        StreamJobState.RESOLVING -> DownloadState.PROBING
                        StreamJobState.QUEUED -> DownloadState.QUEUED
                        StreamJobState.DOWNLOADING -> DownloadState.RUNNING
                        StreamJobState.PAUSED -> DownloadState.PAUSED
                        StreamJobState.MERGING -> DownloadState.VERIFYING
                        StreamJobState.COMPLETED -> DownloadState.COMPLETED
                        StreamJobState.FAILED -> DownloadState.FAILED
                        StreamJobState.CANCELLED -> DownloadState.CANCELLED
                    }
                },
            )
        }
    }
}
