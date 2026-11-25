package com.powerfast.updater

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

class DownloaderTest {
    private val data = ByteArray(300_000) { (it * 31 + it / 7).toByte() }
    private val url = "https://example.org/pf.apk"
    private val mirror = "https://mirror.example.org/pf.apk"

    private fun request(dir: File, urls: List<String> = listOf(url), size: Long = data.size.toLong()) =
        ApkDownloadRequest(urls, File(dir, "update-5.apk"), File(dir, "update-5.apk.part"), size, Fingerprints.sha256(data), 5, false)

    @Test fun resumePlan() {
        assertEquals(ResumePlan.Action.StartFresh, ResumePlan.plan(0, 100))
        assertEquals(ResumePlan.Action.Resume(40), ResumePlan.plan(40, 100))
        assertEquals(ResumePlan.Action.AlreadyComplete, ResumePlan.plan(100, 100))
        assertEquals("a part longer than the release is useless", ResumePlan.Action.StartFresh, ResumePlan.plan(101, 100))
        assertTrue(ResumePlan.contentRangeStartsAt("bytes 40-99/100", 40))
        assertTrue(ResumePlan.contentRangeStartsAt("bytes 40-99/*", 40))
        assertFalse(ResumePlan.contentRangeStartsAt("bytes 0-99/100", 40))
        assertFalse(ResumePlan.contentRangeStartsAt(null, 40))
        assertFalse(ResumePlan.contentRangeStartsAt("nonsense", 40))
    }

    @Test fun freshDownload() = runBlocking {
        val f = FakeFetcher().apply { bodies[url] = data }
        val req = request(tempDir())
        var lastProgress = 0L
        ResumingHttpDownloader(f).download(req) { d, t -> lastProgress = d; assertEquals(data.size.toLong(), t) }
        assertArrayEquals(data, req.target.readBytes())
        assertFalse(req.partFile.exists())
        assertEquals(data.size.toLong(), lastProgress)
        assertFalse(f.requests.single().second.containsKey("Range"))
    }

    @Test fun resumesAPartialFileAfterAnInterruptedTransfer() = runBlocking {
        val f = FakeFetcher().apply { bodies[url] = data; breakAfterBytes = 100_000 }
        val req = request(tempDir())
        val dl = ResumingHttpDownloader(f)
        try {
            dl.download(req) { _, _ -> }
            fail("the first attempt is cut")
        } catch (e: DownloadException) {
            assertEquals(UpdateError.DOWNLOAD_FAILED, e.error)
        }
        assertEquals(100_000L, req.partFile.length())
        assertFalse(req.target.exists())
        var first = -1L
        dl.download(req) { d, _ -> if (first < 0) first = d }
        assertEquals("progress starts at the resume point", 100_000L, first)
        assertEquals("bytes=100000-", f.requests.last().second["Range"])
        assertArrayEquals(data, req.target.readBytes())
    }

    @Test fun serverWithoutRangeSupportRestartsFromZero() = runBlocking {
        val f = FakeFetcher().apply { bodies[url] = data; ignoreRange = true }
        val req = request(tempDir())
        req.partFile.writeBytes(ByteArray(5000) { 9 }) // stale bytes that must not survive
        ResumingHttpDownloader(f).download(req) { _, _ -> }
        assertArrayEquals(data, req.target.readBytes())
    }

    @Test fun completePartIsNotFetchedAgainAndOversizedPartIsDropped() = runBlocking {
        val f = FakeFetcher().apply { bodies[url] = data }
        val req = request(tempDir())
        req.partFile.writeBytes(data)
        ResumingHttpDownloader(f).download(req) { _, _ -> }
        assertTrue(f.requests.isEmpty())
        assertArrayEquals(data, req.target.readBytes())

        val req2 = request(tempDir())
        req2.partFile.writeBytes(data + ByteArray(10))
        ResumingHttpDownloader(f).download(req2) { _, _ -> }
        assertArrayEquals(data, req2.target.readBytes())
    }

    @Test fun fallsBackToTheMirror() = runBlocking {
        val f = FakeFetcher().apply { failing.add(url); bodies[mirror] = data }
        val req = request(tempDir(), listOf(url, mirror))
        ResumingHttpDownloader(f).download(req) { _, _ -> }
        assertArrayEquals(data, req.target.readBytes())
    }

    @Test fun failuresAreReported() = runBlocking {
        val notFound = FakeFetcher()
        try {
            ResumingHttpDownloader(notFound).download(request(tempDir())) { _, _ -> }
            fail()
        } catch (e: DownloadException) {
            assertEquals(UpdateError.DOWNLOAD_FAILED, e.error)
        }
        // A body longer than the manifest size is refused and nothing is kept.
        val f = FakeFetcher().apply { bodies[url] = data }
        val req = request(tempDir(), size = 1000)
        try {
            ResumingHttpDownloader(f).download(req) { _, _ -> }
            fail()
        } catch (e: DownloadException) {
            assertEquals(UpdateError.SIZE_MISMATCH, e.error)
        }
        assertFalse(req.target.exists())
        assertEquals(0L, req.partFile.length())
        // Plain http is never fetched.
        val plain = FakeFetcher().apply { bodies["http://example.org/pf.apk"] = data }
        try {
            ResumingHttpDownloader(plain).download(request(tempDir(), listOf("http://example.org/pf.apk"))) { _, _ -> }
            fail()
        } catch (e: DownloadException) {
            assertTrue(plain.requests.isEmpty())
        }
    }
}
