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

    internal fun runtime(context: Context): DownloadsRuntime =
        runtime ?: synchronized(this) {
            runtime ?: DownloadsRuntime(context.applicationContext).also {
                runtime = it
                it.start()
            }
        }
}
