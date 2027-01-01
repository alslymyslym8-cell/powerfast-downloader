package com.powerfast.downloads

import android.content.Context
import com.powerfast.model.DownloadsApi

/**
 * Entry point for the UI (D-101): `Downloads.api(context)` returns the application-scoped [DownloadsApi].
 * The first call opens the database, recovers tasks interrupted by process death, and starts the queue.
 */
object Downloads {
    @Volatile private var runtime: DownloadsRuntime? = null

    fun api(context: Context): DownloadsApi = runtime(context).api

    /** R1a team B: engine/network/queue/capture options and the calls behind them (same runtime as [api]). */
    fun extras(context: Context): com.powerfast.model.DownloadsExtrasApi = runtime(context).extrasApi

    /** Journal tick for hosted work (ADR-004: checkpoint every 2 s). */
    const val CHECKPOINT_MS = 2_000L

    /** Registers another engine (torrent) to live under the downloads host (R1b, D-104). Call once per process. */
    fun register(context: Context, work: HostedWork) = runtime(context).registerWork(work)

    /**
     * For a hosted engine that has no network rule of its own (MDM): whether the default network satisfies
     * [rule] now, as the download queue's own network monitor sees it (one observer for the app).
     */
    fun networkSatisfies(context: Context, rule: com.powerfast.model.NetworkRule): Boolean = runtime(context).network.satisfies(rule)

    /** Changes its value whenever the default network changed: ask [networkSatisfies] again then. */
    fun networkChanges(context: Context): kotlinx.coroutines.flow.StateFlow<Long> = runtime(context).networkChanges

    internal fun runtime(context: Context): DownloadsRuntime =
        runtime ?: synchronized(this) {
            runtime ?: DownloadsRuntime(context.applicationContext).also {
                runtime = it
                it.start()
            }
        }
}
