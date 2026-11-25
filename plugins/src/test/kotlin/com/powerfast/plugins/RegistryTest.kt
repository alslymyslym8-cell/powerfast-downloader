package com.powerfast.plugins

import com.powerfast.discovery.adapter.AdapterRegistry
import com.powerfast.discovery.adapter.RegistrationResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RegistryTest {
    private val keys = Fixtures.keyPair()
    private val trust = TrustStore(mapOf("pub1" to keys.public))
    private fun registry(dev: Boolean = false) = PluginRegistry(trust, developerMode = dev)

    @Test
    fun firstInstallNeedsConsentShownFirst() {
        val r = registry()
        val pkg = Fixtures.pkg(Fixtures.manifest(), keys)
        val ask = r.install(pkg, consentGiven = false)
        assertTrue(ask is InstallResult.ConsentRequired)
        assertNull(r.get("org.example.media"))
        assertTrue(r.install(pkg, consentGiven = true) is InstallResult.Installed)
        assertEquals(PluginState.ENABLED, r.get("org.example.media")!!.state)
    }

    @Test
    fun unsignedPackagesNeedDeveloperMode() {
        val pkg = Fixtures.pkg(Fixtures.manifest(), null)
        assertEquals("unsigned", (registry().install(pkg, true) as InstallResult.Refused).code)
        val installed = registry(dev = true).install(pkg, true) as InstallResult.Installed
        assertTrue(installed.plugin.developerInstall)
    }

    @Test
    fun wrongSignatureIsRefusedEvenInDeveloperMode() {
        val other = Fixtures.keyPair()
        val pkg = Fixtures.pkg(Fixtures.manifest(), other)
        assertEquals("bad-signature", (registry(dev = true).install(pkg, true) as InstallResult.Refused).code)
    }

    @Test
    fun pluginsWithCodeAreRefusedWithoutTheSandbox() {
        val pkg = Fixtures.pkg(Fixtures.manifest(kind = "isolated-code", entry = null), keys)
        assertEquals("no-sandbox", (registry().install(pkg, true) as InstallResult.Refused).code)
    }

    @Test
    fun silentUpdateWorksOnlyWhenNothingIsWidened() {
        val r = registry()
        r.install(Fixtures.pkg(Fixtures.manifest(), keys), true)
        assertTrue(r.install(Fixtures.pkg(Fixtures.manifest(version = "1.1.0"), keys), consentGiven = false) is InstallResult.Installed)
        val wider = Fixtures.pkg(Fixtures.manifest(version = "1.2.0", hosts = listOf("https://*.example.org/*", "https://other.net/*")), keys)
        val res = r.install(wider, consentGiven = false)
        assertTrue(res is InstallResult.ConsentRequired)
        assertEquals(listOf("https://other.net/*"), (res as InstallResult.ConsentRequired).delta.newHosts.map { it.raw })
        assertEquals("1.1.0", r.get("org.example.media")!!.manifest.version.toString())
        val moreCaps = Fixtures.pkg(Fixtures.manifest(version = "1.2.0", caps = listOf("extract", "network", "webhook")), keys)
        assertTrue(r.install(moreCaps, consentGiven = false) is InstallResult.ConsentRequired)
    }

    @Test
    fun publisherChangeAndDowngradeNeedTheUser() {
        val r = registry()
        r.install(Fixtures.pkg(Fixtures.manifest(version = "2.0.0"), keys), true)
        assertEquals("downgrade", (r.install(Fixtures.pkg(Fixtures.manifest(version = "1.0.0"), keys), false) as InstallResult.Refused).code)
        val k2 = Fixtures.keyPair(); trust.add("pub2", k2.public)
        assertEquals("publisher-changed", (r.install(Fixtures.pkg(Fixtures.manifest(version = "2.1.0"), k2, "pub2"), false) as InstallResult.Refused).code)
    }

    @Test
    fun pinBlocksUpdatesAndRollbackRestoresThePreviousVersion() {
        val r = registry()
        r.install(Fixtures.pkg(Fixtures.manifest(version = "1.0.0"), keys), true)
        r.install(Fixtures.pkg(Fixtures.manifest(version = "1.1.0"), keys), false)
        assertTrue(r.rollback("org.example.media"))
        assertEquals("1.0.0", r.get("org.example.media")!!.manifest.version.toString())
        assertEquals("pinned", (r.install(Fixtures.pkg(Fixtures.manifest(version = "1.2.0"), keys), true) as InstallResult.Refused).code)
        r.pin("org.example.media", false)
        assertTrue(r.install(Fixtures.pkg(Fixtures.manifest(version = "1.2.0"), keys), false) is InstallResult.Installed)
        assertFalse(registry().rollback("missing"))
    }

    @Test
    fun blacklistBlocksInstallAndInstalledPlugins() {
        val r = registry()
        r.install(Fixtures.pkg(Fixtures.manifest(), keys), true)
        r.blacklist.blockVersion("org.example.media", "1.0.0")
        assertEquals(listOf("org.example.media"), r.applyBlacklist())
        assertEquals(PluginState.BLOCKED, r.get("org.example.media")!!.state)
        assertFalse(r.setEnabled("org.example.media", true))
        assertTrue(r.candidatesFor("https://a.example.org/v", PluginCapability.EXTRACT).isEmpty())
        assertEquals("blocked", (registry().also { it.blacklist.blockId("org.example.media") }.install(Fixtures.pkg(Fixtures.manifest(), keys), true) as InstallResult.Refused).code)
    }

    @Test
    fun revokedPublisherKeyBlocksInstalledPlugins() {
        val r = registry()
        r.install(Fixtures.pkg(Fixtures.manifest(), keys), true)
        trust.revoke("pub1")
        assertEquals(listOf("org.example.media"), r.applyBlacklist())
    }

    @Test
    fun matchingOrderUsesPriorityThenSpecificityAndHonoursAllowDeny() {
        val r = registry()
        r.install(Fixtures.pkg(Fixtures.manifest(id = "org.a.generic", hosts = listOf("https://*.example.org/*")), keys), true)
        r.install(Fixtures.pkg(Fixtures.manifest(id = "org.b.exact", hosts = listOf("https://video.example.org/watch/*")), keys), true)
        r.install(Fixtures.pkg(Fixtures.manifest(id = "org.c.top", hosts = listOf("https://*.example.org/*"), extra = ""","priority":50"""), keys), true)
        val url = "https://video.example.org/watch/1"
        assertEquals(listOf("org.c.top", "org.b.exact", "org.a.generic"), r.candidatesFor(url, PluginCapability.EXTRACT).map { it.manifest.id })
        assertTrue(r.candidatesFor("https://elsewhere.net/x", PluginCapability.EXTRACT).isEmpty())
        assertTrue(r.candidatesFor(url, PluginCapability.WEBHOOK).isEmpty())
        r.setDenyList(listOf("org.c.top"))
        assertEquals(listOf("org.b.exact", "org.a.generic"), r.candidatesFor(url, PluginCapability.EXTRACT).map { it.manifest.id })
        r.setAllowList(listOf("org.a.generic"))
        assertEquals(listOf("org.a.generic"), r.candidatesFor(url, PluginCapability.EXTRACT).map { it.manifest.id })
    }

    @Test
    fun repeatedFailuresMarkAPluginBrokenAndReportsAreRedacted() {
        val r = registry()
        r.install(Fixtures.pkg(Fixtures.manifest(), keys), true)
        repeat(3) { r.recordFailure("org.example.media", "parse-error", "GET https://a.example.org/v?token=SECRETVALUE123 failed") }
        val p = r.get("org.example.media")!!
        assertEquals(PluginState.BROKEN, p.state)
        assertEquals("parse-error", p.brokenReason)
        val text = r.defectReportText("org.example.media")
        assertFalse(text.contains("SECRETVALUE123"))
        assertTrue(text.contains("parse-error"))
        assertTrue(r.setEnabled("org.example.media", true))
        assertEquals(0, r.get("org.example.media")!!.failures)
    }

    @Test
    fun settingsAreValidatedAndSecretsAreNotExported() {
        val r = registry()
        val extra = ""","settings":[{"key":"limit","type":"int","min":1,"max":10,"default":"3"},{"key":"mode","type":"choice","choices":["a","b"]},{"key":"apiToken","type":"secret"}]"""
        r.install(Fixtures.pkg(Fixtures.manifest(caps = listOf("extract", "network", "settings"), extra = extra), keys), true)
        val id = "org.example.media"
        assertEquals("3", r.setting(id, "limit"))
        assertNotNull(r.setSetting(id, "limit", "11"))
        assertNotNull(r.setSetting(id, "limit", "x"))
        assertNull(r.setSetting(id, "limit", "7"))
        assertNotNull(r.setSetting(id, "mode", "c"))
        assertNotNull(r.setSetting(id, "nope", "c"))
        assertNull(r.setSetting(id, "apiToken", "tok-12345"))
        assertEquals("7", r.setting(id, "limit"))
        val state = r.exportState()
        assertFalse(state.contains("tok-12345"))
        assertTrue(state.contains("\"limit\""))
    }

    @Test
    fun uninstallRevokesEveryGrant() {
        val r = registry()
        r.install(Fixtures.pkg(Fixtures.manifest(), keys), true)
        assertTrue(r.grants.grantedHosts("org.example.media").isNotEmpty())
        assertTrue(r.uninstall("org.example.media"))
        assertTrue(r.grants.grantedHosts("org.example.media").isEmpty())
    }

    @Test
    fun pluginRegistersInDiscoveryAsThirdPartyAnalyser() {
        val r = registry()
        val p = (r.install(Fixtures.pkg(Fixtures.manifest(), keys), true) as InstallResult.Installed).plugin
        val adapters = AdapterRegistry.withBuiltIns()
        val res = AdapterBridge.register(p, adapters)
        assertTrue(res is RegistrationResult.Registered, res.toString())
        assertNotNull(adapters.get("plugin.org.example.media"))
    }
}
