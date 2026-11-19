package com.powerfast.downloader.spikes.common

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Logs every boot so S2 (power cut), S6 (job restore) and S8 can line events up with reboots. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            EventLog(context, "boot").log("BOOT_COMPLETED received")
        }
    }
}
