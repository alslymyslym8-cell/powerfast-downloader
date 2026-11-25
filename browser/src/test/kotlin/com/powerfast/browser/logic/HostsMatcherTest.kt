package com.powerfast.browser.logic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HostsMatcherTest {
    private val list = """
        # comment line
        127.0.0.1 localhost
        ::1 ip6-localhost
        0.0.0.0 ads.example.com
        127.0.0.1   tracker.example.net   pixel.example.net # trailing comment
        0.0.0.0 0.0.0.0
        plain-domain.example.org
        ||dns-style.example^
        ! adblock-style comment
        0.0.0.0 Upper.Example.COM.
        0.0.0.0 bad_host..example
        not a hosts line at all
    """.trimIndent()

    private val hosts = HostsParser.parse(list.lineSequence())
    private val matcher = HostsMatcher(hosts)

    @Test
    fun parsesAllCommonFormats() {
        assertEquals(setOf("ads.example.com", "tracker.example.net", "pixel.example.net", "plain-domain.example.org", "dns-style.example", "upper.example.com"), hosts)
    }

    @Test
    fun ignoresLoopbackNamesAndIps() {
        assertTrue(HostsParser.parseLine("127.0.0.1 localhost").isEmpty())
        assertTrue(HostsParser.parseLine("0.0.0.0 0.0.0.0").isEmpty())
        assertTrue(HostsParser.parseLine("# 0.0.0.0 commented.example").isEmpty())
        assertNull(HostsParser.normalize("192.168.1.1"))
    }

    @Test
    fun blocksListedHostsAndTheirSubdomains() {
        assertTrue(matcher.isListed("ads.example.com"))
        assertTrue(matcher.isListed("ADS.EXAMPLE.COM."))
        assertTrue(matcher.isListed("cdn.ads.example.com"))
        assertTrue(matcher.isListed("pixel.example.net"))
    }

    @Test
    fun neverBlocksUnlistedParentsOrSiblings() {
        assertFalse(matcher.isListed("example.com"))
        assertFalse(matcher.isListed("www.example.com"))
        assertFalse(matcher.isListed("notads.example.com"))
        assertFalse(matcher.isListed("example.net"))
        assertFalse(matcher.isListed("com"))
        assertFalse(matcher.isListed(null))
        assertFalse(matcher.isListed(""))
    }

    @Test
    fun exactModeDoesNotMatchSubdomains() {
        val exact = HostsMatcher(hosts, matchSubdomains = false)
        assertTrue(exact.isListed("ads.example.com"))
        assertFalse(exact.isListed("cdn.ads.example.com"))
    }

    @Test
    fun hundredPercentOfListedAndZeroUnlisted() {
        // FR-108 B-0223 criterion: 100% of listed test hosts blocked, 0 unlisted.
        val listed = (1..500).map { "ad$it.test-ads.example" }
        val unlisted = (1..500).map { "site$it.test-content.example" }
        val m = HostsMatcher(HostsParser.parse(listed.map { "0.0.0.0 $it" }.asSequence()))
        assertEquals(500, listed.count { m.isListed(it) })
        assertEquals(0, unlisted.count { m.isListed(it) })
    }

    @Test
    fun policyRespectsSwitchesMainFrameAndFirstParty() {
        assertTrue(AdBlockPolicy.shouldBlock(true, true, false, "ads.example.com", "news.example.org", matcher))
        assertFalse(AdBlockPolicy.shouldBlock(false, true, false, "ads.example.com", "news.example.org", matcher))
        assertFalse(AdBlockPolicy.shouldBlock(true, false, false, "ads.example.com", "news.example.org", matcher))
        assertFalse(AdBlockPolicy.shouldBlock(true, true, true, "ads.example.com", "news.example.org", matcher))
        assertFalse(AdBlockPolicy.shouldBlock(true, true, false, "ads.example.com", "ads.example.com", matcher))
        assertFalse(AdBlockPolicy.shouldBlock(true, true, false, "cdn.example.org", "news.example.org", matcher))
    }

    @Test
    fun outdatedAndDueRules() {
        val day = AdBlockSchedule.DAY_MS
        val now = 100 * day
        assertTrue(AdBlockSchedule.isOutdated(null, 4, now))
        assertFalse(AdBlockSchedule.isOutdated(now - 3 * day, 4, now))
        assertTrue(AdBlockSchedule.isOutdated(now - 5 * day, 4, now))
        assertTrue(AdBlockSchedule.isDue(now - 5 * day, null, 4, now))
        assertFalse(AdBlockSchedule.isDue(now - 5 * day, now - 60_000, 4, now))
        assertEquals(34, AdBlockSchedule.ageDays(now - 34 * day, now))
    }
}
