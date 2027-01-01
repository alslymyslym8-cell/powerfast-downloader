package com.powerfast.browser.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AddressInputTest {
    @Test
    fun googleDefaultAndLegacySearchChoices() {
        assertEquals(SearchEngine.GOOGLE, SearchEngine.fromPreferences(null, legacy = true))
        assertEquals(SearchEngine.GOOGLE, SearchEngine.fromPreferences("duckduckgo", legacy = true))
        assertEquals(SearchEngine.DUCKDUCKGO, SearchEngine.fromPreferences("duckduckgo", legacy = false))
        assertEquals(SearchEngine.CUSTOM, SearchEngine.fromPreferences("custom", legacy = true))
        assertEquals(SearchEngine.BING, SearchEngine.fromPreferences("bing", legacy = true))
    }

    @Test
    fun defaultSearchEncodesArabicForGoogle() {
        val result = AddressInput.parse("بحث عربي", SearchEngine.byId(null)) as AddressResult.Search
        assertEquals("https://www.google.com/search?q=%D8%A8%D8%AD%D8%AB+%D8%B9%D8%B1%D8%A8%D9%8A", result.url)
    }

    private fun parse(s: String) = AddressInput.parse(s, SearchEngine.DUCKDUCKGO)

    @Test
    fun fullUrlsLoadAsTyped() {
        assertEquals(AddressResult.Load("https://example.com/a?b=c"), parse("  https://example.com/a?b=c "))
        assertEquals(AddressResult.Load("http://example.com"), parse("http://example.com"))
        assertEquals(AddressResult.Load("about:blank"), parse("about:blank"))
    }

    @Test
    fun hostLikeInputGetsAScheme() {
        assertEquals(AddressResult.Load("https://example.com"), parse("example.com"))
        assertEquals(AddressResult.Load("https://www.example.co.uk/path/x.html"), parse("www.example.co.uk/path/x.html"))
        assertEquals(AddressResult.Load("https://example.com:8443/x"), parse("example.com:8443/x"))
        assertEquals(AddressResult.Load("http://localhost:8080"), parse("localhost:8080"))
        assertEquals(AddressResult.Load("http://192.168.1.10/admin"), parse("192.168.1.10/admin"))
        assertEquals(AddressResult.Load("https://xn--mgbh0fb.xn--kgbechtv"), parse("xn--mgbh0fb.xn--kgbechtv"))
        assertEquals(AddressResult.Load("https://مثال.إختبار"), parse("مثال.إختبار"))
    }

    @Test
    fun everythingElseIsASearch() {
        val r = parse("how to download a file")
        assertTrue(r is AddressResult.Search)
        assertEquals("https://duckduckgo.com/?q=how+to+download+a+file", (r as AddressResult.Search).url)
        assertTrue(parse("hello") is AddressResult.Search)
        assertTrue(parse("1.5") is AddressResult.Search)
        assertTrue(parse("user@example.com") is AddressResult.Search)
        assertTrue(parse("example.com is down") is AddressResult.Search)
        val ar = parse("تنزيل ملف") as AddressResult.Search
        assertEquals("https://duckduckgo.com/?q=%D8%AA%D9%86%D8%B2%D9%8A%D9%84+%D9%85%D9%84%D9%81", ar.url)
        assertEquals("https://www.google.com/search?q=a%26b", (AddressInput.parse("a&b", SearchEngine.GOOGLE) as AddressResult.Search).url)
    }

    @Test
    fun unsafeSchemesAreRefused() {
        for (s in listOf("javascript:alert(1)", "JavaScript:void(0)", "file:///sdcard/x", "content://media/1", "data:text/html,<b>x</b>", "intent://x#Intent;end", "blob:https://a.example/1")) {
            assertEquals(s, AddressResult.Rejected(AddressResult.Reason.UNSAFE_SCHEME), parse(s))
        }
        assertEquals(AddressResult.Rejected(AddressResult.Reason.EMPTY), parse("   "))
    }

    @Test
    fun externalSchemes() {
        assertEquals(AddressResult.External("magnet:?xt=urn:btih:abc"), parse("magnet:?xt=urn:btih:abc"))
        assertEquals(AddressResult.External("mailto:a@example.com"), parse("mailto:a@example.com"))
    }

    @Test
    fun customSearchTemplate() {
        assertTrue(AddressInput.validTemplate("https://search.example/?q=%s"))
        assertFalse(AddressInput.validTemplate("https://search.example/"))
        assertFalse(AddressInput.validTemplate("javascript:%s"))
        assertEquals("https://search.example/?q=x", (AddressInput.parse("x", SearchEngine.CUSTOM, "https://search.example/?q=%s") as AddressResult.Search).url)
        assertEquals(AddressResult.Rejected(AddressResult.Reason.BAD_SEARCH_TEMPLATE), AddressInput.parse("x", SearchEngine.CUSTOM, "nope"))
    }

    @Test
    fun hostAndSiteKey() {
        assertEquals("example.com", Urls.host("https://user@Example.com:8080/p?q#f"))
        assertEquals("example.com", Urls.siteKey("https://www.example.com/"))
        assertEquals(null, Urls.host("about:blank"))
    }
}
