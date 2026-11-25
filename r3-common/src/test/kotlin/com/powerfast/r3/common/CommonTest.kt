package com.powerfast.r3.common

import org.junit.Assert.*
import org.junit.Test

class CommonTest {
    @Test fun jsonRoundTrip() {
        val src = """{"a":1,"b":[true,null,"x\n\u00e9"],"c":{"d":-2.5e3},"e":""}"""
        val v = Json.parseObject(src)
        assertEquals(1L, v["a"])
        assertEquals(listOf(true, null, "x\né"), v["b"])
        assertEquals(-2500.0, v.obj("c")!!["d"])
        assertEquals("""{"a":1,"b":[true,null,"x\né"],"c":{"d":-2500},"e":""}""", Json.stringify(v))
    }

    @Test fun jsonRejectsBadInput() {
        for (bad in listOf("", "{", "[1,]", "{\"a\"}", "tru", "\"abc", "1 2", "{\"a\":1,}", "\"\\x\"")) {
            try { Json.parse(bad); fail("accepted: $bad") } catch (_: Json.ParseException) { }
        }
    }

    @Test fun jsonDepthIsBounded() {
        val deep = "[".repeat(5000) + "]".repeat(5000)
        try { Json.parse(deep); fail() } catch (_: Json.ParseException) { }
    }

    @Test fun jsonEscapesControlCharacters() {
        assertEquals("\"a\\u0001\\\"\\\\\"", Json.stringify("a\u0001\"\\"))
        assertEquals("[1,2.5,null]", Json.stringify(listOf(1, 2.5, Double.NaN)))
    }

    @Test fun glob() {
        assertTrue(Glob.matches("*.ZIP", "file.zip"))
        assertTrue(Glob.matches("a?c*", "abcdef"))
        assertFalse(Glob.matches("*.zip", "file.zip.exe"))
        assertTrue(Glob.matches("a.b", "a.b"))
        assertFalse(Glob.matches("a.b", "axb"))
    }

    @Test fun safeRegexNeverThrows() {
        assertNull(SafeRegex.compile("(unclosed"))
        assertNull(SafeRegex.compile("x".repeat(600)))
        assertTrue(SafeRegex.contains(SafeRegex.compile("s\\d+e\\d+")!!, "Show.S01E02.mkv"))
    }

    @Test fun urls() {
        assertEquals("example.com", Urls.host("HTTPS://Example.COM/a"))
        assertTrue(Urls.hostMatches("example.com", "cdn.example.com"))
        assertFalse(Urls.hostMatches("*.example.com", "example.com"))
        assertFalse(Urls.hostMatches("example.com", "badexample.com"))
        assertEquals("my file.zip", Urls.fileName("https://h/a/my%20file.zip?x=1"))
        assertNull(Urls.fileName("https://h/a/"))
        assertEquals("gz", Urls.extension("https://h/a.tar.gz?x"))
        assertEquals("", Urls.extension(".hidden"))
        assertEquals(listOf("a" to "1 2", "b" to ""), Urls.query("http://h/?a=1+2&b"))
        assertEquals("https://h/p?<redacted>", Urls.redact("https://user:pw@h/p?token=abc#f"))
        assertEquals("https://h/p", Urls.redact("https://h/p"))
        assertEquals("a%20b%2F", Urls.percentEncode("a b/"))
        assertEquals("100%", Urls.percentDecode("100%"))
        assertEquals("é", Urls.percentDecode("%C3%A9"))
    }

    @Test fun sizes() {
        assertEquals(10L shl 20, Sizes.parse("10M"))
        assertEquals(1536L, Sizes.parse("1.5 KiB"))
        assertEquals(42L, Sizes.parse("42"))
        assertNull(Sizes.parse("abc"))
        assertEquals("1.5 KiB", Sizes.format(1536))
    }

    @Test fun secrets() {
        assertTrue(Secrets.equal("abc", "abc"))
        assertFalse(Secrets.equal("abc", "abd"))
        val t = Secrets.randomToken()
        assertTrue(t.length >= 32)
        assertNotEquals(t, Secrets.randomToken())
        assertArrayEquals(byteArrayOf(0, -1, 16), Hex.decode(Hex.encode(byteArrayOf(0, -1, 16))))
    }

    @Test fun jdkClientFollowsRedirectsAndDropsCredentialsAcrossHosts() {
        val seen = ArrayList<String?>()
        val s = com.sun.net.httpserver.HttpServer.create(java.net.InetSocketAddress("127.0.0.1", 0), 0)
        s.createContext("/a") { ex ->
            seen += ex.requestHeaders.getFirst("Authorization")
            ex.responseHeaders.add("Location", "http://localhost:${s.address.port}/b")
            ex.sendResponseHeaders(302, -1); ex.close()
        }
        s.createContext("/b") { ex ->
            seen += ex.requestHeaders.getFirst("Authorization")
            val b = "ok".toByteArray(); ex.sendResponseHeaders(200, b.size.toLong()); ex.responseBody.write(b); ex.close()
        }
        s.start()
        try {
            JdkHttpClient().execute(HttpRequest("http://127.0.0.1:${s.address.port}/a", headers = mapOf("Authorization" to "Bearer x"))).use { r ->
                assertEquals(200, r.code)
                assertEquals("ok", r.text())
                assertTrue(r.finalUrl.endsWith("/b"))
            }
            assertEquals(listOf<String?>("Bearer x", null), seen)
        } finally { s.stop(0) }
    }

    @Test fun responseBodyIsBounded() {
        val r = HttpResponse(200, emptyMap(), ByteArray(100).inputStream(), "http://h/")
        try { r.bytes(10); fail() } catch (_: java.io.IOException) { }
    }

    @Test fun redirectingClientRules() {
        val seen = ArrayList<HttpRequest>()
        val routes = mapOf("https://a.test/start" to (302 to "https://b.test/next"), "https://b.test/next" to (307 to "/final"), "https://b.test/final" to (200 to ""),
            "https://a.test/down" to (301 to "http://a.test/plain"), "https://a.test/loop" to (302 to "https://a.test/loop"), "https://a.test/js" to (302 to "javascript:alert(1)"), "https://a.test/post" to (303 to "https://a.test/done"), "https://a.test/done" to (200 to ""))
        val inner = HttpClient { req -> seen += req; val (code, loc) = routes.getValue(req.url); HttpResponse(code, if (loc.isEmpty()) emptyMap() else mapOf("location" to listOf(loc)), "body".toByteArray().inputStream(), req.url) }
        val c = RedirectingClient(inner, maxRedirects = 5)
        c.execute(HttpRequest("https://a.test/start", headers = mapOf("Authorization" to "Bearer x", "Cookie" to "s=1", "User-Agent" to "UA"))).use { r -> assertEquals(200, r.code); assertEquals("https://b.test/final", r.finalUrl); assertEquals("body", r.text()) }
        assertEquals(listOf<String?>("Bearer x", null, null), seen.map { it.headers["Authorization"] }); assertEquals(listOf<String?>("UA", "UA", "UA"), seen.map { it.headers["User-Agent"] }); assertNull(seen[2].headers["Cookie"])
        for (bad in listOf("https://a.test/down", "https://a.test/loop", "https://a.test/js")) { try { c.execute(HttpRequest(bad)); fail(bad) } catch (_: java.io.IOException) { } }
        seen.clear()
        c.execute(HttpRequest("https://a.test/post", "POST", mapOf("Content-Type" to "application/json"), "{}".toByteArray())).close()
        assertEquals("GET", seen[1].method); assertNull(seen[1].body); assertNull(seen[1].headers["Content-Type"])
    }
}
