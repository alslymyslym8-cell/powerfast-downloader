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
import com.powerfast.downloads.engine.SourceSwitcher
import com.powerfast.downloads.db.SourceEntity
import com.powerfast.downloads.ops.Reports
import com.powerfast.core.ops.LinkListParser
import com.powerfast.core.net.ProxyChooser
import com.powerfast.core.util.Conflict
import com.powerfast.core.util.ConflictRules
import com.powerfast.core.util.UrlKey
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DuplicateLinkException
import com.powerfast.model.ImportResult
import com.powerfast.model.LinkMismatchException
import com.powerfast.model.WaitReason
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
        combine(dao.observeAll(), dao.observeSegments(), dao.observeSources(), rt.live.flow) { tasks, segs, sources, live ->
            val byTask = segs.groupBy { it.taskId }
            val srcByTask = sources.groupBy { it.taskId }
            tasks.map { t -> toItem(t, byTask[t.id].orEmpty(), live[t.id], srcByTask[t.id].orEmpty().filter { it.url != t.url }.map { it.url }) }
        }.distinctUntilChanged().flowOn(Dispatchers.Default)

    override val settings: Flow<Settings> =
        rt.settingsDao.observe()
            .map { e -> Mapping.settingsFrom(e, SecretBox.decrypt(e?.proxyCipher) ?: rt.memoryProxy, SecretBox.decrypt(e?.proxiesCipher) ?: rt.memoryProxies) }
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)

    private fun toItem(t: TaskEntity, segs: List<SegmentEntity>, live: LiveProgress.Snapshot?, mirrors: List<String>): DownloadItem {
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
            failureDetail = t.errorDetail?.takeIf {
                state == DownloadState.FAILED || state == DownloadState.RETRYING || state == DownloadState.WAITING_NETWORK || t.waitReason != null
            },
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
            waitReason = t.waitReason?.let { c -> WaitReason.entries.firstOrNull { it.name == c } },
            mirrors = mirrors,
            proxyName = t.proxyName,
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
            val transport = DecoratingTransport(OkHttpTransport(rt.http, route), rt.profileHeaders(u) + clean)
            val p = Probe(transport).probe(u)
            val dv = if (p.code in 200..299) com.powerfast.downloads.engine.Discovery.run(transport, u, p) else null
            val suggested = dv?.suggestedFileName?.let { FileNames.sanitize(it) }?.takeIf { it.isNotBlank() }
            val name = suggested ?: rt.resolveName(p.contentDisposition, p.finalUrl, u, p.contentType)
            ProbeResult(
                finalUrl = p.finalUrl ?: u,
                fileName = name,
                mimeType = p.contentType?.substringBefore(';')?.trim(),
                totalBytes = p.totalSize.takeIf { it > 0 },
                resumable = p.rangeSupported && p.validator != null,
                error = if (p.code in 200..299) null else "HTTP ${p.code}",
                detectedType = dv?.detectedType,
                supportStatus = dv?.supportStatus,
                conflicts = dv?.conflicts.orEmpty(),
                blockedReason = dv?.blockReason,
            )
        } catch (e: ProxySpec.InvalidProxyException) {
            err("proxy setting is invalid (downloads are blocked until it is fixed): ${e.message}")
        } catch (e: IOException) {
            err(e.message ?: e.javaClass.simpleName)
        } catch (e: IllegalArgumentException) {
            err(e.message ?: "invalid link")
        }
    }

    override suspend fun add(request: AddRequest): Long = withContext(Dispatchers.IO) { addInternal(request, interactive = true) }

    /**
     * Duplicate-link policy (A-0136): [interactive] adds come from the add dialog, which has already asked
     * (B-0087), so ASK adds; imports cannot ask, so ASK skips there. SKIP throws [DuplicateLinkException] for
     * interactive adds and returns the existing id otherwise; RENAME adds under a unique name; OVERWRITE
     * replaces the old entry (and deletes its finished file).
     */
    private suspend fun addInternal(request: AddRequest, interactive: Boolean): Long {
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
        var userName = request.fileName?.takeIf { it.isNotBlank() }?.let { FileNames.sanitize(it) }
        val key = UrlKey.normalize(url)
        val all = dao.all()
        val existing = all.firstOrNull { UrlKey.normalize(it.url) == key }
        val policy = request.onDuplicate ?: s.duplicatePolicy
        when (val d = ConflictRules.onDuplicateLink(Conflict.valueOf(policy.name), existing?.id, interactive)) {
            is ConflictRules.LinkDecision.Skip -> {
                rt.events.info(d.existingId, "DUPLICATE_SKIPPED", url)
                if (interactive) throw DuplicateLinkException(d.existingId)
                return d.existingId
            }
            is ConflictRules.LinkDecision.Replace -> delete(d.existingId, deleteFile = true)
            is ConflictRules.LinkDecision.Add -> if (d.rename) {
                val base = userName ?: FileNames.sanitize(FileNames.fromUrl(url))
                val taken = all.map { it.displayName.lowercase() }.toSet()
                userName = FileNames.deduplicate(base) { it.lowercase() in taken }
            }
        }
        val mirrors = request.mirrors.map { it.trim() }.filter { isHttpUrl(it) && it != url }.distinct()
        val proxyName = request.proxyName?.trim()?.takeIf { it.isNotEmpty() }
        if (proxyName != null && !proxyName.equals(ProxyChooser.DIRECT, ignoreCase = true) && s.proxies.none { it.name.equals(proxyName, ignoreCase = true) }) {
            throw IllegalArgumentException("proxy \"$proxyName\" is not in the proxy list")
        }
        val scheduled = request.scheduledAtMillis?.takeIf { it > now }
        val state = when {
            request.startPaused -> DownloadState.PAUSED
            scheduled != null -> DownloadState.SCHEDULED
            else -> DownloadState.QUEUED
        }
        val id = synchronized(rt.dbLock) {
            dao.insertWithSources(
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
                    proxyName = proxyName,
                ),
                mirrors,
                now,
            )
        }
        if (secret.isNotEmpty() && secretCipher == null) rt.memorySecrets[id] = secret
        rt.events.info(id, "ADDED", "$url mirrors=${mirrors.size}")
        rt.kick()
        return id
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
            it.copy(state = DownloadState.QUEUED.name, retryCount = 0, retryEpisodeStartedAt = null, nextRetryAt = null, scheduledAt = null, waitReason = null)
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
                        sizeRechecks = 0, portalAttempts = 0, waitReason = null,
                    )
                }
                rt.notifier.cancelAll(id)
            }
            DownloadState.RETRYING.name, DownloadState.WAITING_NETWORK.name, DownloadState.WAITING_WIFI.name ->
                rt.mutate(id, { it.state == t.state }) { it.copy(state = DownloadState.QUEUED.name, nextRetryAt = null, waitReason = null, portalRecheckAt = null) }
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
                it.copy(state = DownloadState.QUEUED.name, retryCount = 0, retryEpisodeStartedAt = null, nextRetryAt = null, waitReason = null)
            }
        }
        rt.kick()
    }

    override suspend fun saveHostRule(rule: com.powerfast.model.HostRule, username: String?, password: String?, removeCredential: Boolean) {
        val pattern = rule.pattern.trim().lowercase().trimEnd('.')
        val host = pattern.removePrefix("*.")
        val parsed = ("https://" + host).toHttpUrlOrNull()
        require(parsed != null && parsed.host == host && (!pattern.startsWith("*.") || '.' in host)) { "invalid host" }
        require(rule.userAgent == null || Mapping.validHeader("User-Agent", rule.userAgent.orEmpty())) { "invalid User-Agent" }
        val encrypted = if (username != null) {
            require(':' !in username && username.isNotEmpty()) { "invalid username" }
            withContext(Dispatchers.IO) {
                val value = okhttp3.Credentials.basic(username, password.orEmpty(), Charsets.UTF_8)
                SecretBox.encrypt(value) ?: throw IllegalStateException("could not encrypt site credentials")
            }
        } else null
        updateSettings { current ->
            val previous = current.hostRules.firstOrNull { it.pattern == pattern }
            val credential = if (removeCredential) null else encrypted ?: previous?.credentialCipher
            current.copy(hostRules = current.hostRules.filterNot { it.pattern == pattern } +
                rule.copy(pattern = pattern, credentialCipher = credential))
        }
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
            val t = rt.dao.get(r.taskId)
            val speed = listOfNotNull(t?.speedLimit, t?.let { rt.hostRule(it.url)?.speedBytesPerSecond }).minOrNull()
            proxyChanged || old.hostRules != next.hostRules ||
                r.floorBytesPerSec != TaskRunner.floorFor(next.globalSpeedLimitBytesPerSecond, speed)
        }
        rt.kick()
    }

    override suspend fun openTarget(id: Long): String? = withContext(Dispatchers.IO) {
        dao.get(id)?.takeIf { it.state == DownloadState.COMPLETED.name }?.destinationRef
    }

    // ---- R1a increment 2 ----

    override suspend fun refreshLink(id: Long, newUrl: String, headers: Map<String, String>) = withContext(Dispatchers.IO) {
        val url = newUrl.trim()
        require(isHttpUrl(url)) { "only http:// and https:// links are supported" }
        // Stop the transfer first (journal committed through the pause path), then check the new link.
        val wasActive = (dao.get(id)?.state ?: "") in Scheduler.WORK_STATES
        if (rt.scheduler.runner(id) != null) {
            pauseInternal(id)
            val until = System.currentTimeMillis() + 10_000
            while (rt.scheduler.runner(id) != null && System.currentTimeMillis() < until) kotlinx.coroutines.delay(50)
            if (rt.scheduler.runner(id) != null) throw IllegalStateException("the download did not stop in time; try again")
        }
        val t = dao.get(id) ?: throw IllegalArgumentException("no such download")
        val clean = cleanHeaders(headers)
        val transport = try {
            rt.transportFor(t, url, clean)
        } catch (e: IllegalArgumentException) {
            throw IllegalStateException("proxy setting is invalid: ${e.message}")
        }
        when (val r = rt.sources.check(t, url, transport)) {
            is SourceSwitcher.Check.Same -> {
                val secret = clean.filterKeys { Mapping.isSecretHeader(it) }
                val plain = clean.filterKeys { !Mapping.isSecretHeader(it) }
                synchronized(rt.dbLock) {
                    val cur = dao.get(id) ?: return@synchronized
                    val primary = dao.sources(id).firstOrNull { it.mirrorRank == 0 }
                    check(cur.url == t.url && cur.journalSeq == t.journalSeq) { "download changed while checking replacement link" }
                    val carry = UrlKey.sameOrigin(primary?.url ?: cur.url, url)
                    val oldPlain = if (carry) Mapping.fromJson(cur.headersJson) else emptyMap()
                    val oldSecrets = if (carry) Mapping.fromJson(SecretBox.decrypt(cur.secretHeaders)) + rt.memorySecrets[id].orEmpty() else emptyMap()
                    val newSecrets = oldSecrets + secret
                    val unchangedSecrets = carry && secret.isEmpty()
                    val cipher = if (unchangedSecrets) cur.secretHeaders else Mapping.toJson(newSecrets)?.let(SecretBox::encrypt)
                    val progress = cur.journalSeq > 0 && cur.doneBytes > 0
                    rt.db.runInTransaction {
                        dao.update(
                            cur.copy(
                                url = url, finalUrl = r.finalUrl,
                                validator = if (progress) r.validator else cur.validator,
                                probed = progress || cur.dataComplete,
                                headersJson = Mapping.toJson(oldPlain + plain),
                                secretHeaders = cipher,
                                state = if (wasActive || cur.state == DownloadState.FAILED.name) DownloadState.QUEUED.name else cur.state,
                                stateReason = null, errorDetail = null, retryCount = 0, retryEpisodeStartedAt = null, nextRetryAt = null,
                                sizeRechecks = 0, waitReason = null,
                            ),
                        )
                        if (primary != null) dao.updateSource(primary.copy(url = url, validatorValue = r.validator, contentLength = r.total, failureCount = 0, lastStatus = 200))
                        else dao.insertSource(SourceEntity(taskId = id, url = url, mirrorRank = 0, createdAt = System.currentTimeMillis()))
                    }
                    if (!unchangedSecrets) {
                        if (cipher == null && newSecrets.isNotEmpty()) rt.memorySecrets[id] = newSecrets
                        else rt.memorySecrets.remove(id)
                    }
                }
                rt.events.info(id, "LINK_REFRESHED", "verified segments ${r.verifiedSegments}")
                rt.notifier.cancelAll(id)
                rt.kick()
            }
            is SourceSwitcher.Check.Different -> {
                rt.events.warn(id, "LINK_REFRESH_REFUSED", r.why)
                throw LinkMismatchException("the new link does not serve the same file: ${r.why}")
            }
            is SourceSwitcher.Check.Unreachable -> throw java.io.IOException("the new link could not be checked: ${r.why}")
        }
    }

    override suspend fun addMirror(id: Long, url: String) = withContext(Dispatchers.IO) {
        val u = url.trim()
        require(isHttpUrl(u)) { "only http:// and https:// links are supported" }
        synchronized(rt.dbLock) {
            val t = dao.get(id) ?: throw IllegalArgumentException("no such download")
            val sources = dao.sources(id)
            if (u == t.url || sources.any { it.url == u }) return@synchronized
            if (sources.isEmpty()) dao.insertSource(SourceEntity(taskId = id, url = t.url, mirrorRank = 0, createdAt = System.currentTimeMillis()))
            dao.insertSource(SourceEntity(taskId = id, url = u, mirrorRank = dao.maxMirrorRank(id) + 1, userAdded = true, createdAt = System.currentTimeMillis()))
        }
        rt.events.info(id, "MIRROR_ADDED", u)
        Unit
    }

    override suspend fun removeMirror(id: Long, url: String) = withContext(Dispatchers.IO) {
        synchronized(rt.dbLock) { dao.deleteMirror(id, url.trim()) }
    }

    override suspend fun importLinks(bytes: ByteArray): ImportResult = importLinks(LinkListParser.decode(bytes))

    override suspend fun importLinks(text: String): ImportResult = withContext(Dispatchers.IO) {
        val parsed = try {
            LinkListParser.parse(text)
        } catch (e: IllegalArgumentException) {
            return@withContext ImportResult(0, 0, 0, listOf(e.message ?: "unreadable file"))
        }
        var added = 0
        var dup = parsed.duplicatesInFile
        val errors = ArrayList<String>()
        val before = dao.all().map { UrlKey.normalize(it.url) }.toSet()
        for (l in parsed.links) {
            if (UrlKey.normalize(l.url) in before && rt.settingsNow().duplicatePolicy.let { it == ConflictPolicy.ASK || it == ConflictPolicy.SKIP }) {
                dup++
                continue
            }
            try {
                addInternal(AddRequest(url = l.url, fileName = l.fileName, checksum = l.checksum, mirrors = l.mirrors, startPaused = false), interactive = false)
                added++
            } catch (e: Exception) {
                if (errors.size < 20) errors += "${l.url.take(80)}: ${e.message}"
            }
        }
        rt.events.info(null, "IMPORT", "added=$added duplicates=$dup rejected=${parsed.rejectedLines} errors=${errors.size}")
        ImportResult(added, dup, parsed.rejectedLines, errors)
    }

    override suspend fun exportJson(): String = withContext(Dispatchers.IO) {
        val out = Reports.exportJson(System.currentTimeMillis(), appVersion(), SCHEMA_VERSION, rt.loadSettings(), dao.all(), dao.allSources())
        rt.events.info(null, "EXPORT", "tasks=${dao.count()}")
        out
    }

    override suspend fun exportLinks(): String = withContext(Dispatchers.IO) { Reports.linksText(dao.all()) }

    override suspend fun diagnosticReport(): String = withContext(Dispatchers.IO) {
        val ctx = rt.context
        val net = rt.network.state
        val app = linkedMapOf<String, Any?>("package" to ctx.packageName, "version" to appVersion())
        val device = linkedMapOf<String, Any?>(
            "manufacturer" to android.os.Build.MANUFACTURER, "model" to android.os.Build.MODEL,
            "sdk" to android.os.Build.VERSION.SDK_INT, "release" to android.os.Build.VERSION.RELEASE,
            "abis" to android.os.Build.SUPPORTED_ABIS.toList(),
        )
        val state = linkedMapOf<String, Any?>(
            "network" to mapOf("connected" to net.connected, "wifi" to net.wifi, "unmetered" to net.unmetered, "validated" to net.validated, "captivePortal" to net.captivePortal),
            "freeBytes" to rt.freeSpace(),
            "activeTransfers" to rt.activeCount(),
            "host" to mapOf("ready" to rt.hosts.ready, "foregroundClass" to rt.hosts.hasForegroundService),
            "exactAlarmsAllowed" to rt.alarms.canScheduleExact(),
            "alarmMode" to rt.alarms.lastMode?.name,
            "notificationsEnabled" to androidx.core.app.NotificationManagerCompat.from(ctx).areNotificationsEnabled(),
            "databaseRecovery" to rt.recoveryNote,
            "schemaVersion" to SCHEMA_VERSION,
        )
        Reports.diagnostic(System.currentTimeMillis(), app, device, state, rt.loadSettings(), dao.all(), rt.events.recent(DIAGNOSTIC_EVENTS))
    }

    private fun appVersion(): String = try {
        rt.context.packageManager.getPackageInfo(rt.context.packageName, 0).versionName ?: "?"
    } catch (e: Exception) {
        "?"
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

    companion object {
        const val SCHEMA_VERSION = 2
        const val DIAGNOSTIC_EVENTS = 500
    }
}
