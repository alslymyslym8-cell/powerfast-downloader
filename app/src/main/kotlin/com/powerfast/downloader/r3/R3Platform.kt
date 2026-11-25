package com.powerfast.downloader.r3

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.powerfast.accounts.KeyProvider
import com.powerfast.accounts.SecretVault
import com.powerfast.core.net.ProxySpec
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.BuildConfig
import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpRequest
import com.powerfast.r3.common.HttpResponse
import com.powerfast.r3.common.RedirectingClient
import com.powerfast.rpc.RpcConfig
import com.powerfast.rpc.RpcHttpServer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.Closeable
import java.io.IOException
import java.security.KeyStore
import java.util.concurrent.TimeUnit
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * Network door for the Team R3 modules inside the app. Every request goes through the user's proxy setting
 * and fails closed when the proxy cannot be used (ADR-019); TLS validation is OkHttp's default and is never
 * changed. Redirects are followed by [RedirectingClient] so the same rules apply everywhere.
 */
private class OkHttpR3Client : HttpClient {
    @Volatile private var cached: Pair<String?, OkHttpClient>? = null

    private fun client(): OkHttpClient {
        val spec = runBlocking { AppGraph.api.settings.first() }.proxy
        cached?.let { if (it.first == spec) return it.second }
        val route = try { ProxySpec.parse(spec) } catch (e: IllegalArgumentException) { throw IOException("proxy setting is not usable: ${e.message}") }
        val built = OkHttpTransport.applyRoute(OkHttpClient.Builder(), route)
            .followRedirects(false)
            .followSslRedirects(false)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
        cached = spec to built
        return built
    }

    override fun execute(request: HttpRequest): HttpResponse {
        val method = request.method.uppercase()
        val body = request.body?.toRequestBody(null) ?: if (method == "POST" || method == "PUT" || method == "PATCH") ByteArray(0).toRequestBody(null) else null
        val okRequest = try {
            val b = Request.Builder().url(request.url).method(method, body)
            for ((k, v) in request.headers) b.header(k, v)
            b.build()
        } catch (e: IllegalArgumentException) {
            throw IOException("request not valid")
        }
        val resp = client().newCall(okRequest).execute()
        return HttpResponse(resp.code, resp.headers.toMultimap(), resp.body.byteStream(), request.url, Closeable { resp.close() })
    }
}

/** Team R3 entry point of the app: shared HTTP client, the secret vault, and the optional remote-control server. */
object R3 {
    private const val PREFS = "pf_r3"
    private const val KEY_ALIAS = "pf_r3_vault_v1"
    private const val VAULT_ID = "rpc-secret"

    /** Proxied, fail-closed HTTP client for link checks, the site grabber, feeds and remote servers. */
    val http: HttpClient by lazy { RedirectingClient(OkHttpR3Client()) }

    @Volatile private var server: RpcHttpServer? = null
    @Volatile private var memorySecret: String? = null

    /** AES key that never leaves the Android Keystore. The vault supplies a fresh random nonce for every value. */
    private val keys = KeyProvider {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(KEY_ALIAS, null) as? SecretKey) ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").run {
            init(
                KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .setRandomizedEncryptionRequired(false)
                    .build(),
            )
            generateKey()
        }
    }

    val vault: SecretVault by lazy { SecretVault(keys) }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun rpcEnabled(context: Context): Boolean = prefs(context).getBoolean("rpc_on", false)
    fun rpcPort(context: Context): Int = prefs(context).getInt("rpc_port", 6800)
    fun rpcRunning(): Boolean = server?.isRunning == true

    /** The remote-control secret: stored sealed by the Keystore key; kept in memory only if the Keystore fails. Never logged. */
    @Synchronized fun rpcSecret(context: Context): String {
        memorySecret?.let { return it }
        val sealed = prefs(context).getString("rpc_secret", null)
        val opened = sealed?.let { runCatching { vault.open(it, VAULT_ID) }.getOrNull() }
        if (opened != null) { memorySecret = opened; return opened }
        return newRpcSecret(context)
    }

    @Synchronized fun newRpcSecret(context: Context): String {
        val fresh = RpcConfig.newSecret()
        memorySecret = fresh
        runCatching { vault.seal(fresh, VAULT_ID) }.getOrNull()?.let { prefs(context).edit().putString("rpc_secret", it).apply() }
        if (rpcRunning()) { stopRpc(context, remember = false); startRpc(context) }
        return fresh
    }

    /** Starts the loopback-only server. Returns null on success or a short reason. */
    @Synchronized fun startRpc(context: Context): String? {
        if (rpcRunning()) return null
        val config = RpcConfig(port = rpcPort(context), secret = rpcSecret(context))
        return try {
            val s = RpcHttpServer(config, DownloadsRpcBackend(AppGraph.api, BuildConfig.VERSION_NAME))
            s.start()
            server = s
            prefs(context).edit().putBoolean("rpc_on", true).apply()
            null
        } catch (e: Exception) {
            e.message ?: e.javaClass.simpleName
        }
    }

    @Synchronized fun stopRpc(context: Context, remember: Boolean = true) {
        server?.stop()
        server = null
        if (remember) prefs(context).edit().putBoolean("rpc_on", false).apply()
    }

    /** Called once at app start (main process): brings the server back if the user had switched it on. */
    fun init(context: Context) {
        if (rpcEnabled(context)) startRpc(context)
    }
}
