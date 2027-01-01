package com.powerfast.downloads.unique

import com.powerfast.core.net.ProxyRoute
import com.powerfast.core.transport.OkHttpTransport
import com.powerfast.core.transport.Transport
import java.net.InetAddress
import java.util.concurrent.TimeUnit
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient

/**
 * X19: a name with several addresses becomes one path per address, so the pieces of a file come from several servers
 * of the site at once. Certificates are still checked against the name of the site.
 */
internal object ServerLanes {
    const val MOST = 4

    /** [OkHttpClient.dns] normally tries only the first address that works; that one stays the main path. */
    fun find(host: String, http: OkHttpClient): List<Pair<String, Transport>> {
        val all = try { http.dns.lookup(host) } catch (e: java.io.IOException) { return emptyList() }
        return pick(all).map { a ->
            val client = http.newBuilder()
                .dns { name -> if (name.equals(host, true)) listOf(a) else http.dns.lookup(name) }
                .connectionPool(ConnectionPool(4, 30, TimeUnit.SECONDS))
                .build()
            a.hostAddress.orEmpty() to OkHttpTransport(client, ProxyRoute.Direct, connectTimeoutMs = 4_000)
        }
    }

    /** The other addresses of the family that the main path uses. An address of another family may be the same server. */
    fun pick(all: List<InetAddress>): List<InetAddress> {
        val main = all.firstOrNull() ?: return emptyList()
        return all.drop(1).filter { it.javaClass == main.javaClass && it != main }.distinct().take(MOST - 1)
    }
}
