package com.powerfast.downloads.r1ab

import com.powerfast.downloads.engine.TaskRunner
import com.powerfast.downloads.storage.Publisher
import com.powerfast.model.CompletionAction
import com.powerfast.model.EngineOptions
import com.powerfast.model.HostProfile
import com.powerfast.model.SplitMode
import com.powerfast.model.TrickleMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM tests for the team-B options store format and folder labels (pure code, no device). */
class R1abCodecTest {
    @Test
    fun optionsRoundTripWithoutSecretsInTheJson() {
        val o = OptionsCodec.clamp(
            EngineOptions(
                splitMode = SplitMode.CLASSIC, maxRetries = 5, preallocate = true, checkpointSeconds = 99, autoHash = "SHA256",
                trickle = TrickleMode.ON, wifiAboveBytes = 50L shl 20, maxSizeOnMobileBytes = 1L shl 30, userAgent = "preset:mobile", minTls = "1.3",
                hostProfiles = listOf(HostProfile("Example.com", 1000, "UA", "user", "secret-pass"), HostProfile("bad host/x")),
                maxParallelOnMobile = 1, windowDays = setOf(1, 9, 4), defaultFolder = "../x", recentFolders = listOf("A", "A", ".."),
                onComplete = CompletionAction.OPEN_FILE, numerals = "arabic", pauseBelowBatteryPercent = 150,
            ),
        )
        assertEquals(30, o.checkpointSeconds)
        assertEquals("sha256", o.autoHash)
        assertEquals(setOf(1, 4), o.windowDays)
        assertEquals("x", o.defaultFolder)
        assertEquals(listOf("A"), o.recentFolders)
        assertEquals(90, o.pauseBelowBatteryPercent)
        assertEquals(1, o.hostProfiles.size)
        assertEquals("example.com", o.hostProfiles[0].pattern)
        val json = OptionsCodec.toJson(o)
        assertFalse(json.contains("secret-pass"))
        val plain = OptionsCodec.fromJson(json)
        assertNull(plain.hostProfiles[0].password)
        assertEquals(o, OptionsCodec.withSecrets(plain, OptionsCodec.secrets(o)))
    }

    @Test
    fun unreadableOptionsFallBackToDefaults() {
        assertEquals(EngineOptions(), OptionsCodec.fromJson(null))
        assertEquals(EngineOptions(), OptionsCodec.fromJson("not json"))
        assertEquals(EngineOptions(), OptionsCodec.fromJson("[1,2]"))
        assertEquals(EngineOptions().copy(quickAdd = true), OptionsCodec.fromJson("{\"quickAdd\":true,\"unknown\":7}"))
        assertNull(OptionsCodec.secrets(EngineOptions()))
    }

    @Test
    fun uniqueOptionsRoundTripAndOldSettingsGetTheDefaults() {
        val u = com.powerfast.model.UniqueOptions(false, false, false, true, true, true, 5L shl 30)
        val o = EngineOptions(unique = u)
        assertEquals(o, OptionsCodec.fromJson(OptionsCodec.toJson(o)))
        assertEquals(com.powerfast.model.UniqueOptions(), OptionsCodec.fromJson("{\"quickAdd\":true}").unique)
        assertEquals(0L, OptionsCodec.fromJson("{\"unique\":{\"bondingCap\":-5}}").unique.bondingMonthlyCapBytes)
        // Nothing that costs money or lifts a limit of the user is on by default.
        val d = com.powerfast.model.UniqueOptions()
        assertFalse(d.bonding || d.fullSpeedWhenIdle || d.politeSpeed || d.betterQuality)
    }

    @Test
    fun syncFieldsOfATaskRoundTrip() {
        val r = TaskRecord(syncTag = "W/\"a\"", keepInSync = true, syncCheckedAt = 7, syncSame = 3, timeProof = "AE9w")
        assertEquals(r, OptionsCodec.taskFromJson(OptionsCodec.taskToJson(r)))
        val tag = com.powerfast.downloads.unique.UniqueRuntime.Companion::tagOf
        assertEquals("W/\"a\"", tag(mapOf("etag" to listOf("W/\"a\""), "Last-Modified" to listOf("x"))))
        assertEquals("x", tag(mapOf("last-modified" to listOf("x"))))
        assertNull(tag(emptyMap()))
    }

    @Test
    fun taskRecordRoundTrip() {
        val r = TaskRecord("A/B", "OPEN_FOLDER", "https://page.example/x", true, mapOf("md5" to "ab", "sha256" to "cd"), true, 1234)
        assertEquals(r, OptionsCodec.taskFromJson(OptionsCodec.taskToJson(r)))
        assertTrue(OptionsCodec.taskFromJson("").isEmpty)
        assertTrue(OptionsCodec.taskFromJson("{}").isEmpty)
    }

    @Test
    fun hashAlgorithmNames() {
        assertEquals("MD5", OptionsCodec.javaAlgorithm("md5"))
        assertEquals("SHA-1", OptionsCodec.javaAlgorithm("SHA-1"))
        assertEquals("SHA-256", OptionsCodec.javaAlgorithm("sha256"))
        assertNull(OptionsCodec.javaAlgorithm("crc32"))
    }

    @Test
    fun folderLabelsStayInsideDownloadPowerFast() {
        assertEquals("Download/PowerFast", Publisher.labelFor(""))
        assertEquals("Download/PowerFast/Video", Publisher.labelFor("Video"))
        assertEquals("Download/PowerFast/etc", Publisher.labelFor("../../etc"))
        assertEquals("Video/2026", Publisher.subOf("Download/PowerFast/Video/2026"))
        assertEquals("", Publisher.subOf("Download/PowerFast"))
        assertEquals("", Publisher.subOf("Download/Other/x"))
        assertEquals("", Publisher.subOf(null))
    }

    @Test
    fun tlsHandshakeFailuresAreExplained() {
        assertTrue(TaskRunner.explainTls("javax.net.ssl.SSLHandshakeException: protocol_version").contains("TLS 1.2 or newer"))
        assertEquals("HTTP 503", TaskRunner.explainTls("HTTP 503"))
        val once = TaskRunner.explainTls("Handshake failed")
        assertEquals(once, TaskRunner.explainTls(once))
    }

    @Test
    fun userSpeedFloorIsUsedUnlessALimitIsSet() {
        assertEquals(8192L, TaskRunner.floorFor(null, null, 8192))
        assertEquals(0L, TaskRunner.floorFor(null, null, 0))
        assertEquals(0L, TaskRunner.floorFor(1000, null, 8192))
        assertEquals(0L, TaskRunner.floorFor(null, 1000, 8192))
        assertEquals(TaskRunner.SPEED_FLOOR, TaskRunner.floorFor(null, null))
    }
}
