package com.powerfast.media.core

import com.powerfast.discovery.Capability
import com.powerfast.discovery.SupportStatus
import com.powerfast.discovery.adapter.ADAPTER_INTERFACE_VERSION
import com.powerfast.discovery.adapter.Adapter
import com.powerfast.discovery.adapter.AdapterCategory
import com.powerfast.discovery.adapter.AdapterDependency
import com.powerfast.discovery.adapter.AdapterDescriptor
import com.powerfast.discovery.adapter.AdapterTrust
import com.powerfast.discovery.adapter.AndroidCompatibility

/**
 * The adapters this subsystem registers with :discovery's AdapterRegistry (Directive §12).
 * Statuses follow D-107: JVM tests in CI cap a capability at «Partially Supported»; a capability
 * without test evidence is not claimed as working.
 */
object MediaProcessingAdapters {
    private fun caps(vararg pairs: Pair<Capability, SupportStatus>): Map<Capability, SupportStatus> =
        Capability.entries.associateWith { c -> pairs.firstOrNull { it.first == c }?.second ?: SupportStatus.UNSUPPORTED }

    private class Static(override val descriptor: AdapterDescriptor) : Adapter

    val CONTAINER_FORMATS = setOf("mp4", "m4a", "mov", "3gp", "3g2", "mpeg-dash-segment", "mkv", "webm", "mpeg-ts", "m2ts", "ogg", "opus", "vorbis", "ogv", "wav", "rf64", "flac", "mp3", "aac", "avi")
    val SUBTITLE_FORMATS = setOf("srt", "webvtt", "ass", "ssa", "ttml", "lrc", "sbv", "microdvd", "sami")

    /** Structural inspection and integrity validation (:media-core, pure JVM). */
    val inspector: Adapter = Static(
        AdapterDescriptor(
            id = "media.inspector",
            name = "Media container inspector (:media-core)",
            version = "1.0.0",
            interfaceVersion = ADAPTER_INTERFACE_VERSION,
            category = AdapterCategory.VALIDATOR,
            supportedFormats = CONTAINER_FORMATS,
            supportedProtocols = setOf("*"),
            detectionMethods = emptySet(),
            requiredDependencies = emptyList(),
            androidCompatibility = AndroidCompatibility.COMPATIBLE,
            capabilities = caps(Capability.ANALYSE to SupportStatus.PARTIALLY_SUPPORTED, Capability.VALIDATE to SupportStatus.PARTIALLY_SUPPORTED),
            securityRequirements = listOf(
                "reads container structure only; never decodes, executes or decrypts",
                "encryption boxes (sinf/schm/tenc, pssh system ids, CA descriptors) are reported, never used",
                "bounded reads: a hostile file cannot make it load the whole file",
            ),
            knownLimitations = listOf(
                "verified with synthetic fixtures built in code; no real-world sample corpus yet",
                "MPEG-TS: no resolution, sample rate or channels (elementary streams are not parsed); duration is a PCR estimate",
                "resolution is the coded size from the container, not the display aspect",
                "Matroska per-track bitrate is not reported; AVI is basic (no OpenDML index analysis)",
                "validation is structural (truncation, missing index, duration disagreement); sample data is not checked",
            ),
            testCoverage = listOf(":media-core BmffInspectorTest", ":media-core ContainerInspectorsTest"),
            trust = AdapterTrust.BUILT_IN,
        ),
    )

    /** Subtitle conversion and encoding detection (:media-core, pure JVM). */
    val subtitles: Adapter = Static(
        AdapterDescriptor(
            id = "media.subtitles",
            name = "Subtitle converter (:media-core)",
            version = "1.0.0",
            interfaceVersion = ADAPTER_INTERFACE_VERSION,
            category = AdapterCategory.PROCESSING_ENGINE,
            supportedFormats = SUBTITLE_FORMATS,
            supportedProtocols = setOf("*"),
            detectionMethods = emptySet(),
            requiredDependencies = emptyList(),
            androidCompatibility = AndroidCompatibility.COMPATIBLE,
            capabilities = caps(Capability.ANALYSE to SupportStatus.PARTIALLY_SUPPORTED, Capability.PROCESS to SupportStatus.PARTIALLY_SUPPORTED),
            securityRequirements = listOf("TTML is read with a tokenizer that resolves no DTD and no external entity", "output is always UTF-8"),
            knownLimitations = listOf(
                "writers: SRT, WebVTT, LRC, SBV; ASS, SSA, TTML, MicroDVD and SAMI are read-only",
                "MicroDVD timing needs a frame rate: from the file, the caller, or an assumed 23.976 fps (reported)",
                "SAMI with several language classes keeps the first one (reported)",
                "styling other than italic, bold and underline is dropped, and the result says so",
                "legacy encodings are guessed from letter statistics; East Asian multi-byte code pages are not detected",
                "bitmap subtitles (PGS, VobSub, DVB) and subtitles inside containers are not converted",
            ),
            testCoverage = listOf(":media-core SubtitlesTest", ":media-core FrameAndSamiTest"),
            trust = AdapterTrust.BUILT_IN,
        ),
    )

    /**
     * The Android processor (:media: Media3 Transformer, MediaMuxer, MediaCodec). Its planning is
     * tested on the JVM, its execution has only compiled instrumented tests so far. PROCESS and EXPORT
     * therefore stay «Unsupported» in the registry until [deviceVerified] is true, which the lead sets
     * after `MediaApiInstrumentedTest` passes on the emulator workflow (D-103, D-107).
     */
    fun androidProcessor(deviceVerified: Boolean = false): Adapter = Static(
        AdapterDescriptor(
            id = "media.android-processor",
            name = "Media3 / MediaCodec processor (:media)",
            version = "0.1.0",
            interfaceVersion = ADAPTER_INTERFACE_VERSION,
            category = AdapterCategory.PROCESSING_ENGINE,
            supportedFormats = setOf("mp4", "m4a", "mov", "3gp", "webm", "mkv", "mpeg-ts", "ogg", "opus", "mp3", "aac", "flac", "wav"),
            supportedProtocols = setOf("*"),
            detectionMethods = emptySet(),
            requiredDependencies = listOf(AdapterDependency("media3-transformer", "1.8.0", "Apache-2.0", bundled = true)),
            androidCompatibility = AndroidCompatibility.COMPATIBLE_WITH_LIMITATIONS,
            capabilities = caps(
                Capability.PROCESS to (if (deviceVerified) SupportStatus.PARTIALLY_SUPPORTED else SupportStatus.UNSUPPORTED),
                Capability.EXPORT to (if (deviceVerified) SupportStatus.PARTIALLY_SUPPORTED else SupportStatus.UNSUPPORTED),
            ),
            securityRequirements = listOf(
                "protected input (DRM or encrypted samples) is refused before any work; nothing is decrypted",
                "transcoding only on an explicit user request",
                "long work runs under a mediaProcessing foreground service on Android 15+ (ADR-005)",
            ),
            knownLimitations = listOf(
                if (deviceVerified) "verified on the emulator only" else "implemented but not yet run on an emulator or device: not claimed as working (D-107)",
                "outputs: MP4/M4A, WebM, Ogg (Opus, API 29+), raw MP3; no Matroska muxer on the device (needs the optional FFmpeg module, ADR-011)",
                "subtitle tracks are not carried into the output",
                "which inputs can be read depends on the device's extractors and codecs",
            ),
            testCoverage = if (deviceVerified) listOf(":media-core MediaPlannerTest", ":media MediaApiInstrumentedTest") else listOf(":media-core MediaPlannerTest"),
            trust = AdapterTrust.BUILT_IN,
        ),
    )

    fun all(deviceVerified: Boolean = false): List<Adapter> = listOf(inspector, subtitles, androidProcessor(deviceVerified))
}
