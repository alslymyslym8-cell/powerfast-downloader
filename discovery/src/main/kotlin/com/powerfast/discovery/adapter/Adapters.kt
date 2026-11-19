package com.powerfast.discovery.adapter

import com.powerfast.discovery.Capability
import com.powerfast.discovery.DetectionMethod
import com.powerfast.discovery.ProtectionClass
import com.powerfast.discovery.ResourceEvidence
import com.powerfast.discovery.ResourceIdentification
import com.powerfast.discovery.SupportStatus
import com.powerfast.discovery.Verdict
import com.powerfast.discovery.detect.Finding
import com.powerfast.discovery.registry.Registries
import com.powerfast.discovery.util.Redactor

/** Version of the adapter contract below. A change that breaks adapters bumps it (Directive §12.3 versioned interfaces). */
const val ADAPTER_INTERFACE_VERSION = 1

enum class AdapterCategory {
    DOWNLOAD_ENGINE, STREAMING_ENGINE, PROTOCOL_CLIENT, FORMAT_DETECTOR, MANIFEST_ANALYSER, URL_RESOLVER,
    PROCESSING_ENGINE, EXTRACTOR, CLOUD_STORAGE, DRM_RESEARCH, VALIDATOR, PLAYER,
}

enum class AndroidCompatibility { COMPATIBLE, COMPATIBLE_WITH_LIMITATIONS, REQUIRES_NATIVE_LIBRARY, INCOMPATIBLE, UNKNOWN }

/** Who wrote the adapter. Only BUILT_IN adapters see unredacted evidence (Directive §12.3 no unrestricted untrusted plug-ins). */
enum class AdapterTrust { BUILT_IN, FIRST_PARTY, THIRD_PARTY }

data class AdapterDependency(val name: String, val version: String?, val license: String, val bundled: Boolean)

/**
 * Everything Directive §12.2 requires an adapter to declare. Capabilities are separate flags
 * (§13): detect / analyse / download / resume / process / validate / play / export, each with a
 * §22 status. A capability with a working status must name its tests in [testCoverage].
 */
data class AdapterDescriptor(
    val id: String,
    val name: String,
    val version: String,
    val interfaceVersion: Int,
    val category: AdapterCategory,
    /** Format ids this adapter handles, or "*" for any. */
    val supportedFormats: Set<String>,
    /** Protocol ids (protocols.csv) this adapter handles, or "*" for any. */
    val supportedProtocols: Set<String>,
    /** Format categories this adapter must not be selected for even under "*" (e.g. a file downloader for streaming manifests). */
    val unsuitableCategories: Map<String, String> = emptyMap(),
    val detectionMethods: Set<DetectionMethod>,
    val requiredDependencies: List<AdapterDependency>,
    val androidCompatibility: AndroidCompatibility,
    val capabilities: Map<Capability, SupportStatus>,
    val securityRequirements: List<String>,
    val knownLimitations: List<String>,
    val testCoverage: List<String>,
    val trust: AdapterTrust,
) {
    fun status(c: Capability): SupportStatus = capabilities[c] ?: SupportStatus.UNSUPPORTED
}

/**
 * A format/protocol adapter. Only [descriptor] is required; [detect] is an optional hook through
 * which an adapter contributes content findings (it must not do I/O or execute content).
 */
interface Adapter {
    val descriptor: AdapterDescriptor
    fun detect(evidence: ResourceEvidence): List<Finding> = emptyList()
}

sealed class RegistrationResult {
    data class Registered(val id: String, val effectiveCapabilities: Map<Capability, SupportStatus>, val warnings: List<String>) : RegistrationResult()
    data class Rejected(val id: String, val reasons: List<String>) : RegistrationResult()
}

enum class AdapterState { ACTIVE, DEGRADED, DISABLED }

data class AdapterDiagnostic(
    val id: String,
    val version: String,
    val state: AdapterState,
    val effectiveCapabilities: Map<Capability, SupportStatus>,
    val failures: Int,
    val lastFailure: String?,
    val warnings: List<String>,
)

/** Result of engine selection (Directive §13 step 9). */
sealed class EngineSelection {
    data class Selected(val adapterId: String, val status: SupportStatus, val alternatives: List<String>, val notes: List<String>) : EngineSelection()
    /** No adapter can do it; [status] is the honest §22 status of the requested capability for this resource. */
    data class NotAvailable(val status: SupportStatus, val reason: String) : EngineSelection()
    /** An adapter might exist but acquisition is not allowed or not legitimate (DRM, missing authorization). */
    data class Refused(val status: SupportStatus, val reason: String) : EngineSelection()
}

/** Per-capability answer for one identified resource (§13 step 8). */
data class CapabilityAssessment(val capability: Capability, val status: SupportStatus, val adapterId: String?, val reason: String)

/**
 * Registry of adapters: versioned interface check, claim validation, dependency and Android
 * compatibility checks, capability registration, graceful failure (an adapter that throws is
 * recorded and disabled after [maxFailures]) and diagnostics. Thread-safe.
 */
class AdapterRegistry(
    private val registries: Registries = Registries.default(),
    /** Names of external dependencies present in this build. */
    private val availableDependencies: Set<String> = emptySet(),
    private val maxFailures: Int = 3,
) {
    private class Slot(val adapter: Adapter, val effective: Map<Capability, SupportStatus>, val warnings: List<String>, var state: AdapterState) {
        var failures = 0
        var lastFailure: String? = null
    }

    private val slots = LinkedHashMap<String, Slot>()

    @Synchronized
    fun register(adapter: Adapter): RegistrationResult {
        val d = try { adapter.descriptor } catch (ex: RuntimeException) {
            return RegistrationResult.Rejected("?", listOf("descriptor threw ${ex.javaClass.simpleName}"))
        }
        val reasons = ArrayList<String>()
        val warnings = ArrayList<String>()
        if (!ID.matches(d.id)) reasons += "id '${d.id}' must match ${ID.pattern}"
        if (slots.containsKey(d.id)) reasons += "id '${d.id}' already registered"
        if (d.interfaceVersion != ADAPTER_INTERFACE_VERSION) reasons += "adapter interface version ${d.interfaceVersion} is not supported (host: $ADAPTER_INTERFACE_VERSION)"
        if (!VERSION.matches(d.version)) reasons += "version '${d.version}' is not MAJOR.MINOR.PATCH"
        if (d.androidCompatibility == AndroidCompatibility.INCOMPATIBLE) reasons += "adapter declares itself incompatible with Android"
        for (f in d.supportedFormats) if (f != "*" && registries.format(f) == null) reasons += "unknown format id '$f'"
        for (p in d.supportedProtocols) if (p != "*" && registries.protocol(p) == null) reasons += "unknown protocol id '$p'"
        for ((c, s) in d.capabilities) if (s.isWorking && d.testCoverage.isEmpty()) reasons += "capability $c claims '${s.label}' without test coverage (Directive §1 rule 7)"
        if (d.trust == AdapterTrust.THIRD_PARTY) {
            val beyond = d.capabilities.filter { (c, s) -> s.isWorking && c !in setOf(Capability.DETECT, Capability.ANALYSE) }.keys
            if (beyond.isNotEmpty()) reasons += "third-party adapters may only detect/analyse in this host version (asked for $beyond)"
        }
        if (reasons.isNotEmpty()) return RegistrationResult.Rejected(d.id, reasons)

        val missing = d.requiredDependencies.filter { !it.bundled && it.name !in availableDependencies }
        val effective = if (missing.isEmpty()) d.capabilities else d.capabilities.mapValues { (_, s) ->
            if (s.isWorking) SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY else s
        }
        if (missing.isNotEmpty()) warnings += "missing dependencies ${missing.map { it.name }}: working capabilities downgraded to '${SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY.label}'"
        if (d.androidCompatibility == AndroidCompatibility.REQUIRES_NATIVE_LIBRARY) warnings += "needs a native library: check ABI and 16 KB page alignment"
        slots[d.id] = Slot(adapter, effective, warnings, if (missing.isEmpty()) AdapterState.ACTIVE else AdapterState.DEGRADED)
        return RegistrationResult.Registered(d.id, effective, warnings)
    }

    @Synchronized fun unregister(id: String): Boolean = slots.remove(id) != null
    @Synchronized fun adapters(): List<AdapterDescriptor> = slots.values.map { it.adapter.descriptor }
    @Synchronized fun get(id: String): AdapterDescriptor? = slots[id]?.adapter?.descriptor

    @Synchronized
    fun diagnostics(): List<AdapterDiagnostic> = slots.values.map {
        AdapterDiagnostic(it.adapter.descriptor.id, it.adapter.descriptor.version, it.state, it.effective, it.failures, it.lastFailure, it.warnings)
    }

    /**
     * Runs every active adapter's [Adapter.detect] hook. Untrusted adapters see redacted evidence
     * (no cookies, credentials or signed URL secrets). An exception disables nothing else: it is
     * recorded, and the adapter is disabled after [maxFailures] failures.
     */
    fun runDetectors(evidence: ResourceEvidence): List<Finding> {
        val active = synchronized(this) { slots.values.filter { it.state != AdapterState.DISABLED } }
        val out = ArrayList<Finding>()
        for (s in active) {
            val d = s.adapter.descriptor
            if (d.capabilities[Capability.DETECT]?.isWorking != true) continue
            val ev = if (d.trust == AdapterTrust.BUILT_IN) evidence else redacted(evidence)
            try {
                s.adapter.detect(ev).forEach { f ->
                    if (registries.format(f.formatId) != null && f.confidence > 0.0 && f.confidence < 1.0) {
                        out += f.copy(method = DetectionMethod.ADAPTER, detail = "adapter ${d.id}: ${f.detail}")
                    }
                }
            } catch (ex: Exception) {
                synchronized(this) {
                    s.failures++
                    s.lastFailure = "${ex.javaClass.simpleName}: ${Redactor.freeText(ex.message ?: "")}"
                    if (s.failures >= maxFailures) s.state = AdapterState.DISABLED
                }
            }
        }
        return out
    }

    private fun redacted(e: ResourceEvidence) = ResourceEvidence(
        url = e.url?.let { Redactor.url(it) }, redirectChain = e.redirectChain.map { Redactor.url(it) }, httpStatus = e.httpStatus,
        httpProtocol = e.httpProtocol, headers = Redactor.headers(e.headers).filterKeys { !Redactor.isSensitiveHeader(it) },
        headBytes = e.headBytes?.copyOf(), tailBytes = e.tailBytes?.copyOf(), totalSize = e.totalSize, zipEntries = e.zipEntries, source = e.source,
    )

    private fun handles(d: AdapterDescriptor, id: ResourceIdentification): Pair<Boolean, Int> {
        val protocolOk = "*" in d.supportedProtocols || (id.protocol != null && id.protocol.id in d.supportedProtocols)
        if (!protocolOk) return false to 0
        val fmt = id.best?.formatId
        val exact = fmt != null && fmt in d.supportedFormats
        val viaAncestor = fmt != null && registries.ancestors(fmt).any { it in d.supportedFormats }
        val any = "*" in d.supportedFormats
        return (exact || viaAncestor || any) to (if (exact) 3 else if (viaAncestor) 2 else 1)
    }

    /** Selects the adapter for [capability] (default DOWNLOAD) of an identified resource. */
    fun select(id: ResourceIdentification, capability: Capability = Capability.DOWNLOAD): EngineSelection {
        val acquisition = capability in setOf(Capability.DOWNLOAD, Capability.RESUME, Capability.PROCESS, Capability.EXPORT, Capability.PLAY)
        if (acquisition) {
            when (id.protection.primary) {
                ProtectionClass.DRM_PROTECTED -> return EngineSelection.Refused(SupportStatus.PROTECTED_NOT_DOWNLOADABLE,
                    "DRM protected (${id.protection.drmSystems.joinToString { it.name }}): no circumvention (Directive §7.3)")
                ProtectionClass.AUTHENTICATION_REQUIRED -> return EngineSelection.Refused(SupportStatus.REQUIRES_AUTHORIZED_AUTHENTICATION,
                    "the server requires the user's own authorization; retry with the user's authorized session")
                ProtectionClass.REQUIRES_LICENSE -> return EngineSelection.Refused(SupportStatus.REQUIRES_AUTHORIZED_AUTHENTICATION,
                    "a license is required; only the authorized test laboratory (R4) may acquire Clear Key licenses")
                else -> {}
            }
        }
        val signedExpired = id.url?.signed?.expired == true
        if (acquisition && signedExpired) return EngineSelection.Refused(SupportStatus.REQUIRES_AUTHORIZED_AUTHENTICATION,
            "the signed URL has expired; obtain a fresh URL from the authorized source (never re-signed)")

        val active = synchronized(this) { slots.values.filter { it.state != AdapterState.DISABLED }.toList() }
        val ranked = active.mapNotNull { s ->
            val d = s.adapter.descriptor
            val status = s.effective[capability] ?: SupportStatus.UNSUPPORTED
            val (ok, specificity) = handles(d, id)
            if (!ok) return@mapNotNull null
            val category = id.best?.category
            val unsuitable = category?.let { d.unsuitableCategories[it] }
            Triple(s, status, specificity to unsuitable)
        }
        val usable = ranked.filter { it.second.isWorking && it.third.second == null }
            .sortedWith(compareBy<Triple<Slot, SupportStatus, Pair<Int, String?>>> { if (it.second == SupportStatus.FULLY_SUPPORTED) 0 else 1 }
                .thenByDescending { it.third.first }.thenBy { it.first.adapter.descriptor.trust.ordinal })
        if (usable.isNotEmpty()) {
            val notes = ArrayList<String>()
            if (id.verdict == Verdict.UNKNOWN) notes += "resource format is Unknown: bytes are transferred without format validation"
            if (id.url?.signed != null) notes += "signed URL (${id.url.signed.provider}): it may expire during the transfer; resume then needs a fresh URL"
            val f = usable.first()
            return EngineSelection.Selected(f.first.adapter.descriptor.id, f.second, usable.drop(1).map { it.first.adapter.descriptor.id }, notes)
        }
        val unsuitable = ranked.firstOrNull { it.third.second != null && it.second.isWorking }
        if (unsuitable != null) return EngineSelection.NotAvailable(fallbackStatus(id, capability), "adapter ${unsuitable.first.adapter.descriptor.id}: ${unsuitable.third.second}")
        val degraded = ranked.firstOrNull { it.second == SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY }
        if (degraded != null) return EngineSelection.NotAvailable(SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, "adapter ${degraded.first.adapter.descriptor.id} needs a dependency that is not in this build")
        val proto = id.protocol
        val reason = when {
            id.url?.scheme != null && proto == null -> "no adapter: scheme '${id.url.scheme}' is not in the protocol registry"
            proto != null -> "no adapter registered for $capability over ${proto.id} (${proto.knownLimitations})"
            else -> "no adapter registered for $capability of this resource"
        }
        return EngineSelection.NotAvailable(fallbackStatus(id, capability), reason)
    }

    private fun fallbackStatus(id: ResourceIdentification, c: Capability): SupportStatus = when {
        id.verdict == Verdict.UNKNOWN && c == Capability.DETECT -> SupportStatus.UNKNOWN
        c == Capability.DOWNLOAD || c == Capability.RESUME -> {
            val p = id.protocol
            when {
                p != null && p.supportStatus in setOf(SupportStatus.ANALYSIS_ONLY, SupportStatus.DETECTION_ONLY, SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY,
                    SupportStatus.REQUIRES_AUTHORIZED_AUTHENTICATION) -> p.supportStatus
                id.verdict != Verdict.UNKNOWN -> SupportStatus.DETECTION_ONLY
                else -> SupportStatus.UNKNOWN
            }
        }
        id.verdict != Verdict.UNKNOWN -> SupportStatus.DETECTION_ONLY
        else -> SupportStatus.UNKNOWN
    }

    /** §13 capability assessment: one honest status per capability, kept separate. */
    fun capabilities(id: ResourceIdentification): List<CapabilityAssessment> = Capability.entries.map { c ->
        val linkParsed = id.url?.let { it.magnet != null || it.ed2k != null || it.data != null || it.ipfs != null } == true
        if (c == Capability.DETECT && id.verdict == Verdict.UNKNOWN && !linkParsed) {
            return@map CapabilityAssessment(c, SupportStatus.UNKNOWN, null, "identification inconclusive; see the diagnostic report")
        }
        when (val s = select(id, c)) {
            is EngineSelection.Selected -> CapabilityAssessment(c, s.status, s.adapterId, "adapter ${s.adapterId}")
            is EngineSelection.NotAvailable -> CapabilityAssessment(c, s.status, null, s.reason)
            is EngineSelection.Refused -> CapabilityAssessment(c, s.status, null, s.reason)
        }
    }

    companion object {
        private val ID = Regex("^[a-z0-9]+(?:[.-][a-z0-9]+)*$")
        private val VERSION = Regex("^\\d+\\.\\d+\\.\\d+(?:[-+][0-9A-Za-z.-]+)?$")

        /** A registry with the built-in adapters of this repository. */
        fun withBuiltIns(registries: Registries = Registries.default(), availableDependencies: Set<String> = setOf("okhttp")): AdapterRegistry {
            val r = AdapterRegistry(registries, availableDependencies)
            BuiltInAdapters.all().forEach { a ->
                val res = r.register(a)
                check(res is RegistrationResult.Registered) { "built-in adapter rejected: $res" }
            }
            return r
        }
    }
}
