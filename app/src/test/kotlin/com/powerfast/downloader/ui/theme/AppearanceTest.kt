package com.powerfast.downloader.ui.theme

import androidx.compose.ui.graphics.Color
import com.powerfast.downloader.ui.common.Fmt
import org.junit.Assert.*
import org.junit.Test

class AppearanceTest {
    @Test fun transparentAndLowContrastCustomColoursTriggerTheWarning() {
        assertEquals(21f, contrast(Color.Black, Color.White), 0.01f)
        assertEquals(1f, contrast(Color.Transparent, Color.White), 0.01f)
        assertTrue(contrast(Color(0xFFB0B0B0), Color.White) < 4.5f)
        assertTrue(contrast(Color(0xFF222222), Color.White) >= 4.5f)
    }

    @Test fun numeralChoiceChangesCountsAndSizesWithoutChangingFileNameContent() {
        val previous = Fmt.easternDigits
        try {
            Fmt.easternDigits = true
            assertEquals("٢٠٤٨", Fmt.num(2048L))
            assertEquals("٢ KB", Fmt.bytes(2048L))
            assertTrue(Fmt.isolate("file123.zip").contains("file123.zip"))
            Fmt.easternDigits = false
            assertEquals("2048", Fmt.num(2048L))
            assertEquals("2 KB", Fmt.bytes(2048L))
        } finally {
            Fmt.easternDigits = previous
        }
    }
}
