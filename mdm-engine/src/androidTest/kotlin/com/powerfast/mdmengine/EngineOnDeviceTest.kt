package com.powerfast.mdmengine

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import android.content.Context
import com.powerfast.mdm.MdmClient
import com.powerfast.mdm.MdmDownloads
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadState
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.security.MessageDigest
import kotlin.concurrent.thread
import kotlin.random.Random

/**
 * The engine library on a real Android runtime: it loads, starts, answers, downloads over plain HTTP
 * from this test and over HTTPS from the internet (Android's certificate checks), stops and restarts.
 */
@RunWith(AndroidJUnit4::class)
class EngineOnDeviceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val data = File(context.filesDir, "mdm-data")
    private val downloads = File(context.getExternalFilesDir(null) ?: context.filesDir, "mdm-downloads")
    private val cache = File(context.cacheDir, "mdm")
    private var server: ServerSocket? = null

    @After
    fun tearDown() {
        runCatching { MdmNative.stop() }
        server?.close()
    }

    private fun waitFor(what: String, seconds: Int = 60, test: () -> Boolean) {
        repeat(seconds * 10) { if (test()) return; Thread.sleep(100) }
        // One line: the Gradle log keeps only the start of a failure's message.
        throw AssertionError(("timed out waiting for $what\n" + diagnosis()).replace("\n", " ¦ "))
    }

    /** What the engine left behind, for a failure's message: its files and the tail of its logs. No tokens. */
    private fun diagnosis(): String = buildString {
        appendLine("data folder: " + (data.list()?.sorted()?.joinToString() ?: "missing"))
        appendLine("ipc.json exists: " + File(data, "ipc.json").exists())
        appendLine("ipc.json keys: " + runCatching { Regex("\"(\\w+)\"\\s*:").findAll(File(data, "ipc.json").readText()).map { it.groupValues[1] }.joinToString() }.getOrElse { "unreadable: $it" })
        appendLine("a list question now: " + runCatching { MdmClient(data).ask(mapOf("query" to "list")).keys.toString() }.getOrElse { "${it.javaClass.simpleName}: ${it.message} (cause: ${it.cause})" })
        data.walkTopDown().filter { it.isFile && (it.extension == "log" || it.parentFile?.name == "logs") }.forEach { f ->
            appendLine("--- ${f.relativeTo(data)} (${f.length()} bytes)")
            appendLine(runCatching { f.readText().takeLast(6000) }.getOrElse { "unreadable: $it" })
        }
        val logcat = runCatching {
            ProcessBuilder("logcat", "-d", "-t", "400").redirectErrorStream(true).start().inputStream.bufferedReader().readText()
        }.getOrDefault("")
        appendLine("--- logcat (lines that mention the engine or a crash)")
        logcat.lineSequence().filter { l -> listOf("pfmdm", "mdm", "rust", "panic", "FATAL", "DEBUG   ", "libc", "linker", "rustls", "platformverifier").any { it in l } }
            .toList().takeLast(120).forEach { appendLine(it) }
    }

    /** A one-file HTTP server on loopback: GET and HEAD, no ranges. */
    private fun serve(payload: ByteArray): String {
        val s = ServerSocket(0, 16, InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1))).also { server = it }
        thread(isDaemon = true) {
            while (!s.isClosed) {
                try {
                    s.accept().use { c ->
                        val head = c.getInputStream().bufferedReader().readLine().orEmpty()
                        val out = c.getOutputStream()
                        out.write("HTTP/1.1 200 OK\r\nContent-Length: ${payload.size}\r\nContent-Type: application/octet-stream\r\nConnection: close\r\n\r\n".toByteArray())
                        if (!head.startsWith("HEAD")) out.write(payload)
                        out.flush()
                    }
                } catch (_: Exception) {
                    // closed, or the engine dropped a probe connection
                }
            }
        }
        return "http://127.0.0.1:${s.localPort}/device-test.bin"
    }

    private fun sha(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }

    @Test
    fun engineStartsDownloadsAndStops() {
        assertTrue("libpfmdm.so is not in this build for this CPU", MdmNative.available)
        assertEquals("start", 0, MdmNative.start(data.path, downloads.path, cache.path))
        val client = MdmClient(data)
        val api = MdmDownloads(client)
        waitFor("the engine to answer") { client.isRunning() }
        client.turnApiOn()
        assertEquals("a second start while running", 0, MdmNative.start(data.path, downloads.path, cache.path))

        // Plain HTTP from this test.
        val payload = Random(11).nextBytes(3 * 1024 * 1024)
        val url = serve(payload)
        api.add(AddRequest(url = url))
        waitFor("the loopback download") { api.snapshot().downloads.firstOrNull { it.url == url }?.state == DownloadState.COMPLETED }
        val local = api.snapshot().downloads.first { it.url == url }
        assertEquals(sha(payload), sha(File(local.destinationLabel).readBytes()))

        // HTTPS from the internet: proves the certificate checks are wired to Android's.
        val https = "https://raw.githubusercontent.com/github/gitignore/main/Rust.gitignore"
        api.add(AddRequest(url = https))
        waitFor("the HTTPS download", seconds = 120) {
            val row = api.snapshot().downloads.firstOrNull { it.url == https }
            if (row?.state == DownloadState.FAILED) throw AssertionError("HTTPS download failed: ${row.failureDetail}")
            row?.state == DownloadState.COMPLETED
        }
        assertTrue(File(api.snapshot().downloads.first { it.url == https }.destinationLabel).length() > 0)

        // Stop, then start again in the same process: the list is kept.
        MdmNative.stop()
        assertFalse("ipc.json is removed on stop", File(data, "ipc.json").exists())
        assertFalse(client.isRunning())
        assertEquals("restart", 0, MdmNative.start(data.path, downloads.path, cache.path))
        waitFor("the engine to answer again") { client.isRunning() }
        assertTrue(api.snapshot().downloads.any { it.url == url && it.state == DownloadState.COMPLETED })
    }
}
