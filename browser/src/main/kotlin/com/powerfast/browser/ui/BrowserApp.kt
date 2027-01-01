package com.powerfast.browser.ui

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.powerfast.browser.logic.SearchEngine
import com.powerfast.browser.logic.AddressInput
import com.powerfast.browser.logic.AddressResult
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.powerfast.browser.R
import com.powerfast.browser.logic.Urls

@Composable
fun BrowserApp(c: BrowserController) {
    val dark = isSystemInDarkTheme()
    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        BrowserTab(c, embedded = false)
    }
}

@Composable
fun BrowserTab(c: BrowserController, embedded: Boolean = true) {
    Surface(Modifier.fillMaxSize()) {
        val snack = remember { SnackbarHostState() }
        LaunchedEffect(c.message) { c.message?.let { snack.showSnackbar(it); c.message = null } }
        BackHandler(enabled = true) { if (!c.handleBack()) c.finishActivity() }
        val insets = if (embedded) Modifier.statusBarsPadding().imePadding() else Modifier.safeDrawingPadding()
        Box(Modifier.fillMaxSize().then(insets)) {
            when (c.screen) {
                Screen.BROWSER -> BrowserScreen(c)
                Screen.BOOKMARKS -> BookmarksScreen(c)
                Screen.HISTORY -> HistoryScreen(c)
                Screen.ADBLOCK -> AdblockScreen(c)
                Screen.SITES -> SitesScreen(c)
                Screen.SETTINGS -> SettingsScreen(c)
                Screen.NETWORK -> NetworkScreen(c)
                Screen.ABOUT -> AboutScreen(c)
                Screen.VISITS -> VisitsScreen(c)
            }
            SnackbarHost(snack, Modifier.align(Alignment.BottomCenter).padding(bottom = 72.dp))
        }
        c.fullscreen?.let { fs ->
            AndroidView(factory = { ctx -> FrameLayout(ctx).apply { setBackgroundColor(android.graphics.Color.BLACK) } }, modifier = Modifier.fillMaxSize(),
                update = { host -> attachView(host, fs.view) })
        }
        Dialogs(c)
    }
}

internal fun attachView(host: FrameLayout, view: android.view.View) {
    if (host.childCount == 1 && host.getChildAt(0) === view) return
    host.removeAllViews()
    (view.parent as? ViewGroup)?.removeView(view)
    host.addView(view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
}

@Composable
private fun BrowserScreen(c: BrowserController) {
    val prefs by c.settings.flow.collectAsState()
    val t = c.tab
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (!prefs.bottomAddressBar) { AddressBar(c); ProgressLine(c) }
            val recovery = c.session.recovery
            if (recovery != null) {
                Row(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.recovery_target, recovery.fileName),
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2, overflow = TextOverflow.Ellipsis,
                    )
                    TextButton(onClick = { c.session.recovery = null }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            } else if (t?.error == null && c.adblockOutdated && prefs.adblockEnabled) {
                OutdatedBanner(c)
            }
            if (c.proxySettingsUnknown) Banner(stringResource(R.string.r1b_proxy_settings_unknown))
            else if (c.proxyFailed) Banner(stringResource(R.string.proxy_failed_closed))
            if (c.findOpen) FindBar(c)
            Box(Modifier.weight(1f).fillMaxWidth()) {
                val engineTab = t?.engineTab
                val unavailable = c.engineUnavailable
                when {
                    unavailable != null -> EngineUnavailable(c, unavailable)
                    t == null -> Unit
                    else -> {
                        if (engineTab != null) {
                            AndroidView(factory = { ctx -> FrameLayout(ctx) }, modifier = Modifier.fillMaxSize(), update = { host -> attachView(host, engineTab.view) })
                        }
                        if (t.isBlank && t.error == null) StartPage(c)
                        t.error?.let { ErrorPage(c, it) }
                        if (t.error == null) MediaButton(c, t, Modifier.align(Alignment.BottomEnd).padding(16.dp))
                    }
                }
            }
            if (prefs.bottomAddressBar) { ProgressLine(c); AddressBar(c) }
            Toolbar(c)
        }
        SidePanels(c)
    }
    if (c.mediaSheet) MediaSheet(c)
    c.longPress?.let { LongPressSheet(c, it) }
    c.pendingDownload?.let { DownloadSheet(c, it) }
}

@Composable
private fun ProgressLine(c: BrowserController) {
    val t = c.tab ?: return
    if (t.loading && t.progress < 100) LinearProgressIndicator(progress = { t.progress / 100f }, modifier = Modifier.fillMaxWidth().height(2.dp))
    else Spacer(Modifier.height(2.dp))
}

@Composable
private fun AddressBar(c: BrowserController) {
    val t = c.tab
    var editing by remember { mutableStateOf(false) }
    var text by remember(t?.id, t?.url, editing) { mutableStateOf(if (editing) t?.url?.takeIf { !t.isBlank }.orEmpty() else "") }
    val focus = LocalFocusManager.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (t?.incognito == true) Text(stringResource(R.string.incognito_short), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(end = 6.dp))
        if (!editing && t != null && !t.loading && t.error == null && t.secureUrl == t.url) {
            Icon(Icons.Filled.Lock, stringResource(R.string.cd_secure), Modifier.size(18.dp))
        }
        OutlinedTextField(
            value = if (editing) text else (t?.takeIf { !it.isBlank }?.url ?: ""),
            onValueChange = { text = it; editing = true },
            modifier = Modifier.weight(1f).onFocusChanged { f -> editing = f.isFocused },
            singleLine = true,
            placeholder = { Text(stringResource(R.string.address_hint)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go, autoCorrectEnabled = false),
            keyboardActions = KeyboardActions(onGo = { c.submitAddress(text); editing = false; focus.clearFocus() }),
            textStyle = MaterialTheme.typography.bodyMedium,
        )
        if (t?.loading == true) IconButton(onClick = { c.stop() }) { Icon(Icons.Filled.Close, stringResource(R.string.cd_stop)) }
        else IconButton(onClick = { c.reload() }) { Icon(Icons.Filled.Refresh, stringResource(R.string.cd_refresh)) }
    }
}

@Composable
private fun Toolbar(c: BrowserController) {
    val t = c.tab
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { c.back() }, enabled = t?.canBack == true) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
        IconButton(onClick = { c.forward() }, enabled = t?.canForward == true) { Icon(Icons.AutoMirrored.Filled.ArrowForward, stringResource(R.string.cd_forward)) }
        IconButton(onClick = { c.home() }) { Icon(Icons.Filled.Home, stringResource(R.string.cd_home)) }
        val count = c.tabs.size
        val tabsCd = stringResource(R.string.cd_tabs, count)
        Box(
            Modifier.size(40.dp).clickable { c.tabsPanel = true; c.optionsPanel = false }.semantics { contentDescription = tabsCd },
            contentAlignment = Alignment.Center,
        ) {
            Surface(shape = RoundedCornerShape(6.dp), tonalElevation = 2.dp, border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface)) {
                Text(if (count > 99) "99+" else count.toString(), Modifier.padding(horizontal = 7.dp, vertical = 2.dp), style = MaterialTheme.typography.labelMedium)
            }
        }
        IconButton(onClick = { c.optionsPanel = true; c.tabsPanel = false }) { Icon(Icons.Filled.MoreVert, stringResource(R.string.cd_menu)) }
    }
}

@Composable
private fun MediaButton(c: BrowserController, t: TabState, modifier: Modifier) {
    val prefs by c.settings.flow.collectAsState()
    @Suppress("UNUSED_VARIABLE") val v = t.snifferVersion
    if (!prefs.captureMedia) return
    val n = t.sniffer.badgeCount()
    val documents = t.sniffer.documentCount()
    val label = when {
        documents > 0 && n > 0 -> stringResource(R.string.captured_resources, n + documents)
        documents > 0 -> stringResource(R.string.documents_found, documents)
        n > 0 -> stringResource(R.string.media_found, n)
        else -> stringResource(R.string.media_scan)
    }
    if (n == 0 && documents == 0 && t.isBlank) return
    ExtendedFloatingActionButton(
        onClick = { c.mediaSheet = true; c.probeSizes(t) },
        modifier = modifier.semantics { contentDescription = label },
        icon = { Icon(Icons.Filled.PlayArrow, null) },
        text = { Text(label) },
        containerColor = if (n > 0 || documents > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
    )
}

@Composable
private fun OutdatedBanner(c: BrowserController) {
    val days = c.adblockAgeDays
    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.tertiaryContainer).padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Warning, null, Modifier.size(18.dp))
        Text(
            if (days == null) stringResource(R.string.adblock_outdated_never) else stringResource(R.string.adblock_outdated_days, days),
            Modifier.weight(1f).padding(horizontal = 8.dp), style = MaterialTheme.typography.bodySmall,
        )
        TextButton(onClick = { c.updateAdblockNow() }, enabled = !c.adblockUpdating) {
            Text(stringResource(if (c.adblockUpdating) R.string.adblock_updating else R.string.adblock_update_now))
        }
    }
}

@Composable
internal fun Banner(text: String) {
    Text(text, Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.errorContainer).padding(12.dp), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun FindBar(c: BrowserController) {
    var q by remember { mutableStateOf("") }
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(q, { q = it; c.find(it) }, Modifier.weight(1f), singleLine = true, placeholder = { Text(stringResource(R.string.find_hint)) })
        c.findResult?.let { (a, n) -> Text(stringResource(R.string.find_count, a, n), Modifier.padding(horizontal = 6.dp)) }
        IconButton(onClick = { c.findNext(false) }) { Icon(Icons.Filled.KeyboardArrowUp, stringResource(R.string.cd_find_prev)) }
        IconButton(onClick = { c.findNext(true) }) { Icon(Icons.Filled.KeyboardArrowDown, stringResource(R.string.cd_find_next)) }
        IconButton(onClick = { c.closeFind() }) { Icon(Icons.Filled.Close, stringResource(R.string.cd_close)) }
    }
}

@Composable
private fun StartPage(c: BrowserController) {
    val bookmarks by androidx.compose.runtime.remember { c.db.bookmarks().all() }.collectAsState(initial = emptyList())
    val prefs by c.settings.flow.collectAsState()
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(if (c.tab?.incognito == true) R.string.start_incognito_title else R.string.start_title), style = MaterialTheme.typography.headlineSmall)
        if (c.tab?.incognito == true) Text(stringResource(if (c.engine.capabilities.multiProfile) R.string.incognito_profile_info else R.string.incognito_fallback_info), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.start_search_with, prefs.searchEngine.label), style = MaterialTheme.typography.bodySmall)
        val top = bookmarks.filter { it.parentId == null && !it.isFolder }.take(8)
        if (top.isNotEmpty()) Text(stringResource(R.string.bookmarks), style = MaterialTheme.typography.titleSmall)
        for (b in top) Text(b.title, Modifier.fillMaxWidth().clickable { b.url?.let { c.load(it) } }.padding(vertical = 8.dp), maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.primary)
        if (!prefs.firstRunNoticeShown) {
            Card { Column(Modifier.padding(12.dp)) {
                Text(stringResource(R.string.first_run_notice), style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { c.settings.update { it.copy(firstRunNoticeShown = true) } }) { Text(stringResource(R.string.ok)) }
            } }
        }
    }
}

@Composable
private fun ErrorPage(c: BrowserController, e: PageError) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val title = when (e.kind) {
            ErrorKind.DNS -> R.string.dns_title
            ErrorKind.NETWORK -> R.string.error_title
            ErrorKind.SSL -> R.string.error_ssl_title
            ErrorKind.CRASH -> R.string.error_crash_title
        }
        Text(stringResource(title), style = MaterialTheme.typography.titleLarge)
        Urls.host(e.url)?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        val detail = when {
            e.kind == ErrorKind.DNS -> stringResource(R.string.dns_help)
            e.description.isBlank() -> stringResource(R.string.error_webview)
            else -> e.description
        }
        Text(detail, style = MaterialTheme.typography.bodyMedium)
        Button(onClick = { c.reload() }) { Text(stringResource(R.string.retry)) }
        if (e.kind == ErrorKind.DNS) {
            val search = c.tab?.submittedSearch
            if (search != null && search.url == e.url) {
                val alternate = if (Urls.host(search.url) == "www.google.com") SearchEngine.BING else SearchEngine.GOOGLE
                val result = AddressInput.parse(search.query, alternate)
                if (result is AddressResult.Search) {
                    TextButton(onClick = { c.load(result.url) }) {
                        Text(stringResource(R.string.search_once, alternate.label))
                    }
                }
            }
            TextButton(onClick = { c.openSettings() }) { Text(stringResource(R.string.settings)) }
        }
    }
}

@Composable
private fun EngineUnavailable(c: BrowserController, detail: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.webview_missing_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.webview_missing_body), style = MaterialTheme.typography.bodyMedium)
        Text(detail, style = MaterialTheme.typography.bodySmall)
        Button(onClick = { c.openExternal("market://details?id=com.google.android.webview") }) { Text(stringResource(R.string.webview_update)) }
        TextButton(onClick = { c.engineUnavailable = null; c.tab?.let { c.ensureEngine(it) } }) { Text(stringResource(R.string.retry)) }
    }
}

@Composable
private fun SidePanels(c: BrowserController) {
    val prefs by c.settings.flow.collectAsState()
    if (!c.tabsPanel && !c.optionsPanel) return
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)).clickable { c.tabsPanel = false; c.optionsPanel = false }) {
        // Left menu = tabs, right menu = options; "swap side menus" (ADM-0368) flips them. Start/End follow RTL.
        val tabsAtStart = !prefs.swapSideMenus
        val align = if (c.tabsPanel == tabsAtStart) Alignment.CenterStart else Alignment.CenterEnd
        Surface(Modifier.align(align).fillMaxHeight().width(320.dp).pointerInput(Unit) { detectTapGestures { } }, tonalElevation = 3.dp) {
            if (c.tabsPanel) TabsPanel(c) else OptionsPanel(c)
        }
    }
}

@Composable
private fun Dialogs(c: BrowserController) {
    c.auth?.let { a ->
        var user by remember(a) { mutableStateOf("") }
        var pass by remember(a) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { c.auth = null; a.cancel() },
            title = { Text(stringResource(R.string.auth_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.auth_body, a.host))
                    a.realm?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    if (a.retry) Text(stringResource(R.string.auth_wrong), color = MaterialTheme.colorScheme.error)
                    OutlinedTextField(user, { user = it }, label = { Text(stringResource(R.string.auth_user)) }, singleLine = true)
                    OutlinedTextField(pass, { pass = it }, label = { Text(stringResource(R.string.auth_password)) }, singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
                    Text(stringResource(R.string.auth_not_saved), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { c.auth = null; a.proceed(user, pass) }) { Text(stringResource(R.string.auth_sign_in)) } },
            dismissButton = { TextButton(onClick = { c.auth = null; a.cancel() }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    c.newWindow?.let { w ->
        AlertDialog(
            onDismissRequest = { c.newWindow = null },
            title = { Text(stringResource(R.string.new_window_title)) },
            text = {
                Column {
                    Text(Urls.host(w.url) ?: w.url, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { c.newWindow = null; c.newTab(w.url, w.incognito, false) }) { Text(stringResource(R.string.new_window_new_tab)) }
                    TextButton(onClick = { c.newWindow = null; c.newTab(w.url, w.incognito, true) }) { Text(stringResource(R.string.new_window_background)) }
                    TextButton(onClick = { c.newWindow = null; c.load(w.url) }) { Text(stringResource(R.string.new_window_open)) }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { c.newWindow = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (c.incognitoNotice) {
        AlertDialog(
            onDismissRequest = { c.incognitoNotice = false },
            title = { Text(stringResource(R.string.incognito_title)) },
            text = { Text(stringResource(R.string.incognito_fallback_info)) },
            confirmButton = { TextButton(onClick = { c.incognitoNotice = false }) { Text(stringResource(R.string.ok)) } },
        )
    }
    if (c.confirmCloseAll) {
        AlertDialog(
            onDismissRequest = { c.confirmCloseAll = false },
            title = { Text(stringResource(R.string.close_all_title)) },
            text = { Text(stringResource(R.string.close_all_body, c.tabs.size)) },
            confirmButton = { TextButton(onClick = { c.confirmCloseAll = false; c.closeAll(); c.tabsPanel = false }) { Text(stringResource(R.string.close_all)) } },
            dismissButton = { TextButton(onClick = { c.confirmCloseAll = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
