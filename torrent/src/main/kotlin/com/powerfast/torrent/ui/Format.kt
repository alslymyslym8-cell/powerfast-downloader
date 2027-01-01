package com.powerfast.torrent.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.unit.dp
import com.powerfast.torrent.FilePriority
import com.powerfast.torrent.R
import com.powerfast.torrent.TorrentErrorKind
import com.powerfast.torrent.TorrentState
import java.util.Locale

/** Formatting shared by the torrent screens. Western digits and "." like the app's own formatter (Audit UI-12: rows mixed digit styles). */
object Fmt {
    fun bytes(b: Long?): String {
        if (b == null || b < 0) return "—"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var v = b.toDouble()
        var u = 0
        while (v >= 1024 && u < units.size - 1) { v /= 1024; u++ }
        return if (u == 0) "${b} B" else String.format(Locale.US, if (v >= 100) "%.0f %s" else "%.1f %s", v, units[u])
    }

    fun rate(bps: Long): String = bytes(bps) + "/s"

    fun percent(f: Float): String = String.format(Locale.US, "%.0f%%", if (f.isNaN()) 0f else (f * 100).coerceIn(0f, 100f))

    fun ratio(r: Double): String = String.format(Locale.US, "%.2f", r)

    fun duration(seconds: Long): String {
        val s = seconds.coerceAtLeast(0)
        val h = s / 3600
        val m = (s % 3600) / 60
        return String.format(Locale.US, "%d:%02d", h, m)
    }

    @StringRes fun state(s: TorrentState): Int = when (s) {
        TorrentState.FETCHING_METADATA -> R.string.pft_state_fetching
        TorrentState.CHECKING -> R.string.pft_state_checking
        TorrentState.QUEUED -> R.string.pft_state_queued
        TorrentState.DOWNLOADING -> R.string.pft_state_downloading
        TorrentState.PAUSED -> R.string.pft_state_paused
        TorrentState.SEEDING -> R.string.pft_state_seeding
        TorrentState.COMPLETED -> R.string.pft_state_completed
        TorrentState.WAITING_NETWORK -> R.string.pft_state_waiting
        TorrentState.ERROR -> R.string.pft_state_error
    }

    @StringRes fun error(k: TorrentErrorKind): Int = when (k) {
        TorrentErrorKind.DISABLED -> R.string.pft_err_disabled
        TorrentErrorKind.PROXY_UNSUPPORTED -> R.string.pft_err_proxy
        TorrentErrorKind.NETWORK_RULE -> R.string.pft_err_network
        TorrentErrorKind.METADATA_TIMEOUT -> R.string.pft_err_metadata
        TorrentErrorKind.INVALID_TORRENT -> R.string.pft_err_invalid
        TorrentErrorKind.DUPLICATE -> R.string.pft_err_duplicate
        TorrentErrorKind.STORAGE -> R.string.pft_err_storage
        TorrentErrorKind.ENGINE -> R.string.pft_err_engine
        TorrentErrorKind.NOT_STARTED -> R.string.pft_err_not_started
    }

    @StringRes fun priority(p: FilePriority): Int = when (p) {
        FilePriority.SKIP -> R.string.pft_prio_skip
        FilePriority.LOW -> R.string.pft_prio_low
        FilePriority.NORMAL -> R.string.pft_prio_normal
        FilePriority.HIGH -> R.string.pft_prio_high
    }
}

/** Hashes, URLs and IPs are always laid out left-to-right, also inside Arabic (RTL) screens. */
val LtrText: TextStyle @Composable get() = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr)

/** A settings row with a switch; the whole row is one TalkBack switch. */
@Composable
fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, subtitle: String? = null, enabled: Boolean = true) {
    Row(
        Modifier.fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        androidx.compose.foundation.layout.Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}
