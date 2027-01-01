package com.powerfast.mdmui

import com.powerfast.core.util.Json
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.nio.file.Files
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

fun tempDir(): File = Files.createTempDirectory("mdm-test").toFile().also { it.deleteOnExit() }

fun foldersIn(root: File) = MdmFolders(File(root, "data"), File(root, "downloads"), File(root, "cache"))

/** The native side on the JVM. [onStart] stands for what the engine does once started (write ipc.json, listen). */
class FakeNative(
    override var available: Boolean = true,
    var startCode: Int = 0,
    var throwOnStart: Throwable? = null,
    var onStart: (dataDir: String) -> Unit = {},
    var onStop: () -> Unit = {},
) : MdmNativePort {
    val calls = CopyOnWriteArrayList<String>()

    override fun start(dataDir: String, downloadsDir: String, cacheDir: String): Int {
        calls += "start"
        throwOnStart?.let { throw it }
        if (startCode == 0) onStart(dataDir)
        return startCode
    }

    override fun stop() {
        calls += "stop"
        onStop()
    }
}

/**
 * An engine stand-in on a loopback socket, speaking the one-line protocol of :mdm-bridge: it writes ipc.json
 * into [dataDir] and answers each request with [answer]. The API is off until asked for, as in the engine.
 */
class FakeEngine(private val dataDir: File, private val token: String = "test-token") : AutoCloseable {
    val requests = CopyOnWriteArrayList<Map<String, Any?>>()
    @Volatile var apiOn = false
    @Volatile var list: String = """{"downloads":[],"speed":0,"queues":[],"categories":[]}"""
    @Volatile var answer: (Map<String, Any?>) -> String? = { null }
    private var server: ServerSocket? = null

    fun listen() {
        val s = ServerSocket(0, 8, InetAddress.getLoopbackAddress())
        server = s
        dataDir.mkdirs()
        File(dataDir, "ipc.json").writeText(Json.stringify(mapOf("port" to s.localPort, "token" to token)))
        thread(isDaemon = true) {
            while (!s.isClosed) {
                try {
                    s.accept().use { c ->
                        val line = c.getInputStream().bufferedReader().readLine() ?: return@use
                        val q = Json.parseObject(line)
                        requests += q
                        val out = when {
                            q["token"] != token -> "denied"
                            q["api"] == true -> { apiOn = true; "ok" }
                            !apiOn -> """{"error":"the API is off","code":"api-off"}"""
                            else -> answer(q) ?: if (q["query"] == "list") list else "ok"
                        }
                        c.getOutputStream().write((out.replace("\n", " ") + "\n").toByteArray())
                    }
                } catch (_: Exception) {
                    return@thread
                }
            }
        }
    }

    override fun close() {
        server?.close()
        server = null
        apiOn = false
        File(dataDir, "ipc.json").delete()
    }
}
