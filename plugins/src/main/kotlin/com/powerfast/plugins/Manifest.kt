package com.powerfast.plugins

import com.powerfast.discovery.util.Json

/** Version of the plug-in contract (manifest fields, hook points, rule and extractor grammars). */
const val PLUGIN_API_VERSION = 1
/** Oldest contract version this host still loads. */
const val PLUGIN_API_MIN_VERSION = 1

/**
 * What a plug-in is. Third-party plug-ins are data: the host interprets them and never loads their code.
 * [ISOLATED_CODE] is declared for the future sandbox (an Android isolatedProcess service, see
 * sandbox/Sandbox.kt); a host without that runtime refuses such a package instead of running it in-process.
 */
enum class PluginKind(val wire: String) {
    DECLARATIVE_EXTRACTOR("declarative-extractor"),
    EVENT_RULES("event-rules"),
    SOURCE_CATALOGUE("source-catalogue"),
    FEATURE_PACK("feature-pack"),
    ISOLATED_CODE("isolated-code"),
}

/** Capabilities a plug-in must declare; anything not declared is refused at run time (S-0023). */
enum class PluginCapability(val wire: String, val describe: String) {
    EXTRACT("extract", "Find media links in pages of the listed sites"),
    DETECT("detect", "Recognise a file or link type"),
    NETWORK("network", "Request pages from the listed sites"),
    HOOK_BEFORE_CREATE("hook.beforeCreate", "See and adjust a download before it is created"),
    HOOK_BEFORE_FINALIZE("hook.beforeFinalize", "Adjust the name or folder before a file is finalised"),
    HOOK_AFTER_COMPLETE("hook.afterComplete", "Be told when a download completes"),
    HOOK_ON_ERROR("hook.onError", "Be told when a download fails"),
    WEBHOOK("webhook", "Send event notices to a web address you configure"),
    NOTIFY("notify", "Show notifications"),
    SETTINGS("settings", "Keep its own settings"),
    ;

    companion object {
        fun fromWire(w: String): PluginCapability? = entries.firstOrNull { it.wire == w }
    }
}

enum class SettingType { STRING, INT, BOOL, CHOICE, SECRET }

data class SettingSpec(
    val key: String,
    val type: SettingType,
    val default: String?,
    val labels: Map<String, String>,
    val choices: List<String> = emptyList(),
    val min: Long? = null,
    val max: Long? = null,
)

data class PluginManifest(
    val id: String,
    val names: Map<String, String>,
    val version: SemVer,
    val apiVersion: Int,
    val kind: PluginKind,
    val capabilities: Set<PluginCapability>,
    val hostPermissions: List<HostPattern>,
    val settings: List<SettingSpec>,
    /** Data file inside the package the host interprets (extractor spec, rules, catalogue). */
    val entry: String?,
    val publisher: String?,
    val homepage: String?,
    /** Retries the host makes when this plug-in reports a temporary failure (A-0071), 0..10. */
    val retryCount: Int,
    /** Matching order among plug-ins that claim the same URL (X-0012); higher runs first. */
    val priority: Int,
) {
    fun name(locale: String): String = names[locale] ?: names["en"] ?: names.values.firstOrNull() ?: id

    /** The lines shown to the user BEFORE anything is granted (S-0023). */
    fun permissionSummary(): List<String> = buildList {
        capabilities.sortedBy { it.ordinal }.forEach { add(it.describe) }
        if (hostPermissions.isEmpty()) add("No network access") else hostPermissions.forEach { add("Sites: ${it.raw}") }
        if (kind == PluginKind.ISOLATED_CODE) add("Contains code: runs only inside the isolated sandbox process")
    }
}

class ManifestException(val problems: List<String>) : Exception("invalid plug-in manifest: " + problems.joinToString("; "))

object ManifestParser {
    private val ID = Regex("^[a-z0-9]+(?:[.-][a-z0-9]+)+$")
    private val KEY = Regex("^[a-z][a-zA-Z0-9_]{0,39}$")
    const val MAX_HOST_PERMISSIONS = 32
    const val MAX_SETTINGS = 40

    /**
     * Parses and validates. [developerMode] (B-0670) allows http:// host permissions for local test
     * servers; nothing else is relaxed.
     */
    fun parse(json: String, developerMode: Boolean = false): PluginManifest {
        val root = try { Json.parse(json) as? Map<*, *> } catch (e: Exception) { null }
            ?: throw ManifestException(listOf("manifest is not a JSON object"))
        val p = ArrayList<String>()
        val id = root["id"] as? String ?: ""
        if (!ID.matches(id) || id.length > 80) p += "id must look like 'org.example.name'"
        val names = when (val n = root["name"]) {
            is String -> mapOf("en" to n)
            is Map<*, *> -> n.entries.filter { it.key is String && it.value is String }.associate { it.key as String to it.value as String }
            else -> emptyMap()
        }
        if (names.isEmpty() || names.values.any { it.isBlank() || it.length > 80 }) p += "name is missing or too long"
        val version = SemVer.parse(root["version"] as? String ?: "")
        if (version == null) p += "version must be MAJOR.MINOR.PATCH"
        val api = (root["apiVersion"] as? Long)?.toInt() ?: -1
        if (api !in PLUGIN_API_MIN_VERSION..PLUGIN_API_VERSION) p += "apiVersion $api is not supported (host: $PLUGIN_API_MIN_VERSION..$PLUGIN_API_VERSION)"
        val kindWire = root["kind"] as? String
        val kind = PluginKind.entries.firstOrNull { it.wire == kindWire }
        if (kind == null) p += "unknown kind '$kindWire'"
        val caps = LinkedHashSet<PluginCapability>()
        for (c in (root["capabilities"] as? List<*>).orEmpty()) {
            val cap = (c as? String)?.let { PluginCapability.fromWire(it) }
            if (cap == null) p += "unknown capability '$c'" else caps += cap
        }
        val hosts = ArrayList<HostPattern>()
        val rawHosts = (root["hostPermissions"] as? List<*>).orEmpty()
        if (rawHosts.size > MAX_HOST_PERMISSIONS) p += "more than $MAX_HOST_PERMISSIONS host permissions"
        for (h in rawHosts.take(MAX_HOST_PERMISSIONS)) {
            when (val r = HostPattern.parse(h as? String ?: "", allowHttp = developerMode)) {
                is HostPattern.Parsed.Ok -> hosts += r.pattern
                is HostPattern.Parsed.Bad -> p += "host permission '$h': ${r.reason}"
            }
        }
        if ((PluginCapability.NETWORK in caps || PluginCapability.EXTRACT in caps) && hosts.isEmpty()) p += "network/extract needs at least one host permission"
        val settings = ArrayList<SettingSpec>()
        val rawSettings = (root["settings"] as? List<*>).orEmpty()
        if (rawSettings.size > MAX_SETTINGS) p += "more than $MAX_SETTINGS settings"
        for (s in rawSettings.take(MAX_SETTINGS)) {
            val m = s as? Map<*, *>
            val key = m?.get("key") as? String ?: ""
            val type = SettingType.entries.firstOrNull { it.name.equals(m?.get("type") as? String, ignoreCase = true) }
            if (!KEY.matches(key) || type == null) { p += "setting '$key' is malformed"; continue }
            if (settings.any { it.key == key }) { p += "setting '$key' is declared twice"; continue }
            val labels = (m?.get("label") as? Map<*, *>)?.entries?.filter { it.key is String && it.value is String }
                ?.associate { it.key as String to it.value as String } ?: ((m?.get("label") as? String)?.let { mapOf("en" to it) } ?: emptyMap())
            val choices = (m?.get("choices") as? List<*>).orEmpty().filterIsInstance<String>()
            if (type == SettingType.CHOICE && choices.isEmpty()) p += "setting '$key' has no choices"
            val default = m?.get("default")?.toString()
            if (type == SettingType.SECRET && default != null) p += "secret setting '$key' must not ship a default value"
            settings += SettingSpec(key, type, default, labels, choices, m?.get("min") as? Long, m?.get("max") as? Long)
        }
        if (settings.isNotEmpty() && PluginCapability.SETTINGS !in caps) p += "settings declared without the 'settings' capability"
        val entry = root["entry"] as? String
        if (entry != null && !PluginPackage.isSafeEntryName(entry)) p += "entry '$entry' is not a safe file name"
        if (kind != null && kind != PluginKind.FEATURE_PACK && kind != PluginKind.ISOLATED_CODE && entry == null) p += "entry is required for kind '${kind.wire}'"
        val retry = (root["retryCount"] as? Long)?.toInt() ?: 2
        if (retry !in 0..10) p += "retryCount must be 0..10"
        val priority = (root["priority"] as? Long)?.toInt() ?: 0
        if (priority !in -100..100) p += "priority must be -100..100"
        val homepage = root["homepage"] as? String
        if (homepage != null && !homepage.startsWith("https://")) p += "homepage must be https"
        if (p.isNotEmpty()) throw ManifestException(p)
        return PluginManifest(id, names, version!!, api, kind!!, caps, hosts, settings, entry, root["publisher"] as? String, homepage, retry, priority)
    }
}

data class SemVer(val major: Int, val minor: Int, val patch: Int, val pre: String? = null) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)
        // A pre-release sorts before its release.
        return when {
            pre == other.pre -> 0
            pre == null -> 1
            other.pre == null -> -1
            else -> comparePre(pre, other.pre)
        }
    }

    private fun comparePre(a: String, b: String): Int {
        val x = a.split('.'); val y = b.split('.')
        for (i in 0 until minOf(x.size, y.size)) {
            val xi = x[i].toIntOrNull(); val yi = y[i].toIntOrNull()
            val c = when {
                xi != null && yi != null -> xi.compareTo(yi)
                xi != null -> -1
                yi != null -> 1
                else -> x[i].compareTo(y[i])
            }
            if (c != 0) return c
        }
        return x.size.compareTo(y.size)
    }

    override fun toString(): String = "$major.$minor.$patch" + (pre?.let { "-$it" } ?: "")

    companion object {
        private val RE = Regex("^(\\d{1,6})\\.(\\d{1,6})\\.(\\d{1,6})(?:-([0-9A-Za-z.-]{1,40}))?(?:\\+[0-9A-Za-z.-]{1,40})?$")
        fun parse(s: String): SemVer? {
            val m = RE.matchEntire(s.trim()) ?: return null
            return SemVer(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt(), m.groupValues[4].ifEmpty { null })
        }
    }
}
