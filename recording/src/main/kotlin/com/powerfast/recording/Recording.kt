package com.powerfast.recording

import com.powerfast.discovery.SupportStatus
import com.powerfast.plugins.net.Urls
import java.io.InputStream

enum class LiveProtocol { ICECAST, RTSP, RTMP, MMS, SRT, UDP_RTP, HLS_LIVE, UNKNOWN }

/** A live source can only be RECORDED for as long as it runs; it is never offered as a file download. */
enum class Workflow { RECORD, DOWNLOAD, REFUSE }

data class LiveAssessment(val protocol: LiveProtocol, val workflow: Workflow, val status: SupportStatus, val reason: String)

/**
 * Detection of real-time streams (Directive §5). Statuses are honest (§22, D-107): only the Icecast
 * recorder has code and JVM tests here; RTSP is analysed (SDP) but has no media receiver; the rest is
 * detection only. Encrypted transports are refused, never worked around.
 */
object LiveDetector {
    fun assess(url: String, responseHeaders: Map<String, String> = emptyMap()): LiveAssessment {
        val scheme = url.trim().substringBefore(':').lowercase()
        val h = responseHeaders.entries.associate { it.key.lowercase() to it.value }
        return when (scheme) {
            "rtmpe", "rtmpte" -> LiveAssessment(LiveProtocol.RTMP, Workflow.REFUSE, SupportStatus.PROTECTED_NOT_DOWNLOADABLE, "RTMPE is an encrypted, protected transport; it is not recorded")
            "rtmp", "rtmps", "rtmpt", "rtmpts" -> LiveAssessment(LiveProtocol.RTMP, Workflow.RECORD, SupportStatus.DETECTION_ONLY, "RTMP is recognised; no RTMP receiver is built into this version")
            "rtsp", "rtsps", "rtspu" -> LiveAssessment(LiveProtocol.RTSP, Workflow.RECORD, SupportStatus.ANALYSIS_ONLY, "RTSP is recognised and its session description can be analysed; no RTP receiver is built into this version")
            "mms", "mmsh", "mmst" -> LiveAssessment(LiveProtocol.MMS, Workflow.RECORD, SupportStatus.DETECTION_ONLY, "MMS is recognised only")
            "srt" -> LiveAssessment(LiveProtocol.SRT, Workflow.RECORD, SupportStatus.DETECTION_ONLY, "SRT is recognised only")
            "udp", "rtp" -> LiveAssessment(LiveProtocol.UDP_RTP, Workflow.RECORD, SupportStatus.DETECTION_ONLY, "UDP/RTP is recognised only")
            "http", "https" -> {
                val icy = h.keys.any { it.startsWith("icy-") } || h["server"]?.contains("icecast", true) == true || h["server"]?.contains("shoutcast", true) == true
                val type = h["content-type"]?.lowercase()?.substringBefore(';')?.trim()
                val endless = h["content-length"] == null && type != null && (type.startsWith("audio/") || type == "application/ogg" || type == "video/nsv")
                when {
                    icy -> LiveAssessment(LiveProtocol.ICECAST, Workflow.RECORD, SupportStatus.PARTIALLY_SUPPORTED, "Icecast/SHOUTcast stream: recorded for a chosen time, not downloaded as a file")
                    endless -> LiveAssessment(LiveProtocol.ICECAST, Workflow.RECORD, SupportStatus.PARTIALLY_SUPPORTED, "endless audio stream without a length: recorded for a chosen time")
                    else -> LiveAssessment(LiveProtocol.UNKNOWN, Workflow.DOWNLOAD, SupportStatus.UNKNOWN, "not a live stream by its headers")
                }
            }
            else -> LiveAssessment(LiveProtocol.UNKNOWN, Workflow.DOWNLOAD, SupportStatus.UNKNOWN, "not a recognised live protocol")
        }
    }

    /** Headers to request ICY metadata. */
    val ICY_REQUEST_HEADERS = mapOf("Icy-MetaData" to "1")
}

data class IcyInfo(val name: String?, val genre: String?, val bitrateKbps: Int?, val metaInt: Int?, val contentType: String?) {
    val extension: String get() = when (contentType?.lowercase()?.substringBefore(';')?.trim()) {
        "audio/mpeg", "audio/mp3" -> "mp3"; "audio/aac", "audio/aacp" -> "aac"; "application/ogg", "audio/ogg" -> "ogg"; "audio/flac" -> "flac"; "audio/opus" -> "opus"; else -> "bin"
    }
    companion object {
        fun of(headers: Map<String, String>): IcyInfo {
            val h = headers.entries.associate { it.key.lowercase() to it.value }
            return IcyInfo(h["icy-name"]?.trim()?.takeIf { it.isNotEmpty() }, h["icy-genre"], h["icy-br"]?.substringBefore(',')?.trim()?.toIntOrNull(),
                h["icy-metaint"]?.trim()?.toIntOrNull()?.takeIf { it in 1..(1 shl 24) }, h["content-type"])
        }
    }
}

/** Where recorded bytes go; the app implements it over its storage layer. */
interface RecordSink {
    fun open(fileName: String)
    fun write(bytes: ByteArray, offset: Int, length: Int)
    fun close()
}

enum class StopReason { DURATION_LIMIT, SIZE_LIMIT, STREAM_ENDED, CANCELLED, FILE_LIMIT }

data class RecordLimits(val maxSeconds: Long, val maxBytes: Long, val splitOnTitle: Boolean = false, val maxFiles: Int = 500) {
    init { require(maxSeconds in 1..(48 * 3600)) { "a recording needs a duration limit of at most 48 hours" }; require(maxBytes > 0) }
}

data class RecordResult(val reason: StopReason, val bytes: Long, val files: List<String>, val titles: List<String>)

/**
 * Records an Icecast/SHOUTcast stream: strips the interleaved ICY metadata, stops at the duration or
 * size limit, and can start a new file when the track title changes. A recording always has limits.
 */
class IcyRecorder(private val info: IcyInfo, private val limits: RecordLimits, private val clock: () -> Long = System::currentTimeMillis, private val cancelled: () -> Boolean = { false }) {
    fun record(stream: InputStream, sink: RecordSink, baseName: String): RecordResult {
        val start = clock()
        val files = ArrayList<String>(); val titles = ArrayList<String>()
        var total = 0L
        var open = false
        fun openFile(title: String?) {
            if (open) sink.close()
            val n = files.size + 1
            val name = safeName(baseName) + (if (limits.splitOnTitle) " - %03d".format(n) + (title?.let { " - " + safeName(it) } ?: "") else "") + "." + info.extension
            sink.open(name); files += name; open = true
        }
        fun finish(reason: StopReason): RecordResult { if (open) sink.close(); return RecordResult(reason, total, files, titles) }
        openFile(null)
        val buf = ByteArray(16 * 1024)
        var untilMeta = info.metaInt ?: Int.MAX_VALUE
        var currentTitle: String? = null
        while (true) {
            if (cancelled()) return finish(StopReason.CANCELLED)
            if ((clock() - start) / 1000 >= limits.maxSeconds) return finish(StopReason.DURATION_LIMIT)
            if (total >= limits.maxBytes) return finish(StopReason.SIZE_LIMIT)
            val want = minOf(buf.size.toLong(), untilMeta.toLong(), limits.maxBytes - total).toInt()
            val n = stream.read(buf, 0, want)
            if (n < 0) return finish(StopReason.STREAM_ENDED)
            sink.write(buf, 0, n); total += n
            if (info.metaInt == null) continue
            untilMeta -= n
            if (untilMeta > 0) continue
            val len = stream.read()
            if (len < 0) return finish(StopReason.STREAM_ENDED)
            if (len > 0) {
                val meta = ByteArray(len * 16)
                var got = 0
                while (got < meta.size) { val r = stream.read(meta, got, meta.size - got); if (r < 0) return finish(StopReason.STREAM_ENDED); got += r }
                val title = parseTitle(meta)
                if (title != null && title != currentTitle) {
                    val first = currentTitle == null && titles.isEmpty()
                    currentTitle = title; titles += title
                    if (limits.splitOnTitle && !(first && total <= (info.metaInt ?: 0))) {
                        if (files.size >= limits.maxFiles) return finish(StopReason.FILE_LIMIT)
                        openFile(title)
                    }
                }
            }
            untilMeta = info.metaInt
        }
    }

    companion object {
        /** StreamTitle='Artist - Song'; from one metadata block (UTF-8, falling back to Latin-1). */
        fun parseTitle(block: ByteArray): String? {
            val end = block.indexOfFirst { it == 0.toByte() }.let { if (it < 0) block.size else it }
            val utf = String(block, 0, end, Charsets.UTF_8)
            val text = if (utf.contains('�')) String(block, 0, end, Charsets.ISO_8859_1) else utf
            val m = Regex("StreamTitle='(.*?)';").find(text) ?: return null
            return m.groupValues[1].trim().takeIf { it.isNotEmpty() }
        }

        fun safeName(s: String): String = s.map { if (it.code < 32 || it in "/\\:*?\"<>|‮") '_' else it }.joinToString("").trim().trim('.').take(80).ifEmpty { "recording" }
    }
}

data class SdpMedia(val type: String, val port: Int, val protocol: String, val payloads: List<Int>, val codecs: Map<Int, String>, val control: String?, val encrypted: Boolean)
data class SdpSession(val name: String?, val control: String?, val rangeSeconds: Double?, val live: Boolean, val media: List<SdpMedia>, val encrypted: Boolean)

/** Session Description Protocol (RFC 8866) as returned by RTSP DESCRIBE: analysis only. */
object Sdp {
    fun parse(text: String, baseUrl: String? = null): SdpSession {
        var name: String? = null; var control: String? = null; var range: Double? = null; var live = true; var sessionEnc = false
        val media = ArrayList<SdpMedia>()
        var cur: Array<Any?>? = null // type, port, proto, payloads, codecs, control, encrypted
        fun flush() { cur?.let { @Suppress("UNCHECKED_CAST") media += SdpMedia(it[0] as String, it[1] as Int, it[2] as String, it[3] as List<Int>, it[4] as Map<Int, String>, it[5] as String?, it[6] as Boolean) }; cur = null }
        fun resolve(c: String): String = if (c == "*" || baseUrl == null) c else if (c.contains("://")) c else baseUrl.trimEnd('/') + "/" + c
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.length < 2 || line[1] != '=') continue
            val v = line.substring(2)
            when (line[0]) {
                's' -> name = v.takeIf { it.isNotBlank() && it != "-" }
                'm' -> {
                    flush()
                    val p = v.split(' ')
                    if (p.size >= 3) cur = arrayOf(p[0], p[1].substringBefore('/').toIntOrNull() ?: 0, p[2], p.drop(3).mapNotNull { it.toIntOrNull() }, LinkedHashMap<Int, String>(), null, p[2].contains("SAVP"))
                }
                'k' -> if (cur != null) cur!![6] = true else sessionEnc = true
                'a' -> {
                    val key = v.substringBefore(':'); val value = v.substringAfter(':', "")
                    val c = cur
                    when (key) {
                        "control" -> if (c != null) c[5] = resolve(value) else control = resolve(value)
                        "rtpmap" -> if (c != null) { val pt = value.substringBefore(' ').toIntOrNull(); @Suppress("UNCHECKED_CAST") if (pt != null) (c[4] as MutableMap<Int, String>)[pt] = value.substringAfter(' ').substringBefore('/') }
                        "crypto", "key-mgmt", "fingerprint" -> if (c != null) c[6] = true else sessionEnc = true
                        "range" -> if (value.startsWith("npt=")) { val r = value.removePrefix("npt="); val a = r.substringBefore('-').toDoubleOrNull(); val b = r.substringAfter('-', "").toDoubleOrNull(); if (a != null && b != null) { range = b - a; live = false } }
                    }
                }
            }
        }
        flush()
        return SdpSession(name, control, range, live, media, sessionEnc || media.any { it.encrypted })
    }

    /** What the product would do with the described session. */
    fun assess(s: SdpSession): LiveAssessment = when {
        s.encrypted -> LiveAssessment(LiveProtocol.RTSP, Workflow.REFUSE, SupportStatus.PROTECTED_NOT_DOWNLOADABLE, "the session uses SRTP or key management; it is not recorded")
        s.media.isEmpty() -> LiveAssessment(LiveProtocol.RTSP, Workflow.REFUSE, SupportStatus.UNKNOWN, "the description lists no media")
        else -> LiveAssessment(LiveProtocol.RTSP, Workflow.RECORD, SupportStatus.ANALYSIS_ONLY, "described: " + s.media.joinToString { m -> m.type + " " + (m.codecs.values.firstOrNull() ?: "?") } + "; no RTP receiver in this version")
    }
}

/** RTSP 1.0 request text for OPTIONS and DESCRIBE, and the status line/headers of an answer. No credentials are ever placed in a request line. */
object Rtsp {
    data class Response(val status: Int, val headers: Map<String, String>, val body: String)

    fun request(method: String, url: String, cseq: Int, userAgent: String = "PowerFast/1"): String {
        require(method in setOf("OPTIONS", "DESCRIBE")) { "only OPTIONS and DESCRIBE are sent" }
        require(Urls.scheme(url) in setOf("rtsp", "rtsps")) { "not an RTSP URL" }
        require(url.none { it == '\r' || it == '\n' || it == ' ' }) { "bad URL" }
        val clean = Regex("^(rtsps?://)[^/@]*@").replace(url, "$1")
        return "$method $clean RTSP/1.0\r\nCSeq: $cseq\r\nUser-Agent: $userAgent\r\n" + (if (method == "DESCRIBE") "Accept: application/sdp\r\n" else "") + "\r\n"
    }

    fun parseResponse(text: String): Response? {
        val headEnd = text.indexOf("\r\n\r\n").let { if (it < 0) text.length else it }
        val lines = text.substring(0, headEnd).split("\r\n")
        val m = Regex("^RTSP/1\\.\\d (\\d{3})").find(lines.firstOrNull() ?: return null) ?: return null
        val headers = lines.drop(1).filter { it.contains(':') }.associate { it.substringBefore(':').trim().lowercase() to it.substringAfter(':').trim() }
        return Response(m.groupValues[1].toInt(), headers, if (headEnd + 4 <= text.length) text.substring(headEnd + 4) else "")
    }
}
