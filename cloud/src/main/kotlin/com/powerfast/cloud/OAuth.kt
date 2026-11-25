package com.powerfast.cloud

import com.powerfast.discovery.util.Json
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.SourceException
import com.powerfast.plugins.net.Urls
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/** One provider's OAuth endpoints. Public client: authorization code + PKCE (RFC 7636), no client secret. */
data class OAuthProvider(val id: String, val authorizationEndpoint: String, val tokenEndpoint: String, val scopes: List<String>, val extraAuthParams: Map<String, String> = emptyMap())

object Providers {
    val GOOGLE_DRIVE = OAuthProvider("google-drive", "https://accounts.google.com/o/oauth2/v2/auth", "https://oauth2.googleapis.com/token",
        listOf("https://www.googleapis.com/auth/drive.readonly", "https://www.googleapis.com/auth/drive.appdata"), mapOf("access_type" to "offline"))
    val DROPBOX = OAuthProvider("dropbox", "https://www.dropbox.com/oauth2/authorize", "https://api.dropboxapi.com/oauth2/token",
        listOf("files.metadata.read", "files.content.read", "account_info.read"), mapOf("token_access_type" to "offline"))
    val ONEDRIVE = OAuthProvider("onedrive", "https://login.microsoftonline.com/common/oauth2/v2.0/authorize", "https://login.microsoftonline.com/common/oauth2/v2.0/token",
        listOf("Files.Read", "offline_access"))
    val ALL = listOf(GOOGLE_DRIVE, DROPBOX, ONEDRIVE)
}

/**
 * OAuth client IDs supplied by configuration (build properties or a settings file the sponsor fills in).
 * Keys: `oauth.<provider>.clientId`, `oauth.<provider>.redirectUri`. A provider without a client ID is
 * "not configured" and its adapter is not offered. Nothing here is a secret, and nothing is hard-coded.
 */
class CloudConfig(private val values: Map<String, String>) {
    fun clientId(provider: OAuthProvider): String? = values["oauth.${provider.id}.clientId"]?.trim()?.takeIf { it.isNotEmpty() && !it.startsWith("\${") }
    fun redirectUri(provider: OAuthProvider): String = values["oauth.${provider.id}.redirectUri"]?.trim()?.takeIf { it.isNotEmpty() } ?: "com.powerfast.downloader:/oauth2redirect"
    fun isConfigured(provider: OAuthProvider): Boolean = clientId(provider) != null
    fun configured(): List<OAuthProvider> = Providers.ALL.filter { isConfigured(it) }

    init {
        values.keys.firstOrNull { it.lowercase().contains("secret") }?.let { throw IllegalArgumentException("configuration key '$it': client secrets are not accepted; use a public client with PKCE") }
    }
}

/** Tokens never print their values. */
class Tokens(val accessToken: String, val refreshToken: String?, val expiresAtEpochSeconds: Long, val scope: String?) {
    fun isExpired(nowEpochSeconds: Long, skewSeconds: Long = 60): Boolean = nowEpochSeconds >= expiresAtEpochSeconds - skewSeconds
    override fun toString(): String = "Tokens(expiresAt=$expiresAtEpochSeconds, refresh=${refreshToken != null})"
}

/** The app implements this over its encrypted storage (Android Keystore). */
interface TokenStore {
    fun load(providerId: String): Tokens?
    fun save(providerId: String, tokens: Tokens)
    fun clear(providerId: String)
}

class MemoryTokenStore : TokenStore {
    private val m = HashMap<String, Tokens>()
    @Synchronized override fun load(providerId: String) = m[providerId]
    @Synchronized override fun save(providerId: String, tokens: Tokens) { m[providerId] = tokens }
    @Synchronized override fun clear(providerId: String) { m.remove(providerId) }
}

/** State of one sign-in attempt; kept in memory until the redirect comes back. */
class AuthRequest(val url: String, val state: String, val codeVerifier: String) {
    override fun toString(): String = "AuthRequest(state set, verifier set)"
}

class OAuthClient(
    val provider: OAuthProvider,
    private val config: CloudConfig,
    private val http: HttpFetcher,
    private val store: TokenStore,
    private val now: () -> Long = { System.currentTimeMillis() / 1000 },
    private val random: SecureRandom = SecureRandom(),
) {
    private fun clientId(): String = config.clientId(provider) ?: throw SourceException("not-configured", "no OAuth client ID is configured for ${provider.id}")

    private fun randomUrlSafe(bytes: Int): String = ByteArray(bytes).also { random.nextBytes(it) }.let { Base64.getUrlEncoder().withoutPadding().encodeToString(it) }

    /** The URL to open in the system browser (Custom Tab); never in an embedded WebView. */
    fun begin(): AuthRequest {
        val verifier = randomUrlSafe(48)
        val state = randomUrlSafe(24)
        val url = Urls.withQuery(provider.authorizationEndpoint, linkedMapOf<String, String?>(
            "response_type" to "code", "client_id" to clientId(), "redirect_uri" to config.redirectUri(provider), "scope" to provider.scopes.joinToString(" "),
            "state" to state, "code_challenge" to challenge(verifier), "code_challenge_method" to "S256") + provider.extraAuthParams)
        return AuthRequest(url, state, verifier)
    }

    /** Handles the redirect: checks state, exchanges the code, stores the tokens. */
    fun complete(request: AuthRequest, redirectUrl: String): Tokens {
        if (!redirectUrl.startsWith(config.redirectUri(provider))) throw SourceException("oauth-redirect", "unexpected redirect address")
        val params = Urls.parseQuery(redirectUrl.substringAfter('?', "").substringBefore('#'))
        if (!MessageDigest.isEqual((params["state"] ?: "").toByteArray(), request.state.toByteArray())) throw SourceException("oauth-state", "sign-in answer does not belong to this request")
        params["error"]?.let { throw SourceException(if (it == "access_denied") "oauth-denied" else "oauth-error", "sign-in was not completed") }
        val code = params["code"] ?: throw SourceException("oauth-error", "sign-in answer has no code")
        val t = token(mapOf("grant_type" to "authorization_code", "code" to code, "redirect_uri" to config.redirectUri(provider), "client_id" to clientId(), "code_verifier" to request.codeVerifier), null)
        store.save(provider.id, t)
        return t
    }

    /** A valid access token, refreshed when needed. Throws "sign-in-required" when the user must sign in again. */
    @Synchronized
    fun accessToken(): String {
        val t = store.load(provider.id) ?: throw SourceException("sign-in-required", "not signed in to ${provider.id}")
        if (!t.isExpired(now())) return t.accessToken
        val refresh = t.refreshToken ?: run { store.clear(provider.id); throw SourceException("sign-in-required", "the sign-in has expired") }
        val fresh = try { token(mapOf("grant_type" to "refresh_token", "refresh_token" to refresh, "client_id" to clientId()), refresh) }
        catch (e: SourceException) { if (e.code == "oauth-invalid-grant") { store.clear(provider.id); throw SourceException("sign-in-required", "the sign-in was revoked or has expired") } else throw e }
        store.save(provider.id, fresh)
        return fresh.accessToken
    }

    fun signOut() = store.clear(provider.id)
    fun isSignedIn(): Boolean = store.load(provider.id) != null

    private fun token(form: Map<String, String>, previousRefresh: String?): Tokens {
        val r = http.fetch(HttpRequest.postForm(provider.tokenEndpoint, form, mapOf("Accept" to "application/json")))
        val m = try { Json.parse(r.text()) as? Map<*, *> } catch (e: Exception) { null }
        if (!r.isSuccess || m == null) {
            val err = m?.get("error") as? String
            throw SourceException(if (err == "invalid_grant") "oauth-invalid-grant" else "oauth-error", "token request failed (HTTP ${r.status}${err?.let { ", $it" } ?: ""})")
        }
        val access = m["access_token"] as? String ?: throw SourceException("oauth-error", "token answer has no access token")
        val expires = (m["expires_in"] as? Number)?.toLong() ?: 3600
        return Tokens(access, m["refresh_token"] as? String ?: previousRefresh, now() + expires, m["scope"] as? String)
    }

    companion object {
        fun challenge(verifier: String): String = Base64.getUrlEncoder().withoutPadding().encodeToString(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII)))
    }
}
