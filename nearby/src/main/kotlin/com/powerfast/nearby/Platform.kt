package com.powerfast.nearby

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.wifi.p2p.WifiP2pManager
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.community.UpdateGate
import com.powerfast.innovations.energy.HeavyWork
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Locale

/** Local addresses a nearby phone can reach (Wi-Fi, hotspot, Wi-Fi Direct). Needs no location permission. */
object LocalLink {
    data class Address(val interfaceName: String, val host: String)

    fun ipv4Addresses(): List<Address> {
        val out = ArrayList<Address>()
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return out
            for (ni in interfaces) {
                if (!ni.isUp || ni.isLoopback) continue
                // Mobile data interfaces are not a local link: the share must never be offered to the internet side.
                val name = ni.name.lowercase(Locale.ROOT)
                if (name.startsWith("rmnet") || name.startsWith("ccmni") || name.startsWith("pdp") || name.startsWith("tun") || name.startsWith("ppp")) continue
                for (a in ni.inetAddresses) {
                    if (a is Inet4Address && a.isSiteLocalAddress) out += Address(ni.name, a.hostAddress ?: continue)
                }
            }
        } catch (e: Exception) {
            // no interfaces readable: the caller shows "no local address"
        }
        // Wi-Fi Direct group owner (192.168.49.x) first, then Wi-Fi.
        return out.sortedBy { if (it.interfaceName.startsWith("p2p")) 0 else if (it.interfaceName.startsWith("wlan")) 1 else 2 }
    }

    /** Asked only when the user starts a direct link (FR-321), with the reason shown first. */
    fun wifiDirectPermission(): String =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.NEARBY_WIFI_DEVICES else Manifest.permission.ACCESS_FINE_LOCATION
}

/** A Wi-Fi Direct autonomous group through the platform API (android.net.wifi.p2p); the other phone joins it like a Wi-Fi network. */
class WifiDirectGroup(context: Context) {
    data class Info(val networkName: String, val passphrase: String)

    private val app = context.applicationContext
    private val manager = app.getSystemService(Context.WIFI_P2P_SERVICE) as? WifiP2pManager
    private var channel: WifiP2pManager.Channel? = null
    private val handler = Handler(Looper.getMainLooper())

    /** [callback] gets the group name and passphrase, or an error code text. The permission must already be granted. */
    @SuppressLint("MissingPermission")
    fun create(callback: (Info?, String?) -> Unit) {
        val m = manager
        if (m == null) { callback(null, "unsupported"); return }
        val ch = channel ?: m.initialize(app, Looper.getMainLooper(), null).also { channel = it }
        if (ch == null) { callback(null, "unsupported"); return }
        try {
            m.createGroup(ch, object : WifiP2pManager.ActionListener {
                override fun onSuccess() { poll(m, ch, 0, callback) }
                // BUSY (2) usually means a group already exists: read it.
                override fun onFailure(reason: Int) { if (reason == WifiP2pManager.BUSY) poll(m, ch, 0, callback) else callback(null, "error $reason") }
            })
        } catch (e: SecurityException) {
            callback(null, "permission")
        }
    }

    @SuppressLint("MissingPermission")
    private fun poll(m: WifiP2pManager, ch: WifiP2pManager.Channel, attempt: Int, callback: (Info?, String?) -> Unit) {
        try {
            m.requestGroupInfo(ch) { group ->
                val name = group?.networkName
                val pass = group?.passphrase
                if (name != null && pass != null) callback(Info(name, pass), null)
                else if (attempt < 10) handler.postDelayed({ poll(m, ch, attempt + 1, callback) }, 500)
                else callback(null, "timeout")
            }
        } catch (e: SecurityException) {
            callback(null, "permission")
        }
    }

    fun remove() {
        val m = manager ?: return
        val ch = channel ?: return
        try { m.removeGroup(ch, null) } catch (e: Exception) { /* nothing to remove */ }
    }

    companion object {
        /** Standard Wi-Fi QR text; phone cameras join the network from it. */
        fun wifiQr(i: Info): String = "WIFI:T:WPA;S:" + escape(i.networkName) + ";P:" + escape(i.passphrase) + ";;"
        private fun escape(s: String): String = s.replace("\\", "\\\\").replace(";", "\;").replace(",", "\\,").replace(":", "\\:").replace("\"", "\\\"")
    }
}

/** Facts about the installed app and a received package for [UpdateGate] (N-106). Nothing is installed here. */
object ApkFacts {
    @Suppress("DEPRECATION")
    private fun signers(info: PackageInfo?): Set<String> {
        if (info == null) return emptySet()
        val out = HashSet<String>()
        if (Build.VERSION.SDK_INT >= 28) {
            val si = info.signingInfo
            if (si != null) {
                val arr = if (si.hasMultipleSigners()) si.apkContentsSigners else si.signingCertificateHistory?.let { h -> if (h.isNotEmpty()) arrayOf(h[h.size - 1]) else h }
                if (arr != null) for (s in arr) out += Hashes.sha256Hex(s.toByteArray())
            }
        }
        if (out.isEmpty()) {
            val old = info.signatures
            if (old != null) for (s in old) out += Hashes.sha256Hex(s.toByteArray())
        }
        return out
    }

    @Suppress("DEPRECATION")
    private fun version(info: PackageInfo): Long = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()

    @Suppress("DEPRECATION")
    private fun flags(): Int = if (Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES else PackageManager.GET_SIGNATURES

    fun installed(context: Context): UpdateGate.Installed? = try {
        val info = context.packageManager.getPackageInfo(context.packageName, flags())
        UpdateGate.Installed(context.packageName, version(info), signers(info))
    } catch (e: Exception) { null }

    /** [apk] must be a file readable by this app (a copy in the cache). [publishedSha256] comes from the shelf or the QR. */
    fun candidate(context: Context, apk: File, publishedSha256: String?): UpdateGate.Candidate {
        val sha = Hashes.sha256Hex(apk)
        val info = try { context.packageManager.getPackageArchiveInfo(apk.path, flags()) } catch (e: Exception) { null }
        return UpdateGate.Candidate(info?.packageName, info?.let { version(it) }, signers(info), sha, publishedSha256)
    }

    /** The installed package file, offered on the shelf for a friend's phone. */
    fun ownApk(context: Context): File = File(context.applicationInfo.sourceDir)
}

/** Battery and thermal facts for the heavy-work scheduler (N-104), the battery budget (N-102) and box mode (N-070). */
object DeviceSignals {
    fun conditions(context: Context): HeavyWork.Conditions {
        val i: Intent? = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else 100
        val plugged = (i?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        val tenths = i?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE) ?: Int.MIN_VALUE
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val thermal = if (Build.VERSION.SDK_INT >= 29) pm?.currentThermalStatus else null
        return HeavyWork.Conditions(plugged, percent, thermal, if (tenths == Int.MIN_VALUE) null else tenths / 10f, pm?.isInteractive ?: false)
    }
}

/** Spoken status through the system voice (N-091). Arabic when the device has an Arabic voice, else the device language. */
class Speaker(context: Context) : TextToSpeech.OnInitListener {
    private val tts = TextToSpeech(context.applicationContext, this)
    private var ready = false
    private var pending: String? = null
    var arabicAvailable = false
        private set

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val r = tts.setLanguage(Locale("ar"))
        arabicAvailable = r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
        if (!arabicAvailable) tts.setLanguage(Locale.getDefault())
        ready = true
        pending?.let { speak(it) }
        pending = null
    }

    fun speak(text: String) {
        if (!ready) { pending = text; return }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pf-status")
    }

    fun close() { tts.stop(); tts.shutdown() }
}
