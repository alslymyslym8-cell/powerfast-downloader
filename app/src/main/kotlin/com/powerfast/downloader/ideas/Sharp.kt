package com.powerfast.downloader.ideas

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.powerfast.core.net.CredentialScope
import com.powerfast.downloader.R
import com.powerfast.downloader.lab.Lab
import com.powerfast.downloader.ui.common.Fmt
import com.powerfast.streams.android.media.Media3Processor
import com.powerfast.streams.job.StreamFinisher
import com.powerfast.streams.model.MediaKind
import com.powerfast.streams.model.StreamManifest
import com.powerfast.streams.model.StreamRendition
import com.powerfast.streams.model.StreamVariant
import com.powerfast.streams.plan.StreamPlan
import com.powerfast.streams.plan.StreamResolver
import com.powerfast.streams.plan.TrackPlan
import com.powerfast.streams.sharp.SharpLater
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first

/** From the quality picker; the headers of the page (they can hold a login) stay in memory only. */
internal fun openSharp(c: android.content.Context, url: String, headers: Map<String, String>) {
    Sharp.asked = url to headers
    com.powerfast.downloader.r1ab.R1ab.open(c, IdeasScreenIntent.of(c, Idea.SHARP).putExtra(com.powerfast.downloader.r1ab.R1ab.EXTRA_PAGE, url))
}

/** Idea 3: one film at a time comes whole and small first, and gets sharp part by part while it can already be watched. */
internal object Sharp {
    data class Now(val name: String, val url: String, val small: String, val sharp: String, val progress: SharpLater.Progress, val parts: Int, val running: Boolean, val saved: String? = null, val error: String? = null)

    private val _now = MutableStateFlow<Now?>(null)
    val now: StateFlow<Now?> = _now
    private var film: SharpLater? = null
    private var server: SharpLater.Server? = null
    @Volatile private var worker: SharpLater.Worker? = null
    @Volatile private var stopped = false

    @Volatile var asked: Pair<String, Map<String, String>>? = null
    private val resolver get() = StreamResolver(Lab.transport)

    private fun size(v: StreamVariant) = (v.height ?: 0).toLong() * 1_000_000 + (v.averageBandwidth ?: v.bandwidth ?: 0)
    private fun label(v: StreamVariant) = v.height?.let { "${it}p" } ?: v.bandwidth?.let { "${it / 1000} kbit/s" } ?: v.id

    /** The smallest version that can be exchanged part by part with the best one up to [maxHeight]. */
    private fun choose(m: StreamManifest, maxHeight: Int, headers: Map<String, String>): Pair<Pair<StreamVariant, StreamPlan>, Pair<StreamVariant, StreamPlan>> {
        val films = m.variants.filter { it.kind != MediaKind.AUDIO }.sortedBy(::size)
        val best = films.lastOrNull { (it.height ?: 0) <= maxHeight } ?: films.firstOrNull() ?: throw IOException("no film in this address")
        fun sound(v: StreamVariant): StreamRendition? = m.audio.filter { it.uri != null || m.protocol.name == "DASH" }.filter { v.audioGroupId == null || it.groupId == v.audioGroupId }.let { l -> l.firstOrNull { it.isDefault } ?: l.firstOrNull() }
        val sharp = resolver.plan(m, best, sound(best), emptyList(), headers)
        var why = "there is only one version of this film"
        for (v in films.filter { size(it) < size(best) }) {
            val p = resolver.plan(m, v, sound(v), emptyList(), headers)
            why = SharpLater.why(picture(p), picture(sharp)) ?: return (v to p) to (best to sharp)
        }
        throw IOException(why)
    }

    private fun picture(p: StreamPlan): TrackPlan = p.tracks.first { it.kind != MediaKind.AUDIO }

    /** Blocking: fetches until the sharp film is complete and saved, or [stop]. */
    fun run(url: String, name: String, maxHeight: Int, given: Map<String, String> = asked?.takeIf { it.first == url }?.second.orEmpty()) {
        if (_now.value?.running == true) throw IOException("busy")
        clear()
        stopped = false
        val headers = CredentialScope.bind(url, given)
        val m = resolver.probe(url, headers)
        m.refusal?.let { throw it.toException() }
        if (m.live) throw IOException("a live stream has no end")
        val (a, b) = choose(m, maxHeight, headers)
        val dir = File(Lab.app.filesDir, "ideas-sharp/${System.nanoTime()}")
        val x = SharpLater(picture(a.second), picture(b.second), b.second.tracks.firstOrNull { it.kind == MediaKind.AUDIO }, dir)
        film = x
        val s = x.Server(UUID.randomUUID().toString()).also { it.start() }
        server = s
        val w = x.Worker(Lab.transport, headers)
        worker = w
        fun tell(running: Boolean, saved: String? = null) { _now.value = Now(name, s.url(), label(a.first), label(b.first), x.progress(), x.parts, running, saved) }
        Lab.hold(this)
        try {
            tell(true)
            val rule = kotlinx.coroutines.runBlocking { com.powerfast.downloader.AppGraph.api.settings.first().networkRule }
            while (!stopped) {
                // "Wi-Fi only" counts here too: wait until the network fits.
                if (!com.powerfast.downloads.Downloads.networkSatisfies(Lab.app, rule)) { Thread.sleep(1_000); continue }
                val p = x.next() ?: break
                if (!w.fetch(p)) break
                tell(true)
            }
            if (stopped || !x.progress().done) { tell(false); return }
            // The joined film leaves the parts alone: somebody may be watching.
            val out = File(dir, "out").apply { mkdirs() }
            val (plan, files) = x.join(out)
            val done = StreamFinisher(Media3Processor(Lab.app)).finish(plan, files, File(out, "done"), name)
            val saved = done.files.map { Lab.publish(it, it.name).name }
            tell(false, saved.joinToString())
        } catch (e: Exception) {
            tell(false)
            _now.value = _now.value?.copy(error = e.message ?: e.javaClass.simpleName)
            throw e
        } finally {
            worker = null
            Lab.release(this)
        }
    }

    fun stop() { stopped = true; worker?.stop() }
    fun watching(seconds: Double) { film?.playingSec = seconds }

    /** Removes the parts on the phone; the saved film stays. */
    fun clear() {
        if (_now.value?.running == true) return
        server?.close(); server = null
        film?.delete(); film = null
        _now.value = null
        File(Lab.app.filesDir, "ideas-sharp").deleteRecursively()
    }
}

/** The player for [Sharp]. It asks for each part when it needs it and gets the best version that is here. */
class SharpPlayerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent {
            val now by Sharp.now.collectAsStateWithLifecycle()
            val url = remember { Sharp.now.value?.url }
            if (url == null) { LaunchedEffect(Unit) { finish() }; return@setContent }
            val player = remember {
                ExoPlayer.Builder(this).build().apply {
                    setMediaItem(MediaItem.Builder().setUri(url).setMimeType(MimeTypes.APPLICATION_M3U8).build())
                    prepare(); playWhenReady = true
                }
            }
            DisposableEffect(Unit) { onDispose { player.release() } }
            LaunchedEffect(Unit) { while (true) { Sharp.watching(player.currentPosition / 1000.0); delay(1_000) } }
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                AndroidView({ PlayerView(it).apply { this.player = player } }, Modifier.fillMaxSize(), onRelease = { it.player = null })
                now?.takeIf { !it.progress.done }?.let { n ->
                    Column(Modifier.fillMaxWidth().systemBarsPadding().padding(16.dp)) {
                        Text(stringResource(R.string.id_sharp_state, n.sharp, Fmt.num(n.progress.sharp * 100L / n.parts)), color = Color.White)
                        LinearProgressIndicator(progress = { n.progress.sharp.toFloat() / n.parts }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
                    }
                }
            }
        }
    }
}
