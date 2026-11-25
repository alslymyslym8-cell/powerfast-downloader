package com.powerfast.updater.android

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import com.powerfast.updater.ApkInfo
import com.powerfast.updater.Fingerprints
import com.powerfast.updater.InstalledApp
import com.powerfast.updater.KeyValueStore
import com.powerfast.updater.UpdaterPlatform
import java.io.File

/** PackageManager / ConnectivityManager facts for the controller. Reads this app's own package only. */
class AndroidPlatform(context: Context) : UpdaterPlatform {
    private val context = context.applicationContext

    override fun installedApp(): InstalledApp {
        val pm = context.packageManager
        var info = pm.getPackageInfo(context.packageName, signerFlag())
        var signers = signers(info)
        if (signers.isEmpty() && Build.VERSION.SDK_INT >= 28) {
            @Suppress("DEPRECATION")
            info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
            signers = signers(info)
        }
        return InstalledApp(context.packageName, versionCode(info), Build.VERSION.SDK_INT, signers)
    }

    override fun inspectApk(file: File): ApkInfo? {
        val pm = context.packageManager
        return try {
            var info = pm.getPackageArchiveInfo(file.absolutePath, signerFlag()) ?: return null
            var signers = signers(info)
            if (signers.isEmpty() && Build.VERSION.SDK_INT >= 28) {
                // Some API 28+ builds return no signingInfo for an archive; the older flag still works.
                @Suppress("DEPRECATION")
                info = pm.getPackageArchiveInfo(file.absolutePath, PackageManager.GET_SIGNATURES) ?: return null
                signers = signers(info)
            }
            val name = info.packageName ?: return null
            ApkInfo(name, versionCode(info), signers)
        } catch (e: RuntimeException) {
            null
        }
    }

    override fun isOnline(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        return try {
            val caps = cm.getNetworkCapabilities(cm.activeNetwork ?: return false) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: SecurityException) {
            true
        }
    }

    override fun isMetered(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return true
        // Unknown counts as metered: nothing downloads by itself when we cannot tell.
        return try { cm.isActiveNetworkMetered } catch (e: SecurityException) { true }
    }

    override fun canRequestPackageInstalls(): Boolean =
        try { context.packageManager.canRequestPackageInstalls() } catch (e: SecurityException) { false }

    private fun signerFlag(): Int =
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES

    private fun versionCode(info: PackageInfo): Long =
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()

    /** SHA-256 of each current signing certificate (the ones that signed the APK contents). */
    private fun signers(info: PackageInfo): Set<String> {
        val out = HashSet<String>()
        if (Build.VERSION.SDK_INT >= 28) {
            info.signingInfo?.apkContentsSigners?.forEach { if (it != null) out.add(Fingerprints.sha256(it.toByteArray())) }
        }
        if (out.isEmpty()) {
            @Suppress("DEPRECATION")
            info.signatures?.forEach { if (it != null) out.add(Fingerprints.sha256(it.toByteArray())) }
        }
        return out
    }
}

class SharedPrefsStore(context: Context, name: String = "powerfast_updater") : KeyValueStore {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(name, Context.MODE_PRIVATE)
    override fun get(key: String): String? = prefs.getString(key, null)
    override fun put(key: String, value: String?) {
        prefs.edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
    }
}
