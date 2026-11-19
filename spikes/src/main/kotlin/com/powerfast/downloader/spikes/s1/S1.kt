package com.powerfast.downloader.spikes.s1

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.spikes.CheckRow
import com.powerfast.downloader.spikes.Choice
import com.powerfast.downloader.spikes.Field
import com.powerfast.downloader.spikes.SpikeCatalog
import com.powerfast.downloader.spikes.SpikeConsole
import com.powerfast.downloader.spikes.SpikeFooter
import com.powerfast.downloader.spikes.SpikeHeader
import com.powerfast.downloader.spikes.common.OpenedTarget
import com.powerfast.downloader.spikes.common.ResultWriter
import com.powerfast.downloader.spikes.common.SpikeSettings
import com.powerfast.downloader.spikes.common.Targets
import java.io.File
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicReference

/** S1 — random-write cost through the storage back-ends (positional writers, 64 KiB chunks, final sync). */
object S1 {
    const val CHUNK = 64 * 1024
    val WRITERS = listOf(8, 16, 32)

    fun run(c: Context, sizeMiB: Long, medium: String, tree: Uri?, includeMediaStore: Boolean, console: SpikeConsole) {
        val size = sizeMiB * 1024 * 1024
        val rows = ArrayList<Map<String, Any?>>()
        val backends = ArrayList<Pair<String, () -> OpenedTarget?>>()
        backends += "direct-internal (filesDir)" to { Targets.file("direct-internal", File(c.filesDir, "s1/s1.bin")) }
        backends += "direct-app-external (FUSE)" to { c.getExternalFilesDir(null)?.let { Targets.file("app-external", File(it, "s1/s1.bin")) } }
        if (includeMediaStore) backends += "MediaStore Downloads" to { Targets.mediaStore(c, "s1-${System.nanoTime()}.bin") }
        // SAF rows run only after the folder was chosen with the «اختر مجلداً / Choose folder» button on this screen.
        if (tree != null) {
            backends += "SAF tree [$medium]" to { Targets.safCreate(c, tree, "s1-${System.nanoTime()}.bin")?.first }
        } else {
            console.log("SAF: not chosen — press «اختر مجلداً / Choose folder» before Run to measure SAF. SAF rows skipped.")
        }
        for ((name, open) in backends) {
            for (writers in WRITERS) {
                val row = linkedMapOf<String, Any?>("backend" to name, "medium" to medium, "writers" to writers, "sizeBytes" to size)
                val target = try { open() } catch (e: Exception) { row["error"] = "open: ${e.message}"; null }
                if (target == null) {
                    row.putIfAbsent("error", "not available")
                    rows += row
                    console.log("$name x$writers: ${row["error"]}")
                    continue
                }
                try {
                    row["positionalWriteWorks"] = probePositional(target)
                    val secs = writeConcurrently(target, size, writers)
                    row["seconds"] = "%.3f".format(secs)
                    row["MBps"] = "%.1f".format(size / 1e6 / secs)
                    console.log("$name x$writers: ${row["MBps"]} MB/s (incl. sync)")
                } catch (e: Exception) {
                    row["error"] = "${e.javaClass.simpleName}: ${e.message}"
                    console.log("$name x$writers: ERROR ${row["error"]}")
                } finally {
                    target.close()
                    target.delete()
                }
                rows += row
            }
        }
        val summary = linkedMapOf<String, Any?>("sizeMiB" to sizeMiB, "medium" to medium, "chunkBytes" to CHUNK)
        summary["saf"] = if (tree == null) "SAF: not chosen" else "SAF: chosen ($tree)"
        for (w in WRITERS) {
            val direct = rows.firstOrNull { it["backend"] == "direct-internal (filesDir)" && it["writers"] == w }?.get("MBps")?.toString()?.toDoubleOrNull()
            val saf = rows.firstOrNull { (it["backend"] as String).startsWith("SAF") && it["writers"] == w }?.get("MBps")?.toString()?.toDoubleOrNull()
            if (direct != null && saf != null) {
                val ratio = saf / direct
                summary["safToDirectRatio_x$w"] = "%.2f".format(ratio)
                summary["verdict_x$w"] = if (ratio >= 0.70) "PASS (>= 70%)" else "FAIL (< 70%)"
            }
        }
        summary["note"] = "The criterion compares the same medium: use the run whose SAF folder is on internal storage for the verdict; SD/OTG runs are recorded for the behaviour matrix."
        val files = ResultWriter.write(c, "S1", summary, rows)
        console.setFiles(files)
        console.log("Saved ${files.joinToString { it.name }}")
    }

    /** Writes at a far offset then near the start; true if the descriptor supports positional I/O. */
    private fun probePositional(t: OpenedTarget): String = try {
        t.channel.write(ByteBuffer.wrap(ByteArray(16) { 1 }), 1L shl 20)
        t.channel.write(ByteBuffer.wrap(ByteArray(16) { 2 }), 0)
        t.channel.position(4096)
        "yes"
    } catch (e: Exception) {
        "no (${e.javaClass.simpleName}: ${e.message})"
    }

    /** Each writer owns one contiguous region and writes it in 64 KiB chunks, like a segmented download. */
    private fun writeConcurrently(t: OpenedTarget, size: Long, writers: Int): Double {
        val region = size / writers
        val error = AtomicReference<Throwable?>(null)
        val start = System.nanoTime()
        val threads = (0 until writers).map { w ->
            Thread {
                try {
                    val buf = ByteBuffer.allocate(CHUNK)
                    val from = w * region
                    val to = if (w == writers - 1) size else from + region
                    var pos = from
                    while (pos < to && error.get() == null) {
                        val n = minOf(CHUNK.toLong(), to - pos).toInt()
                        (buf as java.nio.Buffer).clear().limit(n)
                        var p = pos
                        while (buf.hasRemaining()) p += t.channel.write(buf, p)
                        pos += n
                    }
                } catch (e: Throwable) {
                    error.compareAndSet(null, e)
                }
            }.also { it.start() }
        }
        threads.forEach { it.join() }
        error.get()?.let { throw it }
        t.channel.force(false)
        return (System.nanoTime() - start) / 1e9
    }
}

@Composable
fun S1Screen() {
    val context = LocalContext.current
    val console = remember { SpikeConsole.of("S1") }
    var size by remember { mutableStateOf(2048L) }
    var medium by remember { mutableStateOf(SpikeSettings.get(context, "s1Medium", "internal")) }
    // Not restored from an earlier session: the folder must be chosen on this screen before the SAF rows run.
    var tree by remember { mutableStateOf<Uri?>(null) }
    val lastTree = remember { SpikeSettings.get(context, "s1Tree") }
    var mediaStore by remember { mutableStateOf(true) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            SpikeSettings.put(context, "s1Tree", uri.toString())
            tree = uri
        }
    }
    SpikeHeader(SpikeCatalog.S1)
    Choice("File size", listOf(256L, 1024L, 2048L), size, { "$it MiB" + if (it == 2048L) " (required)" else " (quick check)" }) { size = it }
    Field("Medium of the SAF folder (e.g. internal, SD exFAT, OTG FAT32)", medium) {
        medium = it
        SpikeSettings.put(context, "s1Medium", it)
    }
    CheckRow("Include MediaStore Downloads", mediaStore) { mediaStore = it }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("الخطوة 1 / Step 1 — SAF folder", style = MaterialTheme.typography.labelLarge)
            Button(enabled = !console.running.value, onClick = { picker.launch(lastTree.takeIf { it.isNotEmpty() }?.let(Uri::parse)) }) {
                Text("اختر مجلداً / Choose folder")
            }
            if (tree == null) {
                Text(
                    "لم يُختر مجلد: ستُتخطّى صفوف SAF ويُسجَّل «SAF: not chosen».\nNo folder chosen: the SAF rows are skipped and the result records 'SAF: not chosen'.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Text("SAF folder: $tree", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(enabled = !console.running.value, onClick = {
            console.launch("s1") { S1.run(context, size, medium, tree, mediaStore, console) }
        }) { Text(if (console.running.value) "يعمل…" else "تشغيل / Run") }
    }
    SpikeFooter(SpikeCatalog.S1, console)
}
