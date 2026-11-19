package com.powerfast.downloader.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.powerfast.downloader.R

private data class Destination(val tab: Int?, val label: Int, val icon: ImageVector)

private val destinations = listOf(
    Destination(0, R.string.nav_downloads, Icons.Filled.Download),
    Destination(1, R.string.nav_torrents, Icons.Filled.Hub),
    Destination(null, R.string.nav_browser, Icons.Filled.Public),
    Destination(2, R.string.nav_more, Icons.Filled.MoreHoriz),
)

/** Keep the queue and its navigation in the same composition as the window resizes. */
@Composable
internal fun HomeMenu(tab: Int, selectTab: (Int) -> Unit, browser: () -> Unit, toggleTheme: () -> Unit,
                      content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val rail = maxWidth >= 720.dp && maxWidth > maxHeight && !LocalAppearance.current.hideSideMenu
        val options = LocalAppearance.current
        val visible = destinations.filter { (it.tab != null || options.showBrowser) && (it.tab != 1 || options.showTorrents) }
        @Composable fun item(destination: Destination) {
            val selected = destination.tab == tab
            val click = { destination.tab?.let(selectTab) ?: browser() }
            val icon: @Composable () -> Unit = {
                Icon(destination.icon, null, tint = menuIconColor())
            }
            val label: @Composable () -> Unit = { Text(stringResource(destination.label)) }
            NavigationRailItem(selected, click, icon, label = label)
        }
        Row(Modifier.fillMaxSize()) {
            if (rail) NavigationRail {
                visible.forEach { item(it) }
                IconButton(onClick = toggleTheme) {
                    Icon(Icons.Filled.Brightness6, stringResource(R.string.ap_toggle_theme), tint = menuIconColor())
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Box(Modifier.weight(1f).fillMaxWidth()) { content() }
                if (!rail) NavigationBar {
                    for (destination in visible) {
                        NavigationBarItem(selected = destination.tab == tab,
                            onClick = { destination.tab?.let(selectTab) ?: browser() },
                            icon = { Icon(destination.icon, null, tint = menuIconColor()) },
                            label = { Text(stringResource(destination.label)) })
                    }
                }
            }
        }
    }
}
