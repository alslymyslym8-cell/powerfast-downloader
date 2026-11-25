package com.powerfast.innovations.datacost

import com.powerfast.innovations.common.Hashes
import com.powerfast.innovations.common.MB

/**
 * N-024 — pre-download duplicate guard by digest and fingerprint. Announced digests (Digest / Repr-Digest /
 * Content-MD5 / ETag-as-hash, torrent info-hash) are certain; a head fingerprint (first megabyte + size) is a
 * strong hint that the user confirms.
 */
object DuplicateGuard {
    data class LibraryFile(val id: Long, val name: String, val size: Long, val digests: Map<String, String> = emptyMap(), val headFingerprint: String? = null)
    enum class Certainty { ANNOUNCED_DIGEST, HEAD_FINGERPRINT_CONFIRM, NONE }
    data class Match(val file: LibraryFile?, val certainty: Certainty, val probeBytes: Long)

    const val HEAD_BYTES: Int = 1_000_000 // probe cost ≤ 1 MB

    /** Fingerprint = SHA-256 over (size, first megabyte). */
    fun headFingerprint(size: Long, head: ByteArray): String =
        Hashes.sha256Hex(size.toString().toByteArray() + byteArrayOf(0) + head.copyOf(minOf(head.size, HEAD_BYTES)))

    /** Digests the server announces, normalised to algo -> lowercase hex. */
    fun announcedDigests(headers: Map<String, String>): Map<String, String> {
        val h = headers.mapKeys { it.key.lowercase() }; val out = LinkedHashMap<String, String>()
        for (name in listOf("repr-digest", "content-digest", "digest", "want-digest")) h[name]?.split(',')?.forEach { part ->
            val algo = part.substringBefore('=').trim().lowercase().replace("-", ""); var v = part.substringAfter('=', "").trim()
            if (v.startsWith(":") && v.endsWith(":") && v.length > 2) v = v.substring(1, v.length - 1)
            val bytes = runCatching { java.util.Base64.getDecoder().decode(v) }.getOrNull() ?: return@forEach
            val want = mapOf("sha256" to 32, "sha512" to 64, "sha" to 20, "sha1" to 20, "md5" to 16)[algo] ?: return@forEach
            if (bytes.size == want) out[if (algo == "sha") "sha1" else algo] = Hashes.hex(bytes) }
        h["content-md5"]?.let { v -> runCatching { java.util.Base64.getDecoder().decode(v.trim()) }.getOrNull()?.takeIf { it.size == 16 }?.let { out.putIfAbsent("md5", Hashes.hex(it)) } }
        for (name in listOf("x-checksum-sha256", "x-goog-meta-sha256", "x-amz-meta-sha256", "x-sha256")) h[name]?.trim()?.lowercase()?.takeIf { it.matches(Regex("[0-9a-f]{64}")) }?.let { out.putIfAbsent("sha256", it) }
        (h["x-linked-etag"] ?: h["etag"])?.let { e -> e.trim().removePrefix("W/").trim('"').lowercase().takeIf { it.matches(Regex("[0-9a-f]{64}")) }?.let { out.putIfAbsent("sha256", it) } }
        return out
    }

    fun check(library: List<LibraryFile>, size: Long?, announced: Map<String, String>, head: ByteArray? = null): Match {
        for ((algo, hex) in announced) library.firstOrNull { it.digests[algo]?.let { d -> Hashes.sameDigest(d, hex) } == true }?.let { return Match(it, Certainty.ANNOUNCED_DIGEST, 0) }
        if (size != null && head != null) { val fp = headFingerprint(size, head)
            library.firstOrNull { it.size == size && it.headFingerprint == fp }?.let { return Match(it, Certainty.HEAD_FINGERPRINT_CONFIRM, minOf(head.size, HEAD_BYTES).toLong()) }
            return Match(null, Certainty.NONE, minOf(head.size, HEAD_BYTES).toLong()) }
        return Match(null, Certainty.NONE, 0)
    }
    /** Is a head probe worth its cost? Only when a library file has exactly this size. */
    fun worthProbing(library: List<LibraryFile>, size: Long?): Boolean = size != null && library.any { it.size == size && it.headFingerprint != null }
}

/** N-027 — variant advisor with cost labels across file types. */
object VariantAdvisor {
    data class Variant(val id: String, val label: String, val bytes: Long?, /** Comparable quality: video height, audio kbps, 0 for "no pictures" editions… */ val quality: Int = 0,
        val kind: String = "file", /** CPU ABI of an app package, or null. */ val abi: String? = null, val audioOnly: Boolean = false)
    data class Line(val variant: Variant, val costMicro: Long?, val suitable: Boolean, val whyNot: String?)
    data class Advice(val lines: List<Line>, val preselected: Variant?)

    /** Lists every variant with size and cost; pre-selects the cheapest that meets [minQuality] and fits the phone's [deviceAbis]. */
    fun advise(variants: List<Variant>, microPerMb: Long, minQuality: Int = 0, deviceAbis: List<String> = emptyList(), wantAudioOnly: Boolean = false, budgetBytes: Long? = null): Advice {
        val lines = variants.map { v ->
            val why = when {
                v.abi != null && deviceAbis.isNotEmpty() && v.abi != "universal" && v.abi !in deviceAbis -> "wrong_architecture"
                v.audioOnly != wantAudioOnly && (wantAudioOnly || v.audioOnly) -> if (wantAudioOnly) "has_video" else "audio_only"
                v.quality < minQuality -> "below_minimum_quality"
                v.bytes == null -> "size_unknown"
                budgetBytes != null && v.bytes > budgetBytes -> "over_budget"
                else -> null }
            Line(v, v.bytes?.let { costMicro(it, microPerMb) }, why == null, why) }
        val best = lines.filter { it.suitable }.minWithOrNull(compareBy<Line>({ it.variant.bytes }, { -it.variant.quality }))
        return Advice(lines.sortedBy { it.variant.bytes ?: Long.MAX_VALUE }, best?.variant)
    }
}

/** N-033 — link inbox with zero-cost triage: captured links cost nothing until released. */
class LinkInbox(private val probeCostBytes: Long = 2_000) {
    enum class State { CAPTURED, PROBED, RELEASED, DISMISSED }
    data class Item(val id: Long, val url: String, val capturedAtMs: Long, val source: String?, val state: State = State.CAPTURED, val bytes: Long? = null, val name: String? = null, val probeError: String? = null)
    private val items = LinkedHashMap<Long, Item>(); private var next = 1L
    var probeBytesSpent: Long = 0; private set
    var payloadBytesSpent: Long = 0; private set   // stays 0 by construction: the inbox never downloads

    /** Capturing spends no byte. The same link is kept once. */
    fun capture(url: String, atMs: Long, source: String? = null): Item = items.values.firstOrNull { it.url == url && it.state != State.DISMISSED } ?: Item(next++, url, atMs, source).also { items[it.id] = it }
    fun items(): List<Item> = items.values.toList()

    /** Size probing runs in one batch and only under the policy (for example Wi-Fi only). [probe] is a HEAD-like request. */
    fun probeBatch(policyAllows: Boolean, probe: (String) -> Triple<Long?, String?, String?>): Int {
        if (!policyAllows) return 0; var n = 0
        for (it in items.values.filter { it.state == State.CAPTURED }) { val (bytes, name, err) = probe(it.url); probeBytesSpent += probeCostBytes
            items[it.id] = it.copy(state = State.PROBED, bytes = bytes, name = name, probeError = err); n++ }
        return n
    }
    data class Total(val count: Int, val knownBytes: Long, val unknownCount: Int, val costMicro: Long)
    fun total(ids: Collection<Long>, microPerMb: Long): Total { val sel = ids.mapNotNull { items[it] }
        val known = sel.sumOf { it.bytes ?: 0 }; return Total(sel.size, known, sel.count { it.bytes == null }, costMicro(known, microPerMb)) }
    /** Released items leave the inbox for the queue; the caller adds them. */
    fun release(ids: Collection<Long>): List<Item> = ids.mapNotNull { id -> items[id]?.takeIf { it.state == State.CAPTURED || it.state == State.PROBED }?.copy(state = State.RELEASED)?.also { items[id] = it } }
    fun dismiss(id: Long) { items[id]?.let { items[id] = it.copy(state = State.DISMISSED) } }
    val probeCostPerLink: Long get() = probeCostBytes
}

/** N-034 — network cost labels without mandatory location: the user labels a network; recognition by name is optional. */
class NetworkLabels {
    enum class Label { FREE, FRIEND, VOUCHER, EXPENSIVE, UNLABELLED }
    /**
     * A network key that needs no location permission: transport + metered flag + (for mobile) the SIM slot.
     * The Wi-Fi name is used only when the user allowed it and the system returns it.
     */
    data class NetworkKey(val transport: String, val metered: Boolean, val simSlot: Int? = null, val wifiName: String? = null) {
        val id: String get() = when { wifiName != null -> "wifi:$wifiName"; transport == "cellular" -> "sim${simSlot ?: 0}"; else -> "$transport:${if (metered) "metered" else "unmetered"}" }
    }
    private val labels = HashMap<String, Label>()
    fun labelOf(k: NetworkKey): Label = labels[k.id] ?: Label.UNLABELLED
    /** A new network must prompt for a label (within 10 s of connecting — the caller shows the card). */
    fun needsPrompt(k: NetworkKey): Boolean = k.id !in labels
    fun set(k: NetworkKey, l: Label) { labels[k.id] = l }
    fun export(): Map<String, String> = labels.mapValues { it.value.name }
    fun import(m: Map<String, String>) { for ((k, v) in m) runCatching { Label.valueOf(v) }.getOrNull()?.let { labels[k] = it } }

    data class Rule(val label: Label, val allowDownloads: Boolean, val maxBytesPerTask: Long? = null, val askFirst: Boolean = false)
    enum class Verdict { ALLOW, ASK, BLOCK }
    /** Unlabelled metered networks ask first; unlabelled unmetered networks are allowed. */
    fun verdict(k: NetworkKey, taskBytes: Long?, rules: List<Rule>): Verdict {
        val l = labelOf(k); val r = rules.firstOrNull { it.label == l }
        if (r == null) return if (l == Label.UNLABELLED && k.metered) Verdict.ASK else if (l == Label.EXPENSIVE) Verdict.ASK else Verdict.ALLOW
        return when { !r.allowDownloads -> Verdict.BLOCK; r.maxBytesPerTask != null && (taskBytes == null || taskBytes > r.maxBytesPerTask) -> Verdict.ASK; r.askFirst -> Verdict.ASK; else -> Verdict.ALLOW }
    }
}

/** N-031 — polite mode driven by latency: back off when latency rises above the learned baseline, recover after it returns. */
class PoliteMode(private val riseMs: Long = 100, private val minRate: Long = 16 * 1024, private val restoreAfterMs: Long = 30_000) {
    private val window = ArrayDeque<Long>(); private var baseline: Long? = null; private var calmSince: Long? = null
    /** Current cap in bytes/second; null = no cap. */
    var capBytesPerSecond: Long? = null; private set
    val baselineMs: Long? get() = baseline

    /** Feed one latency sample (for example a TCP connect or HEAD round trip to the gateway/first hop). */
    fun onSample(nowMs: Long, latencyMs: Long, currentRate: Long): Long? {
        val base = baseline
        val high = base != null && latencyMs >= base + riseMs
        if (!high) { window.addLast(latencyMs); if (window.size > 20) window.removeFirst(); baseline = window.sorted()[window.size / 4] } // low quartile = idle line
        if (high) { calmSince = null
            val from = capBytesPerSecond ?: currentRate
            capBytesPerSecond = maxOf(minRate, from / 2)
        } else if (capBytesPerSecond != null) {
            val since = calmSince ?: nowMs.also { calmSince = it }
            if (nowMs - since >= restoreAfterMs) { capBytesPerSecond = null; calmSince = null }
        }
        return capBytesPerSecond
    }
}

/** N-017 — balance from a pasted or shared operator message. Unknown formats return null: the app asks, never guesses. */
object OperatorMessage {
    data class Balance(val remainingBytes: Long, val expiresAtEpochDay: Long?, val matched: String)

    private fun digits(s: String): String = buildString { for (c in s) append(when (c) { in '٠'..'٩' -> '0' + (c - '٠'); in '۰'..'۹' -> '0' + (c - '۰'); '٫' -> '.'; '٬' -> ','; else -> c }) }
    private val UNIT = "(GB|G\\.B|جيجا ?بايت|جيجابايت|جيجا|قيقا|غيغا|ج\\.ب|MB|M\\.B|ميجا ?بايت|ميجابايت|ميجا|ميغا|م\\.ب|KB|كيلو ?بايت|ك\\.ب)"
    private val AMOUNT = Regex("(\\d+(?:[.,]\\d+)?)\\s*$UNIT", RegexOption.IGNORE_CASE)
    private val REMAIN = Regex("(remaining|balance|left|المتبقي|المتبقية|متبقي|الباقي|باقي|رصيدك|الرصيد|تبقى|تبقّى)", RegexOption.IGNORE_CASE)
    private val DATE = Regex("(\\d{1,4})[/\\-.](\\d{1,2})[/\\-.](\\d{1,4})")
    private val EXP = Regex("(expire|expiry|valid|until|صالح|صلاحية|تنتهي|ينتهي|انتهاء|حتى|لغاية)", RegexOption.IGNORE_CASE)

    private fun bytes(n: String, unit: String): Long {
        val v = n.replace(',', '.').toDouble(); val u = unit.lowercase().replace(".", "").replace(" ", "")
        val mult = when { u.startsWith("g") || u.startsWith("ج") || u.startsWith("ق") || u.startsWith("غ") -> 1000L * MB; u.startsWith("k") || u.startsWith("ك") -> 1000L; else -> MB }
        return Math.round(v * mult)
    }

    /**
     * Rule: the amount nearest AFTER a "remaining/balance" word (or nearest before it when none follows) is the
     * remainder. A message with amounts but no such word is ambiguous → null. [todayEpochDay] resolves 2-digit years.
     */
    fun parse(message: String, todayEpochDay: Long): Balance? {
        val t = digits(message)
        val amounts = AMOUNT.findAll(t).toList(); if (amounts.isEmpty()) return null
        val key = REMAIN.findAll(t).toList()
        val chosen = when {
            key.isNotEmpty() -> key.firstNotNullOfOrNull { k -> amounts.firstOrNull { it.range.first >= k.range.last && it.range.first - k.range.last <= 60 } }
                ?: key.firstNotNullOfOrNull { k -> amounts.lastOrNull { it.range.last <= k.range.first && k.range.first - it.range.last <= 30 } }
            else -> null
        } ?: return null
        var exp: Long? = null
        val dates = DATE.findAll(t).toList()
        val d = EXP.find(t)?.let { e -> dates.firstOrNull { it.range.first >= e.range.first } } ?: dates.singleOrNull()
        if (d != null) { val (a, b, c) = d.destructured
            val (y, m, day) = if (a.length == 4) Triple(a.toInt(), b.toInt(), c.toInt()) else Triple(c.toInt().let { if (it < 100) 2000 + it else it }, b.toInt(), a.toInt())
            exp = runCatching { java.time.LocalDate.of(y, m, day).toEpochDay() }.getOrNull()?.takeIf { it >= todayEpochDay - 1 && it <= todayEpochDay + 800 } }
        return Balance(bytes(chosen.groupValues[1], chosen.groupValues[2]), exp, chosen.value)
    }
}

/** N-109 / FR-381 — operator tariff catalogue pack: the user picks a bundle from a list instead of typing numbers. */
object TariffCatalogue {
    data class Offer(val id: String, val operator: String, val nameAr: String, val nameEn: String, val sizeBytes: Long, val priceMicro: Long, val validityDays: Int,
        val currency: String, val windowStartMinute: Int? = null, val windowEndMinute: Int? = null) {
        val microPerMb: Long get() = if (sizeBytes == 0L) 0 else priceMicro * MB / sizeBytes
    }
    data class Pack(val version: Int, val country: String, val updatedEpochDay: Long, val offers: List<Offer>)
    class PackException(message: String) : IllegalArgumentException(message)

    /**
     * Pack format (JSON): {"format":"powerfast-tariffs-1","version":3,"country":"YE","updated":20417,"offers":[{"id","operator","name_ar","name_en","mb","price","days","currency","window":"23:00-06:00"}]}
     * Prices in the pack are user-visible numbers (may have decimals).
     */
    fun parse(json: String): Pack {
        val o = try { com.powerfast.innovations.common.Json.obj(json) } catch (e: Exception) { throw PackException("not a tariff pack: ${e.message}") }
        if (o["format"] != "powerfast-tariffs-1") throw PackException("unknown pack format")
        val offers = (o["offers"] as? List<*> ?: throw PackException("offers missing")).map { x ->
            @Suppress("UNCHECKED_CAST") val m = x as? Map<String, Any?> ?: throw PackException("bad offer")
            fun s(k: String) = m[k] as? String ?: throw PackException("offer field $k missing")
            fun n(k: String) = (m[k] as? Number)?.toDouble() ?: throw PackException("offer field $k missing")
            if (n("mb") < 0 || n("price") < 0 || n("days") <= 0) throw PackException("offer ${m["id"]}: negative values")
            val w = (m["window"] as? String)?.let { parseWindow(it) ?: throw PackException("offer ${m["id"]}: bad window") }
            Offer(s("id"), s("operator"), s("name_ar"), s("name_en"), Math.round(n("mb") * MB), Math.round(n("price") * 1_000_000), n("days").toInt(), s("currency"), w?.first, w?.second) }
        if (offers.map { it.id }.toSet().size != offers.size) throw PackException("duplicate offer ids")
        return Pack((o["version"] as? Number)?.toInt() ?: throw PackException("version missing"), o["country"] as? String ?: "", (o["updated"] as? Number)?.toLong() ?: 0, offers)
    }
    fun parseWindow(s: String): Pair<Int, Int>? { val m = Regex("(\\d{1,2}):(\\d{2})-(\\d{1,2}):(\\d{2})").matchEntire(s.trim()) ?: return null
        val (a, b, c, d) = m.destructured; val st = a.toInt() * 60 + b.toInt(); val en = c.toInt() * 60 + d.toInt()
        return if (st in 0..1439 && en in 0..1439 && b.toInt() < 60 && d.toInt() < 60) st to en else null }

    /** A newer pack replaces the installed one; never an older or equal version. */
    fun shouldReplace(installed: Pack?, candidate: Pack): Boolean = installed == null || candidate.version > installed.version

    /** The picked offer becomes a ledger bundle (and a tariff window when the offer is limited to hours). */
    fun toBundle(o: Offer, network: String, nowMs: Long): Bundle = Bundle("${o.id}@$nowMs", o.nameEn, network, BundleKind.DATA_BYTES, o.sizeBytes, o.priceMicro, nowMs, nowMs + o.validityDays * 86_400_000L)
    fun toWindow(o: Offer): TariffWindow? = if (o.windowStartMinute != null && o.windowEndMinute != null) TariffWindow(o.id, o.nameEn, o.windowStartMinute, o.windowEndMinute, o.microPerMb) else null
}
