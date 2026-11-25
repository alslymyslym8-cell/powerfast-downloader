package com.powerfast.torrent.r2

import java.net.URI
import java.net.URLEncoder
import java.util.Locale

/*
 * R2a torrent extras (pure rules, JVM-tested; the libtorrent session is not touched here).
 * The engine applies them through the hooks listed in docs/coverage/R2A_COVERAGE.md.
 */

/** A-0295 add by bare info-hash: 40 hex (v1), 32 base32 (v1) or 64 hex (v2) typed or pasted without "magnet:". */
object BareInfoHash {
    enum class Kind { V1_HEX, V1_BASE32, V2_HEX }

    private const val B32 = "abcdefghijklmnopqrstuvwxyz234567"

    fun kind(text: String): Kind? {
        val s = text.trim()
        return when {
            s.length == 40 && s.all { Character.digit(it, 16) >= 0 } -> Kind.V1_HEX
            s.length == 64 && s.all { Character.digit(it, 16) >= 0 } -> Kind.V2_HEX
            s.length == 32 && s.lowercase(Locale.ROOT).all { it in B32 } -> Kind.V1_BASE32
            else -> null
        }
    }

    /** The v1 hash as 40 lower-case hex chars, or null. */
    fun v1Hex(text: String): String? = when (kind(text)) {
        Kind.V1_HEX -> text.trim().lowercase(Locale.ROOT)
        Kind.V1_BASE32 -> {
            val s = text.trim().lowercase(Locale.ROOT)
            val out = StringBuilder()
            var buffer = 0L
            var bits = 0
            for (c in s) {
                buffer = (buffer shl 5) or B32.indexOf(c).toLong()
                bits += 5
                while (bits >= 8) {
                    bits -= 8
                    out.append("%02x".format(((buffer shr bits) and 0xff).toInt()))
                }
            }
            out.toString()
        }
        else -> null
    }

    /** A magnet link for the hash, with optional trackers (A-0316 defaults are added by the caller) and a display name. */
    fun toMagnet(text: String, trackers: List<String> = emptyList(), name: String? = null): String? {
        val k = kind(text) ?: return null
        val xt = if (k == Kind.V2_HEX) "urn:btmh:1220" + text.trim().lowercase(Locale.ROOT) else "urn:btih:" + v1Hex(text)
        val sb = StringBuilder("magnet:?xt=").append(xt)
        if (!name.isNullOrBlank()) sb.append("&dn=").append(enc(name))
        for (t in trackers) sb.append("&tr=").append(enc(t))
        return sb.toString()
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8").replace("+", "%20")
}

/** A-0297 magnet metadata options and A-0551 stop after metadata. */
data class MagnetOptions(
    val metadataTimeoutSeconds: Int = 120,
    /** Keep the fetched metadata as a .torrent file (A-0365 archive). */
    val saveMetadata: Boolean = true,
    /** Stop after metadata so files can be chosen before any payload arrives. */
    val pauseAfterMetadata: Boolean = false,
    /** Use DHT / PEX to find peers for the metadata even when the user turned them off for payload? Never for private links. */
    val metadataOnlyDhtBootstrap: Boolean = false,
) {
    fun normalized(): MagnetOptions = copy(metadataTimeoutSeconds = metadataTimeoutSeconds.coerceIn(15, 3600))
}

/** A-0296 auto-follow a downloaded .torrent, A-0365 .torrent archiving. */
object TorrentFiles {
    enum class Follow { ADD_AND_START, ADD_PAUSED, ASK, IGNORE }

    /** True for content that is a bencoded torrent: a dictionary whose text has an "info" key early on. */
    fun looksLikeTorrent(fileName: String?, mimeType: String?, head: ByteArray): Boolean {
        val byName = fileName?.lowercase(Locale.ROOT)?.endsWith(".torrent") == true
        val byMime = mimeType?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT) == "application/x-bittorrent"
        if (head.isEmpty() || head[0] != 'd'.code.toByte()) return false
        val s = String(head, 0, minOf(head.size, 2048), Charsets.ISO_8859_1)
        val keys = s.contains("4:info") || s.contains("8:announce") || s.contains("13:announce-list") || s.contains("5:nodes")
        return keys && (byName || byMime || s.contains("4:info"))
    }

    /** What happens when an HTTP download turns out to be a .torrent. Torrents switched off = never followed. */
    fun follow(setting: Follow, torrentsEnabled: Boolean, userStartedDownload: Boolean): Follow = when {
        !torrentsEnabled -> Follow.IGNORE
        setting == Follow.ADD_AND_START && !userStartedDownload -> Follow.ASK
        else -> setting
    }

    /** A-0365: archive file name "<name>.<id8>.torrent" (name sanitised; never a path). */
    fun archiveName(torrentName: String?, id: String): String {
        val base = (torrentName ?: "").map { if (it.isLetterOrDigit() || it in " ._-()[]") it else '_' }.joinToString("").trim(' ', '.').take(80).ifEmpty { "torrent" }
        return "$base.${id.take(8)}.torrent"
    }

    enum class ArchiveAction { COPY_TO_ARCHIVE, DELETE_SOURCE, KEEP_SOURCE }

    /** After a successful add from a file: copy to the archive (when on) and delete the source only if it came from the watch folder and the user asked. */
    fun afterAdd(archiveEnabled: Boolean, fromWatchFolder: Boolean, removeAddedFiles: Boolean): List<ArchiveAction> = buildList {
        if (archiveEnabled) add(ArchiveAction.COPY_TO_ARCHIVE)
        add(if (fromWatchFolder && removeAddedFiles) ArchiveAction.DELETE_SOURCE else ArchiveAction.KEEP_SOURCE)
    }
}

/**
 * Tracker rules: A-0314 tiers and UDP, A-0315 edit per torrent, A-0317 list from a URL / subscription,
 * ODM-0100 / ODM-0990 add trackers of a duplicate, A-0318 contact all, A-0320 timing, A-0321 external IP,
 * A-0300 private torrents (BEP 27: no DHT, PEX, LSD; trackers are never added or replaced).
 */
object TrackerEdits {
    private val SUPPORTED = setOf("http", "https", "udp")

    fun scheme(url: String): String = url.substringBefore("://", "").lowercase(Locale.ROOT)

    fun valid(url: String): Boolean {
        val u = url.trim()
        if (scheme(u) !in SUPPORTED) return false
        return try {
            val p = URI(u)
            !p.host.isNullOrEmpty() && (scheme(u) != "udp" || p.port > 0)
        } catch (_: Exception) {
            false
        }
    }

    /** Parses a tracker text: one URL per line, an empty line starts a new tier (the common "trackerslist" format). */
    fun parseTiers(text: String): List<List<String>> {
        val tiers = ArrayList<MutableList<String>>()
        var cur = ArrayList<String>()
        val seen = HashSet<String>()
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty()) {
                if (cur.isNotEmpty()) {
                    tiers += cur
                    cur = ArrayList()
                }
                continue
            }
            if (line.startsWith("#")) continue
            if (valid(line) && seen.add(key(line))) cur += line
        }
        if (cur.isNotEmpty()) tiers += cur
        return tiers
    }

    fun formatTiers(tiers: List<List<String>>): String = tiers.filter { it.isNotEmpty() }.joinToString("\n\n") { it.joinToString("\n") }

    private fun key(url: String) = url.trim().lowercase(Locale.ROOT).trimEnd('/')

    /**
     * Merges [added] tiers into [existing] (new tiers go after the existing ones; duplicates dropped).
     * A private torrent is returned unchanged.
     */
    fun merge(existing: List<List<String>>, added: List<List<String>>, isPrivate: Boolean, maxTrackers: Int = 200): List<List<String>> {
        if (isPrivate) return existing
        val seen = existing.flatten().map { key(it) }.toHashSet()
        val out = existing.map { it.toList() }.toMutableList()
        var count = seen.size
        for (tier in added) {
            val fresh = tier.filter { valid(it) && count < maxTrackers && seen.add(key(it)).also { ok -> if (ok) count++ } }
            if (fresh.isNotEmpty()) out += fresh
        }
        return out
    }

    /** A-0315: replace the whole list (public torrents only); invalid lines are dropped, never an empty result by accident. */
    fun replace(existing: List<List<String>>, newText: String, isPrivate: Boolean): List<List<String>> =
        if (isPrivate) existing else parseTiers(newText)

    enum class DuplicateAction { MERGE_TRACKERS, ASK, IGNORE }

    /** ODM-0100 / ODM-0990: the same info-hash is added again with other trackers. */
    fun onDuplicate(autoAdd: Boolean, askEnabled: Boolean, isPrivate: Boolean, newTrackers: List<String>, existing: List<List<String>>): DuplicateAction {
        if (isPrivate) return DuplicateAction.IGNORE
        val have = existing.flatten().map { key(it) }.toSet()
        if (newTrackers.none { valid(it) && key(it) !in have }) return DuplicateAction.IGNORE
        return if (autoAdd) DuplicateAction.MERGE_TRACKERS else if (askEnabled) DuplicateAction.ASK else DuplicateAction.IGNORE
    }

    /** A-0317 subscription: when the list at the URL is fetched again. https only; at most once an hour. */
    data class Subscription(val url: String, val refreshHours: Int = 24, val lastFetchedMillis: Long = 0, val etag: String? = null)

    fun subscriptionUrlOk(url: String): Boolean = url.trim().startsWith("https://") && runCatching { !URI(url.trim()).host.isNullOrEmpty() }.getOrDefault(false)

    fun subscriptionDue(s: Subscription, nowMillis: Long): Boolean =
        subscriptionUrlOk(s.url) && nowMillis - s.lastFetchedMillis >= s.refreshHours.coerceIn(1, 24 * 30) * 3_600_000L

    /** The fetched body becomes default trackers; a body that is HTML or has no valid tracker is rejected (the old list stays). */
    fun fromSubscriptionBody(body: String, maxBytes: Int = 512 * 1024): List<String>? {
        if (body.length > maxBytes) return null
        val t = body.trimStart()
        if (t.startsWith("<")) return null
        return parseTiers(body).flatten().takeIf { it.isNotEmpty() }
    }
}
