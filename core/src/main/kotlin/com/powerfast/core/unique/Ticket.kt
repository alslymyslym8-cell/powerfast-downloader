package com.powerfast.core.unique

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.util.Base64

/**
 * What one phone tells another to start a transfer or to lend its mobile data (X13, X14, X27). Small enough for a QR
 * code, a short sound or a Bluetooth message. [hosts] are the addresses of the sender; [wifi] is its own hotspot.
 */
data class Ticket(val kind: Kind, val name: String, val hosts: List<String>, val port: Int, val code: String, val size: Long = 0, val wifi: Wifi? = null) {
    enum class Kind { FILE, LANE, TEAM }
    data class Wifi(val ssid: String, val pass: String)

    fun root(host: String): String = "http://${if (':' in host) "[$host]" else host}:$port/${Sealed.door(code)}"
    fun url(host: String): String = root(host) + "/" + java.net.URLEncoder.encode(name, "UTF-8").replace("+", "%20")

    fun toBytes(): ByteArray = ByteArrayOutputStream().also { o ->
        DataOutputStream(o).run {
            writeByte(1); writeByte(kind.ordinal)
            text(this, name); text(this, code); writeShort(port); writeLong(size)
            writeByte(hosts.size.coerceAtMost(4))
            hosts.take(4).forEach { h -> val a = java.net.InetAddress.getByName(h).address; writeByte(a.size); write(a) }
            writeByte(if (wifi != null) 1 else 0)
            wifi?.let { text(this, it.ssid); text(this, it.pass) }
        }
    }.toByteArray()

    fun toText(): String = PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(toBytes())

    private fun text(o: DataOutputStream, s: String) { var b = s.toByteArray(); if (b.size > 200) b = s.take(60).toByteArray().copyOf(minOf(200, s.take(60).toByteArray().size)); o.writeByte(b.size); o.write(b) }

    companion object {
        const val PREFIX = "powerfast:"

        fun fromText(s: String): Ticket? = s.trim().takeIf { it.startsWith(PREFIX) }?.let { runCatching { fromBytes(Base64.getUrlDecoder().decode(it.removePrefix(PREFIX))) }.getOrNull() }

        fun fromBytes(b: ByteArray): Ticket = DataInputStream(ByteArrayInputStream(b)).run {
            fun text(): String { val x = ByteArray(readUnsignedByte()); readFully(x); return String(x, Charsets.UTF_8) }
            if (readByte().toInt() != 1) throw IOException("unknown ticket")
            val kind = Kind.entries.getOrNull(readUnsignedByte()) ?: throw IOException("unknown ticket")
            val name = text(); val code = text(); val port = readUnsignedShort(); val size = readLong()
            val hosts = List(readUnsignedByte().also { if (it !in 1..4) throw IOException("damaged ticket") }) { val a = ByteArray(readUnsignedByte()); if (a.size != 4 && a.size != 16) throw IOException("damaged ticket"); readFully(a); java.net.InetAddress.getByAddress(a) }
            // A ticket from a stranger must not point this phone at the internet or at itself.
            if (hosts.any { !it.isSiteLocalAddress && !it.isLinkLocalAddress }) throw IOException("not a nearby address")
            val wifi = if (readByte().toInt() == 1) Wifi(text(), text()) else null
            if (port == 0 || size < 0 || !Regex("[A-Za-z0-9]{8,64}").matches(code)) throw IOException("damaged ticket")
            Ticket(kind, name.ifBlank { "file" }, hosts.map { it.hostAddress.orEmpty().substringBefore('%') }, port, code, size, wifi)
        }

        private val random = java.security.SecureRandom()
        fun newCode(length: Int = 20): String { val a = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789"; return String(CharArray(length) { a[random.nextInt(a.length)] }) }
    }
}
