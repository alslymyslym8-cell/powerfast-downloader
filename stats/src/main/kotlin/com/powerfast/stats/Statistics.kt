package com.powerfast.stats

import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.Json
import com.powerfast.r3.common.Urls
import com.powerfast.r3.common.long
import com.powerfast.r3.common.str
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** One finished (or failed) transfer as the statistics keep it: no URL query, no headers, nothing secret. */
data class TransferRecord(
    val id: Long,
    val host: String,
    val fileName: String,
    val bytes: Long,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    /** Time the transfer was actually running (pauses and waits excluded). */
    val activeMillis: Long,
    val success: Boolean,
    val failure: String? = null,
    val category: String = "",
    val protocol: String = "https",
    val connections: Int = 1,
    val retries: Int = 0,
    val httpCode: Int = 0,
    val url: String = "",
) {
    val averageBytesPerSecond: Long get() = if (activeMillis <= 0) 0 else bytes * 1000 / activeMillis

    fun toMap(): Map<String, Any?> = linkedMapOf("id" to id, "host" to host, "fileName" to fileName, "bytes" to bytes, "start" to startedAtMillis, "end" to endedAtMillis, "active" to activeMillis,
        "ok" to success, "failure" to failure, "category" to category, "protocol" to protocol, "connections" to connections, "retries" to retries, "http" to httpCode)

    companion object {
        fun fromMap(m: Map<String, Any?>): TransferRecord? {
            return TransferRecord(m.long("id") ?: return null, m.str("host") ?: "", m.str("fileName") ?: "", (m.long("bytes") ?: 0).coerceAtLeast(0), m.long("start") ?: 0, m.long("end") ?: return null,
                (m.long("active") ?: 0).coerceAtLeast(0), m["ok"] == true, m.str("failure"), m.str("category") ?: "", m.str("protocol") ?: "https", (m.long("connections") ?: 1).toInt(), (m.long("retries") ?: 0).toInt(), (m.long("http") ?: 0).toInt())
        }

        /** Builds a record from a URL, keeping only its host. */
        fun of(id: Long, url: String, fileName: String, bytes: Long, startedAt: Long, endedAt: Long, activeMillis: Long, success: Boolean, failure: String? = null, category: String = "") =
            TransferRecord(id, Urls.host(url) ?: "", fileName, bytes, startedAt, endedAt, activeMillis, success, failure, category, Urls.scheme(url) ?: "", url = Urls.redact(url))
    }
}

enum class Period(val days: Int) { TODAY(1), WEEK(7), MONTH(30), YEAR(365), ALL(0) }

data class Bucket(val key: String, val files: Int, val bytes: Long)

data class Summary(
    val files: Int, val failed: Int, val bytes: Long, val activeMillis: Long, val averageBytesPerSecond: Long, val successPercent: Int,
    val byDay: List<Bucket>, val byHost: List<Bucket>, val byCategory: List<Bucket>, val byType: List<Bucket>, val byFailure: List<Bucket>,
    val largest: TransferRecord?, val fastest: TransferRecord?, val busiestDay: Bucket?,
)

/** Statistics on past downloads (C-0407). */
object Statistics {
    fun inPeriod(records: List<TransferRecord>, period: Period, nowMillis: Long, zone: ZoneId): List<TransferRecord> {
        if (period == Period.ALL) return records
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        val from = today.minusDays((period.days - 1).toLong()).atStartOfDay(zone).toInstant().toEpochMilli()
        return records.filter { it.endedAtMillis in from..nowMillis }
    }

    private fun buckets(records: List<TransferRecord>, top: Int, key: (TransferRecord) -> String): List<Bucket> =
        records.groupBy(key).map { (k, v) -> Bucket(k, v.size, v.sumOf { it.bytes }) }.sortedWith(compareByDescending<Bucket> { it.bytes }.thenBy { it.key }).take(top)

    fun summarize(all: List<TransferRecord>, period: Period, nowMillis: Long, zone: ZoneId, top: Int = 10): Summary {
        val records = inPeriod(all, period, nowMillis, zone)
        val ok = records.filter { it.success }
        val bytes = ok.sumOf { it.bytes }
        val active = ok.sumOf { it.activeMillis }
        val days = ok.groupBy { Instant.ofEpochMilli(it.endedAtMillis).atZone(zone).toLocalDate() }.map { (d, v) -> Bucket(d.toString(), v.size, v.sumOf { it.bytes }) }.sortedBy { it.key }
        return Summary(ok.size, records.size - ok.size, bytes, active, if (active <= 0) 0 else bytes * 1000 / active, if (records.isEmpty()) 0 else ok.size * 100 / records.size,
            days, buckets(ok, top) { it.host.ifEmpty { "?" } }, buckets(ok, top) { it.category.ifEmpty { "Other" } }, buckets(ok, top) { Urls.extension(it.fileName).ifEmpty { "?" } },
            buckets(records.filter { !it.success }, top) { it.failure ?: "UNKNOWN" }.sortedByDescending { it.files }, ok.maxByOrNull { it.bytes }, ok.filter { it.activeMillis >= 1000 }.maxByOrNull { it.averageBytesPerSecond },
            days.maxByOrNull { it.bytes })
    }

    /** A continuous day series for a bar chart: every day of the period, zero-filled. */
    fun dailySeries(all: List<TransferRecord>, days: Int, nowMillis: Long, zone: ZoneId): List<Bucket> {
        val today = Instant.ofEpochMilli(nowMillis).atZone(zone).toLocalDate()
        val by = all.filter { it.success }.groupBy { Instant.ofEpochMilli(it.endedAtMillis).atZone(zone).toLocalDate() }
        return (days - 1 downTo 0).map { back -> val d: LocalDate = today.minusDays(back.toLong()); val v = by[d] ?: emptyList(); Bucket(d.toString(), v.size, v.sumOf { it.bytes }) }
    }

    private fun csvCell(s: String): String {
        // Cells that a spreadsheet would run as a formula are neutralised.
        val guarded = if (s.isNotEmpty() && s[0] in "=+-@\t\r") "'$s" else s
        return if (guarded.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + guarded.replace("\"", "\"\"") + "\"" else guarded
    }

    fun toCsv(records: List<TransferRecord>): String = buildString {
        append("id,host,file,bytes,started,ended,active_ms,ok,failure,category,avg_bytes_per_s\n")
        for (r in records) append(listOf(r.id.toString(), r.host, r.fileName, r.bytes.toString(), Instant.ofEpochMilli(r.startedAtMillis).toString(), Instant.ofEpochMilli(r.endedAtMillis).toString(),
            r.activeMillis.toString(), r.success.toString(), r.failure ?: "", r.category, r.averageBytesPerSecond.toString()).joinToString(",") { csvCell(it) }).append('\n')
    }
}

/** History kept as JSON lines with a size cap (oldest dropped). The caller owns the file. */
class StatsStore(private val maxRecords: Int = 20_000) {
    private val records = ArrayList<TransferRecord>()

    @Synchronized fun add(r: TransferRecord) { records += r; if (records.size > maxRecords) records.subList(0, records.size - maxRecords).clear() }
    @Synchronized fun all(): List<TransferRecord> = ArrayList(records)
    @Synchronized fun clear() = records.clear()
    @Synchronized fun encode(): String = records.joinToString("\n") { Json.stringify(it.toMap()) }

    @Synchronized fun load(text: String): Int {
        records.clear()
        var bad = 0
        for (line in text.lineSequence()) {
            if (line.isBlank()) continue
            val r = try { TransferRecord.fromMap(Json.parseObject(line)) } catch (_: Json.ParseException) { null }
            if (r == null) bad++ else records += r
        }
        if (records.size > maxRecords) records.subList(0, records.size - maxRecords).clear()
        return bad
    }
}

/**
 * Per-transfer metrics report from a user template (R-0034), in the style of curl's `--write-out`:
 * `%{size_download} %{speed_download} %{time_total} %{time_active} %{http_code} %{filename} %{host} %{url_effective}
 * %{num_connections} %{num_retries} %{scheme} %{result} %{category}`, with `\n`, `\t` and `%%`. Unknown names stay as written.
 */
object MetricsTemplate {
    val DEFAULT = "%{filename}\\t%{size_download} bytes\\t%{speed_download} B/s\\t%{time_total}s\\t%{result}\\n"
    private val VAR = Regex("%\\{([a-z_]+)}|%%|\\\\n|\\\\t")

    fun render(template: String, r: TransferRecord): String = VAR.replace(template.take(4000)) { m ->
        when (m.value) {
            "%%" -> "%"; "\\n" -> "\n"; "\\t" -> "\t"
            else -> when (m.groupValues[1]) {
                "size_download" -> r.bytes.toString()
                "speed_download" -> r.averageBytesPerSecond.toString()
                "time_total" -> String.format(java.util.Locale.ROOT, "%.3f", (r.endedAtMillis - r.startedAtMillis) / 1000.0)
                "time_active" -> String.format(java.util.Locale.ROOT, "%.3f", r.activeMillis / 1000.0)
                "http_code" -> r.httpCode.toString()
                "filename" -> r.fileName
                "host" -> r.host
                "url_effective" -> r.url.ifEmpty { "${r.protocol}://${r.host}/" }
                "num_connections" -> r.connections.toString()
                "num_retries" -> r.retries.toString()
                "scheme" -> r.protocol
                "result" -> if (r.success) "ok" else (r.failure ?: "failed")
                "category" -> r.category
                else -> m.value
            }
        }
    }
}

/** Recent speed samples for the per-task speed chart (C-0115): fixed memory, down-sampled for drawing. */
class SpeedSeries(private val capacity: Int = 600) {
    private val values = LongArray(capacity)
    private var size = 0
    private var head = 0

    @Synchronized fun add(bytesPerSecond: Long) { values[(head + size) % capacity] = bytesPerSecond.coerceAtLeast(0); if (size < capacity) size++ else head = (head + 1) % capacity }
    @Synchronized fun snapshot(): List<Long> = List(size) { values[(head + it) % capacity] }
    @Synchronized fun peak(): Long = snapshot().maxOrNull() ?: 0
    @Synchronized fun average(): Long = snapshot().let { if (it.isEmpty()) 0 else it.sum() / it.size }

    /** At most [points] values, each the mean of an equal slice (so the chart keeps its shape). */
    fun downsample(points: Int): List<Long> {
        val s = snapshot()
        if (points <= 0 || s.size <= points) return s
        return List(points) { i -> val a = i * s.size / points; val b = maxOf(a + 1, (i + 1) * s.size / points); s.subList(a, b).sum() / (b - a) }
    }
}

/** Connection test (C-0414): fetches from an address the user chose for a bounded time and reports the speed. */
object ConnectionTest {
    data class Result(val ok: Boolean, val bytes: Long, val millis: Long, val firstByteMillis: Long, val httpCode: Int, val error: String? = null) {
        val bytesPerSecond: Long get() = if (millis <= 0) 0 else bytes * 1000 / millis
        val megabitsPerSecond: Double get() = bytesPerSecond * 8 / 1_000_000.0
    }

    fun run(url: String, http: HttpClient, maxMillis: Long = 8000, maxBytes: Long = 64L shl 20, clock: () -> Long = System::currentTimeMillis, shouldStop: () -> Boolean = { false }): Result {
        val t0 = clock()
        return try {
            http.execute(HttpRequest(url, "GET", mapOf("Accept-Encoding" to "identity", "Cache-Control" to "no-cache"))).use { r ->
                if (r.code !in 200..299) return Result(false, 0, clock() - t0, clock() - t0, r.code, "HTTP ${r.code}")
                val buf = ByteArray(64 * 1024)
                var total = 0L
                var first = -1L
                while (total < maxBytes && clock() - t0 < maxMillis && !shouldStop()) {
                    val n = r.body.read(buf)
                    if (n < 0) break
                    if (first < 0) first = clock() - t0
                    total += n
                }
                Result(total > 0, total, clock() - t0, maxOf(first, 0), r.code)
            }
        } catch (e: java.io.IOException) { Result(false, 0, clock() - t0, 0, 0, e.javaClass.simpleName) }
    }
}
