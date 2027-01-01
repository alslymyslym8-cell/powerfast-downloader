package com.powerfast.mdmui

import com.powerfast.mdm.MdmException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MdmEngineCoreTest {
    private val root = tempDir()

    /** A clock that only moves when the core sleeps: the time-out runs without waiting. */
    private class Clock {
        var now = 0L
        val sleep: (Long) -> Unit = { now += it }
    }

    private fun core(
        native: FakeNative,
        answersAfterProbes: Int? = 0,
        apiFails: Boolean = false,
        clock: Clock = Clock(),
        folders: MdmFolders = foldersIn(root),
        log: MutableList<String> = mutableListOf(),
    ): MdmEngineCore {
        var probes = 0
        return MdmEngineCore(
            native = native,
            folders = folders,
            isRunning = { log += "probe"; answersAfterProbes != null && probes++ >= answersAfterProbes },
            turnApiOn = { log += "api"; if (apiFails) throw MdmException("The engine refused the request.", "denied") },
            now = { clock.now },
            sleep = clock.sleep,
            startTimeoutMs = 1_000,
            probeEveryMs = 100,
        )
    }

    @Test
    fun `without the library nothing is called and the state says so`() {
        val native = FakeNative(available = false)
        val c = core(native)
        assertEquals(MdmEngineState.Stopped, c.state.value)
        assertEquals(MdmEngineState.NotIncluded, c.start())
        assertEquals(MdmEngineState.NotIncluded, c.state.value)
        assertEquals(MdmEngineState.NotIncluded, c.stop())
        assertTrue(native.calls.isEmpty())
        assertFalse(core(FakeNative(available = false)).checkIncluded())
    }

    @Test
    fun `a library that fails to load counts as not included`() {
        val native = object : MdmNativePort {
            override val available: Boolean get() = throw UnsatisfiedLinkError("no pfmdm")
            override fun start(dataDir: String, downloadsDir: String, cacheDir: String) = 0
            override fun stop() = Unit
        }
        val c = MdmEngineCore(native, foldersIn(root), isRunning = { true }, turnApiOn = {})
        assertEquals(MdmEngineState.NotIncluded, c.start())
    }

    @Test
    fun `start makes the folders waits for the engine and turns the API on once`() {
        val native = FakeNative()
        val log = mutableListOf<String>()
        val clock = Clock()
        val c = core(native, answersAfterProbes = 3, clock = clock, log = log)
        assertEquals(MdmEngineState.Running, c.start())
        val f = foldersIn(root)
        assertTrue(f.data.isDirectory && f.downloads.isDirectory && f.cache.isDirectory)
        assertEquals(listOf("start"), native.calls.toList())
        assertEquals(listOf("probe", "probe", "probe", "probe", "api"), log)
        assertEquals(300L, clock.now)
        // Already running: nothing is started or turned on again.
        assertEquals(MdmEngineState.Running, c.start())
        assertEquals(listOf("start"), native.calls.toList())
        assertEquals(1, log.count { it == "api" })
    }

    @Test
    fun `a start code other than 0 fails with the code`() {
        val native = FakeNative(startCode = 7)
        val c = core(native)
        assertEquals(MdmEngineState.Failed(MdmFailure.START_CODE, "7"), c.start())
    }

    @Test
    fun `an engine that never answers times out and is asked to stop`() {
        val native = FakeNative()
        val clock = Clock()
        val c = core(native, answersAfterProbes = null, clock = clock)
        assertEquals(MdmEngineState.Failed(MdmFailure.TIMEOUT), c.start())
        assertEquals(listOf("start", "stop"), native.calls.toList())
        assertEquals(1_000L, clock.now)
        // Try again works once the engine answers.
        val c2 = core(FakeNative())
        assertEquals(MdmEngineState.Running, c2.start())
    }

    @Test
    fun `an API that cannot be turned on is a failure with the client's words`() {
        val native = FakeNative()
        val c = core(native, apiFails = true)
        assertEquals(MdmEngineState.Failed(MdmFailure.API, "The engine refused the request."), c.start())
        assertEquals(listOf("start", "stop"), native.calls.toList())
    }

    @Test
    fun `a missing native entry point is a failure not a crash`() {
        val c = core(FakeNative(throwOnStart = UnsatisfiedLinkError("start")))
        assertEquals(MdmEngineState.Failed(MdmFailure.NATIVE, "UnsatisfiedLinkError"), c.start())
    }

    @Test
    fun `a folder that cannot be made fails before the engine is started`() {
        val blocker = File(root, "file").apply { writeText("x") }
        val native = FakeNative()
        val c = core(native, folders = MdmFolders(File(root, "data"), File(blocker, "downloads"), File(root, "cache")))
        assertEquals(MdmEngineState.Failed(MdmFailure.FOLDERS, "downloads"), c.start())
        assertTrue(native.calls.isEmpty())
    }

    @Test
    fun `stop asks the engine once and a second stop does nothing`() {
        val native = FakeNative()
        val c = core(native)
        c.start()
        assertEquals(MdmEngineState.Stopped, c.stop())
        assertEquals(MdmEngineState.Stopped, c.stop())
        assertEquals(listOf("start", "stop"), native.calls.toList())
    }
}
