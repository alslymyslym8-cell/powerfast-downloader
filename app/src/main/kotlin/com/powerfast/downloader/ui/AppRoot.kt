package com.powerfast.downloader.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Public
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.powerfast.browser.BrowserDeps
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.capture.Incoming
import com.powerfast.downloader.ui.add.AddRoute
import com.powerfast.downloader.ui.streams.StreamPick
import com.powerfast.downloader.ui.streams.StreamPickerHost
import com.powerfast.downloader.ui.streams.StreamsSection
import com.powerfast.downloader.ui.torrent.TorrentDetailsRoute
import com.powerfast.downloader.ui.torrent.TorrentSettingsRoute
import com.powerfast.downloader.ui.torrent.TorrentsScreen
import com.powerfast.torrent.TorrentSettings
import com.powerfast.torrent.TorrentSource
import com.powerfast.torrent.ui.TorrentAddDialog
import com.powerfast.downloader.capture.CaptureRequest
import com.powerfast.downloader.ui.add.AddSheet
import com.powerfast.downloader.ui.add.AddViewModel
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.NotificationRationaleDialog
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.details.DetailsScreen
import com.powerfast.downloader.ui.list.DownloadsScreen
import com.powerfast.downloader.ui.list.DownloadsViewModel
import com.powerfast.downloader.ui.settings.AboutScreen
import com.powerfast.downloader.ui.settings.SettingsScreen
import com.powerfast.downloader.ui.settings.SettingsViewModel
import com.powerfast.downloader.ui.theme.PowerFastTheme
import com.powerfast.downloader.ui.theme.isDarkTheme
import com.powerfast.model.DownloadItem
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Simple state-based navigation: a saveable back stack of routes. */
sealed interface Route {
    data object Home : Route
    data class Details(val id: Long) : Route
    data object About : Route
    data class TorrentDetails(val id: String) : Route
    data object TorrentSettings : Route

    companion object {
        fun encode(r: Route): String = when (r) {
            Home -> "home"
            About -> "about"
            is Details -> "details:${r.id}"
            is TorrentDetails -> "tdetails:${r.id}"
            TorrentSettings -> "tsettings"
        }

        fun decode(s: String): Route = when {
            s == "about" -> About
            s == "tsettings" -> TorrentSettings
            s.startsWith("details:") -> s.removePrefix("details:").toLongOrNull()?.let { Details(it) } ?: Home
            s.startsWith("tdetails:") -> TorrentDetails(s.removePrefix("tdetails:"))
            else -> Home
        }
    }
}

private const val UI_PREFS = "ui_prefs"
private const val KEY_NOTIF_ASKED = "notifications_asked"
private const val KEY_STORAGE_ASKED = "storage_asked"

private const val TAB_DOWNLOADS = 0
private const val TAB_TORRENTS = 1
private const val TAB_MORE = 2

@Composable
fun AppRoot(
    captured: StateFlow<CaptureRequest?>,
    onCaptureConsumed: () -> Unit,
    incoming: StateFlow<Incoming?>,
    onIncomingConsumed: () -> Unit,
) {
    val downloadsVm: DownloadsViewModel = viewModel()
    val addVm: AddViewModel = viewModel()
    val settingsVm: SettingsViewModel = viewModel()
    val settings by downloadsVm.settings.collectAsStateWithLifecycle()

    PowerFastTheme(theme = settings.theme, dynamicColor = settings.dynamicColor) {
        val context = LocalContext.current
        val dark = isDarkTheme(settings.theme)
        DisposableEffect(dark) {
            (context as? ComponentActivity)?.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                navigationBarStyle = SystemBarStyle.auto(Color.argb(0xE6, 0xFF, 0xFF, 0xFF), Color.argb(0x80, 0x1B, 0x1B, 0x1B)) { dark },
            )
            onDispose {}
        }

        val stack: SnapshotStateList<Route> = rememberSaveable(
            saver = listSaver<SnapshotStateList<Route>, String>(save = { list -> list.map { Route.encode(it) } }, restore = { saved -> mutableStateListOf(*saved.map { Route.decode(it) }.toTypedArray()) }),
        ) { mutableStateListOf<Route>(Route.Home) }
        var homeTab by rememberSaveable { mutableIntStateOf(0) }
        var addOpen by rememberSaveable { mutableStateOf(false) }
        // R1b sheets: not saveable (a TorrentSource or the stream headers must not go into the saved state).
        var torrentAdd by remember { mutableStateOf<TorrentSource?>(null) }
        var streamPick by remember { mutableStateOf<StreamPick?>(null) }
        val torrentSettings by AppGraph.torrents.settings.collectAsStateWithLifecycle(initialValue = TorrentSettings())
        val snackbar = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val items by downloadsVm.items.collectAsStateWithLifecycle()

        fun push(r: Route) { stack.add(r) }
        fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }

        fun openAdd(prefill: String?, shared: Boolean) {
            val url = prefill ?: if (!shared && settings.clipboardOnOpen) Platform.clipboardUrl(context) else null
            addVm.open(url, shared, settings)
            addOpen = true
        }

        var completedChoice by remember { mutableStateOf<DownloadItem?>(null) }
        val openItem: (DownloadItem) -> Unit = { item -> completedChoice = item }
        completedChoice?.let { item ->
            var resolved by remember(item.id) { mutableStateOf(false) }
            var target by remember(item.id) { mutableStateOf<String?>(null) }
            LaunchedEffect(item.id) {
                val candidate = downloadsVm.openTarget(item.id)
                target = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    candidate?.takeIf { value ->
                        runCatching {
                            context.contentResolver.openFileDescriptor(android.net.Uri.parse(value), "r")?.use { true } ?: false
                        }.getOrDefault(false)
                    }
                }
                resolved = true
            }
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { completedChoice = null },
                title = { Text(item.fileName) },
                text = { Text(stringResource(if (resolved && target == null) R.string.finished_unavailable else R.string.finished_choose)) },
                confirmButton = {
                    androidx.compose.material3.TextButton(enabled = target != null, onClick = {
                        completedChoice = null
                        Platform.openFile(context, target, item.mimeType)
                    }) { Text(stringResource(R.string.action_open)) }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = {
                        completedChoice = null
                        openAdd(item.url, shared = false)
                    }) { Text(stringResource(R.string.finished_again)) }
                },
            )
        }

        // Links from the share sheet, "open with" and the launcher shortcut (B1).
        val capture by captured.collectAsStateWithLifecycle()
        LaunchedEffect(capture) {
            val c = capture ?: return@LaunchedEffect
            while (stack.size > 1) stack.removeAt(stack.lastIndex)
            homeTab = 0
            torrentAdd = null
            streamPick = null
            val links = c.sharedLinks
            addVm.reviewSharedLinks(if (links.size > 1) links else emptyList())
            if (links.size > 1) addOpen = false else openAdd(c.url, c.fromShare)
            onCaptureConsumed()
        }

        // magnet: / .torrent from outside, and HLS/DASH links handed over by the browser.
        val inc by incoming.collectAsStateWithLifecycle()
        LaunchedEffect(inc) {
            when (val i = inc ?: return@LaunchedEffect) {
                is Incoming.Torrent -> { addOpen = false; torrentAdd = i.source }
                is Incoming.Stream -> { addOpen = false; streamPick = i.pick }
            }
            onIncomingConsumed()
        }

        // B-0029: Android only permits clipboard access while our activity has window focus.
        val foreground = LocalWindowInfo.current.isWindowFocused
        var lastClipboardTime by rememberSaveable { mutableStateOf<Long?>(null) }
        val canOfferClipboard = foreground && settings.clipboardOnOpen && capture == null && inc == null &&
            !addOpen && torrentAdd == null && streamPick == null && addVm.pendingSharedLinks.isEmpty() &&
            stack.last() == Route.Home && homeTab == TAB_DOWNLOADS
        LaunchedEffect(canOfferClipboard) {
            if (!canOfferClipboard) return@LaunchedEffect
            val timestamp = Platform.clipboardTimestamp(context) ?: return@LaunchedEffect
            if (timestamp == lastClipboardTime) return@LaunchedEffect
            val link = Platform.clipboardUrl(context) ?: return@LaunchedEffect
            lastClipboardTime = timestamp
            val result = snackbar.showSnackbar(
                message = context.getString(R.string.capture_clipboard_offer),
                actionLabel = context.getString(R.string.action_add_download),
                withDismissAction = true,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed && Platform.clipboardTimestamp(context) == timestamp) {
                openAdd(link, shared = false)
            }
        }

        // The add sheet hands a magnet link or a manifest to the torrent / streams sheet.
        val addRoute = addVm.route
        LaunchedEffect(addRoute) {
            when (val r = addRoute ?: return@LaunchedEffect) {
                is AddRoute.Magnet -> torrentAdd = TorrentSource.Magnet(r.uri)
                is AddRoute.Stream -> streamPick = StreamPick(r.url, r.headers, r.fileName)
            }
            addOpen = false
            addVm.consumeRoute()
        }

        // CompletionSnackbar.dc.html: "Completed · name — Open".
        LaunchedEffect(Unit) {
            downloadsVm.completions.collect { item ->
                launch {
                    val result = snackbar.showSnackbar(
                        message = context.getString(R.string.snackbar_completed, Fmt.isolate(item.fileName)),
                        actionLabel = context.getString(R.string.action_open),
                        withDismissAction = true,
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) openItem(item)
                }
            }
        }

        NotificationPermissionGate(context)
        LegacyStoragePermissionGate(context)

        BackHandler(enabled = stack.size > 1) { pop() }
        BackHandler(enabled = stack.size == 1 && homeTab != TAB_DOWNLOADS) { homeTab = TAB_DOWNLOADS }

        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            when (val route = stack.last()) {
                Route.Home -> Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (homeTab) {
                            TAB_DOWNLOADS -> DownloadsScreen(
                                vm = downloadsVm,
                                snackbarHostState = snackbar,
                                onDetails = { push(Route.Details(it)) },
                                onAdd = { openAdd(null, shared = false) },
                                onOpen = openItem,
                                header = { StreamsSection() },
                            )
                            TAB_TORRENTS -> TorrentsScreen(
                                onDetails = { push(Route.TorrentDetails(it)) },
                                onAdd = { torrentAdd = it },
                            )
                            else -> SettingsScreen(
                                settingsVm,
                                onLicences = { push(Route.About) },
                                onTorrentSettings = { push(Route.TorrentSettings) },
                            )
                        }
                    }
                    NavigationBar {
                        NavigationBarItem(
                            selected = homeTab == TAB_DOWNLOADS,
                            onClick = { homeTab = TAB_DOWNLOADS },
                            icon = { Icon(Icons.Filled.Download, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_downloads)) },
                        )
                        NavigationBarItem(
                            selected = homeTab == TAB_TORRENTS,
                            onClick = { homeTab = TAB_TORRENTS },
                            icon = { Icon(Icons.Filled.Hub, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_torrents)) },
                        )
                        NavigationBarItem(
                            selected = false,
                            onClick = { runCatching { context.startActivity(BrowserDeps.openIntent(context)) } },
                            icon = { Icon(Icons.Filled.Public, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_browser)) },
                        )
                        NavigationBarItem(
                            selected = homeTab == TAB_MORE,
                            onClick = { homeTab = TAB_MORE },
                            icon = { Icon(Icons.Filled.MoreHoriz, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_more)) },
                        )
                    }
                }
                is Route.Details -> DetailsScreen(
                    id = route.id,
                    vm = downloadsVm,
                    snackbarHostState = snackbar,
                    onBack = { pop() },
                    onOpen = openItem,
                    onOpenSettings = {
                        while (stack.size > 1) stack.removeAt(stack.lastIndex)
                        homeTab = TAB_MORE
                    },
                )
                Route.About -> AboutScreen(onBack = { pop() })
                is Route.TorrentDetails -> TorrentDetailsRoute(route.id, onBack = { pop() })
                Route.TorrentSettings -> TorrentSettingsRoute(onBack = { pop() })
            }
        }

        if (!addOpen && torrentAdd == null && streamPick == null && addVm.pendingSharedLinks.isNotEmpty()) {
            AlertDialog(
                onDismissRequest = { addVm.reviewSharedLinks(emptyList()) },
                title = { Text(stringResource(R.string.action_add_download)) },
                text = {
                    LazyColumn {
                        items(addVm.pendingSharedLinks, key = { it }) { link ->
                            TextButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    addVm.selectSharedLink(link)
                                    openAdd(link, shared = true)
                                },
                            ) { Text(Fmt.isolate(link)) }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { addVm.reviewSharedLinks(emptyList()) }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                },
            )
        }

        if (addOpen) {
            AddSheet(
                vm = addVm,
                existing = items ?: emptyList(),
                settings = settings,
                onDismiss = { addOpen = false },
                onAdded = { name -> scope.launch { snackbar.showSnackbar(context.getString(R.string.add_added, Fmt.isolate(name))) } },
                onOpenExisting = openItem,
            )
        }

        torrentAdd?.let { source ->
            TorrentAddDialog(
                api = AppGraph.torrents,
                source = source,
                onDismiss = { torrentAdd = null },
                onAdded = {
                    torrentAdd = null
                    while (stack.size > 1) stack.removeAt(stack.lastIndex)
                    homeTab = TAB_TORRENTS
                    scope.launch { snackbar.showSnackbar(context.getString(R.string.torrent_added)) }
                },
                sequentialDefault = torrentSettings.sequentialByDefault,
            )
        }

        streamPick?.let { pick ->
            StreamPickerHost(
                pick = pick,
                onDismiss = { streamPick = null },
                onStarted = { name ->
                    while (stack.size > 1) stack.removeAt(stack.lastIndex)
                    homeTab = TAB_DOWNLOADS
                    scope.launch { snackbar.showSnackbar(context.getString(R.string.stream_added, Fmt.isolate(name))) }
                },
            )
        }
    }
}

/** Android 8–9 (API 26–28): publishing to Download/PowerFast needs WRITE_EXTERNAL_STORAGE (maxSdkVersion 28). Asked once. */
@Composable
private fun LegacyStoragePermissionGate(context: Context) {
    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) return
    val prefs = remember { context.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        if (!granted && !prefs.getBoolean(KEY_STORAGE_ASKED, false)) {
            prefs.edit().putBoolean(KEY_STORAGE_ASKED, true).apply()
            runCatching { launcher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE) }
        }
    }
}

/** Permissions.dc.html: explain once, then ask for POST_NOTIFICATIONS (Android 13+). */
@Composable
private fun NotificationPermissionGate(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val prefs = remember { context.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE) }
    var show by remember {
        mutableStateOf(
            !prefs.getBoolean(KEY_NOTIF_ASKED, false) &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED,
        )
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    if (show) {
        NotificationRationaleDialog(
            onContinue = {
                prefs.edit().putBoolean(KEY_NOTIF_ASKED, true).apply()
                show = false
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            onNotNow = {
                prefs.edit().putBoolean(KEY_NOTIF_ASKED, true).apply()
                show = false
            },
        )
    }
}
