package com.powerfast.downloader.integration

import com.powerfast.streams.android.StreamJob
import com.powerfast.streams.android.StreamJobState

/** What happens to stream jobs when the downloads host is lost (pure; JVM-tested). */
object HostLossPolicy {
    /** Same set as [StreamsHost.ACTIVE]. */
    val ACTIVE = setOf(StreamJobState.QUEUED, StreamJobState.RESOLVING, StreamJobState.DOWNLOADING, StreamJobState.MERGING)

    private val PAUSE_ON_LOSS = setOf(StreamJobState.QUEUED, StreamJobState.RESOLVING, StreamJobState.DOWNLOADING)

    /** Jobs to pause at their journal: everything that fetches; a merge keeps its own foreground service. */
    fun toPause(jobs: List<StreamJob>): Set<Long> = jobs.filter { it.state in PAUSE_ON_LOSS }.map { it.id }.toSet()

    /** A host is wanted while a job is active or while jobs wait for a host to resume them. */
    fun needsHost(jobs: List<StreamJob>, hostPaused: Set<Long>): Boolean =
        jobs.any { it.state in ACTIVE } ||
            jobs.any { it.id in hostPaused && it.state == StreamJobState.PAUSED }
}
