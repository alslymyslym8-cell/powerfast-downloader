package com.powerfast.downloader.spikes.automation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.common.DeviceInfo
import com.powerfast.downloader.spikes.common.EventLog
import com.powerfast.downloader.spikes.common.ResultWriter
import com.powerfast.downloader.spikes.common.SpikeSettings
import com.powerfast.downloader.spikes.common.isoNow
import com.powerfast.downloader.spikes.s1.S1
import com.powerfast.downloader.spikes.s15.S15
import com.powerfast.downloader.spikes.s16.S16
import com.powerfast.downloader.spikes.s19.S19
import com.powerfast.downloader.spikes.s6.S6
import com.powerfast.downloader.spikes.s7.S7
import com.powerfast.downloader.spikes.s8.S8
import org.json.JSONObject
import java.io.File
import java.util.concurrent.atomic.AtomicReference

/** String extras of the automation intent (`am start ... --es key value`). */
internal class Args(private val m: Map<String, String>) {
    fun str(k: String, def: String = ""): String = m[k]?.takeIf { it.isNotEmpty() } ?: def
    fun long(k: String, def: Long): Long = m[k]?.trim()?.toLongOrNull() ?: def
    fun int(k: String, def: Int): Int = m[k]?.trim()?.toIntOrNull() ?: def
    fun bool(k: String, def: Boolean): Boolean = when (m[k]?.trim()?.lowercase()) { "1", "true", "yes" -> true; "0", "false", "no" -> false; else -> def }
    fun has(k: String) = m.containsKey(k)
    override fun toString() = m.toString()

    companion object {
        fun of(i: Intent): Args {
            val m = LinkedHashMap<String, String>()
            i.extras?.let { b -> b.keySet().forEach { k -> @Suppress("DEPRECATION") b.get(k)?.let { m[k] = it.toString() } } }
            return Args(m)
        }
    }
}

/**
 * Headless runner for the device spikes, used by the emulator device tests. Every run writes a status
 * file `files/automation/status/<run>.json` (state RUNNING / DONE / ERROR) that the host driver polls with
 * `adb shell run-as`; every spike result written by [ResultWriter] is mirrored to `files/automation/results/`.
 * The spike code itself is called unchanged; console lines go to `files/events/automation.log`.
 */
internal object Automation {
    const val TAG = "PFAuto"
    private val main = Handler(Looper.getMainLooper())
    private val busy = AtomicReference<String?>(null)

    /** A "final" request that arrived while the Mode B supervisor of this boot is running: (run id, args). */
    private val s2FinalRequest = AtomicReference<Pair<String, Args>?>(null)

    /** Run id under which the current thread reports its end, when a later request took the run over. */
    private val runOverride = AtomicReference<String?>(null)

    fun dir(c: Context) = File(c.filesDir, "automation").apply { mkdirs() }
    private fun statusDir(c: Context) = File(dir(c), "status").apply { mkdirs() }

    fun writeStatus(c: Context, run: String, state: String, message: String, extra: Map<String, Any?> = emptyMap()) {
        val o = JSONObject()
        o.put("run", run)
        o.put("state", state)
        o.put("message", message)
        o.put("time", isoNow())
        o.put("elapsedRealtimeMs", SystemClock.elapsedRealtime())
        o.put("pid", android.os.Process.myPid())
        extra.forEach { (k, v) -> o.put(k, v?.toString() ?: "") }
        val f = File(statusDir(c), "$run.json")
        val tmp = File(f.parentFile, f.name + ".tmp")
        tmp.writeText(o.toString(2))
        tmp.renameTo(f)
    }

    fun log(c: Context, msg: String) {
        Log.i(TAG, msg)
        EventLog(c, "automation").log(msg)
    }

    /** Copies every result file the spikes wrote into a directory the driver pulls with run-as. */
    fun mirrorResults(c: Context) {
        val out = File(dir(c), "results").apply { mkdirs() }
        ResultWriter.dir(c).listFiles()?.forEach { f ->
            val t = File(out, f.name)
            if (f.isFile && (!t.exists() || t.length() != f.length())) f.copyTo(t, overwrite = true)
        }
    }

    /** Starts one automation run on a background thread. Must be called on the main thread. */
    fun start(c: Context, a: Args, onLine: (String) -> Unit, onFinish: () -> Unit) {
        val spike = a.str("spike").uppercase()
        val run = a.str("run", "r" + System.currentTimeMillis())
        if (spike.isEmpty()) return
        val other = busy.get()
        if (other != null && other.startsWith("S2/") && spike == "S2" && a.str("mode").uppercase() == "B" && a.str("action") == "final") {
            // The supervisor started by action=auto never ends on its own (it ends with the power cut). The final
            // request takes it over instead of being refused as "busy" (run 44463496358: no final result file).
            s2FinalRequest.set(run to a)
            writeStatus(c, run, "RUNNING", "final requested; taking over $other")
            log(c, "run $run takes over $other as the final run")
            return
        }
        if (other != null && spike != "STATUS") {
            writeStatus(c, run, "ERROR", "busy: $other is still running")
            log(c, "run $run refused: busy with $other")
            return
        }
        if (spike == "STATUS") {
            writeStatus(c, run, "DONE", "busy=${other ?: "none"}", DeviceInfo.map())
            return
        }
        busy.set("$spike/$run")
        log(c, "run $run start $a")
        writeStatus(c, run, "RUNNING", "started")
        val console = SpikeConsole.of("AUTO-$spike")
        val drain = object : Runnable {
            override fun run() {
                val lines = console.lines.toList()
                console.lines.clear()
                lines.forEach { log(c, "[$spike] $it"); onLine(it) }
                if (busy.get() == "$spike/$run") main.postDelayed(this, 500)
            }
        }
        main.post(drain)
        Thread({
            var state = "DONE"
            var msg = ""
            try {
                // url=<one URL> replaces the test-URL slots (no internet fallback); urls=a,b,c sets all three.
                a.str("url").takeIf { it.isNotEmpty() }?.let { u ->
                    SpikeSettings.setTestUrlSlot(c, 0, u)
                    for (i in 1 until SpikeSettings.TEST_URL_SLOTS) SpikeSettings.setTestUrlSlot(c, i, "")
                }
                a.str("urls").takeIf { it.isNotEmpty() }?.split(',')?.forEachIndexed { i, u ->
                    if (i < SpikeSettings.TEST_URL_SLOTS) SpikeSettings.setTestUrlSlot(c, i, u.trim())
                }
                a.str("clearLogs").split(',').map { it.trim() }.filter { it.isNotEmpty() }.forEach { EventLog(c, it).clear() }
                msg = dispatch(c, spike, a, console, run)
            } catch (t: Throwable) {
                state = "ERROR"
                msg = "${t.javaClass.simpleName}: ${t.message}"
                log(c, "run $run ERROR ${Log.getStackTraceString(t)}")
            }
            val finalState = state
            val finalMsg = msg
            // Let the console's pending main-thread posts land first, then drain and report.
            main.postDelayed({
                drain.run()
                try { mirrorResults(c) } catch (e: Exception) { log(c, "mirror failed: ${e.message}") }
                busy.set(null)
                drain.run()
                val reportAs = runOverride.getAndSet(null) ?: run
                writeStatus(c, reportAs, finalState, finalMsg)
                log(c, "run $reportAs $finalState: $finalMsg")
                onFinish()
            }, 400)
        }, "auto-$spike").start()
    }

    private fun dispatch(c: Context, spike: String, a: Args, console: SpikeConsole, run: String): String {
        val action = a.str("action", "run")
        return when (spike) {
            "S1" -> {
                // saf=true uses the tree granted earlier through the SAFPICK run (system picker driven by adb input).
                val tree = if (a.bool("saf", false)) SpikeSettings.get(c, "s1Tree").takeIf { it.isNotEmpty() }?.let(Uri::parse) else null
                S1.run(c, a.long("sizeMiB", 2048), a.str("medium", "internal (emulator virtual disk)"), tree, a.bool("mediastore", true), console)
                if (tree != null) "S1 done with SAF tree $tree" else "S1 done; SAF skipped (no granted folder)"
            }
            "S19" -> {
                S19.run(c, a.long("allocMiB", 1024), a.bool("big", true), console)
                "S19 done"
            }
            "S2" -> when (a.str("mode", "A").uppercase()) {
                "A" -> s2ModeA(c, a, console)
                "B" -> s2ModeB(c, a, console, run)
                else -> error("S2 mode must be A or B")
            }
            "S6" -> when (action) {
                "schedule" -> if (Build.VERSION.SDK_INT >= 34) {
                    S6.schedule(c, a.long("targetBytes", 2_000_000_000L), a.bool("persisted", true), reset = true)
                } else {
                    "N/A: UIDT jobs need Android 14 (SDK 34); this device is SDK ${Build.VERSION.SDK_INT}"
                }
                "cancel" -> {
                    c.getSystemService(android.app.job.JobScheduler::class.java).cancel(S6.JOB_ID)
                    EventLog(c, S6.LOG).log("job cancelled by automation")
                    "cancelled"
                }
                else -> { S6.summarize(c, console); "S6 summarized" }
            }
            "S7" -> when (action) {
                "start" -> { S7.start(c); "FGS start requested" }
                "stop" -> { S7.stop(c); "FGS stop requested" }
                else -> { S7.summarize(c, console); "S7 summarized" }
            }
            "S8" -> when (action) {
                "arm" -> { S8.arm(c, a.str("method", "swipe")); "armed ${a.str("method", "swipe")}" }
                else -> {
                    // The rebuild is normally done by onCreate; if the activity survived (no new process), do it now.
                    val lines = EventLog(c, S8.LOG).lines()
                    val armed = lines.indexOfLast { it.contains("ARMED") }
                    if (armed >= 0 && lines.drop(armed).none { it.contains("REBUILT") }) S8.onUiOpen(c, SystemClock.elapsedRealtime())
                    S8.record(c, console)
                    "S8 trial recorded"
                }
            }
            "S15" -> when (action) {
                "install" -> {
                    SpikeSettings.put(c, "s15Flow", a.str("flow", "emulator: not shown"))
                    val apk = File(c.filesDir, a.str("apk", "s15/update.apk"))
                    require(apk.isFile) { "update APK not found at $apk" }
                    S15.install(c, Uri.fromFile(apk), console)
                    "committed ${apk.length()} bytes"
                }
                else -> { S15.summarize(c, console); "S15 summarized, versionCode=${S15.versionCode(c)}" }
            }
            "S16" -> {
                S16.part1(c, a.int("n", 4), a.long("segMiB", 8), console)
                S16.part2(c, console)
                S16.save(c, console)
                "S16 done"
            }
            "SAVE" -> { S2Bridge.save(c, console, a.str("mode", "manual")); "saved" }
            else -> error("unknown spike $spike")
        }
    }

    /** Mode A: SIGKILL cycles of the :s2worker process (the spike's own loop), then finish the last download. */
    private fun s2ModeA(c: Context, a: Args, console: SpikeConsole): String {
        if (a.bool("reset", true)) S2Bridge.resetRows(c)
        S2Bridge.killCycles(c, a, console)
        val finished = if (a.bool("finishLast", true)) finishPending(c, console, a.long("finishTimeoutS", 900)) else "not asked"
        S2Bridge.save(c, console, "kill")
        return "mode A done; last download: $finished"
    }

    private fun finishPending(c: Context, console: SpikeConsole, timeoutS: Long): String {
        val p = S2Bridge.current(c) ?: return "none pending"
        val before = S2Bridge.progress(c)["runStartElapsed"]
        S2Bridge.startWorker(c, p)
        val until = SystemClock.elapsedRealtime() + timeoutS * 1000
        while (SystemClock.elapsedRealtime() < until) {
            val pr = S2Bridge.progress(c)
            if (pr["task"] == p["task"] && pr["runStartElapsed"] != before) {
                when (pr["status"]?.toString()) {
                    "COMPLETE" -> { S2Bridge.checkCompletion(c, console); return "completed and verified" }
                    "FAILED" -> return "worker FAILED: ${pr["message"]}"
                }
            }
            Thread.sleep(500)
        }
        return "timeout after $timeoutS s"
    }

    /**
     * Mode B (power cut = the host kills the emulator). action=start: new download; action=auto (after every
     * cold boot): resume the pending one (S2.resumeAfterCut records the power-cut-resume row); then supervise:
     * verify every finished download by SHA-256 and start the next, until the process dies with the emulator.
     * action=final: resume, let the download finish without a cut, verify, save the S2 result and stop.
     */
    private fun s2ModeB(c: Context, a: Args, console: SpikeConsole, firstRun: String): String {
        val action = a.str("action", "auto")
        var isFinal = action == "final"
        var run = firstRun
        s2FinalRequest.set(null)
        when (action) {
            "start" -> {
                if (a.bool("reset", true)) S2Bridge.resetRows(c)
                val p = S2Bridge.prepare(c, a, "powercut")
                S2Bridge.startWorker(c, p)
                console.log("power-cut download ${p["task"]} started")
            }
            "auto", "final" -> {
                val p = S2Bridge.current(c)
                if (p == null || p["mode"] != "powercut") {
                    val n = S2Bridge.prepare(c, a, "powercut")
                    S2Bridge.startWorker(c, n)
                    console.log("no pending power-cut download; started ${n["task"]}")
                } else {
                    S2Bridge.resumeAfterCut(c, console)
                }
            }
            else -> error("S2 mode B action must be start, auto or final")
        }
        var verified = 0
        var failures = 0
        var deadline = if (isFinal) SystemClock.elapsedRealtime() + a.long("finishTimeoutS", 1200) * 1000 else Long.MAX_VALUE
        while (true) {
            s2FinalRequest.getAndSet(null)?.let { (finalRun, fa) ->
                writeStatus(c, run, "DONE", "superseded by the final run $finalRun")
                run = finalRun
                runOverride.set(finalRun)
                isFinal = true
                deadline = SystemClock.elapsedRealtime() + fa.long("finishTimeoutS", 1200) * 1000
                console.log("supervisor continues as the final run $finalRun (no more cuts expected)")
            }
            val p = S2Bridge.current(c)
            if (p == null) {
                if (isFinal) break
                val n = S2Bridge.prepare(c, a, "powercut")
                S2Bridge.startWorker(c, n)
                console.log("next power-cut download ${n["task"]} started")
                continue
            }
            val pr = S2Bridge.progress(c)
            val mine = pr["task"] == p["task"]
            writeStatus(c, run, "RUNNING", "supervising", linkedMapOf(
                "supervising" to true, "task" to p["task"], "size" to p["size"], "interruptions" to p["interruptions"],
                "workerStatus" to if (mine) pr["status"] else "starting", "committed" to if (mine) pr["committed"] else 0,
                "runStartElapsed" to if (mine) pr["runStartElapsed"] else "", "verifiedThisBoot" to verified,
            ))
            if (mine && pr["status"] == "COMPLETE") {
                S2Bridge.checkCompletion(c, console)
                verified++
                continue
            }
            if (mine && pr["status"] == "FAILED") {
                failures++
                console.log("worker FAILED (${pr["message"]}); restart $failures")
                if (failures > 5) error("worker failed 5 times: ${pr["message"]}")
                S2Bridge.startWorker(c, p)
                Thread.sleep(2_000)
            }
            if (SystemClock.elapsedRealtime() > deadline) error("final download did not finish in time")
            Thread.sleep(500)
        }
        S2Bridge.save(c, console, "powercut")
        return "mode B final: verified $verified download(s) in this boot; result saved"
    }
}
