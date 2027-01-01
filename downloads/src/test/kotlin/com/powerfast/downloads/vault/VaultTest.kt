package com.powerfast.downloads.vault

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class VaultTest {
    @get:Rule val tmp = TemporaryFolder()

    private class Mem : VaultStore {
        val m = HashMap<String, String>()
        override fun get(key: String) = m[key]
        override fun put(values: Map<String, String?>) = values.forEach { (k, v) -> if (v == null) m.remove(k) else m[k] = v }
    }

    private var now = 1_000_000L
    private val store = Mem()
    private fun lock() = VaultLock(store, { now }, rounds = 10)

    @Test fun onlyTheRightPasswordOpens() {
        val l = lock()
        assertFalse(l.isSet)
        l.create("كلمة 1234")
        assertTrue(lock().isSet)
        assertEquals(VaultLock.Result.Wrong, l.check("كلمة 1235"))
        assertEquals(VaultLock.Result.Ok, lock().check("كلمة 1234"))
        assertFalse("the password itself is never stored", store.m.values.any { "1234" in it })
    }

    @Test fun aSecondPasswordCannotReplaceTheFirst() {
        lock().create("first")
        try { lock().create("second"); fail() } catch (_: IllegalStateException) {}
        assertEquals(VaultLock.Result.Ok, lock().check("first"))
    }

    @Test fun shortPasswordsAreRefused() {
        try { lock().create("abc"); fail() } catch (_: IllegalArgumentException) {}
        assertFalse(lock().isSet)
    }

    @Test fun wrongTriesCostTimeAlsoAfterARestart() {
        lock().create("right")
        repeat(4) { assertEquals(VaultLock.Result.Wrong, lock().check("bad!")) }
        assertEquals(VaultLock.Result.Wait(30), lock().check("bad!"))
        assertEquals("the right password must wait too", VaultLock.Result.Wait(30), lock().check("right"))
        now += 30_000
        assertEquals(VaultLock.Result.Wait(60), lock().check("bad!"))
        now += 60_000
        assertEquals(VaultLock.Result.Ok, lock().check("right"))
        assertEquals("a right password starts the count again", VaultLock.Result.Wrong, lock().check("bad!"))
        assertEquals(3_600_000L, VaultLock.waitAfter(1000))
    }

    @Test fun aClockSetBackNeverWaitsLongerThanAnHour() {
        lock().create("right")
        repeat(5) { lock().check("bad!") }
        now -= 10L * 365 * 86_400_000
        assertEquals(3_600L, lock().waitSeconds())
    }

    @Test fun changeNeedsTheOldPassword() {
        lock().create("old1")
        assertEquals(VaultLock.Result.Wrong, lock().change("nope", "new1"))
        assertEquals(VaultLock.Result.Ok, lock().change("old1", "new1"))
        assertEquals(VaultLock.Result.Wrong, lock().check("old1"))
        assertEquals(VaultLock.Result.Ok, lock().check("new1"))
        lock().clear()
        assertFalse(lock().isSet)
    }

    private fun files() = VaultFiles(File(tmp.root, "v"))

    @Test fun movedFileKeepsItsNameOnlyInTheNote() {
        val src = tmp.newFile("x.part").apply { writeText("hello") }
        files().moveIn("pv-1", src, "صورة secret.jpg", "image/jpeg", now = 5)
        assertFalse(src.exists())
        assertTrue(files().has("pv-1"))
        assertEquals(listOf(PrivateFile("pv-1", "صورة secret.jpg", "image/jpeg", 5, 5)), files().list())
        assertFalse(File(tmp.root, "v").list()!!.any { "secret" in it })
        files().remove("pv-1")
        assertEquals(0, File(tmp.root, "v").list()!!.size)
    }

    @Test fun aShortCopyLeavesNothing() {
        try { files().copyFrom("pv-2", "abc".byteInputStream(), "a", "b", expected = 10); fail() } catch (_: IOException) {}
        assertEquals(0, File(tmp.root, "v").list()!!.size)
        assertEquals(3L, files().copyFrom("pv-2", "abc".byteInputStream(), "a", "b", expected = 3))
        assertArrayEquals("abc".toByteArray(), files().file("pv-2").readBytes())
    }

    @Test fun whatAKilledCopyLeftIsSweptAndTheRestStays() {
        files().copyFrom("pv-3", "abc".byteInputStream(), "a", "b")
        val dir = File(tmp.root, "v")
        listOf("pv-4.meta", "pv-5.part", "pv-6.meta.tmp").forEach { File(dir, it).writeText("x") }
        assertEquals(listOf("pv-3"), files().list().map { it.id })
        files().sweep()
        assertEquals(setOf("pv-3.bin", "pv-3.meta"), dir.list()!!.toSet())
        files().clear()
        assertEquals(emptyList<PrivateFile>(), files().list())
    }

    @Test fun anIdCannotLeaveTheFolder() {
        for (bad in listOf("../x", "a/b", "", "A.b")) try { files().file(bad); fail(bad) } catch (_: IllegalArgumentException) {}
        val id = PrivateId.new()
        assertTrue(PrivateId.isPrivate(id))
        assertFalse(PrivateId.isPrivate("0f8c-pv-1"))
        files().file(id)
    }
}
