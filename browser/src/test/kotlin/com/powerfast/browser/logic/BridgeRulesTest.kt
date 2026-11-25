package com.powerfast.browser.logic

import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeRulesTest {
    private fun item(id: Long, state: DownloadState, queue: Int = 0, created: Long = 0) = DownloadItem(
        id = id, url = "https://example.org/$id", fileName = "f$id", mimeType = null, totalBytes = null, downloadedBytes = 0,
        bytesPerSecond = 0, etaSeconds = null, state = state, failure = null, failureDetail = null, resumable = true,
        connections = 1, segments = emptyList(), queuePosition = queue, networkRule = NetworkRule.ANY,
        destinationLabel = "", createdAtMillis = created, completedAtMillis = null, checksum = null, checksumVerified = null,
    )

    @Test fun unfinishedFirstThenNewest() {
        val list = listOf(
            item(1, DownloadState.COMPLETED, created = 10),
            item(2, DownloadState.RUNNING, queue = 2),
            item(3, DownloadState.PAUSED, queue = 1),
            item(4, DownloadState.FAILED, created = 20),
        )
        assertEquals(listOf(3L, 2L, 4L, 1L), BridgeListRules.select(list).map { it.id })
        assertEquals(listOf(3L, 2L, 4L), BridgeListRules.select(list, 3).map { it.id })
        assertTrue(BridgeListRules.select(list, 0).isEmpty())
    }

    @Test fun listAddressHasNoQuery() {
        assertEquals("https://example.org/a.zip", BridgeListRules.shortUrl("https://example.org/a.zip?token=SECRET#x"))
        assertEquals(BridgeListRules.MAX_TEXT, BridgeListRules.shortUrl("https://example.org/" + "a".repeat(2000)).length)
        assertEquals("", BridgeListRules.shortText(null))
    }

    @Test fun manifestByMimeOrEnding() {
        assertTrue(BridgeListRules.isManifest("https://example.org/play?id=1", "application/vnd.apple.mpegURL; charset=utf-8"))
        assertTrue(BridgeListRules.isManifest("https://example.org/play", "application/dash+xml"))
        assertTrue(BridgeListRules.isManifest("https://example.org/a/master.M3U8?x=1", null))
        assertTrue(BridgeListRules.isManifest("https://example.org/a.mpd#t", "application/octet-stream"))
        assertFalse(BridgeListRules.isManifest("https://example.org/a.mp4", "video/mp4"))
        assertFalse(BridgeListRules.isManifest("https://example.org/a.mp4?next=x.m3u8", null))
    }
}

class AdListJobRulesTest {
    @Test fun offMeansSkip() {
        assertEquals(AdListJobRules.Decision.SKIP, AdListJobRules.decide(adblockEnabled = false, autoUpdate = true, settingsKnown = true))
        assertEquals(AdListJobRules.Decision.SKIP, AdListJobRules.decide(adblockEnabled = true, autoUpdate = false, settingsKnown = true))
        assertFalse(AdListJobRules.wanted(adblockEnabled = false, autoUpdate = false))
    }

    @Test fun unknownProxySettingNeverFetches() {
        assertEquals(AdListJobRules.Decision.RETRY_LATER, AdListJobRules.decide(adblockEnabled = true, autoUpdate = true, settingsKnown = false))
    }

    @Test fun knownSettingsUpdate() {
        assertEquals(AdListJobRules.Decision.UPDATE, AdListJobRules.decide(adblockEnabled = true, autoUpdate = true, settingsKnown = true))
        assertTrue(AdListJobRules.wanted(adblockEnabled = true, autoUpdate = true))
    }
}
