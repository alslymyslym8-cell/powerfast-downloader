package com.powerfast.downloader.spikes.automation

import android.content.Context
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.s2.S2
import java.util.Properties

/**
 * The only place the automation layer calls the S2 spike. Kept in one small file because S2's
 * signatures are being changed on main (checkpoint-by-bytes): after that merge, only [prepare] and
 * [killCycles] need the new arguments (e.g. an `S2Checkpoint.of(...)` value built from [Args]).
 */
internal object S2Bridge {
    fun current(c: Context): Properties? = S2.current(c)

    fun progress(c: Context): Properties = S2.progress(c)

    fun resetRows(c: Context) = S2.resetRows(c)

    fun prepare(c: Context, a: Args, mode: String): Properties =
        S2.prepare(c, a.str("backend", "file"), a.str("journal", "sqlite"), a.long("sizeMiB", 1024), a.long("rate", 2_000_000), null, mode)

    fun startWorker(c: Context, p: Properties) = S2.startWorker(c, p)

    fun killCycles(c: Context, a: Args, console: SpikeConsole) =
        S2.killCycles(c, a.int("cycles", 300), a.str("backend", "file"), a.str("journal", "sqlite"), a.long("sizeMiB", 1024), a.long("rate", 8_000_000), null, console)

    fun resumeAfterCut(c: Context, console: SpikeConsole) = S2.resumeAfterCut(c, console)

    fun checkCompletion(c: Context, console: SpikeConsole) = S2.checkCompletion(c, console)

    fun save(c: Context, console: SpikeConsole, mode: String) = S2.save(c, console, mode)
}
