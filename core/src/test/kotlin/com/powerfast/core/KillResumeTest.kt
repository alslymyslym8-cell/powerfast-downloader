package com.powerfast.core

import com.powerfast.core.TestSupport.MIB
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.testserver.FaultServer
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Timeout
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.Random
import java.util.concurrent.TimeUnit

/**
 * R0 exit 5 (JVM part, file back-end): a segmented download resumes byte-exact after repeated
 * kill -9 (Process.destroyForcibly sends SIGKILL on Linux). The device back-ends (MediaStore, SAF)
 * are covered by the spikes app (S2 device part).
 */
@Timeout(value = 300, unit = TimeUnit.SECONDS)
class KillResumeTest {
    @TempDir lateinit var dir: File

    @Test
    fun resumesByteExactAfterRepeatedSigkill() {
        val cp = System.getProperty("powerfast.testClasspath")
        val java = System.getProperty("powerfast.javaBin")
        assumeTrue(cp != null && java != null, "run through Gradle")
        FaultServer().use { server ->
            val size = 24 * MIB
            // 4 × 500 kB/s: the transfer outlasts the eight kills, so every kill hits a running task (IR-10 #24).
            val url = server.url("/f/kill/$size?rate=500000")
            val out = File(dir, "out.bin")
            val jdir = File(dir, "journal")
            val rnd = Random(7)
            val progress = ArrayList<Long>()
            val ready = File(dir, "child.ready")
            repeat(8) { i ->
                ready.delete()
                val p = ProcessBuilder(java, "-cp", cp, "com.powerfast.core.KillChild", url, out.absolutePath, jdir.absolutePath, ready.absolutePath)
                    .redirectErrorStream(true).redirectOutput(File(dir, "child$i.log")).start()
                // Kill time counts from the child's first journal commit (its transfer start), not from JVM start-up:
                // on a loaded CI runner start-up alone can exceed the whole kill window.
                val until = System.nanoTime() + 60_000_000_000L
                while (!ready.exists() && p.isAlive && System.nanoTime() < until) Thread.sleep(20)
                assertTrue(ready.exists(), "child $i reached its first journal commit: " + File(dir, "child$i.log").readText())
                Thread.sleep(700L + rnd.nextInt(900))
                p.destroyForcibly()
                p.waitFor()
                progress += FileJournal(jdir, "kill").load()?.committedBytes ?: 0L
            }
            println("committed bytes after each kill: $progress")
            val (r, file) = com.powerfast.core.storage.FileChannelStorage.open(out).use { storage ->
                com.powerfast.core.engine.SegmentedDownloader(
                    "kill", url, OkHttpTransport(OkHttpClient()), storage, FileJournal(jdir, "kill"), DownloadConfig(checkpointIntervalMs = 200),
                ).run() to out
            }
            assertEquals(DownloadStatus.COMPLETE, r.status, r.message)
            assertTrue(progress.last() > 0, "the killed children made committed progress")
            assertTrue(progress.last() < size, "the last kill hit an unfinished task: ${progress.last()} of $size")
            assertEquals(TestSupport.expected(size), TestSupport.sha256(file))
        }
    }
}
