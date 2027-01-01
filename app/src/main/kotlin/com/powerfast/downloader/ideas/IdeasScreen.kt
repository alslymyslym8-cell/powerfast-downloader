package com.powerfast.downloader.ideas

import android.Manifest
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.engine.DailyWindow
import com.powerfast.core.ideas.BalanceText
import com.powerfast.core.ideas.CalendarLinks
import com.powerfast.core.ideas.DocDiff
import com.powerfast.core.ideas.Face
import com.powerfast.core.ideas.FindMinute
import com.powerfast.core.ideas.Forecast
import com.powerfast.core.ideas.HomeComputer
import com.powerfast.core.ideas.PdfFile
import com.powerfast.core.ideas.RemoteVideo
import com.powerfast.core.ideas.Sticker
import com.powerfast.core.r1ab.Numerals
import com.powerfast.core.unique.Mp4Clip
import com.powerfast.core.unique.Speech
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.MainActivity
import com.powerfast.downloader.R
import com.powerfast.downloader.lab.Action
import com.powerfast.downloader.lab.Buttons
import com.powerfast.downloader.lab.Doer
import com.powerfast.downloader.lab.Field
import com.powerfast.downloader.lab.Lab
import com.powerfast.downloader.lab.Said
import com.powerfast.downloader.lab.rememberDoer
import com.powerfast.downloader.nearby.CameraView
import com.powerfast.downloader.nearby.CodePicture
import com.powerfast.downloader.r1ab.ClickRow
import com.powerfast.downloader.r1ab.Note
import com.powerfast.downloader.r1ab.R1ab
import com.powerfast.downloader.r1ab.R1abScaffold
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloads.ideas.Far
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.NetworkRule
import com.powerfast.model.Settings
import java.io.IOException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** In the order of docs/ORIGINAL_IDEAS.md. */
internal enum class Idea(val title: Int, val note: Int) {
    GHOSTS(R.string.id_ghosts, R.string.id_ghosts_note),
    TASTE(R.string.id_taste, R.string.id_taste_note),
    SHARP(R.string.id_sharp, R.string.id_sharp_note),
    FUTURE(R.string.id_future, R.string.id_future_note),
    HAND(R.string.id_hand, R.string.id_hand_note),
    MINUTE(R.string.id_minute, R.string.id_minute_note),
    LECTURE(R.string.id_lecture, R.string.id_lecture_note),
    PAGES(R.string.id_pages, R.string.id_pages_note),
    REGRET(R.string.id_regret, R.string.id_regret_note),
    CALENDAR(R.string.id_cal, R.string.id_cal_note),
    BALANCE(R.string.id_bal, R.string.id_bal_note),
    BRAKE(R.string.id_brake, R.string.id_brake_note),
    CHANGED(R.string.id_diff, R.string.id_diff_note),
    FEEL(R.string.id_feel, R.string.id_feel_note),
    POSTER(R.string.id_wall, R.string.id_wall_note),
    FACE(R.string.id_face, R.string.id_face_about),
    PAPER(R.string.id_paper, R.string.id_paper_note),
    STICKER(R.string.id_sticker, R.string.id_sticker_note),
    REPAIR(R.string.id_fix, R.string.id_fix_note),
    CLASSROOM(R.string.id_class, R.string.id_class_note),
    SKY(R.string.id_sky, R.string.id_sky_note),
    SHRINK(R.string.id_shrink, R.string.id_shrink_note),
}

@Composable
fun IdeasScreen(start: String?, id: Long?, link: String?, onBack: () -> Unit) {
    val first = remember { Idea.entries.firstOrNull { it.name == start } }
    var idea by rememberSaveable { mutableStateOf(first) }
    fun back() { if (idea != null && first == null) idea = null else onBack() }
    BackHandler(idea != null && first == null) { back() }
    val i = idea
    R1abScaffold(title = stringResource(i?.title ?: R.string.id_title), onBack = ::back) {
        if (i == null) {
            Note(stringResource(R.string.id_note))
            Idea.entries.forEach { ClickRow(stringResource(it.title), supporting = stringResource(it.note)) { idea = it } }
            return@R1abScaffold
        }
        Note(stringResource(i.note))
        val d = rememberDoer()
        if (d.busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 8.dp))
        d.message?.let { Said(it) }
        val items by AppGraph.api.downloads.collectAsStateWithLifecycle(emptyList())
        when (i) {
            Idea.GHOSTS -> Ghosts(items)
            Idea.TASTE -> { val l = linkField(link); if (good(l)) TasteButton(l) { IdeaApp.core.far(l.trim()) } }
            Idea.SHARP -> SharpTool(d, link)
            Idea.FUTURE -> Future(items)
            Idea.HAND -> Pick(items.filter { it.state == DownloadState.RUNNING || it.state == DownloadState.PAUSED }, R.string.id_hand_none)
            Idea.MINUTE -> MinuteTool(d, id, link)
            Idea.LECTURE -> LectureTool(d, id, link)
            Idea.PAGES -> PagesTool(d, id, link)
            Idea.REGRET -> RegretTool()
            Idea.CALENDAR -> CalendarTool(d)
            Idea.BALANCE -> BalanceTool(d, items)
            Idea.BRAKE -> BrakeTool(d)
            Idea.CHANGED -> ChangedTool(d, items)
            Idea.FEEL -> FeelTool()
            Idea.POSTER -> WallTool(d)
            Idea.FACE -> FaceTool(d)
            Idea.PAPER -> PaperTool(d)
            Idea.STICKER -> StickerTool(d, items.firstOrNull { it.id == id })
            Idea.REPAIR -> RepairTool(d, items.firstOrNull { it.id == id }, link)
            Idea.CLASSROOM -> ClassTool(d)
            Idea.SKY -> SkyTool(d)
            Idea.SHRINK -> ShrinkTool(d, items.firstOrNull { it.id == id }, link)
        }
    }
}

// ---- small shared parts ----

private fun good(u: String) = u.trim().startsWith("http://") || u.trim().startsWith("https://")

@Composable
private fun linkField(link: String?): String { var t by rememberSaveable { mutableStateOf(link.orEmpty()) }; Field(t, R.string.id_link) { t = it }; return t }

@Composable
private fun Bar(part: Float) = LinearProgressIndicator(progress = { part.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))

/** Downloads that lead to their own tools page. */
@Composable
private fun Pick(l: List<DownloadItem>, none: Int) {
    val context = LocalContext.current
    if (l.isEmpty()) Note(stringResource(none))
    l.take(50).forEach { i -> ClickRow(i.fileName, i.totalBytes?.let { Fmt.bytes(it) }) { R1ab.open(context, R1ab.toolsIntent(context, i.id)) } }
}

@Composable
private fun asking(d: Doer): (String, () -> Unit) -> Unit {
    val context = LocalContext.current
    var then by remember { mutableStateOf<(() -> Unit)?>(null) }
    val denied = stringResource(R.string.id_denied)
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) then?.invoke() else d.message = denied; then = null }
    return { p, f -> if (context.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED) f() else { then = f; ask.launch(p) } }
}

@Composable
private fun chooser(onPick: (Uri) -> Unit): () -> Unit { val l = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) onPick(u) }; return { l.launch(arrayOf("*/*")) } }

private fun hours(at: Long): String = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT))
private fun hour(at: Long): String = Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

/** A far file that is stopped when the screen is left. */
private class Hold { var far: Far? = null }
@Composable
private fun hold(): Hold { val h = remember { Hold() }; DisposableEffect(Unit) { onDispose { h.far?.stop() } }; return h }
private fun open(id: Long?, link: String, typed: String): Far = if (id != null && id >= 0 && link == typed) IdeaApp.core.far(id) else IdeaApp.core.far(typed.trim())

// ---- 1, 9, 13, 16: lists ----

@Composable
private fun Ghosts(items: List<DownloadItem>) {
    val g by IdeaApp.core.ghosts.collectAsStateWithLifecycle()
    Said(stringResource(R.string.id_ghosts_sum, Fmt.num(g.size.toLong()), Fmt.bytes(g.values.sumOf { it.size })))
    Pick(items.filter { it.id in g }, R.string.id_ghosts_none)
    SectionTitle(stringResource(R.string.id_ghosts_could))
    Pick(items.filter { it.id !in g && it.state == DownloadState.COMPLETED && (it.totalBytes ?: 0) > 20L shl 20 }.sortedByDescending { it.totalBytes }, R.string.id_ghosts_nothing)
}

@Composable
private fun RegretTool() {
    var n by remember { mutableStateOf(0) }
    val all = remember(n) { IdeaApp.regret.all }
    Said(stringResource(R.string.id_regret_sum, Fmt.num(all.count { it.opened }.toLong()), Fmt.num(all.size.toLong())))
    all.groupBy { it.host }.filter { it.key.isNotEmpty() && it.value.size > 1 }.entries.sortedByDescending { it.value.size }.take(15).forEach { (h, l) ->
        ClickRow(h, stringResource(R.string.id_regret_sum, Fmt.num(l.count { it.opened }.toLong()), Fmt.num(l.size.toLong())), stringResource(R.string.id_regret_unopened, Fmt.bytes(l.filter { !it.opened }.sumOf { it.size }))) {}
    }
    Action(R.string.id_forget) { IdeaApp.regret.clear(); Lab.put("regret", ""); n++ }
}

@Composable
private fun ChangedTool(d: Doer, items: List<DownloadItem>) {
    Pick(items.filter { it.state == DownloadState.COMPLETED && IdeaApp.core.oldCopy(it.id) != null }, R.string.id_diff_wait)
    SectionTitle(stringResource(R.string.id_diff_two))
    var old by remember { mutableStateOf<Uri?>(null) }
    var r by remember { mutableStateOf<DocDiff.Result?>(null) }
    val a = chooser { old = it; r = null }
    val b = chooser { u -> val o = old; if (o != null) d.run { r = IdeaApp.changes(o, u); null } }
    Buttons { Action(R.string.id_diff_old, !d.busy, old == null) { a() }; Action(R.string.id_diff_new, !d.busy && old != null, old != null) { b() } }
    r?.let { Changes(it) }
}

@Composable
private fun FaceTool(d: Doer) {
    var face by remember { mutableStateOf<Face?>(null) }
    val pick = chooser { u ->
        d.run {
            val md = java.security.MessageDigest.getInstance("SHA-256")
            (Lab.app.contentResolver.openInputStream(u) ?: throw IOException("cannot open the file")).use { i -> val b = ByteArray(1 shl 16); while (true) { val n = i.read(b); if (n < 0) break; md.update(b, 0, n) } }
            face = Face.of(md.digest().joinToString("") { "%02x".format(it) })
            null
        }
    }
    Action(R.string.id_pick, !d.busy, true) { pick() }
    face?.let { FaceView(it, 160.dp); Text(it.word, style = MaterialTheme.typography.headlineMedium.copy(textDirection = TextDirection.Ltr)); Note(stringResource(R.string.id_face_note)) }
}

// ---- 3 ----

@Composable
private fun SharpTool(d: Doer, link: String?) {
    val context = LocalContext.current
    val now by Sharp.now.collectAsStateWithLifecycle()
    val n = now
    val saved = stringResource(R.string.id_saved)
    if (n != null) {
        Text(n.name, style = MaterialTheme.typography.titleMedium)
        Said(stringResource(R.string.id_sharp_small, n.small, Fmt.num(n.progress.small * 100L / n.parts)))
        Said(stringResource(R.string.id_sharp_state, n.sharp, Fmt.num(n.progress.sharp * 100L / n.parts)))
        Bar(n.progress.sharp.toFloat() / n.parts)
        n.saved?.let { Said(saved.format(it)) }
        n.error?.let { Said(it) }
        Buttons {
            Action(R.string.id_sharp_watch, n.progress.small > 0, true) { context.startActivity(Intent(context, SharpPlayerActivity::class.java)) }
            if (n.running) Action(R.string.uq_job_stop) { Sharp.stop() } else Action(R.string.id_sharp_clear) { Sharp.clear() }
        }
        return
    }
    val l = linkField(link)
    var name by rememberSaveable { mutableStateOf("") }
    Field(name, R.string.id_name, ltr = false) { name = it }
    val film = stringResource(R.string.id_film)
    Buttons {
        listOf(480, 720, 1080).forEach { h ->
            androidx.compose.material3.OutlinedButton(enabled = good(l) && !d.busy, onClick = {
                val u = l.trim(); val t = name.trim().ifEmpty { film }
                // The film goes on when this screen is closed.
                Lab.scope.launch { try { Sharp.run(u, t, h) } catch (e: Exception) { if (Sharp.now.value == null) withContext(Dispatchers.Main) { d.message = e.message } } }
            }) { Text("${Fmt.num(h.toLong())}p") }
        }
    }
    Note(stringResource(R.string.id_sharp_how))
}

// ---- 4 ----

@Composable
private fun Future(items: List<DownloadItem>) {
    val context = LocalContext.current
    val s by AppGraph.api.settings.collectAsStateWithLifecycle(Settings())
    val o by R1ab.extras(context).options.collectAsStateWithLifecycle()
    val open = items.filter { it.state !in listOf(DownloadState.COMPLETED, DownloadState.FAILED, DownloadState.CANCELLED) }.sortedBy { it.queuePosition }
    if (open.isEmpty()) { Note(stringResource(R.string.id_future_empty)); return }
    val core = IdeaApp.core
    val speedNow = open.sumOf { it.bytesPerSecond }
    val minute = System.currentTimeMillis() / 60_000
    val r = remember(open.map { it.id to it.state }, minute, s, o.windowDays) {
        Forecast.run(
            open.map { Forecast.Task(it.id, it.fileName, it.downloadedBytes, it.totalBytes, it.networkRule != NetworkRule.ANY, it.speedLimitBytesPerSecond ?: 0, it.scheduledAtMillis ?: 0, it.state == DownloadState.PAUSED) },
            Forecast.Rules(s.maxParallelDownloads, s.dailyWindow?.let { DailyWindow.parse(it) }, o.windowDays, s.globalSpeedLimitBytesPerSecond ?: 0, core.onWifi()),
            core.speeds, System.currentTimeMillis(), ZoneId.systemDefault(), 48, speedNow.takeIf { it > 0 } ?: 1_000_000,
        )
    }
    var h by remember { mutableFloatStateOf(0f) }
    val at = r.startMs + (h * 3_600_000).toLong()
    Text(stringResource(R.string.id_future_at, hours(at)), style = MaterialTheme.typography.titleMedium)
    Slider(h, { h = it }, valueRange = 0f..48f)
    r.lines.forEach { l ->
        val f = r.at(l, at)
        Text(l.name, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content), maxLines = 1, modifier = Modifier.padding(top = 8.dp))
        Bar(f)
        Text(
            when {
                l.likely == null -> stringResource(R.string.id_future_never)
                f >= 1f -> stringResource(R.string.id_future_ready, hour(l.likely!!))
                l.late == null -> stringResource(R.string.id_future_from, hours(l.early ?: l.likely!!))
                else -> stringResource(R.string.id_future_range, hours(l.early ?: l.likely!!), hours(l.late!!))
            }, style = MaterialTheme.typography.bodySmall,
        )
    }
    Note(stringResource(R.string.id_future_from_what, Fmt.num(core.speeds.samples.toLong())))
}

// ---- 6, 7, 8 ----

@Composable
private fun MinuteTool(d: Doer, id: Long?, link: String?) {
    val l = linkField(link)
    var words by rememberSaveable { mutableStateOf("") }
    var given by rememberSaveable { mutableStateOf("") }
    var subs by remember(l, given) { mutableStateOf<Look.Subtitles?>(null) }
    var found by remember(l) { mutableStateOf<List<Speech.Line>?>(null) }
    var part by remember { mutableFloatStateOf(-1f) }
    val h = hold()
    val saved = stringResource(R.string.id_saved); val none = stringResource(R.string.id_minute_none); val noSubs = stringResource(R.string.id_minute_no_subs); val noParts = stringResource(R.string.id_no_parts)
    Field(words, R.string.id_minute_words, ltr = false) { words = it }
    Field(given, R.string.id_minute_subs) { given = it }
    Action(R.string.id_minute_find, good(l) && words.isNotBlank() && !d.busy, true) {
        val w = words
        d.run {
            val s = subs ?: plain(noParts) { val f = open(id, link.orEmpty(), l); h.far = f; try { Look.subtitles(f, given) } catch (e: IOException) { throw if (e.message == "no subtitles") IOException(noSubs) else e } }.also { subs = it }
            found = FindMinute.find(s.lines, w)
            if (found!!.isEmpty()) none else null
        }
    }
    if (part >= 0) Bar(part)
    found.orEmpty().take(30).forEach { line ->
        ClickRow(Look.clock(line.fromMs), line.text, stringResource(R.string.id_minute_get), enabled = !d.busy) {
            d.run { try { val n = Look.clip(h.far!!, subs!!.movie, line) { part = it }; saved.format(n) } finally { part = -1f } }
        }
    }
}

@Composable
private fun LectureTool(d: Doer, id: Long?, link: String?) {
    val l = linkField(link)
    var plan by remember(l) { mutableStateOf<Pair<Mp4Clip.Movie, RemoteVideo.Lecture>?>(null) }
    var part by remember { mutableFloatStateOf(-1f) }
    val h = hold()
    val done = stringResource(R.string.id_lecture_done); val noParts = stringResource(R.string.id_no_parts)
    Action(R.string.id_lecture_check, good(l) && !d.busy, plan == null) { d.run { plan = plain(noParts) { val f = open(id, link.orEmpty(), l); h.far = f; Look.lecture(f) }; null } }
    plan?.let { (m, x) ->
        Said(stringResource(R.string.id_lecture_cost, Fmt.bytes(x.networkBytes), Fmt.bytes(x.fullBytes)))
        if (!x.worth) Note(stringResource(R.string.id_lecture_not_worth))
        Action(R.string.id_lecture_get, !d.busy, true) { d.run { try { val (a, b, n) = Look.saveLecture(h.far!!, m, x) { part = it }; done.format(a, b, n) } finally { part = -1f } } }
    }
    if (part >= 0) Bar(part)
}

@Composable
private fun PagesTool(d: Doer, id: Long?, link: String?) {
    val l = linkField(link)
    var pdf by remember(l) { mutableStateOf<PdfFile?>(null) }
    var count by remember(l) { mutableStateOf(0) }
    var pages by rememberSaveable { mutableStateOf("") }
    val h = hold()
    val saved = stringResource(R.string.id_pages_saved); val bad = stringResource(R.string.id_pages_bad); val noParts = stringResource(R.string.id_no_parts)
    Action(R.string.id_pages_open, good(l) && !d.busy, pdf == null) { d.run { plain(noParts) { val f = open(id, link.orEmpty(), l); h.far = f; val p = PdfFile(f); count = p.pageCount; pdf = p }; null } }
    pdf?.let { p ->
        Said(stringResource(R.string.id_pages_count, Fmt.num(count.toLong()), Fmt.bytes(h.far?.size ?: 0)))
        Field(pages, R.string.id_pages_which) { pages = it }
        Action(R.string.id_pages_get, pages.isNotBlank() && !d.busy, true) {
            val t = Numerals.toLatin(pages)
            d.run { val w = PdfFile.parsePages(t, count) ?: throw IOException(bad); val n = Look.pages(h.far!!, p, w, t) {}; saved.format(n, Fmt.bytes(p.fetched)) }
        }
    }
}

// ---- 10, 11, 12 ----

@Composable
private fun CalendarTool(d: Doer) {
    val context = LocalContext.current
    val ask = asking(d)
    var on by remember { mutableStateOf(CalendarJob.on && CalendarJob.allowed(context)) }
    var found by remember { mutableStateOf<List<CalendarLinks.Find>?>(null) }
    val added = stringResource(R.string.id_cal_added); val had = stringResource(R.string.id_cal_had)
    SwitchRow(stringResource(R.string.id_cal_auto), on, supporting = stringResource(R.string.id_cal_auto_note)) { v ->
        fun set(x: Boolean) { on = x; Lab.put("calendar", if (x) "1" else ""); CalendarJob.plan(context) }
        if (v) ask(Manifest.permission.READ_CALENDAR) { set(true) } else set(false)
    }
    Action(R.string.id_cal_look, !d.busy, true) { ask(Manifest.permission.READ_CALENDAR) { d.run { found = CalendarJob.find(context); null } } }
    found?.let { l ->
        if (l.isEmpty()) Said(stringResource(R.string.id_cal_none))
        l.forEach { f -> ClickRow(f.event.title, f.url, stringResource(R.string.id_cal_get, hour(f.event.startMs)), ltrValue = true) { d.run { if (CalendarJob.get(f)) added else had } } }
    }
}

@Composable
private fun BalanceTool(d: Doer, items: List<DownloadItem>) {
    val ask = asking(d)
    var code by rememberSaveable { mutableStateOf(Lab.get("balance_code")) }
    var n by remember { mutableStateOf(0) }
    Field(code, R.string.id_bal_code) { code = it }
    Action(R.string.id_bal_ask, code.isNotBlank() && !d.busy, true) { val c = Numerals.toLatin(code.trim()); ask(Manifest.permission.CALL_PHONE) { d.run { Lab.put("balance_code", c); Balance.ask(c); n++; null } } }
    Note(stringResource(R.string.id_bal_codes))
    remember(n) { Balance.saved }?.let { (text, at) ->
        val b = remember(text) { BalanceText.parse(text) }
        SectionTitle(hours(at))
        if (b?.bytes != null) {
            Said(stringResource(R.string.id_bal_left, Fmt.bytes(b.bytes!!)))
            // Only what may use mobile data counts.
            val need = items.filter { it.networkRule == NetworkRule.ANY && it.state !in listOf(DownloadState.COMPLETED, DownloadState.FAILED, DownloadState.CANCELLED, DownloadState.PAUSED) }.sumOf { ((it.totalBytes ?: 0) - it.downloadedBytes).coerceAtLeast(0) }
            if (need > 0) Said(stringResource(if (BalanceText.enough(b.bytes!!, need)) R.string.id_bal_enough else R.string.id_bal_short, Fmt.bytes(need)))
        }
        b?.money?.let { Said(stringResource(R.string.id_bal_money, it)) }
        b?.until?.let { Said(stringResource(R.string.id_bal_until, it)) }
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content))
    }
}

@Composable
private fun BrakeTool(d: Doer) {
    val address by BrakePage.address.collectAsStateWithLifecycle()
    val brake = IdeaApp.core.brake
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(1_000); tick++ } }
    val left = remember(tick) { brake.leftSeconds }
    if (left > 0) Said(stringResource(R.string.id_brake_on, Fmt.num((left + 59) / 60)))
    Buttons {
        Action(R.string.id_brake_button, left == 0L) { brake.press(); tick++ }
        if (left > 0) Action(R.string.id_brake_release) { brake.release(); tick++ }
    }
    SwitchRow(stringResource(R.string.id_brake_page), address != null, supporting = stringResource(R.string.id_brake_page_note)) { v -> d.run { if (v) BrakePage.start() else BrakePage.stop(); null } }
    address?.let { CodePicture(remember(it) { com.powerfast.core.unique.Qr.make(it) }); Text(it, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)) }
}

// ---- 14, 15 ----

@Composable
private fun FeelTool() {
    var shake by remember { mutableStateOf(Feel.onShake) }; var tenth by remember { mutableStateOf(Feel.onTenth) }
    if (Feel.sensorThere()) SwitchRow(stringResource(R.string.id_feel_shake), shake, supporting = stringResource(R.string.id_feel_shake_note)) { shake = it; Lab.put("feel_shake", if (it) "1" else "") }
    SwitchRow(stringResource(R.string.id_feel_tenth), tenth, supporting = stringResource(R.string.id_feel_tenth_note)) { tenth = it; Lab.put("feel_tenth", if (it) "1" else "") }
    Note(stringResource(R.string.id_feel_learn))
    Buttons { listOf(30, 70, 100).forEach { p -> androidx.compose.material3.OutlinedButton({ Feel.buzz(p / 100.0) }) { Text("${Fmt.num(p.toLong())}%") } } }
}

@Composable
private fun WallTool(d: Doer) {
    val context = LocalContext.current
    val cannot = stringResource(R.string.id_wall_cannot)
    Action(R.string.id_wall_set, true, true) {
        val me = ComponentName(context, DevelopWallpaper::class.java)
        runCatching { context.startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, me)) }
            .recoverCatching { context.startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)) }.onFailure { d.message = cannot }
    }
    val items by AppGraph.api.downloads.collectAsStateWithLifecycle(emptyList())
    items.filter { it.state == DownloadState.RUNNING || it.state == DownloadState.PAUSED }.take(4).forEach { Text(it.fileName, Modifier.padding(top = 12.dp), maxLines = 1); Poster(it) }
}

// ---- 17, 18, 19 ----

@Composable
private fun PaperTool(d: Doer) {
    val context = LocalContext.current
    val ask = asking(d)
    var camera by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf<List<String>>(emptyList()) }
    var hit by remember { mutableStateOf<Triple<String, String, Long?>?>(null) }
    val none = stringResource(R.string.id_paper_dead)
    if (camera) {
        PaperCamera(onFound = { camera = false; found = it; hit = null; d.run { hit = PaperLink.alive(it); if (hit == null) none else null } }, onFail = { camera = false; d.message = it })
        Note(stringResource(R.string.id_paper_hold))
        Action(R.string.uq_job_stop) { camera = false }
    } else Action(R.string.id_paper_start, !d.busy, true) { d.message = null; ask(Manifest.permission.CAMERA) { found = emptyList(); camera = true } }
    fun add(u: String) = R1ab.open(context, Intent(context, MainActivity::class.java).setAction(Intent.ACTION_VIEW).setData(Uri.parse(u)).putExtra(R1ab.EXTRA_NO_QUICK, true))
    hit?.let { (u, type, size) -> ClickRow(u, listOfNotNull(type.ifEmpty { null }, size?.let { Fmt.bytes(it) }).joinToString(" · "), stringResource(R.string.id_paper_add)) { add(u) } }
    if (hit == null && !d.busy) found.take(3).forEach { u -> ClickRow(u, supporting = stringResource(R.string.id_paper_guess)) { add(u) } }
}

@Composable
private fun StickerTool(d: Doer, item: DownloadItem?) {
    val a = LocalActivity.current
    val context = LocalContext.current
    val there = remember { Stickers.there(context) }
    if (there == null) { Said(stringResource(R.string.id_nfc_none)); return }
    if (!there) Said(stringResource(R.string.id_nfc_off))
    val scope = rememberCoroutineScope()
    val api = remember { R1ab.extras(context) }
    val hold = stringResource(R.string.id_nfc_hold); val ok = stringResource(R.string.id_nfc_written)
    var waiting by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    fun write(s: suspend () -> Sticker) {
        val act = a ?: return
        waiting?.cancel()
        d.message = hold
        waiting = scope.launch { try { Stickers.write(act, s()); d.message = ok } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) { d.message = e.message } finally { waiting = null } }
    }
    Buttons {
        Action(R.string.id_nfc_start, there) { write { Sticker.StartQueue } }
        Action(R.string.id_nfc_pause, there) { write { Sticker.PauseAll } }
        if (item != null) Action(R.string.id_nfc_file, there, true) { write { Sticker.Link(item.url, item.fileName, item.totalBytes, api.extras(item.id)?.hashes?.get("sha256")) } }
        if (waiting != null) Action(R.string.uq_job_stop) { waiting?.cancel(); d.message = null }
    }
    if (item != null) Note(stringResource(R.string.id_nfc_file_note, item.fileName))
}

@Composable
private fun RepairTool(d: Doer, item: DownloadItem?, link: String?) {
    var page by rememberSaveable { mutableStateOf(link.orEmpty()) }
    var what by rememberSaveable { mutableStateOf(item?.failureDetail.orEmpty()) }
    var case by remember { mutableStateOf<Repair.Case?>(null) }
    var fix by remember { mutableStateOf<Repair.Fix?>(null) }
    val kept = stringResource(R.string.id_fix_kept); val wrong = stringResource(R.string.id_fix_wrong)
    Note(stringResource(R.string.id_fix_page))
    Field(page, R.string.id_fix_address) { page = it; case = null; fix = null }
    Field(what, R.string.id_fix_what, ltr = false) { what = it }
    Action(R.string.id_fix_record, good(page) && !d.busy, case == null) { d.run { fix = null; case = Repair.record(page.trim(), what.ifBlank { "the download link was not found" }, item?.fileName, item?.totalBytes); null } }
    case?.let { c ->
        Said(stringResource(R.string.id_fix_hidden, Fmt.num(c.tape.marks.toLong())))
        Text(c.tape.page.take(1_500), style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), maxLines = 12)
        Note(stringResource(R.string.id_fix_send))
        Action(R.string.id_fix_ask, !d.busy, fix == null) { d.run { fix = Repair.repair(c); null } }
    }
    fix?.let { f ->
        SectionTitle(stringResource(R.string.id_fix_steps))
        f.steps.forEachIndexed { k, s -> Text("${Fmt.num(k + 1L)}. $s", style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr)) }
        Action(R.string.id_fix_keep, !d.busy, true) { d.run { Repair.keep(f)?.let { wrong.format(it) } ?: kept } }
    }
}

// ---- 20, 21, 22 ----

@Composable
private fun ClassTool(d: Doer) {
    val now by Lessons.now.collectAsStateWithLifecycle()
    val n = now
    val ask = asking(d)
    val saved = stringResource(R.string.id_saved)
    fun go(f: suspend () -> String?) = Lab.scope.launch { val m = try { f() } catch (e: Exception) { if (e.message == "stopped") null else e.message }; withContext(Dispatchers.Main) { d.message = m } }
    val wifi = stringResource(R.string.uq_near_no_wifi)
    val send = chooser { u -> go { try { Lessons.send(u); null } catch (e: IOException) { if (e.message == "wifi") wifi else throw e } } }
    var camera by remember { mutableStateOf(false) }
    if (n?.running == true) {
        n.code?.let { c -> Note(stringResource(R.string.id_class_show)); CodePicture(remember(c) { com.powerfast.core.unique.Qr.make(c) }) }
        if (n.name.isNotEmpty()) Said("${n.name} · ${Fmt.bytes(n.size)}") else Said(stringResource(R.string.id_class_wait))
        Bar(n.part)
        if (n.code != null) Said(stringResource(R.string.id_class_phones, Fmt.num(n.listeners.toLong()), Fmt.num(n.finished.toLong())))
        Action(R.string.uq_job_stop) { Lessons.stop() }
        return
    }
    n?.saved?.let { Said(saved.format(it)) }
    if (camera) {
        CameraView(onText = { t -> if (t.startsWith(Lessons.PREFIX)) { camera = false; go { Lessons.receive(t); null } } }, onFile = {}, onFail = { camera = false; d.message = it })
        Action(R.string.uq_job_stop) { camera = false }
    } else Buttons { Action(R.string.id_class_send, true, true) { send() }; Action(R.string.id_class_receive) { ask(Manifest.permission.CAMERA) { camera = true } } }
}

@Composable
private fun SkyTool(d: Doer) {
    var got by remember { mutableStateOf<Sky.Opened?>(null) }
    var read by remember { mutableStateOf(0L) }
    var stop by remember { mutableStateOf(false) }
    DisposableEffect(Unit) { onDispose { stop = true; got?.close() } }
    val none = stringResource(R.string.id_sky_none); val saved = stringResource(R.string.id_sky_saved)
    val pick = chooser { u -> got?.close(); got = null; stop = false; d.run { val o = Sky.open(u, { stop }) { b -> if (b - read > 4L shl 20 || b < read) read = b }; got = o; if (o.files.isEmpty()) none else null } }
    Action(R.string.id_sky_pick, !d.busy, true) { read = 0; pick() }
    if (d.busy && read > 0) Said(Fmt.bytes(read))
    got?.files.orEmpty().let { l ->
        val whole = l.filter { it.complete }
        if (whole.size > 1) Action(R.string.id_sky_all, !d.busy) { d.run { whole.forEach { f -> Look.save(f.path.substringAfterLast('/'), null) { o -> o.outputStream().use(f::copy) } }; saved.format(whole.size) } }
        l.take(300).forEach { f -> ClickRow(f.path, Fmt.bytes(f.size), stringResource(if (f.complete) R.string.id_sky_save else R.string.id_sky_half), enabled = f.complete && !d.busy) { d.run { Look.save(f.path.substringAfterLast('/'), null) { o -> o.outputStream().use(f::copy) }; saved.format(1) } } }
    }
}

@Composable
private fun ShrinkTool(d: Doer, item: DownloadItem?, link: String?) {
    val context = LocalContext.current
    val ask = asking(d)
    var paired by remember { mutableStateOf(HomePc.paired) }
    var camera by remember { mutableStateOf(false) }
    val bad = stringResource(R.string.id_pc_bad)
    if (paired == null) {
        var text by remember { mutableStateOf("") }
        Note(stringResource(R.string.id_pc_how))
        Action(R.string.id_pc_script) { com.powerfast.downloader.ui.common.Platform.shareText(context, context.assets.open("powerfast_shrink.py").bufferedReader().use { it.readText() }) }
        if (camera) CameraView(onText = { t -> if (t.startsWith(HomeComputer.PREFIX)) { camera = false; if (HomePc.pair(t)) paired = HomePc.paired else d.message = bad } }, onFile = {}, onFail = { camera = false; d.message = it })
        else Action(R.string.id_pc_scan, true, true) { ask(Manifest.permission.CAMERA) { camera = true } }
        Field(text, R.string.id_pc_line) { text = it }
        Action(R.string.id_pc_pair, text.isNotBlank()) { if (HomePc.pair(text)) paired = HomePc.paired else d.message = bad }
        return
    }
    var s by remember { mutableStateOf<HomeComputer.State?>(null) }
    LaunchedEffect(Unit) {
        while (true) { val x = withContext(Dispatchers.IO) { runCatching { HomePc.state() } }; x.onSuccess { s = it }.onFailure { if (Lab.get("home_order").isNotEmpty()) d.message = it.message }; delay(3_000) }
    }
    val now = s
    if (now != null) {
        Text(now.name, style = MaterialTheme.typography.titleMedium)
        Said(stringResource(when (now.step) { "downloading" -> R.string.id_pc_fetching; "shrinking" -> R.string.id_pc_shrinking; "ready" -> R.string.id_pc_ready; "failed" -> R.string.id_pc_failed; else -> R.string.id_pc_waiting }))
        now.error?.let { Said(it) }
        if (now.ready) Said("${Fmt.bytes(now.inBytes)} → ${Fmt.bytes(now.outBytes)}") else Bar(now.percent / 100f)
        val added = stringResource(R.string.id_pc_added)
        Buttons { if (now.ready) Action(R.string.id_pc_get, !d.busy, true) { d.run { HomePc.get(now); s = null; added } }; Action(R.string.action_cancel) { d.run { HomePc.cancel(); s = null; null } } }
        return
    }
    val l = linkField(link)
    val film = stringResource(R.string.id_film)
    Buttons { listOf(360, 480, 720).forEach { h -> androidx.compose.material3.OutlinedButton(enabled = good(l) && !d.busy, onClick = { d.run { s = HomePc.order(l.trim(), (item?.fileName ?: film).let { Look.base(it) } + ".mp4", h, null); null } }) { Text("${Fmt.num(h.toLong())}p") } } }
    ClickRow(stringResource(R.string.id_pc_forget), paired!!.address, ltrValue = true) { HomePc.forget(); paired = null }
}
