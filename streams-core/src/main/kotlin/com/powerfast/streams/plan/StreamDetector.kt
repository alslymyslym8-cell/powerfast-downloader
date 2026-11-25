package com.powerfast.streams.plan

import com.powerfast.streams.drm.ProtectionClassifier
import com.powerfast.streams.model.Protection
import com.powerfast.streams.model.ProtectionClass
import com.powerfast.streams.model.StreamTechnology

/** What a manifest body is, before full parsing (D-105 §5.1 detection, §2.2 unknown-resource identification). */
data class DetectedStream(
    val technology: StreamTechnology,
    /** Protection seen at detection level (Smooth ProtectionHeader, HDS drmAdditionalHeader); HLS/DASH are classified by their parsers. */
    val protection: Protection = Protection.NONE,
    val live: Boolean? = null,
    val evidence: List<String> = emptyList(),
)

/**
 * Detects the streaming technology of a manifest body from its signature, not its file extension:
 * HLS and Low-Latency HLS, DASH and Low-Latency DASH (downloaded), Microsoft Smooth Streaming and Adobe HDS
 * (detection only in R1b). Returns null when the body is none of these.
 */
object StreamDetector {
    private val PLAYREADY = "9a04f079-9840-4286-ab92-e65be0885f95"

    fun detect(body: String, url: String = "", contentType: String? = null): DetectedStream? {
        val text = body.trimStart('\uFEFF', ' ', '\n', '\r', '\t')
        val head = text.take(64 * 1024)
        val ev = ArrayList<String>()
        contentType?.let { ev += "Content-Type: $it" }
        if (text.startsWith("#EXTM3U")) {
            ev += "#EXTM3U signature"
            val ll = listOf("#EXT-X-PART:", "#EXT-X-PART-INF", "#EXT-X-SERVER-CONTROL", "#EXT-X-PRELOAD-HINT").filter { text.contains(it) }
            ev += ll
            val live = if (text.contains("#EXT-X-STREAM-INF")) null else !text.contains("#EXT-X-ENDLIST") && !text.contains("#EXT-X-PLAYLIST-TYPE:VOD")
            return DetectedStream(if (ll.isEmpty()) StreamTechnology.HLS else StreamTechnology.LOW_LATENCY_HLS, live = live, evidence = ev)
        }
        if (!text.startsWith("<")) return null
        if (Regex("<(\\w+:)?MPD[\\s>]").containsMatchIn(head)) {
            ev += "<MPD> root"
            val dynamic = Regex("type\\s*=\\s*\"dynamic\"").containsMatchIn(head)
            val ll = listOf("availabilityTimeComplete=\"false\"", "<Latency", "availabilityTimeOffset").filter { head.contains(it) }
            ev += ll
            return DetectedStream(if (ll.isNotEmpty() && dynamic) StreamTechnology.LOW_LATENCY_DASH else StreamTechnology.DASH, live = dynamic, evidence = ev)
        }
        if (head.contains("<SmoothStreamingMedia")) {
            ev += "<SmoothStreamingMedia> root"
            val live = Regex("IsLive\\s*=\\s*\"(?i:true)\"").containsMatchIn(head)
            val prot = Regex("<ProtectionHeader[^>]*SystemID\\s*=\\s*\"\\{?([0-9A-Fa-f-]+)\\}?\"").find(head)?.groupValues?.get(1)?.lowercase()
            val protection = when {
                prot != null -> {
                    val name = ProtectionClassifier.systemName("urn:uuid:$prot") ?: if (prot == PLAYREADY) "PlayReady" else null
                    Protection(if (name != null) ProtectionClass.DRM_PROTECTED else ProtectionClass.UNKNOWN_PROTECTION, name ?: prot, "Smooth ProtectionHeader")
                }
                head.contains("<Protection") -> Protection(ProtectionClass.UNKNOWN_PROTECTION, null, "Smooth <Protection> element")
                else -> Protection.NONE
            }
            return DetectedStream(StreamTechnology.SMOOTH_STREAMING, protection, live, ev)
        }
        if (Regex("<manifest[^>]*ns\\.adobe\\.com/f4m").containsMatchIn(head)) {
            ev += "F4M manifest (ns.adobe.com/f4m)"
            val live = Regex("<streamType>\\s*live").containsMatchIn(head)
            val protection = if (head.contains("<drmAdditionalHeader")) {
                Protection(ProtectionClass.DRM_PROTECTED, "Adobe Access", "F4M drmAdditionalHeader")
            } else {
                Protection.NONE
            }
            return DetectedStream(StreamTechnology.HDS, protection, live, ev)
        }
        return null
    }
}
