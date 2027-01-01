package com.powerfast.downloader.integration

import android.content.Context
import android.content.Intent
import com.powerfast.downloader.AppGraph
import com.powerfast.updater.GitHubReleasesSource
import com.powerfast.updater.HttpManifestSource
import com.powerfast.updater.ManifestParser
import com.powerfast.updater.ManifestSource
import com.powerfast.updater.ProxySpec
import com.powerfast.updater.UrlConnectionFetcher
import com.powerfast.updater.android.Updater
import com.powerfast.updater.android.UpdaterConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.net.Proxy

/**
 * Self-update wiring (ADR-015, D-111). No update address is built into the app: the user types one in
 * Settings ("Update source URL"); while it is empty every check ends with "source cannot be reached" and
 * nothing is contacted. Manifests and the APK go through the app's default proxy setting, fail-closed
 * (ADR-019): a proxy that is set but unusable, or a setting that cannot be read, stops the request.
 */
object AppUpdater {
    private const val PREFS = "updater_app"
    private const val KEY_SOURCE = "sourceUrl"

    /** True while the update sheet should be on screen (Settings row, About button, notification tap). */
    val showSheet = MutableStateFlow(false)

    fun init(context: Context) {
        val app = context.applicationContext
        val fetcher = UrlConnectionFetcher(proxyProvider = { currentProxy() })
        val source = ManifestSource {
            val url = sourceUrl(app)
            if (url.isEmpty()) throw IOException("Update source is not set")
            if (isReleasesApi(url)) GitHubReleasesSource(url, fetcher = fetcher).fetch()
            else HttpManifestSource(listOf(url), fetcher).fetch()
        }
        Updater.init(app, UpdaterConfig(source = source, fetcher = fetcher, downloader = DeltaDownloader(app, fetcher)))
    }

    fun sourceUrl(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_SOURCE, null)?.trim().orEmpty()

    fun setSourceUrl(context: Context, url: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_SOURCE, url.trim()).apply()
    }

    fun sourceUrlValid(value: String): Boolean = value.isBlank() || ManifestParser.isHttps(value.trim())

    /** Opens the sheet; starts a check when a source is set and nothing is in progress or on offer. */
    fun open(context: Context) {
        showSheet.value = true
        val api = Updater.peek() ?: return
        val s = api.state.value
        val resting = s is com.powerfast.updater.UpdateState.Idle || s is com.powerfast.updater.UpdateState.UpToDate
        if (resting && sourceUrl(context).isNotEmpty()) Updater.checkNow()
    }

    /** True when [intent] is the tap on an updater notification (the sheet is then shown). */
    fun consumeShowRequest(intent: Intent?): Boolean {
        if (intent?.getBooleanExtra(Updater.EXTRA_SHOW_UPDATE, false) != true) return false
        intent.removeExtra(Updater.EXTRA_SHOW_UPDATE)
        showSheet.value = true
        return true
    }

    /** `…/repos/<owner>/<repo>/releases…` (GitHub, Gitea, Forgejo REST) rather than a manifest file. */
    private fun isReleasesApi(url: String): Boolean {
        val path = url.substringAfter("://").substringAfter('/', "").substringBefore('?')
        return path.contains("repos/") && path.contains("/releases") && !path.endsWith(".json")
    }

    /** Runs on the updater's IO thread. Any failure to learn the setting is a refusal, never "direct". */
    private fun currentProxy(): Proxy? {
        val spec = try {
            runBlocking { withTimeout(5_000) { AppGraph.api.settings.first() } }.proxy
        } catch (e: Exception) {
            throw IOException("Proxy setting is not available")
        }
        return ProxySpec.parse(spec)
    }
}
