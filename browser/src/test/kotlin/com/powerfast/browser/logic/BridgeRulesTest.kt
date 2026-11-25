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

class OverlayExtrasTest {
    @Test fun streamTotalIsScaledFromFinishedParts() {
        assertEquals(1000L, OverlayExtras.estimateStreamTotal(250, 1, 4))
        assertEquals(400L, OverlayExtras.estimateStreamTotal(400, 4, 4))
        assertEquals(null, OverlayExtras.estimateStreamTotal(0, 0, 4))
        assertEquals(null, OverlayExtras.estimateStreamTotal(10, 5, 4))
        assertEquals(null, OverlayExtras.estimateStreamTotal(10, 1, 0))
    }

    @Test fun extraRowsShowInTheWindowWithHttpDownloads() {
        val torrent = OverlayExtras.row(0, "linux.iso", 1000, 500, 100)
        val stream = OverlayExtras.row(1, "film", OverlayExtras.estimateStreamTotal(100, 1, 10), 100, 50)
        assertTrue(torrent.id < 0 && stream.id < 0 && torrent.id != stream.id)
        val c = OverlayFormat.content(listOf(torrent, stream), OverlayPrefs(enabled = true))
        assertTrue(c.visible)
        assertEquals(0.3f, c.fraction!!, 0.001f)
        assertEquals(2, c.lines.size)
    }

    @Test fun unknownTotalGivesNoPercentage() {
        val c = OverlayFormat.content(listOf(OverlayExtras.row(0, "magnet", null, 0, 0)), OverlayPrefs(enabled = true))
        assertTrue(c.visible)
        assertEquals(null, c.fraction)
    }
}

class BrowserProxyRulesTest {
    @Test fun unknownSettingBlocks() {
        assertEquals(ProxyDecision.Block, BrowserProxyRules.decide(null))
    }

    @Test fun knownSettingIsApplied() {
        assertEquals(ProxyDecision.Apply("socks5://10.0.0.1:1080"), BrowserProxyRules.decide(ProxyRead.Known(" socks5://10.0.0.1:1080 ")))
        assertEquals(ProxyDecision.Apply(null), BrowserProxyRules.decide(ProxyRead.Known(null)))
        assertEquals(ProxyDecision.Apply(null), BrowserProxyRules.decide(ProxyRead.Known("  ")))
    }
}
