package com.powerfast.downloader.lab

import android.content.Context
import android.net.Uri
import com.powerfast.core.net.ProxySpec
import com.powerfast.core.unique.NewsConnection
import com.powerfast.core.unique.Nzb
import com.powerfast.core.unique.UsenetJob
import com.powerfast.downloader.AppGraph
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import javax.net.ssl.SSLParameters
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** R08 and R09: Usenet with the user's own account. */
object News {
    data class Account(val host: String, val port: Int, val user: String, val connections: Int)
    data class Job(val name: String, val progress: UsenetJob.Progress? = null, val outputs: List<UsenetJob.Output> = emptyList(), val saved: List<String> = emptyList(), val error: String? = null, val running: Boolean = true)

    private val _job = MutableStateFlow<Job?>(null)
    val job: StateFlow<Job?> = _job
    private var engine: UsenetJob? = null
    private var player: Player? = null

    fun account(): Account? = Lab.get("news_host").takeIf { it.isNotEmpty() }?.let { Account(it, Lab.get("news_port").toIntOrNull() ?: 563, Lab.get("news_user"), (Lab.get("news_connections").toIntOrNull() ?: 8).coerceIn(1, 30)) }
    fun setAccount(a: Account, password: String?) { Lab.put("news_host", a.host.trim()); Lab.put("news_port", "${a.port}"); Lab.put("news_user", a.user.trim()); Lab.put("news_connections", "${a.connections}"); if (password != null) Lab.putSecret("news_password", password) }

    private suspend fun connector(): () -> NewsConnection {
        val a = account() ?: throw IOException("no account")
        // A proxy that only web traffic can use must not be passed by silently.
        val route = ProxySpec.parse(AppGraph.api.settings.first().proxy)
        if (route !is com.powerfast.core.net.ProxyRoute.Direct) throw IOException("Usenet does not work through the proxy set in the app")
        val password = Lab.secret("news_password")
        return {
            val raw = Socket().apply { connect(InetSocketAddress(a.host, a.port), 15_000); soTimeout = 60_000 }
            try {
                val s = if (a.port == 119) raw else ((SSLSocketFactory.getDefault() as SSLSocketFactory).createSocket(raw, a.host, a.port, true) as SSLSocket).apply { sslParameters = SSLParameters().apply { endpointIdentificationAlgorithm = "HTTPS"; serverNames = listOf(javax.net.ssl.SNIHostName(a.host)) }; startHandshake() }
                NewsConnection(s, a.user, password)
            } catch (e: IOException) {
                raw.close()
                throw e
            }
        }
    }

    suspend fun start(nzb: Uri) {
        if (_job.value?.running == true) throw IOException("one download at a time")
        val text = Lab.app.contentResolver.openInputStream(nzb)?.use { i -> i.readBytes().also { if (it.size > 64 shl 20) throw IOException("the NZB file is too long") } } ?: throw IOException("the file cannot be opened")
        val items = Nzb.parse(String(text))
        val name = com.powerfast.downloader.nearby.Nearby.nameAndSize(nzb).first.removeSuffix(".nzb")
        val dir = File(Lab.app.getExternalFilesDir(null) ?: Lab.app.filesDir, "usenet").apply { deleteRecursively() }
        val need = items.sumOf { it.bytes }
        if (dir.parentFile!!.usableSpace < need) throw IOException("needs ${need shr 20} MiB of free space")
        val j = UsenetJob(items, dir, account()?.connections ?: 1, connector())
        player?.close()
        engine = j
        _job.value = Job(name)
        Lab.hold(j)
        Lab.scope.launch {
            var last = 0L
            try {
                val out = j.run({ o -> player = Player(j, o); _job.update { it?.copy(outputs = o) } }, { p -> val t = System.currentTimeMillis(); if (t - last > 400 || p.repairing) { last = t; _job.update { it?.copy(progress = p) } } })
                // Somebody is still watching: the files move when the player lets go.
                while (player?.busy == true && !j.stopped) kotlinx.coroutines.delay(2_000)
                player?.close()
                j.closeFiles()
                val saved = out.map { Lab.publish(it.file, it.name).name }
                _job.update { it?.copy(saved = saved, running = false) }
            } catch (e: Exception) {
                player?.close()
                _job.update { it?.copy(error = if (j.stopped) "stopped" else e.message ?: e.javaClass.simpleName, running = false) }
            } finally {
                j.closeFiles()
                dir.deleteRecursively()
                Lab.release(j)
            }
        }
    }

    fun stop() { engine?.stopped = true }
    fun clear() { if (_job.value?.running != true) _job.value = null }

    /** Opens a file in a player of the phone while it is still arriving. */
    fun play(context: Context, o: UsenetJob.Output) {
        val url = player?.url(o) ?: return
        val type = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(o.name.substringAfterLast('.').lowercase()) ?: "video/*"
        val i = android.content.Intent(android.content.Intent.ACTION_VIEW).setDataAndType(Uri.parse(url), type).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        try { context.startActivity(i) } catch (e: android.content.ActivityNotFoundException) { throw IOException("no video player is installed") }
    }

    /** A web server for players on this phone only; the address holds a secret. */
    private class Player(private val j: UsenetJob, private val outputs: List<UsenetJob.Output>) : AutoCloseable {
        private val server = ServerSocket(0, 20, InetAddress.getByName("127.0.0.1"))
        private val code = com.powerfast.core.unique.Ticket.newCode()
        private val open = java.util.concurrent.atomic.AtomicInteger()
        @Volatile private var lastAt = 0L
        val busy: Boolean get() = open.get() > 0 || System.currentTimeMillis() - lastAt < 10_000

        init { Thread({ while (!server.isClosed) { val s = try { server.accept() } catch (e: IOException) { break }; Thread({ open.incrementAndGet(); try { s.use(::serve) } catch (e: IOException) { } finally { open.decrementAndGet(); lastAt = System.currentTimeMillis() } }, "pf-play").start() } }, "pf-play").start() }

        fun url(o: UsenetJob.Output) = "http://127.0.0.1:${server.localPort}/$code/${outputs.indexOf(o)}/${Uri.encode(o.name)}"

        private fun serve(s: Socket) {
            s.soTimeout = 30_000
            val r = com.powerfast.core.unique.NearbyServer.Request.read(s.getInputStream()) ?: return
            val p = r.target.removePrefix("/").split('/')
            val o = p.getOrNull(1)?.toIntOrNull()?.let(outputs::getOrNull)
            fun say(l: String, h: String = "") = s.getOutputStream().write("HTTP/1.1 $l\r\n${h}Connection: close\r\n\r\n".toByteArray())
            if (o == null || p[0] != code) return say("404 Not Found")
            val m = Regex("bytes=(\\d+)-(\\d*)").find(r.header("Range").orEmpty())
            val from = m?.groupValues?.get(1)?.toLong() ?: 0; val to = m?.groupValues?.get(2)?.toLongOrNull()?.coerceAtMost(o.size - 1) ?: (o.size - 1)
            if (from > to) return say("416 Range Not Satisfiable")
            val head = "Accept-Ranges: bytes\r\nContent-Length: ${to - from + 1}\r\nContent-Type: ${android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(o.name.substringAfterLast('.').lowercase()) ?: "application/octet-stream"}\r\n"
            if (m != null) say("206 Partial Content", head + "Content-Range: bytes $from-$to/${o.size}\r\n") else say("200 OK", head)
            if (r.method == "HEAD") return
            val i: InputStream = j.play(o, from)
            val b = ByteArray(64 * 1024)
            var left = to - from + 1
            while (left > 0) { val n = i.read(b, 0, minOf(left, b.size.toLong()).toInt()); if (n < 0) break; s.getOutputStream().write(b, 0, n); left -= n }
        }

        override fun close() { runCatching { server.close() } }
    }
}
