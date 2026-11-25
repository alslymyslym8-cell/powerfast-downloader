package com.powerfast.plugins

import com.powerfast.discovery.util.Json
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.UrlSafety
import java.io.ByteArrayInputStream
import java.security.Signature
import java.util.Base64

/** One plug-in offered by a catalogue (B-0669 in-app store, X-0011 update manager). */
data class CatalogueEntry(
    val id: String,
    val names: Map<String, String>,
    val version: SemVer,
    val apiVersion: Int,
    val kind: String,
    val url: String,
    val sha256: String,
    val sizeBytes: Long,
    val summary: Map<String, String>,
    val broken: Boolean,
)

data class Catalogue(val generatedAt: Long, val entries: List<CatalogueEntry>, val blocked: List<Pair<String, String?>>)

data class UpdateOffer(val entry: CatalogueEntry, val installed: SemVer)

/**
 * A catalogue is a JSON index plus a detached ECDSA signature made with a catalogue key from the trust
 * store. The index is data; packages it points to are verified again on install (publisher signature
 * and the SHA-256 the index names).
 */
object CatalogueClient {
    const val MAX_INDEX_BYTES = 2 shl 20

    fun parseVerified(indexJson: ByteArray, signatureBase64: String, keyId: String, trust: TrustStore): Catalogue {
        val key = trust.get(keyId) ?: throw PackageException("untrusted-catalogue", "catalogue key '$keyId' is not trusted")
        val ok = try {
            val v = Signature.getInstance("SHA256withECDSA"); v.initVerify(key); v.update(indexJson)
            v.verify(Base64.getDecoder().decode(signatureBase64.trim()))
        } catch (e: Exception) { false }
        if (!ok) throw PackageException("bad-signature", "catalogue signature does not match")
        return parse(String(indexJson, Charsets.UTF_8))
    }

    fun parse(json: String): Catalogue {
        val root = try { Json.parse(json) as? Map<*, *> } catch (e: Exception) { null } ?: throw PackageException("bad-catalogue", "catalogue is not a JSON object")
        fun strMap(v: Any?): Map<String, String> = when (v) {
            is String -> mapOf("en" to v)
            is Map<*, *> -> v.entries.filter { it.key is String && it.value is String }.associate { it.key as String to it.value as String }
            else -> emptyMap()
        }
        val entries = (root["plugins"] as? List<*>).orEmpty().mapNotNull { e ->
            val m = e as? Map<*, *> ?: return@mapNotNull null
            val version = SemVer.parse(m["version"] as? String ?: "") ?: return@mapNotNull null
            val url = m["url"] as? String ?: return@mapNotNull null
            val sha = (m["sha256"] as? String)?.lowercase()?.takeIf { it.matches(Regex("^[0-9a-f]{64}$")) } ?: return@mapNotNull null
            if (UrlSafety.check(url) !is UrlSafety.Verdict.Allowed) return@mapNotNull null
            CatalogueEntry(m["id"] as? String ?: return@mapNotNull null, strMap(m["name"]), version, (m["apiVersion"] as? Long)?.toInt() ?: 1,
                m["kind"] as? String ?: "", url, sha, m["size"] as? Long ?: -1, strMap(m["summary"]), m["broken"] == true)
        }
        val blocked = (root["blocked"] as? List<*>).orEmpty().mapNotNull { b ->
            val m = b as? Map<*, *> ?: return@mapNotNull null
            (m["id"] as? String ?: return@mapNotNull null) to (m["version"] as? String)
        }
        return Catalogue(root["generatedAt"] as? Long ?: 0, entries, blocked)
    }

    /** Updates for installed plug-ins: newer, loadable by this host, not pinned, not marked broken. */
    fun updates(catalogue: Catalogue, registry: PluginRegistry): List<UpdateOffer> = registry.all().mapNotNull { p ->
        if (p.pinnedVersion != null) return@mapNotNull null
        val best = catalogue.entries.filter { it.id == p.manifest.id && !it.broken && it.apiVersion in PLUGIN_API_MIN_VERSION..PLUGIN_API_VERSION }
            .maxByOrNull { it.version } ?: return@mapNotNull null
        if (best.version > p.manifest.version) UpdateOffer(best, p.manifest.version) else null
    }

    /** Copies the catalogue's block entries into the registry's block list and applies them. */
    fun applyBlocks(catalogue: Catalogue, registry: PluginRegistry): List<String> {
        catalogue.blocked.forEach { (id, v) -> if (v == null) registry.blacklist.blockId(id) else registry.blacklist.blockVersion(id, v) }
        return registry.applyBlacklist()
    }

    /** Downloads a package, checks size and SHA-256 against the index, then parses it (still unverified). */
    fun download(entry: CatalogueEntry, http: HttpFetcher): PluginPackage {
        val r = http.fetch(HttpRequest.get(entry.url))
        if (!r.isSuccess) throw PackageException("download-failed", "HTTP ${r.status}")
        if (r.body.size > PluginPackage.MAX_TOTAL_BYTES) throw PackageException("too-large", "package is too large")
        if (PackageVerifier.sha256Hex(r.body) != entry.sha256) throw PackageException("hash-mismatch", "package does not match the catalogue hash")
        return PluginPackage.read(ByteArrayInputStream(r.body))
    }

    /**
     * Update manager pass (X-0011, B-0690): installs every update that needs no new consent and
     * returns the rest for the user to review.
     */
    fun applySilentUpdates(catalogue: Catalogue, registry: PluginRegistry, http: HttpFetcher): Map<String, InstallResult> {
        val out = LinkedHashMap<String, InstallResult>()
        for (offer in updates(catalogue, registry)) {
            out[offer.entry.id] = try { registry.install(download(offer.entry, http), consentGiven = false) }
            catch (e: PackageException) { InstallResult.Refused(e.code, e.message ?: "") }
            catch (e: java.io.IOException) { InstallResult.Refused("download-failed", "network error") }
        }
        return out
    }
}
