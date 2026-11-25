package com.powerfast.streams

import com.powerfast.streams.job.StreamRefreshRules
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StreamRefreshRulesTest {
    @Test fun `only an expired link is refreshed and only a few times`() {
        assertTrue(StreamRefreshRules.shouldRefresh("LINK_EXPIRED", 0))
        assertTrue(StreamRefreshRules.shouldRefresh("LINK_EXPIRED", StreamRefreshRules.MAX_REFRESHES - 1))
        assertFalse(StreamRefreshRules.shouldRefresh("LINK_EXPIRED", StreamRefreshRules.MAX_REFRESHES))
        assertFalse(StreamRefreshRules.shouldRefresh("AUTHENTICATION_REQUIRED", 0))
        assertFalse(StreamRefreshRules.shouldRefresh("DRM_PROTECTED", 0))
        assertFalse(StreamRefreshRules.shouldRefresh("NETWORK", 0))
        assertFalse(StreamRefreshRules.shouldRefresh(null, 0))
        assertFalse(StreamRefreshRules.shouldRefresh("LINK_EXPIRED", 0, userPaused = true))
    }

    @Test fun `progress since the last refresh gives the tries back`() {
        assertEquals(1, StreamRefreshRules.nextCount(0, 0, 0))
        assertEquals(3, StreamRefreshRules.nextCount(2, 40, 40))
        assertEquals(1, StreamRefreshRules.nextCount(2, 40, 41))
    }

    @Test fun `stored address has no token`() {
        assertEquals("https://cdn.example.org/a/master.m3u8", StreamRefreshRules.redactUrl("https://cdn.example.org/a/master.m3u8?token=SECRET&e=1#frag"))
        assertEquals("https://cdn.example.org/a.mpd", StreamRefreshRules.redactUrl("https://user:pass@cdn.example.org/a.mpd"))
        assertEquals("https://cdn.example.org", StreamRefreshRules.redactUrl("https://u@cdn.example.org?sig=1"))
        assertEquals("https://cdn.example.org/p@th/x.m3u8", StreamRefreshRules.redactUrl("https://cdn.example.org/p@th/x.m3u8"))
        assertEquals("plain", StreamRefreshRules.redactUrl(" plain "))
    }

    @Test fun `history keeps the newest`() {
        assertEquals(listOf(5L, 4L), StreamRefreshRules.trim(listOf(1L, 5L, 4L), 2) { it })
        assertEquals(listOf(1L, 5L), StreamRefreshRules.trim(listOf(1L, 5L), 2) { it })
    }
}
