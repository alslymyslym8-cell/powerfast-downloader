package com.powerfast.discovery

import com.powerfast.discovery.Fixtures.h
import com.powerfast.discovery.Fixtures.hex
import com.powerfast.discovery.Fixtures.utf8
import com.powerfast.discovery.adapter.ADAPTER_INTERFACE_VERSION
import com.powerfast.discovery.adapter.Adapter
import com.powerfast.discovery.adapter.AdapterCategory
import com.powerfast.discovery.adapter.AdapterDependency
import com.powerfast.discovery.adapter.AdapterDescriptor
import com.powerfast.discovery.adapter.AdapterRegistry
import com.powerfast.discovery.adapter.AdapterState
import com.powerfast.discovery.adapter.AdapterTrust
import com.powerfast.discovery.adapter.AndroidCompatibility
import com.powerfast.discovery.adapter.BuiltInAdapters
import com.powerfast.discovery.adapter.EngineSelection
import com.powerfast.discovery.adapter.RegistrationResult
import com.powerfast.discovery.detect.Finding
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class AdapterRegistryTest {
    private val reg = Fixtures.registries
    private val png = hex("89504E470D0A1A0A0000000D49484452")

    private fun desc(
        id: String = "test.adapter", version: String = "1.0.0", iface: Int = ADAPTER_INTERFACE_VERSION,
        caps: Map<Capability, SupportStatus> = mapOf(Capability.DETECT to SupportStatus.PARTIALLY_SUPPORTED),
        tests: List<String> = listOf("SomeTest"), trust: AdapterTrust = AdapterTrust.FIRST_PARTY,
        deps: List<AdapterDependency> = emptyList(), android: AndroidCompatibility = AndroidCompatibility.COMPATIBLE,
        formats: Set<String> = setOf("*"), protocols: Set<String> = setOf("*"),
    ) = AdapterDescriptor(id, "Test", version, iface, AdapterCategory.FORMAT_DETECTOR, formats, protocols, emptyMap(), emptySet(), deps, android, caps,
        emptyList(), emptyList(), tests, trust)

    private class A(override val descriptor: AdapterDescriptor, val onDetect: (ResourceEvidence) -> List<Finding> = { emptyList() }) : Adapter {
        override fun detect(evidence: ResourceEvidence) = onDetect(evidence)
    }

    @Test fun builtInsRegisterAndAreHonest() {
        val r = AdapterRegistry.withBuiltIns(reg)
        assertEquals(listOf("core.http-segmented", "discovery.identifier", "discovery.manifest-inspector", "discovery.url-resolver"), r.adapters().map { it.id })
        for (d in r.adapters()) {
            assertEquals(AdapterTrust.BUILT_IN, d.trust)
            for ((c, s) in d.capabilities) if (s.isWorking) assertTrue(d.testCoverage.isNotEmpty(), "${d.id} $c")
            assertEquals(SupportStatus.UNSUPPORTED, d.status(Capability.PLAY), d.id)
            assertEquals(SupportStatus.UNSUPPORTED, d.status(Capability.EXPORT), d.id)
            assertEquals(SupportStatus.UNSUPPORTED, d.status(Capability.PROCESS), d.id)
        }
        val http = r.get("core.http-segmented")!!
        assertEquals(SupportStatus.PARTIALLY_SUPPORTED, http.status(Capability.DOWNLOAD))
        assertEquals(SupportStatus.PARTIALLY_SUPPORTED, http.status(Capability.RESUME))
        assertEquals(SupportStatus.UNSUPPORTED, http.status(Capability.DETECT), "download engine does not detect")
        assertEquals(SupportStatus.UNSUPPORTED, r.get("discovery.identifier")!!.status(Capability.DOWNLOAD), "detector does not download")
        assertTrue(r.diagnostics().all { it.state == AdapterState.ACTIVE })
        assertEquals(4, BuiltInAdapters.all().size)
    }

    @Test fun registrationChecks() {
        val r = AdapterRegistry(reg)
        assertTrue(r.register(A(desc())) is RegistrationResult.Registered)
        fun rejected(d: AdapterDescriptor, why: String) {
            val res = r.register(A(d))
            assertTrue(res is RegistrationResult.Rejected, "$why: $res")
            assertTrue((res as RegistrationResult.Rejected).reasons.any { it.contains(why) }, "${res.reasons}")
        }
        rejected(desc(), "already registered")
        rejected(desc(id = "Bad ID!"), "must match")
        rejected(desc(id = "v2", iface = ADAPTER_INTERFACE_VERSION + 1), "interface version")
        rejected(desc(id = "v3", version = "one"), "MAJOR.MINOR.PATCH")
        rejected(desc(id = "v4", android = AndroidCompatibility.INCOMPATIBLE), "incompatible with Android")
        rejected(desc(id = "v5", tests = emptyList()), "without test coverage")
        rejected(desc(id = "v6", formats = setOf("no-such-format")), "unknown format")
        rejected(desc(id = "v7", protocols = setOf("carrier-pigeon")), "unknown protocol")
        rejected(desc(id = "v8", trust = AdapterTrust.THIRD_PARTY, caps = mapOf(Capability.DOWNLOAD to SupportStatus.PARTIALLY_SUPPORTED)), "third-party")
        val throwing = object : Adapter { override val descriptor: AdapterDescriptor get() = throw IllegalStateException("x") }
        assertTrue(r.register(throwing) is RegistrationResult.Rejected)
        assertTrue(r.register(A(desc(id = "v9", caps = mapOf(Capability.DETECT to SupportStatus.DETECTION_ONLY), tests = emptyList()))) is RegistrationResult.Registered,
            "non-working statuses need no tests")
        assertTrue(r.unregister("v9")); assertFalse(r.unregister("v9"))
    }

    @Test fun missingDependencyDowngrades() {
        val r = AdapterRegistry(reg, availableDependencies = emptySet())
        val res = r.register(A(desc(id = "needs.lib", deps = listOf(AdapterDependency("libfoo", "1.0", "MIT", bundled = false)),
            caps = mapOf(Capability.DETECT to SupportStatus.FULLY_SUPPORTED))))
        res as RegistrationResult.Registered
        assertEquals(SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, res.effectiveCapabilities[Capability.DETECT])
        assertEquals(AdapterState.DEGRADED, r.diagnostics().single().state)
        val ok = AdapterRegistry(reg, availableDependencies = setOf("libfoo"))
        val res2 = ok.register(A(desc(id = "needs.lib", deps = listOf(AdapterDependency("libfoo", "1.0", "MIT", bundled = false)),
            caps = mapOf(Capability.DETECT to SupportStatus.FULLY_SUPPORTED)))) as RegistrationResult.Registered
        assertEquals(SupportStatus.FULLY_SUPPORTED, res2.effectiveCapabilities[Capability.DETECT])
        val noOkHttp = AdapterRegistry(reg, availableDependencies = emptySet()).also { it.register(BuiltInAdapters.coreHttpSegmented) }
        val id = Fixtures.identify(png, url = "https://example.org/a.png")
        val sel = noOkHttp.select(id)
        assertTrue(sel is EngineSelection.NotAvailable && sel.status == SupportStatus.REQUIRES_EXTERNAL_DEPENDENCY, sel.toString())
    }

    @Test fun gracefulFailureAndDisable() {
        val r = AdapterRegistry(reg, maxFailures = 3)
        r.register(A(desc(id = "flaky")) { throw IllegalStateException("boom token=SECRET") })
        val e = ResourceEvidence(headBytes = png)
        repeat(3) { assertTrue(r.runDetectors(e).isEmpty()) }
        val d = r.diagnostics().single()
        assertEquals(3, d.failures); assertEquals(AdapterState.DISABLED, d.state)
        assertFalse(d.lastFailure!!.contains("SECRET"), "failure messages are redacted")
    }

    @Test fun adapterFindingsJoinTheIdentification() {
        val r = AdapterRegistry(reg)
        r.register(A(desc(id = "pak.detector", formats = setOf("quake-pak"))) { listOf(Finding("quake-pak", 0.9, DetectionMethod.MAGIC_BYTES, "directory check"), Finding("nope", 0.9, DetectionMethod.ADAPTER, "x"), Finding("png", 1.0, DetectionMethod.ADAPTER, "bad confidence")) })
        val e = ResourceEvidence(headBytes = Fixtures.ascii("PACK") + ByteArray(8))
        val f = r.runDetectors(e)
        assertEquals(1, f.size)
        assertEquals(DetectionMethod.ADAPTER, f[0].method); assertTrue(f[0].detail.startsWith("adapter pak.detector"))
        val id = Fixtures.identifier.identify(e, f)
        assertEquals("quake-pak", id.formatId)
    }

    @Test fun untrustedAdaptersSeeRedactedEvidence() {
        var seen: ResourceEvidence? = null
        val r = AdapterRegistry(reg)
        r.register(A(desc(id = "third.party", trust = AdapterTrust.THIRD_PARTY)) { seen = it; emptyList() })
        r.runDetectors(ResourceEvidence(url = "https://u:p@h/x?token=T0K", headers = h("Cookie" to "sid=1", "Content-Type" to "video/mp4"), headBytes = png))
        val s = seen!!
        assertFalse(s.url!!.contains("T0K")); assertFalse(s.url!!.contains("u:p"))
        assertFalse(s.headers.keys.any { it.equals("cookie", true) })
        assertEquals(listOf("video/mp4"), s.headers["Content-Type"])
        var builtInSaw: ResourceEvidence? = null
        val r2 = AdapterRegistry(reg)
        r2.register(A(desc(id = "builtin.x", trust = AdapterTrust.BUILT_IN)) { builtInSaw = it; emptyList() })
        val ev = ResourceEvidence(url = "https://h/x?token=T0K", headBytes = png)
        r2.runDetectors(ev)
        assertTrue(builtInSaw === ev)
    }

    @Test fun engineSelectionForPlainFiles() {
        val r = AdapterRegistry.withBuiltIns(reg)
        val id = Fixtures.identify(png, url = "https://example.org/a.png")
        val s = r.select(id) as EngineSelection.Selected
        assertEquals("core.http-segmented", s.adapterId); assertEquals(SupportStatus.PARTIALLY_SUPPORTED, s.status)
        val unknown = Fixtures.identify(Fixtures.noise(4096), url = "https://example.org/blob", whole = false)
        val su = r.select(unknown) as EngineSelection.Selected
        assertTrue(su.notes.any { it.contains("without format validation") })
        val ftp = Fixtures.identifier.identify(ResourceEvidence(url = "ftp://ftp.example.org/a.iso"))
        val sf = r.select(ftp) as EngineSelection.NotAvailable
        assertEquals(SupportStatus.DETECTION_ONLY, sf.status); assertTrue(sf.reason.contains("ftp"))
    }

    @Test fun engineSelectionForManifestsAndLinks() {
        val r = AdapterRegistry.withBuiltIns(reg)
        val hls = Fixtures.identify(utf8("#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1\nv.m3u8\n"), url = "https://example.org/m.m3u8")
        val s = r.select(hls) as EngineSelection.NotAvailable
        assertEquals(SupportStatus.DETECTION_ONLY, s.status); assertTrue(s.reason.contains("streaming engine is R1b"))
        val analyse = r.select(hls, Capability.ANALYSE) as EngineSelection.Selected
        assertEquals("discovery.manifest-inspector", analyse.adapterId)
        val magnet = Fixtures.identifier.identify(ResourceEvidence(url = "magnet:?xt=urn:btih:${"b".repeat(40)}"))
        val sm = r.select(magnet) as EngineSelection.NotAvailable
        assertEquals(SupportStatus.ANALYSIS_ONLY, sm.status)
        assertEquals("discovery.url-resolver", (r.select(magnet, Capability.ANALYSE) as EngineSelection.Selected).adapterId)
        val unknownScheme = Fixtures.identifier.identify(ResourceEvidence(url = "zzz://x/y"))
        assertTrue((r.select(unknownScheme) as EngineSelection.NotAvailable).reason.contains("not in the protocol registry"))
        val rtsp = Fixtures.identifier.identify(ResourceEvidence(url = "rtsp://cam/x"))
        assertEquals(SupportStatus.DETECTION_ONLY, (r.select(rtsp) as EngineSelection.NotAvailable).status)
    }

    @Test fun selectionRefusesProtectedAndUnauthorized() {
        val r = AdapterRegistry.withBuiltIns(reg)
        val drm = Fixtures.identify(utf8("<MPD type=\"static\"><ContentProtection schemeIdUri=\"urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed\"/></MPD>"), url = "https://x/a.mpd")
        val s = r.select(drm) as EngineSelection.Refused
        assertEquals(SupportStatus.PROTECTED_NOT_DOWNLOADABLE, s.status); assertTrue(s.reason.contains("Widevine"))
        assertTrue(r.select(drm, Capability.DETECT) is EngineSelection.Selected, "detection of DRM content is allowed")
        val auth = Fixtures.identify(utf8("<html>login</html>"), url = "https://x/a.zip", status = 401)
        assertEquals(SupportStatus.REQUIRES_AUTHORIZED_AUTHENTICATION, (r.select(auth) as EngineSelection.Refused).status)
        val ck = Fixtures.identify(utf8("<MPD type=\"static\"><ContentProtection schemeIdUri=\"urn:uuid:e2719d58-a985-b3c9-781a-b030af78d30e\"/></MPD>"))
        assertTrue(r.select(ck) is EngineSelection.Refused)
        val ident = ResourceIdentifier(reg, com.powerfast.discovery.url.UrlResolver(reg) { Instant.parse("2026-11-19T00:00:00Z") })
        val expired = ident.identify(ResourceEvidence(url = "https://d1.cloudfront.net/f.zip?Expires=1600000000&Signature=x&Key-Pair-Id=K", headBytes = Fixtures.zipOf("a")))
        val se = r.select(expired) as EngineSelection.Refused
        assertTrue(se.reason.contains("expired"))
        val valid = ident.identify(ResourceEvidence(url = "https://d1.cloudfront.net/f.zip?Expires=1900000000&Signature=x&Key-Pair-Id=K", headBytes = Fixtures.zipOf("a")))
        assertTrue((r.select(valid) as EngineSelection.Selected).notes.any { it.contains("may expire") })
    }

    @Test fun capabilityAssessmentKeepsCapabilitiesSeparate() {
        val r = AdapterRegistry.withBuiltIns(reg)
        val caps = r.capabilities(Fixtures.identify(png, url = "https://example.org/a.png")).associateBy { it.capability }
        assertEquals(Capability.entries.toSet(), caps.keys)
        assertEquals(SupportStatus.PARTIALLY_SUPPORTED, caps.getValue(Capability.DETECT).status)
        assertEquals("discovery.identifier", caps.getValue(Capability.DETECT).adapterId)
        assertEquals(SupportStatus.PARTIALLY_SUPPORTED, caps.getValue(Capability.DOWNLOAD).status)
        assertEquals(SupportStatus.PARTIALLY_SUPPORTED, caps.getValue(Capability.RESUME).status)
        for (c in listOf(Capability.PROCESS, Capability.VALIDATE, Capability.PLAY, Capability.EXPORT, Capability.ANALYSE)) {
            assertEquals(SupportStatus.DETECTION_ONLY, caps.getValue(c).status, "$c")
            assertNull(caps.getValue(c).adapterId)
        }
        val unknown = r.capabilities(Fixtures.identify(Fixtures.noise(2048), whole = false)).associateBy { it.capability }
        assertEquals(SupportStatus.UNKNOWN, unknown.getValue(Capability.DETECT).status)
        val drm = r.capabilities(Fixtures.identify(utf8("#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXT-X-KEY:METHOD=SAMPLE-AES,KEYFORMAT=\"com.apple.streamingkeydelivery\",URI=\"skd://x\"\n#EXTINF:6,\na.ts\n"))).associateBy { it.capability }
        assertEquals(SupportStatus.PROTECTED_NOT_DOWNLOADABLE, drm.getValue(Capability.DOWNLOAD).status)
        assertEquals(SupportStatus.PROTECTED_NOT_DOWNLOADABLE, drm.getValue(Capability.PLAY).status)
        assertEquals(SupportStatus.PARTIALLY_SUPPORTED, drm.getValue(Capability.ANALYSE).status)
    }
}
