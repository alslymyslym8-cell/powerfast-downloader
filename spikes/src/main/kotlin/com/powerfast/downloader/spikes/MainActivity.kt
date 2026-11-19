package com.powerfast.downloader.spikes

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.powerfast.core.PowerFastCore
import com.powerfast.downloader.spikes.common.DeviceInfo
import com.powerfast.downloader.spikes.common.EventLog
import com.powerfast.downloader.spikes.common.SpikeSettings
import com.powerfast.downloader.spikes.s1.S1Screen
import com.powerfast.downloader.spikes.s15.S15Screen
import com.powerfast.downloader.spikes.s16.S16Screen
import com.powerfast.downloader.spikes.s19.S19Screen
import com.powerfast.downloader.spikes.s2.S2Screen
import com.powerfast.downloader.spikes.s6.S6Screen
import com.powerfast.downloader.spikes.s7.S7Screen
import com.powerfast.downloader.spikes.s8.S8Screen

/**
 * PowerFast spikes: one screen per R0 device spike. Measurement only — nothing in this app is
 * product functionality, and nothing in it bypasses any site's access controls.
 */
class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val created = android.os.SystemClock.elapsedRealtime()
        EventLog(this, "app").log("UI opened")
        com.powerfast.downloader.spikes.s8.S8.onUiOpen(this, created)
        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) { SpikesRoot() }
            }
        }
    }
}

@Composable
private fun SpikesRoot() {
    var current by remember { mutableStateOf<Spike?>(null) }
    BackHandler(enabled = current != null) { current = null }
    Column(
        // targetSdk 36 draws edge to edge: keep content out of the status and navigation bars (IR-10 #23)
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        when (current) {
            null -> SpikeList { current = it }
            SpikeCatalog.S1 -> S1Screen()
            SpikeCatalog.S2 -> S2Screen()
            SpikeCatalog.S6 -> S6Screen()
            SpikeCatalog.S7 -> S7Screen()
            SpikeCatalog.S8 -> S8Screen()
            SpikeCatalog.S15 -> S15Screen()
            SpikeCatalog.S16 -> S16Screen()
            SpikeCatalog.S19 -> S19Screen()
            else -> SpikeList { current = it }
        }
    }
}

@Composable
private fun SpikeList(onOpen: (Spike) -> Unit) {
    val context = LocalContext.current
    val urls = remember { mutableStateListOf(*Array(SpikeSettings.TEST_URL_SLOTS) { SpikeSettings.testUrlSlot(context, it) }) }
    Text("PowerFast — قياسات الأجهزة (R0)", style = MaterialTheme.typography.headlineSmall)
    Text("PowerFast device spikes · core ${PowerFastCore.VERSION}", style = MaterialTheme.typography.bodySmall)
    val d = DeviceInfo.map()
    Text("${d["manufacturer"]} ${d["model"]} · Android ${d["release"]} (SDK ${d["sdkInt"]})", style = MaterialTheme.typography.bodyMedium)
    Text(
        "يعمل على أي هاتف أندرويد 8 فأحدث، من أي شركة. يُسجَّل نوع الجهاز وإصدار أندرويد مع كل نتيجة. / Works on any Android 8+ phone from any manufacturer; the device and Android version are recorded with every result (D-099).",
        style = MaterialTheme.typography.bodySmall,
    )
    Text("روابط الاختبار (https) لـ S6 و S7 و S16 — يُجرَّب التالي عند تكرار الفشل / Test URLs for S6, S7, S16 — the next is used after repeated failures", style = MaterialTheme.typography.labelLarge)
    for (i in 0 until SpikeSettings.TEST_URL_SLOTS) {
        Field("Test URL ${i + 1}", urls[i]) {
            urls[i] = it
            SpikeSettings.setTestUrlSlot(context, i, it)
        }
    }
    SpikeCatalog.all.forEach { s ->
        Card(Modifier.fillMaxWidth().clickable { onOpen(s) }) {
            Column(Modifier.padding(12.dp)) {
                Text(s.titleAr, style = MaterialTheme.typography.titleMedium)
                Text(s.title, style = MaterialTheme.typography.bodySmall)
                Text("Gate: ${s.gate}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
