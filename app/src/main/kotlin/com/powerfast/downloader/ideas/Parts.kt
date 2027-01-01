package com.powerfast.downloader.ideas

import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.ideas.DocDiff
import com.powerfast.core.ideas.Face
import com.powerfast.core.ideas.GhostRule
import com.powerfast.core.ideas.Regret
import com.powerfast.core.util.UrlKey
import com.powerfast.downloader.R
import com.powerfast.downloader.lab.Action
import com.powerfast.downloader.lab.Buttons
import com.powerfast.downloader.lab.Lab
import com.powerfast.downloader.lab.Said
import com.powerfast.downloader.lab.rememberDoer
import com.powerfast.downloader.nearby.Nearby
import com.powerfast.downloader.r1ab.ClickRow
import com.powerfast.downloader.r1ab.Note
import com.powerfast.downloader.r1ab.R1ab
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloads.ideas.Far
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.ProbeResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Idea 16. */
@Composable
internal fun FaceView(face: Face, size: Dp) {
    val label = stringResource(R.string.id_face_said, face.word)
    val a = Color.hsv(face.hue.toFloat(), 0.65f, 0.75f); val b = Color.hsv(face.hue2.toFloat(), 0.55f, 0.9f)
    Canvas(Modifier.size(size).clip(RoundedCornerShape(size / 6)).semantics { contentDescription = label }) {
        drawRect(Color.hsv(face.hue.toFloat(), 0.12f, 0.97f))
        val k = this.size.width / (Face.SIZE + 1)
        for (y in 0 until Face.SIZE) for (x in 0 until Face.SIZE) {
            val c = face.cell(x, y)
            if (c == 0) continue
            val at = Offset(k * (x + 0.5f), k * (y + 0.5f)); val s = Size(k + 0.5f, k + 0.5f)
            val colour = if (c == 1) a else b
            when (face.shape) { 0 -> drawRect(colour, at, s); 1 -> drawCircle(colour, k / 2, at + Offset(k / 2, k / 2)); else -> drawRoundRect(colour, at, s, CornerRadius(k / 3)) }
        }
    }
}

@Composable
internal fun Poster(item: DownloadItem, modifier: Modifier = Modifier, version: Int = 0) {
    val picture = remember(item.id) { Posters.saved(item.id) ?: Posters.painted(item.fileName) }
    var made by remember(item.id) { mutableStateOf(picture) }
    LaunchedEffect(item.id, version) { made = withContext(Dispatchers.IO) { Posters.saved(item.id) ?: picture } }
    val cells = Posters.cells(item)
    val label = stringResource(R.string.id_poster)
    Canvas(modifier.fillMaxWidth().aspectRatio(16f / 9).clip(RoundedCornerShape(16.dp)).semantics { contentDescription = label }) {
        drawIntoCanvas { Posters.draw(it.nativeCanvas, made, cells, RectF(0f, 0f, size.width, size.height)) }
    }
}

/** Idea 2: nine pictures, three in a row, each with its time. */
@Composable
internal fun Shots(l: List<Look.Shot>, onPick: ((Look.Shot) -> Unit)? = null) = l.chunked(3).forEach { row ->
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        row.forEach { s ->
            Column(Modifier.weight(1f)) {
                Image(s.picture.asImageBitmap(), Look.clock(s.timeMs), Modifier.fillMaxWidth().aspectRatio(16f / 9).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                Text(Look.clock(s.timeMs), style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr))
            }
        }
        repeat(3 - row.size) { Column(Modifier.weight(1f)) {} }
    }
}

@Composable
internal fun TasteButton(key: Any, open: () -> Far) {
    val d = rememberDoer()
    val shots = remember(key) { mutableStateListOf<Look.Shot>() }
    val cost = stringResource(R.string.id_taste_cost)
    val noParts = stringResource(R.string.id_no_parts)
    Action(R.string.id_taste_button, !d.busy) {
        shots.clear()
        d.run { val t = plain(noParts) { Look.taste(open()) { s -> shots += s } }; cost.format(Look.clock(t.durationMs), Fmt.bytes(t.network)) }
    }
    if (d.busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 6.dp))
    Shots(shots)
    d.message?.let { Said(it) }
}

/** "no parts" is a short word of the service for a site that only gives whole files. */
internal inline fun <T> plain(noParts: String, f: () -> T): T = try { f() } catch (e: java.io.IOException) { if (e.message == "no parts") throw java.io.IOException(noParts) else throw e }

@Composable
internal fun Changes(r: DocDiff.Result) {
    Said(if (r.same) stringResource(R.string.id_diff_same) else stringResource(R.string.id_diff_count, r.changes.size, r.addedWords, r.removedWords))
    r.changes.take(60).forEach { c ->
        Column(Modifier.padding(vertical = 6.dp)) {
            if (c.page > 0) Text(stringResource(R.string.id_diff_page, Fmt.num(c.page.toLong())), style = MaterialTheme.typography.labelMedium)
            if (c.before.isNotBlank()) Text("− " + c.before, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content))
            if (c.after.isNotBlank()) Text("+ " + c.after, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content))
        }
    }
}

@Composable
private fun no(n: GhostRule.No): String = stringResource(
    when (n) {
        GhostRule.No.NOT_FINISHED, GhostRule.No.NO_FINGERPRINT -> R.string.id_ghost_no_file
        GhostRule.No.TOO_SMALL -> R.string.id_ghost_small
        GhostRule.No.LOCAL_LINK -> R.string.id_ghost_local
        GhostRule.No.LINK_EXPIRES -> R.string.id_ghost_expires
        GhostRule.No.LINK_DEAD -> R.string.id_ghost_dead
        GhostRule.No.FILE_CHANGED -> R.string.id_ghost_changed
        GhostRule.No.NEEDS_LOGIN -> R.string.id_ghost_login
    },
)

/** The original ideas for one download (docs/ORIGINAL_IDEAS.md 1, 2, 5, 13, 15, 16, 19 and the way to 6, 7, 8, 18). */
@Composable
internal fun IdeaTaskTools(item: DownloadItem, hash: String?, onChanged: () -> Unit) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val ghosts by IdeaApp.core.ghosts.collectAsStateWithLifecycle()
    val ghost = ghosts[item.id]
    val d = rememberDoer()
    val kind = Regret.kindOf(item.fileName, item.mimeType)
    val done = item.state == DownloadState.COMPLETED
    val mp4 = item.fileName.substringAfterLast('.', "").lowercase() in listOf("mp4", "m4v", "mov") || item.mimeType == "video/mp4"
    fun go(i: Idea) = R1ab.open(context, IdeasScreenIntent.of(context, i).putExtra(R1ab.EXTRA_ID, item.id).putExtra(R1ab.EXTRA_PAGE, item.url))

    SectionTitle(stringResource(R.string.id_title))
    var drawn by remember(item.id) { mutableStateOf(0) }
    Poster(item, Modifier.widthIn(max = 480.dp), drawn)
    Buttons {
        if (Posters.isFilm(item) && !done && Posters.saved(item.id) == null) Action(R.string.id_poster_make, !d.busy) { d.run { Posters.make(item); drawn++; null } }
        if (item.state == DownloadState.RUNNING || item.state == DownloadState.PAUSED) Action(R.string.id_hand, !d.busy && item.totalBytes != null) { d.run { Nearby.offerGrowing(item.id); withContext(Dispatchers.Main) { R1ab.open(context, R1ab.screenIntent(context, R1ab.ROUTE_NEARBY)) }; null } }
        if (mp4) { Action(R.string.id_minute) { go(Idea.MINUTE) }; Action(R.string.id_lecture) { go(Idea.LECTURE) } }
        if (item.fileName.endsWith(".pdf", true)) Action(R.string.id_pages) { go(Idea.PAGES) }
        if (kind == "video") Action(R.string.id_shrink) { go(Idea.SHRINK) }
        Action(R.string.id_sticker) { go(Idea.STICKER) }
        if (item.state == DownloadState.FAILED) Action(R.string.id_fix) { go(Idea.REPAIR) }
    }
    if (mp4 && !done) TasteButton(item.id) { IdeaApp.core.far(item.id) }

    // ---- 16 and 1 need the fingerprint of the file ----
    val sha = ghost?.sha256 ?: hash
    val face = remember(sha) { sha?.let(Face::of) }
    if (face != null) Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
        FaceView(face, 72.dp)
        Column(Modifier.padding(start = 12.dp)) {
            Text(face.word, style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace, textDirection = TextDirection.Ltr))
            Note(stringResource(R.string.id_face_note))
        }
    }
    if (done) {
        if (face == null) Action(R.string.id_face_make, !d.busy) { d.run { api.hash(item.id, "sha256"); withContext(Dispatchers.Main) { onChanged() }; null } }
        var refused by remember(item.id) { mutableStateOf<GhostRule.No?>(null) }
        if (ghost != null) {
            Said(stringResource(R.string.id_ghost_is, Fmt.bytes(ghost.size)))
            Action(R.string.id_ghost_back, !d.busy, true) { d.run { IdeaApp.core.bringBack(item.id); null } }
        } else {
            Action(R.string.id_ghost_let, !d.busy) { refused = null; d.run { val h = hash ?: api.hash(item.id, "sha256"); refused = IdeaApp.core.letGo(item.id, h); withContext(Dispatchers.Main) { onChanged() }; null } }
            Note(stringResource(R.string.id_ghost_note))
        }
        refused?.let { Said(no(it)) }
        if (DocDiff.readable(item.fileName)) {
            var r by remember(item.id, item.completedAtMillis) { mutableStateOf<DocDiff.Result?>(null) }
            val old = remember(item.id, item.completedAtMillis) { IdeaApp.core.oldCopy(item.id) != null }
            if (old) Action(R.string.id_diff_show, !d.busy, true) { d.run { r = IdeaApp.changes(item); null } } else Note(stringResource(R.string.id_diff_none))
            r?.let { Changes(it) }
        }
    }
    if (d.busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 8.dp))
    d.message?.let { Said(it) }
}

/** In the add sheet: what happened to files like this one (9), a taste (2), and the ways to take only a part (6, 7, 8, 22). */
@Composable
fun IdeaAddHelpers(url: String, probe: ProbeResult?, onChecksum: (String) -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(url) { StickerActivity.expected?.let { (u, h) -> if (u == url.trim() && h != null) { onChecksum(h); StickerActivity.expected = null } } }
    val p = probe?.takeIf { it.error == null && it.blockedReason == null } ?: return
    val kind = Regret.kindOf(p.fileName, p.mimeType)
    val a = remember(url, p) { IdeaApp.regret.about(UrlKey.host(url).orEmpty(), kind, p.totalBytes ?: 0, System.currentTimeMillis()) }
    if (a != null && a.opened * 2 < a.of) Text(
        stringResource(if (a.sameSite) R.string.id_regret_site else R.string.id_regret_kind, Fmt.num(a.opened.toLong()), Fmt.num(a.of.toLong())),
        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary,
    )
    val mp4 = p.resumable && (p.mimeType == "video/mp4" || p.fileName.substringAfterLast('.', "").lowercase() in listOf("mp4", "m4v", "mov"))
    fun go(i: Idea) = R1ab.open(context, IdeasScreenIntent.of(context, i).putExtra(R1ab.EXTRA_PAGE, url.trim()))
    if (mp4) TasteButton(url) { IdeaApp.core.far(url.trim()) }
    if (mp4 || kind == "video" || p.fileName.endsWith(".pdf", true)) Buttons {
        if (mp4) { Action(R.string.id_minute) { go(Idea.MINUTE) }; Action(R.string.id_lecture) { go(Idea.LECTURE) } }
        if (kind == "video" && Lab.secret("home_pc").isNotEmpty()) Action(R.string.id_shrink) { go(Idea.SHRINK) }
        if (p.fileName.endsWith(".pdf", true)) Action(R.string.id_pages) { go(Idea.PAGES) }
    }
}
