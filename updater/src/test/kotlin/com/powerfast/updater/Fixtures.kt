package com.powerfast.updater

import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException

internal const val CERT_A = "aa11aa11aa11aa11aa11aa11aa11aa11aa11aa11aa11aa11aa11aa11aa11aa11"
internal const val CERT_B = "bb22bb22bb22bb22bb22bb22bb22bb22bb22bb22bb22bb22bb22bb22bb22bb22"
internal const val PKG = "com.powerfast.downloader"

internal fun release(
    versionCode: Long = 5,
    channel: String = "stable",
    minSdk: Int = 26,
    rollout: Int = 100,
    halted: Boolean = false,
    bytes: ByteArray = ByteArray(1000) { (it % 251).toByte() },
    pins: List<String> = emptyList(),
) = UpdateRelease(
    versionCode = versionCode,
    versionName = "0.$versionCode.0",
    channel = channel,
    minSdk = minSdk,
    apk = ApkAsset("https://example.org/pf-$versionCode.apk", listOf("https://mirror.example.org/pf-$versionCode.apk"), bytes.size.toLong(), Fingerprints.sha256(bytes)),
    signingCertSha256 = pins,
    rolloutPercent = rollout,
    halted = halted,
    changelog = mapOf("ar" to "إصلاحات", "en" to "Fixes"),
    publishedAt = null,
)

internal fun installed(versionCode: Long = 3, sdk: Int = 34, certs: Set<String> = setOf(CERT_A)) =
    InstalledApp(PKG, versionCode, sdk, certs)

internal class MapStore : KeyValueStore {
    val map = HashMap<String, String?>()
    override fun get(key: String): String? = map[key]
    override fun put(key: String, value: String?) { map[key] = value }
}

/** Serves byte arrays by URL, honours Range, counts requests. */
internal class FakeFetcher : HttpFetcher {
    val bodies = HashMap<String, ByteArray>()
    val failing = HashSet<String>()
    val requests = ArrayList<Pair<String, Map<String, String>>>()
    var ignoreRange = false
    /** When > 0 the body stream fails after this many bytes (one time). */
    var breakAfterBytes = -1

    override fun get(url: String, headers: Map<String, String>): HttpResponse {
        requests.add(url to headers)
        if (url in failing) throw IOException("unreachable")
        val data = bodies[url] ?: return HttpResponse(404, emptyMap(), ByteArrayInputStream(ByteArray(0)))
        val range = headers["Range"]
        if (range != null && !ignoreRange) {
            val from = range.removePrefix("bytes=").removeSuffix("-").toInt()
            if (from >= data.size) return HttpResponse(416, emptyMap(), ByteArrayInputStream(ByteArray(0)))
            return HttpResponse(206, mapOf("content-range" to "bytes $from-${data.size - 1}/${data.size}"), stream(data.copyOfRange(from, data.size)))
        }
        return HttpResponse(200, emptyMap(), stream(data))
    }

    private fun stream(data: ByteArray): java.io.InputStream {
        val limit = breakAfterBytes
        if (limit < 0) return ByteArrayInputStream(data)
        breakAfterBytes = -1
        return object : java.io.InputStream() {
            var pos = 0
            override fun read(): Int {
                if (pos >= limit) throw IOException("connection reset")
                return if (pos < data.size) data[pos++].toInt() and 0xFF else -1
            }
            override fun read(b: ByteArray, off: Int, len: Int): Int {
                if (pos >= limit) throw IOException("connection reset")
                if (pos >= data.size) return -1
                val n = minOf(len, limit - pos, data.size - pos)
                System.arraycopy(data, pos, b, off, n)
                pos += n
                return n
            }
        }
    }
}

internal class FakePlatform(
    var app: InstalledApp = installed(),
    var metered: Boolean = false,
    var online: Boolean = true,
    var mayInstall: Boolean = true,
    var now: Long = 1_000_000_000L,
) : UpdaterPlatform {
    /** What "PackageManager" says about a file; default: a correct APK for the release with that size. */
    var inspector: (File) -> ApkInfo? = { null }
    override fun installedApp() = app
    override fun inspectApk(file: File) = inspector(file)
    override fun isOnline() = online
    override fun isMetered() = metered
    override fun canRequestPackageInstalls() = mayInstall
    override fun nowMs() = now
}

internal fun tempDir(): File = File.createTempFile("updater", "test").let { f ->
    f.delete(); f.mkdirs(); f.deleteOnExit(); f
}
