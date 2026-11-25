package com.powerfast.core.r2

import com.powerfast.core.r2.dns.AddressPolicy
import com.powerfast.core.r2.dns.DnsExchange
import com.powerfast.core.r2.dns.DnsMessage
import com.powerfast.core.r2.dns.DohExchange
import com.powerfast.core.r2.dns.IpFamily
import com.powerfast.core.r2.dns.Resolver
import com.powerfast.core.r2.dns.StreamDnsExchange
import com.powerfast.core.r2.dns.UdpDnsExchange
import com.powerfast.core.r2.tls.ClientCertificates
import com.powerfast.core.r2.tls.Tls13Policy
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.File
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.UnknownHostException

class DnsTlsTest {
    private val v4a = InetAddress.getByName("93.184.216.34")
    private val v4b = InetAddress.getByName("10.1.2.3")
    private val v6a = InetAddress.getByName("2001:db8::1")

    /** Builds a response to [query]: copies the question, adds a CNAME then one record per address of the asked type. */
    private fun respond(query: ByteArray, addresses: List<InetAddress>, rcode: Int = 0, ttl: Int = 120, truncated: Boolean = false): ByteArray {
        val qtype = ((query[query.size - 4].toInt() and 0xff) shl 8) or (query[query.size - 3].toInt() and 0xff)
        val recs = addresses.filter { (qtype == DnsMessage.TYPE_A && it.address.size == 4) || (qtype == DnsMessage.TYPE_AAAA && it.address.size == 16) }
        val out = ByteArrayOutputStream()
        fun u16(v: Int) { out.write(v ushr 8 and 0xff); out.write(v and 0xff) }
        out.write(query, 0, 2)
        u16(0x8180 or rcode or (if (truncated) 0x0200 else 0))
        u16(1); u16(if (recs.isEmpty()) 0 else recs.size + 1); u16(0); u16(0)
        out.write(query, 12, query.size - 12)
        if (recs.isNotEmpty()) {
            u16(0xc00c); u16(DnsMessage.TYPE_CNAME); u16(1); u16(0); u16(ttl); u16(2); u16(0xc00c)
            for (a in recs) { u16(0xc00c); u16(qtype); u16(1); u16(0); u16(ttl); u16(a.address.size); out.write(a.address) }
        }
        return out.toByteArray()
    }

    @Test
    fun wireFormat() {
        val q = DnsMessage.query(0x1234, "www.Example.com.", DnsMessage.TYPE_A)
        assertEquals(12 + 17 + 4, q.size); assertEquals(0x12, q[0].toInt()); assertEquals(3, q[12].toInt()); assertEquals('w'.code, q[13].toInt())
        val a = DnsMessage.parse(respond(q, listOf(v4a, v4b, v6a)), 0x1234)
        assertEquals(listOf(v4a, v4b), a.addresses); assertEquals(120L, a.minTtlSeconds); assertEquals(0, a.rcode); assertFalse(a.truncated)
        assertEquals(3, DnsMessage.parse(respond(q, emptyList(), rcode = 3), 0x1234).rcode)
        assertThrows<IOException> { DnsMessage.parse(respond(q, listOf(v4a)), 0x9999) }
        assertThrows<IOException> { DnsMessage.parse(ByteArray(5), 1) }
        assertThrows<IOException> { DnsMessage.parse(q, 0x1234) } // a query is not a response
        assertThrows<IOException> { DnsMessage.parse(respond(q, listOf(v4a)).copyOf(40), 0x1234) }
        assertThrows<IllegalArgumentException> { DnsMessage.query(1, "a..b", DnsMessage.TYPE_A) }
    }

    @Test
    fun addressFamilyPolicy() {
        val all = listOf(v4a, v6a, v4b)
        assertEquals(listOf(v4a, v4b), AddressPolicy.apply(all, IpFamily.IPV4_ONLY)); assertEquals(listOf(v6a), AddressPolicy.apply(all, IpFamily.IPV6_ONLY))
        assertEquals(listOf(v6a, v4a, v4b), AddressPolicy.apply(all, IpFamily.PREFER_IPV6)); assertEquals(listOf(v4a, v4b, v6a), AddressPolicy.apply(all, IpFamily.PREFER_IPV4))
        assertEquals(listOf(v6a, v4a, v4b), AddressPolicy.apply(all, IpFamily.HAPPY_EYEBALLS)); assertEquals(all, AddressPolicy.apply(all, IpFamily.SYSTEM))
        assertEquals(500L, AddressPolicy.attemptDelayMs(2)); assertEquals(listOf(DnsMessage.TYPE_A), AddressPolicy.questionTypes(IpFamily.IPV4_ONLY))
    }

    @Test
    fun resolverCachesFailsOverAndFilters() {
        var calls = 0
        var now = 0L
        val dead = DnsExchange { throw IOException("timeout") }
        val good = DnsExchange { q -> calls++; respond(q, listOf(v4a, v6a), ttl = 30) }
        val r = Resolver(listOf(dead, good), IpFamily.HAPPY_EYEBALLS, clockMs = { now })
        assertEquals(listOf(v6a, v4a), r.resolve("Host.example")); assertEquals(2, calls)
        assertEquals(listOf(v6a, v4a), r.resolve("host.example.")); assertEquals(2, calls) // cached
        now = 31_000
        r.resolve("host.example"); assertEquals(4, calls)
        assertEquals(listOf(v4a), Resolver(listOf(good), IpFamily.IPV4_ONLY).resolve("host.example"))
        assertThrows<UnknownHostException> { Resolver(listOf(DnsExchange { q -> respond(q, emptyList(), rcode = 3) })).resolve("nx.example") }
        assertThrows<UnknownHostException> { Resolver(listOf(dead)).resolve("x.example") }
        assertThrows<UnknownHostException> { Resolver(emptyList()).resolve("x.example") }
        // literals never hit the network; a forbidden family is refused
        assertEquals(listOf(InetAddress.getByName("192.0.2.7")), Resolver(listOf(dead)).resolve("192.0.2.7")); assertEquals(listOf(v6a), Resolver(listOf(dead)).resolve("[2001:db8::1]"))
        assertThrows<UnknownHostException> { Resolver(listOf(dead), IpFamily.IPV4_ONLY).resolve("2001:db8::1") }
    }

    @Test
    fun udpAndStreamExchange() {
        val lo = InetAddress.getByName("127.0.0.1")
        DatagramSocket(0, lo).use { udp ->
            ServerSocket(udp.localPort, 1, lo).use { tcp ->
                val t = Thread {
                    val buf = ByteArray(512)
                    val p = DatagramPacket(buf, buf.size)
                    udp.receive(p)
                    val q = buf.copyOf(p.length)
                    val resp = respond(q, emptyList(), truncated = true)
                    udp.send(DatagramPacket(resp, resp.size, p.socketAddress))
                    tcp.accept().use { s ->
                        val din = DataInputStream(s.getInputStream())
                        val tq = ByteArray(din.readUnsignedShort()); din.readFully(tq)
                        val full = respond(tq, listOf(v4a))
                        s.getOutputStream().write(byteArrayOf((full.size ushr 8).toByte(), full.size.toByte()) + full); s.getOutputStream().flush()
                    }
                }
                t.isDaemon = true; t.start()
                val r = Resolver(listOf(UdpDnsExchange(InetSocketAddress(lo, udp.localPort), 3000)), IpFamily.IPV4_ONLY)
                assertEquals(listOf(v4a), r.resolve("big.example")) // truncated UDP answer retried over TCP
                t.join(3000)
            }
        }
        // the stream framing alone (as DoT uses it)
        ServerSocket(0, 1, lo).use { tcp ->
            val t = Thread {
                tcp.accept().use { s ->
                    val din = DataInputStream(s.getInputStream())
                    val tq = ByteArray(din.readUnsignedShort()); din.readFully(tq)
                    val full = respond(tq, listOf(v6a))
                    s.getOutputStream().write(byteArrayOf((full.size ushr 8).toByte(), full.size.toByte()) + full); s.getOutputStream().flush()
                }
            }
            t.isDaemon = true; t.start()
            val ex = StreamDnsExchange { Socket(lo, tcp.localPort) }
            val q = DnsMessage.query(7, "v6.example", DnsMessage.TYPE_AAAA)
            assertEquals(listOf(v6a), DnsMessage.parse(ex.exchange(q), 7).addresses)
        }
    }

    @Test
    fun dohWire() {
        var seen: Triple<String, String, Int>? = null
        val doh = DohExchange("https://dns.example/dns-query") { url, ct, body -> seen = Triple(url, ct, body.size); respond(body, listOf(v4a)) }
        assertEquals(listOf(v4a), Resolver(listOf(doh), IpFamily.IPV4_ONLY, nextId = { 0 }).resolve("doh.example"))
        assertEquals("https://dns.example/dns-query", seen!!.first); assertEquals("application/dns-message", seen!!.second)
        // RFC 8484 §4.1.1 example: www.example.com A, id 0
        assertEquals("https://dns.example/dns-query?dns=AAABAAABAAAAAAAAA3d3dwdleGFtcGxlA2NvbQAAAQAB", DohExchange.getUrl("https://dns.example/dns-query", DnsMessage.query(0, "www.example.com", DnsMessage.TYPE_A)))
        assertThrows<IllegalArgumentException> { DohExchange("http://dns.example/q") { _, _, b -> b } }
    }

    @Test
    fun clientCertificateFromPkcs12(@TempDir dir: File) {
        val p12 = File(dir, "client.p12")
        val keytool = File(System.getProperty("java.home"), "bin/keytool").path
        val proc = ProcessBuilder(keytool, "-genkeypair", "-alias", "client", "-keyalg", "RSA", "-keysize", "2048", "-validity", "30", "-dname", "CN=PowerFast Test Client",
            "-storetype", "PKCS12", "-keystore", p12.path, "-storepass", "changeit", "-keypass", "changeit").redirectErrorStream(true).start()
        proc.inputStream.readBytes()
        assertEquals(0, proc.waitFor())
        val loaded = p12.inputStream().use { ClientCertificates.loadPkcs12(it, "changeit".toCharArray()) }
        assertTrue(loaded.subject!!.contains("PowerFast Test Client")); assertEquals("client", loaded.alias); assertTrue(loaded.keyManagers.isNotEmpty())
        val now = System.currentTimeMillis()
        assertEquals(ClientCertificates.Validity.OK, ClientCertificates.validity(loaded.notAfterMillis, now)); assertEquals(ClientCertificates.Validity.EXPIRES_SOON, ClientCertificates.validity(loaded.notAfterMillis, now + 20L * 86_400_000))
        assertEquals(ClientCertificates.Validity.EXPIRED, ClientCertificates.validity(loaded.notAfterMillis, now + 40L * 86_400_000)); assertEquals(ClientCertificates.Validity.UNKNOWN, ClientCertificates.validity(null, now))
        val ctx = ClientCertificates.sslContext(loaded)
        assertEquals("TLS", ctx.protocol); assertTrue(ClientCertificates.defaultTrustManager().acceptedIssuers.isNotEmpty())
        assertThrows<ClientCertificates.BadCertificateException> { p12.inputStream().use { ClientCertificates.loadPkcs12(it, "wrong".toCharArray()) } }
        assertThrows<ClientCertificates.BadCertificateException> { "not a keystore".byteInputStream().use { ClientCertificates.loadPkcs12(it, "x".toCharArray()) } }
        assertTrue(ClientCertificates.appliesTo("API.corp.example", listOf("*.corp.example"))); assertTrue(ClientCertificates.appliesTo("vault.example", listOf("vault.example")))
        assertFalse(ClientCertificates.appliesTo("corp.example", listOf("*.corp.example"))); assertFalse(ClientCertificates.appliesTo("other.example", listOf("vault.example")))
    }

    @Test
    fun tls13Policy() {
        assertEquals(Tls13Policy.Plan.PLATFORM, Tls13Policy.plan(34, false)); assertEquals(Tls13Policy.Plan.BUNDLED_PROVIDER, Tls13Policy.plan(26, true)); assertEquals(Tls13Policy.Plan.PLATFORM_TLS12_ONLY, Tls13Policy.plan(28, false))
        assertEquals(listOf("TLSv1.2"), Tls13Policy.protocols(Tls13Policy.Plan.PLATFORM_TLS12_ONLY)); assertEquals("TLSv1.3", Tls13Policy.protocols(Tls13Policy.Plan.PLATFORM).first())
    }
}
