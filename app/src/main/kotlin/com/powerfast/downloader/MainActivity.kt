package com.powerfast.downloader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.powerfast.core.PowerFastCore

/** R0 shell: shows that the app builds, links :core and renders RTL. No product features (D-095). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ShellScreen()
                }
            }
        }
    }
}

@Composable
private fun ShellScreen() {
    Column(
        // targetSdk 36 draws edge to edge: keep content out of the status and navigation bars (IR-10 #23)
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.shell_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.shell_subtitle), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.shell_body), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.shell_core_version, PowerFastCore.VERSION), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.shell_app_version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodyMedium)
        Text(stringResource(R.string.shell_direction_check), style = MaterialTheme.typography.bodySmall)
    }
}
