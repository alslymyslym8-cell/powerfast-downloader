package com.powerfast.downloads

import com.powerfast.discovery.SupportStatus
import com.powerfast.discovery.adapter.EngineSelection
import com.powerfast.downloads.engine.Discovery
import com.powerfast.downloads.ops.SecretBundle
import com.powerfast.model.FailureKind
import com.powerfast.model.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM tests for the increment-3 rules of the Android module. */
class Inc3LogicTest {
    @Test
    fun extraSettingsRoundTrip() {
        val s = Settings(
            notifyProgress = false, notifyFailed = false, wifiAboveBytes = 50L shl 20, maxParallelOnMetered = 1,
            pauseBelowBatteryPercent = 20, chargingOnly = true, userAgent = "UA/1", catalogByType = true,
            customCategories = "Books=epub,pdf", addToTop = true, autoStart = false, clearFinishedAfterDays = 7,
            numerals = "arabic", expertMode = true, recentFolders = listOf("Download/PowerFast/Video"),
            beautifyNames = true, keepScreenOn = true, resumeOnBoot = false,
        )
        val back = ExtraCodec.decode(Settings(), ExtraCodec.encode(s))
        assertEquals(s, back)
    }

    @Test
    fun extraSettingsKeepDefaultsOnBadInput() {
        assertEquals(Settings(), ExtraCodec.decode(Settings(), null))
        assertEquals(Settings(), ExtraCodec.decode(Settings(), "not json"))
        assertEquals(Settings(), ExtraCodec.decode(Settings(), "{\"notifyProgress\":\"yes\",\"numerals\":\"roman\"}"))
        val core = Settings(maxParallelDownloads = 5)
        assertEquals(5, ExtraCodec.decode(core, "{\"chargingOnly\":true}").maxParallelDownloads)
        assertTrue(ExtraCodec.decode(core, "{\"chargingOnly\":true}").chargingOnly)
    }

    @Test
    fun extraSettingsAreClamped() {
        val s = ExtraCodec.clamp(
            Settings(
                pauseBelowBatteryPercent = 500, maxParallelOnMetered = -3, wifiAboveBytes = -1, userAgent = "bad\r\nX: y",
                clearFinishedAfterDays = 9999, destinationLabel = "Download/../../data", customCategories = "junk",
            ),
        )
        assertEquals(90, s.pauseBelowBatteryPercent)
        assertEquals(0, s.maxParallelOnMetered)
        assertNull(s.wifiAboveBytes)
        assertNull(s.userAgent)
        assertEquals(365, s.clearFinishedAfterDays)
        assertEquals("Download/PowerFast", s.destinationLabel)
        assertEquals("", s.customCategories)
        assertEquals("content://tree/1", ExtraCodec.canonicalDestination("content://tree/1"))
        assertEquals("Download/PowerFast", Mapping.clamp(Settings(destinationLabel = "")).destinationLabel)
    }

    @Test
    fun secretBundleRoundTrip() {
        val text = SecretBundle.encode(
            export = "{\"tasks\":[]}",
            proxy = "socks5://u:p@h:1080",
            proxies = listOf("work" to "http://h:8080"),
            taskSecrets = listOf(mapOf("url" to "https://a.example/f", "headers" to mapOf("Cookie" to "sid=1"))),
            extraSettings = mapOf("chargingOnly" to true),
        )
        val b = SecretBundle.decode(text)
        assertEquals("{\"tasks\":[]}", b.export)
        assertEquals("socks5://u:p@h:1080", b.proxy)
        assertEquals(listOf("work" to "http://h:8080"), b.proxies)
        assertEquals(listOf("https://a.example/f" to mapOf("Cookie" to "sid=1")), b.taskSecrets)
        assertEquals(true, b.extraSettings["chargingOnly"])
    }

    @Test
    fun secretBundleRefusesOtherJson() {
        for (bad in listOf("{}", "[]", "x", "{\"format\":\"powerfast-secret-bundle\"}")) {
            var refused = false
            try {
                SecretBundle.decode(bad)
            } catch (e: IllegalArgumentException) {
                refused = true
            }
            assertTrue(bad, refused)
        }
    }

    @Test
    fun discoveryBlocksMapToFailureKinds() {
        assertEquals(FailureKind.PROTECTED, Discovery.failureKind(EngineSelection.Refused(SupportStatus.PROTECTED_NOT_DOWNLOADABLE, "DRM")))
        assertEquals(FailureKind.UNSUPPORTED_RESOURCE, Discovery.failureKind(EngineSelection.NotAvailable(SupportStatus.UNSUPPORTED, "no engine")))
        assertEquals(FailureKind.UNSUPPORTED_RESOURCE, Discovery.failureKind(EngineSelection.Refused(SupportStatus.UNSUPPORTED, "expired")))
        assertFalse(FailureKind.PROTECTED == FailureKind.UNKNOWN)
    }
}
