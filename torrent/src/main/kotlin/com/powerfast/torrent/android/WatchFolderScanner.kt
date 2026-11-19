package com.powerfast.torrent.android

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import com.powerfast.torrent.TorrentApi
import com.powerfast.torrent.TorrentSource
import com.powerfast.torrent.logic.WatchFolderRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Watched folder (A-0363, ADM-0216): every [intervalMs] lists the SAF tree the user picked (Settings > Torrent >
 * watched folder; the app must hold a persistable read/write grant), adds new .torrent files and, when "remove added
 * torrents" is on, deletes a file only after its add succeeded.
 */
class WatchFolderScanner(
    private val context: Context,
    private val api: TorrentApi,
    private val intervalMs: Long = 30_000,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private val prefs = context.getSharedPreferences("pf_torrent_watch", Context.MODE_PRIVATE)

    fun start() {
        if (job != null) return
        job = scope.launch {
            while (isActive) {
                runCatching { scanOnce() }.onFailure { Log.w("PfTorrentWatch", "scan failed", it) }
                delay(intervalMs)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }

    suspend fun scanOnce() {
        val s = api.settings.first()
        if (!s.enabled || !s.watchFolderEnabled) return
        val tree = Uri.parse(s.watchFolderUri ?: return)
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val entries = ArrayList<WatchFolderRules.Entry>()
        context.contentResolver.query(
            children,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            ),
            null, null, null,
        )?.use { c ->
            while (c.moveToNext()) {
                entries += WatchFolderRules.Entry(c.getString(0), c.getString(1) ?: "", c.getLong(2), c.getLong(3))
            }
        }
        val handled = prefs.getStringSet("handled", emptySet()).orEmpty().toMutableSet()
        for (e in WatchFolderRules.pending(entries, handled)) {
            val doc = DocumentsContract.buildDocumentUriUsingTree(tree, e.documentId)
            val ok = runCatching {
                val bytes = context.contentResolver.openInputStream(doc)!!.use { it.readBytes() }
                api.add(TorrentSource.TorrentBytes(bytes, e.name))
            }.isSuccess
            handled += WatchFolderRules.key(e) // a failed file is not retried in a loop; it stays in the folder
            if (WatchFolderRules.deleteAfter(ok, s.removeAddedTorrentFiles)) {
                runCatching { DocumentsContract.deleteDocument(context.contentResolver, doc) }
            }
        }
        prefs.edit().putStringSet("handled", handled.toList().takeLast(2000).toSet()).apply()
    }
}
