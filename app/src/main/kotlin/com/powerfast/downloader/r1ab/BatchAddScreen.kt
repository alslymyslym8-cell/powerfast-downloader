package com.powerfast.downloader.r1ab

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.r1ab.BatchPattern
import com.powerfast.core.r1ab.Categories
import com.powerfast.core.r1ab.FolderNames
import com.powerfast.core.r1ab.HeaderLines
import com.powerfast.core.r1ab.LinkLines
import com.powerfast.core.r1ab.Numerals
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.ChoiceDialog
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.model.AddRequest
import com.powerfast.model.CompletionAction
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DuplicateLinkException
import com.powerfast.model.NetworkRule
import com.powerfast.model.Settings
import com.powerfast.model.TaskOptions
import com.powerfast.torrent.TorrentSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_FILE_BYTES = 2 * 1024 * 1024

/** Reads a link-list file through the content resolver (A-0208: no storage permission), at most 2 MiB. */
internal fun readLinkFile(context: Context, uri: Uri): String? = runCatching {
    // SECURITY: a file:// URI from another app must not make us read our own private files.
    if (uri.scheme.equals("file", ignoreCase = true)) {
        val path = java.io.File(uri.path ?: return@runCatching null).canonicalPath
        val own = java.io.File(context.applicationInfo.dataDir).canonicalPath
        if (path == own || path.startsWith(own + java.io.File.separator)) return@runCatching null
    }
    context.contentResolver.openInputStream(uri)?.use { input ->
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        while (out.size() < MAX_FILE_BYTES) {
            val n = input.read(buf, 0, minOf(buf.size, MAX_FILE_BYTES - out.size()))
            if (n < 0) break
            out.write(buf, 0, n)
        }
        com.powerfast.core.ops.LinkListParser.decode(out.toByteArray())
    }
}.getOrNull()

/**
 * Batch add and import (B-0063 one link per line, B-0110/B-0111 patterns, B-0118 sort / delete duplicates / stop,
 * B-0069/B-0093 folder, category and recent folders, A-0246 proxy, A-0272 custom headers, B-0653 action after
 * completion). Also where multi-item shares, link-list files and the intent API land: nothing is added before
 * the user presses Add.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchAddScreen(intent: Intent?, settings: Settings, onBack: () -> Unit) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val o by api.options.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    fun n(v: Int): String = com.powerfast.downloader.ui.common.Fmt.num(v) // D-118: Team C's digit style

    var text by rememberSaveable { mutableStateOf("") }
    var names by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var folder by rememberSaveable { mutableStateOf<String?>(null) }
    var saveDefault by rememberSaveable { mutableStateOf(false) }
    var headersText by rememberSaveable { mutableStateOf("") }
    var pageUrl by rememberSaveable { mutableStateOf("") }
    var proxy by rememberSaveable { mutableStateOf("") }
    var onComplete by rememberSaveable { mutableStateOf("") }
    var wifiOnly by rememberSaveable { mutableStateOf(false) }
    var startPaused by rememberSaveable { mutableStateOf(false) }
    /** Everything in this batch goes to the private folder. */
    var private by rememberSaveable { mutableStateOf(false) }
    var force by rememberSaveable { mutableStateOf(false) }
    var more by rememberSaveable { mutableStateOf(false) }
    var loaded by rememberSaveable { mutableStateOf(false) }
    var reading by remember { mutableStateOf(false) }
    var patternOpen by remember { mutableStateOf(false) }
    var sortOpen by remember { mutableStateOf(false) }
    var proxyOpen by remember { mutableStateOf(false) }
    var completeOpen by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    var progress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var result by remember { mutableStateOf<String?>(null) }

    fun append(extra: String) {
        text = (if (text.isBlank()) "" else text.trimEnd('\n') + "\n") + extra.trim('\n')
    }

    // What the intent brought: shared links, ADM-style list, headers, folder, link-list files.
    LaunchedEffect(intent) {
        if (loaded || intent == null) return@LaunchedEffect
        loaded = true
        intent.getStringExtra(R1ab.EXTRA_TEXT)?.let { append(it) }
        intent.getStringExtra(R1ab.EXTRA_PAGE)?.let { pageUrl = it }
        val payload = R1ab.parse(intent) ?: return@LaunchedEffect
        append((payload.entries.map { it.url } + payload.magnets).joinToString("\n"))
        names = names + payload.entries.mapNotNull { e -> e.fileName?.let { e.url to it } }
        payload.folder?.let { folder = it }
        if (payload.headers.isNotEmpty()) {
            headersText = HeaderLines.format(payload.headers)
            more = true
        }
        if (payload.files.isNotEmpty()) {
            reading = true
            for (u in payload.files) {
                if (!isActive) break
                val t = withContext(Dispatchers.IO) { readLinkFile(context, u) }
                if (t != null) append(t) else Platform.toast(context, context.getString(R.string.r1ab_batch_file_failed))
            }
            reading = false
        }
    }

    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            job = scope.launch {
                reading = true
                val t = withContext(Dispatchers.IO) { readLinkFile(context, uri) }
                if (t != null) append(t) else Platform.toast(context, context.getString(R.string.r1ab_batch_file_failed))
                reading = false
            }
        }
    }

    val lines = remember(text) { LinkLines.parse(text) }
    val valid = lines.count { it.kind != LinkLines.Kind.INVALID }
    val invalid = lines.filter { it.kind == LinkLines.Kind.INVALID }
    val duplicates = lines.size - LinkLines.dedupe(lines).size
    val parsedHeaders = remember(headersText) { HeaderLines.parse(headersText) }
    val busy = progress != null

    R1abScaffold(title = stringResource(R.string.r1ab_batch_title), onBack = onBack) {
        Note(stringResource(R.string.r1ab_batch_intro))
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text(stringResource(R.string.r1ab_batch_links)) },
            placeholder = { Text("https://example.com/file-1.zip\nhttps://example.com/file-2.zip") },
            textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            minLines = 5,
            maxLines = 12,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            stringResource(R.string.r1ab_batch_counts, n(valid), n(invalid.size), n(duplicates)),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
        )
        if (reading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        // B-0063: invalid lines are shown, not dropped silently.
        if (invalid.isNotEmpty()) {
            Text(stringResource(R.string.r1ab_batch_invalid_title), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
            invalid.take(5).forEach { l ->
                Text(
                    "${n(l.number)}: ${l.text.take(80)}",
                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            if (invalid.size > 5) Note(stringResource(R.string.r1ab_batch_invalid_more, n(invalid.size - 5)))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            OutlinedButton(enabled = !busy, onClick = {
                val cm = context.getSystemService(android.content.ClipboardManager::class.java)
                val clip = runCatching { cm?.primaryClip }.getOrNull()
                val t = if (clip != null && clip.itemCount > 0) clip.getItemAt(0).coerceToText(context)?.toString() else null
                if (!t.isNullOrBlank()) append(t)
            }) { Text(stringResource(R.string.add_paste)) }
            OutlinedButton(enabled = !busy, onClick = { patternOpen = true }) { Text(stringResource(R.string.r1ab_batch_pattern)) }
            OutlinedButton(enabled = !busy, onClick = { runCatching { pickFile.launch(arrayOf("text/*", "application/json", "application/octet-stream")) } }) {
                Text(stringResource(R.string.r1ab_batch_file))
            }
            OutlinedButton(enabled = !busy && lines.size > 1, onClick = { sortOpen = true }) { Text(stringResource(R.string.r1ab_batch_sort)) }
            OutlinedButton(enabled = !busy && lines.size > 1, onClick = { text = com.powerfast.core.unique.OneVersion.choose(lines) { l -> names[l.text] ?: android.net.Uri.decode(l.text.trim().substringBefore('?')) }.joinToString("\n") { it.text } }) { Text(stringResource(R.string.uq_one_version)) }
            OutlinedButton(enabled = !busy && duplicates > 0, onClick = { text = LinkLines.dedupe(lines).joinToString("\n") { it.text } }) {
                Text(stringResource(R.string.r1ab_batch_dedupe))
            }
            OutlinedButton(enabled = !busy && invalid.isNotEmpty(), onClick = { text = lines.filter { it.kind != LinkLines.Kind.INVALID }.joinToString("\n") { it.text } }) {
                Text(stringResource(R.string.r1ab_batch_drop_invalid))
            }
            // B-0118 "Stop": halts reading a file or the adding loop.
            OutlinedButton(enabled = reading || busy, onClick = { job?.cancel(); reading = false; progress = null }) { Text(stringResource(R.string.r1ab_batch_stop)) }
        }

        // ---- folder and category (B-0069, B-0093) ----
        SectionTitle(stringResource(R.string.r1ab_folder_title))
        val effectiveFolder = folder
        Text(
            "Download/PowerFast" + when {
                effectiveFolder != null && effectiveFolder.isNotEmpty() -> "/$effectiveFolder"
                // D-118: Team C's cataloguing decides the type folder.
                effectiveFolder == null && com.powerfast.downloads.r1ac.R1acStore.cataloguing(context) -> "/" + stringResource(R.string.r1ab_folder_by_type)
                effectiveFolder == null && o.defaultFolder.isNotEmpty() -> "/${o.defaultFolder}"
                else -> ""
            },
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        )
        OutlinedTextField(
            value = folder.orEmpty(),
            onValueChange = { v -> folder = v.takeIf { it.isNotEmpty() } },
            label = { Text(stringResource(R.string.r1ab_folder_label)) },
            singleLine = true,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = folder == null, onClick = { folder = null }, label = { Text(stringResource(R.string.r1ab_folder_default)) })
            // D-118: the chips are Team C's categories (custom ones first, then the built-in list and "Others").
            val cats = remember { com.powerfast.downloads.r1ac.R1acStore.customCategories(context) + com.powerfast.downloads.r1ac.Categories.builtIn + com.powerfast.downloads.r1ac.Categories.others }
            cats.forEach { c ->
                FilterChip(selected = folder == c.folder, onClick = { folder = c.folder }, label = { Text(com.powerfast.downloader.r1ac.categoryName(context, c)) })
            }
        }
        if (o.recentFolders.isNotEmpty()) {
            Text(stringResource(R.string.r1ab_folder_recent), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                o.recentFolders.forEach { f -> FilterChip(selected = folder == f, onClick = { folder = f }, label = { Text(f) }) }
            }
        }
        SwitchRow(stringResource(R.string.r1ab_folder_save_default), saveDefault, enabled = !folder.isNullOrBlank()) { saveDefault = it }

        // ---- options for these downloads ----
        TextButton(onClick = { more = !more }) { Text(stringResource(if (more) R.string.r1ab_batch_less else R.string.r1ab_batch_more)) }
        if (more) {
            SwitchRow(stringResource(R.string.r1ab_batch_wifi_only), wifiOnly) { wifiOnly = it }
            SwitchRow(stringResource(R.string.add_start_paused), startPaused) { startPaused = it }
            SwitchRow(stringResource(R.string.r1ab_force), force, supporting = stringResource(R.string.r1ab_force_note)) { force = it }
            val proxyDefault = stringResource(R.string.r1ab_proxy_default)
            val proxyDirect = stringResource(R.string.r1ab_proxy_direct)
            ClickRow(stringResource(R.string.r1ab_proxy_title), when (proxy) { "" -> proxyDefault; "direct" -> proxyDirect; else -> proxy }, stringResource(R.string.r1ab_proxy_note)) { proxyOpen = true }
            val completeDefault = stringResource(R.string.r1ab_complete_default)
            ClickRow(
                stringResource(R.string.r1ab_on_complete),
                CompletionAction.entries.firstOrNull { it.name == onComplete }?.let { completionLabel(it) } ?: completeDefault,
            ) { completeOpen = true }
            OutlinedTextField(
                value = pageUrl,
                onValueChange = { pageUrl = it },
                label = { Text(stringResource(R.string.r1ab_page_url)) },
                supportingText = { Text(stringResource(R.string.r1ab_page_url_note)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
            )
            // B-0098: open the page the link came from.
            if (LinkLines.validHttp(pageUrl.trim())) {
                TextButton(onClick = { R1ab.openInBrowser(context, pageUrl.trim()) }) { Text(stringResource(R.string.r1ab_open_page)) }
            }
            OutlinedTextField(
                value = headersText,
                onValueChange = { headersText = it },
                label = { Text(stringResource(R.string.r1ab_headers)) },
                placeholder = { Text("Authorization: Bearer …\nAccept-Language: ar") },
                supportingText = {
                    Text(
                        if (parsedHeaders.rejected.isEmpty()) stringResource(R.string.r1ab_headers_note)
                        else stringResource(R.string.r1ab_headers_bad, parsedHeaders.rejected.first().take(40)),
                    )
                },
                isError = parsedHeaders.rejected.isNotEmpty(),
                textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                minLines = 2,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        com.powerfast.downloader.vault.SaveChoice(private) { private = it }
        if (private) Text(stringResource(R.string.private_not_torrents), style = MaterialTheme.typography.bodySmall)

        progress?.let { (done, total) ->
            LinearProgressIndicator(progress = { if (total == 0) 0f else done.toFloat() / total }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            Text(stringResource(R.string.r1ab_batch_progress, n(done), n(total)), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
        result?.let { Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite }) }

        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp, androidx.compose.ui.Alignment.End)) {
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.action_close)) }
            Button(
                enabled = valid > 0 && !busy && !reading && parsedHeaders.rejected.isEmpty(),
                modifier = Modifier.heightIn(min = 48.dp),
                onClick = {
                    val todo = LinkLines.dedupe(lines).filter { it.kind != LinkLines.Kind.INVALID }
                    val headers = LinkedHashMap(parsedHeaders.headers)
                    val page = pageUrl.trim().takeIf { LinkLines.validHttp(it) }
                    if (page != null && headers.keys.none { it.equals("Referer", ignoreCase = true) }) headers["Referer"] = page
                    val chosenFolder = folder?.let { FolderNames.clean(it) }
                    val request = { url: String ->
                        AddRequest(
                            url = url,
                            fileName = names[url],
                            headers = headers,
                            networkRule = if (wifiOnly) NetworkRule.WIFI_ONLY else null,
                            startPaused = startPaused,
                            proxyName = proxy.takeIf { it.isNotEmpty() },
                            // Several links at once cannot ask one by one: an existing link is skipped and counted.
                            onDuplicate = ConflictPolicy.SKIP,
                            privateFolder = private,
                        )
                    }
                    val options = TaskOptions(
                        folder = chosenFolder,
                        onComplete = CompletionAction.entries.firstOrNull { it.name == onComplete },
                        pageUrl = page,
                        force = force,
                    )
                    job = scope.launch {
                        var added = 0
                        var skipped = 0
                        var failed = 0
                        progress = 0 to todo.size
                        var pickerOpened = false
                        for ((i, line) in todo.withIndex()) {
                            if (!isActive) break
                            val url = line.url ?: continue
                            try {
                                // Integration R1 (bug-streams open point): an HLS/DASH link never skips the quality picker.
                                // The first one opens the picker; later ones are queued and end as "Choose quality" in
                                // Details (bug-discovery STREAM_DETAIL), never as a plain playlist file.
                                if (line.kind != LinkLines.Kind.MAGNET && !pickerOpened &&
                                    com.powerfast.downloader.integration.StreamHandoff.isManifest(url, null, line.fileName)) {
                                    com.powerfast.downloader.integration.StreamHandoff.openPicker(context, com.powerfast.downloader.integration.StreamHandoff.Pending(url, request(url).headers, line.fileName, private))
                                    pickerOpened = true
                                    added++
                                    progress = (i + 1) to todo.size
                                    continue
                                }
                                if (line.kind == LinkLines.Kind.MAGNET) AppGraph.torrents.add(TorrentSource.Magnet(url)) else api.add(request(url), options)
                                added++
                            } catch (e: DuplicateLinkException) {
                                skipped++
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                failed++
                            }
                            progress = (i + 1) to todo.size
                        }
                        if (saveDefault && !chosenFolder.isNullOrEmpty()) api.updateOptions { it.copy(defaultFolder = chosenFolder) }
                        progress = null
                        result = context.getString(R.string.r1ab_batch_result, n(added), n(skipped), n(failed))
                        if (failed == 0 && added > 0) text = ""
                    }
                },
            ) { Text(stringResource(R.string.r1ab_batch_add, n(valid - duplicates.coerceAtMost(valid)))) }
        }
    }

    if (patternOpen) {
        PatternDialog(onDismiss = { patternOpen = false }, onLinks = { append(it.joinToString("\n")) })
    }
    if (sortOpen) {
        ChoiceDialog(
            title = stringResource(R.string.r1ab_batch_sort),
            options = listOf(
                LinkLines.Sort.ORIGINAL to stringResource(R.string.r1ab_sort_original),
                LinkLines.Sort.URL to stringResource(R.string.r1ab_sort_url),
                LinkLines.Sort.NAME to stringResource(R.string.r1ab_sort_name),
                LinkLines.Sort.HOST to stringResource(R.string.r1ab_sort_host),
            ),
            selected = LinkLines.Sort.ORIGINAL,
            onSelect = { by -> text = LinkLines.sort(lines, by).joinToString("\n") { it.text } },
            onDismiss = { sortOpen = false },
        )
    }
    if (proxyOpen) {
        ChoiceDialog(
            title = stringResource(R.string.r1ab_proxy_title),
            options = listOf("" to stringResource(R.string.r1ab_proxy_default), "direct" to stringResource(R.string.r1ab_proxy_direct)) + settings.proxies.map { it.name to it.name },
            selected = proxy,
            onSelect = { proxy = it },
            onDismiss = { proxyOpen = false },
        )
    }
    if (completeOpen) {
        ChoiceDialog(
            title = stringResource(R.string.r1ab_on_complete),
            options = listOf("" to stringResource(R.string.r1ab_complete_default)) + CompletionAction.entries.map { it.name to completionLabel(it) },
            selected = onComplete,
            onSelect = { onComplete = it },
            onDismiss = { completeOpen = false },
        )
    }
}

@Composable
internal fun categoryLabel(c: Categories.Category): String = stringResource(
    when (c) {
        Categories.Category.VIDEO -> R.string.r1ab_cat_video
        Categories.Category.MUSIC -> R.string.r1ab_cat_music
        Categories.Category.IMAGES -> R.string.r1ab_cat_images
        Categories.Category.DOCUMENTS -> R.string.r1ab_cat_documents
        Categories.Category.ARCHIVES -> R.string.r1ab_cat_archives
        Categories.Category.APPS -> R.string.r1ab_cat_apps
        Categories.Category.OTHER -> R.string.r1ab_cat_other
    },
)

/** B-0110 / B-0111: a link with * and a number range (zero-padded to a width) or a letter range; or inline [1-20] / [a-f]. */
@Composable
private fun PatternDialog(onDismiss: () -> Unit, onLinks: (List<String>) -> Unit) {
    var template by rememberSaveable { mutableStateOf("") }
    var from by rememberSaveable { mutableStateOf("1") }
    var to by rememberSaveable { mutableStateOf("10") }
    var width by rememberSaveable { mutableStateOf("") }
    val unknown = stringResource(R.string.r1ab_pattern_error)
    val tooMany = stringResource(R.string.r1ab_pattern_too_many)
    val preview: Result<List<String>> = remember(template, from, to, width) {
        runCatching {
            val t = template.trim()
            val a = Numerals.toLatin(from.trim())
            val b = Numerals.toLatin(to.trim())
            when {
                !LinkLines.validHttp(t.replace("*", "1").replace("[", "").replace("]", "")) -> throw IllegalArgumentException(unknown)
                BatchPattern.hasInlineRange(t) -> BatchPattern.expandInline(t)
                a.length == 1 && b.length == 1 && a[0].isLetter() && b[0].isLetter() -> BatchPattern.expandLetters(t, a[0], b[0])
                else -> BatchPattern.expandNumbers(
                    t, a.toLongOrNull() ?: throw IllegalArgumentException(unknown), b.toLongOrNull() ?: throw IllegalArgumentException(unknown),
                    width = Numerals.toLatin(width.trim()).toIntOrNull() ?: if (a.length > 1 && a.startsWith("0")) a.length else 0,
                )
            }
        }
    }
    val links = preview.getOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.r1ab_batch_pattern), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.r1ab_pattern_note), style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = template,
                    onValueChange = { template = it },
                    label = { Text(stringResource(R.string.r1ab_pattern_link)) },
                    placeholder = { Text("https://example.com/part*.zip") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = from, onValueChange = { from = it }, label = { Text(stringResource(R.string.r1ab_pattern_from)) }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = to, onValueChange = { to = it }, label = { Text(stringResource(R.string.r1ab_pattern_to)) }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(
                        value = width, onValueChange = { width = it }, label = { Text(stringResource(R.string.r1ab_pattern_width)) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f),
                    )
                }
                if (template.isNotBlank()) {
                    if (links != null) {
                        Text(stringResource(R.string.r1ab_pattern_count, links.size.toString()), style = MaterialTheme.typography.labelLarge)
                        (links.take(2) + if (links.size > 2) listOf("…", links.last()) else emptyList()).forEach {
                            Text(it, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), maxLines = 1)
                        }
                    } else {
                        val e = preview.exceptionOrNull()
                        Text(if (e is BatchPattern.TooManyException) tooMany else unknown, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = { TextButton(enabled = !links.isNullOrEmpty(), onClick = { links?.let(onLinks); onDismiss() }) { Text(stringResource(R.string.r1ab_pattern_add)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
