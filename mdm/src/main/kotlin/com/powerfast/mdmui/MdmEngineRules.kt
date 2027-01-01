package com.powerfast.mdmui

import com.powerfast.mdm.MdmEngineSettings
import com.powerfast.mdm.MdmProxyRoute
import com.powerfast.mdm.MdmSnapshot
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import java.io.File

/**
 * Where the engine's settings are kept (com.powerfast.mdm.MdmSettingsFile: its `downloads.json`). The engine
 * reads them only when it starts, so [apply] is called only while it is stopped.
 */
interface MdmSettingsPort {
    fun isApplied(settings: MdmEngineSettings): Boolean

    /** Throws when the settings could not be written. */
    fun apply(settings: MdmEngineSettings)
}

/** What the app wants of the engine, from the app's Settings and the Devices tab's switch. */
object MdmWanted {
    /**
     * The settings to start the engine with. The remote control is left off while a proxy is set: it listens
     * on the local network and sends to other devices directly, which is not the route the user chose.
     */
    fun settings(route: MdmProxyRoute, speedLimitBytesPerSecond: Long?, remoteControl: Boolean): MdmEngineSettings =
        MdmEngineSettings(
            proxy = route,
            speedLimitBytesPerSecond = speedLimitBytesPerSecond?.takeIf { it > 0 },
            remoteControl = remoteControl && route == MdmProxyRoute.Direct,
        )

    /** Whether the network is one the app's rule lets downloads use. [satisfied]: what the app's network monitor says of [rule]. */
    fun networkAllowed(rule: NetworkRule, satisfied: Boolean): Boolean = rule == NetworkRule.ANY || satisfied
}

/** What was transferring when the engine is stopped to change its settings, to be started again afterwards. */
data class MdmResume(val ids: List<Long> = emptyList(), val queues: List<String> = emptyList()) {
    val isEmpty: Boolean get() = ids.isEmpty() && queues.isEmpty()

    operator fun plus(other: MdmResume): MdmResume = MdmResume((ids + other.ids).distinct(), (queues + other.queues).distinct())

    fun encode(): String = (ids.map { "d:$it" } + queues.filter { '\n' !in it && '\r' !in it }.map { "q:$it" }).joinToString("\n")

    companion object {
        fun decode(text: String): MdmResume {
            val lines = text.lines()
            return MdmResume(
                ids = lines.filter { it.startsWith("d:") }.mapNotNull { it.substring(2).toLongOrNull() },
                queues = lines.filter { it.startsWith("q:") }.map { it.substring(2) },
            )
        }

        /**
         * The queues that run (the engine starts their downloads itself once the queue is started again; it
         * does not remember that a queue ran) and the downloads that transfer outside them.
         */
        fun of(snapshot: MdmSnapshot?): MdmResume {
            snapshot ?: return MdmResume()
            val running = snapshot.queues.filter { it.running }
            val inQueues = running.flatMap { it.ids }.toSet()
            return MdmResume(
                ids = snapshot.downloads.filter { it.state == DownloadState.RUNNING && it.id >= 0 && it.id !in inQueues }.map { it.id },
                queues = running.map { it.name },
            )
        }
    }
}

/**
 * The app's network rule (Wi-Fi only, unmetered only) for the engine, which has no such rule of its own:
 * while the network does not satisfy the rule, what transfers is paused and remembered; when it does again,
 * exactly what was paused here is started again (a download the user paused stays paused).
 * [file] keeps the memory over a restart of the app; without it, it is kept in memory only.
 */
class MdmNetworkGate(private val file: File? = null) {
    /** [release]: the network is allowed again, and the memory is emptied once the plan is carried out. */
    data class Plan(
        val pause: List<Long> = emptyList(),
        val stopQueues: List<String> = emptyList(),
        val resume: List<Long> = emptyList(),
        val startQueues: List<String> = emptyList(),
        val release: Boolean = false,
    ) {
        val isEmpty: Boolean get() = pause.isEmpty() && stopQueues.isEmpty() && !release
    }

    private val ids = LinkedHashSet<Long>()
    private val queues = LinkedHashSet<String>()

    init {
        load()
    }

    val heldIds: Set<Long> @Synchronized get() = ids.toSet()
    val heldQueues: Set<String> @Synchronized get() = queues.toSet()

    @Synchronized
    fun plan(allowed: Boolean, snapshot: MdmSnapshot): Plan {
        if (!allowed) {
            val resume = MdmResume.of(snapshot)
            return Plan(pause = resume.ids, stopQueues = resume.queues)
        }
        if (ids.isEmpty() && queues.isEmpty()) return Plan()
        val paused = snapshot.downloads.filter { it.state == DownloadState.PAUSED }.map { it.id }.toSet()
        val stopped = snapshot.queues.filter { !it.running }.map { it.name }.toSet()
        return Plan(resume = ids.filter { it in paused }, startQueues = queues.filter { it in stopped }, release = true)
    }

    /** [plan] was carried out. */
    @Synchronized
    fun commit(plan: Plan) {
        if (plan.release) {
            ids.clear()
            queues.clear()
        } else {
            ids += plan.pause
            queues += plan.stopQueues
        }
        save()
    }

    /** What a settings restart found transferring while the network is not allowed: started when it is. */
    @Synchronized
    fun remember(resume: MdmResume) {
        if (resume.isEmpty) return
        ids += resume.ids
        queues += resume.queues
        save()
    }

    /** Empties the memory and returns it: the user stopped everything, so nothing here may start by itself any more. */
    @Synchronized
    fun take(): MdmResume {
        val held = MdmResume(ids.toList(), queues.toList())
        ids.clear()
        queues.clear()
        save()
        return held
    }

    private fun load() {
        val f = file ?: return
        try {
            if (!f.isFile) return
            val held = MdmResume.decode(f.readText())
            ids += held.ids
            queues += held.queues
        } catch (_: Exception) {
            // An unreadable memory: nothing is started by itself; the user starts it.
        }
    }

    private fun save() {
        val f = file ?: return
        try {
            if (ids.isEmpty() && queues.isEmpty()) {
                f.delete()
                return
            }
            f.parentFile?.mkdirs()
            val temp = File(f.path + ".tmp")
            temp.writeText(MdmResume(ids.toList(), queues.toList()).encode())
            if (!temp.renameTo(f)) {
                f.delete()
                temp.renameTo(f)
            }
        } catch (_: Exception) {
            // Kept in memory for this run.
        }
    }
}
