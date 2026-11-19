package com.powerfast.downloads

import com.powerfast.downloads.net.NetworkMonitor
import com.powerfast.model.NetworkRule
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkPolicyTest {
    private val cellular = NetworkMonitor.State(connected = true, wifi = false, unmetered = false)
    private val meteredWifi = cellular.copy(wifi = true)
    private val any = NetworkRule.ANY

    @Test fun sizeThresholdAppliesOnlyAboveTheConfiguredLimit() {
        assertTrue(cellular.allowsDownload(any, any, null, 100L))
        assertTrue(cellular.allowsDownload(any, any, 100L, 100L))
        assertFalse(cellular.allowsDownload(any, any, 101L, 100L))
        assertTrue(meteredWifi.allowsDownload(any, any, 101L, 100L))
        assertTrue(cellular.allowsDownload(any, any, 101L, null))
    }

    @Test fun globalAndIndividualRulesMustBothPass() {
        val freeCellular = cellular.copy(unmetered = true)
        assertFalse(freeCellular.allowsDownload(NetworkRule.UNMETERED_ONLY, NetworkRule.WIFI_ONLY, null, null))
        assertFalse(meteredWifi.allowsDownload(NetworkRule.UNMETERED_ONLY, any, null, null))
        assertFalse(meteredWifi.allowsDownload(any, NetworkRule.UNMETERED_ONLY, null, null))
        assertTrue(meteredWifi.copy(unmetered = true).allowsDownload(NetworkRule.UNMETERED_ONLY, NetworkRule.WIFI_ONLY, null, null))
        assertFalse(NetworkMonitor.State(false, false, false).allowsDownload(any, any, null, null))
    }
}
