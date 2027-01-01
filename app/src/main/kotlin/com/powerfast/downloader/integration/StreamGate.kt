package com.powerfast.downloader.integration

import com.powerfast.core.engine.SpaceRule
import com.powerfast.downloads.NetworkWait
import com.powerfast.model.NetworkRule
import com.powerfast.streams.android.StreamJob
import com.powerfast.streams.android.StreamJobState

/** Why stream downloads wait; the same rules as for file downloads. Pure, JVM-tested. */
enum class StreamGate {
    OPEN,

    /** "Wi-Fi only" or "unmetered only" is set and the phone is on another network. */
    NETWORK_RULE,

    /** No connection at all. */
    OFFLINE,

    /** Less free space than the limit in Settings. */
    LOW_SPACE,
    ;

    companion object {
        /** [freeBytes] below 0: unknown, which never blocks. A wait for space ends a little above the limit, so it does not flicker. */
        fun of(rule: NetworkRule, connected: Boolean, satisfied: Boolean, freeBytes: Long, thresholdBytes: Long, now: StreamGate): StreamGate = when {
            rule != NetworkRule.ANY && connected && !satisfied -> NETWORK_RULE
            !connected -> OFFLINE
            SpaceRule.shouldPause(freeBytes, thresholdBytes, null) -> LOW_SPACE
            now == LOW_SPACE && !SpaceRule.canResume(freeBytes, thresholdBytes, null) -> LOW_SPACE
            else -> OPEN
        }

        /**
         * The jobs to pause while this gate is closed. A recording of a live stream cannot be continued later: a pause
         * ends and saves it. That is right for the network rule and for low space, but not for a short loss of signal.
         */
        fun toPause(gate: StreamGate, jobs: List<StreamJob>): Set<Long> = when (gate) {
            OPEN -> emptySet()
            OFFLINE -> HostLossPolicy.toPause(jobs.filter { !it.recording })
            NETWORK_RULE, LOW_SPACE -> HostLossPolicy.toPause(jobs)
        }

        fun wait(gate: StreamGate, rule: NetworkRule, anythingHeld: Boolean): NetworkWait =
            if (!anythingHeld || gate == OPEN || gate == LOW_SPACE) NetworkWait.NONE else NetworkWait.forRule(rule)
    }
}
