package com.powerfast.downloader.ui.add

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BatchPatternTest {
    @Test fun referencePatterns() {
        val root = "https://example.org/"
        assertEquals((1..120).map { root + "file" + it.toString().padStart(3, '0') + ".jpg" },
            BatchPattern.expand(root + "file[001-120].jpg", ""))
        assertEquals((1..9).map { root + "part" + it + ".rar" },
            BatchPattern.expand(root + "part*.rar", "1-9"))
        assertEquals(('a'..'f').map { root + "img" + it + ".png" },
            BatchPattern.expand(root + "img[a-f].png", ""))
        assertNull(BatchPattern.expand(root + "file[10-1].jpg", ""))
    }

    @Test fun invalidOrUnboundedRequests() {
        assertNull(BatchPattern.expand("ftp://example.org/img[a-b]", ""))
        assertNull(BatchPattern.expand("https://example.org/[1-10001]", ""))
        assertNull(BatchPattern.expand("https://example.org/[A-z]", ""))
        assertNull(BatchPattern.expand("https://example.org/a", "a-z"))
    }
}
