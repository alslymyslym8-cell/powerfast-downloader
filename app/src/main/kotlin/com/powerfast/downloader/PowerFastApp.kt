package com.powerfast.downloader

import android.app.Application
import android.content.Context
import android.os.Build
import com.powerfast.browser.BrowserDeps
import com.powerfast.browser.BrowserHost
import com.powerfast.browser.overlay.OverlayControl
import com.powerfast.downloader.fake.FakeDownloadsApi
import com.powerfast.downloader.integration.BrowserBridgeClient
import com.powerfast.downloader.integration.StreamsHost
import com.powerfast.downloader.integration.TorrentWork
import com.powerfast.downloads.Downloads
import com.powerfast.model.DownloadsApi
import com.powerfast.torrent.TorrentApi
import java.io.File

/**
 * The one place the UI gets its engines. Every ViewModel reads [AppGraph]; nothing else in :app knows which
 * implementation is behind them. Main process only: the browser runs in ":browser" and talks to the main
 * process through [com.powerfast.downloader.integration.BrowserBridgeService].
 */
object AppGraph {
    lateinit var api: DownloadsApi
        internal set

    /** One TorrentEngine per process (ADR-007), hosted by the downloads service. */
    lateinit var torrentWork: TorrentWork
        internal set

    /** TorrentApi for the UI: every action makes sure the session runs and the host is kept. */
    val torrents: TorrentApi get() = torrentWork.api

    /** HLS / DASH jobs (R1b :streams). */
    lateinit var streams: StreamsHost
        internal set

    /** True while the in-memory demo implementation is in use (the UI shows a small banner). */
    val isDemo: Boolean get() = api is FakeDownloadsApi
}

class PowerFastApp : Application(), BrowserHost {
    override fun onCreate() {
        super.onCreate()
        // The process that reads archives (R27) has no rights and needs nothing of the app.
        if (android.os.Process.myUid() % 100_000 >= 90_000) return // isIsolated() needs Android 9
        if (isBrowserProcess(this)) {
            // ":browser" (ADR-008): no database, no engines here; downloads go to the main process.
            BrowserDeps.host = this
            return
        }
        if (Build.VERSION.SDK_INT >= 28) android.webkit.WebView.setDataDirectorySuffix("browser")
        // Real download service (:downloads). The in-memory demo stays available for UI work only.
        // R1a Team C: the service behind a decorator for the add-time rules (site profiles, folders, list position).
        AppGraph.api = com.powerfast.downloader.r1ac.R1acApp.init(this, Downloads.api(this))
        AppGraph.torrentWork = TorrentWork(this).also { Downloads.register(this, it) }
        AppGraph.streams = StreamsHost(this).also { Downloads.register(this, it.hostedWork) }
        com.powerfast.downloader.nearby.Nearby.init(this)
        com.powerfast.downloader.lab.Lab.init(this)
        runCatching { com.powerfast.downloader.ideas.IdeaApp.init(this) }
        com.powerfast.downloader.sms.HomePhone.init(this)
        BrowserDeps.host = this
        BrowserDeps.saveChoice = { private, onChange -> com.powerfast.downloader.vault.SaveChoice(private, onChange) }
        // r1b (C-0176): the floating window also lists torrents and stream jobs.
        BrowserDeps.extraTransfers = com.powerfast.downloader.integration.OverlayTransfers.flow(AppGraph.torrentWork.engine.torrents, AppGraph.streams.entries)
        // FR-221 floating window: start or stop the overlay service according to its saved setting.
        runCatching { OverlayControl.sync(this) }
        // R1a team B: completion actions, link-handler switch, clipboard offer, digit style.
        runCatching { com.powerfast.downloader.r1ab.R1ab.init(this) }
        // Self-update (ADR-015). No source is built in: the user sets the address in Settings.
        runCatching { com.powerfast.downloader.integration.AppUpdater.init(this) }
        // MDM engine (:mdm): opt-in, off by default; hosted by the downloads service while it has active downloads.
        runCatching { com.powerfast.downloader.integration.MdmWiring.init(this) }
        // Start all, Stop all and Exit reach every engine; what 'Exit' stopped goes on now that all engines are there.
        com.powerfast.downloads.r1ac.R1acControl.others = com.powerfast.downloader.integration.EngineControl(this)
        com.powerfast.downloader.r1ac.R1acApp.resumeAfterExit()
    }

    /** Main process: the in-process API (the overlay service reads the list). ":browser": the bridge client. */
    override fun browserDownloads(context: Context): DownloadsApi? =
        if (isBrowserProcess(this)) BrowserBridgeClient.get(context) else com.powerfast.downloader.integration.LocalBrowserDownloads(context, AppGraph.api)

    override fun browserIntent(context: Context, url: String?): android.content.Intent =
        android.content.Intent(context, MainActivity::class.java).setAction(MainActivity.ACTION_OPEN_BROWSER)
            .apply { if (url != null) data = android.net.Uri.parse(url) }

    companion object {
        fun processName(context: Context): String? =
            if (Build.VERSION.SDK_INT >= 28) {
                Application.getProcessName()
            } else {
                runCatching { File("/proc/self/cmdline").readText().trim('\u0000', ' ', '\n') }.getOrNull()
                    ?: context.packageName
            }

        fun isBrowserProcess(context: Context): Boolean = processName(context)?.endsWith(":browser") == true
    }
}
