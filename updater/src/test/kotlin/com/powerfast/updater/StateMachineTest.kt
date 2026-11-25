package com.powerfast.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class StateMachineTest {
    private val r = release(5)
    private fun run(start: UpdateState, vararg events: UpdateEvent) = events.fold(start) { s, e -> UpdateStateMachine.reduce(s, e) }

    @Test fun happyPath() {
        var s: UpdateState = UpdateState.Idle
        s = run(s, UpdateEvent.CheckStarted); assertEquals(UpdateState.Checking, s)
        s = run(s, UpdateEvent.Found(r, metered = false, partialBytes = 0)); assertEquals(UpdateState.Available(r, false, 0), s)
        s = run(s, UpdateEvent.DownloadStarted); assertEquals(UpdateState.Downloading(r, 0, 1000), s)
        s = run(s, UpdateEvent.Progress(500, 1000)); assertEquals(0.5f, (s as UpdateState.Downloading).fraction, 0.0001f)
        s = run(s, UpdateEvent.VerifyStarted); assertEquals(UpdateState.Verifying(r), s)
        s = run(s, UpdateEvent.Verified("/x/a.apk")); assertEquals(UpdateState.ReadyToInstall(r, "/x/a.apk"), s)
        s = run(s, UpdateEvent.InstallStarted); assertEquals(UpdateState.Installing(r, "/x/a.apk", false), s)
        s = run(s, UpdateEvent.UserActionPending); assertEquals(UpdateState.Installing(r, "/x/a.apk", true), s)
        s = run(s, UpdateEvent.InstallSucceeded); assertEquals(UpdateState.Installed(r), s)
    }

    @Test fun checkOutcomes() {
        assertEquals(UpdateState.UpToDate(NoUpdateReason.UP_TO_DATE), run(UpdateState.Checking, UpdateEvent.NoUpdate(NoUpdateReason.UP_TO_DATE)))
        assertEquals(UpdateState.Failed(UpdateError.SOURCE_UNREACHABLE, detail = "x"), run(UpdateState.Checking, UpdateEvent.CheckFailed(UpdateError.SOURCE_UNREACHABLE, "x")))
        assertEquals(UpdateState.ReadyToInstall(r, "/p"), run(UpdateState.Checking, UpdateEvent.FoundVerified(r, "/p")))
        // A new check may start from any resting state.
        for (rest in listOf(UpdateState.Idle, UpdateState.UpToDate(NoUpdateReason.HALTED), UpdateState.Available(r, false), UpdateState.ReadyToInstall(r, "/p"), UpdateState.Failed(UpdateError.DOWNLOAD_FAILED, r), UpdateState.Installed(r))) {
            assertEquals(UpdateState.Checking, run(rest, UpdateEvent.CheckStarted))
        }
    }

    @Test fun busyStatesIgnoreCheckAndDismiss() {
        val busy = listOf(UpdateState.Checking, UpdateState.Downloading(r, 1, 1000), UpdateState.Verifying(r), UpdateState.Installing(r, "/p"))
        for (b in busy) {
            assertTrue(b.isBusy)
            assertSame(b, run(b, UpdateEvent.CheckStarted))
            assertSame(b, run(b, UpdateEvent.Dismissed))
        }
        assertFalse(UpdateState.Available(r, false).isBusy)
        assertEquals(UpdateState.Idle, run(UpdateState.Available(r, false), UpdateEvent.Dismissed))
    }

    @Test fun downloadResumeCancelAndFailure() {
        val resumed = run(UpdateState.Available(r, false, partialBytes = 400), UpdateEvent.DownloadStarted)
        assertEquals(UpdateState.Downloading(r, 400, 1000), resumed)
        assertEquals(UpdateState.Available(r, true, 700), run(resumed, UpdateEvent.Progress(700, 1000), UpdateEvent.DownloadStopped(700, metered = true)))
        val failed = run(resumed, UpdateEvent.DownloadFailed(UpdateError.DOWNLOAD_FAILED, "HTTP 503"))
        assertEquals(UpdateState.Failed(UpdateError.DOWNLOAD_FAILED, r, null, "HTTP 503"), failed)
        // Retry from a download failure is allowed (user action).
        assertTrue(run(failed, UpdateEvent.DownloadStarted) is UpdateState.Downloading)
        // A check failure has no release to download.
        val checkFailed = UpdateState.Failed(UpdateError.SOURCE_UNREACHABLE)
        assertSame(checkFailed, run(checkFailed, UpdateEvent.DownloadStarted))
    }

    @Test fun verificationFailureNeverLeadsToInstall() {
        val failed = run(UpdateState.Verifying(r), UpdateEvent.VerifyFailed(UpdateError.HASH_MISMATCH))
        assertEquals(UpdateState.Failed(UpdateError.HASH_MISMATCH, r, null), failed)
        assertSame(failed, run(failed, UpdateEvent.InstallStarted))
        assertSame(failed, run(failed, UpdateEvent.PermissionNeeded))
        // The re-check right before the installer can also fail.
        assertEquals(UpdateState.Failed(UpdateError.CERT_MISMATCH, r), run(UpdateState.ReadyToInstall(r, "/p"), UpdateEvent.VerifyFailed(UpdateError.CERT_MISMATCH)))
        // Install cannot start without a verified file.
        for (s in listOf(UpdateState.Idle, UpdateState.Available(r, false), UpdateState.Downloading(r, 1, 2), UpdateState.Verifying(r))) {
            assertSame(s, run(s, UpdateEvent.InstallStarted))
        }
    }

    @Test fun refusedInstallKeepsTheApkAndWaitsForTheUser() {
        val installing = UpdateState.Installing(r, "/p")
        val refused = run(installing, InstallStatus.toEvent(InstallStatus.FAILURE_BLOCKED, "blocked"))
        assertEquals(UpdateState.Failed(UpdateError.INSTALL_BLOCKED, r, "/p", "blocked"), refused)
        assertTrue((refused as UpdateState.Failed).error.isInstallRefusal)
        assertFalse(refused.isBusy)
        // Only an explicit user action starts another attempt.
        assertEquals(UpdateState.Installing(r, "/p"), run(refused, UpdateEvent.InstallStarted))
        val cancelled = run(installing, InstallStatus.toEvent(InstallStatus.FAILURE_ABORTED))
        assertEquals(UpdateError.INSTALL_ABORTED, (cancelled as UpdateState.Failed).error)
        assertFalse(cancelled.error.isInstallRefusal)
    }

    @Test fun installPermissionDetour() {
        val needs = run(UpdateState.ReadyToInstall(r, "/p"), UpdateEvent.PermissionNeeded)
        assertEquals(UpdateState.NeedsInstallPermission(r, "/p"), needs)
        assertEquals(UpdateState.Installing(r, "/p"), run(needs, UpdateEvent.InstallStarted))
    }

    @Test fun installerStatusMapping() {
        assertEquals(UpdateEvent.UserActionPending, InstallStatus.toEvent(-1))
        assertEquals(UpdateEvent.InstallSucceeded, InstallStatus.toEvent(0))
        val expected = mapOf(
            1 to UpdateError.INSTALL_FAILED, 2 to UpdateError.INSTALL_BLOCKED, 3 to UpdateError.INSTALL_ABORTED,
            4 to UpdateError.INSTALL_INVALID, 5 to UpdateError.INSTALL_CONFLICT, 6 to UpdateError.INSTALL_STORAGE,
            7 to UpdateError.INSTALL_INCOMPATIBLE, 8 to UpdateError.INSTALL_FAILED, 99 to UpdateError.INSTALL_FAILED,
        )
        for ((code, error) in expected) assertEquals(UpdateEvent.InstallFailed(error, "m"), InstallStatus.toEvent(code, "m"))
        // Late or stray installer broadcasts change nothing.
        assertEquals(UpdateState.Idle, run(UpdateState.Idle, InstallStatus.toEvent(0), InstallStatus.toEvent(2), InstallStatus.toEvent(-1)))
    }

    @Test fun strayEventsAreIgnored() {
        val states = listOf<UpdateState>(UpdateState.Idle, UpdateState.UpToDate(NoUpdateReason.UP_TO_DATE), UpdateState.Installed(r))
        val events = listOf(
            UpdateEvent.NoUpdate(NoUpdateReason.HALTED), UpdateEvent.Found(r, false, 0), UpdateEvent.Progress(1, 2), UpdateEvent.VerifyStarted,
            UpdateEvent.Verified("/p"), UpdateEvent.DownloadStarted, UpdateEvent.InstallStarted, UpdateEvent.DownloadStopped(1, false),
        )
        for (s in states) for (e in events) assertSame("$s + $e", s, run(s, e))
    }
}
