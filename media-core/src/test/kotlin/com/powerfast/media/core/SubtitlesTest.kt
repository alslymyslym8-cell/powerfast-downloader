package com.powerfast.media.core

import com.powerfast.media.core.subtitle.CharsetDetector
import com.powerfast.media.core.subtitle.Cue
import com.powerfast.media.core.subtitle.SubtitleException
import com.powerfast.media.core.subtitle.SubtitleFormat
import com.powerfast.media.core.subtitle.Subtitles
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.charset.Charset

class SubtitlesTest {
    private val srt = """
        1
        00:00:01,000 --> 00:00:03,500
        مرحبا <i>بالعالم</i>
        Second line

        2
        00:01:02,250 --> 00:01:04,000 X1:40 X2:600
        <font color="#ff0000">Red</font> & {\an8}top <b>bold</b>

        3
        01:00:00,000 --> 01:00:01,000
        a < b

    """.trimIndent()

    @Test
    fun srtToWebVttAndBack() {
        val doc = Subtitles.parse(srt)
        eq(SubtitleFormat.SRT, doc.format); eq(3, doc.cues.size)
        eq(Cue(1000, 3500, "مرحبا <i>بالعالم</i>\nSecond line"), doc.cues[0])
        eq("Red & top <b>bold</b>", doc.cues[1].text)
        assertTrue(doc.notes.any { it.contains("styling") })

        val vtt = Subtitles.write(doc, SubtitleFormat.WEBVTT)
        eq(
            "WEBVTT\n\n00:00:01.000 --> 00:00:03.500\nمرحبا <i>بالعالم</i>\nSecond line\n\n00:01:02.250 --> 00:01:04.000\nRed &amp; top <b>bold</b>\n\n01:00:00.000 --> 01:00:01.000\na &lt; b\n\n",
            vtt,
        )
        val back = Subtitles.parse(vtt)
        eq(SubtitleFormat.WEBVTT, back.format); eq(doc.cues, back.cues)
        eq("1\n00:00:01,000 --> 00:00:03,500\nمرحبا <i>بالعالم</i>\nSecond line\n\n", Subtitles.write(back, SubtitleFormat.SRT).substringBefore("2\n"))
    }

    @Test
    fun webVttHeaderNotesIdentifiersSettingsAndShortTimestamps() {
        val vtt = "﻿WEBVTT - title\r\nKind: captions\r\nLanguage: ar\r\n\r\nNOTE a comment\r\nover two lines\r\n\r\nSTYLE\r\n::cue { color: red }\r\n\r\nintro\r\n00:01.500 --> 00:04.000 line:0 position:20% align:start\r\n<v Narrator>Hello <c.loud>there</c></v> <00:02.000>now&nbsp;&amp;&lt;then&gt;\r\n\r\n1:00:00.000 --> 1:00:02.000\r\n<i>late</i>\r\n"
        val doc = Subtitles.parse(vtt)
        eq(SubtitleFormat.WEBVTT, doc.format); eq("ar", doc.metadata["Language"])
        eq(listOf(Cue(1500, 4000, "Hello there now &<then>"), Cue(3_600_000, 3_602_000, "<i>late</i>")), doc.cues)
        assertTrue(Subtitles.write(doc, SubtitleFormat.SRT).contains("00:00:01,500 --> 00:00:04,000\nHello there now &<then>\n"))
    }

    @Test
    fun assAndSsaDialogueToSrt() {
        val ass = """
            [Script Info]
            Title: Demo
            ScriptType: v4.00+

            [V4+ Styles]
            Format: Name, Fontname, Fontsize
            Style: Default,Arial,20

            [Events]
            Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
            Comment: 0,0:00:00.00,0:00:01.00,Default,,0,0,0,,ignored
            Dialogue: 0,0:00:05.50,0:00:07.25,Default,,0,0,0,,{\pos(10,10)\i1}Hello{\i0}, world\Nsecond{\b1} bold
            Dialogue: 0,0:00:01.00,0:00:02.00,Default,,0,0,0,,{\an8}مرحبا\hبكم
            Dialogue: 0,0:00:08.00,0:00:09.00,Default,,0,0,0,,{\p1}m 0 0 l 10 10{\p0}
            Dialogue: broken
        """.trimIndent()
        val doc = Subtitles.parse(ass)
        eq(SubtitleFormat.ASS, doc.format); eq("Demo", doc.metadata["Title"])
        eq(listOf(Cue(1000, 2000, "مرحبا بكم"), Cue(5500, 7250, "<i>Hello</i>, world\nsecond<b> bold</b>")), doc.cues)
        assertTrue(doc.notes.any { it.contains("drawing") }); assertTrue(doc.notes.any { it.contains("malformed") })
        eq("1\n00:00:01,000 --> 00:00:02,000\nمرحبا بكم\n\n2\n00:00:05,500 --> 00:00:07,250\n<i>Hello</i>, world\nsecond<b> bold</b>\n\n", Subtitles.write(doc, SubtitleFormat.SRT))

        val ssa = "[Script Info]\nScriptType: v4.00\n\n[V4 Styles]\n\n[Events]\nFormat: Marked, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text\nDialogue: Marked=0,0:00:01.00,0:00:02.00,Default,NTP,0000,0000,0000,,One, two\n"
        val s = Subtitles.parse(ssa)
        eq(SubtitleFormat.SSA, s.format); eq(listOf(Cue(1000, 2000, "One, two")), s.cues)
        var refused = false
        try { Subtitles.write(s, SubtitleFormat.ASS) } catch (e: SubtitleException) { refused = true }
        assertTrue(refused)
    }

    @Test
    fun ttmlClockOffsetFrameAndTickTimesToSrtAndVtt() {
        val ttml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <!DOCTYPE tt [<!ENTITY xxe SYSTEM "file:///etc/passwd">]>
            <tt xmlns="http://www.w3.org/ns/ttml" xmlns:tts="http://www.w3.org/ns/ttml#styling" xmlns:ttp="http://www.w3.org/ns/ttml#parameter"
                xml:lang="ar" ttp:frameRate="25" ttp:tickRate="10000000">
              <head><metadata><ttm:title>Sample</ttm:title></metadata>
                <styling><style xml:id="it" tts:fontStyle="italic"/></styling>
                <layout><region xml:id="r1"/></layout></head>
              <body>
                <div begin="00:00:10.000">
                  <p begin="00:00:01.000" end="00:00:02.500">Relative <span style="it">italic</span><br/>line &amp; two &xxe;</p>
                </div>
                <div>
                  <!-- comment <p begin="1s" end="2s">no</p> -->
                  <p begin="5s" dur="1.5s"><span tts:fontWeight="bold" tts:color="red">Bold</span></p>
                  <p begin="00:00:20:12" end="00:00:21:00">frames</p>
                  <p begin="300000000t" end="310000000t"><![CDATA[1 < 2]]></p>
                  <p>untimed</p>
                </div>
              </body>
            </tt>
        """.trimIndent()
        val doc = Subtitles.parse(ttml)
        eq(SubtitleFormat.TTML, doc.format); eq("ar", doc.metadata["language"]); eq("Sample", doc.metadata["title"])
        eq(
            listOf(
                Cue(5000, 6500, "<b>Bold</b>"), Cue(11_000, 12_500, "Relative <i>italic</i>\nline & two &xxe;"),
                Cue(20_480, 21_000, "frames"), Cue(30_000, 31_000, "1 < 2"),
            ),
            doc.cues,
        )
        assertTrue(doc.notes.any { it.contains("without begin") }); assertTrue(doc.notes.any { it.contains("regions") })
        assertFalse(Subtitles.write(doc, SubtitleFormat.SRT).contains("root:"))
        assertTrue(Subtitles.write(doc, SubtitleFormat.WEBVTT).contains("00:00:30.000 --> 00:00:31.000\n1 &lt; 2\n"))
    }

    @Test
    fun lrcBothWays() {
        val lrc = "[ti:نشيد]\n[ar:PF]\n[offset:+500]\n[00:12.00]First line\n[00:17.20][01:02.5]Chorus <00:18.00>word\n[00:21.10]\n[00:30]Tail\nfree text\n"
        val doc = Subtitles.parse(lrc)
        eq(SubtitleFormat.LRC, doc.format); eq("نشيد", doc.metadata["ti"])
        eq(listOf(Cue(11_500, 16_700, "First line"), Cue(16_700, 20_600, "Chorus word"), Cue(29_500, 62_000, "Tail"), Cue(62_000, 67_000, "Chorus word")), doc.cues)
        val srtDoc = Subtitles.parse("1\n00:00:01,004 --> 00:00:02,000\n<i>One</i>\ntwo\n\n2\n00:00:02,000 --> 00:00:03,000\nThree\n\n3\n00:01:10,990 --> 00:01:12,000\nFour\n")
        eq("[00:01.00]One two\n[00:02.00]Three\n[00:03.00]\n[01:10.99]Four\n[01:12.00]\n", Subtitles.write(srtDoc, SubtitleFormat.LRC))
        assertTrue(Subtitles.write(doc, SubtitleFormat.LRC).startsWith("[ti:نشيد]\n[ar:PF]\n[00:11.50]First line\n"))
    }

    @Test
    fun sbvBothWays() {
        val sbv = "0:00:01.000,0:00:03.000\nHello[br]there\n\n0:00:04.500,0:00:06.000\nمرحبا\nline 2\n\n1:02:03.004,1:02:05.000\nLate\n"
        val doc = Subtitles.parse(sbv)
        eq(SubtitleFormat.SBV, doc.format)
        eq(listOf(Cue(1000, 3000, "Hello\nthere"), Cue(4500, 6000, "مرحبا\nline 2"), Cue(3_723_004, 3_725_000, "Late")), doc.cues)
        val srtDoc = Subtitles.parse(srt)
        val out = Subtitles.write(srtDoc, SubtitleFormat.SBV)
        assertTrue(out.startsWith("0:00:01.000,0:00:03.500\nمرحبا بالعالم\nSecond line\n\n0:01:02.250,0:01:04.000\nRed & top bold\n\n"))
        eq(srtDoc.cues.map { it.startMs to it.endMs }, Subtitles.parse(out).cues.map { it.startMs to it.endMs })
    }

    @Test
    fun timingShiftAndRescale() {
        val doc = Subtitles.parse(srt)
        val later = Subtitles.shift(doc, 2500)
        eq(listOf(3500L to 6000L, 64_750L to 66_500L, 3_602_500L to 3_603_500L), later.cues.map { it.startMs to it.endMs })
        val earlier = Subtitles.shift(doc, -3000)
        eq(listOf(Cue(0, 500, doc.cues[0].text).startMs to 500L, 59_250L to 61_000L, 3_597_000L to 3_598_000L), earlier.cues.map { it.startMs to it.endMs })
        val dropped = Subtitles.shift(doc, -10_000)
        eq(2, dropped.cues.size); assertTrue(dropped.notes.any { it.contains("1 cue(s) dropped") })
        eq(doc, Subtitles.shift(doc, 0))
        eq(listOf(2000L to 7000L), Subtitles.rescale(doc, 2.0).cues.take(1).map { it.startMs to it.endMs })
    }

    @Test
    fun tolerantSrtInput() {
        val messy = "00:00:01.5 --> 00:00:02\nno index, dot, short fraction\n\n\n7\n\n8\n0:0:3,000 --> 0:0:4,000\nblank\n\nline after a blank line\n\n9\n00:00:09,000 --> 00:00:08,000\nends before it starts\n\n10\n00:00:10,000 --> 00:00:11,000\n\n"
        val doc = Subtitles.parse(messy, SubtitleFormat.SRT)
        eq(listOf(Cue(1500, 2000, "no index, dot, short fraction"), Cue(3000, 4000, "blank\nline after a blank line")), doc.cues)
    }

    @Test
    fun formatDetection() {
        eq(SubtitleFormat.SRT, Subtitles.detect(srt)); eq(SubtitleFormat.WEBVTT, Subtitles.detect("WEBVTT\n\n00:01.000 --> 00:02.000\nx"))
        eq(SubtitleFormat.ASS, Subtitles.detect("[Script Info]\nScriptType: v4.00+\n")); eq(SubtitleFormat.SSA, Subtitles.detect("[Script Info]\nScriptType: v4.00\n"))
        eq(SubtitleFormat.TTML, Subtitles.detect("<?xml version=\"1.0\"?>\n<tt xmlns=\"http://www.w3.org/ns/ttml\">")); eq(SubtitleFormat.LRC, Subtitles.detect("[ar:x]\n[00:01.00]a"))
        eq(SubtitleFormat.SBV, Subtitles.detect("0:00:01.000,0:00:03.000\nHello")); eq(null, Subtitles.detect("just some text\nwith lines"))
        var refused = false
        try { Subtitles.parse("plain text") } catch (e: SubtitleException) { refused = true }
        assertTrue(refused)
    }

    // ---------- encodings ----------
    private val arabic = "1\n00:00:01,000 --> 00:00:03,000\nمرحبا بكم في هذا الفيلم، نتمنى لكم مشاهدة ممتعة\n\n2\n00:00:04,000 --> 00:00:06,000\nلا أعرف ماذا أقول لك يا صديقي العزيز\n"
    private val russian = "1\n00:00:01,000 --> 00:00:03,000\nПривет, как у тебя дела сегодня? Всё хорошо, спасибо большое\n"
    private val greek = "1\n00:00:01,000 --> 00:00:03,000\nΚαλημέρα, τι κάνεις σήμερα; Είμαι πολύ καλά, ευχαριστώ\n"
    private val hebrew = "1\n00:00:01,000 --> 00:00:03,000\nשלום, מה שלומך היום? אני בסדר גמור, תודה רבה לך\n"
    private val french = "1\n00:00:01,000 --> 00:00:03,000\nÇa va très bien, merci beaucoup. Où est la bibliothèque, s'il vous plaît ?\n"
    private val turkish = "1\n00:00:01,000 --> 00:00:03,000\nGünaydın, bugün nasılsın? Çok iyiyim, teşekkür ederim. Işık yeşil oldu.\n"
    private val polish = "1\n00:00:01,000 --> 00:00:03,000\nDzień dobry, jak się masz? Dziękuję, wszystko w porządku. Żółć, źdźbło, łąka.\n"

    private fun check(text: String, charset: String, minConfidence: Double = 0.4) {
        val d = CharsetDetector.detect(text.toByteArray(Charset.forName(charset)))
        eq(Charset.forName(charset), d.charset)
        assertTrue(d.confidence >= minConfidence, "$charset confidence ${d.confidence}: ${d.reason}")
    }

    @Test
    fun byteOrderMarksUtf8Utf16AndAscii() {
        val bom8 = CharsetDetector.detect(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + arabic.toByteArray())
        eq(Charsets.UTF_8, bom8.charset); eq(3, bom8.bomLength); eq(1.0, bom8.confidence)
        eq(Charsets.UTF_16LE, CharsetDetector.detect(byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + arabic.toByteArray(Charsets.UTF_16LE)).charset)
        eq(Charsets.UTF_16BE, CharsetDetector.detect(byteArrayOf(0xFE.toByte(), 0xFF.toByte()) + arabic.toByteArray(Charsets.UTF_16BE)).charset)
        eq(Charsets.UTF_16LE, CharsetDetector.detect(french.toByteArray(Charsets.UTF_16LE)).charset)
        eq(Charsets.UTF_16BE, CharsetDetector.detect(french.toByteArray(Charsets.UTF_16BE)).charset)
        eq(Charsets.UTF_8, CharsetDetector.detect(arabic.toByteArray()).charset)
        eq(Charsets.UTF_8, CharsetDetector.detect("plain ascii".toByteArray()).charset)
        eq(Charsets.UTF_8, CharsetDetector.detect(ByteArray(0)).charset)
        eq(arabic, CharsetDetector.decode(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) + arabic.toByteArray()).first)
        eq(arabic, CharsetDetector.decode(byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + arabic.toByteArray(Charsets.UTF_16LE)).first)
    }

    @Test
    fun legacyCodePagesAreToldApart() {
        check(arabic, "windows-1256", 0.5); check(russian, "windows-1251", 0.5); check(greek, "windows-1253"); check(hebrew, "windows-1255")
        check(french, "windows-1252"); check(turkish, "windows-1254"); check(polish, "windows-1250")
        // a guess never claims certainty
        assertTrue(CharsetDetector.detect(arabic.toByteArray(Charset.forName("windows-1256"))).confidence <= 0.8)
    }

    @Test
    fun arabicWindows1256SrtConvertsToUtf8WebVttWithShift() {
        val r = Subtitles.convert(arabic.toByteArray(Charset.forName("windows-1256")), SubtitleFormat.WEBVTT, shiftMs = 1000)
        eq(Charset.forName("windows-1256"), r.detectedCharset); eq(SubtitleFormat.SRT, r.from); eq(2, r.cueCount)
        eq("WEBVTT\n\n00:00:02.000 --> 00:00:04.000\nمرحبا بكم في هذا الفيلم، نتمنى لكم مشاهدة ممتعة\n\n00:00:05.000 --> 00:00:07.000\nلا أعرف ماذا أقول لك يا صديقي العزيز\n\n", String(r.bytes(), Charsets.UTF_8))
        // the caller's charset wins over detection
        val forced = Subtitles.convert(russian.toByteArray(Charset.forName("windows-1251")), SubtitleFormat.SRT, charset = Charset.forName("windows-1251"))
        assertTrue(forced.text.contains("Привет"))
        val utf16 = Subtitles.convert(byteArrayOf(0xFF.toByte(), 0xFE.toByte()) + arabic.toByteArray(Charsets.UTF_16LE), SubtitleFormat.SBV)
        assertTrue(utf16.text.startsWith("0:00:01.000,0:00:03.000\nمرحبا"))
    }
}

class FrameAndSamiTest {
    @Test
    fun microDvdWithStatedFrameRateStylesAndLines() {
        val sub = "{1}{1}25.000\n{25}{75}Hello|{y:i}world\n{100}{150}/Italic line|plain\n{200}{}{c:\$0000FF}Open end\n{300}{350}Last\nnot a line\n"
        val doc = Subtitles.parse(sub)
        eq(SubtitleFormat.MICRODVD, doc.format); eq("25.0", doc.metadata["frameRate"])
        eq(listOf(Cue(1000, 3000, "Hello\n<i>world</i>"), Cue(4000, 6000, "<i>Italic line</i>\nplain"), Cue(8000, 12_000, "Open end"), Cue(12_000, 14_000, "Last")), doc.cues)
        assertTrue(doc.notes.any { it.contains("colour") }); assertTrue(doc.notes.any { it.contains("1 line(s)") })
        assertTrue(Subtitles.write(doc, SubtitleFormat.SRT).startsWith("1\n00:00:01,000 --> 00:00:03,000\nHello\n<i>world</i>\n"))
    }

    @Test
    fun microDvdWithoutFrameRateSaysTheTimingIsAssumed() {
        val doc = Subtitles.parse("{0}{24}One\n")
        eq(listOf(Cue(0, 1001, "One")), doc.cues); assertTrue(doc.notes.any { it.contains("23.976") })
        val given = Subtitles.parse("{0}{30}One\n", frameRate = 30.0)
        eq(1000L, given.cues.single().endMs); assertFalse(given.notes.any { it.contains("assumed") })
        val r = Subtitles.convert("{0}{50}x\n".toByteArray(), SubtitleFormat.WEBVTT, frameRate = 25.0)
        eq("WEBVTT\n\n00:00:00.000 --> 00:00:02.000\nx\n\n", r.text)
    }

    @Test
    fun samiCuesClearingSyncLanguagesAndEntities() {
        val smi = """
            <SAMI><HEAD><TITLE>Demo</TITLE>
            <STYLE TYPE="text/css"><!--
            P { margin-left: 8pt; }
            .ARCC { Name: Arabic; lang: ar-SA; }
            .ENCC { Name: English; lang: en-US; }
            --></STYLE></HEAD>
            <BODY>
            <SYNC Start=1000><P Class=ARCC>مرحبا<br>بكم
            <P Class=ENCC>Hello<br>there
            <SYNC Start=3000><P Class=ARCC>&nbsp;
            <SYNC Start=4000><P Class=ARCC><i>ثانٍ</i> &amp; <font color="red">أخير</font>
            <SYNC Start=6000><P Class=ARCC>&nbsp;
            </BODY></SAMI>
        """.trimIndent()
        val doc = Subtitles.parse(smi)
        eq(SubtitleFormat.SAMI, doc.format); eq("Demo", doc.metadata["title"]); eq("ar-SA", doc.metadata["language"])
        eq(listOf(Cue(1000, 3000, "مرحبا\nبكم"), Cue(4000, 6000, "<i>ثانٍ</i> & أخير")), doc.cues)
        assertTrue(doc.notes.any { it.contains("arcc") && it.contains("encc") })
        eq("WEBVTT\n\n00:00:01.000 --> 00:00:03.000\nمرحبا\nبكم\n\n00:00:04.000 --> 00:00:06.000\n<i>ثانٍ</i> &amp; أخير\n\n", Subtitles.write(doc, SubtitleFormat.WEBVTT))
        var refused = false
        try { Subtitles.write(doc, SubtitleFormat.SAMI) } catch (e: SubtitleException) { refused = true }
        assertTrue(refused)
    }

    @Test
    fun detectionOfTheNewFormats() {
        eq(SubtitleFormat.MICRODVD, Subtitles.detect("{1}{1}25\n{10}{20}x"))
        eq(SubtitleFormat.SAMI, Subtitles.detect("<SAMI>\n<BODY><SYNC Start=0>x"))
        // ASS override blocks inside SRT are not mistaken for MicroDVD
        eq(SubtitleFormat.SRT, Subtitles.detect("1\n00:00:01,000 --> 00:00:02,000\n{\\an8}x\n"))
    }
}
