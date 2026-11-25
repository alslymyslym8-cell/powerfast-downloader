package com.powerfast.core.inc2

import com.powerfast.core.engine.AlarmPlan
import com.powerfast.core.engine.DailyWindow
import com.powerfast.core.engine.HostLimits
import com.powerfast.core.engine.LengthChangeRule
import com.powerfast.core.engine.PortalWait
import com.powerfast.core.engine.SpaceRule
import com.powerfast.core.engine.TransferEstimate
import com.powerfast.core.journal.QueueSnapshot
import com.powerfast.core.journal.SnapshotTask
import com.powerfast.core.net.NamedProxy
import com.powerfast.core.net.ProxyChooser
import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.ops.ExportFormat
import com.powerfast.core.ops.LinkListParser
import com.powerfast.core.util.Conflict
import com.powerfast.core.util.ConflictRules
import com.powerfast.core.util.Json
import com.powerfast.core.util.Redactor
import com.powerfast.core.util.UrlKey
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.time.ZoneId
import java.time.ZonedDateTime

/** R1a increment 2: pure rules in :core (JVM). */
class Inc2LogicTest {
    @TempDir lateinit var dir: File

    @Test
    fun jsonRoundTrip() {
        val v = linkedMapOf("a" to 1L, "b" to listOf("x", null, true), "c" to "q\"\\\n\u0001ü", "d" to 1.5, "e" to emptyMap<String, Any>())
        val text = Json.stringify(v)
        assertEquals(v, Json.parse(text))
        assertEquals(listOf(1L, -2L, 3.0e2), Json.parse(" [1, -2, 3e2] "))
        assertEquals("é", Json.parse("\"\\u00e9\""))
        assertThrows(Json.ParseException::class.java) { Json.parse("{\"a\":1,}") }
        assertThrows(Json.ParseException::class.java) { Json.parse("[1] x") }
    }

    @Test
    fun redactorRemovesSecrets() {
        val s = Redactor.redact("Cookie: sid=abc123; theme=dark\nAuthorization: Bearer eyJhbGciOi.abc.def\nurl https://user:pw@h.example/f?token=SECRET&x=1&X-Amz-Signature=deadbeef")
        assertFalse(s.contains("abc123"), s)
        assertFalse(s.contains("eyJhbGciOi"), s)
        assertFalse(s.contains("pw@"), s)
        assertFalse(s.contains("SECRET"), s)
        assertFalse(s.contains("deadbeef"), s)
        assertTrue(s.contains("x=1"), s)
        assertTrue(Redactor.redact("{\"Authorization\":\"Basic dXNlcjpwYXNz\"}").contains(Redactor.MASK))
        val e = Redactor.forExport("GET https://cdn.example.com/secret/path/movie.mp4?a=b failed")
        assertEquals("GET https://cdn.example.com/… failed", e)
        assertEquals("*.mp4", Redactor.fileName("my private film.mp4"))
        assertEquals("socks5://h:1080", Redactor.proxy("socks5://u:p@h:1080"))
    }

    @Test
    fun linkListPlainCsvAndDuplicates() {
        val text = """
            # my list
            https://a.example/1.zip
            https://A.example/1.zip#frag
            url,name,checksum
            "https://b.example/2.iso","Two, final.iso",sha256:00
            https://c.example/3.bin;three.bin
            see https://d.example/4.pdf, and https://e.example/5.pdf.
            not a link
        """.trimIndent()
        val p = LinkListParser.parse(text)
        assertEquals(listOf("https://a.example/1.zip", "https://b.example/2.iso", "https://c.example/3.bin", "https://d.example/4.pdf", "https://e.example/5.pdf"), p.links.map { it.url })
        assertEquals("Two, final.iso", p.links[1].fileName)
        assertEquals("sha256:00", p.links[1].checksum)
        assertEquals("three.bin", p.links[2].fileName)
        assertEquals(1, p.duplicatesInFile)
        assertEquals(1, p.rejectedLines)
    }

    @Test
    fun decodeFallsBackToCp1251() {
        val cyr = "https://x.example/файл.zip"
        assertEquals(cyr, LinkListParser.decode(cyr.toByteArray(charset("windows-1251"))))
        assertEquals(cyr, LinkListParser.decode(cyr.toByteArray(Charsets.UTF_8)))
        assertEquals("ab", LinkListParser.decode(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte(), 'a'.code.toByte(), 'b'.code.toByte())))
    }

    @Test
    fun exportRoundTripAndNewerVersionRefused() {
        val doc = ExportFormat.build(1L, "0.1", 2, mapOf("maxParallelDownloads" to 3), listOf(mapOf("url" to "https://a.example/f", "fileName" to "f", "mirrors" to listOf("https://m.example/f"))))
        val links = LinkListParser.parse(doc).links
        assertEquals(1, links.size)
        assertEquals(listOf("https://m.example/f"), links[0].mirrors)
        assertEquals(3L, ExportFormat.readSettings(doc)!!["maxParallelDownloads"])
        assertFalse(doc.contains("Cookie"))
        val newer = doc.replace("\"version\":1", "\"version\":99")
        assertThrows(IllegalArgumentException::class.java) { ExportFormat.readLinks(newer) }
    }

    @Test
    fun duplicateAndFileConflicts() {
        assertEquals(UrlKey.normalize("HTTPS://Example.com:443/a?b=1#x"), UrlKey.normalize("https://example.com/a?b=1"))
        assertFalse(UrlKey.normalize("https://example.com/a?b=1") == UrlKey.normalize("https://example.com/a?b=2"))
        assertEquals(ConflictRules.LinkDecision.Add(false), ConflictRules.onDuplicateLink(Conflict.SKIP, null, false))
        assertEquals(ConflictRules.LinkDecision.Skip(7), ConflictRules.onDuplicateLink(Conflict.ASK, 7, interactive = false))
        assertEquals(ConflictRules.LinkDecision.Add(false), ConflictRules.onDuplicateLink(Conflict.ASK, 7, interactive = true))
        assertEquals(ConflictRules.LinkDecision.Add(true), ConflictRules.onDuplicateLink(Conflict.RENAME, 7, false))
        assertEquals(ConflictRules.LinkDecision.Replace(7), ConflictRules.onDuplicateLink(Conflict.OVERWRITE, 7, false))
        assertEquals(ConflictRules.FileDecision.WRITE_NEW_NAME, ConflictRules.onExistingFile(Conflict.ASK, true))
        assertEquals(ConflictRules.FileDecision.OVERWRITE, ConflictRules.onExistingFile(Conflict.OVERWRITE, true))
        assertEquals(ConflictRules.FileDecision.KEEP_EXISTING, ConflictRules.onExistingFile(Conflict.SKIP, true))
        assertEquals(ConflictRules.FileDecision.WRITE_NEW_NAME, ConflictRules.onExistingFile(Conflict.SKIP, false))
    }

    @Test
    fun dailyWindowAndAlarms() {
        val zone = ZoneId.of("Asia/Aden")
        val night = DailyWindow.parse("23:00-06:00")!!
        assertTrue(night.isOpen(23 * 60 + 30))
        assertTrue(night.isOpen(5 * 60))
        assertFalse(night.isOpen(12 * 60))
        val day = DailyWindow.parse("9:00–17:30")!!
        assertTrue(day.isOpen(9 * 60))
        assertFalse(day.isOpen(17 * 60 + 30))
        assertNull(DailyWindow.parse("25:00-01:00"))
        assertNull(DailyWindow.parse(""))
        val noon = ZonedDateTime.of(2026, 11, 19, 12, 0, 0, 0, zone).toInstant().toEpochMilli()
        val at23 = ZonedDateTime.of(2026, 11, 19, 23, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(at23, night.nextChange(noon, zone))
        assertEquals(at23, night.nextOpen(noon, zone))
        val at6 = ZonedDateTime.of(2026, 11, 20, 6, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(at6, night.nextChange(at23 + 1, zone))
        // Scheduled start before the window change wins; without work the window needs no wake-up.
        assertEquals(noon + 1000, AlarmPlan.nextWake(noon, listOf(noon - 5, noon + 1000), night, zone, hasWork = true))
        assertEquals(at23, AlarmPlan.nextWake(noon, emptyList(), night, zone, hasWork = true))
        assertNull(AlarmPlan.nextWake(noon, emptyList(), night, zone, hasWork = false))
        assertEquals(AlarmPlan.Mode.EXACT, AlarmPlan.mode(30, false, true))
        assertEquals(AlarmPlan.Mode.INEXACT_NO_PERMISSION, AlarmPlan.mode(34, false, true))
        assertEquals(AlarmPlan.Mode.EXACT, AlarmPlan.mode(34, true, true))
        assertEquals(AlarmPlan.Mode.INEXACT_BY_CHOICE, AlarmPlan.mode(34, true, false))
    }

    @Test
    fun lowSpaceHasHysteresis() {
        val mib = 1L shl 20
        assertTrue(SpaceRule.shouldPause(100 * mib, 200 * mib, null))
        assertFalse(SpaceRule.shouldPause(300 * mib, 200 * mib, 10 * mib))
        assertTrue(SpaceRule.shouldPause(300 * mib, 200 * mib, 290 * mib)) // remaining does not fit
        assertFalse(SpaceRule.shouldPause(-1, 200 * mib, null)) // unknown
        assertFalse(SpaceRule.canResume(210 * mib, 200 * mib, null)) // inside the hysteresis band
        assertTrue(SpaceRule.canResume(240 * mib, 200 * mib, null))
        assertFalse(SpaceRule.canResume(240 * mib, 200 * mib, 230 * mib))
    }

    @Test
    fun perHostLimitsAndRules() {
        val w = listOf(
            HostLimits.Waiting(1, 0, "a.com"), HostLimits.Waiting(2, 1, "a.com"),
            HostLimits.Waiting(3, 2, "b.com"), HostLimits.Waiting(4, 3, "a.com"),
        )
        assertEquals(listOf(1L, 3L), HostLimits.select(w, emptyMap(), freeSlots = 3, perHost = 1))
        assertEquals(listOf(3L), HostLimits.select(w, mapOf("a.com" to 1), freeSlots = 3, perHost = 1))
        assertEquals(listOf(1L, 2L, 3L), HostLimits.select(w, emptyMap(), freeSlots = 3, perHost = 0))
        assertTrue(HostLimits.matches("example.com", "dl.example.com"))
        assertFalse(HostLimits.matches("example.com", "badexample.com"))
        assertFalse(HostLimits.matches("*.example.com", "example.com"))
        val rules = listOf(HostLimits.HostRule("example.com", 4), HostLimits.HostRule("slow.example.com", 1))
        assertEquals(1, HostLimits.connectionsFor("https://slow.example.com/f", 8, rules))
        assertEquals(4, HostLimits.connectionsFor("https://cdn.example.com/f", 8, rules))
        assertEquals(2, HostLimits.connectionsFor("https://cdn.example.com/f", 2, rules))
        assertEquals(8, HostLimits.connectionsFor("https://other.org/f", 8, rules))
    }

    @Test
    fun lengthChangeReprobesOnce() {
        assertEquals(LengthChangeRule.Decision.RESUME, LengthChangeRule.decide(100, "\"e\"", 206, 100, "\"e\"", false))
        assertEquals(LengthChangeRule.Decision.FAIL_SIZE_CHANGED, LengthChangeRule.decide(100, "\"e\"", 206, 100, "\"e\"", true))
        assertEquals(LengthChangeRule.Decision.FAIL_SIZE_CHANGED, LengthChangeRule.decide(100, "\"e\"", 206, 120, "\"e\"", false))
        assertEquals(LengthChangeRule.Decision.FAIL_SIZE_CHANGED, LengthChangeRule.decide(100, "\"e\"", 206, 100, "\"f\"", false))
        assertEquals(LengthChangeRule.Decision.RETRY_PROBE_LATER, LengthChangeRule.decide(100, "\"e\"", null, null, null, false))
    }

    @Test
    fun portalWaitResumesOnValidation() {
        assertFalse(PortalWait.canResume(validatedNow = false, epochAtWait = 1, epochNow = 2, nowMillis = 0, recheckAtMillis = 0))
        assertTrue(PortalWait.canResume(true, 1, 2, 0, null))
        assertFalse(PortalWait.canResume(true, 2, 2, 10, 100))
        assertTrue(PortalWait.canResume(true, 2, 2, 100, 100))
        assertEquals(60_000L, PortalWait.recheckDelayMs(1))
        assertEquals(120_000L, PortalWait.recheckDelayMs(2))
        assertEquals(PortalWait.MAX_RECHECK_MS, PortalWait.recheckDelayMs(40))
        assertEquals(150L, TransferEstimate.remainingBytes(listOf(100L to 0L, null to 0L, 80L to 30L), unknownGuess = 0))
    }

    @Test
    fun proxyManagerFailsClosed() {
        val named = listOf(NamedProxy("Work", "socks5://u:p@10.0.0.1:1080"), NamedProxy("lab", "http://10.0.0.2:3128"))
        assertEquals("http://d:8080", ProxyChooser.specFor(null, "http://d:8080", named))
        assertNull(ProxyChooser.specFor("DIRECT", "http://d:8080", named))
        assertEquals("socks5://u:p@10.0.0.1:1080", ProxyChooser.specFor("work", null, named))
        assertThrows(ProxyChooser.MissingProxyException::class.java) { ProxyChooser.specFor("gone", null, named) }
        assertEquals(ProxyRoute.Http("10.0.0.2", 3128), ProxyChooser.route("lab", null, named))
        val (list, bad) = ProxyChooser.parseList("a = socks5://h:1\nbroken\ndirect = http://x:1\nA = http://y:2\nb=ftp://z:3\nc=http://ok:3")
        assertEquals(listOf("a", "c"), list.map { it.name })
        assertEquals(listOf(2, 3, 4, 5), bad)
        assertEquals(list, ProxyChooser.parseList(ProxyChooser.formatList(list)).first)
    }

    @Test
    fun queueSnapshotIsAtomicAndRoundTrips() {
        val f = File(dir, "queue.json")
        val tasks = listOf(
            SnapshotTask("ab12", "https://a.example/f", "f.bin", false, "RUNNING", 0, "ANY", 8, "Download/PowerFast", 5, mirrors = listOf("https://m/f")),
            SnapshotTask("cd34", "https://b.example/g", "g.bin", true, "PAUSED", 1, "WIFI_ONLY", 4, "Download/PowerFast", 6, speedLimit = 1000),
        )
        QueueSnapshot.write(f, QueueSnapshot.encode(tasks, 99))
        assertEquals(tasks, QueueSnapshot.read(f))
        assertFalse(File(dir, "queue.json.tmp").exists())
        f.writeText("{garbage")
        assertNull(QueueSnapshot.read(f))
        assertNull(QueueSnapshot.read(File(dir, "missing.json")))
    }
}
