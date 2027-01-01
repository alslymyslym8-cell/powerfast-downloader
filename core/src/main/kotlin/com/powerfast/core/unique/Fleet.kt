package com.powerfast.core.unique

import com.powerfast.core.util.Json
import java.io.DataInputStream
import java.io.IOException
import java.net.InetAddress
import java.net.Socket

/**
 * X09: several phones record live streams together. One of them leads: the others report every few seconds and are
 * told what to record. When a phone goes silent, its streams move to another one.
 */
class FleetPlan(private val now: () -> Long = System::currentTimeMillis) {
    data class Room(val url: String, val label: String = "")
    data class Member(val name: String, val slots: Int, val labels: Set<String>, val recording: Set<String>, val failed: Set<String>, val seenAt: Long)
    data class State(val room: Room, val member: String?)

    private val rooms = LinkedHashMap<String, Room>()
    private val members = HashMap<String, Member>()
    private val given = HashMap<String, String>()
    private val refused = HashMap<Pair<String, String>, Long>()

    @Synchronized fun add(r: Room) { rooms[r.url] = r; assign() }
    @Synchronized fun remove(url: String) { rooms.remove(url); given.remove(url) }
    @Synchronized fun rooms(): List<Room> = rooms.values.toList()
    @Synchronized fun state(): List<State> { assign(); return rooms.values.map { State(it, given[it.url]) } }
    @Synchronized fun members(): List<Member> = members.values.filter { alive(it) }.sortedBy { it.name }

    /** A report of a phone; the answer is the complete list of what it should record now. */
    @Synchronized
    fun report(name: String, slots: Int, labels: Set<String>, recording: Set<String>, failed: Set<String>): List<String> {
        val back = members[name]?.let { !alive(it) } != false
        members[name] = Member(name, slots.coerceIn(0, 20), labels, recording, failed, now())
        for (u in failed) if (given[u] == name) { given.remove(u); refused[u to name] = now() }
        // A phone that returns keeps what nobody else took over, so nothing is cut for no reason.
        if (back) for (u in recording) if (u in rooms && given[u] == null) given[u] = name
        assign()
        return rooms.keys.filter { given[it] == name }
    }

    private fun alive(m: Member) = now() - m.seenAt < SILENT_MS

    private fun assign() {
        given.entries.removeAll { (u, m) -> u !in rooms || members[m]?.let(::alive) != true }
        refused.entries.removeAll { now() - it.value > AGAIN_MS }
        val load = HashMap<String, Int>().apply { given.values.forEach { merge(it, 1, Int::plus) } }
        for (r in rooms.values) {
            if (given[r.url] != null) continue
            val m = members.values.filter { alive(it) && (load[it.name] ?: 0) < it.slots && (r.label.isEmpty() || r.label in it.labels) && (r.url to it.name) !in refused }
                .minByOrNull { (load[it.name] ?: 0).toDouble() / it.slots } ?: continue
            given[r.url] = m.name
            load.merge(m.name, 1, Int::plus)
        }
    }

    companion object {
        const val SILENT_MS = 45_000L
        const val AGAIN_MS = 300_000L
        const val REPORT_MS = 10_000L
    }
}

/** The leader's side: takes reports from phones that know the code. */
class FleetServer(private val code: String, private val plan: FleetPlan, private val test: Boolean = false) : NearbyServer() {
    override fun allowed(a: InetAddress) = super.allowed(a) || (test && a.isLoopbackAddress)

    override fun serve(r: Request, s: Socket) {
        val n = r.header("Content-Length")?.toIntOrNull()?.takeIf { it in 1..200_000 }
        if (r.method != "POST" || r.target != "/${Sealed.door(code)}/fleet" || n == null) return answer(s, "404 Not Found")
        val body = ByteArray(n).also { DataInputStream(r.rest).readFully(it) }
        val out = try { FleetWire.answer(code, body, plan) } catch (e: RuntimeException) { null } ?: return answer(s, "403 Forbidden")
        answer(s, "200 OK", listOf("Content-Length: ${out.size}"))
        s.getOutputStream().write(out)
    }
}

/** Reports and answers are locked with a key from the code; a random number ties each answer to its report. */
object FleetWire {
    private fun session(code: String) = Sealed.Session("fleet|$code".toByteArray())
    private val random = java.security.SecureRandom()

    private fun lock(code: String, text: String): ByteArray { val n = random.nextLong() ushr 1; val b = text.toByteArray(); return java.nio.ByteBuffer.allocate(8).putLong(n).array() + session(code).lock(n, b, b.size) }
    private fun open(code: String, b: ByteArray): Map<String, Any?> { if (b.size < 24) throw IOException("damaged report"); val d = b.copyOfRange(8, b.size); return Json.parseObject(String(session(code).open(java.nio.ByteBuffer.wrap(b).long, d, d.size))) }

    private fun set(o: Map<String, Any?>, k: String) = (o[k] as? List<*>).orEmpty().map { it.toString() }.toSet()

    class Report(val token: String, val bytes: ByteArray)

    fun report(code: String, name: String, slots: Int, labels: Set<String>, recording: Set<String>, failed: Set<String>): Report {
        val token = Ticket.newCode(16)
        return Report(token, lock(code, Json.stringify(mapOf("token" to token, "name" to name, "slots" to slots, "labels" to labels.toList(), "recording" to recording.toList(), "failed" to failed.toList()))))
    }

    internal fun answer(code: String, b: ByteArray, plan: FleetPlan): ByteArray? {
        val o = try { open(code, b) } catch (e: IOException) { return null }
        val list = plan.report(o["name"].toString(), (o["slots"] as Number).toInt(), set(o, "labels"), set(o, "recording"), set(o, "failed"))
        return lock(code, Json.stringify(mapOf("token" to o["token"], "record" to list)))
    }

    fun orders(code: String, report: Report, answer: ByteArray): Set<String> {
        val o = open(code, answer)
        if (o["token"] != report.token) throw IOException("an old answer")
        return set(o, "record").filter { it.startsWith("http://") || it.startsWith("https://") }.toSet()
    }
}
