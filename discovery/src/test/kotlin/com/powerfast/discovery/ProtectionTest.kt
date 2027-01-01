package com.powerfast.discovery

import com.powerfast.discovery.Fixtures.ascii
import com.powerfast.discovery.Fixtures.bytes
import com.powerfast.discovery.Fixtures.h
import com.powerfast.discovery.Fixtures.hex
import com.powerfast.discovery.Fixtures.identify
import com.powerfast.discovery.Fixtures.utf8
import com.powerfast.discovery.protection.BinaryProtectionScanner
import com.powerfast.discovery.protection.SignalSource
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The seven classes of Directive §7.5, each from synthetic signalling. Nothing is decrypted or fetched. */
class ProtectionTest {

    private fun hlsKey(method: String, keyFormat: String? = null) =
        "#EXTM3U\n#EXT-X-TARGETDURATION:6\n#EXT-X-KEY:METHOD=$method,URI=\"https://keys.example.org/k?token=SECRET123\"${keyFormat?.let { ",KEYFORMAT=\"$it\"" } ?: ""}\n#EXTINF:6,\ns0.ts\n#EXT-X-ENDLIST\n"

    private fun mpd(vararg schemes: String, laurl: Boolean = false) = "<MPD type=\"static\"><Period><AdaptationSet>" +
        schemes.joinToString("") { s ->
            if (laurl) "<ContentProtection schemeIdUri=\"$s\"><dashif:Laurl>https://lic.example.org</dashif:Laurl></ContentProtection>"
            else "<ContentProtection schemeIdUri=\"$s\" value=\"x\"/>"
        } + "</AdaptationSet></Period></MPD>"

    /** A minimal ISOBMFF 'pssh' box (version 0) for [systemId], no payload of value. */
    private fun psshBox(systemId: String): ByteArray {
        val sys = hex(systemId.replace("-", ""))
        val size = 32
        return hex("%08x".format(size)) + ascii("pssh") + hex("00000000") + sys + hex("00000000")
    }

    @Test
    fun unencrypted() {
        val id = identify(hex("89504E470D0A1A0A0000000D49484452"), url = "https://example.org/a.png")
        assertEquals(ProtectionClass.UNENCRYPTED, id.protection.primary)
        assertTrue(id.protection.verified)
        val partial = identify(hex("89504E470D0A1A0A0000000D49484452"), whole = false)
        assertEquals(ProtectionClass.UNENCRYPTED, partial.protection.primary)
        assertFalse(partial.protection.verified, "absence of signals in partial data is not proof")
        val hlsNone = identify(utf8(hlsKey("NONE")))
        assertEquals(ProtectionClass.UNENCRYPTED, hlsNone.protection.primary)
    }

    @Test
    fun encryptedWithAuthorizedKeyAccess() {
        val aes = identify(utf8(hlsKey("AES-128")))
        assertEquals(ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS, aes.protection.primary)
        assertTrue("aes-128" in aes.protection.schemes)
        val identity = identify(utf8(hlsKey("SAMPLE-AES", "identity")))
        assertEquals(ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS, identity.protection.primary)
        // key URI is never stored in signals or reports
        assertTrue(aes.protection.signals.none { it.detail.contains("keys.example.org") || it.detail.contains("SECRET123") })
        // password-protected ZIP: flip general-purpose bit 0 of the local and central headers
        val z = Fixtures.zip(Fixtures.Entry("secret.txt", utf8("data"), stored = true))
        z[6] = (z[6].toInt() or 1).toByte()
        val cd = (z.size - 22 downTo 0).first { z[it] == 0x50.toByte() && z[it + 1] == 0x4B.toByte() && z[it + 2] == 1.toByte() && z[it + 3] == 2.toByte() }
        z[cd + 8] = (z[cd + 8].toInt() or 1).toByte()
        val zid = identify(z, tail = z)
        assertEquals("zip", zid.formatId)
        assertEquals(ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS, zid.protection.primary)
        assertTrue(zid.protection.signals.any { it.source == SignalSource.ZIP_FLAG })
        // password-protected PDF
        val pdf = identify(utf8("%PDF-1.7\n1 0 obj\n<<>>\nendobj\ntrailer\n<< /Root 1 0 R /Encrypt 5 0 R >>\n%%EOF\n"))
        assertEquals("pdf", pdf.formatId)
        assertEquals(ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS, pdf.protection.primary)
        // LUKS volume
        val luks = identify(bytes(1024, 0 to hex("4C554B53BABE0002")))
        assertEquals(ProtectionClass.ENCRYPTED_AUTHORIZED_KEY_ACCESS, luks.protection.primary)
    }

    @Test
    fun drmProtected() {
        val wv = identify(utf8(mpd("urn:mpeg:dash:mp4protection:2011", "urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")))
        assertEquals(ProtectionClass.DRM_PROTECTED, wv.protection.primary)
        assertEquals(listOf("widevine"), wv.protection.drmSystems.map { it.id })
        val fp = identify(utf8(hlsKey("SAMPLE-AES", "com.apple.streamingkeydelivery")))
        assertEquals(ProtectionClass.DRM_PROTECTED, fp.protection.primary)
        assertEquals("fairplay", fp.protection.drmSystems.single().id)
        val wvHls = identify(utf8(hlsKey("SAMPLE-AES-CTR", "urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")))
        assertEquals("widevine", wvHls.protection.drmSystems.single().id)
        val multi = identify(utf8(mpd("urn:uuid:9a04f079-9840-4286-ab92-e65be0885f95", "urn:uuid:94ce86fb-07ff-4f43-adb8-93d2fa968ca2", "urn:uuid:5e629af5-38da-4063-8977-97ffbd9902d4")))
        assertEquals(setOf("playready", "fairplay", "marlin"), multi.protection.drmSystems.map { it.id }.toSet())
        // pssh box inside MP4 bytes
        val mp4 = hex("00000018") + ascii("ftypisom") + hex("00000200") + ascii("isomiso2") + psshBox("edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")
        val m = identify(mp4, whole = false)
        assertEquals("mp4", m.formatId)
        assertEquals(ProtectionClass.DRM_PROTECTED, m.protection.primary)
        assertTrue(m.protection.signals.any { it.source == SignalSource.PSSH_BOX })
        val prime = identify(utf8("<manifest xmlns=\"http://ns.adobe.com/f4m/1.0\"><drmAdditionalHeader id=\"d\">AA</drmAdditionalHeader></manifest>"))
        assertEquals("primetime", prime.protection.drmSystems.single().id)
        assertEquals(ProtectionClass.DRM_PROTECTED, prime.protection.primary)
        val aax = identify(bytes(64, 4 to ascii("ftypaax ")))
        assertEquals("aax", aax.formatId)
        assertEquals(ProtectionClass.DRM_PROTECTED, aax.protection.primary)
    }

    @Test
    fun requiresLicense() {
        val ck = identify(utf8(mpd("urn:uuid:e2719d58-a985-b3c9-781a-b030af78d30e")))
        assertEquals(ProtectionClass.REQUIRES_LICENSE, ck.protection.primary)
        assertEquals(false, ck.protection.drmSystems.single().commercial)
        val common = identify(utf8(mpd("urn:uuid:1077efec-c0b2-4d02-ace3-3c1e52e2fb4b", laurl = true)))
        assertEquals(ProtectionClass.REQUIRES_LICENSE, common.protection.primary)
        val ckHls = identify(utf8(hlsKey("SAMPLE-AES", "org.w3.clearkey")))
        assertEquals(ProtectionClass.REQUIRES_LICENSE, ckHls.protection.primary)
    }

    @Test
    fun authenticationRequired() {
        val page = utf8("<html><body>Please sign in</body></html>")
        val id = identify(page, url = "https://example.org/v.mp4", status = 401, headers = h("WWW-Authenticate" to "Basic realm=\"x\""))
        assertEquals(ProtectionClass.AUTHENTICATION_REQUIRED, id.protection.primary)
        val forbidden = identify(page, url = "https://example.org/v.mp4", status = 403)
        assertEquals(ProtectionClass.AUTHENTICATION_REQUIRED, forbidden.protection.primary)
        assertTrue(forbidden.protection.notes.any { it.contains("403") })
        val noBody = Fixtures.identifier.identify(ResourceEvidence(url = "https://example.org/f.zip", httpStatus = 407, headers = h("Proxy-Authenticate" to "Basic")))
        assertEquals(ProtectionClass.AUTHENTICATION_REQUIRED, noBody.protection.primary)
    }

    @Test
    fun strayChallengeOnADeliveredFileIsNotARefusal() {
        // bug-discovery 0.3.0: some servers send WWW-Authenticate with every answer; a 2xx answer delivered the file.
        val zip = Fixtures.zipOf("a.txt", "b.txt")
        for (status in listOf(200, 206)) {
            val id = identify(zip, url = "https://example.org/f.zip", status = status, headers = h("WWW-Authenticate" to "Negotiate", "Content-Type" to "application/zip"))
            assertFalse(id.protection.primary == ProtectionClass.AUTHENTICATION_REQUIRED, "status $status")
        }
        val challenged = identify(zip, url = "https://example.org/f.zip", status = 500, headers = h("WWW-Authenticate" to "Basic"))
        assertEquals(ProtectionClass.AUTHENTICATION_REQUIRED, challenged.protection.primary)
    }

    @Test
    fun unsupportedEncryption() {
        val id = identify(utf8(hlsKey("AES-512-XYZ")))
        assertEquals(ProtectionClass.UNSUPPORTED_ENCRYPTION, id.protection.primary)
    }

    @Test
    fun unknownProtectionMechanism() {
        val cencOnly = identify(utf8(mpd("urn:mpeg:dash:mp4protection:2011")))
        assertEquals(ProtectionClass.UNKNOWN_PROTECTION_MECHANISM, cencOnly.protection.primary)
        val unregistered = identify(utf8(mpd("urn:uuid:01234567-89ab-cdef-0123-456789abcdef")))
        assertEquals(ProtectionClass.UNKNOWN_PROTECTION_MECHANISM, unregistered.protection.primary)
        assertTrue(unregistered.protection.notes.any { it.contains("not in the DRM registry") })
        val odd = identify(utf8(hlsKey("SAMPLE-AES", "com.example.unknown-drm")))
        assertEquals(ProtectionClass.UNKNOWN_PROTECTION_MECHANISM, odd.protection.primary)
        val noise = identify(Fixtures.noise(4096), whole = false)
        assertEquals(Verdict.UNKNOWN, noise.verdict)
        assertEquals(ProtectionClass.UNKNOWN_PROTECTION_MECHANISM, noise.protection.primary)
        assertFalse(noise.protection.verified)
        // CENC boxes without pssh in MP4 bytes
        val mp4 = hex("00000014") + ascii("ftypiso6") + hex("00000000") + ascii("iso6") + hex("00000020") + ascii("schm") + hex("00000000") + ascii("cbcs") + hex("00010000") +
            hex("00000010") + ascii("tenc") + ByteArray(8)
        val m = identify(mp4, whole = false)
        assertEquals(ProtectionClass.UNKNOWN_PROTECTION_MECHANISM, m.protection.primary)
        assertTrue("cbcs" in m.protection.schemes)
    }

    @Test
    fun priorityAndCoexistence() {
        // DRM together with Clear Key: DRM protected decides, Requires license is also listed.
        val both = identify(utf8(mpd("urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed", "urn:uuid:e2719d58-a985-b3c9-781a-b030af78d30e")))
        assertEquals(ProtectionClass.DRM_PROTECTED, both.protection.primary)
        assertTrue(ProtectionClass.REQUIRES_LICENSE in both.protection.classes)
        // 401 decides over anything in the body
        val auth = identify(utf8(mpd("urn:uuid:edef8ba9-79d6-4ace-a3c8-27dcd51d21ed")), status = 401)
        assertEquals(ProtectionClass.AUTHENTICATION_REQUIRED, auth.protection.primary)
        assertTrue(ProtectionClass.DRM_PROTECTED in auth.protection.classes)
    }

    @Test
    fun scannerReadsOnlyMetadata() {
        val box = psshBox("9a04f079-9840-4286-ab92-e65be0885f95")
        val s = BinaryProtectionScanner.scanIsobmff(ByteArray(8) + box)
        assertEquals(1, s.size)
        assertEquals("9a04f079-9840-4286-ab92-e65be0885f95", s[0].systemId)
        assertFalse(s[0].keyUriPresent)
        // a 'pssh' string with an impossible box size is ignored
        assertTrue(BinaryProtectionScanner.scanIsobmff(hex("00000004") + ascii("pssh") + ByteArray(30)).isEmpty())
        assertTrue(BinaryProtectionScanner.scanPdf(utf8("%PDF-1.4 no encryption"), null).isEmpty())
        assertEquals(1, BinaryProtectionScanner.scanPdf(utf8("%PDF-1.4"), utf8("trailer << /Encrypt 3 0 R >>")).size)
    }
}
