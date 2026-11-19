package com.powerfast.downloader.spikes

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.spikes.common.ResultWriter
import java.io.File

/** Live log and running flag for one spike; safe to call from any thread. */
class SpikeConsole {
    val lines = mutableStateListOf<String>()
    val running = mutableStateOf(false)
    val lastFiles = mutableStateOf<List<File>>(emptyList())
    private val main = Handler(Looper.getMainLooper())

    fun log(msg: String) {
        main.post {
            lines.add(msg)
            while (lines.size > 200) lines.removeAt(0)
        }
    }

    fun setRunning(v: Boolean) = main.post { running.value = v }

    fun setFiles(f: List<File>) = main.post { lastFiles.value = f }

    /** Runs [block] on a background thread; never runs two at once. */
    fun launch(name: String, block: () -> Unit) {
        if (running.value) return
        running.value = true
        Thread({
            try {
                block()
            } catch (t: Throwable) {
                log("ERROR: ${t.javaClass.simpleName}: ${t.message}")
            } finally {
                setRunning(false)
            }
        }, name).start()
    }

    companion object {
        private val consoles = HashMap<String, SpikeConsole>()
        fun of(id: String): SpikeConsole = consoles.getOrPut(id) { SpikeConsole() }
    }
}

@Composable
fun SpikeHeader(spike: Spike) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(spike.titleAr, style = MaterialTheme.typography.titleLarge)
        Text(spike.title, style = MaterialTheme.typography.titleMedium)
        Text("Gate: ${spike.gate}", style = MaterialTheme.typography.bodySmall)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("معيار النجاح / Pass criterion", style = MaterialTheme.typography.labelLarge)
                Text(spike.passCriterion, style = MaterialTheme.typography.bodyMedium)
                Text(spike.scopeNote, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("ما يقيسه / What it measures", style = MaterialTheme.typography.labelLarge)
        Text(spike.measures, style = MaterialTheme.typography.bodySmall)
        Text("الخطوات", style = MaterialTheme.typography.labelLarge)
        Text(spike.stepsAr, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun SpikeFooter(spike: Spike, console: SpikeConsole) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val files = console.lastFiles.value.ifEmpty { ResultWriter.list(context, spike.id).take(2) }
        if (files.isNotEmpty()) {
            Text("Result files: " + files.joinToString { it.name }, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { ResultWriter.share(context, files) }) { Text("مشاركة / Share") }
                OutlinedButton(onClick = {
                    val n = ResultWriter.copyToDownloads(context, files)
                    Toast.makeText(context, "Copied $n file(s) to Download/PowerFastSpikes", Toast.LENGTH_LONG).show()
                }) { Text("نسخ إلى التنزيلات") }
            }
        }
        Text("Log", style = MaterialTheme.typography.labelLarge)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(8.dp)) {
                console.lines.takeLast(40).forEach {
                    Text(it, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace))
                }
            }
        }
    }
}

@Composable
fun Field(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true, modifier = Modifier.fillMaxWidth())
}

@Composable
fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Text(label)
    }
}

@Composable
fun <T> Choice(label: String, options: List<T>, selected: T, name: (T) -> String, onSelect: (T) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        options.forEach { o ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = o == selected, onClick = { onSelect(o) })
                Text(name(o))
            }
        }
    }
}
