package com.powerfast.downloader.r1ac

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings as SystemSettings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.BuildConfig
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.downloader.ui.settings.SettingsViewModel
import com.powerfast.downloads.r1ac.Categories
import com.powerfast.downloads.r1ac.Category
import com.powerfast.downloads.r1ac.Contrast
import com.powerfast.downloads.r1ac.FolderRef
import com.powerfast.downloads.r1ac.Folders
import com.powerfast.downloads.r1ac.Numerals
import com.powerfast.downloads.r1ac.R1acActions
import com.powerfast.downloads.r1ac.R1acFileOps
import com.powerfast.downloads.r1ac.R1acStore
import com.powerfast.downloads.r1ac.SettingsCodec
import com.powerfast.downloads.r1ac.SiteProfile
import com.powerfast.downloads.r1ac.SiteProfiles
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.security.MessageDigest

// ---------------------------------------------------------------- appearance (FR-232…FR-236)

@Composable
internal fun AppearancePage(dark: Boolean, onBack: () -> Unit, onTranslate: () -> Unit) {
    val context = LocalContext.current
    val prefs = r1acPrefs()
    val individual = prefs.getBoolean(K.INDIVIDUAL, false)
    var picking by remember { mutableStateOf<String?>(null) }
    val scheme = MaterialTheme.colorScheme
    R1acPage(stringResource(R.string.r1ac_sec_appearance), onBack) {
        SectionTitle(stringResource(R.string.r1ac_a_group_language))
        PrefChoice(
            K.NUMERALS, Numerals.WESTERN, stringResource(R.string.r1ac_a_numerals),
            listOf(
                Numerals.WESTERN to stringResource(R.string.r1ac_a_numerals_western),
                Numerals.ARABIC_INDIC to stringResource(R.string.r1ac_a_numerals_arabic),
                Numerals.PERSIAN to stringResource(R.string.r1ac_a_numerals_persian),
            ),
            note = stringResource(R.string.r1ac_a_numerals_note, Fmt.bytes(1_288_490_189)),
        )
        NavRow(stringResource(R.string.r1ac_a_translate), note = stringResource(R.string.r1ac_a_translate_note), onClick = onTranslate)
        HorizontalDivider()

        SectionTitle(stringResource(R.string.r1ac_a_group_theme))
        SwitchRow(stringResource(R.string.r1ac_a_dark_now), dark, supporting = stringResource(R.string.r1ac_a_dark_now_note)) { on ->
            kotlinx.coroutines.CoroutineScope(Dispatchers.Default).launch { runCatching { AppGraph.api.updateSettings { it.copy(theme = if (on) "dark" else "light") } } }
        }
        PrefSwitch(K.COLOURED_ICONS, true, stringResource(R.string.r1ac_a_coloured_icons), stringResource(R.string.r1ac_a_coloured_icons_note))
        HorizontalDivider()

        SectionTitle(stringResource(R.string.r1ac_a_group_colours))
        PrefSwitch(K.INDIVIDUAL, false, stringResource(R.string.r1ac_a_individual), stringResource(R.string.r1ac_a_individual_note))
        if (individual) {
            ColourRow(K.ACCENT, stringResource(R.string.r1ac_a_accent)) { picking = K.ACCENT }
            ColourRow(K.TOOLBAR, stringResource(R.string.r1ac_a_toolbar)) { picking = K.TOOLBAR }
            ColourRow(K.TOOLBAR_TEXT, stringResource(R.string.r1ac_a_toolbar_text)) { picking = K.TOOLBAR_TEXT }
            ColourRow(K.BACKGROUND, stringResource(R.string.r1ac_a_background)) { picking = K.BACKGROUND }
            NavRow(stringResource(R.string.r1ac_a_reset_colours)) {
                prefs.edit().remove(K.ACCENT).remove(K.TOOLBAR).remove(K.TOOLBAR_TEXT).remove(K.BACKGROUND).apply()
            }
        }
        HorizontalDivider()

        SectionTitle(stringResource(R.string.r1ac_a_menu))
        PrefSwitch(K.MENU_TORRENTS, true, stringResource(R.string.nav_torrents), stringResource(R.string.r1ac_a_menu_note))
        PrefSwitch(K.MENU_BROWSER, true, stringResource(R.string.nav_browser))
        PrefSwitch(K.HIDE_SIDE_MENU, false, stringResource(R.string.r1ac_a_hide_side_menu), stringResource(R.string.r1ac_a_hide_side_menu_note))
    }
    picking?.let { key ->
        val surface = scheme.surface.toArgb()
        val toolbar = if (prefs.contains(K.TOOLBAR)) Contrast.over(prefs.getInt(K.TOOLBAR, 0), surface) else surface
        // The colour each choice is read against (FR-233: under 4.5:1 a warning shows).
        val (initial, against, foreground) = when (key) {
            K.ACCENT -> Triple(scheme.primary.toArgb(), surface, true)
            K.TOOLBAR -> Triple(surface, if (prefs.contains(K.TOOLBAR_TEXT)) prefs.getInt(K.TOOLBAR_TEXT, 0) else null, false)
            K.TOOLBAR_TEXT -> Triple(scheme.onSurface.toArgb(), toolbar, true)
            else -> Triple(scheme.background.toArgb(), null, false)
        }
        ColorPickerDialog(
            title = stringResource(R.string.r1ac_a_pick),
            initial = if (prefs.contains(key)) prefs.getInt(key, initial) else initial,
            against = against,
            foreground = foreground,
            allowAlpha = key == K.TOOLBAR,
            onPick = { c -> if (c == null) prefs.edit().remove(key).apply() else prefs.edit().putInt(key, c).apply() },
            onDismiss = { picking = null },
        )
    }
}

@Composable
private fun ColourRow(key: String, title: String, onClick: () -> Unit) {
    val prefs = r1acPrefs()
    NavRow(title, value = if (prefs.contains(key)) Contrast.toHex(prefs.getInt(key, 0)) else stringResource(R.string.r1ac_color_default), ltrValue = true, onClick = onClick)
}

/** C-0235: the community translation workflow (docs/TRANSLATING.md), shown in the app. */
@Composable
internal fun TranslatePage(onBack: () -> Unit) {
    R1acPage(stringResource(R.string.r1ac_a_translate), onBack) { BodyNote(stringResource(R.string.r1ac_a_translate_body)) }
}

// ---------------------------------------------------------------- storage (FR-242…FR-246)

@Composable
internal fun StoragePage(onBack: () -> Unit, onCategories: () -> Unit, onFiles: () -> Unit, onTorrentSettings: () -> Unit) {
    val context = LocalContext.current
    val prefs = r1acPrefs()
    val scope = rememberCoroutineScope()
    var picker by remember { mutableStateOf(false) }
    val default = remember(R1acLive.tick) { R1acStore.defaultFolder(context) } ?: FolderRef.DEFAULT
    val free = remember(default) { R1acFileOps.freeBytes(context, default) }
    val sd = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) scope.launch { Folders2.setDefault(context.applicationContext, AppGraph.api, FolderUi.fromTree(context, uri)) }
    }
    R1acPage(stringResource(R.string.r1ac_sec_storage), onBack) {
        SectionTitle(stringResource(R.string.r1ac_storage_group_folders))
        NavRow(
            stringResource(R.string.r1ac_storage_default),
            value = Fmt.isolate(default.label),
            note = free?.let { stringResource(R.string.r1ac_storage_free, Fmt.bytes(it)) },
            ltrValue = true,
        ) { picker = true }
        NavRow(stringResource(R.string.r1ac_storage_sd), note = stringResource(R.string.r1ac_storage_sd_note)) {
            if (!FolderUi.hasSdCard(context)) Platform.toast(context, context.getString(R.string.r1ac_folder_no_sd))
            runCatching { sd.launch(FolderUi.sdCardInitialUri(context)) }
        }
        NavRow(stringResource(R.string.r1ac_storage_reset_default), note = stringResource(R.string.r1ac_storage_reset_default_note)) {
            scope.launch { Folders2.setDefault(context.applicationContext, AppGraph.api, null) }
        }
        NavRow(stringResource(R.string.r1ac_storage_torrent), note = stringResource(R.string.r1ac_storage_torrent_note), onClick = onTorrentSettings)
        HorizontalDivider()

        SectionTitle(stringResource(R.string.r1ac_sec_categories))
        PrefSwitch(R1acStore.K_CATALOGUING, false, stringResource(R.string.r1ac_storage_cataloguing), stringResource(R.string.r1ac_storage_cataloguing_note))
        NavRow(stringResource(R.string.r1ac_sec_categories), note = stringResource(R.string.r1ac_sec_categories_note), onClick = onCategories)
        HorizontalDivider()

        SectionTitle(stringResource(R.string.r1ac_storage_group_list))
        PrefChoice(
            R1acStore.K_MISSING_POLICY, "mark", stringResource(R.string.r1ac_storage_missing),
            listOf("mark" to stringResource(R.string.r1ac_storage_missing_mark), "remove" to stringResource(R.string.r1ac_storage_missing_remove)),
            note = stringResource(R.string.r1ac_storage_missing_note),
        )
        NavRow(stringResource(R.string.r1ac_storage_check), note = stringResource(R.string.r1ac_storage_check_note), onClick = onFiles)
        PrefStep(
            R1acStore.K_CLEAN_DAYS, 0, stringResource(R.string.r1ac_storage_clean_days), 0..365,
            note = stringResource(R.string.r1ac_storage_clean_note),
            format = { if (it == 0) context.getString(R.string.r1ac_never) else context.getString(R.string.r1ac_days, Fmt.num(it)) },
        )
        if (prefs.getInt(R1acStore.K_CLEAN_DAYS, 0) > 0) {
            PrefSwitch(R1acStore.K_CLEAN_FILES, false, stringResource(R.string.r1ac_storage_clean_files), stringResource(R.string.r1ac_storage_clean_files_note))
        }
    }
    if (picker) {
        FolderPickerDialog(
            initial = default,
            showSaveAsDefault = false,
            onPick = { f, _ -> scope.launch { Folders2.setDefault(context.applicationContext, AppGraph.api, f) } },
            onDismiss = { picker = false },
        )
    }
}

internal fun categoryName(context: Context, c: Category): String = when (c.id) {
    "archives" -> context.getString(R.string.r1ac_cat_archives)
    "programs" -> context.getString(R.string.r1ac_cat_programs)
    "video" -> context.getString(R.string.r1ac_cat_video)
    "music" -> context.getString(R.string.r1ac_cat_music)
    "images" -> context.getString(R.string.r1ac_cat_images)
    "documents" -> context.getString(R.string.r1ac_cat_documents)
    "others" -> context.getString(R.string.r1ac_cat_others)
    else -> c.name
}

/** Categories.dc.html: the built-in list (C-0259), custom categories with extension lists (C-0260). */
@Composable
internal fun CategoriesPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val custom = remember(R1acLive.tick) { R1acStore.customCategories(context) }
    var editing by remember { mutableStateOf<Category?>(null) }
    var deleting by remember { mutableStateOf<Category?>(null) }
    R1acPage(stringResource(R.string.r1ac_sec_categories), onBack) {
        BodyNote(stringResource(R.string.r1ac_cat_intro))
        PrefSwitch(R1acStore.K_CATALOGUING, false, stringResource(R.string.r1ac_storage_cataloguing), stringResource(R.string.r1ac_storage_cataloguing_note))
        SectionTitle(stringResource(R.string.r1ac_cat_custom))
        custom.forEach { c ->
            NavRow(c.name, value = Fmt.isolate(c.extensions.sorted().joinToString(", ") + "  →  " + c.folder), ltrValue = true) { editing = c }
        }
        NavRow(stringResource(R.string.r1ac_cat_add), note = stringResource(R.string.r1ac_cat_add_note)) {
            editing = Category("c" + System.currentTimeMillis(), "", "", emptySet())
        }
        SectionTitle(stringResource(R.string.r1ac_cat_builtin))
        (Categories.builtIn + Categories.others).forEach { c ->
            NavRow(
                categoryName(context, c),
                value = Fmt.isolate((if (c.extensions.isEmpty()) "*" else c.extensions.sorted().take(8).joinToString(", ")) + "  →  " + c.folder),
                ltrValue = true,
                onClick = null,
            )
        }
    }
    editing?.let { c ->
        CategoryDialog(
            c,
            isNew = custom.none { it.id == c.id },
            onSave = { saved -> R1acStore.setCustomCategories(context, custom.filterNot { it.id == saved.id } + saved) },
            onDelete = { deleting = c },
            onDismiss = { editing = null },
        )
    }
    deleting?.let { c ->
        ConfirmDialog(
            id = "deleteCategory",
            title = stringResource(R.string.r1ac_cat_delete),
            text = stringResource(R.string.r1ac_cat_delete_body, Fmt.isolate(c.name)),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = { R1acStore.setCustomCategories(context, custom.filterNot { it.id == c.id }) },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun CategoryDialog(c: Category, isNew: Boolean, onSave: (Category) -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(c.name) }
    var folder by rememberSaveable { mutableStateOf(c.folder) }
    var ext by rememberSaveable { mutableStateOf(c.extensions.sorted().joinToString(", ")) }
    val cleanFolder = Folders.cleanSegment(folder.ifBlank { name })
    val exts = Categories.parseExtensions(ext)
    val valid = name.isNotBlank() && cleanFolder != null && exts.isNotEmpty()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (isNew) R.string.r1ac_cat_add else R.string.r1ac_cat_edit), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.r1ac_cat_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(folder, { folder = it }, label = { Text(stringResource(R.string.r1ac_cat_folder)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    ext, { ext = it },
                    label = { Text(stringResource(R.string.r1ac_cat_extensions)) },
                    placeholder = { Text("srt, ass, vtt") },
                    isError = exts.isEmpty(),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.r1ac_cat_edit_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { onSave(Category(c.id, name.trim(), cleanFolder ?: "Others", exts)); onDismiss() }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            Row {
                if (!isNew) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
}

/** Finished downloads whose file is gone (C-0302). Other screens may read [ids] to mark those rows. */
object R1acMissing {
    var ids by mutableStateOf<Set<Long>>(emptySet())
        private set

    /** Checks every finished download; with the "remove" setting the entries leave the list (files are already gone). */
    suspend fun refresh(context: Context): Set<Long> {
        val missing = runCatching { R1acFileOps.missingFiles(context) }.getOrDefault(emptySet())
        if (missing.isNotEmpty() && R1acStore.prefs(context).getString(R1acStore.K_MISSING_POLICY, "mark") == "remove") {
            R1acFileOps.removeEntries(context, missing)
            withContext(Dispatchers.Main) { ids = emptySet() }
            return emptySet()
        }
        withContext(Dispatchers.Main) { ids = missing }
        return missing
    }
}

@Composable
internal fun FilesPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checked by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf<List<DownloadItem>>(emptyList()) }
    var confirm by remember { mutableStateOf(false) }
    var run by remember { mutableIntStateOf(0) }
    LaunchedEffect(run) {
        checked = false
        val missing = R1acMissing.refresh(context.applicationContext)
        items = runCatching { AppGraph.api.downloads.first() }.getOrDefault(emptyList()).filter { it.id in missing }
        checked = true
    }
    R1acPage(stringResource(R.string.r1ac_storage_check), onBack) {
        when {
            !checked -> BodyNote(stringResource(R.string.r1ac_files_checking))
            items.isEmpty() -> BodyNote(stringResource(R.string.r1ac_files_none))
            else -> {
                BodyNote(stringResource(R.string.r1ac_files_found, Fmt.num(items.size)))
                items.forEach { NavRow(Fmt.isolate(it.fileName), value = stringResource(R.string.r1ac_files_missing), note = Fmt.isolate(it.destinationLabel), icon = Icons.Filled.ErrorOutline, onClick = null) }
                NavRow(stringResource(R.string.r1ac_files_remove), note = stringResource(R.string.r1ac_files_remove_note)) { confirm = true }
            }
        }
        NavRow(stringResource(R.string.r1ac_files_again)) { run++ }
    }
    if (confirm) {
        ConfirmDialog(
            id = "removeMissing",
            title = stringResource(R.string.r1ac_files_remove),
            text = stringResource(R.string.r1ac_files_remove_body, Fmt.num(items.size)),
            confirmLabel = stringResource(R.string.r1ac_files_remove_confirm),
            onConfirm = { scope.launch { R1acFileOps.removeEntries(context.applicationContext, items.map { it.id }); run++ } },
            onDismiss = { confirm = false },
        )
    }
}

// ---------------------------------------------------------------- behaviour (FR-259…FR-262)

@Composable
internal fun BehaviourPage(onBack: () -> Unit) {
    val context = LocalContext.current
    R1acPage(stringResource(R.string.r1ac_sec_behaviour), onBack) {
        SectionTitle(stringResource(R.string.r1ac_b_group_start))
        PrefSwitch(R1acStore.K_BOOT, true, stringResource(R.string.r1ac_b_boot), stringResource(R.string.r1ac_b_boot_note))
        PrefSwitch(K.AUTO_START, true, stringResource(R.string.r1ac_b_auto_start), stringResource(R.string.r1ac_b_auto_start_note))
        PrefSwitch(K.ADD_TOP, false, stringResource(R.string.r1ac_b_add_top), stringResource(R.string.r1ac_b_add_top_note))
        HorizontalDivider()
        SectionTitle(stringResource(R.string.r1ac_b_group_running))
        PrefSwitch(K.KEEP_SCREEN_ON, false, stringResource(R.string.r1ac_b_keep_screen), stringResource(R.string.r1ac_b_keep_screen_note))
        PrefSwitch(K.AUTO_OPEN, false, stringResource(R.string.r1ac_b_auto_open), stringResource(R.string.r1ac_b_auto_open_note))
        PrefSwitch(K.CLEARTEXT, true, stringResource(R.string.r1ac_b_cleartext), stringResource(R.string.r1ac_b_cleartext_note))
        HorizontalDivider()
        SectionTitle(stringResource(R.string.r1ac_b_group_exit))
        PrefSwitch(K.EXIT_STOPS, true, stringResource(R.string.r1ac_b_exit_stops), stringResource(R.string.r1ac_b_exit_stops_note))
        PrefSwitch(K.EXIT_ON_DONE, false, stringResource(R.string.r1ac_b_exit_on_done), stringResource(R.string.r1ac_b_exit_on_done_note))
        PrefSwitch(R1acStore.K_CLEAR_ON_EXIT, false, stringResource(R.string.r1ac_n_clear_on_exit), stringResource(R.string.r1ac_n_clear_on_exit_note))
        NavRow(stringResource(R.string.r1ac_b_reset_confirms), note = stringResource(R.string.r1ac_b_reset_confirms_note)) {
            resetConfirmations(context)
            Platform.toast(context, context.getString(R.string.r1ac_done))
        }
        NavRow(stringResource(R.string.r1ac_exit), note = stringResource(R.string.r1ac_exit_note)) { R1acNav.exitRequested = true }
    }
}

// ---------------------------------------------------------------- site manager (C-0336, C-0434)

@Composable
internal fun SitesPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val sites = remember(R1acLive.tick) { R1acStore.siteProfiles(context) }
    var editing by remember { mutableStateOf<SiteProfile?>(null) }
    var isNew by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<SiteProfile?>(null) }
    R1acPage(stringResource(R.string.r1ac_sec_sites), onBack) {
        BodyNote(stringResource(R.string.r1ac_site_intro))
        sites.forEach { s ->
            val parts = listOfNotNull(
                s.connections?.let { stringResource(R.string.r1ac_site_connections_value, Fmt.num(it)) },
                s.speedLimitKb?.let { stringResource(R.string.settings_speed_value, Fmt.num(it)) },
                s.folder?.label,
                s.note?.let { stringResource(R.string.r1ac_site_has_note) },
            )
            NavRow(Fmt.isolate(s.pattern), value = parts.joinToString(" · ").ifEmpty { null }, ltrValue = false) { isNew = false; editing = s }
        }
        NavRow(stringResource(R.string.r1ac_site_add), note = stringResource(R.string.r1ac_site_add_note)) { isNew = true; editing = SiteProfile("") }
    }
    editing?.let { s ->
        SiteDialog(
            s, isNew,
            onSave = { saved -> R1acStore.setSiteProfiles(context, sites.filterNot { it.pattern == saved.pattern || it.pattern == s.pattern } + saved) },
            onDelete = { deleting = s },
            onDismiss = { editing = null },
        )
    }
    deleting?.let { s ->
        ConfirmDialog(
            id = "deleteSite",
            title = stringResource(R.string.r1ac_site_delete),
            text = stringResource(R.string.r1ac_site_delete_body, Fmt.isolate(s.pattern)),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = { R1acStore.setSiteProfiles(context, sites.filterNot { it.pattern == s.pattern }) },
            onDismiss = { deleting = null },
        )
    }
}

@Composable
private fun SiteDialog(s: SiteProfile, isNew: Boolean, onSave: (SiteProfile) -> Unit, onDelete: () -> Unit, onDismiss: () -> Unit) {
    var pattern by rememberSaveable { mutableStateOf(s.pattern) }
    var prefix by rememberSaveable { mutableStateOf(s.namePrefix.orEmpty()) }
    val prefixOk = SiteProfiles.validPrefix(prefix)
    var connections by rememberSaveable { mutableStateOf(s.connections?.toString() ?: "") }
    var limit by rememberSaveable { mutableStateOf(s.speedLimitKb?.toString() ?: "") }
    var ua by rememberSaveable { mutableStateOf(s.userAgent ?: "") }
    var referer by rememberSaveable { mutableStateOf(s.referer ?: "") }
    var note by rememberSaveable { mutableStateOf(s.note ?: "") }
    var paused by rememberSaveable { mutableStateOf(s.startPaused == true) }
    var folder by remember { mutableStateOf(s.folder) }
    var picker by remember { mutableStateOf(false) }
    val cleanPattern = SiteProfiles.normalisePattern(pattern)
    val headersOk = SiteProfiles.headerSafe(ua) && SiteProfiles.headerSafe(referer)
    val ltr = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (isNew) R.string.r1ac_site_add else R.string.r1ac_site_edit), modifier = Modifier.semantics { heading() }) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(pattern, { pattern = it }, label = { Text(stringResource(R.string.r1ac_site_host)) }, placeholder = { Text("example.com") }, singleLine = true, isError = cleanPattern == null, textStyle = ltr, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    prefix, { prefix = it },
                    label = { Text(stringResource(R.string.r1ac_site_prefix)) },
                    supportingText = { Text(stringResource(if (prefixOk) R.string.r1ac_site_prefix_hint else R.string.r1ac_site_prefix_error)) },
                    singleLine = true,
                    isError = !prefixOk,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(connections, { v -> connections = v.filter { it.isDigit() }.take(2) }, label = { Text(stringResource(R.string.r1ac_site_connections)) }, singleLine = true, textStyle = ltr, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(limit, { v -> limit = v.filter { it.isDigit() }.take(7) }, label = { Text(stringResource(R.string.r1ac_site_limit)) }, singleLine = true, textStyle = ltr, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(referer, { referer = it }, label = { Text("Referer") }, singleLine = true, textStyle = ltr, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(ua, { ua = it }, label = { Text("User-Agent") }, singleLine = true, textStyle = ltr, modifier = Modifier.fillMaxWidth())
                NavRow(stringResource(R.string.r1ac_site_folder), value = Fmt.isolate(folder?.label ?: stringResource(R.string.r1ac_site_folder_default)), ltrValue = true) { picker = true }
                SwitchRow(stringResource(R.string.add_start_paused), paused) { paused = it }
                OutlinedTextField(note, { note = it.take(500) }, label = { Text(stringResource(R.string.r1ac_site_note)) }, supportingText = { Text(stringResource(R.string.r1ac_site_note_hint)) }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(enabled = cleanPattern != null && headersOk && prefixOk, onClick = {
                onSave(
                    SiteProfile(
                        pattern = cleanPattern ?: return@TextButton,
                        namePrefix = prefix.trim().ifEmpty { null },
                        connections = connections.toIntOrNull()?.coerceIn(1, 16),
                        speedLimitKb = limit.toLongOrNull()?.takeIf { it > 0 },
                        userAgent = ua.trim().ifEmpty { null },
                        referer = referer.trim().ifEmpty { null },
                        folder = folder,
                        startPaused = if (paused) true else null,
                        note = note.trim().ifEmpty { null },
                    ),
                )
                onDismiss()
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = {
            Row {
                if (!isNew) TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
            }
        },
    )
    if (picker) {
        FolderPickerDialog(initial = folder, showSaveAsDefault = false, onPick = { f, _ -> folder = f }, onDismiss = { picker = false })
    }
}

// ---------------------------------------------------------------- connection-type profiles (C-0339)

@Composable
internal fun ProfilesPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = r1acPrefs()
    val scope = rememberCoroutineScope()
    val on = prefs.getBoolean(K.CONN_PROFILES, false)
    val reapply: (Int) -> Unit = { scope.launch { ConnectionProfiles.reapply(context.applicationContext, AppGraph.api) } }
    R1acPage(stringResource(R.string.r1ac_sec_profiles), onBack) {
        PrefSwitch(K.CONN_PROFILES, false, stringResource(R.string.r1ac_prof_on), stringResource(R.string.r1ac_prof_on_note)) { reapply(0) }
        if (on) {
            BodyNote(stringResource(R.string.r1ac_prof_now, stringResource(if (ConnectionProfiles.currentType(context) == ConnectionProfiles.MOBILE) R.string.r1ac_prof_mobile else R.string.r1ac_prof_wifi)))
            for ((type, title) in listOf(ConnectionProfiles.WIFI to R.string.r1ac_prof_wifi, ConnectionProfiles.MOBILE to R.string.r1ac_prof_mobile)) {
                val d = ConnectionProfiles.read(context, type)
                SectionTitle(stringResource(title))
                PrefStep(K.profile(type, "parallel"), d.maxParallel, stringResource(R.string.settings_parallel), 1..10, onChanged = reapply)
                PrefStep(K.profile(type, "connections"), d.connections, stringResource(R.string.settings_connections), 1..16, onChanged = reapply)
                PrefStep(
                    K.profile(type, "limitKb"), d.speedLimitKb.toInt(), stringResource(R.string.settings_speed_limit), 0..102_400, step = 256,
                    format = { if (it == 0) context.getString(R.string.settings_speed_unlimited) else context.getString(R.string.settings_speed_value, Fmt.num(it)) },
                    onChanged = reapply,
                )
            }
        }
    }
}

// ---------------------------------------------------------------- widget and tiles (C-0199, C-0200)

@Composable
internal fun WidgetPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val refresh: () -> Unit = { com.powerfast.downloader.r1ac.widget.DownloadsWidget.refresh(context.applicationContext) }
    val actions = com.powerfast.downloader.r1ac.widget.TileAction.entries.map { it.code to stringResource(it.label) }
    R1acPage(stringResource(R.string.r1ac_sec_widget), onBack) {
        SectionTitle(stringResource(R.string.r1ac_w_group_widget))
        BodyNote(stringResource(R.string.r1ac_w_widget_note))
        PrefSwitch(K.WIDGET_DARK, false, stringResource(R.string.r1ac_w_dark)) { refresh() }
        PrefStep(K.WIDGET_ALPHA, 0, stringResource(R.string.r1ac_w_alpha), 0..100, step = 10, format = { Fmt.num(it) + "%" }) { refresh() }
        PrefSwitch(K.WIDGET_STATS, true, stringResource(R.string.r1ac_w_stats), stringResource(R.string.r1ac_w_stats_note)) { refresh() }
        HorizontalDivider()
        SectionTitle(stringResource(R.string.r1ac_w_group_tiles))
        BodyNote(stringResource(R.string.r1ac_w_tiles_note))
        PrefChoice(K.tile(1), com.powerfast.downloader.r1ac.widget.TileAction.TOGGLE.code, stringResource(R.string.r1ac_w_tile1), actions) { com.powerfast.downloader.r1ac.widget.Tiles.requestUpdate(context) }
        PrefChoice(K.tile(2), com.powerfast.downloader.r1ac.widget.TileAction.ADD.code, stringResource(R.string.r1ac_w_tile2), actions) { com.powerfast.downloader.r1ac.widget.Tiles.requestUpdate(context) }
    }
}

// ---------------------------------------------------------------- backup, reset (FR-258, C-0357, C-0358)

@Composable
internal fun BackupPage(vm: SettingsViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var reset by remember { mutableStateOf(false) }
    var clear by remember { mutableStateOf(false) }
    fun done(text: String) = Platform.toast(context, text)
    fun failed(e: Throwable) = Platform.toast(context, context.getString(R.string.more_failed, e.message ?: e.javaClass.simpleName))

    fun export(uri: Uri, withQueue: Boolean) {
        scope.launch {
            runCatching {
                val settings = AppGraph.api.settings.first()
                val queue = if (withQueue) AppGraph.api.exportJson() else null
                val text = SettingsCodec.encode(settings, R1acStore.exportMap(context), queue, System.currentTimeMillis(), BuildConfig.VERSION_NAME)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) } ?: error("cannot write the file")
                }
            }.onSuccess { done(context.getString(R.string.more_export_done)) }.onFailure(::failed)
        }
    }
    val exportSettings = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> if (uri != null) export(uri, false) }
    val exportAll = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> if (uri != null) export(uri, true) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val bytes = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("cannot read the file") }
                    require(bytes.size <= SettingsViewModel.MAX_IMPORT_BYTES) { "file is larger than 8 MB" }
                    val decoded = SettingsCodec.decode(String(bytes, Charsets.UTF_8)) ?: error(context.getString(R.string.r1ac_bk_not_settings))
                    AppGraph.api.updateSettings { SettingsCodec.fromMap(decoded.settings, it) }
                    val restored = R1acStore.importMap(context, decoded.preferences)
                    val language = AppGraph.api.settings.first().language
                    withContext(Dispatchers.Main) { vm.setLanguage(language) }
                    com.powerfast.downloads.r1ac.R1acControl.notificationSettingsChanged(context.applicationContext)
                    val queue = decoded.queueExport?.let { AppGraph.api.importLinks(it) }
                    context.getString(R.string.r1ac_bk_import_done, Fmt.num(decoded.settings.size + restored), Fmt.num(queue?.added ?: 0))
                }.onSuccess { done(it) }.onFailure(::failed)
            }
        }
    }
    R1acPage(stringResource(R.string.r1ac_sec_backup), onBack) {
        BodyNote(stringResource(R.string.r1ac_bk_intro))
        NavRow(stringResource(R.string.r1ac_bk_export_settings), note = stringResource(R.string.r1ac_bk_export_settings_note)) { runCatching { exportSettings.launch("powerfast-settings.json") } }
        NavRow(stringResource(R.string.r1ac_bk_export_all), note = stringResource(R.string.r1ac_bk_export_all_note)) { runCatching { exportAll.launch("powerfast-backup.json") } }
        NavRow(stringResource(R.string.r1ac_bk_import), note = stringResource(R.string.r1ac_bk_import_note)) { runCatching { importer.launch(arrayOf("application/json", "text/plain", "*/*")) } }
        HorizontalDivider()
        NavRow(stringResource(R.string.r1ac_bk_reset), note = stringResource(R.string.r1ac_bk_reset_note)) { reset = true }
        NavRow(stringResource(R.string.r1ac_bk_clear), note = stringResource(R.string.r1ac_bk_clear_note)) { clear = true }
        HorizontalDivider()
        BodyNote(stringResource(R.string.r1ac_bk_system_note))
    }
    if (reset) {
        ConfirmDialog(
            id = null,
            title = stringResource(R.string.r1ac_bk_reset),
            text = stringResource(R.string.r1ac_bk_reset_body),
            confirmLabel = stringResource(R.string.r1ac_bk_reset_confirm),
            onConfirm = {
                scope.launch {
                    runCatching {
                        // C-0358: defaults for every setting; the download list and the saved proxies are not touched.
                        AppGraph.api.updateSettings { Settings(proxy = it.proxy, proxies = it.proxies) }
                        R1acStore.reset(context)
                        withContext(Dispatchers.Main) { vm.setLanguage("system") }
                        com.powerfast.downloads.r1ac.R1acControl.notificationSettingsChanged(context.applicationContext)
                    }.onSuccess { done(context.getString(R.string.r1ac_done)) }.onFailure(::failed)
                }
            },
            onDismiss = { reset = false },
        )
    }
    if (clear) {
        ConfirmDialog(
            id = null,
            title = stringResource(R.string.r1ac_bk_clear),
            text = stringResource(R.string.r1ac_bk_clear_body),
            confirmLabel = stringResource(R.string.r1ac_bk_clear_confirm),
            onConfirm = { runCatching { context.getSystemService(ActivityManager::class.java).clearApplicationUserData() } },
            onDismiss = { clear = false },
        )
    }
}

// ---------------------------------------------------------------- readiness (C-0370, C-0470, C-0471)

private fun makerSteps(): Int {
    val m = Build.MANUFACTURER.lowercase()
    return when {
        m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> R.string.r1ac_r_maker_xiaomi
        m.contains("huawei") || m.contains("honor") -> R.string.r1ac_r_maker_huawei
        m.contains("samsung") -> R.string.r1ac_r_maker_samsung
        m.contains("oppo") || m.contains("realme") || m.contains("oneplus") -> R.string.r1ac_r_maker_oppo
        m.contains("vivo") || m.contains("iqoo") -> R.string.r1ac_r_maker_vivo
        else -> R.string.r1ac_r_maker_other
    }
}

/** Readiness.dc.html: each permission or system setting with its reason, its state and the screen that changes it. */
@Composable
internal fun ReadinessPage(onBack: () -> Unit) {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { tick++ }
    val pm = context.getSystemService(PowerManager::class.java)
    val notificationsOn = remember(tick) { NotificationManagerCompat.from(context).areNotificationsEnabled() }
    val exactOn = remember(tick) { Build.VERSION.SDK_INT < 31 || runCatching { context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms() }.getOrDefault(false) }
    val unrestricted = remember(tick) { runCatching { pm.isIgnoringBatteryOptimizations(context.packageName) }.getOrDefault(false) }
    val saver = remember(tick) { runCatching { pm.isPowerSaveMode }.getOrDefault(false) }
    val storageOk = remember(tick) {
        Build.VERSION.SDK_INT >= 29 || ContextCompat.checkSelfPermission(context, android.Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
    }
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (!granted) Platform.openNotificationSettings(context); tick++ }
    val storagePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }
    fun start(intent: Intent) {
        runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.onFailure { Platform.toast(context, context.getString(R.string.no_app_to_open)) }
    }
    val appDetails = Intent(SystemSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
    val ready = listOf(notificationsOn, exactOn, storageOk, unrestricted, !saver).count { it }
    R1acPage(stringResource(R.string.r1ac_sec_readiness), onBack) {
        BodyNote(stringResource(R.string.r1ac_r_intro, Fmt.num(ready), Fmt.num(5), Fmt.isolate(Build.MANUFACTURER + " " + Build.MODEL)))
        Check(notificationsOn, stringResource(R.string.r1ac_r_notifications), stringResource(R.string.r1ac_r_notifications_why)) {
            if (Build.VERSION.SDK_INT >= 33 && !notificationsOn) notifPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS) else Platform.openNotificationSettings(context)
        }
        Check(exactOn, stringResource(R.string.r1ac_r_alarms), stringResource(R.string.r1ac_r_alarms_why)) {
            if (Build.VERSION.SDK_INT >= 31) start(Intent(SystemSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + context.packageName)))
        }
        Check(storageOk, stringResource(R.string.r1ac_r_storage), stringResource(R.string.r1ac_r_storage_why)) {
            if (Build.VERSION.SDK_INT < 29) storagePermission.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
        Check(unrestricted, stringResource(R.string.r1ac_r_battery), stringResource(R.string.r1ac_r_battery_why)) {
            start(Intent(SystemSettings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
        Check(!saver, stringResource(R.string.r1ac_r_saver), stringResource(R.string.r1ac_r_saver_why)) {
            start(Intent(SystemSettings.ACTION_BATTERY_SAVER_SETTINGS))
        }
        HorizontalDivider()
        SectionTitle(stringResource(R.string.r1ac_r_maker))
        BodyNote(stringResource(makerSteps()))
        NavRow(stringResource(R.string.r1ac_r_open_app_settings)) { start(appDetails) }
    }
}

/** State is given by the icon and by text ("Ready" / "Not ready"), never by colour alone. */
@Composable
private fun Check(ok: Boolean, title: String, why: String, onFix: () -> Unit) {
    NavRow(
        title,
        value = stringResource(if (ok) R.string.r1ac_r_ready else R.string.r1ac_r_not_ready),
        note = why,
        icon = if (ok) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
        iconTint = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        onClick = onFix,
    )
}

// ---------------------------------------------------------------- help (C-0359, ADM-0492)

private val HELP = listOf(
    R.string.r1ac_h_q_install to R.string.r1ac_h_a_install,
    R.string.r1ac_h_q_screen_off to R.string.r1ac_h_a_screen_off,
    R.string.r1ac_h_q_expired to R.string.r1ac_h_a_expired,
    R.string.r1ac_h_q_portal to R.string.r1ac_h_a_portal,
    R.string.r1ac_h_q_night to R.string.r1ac_h_a_night,
    R.string.r1ac_h_q_add to R.string.r1ac_h_a_add,
    R.string.r1ac_h_q_folder to R.string.r1ac_h_a_folder,
    R.string.r1ac_h_q_errors to R.string.r1ac_h_a_errors,
    R.string.r1ac_h_q_torrent to R.string.r1ac_h_a_torrent,
    R.string.r1ac_h_q_access to R.string.r1ac_h_a_access,
    R.string.r1ac_h_q_contact to R.string.r1ac_h_a_contact,
)

/** Help.dc.html: bundled help that works offline, in Arabic and English, with search. */
@Composable
internal fun HelpPage(onBack: () -> Unit) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    var open by rememberSaveable { mutableIntStateOf(-1) }
    R1acPage(stringResource(R.string.r1ac_sec_help), onBack) {
        BodyNote(stringResource(R.string.r1ac_h_offline))
        OutlinedTextField(query, { query = it }, label = { Text(stringResource(R.string.r1ac_h_search)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        val key = Fmt.searchKey(query.trim())
        var shown = 0
        HELP.forEachIndexed { i, (q, a) ->
            val question = stringResource(q)
            val answer = stringResource(a)
            if (key.isNotEmpty() && !Fmt.searchKey(question).contains(key) && !Fmt.searchKey(answer).contains(key)) return@forEachIndexed
            shown++
            NavRow(question, note = if (open == i || key.isNotEmpty()) answer else null) { open = if (open == i) -1 else i }
            HorizontalDivider()
        }
        if (shown == 0) BodyNote(stringResource(R.string.r1ac_search_none))
        NavRow(stringResource(R.string.r1ac_h_report), note = stringResource(R.string.r1ac_h_report_note)) {
            kotlinx.coroutines.CoroutineScope(Dispatchers.Default).launch {
                runCatching { AppGraph.api.diagnosticReport() }.onSuccess { r -> withContext(Dispatchers.Main) { Platform.shareText(context, r) } }
            }
        }
    }
}

// ---------------------------------------------------------------- privacy, policy, about (C-0361, C-0389, C-0511)

internal fun signingFingerprint(context: Context): String? = runCatching {
    val pm = context.packageManager
    @Suppress("DEPRECATION")
    val signatures = if (Build.VERSION.SDK_INT >= 28) {
        pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES).signingInfo?.apkContentsSigners
    } else {
        pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures
    }
    val cert = signatures?.firstOrNull()?.toByteArray() ?: return null
    MessageDigest.getInstance("SHA-256").digest(cert).joinToString(":") { String.format(java.util.Locale.US, "%02X", it) }
}.getOrNull()

@Composable
internal fun PrivacyPage(onBack: () -> Unit, onLicences: () -> Unit) {
    val context = LocalContext.current
    val fingerprint = remember { signingFingerprint(context) }
    R1acPage(stringResource(R.string.r1ac_sec_privacy), onBack) {
        NavRow(stringResource(R.string.settings_version), value = BuildConfig.VERSION_NAME, ltrValue = true, onClick = null)
        NavRow(stringResource(R.string.r1ac_p_fingerprint), value = fingerprint ?: stringResource(R.string.r1ac_p_fingerprint_unknown), note = stringResource(R.string.r1ac_p_fingerprint_note), ltrValue = true) {
            if (fingerprint != null) Platform.copyText(context, "SHA-256", fingerprint)
        }
        NavRow(stringResource(R.string.settings_licences), onClick = onLicences)
        HorizontalDivider()
        SectionTitle(stringResource(R.string.r1ac_p_policy_title))
        BodyNote(stringResource(R.string.r1ac_p_policy_body))
        SectionTitle(stringResource(R.string.r1ac_p_safety_title))
        BodyNote(stringResource(R.string.r1ac_p_safety_body))
        SectionTitle(stringResource(R.string.r1ac_p_store_title))
        BodyNote(stringResource(R.string.r1ac_p_store_body))
    }
}

// ---------------------------------------------------------------- integration (FR-292, FR-293)

@Composable
internal fun IntegrationPage(onBack: () -> Unit) {
    val context = LocalContext.current
    var api by remember { mutableStateOf(false) }
    val role = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    R1acPage(stringResource(R.string.r1ac_sec_integration), onBack) {
        PrefSwitch(R1acStore.K_EXTERNAL_CONTROL, false, stringResource(R.string.r1ac_i_external), stringResource(R.string.r1ac_i_external_note))
        NavRow(stringResource(R.string.r1ac_i_api), note = stringResource(R.string.r1ac_i_api_note)) { api = true }
        HorizontalDivider()
        NavRow(stringResource(R.string.r1ac_i_browser_role), note = stringResource(R.string.r1ac_i_browser_role_note)) {
            val launched = Build.VERSION.SDK_INT >= 29 && runCatching {
                val rm = context.getSystemService(RoleManager::class.java)
                if (rm.isRoleAvailable(RoleManager.ROLE_BROWSER) && !rm.isRoleHeld(RoleManager.ROLE_BROWSER)) {
                    role.launch(rm.createRequestRoleIntent(RoleManager.ROLE_BROWSER))
                    true
                } else {
                    false
                }
            }.getOrDefault(false)
            if (!launched) {
                runCatching { context.startActivity(Intent(SystemSettings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    .onFailure { Platform.toast(context, context.getString(R.string.no_app_to_open)) }
            }
        }
        NavRow(stringResource(R.string.r1ac_i_browser_remove), note = stringResource(R.string.r1ac_i_browser_remove_note)) {
            runCatching { context.startActivity(Intent(SystemSettings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                .onFailure { Platform.toast(context, context.getString(R.string.no_app_to_open)) }
        }
    }
    if (api) {
        InfoDialog(
            stringResource(R.string.r1ac_i_api),
            stringResource(R.string.r1ac_i_api_body, R1acActions.OPEN_ADD, R1acActions.START_ALL, R1acActions.STOP_ALL, context.packageName),
        ) { api = false }
    }
}

// ---------------------------------------------------------------- updates (C-0473, C-0475 by the :updater team; C-0514 here)

@Composable
internal fun UpdatesPage(onBack: () -> Unit) {
    R1acPage(stringResource(R.string.r1ac_sec_updates), onBack) {
        NavRow(stringResource(R.string.settings_version), value = BuildConfig.VERSION_NAME, ltrValue = true, onClick = null)
        // The updater's own rows: check now, automatic check, Wi-Fi only, update source.
        com.powerfast.downloader.ui.settings.UpdaterSettingsSection()
        HorizontalDivider()
        BodyNote(stringResource(R.string.r1ac_u_fallback))
    }
}
