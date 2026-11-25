package com.powerfast.downloader.ui.settings

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R
import com.powerfast.downloader.r3.R3ToolsActivity

/** Settings entry of Team R3: opens the "Desktop tools" screen (batch links, import, extraction, remote control, statistics). */
@Composable
fun R3SettingsSection() {
    val context = LocalContext.current
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button) { context.startActivity(Intent(context, R3ToolsActivity::class.java)) }
            .padding(vertical = 10.dp),
    ) {
        Text(stringResource(R.string.r3_title), style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.r3_entry_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
