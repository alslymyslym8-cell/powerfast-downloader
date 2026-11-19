package com.powerfast.downloader.spikes.automation

import android.content.Context
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.s2.S2
import com.powerfast.downloader.spikes.s2.S2Checkpoint
import java.util.Properties

/**
 * The only place the automation layer calls the S2 spike, so a later change of S2's signatures touches
 * one small file. Extras: backend journal sizeMiB rate, ckptMode (time | time-or-bytes, default
 * time-or-bytes as on the S2 screen), ckptIntervalMs (2000), ckptEveryMiB (16), cycles, killMinMs, killMaxMs.
 */
internal object S2Bridge {
    fun current(c: Context): Properties? = S2.current(c)

    fun progress(c: Context): Properties = S2.progress(c)

    fun resetRows(c: Context) = S2.resetRows(c)

    fun checkpoint(a: Args): S2Checkpoint = S2Checkpoint.of(
        a.str("ckptMode", S2Checkpoint.TIME_OR_BYTES),
        a.long("ckptIntervalMs", S2Checkpoint.DEFAULT_INTERVAL_MS),
        a.long("ckptEveryMiB", S2Checkpoint.DEFAULT_EVERY_BYTES shr 20),
    )

    fun prepare(c: Context, a: Args, mode: String): Properties =
        S2.prepare(c, a.str("backend", "file"), a.str("journal", "sqlite"), a.long("sizeMiB", 1024), a.long("rate", 2_000_000), null, mode, checkpoint(a))

    fun startWorker(c: Context, p: Properties) = S2.startWorker(c, p)

    fun killCycles(c: Context, a: Args, console: SpikeConsole) =
        S2.killCycles(
            c, a.int("cycles", 300), a.str("backend", "file"), a.str("journal", "sqlite"), a.long("sizeMiB", 1024),
            a.long("rate", 8_000_000), null, checkpoint(a), a.long("killMinMs", 500), a.long("killMaxMs", 4000), console,
        )

    fun resumeAfterCut(c: Context, console: SpikeConsole) = S2.resumeAfterCut(c, console)

    fun checkCompletion(c: Context, console: SpikeConsole) = S2.checkCompletion(c, console)

    fun save(c: Context, console: SpikeConsole, mode: String) = S2.save(c, console, mode)
}
