package com.powerfast.downloader

import android.app.Application
import com.powerfast.downloader.fake.FakeDownloadsApi
import com.powerfast.model.DownloadsApi

/**
 * The one place the UI gets its [DownloadsApi]. Every ViewModel reads [AppGraph.api]; nothing else
 * in :app knows which implementation is behind it.
 */
object AppGraph {
    lateinit var api: DownloadsApi
        internal set

    /** True while the in-memory demo implementation is in use (the UI shows a small banner). */
    val isDemo: Boolean get() = api is FakeDownloadsApi
}

class PowerFastApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Real download service (:downloads). The in-memory demo stays available for UI work only.
        AppGraph.api = com.powerfast.downloads.Downloads.api(this)
    }
}
