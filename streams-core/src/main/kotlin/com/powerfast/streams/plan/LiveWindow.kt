package com.powerfast.streams.plan

import com.powerfast.streams.hls.HlsMediaPlaylist
import com.powerfast.streams.model.Container
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.RefusalReason
import com.powerfast.streams.model.StreamRefusedException

data class LiveWindow(
    val plan: StreamPlan?,
    val lastSequence: Long?,
    val ended: Boolean,
    val delayMillis: Long,
)

internal fun liveWindow(playlist: HlsMediaPlaylist, codecs: String?, afterSequence: Long?): LiveWindow {
    val segments = playlist.segments
    val last = segments.lastOrNull()
        ?: throw StreamRefusedException(RefusalReason.MALFORMED, "empty live playlist")
    if (playlist.iFramesOnly || (!playlist.live && !playlist.endList)) {
        throw StreamRefusedException(RefusalReason.UNSUPPORTED, "expected a live media playlist or its final window")
    }
    if (segments.first().mediaSequence < 0 || last.mediaSequence < segments.first().mediaSequence) {
        throw StreamRefusedException(RefusalReason.MALFORMED, "invalid media sequence")
    }
    val target = playlist.targetDurationSec ?: last.durationSec
    if (!target.isFinite() || target <= 0) {
        throw StreamRefusedException(RefusalReason.MALFORMED, "invalid live target duration")
    }
    val delayMillis = (target * 500).toLong().coerceIn(500L, 30_000L)
    if (afterSequence != null) {
        if (afterSequence < 0 || afterSequence < segments.first().mediaSequence - 1 || afterSequence > last.mediaSequence) {
            throw StreamRefusedException(RefusalReason.UNSUPPORTED, "live window skipped or reset its sequence")
        }
        if (afterSequence == last.mediaSequence) {
            return LiveWindow(null, afterSequence, playlist.endList, delayMillis)
        }
    }
    val unseen = if (afterSequence == null) listOf(last) else segments.dropWhile { it.mediaSequence <= afterSequence }
    // Only append complete TS fragments. Repeated init sections and timeline changes need a remux.
    if (unseen.any { it.gap || it.map != null || it.key != null || !it.durationSec.isFinite() ||
            it.durationSec <= 0 || StreamResolver.containerFromPath(it.uri) != Container.MPEG_TS
        }
    ) {
        throw StreamRefusedException(RefusalReason.UNSUPPORTED, "expected complete clear MPEG-TS segments")
    }
    if (afterSequence != null && (unseen.any { it.discontinuity } ||
            (unseen.size == segments.size && playlist.discontinuitySequence != 0L))
    ) {
        throw StreamRefusedException(RefusalReason.UNSUPPORTED, "cannot append across a live discontinuity")
    }
    val track = StreamResolver.hlsTrackPlan("main", MediaKind.MUXED, playlist.copy(segments = unseen), codecs)
    return LiveWindow(StreamPlan(listOf(track)), last.mediaSequence, playlist.endList, delayMillis)
}

// The general parser tolerates unknown tags and malformed sequence numbers for playback.
// A recorder cannot infer a missing sequence or assume an ambiguous key is clear.
internal fun validateLiveTags(text: String) {
    var sequenceSeen = false
    for (raw in text.lineSequence()) {
        val line = raw.trim()
        when {
            line.startsWith("#EXT-X-SKIP:") ->
                throw StreamRefusedException(RefusalReason.UNSUPPORTED, "delta playlists cannot establish continuity")
            line.startsWith("#EXT-X-SESSION-KEY") ||
                (line.startsWith("#EXT-X-KEY") && line != "#EXT-X-KEY:METHOD=NONE") ->
                throw StreamRefusedException(RefusalReason.DRM_PROTECTED, "live recording requires clear media")
            line.startsWith("#EXT-X-MEDIA-SEQUENCE") -> {
                val sequence = line.removePrefix("#EXT-X-MEDIA-SEQUENCE:").trim().toLongOrNull()
                if (sequenceSeen || sequence == null || sequence < 0) {
                    throw StreamRefusedException(RefusalReason.MALFORMED, "invalid media sequence")
                }
                sequenceSeen = true
            }
        }
    }
}
