package com.powerfast.downloader.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerfast.downloader.AppGraph
import com.powerfast.model.DownloadItem
import com.powerfast.model.DownloadState
import com.powerfast.model.DownloadsApi
import com.powerfast.model.Settings
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ListTab { QUEUE, FINISHED, ALL }
enum class StatusFilter { ALL, ACTIVE, STOPPED, FAILED }

/** Shared by the list, details and delete flows (activity scope). */
class DownloadsViewModel : ViewModel() {
    private val api: DownloadsApi = AppGraph.api

    /** null until the service has emitted once (so the empty state does not flash). */
    val items: StateFlow<List<DownloadItem>?> =
        api.downloads.map<List<DownloadItem>, List<DownloadItem>?> { list -> list.sortedBy { it.queuePosition } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val settings: StateFlow<Settings> = api.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selection = MutableStateFlow<Set<Long>>(emptySet())
    val selection: StateFlow<Set<Long>> = _selection.asStateFlow()

    private val completedEvents = Channel<DownloadItem>(Channel.BUFFERED)
    /** One event per download that moved to COMPLETED while the app was watching (CompletionSnackbar). */
    val completions: Flow<DownloadItem> = completedEvents.receiveAsFlow()

    init {
        viewModelScope.launch {
            var known: Map<Long, DownloadState>? = null
            api.downloads.collect { list ->
                val previous = known
                if (previous != null) {
                    list.filter { it.state == DownloadState.COMPLETED && previous[it.id] != null && previous[it.id] != DownloadState.COMPLETED }
                        .forEach { completedEvents.trySend(it) }
                }
                known = list.associate { it.id to it.state }
                // Drop selections of items that disappeared.
                val ids = list.map { it.id }.toSet()
                _selection.update { sel -> sel.filter { it in ids }.toSet() }
            }
        }
    }

    fun setQuery(q: String) { _query.value = q }

    fun toggleSelection(id: Long) = _selection.update { if (id in it) it - id else it + id }
    fun clearSelection() { _selection.value = emptySet() }
    fun selectAll(ids: Collection<Long>) { _selection.value = ids.toSet() }
    fun invertSelection(visible: Collection<Long>) = _selection.update { sel -> visible.filter { it !in sel }.toSet() }

    fun pause(id: Long) = act { api.pause(id) }
    fun resume(id: Long) = act { api.resume(id) }
    fun retry(id: Long) = act { api.retry(id) }
    fun pauseAll() = act { api.pauseAll() }
    fun resumeAll() = act { api.resumeAll() }

    fun pauseSelected() { val ids = _selection.value; act { ids.forEach { api.pause(it) } }; clearSelection() }
    fun resumeSelected() {
        val ids = _selection.value
        act { ids.forEach { id -> items.value?.firstOrNull { it.id == id }?.let { if (it.state in RETRYABLE) api.retry(id) else api.resume(id) } } }
        clearSelection()
    }

    fun delete(ids: Collection<Long>, deleteFile: Boolean) {
        val copy = ids.toList()
        act { copy.forEach { api.delete(it, deleteFile) } }
        _selection.update { it - copy.toSet() }
    }

    suspend fun openTarget(id: Long): String? = api.openTarget(id)

    /** For a file the user opens or sends. A ghost (docs/ORIGINAL_IDEAS.md 1) is fetched first, and this waits for it. */
    suspend fun targetForUser(id: Long, context: android.content.Context): String? {
        if (com.powerfast.downloader.ideas.IdeaApp.core.isGhost(id)) com.powerfast.downloader.r1ab.R1ab.toast(context, context.getString(com.powerfast.downloader.R.string.id_ghost_coming))
        return com.powerfast.downloader.ideas.IdeaApp.openTarget(id)
    }

    // ---- R1a increment 3: row menu, edit, queue order, missing files ----

    /** Finished downloads whose file is gone (C-0122). Re-checked when the finished set changes. */
    private val _missing = MutableStateFlow<Set<Long>>(emptySet())
    val missing: StateFlow<Set<Long>> = _missing.asStateFlow()

    /** Total speed samples of the last minute for the live graph (C-0068). */
    val speedHistory = com.powerfast.downloader.ui.inc3.SpeedHistory(60)
    private val _speedTick = MutableStateFlow(0L)
    val speedTick: StateFlow<Long> = _speedTick.asStateFlow()

    init {
        viewModelScope.launch {
            var checked: Set<Long> = emptySet()
            api.downloads.collect { list ->
                val done = list.filter { it.state == DownloadState.COMPLETED }.map { it.id }.take(MAX_EXISTENCE_CHECKS).toSet()
                if (done != checked) {
                    checked = done
                    _missing.value = done.filter { id -> runCatching { api.fileExists(id) }.getOrNull() == false }.toSet()
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                kotlinx.coroutines.delay(1_000)
                val speed = items.value.orEmpty().filter { it.state == DownloadState.RUNNING }.sumOf { it.bytesPerSecond }
                speedHistory.add(speed)
                _speedTick.value = _speedTick.value + 1
            }
        }
    }

    fun recheckMissing() {
        viewModelScope.launch {
            val done = items.value.orEmpty().filter { it.state == DownloadState.COMPLETED }.map { it.id }.take(MAX_EXISTENCE_CHECKS)
            _missing.value = done.filter { id -> runCatching { api.fileExists(id) }.getOrNull() == false }.toSet()
        }
    }

    fun startNow(id: Long) = act { api.startNow(id) }
    fun forceStart(id: Long) = act { api.forceStart(id) }
    fun redownload(id: Long) = act { api.redownload(id) }
    fun cancel(id: Long) = act { api.cancel(id) }

    /** Runs [block]; [onResult] gets null on success or the error text. */
    private fun attempt(onResult: (String?) -> Unit, block: suspend () -> Unit) {
        viewModelScope.launch {
            val r = runCatching { block() }
            onResult(r.exceptionOrNull()?.let { it.message ?: it.javaClass.simpleName })
        }
    }

    fun edit(id: Long, change: com.powerfast.model.EditRequest, onResult: (String?) -> Unit) = attempt(onResult) { api.edit(id, change) }

    fun editMany(ids: Collection<Long>, change: com.powerfast.model.EditRequest, onResult: (String?) -> Unit) {
        val copy = ids.toList()
        attempt(onResult) {
            val editable = items.value.orEmpty().filter { it.id in copy && it.state != DownloadState.COMPLETED }
            editable.forEach { api.edit(it.id, change) }
        }
    }

    fun refreshLink(id: Long, url: String, onResult: (String?) -> Unit) = attempt(onResult) { api.refreshLink(id, url) }
    fun addMirror(id: Long, url: String, onResult: (String?) -> Unit) = attempt(onResult) { api.addMirror(id, url) }
    fun removeMirror(id: Long, url: String) = act { api.removeMirror(id, url) }

    fun clearFinished(onResult: (Int) -> Unit) {
        viewModelScope.launch { onResult(runCatching { api.clearFinished() }.getOrDefault(0)) }
    }

    /** Queue order of the unfinished tasks. */
    fun queueIds(): List<Long> = items.value.orEmpty().filter { it.state != DownloadState.COMPLETED }.map { it.id }

    fun move(id: Long, to: com.powerfast.downloader.ui.inc3.MoveTo) {
        val all = items.value.orEmpty()
        val queue = all.filter { it.state != DownloadState.COMPLETED }.map { it.id }
        val target = com.powerfast.downloader.ui.inc3.ListLogic.moveTarget(queue, id, to) ?: return
        // The service orders the whole list; the neighbour's index there is the position to move to.
        val index = all.indexOfFirst { it.id == queue[target] }
        if (index >= 0) act { api.move(id, index) }
    }

    /** C-0028: the queue takes the order the list shows now. */
    fun applySortToQueue(q: com.powerfast.downloader.ui.inc3.ListQuery, onDone: () -> Unit) {
        val order = com.powerfast.downloader.ui.inc3.ListLogic.queueOrderFor(items.value.orEmpty(), q, System.currentTimeMillis(), java.time.ZoneId.systemDefault())
        viewModelScope.launch {
            runCatching { order.forEachIndexed { index, id -> api.move(id, index) } }
            onDone()
        }
    }

    private fun act(block: suspend () -> Unit) { viewModelScope.launch { runCatching { block() } } }

    companion object {
        private val RETRYABLE = setOf(DownloadState.FAILED, DownloadState.CANCELLED)
        private const val MAX_EXISTENCE_CHECKS = 300

        fun inTab(item: DownloadItem, tab: ListTab) = when (tab) {
            ListTab.QUEUE -> item.state != DownloadState.COMPLETED
            ListTab.FINISHED -> item.state == DownloadState.COMPLETED
            ListTab.ALL -> true
        }
    }
}
