package com.powerfast.downloader.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerfast.downloader.AppGraph
import com.powerfast.model.DownloadsApi
import com.powerfast.model.Settings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {
    private val api: DownloadsApi = AppGraph.api

    val settings: StateFlow<Settings> = api.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    fun update(transform: (Settings) -> Settings) {
        viewModelScope.launch { runCatching { api.updateSettings(transform) } }
    }

    /**
     * Language: stored in Settings and applied as the per-app locale (Android 13+ system setting,
     * AppCompat storage below 13). The activity is recreated by AppCompat.
     */
    fun setLanguage(code: String) {
        update { it.copy(language = code) }
        val locales = if (code == "system") LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(code)
        AppCompatDelegate.setApplicationLocales(locales)
    }

    companion object {
        /** What the system actually uses for this app; wins over the stored value (the user may change it in system settings). */
        fun currentLanguage(): String {
            val list = AppCompatDelegate.getApplicationLocales()
            if (list.isEmpty) return "system"
            return when (list[0]?.language) {
                "ar" -> "ar"
                "en" -> "en"
                else -> "system"
            }
        }

        private val proxyRegex = Regex("""^(socks5|http)://[^\s:/@]+:\d{1,5}$""", RegexOption.IGNORE_CASE)
        fun proxyValid(value: String) = value.isBlank() || proxyRegex.matches(value.trim())
    }
}
