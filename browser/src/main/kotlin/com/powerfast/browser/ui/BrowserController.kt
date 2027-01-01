package com.powerfast.browser.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.powerfast.browser.BrowserDeps
import com.powerfast.browser.R
import com.powerfast.browser.adblock.AdBlocker
import com.powerfast.browser.data.BookmarkEntity
import com.powerfast.browser.data.BrowserDb
import com.powerfast.browser.data.BrowserSettings
import com.powerfast.browser.data.HistoryEntity
import com.powerfast.browser.data.SitePermissionEntity
import com.powerfast.browser.data.TabEntity
import com.powerfast.browser.engine.DownloadInfo
import com.powerfast.browser.engine.EngineTabListener
import com.powerfast.browser.engine.EngineUnavailableException
import com.powerfast.browser.engine.HitInfo
import com.powerfast.browser.engine.TabConfig
import com.powerfast.browser.engine.WebViewEngine
import com.powerfast.browser.logic.AdBlockPolicy
import com.powerfast.browser.logic.AddressInput
import com.powerfast.browser.logic.AddressResult
import com.powerfast.browser.logic.CapturedItem
import com.powerfast.browser.logic.DetectionMethod
import com.powerfast.browser.logic.DownloadCandidate
import com.powerfast.browser.logic.DownloadHandOff
import com.powerfast.browser.logic.DownloadHeaders
import com.powerfast.browser.logic.FileNames
import com.powerfast.browser.logic.ManifestInspector
import com.powerfast.browser.logic.MediaClassifier
import com.powerfast.browser.logic.MediaKind
import com.powerfast.browser.logic.NavigationStart
import com.powerfast.browser.logic.NetEntry
import com.powerfast.browser.logic.PopupDecision
import com.powerfast.browser.logic.PopupPolicy
import com.powerfast.browser.logic.Protection
import com.powerfast.browser.logic.Redact
import com.powerfast.browser.logic.ScriptReports
import com.powerfast.browser.logic.Urls
import com.powerfast.browser.logic.UserAgents
import com.powerfast.browser.net.InspectFetcher
import com.powerfast.browser.net.LinkProbe
import com.powerfast.core.unique.LargestImage
import com.powerfast.core.unique.LinkCheck
import com.powerfast.core.unique.Mhtml
import com.powerfast.core.unique.WholePage
import com.powerfast.model.DownloadsApi
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

enum class Screen { BROWSER, BOOKMARKS, HISTORY, ADBLOCK, SITES, SETTINGS, NETWORK, ABOUT, VISITS }

data class AuthRequest(val host: String, val realm: String?, val retry: Boolean, val proceed: (String, String) -> Unit, val cancel: () -> Unit)
data class NewWindowRequest(val url: String, val incognito: Boolean)
data class PendingDownload(
    val candidate: DownloadCandidate,
    val site: String?,
    val cookieDefault: Boolean,
    val origin: String,
    val tabId: String?,
    val recoveryId: Long?,
    val incognito: Boolean,
)
data class FullscreenState(val view: View, val exit: () -> Unit)

/**
 * Main-thread state holder of the browser screen. Owns the engine, the tabs and every sheet or dialog.
 * Lives as long as the host activity and survives changes of the selected app tab.
 */
class BrowserController internal constructor(internal val session: BrowserSession, private val scope: CoroutineScope) {
    val activity = session.activity
    private val ctx: Context = activity.applicationContext
    private val main = Handler(Looper.getMainLooper())
    val settings = BrowserSettings.get(ctx)
    val db = BrowserDb.get(ctx)
    val adBlocker = AdBlocker.get(ctx)
    val engine = WebViewEngine(activity)
    private val downloads: DownloadsApi? by lazy { BrowserDeps.downloads(ctx) }
    val downloadsConnected: Boolean get() = downloads != null

    val tabs = mutableStateListOf<TabState>()
    var current by mutableIntStateOf(0)
    var screen by mutableStateOf(Screen.BROWSER)
    var tabsPanel by mutableStateOf(false)
    var optionsPanel by mutableStateOf(false)
    var mediaSheet by mutableStateOf(false)
    var longPress by mutableStateOf<HitInfo?>(null)
    var pendingDownload by mutableStateOf<PendingDownload?>(null)
    var auth by mutableStateOf<AuthRequest?>(null)
    var newWindow by mutableStateOf<NewWindowRequest?>(null)
    var findOpen by mutableStateOf(false)
    var findResult by mutableStateOf<Pair<Int, Int>?>(null)
    var fullscreen by mutableStateOf<FullscreenState?>(null)
    var engineUnavailable by mutableStateOf<String?>(null)
    var proxyFailed by mutableStateOf(false)
    var adblockOutdated by mutableStateOf(false)
    var adblockAgeDays by mutableStateOf<Int?>(null)
    var adblockUpdating by mutableStateOf(false)
    var incognitoNotice by mutableStateOf(false)
    var confirmCloseAll by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)
    var sitePerms by mutableStateOf<Map<String, SitePermissionEntity>>(emptyMap())
    private var lastAuthHost: String? = null
    private var lastAuthAt = 0L
    private var proxySpec: String? = null

    val tab: TabState? get() = tabs.getOrNull(current)

    fun str(id: Int, vararg args: Any): String = activity.getString(id, *args)
    fun say(id: Int, vararg args: Any) { message = str(id, *args) }

    // ---------- start-up ----------

    private val pendingLinks = ArrayDeque<String>()
    private var tabsRestored = false

    internal fun start() {
        scope.launch {
            sitePerms = withContext(Dispatchers.IO) { db.sites().allNow().associateBy { it.site } }
            adBlocker.reload()
            refreshAdblockBanner()
            applyProxy()
            val restored = if (settings.current.rememberTabs) withContext(Dispatchers.IO) { db.tabs().all() } else emptyList()
            for (t in restored) tabs.add(TabState(t.id, false, t.url, t.title).also { it.desktop = t.desktopMode })
            current = restored.indexOfFirst { it.selected }.coerceAtLeast(0)
            tabsRestored = true
            if (pendingLinks.isEmpty()) {
                if (tabs.isEmpty()) newTab(null, incognito = false, background = false) else select(current)
            } else {
                while (pendingLinks.isNotEmpty()) openLink(pendingLinks.removeFirst())
            }
            if (!proxySettingsUnknown) adBlocker.updateIfDue(BrowserDeps.listFetcher, proxySpec)
            refreshAdblockBanner()
            com.powerfast.browser.adblock.AdListUpdateJob.sync(activity.applicationContext) // r1b: daily background update
        }
        scope.launch { db.sites().all().collect { list -> sitePerms = list.associateBy { it.site } } }
    }

    /** True while Settings.proxy could not be read from the main process: no page loads (ADR-019, fail closed). */
    var proxySettingsUnknown by mutableStateOf(false)

    /**
     * Reads Settings.proxy from the main process and applies it to WebView. A failed or timed-out read is NOT
     * "no proxy": the engine refuses every request until a later read succeeds ([com.powerfast.browser.logic.BrowserProxyRules]).
     */
    private suspend fun applyProxy(): Boolean {
        val api = downloads
        val read = if (api == null) null else withTimeoutOrNull(PROXY_READ_TIMEOUT_MS) {
            try { com.powerfast.browser.logic.ProxyRead.Known(api.settings.first().proxy) } catch (e: Exception) { null }
        }
        return when (val d = com.powerfast.browser.logic.BrowserProxyRules.decide(read)) {
            com.powerfast.browser.logic.ProxyDecision.Block -> {
                proxySettingsUnknown = true
                proxyFailed = true
                engine.blockAllRequests()
                false
            }
            is com.powerfast.browser.logic.ProxyDecision.Apply -> {
                proxySettingsUnknown = false
                proxySpec = d.spec
                engine.setProxy(d.spec) { ok -> proxyFailed = !ok }
                true
            }
        }
    }

    /** Runs [then] after the proxy setting is known; tries to read it again first when it was not. */
    private fun whenProxyKnown(then: () -> Unit) {
        if (!proxySettingsUnknown) { then(); return }
        scope.launch { if (applyProxy()) then() }
    }

    suspend fun refreshAdblockBanner() {
        adblockOutdated = adBlocker.isOutdated()
        adblockAgeDays = com.powerfast.browser.logic.AdBlockSchedule.ageDays(adBlocker.lastSuccess(), System.currentTimeMillis())
    }

    fun updateAdblockNow() {
        if (adblockUpdating) return
        adblockUpdating = true
        scope.launch {
            // Fail closed (ADR-019): no list download while the proxy setting is unknown.
            if (proxySettingsUnknown && !applyProxy()) {
                adblockUpdating = false
                say(R.string.adblock_update_failed)
                return@launch
            }
            val failed = adBlocker.updateAll(BrowserDeps.listFetcher, proxySpec)
            adblockUpdating = false
            refreshAdblockBanner()
            say(if (failed == 0) R.string.adblock_updated else R.string.adblock_update_failed)
        }
    }

    // ---------- tabs ----------

    fun openLink(url: String) {
        if (!Urls.isHttp(url)) return
        screen = Screen.BROWSER
        if (!tabsRestored) pendingLinks.addLast(url)
        else newTab(url, incognito = false, background = false)
    }

    fun newTab(url: String?, incognito: Boolean, background: Boolean) {
        if (incognito && !engine.capabilities.multiProfile && !settings.current.incognitoNoticeShown) {
            incognitoNotice = true
            settings.update { it.copy(incognitoNoticeShown = true) }
        }
        val t = TabState(UUID.randomUUID().toString(), incognito, url ?: "about:blank")
        val index = if (tabs.isEmpty()) 0 else (current + 1).coerceAtMost(tabs.size)
        tabs.add(index, t)
        if (!background || tabs.size == 1) select(index) else saveTabs()
    }

    fun select(index: Int) {
        if (index !in tabs.indices) return
        tab?.engineTab?.onPause()
        current = index
        val t = tabs[index]
        ensureEngine(t)
        engine.setServiceWorkerListener(t.engineListener)
        session.updateVisibility()
        findOpen = false
        saveTabs()
    }

    fun ensureEngine(t: TabState) {
        if (!session.visible || t.engineTab != null) return
        try {
            val l = Listener(t)
            t.engineListener = l
            t.engineTab = engine.createTab(t.id, t.incognito, configFor(t), l)
            if (tabs.getOrNull(current) === t) engine.setServiceWorkerListener(l)
            engineUnavailable = null
            val u = t.pendingUrl
            t.pendingUrl = null
            if (u != null) t.engineTab?.load(u)
        } catch (e: EngineUnavailableException) {
            engineUnavailable = e.message ?: "WebView"
        }
    }

    fun close(t: TabState) {
        val i = tabs.indexOf(t)
        if (i < 0) return
        t.engineTab?.destroy(); t.engineTab = null
        tabs.removeAt(i)
        if (t.incognito && tabs.none { it.incognito }) engine.clearIncognitoData { }
        if (tabs.isEmpty()) newTab(null, false, false)
        else select(if (current >= tabs.size) tabs.size - 1 else if (i < current) current - 1 else current)
        saveTabs()
    }

    fun closeAll() {
        val hadIncognito = tabs.any { it.incognito }
        tabs.forEach { it.engineTab?.destroy(); it.engineTab = null }
        tabs.clear()
        if (hadIncognito) engine.clearIncognitoData { }
        newTab(null, false, false)
    }

    fun closeSeveral(ids: Set<String>) { tabs.filter { it.id in ids }.forEach { close(it) } }

    fun saveTabs() {
        if (!tabsRestored) return
        if (!settings.current.rememberTabs) { scope.launch(Dispatchers.IO) { db.tabs().clear() }; return }
        val now = System.currentTimeMillis()
        val list = tabs.filter { !it.incognito }.mapIndexed { i, t ->
            TabEntity(t.id, if (t.isBlank) "about:blank" else t.url, t.title, i, t.desktop, tabs.indexOf(t) == current, now)
        }
        scope.launch(Dispatchers.IO) { db.tabs().replaceAll(list) }
    }

    fun finishActivity() = session.onExit()

    fun openSettings(section: BrowserSettingsSection = BrowserSettingsSection.GENERAL) {
        val route = session.onSettings
        if (route != null) route(section) else screen = when (section) {
            BrowserSettingsSection.GENERAL -> Screen.SETTINGS
            BrowserSettingsSection.ADBLOCK -> Screen.ADBLOCK
            BrowserSettingsSection.SITES -> Screen.SITES
        }
    }

    internal fun leaveBrowserTab() {
        fullscreen?.exit?.invoke()
        mediaSheet = false
        longPress = null
        pendingDownload = null
        newWindow = null
        auth?.cancel?.invoke()
        auth = null
        tabsPanel = false
        optionsPanel = false
        saveTabs()
    }

    internal fun destroy(finishing: Boolean) {
        if (finishing && tabs.any { it.incognito }) engine.clearIncognitoData { }
        engine.setServiceWorkerListener(null)
        tabs.forEach { it.engineTab?.destroy(); it.engineTab = null }
    }

    // ---------- navigation ----------

    fun submitAddress(text: String) {
        val p = settings.current
        when (val r = AddressInput.parse(text, p.searchEngine, p.customSearchTemplate)) {
            is AddressResult.Load -> load(r.url)
            is AddressResult.Search -> whenProxyKnown {
                tab?.submittedSearch = r
                loadNow(r.url)
            }
            is AddressResult.External -> openExternal(r.uri)
            is AddressResult.Rejected -> say(when (r.reason) {
                AddressResult.Reason.UNSAFE_SCHEME -> R.string.address_unsafe
                AddressResult.Reason.BAD_SEARCH_TEMPLATE -> R.string.address_bad_template
                AddressResult.Reason.EMPTY -> R.string.address_empty
            })
        }
    }

    fun load(url: String) = whenProxyKnown { loadNow(url) }

    private fun loadNow(url: String) {
        val t = tab ?: return
        ensureEngine(t)
        t.error = null
        if (url == "about:blank") { t.url = url; t.title = ""; t.sniffer.clear(); t.snifferVersion++ }
        t.engineTab?.load(url)
    }

    fun home() = load(settings.current.homePage.ifBlank { "about:blank" })
    fun back() { tab?.engineTab?.goBack() }
    fun forward() { tab?.engineTab?.goForward() }
    fun reload() = whenProxyKnown { reloadNow() }

    private fun reloadNow() { val t = tab ?: return; t.error = null; if (t.engineTab == null) { ensureEngine(t); t.engineTab?.load(t.url) } else t.engineTab?.reload() }
    fun stop() { tab?.engineTab?.stop() }

    /** Back key: fullscreen > sheets > panels > history > (false: let the activity finish). */
    fun handleBack(): Boolean {
        fullscreen?.let { it.exit(); return true }
        if (screen != Screen.BROWSER) { screen = Screen.BROWSER; return true }
        if (tabsPanel || optionsPanel) { tabsPanel = false; optionsPanel = false; return true }
        if (findOpen) { closeFind(); return true }
        val t = tab ?: return false
        if (t.canBack) { t.engineTab?.goBack(); return true }
        return false
    }

    // ---------- per-tab configuration ----------

    fun site(url: String?): SitePermissionEntity? = Urls.siteKey(url)?.let { sitePerms[it] }

    private fun systemDark(): Boolean = (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    fun configFor(t: TabState): TabConfig {
        val p = settings.current
        val s = site(t.url)
        return TabConfig(
            javascript = s?.javascript ?: p.javascript,
            blockImages = s?.images?.not() ?: p.blockImages,
            userAgent = UserAgents.effective(p.userAgentMode, p.customUserAgent, t.desktop, engine.defaultUserAgent),
            desktop = t.desktop,
            darken = p.webDarkMode.darken(systemDark()),
            captureMedia = p.captureMedia,
            recordCalls = p.recordCalls,
        )
    }

    fun userAgentFor(t: TabState): String? = configFor(t).userAgent ?: engine.defaultUserAgent

    fun reapply(target: TabState? = tab, reload: Boolean = true) {
        val t = target ?: return
        t.capture = settings.current.captureMedia
        t.engineTab?.applyConfig(configFor(t))
        if (reload && !t.isBlank) t.engineTab?.reload()
    }

    fun reapplyAll() { tabs.forEach { reapply(it, reload = it == tab) } }

    fun toggleDesktop() {
        val t = tab ?: return
        t.desktop = !t.desktop
        reapply(t)
        saveTabs()
    }

    fun updateSite(url: String?, transform: (SitePermissionEntity) -> SitePermissionEntity) {
        val key = Urls.siteKey(url) ?: return
        val next = transform(sitePerms[key] ?: SitePermissionEntity(key)).copy(updatedAtMillis = System.currentTimeMillis())
        sitePerms = sitePerms + (key to next)
        scope.launch(Dispatchers.IO) { db.sites().put(next) }
        tabs.filter { Urls.siteKey(it.url) == key }.forEach { it.siteAdblock = next.adblock ?: true }
    }

    fun toggleSiteJavascript() { val t = tab ?: return; val cur = configFor(t).javascript; updateSite(t.url) { it.copy(javascript = !cur) }; reapply(t) }
    fun toggleSiteImages() { val t = tab ?: return; val blocked = configFor(t).blockImages; updateSite(t.url) { it.copy(images = blocked) }; reapply(t) }
    fun toggleSiteAdblock() { val t = tab ?: return; val on = site(t.url)?.adblock ?: true; updateSite(t.url) { it.copy(adblock = !on) }; t.siteAdblock = !on; reapply(t) }

    // ---------- find in page ----------

    fun find(q: String) { if (q.isEmpty()) { tab?.engineTab?.clearFind(); findResult = null } else tab?.engineTab?.find(q) }
    fun findNext(forward: Boolean) { tab?.engineTab?.findNext(forward) }
    fun closeFind() { findOpen = false; findResult = null; tab?.engineTab?.clearFind() }

    // ---------- page actions ----------

    fun copy(text: String) {
        val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("URL", text))
        say(R.string.copied)
    }

    fun share(url: String, title: String?) {
        val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, url)
        if (!title.isNullOrBlank()) i.putExtra(Intent.EXTRA_SUBJECT, title)
        try { activity.startActivity(Intent.createChooser(i, str(R.string.action_send))) } catch (e: Exception) { say(R.string.no_app) }
    }

    /** B-0266 "Open": hand the page to another browser chosen by the user (never back to us). */
    fun openInOtherBrowser(url: String) {
        val i = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)
        try { activity.startActivity(Intent.createChooser(i, str(R.string.action_open_external))) } catch (e: Exception) { say(R.string.no_app) }
    }

    fun openExternal(uri: String) {
        val i = try {
            if (uri.startsWith("intent:", true)) Intent.parseUri(uri, Intent.URI_INTENT_SCHEME).apply {
                // Never let a page start a non-exported or arbitrary component of ours or others (NFR-SAF-04).
                component = null; selector = null; addCategory(Intent.CATEGORY_BROWSABLE)
                // launchFlags from the page must not grant our URI permissions to the target app.
                flags = flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or Intent.FLAG_GRANT_PREFIX_URI_PERMISSION).inv()
                clipData = null
            } else Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addCategory(Intent.CATEGORY_BROWSABLE)
        } catch (e: Exception) { null } ?: return
        try { activity.startActivity(i) } catch (e: Exception) {
            // intent: URIs may carry a browser_fallback_url (http/https only).
            val fallback = try { Intent.parseUri(uri, Intent.URI_INTENT_SCHEME).getStringExtra("browser_fallback_url") } catch (x: Exception) { null }
            if (fallback != null && Urls.isHttp(fallback)) load(fallback) else say(R.string.no_app)
        }
    }

    // ---------- bookmarks and history ----------

    fun bookmarkCurrent() {
        val t = tab ?: return
        if (t.isBlank) return
        scope.launch(Dispatchers.IO) {
            val existing = db.bookmarks().byUrl(t.url)
            if (existing != null) { db.bookmarks().deleteOne(existing.id); withContext(Dispatchers.Main) { say(R.string.bookmark_removed) } }
            else {
                db.bookmarks().insert(BookmarkEntity(parentId = null, isFolder = false, title = t.title.ifBlank { t.url }, url = t.url, position = db.bookmarks().nextPosition(null), createdAtMillis = System.currentTimeMillis()))
                withContext(Dispatchers.Main) { say(R.string.bookmark_added) }
            }
        }
    }

    private fun recordHistory(t: TabState, url: String) {
        if (t.incognito || !settings.current.historyEnabled || !Urls.isHttp(url)) return
        scope.launch(Dispatchers.IO) {
            val last = db.history().latest()
            if (last?.url != url) db.history().insert(HistoryEntity(url = url, title = t.title, visitedAtMillis = System.currentTimeMillis()))
        }
    }

    // ---------- downloads ----------

    /** The choice in the open confirmation sheet: the private folder instead of public storage. */
    var savePrivate by mutableStateOf(false)

    fun offerDownload(c: DownloadCandidate) {
        if (!c.protection.downloadable) { say(R.string.media_protected_short); return }
        if (!Urls.isHttp(c.url)) { say(R.string.download_scheme_unsupported); return }
        if (pendingDownload != null || recovering) return
        val privateTab = tab?.incognito == true
        val siteKey = if (privateTab) null else Urls.siteKey(c.url)
        val consent = siteKey?.let { sitePerms[it]?.cookieConsent } ?: "ASK"
        linkProblem = null
        savePrivate = false
        pendingDownload = PendingDownload(
            c, siteKey, consent == "ALLOW", Urls.host(c.url) ?: "",
            tab?.id, session.recovery?.id, privateTab,
        )
    }

    var recovering by mutableStateOf(false)
        private set

    /** X22: the open page as one file that opens anywhere and is also a ZIP. The user picks the place. */
    fun savePageAsOneFile() {
        val t = tab ?: return
        val page = t.engineTab ?: return
        val title = t.title.ifBlank { Urls.host(t.url) ?: "page" }
        val url = t.url
        session.onPagePicked = { uri ->
            val mht = java.io.File(ctx.cacheDir, "page-${System.nanoTime()}.mht")
            say(R.string.uq_page_saving)
            page.savePage(mht) { ok ->
                scope.launch {
                    val done = ok && withContext(Dispatchers.IO) {
                        try {
                            if (mht.length() > 100L shl 20) throw java.io.IOException("too large")
                            val day = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.ROOT).format(java.util.Date())
                            val b = WholePage.build(Mhtml.parse(mht.readBytes()), title, day)
                            ctx.contentResolver.openOutputStream(uri, "wt")?.use { it.write(b) } != null
                        } catch (e: Exception) {
                            false
                        } catch (e: OutOfMemoryError) {
                            false
                        }
                    }
                    mht.delete()
                    say(if (done) R.string.uq_page_saved else R.string.uq_page_failed)
                }
            }
        }
        runCatching { session.savePage.launch(FileNames.sanitize("$title.html")) }.onFailure { say(R.string.uq_page_failed) }
    }

    // ---------- R22: visited pages kept for searching ----------

    val visits by lazy { com.powerfast.core.unique.VisitArchive(java.io.File(ctx.filesDir, "visits")) { settings.current.keepVisitsMb.toLong() shl 20 } }

    private fun keepVisit(t: TabState, url: String) {
        val s = settings.current
        val never = s.keepVisitsNever.split('\n', ',', ' ').filter { it.isNotBlank() }
        if (!s.keepVisits || t.incognito || !com.powerfast.core.unique.VisitArchive.allowed(url, never)) return
        scope.launch {
            kotlinx.coroutines.delay(4_000) // pages that build themselves need a moment; short visits are not kept
            val page = t.engineTab ?: return@launch
            if (t.url != url || t.loading || page.currentUrl() != url || !settings.current.keepVisits) return@launch
            val f = java.io.File(ctx.cacheDir, "visit-${System.nanoTime()}.mht")
            val title = t.title
            page.savePage(f) { ok ->
                scope.launch(Dispatchers.IO) {
                    try { if (ok && f.length() in 1..(30L shl 20)) visits.add(url, title, f.readBytes(), System.currentTimeMillis(), never) } catch (e: Exception) { } catch (e: OutOfMemoryError) { } finally { f.delete() }
                }
            }
        }
    }

    // ---------- X25: call recorder ----------

    private class CallFile(val tab: TabState, val file: java.io.File) { val out = file.outputStream(); var next = 0; var broken = false }
    private var call: CallFile? = null
    val recordingTab: TabState? get() = callTab
    private var callTab by mutableStateOf<TabState?>(null)
    /** A finished recording that has no place yet. */
    var unsavedCall by mutableStateOf<java.io.File?>(null)
        private set

    fun recordCall(t: TabState) {
        if (call != null) { call?.tab?.engineTab?.recordCall(false); return }
        if (t.sniffer.pageUsesEme) { say(R.string.media_protected_short); return }
        unsavedCall?.delete(); unsavedCall = null
        ctx.cacheDir.listFiles { f -> f.name.startsWith("call-") }?.forEach { it.delete() }
        call = CallFile(t, java.io.File(ctx.cacheDir, "call-${System.currentTimeMillis()}.webm"))
        callTab = t
        t.engineTab?.recordCall(true)
        // No answer means that the call ended in the meantime.
        scope.launch { kotlinx.coroutines.delay(5_000); if (call?.tab === t && call?.next == 0) endCall() }
    }

    private fun onCallEvent(t: TabState, e: com.powerfast.browser.logic.CallEvent) {
        if (e is com.powerfast.browser.logic.CallEvent.Tracks) { t.callTracks = e.count; return }
        val c = call?.takeIf { it.tab === t } ?: return
        when (e) {
            is com.powerfast.browser.logic.CallEvent.Started -> say(if (e.sound) R.string.uq_call_started else R.string.uq_call_touch)
            is com.powerfast.browser.logic.CallEvent.Data -> if (!c.broken) {
                // A few hundred KB each second; a gap would make the rest unreadable, so it ends the file there.
                if (e.number != c.next) c.broken = true else try { c.out.write(e.bytes); c.next++ } catch (x: java.io.IOException) { c.broken = true; t.engineTab?.recordCall(false) }
            }
            else -> endCall()
        }
    }

    private fun endCall() {
        val c = call ?: return
        call = null
        callTab = null
        runCatching { c.out.close() }
        if (c.file.length() == 0L) { c.file.delete(); say(R.string.uq_call_failed); return }
        unsavedCall = c.file
        saveCall()
    }

    fun saveCall() {
        val f = unsavedCall ?: return
        session.onCallPicked = { uri ->
            scope.launch {
                val ok = withContext(Dispatchers.IO) { runCatching { ctx.contentResolver.openOutputStream(uri, "wt")!!.use { o -> f.inputStream().use { it.copyTo(o) } } }.isSuccess }
                if (ok) { f.delete(); if (unsavedCall == f) unsavedCall = null }
                say(if (ok) R.string.uq_call_saved else R.string.uq_page_failed)
            }
        }
        runCatching { session.saveCall.launch(f.name) }.onFailure { say(R.string.uq_page_failed) }
    }

    /** X05: the link test of the open confirmation sheet; null = not tested or good. */
    var linkProblem by mutableStateOf<LinkCheck.Verdict?>(null)
    var linkTesting by mutableStateOf(false)
        private set

    /**
     * Tests the link with the same headers the download will send, and hands it over only when the answer looks like
     * the file. A problem is shown in the sheet, where the user can still download. No answer is not a problem.
     */
    fun testThenDownload(p: PendingDownload, fileName: String, sendCookies: Boolean, remember: Boolean) {
        if (linkTesting || pendingDownload !== p) return
        if (linkProblem != null || session.recovery != null || proxySettingsUnknown || proxyFailed) { confirmDownload(p, fileName, sendCookies, remember); return }
        val cookie = if (sendCookies) engine.cookiesFor(p.candidate.url, p.incognito) else null
        val headers = DownloadHeaders.build(p.candidate.url, p.candidate.pageUrl, p.candidate.userAgent, cookie, sendCookies)
        linkTesting = true
        scope.launch {
            try {
                val verdict = withContext(Dispatchers.IO) {
                    runCatching { LinkProbe.ask(p.candidate.url, headers, proxySpec) }.getOrNull()
                }?.let { LinkCheck.verdict(it.code, it.mime, it.total, p.candidate.mimeType, p.candidate.sizeBytes, "Cookie" in headers) } ?: LinkCheck.Verdict.GOOD
                if (pendingDownload !== p) return@launch
                if (verdict == LinkCheck.Verdict.GOOD) confirmDownload(p, fileName, sendCookies, remember) else linkProblem = verdict
            } finally {
                linkTesting = false
            }
        }
    }

    /** R24: offers the largest version of an image that the site really serves, or says that there is none. */
    fun offerLargestImage(original: DownloadCandidate) {
        if (linkTesting) return
        if (proxySettingsUnknown || proxyFailed) { offerDownload(original); return }
        linkTesting = true
        say(R.string.uq_image_looking)
        scope.launch {
            try {
                val best = withContext(Dispatchers.IO) {
                    fun size(u: String) = runCatching {
                        LinkProbe.ask(u, DownloadHeaders.build(u, original.pageUrl, original.userAgent, null, false), proxySpec)
                    }.getOrNull()?.takeIf { it.code in 200..299 && it.mime?.startsWith("image/", true) == true }
                    val options = LargestImage.candidates(original.url).take(4)
                    val now = if (options.isEmpty()) null else size(original.url)
                    options.mapNotNull { u -> size(u)?.let { a -> Triple(u, a.total ?: 0L, a.mime) } }
                        .filter { it.second > (now?.total ?: 0L) }.maxByOrNull { it.second }
                }
                if (best == null) { say(R.string.uq_image_none); offerDownload(original) }
                else offerDownload(original.copy(url = best.first, fileName = FileNames.guess(best.first, null, best.third).let { if (it.contains('.')) it else "$it.jpg" }, mimeType = best.third, sizeBytes = best.second))
            } finally {
                linkTesting = false
            }
        }
    }

    fun confirmDownload(p: PendingDownload, fileName: String, sendCookies: Boolean, remember: Boolean) {
        if (pendingDownload !== p) return
        pendingDownload = null
        val target = session.recovery
        if (p.tabId != tab?.id || p.recoveryId != target?.id || recovering) return
        val api = downloads
        if (api == null) { say(R.string.downloads_not_connected); return }
        if (remember && p.site != null) {
            val key = Urls.siteKey(p.candidate.url) ?: p.site
            val next = (sitePerms[key] ?: SitePermissionEntity(key)).copy(cookieConsent = if (sendCookies) "ALLOW" else "DENY", updatedAtMillis = System.currentTimeMillis())
            sitePerms = sitePerms + (key to next)
            scope.launch(Dispatchers.IO) { db.sites().put(next) }
        }
        val cookie = if (sendCookies) engine.cookiesFor(p.candidate.url, p.incognito) else null
        val private = savePrivate
        scope.launch {
            try {
                if (target == null) {
                    DownloadHandOff(api).add(p.candidate.copy(fileName = fileName), cookie, sendCookies, private)
                    say(R.string.download_added, fileName)
                } else {
                    if (recovering) return@launch
                    recovering = true
                    try {
                        DownloadHandOff(api).recover(target.id, p.candidate, cookie, sendCookies)
                        if (session.recovery === target) {
                            session.recovery = null
                            say(R.string.recovery_success, target.fileName)
                            session.onRecovered(target.id)
                        }
                    } finally {
                        recovering = false
                    }
                }
            } catch (e: Exception) {
                message = str(R.string.download_failed_to_add) + " " + (e.message?.let { Redact.url(it) } ?: "")
            }
        }
    }

    /**
     * Long press on a `<video>`/`<audio>` with an http(s) source. Goes through the sniffer so the same
     * protection rules apply as in the media list: EME on the page or a protected manifest is never offered,
     * and a manifest is inspected first (the media list opens and shows "checking").
     */
    fun offerMediaUrl(t: TabState, url: String) {
        if (!Urls.isHttp(url)) return
        val classified = MediaClassifier.classify(url, null)
        val kind = if (classified.isManifest || classified == MediaKind.AUDIO) classified else MediaKind.VIDEO
        if (t.sniffer.add(url, null, t.url, t.title, DetectionMethod.MEDIA_ELEMENT, System.currentTimeMillis(), forceKind = kind)) {
            t.snifferVersion++
            if (kind.isManifest) inspect(t, url, kind)
        }
        val key = if (kind.isManifest) url.substringBefore('#') else t.sniffer.keyOf(url)
        val item = t.sniffer.snapshot().firstOrNull { it.url == key }
        when {
            item == null -> say(R.string.media_protected_short)
            item.downloadable -> offerDownload(candidateFor(item, t))
            item.drmClass == com.powerfast.browser.logic.DrmClass.UNKNOWN -> { mediaSheet = true }
            else -> say(R.string.media_protected_short)
        }
    }

    fun candidateFor(item: CapturedItem, t: TabState): DownloadCandidate {
        val name = item.documentName ?: FileNames.guess(item.url, null, item.mimeType).let { n ->
            // Always the manifest's own extension: the main process opens the quality picker by it (BUG-BROWSER-0.3.0 #6, bug-streams 0.3.0; one rule: "index.php" becomes "index.m3u8", not "index.php.m3u8").
            val ext = if (item.kind == MediaKind.HLS) ".m3u8" else ".mpd"
            if (item.kind.isManifest && !n.lowercase().endsWith(ext)) n.substringBeforeLast('.', n).ifBlank { "stream" } + ext else n
        }
        return DownloadCandidate(item.url, name, item.mimeType, item.displaySize, t.url, userAgentFor(t), item.protection.takeIf { item.downloadable } ?: if (item.protection == Protection.NONE) Protection.UNKNOWN else item.protection)
    }

    /** Fills in sizes of progressive files when the media list opens (FR-107 B-0198 "size where known"). */
    fun probeSizes(t: TabState) {
        val api = downloads ?: return
        val items = t.sniffer.topLevel().filter { (it.kind == MediaKind.VIDEO || it.kind == MediaKind.AUDIO) && it.sizeBytes == null && it.downloadable }.take(10)
        for (i in items) scope.launch {
            val r = try { withContext(Dispatchers.IO) { api.probe(i.url, mapOfNotNull("Referer" to t.url, "User-Agent" to userAgentFor(t))) } } catch (e: Exception) { null }
            if (r != null && t.sniffer.attachSize(i.url, r.totalBytes, r.mimeType)) t.snifferVersion++
        }
    }

    private fun mapOfNotNull(vararg pairs: Pair<String, String?>): Map<String, String> = pairs.mapNotNull { (k, v) -> v?.let { k to it } }.toMap()

    // ---------- B-0269 ----------

    private val systemAlias get() = ComponentName(activity.packageName, "com.powerfast.browser.ui.SystemBrowserEntry")

    fun isSystemBrowserEnabled(): Boolean = activity.packageManager.getComponentEnabledSetting(systemAlias) != PackageManager.COMPONENT_ENABLED_STATE_DISABLED

    fun setSystemBrowserEnabled(on: Boolean) {
        activity.packageManager.setComponentEnabledSetting(systemAlias,
            if (on) PackageManager.COMPONENT_ENABLED_STATE_DEFAULT else PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
    }

    fun clearBrowsingData(history: Boolean, cookies: Boolean, cache: Boolean) {
        engine.clearBrowsingData(cookies, cache) {}
        if (history) scope.launch(Dispatchers.IO) { db.history().clear() }
        say(R.string.cleared)
    }

    // ---------- the tab listener ----------

    private inner class Listener(private val t: TabState) : EngineTabListener {
        private fun ui(block: () -> Unit) = main.post(block)
        private fun bump() { t.snifferVersion++ }

        override fun onPageStarted(url: String) {
            t.callTracks = 0
            if (call?.tab === t) endCall()
            t.secureUrl = null
            if (t.submittedSearch?.url != url) t.submittedSearch = null
            val newSite = Urls.siteKey(url) != Urls.siteKey(t.url)
            t.url = url
            t.loading = true
            t.error = null
            t.pageUrlForThreads = url
            t.pageHost = Urls.host(url)
            val s = site(url)
            t.siteAdblock = s?.adblock ?: true
            t.capture = settings.current.captureMedia
            // BUG-BROWSER-0.3.0 #3: keep what the new page already reported before this (late) callback.
            t.sniffer.resetForNavigation(NavigationStart.resetPoint(t.mainFrameRequest, url, System.currentTimeMillis()))
            t.mainFrameRequest = null
            t.net.clear(); t.blockedCounter.set(0); t.blockedOnPage = 0
            // List a direct media or document URL opened as the page itself.
            if (t.capture) {
                val k = MediaClassifier.classify(url, null)
                if (k.isMedia || k == MediaKind.DOCUMENT) {
                    t.sniffer.add(url, null, url, t.title, DetectionMethod.NETWORK_REQUEST, System.currentTimeMillis())
                    if (k.isManifest) inspect(t, url, k)
                }
            }
            bump()
            if (newSite) {
                s?.desktopMode?.let { t.desktop = it }
                t.engineTab?.applyConfig(configFor(t))
            }
        }

        override fun onPageFinished(url: String) {
            t.secureUrl = url.takeIf {
                it == t.url && t.error == null && it.startsWith("https://", ignoreCase = true) &&
                    t.engineTab?.hasCertificate == true
            }
            t.loading = false
            t.canBack = t.engineTab?.canGoBack() == true
            t.canForward = t.engineTab?.canGoForward() == true
            recordHistory(t, url)
            keepVisit(t, url)
            saveTabs()
        }

        override fun onUrlChanged(url: String, isReload: Boolean) {
            t.url = url
            t.pageUrlForThreads = url
            t.canBack = t.engineTab?.canGoBack() == true
            t.canForward = t.engineTab?.canGoForward() == true
        }

        override fun onProgress(percent: Int) { t.progress = percent; if (percent >= 100) t.loading = false }

        override fun onTitle(title: String) {
            t.title = title
            t.pageTitleForThreads = title
            if (!t.incognito && settings.current.historyEnabled && Urls.isHttp(t.url)) {
                val u = t.url
                scope.launch(Dispatchers.IO) { db.history().updateLatestTitle(u, title) }
            }
        }

        override fun shouldBlockRequest(url: Uri, isMainFrame: Boolean): Boolean {
            val s = settings.current
            val block = AdBlockPolicy.shouldBlock(s.adblockEnabled, t.siteAdblock, isMainFrame, url.host, t.pageHost, adBlocker.matcher)
            if (block) {
                t.blockedCounter.incrementAndGet()
                ui { t.blockedOnPage = t.blockedCounter.get(); settings.addBlocked(1) }
            }
            return block
        }

        override fun onRequestObserved(url: String, isMainFrame: Boolean, method: String?, headers: Map<String, String>?, blocked: Boolean) {
            val now = System.currentTimeMillis()
            if (isMainFrame && !blocked) t.mainFrameRequest = NavigationStart(url, now)
            t.net.request(now, method, url, isMainFrame, blocked, headers)
            if (blocked || isMainFrame || !t.capture) return
            val ranged = headers?.keys?.any { it.equals("Range", true) } == true
            val kind = MediaClassifier.classify(url, null)
            if (kind == MediaKind.NONE || kind == MediaKind.IMAGE && headers?.get("Accept")?.contains("image") != true) return
            if (kind == MediaKind.DOCUMENT && !method.equals("GET", ignoreCase = true)) return
            val changed = t.sniffer.add(url, null, t.pageUrlForThreads, t.pageTitleForThreads, DetectionMethod.NETWORK_REQUEST, System.currentTimeMillis(), hasRangeHeader = ranged)
            if (changed) ui { bump(); if (kind.isManifest) inspect(t, url, kind) }
            else if (kind == MediaKind.SEGMENT) ui { bump() }
        }

        override fun onCall(event: com.powerfast.browser.logic.CallEvent) { ui { onCallEvent(t, event) } }

        override fun onScriptMessage(json: String, isMainFrame: Boolean) {
            val r = ScriptReports.parse(json) ?: return
            ui {
                if (!t.capture) return@ui
                val now = System.currentTimeMillis()
                when (r.type) {
                    "viewer" -> if (isMainFrame) t.sniffer.updateViewer(r.viewer, now)
                    "eme" -> t.sniffer.markEme(r.keySystem, now)
                    "mse" -> t.sniffer.markMse()
                    "blob" -> t.sniffer.markBlobMedia()
                    "sb" -> t.sniffer.addSourceBufferType(r.mime)
                    "doc" -> {
                        if (r.kind() == MediaKind.DOCUMENT) {
                            t.sniffer.add(
                                r.url, r.mime?.takeIf { it.isNotBlank() }, t.url, t.title,
                                DetectionMethod.DOCUMENT_ELEMENT, now, inFrame = !isMainFrame, document = r.document,
                            )
                        }
                    }
                    "net", "el" -> {
                        val method = if (r.type == "net") DetectionMethod.FETCH_XHR else DetectionMethod.MEDIA_ELEMENT
                        // BUG-BROWSER-0.3.0 #2: element sources without a media extension are video/audio by their tag.
                        val kind = r.kind()
                        if (kind != MediaKind.NONE && t.sniffer.add(r.url, r.mime?.takeIf { it.isNotBlank() }, t.url, t.title, method, now, inFrame = !isMainFrame, forceKind = kind) && kind.isManifest) inspect(t, r.url, kind)
                    }
                    "meta" -> {
                        if (!t.sniffer.attachMediaInfo(r.url, r.width, r.height, r.duration)) {
                            val kind = r.kind()
                            if (kind != MediaKind.NONE && t.sniffer.add(r.url, null, t.url, t.title, DetectionMethod.MEDIA_ELEMENT, now, inFrame = !isMainFrame, forceKind = kind)) {
                                if (kind.isManifest) inspect(t, r.url, kind) else t.sniffer.attachMediaInfo(r.url, r.width, r.height, r.duration)
                            }
                        }
                    }
                }
                bump()
            }
        }

        override fun onDownloadRequested(info: DownloadInfo) {
            if (!Urls.isHttp(info.url)) { say(R.string.download_scheme_unsupported); return }
            val kind = MediaClassifier.classify(info.url, info.mimeType).let { if (it == MediaKind.NONE || it == MediaKind.SEGMENT) MediaKind.FILE else it }
            val size = info.contentLength.takeIf { it > 0 }
            if (t.capture) { t.sniffer.add(info.url, info.mimeType, t.url, t.title, DetectionMethod.DOWNLOAD_LISTENER, System.currentTimeMillis(), size, forceKind = kind); bump() }
            if (t !== tab || !session.visible) return
            if (!settings.current.tappedLinksToEditor) { say(R.string.tapped_links_off); return }
            val protected = t.sniffer.snapshot().firstOrNull { it.url == info.url }?.protection ?: Protection.NONE
            offerDownload(DownloadCandidate(info.url, FileNames.guess(info.url, info.contentDisposition, info.mimeType), info.mimeType, size, t.url.takeIf { Urls.isHttp(it) } ?: info.pageUrl, info.userAgent ?: userAgentFor(t), protected))
        }

        override fun onNewWindow(url: String, isUserGesture: Boolean) {
            val p = settings.current
            when (PopupPolicy.decide(isUserGesture, p.popupBlocker, site(t.url)?.popups, p.newWindowAction)) {
                PopupDecision.BLOCK -> { settings.addBlocked(1); say(R.string.popup_blocked) }
                PopupDecision.ASK -> newWindow = NewWindowRequest(url, t.incognito)
                PopupDecision.NEW_TAB -> newTab(url, t.incognito, background = false)
                PopupDecision.BACKGROUND_TAB -> { newTab(url, t.incognito, background = true); say(R.string.opened_in_background) }
                PopupDecision.SAME_TAB -> load(url)
            }
        }

        override fun onHttpAuth(host: String, realm: String?, proceed: (String, String) -> Unit, cancel: () -> Unit) {
            val now = System.currentTimeMillis()
            val retry = host == lastAuthHost && now - lastAuthAt < 60_000
            lastAuthHost = host; lastAuthAt = now
            auth = AuthRequest(host, realm, retry, proceed, cancel)
        }

        override fun onMainFrameError(url: String?, code: Int, description: String) {
            t.loading = false
            val kind = if (code == android.webkit.WebViewClient.ERROR_HOST_LOOKUP ||
                description == "net::ERR_NAME_NOT_RESOLVED"
            ) ErrorKind.DNS else ErrorKind.NETWORK
            t.error = PageError(kind, url, description)
        }

        override fun onSslError(url: String?) {
            t.loading = false
            t.error = PageError(ErrorKind.SSL, url, str(R.string.error_ssl))
        }

        override fun onRendererGone(crashed: Boolean) {
            t.engineTab?.destroy(); t.engineTab = null
            t.pendingUrl = null
            t.loading = false
            t.error = PageError(ErrorKind.CRASH, t.url, str(if (crashed) R.string.error_renderer_crashed else R.string.error_renderer_killed))
        }

        override fun onShowFileChooser(intent: Intent, deliver: (Array<Uri>?) -> Unit): Boolean = session.pickFiles(intent, deliver)

        override fun onLongPress(hit: HitInfo) { longPress = hit }

        override fun onEnterFullscreen(view: View, exit: () -> Unit) {
            fullscreen = FullscreenState(view, exit)
            if (settings.current.landscapeVideo) activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            session.setFullscreen(true)
        }

        override fun onExitFullscreen() {
            fullscreen = null
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            session.setFullscreen(false)
        }

        override fun onExternalScheme(url: String): Boolean {
            if (url.startsWith("magnet:", true)) { openExternal(url); return true }
            openExternal(url)
            return true
        }

        override fun onFindResult(activeIndex: Int, count: Int) { findResult = (if (count == 0) 0 else activeIndex + 1) to count }
    }

    // ---------- manifest inspection (DRM detection, qualities) ----------

    private fun inspect(t: TabState, url: String, kind: MediaKind) {
        val referer = t.url
        val ua = userAgentFor(t)
        val consent = site(url)?.cookieConsent == "ALLOW"
        val cookie = if (consent) engine.cookiesFor(url, t.incognito) else null
        val proxy = proxySpec
        if (proxyFailed) { t.sniffer.markInspectFailed(url, null, "Proxy not applied"); t.snifferVersion++; return }
        scope.launch {
            val (r, info, child) = withContext(Dispatchers.IO) {
                val r = InspectFetcher.fetch(url, referer, ua, cookie, proxy)
                val info = r.text?.let { ManifestInspector.inspect(kind, it) }
                // HLS keys live in the media playlists: read the first variant too, so DRM is detected before offering.
                var child: Triple<String, com.powerfast.browser.logic.ManifestInfo?, com.powerfast.browser.net.InspectResult>? = null
                if (info != null && kind == MediaKind.HLS && info.isMaster) {
                    val first = info.variants.firstOrNull { !it.audioOnly }?.uri ?: info.variants.firstOrNull()?.uri
                    val childUrl = first?.let { com.powerfast.browser.logic.SnifferStore.resolve(r.finalUrl, it) }
                    if (childUrl != null && Urls.isHttp(childUrl)) {
                        val cr = InspectFetcher.fetch(childUrl, referer, ua, if (consent) engine.cookiesFor(childUrl, t.incognito) else null, proxy)
                        child = Triple(childUrl, cr.text?.let { ManifestInspector.inspectHls(it) }, cr)
                    }
                }
                Triple(r, info, child)
            }
            logInspect(t, url, r)
            if (info == null) {
                t.sniffer.markInspectFailed(url, r.status, r.error?.let { Redact.url(it) } ?: "Not a manifest")
            } else {
                t.sniffer.attachManifest(url, info)
                if (child != null) {
                    logInspect(t, child.first, child.third)
                    t.sniffer.add(child.first, null, t.url, t.title, DetectionMethod.MANIFEST, System.currentTimeMillis())
                    val ci = child.second
                    if (ci != null) t.sniffer.attachManifest(child.first, ci) else t.sniffer.markInspectFailed(child.first, child.third.status, child.third.error)
                }
            }
            t.snifferVersion++
        }
    }

    private fun logInspect(t: TabState, url: String, r: com.powerfast.browser.net.InspectResult) {
        t.net.add(NetEntry(System.currentTimeMillis(), "GET", Redact.url(url), Urls.host(url), false, MediaClassifier.classify(url, r.contentType), false, null, null,
            r.status, r.contentType?.take(80), r.contentLength, r.redirects, r.elapsedMillis, Redact.url(r.finalUrl), str(R.string.net_note_inspection)))
    }

    companion object {
        /** How long the browser waits for Settings.proxy from the main process before it blocks pages. */
        const val PROXY_READ_TIMEOUT_MS = 5_000L
    }
}
