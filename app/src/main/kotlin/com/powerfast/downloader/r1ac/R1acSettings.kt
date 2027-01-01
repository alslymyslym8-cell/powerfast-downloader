package com.powerfast.downloader.r1ac

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.ChoiceDialog
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.Platform
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog
import com.powerfast.downloader.ui.settings.SettingsScreen
import com.powerfast.downloader.ui.settings.SettingsViewModel
import com.powerfast.downloads.r1ac.NotifyCommand
import com.powerfast.downloads.r1ac.NotifyEvent
import com.powerfast.downloads.r1ac.R1acControl
import com.powerfast.downloads.r1ac.R1acStore
import com.powerfast.downloads.r1ac.ServiceStat
import com.powerfast.downloads.r1ac.TimeWindow

/** Pages of the Team C settings. */
enum class Page {
    HUB, GENERAL, BROWSER, PDF, NOTIFICATIONS, APPEARANCE, STORAGE, CATEGORIES, FILES, BEHAVIOUR, SITES, PROFILES, WIDGET, BACKUP,
    READINESS, HELP, PRIVACY, INTEGRATION, TRANSLATE, UPDATES, MDM, PRIVATE_FOLDER,
}

/** One row of the section map (C-0316). [expert]: hidden in simple mode. [keywords]: string resources searched besides the title. */
private class Section(val page: Page, val title: Int, val note: Int, val icon: ImageVector, val expert: Boolean, val keywords: List<Int>)

private val SECTIONS = listOf(
    Section(Page.GENERAL, R.string.r1ac_sec_general, R.string.r1ac_sec_general_note, Icons.Filled.Download, false,
        listOf(R.string.settings_parallel, R.string.settings_connections, R.string.settings_speed_limit, R.string.settings_auto_retry, R.string.settings_clipboard,
            R.string.settings_network_rule, R.string.settings_proxy, R.string.settings_language, R.string.settings_theme, R.string.settings_dynamic_color,
            R.string.settings_torrent, R.string.settings_browser, R.string.settings_overlay, R.string.more_duplicate)),
    Section(Page.BROWSER, R.string.settings_browser, R.string.settings_browser_note, Icons.Filled.Language, false,
        listOf(com.powerfast.browser.R.string.set_history, com.powerfast.browser.R.string.set_bottom_address_bar,
            com.powerfast.browser.R.string.adblock_title, com.powerfast.browser.R.string.site_permissions)),
    Section(Page.PRIVATE_FOLDER, R.string.private_title, R.string.private_sec_note, Icons.Filled.Lock, false, emptyList()),
    Section(Page.PDF, R.string.images_pdf, R.string.images_pdf_note, Icons.Filled.Folder, false, emptyList()),
    Section(Page.STORAGE, R.string.r1ac_sec_storage, R.string.r1ac_sec_storage_note, Icons.Filled.Folder, false,
        listOf(R.string.r1ac_storage_default, R.string.r1ac_storage_sd, R.string.r1ac_storage_cataloguing, R.string.r1ac_storage_clean_days, R.string.r1ac_storage_missing)),
    Section(Page.CATEGORIES, R.string.r1ac_sec_categories, R.string.r1ac_sec_categories_note, Icons.Filled.Category, true,
        listOf(R.string.r1ac_cat_add, R.string.r1ac_storage_cataloguing)),
    Section(Page.NOTIFICATIONS, R.string.r1ac_sec_notifications, R.string.r1ac_sec_notifications_note, Icons.Filled.Notifications, false,
        listOf(R.string.r1ac_n_priority, R.string.r1ac_n_lock, R.string.r1ac_n_commands, R.string.r1ac_n_command_names, R.string.r1ac_n_stats, R.string.r1ac_n_progress,
            R.string.r1ac_n_sound, R.string.r1ac_n_vibrate, R.string.r1ac_n_vibrate_ms, R.string.r1ac_n_stream, R.string.r1ac_n_quiet, R.string.r1ac_n_clear_on_exit)),
    Section(Page.APPEARANCE, R.string.r1ac_sec_appearance, R.string.r1ac_sec_appearance_note, Icons.Filled.Palette, false,
        listOf(R.string.r1ac_a_numerals, R.string.r1ac_a_individual, R.string.r1ac_a_accent, R.string.r1ac_a_toolbar, R.string.r1ac_a_toolbar_text, R.string.r1ac_a_background,
            R.string.r1ac_a_coloured_icons, R.string.r1ac_a_menu, R.string.r1ac_a_hide_side_menu, R.string.r1ac_a_dark_now)),
    Section(Page.BEHAVIOUR, R.string.r1ac_sec_behaviour, R.string.r1ac_sec_behaviour_note, Icons.Filled.Tune, false,
        listOf(R.string.r1ac_b_boot, R.string.r1ac_b_auto_start, R.string.r1ac_b_add_top, R.string.r1ac_b_keep_screen, R.string.r1ac_b_auto_open, R.string.r1ac_b_exit_stops,
            R.string.r1ac_b_exit_on_done, R.string.r1ac_b_cleartext, R.string.r1ac_b_reset_confirms)),
    Section(Page.SITES, R.string.r1ac_sec_sites, R.string.r1ac_sec_sites_note, Icons.Filled.Language, true, listOf(R.string.r1ac_site_add, R.string.r1ac_site_note)),
    Section(Page.PROFILES, R.string.r1ac_sec_profiles, R.string.r1ac_sec_profiles_note, Icons.Filled.Speed, true, listOf(R.string.r1ac_prof_wifi, R.string.r1ac_prof_mobile)),
    Section(Page.WIDGET, R.string.r1ac_sec_widget, R.string.r1ac_sec_widget_note, Icons.Filled.Widgets, true,
        listOf(R.string.r1ac_w_dark, R.string.r1ac_w_alpha, R.string.r1ac_w_stats, R.string.r1ac_w_tile1, R.string.r1ac_w_tile2)),
    Section(Page.INTEGRATION, R.string.r1ac_sec_integration, R.string.r1ac_sec_integration_note, Icons.Filled.Extension, true,
        listOf(R.string.r1ac_i_external, R.string.r1ac_i_browser_role, R.string.r1ac_i_api)),
    Section(Page.BACKUP, R.string.r1ac_sec_backup, R.string.r1ac_sec_backup_note, Icons.Filled.Backup, false,
        listOf(R.string.r1ac_bk_export_settings, R.string.r1ac_bk_export_all, R.string.r1ac_bk_import, R.string.r1ac_bk_reset, R.string.r1ac_bk_clear)),
    Section(Page.READINESS, R.string.r1ac_sec_readiness, R.string.r1ac_sec_readiness_note, Icons.Filled.VerifiedUser, false,
        listOf(R.string.r1ac_r_battery, R.string.r1ac_r_saver, R.string.r1ac_r_maker, R.string.r1ac_r_notifications, R.string.r1ac_r_alarms)),
    Section(Page.MDM, com.powerfast.mdmui.R.string.mdm_title, com.powerfast.mdmui.R.string.mdm_sec_note, Icons.Filled.Download, false,
        listOf(com.powerfast.mdmui.R.string.mdm_engine_switch, com.powerfast.mdmui.R.string.mdm_tab_video, com.powerfast.mdmui.R.string.mdm_tab_devices)),
    Section(Page.HELP, R.string.r1ac_sec_help, R.string.r1ac_sec_help_note, Icons.AutoMirrored.Filled.HelpOutline, false, emptyList()),
    Section(Page.UPDATES, R.string.r1ac_sec_updates, R.string.r1ac_sec_updates_note, Icons.Filled.SystemUpdate, false, listOf(R.string.updater_check, R.string.updater_source)),
    Section(Page.PRIVACY, R.string.r1ac_sec_privacy, R.string.r1ac_sec_privacy_note, Icons.Filled.PrivacyTip, false,
        listOf(R.string.r1ac_p_policy_title, R.string.r1ac_p_safety_title, R.string.r1ac_p_store_title, R.string.settings_licences)),
)

/**
 * The "More" tab: Settings.dc.html + More.dc.html. A section map with search (C-0316), the simple / advanced
 * switch, the quick dark toggle (C-0210) and Exit (C-0327). Pages keep their own back stack.
 */
@Composable
fun R1acMoreHost(vm: SettingsViewModel, dark: Boolean, onLicences: () -> Unit, onTorrentSettings: () -> Unit, onBrowserSettings: () -> Unit) {
    val stack: SnapshotStateList<Page> = rememberSaveable(
        saver = listSaver<SnapshotStateList<Page>, String>(save = { l -> l.map { it.name } }, restore = { s -> mutableStateListOf(*s.map { Page.valueOf(it) }.toTypedArray()) }),
    ) { mutableStateListOf(Page.HUB) }
    fun open(p: Page) {
        when (p) {
            Page.BROWSER -> onBrowserSettings()
            Page.PRIVATE_FOLDER -> com.powerfast.downloader.vault.PrivateNav.open = true
            else -> stack.add(p)
        }
    }
    val back: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    BackHandler(enabled = stack.size > 1, onBack = back)
    when (stack.last()) {
        Page.HUB, Page.BROWSER, Page.PRIVATE_FOLDER -> Hub(dark, ::open)
        Page.GENERAL -> SettingsScreen(vm, onLicences = onLicences, onTorrentSettings = onTorrentSettings, onBrowserSettings = onBrowserSettings)
        Page.NOTIFICATIONS -> NotificationsPage(back)
        Page.APPEARANCE -> AppearancePage(dark, back) { open(Page.TRANSLATE) }
        Page.PDF -> ImagesPdfPage(back)
        Page.STORAGE -> StoragePage(back, { open(Page.CATEGORIES) }, { open(Page.FILES) }, onTorrentSettings)
        Page.CATEGORIES -> CategoriesPage(back)
        Page.FILES -> FilesPage(back)
        Page.BEHAVIOUR -> BehaviourPage(back)
        Page.SITES -> SitesPage(back)
        Page.PROFILES -> ProfilesPage(back)
        Page.WIDGET -> WidgetPage(back)
        Page.BACKUP -> BackupPage(vm, back)
        Page.READINESS -> ReadinessPage(back)
        Page.HELP -> HelpPage(back)
        Page.PRIVACY -> PrivacyPage(back, onLicences)
        Page.INTEGRATION -> IntegrationPage(back)
        Page.TRANSLATE -> TranslatePage(back)
        Page.UPDATES -> UpdatesPage(back)
        Page.MDM -> com.powerfast.downloader.integration.MdmPage(back)
    }
}

@Composable
private fun Hub(dark: Boolean, open: (Page) -> Unit) {
    val context = LocalContext.current
    val prefs = r1acPrefs()
    val expert = prefs.getBoolean(K.EXPERT, false)
    var query by rememberSaveable { mutableStateOf("") }
    R1acPage(stringResource(R.string.settings_title), onBack = null, actions = { DarkToggle(dark) }) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.r1ac_search_settings)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
        SwitchRow(
            label = stringResource(R.string.r1ac_expert_mode),
            checked = expert,
            supporting = stringResource(if (expert) R.string.r1ac_expert_on_note else R.string.r1ac_expert_off_note),
        ) { on -> prefs.edit().putBoolean(K.EXPERT, on).apply() }
        HorizontalDivider()
        val key = Fmt.searchKey(query.trim())
        var shown = 0
        SECTIONS.forEachIndexed { index, s ->
            val title = stringResource(s.title)
            if (key.isEmpty()) {
                if (s.expert && !expert) return@forEachIndexed
                shown++
                NavRow(title, note = stringResource(s.note), icon = s.icon, iconTint = R1acAppearance.iconTint(index)) { open(s.page) }
            } else {
                // Search covers every setting, also the advanced ones (nothing is hidden from search).
                val hits = s.keywords.map { context.getString(it) }.filter { Fmt.searchKey(it).contains(key) }
                val titleHit = Fmt.searchKey(title).contains(key) || Fmt.searchKey(stringResource(s.note)).contains(key)
                if (!titleHit && hits.isEmpty()) return@forEachIndexed
                shown++
                NavRow(title, value = hits.take(4).joinToString(" · ").ifEmpty { null }, note = if (hits.isEmpty()) stringResource(s.note) else null, icon = s.icon, iconTint = R1acAppearance.iconTint(index)) { open(s.page) }
            }
        }
        if (shown == 0) BodyNote(stringResource(R.string.r1ac_search_none))
        HorizontalDivider()
        NavRow(stringResource(R.string.r1ac_exit), note = stringResource(R.string.r1ac_exit_note), icon = Icons.AutoMirrored.Filled.ExitToApp, iconTint = R1acAppearance.iconTint(5)) {
            R1acNav.exitRequested = true
        }
    }
}

private fun importanceOptions(context: Context) = listOf(
    4 to context.getString(R.string.r1ac_n_imp_high),
    3 to context.getString(R.string.r1ac_n_imp_default),
    2 to context.getString(R.string.r1ac_n_imp_low),
    1 to context.getString(R.string.r1ac_n_imp_min),
)

private fun lockOptions(context: Context) = listOf(
    0 to context.getString(R.string.r1ac_n_lock_show),
    1 to context.getString(R.string.r1ac_n_lock_private),
    2 to context.getString(R.string.r1ac_n_lock_hide),
)

private fun eventTitle(e: NotifyEvent): Int = when (e) {
    NotifyEvent.FINISHED -> R.string.r1ac_n_ev_finished
    NotifyEvent.FAILED -> R.string.r1ac_n_ev_failed
    NotifyEvent.QUEUED -> R.string.r1ac_n_ev_queued
    NotifyEvent.ALL_DONE -> R.string.r1ac_n_ev_all_done
    NotifyEvent.INTERCEPT -> R.string.r1ac_n_ev_intercept
}

private fun commandTitle(c: NotifyCommand): Int = when (c) {
    NotifyCommand.START_ALL -> R.string.action_start_all
    NotifyCommand.STOP_ALL -> R.string.action_stop_all
    NotifyCommand.ADD -> R.string.action_add_download
    NotifyCommand.SCHEDULER -> R.string.r1ac_n_cmd_scheduler
    NotifyCommand.SETTINGS -> R.string.settings_title
    NotifyCommand.BROWSER -> R.string.nav_browser
    NotifyCommand.EXIT -> R.string.r1ac_exit
}

private fun statTitle(s: ServiceStat): Int = when (s) {
    ServiceStat.PERCENT -> R.string.r1ac_n_stat_percent
    ServiceStat.DOWNLOADED -> R.string.r1ac_n_stat_downloaded
    ServiceStat.SIZE -> R.string.r1ac_n_stat_size
    ServiceStat.SPEED -> R.string.r1ac_n_stat_speed
    ServiceStat.ELAPSED -> R.string.r1ac_n_stat_elapsed
    ServiceStat.LEFT -> R.string.r1ac_n_stat_left
}

/** SettingsNotifications.dc.html: FR-217…FR-220. Every change is applied at once (new channel, old one removed). */
@Composable
private fun NotificationsPage(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = r1acPrefs()
    val cfg = remember(R1acLive.tick) { R1acStore.notifyConfig(context) }
    val changed: () -> Unit = { R1acControl.notificationSettingsChanged(context.applicationContext) }
    var commands by remember { mutableStateOf(false) }
    var stats by remember { mutableStateOf(false) }
    var quiet by remember { mutableStateOf(false) }
    var soundFor by remember { mutableStateOf<NotifyEvent?>(null) }
    var pickFor by remember { mutableStateOf<NotifyEvent?>(null) }

    fun setSound(e: NotifyEvent, value: String) {
        prefs.edit().putString(R1acStore.kEventSound(e), value).apply()
        changed()
    }
    val tonePicker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val e = pickFor
        pickFor = null
        if (e != null && result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri: Uri? = result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            setSound(e, uri?.toString() ?: "none")
        }
    }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val e = pickFor
        pickFor = null
        if (e != null && uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            setSound(e, uri.toString())
        }
    }

    R1acPage(stringResource(R.string.r1ac_sec_notifications), onBack) {
        SectionTitle(stringResource(R.string.r1ac_n_group_service))
        PrefIntChoice(R1acStore.K_IMP_SERVICE, 2, stringResource(R.string.r1ac_n_priority), importanceOptions(context)) { changed() }
        PrefIntChoice(R1acStore.K_LOCK_SERVICE, 0, stringResource(R.string.r1ac_n_lock), lockOptions(context)) { changed() }
        NavRow(stringResource(R.string.r1ac_n_commands), value = cfg.commands.joinToString(" · ") { context.getString(commandTitle(it)) }.ifEmpty { stringResource(R.string.r1ac_none) }) { commands = true }
        PrefSwitch(R1acStore.K_COMMAND_NAMES, true, stringResource(R.string.r1ac_n_command_names), stringResource(R.string.r1ac_n_command_names_note))
        NavRow(stringResource(R.string.r1ac_n_stats), value = cfg.stats.joinToString(" · ") { context.getString(statTitle(it)) }.ifEmpty { stringResource(R.string.r1ac_none) }) { stats = true }
        HorizontalDivider()

        SectionTitle(stringResource(R.string.r1ac_n_group_downloads))
        PrefSwitch(R1acStore.K_PROGRESS, true, stringResource(R.string.r1ac_n_progress), stringResource(R.string.r1ac_n_progress_note))
        PrefIntChoice(R1acStore.K_IMP_TASK, 2, stringResource(R.string.r1ac_n_priority), importanceOptions(context)) { changed() }
        PrefIntChoice(R1acStore.K_LOCK_TASK, 0, stringResource(R.string.r1ac_n_lock), lockOptions(context)) { changed() }
        HorizontalDivider()

        SectionTitle(stringResource(R.string.r1ac_n_group_events))
        PrefIntChoice(R1acStore.K_IMP_EVENT, 3, stringResource(R.string.r1ac_n_event_priority), importanceOptions(context)) { changed() }
        for (e in NotifyEvent.entries) {
            val s = cfg.signal(e)
            val title = stringResource(eventTitle(e))
            PrefSwitch(R1acStore.kEventOn(e), s.enabled, title, stringResource(R.string.r1ac_n_event_note)) { changed() }
            if (s.enabled) {
                Column(Modifier.padding(start = 16.dp)) {
                    NavRow(
                        stringResource(R.string.r1ac_n_sound) + " — " + title,
                        value = when (s.sound) {
                            "default" -> stringResource(R.string.r1ac_n_sound_default)
                            "none" -> stringResource(R.string.r1ac_n_sound_none)
                            else -> soundName(context, s.sound)
                        },
                    ) { soundFor = e }
                    PrefSwitch(R1acStore.kEventVibrate(e), s.vibrate, stringResource(R.string.r1ac_n_vibrate) + " — " + title, enabled = cfg.vibrationMaster) { changed() }
                    if (s.vibrate && cfg.vibrationMaster) {
                        PrefStep(R1acStore.kEventVibrateMs(e), s.vibrateMs, stringResource(R.string.r1ac_n_vibrate_ms), 50..3000, step = 50, format = { stringResourceMs(context, it) }) { changed() }
                    }
                }
            }
        }
        HorizontalDivider()

        SectionTitle(stringResource(R.string.r1ac_n_group_sound))
        PrefSwitch(R1acStore.K_VIBRATION, true, stringResource(R.string.r1ac_n_vibration_master), stringResource(R.string.r1ac_n_vibration_master_note)) { changed() }
        PrefChoice(
            R1acStore.K_STREAM, "notification", stringResource(R.string.r1ac_n_stream),
            listOf(
                "notification" to stringResource(R.string.r1ac_n_stream_notification),
                "music" to stringResource(R.string.r1ac_n_stream_music),
                "alarm" to stringResource(R.string.r1ac_n_stream_alarm),
                "ring" to stringResource(R.string.r1ac_n_stream_ring),
                "system" to stringResource(R.string.r1ac_n_stream_system),
            ),
            note = stringResource(R.string.r1ac_n_stream_note),
        ) { changed() }
        PrefSwitch(R1acStore.K_QUIET_ON, false, stringResource(R.string.r1ac_n_quiet), stringResource(R.string.r1ac_n_quiet_note)) { changed() }
        if (cfg.quietOn) NavRow(stringResource(R.string.r1ac_n_quiet_window), value = Fmt.isolate(R1acLive.digits(cfg.quietWindow)), ltrValue = true) { quiet = true }
        HorizontalDivider()

        PrefSwitch(R1acStore.K_CLEAR_ON_EXIT, false, stringResource(R.string.r1ac_n_clear_on_exit), stringResource(R.string.r1ac_n_clear_on_exit_note))
        NavRow(stringResource(R.string.r1ac_n_system), note = stringResource(R.string.r1ac_n_system_note)) { Platform.openNotificationSettings(context) }
    }

    if (commands) {
        MultiChoiceDialog(
            title = stringResource(R.string.r1ac_n_commands),
            options = NotifyCommand.entries.filter { it != NotifyCommand.SCHEDULER }.map { it to stringResource(commandTitle(it)) },
            selected = cfg.commands,
            max = 3,
            note = stringResource(R.string.r1ac_n_commands_note),
            onConfirm = { R1acStore.setCommands(context, it) },
            onDismiss = { commands = false },
        )
    }
    if (stats) {
        MultiChoiceDialog(
            title = stringResource(R.string.r1ac_n_stats),
            options = ServiceStat.entries.map { it to stringResource(statTitle(it)) },
            selected = cfg.stats,
            onConfirm = { picked -> R1acStore.setStats(context, ServiceStat.entries.filter { it in picked }) },
            onDismiss = { stats = false },
        )
    }
    if (quiet) {
        TextInputDialog(
            title = stringResource(R.string.r1ac_n_quiet_window),
            initial = cfg.quietWindow,
            label = "HH:MM-HH:MM",
            ltr = true,
            validate = { v -> if (TimeWindow.valid(v)) null else context.getString(R.string.r1ac_n_quiet_invalid) },
            onConfirm = { v -> prefs.edit().putString(R1acStore.K_QUIET_WINDOW, v.trim()).apply(); changed() },
            onDismiss = { quiet = false },
        )
    }
    soundFor?.let { e ->
        ChoiceDialog(
            title = stringResource(R.string.r1ac_n_sound),
            options = listOf(
                "default" to stringResource(R.string.r1ac_n_sound_default),
                "none" to stringResource(R.string.r1ac_n_sound_none),
                "tone" to stringResource(R.string.r1ac_n_sound_tone),
                "file" to stringResource(R.string.r1ac_n_sound_file),
            ),
            selected = cfg.signal(e).sound.let { if (it == "default" || it == "none") it else "" },
            onSelect = { choice ->
                when (choice) {
                    "default", "none" -> setSound(e, choice)
                    "tone" -> {
                        pickFor = e
                        val i = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, false)
                        runCatching { tonePicker.launch(i) }.onFailure { Platform.toast(context, context.getString(R.string.no_app_to_open)) }
                    }
                    "file" -> {
                        pickFor = e
                        runCatching { filePicker.launch(arrayOf("audio/*")) }.onFailure { Platform.toast(context, context.getString(R.string.no_app_to_open)) }
                    }
                }
            },
            onDismiss = { soundFor = null },
        )
    }
}

private fun stringResourceMs(context: Context, ms: Int): String = context.getString(R.string.r1ac_ms, Fmt.num(ms))

private fun soundName(context: Context, uri: String): String = runCatching {
    RingtoneManager.getRingtone(context, Uri.parse(uri))?.getTitle(context)
}.getOrNull() ?: context.getString(R.string.r1ac_n_sound_custom)
