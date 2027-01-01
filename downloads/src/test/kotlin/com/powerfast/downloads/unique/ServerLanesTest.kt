package com.powerfast.downloads.unique

import java.net.InetAddress
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import com.powerfast.core.transport.TransportRequest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Dns
import okhttp3.OkHttpClient

class ServerLanesTest {
    private fun a(s: String) = InetAddress.getByName(s)

    @Test
    fun `the other addresses of the same family become paths`() {
        assertEquals(listOf(a("10.0.0.2"), a("10.0.0.3")), ServerLanes.pick(listOf(a("10.0.0.1"), a("10.0.0.2"), a("::1"), a("10.0.0.2"), a("10.0.0.3"))))
        assertEquals(3, ServerLanes.pick((1..9).map { a("10.0.0.$it") }).size)
        assertTrue(ServerLanes.pick(listOf(a("10.0.0.1"))).isEmpty())
        assertTrue(ServerLanes.pick(emptyList()).isEmpty())
    }

    @Test
    fun `each path talks to its own server under the name of the site`() {
        MockWebServer().use { second ->
            second.start(a("127.0.0.2"), 0)
            second.enqueue(MockResponse.Builder().body("from two").build())
            val client = OkHttpClient.Builder().dns(object : Dns {
                override fun lookup(hostname: String) = if (hostname == "files.example") listOf(a("127.0.0.1"), a("127.0.0.2")) else Dns.SYSTEM.lookup(hostname)
            }).build()
            val lanes = ServerLanes.find("files.example", client)
            assertEquals(listOf("127.0.0.2"), lanes.map { it.first })
            lanes[0].second.newCall(TransportRequest("http://files.example:${second.port}/x")).execute().use { assertArrayEquals("from two".toByteArray(), it.body.readBytes()) }
            assertEquals("files.example:${second.port}", second.takeRequest().headers["Host"])
        }
    }
}
