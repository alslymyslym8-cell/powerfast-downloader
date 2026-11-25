package com.powerfast.cloud

import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.Urls
import com.powerfast.plugins.net.Xml
import com.powerfast.plugins.net.childText
import com.powerfast.plugins.net.children
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** Random access to the bytes being uploaded (a file, in the app). */
interface ByteSource {
    val size: Long
    fun read(offset: Long, length: Int): ByteArray
}

class ArraySource(private val data: ByteArray) : ByteSource {
    override val size: Long get() = data.size.toLong()
    override fun read(offset: Long, length: Int): ByteArray = data.copyOfRange(offset.toInt(), minOf(data.size.toLong(), offset + length).toInt())
}

data class UploadProgress(val uploadUrl: String, val offset: Long, val size: Long) { val done: Boolean get() = offset >= size }

/**
 * tus 1.0.0 resumable upload client (R-0061) with the creation, expiration, checksum, termination and
 * concatenation extensions (R-0062). The server's OPTIONS answer decides which extensions are used.
 */
class TusClient(private val http: HttpFetcher, private val headers: Map<String, String> = emptyMap(), private val chunkSize: Int = 4 shl 20) {
    data class ServerInfo(val versions: List<String>, val extensions: Set<String>, val maxSize: Long?, val checksumAlgorithms: Set<String>)

    private fun base(extra: Map<String, String> = emptyMap()) = headers + ("Tus-Resumable" to VERSION) + extra

    fun options(endpoint: String): ServerInfo {
        val r = http.fetch(HttpRequest("OPTIONS", endpoint, headers))
        if (r.status != 204 && r.status != 200) throw SourceException("tus-options", "server answered HTTP ${r.status}")
        fun list(h: String) = r.header(h)?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList()
        val info = ServerInfo(list("tus-version"), list("tus-extension").toSet(), r.header("tus-max-size")?.toLongOrNull(), list("tus-checksum-algorithm").toSet())
        if (info.versions.isNotEmpty() && VERSION !in info.versions) throw SourceException("tus-version", "server does not speak tus $VERSION")
        return info
    }

    /** Creation extension: returns the upload URL. [partial]/[concatOf] use the concatenation extension. */
    fun create(endpoint: String, size: Long, metadata: Map<String, String> = emptyMap(), partial: Boolean = false, concatOf: List<String>? = null): String {
        val h = LinkedHashMap<String, String>()
        if (concatOf != null) h["Upload-Concat"] = "final;" + concatOf.joinToString(" ") else h["Upload-Length"] = size.toString()
        if (partial) h["Upload-Concat"] = "partial"
        if (metadata.isNotEmpty()) h["Upload-Metadata"] = metadata.entries.joinToString(",") { (k, v) ->
            require(k.isNotEmpty() && k.none { it == ' ' || it == ',' }) { "bad metadata key" }
            k + " " + Base64.getEncoder().encodeToString(v.toByteArray(Charsets.UTF_8))
        }
        val r = http.fetch(HttpRequest("POST", endpoint, base(h)))
        if (r.status == 413) throw SourceException("too-large", "the server does not accept a file of this size")
        if (r.status != 201) throw SourceException("tus-create", "server answered HTTP ${r.status}")
        val loc = r.header("location") ?: throw SourceException("tus-create", "no Location in the answer")
        return Urls.resolve(endpoint, loc) ?: throw SourceException("tus-create", "bad Location")
    }

    /** HEAD: where the server is. 404/410 means the upload is gone (expired) and must be created again. */
    fun offset(uploadUrl: String): Long {
        val r = http.fetch(HttpRequest("HEAD", uploadUrl, base()))
        if (r.status == 404 || r.status == 410 || r.status == 403) throw SourceException("tus-gone", "the upload no longer exists on the server")
        if (r.status != 200 && r.status != 204) throw SourceException("tus-head", "server answered HTTP ${r.status}")
        return r.header("upload-offset")?.toLongOrNull() ?: throw SourceException("tus-head", "no Upload-Offset in the answer")
    }

    /** Upload expiry (expiration extension), RFC 7231 date → epoch seconds. */
    fun expires(r: HttpResponse): Long? = r.header("upload-expires")?.let { runCatching { Instant.from(DateTimeFormatter.RFC_1123_DATE_TIME.parse(it)).epochSecond }.getOrNull() }

    /**
     * Sends from the server's offset to the end. Safe to call again after any failure: it asks the
     * server for its offset first. A 409 (offset mismatch) or 460 (checksum mismatch) re-syncs once per chunk.
     */
    fun upload(uploadUrl: String, source: ByteSource, checksumAlgorithm: String? = null, onProgress: (UploadProgress) -> Unit = {}): UploadProgress {
        var off = offset(uploadUrl)
        if (off > source.size) throw SourceException("tus-offset", "server holds more bytes than the file has")
        var resyncs = 0
        while (off < source.size) {
            val chunk = source.read(off, minOf(chunkSize.toLong(), source.size - off).toInt())
            val h = LinkedHashMap<String, String>()
            h["Upload-Offset"] = off.toString(); h["Content-Type"] = "application/offset+octet-stream"
            if (checksumAlgorithm != null) h["Upload-Checksum"] = checksumAlgorithm + " " + Base64.getEncoder().encodeToString(MessageDigest.getInstance(javaAlgorithm(checksumAlgorithm)).digest(chunk))
            val r = http.fetch(HttpRequest("PATCH", uploadUrl, base(h), chunk))
            when (r.status) {
                204 -> { off = r.header("upload-offset")?.toLongOrNull() ?: (off + chunk.size); resyncs = 0; onProgress(UploadProgress(uploadUrl, off, source.size)) }
                409, 460 -> { if (++resyncs > 3) throw SourceException("tus-conflict", "server keeps rejecting the chunk (HTTP ${r.status})"); off = offset(uploadUrl) }
                404, 410 -> throw SourceException("tus-gone", "the upload no longer exists on the server")
                else -> throw SourceException("tus-patch", "server answered HTTP ${r.status}", r.header("retry-after")?.toLongOrNull())
            }
        }
        return UploadProgress(uploadUrl, off, source.size)
    }

    /** Termination extension. */
    fun terminate(uploadUrl: String) {
        val r = http.fetch(HttpRequest("DELETE", uploadUrl, base()))
        if (r.status != 204 && r.status != 404) throw SourceException("tus-terminate", "server answered HTTP ${r.status}")
    }

    companion object {
        const val VERSION = "1.0.0"
        fun javaAlgorithm(tus: String): String = when (tus.lowercase()) { "sha1" -> "SHA-1"; "sha256" -> "SHA-256"; "md5" -> "MD5"; else -> throw SourceException("tus-checksum", "unsupported checksum '$tus'") }
    }
}

/** Google resumable upload session (R-0064): start, query the committed range, continue from there. */
class GoogleResumableUpload(private val http: HttpFetcher, private val authHeaders: () -> Map<String, String>, private val chunkSize: Int = 8 shl 20) {
    init { require(chunkSize % (256 * 1024) == 0) { "chunk size must be a multiple of 256 KiB" } }

    fun start(initUrl: String, metadataJson: String, size: Long, contentType: String): String {
        val r = http.fetch(HttpRequest("POST", initUrl, authHeaders() + mapOf("Content-Type" to "application/json; charset=UTF-8", "X-Upload-Content-Type" to contentType, "X-Upload-Content-Length" to size.toString()), metadataJson.toByteArray()))
        if (r.status != 200) throw SourceException("upload-start", "server answered HTTP ${r.status}")
        return r.header("location") ?: throw SourceException("upload-start", "no session address in the answer")
    }

    /** Bytes the server has committed; [size] when it already finished. */
    fun committed(sessionUrl: String, size: Long): Long {
        val r = http.fetch(HttpRequest("PUT", sessionUrl, mapOf("Content-Range" to "bytes */$size"), ByteArray(0)))
        return when (r.status) {
            200, 201 -> size
            308 -> r.header("range")?.substringAfter('-')?.toLongOrNull()?.plus(1) ?: 0
            404, 410 -> throw SourceException("upload-gone", "the upload session has expired")
            else -> throw SourceException("upload-status", "server answered HTTP ${r.status}")
        }
    }

    fun upload(sessionUrl: String, source: ByteSource, onProgress: (Long) -> Unit = {}): HttpResponse? {
        var off = committed(sessionUrl, source.size)
        if (off >= source.size) return null
        while (true) {
            val chunk = source.read(off, minOf(chunkSize.toLong(), source.size - off).toInt())
            val r = http.fetch(HttpRequest("PUT", sessionUrl, mapOf("Content-Range" to "bytes $off-${off + chunk.size - 1}/${source.size}"), chunk))
            when (r.status) {
                200, 201 -> { onProgress(source.size); return r }
                308 -> { off = r.header("range")?.substringAfter('-')?.toLongOrNull()?.plus(1) ?: off; onProgress(off) }
                404, 410 -> throw SourceException("upload-gone", "the upload session has expired")
                else -> throw SourceException("upload-chunk", "server answered HTTP ${r.status}", r.header("retry-after")?.toLongOrNull())
            }
        }
    }
}

/** Access keys for an S3-compatible bucket the user owns. toString never prints them. */
class S3Credentials(val accessKeyId: String, val secretAccessKey: String, val sessionToken: String? = null) {
    override fun toString(): String = "S3Credentials(set)"
}

/** AWS Signature Version 4 for header-signed requests. */
object SigV4 {
    private fun hmac(key: ByteArray, data: String): ByteArray = Mac.getInstance("HmacSHA256").run { init(SecretKeySpec(key, "HmacSHA256")); doFinal(data.toByteArray(Charsets.UTF_8)) }
    fun hex(b: ByteArray): String = b.joinToString("") { "%02x".format(it) }
    fun sha256Hex(b: ByteArray): String = hex(MessageDigest.getInstance("SHA-256").digest(b))
    private fun enc(s: String, keepSlash: Boolean): String = buildString {
        for (b in s.toByteArray(Charsets.UTF_8)) {
            val c = b.toInt().toChar()
            if (c.isLetterOrDigit() && b >= 0 || c in "-._~" || (keepSlash && c == '/')) append(c) else append("%%%02X".format(b.toInt() and 0xff))
        }
    }

    /** Returns the Authorization header value. [headers] must contain host and x-amz-date; all of them are signed. */
    fun authorization(method: String, path: String, query: Map<String, String>, headers: Map<String, String>, payloadHash: String, creds: S3Credentials, region: String, service: String): String {
        val h = headers.entries.associate { it.key.lowercase() to it.value.trim().replace(Regex("\\s+"), " ") }.toSortedMap()
        val amzDate = h["x-amz-date"] ?: throw IllegalArgumentException("x-amz-date is required")
        val date = amzDate.take(8)
        val canonicalQuery = query.entries.map { enc(it.key, false) to enc(it.value, false) }.sortedWith(compareBy({ it.first }, { it.second })).joinToString("&") { "${it.first}=${it.second}" }
        val signed = h.keys.joinToString(";")
        val canonical = listOf(method, enc(path, true), canonicalQuery, h.entries.joinToString("") { "${it.key}:${it.value}\n" }, signed, payloadHash).joinToString("\n")
        val scope = "$date/$region/$service/aws4_request"
        val toSign = "AWS4-HMAC-SHA256\n$amzDate\n$scope\n" + sha256Hex(canonical.toByteArray(Charsets.UTF_8))
        val key = hmac(hmac(hmac(hmac(("AWS4" + creds.secretAccessKey).toByteArray(Charsets.UTF_8), date), region), service), "aws4_request")
        return "AWS4-HMAC-SHA256 Credential=${creds.accessKeyId}/$scope, SignedHeaders=$signed, Signature=${hex(hmac(key, toSign))}"
    }

    fun amzDate(epochSeconds: Long): String = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(ZoneOffset.UTC).format(Instant.ofEpochSecond(epochSeconds))
}

/** S3 multipart upload that resumes by listing the parts the bucket already has (R-0063). */
class S3MultipartUpload(
    private val http: HttpFetcher,
    private val endpoint: String,
    private val region: String,
    private val creds: S3Credentials,
    private val partSize: Int = 8 shl 20,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 },
) {
    data class Part(val number: Int, val etag: String, val size: Long)

    init { require(endpoint.startsWith("https://")) { "S3 endpoint must be https" } }

    private fun send(method: String, key: String, query: Map<String, String>, body: ByteArray = ByteArray(0)): HttpResponse {
        val host = Urls.host(endpoint)!!
        val basePath = endpoint.substringAfter(host).substringBefore('?').trimEnd('/')
        val path = "$basePath/" + key.trimStart('/')
        val payload = SigV4.sha256Hex(body)
        val headers = LinkedHashMap<String, String>()
        headers["host"] = host; headers["x-amz-content-sha256"] = payload; headers["x-amz-date"] = SigV4.amzDate(now())
        creds.sessionToken?.let { headers["x-amz-security-token"] = it }
        val auth = SigV4.authorization(method, path, query, headers, payload, creds, region, "s3")
        val url = Urls.withQuery("https://$host" + path.split('/').joinToString("/") { Urls.encode(it) }, query)
        val r = http.fetch(HttpRequest(method, url, headers.filterKeys { it != "host" } + ("Authorization" to auth), if (method == "GET" || method == "HEAD") null else body))
        if (!r.isSuccess) throw SourceException(when (r.status) { 403 -> "forbidden"; 404 -> "not-found"; 503 -> "slow-down"; else -> "http-${r.status}" }, "S3 answered HTTP ${r.status}")
        return r
    }

    fun create(key: String): String = Xml.parse(send("POST", key, mapOf("uploads" to "")).body).childText("UploadId") ?: throw SourceException("bad-answer", "no UploadId")

    fun listParts(key: String, uploadId: String): List<Part> {
        val out = ArrayList<Part>()
        var marker: String? = null
        do {
            val q = LinkedHashMap<String, String>(); q["uploadId"] = uploadId; marker?.let { q["part-number-marker"] = it }
            val root = Xml.parse(send("GET", key, q).body)
            for (p in root.children("Part")) out += Part(p.childText("PartNumber")!!.toInt(), p.childText("ETag") ?: "", p.childText("Size")?.toLongOrNull() ?: 0)
            marker = if (root.childText("IsTruncated") == "true") root.childText("NextPartNumberMarker") else null
        } while (marker != null)
        return out.sortedBy { it.number }
    }

    /**
     * Uploads the parts the bucket does not have yet, then completes. A part already listed with the
     * expected size is not sent again; one with a different size is replaced.
     */
    fun upload(key: String, uploadId: String, source: ByteSource, onPart: (Int, Int) -> Unit = { _, _ -> }): String {
        val total = maxOf(1, ((source.size + partSize - 1) / partSize).toInt())
        if (total > 10_000) throw SourceException("too-many-parts", "the part size is too small for this file")
        val have = listParts(key, uploadId).associateBy { it.number }
        val done = ArrayList<Part>()
        for (n in 1..total) {
            val off = (n - 1).toLong() * partSize
            val len = minOf(partSize.toLong(), source.size - off).toInt()
            val existing = have[n]
            if (existing != null && existing.size == len.toLong() && existing.etag.isNotEmpty()) { done += existing; onPart(n, total); continue }
            val r = send("PUT", key, linkedMapOf("partNumber" to n.toString(), "uploadId" to uploadId), source.read(off, len))
            done += Part(n, r.header("etag") ?: throw SourceException("bad-answer", "no ETag for part $n"), len.toLong())
            onPart(n, total)
        }
        val body = "<CompleteMultipartUpload>" + done.joinToString("") { "<Part><PartNumber>${it.number}</PartNumber><ETag>${it.etag.replace("&", "&amp;").replace("<", "&lt;")}</ETag></Part>" } + "</CompleteMultipartUpload>"
        val root = Xml.parse(send("POST", key, mapOf("uploadId" to uploadId), body.toByteArray()).body)
        if (root.tagName.substringAfter(':') == "Error") throw SourceException("complete-failed", "S3 could not complete the upload")
        return root.childText("ETag") ?: ""
    }

    fun abort(key: String, uploadId: String) { send("DELETE", key, mapOf("uploadId" to uploadId)) }
}
