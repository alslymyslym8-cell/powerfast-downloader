package com.powerfast.core

/**
 * PowerFast Downloader engine core (R0 skeleton).
 *
 * Pure Kotlin/JVM (ADR-001): no Android classes. Android adapters implement
 * [com.powerfast.core.storage.Storage], [com.powerfast.core.journal.Journal] and
 * [com.powerfast.core.transport.Transport].
 */
object PowerFastCore {
    const val VERSION = "0.0.1-r0"
    const val PHASE = "R0 foundations — no product features (D-095)"
}
