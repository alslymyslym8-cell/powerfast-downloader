package com.powerfast.downloader.integration

import android.content.Context
import com.powerfast.downloader.AppGraph
import com.powerfast.downloads.r1ac.R1acControl
import com.powerfast.downloads.r1ac.R1acStore
import com.powerfast.mdmui.MdmResume
import com.powerfast.mdmui.android.Mdm
import com.powerfast.torrent.TorrentState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Start all, Stop all and Exit for torrents, HLS/DASH streams and the MDM engine. Each engine is asked on its own, so
 * one that fails or is slow does not keep the others running. A seeding torrent counts as running.
 */
class EngineControl(private val context: Context) : R1acControl.OtherEngines {
    private val prefs get() = R1acStore.prefs(context)
    private val torrents get() = AppGraph.torrentWork
    private val streams get() = AppGraph.streams

    private suspend fun each(vararg parts: suspend () -> Unit) = coroutineScope { for (p in parts) launch { runCatching { p() } } }

    override suspend fun anyActive(): Boolean =
        torrents.engine.hasActiveWork.value || streams.hostedWork.activeCount() > 0 || (Mdm.host?.activeCount?.value ?: 0) > 0

    /** As [anyActive], without seeding: that has no end to wait for. */
    suspend fun anyDownloading(): Boolean =
        torrents.engine.torrents.first().any { it.state == TorrentState.DOWNLOADING || it.state == TorrentState.FETCHING_METADATA || it.state == TorrentState.CHECKING } ||
            streams.hostedWork.activeCount() > 0 || (Mdm.host?.activeCount?.value ?: 0) > 0 || Mdm.exports?.busy?.value == true

    override suspend fun stopAll() = each(
        { torrents.engine.hold(torrents.engine.runnableIds()) },
        { streams.pauseAll() },
        { Mdm.host?.pauseAll() },
    )

    override suspend fun startAll() = each(
        {
            val ids = torrents.engine.pausedIds()
            if (ids.isNotEmpty()) { torrents.engine.release(ids); torrents.ensureRunning() }
        },
        { streams.resumeAll() },
        { Mdm.host?.startAll() },
    )

    override suspend fun exit() = each(
        {
            val ids = torrents.engine.runnableIds()
            note(K_TORRENTS, (prefs.getString(K_TORRENTS, null).orEmpty().split(',') + ids).filter { it.isNotBlank() }.distinct().joinToString(",")) // first: a process that ends now must not forget them
            torrents.engine.hold(ids)
        },
        { streams.pauseForExit() },
        { Mdm.host?.pauseAll()?.let { note(K_MDM, (MdmResume.decode(prefs.getString(K_MDM, null).orEmpty()) + it).encode()) } },
    )

    override suspend fun resumeAfterExit() = each(
        {
            val ids = take(K_TORRENTS).split(',').filter { it.isNotBlank() }
            if (ids.isNotEmpty()) { torrents.engine.release(ids); torrents.ensureRunning() }
        },
        { streams.resumeAfterExit() },
        {
            val resume = MdmResume.decode(take(K_MDM))
            if (!resume.isEmpty) Mdm.host?.resume(resume)
        },
    )

    private fun note(key: String, value: String) { prefs.edit().putString(key, value).commit() }

    private fun take(key: String): String = prefs.getString(key, null).orEmpty().also { if (it.isNotEmpty()) prefs.edit().remove(key).commit() }

    private companion object {
        const val K_TORRENTS = "x.exitTorrents"
        const val K_MDM = "x.exitMdm"
    }
}
