package com.powerfast.protocols

import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.DownloadResult
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.journal.Journal
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.storage.Storage
import com.powerfast.core.util.Checksums
import java.io.File

/** Result of the post-download integrity check. */
enum class Integrity {
    /** The file's digest equals the expected value. */
    VERIFIED,
    /** The digest differs: the file must not be presented as complete. */
    MISMATCH,
    /** No expected value was given (or it could not be parsed) and the server offers no checksum. */
    NOT_CHECKED,
}

data class EngineDownloadResult(val download: DownloadResult, val integrity: Integrity, /** "algorithm:hex" that was compared, if any. */ val checkedAgainst: String?)

/**
 * One download of one remote file through a [TransferEngine], on `:core`'s segmented engine: parallel
 * ranged reads, journal, checkpoints, retry, pause and resume are `:core`'s. This class only adds the
 * integrity step: after completion the file is hashed and compared with [expectedChecksum]
 * ("sha256:<hex>", as `:core` `Checksums` parses it) or, when none is given and [useRemoteChecksum] is
 * set, with the checksum the server computes itself (FTP XSHA256/HASH).
 *
 * `:downloads` normally builds the same pieces with its own Storage (MediaStore/SAF) and Room journal;
 * this file-based form is what the JVM tests use and what a desktop build would use.
 */
class EngineDownload(
    private val engine: TransferEngine,
    private val target: RemoteTarget,
    private val credentials: Credentials,
    private val destination: File,
    private val storage: Storage = FileChannelStorage.open(destination),
    private val journal: Journal,
    taskId: String,
    config: DownloadConfig = DownloadConfig(),
    listener: DownloadListener = object : DownloadListener {},
    private val expectedChecksum: String? = null,
    private val useRemoteChecksum: Boolean = false,
) {
    private val transport = EngineTransport(engine, target, credentials)
    private val downloader = SegmentedDownloader(taskId, target.redactedUrl, transport, storage, journal, config, listener)

    /** Why the server or the engine finally refused (wrong login, not found, untrusted certificate or host key), if it did. */
    val refusal: java.io.IOException? get() = transport.lastRefusal

    @Volatile private var stop = false

    /** Stops the transfer by closing its connections; [run] then returns PAUSED and can be called again later on a new instance. */
    fun pause() {
        stop = true
        downloader.pause()
    }

    fun run(): EngineDownloadResult {
        val result = try { downloader.run() } finally { storage.close() }
        if (result.status != DownloadStatus.COMPLETE) return EngineDownloadResult(result, Integrity.NOT_CHECKED, null)
        var expected = Checksums.parse(expectedChecksum)
        if (expected == null && useRemoteChecksum) {
            val remote = try { engine.remoteChecksum(target, credentials, "SHA-256") } catch (_: java.io.IOException) { null }
            expected = remote?.let { Checksums.parse("sha256:$it") }
        }
        if (expected == null) return EngineDownloadResult(result, Integrity.NOT_CHECKED, null)
        val actual = Checksums.digest(destination, expected.algorithm) { stop } ?: return EngineDownloadResult(result, Integrity.NOT_CHECKED, expected.toString())
        return EngineDownloadResult(result, if (actual == expected.hex) Integrity.VERIFIED else Integrity.MISMATCH, expected.toString())
    }

    companion object {
        fun fileJournal(dir: File, taskId: String): Journal = FileJournal(dir, taskId)
    }
}
