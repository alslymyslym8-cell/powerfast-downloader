package com.powerfast.downloader.r1ab

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.powerfast.downloader.MainActivity
import com.powerfast.downloader.capture.Capture

// D-118: team B's Quick Settings tile (B-0167) was removed; Team C's two configurable tiles (PfTile1 / PfTile2,
// r1ac/widget) are the app's tiles, and tile 2 defaults to "Add download".

/** B-0008: share-sheet entry "Open in PowerFast browser" — opens the shared page in the built-in browser. */
class BrowserShareActivity : android.app.Activity() {
    override fun onCreate(savedInstanceState: android.os.Bundle?) {
        super.onCreate(savedInstanceState)
        val text = intent?.getCharSequenceExtra(Intent.EXTRA_TEXT) ?: intent?.dataString
        val url = text?.let { com.powerfast.core.r1ab.LinkLines.allUrls(it).firstOrNull() }
        if (url != null) R1ab.openInBrowser(this, url) else R1ab.toast(this, getString(com.powerfast.downloader.R.string.add_url_invalid))
        finish()
    }
}
