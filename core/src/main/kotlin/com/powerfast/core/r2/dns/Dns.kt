package com.powerfast.core.r2.dns

import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.IOException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.util.Base64
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/** DNS wire format (RFC 1035) for A / AAAA questions: enough for A-0255 custom servers, A-0256 DoH and A-0257 DoT. */
object DnsMessage {
    const val TYPE_A = 1
    const val TYPE_CNAME = 5
    const val TYPE_AAAA = 28

    class Answer(val rcode: Int, val addresses: List<InetAddress>, val minTtlSeconds: Long, val truncated: Boolean)

    fun query(id: Int, host: String, type: Int): ByteArray {
        val out = ByteArrayOutputStream(64)
        fun u16(v: Int) {
            out.write((v ushr 8) and 0xff)
            out.write(v and 0xff)
        }
        u16(id and 0xffff)
        u16(0x0100) // recursion desired
        u16(1); u16(0); u16(0); u16(0)
        val name = java.net.IDN.toASCII(host.trimEnd('.'))
        require(name.isNotEmpty() && name.length <= 253) { "bad host name" }
        for (label in name.split('.')) {
            val b = label.toByteArray(Charsets.US_ASCII)
            require(b.isNotEmpty() && b.size <= 63) { "bad host label" }
            out.write(b.size)
            out.write(b)
        }
        out.write(0)
        u16(type)
        u16(1) // IN
        return out.toByteArray()
    }

    /** @throws IOException for a malformed message or one that does not answer query [id]. */
    fun parse(msg: ByteArray, id: Int): Answer {
        if (msg.size < 12) throw IOException("short DNS message")
        fun u16(p: Int) = ((msg[p].toInt() and 0xff) shl 8) or (msg[p + 1].toInt() and 0xff)
        if (u16(0) != (id and 0xffff)) throw IOException("DNS id mismatch")
        val flags = u16(2)
        if (flags and 0x8000 == 0) throw IOException("not a DNS response")
        val rcode = flags and 0x0f
        val qd = u16(4)
        val an = u16(6)
        var p = 12
        fun skipName() {
            var hops = 0
            while (true) {
                if (p >= msg.size) throw IOException("truncated DNS name")
                val len = msg[p].toInt() and 0xff
                if (len == 0) {
                    p += 1
                    return
                }
                if (len and 0xc0 == 0xc0) {
                    p += 2
                    return
                }
                p += 1 + len
                if (++hops > 128) throw IOException("bad DNS name")
            }
        }
        repeat(qd) {
            skipName()
            p += 4
        }
        val addrs = ArrayList<InetAddress>()
        var ttl = Long.MAX_VALUE
        repeat(an) {
            skipName()
            if (p + 10 > msg.size) throw IOException("truncated DNS record")
            val type = u16(p)
            val t = ((u16(p + 4).toLong() shl 16) or u16(p + 6).toLong()) and 0x7fffffffL
            val len = u16(p + 8)
            p += 10
            if (p + len > msg.size) throw IOException("truncated DNS data")
            if ((type == TYPE_A && len == 4) || (type == TYPE_AAAA && len == 16)) {
                addrs += InetAddress.getByAddress(msg.copyOfRange(p, p + len))
                ttl = minOf(ttl, t)
            }
            p += len
        }
        return Answer(rcode, addrs, if (ttl == Long.MAX_VALUE) 0 else ttl, flags and 0x0200 != 0)
    }
}

/** One way to send a DNS query and get the raw answer. */
fun interface DnsExchange {
    @Throws(IOException::class)
    fun exchange(query: ByteArray): ByteArray
}

/** A-0255 custom DNS servers over UDP, with TCP when the answer is truncated. */
class UdpDnsExchange(private val server: InetSocketAddress, private val timeoutMs: Int = 4_000) : DnsExchange {
    override fun exchange(query: ByteArray): ByteArray {
        DatagramSocket().use { s ->
            s.soTimeout = timeoutMs
            s.send(DatagramPacket(query, query.size, server))
            val buf = ByteArray(4096)
            val p = DatagramPacket(buf, buf.size)
            s.receive(p)
            if (p.address != server.address || p.port != server.port) throw IOException("DNS answer from an unexpected address")
            val msg = buf.copyOf(p.length)
            val truncated = msg.size > 3 && (msg[2].toInt() and 0x02) != 0
            return if (truncated) StreamDnsExchange({ Socket().apply { connect(server, timeoutMs); soTimeout = timeoutMs } }).exchange(query) else msg
        }
    }
}

/** DNS over a stream (TCP, or TLS for DoT): two length bytes, then the message (RFC 1035 §4.2.2, RFC 7858). */
class StreamDnsExchange(private val connect: () -> Socket) : DnsExchange {
    override fun exchange(query: ByteArray): ByteArray {
        connect().use { s ->
            val out = s.getOutputStream()
            out.write(byteArrayOf((query.size ushr 8).toByte(), query.size.toByte()))
            out.write(query)
            out.flush()
            val din = DataInputStream(s.getInputStream())
            val len = din.readUnsignedShort()
            val msg = ByteArray(len)
            din.readFully(msg)
            return msg
        }
    }
}

/** A-0257 DNS-over-TLS (RFC 7858): port 853, certificate checked against [tlsHostName] (never skipped). */
object DotExchange {
    fun create(serverAddress: InetAddress, tlsHostName: String, port: Int = 853, timeoutMs: Int = 5_000, factory: SSLSocketFactory = SSLSocketFactory.getDefault() as SSLSocketFactory): DnsExchange =
        StreamDnsExchange {
            val raw = Socket()
            raw.connect(InetSocketAddress(serverAddress, port), timeoutMs)
            raw.soTimeout = timeoutMs
            val ssl = factory.createSocket(raw, tlsHostName, port, true) as SSLSocket
            val params = ssl.sslParameters
            params.endpointIdentificationAlgorithm = "HTTPS"
            ssl.sslParameters = params
            ssl.startHandshake()
            ssl
        }
}

/**
 * A-0256 DNS-over-HTTPS (RFC 8484) wire helpers. The HTTP call itself is made by the transport (so the proxy
 * and TLS rules apply); [post] gets the URL, the content type and the body and returns the response body.
 */
class DohExchange(private val url: String, private val post: (url: String, contentType: String, body: ByteArray) -> ByteArray) : DnsExchange {
    init {
        require(url.startsWith("https://")) { "DoH needs an https URL" }
    }

    override fun exchange(query: ByteArray): ByteArray = post(url, CONTENT_TYPE, query)

    companion object {
        const val CONTENT_TYPE = "application/dns-message"

        /** GET form: `?dns=` base64url without padding; the id should be 0 for cache friendliness. */
        fun getUrl(url: String, query: ByteArray): String =
            url + (if (url.contains('?')) "&" else "?") + "dns=" + Base64.getUrlEncoder().withoutPadding().encodeToString(query)
    }
}

/** A-0259 / A-0260 address family policy. */
enum class IpFamily { SYSTEM, IPV4_ONLY, IPV6_ONLY, PREFER_IPV4, PREFER_IPV6, HAPPY_EYEBALLS }

object AddressPolicy {
    /**
     * Orders (and filters) resolved addresses. HAPPY_EYEBALLS interleaves families starting with IPv6
     * (RFC 8305 §4) so a connector that tries them in turn with a short stagger races both stacks.
     */
    fun apply(addresses: List<InetAddress>, family: IpFamily): List<InetAddress> {
        val v4 = addresses.filterIsInstance<Inet4Address>()
        val v6 = addresses.filterIsInstance<Inet6Address>()
        return when (family) {
            IpFamily.SYSTEM -> addresses
            IpFamily.IPV4_ONLY -> v4
            IpFamily.IPV6_ONLY -> v6
            IpFamily.PREFER_IPV4 -> v4 + v6
            IpFamily.PREFER_IPV6 -> v6 + v4
            IpFamily.HAPPY_EYEBALLS -> {
                val out = ArrayList<InetAddress>(addresses.size)
                val n = maxOf(v4.size, v6.size)
                for (i in 0 until n) {
                    if (i < v6.size) out += v6[i]
                    if (i < v4.size) out += v4[i]
                }
                out
            }
        }
    }

    /** RFC 8305 §5: delay before attempt [index] starts (250 ms stagger). */
    fun attemptDelayMs(index: Int, staggerMs: Long = 250): Long = index.coerceAtLeast(0) * staggerMs

    fun questionTypes(family: IpFamily): List<Int> = when (family) {
        IpFamily.IPV4_ONLY -> listOf(DnsMessage.TYPE_A)
        IpFamily.IPV6_ONLY -> listOf(DnsMessage.TYPE_AAAA)
        else -> listOf(DnsMessage.TYPE_AAAA, DnsMessage.TYPE_A)
    }
}

/**
 * Resolver over any [DnsExchange] list (A-0255: several servers tried in order) with a small TTL cache.
 * A-0258: [resolve] is blocking; callers run it on their own executor ("asynchronous DNS" = not on the
 * transfer thread), which the engine already does for probes.
 */
class Resolver(
    private val servers: List<DnsExchange>,
    private val family: IpFamily = IpFamily.SYSTEM,
    private val clockMs: () -> Long = System::currentTimeMillis,
    private val maxTtlSeconds: Long = 300,
    private val nextId: () -> Int = { java.util.concurrent.ThreadLocalRandom.current().nextInt(0x10000) },
) {
    private class Entry(val addresses: List<InetAddress>, val expiresAt: Long)

    private val cache = java.util.concurrent.ConcurrentHashMap<String, Entry>()

    @Throws(IOException::class)
    fun resolve(host: String): List<InetAddress> {
        literal(host)?.let { return AddressPolicy.apply(listOf(it), family).ifEmpty { throw java.net.UnknownHostException("$host: address family not allowed") } }
        val key = host.lowercase().trimEnd('.')
        cache[key]?.let { if (it.expiresAt > clockMs()) return it.addresses }
        if (servers.isEmpty()) throw java.net.UnknownHostException("no DNS server configured")
        var last: IOException? = null
        for (server in servers) {
            try {
                val all = ArrayList<InetAddress>()
                var ttl = maxTtlSeconds
                var nx = false
                for (type in AddressPolicy.questionTypes(family)) {
                    val id = nextId()
                    val a = DnsMessage.parse(server.exchange(DnsMessage.query(id, key, type)), id)
                    if (a.rcode == 3) nx = true
                    if (a.rcode != 0 && a.rcode != 3) throw IOException("DNS error code ${a.rcode}")
                    all += a.addresses
                    if (a.addresses.isNotEmpty()) ttl = minOf(ttl, a.minTtlSeconds)
                }
                val ordered = AddressPolicy.apply(all.distinct(), family)
                if (ordered.isEmpty()) {
                    if (nx) throw java.net.UnknownHostException(host)
                    throw java.net.UnknownHostException("$host: no address")
                }
                cache[key] = Entry(ordered, clockMs() + ttl.coerceIn(1, maxTtlSeconds) * 1000)
                return ordered
            } catch (e: java.net.UnknownHostException) {
                throw e
            } catch (e: IOException) {
                last = e
            }
        }
        throw java.net.UnknownHostException("$host: ${last?.message ?: "DNS failed"}")
    }

    private fun literal(host: String): InetAddress? {
        val h = host.trim('[', ']')
        val v4 = h.split('.')
        if (v4.size == 4 && v4.all { p -> p.isNotEmpty() && p.length <= 3 && p.all { it.isDigit() } && p.toInt() <= 255 }) {
            return InetAddress.getByAddress(ByteArray(4) { v4[it].toInt().toByte() })
        }
        if (h.contains(':') && h.all { it.isLetterOrDigit() || it == ':' || it == '.' || it == '%' }) {
            return runCatching { InetAddress.getByName(h) }.getOrNull()
        }
        return null
    }
}
