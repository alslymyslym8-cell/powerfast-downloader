package com.powerfast.stats

import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpResponse
import org.junit.Assert.*
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class StatsTest {
    private val utc = ZoneId.of("UTC")
    private fun at(d: Int, h: Int = 12) = ZonedDateTime.of(2026, 1, d, h, 0, 0, 0, utc).toInstant().toEpochMilli()
    private fun rec(id: Long, day: Int, bytes: Long, host: String = "a.test", name: String = "f$id.zip", ok: Boolean = true, active: Long = 10_000, failure: String? = null, cat: String = "") =
        TransferRecord(id, host, name, bytes, at(day) - 20_000, at(day), active, ok, failure, cat)
    private val data = listOf(rec(1, 1, 1000, cat = "Compressed"), rec(2, 9, 5000, "b.test", "movie.mkv", cat = "Video"), rec(3, 9, 3000, "a.test"), rec(4, 10, 0, ok = false, failure = "NETWORK"),
        rec(5, 10, 0, ok = false, failure = "NETWORK"), rec(6, 10, 0, ok = false, failure = "NO_SPACE"), rec(7, 10, 20_000, "c.test", "big.iso", active = 2000))

    @Test fun summaryTotalsAndBreakdowns() {
        val s = Statistics.summarize(data, Period.ALL, at(10, 23), utc)
        assertEquals(4, s.files); assertEquals(3, s.failed); assertEquals(29_000L, s.bytes); assertEquals(57, s.successPercent)
        assertEquals(29_000L * 1000 / 32_000, s.averageBytesPerSecond)
        assertEquals(listOf(Bucket("2026-01-01", 1, 1000), Bucket("2026-01-09", 2, 8000), Bucket("2026-01-10", 1, 20_000)), s.byDay)
        assertEquals(listOf("c.test", "b.test", "a.test"), s.byHost.map { it.key }); assertEquals(Bucket("a.test", 2, 4000), s.byHost[2])
        assertEquals(listOf("iso", "mkv", "zip"), s.byType.map { it.key }); assertEquals("Other", s.byCategory[0].key)
        assertEquals(listOf(Bucket("NETWORK", 2, 0), Bucket("NO_SPACE", 1, 0)), s.byFailure)
        assertEquals(7L, s.largest!!.id); assertEquals(7L, s.fastest!!.id); assertEquals("2026-01-10", s.busiestDay!!.key)
    }

    @Test fun periodsUseLocalDays() {
        assertEquals(listOf(4L, 5L, 6L, 7L), Statistics.inPeriod(data, Period.TODAY, at(10, 23), utc).map { it.id })
        assertEquals(6, Statistics.inPeriod(data, Period.WEEK, at(10, 23), utc).size); assertEquals(7, Statistics.inPeriod(data, Period.MONTH, at(10, 23), utc).size)
        // 12:00 UTC on the 9th is already the 10th in Auckland (UTC+13)
        assertEquals(listOf(2L, 3L), Statistics.inPeriod(data, Period.TODAY, at(10, 9), ZoneId.of("Pacific/Auckland")).map { it.id })
        val empty = Statistics.summarize(emptyList(), Period.ALL, 0, utc)
        assertEquals(0, empty.files); assertEquals(0, empty.successPercent); assertNull(empty.largest); assertEquals(0L, empty.averageBytesPerSecond)
        val series = Statistics.dailySeries(data, 3, at(10, 23), utc)
        assertEquals(listOf(Bucket("2026-01-08", 0, 0), Bucket("2026-01-09", 2, 8000), Bucket("2026-01-10", 1, 20_000)), series)
    }

    @Test fun recordsKeepNoSecrets() {
        val r = TransferRecord.of(1, "https://user:pw@dl.test/f.zip?token=SECRET", "f.zip", 10, 0, 1000, 1000, true)
        assertEquals("dl.test", r.host); assertFalse(r.toString().contains("SECRET")); assertFalse(r.toString().contains("pw@")); assertFalse(r.toMap().toString().contains("SECRET"))
        assertFalse(MetricsTemplate.render("%{url_effective}", r).contains("SECRET"))
    }

    @Test fun storeRoundTripCapAndBadLines() {
        val s = StatsStore(maxRecords = 3)
        data.forEach { s.add(it) }
        assertEquals(listOf(5L, 6L, 7L), s.all().map { it.id })
        val text = s.encode() + "\nnot json\n{\"id\":9}\n\n"
        val t = StatsStore()
        assertEquals(2, t.load(text)); assertEquals(s.all().map { it.copy(url = "") }, t.all())
        t.clear(); assertTrue(t.all().isEmpty())
    }

    @Test fun csvExportEscapesAndNeutralisesFormulas() {
        val csv = Statistics.toCsv(listOf(rec(1, 1, 5, name = "=HYPERLINK(\"http://evil\")"), rec(2, 1, 5, name = "a,b \"q\".zip"), rec(3, 1, 5, name = "+cmd"), rec(4, 1, 5, name = "ok.zip")))
        val lines = csv.trim().lines()
        assertEquals(5, lines.size); assertTrue(lines[1].contains("\"'=HYPERLINK(\"\"http://evil\"\")\"")); assertTrue(lines[2].contains("\"a,b \"\"q\"\".zip\"")); assertTrue(lines[3].contains(",'+cmd,")); assertTrue(lines[4].contains(",ok.zip,5,"))
    }

    @Test fun metricsTemplate() {
        val r = TransferRecord(1, "h.test", "f.bin", 2000, 1000, 5500, 4000, true, connections = 8, retries = 2, httpCode = 206)
        assertEquals("f.bin\t2000 bytes\t500 B/s\t4.500s\tok\n", MetricsTemplate.render(MetricsTemplate.DEFAULT, r))
        assertEquals("206 8 2 4.000 100% %{nope} https h.test", MetricsTemplate.render("%{http_code} %{num_connections} %{num_retries} %{time_active} 100%% %{nope} %{scheme} %{host}", r))
        assertEquals("NETWORK", MetricsTemplate.render("%{result}", r.copy(success = false, failure = "NETWORK")))
        assertEquals(4000, MetricsTemplate.render("x".repeat(9000), r).length)
    }

    @Test fun speedSeriesRingAndDownsample() {
        val s = SpeedSeries(5)
        (1..7).forEach { s.add(it * 10L) }
        assertEquals(listOf(30L, 40L, 50L, 60L, 70L), s.snapshot()); assertEquals(70L, s.peak()); assertEquals(50L, s.average())
        assertEquals(listOf(35L, 60L), s.downsample(2)); assertEquals(5, s.downsample(10).size); assertEquals(0L, SpeedSeries().peak())
        val big = SpeedSeries(600); repeat(600) { big.add(100) }
        assertEquals(List(60) { 100L }, big.downsample(60))
    }

    @Test fun connectionTestIsBoundedByTimeAndBytes() {
        var now = 0L
        val endless = object : java.io.InputStream() {
            override fun read(): Int = 0
            override fun read(b: ByteArray, off: Int, len: Int): Int { now += 100; return len }
        }
        val http = HttpClient { HttpResponse(200, emptyMap(), endless, it.url) }
        val r = ConnectionTest.run("https://speed.test/file", http, maxMillis = 1000, clock = { now })
        assertTrue(r.ok); assertEquals(10 * 65536L, r.bytes); assertEquals(1000L, r.millis); assertEquals(100L, r.firstByteMillis); assertEquals(655_360L, r.bytesPerSecond); assertEquals(5.24288, r.megabitsPerSecond, 0.0001)
        now = 0
        assertEquals(3 * 65536L, ConnectionTest.run("https://s/", http, maxBytes = 3 * 65536L, clock = { now }).bytes)
        assertFalse(ConnectionTest.run("https://s/", HttpClient { HttpResponse(503, emptyMap(), ByteArray(0).inputStream(), it.url) }).ok)
        val down = ConnectionTest.run("https://s/", HttpClient { throw java.net.ConnectException("refused") })
        assertFalse(down.ok); assertEquals("ConnectException", down.error)
    }
}
