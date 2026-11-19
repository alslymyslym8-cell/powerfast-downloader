package com.powerfast.downloader.spikes.common

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.MediaStore
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Device facts included in every result file. */
object DeviceInfo {
    fun map(): Map<String, Any?> = linkedMapOf(
        "manufacturer" to Build.MANUFACTURER,
        "skin" to skin,
        "brand" to Build.BRAND,
        "model" to Build.MODEL,
        "device" to Build.DEVICE,
        "sdkInt" to Build.VERSION.SDK_INT,
        "release" to Build.VERSION.RELEASE,
        "securityPatch" to Build.VERSION.SECURITY_PATCH,
        "buildDisplay" to Build.DISPLAY,
        "fingerprint" to Build.FINGERPRINT,
        "supportedAbis" to Build.SUPPORTED_ABIS.joinToString(","),
        "elapsedSinceBootMs" to SystemClock.elapsedRealtime(),
    )

    val isSamsung: Boolean get() = Build.MANUFACTURER.equals("samsung", ignoreCase = true)
    /** Android skin, recorded with results so any phone can be compared (D-099). */
    val skin: String get() = when (Build.MANUFACTURER.lowercase(Locale.ROOT)) {
        "samsung" -> "One UI"
        "xiaomi", "redmi", "poco" -> "HyperOS/MIUI"
        "oppo", "realme", "oneplus" -> "ColorOS/OxygenOS"
        "vivo", "iqoo" -> "Funtouch/OriginOS"
        "huawei", "honor" -> "EMUI/HarmonyOS/MagicOS"
        "google" -> "Pixel"
        else -> Build.MANUFACTURER
    }
}

fun isoNow(): String = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.ROOT).format(Date())

private fun stamp(): String = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).apply { timeZone = TimeZone.getDefault() }.format(Date())

/**
 * Writes a spike result as JSON (summary + rows + device) and CSV (rows), in the app's external
 * files directory: Android/data/com.powerfast.downloader.spikes/files/results/.
 */
object ResultWriter {
    fun dir(context: Context): File =
        File(context.getExternalFilesDir(null) ?: context.filesDir, "results").apply { mkdirs() }

    fun write(
        context: Context,
        spikeId: String,
        summary: Map<String, Any?>,
        rows: List<Map<String, Any?>>,
        eventLogs: List<String> = emptyList(),
    ): List<File> {
        val base = "${spikeId}_${Build.MODEL.replace(Regex("[^A-Za-z0-9-]"), "_")}_${stamp()}"
        val json = JSONObject()
        json.put("spike", spikeId)
        json.put("writtenAt", isoNow())
        json.put("app", "com.powerfast.downloader.spikes")
        json.put("device", JSONObject(DeviceInfo.map()))
        json.put("summary", JSONObject(summary.mapValues { it.value?.toString() ?: JSONObject.NULL }))
        val arr = JSONArray()
        rows.forEach { r -> arr.put(JSONObject(r.mapValues { it.value?.toString() ?: JSONObject.NULL })) }
        json.put("rows", arr)
        val logs = JSONObject()
        eventLogs.forEach { name -> logs.put(name, EventLog(context, name).readAll()) }
        json.put("eventLogs", logs)
        val jsonFile = File(dir(context), "$base.json").apply { writeText(json.toString(2)) }
        val files = mutableListOf(jsonFile)
        if (rows.isNotEmpty()) {
            val keys = rows.flatMap { it.keys }.distinct()
            val csv = buildString {
                appendLine(keys.joinToString(",") { csvCell(it) })
                rows.forEach { r -> appendLine(keys.joinToString(",") { k -> csvCell(r[k]?.toString() ?: "") }) }
            }
            files += File(dir(context), "$base.csv").apply { writeText(csv) }
        }
        return files
    }

    private fun csvCell(s: String): String =
        if (s.any { it == ',' || it == '"' || it == '\n' }) "\"" + s.replace("\"", "\"\"") + "\"" else s

    fun list(context: Context, spikeId: String): List<File> =
        dir(context).listFiles()?.filter { it.name.startsWith(spikeId + "_") }?.sortedByDescending { it.lastModified() } ?: emptyList()

    /** Opens the Android share sheet for the given files (e-mail, WhatsApp, Drive …). */
    fun share(context: Context, files: List<File>) {
        if (files.isEmpty()) return
        val authority = context.packageName + ".files"
        val uris = ArrayList<Uri>(files.map { FileProvider.getUriForFile(context, authority, it) })
        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "*/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            putExtra(Intent.EXTRA_SUBJECT, "PowerFast spike results " + files.first().name)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share results").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    /** Copies files to Download/PowerFastSpikes (Android 10+) so they are visible in the Files app. */
    fun copyToDownloads(context: Context, files: List<File>): Int {
        if (Build.VERSION.SDK_INT < 29) return 0
        var n = 0
        for (f in files) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, f.name)
                put(MediaStore.MediaColumns.MIME_TYPE, if (f.name.endsWith(".csv")) "text/csv" else "application/json")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/PowerFastSpikes")
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: continue
            context.contentResolver.openOutputStream(uri)?.use { out -> f.inputStream().use { it.copyTo(out) } }
            n++
        }
        return n
    }
}

/** Append-only event log that survives process death (used by services and receivers). */
class EventLog(context: Context, private val name: String) {
    private val file = File(File(context.filesDir, "events").apply { mkdirs() }, "$name.log")

    fun log(message: String) {
        val line = "${isoNow()}\t${SystemClock.elapsedRealtime()}\t$message\n"
        synchronized(LOCK) { file.appendText(line) }
    }

    fun readAll(): String = synchronized(LOCK) { if (file.exists()) file.readText() else "" }

    fun lines(): List<String> = readAll().lines().filter { it.isNotBlank() }

    fun clear() {
        synchronized(LOCK) { file.delete() }
    }

    companion object {
        private val LOCK = Any()
    }
}
