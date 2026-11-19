package com.powerfast.downloader.capture

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.TileService
import com.powerfast.downloader.MainActivity

/** B-0167: start the same foreground editor as the launcher shortcut. */
class AddDownloadTile : TileService() {
    override fun onClick() {
        super.onClick()
        val editor = Intent(this, MainActivity::class.java)
            .setAction(Capture.ACTION_ADD)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        if (Build.VERSION.SDK_INT >= 34) {
            val launch = PendingIntent.getActivity(this, 0, editor, PendingIntent.FLAG_IMMUTABLE)
            startActivityAndCollapse(launch)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(editor)
        }
    }
}
