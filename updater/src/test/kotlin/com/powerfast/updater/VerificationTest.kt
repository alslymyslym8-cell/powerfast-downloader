package com.powerfast.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class VerificationTest {
    @Test fun fingerprintNormalisation() {
        val colon = CERT_A.chunked(2).joinToString(":").uppercase()
        assertEquals(CERT_A, Fingerprints.normalize(colon))
        assertEquals(CERT_A, Fingerprints.normalize("  $CERT_A \n"))
        assertNull(Fingerprints.normalize(CERT_A.dropLast(1)))
        assertNull(Fingerprints.normalize(CERT_A.dropLast(1) + "g"))
        assertNull(Fingerprints.normalize(null))
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", Fingerprints.sha256(ByteArray(0)))
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", Fingerprints.sha256("abc".toByteArray()))
    }

    @Test fun certCheck() {
        assertEquals(CertVerdict.OK, CertCheck.check(setOf(CERT_A), setOf(CERT_A), emptyList()))
        assertEquals(CertVerdict.OK, CertCheck.check(setOf(CERT_A.uppercase()), setOf(CERT_A.chunked(2).joinToString(":")), listOf(CERT_A)))
        assertEquals(CertVerdict.MISMATCH_INSTALLED, CertCheck.check(setOf(CERT_B), setOf(CERT_A), emptyList()))
        assertEquals("an extra signer is a mismatch", CertVerdict.MISMATCH_INSTALLED, CertCheck.check(setOf(CERT_A, CERT_B), setOf(CERT_A), emptyList()))
        assertEquals(CertVerdict.APK_UNSIGNED, CertCheck.check(emptySet(), setOf(CERT_A), emptyList()))
        assertEquals(CertVerdict.APK_UNSIGNED, CertCheck.check(setOf("garbage"), setOf(CERT_A), emptyList()))
        assertEquals(CertVerdict.INSTALLED_UNKNOWN, CertCheck.check(setOf(CERT_A), emptySet(), emptyList()))
        assertEquals(CertVerdict.MISMATCH_MANIFEST_PIN, CertCheck.check(setOf(CERT_A), setOf(CERT_A), listOf(CERT_B)))
        assertEquals(CertVerdict.MISMATCH_MANIFEST_PIN, CertCheck.check(setOf(CERT_A), setOf(CERT_A), listOf("garbage")))
        assertEquals(CertVerdict.OK, CertCheck.check(setOf(CERT_A), setOf(CERT_A), listOf(CERT_B, CERT_A)))
    }

    private fun fileOf(bytes: ByteArray): File = File(tempDir(), "a.apk").also { it.writeBytes(bytes) }

    @Test fun apkVerifierOrderAndResults() {
        val bytes = ByteArray(4096) { (it * 7).toByte() }
        val r = release(5, bytes = bytes)
        val app = installed(3)
        val good = ApkInfo(PKG, 5, setOf(CERT_A))
        assertNull(ApkVerifier.verify(fileOf(bytes), r, app) { good })

        assertEquals(UpdateError.APK_UNREADABLE, ApkVerifier.verify(File(tempDir(), "missing.apk"), r, app) { good })
        assertEquals(UpdateError.SIZE_MISMATCH, ApkVerifier.verify(fileOf(bytes.copyOf(4095)), r, app) { good })
        val flipped = bytes.copyOf().also { it[100] = (it[100] + 1).toByte() }
        // The hash is checked before the APK is parsed at all.
        assertEquals(UpdateError.HASH_MISMATCH, ApkVerifier.verify(fileOf(flipped), r, app) { throw AssertionError("must not inspect") })
        assertEquals(UpdateError.APK_UNREADABLE, ApkVerifier.verify(fileOf(bytes), r, app) { null })
        assertEquals(UpdateError.WRONG_PACKAGE, ApkVerifier.verify(fileOf(bytes), r, app) { good.copy(packageName = "org.other") })
        assertEquals(UpdateError.VERSION_MISMATCH, ApkVerifier.verify(fileOf(bytes), r, app) { good.copy(versionCode = 6) })
        assertEquals(UpdateError.CERT_MISMATCH, ApkVerifier.verify(fileOf(bytes), r, app) { good.copy(signerSha256 = setOf(CERT_B)) })
        assertEquals(UpdateError.CERT_MISMATCH, ApkVerifier.verify(fileOf(bytes), r, app) { good.copy(signerSha256 = emptySet()) })
        assertEquals(UpdateError.CERT_MISMATCH, ApkVerifier.verify(fileOf(bytes), release(5, bytes = bytes, pins = listOf(CERT_B)), app) { good })
        // Downgrade: the installed copy moved on since the manifest was read.
        assertEquals(UpdateError.DOWNGRADE, ApkVerifier.verify(fileOf(bytes), r, installed(5)) { good })
        assertEquals(UpdateError.DOWNGRADE, ApkVerifier.verify(fileOf(bytes), r, installed(9)) { good })
    }

    @Test fun proxySettingIsParsedOrRefusedNeverIgnored() {
        assertNull(ProxySpec.parse(null))
        assertNull(ProxySpec.parse("  "))
        val socks = ProxySpec.parse("socks5://127.0.0.1:9050")!!
        assertEquals(java.net.Proxy.Type.SOCKS, socks.type())
        val address = socks.address() as java.net.InetSocketAddress
        assertEquals("127.0.0.1", address.hostString)
        assertEquals(9050, address.port)
        assertEquals(true, address.isUnresolved)
        assertEquals(java.net.Proxy.Type.HTTP, ProxySpec.parse("HTTP://proxy.example.org:8080")!!.type())
        for (bad in listOf("socks4://h:1", "http://h", "http://h:0", "http://h:70000", "http://user:pw@h:8080", "h:8080", "socks5://h:80/x")) {
            try {
                ProxySpec.parse(bad)
                org.junit.Assert.fail("must refuse $bad")
            } catch (e: java.io.IOException) {
            }
        }
    }
}
