package com.powerfast.downloader.r1ac

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.powerfast.browser.BrowserDeps
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.AddViewModel
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloads.r1ac.FolderRef
import com.powerfast.downloads.r1ac.IntentLinks
import com.powerfast.downloads.r1ac.ProgressSteps
import com.powerfast.downloads.r1ac.R1acActions
import com.powerfast.downloads.r1ac.R1acControl
import com.powerfast.downloads.r1ac.R1acStore
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import kotlinx.coroutines.launch

/**
 * Intents that Team C handles before the capture code: notification commands, the tile's long-press, the
 * documented add API with extras (FR-293) and several shared links (C-0447).
 *
 * Add API (also in docs/INTENT_API.md): action `com.powerfast.downloader.action.ADD` with
 *  - `url` or android.intent.extra.TEXT: one link; `links`: a string array of links;
 *  - `name` or `com.android.extra.filename`: the file name;
 *  - `headers`: a Bundle of header name → value (Referer, User-Agent, Cookie, Authorization, Accept, Accept-Language, Origin);
 *  - `referer`, `user_agent`, `cookie`: the same as single extras;
 *  - `folder`: a sub-folder of public Download for this file.
 * Lists in the ADM format are read from `com.dv.get.ACTION_LIST_ADD` ("url<info>name<line>url…"), with
 * `com.dv.get.ACTION_LIST_PATH` as the folder. Nothing starts before the user confirms.
 */
object R1acIntents {
    const val EXTRA_URL = "url"
    const val EXTRA_LINKS = "links"
    const val EXTRA_NAME = "name"
    const val EXTRA_HEADERS = "headers"
    const val EXTRA_FOLDER = "folder"
    private const val ADM_LIST = "com.dv.get.ACTION_LIST_ADD"
    private const val ADM_PATH = "com.dv.get.ACTION_LIST_PATH"
    private const val QS_PREFERENCES = "android.service.quicksettings.action.QS_TILE_PREFERENCES"

    /** True when the intent was handled here. */
    fun handle(activity: Activity, intent: Intent?): Boolean {
        intent ?: return false
        when (intent.action) {
            R1acActions.OPEN_SETTINGS, R1acActions.OPEN_SCHEDULER, QS_PREFERENCES -> {
                R1acNav.openSettings = true
                return true
            }
            R1acActions.OPEN_BROWSER -> {
                runCatching { activity.startActivity(BrowserDeps.openIntent(activity)) }
                return true
            }
            R1acActions.EXIT -> {
                R1acNav.exitRequested = true
                return true
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val texts = ArrayList<CharSequence?>()
                intent.getCharSequenceArrayListExtra(Intent.EXTRA_TEXT)?.let { texts.addAll(it) }
                intent.getStringArrayListExtra(Intent.EXTRA_TEXT)?.let { texts.addAll(it) }
                intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.let { texts.add(it) }
                val links = IntentLinks.fromTexts(texts)
                if (links.size == 1) R1acNav.pendingAdd = PendingAdd(links[0], null, emptyMap(), null)
                else R1acNav.batch = links
                return true
            }
            R1acActions.OPEN_ADD -> {
                val extras = intent.extras ?: return false
                val list = IntentLinks.parseList(extras.getString(ADM_LIST)).toMutableList()
                extras.getStringArray(EXTRA_LINKS)?.forEach { u -> if (IntentLinks.isHttp(u.trim())) list += com.powerfast.downloads.r1ac.ExternalLink(u.trim(), null) }
                val single = (extras.getString(EXTRA_URL) ?: extras.getCharSequence(Intent.EXTRA_TEXT)?.toString())?.trim()
                val folder = folderOf(extras.getString(EXTRA_FOLDER) ?: extras.getString(ADM_PATH))
                if (single != null && IntentLinks.isHttp(single)) {
                    val name = (extras.getString(EXTRA_NAME) ?: extras.getString("com.android.extra.filename"))?.substringAfterLast('/')?.substringAfterLast('\\')
                    R1acNav.pendingAdd = PendingAdd(single, name, headersOf(extras), folder)
                    return true
                }
                if (list.size == 1) {
                    R1acNav.pendingAdd = PendingAdd(list[0].url, list[0].name, headersOf(extras), folder)
                    return true
                }
                if (list.size > 1) {
                    R1acNav.batch = list.map { it.url }.distinct()
                    return true
                }
                return false
            }
        }
        return false
    }

    private fun headersOf(extras: Bundle): Map<String, String> {
        val raw = LinkedHashMap<String, String?>()
        extras.getBundle(EXTRA_HEADERS)?.let { b -> for (k in b.keySet()) raw[k] = b.getString(k) }
        extras.getString("referer")?.let { raw["Referer"] = it }
        extras.getString("user_agent")?.let { raw["User-Agent"] = it }
        extras.getString("cookie")?.let { raw["Cookie"] = it }
        return IntentLinks.cleanHeaders(raw)
    }

    /** Only a relative folder under public Download is accepted from another app (containment, FR-246). */
    private fun folderOf(path: String?): FolderRef? {
        if (path.isNullOrBlank()) return null
        val rel = path.substringAfter("/Download/", path).trim('/')
        if (rel.startsWith("/") || rel.contains(":")) return null
        val clean = com.powerfast.downloads.r1ac.Folders.cleanPath(rel)
        return if (clean.isEmpty()) null else FolderRef.mediaStore(clean)
    }

    /** AppRoot calls this right after it opened the add sheet: extras from another app, defaults of Team C. */
    fun applyTo(vm: AddViewModel, context: android.content.Context) {
        R1acAddState.reset()
        if (!R1acStore.prefs(context).getBoolean(K.AUTO_START, true)) vm.startPaused = true // C-0363
        if (vm.fromShare && vm.url.isNotBlank()) R1acControl.notifyIntercepted(context, vm.url) // C-0198
        val pending = R1acNav.pendingAdd ?: return
        R1acNav.pendingAdd = null
        if (!pending.name.isNullOrBlank()) vm.onNameChange(pending.name)
        pending.headers.forEach { (k, v) ->
            when (k.lowercase()) {
                "referer" -> vm.referer = v
                "cookie" -> vm.cookie = v
                "user-agent" -> vm.userAgent = v
            }
        }
        if (pending.headers.isNotEmpty()) vm.advancedOpen = true
        R1acAddState.folder = pending.folder
        vm.reprobeIfNeeded()
    }
}

private fun AddViewModel.reprobeIfNeeded() {
    // Headers from the caller arrive after the first probe was scheduled: probe again with them.
    if (referer.isNotBlank() || cookie.isNotBlank() || userAgent.isNotBlank()) onUrlChange(url)
}

/**
 * Effects of Team C at the root of the UI: keep the screen on (C-0333), spoken progress every 10 % (C-0467),
 * first-launch notice, crash note prompt (C-0435), exit confirmation (C-0327), several shared links (C-0447),
 * and the requests of [R1acNav].
 */
@Composable
fun R1acRootEffects(items: List<DownloadItem>, onOpenSettings: () -> Unit, onOpenAdd: (String) -> Unit) {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = r1acPrefs()
    val scope = rememberCoroutineScope()

    // C-0333: only while the app is in front (the flag lives on this window) and downloads are active.
    val active = items.any { it.state == DownloadState.RUNNING || it.state == DownloadState.PROBING || it.state == DownloadState.VERIFYING || it.state == DownloadState.RETRYING }
    val keepOn = prefs.getBoolean(K.KEEP_SCREEN_ON, false) && active
    DisposableEffect(keepOn) {
        view.keepScreenOn = keepOn
        onDispose { view.keepScreenOn = false }
    }

    // C-0467: a polite live region; its text changes each time a download passes another 10 %.
    val steps = remember { ProgressSteps() }
    var announcement by remember { mutableStateOf("") }
    LaunchedEffect(items) {
        steps.retain(items.map { it.id }.toSet())
        for (item in items) {
            if (item.state != DownloadState.RUNNING) continue
            val step = steps.step(item.id, Fmt.percent(item)) ?: continue
            announcement = context.getString(R.string.r1ac_progress_announce, Fmt.isolate(item.fileName), Fmt.num(step))
        }
    }
    if (announcement.isNotEmpty()) {
        Box(Modifier.size(1.dp).semantics { liveRegion = LiveRegionMode.Polite; contentDescription = announcement })
    }

    // C-0302: files deleted outside the app are looked for when the app opens (marked or removed per the setting).
    LaunchedEffect(Unit) { runCatching { R1acMissing.refresh(context.applicationContext) } }

    if (R1acNav.openSettings) {
        LaunchedEffect(Unit) { R1acNav.openSettings = false; onOpenSettings() }
    }
    R1acNav.pendingAdd?.let { pending ->
        LaunchedEffect(pending.nonce) { onOpenAdd(pending.url) }
    }

    // First launch: what the app does with data, before anything else (FR-270).
    // Integration R1: shared state (R1acNav.firstLaunchPending) so AppRoot's permission dialogs wait for this one.
    if (R1acNav.firstLaunchPending && prefs.getBoolean(K.FIRST_LAUNCH_SEEN, false)) {
        LaunchedEffect(Unit) { R1acNav.firstLaunchPending = false }
    }
    if (R1acNav.firstLaunchPending) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(R.string.r1ac_first_title), modifier = Modifier.semantics { heading() }) },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) { Text(stringResource(R.string.r1ac_first_body)) } },
            confirmButton = {
                TextButton(onClick = { prefs.edit().putBoolean(K.FIRST_LAUNCH_SEEN, true).apply(); R1acNav.firstLaunchPending = false }) { Text(stringResource(R.string.action_continue)) }
            },
        )
        return
    }

    // C-0435: opt-in crash note.
    var crash by remember { mutableStateOf(CrashNotes.pending(context)) }
    crash?.let { note ->
        AlertDialog(
            onDismissRequest = { CrashNotes.clear(context); crash = null },
            title = { Text(stringResource(R.string.r1ac_crash_title), modifier = Modifier.semantics { heading() }) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.r1ac_crash_body))
                    Text(note.lineSequence().take(4).joinToString("\n"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(onClick = { Platform.shareText(context, note); CrashNotes.clear(context); crash = null }) { Text(stringResource(R.string.r1ac_crash_share)) }
            },
            dismissButton = { TextButton(onClick = { CrashNotes.clear(context); crash = null }) { Text(stringResource(R.string.action_not_now)) } },
        )
    }

    // C-0327: 'Exit' from the menu or the notification.
    if (R1acNav.exitRequested) {
        val stops = prefs.getBoolean(K.EXIT_STOPS, true)
        ConfirmDialog(
            id = "exit",
            title = stringResource(R.string.r1ac_exit_title),
            text = stringResource(if (stops) R.string.r1ac_exit_body_stop else R.string.r1ac_exit_body_keep),
            confirmLabel = stringResource(R.string.r1ac_exit),
            onConfirm = {
                if (stops) {
                    scope.launch { runCatching { R1acControl.exit(context.applicationContext) } }
                } else {
                    (context as? Activity)?.finishAndRemoveTask()
                }
            },
            onDismiss = { R1acNav.exitRequested = false },
        )
    }

    // C-0447: several links shared at once; the user confirms before anything is added (NFR-SAF-04).
    R1acNav.batch?.let { links ->
        if (links.isEmpty()) {
            InfoDialog(stringResource(R.string.r1ac_batch_title), stringResource(R.string.r1ac_batch_none)) { R1acNav.batch = null }
        } else {
            AlertDialog(
                onDismissRequest = { R1acNav.batch = null },
                title = { Text(stringResource(R.string.r1ac_batch_title), modifier = Modifier.semantics { heading() }) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState())) {
                        Text(stringResource(R.string.r1ac_batch_body, Fmt.num(links.size)))
                        links.take(20).forEach { Text(Fmt.isolate(it), style = MaterialTheme.typography.bodySmall, maxLines = 1) }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        // Integration R1 (bug-streams open point): the first HLS/DASH link opens the quality picker;
                        // the rest are imported (a manifest task ends as "Choose quality" in Details, STREAM_DETAIL).
                        val firstStream = links.firstOrNull { com.powerfast.downloader.integration.StreamHandoff.isManifest(it, null) }
                        if (firstStream != null) {
                            runCatching { com.powerfast.downloader.integration.StreamHandoff.openPicker(context, com.powerfast.downloader.integration.StreamHandoff.Pending(firstStream, emptyMap(), null)) }
                        }
                        val text = links.filter { it != firstStream }.joinToString("\n")
                        R1acNav.batch = null
                        scope.launch {
                            runCatching { AppGraph.api.importLinks(text) }
                                .onSuccess { r -> Platform.toast(context, context.getString(R.string.more_import_done, r.added, r.duplicatesSkipped, r.rejectedLines)) }
                                .onFailure { e -> Platform.toast(context, context.getString(R.string.more_failed, e.message ?: "")) }
                        }
                    }) { Text(stringResource(R.string.r1ac_batch_add)) }
                },
                dismissButton = { TextButton(onClick = { R1acNav.batch = null }) { Text(stringResource(R.string.action_cancel)) } },
            )
        }
    }
}

/** Used by the tile and the widget on API levels that need an explicit activity start. */
internal fun launcherIntent(context: android.content.Context, action: String?): Intent? {
    val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
    val i = if (action == null) launch else Intent(action).setComponent(launch.component)
    return i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
