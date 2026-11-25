package com.powerfast.downloads.r2a

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.powerfast.core.r2.mirror.ServerStats
import com.powerfast.core.r2.queue.NamedQueue
import com.powerfast.core.r2.queue.PriorityClass
import com.powerfast.core.r2.queue.QueueSchedule
import com.powerfast.core.r2.speed.QuotaUsage
import com.powerfast.core.r2.speed.TrafficMode
import com.powerfast.downloads.db.DownloadsDatabase
import com.powerfast.downloads.db.TaskEntity
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.DayOfWeek
import java.util.concurrent.Callable
import java.util.concurrent.Executors

/** main.db v3 (team r2a) on the JVM: migration v2 → v3 from the exported schema, and the R2a store. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class R2aStoreTest {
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

    private fun task(publicId: String) = TaskEntity(
        publicId = publicId, state = "QUEUED", queuePosition = 0, displayName = "f.bin", destinationLabel = "Download/PowerFast",
        url = "https://a.example/$publicId", networkPolicy = "ANY", maxConnections = 4, createdAt = 1,
    )

    private fun createV2(name: String) {
        val schema = JSONObject(File("schemas/com.powerfast.downloads.db.DownloadsDatabase/2.json").readText()).getJSONObject("database")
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
                "doneBytes, resumable, probed, dataComplete, journalSeq, journalComplete, networkPolicy, maxConnections, hashState, createdAt, " +
                "retryCount, origin, blockSize, sizeRechecks, portalEpoch, portalAttempts) VALUES (7, 'abcd', 'HTTP', 'PAUSED', 0, 0, 'f.bin', 0, " +
                "'Download/PowerFast', 'MEDIASTORE', 'https://a.example/f.bin', 1000, 1, 1, 0, 3, 0, 'ANY', 8, 'NONE', 1, 0, 'USER', 1048576, 0, 0, 0)",
        )
        db.version = 2
        db.close()
    }

    @Test
    fun migrationTwoToThreeKeepsTasksAndValidates() {
        createV2("mig23.db")
        val db = DownloadsDatabase.builder(ctx, "mig23.db").build()
        bg {
            // Opening runs MIGRATION_2_3; Room validates the five new tables against the entities.
            assertEquals(1000L, db.tasks().get(7)!!.doneBytes)
            val store = R2aStore(db)
            assertEquals(1, store.queues().size)
            store.setOptions(7, R2aStore.TaskOptions(store.mainQueueId(), PriorityClass.HIGH))
            assertEquals(PriorityClass.HIGH, store.options(7)!!.priorityClass)
        }
        db.close()
    }

    @Test
    fun queuesOptionsAndDependencies() {
        val db = DownloadsDatabase.builder(ctx, null).build()
        bg {
            val store = R2aStore(db)
            val main = store.mainQueueId()
            assertEquals(main, store.mainQueueId())
            val night = store.createQueue(NamedQueue(0, " Night ", maxSimultaneous = 2, running = false, schedule = QueueSchedule(22 * 60, 6 * 60, setOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY), once = true),
                periodicMinutes = 30, randomDelayMinMs = 100, randomDelayMaxMs = 900, speedLimitBytesPerSecond = 5000, keepResults = 10, rank = 3))
            val q = store.queues().first { it.id == night }
            assertEquals("Night", q.name); assertEquals(2, q.maxSimultaneous); assertFalse(q.running)
            assertEquals(QueueSchedule(22 * 60, 6 * 60, setOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY), once = true), q.schedule)
            assertEquals(30, q.periodicMinutes); assertEquals(900L, q.randomDelayMaxMs); assertEquals(5000L, q.speedLimitBytesPerSecond); assertEquals(10, q.keepResults); assertEquals(3, q.rank)
            assertTrue(runCatching { store.createQueue(NamedQueue(0, "night")) }.isFailure)
            assertTrue(runCatching { store.createQueue(NamedQueue(0, "  ")) }.isFailure)
            store.setRunning(night, true)
            assertTrue(store.queues().first { it.id == night }.running)
            store.updateQueue(q.copy(name = "Late", schedule = null, running = true))
            assertNull(store.queues().first { it.id == night }.schedule)

            val a = db.tasks().insert(task("a")); val b = db.tasks().insert(task("b")); val c = db.tasks().insert(task("c"))
            store.setOptions(a, R2aStore.TaskOptions(night, PriorityClass.URGENT, forced = true, optionsJson = "{\"split\":4}"))
            store.setOptions(b, R2aStore.TaskOptions(null))
            store.setOptions(c, R2aStore.TaskOptions(9999))
            assertEquals(R2aStore.TaskOptions(night, PriorityClass.URGENT, true, "{\"split\":4}"), store.options(a))
            assertNull(store.options(b)!!.queueId); assertEquals(main, store.options(c)!!.queueId); assertEquals(3, store.allOptions().size)

            assertTrue(store.addDependency(b, a)); assertTrue(store.addDependency(c, b))
            assertFalse(store.addDependency(a, c)); assertFalse(store.addDependency(a, a))
            assertEquals(mapOf(b to setOf(a), c to setOf(b)), store.dependencies())
            // deleting the queue moves its task to the main queue; the main queue cannot be deleted
            assertTrue(store.deleteQueue(night)); assertFalse(store.deleteQueue(main)); assertEquals(main, store.options(a)!!.queueId)
            // deleting a task removes its option row and its own edges (cascade) and, through the hook, edges to it
            db.tasks().delete(b); store.onTaskDeleted(b)
            assertNull(store.options(b)); assertTrue(store.dependencies().isEmpty())
        }
        db.close()
    }

    @Test
    fun statsLimiterQuotaAndValues() {
        val db = DownloadsDatabase.builder(ctx, null).build()
        bg {
            val store = R2aStore(db)
            val stats = ServerStats()
            stats.recordSpeed("fast.example", "https", 5_000_000, true, 1_000)
            stats.recordError("bad.example", "http", 1_000)
            store.saveStats(stats, nowSeconds = 1_000)
            val loaded = ServerStats(); store.loadStats(loaded)
            assertEquals(stats.all().toSet(), loaded.all().toSet())
            store.saveStats(ServerStats(), nowSeconds = 1_000 + 86_401)
            val after = ServerStats(); store.loadStats(after)
            assertTrue(after.all().isEmpty())

            val s = store.limiterState(0).copy(mode = TrafficMode.LOW, snailOn = true, snailUntilMillis = 5_000, manualBytesPerSecond = 77)
            store.saveLimiterState(s)
            assertEquals(s, store.limiterState(1_000)); assertFalse(store.limiterState(6_000).snailOn)
            assertEquals(QuotaUsage(), store.quotaUsage())
            store.saveQuotaUsage(QuotaUsage("2024-01-01", 10, 5, "w", 3)); assertEquals(QuotaUsage("2024-01-01", 10, 5, "w", 3), store.quotaUsage())
            assertNull(store.value("x")); store.setValue("x", "1"); assertEquals("1", store.value("x")); store.setValue("x", null); assertNull(store.value("x"))
            assertEquals(setOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY), R2aStore.maskToDays(R2aStore.daysToMask(setOf(DayOfWeek.MONDAY, DayOfWeek.SUNDAY)))); assertEquals(127, R2aStore.daysToMask(DayOfWeek.values().toSet()))
        }
        db.close()
    }

    @Test
    fun systemDownloaderRules() {
        assertTrue(R2aSystemDownloader.canHandOff("https://a.example/f.zip", hasSecretHeaders = false))
        assertFalse(R2aSystemDownloader.canHandOff("https://a.example/f.zip", hasSecretHeaders = true))
        assertFalse(R2aSystemDownloader.canHandOff("ftp://a.example/f.zip", false)); assertFalse(R2aSystemDownloader.canHandOff("magnet:?xt=urn:btih:x", false))
    }
}
