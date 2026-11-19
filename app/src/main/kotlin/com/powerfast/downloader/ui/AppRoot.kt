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
import androidx.compose.material.icons.filled.MoreHoriz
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.powerfast.downloader.R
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

    companion object {
        fun encode(r: Route): String = when (r) {
            Home -> "home"
            About -> "about"
            is Details -> "details:${r.id}"
        }

        fun decode(s: String): Route = when {
            s == "about" -> About
            s.startsWith("details:") -> s.removePrefix("details:").toLongOrNull()?.let { Details(it) } ?: Home
            else -> Home
        }
    }
}

private const val UI_PREFS = "ui_prefs"
private const val KEY_NOTIF_ASKED = "notifications_asked"

@Composable
fun AppRoot(captured: StateFlow<CaptureRequest?>, onCaptureConsumed: () -> Unit) {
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
        val snackbar = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val items by downloadsVm.items.collectAsStateWithLifecycle()

        fun push(r: Route) { stack.add(r) }
        fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }

        fun openAdd(prefill: String?, shared: Boolean) {
            val url = prefill ?: if (settings.clipboardOnOpen) Platform.clipboardUrl(context) else null
            addVm.open(url, shared, settings)
            addOpen = true
        }

        val openItem: (DownloadItem) -> Unit = { item ->
            scope.launch {
                val target = runCatching { downloadsVm.openTarget(item.id) }.getOrNull()
                Platform.openFile(context, target, item.mimeType)
            }
        }

        // Links from the share sheet, "open with" and the launcher shortcut (B1).
        val capture by captured.collectAsStateWithLifecycle()
        LaunchedEffect(capture) {
            val c = capture ?: return@LaunchedEffect
            while (stack.size > 1) stack.removeAt(stack.lastIndex)
            homeTab = 0
            openAdd(c.url, c.fromShare)
            onCaptureConsumed()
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

        BackHandler(enabled = stack.size > 1) { pop() }
        BackHandler(enabled = stack.size == 1 && homeTab != 0) { homeTab = 0 }

        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            when (val route = stack.last()) {
                Route.Home -> Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        if (homeTab == 0) {
                            DownloadsScreen(
                                vm = downloadsVm,
                                snackbarHostState = snackbar,
                                onDetails = { push(Route.Details(it)) },
                                onAdd = { openAdd(null, shared = false) },
                                onOpen = openItem,
                            )
                        } else {
                            SettingsScreen(settingsVm, onLicences = { push(Route.About) })
                        }
                    }
                    NavigationBar {
                        NavigationBarItem(
                            selected = homeTab == 0,
                            onClick = { homeTab = 0 },
                            icon = { Icon(Icons.Filled.Download, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_downloads)) },
                        )
                        NavigationBarItem(
                            selected = homeTab == 1,
                            onClick = { homeTab = 1 },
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
                        homeTab = 1
                    },
                )
                Route.About -> AboutScreen(onBack = { pop() })
            }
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
