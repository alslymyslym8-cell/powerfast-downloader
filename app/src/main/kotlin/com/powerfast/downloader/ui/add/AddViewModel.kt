package com.powerfast.downloader.ui.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.integration.StreamHandoff
import com.powerfast.downloader.integration.StreamRouting
import com.powerfast.downloads.r1ac.SiteProfile
import com.powerfast.downloads.r1ac.SiteProfiles
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadsApi
import com.powerfast.model.NetworkRule
import com.powerfast.model.ProbeResult
import com.powerfast.model.Settings
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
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

    /** r1b (A-0293): an http(s) link to a .torrent file; fetched, then opened in the torrent add dialog. */
    data class TorrentLink(val url: String, val headers: Map<String, String>) : AddRoute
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
    /** Save into the private folder instead of public storage. Off again each time the sheet opens. */
    var privateFolder by mutableStateOf(false)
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

    /** Torrent add dialog and stream quality picker opened over any screen (memory only, survive rotation). */
    var torrentAdd by mutableStateOf<com.powerfast.torrent.TorrentSource?>(null)
    var streamPick by mutableStateOf<com.powerfast.downloader.ui.streams.StreamPick?>(null)

    private var probeJob: Job? = null
    private var profiles = emptyList<SiteProfile>()
    private var autoNamed = false

    /** Called each time the sheet opens. [prefill] comes from a share/VIEW intent or the clipboard. */
    fun open(prefill: String?, shared: Boolean, settings: Settings, sites: List<SiteProfile> = emptyList()) {
        profiles = sites
        autoNamed = false
        probeJob?.cancel()
        url = ""
        name = ""
        probe = ProbeUi.Idle
        fromShare = shared
        networkRule = settings.networkRule
        startPaused = false
        privateFolder = false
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

    val canSubmit: Boolean get() = urlValid && checksumValid && extraHeadersValid && !busy && probe !is ProbeUi.Loading &&
        // Only DRM / protected / authorization-required resources are refused; everything else stays downloadable.
        !com.powerfast.downloader.ui.discovery.IdentificationLogic.blocks((probe as? ProbeUi.Done)?.result?.identification)

    fun onUrlChange(value: String) {
        if (value.trim() != url.trim()) {
            if (autoNamed) name = ""
            autoNamed = false
            probe = ProbeUi.Idle
        }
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
            if (com.powerfast.torrent.logic.TorrentLinkRules.looksLikeTorrentLink(url, null)) {
                route = AddRoute.TorrentLink(url.trim(), headers())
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
        currentCoroutineContext().ensureActive()
        val outcome = result.fold(
            onSuccess = { r -> r.error?.let { ProbeUi.Failed(it) } ?: ProbeUi.Done(r) },
            onFailure = { e -> ProbeUi.Failed(e.message ?: e.javaClass.simpleName) },
        )
        // bug-streams 0.3.0: decide HLS / DASH before the result is shown as a plain file. Content-Type (any case,
        // with parameters), discovery's verdict, the final URL after redirects — and, when the type says nothing
        // (text/plain, octet-stream, none) or the probe failed, the first bytes (#EXTM3U, <MPD).
        val r = (outcome as? ProbeUi.Done)?.result
        // Integration R1: bug-discovery's identification is one input of the same StreamRouting decision.
        var kind = r?.let {
            val identified = it.identification?.let { id -> StreamRouting.kindOfIdentification(id.formatId, id.streamManifest) }
            StreamRouting.kindAfterProbe(link, it.finalUrl, it.mimeType, it.detectedType, identified = identified)
        }
        val small = r?.totalBytes?.let { it <= SNIFF_MAX_SIZE } ?: true
        if (kind == null && small && (r == null || StreamRouting.isGenericMime(r.mimeType))) {
            kind = runCatching { AppGraph.streams.sniff(link, headers()) }.getOrNull()
        }
        currentCoroutineContext().ensureActive()
        if (kind != null) {
            streamKind = kind
            route = AddRoute.Stream(link, headers(), name.trim().ifBlank { null })
            probe = ProbeUi.Idle
            return
        }
        probe = outcome
        val done = outcome as? ProbeUi.Done
        if (done != null && (com.powerfast.torrent.logic.TorrentLinkRules.looksLikeTorrentLink(done.result.finalUrl, done.result.mimeType) ||
                isTorrentContent(done.result.identification))) {
            // Content-Type application/x-bittorrent, a redirect that ends in .torrent, or (integration R1, bug-discovery
            // open point) the bytes identify a BitTorrent metainfo file: the torrent sheet, not a plain file download.
            route = AddRoute.TorrentLink(link, headers())
            return
        }
        if (done != null && (name.isBlank() || autoNamed)) {
            name = SiteProfiles.suggestName(profiles, link, done.result.fileName)
            autoNamed = true
        }
    }

    /** The discovery engine identified a BitTorrent metainfo file (registry format id "torrent"). */
    private fun isTorrentContent(id: com.powerfast.model.Identification?): Boolean =
        id != null && id.blockedReason == null && id.formatId.equals("torrent", ignoreCase = true)

    /** Set when the last probe routed the link to the streams engine (tests and the e2e-media team read it). */
    var streamKind by mutableStateOf<StreamRouting.Kind?>(null)
        private set

    fun onNameChange(value: String) {
        autoNamed = false
        name = value
    }

    fun keepOriginalName() {
        (probe as? ProbeUi.Done)?.let { onNameChange(it.result.fileName) }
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
    fun submit(
        existing: List<DownloadItem>,
        force: Boolean = false,
        onAdded: (String) -> Unit,
        onError: (String) -> Unit,
        policy: com.powerfast.model.ConflictPolicy = com.powerfast.model.ConflictPolicy.ASK,
    ) {
        if (!canSubmit) return
        val cleanUrl = url.trim()
        val finalName = name.trim()
        val probed = (probe as? ProbeUi.Done)?.result
        if (StreamHandoff.isManifest(cleanUrl, probed?.mimeType, finalName) || StreamRouting.kindOfDetectedType(probed?.detectedType) != null ||
            probed?.identification?.let { StreamRouting.kindOfIdentification(it.formatId, it.streamManifest) } != null) {
            route = AddRoute.Stream(cleanUrl, headers(), finalName.ifBlank { null })
            return
        }
        if (isTorrentContent(probed?.identification)) {
            // Integration R1: a .torrent reached over HTTP goes to the torrent add dialog (AddRoute.TorrentLink).
            route = AddRoute.TorrentLink(cleanUrl, headers())
            return
        }
        // A private download is never compared with the public list.
        if (!force && !privateFolder) {
            // Audit UI-3: with a duplicate policy other than "Ask" the engine decides for a repeated link (Settings);
            // the dialog is only shown for "Ask" (and for a repeated file name, which the engine does not check here).
            val byUrl = if (policy == com.powerfast.model.ConflictPolicy.ASK) existing.firstOrNull { it.url == cleanUrl } else null
            val dup = byUrl ?: existing.firstOrNull { finalName.isNotEmpty() && it.url != cleanUrl && it.fileName.equals(finalName, ignoreCase = true) }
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
            // Audit UI-3: the user already chose in the duplicate dialog ("new name" / "add anyway"); without this the
            // engine applied the setting again (OVERWRITE deleted the old file, SKIP refused the add).
            onDuplicate = if (force || privateFolder) com.powerfast.model.ConflictPolicy.ASK else null,
            privateFolder = privateFolder,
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
        onNameChange(candidate)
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
