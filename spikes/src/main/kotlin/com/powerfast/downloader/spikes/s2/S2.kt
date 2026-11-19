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
    fun prepare(c: Context, backend: String, journal: String, sizeMiB: Long, rate: Long, tree: Uri?, mode: String, ckpt: S2Checkpoint): Properties {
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
        p["ckptMode"] = ckpt.mode
        p["ckptIntervalMs"] = ckpt.intervalMs.toString()
        p["ckptEveryBytes"] = ckpt.everyBytes.toString()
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
        checkpointOf(p).putExtras(i)
        c.startForegroundService(i)
    }

    /** The trigger a download was prepared with; it stays the same for all runs of that download. */
    fun checkpointOf(p: Properties): S2Checkpoint {
        val mode = p["ckptMode"]?.toString() ?: S2Checkpoint.TIME
        val interval = p["ckptIntervalMs"]?.toString()?.toLongOrNull() ?: S2Checkpoint.DEFAULT_INTERVAL_MS
        val bytes = p["ckptEveryBytes"]?.toString()?.toLongOrNull() ?: 0L
        return S2Checkpoint(mode, interval, if (mode == S2Checkpoint.TIME) 0L else bytes)
    }

    /** Waits until the killed process is gone, so its journal can be read as it was left. */
    private fun waitForDeath(pid: Int, timeoutMs: Long): Boolean {
        val until = SystemClock.elapsedRealtime() + timeoutMs
        while (SystemClock.elapsedRealtime() < until) {
            if (!File("/proc/$pid").exists()) return true
            Thread.sleep(10)
        }
        return !File("/proc/$pid").exists()
    }

    fun progress(c: Context): Properties = S2Files.readProps(S2Files.progress(c))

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
        val pr = progress(c)
        // Measured by the worker over all runs of this download; recomputed from the same files if the worker's
        // report is missing (e.g. the completing run was killed right after the final commit).
        val d = S2Stats.forTask(c, task)
        val fromWorker = pr["task"] == task && pr["dlCheckpointP95Micros"] != null
        fun fmt(v: Double) = "%.4f".format(java.util.Locale.ROOT, v)
        val row = linkedMapOf<String, Any?>(
            "kind" to "download-complete", "task" to task, "mode" to p["mode"], "backend" to p["backend"], "journal" to p["journal"],
            "checkpointTrigger" to checkpointOf(p).label,
            "sizeBytes" to p["size"], "interruptions" to p["interruptions"], "sha256Match" to ok, "actualSha256" to actual,
            "checkpointP95Micros" to if (fromWorker) pr["dlCheckpointP95Micros"] else d.p95SyncCommitMicros,
            "checkpointCostFraction" to if (fromWorker) pr["dlCheckpointCostFraction"] else fmt(d.costFraction),
            "checkpointP95MicrosInclCrc" to if (fromWorker) pr["dlCheckpointP95MicrosInclCrc"] else d.p95TotalMicros,
            "checkpointCostFractionInclCrc" to if (fromWorker) pr["dlCheckpointCostFractionInclCrc"] else fmt(d.costFractionInclCrc),
            "checkpoints" to d.checkpoints, "checkpointsByTime" to d.byTime, "checkpointsByBytes" to d.byBytes,
            "wallMs" to d.wallMs, "checkpointStatsSource" to if (fromWorker) "worker" else "controller (worker report missing)",
            "journalInfo" to pr["journalInfo"],
            "journalSyncFull" to pr["journalSyncFull"],
        )
        addRow(c, row)
        console.log("Download $task: SHA-256 ${if (ok) "MATCH" else "MISMATCH"}, interruptions=${p["interruptions"]}, ckpt p95=${row["checkpointP95Micros"]} µs, cost=${row["checkpointCostFraction"]}")
        if (pr["journalSyncFull"]?.toString() == "false") {
            // IR-10 #7: the run did not measure ADR-004 rule 4
            console.log("WARNING: the SQLite journal was not synchronous=FULL on the writing connection (${pr["journalInfo"]}); this run does not count for S2.")
        }
        EventLog(c, "s2").log("complete $row")
        clearCurrent(c)
    }

    /** Settings of the last Mode A run, kept for the summary of a later manual save. */
    private fun runConfigFile(c: Context) = File(S2Files.dir(c), "runconfig.properties")

    /**
     * Mode A: kill the worker with SIGKILL at a random time in [killMinMs, killMaxMs] after it reports RUNNING,
     * until [killsTarget] kills; verify every finished file. committedAtStart and committedAtKill are read from the
     * journal by this (controller) process: before the worker starts, and after the killed worker is gone.
     */
    fun killCycles(
        c: Context, killsTarget: Int, backend: String, journal: String, sizeMiB: Long, rate: Long, tree: Uri?,
        ckpt: S2Checkpoint, killMinMs: Long, killMaxMs: Long, console: SpikeConsole,
    ) {
        val rnd = Random()
        val lo = killMinMs.coerceAtLeast(0)
        val hi = killMaxMs.coerceAtLeast(lo)
        S2Files.writeProps(runConfigFile(c), Properties().apply {
            this["killsTarget"] = killsTarget.toString()
            this["killWindowMs"] = "$lo-$hi"
            this["checkpointTrigger"] = ckpt.label
            this["journal"] = journal
            this["backend"] = backend
            this["sizeMiB"] = sizeMiB.toString()
            this["rateBytesPerSec"] = rate.toString()
        })
        var p = current(c)?.takeIf { it["mode"] == "kill" } ?: prepare(c, backend, journal, sizeMiB, rate, tree, "kill", ckpt)
        if (checkpointOf(p) != ckpt) console.log("Pending download ${p["task"]} keeps its own trigger: ${checkpointOf(p).label}")
        console.log("Mode A: target $killsTarget kills, kill window $lo–$hi ms, ${checkpointOf(p).label}, journal ${p["journal"]}")
        var kills = 0
        while (kills < killsTarget) {
            val task = p["task"].toString()
            val journalType = p["journal"].toString()
            val before = progress(c)
            // No worker runs now: the journal is as the last run left it.
            val committedAtStart = S2JournalReader.committed(c, journalType, task)
            startWorker(c, p)
            // wait for the worker to publish its pid for this task
            var pr = progress(c)
            val waitUntil = SystemClock.elapsedRealtime() + 15_000
            while (SystemClock.elapsedRealtime() < waitUntil) {
                pr = progress(c)
                if (pr["task"] == p["task"] && pr["status"] == "RUNNING" && pr["runStartElapsed"] != before["runStartElapsed"]) break
                Thread.sleep(50)
            }
            if (pr["task"] != p["task"] || pr["runStartElapsed"] == before["runStartElapsed"]) {
                console.log("Worker did not report a new run within 15 s; stopping (no kill counted).")
                addRow(c, linkedMapOf("kind" to "worker-not-started", "task" to task))
                break
            }
            val killAfterMs = lo + (if (hi > lo) (rnd.nextDouble() * (hi - lo + 1)).toLong().coerceAtMost(hi - lo) else 0L)
            Thread.sleep(killAfterMs)
            pr = progress(c)
            val status = pr["status"]?.toString()
            if (status == "COMPLETE") {
                addRunTime(p, pr)
                finishDownload(c, p, console)
                p = prepare(c, backend, journal, sizeMiB, rate, tree, "kill", ckpt)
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
            val dead = waitForDeath(pid, 5_000)
            val committedAtKill = S2JournalReader.committed(c, journalType, task)
            pr = progress(c) // the worker's last report before it died (at most ~250 ms old)
            addRunTime(p, pr)
            p["interruptions"] = ((p["interruptions"].toString().toInt()) + 1).toString()
            saveCurrent(c, p)
            val received = pr["received"]?.toString()?.toLongOrNull() ?: 0L
            addRow(c, linkedMapOf(
                "kind" to "kill", "cycle" to kills, "task" to task, "backend" to p["backend"], "journal" to journalType,
                "checkpointTrigger" to checkpointOf(p).label, "killWindowMs" to "$lo-$hi", "killAfterMs" to killAfterMs,
                "runMs" to pr["runElapsedMs"], "committedAtStart" to committedAtStart, "committedAtKill" to committedAtKill,
                "workerResumedFrom" to pr["resumedFrom"], "receivedThisRun" to received,
                "lostBytesEstimate" to (received - (committedAtKill - committedAtStart)).coerceAtLeast(0),
                "runCheckpoints" to pr["ckptCount"], "runCheckpointP95Micros" to pr["runCheckpointP95Micros"],
                "runCheckpointCostFraction" to pr["runCheckpointCostFraction"],
                "workerGoneBeforeJournalRead" to dead,
            ))
            if (!dead) console.log("kill $kills: worker $pid still listed after 5 s; journal read anyway")
            if (kills % 10 == 0) console.log("kills: $kills / $killsTarget")
        }
        save(c, console, "kill")
    }

    private fun addRunTime(p: Properties, pr: Properties) {
        val add = pr["runElapsedMs"]?.toString()?.toLongOrNull() ?: 0L
        p["totalRunMs"] = ((p["totalRunMs"]?.toString()?.toLongOrNull() ?: 0L) + add).toString()
    }

    /** Mode B, step 1: start a download; the user then force-restarts the phone. */
    fun startPowerCutDownload(c: Context, backend: String, journal: String, sizeMiB: Long, rate: Long, tree: Uri?, ckpt: S2Checkpoint, console: SpikeConsole) {
        val p = current(c)?.takeIf { it["mode"] == "powercut" } ?: prepare(c, backend, journal, sizeMiB, rate, tree, "powercut", ckpt)
        startWorker(c, p)
        console.log("Power-cut download ${p["task"]} running (${checkpointOf(p).label}). Now force-restart the phone (its own key combination, e.g. Power + Volume Down held ~10 s).")
    }

    /** Mode B, step 2 (after boot): resume, record boot-to-resume time, wait for completion or the next cut. */
    fun resumeAfterCut(c: Context, console: SpikeConsole) {
        val p = current(c) ?: run { console.log("No power-cut download pending."); return }
        val before = progress(c)
        if (before["task"] == p["task"]) addRunTime(p, before)
        p["interruptions"] = ((p["interruptions"].toString().toInt()) + 1).toString()
        saveCurrent(c, p)
        // No worker runs yet after the boot: this is what the journal kept through the cut.
        val journalAtBoot = S2JournalReader.committed(c, p["journal"].toString(), p["task"].toString())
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
            "committedBeforeCut" to before["committed"], "journalCommittedAtBoot" to journalAtBoot,
            "checkpointTrigger" to checkpointOf(p).label, "lostBytesEstimate" to lost(before, journalAtBoot),
        )
        addRow(c, row)
        EventLog(c, "s2").log("resume $row")
        console.log("Resumed after cut #${p["interruptions"]}: boot→resume ${pr["resumedAtElapsed"]} ms, committed ${pr["resumedFrom"]}")
    }

    /** Bytes received in the cut run that the journal did not keep: received − (journal at boot − start of run). */
    private fun lost(before: Properties, journalAtBoot: Long): Long {
        val received = before["received"]?.toString()?.toLongOrNull() ?: return 0
        val resumedFrom = before["resumedFrom"]?.toString()?.toLongOrNull() ?: return 0
        return (received - (journalAtBoot - resumedFrom)).coerceAtLeast(0)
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
        S2Files.readProps(runConfigFile(c)).forEach { (k, v) -> summary["lastModeA_$k"] = v }
        summary["killsTargetReached"] = summary["lastModeA_killsTarget"]?.toString()?.toIntOrNull()?.let { rows.count { r -> r["kind"] == "kill" } >= it }
        // Per checkpoint trigger, so time-only and time-or-bytes runs can be compared from one file.
        rows.groupBy { it["checkpointTrigger"]?.toString() ?: "unrecorded" }.forEach { (trig, rs) ->
            val lostV = rs.filter { it["kind"] == "kill" }.mapNotNull { it["lostBytesEstimate"]?.toString()?.toLongOrNull() }.sorted()
            val done = rs.filter { it["kind"] == "download-complete" }
            val cost = done.mapNotNull { it["checkpointCostFraction"]?.toString()?.toDoubleOrNull() }
            val p95s = done.mapNotNull { it["checkpointP95Micros"]?.toString()?.toLongOrNull() }
            val key = "[$trig]"
            summary["kills$key"] = lostV.size
            if (lostV.isNotEmpty()) {
                summary["lostBytesMedian$key"] = lostV[lostV.size / 2]
                summary["lostBytesP95$key"] = lostV[((lostV.size - 1) * 95) / 100]
                summary["lostBytesMax$key"] = lostV.last()
            }
            summary["downloadsVerified$key"] = done.size
            if (cost.isNotEmpty()) {
                summary["checkpointCostFractionMax$key"] = "%.4f".format(java.util.Locale.ROOT, cost.max())
                summary["checkpointCostVerdict$key"] = if (cost.max() <= 0.05) "≤ 5 % on every download" else "ABOVE 5 % on at least one download"
            }
            if (p95s.isNotEmpty()) summary["checkpointP95MicrosMax$key"] = p95s.max()
        }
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
    var killsTarget by remember { mutableStateOf("1000") }
    var killMinMs by remember { mutableStateOf("500") }
    var killMaxMs by remember { mutableStateOf("4000") }
    var ckptMode by remember { mutableStateOf(S2Checkpoint.TIME_OR_BYTES) }
    var ckptIntervalMs by remember { mutableStateOf("2000") }
    var ckptEveryMiB by remember { mutableStateOf("16") }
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
    Choice("Checkpoint trigger (ADR-004 decision 3)", listOf(S2Checkpoint.TIME, S2Checkpoint.TIME_OR_BYTES), ckptMode, {
        if (it == S2Checkpoint.TIME) "Time only: every ${ckptIntervalMs} ms" else "Time OR bytes: every ${ckptIntervalMs} ms or ${ckptEveryMiB} MiB, whichever first"
    }) { ckptMode = it }
    Field("Checkpoint interval, ms (default 2000)", ckptIntervalMs) { ckptIntervalMs = it }
    if (ckptMode == S2Checkpoint.TIME_OR_BYTES) Field("Checkpoint every N MiB (default 16)", ckptEveryMiB) { ckptEveryMiB = it }
    Field("Kills target (default 1000)", killsTarget) { killsTarget = it }
    Field("Kill time after start, min ms (default 500)", killMinMs) { killMinMs = it }
    Field("Kill time after start, max ms (default 4000)", killMaxMs) { killMaxMs = it }
    val size = sizeMiB.toLongOrNull() ?: 1024L
    val r = rate.toLongOrNull() ?: 8_000_000L
    val ckpt = S2Checkpoint.of(
        ckptMode,
        ckptIntervalMs.toLongOrNull() ?: S2Checkpoint.DEFAULT_INTERVAL_MS,
        ckptEveryMiB.toLongOrNull() ?: (S2Checkpoint.DEFAULT_EVERY_BYTES shr 20),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !console.running.value, onClick = {
            console.launch("s2-kill") {
                S2.killCycles(
                    context, killsTarget.toIntOrNull() ?: 1000, backend, journal, size, r, tree, ckpt,
                    killMinMs.toLongOrNull() ?: 500L, killMaxMs.toLongOrNull() ?: 4000L, console,
                )
            }
        }) { Text("A: بدء دورات القتل") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !console.running.value, onClick = {
            console.launch("s2-pc") { S2.startPowerCutDownload(context, backend, journal, size, minOf(r, 2_000_000L), tree, ckpt, console) }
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
