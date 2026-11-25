package com.powerfast.downloads

import com.powerfast.downloads.storage.TreePublish
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TreePublishPathTest {
    @Test fun keepsFoldersAndDropsTraversal() {
        assertEquals("Album/CD1/track.flac", TreePublish.cleanRelativePath("Album/CD1/track.flac"))
        assertEquals("etc/passwd", TreePublish.cleanRelativePath("../../etc/passwd"))
        assertEquals("a/b.txt", TreePublish.cleanRelativePath("a\\.\\b.txt"))
        assertEquals("a/b.txt", TreePublish.cleanRelativePath("/a//b.txt"))
    }

    @Test fun emptyPathGetsTheFallbackName() {
        val name = TreePublish.cleanRelativePath("../..")
        assertFalse(name.isEmpty())
        assertFalse(name.contains('/'))
        assertFalse(name.contains(".."))
    }
}
