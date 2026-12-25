package com.powerfast.browser.logic

import java.net.URI

/** Bounded, untrusted metadata declared by the HTML page for a linked document. */
data class DocumentInfo(val title: String?, val author: String?, val pages: Int?)

/** How an item was found (D-105 §6.5 "Detection method"). */
enum class DetectionMethod { NETWORK_REQUEST, MEDIA_ELEMENT, FETCH_XHR, DOWNLOAD_LISTENER, MANIFEST, BYTE_RANGE, SOURCE_BUFFER, DOCUMENT_ELEMENT }

/** Role of an item inside its group (D-105 §6.3 correlation). */
enum class MediaRole { MAIN, VARIANT, AUDIO_TRACK, SUBTITLE_TRACK, PREVIEW }

/** Result of fetching a manifest for inspection. */
enum class InspectState { NOT_NEEDED, PENDING, DONE, FAILED }

data class CapturedItem(
    val url: String,
    val kind: MediaKind,
    val mimeType: String?,
    val sizeBytes: Long?,
    val pageUrl: String,
    val pageTitle: String,
    val methods: Set<DetectionMethod>,
    val firstSeenMillis: Long,
    val inFrame: Boolean = false,
    val protection: Protection = Protection.NONE,
    val drmSystems: Set<String> = emptySet(),
    val emeOnPage: Boolean = false,
    val manifest: ManifestInfo? = null,
    val inspect: InspectState = InspectState.NOT_NEEDED,
    val inspectHttpStatus: Int? = null,
    val inspectError: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val durationSeconds: Double? = null,
    val role: MediaRole = MediaRole.MAIN,
    val parentUrl: String? = null,
    val segmentCount: Int = 0,
    val rangeRequests: Int = 0,
    val sourceBufferCodecs: Set<String> = emptySet(),
    val document: DocumentInfo? = null,
) {
    /** D-105 §7.5 class. */
    val drmClass: DrmClass get() = when {
        protection == Protection.DRM && emeOnPage -> DrmClass.REQUIRES_LICENSE
        protection == Protection.DRM -> DrmClass.DRM_PROTECTED
        protection == Protection.ENCRYPTED -> DrmClass.ENCRYPTED_AUTHORIZED_KEY
        protection == Protection.UNKNOWN -> DrmClass.UNSUPPORTED_ENCRYPTION
        inspect == InspectState.FAILED && (inspectHttpStatus == 401 || inspectHttpStatus == 403) -> DrmClass.AUTH_REQUIRED
        inspect == InspectState.PENDING || inspect == InspectState.FAILED -> DrmClass.UNKNOWN
        else -> DrmClass.UNENCRYPTED
    }

    /** Offered for download only when unprotected and (for manifests) inspected. No circumvention of any kind. */
    val downloadable: Boolean get() = protection.downloadable && drmClass.offerable

    val isLive: Boolean get() = manifest?.isLive == true
    val qualityLabel: String? get() = manifest?.bestHeight?.let { "${it}p" } ?: height?.takeIf { it > 0 }?.let { "${it}p" }
    val documentName: String? get() = if (kind == MediaKind.DOCUMENT) FileNames.documentName(url, mimeType, document?.title) else null
    val displaySize: Long? get() = sizeBytes ?: manifest?.estimatedBytes
    val protocol: String get() = (if (url.startsWith("https", true)) "HTTPS" else "HTTP") + when (kind) { MediaKind.HLS -> " · HLS"; MediaKind.DASH -> " · DASH"; else -> "" }
    val container: String? get() = Containers.of(url, mimeType, kind)
    val codecs: List<String> get() = (manifest?.codecs.orEmpty() + sourceBufferCodecs).distinct()
    val audioOnly: Boolean get() = kind == MediaKind.AUDIO || (manifest != null && manifest.variants.isNotEmpty() && manifest.variants.all { it.audioOnly })

    /** D-105 §6.5 "Unsupported features" — plain codes the UI turns into text. */
    val unsupported: List<String> get() = buildList {
        if (isLive) add("LIVE")
        if (protection == Protection.DRM) add("DRM")
        if (protection == Protection.ENCRYPTED) add("ENCRYPTED")
        if (protection == Protection.UNKNOWN) add("UNKNOWN_ENCRYPTION:" + (manifest?.unknownMethod ?: "?"))
        if (kind == MediaKind.DASH && manifest != null && manifest.variants.any { it.audioOnly } && manifest.variants.any { !it.audioOnly }) add("SEPARATE_AUDIO")
    }
}

/** Filters of the media panel (D-105 §6.5). */
enum class MediaFilter { ALL_MEDIA, VIDEO, AUDIO, SUBTITLES, IMAGES, MANIFESTS, DOCUMENTS, OTHER;
    fun accepts(i: CapturedItem): Boolean = when (this) {
        ALL_MEDIA -> i.kind.isMedia && i.role != MediaRole.PREVIEW
        VIDEO -> (i.kind == MediaKind.VIDEO || (i.kind.isManifest && !i.audioOnly))
        AUDIO -> i.audioOnly || i.role == MediaRole.AUDIO_TRACK
        SUBTITLES -> i.kind == MediaKind.SUBTITLE || i.role == MediaRole.SUBTITLE_TRACK
        IMAGES -> i.kind == MediaKind.IMAGE
        MANIFESTS -> i.kind.isManifest
        DOCUMENTS -> i.kind == MediaKind.DOCUMENT
        OTHER -> i.kind == MediaKind.FILE || i.role == MediaRole.PREVIEW
    }
}

/**
 * Per-tab list of media found on the current page (FR-107: B-0197 sniffer, B-0198 badge and list; D-105 §6).
 * Pure Kotlin; the WebView layer feeds it. Rules:
 * - only http(s) resources are listed; blob:/data: never (blob/MSE use is recorded as a page diagnostic);
 * - segments are attributed to the manifest whose directory they live in and counted, never listed;
 * - byte-range requests of one progressive file collapse into one item;
 * - variant playlists, audio and subtitle renditions referenced by a master become children of the master;
 * - thumbnails, previews, sprites and posters are marked PREVIEW and kept out of the badge;
 * - once the page shows EME use every media item of that page is DRM / requires licence and is not offered
 *   (NFR-LEG-01), including items found later; a new main-frame navigation clears the list.
 */
class SnifferStore(private val maxItems: Int = 300, private val maxImages: Int = 100) {
    private val items = LinkedHashMap<String, CapturedItem>()
    private val childOf = HashMap<String, Pair<String, MediaRole>>()
    var orphanSegments: Int = 0
        private set
    var pageUsesEme: Boolean = false
        private set
    var emeSystems: Set<String> = emptySet()
        private set
    var mseSeen: Boolean = false
        private set
    var blobMediaSeen: Boolean = false
        private set
    var viewer: ViewerSummary? = null
        private set
    private var viewerAtMillis = 0L

    @Synchronized fun updateViewer(summary: ViewerSummary?, now: Long) {
        viewer = summary
        viewerAtMillis = now
    }

    private val pageCodecs = LinkedHashSet<String>()

    @Synchronized fun snapshot(): List<CapturedItem> = items.values.toList()
    @Synchronized fun topLevel(): List<CapturedItem> = items.values.filter { it.parentUrl == null }
    @Synchronized fun children(url: String): List<CapturedItem> = items.values.filter { it.parentUrl == url }
    @Synchronized fun offerableCount(): Int = items.values.count { it.parentUrl == null && it.kind.isMedia && it.role != MediaRole.PREVIEW && it.downloadable }
    /** Badge count (B-0198): media groups found, protected ones included (they are shown, not offered). */
    @Synchronized fun badgeCount(): Int = items.values.count { it.parentUrl == null && it.kind.isMedia && it.role != MediaRole.PREVIEW }
    @Synchronized fun documentCount(): Int = items.values.count { it.kind == MediaKind.DOCUMENT }
    @Synchronized fun size(): Int = items.size
    @Synchronized fun segmentTotal(): Int = orphanSegments + items.values.sumOf { it.segmentCount }
    @Synchronized fun codecsSeen(): Set<String> = pageCodecs.toSet()

    /** When EME was last seen (millis); kept by [resetForNavigation] if it belongs to the new page. */
    private var emeAtMillis: Long = 0

    @Synchronized
    fun clear() {
        viewer = null
        items.clear(); childOf.clear(); orphanSegments = 0; pageUsesEme = false; emeSystems = emptySet(); emeAtMillis = 0; mseSeen = false; blobMediaSeen = false; pageCodecs.clear()
    }

    /**
     * A new main-frame page started (BUG-BROWSER-0.3.0 #3). WebView reports `onPageStarted` on the main thread
     * after the new document already began loading, so its first media requests and script reports can arrive
     * before it. Clearing everything there dropped them. Instead, everything first seen at or after
     * [navigationStartMillis] (the moment the main-frame request was observed) is kept, and older entries go.
     * EME seen on the new page is kept as well, so its media stays refused (NFR-LEG-01).
     */
    @Synchronized
    fun resetForNavigation(navigationStartMillis: Long) {
        val keep = items.filterValues { it.firstSeenMillis >= navigationStartMillis }
        val emeKept = pageUsesEme && emeAtMillis >= navigationStartMillis
        val systems = emeSystems
        val recentViewer = viewer.takeIf { viewerAtMillis >= navigationStartMillis }
        clear()
        viewer = recentViewer
        items.putAll(keep)
        for (v in keep.values) if (v.parentUrl != null) childOf[v.url] = v.parentUrl to v.role
        if (emeKept) { pageUsesEme = true; emeSystems = systems; emeAtMillis = navigationStartMillis }
    }

    /** Collapses byte-range variants of one file ("…?range=0-1000", "…&bytes=…") into one key. */
    fun keyOf(url: String): String {
        val q = url.indexOf('?')
        if (q < 0) return url.substringBefore('#')
        val base = url.substring(0, q)
        val params = url.substring(q + 1).substringBefore('#').split('&').filter { p ->
            val n = p.substringBefore('=').lowercase()
            n != "range" && n != "bytes" && n != "rn" && n != "rbuf"
        }
        return if (params.isEmpty()) base else base + "?" + params.joinToString("&")
    }

    private fun isRangeUrl(url: String) = Regex("[?&](range|bytes)=\\d+-\\d*", RegexOption.IGNORE_CASE).containsMatchIn(url)

    private val PREVIEW = Regex("(thumb|thumbnail|preview|poster|sprite|storyboard|teaser|trailer-preview)", RegexOption.IGNORE_CASE)

    /** Returns true when the visible list changed. */
    @Synchronized
    fun add(
        url: String,
        mimeType: String?,
        pageUrl: String,
        pageTitle: String,
        method: DetectionMethod,
        nowMillis: Long,
        sizeBytes: Long? = null,
        inFrame: Boolean = false,
        hasRangeHeader: Boolean = false,
        forceKind: MediaKind? = null,
        document: DocumentInfo? = null,
    ): Boolean {
        val kind = forceKind ?: MediaClassifier.classify(url, mimeType)
        if (kind == MediaKind.SEGMENT) { attributeSegment(url); return false }
        if (!kind.isListed) return false
        val ranged = hasRangeHeader || isRangeUrl(url)
        val key = if (kind == MediaKind.VIDEO || kind == MediaKind.AUDIO) keyOf(url) else url.substringBefore('#')
        val m = if (ranged) setOf(method, DetectionMethod.BYTE_RANGE) else setOf(method)
        val existing = items[key]
        if (existing != null) {
            val merged = existing.copy(
                mimeType = existing.mimeType?.takeIf { it.isNotBlank() } ?: mimeType,
                document = if (existing.kind == MediaKind.DOCUMENT && document != null) {
                    DocumentInfo(
                        existing.document?.title ?: document.title,
                        existing.document?.author ?: document.author,
                        existing.document?.pages ?: document.pages,
                    )
                } else existing.document,
                sizeBytes = existing.sizeBytes ?: sizeBytes,
                methods = existing.methods + m,
                rangeRequests = existing.rangeRequests + if (ranged) 1 else 0,
            )
            if (merged == existing) return false
            items[key] = merged
            return merged.document != existing.document || merged.methods != existing.methods || merged.sizeBytes != existing.sizeBytes || merged.mimeType != existing.mimeType
        }
        if (kind == MediaKind.IMAGE && items.values.count { it.kind == MediaKind.IMAGE } >= maxImages) return false
        if (items.size >= maxItems) items.remove(items.keys.first())
        val link = childOf[key]
        val role = link?.second ?: if (PREVIEW.containsMatchIn(url.substringBefore('?'))) MediaRole.PREVIEW else if (kind == MediaKind.SUBTITLE) MediaRole.SUBTITLE_TRACK else MediaRole.MAIN
        items[key] = CapturedItem(
            url = key, kind = kind, mimeType = mimeType, sizeBytes = sizeBytes, pageUrl = pageUrl, pageTitle = pageTitle,
            document = document.takeIf { kind == MediaKind.DOCUMENT },
            methods = m, firstSeenMillis = nowMillis, inFrame = inFrame,
            protection = if (pageUsesEme && kind.isMedia) Protection.DRM else Protection.NONE,
            drmSystems = if (pageUsesEme && kind.isMedia) emeSystems else emptySet(),
            emeOnPage = pageUsesEme,
            inspect = if (kind.isManifest) InspectState.PENDING else InspectState.NOT_NEEDED,
            role = role, parentUrl = link?.first,
            rangeRequests = if (ranged) 1 else 0,
        )
        return true
    }

    private fun dirOf(url: String) = url.substringBefore('?').substringBeforeLast('/') + "/"

    private fun attributeSegment(url: String) {
        val dir = dirOf(url)
        // The deepest manifest whose directory contains the segment.
        val owner = items.values.filter { it.kind.isManifest && dir.startsWith(dirOf(it.url)) }.maxByOrNull { dirOf(it.url).length }
        if (owner == null) { orphanSegments++; return }
        items[owner.url] = owner.copy(segmentCount = owner.segmentCount + 1)
    }

    @Synchronized
    fun markInspecting(url: String) { items[url]?.let { items[url] = it.copy(inspect = InspectState.PENDING) } }

    @Synchronized
    fun markInspectFailed(url: String, httpStatus: Int?, error: String?): Boolean {
        val item = items[url] ?: return false
        items[url] = item.copy(inspect = InspectState.FAILED, inspectHttpStatus = httpStatus, inspectError = error?.take(200))
        return true
    }

    @Synchronized
    fun attachManifest(url: String, info: ManifestInfo): Boolean {
        val item = items[url] ?: return false
        val protection = when {
            item.protection == Protection.DRM || info.protection == Protection.DRM -> Protection.DRM
            info.protection == Protection.UNKNOWN -> Protection.UNKNOWN
            info.protection == Protection.ENCRYPTED -> Protection.ENCRYPTED
            else -> item.protection
        }
        items[url] = item.copy(manifest = info, protection = protection, drmSystems = item.drmSystems + info.drmSystems, inspect = InspectState.DONE)
        // Correlation: renditions referenced by this manifest become its children (and inherit its protection).
        val refs = info.variants.mapNotNull { v -> v.uri?.let { resolve(url, it) to (if (v.audioOnly) MediaRole.AUDIO_TRACK else MediaRole.VARIANT) } } +
            info.audioTracks.mapNotNull { t -> t.uri?.let { resolve(url, it) to MediaRole.AUDIO_TRACK } } +
            info.subtitleTracks.mapNotNull { t -> t.uri?.let { resolve(url, it) to MediaRole.SUBTITLE_TRACK } }
        for ((child, role) in refs) {
            if (child == null || child == url) continue
            childOf[child] = url to role
            items[child]?.let { c -> items[child] = c.copy(parentUrl = url, role = role, protection = if (protection != Protection.NONE) protection else c.protection) }
        }
        // A child playlist that is encrypted makes its master protected too.
        val parent = childOf[url]?.first
        if (parent != null && protection != Protection.NONE) {
            items[parent]?.let { p -> if (p.protection == Protection.NONE || protection == Protection.DRM) items[parent] = p.copy(protection = protection, drmSystems = p.drmSystems + info.drmSystems) }
        }
        return true
    }

    @Synchronized
    fun attachMediaInfo(url: String, width: Int?, height: Int?, durationSeconds: Double?): Boolean {
        val key = keyOf(url)
        val item = items[key] ?: return false
        val next = item.copy(
            width = width?.takeIf { it > 0 } ?: item.width,
            height = height?.takeIf { it > 0 } ?: item.height,
            durationSeconds = durationSeconds?.takeIf { it > 0 && it.isFinite() } ?: item.durationSeconds,
        )
        if (next == item) return false
        items[key] = next
        return true
    }

    @Synchronized
    fun attachSize(url: String, size: Long?, mimeType: String?): Boolean {
        val item = items[url] ?: return false
        val next = item.copy(sizeBytes = size ?: item.sizeBytes, mimeType = item.mimeType ?: mimeType)
        if (next == item) return false
        items[url] = next
        return true
    }

    /** EME observed on this page: every media item (now and later) is protected and needs a licence. */
    @Synchronized
    fun markEme(keySystem: String?, nowMillis: Long = System.currentTimeMillis()): Boolean {
        emeAtMillis = maxOf(emeAtMillis, nowMillis)
        val name = keySystem?.takeIf { it.isNotBlank() && it != "setMediaKeys" && it != "encrypted" }?.let { ManifestInspector.systemName(it) }
        val changed = !pageUsesEme || (name != null && name !in emeSystems)
        pageUsesEme = true
        if (name != null) emeSystems = emeSystems + name
        for ((k, v) in items) if (v.kind.isMedia) items[k] = v.copy(protection = Protection.DRM, drmSystems = v.drmSystems + emeSystems, emeOnPage = true)
        return changed
    }

    @Synchronized fun markMse() { mseSeen = true }
    @Synchronized fun markBlobMedia() { blobMediaSeen = true }

    /** MediaSource.addSourceBuffer(mime) reports the codecs a player uses (D-105 §6.1 "Media Source Buffers"). */
    @Synchronized
    fun addSourceBufferType(mime: String?) {
        val codecs = Regex("codecs=\"?([^\";]+)\"?").find(mime ?: return)?.groupValues?.get(1) ?: return
        for (c in codecs.split(',')) c.trim().takeIf { it.isNotEmpty() && it.length < 40 }?.let { pageCodecs.add(it) }
        mseSeen = true
    }

    companion object {
        fun resolve(base: String, ref: String): String? = try { URI(base).resolve(ref.trim()).toString() } catch (e: Exception) { null }
    }
}

data class ViewerSummary(val pages: Int, val first: Int?, val last: Int?, val flags: Set<String>)

/** One message from the injected page script (assets/pf_sniffer.js). */
data class ScriptReport(
    val type: String, val url: String, val keySystem: String?, val mime: String?, val width: Int?, val height: Int?, val duration: Double?,
    /** "video" / "audio" when the report comes from a media element (BUG-BROWSER-0.3.0 #2). */
    val tag: String? = null,
    val document: DocumentInfo? = null,
    val viewer: ViewerSummary? = null,
) {
    /**
     * Kind of the reported resource. A `<video>`/`<audio>` element's own source is a whole playable resource,
     * so an URL without a media extension (".../stream?id=1", signed CDN links) is still video or audio; before
     * 0.3.1 such URLs classified as NONE and were silently dropped. Manifests and images keep their own kind.
     */
    fun kind(): MediaKind {
        val k = MediaClassifier.classify(url, mime)
        if (type != "el" && type != "meta") return k
        if (k.isManifest || k == MediaKind.VIDEO || k == MediaKind.AUDIO || k == MediaKind.SUBTITLE) return k
        return when (tag) {
            "video" -> MediaKind.VIDEO
            "audio" -> MediaKind.AUDIO
            else -> k
        }
    }
}

object ScriptReports {
    private val TYPES = setOf("eme", "mse", "net", "el", "meta", "blob", "sb", "doc", "viewer")

    /** Minimal JSON-object reader for the flat messages our script sends; anything else is dropped. */
    fun parse(json: String): ScriptReport? {
        if (json.length > 8192) return null
        val map = HashMap<String, String>()
        val m = Regex("\"([a-z]{1,8})\"\\s*:\\s*(\"((?:[^\"\\\\]|\\\\.)*)\"|-?[0-9.eE+-]+|true|false|null)").findAll(json)
        for (x in m) map[x.groupValues[1]] = if (x.groupValues[2].startsWith("\"")) unescape(x.groupValues[3]) else x.groupValues[2]
        val type = map["t"] ?: return null
        if (type !in TYPES) return null
        val url = map["u"].orEmpty()
        if (type in setOf("net", "el", "meta", "doc")) {
            val l = url.lowercase()
            if (!(l.startsWith("http://") || l.startsWith("https://")) || url.length > 4096) return null
        }
        if (type == "viewer") {
            fun number(key: String) = map[key]?.toIntOrNull()?.takeIf { it in 1..100000 }
            val pages = number("pages")
            val first = number("first")
            val last = number("last")?.takeIf { first != null && it >= first }
            val flags = map["flags"].orEmpty().take(100).split(',').toSet()
            val summary = pages?.let { ViewerSummary(it, first, last, flags) }
            return ScriptReport(type, "", null, null, null, null, null, viewer = summary)
        }
        val tag = map["tag"]?.lowercase()?.takeIf { it == "video" || it == "audio" }
        fun metadata(key: String): String? = map[key]?.trim()?.takeIf { it.isNotBlank() && it != "null" }
            ?.take(160)?.let(FileNames::sanitize)
        val document = if (type == "doc") {
            DocumentInfo(metadata("title"), metadata("author"), map["pages"]?.toIntOrNull()?.takeIf { it in 1..100000 })
                .takeIf { it.title != null || it.author != null || it.pages != null }
        } else null
        return ScriptReport(type, url, map["ks"]?.take(100), map["mime"]?.take(200), map["w"]?.toDoubleOrNull()?.toInt(), map["h"]?.toDoubleOrNull()?.toInt(), map["d"]?.toDoubleOrNull(), tag, document)
    }

    private fun unescape(s: String): String {
        if (!s.contains('\\')) return s
        val sb = StringBuilder()
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '\\' && i + 1 < s.length) {
                when (val n = s[i + 1]) {
                    'n' -> sb.append('\n'); 't' -> sb.append('\t'); 'r' -> sb.append('\r'); 'b' -> sb.append('\b'); 'f' -> sb.append('\u000c')
                    'u' -> if (i + 5 < s.length) { s.substring(i + 2, i + 6).toIntOrNull(16)?.let { sb.append(it.toChar()) }; i += 4 }
                    else -> sb.append(n)
                }
                i += 2
            } else { sb.append(c); i++ }
        }
        return sb.toString()
    }
}
