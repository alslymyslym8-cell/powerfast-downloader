package com.powerfast.downloader.sms

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.r1ab.R1ab
import com.powerfast.downloader.r1ab.R1abActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** docs/HOME_PHONE.md. Real messages are sent by tools/home_phone_emulator.sh; [prepare] sets the app up for it. */
@RunWith(AndroidJUnit4::class)
class HomePhoneOnDeviceTest {
    private val app = InstrumentationRegistry.getInstrumentation().targetContext
    private fun stage(n: String) = assumeTrue(InstrumentationRegistry.getArguments().getString("stage") == n)

    @Test
    fun prepare() {
        stage("prepare")
        HomePhone.setWord("testword9")
        HomePhone.setNumbers(listOf("+1 555 123 4567"))
        HomePhone.setReplies(HomePhone.Replies.DONE)
        HomePhone.rememberLanguage("en")
        HomePhone.setEnabled(true)
        assertTrue(HomePhone.enabled)
        assertEquals("testword9", HomePhone.word)
        Thread.sleep(2_000) // settings reach the disk a moment later, and the process is killed when this test ends
    }

    @Test
    fun strangersAndWrongWordsAreIgnored() = runBlocking {
        val before = listOf(HomePhone.enabled, HomePhone.numbers, HomePhone.word)
        try {
            HomePhone.setWord("testword9"); HomePhone.setNumbers(listOf("+15551234567")); HomePhone.setEnabled(true)
            val count = AppGraph.api.downloads.first().size
            val events = HomePhone.events.value
            HomePhone.receive("+15557654321", "testword9 https://example.com/a.zip", -1)
            HomePhone.receive("+15551234567", "testword8 https://example.com/a.zip", -1)
            HomePhone.receive("Bank", "testword9 pause", -1)
            assertEquals(count, AppGraph.api.downloads.first().size)
            assertEquals(events, HomePhone.events.value)
        } finally {
            @Suppress("UNCHECKED_CAST")
            HomePhone.setNumbers(before[1] as List<String>); HomePhone.setWord(before[2] as String); HomePhone.setEnabled(before[0] as Boolean)
        }
    }

    /** The screen opens in both languages; the script takes the pictures while it is shown. */
    @Test
    fun show() {
        stage("show")
        val lang = InstrumentationRegistry.getArguments().getString("lang") ?: "ar"
        InstrumentationRegistry.getInstrumentation().runOnMainSync { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang)) }
        ActivityScenario.launch<R1abActivity>(R1ab.screenIntent(app, R1ab.ROUTE_HOME_PHONE)).use { Thread.sleep(8_000) }
    }
}
