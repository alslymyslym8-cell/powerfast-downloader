package com.powerfast.downloads.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.powerfast.downloads.Downloads
import kotlinx.coroutines.launch

/** Pause / resume / cancel / retry buttons of the download notifications (explicit, not exported). */
class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ID, -1)
        if (id < 0) return
        val rt = Downloads.runtime(context)
        val pending = goAsync()
        rt.scope.launch {
            try {
                when (intent.action) {
                    ACTION_PAUSE -> rt.api.pause(id)
                    ACTION_RESUME -> rt.api.resume(id)
                    ACTION_CANCEL -> rt.api.cancel(id)
                    ACTION_RETRY -> rt.api.retry(id)
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val EXTRA_ID = "com.powerfast.downloads.extra.ID"
        const val ACTION_PAUSE = "com.powerfast.downloads.action.PAUSE"
        const val ACTION_RESUME = "com.powerfast.downloads.action.RESUME"
        const val ACTION_CANCEL = "com.powerfast.downloads.action.CANCEL"
        const val ACTION_RETRY = "com.powerfast.downloads.action.RETRY"
    }
}
