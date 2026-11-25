package com.powerfast.downloader.r1ab

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.powerfast.downloader.MainActivity
import com.powerfast.downloader.capture.Capture

/**
 * B-0167: Quick Settings tile "Add download". It opens the add sheet; the sheet pre-fills the copied link once
 * the app is in front (Android does not let a tile read the clipboard in the background).
 */
class CaptureTile : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        qsTile?.let { t ->
            t.state = Tile.STATE_INACTIVE
            t.updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val open = Intent(this, MainActivity::class.java).setAction(Capture.ACTION_ADD).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startActivityAndCollapse(PendingIntent.getActivity(this, 0, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            } else {
                @Suppress("DEPRECATION", "StartActivityAndCollapseDeprecated")
                startActivityAndCollapse(open)
            }
        } catch (e: RuntimeException) {
            // the tile could not open the app (locked device policy): nothing else to do
        }
    }
}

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
