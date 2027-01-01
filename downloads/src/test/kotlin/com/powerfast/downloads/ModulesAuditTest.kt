package com.powerfast.downloads

import com.powerfast.core.net.ProxySpec
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test
import java.util.Collections

/** Audit MODULES-03 / MODULES-06: ordered hosted-work callbacks and the fail-closed stored proxy. Pure JVM. */
class ModulesAuditTest {

    // ---- MODULES-06: a stored proxy that cannot be read never becomes "direct"

    private val failingDecrypt: (String) -> String? = { null }

    @Test fun noProxyStoredStaysDirect() {
        assertNull(ProxySecret.plain(null, null, failingDecrypt))
        assertNull(ProxySecret.plain("", null, failingDecrypt))
    }

    @Test fun readableProxyIsReturned() {
        assertEquals("socks5://h:1080", ProxySecret.plain("cipher", null) { "socks5://h:1080" })
    }

    @Test fun undecryptableProxyIsUnreadableNotDirect() {
        assertEquals(ProxySecret.UNREADABLE, ProxySecret.plain("cipher", null, failingDecrypt))
    }

    @Test fun memoryOnlyProxyAfterRestartIsUnreadable() {
        assertEquals(ProxySecret.UNREADABLE, ProxySecret.plain(ProxySecret.MEMORY_ONLY, null, failingDecrypt))
        assertEquals("http://p:8080", ProxySecret.plain(ProxySecret.MEMORY_ONLY, "http://p:8080", failingDecrypt))
    }

    @Test fun storedForm() {
        assertNull(ProxySecret.stored(null, null))
        assertEquals("c", ProxySecret.stored("http://p:8080", "c"))
        assertEquals(ProxySecret.MEMORY_ONLY, ProxySecret.stored("http://p:8080", null))
    }

    @Test fun unreadableIsRefusedByTheTransport() {
        try {
            ProxySpec.parse(ProxySecret.UNREADABLE)
            fail("the unreadable marker must not parse as a proxy or as direct")
        } catch (e: ProxySpec.InvalidProxyException) {
            // fail-closed
        }
    }

    // ---- MODULES-03: callbacks run one after another, in submission order

    @Test fun serialRunnerKeepsOrderAndSurvivesFailures() = runBlocking<Unit> {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val seen = Collections.synchronizedList(ArrayList<String>())
            val done = CompletableDeferred<Unit>()
            val r = SerialRunner(scope)
            r.submit { delay(100); seen += "released" } // slow first block (engine stop)
            r.submit { throw IllegalStateException("boom") }
            r.submit { seen += "attached" }
            r.submit { seen += "proxy"; done.complete(Unit) }
            withTimeout(5_000) { done.await() }
            assertEquals(listOf("released", "attached", "proxy"), seen.toList())
        } finally {
            scope.cancel()
        }
    }
}
