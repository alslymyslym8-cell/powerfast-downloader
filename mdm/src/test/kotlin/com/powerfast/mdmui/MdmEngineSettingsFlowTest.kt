package com.powerfast.mdmui

import com.powerfast.mdm.MdmClient
import com.powerfast.mdm.MdmDownloads
import com.powerfast.mdm.MdmEngineSettings
import com.powerfast.mdm.MdmException
import com.powerfast.mdm.MdmProxyRoute
import com.powerfast.mdm.MdmSettingsFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList

/**
 * The host's restart-to-apply flow, the fail-closed proxy hold, the network rule and the pairing switch, against
 * an engine stand-in on a real loopback socket. The settings store records what it is asked and whether the
 * engine stand-in was running at that moment (it must never be).
 */
class MdmEngineSettingsFlowTest {
    private val root = tempDir()
    private val folders = foldersIn(root)
    private val engine = FakeEngine(folders.data)
    private val native = FakeNative(onStart = { engine.listen() }, onStop = { engine.close() })
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val client = MdmClient(folders.data, timeoutMillis = 2_000)
    private val core = MdmEngineCore(native, folders, client::isRunning, client::turnApiOn, startTimeoutMs = 5_000, probeEveryMs = 20, stopTimeoutMs = 400)

    /** What the "file" holds, as [MdmSettingsFile] would; [events] in the order things happened. */
    private inner class Store : MdmSettingsPort {
        @Volatile var held: MdmEngineSettings? = null
        @Volatile var failWrites = false
        val writtenWhileRunning = CopyOnWriteArrayList<MdmEngineSettings>()

        override fun isApplied(settings: MdmEngineSettings): Boolean = held == settings

        override fun apply(settings: MdmEngineSettings) {
            if (File(folders.data, "ipc.json").exists()) writtenWhileRunning += settings
            if (failWrites) throw MdmException("The engine's settings could not be written (IOException).", "settings-not-written")
            native.calls += "write"
            held = settings
        }
    }

    private val store = Store()
    private val gate = MdmNetworkGate()
    private val host = MdmEngineHost(core, MdmDownloads(client), scope, activeMs = 30, idleMs = 200, settings = store, gate = gate)

    @After
    fun tearDown() {
        scope.cancel()
        engine.close()
    }

    private suspend fun awaitState(s: MdmEngineState) = withTimeout(10_000) { host.state.first { it == s } }
    private suspend fun awaitHold(h: MdmHold) = withTimeout(10_000) { host.hold.first { it == h } }
    private suspend fun awaitCalls(n: Int) = withTimeout(10_000) { while (native.calls.size < n) delay(10) }
    private suspend fun await(what: String, test: () -> Boolean) = try {
        withTimeout(10_000) { while (!test()) delay(10) }
    } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
        throw AssertionError("timed out waiting for $what; requests: ${actions()}")
    }

    private fun actions() = engine.requests.filter { it.containsKey("action") }.map { "${it["action"]}:${it["ids"] ?: it["queue"]}" }

    private val socks = MdmProxyRoute.of("socks5://ann:pw@10.0.0.2:1080")

    private val transferring = """{"downloads":[
        {"id":1,"url":"https://example.com/a.bin","file":"a.bin","status":"Downloading","size":1000,"downloaded":250,"speed":50},
        {"id":2,"url":"https://example.com/b.bin","file":"b.bin","status":"Stopped","size":10,"downloaded":0},
        {"id":3,"url":"https://example.com/c.bin","file":"c.bin","status":"Downloading","size":10,"downloaded":0},
        {"id":4,"url":"https://example.com/d.bin","file":"d.bin","status":"Queued","size":10,"downloaded":0}
        ],"speed":50,"queues":[{"name":"Main download queue","running":true,"ids":[3,4]},{"name":"Synchronization queue","running":false,"ids":[]}],"categories":[]}"""

    private val allPaused = transferring.replace("Downloading", "Stopped").replace("\"running\":true", "\"running\":false")

    @Test
    fun `the first start writes the settings before the engine starts`(): Unit = runBlocking {
        host.setSpeedLimit(512 * 1024)
        host.setProxyRoute(MdmProxyRoute.Direct)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        assertEquals(listOf("write", "start"), native.calls.toList())
        assertEquals(MdmEngineSettings(MdmProxyRoute.Direct, 512 * 1024, false), store.held)
        assertTrue(store.writtenWhileRunning.isEmpty())
        assertNull(host.settingsError.value)
        assertFalse(host.proxied.value)
    }

    @Test
    fun `nothing restarts when no value changed`(): Unit = runBlocking {
        host.setProxyRoute(MdmProxyRoute.Direct)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        // The same values again, and the proxy delivered again as the runtime does.
        host.setSpeedLimit(null)
        host.setSpeedLimit(0)
        host.setRemoteControl(false)
        host.setProxyRoute(MdmProxyRoute.Direct)
        host.retry()
        delay(400)
        assertEquals(listOf("write", "start"), native.calls.toList())
        assertEquals(MdmEngineState.Running, host.state.value)
    }

    @Test
    fun `a changed limit restarts the engine and starts again what was transferring`(): Unit = runBlocking {
        engine.list = transferring
        host.setProxyRoute(MdmProxyRoute.Direct)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        withTimeout(5_000) { host.activeCount.first { it == 3 } } // 1 and 3 transfer, 4 waits in the running queue
        // The engine reads its list again after a restart with everything stopped and no queue running.
        native.onStart = { engine.list = allPaused; engine.listen() }
        host.setSpeedLimit(1024 * 1024)
        awaitCalls(5)
        await("the downloads started again") { actions().containsAll(listOf("start_queue:Main download queue", "start:[1]")) }
        assertEquals(listOf("write", "start", "stop", "write", "start"), native.calls.toList())
        assertEquals(1024L * 1024, store.held?.speedLimitBytesPerSecond)
        assertTrue("never written while the engine ran", store.writtenWhileRunning.isEmpty())
        // Exactly those: not the download the user had paused (2), and 3 and 4 through their queue.
        assertEquals(listOf("start_queue:Main download queue", "start:[1]"), actions())
        awaitState(MdmEngineState.Running)
    }

    @Test
    fun `a SOCKS5 proxy is written and the engine runs - another kind holds it`(): Unit = runBlocking {
        host.setProxyRoute(socks)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        assertEquals(MdmHold.NONE, host.hold.value)
        assertEquals(socks, store.held?.proxy)
        assertTrue(host.proxied.value)
        host.setProxyRoute(MdmProxyRoute.of("http://10.0.0.2:8080"))
        awaitState(MdmEngineState.Stopped)
        assertEquals(MdmHold.PROXY_SET, host.hold.value)
        assertFalse(host.proxied.value)
        assertEquals("nothing is written for a proxy the engine cannot take", socks, store.held?.proxy)
    }

    @Test
    fun `a proxy set while running stops the engine before anything else and the engine never runs without it`(): Unit = runBlocking {
        engine.list = transferring
        host.setProxyRoute(MdmProxyRoute.Direct)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        withTimeout(5_000) { host.activeCount.first { it == 3 } }
        val before = engine.requests.size
        store.failWrites = true
        host.setProxyRoute(socks)
        awaitHold(MdmHold.PROXY_NOT_APPLIED)
        awaitState(MdmEngineState.Stopped)
        // Stopped, the write failed, and it was not started again: fail closed.
        assertEquals(listOf("write", "start", "stop"), native.calls.toList())
        assertTrue(host.settingsError.value!!.contains("could not be written"))
        assertFalse("no login in the error", host.settingsError.value!!.contains("pw"))
        assertTrue("nothing was asked of the engine on the old route after the change", engine.requests.drop(before).none { it.containsKey("action") || it.containsKey("url") })
        // A retry that still fails stays held; once the write works the engine starts and goes on.
        host.retry()
        delay(300)
        assertEquals(MdmHold.PROXY_NOT_APPLIED, host.hold.value)
        assertEquals(listOf("write", "start", "stop"), native.calls.toList())
        store.failWrites = false
        native.onStart = { engine.list = allPaused; engine.listen() }
        host.retry()
        awaitState(MdmEngineState.Running)
        awaitHold(MdmHold.NONE)
        await("what was transferring before the change") { actions().containsAll(listOf("start_queue:Main download queue", "start:[1]")) }
        assertNull(host.settingsError.value)
        assertEquals(socks, store.held?.proxy)
        assertTrue(store.writtenWhileRunning.isEmpty())
    }

    @Test
    fun `an engine that does not stop keeps its settings file untouched and a proxy holds`(): Unit = runBlocking {
        host.setProxyRoute(MdmProxyRoute.Direct)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        native.onStop = {} // the engine goes on saving its list: ipc.json stays
        host.setProxyRoute(socks)
        awaitHold(MdmHold.PROXY_NOT_APPLIED)
        assertEquals(MdmProxyRoute.Direct, store.held?.proxy)
        assertTrue(host.settingsError.value!!.contains("did not stop"))
        assertEquals(listOf("write", "start", "stop"), native.calls.toList())
    }

    @Test
    fun `without a settings store a SOCKS5 proxy holds the engine as before`(): Unit = runBlocking {
        val plain = MdmEngineHost(core, MdmDownloads(client), scope, activeMs = 30, idleMs = 200)
        plain.setProxyRoute(socks)
        plain.setEnabled(true)
        delay(300)
        assertEquals(MdmHold.PROXY_SET, plain.hold.value)
        assertTrue(native.calls.isEmpty())
        assertFalse(plain.proxied.value)
    }

    @Test
    fun `the pairing switch turns the remote control on with a restart - and stays off behind a proxy`(): Unit = runBlocking {
        host.setProxyRoute(MdmProxyRoute.Direct)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        assertEquals(false, store.held?.remoteControl)
        host.setRemoteControl(true)
        awaitCalls(5)
        awaitState(MdmEngineState.Running)
        assertEquals(listOf("write", "start", "stop", "write", "start"), native.calls.toList())
        assertEquals(true, store.held?.remoteControl)
        // With the remote control on, the engine answers the Devices tab's calls.
        engine.answer = { q -> if (q["pair"] == true) """{"code":"12345678","minutes":10,"urls":["https://192.168.1.5:8463/"]}""" else null }
        assertEquals("12345678", host.call { it.newPairCode() }.getOrThrow().code)
        // A proxy: the remote control is written off again, whatever the switch says.
        host.setProxyRoute(socks)
        awaitCalls(8)
        awaitState(MdmEngineState.Running)
        assertEquals(false, store.held?.remoteControl)
        assertEquals(socks, store.held?.proxy)
    }

    @Test
    fun `the network rule pauses what transfers and starts exactly that again`(): Unit = runBlocking {
        engine.list = transferring
        host.setProxyRoute(MdmProxyRoute.Direct)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        withTimeout(5_000) { host.activeCount.first { it == 3 } }
        assertTrue(actions().isEmpty())
        // The engine stand-in does what it is asked, as the engine does.
        engine.answer = { q ->
            when (q["action"]) {
                "stop_queue", "pause" -> { engine.list = allPaused; null }
                "start_queue", "start" -> { engine.list = transferring; null }
                else -> null
            }
        }
        host.setNetworkAllowed(false)
        await("the pause") { actions().containsAll(listOf("stop_queue:Main download queue", "pause:[1]")) }
        assertTrue(host.networkBlocked.value)
        withTimeout(5_000) { host.activeCount.first { it == 0 } }
        delay(200) // more polls while blocked: nothing more to pause
        assertEquals(listOf("stop_queue:Main download queue", "pause:[1]"), actions())
        assertEquals(setOf(1L), gate.heldIds)

        host.setNetworkAllowed(true)
        await("the resume") { actions().size >= 4 }
        assertEquals(listOf("stop_queue:Main download queue", "pause:[1]", "start_queue:Main download queue", "start:[1]"), actions())
        assertFalse(host.networkBlocked.value)
        assertTrue(gate.heldIds.isEmpty() && gate.heldQueues.isEmpty())
        delay(200)
        assertEquals(4, actions().size)
    }

    @Test
    fun `a settings restart while the network is not allowed leaves the downloads for the gate`(): Unit = runBlocking {
        engine.list = transferring
        host.setProxyRoute(MdmProxyRoute.Direct)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        withTimeout(5_000) { host.activeCount.first { it == 3 } }
        // The change and the network loss arrive together: the restart finds the downloads still transferring.
        native.onStart = { engine.list = allPaused; engine.listen() }
        host.setSpeedLimit(64 * 1024)
        host.setNetworkAllowed(false)
        awaitCalls(5)
        awaitState(MdmEngineState.Running)
        delay(300)
        assertTrue("nothing is started while the rule forbids it: ${actions()}", actions().none { it.startsWith("start") })
        host.setNetworkAllowed(true)
        await("the resume") { actions().containsAll(listOf("start_queue:Main download queue", "start:[1]")) }
    }

    @Test
    fun `the real settings file behind the host`(): Unit = runBlocking {
        val file = MdmSettingsFile(folders.data)
        val real = MdmEngineHost(
            core, MdmDownloads(client), scope, activeMs = 30, idleMs = 200,
            settings = object : MdmSettingsPort {
                override fun isApplied(settings: MdmEngineSettings) = file.isApplied(settings)
                override fun apply(settings: MdmEngineSettings) = file.apply(settings)
            },
        )
        real.setSpeedLimit(300 * 1024)
        real.setProxyRoute(socks)
        real.setEnabled(true)
        withTimeout(10_000) { real.state.first { it == MdmEngineState.Running } }
        val text = File(folders.data, "downloads.json").readText()
        assertTrue(text.contains("\"proxy_mode\":3") && text.contains("\"proxy_host\":\"10.0.0.2\"") && text.contains("\"torrent_proxy\":true"))
        assertTrue(text.contains("\"global_limit_on\":true") && text.contains("\"global_limit_kb\":300"))
        assertTrue(text.contains("\"remote_on\":false"))
        // An unreadable list file with a proxy wanted: held, and the file is left as it is.
        real.setEnabled(false)
        withTimeout(10_000) { real.state.first { it == MdmEngineState.Stopped } }
        File(folders.data, "downloads.json").writeText("{ not json")
        real.setSpeedLimit(null)
        real.setEnabled(true)
        withTimeout(10_000) { real.hold.first { it == MdmHold.PROXY_NOT_APPLIED } }
        assertEquals("{ not json", File(folders.data, "downloads.json").readText())
        assertEquals(MdmEngineState.Stopped, real.state.value)
    }
}
