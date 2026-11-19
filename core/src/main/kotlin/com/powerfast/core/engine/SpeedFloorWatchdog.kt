package com.powerfast.core.engine

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * Minimum-speed watchdog (SR-3, ADR-003 decision 3). A silence-only watchdog is defeated by
 * slow-loris (S2 defect 3), so each active transfer must keep at least [floorBytesPerSec] averaged
 * over [windowMs]. A slow transfer is ended by cancelling its call (closing it), never by interrupt.
 */
class SpeedFloorWatchdog(
    private val floorBytesPerSec: Long,
    private val windowMs: Long,
    private val clock: () -> Long = { System.nanoTime() / 1_000_000 },
) {
    class Watch(val onStall: () -> Unit, startMs: Long) {
        val bytes = AtomicLong()
        @Volatile var windowStartMs: Long = startMs
        @Volatile var windowStartBytes: Long = 0
        @Volatile var fired = false
    }

    private val watches = ConcurrentHashMap.newKeySet<Watch>()
    val stallsDetected = AtomicLong()
    @Volatile private var running = true
    private val thread = Thread({ loop() }, "pf-watchdog").apply { isDaemon = true }

    fun start(): SpeedFloorWatchdog = apply { thread.start() }

    fun watch(onStall: () -> Unit): Watch = Watch(onStall, clock()).also { watches += it }

    fun unwatch(w: Watch) {
        watches -= w
    }

    fun stop() {
        running = false
    }

    /** One evaluation pass; public for deterministic tests. */
    fun check() {
        val now = clock()
        for (w in watches) {
            val elapsed = now - w.windowStartMs
            if (elapsed < windowMs) continue
            val got = w.bytes.get() - w.windowStartBytes
            val rate = got * 1000.0 / elapsed
            if (rate < floorBytesPerSec && !w.fired) {
                w.fired = true
                stallsDetected.incrementAndGet()
                watches -= w
                w.onStall()
            } else {
                w.windowStartMs = now
                w.windowStartBytes = w.bytes.get()
            }
        }
    }

    private fun loop() {
        while (running) {
            try {
                Thread.sleep(250)
            } catch (_: InterruptedException) {
                return
            }
            check()
        }
    }
}
