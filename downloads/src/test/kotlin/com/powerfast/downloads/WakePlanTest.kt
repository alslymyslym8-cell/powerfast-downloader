package com.powerfast.downloads

import com.powerfast.downloads.engine.WakePlan
import com.powerfast.model.NetworkRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WakePlanTest {
    @Test
    fun theFirstNetworkThatHelpsSomebodyWakes() {
        assertEquals(NetworkWait.NONE, NetworkWait.of(emptyList()))
        assertEquals(NetworkWait.UNMETERED, NetworkWait.of(listOf(NetworkWait.NONE, NetworkWait.UNMETERED)))
        assertEquals(NetworkWait.ANY, NetworkWait.of(listOf(NetworkWait.UNMETERED, NetworkWait.ANY)))
        assertEquals(NetworkWait.ANY, NetworkWait.forRule(NetworkRule.ANY))
        NetworkRule.entries.filter { it != NetworkRule.ANY }.forEach { assertEquals(NetworkWait.UNMETERED, NetworkWait.forRule(it)) }
    }

    @Test
    fun aNetworkThatIsThereAlreadyDoesNotWakeAtOnce() {
        assertNull(WakePlan.of(NetworkWait.NONE, connected = false, unmetered = false))
        assertEquals(WakePlan(true, null), WakePlan.of(NetworkWait.UNMETERED, connected = true, unmetered = false))
        assertEquals(WakePlan(true, WakePlan.NOT_YET_MS), WakePlan.of(NetworkWait.UNMETERED, connected = true, unmetered = true))
        assertEquals(WakePlan(false, null), WakePlan.of(NetworkWait.ANY, connected = false, unmetered = false))
        assertEquals(WakePlan(false, WakePlan.NOT_YET_MS), WakePlan.of(NetworkWait.ANY, connected = true, unmetered = false))
    }
}
