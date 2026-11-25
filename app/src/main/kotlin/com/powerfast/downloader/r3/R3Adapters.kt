package com.powerfast.downloader.r3

import com.powerfast.links.ImportedEntry
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.DownloadsApi
import com.powerfast.rpc.RpcAddOptions
import com.powerfast.rpc.RpcBackend
import com.powerfast.rpc.RpcDownload
import com.powerfast.rpc.RpcGlobalStat
import com.powerfast.stats.TransferRecord
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Team R3 glue with no Android classes: maps the app's [DownloadsApi] to what the desktop-parity modules need.
 * The served remote API (:rpc) can add, pause, resume and remove downloads and nothing else; it cannot choose
 * where files are saved (the app's own destination setting is always used).
 */
class DownloadsRpcBackend(private val api: DownloadsApi, override val version: String) : RpcBackend {
    private fun status(s: DownloadState): String = when (s) {
        DownloadState.RUNNING, DownloadState.PROBING, DownloadState.VERIFYING, DownloadState.RETRYING -> "active"
        DownloadState.QUEUED, DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI, DownloadState.SCHEDULED -> "waiting"
        DownloadState.PAUSED -> "paused"
        DownloadState.COMPLETED -> "complete"
        DownloadState.FAILED -> "error"
        DownloadState.CANCELLED -> "removed"
    }

    private fun view(d: DownloadItem) = RpcDownload(d.id, status(d.state), d.totalBytes ?: 0, d.downloadedBytes, d.bytesPerSecond, d.url, d.fileName, d.destinationLabel, d.connections,
        if (d.state == DownloadState.FAILED) 1 else 0, d.failure?.name)

    private fun items(): List<DownloadItem> = runBlocking { api.downloads.first() }

    override fun add(uris: List<String>, options: RpcAddOptions): Long = runBlocking {
        api.add(AddRequest(url = uris.first(), fileName = options.fileName, headers = options.headers, connections = options.connections, startPaused = options.startPaused,
            checksum = options.checksum, speedLimitBytesPerSecond = options.speedLimitBytesPerSecond, mirrors = uris.drop(1), onDuplicate = ConflictPolicy.SKIP))
    }

    private fun known(id: Long): Boolean = items().any { it.id == id }

    override fun remove(id: Long): Boolean { if (!known(id)) return false; runBlocking { api.delete(id, false) }; return true }
    override fun pause(id: Long): Boolean { if (!known(id)) return false; runBlocking { api.pause(id) }; return true }
    override fun resume(id: Long): Boolean { if (!known(id)) return false; runBlocking { api.resume(id) }; return true }
    override fun pauseAll() = runBlocking { api.pauseAll() }
    override fun resumeAll() = runBlocking { api.resumeAll() }
    override fun get(id: Long): RpcDownload? = items().firstOrNull { it.id == id }?.let { view(it) }
    override fun list(): List<RpcDownload> = items().sortedBy { it.queuePosition }.map { view(it) }

    override fun stat(): RpcGlobalStat {
        val l = list()
        return RpcGlobalStat(l.sumOf { it.downloadSpeed }, l.count { it.status == "active" }, l.count { it.status == "waiting" || it.status == "paused" }, l.count { it.status in setOf("complete", "error", "removed") })
    }

    override fun globalOptions(): Map<String, String> {
        val s = runBlocking { api.settings.first() }
        return mapOf("max-concurrent-downloads" to s.maxParallelDownloads.toString(), "max-overall-download-limit" to (s.globalSpeedLimitBytesPerSecond ?: 0).toString(), "dir" to s.destinationLabel)
    }

    override fun changeGlobalOptions(options: Map<String, String>) {
        val parallel = options["max-concurrent-downloads"]?.toIntOrNull()?.coerceIn(1, 10)
        val limit = options["max-overall-download-limit"]?.let { com.powerfast.r3.common.Sizes.parse(it) }
        if (parallel == null && limit == null) return
        runBlocking { api.updateSettings { s -> s.copy(maxParallelDownloads = parallel ?: s.maxParallelDownloads, globalSpeedLimitBytesPerSecond = if (limit == null) s.globalSpeedLimitBytesPerSecond else limit.takeIf { it > 0 }) } }
    }

    override fun purgeStopped() {
        val done = items().filter { it.state == DownloadState.COMPLETED || it.state == DownloadState.CANCELLED }
        runBlocking { for (d in done) api.delete(d.id, false) }
    }
}

object R3Mapping {
    /**
     * A download described by another manager's list. Imported tasks are added paused (S-0026): the user
     * starts them; nothing imported runs on its own.
     */
    fun toAddRequest(e: ImportedEntry, paused: Boolean = true): AddRequest = AddRequest(url = e.url, fileName = e.fileName, headers = e.headers, connections = e.connections?.coerceIn(1, 32),
        startPaused = paused || e.autoStart == false, checksum = e.checksum, speedLimitBytesPerSecond = e.speedLimitBytesPerSecond, mirrors = e.mirrors, onDuplicate = ConflictPolicy.SKIP)

    /** Statistics rows from the current list (finished and failed items only). */
    fun records(items: List<DownloadItem>): List<TransferRecord> = items.filter { it.state == DownloadState.COMPLETED || it.state == DownloadState.FAILED }.map { d ->
        val end = d.completedAtMillis ?: d.createdAtMillis
        TransferRecord.of(d.id, d.url, d.fileName, d.downloadedBytes, d.createdAtMillis, end, (end - d.createdAtMillis).coerceAtLeast(0), d.state == DownloadState.COMPLETED, d.failure?.name)
    }
}
