package com.powerfast.downloader.spikes.common

import android.content.Context

/** Values shared by several spikes, kept in SharedPreferences. */
object SpikeSettings {
    private fun prefs(c: Context) = c.getSharedPreferences("spike_settings", Context.MODE_PRIVATE)

    /**
     * Internet test URL for S6, S7 and S16: an https file that supports Range, ideally on the team's
     * own server (DEVICE_SPIKE_REQUESTS S16). Never a site that needs any access-control bypass.
     */
    fun testUrl(c: Context): String = prefs(c).getString("testUrl", "") ?: ""

    fun setTestUrl(c: Context, v: String) = prefs(c).edit().putString("testUrl", v.trim()).apply()

    fun get(c: Context, key: String, def: String = ""): String = prefs(c).getString(key, def) ?: def

    fun put(c: Context, key: String, v: String) = prefs(c).edit().putString(key, v).apply()

    fun getLong(c: Context, key: String, def: Long = 0): Long = prefs(c).getLong(key, def)

    fun putLong(c: Context, key: String, v: Long) = prefs(c).edit().putLong(key, v).apply()
}
