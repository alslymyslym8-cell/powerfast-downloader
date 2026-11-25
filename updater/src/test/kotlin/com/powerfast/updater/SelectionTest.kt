package com.powerfast.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SelectionTest {
    private fun manifest(vararg r: UpdateRelease, halted: Boolean = false, pkg: String? = PKG) =
        UpdateManifest(1, pkg, halted, null, r.toList())

    private fun select(m: UpdateManifest, app: InstalledApp = installed(), channel: String = "stable", manual: Boolean = true, id: String = "id", skipped: Long = 0) =
        UpdateSelector.select(m, app, channel, id, manual, skipped)

    @Test fun versionCodeComparison() {
        assertTrue(Versions.isUpgrade(3, 4))
        assertFalse(Versions.isUpgrade(4, 4))
        assertFalse(Versions.isUpgrade(5, 4))
    }

    @Test fun versionNameComparison() {
        val ordered = listOf("0.3.0-r1a.2", "0.3.0", "0.3.1", "0.4.0-alpha", "0.4.0-beta.2", "0.4.0-beta.10", "0.4.0-rc.1", "0.4.0", "0.10.0", "1.0")
        for (i in ordered.indices) for (j in ordered.indices) {
            assertEquals("${ordered[i]} vs ${ordered[j]}", Integer.signum(i.compareTo(j)), Integer.signum(Versions.compareNames(ordered[i], ordered[j])))
        }
        assertEquals(0, Versions.compareNames("v1.2", "1.2.0"))
        assertEquals(0, Versions.compareNames("1.2.0+build5", "1.2.0"))
    }

    @Test fun picksNewestAllowedRelease() {
        val m = manifest(release(4), release(6), release(5))
        assertEquals(Selection.Update(m.releases[1]), select(m))
    }

    @Test fun refusesDowngradeAndSameVersion() {
        assertEquals(Selection.None(NoUpdateReason.UP_TO_DATE), select(manifest(release(2), release(3)), installed(3)))
        assertEquals(Selection.None(NoUpdateReason.UP_TO_DATE), select(manifest(), installed(3)))
    }

    @Test fun haltStopsEverything() {
        assertEquals(Selection.None(NoUpdateReason.HALTED), select(manifest(release(9), halted = true)))
        assertEquals(Selection.None(NoUpdateReason.HALTED), select(manifest(release(9, halted = true))))
        // A halted newest release does not hide an older good one.
        val m = manifest(release(9, halted = true), release(8))
        assertEquals(Selection.Update(m.releases[1]), select(m))
    }

    @Test fun minSdkAndPackage() {
        assertEquals(Selection.None(NoUpdateReason.DEVICE_TOO_OLD), select(manifest(release(9, minSdk = 35)), installed(3, sdk = 34)))
        assertEquals(Selection.None(NoUpdateReason.WRONG_PACKAGE), select(manifest(release(9), pkg = "org.other")))
        assertTrue(select(manifest(release(9), pkg = null)) is Selection.Update)
    }

    @Test fun channels() {
        val m = manifest(release(8), release(9, channel = "beta"))
        assertEquals(8L, (select(m, channel = "stable") as Selection.Update).release.versionCode)
        assertEquals(9L, (select(m, channel = "beta") as Selection.Update).release.versionCode)
        assertEquals(Selection.None(NoUpdateReason.UP_TO_DATE), select(manifest(release(9, channel = "beta")), channel = "stable"))
    }

    @Test fun stagedRollout() {
        val zero = manifest(release(9, rollout = 0))
        assertEquals(Selection.None(NoUpdateReason.NOT_IN_ROLLOUT), select(zero, manual = false))
        assertTrue("manual check ignores the rollout", select(zero, manual = true) is Selection.Update)
        assertTrue(select(manifest(release(9, rollout = 100)), manual = false) is Selection.Update)

        // Buckets are stable, in range and roughly uniform.
        val buckets = (0 until 2000).map { Rollout.bucket("install-$it", 9) }
        assertTrue(buckets.all { it in 0..99 })
        assertEquals(Rollout.bucket("install-1", 9), Rollout.bucket("install-1", 9))
        val share = buckets.count { Rollout.includes(30, it) } / 2000.0
        assertTrue("30% rollout reached $share", share in 0.25..0.35)
        assertFalse(Rollout.includes(0, 0))
        assertTrue(Rollout.includes(100, 99))
    }

    @Test fun skippedVersionOnlyOnAutomaticChecks() {
        val m = manifest(release(9))
        assertEquals(Selection.None(NoUpdateReason.SKIPPED_BY_USER), select(m, manual = false, skipped = 9))
        assertTrue(select(m, manual = true, skipped = 9) is Selection.Update)
        assertTrue(select(manifest(release(9), release(10)), manual = false, skipped = 9) is Selection.Update)
    }

    @Test fun periodicCheckPolicy() {
        val day = CheckPolicy.DEFAULT_INTERVAL_MS
        fun d(enabled: Boolean = true, wifiOnly: Boolean = true, online: Boolean = true, metered: Boolean = false, last: Long = 0, now: Long = 10 * day) =
            CheckPolicy.decide(enabled, wifiOnly, online, metered, last, now)
        assertEquals(CheckPolicy.Decision.RUN, d())
        assertEquals(CheckPolicy.Decision.DISABLED, d(enabled = false))
        assertEquals(CheckPolicy.Decision.OFFLINE, d(online = false))
        assertEquals(CheckPolicy.Decision.METERED, d(metered = true))
        assertEquals(CheckPolicy.Decision.RUN, d(metered = true, wifiOnly = false))
        assertEquals(CheckPolicy.Decision.TOO_SOON, d(last = 10 * day - 1000))
        assertEquals(CheckPolicy.Decision.RUN, d(last = 9 * day))
        assertEquals("a clock set back does not block", CheckPolicy.Decision.RUN, d(last = 11 * day))
    }
}
