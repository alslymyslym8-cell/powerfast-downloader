package com.powerfast.accounts

import org.junit.Assert.*
import org.junit.Test
import javax.crypto.spec.SecretKeySpec

class AccountsTest {
    private val key = KeyProvider { SecretKeySpec(ByteArray(32) { it.toByte() }, "AES") }
    private val otherKey = KeyProvider { SecretKeySpec(ByteArray(32) { 9 }, "AES") }
    private var now = 1_000_000L
    private fun store(k: KeyProvider = key) = AccountStore(SecretVault(k)) { now }

    @Test fun vaultSealsAndBindsToTheAccount() {
        val v = SecretVault(key)
        val a = v.seal("hunter2", "acc1"); val b = v.seal("hunter2", "acc1")
        assertNotEquals("a fresh nonce every time", a, b); assertFalse(a.contains("hunter2"))
        assertEquals("hunter2", v.open(a, "acc1"))
        for (bad in listOf({ v.open(a, "acc2") }, { SecretVault(otherKey).open(a, "acc1") }, { v.open(a.dropLast(2) + "AA", "acc1") }, { v.open("v9.x", "acc1") }, { v.open("v1.!!!", "acc1") }, { v.open("v1.AAAA", "acc1") })) {
            try { bad(); fail() } catch (_: SecretVault.VaultException) { }
        }
        assertEquals("", v.open(v.seal("", "x"), "x")); assertEquals("كلمة سر", v.open(v.seal("كلمة سر", "x"), "x"))
    }

    @Test fun storeMatchesMostSpecificHostAndOnlyOverHttps() {
        val s = store()
        val wide = s.add(CredentialKind.PASSWORD, "example.com", "pw-wide", "u1")
        val narrow = s.add(CredentialKind.PASSWORD, "files.example.com", "pw-narrow", "u2")
        val token = s.add(CredentialKind.BEARER, "*.api.test", "tok")
        assertEquals(listOf(narrow.id, wide.id), s.candidates("https://files.example.com/a").map { it.id })
        assertEquals(listOf(wide.id), s.candidates("https://www.example.com/a").map { it.id })
        assertTrue(s.candidates("https://notexample.com/").isEmpty()); assertTrue(s.candidates("https://example.com.evil.test/").isEmpty())
        assertTrue("never over plain http by default", s.candidates("http://files.example.com/a").isEmpty())
        assertEquals(listOf(token.id), s.candidates("https://v1.api.test/x").map { it.id }); assertTrue(s.candidates("https://api.test/x").isEmpty())
        assertEquals("pw-narrow", s.secret(narrow.id))
        val plain = s.add(CredentialKind.PASSWORD, "nas.lan", "p", "u", allowPlainHttp = true)
        assertEquals(listOf(plain.id), s.candidates("http://nas.lan/x").map { it.id })
        assertEquals(listOf(wide.id), s.candidates("https://www.example.com/a", setOf(CredentialKind.PASSWORD)).map { it.id })
        for (bad in listOf({ s.add(CredentialKind.PASSWORD, "exa mple.com", "x") }, { s.add(CredentialKind.PASSWORD, "", "x") }, { s.add(CredentialKind.PASSWORD, "a.com", "") }, { s.add(CredentialKind.API_KEY, "a.com", "k", headerName = "X: y") })) {
            try { bad(); fail() } catch (_: IllegalArgumentException) { }
        }
    }

    @Test fun linkPasswordsAreKeyedByTheAddress() {
        val s = store()
        val a = s.add(CredentialKind.LINK_PASSWORD, "https://host.test/folder/abc?x=1#f", "folderpw")
        assertEquals(listOf(a.id), s.candidates("https://host.test/folder/abc?other=2").map { it.id }); assertTrue(s.candidates("https://host.test/folder/abd").isEmpty())
    }

    @Test fun temporaryDisableByResponse() {
        val s = store()
        val a = s.add(CredentialKind.PASSWORD, "h.test", "p", "u")
        s.onResponse(a.id, 429, retryAfterSeconds = 3600)
        assertTrue(s.candidates("https://h.test/").isEmpty()); assertEquals(DisableReason.RATE_LIMITED, s.get(a.id)!!.disableReason)
        now += 16 * 60_000; assertTrue("Retry-After longer than the default wins", s.candidates("https://h.test/").isEmpty())
        now += 3600_000; assertEquals(1, s.candidates("https://h.test/").size)
        s.onResponse(a.id, 200); assertNull(s.get(a.id)!!.disableReason); assertEquals(now, s.get(a.id)!!.lastUsedMillis)
        s.onResponse(a.id, 503); now += 4 * 60_000; assertTrue(s.candidates("https://h.test/").isEmpty()); now += 2 * 60_000; assertEquals(1, s.candidates("https://h.test/").size)
        s.onResponse(a.id, 401)
        now += 365L * 86_400_000; assertTrue("wrong credentials stay off until the user fixes them", s.candidates("https://h.test/").isEmpty())
        s.update(s.get(a.id)!!, newSecret = "new"); assertEquals(1, s.candidates("https://h.test/").size); assertEquals("new", s.secret(a.id))
        s.onResponse(a.id, 402); assertEquals(DisableReason.QUOTA_EXHAUSTED, s.get(a.id)!!.disableReason); s.reenable(a.id); assertEquals(1, s.candidates("https://h.test/").size)
        s.update(s.get(a.id)!!.copy(enabled = false)); assertTrue(s.candidates("https://h.test/").isEmpty())
    }

    @Test fun savedFormHoldsCipherTextOnly() {
        val s = store()
        val a = s.add(CredentialKind.PASSWORD, "h.test", "TopSecretPw", "alice", "My site"); s.add(CredentialKind.API_KEY, "api.test", "KEY-12345", headerName = "X-Token")
        val json = s.toJson()
        assertFalse(json.contains("TopSecretPw")); assertFalse(json.contains("KEY-12345")); assertTrue(json.contains("alice")); assertFalse(s.toString().contains("alice"))
        val again = store(); assertEquals(0, again.load(json)); assertEquals("TopSecretPw", again.secret(a.id)); assertEquals(s.all(), again.all())
        val wrongKey = store(otherKey); assertEquals(2, wrongKey.load(json)); assertTrue(wrongKey.all().isEmpty())
        // a secret moved under another account id does not open
        val swapped = json.replace(a.id, "ffffffffffffffff")
        val t = store(); assertEquals(1, t.load(swapped)); assertEquals(1, t.all().size)
        assertEquals(0, store().load("garbage"))
        s.remove(a.id); assertNull(s.secret(a.id)); assertEquals(1, s.all().size)
    }

    // ---- HTTP auth ----
    @Test fun parsesChallenges() {
        val c = HttpAuth.parseChallenges(listOf("""Digest realm="http-auth@example.org", qop="auth, auth-int", algorithm=SHA-256, nonce="abc", opaque="o\"q", Basic realm="simple", charset="UTF-8"""", "Negotiate", "NTLM TlRMTVNTUAAB=", "Bearer realm=\"api\", error=\"invalid_token\""))
        assertEquals(listOf("digest", "basic", "negotiate", "ntlm", "bearer"), c.map { it.scheme })
        assertEquals("http-auth@example.org", c[0].realm); assertEquals("auth, auth-int", c[0].params["qop"]); assertEquals("SHA-256", c[0].params["algorithm"]); assertEquals("o\"q", c[0].params["opaque"])
        assertEquals("simple", c[1].realm); assertEquals("UTF-8", c[1].params["charset"]); assertEquals("invalid_token", c[4].params["error"])
        assertTrue(HttpAuth.parseChallenges(listOf("", ",,,", "=")).size <= 1)
    }

    @Test fun choosesTheStrongestSchemeOffered() {
        val all = HttpAuth.parseChallenges(listOf("Basic realm=\"r\"", "Digest realm=\"r\", nonce=\"n\", qop=\"auth\"", "Digest realm=\"r\", nonce=\"n\", qop=\"auth\", algorithm=SHA-256", "NTLM", "Digest realm=\"r\", nonce=\"n\", algorithm=SHA-512-256"))
        assertEquals("SHA-256", HttpAuth.choose(all, CredentialKind.PASSWORD, https = true)!!.params["algorithm"])
        assertEquals("digest", HttpAuth.choose(all.take(2), CredentialKind.PASSWORD, https = false)!!.scheme)
        assertNull("Basic is not sent over plain http", HttpAuth.choose(all.take(1), CredentialKind.PASSWORD, https = false))
        assertEquals("basic", HttpAuth.choose(all.take(1), CredentialKind.PASSWORD, https = false, allowPlainHttp = true)!!.scheme)
        assertNull(HttpAuth.choose(HttpAuth.parseChallenges(listOf("NTLM", "Negotiate")), CredentialKind.PASSWORD, https = true))
        assertNull(HttpAuth.choose(HttpAuth.parseChallenges(listOf("Digest realm=\"r\", nonce=\"n\", qop=\"auth-int\"")), CredentialKind.PASSWORD, https = true))
        assertNull(HttpAuth.choose(all, CredentialKind.BEARER, https = true))
        assertEquals("bearer", HttpAuth.choose(HttpAuth.parseChallenges(listOf("Bearer realm=\"x\"", "Basic realm=\"x\"")), CredentialKind.BEARER, https = true)!!.scheme)
    }

    @Test fun digestMatchesRfc7616Vectors() {
        val nonce = "7ypf/xlj9XXwfDPEoM4URrv/xwf94BcCAzFZH4GiTo0v"; val cnonce = "f2/wE4q74E6zIJEtWaHKaf5wv/H5QzzpXusqGemxURZJ"; val opaque = "FQhe/qaU925kfnzjCev0ciny7QMkPqMAFRtzCUYo5tdS"
        fun challenge(alg: String) = HttpAuth.parseChallenges(listOf("Digest realm=\"http-auth@example.org\", qop=\"auth, auth-int\", algorithm=$alg, nonce=\"$nonce\", opaque=\"$opaque\"")).single()
        val md5 = HttpAuth.digest(challenge("MD5"), "Mufasa", "Circle of Life", "GET", "/dir/index.html", cnonce)
        assertTrue(md5, md5.contains("response=\"8ca523f5e9506fed4657c9700eebdbec\""))
        val sha = HttpAuth.digest(challenge("SHA-256"), "Mufasa", "Circle of Life", "GET", "/dir/index.html", cnonce)
        assertTrue(sha, sha.contains("response=\"753927fa0e85d155564e2e272a28d1802ca10daf4496794697cf8db5856cb6c1\""))
        assertTrue(sha.contains("qop=auth, nc=00000001, cnonce=\"$cnonce\"")); assertTrue(sha.contains("opaque=\"$opaque\"")); assertTrue(sha.contains("algorithm=SHA-256"))
        // RFC 2617 legacy vector (qop=auth, MD5)
        val old = HttpAuth.parseChallenges(listOf("Digest realm=\"testrealm@host.com\", qop=\"auth,auth-int\", nonce=\"dcd98b7102dd2f0e8b11d0f600bfb0c093\", opaque=\"5ccc069c403ebaf9f0171e9517f40e41\"")).single()
        assertTrue(HttpAuth.digest(old, "Mufasa", "Circle Of Life", "GET", "/dir/index.html", "0a4f113b").contains("response=\"6629fae49393a05397450978507c4ef1\""))
        val noQop = HttpAuth.digest(Challenge("digest", mapOf("realm" to "r", "nonce" to "n")), "u", "p", "GET", "/", "c")
        assertFalse(noQop.contains("qop=")); assertFalse(noQop.contains("algorithm="))
    }

    @Test fun authorizationRespectsHostAndScheme() {
        val a = Account("1", CredentialKind.PASSWORD, "dl.test", "u")
        assertEquals("Basic dTpw", HttpAuth.authorization(a, "p", "https://dl.test/f", "GET", listOf("Basic realm=\"x\"")))
        assertEquals(HttpAuth.basic("u", "pw"), HttpAuth.authorization(a, "pw", "https://cdn.dl.test/f", "GET", listOf("Basic realm=\"x\"")))
        assertNull(HttpAuth.authorization(a, "pw", "https://evil.test/f", "GET", listOf("Basic realm=\"x\""))); assertNull(HttpAuth.authorization(a, "pw", "http://dl.test/f", "GET", listOf("Basic realm=\"x\"")))
        assertTrue(HttpAuth.authorization(a, "pw", "http://dl.test/a?b=1", "GET", listOf("Digest realm=\"x\", nonce=\"n\", qop=\"auth\""), cnonce = "c")!!.contains("uri=\"/a?b=1\""))
        val t = Account("2", CredentialKind.BEARER, "api.test"); val k = Account("3", CredentialKind.API_KEY, "api.test", headerName = "X-Token")
        assertEquals(mapOf("Authorization" to "Bearer tok"), HttpAuth.preemptiveHeaders(t, "tok", "https://api.test/x")); assertEquals(mapOf("X-Token" to "key"), HttpAuth.preemptiveHeaders(k, "key", "https://v2.api.test/x"))
        assertTrue(HttpAuth.preemptiveHeaders(t, "tok", "http://api.test/x").isEmpty()); assertTrue(HttpAuth.preemptiveHeaders(t, "tok", "https://other.test/x").isEmpty())
        assertTrue("header injection refused", HttpAuth.preemptiveHeaders(t, "tok\r\nX-Evil: 1", "https://api.test/x").isEmpty())
    }

    // ---- cookies ----
    @Test fun netscapeCookieFile() {
        val text = "# Netscape HTTP Cookie File\n\n.site.test\tTRUE\t/\tTRUE\t2000000000\tsid\tabc\n#HttpOnly_site.test\tFALSE\t/members\tFALSE\t0\tpref\tx=y\nsite.test\tFALSE\t/\tFALSE\t100\told\tgone\nother.test\tFALSE\t/\tFALSE\t0\to\t1\nbroken line\nbad.test\tFALSE\t/\tFALSE\t0\tna;me\tv\n"
        val jar = CookieJar.parse(text)
        assertEquals(4, jar.cookies.size); assertTrue(jar.cookies[1].httpOnly)
        assertEquals("pref=x=y; sid=abc", jar.headerFor("https://site.test/members/area", nowSeconds = 1_000))
        assertEquals("sid=abc", jar.headerFor("https://www.site.test/", nowSeconds = 1_000)); assertEquals("sid=abc", jar.headerFor("https://site.test/membersonly", nowSeconds = 1_000))
        assertEquals("pref=x=y", jar.headerFor("http://site.test/members", nowSeconds = 1_000)); assertNull(jar.headerFor("https://evil-site.test/", nowSeconds = 1_000)); assertNull(jar.headerFor("https://site.test.evil.com/", nowSeconds = 1_000))
        assertEquals(1, jar.expired(1_000)); assertFalse(jar.toString().contains("abc")); assertFalse(jar.cookies[0].toString().contains("abc"))
    }

    @Test fun jsonExportAndRawHeader() {
        val json = CookieJar.parse("""[{"domain":".j.test","name":"a","value":"1","path":"/","secure":true,"expirationDate":2000000000.5,"httpOnly":true},{"domain":"j.test","name":"b","value":"2","hostOnly":true},{"name":"nodomain","value":"x"},{"domain":"j.test","name":"bad name","value":"x"}]""")
        assertEquals(2, json.cookies.size); assertEquals("a=1; b=2", json.headerFor("https://j.test/", 1)); assertEquals("a=1", json.headerFor("https://sub.j.test/", 1)); assertNull(json.headerFor("http://sub.j.test/", 1))
        val raw = CookieJar.parse("Cookie: a=1; b=two words; c", "Shop.test")
        assertEquals("a=1; b=two words", raw.headerFor("https://www.shop.test/x")); assertNull("pasted cookies are treated as secure", raw.headerFor("http://shop.test/x"))
        assertTrue(CookieJar.parse("a=1; b=2").cookies.isEmpty()); assertTrue(CookieJar.parse("[{").cookies.isEmpty())
        val acc = Account("1", CredentialKind.COOKIES, "site.test")
        assertEquals(mapOf("Cookie" to "sid=abc"), HttpAuth.preemptiveHeaders(acc, ".site.test\tTRUE\t/\tTRUE\t0\tsid\tabc", "https://site.test/"))
    }
}
