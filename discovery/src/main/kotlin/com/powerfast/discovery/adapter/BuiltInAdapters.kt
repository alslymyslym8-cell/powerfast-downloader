package com.powerfast.discovery.adapter

import com.powerfast.discovery.Capability
import com.powerfast.discovery.DetectionMethod
import com.powerfast.discovery.SupportStatus

/**
 * The adapters that exist in this repository today, and only those (Directive §1 rule 7: no claim
 * without tests). Everything else in the registries stays Detection Only / Unsupported.
 */
object BuiltInAdapters {
    private fun caps(vararg pairs: Pair<Capability, SupportStatus>): Map<Capability, SupportStatus> =
        Capability.entries.associateWith { c -> pairs.firstOrNull { it.first == c }?.second ?: SupportStatus.UNSUPPORTED }

    private class Static(override val descriptor: AdapterDescriptor) : Adapter

    /**
     * The HTTP(S) segmented engine of `:core` (`com.powerfast.core.engine.SegmentedDownloader`).
     * This module only describes it; `:downloads` invokes it. Evidence: the `:core` test suite.
     */
    val coreHttpSegmented: Adapter = Static(
        AdapterDescriptor(
            id = "core.http-segmented",
            name = "PowerFast segmented HTTP(S) engine (:core)",
            version = "0.1.0",
            interfaceVersion = ADAPTER_INTERFACE_VERSION,
            category = AdapterCategory.DOWNLOAD_ENGINE,
            supportedFormats = setOf("*"),
            supportedProtocols = setOf("http", "https"),
            unsuitableCategories = mapOf(
                "streaming-manifest" to "downloading a playlist file is not downloading the stream; the streaming engine is R1b (Directive §5)",
            ),
            detectionMethods = emptySet(),
            requiredDependencies = listOf(AdapterDependency("okhttp", "5.1.0", "Apache-2.0", bundled = false)),
            androidCompatibility = AndroidCompatibility.COMPATIBLE,
            capabilities = caps(
                // D-107 (2): the :core evidence is JVM tests in CI; 'Fully Supported' needs an emulator or device run.
                Capability.DOWNLOAD to SupportStatus.PARTIALLY_SUPPORTED,
                Capability.RESUME to SupportStatus.PARTIALLY_SUPPORTED,
            ),
            securityRequirements = listOf(
                "TLS certificate validation always on (never disabled)",
                "proxy route honoured or the transfer refuses (ADR-019: no silent direct connection)",
                "credentials and cookies never logged",
            ),
            knownLimitations = listOf(
                "resume needs Range support and a strong validator (ETag or strong Last-Modified)",
                "HTTP/1.1 and HTTP/2 only (OkHttp); no HTTP/3",
                "byte-exact transfer: no format-aware validation",
                "an expired signed URL cannot be resumed without a fresh authorized URL",
            ),
            testCoverage = listOf(
                ":core EngineTest", ":core KillResumeTest", ":core JournalTest", ":core SegmentPlannerTest", ":core ReviewFixesTest",
                ":core OT1ConnectionsPerSegmentTest … OT6CancelDuringWritesTest",
            ),
            trust = AdapterTrust.BUILT_IN,
        ),
    )

    val identifier: Adapter = Static(
        AdapterDescriptor(
            id = "discovery.identifier",
            name = "Universal resource identifier (:discovery)",
            version = "1.0.0",
            interfaceVersion = ADAPTER_INTERFACE_VERSION,
            category = AdapterCategory.FORMAT_DETECTOR,
            supportedFormats = setOf("*"),
            supportedProtocols = setOf("*"),
            detectionMethods = setOf(DetectionMethod.MAGIC_BYTES, DetectionMethod.STRUCTURAL, DetectionMethod.ZIP_ENTRIES, DetectionMethod.TEXT_SNIFF,
                DetectionMethod.CONTENT_TYPE, DetectionMethod.CONTENT_DISPOSITION, DetectionMethod.URL_EXTENSION, DetectionMethod.PARENT_REFINEMENT),
            requiredDependencies = emptyList(),
            androidCompatibility = AndroidCompatibility.COMPATIBLE,
            capabilities = caps(Capability.DETECT to SupportStatus.PARTIALLY_SUPPORTED),
            securityRequirements = listOf("reads bytes only; never executes, renders or unpacks content", "reports are redacted"),
            knownLimitations = listOf("verified with synthetic fixtures only; no real-world sample corpus yet", "no codec identification inside containers"),
            testCoverage = listOf("SignatureCoverageTest", "StructuralDetectionTest", "TextSniffTest", "IdentificationPipelineTest", "ConflictTest"),
            trust = AdapterTrust.BUILT_IN,
        ),
    )

    val manifestInspector: Adapter = Static(
        AdapterDescriptor(
            id = "discovery.manifest-inspector",
            name = "Streaming manifest first-look inspector (:discovery)",
            version = "1.0.0",
            interfaceVersion = ADAPTER_INTERFACE_VERSION,
            category = AdapterCategory.MANIFEST_ANALYSER,
            supportedFormats = setOf("hls", "dash-mpd", "smooth-client-manifest", "hds-f4m"),
            supportedProtocols = setOf("*"),
            detectionMethods = setOf(DetectionMethod.MANIFEST, DetectionMethod.TEXT_SNIFF),
            requiredDependencies = emptyList(),
            androidCompatibility = AndroidCompatibility.COMPATIBLE,
            capabilities = caps(Capability.DETECT to SupportStatus.PARTIALLY_SUPPORTED, Capability.ANALYSE to SupportStatus.PARTIALLY_SUPPORTED),
            securityRequirements = listOf("no key or license URL is fetched; key URIs are not stored"),
            knownLimitations = listOf("kind, live/VOD, low latency, counts and encryption signalling only; codecs, resolutions and segments are R1b"),
            testCoverage = listOf("ManifestInspectionTest", "ProtectionTest"),
            trust = AdapterTrust.BUILT_IN,
        ),
    )

    val urlResolver: Adapter = Static(
        AdapterDescriptor(
            id = "discovery.url-resolver",
            name = "URL classifier and link parser (:discovery)",
            version = "1.0.0",
            interfaceVersion = ADAPTER_INTERFACE_VERSION,
            category = AdapterCategory.URL_RESOLVER,
            supportedFormats = setOf("*"),
            supportedProtocols = setOf("magnet", "ed2k", "data", "blob", "ipfs", "ipns"),
            detectionMethods = setOf(DetectionMethod.PROTOCOL, DetectionMethod.REDIRECT),
            requiredDependencies = emptyList(),
            androidCompatibility = AndroidCompatibility.COMPATIBLE,
            capabilities = caps(Capability.DETECT to SupportStatus.PARTIALLY_SUPPORTED, Capability.ANALYSE to SupportStatus.PARTIALLY_SUPPORTED),
            securityRequirements = listOf("never re-signs, extends or strips signatures; never bypasses access control"),
            knownLimitations = listOf("classification only; resolution of redirects is done by the transport", "CID/hash values are not verified cryptographically"),
            testCoverage = listOf("UrlResolverTest", "RedactionTest"),
            trust = AdapterTrust.BUILT_IN,
        ),
    )

    fun all(): List<Adapter> = listOf(coreHttpSegmented, identifier, manifestInspector, urlResolver)
}
