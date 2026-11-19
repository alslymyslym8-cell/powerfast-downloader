package com.powerfast.browser.logic

import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState

/** Floating progress window settings (FR-221: C-0201 statistics, C-0202 colours, C-0203 size/transparency, C-0204 alignment). */
data class OverlayPrefs(
    val enabled: Boolean = false,           // optional and off by default (Overlay artboard)
    val showPercent: Boolean = true,
    val showSpeed: Boolean = true,
    val showEta: Boolean = false,
    val showCount: Boolean = true,
    val showNames: Boolean = true,          // C-0176: window of active downloads
    val textColor: Long = 0xFFFFFFFF,       // white
    val backgroundColor: Long = 0xFF000000, // black
    val progressColor: Long = 0xFF2196F3,   // blue
    val transparency: Int = 70,             // ADM default 70 (%, opacity of the window)
    val widthDp: Int = 350,                 // ADM default width 350
    val lineHeightDp: Int = 37,             // ADM default line height 37
    val textSizeSp: Int = 9,                // ADM default text size 9
    val vertical: String = "TOP",           // TOP | CENTER | BOTTOM
    val horizontal: String = "END",         // START | CENTER | END (RTL-aware)
    val offsetXDp: Int = 0,
    val offsetYDp: Int = 48,
)

data class OverlayContent(val visible: Boolean, val summary: String, val fraction: Float?, val lines: List<String>)

/** Pure formatting of the overlay text from the download list. */
object OverlayFormat {
    private val ACTIVE = setOf(DownloadState.RUNNING, DownloadState.PROBING, DownloadState.RETRYING, DownloadState.VERIFYING)

    fun content(items: List<DownloadItem>, p: OverlayPrefs, labels: Labels = Labels()): OverlayContent {
        val active = items.filter { it.state in ACTIVE }
        if (active.isEmpty()) return OverlayContent(false, "", null, emptyList())
        val total = active.mapNotNull { it.totalBytes }.sum()
        val known = active.all { it.totalBytes != null && it.totalBytes > 0 }
        val done = active.sumOf { it.downloadedBytes }
        val fraction = if (known && total > 0) (done.toDouble() / total).toFloat().coerceIn(0f, 1f) else null
        val speed = active.sumOf { it.bytesPerSecond }
        val eta = if (known && speed > 0) (total - done) / speed else null
        val parts = buildList {
            if (p.showCount) add(labels.count(active.size))
            if (p.showPercent && fraction != null) add("${(fraction * 100).toInt()}%")
            if (p.showSpeed) add((FileNames.formatBytes(speed) ?: "0 B") + "/s")
            if (p.showEta && eta != null) add(labels.eta(formatEta(eta)))
        }
        val lines = if (p.showNames) active.take(3).map { d ->
            val pct = d.totalBytes?.takeIf { it > 0 }?.let { " ${(d.downloadedBytes * 100 / it).toInt()}%" }.orEmpty()
            d.fileName.take(40) + pct
        } else emptyList()
        return OverlayContent(true, parts.joinToString(" · "), fraction, lines)
    }

    fun formatEta(seconds: Long): String {
        val h = seconds / 3600; val m = (seconds % 3600) / 60; val s = seconds % 60
        return if (h > 0) "${h}h ${m}m" else if (m > 0) "${m}m ${s}s" else "${s}s"
    }

    /** Opacity (0–255) from the transparency setting, which is the window's opacity percentage. */
    fun alpha(transparency: Int): Int = (transparency.coerceIn(10, 100) * 255 / 100)

    class Labels(val count: (Int) -> String = { "$it ↓" }, val eta: (String) -> String = { it })
}
