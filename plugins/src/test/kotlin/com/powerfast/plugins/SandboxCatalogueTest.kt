package com.powerfast.plugins

import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.sandbox.Broker
import com.powerfast.plugins.sandbox.BrokerFrames
import com.powerfast.plugins.sandbox.Runtime
import com.powerfast.plugins.sandbox.SandboxPolicy
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.util.Base64

class SandboxCatalogueTest {
    private val keys = Fixtures.keyPair()
    private val trust = TrustStore(mapOf("pub1" to keys.public, "catalogue" to keys.public))

    @Test
    fun codeNeverRunsInTheHostProcess() {
        val data = ManifestParser.parse(Fixtures.manifest())
        val code = ManifestParser.parse(Fixtures.manifest(kind = "isolated-code", entry = null))
        assertEquals(Runtime.HOST_INTERPRETER, SandboxPolicy.runtimeFor(data, false))
        assertEquals(Runtime.REFUSED, SandboxPolicy.runtimeFor(code, false))
        assertEquals(Runtime.ISOLATED_PROCESS, SandboxPolicy.runtimeFor(code, true))
    }

    @Test
    fun framesRoundTripAndRejectBadLengths() {
        val out = ByteArrayOutputStream()
        BrokerFrames.write(out, mapOf("op" to "fetch", "url" to "https://a.example.org/x"))
        BrokerFrames.write(out, mapOf("op" to "log", "message" to "مرحبا"))
        val input = ByteArrayInputStream(out.toByteArray())
        assertEquals("fetch", BrokerFrames.read(input)!!["op"])
        assertEquals("مرحبا", BrokerFrames.read(input)!!["message"])
        assertNull(BrokerFrames.read(input))
        assertThrows(IOException::class.java) { BrokerFrames.read(ByteArrayInputStream(byteArrayOf(0x7f, 0, 0, 0, 1))) }
        assertThrows(IOException::class.java) { BrokerFrames.read(ByteArrayInputStream(byteArrayOf(0, 0, 0, 2, 0x5b, 0x5d))) }
    }

    private fun broker(http: FakeHttp, caps: List<String> = listOf("extract", "network"), now: () -> Long = { 0 }, perMinute: Int = 60): Broker {
        val m = ManifestParser.parse(Fixtures.manifest(caps = caps))
        val grants = GrantStore()
        grants.grant(m.id, m.hostPermissions, m.capabilities)
        return Broker(m, grants, http, maxRequestsPerMinute = perMinute, clock = now)
    }

    @Test
    fun brokerFetchesOnlyGrantedHostsAndStripsCredentials() {
        val http = FakeHttp { HttpResponse(200, mapOf("Content-Type" to listOf("text/html"), "Set-Cookie" to listOf("sid=1")), "<html>".toByteArray()) }
        val b = broker(http)
        val ok = b.handle(mapOf("op" to "fetch", "url" to "https://www.example.org/page",
            "headers" to mapOf("Accept" to "text/html", "Cookie" to "sid=steal", "Authorization" to "Bearer x", "X-Api-Key" to "k")))
        assertEquals(true, ok["ok"])
        assertEquals(setOf("Accept"), http.requests[0].headers.keys)
        assertFalse((ok["headers"] as Map<*, *>).containsKey("set-cookie"))
        assertEquals("no-host-permission", b.handle(mapOf("op" to "fetch", "url" to "https://other.net/page"))["error"])
        assertEquals("refused", b.handle(mapOf("op" to "fetch", "url" to "http://www.example.org/page"))["error"])
        assertEquals("refused", b.handle(mapOf("op" to "fetch", "url" to "https://127.0.0.1/"))["error"])
        assertEquals("method-not-allowed", b.handle(mapOf("op" to "fetch", "url" to "https://www.example.org/page", "method" to "POST"))["error"])
        assertEquals("unknown-op", b.handle(mapOf("op" to "readFile", "path" to "/data/data"))["error"])
        assertEquals(1, http.requests.size)
    }

    @Test
    fun brokerNeedsNetworkCapabilityRateLimitsAndRefusesRedirects() {
        val http = FakeHttp { FakeHttp.text(200, "x") }
        assertEquals("no-capability", broker(http, caps = listOf("extract")).handle(mapOf("op" to "fetch", "url" to "https://www.example.org/p"))["error"])
        var now = 0L
        val b = broker(http, now = { now }, perMinute = 2)
        val req = mapOf("op" to "fetch", "url" to "https://www.example.org/p")
        assertEquals(true, b.handle(req)["ok"]); assertEquals(true, b.handle(req)["ok"])
        assertEquals("rate-limited", b.handle(req)["error"])
        now = 61_000
        assertEquals(true, b.handle(req)["ok"])
        val redirecting = FakeHttp { HttpResponse(302, mapOf("Location" to listOf("https://127.0.0.1/")), ByteArray(0)) }
        assertEquals("redirect", broker(redirecting).handle(req)["error"])
    }

    @Test
    fun brokerLogIsRedacted() {
        val b = broker(FakeHttp { FakeHttp.text(200, "") })
        b.handle(mapOf("op" to "log", "message" to "got https://www.example.org/v?token=HIDEME1234"))
        assertFalse(b.logLines().single().contains("HIDEME1234"))
    }

    // ---- catalogue ----

    private fun index(zip: ByteArray, version: String = "1.1.0", broken: Boolean = false) =
        """{"generatedAt":5,"plugins":[{"id":"org.example.media","name":"Example","version":"$version","apiVersion":1,"kind":"declarative-extractor",
           "url":"https://plugins.example.org/media-$version.zip","sha256":"${PackageVerifier.sha256Hex(zip)}","size":${zip.size},"broken":$broken},
           {"id":"org.bad.url","version":"1.0.0","url":"http://insecure.example.org/x.zip","sha256":"${"0".repeat(64)}"}],
           "blocked":[{"id":"org.evil.plugin"},{"id":"org.example.media","version":"0.9.0"}]}""".toByteArray()

    private fun signature(bytes: ByteArray) = Base64.getEncoder().encodeToString(Fixtures.sign(bytes, keys))

    @Test
    fun catalogueMustBeSignedByATrustedKey() {
        val idx = index(ByteArray(3))
        val c = CatalogueClient.parseVerified(idx, signature(idx), "catalogue", trust)
        assertEquals(listOf("org.example.media"), c.entries.map { it.id })
        assertEquals(2, c.blocked.size)
        assertThrows(PackageException::class.java) { CatalogueClient.parseVerified(idx + ' '.code.toByte(), signature(idx), "catalogue", trust) }
        assertThrows(PackageException::class.java) { CatalogueClient.parseVerified(idx, signature(idx), "unknown", trust) }
    }

    @Test
    fun silentUpdateInstallsVerifiedPackagesAndLeavesWidenedOnesForTheUser() {
        val r = PluginRegistry(trust)
        r.install(Fixtures.pkg(Fixtures.manifest(version = "1.0.0"), keys), true)
        val zip = Fixtures.signedZip(Fixtures.manifest(version = "1.1.0"), keys)
        val idx = index(zip)
        val cat = CatalogueClient.parseVerified(idx, signature(idx), "catalogue", trust)
        assertEquals("1.1.0", CatalogueClient.updates(cat, r).single().entry.version.toString())
        val res = CatalogueClient.applySilentUpdates(cat, r, FakeHttp { HttpResponse(200, emptyMap(), zip) })
        assertTrue(res["org.example.media"] is InstallResult.Installed)
        assertEquals("1.1.0", r.get("org.example.media")!!.manifest.version.toString())
        assertTrue(CatalogueClient.updates(cat, r).isEmpty())

        val wide = Fixtures.signedZip(Fixtures.manifest(version = "1.2.0", hosts = listOf("https://*.example.org/*", "https://more.net/*")), keys)
        val cat2 = CatalogueClient.parse(String(index(wide, "1.2.0")))
        assertTrue(CatalogueClient.applySilentUpdates(cat2, r, FakeHttp { HttpResponse(200, emptyMap(), wide) })["org.example.media"] is InstallResult.ConsentRequired)
        assertEquals("1.1.0", r.get("org.example.media")!!.manifest.version.toString())
    }

    @Test
    fun tamperedDownloadsPinnedAndBrokenEntriesAreNotInstalled() {
        val r = PluginRegistry(trust)
        r.install(Fixtures.pkg(Fixtures.manifest(version = "1.0.0"), keys), true)
        val zip = Fixtures.signedZip(Fixtures.manifest(version = "1.1.0"), keys)
        val cat = CatalogueClient.parse(String(index(zip)))
        val other = Fixtures.signedZip(Fixtures.manifest(version = "1.1.0", hosts = listOf("https://x.example.org/*")), keys)
        val res = CatalogueClient.applySilentUpdates(cat, r, FakeHttp { HttpResponse(200, emptyMap(), other) })
        assertEquals("hash-mismatch", (res["org.example.media"] as InstallResult.Refused).code)
        assertTrue(CatalogueClient.updates(CatalogueClient.parse(String(index(zip, broken = true))), r).isEmpty())
        r.pin("org.example.media", true)
        assertTrue(CatalogueClient.updates(cat, r).isEmpty())
    }

    @Test
    fun catalogueBlockListIsApplied() {
        val r = PluginRegistry(trust)
        r.install(Fixtures.pkg(Fixtures.manifest(id = "org.evil.plugin"), keys), true)
        val cat = CatalogueClient.parse(String(index(ByteArray(1))))
        assertEquals(listOf("org.evil.plugin"), CatalogueClient.applyBlocks(cat, r))
        assertEquals(PluginState.BLOCKED, r.get("org.evil.plugin")!!.state)
    }
}
