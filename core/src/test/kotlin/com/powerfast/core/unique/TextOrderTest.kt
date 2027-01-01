package com.powerfast.core.unique

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TextOrderTest {
    private val w = "kmtb4827"
    private fun links(vararg l: String) = TextOrder.Links(l.toList())

    @Test
    fun `a message without the secret word in front is not an order`() {
        for (t in listOf("https://a.com/f.zip", "hello $w https://a.com/f.zip", "${w}x https://a.com/f.zip", "", w.dropLast(1) + " status")) assertNull(TextOrder.read(t, w), t)
        assertNull(TextOrder.read("abc status", "abc"), "a short word is never accepted")
        assertNull(TextOrder.read(" status", ""))
    }

    @Test
    fun `links are found, with and without https`() {
        assertEquals(links("https://a.com/f.zip"), TextOrder.read("$w https://a.com/f.zip.", w))
        assertEquals(links("https://a.com/f.zip"), TextOrder.read("KMTB4827\na.com/f.zip", w))
        assertEquals(links("https://a.com/x_(1).zip", "http://b.org/y?z=1&q=2"), TextOrder.read("$w https://a.com/x_(1).zip, http://b.org/y?z=1&q=2", w))
        assertEquals(links("https://a.com/f.zip"), TextOrder.read("$w (https://a.com/f.zip)", w))
        assertEquals(links("magnet:?xt=urn:btih:abc&dn=x"), TextOrder.read("$w magnet:?xt=urn:btih:abc&dn=x", w))
        assertEquals(TextOrder.MAX_LINKS, (TextOrder.read(w + (1..9).joinToString("") { " https://a.com/$it" }, w) as TextOrder.Links).links.size)
        assertEquals(links("https://a.com/f.zip"), TextOrder.read(TextOrder.write(w, "https://a.com/f.zip"), w))
    }

    @Test
    fun `commands work in English and Arabic`() {
        for (t in listOf("status", "Status?", "حالة", "الحاله")) assertEquals(TextOrder.Status, TextOrder.read("$w $t", w), t)
        for (t in listOf("pause", "STOP", "أوقف", "إيقاف")) assertEquals(TextOrder.Pause, TextOrder.read("$w $t", w), t)
        for (t in listOf("resume", "أكمل", "استمر")) assertEquals(TextOrder.Resume, TextOrder.read("$w $t", w), t)
        assertEquals(TextOrder.Nothing, TextOrder.read("$w hello there", w))
        assertEquals(TextOrder.Nothing, TextOrder.read(w, w))
    }

    @Test
    fun `Arabic digits, direction marks and hamza do not matter`() {
        assertEquals(TextOrder.Status, TextOrder.read("\u200Fkmtb٤٨٢٧\u200E حالة", w))
        assertEquals(TextOrder.Status, TextOrder.read("الأسرة حالة", "الاسره"))
    }

    @Test
    fun `numbers match in every common form`() {
        for (n in listOf("00967771234567", "0771234567", "771 234 567", "+967-771-234-567", "٧٧١٢٣٤٥٦٧")) assertTrue(TextOrder.sameNumber("+967771234567", n), n)
        for (n in listOf("+967771234568", "4567", "Bank", "PowerFast", "", "1234567890771234567")) assertFalse(TextOrder.sameNumber("+967771234567", n), n)
        assertTrue(TextOrder.validNumber("+967 771 234 567"))
        assertFalse(TextOrder.validNumber("12345"))
    }

    @Test
    fun `new words are valid and differ`() {
        val all = List(200) { TextOrder.newWord() }
        assertTrue(all.all { TextOrder.validWord(it) && it.length == 8 })
        assertTrue(all.toSet().size > 195)
        assertFalse(TextOrder.validWord("ab c12"))
        assertFalse(TextOrder.validWord("abcd"))
    }

    @Test
    fun `the daily share runs out and comes back the next day`() {
        val c = DailyCount(2)
        val a = c.take("", 7)!!
        val b = c.take(a, 7)!!
        assertNull(c.take(b, 7))
        assertEquals("8:1", c.take(b, 8))
        assertEquals("7:1", c.take("broken", 7))
    }
}
