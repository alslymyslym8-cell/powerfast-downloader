package com.powerfast.protocols

import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import java.io.File
import java.nio.file.Files
import java.security.MessageDigest
import java.util.Collections
import java.util.Random

object TestSupport {
    fun bytes(size: Int, seed: Long = 42): ByteArray = ByteArray(size).also { Random(seed).nextBytes(it) }

    fun sha256(b: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }

    fun tempDir(): File = Files.createTempDirectory("pf-protocols").toFile().also { it.deleteOnExit() }

    /** Small segments and fast retries so tests finish quickly; the checkpoint rules stay those of :core. */
    fun config(connections: Int = 4) = DownloadConfig(
        connections = connections,
        minSegmentSize = 64 * 1024,
        checkpointIntervalMs = 100,
        retryBackoffMs = 20,
        maxRetriesPerSegment = 6,
        speedFloorBytesPerSec = 0,
    )

    class Events : DownloadListener {
        val messages: MutableList<String> = Collections.synchronizedList(ArrayList())
        @Volatile var lastProgress = 0L
        @Volatile var onProgressAt: Pair<Long, () -> Unit>? = null
        override fun onEvent(message: String) { messages += message }
        override fun onProgress(committedOrWritten: Long, total: Long) {
            lastProgress = committedOrWritten
            val hook = onProgressAt
            if (hook != null && committedOrWritten >= hook.first) { onProgressAt = null; hook.second() }
        }
    }

    fun download(
        engine: TransferEngine, url: String, dir: File, taskId: String = "t1", credentials: Credentials = Credentials.Anonymous,
        connections: Int = 4, events: Events = Events(), expected: String? = null, remoteChecksum: Boolean = false, name: String = "out.bin",
        configure: (EngineDownload) -> Unit = {},
    ): EngineDownloadResult {
        val target = RemoteTarget.parse(url)
        val d = EngineDownload(engine, target, credentials, File(dir, name), journal = EngineDownload.fileJournal(File(dir, "journal"), taskId),
            taskId = taskId, config = config(connections), listener = events, expectedChecksum = expected, useRemoteChecksum = remoteChecksum)
        configure(d)
        return d.run()
    }
}
