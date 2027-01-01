package com.powerfast.downloader.integration

import com.powerfast.downloads.NetworkWait
import com.powerfast.model.NetworkRule
import com.powerfast.streams.android.StreamJob
import com.powerfast.streams.android.StreamJobState
import com.powerfast.torrent.EngineState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** When streams and torrents wait, and for what. */
class WaitRulesTest {
    private val gb = 1L shl 30
    private val rule = NetworkRule.entries.first { it != NetworkRule.ANY }

    private fun gate(rule: NetworkRule = NetworkRule.ANY, connected: Boolean = true, satisfied: Boolean = true, free: Long = 10 * gb, now: StreamGate = StreamGate.OPEN) =
        StreamGate.of(rule, connected, satisfied, free, gb, now)

    @Test
    fun streamsFollowTheNetworkRuleAndTheSpaceLimit() {
        assertEquals(StreamGate.OPEN, gate())
        assertEquals(StreamGate.NETWORK_RULE, gate(rule, satisfied = false))
        assertEquals(StreamGate.OPEN, gate(rule))
        assertEquals(StreamGate.OFFLINE, gate(connected = false, satisfied = false))
        assertEquals(StreamGate.OFFLINE, gate(rule, connected = false, satisfied = false))
        assertEquals(StreamGate.LOW_SPACE, gate(free = gb / 2))
        assertEquals("unknown space never blocks", StreamGate.OPEN, gate(free = -1))
        assertEquals("no flicker at the limit", StreamGate.LOW_SPACE, gate(free = gb + 1, now = StreamGate.LOW_SPACE))
        assertEquals(StreamGate.OPEN, gate(free = 10 * gb, now = StreamGate.LOW_SPACE))
    }

    @Test
    fun aShortLossOfSignalDoesNotEndARecording() {
        fun job(id: Long, state: StreamJobState, recording: Boolean = false) = StreamJob(id, "u", "f", "q", state, recording = recording)
        val jobs = listOf(job(1, StreamJobState.DOWNLOADING), job(2, StreamJobState.DOWNLOADING, true), job(3, StreamJobState.PAUSED))
        assertEquals(emptySet<Long>(), StreamGate.toPause(StreamGate.OPEN, jobs))
        assertEquals(setOf(1L), StreamGate.toPause(StreamGate.OFFLINE, jobs))
        assertEquals(setOf(1L, 2L), StreamGate.toPause(StreamGate.NETWORK_RULE, jobs))
        assertEquals(setOf(1L, 2L), StreamGate.toPause(StreamGate.LOW_SPACE, jobs))
    }

    @Test
    fun onlyHeldStreamsAskForAWakeUp() {
        assertEquals(NetworkWait.NONE, StreamGate.wait(StreamGate.NETWORK_RULE, rule, anythingHeld = false))
        assertEquals(NetworkWait.UNMETERED, StreamGate.wait(StreamGate.NETWORK_RULE, rule, anythingHeld = true))
        assertEquals(NetworkWait.ANY, StreamGate.wait(StreamGate.OFFLINE, NetworkRule.ANY, anythingHeld = true))
        assertEquals(NetworkWait.NONE, StreamGate.wait(StreamGate.LOW_SPACE, rule, anythingHeld = true))
    }

    @Test
    fun torrentsKeepWaitingWhenTheirSessionIsStopped() {
        assertTrue(TorrentWait.next(false, EngineState.WAITING_NETWORK))
        assertTrue(TorrentWait.next(true, EngineState.STOPPED))
        assertFalse(TorrentWait.next(false, EngineState.STOPPED))
        assertFalse(TorrentWait.next(true, EngineState.RUNNING))
    }
}
