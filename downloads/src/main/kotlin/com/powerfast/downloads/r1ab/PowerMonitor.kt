package com.powerfast.downloads.r1ab

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat

/** Battery level and charging state for the power rules (B-0620, B-0621). [onChange] runs when either changes. */
internal class PowerMonitor(private val context: Context, private val onChange: () -> Unit) {
    @Volatile var levelPercent: Int = -1
        private set
    @Volatile var charging: Boolean = false
        private set

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_BATTERY_CHANGED) read(intent)
        }
    }

    fun start() {
        try {
            val sticky = ContextCompat.registerReceiver(context, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED)
            if (sticky != null) read(sticky)
        } catch (e: RuntimeException) {
            // no battery information: the power rules never hold
        }
    }

    private fun read(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val pct = if (level >= 0 && scale > 0) level * 100 / scale else -1
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        if (pct != levelPercent || plugged != charging) {
            levelPercent = pct
            charging = plugged
            onChange()
        }
    }
}
