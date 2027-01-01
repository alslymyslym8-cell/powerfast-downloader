package com.powerfast.downloader.nearby

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.r1ab.Numerals
import com.powerfast.core.unique.MovingCode
import com.powerfast.core.unique.Qr
import com.powerfast.core.unique.Ticket
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.r1ab.ClickRow
import com.powerfast.downloader.r1ab.Note
import com.powerfast.downloader.r1ab.R1abScaffold
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.downloads.DownloadsShared
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val HOTSPOT = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.NEARBY_WIFI_DEVICES else Manifest.permission.ACCESS_FINE_LOCATION

/** Send and receive files between phones without the internet, and share mobile data (X13, X14, X27, R19). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NearbyScreen(file: Long?, onBack: () -> Unit) {
    val context = LocalContext.current
    val links = remember { DownloadsShared.nearby(context) }
    val scope = rememberCoroutineScope()
    val offer by Nearby.offer.collectAsStateWithLifecycle()
    val lending by links.lending.collectAsStateWithLifecycle()
    val lenders by links.lenders.collectAsStateWithLifecycle()
    var message by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var work by remember { mutableStateOf<Job?>(null) }
    var camera by remember { mutableStateOf(false) }
    var moving by remember { mutableStateOf<MovingCode.Sender?>(null) }
    var found by remember { mutableStateOf<Ticket?>(null) }
    var askLend by remember { mutableStateOf(false) }
    var phones by remember { mutableStateOf<List<android.bluetooth.BluetoothDevice>?>(null) }
    var target by remember { mutableStateOf<Uri?>(null) }
    LaunchedEffect(file) { if (file != null) target = runCatching { AppGraph.api.openTarget(file) }.getOrNull()?.let(Uri::parse) }

    val failed = stringResource(R.string.r1ab_action_failed)
    val noWifi = stringResource(R.string.uq_near_no_wifi)
    val noReach = stringResource(R.string.uq_near_unreachable)
    val noBluetooth = stringResource(R.string.uq_near_no_bluetooth)
    val denied = stringResource(R.string.uq_near_denied)
    val started = stringResource(R.string.uq_near_started)
    val badCode = stringResource(R.string.uq_near_bad)
    fun say(e: Exception) {
        message = when (e.message) {
            "wifi" -> noWifi
            "unreachable", "join" -> noReach
            "bluetooth" -> noBluetooth
            else -> if (e is SecurityException) denied else "$failed: ${e.message ?: e.javaClass.simpleName}"
        }
    }
    fun run(block: suspend () -> Unit) {
        busy = true
        message = null
        work = scope.launch {
            try { block() } catch (e: CancellationException) { throw e } catch (e: Exception) { say(e) } finally { busy = false }
        }
    }

    // One permission at a time, asked when its button is pressed.
    var then by remember { mutableStateOf<(() -> Unit)?>(null) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) then?.invoke() else message = denied; then = null }
    fun with(permission: String?, action: () -> Unit) {
        if (permission == null || ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) action()
        else { then = action; ask.launch(permission) }
    }
    val bluetooth = if (Build.VERSION.SDK_INT >= 31) Manifest.permission.BLUETOOTH_CONNECT else null
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u -> if (u != null) { target = u; moving = null } }
    fun arrived(text: String) {
        val t = Ticket.fromText(text)?.takeIf { it.kind != Ticket.Kind.TEAM } ?: return
        camera = false
        found = t
    }

    DisposableEffect(Unit) { onDispose { Nearby.stopBluetooth() } }
    R1abScaffold(title = stringResource(R.string.uq_near_title), onBack = onBack) {
        Note(stringResource(R.string.uq_near_note))
        message?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp).semantics { liveRegion = LiveRegionMode.Polite }) }
        if (busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 8.dp))
            TextButton(onClick = { work?.cancel() }) { Text(stringResource(R.string.uq_job_stop)) }
        }

        // ---- send ----
        SectionTitle(stringResource(R.string.uq_near_send))
        val o = offer
        val m = moving
        if (o != null) {
            Text(stringResource(R.string.uq_near_sending, o.ticket.name, Fmt.bytes(o.sent), Fmt.bytes(o.ticket.size)), style = MaterialTheme.typography.bodyLarge)
            TicketView(o.ticket, onPlay = { run { Sound.play(o.ticket.toBytes()) } }, busy = busy)
            OutlinedButton(onClick = { with(bluetooth) { try { Nearby.giveOverBluetooth(o.ticket); message = null } catch (e: Exception) { say(e) } } }) { Text(stringResource(R.string.uq_near_give_bt)) }
            TextButton(onClick = { Nearby.stopOffer() }) { Text(stringResource(R.string.uq_near_stop_offer)) }
        } else if (m != null) {
            Note(stringResource(R.string.uq_near_moving_show))
            MovingCodeView(m)
            TextButton(onClick = { moving = null }) { Text(stringResource(R.string.uq_job_stop)) }
        } else {
            OutlinedButton(onClick = { pick.launch(arrayOf("*/*")) }) { Text(stringResource(R.string.uq_near_pick)) }
            val t = target
            if (t != null) {
                val info = remember(t) { runCatching { Nearby.nameAndSize(t) }.getOrNull() }
                if (info == null) Note(stringResource(R.string.uq_near_no_file)) else {
                    Text("${info.first} · ${Fmt.bytes(info.second)}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(enabled = !busy, onClick = { run { Nearby.offer(t, ownHotspot = false) } }) { Text(stringResource(R.string.uq_near_wifi)) }
                        OutlinedButton(enabled = !busy, onClick = { with(HOTSPOT) { run { Nearby.offer(t, ownHotspot = true) } } }) { Text(stringResource(R.string.uq_near_hotspot)) }
                        if (info.second <= MovingCode.MAX_SIZE) OutlinedButton(enabled = !busy, onClick = {
                            run {
                                moving = withContext(Dispatchers.IO) {
                                    val b = context.contentResolver.openInputStream(t)?.use { it.readBytes() } ?: throw IOException("cannot open the file")
                                    MovingCode.Sender(info.first, b)
                                }
                            }
                        }) { Text(stringResource(R.string.uq_near_moving)) }
                    }
                    Note(stringResource(R.string.uq_near_ways))
                }
            }
        }

        // ---- receive ----
        SectionTitle(stringResource(R.string.uq_near_receive))
        if (camera) {
            CameraView(
                onText = { text -> if (text.startsWith(Ticket.PREFIX)) arrived(text) },
                onFile = { r ->
                    camera = false
                    run {
                        val name = withContext(Dispatchers.IO) {
                            val f = File(context.cacheDir, "moving-${System.nanoTime()}")
                            try { f.writeBytes(r.data); DownloadsShared.publish(context, f, File(r.name).name.ifBlank { "file" }, null).name } finally { f.delete() }
                        }
                        message = context.getString(R.string.uq_near_saved, name)
                    }
                },
                onFail = { camera = false; message = if (it == "parts") badCode else "$failed: $it" },
            )
            TextButton(onClick = { camera = false }) { Text(stringResource(R.string.uq_job_stop)) }
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy, onClick = { message = null; with(Manifest.permission.CAMERA) { camera = true } }) { Text(stringResource(R.string.uq_near_scan)) }
                OutlinedButton(enabled = !busy, onClick = {
                    with(Manifest.permission.RECORD_AUDIO) { run { found = Ticket.fromBytes(Sound.listen()) } }
                }) { Text(stringResource(R.string.uq_near_listen)) }
                OutlinedButton(enabled = !busy, onClick = {
                    with(bluetooth) { try { phones = Nearby.pairedPhones() } catch (e: Exception) { say(e) } }
                }) { Text(stringResource(R.string.uq_near_ask_bt)) }
            }
            Note(stringResource(R.string.uq_near_receive_note))
        }

        // ---- mobile data ----
        SectionTitle(stringResource(R.string.uq_near_data))
        val l = lending
        if (l != null) {
            Text(stringResource(R.string.uq_near_lent, Fmt.bytes(l.usedBytes), Fmt.bytes(l.limitBytes)), style = MaterialTheme.typography.bodyLarge)
            TicketView(l.ticket, onPlay = { run { Sound.play(l.ticket.toBytes()) } }, busy = busy)
            TextButton(onClick = { scope.launch(Dispatchers.IO) { links.stopLending() } }) { Text(stringResource(R.string.uq_near_lend_stop)) }
        } else {
            ClickRow(stringResource(R.string.uq_near_lend), supporting = stringResource(R.string.uq_near_lend_note)) { askLend = true }
        }
        lenders.forEach { t ->
            ClickRow(stringResource(R.string.uq_near_lender, t.name), supporting = stringResource(R.string.uq_near_lender_note)) { links.forget(t) }
        }
    }

    if (askLend) {
        TextInputDialog(
            title = stringResource(R.string.uq_near_lend),
            initial = "500",
            label = stringResource(R.string.uq_near_lend_label),
            note = stringResource(R.string.uq_near_lend_ask),
            ltr = true,
            keyboardNumber = true,
            validate = { v -> if (Numerals.toLatin(v.trim()).toLongOrNull()?.let { it in 1L..1_000_000L } == true) null else "1 – 1000000" },
            onConfirm = { v ->
                Numerals.toLatin(v.trim()).toLongOrNull()?.let { mb -> run { withContext(Dispatchers.IO) { links.lend(Nearby.phoneName, mb shl 20) } } }
                askLend = false
            },
            onDismiss = { askLend = false },
        )
    }
    phones?.let { list ->
        AlertDialog(
            onDismissRequest = { phones = null },
            title = { Text(stringResource(R.string.uq_near_ask_bt)) },
            text = {
                androidx.compose.foundation.layout.Column(Modifier.verticalScroll(rememberScrollState())) {
                    if (list.isEmpty()) Text(stringResource(R.string.uq_near_no_bluetooth))
                    list.forEach { d -> ClickRow(Nearby.nameOf(d)) { phones = null; run { found = Nearby.askOverBluetooth(d) } } }
                }
            },
            confirmButton = { TextButton(onClick = { phones = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
    found?.let { t ->
        val lane = t.kind == Ticket.Kind.LANE
        AlertDialog(
            onDismissRequest = { found = null },
            title = { Text(if (lane) stringResource(R.string.uq_near_use_lane, t.name) else t.name) },
            text = {
                val w = t.wifi
                Text(
                    if (lane) stringResource(R.string.uq_near_use_lane_note, Fmt.bytes(t.size))
                    else if (w != null && Build.VERSION.SDK_INT < 29) stringResource(R.string.uq_near_join_by_hand, w.ssid, w.pass)
                    else stringResource(R.string.uq_near_accept, Fmt.bytes(t.size)),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    found = null
                    if (lane) links.use(t) else run { Nearby.receive(t); message = started }
                }) { Text(stringResource(if (lane) R.string.uq_near_use else R.string.uq_near_get)) }
            },
            dismissButton = { TextButton(onClick = { found = null }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

@Composable
internal fun TicketView(t: Ticket, onPlay: (() -> Unit)?, busy: Boolean) {
    Note(stringResource(R.string.uq_near_show))
    val code = remember(t) { Qr.make(t.toText()) }
    CodePicture(code)
    if (onPlay != null) OutlinedButton(enabled = !busy, onClick = onPlay) { Text(stringResource(R.string.uq_near_play)) }
}

/** Black on white in every theme, because cameras read it better. */
@Composable
internal fun CodePicture(code: Qr.Code) {
    val label = stringResource(R.string.uq_near_code)
    Canvas(Modifier.widthIn(max = 420.dp).fillMaxWidth().aspectRatio(1f).background(Color.White).semantics { contentDescription = label }) {
        val k = size.width / code.size
        for (y in 0 until code.size) {
            var x = 0
            while (x < code.size) {
                if (!code.dark(x, y)) { x++; continue }
                val from = x
                while (x < code.size && code.dark(x, y)) x++
                // A hair larger, so that no light line shows between two rows.
                drawRect(Color.Black, Offset(from * k, y * k), Size((x - from) * k + 0.5f, k + 0.5f))
            }
        }
    }
}

@Composable
internal fun KeepScreenOn() {
    val window = LocalActivity.current?.window
    DisposableEffect(window) {
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

@Composable
private fun MovingCodeView(s: MovingCode.Sender) {
    KeepScreenOn()
    var code by remember(s) { mutableStateOf<Qr.Code?>(null) }
    LaunchedEffect(s) {
        var n = 0
        while (true) {
            val next = withContext(Dispatchers.Default) { Qr.make(s.code(n++)) }
            code = next
            delay(MOVING_MS)
        }
    }
    code?.let { CodePicture(it) }
    Note(stringResource(R.string.uq_near_moving_time, Fmt.num((s.parts * 1.3 * (MOVING_MS + 20) / 1000).toLong() + 1)))
}

@Composable
internal fun CameraView(onText: (String) -> Unit, onFile: (MovingCode.Result) -> Unit, onFail: (String) -> Unit) {
    KeepScreenOn()
    val scope = rememberCoroutineScope()
    var known by remember { mutableIntStateOf(0) }
    var needed by remember { mutableIntStateOf(0) }
    val receiver = remember { MovingCode.Receiver() }
    AndroidView(
        factory = { c ->
            CodeCamera(
                c,
                onText = { text ->
                    val r = try { receiver.add(text) } catch (e: IOException) { scope.launch { onFail("parts") }; null }
                    val k = receiver.known; val n = receiver.needed
                    scope.launch { known = k; needed = n; if (r != null) onFile(r) else onText(text) }
                },
                onFail = { e -> scope.launch { onFail(e) } },
            )
        },
        onRelease = { it.close() },
        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth().aspectRatio(if (isWide()) 16f / 9 else 9f / 16),
    )
    if (needed > 0) {
        LinearProgressIndicator(progress = { known.toFloat() / needed }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
        Text(stringResource(R.string.uq_near_parts, Fmt.num(known.toLong()), Fmt.num(needed.toLong())), style = MaterialTheme.typography.bodyMedium)
    } else Note(stringResource(R.string.uq_near_point))
}

@Composable
internal fun isWide(): Boolean = androidx.compose.ui.platform.LocalConfiguration.current.let { it.screenWidthDp > it.screenHeightDp }

private const val MOVING_MS = 110L
