package com.powerfast.plugins

import com.powerfast.discovery.util.Json
import com.powerfast.discovery.util.Redactor

enum class PluginState { ENABLED, DISABLED, BROKEN, BLOCKED }

/** A defect report a plug-in or the host filed (C-0429). Text is redacted before it is stored. */
data class DefectReport(val pluginId: String, val version: String, val atMillis: Long, val code: String, val detail: String)

class InstalledPlugin internal constructor(
    val manifest: PluginManifest,
    val pkg: PluginPackage,
    val verification: Verification,
    var state: PluginState,
    val developerInstall: Boolean,
) {
    /** Version the user pinned; updates are not applied while it is set (S-0049). */
    var pinnedVersion: SemVer? = null
    /** Previous package kept for rollback (S-0049). */
    var previous: InstalledPlugin? = null
    var failures: Int = 0
    var brokenReason: String? = null
    val settings = LinkedHashMap<String, String>()
}

sealed class InstallResult {
    data class Installed(val plugin: InstalledPlugin, val needsConsent: List<String>) : InstallResult()
    /** An update that asks for more than the installed version: nothing changes until the user agrees. */
    data class ConsentRequired(val manifest: PluginManifest, val delta: PermissionDelta) : InstallResult()
    data class Refused(val code: String, val reason: String) : InstallResult()
}

/** Block list of plug-in ids, single versions and publisher keys (B-0691). */
class Blacklist {
    private val ids = HashSet<String>()
    private val versions = HashSet<String>()
    @Synchronized fun blockId(id: String) { ids += id }
    @Synchronized fun blockVersion(id: String, version: String) { versions += "$id@$version" }
    @Synchronized fun unblockId(id: String) { ids -= id }
    @Synchronized fun isBlocked(id: String, version: String): Boolean = id in ids || "$id@$version" in versions
    @Synchronized fun snapshot(): Map<String, List<String>> = mapOf("ids" to ids.sorted(), "versions" to versions.sorted())
}

/**
 * Installed plug-ins: install, update, pin, roll back, enable, disable, block, settings, defects.
 * Thread-safe. Persisting [exportState] is the app's job.
 */
class PluginRegistry(
    private val trust: TrustStore,
    val grants: GrantStore = GrantStore(),
    val blacklist: Blacklist = Blacklist(),
    /** B-0670: unsigned packages and http test hosts are accepted only while this is on. */
    @Volatile var developerMode: Boolean = false,
    /** True when the app has the isolated sandbox process (sandbox/Sandbox.kt). */
    private val isolatedRuntimeAvailable: Boolean = false,
    private val maxFailures: Int = 3,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val plugins = LinkedHashMap<String, InstalledPlugin>()
    private val defects = ArrayList<DefectReport>()
    private val allow = HashSet<String>()
    private val deny = HashSet<String>()

    /**
     * Installs or updates. [consentGiven] means the user saw [PluginManifest.permissionSummary] and agreed.
     * A silent update (B-0690) passes consentGiven=false and succeeds only when nothing is widened.
     */
    @Synchronized
    fun install(pkg: PluginPackage, consentGiven: Boolean): InstallResult {
        val verification = PackageVerifier.verify(pkg, trust)
        when (verification) {
            is Verification.Invalid -> return InstallResult.Refused("bad-signature", verification.reason)
            is Verification.Unsigned -> if (!developerMode) return InstallResult.Refused("unsigned", "unsigned packages need developer mode")
            is Verification.Verified -> {}
        }
        val manifest = try { ManifestParser.parse(pkg.manifestJson, developerMode) } catch (e: ManifestException) {
            return InstallResult.Refused("bad-manifest", e.problems.joinToString("; "))
        }
        if (blacklist.isBlocked(manifest.id, manifest.version.toString())) return InstallResult.Refused("blocked", "this plug-in or version is on the block list")
        if (manifest.kind == PluginKind.ISOLATED_CODE && !isolatedRuntimeAvailable) {
            return InstallResult.Refused("no-sandbox", "plug-ins with code need the isolated sandbox, which this build does not have; code never runs inside the app process")
        }
        if (manifest.entry != null && manifest.entry !in pkg.files) return InstallResult.Refused("bad-manifest", "entry '${manifest.entry}' is not in the package")
        val old = plugins[manifest.id]
        if (old != null) {
            val pin = old.pinnedVersion
            if (pin != null && manifest.version != pin) return InstallResult.Refused("pinned", "version is pinned to $pin")
            if (manifest.version < old.manifest.version && !consentGiven) return InstallResult.Refused("downgrade", "older than the installed version")
            if (old.verification is Verification.Verified && verification is Verification.Verified && old.verification.keyId != verification.keyId && !consentGiven) {
                return InstallResult.Refused("publisher-changed", "signed by a different publisher key than the installed version")
            }
            val delta = PermissionDelta.between(old.manifest, manifest)
            if (delta.widened && !consentGiven) return InstallResult.ConsentRequired(manifest, delta)
        } else if (!consentGiven) {
            return InstallResult.ConsentRequired(manifest, PermissionDelta(manifest.hostPermissions, manifest.capabilities.toList()))
        }
        val p = InstalledPlugin(manifest, pkg, verification, old?.state?.takeIf { it == PluginState.DISABLED } ?: PluginState.ENABLED, verification is Verification.Unsigned)
        if (old != null) {
            old.previous = null
            p.previous = old
            p.pinnedVersion = old.pinnedVersion
            old.settings.forEach { (k, v) -> if (manifest.settings.any { it.key == k }) p.settings[k] = v }
        }
        plugins[manifest.id] = p
        grants.grant(manifest.id, manifest.hostPermissions, manifest.capabilities)
        return InstallResult.Installed(p, manifest.permissionSummary())
    }

    @Synchronized fun uninstall(id: String): Boolean { grants.revokeAll(id); return plugins.remove(id) != null }
    @Synchronized fun get(id: String): InstalledPlugin? = plugins[id]
    @Synchronized fun all(): List<InstalledPlugin> = plugins.values.toList()

    @Synchronized fun setEnabled(id: String, enabled: Boolean): Boolean {
        val p = plugins[id] ?: return false
        if (p.state == PluginState.BLOCKED) return false
        p.state = if (enabled) PluginState.ENABLED else PluginState.DISABLED
        if (enabled) { p.failures = 0; p.brokenReason = null }
        return true
    }

    @Synchronized fun pin(id: String, pinned: Boolean): Boolean {
        val p = plugins[id] ?: return false
        p.pinnedVersion = if (pinned) p.manifest.version else null
        return true
    }

    /** Puts the previous version back (S-0049) and pins it so a silent update does not undo the choice. */
    @Synchronized fun rollback(id: String): Boolean {
        val p = plugins[id] ?: return false
        val prev = p.previous ?: return false
        if (blacklist.isBlocked(id, prev.manifest.version.toString())) return false
        prev.previous = null
        prev.pinnedVersion = prev.manifest.version
        prev.state = PluginState.ENABLED
        prev.failures = 0
        plugins[id] = prev
        grants.revokeAll(id)
        grants.grant(id, prev.manifest.hostPermissions, prev.manifest.capabilities)
        return true
    }

    /** Applies the block list to what is installed; returns the ids that were blocked. */
    @Synchronized fun applyBlacklist(): List<String> = plugins.values.filter {
        blacklist.isBlocked(it.manifest.id, it.manifest.version.toString()) || ((it.verification as? Verification.Verified)?.let { v -> trust.isRevoked(v.keyId) } == true)
    }.onEach { it.state = PluginState.BLOCKED; grants.revokeAll(it.manifest.id) }.map { it.manifest.id }

    // ---- extractor allow / deny list (S-0044) and matching order (X-0012) ----

    @Synchronized fun setAllowList(ids: Collection<String>) { allow.clear(); allow += ids }
    @Synchronized fun setDenyList(ids: Collection<String>) { deny.clear(); deny += ids }
    @Synchronized fun isSelectable(id: String): Boolean = id !in deny && (allow.isEmpty() || id in allow)

    /** Enabled, selectable plug-ins with [capability] whose granted host permissions cover [url], best first. */
    @Synchronized
    fun candidatesFor(url: String, capability: PluginCapability): List<InstalledPlugin> = plugins.values
        .filter { it.state == PluginState.ENABLED && isSelectable(it.manifest.id) }
        .filter { grants.isCapabilityAllowed(it.manifest, capability) && grants.isUrlAllowed(it.manifest, url) }
        .sortedWith(compareByDescending<InstalledPlugin> { it.manifest.priority }
            .thenByDescending { p -> p.manifest.hostPermissions.filter { it.matches(url) }.maxOfOrNull { it.pathPrefix.length + if (it.subdomains) 0 else 1000 } ?: 0 }
            .thenBy { it.manifest.id })

    // ---- failures, "currently broken" (S-0046) and defect reports (C-0429) ----

    @Synchronized
    fun recordFailure(id: String, code: String, detail: String) {
        val p = plugins[id] ?: return
        p.failures++
        if (defects.size >= MAX_DEFECTS) defects.removeAt(0)
        defects += DefectReport(id, p.manifest.version.toString(), clock(), code.take(40), Redactor.freeText(detail).take(500))
        if (p.failures >= maxFailures && p.state == PluginState.ENABLED) {
            p.state = PluginState.BROKEN
            p.brokenReason = code
        }
    }

    @Synchronized fun recordSuccess(id: String) { plugins[id]?.let { if (it.state == PluginState.ENABLED) it.failures = 0 } }
    @Synchronized fun defects(id: String? = null): List<DefectReport> = defects.filter { id == null || it.pluginId == id }

    /** Text the user can read and choose to send; it holds no URLs with secrets, cookies or tokens. */
    @Synchronized fun defectReportText(id: String): String = Json.write(mapOf(
        "plugin" to id,
        "state" to plugins[id]?.state,
        "version" to plugins[id]?.manifest?.version?.toString(),
        "hostApi" to PLUGIN_API_VERSION,
        "defects" to defects.filter { it.pluginId == id }.map { mapOf("at" to it.atMillis, "version" to it.version, "code" to it.code, "detail" to it.detail) },
    ))

    // ---- per-plug-in settings (A-0445) ----

    @Synchronized
    fun setSetting(id: String, key: String, value: String): String? {
        val p = plugins[id] ?: return "unknown plug-in"
        val spec = p.manifest.settings.firstOrNull { it.key == key } ?: return "unknown setting"
        when (spec.type) {
            SettingType.INT -> {
                val n = value.toLongOrNull() ?: return "not a number"
                if (spec.min != null && n < spec.min) return "below the minimum ${spec.min}"
                if (spec.max != null && n > spec.max) return "above the maximum ${spec.max}"
            }
            SettingType.BOOL -> if (value != "true" && value != "false") return "must be true or false"
            SettingType.CHOICE -> if (value !in spec.choices) return "not one of the choices"
            SettingType.STRING, SettingType.SECRET -> if (value.length > 2000) return "too long"
        }
        p.settings[key] = value
        return null
    }

    @Synchronized fun setting(id: String, key: String): String? {
        val p = plugins[id] ?: return null
        return p.settings[key] ?: p.manifest.settings.firstOrNull { it.key == key }?.default
    }

    /** State for the app to persist. SECRET settings are left out: the app keeps them in its encrypted store. */
    @Synchronized fun exportState(): String = Json.write(mapOf(
        "developerMode" to developerMode,
        "allow" to allow.sorted(), "deny" to deny.sorted(), "blacklist" to blacklist.snapshot(),
        "plugins" to plugins.values.map { p ->
            mapOf(
                "id" to p.manifest.id, "version" to p.manifest.version.toString(), "state" to p.state, "pinned" to p.pinnedVersion?.toString(),
                "signedBy" to (p.verification as? Verification.Verified)?.keyId, "developerInstall" to p.developerInstall,
                "settings" to p.settings.filterKeys { k -> p.manifest.settings.firstOrNull { it.key == k }?.type != SettingType.SECRET },
            )
        },
    ))

    companion object { const val MAX_DEFECTS = 200 }
}
