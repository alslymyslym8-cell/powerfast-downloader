package com.powerfast.downloader.r1ab

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.core.r1ab.HelpSearch
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.currentLocale
import com.powerfast.model.ForensicLine
import kotlinx.coroutines.launch

/** One bundled help topic. [key] is stable so an error screen can open the right paragraph (N-086). */
internal class HelpTopic(val key: String, val title: Int, val body: Int)

internal val HELP_TOPICS = listOf(
    HelpTopic("resume", R.string.r1ab_help_resume_t, R.string.r1ab_help_resume_b),
    HelpTopic("kill", R.string.r1ab_help_kill_t, R.string.r1ab_help_kill_b),
    HelpTopic("wifi", R.string.r1ab_help_wifi_t, R.string.r1ab_help_wifi_b),
    HelpTopic("battery", R.string.r1ab_help_battery_t, R.string.r1ab_help_battery_b),
    HelpTopic("space", R.string.r1ab_help_space_t, R.string.r1ab_help_space_b),
    HelpTopic("portal", R.string.r1ab_help_portal_t, R.string.r1ab_help_portal_b),
    HelpTopic("expired", R.string.r1ab_help_expired_t, R.string.r1ab_help_expired_b),
    HelpTopic("batch", R.string.r1ab_help_batch_t, R.string.r1ab_help_batch_b),
    HelpTopic("folders", R.string.r1ab_help_folders_t, R.string.r1ab_help_folders_b),
    HelpTopic("schedule", R.string.r1ab_help_schedule_t, R.string.r1ab_help_schedule_b),
    HelpTopic("hash", R.string.r1ab_help_hash_t, R.string.r1ab_help_hash_b),
    HelpTopic("proxy", R.string.r1ab_help_proxy_t, R.string.r1ab_help_proxy_b),
    HelpTopic("slow", R.string.r1ab_help_slow_t, R.string.r1ab_help_slow_b),
    HelpTopic("modes", R.string.r1ab_help_modes_t, R.string.r1ab_help_modes_b),
)

/** Bundled help: works offline, searchable (Arabic letters and digits are folded), opens at [initialTopic]. */
@Composable
fun HelpScreen(initialTopic: String?, onBack: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var open by rememberSaveable { mutableStateOf(initialTopic) }
    val topics = HELP_TOPICS.map { Triple(it.key, stringResource(it.title), stringResource(it.body)) }
    val shown = topics.filter { (_, t, b) -> HelpSearch.matches(query, t, b) }

    R1abScaffold(title = stringResource(R.string.r1ab_help_title), onBack = onBack) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(stringResource(R.string.r1ab_help_search)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        if (shown.isEmpty()) {
            Text(stringResource(R.string.r1ab_help_none), modifier = Modifier.padding(top = 16.dp).semantics { liveRegion = LiveRegionMode.Polite })
        }
        shown.forEach { (key, title, body) ->
            val expanded = open == key || (query.isNotBlank() && shown.size == 1)
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = { open = if (open == key) null else key })
                    .padding(vertical = 10.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                if (expanded) Text(body, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 6.dp))
            }
            HorizontalDivider()
        }
    }
}

/** N-008: why the system stopped the app, in plain words, and the survival self-test. */
@Composable
fun ForensicsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val api = remember { R1ab.extras(context) }
    val scope = rememberCoroutineScope()
    var lines by remember { mutableStateOf<List<ForensicLine>?>(null) }
    var reload by remember { mutableIntStateOf(0) }
    LaunchedEffect(reload) { lines = runCatching { api.killReport() }.getOrDefault(emptyList()) }
    val locale = currentLocale()

    R1abScaffold(title = stringResource(R.string.r1ab_forensics_title), onBack = onBack) {
        Note(stringResource(R.string.r1ab_forensics_intro))
        Button(onClick = { scope.launch { runCatching { api.selfTest(120) }; reload++ } }, modifier = Modifier.padding(vertical = 8.dp)) {
            Text(stringResource(R.string.r1ab_selftest_start))
        }
        Note(stringResource(R.string.r1ab_selftest_note))
        SectionTitle(stringResource(R.string.r1ab_forensics_list))
        val list = lines
        if (list != null && list.none { it.code.startsWith("KILLED") || it.code.startsWith("STOPPED") || it.code == "ENDED" }) {
            Text(stringResource(R.string.r1ab_forensics_empty), style = MaterialTheme.typography.bodyMedium)
        }
        list.orEmpty().forEach { l ->
            val text = when (l.code) {
                "SELF_TEST_PASSED" -> stringResource(R.string.r1ab_selftest_passed)
                "SELF_TEST_FAILED" -> stringResource(R.string.r1ab_selftest_failed)
                "SELF_TEST_RUNNING" -> stringResource(R.string.r1ab_selftest_running)
                "KILLED_BY_SYSTEM" -> stringResource(R.string.r1ab_exit_system)
                "STOPPED_BY_USER" -> stringResource(R.string.r1ab_exit_user)
                "NOT_AVAILABLE" -> stringResource(R.string.r1ab_exit_unavailable)
                else -> stringResource(R.string.r1ab_exit_other)
            }
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text(text, style = MaterialTheme.typography.bodyLarge)
                if (l.atMillis > 0) Text(Fmt.dateTime(l.atMillis, locale), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                // The system's own reason text, as recorded (not translated).
                Text(l.detail, style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr), color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (l.code == "KILLED_BY_SYSTEM" || l.code == "SELF_TEST_FAILED") Text(stringResource(R.string.r1ab_exit_fix), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
            }
            HorizontalDivider()
        }
    }
}
