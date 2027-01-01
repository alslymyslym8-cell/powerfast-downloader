package com.powerfast.downloader.r1ab

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.r1ab.Numerals
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.downloader.ui.common.speedText
import com.powerfast.model.ArchivedCopy
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.RescueRefusedException
import com.powerfast.model.SlowReason
import com.powerfast.model.TaskExtras
import com.powerfast.model.UniqueOptions
import com.powerfast.model.UpdateState
import kotlinx.coroutines.launch

/** Settings of the unique features (docs/UNIQUE_FEATURES.md). */
@Composable
fun SmartFeaturesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val o by api.options.collectAsStateWithLifecycle()
    val u = o.unique
    val scope = rememberCoroutineScope()
    fun update(f: (UniqueOptions) -> UniqueOptions) { scope.launch { api.updateOptions { it.copy(unique = f(it.unique)) } } }
    var used by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) { used = runCatching { api.bondingUsedBytes() }.getOrDefault(0) }
    var askCap by remember { mutableStateOf(false) }
    var forgotten by remember { mutableStateOf(false) }

    R1abScaffold(title = stringResource(R.string.uq_title), onBack = onBack) {
        Note(stringResource(R.string.uq_note))
        ClickRow(stringResource(R.string.id_title), supporting = stringResource(R.string.id_note)) { R1ab.open(context, R1ab.screenIntent(context, R1ab.ROUTE_IDEAS)) }
        ClickRow(stringResource(R.string.uq_lab), supporting = stringResource(R.string.uq_lab_note)) { R1ab.open(context, R1ab.screenIntent(context, R1ab.ROUTE_LAB)) }
        ClickRow(stringResource(R.string.hp_title), supporting = stringResource(R.string.hp_entry_note)) { R1ab.open(context, R1ab.screenIntent(context, R1ab.ROUTE_HOME_PHONE)) }
        SectionTitle(stringResource(R.string.uq_group_speed))
        SwitchRow(stringResource(R.string.uq_hedge), u.hedgeTail, supporting = stringResource(R.string.uq_hedge_note)) { v -> update { it.copy(hedgeTail = v) } }
        SwitchRow(stringResource(R.string.uq_edges), u.edgesFirst, supporting = stringResource(R.string.uq_edges_note)) { v -> update { it.copy(edgesFirst = v) } }
        SwitchRow(stringResource(R.string.uq_idle), u.fullSpeedWhenIdle, supporting = stringResource(R.string.uq_idle_note)) { v -> update { it.copy(fullSpeedWhenIdle = v) } }
        SwitchRow(stringResource(R.string.uq_polite), u.politeSpeed, supporting = stringResource(R.string.uq_polite_note)) { v -> update { it.copy(politeSpeed = v) } }
        SwitchRow(stringResource(R.string.uq_learn), u.learnSites, supporting = stringResource(R.string.uq_learn_note)) { v -> update { it.copy(learnSites = v) } }
        ClickRow(stringResource(R.string.uq_forget), if (forgotten) stringResource(R.string.uq_forgotten) else null) {
            scope.launch { api.forgetSites(); forgotten = true }
        }

        SectionTitle(stringResource(R.string.uq_group_files))
        SwitchRow(stringResource(R.string.uq_quality), u.betterQuality, supporting = stringResource(R.string.uq_quality_note)) { v -> update { it.copy(betterQuality = v) } }
        ClickRow(stringResource(R.string.uq_look_title), supporting = stringResource(R.string.uq_look_note)) { R1ab.open(context, R1ab.screenIntent(context, R1ab.ROUTE_LOOKS)) }

        SwitchRow(stringResource(R.string.uq_servers), u.allServers, supporting = stringResource(R.string.uq_servers_note)) { v -> update { it.copy(allServers = v) } }

        SectionTitle(stringResource(R.string.uq_group_bond))
        SwitchRow(stringResource(R.string.uq_bond), u.bonding, supporting = stringResource(R.string.uq_bond_note)) { v -> update { it.copy(bonding = v) } }
        ClickRow(
            stringResource(R.string.uq_cap),
            if (u.bondingMonthlyCapBytes == 0L) stringResource(R.string.r1ab_off) else stringResource(R.string.r1ab_value_mb, Fmt.num(u.bondingMonthlyCapBytes shr 20)),
            stringResource(R.string.uq_cap_note, Fmt.bytes(used)),
            enabled = u.bonding,
        ) { askCap = true }
        ClickRow(stringResource(R.string.uq_near_title), supporting = stringResource(R.string.uq_near_note)) { R1ab.open(context, R1ab.screenIntent(context, R1ab.ROUTE_NEARBY)) }
    }
    if (askCap) {
        val range = 0L..1_000_000L
        TextInputDialog(
            title = stringResource(R.string.uq_cap),
            initial = (u.bondingMonthlyCapBytes shr 20).toString(),
            label = stringResource(R.string.uq_cap),
            note = stringResource(R.string.uq_cap_ask),
            ltr = true,
            keyboardNumber = true,
            validate = { v -> if (Numerals.toLatin(v.trim()).toLongOrNull()?.let { it in range } == true) null else "${range.first} – ${range.last}" },
            onConfirm = { v -> Numerals.toLatin(v.trim()).toLongOrNull()?.let { mb -> update { it.copy(bondingMonthlyCapBytes = mb shl 20) } } },
            onDismiss = { askCap = false },
        )
    }
}

@Composable
private fun reasonText(r: SlowReason): String {
    val n = Fmt.num(r.value)
    return when (r.cause) {
        "NOT_RUNNING" -> stringResource(R.string.uq_slow_not_running)
        "WAITING_FOR_NETWORK" -> stringResource(R.string.uq_slow_no_network)
        "APP_LIMIT" -> stringResource(R.string.uq_slow_app_limit, speedText(r.value))
        "TASK_LIMIT" -> stringResource(R.string.uq_slow_task_limit, speedText(r.value))
        "POLITE_LIMIT" -> stringResource(R.string.uq_slow_polite, speedText(r.value))
        "SERVER_REFUSED" -> stringResource(R.string.uq_slow_refused, n)
        "SERVER_CAP" -> stringResource(R.string.uq_slow_server_cap, n)
        "SERVER_SLOW" -> stringResource(R.string.uq_slow_server)
        "ONE_CONNECTION" -> stringResource(R.string.uq_slow_one)
        "NO_RESUME" -> stringResource(R.string.uq_slow_no_resume)
        "SHARED_WITH_OTHERS" -> stringResource(R.string.uq_slow_shared, n)
        "WEAK_NETWORK" -> stringResource(R.string.uq_slow_weak, speedText(r.value))
        "HIGH_DELAY" -> stringResource(R.string.uq_slow_delay, n)
        "TRICKLE" -> stringResource(R.string.uq_slow_trickle)
        else -> stringResource(R.string.uq_slow_nothing)
    }
}

@Composable
private fun Result(text: String) {
    Text(
        text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** "Why is it slow", dead-link rescue and "newer version" for one download, shown where each applies. */
@Composable
internal fun UniqueTaskTools(item: DownloadItem, extras: TaskExtras?, onChanged: () -> Unit) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val main = AppGraph.api
    val scope = rememberCoroutineScope()
    val failed = stringResource(R.string.r1ab_action_failed)
    var busy by remember(item.id) { mutableStateOf(false) }
    fun run(onError: (Throwable) -> Unit, block: suspend () -> Unit) {
        busy = true
        scope.launch {
            try {
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                onError(e)
            } finally {
                busy = false
            }
        }
    }

    if (item.state == DownloadState.COMPLETED) {
        ClickRow(stringResource(R.string.uq_near_send_this), supporting = stringResource(R.string.uq_near_send_this_note)) {
            R1ab.open(context, R1ab.screenIntent(context, R1ab.ROUTE_NEARBY).putExtra(R1ab.EXTRA_ID, item.id))
        }
        com.powerfast.downloader.lab.SoundTools(item)
        var state by remember(item.id) { mutableStateOf<UpdateState?>(null) }
        var error by remember(item.id) { mutableStateOf<String?>(null) }
        SectionTitle(stringResource(R.string.uq_sync_title))
        SwitchRow(stringResource(R.string.uq_sync_auto), extras?.keepInSync == true, supporting = stringResource(R.string.uq_sync_auto_note)) { v ->
            run({ error = it.message }) { api.setKeepInSync(item.id, v); onChanged() }
        }
        OutlinedButton(enabled = !busy, onClick = { error = null; run({ error = "$failed: ${it.message}" }) { state = api.checkForUpdate(item.id) } }) {
            Text(stringResource(R.string.uq_sync_button))
        }
        state?.let {
            Result(
                stringResource(
                    when (it) {
                        UpdateState.SAME -> R.string.uq_sync_same
                        UpdateState.CHANGED -> R.string.uq_sync_changed
                        UpdateState.GONE -> R.string.uq_sync_gone
                        UpdateState.UNKNOWN -> R.string.uq_sync_unknown
                    },
                ),
            )
            if (it == UpdateState.CHANGED) {
                Button(enabled = !busy, onClick = { run({ e -> error = "$failed: ${e.message}" }) { main.redownload(item.id); onChanged() } }) {
                    Text(stringResource(R.string.uq_sync_get))
                }
            }
        }
        error?.let { Result(it) }
        return
    }

    if (item.state == DownloadState.RUNNING) {
        var reasons by remember(item.id) { mutableStateOf<List<SlowReason>>(emptyList()) }
        SectionTitle(stringResource(R.string.uq_slow_title))
        OutlinedButton(enabled = !busy, onClick = { run({ reasons = emptyList() }) { reasons = api.whySlow(item.id) } }) { Text(stringResource(R.string.uq_slow_button)) }
        reasons.forEach { Result(reasonText(it)) }
    }

    if (item.state == DownloadState.FAILED) {
        var copies by remember(item.id) { mutableStateOf<List<ArchivedCopy>?>(null) }
        var error by remember(item.id) { mutableStateOf<String?>(null) }
        val private = stringResource(R.string.uq_rescue_private)
        val local = stringResource(R.string.uq_rescue_local)
        fun explain(e: Throwable) {
            error = when ((e as? RescueRefusedException)?.code) {
                "PRIVATE_LINK" -> private
                "LOCAL_ADDRESS" -> local
                else -> "$failed: ${e.message ?: e.javaClass.simpleName}"
            }
        }
        SectionTitle(stringResource(R.string.uq_rescue_title))
        Note(stringResource(R.string.uq_rescue_note))
        OutlinedButton(enabled = !busy, onClick = { error = null; copies = null; run(::explain) { copies = api.archivedCopies(item.id) } }) {
            Text(stringResource(R.string.uq_rescue_button))
        }
        copies?.let { list ->
            Result(stringResource(if (list.isEmpty()) R.string.uq_rescue_none else R.string.uq_rescue_found))
            list.take(5).forEach { c ->
                OutlinedButton(enabled = !busy, onClick = { error = null; run(::explain) { main.refreshLink(item.id, c.url); onChanged() } }) {
                    Text(stringResource(R.string.uq_rescue_use, c.date))
                }
            }
        }
        error?.let { Result(it) }
    }
}
