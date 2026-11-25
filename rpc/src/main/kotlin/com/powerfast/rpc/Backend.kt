package com.powerfast.rpc

import com.powerfast.r3.common.Urls

/** A download as the remote API shows it. [status] uses aria2's words: active, waiting, paused, error, complete, removed. */
data class RpcDownload(
    val id: Long,
    val status: String,
    val totalLength: Long,
    val completedLength: Long,
    val downloadSpeed: Long,
    val url: String,
    val fileName: String,
    val dir: String,
    val connections: Int = 0,
    val errorCode: Int = 0,
    val errorMessage: String? = null,
)

data class RpcGlobalStat(val downloadSpeed: Long, val numActive: Int, val numWaiting: Int, val numStopped: Int)

/** Options a remote caller may set when adding a download. Anything else in the request is ignored. */
data class RpcAddOptions(
    val fileName: String? = null,
    /** A folder name relative to the app's download folder; never an absolute path chosen by the caller. */
    val subFolder: String? = null,
    val headers: Map<String, String> = emptyMap(),
    val connections: Int? = null,
    val speedLimitBytesPerSecond: Long? = null,
    val startPaused: Boolean = false,
    val checksum: String? = null,
)

/** What the served API needs from the app. Implemented in :app on top of DownloadsApi. All calls may block. */
interface RpcBackend {
    fun add(uris: List<String>, options: RpcAddOptions): Long
    fun remove(id: Long): Boolean
    fun pause(id: Long): Boolean
    fun resume(id: Long): Boolean
    fun pauseAll()
    fun resumeAll()
    fun get(id: Long): RpcDownload?
    fun list(): List<RpcDownload>
    fun stat(): RpcGlobalStat
    fun globalOptions(): Map<String, String>
    /** Only "max-concurrent-downloads" and "max-overall-download-limit" are honoured. */
    fun changeGlobalOptions(options: Map<String, String>)
    fun purgeStopped()
    val version: String
}

/** aria2 identifies downloads by a 16-hex-digit GID; ours are numeric ids. Callers may choose a GID (A-0482). */
class GidMap {
    private val toId = HashMap<String, Long>()
    private val toGid = HashMap<Long, String>()

    companion object {
        fun isValid(gid: String): Boolean = gid.length == 16 && gid.all { it in '0'..'9' || it in 'a'..'f' }
        fun default(id: Long): String = "%016x".format(id)
    }

    @Synchronized fun gidFor(id: Long): String = toGid[id] ?: default(id)

    @Synchronized fun idFor(gid: String): Long? {
        val g = gid.lowercase()
        toId[g]?.let { return it }
        if (!isValid(g)) return null
        val id = g.toLongOrNull(16) ?: return null
        return if (toGid.containsKey(id)) null else id
    }

    /** Binds a caller-chosen GID. False when it is malformed or already used. */
    @Synchronized fun bind(gid: String, id: Long): Boolean {
        val g = gid.lowercase()
        if (!isValid(g) || toId.containsKey(g)) return false
        toId[g] = id; toGid[id] = g
        return true
    }

    @Synchronized fun isFree(gid: String): Boolean = isValid(gid.lowercase()) && !toId.containsKey(gid.lowercase())
}

internal object AddOptions {
    private val SAFE_SCHEMES = setOf("http", "https", "ftp", "ftps", "sftp", "magnet")
    private val HEADER_NAME = Regex("^[A-Za-z0-9!#$%&'*+.^_`|~-]{1,64}$")

    fun acceptableUri(u: String): Boolean = u.length <= 8192 && (Urls.scheme(u) in SAFE_SCHEMES || u.startsWith("magnet:?", true))

    /** A caller-supplied name is only a name: no folders, no parent references, no control characters. */
    fun safeName(raw: String?): String? = raw?.replace('\\', '/')?.substringAfterLast('/')?.filter { it >= ' ' }?.trim()?.trimEnd('.')?.takeIf { it.isNotEmpty() && it != ".." }?.take(200)

    fun safeSubFolder(raw: String?): String? {
        if (raw == null) return null
        val segs = raw.replace('\\', '/').split('/').map { it.trim() }.filter { it.isNotEmpty() && it != "." }
        if (segs.isEmpty() || segs.any { it == ".." } || raw.startsWith("/") || raw.startsWith("\\") || (raw.length > 1 && raw[1] == ':')) return null
        return segs.joinToString("/") { s -> s.filter { it >= ' ' && it !in "<>:\"|?*" }.take(100) }.takeIf { it.isNotBlank() }
    }

    /** From aria2 option names. Program hooks, file paths and session options are never read. */
    fun fromAria2(o: Map<String, Any?>): RpcAddOptions {
        val headers = LinkedHashMap<String, String>()
        val h = o["header"]
        for (line in (if (h is List<*>) h else listOfNotNull(h)).filterIsInstance<String>().take(32)) {
            val name = line.substringBefore(':').trim(); val value = line.substringAfter(':', "").trim()
            if (HEADER_NAME.matches(name) && value.none { it == '\r' || it == '\n' }) headers[name] = value
        }
        (o["referer"] as? String)?.takeIf { it.none { c -> c == '\r' || c == '\n' } }?.let { headers["Referer"] = it }
        (o["user-agent"] as? String)?.takeIf { it.none { c -> c == '\r' || c == '\n' } }?.let { headers["User-Agent"] = it }
        val checksum = (o["checksum"] as? String)?.let { c -> if (c.contains('=')) c.substringBefore('=').lowercase().replace("-", "") + ":" + c.substringAfter('=').lowercase() else null }
        return RpcAddOptions(safeName(o["out"] as? String), safeSubFolder(o["dir"] as? String), headers, (o["split"] ?: o["max-connection-per-server"])?.toString()?.toIntOrNull()?.coerceIn(1, 32),
            o["max-download-limit"]?.toString()?.let { com.powerfast.r3.common.Sizes.parse(it) }?.takeIf { it > 0 }, o["pause"]?.toString() == "true", checksum)
    }
}
