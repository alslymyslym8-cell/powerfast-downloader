package com.powerfast.downloader.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CaptureUrlsTest {
    @Test fun collectsEveryWebLinkInSourceOrder() {
        val text = "الرابط (https://example.org/file(2)).\nرابط آخر «HTTP://example.org/audio.mp3»"
        assertEquals(listOf("https://example.org/file(2)", "HTTP://example.org/audio.mp3"), Capture.urls(text))
    }

    @Test fun preservesIpv6HostAndQuery() {
        assertEquals("http://[::1]/file?x=2&y=8", Capture.firstUrl("http://[::1]/file?x=2&y=8"))
        assertEquals("http://[::1]", Capture.firstUrl("http://[::1]"))
    }

    @Test fun ignoresNonWebUris() {
        assertNull(Capture.firstUrl("ftp://example.org/file and content://provider/a"))
    }
}
