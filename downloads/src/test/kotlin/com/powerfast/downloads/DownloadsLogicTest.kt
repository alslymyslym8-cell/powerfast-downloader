package com.powerfast.downloads

import com.powerfast.downloads.engine.TaskRunner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM tests for the Android module's pure rules (the shared engine logic is tested in :core). */
class DownloadsLogicTest {
    @Test fun siteProfilesReadOldRowsAndRoundTripCurrentOptions() {
        val legacy = Mapping.hostRulesFrom("""[{"pattern":"example.test","max":4}]""").single()
        assertEquals(com.powerfast.model.HostRule("example.test", 4), legacy)
        val profile = legacy.copy(speedBytesPerSecond = 131072, userAgent = "PowerFast", credentialCipher = "opaque")
        assertEquals(listOf(profile), Mapping.hostRulesFrom(Mapping.hostRulesJson(listOf(profile))))
    }

    @Test
    fun secretHeadersAreRecognised() {
        assertTrue(Mapping.isSecretHeader("Cookie"))
        assertTrue(Mapping.isSecretHeader(" authorization "))
        assertTrue(Mapping.isSecretHeader("Proxy-Authorization"))
        assertFalse(Mapping.isSecretHeader("Referer"))
        assertFalse(Mapping.isSecretHeader("User-Agent"))
    }

    @Test
    fun headerInjectionIsRejected() {
        assertTrue(Mapping.validHeader("Referer", "https://example.com/page"))
        assertFalse(Mapping.validHeader("X-Evil", "a\r\nHost: other"))
        assertFalse(Mapping.validHeader("Bad Name", "v"))
        assertFalse(Mapping.validHeader("", "v"))
        assertFalse(Mapping.validHeader("A:B", "v"))
    }

    @Test
    fun speedFloorIsOffWhenAnyLimitIsSet() {
        assertEquals(TaskRunner.SPEED_FLOOR, TaskRunner.floorFor(null, null))
        assertEquals(0L, TaskRunner.floorFor(50_000, null))
        assertEquals(0L, TaskRunner.floorFor(null, 1_000))
    }

    @Test
    fun captivePortalExpectation() {
        assertTrue(TaskRunner.isHtml("text/html; charset=utf-8"))
        assertFalse(TaskRunner.isHtml("application/zip"))
        assertTrue(TaskRunner.expectsBinary("movie.mp4", null))
        assertFalse(TaskRunner.expectsBinary("index.html", null))
        assertFalse(TaskRunner.expectsBinary("download", null))
        assertTrue(TaskRunner.expectsBinary("download", "application/octet-stream"))
        assertFalse(TaskRunner.expectsBinary("page", "text/html"))
    }

    @Test
    fun settingsAreClamped() {
        val s = Mapping.clamp(com.powerfast.model.Settings(defaultConnections = 99, maxParallelDownloads = 0, globalSpeedLimitBytesPerSecond = -5, proxy = "  "))
        assertEquals(Mapping.MAX_CONNECTIONS, s.defaultConnections)
        assertEquals(1, s.maxParallelDownloads)
        assertEquals(null, s.globalSpeedLimitBytesPerSecond)
        assertEquals(null, s.proxy)
    }
}
