package com.powerfast.protocols.ftp

import java.io.BufferedReader
import java.io.Closeable
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket

/**
 * In-process FTP/FTPS server for the JVM tests (test fixture, not product code). It speaks enough of
 * RFC 959/2228/2389/2428/3659 for the client and can misbehave on purpose (faults below).
 * The TLS key is the self-signed test certificate `ftps-test.p12` (CN/SAN localhost, test use only).
 */
class FakeFtpServer(
    private val implicitTls: Boolean = false,
    private val user: String = "alice",
    private val password: String = "s3cret-Pa55",
) : Closeable {
    class RemoteFile(@Volatile var data: ByteArray, @Volatile var mtime: String = "20260102030405")

    val files = ConcurrentHashMap<String, RemoteFile>()
    val dirs: MutableSet<String> = ConcurrentHashMap.newKeySet<String>().apply { add("/") }
    /** Raw extra lines returned by LIST/MLSD for a directory (to inject hostile names). */
    val extraListLines = ConcurrentHashMap<String, List<String>>()

    // Behaviour switches
    @Volatile var allowAnonymous = false
    @Volatile var supportEpsv = true
    @Volatile var supportPort = true
    @Volatile var supportRest = true
    @Volatile var supportMdtm = true
    @Volatile var supportMlsd = true
    @Volatile var supportAuthTls = true
    @Volatile var supportUtf8 = true
    @Volatile var supportXsha256 = true
    @Volatile var pasvAddress = "10,255,255,1" // deliberately wrong: the client must ignore it
    /** Each RETR while this is > 0 sends only [dropAfterBytes] bytes, then cuts the data connection and answers 426. */
    val dropTransfers = AtomicInteger(0)
    @Volatile var dropAfterBytes = 0
    /** Milliseconds to sleep per 16 KiB sent (to make transfers slow enough to pause). */
    @Volatile var throttleMsPerChunk = 0L

    // Observations
    val commands: MutableList<String> = Collections.synchronizedList(ArrayList())
    val controlConnections = AtomicInteger()
    val dataConnections = AtomicInteger()
    val tlsDataConnections = AtomicInteger()
    val plainDataAfterProtP = AtomicInteger()

    private val server = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))
    private val open = CopyOnWriteArrayList<Closeable>()
    val port: Int get() = server.localPort

    private val ssl: SSLContext by lazy {
        val ks = KeyStore.getInstance("PKCS12")
        FakeFtpServer::class.java.getResourceAsStream("/ftps-test.p12").use { ks.load(it, STORE_PASSWORD) }
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        kmf.init(ks, STORE_PASSWORD)
        SSLContext.getInstance("TLS").apply { init(kmf.keyManagers, null, null) }
    }

    init {
        Thread({
            while (!server.isClosed) {
                val s = try { server.accept() } catch (_: Exception) { break }
                open += s
                controlConnections.incrementAndGet()
                Thread({ runCatching { Session(s).run() }; runCatching { s.close() } }, "fake-ftp-session").apply { isDaemon = true }.start()
            }
        }, "fake-ftp-accept").apply { isDaemon = true }.start()
    }

    fun put(path: String, data: ByteArray, mtime: String = "20260102030405") {
        files[path] = RemoteFile(data, mtime)
        var d = path.substringBeforeLast('/')
        while (true) { dirs += d.ifEmpty { "/" }; if (d.isEmpty()) break; d = d.substringBeforeLast('/') }
    }

    fun sawCommand(prefix: String): Boolean = synchronized(commands) { commands.any { it.startsWith(prefix) } }
    fun count(prefix: String): Int = synchronized(commands) { commands.count { it.startsWith(prefix) } }

    private fun serverTls(s: Socket): SSLSocket {
        val t = ssl.socketFactory.createSocket(s, s.inetAddress.hostAddress, s.port, true) as SSLSocket
        t.useClientMode = false
        t.startHandshake()
        return t
    }

    private inner class Session(private var socket: Socket) {
        private lateinit var reader: BufferedReader
        private lateinit var out: OutputStream
        private var loggedIn = false
        private var pendingUser: String? = null
        private var passive: ServerSocket? = null
        private var restart = 0L
        private var active: Pair<String, Int>? = null
        private var tls = false
        private var protP = false
        private var utf8 = false

        private fun bind() {
            reader = BufferedReader(InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))
            out = socket.getOutputStream()
        }

        private fun reply(line: String) {
            out.write((line + "\r\n").toByteArray(StandardCharsets.UTF_8))
            out.flush()
        }

        fun run() {
            if (implicitTls) { socket = serverTls(socket); tls = true }
            bind()
            reply("220 PowerFast fake FTP ready")
            while (true) {
                val line = reader.readLine() ?: return
                val verb = line.substringBefore(' ').uppercase()
                val arg = line.substringAfter(' ', "")
                commands += if (verb == "PASS") "PASS <hidden>" else line
                if (verb == "PASS") passwordsSeen += arg
                when (verb) {
                    "AUTH" -> if (supportAuthTls && arg.uppercase() == "TLS") {
                        reply("234 AUTH TLS ok"); socket = serverTls(socket); tls = true; bind()
                    } else reply("502 AUTH not supported")
                    "USER" -> { pendingUser = arg; if (arg == "anonymous" && allowAnonymous) reply("331 any password") else reply("331 password required") }
                    "PASS" -> {
                        loggedIn = (pendingUser == user && arg == password) || (pendingUser == "anonymous" && allowAnonymous)
                        reply(if (loggedIn) "230 logged in" else "530 Login incorrect")
                    }
                    "PBSZ" -> reply(if (tls) "200 PBSZ=0" else "503 no TLS")
                    "PROT" -> if (tls && arg.uppercase() == "P") { protP = true; reply("200 PROT P ok") } else reply("536 not supported")
                    "QUIT" -> { reply("221 bye"); return }
                    "FEAT" -> {
                        val f = ArrayList<String>()
                        if (supportEpsv) f += "EPSV"
                        if (supportMdtm) f += "MDTM"
                        if (supportMlsd) f += "MLST type*;size*;modify*;"
                        if (supportRest) f += "REST STREAM"
                        f += "SIZE"
                        if (supportUtf8) f += "UTF8"
                        if (supportXsha256) f += "XSHA256"
                        if (supportAuthTls) f += "AUTH TLS"
                        out.write(("211-Features:\r\n" + f.joinToString("") { " $it\r\n" } + "211 End\r\n").toByteArray(StandardCharsets.UTF_8))
                        out.flush()
                    }
                    "OPTS" -> if (arg.uppercase() == "UTF8 ON" && supportUtf8) { utf8 = true; reply("200 UTF8 on") } else reply("501 bad option")
                    else -> if (!loggedIn) reply("530 Please login") else authed(verb, arg)
                }
            }
        }

        private fun authed(verb: String, arg: String) {
            when (verb) {
                "TYPE" -> reply("200 type set")
                "NOOP" -> reply("200 ok")
                "CWD" -> reply(if (arg in dirs) "250 ok" else "550 no such directory")
                "SIZE" -> files[arg]?.let { reply("213 ${it.data.size}") } ?: reply("550 no such file")
                "MDTM" -> if (!supportMdtm) reply("502 not implemented") else files[arg]?.let { reply("213 ${it.mtime}") } ?: reply("550 no such file")
                "XSHA256" -> if (!supportXsha256) reply("502 not implemented") else files[arg]?.let {
                    reply("250 " + MessageDigest.getInstance("SHA-256").digest(it.data).joinToString("") { b -> "%02X".format(b) })
                } ?: reply("550 no such file")
                "REST" -> if (supportRest && arg.toLongOrNull() != null) { restart = arg.toLong(); reply("350 restarting at $restart") } else reply("502 REST not implemented")
                "EPSV" -> if (supportEpsv) { val p = newPassive(); reply("229 Entering Extended Passive Mode (|||$p|)") } else reply("500 EPSV not understood")
                "PASV" -> { val p = newPassive(); reply("227 Entering Passive Mode ($pasvAddress,${p / 256},${p % 256})") }
                "PORT" -> if (!supportPort) reply("500 illegal PORT") else { val n = arg.split(',').map { it.toInt() }; active = n.take(4).joinToString(".") to n[4] * 256 + n[5]; reply("200 ok") }
                "STOR" -> active?.let { (h, p) ->
                    reply("150 opening data connection")
                    files[arg] = RemoteFile(Socket(h, p).use { it.getInputStream().readBytes() })
                    reply("226 stored")
                } ?: reply("425 no address")
                "RETR" -> retr(arg)
                "MLSD" -> if (supportMlsd) listing(arg, machine = true) else reply("500 MLSD not understood")
                "LIST" -> listing(arg, machine = false)
                else -> reply("502 command not implemented")
            }
        }

        private fun newPassive(): Int {
            passive?.close()
            val p = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
            p.soTimeout = 10_000
            open += p
            passive = p
            return p.localPort
        }

        private fun acceptData(): Socket? {
            val p = passive ?: run { reply("425 use EPSV or PASV first"); return null }
            passive = null
            val s = try { p.accept() } catch (_: Exception) { reply("425 no data connection"); return null } finally { p.close() }
            open += s
            dataConnections.incrementAndGet()
            return s
        }

        private fun dataStream(raw: Socket): Socket {
            if (!protP) { if (tls) plainDataAfterProtP.incrementAndGet(); return raw }
            tlsDataConnections.incrementAndGet()
            return serverTls(raw)
        }

        private fun retr(path: String) {
            val f = files[path]
            val offset = restart
            restart = 0
            if (f == null) { reply("550 no such file"); return }
            val raw = acceptData() ?: return
            reply("150 opening data connection")
            var ok = true
            try {
                val data = dataStream(raw)
                val o = data.getOutputStream()
                val bytes = f.data
                val drop = dropTransfers.get() > 0 && dropTransfers.getAndDecrement() > 0
                val end = if (drop) minOf(bytes.size.toLong(), offset + dropAfterBytes).toInt() else bytes.size
                var pos = offset.coerceAtMost(bytes.size.toLong()).toInt()
                while (pos < end) {
                    val n = minOf(16 * 1024, end - pos)
                    o.write(bytes, pos, n)
                    pos += n
                    if (throttleMsPerChunk > 0) { o.flush(); Thread.sleep(throttleMsPerChunk) }
                }
                o.flush()
                if (drop) { ok = false; raw.setSoLinger(true, 0); raw.close() } else data.close()
            } catch (_: Exception) {
                ok = false
            } finally {
                runCatching { raw.close() }
            }
            reply(if (ok) "226 transfer complete" else "426 connection closed; transfer aborted")
        }

        private fun listing(path: String, machine: Boolean) {
            val dir = path.ifEmpty { "/" }
            if (dir !in dirs) { reply("550 no such directory"); return }
            val raw = acceptData() ?: return
            reply("150 here comes the listing")
            val prefix = if (dir == "/") "/" else "$dir/"
            val lines = ArrayList<String>()
            for ((p, f) in files) {
                if (!p.startsWith(prefix) || p.substring(prefix.length).contains('/')) continue
                val name = p.substring(prefix.length)
                lines += if (machine) "type=file;size=${f.data.size};modify=${f.mtime}; $name" else "-rw-r--r--   1 ftp      ftp      ${f.data.size} Jan 02 03:04 $name"
            }
            for (d in dirs) {
                if (d == dir || !d.startsWith(prefix) || d.substring(prefix.length).contains('/')) continue
                val name = d.substring(prefix.length)
                lines += if (machine) "type=dir;modify=20260101000000; $name" else "drwxr-xr-x   2 ftp      ftp          4096 Jan 01 00:00 $name"
            }
            lines += extraListLines[dir].orEmpty()
            try {
                val data = dataStream(raw)
                data.getOutputStream().apply { write(lines.joinToString("") { "$it\r\n" }.toByteArray(StandardCharsets.UTF_8)); flush() }
                data.close()
            } finally {
                runCatching { raw.close() }
            }
            reply("226 listing complete")
        }
    }

    val passwordsSeen: MutableList<String> = Collections.synchronizedList(ArrayList())

    override fun close() {
        runCatching { server.close() }
        open.forEach { runCatching { it.close() } }
    }

    companion object {
        val STORE_PASSWORD = "testfixture".toCharArray()

        /** The test certificate as the only trust anchor (what a user-imported private CA would be). */
        fun testTrustStore(): KeyStore {
            val ks = KeyStore.getInstance("PKCS12")
            FakeFtpServer::class.java.getResourceAsStream("/ftps-test.p12").use { ks.load(it, STORE_PASSWORD) }
            val anchors = KeyStore.getInstance(KeyStore.getDefaultType()).apply { load(null, null) }
            anchors.setCertificateEntry("test", ks.getCertificate("server"))
            return anchors
        }
    }
}
