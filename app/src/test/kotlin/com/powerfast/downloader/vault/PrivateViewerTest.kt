package com.powerfast.downloader.vault

import com.powerfast.downloads.vault.PrivateFile
import org.junit.Assert.assertEquals
import org.junit.Test

class PrivateViewerTest {
    @Test fun knowsWhatItCanShow() {
        fun shows(mime: String) = PrivateViewer.shows(PrivateFile("pv-1", "a", mime, 1, 1))
        assertEquals(listOf(true, true, true, false, false), listOf("image/jpeg", "video/mp4", "audio/mpeg", "image/svg+xml", "application/pdf").map(::shows))
    }

    @Test fun bigPicturesAreMadeSmaller() {
        assertEquals(1, PrivateViewer.sample(2560, 1000, 2560))
        assertEquals(2, PrivateViewer.sample(1000, 4000, 2560))
        assertEquals(8, PrivateViewer.sample(16000, 12000, 2560))
        assertEquals(1, PrivateViewer.sample(0, 0, 2560))
    }
}
