package com.powerfast.updater

import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import kotlin.coroutines.coroutineContext

/**
 * What the updater asks a download engine to do. [partFile] holds the bytes fetched so far and survives
 * process death; the engine must continue from its length when the server allows a range request, and
 * move it to [target] only when all [expectedSize] bytes are there.
 */
data class ApkDownloadRequest(
    val urls: List<String>,
    val target: File,
    val partFile: File,
    val expectedSize: Long,
    /** Lower-case hex. The updater verifies it again itself; an engine may use it for its own check. */
    val sha256: String,
    val versionCode: Long,
    val allowMetered: Boolean,
)

class DownloadException(val error: UpdateError, message: String, cause: Throwable? = null) : IOException(message, cause)

/**
 * Injected download engine (ADR-015 item 8: the app's own downloader fetches updates, so they resume like
 * any download, take the user's proxy and are counted in the byte ledger). The lead adapts DownloadsApi to
 * this interface in :app; [ResumingHttpDownloader] is the built-in fallback.
 *
 * Contract: suspend until [ApkDownloadRequest.target] is complete, report progress, throw
 * [DownloadException] on failure, and stop promptly on coroutine cancellation leaving the partial file.
 */
fun interface ApkDownloader {
    suspend fun download(request: ApkDownloadRequest, onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit)
}

/** How to continue a partial file. Pure, for tests. */
object ResumePlan {
    sealed interface Action {
        data object StartFresh : Action
        data class Resume(val fromByte: Long) : Action
        data object AlreadyComplete : Action
    }

    fun plan(partLength: Long, expectedSize: Long): Action = when {
        partLength <= 0 -> Action.StartFresh
        partLength == expectedSize -> Action.AlreadyComplete
        partLength > expectedSize -> Action.StartFresh
        else -> Action.Resume(partLength)
    }

    /** True when a 206 answer really continues at [fromByte] ("bytes 100-999/1000"). */
    fun contentRangeStartsAt(contentRange: String?, fromByte: Long): Boolean {
        if (contentRange == null) return false
        val m = Regex("^bytes\\s+(\\d+)-(\\d+)?/(\\d+|\\*)$").find(contentRange.trim()) ?: return false
        return m.groupValues[1].toLongOrNull() == fromByte
    }
}

/**
 * Built-in single-connection downloader with resume (Range) over [HttpFetcher]. Tries each URL in order.
 * A partial file is kept across failures and cancellation; a file that is too long is dropped.
 */
class ResumingHttpDownloader(private val fetcher: HttpFetcher = UrlConnectionFetcher()) : ApkDownloader {

    override suspend fun download(request: ApkDownloadRequest, onProgress: (Long, Long) -> Unit) {
        var last: Exception? = null
        for (url in request.urls) {
            if (!ManifestParser.isHttps(url)) continue
            try {
                fetchOne(url, request, onProgress)
                if (request.partFile.length() != request.expectedSize) {
                    throw DownloadException(UpdateError.DOWNLOAD_FAILED, "Incomplete: ${request.partFile.length()} of ${request.expectedSize}")
                }
                request.target.delete()
                if (!request.partFile.renameTo(request.target)) {
                    throw DownloadException(UpdateError.DOWNLOAD_FAILED, "Could not move the finished file")
                }
                return
            } catch (e: DownloadException) {
                if (e.error == UpdateError.NO_SPACE) throw e
                last = e
            } catch (e: IOException) {
                last = e
            }
        }
        if (last is DownloadException) throw last
        throw DownloadException(UpdateError.DOWNLOAD_FAILED, last?.message ?: "No usable URL", last)
    }

    private suspend fun fetchOne(url: String, request: ApkDownloadRequest, onProgress: (Long, Long) -> Unit) {
        val part = request.partFile
        part.parentFile?.mkdirs()
        var action = ResumePlan.plan(if (part.exists()) part.length() else 0, request.expectedSize)
        if (action == ResumePlan.Action.AlreadyComplete) {
            onProgress(request.expectedSize, request.expectedSize)
            return
        }
        if (action == ResumePlan.Action.StartFresh) part.delete()
        var attempt = 0
        while (true) {
            attempt++
            val from = (action as? ResumePlan.Action.Resume)?.fromByte ?: 0L
            val headers = if (from > 0) mapOf("Range" to "bytes=$from-") else emptyMap()
            fetcher.get(url, headers).use { r ->
                when {
                    r.code == 206 && from > 0 && ResumePlan.contentRangeStartsAt(r.headers["content-range"], from) ->
                        copy(r, part, from, request, onProgress)
                    r.code == 200 -> {
                        // The server ignored the range: start again from zero.
                        copy(r, part, 0, request, onProgress)
                    }
                    (r.code == 416 || r.code == 206) && from > 0 && attempt == 1 -> {
                        part.delete()
                        action = ResumePlan.Action.StartFresh
                        return@use
                    }
                    else -> throw DownloadException(UpdateError.DOWNLOAD_FAILED, "HTTP ${r.code}")
                }
                return
            }
            if (attempt >= 2) throw DownloadException(UpdateError.DOWNLOAD_FAILED, "Range restart failed")
        }
    }

    private suspend fun copy(r: HttpResponse, part: File, from: Long, request: ApkDownloadRequest, onProgress: (Long, Long) -> Unit) {
        RandomAccessFile(part, "rw").use { raf ->
            raf.setLength(from)
            raf.seek(from)
            var done = from
            val buf = ByteArray(64 * 1024)
            onProgress(done, request.expectedSize)
            while (true) {
                coroutineContext.ensureActive()
                val n = r.body.read(buf)
                if (n < 0) break
                if (done + n > request.expectedSize) {
                    raf.setLength(0)
                    throw DownloadException(UpdateError.SIZE_MISMATCH, "Server sent more than the manifest size")
                }
                try {
                    raf.write(buf, 0, n)
                } catch (e: IOException) {
                    if (part.parentFile?.usableSpace?.let { it < buf.size } == true) {
                        throw DownloadException(UpdateError.NO_SPACE, "No space left", e)
                    }
                    throw e
                }
                done += n
                onProgress(done, request.expectedSize)
            }
            raf.fd.sync()
        }
    }
}
