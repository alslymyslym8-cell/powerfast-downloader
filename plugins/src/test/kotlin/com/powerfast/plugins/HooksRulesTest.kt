package com.powerfast.plugins

import com.powerfast.plugins.rules.ActionType
import com.powerfast.plugins.rules.Delivery
import com.powerfast.plugins.rules.Event
import com.powerfast.plugins.rules.EventType
import com.powerfast.plugins.rules.RuleEngine
import com.powerfast.plugins.rules.RuleException
import com.powerfast.plugins.rules.RuleParser
import com.powerfast.plugins.rules.WebhookTarget
import com.powerfast.plugins.rules.Webhooks
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.IOException

class HooksRulesTest {
    private val keys = Fixtures.keyPair()
    private val trust = TrustStore(mapOf("pub1" to keys.public))
    private val hookCaps = listOf("hook.beforeCreate", "hook.beforeFinalize", "hook.afterComplete", "hook.onError")

    private fun registryWith(vararg ids: Pair<String, Int>): PluginRegistry {
        val r = PluginRegistry(trust)
        ids.forEach { (id, prio) ->
            r.install(Fixtures.pkg(Fixtures.manifest(id = id, kind = "event-rules", caps = hookCaps, hosts = listOf("https://files.example.org/*"),
                entry = "rules.json", extra = ""","priority":$prio"""), keys, files = mapOf("rules.json" to "[]".toByteArray())), true)
        }
        return r
    }

    private val task = HookTask("t1", "https://secret.example.net/f.zip?token=abcdef", "f.zip", "application/zip", 10, null)

    @Test
    fun hooksRunInPriorityOrderAndMayRenameOnly() {
        val r = registryWith("org.a.low" to 1, "org.b.high" to 9)
        val d = HookDispatcher(r)
        val seen = ArrayList<String>()
        d.register("org.a.low", HookHandler { _, t -> seen += "low:${t.fileName}"; HookResult.Change(addTags = setOf("x")) })
        d.register("org.b.high", HookHandler { _, t -> seen += "high:${t.fileName}"; HookResult.Change(fileName = "renamed.zip", folderLabel = "Archives") })
        val out = d.dispatch(HookPoint.BEFORE_FINALIZE, task)
        assertEquals(listOf("high:f.zip", "low:renamed.zip"), seen)
        assertEquals("renamed.zip", out.task.fileName)
        assertEquals("Archives", out.task.folderLabel)
        assertEquals(setOf("x"), out.task.tags)
        assertNull(out.vetoedBy)
    }

    @Test
    fun unsafeNamesFromHooksAreRejected() {
        val r = registryWith("org.a.hook" to 0)
        val d = HookDispatcher(r)
        for (bad in listOf("../../etc/passwd", "a/b.zip", "C:\\x.exe", "", "..", "x\u0000y", "a\u202Egpj.exe")) {
            d.register("org.a.hook", HookHandler { _, _ -> HookResult.Change(fileName = bad) })
            assertEquals("f.zip", d.dispatch(HookPoint.BEFORE_CREATE, task).task.fileName)
        }
        assertTrue(r.defects("org.a.hook").any { it.code == "hook-bad-name" })
    }

    @Test
    fun vetoIsOnlyHonouredBeforeCreate() {
        val r = registryWith("org.a.hook" to 0)
        val d = HookDispatcher(r)
        d.register("org.a.hook", HookHandler { _, _ -> HookResult.Veto("not wanted") })
        assertEquals("org.a.hook", d.dispatch(HookPoint.BEFORE_CREATE, task).vetoedBy)
        assertNull(d.dispatch(HookPoint.AFTER_COMPLETE, task).vetoedBy)
        assertNull(d.dispatch(HookPoint.BEFORE_FINALIZE, task).vetoedBy)
    }

    @Test
    fun throwingOrSlowHooksNeverStopTheDownloadAndBreakThePlugin() {
        val r = registryWith("org.a.bad" to 5, "org.b.good" to 1)
        var now = 0L
        val d = HookDispatcher(r, budgetMillis = 100, nanoTime = { now })
        d.register("org.a.bad", HookHandler { _, _ -> throw IllegalStateException("boom") })
        d.register("org.b.good", HookHandler { _, _ -> HookResult.Change(fileName = "ok.zip") })
        repeat(3) { assertEquals("ok.zip", d.dispatch(HookPoint.BEFORE_CREATE, task).task.fileName) }
        assertEquals(PluginState.BROKEN, r.get("org.a.bad")!!.state)
        d.register("org.b.good", HookHandler { _, _ -> now += 500_000_000; HookResult.Change(fileName = "late.zip") })
        assertEquals("f.zip", d.dispatch(HookPoint.BEFORE_CREATE, task).task.fileName)
    }

    @Test
    fun hooksSeeRedactedUrlsUnlessTheirHostPermissionCoversThem() {
        val r = registryWith("org.a.hook" to 0)
        val d = HookDispatcher(r)
        val urls = ArrayList<String>()
        d.register("org.a.hook", HookHandler { _, t -> urls += t.url; HookResult.Continue })
        d.dispatch(HookPoint.AFTER_COMPLETE, task)
        d.dispatch(HookPoint.AFTER_COMPLETE, task.copy(url = "https://files.example.org/a.zip?token=abcdef"))
        assertFalse(urls[0].contains("abcdef"))
        assertTrue(urls[1].contains("abcdef"))
    }

    @Test
    fun hookWithoutGrantedCapabilityIsNotCalled() {
        val r = PluginRegistry(trust)
        r.install(Fixtures.pkg(Fixtures.manifest(id = "org.a.hook", kind = "event-rules", caps = listOf("hook.afterComplete"), hosts = emptyList(), entry = "rules.json"),
            keys, files = mapOf("rules.json" to "[]".toByteArray())), true)
        val d = HookDispatcher(r)
        var calls = 0
        d.register("org.a.hook", HookHandler { _, _ -> calls++; HookResult.Veto("x") })
        assertNull(d.dispatch(HookPoint.BEFORE_CREATE, task).vetoedBy)
        d.dispatch(HookPoint.AFTER_COMPLETE, task)
        assertEquals(1, calls)
    }

    // ---- rules ----

    private val rulesJson = """{"rules":[
      {"id":"big-video","name":"Big videos","on":"download.completed",
       "if":[{"field":"mime","op":"starts-with","value":"video/"},{"field":"size","op":"gt","value":"1000000"},{"field":"name","op":"glob","value":"*.mk?"}],
       "do":[{"action":"addTag","tag":"video"},{"action":"webhook","url":"https://hooks.example.org/pf","note":"{name} done"}]},
      {"id":"fail","on":"download.failed","do":[{"action":"notify","message":"Failed: {name} ({error})"}]},
      {"id":"hourly","on":"timer","arg":60,"do":[{"action":"resumeQueue"}]},
      {"id":"btn","on":"button","arg":"clean","do":[{"action":"removeFromList"}]},
      {"id":"off","enabled":false,"on":"download.failed","do":[{"action":"retry"}]}
    ]}"""

    @Test
    fun rulesParseAndEvaluate() {
        val rules = RuleParser.parse(rulesJson)
        assertEquals(5, rules.size)
        val ev = Event(EventType.DOWNLOAD_COMPLETED, mapOf("mime" to "video/x-matroska", "size" to "5000000", "name" to "Film.mkv"))
        val actions = RuleEngine.evaluate(rules, ev)
        assertEquals(listOf(ActionType.ADD_TAG, ActionType.WEBHOOK), actions.map { it.type })
        assertEquals("Film.mkv done", actions[1].params["note"])
        assertTrue(RuleEngine.evaluate(rules, ev.copy(fields = ev.fields + ("size" to "10"))).isEmpty())
        val failed = RuleEngine.evaluate(rules, Event(EventType.DOWNLOAD_FAILED, mapOf("name" to "a.bin", "error" to "disk-full")))
        assertEquals(1, failed.size)
        assertEquals("Failed: a.bin (disk-full)", failed[0].params["message"])
    }

    @Test
    fun rulesCannotRunProgramsOrScripts() {
        for (action in listOf("exec", "runScript", "shell", "eval", "openFile")) {
            assertThrows(RuleException::class.java) { RuleParser.parse("""[{"id":"x","on":"download.completed","do":[{"action":"$action","command":"rm -rf /"}]}]""") }
        }
        assertThrows(RuleException::class.java) { RuleParser.parse("""[{"id":"x","on":"download.completed","do":[]}]""") }
        assertThrows(RuleException::class.java) { RuleParser.parse("""[{"id":"x","on":"nope","do":[{"action":"retry"}]}]""") }
        assertThrows(RuleException::class.java) { RuleParser.parse("""[{"id":"x","on":"timer","arg":0,"do":[{"action":"retry"}]}]""") }
    }

    @Test
    fun buttonAndTimerTriggers() {
        val rules = RuleParser.parse(rulesJson)
        assertEquals(1, RuleEngine.evaluate(rules, Event(EventType.CUSTOM_BUTTON, emptyMap(), "clean")).size)
        assertTrue(RuleEngine.evaluate(rules, Event(EventType.CUSTOM_BUTTON, emptyMap(), "other")).isEmpty())
        assertEquals(listOf("hourly"), RuleEngine.dueTimers(rules, emptyMap(), 1000).map { it.id })
        assertTrue(RuleEngine.dueTimers(rules, mapOf("hourly" to 990L), 1000).isEmpty())
        assertEquals(1, RuleEngine.dueTimers(rules, mapOf("hourly" to 940L), 1000).size)
    }

    @Test
    fun globIsLinearAndCorrect() {
        assertTrue(RuleEngine.glob("*.zip", "a.b.zip"))
        assertTrue(RuleEngine.glob("a*b*c", "aXXbYYc"))
        assertFalse(RuleEngine.glob("a*b*c", "aXXbYY"))
        assertTrue(RuleEngine.glob("?.txt", "a.txt"))
        assertFalse(RuleEngine.glob("?.txt", "ab.txt"))
        val start = System.nanoTime()
        assertFalse(RuleEngine.glob("*a*a*a*a*a*a*a*a*b", "a".repeat(5000)))
        assertTrue((System.nanoTime() - start) / 1_000_000 < 2000)
    }

    // ---- webhooks ----

    private val event = Event(EventType.DOWNLOAD_COMPLETED, mapOf("name" to "a.zip", "url" to "https://h.example.org/a.zip?token=TOPSECRET99", "cookie" to "sid=1"))

    @Test
    fun webhookPayloadIsRedactedAndSigned() {
        val target = WebhookTarget("https://hooks.example.org/pf", secret = "s3cret".toByteArray())
        val req = Webhooks.request(event, target, 1700000000)
        val body = String(req.body!!)
        assertFalse(body.contains("TOPSECRET99"))
        assertFalse(body.contains("sid=1"))
        assertTrue(body.contains("\"event\":\"download.completed\""))
        assertEquals(Webhooks.sign("s3cret".toByteArray(), 1700000000, body), req.headers[Webhooks.SIGNATURE_HEADER])
        assertFalse(target.toString().contains("s3cret"))
        assertTrue(String(Webhooks.request(event, WebhookTarget("https://hooks.example.org/pf", includeFullUrl = true), 1).body!!).contains("TOPSECRET99"))
    }

    @Test
    fun webhookRefusesLocalAndPlainHttpTargetsUnlessAllowed() {
        for (bad in listOf("http://hooks.example.org/x", "https://127.0.0.1/x", "https://localhost/x", "https://192.168.1.5/x", "https://[::1]/x", "https://10.0.0.1/x",
            "ftp://example.org/x", "https://user:pw@example.org/x", "https://169.254.169.254/latest", "https://nas.local/x")) {
            assertThrows(RuleException::class.java) { Webhooks.request(event, WebhookTarget(bad), 1) }
        }
        Webhooks.request(event, WebhookTarget("http://192.168.1.5:8123/api/webhook/x", allowLocalNetwork = true), 1)
    }

    @Test
    fun webhookRetriesTemporaryFailuresOnly() {
        var n = 0
        val flaky = FakeHttp { if (++n < 3) FakeHttp.text(503, "") else FakeHttp.text(204, "") }
        val waits = ArrayList<Long>()
        assertEquals(Delivery.Delivered(204, 3), Webhooks.deliver(event, WebhookTarget("https://hooks.example.org/pf"), flaky, 1) { waits += it })
        assertEquals(listOf(2L, 10L), waits)
        val gone = FakeHttp { FakeHttp.text(404, "") }
        assertEquals(Delivery.Failed("HTTP 404", 1, false), Webhooks.deliver(event, WebhookTarget("https://hooks.example.org/pf"), gone, 1))
        val down = FakeHttp { throw IOException("x") }
        val res = Webhooks.deliver(event, WebhookTarget("https://hooks.example.org/pf"), down, 1) as Delivery.Failed
        assertTrue(res.retryable)
        assertEquals(4, down.requests.size)
    }
}
