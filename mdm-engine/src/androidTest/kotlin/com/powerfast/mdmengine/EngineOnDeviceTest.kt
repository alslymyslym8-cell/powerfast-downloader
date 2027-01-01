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
    private var pageServer: ServerSocket? = null

    @After
    fun tearDown() {
        runCatching { MdmNative.stop() }
        server?.close()
        pageServer?.close()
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

    /** A page with one plain video file, and that file, on loopback: no site, no account, no protection. */
    private fun serveVideoPage(): String {
        val s = ServerSocket(0, 16, InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1))).also { pageServer = it }
        val base = "http://127.0.0.1:${s.localPort}"
        val page = ("<!doctype html><html><head><title>PowerFast helper test</title></head><body>" +
            "<video src=\"$base/clip.mp4\" width=\"640\" height=\"360\" controls></video></body></html>").toByteArray()
        val clip = Random(7).nextBytes(64 * 1024)
        thread(isDaemon = true) {
            while (!s.isClosed) {
                try {
                    s.accept().use { c ->
                        val head = c.getInputStream().bufferedReader().readLine().orEmpty()
                        val video = head.split(' ').getOrNull(1).orEmpty().startsWith("/clip.mp4")
                        val body = if (video) clip else page
                        val type = if (video) "video/mp4" else "text/html; charset=utf-8"
                        val out = c.getOutputStream()
                        out.write("HTTP/1.1 200 OK\r\nContent-Length: ${body.size}\r\nContent-Type: $type\r\nConnection: close\r\n\r\n".toByteArray())
                        if (!head.startsWith("HEAD")) out.write(body)
                        out.flush()
                    }
                } catch (_: Exception) {
                    // closed, or a connection dropped
                }
            }
        }
        return "$base/watch.html"
    }

    /** Runs one of the APK's helper programs and returns its exit code and output (no network, no secrets). */
    private fun run(env: Map<String, String>, vararg command: String): Pair<Int, String> {
        val builder = ProcessBuilder(*command).redirectErrorStream(true)
        builder.environment().putAll(env)
        val process = builder.start()
        process.outputStream.close()
        var text = ""
        val reader = thread { text = process.inputStream.bufferedReader().readText() }
        if (!process.waitFor(120, java.util.concurrent.TimeUnit.SECONDS)) {
            process.destroyForcibly()
            throw AssertionError("${File(command[0]).name} did not end in 120 s")
        }
        reader.join(5_000)
        return process.exitValue() to text.trim()
    }

    /**
     * The helper programs the library carries (HELPERS.md) on a real Android runtime: the system
     * installed them where it lets programs run, each one runs, and the engine finds yt-dlp: a
     * look-up of a page served by this test is answered by yt-dlp, not with "no-ytdlp".
     */
    @Test
    fun helpersRunAndTheEngineFindsYtDlp() {
        assertTrue("libpfmdm.so is not in this build for this CPU", MdmNative.available)
        val lib = File(context.applicationInfo.nativeLibraryDir)
        listOf("libpython.so", "libpython.zip.so", "libqjs.so", "libytdlp.zip.so", "libffmpeg.so", "libffprobe.so").forEach {
            assertTrue("$it is not in ${lib.path} (${lib.list()?.sorted()?.joinToString()}): not packaged, or the native libraries were not extracted", File(lib, it).isFile)
        }

        // ffmpeg, ffprobe and QuickJS need nothing unpacked.
        val libs = mapOf("LD_LIBRARY_PATH" to lib.path)
        run(libs, File(lib, "libffmpeg.so").path, "-hide_banner", "-version").let { (code, text) ->
            assertTrue("ffmpeg -version: exit $code: ${text.take(600)}", code == 0 && text.startsWith("ffmpeg version"))
        }
        run(libs, File(lib, "libffprobe.so").path, "-hide_banner", "-version").let { (code, text) ->
            assertTrue("ffprobe -version: exit $code: ${text.take(600)}", code == 0 && text.startsWith("ffprobe version"))
        }
        run(libs, File(lib, "libqjs.so").path, "-e", "console.log(6 * 7)").let { (code, text) ->
            assertEquals("qjs: exit $code: ${text.take(600)}", "42", text)
        }

        assertEquals("start", 0, MdmNative.start(data.path, downloads.path, cache.path))
        val client = MdmClient(data)
        val api = MdmDownloads(client)
        waitFor("the engine to answer") { client.isRunning() }
        client.turnApiOn()

        // The engine unpacks Python's files once per APK; then Python runs the APK's yt-dlp.
        val helpers = File(data, "helpers")
        waitFor("Python's files to be unpacked into ${helpers.path}", seconds = 180) {
            File(helpers, "unpacked").isFile && File(helpers, "bin/python").exists()
        }
        val home = File(helpers, "python/usr")
        val python = mapOf(
            "LD_LIBRARY_PATH" to "${home.path}/lib:${lib.path}",
            "PYTHONHOME" to home.path,
            "HOME" to helpers.path,
            "TMPDIR" to cache.path,
        )
        run(python, File(lib, "libpython.so").path, File(lib, "libytdlp.zip.so").path, "--version").let { (code, text) ->
            assertTrue("yt-dlp --version: exit $code: ${text.take(600)}", code == 0 && Regex("""\d{4}\.\d{2}\.\d{2}(\.\d+)?""").matches(text))
        }

        // The engine's own look-up, as the app asks for it.
        val page = serveVideoPage()
        var video = api.lookUpVideo(page)
        val token = video.token
        if (video.state == "pending" && token != null) {
            waitFor("the look-up of $page", seconds = 180) {
                video = api.pollVideo(token)
                video.state != "pending"
            }
        }
        val answer = "state=${video.state} message=${video.message} title=${video.title} choices=${video.choices.map { it.label }}"
        assertFalse("the engine found no yt-dlp: $answer", video.message == "no-ytdlp")
        // yt-dlp read the page: a video with its choices, or a video none of whose formats the engine offers.
        assertTrue("yt-dlp did not answer for a plain video page: $answer", video.state == "ready" || video.message == "no-choices")
        if (video.state == "ready") assertTrue("no choices: $answer", video.choices.isNotEmpty())
    }
}
