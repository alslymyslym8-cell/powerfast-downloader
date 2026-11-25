package com.powerfast.torrent.r2

/**
 * R2a torrent settings beyond the R1b set. [toLibtorrent] gives libtorrent `settings_pack` names → values
 * (the engine applies them by name); every value is clamped. Keys were checked against libtorrent 2.0 names.
 */
data class TorrentTuning(
    // A-0307 DHT tuning
    val dhtBootstrapNodes: List<String> = listOf("dht.libtorrent.org:25401", "router.bittorrent.com:6881", "dht.transmissionbt.com:6881"),
    val dhtUploadRateLimit: Int = 8_000,
    val dhtAnnounceIntervalSeconds: Int = 15 * 60,
    val dhtMaxPeersReply: Int = 100,
    // A-0318 / A-0320 / A-0321 trackers
    val announceToAllTrackers: Boolean = false,
    val announceToAllTiers: Boolean = false,
    val trackerCompletionTimeoutSeconds: Int = 30,
    val trackerReceiveTimeoutSeconds: Int = 10,
    val stopTrackerTimeoutSeconds: Int = 5,
    val minAnnounceIntervalSeconds: Int = 5 * 60,
    val maxFailedTrackerRetries: Int = 0,
    /** A-0321: IP reported to trackers (`&ip=`); empty = let the tracker see the socket address. Ignored with a proxy or anonymous mode. */
    val announceIp: String = "",
    // A-0339 peer-request speed threshold
    val peerTurnoverPercent: Int = 4,
    val peerTurnoverIntervalSeconds: Int = 300,
    val inactivityTimeoutSeconds: Int = 600,
    /** Peers slower than this (bytes/s) are dropped first when the limit is reached; 0 = off. */
    val minPeerDownloadRate: Int = 0,
    // A-0341 QoS / ToS / DSCP
    val peerDscp: Int = 0x04,
    // A-0368 max open files, A-0355 pre-allocation, A-0353 verification
    val maxOpenFiles: Int = 40,
    val preallocate: Boolean = false,
    val recheckOnCompletion: Boolean = false,
    val hashingThreads: Int = 1,
    // A-0384 seed / share mode
    val shareModeTarget: Int = 3,
    // A-0372 seeding detached from the download limit
    val seedsCountTowardDownloadLimit: Boolean = false,
    val dontCountSlowTorrents: Boolean = true,
    // A-0348
    val prioritizeFirstLastPieces: Boolean = false,
) {
    fun normalized(): TorrentTuning = copy(
        dhtBootstrapNodes = dhtBootstrapNodes.map { it.trim() }.filter { NODE.matches(it) }.distinct().take(16),
        dhtUploadRateLimit = dhtUploadRateLimit.coerceIn(1_000, 1_000_000),
        dhtAnnounceIntervalSeconds = dhtAnnounceIntervalSeconds.coerceIn(60, 3600),
        dhtMaxPeersReply = dhtMaxPeersReply.coerceIn(10, 500),
        trackerCompletionTimeoutSeconds = trackerCompletionTimeoutSeconds.coerceIn(5, 300),
        trackerReceiveTimeoutSeconds = trackerReceiveTimeoutSeconds.coerceIn(2, 120),
        stopTrackerTimeoutSeconds = stopTrackerTimeoutSeconds.coerceIn(0, 60),
        minAnnounceIntervalSeconds = minAnnounceIntervalSeconds.coerceIn(60, 3600),
        maxFailedTrackerRetries = maxFailedTrackerRetries.coerceIn(0, 255),
        announceIp = announceIp.trim().takeIf { IP.matches(it) } ?: "",
        peerTurnoverPercent = peerTurnoverPercent.coerceIn(0, 50),
        peerTurnoverIntervalSeconds = peerTurnoverIntervalSeconds.coerceIn(30, 3600),
        inactivityTimeoutSeconds = inactivityTimeoutSeconds.coerceIn(30, 3600),
        minPeerDownloadRate = minPeerDownloadRate.coerceIn(0, 10_000_000),
        peerDscp = peerDscp.coerceIn(0, 63),
        maxOpenFiles = maxOpenFiles.coerceIn(5, 500),
        hashingThreads = hashingThreads.coerceIn(1, 4),
        shareModeTarget = shareModeTarget.coerceIn(1, 20),
    )

    /**
     * settings_pack names → values. [proxied] or [anonymous]: the announce IP is never sent and DHT bootstrap
     * nodes are left empty when the caller disabled DHT ([dhtEnabled] false).
     */
    fun toLibtorrent(dhtEnabled: Boolean, proxied: Boolean, anonymous: Boolean): Map<String, Any> {
        val n = normalized()
        val m = LinkedHashMap<String, Any>()
        m["dht_bootstrap_nodes"] = if (dhtEnabled) n.dhtBootstrapNodes.joinToString(",") else ""
        m["dht_upload_rate_limit"] = n.dhtUploadRateLimit
        m["dht_announce_interval"] = n.dhtAnnounceIntervalSeconds
        m["dht_max_peers_reply"] = n.dhtMaxPeersReply
        m["announce_to_all_trackers"] = n.announceToAllTrackers
        m["announce_to_all_tiers"] = n.announceToAllTiers
        m["tracker_completion_timeout"] = n.trackerCompletionTimeoutSeconds
        m["tracker_receive_timeout"] = n.trackerReceiveTimeoutSeconds
        m["stop_tracker_timeout"] = n.stopTrackerTimeoutSeconds
        m["min_announce_interval"] = n.minAnnounceIntervalSeconds
        m["announce_ip"] = if (proxied || anonymous) "" else n.announceIp
        m["peer_turnover"] = n.peerTurnoverPercent
        m["peer_turnover_interval"] = n.peerTurnoverIntervalSeconds
        m["inactivity_timeout"] = n.inactivityTimeoutSeconds
        m["peer_dscp"] = n.peerDscp
        m["file_pool_size"] = n.maxOpenFiles
        m["hashing_threads"] = n.hashingThreads
        m["share_mode_target"] = n.shareModeTarget
        m["dont_count_slow_torrents"] = n.dontCountSlowTorrents
        return m
    }

    private companion object {
        val NODE = Regex("^[A-Za-z0-9.\\-]{1,253}:\\d{1,5}$")
        val IP = Regex("^(\\d{1,3}\\.){3}\\d{1,3}$|^[0-9A-Fa-f:]{2,39}$")
    }
}

/** A-0300 private torrents (BEP 27). */
object PrivateTorrents {
    data class Discovery(val dht: Boolean, val pex: Boolean, val lsd: Boolean, val addDefaultTrackers: Boolean, val editTrackers: Boolean)

    fun discovery(isPrivate: Boolean, dht: Boolean, pex: Boolean, lsd: Boolean, addDefaultTrackers: Boolean): Discovery =
        if (isPrivate) Discovery(false, false, false, false, false) else Discovery(dht, pex, lsd, addDefaultTrackers, true)
}

/** A-0299 BitTorrent v2 / hybrid (BEP 52): what the UI and the store may assume about a torrent's hashes. */
object V2Rules {
    enum class Kind { V1, V2, HYBRID }

    fun kind(v1: String?, v2: String?): Kind? = when {
        v1 != null && v2 != null -> Kind.HYBRID
        v2 != null -> Kind.V2
        v1 != null -> Kind.V1
        else -> null
    }

    /** v2 piece sizes are powers of two ≥ 16 KiB; files are piece-aligned (pad files in hybrids are hidden from the list). */
    fun validPieceLength(kind: Kind, pieceLength: Int): Boolean =
        if (kind == Kind.V1) pieceLength > 0 else pieceLength >= 16 * 1024 && (pieceLength and (pieceLength - 1)) == 0

    fun isPadFile(path: String): Boolean = path.replace('\\', '/').split('/').any { it == ".pad" } || path.substringAfterLast('/').startsWith("_____padding_file_")

    /** A hybrid has two swarms; both hashes identify the same torrent for duplicate detection. */
    fun sameTorrent(aV1: String?, aV2: String?, bV1: String?, bV2: String?): Boolean =
        (aV1 != null && aV1.equals(bV1, true)) || (aV2 != null && aV2.equals(bV2, true))
}

/** A-0303 WebTorrent (WebRTC peers): libtorrent4j 2.1.0-38 is built without WebRTC, so ws/wss trackers are filtered and the reason is shown. */
object WebTorrentSupport {
    const val AVAILABLE = false

    fun note(hasWsTrackers: Boolean, hasOtherTrackers: Boolean): String? = when {
        !hasWsTrackers -> null
        hasOtherTrackers -> "WebRTC peers are not supported in this build; the other trackers are used"
        else -> "This torrent only lists WebTorrent (browser) trackers, which this build cannot use; DHT may still find peers"
    }
}

/** A-0335 IP filter / blocklists: P2P plain text ("name:1.2.3.4-1.2.3.255"), eMule DAT ("1.2.3.4 - 1.2.3.255 , 100 , name") and CIDR lines. IPv4. */
class IpFilter private constructor(private val starts: LongArray, private val ends: LongArray) {
    val rangeCount: Int get() = starts.size

    fun blocked(ip: String): Boolean {
        val v = parseIp(ip) ?: return false
        var lo = 0
        var hi = starts.size - 1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (starts[mid] <= v) lo = mid + 1 else hi = mid - 1
        }
        return hi >= 0 && v <= ends[hi]
    }

    /** Merged ranges as dotted pairs (what the engine hands to libtorrent's ip_filter). */
    fun ranges(): List<Pair<String, String>> = starts.indices.map { format(starts[it]) to format(ends[it]) }

    companion object {
        data class Parsed(val filter: IpFilter, val badLines: Int)

        fun parseIp(s: String): Long? {
            val p = s.trim().split('.')
            if (p.size != 4) return null
            var v = 0L
            for (x in p) {
                val t = x.trim()
                if (t.isEmpty() || t.length > 3 || !t.all { it.isDigit() }) return null
                val n = t.toInt()
                if (n > 255) return null
                v = (v shl 8) or n.toLong()
            }
            return v
        }

        private fun format(v: Long) = "${(v shr 24) and 255}.${(v shr 16) and 255}.${(v shr 8) and 255}.${v and 255}"

        /** DAT access level > 127 means "allowed": such lines are skipped. */
        fun parse(text: String, maxRanges: Int = 2_000_000): Parsed {
            val raw = ArrayList<LongArray>()
            var bad = 0
            for (l in text.lineSequence()) {
                val line = l.trim()
                if (line.isEmpty() || line.startsWith("#") || line.startsWith("//")) continue
                if (raw.size >= maxRanges) break
                val r = parseLine(line)
                if (r == null) bad++ else if (r.isNotEmpty()) raw += r
            }
            raw.sortBy { it[0] }
            val s = ArrayList<Long>()
            val e = ArrayList<Long>()
            for (r in raw) {
                if (s.isNotEmpty() && r[0] <= e.last() + 1) {
                    if (r[1] > e.last()) e[e.size - 1] = r[1]
                } else {
                    s += r[0]
                    e += r[1]
                }
            }
            return Parsed(IpFilter(s.toLongArray(), e.toLongArray()), bad)
        }

        /** Returns [start, end], an empty array for an "allowed" DAT line, or null when the line is not understood. */
        private fun parseLine(line: String): LongArray? {
            // CIDR
            if (line.contains('/') && !line.contains('-')) {
                val base = parseIp(line.substringBefore('/')) ?: return null
                val bits = line.substringAfter('/').trim().toIntOrNull()?.takeIf { it in 0..32 } ?: return null
                val mask = if (bits == 0) 0L else (0xFFFFFFFFL shl (32 - bits)) and 0xFFFFFFFFL
                return longArrayOf(base and mask, (base and mask) or (mask.inv() and 0xFFFFFFFFL))
            }
            // DAT: "a - b , level , name"
            if (line.contains(',')) {
                val parts = line.split(',')
                val range = parts[0]
                val level = parts.getOrNull(1)?.trim()?.toIntOrNull()
                val a = parseIp(range.substringBefore('-')) ?: return null
                val b = parseIp(range.substringAfter('-', "")) ?: return null
                if (b < a) return null
                if (level != null && level > 127) return LongArray(0)
                return longArrayOf(a, b)
            }
            // P2P: "name:a-b" (the name may contain colons)
            val rangePart = line.substringAfterLast(':')
            val a = parseIp(rangePart.substringBefore('-')) ?: return null
            val b = if (rangePart.contains('-')) parseIp(rangePart.substringAfter('-')) ?: return null else a
            if (b < a) return null
            return longArrayOf(a, b)
        }
    }
}
