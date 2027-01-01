package com.powerfast.core.unique

import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportRequest
import java.io.IOException
import okhttp3.OkHttpClient
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class HelpersTest {
    @Test
    fun `streams are shared out and move on when a phone goes silent`() {
        var t = 0L
        val p = FleetPlan { t }
        listOf("a", "b", "c").forEach { p.add(FleetPlan.Room("https://s/$it")) }
        p.add(FleetPlan.Room("https://s/home", "home"))
        val one = p.report("one", 2, emptySet(), emptySet(), emptySet())
        assertEquals(2, one.size)
        val two = p.report("two", 3, setOf("home"), emptySet(), emptySet())
        assertEquals(setOf("https://s/c", "https://s/home"), two.toSet())
        t = 50_000
        // "one" is silent; "two" has room for one more.
        assertEquals(3, p.report("two", 3, setOf("home"), two.toSet(), emptySet()).size)
        // "one" returns: it goes on only with what nobody took over.
        val back = p.report("one", 2, emptySet(), one.toSet(), emptySet())
        assertEquals(1, back.size)
        // A stream that fails on one phone is tried by another, not by the same again.
        val three = p.report("three", 1, emptySet(), emptySet(), emptySet())
        assertTrue(three.isEmpty())
        assertTrue(p.report("one", 2, emptySet(), emptySet(), back.toSet()).isEmpty())
        assertEquals(back, p.report("three", 1, emptySet(), emptySet(), emptySet()))
        assertEquals(4, p.state().count { it.member != null })
    }

    @Test
    fun `reports travel locked and only phones with the code are heard`() {
        val code = Ticket.newCode()
        val plan = FleetPlan().apply { add(FleetPlan.Room("https://s/a")) }
        FleetServer(code, plan, test = true).use { s ->
            val root = "http://127.0.0.1:${s.start()}/${Sealed.door(code)}/fleet"
            val tr = OkHttpTransport(OkHttpClient(), ProxyRoute.Direct)
            fun send(c: String) = FleetWire.report(c, "me", 1, emptySet(), emptySet(), emptySet()).let { r -> tr.newCall(TransportRequest(root, post = r.bytes)).execute().use { it.code to if (it.code == 200) FleetWire.orders(c, r, it.body.readBytes()) else null } }
            assertEquals(200 to setOf("https://s/a"), send(code))
            assertEquals(403, send("another123code").first)
        }
    }

    private val old = "<html><body><div class=box><a class=get href=/f/one.zip>Download file</a><a href=/about>About</a></div></body></html>"
    private val new = "<html><body><main><p><a href=/help>Help</a></p><p class=area><a class='btn get2' href=/f/one.zip>Download file</a></p></main></body></html>"
    private fun site(html: String): (String) -> String = { u -> if (u == "https://files.example/p/7") html else throw IOException("HTTP 404") }
    private val probe: (String) -> SitePlugin.File = { u -> SitePlugin.File(u.substringAfterLast('/'), if (u.endsWith("/f/one.zip")) 500 else 10, u.endsWith("about")) }

    @Test
    fun `a recipe finds the file, tells when it broke, and repairs itself after a redesign`() {
        val p = SitePlugin.parse("""{"name":"Files","match":"^https://files\\.example/p/","steps":["get {url}","find a.get [href]"],"test":{"url":"https://files.example/p/7","size":500}}""")
        assertTrue(p.handles("https://files.example/p/9"))
        val (bad, found) = p.check(site(old), probe)
        assertNull(bad)
        assertEquals("https://files.example/f/one.zip", found!!.url)
        val known = SitePlugin.parse(p.copy(prints = found.prints).toJson())
        assertNotNull(known.check(site(new), probe).first)
        assertNull(p.healed(site(new)))
        val fixed = known.healed(site(new))!!
        assertNull(fixed.check(site(new), probe).first)
        assertThrows(IOException::class.java) { p.copy(steps = listOf("make http://192.168.1.1/x")).resolve("https://files.example/p/7", site(old)) }
        assertEquals(listOf("get {url}", "find p.area a [href]"), SitePlugin.parseSteps("Sure: {\"steps\":[\"get {url}\",\"find p.area a [href]\"]}"))
        assertNull(SitePlugin.parseSteps("{\"steps\":[\"run rm\"]}"))
    }

    @Test
    fun `steps with patterns and kept values`() {
        val p = SitePlugin("n", "x", listOf("get {url}", "regex data-id=\"(\\d+)\"", "keep id", "make https://cdn.example/{id}/{last}.bin"), SitePlugin.Check("https://s.example/v/abc"))
        assertEquals("https://cdn.example/42/abc.bin", p.resolve("https://s.example/v/abc") { "<b data-id=\"42\">" }.url)
    }

    @Test
    fun `the assistant searches within its budget and can only offer links that exist`() {
        val answers = ArrayDeque(listOf("""{"search":"blender download"}""", "hm", """{"open":"https://evil.example/"}""", """{"open":"https://www.blender.org/download/"}""",
            """{"links":[{"title":"Blender","url":"https://www.blender.org/b.zip","why":"official"},{"title":"Fake","url":"https://made.up/b.zip","why":""}],"note":"ok"}"""))
        val opened = ArrayList<String>()
        val r = Assistant.find("Blender", 5, { answers.removeFirst() }, { listOf(Assistant.Link("Blender", "https://www.blender.org/download/", "")) }, { opened += it; "<a href=/b.zip>zip</a>" })
        assertEquals(listOf("https://www.blender.org/b.zip"), r.links.map { it.url })
        assertEquals(listOf("https://www.blender.org/download/"), opened)
        assertEquals(0, Assistant.find("x", 0, { """{"search":"x"}""" }, { emptyList() }, { "" }).links.size)
        assertEquals("hi", Assistant.answer("""{"choices":[{"message":{"role":"assistant","content":"hi"}}]}"""))
        assertThrows(IOException::class.java) { Assistant.answer("""{"error":{"message":"wrong key"}}""") }
        val h = Assistant.hits("<div><a href='//s.example/l/?uddg=https%3A%2F%2Fa.org%2Fx&r=1'>A result</a> about x</div><a href='/settings'>Settings</a>", "https://html.s.example/html/")
        assertEquals(listOf("https://a.org/x"), h.map { it.url })
    }

    @Test
    fun `words become subtitles and can be found`() {
        val w = "one two three".split(' ').mapIndexed { i, s -> Speech.Word(s, i * 400L, i * 400L + 300) } + listOf(Speech.Word("أَهْلًا", 5_000, 5_200), Speech.Word("مدرسة", 5_300, 5_600))
        val l = Speech.lines(w)
        assertEquals(listOf("one two three", "أَهْلًا مدرسة"), l.map { it.text })
        assertTrue(Speech.srt(l).startsWith("1\n00:00:00,000 --> 00:00:01,100\none two three\n\n2\n00:00:05,000 --> 00:00:06,000\n"))
        assertEquals(w, Speech.load(Speech.store(w)))
        assertEquals(listOf(5_000L), Speech.find(w, "اهلا مدرسه").map { it.fromMs })
        assertEquals(listOf(400L), Speech.find(w, "two thr").map { it.fromMs })
        assertTrue(Speech.find(w, "three two").isEmpty())
    }
}
