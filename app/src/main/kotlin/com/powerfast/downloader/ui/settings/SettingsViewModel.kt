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
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import android.content.Context
import android.net.Uri
import com.powerfast.model.ImportResult

class SettingsViewModel : ViewModel() {
    private val api: DownloadsApi = AppGraph.api

    val settings: StateFlow<Settings> = api.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    fun update(transform: (Settings) -> Settings) {
        viewModelScope.launch { runCatching { api.updateSettings(transform) } }
    }

    suspend fun saveHostRule(rule: com.powerfast.model.HostRule, user: String?, pass: String?, clear: Boolean) =
        api.saveHostRule(rule, user, pass, clear)

    enum class ExportKind { QUEUE_JSON, LINKS, DIAGNOSTICS }

    /** AR-08: imports a text/CSV list or a PowerFast export picked with the system file picker. */
    fun importLinks(context: Context, uri: Uri, onDone: (ImportResult) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("cannot read the file")
                }
                require(bytes.size <= MAX_IMPORT_BYTES) { "file is larger than 8 MB" }
                api.importLinks(bytes)
            }.onSuccess(onDone).onFailure { onError(it.message ?: it.javaClass.simpleName) }
        }
    }

    /** AR-08 export (queue + settings, no secrets), links list, or AR-09 diagnostic report, written to [uri]. */
    fun export(context: Context, uri: Uri, kind: ExportKind, onDone: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val text = when (kind) {
                    ExportKind.QUEUE_JSON -> api.exportJson()
                    ExportKind.LINKS -> api.exportLinks()
                    ExportKind.DIAGNOSTICS -> api.diagnosticReport()
                }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) } ?: error("cannot write the file")
                }
            }.onSuccess { onDone() }.onFailure { onError(it.message ?: it.javaClass.simpleName) }
        }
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
        const val MAX_IMPORT_BYTES = 8 shl 20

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
