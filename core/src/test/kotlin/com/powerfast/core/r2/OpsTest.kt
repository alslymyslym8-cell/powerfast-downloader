package com.powerfast.core.r2

import com.powerfast.core.r2.ops.ForeignPartial
import com.powerfast.core.r2.ops.SessionBackups
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class OpsTest {
    @Test
    fun sessionBackupsRotate(@TempDir dir: File) {
        assertEquals("session-20240101-000000.json", SessionBackups.name(1704067200000L))
        assertTrue(SessionBackups.isBackup("session-20240101-000000.json")); assertFalse(SessionBackups.isBackup("session.json")); assertFalse(SessionBackups.isBackup("../session-20240101-000000.json"))
        assertTrue(SessionBackups.due(0, 3_600_000, 60, true)); assertFalse(SessionBackups.due(0, 3_500_000, 60, true)); assertFalse(SessionBackups.due(0, 3_600_000, 60, false)); assertFalse(SessionBackups.due(0, Long.MAX_VALUE, 0, true))
        val sub = File(dir, "backups")
        assertNull(SessionBackups.newest(sub))
        File(dir, "keep.txt").writeText("x")
        for (i in 0 until 7) SessionBackups.write(sub, "{\"n\":$i}", 1704067200000L + i * 60_000L, keep = 3)
        File(sub, "other.txt").writeText("x")
        val names = sub.list()!!.sorted()
        assertEquals(listOf("other.txt", "session-20240101-000400.json", "session-20240101-000500.json", "session-20240101-000600.json"), names)
        assertEquals("{\"n\":6}", SessionBackups.newest(sub)!!.readText())
        File(sub, "session-20240101-000700.json").writeText("") // an empty (torn) file is never chosen
        assertEquals("session-20240101-000600.json", SessionBackups.newest(sub)!!.name)
        assertEquals(listOf("session-20240101-000400.json"), SessionBackups.toDelete(names + "session-20240101-000700.json", 3))
    }

    @Test
    fun foreignPartialFiles() {
        fun i(existing: Long, remote: Long? = 1000, range: Boolean = true, journal: Boolean = false, cont: Boolean = false, over: Boolean = false, rename: Boolean = true) =
            ForeignPartial.Input(existing, remote, range, journal, cont, over, rename)
        assertEquals(ForeignPartial.Decision.RESUME_FROM_END, ForeignPartial.decide(i(500, journal = true)))
        assertEquals(ForeignPartial.Decision.START_OVER, ForeignPartial.decide(i(0)))
        assertEquals(ForeignPartial.Decision.RESUME_FROM_END, ForeignPartial.decide(i(500, cont = true)))
        assertEquals(ForeignPartial.Decision.RENAME_NEW, ForeignPartial.decide(i(500, cont = true, range = false)))
        assertEquals(ForeignPartial.Decision.RENAME_NEW, ForeignPartial.decide(i(1000, cont = true))) // already as long as the remote file: not a partial
        assertEquals(ForeignPartial.Decision.RENAME_NEW, ForeignPartial.decide(i(500, remote = null, cont = true)))
        assertEquals(ForeignPartial.Decision.START_OVER, ForeignPartial.decide(i(500, over = true)))
        assertEquals(ForeignPartial.Decision.FAIL_EXISTS, ForeignPartial.decide(i(500, rename = false)))
        assertEquals(0L, ForeignPartial.resumeOffset(1000)); assertEquals(933_888L, ForeignPartial.resumeOffset(1_000_000)); assertEquals(0L, ForeignPartial.resumeOffset(1_000_000) % 4096)
        assertTrue(ForeignPartial.removeControlFile(ForeignPartial.Decision.START_OVER, false)); assertTrue(ForeignPartial.removeControlFile(ForeignPartial.Decision.RESUME_FROM_END, true)); assertFalse(ForeignPartial.removeControlFile(ForeignPartial.Decision.RESUME_FROM_END, false))
    }
}
