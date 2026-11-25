package com.powerfast.browser.logic

import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OverlayFormatTest {
    private fun item(id: Long, state: DownloadState, total: Long?, done: Long, speed: Long) = DownloadItem(
        id, "https://x.example/$id", "file$id.bin", null, total, done, speed, null, state, null, null, true, 8, emptyList(), 0,
        NetworkRule.ANY, "Download/PowerFast", 0, null, null, null,
    )

    @Test
    fun hiddenWhenNothingRuns() {
        assertFalse(OverlayFormat.content(listOf(item(1, DownloadState.PAUSED, 10, 5, 0)), OverlayPrefs()).visible)
    }

    @Test
    fun selectedStatisticsOnly() {
        val list = listOf(item(1, DownloadState.RUNNING, 1000, 250, 1024), item(2, DownloadState.RUNNING, 1000, 250, 1024), item(3, DownloadState.COMPLETED, 5, 5, 0))
        val c = OverlayFormat.content(list, OverlayPrefs())
        assertTrue(c.visible)
        assertEquals(0.25f, c.fraction!!, 0.001f)
        assertEquals("2 ↓ · 25% · 2.0 KB/s", c.summary)
        assertEquals(2, c.lines.size)
        val onlySpeed = OverlayFormat.content(list, OverlayPrefs(showCount = false, showPercent = false, showEta = false, showNames = false))
        assertEquals("2.0 KB/s", onlySpeed.summary)
        assertTrue(onlySpeed.lines.isEmpty())
    }

    @Test
    fun unknownSizeHasNoPercentAndAdmDefaults() {
        val c = OverlayFormat.content(listOf(item(1, DownloadState.RUNNING, null, 10, 0)), OverlayPrefs(showEta = true))
        assertEquals(null, c.fraction)
        val d = OverlayPrefs()
        assertEquals(listOf(70, 350, 37, 9), listOf(d.transparency, d.widthDp, d.lineHeightDp, d.textSizeSp))
        assertFalse(d.enabled)
        assertEquals(178, OverlayFormat.alpha(70))
        assertEquals("1h 2m", OverlayFormat.formatEta(3725))
    }
}
