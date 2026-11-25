package com.powerfast.downloader.r3

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PersistableBundle
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.archive.ExtractOptions
import com.powerfast.archive.ExtractResult
import com.powerfast.archive.Extractor
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.theme.PowerFastTheme
import com.powerfast.links.ForeignLists
import com.powerfast.links.LinkChecker
import com.powerfast.links.UrlPatterns
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.Settings
import com.powerfast.r3.common.Sizes
import com.powerfast.rpc.RpcConfig
import com.powerfast.stats.Period
import com.powerfast.stats.Statistics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.ZoneId

/**
 * "Desktop tools" (Team R3): batch links from a pattern, import of other managers' lists, link check,
 * safe archive extraction, the loopback remote-control server and download statistics. A thin screen over
 * the pure-JVM modules; opened from Settings.
 */
class R3ToolsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings by AppGraph.api.settings.collectAsStateWithLifecycle(initialValue = Settings())
            PowerFastTheme(theme = settings.theme, dynamicColor = settings.dynamicColor) {
                R3ToolsScreen(onBack = { finish() })
            }
        }
    }
}

private const val MAX_BATCH = 500
private const val MAX_LIST_BYTES = 4 * 1024 * 1024
private const val MAX_ARCHIVE_COPY = 4L * 1024 * 1024 * 1024

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun R3ToolsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.r3_title), modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            BatchSection()
            HorizontalDivider()
            ImportSection()
            HorizontalDivider()
            ExtractSection()
            HorizontalDivider()
            RemoteSection()
            HorizontalDivider()
            StatsSection()
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
}

@Composable
private fun Result(text: String) {
    if (text.isNotEmpty()) Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 6.dp))
}

@Composable
private fun ActionButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, enabled = enabled, modifier = Modifier.heightIn(min = 48.dp)) { Text(label) }
}

/** Batch / pattern links (B-0114) with an optional link check before adding (A-0139, B-0731). */
@Composable
private fun BatchSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pattern by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    fun expand(): List<String>? = try {
        UrlPatterns.expand(pattern.trim(), MAX_BATCH).toList()
    } catch (e: UrlPatterns.PatternException) {
        result = context.getString(R.string.r3_batch_bad, e.message ?: "")
        null
    }

    SectionTitle(stringResource(R.string.r3_batch_title))
    Note(stringResource(R.string.r3_batch_note))
    OutlinedTextField(
        value = pattern,
        onValueChange = { pattern = it },
        label = { Text(stringResource(R.string.r3_batch_label)) },
        textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        modifier = Modifier.fillMaxWidth(),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
        ActionButton(stringResource(R.string.r3_batch_preview), enabled = pattern.isNotBlank() && !busy) {
            val urls = expand()
            if (urls != null) result = context.getString(R.string.r3_batch_count, urls.size) + "\n" + urls.take(3).joinToString("\n")
        }
        ActionButton(stringResource(R.string.r3_batch_check), enabled = pattern.isNotBlank() && !busy) {
            val urls = expand()
            if (urls != null) {
                busy = true
                scope.launch {
                    val summary = withContext(Dispatchers.IO) { runCatching { LinkChecker.summarize(LinkChecker(R3.http).checkAll(urls.take(100))) }.getOrNull() }
                    busy = false
                    result = if (summary == null) context.getString(R.string.r3_failed) else context.getString(R.string.r3_check_done, summary.online, summary.offline, summary.other, Sizes.format(summary.totalBytes))
                }
            }
        }
        ActionButton(stringResource(R.string.r3_batch_add), enabled = pattern.isNotBlank() && !busy) {
            val urls = expand()
            if (urls != null) {
                busy = true
                scope.launch {
                    var added = 0
                    withContext(Dispatchers.IO) {
                        for (u in urls) if (runCatching { AppGraph.api.add(AddRequest(url = u, startPaused = true, onDuplicate = ConflictPolicy.SKIP)) }.isSuccess) added++
                    }
                    busy = false
                    result = context.getString(R.string.r3_added_paused, added, urls.size - added)
                }
            }
        }
    }
    Result(result)
}

private fun readText(context: Context, uri: Uri, limit: Int): String? = runCatching {
    context.contentResolver.openInputStream(uri)?.use { input ->
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(64 * 1024)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            if (out.size() + n > limit) return null
            out.write(buf, 0, n)
        }
        String(out.toByteArray(), Charsets.UTF_8)
    }
}.getOrNull()

private fun displayName(context: Context, uri: Uri): String {
    val name = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
    }.getOrNull() ?: uri.lastPathSegment ?: "file"
    // A provider-supplied name is only a name: no folders.
    return name.replace('\\', '/').substringAfterLast('/').ifBlank { "file" }
}

/** Import from other download managers (B-0124…B-0130, C-0356). Imported tasks are added paused (S-0026). */
@Composable
private fun ImportSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var result by rememberSaveable { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val text = withContext(Dispatchers.IO) {
                val name = displayName(context, uri)
                val body = readText(context, uri, MAX_LIST_BYTES) ?: return@withContext null
                val outcome = ForeignLists.import(body, name)
                var added = 0
                for (e in outcome.entries.take(5000)) if (runCatching { AppGraph.api.add(R3Mapping.toAddRequest(e)) }.isSuccess) added++
                context.getString(R.string.r3_import_done, outcome.format.name, added, outcome.entries.size - added + outcome.rejected) +
                    if (outcome.warnings.isEmpty()) "" else "\n" + outcome.warnings.take(3).joinToString("\n")
            }
            result = text ?: context.getString(R.string.r3_failed)
        }
    }
    SectionTitle(stringResource(R.string.r3_import_title))
    Note(stringResource(R.string.r3_import_note))
    ActionButton(stringResource(R.string.r3_import_pick)) { picker.launch(arrayOf("*/*")) }
    Result(result)
}

/** Archive extraction with safety limits (B-0508, B-0512, S-0008). Nothing that is unpacked is opened or run. */
@Composable
private fun ExtractSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var password by remember { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            val passwords = password.lines().map { it.trim() }.filter { it.isNotEmpty() }
            scope.launch {
                val text = withContext(Dispatchers.IO) { extract(context, uri, passwords) }
                busy = false
                result = text
            }
        }
    }
    SectionTitle(stringResource(R.string.r3_extract_title))
    Note(stringResource(R.string.r3_extract_note))
    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text(stringResource(R.string.r3_extract_password)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Row(modifier = Modifier.padding(top = 8.dp)) {
        ActionButton(stringResource(R.string.r3_extract_pick), enabled = !busy) { picker.launch(arrayOf("*/*")) }
    }
    Result(if (busy) stringResource(R.string.r3_working) else result)
}

private fun extract(context: Context, uri: Uri, passwords: List<String>): String {
    val work = File(context.cacheDir, "r3-extract").apply { deleteRecursively(); mkdirs() }
    val copy = File(work, displayName(context, uri))
    try {
        val copied = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                copy.outputStream().use { out ->
                    val buf = ByteArray(256 * 1024)
                    var total = 0L
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        total += n
                        if (total > MAX_ARCHIVE_COPY) return@runCatching false
                        out.write(buf, 0, n)
                    }
                }
                true
            } ?: false
        }.getOrDefault(false)
        if (!copied) return context.getString(R.string.r3_failed)
        val dest = File(context.getExternalFilesDir(null) ?: context.filesDir, "Extracted")
        val r = Extractor(ExtractOptions()).extract(copy, dest, passwords)
        return when (r.status) {
            ExtractResult.Status.OK -> context.getString(R.string.r3_extract_done, r.files.size, Sizes.format(r.bytes), dest.path)
            ExtractResult.Status.PASSWORD_REQUIRED -> context.getString(R.string.r3_extract_need_password)
            ExtractResult.Status.WRONG_PASSWORD -> context.getString(R.string.r3_extract_wrong_password)
            ExtractResult.Status.UNSUPPORTED_FORMAT -> context.getString(R.string.r3_extract_unsupported)
            ExtractResult.Status.UNSAFE -> context.getString(R.string.r3_extract_unsafe, r.message ?: "")
            else -> context.getString(R.string.r3_extract_failed, r.message ?: r.status.name)
        }
    } finally {
        work.deleteRecursively()
    }
}

/** Remote control (A-0478…A-0484): aria2-compatible JSON-RPC and REST on this device only, behind a secret. */
@Composable
private fun RemoteSection() {
    val context = LocalContext.current
    var running by remember { mutableStateOf(R3.rpcRunning()) }
    var secret by remember { mutableStateOf(R3.rpcSecret(context)) }
    var shown by remember { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf("") }

    SectionTitle(stringResource(R.string.r3_remote_title))
    Note(stringResource(R.string.r3_remote_note))
    SwitchRow(stringResource(R.string.r3_remote_switch), running) { on ->
        if (on) {
            val problem = R3.startRpc(context)
            message = if (problem == null) "" else context.getString(R.string.r3_remote_failed, problem)
        } else {
            R3.stopRpc(context)
            message = ""
        }
        running = R3.rpcRunning()
    }
    if (running) {
        Text(
            "http://127.0.0.1:${R3.rpcPort(context)}/jsonrpc",
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
            color = MaterialTheme.colorScheme.primary,
        )
    }
    Text(
        stringResource(R.string.r3_remote_secret, if (shown) secret else RpcConfig.mask(secret)),
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(vertical = 6.dp),
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ActionButton(stringResource(if (shown) R.string.r3_remote_hide else R.string.r3_remote_show)) { shown = !shown }
        ActionButton(stringResource(R.string.r3_remote_copy)) { copySensitive(context, secret) }
        ActionButton(stringResource(R.string.r3_remote_new)) {
            secret = R3.newRpcSecret(context)
            shown = false
            running = R3.rpcRunning()
        }
    }
    Result(message)
}

private fun copySensitive(context: Context, text: String) {
    val clip = ClipData.newPlainText("PowerFast", text)
    if (Build.VERSION.SDK_INT >= 24) clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
    (context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.setPrimaryClip(clip)
}

/** Statistics on past downloads (C-0407), from the current list. */
@Composable
private fun StatsSection() {
    val items by AppGraph.api.downloads.collectAsStateWithLifecycle(initialValue = emptyList())
    val summary = remember(items) { Statistics.summarize(R3Mapping.records(items), Period.ALL, System.currentTimeMillis(), ZoneId.systemDefault(), top = 3) }
    SectionTitle(stringResource(R.string.r3_stats_title))
    Text(stringResource(R.string.r3_stats_line, summary.files, Sizes.format(summary.bytes), summary.failed), style = MaterialTheme.typography.bodyMedium)
    if (summary.files > 0) {
        Text(stringResource(R.string.r3_stats_speed, Sizes.format(summary.averageBytesPerSecond)), style = MaterialTheme.typography.bodyMedium)
        for (b in summary.byHost) {
            Text("${b.key} — ${b.files} · ${Sizes.format(b.bytes)}", style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    Note(stringResource(R.string.r3_stats_note))
}
