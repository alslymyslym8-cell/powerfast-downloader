package com.powerfast.downloader.integration

import android.content.Context
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import com.powerfast.downloader.AppGraph
import com.powerfast.downloader.R
import com.powerfast.downloads.Downloads
import com.powerfast.downloads.HostedWork
import com.powerfast.downloads.r1ac.R1acStore
import com.powerfast.mdmui.MdmEngineHost
import com.powerfast.mdmui.MdmPageGate
import com.powerfast.mdmui.MdmPageVerdict
import com.powerfast.mdmui.android.Mdm
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.stateIn

/**
 * The MDM engine (:mdm) in the main process: an additional, opt-in engine with its own screen (More → MDM engine).
 *  - setting: "mdm.enabled" in the app's settings file (R1acStore), off by default; nothing starts while it is off;
 *  - keep-alive: the downloads foreground service hosts it like the torrent session ([MdmWork], D-104);
 *  - proxy: a SOCKS5 Settings.proxy is written into the engine's own settings (it fails rather than connect around
 *    it); any other proxy holds the engine stopped (fail closed, ADR-019);
 *  - Settings.globalSpeedLimitBytesPerSecond is the engine's own limit for all its downloads together;
 *  - Settings.networkRule: while the default network does not satisfy it, the engine's transfers are paused and
 *    started again afterwards (the downloads runtime's network monitor is asked, no second observer);
 *  - protection: every address goes through the app's own classification before the engine sees it ([AppPageGate]).
 */
object MdmWiring {
    fun init(app: Context) {
        val host = Mdm.init(app, R1acStore.prefs(app), PublicMdmFolder(app.applicationContext))
        Mdm.opener = { c, address -> com.powerfast.downloader.ui.common.Platform.openFile(c, address, null) }
        Mdm.pageGate = AppPageGate(app.applicationContext)
        // Delivers Settings.proxy first (onProxy), then attaches; the engine cannot start before the proxy is known.
        Downloads.register(app, MdmWork(host))
        val context = app.applicationContext
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        scope.launch {
            AppGraph.api.settings.map { it.globalSpeedLimitBytesPerSecond }.distinctUntilChanged().catch { }.collect { Mdm.onSpeedLimit(it) }
        }
        scope.launch {
            combine(AppGraph.api.settings.map { it.networkRule }.distinctUntilChanged(), Downloads.networkChanges(context)) { rule, _ -> rule }
                .catch { }
                .collect { rule -> Mdm.onNetwork(rule, Downloads.networkSatisfies(context, rule)) }
        }
    }
}

/** Adapter to the downloads host: the service stays while the engine has active downloads and shows their count and speed. */
class MdmWork(private val host: MdmEngineHost) : HostedWork {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val needsHost: StateFlow<Boolean> = combine(host.activeCount, Mdm.exports?.busy ?: kotlinx.coroutines.flow.flowOf(false)) { active, copying -> active > 0 || copying }.stateIn(scope, SharingStarted.Eagerly, false)

    // The engine's lifetime follows the user's setting, not the service: it keeps its own list and journal.
    override suspend fun onHostAttached() = Unit
    override suspend fun onHostReleased() = Unit
    override suspend fun checkpoint() = Unit

    /**
     * Not used: the budget changes whenever an HTTP transfer starts or ends, and the engine takes a new limit
     * only with a restart. It is given Settings.globalSpeedLimitBytesPerSecond itself ([MdmWiring.init]), so
     * the limit counts for this engine on its own (said on the Engine tab).
     */
    override fun applyRateBudget(downloadBytesPerSecond: Long?) = Unit

    override suspend fun onProxy(proxy: String?) = Mdm.onProxy(proxy)

    override fun activeCount(): Int = host.activeCount.value

    override fun bytesPerSecond(): Long = if (host.activeCount.value > 0) host.snapshot.value?.bytesPerSecond ?: 0L else 0L
}

/** Finished MDM downloads go to Download/PowerFast by the same rules as torrents (same folder, names and MediaStore handling). */
private class PublicMdmFolder(private val app: Context) : com.powerfast.mdmui.MdmPublicFolder {
    override fun copy(source: java.io.File, relativePath: String): String =
        com.powerfast.downloads.storage.TreePublish.publishCopy(app, source, relativePath, null).uri

    override fun delete(address: String) = com.powerfast.downloads.storage.TreePublish.deletePublished(app, address)

    @Suppress("DEPRECATION")
    override fun freeBytes(): Long =
        runCatching { android.os.StatFs(android.os.Environment.getExternalStorageDirectory().path).availableBytes }.getOrDefault(-1)
}

/** Pure rules of [AppPageGate] (JVM-tested in MdmPageRulesTest). */
object MdmPageRules {
    enum class Kind { CLEAR, PROTECTED, UNKNOWN }

    /** Stream refusals that are a protection or an access control; the others (live, unsupported, expired) are not. */
    val PROTECTED_REFUSALS = setOf("DRM_PROTECTED", "AUTHENTICATION_REQUIRED", "ENCRYPTION_NOT_ALLOWED")

    /** DownloadsApi.probe: [blockedReason] is set only for DRM / protected / authorization-required resources. */
    fun ofProbe(blockedReason: String?, error: String?): Kind = when {
        blockedReason != null -> Kind.PROTECTED
        error != null -> Kind.UNKNOWN
        else -> Kind.CLEAR
    }

    /** StreamsApi.probe of a manifest: [refusal] is the RefusalReason name, null when there is none. */
    fun ofStream(refusal: String?, manifestRead: Boolean): Kind = when {
        refusal in PROTECTED_REFUSALS -> Kind.PROTECTED
        !manifestRead -> Kind.UNKNOWN
        else -> Kind.CLEAR
    }
}

/**
 * The classification the add sheet and the stream picker already use, applied to addresses given to the MDM engine:
 * an HLS/DASH manifest is read by the streams probe (protection classes), anything else by the discovery probe.
 * The refusal text is the app's existing wording.
 */
class AppPageGate(private val app: Context) : MdmPageGate {
    override suspend fun check(url: String): MdmPageVerdict {
        if (StreamHandoff.isManifest(url, null)) {
            val probe = AppGraph.streams.probe(url, emptyMap())
            return when (MdmPageRules.ofStream(probe.refusal?.reason?.name, probe.manifest != null)) {
                MdmPageRules.Kind.PROTECTED -> protected(probe.refusal?.reason?.name)
                MdmPageRules.Kind.UNKNOWN -> MdmPageVerdict.Unknown(probe.refusal?.reason?.name)
                MdmPageRules.Kind.CLEAR -> MdmPageVerdict.Clear
            }
        }
        val result = AppGraph.api.probe(url)
        val reason = result.blockedReason ?: result.identification?.blockedReason
        return when (MdmPageRules.ofProbe(reason, result.error)) {
            MdmPageRules.Kind.PROTECTED -> protected(reason)
            MdmPageRules.Kind.UNKNOWN -> MdmPageVerdict.Unknown(null)
            MdmPageRules.Kind.CLEAR -> MdmPageVerdict.Clear
        }
    }

    private fun protected(reason: String?): MdmPageVerdict.Protected {
        val body = app.getString(R.string.r1a_err_protected_body)
        return MdmPageVerdict.Protected(if (reason.isNullOrBlank()) body else body + "\n" + app.getString(R.string.discovery_blocked, reason))
    }
}

/** The engine's screen as a page of the More tab, with the app's digits and toolbar colours (Appearance settings). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MdmPage(onBack: () -> Unit) {
    com.powerfast.mdmui.ui.MdmScreen(
        onBack = onBack,
        digits = com.powerfast.downloader.r1ac.R1acLive::digits,
        topBarColors = com.powerfast.downloader.r1ac.R1acAppearance.topBarColors(),
    )
}
