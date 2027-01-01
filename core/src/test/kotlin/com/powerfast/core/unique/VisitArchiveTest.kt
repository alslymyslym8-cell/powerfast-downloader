package com.powerfast.core.unique

import java.io.File
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class VisitArchiveTest {
    private fun mht(body: String) = ("MIME-Version: 1.0\r\nContent-Type: multipart/related; type=\"text/html\"; boundary=\"B\"\r\n\r\n--B\r\nContent-Type: text/html; charset=utf-8\r\n" +
        "Content-Transfer-Encoding: 8bit\r\nContent-Location: https://a.example/\r\n\r\n<html><body>$body</body></html>\r\n--B--\r\n").toByteArray()
    private val long = "a long enough text about nothing in particular "

    @Test
    fun `pages are found by their words in both languages`(@TempDir d: File) {
        val a = VisitArchive(d) { 1 shl 20 }
        val p = mht("$long the Café by the river")
        val v = a.add("https://a.example/1", "One", p, 1_000)!!
        a.add("https://a.example/2", "Two", mht("$long مكتبة الأفلام القديمة"), 2_000)
        assertEquals(listOf("One"), a.search("cafe RIVER").map { it.visit.title })
        assertTrue(a.search("river")[0].around.contains("Café by the river"))
        assertEquals(listOf("Two"), a.search("الافلام مكتبه").map { it.visit.title })
        assertEquals(0, a.search("river مكتبة").size)
        assertEquals(2, a.search("example").size)
        assertArrayEquals(p, a.page(v.id))
    }

    @Test
    fun `private pages are not kept`(@TempDir d: File) {
        val a = VisitArchive(d) { 1 shl 20 }
        assertNull(a.add("https://a.example/login", "", mht("$long <input type=password>"), 1))
        assertNull(a.add("https://mail.bank.example/x", "", mht(long), 1, listOf("www.bank.example")))
        assertNull(a.add("file:///x", "", mht(long), 1))
        assertNotNull(a.add("https://notbank.example/x", "", mht(long), 1, listOf("bank.example")))
    }

    @Test
    fun `old pages make room and kept pages stay`(@TempDir d: File) {
        val noise = { n: Int -> mht(long + java.util.Base64.getEncoder().encodeToString(kotlin.random.Random(n).nextBytes(20_000))) }
        val a = VisitArchive(d) { 120_000 }
        val first = a.add("https://a.example/0", "0", noise(0), 0)!!
        a.keep(first.id, true)
        for (i in 1..5) a.add("https://a.example/$i", "$i", noise(i), i.toLong())
        assertTrue(a.bytes() <= 120_000)
        assertEquals(listOf("5", "4", "0").take(a.list().size.coerceAtMost(3)).first(), a.list().first().title)
        assertTrue(a.list().any { it.title == "0" && it.keep })
        // The same page on the same day replaces its copy.
        a.add("https://a.example/5", "5 again", noise(6), 10)
        assertEquals(1, a.list().count { it.url.endsWith("/5") })
    }

    @Test
    fun `a saved page is answered from its own parts`() {
        val m = ("MIME-Version: 1.0\r\nContent-Type: multipart/related; type=\"text/html\"; boundary=\"B\"\r\n\r\n--B\r\nContent-Type: text/html\r\nContent-Transfer-Encoding: 8bit\r\nContent-Location: https://a.example/p\r\n\r\n" +
            "<link rel=stylesheet href=\"cid:css-1@mhtml.blink\"><img src=\"https://a.example/i.png\">\r\n--B\r\nContent-Type: text/css\r\nContent-Transfer-Encoding: 8bit\r\nContent-Location: cid:css-1@mhtml.blink\r\n\r\nb{}\r\n--B\r\n" +
            "Content-Type: image/png\r\nContent-Transfer-Encoding: base64\r\nContent-Location: https://a.example/i.png\r\n\r\nAQID\r\n--B--\r\n").toByteArray()
        val s = SavedParts(m)
        assertEquals("https://a.example/p", s.start)
        val css = Regex("href=\"([^\"]+)").find(String(s.get(s.start)!!.data))!!.groupValues[1]
        assertTrue(css.startsWith("https://"))
        assertEquals("text/css", s.get(css)!!.mime)
        assertArrayEquals(byteArrayOf(1, 2, 3), s.get("https://a.example/i.png#x")!!.data)
        assertNull(s.get("https://elsewhere.example/"))
    }
}
