package com.powerfast.core.engine

/**
 * When to checkpoint (S2 device result, ADR-004 decision 3): every [intervalMs] OR after [bytes] new bytes,
 * whichever comes first. Pure and clock-free so it can be tested deterministically.
 */
class CheckpointTrigger(private val intervalMs: Long, private val bytes: Long) {
    private var lastMs = 0L
    private var lastBytes = 0L

    fun reset(nowMs: Long, bytesNow: Long) {
        lastMs = nowMs
        lastBytes = bytesNow
    }

    fun due(nowMs: Long, bytesNow: Long): Boolean =
        nowMs - lastMs >= intervalMs || (bytes > 0 && bytesNow - lastBytes >= bytes)
}
