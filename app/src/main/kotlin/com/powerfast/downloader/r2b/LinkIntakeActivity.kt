package com.powerfast.downloader.r2b

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.MainActivity
import com.powerfast.downloader.R
import com.powerfast.model.AddRequest
import com.powerfast.model.ConflictPolicy
import com.powerfast.model.DuplicateLinkException
import com.powerfast.model.NetworkRule
import com.powerfast.parity.batch.BatchPlan
import com.powerfast.parity.capture.IntentSpec
import com.powerfast.parity.capture.LinkExtractor
import com.powerfast.parity.capture.LinkKind
import com.powerfast.parity.capture.UrlValidation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Entry point for links that arrive in ways the main activity does not take (Team R2b):
 * selected text (PROCESS_TEXT, B-0009), a shared text file of links (B-0010), "Download now" in the share
 * sheet (B-0012), ftp:// and sftp:// links (B-0004, B-0005), powerfast://add deep links (C-0443) and the named
 * intent extras of [IntentSpec] (B-0159, B-0161, C-0455…C-0457, C-0461).
 *
 * Nothing is added without the user seeing the list, unless the user switched on "other apps may add without
 * asking" and the caller set the background flag. Shared files are read as text only, at most 1 MiB.
 */
class LinkIntakeActivity : ComponentActivity() {

    data class Intake(val request: IntentSpec.Request, val immediate: Boolean, val fromApi: Boolean)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val intake = runCatching { read(intent) }.getOrNull()
        if (intake == null || (intake.request.entries.isEmpty() && intake.request.rejected.isEmpty())) {
            toast(getString(R.string.r2b_intake_no_links)); finish(); return
        }
        val entries = intake.request.entries
        // One plain web link and nothing special: the normal add sheet is the better editor.
        val single = entries.singleOrNull()
        if (single != null && !intake.immediate && intake.request.headers.isEmpty() && LinkExtractor.kindOf(single.url).let { it == LinkKind.HTTP || it == LinkKind.MAGNET } &&
            (!intake.fromApi || intake.request.showEditor) && single.name == null) {
            startActivity(Intent(this, MainActivity::class.java).setAction(Intent.ACTION_VIEW).setData(Uri.parse(single.url)))
            finish(); return
        }
        val silentApi = intake.fromApi && intake.request.background && !intake.request.forceEditor && R2bPrefs.allowSilentAdds(this)
        // "Download now" with exactly one web link: the user already chose to skip the editor.
        val now = intake.immediate && single != null && LinkExtractor.kindOf(single.url) == LinkKind.HTTP
        if (silentApi || now) {
            val app = applicationContext
            kotlinx.coroutines.GlobalScope.launch(Dispatchers.Default) { addAll(intake.request, entries.map { it.url }.toSet()) }
            toast(app.getString(R.string.r2b_intake_adding, entries.size)); finish(); return
        }
        setContent { R2bTheme { IntakeScreen(intake) } }
    }

    private fun toast(text: String) = android.widget.Toast.makeText(this, text, android.widget.Toast.LENGTH_SHORT).show()

    private fun read(intent: Intent?): Intake? {
        intent ?: return null
        val alias = intent.component?.className.orEmpty()
        return when (intent.action) {
            Intent.ACTION_PROCESS_TEXT -> fromText(intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString(), false)
            Intent.ACTION_SEND -> {
                @Suppress("DEPRECATION") val stream = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                val text = if (stream != null) readText(stream) else intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
                fromText(text, alias.endsWith("DownloadNowAlias"))
            }
            Intent.ACTION_VIEW -> {
                val data = intent.dataString ?: return null
                if (data.startsWith(IntentSpec.SCHEME + "://", true)) Intake(IntentSpec.parse(emptyMap(), data), false, true) else fromText(data, false)
            }
            IntentSpec.ACTION_ADD -> {
                val raw = HashMap<String, Any?>()
                val extras = intent.extras
                if (extras != null) for (k in extras.keySet()) {
                    @Suppress("DEPRECATION") val v = extras.get(k)
                    raw[k] = when (v) { is String, is Boolean, is Int -> v; is Array<*> -> v.filterIsInstance<String>(); is ArrayList<*> -> v.filterIsInstance<String>(); is CharSequence -> v.toString(); else -> null }
                }
                Intake(IntentSpec.parse(raw, intent.dataString), false, true)
            }
            else -> null
        }
    }

    private fun fromText(text: String?, immediate: Boolean): Intake? {
        text ?: return null
        val links = LinkExtractor.all(text, 2000).map { it.url }
        return Intake(IntentSpec.parse(mapOf(IntentSpec.EXTRA_URLS to links), null), immediate, false)
    }

    /** A shared file is read only if it is text and small; it is never executed or saved. */
    private fun readText(uri: Uri): String? {
        if (uri.scheme != "content") return null
        return runCatching {
            contentResolver.openInputStream(uri)?.use { input ->
                val buf = ByteArray(1 shl 20); var n = 0
                while (n < buf.size) { val r = input.read(buf, n, buf.size - n); if (r < 0) break; n += r }
                String(buf, 0, n, Charsets.UTF_8)
            }
        }.getOrNull()
    }

    data class Outcome(val added: Int, val duplicates: Int, val failed: Int, val firstError: String?)

    private suspend fun addAll(request: IntentSpec.Request, chosen: Set<String>): Outcome = withContext(Dispatchers.Default) {
        var added = 0; var dup = 0; var failed = 0; var error: String? = null
        for (e in request.entries) {
            if (e.url !in chosen) continue
            try {
                AppGraph.api.add(AddRequest(url = e.url, fileName = e.name, headers = request.headers, connections = request.connections,
                    networkRule = if (request.wifiOnly) NetworkRule.WIFI_ONLY else null, startPaused = request.startPaused,
                    checksum = if (request.entries.size == 1) request.checksum else null, onDuplicate = ConflictPolicy.SKIP))
                added++
            } catch (x: DuplicateLinkException) { dup++ } catch (x: Exception) { failed++; if (error == null) error = x.message ?: x.javaClass.simpleName }
        }
        Outcome(added, dup, failed, error)
    }

    @Composable
    private fun IntakeScreen(intake: Intake) {
        val request = intake.request
        val plan = remember { BatchPlan.plan(request.entries.map { it.url }, emptySet(), null, cap = 2000) { UrlValidation.check(it) == null } }
        var selected by remember { mutableStateOf(plan.accepted.take(BatchPlan.SELECTION_CAP).toSet()) }
        var shown by remember { mutableStateOf(BatchPlan.SELECTION_CAP) }
        var busy by remember { mutableStateOf(false) }
        var outcome by remember { mutableStateOf<Outcome?>(null) }
        val scope = rememberCoroutineScope()
        val done = outcome
        if (done != null) {
            R2bScreen(title = stringResource(R.string.r2b_intake_title), onBack = { finish() }) { padding ->
                Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
                    Text(stringResource(R.string.r2b_intake_result, done.added, done.duplicates, done.failed), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 12.dp))
                    if (done.firstError != null) R2bNote(stringResource(R.string.r2b_intake_error, done.firstError))
                    Button(onClick = { finish() }, modifier = Modifier.padding(top = 8.dp)) { Text(stringResource(R.string.action_ok)) }
                }
            }
            return
        }
        R2bScreen(title = stringResource(R.string.r2b_intake_title), onBack = { finish() }) { padding ->
            Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
                Text(stringResource(R.string.r2b_intake_found, plan.accepted.size), style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
                if (request.rejected.isNotEmpty()) R2bNote(stringResource(R.string.r2b_intake_rejected, request.rejected.size))
                if (request.headers.isNotEmpty()) R2bNote(stringResource(R.string.r2b_intake_headers, request.headers.keys.joinToString(", ")))
                if (plan.accepted.any { LinkExtractor.kindOf(it).let { k -> k == LinkKind.FTP || k == LinkKind.SFTP } }) R2bNote(stringResource(R.string.r2b_intake_ftp_note))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { selected = if (selected.size == plan.accepted.size) emptySet() else plan.accepted.toSet() }) {
                        Text(stringResource(if (selected.size == plan.accepted.size) R.string.r2b_select_none else R.string.action_select_all))
                    }
                    Text(stringResource(R.string.r2b_selected_count, selected.size), modifier = Modifier.padding(start = 12.dp))
                }
                val visible = BatchPlan.page(plan.accepted, shown - BatchPlan.SELECTION_CAP)
                LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                    items(visible, key = { it }) { url ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                .toggleable(value = url in selected, role = Role.Checkbox, onValueChange = { on -> selected = if (on) selected + url else selected - url }),
                        ) {
                            Checkbox(checked = url in selected, onCheckedChange = null)
                            LtrText(IntentSpec.displayUrl(url, request.secureUri), Modifier.padding(start = 8.dp).weight(1f), maxLines = 2, small = true)
                        }
                    }
                    if (visible.size < plan.accepted.size) item {
                        OutlinedButton(onClick = { shown += BatchPlan.SELECTION_CAP }, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(stringResource(R.string.r2b_load_more, plan.accepted.size - visible.size))
                        }
                    }
                }
                Button(
                    enabled = !busy && selected.isNotEmpty(),
                    onClick = { busy = true; scope.launch { outcome = addAll(request, selected); busy = false } },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                ) { Text(stringResource(if (intake.immediate) R.string.r2b_intake_download_now else R.string.r2b_intake_add, selected.size)) }
            }
        }
    }
}

/** Small switches that belong to the intake, kept apart so a receiver or another screen can read them. */
object R2bPrefs {
    private fun prefs(context: android.content.Context) = context.applicationContext.getSharedPreferences("pf_r2b", android.content.Context.MODE_PRIVATE)
    /** Off by default: another app may add downloads without the confirmation list (Tasker-style automation). */
    fun allowSilentAdds(context: android.content.Context): Boolean = prefs(context).getBoolean("allowSilentAdds", false)
    fun setAllowSilentAdds(context: android.content.Context, on: Boolean) = prefs(context).edit().putBoolean("allowSilentAdds", on).apply()
}
