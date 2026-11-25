package com.powerfast.downloader.integration

import com.powerfast.browser.logic.OverlayExtras
import com.powerfast.model.DownloadItem
import com.powerfast.streams.android.StreamJobState
import com.powerfast.torrent.TorrentItem
import com.powerfast.torrent.TorrentState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** Torrents that download and stream jobs that run, as rows for the floating window (C-0176, r1b). */
object OverlayTransfers {
    private val TORRENT_STATES = setOf(TorrentState.DOWNLOADING, TorrentState.FETCHING_METADATA, TorrentState.CHECKING)
    private val STREAM_STATES = setOf(StreamJobState.RESOLVING, StreamJobState.DOWNLOADING, StreamJobState.MERGING)

    fun flow(torrents: Flow<List<TorrentItem>>, streams: Flow<List<StreamEntry>>): Flow<List<DownloadItem>> =
        combine(torrents, streams) { t, s -> rows(t, s) }.distinctUntilChanged()

    fun rows(torrents: List<TorrentItem>, streams: List<StreamEntry>): List<DownloadItem> {
        val out = ArrayList<DownloadItem>()
        for (t in torrents) {
            if (t.state !in TORRENT_STATES) continue
            out += OverlayExtras.row(out.size, t.name, t.totalWanted.takeIf { t.hasMetadata }, t.doneBytes, t.downloadRate)
        }
        for (e in streams) {
            val j = e.job
            if (j.state !in STREAM_STATES) continue
            out += OverlayExtras.row(out.size, j.fileName, OverlayExtras.estimateStreamTotal(j.bytes, j.partsDone, j.partsTotal), j.bytes, j.bytesPerSecond)
        }
        return out
    }
}
