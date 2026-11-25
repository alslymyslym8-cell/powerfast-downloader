package com.powerfast.protocols.net

import com.powerfast.protocols.CancelSignal
import com.powerfast.protocols.TlsValidationException
import java.io.IOException
import java.net.Socket
import java.security.KeyStore
import java.security.cert.CertificateException
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

/**
 * TLS for the socket-based engines (FTPS). Certificate-chain validation and host-name verification
 * are always on. The only thing a caller can change is WHICH trust anchors are used: the platform's
 * (default) or an explicit set, e.g. a private CA the user imported. There is deliberately no
 * "accept all" option and no way to skip the host-name check.
 */
class TlsSettings(
    /** Null = the platform trust store. */
    trustManager: X509TrustManager? = null,
    private val protocols: List<String> = listOf("TLSv1.3", "TLSv1.2"),
) {
    private val context: SSLContext = SSLContext.getInstance("TLS").apply {
        init(null, trustManager?.let { arrayOf(it) }, null)
    }

    /**
     * Wraps a connected [socket] in TLS as a client, verifies the chain and that the certificate is for
     * [host] (RFC 6125 via the "HTTPS" endpoint identification algorithm), and completes the handshake.
     */
    @Throws(IOException::class)
    fun wrap(socket: Socket, host: String, port: Int, cancel: CancelSignal, resumeFrom: SSLSocket? = null): SSLSocket {
        val ssl = context.socketFactory.createSocket(socket, host, port, true) as SSLSocket
        cancel.register(ssl)
        try {
            ssl.useClientMode = true
            val params = ssl.sslParameters
            params.endpointIdentificationAlgorithm = "HTTPS"
            val supported = ssl.supportedProtocols.toSet()
            val enabled = protocols.filter { it in supported }
            if (enabled.isEmpty()) throw TlsValidationException("no TLS 1.2 or TLS 1.3 available on this device")
            params.protocols = enabled.toTypedArray()
            ssl.sslParameters = params
            ssl.startHandshake()
            if (!ssl.session.isValid) throw TlsValidationException("TLS handshake did not produce a valid session")
            return ssl
        } catch (e: SSLHandshakeException) {
            close(ssl)
            throw TlsValidationException("TLS certificate validation failed: ${e.message}", e)
        } catch (e: SSLPeerUnverifiedException) {
            close(ssl)
            throw TlsValidationException("TLS peer not verified: ${e.message}", e)
        } catch (e: IOException) {
            close(ssl)
            if (e.cause is CertificateException) throw TlsValidationException("TLS certificate validation failed: ${e.message}", e)
            throw e
        }
    }

    private fun close(s: Socket) { try { s.close() } catch (_: IOException) { } }

    companion object {
        /** Trust manager for an explicit set of CA certificates (a user-imported private CA). Still a full PKIX check. */
        fun trustManagerFor(anchors: KeyStore): X509TrustManager {
            val tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
            tmf.init(anchors)
            return tmf.trustManagers.filterIsInstance<X509TrustManager>().first()
        }
    }
}
