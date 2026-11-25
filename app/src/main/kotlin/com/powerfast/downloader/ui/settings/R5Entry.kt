package com.powerfast.downloader.ui.settings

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
import com.powerfast.nearby.R5HubActivity

/** Settings entry of Team R5: opens offline sharing and the zero-data paste tools (N-028, N-106, N-043…). */
@Composable
fun R5SettingsEntry() {
    val context = LocalContext.current
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button) { context.startActivity(R5HubActivity.intent(context)) }
            .padding(vertical = 8.dp),
    ) {
        Text(stringResource(R.string.r5_entry_title), style = MaterialTheme.typography.bodyLarge)
        Text(
            stringResource(R.string.r5_entry_note),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
