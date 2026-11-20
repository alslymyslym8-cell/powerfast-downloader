package com.powerfast.downloads.engine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import com.powerfast.model.Settings
import com.powerfast.model.WaitReason

/** A battery broadcast wakes the scheduler immediately, including when the queue is parked. */
internal class PowerMonitor(private val context: Context, private val onChange: () -> Unit) {
    data class State(val charging: Boolean, val percent: Int?) {
        fun waitReason(settings: Settings): WaitReason? = when {
            settings.requireCharging && !charging -> WaitReason.CHARGING_REQUIRED
            !charging && settings.lowBatteryPercent > 0 && (percent == null || percent < settings.lowBatteryPercent) -> WaitReason.LOW_BATTERY
            else -> null
        }
    }

    @Volatile var state = State(false, null)
        private set

    private fun update(intent: Intent) {
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        val charging = plugged && (status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL)
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 0)
        val next = State(charging, if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else null)
        if (next != state) { state = next; onChange() }
    }

    fun start() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = update(intent)
        }
        ContextCompat.registerReceiver(context, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED)?.let(::update)
    }
}
