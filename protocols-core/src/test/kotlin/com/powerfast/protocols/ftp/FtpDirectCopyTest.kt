package com.powerfast.protocols.ftp

import com.powerfast.protocols.CancelSignal
import com.powerfast.protocols.RemoteTarget
import java.io.IOException
import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FtpDirectCopyTest {
    private fun at(s: FakeFtpServer, path: String) = RemoteTarget.parse("ftp://alice:s3cret-Pa55@127.0.0.1:${s.port}$path")

    @Test
    fun `a file goes straight from one server to the other`() {
        FakeFtpServer().use { a ->
            FakeFtpServer().use { b ->
                val data = Random(3).nextBytes(700_000)
                a.files["/big.iso"] = FakeFtpServer.RemoteFile(data)
                val c = FtpDirectCopy()
                assertEquals(700_000, c.copy(at(a, "/big.iso"), at(b, "/copy.iso"), CancelSignal()))
                assertArrayEquals(data, b.files["/copy.iso"]!!.data)
                // The wrong address in the PASV answer was not passed on.
                assertTrue(b.commands.any { it.startsWith("PORT 127,0,0,1,") })
                assertThrows(IOException::class.java) { c.copy(at(a, "/big.iso"), at(b, "/copy.iso"), CancelSignal()) }
                assertThrows(IOException::class.java) { c.copy(at(a, "/none"), at(b, "/x"), CancelSignal()) }
                b.supportPort = false
                assertTrue("does not accept" in assertThrows(IOException::class.java) { c.copy(at(a, "/big.iso"), at(b, "/y"), CancelSignal()) }.message!!)
            }
        }
    }
}
