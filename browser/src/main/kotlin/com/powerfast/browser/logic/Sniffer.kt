package com.powerfast.browser.logic

/** Where the sniffer saw an item. */
enum class CaptureSource { REQUEST, PAGE_SCRIPT, DOWNLOAD }

data class CapturedItem(
    val url: String,
    val kind: MediaKind,
    val mimeType: String?,
    val sizeBytes: Long?,
    val pageUrl: String,
    val pageTitle: String,
    val source: CaptureSource,
    val firstSeenMillis: Long,
    val protection: Protection = Protection.NONE,
    val drmSystems: Set<String> = emptySet(),
    val manifest: ManifestInfo? = null,
    val width: Int? = null,
    val height: Int? = null,
    val durationSeconds: Double? = null,
) {
    val downloadable: Boolean get() = protection.downloadable
    /** "1080p" etc. when known from the manifest or the media element. */
    val qualityLabel: String? get() = manifest?.bestHeight?.let { "${it}p" } ?: height?.takeIf { it > 0 }?.let { "${it}p" }
    val displaySize: Long? get() = sizeBytes ?: manifest?.estimatedBytes
}

/**
 * Per-tab list of media found on the current page (FR-107: B-0197 sniffer, B-0198 badge and list).
 * Pure Kotlin; the WebView layer feeds it. Rules:
 * - only http(s) media/manifests are listed; segments are counted but not listed; blob:/data: never;
 * - one entry per URL (query kept: signed URLs differ by query);
 * - once the page shows EME use (requestMediaKeySystemAccess / setMediaKeys / "encrypted" event), every
 *   media item of that page is marked DRM and is not offered (NFR-LEG-01), including items found later.
 * - a new main-frame navigation clears the list.
 */
class SnifferStore(private val maxItems: Int = 300) {
    private val items = LinkedHashMap<String, CapturedItem>()
    var segmentCount: Int = 0
        private set
    var pageUsesEme: Boolean = false
        private set
    var emeSystems: Set<String> = emptySet()
        private set
    var mseSeen: Boolean = false
        private set

    @Synchronized
    fun snapshot(): List<CapturedItem> = items.values.toList()

    @Synchronized
    fun offerableCount(): Int = items.values.count { it.downloadable }

    @Synchronized
    fun size(): Int = items.size

    @Synchronized
    fun clear() {
        items.clear(); segmentCount = 0; pageUsesEme = false; emeSystems = emptySet(); mseSeen = false
    }

    /** Returns true when the list changed. */
    @Synchronized
    fun add(
        url: String,
        mimeType: String?,
        pageUrl: String,
        pageTitle: String,
        source: CaptureSource,
        nowMillis: Long,
        sizeBytes: Long? = null,
    ): Boolean {
        val kind = MediaClassifier.classify(url, mimeType)
        if (kind == MediaKind.SEGMENT) { segmentCount++; return false }
        if (!kind.isListed) return false
        val existing = items[url]
        if (existing != null) {
            val merged = existing.copy(
                mimeType = existing.mimeType ?: mimeType,
                sizeBytes = existing.sizeBytes ?: sizeBytes,
            )
            if (merged == existing) return false
            items[url] = merged
            return true
        }
        if (items.size >= maxItems) items.remove(items.keys.first())
        items[url] = CapturedItem(
            url = url, kind = kind, mimeType = mimeType, sizeBytes = sizeBytes, pageUrl = pageUrl, pageTitle = pageTitle,
            source = source, firstSeenMillis = nowMillis,
            protection = if (pageUsesEme) Protection.DRM else Protection.NONE,
            drmSystems = if (pageUsesEme) emeSystems else emptySet(),
        )
        return true
    }

    @Synchronized
    fun attachManifest(url: String, info: ManifestInfo): Boolean {
        val item = items[url] ?: return false
        val protection = when {
            item.protection == Protection.DRM || info.protection == Protection.DRM -> Protection.DRM
            info.protection == Protection.ENCRYPTED -> Protection.ENCRYPTED
            else -> item.protection
        }
        items[url] = item.copy(manifest = info, protection = protection, drmSystems = item.drmSystems + info.drmSystems)
        return true
    }

    @Synchronized
    fun attachMediaInfo(url: String, width: Int?, height: Int?, durationSeconds: Double?): Boolean {
        val item = items[url] ?: return false
        val next = item.copy(
            width = width?.takeIf { it > 0 } ?: item.width,
            height = height?.takeIf { it > 0 } ?: item.height,
            durationSeconds = durationSeconds?.takeIf { it > 0 && it.isFinite() } ?: item.durationSeconds,
        )
        if (next == item) return false
        items[url] = next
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

    /** EME observed on this page: everything listed (now and later) is protected. */
    @Synchronized
    fun markEme(keySystem: String?): Boolean {
        val name = keySystem?.takeIf { it.isNotBlank() }?.let { ManifestInspector.systemName(it) }
        val changed = !pageUsesEme || (name != null && name !in emeSystems)
        pageUsesEme = true
        if (name != null) emeSystems = emeSystems + name
        for ((k, v) in items) items[k] = v.copy(protection = Protection.DRM, drmSystems = v.drmSystems + emeSystems)
        return changed
    }

    @Synchronized
    fun markMse() { mseSeen = true }
}

/** One message from the injected page script (assets/pf_sniffer.js). */
data class ScriptReport(val type: String, val url: String, val keySystem: String?, val mime: String?, val width: Int?, val height: Int?, val duration: Double?)

object ScriptReports {
    private val TYPES = setOf("eme", "mse", "net", "el", "meta")

    /** Minimal JSON-object reader for the flat messages our script sends; anything else is dropped. */
    fun parse(json: String): ScriptReport? {
        if (json.length > 8192) return null
        val map = HashMap<String, String>()
        val m = Regex("\"([a-z]{1,8})\"\\s*:\\s*(\"((?:[^\"\\\\]|\\\\.)*)\"|-?[0-9.eE+-]+|true|false|null)").findAll(json)
        for (x in m) map[x.groupValues[1]] = if (x.groupValues[2].startsWith("\"")) unescape(x.groupValues[3]) else x.groupValues[2]
        val type = map["t"] ?: return null
        if (type !in TYPES) return null
        val url = map["u"].orEmpty()
        if (type in setOf("net", "el", "meta")) {
            val l = url.lowercase()
            if (!(l.startsWith("http://") || l.startsWith("https://")) || url.length > 4096) return null
        }
        return ScriptReport(type, url, map["ks"]?.take(100), map["mime"]?.take(100), map["w"]?.toDoubleOrNull()?.toInt(), map["h"]?.toDoubleOrNull()?.toInt(), map["d"]?.toDoubleOrNull())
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
