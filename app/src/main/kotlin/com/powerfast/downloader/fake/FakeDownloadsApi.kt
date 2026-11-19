package com.powerfast.downloader.fake

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.DownloadsApi
import com.powerfast.model.FailureKind
import com.powerfast.model.NetworkRule
import com.powerfast.model.ProbeResult
import com.powerfast.model.SegmentView
import com.powerfast.model.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.min
import kotlin.random.Random

/**
 * In-memory stand-in for the real download service (module :downloads), used until the R1a merge.
 * It simulates progress with a coroutine tick and holds sample items in every [DownloadState].
 * Settings are kept in SharedPreferences so theme and toggles survive a restart in the demo.
 * No network access and no files are written.
 */
class FakeDownloadsApi(context: Context) : DownloadsApi {

    private val prefs = context.applicationContext.getSharedPreferences("fake_downloads_settings", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val random = Random(42)

    private val _settings = MutableStateFlow(loadSettings())
    private val items = MutableStateFlow(sampleItems(System.currentTimeMillis()))
    private val scheduledAt = mutableMapOf<Long, Long>()
    private val speedLimits = mutableMapOf<Long, Long>()
    private val retryCountdown = mutableMapOf<Long, Int>()
    private val verifyCountdown = mutableMapOf<Long, Int>()
    private var nextId = 1000L

    override val downloads: Flow<List<DownloadItem>> = items.asStateFlow()
    override val settings: Flow<Settings> = _settings.asStateFlow()

    init {
        val now = System.currentTimeMillis()
        items.value.filter { it.state == DownloadState.SCHEDULED }.forEach { scheduledAt[it.id] = now + 90_000 }
        items.value.filter { it.state == DownloadState.RETRYING }.forEach { retryCountdown[it.id] = 40 }
        scope.launch {
            while (isActive) {
                delay(TICK_MS)
                tick()
            }
        }
    }

    // ---- DownloadsApi ----

    override suspend fun probe(url: String, headers: Map<String, String>): ProbeResult {
        delay(700)
        val uri = runCatching { Uri.parse(url.trim()) }.getOrNull()
        val scheme = uri?.scheme?.lowercase()
        if (uri == null || (scheme != "http" && scheme != "https") || uri.host.isNullOrBlank()) {
            return ProbeResult(url, "", null, null, false, "Not an http(s) link")
        }
        if (uri.host!!.contains("fail")) return ProbeResult(url, "", null, null, false, "HTTP 404 Not Found")
        val name = uri.lastPathSegment?.takeIf { it.isNotBlank() && it.contains('.') } ?: "download.bin"
        val size = if (url.contains("nosize")) null else 1_048_576L + (url.hashCode().toLong().absoluteValue % 2_000_000_000L)
        return ProbeResult(
            finalUrl = url.trim(),
            fileName = name,
            mimeType = mimeOf(name),
            totalBytes = size,
            resumable = !url.contains("noresume"),
            error = null,
        )
    }

    override suspend fun add(request: AddRequest): Long {
        val probe = probe(request.url, request.headers)
        val s = _settings.value
        val id = nextId++
        val now = System.currentTimeMillis()
        val at = request.scheduledAtMillis
        val state = when {
            request.startPaused -> DownloadState.PAUSED
            at != null && at > now -> DownloadState.SCHEDULED
            else -> DownloadState.QUEUED
        }
        request.scheduledAtMillis?.let { scheduledAt[id] = it }
        request.speedLimitBytesPerSecond?.let { speedLimits[id] = it }
        val name = request.fileName?.takeIf { it.isNotBlank() } ?: probe.fileName.ifBlank { "download.bin" }
        val connections = if (probe.resumable) (request.connections ?: s.defaultConnections) else 1
        val total = probe.totalBytes
        items.update { list ->
            list + DownloadItem(
                id = id, url = request.url.trim(), fileName = name, mimeType = mimeOf(name),
                totalBytes = total, downloadedBytes = 0, bytesPerSecond = 0, etaSeconds = null,
                state = state, failure = null, failureDetail = null, resumable = probe.resumable,
                connections = connections, segments = segmentsFor(total, connections, probe.resumable, 0),
                queuePosition = (list.maxOfOrNull { it.queuePosition } ?: 0) + 1,
                networkRule = request.networkRule ?: s.networkRule, destinationLabel = s.destinationLabel,
                createdAtMillis = now, completedAtMillis = null, checksum = request.checksum, checksumVerified = null,
            )
        }
        return id
    }

    override suspend fun pause(id: Long) = edit(id) {
        if (it.state in PAUSABLE) it.copy(state = DownloadState.PAUSED, bytesPerSecond = 0, etaSeconds = null) else it
    }

    override suspend fun resume(id: Long) = edit(id) {
        if (it.state in RESUMABLE_STATES) {
            scheduledAt.remove(id)
            it.copy(state = DownloadState.QUEUED)
        } else it
    }

    override suspend fun retry(id: Long) = edit(id) {
        if (it.state in setOf(DownloadState.FAILED, DownloadState.CANCELLED, DownloadState.RETRYING)) {
            val restart = it.failure in setOf(FailureKind.SIZE_CHANGED, FailureKind.CHECKSUM_MISMATCH, FailureKind.CANCELLED_BY_USER) || !it.resumable
            it.copy(
                state = DownloadState.QUEUED, failure = null, failureDetail = null, checksumVerified = null,
                downloadedBytes = if (restart) 0 else it.downloadedBytes,
                segments = if (restart) segmentsFor(it.totalBytes, it.connections, it.resumable, 0) else it.segments,
            )
        } else it
    }

    override suspend fun cancel(id: Long) = edit(id) {
        if (it.state != DownloadState.COMPLETED) {
            it.copy(state = DownloadState.CANCELLED, failure = FailureKind.CANCELLED_BY_USER, bytesPerSecond = 0, etaSeconds = null)
        } else it
    }

    override suspend fun delete(id: Long, deleteFile: Boolean) {
        items.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun move(id: Long, toPosition: Int) {
        items.update { list ->
            val sorted = list.sortedBy { it.queuePosition }.toMutableList()
            val index = sorted.indexOfFirst { it.id == id }
            if (index < 0) return@update list
            val item = sorted.removeAt(index)
            sorted.add(toPosition.coerceIn(0, sorted.size), item)
            sorted.mapIndexed { i, d -> d.copy(queuePosition = i + 1) }
        }
    }

    override suspend fun pauseAll() {
        items.update { list -> list.map { if (it.state in PAUSABLE) it.copy(state = DownloadState.PAUSED, bytesPerSecond = 0, etaSeconds = null) else it } }
    }

    override suspend fun resumeAll() {
        items.update { list -> list.map { if (it.state == DownloadState.PAUSED) it.copy(state = DownloadState.QUEUED) else it } }
    }

    override suspend fun updateSettings(transform: (Settings) -> Settings) {
        _settings.update(transform)
        saveSettings(_settings.value)
    }

    /** The demo has no files on disk. */
    override suspend fun openTarget(id: Long): String? = null

    // ---- simulation ----

    private fun edit(id: Long, change: (DownloadItem) -> DownloadItem) {
        items.update { list -> list.map { if (it.id == id) change(it) else it } }
    }

    private fun tick() {
        val now = System.currentTimeMillis()
        val s = _settings.value
        items.update { current ->
            var list = current.sortedBy { it.queuePosition }
            // Scheduled items whose time has come join the queue.
            list = list.map {
                val at = scheduledAt[it.id]
                if (it.state == DownloadState.SCHEDULED && at != null && at <= now) {
                    scheduledAt.remove(it.id); it.copy(state = DownloadState.QUEUED)
                } else it
            }
            // Retrying items count down, then run again.
            list = list.map {
                if (it.state == DownloadState.RETRYING) {
                    val left = (retryCountdown[it.id] ?: 20) - 1
                    if (left <= 0) {
                        retryCountdown.remove(it.id); it.copy(state = DownloadState.RUNNING, failure = null, failureDetail = null)
                    } else {
                        retryCountdown[it.id] = left; it
                    }
                } else it
            }
            // Probing finishes after one tick.
            list = list.map { if (it.state == DownloadState.PROBING) it.copy(state = DownloadState.QUEUED) else it }
            // Fill free slots from the queue.
            var running = list.count { it.state == DownloadState.RUNNING }
            list = list.map {
                if (it.state == DownloadState.QUEUED && running < s.maxParallelDownloads) {
                    running++; it.copy(state = DownloadState.RUNNING)
                } else it
            }
            val globalLimit = s.globalSpeedLimitBytesPerSecond
            val perItemGlobal = globalLimit?.let { it / running.coerceAtLeast(1) }
            list.map { item ->
                when (item.state) {
                    DownloadState.RUNNING -> advance(item, perItemGlobal, now)
                    DownloadState.VERIFYING -> {
                        val left = (verifyCountdown[item.id] ?: 4) - 1
                        if (left > 0) {
                            verifyCountdown[item.id] = left; item
                        } else {
                            verifyCountdown.remove(item.id)
                            val ok = item.checksum?.substringAfter(':')?.startsWith("0000") != true
                            if (ok) item.copy(state = DownloadState.COMPLETED, checksumVerified = true, completedAtMillis = now)
                            else item.copy(state = DownloadState.FAILED, checksumVerified = false, failure = FailureKind.CHECKSUM_MISMATCH,
                                failureDetail = "expected ${item.checksum}\nactual sha256:9f2c…e41a")
                        }
                    }
                    else -> if (item.bytesPerSecond != 0L) item.copy(bytesPerSecond = 0, etaSeconds = null) else item
                }
            }
        }
    }

    private fun advance(item: DownloadItem, globalShare: Long?, now: Long): DownloadItem {
        var speed = (300_000L + random.nextLong(0, 1_700_000L)) * min(item.connections, 8) / 4
        speedLimits[item.id]?.let { speed = min(speed, it) }
        globalShare?.let { speed = min(speed, it) }
        val delta = speed * TICK_MS / 1000
        val total = item.totalBytes ?: UNKNOWN_LENGTH_DEMO_END
        val downloaded = min(total, item.downloadedBytes + delta)
        val segments = growSegments(item.segments, downloaded - item.downloadedBytes)
        if (downloaded >= total) {
            val finished = item.copy(
                downloadedBytes = total, totalBytes = item.totalBytes ?: total, bytesPerSecond = 0, etaSeconds = null,
                segments = segments,
            )
            return if (item.checksum != null) {
                verifyCountdown[item.id] = 4
                finished.copy(state = DownloadState.VERIFYING)
            } else finished.copy(state = DownloadState.COMPLETED, completedAtMillis = now)
        }
        val eta = if (item.totalBytes != null && speed > 0) (total - downloaded) / speed else null
        return item.copy(downloadedBytes = downloaded, bytesPerSecond = speed, etaSeconds = eta, segments = segments)
    }

    private fun growSegments(segments: List<SegmentView>, delta: Long): List<SegmentView> {
        if (segments.isEmpty() || delta <= 0) return segments
        val open = segments.filter { it.committed < it.end - it.start + 1 }
        if (open.isEmpty()) return segments
        var remaining = delta
        val share = delta / open.size + 1
        return segments.map { seg ->
            val length = seg.end - seg.start + 1
            if (seg.committed >= length || remaining <= 0) seg
            else {
                val add = min(min(share, remaining), length - seg.committed)
                remaining -= add
                seg.copy(committed = seg.committed + add)
            }
        }
    }

    // ---- settings persistence (demo only) ----

    private fun loadSettings(): Settings {
        val d = Settings()
        return Settings(
            defaultConnections = prefs.getInt("defaultConnections", d.defaultConnections),
            maxParallelDownloads = prefs.getInt("maxParallelDownloads", d.maxParallelDownloads),
            networkRule = runCatching { NetworkRule.valueOf(prefs.getString("networkRule", null) ?: "") }.getOrDefault(d.networkRule),
            globalSpeedLimitBytesPerSecond = prefs.getLong("globalSpeedLimit", -1L).takeIf { it > 0 },
            autoRetry = prefs.getBoolean("autoRetry", d.autoRetry),
            retryBudgetMinutes = prefs.getInt("retryBudgetMinutes", d.retryBudgetMinutes),
            clipboardOnOpen = prefs.getBoolean("clipboardOnOpen", d.clipboardOnOpen),
            language = prefs.getString("language", d.language) ?: d.language,
            theme = prefs.getString("theme", d.theme) ?: d.theme,
            dynamicColor = prefs.getBoolean("dynamicColor", d.dynamicColor),
            proxy = prefs.getString("proxy", null),
            destinationLabel = prefs.getString("destinationLabel", d.destinationLabel) ?: d.destinationLabel,
        )
    }

    private fun saveSettings(s: Settings) {
        prefs.edit()
            .putInt("defaultConnections", s.defaultConnections)
            .putInt("maxParallelDownloads", s.maxParallelDownloads)
            .putString("networkRule", s.networkRule.name)
            .putLong("globalSpeedLimit", s.globalSpeedLimitBytesPerSecond ?: -1L)
            .putBoolean("autoRetry", s.autoRetry)
            .putInt("retryBudgetMinutes", s.retryBudgetMinutes)
            .putBoolean("clipboardOnOpen", s.clipboardOnOpen)
            .putString("language", s.language)
            .putString("theme", s.theme)
            .putBoolean("dynamicColor", s.dynamicColor)
            .putString("proxy", s.proxy)
            .putString("destinationLabel", s.destinationLabel)
            .apply()
    }

    companion object {
        private const val TICK_MS = 500L
        private const val UNKNOWN_LENGTH_DEMO_END = 48L * 1024 * 1024
        private const val MB = 1024L * 1024

        private val PAUSABLE = setOf(
            DownloadState.QUEUED, DownloadState.PROBING, DownloadState.RUNNING, DownloadState.WAITING_NETWORK,
            DownloadState.WAITING_WIFI, DownloadState.SCHEDULED, DownloadState.RETRYING,
        )
        private val RESUMABLE_STATES = setOf(
            DownloadState.PAUSED, DownloadState.WAITING_NETWORK, DownloadState.WAITING_WIFI, DownloadState.SCHEDULED,
        )

        fun mimeOf(name: String): String? =
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substringAfterLast('.', "").lowercase())

        fun segmentsFor(total: Long?, connections: Int, resumable: Boolean, downloaded: Long): List<SegmentView> {
            if (total == null || total <= 0) return emptyList()
            val n = if (resumable) connections.coerceIn(1, 32) else 1
            val size = total / n
            var left = downloaded
            return (0 until n).map { i ->
                val start = i * size
                val end = if (i == n - 1) total - 1 else start + size - 1
                val len = end - start + 1
                val committed = min(len, left).coerceAtLeast(0)
                left -= committed
                SegmentView(i, start, end, committed)
            }
        }

        /** Spreads [fraction] unevenly over the parts so the segment map looks like a real download. */
        private fun unevenSegments(total: Long, connections: Int, fraction: Double): List<SegmentView> {
            val base = segmentsFor(total, connections, true, 0)
            return base.mapIndexed { i, seg ->
                val len = seg.end - seg.start + 1
                val f = (fraction * (1.4 - (i % 4) * 0.25)).coerceIn(0.0, 1.0)
                seg.copy(committed = (len * f).toLong())
            }
        }

        private fun sampleItems(now: Long): List<DownloadItem> {
            var pos = 0
            fun item(
                id: Long, name: String, total: Long?, done: Double, state: DownloadState,
                failure: FailureKind? = null, detail: String? = null, resumable: Boolean = true, connections: Int = 8,
                rule: NetworkRule = NetworkRule.ANY, ageMin: Long = 30, checksum: String? = null, verified: Boolean? = null,
            ): DownloadItem {
                pos++
                val segments = if (total != null && resumable) unevenSegments(total, connections, done) else segmentsFor(total, 1, false, ((total ?: 0L) * done).toLong())
                val downloaded = if (total == null) (12 * MB) else segments.sumOf { it.committed }.coerceAtMost(total)
                val completed = state == DownloadState.COMPLETED
                return DownloadItem(
                    id = id, url = "https://files.example.org/pub/${Uri.encode(name)}", fileName = name, mimeType = mimeOf(name),
                    totalBytes = total, downloadedBytes = if (completed && total != null) total else downloaded,
                    bytesPerSecond = 0, etaSeconds = null, state = state, failure = failure, failureDetail = detail,
                    resumable = resumable, connections = if (resumable) connections else 1,
                    segments = if (completed && total != null) segmentsFor(total, connections, resumable, total) else segments,
                    queuePosition = pos, networkRule = rule, destinationLabel = "Download/PowerFast",
                    createdAtMillis = now - ageMin * 60_000, completedAtMillis = if (completed) now - (ageMin - 5) * 60_000 else null,
                    checksum = checksum, checksumVerified = verified,
                )
            }
            return listOf(
                item(1, "lecture-arabic-grammar-part3.mp4", 980 * MB, 0.42, DownloadState.RUNNING, rule = NetworkRule.WIFI_ONLY),
                item(2, "debian-13-netinst-arm64.iso", 654 * MB, 0.0, DownloadState.WAITING_WIFI, rule = NetworkRule.WIFI_ONLY),
                item(3, "تقرير الميزانية ٢٠٢٦.pdf", 8_800_000, 0.37, DownloadState.RETRYING, FailureKind.NETWORK, "attempt 3 — connection reset", connections = 4),
                item(4, "podcast-episode-118.mp3", 61 * MB, 0.36, DownloadState.FAILED, FailureKind.HTTP,
                    "HTTP 200 — Content-Type: text/html\nexpected: audio/mpeg\ncaptive-portal check: positive", connections = 4),
                item(5, "physics-term2.zip", 240 * MB, 0.30, DownloadState.PAUSED),
                item(6, "ubuntu-24.04-desktop-amd64.iso", 5_900 * MB, 0.0, DownloadState.QUEUED),
                item(7, "android-sdk-tools.tar.gz", 1_200 * MB, 0.0, DownloadState.SCHEDULED),
                item(8, "firmware-update-v2.bin", 96 * MB, 0.55, DownloadState.WAITING_NETWORK),
                item(9, "live-radio-recording.aac", null, 0.0, DownloadState.RUNNING, resumable = false),
                item(10, "big-dataset-2026.csv", 3_400 * MB, 0.81, DownloadState.FAILED, FailureKind.NO_SPACE, "ENOSPC: 120 MB free, 640 MB needed"),
                item(11, "course-video-week1.mp4", 410 * MB, 0.12, DownloadState.FAILED, FailureKind.LINK_EXPIRED, "HTTP 403 — signed URL expired"),
                item(12, "setup-tool-1.4.exe", 44 * MB, 1.0, DownloadState.FAILED, FailureKind.CHECKSUM_MISMATCH,
                    "expected sha256:0000aa…7c31\nactual   sha256:9f2c…e41a", checksum = "sha256:0000aa7c31", verified = false),
                item(13, "secure-backup.7z", 150 * MB, 0.05, DownloadState.FAILED, FailureKind.PROXY_FAILED_CLOSED, "SOCKS5 127.0.0.1:1080 — connection refused"),
                item(14, "map-tiles-yemen.zip", 720 * MB, 0.64, DownloadState.FAILED, FailureKind.SIZE_CHANGED, "ETag changed; Content-Length 720 MB → 731 MB"),
                item(15, "old-notes.txt", 2 * MB, 0.2, DownloadState.CANCELLED, FailureKind.CANCELLED_BY_USER, connections = 1),
                item(16, "photo-archive-2025.zip", 1_350 * MB, 1.0, DownloadState.COMPLETED, ageMin = 600,
                    checksum = "sha256:3b7d4f19c2a8e6f0d5b1a9c7e3f2d8b6a4c0e9f7d5b3a1c8e6f4d2b0a9c7e5f3", verified = true),
                item(17, "quran-recitation-al-baqarah.mp3", 118 * MB, 1.0, DownloadState.COMPLETED, ageMin = 1500),
                item(18, "app-release-notes.pdf", 1_400_000, 1.0, DownloadState.COMPLETED, ageMin = 3000, connections = 1),
                item(19, "small-test-file.zip", 6 * MB, 0.97, DownloadState.RUNNING, connections = 4),
            )
        }
    }
}
