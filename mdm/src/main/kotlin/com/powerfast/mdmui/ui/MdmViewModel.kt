package com.powerfast.mdmui.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.powerfast.mdm.MdmDevices
import com.powerfast.mdm.MdmDownloads
import com.powerfast.mdm.MdmException
import com.powerfast.mdm.MdmPairCode
import com.powerfast.mdm.MdmVideo
import com.powerfast.mdmui.MdmEngineHost
import com.powerfast.mdmui.MdmGate
import com.powerfast.mdmui.MdmLinks
import com.powerfast.mdmui.MdmVideoLogic
import com.powerfast.mdmui.MdmVideoOutcome
import com.powerfast.mdmui.android.Mdm
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** What the screen says after an action. The text for each is a string resource; [detail] is the engine's own words. */
sealed interface MdmNotice {
    data object Added : MdmNotice
    data object VideoAdded : MdmNotice
    data object Sent : MdmNotice
    data object Paired : MdmNotice
    data object Unchecked : MdmNotice
    data class Protected(val message: String) : MdmNotice
    data class Error(val detail: String?) : MdmNotice
}

sealed interface VideoUi {
    data object Idle : VideoUi
    data object Checking : VideoUi
    data object Looking : VideoUi
    data class Ready(val video: MdmVideo) : VideoUi
    data object NoHelper : VideoUi
    data object NoChoices : VideoUi
    data object Playlist : VideoUi
    data object Busy : VideoUi
    data object TimedOut : VideoUi
    data object Unchecked : VideoUi

    /** A proxy is set in the app: the look-up is not started (part of it would go around the proxy). */
    data object ProxySet : VideoUi
    data class Protected(val message: String?) : VideoUi
    data class Failed(val message: String?) : VideoUi
}

/** State of [MdmScreen]. Fields are Compose state; every engine call goes through [MdmEngineHost.call] (Dispatchers.IO). */
class MdmViewModel : ViewModel() {
    val host: MdmEngineHost? get() = Mdm.host

    var tab by mutableStateOf(0)
    var notice by mutableStateOf<MdmNotice?>(null)
    var busy by mutableStateOf(false)
        private set

    // ---- Downloads ----
    var addOpen by mutableStateOf(false)
    var url by mutableStateOf("")
    var name by mutableStateOf("")
    var checksum by mutableStateOf("")
    var category by mutableStateOf<String?>(null)
    var queue by mutableStateOf<String?>(null)
    var addPaused by mutableStateOf(false)
    var selected by mutableStateOf<Set<Long>>(emptySet())

    val urlKind: MdmLinks.Kind? get() = MdmLinks.kind(url)
    val checksumParsed: MdmLinks.Checksum get() = MdmLinks.checksum(checksum)
    val canAdd: Boolean get() = !busy && urlKind != null && checksumParsed != MdmLinks.Checksum.Invalid

    fun toggle(id: Long) {
        selected = if (id in selected) selected - id else selected + id
    }

    fun add() {
        if (!canAdd) return
        val link = url
        val request = MdmLinks.request(link, name, checksumParsed, addPaused)
        val toCategory = category
        val toQueue = queue
        act(onDone = {
            url = ""; name = ""; checksum = ""; addOpen = false
            notice = MdmNotice.Added
        }) { h ->
            when (val d = MdmGate.run(Mdm.pageGate, MdmGate.Use.DIRECT_ADD, link)) {
                is MdmGate.Decision.RefuseProtected -> return@act Refused(MdmNotice.Protected(d.message))
                MdmGate.Decision.RefuseUnchecked -> return@act Refused(MdmNotice.Unchecked)
                MdmGate.Decision.Allow -> Unit
            }
            h.call { it.add(request, toCategory, toQueue) }
        }
    }

    fun engine(done: MdmNotice? = null, block: (MdmDownloads) -> Unit) = act(onDone = { if (done != null) notice = done }) { h -> h.call(block) }

    /** Takes [ids] off the list; [files]: with their files, also the copies in Download/PowerFast. */
    fun takeOff(ids: List<Long>, files: Boolean) = act { h ->
        h.call { if (files) it.delete(ids) else it.remove(ids); Mdm.exports?.forget(ids, files) }
    }

    private class Refused(val notice: MdmNotice)

    /** One action at a time; a failure becomes a notice with the engine's own words. */
    private fun act(onDone: () -> Unit = {}, block: suspend (MdmEngineHost) -> Any?) {
        val h = host ?: return
        if (busy) return
        busy = true
        viewModelScope.launch {
            try {
                when (val r = block(h)) {
                    is Refused -> notice = r.notice
                    is Result<*> -> r.fold(onSuccess = { onDone() }, onFailure = { notice = MdmNotice.Error(words(it)) })
                    else -> onDone()
                }
            } finally {
                busy = false
            }
        }
    }

    // ---- Video ----
    var pageUrl by mutableStateOf("")
    var video by mutableStateOf<VideoUi>(VideoUi.Idle)
        private set
    var choice by mutableStateOf(0)
    var subtitle by mutableStateOf<String?>(null)
    private var lookUp: Job? = null

    val canLookUp: Boolean get() = MdmLinks.isPage(pageUrl) && video != VideoUi.Checking && video != VideoUi.Looking

    fun lookUpVideo() {
        val h = host ?: return
        if (!canLookUp) return
        val page = pageUrl.trim()
        lookUp?.cancel()
        // The engine checks a video's servers with a client of its own that does not take the manual proxy
        // (upstream crates/tools/src/servers.rs, mdm_engine::net::own_proxy): not started behind a proxy.
        if (h.proxied.value) {
            video = VideoUi.ProxySet
            return
        }
        video = VideoUi.Checking
        lookUp = viewModelScope.launch {
            // AGENTS.md hard rule: the page goes through the app's protection classification before the engine sees it.
            when (val d = MdmGate.run(Mdm.pageGate, MdmGate.Use.VIDEO_LOOKUP, page)) {
                is MdmGate.Decision.RefuseProtected -> { video = VideoUi.Protected(d.message); return@launch }
                MdmGate.Decision.RefuseUnchecked -> { video = VideoUi.Unchecked; return@launch }
                MdmGate.Decision.Allow -> Unit
            }
            video = VideoUi.Looking
            var answer = h.call { it.lookUpVideo(page) }
            var polls = 0
            while (true) {
                val v = answer.getOrElse { video = VideoUi.Failed(words(it)); return@launch }
                when (val o = MdmVideoLogic.outcome(v)) {
                    is MdmVideoOutcome.Pending -> {
                        if (++polls > MdmVideoLogic.MAX_POLLS) { video = VideoUi.TimedOut; return@launch }
                        delay(MdmVideoLogic.POLL_EVERY_MS)
                        answer = h.call { it.pollVideo(o.token) }
                    }
                    is MdmVideoOutcome.Ready -> {
                        choice = 0
                        subtitle = null
                        video = VideoUi.Ready(o.video)
                        return@launch
                    }
                    MdmVideoOutcome.NoHelper -> { video = VideoUi.NoHelper; return@launch }
                    MdmVideoOutcome.NoChoices -> { video = VideoUi.NoChoices; return@launch }
                    MdmVideoOutcome.Playlist -> { video = VideoUi.Playlist; return@launch }
                    MdmVideoOutcome.Busy -> { video = VideoUi.Busy; return@launch }
                    MdmVideoOutcome.Protected -> { video = VideoUi.Protected(null); return@launch }
                    is MdmVideoOutcome.Failed -> { video = VideoUi.Failed(o.message); return@launch }
                }
            }
        }
    }

    fun cancelVideo() {
        lookUp?.cancel()
        video = VideoUi.Idle
    }

    fun pickVideo() {
        val ready = video as? VideoUi.Ready ?: return
        val token = ready.video.token ?: return
        val index = ready.video.choices.getOrNull(choice)?.index ?: return
        val sub = subtitle
        act(onDone = {
            video = VideoUi.Idle
            pageUrl = ""
            notice = MdmNotice.VideoAdded
            tab = 0
        }) { h -> h.call { it.pickVideo(token, index, sub) } }
    }

    // ---- Devices ----
    var pairCode by mutableStateOf<MdmPairCode?>(null)
        private set
    var devices by mutableStateOf<MdmDevices?>(null)
        private set
    var pairAddress by mutableStateOf("")
    var pairWithCode by mutableStateOf("")

    val canPair: Boolean get() = !busy && pairAddress.isNotBlank() && pairWithCode.isNotBlank()

    fun newPairCode() = act { h -> h.call { it.newPairCode() }.onSuccess { pairCode = it } }

    fun loadDevices() = act { h -> h.call { it.devices() }.onSuccess { devices = it } }

    fun pair() {
        if (!canPair) return
        val address = pairAddress.trim()
        val code = pairWithCode.trim()
        act(onDone = { pairAddress = ""; pairWithCode = ""; notice = MdmNotice.Paired }) { h ->
            h.call { it.pairWith(address, code) }.onSuccess { devices = it }
        }
    }

    fun sendTo(device: String) {
        val ids = selected.toList()
        if (ids.isEmpty()) return
        act(onDone = { notice = MdmNotice.Sent }) { h -> h.call { it.sendTo(device, ids) }.onSuccess { devices = it } }
    }

    fun forget(device: String) = act { h -> h.call { it.forget(device) }.onSuccess { devices = it } }

    /** The switch of the Devices tab. The engine restarts; what the tab showed belongs to the run before. */
    fun setRemoteControl(on: Boolean) {
        pairCode = null
        devices = null
        Mdm.setRemoteControl(on)
    }

    /** The engine's own sentence, or the kind of failure. The client never puts its token in a message. */
    private fun words(e: Throwable): String? = if (e is MdmException || e is IllegalStateException) e.message else e.javaClass.simpleName
}
