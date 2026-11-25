package com.powerfast.downloads

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.concurrent.ConcurrentHashMap

/** Pure text form of an id set ("3,7,12"); junk is skipped. */
internal object IdSetCodec {
    fun encode(ids: Collection<Long>): String = ids.sorted().joinToString(",")

    fun decode(text: String?): Set<Long> = text.orEmpty().split(',').mapNotNull { it.trim().toLongOrNull() }.toSet()
}

/**
 * Tasks the user started with "start now" (the daily window does not apply) or "force start" (the parallel
 * limit does not apply either). Both end when the task stops waiting or running. Kept in a preference file,
 * so the Room schema stays at version 2.
 */
internal class OverrideStore(context: Context) {
    private val prefs = context.getSharedPreferences("pf_start_now", Context.MODE_PRIVATE)
    private val now: MutableSet<Long> = ConcurrentHashMap.newKeySet<Long>().also { it.addAll(IdSetCodec.decode(prefs.getString(KEY_NOW, null))) }
    private val forced: MutableSet<Long> = ConcurrentHashMap.newKeySet<Long>().also { it.addAll(IdSetCodec.decode(prefs.getString(KEY_FORCE, null))) }

    /** Bumped on every change so the list flow re-emits. */
    val version = MutableStateFlow(0L)

    operator fun contains(id: Long): Boolean = id in now || id in forced

    fun isForced(id: Long): Boolean = id in forced

    fun add(id: Long, force: Boolean = false) {
        val changed = if (force) forced.add(id) else now.add(id)
        if (changed) persist()
    }

    fun remove(id: Long) {
        val a = now.remove(id)
        val b = forced.remove(id)
        if (a || b) persist()
    }

    /** Drops overrides of tasks that are no longer waiting or running. */
    fun retain(alive: Set<Long>) {
        val a = now.retainAll(alive)
        val b = forced.retainAll(alive)
        if (a || b) persist()
    }

    private fun persist() {
        prefs.edit().putString(KEY_NOW, IdSetCodec.encode(now)).putString(KEY_FORCE, IdSetCodec.encode(forced)).apply()
        version.value = version.value + 1
    }

    private companion object {
        const val KEY_NOW = "ids"
        const val KEY_FORCE = "forced"
    }
}
