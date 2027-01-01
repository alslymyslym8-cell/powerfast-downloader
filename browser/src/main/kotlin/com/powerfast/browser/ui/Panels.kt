package com.powerfast.browser.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.powerfast.browser.R
import com.powerfast.browser.engine.HitInfo
import com.powerfast.browser.logic.CapturedItem
import com.powerfast.browser.logic.DownloadCandidate
import com.powerfast.browser.logic.DrmClass
import com.powerfast.browser.logic.FileNames
import com.powerfast.browser.logic.MediaFilter
import com.powerfast.browser.logic.MediaKind
import com.powerfast.browser.logic.MediaRole
import com.powerfast.browser.logic.Redact
import com.powerfast.browser.logic.Urls
import com.powerfast.core.unique.LinkCheck

@Composable
internal fun MenuRow(text: String, sub: String? = null, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun SwitchRow(text: String, checked: Boolean, sub: String? = null, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(role = Role.Switch) { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(text, style = MaterialTheme.typography.bodyLarge)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** Left menu: tabs (B-0170, B-0171, B-0271; ADM-0369, ADM-0372, ADM-0373). */
@Composable
internal fun TabsPanel(c: BrowserController) {
    val prefs by c.settings.flow.collectAsState()
    var selecting by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    val list = if (prefs.reverseTabOrder) c.tabs.toList().asReversed() else c.tabs.toList()
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.tabs_title, c.tabs.size), Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.titleMedium)
            if (selecting) {
                TextButton(onClick = { c.closeSeveral(selected); selected = emptySet(); selecting = false }, enabled = selected.isNotEmpty()) { Text(stringResource(R.string.close_selected, selected.size)) }
                IconButton(onClick = { selecting = false; selected = emptySet() }) { Icon(Icons.Filled.Close, stringResource(R.string.cd_close)) }
            } else {
                TextButton(onClick = { selecting = true }) { Text(stringResource(R.string.select)) }
                IconButton(onClick = { c.newTab(null, false, false); c.tabsPanel = false }) { Icon(Icons.Filled.Add, stringResource(R.string.new_tab)) }
            }
        }
        LazyColumn(Modifier.weight(1f, fill = true)) {
            items(list, key = { it.id }) { t ->
                val index = c.tabs.indexOf(t)
                Row(
                    Modifier.fillMaxWidth().clickable {
                        if (selecting) selected = if (t.id in selected) selected - t.id else selected + t.id
                        else { c.select(index); c.tabsPanel = false }
                    }.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (selecting) Checkbox(checked = t.id in selected, onCheckedChange = null)
                    Column(Modifier.weight(1f)) {
                        Text((if (t.incognito) stringResource(R.string.incognito_short) + " · " else "") + t.title.ifBlank { stringResource(R.string.new_tab) },
                            maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = if (index == c.current) FontWeight.Bold else FontWeight.Normal)
                        Text(Urls.host(t.url) ?: "", maxLines = 1, style = MaterialTheme.typography.bodySmall)
                    }
                    if (!selecting) IconButton(onClick = { c.close(t) }) { Icon(Icons.Filled.Close, stringResource(R.string.cd_close_tab, t.title.ifBlank { Urls.host(t.url) ?: "" })) }
                }
            }
        }
        if (!prefs.tabsOnlyLeftMenu) {
            if (prefs.leftMenuOptionList) {
                HorizontalDivider()
                MenuRow(stringResource(R.string.new_incognito_tab)) { c.newTab(null, true, false); c.tabsPanel = false }
                MenuRow(stringResource(R.string.close_all)) { c.confirmCloseAll = true }
                MenuRow(stringResource(R.string.bookmarks)) { c.screen = Screen.BOOKMARKS; c.tabsPanel = false }
                MenuRow(stringResource(R.string.history)) { c.screen = Screen.HISTORY; c.tabsPanel = false }
            }
            if (prefs.leftMenuBottomBar) {
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    IconButton(onClick = { c.newTab(null, false, false); c.tabsPanel = false }) { Icon(Icons.Filled.Add, stringResource(R.string.new_tab)) }
                    IconButton(onClick = { c.confirmCloseAll = true }) { Icon(Icons.Filled.Delete, stringResource(R.string.close_all)) }
                    IconButton(onClick = { c.openSettings(); c.tabsPanel = false }) { Icon(Icons.Filled.Settings, stringResource(R.string.settings)) }
                }
            }
        }
    }
}

/** Right menu: page and browser options (BrowserMenu artboard). */
@Composable
internal fun OptionsPanel(c: BrowserController) {
    val prefs by c.settings.flow.collectAsState()
    val t = c.tab
    val cfg = t?.let { c.configFor(it) }
    fun close() { c.optionsPanel = false }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        if (prefs.topMenuSendOpen && t != null && !t.isBlank) {
            Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceAround) {
                TextButton(onClick = { c.share(t.url, t.title); close() }) { Icon(Icons.Filled.Share, null); Text(" " + stringResource(R.string.action_send)) }
                TextButton(onClick = { c.openInOtherBrowser(t.url); close() }) { Icon(Icons.AutoMirrored.Filled.Send, null); Text(" " + stringResource(R.string.action_open_external)) }
            }
            HorizontalDivider()
        }
        if (t != null && !t.isBlank) {
            MenuRow(stringResource(R.string.copy_link)) { c.copy(t.url); close() }
            if (!prefs.topMenuSendOpen) {
                MenuRow(stringResource(R.string.action_send)) { c.share(t.url, t.title); close() }
                MenuRow(stringResource(R.string.action_open_external)) { c.openInOtherBrowser(t.url); close() }
            }
            MenuRow(stringResource(R.string.bookmark_toggle)) { c.bookmarkCurrent(); close() }
            MenuRow(stringResource(R.string.find_in_page)) { c.findOpen = true; close() }
            MenuRow(stringResource(R.string.uq_page_save), stringResource(R.string.uq_page_save_sub)) { c.savePageAsOneFile(); close() }
            if (prefs.recordCalls && (t.callTracks > 0 || c.recordingTab != null)) {
                MenuRow(stringResource(if (c.recordingTab != null) R.string.uq_call_stop else R.string.uq_call_record), stringResource(R.string.uq_call_record_sub)) { c.recordCall(t); close() }
            }
            if (c.unsavedCall != null) MenuRow(stringResource(R.string.uq_call_save)) { c.saveCall(); close() }
            SwitchRow(stringResource(R.string.desktop_mode), t.desktop, stringResource(R.string.desktop_mode_sub)) { c.toggleDesktop() }
            SwitchRow(stringResource(R.string.site_javascript), cfg?.javascript == true) { c.toggleSiteJavascript() }
            SwitchRow(stringResource(R.string.site_block_images), cfg?.blockImages == true) { c.toggleSiteImages() }
            SwitchRow(stringResource(R.string.site_adblock), (c.site(t.url)?.adblock ?: true) && prefs.adblockEnabled, stringResource(R.string.blocked_on_page, t.blockedOnPage)) { c.toggleSiteAdblock() }
            MenuRow(stringResource(R.string.network_log)) { c.screen = Screen.NETWORK; close() }
            HorizontalDivider()
        }
        MenuRow(stringResource(R.string.new_tab)) { c.newTab(null, false, false); close() }
        MenuRow(stringResource(R.string.new_incognito_tab)) { c.newTab(null, true, false); close() }
        MenuRow(stringResource(R.string.bookmarks)) { c.screen = Screen.BOOKMARKS; close() }
        MenuRow(stringResource(R.string.history)) { c.screen = Screen.HISTORY; close() }
        if (prefs.keepVisits) MenuRow(stringResource(R.string.uq_visits), stringResource(R.string.uq_visits_sub)) { c.screen = Screen.VISITS; close() }
        MenuRow(stringResource(R.string.adblock_title), stringResource(R.string.blocked_total, prefs.blockedTotal)) { c.openSettings(BrowserSettingsSection.ADBLOCK); close() }
        MenuRow(stringResource(R.string.site_permissions)) { c.openSettings(BrowserSettingsSection.SITES); close() }
        MenuRow(stringResource(R.string.settings)) { c.openSettings(); close() }
        MenuRow(stringResource(R.string.about_browser)) { c.screen = Screen.ABOUT; close() }
        MenuRow(stringResource(R.string.exit_browser)) { close(); c.finishActivity() }
    }
}

@Composable
internal fun drmText(d: DrmClass): String = stringResource(when (d) {
    DrmClass.UNENCRYPTED -> R.string.drm_unencrypted
    DrmClass.ENCRYPTED_AUTHORIZED_KEY -> R.string.drm_encrypted_key
    DrmClass.DRM_PROTECTED -> R.string.drm_protected
    DrmClass.REQUIRES_LICENSE -> R.string.drm_requires_license
    DrmClass.AUTH_REQUIRED -> R.string.drm_auth_required
    DrmClass.UNSUPPORTED_ENCRYPTION -> R.string.drm_unsupported
    DrmClass.UNKNOWN -> R.string.drm_unknown
})

@Composable
private fun kindText(i: CapturedItem): String = stringResource(when (i.kind) {
    MediaKind.HLS -> R.string.kind_hls; MediaKind.DASH -> R.string.kind_dash
    MediaKind.VIDEO -> R.string.kind_video; MediaKind.AUDIO -> R.string.kind_audio
    MediaKind.SUBTITLE -> R.string.kind_subtitle; MediaKind.IMAGE -> R.string.kind_image
    MediaKind.DOCUMENT -> R.string.filter_documents
    else -> R.string.kind_file
})

/** "MEDIA FOUND / SCAN MEDIA SOURCES" panel (B-0198; D-105 §6.5). Protected items are shown, never offered. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MediaSheet(c: BrowserController) {
    val t = c.tab ?: return
    @Suppress("UNUSED_VARIABLE") val v = t.snifferVersion
    var filter by remember(t) {
        mutableStateOf(if (t.sniffer.badgeCount() == 0 && t.sniffer.documentCount() > 0) MediaFilter.DOCUMENTS else MediaFilter.ALL_MEDIA)
    }
    var expanded by remember { mutableStateOf<String?>(null) }
    ModalBottomSheet(onDismissRequest = { c.mediaSheet = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        val all = t.sniffer.snapshot()
        val shown = all.filter { filter.accepts(it) && (it.parentUrl == null || filter != MediaFilter.ALL_MEDIA) }
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
            val documents = t.sniffer.documentCount()
            val title = if (documents > 0) stringResource(R.string.captured_resources, t.sniffer.badgeCount() + documents)
                else stringResource(R.string.media_panel_title, t.sniffer.badgeCount())
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(t.title.ifBlank { Urls.host(t.url) ?: "" }, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (f in MediaFilter.entries) FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(filterText(f)) })
            }
            val diag = buildList {
                t.sniffer.viewer?.let { viewer ->
                    add(stringResource(R.string.viewer_pages, viewer.pages))
                    if (viewer.first != null && viewer.last != null) {
                        add(stringResource(R.string.viewer_range, viewer.first, viewer.last))
                    }
                    if ("preview" in viewer.flags) add(stringResource(R.string.viewer_preview))
                    if ("virtual" in viewer.flags) add(stringResource(R.string.viewer_virtual))
                    if ("pdf" in viewer.flags) add("PDF")
                    if ("canvas" in viewer.flags) add("Canvas")
                    if ("svg" in viewer.flags) add("SVG")
                    if ("html" in viewer.flags) add("HTML")
                    if ("text" in viewer.flags) add(stringResource(R.string.viewer_text))
                    if ("images" in viewer.flags) add(stringResource(R.string.viewer_images))
                    if ("tiles" in viewer.flags) add(stringResource(R.string.viewer_tiles))
                    if ("fonts" in viewer.flags) add(stringResource(R.string.viewer_fonts))
                }
                if (t.sniffer.pageUsesEme) add(stringResource(R.string.diag_eme, t.sniffer.emeSystems.joinToString().ifBlank { "EME" }))
                if (t.sniffer.mseSeen) add(stringResource(R.string.diag_mse))
                if (t.sniffer.blobMediaSeen) add(stringResource(R.string.diag_blob))
                val codecs = t.sniffer.codecsSeen()
                if (codecs.isNotEmpty()) add(stringResource(R.string.diag_codecs, codecs.joinToString()))
                add(stringResource(R.string.diag_counts, t.sniffer.segmentTotal(), t.net.total, t.net.blocked))
            }
            Text(diag.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (shown.isEmpty()) Text(stringResource(R.string.media_none), Modifier.padding(vertical = 24.dp))
            LazyColumn(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                items(shown, key = { it.url }) { item ->
                    MediaRowView(c, t, item, expanded == item.url) { expanded = if (expanded == item.url) null else item.url }
                }
            }
        }
    }
}

@Composable
private fun filterText(f: MediaFilter): String = stringResource(when (f) {
    MediaFilter.ALL_MEDIA -> R.string.filter_media; MediaFilter.VIDEO -> R.string.filter_video; MediaFilter.AUDIO -> R.string.filter_audio
    MediaFilter.SUBTITLES -> R.string.filter_subtitles; MediaFilter.IMAGES -> R.string.filter_images; MediaFilter.MANIFESTS -> R.string.filter_manifests
    MediaFilter.DOCUMENTS -> R.string.filter_documents
    MediaFilter.OTHER -> R.string.filter_other
})

@Composable
private fun MediaRowView(c: BrowserController, t: TabState, item: CapturedItem, open: Boolean, toggle: () -> Unit) {
    val name = item.documentName ?: FileNames.fromUrl(item.url)?.take(80) ?: Urls.host(item.url) ?: item.url.take(40)
    val parts = listOfNotNull(kindText(item), item.qualityLabel, FileNames.formatBytes(item.displaySize)?.let { if (item.sizeBytes == null) "~$it" else it }, item.durationSeconds?.let { fmtDuration(it) } ?: item.manifest?.durationSeconds?.let { fmtDuration(it) })
    Column(Modifier.fillMaxWidth().clickable(onClick = toggle).padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyLarge)
                Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                if (!item.downloadable) Text(
                    if (item.drmClass == DrmClass.UNKNOWN) stringResource(R.string.media_checking) else stringResource(R.string.media_protected, drmText(item.drmClass)),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            if (item.downloadable) Button(onClick = { c.mediaSheet = false; c.offerDownload(c.candidateFor(item, t)) }) { Text(stringResource(R.string.download)) }
        }
        if (open) MediaDetails(c, t, item)
    }
    HorizontalDivider()
}

@Composable
private fun MediaDetails(c: BrowserController, t: TabState, i: CapturedItem) {
    val m = i.manifest
    @Composable fun line(label: Int, value: String?) { if (!value.isNullOrBlank()) Text(stringResource(label) + ": " + value, style = MaterialTheme.typography.bodySmall) }
    Column(Modifier.fillMaxWidth().padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        line(R.string.f_source, Urls.host(i.url) + if (i.inFrame) " (" + stringResource(R.string.f_in_frame) + ")" else "")
        line(R.string.f_url, Redact.url(i.url))
        i.document?.let { info ->
            line(R.string.document_author, info.author)
            line(R.string.document_pages, info.pages?.toString())
        }
        line(R.string.f_type, kindText(i) + if (i.role != MediaRole.MAIN) " · " + roleText(i.role) else "")
        line(R.string.f_method, i.methods.map { methodText(it) }.joinToString())
        line(R.string.f_protocol, i.protocol)
        line(R.string.f_container, i.container)
        line(R.string.f_codec, i.codecs.joinToString().ifBlank { null })
        line(R.string.f_resolution, m?.variants?.filter { !it.audioOnly }?.mapNotNull { v -> v.height?.let { "${it}p" } }?.distinct()?.joinToString()?.ifBlank { null } ?: if (i.width != null && i.height != null) "${i.width}×${i.height}" else null)
        line(R.string.f_bitrate, m?.variants?.mapNotNull { it.bandwidth }?.maxOrNull()?.let { "${it / 1000} kb/s" })
        line(R.string.f_fps, m?.bestFrameRate?.let { String.format(java.util.Locale.ROOT, "%.2f", it) })
        line(R.string.f_audio, m?.audioTracks?.joinToString { listOfNotNull(it.name, it.language).joinToString(" ") }?.ifBlank { null })
        line(R.string.f_subtitles, m?.subtitleTracks?.joinToString { listOfNotNull(it.name, it.language).joinToString(" ") }?.ifBlank { null })
        line(R.string.f_duration, (i.durationSeconds ?: m?.durationSeconds)?.let { fmtDuration(it) })
        line(R.string.f_live, if (m == null) null else stringResource(if (m.isLive) R.string.live else R.string.vod))
        line(R.string.f_encryption, drmText(i.drmClass) + if (i.drmSystems.isNotEmpty()) " (" + i.drmSystems.joinToString() + ")" else "")
        line(R.string.f_auth, stringResource(if (i.drmClass == DrmClass.AUTH_REQUIRED) R.string.auth_needed_cookies else R.string.auth_none_seen))
        line(R.string.f_compat, stringResource(when {
            i.downloadable && i.kind.isManifest -> R.string.compat_stream
            i.downloadable -> R.string.compat_direct
            i.drmClass == DrmClass.UNKNOWN -> R.string.media_checking
            else -> R.string.compat_refused
        }))
        line(R.string.f_unsupported, i.unsupported.map { unsupportedText(it) }.joinToString().ifBlank { null })
        line(R.string.f_diag, listOfNotNull(
            if (i.segmentCount > 0) stringResource(R.string.diag_segments, i.segmentCount) else null,
            if (i.rangeRequests > 0) stringResource(R.string.diag_ranges, i.rangeRequests) else null,
            i.inspectHttpStatus?.let { "HTTP $it" }, i.inspectError,
        ).joinToString(" · ").ifBlank { null })
        val kids = t.sniffer.children(i.url)
        if (kids.isNotEmpty()) Text(stringResource(R.string.f_group, kids.size) + ": " + kids.map { roleText(it.role) + " " + (FileNames.fromUrl(it.url) ?: "") }.joinToString(), style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { c.copy(i.url) }) { Text(stringResource(R.string.copy_link)) }
        }
    }
}

@Composable
private fun roleText(r: MediaRole): String = stringResource(when (r) {
    MediaRole.MAIN -> R.string.role_main; MediaRole.VARIANT -> R.string.role_variant; MediaRole.AUDIO_TRACK -> R.string.role_audio
    MediaRole.SUBTITLE_TRACK -> R.string.role_subtitle; MediaRole.PREVIEW -> R.string.role_preview
})

@Composable
private fun methodText(m: com.powerfast.browser.logic.DetectionMethod): String = stringResource(when (m) {
    com.powerfast.browser.logic.DetectionMethod.DOCUMENT_ELEMENT -> R.string.method_document_element
    com.powerfast.browser.logic.DetectionMethod.NETWORK_REQUEST -> R.string.method_network
    com.powerfast.browser.logic.DetectionMethod.MEDIA_ELEMENT -> R.string.method_element
    com.powerfast.browser.logic.DetectionMethod.FETCH_XHR -> R.string.method_fetch
    com.powerfast.browser.logic.DetectionMethod.DOWNLOAD_LISTENER -> R.string.method_download
    com.powerfast.browser.logic.DetectionMethod.MANIFEST -> R.string.method_manifest
    com.powerfast.browser.logic.DetectionMethod.BYTE_RANGE -> R.string.method_range
    com.powerfast.browser.logic.DetectionMethod.SOURCE_BUFFER -> R.string.method_sourcebuffer
})

@Composable
private fun unsupportedText(code: String): String = when {
    code == "LIVE" -> stringResource(R.string.unsupported_live)
    code == "DRM" -> stringResource(R.string.drm_protected)
    code == "ENCRYPTED" -> stringResource(R.string.drm_encrypted_key)
    code == "SEPARATE_AUDIO" -> stringResource(R.string.unsupported_separate_audio)
    code.startsWith("UNKNOWN_ENCRYPTION") -> stringResource(R.string.drm_unsupported) + " " + code.substringAfter(':')
    else -> code
}

internal fun fmtDuration(s: Double): String {
    val t = s.toLong(); val h = t / 3600; val m = (t % 3600) / 60; val sec = t % 60
    return if (h > 0) String.format(java.util.Locale.ROOT, "%d:%02d:%02d", h, m, sec) else String.format(java.util.Locale.ROOT, "%d:%02d", m, sec)
}

/** Long-press menu (ADM-0391 copy link, B-0178 new/background tab, B-0191 download image; ADM-0371 bottom bar). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LongPressSheet(c: BrowserController, hit: HitInfo) {
    val prefs by c.settings.flow.collectAsState()
    val t = c.tab
    val dismiss = { c.longPress = null }
    data class Action(val label: String, val run: () -> Unit)
    val actions = buildList {
        hit.linkUrl?.takeIf { Urls.isHttp(it) }?.let { link ->
            add(Action(stringResource(R.string.open_new_tab)) { c.newTab(link, t?.incognito == true, false) })
            add(Action(stringResource(R.string.open_background_tab)) { c.newTab(link, t?.incognito == true, true) })
            add(Action(stringResource(R.string.copy_link)) { c.copy(link) })
            add(Action(stringResource(R.string.action_send)) { c.share(link, null) })
            add(Action(stringResource(R.string.download_link)) { c.offerDownload(DownloadCandidate(link, FileNames.guess(link, null, null), null, null, t?.url, t?.let { c.userAgentFor(it) })) })
        }
        hit.imageUrl?.let { img ->
            if (Urls.isHttp(img)) {
                add(Action(stringResource(R.string.download_image)) { c.offerDownload(DownloadCandidate(img, FileNames.guess(img, null, "image/jpeg").let { n -> if (n.contains('.')) n else "$n.jpg" }, null, null, t?.url, t?.let { c.userAgentFor(it) })) })
                add(Action(stringResource(R.string.uq_image_largest)) { c.offerLargestImage(DownloadCandidate(img, FileNames.guess(img, null, "image/jpeg").let { n -> if (n.contains('.')) n else "$n.jpg" }, null, null, t?.url, t?.let { c.userAgentFor(it) })) })
                add(Action(stringResource(R.string.open_image_new_tab)) { c.newTab(img, t?.incognito == true, false) })
                add(Action(stringResource(R.string.copy_image_link)) { c.copy(img) })
            } else if (img.startsWith("data:")) add(Action(stringResource(R.string.download_data_unsupported)) {})
        }
        // BUG-BROWSER-0.3.0 #5: long press on a <video>/<audio> (found by the script hit test).
        hit.mediaUrl?.let { media ->
            if (Urls.isHttp(media)) {
                add(Action(stringResource(R.string.bb_download_media)) { t?.let { c.offerMediaUrl(it, media) } })
                add(Action(stringResource(R.string.bb_copy_media_link)) { c.copy(media) })
            } else add(Action(stringResource(R.string.bb_media_stream_use_list)) { c.mediaSheet = true; t?.let { c.probeSizes(it) } })
        }
    }
    ModalBottomSheet(onDismissRequest = dismiss) {
        Text(Redact.url(hit.linkUrl ?: hit.imageUrl ?: ""), Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (prefs.contextMenuBottomBar) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(8.dp)) {
                for (a in actions) TextButton(onClick = { dismiss(); a.run() }) { Text(a.label) }
            }
        } else {
            Column(Modifier.padding(bottom = 16.dp)) { for (a in actions) MenuRow(a.label) { dismiss(); a.run() } }
        }
    }
}

private fun linkProblemText(v: LinkCheck.Verdict, cookiesOn: Boolean): Int = when (v) {
    LinkCheck.Verdict.NEEDS_LOGIN -> if (cookiesOn) R.string.uq_link_login else R.string.uq_link_login_cookies
    LinkCheck.Verdict.GONE -> R.string.uq_link_gone
    LinkCheck.Verdict.EXPIRED -> R.string.uq_link_expired
    LinkCheck.Verdict.WEB_PAGE -> R.string.uq_link_page
    LinkCheck.Verdict.SERVER_ERROR, LinkCheck.Verdict.GOOD -> R.string.uq_link_server
    LinkCheck.Verdict.OTHER_FILE -> R.string.uq_link_other
}

/** Confirmation before any download (NFR-SAF-04: no silent start; ADR-008 cookie consent per site). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DownloadSheet(c: BrowserController, p: PendingDownload) {
    var name by remember(p) { mutableStateOf(p.candidate.fileName) }
    var cookies by remember(p) { mutableStateOf(p.cookieDefault) }
    var remember by remember(p) { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = { c.pendingDownload = null }) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val target = c.session.recovery
            val title = if (target == null) stringResource(R.string.download_confirm_title)
                else stringResource(R.string.recovery_target, target.fileName)
            Text(title, style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(name, { name = it }, readOnly = target != null, label = { Text(stringResource(R.string.file_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Text(listOfNotNull(Urls.host(p.candidate.url), FileNames.formatBytes(p.candidate.sizeBytes), p.candidate.mimeType).joinToString(" · "), style = MaterialTheme.typography.bodySmall)
            if (target == null) com.powerfast.browser.BrowserDeps.saveChoice?.invoke(c.savePrivate) { c.savePrivate = it }
            SwitchRow(stringResource(R.string.send_cookies, p.origin), cookies, stringResource(R.string.send_cookies_sub)) { cookies = it; c.linkProblem = null }
            if (p.site != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = remember, onCheckedChange = { remember = it })
                    Text(stringResource(R.string.remember_for_site))
                }
            }
            c.linkProblem?.let { Text(stringResource(linkProblemText(it, cookies)), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
            if (!c.downloadsConnected) Text(stringResource(R.string.downloads_not_connected), color = MaterialTheme.colorScheme.error)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { c.pendingDownload = null }) { Text(stringResource(R.string.cancel)) }
                Button(onClick = { c.testThenDownload(p, name.ifBlank { p.candidate.fileName }, cookies, remember) }, enabled = c.downloadsConnected && !c.recovering && !c.linkTesting) {
                    Text(stringResource(when { target != null -> R.string.recovery_check; c.linkTesting -> R.string.uq_link_testing; c.linkProblem != null -> R.string.uq_link_anyway; else -> R.string.download }))
                }
            }
        }
    }
}
