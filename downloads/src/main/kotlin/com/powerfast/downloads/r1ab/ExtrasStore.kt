package com.powerfast.downloads.r1ab

import android.content.Context
import com.powerfast.downloads.SecretBox
import com.powerfast.model.CompletionEvent
import com.powerfast.model.EngineOptions
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Team-B options and per-download records in a private preferences file (no Room schema change, so the other
 * teams' migrations are untouched). Host passwords are stored encrypted (Keystore); when the Keystore cannot be
 * used they stay in memory only and are never written.
 */
internal class ExtrasStore(context: Context) {
    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    @Volatile private var memorySecrets: String? = null
    private val records = ConcurrentHashMap<Long, TaskRecord>()
    private val forced: MutableSet<Long> = ConcurrentHashMap.newKeySet()

    private val state = MutableStateFlow(load())
    val options: StateFlow<EngineOptions> get() = state

    private val completionFlow = MutableSharedFlow<CompletionEvent>(extraBufferCapacity = 32, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val completions: SharedFlow<CompletionEvent> get() = completionFlow
    private val stopFlow = MutableSharedFlow<Long>(extraBufferCapacity = 4, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    val scheduledStops: SharedFlow<Long> get() = stopFlow

    init {
        for ((k, v) in prefs.all) {
            if (!k.startsWith(TASK_PREFIX)) continue
            val id = k.removePrefix(TASK_PREFIX).toLongOrNull() ?: continue
            val r = OptionsCodec.taskFromJson(v as? String)
            records[id] = r
            if (r.forced) forced += id
        }
    }

    fun now(): EngineOptions = state.value

    private fun load(): EngineOptions {
        val o = OptionsCodec.fromJson(prefs.getString(KEY_OPTIONS, null))
        return OptionsCodec.withSecrets(o, SecretBox.decrypt(prefs.getString(KEY_SECRETS, null)) ?: memorySecrets)
    }

    @Synchronized
    fun update(transform: (EngineOptions) -> EngineOptions): Pair<EngineOptions, EngineOptions> {
        val old = state.value
        val next = OptionsCodec.clamp(transform(old))
        if (next == old) return old to old
        val secrets = OptionsCodec.secrets(next)
        val cipher = secrets?.let { SecretBox.encrypt(it) }
        memorySecrets = if (secrets != null && cipher == null) secrets else null
        val editor = prefs.edit().putString(KEY_OPTIONS, OptionsCodec.toJson(next))
        if (cipher != null) editor.putString(KEY_SECRETS, cipher) else editor.remove(KEY_SECRETS)
        editor.apply()
        state.value = next
        return old to next
    }

    fun task(id: Long): TaskRecord = records[id] ?: TaskRecord.EMPTY

    @Synchronized
    fun putTask(id: Long, f: (TaskRecord) -> TaskRecord): TaskRecord {
        val next = f(task(id))
        if (next.isEmpty) {
            removeTask(id)
            return next
        }
        records[id] = next
        if (next.forced) forced += id else forced -= id
        prefs.edit().putString(TASK_PREFIX + id, OptionsCodec.taskToJson(next)).apply()
        return next
    }

    @Synchronized
    fun removeTask(id: Long) {
        if (records.remove(id) != null) prefs.edit().remove(TASK_PREFIX + id).apply()
        forced -= id
    }

    fun forcedIds(): Set<Long> = if (forced.isEmpty()) emptySet() else forced.toSet()

    /** Drops records of downloads that no longer exist (called at start). */
    fun prune(existing: Set<Long>) {
        for (id in records.keys.toList()) if (id !in existing) removeTask(id)
    }

    fun emitCompletion(e: CompletionEvent) {
        completionFlow.tryEmit(e)
    }

    fun emitScheduledStop(atMillis: Long) {
        stopFlow.tryEmit(atMillis)
    }

    fun getLong(key: String, def: Long): Long = prefs.getLong(key, def)
    fun putLong(key: String, value: Long) = prefs.edit().putLong(key, value).apply()

    companion object {
        const val FILE = "pf_r1ab"
        private const val KEY_OPTIONS = "options"
        private const val KEY_SECRETS = "host_secrets"
        private const val TASK_PREFIX = "t:"
    }
}
