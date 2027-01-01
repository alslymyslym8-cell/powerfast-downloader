package com.powerfast.core.unique

import com.google.zxing.RGBLuminanceSource
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportRequest
import java.io.ByteArrayInputStream
import java.net.InetAddress
import java.net.Socket
import java.util.Random
import java.util.concurrent.atomic.AtomicLong
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NearbyTest {
    private val ticket = Ticket(Ticket.Kind.FILE, "صورة 1.jpg", listOf("192.168.43.1"), 40123, Ticket.newCode(), 5_000_000_000, Ticket.Wifi("DIRECT-ab", "secret12"))

    @Test
    fun `a ticket survives text, and addresses outside the local network are refused`() {
        assertEquals(ticket, Ticket.fromText(ticket.toText()))
        assertNull(Ticket.fromText(ticket.copy(hosts = listOf("8.8.8.8")).toText()))
        assertNull(Ticket.fromText(ticket.copy(hosts = listOf("127.0.0.1")).toText()))
        assertNull(Ticket.fromText("powerfast:AAAA"))
        assertNull(Ticket.fromText("https://example.com"))
        assertTrue(ticket.toBytes().size < 150)
    }

    @Test
    fun `sound carries a ticket through noise, an echo and another volume`() {
        val data = ticket.toBytes()
        val s = SoundCode.encode(data)
        assertTrue(s.size / SoundCode.RATE < 12, "takes ${s.size / SoundCode.RATE} s")
        val r = Random(4)
        val heard = ShortArray(s.size + 30_000) { i ->
            val a = s.getOrElse(i - 12_345) { 0 } * 0.2 + s.getOrElse(i - 12_345 - 700) { 0 } * 0.06
            (a + r.nextGaussian() * 900).toInt().coerceIn(-32768, 32767).toShort()
        }
        val got = ArrayList<ByteArray>()
        val l = SoundCode.Listener { got += it }
        heard.toList().chunked(1777).forEach { l.feed(it.toShortArray()) }
        assertEquals(1, got.size)
        assertArrayEquals(data, got[0])
    }

    @Test
    fun `noise and a damaged sound give nothing`() {
        val r = Random(1)
        val got = ArrayList<ByteArray>()
        val l = SoundCode.Listener { got += it }
        l.feed(ShortArray(SoundCode.RATE * 5) { (r.nextGaussian() * 5000).toInt().coerceIn(-32768, 32767).toShort() })
        val s = SoundCode.encode(ByteArray(60) { it.toByte() })
        for (i in s.size / 2 until s.size) s[i] = 0
        l.feed(s); l.feed(ShortArray(SoundCode.RATE * 3))
        assertEquals(0, got.size)
    }

    @Test
    fun `a file crosses in moving codes although the camera misses a third of them`() {
        val file = ByteArray(100_000).also { Random(7).nextBytes(it) }
        val s = MovingCode.Sender("كتاب.pdf", file)
        val r = MovingCode.Receiver()
        val miss = Random(3)
        var n = 0
        var shown = 0
        var done: MovingCode.Result? = null
        while (done == null && n < s.parts * 3) {
            val c = s.code(n++)
            if (miss.nextInt(3) == 0) continue
            shown++
            done = r.add(c)
        }
        assertNotNull(done)
        assertEquals("كتاب.pdf", done!!.name)
        assertArrayEquals(file, done.data)
        assertTrue(shown < s.parts * 1.4, "$shown codes for ${s.parts} parts")
    }

    @Test
    fun `a moving code can be read back from a picture`() {
        val text = MovingCode.Sender("a", ByteArray(5000) { (it * 31).toByte() }).code(3)
        val q = Qr.make(text)
        val k = 4
        val w = q.size * k
        val px = IntArray(w * w) { if (q.dark(it % w / k, it / w / k)) 0xFF202020.toInt() else 0xFFE0E0E0.toInt() }
        assertEquals(text, Qr.read(RGBLuminanceSource(w, w, px)))
        assertNull(Qr.read(RGBLuminanceSource(50, 50, IntArray(2500) { -1 })))
    }

    @Test
    fun `a shared file is given in ranges and only with its code`() {
        val file = ByteArray(300_000).also { Random(2).nextBytes(it) }
        val code = Ticket.newCode()
        FileShare(code, file.size.toLong(), local = false, open = { from -> ByteArrayInputStream(file, from.toInt(), file.size) }).use { srv ->
            val port = srv.start()
            val t = OkHttpTransport(OkHttpClient(), ProxyRoute.Direct)
            t.newCall(TransportRequest("http://127.0.0.1:$port/$code/x", 1000, 200_999)).execute().use {
                assertEquals(206, it.code)
                assertArrayEquals(file.copyOfRange(1000, 201_000), it.body.readBytes())
            }
            t.newCall(TransportRequest("http://127.0.0.1:$port/wrongcode/x")).execute().use { assertEquals(404, it.code) }
            t.newCall(TransportRequest("http://127.0.0.1:$port/$code/x", 300_000, 300_010)).execute().use { assertEquals(416, it.code) }
        }
    }

    private fun lender(code: String, budget: () -> Long, used: AtomicLong, test: Boolean = true) =
        DataLender(code, budget, { InetAddress.getAllByName(it).toList() }, { a -> Socket().apply { connect(a, 3000) } }, { used.addAndGet(it) }, test)

    @Test
    fun `mobile data is lent with the code, counted, and stops at the budget`() {
        val body = ByteArray(400_000) { it.toByte() }
        MockWebServer().use { web ->
            web.start()
            repeat(3) { web.enqueue(MockResponse.Builder().body(Buffer().write(body)).build()) }
            val used = AtomicLong()
            val code = Ticket.newCode()
            lender(code, { 600_000 - used.get() }, used).use { l ->
                val port = l.start()
                fun via(pass: String) = OkHttpTransport(OkHttpClient(), ProxyRoute.Http("127.0.0.1", port, DataLender.USER, pass))
                val url = web.url("/f").toString()
                via(code).newCall(TransportRequest(url)).execute().use { assertArrayEquals(body, it.body.readBytes()) }
                assertTrue(used.get() in 400_000..402_000)
                val second = runCatching { via(code).newCall(TransportRequest(url)).execute().use { it.body.readBytes().size } }
                assertTrue(second.getOrDefault(0) < body.size)
                assertTrue(runCatching { via("wrong").newCall(TransportRequest(url)).execute().use { it.code } }.getOrDefault(407) == 407)
            }
        }
    }

    @Test
    fun `the lender does not open addresses of its own network`() {
        val s = lender(Ticket.newCode(), { 1000 }, AtomicLong(), test = false)
        s.use {
            val m = DataLender::class.java.getDeclaredMethod("serve", NearbyServer.Request::class.java, Socket::class.java).apply { isAccessible = true }
            for (host in listOf("192.168.1.1", "127.0.0.1", "10.0.0.1")) {
                val out = java.io.ByteArrayOutputStream()
                val sock = object : Socket() { override fun getOutputStream() = out }
                val f = DataLender::class.java.getDeclaredField("code").apply { isAccessible = true }.get(s) as String
                val auth = "Basic " + java.util.Base64.getEncoder().encodeToString("pf:$f".toByteArray())
                m.invoke(s, NearbyServer.Request("CONNECT", "$host:443", listOf("Proxy-Authorization" to auth), ByteArrayInputStream(ByteArray(0))), sock)
                assertTrue(out.toString().startsWith("HTTP/1.1 403"), out.toString())
            }
        }
    }
}
