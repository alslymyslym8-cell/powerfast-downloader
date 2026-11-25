package com.powerfast.downloader.integration

import android.content.Context
import com.powerfast.core.util.Json
import com.powerfast.streams.job.StreamRefreshRules

/** A finished stream job kept in the list after a restart (the engine itself forgets finished jobs). */
data class FinishedStream(
    val id: Long,
    /** Manifest address without query string, fragment or user-info: signed links carry their token there. */
    val url: String,
    val fileName: String,
    val qualityLabel: String,
    val uris: List<String>,
    val publishFailed: Boolean,
    val bytes: Long,
    val finishedAtMillis: Long,
)

/**
 * Pure text form (one JSON object per record); no request headers are ever stored here, and the address is
 * redacted ([StreamRefreshRules.redactUrl]) both when written and when read, so a record written before the
 * redaction existed is cleaned on the next start.
 */
object FinishedStreamCodec {
    const val MAX_KEPT = 200

    fun encode(f: FinishedStream): String = Json.stringify(
        linkedMapOf(
            "id" to f.id, "url" to StreamRefreshRules.redactUrl(f.url), "fileName" to f.fileName, "quality" to f.qualityLabel, "uris" to f.uris,
            "publishFailed" to f.publishFailed, "bytes" to f.bytes, "finishedAt" to f.finishedAtMillis,
        ),
    )

    fun decode(text: String): FinishedStream? = try {
        val o = Json.parseObject(text)
        FinishedStream(
            id = (o["id"] as Number).toLong(),
            url = StreamRefreshRules.redactUrl(o["url"] as String),
            fileName = o["fileName"] as String,
            qualityLabel = o["quality"] as? String ?: "",
            uris = (o["uris"] as? List<*>).orEmpty().filterIsInstance<String>(),
            publishFailed = o["publishFailed"] as? Boolean ?: false,
            bytes = (o["bytes"] as? Number)?.toLong() ?: 0,
            finishedAtMillis = (o["finishedAt"] as? Number)?.toLong() ?: 0,
        )
    } catch (e: Exception) {
        null
    }

    /** Newest first; the oldest records beyond [max] are dropped. */
    fun trim(all: List<FinishedStream>, max: Int = MAX_KEPT): List<FinishedStream> =
        all.sortedByDescending { it.finishedAtMillis }.distinctBy { it.id }.take(max)
}

internal class FinishedStreamStore(context: Context) {
    private val prefs = context.getSharedPreferences("pf_stream_finished", Context.MODE_PRIVATE)
    private val lock = Any()

    fun all(): List<FinishedStream> = synchronized(lock) {
        val records = FinishedStreamCodec.trim(prefs.all.values.mapNotNull { v -> (v as? String)?.let { FinishedStreamCodec.decode(it) } })
        // Rewrite records stored with a full address (before redaction) so no token stays on disk.
        val stale = records.filter { r -> prefs.getString(r.id.toString(), null) != FinishedStreamCodec.encode(r) }
        if (stale.isNotEmpty()) {
            val e = prefs.edit()
            for (r in stale) e.putString(r.id.toString(), FinishedStreamCodec.encode(r))
            e.apply()
        }
        records
    }

    fun put(f: FinishedStream) {
        synchronized(lock) {
            val e = prefs.edit().putString(f.id.toString(), FinishedStreamCodec.encode(f))
            val kept = FinishedStreamCodec.trim(all() + f).map { it.id.toString() }.toSet()
            for (k in prefs.all.keys) if (k !in kept && k != f.id.toString()) e.remove(k)
            e.apply()
        }
    }

    fun remove(id: Long) {
        synchronized(lock) { prefs.edit().remove(id.toString()).apply() }
    }
}
