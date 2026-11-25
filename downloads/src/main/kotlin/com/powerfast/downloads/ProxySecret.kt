package com.powerfast.downloads

/**
 * The default proxy (Settings.proxy) as stored in `settings.proxyCipher`, fail-closed (ADR-019, audit MODULES-06).
 *
 * Before this, a stored proxy that could not be decrypted (Keystore key lost or unusable) or a proxy that was
 * only ever kept in memory (Keystore unusable when it was saved) came back as `null` after a restart, and
 * `null` means "direct": HTTP downloads, the torrent session, the updater and the browser then connected
 * directly without the user knowing. Now such a value comes back as [UNREADABLE], which every consumer
 * refuses (core ProxySpec, torrent ProxyPlan, updater ProxySpec, WebView proxy override) until the user
 * enters the proxy again or clears it in Settings.
 */
internal object ProxySecret {
    /** Stored instead of cipher text when the Keystore could not encrypt the proxy (value kept in memory only). */
    const val MEMORY_ONLY = "memory-only"

    /** Settings.proxy when a proxy is set but cannot be read back. Not a usable proxy URI on purpose. */
    const val UNREADABLE = "unreadable://stored-proxy-cannot-be-read"

    /** Plain proxy from the stored [cipher] and the in-memory copy [memory]. */
    fun plain(cipher: String?, memory: String?, decrypt: (String) -> String?): String? {
        if (cipher.isNullOrEmpty()) return memory
        if (cipher == MEMORY_ONLY) return memory ?: UNREADABLE
        return decrypt(cipher) ?: memory ?: UNREADABLE
    }

    /** What to store for [plain]: cipher text, [MEMORY_ONLY] when encryption failed, or null for no proxy. */
    fun stored(plain: String?, cipher: String?): String? = when {
        plain == null -> null
        cipher != null -> cipher
        else -> MEMORY_ONLY
    }
}
