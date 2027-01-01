package com.powerfast.downloader.ui.list

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class DuplicateFilesTest {
    @Test
    fun countsOnlyDistinctVerifiedCopiesAndRanksLargestSavingsFirst() = runBlocking {
        val bodies = listOf("ab", "ab", "cd", "abcd", "abcd", "abcd", "single", "ab")
        val files = bodies.mapIndexed { index, text ->
            LibraryFile(index.toLong(), "file-$index", text.length.toLong())
        }
        val progress = mutableListOf<Pair<Int, Int>>()
        val report = findDuplicates(
            files,
            resolve = { if (it == 7L) "0" else it.toString() },
            progress = { index, total -> progress.add(index to total) },
        ) { bodies[it.toInt()].byteInputStream() }
        assertEquals(10L, report.extraBytes)
        assertEquals(listOf(3, 2), report.groups.map { it.size })
        assertEquals((1..7).map { it to 7 }, progress)
        assertEquals(0, report.skipped)
    }
}
