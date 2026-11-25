package com.powerfast.innovations.datacost

import com.powerfast.innovations.common.MB

/** Prices are whole "micro" currency units per megabyte (1 riyal = 1,000,000 micro), so sums stay exact. */
fun costMicro(bytes: Long, microPerMb: Long): Long = Math.floorDiv(Math.multiplyExact(bytes, microPerMb), MB)

/**
 * N-015 / FR-315 — bundle ledger with expiry and voucher types; N-030 — torrent upload inside the same budget.
 * Every protocol reports its measured bytes (down and up) here; one ledger, exact integer sums.
 */
enum class BundleKind { DATA_BYTES, VOUCHER_BYTES, VOUCHER_TIME }
enum class Direction { DOWN, UP }
enum class LimitState { OK, SOFT_LIMIT, HARD_LIMIT, EXPIRED, EXHAUSTED }

data class Bundle(
    val id: String, val name: String,
    /** SIM slot / network label this bundle pays for, e.g. "sim1", "wifi:home". */
    val network: String,
    val kind: BundleKind,
    val sizeBytes: Long,                 // 0 for VOUCHER_TIME
    val priceMicro: Long,
    val startsAtMs: Long, val expiresAtMs: Long,
    val softLimitBytes: Long? = null,    // warn when the remainder falls to this
    val hardReserveBytes: Long = 0,      // never spend below this remainder
)
data class LedgerEntry(val bundleId: String?, val network: String, val atMs: Long, val bytes: Long, val direction: Direction,
    val protocol: String, val taskId: Long?, val host: String?, val fileName: String?, val redownload: Boolean = false, val priceMicroPerMb: Long = 0)

class BundleLedger {
    private val bundles = LinkedHashMap<String, Bundle>()
    private val entries = ArrayList<LedgerEntry>()
    private val used = HashMap<String, Long>()

    fun put(b: Bundle) { require(b.expiresAtMs > b.startsAtMs) { "expiry before start" }; require(b.sizeBytes >= 0); bundles[b.id] = b }
    fun remove(id: String) { bundles.remove(id) }
    fun bundles(): List<Bundle> = bundles.values.toList()
    fun entries(): List<LedgerEntry> = entries.toList()

    /** The bundle that pays for traffic on [network] at [atMs]: active, not exhausted, soonest expiry first. */
    fun payer(network: String, atMs: Long): Bundle? = bundles.values
        .filter { it.network == network && atMs >= it.startsAtMs && atMs < it.expiresAtMs && (it.kind == BundleKind.VOUCHER_TIME || remaining(it.id) > 0) }
        .minByOrNull { it.expiresAtMs }

    /** Records measured bytes (any protocol, down or up). Returns the entry with the bundle that paid. */
    fun record(network: String, atMs: Long, bytes: Long, direction: Direction, protocol: String, taskId: Long? = null, host: String? = null,
               fileName: String? = null, redownload: Boolean = false, fallbackMicroPerMb: Long = 0): LedgerEntry {
        require(bytes >= 0)
        val b = payer(network, atMs)
        val price = when { b == null -> fallbackMicroPerMb; b.kind == BundleKind.VOUCHER_TIME || b.sizeBytes == 0L -> 0; else -> b.priceMicro * MB / b.sizeBytes }
        val e = LedgerEntry(b?.id, network, atMs, bytes, direction, protocol, taskId, host, fileName, redownload, price)
        entries += e; if (b != null) used[b.id] = (used[b.id] ?: 0) + bytes
        return e
    }

    fun usedBytes(id: String): Long = used[id] ?: 0
    fun remaining(id: String): Long { val b = bundles[id] ?: return 0; return if (b.kind == BundleKind.VOUCHER_TIME) Long.MAX_VALUE else (b.sizeBytes - usedBytes(id)).coerceAtLeast(0) }
    /** Bytes that may still be spent without touching the hard reserve. */
    fun spendable(id: String): Long { val b = bundles[id] ?: return 0; return if (b.kind == BundleKind.VOUCHER_TIME) Long.MAX_VALUE else (remaining(id) - b.hardReserveBytes).coerceAtLeast(0) }
    /** Sets the remainder from an operator message (N-017): the ledger follows the operator, not its own count. */
    fun correctRemaining(id: String, remainingBytes: Long, expiresAtMs: Long? = null) {
        val b = bundles[id] ?: return; used[id] = (b.sizeBytes - remainingBytes).coerceAtLeast(0)
        if (expiresAtMs != null) bundles[id] = b.copy(expiresAtMs = expiresAtMs)
    }

    fun state(id: String, nowMs: Long): LimitState {
        val b = bundles[id] ?: return LimitState.EXPIRED
        return when {
            nowMs >= b.expiresAtMs -> LimitState.EXPIRED
            b.kind == BundleKind.VOUCHER_TIME -> LimitState.OK
            remaining(id) == 0L -> LimitState.EXHAUSTED
            spendable(id) == 0L -> LimitState.HARD_LIMIT
            b.softLimitBytes != null && remaining(id) <= b.softLimitBytes -> LimitState.SOFT_LIMIT
            else -> LimitState.OK
        }
    }

    /** May a transfer of [bytes] start? Hard limit: never (it would cross the reserve). */
    fun allows(id: String, bytes: Long, nowMs: Long): Boolean = state(id, nowMs).let { it != LimitState.EXPIRED && it != LimitState.EXHAUSTED && it != LimitState.HARD_LIMIT } && bytes <= spendable(id)
}

/** N-030 — seeding limit in bytes tied to the ledger: stop when the allowance or the bundle's spendable part is used. */
class UploadBudget(private val ledger: BundleLedger, private val bundleId: String?, private val limitBytes: Long) {
    var uploaded: Long = 0; private set
    /** How many of [wanted] upload bytes may be sent now (0 = stop seeding). Exact: never exceeds the limit. */
    fun grant(wanted: Long): Long {
        val byLimit = (limitBytes - uploaded).coerceAtLeast(0)
        val byBundle = bundleId?.let { ledger.spendable(it) } ?: Long.MAX_VALUE
        return minOf(wanted, byLimit, byBundle).coerceAtLeast(0)
    }
    fun onUploaded(network: String, atMs: Long, bytes: Long, taskId: Long?) { uploaded += bytes; ledger.record(network, atMs, bytes, Direction.UP, "torrent", taskId) }
    val shouldStop: Boolean get() = grant(1) == 0L
    /** Upload cost line of the commit card. */
    fun plannedCostMicro(microPerMb: Long): Long = costMicro(limitBytes, microPerMb)
}

/** N-014 — spend history by file, site and day. Totals are sums of ledger entries, exactly. */
object SpendHistory {
    data class Total(val key: String, val bytes: Long, val costMicro: Long, val redownloadBytes: Long)
    private fun total(key: String, es: List<LedgerEntry>) = Total(key, es.sumOf { it.bytes }, es.sumOf { costMicro(it.bytes, it.priceMicroPerMb) }, es.filter { it.redownload }.sumOf { it.bytes })
    private fun group(es: List<LedgerEntry>, key: (LedgerEntry) -> String) = es.groupBy(key).map { total(it.key, it.value) }.sortedByDescending { it.bytes }

    fun byFile(es: List<LedgerEntry>) = group(es) { it.fileName ?: "(${it.protocol})" }
    fun bySite(es: List<LedgerEntry>) = group(es) { it.host ?: "(${it.protocol})" }
    /** [zoneOffsetMs] shifts UTC to the user's day. Key = days since epoch, formatted yyyy-MM-dd. */
    fun byDay(es: List<LedgerEntry>, zoneOffsetMs: Long = 0) = group(es) { java.time.LocalDate.ofEpochDay(Math.floorDiv(it.atMs + zoneOffsetMs, 86_400_000L)).toString() }.sortedBy { it.key }
    fun byMonth(es: List<LedgerEntry>, zoneOffsetMs: Long = 0) = group(es) { java.time.LocalDate.ofEpochDay(Math.floorDiv(it.atMs + zoneOffsetMs, 86_400_000L)).toString().substring(0, 7) }.sortedBy { it.key }
    fun all(es: List<LedgerEntry>) = total("all", es)

    /** CSV export (RFC 4180 quoting; formula-injection guard for spreadsheet apps). */
    fun csv(es: List<LedgerEntry>): String {
        val sb = StringBuilder("at_ms,network,bundle,direction,protocol,host,file,bytes,cost_micro,redownload\n")
        for (e in es) sb.append(e.atMs).append(',').append(q(e.network)).append(',').append(q(e.bundleId ?: "")).append(',').append(e.direction).append(',')
            .append(q(e.protocol)).append(',').append(q(e.host ?: "")).append(',').append(q(e.fileName ?: "")).append(',').append(e.bytes).append(',')
            .append(costMicro(e.bytes, e.priceMicroPerMb)).append(',').append(e.redownload).append('\n')
        return sb.toString()
    }
    private fun q(s: String): String { val v = if (s.isNotEmpty() && s[0] in "=+-@\t\r") "'$s" else s
        return if (v.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) "\"" + v.replace("\"", "\"\"") + "\"" else v }
}
