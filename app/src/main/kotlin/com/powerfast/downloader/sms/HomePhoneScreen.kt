package com.powerfast.downloader.sms

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.core.unique.TextOrder
import com.powerfast.downloader.R
import com.powerfast.downloader.r1ab.ClickRow
import com.powerfast.downloader.r1ab.Note
import com.powerfast.downloader.r1ab.R1abScaffold
import com.powerfast.downloader.ui.add.SwitchRow
import com.powerfast.downloader.ui.common.ChoiceDialog
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.downloader.ui.common.SectionTitle
import com.powerfast.downloader.ui.common.TextInputDialog

private enum class Ask { NUMBER, WORD, REPLIES, HOME_NUMBER, HOME_WORD }

@Composable
fun HomePhoneScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales.get(0)
    LaunchedEffect(locale) { HomePhone.rememberLanguage(locale.toLanguageTag()) }
    var tick by remember { mutableIntStateOf(0) } // the settings live in HomePhone; a change or a return to the screen reads them again
    LifecycleResumeEffect(Unit) { tick++; onPauseOrDispose { } }
    var ask by rememberSaveable { mutableStateOf<Ask?>(null) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var denied by rememberSaveable { mutableStateOf(false) }
    val events by HomePhone.events.collectAsStateWithLifecycle()

    val on = remember(tick) { HomePhone.enabled && HomePhone.canReceive(context) }
    val numbers = remember(tick) { HomePhone.numbers }
    val word = remember(tick) { if (HomePhone.word.isEmpty()) runCatching { HomePhone.setWord(TextOrder.newWord()) }; HomePhone.word }
    val replies = remember(tick) { HomePhone.replies }
    val sms = remember { HomePhone.hasSms(context) }
    val failed = stringResource(R.string.r1ab_action_failed)
    fun save(block: () -> Unit) { message = runCatching(block).exceptionOrNull()?.let { failed }; tick++ }

    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        denied = !HomePhone.canReceive(context)
        if (!denied) save { HomePhone.setEnabled(true) } else tick++
    }
    val sendPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { denied = !HomePhone.canSend(context); tick++ }

    R1abScaffold(title = stringResource(R.string.hp_title), onBack = onBack) {
        Note(stringResource(R.string.hp_note))
        message?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }

        SectionTitle(stringResource(R.string.hp_home))
        if (!sms) Note(stringResource(R.string.hp_no_sim)) else {
            ClickRow(stringResource(R.string.hp_number_add), supporting = if (numbers.isEmpty()) stringResource(R.string.hp_numbers_none) else null) { ask = Ask.NUMBER }
            numbers.forEach { n -> ClickRow(stringResource(R.string.hp_number_remove), n, ltrValue = true) { save { HomePhone.setNumbers(numbers - n) } } }
            ClickRow(stringResource(R.string.hp_word), word, stringResource(R.string.hp_word_note), ltrValue = true) { ask = Ask.WORD }
            SwitchRow(stringResource(R.string.hp_on), on, enabled = on || (numbers.isNotEmpty() && word.isNotEmpty()), supporting = stringResource(R.string.hp_on_note)) { v ->
                if (!v) save { HomePhone.setEnabled(false) }
                else permissions.launch(if (replies == HomePhone.Replies.NEVER) arrayOf(Manifest.permission.RECEIVE_SMS) else arrayOf(Manifest.permission.RECEIVE_SMS) + HomePhone.sendPermissions)
            }
            if (denied) {
                Text(stringResource(R.string.hp_denied), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 4.dp).semantics { liveRegion = LiveRegionMode.Polite })
                OutlinedButton({ open(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }) { Text(stringResource(R.string.hp_app_info)) }
            }
            ClickRow(stringResource(R.string.hp_replies), stringResource(label(replies)), stringResource(R.string.hp_replies_note)) { ask = Ask.REPLIES }
            if (on && replies != HomePhone.Replies.NEVER && !remember(tick) { HomePhone.canSend(context) }) {
                ClickRow(stringResource(R.string.hp_send_denied)) { sendPermission.launch(HomePhone.sendPermissions) }
            }
            if (on && !remember(tick) { context.getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(context.packageName) }) {
                ClickRow(stringResource(R.string.hp_battery), supporting = stringResource(R.string.hp_battery_note)) { open(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
            }
            SectionTitle(stringResource(R.string.hp_orders))
            Text(stringResource(R.string.hp_orders_list), style = MaterialTheme.typography.bodyMedium)
            Note(stringResource(R.string.hp_limits))
            if (events.isNotEmpty()) {
                SectionTitle(stringResource(R.string.hp_history))
                events.forEach { e -> Text(line(e), style = MaterialTheme.typography.bodyMedium); Note(DateUtils.getRelativeTimeSpanString(e.at).toString()) }
            }
        }

        SectionTitle(stringResource(R.string.hp_out))
        Note(stringResource(R.string.hp_out_note))
        val homeNumber = remember(tick) { HomePhone.homeNumber }
        val homeWord = remember(tick) { HomePhone.homeWord }
        ClickRow(stringResource(R.string.hp_home_number), homeNumber.ifEmpty { null }, ltrValue = true) { ask = Ask.HOME_NUMBER }
        ClickRow(stringResource(R.string.hp_home_word), homeWord.ifEmpty { null }, ltrValue = true) { ask = Ask.HOME_WORD }
        var link by rememberSaveable { mutableStateOf("") }
        OutlinedTextField(link, { link = it }, label = { Text(stringResource(R.string.hp_link)) }, textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), maxLines = 4, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp))
        val noApp = stringResource(R.string.hp_no_app)
        Button({ if (!open(context, Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", homeNumber, null)).putExtra("sms_body", TextOrder.write(homeWord, link)))) message = noApp }, enabled = homeNumber.isNotEmpty() && homeWord.isNotEmpty() && link.isNotBlank()) { Text(stringResource(R.string.hp_write)) }
    }

    val badNumber = stringResource(R.string.hp_number_bad); val badWord = stringResource(R.string.hp_word_bad)
    val checkNumber = { v: String -> if (TextOrder.validNumber(v)) null else badNumber }
    val checkWord = { v: String -> if (TextOrder.validWord(v.trim())) null else badWord }
    when (ask) {
        Ask.NUMBER -> TextInputDialog(stringResource(R.string.hp_number_add), "", stringResource(R.string.hp_number), { v -> save { HomePhone.setNumbers((numbers + v.trim()).distinct()) } }, { ask = null }, ltr = true, validate = checkNumber)
        Ask.WORD -> TextInputDialog(stringResource(R.string.hp_word), word, stringResource(R.string.hp_word), { v -> save { HomePhone.setWord(v) } }, { ask = null }, note = stringResource(R.string.hp_word_note), ltr = true, validate = checkWord)
        Ask.REPLIES -> ChoiceDialog(stringResource(R.string.hp_replies), HomePhone.Replies.entries.map { it to stringResource(label(it)) }, replies, { r -> save { HomePhone.setReplies(r) } }, { ask = null })
        Ask.HOME_NUMBER -> TextInputDialog(stringResource(R.string.hp_home_number), homeValue { HomePhone.homeNumber }, stringResource(R.string.hp_number), { v -> save { HomePhone.setHome(v, HomePhone.homeWord) } }, { ask = null }, ltr = true, validate = checkNumber)
        Ask.HOME_WORD -> TextInputDialog(stringResource(R.string.hp_home_word), homeValue { HomePhone.homeWord }, stringResource(R.string.hp_word), { v -> save { HomePhone.setHome(HomePhone.homeNumber, v) } }, { ask = null }, ltr = true, validate = checkWord)
        null -> Unit
    }
}

@Composable
private fun homeValue(read: () -> String): String = remember { read() }

private fun label(r: HomePhone.Replies): Int = when (r) {
    HomePhone.Replies.DONE -> R.string.hp_replies_done
    HomePhone.Replies.ALL -> R.string.hp_replies_all
    HomePhone.Replies.NEVER -> R.string.hp_replies_never
}

@Composable
private fun line(e: HomePhone.Event): String = when (e.what) {
    HomePhone.What.ADDED -> stringResource(R.string.hp_ev_added, Fmt.isolate(e.name))
    HomePhone.What.DONE -> stringResource(R.string.hp_ev_done, Fmt.isolate(e.name))
    HomePhone.What.FAILED -> stringResource(R.string.hp_ev_failed, Fmt.isolate(e.name))
    HomePhone.What.COMMAND -> stringResource(R.string.hp_ev_command, stringResource(when (e.name) { "pause" -> R.string.hp_cmd_pause; "resume" -> R.string.hp_cmd_resume; else -> R.string.hp_cmd_status }))
    HomePhone.What.LIMIT -> stringResource(R.string.hp_ev_limit)
    HomePhone.What.NO_REPLY -> stringResource(R.string.hp_ev_no_reply)
}

@SuppressLint("QueryPermissionsNeeded")
private fun open(context: Context, i: Intent): Boolean = runCatching { context.startActivity(i) }.isSuccess
