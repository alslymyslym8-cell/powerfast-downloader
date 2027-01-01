package com.powerfast.browser.logic

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CallMessagesTest {
    private val token = "0123456789abcdef0123456789abcdef"

    @Test
    fun onlyTheRightTokenIsHeard() {
        assertEquals(CallEvent.Tracks(4), CallEvent.parse("pfrec:$token:tracks:4:", token))
        assertArrayEquals(byteArrayOf(1, 2, 3), (CallEvent.parse("pfrec:$token:data:0:AQID", token) as CallEvent.Data).bytes)
        assertEquals(CallEvent.Started(false), CallEvent.parse("pfrec:$token:started:0:", token))
        assertNull(CallEvent.parse("pfrec:${"0".repeat(32)}:tracks:4:", token))
        assertNull(CallEvent.parse("pfrec:$token:data:0:%%", token))
        assertNull(CallEvent.parse("pfrec:$token:tracks:-1:", token))
        assertNull(CallEvent.parse("{\"k\":\"$token\"}", token))
    }
}
