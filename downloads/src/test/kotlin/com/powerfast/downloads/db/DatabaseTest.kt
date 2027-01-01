package com.powerfast.downloads.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.powerfast.core.journal.BlockHash
import com.powerfast.core.journal.JournalState
import com.powerfast.core.journal.QueueSnapshot
import com.powerfast.core.journal.SegmentRecord
import com.powerfast.core.journal.SnapshotTask
import com.powerfast.downloads.Mapping
import com.powerfast.downloads.ops.Backup
import com.powerfast.downloads.ops.Reports
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.HostRule
import com.powerfast.model.NamedProxy
import com.powerfast.model.Settings
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.concurrent.Callable
import java.util.concurrent.Executors

/**
 * R1a increment 2, :downloads on the JVM (Robolectric, real SQLite): migration v1 → v2 from the exported
 * schema, DAO behaviour (sources, block ledger, event ring), corruption recovery (AR-10), export redaction.
 * Room refuses DAO calls on the main thread, so database work runs on [bg].
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DatabaseTest {
    private lateinit var ctx: Context
    private val pool = Executors.newSingleThreadExecutor()

    private fun <T> bg(f: () -> T): T = pool.submit(Callable { f() }).get()

    @Before
    fun setUp() {
        ctx = ApplicationProvider.getApplicationContext()
    }

    @After
    fun tearDown() {
        pool.shutdownNow()
    }

    /** Creates a v1 main.db exactly as the committed schema 1.json describes it. */
    private fun createV1(name: String) {
        val schema = JSONObject(File("schemas/com.powerfast.downloads.db.DownloadsDatabase/1.json").readText()).getJSONObject("database")
        val file = ctx.getDatabasePath(name)
        file.parentFile!!.mkdirs()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        val entities = schema.getJSONArray("entities")
        for (i in 0 until entities.length()) {
            val e = entities.getJSONObject(i)
            val table = e.getString("tableName")
            db.execSQL(e.getString("createSql").replace("\${TABLE_NAME}", table))
            val idx = e.optJSONArray("indices") ?: continue
            for (j in 0 until idx.length()) db.execSQL(idx.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table))
        }
        val setup = schema.getJSONArray("setupQueries")
        for (i in 0 until setup.length()) db.execSQL(setup.getString(i))
        db.execSQL(
            "INSERT INTO task (id, publicId, kind, state, queuePosition, priority, displayName, nameFromUser, destinationLabel, storageBackend, url, " +
                "doneBytes, resumable, probed, dataComplete, validator, journalSeq, journalComplete, networkPolicy, maxConnections, hashState, createdAt, " +
                "retryCount, origin, totalBytes) VALUES (7, 'abcd', 'HTTP', 'RUNNING', 0, 0, 'f.bin', 0, 'Download/PowerFast', 'MEDIASTORE', " +
                "'https://a.example/f.bin', 1000, 1, 1, 0, '\"e1\"', 3, 0, 'ANY', 8, 'NONE', 1, 0, 'USER', 4096)",
        )
        db.execSQL("INSERT INTO segment (taskId, idx, startOffset, endOffset, committedOffset, tailCrc, updatedAt) VALUES (7, 0, 0, 4096, 1000, 123, 1)")
        db.execSQL(
            "INSERT INTO settings (id, defaultConnections, maxParallelDownloads, networkRule, autoRetry, retryBudgetMinutes, clipboardOnOpen, language, " +
                "theme, dynamicColor, destinationLabel) VALUES (1, 6, 2, 'WIFI_ONLY', 1, 34, 1, 'ar', 'dark', 0, 'Download/PowerFast')",
        )
        db.version = 1
        db.close()
    }

    @Test
    fun migrationOneToTwoKeepsDataAndValidates() {
        createV1("mig.db")
        val db = DownloadsDatabase.builder(ctx, "mig.db").build()
        bg {
            // Opening runs MIGRATION_1_2; Room then validates every table against the v2 entities (throws if not equal).
            val t = db.tasks().get(7)!!
            assertEquals("abcd", t.publicId)
            assertEquals(1000L, t.doneBytes)
            assertEquals("\"e1\"", t.validator)
            assertEquals(1L shl 20, t.blockSize)
            assertEquals(0, t.sizeRechecks)
            assertNull(t.waitReason)
            assertEquals(1, db.tasks().segments(7).size)
            val src = db.tasks().sources(7)
            assertEquals(1, src.size)
            assertEquals("https://a.example/f.bin", src[0].url)
            assertEquals(0, src[0].mirrorRank)
            assertEquals("\"e1\"", src[0].validatorValue)
            val s = db.settings().get()!!
            assertEquals(6, s.defaultConnections)
            assertEquals("ASK", s.duplicatePolicy)
            assertEquals("RENAME", s.fileExistsPolicy)
            assertEquals(200L shl 20, s.lowSpaceBytes)
            assertTrue(s.exactAlarms)
            // The resume point survives the migration (Database_Design §6 rule 2).
            val j = RoomJournal(db.tasks(), 7, "abcd").load()!!
            assertEquals(1000L, j.committedBytes)
        }
        db.close()
    }

    @Test
    fun sourcesBlocksAndEvents() {
        val db = DownloadsDatabase.builder(ctx, null).build()
        bg {
            val dao = db.tasks()
            val id = dao.insertWithSources(task("p1", "https://a.example/x"), listOf("https://m1.example/x", "https://a.example/x", "https://m2.example/x"), 1)
            assertEquals(listOf("https://a.example/x", "https://m1.example/x", "https://m2.example/x"), dao.sources(id).map { it.url })
            assertEquals(2, dao.maxMirrorRank(id))
            dao.deleteMirror(id, "https://m1.example/x")
            dao.deleteMirror(id, "https://a.example/x") // the primary is never removed this way
            assertEquals(listOf("https://a.example/x", "https://m2.example/x"), dao.sources(id).map { it.url })

            val j = RoomJournal(dao, id, "p1")
            val segs = listOf(SegmentRecord(0, 100, 50, 9), SegmentRecord(100, 200, 200, 8))
            j.commit(JournalState("p1", "https://a.example/x", 200, "\"v\"", segs, false, 1), listOf(BlockHash(0, 11, 1), BlockHash(1, 12, 1)))
            j.commit(JournalState("p1", "https://a.example/x", 200, "\"v\"", segs, false, 2), listOf(BlockHash(1, 13, 2)))
            assertEquals(listOf(BlockHash(0, 11, 1), BlockHash(1, 13, 2)), j.loadBlocks())
            assertEquals(2L, j.load()!!.seq)
            j.clear()
            assertTrue(j.loadBlocks().isEmpty())

            val ev = db.events()
            ev.insertAll((1..30).map { EventEntity(time = it.toLong(), taskId = null, level = "INFO", code = "C$it", message = "m") })
            ev.prune(10)
            assertEquals(10, ev.count())
            assertEquals("C30", ev.recent(1)[0].code)

            dao.delete(id) // cascade: sources and blocks go with the task
            assertTrue(dao.sources(id).isEmpty())
        }
        db.close()
    }

    @Test
    fun corruptDatabaseIsMovedAsideAndQueueRebuilt() {
        val name = "corrupt.db"
        val file = ctx.getDatabasePath(name)
        file.parentFile!!.mkdirs()
        file.writeBytes(ByteArray(8192) { (it * 31).toByte() })
        val snap = listOf(
            SnapshotTask("aa", "https://a.example/1", "1.bin", false, "RUNNING", 0, "ANY", 8, "Download/PowerFast", 1, mirrors = listOf("https://m.example/1")),
            SnapshotTask("bb", "https://b.example/2", "2.bin", true, "PAUSED", 1, "WIFI_ONLY", 4, "Download/PowerFast", 2),
            SnapshotTask("cc", "https://c.example/3", "3.bin", false, "COMPLETED", 2, "ANY", 8, "Download/PowerFast", 3, totalBytes = 10, destinationRef = "content://x/3"),
        )
        QueueSnapshot.write(File(ctx.filesDir, Backup.FILE), QueueSnapshot.encode(snap, 5))

        val (db, report) = bg { DownloadsDatabase.openWithRecovery(ctx, name) }
        assertTrue(report.corrupt)
        assertNotNull(report.movedTo)
        assertTrue(File(report.movedTo!!).exists())
        bg {
            val dao = db.tasks()
            assertEquals(0, dao.count())
            val r = Backup.rebuild(dao, Backup.read(ctx.filesDir)!!, 10)
            assertEquals(3, r.tasks)
            val all = dao.all()
            assertEquals(listOf("QUEUED", "PAUSED", "COMPLETED"), all.map { it.state })
            assertEquals(0L, all[0].doneBytes)
            assertFalse(all[0].probed)
            assertEquals(listOf("https://a.example/1", "https://m.example/1"), dao.sources(all[0].id).map { it.url })
            assertEquals("content://x/3", all[2].destinationRef)
            assertEquals(10L, all[2].doneBytes)
            // A healthy database is not touched.
            assertNull(DownloadsDatabase.check(file))
        }
        db.close()
    }

    @Test
    fun settingsRoundTripAndExportHasNoSecrets() {
        val s = Settings(
            proxy = "socks5://user:pw@10.0.0.1:1080",
            proxies = listOf(NamedProxy("work", "http://u:secret@10.0.0.2:3128")),
            hostRules = listOf(HostRule("Example.com", 2)),
            duplicatePolicy = ConflictPolicy.SKIP, fileExistsPolicy = ConflictPolicy.OVERWRITE,
            maxDownloadsPerHost = 2, dailyWindow = "1:00-7:30", lowSpaceThresholdBytes = 1L shl 30, exactAlarms = false,
        )
        val c = Mapping.clamp(s)
        assertEquals("01:00-07:30", c.dailyWindow)
        assertEquals("example.com", c.hostRules[0].pattern)
        val e = Mapping.entityFrom(c, "cipher", "cipher2")
        val back = Mapping.settingsFrom(e, c.proxy, Mapping.proxiesJson(c.proxies))
        assertEquals(c, back)
        assertNull(Mapping.clamp(s.copy(dailyWindow = "nonsense")).dailyWindow)

        val t = task("p9", "https://a.example/f?token=abc").copy(headersJson = Mapping.toJson(mapOf("Referer" to "https://a.example/")), secretHeaders = "CIPHERTEXT")
        val json = Reports.exportJson(1, "0.1", 2, c, listOf(t), emptyList())
        assertFalse(json, json.contains("pw@") || json.contains("secret@") || json.contains("CIPHERTEXT"))
        assertTrue(json.contains("\"hadSecretHeaders\":true"))
        val diag = Reports.diagnostic(1, emptyMap(), emptyMap(), emptyMap(), c, listOf(t), listOf(EventEntity(1, 1, 7, "INFO", "RUN", "url=https://a.example/private/f.bin Cookie: sid=1")))
        assertFalse(diag, diag.contains("private") || diag.contains("sid=1") || diag.contains("f.bin"))
    }

    private fun task(publicId: String, url: String) = TaskEntity(
        publicId = publicId, state = "QUEUED", queuePosition = 0, displayName = "x.bin", destinationLabel = "Download/PowerFast",
        url = url, networkPolicy = "ANY", maxConnections = 8, createdAt = 1,
    )

    /** main.db with one task, closed again. */
    private fun withOneTask(name: String): File {
        DownloadsDatabase.builder(ctx, name).build().also { db ->
            bg { db.tasks().insertWithSources(task("keep", "https://a.example/x"), emptyList(), 1) }
            db.close()
        }
        return ctx.getDatabasePath(name)
    }

    private fun asides(f: File) = f.parentFile!!.list()!!.filter { it.startsWith(f.name + ".corrupt-") }

    @Test
    fun aFullPhoneIsWaitedForAndTheListIsKept() {
        val f = withOneTask("full.db")
        var fails = 20 // more than the tries of any other failure
        var told = 0
        var free = 1L shl 20
        val waiting = OpenWait(tries = 3, freeBytes = { free }, onFull = { told++ }, sleep = { if (--fails == 0) free = 1L shl 30 })
        val (db, report) = bg {
            DownloadsDatabase.openWithRecovery(ctx, f.name, waiting, check = { if (fails > 0) android.database.sqlite.SQLiteCantOpenDatabaseException("no space") else null })
        }
        assertFalse(report.corrupt)
        assertEquals(1, told)
        assertEquals("keep", bg { db.tasks().all().single().publicId })
        assertTrue(asides(f).isEmpty())
        db.close()
    }

    @Test
    fun aFullPhoneWhenRoomOpensIsWaitedForToo() {
        val f = withOneTask("full2.db")
        var fails = 10
        val (db, report) = bg {
            DownloadsDatabase.openWithRecovery(ctx, f.name, OpenWait(tries = 3, sleep = { fails-- }), open = {
                if (fails > 0) throw IllegalStateException(android.database.sqlite.SQLiteFullException("database or disk is full"))
                DownloadsDatabase.builder(ctx, f.name).build()
            })
        }
        assertFalse(report.corrupt)
        assertEquals("keep", bg { db.tasks().all().single().publicId })
        assertTrue(asides(f).isEmpty())
        db.close()
    }

    @Test
    fun aFileThatStaysUnreadableWithFreeSpaceIsSetAsideAndKept() {
        val f = withOneTask("io.db")
        var tries = 0
        val (db, report) = bg {
            DownloadsDatabase.openWithRecovery(ctx, f.name, OpenWait(tries = 3, freeBytes = { 1L shl 30 }, sleep = { }), check = { tries++; android.database.sqlite.SQLiteDiskIOException("disk I/O error") })
        }
        assertEquals(3, tries)
        assertTrue(report.corrupt)
        assertEquals(1, asides(f).count { !it.endsWith("-wal") && !it.endsWith("-shm") })
        assertEquals(0, bg { db.tasks().count() })
        db.close()
    }
}
