package com.powerfast.core.r2.mirror

import java.net.URI

/**
 * A-0105 per-server performance profile (aria2 server-stat): one record per host, updated after every
 * transfer and persisted as text so the next start picks the fast mirror first.
 */
data class ServerStat(
    val host: String,
    val protocol: String,
    /** Average speed with one connection, bytes per second. */
    val singleSpeed: Long = 0,
    /** Average speed with several connections, bytes per second. */
    val multiSpeed: Long = 0,
    val lastUpdatedSeconds: Long = 0,
    val counter: Int = 0,
    val status: Status = Status.OK,
) {
    enum class Status { OK, ERROR }
}

class ServerStats(private val timeoutSeconds: Long = 86_400) {
    private val map = LinkedHashMap<String, ServerStat>()

    private fun key(host: String, protocol: String) = "${protocol.lowercase()}://${host.lowercase()}"

    @Synchronized
    fun get(host: String, protocol: String): ServerStat? = map[key(host, protocol)]

    @Synchronized
    fun all(): List<ServerStat> = map.values.toList()

    /** Moving average over the last [ServerStat.counter] samples (at most 5 weigh in). */
    @Synchronized
    fun recordSpeed(host: String, protocol: String, bytesPerSecond: Long, multiConnection: Boolean, nowSeconds: Long) {
        val k = key(host, protocol)
        val old = map[k] ?: ServerStat(host.lowercase(), protocol.lowercase())
        val n = minOf(old.counter, 4)
        fun avg(prev: Long) = if (prev <= 0) bytesPerSecond else (prev * n + bytesPerSecond) / (n + 1)
        map[k] = old.copy(
            singleSpeed = if (multiConnection) old.singleSpeed else avg(old.singleSpeed),
            multiSpeed = if (multiConnection) avg(old.multiSpeed) else old.multiSpeed,
            lastUpdatedSeconds = nowSeconds,
            counter = old.counter + 1,
            status = ServerStat.Status.OK,
        )
    }

    @Synchronized
    fun recordError(host: String, protocol: String, nowSeconds: Long) {
        val k = key(host, protocol)
        val old = map[k] ?: ServerStat(host.lowercase(), protocol.lowercase())
        map[k] = old.copy(status = ServerStat.Status.ERROR, lastUpdatedSeconds = nowSeconds)
    }

    /** Drops records older than the timeout (a server that was bad yesterday gets a new chance). */
    @Synchronized
    fun expire(nowSeconds: Long) {
        map.entries.removeIf { nowSeconds - it.value.lastUpdatedSeconds > timeoutSeconds }
    }

    /** One line per server: `host=…, protocol=…, dl_speed=…, sc_avg_speed=…, mc_avg_speed=…, last_updated=…, counter=…, status=…`. */
    @Synchronized
    fun save(): String = map.values.joinToString("\n") {
        "host=${it.host}, protocol=${it.protocol}, dl_speed=${maxOf(it.singleSpeed, it.multiSpeed)}, sc_avg_speed=${it.singleSpeed}, " +
            "mc_avg_speed=${it.multiSpeed}, last_updated=${it.lastUpdatedSeconds}, counter=${it.counter}, status=${it.status.name}"
    }

    @Synchronized
    fun load(text: String) {
        for (line in text.lineSequence()) {
            val f = line.split(',').mapNotNull { p ->
                val i = p.indexOf('=')
                if (i <= 0) null else p.substring(0, i).trim() to p.substring(i + 1).trim()
            }.toMap()
            val host = f["host"]?.takeIf { it.isNotEmpty() } ?: continue
            val protocol = f["protocol"]?.takeIf { it.isNotEmpty() } ?: continue
            map[key(host, protocol)] = ServerStat(
                host.lowercase(), protocol.lowercase(),
                f["sc_avg_speed"]?.toLongOrNull() ?: 0, f["mc_avg_speed"]?.toLongOrNull() ?: 0,
                f["last_updated"]?.toLongOrNull() ?: 0, f["counter"]?.toIntOrNull() ?: 0,
                if (f["status"] == "ERROR") ServerStat.Status.ERROR else ServerStat.Status.OK,
            )
        }
    }
}

/** A-0104 mirror selection strategy (aria2 `--uri-selector`) and A-0106 reuse of used URIs. */
enum class MirrorStrategy { IN_ORDER, FEEDBACK, ADAPTIVE }

object MirrorSelector {
    data class Mirror(val url: String, val rank: Int, val failures: Int = 0, val inUse: Int = 0)

    private fun hostOf(url: String): Pair<String, String>? = try {
        val u = URI(url.trim())
        val h = u.host ?: return null
        h.lowercase() to (u.scheme ?: "http").lowercase()
    } catch (_: Exception) {
        null
    }

    /**
     * Picks the mirror for the next connection. [maxPerServer] bounds connections per mirror (A-0025).
     * IN_ORDER: rank order. FEEDBACK: fastest known server first, servers in ERROR state last.
     * ADAPTIVE: like FEEDBACK, but an untested mirror is tried before a known slow one (slower than
     * [slowBytesPerSecond]) so new mirrors get measured.
     */
    fun pick(
        mirrors: List<Mirror>,
        strategy: MirrorStrategy,
        stats: ServerStats,
        maxPerServer: Int,
        multiConnection: Boolean = true,
        maxFailures: Int = 3,
        slowBytesPerSecond: Long = 64L * 1024,
    ): Mirror? {
        val usable = mirrors.filter { it.inUse < maxPerServer.coerceAtLeast(1) && it.failures < maxFailures }
        if (usable.isEmpty()) return null
        fun stat(m: Mirror) = hostOf(m.url)?.let { stats.get(it.first, it.second) }
        fun speed(m: Mirror): Long = stat(m)?.let { if (multiConnection && it.multiSpeed > 0) it.multiSpeed else maxOf(it.singleSpeed, it.multiSpeed) } ?: 0
        fun errored(m: Mirror) = stat(m)?.status == ServerStat.Status.ERROR
        return when (strategy) {
            MirrorStrategy.IN_ORDER -> usable.minWith(compareBy<Mirror>({ it.rank }, { it.inUse }))
            MirrorStrategy.FEEDBACK -> usable.minWith(compareBy<Mirror>({ errored(it) }, { -speed(it) }, { it.inUse }, { it.rank }))
            MirrorStrategy.ADAPTIVE -> {
                val healthy = usable.filter { !errored(it) }.ifEmpty { usable }
                val fast = healthy.filter { speed(it) >= slowBytesPerSecond }
                val untested = healthy.filter { stat(it) == null }
                when {
                    fast.isNotEmpty() && untested.isEmpty() -> fast.minWith(compareBy<Mirror>({ -speed(it) }, { it.inUse }, { it.rank }))
                    fast.isNotEmpty() -> {
                        // Keep most connections on the best server but spend a free one on measuring an unknown mirror.
                        val best = fast.minWith(compareBy<Mirror>({ -speed(it) }, { it.rank }))
                        if (best.inUse == 0) best else untested.minWith(compareBy<Mirror>({ it.inUse }, { it.rank }))
                    }
                    untested.isNotEmpty() -> untested.minWith(compareBy<Mirror>({ it.inUse }, { it.rank }))
                    else -> healthy.minWith(compareBy<Mirror>({ -speed(it) }, { it.inUse }, { it.rank }))
                }
            }
        }
    }

    /**
     * A-0106 reuse used URIs: when every mirror was tried and dropped, the dropped ones may be used again
     * (aria2 `--reuse-uri`); failures are forgiven once, permanent errors (404, checksum mismatch) are not.
     */
    fun reuse(mirrors: List<Mirror>, permanentlyBad: Set<String>, reuseEnabled: Boolean, maxFailures: Int = 3): List<Mirror> {
        if (!reuseEnabled) return mirrors
        if (mirrors.any { it.failures < maxFailures && it.url !in permanentlyBad }) return mirrors
        return mirrors.map { if (it.url in permanentlyBad) it else it.copy(failures = 0) }
    }

    /** A-0102 multi-source: spreads [connections] over the usable mirrors, at most [maxPerServer] each, best first. */
    fun distribute(mirrors: List<Mirror>, connections: Int, strategy: MirrorStrategy, stats: ServerStats, maxPerServer: Int): Map<String, Int> {
        val state = mirrors.map { it.copy() }.toMutableList()
        val out = LinkedHashMap<String, Int>()
        repeat(connections.coerceAtLeast(0)) {
            val m = pick(state, strategy, stats, maxPerServer) ?: return out
            val i = state.indexOfFirst { it.url == m.url }
            state[i] = m.copy(inUse = m.inUse + 1)
            out[m.url] = (out[m.url] ?: 0) + 1
        }
        return out
    }
}

/**
 * A-0111 GitHub / HuggingFace mirror acceleration: release and model files may be fetched through a mirror
 * the USER configured (a host they trust). The original URL always stays as the last fallback, the mirror
 * result is verified like any mirror (same length, checksum when known), and credentials are never sent to it.
 */
object AccelerationMirrors {
    data class Config(
        /** Prefix-style GitHub proxies, e.g. "https://ghproxy.example/" → prefix + original URL. */
        val githubPrefixes: List<String> = emptyList(),
        /** Host replacements for huggingface.co, e.g. "hf-mirror.example". */
        val huggingFaceHosts: List<String> = emptyList(),
    )

    private val GITHUB_HOSTS = setOf("github.com", "raw.githubusercontent.com", "objects.githubusercontent.com", "codeload.github.com", "gist.githubusercontent.com")
    private val HF_HOSTS = setOf("huggingface.co", "cdn-lfs.huggingface.co", "cdn-lfs.hf.co")

    fun kind(url: String): String? {
        val h = try {
            URI(url.trim()).host?.lowercase()
        } catch (_: Exception) {
            null
        } ?: return null
        return when (h) {
            in GITHUB_HOSTS -> "github"
            in HF_HOSTS -> "huggingface"
            else -> null
        }
    }

    /** Candidate URLs, mirrors first, the original last. Only https mirrors are accepted. */
    fun candidates(url: String, config: Config): List<String> {
        val u = url.trim()
        val out = ArrayList<String>()
        when (kind(u)) {
            "github" -> for (p in config.githubPrefixes) {
                val prefix = p.trim()
                if (prefix.startsWith("https://")) out += (if (prefix.endsWith("/")) prefix else "$prefix/") + u
            }
            "huggingface" -> for (h in config.huggingFaceHosts) {
                val host = h.trim().removePrefix("https://").trimEnd('/')
                if (host.isEmpty() || host.contains('/') || host.contains('@')) continue
                try {
                    val src = URI(u)
                    if (src.host.equals("huggingface.co", ignoreCase = true)) {
                        out += URI("https", host, src.rawPath, src.rawQuery, null).toString()
                    }
                } catch (_: Exception) {
                    // not a URL we can rewrite
                }
            }
        }
        out += u
        return out.distinct()
    }

    /** Secret headers go only to the original host. */
    fun mayCarryCredentials(candidate: String, original: String): Boolean = candidate == original.trim()
}
