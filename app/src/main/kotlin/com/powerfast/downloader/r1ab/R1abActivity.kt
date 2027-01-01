package com.powerfast.downloader.r1ab

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.theme.PowerFastTheme
import com.powerfast.model.Settings

/**
 * Host of the team-B screens: batch add / import (also the target of multi-item shares, link-list files and the
 * intent API), tools for one download, advanced settings, help and the survival report. Exported only for the
 * capture intents; every add shown here is confirmed by the user before anything starts.
 */
class R1abActivity : AppCompatActivity() {
    private var request by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        request = intent
        setContent {
            val settings by AppGraph.api.settings.collectAsStateWithLifecycle(initialValue = Settings())
            PowerFastTheme(theme = settings.theme, dynamicColor = settings.dynamicColor) {
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    val i = request
                    when (routeOf(i)) {
                        R1ab.ROUTE_SETTINGS -> AdvancedSettingsScreen(onBack = { finish() })
                        R1ab.ROUTE_TOOLS -> TaskToolsScreen(id = i?.getLongExtra(R1ab.EXTRA_ID, -1) ?: -1, onBack = { finish() })
                        R1ab.ROUTE_HELP -> HelpScreen(initialTopic = i?.getStringExtra(R1ab.EXTRA_HELP_TOPIC), onBack = { finish() })
                        R1ab.ROUTE_SMART -> SmartFeaturesScreen(onBack = { finish() })
                        R1ab.ROUTE_LOOKS -> LookAlikeScreen(onBack = { finish() })
                        R1ab.ROUTE_NEARBY -> com.powerfast.downloader.nearby.NearbyScreen(file = i?.getLongExtra(R1ab.EXTRA_ID, -1)?.takeIf { it >= 0 }, onBack = { finish() })
                        R1ab.ROUTE_LAB -> com.powerfast.downloader.lab.LabScreen(onBack = { finish() })
                        R1ab.ROUTE_IDEAS -> com.powerfast.downloader.ideas.IdeasScreen(start = i?.getStringExtra(R1ab.EXTRA_TEXT), id = i?.getLongExtra(R1ab.EXTRA_ID, -1)?.takeIf { it >= 0 }, link = i?.getStringExtra(R1ab.EXTRA_PAGE), onBack = { finish() })
                        R1ab.ROUTE_HOME_PHONE -> com.powerfast.downloader.sms.HomePhoneScreen(onBack = { finish() })
                        R1ab.ROUTE_FORENSICS -> ForensicsScreen(onBack = { finish() })
                        else -> BatchAddScreen(intent = i, settings = settings, onBack = { finish() })
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        request = intent
    }

    /** Only this app's own explicit intents choose a screen; anything from outside lands on the batch add screen. */
    private fun routeOf(i: Intent?): String {
        if (i == null) return R1ab.ROUTE_BATCH
        val route = i.getStringExtra(R1ab.EXTRA_ROUTE) ?: return R1ab.ROUTE_BATCH
        val external = i.action == Intent.ACTION_SEND || i.action == Intent.ACTION_SEND_MULTIPLE || i.action == Intent.ACTION_VIEW ||
            i.action == com.powerfast.downloader.capture.Capture.ACTION_ADD
        return if (external) R1ab.ROUTE_BATCH else route
    }
}

/** Screen frame used by every team-B screen: title as a heading, back button with a label, scrolling body. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun R1abScaffold(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) { content() }
    }
}

/** A settings row: title, current value, optional note; at least 56 dp high, one click target. */
@Composable
internal fun ClickRow(title: String, value: String? = null, supporting: String? = null, ltrValue: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 6.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (value != null) {
                Text(
                    value,
                    style = if (ltrValue) MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr) else MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (supporting != null) Text(supporting, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun Note(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
}
