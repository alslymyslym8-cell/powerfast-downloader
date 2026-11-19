package com.powerfast.torrent

/**
 * Present only so that `:torrent:assembleDebugAndroidTest` produces an APK that carries the libtorrent4j native
 * libraries. CI checks that APK for 16 KB page alignment (zipalign -P 16 and ELF PT_LOAD alignment), because
 * :app does not depend on :torrent yet (lead integration).
 */
internal object PackagingProbe
