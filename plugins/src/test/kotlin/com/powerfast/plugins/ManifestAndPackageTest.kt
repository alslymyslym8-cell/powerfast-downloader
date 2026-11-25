package com.powerfast.plugins

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream

class ManifestAndPackageTest {
    @Test
    fun validManifestParsesAndSummarisesPermissions() {
        val m = ManifestParser.parse(Fixtures.manifest(extra = ""","retryCount":4,"priority":10,"settings":[{"key":"quality","type":"choice","choices":["hd","sd"],"default":"hd"}]""",
            caps = listOf("extract", "network", "settings")))
        assertEquals("org.example.media", m.id)
        assertEquals("مثال", m.name("ar"))
        assertEquals(SemVer(1, 0, 0), m.version)
        assertEquals(4, m.retryCount)
        assertEquals(10, m.priority)
        assertTrue(m.permissionSummary().any { it.contains("https://*.example.org/*") })
    }

    @Test
    fun manifestProblemsAreAllReported() {
        val e = assertThrows(ManifestException::class.java) {
            ManifestParser.parse("""{"id":"Bad Id","name":"x","version":"1","apiVersion":99,"kind":"native","capabilities":["root"],"hostPermissions":["*://*/*"]}""")
        }
        assertTrue(e.problems.size >= 5, e.problems.toString())
    }

    @Test
    fun networkWithoutHostPermissionIsRefused() {
        assertThrows(ManifestException::class.java) { ManifestParser.parse(Fixtures.manifest(hosts = emptyList())) }
    }

    @Test
    fun httpHostsNeedDeveloperMode() {
        assertThrows(ManifestException::class.java) { ManifestParser.parse(Fixtures.manifest(hosts = listOf("http://dev.example.org/*"))) }
        ManifestParser.parse(Fixtures.manifest(hosts = listOf("http://dev.example.org/*")), developerMode = true)
    }

    @Test
    fun secretSettingsCannotShipDefaults() {
        assertThrows(ManifestException::class.java) {
            ManifestParser.parse(Fixtures.manifest(caps = listOf("extract", "settings"), extra = ""","settings":[{"key":"apiToken","type":"secret","default":"abc"}]"""))
        }
    }

    @Test
    fun hostPatternMatchingIsStrict() {
        val p = (HostPattern.parse("https://*.example.org/media/*") as HostPattern.Parsed.Ok).pattern
        assertTrue(p.matches("https://cdn.example.org/media/a.mp4"))
        assertTrue(p.matches("https://example.org/media/"))
        assertFalse(p.matches("https://example.org/other/a.mp4"))
        assertFalse(p.matches("http://cdn.example.org/media/a.mp4"))
        assertFalse(p.matches("https://evilexample.org/media/a"))
        assertFalse(p.matches("https://example.org.evil.com/media/a"))
        assertFalse(p.matches("https://user:pw@example.org/media/a"))
        assertFalse(p.matches("https://example.org:8443/media/a"))
        assertFalse(p.matches("https://example.org/media/../secret"))
        val exact = (HostPattern.parse("https://example.org") as HostPattern.Parsed.Ok).pattern
        assertTrue(exact.matches("https://example.org/x"))
        assertFalse(exact.matches("https://a.example.org/x"))
    }

    @Test
    fun broadOrLocalHostPatternsAreRefused() {
        for (bad in listOf("*://*/*", "https://*/*", "https://*.com/*", "https://192.168.1.1/*", "https://localhost/*", "file:///sdcard/*", "https://example.org/a")) {
            assertTrue(HostPattern.parse(bad) is HostPattern.Parsed.Bad, bad)
        }
    }

    @Test
    fun coverageDetectsWidening() {
        fun p(s: String) = (HostPattern.parse(s) as HostPattern.Parsed.Ok).pattern
        assertTrue(p("https://a.example.org/x/*").isCoveredBy(p("https://*.example.org/*")))
        assertFalse(p("https://*.example.org/*").isCoveredBy(p("https://a.example.org/*")))
        assertFalse(p("https://example.org/*").isCoveredBy(p("https://example.org/media/*")))
    }

    @Test
    fun semVerOrdersPreReleasesBeforeReleases() {
        assertTrue(SemVer.parse("1.2.3-beta.2")!! < SemVer.parse("1.2.3")!!)
        assertTrue(SemVer.parse("1.2.3-beta.2")!! < SemVer.parse("1.2.3-beta.10")!!)
        assertTrue(SemVer.parse("1.10.0")!! > SemVer.parse("1.9.9")!!)
        assertEquals(null, SemVer.parse("1.2"))
    }

    @Test
    fun signedPackageVerifiesAndTamperingIsDetected() {
        val keys = Fixtures.keyPair()
        val trust = TrustStore(mapOf("pub1" to keys.public))
        val pkg = Fixtures.pkg(Fixtures.manifest(), keys)
        assertEquals(Verification.Verified("pub1"), PackageVerifier.verify(pkg, trust))
        val tampered = PluginPackage(pkg.files + ("extractor.json" to "{\"x\":1}".toByteArray()), pkg.signature)
        assertTrue(PackageVerifier.verify(tampered, trust) is Verification.Invalid)
        val added = PluginPackage(pkg.files + ("extra.json" to "{}".toByteArray()), pkg.signature)
        assertTrue(PackageVerifier.verify(added, trust) is Verification.Invalid)
        assertTrue(PackageVerifier.verify(pkg, TrustStore()) is Verification.Invalid)
        trust.revoke("pub1")
        assertTrue(PackageVerifier.verify(pkg, trust) is Verification.Invalid)
        assertEquals(Verification.Unsigned, PackageVerifier.verify(Fixtures.pkg(Fixtures.manifest(), null), trust))
    }

    @Test
    fun packagesCannotCarryCodeOrEscapeTheirFolder() {
        for (name in listOf("classes.dex", "lib/arm64-v8a/libx.so", "plugin.jar", "main.js", "run.sh", "a.apk", "../evil.json", "/abs.json", "a/../../b.json", "x.class", "page.html")) {
            val zip = Fixtures.zip(mapOf("manifest.json" to Fixtures.manifest().toByteArray(), name to byteArrayOf(1)))
            val e = assertThrows(PackageException::class.java) { PluginPackage.read(ByteArrayInputStream(zip)) }
            assertEquals("unsafe-entry", e.code, name)
        }
    }

    @Test
    fun oversizedOrManifestLessPackagesAreRefused() {
        val big = Fixtures.zip(mapOf("manifest.json" to Fixtures.manifest().toByteArray(), "data.json" to ByteArray(PluginPackage.MAX_ENTRY_BYTES + 1)))
        assertEquals("too-large", assertThrows(PackageException::class.java) { PluginPackage.read(ByteArrayInputStream(big)) }.code)
        val none = Fixtures.zip(mapOf("data.json" to "{}".toByteArray()))
        assertEquals("no-manifest", assertThrows(PackageException::class.java) { PluginPackage.read(ByteArrayInputStream(none)) }.code)
    }
}
