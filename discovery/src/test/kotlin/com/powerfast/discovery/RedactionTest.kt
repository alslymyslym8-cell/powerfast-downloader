package com.powerfast.discovery

import com.powerfast.discovery.util.Redactor
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Directive §1 rule 17: credentials, cookies, tokens and private data never appear in reports or logs. */
class RedactionTest {
    @Test fun sensitiveHeaders() {
        for (n in listOf("Cookie", "Set-Cookie", "Authorization", "Proxy-Authorization", "X-Api-Key", "X-Auth-Token", "X-Amz-Security-Token",
            "X-CSRF-Token", "X-Session-Id", "X-Refresh-Token", "Sec-WebSocket-Key", "x-goog-api-key", "Private-Token")) {
            assertTrue(Redactor.isSensitiveHeader(n), n)
        }
        for (n in listOf("Content-Type", "Content-Length", "ETag", "Accept-Ranges", "Keep-Alive", "Content-Disposition", "Server", "Via")) {
            assertFalse(Redactor.isSensitiveHeader(n), n)
        }
    }

    @Test fun headerValues() {
        assertEquals("REDACTED (3 cookie(s))", Redactor.header("Cookie", "a=1; b=2; session=XYZ"))
        assertEquals("REDACTED", Redactor.header("Set-Cookie", "sid=abc; HttpOnly"))
        assertEquals("Bearer REDACTED", Redactor.header("Authorization", "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.c2lnbmF0dXJl"))
        assertEquals("Basic REDACTED", Redactor.header("authorization", "Basic dXNlcjpwYXNz"))
        assertEquals("REDACTED", Redactor.header("Authorization", "opaquevaluewithoutscheme0123456789abcdef"))
        assertEquals("REDACTED", Redactor.header("X-Api-Key", "k-123"))
        val loc = Redactor.header("Location", "https://cdn.example/f.mp4?X-Amz-Signature=deadbeef&X-Amz-Expires=60")
        assertTrue(loc.contains("X-Amz-Signature=REDACTED")); assertTrue(loc.contains("X-Amz-Expires=60"))
        assertEquals("video/mp4", Redactor.header("Content-Type", "video/mp4"))
        assertEquals("bytes", Redactor.header("Accept-Ranges", "bytes"))
        val all = Redactor.headers(mapOf("Cookie" to listOf("a=1"), "ETag" to listOf("\"abc\"")))
        assertEquals(listOf("REDACTED (1 cookie(s))"), all["Cookie"]); assertEquals(listOf("\"abc\""), all["ETag"])
    }

    @Test fun urls() {
        assertEquals("https://REDACTED@host.example/p?q=1", Redactor.url("https://user:pass@host.example/p?q=1"))
        assertEquals("https://h/p?token=REDACTED&page=2", Redactor.url("https://h/p?token=abc&page=2"))
        assertEquals("https://h/cb#access_token=REDACTED&state=xyz", Redactor.url("https://h/cb#access_token=ya29.secret&state=xyz"))
        assertEquals("https://h/p?Signature=REDACTED&Key-Pair-Id=REDACTED&Expires=1", Redactor.url("https://h/p?Signature=s&Key-Pair-Id=k&Expires=1"))
        assertEquals("https://h/p?sig=REDACTED&se=2026", Redactor.url("https://h/p?sig=s&se=2026"))
        assertEquals("https://h/a/b.mp4", Redactor.url("https://h/a/b.mp4"))
        assertEquals("https://h/p#section-2", Redactor.url("https://h/p#section-2"))
        assertEquals("magnet:?xt=urn:btih:abc&dn=x", Redactor.url("magnet:?xt=urn:btih:abc&dn=x"))
        assertTrue(Redactor.url("https://h/p?x_session_id=1").contains("REDACTED"))
        assertTrue(Redactor.url("https://h/p?api%5Fkey=1").contains("REDACTED"), "encoded parameter names are decoded before the check")
    }

    @Test fun freeText() {
        val jwt = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U"
        assertFalse(Redactor.freeText("token in body: $jwt").contains(jwt))
        assertFalse(Redactor.freeText("password=hunter2&x=1").contains("hunter2"))
        assertFalse(Redactor.freeText("\"api_key\": \"sk-live-0123\"").contains("sk-live-0123"))
        assertFalse(Redactor.freeText("Authorization: Bearer abcdefghijklmnop").contains("abcdefghijklmnop"))
        val opaque = "AKIAIOSFODNN7EXAMPLEwJalrXUtnFEMIK7MDENGbPxRfiCYEXAMPLEKEY"
        assertFalse(Redactor.freeText("x $opaque y").contains(opaque))
        val path = "/storage/emulated/0/Download/my-holiday-video-2026-final-version.mp4"
        assertEquals(path, Redactor.freeText(path), "paths of short segments are not secrets")
        assertEquals("ftypisom", Redactor.freeText("ftypisom"))
        assertTrue(Redactor.freeText("see https://h/p?token=abc").contains("token=REDACTED"))
    }

    @Test fun secretHeuristic() {
        assertTrue(Redactor.looksLikeSecret("0123456789abcdef0123456789abcdef01234567"))
        assertTrue(Redactor.looksLikeSecret("Zm9vYmFyMTIzNDU2Nzg5MGFiY2RlZmdoaWprbG1ub3A"))
        assertFalse(Redactor.looksLikeSecret("this-is-a-long-file-name-with-many-words-in-it"))
        assertFalse(Redactor.looksLikeSecret("videos/2026/11/holiday/clip"))
    }

    @Test fun pipelineNeverLeaksSecrets() {
        val secret = "S3CR3T-0123456789-abcdefghijklmnopqrstuvwxyz"
        val e = ResourceEvidence(
            url = "https://user:pw-$secret@example.org/f.zip?token=$secret&X-Amz-Signature=$secret",
            redirectChain = listOf("https://cdn.example.org/f.zip?sig=$secret&se=2030-01-01"),
            httpStatus = 200,
            headers = ResourceEvidence.headers(
                "Set-Cookie" to "sid=$secret", "Authorization" to "Bearer $secret", "X-Amz-Security-Token" to secret,
                "Location" to "https://x/?access_token=$secret", "Content-Type" to "application/zip",
            ),
            headBytes = Fixtures.utf8("{\"session_token\": \"$secret\", \"password\": \"$secret\"}"),
        )
        val r = DiscoveryEngine(Fixtures.registries).discover(e)
        val json = r.report.toJson()
        assertFalse(json.contains(secret), json)
        assertFalse(json.contains("pw-"), "user-info must be removed")
        assertFalse(r.identification.url!!.redactedUrl.contains(secret))
        assertTrue(json.contains("REDACTED"))
    }
}
