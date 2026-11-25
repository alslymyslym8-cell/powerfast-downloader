package com.powerfast.downloader.integration

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class FinishedStreamCodecTest {
    private val signed = "https://user:pw@cdn.example.org/v/master.m3u8?token=SECRET&expires=1#t"

    private fun record(url: String = signed) =
        FinishedStream(7, url, "film", "720p", listOf("content://x/1"), publishFailed = false, bytes = 1234, finishedAtMillis = 99)

    @Test fun storedTextHoldsNoToken() {
        val text = FinishedStreamCodec.encode(record())
        assertFalse(text.contains("SECRET"))
        assertFalse(text.contains("pw@"))
        val back = FinishedStreamCodec.decode(text)!!
        assertEquals("https://cdn.example.org/v/master.m3u8", back.url)
        assertEquals(1234L, back.bytes)
        assertEquals(listOf("content://x/1"), back.uris)
    }

    @Test fun oldRecordWithFullAddressIsRedactedWhenRead() {
        val legacy = """{"id":7,"url":"$signed","fileName":"film","quality":"720p","uris":[],"publishFailed":false,"bytes":5,"finishedAt":1}"""
        assertEquals("https://cdn.example.org/v/master.m3u8", FinishedStreamCodec.decode(legacy)!!.url)
    }

    @Test fun brokenTextIsSkipped() {
        assertNull(FinishedStreamCodec.decode("not json"))
    }
}
