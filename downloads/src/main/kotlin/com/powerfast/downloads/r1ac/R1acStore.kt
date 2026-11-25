package com.powerfast.downloads.r1ac

import android.content.Context
import android.content.SharedPreferences
import com.powerfast.core.util.Json

/**
 * R1a Team C settings that are not part of the :model contract (notifications, save locations, categories,
 * site profiles, start-up and exit behaviour, appearance). One SharedPreferences file in the main process;
 * no secrets are stored here, so the whole file can be exported (C-0357).
 */
object R1acStore {
    const val FILE = "pf_r1ac"

    fun prefs(context: Context): SharedPreferences = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    // ---- keys ----
    const val K_PROGRESS = "n.progress"
    const val K_IMP_SERVICE = "n.imp.service"
    const val K_IMP_TASK = "n.imp.task"
    const val K_IMP_EVENT = "n.imp.event"
    const val K_LOCK_SERVICE = "n.lock.service"
    const val K_LOCK_TASK = "n.lock.task"
    const val K_CLEAR_ON_EXIT = "n.clearOnExit"
    const val K_VIBRATION = "n.vibration"
    const val K_STREAM = "n.stream"
    const val K_QUIET_ON = "n.quiet.on"
    const val K_QUIET_WINDOW = "n.quiet.window"
    const val K_STATS = "n.stats"
    const val K_COMMANDS = "n.commands"
    const val K_COMMAND_NAMES = "n.commandNames"
    fun kEventOn(e: NotifyEvent) = "n.ev.${e.code}.on"
    fun kEventSound(e: NotifyEvent) = "n.ev.${e.code}.sound"
    fun kEventVibrate(e: NotifyEvent) = "n.ev.${e.code}.vib"
    fun kEventVibrateMs(e: NotifyEvent) = "n.ev.${e.code}.ms"

    const val K_DEFAULT_FOLDER = "s.default"
    const val K_RECENT = "s.recent"
    const val K_FAVOURITES = "s.favourites"
    const val K_CATALOGUING = "s.cataloguing"
    const val K_CATEGORIES = "s.categories"
    const val K_MISSING_POLICY = "s.missing"       // "mark" | "remove"
    const val K_CLEAN_DAYS = "s.cleanDays"
    const val K_CLEAN_FILES = "s.cleanFiles"
    private const val K_TASK_FOLDER = "t.folder."
    private const val K_TASK_CATALOGUING = "t.cat."

    const val K_BOOT = "b.boot"
    const val K_SITES = "b.sites"
    const val K_EXTERNAL_CONTROL = "b.externalControl"

    // ---- notifications ----
    fun notifyConfig(context: Context): NotifyConfig {
        val p = prefs(context)
        val d = NotifyConfig()
        return NotifyConfig(
            progress = p.getBoolean(K_PROGRESS, d.progress),
            serviceImportance = NotifyRules.clampImportance(p.getInt(K_IMP_SERVICE, d.serviceImportance)),
            taskImportance = NotifyRules.clampImportance(p.getInt(K_IMP_TASK, d.taskImportance)),
            eventImportance = NotifyRules.clampImportance(p.getInt(K_IMP_EVENT, d.eventImportance)),
            serviceLock = p.getInt(K_LOCK_SERVICE, d.serviceLock).coerceIn(0, 2),
            taskLock = p.getInt(K_LOCK_TASK, d.taskLock).coerceIn(0, 2),
            clearOnExit = p.getBoolean(K_CLEAR_ON_EXIT, d.clearOnExit),
            vibrationMaster = p.getBoolean(K_VIBRATION, d.vibrationMaster),
            stream = p.getString(K_STREAM, d.stream) ?: d.stream,
            quietOn = p.getBoolean(K_QUIET_ON, d.quietOn),
            quietWindow = p.getString(K_QUIET_WINDOW, d.quietWindow) ?: d.quietWindow,
            stats = p.getString(K_STATS, null)?.split(',')?.mapNotNull { c -> ServiceStat.entries.firstOrNull { it.code == c } } ?: d.stats,
            commands = p.getString(K_COMMANDS, null)?.split(',')?.mapNotNull { c -> NotifyCommand.entries.firstOrNull { it.code == c } } ?: d.commands,
            showCommandNames = p.getBoolean(K_COMMAND_NAMES, d.showCommandNames),
            signals = NotifyEvent.entries.associateWith { e ->
                val s = NotifyConfig.defaultSignals.getValue(e)
                EventSignal(
                    enabled = p.getBoolean(kEventOn(e), s.enabled),
                    sound = p.getString(kEventSound(e), s.sound) ?: s.sound,
                    vibrate = p.getBoolean(kEventVibrate(e), s.vibrate),
                    vibrateMs = p.getInt(kEventVibrateMs(e), s.vibrateMs),
                )
            },
        )
    }

    fun setStats(context: Context, stats: List<ServiceStat>) =
        prefs(context).edit().putString(K_STATS, stats.joinToString(",") { it.code }).apply()

    fun setCommands(context: Context, commands: List<NotifyCommand>) =
        prefs(context).edit().putString(K_COMMANDS, commands.take(NotifyRules.MAX_COMMANDS).joinToString(",") { it.code }).apply()

    // ---- save locations ----
    fun defaultFolder(context: Context): FolderRef? = FolderRef.decode(prefs(context).getString(K_DEFAULT_FOLDER, null))

    fun setDefaultFolder(context: Context, f: FolderRef?) =
        prefs(context).edit().putString(K_DEFAULT_FOLDER, f?.encode()).apply()

    fun recentFolders(context: Context): List<FolderRef> = Folders.decodeList(prefs(context).getString(K_RECENT, null))

    fun pushRecent(context: Context, f: FolderRef) =
        prefs(context).edit().putString(K_RECENT, Folders.encodeList(Folders.pushRecent(recentFolders(context), f))).apply()

    fun favouriteFolders(context: Context): List<FolderRef> = Folders.decodeList(prefs(context).getString(K_FAVOURITES, null))

    fun toggleFavourite(context: Context, f: FolderRef) =
        prefs(context).edit().putString(K_FAVOURITES, Folders.encodeList(Folders.toggleFavourite(favouriteFolders(context), f))).apply()

    fun cataloguing(context: Context): Boolean = prefs(context).getBoolean(K_CATALOGUING, false)

    fun customCategories(context: Context): List<Category> = Categories.decode(prefs(context).getString(K_CATEGORIES, null))

    fun setCustomCategories(context: Context, list: List<Category>) =
        prefs(context).edit().putString(K_CATEGORIES, Categories.encode(list)).apply()

    fun taskFolder(context: Context, id: Long): FolderRef? = FolderRef.decode(prefs(context).getString(K_TASK_FOLDER + id, null))

    fun taskCataloguing(context: Context, id: Long): Boolean? {
        val p = prefs(context)
        return if (p.contains(K_TASK_CATALOGUING + id)) p.getBoolean(K_TASK_CATALOGUING + id, false) else null
    }

    fun setTaskStorage(context: Context, id: Long, folder: FolderRef?, cataloguing: Boolean?) {
        val e = prefs(context).edit()
        if (folder != null) e.putString(K_TASK_FOLDER + id, folder.encode()) else e.remove(K_TASK_FOLDER + id)
        if (cataloguing != null) e.putBoolean(K_TASK_CATALOGUING + id, cataloguing) else e.remove(K_TASK_CATALOGUING + id)
        e.apply()
    }

    /** Drops the per-task entries of tasks that no longer exist. */
    fun pruneTasks(context: Context, liveIds: Set<Long>) {
        val p = prefs(context)
        val e = p.edit()
        var changed = false
        for (k in p.all.keys) {
            val id = when {
                k.startsWith(K_TASK_FOLDER) -> k.removePrefix(K_TASK_FOLDER).toLongOrNull()
                k.startsWith(K_TASK_CATALOGUING) -> k.removePrefix(K_TASK_CATALOGUING).toLongOrNull()
                else -> null
            } ?: continue
            if (id !in liveIds) { e.remove(k); changed = true }
        }
        if (changed) e.apply()
    }

    // ---- behaviour ----
    /** C-0322: restart unfinished downloads after the device boots. */
    fun autostartOnBoot(context: Context): Boolean = prefs(context).getBoolean(K_BOOT, true)

    fun siteProfiles(context: Context): List<SiteProfile> = try {
        (Json.parse(prefs(context).getString(K_SITES, null) ?: "[]") as? List<*>).orEmpty().mapNotNull { e ->
            (e as? Map<*, *>)?.let { m -> SiteProfiles.fromMap(m.entries.associate { it.key.toString() to it.value }) }
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun setSiteProfiles(context: Context, list: List<SiteProfile>) =
        prefs(context).edit().putString(K_SITES, Json.stringify(list.map { SiteProfiles.toMap(it) })).apply()

    // ---- export / import (C-0345, C-0357) ----
    /** Every Team C setting except the per-task entries, as a JSON-ready map. */
    fun exportMap(context: Context): Map<String, Any?> =
        prefs(context).all.filterKeys { !it.startsWith("t.") && !it.startsWith("x.") }.toSortedMap()

    /** Replaces the exported keys with [map]; unknown value types are ignored. Returns the number of values restored. */
    fun importMap(context: Context, map: Map<String, Any?>): Int {
        val p = prefs(context)
        val e = p.edit()
        for (k in p.all.keys) if (!k.startsWith("t.") && !k.startsWith("x.")) e.remove(k)
        var n = 0
        for ((k, v) in map) {
            if (k.startsWith("t.") || k.startsWith("x.")) continue
            when (v) {
                is Boolean -> e.putBoolean(k, v)
                is String -> e.putString(k, v)
                is Long -> if (k in LONG_KEYS) e.putLong(k, v) else e.putInt(k, v.toInt())
                is Int -> e.putInt(k, v)
                is Double -> e.putFloat(k, v.toFloat())
                else -> continue
            }
            n++
        }
        e.apply()
        return n
    }

    /** Keys stored as Long (JSON does not keep the Int/Long difference). */
    val LONG_KEYS: Set<String> = setOf("a.lastCleanup")

    /** C-0358: back to the defaults; the per-task entries (the download list) stay. */
    fun reset(context: Context) {
        val p = prefs(context)
        val e = p.edit()
        for (k in p.all.keys) if (!k.startsWith("t.")) e.remove(k)
        e.apply()
    }
}
