package com.powerfast.core

import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadListener
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.OkHttpTransport
import okhttp3.OkHttpClient
import java.io.File
import kotlin.system.exitProcess

/**
 * Child JVM for [KillResumeTest]: downloads until killed with SIGKILL. Args: url outFile journalDir [readyFile].
 * [readyFile] is created after the first journal commit of this run, so the parent times its kill from the start
 * of the transfer, not from JVM start-up (which varies widely on a loaded CI runner).
 */
object KillChild {
    @JvmStatic
    fun main(args: Array<String>) {
        val (url, outPath, journalDir) = args
        val ready = args.getOrNull(3)?.let(::File)
        val listener = object : DownloadListener {
            @Volatile private var signalled = false

            override fun onCheckpoint(seq: Long, latencyMicros: Long) {
                if (!signalled && ready != null) {
                    signalled = true
                    ready.createNewFile()
                }
            }
        }
        FileChannelStorage.open(File(outPath)).use { storage ->
            val r = SegmentedDownloader(
                "kill", url, OkHttpTransport(OkHttpClient()), storage, FileJournal(File(journalDir), "kill"),
                DownloadConfig(checkpointIntervalMs = 200), listener,
            ).run()
            println("child finished: ${r.status}")
        }
        exitProcess(0)
    }
}
