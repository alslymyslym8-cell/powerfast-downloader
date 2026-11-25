package com.powerfast.cloud

import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.Urls
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class Script(private val handler: (HttpRequest) -> HttpResponse) : HttpFetcher {
    val requests = ArrayList<HttpRequest>()
    override fun fetch(request: HttpRequest): HttpResponse { requests += request; return handler(request) }
}

fun json(body: String, status: Int = 200, headers: Map<String, List<String>> = emptyMap()) = HttpResponse(status, headers + ("Content-Type" to listOf("application/json")), body.toByteArray())

class CloudTest {
    private val config = CloudConfig(mapOf("oauth.google-drive.clientId" to "client-123.apps.example", "oauth.dropbox.clientId" to "dbx", "oauth.onedrive.clientId" to "\${ONEDRIVE_CLIENT_ID}"))

    private fun signedIn(provider: OAuthProvider, http: HttpFetcher, now: () -> Long = { 1000 }): OAuthClient {
        val store = MemoryTokenStore()
        store.save(provider.id, Tokens("ACCESS-TOKEN-1", "REFRESH-1", 5000, null))
        return OAuthClient(provider, CloudConfig(mapOf("oauth.${provider.id}.clientId" to "cid")), http, store, now)
    }

    // ---- OAuth ----

    @Test
    fun configurationSuppliesClientIdsAndRejectsSecrets() {
        assertEquals(listOf("google-drive", "dropbox"), config.configured().map { it.id })
        assertFalse(config.isConfigured(Providers.ONEDRIVE))
        assertThrows(IllegalArgumentException::class.java) { CloudConfig(mapOf("oauth.dropbox.clientSecret" to "x")) }
    }

    @Test
    fun pkceChallengeMatchesRfc7636Example() {
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", OAuthClient.challenge("dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"))
    }

    @Test
    fun authorizationCodeFlowWithPkceAndStateCheck() {
        val http = Script { r ->
            val form = Urls.parseQuery(String(r.body!!))
            assertEquals("authorization_code", form["grant_type"]); assertEquals("CODE1", form["code"]); assertEquals("client-123.apps.example", form["client_id"])
            assertFalse(form.containsKey("client_secret"))
            json("""{"access_token":"AT","refresh_token":"RT","expires_in":3600,"scope":"x"}""")
        }
        val store = MemoryTokenStore()
        val client = OAuthClient(Providers.GOOGLE_DRIVE, config, http, store, now = { 100 })
        val req = client.begin()
        val q = Urls.parseQuery(req.url.substringAfter('?'))
        assertTrue(req.url.startsWith("https://accounts.google.com/o/oauth2/v2/auth?"))
        assertEquals("S256", q["code_challenge_method"]); assertEquals(OAuthClient.challenge(req.codeVerifier), q["code_challenge"]); assertEquals("offline", q["access_type"])
        assertFalse(req.toString().contains(req.codeVerifier))
        assertEquals("oauth-state", assertThrows(SourceException::class.java) { client.complete(req, "com.powerfast.downloader:/oauth2redirect?code=CODE1&state=forged") }.code)
        assertEquals("oauth-denied", assertThrows(SourceException::class.java) { client.complete(req, "com.powerfast.downloader:/oauth2redirect?error=access_denied&state=${req.state}") }.code)
        assertEquals("oauth-redirect", assertThrows(SourceException::class.java) { client.complete(req, "https://evil.example.org/cb?code=CODE1&state=${req.state}") }.code)
        val t = client.complete(req, "com.powerfast.downloader:/oauth2redirect?code=CODE1&state=${req.state}")
        assertEquals(3700L, t.expiresAtEpochSeconds)
        assertEquals("AT", client.accessToken())
        assertFalse(t.toString().contains("AT") && t.toString().contains("RT"))
        assertEquals(Urls.parseQuery(String(http.requests.single().body!!))["code_verifier"], req.codeVerifier)
    }

    @Test
    fun expiredTokenIsRefreshedAndRevokedGrantAsksForSignIn() {
        var now = 1000L
        var answer = json("""{"access_token":"AT2","expires_in":100}""")
        val http = Script { answer }
        val client = signedIn(Providers.DROPBOX, http) { now }
        assertEquals("ACCESS-TOKEN-1", client.accessToken())
        assertTrue(http.requests.isEmpty())
        now = 4990
        assertEquals("AT2", client.accessToken())
        assertEquals("REFRESH-1", Urls.parseQuery(String(http.requests.single().body!!))["refresh_token"])
        now = 6000
        answer = json("""{"error":"invalid_grant"}""", 400)
        assertEquals("sign-in-required", assertThrows(SourceException::class.java) { client.accessToken() }.code)
        assertFalse(client.isSignedIn())
        val unconfigured = OAuthClient(Providers.ONEDRIVE, config, http, MemoryTokenStore())
        assertEquals("not-configured", assertThrows(SourceException::class.java) { unconfigured.begin() }.code)
    }

    // ---- Google Drive ----

    @Test
    fun driveListsFoldersAndBuildsDownloadTargets() {
        val http = Script { r ->
            when {
                r.url.contains("rootFolder1") && !r.url.contains("pageToken") -> json("""{"nextPageToken":"p2","files":[{"id":"folderAAAA","name":"Sub","mimeType":"application/vnd.google-apps.folder"},
                    {"id":"fileBBBBB","name":"a/b.zip","mimeType":"application/zip","size":"1048576","md5Checksum":"ABCDEF0123456789ABCDEF0123456789","modifiedTime":"2026-01-01T00:00:00Z"}]}""")
                r.url.contains("pageToken=p2") -> json("""{"files":[{"id":"docCCCCCC","name":"Report","mimeType":"application/vnd.google-apps.document"}]}""")
                else -> json("""{"files":[{"id":"fileDDDDD","name":"..","mimeType":"text/plain","size":"3"}]}""")
            }
        }
        val drive = GoogleDriveAdapter(http, signedIn(Providers.GOOGLE_DRIVE, http))
        val all = drive.walk("rootFolder1")
        assertEquals(listOf("Sub/_", "a_b.zip", "Report"), all.map { it.path })
        assertTrue(http.requests.all { it.headers["Authorization"] == "Bearer ACCESS-TOKEN-1" })
        assertFalse(http.requests[0].toString().contains("ACCESS-TOKEN-1"))
        val zip = all[1]
        val t = drive.download(zip)
        assertTrue(t.request.url.contains("/files/fileBBBBB?alt=media")); assertFalse(t.request.url.contains("acknowledgeAbuse"))
        assertEquals("abcdef0123456789abcdef0123456789", t.expectedHashes["md5"]); assertTrue(t.supportsRanges)
        assertTrue(drive.download(zip, null, acknowledgeAbuse = true).request.url.contains("acknowledgeAbuse=true"))
        val doc = all[2]
        assertTrue(doc.needsExport)
        val exp = drive.download(doc)
        assertEquals("Report.docx", exp.fileName); assertTrue(exp.request.url.contains("/files/docCCCCCC/export?mimeType=application%2Fvnd.openxmlformats"))
        assertEquals("Report.pdf", drive.download(doc, "application/pdf").fileName)
        assertEquals("export-format", assertThrows(SourceException::class.java) { drive.download(doc, "video/mp4") }.code)
        assertEquals("bad-id", assertThrows(SourceException::class.java) { drive.list("x' or '1'='1") }.code)
    }

    @Test
    fun driveQuotaAndAbuseErrorsAreReportedNotBypassed() {
        fun err(reason: String) = json("""{"error":{"code":403,"errors":[{"reason":"$reason"}]}}""", 403)
        for ((reason, code) in listOf("downloadQuotaExceeded" to "download-quota", "cannotDownloadAbusiveFile" to "abuse-flag", "userRateLimitExceeded" to "rate-limited", "cannotDownloadFile" to "not-downloadable", "other" to "forbidden")) {
            val http = Script { err(reason) }
            assertEquals(code, assertThrows(SourceException::class.java) { GoogleDriveAdapter(http, signedIn(Providers.GOOGLE_DRIVE, http)).metadata("fileBBBBB") }.code)
            assertEquals(1, http.requests.size)
        }
    }

    @Test
    fun driveCopyQuotaAndLinks() {
        val http = Script { r -> if (r.url.contains("/copy")) json("""{"id":"newFile001"}""") else json("""{"storageQuota":{"usage":"10","limit":"100"}}""") }
        val drive = GoogleDriveAdapter(http, signedIn(Providers.GOOGLE_DRIVE, http))
        assertEquals("newFile001", drive.copy("fileBBBBB", "folderAAAA", "copy.zip"))
        assertEquals("POST", http.requests[0].method)
        assertEquals(Quota(10, 100), drive.quota())
        assertEquals(CloudLink("google-drive", "1AbCdEfGhIjKlMnOp", false), CloudLinks.recognise("https://drive.google.com/file/d/1AbCdEfGhIjKlMnOp/view?usp=sharing"))
        assertEquals(CloudLink("google-drive", "1FolderIdXyz", true, "0-key"), CloudLinks.recognise("https://drive.google.com/drive/u/0/folders/1FolderIdXyz?resourcekey=0-key"))
        assertEquals("1DocIdAbcdef", CloudLinks.recognise("https://docs.google.com/document/d/1DocIdAbcdef/edit")!!.id)
        assertEquals("1OpenIdAbcd", CloudLinks.recognise("https://drive.google.com/open?id=1OpenIdAbcd")!!.id)
        assertNull(CloudLinks.recognise("https://drive.google.com.evil.example/file/d/1AbCdEfGhIjKlMnOp/view"))
        assertNull(CloudLinks.recognise("https://example.org/file/d/1AbCdEfGhIjKlMnOp"))
    }

    // ---- Dropbox, OneDrive ----

    @Test
    fun dropboxListDownloadAndErrors() {
        val http = Script { r ->
            when {
                r.url.endsWith("/files/list_folder") -> json("""{"entries":[{".tag":"folder","id":"id:f1","name":"Docs","path_display":"/Docs"},{".tag":"file","id":"id:a1","name":"ملف.pdf","size":10,"content_hash":"AA11","server_modified":"2026-01-01T00:00:00Z"}],"cursor":"c1","has_more":true}""")
                r.url.endsWith("/list_folder/continue") -> json("""{"entries":[],"has_more":false}""")
                r.url.endsWith("/get_space_usage") -> json("""{"used":5,"allocation":{".tag":"individual","allocated":50}}""")
                else -> json("""{"error_summary":"path/not_found/..","error":{}}""", 409)
            }
        }
        val dbx = DropboxAdapter(http, signedIn(Providers.DROPBOX, http))
        val page = dbx.list(null)
        assertEquals("c1", page.nextPageToken)
        assertTrue(dbx.list(null, "c1").items.isEmpty())
        val t = dbx.download(page.items[1])
        assertEquals("https://content.dropboxapi.com/2/files/download", t.request.url)
        assertEquals("{\"path\":\"id:a1\"}", t.request.headers["Dropbox-API-Arg"])
        assertEquals("{\"a\":\"\\u0645\"}", DropboxAdapter.headerSafe("{\"a\":\"م\"}"))
        assertEquals(Quota(5, 50), dbx.quota())
        assertEquals("not-found", assertThrows(SourceException::class.java) { dbx.metadata("/nope") }.code)
        assertTrue(CloudLinks.recognise("https://www.dropbox.com/scl/fo/abc/xyz?rlkey=1")!!.isFolder)
    }

    @Test
    fun oneDriveListPagingDownloadAndShareTokens() {
        val http = Script { r ->
            when {
                r.url.contains("/children") -> json("""{"value":[{"id":"01ABC!123","name":"v.mp4","size":99,"file":{"mimeType":"video/mp4","hashes":{"sha256Hash":"AABB","quickXorHash":"q="}}},{"id":"01DEF","name":"Dir","folder":{"childCount":1}},{"id":"01NB","name":"Notes","package":{"type":"oneNote"}}],"@odata.nextLink":"https://graph.microsoft.com/v1.0/next?x=1"}""")
                r.url.contains("/next") -> json("""{"value":[]}""")
                r.url.endsWith("/copy") -> HttpResponse(202, mapOf("Location" to listOf("https://graph.microsoft.com/monitor/1")))
                else -> json("{}", 429, mapOf("Retry-After" to listOf("7")))
            }
        }
        val od = OneDriveAdapter(http, signedIn(Providers.ONEDRIVE, http))
        val page = od.list(null)
        assertEquals("aabb", page.items[0].hashes["sha256"]); assertTrue(page.items[1].isFolder)
        assertTrue(od.list(null, page.nextPageToken).items.isEmpty())
        assertEquals("bad-page", assertThrows(SourceException::class.java) { od.list(null, "https://evil.example.org/next") }.code)
        assertEquals("https://graph.microsoft.com/v1.0/me/drive/items/01ABC!123/content", od.download(page.items[0]).request.url)
        assertEquals("not-downloadable", assertThrows(SourceException::class.java) { od.download(page.items[2]) }.code)
        assertNull(od.copy("01ABC!123", "01DEF"))
        val e = assertThrows(SourceException::class.java) { od.quota() }
        assertEquals("rate-limited", e.code); assertEquals(7L, e.retryAfterSeconds)
        assertEquals("u!aHR0cHM6Ly8xZHJ2Lm1zL3UvcyFBYmM", OneDriveAdapter.shareToken("https://1drv.ms/u/s!Abc"))
        assertTrue(CloudLinks.recognise("https://contoso.sharepoint.com/:f:/s/team/Eabc")!!.isFolder)
    }
}
