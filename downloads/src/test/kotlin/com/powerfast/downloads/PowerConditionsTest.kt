package com.powerfast.downloads

import com.powerfast.downloads.engine.PowerMonitor
import com.powerfast.downloads.net.NetworkMonitor
import com.powerfast.model.Settings
import com.powerfast.model.WaitReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PowerConditionsTest {
    @Test fun batteryThresholdAndPlugTransitions() {
        val rules = Settings(lowBatteryPercent = 20)
        assertEquals(WaitReason.LOW_BATTERY, PowerMonitor.State(false, 19).waitReason(rules))
        assertNull(PowerMonitor.State(false, 20).waitReason(rules))
        assertNull(PowerMonitor.State(true, 1).waitReason(rules))
        val charging = rules.copy(requireCharging = true)
        assertEquals(WaitReason.CHARGING_REQUIRED, PowerMonitor.State(false, 100).waitReason(charging))
        assertNull(PowerMonitor.State(true, 100).waitReason(charging))
        assertNull(PowerMonitor.State(false, null).waitReason(Settings()))
    }

    @Test fun cellularCapIsIndependentOfMetering() {
        val cellular = NetworkMonitor.State(true, false, true, cellular = true)
        assertEquals(1, cellular.parallelLimit(4, 1))
        assertEquals(4, cellular.parallelLimit(4, null))
        assertEquals(4, cellular.parallelLimit(4, 8))
        assertEquals(4, cellular.copy(wifi = true, unmetered = false).parallelLimit(4, 1))
    }
}
