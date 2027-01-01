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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.VerticalDivider
import androidx.compose.ui.platform.LocalConfiguration
import com.powerfast.downloader.ui.inc3.PaneLogic
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.powerfast.browser.ui.BrowserSession
import com.powerfast.browser.ui.BrowserTab
import com.powerfast.browser.ui.BrowserSettingsSection
import com.powerfast.browser.ui.BrowserSettingsPage
import com.powerfast.downloader.BrowserOpenRequest
import com.powerfast.downloader.r1ac.HOME_BROWSER
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.capture.Incoming
import com.powerfast.downloader.ui.add.AddRoute
import com.powerfast.downloader.ui.streams.StreamPick
import com.powerfast.downloader.ui.streams.StreamPickerHost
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
    data class BrowserSettings(val section: BrowserSettingsSection) : Route
    data object Home : Route
    data class Details(val id: Long) : Route
    data object About : Route
    data object PrivateFolder : Route
    data class TorrentDetails(val id: String) : Route
    data object TorrentSettings : Route

    companion object {
        fun encode(r: Route): String = when (r) {
            is BrowserSettings -> "browser:" + r.section.name
            Home -> "home"
            About -> "about"
            PrivateFolder -> "private"
            is Details -> "details:${r.id}"
            is TorrentDetails -> "tdetails:${r.id}"
            TorrentSettings -> "tsettings"
        }

        fun decode(s: String): Route = when {
            s.startsWith("browser:") -> BrowserSettings(BrowserSettingsSection.entries.firstOrNull {
                it.name == s.substringAfter(':')
            } ?: BrowserSettingsSection.GENERAL)
            s == "about" -> About
            s == "private" -> PrivateFolder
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
    browser: BrowserSession,
    browserRequest: StateFlow<BrowserOpenRequest?>,
    onBrowserConsumed: () -> Unit,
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
        // R1b sheets: not saveable (a TorrentSource or the stream headers must not go into the saved state). They live in
        // the activity-scoped AddViewModel so a rotation keeps them open (Audit UI-5: they used to close on rotation).
        val torrentSettings by AppGraph.torrents.settings.collectAsStateWithLifecycle(initialValue = TorrentSettings())
        val snackbar = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val items by downloadsVm.items.collectAsStateWithLifecycle()

        fun push(r: Route) { stack.add(r) }
        fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
        fun selectHome(tab: Int) {
            while (stack.size > 1) pop()
            homeTab = tab
        }
        val openPrivate = com.powerfast.downloader.vault.PrivateNav.open
        LaunchedEffect(openPrivate) {
            if (!openPrivate) return@LaunchedEffect
            com.powerfast.downloader.vault.PrivateNav.open = false
            if (stack.last() != Route.PrivateFolder) push(Route.PrivateFolder)
        }
        val tabState = rememberSaveableStateHolder()
        val browserVisible = stack.last() == Route.Home && homeTab == HOME_BROWSER
        DisposableEffect(browserVisible) {
            browser.setVisible(browserVisible)
            onDispose { if (browserVisible) browser.setVisible(false) }
        }
        androidx.compose.runtime.SideEffect {
            browser.onRecovered = { id ->
                selectHome(TAB_DOWNLOADS)
                push(Route.Details(id))
            }
            browser.onExit = { selectHome(TAB_DOWNLOADS) }
            browser.onSettings = { section ->
                val destination = Route.BrowserSettings(section)
                if (stack.last() != destination) push(destination)
            }
        }
        // Keep incoming links in their StateFlows until startup dialogs have finished.
        val firstLaunchOpen = com.powerfast.downloader.r1ac.R1acNav.firstLaunchPending
        NotificationPermissionGate(context, waiting = firstLaunchOpen)
        val waitingForStorage = LegacyStoragePermissionGate(context, waiting = firstLaunchOpen)
        val startupPending = firstLaunchOpen || waitingForStorage
        val browserOpen by browserRequest.collectAsStateWithLifecycle()
        LaunchedEffect(browserOpen, startupPending) {
            if (startupPending) return@LaunchedEffect
            val request = browserOpen ?: return@LaunchedEffect
            browser.recovery = null
            selectHome(HOME_BROWSER)
            request.url?.let(browser::open)
            onBrowserConsumed()
        }

        fun openAdd(prefill: String?, shared: Boolean) {
            val url = prefill ?: if (settings.clipboardOnOpen) Platform.clipboardUrl(context) else null
            addVm.open(url, shared, settings, com.powerfast.downloads.r1ac.R1acStore.siteProfiles(context))
            com.powerfast.downloader.r1ac.R1acIntents.applyTo(addVm, context) // R1a Team C: extras, folder, defaults
            addOpen = true
        }

        val openItem: (DownloadItem) -> Unit = { item ->
            scope.launch {
                val target = runCatching { downloadsVm.targetForUser(item.id, context) }.getOrNull()
                Platform.openFile(context, target, item.mimeType)
            }
        }

        // Links from the share sheet, "open with" and the launcher shortcut (B1).
        val capture by captured.collectAsStateWithLifecycle()
        LaunchedEffect(capture, startupPending) {
            if (startupPending) return@LaunchedEffect
            val c = capture ?: return@LaunchedEffect
            while (stack.size > 1) stack.removeAt(stack.lastIndex)
            homeTab = 0
            openAdd(c.url, c.fromShare)
            onCaptureConsumed()
        }

        // magnet: / .torrent from outside, and HLS/DASH links handed over by the browser.
        val inc by incoming.collectAsStateWithLifecycle()
        LaunchedEffect(inc, startupPending) {
            if (startupPending) return@LaunchedEffect
            when (val i = inc ?: return@LaunchedEffect) {
                is Incoming.Torrent -> { addOpen = false; addVm.torrentAdd = i.source }
                is Incoming.Stream -> { addOpen = false; addVm.streamPick = i.pick }
            }
            onIncomingConsumed()
        }

        // The add sheet hands a magnet link or a manifest to the torrent / streams sheet.
        val addRoute = addVm.route
        LaunchedEffect(addRoute, startupPending) {
            if (startupPending) return@LaunchedEffect
            when (val r = addRoute ?: return@LaunchedEffect) {
                is AddRoute.Magnet -> addVm.torrentAdd = TorrentSource.Magnet(r.uri)
                is AddRoute.Stream -> addVm.streamPick = StreamPick(r.url, r.headers, r.fileName, privateFolder = addVm.privateFolder)
                is AddRoute.TorrentLink -> { if (addVm.privateFolder) Platform.toast(context, context.getString(R.string.private_not_torrents)); scope.launch {
                    // r1b (A-0293): fetch the .torrent through the shared transport, then show the torrent dialog.
                    launch { snackbar.showSnackbar(context.getString(R.string.r1b_torrent_link_fetching), duration = SnackbarDuration.Short) }
                    try {
                        addVm.torrentAdd = com.powerfast.downloader.integration.TorrentUrl.fetch(context, r.url, r.headers)
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        snackbar.currentSnackbarData?.dismiss()
                        snackbar.showSnackbar(context.getString(R.string.r1b_torrent_link_failed))
                    }
                } }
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

        // R1a Team C: keep screen on, spoken progress, first-launch notice, exit, shared lists, command intents.
        com.powerfast.downloader.r1ac.R1acRootEffects(
            items = items ?: emptyList(),
            onOpenSettings = {
                while (stack.size > 1) stack.removeAt(stack.lastIndex)
                homeTab = TAB_MORE
            },
            onOpenAdd = { url ->
                while (stack.size > 1) stack.removeAt(stack.lastIndex)
                homeTab = TAB_DOWNLOADS
                openAdd(url, shared = true)
            },
        )
        BackHandler(enabled = stack.size > 1) { pop() }
        BackHandler(enabled = stack.size == 1 && homeTab != TAB_DOWNLOADS) { homeTab = TAB_DOWNLOADS }

        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            // Integration R1: one tablet layout. Team A's two panes (Tablet.dc.html, C-0239, PaneLogic ≥ 840 dp) hold
            // Team C's adaptive home (bottom bar on phones, permanent side menu C-0246, "Show in menu" ADM-0347).
            // R1acTwoPane is not used here so that the list is never shown twice.
            val widthDp = LocalConfiguration.current.screenWidthDp
            val twoPane = PaneLogic.twoPane(widthDp)
            val tabContent: @Composable () -> Unit = {
                tabState.SaveableStateProvider(homeTab) {
                    when (homeTab) {
                        HOME_BROWSER -> BrowserTab(remember(browser) { browser.controller() }, embedded = true)
                        TAB_DOWNLOADS -> DownloadsScreen(
                            vm = downloadsVm,
                            snackbarHostState = snackbar,
                            onDetails = { id ->
                                // Two panes: choosing another row replaces the open details instead of stacking them.
                                if (stack.last() is Route.Details) stack[stack.lastIndex] = Route.Details(id) else push(Route.Details(id))
                            },
                            onAdd = { openAdd(null, shared = false) },
                            onOpen = openItem,
                            onTorrentDetails = { push(Route.TorrentDetails(it)) },
                        )
                        TAB_TORRENTS -> TorrentsScreen(
                            onDetails = { push(Route.TorrentDetails(it)) },
                            onAdd = { addVm.torrentAdd = it },
                            onSettings = { push(Route.TorrentSettings) },
                        )
                        else -> com.powerfast.downloader.r1ac.R1acMoreHost(
                            settingsVm,
                            dark = dark,
                            onLicences = { push(Route.About) },
                            onTorrentSettings = { push(Route.TorrentSettings) },
                            onBrowserSettings = { push(Route.BrowserSettings(BrowserSettingsSection.GENERAL)) },
                        )
                    }
                }
            }
            val adaptiveHome: @Composable (@Composable () -> Unit) -> Unit = { body ->
                com.powerfast.downloader.r1ac.R1acAdaptiveHome(
                    selected = homeTab,
                    dark = dark,
                    onSelect = ::selectHome,
                    content = body,
                )
            }
            when (val route = stack.last()) {
                is Route.BrowserSettings -> BrowserSettingsPage(remember(browser) { browser.controller() }, route.section, onBack = ::pop)
                Route.Home -> if (browserVisible && browser.activeController?.fullscreen != null) tabContent()
                    else adaptiveHome { tabContent() }
                is Route.Details -> {
                    val detailsPane: @Composable () -> Unit = {
                        DetailsScreen(
                            id = route.id,
                            vm = downloadsVm,
                            snackbarHostState = snackbar,
                            onBack = { pop() },
                            onOpen = openItem,
                            onRecover = { task ->
                                val source = task.headers.entries.firstOrNull {
                                    it.key.equals("Referer", ignoreCase = true)
                                }?.value?.takeIf { com.powerfast.browser.logic.Urls.isHttp(it) }
                                selectHome(HOME_BROWSER)
                                browser.recovery = task
                                if (source != null) browser.open(source)
                            },
                            onOpenSettings = {
                                while (stack.size > 1) stack.removeAt(stack.lastIndex)
                                homeTab = TAB_MORE
                            },
                        )
                    }
                    if (twoPane) {
                        adaptiveHome {
                            Row(Modifier.fillMaxSize()) {
                                val listWeight = PaneLogic.listWeight(widthDp)
                                Box(Modifier.weight(listWeight).fillMaxHeight()) { tabContent() }
                                VerticalDivider()
                                Box(Modifier.weight(1f - listWeight).fillMaxHeight()) { detailsPane() }
                            }
                        }
                    } else {
                        detailsPane()
                    }
                }
                Route.PrivateFolder -> com.powerfast.downloader.vault.PrivateFolderScreen(onBack = { pop() })
                Route.About -> AboutScreen(onBack = { pop() })
                is Route.TorrentDetails -> TorrentDetailsRoute(route.id, onBack = { pop() })
                Route.TorrentSettings -> TorrentSettingsRoute(onBack = { pop() })
            }
            // Audit UI-4: only the downloads list and the details screen show [snackbar]. Elsewhere (Torrents, More,
            // About, torrent screens) "Torrent added" and the completion snackbars were never shown, and because
            // showSnackbar waits for a host they queued up and blocked every later one. This host covers those screens.
            val top = stack.last()
            val hosted = top is Route.Details || (top == Route.Home && homeTab == TAB_DOWNLOADS)
            if (!hosted) {
                Box(Modifier.fillMaxSize()) {
                    SnackbarHost(
                        snackbar,
                        Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = if (top == Route.Home) 80.dp else 0.dp),
                    )
                }
            }
        }

        if (addOpen && !startupPending) {
            AddSheet(
                vm = addVm,
                existing = items ?: emptyList(),
                settings = settings,
                onDismiss = { addOpen = false },
                onAdded = { name -> scope.launch { snackbar.showSnackbar(if (addVm.privateFolder) context.getString(R.string.private_added) else context.getString(R.string.add_added, Fmt.isolate(name))) } },
                onOpenExisting = openItem,
            )
        }

        addVm.torrentAdd?.let { source ->
            TorrentAddDialog(
                api = AppGraph.torrents,
                source = source,
                onDismiss = { addVm.torrentAdd = null },
                onAdded = {
                    addVm.torrentAdd = null
                    while (stack.size > 1) stack.removeAt(stack.lastIndex)
                    homeTab = TAB_TORRENTS
                    scope.launch { snackbar.showSnackbar(context.getString(R.string.torrent_added)) }
                },
                sequentialDefault = torrentSettings.sequentialByDefault,
            )
        }

        com.powerfast.downloader.ui.settings.UpdateSheetHost()

        addVm.streamPick?.let { pick ->
            StreamPickerHost(
                pick = pick,
                onDismiss = { addVm.streamPick = null },
                onStarted = { name, private ->
                    while (stack.size > 1) stack.removeAt(stack.lastIndex)
                    homeTab = TAB_DOWNLOADS
                    scope.launch { snackbar.showSnackbar(if (private) context.getString(R.string.private_added) else context.getString(R.string.stream_added, Fmt.isolate(name))) }
                },
            )
        }
    }
}

/** Android 8 mounts shared storage for writing only when both are granted; they are one question to the person. */
internal val LEGACY_STORAGE = arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE)
internal fun legacyStorageGranted(c: Context) = LEGACY_STORAGE.all { ContextCompat.checkSelfPermission(c, it) == PackageManager.PERMISSION_GRANTED }

/** Android 8–9 (API 26–28): publishing to Download/PowerFast needs WRITE_EXTERNAL_STORAGE (maxSdkVersion 28). Asked once. */
@Composable
private fun LegacyStoragePermissionGate(context: Context, waiting: Boolean): Boolean {
    if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P || waiting) return false
    val prefs = remember { context.getSharedPreferences(UI_PREFS, Context.MODE_PRIVATE) }
    var pending by rememberSaveable {
        // Write without read: an older version asked for one only. Android adds the other without a question.
        val half = ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        mutableStateOf(!legacyStorageGranted(context) && (half || !prefs.getBoolean(KEY_STORAGE_ASKED, false)))
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        pending = false
    }
    LaunchedEffect(Unit) {
        if (pending) {
            try {
                launcher.launch(LEGACY_STORAGE)
                prefs.edit().putBoolean(KEY_STORAGE_ASKED, true).apply()
            } catch (_: IllegalStateException) {
                pending = false
            }
        }
    }
    return pending
}

/** Permissions.dc.html: explain once, then ask for POST_NOTIFICATIONS (Android 13+). */
@Composable
private fun NotificationPermissionGate(context: Context, waiting: Boolean = false) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    if (waiting) return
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
