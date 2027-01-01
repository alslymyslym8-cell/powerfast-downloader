package com.powerfast.downloads.engine

import com.powerfast.downloads.NetworkWait

/** The persisted wake-up for torrents and streams that wait for a network: its network and the least delay (null = none). Pure. */
internal data class WakePlan(val unmeteredOnly: Boolean, val delayMs: Long?) {
    companion object {
        /** When the phone already has the network the job asks for and the work still waits, the job would start at once, again and again. */
        const val NOT_YET_MS = 15 * 60_000L

        fun of(works: NetworkWait, connected: Boolean, unmetered: Boolean): WakePlan? {
            if (works == NetworkWait.NONE) return null
            val there = if (works == NetworkWait.UNMETERED) unmetered else connected
            return WakePlan(works == NetworkWait.UNMETERED, if (there) NOT_YET_MS else null)
        }
    }
}
