package com.powerfast.downloader.integration

import android.content.Context
import com.powerfast.streams.job.StreamRefreshRules
import org.json.JSONArray
import org.json.JSONObject

/** A finished stream job as it is kept for the list after a restart (r1b). */
data class FinishedStream(
    val id: Long,
    /** Manifest address without query string or user-info (signed tokens are never stored). */
    val url: String,
    val fileName: String,
    val qualityLabel: String,
    val uris: List<String>,
    val publishFailed: Boolean,
    val finishedAtMillis: Long,
)

/** SharedPreferences store of [FinishedStream]s; app-private. Keeps the newest [MAX] entries. */
internal class StreamHistoryStore(context: Context) {
    private val prefs = context.getSharedPreferences("pf_stream_history", Context.MODE_PRIVATE)
    private val lock = Any()

    fun all(): List<FinishedStream> = synchronized(lock) {
        prefs.all.values.mapNotNull { v -> (v as? String)?.let { runCatching { decode(it) }.getOrNull() } }.sortedByDescending { it.id }
    }

    fun put(f: FinishedStream) {
        synchronized(lock) {
            val edit = prefs.edit().putString(f.id.toString(), encode(f))
            val keep = StreamRefreshRules.trim(all().filterNot { it.id == f.id } + f, MAX) { it.id }.map { it.id.toString() }.toSet()
            for (k in prefs.all.keys) if (k !in keep && k != f.id.toString()) edit.remove(k)
            edit.apply()
        }
    }

    fun remove(id: Long) {
        synchronized(lock) { prefs.edit().remove(id.toString()).apply() }
    }

    private fun encode(f: FinishedStream): String = JSONObject().apply {
        put("id", f.id)
        put("url", f.url)
        put("name", f.fileName)
        put("quality", f.qualityLabel)
        put("uris", JSONArray(f.uris))
        put("publishFailed", f.publishFailed)
        put("at", f.finishedAtMillis)
    }.toString()

    private fun decode(s: String): FinishedStream {
        val o = JSONObject(s)
        val uris = o.optJSONArray("uris")?.let { a -> (0 until a.length()).map { a.getString(it) } }.orEmpty()
        return FinishedStream(
            id = o.getLong("id"),
            url = o.optString("url"),
            fileName = o.getString("name"),
            qualityLabel = o.optString("quality"),
            uris = uris,
            publishFailed = o.optBoolean("publishFailed"),
            finishedAtMillis = o.optLong("at"),
        )
    }

    companion object {
        const val MAX = 200
    }
}
