package com.powerfast.downloads

import com.powerfast.core.engine.Probe
import com.powerfast.core.net.ProxySpec
import com.powerfast.core.transport.DecoratingTransport
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.util.Checksums
import com.powerfast.core.util.FileNames
import com.powerfast.downloads.db.SegmentEntity
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.downloads.engine.LiveProgress
import com.powerfast.downloads.engine.Scheduler
import com.powerfast.downloads.engine.TaskRunner
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.DownloadsApi
import com.powerfast.model.FailureKind
import com.powerfast.model.NetworkRule
import com.powerfast.model.ProbeResult
import com.powerfast.model.SegmentView
import com.powerfast.model.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.IOException
import java.security.SecureRandom

/** [DownloadsApi] backed by Room flows plus live in-memory progress. All work runs off the caller's thread. */
internal class DownloadsApiImpl(private val rt: DownloadsRuntime) : DownloadsApi {
    private val dao = rt.dao

    override val downloads: Flow<List<DownloadItem>> =
        combine(dao.observeAll(), dao.observeSegments(), rt.live.flow) { tasks, segs, live ->
            val byTask = segs.groupBy { it.taskId }
            tasks.map { toItem(it, byTask[it.id].orEmpty(), live[it.id]) }
        }.distinctUntilChanged().flowOn(Dispatchers.Default)

    override val settings: Flow<Settings> =
        rt.settingsDao.observe()
            .map { e -> Mapping.settingsFrom(e, SecretBox.decrypt(e?.proxyCipher) ?: rt.memoryProxy) }
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)

    private fun toItem(t: TaskEntity, segs: List<SegmentEntity>, live: LiveProgress.Snapshot?): DownloadItem {
        val state = Mapping.enumOr(t.state, DownloadState.QUEUED)
        val downloaded = live?.downloaded ?: t.doneBytes
        val bps = live?.bytesPerSecond ?: 0L
        val total = t.totalBytes
        val eta = if (bps > 0 && total != null && total > downloaded) (total - downloaded) / bps else null
        return DownloadItem(
            id = t.id,
            url = t.url,
            fileName = t.displayName,
            mimeType = t.mimeType,
            totalBytes = total,
            downloadedBytes = if (state == DownloadState.COMPLETED && total != null) total else downloaded,
            bytesPerSecond = if (state == DownloadState.RUNNING) bps else 0,
            etaSeconds = if (state == DownloadState.RUNNING) eta else null,
            state = state,
            failure = t.stateReason?.let { Mapping.enumOr(it, FailureKind.UNKNOWN) }?.takeIf { state == DownloadState.FAILED || state == DownloadState.CANCELLED },
            failureDetail = t.errorDetail?.takeIf { state == DownloadState.FAILED || state == DownloadState.RETRYING || state == DownloadState.WAITING_NETWORK },
            resumable = t.resumable,
            connections = t.maxConnections,
            segments = segs.map { SegmentView(it.idx, it.startOffset, it.endOffset, it.committedOffset) },
            queuePosition = t.queuePosition,
            networkRule = Mapping.enumOr(t.networkPolicy, NetworkRule.ANY),
            destinationLabel = t.destinationLabel,
            createdAtMillis = t.createdAt,
            completedAtMillis = t.completedAt,
            checksum = t.expectedHash,
            checksumVerified = when (t.hashState) { "MATCH" -> true; "MISMATCH" -> false; else -> null },
            scheduledAtMillis = t.scheduledAt,
        )
    }

    override suspend fun probe(url: String, headers: Map<String, String>): ProbeResult = withContext(Dispatchers.IO) {
        val u = url.trim()
        fun err(msg: String) = ProbeResult(u, FileNames.sanitize(FileNames.fromUrl(u)), null, null, false, msg)
        if (!isHttpUrl(u)) return@withContext err("only http:// and https:// links are supported")
        val s = rt.settingsNow()
        try {
            val route = ProxySpec.parse(s.proxy)
            val clean = cleanHeaders(headers)
            val transport = DecoratingTransport(OkHttpTransport(rt.http, route), mapOf("User-Agent" to DownloadsRuntime.DEFAULT_USER_AGENT) + clean)
            val p = Probe(transport).probe(u)
            val name = rt.resolveName(p.contentDisposition, p.finalUrl, u, p.contentType)
            ProbeResult(
                finalUrl = p.finalUrl ?: u,
                fileName = name,
                mimeType = p.contentType?.substringBefore(';')?.trim(),
                totalBytes = p.totalSize.takeIf { it > 0 },
                resumable = p.rangeSupported && p.validator != null,
                error = if (p.code in 200..299) null else "HTTP ${p.code}",
            )
        } catch (e: ProxySpec.InvalidProxyException) {
            err("proxy setting is invalid (downloads are blocked until it is fixed): ${e.message}")
        } catch (e: IOException) {
            err(e.message ?: e.javaClass.simpleName)
        } catch (e: IllegalArgumentException) {
            err(e.message ?: "invalid link")
        }
    }

    override suspend fun add(request: AddRequest): Long = withContext(Dispatchers.IO) {
        val url = request.url.trim()
        require(isHttpUrl(url)) { "only http:// and https:// links are supported" }
        val checksum = request.checksum?.takeIf { it.isNotBlank() }?.let {
            Checksums.parse(it) ?: throw IllegalArgumentException("checksum must be <algo>:<hex> with algo sha256, sha512, sha1 or md5")
        }
        val s = rt.settingsNow()
        val headers = cleanHeaders(request.headers)
        val secret = headers.filterKeys { Mapping.isSecretHeader(it) }
        val plain = headers.filterKeys { !Mapping.isSecretHeader(it) }
        val secretCipher = if (secret.isEmpty()) null else SecretBox.encrypt(Mapping.toJson(secret)!!)
        val now = System.currentTimeMillis()
        val userName = request.fileName?.takeIf { it.isNotBlank() }?.let { FileNames.sanitize(it) }
        val scheduled = request.scheduledAtMillis?.takeIf { it > now }
        val state = when {
            request.startPaused -> DownloadState.PAUSED
            scheduled != null -> DownloadState.SCHEDULED
            else -> DownloadState.QUEUED
        }
        val id = synchronized(rt.dbLock) {
            dao.insert(
                TaskEntity(
                    publicId = newPublicId(),
                    state = state.name,
                    queuePosition = dao.maxPosition() + 1,
                    displayName = userName ?: FileNames.sanitize(FileNames.fromUrl(url)),
                    nameFromUser = userName != null,
                    destinationLabel = s.destinationLabel,
                    url = url,
                    headersJson = Mapping.toJson(plain),
                    secretHeaders = secretCipher,
                    networkPolicy = (request.networkRule ?: s.networkRule).name,
                    maxConnections = (request.connections ?: s.defaultConnections).coerceIn(1, Mapping.MAX_CONNECTIONS),
                    speedLimit = request.speedLimitBytesPerSecond?.takeIf { it > 0 },
                    expectedHash = checksum?.toString(),
                    hashState = if (checksum != null) "PENDING" else "NONE",
                    createdAt = now,
                    scheduledAt = scheduled,
                ),
            )
        }
        if (secret.isNotEmpty() && secretCipher == null) rt.memorySecrets[id] = secret
        rt.kick()
        id
    }

    override suspend fun pause(id: Long) = withContext(Dispatchers.IO) {
        pauseInternal(id)
        rt.kick()
    }

    private fun pauseInternal(id: Long) {
        val t = rt.mutate(id, { it.state in Scheduler.WORK_STATES }) {
            it.copy(state = DownloadState.PAUSED.name, nextRetryAt = null)
        }
        if (t != null) rt.scheduler.runner(id)?.stop(TaskRunner.Stop.USER_PAUSE)
        rt.notifier.cancelProgress(id)
    }

    override suspend fun resume(id: Long) = withContext(Dispatchers.IO) {
        rt.mutate(id, { it.state == DownloadState.PAUSED.name || it.state == DownloadState.RETRYING.name || it.state == DownloadState.SCHEDULED.name }) {
            it.copy(state = DownloadState.QUEUED.name, retryCount = 0, retryEpisodeStartedAt = null, nextRetryAt = null, scheduledAt = null)
        }
        rt.kick()
    }

    override suspend fun retry(id: Long) = withContext(Dispatchers.IO) {
        val t = dao.get(id) ?: return@withContext
        when (t.state) {
            DownloadState.FAILED.name, DownloadState.CANCELLED.name -> {
                val kind = t.stateReason?.let { Mapping.enumOr(it, FailureKind.UNKNOWN) }
                val restart = t.state == DownloadState.CANCELLED.name || kind == FailureKind.SIZE_CHANGED || kind == FailureKind.CHECKSUM_MISMATCH
                if (restart && rt.scheduler.runner(id) == null) {
                    rt.publisher.tempFile(t.publicId).delete()
                    synchronized(rt.dbLock) { dao.clearJournal(id) }
                }
                rt.mutate(id, { it.state == t.state }) {
                    it.copy(
                        state = DownloadState.QUEUED.name, stateReason = null, errorDetail = null,
                        retryCount = 0, retryEpisodeStartedAt = null, nextRetryAt = null,
                        probed = if (restart) false else it.probed,
                        dataComplete = if (restart) false else it.dataComplete,
                        doneBytes = if (restart) 0 else it.doneBytes,
                        hashState = if (it.expectedHash != null) "PENDING" else "NONE",
                    )
                }
                rt.notifier.cancelAll(id)
            }
            DownloadState.RETRYING.name, DownloadState.WAITING_NETWORK.name, DownloadState.WAITING_WIFI.name ->
                rt.mutate(id, { it.state == t.state }) { it.copy(state = DownloadState.QUEUED.name, nextRetryAt = null) }
            else -> Unit
        }
        rt.kick()
    }

    override suspend fun cancel(id: Long) = withContext(Dispatchers.IO) {
        val t = rt.mutate(id, { it.state != DownloadState.COMPLETED.name && it.state != DownloadState.CANCELLED.name }) {
            it.copy(state = DownloadState.CANCELLED.name, stateReason = FailureKind.CANCELLED_BY_USER.name, nextRetryAt = null, doneBytes = 0)
        }
        if (t != null) {
            val r = rt.scheduler.runner(id)
            if (r != null) {
                r.stop(TaskRunner.Stop.CANCEL)
            } else {
                rt.publisher.tempFile(t.publicId).delete()
                synchronized(rt.dbLock) { dao.clearJournal(id) }
            }
        }
        rt.notifier.cancelAll(id)
        rt.kick()
    }

    override suspend fun delete(id: Long, deleteFile: Boolean) = withContext(Dispatchers.IO) {
        val t = dao.get(id) ?: return@withContext
        val r = rt.scheduler.runner(id)
        r?.stop(TaskRunner.Stop.DELETE)
        if (r == null) rt.publisher.tempFile(t.publicId).delete()
        if (deleteFile && t.state == DownloadState.COMPLETED.name) rt.publisher.deletePublished(t.destinationRef, t.displayName)
        synchronized(rt.dbLock) {
            dao.deleteSegments(id)
            dao.delete(id)
        }
        rt.memorySecrets.remove(id)
        rt.notifier.cancelAll(id)
        rt.kick()
    }

    override suspend fun move(id: Long, toPosition: Int) = withContext(Dispatchers.IO) {
        synchronized(rt.dbLock) {
            val ordered = dao.all().map { it.id }
            dao.applyPositions(com.powerfast.core.engine.QueueSelector.move(ordered, id, toPosition))
        }
        rt.kick()
    }

    override suspend fun pauseAll() = withContext(Dispatchers.IO) {
        dao.inStates(Scheduler.WORK_STATES).forEach { pauseInternal(it.id) }
        rt.kick()
    }

    override suspend fun resumeAll() = withContext(Dispatchers.IO) {
        dao.inStates(listOf(DownloadState.PAUSED.name)).forEach { t ->
            rt.mutate(t.id, { it.state == DownloadState.PAUSED.name }) {
                it.copy(state = DownloadState.QUEUED.name, retryCount = 0, retryEpisodeStartedAt = null, nextRetryAt = null)
            }
        }
        rt.kick()
    }

    override suspend fun updateSettings(transform: (Settings) -> Settings) = withContext(Dispatchers.IO) {
        val (old, next) = synchronized(rt.dbLock) {
            val cur = rt.loadSettings()
            val n = Mapping.clamp(transform(cur))
            rt.saveSettings(n)
            cur to n
        }
        rt.globalLimiter.bytesPerSecond = next.globalSpeedLimitBytesPerSecond ?: 0
        rt.onSettingsChanged(old, next)
        // A new proxy needs a new transport; a speed limit switched on/off changes the stall floor: restart the
        // affected transfers through their pause path (journal commit, then resume from it).
        val proxyChanged = old.proxy != next.proxy
        rt.scheduler.stopAll(TaskRunner.Stop.SETTINGS) { r ->
            proxyChanged || r.floorBytesPerSec != TaskRunner.floorFor(next.globalSpeedLimitBytesPerSecond, rt.dao.get(r.taskId)?.speedLimit)
        }
        rt.kick()
    }

    override suspend fun openTarget(id: Long): String? = withContext(Dispatchers.IO) {
        dao.get(id)?.takeIf { it.state == DownloadState.COMPLETED.name }?.destinationRef
    }

    private fun cleanHeaders(headers: Map<String, String>): Map<String, String> =
        headers.entries
            .map { it.key.trim() to it.value.trim() }
            .filter { (k, v) -> Mapping.validHeader(k, v) && !com.powerfast.core.transport.DecoratingTransport.isReserved(k) }
            .toMap()

    private fun isHttpUrl(u: String): Boolean {
        val lower = u.lowercase()
        return (lower.startsWith("http://") || lower.startsWith("https://")) && u.toHttpUrlOrNull() != null
    }

    private fun newPublicId(): String {
        val b = ByteArray(8)
        random.nextBytes(b)
        return b.joinToString("") { "%02x".format(it) }
    }

    private val random = SecureRandom()
}
