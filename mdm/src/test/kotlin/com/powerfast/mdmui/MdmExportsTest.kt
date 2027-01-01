package com.powerfast.mdmui

import com.powerfast.mdm.MdmFile
import com.powerfast.mdm.MdmSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.IOException

/** Finished MDM downloads on their way to the public folder, with real files. */
class MdmExportsTest {
    private val dir = tempDir()
    private val root = File(dir, "private").apply { mkdirs() }
    private val public = File(dir, "public").apply { mkdirs() }
    private var saved: String? = null
    private var time = 0L
    private var failAt: String? = null
    private var free = -1L
    private var keep = false

    private val target = object : MdmPublicFolder {
        override fun copy(source: File, relativePath: String): String {
            if (relativePath == failAt) throw IOException("disk full")
            return source.copyTo(File(public, relativePath).also { it.parentFile.mkdirs() }).path
        }
        override fun delete(address: String) { File(address).delete() }
        override fun freeBytes() = free
    }

    private fun exports() = MdmExports(root, target, { saved }, { saved = it }, { keep }, { time }, sleep = {})
    private fun file(path: String, text: String = path) = File(root, path).apply { parentFile.mkdirs(); writeText(text) }
    private fun list(vararg f: Pair<Long, MdmFile>) = MdmSnapshot(emptyList(), 0, emptyList(), emptyList(), null, mapOf(*f))
    private fun publicFiles() = public.walkTopDown().filter { it.isFile }.map { it.relativeTo(public).invariantSeparatorsPath }.toList().sorted()

    @Test
    fun `a finished file is moved once and stays noted after a restart`() {
        val f = file("Programs/a b.bin")
        val s = list(1L to MdmFile(f.path, null, 5))
        exports().work(s)
        assertEquals(listOf("Programs/a b.bin"), publicFiles())
        assertEquals("Programs/a b.bin", File(public, "Programs/a b.bin").readText())
        assertFalse(f.exists())
        assertTrue(root.exists())
        assertFalse(File(root, "Programs").exists())
        val again = exports()
        assertEquals(listOf(File(public, "Programs/a b.bin").path), again.exported.value[1L]?.addresses)
        file("Programs/a b.bin", "other") // not this download's any more
        again.work(s)
        assertEquals("Programs/a b.bin", File(public, "Programs/a b.bin").readText())
    }

    @Test
    fun `a video takes its subtitles along and leaves other files`() {
        val f = file("Videos/clip.mp4")
        file("Videos/clip.en.srt"); file("Videos/clip.zip"); file("Videos/clip2.srt")
        exports().work(list(1L to MdmFile(f.path, "video", 5)))
        assertEquals(listOf("Videos/clip.en.srt", "Videos/clip.mp4"), publicFiles())
        assertTrue(File(root, "Videos/clip.zip").exists())
    }

    @Test
    fun `a torrent is copied with its folders and its files stay for seeding`() {
        val a = file("Show/1/a.mkv"); file("Show/b.txt")
        exports().work(list(1L to MdmFile(File(root, "Show").path, "torrent", 5)))
        assertEquals(listOf("Show/1/a.mkv", "Show/b.txt"), publicFiles())
        assertTrue(a.exists())
    }

    @Test
    fun `the whole folder, a shared folder and a place outside are never taken`() {
        val f = file("Videos/a.mp4")
        val outside = File(dir, "secret.txt").apply { writeText("x") }
        exports().work(list(1L to MdmFile(root.path, "torrent", 1), 2L to MdmFile(File(root, "Videos").path, "gallery", 1),
            3L to MdmFile(outside.path, null, 1), 4L to MdmFile("${root.path}/../secret.txt", null, 1), 5L to MdmFile(f.path, "video", 1)))
        assertEquals(listOf("Videos/a.mp4"), publicFiles())
        assertTrue(outside.exists())
    }

    @Test
    fun `a failed copy leaves no half result, keeps the original and is tried again later`() {
        file("G/1.jpg"); file("G/2.jpg")
        val s = list(1L to MdmFile(File(root, "G").path, "gallery", 5))
        val e = exports()
        failAt = "G/2.jpg"
        e.work(s)
        assertEquals(emptyList<String>(), publicFiles())
        assertEquals(setOf(1L), e.failed.value)
        assertTrue(File(root, "G/1.jpg").exists())
        failAt = null
        e.work(s)
        assertEquals("not before the delay", emptyList<String>(), publicFiles())
        time += 5 * 60_000
        e.work(s)
        assertEquals(listOf("G/1.jpg", "G/2.jpg"), publicFiles())
        assertEquals(emptySet<Long>(), e.failed.value)
        assertFalse(File(root, "G").exists())
    }

    @Test
    fun `no copy is started without the space for it`() {
        val f = file("a.bin")
        free = 1000
        val e = exports()
        e.work(list(1L to MdmFile(f.path, null, 5)))
        assertEquals(setOf(1L), e.failed.value)
        assertTrue(f.exists())
    }

    @Test
    fun `while other devices may ask for files the original stays`() {
        val f = file("a.bin")
        keep = true
        exports().work(list(1L to MdmFile(f.path, null, 5)))
        assertTrue(f.exists())
        assertEquals(listOf("a.bin"), publicFiles())
    }

    @Test
    fun `delete takes the public copy, remove leaves it`() {
        val a = file("a.bin"); val b = file("b.bin")
        val e = exports()
        e.work(list(1L to MdmFile(a.path, null, 5), 2L to MdmFile(b.path, null, 5)))
        e.forget(listOf(1L), deleteFiles = true)
        e.forget(listOf(2L), deleteFiles = false)
        assertEquals(listOf("b.bin"), publicFiles())
        assertEquals(emptyMap<Long, MdmExport>(), e.exported.value)
    }

    @Test
    fun `the noted list survives names with spaces, lines and Arabic`() {
        val m = mapOf(1L to MdmExport(5, listOf("/a b/ملف\n1.mp4", "content://x/1")), 2L to MdmExport(0, emptyList()))
        assertEquals(m, MdmExports.decode(MdmExports.encode(m)))
        assertEquals(emptyMap<Long, MdmExport>(), MdmExports.decode("rubbish\n1"))
    }
}
