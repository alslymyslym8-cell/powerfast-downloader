package com.powerfast.torrent.logic

import com.powerfast.torrent.AddTorrentOptions
import com.powerfast.torrent.SeedingOverride
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale

/**
 * Site profile for torrents (A-0391): defaults for torrents whose tracker is on [hostPattern]
 * ("tracker.example.org", or "*.example.org" for the domain and all its subdomains). Null = no opinion;
 * what the user chose in the add dialog always wins over a profile.
 */
data class TorrentSiteProfile(
    val name: String,
    val hostPattern: String,
    val downloadLimit: Long? = null,
    val uploadLimit: Long? = null,
    val seed: Boolean? = null,
    val ratioLimit: Double? = null,
    val timeLimitMinutes: Int? = null,
    val sequential: Boolean? = null,
)

object SiteProfiles {
    /** Lower-case host of a tracker URL (http, https, udp); null when it has none. */
    fun hostOf(trackerUrl: String): String? = try {
        URI(trackerUrl.trim()).host?.lowercase(Locale.ROOT)?.trimEnd('.')?.takeIf { it.isNotEmpty() }
    } catch (e: Exception) {
        null
    }

    /** Trims, lower-cases and drops a scheme, path or port typed by mistake. Empty = not usable. */
    fun normalisePattern(raw: String): String {
        var p = raw.trim().lowercase(Locale.ROOT)
        if ("://" in p) p = p.substringAfter("://")
        p = p.substringBefore('/').substringBefore(':').trimEnd('.')
        val body = p.removePrefix("*.")
        val ok = body.isNotEmpty() && body.all { it.isLetterOrDigit() || it == '.' || it == '-' } && !body.startsWith('.') && ".." !in body
        return if (ok) p else ""
    }

    fun matches(pattern: String, host: String): Boolean {
        val p = normalisePattern(pattern)
        val h = host.lowercase(Locale.ROOT).trimEnd('.')
        if (p.isEmpty() || h.isEmpty()) return false
        return if (p.startsWith("*.")) {
            val domain = p.removePrefix("*.")
            h == domain || h.endsWith(".$domain")
        } else {
            h == p
        }
    }

    /** The first profile (list order) that matches any tracker of the torrent (tracker order). */
    fun find(profiles: List<TorrentSiteProfile>, trackers: List<String>): TorrentSiteProfile? {
        val hosts = trackers.mapNotNull { hostOf(it) }.distinct()
        if (hosts.isEmpty()) return null
        return profiles.firstOrNull { p -> hosts.any { matches(p.hostPattern, it) } }
    }

    /** Fills only what the user left open in [options]. */
    fun apply(profile: TorrentSiteProfile?, options: AddTorrentOptions): AddTorrentOptions {
        if (profile == null) return options
        val hasSeeding = profile.seed != null || profile.ratioLimit != null || profile.timeLimitMinutes != null
        val seeding = options.seeding ?: if (hasSeeding) {
            SeedingOverride(seed = profile.seed, ratioLimit = profile.ratioLimit, timeLimitMinutes = profile.timeLimitMinutes)
        } else {
            null
        }
        return options.copy(
            sequential = options.sequential ?: profile.sequential,
            seeding = seeding,
            downloadLimit = options.downloadLimit ?: profile.downloadLimit?.takeIf { it > 0 },
            uploadLimit = options.uploadLimit ?: profile.uploadLimit?.takeIf { it > 0 },
        )
    }

    // ---- storage text: one profile per line, fields joined by '&' as key=value (URL-encoded) ----

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
    private fun dec(s: String) = URLDecoder.decode(s, "UTF-8")

    fun encode(profiles: List<TorrentSiteProfile>): String = profiles.joinToString("\n") { p ->
        listOfNotNull(
            "name=" + enc(p.name),
            "host=" + enc(p.hostPattern),
            p.downloadLimit?.let { "down=$it" },
            p.uploadLimit?.let { "up=$it" },
            p.seed?.let { "seed=$it" },
            p.ratioLimit?.let { "ratio=$it" },
            p.timeLimitMinutes?.let { "time=$it" },
            p.sequential?.let { "seq=$it" },
        ).joinToString("&")
    }

    /** Broken lines are skipped; a profile without a usable host pattern is dropped. */
    fun decode(text: String?): List<TorrentSiteProfile> {
        if (text.isNullOrBlank()) return emptyList()
        val out = ArrayList<TorrentSiteProfile>()
        for (line in text.lines()) {
            if (line.isBlank()) continue
            try {
                val m = line.split('&').filter { '=' in it }.associate { it.substringBefore('=') to dec(it.substringAfter('=')) }
                val host = normalisePattern(m["host"] ?: continue)
                if (host.isEmpty()) continue
                out += TorrentSiteProfile(
                    name = m["name"]?.takeIf { it.isNotBlank() } ?: host,
                    hostPattern = host,
                    downloadLimit = m["down"]?.toLongOrNull(),
                    uploadLimit = m["up"]?.toLongOrNull(),
                    seed = m["seed"]?.toBooleanStrictOrNull(),
                    ratioLimit = m["ratio"]?.toDoubleOrNull(),
                    timeLimitMinutes = m["time"]?.toIntOrNull(),
                    sequential = m["seq"]?.toBooleanStrictOrNull(),
                )
            } catch (e: Exception) {
                // skip the line
            }
        }
        return out
    }
}
