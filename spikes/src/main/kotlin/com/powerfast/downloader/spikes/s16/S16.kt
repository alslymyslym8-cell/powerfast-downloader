package com.powerfast.downloader.spikes.s16

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.SegmentedDownloader
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.transport.ConnectionMode
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportRequest
import com.powerfast.downloader.spikes.Field
import com.powerfast.downloader.spikes.SpikeCatalog
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.SpikeFooter
import com.powerfast.downloader.spikes.SpikeHeader
import com.powerfast.downloader.spikes.common.LocalContentServer
import com.powerfast.downloader.spikes.common.LocalSocks5Server
import com.powerfast.downloader.spikes.common.ResultWriter
import com.powerfast.downloader.spikes.common.SpikeSettings
import com.powerfast.downloader.spikes.common.TransferLoop
import okhttp3.Call
import okhttp3.Connection
import okhttp3.EventListener
import okhttp3.OkHttpClient
import okhttp3.Protocol
import java.io.File
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** Counts TCP connects and the distinct connections used, client side. */
class ConnectionCounter : EventListener() {
    val connects = AtomicInteger()
    val connections: MutableSet<Int> = ConcurrentHashMap.newKeySet()
    val protocols: MutableSet<String> = ConcurrentHashMap.newKeySet()

    override fun connectStart(call: Call, inetSocketAddress: InetSocketAddress, proxy: Proxy) {
        connects.incrementAndGet()
    }

    override fun connectionAcquired(call: Call, connection: Connection) {
        connections += System.identityHashCode(connection)
        protocols += connection.protocol().toString()
    }
}

object S16 {
    private val rows = ArrayList<Map<String, Any?>>()

    @Volatile private var urlUsed: String? = null

    /**
     * The first test URL that answers a 1-byte ranged GET with 2xx, trying each up to
     * [TransferLoop.FAILURES_BEFORE_FALLBACK] times with the transfer loop's back-off, then the next.
     */
    private fun pickUrl(c: Context, console: SpikeConsole): String? {
        val urls = SpikeSettings.testUrls(c).filter { it.startsWith("https://") }
        if (urls.isEmpty()) { console.log("Set an https test URL on the first screen."); return null }
        val t = OkHttpTransport(OkHttpClient(), readTimeoutMs = 30_000)
        val rnd = java.util.Random()
        urls.forEachIndexed { i, url ->
            for (attempt in 1..TransferLoop.FAILURES_BEFORE_FALLBACK) {
                try {
                    t.newCall(TransportRequest(url, 0, 0)).execute().use { r ->
                        console.log("url#${i + 1} ${TransferLoop.hostOf(url)} attempt $attempt: protocol=${r.protocol} code=${r.code} Server=${r.header("Server") ?: "-"} Content-Length=${r.header("Content-Length") ?: "-"}")
                        if (r.code in 200..299) {
                            urlUsed = url
                            return url
                        }
                    }
                } catch (e: Exception) {
                    console.log("url#${i + 1} ${TransferLoop.hostOf(url)} attempt $attempt: ${e.javaClass.name}: ${e.message}")
                }
                if (attempt < TransferLoop.FAILURES_BEFORE_FALLBACK) Thread.sleep(TransferLoop.backoffMs(attempt, rnd))
            }
            console.log("url#${i + 1} failed ${TransferLoop.FAILURES_BEFORE_FALLBACK} times; trying the next")
        }
        console.log("No test URL answered.")
        return null
    }

    /** Part 1: N parallel ranged segments with three connection modes toward the test URL. */
    fun part1(c: Context, n: Int, segMiB: Long, console: SpikeConsole) {
        val url = pickUrl(c, console) ?: return
        for (mode in listOf(ConnectionMode.SHARED_MULTIPLEXED, ConnectionMode.HTTP11_SHARED_POOL, ConnectionMode.POOL_PER_SEGMENT)) {
            val counter = ConnectionCounter()
            val base = OkHttpClient.Builder().eventListener(counter).build()
            val t = OkHttpTransport(base, mode = mode, readTimeoutMs = 30_000)
            val seg = segMiB * 1024 * 1024
            val bytes = java.util.concurrent.atomic.AtomicLong()
            val codes: MutableSet<Int> = ConcurrentHashMap.newKeySet()
            val start = System.nanoTime()
            val threads = (0 until n).map { i ->
                Thread {
                    try {
                        t.newCall(TransportRequest(url, i * seg, (i + 1) * seg - 1, segmentIndex = i)).execute().use { r ->
                            codes += r.code
                            val buf = ByteArray(64 * 1024)
                            while (true) {
                                val k = r.body.read(buf)
                                if (k < 0) break
                                bytes.addAndGet(k.toLong())
                            }
                        }
                    } catch (e: Exception) {
                        console.log("$mode seg $i: ${e.message}")
                    }
                }.also { it.start() }
            }
            threads.forEach { it.join() }
            val secs = (System.nanoTime() - start) / 1e9
            val row = linkedMapOf<String, Any?>(
                "part" to 1, "url" to url, "mode" to mode.name, "segments" to n, "segmentBytes" to seg, "httpCodes" to codes.sorted().joinToString(),
                "tcpConnects" to counter.connects.get(), "distinctConnections" to counter.connections.size,
                "protocols" to counter.protocols.joinToString(), "MBps" to "%.1f".format(bytes.get() / 1e6 / secs),
                "connectionsEqualN" to (counter.connects.get() == n),
            )
            rows += row
            console.log("$mode: ${counter.connects.get()} TCP connects for $n segments, ${row["protocols"]}, ${row["MBps"]} MB/s")
        }
    }

    /** Part 2: SOCKS5 with username/password through the product's own socket factory (on-device OT-2/OT-3). */
    fun part2(c: Context, console: SpikeConsole) {
        LocalContentServer(42).use { origin ->
            LocalSocks5Server("pf-user", "pf-pass").use { socks ->
                val size = 32L * 1024 * 1024
                val dir = File(c.cacheDir, "s16").apply { deleteRecursively(); mkdirs() }
                val out = File(dir, "out.bin")
                val t = OkHttpTransport(OkHttpClient(), ProxyRoute.Socks5("127.0.0.1", socks.port, "pf-user", "pf-pass"))
                val r = FileChannelStorage.open(out).use { st ->
                    SegmentedDownloader("s16", origin.url("s16", size), t, st, FileJournal(dir, "s16"), DownloadConfig()).run()
                }
                val ok = LocalContentServer.sha256(out) == LocalContentServer.expectedSha256(42, size)
                val row = linkedMapOf<String, Any?>(
                    "part" to 2, "test" to "socks5-auth-loopback", "status" to r.status, "sha256Match" to ok,
                    "proxyAccepted" to socks.accepted.get(), "proxyAuthOk" to socks.authOk.get(), "proxyUpstream" to socks.upstream.get(),
                    "originConnections" to origin.connections.get(), "proxyIpRequests" to socks.ipRequests.get(),
                    "allViaProxy" to (origin.connections.get() == socks.upstream.get()),
                )
                rows += row
                console.log("SOCKS5 loopback: $row")

                val bad = OkHttpTransport(OkHttpClient(), ProxyRoute.Socks5("127.0.0.1", socks.port, "pf-user", "WRONG"))
                val before = origin.connections.get()
                val refused = try {
                    bad.newCall(TransportRequest(origin.url("s16b", 1024))).execute().close()
                    false
                } catch (e: Exception) {
                    true
                }
                rows += linkedMapOf("part" to 2, "test" to "socks5-wrong-password", "refused" to refused, "directOriginConnections" to (origin.connections.get() - before), "proxyAuthFail" to socks.authFail.get())
                console.log("Wrong password refused=$refused, direct connections=${origin.connections.get() - before}")

                val url = urlUsed ?: pickUrl(c, console)
                if (url != null) {
                    val before2 = socks.upstream.get()
                    val code = try {
                        OkHttpTransport(OkHttpClient(), ProxyRoute.Socks5("127.0.0.1", socks.port, "pf-user", "pf-pass"))
                            .newCall(TransportRequest(url, 0, 1_048_575)).execute().use { it.code }
                    } catch (e: Exception) {
                        -1
                    }
                    rows += linkedMapOf("part" to 2, "test" to "socks5-internet", "url" to url, "httpCode" to code, "proxyUpstreamForThisCall" to (socks.upstream.get() - before2), "destinations" to socks.destinations.joinToString())
                    console.log("Internet URL via in-app SOCKS5: HTTP $code")
                }
            }
        }
    }

    fun save(c: Context, console: SpikeConsole) {
        val summary = linkedMapOf<String, Any?>(
            "criterion" to SpikeCatalog.S16.passCriterion,
            "note" to "Connection counts are client side (OkHttp EventListener). Attach the PCAPdroid capture as the packet-level proof.",
            "protocolOfTestUrl" to rows.firstOrNull { it["mode"] == ConnectionMode.SHARED_MULTIPLEXED.name }?.get("protocols"),
            "h2Expected" to Protocol.HTTP_2.toString(),
            "testUrls" to SpikeSettings.testUrls(c).joinToString(" | "),
            "testUrlUsed" to (urlUsed ?: "none answered / not run"),
        )
        val files = ResultWriter.write(c, "S16", summary, rows.toList())
        console.setFiles(files)
        console.log("Saved ${files.joinToString { it.name }}")
    }
}

@Composable
fun S16Screen() {
    val context = LocalContext.current
    val console = remember { SpikeConsole.of("S16") }
    var n by remember { mutableStateOf("4") }
    var seg by remember { mutableStateOf("8") }
    SpikeHeader(SpikeCatalog.S16)
    Text("Test URLs (in order, next after repeated failures): ${SpikeSettings.testUrls(context).joinToString(" · ").ifBlank { "NOT SET — set them on the first screen" }}")
    Field("Segments N", n) { n = it }
    Field("MiB per segment (file must be at least N × this)", seg) { seg = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !console.running.value, onClick = {
            console.launch("s16-1") { S16.part1(context, n.toIntOrNull() ?: 4, seg.toLongOrNull() ?: 8, console) }
        }) { Text("تشغيل الجزء 1") }
        Button(enabled = !console.running.value, onClick = { console.launch("s16-2") { S16.part2(context, console) } }) { Text("تشغيل الجزء 2") }
        OutlinedButton(onClick = { console.launch("s16-save") { S16.save(context, console) } }) { Text("حفظ") }
    }
    SpikeFooter(SpikeCatalog.S16, console)
}
