package com.powerfast.browser.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.powerfast.browser.R
import com.powerfast.browser.data.BookmarkEntity
import com.powerfast.browser.logic.AddressInput
import com.powerfast.browser.logic.BookmarkHtml
import com.powerfast.browser.logic.BookmarkNode
import com.powerfast.browser.logic.NewWindowAction
import com.powerfast.browser.logic.SearchEngine
import com.powerfast.browser.logic.UserAgentMode
import com.powerfast.browser.logic.WebDarkMode
import com.powerfast.browser.logic.Urls
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

@Composable
internal fun ScreenFrame(c: BrowserController, title: String, onBack: () -> Unit = { c.screen = Screen.BROWSER }, actions: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back)) }
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            actions()
        }
        HorizontalDivider()
        content()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

// ---------------- Bookmarks (B-0182, B-0183, B-0186) ----------------

@Composable
internal fun BookmarksScreen(c: BrowserController) {
    val all by androidx.compose.runtime.remember { c.db.bookmarks().all() }.collectAsState(initial = emptyList())
    var folder by remember { mutableStateOf<Long?>(null) }
    var editing by remember { mutableStateOf<BookmarkEntity?>(null) }
    var newFolder by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val dao = c.db.bookmarks()
    // Folders first, then the user's custom order (B-0183 "folders at top" with custom sort).
    val here = all.filter { it.parentId == folder }.sortedWith(compareByDescending<BookmarkEntity> { it.isFolder }.thenBy { it.position })
    val folderName = all.firstOrNull { it.id == folder }?.title
    c.session.onExportPicked = { uri ->
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    val list = dao.allNow()
                    fun build(parent: Long?): List<BookmarkNode> = list.filter { it.parentId == parent }.sortedBy { it.position }.map { b ->
                        BookmarkNode(b.title, if (b.isFolder) null else b.url, if (b.isFolder) build(b.id) else emptyList(), b.createdAtMillis / 1000)
                    }
                    c.activity.contentResolver.openOutputStream(uri)?.use { it.write(BookmarkHtml.export(build(null)).toByteArray()) }
                    true
                } catch (e: Exception) { false }
            }
            c.say(if (ok) R.string.bookmarks_exported else R.string.bookmarks_io_failed)
        }
    }
    c.session.onImportPicked = { uri ->
        scope.launch {
            val n = withContext(Dispatchers.IO) {
                try {
                    val text = c.activity.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } ?: return@withContext -1
                    val nodes = BookmarkHtml.import(text)
                    suspend fun insert(n: BookmarkNode, parent: Long?) {
                        val id = dao.insert(BookmarkEntity(parentId = parent, isFolder = n.isFolder, title = n.title.take(500), url = n.url, position = dao.nextPosition(parent), createdAtMillis = (n.addDateSeconds ?: (System.currentTimeMillis() / 1000)) * 1000))
                        for (ch in n.children) insert(ch, id)
                    }
                    for (node in nodes) insert(node, null)
                    nodes.sumOf { it.count() }
                } catch (e: Exception) { -1 }
            }
            if (n < 0) c.say(R.string.bookmarks_io_failed) else c.say(R.string.bookmarks_imported, n)
        }
    }
    ScreenFrame(c, folderName ?: stringResource(R.string.bookmarks), actions = {
        TextButton(onClick = { newFolder = true }) { Text(stringResource(R.string.new_folder)) }
    }) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (folder != null) TextButton(onClick = { folder = all.firstOrNull { it.id == folder }?.parentId }) { Text(stringResource(R.string.up_folder)) }
            TextButton(onClick = { c.session.importBookmarks.launch(arrayOf("text/html", "text/*", "*/*")) }) { Text(stringResource(R.string.import_bookmarks)) }
            TextButton(onClick = { c.session.exportBookmarks.launch("bookmarks.html") }) { Text(stringResource(R.string.export_bookmarks)) }
        }
        Text(stringResource(R.string.bookmarks_count, all.count { !it.isFolder }, all.count { it.isFolder }), Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall)
        if (here.isEmpty()) Text(stringResource(R.string.empty_list), Modifier.padding(24.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(here, key = { it.id }) { b ->
                Row(Modifier.fillMaxWidth().clickable {
                    if (b.isFolder) folder = b.id else { b.url?.let { c.screen = Screen.BROWSER; c.load(it) } }
                }.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (b.isFolder) Icons.AutoMirrored.Filled.List else Icons.Filled.Star, stringResource(if (b.isFolder) R.string.folder else R.string.bookmark))
                    Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                        Text(b.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (!b.isFolder) Text(Urls.host(b.url) ?: "", style = MaterialTheme.typography.bodySmall)
                    }
                    val siblings = here.filter { it.isFolder == b.isFolder }
                    val idx = siblings.indexOf(b)
                    IconButton(onClick = { scope.launch(Dispatchers.IO) { swap(dao, siblings, idx, idx - 1) } }, enabled = idx > 0) { Icon(Icons.Filled.KeyboardArrowUp, stringResource(R.string.move_up)) }
                    IconButton(onClick = { scope.launch(Dispatchers.IO) { swap(dao, siblings, idx, idx + 1) } }, enabled = idx < siblings.size - 1) { Icon(Icons.Filled.KeyboardArrowDown, stringResource(R.string.move_down)) }
                    IconButton(onClick = { editing = b }) { Icon(Icons.Filled.Edit, stringResource(R.string.edit)) }
                    IconButton(onClick = { scope.launch(Dispatchers.IO) { dao.deleteTree(b.id) } }) { Icon(Icons.Filled.Delete, stringResource(R.string.delete)) }
                }
            }
        }
    }
    editing?.let { b ->
        var title by remember(b) { mutableStateOf(b.title) }
        var url by remember(b) { mutableStateOf(b.url ?: "") }
        var parent by remember(b) { mutableStateOf(b.parentId) }
        val folders = all.filter { it.isFolder && it.id != b.id }
        AlertDialog(onDismissRequest = { editing = null },
            title = { Text(stringResource(R.string.edit)) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.title)) }, singleLine = true)
                if (!b.isFolder) OutlinedTextField(url, { url = it }, label = { Text(stringResource(R.string.url)) }, singleLine = true)
                Text(stringResource(R.string.folder))
                Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(parent == null, { parent = null }); Text(stringResource(R.string.root_folder)) }
                for (f in folders) Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(parent == f.id, { parent = f.id }); Text(f.title) }
            } },
            confirmButton = { TextButton(onClick = {
                val ok = b.isFolder || Urls.isHttp(url) && AddressInput.validHttpUrl(url)
                if (ok) {
                    val e = b.copy(title = title.ifBlank { url }, url = if (b.isFolder) null else url, parentId = parent)
                    scope.launch(Dispatchers.IO) { dao.update(if (parent != b.parentId) e.copy(position = dao.nextPosition(parent)) else e) }
                    editing = null
                } else c.say(R.string.address_unsafe)
            }) { Text(stringResource(R.string.save)) } },
            dismissButton = { TextButton(onClick = { editing = null }) { Text(stringResource(R.string.cancel)) } })
    }
    if (newFolder) {
        var name by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest = { newFolder = false },
            title = { Text(stringResource(R.string.new_folder)) },
            text = { OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.title)) }, singleLine = true) },
            confirmButton = { TextButton(onClick = {
                val parent = folder
                if (name.isNotBlank()) scope.launch(Dispatchers.IO) { dao.insert(BookmarkEntity(parentId = parent, isFolder = true, title = name, url = null, position = dao.nextPosition(parent), createdAtMillis = System.currentTimeMillis())) }
                newFolder = false
            }) { Text(stringResource(R.string.save)) } },
            dismissButton = { TextButton(onClick = { newFolder = false }) { Text(stringResource(R.string.cancel)) } })
    }
}

private suspend fun swap(dao: com.powerfast.browser.data.BookmarkDao, list: List<BookmarkEntity>, a: Int, b: Int) {
    if (a !in list.indices || b !in list.indices) return
    val reordered = list.toMutableList().apply { add(b, removeAt(a)) }
    dao.updateAll(reordered.mapIndexed { i, e -> e.copy(position = i) })
}

// ---------------- History (B-0187, ADM-0348) ----------------

@Composable
internal fun HistoryScreen(c: BrowserController) {
    val list by androidx.compose.runtime.remember { c.db.history().recent(2000) }.collectAsState(initial = emptyList())
    val prefs by c.settings.flow.collectAsState()
    val scope = rememberCoroutineScope()
    var confirm by remember { mutableStateOf(false) }
    val df = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
    ScreenFrame(c, stringResource(R.string.history), actions = { TextButton(onClick = { confirm = true }, enabled = list.isNotEmpty()) { Text(stringResource(R.string.clear_history)) } }) {
        if (!prefs.historyEnabled) Text(stringResource(R.string.history_off), Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
        if (list.isEmpty()) Text(stringResource(R.string.empty_list), Modifier.padding(24.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(list, key = { it.id }) { h ->
                Row(Modifier.fillMaxWidth().clickable { c.screen = Screen.BROWSER; c.load(h.url) }.padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(h.title.ifBlank { h.url }, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text((Urls.host(h.url) ?: "") + " · " + df.format(Date(h.visitedAtMillis)), style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { scope.launch(Dispatchers.IO) { c.db.history().delete(h.id) } }) { Icon(Icons.Filled.Delete, stringResource(R.string.delete)) }
                }
            }
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text(stringResource(R.string.clear_history)) }, text = { Text(stringResource(R.string.clear_history_body)) },
        confirmButton = { TextButton(onClick = { confirm = false; scope.launch(Dispatchers.IO) { c.db.history().clear() } }) { Text(stringResource(R.string.delete)) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) } })
}

// ---------------- Ad blocking (B-0221, B-0223, B-0224, ADM-0396) ----------------

@Composable
internal fun AdblockScreen(c: BrowserController, onBack: () -> Unit = { c.screen = Screen.BROWSER }) {
    val prefs by c.settings.flow.collectAsState()
    val sources by androidx.compose.runtime.remember { c.db.adblockSources().all() }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var adding by remember { mutableStateOf(false) }
    val df = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }
    ScreenFrame(c, stringResource(R.string.adblock_title), onBack = onBack) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            if (c.adblockOutdated && prefs.adblockEnabled) {
                Text(c.adblockAgeDays?.let { stringResource(R.string.adblock_outdated_days, it) } ?: stringResource(R.string.adblock_outdated_never), Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
            }
            SwitchRow(stringResource(R.string.adblock_enabled), prefs.adblockEnabled, stringResource(R.string.adblock_enabled_sub)) { v -> c.settings.update { it.copy(adblockEnabled = v) }; scope.launch { c.refreshAdblockBanner() } }
            SwitchRow(stringResource(R.string.popup_blocker), prefs.popupBlocker) { v -> c.settings.update { it.copy(popupBlocker = v) } }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.blocked_total, prefs.blockedTotal), Modifier.weight(1f))
                TextButton(onClick = { c.settings.update { it.copy(blockedTotal = 0, blockedSinceMillis = 0) } }) { Text(stringResource(R.string.reset)) }
            }
            Text(stringResource(R.string.adblock_rules_loaded, c.adBlocker.matcher.size), Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall)
            SectionTitle(stringResource(R.string.adblock_sources))
            SwitchRow(stringResource(R.string.adblock_auto_update), prefs.adblockAutoUpdate, stringResource(R.string.adblock_every_days, prefs.adblockIntervalDays)) { v -> c.settings.update { it.copy(adblockAutoUpdate = v) } }
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.adblock_interval))
                for (d in listOf(1, 4, 7, 14, 30)) TextButton(onClick = { c.settings.update { it.copy(adblockIntervalDays = d) }; scope.launch { c.refreshAdblockBanner() } }) {
                    Text(if (d == prefs.adblockIntervalDays) "[$d]" else "$d")
                }
            }
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { c.updateAdblockNow() }, enabled = !c.adblockUpdating) { Text(stringResource(if (c.adblockUpdating) R.string.adblock_updating else R.string.adblock_update_now)) }
                TextButton(onClick = { adding = true }) { Text(stringResource(R.string.adblock_add_source)) }
            }
            for (s in sources) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                        Text(s.name)
                        val status = when {
                            s.builtIn -> stringResource(R.string.adblock_builtin)
                            s.lastError != null && s.lastSuccessMillis == null -> stringResource(R.string.adblock_source_error, s.lastError)
                            s.lastSuccessMillis != null -> stringResource(R.string.adblock_source_ok, s.hostCount, df.format(Date(s.lastSuccessMillis))) + (s.lastError?.let { " · " + stringResource(R.string.adblock_source_error, it) } ?: "")
                            else -> stringResource(R.string.adblock_source_never)
                        }
                        Text(status, style = MaterialTheme.typography.bodySmall)
                        s.licence?.let { Text(stringResource(R.string.licence_label, it), style = MaterialTheme.typography.bodySmall) }
                        if (s.url.isNotBlank()) Text(s.url, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    androidx.compose.material3.Switch(checked = s.enabled, onCheckedChange = { v -> scope.launch { c.adBlocker.setEnabled(s, v) } })
                    if (!s.builtIn) IconButton(onClick = { scope.launch { c.adBlocker.removeSource(s) } }) { Icon(Icons.Filled.Delete, stringResource(R.string.delete)) }
                }
            }
            Text(stringResource(R.string.adblock_r2_note), Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
        }
    }
    if (adding) {
        var name by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("https://") }
        AlertDialog(onDismissRequest = { adding = false },
            title = { Text(stringResource(R.string.adblock_add_source)) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.title)) }, singleLine = true)
                OutlinedTextField(url, { url = it }, label = { Text(stringResource(R.string.url)) }, singleLine = true)
                Text(stringResource(R.string.adblock_https_only), style = MaterialTheme.typography.bodySmall)
            } },
            confirmButton = { TextButton(onClick = {
                if (url.startsWith("https://", true) && AddressInput.validHttpUrl(url)) {
                    scope.launch { c.adBlocker.addSource(name, url.trim()); c.updateAdblockNow() }
                    adding = false
                } else c.say(R.string.adblock_https_only)
            }) { Text(stringResource(R.string.save)) } },
            dismissButton = { TextButton(onClick = { adding = false }) { Text(stringResource(R.string.cancel)) } })
    }
}

// ---------------- Site permissions ----------------

@Composable
internal fun SitesScreen(c: BrowserController, onBack: () -> Unit = { c.screen = Screen.BROWSER }) {
    val sites = c.sitePerms.values.sortedBy { it.site }
    val prefs by c.settings.flow.collectAsState()
    var open by remember { mutableStateOf<String?>(c.tab?.url?.let { Urls.siteKey(it) }) }
    val scope = rememberCoroutineScope()
    ScreenFrame(c, stringResource(R.string.site_permissions), onBack = onBack) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text(stringResource(R.string.site_permissions_intro), Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
            val current = open
            if (current != null) {
                val s = c.sitePerms[current]
                SectionTitle(current)
                fun tri(v: Boolean?, def: Boolean) = v ?: def
                SwitchRow(stringResource(R.string.site_javascript), tri(s?.javascript, prefs.javascript)) { v -> c.updateSite("https://$current/") { it.copy(javascript = v) }; c.reapplyAll() }
                SwitchRow(stringResource(R.string.site_images), tri(s?.images, !prefs.blockImages)) { v -> c.updateSite("https://$current/") { it.copy(images = v) }; c.reapplyAll() }
                SwitchRow(stringResource(R.string.desktop_mode), tri(s?.desktopMode, false)) { v -> c.updateSite("https://$current/") { it.copy(desktopMode = v) } }
                SwitchRow(stringResource(R.string.site_adblock), tri(s?.adblock, true)) { v -> c.updateSite("https://$current/") { it.copy(adblock = v) } }
                SwitchRow(stringResource(R.string.site_popups), tri(s?.popups, !prefs.popupBlocker)) { v -> c.updateSite("https://$current/") { it.copy(popups = v) } }
                Text(stringResource(R.string.site_cookies_for_downloads), Modifier.padding(start = 16.dp, top = 8.dp))
                Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    for ((code, label) in listOf("ASK" to R.string.consent_ask, "ALLOW" to R.string.consent_allow, "DENY" to R.string.consent_deny)) {
                        RadioButton(selected = (s?.cookieConsent ?: "ASK") == code, onClick = { c.updateSite("https://$current/") { it.copy(cookieConsent = code) } })
                        Text(stringResource(label))
                    }
                }
                Text(stringResource(R.string.site_media_capture_denied), Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { scope.launch(Dispatchers.IO) { c.db.sites().delete(current) }; c.sitePerms = c.sitePerms - current; open = null }) { Text(stringResource(R.string.site_reset)) }
                HorizontalDivider()
            }
            SectionTitle(stringResource(R.string.site_list))
            if (sites.isEmpty()) Text(stringResource(R.string.empty_list), Modifier.padding(16.dp))
            for (s in sites) MenuRow(s.site, stringResource(R.string.site_summary, stringResource(when (s.cookieConsent) { "ALLOW" -> R.string.consent_allow; "DENY" -> R.string.consent_deny; else -> R.string.consent_ask }))) { open = s.site }
        }
    }
}

// ---------------- Settings > Browser (FR-102, FR-109, FR-110) ----------------

@Composable
internal fun SettingsScreen(c: BrowserController, onBack: () -> Unit = { c.screen = Screen.BROWSER }) {
    val p by c.settings.flow.collectAsState()
    var clearDialog by remember { mutableStateOf(false) }
    var systemBrowser by remember { mutableStateOf(c.isSystemBrowserEnabled()) }
    fun set(t: (com.powerfast.browser.data.BrowserPrefs) -> com.powerfast.browser.data.BrowserPrefs) = c.settings.update(t)
    ScreenFrame(c, stringResource(R.string.settings), onBack = onBack) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            SectionTitle(stringResource(R.string.set_general))
            SwitchRow(stringResource(R.string.set_history), p.historyEnabled) { v -> set { it.copy(historyEnabled = v) } }
            SwitchRow(stringResource(R.string.set_landscape_video), p.landscapeVideo) { v -> set { it.copy(landscapeVideo = v) } }
            SwitchRow(stringResource(R.string.set_remember_tabs), p.rememberTabs) { v -> set { it.copy(rememberTabs = v) }; c.saveTabs() }
            Text(stringResource(R.string.set_new_window), Modifier.padding(start = 16.dp, top = 8.dp))
            for ((a, label) in listOf(NewWindowAction.ASK to R.string.nw_ask, NewWindowAction.NEW_TAB to R.string.nw_new_tab, NewWindowAction.BACKGROUND_TAB to R.string.nw_background, NewWindowAction.SAME_TAB to R.string.nw_open)) {
                Row(Modifier.fillMaxWidth().clickable { set { it.copy(newWindowAction = a) } }.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(p.newWindowAction == a, { set { it.copy(newWindowAction = a) } }); Text(stringResource(label))
                }
            }
            SectionTitle(stringResource(R.string.uq_visits_title))
            SwitchRow(stringResource(R.string.uq_visits_on), p.keepVisits, stringResource(R.string.uq_visits_on_sub)) { v -> set { it.copy(keepVisits = v) } }
            if (p.keepVisits) {
                androidx.compose.material3.OutlinedTextField(p.keepVisitsNever, { v -> set { it.copy(keepVisitsNever = v.take(4000)) } }, label = { Text(stringResource(R.string.uq_visits_never)) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp))
                Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    for (mb in listOf(200, 500, 2000)) { RadioButton(p.keepVisitsMb == mb, { set { it.copy(keepVisitsMb = mb) } }); Text(stringResource(R.string.uq_visits_mb, mb)) }
                }
            }
            SwitchRow(stringResource(R.string.uq_call_on), p.recordCalls, stringResource(R.string.uq_call_on_sub)) { v -> set { it.copy(recordCalls = v) }; c.reapplyAll() }
            SectionTitle(stringResource(R.string.set_layout))
            SwitchRow(stringResource(R.string.set_bottom_address_bar), p.bottomAddressBar) { v -> set { it.copy(bottomAddressBar = v) } }
            SwitchRow(stringResource(R.string.set_swap_menus), p.swapSideMenus) { v -> set { it.copy(swapSideMenus = v) } }
            SwitchRow(stringResource(R.string.set_reverse_tabs), p.reverseTabOrder) { v -> set { it.copy(reverseTabOrder = v) } }
            SwitchRow(stringResource(R.string.set_context_bottom_bar), p.contextMenuBottomBar) { v -> set { it.copy(contextMenuBottomBar = v) } }
            SwitchRow(stringResource(R.string.set_left_option_list), p.leftMenuOptionList) { v -> set { it.copy(leftMenuOptionList = v) } }
            SwitchRow(stringResource(R.string.set_left_bottom_bar), p.leftMenuBottomBar) { v -> set { it.copy(leftMenuBottomBar = v) } }
            SwitchRow(stringResource(R.string.set_tabs_only_left), p.tabsOnlyLeftMenu) { v -> set { it.copy(tabsOnlyLeftMenu = v) } }
            SwitchRow(stringResource(R.string.set_top_send_open), p.topMenuSendOpen) { v -> set { it.copy(topMenuSendOpen = v) } }

            SectionTitle(stringResource(R.string.set_pages))
            SwitchRow(stringResource(R.string.set_javascript), p.javascript) { v -> set { it.copy(javascript = v) }; c.reapplyAll() }
            SwitchRow(stringResource(R.string.set_block_images), p.blockImages) { v -> set { it.copy(blockImages = v) }; c.reapplyAll() }
            Text(stringResource(R.string.set_web_dark), Modifier.padding(start = 16.dp, top = 8.dp))
            if (!c.engine.capabilities.algorithmicDarkening) Text(stringResource(R.string.set_web_dark_unsupported), Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall)
            for ((m, label) in listOf(WebDarkMode.SYSTEM to R.string.dark_system, WebDarkMode.ON to R.string.dark_on, WebDarkMode.OFF to R.string.dark_off)) {
                Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) { RadioButton(p.webDarkMode == m, { set { it.copy(webDarkMode = m) }; c.reapplyAll() }); Text(stringResource(label)) }
            }
            Text(stringResource(R.string.set_user_agent), Modifier.padding(start = 16.dp, top = 8.dp))
            for ((m, label) in listOf(UserAgentMode.DEFAULT to R.string.ua_default, UserAgentMode.DESKTOP to R.string.ua_desktop, UserAgentMode.CUSTOM to R.string.ua_custom)) {
                Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) { RadioButton(p.userAgentMode == m, { set { it.copy(userAgentMode = m) }; c.reapplyAll() }); Text(stringResource(label)) }
            }
            if (p.userAgentMode == UserAgentMode.CUSTOM) {
                var ua by remember { mutableStateOf(p.customUserAgent) }
                OutlinedTextField(ua, { ua = it.replace("\n", "") }, Modifier.fillMaxWidth().padding(horizontal = 16.dp), label = { Text(stringResource(R.string.ua_custom)) })
                TextButton(onClick = { set { it.copy(customUserAgent = ua) }; c.reapplyAll() }, Modifier.padding(horizontal = 8.dp)) { Text(stringResource(R.string.save)) }
            }
            Text(stringResource(R.string.set_search_engine), Modifier.padding(start = 16.dp, top = 8.dp))
            for (e in SearchEngine.entries) {
                Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(p.searchEngine == e, { set { it.copy(searchEngine = e) } })
                    Text(if (e == SearchEngine.CUSTOM) stringResource(R.string.search_custom) else e.label)
                }
            }
            if (p.searchEngine == SearchEngine.CUSTOM) {
                var tpl by remember { mutableStateOf(p.customSearchTemplate.ifBlank { "https://" }) }
                OutlinedTextField(tpl, { tpl = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp), label = { Text(stringResource(R.string.search_template)) }, singleLine = true)
                TextButton(onClick = { if (AddressInput.validTemplate(tpl)) set { it.copy(customSearchTemplate = tpl) } else c.say(R.string.address_bad_template) }, Modifier.padding(horizontal = 8.dp)) { Text(stringResource(R.string.save)) }
            }
            Text(stringResource(R.string.search_no_suggestions), Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall)
            var home by remember { mutableStateOf(p.homePage) }
            OutlinedTextField(home, { home = it }, Modifier.fillMaxWidth().padding(16.dp), label = { Text(stringResource(R.string.set_home_page)) }, singleLine = true,
                supportingText = { Text(stringResource(R.string.set_home_page_sub)) })
            TextButton(onClick = { if (home == "about:blank" || home.isBlank() || AddressInput.validHttpUrl(home)) set { it.copy(homePage = home.ifBlank { "about:blank" }) } else c.say(R.string.address_unsafe) }, Modifier.padding(horizontal = 8.dp)) { Text(stringResource(R.string.save)) }

            SectionTitle(stringResource(R.string.set_capture))
            SwitchRow(stringResource(R.string.set_capture_media), p.captureMedia, stringResource(R.string.set_capture_media_sub)) { v -> set { it.copy(captureMedia = v) }; c.reapplyAll() }
            SwitchRow(stringResource(R.string.set_tapped_links), p.tappedLinksToEditor) { v -> set { it.copy(tappedLinksToEditor = v) } }

            SectionTitle(stringResource(R.string.set_privacy))
            MenuRow(stringResource(R.string.clear_data), stringResource(R.string.clear_data_sub)) { clearDialog = true }
            MenuRow(stringResource(R.string.site_permissions)) { c.openSettings(BrowserSettingsSection.SITES) }
            MenuRow(stringResource(R.string.adblock_title)) { c.openSettings(BrowserSettingsSection.ADBLOCK) }

            SectionTitle(stringResource(R.string.set_system))
            SwitchRow(stringResource(R.string.set_system_browser), systemBrowser, stringResource(R.string.set_system_browser_sub)) { v -> c.setSystemBrowserEnabled(v); systemBrowser = c.isSystemBrowserEnabled() }
        }
    }
    if (clearDialog) {
        var h by remember { mutableStateOf(true) }
        var ck by remember { mutableStateOf(true) }
        var ca by remember { mutableStateOf(true) }
        AlertDialog(onDismissRequest = { clearDialog = false },
            title = { Text(stringResource(R.string.clear_data)) },
            text = { Column {
                SwitchRow(stringResource(R.string.history), h) { h = it }
                SwitchRow(stringResource(R.string.clear_cookies), ck) { ck = it }
                SwitchRow(stringResource(R.string.clear_cache), ca) { ca = it }
            } },
            confirmButton = { TextButton(onClick = { clearDialog = false; c.clearBrowsingData(h, ck, ca) }) { Text(stringResource(R.string.delete)) } },
            dismissButton = { TextButton(onClick = { clearDialog = false }) { Text(stringResource(R.string.cancel)) } })
    }
}

// ---------------- Network diagnostics (AR-03) ----------------

@Composable
internal fun NetworkScreen(c: BrowserController) {
    val t = c.tab
    @Suppress("UNUSED_VARIABLE") val v = t?.snifferVersion
    var onlyMedia by remember { mutableStateOf(false) }
    val list = t?.net?.snapshot().orEmpty().let { l -> if (onlyMedia) l.filter { it.kind != com.powerfast.browser.logic.MediaKind.NONE } else l }.asReversed()
    val start = list.lastOrNull()?.timeMillis ?: 0L
    ScreenFrame(c, stringResource(R.string.network_log)) {
        Text(stringResource(R.string.network_intro, t?.net?.total ?: 0, t?.net?.blocked ?: 0), Modifier.padding(horizontal = 16.dp, vertical = 4.dp), style = MaterialTheme.typography.bodySmall)
        SwitchRow(stringResource(R.string.network_only_media), onlyMedia) { onlyMedia = it }
        LazyColumn(Modifier.weight(1f)) {
            items(list) { e ->
                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Text(e.url, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    val meta = listOfNotNull(
                        "+" + (e.timeMillis - start) + " ms", e.method, if (e.mainFrame) stringResource(R.string.net_main_frame) else null,
                        e.kind.takeIf { it != com.powerfast.browser.logic.MediaKind.NONE }?.name, if (e.blocked) stringResource(R.string.net_blocked) else null,
                        e.range?.let { "Range $it" }, e.status?.let { "HTTP $it" }, e.contentType, e.contentLength?.let { "$it B" },
                        e.redirects?.takeIf { it > 0 }?.let { stringResource(R.string.net_redirects, it) }, e.elapsedMillis?.let { "$it ms" }, e.note,
                    )
                    Text(meta.joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (e.finalUrl != null && e.finalUrl != e.url) Text("→ " + e.finalUrl, style = MaterialTheme.typography.labelSmall)
                }
                HorizontalDivider()
            }
        }
        Text(stringResource(R.string.network_limits), Modifier.padding(12.dp), style = MaterialTheme.typography.labelSmall)
    }
}

// ---------------- About ----------------

@Composable
internal fun AboutScreen(c: BrowserController) {
    val caps = c.engine.capabilities
    ScreenFrame(c, stringResource(R.string.about_browser)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.about_engine, caps.webViewPackage ?: "?", caps.webViewVersion ?: "?"))
            Text(stringResource(R.string.about_features,
                yes(caps.multiProfile), yes(caps.documentStartScript), yes(caps.webMessageListener), yes(caps.proxyOverride), yes(caps.algorithmicDarkening)), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.about_downloads, yes(c.downloadsConnected)), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.first_run_notice), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.notices_title), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.notices_body), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun yes(b: Boolean) = stringResource(if (b) R.string.yes else R.string.no)

@Composable
fun BrowserSettingsPage(controller: BrowserController, section: BrowserSettingsSection, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        when (section) {
            BrowserSettingsSection.GENERAL -> SettingsScreen(controller, onBack)
            BrowserSettingsSection.ADBLOCK -> AdblockScreen(controller, onBack)
            BrowserSettingsSection.SITES -> SitesScreen(controller, onBack)
        }
    }
}
