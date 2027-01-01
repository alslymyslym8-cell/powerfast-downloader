package com.powerfast.downloader.integration

import android.content.Context
import com.powerfast.core.unique.AppDelta
import com.powerfast.core.unique.ChannelBlocks
import com.powerfast.core.unique.RangeReader
import com.powerfast.updater.ApkDownloadRequest
import com.powerfast.updater.ApkDownloader
import com.powerfast.updater.HttpFetcher
import com.powerfast.updater.ResumingHttpDownloader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import java.io.RandomAccessFile
import kotlin.coroutines.coroutineContext

/**
 * X21: builds the new APK from the installed one and fetches only what changed. The result must have exactly the
 * SHA-256 of the manifest; in every other case the whole file is downloaded as before.
 */
internal class DeltaDownloader(private val app: Context, private val fetcher: HttpFetcher) : ApkDownloader {
    private val whole = ResumingHttpDownloader(fetcher)

    override suspend fun download(request: ApkDownloadRequest, onProgress: (Long, Long) -> Unit) {
        // A whole download that has already started is cheaper to finish.
        if (request.partFile.length() == 0L && withContext(Dispatchers.IO) { rebuild(request, onProgress) }) return
        whole.download(request, onProgress)
    }

    private suspend fun rebuild(r: ApkDownloadRequest, onProgress: (Long, Long) -> Unit): Boolean {
        val url = r.urls.firstOrNull { it.startsWith("https://") } ?: return false
        val context = coroutineContext
        val work = File(r.target.parentFile, r.target.name + ".delta")
        val remote = object : RangeReader {
            override val size: Long get() = r.expectedSize
            override fun open(from: Long, length: Long): InputStream {
                val a = fetcher.get(url, mapOf("Range" to "bytes=$from-${from + length - 1}"))
                if (a.code != 206 || a.headers["content-range"]?.startsWith("bytes $from-") != true) { a.close(); throw IOException("no parts") }
                return object : java.io.FilterInputStream(a.body) { override fun close() = a.close() }
            }
        }
        try {
            work.parentFile?.mkdirs()
            val good = FileInputStream(app.applicationInfo.sourceDir).use { old ->
                RandomAccessFile(work, "rw").use { raf ->
                    raf.setLength(0)
                    AppDelta.build(ChannelBlocks(old.channel), remote, ChannelBlocks(raf.channel), r.sha256, { !context.ensureOpen() }) { onProgress(it, r.expectedSize) }
                }
            }
            if (!good) return false
            r.target.delete()
            return work.renameTo(r.target)
        } catch (e: IOException) {
            context.ensureActive()
            return false
        } finally {
            work.delete()
        }
    }

    private fun kotlin.coroutines.CoroutineContext.ensureOpen(): Boolean = this[kotlinx.coroutines.Job]?.isActive != false
}
