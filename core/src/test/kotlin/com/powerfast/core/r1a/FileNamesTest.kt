package com.powerfast.core.r1a

import com.powerfast.core.util.FileNames
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.nio.charset.StandardCharsets

class FileNamesTest {
    @Test
    fun cleanNamePreservesRealExtension() {
        assertEquals("My File.pdf", FileNames.cleaned("My%20File.pdf"))
        assertEquals("video.mp4", FileNames.cleaned("video.mp4?utm_source=x&fbclid=y"))
        assertEquals("archive.zip", FileNames.cleaned("archive.zip.zip"))
        assertEquals("photo.jpg.exe", FileNames.cleaned("photo.jpg.exe"))
        assertEquals("report.tar.gz", FileNames.cleaned("report.tar.gz"))
    }

    @Test
    fun pathTraversalIsContained() {
        assertEquals("passwd", FileNames.sanitize("../../etc/passwd"))
        assertEquals("evil.txt", FileNames.sanitize("..\\..\\windows\\evil.txt"))
        assertEquals(FileNames.FALLBACK, FileNames.sanitize(".."))
        assertEquals(FileNames.FALLBACK, FileNames.sanitize("."))
        assertEquals(FileNames.FALLBACK, FileNames.sanitize("   "))
        assertEquals(FileNames.FALLBACK, FileNames.sanitize("dir/"))
        assertEquals(FileNames.FALLBACK, FileNames.sanitize(null))
        assertEquals("bashrc", FileNames.sanitize(".bashrc"))
        for (bad in listOf("a/../b", "/abs/path.bin", "c:\\x\\y.zip", "x/./.././y.iso")) {
            val s = FileNames.sanitize(bad)
            assertFalse(s.contains('/') || s.contains('\\') || s == ".." || s.startsWith("."), "$bad -> $s")
        }
    }

    @Test
    fun reservedControlAndBidiCharactersAreRemoved() {
        assertEquals("a_b_c_.txt", FileNames.sanitize("a<b>c?.txt"))
        assertEquals("x_y.bin", FileNames.sanitize("x\u0000y.bin"))
        // U+202E (right-to-left override) would display "invoice\u202Efdp.exe" as "invoiceexe.pdf".
        assertEquals("invoicefdp.exe", FileNames.sanitize("invoice\u202Efdp.exe"))
        assertEquals("name", FileNames.sanitize("name. . "))
    }

    @Test
    fun arabicAndEmojiNamesSurvive() {
        assertEquals("كتاب الرياضيات.pdf", FileNames.sanitize("كتاب الرياضيات.pdf"))
        assertEquals("🎵 song.mp3", FileNames.sanitize("🎵 song.mp3"))
    }

    @Test
    fun longNamesAreTruncatedKeepingExtension() {
        val long = "ب".repeat(300) + ".mkv"
        val s = FileNames.sanitize(long)
        assertTrue(s.toByteArray(StandardCharsets.UTF_8).size <= 240)
        assertTrue(s.endsWith(".mkv"))
    }

    @Test
    fun contentDisposition() {
        assertEquals("a b.txt", FileNames.fromContentDisposition("attachment; filename=\"a b.txt\""))
        assertEquals("plain.zip", FileNames.fromContentDisposition("attachment; filename=plain.zip"))
        assertEquals("€ rates.pdf", FileNames.fromContentDisposition("attachment; filename=\"fallback.pdf\"; filename*=UTF-8''%E2%82%AC%20rates.pdf"))
        assertEquals("€ rates.pdf", FileNames.fromContentDisposition("attachment; filename*=utf-8''%e2%82%ac%20rates.pdf; filename=\"fallback.pdf\""))
        assertEquals("ملف.zip", FileNames.fromContentDisposition("attachment; filename*=UTF-8'ar'%D9%85%D9%84%D9%81.zip"))
        assertEquals("q\"uote.txt", FileNames.fromContentDisposition("attachment; filename=\"q\\\"uote.txt\""))
        assertEquals("iso-\u00e4.txt", FileNames.fromContentDisposition("attachment; filename*=ISO-8859-1''iso-%E4.txt"))
        assertEquals("x.bin", FileNames.fromContentDisposition("ATTACHMENT; FILENAME = \"x.bin\" ; size=10"))
        assertNull(FileNames.fromContentDisposition("inline"))
        assertNull(FileNames.fromContentDisposition(null))
        // Traversal from a header is contained by sanitize.
        assertEquals("passwd", FileNames.sanitize(FileNames.fromContentDisposition("attachment; filename=\"../../etc/passwd\"")))
    }

    @Test
    fun nameFromUrl() {
        assertEquals("file.iso", FileNames.fromUrl("https://h.example/a/b/file.iso?token=1#frag"))
        assertEquals("a b+c.txt", FileNames.fromUrl("https://h.example/dir/a%20b+c.txt"))
        assertEquals("dir", FileNames.fromUrl("https://h.example/dir/"))
        assertNull(FileNames.fromUrl("https://h.example/"))
        assertNull(FileNames.fromUrl("https://h.example"))
        assertEquals("100%", FileNames.fromUrl("https://h.example/100%"))
        assertEquals("ملف.zip", FileNames.fromUrl("https://h.example/%D9%85%D9%84%D9%81.zip"))
    }

    @Test
    fun duplicatesGetNumberedSuffix() {
        val taken = mutableSetOf("a.txt", "a (1).txt", "noext")
        assertEquals("a (2).txt", FileNames.deduplicate("a.txt") { it in taken })
        assertEquals("b.txt", FileNames.deduplicate("b.txt") { it in taken })
        assertEquals("noext (1)", FileNames.deduplicate("noext") { it in taken })
        assertEquals("archive.tar (1).gz", FileNames.deduplicate("archive.tar.gz") { it == "archive.tar.gz" })
    }

    @Test
    fun extensionAddedOnlyWhenMissing() {
        assertEquals("file.pdf", FileNames.withExtension("file", "pdf"))
        assertEquals("file.zip", FileNames.withExtension("file.zip", "pdf"))
        assertEquals("file", FileNames.withExtension("file", null))
    }
}
