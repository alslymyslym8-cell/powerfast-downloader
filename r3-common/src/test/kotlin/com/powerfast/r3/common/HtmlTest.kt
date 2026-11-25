package com.powerfast.r3.common

import org.junit.Assert.*
import org.junit.Test

class HtmlTest {
    @Test fun findsLinksOfAllKindsAndResolvesThem() {
        val html = """
            <html><head><title> My &amp; Page </title><base href="/base/">
            <link rel="stylesheet" href="s.css"><link rel=icon href=/fav.ico>
            <script src="//cdn.example.org/a.js"></script>
            <script>var x = '<a href="/not-a-link">';</script>
            <!-- <a href="/commented">x</a> -->
            </head><body>
            <a href="file.zip" download="nice.zip">Get <b>the</b> file</a>
            <A HREF='../up/page.html?a=1&amp;b=2#frag' title=T></A>
            <a href=unquoted.pdf>U</a>
            <a href="javascript:void(0)">js</a><a href="mailto:a@b.c">m</a><a href="#top">t</a>
            <img src="i.png" alt="pic" srcset="i2.png 2x, i3.png 3x">
            <video src="v.mp4" poster="p.jpg"><source src="v.webm"></video>
            <iframe src="https://other.test/frame"></iframe>
            <div style="background:url('bg.gif')"></div>
            <form action="/submit" method="POST"></form>
            <meta http-equiv="refresh" content="5; url=/next">
            </body></html>"""
        val links = Html.links(html, "https://site.test/dir/index.html")
        val byKind = links.groupBy({ it.kind }, { it.url })
        assertEquals(listOf("https://site.test/base/file.zip", "https://site.test/up/page.html?a=1&b=2", "https://site.test/base/unquoted.pdf"), byKind["a"])
        assertEquals(listOf("https://site.test/base/s.css"), byKind["css"])
        assertEquals(listOf("https://site.test/fav.ico"), byKind["link"])
        assertEquals(listOf("https://cdn.example.org/a.js"), byKind["script"])
        assertEquals(setOf("i.png", "i2.png", "i3.png", "p.jpg", "bg.gif").map { "https://site.test/base/$it" }.toSet(), byKind["img"]!!.toSet())
        assertEquals(listOf("https://site.test/base/v.mp4", "https://site.test/base/v.webm"), byKind["media"])
        assertEquals(listOf("https://other.test/frame"), byKind["frame"])
        assertEquals(listOf("https://site.test/next"), byKind["meta"])
        val a = links.first { it.kind == "a" }
        assertEquals("Get the file", a.text); assertEquals("nice.zip", a.download)
        assertEquals("post", links.first { it.kind == "form" }.rel)
        assertEquals("My & Page", Html.title(html))
        assertTrue(links.none { it.url.contains("not-a-link") || it.url.contains("commented") })
    }

    @Test fun resolveEdgeCases() {
        assertEquals("http://h/a/c", Html.resolve("http://h/a/b", "c"))
        assertEquals("http://h/c", Html.resolve("http://h/a/b", "../../../c"))
        assertEquals("http://h/a/", Html.resolve("http://h/a/b", "."))
        assertEquals("http://h/a%20b", Html.resolve("http://h/", "a b"))
        assertEquals("http://h/p%C3%A9?q=%20", Html.resolve("http://h/", "p%C3%A9?q=%20"))
        assertEquals("http://h/", Html.resolve("http://h", ""  + "/"))
        assertNull(Html.resolve("http://h/", "data:text/plain,x"))
        assertNull(Html.resolve("http://h/", "http://[bad"))
        assertEquals("ftp://f/x", Html.resolve("http://h/", "ftp://f/x"))
    }

    @Test fun sloppyMarkupDoesNotHangOrThrow() {
        for (bad in listOf("<", "<a", "<a href", "<a href=", "<a href=\"x", "<<<>>>", "<a href='x'<b>", "<!-- never closed", "<script>never closed", "<a =x>")) Html.links(bad, "http://h/")
        assertEquals(1, Html.links("<a href=\"x", "http://h/").size)
        assertEquals("a<b", Html.decodeEntities("a&lt;b")); assertEquals("é€", Html.decodeEntities("&#233;&#x20AC;")); assertEquals("&bogus;", Html.decodeEntities("&bogus;"))
    }

    @Test fun cssUrls() {
        assertEquals(listOf("http://h/css/a.png", "http://h/b.woff", "http://h/css/more.css"),
            Html.cssUrls("a{background:url(a.png)} @font-face{src:url(\"/b.woff\")} @import 'more.css';", "http://h/css/s.css"))
    }
}
