package com.powerfast.downloader.integration

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** BUG-BROWSER-0.3.0 #6: browser hand-off of manifests found by Content-Type at extension-less URLs. */
class StreamHandOffTest {
    @Test
    fun manifestByUrlOrByBrowserFileName() {
        assertTrue(StreamHandoff.isManifestHandOff("https://cdn.example/v/master.m3u8?x=1", null))
        assertTrue(StreamHandoff.isManifestHandOff("https://api.example/playlist?id=5", "playlist.m3u8"))
        assertTrue(StreamHandoff.isManifestHandOff("https://api.example/manifest/5", "5.MPD"))
        assertFalse(StreamHandoff.isManifestHandOff("https://cdn.example/stream?id=1", "stream.mp4"))
        assertFalse(StreamHandoff.isManifestHandOff("https://cdn.example/file.zip", null))
    }
}
