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
        // C-0322: "Start after the device boots" can be turned off (an app update still resumes).
        if (intent.action == Intent.ACTION_BOOT_COMPLETED && !com.powerfast.downloads.r1ac.R1acStore.autostartOnBoot(context)) return
        val rt = Downloads.runtime(context)
        val pending = goAsync()
        rt.scope.launch {
            try {
                rt.onBoot(fromBoot = intent.action == Intent.ACTION_BOOT_COMPLETED)
            } finally {
                pending.finish()
            }
        }
    }
}
