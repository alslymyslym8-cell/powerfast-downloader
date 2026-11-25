package com.powerfast.torrent.logic

import com.powerfast.torrent.TorrentItem
import com.powerfast.torrent.TorrentState

/** Filters of the torrent list (A-0387 "Torrents" and "Seeding", plus the usual state groups). */
enum class TorrentFilter { ALL, DOWNLOADING, SEEDING, COMPLETED, PAUSED, ERRORS }

object TorrentFilters {
    private val DOWNLOADING = setOf(
        TorrentState.DOWNLOADING, TorrentState.FETCHING_METADATA, TorrentState.CHECKING, TorrentState.QUEUED,
        TorrentState.WAITING_NETWORK,
    )

    /** A torrent is complete when every wanted byte is there (it may still seed, be paused, or wait for the network). */
    fun isComplete(t: TorrentItem): Boolean =
        t.state == TorrentState.SEEDING || t.state == TorrentState.COMPLETED ||
            t.completedAtMillis != null || (t.hasMetadata && t.totalWanted > 0 && t.doneBytes >= t.totalWanted)

    fun matches(filter: TorrentFilter, t: TorrentItem): Boolean = when (filter) {
        TorrentFilter.ALL -> true
        TorrentFilter.ERRORS -> t.state == TorrentState.ERROR
        TorrentFilter.SEEDING -> t.state == TorrentState.SEEDING
        TorrentFilter.COMPLETED -> t.state != TorrentState.ERROR && isComplete(t)
        TorrentFilter.PAUSED -> t.state == TorrentState.PAUSED && !isComplete(t)
        TorrentFilter.DOWNLOADING -> t.state in DOWNLOADING && !isComplete(t)
    }

    fun apply(filter: TorrentFilter, items: List<TorrentItem>): List<TorrentItem> =
        if (filter == TorrentFilter.ALL) items else items.filter { matches(filter, it) }

    /** Number of torrents per filter, for the chip labels. */
    fun counts(items: List<TorrentItem>): Map<TorrentFilter, Int> =
        TorrentFilter.values().associateWith { f -> items.count { matches(f, it) } }

    fun byName(name: String?): TorrentFilter = TorrentFilter.values().firstOrNull { it.name == name } ?: TorrentFilter.ALL
}
