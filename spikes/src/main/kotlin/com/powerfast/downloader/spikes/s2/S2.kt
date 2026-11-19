package com.powerfast.downloader.spikes.s2

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Process
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.spikes.Choice
import com.powerfast.downloader.spikes.Field
import com.powerfast.downloader.spikes.SpikeCatalog
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.SpikeFooter
import com.powerfast.downloader.spikes.SpikeHeader
import com.powerfast.downloader.spikes.common.EventLog
import com.powerfast.downloader.spikes.common.LocalContentServer
import com.powerfast.downloader.spikes.common.ResultWriter
import com.powerfast.downloader.spikes.common.Targets
import java.io.File
import java.util.Properties
import java.util.Random

/**
 * S2 device part. The loopback content server runs in the UI process on a fixed port so the
 * download URL — and with it the journal — stays the same across kills and reboots.
 */
object S2 {
    const val PORT = 18765
    private var server: LocalContentServer? = null

    @Synchronized
    fun ensureServer(): LocalContentServer = server ?: LocalContentServer(42, PORT).also { server = it }

    private fun stateFile(c: Context) = File(S2Files.dir(c), "current.properties")

    fun current(c: Context): Properties? = stateFile(c).takeIf { it.exists() }?.let { S2Files.readProps(it) }

    private fun saveCurrent(c: Context, p: Properties) = S2Files.writeProps(stateFile(c), p)

    private fun clearCurrent(c: Context) {
        stateFile(c).delete()
    }

    /** Creates a fresh target on the chosen back-end and a new task id. */
    fun prepare(c: Context, backend: String, journal: String, sizeMiB: Long, rate: Long, tree: Uri?, mode: String): Properties {
        val task = "d" + System.currentTimeMillis()
        val size = sizeMiB * 1024 * 1024
        val p = Properties()
        p["task"] = task
        p["backend"] = backend
        p["journal"] = journal
        p["size"] = size.toString()
        p["url"] = "http://127.0.0.1:$PORT/f/$task/$size?rate=$rate"
        p["mode"] = mode
        p["interruptions"] = "0"
        when (backend) {
            "file" -> S2Files.dataFile(c).delete()
            "mediastore" -> {
                val (t, uri) = Targets.mediaStoreCreate(c, "s2-$task.bin") ?: error("MediaStore not available (Android 10+)")
                t.close()
                p["uri"] = uri.toString()
            }
            "saf" -> {
                val (t, uri) = Targets.safCreate(c, tree ?: error("pick a SAF folder first"), "s2-$task.bin") ?: error("SAF create failed")
                t.close()
                p["uri"] = uri.toString()
            }
        }
        saveCurrent(c, p)
        return p
    }

    fun startWorker(c: Context, p: Properties) {
        ensureServer()
        val i = Intent(c, S2WorkerService::class.java)
            .putExtra("url", p["url"].toString())
            .putExtra("task", p["task"].toString())
            .putExtra("backend", p["backend"].toString())
            .putExtra("journal", p["journal"].toString())
        p["uri"]?.let { i.putExtra("uri", it.toString()) }
        c.startForegroundService(i)
    }

    fun progress(c: Context): Properties = S2Files.readProps(S2Files.progress(c))

    private fun checkpointStats(c: Context, task: String): Pair<Long, Long> {
        val f = S2Files.checkpoints(c, task)
        if (!f.exists()) return 0L to 0L
        val v = f.readLines().mapNotNull { it.trim().toLongOrNull() }.sorted()
        if (v.isEmpty()) return 0L to 0L
        return v[((v.size - 1) * 95) / 100] to v.sum()
    }

    /** SHA-256 of the finished file vs. the generator's expected digest. */
    fun verify(c: Context, p: Properties): Pair<Boolean, String> {
        val size = p["size"].toString().toLong()
        val expected = LocalContentServer.expectedSha256(42, size)
        val actual = when (p["backend"]) {
            "file" -> LocalContentServer.sha256(S2Files.dataFile(c))
            else -> LocalContentServer.sha256(c.contentResolver.openInputStream(Uri.parse(p["uri"].toString())) ?: error("cannot read"))
        }
        return (expected == actual) to actual
    }

    /** Rows are kept in a file so power-cut runs survive the reboot. */
    private fun rowsFile(c: Context) = File(S2Files.dir(c), "rows.jsonl")

    private fun addRow(c: Context, row: Map<String, Any?>) {
        val o = org.json.JSONObject()
        row.forEach { (k, v) -> o.put(k, v?.toString() ?: "") }
        synchronized(this) { rowsFile(c).appendText(o.toString() + "\n") }
    }

    private fun rows(c: Context): List<Map<String, Any?>> =
        if (!rowsFile(c).exists()) emptyList() else rowsFile(c).readLines().filter { it.isNotBlank() }.map { line ->
            val o = org.json.JSONObject(line)
            val m = LinkedHashMap<String, Any?>()
            o.keys().forEach { k -> m[k] = o.getString(k) }
            m
        }

    fun resetRows(c: Context) {
        rowsFile(c).delete()
    }

    fun finishDownload(c: Context, p: Properties, console: SpikeConsole) {
        val task = p["task"].toString()
        val (ok, actual) = verify(c, p)
        val (p95, sumMicros) = checkpointStats(c, task)
        val runMs = (p["totalRunMs"]?.toString()?.toLongOrNull() ?: 0L).coerceAtLeast(1)
        val row = linkedMapOf<String, Any?>(
            "kind" to "download-complete", "task" to task, "mode" to p["mode"], "backend" to p["backend"], "journal" to p["journal"],
            "sizeBytes" to p["size"], "interruptions" to p["interruptions"], "sha256Match" to ok, "actualSha256" to actual,
            "checkpointP95Micros" to p95, "checkpointCostFraction" to "%.4f".format(sumMicros / 1000.0 / runMs),
            "journalInfo" to progress(c)["journalInfo"],
            "journalSyncFull" to progress(c)["journalSyncFull"],
        )
        addRow(c, row)
        console.log("Download $task: SHA-256 ${if (ok) "MATCH" else "MISMATCH"}, interruptions=${p["interruptions"]}, ckpt p95=${p95} µs")
        if (progress(c)["journalSyncFull"]?.toString() == "false") {
            // IR-10 #7: the run did not measure ADR-004 rule 4
            console.log("WARNING: the SQLite journal was not synchronous=FULL on the writing connection (${progress(c)["journalInfo"]}); this run does not count for S2.")
        }
        EventLog(c, "s2").log("complete $row")
        clearCurrent(c)
    }

    /** Mode A: kill the worker with SIGKILL at random times; verify every finished file. */
    fun killCycles(c: Context, cycles: Int, backend: String, journal: String, sizeMiB: Long, rate: Long, tree: Uri?, console: SpikeConsole) {
        val rnd = Random()
        var p = current(c)?.takeIf { it["mode"] == "kill" } ?: prepare(c, backend, journal, sizeMiB, rate, tree, "kill")
        var kills = 0
        while (kills < cycles) {
            val before = progress(c)
            val beforeTaskCommitted = if (before["task"] == p["task"]) before["committed"]?.toString()?.toLongOrNull() ?: 0L else 0L
            startWorker(c, p)
            // wait for the worker to publish its pid for this task
            var pr = progress(c)
            val waitUntil = SystemClock.elapsedRealtime() + 15_000
            while (SystemClock.elapsedRealtime() < waitUntil) {
                pr = progress(c)
                if (pr["task"] == p["task"] && pr["status"] == "RUNNING" && pr["runStartElapsed"] != before["runStartElapsed"]) break
                Thread.sleep(50)
            }
            Thread.sleep(500L + rnd.nextInt(3500))
            pr = progress(c)
            val status = pr["status"]?.toString()
            if (status == "COMPLETE") {
                addRunTime(p, pr)
                finishDownload(c, p, console)
                p = prepare(c, backend, journal, sizeMiB, rate, tree, "kill")
                continue
            }
            if (status == "FAILED") {
                console.log("Worker failed: ${pr["message"]}")
                addRow(c, linkedMapOf("kind" to "worker-failed", "task" to p["task"], "message" to pr["message"]))
                break
            }
            val pid = pr["pid"]?.toString()?.toIntOrNull() ?: break
            Process.killProcess(pid) // SIGKILL to our own :s2worker process
            kills++
            Thread.sleep(300)
            addRunTime(p, pr)
            p["interruptions"] = ((p["interruptions"].toString().toInt()) + 1).toString()
            saveCurrent(c, p)
            val committed = pr["committed"]?.toString()?.toLongOrNull() ?: 0L
            val received = pr["received"]?.toString()?.toLongOrNull() ?: 0L
            val resumedFrom = pr["resumedFrom"]?.toString()?.toLongOrNull() ?: beforeTaskCommitted
            addRow(c, linkedMapOf(
                "kind" to "kill", "cycle" to kills, "task" to p["task"], "backend" to backend,
                "runMs" to pr["runElapsedMs"], "committedAtStart" to resumedFrom, "committedAtKill" to committed,
                "receivedThisRun" to received, "lostBytesEstimate" to (received - (committed - resumedFrom)).coerceAtLeast(0),
            ))
            if (kills % 10 == 0) console.log("kills: $kills / $cycles")
        }
        save(c, console, "kill")
    }

    private fun addRunTime(p: Properties, pr: Properties) {
        val add = pr["runElapsedMs"]?.toString()?.toLongOrNull() ?: 0L
        p["totalRunMs"] = ((p["totalRunMs"]?.toString()?.toLongOrNull() ?: 0L) + add).toString()
    }

    /** Mode B, step 1: start a download; the user then force-restarts the phone. */
    fun startPowerCutDownload(c: Context, backend: String, journal: String, sizeMiB: Long, rate: Long, tree: Uri?, console: SpikeConsole) {
        val p = current(c)?.takeIf { it["mode"] == "powercut" } ?: prepare(c, backend, journal, sizeMiB, rate, tree, "powercut")
        startWorker(c, p)
        console.log("Power-cut download ${p["task"]} running. Now force-restart: hold Side key + Volume Down ~7 s.")
    }

    /** Mode B, step 2 (after boot): resume, record boot-to-resume time, wait for completion or the next cut. */
    fun resumeAfterCut(c: Context, console: SpikeConsole) {
        val p = current(c) ?: run { console.log("No power-cut download pending."); return }
        val before = progress(c)
        if (before["task"] == p["task"]) addRunTime(p, before)
        p["interruptions"] = ((p["interruptions"].toString().toInt()) + 1).toString()
        saveCurrent(c, p)
        startWorker(c, p)
        var pr = progress(c)
        val until = SystemClock.elapsedRealtime() + 15_000
        while (SystemClock.elapsedRealtime() < until) {
            pr = progress(c)
            if (pr["task"] == p["task"] && pr["runStartElapsed"] != before["runStartElapsed"]) break
            Thread.sleep(50)
        }
        val row = linkedMapOf<String, Any?>(
            "kind" to "power-cut-resume", "cut" to p["interruptions"], "task" to p["task"], "backend" to p["backend"],
            "bootToResumeMs" to pr["resumedAtElapsed"], "committedAtResume" to pr["resumedFrom"],
            "committedBeforeCut" to before["committed"], "lostBytesEstimate" to lost(before),
        )
        addRow(c, row)
        EventLog(c, "s2").log("resume $row")
        console.log("Resumed after cut #${p["interruptions"]}: boot→resume ${pr["resumedAtElapsed"]} ms, committed ${pr["resumedFrom"]}")
    }

    private fun lost(before: Properties): Long {
        val committed = before["committed"]?.toString()?.toLongOrNull() ?: return 0
        val received = before["received"]?.toString()?.toLongOrNull() ?: return 0
        val resumedFrom = before["resumedFrom"]?.toString()?.toLongOrNull() ?: return 0
        return (received - (committed - resumedFrom)).coerceAtLeast(0)
    }

    /** Checks whether the current download finished; verifies it if so. */
    fun checkCompletion(c: Context, console: SpikeConsole) {
        val p = current(c) ?: run { console.log("Nothing pending."); return }
        val pr = progress(c)
        if (pr["task"] == p["task"] && pr["status"] == "COMPLETE") {
            addRunTime(p, pr)
            finishDownload(c, p, console)
        } else {
            console.log("Task ${p["task"]}: ${pr["status"]} committed=${pr["committed"]} of ${p["size"]}")
        }
    }

    fun save(c: Context, console: SpikeConsole, mode: String) {
        val rows = rows(c)
        val completes = rows.filter { it["kind"] == "download-complete" }
        val mismatches = completes.count { it["sha256Match"] == "false" }
        val summary = linkedMapOf<String, Any?>(
            "mode" to mode,
            "kills" to rows.count { it["kind"] == "kill" },
            "powerCuts" to rows.count { it["kind"] == "power-cut-resume" },
            "downloadsVerified" to completes.size,
            "sha256Mismatches" to mismatches,
            "verdictSoFar" to if (completes.isEmpty()) "no finished download yet" else if (mismatches == 0) "0 byte differences so far" else "BYTE DIFFERENCES FOUND",
            "powerCutMethod" to "forced restart (phone-specific key combination); not a true battery pull",
            "criterion" to SpikeCatalog.S2.passCriterion,
        )
        val files = ResultWriter.write(c, "S2", summary, rows, listOf("s2", "boot"))
        console.setFiles(files)
        console.log("Saved ${files.joinToString { it.name }}")
    }
}

@Composable
fun S2Screen() {
    val context = LocalContext.current
    val console = remember { SpikeConsole.of("S2") }
    LocalView.current.keepScreenOn = true
    var backend by remember { mutableStateOf("file") }
    var journal by remember { mutableStateOf("sqlite") }
    var sizeMiB by remember { mutableStateOf("1024") }
    var rate by remember { mutableStateOf("8000000") }
    var cycles by remember { mutableStateOf("100") }
    var tree by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            tree = uri
        }
    }
    SpikeHeader(SpikeCatalog.S2)
    val pending = S2.current(context)
    if (pending != null) Text("Pending download: ${pending["task"]} (${pending["mode"]}, ${pending["backend"]}), interruptions ${pending["interruptions"]}")
    Choice("Storage back-end (R0 exit 5 needs all three)", listOf("file", "mediastore", "saf"), backend, {
        when (it) { "file" -> "App-private file"; "mediastore" -> "MediaStore Downloads"; else -> "SAF folder (${tree ?: "pick one"})" }
    }) { backend = it }
    OutlinedButton(onClick = { picker.launch(null) }) { Text("اختيار مجلد SAF") }
    Choice("Journal", listOf("sqlite", "file"), journal, { if (it == "sqlite") "SQLite WAL, synchronous=FULL (ADR-004)" else ":core FileJournal" }) { journal = it }
    Field("File size MiB (1024–4096)", sizeMiB) { sizeMiB = it }
    Field("Server rate per connection, bytes/s", rate) { rate = it }
    Field("Kill cycles (request: 1000)", cycles) { cycles = it }
    val size = sizeMiB.toLongOrNull() ?: 1024L
    val r = rate.toLongOrNull() ?: 8_000_000L
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !console.running.value, onClick = {
            console.launch("s2-kill") { S2.killCycles(context, cycles.toIntOrNull() ?: 100, backend, journal, size, r, tree, console) }
        }) { Text("A: بدء دورات القتل") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !console.running.value, onClick = {
            console.launch("s2-pc") { S2.startPowerCutDownload(context, backend, journal, size, minOf(r, 2_000_000L), tree, console) }
        }) { Text("B: بدء تنزيل لاختبار الانقطاع") }
        OutlinedButton(enabled = !console.running.value, onClick = {
            console.launch("s2-resume") { S2.resumeAfterCut(context, console) }
        }) { Text("استئناف بعد الانقطاع") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(enabled = !console.running.value, onClick = { console.launch("s2-check") { S2.checkCompletion(context, console) } }) { Text("فحص الاكتمال") }
        OutlinedButton(enabled = !console.running.value, onClick = { console.launch("s2-save") { S2.save(context, console, "manual") } }) { Text("حفظ النتائج") }
        OutlinedButton(enabled = !console.running.value, onClick = { S2.resetRows(context); console.log("Recorded rows cleared.") }) { Text("مسح السجل") }
    }
    SpikeFooter(SpikeCatalog.S2, console)
}
