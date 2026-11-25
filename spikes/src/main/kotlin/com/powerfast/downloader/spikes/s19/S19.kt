package com.powerfast.downloader.spikes.s19

import android.content.Context
import android.os.Build
import android.os.StatFs
import android.os.storage.StorageManager
import android.provider.MediaStore
import android.system.Os
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.spikes.CheckRow
import com.powerfast.downloader.spikes.Field
import com.powerfast.downloader.spikes.SpikeCatalog
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.SpikeFooter
import com.powerfast.downloader.spikes.SpikeHeader
import com.powerfast.downloader.spikes.common.ResultWriter
import com.powerfast.downloader.spikes.common.Targets
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer

/** S19 — pre-allocation and volume behaviour matrix. */
object S19 {
    private const val GIB = 1024L * 1024 * 1024

    private fun timed(block: () -> String): Pair<String, Long> {
        val t0 = System.nanoTime()
        val r = try { block() } catch (e: Throwable) { "ERROR ${e.javaClass.simpleName}: ${e.message}" }
        return r to (System.nanoTime() - t0) / 1_000_000
    }

    private fun allocatedBytes(f: File): Long = try { Os.stat(f.absolutePath).st_blocks * 512 } catch (_: Exception) { -1 }

    fun run(c: Context, allocMiB: Long, try4GiB: Boolean, console: SpikeConsole) {
        val sm = c.getSystemService(StorageManager::class.java)
        val rows = ArrayList<Map<String, Any?>>()
        val mounts = try { File("/proc/self/mounts").readLines() } catch (_: Exception) { emptyList() }
        val volumes = sm.storageVolumes.map { v ->
            linkedMapOf<String, Any?>(
                "description" to v.getDescription(c), "primary" to v.isPrimary, "removable" to v.isRemovable,
                "emulated" to v.isEmulated, "state" to v.state, "uuid" to v.uuid,
                "mountLines" to mounts.filter { l -> v.uuid != null && l.contains(v.uuid!!) }.joinToString(" | "),
            )
        }
        volumes.forEach { console.log("volume: $it") }
        val dirs = linkedMapOf<String, File>("internal filesDir" to c.filesDir)
        c.getExternalFilesDirs(null).forEachIndexed { i, d -> if (d != null) dirs[if (i == 0) "primary external (app dir)" else "secondary volume $i (app dir)"] = d }
        val size = allocMiB * 1024 * 1024
        for ((label, dir) in dirs) {
            val free = try { StatFs(dir.absolutePath).availableBytes } catch (_: Exception) { -1L }
            val f = File(dir, "s19.bin")
            fun row(test: String, result: String, ms: Long, extra: Map<String, Any?> = emptyMap()) {
                val r = linkedMapOf<String, Any?>("volume" to label, "path" to dir.absolutePath, "freeBytes" to free, "test" to test, "result" to result, "ms" to ms) + extra
                rows += r
                console.log("$label · $test: $result (${ms} ms)")
            }
            // A failing close()/delete() (seen on a vfat SD volume: "close failed: EIO") is one more row of the
            // matrix, not the end of the spike: without this the run aborted before any result was written.
            fun guarded(test: String, block: () -> Unit) {
                try {
                    block()
                } catch (e: Throwable) {
                    row("$test — close/cleanup", "ERROR ${e.javaClass.simpleName}: ${e.message}", 0)
                }
            }
            val uuid = try { sm.getUuidForPath(dir) } catch (e: Exception) { null }
            row("getAllocatableBytes", try { if (uuid != null) sm.getAllocatableBytes(uuid).toString() else "no uuid" } catch (e: Exception) { "ERROR ${e.message}" }, 0)
            // 1. StorageManager.allocateBytes on a file descriptor
            try { f.delete() } catch (_: Throwable) { }
            guarded("allocateBytes") {
                RandomAccessFile(f, "rw").use { raf ->
                    val (r, ms) = timed { sm.allocateBytes(raf.fd, size); "ok" }
                    row("allocateBytes($allocMiB MiB)", r, ms, mapOf("allocatedBytes" to allocatedBytes(f), "length" to f.length()))
                }
            }
            try { f.delete() } catch (_: Throwable) { }
            // 2. posix_fallocate
            guarded("posix_fallocate") {
                RandomAccessFile(f, "rw").use { raf ->
                    val (r, ms) = timed { Os.posix_fallocate(raf.fd, 0, size); "ok" }
                    row("posix_fallocate($allocMiB MiB)", r, ms, mapOf("allocatedBytes" to allocatedBytes(f), "length" to f.length()))
                }
            }
            try { f.delete() } catch (_: Throwable) { }
            // 3. sparse setLength
            guarded("sparse setLength") {
                RandomAccessFile(f, "rw").use { raf ->
                    val (r, ms) = timed { raf.setLength(size); "ok" }
                    row("sparse setLength($allocMiB MiB)", r, ms, mapOf("allocatedBytes" to allocatedBytes(f), "length" to f.length()))
                }
            }
            try { f.delete() } catch (_: Throwable) { }
            // 4. far positional write, then near write, then read back
            guarded("positional write") {
                RandomAccessFile(f, "rw").use { raf ->
                    val (r, ms) = timed {
                        val ch = raf.channel
                        ch.write(ByteBuffer.wrap(ByteArray(4096) { 7 }), size - 4096)
                        ch.write(ByteBuffer.wrap(ByteArray(4096) { 9 }), 0)
                        ch.force(false)
                        val back = ByteBuffer.allocate(1)
                        ch.read(back, size - 1)
                        if (back.get(0).toInt() == 7) "ok" else "readback mismatch"
                    }
                    row("positional write at ${allocMiB} MiB then 0", r, ms, mapOf("allocatedBytes" to allocatedBytes(f)))
                }
            }
            try { f.delete() } catch (_: Throwable) { }
            // 5. beyond 4 GiB (must fail cleanly on FAT32)
            if (try4GiB) {
                if (free in 0 until (4 * GIB + 256L * 1024 * 1024)) {
                    row(">4 GiB write", "skipped: free space ${free / 1_000_000} MB", 0)
                } else {
                    guarded(">4 GiB write") {
                        RandomAccessFile(f, "rw").use { raf ->
                            val (r, ms) = timed { raf.channel.write(ByteBuffer.wrap(ByteArray(16)), 4 * GIB + 16); "ok (file > 4 GiB allowed)" }
                            row(">4 GiB write", r, ms, mapOf("allocatedBytes" to allocatedBytes(f), "length" to f.length()))
                        }
                    }
                    try { f.delete() } catch (_: Throwable) { }
                }
            }
        }
        // 6. MediaStore insert on every external volume
        if (Build.VERSION.SDK_INT >= 29) {
            for (vol in MediaStore.getExternalVolumeNames(c)) {
                val (r, ms) = timed {
                    val t = Targets.mediaStore(c, "s19-${System.nanoTime()}.bin", vol) ?: return@timed "insert returned null"
                    try {
                        t.channel.write(ByteBuffer.wrap(ByteArray(1 shl 20)), 0)
                        "ok"
                    } finally {
                        t.close()
                        t.delete()
                    }
                }
                rows += linkedMapOf("volume" to "MediaStore:$vol", "test" to "MediaStore insert + 1 MiB write", "result" to r, "ms" to ms)
                console.log("MediaStore $vol: $r")
            }
        }
        val summary = linkedMapOf<String, Any?>(
            "volumes" to volumes.joinToString(" || ") { it.toString() },
            "allocMiB" to allocMiB,
            "criterion" to SpikeCatalog.S19.passCriterion,
            "note" to "FAT32 vs exFAT is read from the mount lines when visible; otherwise type it in the e-mail with the results.",
        )
        val files = ResultWriter.write(c, "S19", summary, rows)
        console.setFiles(files)
        console.log("Saved ${files.joinToString { it.name }}")
    }
}

@Composable
fun S19Screen() {
    val context = LocalContext.current
    val console = remember { SpikeConsole.of("S19") }
    var mib by remember { mutableStateOf("1024") }
    var big by remember { mutableStateOf(false) }
    SpikeHeader(SpikeCatalog.S19)
    Field("Allocation size MiB", mib) { mib = it }
    CheckRow("Also test a write beyond 4 GiB (needs ~4.2 GB free)", big) { big = it }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !console.running.value, onClick = {
            console.launch("s19") { S19.run(context, mib.toLongOrNull() ?: 1024, big, console) }
        }) { Text("تشغيل / Run") }
    }
    SpikeFooter(SpikeCatalog.S19, console)
}
