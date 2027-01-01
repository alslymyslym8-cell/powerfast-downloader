package com.powerfast.mdmui

import com.powerfast.mdm.MdmClient
import com.powerfast.mdm.MdmDownloads
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The host against an engine stand-in on a real loopback socket, through the real :mdm-bridge client. */
class MdmEngineHostTest {
    private val root = tempDir()
    private val folders = foldersIn(root)
    private val engine = FakeEngine(folders.data)
    private val native = FakeNative(onStart = { engine.listen() }, onStop = { engine.close() })
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val client = MdmClient(folders.data, timeoutMillis = 2_000)
    private val core = MdmEngineCore(native, folders, client::isRunning, client::turnApiOn, startTimeoutMs = 5_000, probeEveryMs = 20)
    private val host = MdmEngineHost(core, MdmDownloads(client), scope, activeMs = 30, idleMs = 400)

    @After
    fun tearDown() {
        scope.cancel()
        engine.close()
    }

    private fun lists() = engine.requests.count { it["query"] == "list" && engine.apiOn }

    private suspend fun awaitState(s: MdmEngineState) = withTimeout(10_000) { host.state.first { it == s } }

    private val oneRunning = """{"downloads":[
        {"id":1,"url":"https://example.com/a.bin","file":"a.bin","status":"Downloading","size":1000,"downloaded":250,"speed":50,"left":15},
        {"id":2,"url":"https://example.com/b.bin","file":"b.bin","status":"Stopped","size":10,"downloaded":0}
        ],"speed":50,"queues":[{"name":"","running":false,"ids":[]}],"categories":[{"key":"video"}],"free":123456}"""

    @Test
    fun `off by default - nothing is loaded started or read`(): Unit = runBlocking {
        host.setProxy(MdmProxy.NONE)
        delay(200)
        assertEquals(MdmHold.DISABLED, host.hold.value)
        assertEquals(MdmEngineState.Stopped, host.state.value)
        assertTrue(native.calls.isEmpty())
        assertTrue(engine.requests.isEmpty())
    }

    @Test
    fun `enabled waits for the proxy setting then starts and turns the API on`(): Unit = runBlocking {
        host.setEnabled(true)
        delay(200)
        assertEquals(MdmHold.PROXY_UNKNOWN, host.hold.value)
        assertTrue(native.calls.isEmpty())
        host.setProxy(MdmProxy.NONE)
        awaitState(MdmEngineState.Running)
        assertEquals(MdmHold.NONE, host.hold.value)
        assertEquals(1, engine.requests.count { it["api"] == true })
        assertNull(host.lastError.value)
    }

    @Test
    fun `the list is read about every interval while observed and slowly when idle and unobserved`(): Unit = runBlocking {
        engine.list = oneRunning.replace("Downloading", "Stopped")
        host.setProxy(MdmProxy.NONE)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        // Nobody collects and nothing is active: the idle interval (400 ms here).
        delay(300)
        val idle = lists()
        assertTrue("idle reads: $idle", idle in 1..2)
        // A collector: the active interval (30 ms here).
        val seen = launch { host.snapshot.collect { } }
        delay(600)
        val observed = lists() - idle
        assertTrue("observed reads: $observed", observed >= 5)
        assertEquals(2, host.snapshot.value?.downloads?.size)
        assertEquals(0, host.activeCount.value)
        seen.cancel()
        delay(200)
        val before = lists()
        delay(300)
        assertTrue("reads after the collector left: ${lists() - before}", lists() - before <= 2)
    }

    @Test
    fun `an active download keeps the fast poll without an observer and is counted`(): Unit = runBlocking {
        engine.list = oneRunning
        host.setProxy(MdmProxy.NONE)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        withTimeout(5_000) { host.activeCount.first { it == 1 } }
        val before = lists()
        delay(500)
        assertTrue("reads: ${lists() - before}", lists() - before >= 5)
        assertEquals(50L, host.snapshot.value?.bytesPerSecond)
        assertEquals(123456L, host.snapshot.value?.freeBytes)
    }

    @Test
    fun `a proxy set in the app stops the engine and clears the list`(): Unit = runBlocking {
        engine.list = oneRunning
        host.setProxy(MdmProxy.NONE)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        withTimeout(5_000) { host.activeCount.first { it == 1 } }
        host.setProxy(MdmProxy.SET)
        awaitState(MdmEngineState.Stopped)
        assertEquals(MdmHold.PROXY_SET, host.hold.value)
        assertEquals(listOf("start", "stop"), native.calls.toList())
        withTimeout(5_000) { host.activeCount.first { it == 0 } }
        withTimeout(5_000) { host.snapshot.first { it == null } }
        // The proxy is taken away again: the engine comes back.
        host.setProxy(MdmProxy.NONE)
        awaitState(MdmEngineState.Running)
    }

    @Test
    fun `turning the setting off stops the engine`(): Unit = runBlocking {
        host.setProxy(MdmProxy.NONE)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        host.setEnabled(false)
        awaitState(MdmEngineState.Stopped)
        assertEquals(MdmHold.DISABLED, host.hold.value)
    }

    @Test
    fun `a call goes to the engine and the list is read again - an engine error comes back in the result`(): Unit = runBlocking {
        host.setProxy(MdmProxy.NONE)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        engine.list = oneRunning
        assertTrue(host.call { it.pause(listOf(1L)) }.isSuccess)
        assertEquals("pause", engine.requests.last { it.containsKey("action") }["action"])
        assertEquals(2, host.snapshot.value?.downloads?.size)
        engine.answer = { q -> if (q.containsKey("url")) """{"error":"That address cannot be downloaded.","code":"cant"}""" else null }
        val r = host.call { it.add(MdmLinks.request("https://example.com/x", "", MdmLinks.Checksum.None, false)) }
        assertEquals("That address cannot be downloaded.", r.exceptionOrNull()?.message)
    }

    @Test
    fun `a call while the engine is not running fails without touching a socket`(): Unit = runBlocking {
        val r = host.call { it.clearFinished() }
        assertTrue(r.isFailure)
        assertTrue(engine.requests.isEmpty())
    }

    @Test
    fun `an engine that does not come up is a failure with a last error and retry starts it`(): Unit = runBlocking {
        native.onStart = {}
        val slow = MdmEngineCore(native, folders, client::isRunning, client::turnApiOn, startTimeoutMs = 200, probeEveryMs = 20)
        val h = MdmEngineHost(slow, MdmDownloads(client), scope, activeMs = 30, idleMs = 400)
        h.setProxy(MdmProxy.NONE)
        h.setEnabled(true)
        // Waited for by value: reading state.value after the wait would race the host's next step.
        withTimeout(10_000) { h.state.first { it == MdmEngineState.Failed(MdmFailure.TIMEOUT) } }
        withTimeout(5_000) { h.lastError.first { it == "TIMEOUT" } }
        native.onStart = { engine.listen() }
        h.retry()
        withTimeout(10_000) { h.state.first { it == MdmEngineState.Running } }
        withTimeout(5_000) { h.lastError.first { it == null } }
    }

    @Test
    fun `pause all stops what runs and resume starts just that again`(): Unit = runBlocking {
        engine.list = oneRunning
        host.setProxy(MdmProxy.NONE)
        host.setEnabled(true)
        awaitState(MdmEngineState.Running)
        val stopped = host.pauseAll()
        assertEquals(MdmResume(ids = listOf(1L)), stopped)
        engine.list = oneRunning.replace("Downloading", "Stopped")
        host.refresh()
        val before = engine.requests.size
        host.resume(stopped)
        val sent = engine.requests.drop(before).filter { it["query"] != "list" }.toString()
        assertTrue(sent, "1" in sent && "2" !in sent.replace("token", ""))
    }
}
