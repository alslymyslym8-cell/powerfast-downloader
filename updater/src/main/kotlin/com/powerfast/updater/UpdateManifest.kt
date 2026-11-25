package com.powerfast.updater

/**
 * Update manifest (ADR-015). JSON, served over TLS. Format, schema 1:
 *
 * ```json
 * {
 *   "schema": 1,
 *   "package": "com.powerfast.downloader",
 *   "halt": false,
 *   "downloadPage": "https://example.org/download",
 *   "releases": [
 *     {
 *       "channel": "stable",
 *       "versionCode": 12,
 *       "versionName": "0.4.0",
 *       "minSdk": 26,
 *       "apk": { "url": "https://…/powerfast-0.4.0.apk", "mirrors": ["https://…"], "size": 18345012,
 *                "sha256": "<64 hex>" },
 *       "signingCertSha256": ["<64 hex, colons allowed>"],
 *       "rolloutPercent": 100,
 *       "halt": false,
 *       "publishedAt": "2026-11-25T10:00:00Z",
 *       "changelog": { "ar": "…", "en": "…" }
 *     }
 *   ]
 * }
 * ```
 *
 * A single release may also be written flat at the root (the root object then carries `versionCode`,
 * `apk`, …). Unknown fields are ignored. A release entry that fails validation is skipped and listed in
 * [UpdateManifest.rejected]; it is never offered.
 */
data class ApkAsset(
    val url: String,
    val mirrors: List<String>,
    val sizeBytes: Long,
    /** Lower-case hex, 64 characters. */
    val sha256: String,
) {
    val allUrls: List<String> get() = listOf(url) + mirrors
}

data class UpdateRelease(
    val versionCode: Long,
    val versionName: String,
    val channel: String,
    val minSdk: Int,
    val apk: ApkAsset,
    /** Optional pins: when not empty, the APK's signer must also be one of these (normalised hex). */
    val signingCertSha256: List<String>,
    val rolloutPercent: Int,
    val halted: Boolean,
    /** Language tag ("ar", "en") to text. */
    val changelog: Map<String, String>,
    val publishedAt: String?,
) {
    /** Change list for [language] ("ar", "en-GB"…); falls back to Arabic, English, then any. */
    fun changelogFor(language: String): String {
        val base = language.lowercase().substringBefore('-').substringBefore('_')
        return changelog[base] ?: changelog["ar"] ?: changelog["en"] ?: changelog.values.firstOrNull() ?: ""
    }
}

data class UpdateManifest(
    val schema: Int,
    val packageName: String?,
    val halted: Boolean,
    val downloadPage: String?,
    val releases: List<UpdateRelease>,
    /** Human-readable reasons for release entries that were skipped. */
    val rejected: List<String> = emptyList(),
)

class ManifestException(val reason: Reason, message: String) : Exception(message) {
    enum class Reason { NOT_JSON, NOT_AN_OBJECT, UNSUPPORTED_SCHEMA, NO_VALID_RELEASE }
}

object ManifestParser {
    const val SUPPORTED_SCHEMA = 1
    private val HEX64 = Regex("^[0-9a-f]{64}$")
    private val CHANNEL = Regex("^[a-z0-9_-]{1,32}$")

    @Throws(ManifestException::class)
    fun parse(text: String): UpdateManifest {
        val root = try {
            MiniJson.parse(text.removePrefix("﻿"))
        } catch (e: MiniJson.JsonException) {
            throw ManifestException(ManifestException.Reason.NOT_JSON, e.message ?: "not JSON")
        }
        val obj = root as? Map<*, *> ?: throw ManifestException(ManifestException.Reason.NOT_AN_OBJECT, "root is not an object")
        val schema = (obj["schema"] as? Long)?.toInt() ?: 1
        if (schema < 1 || schema > SUPPORTED_SCHEMA) {
            throw ManifestException(ManifestException.Reason.UNSUPPORTED_SCHEMA, "schema $schema")
        }
        val rawReleases: List<Any?> = when {
            obj["releases"] is List<*> -> obj["releases"] as List<Any?>
            obj.containsKey("versionCode") -> listOf(obj)
            else -> emptyList()
        }
        val ok = ArrayList<UpdateRelease>()
        val rejected = ArrayList<String>()
        rawReleases.forEachIndexed { index, raw ->
            try {
                ok.add(release(raw))
            } catch (e: IllegalArgumentException) {
                rejected.add("releases[$index]: ${e.message}")
            }
        }
        if (ok.isEmpty() && rawReleases.isNotEmpty()) {
            throw ManifestException(ManifestException.Reason.NO_VALID_RELEASE, rejected.joinToString("; "))
        }
        return UpdateManifest(
            schema = schema,
            packageName = (obj["package"] as? String)?.takeIf { it.isNotBlank() },
            halted = obj["halt"] == true,
            downloadPage = (obj["downloadPage"] as? String)?.takeIf { isHttps(it) },
            releases = ok,
            rejected = rejected,
        )
    }

    private fun release(raw: Any?): UpdateRelease {
        val o = raw as? Map<*, *> ?: throw IllegalArgumentException("not an object")
        val versionCode = o["versionCode"] as? Long ?: throw IllegalArgumentException("versionCode missing or not an integer")
        require(versionCode > 0) { "versionCode must be positive" }
        val versionName = (o["versionName"] as? String)?.trim().orEmpty()
        require(versionName.isNotEmpty() && versionName.length <= 64) { "versionName missing" }
        val channel = ((o["channel"] as? String) ?: "stable").lowercase()
        require(CHANNEL.matches(channel)) { "bad channel" }
        val minSdk = ((o["minSdk"] as? Long) ?: 1L)
        require(minSdk in 1..10_000) { "bad minSdk" }
        val apkObj = o["apk"] as? Map<*, *> ?: throw IllegalArgumentException("apk missing")
        val url = apkObj["url"] as? String ?: throw IllegalArgumentException("apk.url missing")
        require(isHttps(url)) { "apk.url must be https" }
        val mirrors = (apkObj["mirrors"] as? List<*>).orEmpty().filterIsInstance<String>().filter { isHttps(it) }
        val size = apkObj["size"] as? Long ?: throw IllegalArgumentException("apk.size missing")
        require(size in 1..MAX_APK_BYTES) { "apk.size out of range" }
        val sha = Fingerprints.normalize(apkObj["sha256"] as? String)
            ?: throw IllegalArgumentException("apk.sha256 must be 64 hex characters")
        require(HEX64.matches(sha))
        val pinsRaw = when (val p = o["signingCertSha256"]) {
            null -> emptyList()
            is String -> listOf(p)
            is List<*> -> p
            else -> throw IllegalArgumentException("signingCertSha256 must be a string or a list")
        }
        val pins = pinsRaw.map {
            Fingerprints.normalize(it as? String) ?: throw IllegalArgumentException("bad signingCertSha256 entry")
        }
        val rollout = (o["rolloutPercent"] as? Long) ?: (o["rollout"] as? Long) ?: 100L
        require(rollout in 0..100) { "rolloutPercent must be 0..100" }
        val changelog = LinkedHashMap<String, String>()
        when (val c = o["changelog"]) {
            is Map<*, *> -> c.forEach { (k, v) -> if (k is String && v is String && v.isNotBlank()) changelog[k.lowercase()] = v }
            is String -> if (c.isNotBlank()) changelog["en"] = c
        }
        return UpdateRelease(
            versionCode = versionCode,
            versionName = versionName,
            channel = channel,
            minSdk = minSdk.toInt(),
            apk = ApkAsset(url, mirrors, size, sha),
            signingCertSha256 = pins,
            rolloutPercent = rollout.toInt(),
            halted = o["halt"] == true,
            changelog = changelog,
            publishedAt = o["publishedAt"] as? String,
        )
    }

    /** Only absolute https URLs with a host are accepted anywhere in a manifest (NFR-SAF-02). */
    fun isHttps(url: String?): Boolean {
        if (url == null || url.length > 2048) return false
        if (!url.startsWith("https://", ignoreCase = true)) return false
        val rest = url.substring(8)
        val host = rest.substringBefore('/').substringBefore('?').substringBefore('#')
        if (host.isEmpty() || host.contains('@') || host.any { it.isWhitespace() }) return false
        return url.none { it < ' ' }
    }

    const val MAX_APK_BYTES = 1L shl 31 // 2 GiB: far above any real APK; guards absurd values
}
