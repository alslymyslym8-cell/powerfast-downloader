package com.powerfast.downloader.ideas

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import android.net.wifi.WifiManager
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.telephony.TelephonyManager
import com.googlecode.tesseract.android.TessBaseAPI
import com.powerfast.core.ideas.BalanceText
import com.powerfast.core.ideas.Classroom
import com.powerfast.core.ideas.FailureTape
import com.powerfast.core.ideas.HomeComputer
import com.powerfast.core.ideas.PrintedLink
import com.powerfast.core.ideas.SkyFiles
import com.powerfast.core.ideas.Sticker
import com.powerfast.core.unique.Blocks
import com.powerfast.core.unique.ChannelBlocks
import com.powerfast.core.unique.Ticket
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.MainActivity
import com.powerfast.downloader.R
import com.powerfast.downloader.lab.Ask
import com.powerfast.downloader.lab.Lab
import com.powerfast.downloader.lab.Recipes
import com.powerfast.downloader.nearby.Nearby
import com.powerfast.downloader.r1ab.R1ab
import com.powerfast.downloads.DownloadsShared
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.net.DatagramPacket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.MulticastSocket
import java.net.NetworkInterface
import java.net.SocketTimeoutException
import kotlin.coroutines.resume
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** Idea 20: packets to the whole room over Wi-Fi. */
internal class WifiAir(private val sender: Boolean) : Classroom.Air {
    private val lock = Lab.app.getSystemService(WifiManager::class.java).createMulticastLock("pf-class").apply { setReferenceCounted(false); acquire() }
    private val group = InetAddress.getByName(GROUP)
    private val socket: MulticastSocket
    /** The phone that sends, known from its first packet. */
    @Volatile private var teacher: java.net.SocketAddress? = null

    init {
        val host = DownloadsShared.nearby(Lab.app).localAddresses().firstOrNull { ':' !in it }
        val net = host?.let { NetworkInterface.getByInetAddress(InetAddress.getByName(it)) }
        if (net == null) { lock.release(); throw IOException("wifi") }
        socket = MulticastSocket(null as java.net.SocketAddress?)
        try {
            socket.reuseAddress = true
            socket.receiveBufferSize = 4 shl 20
            socket.bind(InetSocketAddress(if (sender) 0 else PORT))
            socket.networkInterface = net
            socket.timeToLive = 1
            if (!sender) socket.joinGroup(InetSocketAddress(group, PORT), net)
        } catch (e: IOException) { close(); throw e }
    }

    override fun shout(b: ByteArray) = send(b, InetSocketAddress(group, PORT))
    override fun tell(b: ByteArray) { teacher?.let { send(b, it) } }
    private fun send(b: ByteArray, to: java.net.SocketAddress) {
        // A full radio queue is not an error; the packet counts as lost and is repaired.
        try { socket.send(DatagramPacket(b, b.size, to)) } catch (e: IOException) { if (socket.isClosed) throw e; Thread.sleep(5) }
    }

    private val buffer = ByteArray(2048)
    override fun hear(timeoutMs: Int): ByteArray? {
        socket.soTimeout = timeoutMs.coerceAtLeast(1)
        val p = DatagramPacket(buffer, buffer.size)
        return try {
            socket.receive(p)
            if (!(p.address as? Inet4Address).let { it != null && (it.isSiteLocalAddress || it.isLinkLocalAddress) }) return null
            if (!sender) teacher = p.socketAddress
            buffer.copyOf(p.length)
        } catch (e: SocketTimeoutException) { null }
    }

    override fun close() { runCatching { socket.close() }; runCatching { lock.release() } }

    private companion object { const val GROUP = "239.77.80.70"; const val PORT = 8734 }
}

internal object Lessons {
    data class Now(val code: String?, val name: String, val size: Long, val part: Float, val listeners: Int = 0, val finished: Int = 0, val running: Boolean = true, val saved: String? = null)
    const val PREFIX = "pfclass:"
    private val _now = MutableStateFlow<Now?>(null)
    val now: StateFlow<Now?> = _now
    @Volatile private var stopped = false

    fun stop() { stopped = true }
    fun clear() { if (_now.value?.running != true) _now.value = null }

    private fun begin() { if (_now.value?.running == true) throw IOException("busy"); stopped = false; Lab.hold(this) }

    fun send(uri: Uri) {
        begin()
        try {
            val (name, _) = Nearby.nameAndSize(uri)
            UriReader(uri).use { r ->
                _now.value = Now(null, name, r.size, 0f)
                val md = java.security.MessageDigest.getInstance("SHA-256")
                r.open(0, r.size).use { i -> val b = ByteArray(1 shl 16); while (true) { val n = i.read(b); if (n < 0) break; md.update(b, 0, n); if (stopped) throw IOException("stopped") } }
                val code = Ticket.newCode()
                WifiAir(true).use { air ->
                    val info = Classroom.Info(name, r.size, md.digest().joinToString("") { "%02x".format(it) })
                    _now.value = Now(PREFIX + code, name, r.size, 0f)
                    Classroom.Sender(info, r.blocks, code, air, SPEED).run(600_000, { stopped }) { p -> _now.value = _now.value?.copy(part = (p.sentBytes.toFloat() / r.size).coerceAtMost(1f), listeners = p.listeners, finished = p.finished) }
                }
            }
        } finally { _now.value = _now.value?.copy(running = false, code = null); Lab.release(this) }
    }

    fun receive(text: String): String {
        val code = text.removePrefix(PREFIX)
        begin()
        val f = Lab.temp("class")
        try {
            _now.value = Now(null, "", 0, 0f)
            return WifiAir(false).use { air ->
                RandomAccessFile(f, "rw").use { raf ->
                    val info = Classroom.Receiver(code, air, ChannelBlocks(raf.channel)).run(
                        space = { i -> if (f.parentFile!!.usableSpace < i.size * 2 + (100 shl 20)) throw IOException("there is not enough space"); raf.setLength(i.size); _now.value = Now(null, i.name, i.size, 0f) },
                        stop = { stopped }, onProgress = { p -> _now.value?.let { if (p - it.part > 0.005f) _now.value = it.copy(part = p) } },
                    )
                    info
                }
            }.let { i -> Lab.publish(f, i.name).name }.also { n -> _now.value = _now.value?.copy(part = 1f, saved = n) }
        } finally { f.delete(); _now.value = _now.value?.copy(running = false); Lab.release(this) }
    }

    /** Access points send to many phones at a low basic speed; faster sending only loses packets. */
    private const val SPEED = 600_000L
}

/** Idea 21. */
internal object Sky {
    class Opened(val files: List<SkyFiles.Found>, private val dir: File) { fun close() { dir.deleteRecursively() } }

    fun open(uri: Uri, stop: () -> Boolean, onBytes: (Long) -> Unit): Opened {
        val dir = Lab.temp("sky").apply { mkdirs() }
        try {
            val s = SkyFiles({ size -> if (size > dir.usableSpace) throw IOException("there is not enough space"); scratch(dir) })
            (Lab.app.contentResolver.openInputStream(uri) ?: throw IOException("cannot open the file")).use { s.read(it, onBytes, stop) }
            if (stop()) throw IOException("stopped")
            return Opened(s.files(), dir)
        } catch (e: Throwable) { dir.deleteRecursively(); throw e }
    }

    private fun scratch(dir: File): Blocks { val f = File.createTempFile("part", null, dir); val c = RandomAccessFile(f, "rw").channel; f.delete(); return ChannelBlocks(c) }
}

/** Idea 22. */
internal object HomePc {
    val paired: HomeComputer? get() = HomeComputer.fromText(Lab.secret("home_pc"))
    fun pair(text: String): Boolean { val ok = HomeComputer.fromText(text) != null; if (ok) Lab.putSecret("home_pc", text.trim()); return ok }
    fun forget() = Lab.putSecret("home_pc", "")

    private fun ask(c: HomeComputer.Call): HomeComputer.State {
        val r = Lab.load(c.url, 64 * 1024, c.headers, c.body)
        if (r.code !in 200..299) throw IOException(if (r.code == 403) Lab.app.getString(R.string.id_pc_refused) else "HTTP ${r.code}")
        return HomeComputer.parse(r.text)
    }

    fun order(url: String, name: String, height: Int, targetBytes: Long?): HomeComputer.State = ask(pc().order(HomeComputer.Order(url, name, height, targetBytes), System.currentTimeMillis())).also { Lab.put("home_order", it.id) }
    fun state(): HomeComputer.State? = Lab.get("home_order").ifEmpty { null }?.let { ask(pc().state(it, System.currentTimeMillis())) }
    fun cancel() { Lab.get("home_order").ifEmpty { null }?.let { runCatching { ask(pc().cancel(it, System.currentTimeMillis())) } }; Lab.put("home_order", "") }
    private fun pc() = paired ?: throw IOException("no computer")

    suspend fun get(s: HomeComputer.State): Long = AppGraph.api.add(AddRequest(url = pc().fileUrl(s.id, System.currentTimeMillis()), fileName = s.name, checksum = s.sha256?.let { "sha256:$it" }, onDuplicate = ConflictPolicy.RENAME)).also { Lab.put("home_order", "") }
}

/** Idea 11: asks the operator with a short code. The answer stays on the phone. */
internal object Balance {
    val saved: Pair<String, Long>? get() = Lab.get("balance_text").ifEmpty { null }?.let { it to (Lab.get("balance_at").toLongOrNull() ?: 0) }

    @SuppressLint("MissingPermission") // asked for on the screen
    suspend fun ask(code: String): String {
        if (!BalanceText.codeOk(code)) throw IOException(Lab.app.getString(R.string.id_bal_bad_code))
        val tm = Lab.app.getSystemService(TelephonyManager::class.java)
        val a = withTimeoutOrNull(40_000) {
            suspendCancellableCoroutine<Result<String>> { c ->
                tm.sendUssdRequest(code.trim(), object : TelephonyManager.UssdResponseCallback() {
                    override fun onReceiveUssdResponse(t: TelephonyManager, request: String, response: CharSequence) { if (c.isActive) c.resume(Result.success(response.toString())) }
                    override fun onReceiveUssdResponseFailed(t: TelephonyManager, request: String, failureCode: Int) { if (c.isActive) c.resume(Result.failure(IOException(Lab.app.getString(R.string.id_bal_no_answer)))) }
                }, Handler(Looper.getMainLooper()))
            }
        } ?: throw IOException(Lab.app.getString(R.string.id_bal_no_answer))
        return a.getOrThrow().also { Lab.put("balance_text", it); Lab.put("balance_at", System.currentTimeMillis().toString()) }
    }
}

/** Idea 17: reads printed addresses in camera pictures. */
internal object PaperLink {
    private fun engine(): TessBaseAPI = com.powerfast.downloader.r1ac.ocrEngine(Lab.app, "eng").apply { setVariable("load_system_dawg", "0"); setVariable("load_freq_dawg", "0") }

    /** Keeps one reader for many pictures. */
    class Reader : AutoCloseable {
        private val tess = engine()
        fun read(b: Bitmap): List<String> { tess.setImage(b); return try { PrintedLink.candidates(tess.utF8Text.orEmpty()) } finally { tess.clear() } }
        override fun close() = tess.recycle()
    }

    /** The grey plane of a camera picture, upright, the middle part only. */
    fun upright(y: ByteArray, stride: Int, w: Int, h: Int, degrees: Int): Bitmap {
        val px = IntArray(w * h) { i -> val v = y[i / w * stride + i % w].toInt() and 255; (255 shl 24) or (v shl 16) or (v shl 8) or v }
        val b = Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888)
        val r = if (degrees == 0) b else Bitmap.createBitmap(b, 0, 0, w, h, Matrix().apply { postRotate(degrees.toFloat()) }, true).also { b.recycle() }
        val band = r.height / 2
        return Bitmap.createBitmap(r, 0, r.height / 4, r.width, band).also { if (it !== r) r.recycle() }
    }

    /** The guesses that a site really answers, with the name and size of what is there. */
    fun alive(guesses: List<String>): Triple<String, String, Long?>? {
        for (u in guesses.take(12)) {
            val r = runCatching { Lab.request(com.powerfast.core.transport.TransportRequest(u, 0, 0)).execute().use { a -> if (a.code in 200..299) Triple(u, a.header("Content-Type").orEmpty().substringBefore(';'), a.header("Content-Range")?.substringAfterLast('/')?.toLongOrNull()) else null } }.getOrNull()
            if (r != null) return r
        }
        return null
    }
}

/** Idea 19: one failed page, recorded without anything private, and a repair that was tried on the recording. */
internal object Repair {
    class Case(val tape: FailureTape, val name: String?, val size: Long?)
    class Fix(val case: Case, val steps: List<String>, val recipe: com.powerfast.core.unique.SitePlugin)

    fun record(page: String, problem: String, name: String?, size: Long?): Case = Case(FailureTape.record(page, problem, Lab.page(page)), name, size)

    fun repair(c: Case): Fix {
        if (!Ask.ready) throw IOException(Lab.app.getString(R.string.id_fix_no_ai))
        val (steps, _) = c.tape.repair(3, Ask::talk) ?: throw IOException(Lab.app.getString(R.string.id_fix_none))
        return Fix(c, steps, c.tape.final(steps, c.name, c.size) ?: throw IOException(Lab.app.getString(R.string.id_fix_none)))
    }

    /** Only after the user agreed: one real try, then the recipe is kept. Returns what is still wrong, or null. */
    fun keep(f: Fix): String? = Recipes.test(f.recipe).let { e -> e.problem ?: run { Recipes.add(f.recipe.toJson()); null } }
}

/** Idea 18: a sticker with this app's own mark was touched. Downloads from a link are always shown before they start. */
class StickerActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        @Suppress("DEPRECATION")
        val m = intent?.takeIf { it.action == NfcAdapter.ACTION_NDEF_DISCOVERED }?.getParcelableArrayExtra(NfcAdapter.EXTRA_NDEF_MESSAGES)?.firstOrNull() as? NdefMessage
        val s = m?.records?.firstOrNull { it.toMimeType() == Sticker.MIME }?.let { Sticker.parse(String(it.payload, Charsets.UTF_8)) }
        when (s) {
            Sticker.StartQueue -> Lab.scope.launch { AppGraph.api.resumeAll() }
            Sticker.PauseAll -> Lab.scope.launch { AppGraph.api.pauseAll() }
            is Sticker.Link -> startActivity(Intent(this, MainActivity::class.java).setAction(Intent.ACTION_VIEW).setData(Uri.parse(s.url)).putExtra(R1ab.EXTRA_NO_QUICK, true))
            null -> Unit
        }
        R1ab.toast(this, getString(when (s) { Sticker.StartQueue -> R.string.id_nfc_started; Sticker.PauseAll -> R.string.id_nfc_paused; is Sticker.Link -> R.string.id_nfc_link; null -> R.string.id_nfc_unknown }))
        if (s is Sticker.Link && s.sha256 != null) expected = s.url to s.sha256
        finish()
    }

    companion object {
        /** The fingerprint of the file a touched sticker promised; the add sheet fills it in. */
        @Volatile var expected: Pair<String, String?>? = null
    }
}

internal object Stickers {
    fun there(c: Context): Boolean? = NfcAdapter.getDefaultAdapter(c)?.isEnabled

    /** Waits for the next sticker at the back of the phone and writes [s] on it. */
    suspend fun write(a: Activity, s: Sticker) {
        val nfc = NfcAdapter.getDefaultAdapter(a) ?: throw IOException(a.getString(R.string.id_nfc_none))
        val message = NdefMessage(NdefRecord.createMime(Sticker.MIME, s.toText().toByteArray()), NdefRecord.createApplicationRecord(a.packageName))
        try {
            val r = withTimeoutOrNull(60_000) {
                suspendCancellableCoroutine<Result<Unit>> { c ->
                    nfc.enableReaderMode(a, { tag -> val x = runCatching { put(tag, message) }; if (c.isActive) c.resume(x) },
                        NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_B or NfcAdapter.FLAG_READER_NFC_F or NfcAdapter.FLAG_READER_NFC_V, null)
                }
            } ?: throw IOException(a.getString(R.string.id_nfc_timeout))
            r.getOrThrow()
        } finally {
            a.runOnUiThread { runCatching { nfc.disableReaderMode(a) } }
        }
    }

    private fun put(tag: Tag, m: NdefMessage) {
        val n = Ndef.get(tag)
        if (n != null) n.use {
            it.connect()
            if (!it.isWritable) throw IOException(Lab.app.getString(R.string.id_nfc_locked))
            if (it.maxSize < m.byteArrayLength) throw IOException(Lab.app.getString(R.string.id_nfc_small))
            it.writeNdefMessage(m)
        } else (NdefFormatable.get(tag) ?: throw IOException(Lab.app.getString(R.string.id_nfc_small))).use { it.connect(); it.format(m) }
    }
}
