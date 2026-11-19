package com.powerfast.core

import com.powerfast.core.engine.DownloadConfig
import com.powerfast.core.engine.DownloadStatus
import com.powerfast.core.engine.SingleStreamDownloader
import com.powerfast.core.storage.FileChannelStorage
import com.powerfast.core.engine.FailReason
import com.powerfast.core.journal.FileJournal
import com.powerfast.core.journal.JournalState
import com.powerfast.core.journal.SegmentRecord
import com.powerfast.core.transport.Transport
import com.powerfast.core.transport.TransportCall
import com.powerfast.core.transport.TransportRequest
import com.powerfast.core.transport.TransportResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class TransferValidationTest {
    @TempDir lateinit var dir: File

    private fun response(code: Int, headers: Map<String, String>, size: Int = 4): TransportResponse {
        val body = ByteArray(size) { 7 }.inputStream()
        return TransportResponse(code, "http/1.1", headers.mapValues { listOf(it.value) }, body, body)
    }

    private fun runDownload(
        probe: () -> TransportResponse,
        transfer: () -> TransportResponse,
    ) = TestSupport.download(dir, "https://example.test/file", object : Transport {
        override fun newCall(request: TransportRequest) = object : TransportCall {
            override fun execute() = if (request.segmentIndex == -1) probe() else transfer()
            override fun cancel() {}
        }
    }, DownloadConfig(connections = 1, maxRetriesPerSegment = 1, retryBackoffMs = 0)).first

    private val range = mapOf("ETag" to "\"first\"", "Content-Range" to "bytes 0-3/4")

    @Test fun changedEtagInPartialResponseIsNeverWritten() {
        val r = runDownload({ response(206, range) }, { response(206, range + ("ETag" to "\"second\"")) })
        assertEquals(DownloadStatus.FAILED, r.status)
        assertEquals(FailReason.RESOURCE_CHANGED, r.reason)
        assertEquals(0L, r.bytesReceived)
    }

    @Test fun resumedRangeCarriesTheJournalValidatorAndRejectsAChangedFile() {
        val journal = FileJournal(File(dir, "journal"), "t1")
        val url = "https://example.test/file"
        val file = File(dir, "out.bin").apply { writeBytes(byteArrayOf(9, 8, 0, 0)) }
        journal.commit(JournalState("t1", url, 4, "\"first\"", listOf(SegmentRecord(0, 4, 2)), false, 1))
        var sent: TransportRequest? = null
        val transport = object : Transport {
            override fun newCall(request: TransportRequest): TransportCall {
                sent = request
                return object : TransportCall {
                    override fun execute() = response(206, mapOf("Content-Range" to "bytes 2-3/4", "ETag" to "\"second\""), 2)
                    override fun cancel() {}
                }
            }
        }
        val result = TestSupport.download(dir, url, transport, DownloadConfig(connections = 1)).first
        assertEquals(2L, sent?.rangeStart)
        assertEquals("\"first\"", sent?.ifRange)
        assertEquals(FailReason.RESOURCE_CHANGED, result.reason)
        assertEquals(listOf<Byte>(9, 8, 0, 0), file.readBytes().toList())
    }

    @Test fun changedFullResponseSizeCannotBePublishedAsTheOriginalLength() {
        val r = runDownload({ response(200, mapOf("Content-Length" to "4")) },
            { response(200, mapOf("Content-Length" to "8"), 8) })
        assertEquals(FailReason.RESOURCE_CHANGED, r.reason)
        assertEquals(0L, r.bytesReceived)
    }

    @Test fun unknownFinalLengthIsCheckedForExtraBytes() {
        val r = runDownload({ response(200, mapOf("Content-Length" to "4")) }, { response(200, emptyMap(), 8) })
        assertEquals(FailReason.RESOURCE_CHANGED, r.reason)
    }

    @Test fun goneAfterSuccessfulProbeDoesNotSpendTheRetryBudget() {
        var attempts = 0
        val r = runDownload({ response(206, range) }, {
            attempts++
            response(410, emptyMap())
        })
        assertEquals(FailReason.HTTP_ERROR, r.reason)
        assertEquals("HTTP 410", r.message)
        assertEquals(1, attempts)
    }

    @Test fun unknownLengthFullRequestCannotPublishAnUnsolicitedPartialResponse() {
        val transport = object : Transport {
            override fun newCall(request: TransportRequest) = object : TransportCall {
                override fun execute() = response(206, mapOf("Content-Range" to "bytes 2-3/4"), 2)
                override fun cancel() {}
            }
        }
        FileChannelStorage.open(File(dir, "unknown")).use { storage ->
            val result = SingleStreamDownloader("https://example.test/file", transport, storage).run()
            assertEquals(FailReason.RESOURCE_CHANGED, result.reason)
            assertEquals(0L, storage.length())
        }
    }

    @Test fun partialResponseMayOmitTheRepeatedValidator() {
        val r = runDownload({ response(206, range) }, { response(206, range - "ETag") })
        assertEquals(DownloadStatus.COMPLETE, r.status)
        assertEquals(4L, r.bytesReceived)
    }
}

