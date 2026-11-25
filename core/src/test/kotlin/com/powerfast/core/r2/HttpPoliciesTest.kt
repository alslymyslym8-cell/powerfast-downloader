package com.powerfast.core.r2

import com.powerfast.core.r2.http.ErrorCode
import com.powerfast.core.r2.http.FirstRequest
import com.powerfast.core.r2.http.HtmlRules
import com.powerfast.core.r2.http.HttpDates
import com.powerfast.core.r2.http.LiveSourceChange
import com.powerfast.core.r2.http.RedirectRules
import com.powerfast.core.r2.http.RequestHeaders
import com.powerfast.core.r2.http.ServerTime
import com.powerfast.core.r2.http.SignedLinks
import com.powerfast.core.r2.http.UpdateCheck
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

class HttpPoliciesTest {
    private val lm = "Wed, 21 Oct 2015 07:28:00 GMT"
    private val lmMs = 1445412480000L

    @Test
    fun httpDates() {
        assertEquals(lmMs, HttpDates.parseMillis(lm))
        assertEquals(lm, HttpDates.format(lmMs))
        assertNull(HttpDates.parseMillis("yesterday"))
    }

    @Test
    fun requestHeaderPolicy() {
        val h = RequestHeaders.build(RequestHeaders.Options(referer = "https://a/b", noCache = true, ifModifiedSinceMillis = lmMs, ifNoneMatch = "\"x\""), ranged = false)
        assertEquals(RequestHeaders.CHROME_ANDROID_UA, h["User-Agent"]); assertEquals("https://a/b", h["Referer"])
        assertEquals("identity", h["Accept-Encoding"]); assertEquals("no-cache", h["Cache-Control"]); assertEquals("no-cache", h["Pragma"])
        assertEquals(lm, h["If-Modified-Since"]); assertEquals("\"x\"", h["If-None-Match"])
        // ranged: no conditional headers, never compressed even if the user asks
        val r = RequestHeaders.build(RequestHeaders.Options(decoding = RequestHeaders.Decoding.COMPRESSED, ifModifiedSinceMillis = lmMs), ranged = true,
            userHeaders = mapOf("accept-encoding" to "gzip", "user-agent" to "Mine/1"))
        assertEquals("identity", r["Accept-Encoding"]); assertNull(r["If-Modified-Since"]); assertEquals("Mine/1", r["user-agent"]); assertNull(r["User-Agent"])
        assertEquals("gzip, deflate", RequestHeaders.build(RequestHeaders.Options(decoding = RequestHeaders.Decoding.COMPRESSED), false)["Accept-Encoding"])
        assertEquals("gzip, deflate, br", RequestHeaders.build(RequestHeaders.Options(decoding = RequestHeaders.Decoding.COMPRESSED, brotliAvailable = true), false)["Accept-Encoding"])
    }

    @Test
    fun contentDecoding() {
        assertEquals("identity", RequestHeaders.decoder(null, false)); assertEquals("gzip", RequestHeaders.decoder(" GZIP ", false))
        assertNull(RequestHeaders.decoder("br", false)); assertEquals("br", RequestHeaders.decoder("br", true)); assertNull(RequestHeaders.decoder("zstd", true))
        val text = "hello hello hello".toByteArray()
        val gz = ByteArrayOutputStream().also { o -> java.util.zip.GZIPOutputStream(o).use { it.write(text) } }.toByteArray()
        assertTrue(RequestHeaders.decode(ByteArrayInputStream(gz), "gzip").readBytes().contentEquals(text))
        val zlib = ByteArrayOutputStream().also { o -> java.util.zip.DeflaterOutputStream(o).use { it.write(text) } }.toByteArray()
        assertTrue(RequestHeaders.decode(ByteArrayInputStream(zlib), "deflate").readBytes().contentEquals(text))
        val rawDef = ByteArrayOutputStream().also { o -> java.util.zip.DeflaterOutputStream(o, java.util.zip.Deflater(6, true)).use { it.write(text) } }.toByteArray()
        assertTrue(RequestHeaders.decode(ByteArrayInputStream(rawDef), "deflate").readBytes().contentEquals(text))
    }

    @Test
    fun updateCheck() {
        val k = UpdateCheck.Known("\"v1\"", lmMs, 100)
        assertEquals(UpdateCheck.Result.NOT_MODIFIED, UpdateCheck.evaluate(k, 304, null, null, null))
        assertEquals(UpdateCheck.Result.GONE, UpdateCheck.evaluate(k, 404, null, null, null))
        assertEquals(UpdateCheck.Result.UNKNOWN, UpdateCheck.evaluate(k, 500, null, null, null))
        assertEquals(UpdateCheck.Result.NOT_MODIFIED, UpdateCheck.evaluate(k, 200, "\"v1\"", null, 100))
        assertEquals(UpdateCheck.Result.CHANGED, UpdateCheck.evaluate(k, 200, "\"v2\"", null, 100))
        assertEquals(UpdateCheck.Result.CHANGED, UpdateCheck.evaluate(k, 200, "W/\"v1\"", lm, 101))
        assertEquals(UpdateCheck.Result.CHANGED, UpdateCheck.evaluate(k, 200, null, "Thu, 22 Oct 2015 07:28:00 GMT", 100))
        assertEquals(UpdateCheck.Result.NOT_MODIFIED, UpdateCheck.evaluate(k, 200, null, lm, 100))
        assertEquals(UpdateCheck.Result.UNKNOWN, UpdateCheck.evaluate(k, 200, null, null, 100))
    }

    @Test
    fun firstRequestAndDryRun() {
        assertEquals(FirstRequest.Method.HEAD, FirstRequest.method(true)); assertEquals(FirstRequest.Method.RANGE_GET, FirstRequest.method(false))
        assertTrue(FirstRequest.needsGetFallback(405)); assertFalse(FirstRequest.needsGetFallback(200)); assertFalse(FirstRequest.needsGetFallback(404))
        val ok = FirstRequest.dryRun(206, 10, true, "a.zip")
        assertTrue(ok.exists); assertTrue(ok.resumable); assertEquals(10L, ok.size)
        val nf = FirstRequest.dryRun(404, -1, true, null)
        assertFalse(nf.exists); assertFalse(nf.resumable); assertNull(nf.size); assertEquals("not found", nf.message)
        assertEquals("needs sign-in", FirstRequest.dryRun(401, null, false, null).message)
    }

    @Test
    fun redirectNamingAndStorage() {
        val all = RedirectRules.NameOptions()
        assertEquals("cd.zip" to RedirectRules.NameSource.CONTENT_DISPOSITION, RedirectRules.pickName(all, "cd.zip", "https://a/get?id=1", "https://cdn/x/final%20name.zip?sig=1"))
        assertEquals("final name.zip" to RedirectRules.NameSource.FINAL_URL, RedirectRules.pickName(all, null, "https://a/get", "https://cdn/x/final%20name.zip?sig=1"))
        assertEquals("get" to RedirectRules.NameSource.ORIGINAL_URL, RedirectRules.pickName(RedirectRules.NameOptions(false, false), "cd.zip", "https://a/get", "https://cdn/f.zip"))
        assertNull(RedirectRules.pickName(all, null, "https://a/", null).first)
        assertEquals("a+b.txt", RedirectRules.nameFromUrl("https://h/a+b.txt"))
        val hops = listOf(RedirectRules.Hop(301, "https://b/f"), RedirectRules.Hop(302, "https://cdn/f?sig=1"))
        assertEquals("https://b/f", RedirectRules.urlToStore("https://a/f", hops, storeTemporary = false))
        assertEquals("https://cdn/f?sig=1", RedirectRules.urlToStore("https://a/f", hops, storeTemporary = true))
        // a permanent hop after a temporary one is not stored: the chain went through a temporary URL
        assertEquals("https://a/f", RedirectRules.urlToStore("https://a/f", listOf(RedirectRules.Hop(307, "https://t/f"), RedirectRules.Hop(308, "https://u/f")), false))
        assertTrue(RedirectRules.retryFromOriginal(403, "https://cdn/f", "https://a/f", 0))
        assertFalse(RedirectRules.retryFromOriginal(403, "https://a/f", "https://a/f", 0))
        assertFalse(RedirectRules.retryFromOriginal(403, "https://cdn/f", "https://a/f", 2))
        assertFalse(RedirectRules.retryFromOriginal(500, "https://cdn/f", "https://a/f", 0))
    }

    @Test
    fun serverTime() {
        assertEquals(lmMs, ServerTime.mtime(lm, lmMs + 5))
        assertNull(ServerTime.mtime(lm, lmMs + 5, enabled = false))
        assertNull(ServerTime.mtime(lm, lmMs - 2 * 86_400_000L))
        assertNull(ServerTime.mtime("Thu, 01 Jan 1970 00:00:00 GMT", lmMs))
        assertNull(ServerTime.mtime(null, lmMs))
    }

    @Test
    fun htmlRules() {
        assertTrue(HtmlRules.isHtml("text/html; charset=utf-8")); assertFalse(HtmlRules.isHtml("application/zip", "<html>".toByteArray()))
        assertTrue(HtmlRules.isHtml("application/octet-stream", "\n <!DOCTYPE HTML><html>".toByteArray())); assertFalse(HtmlRules.isHtml(null, "PK".toByteArray()))
        assertTrue(HtmlRules.looksLikeFileUrl("https://a/b/file.zip?x=1")); assertFalse(HtmlRules.looksLikeFileUrl("https://a/b/page.html")); assertFalse(HtmlRules.looksLikeFileUrl("https://a/b/"))
        assertEquals(HtmlRules.Choice.BLOCK, HtmlRules.decide(true, true, HtmlRules.Choice.DOWNLOAD_HTML, expectedFile = true))
        assertEquals(HtmlRules.Choice.ASK, HtmlRules.decide(true, true, HtmlRules.Choice.DOWNLOAD_HTML, expectedFile = false))
        assertEquals(HtmlRules.Choice.OPEN_IN_BROWSER, HtmlRules.decide(true, true, HtmlRules.Choice.OPEN_IN_BROWSER, expectedFile = false))
        assertEquals(HtmlRules.Choice.GET_FILES, HtmlRules.decide(true, false, HtmlRules.Choice.GET_FILES, expectedFile = true))
        assertEquals(HtmlRules.Choice.DOWNLOAD_HTML, HtmlRules.decide(false, true, HtmlRules.Choice.ASK, expectedFile = true))
    }

    @Test
    fun errorCodes() {
        assertEquals(ErrorCode.values().size, ErrorCode.values().map { it.code }.toSet().size)
        assertEquals(ErrorCode.NO_SPACE, ErrorCode.of(9)); assertEquals(ErrorCode.UNKNOWN, ErrorCode.of(9999))
        assertEquals(ErrorCode.OK, ErrorCode.fromFailure(null)); assertEquals(ErrorCode.NOT_FOUND, ErrorCode.fromFailure("HTTP", 404))
        assertEquals(ErrorCode.SERVER_BUSY, ErrorCode.fromFailure("HTTP", 503)); assertEquals(ErrorCode.CHECKSUM, ErrorCode.fromFailure("CHECKSUM_MISMATCH"))
        assertEquals(ErrorCode.PROXY_FAILED_CLOSED, ErrorCode.fromFailure("PROXY_FAILED_CLOSED"))
    }

    @Test
    fun liveSourceChange() {
        val cur = LiveSourceChange.Current("https://a.example.com/f.zip?t=1", 100, "\"e\"", 50)
        fun c(url: String = "https://b.example.com/f.zip?t=2", code: Int = 206, len: Long? = 100, v: String? = null, r: Boolean = true) = LiveSourceChange.Candidate(url, code, len, v, r)
        assertEquals(LiveSourceChange.Verdict.ACCEPT_RESUME, LiveSourceChange.verify(cur, c()))
        assertEquals(LiveSourceChange.Verdict.REJECT_DIFFERENT_FILE, LiveSourceChange.verify(cur, c(len = 101)))
        assertEquals(LiveSourceChange.Verdict.REJECT_DIFFERENT_FILE, LiveSourceChange.verify(cur, c(url = "https://a.example.com/f.zip?t=3", v = "\"other\"")))
        assertEquals(LiveSourceChange.Verdict.ACCEPT_RESUME, LiveSourceChange.verify(cur, c(v = "\"other-host-etag\"")))
        assertEquals(LiveSourceChange.Verdict.REJECT_UNREACHABLE, LiveSourceChange.verify(cur, c(code = 403)))
        assertEquals(LiveSourceChange.Verdict.ACCEPT_RESTART_NEEDED, LiveSourceChange.verify(cur, c(code = 200, r = false)))
        assertTrue(LiveSourceChange.matchesWaitingTask("https://a.example.com/f.zip?t=1", null, "https://a.example.com/f.zip?t=9"))
        assertTrue(LiveSourceChange.matchesWaitingTask("https://s1.example.com/x/f.zip?t=1", null, "https://s2.example.com/y/f.zip?t=9"))
        assertFalse(LiveSourceChange.matchesWaitingTask("https://s1.example.com/x/f.zip", null, "https://other.org/f.zip"))
        assertEquals(LiveSourceChange.Apply.RECONNECT_AFTER_CHECKPOINT, LiveSourceChange.applyMode(true, true))
        assertEquals(LiveSourceChange.Apply.NEXT_REQUEST, LiveSourceChange.applyMode(true, false))
    }

    @Test
    fun signedLinks() {
        val aws = SignedLinks.inspect("https://b.s3.amazonaws.com/k?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Date=20240101T000000Z&X-Amz-Expires=3600&X-Amz-Signature=abc")!!
        assertEquals("aws-sigv4", aws.provider); assertEquals(1704067200000L + 3_600_000, aws.expiresAtMillis)
        val az = SignedLinks.inspect("https://x.blob.core.windows.net/c/b?sv=2020&se=2024-01-01T01%3A00%3A00Z&sig=abc")!!
        assertEquals("azure-sas", az.provider); assertEquals(1704070800000L, az.expiresAtMillis)
        val cf = SignedLinks.inspect("https://d.cloudfront.net/f?Expires=1704070800&Signature=x&Key-Pair-Id=K")!!
        assertEquals(1704070800000L, cf.expiresAtMillis)
        assertEquals(1704070800000L, SignedLinks.inspect("https://v.example/f?hdnts=st=1~exp=1704070800~hmac=ff")!!.expiresAtMillis)
        assertNull(SignedLinks.inspect("https://a/f.zip?x=1")); assertNull(SignedLinks.inspect("https://a/f.zip"))
        val now = 1704067200000L
        assertEquals(SignedLinks.Advice.OK, SignedLinks.advise(aws, now, 60_000))
        assertEquals(SignedLinks.Advice.REFRESH_BEFORE_START, SignedLinks.advise(aws, now, 2 * 3_600_000L))
        assertEquals(SignedLinks.Advice.FINISH_SOON, SignedLinks.advise(aws, now + 3_500_000, null))
        assertEquals(SignedLinks.Advice.EXPIRED, SignedLinks.advise(aws, now + 3_600_000, null))
        assertEquals(SignedLinks.Advice.OK, SignedLinks.advise(null, now, null))
    }
}
