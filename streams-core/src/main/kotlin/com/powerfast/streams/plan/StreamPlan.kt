package com.powerfast.streams.plan

import com.powerfast.streams.model.ByteRange
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import java.security.MessageDigest

/** Clear-key AES-128 parameters of one segment (B-0357): key from [keyUri], 16-byte [iv]. */
class AesKeyRef(val keyUri: String, val iv: ByteArray) {
    init {
        require(iv.size == 16) { "AES-128 IV must be 16 bytes" }
    }

    override fun equals(other: Any?): Boolean = other is AesKeyRef && other.keyUri == keyUri && other.iv.contentEquals(iv)
    override fun hashCode(): Int = keyUri.hashCode() * 31 + iv.contentHashCode()
    override fun toString(): String = "AesKeyRef($keyUri)"
}

/** One part to fetch. [gap] = EXT-X-GAP: the server says the part does not exist; it is skipped and reported. */
data class SegmentRef(
    val url: String,
    val range: ByteRange? = null,
    val durationSec: Double = 0.0,
    val key: AesKeyRef? = null,
    val gap: Boolean = false,
)

/** One track to download and join: optional init part (EXT-X-MAP / DASH Initialization) then the media parts. */
data class TrackPlan(
    val name: String,
    val kind: MediaKind,
    val container: Container,
    val init: SegmentRef?,
    val segments: List<SegmentRef>,
    val codecs: String? = null,
    val language: String? = null,
) {
    /** Init (if any) followed by the media parts: the order the parts are joined in. */
    val parts: List<SegmentRef> get() = listOfNotNull(init) + segments

    val durationSec: Double get() = segments.sumOf { it.durationSec }
    val maxSegmentDurationSec: Double get() = segments.maxOfOrNull { it.durationSec } ?: 0.0
}

/** What a started job downloads: main tracks (one muxed, or video + audio) and optional subtitle side files. */
data class StreamPlan(val tracks: List<TrackPlan>, val subtitles: List<TrackPlan> = emptyList()) {
    val all: List<TrackPlan> get() = tracks + subtitles

    /**
     * Identity of the plan for the resume journal. Query strings are left out on purpose: signed
     * segment URLs get a fresh token on every playlist fetch, but the parts are the same.
     */
    fun fingerprint(): String {
        val md = MessageDigest.getInstance("SHA-256")
        all.forEach { t ->
            md.update("${t.name}|${t.kind}|${t.container}|${t.parts.size}\n".toByteArray())
            t.parts.forEach { s ->
                md.update("${s.url.substringBefore('?')}|${s.range?.offset}|${s.range?.length}|${s.gap}\n".toByteArray())
            }
        }
        return md.digest().take(16).joinToString("") { "%02x".format(it) }
    }
}
