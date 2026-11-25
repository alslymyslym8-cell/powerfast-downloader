package com.powerfast.downloads

import com.powerfast.discovery.SupportStatus
import com.powerfast.discovery.adapter.EngineSelection
import com.powerfast.downloads.db.TaskEntity
import com.powerfast.downloads.engine.Discovery
import com.powerfast.model.DownloadState
import com.powerfast.model.EditRequest
import com.powerfast.model.FailureKind
import com.powerfast.model.NetworkRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM tests for the increment-3 rules of the Android module (list and details lane). */
class Inc3LogicTest {
    private fun task(state: DownloadState = DownloadState.PAUSED) = TaskEntity(
        id = 7, publicId = "abc", state = state.name, queuePosition = 0, displayName = "a.zip", destinationLabel = "Download/PowerFast",
        url = "https://a.example/a.zip", networkPolicy = NetworkRule.ANY.name, maxConnections = 8, createdAt = 1,
        headersJson = "{\"Referer\":\"https://a.example/\"}", secretHeaders = "cipher-old", speedLimit = 1000,
        expectedHash = "sha256:" + "a".repeat(64), hashState = "MATCH", doneBytes = 500, totalBytes = 1000, probed = true,
        completedAt = 99, startedAt = 5, destinationRef = "content://x/1", journalSeq = 4, validator = "etag",
    )

    @Test
    fun idSetCodec() {
        assertEquals("1,5,9", IdSetCodec.encode(listOf(9L, 1L, 5L)))
        assertEquals(setOf(1L, 5L), IdSetCodec.decode("1, x,5,,"))
        assertTrue(IdSetCodec.decode(null).isEmpty())
        assertEquals("", IdSetCodec.encode(emptyList()))
    }

    @Test
    fun editChangesOnlyWhatWasAsked() {
        val cur = task()
        val same = EditRules.apply(cur, EditRequest(), null, null, null, replaceHeaders = false, secretCipher = null, resume = false)
        assertEquals(cur, same)
        val next = EditRules.apply(
            cur, EditRequest(connections = 99, speedLimitBytesPerSecond = 0, networkRule = NetworkRule.WIFI_ONLY, checksum = ""),
            newName = "b.zip", checksum = null, plainHeadersJson = null, replaceHeaders = true, secretCipher = null, resume = false,
        )
        assertEquals("b.zip", next.displayName)
        assertTrue(next.nameFromUser)
        assertEquals(Mapping.MAX_CONNECTIONS, next.maxConnections)
        assertNull(next.speedLimit)
        assertEquals("WIFI_ONLY", next.networkPolicy)
        assertNull(next.expectedHash)
        assertEquals("NONE", next.hashState)
        assertNull(next.headersJson)
        assertEquals("cipher-old", next.secretHeaders)
        assertEquals("PAUSED", next.state)
    }

    @Test
    fun editResumesOnlyWhatItPaused() {
        assertEquals("QUEUED", EditRules.apply(task(), EditRequest(), null, null, null, false, null, resume = true).state)
        assertEquals("FAILED", EditRules.apply(task(DownloadState.FAILED), EditRequest(), null, null, null, false, null, resume = true).state)
        val withSecret = EditRules.apply(task(), EditRequest(checksum = "x"), null, "md5:" + "0".repeat(32), "{}", true, "cipher-new", false)
        assertEquals("cipher-new", withSecret.secretHeaders)
        assertEquals("PENDING", withSecret.hashState)
    }

    @Test
    fun redownloadStartsFromZeroAndKeepsTheRequest() {
        val r = EditRules.restarted(task(DownloadState.COMPLETED))
        assertEquals("QUEUED", r.state)
        assertEquals(0, r.doneBytes)
        assertFalse(r.probed)
        assertNull(r.completedAt)
        assertNull(r.destinationRef)
        assertNull(r.validator)
        assertEquals(0, r.journalSeq)
        assertEquals("PENDING", r.hashState)
        assertEquals("a.zip", r.displayName)
        assertEquals("cipher-old", r.secretHeaders)
        assertEquals(1000L, r.speedLimit)
    }

    @Test
    fun discoveryBlocksMapToFailureKinds() {
        assertEquals(FailureKind.PROTECTED, Discovery.failureKind(EngineSelection.Refused(SupportStatus.PROTECTED_NOT_DOWNLOADABLE, "DRM")))
        assertEquals(FailureKind.UNSUPPORTED_RESOURCE, Discovery.failureKind(EngineSelection.NotAvailable(SupportStatus.UNSUPPORTED, "no engine")))
        assertEquals(FailureKind.UNSUPPORTED_RESOURCE, Discovery.failureKind(EngineSelection.Refused(SupportStatus.UNSUPPORTED, "expired")))
    }
}
