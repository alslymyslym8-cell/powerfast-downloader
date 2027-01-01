package com.powerfast.browser.data

import android.content.Context
import android.content.SharedPreferences
import com.powerfast.browser.logic.NewWindowAction
import com.powerfast.browser.logic.SearchEngine
import com.powerfast.browser.logic.UserAgentMode
import com.powerfast.browser.logic.WebDarkMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Settings > Browser (FR-102, FR-109, FR-110) and ad-block switches (FR-108). Defaults follow the artboards. */
data class BrowserPrefs(
    val historyEnabled: Boolean = true,              // ADM-0348
    val landscapeVideo: Boolean = true,              // ADM-0352
    val newWindowAction: NewWindowAction = NewWindowAction.ASK, // ADM-0359
    val swapSideMenus: Boolean = false,              // ADM-0368
    val reverseTabOrder: Boolean = false,            // ADM-0369
    val contextMenuBottomBar: Boolean = false,       // ADM-0371
    val leftMenuOptionList: Boolean = true,          // ADM-0372
    val leftMenuBottomBar: Boolean = false,          // ADM-0373
    val bottomAddressBar: Boolean = false,           // B-0261
    val topMenuSendOpen: Boolean = true,             // B-0266
    val tabsOnlyLeftMenu: Boolean = false,           // B-0271
    val rememberTabs: Boolean = true,                // B-0177
    val userAgentMode: UserAgentMode = UserAgentMode.DEFAULT, // B-0207
    val customUserAgent: String = "",
    val webDarkMode: WebDarkMode = WebDarkMode.SYSTEM, // B-0252
    val javascript: Boolean = true,                  // B-0255
    val blockImages: Boolean = false,                // B-0255
    val searchEngine: SearchEngine = SearchEngine.GOOGLE, // B-0257
    val customSearchTemplate: String = "",
    val homePage: String = "about:blank",            // ADM-0377 (about:blank shows the start page)
    val captureMedia: Boolean = true,                // B-0205
    val tappedLinksToEditor: Boolean = true,         // B-0190
    val adblockEnabled: Boolean = true,              // B-0223
    val popupBlocker: Boolean = true,                // B-0221
    val adblockAutoUpdate: Boolean = true,           // B-0224
    val adblockIntervalDays: Int = 4,                // BrowserAdblock artboard: every 4 days
    val blockedTotal: Long = 0,
    val blockedSinceMillis: Long = 0,
    val recordCalls: Boolean = false,                // X25
    val keepVisits: Boolean = false,                 // R22
    val keepVisitsMb: Int = 500,
    val keepVisitsNever: String = "",
    val incognitoNoticeShown: Boolean = false,
    val firstRunNoticeShown: Boolean = false,
)

class BrowserSettings private constructor(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("pf_browser_settings", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(read())
    val flow: StateFlow<BrowserPrefs> = state.asStateFlow()
    val current: BrowserPrefs get() = state.value

    @Synchronized
    fun update(transform: (BrowserPrefs) -> BrowserPrefs) {
        val next = transform(state.value)
        write(next)
        state.value = next
    }

    @Synchronized
    fun addBlocked(n: Int) {
        if (n <= 0) return
        val s = state.value
        val next = s.copy(blockedTotal = s.blockedTotal + n, blockedSinceMillis = if (s.blockedSinceMillis == 0L) System.currentTimeMillis() else s.blockedSinceMillis)
        state.value = next
        prefs.edit().putLong("blockedTotal", next.blockedTotal).putLong("blockedSince", next.blockedSinceMillis).apply()
    }

    private fun read(): BrowserPrefs {
        val d = BrowserPrefs()
        val p = prefs
        return BrowserPrefs(
            historyEnabled = p.getBoolean("historyEnabled", d.historyEnabled),
            landscapeVideo = p.getBoolean("landscapeVideo", d.landscapeVideo),
            newWindowAction = NewWindowAction.byName(p.getString("newWindowAction", d.newWindowAction.name)),
            swapSideMenus = p.getBoolean("swapSideMenus", d.swapSideMenus),
            reverseTabOrder = p.getBoolean("reverseTabOrder", d.reverseTabOrder),
            contextMenuBottomBar = p.getBoolean("contextMenuBottomBar", d.contextMenuBottomBar),
            leftMenuOptionList = p.getBoolean("leftMenuOptionList", d.leftMenuOptionList),
            leftMenuBottomBar = p.getBoolean("leftMenuBottomBar", d.leftMenuBottomBar),
            bottomAddressBar = p.getBoolean("bottomAddressBar", d.bottomAddressBar),
            topMenuSendOpen = p.getBoolean("topMenuSendOpen", d.topMenuSendOpen),
            tabsOnlyLeftMenu = p.getBoolean("tabsOnlyLeftMenu", d.tabsOnlyLeftMenu),
            rememberTabs = p.getBoolean("rememberTabs", d.rememberTabs),
            userAgentMode = UserAgentMode.byName(p.getString("userAgentMode", d.userAgentMode.name)),
            customUserAgent = p.getString("customUserAgent", d.customUserAgent) ?: "",
            webDarkMode = WebDarkMode.byName(p.getString("webDarkMode", d.webDarkMode.name)),
            javascript = p.getBoolean("javascript", d.javascript),
            blockImages = p.getBoolean("blockImages", d.blockImages),
            searchEngine = SearchEngine.fromPreferences(
                p.getString("searchEngine", null),
                legacy = !p.getBoolean("googleDefaultApplied", false),
            ),
            customSearchTemplate = p.getString("customSearchTemplate", "") ?: "",
            homePage = p.getString("homePage", d.homePage) ?: d.homePage,
            recordCalls = p.getBoolean("recordCalls", false),
            keepVisits = p.getBoolean("keepVisits", false),
            keepVisitsMb = p.getInt("keepVisitsMb", 500),
            keepVisitsNever = p.getString("keepVisitsNever", "").orEmpty(),
            captureMedia = p.getBoolean("captureMedia", d.captureMedia),
            tappedLinksToEditor = p.getBoolean("tappedLinksToEditor", d.tappedLinksToEditor),
            adblockEnabled = p.getBoolean("adblockEnabled", d.adblockEnabled),
            popupBlocker = p.getBoolean("popupBlocker", d.popupBlocker),
            adblockAutoUpdate = p.getBoolean("adblockAutoUpdate", d.adblockAutoUpdate),
            adblockIntervalDays = p.getInt("adblockIntervalDays", d.adblockIntervalDays),
            blockedTotal = p.getLong("blockedTotal", 0),
            blockedSinceMillis = p.getLong("blockedSince", 0),
            incognitoNoticeShown = p.getBoolean("incognitoNoticeShown", false),
            firstRunNoticeShown = p.getBoolean("firstRunNoticeShown", false),
        )
    }

    private fun write(s: BrowserPrefs) {
        prefs.edit()
            .putBoolean("historyEnabled", s.historyEnabled)
            .putBoolean("landscapeVideo", s.landscapeVideo)
            .putString("newWindowAction", s.newWindowAction.name)
            .putBoolean("swapSideMenus", s.swapSideMenus)
            .putBoolean("reverseTabOrder", s.reverseTabOrder)
            .putBoolean("contextMenuBottomBar", s.contextMenuBottomBar)
            .putBoolean("leftMenuOptionList", s.leftMenuOptionList)
            .putBoolean("leftMenuBottomBar", s.leftMenuBottomBar)
            .putBoolean("bottomAddressBar", s.bottomAddressBar)
            .putBoolean("topMenuSendOpen", s.topMenuSendOpen)
            .putBoolean("tabsOnlyLeftMenu", s.tabsOnlyLeftMenu)
            .putBoolean("rememberTabs", s.rememberTabs)
            .putString("userAgentMode", s.userAgentMode.name)
            .putString("customUserAgent", s.customUserAgent)
            .putString("webDarkMode", s.webDarkMode.name)
            .putBoolean("javascript", s.javascript)
            .putBoolean("blockImages", s.blockImages)
            .putString("searchEngine", s.searchEngine.id)
            .putBoolean("googleDefaultApplied", true)
            .putString("customSearchTemplate", s.customSearchTemplate)
            .putString("homePage", s.homePage)
            .putBoolean("recordCalls", s.recordCalls)
            .putBoolean("keepVisits", s.keepVisits)
            .putInt("keepVisitsMb", s.keepVisitsMb)
            .putString("keepVisitsNever", s.keepVisitsNever)
            .putBoolean("captureMedia", s.captureMedia)
            .putBoolean("tappedLinksToEditor", s.tappedLinksToEditor)
            .putBoolean("adblockEnabled", s.adblockEnabled)
            .putBoolean("popupBlocker", s.popupBlocker)
            .putBoolean("adblockAutoUpdate", s.adblockAutoUpdate)
            .putInt("adblockIntervalDays", s.adblockIntervalDays)
            .putLong("blockedTotal", s.blockedTotal)
            .putLong("blockedSince", s.blockedSinceMillis)
            .putBoolean("incognitoNoticeShown", s.incognitoNoticeShown)
            .putBoolean("firstRunNoticeShown", s.firstRunNoticeShown)
            .apply()
    }

    companion object {
        @Volatile private var instance: BrowserSettings? = null
        fun get(context: Context): BrowserSettings = instance ?: synchronized(this) { instance ?: BrowserSettings(context).also { instance = it } }
    }
}
