package com.powerfast.plugins.sandbox

import com.powerfast.discovery.util.Json
import com.powerfast.plugins.GrantStore
import com.powerfast.plugins.PluginCapability
import com.powerfast.plugins.PluginKind
import com.powerfast.plugins.PluginManifest
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.UrlSafety
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * Where a plug-in may run (Directive §12.3: no unrestricted untrusted plug-ins).
 *
 * - Data-only plug-ins are interpreted by the host ([Runtime.HOST_INTERPRETER]): they have no code.
 * - A plug-in that contains code may run only in [Runtime.ISOLATED_PROCESS]: an Android service declared
 *   with android:isolatedProcess="true" (no permissions, no network, no app files), which reaches the
 *   outside world only through [Broker] over a pipe. The app does not ship that service yet, so such
 *   plug-ins are refused; they are never loaded into the app process.
 */
enum class Runtime { HOST_INTERPRETER, ISOLATED_PROCESS, REFUSED }

object SandboxPolicy {
    fun runtimeFor(manifest: PluginManifest, isolatedRuntimeAvailable: Boolean): Runtime = when (manifest.kind) {
        PluginKind.ISOLATED_CODE -> if (isolatedRuntimeAvailable) Runtime.ISOLATED_PROCESS else Runtime.REFUSED
        else -> Runtime.HOST_INTERPRETER
    }
}

/** One message between the sandbox and the host: 4-byte length + UTF-8 JSON object. */
object BrokerFrames {
    const val MAX_FRAME = 1 shl 20

    fun write(out: OutputStream, message: Map<String, Any?>) {
        val bytes = Json.write(message, indent = false).toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_FRAME) throw IOException("frame too large")
        val d = DataOutputStream(out)
        d.writeInt(bytes.size); d.write(bytes); d.flush()
    }

    fun read(input: InputStream): Map<String, Any?>? {
        val d = DataInputStream(input)
        val n = try { d.readInt() } catch (e: java.io.EOFException) { return null }
        if (n < 2 || n > MAX_FRAME) throw IOException("bad frame length")
        val bytes = ByteArray(n)
        d.readFully(bytes)
        @Suppress("UNCHECKED_CAST")
        return (try { Json.parse(String(bytes, Charsets.UTF_8)) } catch (e: Exception) { null } as? Map<String, Any?>) ?: throw IOException("frame is not a JSON object")
    }
}

/**
 * Host side of the sandbox pipe. Every request is checked against the manifest and the user's grants;
 * the plug-in cannot set credentials, cannot reach hosts it was not granted and is rate limited.
 */
class Broker(
    private val manifest: PluginManifest,
    private val grants: GrantStore,
    private val http: HttpFetcher,
    private val maxRequestsPerMinute: Int = 60,
    private val maxBodyBytes: Int = 2 shl 20,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private val recent = ArrayDeque<Long>()
    private val log = ArrayList<String>()

    fun logLines(): List<String> = synchronized(log) { log.toList() }

    fun handle(request: Map<String, Any?>): Map<String, Any?> {
        return when (request["op"]) {
            "fetch" -> fetch(request)
            "log" -> {
                synchronized(log) { if (log.size < 200) log += com.powerfast.discovery.util.Redactor.freeText(request["message"].toString().take(500)) }
                mapOf("ok" to true)
            }
            else -> error("unknown-op", "operation is not available to plug-ins")
        }
    }

    private fun fetch(request: Map<String, Any?>): Map<String, Any?> {
        if (!grants.isCapabilityAllowed(manifest, PluginCapability.NETWORK)) return error("no-capability", "network capability was not granted")
        val url = request["url"] as? String ?: return error("bad-request", "url is missing")
        val method = (request["method"] as? String ?: "GET").uppercase()
        if (method != "GET" && method != "HEAD") return error("method-not-allowed", "only GET and HEAD")
        if (UrlSafety.check(url) is UrlSafety.Verdict.Refused) return error("refused", "address is not allowed")
        if (!grants.isUrlAllowed(manifest, url)) return error("no-host-permission", "no granted host permission covers this address")
        val now = clock()
        synchronized(recent) {
            while (recent.isNotEmpty() && now - recent.first() > 60_000) recent.removeFirst()
            if (recent.size >= maxRequestsPerMinute) return error("rate-limited", "too many requests")
            recent.addLast(now)
        }
        val headers = (request["headers"] as? Map<*, *>).orEmpty().entries
            .filter { it.key is String && it.value is String }
            .associate { it.key as String to it.value as String }
            .filterKeys { it.lowercase() in ALLOWED_REQUEST_HEADERS }
        return try {
            val r = http.fetch(HttpRequest(method, url, headers))
            if (r.status in 300..399) return error("redirect", "redirects are not followed for plug-ins")
            if (r.body.size > maxBodyBytes) return error("too-large", "response is too large")
            mapOf("ok" to true, "status" to r.status,
                "headers" to r.headers.filterKeys { it in VISIBLE_RESPONSE_HEADERS }.mapValues { it.value.firstOrNull() ?: "" },
                "body" to String(r.body, Charsets.UTF_8))
        } catch (e: IOException) {
            error("network", "network error")
        }
    }

    private fun error(code: String, message: String): Map<String, Any?> = mapOf("ok" to false, "error" to code, "message" to message)

    companion object {
        /** A plug-in can never send Cookie, Authorization or any other credential header. */
        val ALLOWED_REQUEST_HEADERS = setOf("accept", "accept-language", "range", "if-none-match", "if-modified-since")
        val VISIBLE_RESPONSE_HEADERS = setOf("content-type", "content-length", "etag", "last-modified", "content-range", "accept-ranges")
    }
}
