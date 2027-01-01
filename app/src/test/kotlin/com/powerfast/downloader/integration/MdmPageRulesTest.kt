package com.powerfast.downloader.integration

import com.powerfast.downloader.integration.MdmPageRules.Kind
import org.junit.Assert.assertEquals
import org.junit.Test

class MdmPageRulesTest {
    @Test
    fun `a blocked reason from the discovery probe is protected even with an error`() {
        assertEquals(Kind.PROTECTED, MdmPageRules.ofProbe("Protected / Not Downloadable: DRM protected (Widevine)", null))
        assertEquals(Kind.PROTECTED, MdmPageRules.ofProbe("authorization required", "HTTP 401"))
    }

    @Test
    fun `a probe that failed is unknown and a clean probe is clear`() {
        assertEquals(Kind.UNKNOWN, MdmPageRules.ofProbe(null, "HTTP 403"))
        assertEquals(Kind.UNKNOWN, MdmPageRules.ofProbe(null, "UnknownHostException"))
        assertEquals(Kind.CLEAR, MdmPageRules.ofProbe(null, null))
    }

    @Test
    fun `stream refusals for protection and access are protected`() {
        for (r in listOf("DRM_PROTECTED", "AUTHENTICATION_REQUIRED", "ENCRYPTION_NOT_ALLOWED")) {
            assertEquals(r, Kind.PROTECTED, MdmPageRules.ofStream(r, manifestRead = true))
            assertEquals(r, Kind.PROTECTED, MdmPageRules.ofStream(r, manifestRead = false))
        }
    }

    @Test
    fun `a manifest that could not be read is unknown and other refusals are not protection`() {
        assertEquals(Kind.UNKNOWN, MdmPageRules.ofStream("MALFORMED", manifestRead = false))
        assertEquals(Kind.UNKNOWN, MdmPageRules.ofStream(null, manifestRead = false))
        assertEquals(Kind.CLEAR, MdmPageRules.ofStream("LIVE_NOT_SUPPORTED", manifestRead = true))
        assertEquals(Kind.CLEAR, MdmPageRules.ofStream(null, manifestRead = true))
    }
}
