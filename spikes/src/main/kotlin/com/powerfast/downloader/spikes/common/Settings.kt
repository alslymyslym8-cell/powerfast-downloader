package com.powerfast.downloader.spikes.common

import android.content.Context

/** Values shared by several spikes, kept in SharedPreferences. */
object SpikeSettings {
    private fun prefs(c: Context) = c.getSharedPreferences("spike_settings", Context.MODE_PRIVATE)

    /**
     * Up to three internet test URLs for S6, S7 and S16, tried in order; the next is used after repeated failures
     * on one. https files of about 1 GB, ideally supporting Range (DEVICE_SPIKE_REQUESTS S16). Public speed-test
     * files by default; never a site that needs any access-control bypass.
     */
    val DEFAULT_TEST_URLS = listOf(
        "https://fsn1-speed.hetzner.com/1GB.bin",
        "https://proof.ovh.net/files/1Gb.dat",
        // May ignore Range: the transfer loop then restarts its pass on the 200.
        "https://speed.cloudflare.com/__down?bytes=1073741824",
    )
    const val TEST_URL_SLOTS = 3

    /** Slot [i] (0-based); an unset slot holds its default. A URL set before this change (key "testUrl") stays in slot 0. */
    fun testUrlSlot(c: Context, i: Int): String {
        val p = prefs(c)
        val k = "testUrl${i + 1}"
        if (p.contains(k)) return p.getString(k, "") ?: ""
        if (i == 0) p.getString("testUrl", null)?.takeIf { it.isNotBlank() }?.let { return it }
        return DEFAULT_TEST_URLS.getOrElse(i) { "" }
    }

    fun setTestUrlSlot(c: Context, i: Int, v: String) = prefs(c).edit().putString("testUrl${i + 1}", v.trim()).apply()

    /** The non-empty test URLs, in order. */
    fun testUrls(c: Context): List<String> = (0 until TEST_URL_SLOTS).map { testUrlSlot(c, it).trim() }.filter { it.isNotEmpty() }

    /** The first test URL (or ""). */
    fun testUrl(c: Context): String = testUrls(c).firstOrNull() ?: ""

    fun get(c: Context, key: String, def: String = ""): String = prefs(c).getString(key, def) ?: def

    fun put(c: Context, key: String, v: String) = prefs(c).edit().putString(key, v).apply()

    fun getLong(c: Context, key: String, def: Long = 0): Long = prefs(c).getLong(key, def)

    fun putLong(c: Context, key: String, v: Long) = prefs(c).edit().putLong(key, v).apply()
}
