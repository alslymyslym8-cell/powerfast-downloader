package com.powerfast.core.unique

import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.TransportRequest
import java.io.File
import java.io.IOException
import java.net.Socket
import java.util.Random
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class SitesTest {
    @TempDir
    lateinit var dir: File

    @Test
    fun `one version of each title is kept, all discs stay`() {
        val l = listOf("Alpha (Japan).zip", "Alpha (USA).zip", "Alpha (USA) (Rev 1).zip", "Alpha (Europe) (Rev 2).zip", "Beta Run (Europe) (Beta).zip",
            "Quest, The (USA) (Disc 1).zip", "Quest, The (USA) (Disc 2).zip", "Quest, The (Japan) (Disc 1).zip", "Alpha (USA) (Proto).zip")
        assertEquals(listOf("Alpha (USA) (Rev 1).zip", "Beta Run (Europe) (Beta).zip", "Quest, The (USA) (Disc 1).zip", "Quest, The (USA) (Disc 2).zip"), OneVersion.choose(l) { it })
        assertEquals("Alpha (Japan).zip", OneVersion.choose(l, listOf("Japan")) { it }[0])
    }

    @Test
    fun `the largest model that fits the phone comes first and parts stay together`() {
        val g = 1L shl 30
        assertEquals("https://huggingface.co/api/models/org/Model-GGUF/tree/main?recursive=true", ModelPicker.apiUrl("https://huggingface.co/org/Model-GGUF"))
        assertNull(ModelPicker.apiUrl("https://huggingface.co/datasets/thing"))
        assertEquals("https://huggingface.co/org/m/resolve/v2/a%20b/x.gguf", ModelPicker.fileUrl("https://huggingface.co/org/m/tree/v2", "a b/x.gguf"))
        val c = ModelPicker.choices(listOf(
            ModelPicker.Item("m-Q2_K.gguf", 2 * g), ModelPicker.Item("m-Q4_K_M.gguf", 3 * g), ModelPicker.Item("m-Q8_0-00001-of-00002.gguf", 4 * g),
            ModelPicker.Item("m-Q8_0-00002-of-00002.gguf", 3 * g), ModelPicker.Item("mmproj-F16.gguf", g / 2), ModelPicker.Item("README.md", 100),
        ), 8 * g)
        assertEquals(listOf("Q4_K_M", "Q2_K", "Q8_0", "mmproj-F16.gguf"), c.map { it.label })
        assertEquals(listOf(true, true, false, null), c.map { it.fits })
        assertEquals(2, c[2].files.size)
        val s = ModelPicker.choices(listOf(ModelPicker.Item("model.safetensors", g), ModelPicker.Item("pytorch_model.bin", g), ModelPicker.Item("config.json", 10)), 8 * g)
        assertEquals(listOf("model.safetensors", "config.json"), s.single().files.map { it.path })
    }

    private fun res(n: String) = javaClass.getResourceAsStream("/unique/$n")!!.readBytes()

    @Test
    fun `adverts that differ between two copies are cut without touching the episode`() {
        val ep = res("ep.mp3"); val f = AdCut.frames(ep)
        val at = f[600].at
        fun copy(ad: String) = res(ad) + ep.copyOfRange(0, at) + res(ad) + ep.copyOfRange(at, ep.size)
        val a = copy("ad1.mp3"); val b = copy("ad2.mp3")
        val r = AdCut.compare(AdCut.frames(a), AdCut.frames(b))
        val out = r.keep.map { a.copyOfRange(it.at, it.at + it.size) }.reduce { x, y -> x + y }
        assertArrayEquals(ep.copyOfRange(f[0].at, f.last().at + f.last().size), out)
        assertEquals(2, r.cuts.size)
        assertEquals(7.0, (r.cuts[0].toMs - r.cuts[0].fromMs) / 1000.0, 0.2)
        assertThrows(IOException::class.java) { AdCut.compare(AdCut.frames(ep), AdCut.frames(res("ad1.mp3"))) }
        assertTrue(AdCut.compare(f, f).cuts.isEmpty())
    }

    @Test
    fun `a link is found again after the page was redesigned`() {
        val old = """<html><body><div id=main><h1>Files</h1><ul class=list><li><a class="dl big" href="/files/app-1.2.zip">Download version 1.2</a></li><li><a href="/files/manual.pdf">Manual</a></li></ul></div></body></html>"""
        val new = """<html><body><header><nav><a href="/">Home</a><a href="/help">Help</a></nav></header><main><section><p>Get it</p><a class="button dl" href="/files/app-2.10.zip">Download version 2.10</a> <a href="/files/manual.pdf">Manual</a></section></main></body></html>"""
        val p = ElementFinder.printOfLink(old, "https://e.org/p", "https://e.org/files/app-1.2.zip")!!
        val q = ElementFinder.fromJson(p.toJson())
        assertEquals(p, q)
        assertEquals("https://e.org/files/app-2.10.zip", ElementFinder.findLink(new, "https://e.org/p", q))
        assertNull(ElementFinder.findLink("<a href='/login'>Sign in</a><a href='/about'>About us</a>", "https://e.org/p", q))
    }

    private fun site(pages: Map<String, Pair<String, String>>, asked: MutableList<String>): (String) -> WebArchive.Page = { u ->
        synchronized(asked) { asked += u }
        val p = pages[u.removePrefix("https://e.org")]
        if (u.endsWith("/moved")) WebArchive.Page("https://e.org/a", 200, "text/html", emptyList(), pages["/a"]!!.second.toByteArray())
        else if (p == null) WebArchive.Page(u, 404, "", emptyList(), ByteArray(0)) else WebArchive.Page(u, 200, p.first, listOf("Content-Type" to p.first, "Set-Cookie" to "secret=1"), p.second.toByteArray())
    }

    @Test
    fun `a site is saved with what its pages show, rules change while it runs, and it goes on after a stop`() {
        val html = "text/html"
        val pages = mapOf(
            "/" to (html to "<link rel=stylesheet href=/s.css><img srcset='/i1.png 1x, /i2.png 2x'><a href=/a>A</a><a href=/trap/1>T</a><a href='https://other.org/x'>o</a><a href=/secret/x>s</a><a href=/moved>m</a>"),
            "/a" to (html to "<p>hello world</p><img src=/i1.png>"), "/s.css" to ("text/css" to "body{background:url(bg.png)}"),
            "/bg.png" to ("image/png" to "x"), "/i1.png" to ("image/png" to "x"), "/i2.png" to ("image/png" to "x"), "/robots.txt" to ("text/plain" to "User-agent: *\nDisallow: /secret/\n"),
        ) + (1..50).associate { "/trap/$it" to (html to "<a href=/trap/${it + 1}>next</a>") }
        val asked = ArrayList<String>()
        var rules = "delay 0\nparallel 1\ndepth 40\n"
        WebArchive(dir).use { ar ->
            SiteGrab("https://e.org/", ar, { rules }, site(pages, asked)).run { p -> if (p.now.endsWith("/trap/5")) rules += "- /trap/*\n" }
            assertTrue(ar.has("https://e.org/bg.png") && ar.has("https://e.org/i2.png") && ar.has("http://www.e.org/a"))
            assertFalse(ar.has("https://e.org/trap/7"))
            assertFalse(asked.any { "secret" in it || "other.org" in it })
            assertEquals("<p>hello world</p><img src=/i1.png>", String(ar.open("https://e.org/moved")!!.body))
            assertTrue(ar.get("https://e.org/a")!!.headers.none { it.first.equals("set-cookie", true) })
        }
        val before = asked.size
        WebArchive(dir).use { ar ->
            SiteGrab("https://e.org/", ar, { rules }, site(pages, asked)).run { }
            assertEquals(listOf("https://e.org/robots.txt"), asked.drop(before))
            val good = SaveCheck.page(ar, WebArchive.Page("https://e.org/a", 200, html, emptyList(), "<p>hello world</p><img src=/i1.png>".toByteArray()))
            assertEquals(100, good.score)
            val bad = SaveCheck.page(ar, WebArchive.Page("https://e.org/a", 200, html, emptyList(), "<p>hello new world of text</p><img src=/new.png>".toByteArray()))
            assertEquals(listOf("https://e.org/new.png"), bad.missing)
            assertTrue(bad.textPercent in 50..70)
        }
        File("/tmp/site-test.warc.gz").let { f -> runCatching { File(dir, "site.warc.gz").copyTo(f, true) } }
    }

    @Test
    fun `rules report what they do not understand, pictures are compared with a small tolerance`() {
        val r = GrabRules("# x\n- *.zip\n+ /docs/\nparallel 0\nspeed 9\ndelay -1")
        assertEquals(listOf("speed 9", "delay -1"), r.mistakes)
        assertTrue(r.allows("https://e.org/docs/a") && !r.allows("https://e.org/docs/a.zip") && !r.allows("https://e.org/b"))
        assertEquals(0, r.parallel)
        val a = IntArray(100) { if (it % 10 == 3) -0x1000000 else -1 }
        val moved = IntArray(100) { if (it % 10 == 4) -0x1000000 else -1 }
        assertTrue(SaveCheck.picture(a, moved, 10) > 95)
        assertEquals(0, SaveCheck.picture(IntArray(100) { -1 }, IntArray(100) { -0x1000000 }, 10))
    }

    @Test
    fun `the second device gets a game update from the phone`() {
        val file = ByteArray(3_500_000).also { Random(8).nextBytes(it) }
        val served = AtomicInteger()
        MockWebServer().use { web ->
            web.dispatcher = object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    if (request.url.encodedPath == "/small") return MockResponse.Builder().body("hi").build()
                    val m = Regex("bytes=(\\d+)-(\\d+)").find(request.headers["Range"]!!)!!
                    val (a, b) = m.groupValues.drop(1).map { it.toInt() }
                    served.addAndGet(b - a + 1)
                    return MockResponse.Builder().code(206).addHeader("ETag", "\"1\"").addHeader("Content-Range", "bytes $a-$b/${file.size}").body(Buffer().write(file, a, b - a + 1)).build()
                }
            }
            web.start()
            val hit = AtomicLong()
            var limit = 100L shl 20
            StoreCache(File(dir, "c"), { limit }, OkHttpTransport(OkHttpClient(), ProxyRoute.Direct), { h, p -> Socket(h, p) }, { c, n -> if (c) hit.addAndGet(n) }, test = true).use { c ->
                val t = OkHttpTransport(OkHttpClient(), ProxyRoute.Http("127.0.0.1", c.start()))
                fun get(path: String, from: Long? = null, to: Long? = null) = t.newCall(TransportRequest(web.url(path).toString(), from, to)).execute().use { it.body.readBytes() }
                assertArrayEquals(file, get("/update?token=1"))
                assertEquals(0, hit.get())
                val once = served.get()
                assertArrayEquals(file, get("/update?token=2"))
                assertArrayEquals(file.copyOfRange(1_500_000, 2_500_001), get("/update?token=3", 1_500_000, 2_500_000))
                assertEquals(once, served.get())
                assertEquals("hi", String(get("/small", null, null).copyOf(2)))
                limit = 1000
                assertArrayEquals(file, get("/other"))
                assertNotNull(c)
            }
        }
    }
}
