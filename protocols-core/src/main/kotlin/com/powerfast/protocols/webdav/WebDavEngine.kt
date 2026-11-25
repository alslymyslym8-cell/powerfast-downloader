package com.powerfast.protocols.webdav

import com.powerfast.protocols.AuthFailedException
import com.powerfast.protocols.CancelSignal
import com.powerfast.protocols.Credentials
import com.powerfast.protocols.InvalidTargetException
import com.powerfast.protocols.ProtocolViolationException
import com.powerfast.protocols.RangeNotSupportedException
import com.powerfast.protocols.RangedRead
import com.powerfast.protocols.RemoteEntry
import com.powerfast.protocols.RemoteInfo
import com.powerfast.protocols.RemoteListing
import com.powerfast.protocols.RemoteNotFoundException
import com.powerfast.protocols.RemoteTarget
import com.powerfast.protocols.SafeNames
import com.powerfast.protocols.TransferEngine
import com.powerfast.protocols.TransferException
import com.powerfast.protocols.credentialsOr
import com.powerfast.protocols.net.SafeXml
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.URI
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ConcurrentHashMap

/**
 * WebDAV engine (RFC 4918) on the OkHttp transport: PROPFIND for properties and listings, ranged GET
 * for the bytes. Schemes `dav://`/`webdav://` (HTTP) and `davs://`/`webdavs://` (HTTPS); `http(s)://`
 * URLs are accepted too.
 *
 * Authentication is challenge-driven: nothing is sent until the server answers 401. Digest (RFC 7616,
 * MD5 and SHA-256, qop=auth) is preferred over Basic. Basic sends the password itself, so over plain
 * HTTP it is refused unless [allowBasicOverCleartext] is set by an explicit user choice.
 */
class WebDavEngine(
    private val http: HttpPort,
    private val allowBasicOverCleartext: Boolean = false,
) : TransferEngine {
    override val schemes: Set<String> = setOf("dav", "davs", "webdav", "webdavs", "http", "https")

    /** What worked last time for an origin, so later requests authenticate at once instead of taking a 401 each. */
    private class AuthMemory(val challenge: AuthChallenge?, val basic: Boolean) { var uses = 0 }
    private val memory = ConcurrentHashMap<String, AuthMemory>()

    private fun httpScheme(target: RemoteTarget): String = when (target.scheme) {
        "dav", "webdav", "http" -> "http"
        "davs", "webdavs", "https" -> "https"
        else -> throw InvalidTargetException("not a WebDAV URL")
    }

    private fun origin(target: RemoteTarget): String {
        val scheme = httpScheme(target)
        val host = if (target.host.contains(':')) "[${target.host}]" else target.host
        val defaultPort = if (scheme == "https") 443 else 80
        return "$scheme://$host" + if (target.port == defaultPort) "" else ":${target.port}"
    }

    private fun requestUri(target: RemoteTarget): String = RemoteTarget.encodePath(target.path) + (target.rawQuery?.let { "?$it" } ?: "")

    private fun authorization(mem: AuthMemory, user: Credentials.Password, method: String, uri: String): String =
        if (mem.basic) HttpAuth.basic(user.user, user.password())
        else synchronized(mem) { HttpAuth.digest(mem.challenge!!, user.user, user.password(), method, uri, ++mem.uses) }

    /** Sends one request, answering at most one authentication challenge (two when the server says the nonce is stale). */
    private fun send(target: RemoteTarget, given: Credentials, method: String, headers: List<Pair<String, String>>, body: ByteArray?, cancel: CancelSignal): HttpResponseData {
        val credentials = target.credentialsOr(given)
        val origin = origin(target)
        val uri = requestUri(target)
        val url = origin + uri
        val password = credentials as? Credentials.Password
        var mem = if (password != null) memory[origin] else null
        var challengesAnswered = 0
        while (true) {
            val h = ArrayList(headers)
            h += "Accept-Encoding" to "identity" // byte-exact bodies: no transparent compression
            if (mem != null && password != null) h += "Authorization" to authorization(mem, password, method, uri)
            val r = http.execute(HttpRequestSpec(method, url, h, body), cancel)
            if (r.code != 401) return r
            val challenges = HttpAuth.parseChallenges(r.headers("WWW-Authenticate"))
            r.close()
            if (password == null) throw AuthFailedException("WebDAV server asks for a user name and password")
            val digest = challenges.firstOrNull { it.scheme.equals("Digest", ignoreCase = true) && HttpAuth.digestUsable(it) }
            val basic = challenges.firstOrNull { it.scheme.equals("Basic", ignoreCase = true) }
            val stale = digest?.params?.get("stale").equals("true", ignoreCase = true)
            // A 401 to remembered credentials may only mean an expired nonce: answer the new challenge once.
            // A 401 to an answer given in this call means the credentials are wrong (unless the nonce is stale).
            if (challengesAnswered >= 2 || (challengesAnswered == 1 && !stale)) {
                memory.remove(origin)
                throw AuthFailedException("WebDAV login refused")
            }
            challengesAnswered++
            mem = when {
                digest != null -> AuthMemory(digest, basic = false)
                basic != null -> {
                    if (httpScheme(target) != "https" && !allowBasicOverCleartext) {
                        throw AuthFailedException("the server only offers Basic authentication over unencrypted HTTP; the password was not sent")
                    }
                    AuthMemory(null, basic = true)
                }
                else -> throw AuthFailedException("WebDAV server offers no supported authentication method (Basic, Digest)")
            }
            memory[origin] = mem
        }
    }

    // ---- probe / open ----------------------------------------------------------------------------------------

    override fun probe(target: RemoteTarget, credentials: Credentials, cancel: CancelSignal): RemoteInfo {
        // PROPFIND tells a collection from a file; a server without WebDAV (405/501…) is still a plain HTTP file.
        val props = try { propfind(target, credentials, depth = 0, cancel).firstOrNull() } catch (e: NotWebDavException) { null }
        if (props != null && props.isCollection) return RemoteInfo(-1, props.modified, resumable = false, isDirectory = true)
        // The file's own answers decide size, validator and whether ranges work (one byte is requested, none is kept).
        return open(target, credentials, 0, 1, cancel).use { it.info }
    }

    override fun open(target: RemoteTarget, credentials: Credentials, offset: Long, length: Long?, cancel: CancelSignal): RangedRead {
        require(offset >= 0 && (length == null || length >= 0)) { "bad range" }
        val headers = ArrayList<Pair<String, String>>()
        val ranged = offset > 0 || length != null
        if (ranged) headers += "Range" to "bytes=$offset-" + (length?.let { (offset + maxOf(it, 1) - 1).toString() } ?: "")
        val r = send(target, credentials, "GET", headers, null, cancel)
        try {
            val etag = r.header("ETag")?.trim()?.takeIf { it.startsWith("\"") }
            val modified = parseHttpDate(r.header("Last-Modified"))
            val type = r.header("Content-Type")
            when (r.code) {
                206 -> {
                    val cr = parseContentRange(r.header("Content-Range")) ?: throw ProtocolViolationException("206 without a usable Content-Range")
                    if (cr.first != offset) throw ProtocolViolationException("server answered a different range than asked")
                    val info = RemoteInfo(cr.third, modified, resumable = true, serverValidator = etag, contentType = type)
                    val count = minOf(cr.second - cr.first + 1, length ?: Long.MAX_VALUE)
                    return RangedRead(info, offset, Bounded(r.body, count)) { r.close() }
                }
                200 -> {
                    val size = r.header("Content-Length")?.trim()?.toLongOrNull() ?: -1
                    val info = RemoteInfo(size, modified, resumable = false, serverValidator = etag, contentType = type)
                    if (offset > 0) throw RangeNotSupportedException("server ignored the Range header")
                    val count = minOf(if (size >= 0) size else Long.MAX_VALUE, length ?: Long.MAX_VALUE)
                    return RangedRead(info, 0, if (size >= 0 || length != null) Bounded(r.body, count, exact = size >= 0) else r.body) { r.close() }
                }
                416 -> {
                    val total = r.header("Content-Range")?.substringAfter('/', "")?.trim()?.toLongOrNull() ?: -1
                    r.close()
                    return RangedRead(RemoteInfo(total, modified, resumable = total >= 0, serverValidator = etag), offset, ByteArrayInputStream(ByteArray(0))) {}
                }
                404, 410 -> throw RemoteNotFoundException("HTTP ${r.code}")
                403 -> throw RemoteNotFoundException("HTTP 403: not allowed")
                else -> throw TransferException("HTTP ${r.code}")
            }
        } catch (e: IOException) {
            r.close()
            throw e
        }
    }

    private class Bounded(private val inner: InputStream, private val limit: Long, private val exact: Boolean = true) : InputStream() {
        private var read = 0L
        override fun read(): Int {
            val one = ByteArray(1)
            return if (read(one, 0, 1) < 0) -1 else one[0].toInt() and 0xFF
        }
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (len == 0) return 0
            if (read >= limit) return -1
            val n = inner.read(b, off, minOf(len.toLong(), limit - read).toInt())
            if (n < 0) {
                if (exact) throw TransferException("HTTP body ended ${limit - read} bytes early")
                return -1
            }
            read += n
            return n
        }
        override fun close() { try { inner.close() } catch (_: IOException) { } }
    }

    // ---- PROPFIND --------------------------------------------------------------------------------------------

    private class NotWebDavException(code: Int) : TransferException("the server does not answer PROPFIND (HTTP $code)")

    internal class DavResource(val path: String, val isCollection: Boolean, val size: Long, val modified: Long?)

    private fun propfind(target: RemoteTarget, credentials: Credentials, depth: Int, cancel: CancelSignal): List<DavResource> {
        val r = send(target, credentials, "PROPFIND", listOf("Depth" to depth.toString()), PROPFIND_BODY, cancel)
        r.use {
            when (r.code) {
                207 -> Unit
                404, 410 -> throw RemoteNotFoundException("HTTP ${r.code}")
                403 -> throw RemoteNotFoundException("HTTP 403: not allowed")
                400, 405, 501 -> throw NotWebDavException(r.code)
                else -> throw TransferException("HTTP ${r.code}")
            }
            val bytes = ByteArrayOutputStream()
            val buf = ByteArray(8192)
            while (true) {
                val n = r.body.read(buf)
                if (n < 0) break
                bytes.write(buf, 0, n)
                if (bytes.size() > SafeXml.MAX_BYTES) throw ProtocolViolationException("PROPFIND answer too large")
            }
            return parseMultistatus(bytes.toByteArray())
        }
    }

    override fun list(target: RemoteTarget, credentials: Credentials, cancel: CancelSignal): RemoteListing {
        val base = target.path.trimEnd('/')
        var rejected = 0
        val entries = ArrayList<RemoteEntry>()
        for (res in propfind(target, credentials, depth = 1, cancel)) {
            val p = res.path.trimEnd('/')
            if (p == base) continue // the collection itself
            // Only direct children of the requested collection are accepted: an href that points anywhere else is dropped.
            val parent = p.substringBeforeLast('/', "")
            val name = p.substringAfterLast('/')
            if (parent != base || !SafeNames.isSafe(name)) { rejected++; continue }
            entries += RemoteEntry(name, res.isCollection, if (res.isCollection) -1 else res.size, res.modified)
        }
        return RemoteListing(entries, rejected)
    }

    companion object {
        private const val DAV = "DAV:"
        private val PROPFIND_BODY = ("<?xml version=\"1.0\" encoding=\"utf-8\"?><D:propfind xmlns:D=\"DAV:\"><D:prop>" +
            "<D:resourcetype/><D:getcontentlength/><D:getlastmodified/><D:getetag/></D:prop></D:propfind>").toByteArray(Charsets.UTF_8)

        internal fun parseMultistatus(xml: ByteArray): List<DavResource> {
            val root = SafeXml.parse(xml).documentElement
            if (root.localName != "multistatus" || root.namespaceURI != DAV) throw ProtocolViolationException("not a DAV multistatus document")
            val out = ArrayList<DavResource>()
            for (response in SafeXml.children(root, DAV, "response")) {
                val href = SafeXml.text(response, DAV, "href") ?: continue
                val path = hrefPath(href) ?: continue
                var collection = false
                var size = -1L
                var modified: Long? = null
                for (propstat in SafeXml.children(response, DAV, "propstat")) {
                    val status = SafeXml.text(propstat, DAV, "status").orEmpty()
                    if (status.isNotEmpty() && status.split(' ').getOrNull(1) != "200") continue
                    val prop = SafeXml.child(propstat, DAV, "prop") ?: continue
                    SafeXml.child(prop, DAV, "resourcetype")?.let { if (SafeXml.child(it, DAV, "collection") != null) collection = true }
                    SafeXml.text(prop, DAV, "getcontentlength")?.toLongOrNull()?.let { if (it >= 0) size = it }
                    parseHttpDate(SafeXml.text(prop, DAV, "getlastmodified"))?.let { modified = it }
                }
                out += DavResource(path, collection, size, modified)
            }
            return out
        }

        /** Decoded path of an href (absolute URL or absolute path); null if it is neither. */
        internal fun hrefPath(href: String): String? {
            val raw = try {
                if (href.contains("://")) URI(href.trim()).rawPath else href.trim().substringBefore('?').substringBefore('#')
            } catch (_: Exception) {
                return null
            }
            if (raw.isNullOrEmpty() || !raw.startsWith("/")) return null
            return RemoteTarget.percentDecode(raw)
        }

        internal fun parseHttpDate(v: String?): Long? = try {
            v?.trim()?.takeIf { it.isNotEmpty() }?.let { ZonedDateTime.parse(it, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli() }
        } catch (_: java.time.format.DateTimeParseException) {
            null
        }

        /** `bytes start-end/total` → (start, end, total); null when malformed or the total is unknown. */
        internal fun parseContentRange(v: String?): Triple<Long, Long, Long>? {
            val m = Regex("^bytes\\s+(\\d+)-(\\d+)/(\\d+)$").find(v?.trim().orEmpty()) ?: return null
            val (s, e, t) = m.destructured
            val start = s.toLongOrNull() ?: return null
            val end = e.toLongOrNull() ?: return null
            val total = t.toLongOrNull() ?: return null
            if (end < start || end >= total) return null
            return Triple(start, end, total)
        }
    }
}
