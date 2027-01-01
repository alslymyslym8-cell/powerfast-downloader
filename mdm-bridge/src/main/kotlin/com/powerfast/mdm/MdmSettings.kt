package com.powerfast.mdm

import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.net.ProxySpec
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

/**
 * The app's proxy setting as the engine can take it. Only a SOCKS5 proxy is handed on: the engine sends web,
 * FTP and torrent connections through one and fails when it does not answer, but sends FTP around an HTTP
 * proxy (upstream crates/engine/src/ftp.rs `Socks::for_url`), so every other kind stays [Unsupported].
 */
sealed interface MdmProxyRoute {
    /** No proxy is set in the app. */
    data object Direct : MdmProxyRoute

    class Socks5(val host: String, val port: Int, val user: String, val password: String) : MdmProxyRoute {
        override fun equals(other: Any?): Boolean =
            other is Socks5 && host == other.host && port == other.port && user == other.user && password == other.password

        override fun hashCode(): Int = arrayOf(host, port, user, password).contentHashCode()

        /** Never the login: this may end up in a log. */
        override fun toString(): String = "Socks5"
    }

    data class Unsupported(val why: Why) : MdmProxyRoute

    enum class Why { NOT_SOCKS5, INVALID, LOGIN }

    companion object {
        private val ENGINE_MARKERS = listOf("keychain:", "plain:", "dpapi:")

        /** [spec] is Settings.proxy, read with the app's own parser so both engines judge it alike. */
        fun of(spec: String?): MdmProxyRoute {
            val route = try {
                ProxySpec.parse(spec)
            } catch (_: IllegalArgumentException) {
                return Unsupported(Why.INVALID)
            }
            return when (route) {
                ProxyRoute.Direct -> Direct
                is ProxyRoute.Socks5 -> {
                    val user = route.user.orEmpty()
                    val password = route.password.orEmpty()
                    val texts = listOf(route.host, user, password)
                    when {
                        route.host.isBlank() || route.port !in 1..65535 -> Unsupported(Why.INVALID)
                        texts.any { t -> t.any { it.isISOControl() } } || route.host.contains("://") -> Unsupported(Why.INVALID)
                        // The engine reads these beginnings of a stored password as its own markers.
                        ENGINE_MARKERS.any { password.startsWith(it) } -> Unsupported(Why.LOGIN)
                        // The engine sends a login only with a user name.
                        user.isEmpty() && password.isNotEmpty() -> Unsupported(Why.LOGIN)
                        else -> Socks5(route.host, route.port, user, password)
                    }
                }
                else -> Unsupported(Why.NOT_SOCKS5)
            }
        }
    }
}

/**
 * What PowerFast sets in the engine: the proxy, one speed limit for all its downloads together, and whether
 * its remote control (pairing, Send to device) listens on the local network.
 */
data class MdmEngineSettings(
    val proxy: MdmProxyRoute = MdmProxyRoute.Direct,
    /** Null or 0: no limit. */
    val speedLimitBytesPerSecond: Long? = null,
    val remoteControl: Boolean = false,
) {
    /**
     * The engine's own names and value types (upstream crates/app/src/settings.rs, `Settings`):
     * proxy_mode u8 (0 none, 3 manual), proxy_kind "socks5", proxy_host/port/user/pass text, proxy_remote_dns
     * and torrent_proxy bool, global_limit_on bool, global_limit_kb u64 (KB/s), global_only_active bool,
     * remote_on bool. With torrent_proxy on, torrents go through the SOCKS5 proxy or do not start.
     */
    internal fun patch(): Map<String, Any?> {
        val out = LinkedHashMap<String, Any?>()
        when (proxy) {
            MdmProxyRoute.Direct -> {
                out["proxy_mode"] = MdmJson.number(0)
                out["torrent_proxy"] = false
            }
            is MdmProxyRoute.Socks5 -> {
                out["proxy_mode"] = MdmJson.number(3)
                out["proxy_kind"] = "socks5"
                out["proxy_host"] = proxy.host
                out["proxy_port"] = proxy.port.toString()
                out["proxy_user"] = proxy.user
                out[SECRET] = proxy.password
                out["proxy_remote_dns"] = true
                out["torrent_proxy"] = true
            }
            is MdmProxyRoute.Unsupported -> throw MdmException("This proxy cannot be given to the engine.", "proxy-unsupported")
        }
        val limit = speedLimitBytesPerSecond?.takeIf { it > 0 }
        out["global_limit_on"] = limit != null
        if (limit != null) {
            out["global_limit_kb"] = MdmJson.number(((limit + 1023) / 1024).coerceIn(1, 100_000_000))
            out["global_only_active"] = false
        }
        out["remote_on"] = remoteControl
        return out
    }

    internal companion object {
        const val SECRET = "proxy_pass"
    }
}

/**
 * The engine's settings, which it reads from `downloads.json` in its data folder only when it starts and
 * writes back while it runs: so they are changed here **only while the engine is stopped**. The rest of the
 * file (the list, the queues, every other setting) is written back as it was read.
 *
 * Before the engine's first run there is no file; one with an empty list and only these settings is made, which
 * the engine reads as a list of its own (every setting left out takes the engine's default).
 * A file that is there but cannot be read is never replaced: [apply] fails.
 */
class MdmSettingsFile(private val dataDir: File) {
    private val list = File(dataDir, "downloads.json")
    private val mark = File(dataDir, "powerfast-settings.mark")

    /**
     * True when the file holds [settings] as [apply] last wrote them. The engine may store the proxy's
     * password in another form once it has run, so that one is compared by the mark [apply] leaves (a hash)
     * and by being there or not.
     */
    fun isApplied(settings: MdmEngineSettings): Boolean {
        val patch = settings.patch()
        val now = try {
            if (!mark.isFile || mark.readText().trim() != fingerprint(patch)) return false
            if (!list.exists()) return false
            settingsOf(read() ?: return false)
        } catch (_: Exception) {
            return false
        }
        return patch.all { (key, want) ->
            val has = now[key]
            if (key == MdmEngineSettings.SECRET) (has as? String).orEmpty().isEmpty() == (want as String).isEmpty() else has == want
        }
    }

    /** Writes [settings] into the file. Call only while the engine is stopped. Throws when it cannot. */
    fun apply(settings: MdmEngineSettings) {
        val patch = settings.patch()
        try {
            if (!dataDir.isDirectory && !dataDir.mkdirs()) throw IOException("no data folder")
            mark.delete()
            val file = read() ?: seed()
            settingsOf(file).putAll(patch)
            val temp = File(dataDir, "downloads.json.powerfast-tmp")
            FileOutputStream(temp).use { out ->
                out.write(MdmJson.write(file).toByteArray(Charsets.UTF_8))
                out.fd.sync()
            }
            restrict(temp)
            Files.move(temp.toPath(), list.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
            // Read back: what the engine will start with is what was asked for.
            val written = settingsOf(read() ?: throw IOException("the file is not there after writing"))
            if (patch.any { (k, v) -> written[k] != v }) throw IOException("the file does not hold what was written")
            mark.writeText(fingerprint(patch))
            restrict(mark)
        } catch (e: MdmException) {
            throw e
        } catch (e: Exception) {
            // Only the kind of failure: a message could carry a path, never a login, but neither is needed.
            throw MdmException("The engine's settings could not be written (${e.javaClass.simpleName}).", "settings-not-written")
        }
    }

    /** The list file, or the engine's own newest copy of it when the file is gone; null when there is neither. */
    private fun read(): LinkedHashMap<String, Any?>? {
        val from = when {
            list.exists() -> list
            else -> File(dataDir, "downloads.json.bak").takeIf { it.exists() } ?: return null
        }
        @Suppress("UNCHECKED_CAST")
        val root = MdmJson.parse(from.readText(Charsets.UTF_8)) as? LinkedHashMap<String, Any?> ?: throw MdmJson.Malformed("not an object")
        // What the engine needs of a list (upstream crates/app/src/store.rs `ListFile`).
        if (root["next_id"] !is MdmJson.Num || root["items"] !is List<*>) throw MdmJson.Malformed("not a list file")
        if (root.containsKey("settings") && root["settings"] !is Map<*, *>) throw MdmJson.Malformed("not a list file")
        return root
    }

    @Suppress("UNCHECKED_CAST")
    private fun settingsOf(root: LinkedHashMap<String, Any?>): MutableMap<String, Any?> =
        root.getOrPut("settings") { LinkedHashMap<String, Any?>() } as MutableMap<String, Any?>

    private fun seed(): LinkedHashMap<String, Any?> = linkedMapOf(
        "version" to MdmJson.number(LIST_FORMAT),
        "saved_by" to SAVED_BY,
        "next_id" to MdmJson.number(1),
        "items" to ArrayList<Any?>(),
        "settings" to LinkedHashMap<String, Any?>(),
    )

    private fun fingerprint(patch: Map<String, Any?>): String =
        MessageDigest.getInstance("SHA-256").digest(MdmJson.write(patch).toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

    private fun restrict(f: File) {
        f.setReadable(false, false)
        f.setWritable(false, false)
        f.setReadable(true, true)
        f.setWritable(true, true)
    }

    private companion object {
        /** The list format and the version the engine in this app writes (upstream store.rs `VERSION`, 0.6.1). */
        const val LIST_FORMAT = 3L
        const val SAVED_BY = "0.6.1"
    }
}
