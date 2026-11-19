package com.powerfast.discovery

import com.powerfast.discovery.adapter.AdapterRegistry
import com.powerfast.discovery.adapter.CapabilityAssessment
import com.powerfast.discovery.adapter.EngineSelection
import com.powerfast.discovery.registry.Registries
import com.powerfast.discovery.report.DiagnosticReport
import com.powerfast.discovery.url.UrlResolver
import java.time.Instant

data class DiscoveryResult(
    val identification: ResourceIdentification,
    /** One status per capability, kept separate (Directive §13 step 8). */
    val capabilities: List<CapabilityAssessment>,
    /** Engine selection for DOWNLOAD (Directive §13 step 9). */
    val download: EngineSelection,
    /** Diagnostic report (always built; required when the verdict is UNKNOWN, §2.2 step 9). */
    val report: DiagnosticReport,
)

/**
 * Entry point of the Universal Resource Discovery Engine core: identification, capability
 * assessment, engine selection and the diagnostic report, from one [ResourceEvidence].
 * Pure JVM, no I/O: the caller (e.g. `:downloads`) collects the evidence.
 */
class DiscoveryEngine(
    val registries: Registries = Registries.default(),
    val adapters: AdapterRegistry = AdapterRegistry.withBuiltIns(registries),
    private val clock: () -> Instant = { Instant.now() },
) {
    val identifier = ResourceIdentifier(registries, UrlResolver(registries, clock))

    fun discover(evidence: ResourceEvidence): DiscoveryResult {
        val extra = adapters.runDetectors(evidence)
        val id = identifier.identify(evidence, extra)
        val caps = adapters.capabilities(id)
        val download = adapters.select(id, Capability.DOWNLOAD)
        return DiscoveryResult(id, caps, download, DiagnosticReport.build(evidence, id, caps, registries, clock()))
    }
}
