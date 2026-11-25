package com.powerfast.updater

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.io.IOException

class ControllerTest {
    private val bytes = ByteArray(50_000) { (it * 13).toByte() }
    private val rel = release(5, bytes = bytes)

    private inner class Rig(
        var manifest: () -> UpdateManifest = { UpdateManifest(1, PKG, false, null, listOf(rel)) },
        val platform: FakePlatform = FakePlatform(),
    ) {
        val dir = tempDir()
        val store = MapStore()
        val fetcher = FakeFetcher().apply { bodies[rel.apk.url] = bytes }
        val installs = ArrayList<File>()
        var installerError: Exception? = null
        var downloader: ApkDownloader = ResumingHttpDownloader(fetcher)
        val controller by lazy {
            UpdateController(
                source = { manifest() },
                downloader = { req, p -> downloader.download(req, p) },
                installer = { apk, _ -> installerError?.let { throw it }; installs.add(apk) },
                platform = platform,
                store = store,
                updatesDir = dir,
                downloadPageUrl = "https://example.org/download",
                io = Dispatchers.Unconfined,
            )
        }

        init {
            platform.inspector = { f -> if (f.length() == bytes.size.toLong()) ApkInfo(PKG, 5, setOf(CERT_A)) else null }
        }
    }

    @Test fun checkDownloadVerifyInstall() = runBlocking {
        val rig = Rig()
        val c = rig.controller
        assertEquals(UpdateState.Available(rel, false, 0), c.checkNow())
        assertEquals(rig.platform.now, c.settings.lastCheckAtMs)
        val ready = c.download()
        assertTrue(ready is UpdateState.ReadyToInstall)
        val path = (ready as UpdateState.ReadyToInstall).apkPath
        assertEquals(Fingerprints.sha256(bytes), Fingerprints.sha256(File(path)))
        assertEquals(UpdateState.Installing(rel, path), c.install())
        assertEquals(listOf(File(path)), rig.installs)
        c.onInstallerStatus(InstallStatus.PENDING_USER_ACTION, null)
        assertEquals(UpdateState.Installing(rel, path, awaitingUser = true), c.state.value)
        c.onInstallerStatus(InstallStatus.SUCCESS, null)
        assertEquals(UpdateState.Installed(rel), c.state.value)
    }

    @Test fun upToDateDowngradeAndHalt() = runBlocking {
        assertEquals(UpdateState.UpToDate(NoUpdateReason.UP_TO_DATE), Rig(platform = FakePlatform(app = installed(5))).controller.checkNow())
        assertEquals(UpdateState.UpToDate(NoUpdateReason.UP_TO_DATE), Rig(platform = FakePlatform(app = installed(9))).controller.checkNow())
        assertEquals(UpdateState.UpToDate(NoUpdateReason.HALTED), Rig(manifest = { UpdateManifest(1, PKG, true, null, listOf(rel)) }).controller.checkNow())
    }

    @Test fun checkFailuresNameTheError() = runBlocking {
        val unreachable = Rig(manifest = { throw IOException("dns") }).controller
        assertEquals(UpdateError.SOURCE_UNREACHABLE, (unreachable.checkNow() as UpdateState.Failed).error)
        assertEquals("https://example.org/download", unreachable.downloadPageUrl)
        assertEquals("a failed check is not recorded as a check", 0L, unreachable.settings.lastCheckAtMs)
        val bad = Rig(manifest = { ManifestParser.parse("<html>") }).controller
        assertEquals(UpdateError.MANIFEST_INVALID, (bad.checkNow() as UpdateState.Failed).error)
    }

    @Test fun meteredNetworkNeedsTheUsersSay() = runBlocking {
        val rig = Rig(platform = FakePlatform(metered = true))
        val c = rig.controller
        assertEquals(UpdateState.Available(rel, true, 0), c.checkNow())
        assertEquals(UpdateState.Available(rel, true, 0), c.download(allowMetered = false))
        assertTrue("nothing was fetched", rig.fetcher.requests.isEmpty())
        assertTrue(c.download(allowMetered = true) is UpdateState.ReadyToInstall)
    }

    @Test fun corruptedDownloadIsDeletedAndNeverInstalled() = runBlocking {
        val rig = Rig()
        rig.fetcher.bodies[rel.apk.url] = bytes.copyOf().also { it[7] = 0x55 }
        rig.fetcher.bodies.remove(rel.apk.mirrors[0])
        val c = rig.controller
        c.checkNow()
        val s = c.download()
        assertEquals(UpdateState.Failed(UpdateError.HASH_MISMATCH, rel), s)
        assertTrue(rig.dir.listFiles()!!.isEmpty())
        assertEquals(s, c.install())
        assertTrue(rig.installs.isEmpty())
    }

    @Test fun foreignSignerIsRefusedBeforeTheInstaller() = runBlocking {
        val rig = Rig()
        rig.platform.inspector = { ApkInfo(PKG, 5, setOf(CERT_B)) }
        val c = rig.controller
        c.checkNow()
        assertEquals(UpdateState.Failed(UpdateError.CERT_MISMATCH, rel), c.download())
        assertTrue(rig.installs.isEmpty())
        assertTrue(rig.dir.listFiles()!!.isEmpty())
    }

    @Test fun fileSwappedAfterVerificationIsCaughtAtInstall() = runBlocking {
        val rig = Rig()
        val c = rig.controller
        c.checkNow()
        val ready = c.download() as UpdateState.ReadyToInstall
        File(ready.apkPath).writeBytes(bytes.copyOf().also { it[0] = 1 })
        assertEquals(UpdateState.Failed(UpdateError.HASH_MISMATCH, rel), c.install())
        assertTrue(rig.installs.isEmpty())
        assertFalse(File(ready.apkPath).exists())
    }

    @Test fun partialFileIsResumedAcrossRestarts() = runBlocking {
        val rig = Rig()
        rig.fetcher.breakAfterBytes = 20_000
        val c = rig.controller
        c.checkNow()
        assertEquals(UpdateError.DOWNLOAD_FAILED, (c.download() as UpdateState.Failed).error)
        assertEquals(20_000L, c.partFile(5).length())
        // "Restart": a new check reports the partial bytes, then the download continues from there.
        assertEquals(UpdateState.Available(rel, false, 20_000), c.checkNow())
        assertTrue(c.download() is UpdateState.ReadyToInstall)
        assertTrue(rig.fetcher.requests.any { it.second["Range"] == "bytes=20000-" })
    }

    @Test fun finishedVerifiedFileIsOfferedWithoutDownloadingAgain() = runBlocking {
        val rig = Rig()
        val c = rig.controller
        c.checkNow(); c.download()
        val before = rig.fetcher.requests.size
        val s = c.checkNow()
        assertTrue(s is UpdateState.ReadyToInstall)
        assertEquals(before, rig.fetcher.requests.size)
        // A kept file that no longer verifies is dropped and the release is offered for download.
        c.apkFile(5).writeBytes(ByteArray(bytes.size))
        assertEquals(UpdateState.Available(rel, false, 0), c.checkNow())
        assertFalse(c.apkFile(5).exists())
    }

    @Test fun cancellationKeepsThePartialFile() = runBlocking {
        val rig = Rig()
        rig.downloader = ApkDownloader { req, progress ->
            req.partFile.writeBytes(bytes.copyOf(12_345))
            progress(12_345, req.expectedSize)
            throw CancellationException("user stopped")
        }
        val c = rig.controller
        c.checkNow()
        try {
            c.download()
            fail("cancellation propagates")
        } catch (e: CancellationException) {
        }
        assertEquals(UpdateState.Available(rel, false, 12_345), c.state.value)
        assertEquals(12_345L, c.partFile(5).length())
    }

    @Test fun refusedInstallKeepsApkAndDoesNotRetryByItself() = runBlocking {
        val rig = Rig()
        val c = rig.controller
        c.checkNow()
        val path = (c.download() as UpdateState.ReadyToInstall).apkPath
        c.install()
        c.onInstallerStatus(InstallStatus.FAILURE_BLOCKED, "INSTALL_FAILED_VERIFICATION_FAILURE")
        val failed = c.state.value as UpdateState.Failed
        assertEquals(UpdateError.INSTALL_BLOCKED, failed.error)
        assertEquals(path, failed.apkPath)
        assertTrue(File(path).exists())
        assertEquals("one attempt only", 1, rig.installs.size)
        // The user may try again explicitly.
        assertTrue(c.install() is UpdateState.Installing)
        assertEquals(2, rig.installs.size)
    }

    @Test fun installPermissionMissingAndInstallerErrors() = runBlocking {
        val rig = Rig(platform = FakePlatform(mayInstall = false))
        val c = rig.controller
        c.checkNow(); c.download()
        assertTrue(c.install() is UpdateState.NeedsInstallPermission)
        assertTrue(rig.installs.isEmpty())
        rig.platform.mayInstall = true
        rig.installerError = SecurityException("no")
        assertEquals(UpdateError.INSTALL_BLOCKED, (c.install() as UpdateState.Failed).error)
        rig.installerError = IOException("session")
        assertEquals(UpdateError.INSTALL_FAILED, (c.install() as UpdateState.Failed).error)
        rig.installerError = null
        assertTrue(c.install() is UpdateState.Installing)
    }

    @Test fun periodicCheckRespectsSettings() = runBlocking {
        val rig = Rig()
        val c = rig.controller
        assertEquals("off until the user enables it", UpdateState.Idle, c.checkIfDue())
        c.settings.autoCheckEnabled = true
        rig.platform.metered = true
        assertEquals("Wi-Fi only by default", UpdateState.Idle, c.checkIfDue())
        rig.platform.metered = false
        assertTrue(c.checkIfDue() is UpdateState.Available)
        c.dismiss()
        assertEquals("not again within the interval", UpdateState.Idle, c.checkIfDue())
        rig.platform.now += CheckPolicy.DEFAULT_INTERVAL_MS + 1
        assertTrue(c.checkIfDue() is UpdateState.Available)
        // Skip: periodic checks stay quiet, a manual check still offers the version.
        c.skipAvailableVersion()
        assertEquals(5L, c.settings.skippedVersionCode)
        rig.platform.now += CheckPolicy.DEFAULT_INTERVAL_MS + 1
        assertEquals(UpdateState.UpToDate(NoUpdateReason.SKIPPED_BY_USER), c.checkIfDue())
        assertTrue(c.checkNow(manual = true) is UpdateState.Available)
    }

    @Test fun settingsDefaultsAndInstallId() {
        val s = UpdateSettings(MapStore())
        assertFalse(s.autoCheckEnabled)
        assertTrue(s.wifiOnly)
        assertEquals("stable", s.channel)
        assertEquals(s.installId, s.installId)
        assertNull(MapStore().get("installId"))
    }

    @Test fun cleanUpRemovesOldAndForeignFiles() = runBlocking {
        val rig = Rig(platform = FakePlatform(app = installed(5)))
        val c = rig.controller
        rig.dir.mkdirs()
        File(rig.dir, "update-4.apk").writeBytes(ByteArray(3))
        File(rig.dir, "update-5.apk.part").writeBytes(ByteArray(3))
        File(rig.dir, "update-6.apk.part").writeBytes(ByteArray(3))
        File(rig.dir, "junk.tmp").writeBytes(ByteArray(3))
        c.cleanUp()
        assertEquals(listOf("update-6.apk.part"), rig.dir.listFiles()!!.map { it.name })
    }
}
