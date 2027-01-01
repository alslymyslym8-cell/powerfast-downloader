package com.powerfast.downloads.r1ab

import android.net.Uri
import com.powerfast.core.net.ProxyChooser
import com.powerfast.core.r1ab.FolderNames
import com.powerfast.core.r1ab.LinkLines
import com.powerfast.core.transport.DecoratingTransport
import com.powerfast.core.util.FileNames
import com.powerfast.downloads.DownloadsRuntime
import com.powerfast.downloads.HostedWork
import com.powerfast.downloads.Mapping
import com.powerfast.downloads.SecretBox
import com.powerfast.downloads.engine.Scheduler
import com.powerfast.downloads.engine.TaskRunner
import com.powerfast.model.AddRequest
import com.powerfast.model.CompletionAction
import com.powerfast.model.CompletionEvent
import com.powerfast.model.DownloadState
import com.powerfast.model.DownloadsExtrasApi
import com.powerfast.model.EngineOptions
import com.powerfast.model.ForensicLine
import com.powerfast.model.TaskEdit
import com.powerfast.model.TaskExtras
import com.powerfast.model.TaskOptions
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** [DownloadsExtrasApi] over the same runtime as the main API. All work runs off the caller's thread. */
internal class ExtrasApiImpl(private val rt: DownloadsRuntime) : DownloadsExtrasApi {
    private val dao get() = rt.dao
    private val store = rt.extras

    override val options: StateFlow<EngineOptions> get() = store.options
    override val completions: Flow<CompletionEvent> get() = store.completions
    override val scheduledStops: Flow<Long> get() = store.scheduledStops

    override suspend fun updateOptions(transform: (EngineOptions) -> EngineOptions) = withContext(Dispatchers.IO) {
        store.update(transform)
        rt.kick()
    }

    override suspend fun add(request: AddRequest, options: TaskOptions): Long = withContext(Dispatchers.IO) {
        val id = rt.api.add(request)
        val folder = options.folder?.let { FolderNames.clean(it) }
        store.putTask(id) {
            it.copy(
                folder = folder,
                onComplete = options.onComplete?.name,
                pageUrl = options.pageUrl?.trim()?.takeIf { u -> LinkLines.validHttp(u) },
            )
        }
        // A-0518: one force-start mechanism for the whole app (DownloadsApi.forceStart, OverrideStore).
        if (options.force && !request.startPaused) rt.api.forceStart(id)
        if (!folder.isNullOrEmpty()) store.update { it.copy(recentFolders = FolderNames.remember(it.recentFolders, folder)) }
        rt.kick()
        id
    }

    override suspend fun edit(id: Long, edit: TaskEdit) = withContext(Dispatchers.IO) {
        val before = dao.get(id) ?: throw IllegalArgumentException("no such download")
        val finished = before.state == DownloadState.COMPLETED.name
        val engineChange = edit.fileName != null || edit.connections != null || edit.speedLimitBytesPerSecond != null ||
            edit.networkRule != null || edit.proxyName != null || edit.headers != null
        if (engineChange && finished) throw IllegalStateException("a finished download cannot be changed")
        val proxyName = edit.proxyName?.trim()
        if (!proxyName.isNullOrEmpty() && !proxyName.equals(ProxyChooser.DIRECT, ignoreCase = true) &&
            rt.settingsNow().proxies.none { it.name.equals(proxyName, ignoreCase = true) }
        ) {
            throw IllegalArgumentException("proxy \"$proxyName\" is not in the proxy list")
        }
        if (engineChange) {
            val wasActive = before.state in Scheduler.WORK_STATES
            // Stop the transfer through its pause path (journal committed) before changing its settings.
            if (rt.scheduler.runner(id) != null) {
                rt.mutate(id, { it.state in Scheduler.WORK_STATES }) { it.copy(state = DownloadState.PAUSED.name, nextRetryAt = null) }
                rt.scheduler.runner(id)?.stop(TaskRunner.Stop.USER_PAUSE)
                val until = System.currentTimeMillis() + 10_000
                while (rt.scheduler.runner(id) != null && System.currentTimeMillis() < until) delay(50)
                if (rt.scheduler.runner(id) != null) throw IllegalStateException("the download did not stop in time; try again")
            }
            val clean = edit.headers?.entries
                ?.map { it.key.trim() to it.value.trim() }
                ?.filter { (k, v) -> Mapping.validHeader(k, v) && !DecoratingTransport.isReserved(k) }
                ?.toMap()
            val secret = clean?.filterKeys { Mapping.isSecretHeader(it) }.orEmpty()
            val secretCipher = if (secret.isEmpty()) null else SecretBox.encrypt(Mapping.toJson(secret)!!)
            synchronized(rt.dbLock) {
                val cur = dao.get(id) ?: return@synchronized
                val name = edit.fileName?.takeIf { it.isNotBlank() }?.let { FileNames.sanitize(it) }
                dao.update(
                    cur.copy(
                        displayName = name ?: cur.displayName,
                        nameFromUser = if (name != null) true else cur.nameFromUser,
                        maxConnections = edit.connections?.coerceIn(1, Mapping.MAX_CONNECTIONS) ?: cur.maxConnections,
                        speedLimit = when (val l = edit.speedLimitBytesPerSecond) { null -> cur.speedLimit; else -> l.takeIf { it > 0 } },
                        networkPolicy = edit.networkRule?.name ?: cur.networkPolicy,
                        proxyName = when (proxyName) { null -> cur.proxyName; "" -> null; else -> proxyName },
                        headersJson = if (clean == null) cur.headersJson else Mapping.toJson(clean.filterKeys { !Mapping.isSecretHeader(it) }),
                        secretHeaders = if (clean == null) cur.secretHeaders else secretCipher,
                        state = if (wasActive && cur.state == DownloadState.PAUSED.name) DownloadState.QUEUED.name else cur.state,
                    ),
                )
            }
            if (clean != null) {
                if (secret.isNotEmpty() && secretCipher == null) rt.memorySecrets[id] = secret else rt.memorySecrets.remove(id)
            }
            // Header names only: values may be credentials.
            rt.events.info(id, "EDITED", "connections=${edit.connections} limit=${edit.speedLimitBytesPerSecond} rule=${edit.networkRule} headers=${clean?.keys}")
        }
        if (edit.folder != null || edit.onComplete != null) {
            val folder = edit.folder?.let { FolderNames.clean(it) }
            store.putTask(id) { it.copy(folder = folder ?: it.folder, onComplete = edit.onComplete?.name ?: it.onComplete) }
            if (!folder.isNullOrEmpty()) store.update { it.copy(recentFolders = FolderNames.remember(it.recentFolders, folder)) }
        }
        rt.kick()
    }

    override suspend fun extras(id: Long): TaskExtras? = withContext(Dispatchers.IO) {
        val t = dao.get(id) ?: return@withContext null
        val r = store.task(id)
        val secretNames = Mapping.fromJson(SecretBox.decrypt(t.secretHeaders)).keys + rt.memorySecrets[id].orEmpty().keys
        TaskExtras(
            id = id,
            folder = r.folder,
            onComplete = r.onComplete?.let { c -> CompletionAction.entries.firstOrNull { it.name == c } },
            pageUrl = r.pageUrl,
            forced = rt.overrides.isForced(id),
            hashes = r.hashes,
            speedLimitBytesPerSecond = t.speedLimit,
            headers = Mapping.fromJson(t.headersJson) + secretNames.associateWith { HIDDEN },
            trickle = r.trickle,
            keepInSync = r.keepInSync,
            syncCheckedAtMillis = r.syncCheckedAt.takeIf { it > 0 },
        )
    }

    override suspend fun forceStart(id: Long) = withContext(Dispatchers.IO) {
        val t = dao.get(id) ?: return@withContext
        if (t.state == DownloadState.COMPLETED.name) return@withContext
        if (t.state == DownloadState.FAILED.name || t.state == DownloadState.CANCELLED.name) rt.api.retry(id)
        rt.api.forceStart(id)
    }

    override suspend fun moveBy(id: Long, delta: Int) = withContext(Dispatchers.IO) {
        val ordered = dao.all().filterNot { com.powerfast.downloads.vault.PrivateId.isPrivate(it.publicId) }.sortedWith(compareBy({ it.queuePosition }, { it.id })).map { it.id }
        val i = ordered.indexOf(id)
        if (i < 0) return@withContext
        rt.api.move(id, (i + delta).coerceIn(0, ordered.lastIndex))
    }

    override suspend fun moveToTop(id: Long) = rt.api.move(id, 0)

    override suspend fun moveToBottom(id: Long) = rt.api.move(id, Int.MAX_VALUE)

    override suspend fun hash(id: Long, algorithm: String, onProgress: (Long, Long) -> Unit): String = withContext(Dispatchers.IO) {
        val alg = OptionsCodec.javaAlgorithm(algorithm) ?: throw IllegalArgumentException("unknown hash algorithm")
        val t = dao.get(id) ?: throw IllegalArgumentException("no such download")
        val ref = t.destinationRef?.takeIf { t.state == DownloadState.COMPLETED.name } ?: throw IllegalStateException("the download is not finished")
        val total = t.totalBytes ?: -1L
        val md = MessageDigest.getInstance(alg)
        val input = rt.context.contentResolver.openInputStream(Uri.parse(ref)) ?: throw IOException("the file cannot be opened")
        input.use { s ->
            val buf = ByteArray(256 * 1024)
            var done = 0L
            var lastReport = 0L
            while (true) {
                coroutineContext.ensureActive()
                val n = s.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
                done += n
                if (done - lastReport >= 4L shl 20) {
                    lastReport = done
                    onProgress(done, total)
                }
            }
            onProgress(done, total)
        }
        val hex = md.digest().joinToString("") { "%02x".format(it) }
        val key = algorithm.lowercase().replace("-", "")
        store.putTask(id) { it.copy(hashes = it.hashes + (key to hex)) }
        hex
    }

    // ---- unique features ----
    override suspend fun whySlow(id: Long) = withContext(Dispatchers.IO) { rt.unique.whySlow(id) }
    override suspend fun archivedCopies(id: Long) = withContext(Dispatchers.IO) { rt.unique.archivedCopies(id) }
    override suspend fun checkForUpdate(id: Long) = withContext(Dispatchers.IO) { rt.unique.checkForUpdate(id) }
    override suspend fun setKeepInSync(id: Long, on: Boolean) = withContext(Dispatchers.IO) {
        store.putTask(id) { it.copy(keepInSync = on, syncSame = 0) }
        Unit
    }
    override suspend fun remoteFiles(id: Long) = withContext(Dispatchers.IO) { rt.files.remoteFiles(id) }
    override val fileJob: StateFlow<com.powerfast.model.FileJob?> get() = rt.files.job
    override suspend fun startPick(id: Long, indexes: Set<Int>) = withContext(Dispatchers.IO) { rt.files.fetchRemoteFiles(id, indexes) }
    override suspend fun startRepair(id: Long) = withContext(Dispatchers.IO) { rt.files.repair(id) }
    override suspend fun startUpdate(id: Long) = withContext(Dispatchers.IO) { rt.files.update(id) }
    override suspend fun videoDurationMs(id: Long): Long = withContext(Dispatchers.IO) { rt.files.videoDurationMs(id) }
    override suspend fun startClip(id: Long, startMs: Long, endMs: Long) = withContext(Dispatchers.IO) { rt.files.clip(id, startMs, endMs) }
    override suspend fun startUnpack(id: Long) = withContext(Dispatchers.IO) { rt.files.unpack(id) }
    override suspend fun startJoin(url: String) = withContext(Dispatchers.IO) { rt.files.join(url) }
    override suspend fun lookAlikes() = withContext(Dispatchers.Default) { com.powerfast.downloads.unique.Looks.groups(rt) }
    override suspend fun timeProof(id: Long, create: Boolean) = withContext(Dispatchers.IO) { rt.files.timeProof(id, create) }
    override fun cancelFileJob() = rt.files.cancel()
    override fun clearFileJob() = rt.files.clear()
    override suspend fun releaseFiles(page: String, abis: List<String>) = withContext(Dispatchers.IO) { rt.unique.releaseFiles(page, abis) }
    override suspend fun bondingUsedBytes(): Long = withContext(Dispatchers.IO) { rt.unique.dataCap.usedBytes() }
    override suspend fun forgetSites() = withContext(Dispatchers.IO) { rt.unique.forgetSites() }

    override suspend fun killReport(): List<ForensicLine> = withContext(Dispatchers.IO) { rt.forensics.report() }

    // N-008 survival self-test: the host (foreground service or job) is kept for the test window with no transfer.
    private val selfTestNeedsHost = MutableStateFlow(false)
    private val selfTestWork = object : HostedWork {
        override val needsHost: StateFlow<Boolean> get() = selfTestNeedsHost
        override suspend fun onHostAttached() = Unit
        override suspend fun onHostReleased() = Unit
        override suspend fun checkpoint() = Unit
        override fun applyRateBudget(downloadBytesPerSecond: Long?) = Unit
        override suspend fun onProxy(proxy: String?) = Unit
    }

    override suspend fun selfTest(seconds: Int): ForensicLine = withContext(Dispatchers.IO) {
        val secs = seconds.coerceIn(30, 3600)
        val line = rt.forensics.startSelfTest(secs)
        rt.registerWork(selfTestWork)
        selfTestNeedsHost.value = true
        rt.kick()
        rt.scope.launch {
            delay(secs * 1000L)
            selfTestNeedsHost.value = false
            rt.kick()
        }
        rt.events.info(null, "SELF_TEST", "${secs}s")
        line
    }

    companion object {
        const val HIDDEN = "•••"
    }
}
