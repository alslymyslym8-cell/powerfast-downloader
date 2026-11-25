package com.powerfast.core.r2

import com.powerfast.core.r2.auth.CookieFile
import com.powerfast.core.r2.auth.CredentialSources
import com.powerfast.core.r2.auth.DeviceGrantPoller
import com.powerfast.core.r2.auth.Netrc
import com.powerfast.core.r2.auth.OAuthNative
import com.powerfast.core.r2.auth.RedirectUris
import com.powerfast.core.r2.net.BoundSocketFactory
import com.powerfast.core.r2.net.CellularChoice
import com.powerfast.core.r2.net.HttpAuth
import com.powerfast.core.r2.net.MultiNetwork
import com.powerfast.core.r2.net.NetInfo
import com.powerfast.core.r2.net.NetPolicy
import com.powerfast.core.r2.net.NetRules
import com.powerfast.core.r2.net.NetRules.Verdict
import com.powerfast.core.r2.net.NetType
import com.powerfast.core.r2.net.ProxyConfig
import com.powerfast.core.r2.net.ProxyMethod
import com.powerfast.core.r2.net.ProxyRules
import com.powerfast.core.r2.net.ProxyScope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.ServerSocket

class NetAuthTest {
    private val wifi = NetInfo("w", NetType.WIFI, metered = false, ssid = "\"Home\"", downstreamKbps = 80_000)
    private val cell = NetInfo("c", NetType.CELLULAR, metered = true, downstreamKbps = 20_000)

    @Test
    fun networkVerdicts() {
        val p = NetPolicy()
        assertEquals(Verdict.WAIT_NETWORK, NetRules.check(p, null)); assertEquals(Verdict.WAIT_NETWORK, NetRules.check(p, wifi.copy(validated = false)))
        assertEquals(Verdict.ALLOWED, NetRules.check(p, wifi))
        assertEquals(Verdict.ASK_CELLULAR, NetRules.check(p, cell)); assertEquals(Verdict.WAIT_WIFI, NetRules.check(p, cell, NetRules.Context(appInForeground = false)))
        assertEquals(Verdict.ALLOWED, NetRules.check(p, cell, NetRules.Context(cellularConfirmedOnce = true)))
        val always = p.copy(cellular = CellularChoice.ALWAYS)
        assertEquals(Verdict.ALLOWED, NetRules.check(always, cell, NetRules.Context(sizeBytes = 5)))
        assertEquals(Verdict.ASK_LARGE_FILE, NetRules.check(always, cell, NetRules.Context(sizeBytes = 500L shl 20)))
        assertEquals(Verdict.ALLOWED, NetRules.check(always, cell, NetRules.Context(sizeBytes = 500L shl 20, largeFileConfirmed = true)))
        assertEquals(Verdict.ALLOWED, NetRules.check(always.copy(largeFileAlertBytes = 0), cell, NetRules.Context(sizeBytes = 500L shl 20)))
        assertEquals(Verdict.WAIT_WIFI, NetRules.check(p.copy(cellular = CellularChoice.NEVER), cell))
        assertEquals(Verdict.WAIT_ROAMING, NetRules.check(always, cell.copy(roaming = true))); assertEquals(Verdict.ALLOWED, NetRules.check(always.copy(allowRoaming = true), cell.copy(roaming = true)))
        assertEquals(Verdict.WAIT_WIFI, NetRules.check(always.copy(wifiOnlyOnAutoRetry = true), cell, NetRules.Context(isAutoRetry = true)))
        assertEquals(Verdict.WAIT_FOREGROUND, NetRules.check(always.copy(noCellularInBackground = true), cell, NetRules.Context(appInForeground = false)))
        assertEquals(Verdict.WAIT_WIFI, NetRules.check(always.copy(allowedTypes = setOf(NetType.WIFI)), cell))
        assertEquals(Verdict.WAIT_WIFI, NetRules.check(always.copy(allowMetered = false), wifi.copy(metered = true)))
        assertEquals(Verdict.WAIT_NETWORK, NetRules.check(p.copy(userDefinedNetworkIds = setOf("x")), wifi)); assertEquals(Verdict.ALLOWED, NetRules.check(p.copy(userDefinedNetworkIds = setOf("w")), wifi))
    }

    @Test
    fun ssidWhitelistAndFirstRun() {
        val p = NetPolicy(ssidWhitelist = setOf("Home", "Office"))
        assertEquals(Verdict.ALLOWED, NetRules.check(p, wifi)); assertEquals(Verdict.WAIT_SSID, NetRules.check(p, wifi.copy(ssid = "Cafe"))); assertEquals(Verdict.WAIT_SSID, NetRules.check(p, wifi.copy(ssid = null)))
        val first = NetRules.firstRunPolicy(true)
        assertEquals(Verdict.WAIT_WIFI, NetRules.check(first, cell)); assertEquals(Verdict.ALLOWED, NetRules.check(first, wifi))
        assertEquals(CellularChoice.ASK, NetRules.firstRunPolicy(false).cellular)
        assertTrue(NetRules.wantWifiLock(true, 1, true)); assertFalse(NetRules.wantWifiLock(true, 0, true)); assertFalse(NetRules.wantWifiLock(true, 1, false)); assertFalse(NetRules.wantWifiLock(false, 1, true))
    }

    @Test
    fun chooseBoostAndSplit() {
        val always = NetPolicy(cellular = CellularChoice.ALWAYS, largeFileAlertBytes = 0)
        assertEquals("w", NetRules.choose(always, listOf(cell, wifi))!!.id); assertNull(NetRules.choose(NetPolicy(cellular = CellularChoice.NEVER), listOf(cell)))
        assertEquals(NetRules.BoostHint.READY, NetRules.boostHint(listOf(wifi, cell), 1L shl 30, false)); assertEquals(NetRules.BoostHint.ENABLE_MOBILE_DATA, NetRules.boostHint(listOf(wifi), null, false))
        assertEquals(NetRules.BoostHint.ENABLE_WIFI, NetRules.boostHint(listOf(cell), null, false)); assertEquals(NetRules.BoostHint.NOT_USEFUL, NetRules.boostHint(listOf(wifi, cell), 1000, false))
        assertTrue(NetRules.shouldPromptBoost(NetRules.BoostHint.READY, false, false, 100_000, 900)); assertFalse(NetRules.shouldPromptBoost(NetRules.BoostHint.READY, true, false, 100_000, 900))
        assertFalse(NetRules.shouldPromptBoost(NetRules.BoostHint.READY, false, true, 100_000, 900)); assertFalse(NetRules.shouldPromptBoost(NetRules.BoostHint.READY, false, false, 100_000, 60))
        val shares = MultiNetwork.split(always, listOf(wifi, cell), 10)
        assertEquals(listOf(MultiNetwork.Share("c", 3), MultiNetwork.Share("w", 7)), shares); assertEquals(10, shares.sumOf { it.connections })
        assertEquals(listOf(MultiNetwork.Share("c", 5), MultiNetwork.Share("w", 5)), MultiNetwork.split(always, listOf(wifi, cell), 10, measuredBytesPerSecond = mapOf("w" to 1000L, "c" to 1000L)))
        // mobile data not allowed → everything on Wi-Fi; a single connection uses the best network
        assertEquals(listOf(MultiNetwork.Share("w", 10)), MultiNetwork.split(NetPolicy(cellular = CellularChoice.NEVER), listOf(wifi, cell), 10))
        assertEquals(listOf(MultiNetwork.Share("w", 1)), MultiNetwork.split(always, listOf(wifi, cell), 1)); assertTrue(MultiNetwork.split(always, emptyList(), 4).isEmpty())
        assertEquals(listOf("c", "c", "c", "w", "w", "w", "w", "w", "w", "w", "c"), (0..10).map { MultiNetwork.networkFor(it, shares) }); assertNull(MultiNetwork.networkFor(0, emptyList()))
    }

    @Test
    fun boundSocketsUseTheLocalAddress() {
        val lo = InetAddress.getByName("127.0.0.1")
        ServerSocket(0, 1, lo).use { server ->
            val f = BoundSocketFactory(lo)
            f.createSocket().use { s ->
                assertTrue(s.isBound); assertEquals(lo, s.localAddress)
                s.connect(InetSocketAddress(lo, server.localPort), 2000)
            }
            f.createSocket("127.0.0.1", server.localPort).use { assertEquals(lo, it.localAddress) }
        }
        assertNull(BoundSocketFactory.addressOf("no-such-if0"))
    }

    @Test
    fun proxyBypass() {
        val list = listOf("localhost", "*.corp.example", ".lan", "10.0.0.0/8", "192.168.1.5", "<local>", "portonly.example:8080")
        assertTrue(ProxyRules.bypassed("LOCALHOST", 80, list)); assertTrue(ProxyRules.bypassed("a.corp.example", 80, list)); assertTrue(ProxyRules.bypassed("corp.example", 80, list))
        assertTrue(ProxyRules.bypassed("nas.lan", 80, list)); assertTrue(ProxyRules.bypassed("10.20.30.40", 80, list)); assertFalse(ProxyRules.bypassed("11.0.0.1", 80, list))
        assertTrue(ProxyRules.bypassed("192.168.1.5", 443, list)); assertFalse(ProxyRules.bypassed("192.168.1.6", 443, list)); assertTrue(ProxyRules.bypassed("printer", 80, list))
        assertTrue(ProxyRules.bypassed("portonly.example", 8080, list)); assertFalse(ProxyRules.bypassed("portonly.example", 80, list)); assertFalse(ProxyRules.bypassed("evilcorp.example", 80, list))
        assertFalse(ProxyRules.bypassed("example.org", 80, list)); assertTrue(ProxyRules.bypassed("example.org", 80, listOf("*")))
        assertFalse(ProxyRules.inCidr("10.0.0.1", "10.0.0.0/99")); assertTrue(ProxyRules.inCidr("1.2.3.4", "0.0.0.0/0"))
    }

    @Test
    fun proxyResolution() {
        val c = ProxyConfig(byScheme = mapOf("https" to "socks5://p1:1080", "all" to "http://p2:3128"), byScope = mapOf(ProxyScope.TRACKERS to "socks5://tr:9050", ProxyScope.UPDATES to "direct"), bypass = listOf("*.lan"))
        assertEquals(ProxyRules.Resolution.Via("socks5://p1:1080"), ProxyRules.resolve(c, "https://a.example/f", ProxyScope.DOWNLOADS))
        assertEquals(ProxyRules.Resolution.Via("http://p2:3128"), ProxyRules.resolve(c, "http://a.example/f", ProxyScope.DOWNLOADS))
        assertEquals(ProxyRules.Resolution.Via("socks5://tr:9050"), ProxyRules.resolve(c, "https://t.example/announce", ProxyScope.TRACKERS))
        assertEquals(ProxyRules.Resolution.Direct, ProxyRules.resolve(c, "https://u.example/v.json", ProxyScope.UPDATES)); assertEquals(ProxyRules.Resolution.Direct, ProxyRules.resolve(c, "https://nas.lan/f", ProxyScope.DOWNLOADS))
        assertTrue(ProxyRules.resolve(c, "not a url", ProxyScope.DOWNLOADS) is ProxyRules.Resolution.Refuse)
        val sys = ProxyConfig(useSystemProxy = true)
        assertEquals(ProxyRules.Resolution.Via("http://sys:8080"), ProxyRules.resolve(sys, "https://a/f", ProxyScope.DOWNLOADS, systemProxy = "http://sys:8080"))
        assertEquals(ProxyRules.Resolution.Direct, ProxyRules.resolve(sys, "https://a/f", ProxyScope.DOWNLOADS, systemProxy = null))
        assertTrue(ProxyRules.resolve(sys, "https://a/f", ProxyScope.DOWNLOADS, systemProxyUnreadable = true) is ProxyRules.Resolution.Refuse) // fail closed
        assertEquals("http://h:8080", ProxyRules.fromSystem(listOf(Proxy(Proxy.Type.HTTP, InetSocketAddress.createUnresolved("h", 8080)))))
        assertEquals("socks5://s:1080", ProxyRules.fromSystem(listOf(Proxy(Proxy.Type.SOCKS, InetSocketAddress.createUnresolved("s", 1080))))); assertNull(ProxyRules.fromSystem(listOf(Proxy.NO_PROXY)))
        assertEquals(ProxyMethod.CONNECT_TUNNEL, ProxyRules.method("https", false)); assertEquals(ProxyMethod.GET, ProxyRules.method("http", false)); assertEquals(ProxyMethod.CONNECT_TUNNEL, ProxyRules.method("http", true))
        assertTrue(ProxyRules.applyNow(ProxyConfig(), c)); assertFalse(ProxyRules.applyNow(ProxyConfig(), c.copy(applyMode = ProxyConfig.ApplyMode.ON_RESTART))); assertFalse(ProxyRules.applyNow(c, c))
        assertTrue(ProxyRules.mayResolveLocally(ProxyRules.Resolution.Direct)); assertFalse(ProxyRules.mayResolveLocally(ProxyRules.Resolution.Via("socks5://x:1")))
    }

    @Test
    fun challengesAndDigest() {
        val ch = HttpAuth.parseChallenges(listOf("Digest realm=\"http-auth@example.org\", qop=\"auth, auth-int\", algorithm=SHA-256, nonce=\"7ypf/xlj9XXwfDPEoM4URrv/xwf94BcCAzFZH4GiTo0v\", opaque=\"FQhe/qaU925kfnzjCev0ciny7QMkPqMAFRtzCUYo5tdS\", Basic realm=\"simple\"", "Negotiate", "NTLM TlRMTVNTUAAB=="))
        assertEquals(listOf("Digest", "Basic", "Negotiate", "NTLM"), ch.map { it.scheme }); assertEquals("simple", ch[1].params["realm"]); assertEquals("TlRMTVNTUAAB==", ch[3].params["token"])
        val (pick, digest) = HttpAuth.pick(ch, secureChannel = false)
        assertEquals(HttpAuth.Pick.DIGEST_SHA256, pick)
        // RFC 7616 §3.9.1 example (SHA-256)
        val header = HttpAuth.digest(digest!!, "Mufasa", "Circle of Life", "GET", "/dir/index.html", "f2/wE4q74E6zIJEtWaHKaf5wv/H5QzzpXusqGemxURZJ", 1)
        assertTrue(header.contains("response=\"753927fa0e85d155564e2e272a28d1802ca10daf4496794697cf8db5856cb6c1\""), header)
        // RFC 7616 MD5 example
        val md5 = HttpAuth.Challenge("Digest", mapOf("realm" to "http-auth@example.org", "qop" to "auth, auth-int", "algorithm" to "MD5", "nonce" to "7ypf/xlj9XXwfDPEoM4URrv/xwf94BcCAzFZH4GiTo0v", "opaque" to "FQhe/qaU925kfnzjCev0ciny7QMkPqMAFRtzCUYo5tdS"))
        assertTrue(HttpAuth.digest(md5, "Mufasa", "Circle of Life", "GET", "/dir/index.html", "f2/wE4q74E6zIJEtWaHKaf5wv/H5QzzpXusqGemxURZJ").contains("response=\"8ca523f5e9506fed4657c9700eebdbec\""))
        // RFC 2617 legacy (no qop)
        val legacy = HttpAuth.Challenge("Digest", mapOf("realm" to "testrealm@host.com", "nonce" to "dcd98b7102dd2f0e8b11d0f600bfb0c093"))
        assertTrue(HttpAuth.digest(legacy, "Mufasa", "Circle Of Life", "GET", "/dir/index.html", "x").contains("response=\"670fd8c2df070c60b045671b8b24ff02\""))
        val basicOnly = HttpAuth.parseChallenges(listOf("Basic realm=\"r\""))
        assertEquals(HttpAuth.Pick.UNSUPPORTED, HttpAuth.pick(basicOnly, secureChannel = false).first); assertEquals(HttpAuth.Pick.BASIC, HttpAuth.pick(basicOnly, secureChannel = true).first)
        assertEquals(HttpAuth.Pick.UNSUPPORTED, HttpAuth.pick(HttpAuth.parseChallenges(listOf("NTLM")), true).first); assertEquals(HttpAuth.Pick.NONE, HttpAuth.pick(emptyList(), true).first)
        assertEquals("Basic QWxhZGRpbjpvcGVuIHNlc2FtZQ==", HttpAuth.basic("Aladdin", "open sesame")); assertEquals("Basic dXNlcjo=", HttpAuth.basic("user", null))
        assertTrue(HttpAuth.preemptive(true, true)); assertFalse(HttpAuth.preemptive(true, false)); assertFalse(HttpAuth.preemptive(false, true))
        assertEquals(HttpAuth.Need.PROXY_CREDENTIALS, HttpAuth.detect(407, ch, false)); assertEquals(HttpAuth.Need.WRONG_CREDENTIALS, HttpAuth.detect(401, ch, true))
        assertEquals(HttpAuth.Need.ORIGIN_CREDENTIALS, HttpAuth.detect(401, ch, false)); assertEquals(HttpAuth.Need.SITE_LOGIN, HttpAuth.detect(401, emptyList(), false, htmlBody = true))
        assertEquals(HttpAuth.Need.SITE_LOGIN, HttpAuth.detect(403, emptyList(), false, htmlBody = true)); assertEquals(HttpAuth.Need.FORBIDDEN_NO_AUTH, HttpAuth.detect(403, emptyList(), false)); assertEquals(HttpAuth.Need.NONE, HttpAuth.detect(200, ch, false))
    }

    @Test
    fun cookieFiles() {
        val text = "# Netscape HTTP Cookie File\n\n.example.com\tTRUE\t/\tTRUE\t2000000000\tsid\tabc\n#HttpOnly_www.example.com\tFALSE\t/app\tFALSE\t0\ttok\tx=y\nbroken line\nold.example.com\tFALSE\t/\tFALSE\t100\tgone\t1\nhost.example.com\tFALSE\t/\tFALSE\tnotanumber\tn\tv\n"
        val p = CookieFile.parse(text)
        assertEquals(3, p.cookies.size); assertEquals(2, p.badLines); assertTrue(p.cookies[1].httpOnly)
        assertEquals("tok=x=y; sid=abc", CookieFile.header(p.cookies, "https://www.example.com/app/page", 1_700_000_000))
        assertEquals("sid=abc", CookieFile.header(p.cookies, "https://www.example.com/application", 1_700_000_000))
        assertNull(CookieFile.header(p.cookies, "http://www.example.com/other", 1_700_000_000)) // secure cookie not over http
        assertNull(CookieFile.header(p.cookies, "https://old.example.com/", 1_700_000_000)?.takeIf { it.contains("gone") })
        assertNull(CookieFile.header(p.cookies, "https://badexample.com/", 1_700_000_000))
        assertEquals(p.cookies, CookieFile.parse(CookieFile.write(p.cookies)).cookies)
        assertFalse(p.cookies[0].toString().contains("abc"))
        assertEquals(0, CookieFile.parse(CookieFile.write(listOf(p.cookies[0].copy(value = "a\tb")))).cookies.size)
    }

    @Test
    fun netrcAndCredentialSources() {
        val n = Netrc.parse("# comment\nmachine ftp.example.com login anonymous password me@example.com\nmachine api.example.com\n  login \"my user\"\n  password \"p\\\"w d\"\nmacdef init\ncd /pub\nmachine fake login x password y\n\ndefault login guest password none\n")
        assertEquals(3, n.size); assertEquals("my user", Netrc.find(n, "API.example.com")!!.login); assertEquals("p\"w d", Netrc.find(n, "api.example.com")!!.password)
        assertEquals("guest", Netrc.find(n, "other.example")!!.login); assertFalse(n[0].toString().contains("me@example.com"))
        assertNull(Netrc.find(Netrc.parse("machine a login b password c"), "z"))
        val (clean, cred) = CredentialSources.fromUri("https://us%40er:p%3Ass+w@host.example/f.zip")
        assertEquals("https://host.example/f.zip", clean); assertEquals("us@er", cred!!.user); assertEquals("p:ss+w", cred.password)
        assertNull(CredentialSources.fromUri("https://host.example/f").second); assertNull(CredentialSources.fromUri("https://user@host.example/f").second!!.password)
        val saved = listOf(CredentialSources.SavedLogin("*.example.com", "wild", "1"), CredentialSources.SavedLogin("dl.example.com", "exact", "2"), CredentialSources.SavedLogin("dl.example.com", "deep", "3", "/private/"))
        assertEquals("deep", CredentialSources.savedFor(saved, "dl.example.com", "/private/x")!!.user); assertEquals("exact", CredentialSources.savedFor(saved, "dl.example.com", "/pub")!!.user)
        assertEquals("wild", CredentialSources.savedFor(saved, "a.example.com", "/")!!.user); assertNull(CredentialSources.savedFor(saved, "example.org", "/"))
        fun src(url: String, dl: Pair<String, String?>? = null) = CredentialSources.resolve(url, dl, saved, n, "glob" to "g")?.source
        assertEquals(CredentialSources.Source.DOWNLOAD, src("https://u:p@dl.example.com/", "me" to null)); assertEquals(CredentialSources.Source.URI, src("https://u:p@dl.example.com/"))
        assertEquals(CredentialSources.Source.SAVED_LOGIN, src("https://dl.example.com/")); assertEquals(CredentialSources.Source.NETRC, CredentialSources.resolve("ftp://ftp.example.com/", netrc = n, global = "glob" to "g")!!.source)
        assertEquals(CredentialSources.Source.GLOBAL, CredentialSources.resolve("https://x.org/", global = "glob" to "g")!!.source); assertNull(CredentialSources.resolve("https://x.org/"))
        assertFalse(CredentialSources.resolve("https://u:secret@h/")!!.toString().contains("secret"))
        assertTrue(CredentialSources.keepOnRedirect("https://a.example/x", "https://A.example/y")); assertFalse(CredentialSources.keepOnRedirect("https://a.example/x", "https://b.example/y")); assertFalse(CredentialSources.keepOnRedirect("https://a.example/x", "http://a.example/y"))
    }

    @Test
    fun oauthPkceAndCallback() {
        // RFC 7636 appendix B
        val pkce = OAuthNative.pkceFor("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk")
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", pkce.challenge); assertEquals("S256", pkce.method)
        val fresh = OAuthNative.newPkce()
        assertEquals(43, fresh.verifier.length); assertFalse(fresh.toString().contains(fresh.verifier)); assertThrows<IllegalArgumentException> { OAuthNative.pkceFor("short") }
        val redirect = "com.powerfast.downloader:/oauth2redirect"
        val url = OAuthNative.authorizationUrl("https://auth.example/authorize", "client 1", redirect, listOf("files.read", "offline_access"), "st8", pkce, mapOf("prompt" to "consent", "state" to "evil"))
        assertTrue(url.startsWith("https://auth.example/authorize?response_type=code&client_id=client%201&redirect_uri=com.powerfast.downloader%3A%2Foauth2redirect&scope=files.read%20offline_access&state=st8&code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM&code_challenge_method=S256&prompt=consent"), url)
        assertFalse(url.contains("evil"))
        assertThrows<IllegalArgumentException> { OAuthNative.authorizationUrl("http://auth.example/a", "c", redirect, emptyList(), "s", pkce) }
        assertThrows<IllegalArgumentException> { OAuthNative.authorizationUrl("https://auth.example/a", "c", "myapp://cb", emptyList(), "s", pkce) }
        assertEquals(OAuthNative.Callback.Code("abc"), OAuthNative.parseCallback("$redirect?code=abc&state=st8", redirect, "st8"))
        assertEquals(OAuthNative.Callback.StateMismatch, OAuthNative.parseCallback("$redirect?code=abc&state=other", redirect, "st8")); assertEquals(OAuthNative.Callback.StateMismatch, OAuthNative.parseCallback("$redirect?code=abc", redirect, "st8"))
        assertEquals(OAuthNative.Callback.Error("access_denied", "no"), OAuthNative.parseCallback("$redirect?error=access_denied&error_description=no&state=st8", redirect, "st8"))
        assertEquals(OAuthNative.Callback.NotOurs, OAuthNative.parseCallback("other.app:/cb?code=abc&state=st8", redirect, "st8"))
        assertTrue(OAuthNative.tokenRequestBody("c", "abc", redirect, pkce).contains("code_verifier=dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"))
        assertFalse(OAuthNative.allowed(OAuthNative.UserAgentKind.EMBEDDED_WEBVIEW)); assertTrue(OAuthNative.allowed(OAuthNative.UserAgentKind.CUSTOM_TAB))
        assertEquals(RedirectUris.Kind.PRIVATE_SCHEME, RedirectUris.check(redirect)); assertEquals(RedirectUris.Kind.CLAIMED_HTTPS, RedirectUris.check("https://app.example/oauth2redirect"))
        assertEquals(RedirectUris.Kind.LOOPBACK, RedirectUris.check("http://127.0.0.1:5000/cb")); assertEquals(RedirectUris.Kind.REJECTED, RedirectUris.check("http://example.com/cb"))
        assertEquals(RedirectUris.Kind.REJECTED, RedirectUris.check("myapp://cb")); assertEquals(RedirectUris.Kind.REJECTED, RedirectUris.check("https://app.example/cb#frag")); assertEquals(RedirectUris.Kind.REJECTED, RedirectUris.check("javascript:alert(1)"))
        assertEquals("https://app.example/oauth2redirect", RedirectUris.preferred("com.PowerFast", "app.example")); assertEquals("com.powerfast:/oauth2redirect", RedirectUris.preferred("com.PowerFast", null))
    }

    @Test
    fun deviceGrantPolling() {
        val p = DeviceGrantPoller(intervalSeconds = null, expiresInSeconds = 60, startedAtMillis = 0)
        assertEquals(DeviceGrantPoller.Next.PollAt(5_000), p.first())
        assertEquals(DeviceGrantPoller.Next.PollAt(10_000), p.onResponse("authorization_pending", 5_000))
        assertEquals(DeviceGrantPoller.Next.PollAt(20_000), p.onResponse("slow_down", 10_000)); assertEquals(10, p.intervalSeconds)
        assertEquals(DeviceGrantPoller.Next.PollAt(40_000), p.onTimeout(20_000)); assertEquals(20, p.intervalSeconds)
        assertEquals(DeviceGrantPoller.Next.Done(DeviceGrantPoller.Outcome.EXPIRED), p.onResponse("authorization_pending", 40_000))
        val q = DeviceGrantPoller(2, 600, 0)
        assertEquals(DeviceGrantPoller.Next.Done(DeviceGrantPoller.Outcome.TOKEN), q.onResponse(null, 2_000)); assertEquals(DeviceGrantPoller.Next.Done(DeviceGrantPoller.Outcome.DENIED), q.onResponse("access_denied", 2_000))
        assertEquals(DeviceGrantPoller.Next.Done(DeviceGrantPoller.Outcome.EXPIRED), q.onResponse("expired_token", 2_000)); assertEquals(DeviceGrantPoller.Next.Done(DeviceGrantPoller.Outcome.ERROR, "invalid_client"), q.onResponse("invalid_client", 2_000))
        assertEquals("WDJB-MJHT", DeviceGrantPoller.displayCode("WDJBMJHT")); assertEquals("AB-CD", DeviceGrantPoller.displayCode("AB-CD"))
        assertTrue(DeviceGrantPoller.verificationUrlOk("https://example.com/device")); assertFalse(DeviceGrantPoller.verificationUrlOk("http://example.com/device"))
        assertEquals("client_id=c&scope=a%20b", DeviceGrantPoller.requestBody("c", listOf("a", "b")))
        assertTrue(DeviceGrantPoller.pollBody("c", "dev").startsWith("grant_type=urn%3Aietf%3Aparams%3Aoauth%3Agrant-type%3Adevice_code&device_code=dev"))
    }
}
