package com.powerfast.downloads

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

/**
 * Runs submitted suspend blocks one after another, in submission order (audit MODULES-03).
 *
 * Hosted-work callbacks (host attached / released, proxy changed) used to be launched as separate coroutines
 * on Dispatchers.IO, so a quick "released, attached again" (Android 15 dataSync timeout handing over to a job,
 * service restart) or two quick proxy changes could run in the wrong order: the torrent session was stopped
 * while a host was attached, or kept the older proxy. A failing block never stops the ones after it.
 */
internal class SerialRunner(scope: CoroutineScope) {
    private val queue = Channel<suspend () -> Unit>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (block in queue) {
                try {
                    block()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    // One work's failure must not block the others; the work reports its own state.
                }
            }
        }
    }

    fun submit(block: suspend () -> Unit) {
        queue.trySend(block)
    }
}
