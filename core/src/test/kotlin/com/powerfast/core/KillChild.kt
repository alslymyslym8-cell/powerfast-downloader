package com.powerfast.core

import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.OkHttpTransport
import okhttp3.OkHttpClient
import java.io.File
import kotlin.system.exitProcess

/** Child JVM for [KillResumeTest]: downloads until killed with SIGKILL. Args: url outFile journalDir. */
object KillChild {
    @JvmStatic
    fun main(args: Array<String>) {
        val (url, outPath, journalDir) = args
        FileChannelStorage.open(File(outPath)).use { storage ->
            val r = SegmentedDownloader(
                "kill", url, OkHttpTransport(OkHttpClient()), storage, FileJournal(File(journalDir), "kill"),
                DownloadConfig(checkpointIntervalMs = 200),
            ).run()
            println("child finished: ${r.status}")
        }
        exitProcess(0)
    }
}
