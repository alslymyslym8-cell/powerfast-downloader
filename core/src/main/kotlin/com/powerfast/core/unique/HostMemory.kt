package com.powerfast.core.unique

import com.powerfast.core.util.Json

/**
 * What the app learned about each site (unique features R04, R05, R07, X18): how many connections it accepts, which
 * number of connections was fastest, and how fast each network path ("wifi", "mobile", "default") reached it.
 * Only host names are kept, never paths or queries. Everything stays on the device. Pure and thread-safe.
 */
class HostMemory(private val clock: () -> Long = System::currentTimeMillis) {
    /** [cap] = accepted connections learned from a refusal at [capAt]; [speeds] = connections → average bytes/s. */
    data class Entry(
        val cap: Int? = null,
        val capAt: Long = 0,
        val speeds: Map<Int, Sample> = emptyMap(),
        val paths: Map<String, Sample> = emptyMap(),
        val usedAt: Long = 0,
    )

    data class Sample(val bytesPerSecond: Long, val count: Int) {
        /** New measurements weigh 30 %, so one odd run does not replace what was learned. */
        fun plus(v: Long): Sample = if (count == 0) Sample(v, 1) else Sample((bytesPerSecond * 7 + v * 3) / 10, minOf(count + 1, 1000))
    }

    private val lock = Any()
    private val hosts = HashMap<String, Entry>()

    fun entry(host: String): Entry? = synchronized(lock) { hosts[host.lowercase()] }

    fun size(): Int = synchronized(lock) { hosts.size }

    fun clear() = synchronized(lock) { hosts.clear() }

    private fun edit(host: String, f: (Entry) -> Entry) = synchronized(lock) {
        val h = host.lowercase()
        hosts[h] = f(hosts[h] ?: Entry()).copy(usedAt = clock())
        while (hosts.size > MAX_HOSTS) hosts.remove(hosts.minByOrNull { it.value.usedAt }!!.key)
    }

    /** The server answered 429 or 503 while [active] connections were open: it accepts fewer than that. */
    fun refused(host: String, active: Int) = edit(host) { e ->
        val current = capOf(e)
        val next = (active - 1).coerceAtLeast(1)
        e.copy(cap = if (current == null) next else minOf(current, next), capAt = clock())
    }

    /** The learned limit, forgotten after a week so a changed server gets another chance. Null = none known. */
    fun cap(host: String): Int? = entry(host)?.let { capOf(it) }

    private fun capOf(e: Entry): Int? = e.cap?.takeIf { clock() - e.capAt < CAP_TTL_MS }

    /** A run with [connections] moved data at [bytesPerSecond]. */
    fun measured(host: String, connections: Int, bytesPerSecond: Long) {
        if (connections < 1 || bytesPerSecond <= 0) return
        edit(host) { it.copy(speeds = it.speeds + (connections to (it.speeds[connections] ?: Sample(0, 0)).plus(bytesPerSecond))) }
    }

    fun measuredPath(host: String, path: String, bytesPerSecond: Long) {
        if (bytesPerSecond <= 0) return
        edit(host) { it.copy(paths = it.paths + (path to (it.paths[path] ?: Sample(0, 0)).plus(bytesPerSecond))) }
    }

    fun pathSpeed(host: String, path: String): Long? = entry(host)?.paths?.get(path)?.bytesPerSecond

    /** Best speed ever averaged from [host]; used to order mirrors. Null = never measured. */
    fun bestSpeed(host: String): Long? = entry(host)?.speeds?.values?.maxOfOrNull { it.bytesPerSecond }

    /**
     * Connections to use for the next download. Never above [requested] (the user's number) nor the learned cap.
     * After a few runs the fewest connections that reach 90 % of the best known speed are preferred: the same speed
     * with fewer connections means less battery and fewer refusals. [requested] itself is always measured first.
     */
    fun connections(host: String, requested: Int): Int {
        val e = entry(host) ?: return requested
        val top = minOf(requested, capOf(e) ?: requested).coerceAtLeast(1)
        if ((e.speeds[top]?.count ?: 0) < MIN_RUNS) return top
        val known = e.speeds.filter { it.key <= top && it.value.count >= MIN_RUNS }
        val best = known.values.maxOf { it.bytesPerSecond }
        val good = known.filter { it.value.bytesPerSecond * 10 >= best * 9 }.keys.min()
        // One step down is tried when the smallest good number has no measured neighbour below it.
        val lower = (good / 2).coerceAtLeast(1)
        return if (lower < good && (e.speeds[lower]?.count ?: 0) < MIN_RUNS) lower else good
    }

    fun toJson(): String = synchronized(lock) {
        fun samples(m: Map<*, Sample>) = m.entries.associate { (k, v) -> k.toString() to listOf(v.bytesPerSecond, v.count) }
        Json.stringify(
            hosts.entries.associate { (h, e) ->
                h to linkedMapOf<String, Any?>("cap" to e.cap, "capAt" to e.capAt, "speeds" to samples(e.speeds), "paths" to samples(e.paths), "usedAt" to e.usedAt)
            },
        )
    }

    /** Replaces the content with [json]; damaged text leaves the memory empty. */
    fun load(json: String?) {
        val root = try {
            if (json.isNullOrBlank()) null else Json.parse(json) as? Map<*, *>
        } catch (e: Json.ParseException) {
            null
        }
        fun samples(v: Any?): Map<String, Sample> = (v as? Map<*, *>).orEmpty().entries.mapNotNull { (k, s) ->
            val l = s as? List<*> ?: return@mapNotNull null
            val speed = (l.getOrNull(0) as? Number)?.toLong() ?: return@mapNotNull null
            val n = (l.getOrNull(1) as? Number)?.toInt() ?: return@mapNotNull null
            k.toString() to Sample(speed, n)
        }.toMap()
        synchronized(lock) {
            hosts.clear()
            root?.forEach { (h, v) ->
                val m = v as? Map<*, *> ?: return@forEach
                hosts[h.toString()] = Entry(
                    cap = (m["cap"] as? Number)?.toInt()?.takeIf { it in 1..64 },
                    capAt = (m["capAt"] as? Number)?.toLong() ?: 0,
                    speeds = samples(m["speeds"]).mapNotNull { (k, s) -> k.toIntOrNull()?.let { it to s } }.toMap(),
                    paths = samples(m["paths"]),
                    usedAt = (m["usedAt"] as? Number)?.toLong() ?: 0,
                )
            }
        }
    }

    companion object {
        const val MAX_HOSTS = 300
        const val MIN_RUNS = 2
        const val CAP_TTL_MS = 7 * 24 * 3_600_000L
    }
}
