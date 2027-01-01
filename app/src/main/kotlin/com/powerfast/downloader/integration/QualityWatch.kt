package com.powerfast.downloader.integration

import android.content.Context
import android.net.ConnectivityManager
import com.powerfast.core.unique.BetterQuality
import com.powerfast.core.util.Json
import com.powerfast.downloads.Downloads
import com.powerfast.streams.android.StreamJobState
import com.powerfast.streams.model.StreamVariant
import com.powerfast.streams.job.StreamRefreshRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * R15: looks again at the address of a saved stream after 2, 8, 24, 72 and 168 hours and downloads it again when the
 * site offers a better version. Runs while the app runs, on an unmetered network. Addresses with a token and streams
 * that need private headers are not remembered (FinishedStreamCodec keeps the same rule).
 */
class QualityWatch(private val app: Context, private val host: StreamsHost, private val scope: CoroutineScope) {
    private data class Watched(val url: String, val name: String, val height: Int, val bandwidth: Long, val savedAt: Long, val checks: Int)

    private val prefs = app.getSharedPreferences("quality_watch", Context.MODE_PRIVATE)
    private val on: Boolean get() = Downloads.extras(app).options.value.unique.betterQuality

    fun start() {
        scope.launch {
            while (true) {
                delay(15 * 60_000L)
                if (on && unmetered()) runCatching { look() }
            }
        }
    }

    fun started(url: String, headers: Map<String, String>, v: StreamVariant, name: String) {
        if (!on || StreamRefreshRules.redactUrl(url) != url || headers.keys.any { it.lowercase() !in PLAIN }) return
        val now = Watched(url, name, v.height ?: 0, v.averageBandwidth ?: v.bandwidth ?: 0, System.currentTimeMillis(), 0)
        save((load().filterNot { it.url == url } + now).takeLast(50))
    }

    private fun unmetered(): Boolean = runCatching { !app.getSystemService(ConnectivityManager::class.java).isActiveNetworkMetered }.getOrDefault(false)

    private suspend fun look() {
        for (w in load()) {
            val at = BetterQuality.nextCheckAt(w.savedAt, w.checks)
            if (at == null) { save(load().filterNot { it.url == w.url }); continue }
            if (at > System.currentTimeMillis()) continue
            // A job that is still running, or was removed by the user, decides first.
            val job = host.entries.value.firstOrNull { it.job.manifestUrl == w.url || it.job.fileName == w.name }?.job
            if (job != null && job.state in StreamsHost.ACTIVE) continue
            if (job == null || job.state != StreamJobState.COMPLETED) { save(load().filterNot { it.url == w.url }); continue }
            val m = host.probe(w.url, emptyMap()).takeIf { it.downloadable }?.manifest
            val offers = m?.variants.orEmpty()
            val best = BetterQuality.find(w.height, w.bandwidth, offers.map { BetterQuality.Offer(it.id, it.height ?: 0, it.averageBandwidth ?: it.bandwidth ?: 0) })
            val v = best?.let { b -> offers.firstOrNull { it.id == b.id } }
            save(load().map { if (it.url == w.url) it.copy(checks = it.checks + 1) else it })
            if (m != null && v != null) {
                val audio = m.audio.filter { v.audioGroupId == null || it.groupId == v.audioGroupId }.let { l -> l.firstOrNull { it.isDefault } ?: l.firstOrNull() }
                host.start(w.url, emptyMap(), v, audio, emptyList(), "${w.name} ${v.qualityLabel}")
                // started() inside host.start has put the better version on watch; its file name is new.
            }
        }
    }

    private fun load(): List<Watched> = runCatching {
        (Json.parse(prefs.getString("list", "[]")!!) as List<*>).mapNotNull { e ->
            val m = e as? Map<*, *> ?: return@mapNotNull null
            fun n(k: String) = (m[k] as? Number)?.toLong() ?: 0
            Watched(m["url"] as? String ?: return@mapNotNull null, m["name"] as? String ?: "", n("height").toInt(), n("bandwidth"), n("savedAt"), n("checks").toInt())
        }
    }.getOrDefault(emptyList())

    private fun save(l: List<Watched>) = prefs.edit().putString("list", Json.stringify(l.map { mapOf("url" to it.url, "name" to it.name, "height" to it.height, "bandwidth" to it.bandwidth, "savedAt" to it.savedAt, "checks" to it.checks) })).apply()

    private companion object {
        val PLAIN = setOf("user-agent", "referer", "accept", "accept-language", "origin")
    }
}
