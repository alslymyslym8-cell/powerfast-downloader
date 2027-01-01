package com.powerfast.mdmengine

/**
 * The Mister Download Manager engine as a native library (libpfmdm.so), run without its own window.
 * Once [start] returns 0 the engine writes `ipc.json` into the data folder and answers
 * `com.powerfast.mdm.MdmClient` on a loopback socket; nothing else crosses this boundary.
 */
object MdmNative {
    /** False when this build carries no engine library for the device's CPU. */
    val available: Boolean by lazy {
        try {
            System.loadLibrary("pfmdm")
            true
        } catch (_: UnsatisfiedLinkError) {
            false
        }
    }

    /**
     * Starts the engine on its own threads and returns at once: 0 when it is starting or already
     * running, another number when it could not start. All three folders must exist and be writable.
     */
    external fun start(dataDir: String, downloadsDir: String, cacheDir: String): Int

    /** Asks the engine to save its list and stop. Returns once it has, or after a few seconds. */
    external fun stop()
}
