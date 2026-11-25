package com.powerfast.downloader.ui.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.integration.StreamHandoff
import com.powerfast.downloader.integration.StreamRouting
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadsApi
import com.powerfast.model.NetworkRule
import com.powerfast.model.ProbeResult
import com.powerfast.model.Settings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface ProbeUi {
    data object Idle : ProbeUi
    data object Loading : ProbeUi
    data class Done(val result: ProbeResult) : ProbeUi
    data class Failed(val message: String) : ProbeUi
}

/** The add sheet hands the link to another engine (R1b): a magnet link, or an HLS/DASH manifest. */
sealed interface AddRoute {
    data class Magnet(val uri: String) : AddRoute
    data class Stream(val url: String, val headers: Map<String, String>, val fileName: String?) : AddRoute
}

/** Hash algorithms offered in the add sheet; [hexLength] validates the pasted value. */
enum class ChecksumAlgo(val label: String, val prefix: String, val hexLength: Int) {
    SHA256("SHA-256", "sha256", 64),
    SHA512("SHA-512", "sha512", 128),
    SHA1("SHA-1", "sha1", 40),
    MD5("MD5", "md5", 32),
}

/** State of the add sheet (AddSheet.dc.html + AddExpert.dc.html). Lives in activity scope. */
class AddViewModel : ViewModel() {
    private val api: DownloadsApi = AppGraph.api

    var url by mutableStateOf("")
        private set
    var fromShare by mutableStateOf(false)
        private set
    var name by mutableStateOf("")
        private set
    var probe by mutableStateOf<ProbeUi>(ProbeUi.Idle)
        private set
    var networkRule by mutableStateOf(NetworkRule.ANY)
    var startPaused by mutableStateOf(false)
    var connections by mutableStateOf(8)
    var speedLimitKb by mutableStateOf("")
    var referer by mutableStateOf("")
    var cookie by mutableStateOf("")
    var userAgent by mutableStateOf("")
    var checksumAlgo by mutableStateOf(ChecksumAlgo.SHA256)
    var checksumValue by mutableStateOf("")
    var scheduledAtMillis by mutableStateOf<Long?>(null)
    var advancedOpen by mutableStateOf(false)
    /** C-0105: free request headers, one "Name: value" per line. */
    var extraHeaders by mutableStateOf("")
    /** C-0133: keep the connections and network rule of this add as the defaults. */
    var rememberSettings by mutableStateOf(false)
    val extraHeadersValid: Boolean get() = com.powerfast.downloader.ui.inc3.ListLogic.parseHeaderLines(extraHeaders).second.isEmpty()
    var duplicate by mutableStateOf<DownloadItem?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    /** Set when the link belongs to the torrent or streams engine; AppRoot opens their sheet. */
    var route by mutableStateOf<AddRoute?>(null)
        private set

    fun consumeRoute() { route = null }

    private var probeJob: Job? = null

    /** Called each time the sheet opens. [prefill] comes from a share/VIEW intent or the clipboard. */
    fun open(prefill: String?, shared: Boolean, settings: Settings) {
        probeJob?.cancel()
        url = ""
        name = ""
        probe = ProbeUi.Idle
        fromShare = shared
        networkRule = settings.networkRule
        startPaused = false
        connections = settings.defaultConnections
        speedLimitKb = ""
        referer = ""
        cookie = ""
        userAgent = ""
        checksumAlgo = ChecksumAlgo.SHA256
        checksumValue = ""
        scheduledAtMillis = null
        advancedOpen = false
        extraHeaders = ""
        rememberSettings = false
        duplicate = null
        busy = false
        route = null
        streamKind = null
        if (prefill != null) onUrlChange(prefill)
    }

    val urlValid: Boolean get() = isHttpUrl(url)

    val checksumValid: Boolean
        get() {
            val v = checksumValue.trim()
            return v.isEmpty() || (v.length == checksumAlgo.hexLength && v.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' })
        }

    val canSubmit: Boolean get() = urlValid && checksumValid && extraHeadersValid && !busy && probe !is ProbeUi.Loading

    fun onUrlChange(value: String) {
        url = value
        probeJob?.cancel()
        if (com.powerfast.downloader.ui.torrent.isMagnet(value)) {
            route = AddRoute.Magnet(value.trim())
            return
        }
        if (!isHttpUrl(value)) {
            probe = ProbeUi.Idle
            return
        }
        // C-0110: connect as soon as a link is there, after a short pause in typing.
        probeJob = viewModelScope.launch {
            delay(500)
            // .m3u8 / .mpd (also with a query string, format=m3u8, manifest(format=…)): no plain probe,
            // the quality picker reads the manifest (FR-143).
            if (StreamHandoff.isManifest(url.trim(), null)) {
                streamKind = StreamRouting.kindOfUrl(url.trim())
                route = AddRoute.Stream(url.trim(), headers(), name.trim().ifBlank { null })
                return@launch
            }
            runProbe()
        }
    }

    fun reprobe() {
        probeJob?.cancel()
        probeJob = viewModelScope.launch { runProbe() }
    }

    private suspend fun runProbe() {
        probe = ProbeUi.Loading
        val link = url.trim()
        val result = runCatching { api.probe(link, headers()) }
        val outcome = result.fold(
            onSuccess = { r -> r.error?.let { ProbeUi.Failed(it) } ?: ProbeUi.Done(r) },
            onFailure = { e -> ProbeUi.Failed(e.message ?: e.javaClass.simpleName) },
        )
        // bug-streams 0.3.0: decide HLS / DASH before the result is shown as a plain file. Content-Type (any case,
        // with parameters), discovery's verdict, the final URL after redirects — and, when the type says nothing
        // (text/plain, octet-stream, none) or the probe failed, the first bytes (#EXTM3U, <MPD).
        val r = (outcome as? ProbeUi.Done)?.result
        var kind = r?.let { StreamRouting.kindAfterProbe(link, it.finalUrl, it.mimeType, it.detectedType) }
        val small = r?.totalBytes?.let { it <= SNIFF_MAX_SIZE } ?: true
        if (kind == null && small && (r == null || StreamRouting.isGenericMime(r.mimeType))) {
            kind = runCatching { AppGraph.streams.sniff(link, headers()) }.getOrNull()
        }
        if (kind != null) {
            streamKind = kind
            route = AddRoute.Stream(link, headers(), name.trim().ifBlank { null })
            probe = ProbeUi.Idle
            return
        }
        probe = outcome
        val done = outcome as? ProbeUi.Done
        if (done != null && name.isBlank()) name = done.result.fileName
    }

    /** Set when the last probe routed the link to the streams engine (tests and the e2e-media team read it). */
    var streamKind by mutableStateOf<StreamRouting.Kind?>(null)
        private set

    fun onNameChange(value: String) { name = value }

    fun keepOriginalName() {
        (probe as? ProbeUi.Done)?.let { name = it.result.fileName }
    }

    fun headers(): Map<String, String> = buildMap {
        putAll(com.powerfast.downloader.ui.inc3.ListLogic.parseHeaderLines(extraHeaders).first)
        if (referer.isNotBlank()) put("Referer", referer.trim())
        if (cookie.isNotBlank()) put("Cookie", cookie.trim())
        if (userAgent.isNotBlank()) put("User-Agent", userAgent.trim())
    }

    /**
     * Adds the download. If the same link or file name is already in [existing], the duplicate dialog
     * is shown instead (B-0087) unless [force] is set. [onAdded] gets the final file name.
     */
    fun submit(existing: List<DownloadItem>, force: Boolean = false, onAdded: (String) -> Unit, onError: (String) -> Unit) {
        if (!canSubmit) return
        val cleanUrl = url.trim()
        val finalName = name.trim()
        val probed = (probe as? ProbeUi.Done)?.result
        if (StreamHandoff.isManifest(cleanUrl, probed?.mimeType, finalName) || StreamRouting.kindOfDetectedType(probed?.detectedType) != null) {
            route = AddRoute.Stream(cleanUrl, headers(), finalName.ifBlank { null })
            return
        }
        if (!force) {
            val dup = existing.firstOrNull { it.url == cleanUrl } ?: existing.firstOrNull { finalName.isNotEmpty() && it.fileName.equals(finalName, ignoreCase = true) }
            if (dup != null) {
                duplicate = dup
                return
            }
        }
        busy = true
        val request = AddRequest(
            url = cleanUrl,
            fileName = finalName.ifBlank { null },
            headers = headers(),
            connections = connections,
            networkRule = networkRule,
            startPaused = startPaused,
            scheduledAtMillis = scheduledAtMillis,
            checksum = checksumValue.trim().takeIf { it.isNotEmpty() }?.let { "${checksumAlgo.prefix}:${it.lowercase()}" },
            speedLimitBytesPerSecond = speedLimitKb.trim().toLongOrNull()?.takeIf { it > 0 }?.times(1024),
        )
        viewModelScope.launch {
            runCatching { api.add(request) }
                .onSuccess {
                    if (rememberSettings) {
                        val c = connections
                        val rule = networkRule
                        runCatching { api.updateSettings { it.copy(defaultConnections = c, networkRule = rule) } }
                    }
                    onAdded(request.fileName ?: cleanUrl)
                }
                .onFailure { onError(it.message ?: it.javaClass.simpleName) }
            busy = false
        }
    }

    fun dismissDuplicate() { duplicate = null }

    /** "Download again with a new name": name (1).ext, name (2).ext … */
    fun useUniqueName(existing: List<DownloadItem>) {
        val taken = existing.map { it.fileName.lowercase() }.toSet()
        val base = name.trim().ifBlank { (probe as? ProbeUi.Done)?.result?.fileName ?: "download" }
        val dot = base.lastIndexOf('.')
        val stem = if (dot > 0) base.substring(0, dot) else base
        val ext = if (dot > 0) base.substring(dot) else ""
        var n = 1
        var candidate = "$stem ($n)$ext"
        while (candidate.lowercase() in taken) {
            n++
            candidate = "$stem ($n)$ext"
        }
        name = candidate
        duplicate = null
    }

    /** "Replace the file": remove the old entry and its file, then add. */
    fun replace(existing: DownloadItem, all: List<DownloadItem>, onAdded: (String) -> Unit, onError: (String) -> Unit) {
        duplicate = null
        viewModelScope.launch {
            runCatching { api.delete(existing.id, deleteFile = true) }
            submit(all.filterNot { it.id == existing.id }, force = true, onAdded = onAdded, onError = onError)
        }
    }

    fun addAnyway(all: List<DownloadItem>, onAdded: (String) -> Unit, onError: (String) -> Unit) {
        duplicate = null
        submit(all, force = true, onAdded = onAdded, onError = onError)
    }

    companion object {
        /** Playlists and MPDs are small; a larger body of a generic type is not read again just to look at it. */
        const val SNIFF_MAX_SIZE = 16L shl 20

        fun isHttpUrl(text: String): Boolean {
            val t = text.trim()
            if (t.contains(' ')) return false
            val lower = t.lowercase()
            val rest = when {
                lower.startsWith("https://") -> t.substring(8)
                lower.startsWith("http://") -> t.substring(7)
                else -> return false
            }
            return rest.isNotEmpty() && rest[0] != '/'
        }
    }
}
