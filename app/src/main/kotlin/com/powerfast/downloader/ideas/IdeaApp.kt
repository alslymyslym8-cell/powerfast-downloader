package com.powerfast.downloader.ideas

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.powerfast.core.ideas.DocDiff
import com.powerfast.core.ideas.FamilyBrake
import com.powerfast.core.ideas.Pulse
import com.powerfast.core.ideas.Regret
import com.powerfast.core.unique.ChannelBlocks
import com.powerfast.core.unique.NearbyServer
import com.powerfast.core.unique.RangeReader
import com.powerfast.core.unique.Ticket
import com.powerfast.core.util.UrlKey
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.lab.Lab
import com.powerfast.downloader.r1ab.R1ab
import com.powerfast.downloads.DownloadsShared
import com.powerfast.downloads.ideas.Ideas
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import java.net.Socket
import kotlin.math.sqrt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** What the original ideas (docs/ORIGINAL_IDEAS.md) do while no screen of theirs is open. Main process only. */
internal object IdeaApp {
    val core: Ideas get() = DownloadsShared.ideas(Lab.app)
    val regret = Regret()

    fun init(context: Context) {
        regret.load(Lab.get("regret"))
        Lab.scope.launch { R1ab.extras(context).completions.collect { e -> runCatching { finished(e.id) } } }
        Lab.scope.launch { AppGraph.api.downloads.collect { l -> runCatching { Feel.update(l); Posters.update(l) } } }
        runCatching { CalendarJob.plan(context) }
        // A switch that was on stays on when Android started the app again.
        if (Lab.get("brake_page") == "1") Lab.scope.launch { runCatching { BrakePage.start() } }
    }

    private suspend fun finished(id: Long) {
        val i = AppGraph.api.downloads.first().firstOrNull { it.id == id } ?: return
        core.settled(id)
        regret.finished(id, UrlKey.host(i.url).orEmpty(), Regret.kindOf(i.fileName, i.mimeType), i.totalBytes ?: 0, System.currentTimeMillis())
        Lab.put("regret", regret.toJson())
        if (core.oldCopy(id) != null) {
            val r = runCatching { changes(i) }.getOrNull() ?: return
            val text = if (r.same) Lab.app.getString(R.string.id_diff_same) else Lab.app.resources.getString(R.string.id_diff_count, r.changes.size, r.addedWords, r.removedWords)
            notify(id.toInt() xor 0x1d13, Lab.app.getString(R.string.id_diff_title, i.fileName), text, R1ab.toolsIntent(Lab.app, id))
        }
    }

    fun opened(id: Long) { if (regret.opened(id)) Lab.put("regret", regret.toJson()) }

    /**
     * The file of a download for opening. A ghost is fetched first; this waits for it, and the caller's screen may be
     * left meanwhile. Null when it did not come back.
     */
    suspend fun openTarget(id: Long): String? {
        opened(id)
        if (core.isGhost(id)) {
            val end = back(id)
            if (end != DownloadState.COMPLETED) return null
        }
        return AppGraph.api.openTarget(id)
    }

    suspend fun back(id: Long): DownloadState? {
        core.bringBack(id)
        // The list needs a moment to show the new start.
        withTimeoutOrNull(10_000) { AppGraph.api.downloads.first { l -> l.firstOrNull { it.id == id }?.state != DownloadState.COMPLETED } }
        val s = AppGraph.api.downloads.first { l -> l.firstOrNull { it.id == id }.let { it == null || it.state in listOf(DownloadState.COMPLETED, DownloadState.FAILED, DownloadState.CANCELLED) } }.firstOrNull { it.id == id }?.state
        if (s == DownloadState.COMPLETED) core.settled(id)
        return s
    }

    /** Idea 13: the kept old copy against the present file. */
    suspend fun changes(i: DownloadItem): DocDiff.Result {
        val old = core.oldCopy(i.id) ?: throw IOException("no older copy")
        val a = old.reader().use { DocDiff.text(i.fileName, it) { old.inputStream() } }
        val u = Lab.uriOf(i.id)
        val b = UriReader(u).use { DocDiff.text(i.fileName, it) { Lab.app.contentResolver.openInputStream(u)!! } }
        if (a == null || b == null) throw IOException(Lab.app.getString(R.string.id_diff_no_text))
        return DocDiff.compare(a, b)
    }

    suspend fun changes(a: Uri, b: Uri): DocDiff.Result {
        fun text(u: Uri) = UriReader(u).use { DocDiff.text(com.powerfast.downloader.nearby.Nearby.nameAndSize(u).first, it) { Lab.app.contentResolver.openInputStream(u)!! } } ?: throw IOException(Lab.app.getString(R.string.id_diff_no_text))
        return DocDiff.compare(text(a), text(b))
    }

    /** [go] opens when the message is touched. Without the permission for notifications nothing is shown. */
    fun notify(id: Int, title: String, text: String, go: Intent) {
        val nm = Lab.app.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("ideas", Lab.app.getString(R.string.id_title), NotificationManager.IMPORTANCE_DEFAULT))
        val p = PendingIntent.getActivity(Lab.app, id, go.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        runCatching {
            nm.notify(id, NotificationCompat.Builder(Lab.app, "ideas").setSmallIcon(R.drawable.ic_r1ac_tile).setContentTitle(title).setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text)).setContentIntent(p).setAutoCancel(true).build())
        }
    }

    suspend fun items(): List<DownloadItem> = AppGraph.api.downloads.first()
}

/** A chosen file, readable at any place. */
internal class UriReader(uri: Uri) : RangeReader, AutoCloseable {
    private val fd = Lab.app.contentResolver.openFileDescriptor(uri, "r") ?: throw IOException("cannot open the file")
    private val channel = FileInputStream(fd.fileDescriptor).channel
    override val size: Long = channel.size()
    val blocks get() = ChannelBlocks(channel)
    override fun open(from: Long, length: Long): InputStream = ChannelStream(channel, from, length)
    override fun close() = fd.close()
}

internal class FileReader(f: File) : RangeReader, AutoCloseable {
    private val channel = FileInputStream(f).channel
    override val size: Long = channel.size()
    override fun open(from: Long, length: Long): InputStream = ChannelStream(channel, from, length)
    override fun close() = channel.close()
}
internal fun File.reader() = FileReader(this)

private class ChannelStream(private val c: java.nio.channels.FileChannel, private var at: Long, private var left: Long) : InputStream() {
    override fun read(): Int { val b = ByteArray(1); return if (read(b, 0, 1) < 0) -1 else b[0].toInt() and 255 }
    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (len == 0) return 0
        if (left <= 0) return -1
        val n = c.read(java.nio.ByteBuffer.wrap(b, off, minOf(len.toLong(), left).toInt()), at)
        if (n > 0) { at += n; left -= n }
        return n
    }
}

/** Idea 12: a page for everybody in the home Wi-Fi with one button. It can only slow the downloads down, nothing else. */
internal object BrakePage {
    private val _address = MutableStateFlow<String?>(null)
    val address: StateFlow<String?> = _address
    private var server: Server? = null

    @Synchronized
    fun start(): String {
        _address.value?.let { return it }
        val host = DownloadsShared.nearby(Lab.app).localAddresses().firstOrNull { ':' !in it } ?: throw IOException("wifi")
        // The same address every time, so that a printed picture on the fridge keeps working.
        val key = Lab.get("brake_key").ifEmpty { Ticket.newCode().take(8).also { Lab.put("brake_key", it) } }
        val s = Server(key)
        val port = try { s.start(PORT) } catch (e: IOException) { s.close(); throw e }
        server = s
        Lab.put("brake_page", "1")
        Lab.hold(this)
        return "http://$host:$port/$key".also { _address.value = it }
    }

    @Synchronized
    fun stop() { server?.close(); server = null; _address.value = null; Lab.put("brake_page", ""); Lab.release(this) }

    private const val PORT = 8733

    private class Server(private val key: String) : NearbyServer(8) {
        override fun serve(r: Request, s: Socket) {
            val path = r.target.substringBefore('?').trim('/')
            if (path != key) return answer(s, "404 Not Found")
            val brake = IdeaApp.core.brake
            val said = if (r.method == "POST") brake.press() else null
            val c = Lab.app
            val minutes = (brake.leftSeconds + 59) / 60
            val line = when {
                said == FamilyBrake.Answer.TOO_OFTEN -> c.getString(R.string.id_brake_often)
                brake.active -> c.getString(R.string.id_brake_on, com.powerfast.downloader.ui.common.Fmt.num(minutes))
                else -> c.getString(R.string.id_brake_ask)
            }
            val rtl = c.resources.configuration.layoutDirection == android.view.View.LAYOUT_DIRECTION_RTL
            fun h(t: String) = t.replace("&", "&amp;").replace("<", "&lt;")
            val b = ("<!doctype html><html dir=${if (rtl) "rtl" else "ltr"}><meta charset=utf-8><meta name=viewport content='width=device-width,initial-scale=1'><title>PowerFast</title>" +
                "<style>body{font:20px system-ui;display:grid;place-content:center;min-height:90vh;text-align:center;margin:1em;background:#f4f4ef;color:#14211b}button{font:600 24px system-ui;padding:1.2em 1.6em;border:0;border-radius:24px;background:#0b6b4f;color:#fff}</style>" +
                "<p>${h(line)}</p><form method=post><button>${h(c.getString(R.string.id_brake_button))}</button></form>").toByteArray()
            answer(s, "200 OK", listOf("Content-Type: text/html; charset=utf-8", "Content-Length: ${b.size}", "Cache-Control: no-store"))
            s.getOutputStream().write(b)
        }
    }
}

/** Idea 14: two shakes answer with the progress as beats; each full tenth can be felt as well. */
internal object Feel : SensorEventListener {
    private val sensors by lazy { Lab.app.getSystemService(SensorManager::class.java) }
    private var listening = false
    private var shake = Pulse.Shake()
    @Volatile private var fraction = -1.0
    private var tenth = HashMap<Long, Int>()
    private val gravity = FloatArray(3)

    val onShake get() = Lab.get("feel_shake") == "1"
    val onTenth get() = Lab.get("feel_tenth") == "1"

    fun update(l: List<DownloadItem>) {
        val run = l.filter { it.state == DownloadState.RUNNING && (it.totalBytes ?: 0) > 0 }
        fraction = if (run.isEmpty()) -1.0 else run.sumOf { it.downloadedBytes }.toDouble() / run.sumOf { it.totalBytes!! }
        if (onTenth) for (i in run) {
            val t = Pulse.tenth(i.downloadedBytes, i.totalBytes!!)
            val before = tenth.put(i.id, t)
            // Small files would only rattle.
            if (before != null && t > before && i.totalBytes!! > 20L shl 20) buzz(t / 10.0)
        }
        tenth.keys.retainAll(run.map { it.id }.toSet())
        listen(onShake && run.isNotEmpty())
    }

    @Synchronized
    private fun listen(on: Boolean) {
        if (on == listening) return
        listening = on
        if (on) { shake = Pulse.Shake(); sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) } } else sensors.unregisterListener(this)
    }

    override fun onSensorChanged(e: SensorEvent) {
        var g = 0f
        for (k in 0..2) { gravity[k] = gravity[k] * 0.9f + e.values[k] * 0.1f; val d = e.values[k] - gravity[k]; g += d * d }
        if (shake.add(sqrt(g), e.timestamp / 1_000_000) && fraction >= 0) buzz(fraction)
    }
    override fun onAccuracyChanged(s: Sensor?, a: Int) = Unit

    fun buzz(f: Double) {
        @Suppress("DEPRECATION")
        val v = if (Build.VERSION.SDK_INT >= 31) Lab.app.getSystemService(android.os.VibratorManager::class.java).defaultVibrator else Lab.app.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (v.hasVibrator()) v.vibrate(VibrationEffect.createWaveform(Pulse.pattern(f), -1))
    }

    fun sensorThere(): Boolean = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
}
