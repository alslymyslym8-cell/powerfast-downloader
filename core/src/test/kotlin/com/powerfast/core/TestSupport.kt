package com.powerfast.core

import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.DownloadResult
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.Transport
import java.io.File
import java.security.MessageDigest

object TestSupport {
    const val MIB = 1L shl 20

    fun sha256(file: File): String = com.powerfast.testserver.FaultServer.sha256(file)

    fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    fun expected(size: Long, seed: Long = 42): String = com.powerfast.testserver.FaultServer.expectedSha256(seed, size)

    /** Runs one download to the end (or failure) into [dir]/out.bin. */
    fun download(
        dir: File,
        url: String,
        transport: Transport,
        config: DownloadConfig = DownloadConfig(checkpointIntervalMs = 200),
        taskId: String = "t1",
        log: Boolean = false,
    ): Pair<DownloadResult, File> {
        val out = File(dir, "out.bin")
        val listener = object : DownloadListener {
            override fun onEvent(message: String) {
                if (log) println("[$taskId] $message")
            }
        }
        FileChannelStorage.open(out).use { storage ->
            val d = SegmentedDownloader(taskId, url, transport, storage, FileJournal(File(dir, "journal"), taskId), config, listener)
            return d.run() to out
        }
    }
}
