package com.powerfast.downloader.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import com.powerfast.downloader.AppGraph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.net.URL
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection

internal const val RELEASES = "https://github.com/alslymyslym8-cell/powerfast-downloader/releases"
internal val Context.updatePrefs get() = getSharedPreferences("release-updates", Context.MODE_PRIVATE)
internal data class Release(val version: Long, val changes: String, val digest: String) {
    companion object {
        fun parse(json: String): Release {
            val data = JSONObject(json)
            val release = Release(data.getLong("versionCode"), data.getString("changes"), data.getString("sha256"))
            require(release.version > 0 && release.changes.isNotBlank() && release.digest.matches(Regex("[0-9a-f]{64}")))
            return release
        }
    }
}

internal fun readManifest(input: InputStream): String {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(4096)
    while (true) {
        val n = input.read(buffer)
        if (n < 0) break
        require(out.size() + n <= 65536)
        out.write(buffer, 0, n)
    }
    return out.toString("UTF-8")
}

internal suspend fun checkRelease(context: Context): Release = withContext(Dispatchers.IO) {
    check(context.updatePrefs.getBoolean("enabled", false))
    // Manifest checks use a validated, unmetered Wi-Fi network. Bind the request to that
    // network so a disconnect cannot silently switch the check to cellular.
    val settings = AppGraph.api.settings.first()
    require(settings.proxy.isNullOrBlank())
    val cm = context.getSystemService(ConnectivityManager::class.java)
    val network = requireNotNull(cm.activeNetwork)
    val caps = requireNotNull(cm.getNetworkCapabilities(network))
    require(caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED))
    var url = URL("$RELEASES/latest/download/powerfast-update.json")
    repeat(6) {
        check(context.updatePrefs.getBoolean("enabled", false))
        require(url.protocol == "https" && url.userInfo == null && url.port in setOf(-1, 443))
        require(url.host.equals("github.com", ignoreCase = true) || url.host.endsWith(".githubusercontent.com", ignoreCase = true))
        val conn = network.openConnection(url) as HttpsURLConnection
        try {
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 10000
            conn.readTimeout = 15000
            when (conn.responseCode) {
                301, 302, 303, 307, 308 -> url = URL(url, requireNotNull(conn.getHeaderField("Location")))
                200 -> {
                    val raw = conn.inputStream.use(::readManifest)
                    val release = Release.parse(raw)
                    ensureActive()
                    check(context.updatePrefs.getBoolean("enabled", false))
                    context.updatePrefs.edit().putString("manifest", raw).apply()
                    return@withContext release
                }
                else -> error("HTTP ${conn.responseCode}")
            }
        } finally { conn.disconnect() }
    }
    error("redirect limit")
}

@Suppress("DEPRECATION")
internal fun PackageInfo.version(): Long = if (Build.VERSION.SDK_INT >= 28) longVersionCode else versionCode.toLong()

@Suppress("DEPRECATION")
private fun PackageInfo.signers(): Set<String> {
    val certificates = if (Build.VERSION.SDK_INT >= 28) signingInfo?.apkContentsSigners else signatures
    return certificates.orEmpty().map { it.toCharsString() }.toSet()
}

@Suppress("DEPRECATION")
internal suspend fun stageApk(context: Context, inputUri: Uri, release: Release): File = withContext(Dispatchers.IO) {
    val dir = File(context.cacheDir, "verified-updates").also { it.mkdirs() }
    dir.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 86400000L }?.forEach { it.delete() }
    val file = File.createTempFile("update-", ".apk", dir)
    var verified = false
    try {
        val hash = MessageDigest.getInstance("SHA-256")
        requireNotNull(context.contentResolver.openInputStream(inputUri)).use { source ->
            file.outputStream().use { dest ->
                val buf = ByteArray(65536)
                var total = 0L
                while (true) {
                    ensureActive()
                    val n = source.read(buf)
                    if (n < 0) break
                    total += n
                    require(total <= 512L * 1024 * 1024)
                    hash.update(buf, 0, n)
                    dest.write(buf, 0, n)
                }
            }
        }
        val actual = hash.digest().joinToString("") { "%02x".format(it) }
        require(actual == release.digest) // Refuse corrupt input before parsing it as an APK.
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val installed = pm.getPackageInfo(context.packageName, flags)
        val candidate = requireNotNull(pm.getPackageArchiveInfo(file.absolutePath, flags))
        require(UpdateIdentity.accepts(installed.packageName, candidate.packageName, installed.version(), candidate.version(),
            release.version, installed.signers(), candidate.signers(), release.digest, actual))
        verified = true
        file
    } finally { if (!verified) file.delete() }
}
