package com.powerfast.protocols

import com.powerfast.discovery.Capability
import com.powerfast.discovery.DiscoveryEngine
import com.powerfast.discovery.ResourceEvidence
import com.powerfast.discovery.SupportStatus
import com.powerfast.discovery.adapter.AdapterRegistry
import com.powerfast.discovery.adapter.EngineSelection
import com.powerfast.discovery.adapter.RegistrationResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ProtocolAdaptersTest {
    private fun registry() = AdapterRegistry.withBuiltIns().also { r ->
        val results = ProtocolAdapters.registerAll(r)
        assertTrue(results.all { it is RegistrationResult.Registered }, results.toString())
        assertTrue(results.all { (it as RegistrationResult.Registered).warnings.isEmpty() }, results.toString())
    }

    @Test fun adaptersRegisterAndNoneClaimsMoreThanPartiallySupported() {
        registry()
        for (a in ProtocolAdapters.all()) {
            val d = a.descriptor
            assertFalse(d.capabilities.values.any { it == SupportStatus.FULLY_SUPPORTED }, "${d.id}: JVM tests cap the status at Partially Supported (D-107)")
            assertTrue(d.testCoverage.isNotEmpty() && d.knownLimitations.isNotEmpty() && d.securityRequirements.isNotEmpty(), d.id)
        }
        assertEquals(SupportStatus.UNSUPPORTED, ProtocolAdapters.scp.descriptor.status(Capability.RESUME))
    }

    @Test fun discoverySelectsTheProtocolEngineByScheme() {
        val engine = DiscoveryEngine(adapters = registry())
        val expected = mapOf(
            "ftp://ftp.example.org/pub/file.iso" to "protocols.ftp",
            "ftps://ftp.example.org/pub/file.iso" to "protocols.ftp",
            "ftpes://ftp.example.org/pub/file.iso" to "protocols.ftp",
            "sftp://host.example.org/home/u/file.iso" to "protocols.sftp",
            "scp://host.example.org/home/u/file.iso" to "protocols.scp",
            "davs://dav.example.org/files/file.iso" to "protocols.webdav",
            "webdav://dav.example.org/files/file.iso" to "protocols.webdav",
        )
        for ((url, adapter) in expected) {
            val sel = engine.discover(ResourceEvidence(url = url)).download
            assertTrue(sel is EngineSelection.Selected, "$url: $sel")
            sel as EngineSelection.Selected
            assertEquals(adapter, sel.adapterId, url)
            assertEquals(SupportStatus.PARTIALLY_SUPPORTED, sel.status, url)
        }
        // http(s) stays with :core's engine; a protocol without an engine stays honestly unavailable.
        assertEquals("core.http-segmented", (engine.discover(ResourceEvidence(url = "https://example.org/file.iso")).download as EngineSelection.Selected).adapterId)
        assertTrue(engine.discover(ResourceEvidence(url = "smb://nas.example.org/share/file.iso")).download is EngineSelection.NotAvailable)
        assertTrue(engine.discover(ResourceEvidence(url = "rsync://host.example.org/mod/file.iso")).download is EngineSelection.NotAvailable)
    }

    @Test fun targetsParseAndRedact() {
        val t = RemoteTarget.parse("SFTP://bob:p%40ss@Example.org:2222/dir/a%20b.txt")
        assertEquals("sftp", t.scheme)
        assertEquals(2222, t.port)
        assertEquals("/dir/a b.txt", t.path)
        assertEquals("a b.txt", t.fileName)
        assertEquals("sftp://Example.org:2222/dir/a%20b.txt", t.redactedUrl)
        assertEquals("p@ss", String((t.embeddedCredentials as Credentials.Password).password()))
        assertEquals(990, RemoteTarget.parse("ftps://h/x").port)
        assertEquals("/x", RemoteTarget.parse("ftp://h/x;type=i").path)
        assertEquals("ftp://[::1]/x", RemoteTarget.parse("ftp://[::1]/x").redactedUrl)
        val secret = Credentials.Password("u", "pw".toCharArray())
        secret.wipe()
        assertEquals("\u0000\u0000", String(secret.password()))
    }
}
