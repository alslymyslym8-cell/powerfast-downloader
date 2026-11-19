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

    fun move(id: Long, position: Int) = act { api.move(id, position) }

    fun pause(id: Long) = act { api.pause(id) }
    fun resume(id: Long) = act { api.resume(id) }
    fun retry(id: Long) = act { api.retry(id) }
    fun applyOrder(ids: List<Long>) = act { api.applyQueueOrder(ids) }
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

    private fun act(block: suspend () -> Unit) { viewModelScope.launch { runCatching { block() } } }

    companion object {
        private val RETRYABLE = setOf(DownloadState.FAILED, DownloadState.CANCELLED)

        fun inTab(item: DownloadItem, tab: ListTab) = when (tab) {
            ListTab.QUEUE -> item.state != DownloadState.COMPLETED
            ListTab.FINISHED -> item.state == DownloadState.COMPLETED
            ListTab.ALL -> true
        }
    }
}
