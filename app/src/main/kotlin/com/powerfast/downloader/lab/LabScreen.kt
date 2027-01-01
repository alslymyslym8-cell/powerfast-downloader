package com.powerfast.downloader.lab

import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.r1ab.Numerals
import com.powerfast.core.unique.Assistant
import com.powerfast.core.unique.Ticket
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.nearby.TicketView
import com.powerfast.downloader.r1ab.ClickRow
import com.powerfast.downloader.r1ab.Note
import com.powerfast.downloader.r1ab.R1ab
import com.powerfast.downloader.r1ab.R1abScaffold
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SectionTitle
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class Tool(val title: Int, val note: Int) {
    SITES(R.string.uq_sites, R.string.uq_sites_note),
    FOLLOW(R.string.uq_follow, R.string.uq_follow_note),
    ASK(R.string.uq_ask, R.string.uq_ask_note),
    RECIPES(R.string.uq_recipes, R.string.uq_recipes_note),
    NEWS(R.string.uq_news, R.string.uq_news_note),
    SPEECH(R.string.uq_speech, R.string.uq_speech_note),
    CACHE(R.string.uq_cache, R.string.uq_cache_note),
    TEAM(R.string.uq_team, R.string.uq_team_note),
    PRIVATE(R.string.uq_private, R.string.uq_private_note),
    FTP(R.string.uq_ftp, R.string.uq_ftp_note),
    SONGS(R.string.uq_songs, R.string.uq_songs_note),
}

/** One action at a time, off the main thread, with its outcome shown on the screen. */
internal class Doer(private val scope: CoroutineScope, private val say: (Throwable) -> String) {
    var busy by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)
    fun run(block: suspend () -> String?) {
        if (busy) return
        busy = true
        message = null
        scope.launch {
            try { message = withContext(Dispatchers.IO) { block() } } catch (e: CancellationException) { throw e } catch (e: Exception) { message = say(e) } finally { busy = false }
        }
    }
}

@Composable
internal fun explain(message: String?): String = when (message) {
    "wifi" -> stringResource(R.string.uq_near_no_wifi)
    "key" -> stringResource(R.string.uq_songs_need_key)
    "no account" -> stringResource(R.string.uq_news_no_account)
    "not live", "no stream" -> stringResource(R.string.uq_team_not_live)
    "stopped" -> stringResource(R.string.uq_lab_stopped)
    "busy" -> stringResource(R.string.uq_lab_busy)
    else -> stringResource(R.string.r1ab_action_failed) + ": " + message
}

@Composable
internal fun rememberDoer(): Doer {
    val scope = rememberCoroutineScope()
    val wifi = explain("wifi"); val failed = stringResource(R.string.r1ab_action_failed); val busy = explain("busy")
    return remember { Doer(scope) { e -> when (e.message) { "wifi" -> wifi; "busy" -> busy; else -> "$failed: ${e.message ?: e.javaClass.simpleName}" } } }
}

@Composable
internal fun Said(text: String) = Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite })

@Composable
internal fun Field(value: String, label: Int, ltr: Boolean = true, lines: Int = 1, hidden: Boolean = false, onChange: (String) -> Unit) = OutlinedTextField(
    value, onChange, label = { Text(stringResource(label)) }, singleLine = lines == 1, minLines = minOf(lines, 4), maxLines = lines,
    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = if (ltr) TextDirection.Ltr else TextDirection.Content),
    visualTransformation = if (hidden) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Buttons(content: @Composable () -> Unit) = FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { content() }

@Composable
internal fun Action(label: Int, enabled: Boolean = true, main: Boolean = false, onClick: () -> Unit) {
    if (main) Button(onClick, enabled = enabled) { Text(stringResource(label)) } else OutlinedButton(onClick, enabled = enabled) { Text(stringResource(label)) }
}

private fun number(s: String): Int? = Numerals.toLatin(s.trim()).toIntOrNull()

/** The tools that do not belong to one download (docs/UNIQUE_FEATURES.md, group 4). */
@Composable
fun LabScreen(onBack: () -> Unit) {
    var tool by rememberSaveable { mutableStateOf<Tool?>(null) }
    var reading by rememberSaveable { mutableStateOf<String?>(null) }
    reading?.let { id -> Reader(id) { reading = null }; return }
    BackHandler(tool != null) { tool = null }
    val t = tool
    R1abScaffold(title = stringResource(t?.title ?: R.string.uq_lab), onBack = { if (tool != null) tool = null else onBack() }) {
        if (t == null) {
            Tool.entries.forEach { ClickRow(stringResource(it.title), supporting = stringResource(it.note)) { tool = it } }
            return@R1abScaffold
        }
        Note(stringResource(t.note))
        val d = rememberDoer()
        if (d.busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 8.dp))
        d.message?.let { Said(it) }
        when (t) {
            Tool.SITES -> SitesTool(d) { reading = it }
            Tool.FOLLOW -> FollowTool(d)
            Tool.ASK -> AskTool(d)
            Tool.RECIPES -> RecipesTool(d)
            Tool.NEWS -> NewsTool(d)
            Tool.SPEECH -> SpeechTool(d)
            Tool.CACHE -> CacheTool(d)
            Tool.TEAM -> TeamTool(d)
            Tool.PRIVATE -> PrivateTool(d)
            Tool.FTP -> FtpTool(d)
            Tool.SONGS -> SongsTool(d)
        }
    }
}

@Composable
private fun Reader(id: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val site = remember(id) { Sites.refresh(); Sites.sites.value.firstOrNull { it.id == id } }
    if (site == null) { LaunchedEffect(Unit) { onBack() }; return }
    val web: WebView = remember(id) { Sites.view(Sites.archive(id), context).apply { loadUrl(site.url) } }
    DisposableEffect(id) { onDispose { web.destroy() } }
    BackHandler { if (web.canGoBack()) web.goBack() else onBack() }
    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack, modifier = Modifier.padding(top = 32.dp)) { Text(stringResource(R.string.action_back)) }
        AndroidView({ web }, Modifier.fillMaxSize())
    }
}

@Composable
private fun SitesTool(d: Doer, read: (String) -> Unit) {
    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { Sites.refresh() } }
    val sites by Sites.sites.collectAsStateWithLifecycle()
    val check by Sites.check.collectAsStateWithLifecycle()
    var url by rememberSaveable { mutableStateOf("") }
    var rules by remember { mutableStateOf<Pair<String, String>?>(null) }
    var drop by remember { mutableStateOf<String?>(null) }
    val savedAs = stringResource(R.string.uq_lab_saved)
    Field(url, R.string.uq_sites_url) { url = it }
    Action(R.string.uq_sites_save, url.isNotBlank() && !d.busy, true) { val u = url; d.run { Sites.add(u); url = ""; null } }
    sites.forEach { s ->
        SectionTitle(s.url)
        Text(stringResource(R.string.uq_lab_size, Fmt.bytes(s.bytes)), style = MaterialTheme.typography.bodyMedium)
        s.progress?.let { p -> Text(stringResource(R.string.uq_sites_progress, Fmt.num(p.saved), Fmt.num(p.waiting), Fmt.num(p.failed), Fmt.num(p.skipped)), style = MaterialTheme.typography.bodyMedium) }
        if (s.running) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 4.dp))
        s.error?.let { Said(explain(it)) }
        Buttons {
            Action(R.string.uq_sites_read, s.bytes > 0) { read(s.id) }
            if (s.running) Action(R.string.uq_job_stop) { Sites.stop(s.id) } else Action(R.string.uq_sites_again, !d.busy) { Sites.run(s.id) }
            Action(R.string.uq_sites_rules) { rules = s.id to Sites.rules(s.id) }
            Action(R.string.uq_sites_check, !s.running && s.bytes > 0) { Sites.startCheck(s.id) }
            Action(R.string.uq_sites_export, !s.running && !d.busy) { d.run { savedAs.format(Sites.export(s.id)) } }
            Action(if (drop == s.id) R.string.uq_lab_delete_sure else R.string.uq_lab_delete) { if (drop == s.id) { d.run { Sites.delete(s.id); null }; drop = null } else drop = s.id }
        }
        rules?.takeIf { it.first == s.id }?.let { (id, text) ->
            Note(stringResource(R.string.uq_sites_rules_note))
            Field(text, R.string.uq_sites_rules, lines = 14) { rules = id to it }
            Action(R.string.action_save, main = true) { Sites.setRules(id, text); rules = null }
        }
        check?.takeIf { it.site == s.id }?.let { c ->
            Said(stringResource(R.string.uq_sites_checked, Fmt.num(c.done), Fmt.num(c.total)))
            c.reports.sortedBy { it.score }.take(15).forEach { r -> ClickRow(r.url, stringResource(R.string.uq_sites_score, Fmt.num(r.score)), r.missing.take(3).joinToString("\n").ifEmpty { null }) { read(s.id) } }
            TextButton(onClick = { Sites.clearCheck() }) { Text(stringResource(R.string.uq_lab_close)) }
        }
    }
}

@Composable
private fun FollowTool(d: Doer) {
    val items by Follow.items.collectAsStateWithLifecycle()
    var page by rememberSaveable { mutableStateOf("") }
    var links by remember { mutableStateOf<List<Pair<String, String>>?>(null) }
    var filter by remember { mutableStateOf("") }
    val added = stringResource(R.string.uq_follow_added); val none = stringResource(R.string.uq_follow_none); val fresh = stringResource(R.string.uq_follow_new); val same = stringResource(R.string.uq_follow_same)
    Field(page, R.string.uq_follow_page) { page = it }
    Action(R.string.uq_follow_links, page.isNotBlank() && !d.busy, true) { val p = page.trim(); d.run { links = Follow.links(p); if (links!!.isEmpty()) none else null } }
    links?.let { l ->
        Note(stringResource(R.string.uq_follow_pick))
        Field(filter, R.string.uq_lab_filter, false) { filter = it }
        l.filter { filter.isBlank() || it.first.contains(filter, true) || it.second.contains(filter, true) }.take(40).forEach { k ->
            ClickRow(k.first.ifBlank { k.second }, k.second, ltrValue = true, enabled = !d.busy) { d.run { Follow.add(page.trim(), k); links = null; added } }
        }
    }
    items.forEach { i ->
        SectionTitle(i.title.ifBlank { i.page })
        Text(i.last, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr))
        if (i.lost) Said(stringResource(R.string.uq_follow_lost))
        Buttons {
            Action(R.string.uq_follow_look, !d.busy) { d.run { if (Follow.look(i)) fresh else same } }
            Action(R.string.uq_lab_delete) { Follow.remove(i) }
        }
    }
}

@Composable
private fun AskTool(d: Doer) {
    val context = LocalContext.current
    var setup by rememberSaveable { mutableStateOf(!Ask.ready) }
    var service by remember { mutableStateOf(Lab.get("ai_service").ifEmpty { Ask.SERVICE }) }
    var model by remember { mutableStateOf(Lab.get("ai_model")) }
    var key by remember { mutableStateOf("") }
    var search by remember { mutableStateOf(Lab.get("ai_search").ifEmpty { Ask.SEARCH }) }
    var wish by rememberSaveable { mutableStateOf("") }
    var step by remember { mutableStateOf("") }
    var found by remember { mutableStateOf<Assistant.Result?>(null) }
    if (setup) {
        Note(stringResource(R.string.uq_ask_privacy))
        Field(service, R.string.uq_ask_service) { service = it }
        Field(model, R.string.uq_ask_model) { model = it }
        Field(key, R.string.uq_ask_key, hidden = true) { key = it }
        Field(search, R.string.uq_ask_search) { search = it }
        Action(R.string.action_save, !d.busy && model.isNotBlank() && service.startsWith("https://"), true) {
            d.run {
                // The old key must not go to a different service.
                val moved = service.trim().trimEnd('/') != Lab.get("ai_service").ifEmpty { Ask.SERVICE }.trimEnd('/')
                if (key.isNotBlank() || moved) Lab.putSecret("ai_key", key.trim())
                Lab.put("ai_service", service.trim()); Lab.put("ai_model", model.trim()); Lab.put("ai_search", search.trim())
                key = ""; setup = !Ask.ready; null
            }
        }
        return
    }
    Field(wish, R.string.uq_ask_wish, false, 4) { wish = it }
    Buttons {
        Action(R.string.uq_ask_go, wish.isNotBlank() && !d.busy, true) { found = null; val w = wish; d.run { found = Ask.find(w) { step = it }; null } }
        Action(R.string.uq_ask_setup, !d.busy) { setup = true }
    }
    if (d.busy) Note(step)
    found?.let { f ->
        if (f.note.isNotBlank()) Text(f.note, style = MaterialTheme.typography.bodyMedium)
        if (f.links.isEmpty()) Said(stringResource(R.string.uq_ask_none)) else Note(stringResource(R.string.uq_ask_pick))
        f.links.forEach { l -> ClickRow(l.title.ifBlank { l.url }, l.url, ltrValue = true) { R1ab.open(context, R1ab.batchIntent(context, l.url)) } }
    }
}

@Composable
private fun RecipesTool(d: Doer) {
    LaunchedEffect(Unit) { withContext(Dispatchers.IO) { Recipes.load() } }
    val all by Recipes.all.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }
    val works = stringResource(R.string.uq_recipes_works); val broken = stringResource(R.string.uq_recipes_broken)
    val fixed = stringResource(R.string.uq_recipes_fixed); val notFixed = stringResource(R.string.uq_recipes_not_fixed)
    Note(stringResource(R.string.uq_recipes_how))
    Field(text, R.string.uq_recipes_text, lines = 14) { text = it }
    Buttons {
        Action(R.string.uq_recipes_add, text.isNotBlank() && !d.busy, true) { val t = text; d.run { val e = Recipes.add(t); text = ""; e.problem?.let { broken.format(it) } ?: works } }
        Action(R.string.uq_recipes_example) { text = EXAMPLE }
        Action(R.string.uq_recipes_test, !d.busy && !all.isNullOrEmpty()) { d.run { Recipes.testAll(); null } }
    }
    all.orEmpty().forEach { e ->
        SectionTitle(e.recipe.name)
        Said(e.problem?.let { broken.format(it) } ?: works)
        Buttons {
            if (e.problem != null) Action(R.string.uq_recipes_repair, !d.busy, true) { d.run { if (Recipes.repair(e)) fixed else notFixed } }
            Action(R.string.uq_recipes_edit) { text = e.recipe.toJson() }
            Action(R.string.uq_lab_delete) { Recipes.remove(e) }
        }
    }
}

private const val EXAMPLE = """{
  "name": "Example",
  "match": "^https://files\\.example\\.org/page/",
  "steps": ["get {url}", "find a.download [href]"],
  "test": {"url": "https://files.example.org/page/1", "pattern": "\\.zip$"}
}"""

@Composable
private fun NewsTool(d: Doer) {
    val context = LocalContext.current
    val job by News.job.collectAsStateWithLifecycle()
    val old = remember { News.account() }
    var setup by rememberSaveable { mutableStateOf(old == null) }
    var host by remember { mutableStateOf(old?.host.orEmpty()) }
    var port by remember { mutableStateOf("${old?.port ?: 563}") }
    var user by remember { mutableStateOf(old?.user.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var connections by remember { mutableStateOf("${old?.connections ?: 8}") }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) d.run { News.start(u); null } }
    if (setup) {
        Field(host, R.string.uq_news_host) { host = it }
        Field(port, R.string.uq_news_port) { port = it }
        if (number(port) == 119) Said(stringResource(R.string.uq_news_open))
        Field(user, R.string.uq_news_user) { user = it }
        Field(password, R.string.uq_news_password, hidden = true) { password = it }
        Field(connections, R.string.uq_news_connections) { connections = it }
        Action(R.string.action_save, !d.busy && host.isNotBlank() && number(port)?.let { it in 1..65535 } == true && number(connections) != null, true) {
            d.run {
                val moved = host.trim() != News.account()?.host
                News.setAccount(News.Account(host, number(port)!!, user, number(connections)!!.coerceIn(1, 30)), password.takeIf { it.isNotEmpty() || moved })
                password = ""; setup = false; null
            }
        }
        return
    }
    Buttons {
        Action(R.string.uq_news_pick, job?.running != true && !d.busy, true) { pick.launch(arrayOf("*/*")) }
        Action(R.string.uq_news_account, job?.running != true) { setup = true }
    }
    job?.let { j ->
        SectionTitle(j.name)
        j.progress?.let { p ->
            if (j.running) LinearProgressIndicator(progress = { if (p.total > 0) p.done.toFloat() / p.total else 0f }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
            Text(stringResource(R.string.uq_lab_of, Fmt.bytes(p.done), Fmt.bytes(p.total)), style = MaterialTheme.typography.bodyMedium)
            if (p.missing > 0) Text(stringResource(R.string.uq_news_missing, Fmt.num(p.missing)), style = MaterialTheme.typography.bodyMedium)
            if (p.repairing) Said(stringResource(R.string.uq_news_repairing))
        }
        j.error?.let { Said(explain(it)) }
        j.outputs.forEach { o -> ClickRow(o.name, Fmt.bytes(o.size), stringResource(R.string.uq_news_play)) { d.run { News.play(context, o); null } } }
        j.saved.forEach { Said(stringResource(R.string.uq_lab_saved, it)) }
        if (j.running) Action(R.string.uq_job_stop) { News.stop() } else Action(R.string.uq_lab_close) { News.clear() }
    }
}

@Composable
private fun SpeechTool(d: Doer) {
    val context = LocalContext.current
    val job by Sounds.job.collectAsStateWithLifecycle()
    var phrase by rememberSaveable { mutableStateOf("") }
    var hits by remember { mutableStateOf<List<Sounds.Spoken>?>(null) }
    Field(phrase, R.string.uq_speech_phrase, false) { phrase = it }
    Action(R.string.uq_speech_search, phrase.isNotBlank() && !d.busy, true) { val p = phrase; d.run { hits = Sounds.search(p); null } }
    hits?.let { h ->
        if (h.isEmpty()) Said(stringResource(R.string.uq_speech_none))
        h.forEach { s -> ClickRow(s.line.text, "${Fmt.num((s.line.fromMs / 60_000).toInt())}:${Fmt.num((s.line.fromMs / 1000 % 60).toInt()).padStart(2, Fmt.num(0)[0])}", s.file) { d.run { Sounds.open(context, s); null } } }
    }
    SectionTitle(stringResource(R.string.uq_speech_languages))
    Note(stringResource(R.string.uq_speech_model_note))
    SoundJob(0)
    Sounds.LANGUAGES.forEach { l ->
        val has = remember(job?.running, l, d.message, d.busy) { Sounds.has(l) }
        ClickRow(
            languageName(l.code),
            stringResource(if (has) R.string.uq_speech_remove else R.string.uq_speech_get, Fmt.num(l.megabytes)), enabled = job?.running != true && !d.busy,
        ) { d.run { if (has) Sounds.removeModel(l) else Sounds.getModel(l); null } }
    }
}

@Composable
private fun CacheTool(d: Doer) {
    val state by ConsoleCache.state.collectAsStateWithLifecycle()
    var limit by remember { mutableStateOf("${ConsoleCache.limitGb}") }
    var used by remember { mutableStateOf(0L) }
    LaunchedEffect(state) { used = withContext(Dispatchers.IO) { ConsoleCache.used() } }
    Field(limit, R.string.uq_cache_limit) { limit = it; number(it)?.takeIf { n -> n in 1..4000 }?.let { n -> Lab.put("cache_gb", "$n") } }
    Text(stringResource(R.string.uq_lab_size, Fmt.bytes(used)), style = MaterialTheme.typography.bodyMedium)
    val s = state
    if (s == null) Action(R.string.uq_lab_start, !d.busy, true) { d.run { ConsoleCache.start(); null } } else {
        Said(stringResource(R.string.uq_cache_how, s.addresses.joinToString(" / "), "${s.port}"))
        Text(stringResource(R.string.uq_cache_numbers, Fmt.bytes(s.saved), Fmt.bytes(s.fetched)), style = MaterialTheme.typography.bodyMedium)
        Action(R.string.uq_job_stop) { ConsoleCache.stop() }
    }
    Action(R.string.uq_cache_clear, !d.busy && used > 0) { d.run { ConsoleCache.clear(); used = 0; null } }
}

@Composable
private fun TeamTool(d: Doer) {
    val context = LocalContext.current
    val state by Team.state.collectAsStateWithLifecycle()
    var code by rememberSaveable { mutableStateOf("") }
    var slots by remember { mutableStateOf("${Team.slots}") }
    var labels by remember { mutableStateOf(Lab.get("team_labels")) }
    var url by rememberSaveable { mutableStateOf("") }
    var label by rememberSaveable { mutableStateOf("") }
    val bad = stringResource(R.string.uq_near_bad)
    Field(slots, R.string.uq_team_slots) { slots = it; number(it)?.takeIf { n -> n in 1..10 }?.let { n -> Lab.put("team_slots", "$n") } }
    Field(labels, R.string.uq_team_labels, false) { labels = it; Lab.put("team_labels", it) }
    val s = state
    if (s == null) {
        Action(R.string.uq_team_lead, !d.busy, true) { d.run { Team.lead(); null } }
        val denied = stringResource(R.string.uq_near_denied)
        var camera by remember { mutableStateOf(false) }
        val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) camera = true else d.message = denied }
        if (camera) {
            com.powerfast.downloader.nearby.CameraView(
                onText = { text -> Ticket.fromText(text)?.takeIf { it.kind == Ticket.Kind.TEAM }?.let { camera = false; Team.join(it) } },
                onFile = { camera = false }, onFail = { camera = false; d.message = it },
            )
            Action(R.string.uq_job_stop) { camera = false }
        } else Action(R.string.uq_near_scan, !d.busy) { ask.launch(android.Manifest.permission.CAMERA) }
        Field(code, R.string.uq_team_code) { code = it }
        Action(R.string.uq_team_join, code.isNotBlank() && !d.busy) { val t = Ticket.fromText(code.trim()); if (t?.kind == Ticket.Kind.TEAM) Team.join(t) else d.message = bad }
        return
    }
    s.error?.let { Said(stringResource(R.string.uq_team_lost, it)) }
    if (s.leading) {
        Note(stringResource(R.string.uq_team_invite))
        TicketView(s.ticket, null, false)
        Action(R.string.uq_team_share) { com.powerfast.downloader.ui.common.Platform.shareText(context, s.ticket.toText()) }
        Field(url, R.string.uq_team_url) { url = it }
        Field(label, R.string.uq_team_label, false) { label = it }
        Action(R.string.uq_team_add, url.isNotBlank() && !d.busy, true) { val u = url; val l = label; d.run { Team.addRoom(u, l); url = ""; null } }
        s.members.forEach { m -> Text("${m.name}: ${m.recording.size} / ${m.slots}", style = MaterialTheme.typography.bodyMedium) }
        s.rooms.forEach { r -> ClickRow(r.room.url, r.member?.let { stringResource(R.string.uq_team_by, it) } ?: stringResource(R.string.uq_team_waiting), stringResource(R.string.uq_team_remove)) { Team.removeRoom(r.room.url) } }
    } else s.own.forEach { Text(it, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)) }
    Said(stringResource(R.string.uq_team_own, Fmt.num(s.own.size)))
    Action(R.string.uq_team_leave) { Team.leave() }
}

@Composable
private fun PrivateTool(d: Doer) {
    val settings by AppGraph.api.settings.collectAsStateWithLifecycle(null)
    val scope = rememberCoroutineScope()
    val yes = stringResource(R.string.uq_private_yes); val no = stringResource(R.string.uq_private_no)
    val now = settings?.proxy
    fun use(p: String?) { scope.launch { AppGraph.api.updateSettings { it.copy(proxy = p) } } }
    Said(stringResource(R.string.uq_private_now, now?.substringAfterLast('@') ?: stringResource(R.string.uq_private_off)))
    Buttons {
        Action(R.string.uq_private_tor, now != TOR) { use(TOR) }
        Action(R.string.uq_private_i2p, now != I2P) { use(I2P) }
        Action(R.string.uq_private_off, now != null) { use(null) }
        Action(R.string.uq_private_test, now == TOR && !d.busy, true) {
            d.run { val o = com.powerfast.core.util.Json.parseObject(Lab.page("https://check.torproject.org/api/ip")); (if (o["IsTor"] == true) yes else no).format(o["IP"]) }
        }
    }
    Note(stringResource(R.string.uq_private_torrent))
}

private const val TOR = "socks5://127.0.0.1:9050"
private const val I2P = "http://127.0.0.1:4444"

@Composable
private fun FtpTool(d: Doer) {
    val s by FtpCopy.state.collectAsStateWithLifecycle()
    // Addresses may hold passwords, so they are not kept in the saved screen state.
    var from by remember { mutableStateOf("") }
    var to by remember { mutableStateOf("") }
    val hint = stringResource(R.string.uq_ftp_bad)
    Field(from, R.string.uq_ftp_from) { from = it }
    Field(to, R.string.uq_ftp_to) { to = it }
    Action(R.string.uq_ftp_go, from.isNotBlank() && to.isNotBlank() && s?.running != true, true) { try { FtpCopy.start(from, to) } catch (e: Exception) { d.message = hint } }
    s?.let { c ->
        if (c.running) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 4.dp))
        Text(if (c.total > 0) stringResource(R.string.uq_lab_of, Fmt.bytes(c.done), Fmt.bytes(c.total)) else Fmt.bytes(c.done), style = MaterialTheme.typography.bodyMedium)
        c.error?.let { Said(explain(it)) } ?: if (!c.running) Said(stringResource(R.string.uq_ftp_done)) else Unit
        if (c.running) Action(R.string.uq_job_stop) { FtpCopy.stop() }
    }
}

@Composable
private fun SongsTool(d: Doer) {
    var key by remember { mutableStateOf("") }
    val saved = stringResource(R.string.uq_lab_kept)
    Note(stringResource(R.string.uq_songs_how))
    Field(key, R.string.uq_songs_key, hidden = true) { key = it }
    Action(R.string.action_save, key.isNotBlank() && !d.busy, true) { d.run { Lab.putSecret("acoustid_key", key.trim()); key = ""; saved } }
}

/** What the sound job of download [id] is doing or has found. */
@Composable
internal fun SoundJob(id: Long) {
    val j = Sounds.job.collectAsStateWithLifecycle().value?.takeIf { it.id == id } ?: return
    if (j.running) {
        LinearProgressIndicator(progress = { j.percent / 100f }, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        TextButton(onClick = { Sounds.stop() }) { Text(stringResource(R.string.uq_job_stop)) }
        return
    }
    val e = j.error
    when {
        e != null -> Said(explain(e))
        j.kind == Sounds.Kind.ADS && j.result == "0" -> Said(stringResource(R.string.uq_ads_none))
        j.kind == Sounds.Kind.ADS -> j.result!!.split('/', limit = 3).let { Said(stringResource(R.string.uq_ads_done, it[0], it[1], it[2])) }
        j.kind == Sounds.Kind.WORDS -> Said(stringResource(R.string.uq_lab_saved, j.result.orEmpty()))
        j.kind == Sounds.Kind.MODEL -> Said(stringResource(R.string.uq_speech_ready))
        j.songs.isEmpty() -> Said(stringResource(R.string.uq_songs_none))
    }
}

@Composable
private fun languageName(code: String): String = java.util.Locale.forLanguageTag(code).getDisplayLanguage(androidx.compose.ui.platform.LocalConfiguration.current.locales[0])

/** The sound tools of one finished download. */
@Composable
internal fun SoundTools(item: com.powerfast.model.DownloadItem) {
    val name = item.fileName.lowercase()
    val sound = item.mimeType.orEmpty().startsWith("audio/") || SOUND.any { name.endsWith(it) }
    if (!sound && !item.mimeType.orEmpty().startsWith("video/") && FILM.none { name.endsWith(it) }) return
    val d = rememberDoer()
    val job by Sounds.job.collectAsStateWithLifecycle()
    val free = job?.running != true && !d.busy
    val saved = stringResource(R.string.uq_lab_saved)
    SectionTitle(stringResource(R.string.uq_sound))
    val ready = remember(job?.running) { Sounds.LANGUAGES.filter { Sounds.has(it) } }
    Note(stringResource(if (ready.isEmpty()) R.string.uq_speech_need else R.string.uq_speech_make))
    Buttons {
        ready.forEach { l -> OutlinedButton(enabled = free, onClick = { d.run { Sounds.listen(item, l); null } }) { Text(stringResource(R.string.uq_speech_in, languageName(l.code))) } }
        if (sound) Action(R.string.uq_songs_find, free) { d.run { Sounds.recognise(item); null } }
        if (name.endsWith(".mp3") && item.url.startsWith("http")) Action(R.string.uq_ads_cut, free) { d.run { Sounds.cutAds(item); null } }
    }
    if (name.endsWith(".mp3")) Note(stringResource(R.string.uq_ads_note))
    SoundJob(item.id)
    d.message?.let { Said(it) }
    job?.takeIf { it.id == item.id }?.songs.orEmpty().take(5).forEach { s ->
        ClickRow("${s.artist} - ${s.title}", s.album, stringResource(R.string.uq_songs_save), enabled = free) { d.run { saved.format(Sounds.saveAs(item, s)) } }
    }
}

private val SOUND = listOf(".mp3", ".m4a", ".aac", ".ogg", ".opus", ".flac", ".wav")
private val FILM = listOf(".mp4", ".mkv", ".webm", ".3gp", ".m4v", ".mov")

/** R26: the files of a model page on Hugging Face, the best one for this phone first. X20: a recipe for the address. */
@Composable
fun AddressHelpers(url: String, onPick: (String) -> Unit) {
    val context = LocalContext.current
    val d = rememberDoer()
    val api = remember(url) { com.powerfast.core.unique.ModelPicker.apiUrl(url) }
    if (api != null) {
        var found by remember(url) { mutableStateOf<List<com.powerfast.core.unique.ModelPicker.Choice>>(emptyList()) }
        val none = stringResource(R.string.uq_model_none)
        Note(stringResource(R.string.uq_model_note))
        Action(R.string.uq_model_find, !d.busy) {
            d.run {
                val files = (com.powerfast.core.util.Json.parse(Lab.page(api)) as List<*>).mapNotNull { f -> (f as? Map<*, *>)?.takeIf { it["type"] == "file" }?.let { com.powerfast.core.unique.ModelPicker.Item(it["path"].toString(), (it["size"] as Number).toLong()) } }
                val memory = android.app.ActivityManager.MemoryInfo().also { context.getSystemService(android.app.ActivityManager::class.java).getMemoryInfo(it) }.totalMem
                found = com.powerfast.core.unique.ModelPicker.choices(files, memory)
                if (found.isEmpty()) none else null
            }
        }
        found.take(12).forEach { c ->
            ClickRow(c.label, Fmt.bytes(c.size), c.fits?.let { stringResource(if (it) R.string.uq_model_fits else R.string.uq_model_large) }) {
                val urls = c.files.map { com.powerfast.core.unique.ModelPicker.fileUrl(url, it.path) }
                if (urls.size == 1) onPick(urls[0]) else R1ab.open(context, R1ab.batchIntent(context, urls.joinToString("\n")))
            }
        }
    }
    val recipe by androidx.compose.runtime.produceState<com.powerfast.core.unique.SitePlugin?>(null, url) { value = withContext(Dispatchers.IO) { runCatching { Recipes.forUrl(url.trim()) }.getOrNull() } }
    recipe?.let { r -> OutlinedButton(enabled = !d.busy, onClick = { d.run { val u = Recipes.resolve(r, url.trim()); withContext(Dispatchers.Main) { onPick(u) }; null } }) { Text(stringResource(R.string.uq_recipes_use, r.name)) } }
    d.message?.let { Said(it) }
}
