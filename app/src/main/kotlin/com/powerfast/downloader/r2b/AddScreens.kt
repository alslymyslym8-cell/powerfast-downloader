package com.powerfast.downloader.r2b

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DuplicateLinkException
import com.powerfast.parity.batch.BatchPattern
import com.powerfast.parity.batch.BatchPlan
import com.powerfast.parity.capture.LinkExtractor
import com.powerfast.parity.capture.RegexTester
import com.powerfast.parity.capture.ShareCodes
import com.powerfast.parity.capture.UrlValidation
import com.powerfast.parity.grabber.GrabExport
import com.powerfast.parity.grabber.GrabFilter
import com.powerfast.parity.grabber.GrabKind
import com.powerfast.parity.grabber.GrabNotice
import com.powerfast.parity.grabber.GrabOptions
import com.powerfast.parity.grabber.GrabResult
import com.powerfast.parity.grabber.GrabbedLink
import com.powerfast.parity.grabber.Grabber
import com.powerfast.parity.grabber.PageFetcher
import com.powerfast.parity.naming.NameContext
import com.powerfast.parity.naming.NameOptions
import com.powerfast.parity.naming.NameTemplate
import com.powerfast.parity.naming.NameSanitizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

/** Adds links with the duplicate policy SKIP and reports what happened. Shared by the R2b add screens. */
internal data class AddOutcome(val added: Int, val duplicates: Int, val failed: Int)

internal suspend fun addLinks(urls: List<String>, namePrefixFolder: String? = null): AddOutcome = withContext(Dispatchers.Default) {
    var added = 0; var dup = 0; var failed = 0
    val ascii = runCatching { R2b.store.asciiNames }.getOrDefault(false)
    val template = runCatching { R2b.store.nameTemplate }.getOrDefault(NameTemplate.DEFAULT)
    urls.forEachIndexed { i, u ->
        try {
            val urlName = u.substringBefore('#').substringBefore('?').trimEnd('/').substringAfterLast('/')
            // The template needs a name with an extension; without one the engine's own naming is better.
            var name: String? = if (template != NameTemplate.DEFAULT && urlName.contains('.'))
                NameTemplate.fileName(template, NameContext(urlName, url = u, index = i + 1, epochMillis = System.currentTimeMillis(), zone = java.time.ZoneId.systemDefault()), NameOptions(asciiOnly = ascii)) else null
            // B-0150: the engine has one folder for now, so a package is marked by a name prefix.
            if (namePrefixFolder != null) name = NameSanitizer.sanitize(namePrefixFolder + " - " + (name ?: urlName), NameOptions(asciiOnly = ascii))
            AppGraph.api.add(AddRequest(url = u, fileName = name, onDuplicate = ConflictPolicy.SKIP)); added++
        } catch (e: DuplicateLinkException) { dup++ } catch (e: Exception) { failed++ }
    }
    AddOutcome(added, dup, failed)
}

/** Reads one HTML page for the grabber. Refuses to run while a proxy is set: it would not go through it (ADR-019, fail closed). */
internal object PageHttp : PageFetcher {
    const val MAX_BYTES = 4 * 1024 * 1024
    override fun fetch(url: String): String {
        require(url.startsWith("http://", true) || url.startsWith("https://", true)) { "http/https only" }
        val c = URL(url).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 15_000; c.readTimeout = 20_000; c.instanceFollowRedirects = true
            c.setRequestProperty("Accept", "text/html,application/xhtml+xml;q=0.9,*/*;q=0.5")
            val code = c.responseCode
            if (code !in 200..299) throw java.io.IOException("HTTP $code")
            val type = (c.contentType ?: "").lowercase()
            if (type.isNotEmpty() && !type.contains("html") && !type.contains("xml") && !type.startsWith("text/")) throw java.io.IOException("not a web page ($type)")
            val charset = Regex("charset=([\\w-]+)").find(type)?.groupValues?.get(1)?.let { runCatching { java.nio.charset.Charset.forName(it) }.getOrNull() } ?: Charsets.UTF_8
            val out = java.io.ByteArrayOutputStream()
            c.inputStream.use { input ->
                val buf = ByteArray(32 * 1024)
                while (out.size() < MAX_BYTES) { val n = input.read(buf); if (n < 0) break; out.write(buf, 0, n) }
            }
            return String(out.toByteArray(), charset)
        } finally { c.disconnect() }
    }
}

@Composable
internal fun GrabberScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var urls by rememberSaveable { mutableStateOf("") }
    var depth by rememberSaveable { mutableStateOf(0) }
    var sameHost by rememberSaveable { mutableStateOf(true) }
    var result by remember { mutableStateOf<GrabResult?>(null) }
    var busy by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var kinds by remember { mutableStateOf(setOf<GrabKind>()) }
    var regex by rememberSaveable { mutableStateOf("") }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var asPackage by rememberSaveable { mutableStateOf(false) }
    var grabber by remember { mutableStateOf<Grabber?>(null) }

    R2bScreen(title = stringResource(R.string.r2b_grabber_title), onBack = { grabber?.cancelled = true; onBack() }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            val r = result
            if (r == null) {
                OutlinedTextField(value = urls, onValueChange = { urls = it }, label = { Text(stringResource(R.string.r2b_grabber_urls)) }, minLines = 3,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
                R2bNote(stringResource(R.string.r2b_grabber_urls_note))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.r2b_grabber_depth), modifier = Modifier.weight(1f))
                    for (d in 0..2) FilterChip(selected = depth == d, onClick = { depth = d }, label = { Text(Fmt.num(d)) })
                }
                SwitchRow(label = stringResource(R.string.r2b_grabber_same_host), checked = sameHost) { sameHost = it }
                if (busy) { LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 8.dp)); Text(progress) }
                message?.let { R2bNote(it) }
                Button(
                    enabled = !busy && LinkExtractor.all(urls).isNotEmpty(),
                    onClick = {
                        busy = true; message = null
                        val start = LinkExtractor.all(urls, 20).map { it.url }.filter { it.startsWith("http", true) }
                        scope.launch {
                            val proxied = runCatching { AppGraph.api.settings.first().proxy != null }.getOrDefault(false)
                            if (proxied) { message = context.getString(R.string.r2b_grabber_proxy); busy = false; return@launch }
                            val g = Grabber(PageHttp, GrabOptions(maxDepth = depth, sameHostOnly = sameHost)); grabber = g
                            val res = withContext(Dispatchers.IO) { g.run(start) { pages, links -> progress = context.getString(R.string.r2b_grabber_progress, pages, links) } }
                            busy = false
                            if (res.links.isEmpty()) message = context.getString(R.string.r2b_grabber_nothing) + (res.errors.values.firstOrNull()?.let { " ($it)" } ?: "")
                            else { result = res; selected = emptySet() }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                ) { Text(stringResource(R.string.r2b_grabber_scan)) }
            } else {
                val filter = GrabFilter(kinds = kinds, regex = regex)
                val shown = remember(r, kinds, regex) { filter.apply(r.links.filter { it.kind != GrabKind.FRAME }) }
                Text(stringResource(R.string.r2b_grabber_found, shown.size, r.links.size, r.pagesRead), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                val notes = r.notices.mapNotNull { n -> when (n) {
                    GrabNotice.PAGE_LIMIT_REACHED -> stringResource(R.string.r2b_grabber_page_limit)
                    GrabNotice.LINK_LIMIT_REACHED -> stringResource(R.string.r2b_grabber_link_limit)
                    GrabNotice.SOME_PAGES_FAILED -> stringResource(R.string.r2b_grabber_failed_pages, r.errors.size)
                    else -> null } }
                for (n in notes) R2bNote(n)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (k in listOf(GrabKind.ARCHIVE, GrabKind.VIDEO, GrabKind.AUDIO, GrabKind.IMAGE, GrabKind.DOCUMENT, GrabKind.MAGNET, GrabKind.LINK))
                        FilterChip(selected = k in kinds, onClick = { kinds = if (k in kinds) kinds - k else kinds + k }, label = { Text(kindLabel(k)) })
                }
                OutlinedTextField(value = regex, onValueChange = { regex = it }, label = { Text(stringResource(R.string.r2b_regex_filter)) }, singleLine = true, isError = filter.regexInvalid,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { selected = if (selected.size == shown.size) emptySet() else shown.take(BatchPlan.SELECTION_CAP).map { it.url }.toSet() }) { Text(stringResource(R.string.action_select_all)) }
                    TextButton(onClick = { Platform.shareText(context, GrabExport.asText(shown)) }) { Text(stringResource(R.string.r2b_export_links)) }
                    TextButton(onClick = { result = null }) { Text(stringResource(R.string.r2b_grabber_again)) }
                }
                LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                    items(shown, key = { it.url }) { l -> GrabRow(l, l.url in selected) { on -> selected = if (on) (selected + l.url).let { if (it.size > BatchPlan.SELECTION_CAP) selected else it } else selected - l.url } }
                }
                SwitchRow(label = stringResource(R.string.r2b_grabber_package), checked = asPackage) { asPackage = it }
                Button(
                    enabled = selected.isNotEmpty() && !busy,
                    onClick = {
                        busy = true
                        val chosen = shown.filter { it.url in selected }
                        scope.launch {
                            val o = addLinks(chosen.map { it.url }, if (asPackage) GrabExport.packageFolder(null, chosen.first().foundOn) else null)
                            busy = false; selected = emptySet()
                            Platform.toast(context, context.getString(R.string.r2b_intake_result, o.added, o.duplicates, o.failed))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                ) { Text(stringResource(R.string.r2b_intake_add, selected.size)) }
                R2bNote(stringResource(R.string.r2b_selection_cap, BatchPlan.SELECTION_CAP))
            }
        }
    }
}

@Composable
private fun kindLabel(k: GrabKind): String = stringResource(when (k) {
    GrabKind.ARCHIVE -> R.string.r2b_kind_archive; GrabKind.VIDEO -> R.string.r2b_kind_video; GrabKind.AUDIO -> R.string.r2b_kind_audio
    GrabKind.IMAGE -> R.string.r2b_kind_image; GrabKind.DOCUMENT -> R.string.r2b_kind_document; GrabKind.MAGNET -> R.string.r2b_kind_magnet
    else -> R.string.r2b_kind_link })

@Composable
private fun GrabRow(l: GrabbedLink, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange)) {
        Checkbox(checked = checked, onCheckedChange = null)
        Column(Modifier.padding(start = 8.dp).weight(1f)) {
            LtrText(l.name, maxLines = 1)
            Text(kindLabel(l.kind) + (if (l.text.isNotBlank()) " · " + l.text else ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
internal fun PatternScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pattern by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val preview = remember(pattern) { runCatching { if (pattern.isBlank()) null else BatchPattern.preview(pattern.trim(), cap = BatchPlan.SELECTION_CAP) } }
    R2bScreen(title = stringResource(R.string.r2b_pattern_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            OutlinedTextField(value = pattern, onValueChange = { pattern = it }, label = { Text(stringResource(R.string.r2b_pattern_field)) }, isError = preview.isFailure,
                textStyle = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            R2bNote(stringResource(R.string.r2b_pattern_help))
            val p = preview.getOrNull()
            if (preview.isFailure) R2bNote(stringResource(R.string.r2b_pattern_bad))
            if (p != null) {
                Text(stringResource(R.string.r2b_pattern_count, p.total.toString()), style = MaterialTheme.typography.titleSmall)
                if (p.capped) R2bNote(stringResource(R.string.r2b_pattern_capped, p.cap))
                for (l in p.first) LtrText(l, small = true, maxLines = 2)
                if (p.last != null) { Text("…"); LtrText(p.last!!, small = true, maxLines = 2) }
                val valid = p.first.all { UrlValidation.check(it) == null }
                if (!valid) R2bNote(stringResource(R.string.r2b_pattern_not_links))
                SwitchRow(label = stringResource(R.string.r2b_grabber_package), checked = group) { group = it }
                Button(
                    enabled = valid && !busy && p.produced > 0,
                    onClick = {
                        busy = true
                        val list = BatchPattern.expand(pattern.trim(), BatchPlan.SELECTION_CAP)
                        scope.launch {
                            val o = addLinks(list, if (group) GrabExport.packageFolder(null, list.first()) else null)
                            busy = false
                            Platform.toast(context, context.getString(R.string.r2b_intake_result, o.added, o.duplicates, o.failed))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                ) { Text(stringResource(R.string.r2b_intake_add, p.produced)) }
            }
        }
    }
}

private fun clipboardText(context: Context): String? {
    val cm = context.getSystemService(ClipboardManager::class.java) ?: return null
    val clip = runCatching { cm.primaryClip }.getOrNull() ?: return null
    if (clip.itemCount == 0) return null
    return (0 until clip.itemCount).mapNotNull { clip.getItemAt(it).coerceToText(context)?.toString() }.joinToString("\n")
}

/** B-0032 multi-link clipboard import and S-0009 share-code recognition; the clipboard is read only on the user's tap. */
@Composable
internal fun PasteLinksScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var text by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val hits = remember(text) { ShareCodes.recognise(text, 500) }
    val links = hits.mapNotNull { it.asLink }.distinct()
    R2bScreen(title = stringResource(R.string.r2b_paste_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            OutlinedButton(onClick = { text = clipboardText(context) ?: "" }, modifier = Modifier.padding(top = 12.dp)) { Text(stringResource(R.string.r2b_paste_button)) }
            OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text(stringResource(R.string.r2b_paste_field)) }, minLines = 4, maxLines = 10,
                textStyle = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            Text(stringResource(R.string.r2b_intake_found, links.size), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
            val hashes = hits.count { it.kind == ShareCodes.Kind.INFO_HASH }
            if (hashes > 0) R2bNote(stringResource(R.string.r2b_paste_hashes, hashes))
            for (l in links.take(20)) LtrText(l, small = true, maxLines = 1)
            R2bNote(stringResource(R.string.r2b_paste_note))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = links.isNotEmpty() && !busy,
                    onClick = {
                        busy = true
                        scope.launch {
                            val web = links.filter { !it.startsWith("magnet:", true) }
                            val o = addLinks(web.take(2000))
                            busy = false
                            Platform.toast(context, context.getString(R.string.r2b_intake_result, o.added, o.duplicates, o.failed))
                        }
                    },
                ) { Text(stringResource(R.string.r2b_intake_add, links.count { !it.startsWith("magnet:", true) })) }
                OutlinedButton(enabled = links.isNotEmpty(), onClick = {
                    var s = R2b.store.savedLinks; val now = System.currentTimeMillis()
                    for (l in links.filter { !it.startsWith("magnet:", true) }) s = s.add(l, "", now)
                    R2b.store.savedLinks = s
                    Platform.toast(context, context.getString(R.string.r2b_saved_done))
                }) { Text(stringResource(R.string.r2b_save_for_later)) }
            }
        }
    }
}

/** B-0028 saved links for later. */
@Composable
internal fun SavedLinksScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf(R2b.store.savedLinks) }
    R2bScreen(title = stringResource(R.string.r2b_saved_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            if (saved.entries.isEmpty()) R2bNote(stringResource(R.string.r2b_saved_empty))
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                items(saved.entries, key = { it.url }) { e ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        if (e.title.isNotBlank()) Text(e.title, maxLines = 1)
                        LtrText(e.url, small = true, maxLines = 2)
                        Row {
                            TextButton(onClick = { scope.launch { val o = addLinks(listOf(e.url)); if (o.added + o.duplicates > 0) { saved = saved.remove(e.url); R2b.store.savedLinks = saved }
                                Platform.toast(context, context.getString(R.string.r2b_intake_result, o.added, o.duplicates, o.failed)) } }) { Text(stringResource(R.string.r2b_download)) }
                            TextButton(onClick = { Platform.copyText(context, "link", e.url) }) { Text(stringResource(R.string.action_copy_link)) }
                            TextButton(onClick = { saved = saved.remove(e.url); R2b.store.savedLinks = saved }) { Text(stringResource(R.string.action_delete)) }
                        }
                    }
                }
            }
        }
    }
}

/** B-0026 file types for capture, S-0067 regex tester, S-0075 site opt-out. */
@Composable
internal fun CaptureRulesScreen(onBack: () -> Unit) {
    val store = R2b.store
    var extensions by rememberSaveable { mutableStateOf(store.captureExtensions) }
    var optOut by rememberSaveable { mutableStateOf(store.optOut.encode()) }
    var rules by rememberSaveable { mutableStateOf(store.captureRegexRules.replace('\t', '=')) }
    var pattern by rememberSaveable { mutableStateOf("") }
    var samples by rememberSaveable { mutableStateOf("") }
    val outcome = remember(pattern, samples) { RegexTester.test(pattern, samples.lines()) }
    fun save() {
        store.captureExtensions = extensions.split(' ', ',', '\n').map { it.trim().trimStart('.').lowercase() }.filter { it.isNotEmpty() }.distinct().joinToString(" ")
        store.optOut = com.powerfast.parity.capture.SiteOptOut.decode(optOut)
        store.captureRegexRules = rules.lines().mapNotNull { l -> val i = l.indexOf('='); if (i <= 0 || com.powerfast.parity.capture.CaptureRules.compile(l.substring(i + 1).trim()) == null) null else l.substring(0, i).trim() + "\t" + l.substring(i + 1).trim() }.joinToString("\n")
    }
    R2bScreen(title = stringResource(R.string.r2b_capture_title), onBack = { save(); onBack() }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            val ltr = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)
            OutlinedTextField(value = extensions, onValueChange = { extensions = it }, label = { Text(stringResource(R.string.r2b_capture_types)) }, minLines = 3, textStyle = ltr, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            R2bNote(stringResource(R.string.r2b_capture_types_note))
            OutlinedTextField(value = rules, onValueChange = { rules = it }, label = { Text(stringResource(R.string.r2b_capture_rules)) }, minLines = 2, textStyle = ltr, modifier = Modifier.fillMaxWidth())
            R2bNote(stringResource(R.string.r2b_capture_rules_note))
            OutlinedTextField(value = optOut, onValueChange = { optOut = it }, label = { Text(stringResource(R.string.r2b_capture_optout)) }, minLines = 2, textStyle = ltr, modifier = Modifier.fillMaxWidth())
            R2bNote(stringResource(R.string.r2b_capture_optout_note))
            com.powerfast.downloader.ui.common.SectionTitle(stringResource(R.string.r2b_regex_tester))
            OutlinedTextField(value = pattern, onValueChange = { pattern = it }, label = { Text(stringResource(R.string.r2b_regex_pattern)) }, singleLine = true, isError = pattern.isNotBlank() && outcome.error != null, textStyle = ltr, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = samples, onValueChange = { samples = it }, label = { Text(stringResource(R.string.r2b_regex_samples)) }, minLines = 3, textStyle = ltr, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            if (pattern.isNotBlank()) {
                if (outcome.error != null) R2bNote(stringResource(R.string.r2b_regex_error, outcome.error ?: ""))
                else Text(stringResource(R.string.r2b_regex_result, outcome.matchedCount, outcome.lines.size), style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 8.dp))
                for (l in outcome.lines.take(50)) LtrText((if (l.matched) "✓ " else "✗ ") + l.text + (if (l.groups.isNotEmpty()) "  → " + l.groups.joinToString(" | ") else ""), small = true, maxLines = 2)
            }
        }
    }
}
