package com.powerfast.drmlab

import com.powerfast.discovery.util.Json
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object LabSystems {
    /** DASH-IF Clear Key and the W3C common PSSH system: the only systems the lab works with. */
    const val CLEAR_KEY = "e2719d58-a985-b3c9-781a-b030af78d30e"
    const val COMMON = "1077efec-c0b2-4d02-ace3-3c1e52e2fb4b"
    val ALLOWED = setOf(CLEAR_KEY, COMMON)
}

/**
 * Test keys the lab generated itself. Keys live in memory only: there is no way to import a key,
 * to write keys to disk, or to print them (toString shows key IDs only).
 */
class KeyVault(private val random: SecureRandom = SecureRandom()) {
    private val keys = LinkedHashMap<String, ByteArray>()

    /** Generates a new random content key and returns its key ID (hex). */
    @Synchronized fun generate(): String {
        val kid = ByteArray(16).also { random.nextBytes(it) }; val key = ByteArray(16).also { random.nextBytes(it) }
        keys[hex(kid)] = key
        return hex(kid)
    }
    @Synchronized fun contains(kidHex: String): Boolean = kidHex in keys
    @Synchronized internal fun key(kidHex: String): ByteArray? = keys[kidHex]?.copyOf()
    @Synchronized fun kids(): List<String> = keys.keys.toList()
    @Synchronized fun destroy() { keys.values.forEach { it.fill(0) }; keys.clear() }
    override fun toString(): String = "KeyVault(${keys.size} lab key(s))"
}

class LabSample(val iv: ByteArray, val data: ByteArray)
class LabContent(val init: ByteArray, val samples: List<LabSample>, val kidHex: String)

/**
 * Self-generated encrypted test media: project-made sample bytes encrypted with the 'cenc' scheme
 * (AES-128 CTR, 8-byte per-sample IV, full-sample encryption) under a key from the [KeyVault], with
 * a protected init skeleton carrying a Clear Key PSSH (v1, the KID) and a tenc box.
 */
class LabPackager(private val vault: KeyVault, private val random: SecureRandom = SecureRandom()) {
    fun packageClear(samples: List<ByteArray>, originalFormat: String = "avc1"): LabContent {
        val kid = vault.generate()
        val key = vault.key(kid)!!
        val kidBytes = unhex(kid)
        val init = BmffWriter.protectedInit(listOf(BmffWriter.pssh(LabSystems.CLEAR_KEY, listOf(kidBytes)), BmffWriter.pssh(LabSystems.COMMON, listOf(kidBytes))),
            BmffWriter.sinf(originalFormat, "cenc", BmffWriter.tenc(kidBytes, 8)))
        val out = samples.map { s -> val iv = ByteArray(8).also { random.nextBytes(it) }; LabSample(iv, ctr(key, iv, s)) }
        key.fill(0)
        return LabContent(init, out, kid)
    }

    companion object {
        internal fun ctr(key: ByteArray, iv8: ByteArray, data: ByteArray): ByteArray {
            val c = Cipher.getInstance("AES/CTR/NoPadding")
            c.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), IvParameterSpec(iv8 + ByteArray(8)))
            return c.doFinal(data)
        }
    }
}

/** A licence the simulator issued. Only the simulator can create one. */
class License internal constructor(internal val keys: Map<String, ByteArray>, val issuedAt: Long, val expiresAt: Long, val renewals: Int, val sessionId: String) {
    fun isValid(now: Long): Boolean = now < expiresAt
    override fun toString(): String = "License(session=$sessionId, ${keys.size} key(s), expiresAt=$expiresAt)"
}

data class LicensePolicy(val durationSeconds: Long = 60, val maxRenewals: Int = 2)

/**
 * Licence-server SIMULATOR for the lab's own keys, speaking the W3C Clear Key JSON format:
 * request {"kids":["<base64url>"],"type":"temporary"} → answer {"keys":[{"kty":"oct","kid":…,"k":…}],"type":"temporary"}.
 * It answers only for key IDs in its [KeyVault]. It is not a client of any real licence server and
 * cannot produce keys for content the lab did not package.
 */
class LicenseServerSimulator(private val vault: KeyVault, private val policy: LicensePolicy = LicensePolicy(), private val now: () -> Long = { System.currentTimeMillis() / 1000 }) {
    private val sessions = HashMap<String, License>()
    private var counter = 0
    val log = ArrayList<String>()

    private fun b64(b: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(b)

    /** Parses a Clear Key request; returns the key IDs as hex. */
    fun parseRequest(json: String): List<String> {
        val m = try { Json.parse(json) as? Map<*, *> } catch (e: Exception) { null } ?: throw LabException("bad-request", "licence request is not a JSON object")
        if (m["type"] != null && m["type"] != "temporary") throw LabException("bad-request", "only temporary sessions are simulated")
        val kids = (m["kids"] as? List<*>)?.takeIf { it.isNotEmpty() && it.size <= 32 } ?: throw LabException("bad-request", "licence request has no kids")
        return kids.map { k ->
            val b = try { Base64.getUrlDecoder().decode(k as? String ?: "") } catch (e: IllegalArgumentException) { ByteArray(0) }
            if (b.size != 16) throw LabException("bad-request", "a key ID must be 16 bytes")
            hex(b)
        }
    }

    @Synchronized
    fun issue(requestJson: String): License {
        val kids = parseRequest(requestJson)
        val unknown = kids.filter { !vault.contains(it) }
        if (unknown.isNotEmpty()) { log += "refused: ${unknown.size} unknown key ID(s)"; throw LabException("unknown-kid", "this simulator only serves keys the lab generated") }
        val t = now()
        val lic = License(kids.associateWith { vault.key(it)!! }, t, t + policy.durationSeconds, 0, "lab-${++counter}")
        sessions[lic.sessionId] = lic
        log += "issued ${lic.sessionId} for ${kids.size} key(s)"
        return lic
    }

    @Synchronized
    fun renew(license: License): License {
        val current = sessions[license.sessionId] ?: throw LabException("unknown-session", "no such licence session")
        if (current.renewals >= policy.maxRenewals) { log += "renewal refused for ${license.sessionId}"; throw LabException("renewal-refused", "the licence cannot be renewed again") }
        val t = now()
        val lic = License(current.keys, t, t + policy.durationSeconds, current.renewals + 1, current.sessionId)
        sessions[lic.sessionId] = lic
        log += "renewed ${lic.sessionId} (${lic.renewals})"
        return lic
    }

    /** The W3C JSON answer for a licence (what an EME Clear Key CDM consumes in a lab player). */
    fun toJson(license: License): String = Json.write(mapOf("keys" to license.keys.map { (kid, k) -> mapOf("kty" to "oct", "kid" to b64(unhex(kid)), "k" to b64(k)) }, "type" to "temporary"), indent = false)

    /** HTTP-shaped entry point: body in, (status, body) out. Used by the loopback server and by tests. */
    fun handleHttp(method: String, path: String, body: String): Pair<Int, String> {
        if (method != "POST" || path != "/license") return 404 to "{\"error\":\"not-found\"}"
        return try { 200 to toJson(issue(body)) } catch (e: LabException) { (if (e.code == "unknown-kid") 403 else 400) to "{\"error\":\"${e.code}\"}" }
    }
}

enum class PlaybackState { PLAYED, STOPPED_LICENSE_EXPIRED, STOPPED_RENEWAL_REFUSED }
data class PlaybackResult(val state: PlaybackState, val samplesPlayed: Int, val output: List<ByteArray>, val diagnostics: List<String>)

/**
 * Lab "player": decrypts lab content with a licence from the simulator and checks licence validity
 * before every sample, renewing when it has expired. It refuses any content whose protection metadata
 * names a system other than Clear Key, and any key ID the licence does not cover.
 */
class LabPlayer(private val server: LicenseServerSimulator, private val now: () -> Long) {
    fun buildRequest(content: LabContent): String {
        val meta = ProtectionInspector.inspect(content.init)
        val foreign = meta.systemIds - LabSystems.ALLOWED
        if (foreign.isNotEmpty()) throw LabException("commercial-drm", "content signals ${meta.pssh.first { it.systemId in foreign }.systemName ?: foreign.first()}: the lab handles Clear Key test content only")
        val scheme = meta.schemes.singleOrNull()
        if (scheme != "cenc") throw LabException("unsupported-scheme", "the lab player handles the 'cenc' scheme only (found ${scheme ?: "none"})")
        val kid = meta.tenc.singleOrNull()?.defaultKid?.replace("-", "") ?: throw LabException("no-tenc", "no track encryption box")
        return Json.write(mapOf("kids" to listOf(Base64.getUrlEncoder().withoutPadding().encodeToString(unhex(kid))), "type" to "temporary"), indent = false)
    }

    fun play(content: LabContent, autoRenew: Boolean = true): PlaybackResult {
        var license = server.issue(buildRequest(content))
        val diag = ArrayList<String>()
        val out = ArrayList<ByteArray>()
        for ((i, s) in content.samples.withIndex()) {
            if (!license.isValid(now())) {
                if (!autoRenew) { diag += "licence expired at sample $i"; return PlaybackResult(PlaybackState.STOPPED_LICENSE_EXPIRED, i, out, diag) }
                license = try { server.renew(license).also { diag += "licence renewed at sample $i" } } catch (e: LabException) {
                    diag += "licence expired at sample $i and renewal was refused"
                    return PlaybackResult(PlaybackState.STOPPED_RENEWAL_REFUSED, i, out, diag)
                }
            }
            val key = license.keys[content.kidHex] ?: throw LabException("no-key", "the licence does not cover this key ID")
            out += LabPackager.ctr(key, s.iv, s.data)
        }
        return PlaybackResult(PlaybackState.PLAYED, content.samples.size, out, diag)
    }
}
