package com.powerfast.parity.capture

/**
 * The public "add a download" intent contract (B-0159, B-0161, C-0443, C-0455, C-0456, C-0457, C-0461), kept free
 * of Android classes so it is tested on the JVM. The Android side copies the extras into [raw] and calls [parse].
 */
object IntentSpec {
    const val ACTION_ADD = "com.powerfast.downloader.action.ADD_DOWNLOAD"
    const val SCHEME = "powerfast"

    const val EXTRA_URL = "url"
    const val EXTRA_URLS = "urls"                 // String[] / ArrayList<String>
    const val EXTRA_NAME = "name"
    const val EXTRA_NAMES = "names"
    const val EXTRA_REFERER = "referer"
    const val EXTRA_COOKIES = "cookies"
    const val EXTRA_USER_AGENT = "user_agent"
    const val EXTRA_HEADERS = "headers"           // "Name: value" lines
    const val EXTRA_CHECKSUM = "checksum"         // "sha256:<hex>"
    const val EXTRA_CONNECTIONS = "connections"
    const val EXTRA_WIFI_ONLY = "wifi_only"
    const val EXTRA_START_PAUSED = "start_paused"
    const val EXTRA_BACKGROUND = "background"     // add without opening the app (Tasker)
    const val EXTRA_FORCE_EDITOR = "force_editor"
    const val EXTRA_SECURE_URI = "secure_uri"
    const val EXTRA_HIDE_BROWSER_OPTION = "hide_browser_option"

    data class Entry(val url: String, val name: String?)

    data class Request(
        val entries: List<Entry>,
        val headers: Map<String, String>,
        val checksum: String?,
        val connections: Int?,
        val wifiOnly: Boolean,
        val startPaused: Boolean,
        val background: Boolean,
        val forceEditor: Boolean,
        val secureUri: Boolean,
        val hideBrowserOption: Boolean,
        val rejected: List<String>,
    ) {
        /** One link and no "background" flag: show the editor. Several links never open one editor each. */
        val showEditor: Boolean get() = forceEditor || (!background && entries.size == 1)
    }

    /** Header names a caller may not set: they belong to the engine or would break ranges. */
    private val forbidden = setOf("host", "range", "if-range", "content-length", "connection", "transfer-encoding", "accept-encoding")

    /**
     * [raw]: extras as plain values (String, Boolean, Int, List<String>). [dataUri]: the intent data, either a
     * direct link or powerfast://add?url=…&name=… .
     */
    fun parse(raw: Map<String, Any?>, dataUri: String?): Request {
        val values = LinkedHashMap<String, Any?>(raw)
        var direct: String? = null
        if (dataUri != null) {
            if (dataUri.startsWith("$SCHEME://", ignoreCase = true)) {
                for ((k, v) in Query.parse(dataUri)) if (k !in values) values[k] = v
            } else direct = dataUri
        }
        fun str(k: String) = (values[k] as? String)?.trim()?.ifEmpty { null }
        fun bool(k: String) = when (val v = values[k]) { is Boolean -> v; is String -> v.equals("true", true) || v == "1"; is Int -> v != 0; else -> false }
        fun list(k: String): List<String> = when (val v = values[k]) {
            is List<*> -> v.filterIsInstance<String>()
            is Array<*> -> v.filterIsInstance<String>()
            is String -> v.split('\n')
            else -> emptyList()
        }.map { it.trim() }.filter { it.isNotEmpty() }

        val urls = ArrayList<String>()
        (str(EXTRA_URL) ?: direct)?.let { urls += it }
        urls += list(EXTRA_URLS)
        val names = list(EXTRA_NAMES)
        val rejected = ArrayList<String>()
        val entries = ArrayList<Entry>()
        val seen = HashSet<String>()
        urls.forEachIndexed { i, u ->
            if (UrlValidation.check(u) != null) { rejected += u; return@forEachIndexed }
            if (!seen.add(u)) return@forEachIndexed
            val name = if (i == 0) str(EXTRA_NAME) ?: names.getOrNull(0) else names.getOrNull(i)
            entries += Entry(u, name?.let { safeName(it) })
        }

        val headers = LinkedHashMap<String, String>()
        for (line in list(EXTRA_HEADERS)) {
            val k = line.substringBefore(':').trim(); val v = line.substringAfter(':', "").trim()
            if (validHeader(k, v)) headers[k] = v
        }
        str(EXTRA_REFERER)?.let { if (validHeader("Referer", it)) headers["Referer"] = it }
        str(EXTRA_COOKIES)?.let { if (validHeader("Cookie", it)) headers["Cookie"] = it }
        str(EXTRA_USER_AGENT)?.let { if (validHeader("User-Agent", it)) headers["User-Agent"] = it }

        val connections = when (val v = values[EXTRA_CONNECTIONS]) { is Int -> v; is String -> v.toIntOrNull(); else -> null }?.coerceIn(1, 16)
        val checksum = str(EXTRA_CHECKSUM)?.takeIf { Regex("^(md5|sha1|sha256|sha512):[0-9a-fA-F]{32,128}$").matches(it) }?.lowercase()
        return Request(entries, headers, checksum, connections, bool(EXTRA_WIFI_ONLY), bool(EXTRA_START_PAUSED), bool(EXTRA_BACKGROUND),
            bool(EXTRA_FORCE_EDITOR), bool(EXTRA_SECURE_URI), bool(EXTRA_HIDE_BROWSER_OPTION), rejected)
    }

    fun validHeader(name: String, value: String): Boolean =
        name.isNotEmpty() && name.all { it.code in 33..126 && it != ':' } && name.lowercase() !in forbidden &&
            value.isNotEmpty() && value.none { it == '\r' || it == '\n' || it.code == 0 }

    /** A name from another app is only a suggestion: no path parts. */
    fun safeName(name: String): String = name.replace('\\', '/').substringAfterLast('/').trim().trim('.').take(200)

    /** secure_uri (B-0161, C-0382): how a link is shown when the caller asked to hide it. */
    fun displayUrl(url: String, secure: Boolean): String {
        if (!secure) return url
        val host = Hosts.of(url) ?: return "•••"
        return url.substringBefore("://") + "://" + host + "/•••"
    }

    /** Builds powerfast://add?url=… (used by the QR screen and by tests). */
    fun deepLink(url: String, name: String? = null): String =
        "$SCHEME://add?url=" + Query.encode(url) + (name?.let { "&name=" + Query.encode(it) } ?: "")
}
