package com.powerfast.discovery.url

import com.powerfast.discovery.http.FileNames
import com.powerfast.discovery.registry.ProtocolEntry
import com.powerfast.discovery.registry.Registries
import com.powerfast.discovery.util.Redactor
import java.net.URI
import java.net.URLDecoder
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Base64

/** URL kinds of Directive §2.3. A URL can have several (for example SIGNED + EXPIRING + CDN + MANIFEST). */
enum class UrlKind {
    DIRECT, REDIRECTED, CROSS_HOST_REDIRECT, SIGNED, EXPIRING, TEMPORARY, CDN, CLOUD_STORAGE, MANIFEST,
    MAGNET, ED2K, DATA, BLOB, IPFS, IPNS, REAL_TIME_STREAM, PROTOCOL_SPECIFIC, LOCAL,
    AUTHENTICATION_DEPENDENT, SESSION_DEPENDENT, UNKNOWN_SCHEME, INVALID,
}

/** What a signed URL tells about itself. Parameter values are never stored, only names. */
data class SignedUrlInfo(
    val provider: String,
    val parameterNames: List<String>,
    val expiresAt: Instant?,
    val expired: Boolean?,
    val notes: List<String>,
)

data class MagnetLink(
    /** BitTorrent v1 info-hash, lower-case hex (base32 input is converted). */
    val btih: List<String>,
    /** BitTorrent v2 multihash (`1220` + SHA-256), lower-case hex. */
    val btmh: List<String>,
    /** Other exact topics (urn:sha1, urn:ed2k, urn:tree:tiger, ...), as given. */
    val otherTopics: List<String>,
    val displayName: String?,
    val trackers: List<String>,
    val webSeeds: List<String>,
    val exactLength: Long?,
    val exactSource: List<String>,
    val acceptableSource: List<String>,
    val keywords: List<String>,
    val selectOnly: String?,
    val peers: List<String>,
    val issues: List<String>,
) {
    val isHybrid: Boolean get() = btih.isNotEmpty() && btmh.isNotEmpty()
    val isValid: Boolean get() = btih.isNotEmpty() || btmh.isNotEmpty() || otherTopics.isNotEmpty()
}

data class Ed2kLink(val type: String, val fileName: String?, val size: Long?, val md4: String?, val aich: String?, val server: String?, val issues: List<String>)

data class DataUriInfo(val mediaType: String, val base64: Boolean, val payloadChars: Int, val decodedBytes: Int?)

data class IpfsRef(val namespace: String, val id: String, val path: String, val gateway: String?, val cidVersion: Int?)

data class UrlClassification(
    /** The URL with credentials, tokens and signatures redacted; safe to log. */
    val redactedUrl: String,
    val scheme: String?,
    val protocol: ProtocolEntry?,
    val host: String?,
    val kinds: Set<UrlKind>,
    val extension: String?,
    val fileName: String?,
    val cdn: String?,
    val signed: SignedUrlInfo?,
    val magnet: MagnetLink?,
    val ed2k: Ed2kLink?,
    val data: DataUriInfo?,
    val ipfs: IpfsRef?,
    val manifestHint: String?,
    val redirectCount: Int,
    val notes: List<String>,
)

/**
 * Universal URL resolver, classification part (Directive §2.3). It reads only what the URL and the
 * redirect chain say. It never rewrites, re-signs, extends or strips a signature, and never removes
 * authentication: a signed or session URL is reported as such so the caller can ask the user's
 * authorized session for a fresh one.
 */
class UrlResolver(private val registries: Registries = Registries.default(), private val now: () -> Instant = { Instant.now() }) {

    fun classify(url: String, redirectChain: List<String> = emptyList()): UrlClassification {
        val finalUrl = redirectChain.lastOrNull() ?: url
        val kinds = LinkedHashSet<UrlKind>()
        val notes = ArrayList<String>()
        val raw = finalUrl.trim()
        val scheme = raw.substringBefore(':', "").lowercase().takeIf { it.isNotEmpty() && it.all { c -> c.isLetterOrDigit() || c in "+-." } && it[0].isLetter() }
        val protocol = scheme?.let { registries.protocolForScheme(it) }
        if (scheme == null) { kinds += UrlKind.INVALID; notes += "no URI scheme" }
        else if (protocol == null) { kinds += UrlKind.UNKNOWN_SCHEME; notes += "scheme '$scheme' is not in the protocol registry" }

        val chain = (listOf(url) + redirectChain).map { it.trim() }.zipWithNext().filter { it.first != it.second }
        if (chain.isNotEmpty()) {
            kinds += UrlKind.REDIRECTED
            val hosts = (listOf(url) + redirectChain).mapNotNull { hostOf(it) }.distinct()
            if (hosts.size > 1) kinds += UrlKind.CROSS_HOST_REDIRECT
            val schemes = (listOf(url) + redirectChain).map { it.substringBefore(':').lowercase() }
            if (schemes.zipWithNext().any { it.first == "https" && it.second == "http" }) notes += "redirect downgrades https to http"
        }

        var host: String? = null
        var ext: String? = null
        var fileName: String? = null
        var cdn: String? = null
        var signed: SignedUrlInfo? = null
        var magnet: MagnetLink? = null
        var ed2k: Ed2kLink? = null
        var data: DataUriInfo? = null
        var ipfs: IpfsRef? = null
        var manifestHint: String? = null

        when (scheme) {
            "magnet" -> { kinds += UrlKind.MAGNET; magnet = parseMagnet(raw) }
            "ed2k" -> { kinds += UrlKind.ED2K; ed2k = parseEd2k(raw) }
            "data" -> { kinds += UrlKind.DATA; data = parseDataUri(raw) }
            "blob" -> {
                kinds += UrlKind.BLOB; kinds += UrlKind.SESSION_DEPENDENT
                notes += "blob: URLs exist only inside the page that created them (origin ${raw.removePrefix("blob:").substringBeforeLast('/')}); resolve them through browser instrumentation"
            }
            "ipfs", "ipns" -> {
                kinds += if (scheme == "ipfs") UrlKind.IPFS else UrlKind.IPNS
                val rest = raw.substringAfter("://", raw.substringAfter(':'))
                val id = rest.substringBefore('/').substringBefore('?')
                ipfs = IpfsRef(scheme, id, rest.removePrefix(id), null, cidVersion(id))
            }
            "file", "content" -> kinds += UrlKind.LOCAL
            null -> {}
            else -> {
                val uri = try { URI(raw) } catch (_: Exception) { null }
                if (uri == null && scheme in setOf("http", "https")) { kinds += UrlKind.INVALID; notes += "not a valid URI" }
                host = uri?.host?.lowercase() ?: hostOf(raw)
                val path = uri?.rawPath ?: raw.substringAfter("://").substringAfter('/', "").let { "/$it" }
                fileName = FileNames.lastSegment(path ?: "")
                ext = FileNames.extension(fileName)
                if (uri?.rawUserInfo != null) { kinds += UrlKind.AUTHENTICATION_DEPENDENT; notes += "credentials embedded in the URL (redacted)" }
                val params = queryParams(uri?.rawQuery ?: raw.substringAfter('?', "").substringBefore('#'))
                signed = detectSigned(host, params)
                if (signed != null) {
                    kinds += UrlKind.SIGNED
                    if (signed.expiresAt != null) kinds += UrlKind.EXPIRING
                    kinds += UrlKind.TEMPORARY
                }
                if (params.keys.any { it.lowercase() in SESSION_PARAMS } || path?.lowercase()?.contains(";jsessionid=") == true) {
                    kinds += UrlKind.SESSION_DEPENDENT
                }
                if (params.keys.any { it.lowercase() in AUTH_PARAMS }) kinds += UrlKind.AUTHENTICATION_DEPENDENT
                cdn = host?.let { cdnOf(it) }
                if (cdn != null) kinds += if (cdn.endsWith("(storage)")) UrlKind.CLOUD_STORAGE else UrlKind.CDN
                manifestHint = manifestHintOf(path ?: "", params)
                if (manifestHint != null) kinds += UrlKind.MANIFEST
                if (host != null) {
                    val gw = ipfsGateway(host, path ?: "")
                    if (gw != null) { ipfs = gw; kinds += if (gw.namespace == "ipfs") UrlKind.IPFS else UrlKind.IPNS }
                }
                if (protocol?.isRealTime == true) kinds += UrlKind.REAL_TIME_STREAM
                else if (protocol != null && protocol.category != "web") kinds += UrlKind.PROTOCOL_SPECIFIC
            }
        }
        if (protocol?.isRealTime == true) kinds += UrlKind.REAL_TIME_STREAM
        if (kinds.none { it in NON_DIRECT } && scheme in setOf("http", "https", "ftp", "ftps", "sftp", "smb", "dav", "davs")) kinds += UrlKind.DIRECT
        return UrlClassification(Redactor.url(raw), scheme, protocol, host, kinds, ext, fileName, cdn, signed, magnet, ed2k, data, ipfs,
            manifestHint, chain.size, notes)
    }

    // ------------------------------------------------------------------ signed URLs
    private fun detectSigned(host: String?, p: Map<String, String>): SignedUrlInfo? {
        val lower = p.mapKeys { it.key.lowercase() }
        fun has(vararg n: String) = n.all { it in lower }
        val names = p.keys.filter { Redactor.isSensitiveParam(it) || it.lowercase() in EXPIRY_PARAMS }
        val notes = ArrayList<String>()
        val (provider, expires) = when {
            has("x-amz-signature") -> {
                val d = lower["x-amz-date"]?.let { parseAmzDate(it) }
                val e = lower["x-amz-expires"]?.toLongOrNull()
                "AWS Signature V4 (S3 presigned)" to if (d != null && e != null) d.plusSeconds(e) else null
            }
            has("awsaccesskeyid", "signature") -> "AWS Signature V2" to epoch(lower["expires"])
            has("signature", "key-pair-id") -> {
                val exp = epoch(lower["expires"]) ?: lower["policy"]?.let { cloudFrontPolicyExpiry(it, notes) }
                "Amazon CloudFront signed URL" to exp
            }
            has("x-goog-signature") -> {
                val d = lower["x-goog-date"]?.let { parseAmzDate(it) }
                val e = lower["x-goog-expires"]?.toLongOrNull()
                "Google Cloud Storage V4 signed URL" to if (d != null && e != null) d.plusSeconds(e) else null
            }
            has("googleaccessid", "signature") -> "Google Cloud Storage V2 signed URL" to epoch(lower["expires"])
            has("sig") && (has("se") || has("sv")) -> "Azure Shared Access Signature" to lower["se"]?.let { parseIso(it) }
            has("hdnts") || has("__token__") || has("hdnea") -> {
                val t = lower["hdnts"] ?: lower["__token__"] ?: lower["hdnea"] ?: ""
                val exp = Regex("(?:^|~)exp=(\\d{9,11})").find(t)?.groupValues?.get(1)
                "Akamai token authorization" to epoch(exp)
            }
            host != null && host.endsWith("googlevideo.com") && (has("signature") || has("sig") || has("lsig")) ->
                "Google Video signed URL" to epoch(lower["expire"])
            has("md5") && has("expires") -> "nginx secure_link" to epoch(lower["expires"])
            has("wmsauthsign") -> "Wowza secure token" to null
            has("token") || has("signature") || has("sig") || has("hmac") || has("auth") || has("access_token") ->
                "generic token/signature parameter" to (epoch(lower["expires"]) ?: epoch(lower["expire"]) ?: epoch(lower["exp"]) ?: epoch(lower["e"]))
            else -> return null
        }
        val expired = expires?.let { !now().isBefore(it) }
        if (expired == true) notes += "the URL's own expiry time has passed; a fresh URL from the authorized source is needed (never re-signed here)"
        return SignedUrlInfo(provider, names, expires, expired, notes)
    }

    private fun epoch(v: String?): Instant? {
        val n = v?.trim()?.toLongOrNull() ?: return null
        return when {
            n in 1_000_000_000L..9_999_999_999L -> Instant.ofEpochSecond(n)
            n in 1_000_000_000_000L..9_999_999_999_999L -> Instant.ofEpochMilli(n)
            else -> null
        }
    }

    private fun parseAmzDate(v: String): Instant? = try {
        LocalDateTime.parse(v, DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'")).toInstant(ZoneOffset.UTC)
    } catch (_: DateTimeParseException) { null }

    private fun parseIso(v: String): Instant? = try {
        OffsetDateTime.parse(v).toInstant()
    } catch (_: DateTimeParseException) {
        try { LocalDateTime.parse(v.removeSuffix("Z")).toInstant(ZoneOffset.UTC) } catch (_: DateTimeParseException) {
            try { java.time.LocalDate.parse(v).atStartOfDay().toInstant(ZoneOffset.UTC) } catch (_: DateTimeParseException) { null }
        }
    }

    /** CloudFront custom policy: URL-safe base64 ('-'->'+', '_'->'=', '~'->'/') JSON with DateLessThan. */
    private fun cloudFrontPolicyExpiry(policy: String, notes: MutableList<String>): Instant? = try {
        val b64 = policy.replace('-', '+').replace('_', '=').replace('~', '/')
        val json = String(Base64.getDecoder().decode(b64), Charsets.UTF_8)
        val m = Regex("\"DateLessThan\"\\s*:\\s*\\{\\s*\"AWS:EpochTime\"\\s*:\\s*(\\d+)").find(json)
        m?.groupValues?.get(1)?.toLongOrNull()?.let { Instant.ofEpochSecond(it) }
    } catch (_: IllegalArgumentException) {
        notes += "CloudFront policy is not valid base64"; null
    }

    // ------------------------------------------------------------------ magnet / ed2k / data
    fun parseMagnet(uri: String): MagnetLink {
        val issues = ArrayList<String>()
        val q = uri.substringAfter('?', "")
        if (!uri.startsWith("magnet:?", ignoreCase = true)) issues += "magnet URI must start with 'magnet:?'"
        val btih = ArrayList<String>(); val btmh = ArrayList<String>(); val other = ArrayList<String>()
        val tr = ArrayList<String>(); val ws = ArrayList<String>(); val xs = ArrayList<String>(); val asx = ArrayList<String>()
        val kw = ArrayList<String>(); val pe = ArrayList<String>()
        var dn: String? = null; var xl: Long? = null; var so: String? = null
        for (pair in q.split('&')) {
            if (pair.isEmpty()) continue
            val key = pair.substringBefore('=').lowercase()
            val value = decode(pair.substringAfter('=', ""))
            // Keys may be numbered: xt.1, tr.2 (magnet-uri draft).
            val base = key.substringBefore('.').let { if (key.startsWith("x.")) key else it }
            when (base) {
                "xt" -> {
                    val v = value.trim()
                    when {
                        v.startsWith("urn:btih:", true) -> {
                            val h = v.substring(9)
                            val hex = when {
                                h.length == 40 && h.all { it.isHex() } -> h.lowercase()
                                h.length == 32 -> base32ToHex(h)
                                else -> null
                            }
                            if (hex == null) issues += "invalid btih info-hash (needs 40 hex or 32 base32 characters)" else if (hex !in btih) btih += hex
                        }
                        v.startsWith("urn:btmh:", true) -> {
                            val h = v.substring(9).lowercase()
                            if (h.length == 68 && h.startsWith("1220") && h.all { it.isHex() }) { if (h !in btmh) btmh += h }
                            else issues += "invalid btmh multihash (needs 1220 + 64 hex characters, BEP 52)"
                        }
                        v.startsWith("urn:", true) -> other += v
                        else -> issues += "xt is not a URN"
                    }
                }
                "dn" -> if (dn == null) dn = value
                "tr" -> tr += value
                "ws" -> ws += value
                "xs" -> xs += value
                "as" -> asx += value
                "kt" -> kw += value.split('+', ' ').filter { it.isNotBlank() }
                "xl" -> xl = value.toLongOrNull()?.takeIf { it >= 0 } ?: run { issues += "xl is not a non-negative integer"; null }
                "so" -> so = value.takeIf { Regex("^\\d+(-\\d+)?(,\\d+(-\\d+)?)*$").matches(it) } ?: run { issues += "so is not a list of indices/ranges (BEP 53)"; null }
                "x.pe" -> pe += value
                else -> if (!key.startsWith("x.")) issues += "unknown magnet parameter '$key'"
            }
        }
        if (btih.isEmpty() && btmh.isEmpty() && other.isEmpty()) issues += "no exact topic (xt) present"
        return MagnetLink(btih, btmh, other, dn, tr, ws, xl, xs, asx, kw, so, pe, issues)
    }

    fun parseEd2k(uri: String): Ed2kLink {
        val issues = ArrayList<String>()
        val body = uri.substringAfter("ed2k://", "").trimEnd('/')
        val parts = body.split('|')
        // ed2k://|file|name|size|md4|[h=aich|]/
        if (parts.size < 2 || parts[0].isNotEmpty()) {
            issues += "ed2k link must look like ed2k://|type|...|/"
            return Ed2kLink("invalid", null, null, null, null, null, issues)
        }
        return when (parts[1].lowercase()) {
            "file" -> {
                val name = parts.getOrNull(2)?.let { decode(it) }
                val size = parts.getOrNull(3)?.toLongOrNull()
                val md4 = parts.getOrNull(4)?.lowercase()
                if (name.isNullOrEmpty()) issues += "missing file name"
                if (size == null || size < 0) issues += "missing or invalid size"
                if (md4 == null || md4.length != 32 || !md4.all { it.isHex() }) issues += "missing or invalid MD4 hash (32 hex)"
                val aich = parts.drop(5).firstOrNull { it.startsWith("h=") }?.removePrefix("h=")
                Ed2kLink("file", name, size, md4, aich, null, issues)
            }
            "server" -> Ed2kLink("server", null, null, null, null, "${parts.getOrNull(2)}:${parts.getOrNull(3)}", issues)
            "serverlist" -> Ed2kLink("serverlist", null, null, null, null, parts.getOrNull(2), issues)
            else -> { issues += "unknown ed2k link type '${parts[1]}'"; Ed2kLink(parts[1], null, null, null, null, null, issues) }
        }
    }

    fun parseDataUri(uri: String): DataUriInfo {
        val body = uri.substringAfter(':')
        val comma = body.indexOf(',')
        val meta = if (comma >= 0) body.substring(0, comma) else body
        val payload = if (comma >= 0) body.substring(comma + 1) else ""
        val base64 = meta.split(';').any { it.trim().equals("base64", true) }
        val mt = meta.split(';').firstOrNull()?.trim()?.lowercase()?.takeIf { it.contains('/') } ?: "text/plain"
        val decoded = if (base64) {
            val clean = payload.filterNot { it.isWhitespace() || it == '%' }.trimEnd('=')
            clean.length * 3 / 4
        } else {
            try { URLDecoder.decode(payload.replace("+", "%2B"), "UTF-8").toByteArray(Charsets.UTF_8).size } catch (_: IllegalArgumentException) { null }
        }
        return DataUriInfo(mt, base64, payload.length, decoded)
    }

    // ------------------------------------------------------------------ helpers
    private fun ipfsGateway(host: String, path: String): IpfsRef? {
        val m = Regex("^/(ipfs|ipns)/([^/?#]+)(.*)$").find(path)
        if (m != null) return IpfsRef(m.groupValues[1], m.groupValues[2], m.groupValues[3], host, if (m.groupValues[1] == "ipfs") cidVersion(m.groupValues[2]) else null)
        val sub = Regex("^([a-z0-9]+)\\.(ipfs|ipns)\\.(.+)$").find(host)
        if (sub != null) return IpfsRef(sub.groupValues[2], sub.groupValues[1], path, sub.groupValues[3], if (sub.groupValues[2] == "ipfs") cidVersion(sub.groupValues[1]) else null)
        return null
    }

    private fun cidVersion(id: String): Int? = when {
        id.length == 46 && id.startsWith("Qm") -> 0
        id.length > 8 && id[0] == 'b' && id.all { it in "abcdefghijklmnopqrstuvwxyz234567" } -> 1
        id.length > 8 && id[0] == 'z' -> 1
        else -> null
    }

    private fun manifestHintOf(path: String, p: Map<String, String>): String? {
        val l = path.lowercase()
        return when {
            Regex("\\.isml?/manifest\\(.*format=m3u8").containsMatchIn(l) -> "hls"
            Regex("\\.isml?/manifest\\(.*format=mpd").containsMatchIn(l) -> "dash-mpd"
            l.endsWith(".m3u8") || p.entries.any { it.key.equals("format", true) && it.value.startsWith("m3u8") } -> "hls"
            l.endsWith(".mpd") || p.entries.any { it.key.equals("format", true) && it.value.startsWith("mpd") } -> "dash-mpd"
            Regex("\\.isml?/manifest(\\(.*\\))?$").containsMatchIn(l) -> "smooth-client-manifest"
            l.endsWith(".ism") || l.endsWith(".isml") -> "smooth-server-manifest"
            l.endsWith(".f4m") -> "hds-f4m"
            l.endsWith(".m3u") -> "m3u"
            l.endsWith(".pls") -> "pls"
            l.endsWith(".xspf") -> "xspf"
            l.endsWith(".asx") || l.endsWith(".wax") || l.endsWith(".wvx") -> "asx"
            else -> null
        }
    }

    private fun Char.isHex() = this in "0123456789abcdefABCDEF"

    companion object {
        private val NON_DIRECT = setOf(UrlKind.SIGNED, UrlKind.MANIFEST, UrlKind.MAGNET, UrlKind.ED2K, UrlKind.DATA, UrlKind.BLOB, UrlKind.IPNS,
            UrlKind.REAL_TIME_STREAM, UrlKind.LOCAL, UrlKind.INVALID, UrlKind.UNKNOWN_SCHEME)
        private val SESSION_PARAMS = setOf("jsessionid", "phpsessid", "sid", "sessionid", "session_id", "session", "aspsessionid", "cfid", "cftoken")
        private val AUTH_PARAMS = setOf("access_token", "id_token", "auth", "authorization", "apikey", "api_key", "password", "token")
        private val EXPIRY_PARAMS = setOf("expires", "expire", "exp", "e", "se", "x-amz-expires", "x-amz-date", "x-goog-expires", "x-goog-date", "st")

        /** CDN and cloud-storage host suffixes (identification only; no behaviour depends on the provider). */
        val CDN_SUFFIXES: List<Pair<String, String>> = listOf(
            "cloudfront.net" to "Amazon CloudFront", "akamaihd.net" to "Akamai", "akamaized.net" to "Akamai", "akamai.net" to "Akamai",
            "akamaitechnologies.com" to "Akamai", "edgesuite.net" to "Akamai", "edgekey.net" to "Akamai", "fastly.net" to "Fastly",
            "fastlylb.net" to "Fastly", "cdn.cloudflare.net" to "Cloudflare", "cdnjs.cloudflare.com" to "Cloudflare", "r2.dev" to "Cloudflare R2 (storage)",
            "r2.cloudflarestorage.com" to "Cloudflare R2 (storage)", "b-cdn.net" to "Bunny CDN", "llnwd.net" to "Edgio/Limelight",
            "llnwi.net" to "Edgio/Limelight", "edgecastcdn.net" to "Edgio/Edgecast", "azureedge.net" to "Azure CDN", "azurefd.net" to "Azure Front Door",
            "blob.core.windows.net" to "Azure Blob Storage (storage)", "s3.amazonaws.com" to "Amazon S3 (storage)", "amazonaws.com" to "Amazon AWS",
            "storage.googleapis.com" to "Google Cloud Storage (storage)", "googlevideo.com" to "Google Video", "googleusercontent.com" to "Google user content",
            "gvt1.com" to "Google", "jsdelivr.net" to "jsDelivr", "unpkg.com" to "unpkg", "cdn77.org" to "CDN77", "kxcdn.com" to "KeyCDN",
            "stackpathdns.com" to "StackPath", "hwcdn.net" to "Highwinds", "cachefly.net" to "CacheFly", "fbcdn.net" to "Meta CDN",
            "cdninstagram.com" to "Meta CDN", "twimg.com" to "X/Twitter CDN", "vimeocdn.com" to "Vimeo CDN", "akamaistream.net" to "Akamai",
            "dropboxusercontent.com" to "Dropbox (storage)", "githubusercontent.com" to "GitHub (storage)", "1drv.ms" to "OneDrive (storage)",
            "sharepoint.com" to "SharePoint/OneDrive (storage)", "ipfs.io" to "IPFS gateway", "dweb.link" to "IPFS gateway", "w.ipfs.io" to "IPFS gateway",
            "mmcdn.com" to "CDN", "bunnycdn.com" to "Bunny CDN", "gcore.com" to "Gcore", "gcdn.co" to "Gcore", "alicdn.com" to "Alibaba CDN",
            "kunlun.com" to "Alibaba CDN", "myqcloud.com" to "Tencent Cloud (storage)", "aliyuncs.com" to "Alibaba Cloud OSS (storage)",
            "digitaloceanspaces.com" to "DigitalOcean Spaces (storage)", "backblazeb2.com" to "Backblaze B2 (storage)", "wasabisys.com" to "Wasabi (storage)",
        )

        fun cdnOf(host: String): String? {
            val h = host.lowercase().trimEnd('.')
            return CDN_SUFFIXES.firstOrNull { (s, _) -> h == s || h.endsWith(".$s") }?.second
        }

        fun hostOf(url: String): String? {
            val afterScheme = url.substringAfter("://", "")
            if (afterScheme.isEmpty()) return null
            val authority = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#').substringAfterLast('@')
            val host = if (authority.startsWith("[")) authority.substringBefore(']') + "]" else authority.substringBefore(':')
            return host.lowercase().ifEmpty { null }
        }

        fun queryParams(q: String?): Map<String, String> {
            if (q.isNullOrEmpty()) return emptyMap()
            val m = LinkedHashMap<String, String>()
            for (p in q.split('&')) {
                if (p.isEmpty()) continue
                val k = decode(p.substringBefore('='))
                if (k.isNotEmpty()) m.putIfAbsent(k, decode(p.substringAfter('=', "")))
            }
            return m
        }

        fun decode(s: String): String = try { URLDecoder.decode(s, "UTF-8") } catch (_: IllegalArgumentException) { s }

        /** RFC 4648 base32 (upper or lower case) to lower-case hex; null if invalid. */
        fun base32ToHex(s: String): String? {
            val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
            var bits = 0; var value = 0
            val out = java.io.ByteArrayOutputStream()
            for (c in s.uppercase()) {
                val v = alphabet.indexOf(c)
                if (v < 0) return null
                value = (value shl 5) or v; bits += 5
                if (bits >= 8) { out.write((value shr (bits - 8)) and 0xFF); bits -= 8 }
            }
            return out.toByteArray().joinToString("") { "%02x".format(it.toInt() and 0xFF) }
        }
    }
}
