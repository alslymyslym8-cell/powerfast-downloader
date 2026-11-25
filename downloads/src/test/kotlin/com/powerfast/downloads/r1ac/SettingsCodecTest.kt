package com.powerfast.downloads.r1ac

import com.powerfast.model.ConflictPolicy
import com.powerfast.model.HostRule
import com.powerfast.model.NamedProxy
import com.powerfast.model.NetworkRule
import com.powerfast.model.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** C-0345 / C-0357: export then import restores every setting, field by field; credentials never leave. */
class SettingsCodecTest {
    private val custom = Settings(
        defaultConnections = 5, maxParallelDownloads = 2, networkRule = NetworkRule.WIFI_ONLY, globalSpeedLimitBytesPerSecond = 512_000,
        autoRetry = false, retryBudgetMinutes = 10, clipboardOnOpen = false, language = "ar", theme = "dark", dynamicColor = false,
        proxy = "socks5://user:secret@127.0.0.1:1080", destinationLabel = "Download/Mine",
        duplicatePolicy = ConflictPolicy.SKIP, fileExistsPolicy = ConflictPolicy.OVERWRITE, maxDownloadsPerHost = 2,
        hostRules = listOf(HostRule("example.com", 4)), proxies = listOf(NamedProxy("work", "http://u:p@proxy:8080")),
        lowSpaceThresholdBytes = 1L shl 30, exactAlarms = false, dailyWindow = "01:00-07:00",
    )

    @Test
    fun roundTripRestoresEveryFieldExceptCredentials() {
        val text = SettingsCodec.encode(custom, mapOf("n.progress" to false, "s.cleanDays" to 7L, "n.stream" to "alarm"), null, 1L, "test")
        assertFalse(text.contains("secret"))
        assertFalse(text.contains("u:p@"))
        val d = SettingsCodec.decode(text)
        assertNotNull(d)
        val restored = SettingsCodec.fromMap(d!!.settings, Settings())
        assertEquals(custom.copy(proxy = null, proxies = emptyList()), restored)
        assertEquals(false, d.preferences["n.progress"])
        assertEquals(7L, d.preferences["s.cleanDays"])
        assertEquals("alarm", d.preferences["n.stream"])
        assertNull(d.queueExport)
    }

    @Test
    fun importKeepsTheProxiesOfTheDevice() {
        val onDevice = Settings(proxy = "http://10.0.0.1:3128", proxies = listOf(NamedProxy("a", "http://10.0.0.2:3128")))
        val restored = SettingsCodec.fromMap(SettingsCodec.toMap(custom), onDevice)
        assertEquals(onDevice.proxy, restored.proxy)
        assertEquals(onDevice.proxies, restored.proxies)
        assertEquals(custom.dailyWindow, restored.dailyWindow)
    }

    @Test
    fun nullLimitAndWindowAreRestoredAsNull() {
        val restored = SettingsCodec.fromMap(SettingsCodec.toMap(Settings()), custom)
        assertNull(restored.globalSpeedLimitBytesPerSecond)
        assertNull(restored.dailyWindow)
    }

    @Test
    fun badValuesAreClampedOrIgnored() {
        val s = SettingsCodec.fromMap(
            mapOf("defaultConnections" to 99L, "maxParallelDownloads" to 0L, "networkRule" to "NOPE", "theme" to "pink", "dailyWindow" to "99:99-1", "hostRules" to listOf(mapOf("pattern" to "", "maxConnections" to 3L), "x")),
            Settings(),
        )
        assertEquals(16, s.defaultConnections)
        assertEquals(1, s.maxParallelDownloads)
        assertEquals(NetworkRule.ANY, s.networkRule)
        assertEquals("system", s.theme)
        assertNull(s.dailyWindow)
        assertEquals(emptyList<HostRule>(), s.hostRules)
    }

    @Test
    fun otherFilesAreRejected() {
        assertNull(SettingsCodec.decode("not json"))
        assertNull(SettingsCodec.decode("{\"format\":\"something-else\"}"))
        assertNull(SettingsCodec.decode("[1,2]"))
    }

    @Test
    fun queueExportTravelsInAFullBackup() {
        val text = SettingsCodec.encode(Settings(), emptyMap(), "{\"tasks\":[]}", 5L, "v")
        assertEquals("{\"tasks\":[]}", SettingsCodec.decode(text)!!.queueExport)
    }
}
