package com.powerfast.mdm

import com.powerfast.core.util.Json
import com.powerfast.model.AddRequest
import com.powerfast.model.DownloadState
import com.powerfast.model.FailureKind
import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.random.Random

class MdmBridgeTest {

    /** An engine stand-in: answers each connection's one line with [answer] of what it was sent. */
    private fun fakeEngine(dir: File, token: String = "secret-token", answer: (Map<String, Any?>) -> String): ServerSocket {
        val server = ServerSocket(0, 8, InetAddress.getLoopbackAddress())
        File(dir, "ipc.json").writeText(Json.stringify(mapOf("port" to server.localPort, "token" to token)))
        thread(isDaemon = true) {
            while (!server.isClosed) {
                try {
                    server.accept().use { s ->
                        val line = s.getInputStream().bufferedReader().readLine() ?: return@use
                        s.getOutputStream().write((answer(Json.parseObject(line)) + "\n").toByteArray())
                    }
                } catch (_: Exception) {
                    return@thread
                }
            }
        }
        return server
    }

    @Test
    fun `sends the token and leaves out empty fields`(@TempDir dir: File) {
        var seen: Map<String, Any?> = emptyMap()
        fakeEngine(dir) { seen = it; "ok" }.use {
            MdmDownloads(MdmClient(dir)).add(AddRequest(url = "https://example.com/a.bin", headers = mapOf("Referer" to "https://example.com/", "Cookie" to "k=v")))
        }
        assertEquals("secret-token", seen["token"])
        assertEquals("https://example.com/a.bin", seen["url"])
        assertEquals("https://example.com/", seen["referer"])
        assertEquals("k=v", seen["cookies"])
        assertFalse(seen.containsKey("name"))
        assertFalse(seen.containsKey("category"))
    }

    @Test
    fun `turns the engine's refusals into errors without the token`(@TempDir dir: File) {
        fakeEngine(dir) { "denied" }.use {
            val e = assertThrows(MdmException::class.java) { MdmClient(dir).ask(mapOf("query" to "list")) }
            assertEquals("denied", e.code)
            assertFalse(e.message!!.contains("secret-token"))
        }
        fakeEngine(dir) { """{"error":"the API is off","code":"api-off"}""" }.use {
            val e = assertThrows(MdmException::class.java) { MdmClient(dir).ask(mapOf("query" to "list")) }
            assertEquals("api-off", e.code)
        }
    }

    @Test
    fun `says not running without an engine`(@TempDir dir: File) {
        assertFalse(MdmClient(dir).isRunning())
        assertEquals("not-running", assertThrows(MdmException::class.java) { MdmClient(dir).ask(emptyMap()) }.code)
        File(dir, "ipc.json").writeText("""{"port":1,"token":"t"}""")
        assertFalse(MdmClient(dir, timeoutMillis = 500).isRunning())
    }

    @Test
    fun `maps the engine's list onto the model`(@TempDir dir: File) {
        val list = """{"downloads":[
            {"id":1,"file":"a.bin","url":"https://e.com/a.bin","path":"/d/a.bin","status":"Downloading","size":100,"downloaded":40,"speed":10,"left":6},
            {"id":2,"file":"b.bin","url":"https://e.com/b.bin","path":"/d/b.bin","status":"Error","size":null,"downloaded":0,"speed":0,"error":"the server answered 404 Not Found"},
            {"id":3,"file":"c.bin","url":"https://e.com/c.bin","path":"/d/c.bin","status":"Complete","size":5,"downloaded":5,"speed":0,"finished":1700000000}
          ],"speed":10,"queues":[{"name":"Main download queue","running":true,"ids":[1]}],"categories":[{"key":"Video","name":"Video"}],"free":123}"""
            .replace("\n", "")
        fakeEngine(dir) { list }.use {
            val snap = MdmDownloads(MdmClient(dir)).snapshot()
            assertEquals(listOf(DownloadState.RUNNING, DownloadState.FAILED, DownloadState.COMPLETED), snap.downloads.map { it.state })
            assertEquals(6L, snap.downloads[0].etaSeconds)
            assertNull(snap.downloads[1].totalBytes)
            assertEquals(FailureKind.HTTP, snap.downloads[1].failure)
            assertEquals(1_700_000_000_000L, snap.downloads[2].completedAtMillis)
            assertEquals(MdmQueue("Main download queue", true, listOf(1L)), snap.queues.single())
            assertEquals(listOf("Video"), snap.categories)
            assertEquals(123L, snap.freeBytes)
        }
    }

    @Test
    fun `sends device and video commands in the engine's shape`(@TempDir dir: File) {
        val seen = mutableListOf<Map<String, Any?>>()
        fakeEngine(dir) { seen += it; """{"paired":[],"found":[],"sending":0,"state":"pending","token":"t1"}""" }.use {
            val api = MdmDownloads(MdmClient(dir))
            api.pairWith("192.168.1.20", "12345678")
            api.sendTo("phone", listOf(4L))
            assertEquals("pending", api.lookUpVideo("https://example.com/watch").state)
            api.pickVideo("t1", 2, subtitleCode = "ar")
        }
        assertEquals(mapOf("do" to "pair", "address" to "192.168.1.20", "code" to "12345678"), seen[0]["send_to"])
        assertEquals("send", (seen[1]["send_to"] as Map<*, *>)["do"])
        assertEquals("https://example.com/watch", (seen[2]["video_lookup"] as Map<*, *>)["address"])
        assertEquals("ar", (seen[3]["video_pick"] as Map<*, *>)["sub_lang"])
    }

    /** The real engine (MDM_ENGINE_BIN = its program): a download with a pause and a resume, checked by SHA-256. */
    @Test
    fun `drives the real engine through a paused and resumed download`(@TempDir dir: File) {
        val bin = System.getenv("MDM_ENGINE_BIN").orEmpty()
        assumeTrue(bin.isNotEmpty() && File(bin).canExecute(), "MDM_ENGINE_BIN is not set: live test skipped")
        val payload = Random(7).nextBytes(24 * 1024 * 1024)
        val files = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
        files.createContext("/sample.bin") { ex ->
            val range = Regex("""bytes=(\d+)-(\d*)""").find(ex.requestHeaders.getFirst("Range").orEmpty())
            val start = range?.groupValues?.get(1)?.toInt() ?: 0
            val end = range?.groupValues?.get(2)?.takeIf { it.isNotEmpty() }?.toInt() ?: (payload.size - 1)
            ex.responseHeaders.add("Accept-Ranges", "bytes")
            ex.responseHeaders.add("ETag", "\"pf-test\"")
            if (range != null) ex.responseHeaders.add("Content-Range", "bytes $start-$end/${payload.size}")
            if (ex.requestMethod == "HEAD") {
                ex.responseHeaders.add("Content-Length", (end - start + 1).toString())
                ex.sendResponseHeaders(if (range != null) 206 else 200, -1)
                ex.close()
                return@createContext
            }
            ex.sendResponseHeaders(if (range != null) 206 else 200, (end - start + 1).toLong())
            try {
                ex.responseBody.use { out ->
                    var at = start
                    while (at <= end) { // slow, so that the pause lands mid-download
                        val next = minOf(at + 256 * 1024, end + 1)
                        out.write(payload, at, next - at)
                        out.flush()
                        at = next
                        Thread.sleep(15)
                    }
                }
            } catch (_: Exception) {
                // The engine dropped the connection (pause).
            }
        }
        files.executor = java.util.concurrent.Executors.newCachedThreadPool()
        files.start()
        val data = File(dir, "data").apply { mkdirs() }
        val downloads = File(dir, "downloads").apply { mkdirs() }
        val engine = ProcessBuilder(bin, "--headless", "--data", data.path, "--downloads", downloads.path)
            .apply { environment()["MDM_DATA_DIR"] = data.path; environment()["MDM_REMOTE"] = "off" }
            .redirectErrorStream(true).redirectOutput(File(dir, "engine.log")).start()
        try {
            val client = MdmClient(data)
            val api = MdmDownloads(client)
            val url = "http://127.0.0.1:${files.address.port}/sample.bin"
            fun waitFor(what: String, test: () -> Boolean) {
                repeat(300) { if (test()) return; Thread.sleep(100) }
                throw AssertionError("timed out waiting for $what\n" + File(dir, "engine.log").readText().takeLast(2000))
            }
            fun row() = api.snapshot().downloads.firstOrNull { it.url == url }
            waitFor("the engine") { client.isRunning() }
            client.turnApiOn()
            api.add(AddRequest(url = url))
            waitFor("the first megabyte") { (row()?.downloadedBytes ?: 0) > 1024 * 1024 }
            val id = row()!!.id
            api.pause(listOf(id))
            waitFor("the pause") { row()?.state == DownloadState.PAUSED }
            assertTrue(row()!!.downloadedBytes < payload.size, "the pause came before the end")
            api.start(listOf(id))
            waitFor("the end") { row()?.state == DownloadState.COMPLETED }
            fun sha(b: ByteArray) = MessageDigest.getInstance("SHA-256").digest(b).joinToString("") { "%02x".format(it) }
            assertEquals(sha(payload), sha(File(row()!!.destinationLabel).readBytes()))
            assertTrue(api.devices().paired.isEmpty())
            api.remove(listOf(id))
            assertNull(row())
        } finally {
            engine.destroy()
            if (!engine.waitFor(10, TimeUnit.SECONDS)) engine.destroyForcibly()
            files.stop(0)
        }
    }
}
