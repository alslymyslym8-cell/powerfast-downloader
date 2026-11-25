package com.powerfast.core.r2.tls

import java.io.InputStream
import java.security.KeyStore
import java.security.cert.X509Certificate
import javax.net.ssl.KeyManager
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/**
 * A-0264 TLS client certificate (mTLS): a PKCS#12 bundle the user picked gives the key managers; the trust
 * side is always the platform's default trust manager — server validation is never weakened here.
 * The password is used once to open the store and is not kept.
 */
object ClientCertificates {
    class Loaded(val keyManagers: Array<KeyManager>, val subject: String?, val notAfterMillis: Long?, val alias: String?)

    class BadCertificateException(message: String, cause: Throwable? = null) : Exception(message, cause)

    @Throws(BadCertificateException::class)
    fun loadPkcs12(input: InputStream, password: CharArray): Loaded {
        val ks = try {
            KeyStore.getInstance("PKCS12").apply { load(input, password) }
        } catch (e: Exception) {
            throw BadCertificateException("the certificate file could not be opened (wrong password or not PKCS#12)", e)
        }
        val alias = ks.aliases().toList().firstOrNull { ks.isKeyEntry(it) } ?: throw BadCertificateException("the file holds no private key")
        val cert = ks.getCertificate(alias) as? X509Certificate
        val kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        try {
            kmf.init(ks, password)
        } catch (e: Exception) {
            throw BadCertificateException("the private key could not be read", e)
        }
        return Loaded(kmf.keyManagers, cert?.subjectX500Principal?.name, cert?.notAfter?.time, alias)
    }

    fun defaultTrustManager(): X509TrustManager {
        val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        tmf.init(null as KeyStore?)
        return tmf.trustManagers.filterIsInstance<X509TrustManager>().first()
    }

    /** SSL context with the client key and the given (default: platform) trust manager. */
    fun sslContext(loaded: Loaded, trust: X509TrustManager = defaultTrustManager()): SSLContext =
        SSLContext.getInstance("TLS").apply { init(loaded.keyManagers, arrayOf(trust), null) }

    /** A client certificate is offered only to the hosts the user tied it to (exact host or "*.suffix"). */
    fun appliesTo(host: String, patterns: List<String>): Boolean {
        val h = host.lowercase().trimEnd('.')
        return patterns.any { raw ->
            val p = raw.trim().lowercase().trimEnd('.')
            if (p.startsWith("*.")) h.endsWith(p.substring(1)) else h == p
        }
    }

    enum class Validity { OK, EXPIRES_SOON, EXPIRED, UNKNOWN }

    fun validity(notAfterMillis: Long?, nowMillis: Long, soonMillis: Long = 14L * 86_400_000): Validity = when {
        notAfterMillis == null -> Validity.UNKNOWN
        nowMillis >= notAfterMillis -> Validity.EXPIRED
        notAfterMillis - nowMillis < soonMillis -> Validity.EXPIRES_SOON
        else -> Validity.OK
    }
}

/**
 * A-0267 own TLS 1.3 stack for old Android: Android 10+ has TLS 1.3 in the platform; on API 26–28 a bundled
 * provider (Conscrypt, Apache-2.0) would be installed first in the provider list. This rule only decides;
 * the provider itself is an optional dependency the lead must approve (it adds native code per ABI).
 */
object Tls13Policy {
    enum class Plan { PLATFORM, BUNDLED_PROVIDER, PLATFORM_TLS12_ONLY }

    fun plan(sdkInt: Int, bundledProviderAvailable: Boolean): Plan = when {
        sdkInt >= 29 -> Plan.PLATFORM
        bundledProviderAvailable -> Plan.BUNDLED_PROVIDER
        else -> Plan.PLATFORM_TLS12_ONLY
    }

    /** Protocol versions to enable; TLS 1.0/1.1 are never enabled. */
    fun protocols(plan: Plan): List<String> = if (plan == Plan.PLATFORM_TLS12_ONLY) listOf("TLSv1.2") else listOf("TLSv1.3", "TLSv1.2")
}
