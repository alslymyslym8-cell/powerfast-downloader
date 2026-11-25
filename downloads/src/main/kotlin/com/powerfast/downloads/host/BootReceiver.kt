package com.powerfast.downloads.host

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.powerfast.downloads.Downloads
import kotlinx.coroutines.launch

/** Auto-resume after reboot or app update (A-0048, A-0049): unfinished, non-paused tasks start again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED && intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val rt = Downloads.runtime(context)
        val pending = goAsync()
        rt.scope.launch {
            try {
                val boot = intent.action == Intent.ACTION_BOOT_COMPLETED
                // C-0322: with "continue after restart" off, unfinished downloads wait paused for the user.
                if (boot && !rt.loadSettings().resumeOnBoot) rt.api.pauseAll()
                rt.onBoot(fromBoot = boot)
            } finally {
                pending.finish()
            }
        }
    }
}
