package com.powerfast.plugins

import com.powerfast.discovery.util.Redactor

/** Lifecycle hook points (S-0025). */
enum class HookPoint(val capability: PluginCapability, val mayChange: Boolean, val mayVeto: Boolean) {
    BEFORE_CREATE(PluginCapability.HOOK_BEFORE_CREATE, true, true),
    BEFORE_FINALIZE(PluginCapability.HOOK_BEFORE_FINALIZE, true, false),
    AFTER_COMPLETE(PluginCapability.HOOK_AFTER_COMPLETE, false, false),
    ON_ERROR(PluginCapability.HOOK_ON_ERROR, false, false),
}

/**
 * What a hook sees. It never carries request headers, cookies or credentials. [url] is the full URL
 * only for a plug-in whose granted host permissions cover it; every other plug-in gets the redacted form.
 */
data class HookTask(
    val taskId: String,
    val url: String,
    val fileName: String,
    val mimeType: String?,
    val sizeBytes: Long?,
    val folderLabel: String?,
    val tags: Set<String> = emptySet(),
    val errorCode: String? = null,
)

sealed class HookResult {
    object Continue : HookResult()
    /** Null fields stay as they are. Only name, folder label and tags can be changed. */
    data class Change(val fileName: String? = null, val folderLabel: String? = null, val addTags: Set<String> = emptySet()) : HookResult()
    data class Veto(val reason: String) : HookResult()
}

fun interface HookHandler {
    fun onHook(point: HookPoint, task: HookTask): HookResult
}

data class HookOutcome(val task: HookTask, val vetoedBy: String?, val vetoReason: String?, val notes: List<String>)

/**
 * Runs hooks in matching order. A handler that throws, runs too long or returns something its hook
 * point does not allow is recorded as a failure and skipped; it can never stop a download by crashing.
 */
class HookDispatcher(
    private val registry: PluginRegistry,
    private val budgetMillis: Long = 200,
    private val nanoTime: () -> Long = System::nanoTime,
) {
    private val handlers = LinkedHashMap<String, HookHandler>()

    @Synchronized fun register(pluginId: String, handler: HookHandler) { handlers[pluginId] = handler }
    @Synchronized fun unregister(pluginId: String) { handlers.remove(pluginId) }

    fun dispatch(point: HookPoint, task: HookTask): HookOutcome {
        val list = synchronized(this) { handlers.toMap() }
        var current = task
        val notes = ArrayList<String>()
        val ordered = registry.all().filter { it.state == PluginState.ENABLED && it.manifest.id in list }
            .filter { registry.grants.isCapabilityAllowed(it.manifest, point.capability) }
            .sortedWith(compareByDescending<InstalledPlugin> { it.manifest.priority }.thenBy { it.manifest.id })
        for (p in ordered) {
            val id = p.manifest.id
            val visible = if (registry.grants.isUrlAllowed(p.manifest, current.url)) current else current.copy(url = Redactor.url(current.url))
            val start = nanoTime()
            val result = try { list.getValue(id).onHook(point, visible) } catch (e: Exception) {
                registry.recordFailure(id, "hook-threw", "${point.name}: ${e.javaClass.simpleName}")
                notes += "$id: failed"
                continue
            }
            val tookMs = (nanoTime() - start) / 1_000_000
            if (tookMs > budgetMillis) {
                registry.recordFailure(id, "hook-slow", "${point.name} took $tookMs ms (budget $budgetMillis ms)")
                notes += "$id: too slow, result ignored"
                continue
            }
            when (result) {
                is HookResult.Continue -> registry.recordSuccess(id)
                is HookResult.Veto -> {
                    if (!point.mayVeto) { registry.recordFailure(id, "hook-not-allowed", "${point.name} cannot veto"); continue }
                    return HookOutcome(current, id, result.reason.take(200), notes)
                }
                is HookResult.Change -> {
                    if (!point.mayChange) { registry.recordFailure(id, "hook-not-allowed", "${point.name} cannot change the task"); continue }
                    val name = result.fileName?.let { safeName(it) }
                    if (result.fileName != null && name == null) { registry.recordFailure(id, "hook-bad-name", "unsafe file name"); continue }
                    current = current.copy(
                        fileName = name ?: current.fileName,
                        folderLabel = result.folderLabel?.take(60)?.filter { it.isLetterOrDigit() || it in " _-" } ?: current.folderLabel,
                        tags = current.tags + result.addTags.map { it.take(40) }.take(10),
                    )
                    registry.recordSuccess(id)
                }
            }
        }
        return HookOutcome(current, null, null, notes)
    }

    companion object {
        /** A plug-in may rename, never relocate: no separators, no traversal, no control characters. */
        fun safeName(name: String): String? {
            val n = name.trim()
            if (n.isEmpty() || n.length > 200 || n == "." || n == "..") return null
            if (n.any { it == '/' || it == '\\' || it == ':' || it.code < 32 || it == '‮' }) return null
            return n
        }
    }
}
