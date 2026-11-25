package com.powerfast.drmlab

import com.powerfast.discovery.util.Json
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import java.net.HttpURLConnection
import java.net.URI
import java.util.Base64

class DrmLabTest {
    private val clip = listOf("frame-one of the project's own test pattern".toByteArray(), ByteArray(1000) { (it % 251).toByte() }, ByteArray(0), "آخر إطار".toByteArray())
    private val WIDEVINE = "edef8ba9-79d6-4ace-a3c8-27dcd51d21ed"
    private val PLAYREADY = "9a04f079-9840-4286-ab92-e65be0885f95"

    @Test
    fun inspectorReproducesThePackagersProtectionMetadata() {
        val vault = KeyVault()
        val content = LabPackager(vault).packageClear(clip)
        val m = ProtectionInspector.inspect(content.init)
        assertTrue(m.isEncrypted); assertEquals(listOf("cenc"), m.schemes); assertEquals(listOf("avc1"), m.originalFormats); assertEquals(listOf("encv"), m.sampleEntries)
        val kid = uuid(unhex(content.kidHex))
        assertEquals(listOf(TencInfo(0, true, 8, kid, 0, 0, 0)), m.tenc)
        assertEquals(listOf(LabSystems.CLEAR_KEY, LabSystems.COMMON), m.pssh.map { it.systemId })
        assertTrue(m.pssh.all { it.version == 1 && it.keyIds == listOf(kid) && it.dataSize == 0 })
        assertEquals(false, m.pssh[0].commercial)
        assertTrue(m.warnings.isEmpty())
        assertTrue(ProtectionInspector.report(m).contains("tenc: KID $kid, IV 8 bytes"))
    }

    @Test
    fun inspectorNamesCommercialSystemsWithoutDecodingTheirData() {
        val opaque = ByteArray(40) { 0x5a }
        val kid = ByteArray(16) { 9 }
        val init = BmffWriter.protectedInit(listOf(BmffWriter.pssh(WIDEVINE, emptyList(), opaque), BmffWriter.pssh(PLAYREADY, listOf(kid), ByteArray(7)), BmffWriter.pssh("00000000-1111-2222-3333-444444444444", emptyList())),
            BmffWriter.sinf("hvc1", "cbcs", BmffWriter.tenc(kid, 0, cryptBlocks = 1, skipBlocks = 9, constantIv = ByteArray(16))))
        val m = ProtectionInspector.inspect(init)
        assertEquals(listOf(0, 1, 0), m.pssh.map { it.version }); assertEquals(listOf(40, 7, 0), m.pssh.map { it.dataSize })
        assertTrue(m.pssh[0].systemName!!.contains("Widevine")); assertEquals(true, m.pssh[0].commercial); assertEquals(null, m.pssh[2].systemName)
        assertEquals(TencInfo(1, true, 0, uuid(kid), 1, 9, 16), m.tenc.single()); assertEquals(listOf("cbcs"), m.schemes)
        val report = ProtectionInspector.report(m)
        assertTrue(report.contains("pattern 1:9")); assertFalse(report.contains("5a5a5a"))
    }

    @Test
    fun inspectorSurvivesTruncatedAndHostileInput() {
        val good = LabPackager(KeyVault()).packageClear(clip).init
        for (cut in listOf(0, 7, 20, good.size / 2, good.size - 3)) ProtectionInspector.inspect(good.copyOf(cut))
        val huge = good.copyOf(); huge[good.size - 60] = 0x7f
        ProtectionInspector.inspect(huge)
        val zeros = ProtectionInspector.inspect(ByteArray(64))
        assertFalse(zeros.isEncrypted)
        assertFalse(ProtectionInspector.inspect("not a media file at all".toByteArray()).isEncrypted)
    }

    @Test
    fun clearKeyRoundTripThroughTheSimulator() {
        val vault = KeyVault()
        val content = LabPackager(vault).packageClear(clip)
        assertFalse(content.samples[1].data.contentEquals(clip[1]))
        var now = 1000L
        val server = LicenseServerSimulator(vault, LicensePolicy(60, 2)) { now }
        val result = LabPlayer(server) { now }.play(content)
        assertEquals(PlaybackState.PLAYED, result.state)
        clip.indices.forEach { assertArrayEquals(clip[it], result.output[it]) }
        assertEquals(listOf("issued lab-1 for 1 key(s)"), server.log)
    }

    @Test
    fun licenseAnswerIsW3cClearKeyJsonAndUnknownKeyIdsAreRefused() {
        val vault = KeyVault()
        val kid = vault.generate()
        val server = LicenseServerSimulator(vault) { 0 }
        fun req(vararg kids: ByteArray) = Json.write(mapOf("kids" to kids.map { Base64.getUrlEncoder().withoutPadding().encodeToString(it) }, "type" to "temporary"), indent = false)
        val json = Json.parse(server.toJson(server.issue(req(unhex(kid))))) as Map<*, *>
        val key = (json["keys"] as List<*>).single() as Map<*, *>
        assertEquals("oct", key["kty"]); assertEquals("temporary", json["type"])
        assertArrayEquals(unhex(kid), Base64.getUrlDecoder().decode(key["kid"] as String)); assertEquals(16, Base64.getUrlDecoder().decode(key["k"] as String).size)
        assertEquals("unknown-kid", assertThrows(LabException::class.java) { server.issue(req(ByteArray(16) { 1 })) }.code)
        assertEquals("unknown-kid", assertThrows(LabException::class.java) { server.issue(req(unhex(kid), ByteArray(16) { 2 })) }.code)
        for (bad in listOf("", "[]", "{}", "{\"kids\":[]}", "{\"kids\":[\"AAAA\"]}", "{\"kids\":[\"!!\"]}", "{\"kids\":[\"${Base64.getUrlEncoder().withoutPadding().encodeToString(unhex(kid))}\"],\"type\":\"persistent-license\"}")) {
            assertEquals("bad-request", assertThrows(LabException::class.java) { server.issue(bad) }.code)
        }
        assertEquals(403, server.handleHttp("POST", "/license", req(ByteArray(16))).first)
        assertEquals(400, server.handleHttp("POST", "/license", "junk").first)
        assertEquals(404, server.handleHttp("GET", "/keys", "").first)
        assertFalse(vault.toString().contains(kid) && vault.toString().length > 40)
    }

    @Test
    fun renewalExpiryAndRefusedRenewal() {
        val vault = KeyVault()
        val content = LabPackager(vault).packageClear(List(6) { ByteArray(10) { 1 } })
        var now = 0L
        val server = LicenseServerSimulator(vault, LicensePolicy(durationSeconds = 10, maxRenewals = 1)) { now }
        // Every validity check advances lab time by 6 s: the first licence (10 s) covers samples 0-1, the single
        // renewal (issued at t=18, valid to t=28) covers samples 2-4, and the second renewal is refused at sample 5.
        val ticking = { now.also { now += 6 } }
        val r = LabPlayer(server, ticking).play(content)
        assertEquals(PlaybackState.STOPPED_RENEWAL_REFUSED, r.state); assertEquals(5, r.samplesPlayed)
        assertEquals(listOf("licence renewed at sample 2", "licence expired at sample 5 and renewal was refused"), r.diagnostics)
        now = 0
        val noRenew = LabPlayer(LicenseServerSimulator(vault, LicensePolicy(10, 5)) { now }, { now.also { now += 6 } }).play(content, autoRenew = false)
        assertEquals(PlaybackState.STOPPED_LICENSE_EXPIRED, noRenew.state); assertEquals(2, noRenew.samplesPlayed)
    }

    @Test
    fun commercialDrmAndForeignContentAreRefusedByTheLab() {
        val vault = KeyVault()
        val content = LabPackager(vault).packageClear(clip)
        val server = LicenseServerSimulator(vault) { 0 }
        val player = LabPlayer(server) { 0 }
        val kid = unhex(content.kidHex)
        val widevine = LabContent(BmffWriter.protectedInit(listOf(BmffWriter.pssh(LabSystems.CLEAR_KEY, listOf(kid)), BmffWriter.pssh(WIDEVINE, emptyList(), ByteArray(8))), BmffWriter.sinf("avc1", "cenc", BmffWriter.tenc(kid, 8))), content.samples, content.kidHex)
        assertEquals("commercial-drm", assertThrows(LabException::class.java) { player.play(widevine) }.code)
        val cbcs = LabContent(BmffWriter.protectedInit(listOf(BmffWriter.pssh(LabSystems.CLEAR_KEY, listOf(kid))), BmffWriter.sinf("avc1", "cbcs", BmffWriter.tenc(kid, 8))), content.samples, content.kidHex)
        assertEquals("unsupported-scheme", assertThrows(LabException::class.java) { player.play(cbcs) }.code)
        // Content packaged elsewhere (a key ID this lab never generated) gets no licence.
        val foreignKid = ByteArray(16) { 7 }
        val foreign = LabContent(BmffWriter.protectedInit(listOf(BmffWriter.pssh(LabSystems.CLEAR_KEY, listOf(foreignKid))), BmffWriter.sinf("avc1", "cenc", BmffWriter.tenc(foreignKid, 8))), content.samples, hex(foreignKid))
        assertEquals("unknown-kid", assertThrows(LabException::class.java) { player.play(foreign) }.code)
        vault.destroy()
        assertEquals("unknown-kid", assertThrows(LabException::class.java) { player.play(content) }.code)
    }

    @Test
    fun loopbackLicenseServerAnswersOverHttp() {
        val vault = KeyVault()
        val content = LabPackager(vault).packageClear(clip)
        val sim = LicenseServerSimulator(vault) { 0 }
        LocalLicenseServer(sim).use { srv ->
            assertTrue(srv.url.startsWith("http://127.0.0.1:"))
            val c = URI(srv.url).toURL().openConnection(java.net.Proxy.NO_PROXY) as HttpURLConnection
            c.requestMethod = "POST"; c.doOutput = true
            c.outputStream.use { it.write(LabPlayer(sim) { 0 }.buildRequest(content).toByteArray()) }
            assertEquals(200, c.responseCode)
            val keys = (Json.parse(c.inputStream.readBytes().toString(Charsets.UTF_8)) as Map<*, *>)["keys"] as List<*>
            assertEquals(1, keys.size)
        }
    }

    /** The lab must never reach the app: no other module's build file may name :drmlab. */
    @Test
    fun noOtherModuleDependsOnTheLab() {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null && !File(dir, "settings.gradle.kts").exists()) dir = dir.parentFile
        val root = dir ?: return
        val offenders = root.listFiles().orEmpty().filter { it.isDirectory && it.name != "drmlab" }.mapNotNull { File(it, "build.gradle.kts").takeIf { f -> f.exists() } }
            .filter { it.readText().lines().any { l -> !l.trim().startsWith("//") && l.contains("\":drmlab\"") } }
        assertTrue(offenders.isEmpty(), "modules must not depend on :drmlab: ${offenders.map { it.parentFile.name }}")
    }
}
