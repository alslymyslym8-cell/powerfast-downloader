package com.powerfast.downloader.integration

import android.os.Bundle
import com.powerfast.browser.logic.BridgeListRules
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
import com.powerfast.model.NetworkRule

/**
 * The download list as one Bundle of parallel arrays (r1b: browser process ← main process). Only what a list
 * row shows crosses the process border: no headers, no cookies, and addresses without their query string.
 */
internal object BridgeList {
    private const val K_IDS = "l_id"
    private const val K_URLS = "l_url"
    private const val K_NAMES = "l_name"
    private const val K_MIMES = "l_mime"
    private const val K_STATES = "l_state"
    private const val K_FAILURES = "l_fail"
    private const val K_TOTAL = "l_total"
    private const val K_DONE = "l_done"
    private const val K_SPEED = "l_speed"
    private const val K_ETA = "l_eta"
    private const val K_CREATED = "l_created"
    private const val K_COMPLETED = "l_completed"
    private const val K_QUEUE = "l_queue"
    private const val K_RESUMABLE = "l_resumable"
    private const val K_DEST = "l_dest"

    fun write(out: Bundle, all: List<DownloadItem>) {
        val items = BridgeListRules.select(all)
        out.putLongArray(K_IDS, LongArray(items.size) { items[it].id })
        out.putStringArray(K_URLS, Array(items.size) { BridgeListRules.shortUrl(items[it].url) })
        out.putStringArray(K_NAMES, Array(items.size) { BridgeListRules.shortText(items[it].fileName) })
        out.putStringArray(K_MIMES, Array(items.size) { BridgeListRules.shortText(items[it].mimeType) })
        out.putStringArray(K_STATES, Array(items.size) { items[it].state.name })
        out.putStringArray(K_FAILURES, Array(items.size) { items[it].failure?.name ?: "" })
        out.putLongArray(K_TOTAL, LongArray(items.size) { items[it].totalBytes ?: -1L })
        out.putLongArray(K_DONE, LongArray(items.size) { items[it].downloadedBytes })
        out.putLongArray(K_SPEED, LongArray(items.size) { items[it].bytesPerSecond })
        out.putLongArray(K_ETA, LongArray(items.size) { items[it].etaSeconds ?: -1L })
        out.putLongArray(K_CREATED, LongArray(items.size) { items[it].createdAtMillis })
        out.putLongArray(K_COMPLETED, LongArray(items.size) { items[it].completedAtMillis ?: -1L })
        out.putIntArray(K_QUEUE, IntArray(items.size) { items[it].queuePosition })
        out.putBooleanArray(K_RESUMABLE, BooleanArray(items.size) { items[it].resumable })
        out.putStringArray(K_DEST, Array(items.size) { BridgeListRules.shortText(items[it].destinationLabel) })
    }

    fun read(b: Bundle): List<DownloadItem> {
        val ids = b.getLongArray(K_IDS) ?: return emptyList()
        val urls = b.getStringArray(K_URLS)
        val names = b.getStringArray(K_NAMES)
        val mimes = b.getStringArray(K_MIMES)
        val states = b.getStringArray(K_STATES)
        val failures = b.getStringArray(K_FAILURES)
        val total = b.getLongArray(K_TOTAL)
        val done = b.getLongArray(K_DONE)
        val speed = b.getLongArray(K_SPEED)
        val eta = b.getLongArray(K_ETA)
        val created = b.getLongArray(K_CREATED)
        val completed = b.getLongArray(K_COMPLETED)
        val queue = b.getIntArray(K_QUEUE)
        val resumable = b.getBooleanArray(K_RESUMABLE)
        val dest = b.getStringArray(K_DEST)
        return ids.indices.map { i ->
            DownloadItem(
                id = ids[i],
                url = urls?.getOrNull(i) ?: "",
                fileName = names?.getOrNull(i) ?: "",
                mimeType = mimes?.getOrNull(i)?.takeIf { it.isNotEmpty() },
                totalBytes = total?.getOrNull(i)?.takeIf { it >= 0 },
                downloadedBytes = done?.getOrNull(i) ?: 0L,
                bytesPerSecond = speed?.getOrNull(i) ?: 0L,
                etaSeconds = eta?.getOrNull(i)?.takeIf { it >= 0 },
                state = states?.getOrNull(i)?.let { n -> DownloadState.values().firstOrNull { it.name == n } } ?: DownloadState.QUEUED,
                failure = failures?.getOrNull(i)?.takeIf { it.isNotEmpty() }?.let { n -> FailureKind.values().firstOrNull { it.name == n } },
                failureDetail = null,
                resumable = resumable?.getOrNull(i) ?: false,
                connections = 0,
                segments = emptyList(),
                queuePosition = queue?.getOrNull(i) ?: 0,
                networkRule = NetworkRule.ANY,
                destinationLabel = dest?.getOrNull(i) ?: "",
                createdAtMillis = created?.getOrNull(i) ?: 0L,
                completedAtMillis = completed?.getOrNull(i)?.takeIf { it >= 0 },
                checksum = null,
                checksumVerified = null,
            )
        }
    }
}
