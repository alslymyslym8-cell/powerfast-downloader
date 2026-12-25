package com.powerfast.downloader.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.powerfast.core.PowerFastCore
import com.powerfast.downloader.BuildConfig
import com.powerfast.downloader.R
import com.powerfast.downloader.ui.common.SectionTitle

/** Components actually shipped in the R1a app, with their licences (AboutLicences.dc.html, minimal). */
private val COMPONENTS = listOf(
    "Kotlin standard library" to "Apache-2.0",
    "kotlinx.coroutines" to "Apache-2.0",
    "OkHttp" to "Apache-2.0",
    "AndroidX Core, AppCompat, Activity, Lifecycle" to "Apache-2.0",
    "Jetpack Compose (UI, Foundation, Material 3)" to "Apache-2.0",
    "Material Icons" to "Apache-2.0",
    "Tesseract4Android 4.9.0 © 2019 Adaptech s.r.o., Robert Pösel" to "Apache-2.0",
    "Tesseract OCR 5.5.1" to "Apache-2.0",
    "tessdata_fast (ara, eng) · 8741641" to "Apache-2.0",
    "Leptonica 1.85.0" to "BSD-2-Clause",
    "libjpeg 9f · This software is based in part on the work of the Independent JPEG Group." to "IJG",
    "libpng 1.6.48" to "libpng-2.0",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.about_title), modifier = Modifier.semantics { heading() }) },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text(stringResource(R.string.about_body), style = MaterialTheme.typography.bodyLarge)
            Text(
                "${stringResource(R.string.settings_version)}: ${BuildConfig.VERSION_NAME} · core ${PowerFastCore.VERSION}",
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            UpdateCheckRow()
            SectionTitle(stringResource(R.string.about_open_source))
            COMPONENTS.forEach { (name, licence) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp).semantics(mergeDescendants = true) {}) {
                    Text(name, style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.weight(1f))
                    Text(licence, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr), color = MaterialTheme.colorScheme.primary)
                }
                HorizontalDivider()
            }
        }
    }
}
