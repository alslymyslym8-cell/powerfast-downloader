package com.powerfast.mdm

import com.powerfast.core.util.Json
import com.powerfast.core.util.Json.int
import com.powerfast.core.util.Json.str
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket

/** The engine answered with an error, refused the request, or is not running. */
class MdmException(message: String, val code: String? = null) : IOException(message)

/**
 * One question to the MDM engine, one answer: a JSON line over a loopback socket.
 * The engine writes its port and a token to `ipc.json` in its data folder when it starts; both are read
 * again for every question, so a restarted engine is found without telling this client.
 * The token is never logged or put in an exception.
 */
class MdmClient(private val dataDir: File, private val timeoutMillis: Int = 20_000) {

    /** True when an engine is listening (its `ipc.json` is there and it answers), its API on or off. */
    fun isRunning(): Boolean = try {
        ask(mapOf("query" to "list"))
        true
    } catch (e: MdmException) {
        e.code == API_OFF
    } catch (_: IOException) {
        false
    }

    /** The engine's automation API is off until asked for; PowerFast turns it on once the engine is up. */
    fun turnApiOn() {
        ask(mapOf("api" to true))
    }

    /** Sends [fields] and returns the answer's object. `ok` alone comes back as `{"ok": true}`. */
    fun ask(fields: Map<String, Any?>): Map<String, Any?> {
        val endpoint = try {
            Json.parseObject(File(dataDir, "ipc.json").readText())
        } catch (_: Exception) {
            throw MdmException("The engine is not running.", "not-running")
        }
        val port = endpoint.int("port") ?: throw MdmException("The engine is not running.", "not-running")
        val token = endpoint.str("token") ?: throw MdmException("The engine is not running.", "not-running")
        val line = try {
            Socket().use { socket ->
                socket.soTimeout = timeoutMillis
                socket.connect(InetSocketAddress(LOOPBACK_V4, port), timeoutMillis)
                socket.getOutputStream().apply {
                    write((Json.stringify(fields.filterValues { it != null } + ("token" to token)) + "\n").toByteArray())
                    flush()
                }
                readLine(socket)
            }
        } catch (e: MdmException) {
            throw e
        } catch (e: IOException) {
            throw MdmException("The engine did not answer: ${e.javaClass.simpleName}: ${e.message}", "not-running")
        }
        return when (val text = line.trim()) {
            "ok" -> mapOf("ok" to true)
            "busy" -> throw MdmException("The engine is busy; try again.", "busy")
            "", "denied" -> throw MdmException("The engine refused the request.", "denied")
            else -> {
                val answer = try {
                    Json.parseObject(text)
                } catch (_: Exception) {
                    throw MdmException("The engine sent an answer that is not JSON.")
                }
                answer.str("error")?.let { throw MdmException(it, answer.str("code")) }
                answer
            }
        }
    }

    private fun readLine(socket: Socket): String {
        val out = ByteArrayOutputStream()
        val input = socket.getInputStream()
        val buffer = ByteArray(16 * 1024)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            val end = (0 until n).firstOrNull { buffer[it] == '\n'.code.toByte() }
            if (end != null) {
                out.write(buffer, 0, end)
                break
            }
            out.write(buffer, 0, n)
            if (out.size() > MAX_ANSWER_BYTES) throw MdmException("The engine sent too large an answer.")
        }
        return String(out.toByteArray(), Charsets.UTF_8) // toString(Charset) is API 33+
    }

    private companion object {
        const val MAX_ANSWER_BYTES = 32 * 1024 * 1024
        const val API_OFF = "api-off"

        /** The engine listens on 127.0.0.1 only; Android's getLoopbackAddress() is ::1. */
        val LOOPBACK_V4: InetAddress = InetAddress.getByAddress(byteArrayOf(127, 0, 0, 1))
    }
}
