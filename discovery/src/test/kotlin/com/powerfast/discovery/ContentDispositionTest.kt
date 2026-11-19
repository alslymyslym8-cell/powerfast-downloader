package com.powerfast.discovery

import com.powerfast.discovery.http.ContentDisposition
import com.powerfast.discovery.http.FileNames
import com.powerfast.discovery.http.MediaType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** RFC 6266 / RFC 8187 edge cases, including the test cases popularised by greenbytes' C-D test suite. */
class ContentDispositionTest {
    private fun p(s: String) = ContentDisposition.parse(s)!!

    @Test fun plainAttachment() {
        val c = p("attachment; filename=\"report.pdf\"")
        assertEquals("attachment", c.type); assertTrue(c.isAttachment)
        assertEquals("report.pdf", c.fileName); assertEquals("report.pdf", c.safeFileName); assertTrue(c.issues.isEmpty())
    }
    @Test fun inlineWithoutName() { val c = p("inline"); assertEquals("inline", c.type); assertNull(c.fileName) }
    @Test fun typeIsCaseInsensitive() = assertEquals("attachment", p("ATTACHMENT; filename=a.txt").type)
    @Test fun tokenValue() = assertEquals("foo.html", p("attachment; filename=foo.html").fileName)
    @Test fun quotedEscapes() = assertEquals("f\"oo\".html", p("attachment; filename=\"f\\\"oo\\\".html\"").fileName)
    @Test fun semicolonInsideQuotes() = assertEquals("a;b.txt", p("attachment; filename=\"a;b.txt\"").fileName)
    @Test fun paramNameCaseInsensitive() = assertEquals("x.zip", p("attachment; FILENAME=\"x.zip\"").fileName)
    @Test fun extraWhitespace() = assertEquals("x.zip", p("  attachment ;  filename =  \"x.zip\"  ").fileName)
    @Test fun extValueUtf8() {
        val c = p("attachment; filename*=UTF-8''%E2%82%AC%20rates.pdf")
        assertEquals("€ rates.pdf", c.fileName); assertEquals("€ rates.pdf", c.fileNameStar)
    }
    @Test fun extValueArabic() =
        assertEquals("تقرير.pdf", p("attachment; filename*=UTF-8''%D8%AA%D9%82%D8%B1%D9%8A%D8%B1.pdf").fileName)
    @Test fun extValueLatin1WithLanguage() = assertEquals("naïve.txt", p("attachment; filename*=iso-8859-1'en'na%EFve.txt").fileName)
    @Test fun extValueWinsOverPlain() {
        val c = p("attachment; filename=\"EURO rates.pdf\"; filename*=UTF-8''%E2%82%AC%20rates.pdf")
        assertEquals("€ rates.pdf", c.fileName); assertEquals("EURO rates.pdf", c.plainFileName)
    }
    @Test fun extValueWinsEvenWhenFirst() =
        assertEquals("€.txt", p("attachment; filename*=UTF-8''%E2%82%AC.txt; filename=\"fallback.txt\"").fileName)
    @Test fun brokenExtValueFallsBack() {
        val c = p("attachment; filename=\"ok.txt\"; filename*=UTF-8''%E2%82")
        assertEquals("ok.txt", c.fileName)
        assertTrue(c.issues.any { it.contains("fell back") })
    }
    @Test fun extValueBadEscape() {
        val c = p("attachment; filename*=UTF-8''a%ZZ.txt")
        assertNull(c.fileName); assertTrue(c.issues.any { it.contains("percent-escape") })
    }
    @Test fun extValueWithoutQuotesSyntax() = assertNull(p("attachment; filename*=a.txt").fileNameStar)
    @Test fun extValueUnknownCharset() = assertTrue(p("attachment; filename*=x-no-such-charset''a.txt").issues.any { it.contains("unsupported charset") })
    @Test fun extValueNotHex() = assertNull(p("attachment; filename*=UTF-8''%-1.txt").fileNameStar)
    @Test fun missingTypeIsLenient() {
        val c = p("filename=\"x.mp4\"")
        assertNull(c.type); assertEquals("x.mp4", c.fileName); assertTrue(c.issues.contains("missing disposition type"))
    }
    @Test fun duplicateParamFirstWins() {
        val c = p("attachment; filename=\"a.txt\"; filename=\"b.txt\"")
        assertEquals("a.txt", c.fileName); assertTrue(c.issues.any { it.contains("duplicate") })
    }
    @Test fun unterminatedQuote() {
        val c = p("attachment; filename=\"abc.txt")
        assertEquals("abc.txt", c.fileName); assertTrue(c.issues.any { it.contains("unterminated") })
    }
    @Test fun unquotedSpacesFlagged() {
        val c = p("attachment; filename=my file.txt")
        assertEquals("my file.txt", c.fileName); assertTrue(c.issues.any { it.contains("not a token") })
    }
    @Test fun percentInPlainNameIsNotDecoded() {
        val c = p("attachment; filename=\"a%20b.txt\"")
        assertEquals("a%20b.txt", c.fileName); assertTrue(c.issues.any { it.contains("percent-decode") })
    }
    @Test fun rawUtf8BytesInPlainName() {
        val latin1 = String("ملف.pdf".toByteArray(Charsets.UTF_8), Charsets.ISO_8859_1)
        val c = p("attachment; filename=\"$latin1\"")
        assertEquals("ملف.pdf", c.fileName); assertTrue(c.issues.any { it.contains("raw UTF-8") })
    }
    @Test fun pathTraversalIsStripped() {
        assertEquals("passwd", p("attachment; filename=\"../../etc/passwd\"").safeFileName)
        assertEquals("evil.exe", p("attachment; filename=\"C:\\\\Windows\\\\evil.exe\"").safeFileName)
        assertEquals("../../etc/passwd", p("attachment; filename=\"../../etc/passwd\"").fileName, "raw name kept for diagnostics")
    }
    @Test fun emptyAndGarbage() {
        assertNull(ContentDisposition.parse(null)); assertNull(ContentDisposition.parse("   "))
        val c = p("attachment; filename")
        assertNull(c.fileName); assertTrue(c.issues.any { it.contains("without value") })
        assertTrue(p("attachment; filename=\"a.txt\" junk").issues.any { it.contains("garbage") })
    }
    @Test fun otherParamsKept() = assertEquals("2026-01-01", p("attachment; filename=a; creation-date=2026-01-01").params["creation-date"])

    @Test fun sanitizeNames() {
        assertEquals("a_b_c_.txt", FileNames.sanitize("a<b>c?.txt"))
        assertEquals("file.txt", FileNames.sanitize("  ..file.txt. "))
        assertNull(FileNames.sanitize("..."))
        assertNull(FileNames.sanitize("/"))
        assertEquals("_CON.txt", FileNames.sanitize("CON.txt"))
        assertEquals("a_b", FileNames.sanitize("a\u0000b"))
        val long = "x".repeat(300) + ".mkv"
        val s = FileNames.sanitize(long)!!
        assertTrue(s.toByteArray().size <= 255); assertTrue(s.endsWith(".mkv"))
        val arabic = "ع".repeat(200) + ".pdf"
        assertTrue(FileNames.sanitize(arabic)!!.toByteArray(Charsets.UTF_8).size <= 255)
    }
    @Test fun extensions() {
        assertEquals("mp4", FileNames.extension("Video.MP4"))
        assertEquals("gz", FileNames.extension("a.tar.gz"))
        assertNull(FileNames.extension("README"))
        assertNull(FileNames.extension(".bashrc"))
        assertNull(FileNames.extension("a."))
        assertNull(FileNames.extension("a.this-is-not-an-extension-at-all"))
        assertEquals("فيديو.mp4", FileNames.lastSegment("/v/%D9%81%D9%8A%D8%AF%D9%8A%D9%88.mp4?x=1"))
        assertEquals("a+b.zip", FileNames.lastSegment("/a+b.zip"))
        assertNull(FileNames.lastSegment("/"))
    }
    @Test fun mediaTypes() {
        val m = MediaType.parse("Text/HTML; Charset=\"UTF-8\"; x=1")!!
        assertEquals("text/html", m.essence); assertEquals("text", m.type); assertEquals("html", m.subtype); assertEquals("UTF-8", m.charset)
        assertNull(MediaType.parse("garbage")); assertNull(MediaType.parse("")); assertNull(MediaType.parse("/x")); assertNull(MediaType.parse(null))
    }

    @Test fun pipelineUsesDispositionName() {
        val png = Fixtures.hex("89504E470D0A1A0A0000000D49484452")
        val id = Fixtures.identify(png, url = "https://example.org/download?id=7",
            headers = Fixtures.h("Content-Disposition" to "attachment; filename*=UTF-8''%D8%B5%D9%88%D8%B1%D8%A9.png"))
        assertEquals("png", id.formatId)
        assertEquals("صورة.png", id.suggestedFileName)
        assertTrue(id.conflicts.isEmpty())
        val wrong = Fixtures.identify(png, headers = Fixtures.h("Content-Disposition" to "attachment; filename=\"photo.jpg\""))
        assertEquals("photo.jpg.png", wrong.suggestedFileName)
        assertTrue(wrong.conflicts.any { it.type == ConflictType.CONTENT_DISPOSITION_MISMATCH })
        val none = Fixtures.identify(png)
        assertEquals("download.png", none.suggestedFileName)
        assertFalse(none.notes.any { it.startsWith("Content-Disposition") })
    }
}
