package com.powerfast.downloader.r2b

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.SectionTitle

/** The screens of the R2b tools hub. */
enum class Tool { HUB, GRABBER, PATTERN, PASTE, SAVED, CHECKSUM, FILES, STORAGE, BACKUP, NAMING, SCHEDULE, SPEED, STATS, CAPTURE, PASSWORD, AUTOMATION }

/**
 * "More tools" (Team R2b, R2 Android-market parity): link grabber, pattern batch, clipboard links, saved links,
 * checksum checker, file manager, storage, encrypted backup, name templates,
 * weekly schedule, speed modes, statistics, capture rules, password generator and automation switches.
 * A separate activity so the main navigation is not touched; opened from Settings or with [intent].
 */
class ToolsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        R2b.storeOf(this)
        val start = intent?.getStringExtra(EXTRA_TOOL)?.let { n -> Tool.entries.firstOrNull { it.name == n } } ?: Tool.HUB
        setContent { R2bTheme { ToolsRoot(start) { finish() } } }
    }

    companion object {
        const val EXTRA_TOOL = "tool"
        fun intent(context: Context, tool: Tool = Tool.HUB): Intent = Intent(context, ToolsActivity::class.java).putExtra(EXTRA_TOOL, tool.name)
    }
}

@Composable
private fun ToolsRoot(start: Tool, onExit: () -> Unit) {
    var tool by rememberSaveable { mutableStateOf(start) }
    val back: () -> Unit = { if (tool == Tool.HUB || tool == start && start != Tool.HUB) onExit() else tool = Tool.HUB }
    BackHandler(onBack = back)
    when (tool) {
        Tool.HUB -> Hub(onOpen = { tool = it }, onBack = onExit)
        Tool.GRABBER -> GrabberScreen(back)
        Tool.PATTERN -> PatternScreen(back)
        Tool.PASTE -> PasteLinksScreen(back)
        Tool.SAVED -> SavedLinksScreen(back)
        Tool.CHECKSUM -> ChecksumScreen(back)
        Tool.FILES -> FilesScreen(back)
        Tool.STORAGE -> StorageScreen(back)
        Tool.BACKUP -> BackupScreen(back)
        Tool.NAMING -> NamingScreen(back)
        Tool.SCHEDULE -> ScheduleScreen(back)
        Tool.SPEED -> SpeedScreen(back)
        Tool.STATS -> StatsScreen(back)
        Tool.CAPTURE -> CaptureRulesScreen(back)
        Tool.PASSWORD -> PasswordScreen(back)
        Tool.AUTOMATION -> AutomationScreen(back)
    }
}

@Composable
private fun Hub(onOpen: (Tool) -> Unit, onBack: () -> Unit) {
    R2bScreen(title = stringResource(R.string.r2b_tools_title), onBack = onBack) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            SectionTitle(stringResource(R.string.r2b_group_add))
            R2bRow(stringResource(R.string.r2b_grabber_title), stringResource(R.string.r2b_grabber_sub)) { onOpen(Tool.GRABBER) }
            R2bRow(stringResource(R.string.r2b_pattern_title), stringResource(R.string.r2b_pattern_sub)) { onOpen(Tool.PATTERN) }
            R2bRow(stringResource(R.string.r2b_paste_title), stringResource(R.string.r2b_paste_sub)) { onOpen(Tool.PASTE) }
            R2bRow(stringResource(R.string.r2b_saved_title), stringResource(R.string.r2b_saved_sub)) { onOpen(Tool.SAVED) }
            R2bRow(stringResource(R.string.r2b_capture_title), stringResource(R.string.r2b_capture_sub)) { onOpen(Tool.CAPTURE) }
            HorizontalDivider()
            SectionTitle(stringResource(R.string.r2b_group_files))
            R2bRow(stringResource(R.string.r2b_files_title), stringResource(R.string.r2b_files_sub)) { onOpen(Tool.FILES) }
            R2bRow(stringResource(R.string.r2b_storage_title), stringResource(R.string.r2b_storage_sub)) { onOpen(Tool.STORAGE) }
            R2bRow(stringResource(R.string.r2b_checksum_title), stringResource(R.string.r2b_checksum_sub)) { onOpen(Tool.CHECKSUM) }
            R2bRow(stringResource(R.string.r2b_naming_title), stringResource(R.string.r2b_naming_sub)) { onOpen(Tool.NAMING) }
            HorizontalDivider()
            SectionTitle(stringResource(R.string.r2b_group_control))
            R2bRow(stringResource(R.string.r2b_speed_title), stringResource(R.string.r2b_speed_sub)) { onOpen(Tool.SPEED) }
            R2bRow(stringResource(R.string.r2b_schedule_title), stringResource(R.string.r2b_schedule_sub)) { onOpen(Tool.SCHEDULE) }
            R2bRow(stringResource(R.string.r2b_automation_title), stringResource(R.string.r2b_automation_sub)) { onOpen(Tool.AUTOMATION) }
            HorizontalDivider()
            SectionTitle(stringResource(R.string.r2b_group_data))
            R2bRow(stringResource(R.string.r2b_stats_title), stringResource(R.string.r2b_stats_sub)) { onOpen(Tool.STATS) }
            R2bRow(stringResource(R.string.r2b_backup_title), stringResource(R.string.r2b_backup_sub)) { onOpen(Tool.BACKUP) }
            R2bRow(stringResource(R.string.r2b_password_title), stringResource(R.string.r2b_password_sub)) { onOpen(Tool.PASSWORD) }
        }
    }
}
