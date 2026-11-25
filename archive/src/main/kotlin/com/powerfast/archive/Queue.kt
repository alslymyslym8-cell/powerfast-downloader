package com.powerfast.archive

import java.io.File

/**
 * Decides what to do with a finished download (B-0508 auto-extract, B-0511 multi-part, B-0523 recovery
 * volumes, A-0045/B-0524 split files). Pure decision: the caller runs the plan.
 */
object AutoExtractPlanner {
    sealed class Plan {
        /** Not an archive, or auto-extract is off. */
        data object Nothing : Plan()
        /** A set is still missing parts; wait for the other downloads. */
        data class WaitForParts(val missing: List<Int>) : Plan()
        /** Join raw split parts into [target], then look at the result again. */
        data class Join(val parts: List<String>, val target: String) : Plan()
        data class Extract(val firstFile: String, val allFiles: List<String>) : Plan()
        /** Recognised but this build cannot unpack it (RAR, 7z …): tell the user, keep the files. */
        data class Unsupported(val format: String) : Plan()
    }

    fun plan(finishedName: String, namesInFolder: Collection<String>, enabled: Boolean = true): Plan {
        if (!enabled) return Plan.Nothing
        val part = MultipartSets.partOf(finishedName)
        if (part != null) {
            if (part.recovery) return Plan.Nothing
            val set = MultipartSets.group((namesInFolder + finishedName).toSet()).firstOrNull { it.kind == part.kind && it.base.equals(part.base, true) } ?: return Plan.Nothing
            if (!set.complete) return Plan.WaitForParts(set.missing)
            return when (set.kind) {
                PartName.Kind.NUMBERED, PartName.Kind.ZIP_NUMBERED, PartName.Kind.SEVEN_ZIP_NUMBERED -> Plan.Join(set.parts, set.base)
                PartName.Kind.ZIP_SPLIT -> Plan.Unsupported("split ZIP (.z01)")
                else -> Plan.Unsupported("RAR")
            }
        }
        val lower = finishedName.lowercase()
        if (lower.endsWith(".rar")) {
            val set = MultipartSets.group((namesInFolder + finishedName).toSet()).firstOrNull { it.kind == PartName.Kind.RAR_OLD && finishedName in it.parts }
            if (set != null && !set.complete) return Plan.WaitForParts(set.missing)
            return Plan.Unsupported("RAR")
        }
        if (lower.endsWith(".7z")) return Plan.Unsupported("7z")
        if (listOf(".zip", ".tar", ".tar.gz", ".tgz", ".gz").any { lower.endsWith(it) }) return Plan.Extract(finishedName, listOf(finishedName))
        return Plan.Nothing
    }
}

/** Extraction queue with progress (B-0519): jobs run one at a time on the caller's thread via [runNext]. */
class ExtractionQueue(private val extractorFor: (Job) -> Extractor = { Extractor(it.options) }) {
    enum class State { WAITING, RUNNING, DONE, FAILED, CANCELLED }

    class Job internal constructor(val id: Long, val archive: File, val dest: File, val options: ExtractOptions, internal val passwords: List<String>) {
        @Volatile var state: State = State.WAITING; internal set
        @Volatile var bytesDone: Long = 0; internal set
        @Volatile var bytesTotal: Long = 0; internal set
        @Volatile var currentEntry: String = ""; internal set
        @Volatile var result: ExtractResult? = null; internal set
        @Volatile internal var cancelRequested = false
        val percent: Int get() = if (bytesTotal <= 0) 0 else ((bytesDone * 100) / bytesTotal).toInt().coerceIn(0, 100)
    }

    private val jobs = ArrayList<Job>()
    private var nextId = 1L
    @Volatile var listener: ((Job) -> Unit)? = null

    @Synchronized fun enqueue(archive: File, dest: File, options: ExtractOptions = ExtractOptions(), passwords: List<String> = emptyList()): Job =
        Job(nextId++, archive, dest, options, passwords).also { jobs += it }

    @Synchronized fun jobs(): List<Job> = ArrayList(jobs)

    @Synchronized fun cancel(id: Long) {
        val j = jobs.firstOrNull { it.id == id } ?: return
        if (j.state == State.WAITING) { j.state = State.CANCELLED; listener?.invoke(j) } else j.cancelRequested = true
    }

    @Synchronized fun clearFinished() { jobs.removeAll { it.state in setOf(State.DONE, State.FAILED, State.CANCELLED) } }

    @Synchronized private fun take(): Job? = jobs.firstOrNull { it.state == State.WAITING }?.also { it.state = State.RUNNING }

    /** Runs the next waiting job; false when none waits. */
    fun runNext(): Boolean {
        val job = take() ?: return false
        listener?.invoke(job)
        val result = extractorFor(job).extract(job.archive, job.dest, job.passwords) { entry, done, total ->
            job.currentEntry = entry; job.bytesDone = done; job.bytesTotal = total
            listener?.invoke(job)
            !job.cancelRequested
        }
        job.result = result
        job.state = when (result.status) {
            ExtractResult.Status.OK -> State.DONE
            ExtractResult.Status.CANCELLED -> State.CANCELLED
            else -> State.FAILED
        }
        listener?.invoke(job)
        return true
    }

    fun runAll() { while (runNext()) { /* next */ } }
}
