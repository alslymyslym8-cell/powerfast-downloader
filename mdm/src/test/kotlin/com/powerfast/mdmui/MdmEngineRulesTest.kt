package com.powerfast.mdmui

import com.powerfast.mdm.MdmProxyRoute
import com.powerfast.mdm.MdmQueue
import com.powerfast.mdm.MdmSnapshot
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MdmEngineRulesTest {
    private fun item(id: Long, status: String) = DownloadItem(
        id = id, url = "https://example.com/$id", fileName = "$id.bin", mimeType = null, totalBytes = null, downloadedBytes = 0,
        bytesPerSecond = 0, etaSeconds = null,
        state = when (status) {
            "Downloading" -> DownloadState.RUNNING
            "Queued" -> DownloadState.QUEUED
            "Stopped" -> DownloadState.PAUSED
            "Complete" -> DownloadState.COMPLETED
            else -> DownloadState.FAILED
        },
        failure = null, failureDetail = null, resumable = true, connections = 0, segments = emptyList(), queuePosition = 0,
        networkRule = NetworkRule.ANY, destinationLabel = "", createdAtMillis = 0, completedAtMillis = null, checksum = null, checksumVerified = null,
    )

    private fun snap(vararg items: Pair<Long, String>, queues: List<MdmQueue> = emptyList()) =
        MdmSnapshot(items.map { item(it.first, it.second) }, 0, queues, emptyList(), null)

    @Test
    fun `the wanted settings - limit, remote control only without a proxy`() {
        val socks = MdmProxyRoute.of("socks5://10.0.0.2:1080")
        assertEquals(null, MdmWanted.settings(MdmProxyRoute.Direct, 0, false).speedLimitBytesPerSecond)
        assertEquals(null, MdmWanted.settings(MdmProxyRoute.Direct, -5, false).speedLimitBytesPerSecond)
        assertEquals(2048L, MdmWanted.settings(MdmProxyRoute.Direct, 2048, false).speedLimitBytesPerSecond)
        assertTrue(MdmWanted.settings(MdmProxyRoute.Direct, null, true).remoteControl)
        assertFalse(MdmWanted.settings(socks, null, true).remoteControl)
        assertEquals(socks, MdmWanted.settings(socks, null, true).proxy)
    }

    @Test
    fun `the network rule - any network always allows`() {
        assertTrue(MdmWanted.networkAllowed(NetworkRule.ANY, satisfied = false))
        assertTrue(MdmWanted.networkAllowed(NetworkRule.WIFI_ONLY, satisfied = true))
        assertFalse(MdmWanted.networkAllowed(NetworkRule.WIFI_ONLY, satisfied = false))
        assertFalse(MdmWanted.networkAllowed(NetworkRule.UNMETERED_ONLY, satisfied = false))
    }

    @Test
    fun `what a restart starts again - running downloads outside queues and the queues that ran`() {
        val s = snap(
            1L to "Downloading", 2L to "Stopped", 3L to "Downloading", 4L to "Queued", 5L to "Complete", 6L to "Error",
            queues = listOf(MdmQueue("Main", true, listOf(3L, 4L)), MdmQueue("Sync", false, listOf(2L))),
        )
        assertEquals(MdmResume(listOf(1L), listOf("Main")), MdmResume.of(s))
        assertTrue(MdmResume.of(null).isEmpty)
        assertTrue(MdmResume.of(snap(2L to "Stopped")).isEmpty)
        assertEquals(MdmResume(listOf(1L, 2L), listOf("a")), MdmResume(listOf(1L), listOf("a")) + MdmResume(listOf(1L, 2L), listOf("a")))
    }

    @Test
    fun `the gate pauses what transfers and starts exactly that again`() {
        val gate = MdmNetworkGate()
        val before = snap(
            1L to "Downloading", 2L to "Stopped", 3L to "Downloading", 4L to "Queued",
            queues = listOf(MdmQueue("Main", true, listOf(3L, 4L)), MdmQueue("Sync", false, emptyList())),
        )
        // Allowed and nothing remembered: nothing to do.
        assertTrue(gate.plan(true, before).isEmpty)

        val block = gate.plan(false, before)
        assertEquals(listOf(1L), block.pause)
        assertEquals(listOf("Main"), block.stopQueues)
        assertFalse(block.release)
        // Not carried out yet (the engine did not answer): nothing is remembered.
        assertTrue(gate.heldIds.isEmpty())
        gate.commit(block)
        assertEquals(setOf(1L), gate.heldIds)
        assertEquals(setOf("Main"), gate.heldQueues)

        // Still blocked, all paused: nothing more. A download the user starts meanwhile is paused too.
        val paused = snap(1L to "Stopped", 2L to "Stopped", 3L to "Stopped", 4L to "Queued", 7L to "Downloading", queues = listOf(MdmQueue("Main", false, listOf(3L, 4L))))
        val again = gate.plan(false, paused)
        assertEquals(listOf(7L), again.pause)
        assertTrue(again.stopQueues.isEmpty())
        gate.commit(again)

        // Allowed again: only what was paused here and is still paused; 2 was the user's pause, 7 was removed.
        val later = snap(1L to "Stopped", 2L to "Stopped", 3L to "Stopped", 4L to "Queued", queues = listOf(MdmQueue("Main", false, listOf(3L, 4L)), MdmQueue("Sync", false, emptyList())))
        val release = gate.plan(true, later)
        assertEquals(listOf(1L), release.resume)
        assertEquals(listOf("Main"), release.startQueues)
        assertTrue(release.release)
        gate.commit(release)
        assertTrue(gate.heldIds.isEmpty() && gate.heldQueues.isEmpty())
        assertTrue(gate.plan(true, later).isEmpty)
    }

    @Test
    fun `the gate does not start what finished or what the user started meanwhile`() {
        val gate = MdmNetworkGate()
        gate.commit(gate.plan(false, snap(1L to "Downloading", 2L to "Downloading", queues = listOf(MdmQueue("Main", true, emptyList())))))
        val release = gate.plan(true, snap(1L to "Complete", 2L to "Downloading", queues = listOf(MdmQueue("Main", true, emptyList()))))
        assertTrue(release.resume.isEmpty())
        assertTrue(release.startQueues.isEmpty())
        assertTrue(release.release)
        assertFalse(release.isEmpty) // carried out all the same, so that the memory is emptied
    }

    @Test
    fun `the gate's memory outlives the process`() {
        val file = File(tempDir(), "hold.txt")
        val first = MdmNetworkGate(file)
        first.commit(first.plan(false, snap(5L to "Downloading", 6L to "Downloading", queues = listOf(MdmQueue("Main download queue", true, listOf(6L))))))
        first.remember(MdmResume(listOf(9L), listOf("Other")))
        val second = MdmNetworkGate(file)
        assertEquals(setOf(5L, 9L), second.heldIds)
        assertEquals(setOf("Main download queue", "Other"), second.heldQueues)
        second.commit(second.plan(true, snap(5L to "Stopped")))
        assertFalse(file.exists())
        assertTrue(MdmNetworkGate(file).heldIds.isEmpty())
    }

    @Test
    fun `a resume list is read back as written`() {
        val r = MdmResume(listOf(3L, 7L), listOf("", "night: queue"))
        assertEquals(r, MdmResume.decode(r.encode()))
        assertEquals(MdmResume(), MdmResume.decode(""))
    }

    @Test
    fun `what the network rule held is handed over once`() {
        val gate = MdmNetworkGate()
        gate.remember(MdmResume(listOf(3L), listOf("q")))
        assertEquals(MdmResume(listOf(3L), listOf("q")), gate.take())
        assertEquals(MdmResume(), gate.take())
    }
}
