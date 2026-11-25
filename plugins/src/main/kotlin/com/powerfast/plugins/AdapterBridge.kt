package com.powerfast.plugins

import com.powerfast.discovery.Capability
import com.powerfast.discovery.DetectionMethod
import com.powerfast.discovery.SupportStatus
import com.powerfast.discovery.adapter.ADAPTER_INTERFACE_VERSION
import com.powerfast.discovery.adapter.Adapter
import com.powerfast.discovery.adapter.AdapterCategory
import com.powerfast.discovery.adapter.AdapterDescriptor
import com.powerfast.discovery.adapter.AdapterRegistry
import com.powerfast.discovery.adapter.AdapterTrust
import com.powerfast.discovery.adapter.AndroidCompatibility
import com.powerfast.discovery.adapter.RegistrationResult

/**
 * Makes an installed plug-in visible in :discovery's [AdapterRegistry], so capability answers and
 * diagnostics have one source. A third-party plug-in is registered with trust THIRD_PARTY: the
 * registry gives it redacted evidence only and accepts no claim beyond detect/analyse.
 */
object AdapterBridge {
    fun descriptor(p: InstalledPlugin, testCoverage: List<String> = listOf("plugins: declarative interpreter tests")): AdapterDescriptor {
        val m = p.manifest
        val caps = LinkedHashMap<Capability, SupportStatus>()
        if (PluginCapability.DETECT in m.capabilities) caps[Capability.DETECT] = SupportStatus.PARTIALLY_SUPPORTED
        if (PluginCapability.EXTRACT in m.capabilities) caps[Capability.ANALYSE] = SupportStatus.PARTIALLY_SUPPORTED
        return AdapterDescriptor(
            id = "plugin." + m.id.replace('_', '-'),
            name = m.name("en"),
            version = "${m.version.major}.${m.version.minor}.${m.version.patch}",
            interfaceVersion = ADAPTER_INTERFACE_VERSION,
            category = if (m.kind == PluginKind.DECLARATIVE_EXTRACTOR) AdapterCategory.EXTRACTOR else AdapterCategory.FORMAT_DETECTOR,
            supportedFormats = setOf("*"),
            supportedProtocols = setOf("https"),
            detectionMethods = setOf(DetectionMethod.ADAPTER),
            requiredDependencies = emptyList(),
            androidCompatibility = AndroidCompatibility.COMPATIBLE,
            capabilities = caps,
            securityRequirements = listOf("data-only plug-in interpreted by the host", "host permissions: " + m.hostPermissions.joinToString { it.raw }),
            knownLimitations = listOf("publicly accessible, unprotected media only"),
            testCoverage = testCoverage,
            trust = AdapterTrust.THIRD_PARTY,
        )
    }

    fun register(p: InstalledPlugin, registry: AdapterRegistry): RegistrationResult {
        val d = descriptor(p)
        registry.unregister(d.id)
        return registry.register(object : Adapter { override val descriptor = d })
    }
}
