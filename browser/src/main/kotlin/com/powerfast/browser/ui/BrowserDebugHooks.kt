package com.powerfast.browser.ui

import com.powerfast.browser.logic.MediaDump
import java.lang.ref.WeakReference

/**
 * Test seam (BUG-BROWSER-0.3.0): the live controller of process ":browser", read only by the debug-only
 * receiver in src/debug (not part of release builds). Holds a weak reference; nothing else uses it.
 */
object BrowserDebugHooks {
    @Volatile private var ref: WeakReference<BrowserController>? = null

    fun attach(c: BrowserController) { ref = WeakReference(c) }
    fun detach(c: BrowserController) { if (ref?.get() === c) ref = null }
    fun controller(): BrowserController? = ref?.get()

    /** Main thread only. */
    fun dump(c: BrowserController): String {
        val t = c.tab
        return MediaDump.json(
            pageUrl = t?.url,
            capture = t?.capture ?: false,
            downloadsConnected = c.downloadsConnected,
            badge = t?.sniffer?.badgeCount() ?: 0,
            items = t?.sniffer?.snapshot().orEmpty(),
            pageUsesEme = t?.sniffer?.pageUsesEme ?: false,
            mseSeen = t?.sniffer?.mseSeen ?: false,
            longPress = c.longPress,
        )
    }
}
